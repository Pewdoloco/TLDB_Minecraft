"""Read-only quick checks. --staged validates Git's staged contents, not working copies."""
import argparse
import ast
import json
import re
from pathlib import Path
import subprocess
import sys
import tomllib

ROOT = Path(__file__).resolve().parent.parent
sys.stdout.reconfigure(encoding="utf-8")


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--staged", action="store_true")
    args = parser.parse_args()
    if args.staged:
        names = git("diff", "--cached", "--name-only", "--diff-filter=ACMR", "-z")
    else:
        names = git("ls-files", "--cached", "--others", "--exclude-standard", "-z")
    failures, checked = [], 0
    for name in sorted(set(names.decode("utf-8").split("\0")) - {""}):
        path = ROOT / name
        if not args.staged and not path.is_file():
            continue
        generated = any(part in {"__pycache__", ".venv", "scratch", "backups", "saves"}
                        for part in Path(name).parts) or name.endswith((".pyc", ".log"))
        if generated:
            if args.staged:
                failures.append(f"{name}: generated/backup file must not be committed")
            continue
        if Path(name).suffix not in {".json", ".toml", ".py", ".mcmeta"}:
            continue
        try:
            data = git("show", ":" + name) if args.staged else path.read_bytes()
            text = data.decode("utf-8-sig")
            if name.endswith((".json", ".mcmeta")):
                if name == "config/tectonic.json":
                    # Tectonic writes comments. Preserve quoted strings and line positions.
                    text = re.sub(r'"(?:\\.|[^"\\])*"|//[^\r\n]*|/\*.*?\*/',
                                  lambda m: m[0] if m[0].startswith('"') else
                                  ''.join(c if c in '\r\n' else ' ' for c in m[0]), text, flags=re.S)
                json.loads(text)
            elif name.endswith(".toml"):
                tomllib.loads(text)
            else:
                ast.parse(text, filename=name)
            checked += 1
        except (ValueError, SyntaxError, UnicodeError, subprocess.CalledProcessError) as ex:
            failures.append(f"{name}: {ex}")
    for failure in failures:
        print("ERROR:", failure)
    print(f"QUICK CHECK: files={checked} errors={len(failures)} mode={'staged' if args.staged else 'working'}")
    print("These checks do not prove Minecraft behaviour, resource rendering or server compatibility.")
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
