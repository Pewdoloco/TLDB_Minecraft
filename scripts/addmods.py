"""python -I scripts/addmods.py <batch> <side> slug [slug ...] — дописать моды в modpack.json"""
import json, sys
from pathlib import Path
p = Path(__file__).resolve().parent.parent / "modpack.json"
d = json.loads(p.read_text(encoding="utf-8"))
batch, side, slugs = sys.argv[1], sys.argv[2], sys.argv[3:]
have = {m["slug"] for m in d["mods"]}
for s in slugs:
    if s not in have:
        d["mods"].append({"slug": s, "side": side, "batch": batch})
        print("+", s)
p.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
