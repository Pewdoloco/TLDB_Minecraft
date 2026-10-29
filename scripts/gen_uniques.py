"""Толкиновские находки (пункт 8): уникальные предметы, карта к древнему городу, летописи.

    python -I scripts/gen_uniques.py

Пишет в datapacks/tldb_core/data/:
- tldb/loot_table/unique/*.json — предметы (ванильные, со своим именем, легендой, свойствами); уникальные несут
  custom_data {tldb_unique:id} — мод (UniqueLoot) выпускает каждый один раз на мир.
- tldb/loot_table/finds/{deep_unique,gate_map,chronicle}.json — что выпадает (один предмет из набора).
- tldb/loot_modifiers/*.json + neoforge/loot_modifiers/global_loot_modifiers.json — подмешивание в лут
  (neoforge:add_table): сундуки шахт/данжей/древнего города и останки Fallen Adventurers.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "datapacks", "tldb_core", "data")


def txt(s, color=None, italic=False):
    c = {"text": s, "italic": italic}
    if color:
        c["color"] = color
    return json.dumps(c, ensure_ascii=False)  # в 1.21.1 текст в компонентах — строка JSON


def lore(*lines):
    return [txt(l, "gray", True) for l in lines]


def write(rel, obj):
    p = os.path.join(DATA, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", encoding="utf-8").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


def item_table(item, components, functions=()):
    return {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": item,
        "functions": [{"function": "minecraft:set_components", "components": components}, *functions]}]}]}


def armor(slot, armor_pts, tough, kb=0.0):
    mods = [{"type": "minecraft:generic.armor", "id": f"tldb:mithril_{slot}_armor", "amount": armor_pts,
             "operation": "add_value", "slot": slot},
            {"type": "minecraft:generic.armor_toughness", "id": f"tldb:mithril_{slot}_toughness", "amount": tough,
             "operation": "add_value", "slot": slot}]
    return {"modifiers": mods, "show_in_tooltip": True}


# --- Уникальные: сет кольчуги истинного серебра и топор ---
MITHRIL_LORE = ("Лёгкая, как шёлк, и крепче стали.", "Кольца не звенят — их ковали для тех,", "кто ходит в темноте.")
MITHRIL = {
    "mithril_helmet": ("minecraft:chainmail_helmet", "head", 3, 2, "Шлем истинного серебра"),
    "mithril_chestplate": ("minecraft:chainmail_chestplate", "chest", 8, 2, "Кольчуга истинного серебра"),
    "mithril_leggings": ("minecraft:chainmail_leggings", "legs", 6, 2, "Поножи истинного серебра"),
    "mithril_boots": ("minecraft:chainmail_boots", "feet", 3, 2, "Сапоги истинного серебра"),
}
UNIQUE = {}
for uid, (item, slot, a, t, name) in MITHRIL.items():
    UNIQUE[uid] = item_table(item, {
        "minecraft:custom_name": txt(name, "aqua"),
        "minecraft:lore": lore(*MITHRIL_LORE, "Часть сета (4 предмета)."),
        "minecraft:rarity": "epic",
        "minecraft:max_damage": 1600,
        "minecraft:attribute_modifiers": armor(slot, a, t),
        "minecraft:custom_data": {"tldb_unique": uid},
    })
UNIQUE["king_axe"] = item_table("minecraft:iron_axe", {
    "minecraft:custom_name": txt("Топор короля под горой", "gold"),
    "minecraft:lore": lore("Рукоять стёрта ладонями многих поколений.", "Лезвие так и не затупилось."),
    "minecraft:rarity": "epic",
    "minecraft:max_damage": 2000,
    "minecraft:attribute_modifiers": {"modifiers": [
        {"type": "minecraft:generic.attack_damage", "id": "minecraft:base_attack_damage", "amount": 10,
         "operation": "add_value", "slot": "mainhand"},
        {"type": "minecraft:generic.attack_speed", "id": "minecraft:base_attack_speed", "amount": -3.0,
         "operation": "add_value", "slot": "mainhand"}], "show_in_tooltip": True},
    "minecraft:custom_data": {"tldb_unique": "king_axe"},
}, functions=[{"function": "minecraft:set_enchantments", "enchantments": {"minecraft:unbreaking": 3, "minecraft:efficiency": 3}}])

# --- Карта забытых врат (не уникальная) ---
GATE_MAP = {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
    "type": "minecraft:item", "name": "minecraft:map",
    "functions": [
        {"function": "minecraft:exploration_map", "destination": "tldb:on_gate_maps", "decoration": "minecraft:red_x",
         "zoom": 1, "search_radius": 50, "skip_existing_chunks": False},
        {"function": "minecraft:set_components", "components": {
            "minecraft:custom_name": txt("Карта забытых врат", "gold"),
            "minecraft:lore": lore("Пометка выцвела, но крестик ещё виден.", "Внизу приписка: «глубже, чем ты думаешь»."),
            "minecraft:rarity": "rare"}}]}]}]}

# --- Летописи (не уникальные): атмосфера + правдивые подсказки о механиках сборки ---
BOOKS = {
    "chronicle_depths": ("Записи десятника", "Десятник Брор", [
        "День третий. Спустились ниже первых выработок. Наверху, до черты нуля, ещё терпимо: твари обычные, их немного.",
        "Ниже нуля — большие залы. Твари там крепче и бьют больнее. Ниже сороковой черты — корни мира, древние города. Туда мы не пойдём.",
        "Факелы прогорают. Фонарь держит дольше, но масло кончается. Свет — это время. Считай его.",
        "Освещённый и заложенный камнем отрезок штольни — единственное место, где можно спать. Ставь стены за собой.",
    ]),
    "chronicle_hearing": ("Дневник рудознатца", "Рудознатец Кили", [
        "Они слышат. Шаги, кирку, скрип двери, даже шёпот. Пригнись — и ты тише. Беги — и тебя услышат все.",
        "Некоторые из них копают. Камень, землю, дерево — им всё одно. Но тёмный сланцевый кирпич, полированный чернокамень, железо и обсидиан им не по зубам.",
        "Окно — дыра в стене. Через стекло они видят тебя и ломятся. Глухая стена прячет.",
        "Деревянная дверь — до утра. Железная — навсегда.",
    ]),
    "chronicle_dweller": ("Последние страницы", "Неизвестный", [
        "Оно ходит за нами третий день. Не шумит, не дышит. Камень для него не преграда.",
        "Если оно погналось — не стой. Погоня не вечна: оно отстаёт, если продержаться и уйти далеко.",
        "Стук в дверь ночью — не открывай и не жди. Иногда дверь открывается сама. За ней потом слышны шаги — прочь.",
        "Я больше не могу писать. Свет гаснет.",
    ]),
    "chronicle_letter": ("Письмо брату", "Двалин", [
        "Брат, если найдёшь это — не ходи за мной. Внизу зелёные ходят стаями, по двое-пятеро. Услышишь шипение — беги, не оборачивайся.",
        "Золотое яблоко с зачарованием возвращает утраченное. Такие лежат только глубоко, ниже тридцать второй черты. Наверху их нет.",
        "Под ногами повсюду кости тех, кто шёл раньше. В них бывает добро: глубже — богаче.",
        "Прощай. Я ухожу к древним вратам.",
    ]),
}
CHRONICLE = {}
for bid, (title, author, pages) in BOOKS.items():
    CHRONICLE[bid] = {"type": "minecraft:item", "name": "minecraft:written_book", "functions": [{
        "function": "minecraft:set_components", "components": {
            "minecraft:written_book_content": {"title": title, "author": author, "generation": 3,
                                               "pages": [json.dumps({"text": p}, ensure_ascii=False) for p in pages],
                                               "resolved": True},
            "minecraft:lore": lore("Страницы в пятнах и копоти.")}}]}

# --- Наборы находок ---
FINDS = {
    "deep_unique": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:loot_table", "value": f"tldb:unique/{uid}"} for uid in UNIQUE]}]},
    "gate_map": GATE_MAP,
    "chronicle": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": list(CHRONICLE.values())}]},
}

# --- Куда подмешиваем ---
OVERWORLD = {"condition": "minecraft:location_check", "predicate": {"dimension": "minecraft:overworld"}}


def below(y):
    return {"condition": "minecraft:location_check", "predicate": {"dimension": "minecraft:overworld", "position": {"y": {"max": y}}}}


def tables(*ids):
    return {"condition": "minecraft:any_of", "terms": [{"condition": "neoforge:loot_table_id", "loot_table_id": i} for i in ids]}


MINE_CHESTS = ["minecraft:chests/abandoned_mineshaft", "minecraft:chests/simple_dungeon",
               "mmr:mineshaft/rare"] + [f"mmr:{k}_mineshaft/treasure" for k in
               ("mesa", "snowy", "deep_dark", "mushroom", "dark_oak", "jungle", "desert")] + [
               "betterdungeons:skeleton_dungeon/chests/common", "betterdungeons:zombie_dungeon/chests/common",
               "betterdungeons:zombie_dungeon/chests/special", "betterdungeons:spider_dungeon/chests/egg_room"]
DEEP_CHESTS = ["minecraft:chests/ancient_city"] + MINE_CHESTS
RICH_CORPSES = [f"realmrpg_skeletons:blocks/{b}_skeleton" for b in
                ("unsaved", "headless", "headache", "common", "slain", "duelist", "explorer")]
CAVE_CORPSES = RICH_CORPSES + ["realmrpg_skeletons:blocks/dungeon_crawler_skeleton", "realmrpg_skeletons:blocks/webbed_skeleton"]

MODIFIERS = {
    # Уникальные: глубже нуля. Сундуки 4%, богатые останки 3%.
    "unique_chests": ("deep_unique", [tables(*DEEP_CHESTS), below(0), {"condition": "minecraft:random_chance", "chance": 0.04}]),
    "unique_corpses": ("deep_unique", [tables(*RICH_CORPSES), below(0), {"condition": "minecraft:random_chance", "chance": 0.03}]),
    # Карта к древнему городу: шахты и данжи 6%, останки исследователя 4% (Верхний мир, любая глубина).
    "gate_map_chests": ("gate_map", [tables(*MINE_CHESTS), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.06}]),
    "gate_map_corpses": ("gate_map", [tables("realmrpg_skeletons:blocks/explorer_skeleton"), OVERWORLD,
                                      {"condition": "minecraft:random_chance", "chance": 0.04}]),
    # Летописи: шахты и данжи 8%, пещерные останки 4%.
    "chronicle_chests": ("chronicle", [tables(*MINE_CHESTS), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.08}]),
    "chronicle_corpses": ("chronicle", [tables(*CAVE_CORPSES), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.04}]),
}


def main():
    for uid, t in UNIQUE.items():
        write(f"tldb/loot_table/unique/{uid}.json", t)
    for fid, t in FINDS.items():
        write(f"tldb/loot_table/finds/{fid}.json", t)
    write("tldb/tags/worldgen/structure/on_gate_maps.json", {"values": ["minecraft:ancient_city"]})
    for mid, (find, conds) in MODIFIERS.items():
        write(f"tldb/loot_modifiers/{mid}.json", {"type": "neoforge:add_table", "conditions": conds, "table": f"tldb:finds/{find}"})
    write("neoforge/loot_modifiers/global_loot_modifiers.json",
          {"replace": False, "entries": [f"tldb:{m}" for m in MODIFIERS]})
    print(f"уникальных {len(UNIQUE)}, летописей {len(CHRONICLE)}, модификаторов {len(MODIFIERS)}")


if __name__ == "__main__":
    main()
