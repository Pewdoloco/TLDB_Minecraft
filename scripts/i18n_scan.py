"""Ищет строки без русского перевода: en_us модов (включая вложенные jar) минус ru_ru модов и tldb_ru.

  python -I scripts/i18n_scan.py            — сводка по пространствам имён
  python -I scripts/i18n_scan.py --dump NS  — вывести непереведённые строки NS
"""
import io
import json
import sys
import zipfile
import argparse
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
RP = ROOT / "resourcepack/tldb_ru/assets"


def load(raw):
    try:
        return json.loads(raw.decode("utf-8-sig"), strict=False)
    except Exception:
        return {}


def walk(z, en, ru):
    for n in z.namelist():
        if n.endswith(".jar"):
            walk(zipfile.ZipFile(io.BytesIO(z.read(n))), en, ru)
        parts = n.split("/")
        if len(parts) == 4 and parts[0] == "assets" and parts[2] == "lang":
            ns, f = parts[1], parts[3]
            if f == "en_us.json":
                en.setdefault(ns, {}).update(load(z.read(n)))
            elif f == "ru_ru.json":
                ru.setdefault(ns, {}).update(load(z.read(n)))


def missing():
    en, ru = {}, {}
    for j in sorted(list((ROOT / "mods").glob("*.jar")) + list((ROOT / "mods_local").rglob("*.jar"))):
        walk(zipfile.ZipFile(j), en, ru)
    # Minecraft's language files are stored in the launcher's asset store.
    pack = json.loads((ROOT / "modpack.json").read_text(encoding="utf-8"))
    install = Path(pack["paths"]["client"]).parent.parent / "Install"
    index = install / "assets/indexes/17.json"
    if index.exists():
        language = json.loads(index.read_text(encoding="utf-8")).get("objects", {}).get("minecraft/lang/ru_ru.json")
        if language:
            asset = install / "assets/objects" / language["hash"][:2] / language["hash"]
            if asset.exists():
                ru.setdefault("minecraft", {}).update(load(asset.read_bytes()))
    out = {}
    for ns, keys in en.items():
        f = RP / ns / "lang/ru_ru.json"
        ours = json.loads(f.read_text(encoding="utf-8")) if f.exists() else {}
        rest = {k: v for k, v in keys.items() if k not in ru.get(ns, {}) and k not in ours and isinstance(v, str) and v.strip()}
        if rest:
            out[ns] = rest
    return out


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dump", metavar="NS")
    parser.add_argument("--json", type=Path, help="записать непереведённые строки для i18n_merge")
    args = parser.parse_args()
    m = missing()
    if args.json:
        args.json.parent.mkdir(parents=True, exist_ok=True)
        args.json.write_text(json.dumps(m, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    if args.dump:
        for k, v in m.get(args.dump, {}).items():
            print(f"{k} = {json.dumps(v, ensure_ascii=False)}")
    else:
        for ns, keys in sorted(m.items(), key=lambda x: -len(x[1])):
            print(f"{ns:30} {len(keys)}")
        print("ВСЕГО:", sum(map(len, m.values())))
