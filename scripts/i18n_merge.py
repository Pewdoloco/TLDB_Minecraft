"""Вливает переводы в ресурс-пак tldb_ru.

  python -I scripts/i18n_merge.py scratch/i18n/batch_XX.json   — {namespace: {key: перевод}}
  python -I scripts/i18n_merge.py --status                       — сколько строк ещё не переведено

Переводим только то, чего нет в ru_ru самих модов (scratch/i18n/missing.json, см. i18n_scan).
"""
import json
import sys
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
RP = ROOT / "resourcepack/tldb_ru"
MISSING = ROOT / "scratch/i18n/missing.json"


def target(ns):
    return RP / "assets" / ns / "lang" / "ru_ru.json"


def merge(path):
    batch = json.loads(Path(path).read_text(encoding="utf-8"))
    for ns, tr in batch.items():
        f = target(ns)
        cur = json.loads(f.read_text(encoding="utf-8")) if f.exists() else {}
        cur.update(tr)
        f.parent.mkdir(parents=True, exist_ok=True)
        f.write_text(json.dumps(cur, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"{ns:28} +{len(tr):4}  (всего {len(cur)})")


def status():
    missing = json.loads(MISSING.read_text(encoding="utf-8"))
    left = 0
    for ns, keys in sorted(missing.items()):
        f = target(ns)
        done = json.loads(f.read_text(encoding="utf-8")) if f.exists() else {}
        rest = [k for k in keys if k not in done]
        if rest:
            left += len(rest)
            print(f"{ns:28} осталось {len(rest)}")
    print("ВСЕГО осталось:", left)


if __name__ == "__main__":
    status() if sys.argv[1] == "--status" else merge(sys.argv[1])
