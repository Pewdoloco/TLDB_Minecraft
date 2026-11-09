"""Толкиновские находки (пункт 8): уникальные предметы, карта к древнему городу, летописи.

    python -I scripts/gen_uniques.py

Пишет в datapacks/tldb_core/data/:
- tldb/loot_table/unique/*.json — предметы (ванильные, со своим именем, легендой, свойствами); уникальные несут
  custom_data {tldb_unique:id} — мод (UniqueLoot) выпускает каждый один раз на мир.
- tldb/loot_table/finds/{deep_unique,gate_map,chronicle}.json — что выпадает (один предмет из набора).
- tldb/trim_pattern/ithil.json, tldb/trim_material/ithil.json — вид кольчуги «лунного серебра».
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
# Второй комплект — «лунного серебра»: те же свойства, кольца чуть голубее (отделка tldb:ithil, перекрывает кольчугу
# целиком; текстуры — gen_textures.py). Бонус — от 2 частей любого из комплектов вперемешку (MithrilSet в моде).
ITHIL_LORE = ("Бледна, как луна сквозь туман.", "Её ковали в пару иной кольчуге —", "порознь они не молчат так, как вместе.")
ITHIL = {
    "ithil_helmet": ("minecraft:chainmail_helmet", "head", 3, 2, "Шлем лунного серебра"),
    "ithil_chestplate": ("minecraft:chainmail_chestplate", "chest", 8, 2, "Кольчуга лунного серебра"),
    "ithil_leggings": ("minecraft:chainmail_leggings", "legs", 6, 2, "Поножи лунного серебра"),
    "ithil_boots": ("minecraft:chainmail_boots", "feet", 3, 2, "Сапоги лунного серебра"),
}
UNIQUE = {}
for uid, (item, slot, a, t, name) in MITHRIL.items():
    UNIQUE[uid] = item_table(item, {
        "minecraft:custom_name": txt(name, "aqua"),
        "minecraft:lore": lore(*MITHRIL_LORE),
        "minecraft:rarity": "epic",
        "minecraft:max_damage": 1600,
        "minecraft:attribute_modifiers": armor(slot, a, t),
        "minecraft:custom_data": {"tldb_unique": uid},
    })
for uid, (item, slot, a, t, name) in ITHIL.items():
    UNIQUE[uid] = item_table(item, {
        "minecraft:custom_name": txt(name, "#C4CCF2"),
        "minecraft:lore": lore(*ITHIL_LORE),
        "minecraft:rarity": "epic",
        "minecraft:max_damage": 1600,
        "minecraft:attribute_modifiers": armor(slot, a, t),
        "minecraft:trim": {"pattern": "tldb:ithil", "material": "tldb:ithil", "show_in_tooltip": False},
        "minecraft:custom_model_data": 1,
        "minecraft:custom_data": {"tldb_unique": uid},
    })

# Отделка «лунного серебра»: не делается на столе кузнеца (нет рецепта), только у найденных частей.
TRIM_PATTERN = {"asset_id": "tldb:ithil", "decal": False, "description": {"text": "Лунное серебро"},
                "template_item": "minecraft:barrier"}
TRIM_MATERIAL = {"asset_name": "tldb_ithil", "description": {"text": "Лунное серебро", "color": "#C4CCF2"},
                 "ingredient": "minecraft:barrier", "item_model_index": 0.05}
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

# Глубже (ниже Y −32): клинок, что мерцает рядом с Cave Dweller (DwellerBlade в моде).
UNIQUE_DEEPER = {"dweller_blade": item_table("minecraft:iron_sword", {
    "minecraft:custom_name": txt("Клинок, что помнит тьму", "aqua"),
    "minecraft:lore": lore("Выкован для тех, кто спускался глубже всех.", "Говорят, он не спит, когда спит хозяин."),
    "minecraft:rarity": "epic",
    "minecraft:max_damage": 2500,
    "minecraft:attribute_modifiers": {"modifiers": [
        {"type": "minecraft:generic.attack_damage", "id": "minecraft:base_attack_damage", "amount": 7,
         "operation": "add_value", "slot": "mainhand"},
        {"type": "minecraft:generic.attack_speed", "id": "minecraft:base_attack_speed", "amount": -2.4,
         "operation": "add_value", "slot": "mainhand"}], "show_in_tooltip": True},
    "minecraft:enchantment_glint_override": False,
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "dweller_blade", "tldb_no_enchant": True},
}),
    # Фиал звёздного света (Phial в моде): свет в руке; ПКМ полным — изгнать Cave Dweller; заряд от луны (полоска).
    "phial": item_table("minecraft:heart_of_the_sea", {
        "minecraft:custom_name": txt("Фиал звёздного света", "aqua"),
        "minecraft:lore": lore("Внутри дрожит отблеск далёкой звезды.", "Он помнит ночное небо.",
                               "Тьма, что ходит без звука, не выносит его взгляда."),
        "minecraft:rarity": "epic",
        "minecraft:max_stack_size": 1,
        "minecraft:max_damage": 100,
        "minecraft:damage": 0,
        "minecraft:custom_model_data": 1,
        "minecraft:custom_data": {"tldb_unique": "phial"},
    })}

# Лук Барда (BardBow в моде): один готов раз в 30 с выстрелить чёрной стрелой (урон ×2.5, сквозь щит).
UNIQUE_DEEPER["bard_bow"] = item_table("minecraft:bow", {
    "minecraft:custom_name": txt("Лук Барда", "gold"),
    "minecraft:lore": lore("Чёрный тис с берегов Долгого озера.", "Тетива помнит одну-единственную стрелу."),
    "minecraft:rarity": "epic",
    "minecraft:max_damage": 1200,
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "bard_bow"},
})

# Кирка мастера глубин (DeepRock в моде): алмазная по силе, в глубине без штрафа «крепкой породы»; разбитый ею
# камень там звенит.
UNIQUE_DEEPER["depth_pick"] = item_table("minecraft:diamond_pickaxe", {
    "minecraft:custom_name": txt("Кирка мастера глубин", "gold"),
    "minecraft:lore": lore("Гномья работа, старше любой из здешних шахт.", "Камень у корней гор узнаёт её голос."),
    "minecraft:rarity": "epic",
    "minecraft:max_damage": 2500,
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "depth_pick"},
})

# Чёрная стрела — не уникальная, только находка (1–2 шт.), глубже −32. Летит только из готового Лука Барда.
BLACK_ARROW = {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
    "type": "minecraft:item", "name": "minecraft:arrow",
    "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}},
        {"function": "minecraft:set_components", "components": {
            "minecraft:custom_name": txt("Чёрная стрела", "#8C8C99"),
            "minecraft:lore": lore("Она не подводила ни разу —", "и почти всегда возвращалась."),
            "minecraft:rarity": "rare",
            "minecraft:max_stack_size": 16,
            "minecraft:custom_model_data": 1,
            "minecraft:custom_data": {"tldb_black_arrow": True}}}]}]}]}

# Рог стража (GuardHorn в моде): мобы рядом в страхе 7 с, зато звук слышен на 100 блоков; перезарядка 60 с.
UNIQUE["guard_horn"] = item_table("minecraft:goat_horn", {
    "minecraft:custom_name": txt("Рог стража", "gold"),
    "minecraft:lore": lore("Его голос гонит тьму прочь.", "Но тьма помнит, откуда он прозвучал."),
    "minecraft:rarity": "epic",
    "minecraft:instrument": "minecraft:call_goat_horn",
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "guard_horn"},
})

UNIQUE["deep_ear"] = item_table("minecraft:spyglass", {
    "minecraft:custom_name": txt("Ухо глубин", "gold"),
    "minecraft:lore": lore("Медь помнит голоса камня.", "Приложи — и камень расскажет, кто в нём роет."),
    "minecraft:rarity": "epic",
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "deep_ear"},
})

UNIQUE["lembas_bag"] = item_table("minecraft:leather", {
    "minecraft:custom_name": txt("Свёрток лембаса", "gold"),
    "minecraft:lore": lore("Лёгок, как лист, и сытен, как дом.", "Но не всякую снедь он примет без следа."),
    "minecraft:rarity": "epic",
    "minecraft:max_stack_size": 1,
    "minecraft:max_damage": 40,
    "minecraft:damage": 20,
    "minecraft:custom_model_data": 1,
    "minecraft:custom_data": {"tldb_unique": "lembas_bag"},
})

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
# Летописи — намёки, а не справка: без чисел, названий блоков и прямых правил (игрок познаёт мир сам).
BOOKS = {
    "chronicle_depths": ("Записи десятника", "Десятник Брор", [
        "День третий. Чем ниже уходит штольня, тем злее твари. Наверху они почти ленивы. Внизу — будто ждали нас.",
        "Старики говорят: есть глубина, где камень дышит иначе, а под ней — города, которых никто не строил при нас. Мы туда не пойдём.",
        "Огонь здесь — время. Каждый факел — счёт, который однажды кончится.",
        "Спали только там, где сами заложили ходы и оставили свет. Больше нигде.",
    ]),
    "chronicle_hearing": ("Дневник рудознатца", "Рудознатец Кили", [
        "Ори уронил кирку. Звон ушёл далеко, дальше, чем видно. Они пришли со всех сторон.",
        "Не все из них ходят по ходам. Некоторые прокладывают свои. Камень их не держит — держит лишь то, что рождено глубиной и огнём.",
        "Стекло для них — не стена. Они видят нас, как мы их.",
        "Дерево держит до рассвета. Не дольше.",
    ]),
    "chronicle_dweller": ("Последние страницы", "Неизвестный", [
        "Оно идёт за нами. Без звука. Стены для него — что вода.",
        "Ори бежал, пока не упал, — и оно отстало. Не знаю, устало оно или наскучило ему.",
        "Ночью в дверь постучали. Мы не открыли. Потом — шаги прочь, торопливые, будто стучавший испугался сам.",
        "Свет гаснет.",
    ]),
    "chronicle_letter": ("Письмо брату", "Двалин", [
        "Брат, не ходи за мной. Внизу шипит зелень — и где одна, там и другие.",
        "Говорят, в самой глуби лежат золотые плоды, что возвращают отнятое. Наверху я таких не встречал.",
        "Кости под ногами — не только кости. Кто шёл глубже, нёс с собой больше.",
        "Прощай. Я ухожу к вратам, что на старой карте.",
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

# --- «Свод рун» (не уникальные): три тома о зачарованиях, тексты — scripts/rune_codex.py ---
def _load_codex():
    import importlib.util
    spec = importlib.util.spec_from_file_location("rune_codex", os.path.join(os.path.dirname(os.path.abspath(__file__)), "rune_codex.py"))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


_codex = _load_codex()
CODEX = {}
for cid, (title, entries) in _codex.VOLUMES.items():
    CODEX[cid] = {"type": "minecraft:item", "name": "minecraft:written_book", "functions": [{
        "function": "minecraft:set_components", "components": {
            "minecraft:written_book_content": {"title": title, "author": "Хранитель рун", "generation": 3,
                                               "pages": _codex.pages(entries), "resolved": True},
            "minecraft:lore": lore("Переплёт истёрт, но руны на полях ещё читаются.")}}]}

# --- Наборы находок ---
FINDS = {
    "deep_unique": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:loot_table", "value": f"tldb:unique/{uid}"} for uid in UNIQUE]}]},
    "deeper_unique": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:loot_table", "value": f"tldb:unique/{uid}"} for uid in UNIQUE_DEEPER]}]},
    "gate_map": GATE_MAP,
    "black_arrow": BLACK_ARROW,
    "chronicle": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": list(CHRONICLE.values())}]},
    "rune_codex": {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:loot_table", "value": f"tldb:codex/{cid}"} for cid in CODEX]}]},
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
    # Глубже −32: сундуки 3%, богатые останки 2%.
    "deeper_unique_chests": ("deeper_unique", [tables(*DEEP_CHESTS), below(-32), {"condition": "minecraft:random_chance", "chance": 0.03}]),
    "deeper_unique_corpses": ("deeper_unique", [tables(*RICH_CORPSES), below(-32), {"condition": "minecraft:random_chance", "chance": 0.02}]),
    # Чёрная стрела: глубже −32, сундуки 5%, богатые останки 3%.
    "black_arrow_chests": ("black_arrow", [tables(*DEEP_CHESTS), below(-32), {"condition": "minecraft:random_chance", "chance": 0.05}]),
    "black_arrow_corpses": ("black_arrow", [tables(*RICH_CORPSES), below(-32), {"condition": "minecraft:random_chance", "chance": 0.03}]),
    # Карта к древнему городу: шахты и данжи 6%, останки исследователя 4% (Верхний мир, любая глубина).
    "gate_map_chests": ("gate_map", [tables(*MINE_CHESTS), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.06}]),
    "gate_map_corpses": ("gate_map", [tables("realmrpg_skeletons:blocks/explorer_skeleton"), OVERWORLD,
                                      {"condition": "minecraft:random_chance", "chance": 0.04}]),
    # «Свод рун»: шахты и данжи 5%, пещерные останки 2% (Верхний мир, любая глубина).
    "codex_chests": ("rune_codex", [tables(*MINE_CHESTS), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.05}]),
    "codex_corpses": ("rune_codex", [tables(*CAVE_CORPSES), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.02}]),
    # Летописи: шахты и данжи 8%, пещерные останки 4%.
    "chronicle_chests": ("chronicle", [tables(*MINE_CHESTS), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.08}]),
    "chronicle_corpses": ("chronicle", [tables(*CAVE_CORPSES), OVERWORLD, {"condition": "minecraft:random_chance", "chance": 0.04}]),
}


def main():
    for uid, t in {**UNIQUE, **UNIQUE_DEEPER}.items():
        write(f"tldb/loot_table/unique/{uid}.json", t)
    for cid, entry in CODEX.items():
        write(f"tldb/loot_table/codex/{cid}.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [entry]}]})
    for fid, t in FINDS.items():
        write(f"tldb/loot_table/finds/{fid}.json", t)
    write("tldb/tags/worldgen/structure/on_gate_maps.json", {"values": ["minecraft:ancient_city"]})
    write("tldb/trim_pattern/ithil.json", TRIM_PATTERN)
    write("tldb/trim_material/ithil.json", TRIM_MATERIAL)
    for mid, (find, conds) in MODIFIERS.items():
        write(f"tldb/loot_modifiers/{mid}.json", {"type": "neoforge:add_table", "conditions": conds, "table": f"tldb:finds/{find}"})
    write("neoforge/loot_modifiers/global_loot_modifiers.json",
          {"replace": False, "entries": [f"tldb:{m}" for m in MODIFIERS]})
    print(f"уникальных {len(UNIQUE)}, летописей {len(CHRONICLE)}, модификаторов {len(MODIFIERS)}")


if __name__ == "__main__":
    main()
