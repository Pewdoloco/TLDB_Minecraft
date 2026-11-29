"""TASK-0007 / BUG-0005: move client-only mixins, change exactly one JSON entry.

python -I -B scripts/patch_soundattract.py          # rebuild local override + manifest
python -I -B scripts/patch_soundattract.py --check  # read-only payload/side audit
The downloaded original and mods.lock.json remain unchanged.
"""
import argparse
from copy import deepcopy
import hashlib
import json
from pathlib import Path
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parent.parent
NAME = 'soundattract-6.3.8d.jar'
CONFIG = 'soundattract.mixins.json'
ORIGINAL_SHA512 = 'a4cff185d36cd4aa00ff507efe3b33b9bf7e5905592fd2189a280f736b7aba60ea2435393edb57d448a8cac4d37ec19353c4e524cd47713e39a1bdbd3f9ec9ec'
COMMON = ['HurtByTargetGoalMixin', 'LivingEntityLosMixin', 'SensingMixin', 'ItemStackMixin',
          'LivingEntityMixin', 'EntityMixin', 'SnowballMixin', 'ThrownPotionMixin', 'MobAccessor']
CLIENT = ['ItemInHandLayerMixin', 'HumanoidArmorLayerMixin', 'SimpleTextureMixin', 'HttpTextureMixin',
          'SimpleTextureTextureImageMixin', 'NativeImageAccessor']


def sha512(path):
    return hashlib.sha512(path.read_bytes()).hexdigest()


def original_config(path):
    if sha512(path) != ORIGINAL_SHA512:
        raise ValueError('Original soundattract JAR hash differs; do not patch another version blindly')
    with zipfile.ZipFile(path) as archive:
        if len(archive.namelist()) != len(set(archive.namelist())):
            raise ValueError('Duplicate ZIP entries')
        if any(n.upper().startswith('META-INF/') and n.upper().endswith(('.SF', '.RSA', '.DSA', '.EC'))
               for n in archive.namelist()):
            raise ValueError('Signed archive requires a different approach')
        value = json.loads(archive.read(CONFIG))
        if value.get('mixins') != COMMON + CLIENT or value.get('client') or value.get('server'):
            raise ValueError('Unexpected original mixin lists')
        for name in COMMON + CLIENT:
            archive.getinfo(value['package'].replace('.', '/') + '/' + name + '.class')
        return value


def patched_config(value):
    value = deepcopy(value)
    value['mixins'] = COMMON.copy()
    value['client'] = CLIENT.copy()
    return value


def verify(original, patched):
    expected = patched_config(original_config(original))
    with zipfile.ZipFile(original) as before, zipfile.ZipFile(patched) as after:
        if before.namelist() != after.namelist() or before.comment != after.comment:
            raise ValueError('Archive entries/order/comment changed')
        changed = [n for n in before.namelist() if before.read(n) != after.read(n)]
        if changed != [CONFIG]:
            raise ValueError('Only the mixin JSON may differ; found: ' + repr(changed))
        result = json.loads(after.read(CONFIG))
        if result != expected:
            raise ValueError('Unexpected patched configuration')
        # Client executes common first, then client: preserve exact former order.
        if result['mixins'] + result['client'] != COMMON + CLIENT:
            raise ValueError('Effective client list/order changed')
        return dict(task='TASK-0007', bug='BUG-0005', version='6.3.8d', file=NAME,
                    original_sha512=sha512(original), patched_sha512=sha512(patched),
                    changed_entries=changed, preserved_entries=len(before.namelist()) - 1,
                    common_mixins=COMMON, client_mixins=CLIENT, client_effective_order_unchanged=True)


def build(original, destination):
    if original.resolve() == destination.resolve():
        raise ValueError('Never overwrite downloaded original')
    value = patched_config(original_config(original))
    destination.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(dir=destination.parent, suffix='.tmp', delete=False) as temp:
        pending = Path(temp.name)
    try:
        with zipfile.ZipFile(original) as source, zipfile.ZipFile(pending, 'w') as target:
            target.comment = source.comment
            for entry in source.infolist():
                data = (json.dumps(value, ensure_ascii=False, indent=2) + '\n').encode() if entry.filename == CONFIG else source.read(entry.filename)
                target.writestr(entry, data)
        report = verify(original, pending)
        pending.replace(destination)
        return report
    finally:
        pending.unlink(missing_ok=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    original, output = ROOT / 'mods' / NAME, ROOT / 'mods_local' / NAME
    try:
        result = verify(original, output) if args.check else build(original, output)
        if not args.check:
            manifest = ROOT / 'mods_local/soundattract-sidefix.json'
            manifest.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        print(f'SOUNDATTRACT SIDES OK: common={len(COMMON)} client={len(CLIENT)} preserved_entries={result["preserved_entries"]}; changed only {CONFIG}')
        return 0
    except (OSError, ValueError, zipfile.BadZipFile, KeyError) as ex:
        print('SOUNDATTRACT PATCH REFUSED:', ex)
        return 1


if __name__ == '__main__':
    raise SystemExit(main())
