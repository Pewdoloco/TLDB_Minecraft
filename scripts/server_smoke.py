"""Смоук-тест сервера: старт → ждём "Done" → прогоняем команды → stop. Итог и все WARN/ERROR в отчёт.

  python -I scripts/server_smoke.py [--cmd "spark health"] [--cmd "..."] [--wait 5] [--timeout 600] [--no-watchdog]

--no-watchdog на время теста ставит max-tick-time=-1 (долгий /locate не роняет сервер), потом восстанавливает.
Полный лог прогона — scratch/smoke_last.log.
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
SERVER = ROOT / PACK["paths"]["server"]
JAVA = PACK["java"]

ap = argparse.ArgumentParser()
ap.add_argument("--cmd", action="append", default=[])
ap.add_argument("--wait", type=int, default=5, help="секунд между командами")
ap.add_argument("--timeout", type=int, default=600)
ap.add_argument("--no-watchdog", action="store_true")
ap.add_argument("--seed", help="level-seed для нового тестового мира")
ap.add_argument("--level", help="временный level-name (отдельный тестовый мир, основной не трогаем)")
ap.add_argument("--server", help="папка сервера (по умолчанию рабочий, paths.server)")
ap.add_argument("--log", default=str(ROOT / "scratch" / "smoke_last.log"))
ap.add_argument("--expect", action="append", default=[], help="строка, которую тест должен вывести до остановки")
ap.add_argument("--expect-timeout", type=int, default=90, help="ожидание результатов команд, секунд")
ap.add_argument("--after-cmd", action="append", default=[], help="команды очистки после ожидания результатов, до stop")
ap.add_argument("--interactive", action="store_true", help="после команд читать консоль до stop, для клиентского плейтеста")
args = ap.parse_args()
if args.interactive and not sys.stdin.isatty():
    ap.error('--interactive требует открытой интерактивной консоли (tty=true); сервер не запущен')
if args.server:
    SERVER = Path(args.server)

props = SERVER / "server.properties"
props_backup = props.read_text(encoding="utf-8") if props.exists() else None
if props_backup and (args.no_watchdog or args.level):
    patched = props_backup
    if args.no_watchdog:
        patched = re.sub(r"(?m)^max-tick-time=.*$", "max-tick-time=-1", patched)
    if args.level:
        patched = re.sub(r"(?m)^level-name=.*$", f"level-name={args.level}", patched)
        if args.seed:
            patched = re.sub(r"(?m)^level-seed=.*$", f"level-seed={args.seed}", patched)
        # наши датапаки нужны и в тестовом мире
        dp_src = SERVER / re.search(r"(?m)^level-name=(.*)$", props_backup).group(1).strip() / "datapacks"
        if dp_src.exists():
            import shutil
            shutil.copytree(dp_src, SERVER / args.level / "datapacks", dirs_exist_ok=True)
    props.write_text(patched, encoding="utf-8")

argfile = f"@libraries/net/neoforged/neoforge/{PACK['loader_version']}/win_args.txt"
proc = subprocess.Popen([JAVA, "@user_jvm_args.txt", argfile, "nogui"], cwd=SERVER,
                        stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                        text=True, encoding="utf-8", errors="replace", bufsize=1)
lines, done = [], threading.Event()
t0 = time.time()


def reader():
    for line in proc.stdout:
        lines.append(line.rstrip("\n"))
        if re.search(r"Done \([\d.]+s\)!", line):
            done.set()
        if args.interactive and done.is_set():
            print(line.rstrip("\n"), flush=True)


threading.Thread(target=reader, daemon=True).start()
while not done.is_set() and proc.poll() is None and time.time() - t0 < args.timeout:
    time.sleep(1)
startup = time.time() - t0

try:
    if done.is_set():
        for c in args.cmd:
            if proc.poll() is not None:
                print(f"!! сервер умер до команды: {c}")
                break
            lines.append(f"[smoke] >>> {c}  (t={time.time() - t0:.0f}s)")
            try:
                proc.stdin.write(c + "\n")
                proc.stdin.flush()
            except OSError:
                print(f"!! сервер умер на команде: {c}")
                break
            time.sleep(args.wait)
        deadline = time.monotonic() + args.expect_timeout
        while args.expect and proc.poll() is None and time.monotonic() < deadline:
            if all(any(expected in line for line in lines) for expected in args.expect):
                break
            time.sleep(0.2)
        for command in args.after_cmd:
            if proc.poll() is not None:
                break
            lines.append(f"[smoke] cleanup >>> {command}")
            proc.stdin.write(command + "\n")
            proc.stdin.flush()
            time.sleep(max(1, args.wait))
        if args.interactive and proc.poll() is None:
            for command in sys.stdin:
                proc.stdin.write(command)
                proc.stdin.flush()
                if command.strip() == "stop" or proc.poll() is not None:
                    break
        if proc.poll() is None and not args.interactive:
            proc.stdin.write("stop\n")
            proc.stdin.flush()
    try:
        proc.wait(timeout=180)
    except subprocess.TimeoutExpired:
        proc.kill()
finally:
    if props_backup and (args.no_watchdog or args.level):
        props.write_text(props_backup, encoding="utf-8")

log = Path(args.log)
log.parent.mkdir(exist_ok=True)
log.write_text("\n".join(lines), encoding="utf-8")

print(f"started={'yes' if done.is_set() else 'NO'}  startup={startup:.0f}s  exit={proc.returncode}")
noise = re.compile(r"refmap\.json' (for|could)|\.refmap\.json|Unsafe|Advanced terminal features")
issues = [l for l in lines if re.search(r"/(WARN|ERROR|FATAL)\]|Exception|Caused by", l) and not noise.search(l)]
print(f"--- WARN/ERROR ({len(issues)}) ---")
for l in issues[:80]:
    print(l[:300])
if args.cmd:
    print("--- команды ---")
    start = next((i for i, l in enumerate(lines) if "Done (" in l), 0)
    keep = re.compile(r"\[smoke\]|\[TLDB CHECK\]|\[⚡\]|nearest|Could not find|Unknown|Incorrect|forceload|chunk", re.I)
    for l in [l for l in lines[start:] if keep.search(l)][:150]:
        print(l[:300])

missing = [expected for expected in args.expect if not any(expected in line for line in lines)]
failed_checks = any("[TLDB CHECK] FAIL" in line for line in lines)
if missing:
    print("НЕ ПОЛУЧЕНЫ результаты:", ", ".join(missing))
if not done.is_set() or proc.returncode != 0 or missing or failed_checks:
    sys.exit(1)
