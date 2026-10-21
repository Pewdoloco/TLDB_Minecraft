"""Собирает наш мод-заплатку fixes/ → mods_local/tldb_fixes-<версия>.jar (javac из JDK 21, без Gradle).

  python -I scripts/build_fixes.py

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
SRC = ROOT / "fixes/src/main"
OUT = ROOT / "mods_local"
JDK = Path("C:/Program Files/Java/jdk-21.0.12/bin")


def main():
    libs = Path(PACK["paths"]["server"]) / "libraries"
    version = re.search(r'version\s*=\s*"([^"]+)"', (SRC / "resources/META-INF/neoforge.mods.toml").read_text(encoding="utf-8")).group(1)
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        neo = next(libs.rglob("neoforge-*-universal.jar"))
        with zipfile.ZipFile(neo) as z:
            name = next(n for n in z.namelist() if "mixinextras" in n and n.endswith(".jar"))
            (tmp / "mixinextras.jar").write_bytes(z.read(name))
        cp = [str(p) for p in libs.rglob("*.jar")] + [str(tmp / "mixinextras.jar")]
        (tmp / "cp.txt").write_text("-cp\n\"" + ";".join(cp).replace("\\", "/") + "\"\n", encoding="utf-8")
        classes = tmp / "classes"
        sources = [str(p) for p in (SRC / "java").rglob("*.java")]
        r = subprocess.run([str(JDK / "javac"), "--release", "21", "-encoding", "UTF-8", "-proc:none", f"@{tmp / 'cp.txt'}",
                            "-d", str(classes), *sources], capture_output=True, text=True)
        if r.returncode:
            sys.exit("javac:\n" + r.stdout + r.stderr)
        OUT.mkdir(exist_ok=True)
        for old in OUT.glob("tldb_fixes-*.jar"):
            old.unlink()
        jar = OUT / f"tldb_fixes-{version}.jar"
        with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
            z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Version: " + version + "\n")
            for base in (classes, SRC / "resources"):
                for f in sorted(base.rglob("*")):
                    if f.is_file():
                        z.write(f, f.relative_to(base).as_posix())
    print(f"собрано: {jar.relative_to(ROOT)} ({jar.stat().st_size // 1024} КБ)")


if __name__ == "__main__":
    main()
