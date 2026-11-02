"""«Сердце горы»: тайник в толще горных пиков (структура мира) и лут.

    python -I scripts/gen_mountain_heart.py

Пишет в datapacks/tldb_core/data/tldb/:
- structure/mountain_heart/chamber.nbt — замурованная пещерка 9×7×9: кальцит, изнутри аметист, щётки на полу,
  в центре бочка с лутом. Камень вокруг пещерки не трогается (неперечисленные блоки шаблона не ставятся);
- worldgen/structure/mountain_heart.json — на ~30 блоков ниже поверхности пика (проекция на WORLD_SURFACE_WG); terrain_adaptation encapsulate — вокруг пещерки всегда камень, даже в обрыве или пещере;
- worldgen/structure_set/mountain_heart.json — попытка раз на 32×32 чанка, удачная только в пиках;
- worldgen/template_pool/mountain_heart/start.json;
- tags/worldgen/biome/has_structure/mountain_heart.json — ванильные пики + пики Terralith (#c:is_mountain/peak);
- loot_table/chests/mountain_heart.json — Сердце + немного аметиста и сырого золота;
- loot_table/items/mountain_heart.json — одно Сердце (для /loot give в проверках).
Гул тайника, спасение от окончательной смерти, сердцебиение и «не больше одного» — в моде (MountainHeart.java).
"""
import gzip
import io
import json
import os
import random
import struct

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "datapacks", "tldb_core", "data", "tldb")
DATA_VERSION = 3955  # 1.21.1
SIZE = (9, 7, 9)
CENTER = (4, 3, 4)
BARREL = (4, 2, 4)


# --- Минимальный писатель NBT ---
def _str(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def _payload(tag, v):
    if tag == 1:
        return struct.pack(">b", v)
    if tag == 3:
        return struct.pack(">i", v)
    if tag == 8:
        return _str(v)
    if tag == 9:
        etype, items = v
        return struct.pack(">bi", etype, len(items)) + b"".join(_payload(etype, i) for i in items)
    if tag == 10:
        out = b""
        for k, (t, val) in v.items():
            out += struct.pack(">b", t) + _str(k) + _payload(t, val)
        return out + b"\x00"
    raise ValueError(tag)


def nbt_file(root):
    raw = struct.pack(">b", 10) + _str("") + _payload(10, root)
    buf = io.BytesIO()
    with gzip.GzipFile(fileobj=buf, mode="wb", mtime=0) as g:
        g.write(raw)
    return buf.getvalue()


def S(v):
    return (8, v)


def C(d):
    return (10, d)


# --- Шаблон пещерки ---
def chamber():
    def d(x, y, z):
        return ((x - CENTER[0]) / 3.5) ** 2 + ((y - CENTER[1]) / 2.5) ** 2 + ((z - CENTER[2]) / 3.5) ** 2

    cells = {}
    inside = {(x, y, z) for x in range(SIZE[0]) for y in range(SIZE[1]) for z in range(SIZE[2])
              if y >= 2 and d(x, y, z) <= 0.75}
    for x in range(SIZE[0]):
        for y in range(SIZE[1]):
            for z in range(SIZE[2]):
                p = (x, y, z)
                if p in inside:
                    cells[p] = ("minecraft:air", {})
                elif d(x, y, z) <= 1.6:
                    near = any((x + dx, y + dy, z + dz) in inside
                               for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)))
                    cells[p] = ("minecraft:amethyst_block" if near else "minecraft:calcite", {})
    rnd = random.Random(7)
    floor = sorted(p for p in inside if p[1] == 2 and p != BARREL and (p[0], 1, p[2]) not in inside)
    for p in rnd.sample(floor, 4):
        cells[p] = ("minecraft:amethyst_cluster", {"facing": "up", "waterlogged": "false"})
    cells[BARREL] = ("minecraft:barrel", {"facing": "up", "open": "false"})

    palette, index, blocks = [], {}, []
    for p, (name, props) in sorted(cells.items()):
        key = (name, tuple(sorted(props.items())))
        if key not in index:
            index[key] = len(palette)
            entry = {"Name": S(name)}
            if props:
                entry["Properties"] = C({k: S(v) for k, v in props.items()})
            palette.append(entry)
        b = {"state": (3, index[key]), "pos": (9, (3, list(p)))}
        if name == "minecraft:barrel":
            # NeoForgeData — постоянные данные блока NeoForge: метка «бочка тайника» (MountainHeart.inCache).
            b["nbt"] = C({"id": S("minecraft:barrel"), "LootTable": S("tldb:chests/mountain_heart"),
                          "NeoForgeData": C({"tldb_cache": (1, 1)})})
        blocks.append(b)
    return {
        "DataVersion": (3, DATA_VERSION),
        "size": (9, (3, list(SIZE))),
        "palette": (9, (10, palette)),
        "blocks": (9, (10, blocks)),
        "entities": (9, (10, [])),
    }


# --- Предмет ---
def txt(text, color, italic=False):
    return json.dumps({"text": text, "color": color, "italic": italic}, ensure_ascii=False)


HEART = {"type": "minecraft:item", "name": "minecraft:heart_of_the_sea", "functions": [
    {"function": "minecraft:set_components", "components": {
        "minecraft:custom_name": txt("Сердце горы", "gold"),
        "minecraft:lore": [txt("Тёплое. Будто ждёт.", "gray", True)],
        "minecraft:rarity": "rare",
        "minecraft:max_stack_size": 1,
        "minecraft:custom_model_data": 3,
        "minecraft:custom_data": {"tldb_heart": True},
    }}]}


def w(rel, obj):
    p = os.path.join(DATA, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    if isinstance(obj, bytes):
        open(p, "wb").write(obj)
    else:
        open(p, "w", encoding="utf-8").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


def main():
    w("structure/mountain_heart/chamber.nbt", nbt_file(chamber()))
    w("worldgen/template_pool/mountain_heart/start.json", {
        "fallback": "minecraft:empty",
        "elements": [{"weight": 1, "element": {
            "element_type": "minecraft:single_pool_element", "location": "tldb:mountain_heart/chamber",
            "processors": "minecraft:empty", "projection": "rigid"}}]})
    w("worldgen/structure/mountain_heart.json", {
        "type": "minecraft:jigsaw",
        "biomes": "#tldb:has_structure/mountain_heart",
        "step": "underground_structures",
        "spawn_overrides": {},
        "terrain_adaptation": "encapsulate",
        "start_pool": "tldb:mountain_heart/start",
        "size": 1,
        "start_height": {"absolute": -30},
        "project_start_to_heightmap": "WORLD_SURFACE_WG",
        "max_distance_from_center": 16,
        "use_expansion_hack": False})
    w("worldgen/structure_set/mountain_heart.json", {
        "structures": [{"structure": "tldb:mountain_heart", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 32, "separation": 12, "salt": 73519201}})
    w("tags/worldgen/biome/has_structure/mountain_heart.json", {"values": [
        "minecraft:jagged_peaks", "minecraft:frozen_peaks", "minecraft:stony_peaks",
        {"id": "#c:is_mountain/peak", "required": False}]})
    w("loot_table/chests/mountain_heart.json", {"type": "minecraft:chest", "pools": [
        {"rolls": 1, "entries": [HEART]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:amethyst_shard", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}]}]},
        {"rolls": {"type": "minecraft:uniform", "min": 0, "max": 1}, "entries": [
            {"type": "minecraft:item", "name": "minecraft:raw_gold", "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]}]}]})
    w("loot_table/items/mountain_heart.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [HEART]}]})
    print("ok")


if __name__ == "__main__":
    main()
