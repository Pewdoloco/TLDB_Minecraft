"""Fallen Adventurers (realmrpg_skeletons): лут останков по глубине + больше останков в пещерах.

    python -I scripts/gen_fallen_loot.py <путь к realmrpg_skeletons-*.jar>

Пишет оверрайды в datapacks/tldb_core/data/realmrpg_skeletons/ из оригиналов мода:
- loot_table/blocks/*.json — ценное только с нужной глубины (в Верхнем мире; в Незере/Энде без глубины),
  счёт ценного урезан, зачарованное золотое яблоко убрано. Не прошло по глубине — бросок уходит на обычный лут.
- worldgen/placed_feature/{cave,deep_cave}_skeletons.json — точка, попавшая в воздух пещеры, ищет пол вниз
  (environment_scan), попыток вдвое меньше.
- worldgen/configured_feature/{cave,deep_cave}_skeletons.json — без случайного сдвига random_patch (по умолчанию
  ±7 по горизонтали и ±3 по высоте — найденный пол терялся, и скелет почти всегда попадал в камень);
  плюс богатые виды (RICH), редко.
Перезапускать после обновления мода.
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "datapacks", "tldb_core", "data", "realmrpg_skeletons")

# Глубина: предмет падает, только если останки не выше этого Y (Верхний мир).
TIER_Y = {
    # ниже Y 40
    "raw_iron": 40, "copper_ingot": 40, "redstone": 40, "lapis_lazuli": 40, "emerald": 40,
    # ниже Y 0
    "raw_gold": 0, "gold_ingot": 0, "amethyst_shard": 0, "ender_pearl": 0, "experience_bottle": 0,
    "golden_apple": 0, "golden_horse_armor": 0,
    # ниже Y -32
    "diamond": -32, "diamond_horse_armor": -32,
}
# Потолок количества (везде).
CAP = {
    "coal": 3, "iron_nugget": 4, "gold_nugget": 3, "raw_copper": 3, "raw_iron": 2, "copper_ingot": 3,
    "raw_gold": 2, "gold_ingot": 2, "redstone": 4, "lapis_lazuli": 4, "emerald": 2, "diamond": 1,
    "amethyst_shard": 2, "ender_pearl": 2,
}
# Богатые виды в пещерах (у мода они только на поверхности). Обычные пещерные ×4, богатые — по весу ниже:
# пещеры (Y до 55) ~11%, глубина (Y до 4) ~18%. Что выпадет — решает глубина (TIER_Y).
BASE_MULT = 4
RICH = {
    "cave_skeletons": {"common_skeleton": 1, "slain_skeleton": 1, "duelist_skeleton": 1, "headless_skeleton": 1},
    "deep_cave_skeletons": {"unsaved_skeleton": 3, "headless_skeleton": 1, "headache_skeleton": 1,
                            "common_skeleton": 1, "slain_skeleton": 1},
}
REMOVE = {"enchanted_golden_apple"}  # где искать — решается отдельно (GDD: только находка в глубине)


def depth_condition(max_y):
    return {"condition": "minecraft:any_of", "terms": [
        {"condition": "minecraft:inverted",
         "term": {"condition": "minecraft:location_check", "predicate": {"dimension": "minecraft:overworld"}}},
        {"condition": "minecraft:location_check", "predicate": {"position": {"y": {"max": max_y}}}},
    ]}


def cap_count(entry, cap):
    for f in entry.get("functions", []):
        if f.get("function") != "minecraft:set_count":
            continue
        c = f.get("count")
        if isinstance(c, (int, float)):
            f["count"] = min(c, cap)
        elif isinstance(c, dict) and c.get("type", "minecraft:uniform").endswith("uniform"):
            if "max" in c:
                c["max"] = min(c["max"], cap)
            if "min" in c:
                c["min"] = min(c["min"], c.get("max", cap))


def walk(o, stats):
    if isinstance(o, dict):
        if o.get("type") == "minecraft:item" and isinstance(o.get("name"), str):
            item = o["name"].split(":")[-1]
            if item in REMOVE:
                o["type"] = "minecraft:empty"
                o.pop("name", None)
                o.pop("functions", None)
                stats["removed"] += 1
            else:
                if item in CAP:
                    cap_count(o, CAP[item])
                    stats["capped"] += 1
                if item in TIER_Y:
                    o.setdefault("conditions", []).append(depth_condition(TIER_Y[item]))
                    stats["gated"] += 1
        for v in o.values():
            walk(v, stats)
    elif isinstance(o, list):
        for v in o:
            walk(v, stats)


def scan_floor(placed, count_min, count_max):
    p = placed["placement"]
    for m in p:
        if m.get("type") == "minecraft:count":
            m["count"] = {"type": "minecraft:uniform", "min_inclusive": count_min, "max_inclusive": count_max}
    i = next(k for k, m in enumerate(p) if m.get("type") == "minecraft:height_range")
    p.insert(i + 1, {
        "type": "minecraft:environment_scan",
        "direction_of_search": "down",
        "max_steps": 16,
        "target_condition": {"type": "minecraft:all_of", "predicates": [
            {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
            {"type": "minecraft:has_sturdy_face", "direction": "up", "offset": [0, -1, 0]}]},
        "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
    })
    return placed


def main(jar):
    z = zipfile.ZipFile(jar)
    stats = {"tables": 0, "gated": 0, "capped": 0, "removed": 0}
    base = "data/realmrpg_skeletons/"
    for n in z.namelist():
        if n.startswith(base + "loot_table/blocks/") and n.endswith(".json"):
            d = json.loads(z.read(n))
            walk(d, stats)
            dst = os.path.join(OUT, n[len(base):])
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            open(dst, "w", encoding="utf-8").write(json.dumps(d, indent=2, ensure_ascii=False) + "\n")
            stats["tables"] += 1
    for name, lo, hi in (("cave_skeletons", 3, 5), ("deep_cave_skeletons", 4, 6)):
        n = base + f"worldgen/placed_feature/{name}.json"
        d = scan_floor(json.loads(z.read(n)), lo, hi)
        c = json.loads(z.read(base + f"worldgen/configured_feature/{name}.json"))
        c["config"]["xz_spread"] = 0
        c["config"]["y_spread"] = 0
        entries = c["config"]["feature"]["feature"]["config"]["to_place"]["entries"]
        for e in entries:
            e["weight"] *= BASE_MULT
        entries += [{"data": {"Name": "realmrpg_skeletons:" + b}, "weight": w} for b, w in RICH[name].items()]
        cdst = os.path.join(OUT, "worldgen", "configured_feature", name + ".json")
        os.makedirs(os.path.dirname(cdst), exist_ok=True)
        open(cdst, "w", encoding="utf-8").write(json.dumps(c, indent=2, ensure_ascii=False) + "\n")
        dst = os.path.join(OUT, "worldgen", "placed_feature", name + ".json")
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        open(dst, "w", encoding="utf-8").write(json.dumps(d, indent=2, ensure_ascii=False) + "\n")
    print(stats)


if __name__ == "__main__":
    main(sys.argv[1])
