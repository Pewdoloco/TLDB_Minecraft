"""Смоук-тест сервера: старт → ждём "Done" → прогоняем команды → stop. Итог и все WARN/ERROR в отчёт.

  python -I scripts/server_smoke.py [--cmd "spark health"] [--cmd "..."] [--timeout 600]
"""
import argparse
import json
import re
import subprocess
import sys
import threading
import time
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
PACK = json.loads((ROOT / "modpack.json").read_text(encoding="utf-8"))
SERVER = Path(PACK["paths"]["server"])
JAVA = PACK["java"]

ap = argparse.ArgumentParser()
ap.add_argument("--cmd", action="append", default=[])
ap.add_argument("--wait", type=int, default=5, help="секунд между командами")
ap.add_argument("--timeout", type=int, default=600)
args = ap.parse_args()

argfile = f"@libraries/net/neoforged/neoforge/{PACK['loader_version']}/win_args.txt"
proc = subprocess.Popen([JAVA, "@user_jvm_args.txt", argfile, "nogui"], cwd=SERVER,
                        stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                        text=True, encoding="utf-8", errors="replace", bufsize=1)
lines, done = [], threading.Event()


def reader():
    for line in proc.stdout:
        lines.append(line.rstrip("\n"))
        if re.search(r"Done \([\d.]+s\)!", line):
            done.set()


threading.Thread(target=reader, daemon=True).start()
t0 = time.time()
while not done.is_set() and proc.poll() is None and time.time() - t0 < args.timeout:
    time.sleep(1)

startup = time.time() - t0
if done.is_set():
    for c in args.cmd:
        proc.stdin.write(c + "\n")
        proc.stdin.flush()
        time.sleep(args.wait)
    proc.stdin.write("stop\n")
    proc.stdin.flush()
try:
    proc.wait(timeout=180)
except subprocess.TimeoutExpired:
    proc.kill()

print(f"started={'yes' if done.is_set() else 'NO'}  startup={startup:.0f}s  exit={proc.returncode}")
noise = re.compile(r"refmap\.json' for ferritecore|Unsafe|Advanced terminal features")
issues = [l for l in lines if re.search(r"/(WARN|ERROR|FATAL)\]|Exception|Caused by", l) and not noise.search(l)]
print(f"--- WARN/ERROR ({len(issues)}) ---")
for l in issues[:80]:
    print(l[:300])
if args.cmd:
    print("--- вывод после старта ---")
    tail = lines[next((i for i, l in enumerate(lines) if "Done (" in l), 0):]
    for l in tail[:120]:
        print(l[:300])
