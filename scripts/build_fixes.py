"""Собирает наши моды (fixes/, telepoint/ …) → mods_local/<modId>-<версия>.jar (javac из JDK 21, без Gradle).

  python -I scripts/build_fixes.py            — все проекты
  python -I scripts/build_fixes.py telepoint  — один

Классы Minecraft/NeoForge/Mixin берутся из libraries/ сервера; MixinExtras — из jar-in-jar NeoForge.
В рантайме NeoForge 1.21.1 имена мойанговские, поэтому refmap не нужен (все миксины remap = false).
"""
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
OUT = ROOT / "mods_local"
JDK = Path("C:/Program Files/Java/jdk-21.0.12/bin")


def build(project, cp_file, tmp):
    src = ROOT / project / "src/main"
    toml = (src / "resources/META-INF/neoforge.mods.toml").read_text(encoding="utf-8")
    version = re.search(r'version\s*=\s*"([^"]+)"', toml).group(1)
    mod_id = re.search(r'modId\s*=\s*"([^"]+)"', toml).group(1)
    classes = tmp / f"classes_{project}"
    sources = [str(p) for p in (src / "java").rglob("*.java")]
    r = subprocess.run([str(JDK / "javac"), "--release", "21", "-encoding", "UTF-8", "-proc:none", f"@{cp_file}",
                        "-d", str(classes), *sources], capture_output=True, text=True)
    if r.returncode:
        sys.exit(f"javac ({project}):\n" + r.stdout + r.stderr)
    OUT.mkdir(exist_ok=True)
    for old in OUT.glob(f"{mod_id}-*.jar"):
        old.unlink()
    jar = OUT / f"{mod_id}-{version}.jar"
    with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Version: " + version + "\n")
        for base in (classes, src / "resources"):
            for f in sorted(base.rglob("*")):
                if f.is_file():
                    z.write(f, f.relative_to(base).as_posix())
    print(f"собрано: {jar.relative_to(ROOT)} ({jar.stat().st_size // 1024} КБ)")


def main():
    libs = Path(PACK["paths"]["server"]) / "libraries"
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        neo = next(libs.rglob("neoforge-*-universal.jar"))
        with zipfile.ZipFile(neo) as z:
            name = next(n for n in z.namelist() if "mixinextras" in n and n.endswith(".jar"))
            (tmp / "mixinextras.jar").write_bytes(z.read(name))
        # + jar модов сборки: миксины обращаются к классам Cave Dweller, Attract to Sound и т. п.
        cp = [str(p) for p in libs.rglob("*.jar")] + [str(tmp / "mixinextras.jar")] + [str(p) for p in (ROOT / "mods").glob("*.jar")]
        # Клиентские классы (миксины в списке "client", например ItemRenderer) — из клиентского jar NeoForge CurseForge,
        # в конце пути: общие классы берутся из серверных библиотек.
        client_libs = Path(PACK["paths"].get("client_libraries", "D:/Games/curseforge/Install/libraries")) / "net" / "neoforged" / "neoforge"
        cp += [str(p) for p in client_libs.rglob(f"neoforge-{neo.name.split('-')[1]}-client.jar")]
        cp += [str(p) for p in (client_libs.parent.parent / "minecraft" / "client").rglob("client-1.21.1-*-srg.jar")]
        cp_file = tmp / "cp.txt"
        cp_file.write_text("-cp\n\"" + ";".join(cp).replace("\\", "/") + "\"\n", encoding="utf-8")
        for project in (sys.argv[1:] or PROJECTS):
            build(project, cp_file, tmp)


if __name__ == "__main__":
    main()
