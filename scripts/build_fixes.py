"""Собирает наши моды (fixes/, telepoint/ …) → mods_local/<modId>-<версия>.jar (javac из JDK 21, без Gradle).

  python -I scripts/build_fixes.py            — все проекты
  python -I scripts/build_fixes.py telepoint  — один

Классы Minecraft/NeoForge/Mixin берутся из libraries/ сервера; MixinExtras — из jar-in-jar NeoForge.
В рантайме NeoForge 1.21.1 имена мойанговские, поэтому refmap не нужен (все миксины remap = false).
"""
import argparse
import json
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
PACK = json.loads((ROOT / "modpack.json").read_text(encoding="utf-8"))
PROJECTS = ["fixes", "telepoint"]
JDK = Path("C:/Program Files/Java/jdk-21.0.12/bin")


def build(project, cp_file, tmp, out):
    src = ROOT / project / "src/main"
    toml = (src / "resources/META-INF/neoforge.mods.toml").read_text(encoding="utf-8")
    version = re.search(r'version\s*=\s*"([^"]+)"', toml).group(1)
    mod_id = re.search(r'modId\s*=\s*"([^"]+)"', toml).group(1)
    classes = tmp / f"classes_{project}"
    sources = [str(p) for p in (src / "java").rglob("*.java")]
    r = subprocess.run([str(JDK / "javac"), "--release", "21", "-encoding", "UTF-8", "-proc:none", "-implicit:none", "-sourcepath", "", f"@{cp_file}",
                        "-d", str(classes), *sources], capture_output=True, text=True)
    if r.returncode:
        sys.exit(f"javac ({project}):\n" + r.stdout + r.stderr)
    out.mkdir(parents=True, exist_ok=True)
    jar = out / f"{mod_id}-{version}.jar"
    pending = out / f"{jar.name}.tmp"
    with zipfile.ZipFile(pending, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Version: " + version + "\n")
        for base in (classes, src / "resources"):
            for f in sorted(base.rglob("*")):
                if f.is_file():
                    z.write(f, f.relative_to(base).as_posix())
    pending.replace(jar)
    for old in out.glob(f"{mod_id}-*.jar"):
        if old != jar:
            old.unlink()
    print(f"собрано: {jar} ({jar.stat().st_size // 1024} КБ)")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--server-libraries", type=Path, default=ROOT / PACK["paths"]["server"] / "libraries")
    parser.add_argument("--output", type=Path, default=ROOT / "mods_local")
    parser.add_argument("projects", nargs="*", default=PROJECTS)
    args = parser.parse_args()
    libs = args.server_libraries.resolve()
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        neo = next(libs.rglob("neoforge-*-universal.jar"))
        with zipfile.ZipFile(neo) as z:
            name = next(n for n in z.namelist() if "mixinextras" in n and n.endswith(".jar"))
            (tmp / "mixinextras.jar").write_bytes(z.read(name))
        # + jar модов сборки: миксины обращаются к классам Cave Dweller, Attract to Sound и т. п.
        cp = [str(p) for p in libs.rglob("*.jar")] + [str(tmp / "mixinextras.jar")] + [str(p) for p in (ROOT / "mods").glob("*.jar")]
        # Sodium 0.8 ships its API/implementation inside the loader JAR. Compile against
        # the installed implementation, extracted only into this temporary directory.
        for sodium in (ROOT / "mods").glob("sodium-neoforge-*.jar"):
            with zipfile.ZipFile(sodium) as z:
                nested = next((n for n in z.namelist() if n.startswith("META-INF/jarjar/net.caffeinemc.sodium-") and n.endswith("-mod.jar")), None)
                if nested:
                    sodium_api = tmp / "sodium-implementation.jar"
                    sodium_api.write_bytes(z.read(nested))
                    cp.append(str(sodium_api))
        # Клиентские классы (миксины в списке "client", например ItemRenderer) — из клиентского jar NeoForge CurseForge,
        # в конце пути: общие классы берутся из серверных библиотек.
        client_libs = Path(PACK["paths"].get("client_libraries", "D:/Games/curseforge/Install/libraries")) / "net" / "neoforged" / "neoforge"
        cp += [str(p) for p in client_libs.rglob(f"neoforge-{neo.name.split('-')[1]}-client.jar")]
        cp += [str(p) for p in (client_libs.parent.parent / "minecraft" / "client").rglob("client-1.21.1-*-srg.jar")]
        # Minecraft 1.21.1 client audio diagnostics query its existing LWJGL OpenAL API.
        client_install_libs = client_libs.parent.parent.parent
        for artifact in ("lwjgl", "lwjgl-openal", "lwjgl-opengl"):
            api = client_install_libs / "org/lwjgl" / artifact / "3.3.3" / f"{artifact}-3.3.3.jar"
            if api.exists():
                cp.append(str(api))
        cp_file = tmp / "cp.txt"
        cp_file.write_text("-cp\n\"" + ";".join(cp).replace("\\", "/") + "\"\n", encoding="utf-8")
        for project in args.projects:
            if project not in PROJECTS:
                parser.error(f"неизвестный проект: {project}")
            build(project, cp_file, tmp, args.output.resolve())


if __name__ == "__main__":
    main()
