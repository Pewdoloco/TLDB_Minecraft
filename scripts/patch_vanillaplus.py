"""Create an optional private TLDB test shader from the user's original VanillaPlus 3.3 ZIP.

The original ZIP is preserved. Do not redistribute the modified shader; RRe36's
license permits private edits and requires permission for modified redistribution.
Only this original patching code belongs to TLDB. Not part of release packaging.
"""
import hashlib
import argparse
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CLIENT = Path(json.loads((ROOT / 'modpack.json').read_text(encoding='utf-8'))['paths']['client'])
SOURCE = ROOT / 'scratch/graphics/candidates/VanillaPlus_v3.3.zip'
OUTPUT = CLIENT / 'shaderpacks/VanillaPlus_v3.3_TLDB-test.zip'


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Unexpected shader source; refusing to patch: ' + old[:60])
    return text.replace(old, new)


def build(matrix_reference=False, no_entity_shadows=False):
    manifest = json.loads((ROOT / 'scratch/graphics/candidates.json').read_text(encoding='utf-8'))
    expected = next(x['sha512'] for x in manifest if x['file'] == SOURCE.name)
    if hashlib.sha512(SOURCE.read_bytes()).hexdigest() != expected:
        raise ValueError('Original ZIP hash mismatch')
    # Preserve original UVs before the shader's deliberate lightmap remapping.
    declarations = '\n// TLDB experimental More Darkness lightmap attenuation\nuniform float tldbDarknessActive;\n'
    declarations += 'uniform sampler2D tldbLightmap;\n'
    declarations += '''
float tldbLightRatio(vec2 raw) {
    return texture(tldbLightmap, clamp(raw, vec2(0.5/16.0), vec2(15.5/16.0))).r;
}
'''
    if matrix_reference:
        declarations = '\nuniform float tldbDarknessActive;\n' + ''.join(
            f'uniform mat4 tldbLight{i};\n' for i in range(16))
        declarations += '\nfloat tldbLightRow(int sky, int block) {\n' + ''.join(
            f'    if (sky == {i}) return tldbLight{i}[block / 4][block % 4];\n' for i in range(16))
        declarations += '    return 1.0;\n}\n'
        declarations += '''
float tldbLightRatio(vec2 raw) {
    vec2 pos = clamp(raw * 16.0 - 0.5, vec2(0.0), vec2(15.0));
    ivec2 lo = ivec2(floor(pos));
    ivec2 hi = min(lo + ivec2(1), ivec2(15));
    vec2 f = fract(pos);
    return mix(mix(tldbLightRow(lo.y, lo.x), tldbLightRow(lo.y, hi.x), f.x),
               mix(tldbLightRow(hi.y, lo.x), tldbLightRow(hi.y, hi.x), f.x), f.y);
}
'''
    changes = {}
    with zipfile.ZipFile(SOURCE) as original:
        filename = 'shaders/program/gbuffer/forward.fsh'
        text = original.read(filename).decode('utf-8')
        text = once(text, 'in vec2 lightmapUV;', 'in vec2 lightmapUV;\nin vec2 tldbLightmapUV;')
        text = once(text, '#include "/lib/fUtil.glsl"', '#include "/lib/fUtil.glsl"\n' + declarations)
        anchor = 'sceneColor.rgb *= directLight + indirectLight + blockLight;'
        expression = ('sceneColor.rgb *= mix(1.0, tldbLightRatio(tldbLightmapUV), tldbDarknessActive);'
                      if matrix_reference else 'if (tldbDarknessActive > 0.5) sceneColor.rgb *= tldbLightRatio(tldbLightmapUV);')
        text = once(text, anchor, anchor + '\n    ' + expression)
        changes[filename] = text.encode('utf-8')
        vertex = 'shaders/program/gbuffer/forward.vsh'
        text = original.read(vertex).decode('utf-8')
        text = once(text, 'out vec2 lightmapUV;', 'out vec2 lightmapUV;\nout vec2 tldbLightmapUV;')
        assignment = 'lightmapUV  = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;'
        text = once(text, assignment, assignment + '\n    tldbLightmapUV = lightmapUV;')
        changes[vertex] = text.encode('utf-8')
        if no_entity_shadows:
            # Diagnostic only: isolate Iris's second entity render pass. The normal
            # build preserves moving shadows; do not silently ship this tradeoff.
            properties = 'shaders/shaders.properties'
            changes[properties] = original.read(properties) + b'\nshadowEntities=false\nshadowPlayer=false\n'
        changes['TLDB-PRIVATE-TEST.txt'] = (
            'Private experimental patch for VanillaPlus 3.3 by RRe36.\n'
            'Preserves the original water implementation; applies measured More Darkness attenuation to world0 geometry.\n'
            'Not a complete fog/reflection/particle/darkness-effect compatibility implementation.\n'
            'Requires tldb_fixes 1.43.2. Do not redistribute without the original author\'s permission.\n'
        ).encode('utf-8')
        OUTPUT.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(OUTPUT, 'w', zipfile.ZIP_DEFLATED) as target:
            for info in original.infolist():
                target.writestr(info, changes.pop(info.filename, original.read(info.filename)))
            for name, data in changes.items():
                target.writestr(name, data)
    with zipfile.ZipFile(OUTPUT) as archive:
        assert archive.testzip() is None
    # Subdued night sky/fog are a TLDB visual profile, separate from lightmap compatibility.
    settings = OUTPUT.with_suffix('.zip.txt')
    original_settings = CLIENT / 'shaderpacks/VanillaPlus_v3.3.zip.txt'
    content = settings.read_text(encoding='utf-8') if settings.exists() else (
        original_settings.read_text(encoding='utf-8') if original_settings.exists() else '')
    owned = {'skycolNightL': '0.10', 'fogcolNightL': '0.10', 'bloomEnabled': 'false',
             'motionblurToggle': 'false', 'DoFToggle': 'false', 'saturationInt': '0.95'}
    lines = [line for line in content.splitlines() if line.split('=', 1)[0].strip() not in owned]
    lines += [f'{key}={value}' for key, value in owned.items()]
    settings.write_text('\n'.join(lines)+'\n', encoding='utf-8')
    print(OUTPUT)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--matrix-reference', action='store_true', help='вернуть прежнюю выборку таблицы для сравнения/отката')
    parser.add_argument('--no-entity-shadows', action='store_true', help='только диагностика: временно исключить тени сущностей')
    args = parser.parse_args()
    build(args.matrix_reference, args.no_entity_shadows)
