"""Генерирует dev-датапак tldb_testkit (тестовый полигон). В релиз не входит.

  python -I scripts/gen_testkit.py
Потом: modsync deploy (при "dev": true в modpack.json) и в игре /function tldb_testkit:goto
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PACK = ROOT / "datapacks/dev/tldb_testkit"
F = PACK / "data/tldb_testkit/function"
OX, OY, OZ = 1000, 250, 1000          # угол платформы
SIZE = 64
HEIGHT = 40                            # сколько блоков над платформой очищает «Сброс»
ARENA = f"x={OX},y={OY - 4},z={OZ},dx={SIZE},dy={HEIGHT + 4},dz={SIZE}"


def a(x, y, z):
    return f"{OX + x} {OY + y} {OZ + z}"


def write(name, lines):
    p = F / f"{name}.mcfunction"
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text("\n".join(lines) + "\n", encoding="utf-8")


def house(x0, block, door, window):
    """Дом 9×9 (стены высотой 4, крыша), дверь и окна в северной стене (z=40)."""
    z0 = 40
    out = [
        f"fill {a(x0, 1, z0)} {a(x0 + 8, 5, z0 + 8)} minecraft:air",
        f"fill {a(x0, 1, z0)} {a(x0 + 8, 4, z0 + 8)} {block} hollow",
        f"fill {a(x0, 5, z0)} {a(x0 + 8, 5, z0 + 8)} {block}",
        f"fill {a(x0 + 1, 1, z0 + 1)} {a(x0 + 7, 4, z0 + 7)} minecraft:air",
        f"setblock {a(x0 + 2, 2, z0)} {window}",
        f"setblock {a(x0 + 6, 2, z0)} {window}",
        f"setblock {a(x0, 2, z0 + 4)} {window}",
        f"setblock {a(x0 + 8, 2, z0 + 4)} {window}",
        f"setblock {a(x0 + 4, 1, z0)} {door}[half=lower,facing=north,hinge=left,open=false]",
        f"setblock {a(x0 + 4, 2, z0)} {door}[half=upper,facing=north,hinge=left,open=false]",
    ]
    if door == "minecraft:iron_door":
        # кнопки по обе стороны на соседнем блоке стены — питают дверь через стену
        out += [
            f"setblock {a(x0 + 5, 2, z0 - 1)} minecraft:stone_button[face=wall,facing=north]",
            f"setblock {a(x0 + 5, 2, z0 + 1)} minecraft:stone_button[face=wall,facing=south]",
        ]
    return out


def build_houses():
    lines = ["# Постройки + пол и барьеры (вызывается и кнопкой «Починить постройки»)",
             f"fill {a(0, 0, 0)} {a(SIZE - 1, 0, SIZE - 1)} minecraft:smooth_stone",
             f"fill {a(0, -3, 0)} {a(SIZE - 1, -1, SIZE - 1)} minecraft:air",
             f"fill {a(-1, 0, -1)} {a(SIZE, 5, -1)} minecraft:barrier",
             f"fill {a(-1, 0, SIZE)} {a(SIZE, 5, SIZE)} minecraft:barrier",
             f"fill {a(-1, 0, -1)} {a(-1, 5, SIZE)} minecraft:barrier",
             f"fill {a(SIZE, 0, -1)} {a(SIZE, 5, SIZE)} minecraft:barrier",
             f"kill @e[{ARENA},type=minecraft:item]"]
    lines += house(6, "minecraft:oak_planks", "minecraft:oak_door", "minecraft:glass_pane")
    lines += house(24, "minecraft:stone_bricks", "minecraft:iron_door", "minecraft:glass_pane")
    lines += house(42, "minecraft:deepslate_bricks", "minecraft:iron_door", "minecraft:iron_bars")
    # Загон
    lines += [
        f"fill {a(54, 1, 40)} {a(62, 1, 48)} minecraft:oak_fence hollow",
        f"fill {a(55, 1, 41)} {a(61, 1, 47)} minecraft:air",
        f"setblock {a(58, 1, 40)} minecraft:oak_fence_gate[facing=north,open=false]",
    ]
    return lines


# Пульт: (подпись, строки 2-3, команды)
TAGNEW = f"tag @e[x={OX + 32}.5,y={OY + 1},z={OZ + 22}.5,distance=..0.6,type=!minecraft:player] add tk.new"
SPAWN = TAGNEW + "\n" + f"spreadplayers {OX + 32} {OZ + 22} 0 10 under {OY + 5} false @e[tag=tk.new]"
panel = [
    ("Ночь", "", [f"time set midnight"]),
    ("День", "", [f"time set noon"]),
    ("Зомби x10", "", [f"summon minecraft:zombie {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 10 + [SPAWN]),
    ("Орда", "30 зомби", [f"summon minecraft:zombie {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 30 + [SPAWN]),
    ("Скелеты x5", "", [f"summon minecraft:skeleton {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 5 + [SPAWN]),
    ("Пауки x5", "", [f"summon minecraft:spider {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 5 + [SPAWN]),
    ("Криперы x5", "", [f"summon minecraft:creeper {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 5 + [SPAWN]),
    ("Ядерный", "крипер", [f"summon minecraft:creeper {a(32, 1, 22)} {{Tags:[\"tk.new\",\"tldb.init\"]}}",
                            "execute as @e[tag=tk.new] run function tldb:creepers/make_nuke", SPAWN]),
    ("Корова", "с паразитом", [f"summon minecraft:cow {a(32, 1, 22)} {{Tags:[\"tk.new\",\"tldb.p_checked\"]}}",
                               "execute as @e[tag=tk.new] at @s run function tldb:parasites/attach",
                               f"spreadplayers {OX + 32} {OZ + 22} 0 10 under {OY + 5} false @e[type=minecraft:cow,tag=tk.new]"]),
    ("Дикие коровы", "x5 (шанс 1/20)", [f"summon minecraft:cow {OX + 32}.5 {OY + 1} {OZ + 22}.5"] * 5 + [SPAWN]),
    ("Пещерный", "житель", [f"summon cave_dweller:cave_dweller {OX + 32}.5 {OY + 1} {OZ + 22}.5", SPAWN]),
    ("Шахтёры x3", "камен. кирка", [f"summon minecraft:zombie {a(32, 1, 22)} {{Tags:[\"tk.new\"],HandItems:[{{}},{{id:\"minecraft:stone_pickaxe\",count:1}}],HandDropChances:[0.085f,0.0f],NeoForgeData:{{insanelib:{{nbt_tags:{{enhancedai:{{miner_mobs:{{miner:1b,tool_requirement:\"CORRECT_TOOL_FOR_REQUIRED\"}}}}}}}}}}}}"] * 3 + [SPAWN]),
    ("Убрать", "всех мобов", [f"kill @e[{ARENA},type=!minecraft:player]"]),
    ("Сброс", "полигона", ["function tldb_testkit:reset"]),
]

build = [
    "# Полигон: платформа, барьеры, постройки, пульт. Запускать при загруженной области (forceload).",
    f"fill {a(0, 1, 0)} {a(SIZE - 1, 8, SIZE - 1)} minecraft:air",
    f"fill {a(0, 0, 0)} {a(SIZE - 1, 0, SIZE - 1)} minecraft:smooth_stone",
    f"fill {a(-1, 0, -1)} {a(SIZE, 5, -1)} minecraft:barrier",
    f"fill {a(-1, 0, SIZE)} {a(SIZE, 5, SIZE)} minecraft:barrier",
    f"fill {a(-1, 0, -1)} {a(-1, 5, SIZE)} minecraft:barrier",
    f"fill {a(SIZE, 0, -1)} {a(SIZE, 5, SIZE)} minecraft:barrier",
    "function tldb_testkit:build_houses",
]
for i, (t1, t2, cmds) in enumerate(panel):
    x = 3 + i * 4
    name = f"p/{i + 1:02d}"
    write(name, ["# " + t1 + " " + t2] + cmds + ["tag @e[tag=tk.new] remove tk.new"])
    msgs = json.dumps([json.dumps(t1, ensure_ascii=False), json.dumps(t2, ensure_ascii=False), '""', '""'], ensure_ascii=False)
    build += [
        f"setblock {a(x, 1, 4)} minecraft:command_block[facing=up]{{Command:\"function tldb_testkit:{name}\",auto:0b,TrackOutput:0b}}",
        f"setblock {a(x, 2, 4)} minecraft:stone_button[face=floor,facing=north]",
        f"setblock {a(x, 1, 3)} minecraft:oak_wall_sign[facing=north]{{front_text:{{messages:{msgs.replace(chr(39), chr(92) + chr(39))}}}}}",
    ]
write("build", build)
# Сброс: всё, что поставлено/вскопано на полигоне, убираем (fill — не больше 32768 блоков, поэтому слоями по 8),
# мобов и предметы — тоже, затем строим полигон заново, включая пульт (функция доигрывает до конца,
# даже когда её командный блок уже стёрт).
reset = ["# Сброс полигона в исходное состояние (кнопка пульта)",
         f"kill @e[{ARENA},type=!minecraft:player]"]
for y in range(1, HEIGHT + 1, 8):
    reset.append(f"fill {a(0, y, 0)} {a(SIZE - 1, min(y + 7, HEIGHT), SIZE - 1)} minecraft:air")
reset += [f"fill {a(0, -3, 0)} {a(SIZE - 1, -1, SIZE - 1)} minecraft:air",
          "function tldb_testkit:build",
          f"kill @e[{ARENA},type=minecraft:item]",
          'tellraw @a[distance=..96] {"text":"Полигон сброшен в исходное состояние.","color":"gray"}']
write("reset", reset)
write("build_houses", build_houses())
write("goto", [f"tp @s {OX + 32} {OY + 1} {OZ + 1} 0 0",
               'tellraw @s {"text":"Полигон: пульт перед тобой, постройки в конце платформы. Вернуться: /spawnpoint не меняется — /kill или /tp.","color":"gray"}',
               'tellraw @s {"text":"[Тесты 1.1]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/menu"}}'])
# Телепорты к найденным постройкам (координаты из /locate в мире сервера, 18 окт 2026)
TELEPORTS = {
    "gk_glacierfall_keep": (-7360, 3568), "gk_frostbloom_bastion": (-1456, -9872),
    "gk_high_spur_tower": (-6896, -12640), "gk_shardspire_castle": (-13952, -4688),
    "gk_frozen_onion_fort": (-3312, -11616), "wda_foundry": (-14352, -736),
    "wda_monastery": (-3168, -800), "wda_plague_asylum": (-8800, 27264), "wda_illager_fort": (800, -3984),
}
for name, (x, z) in TELEPORTS.items():
    write(f"tp/{name}", [f"spreadplayers {x} {z} 0 1 false @s",
                         f'tellraw @s {{"text":"{name}: {x} {z}. Назад на полигон: /function tldb_testkit:goto","color":"gray"}}'])
write("tp/list", ['tellraw @s {"text":"Телепорты: ' + ", ".join(TELEPORTS) + ' — /function tldb_testkit:tp/<имя>","color":"gray"}'])

(PACK / "pack.mcmeta").write_text(json.dumps({"pack": {"pack_format": 48, "description": "TLDB test range (dev only)"}}, ensure_ascii=False, indent=2), encoding="utf-8")
print("ok:", len(panel), "buttons")
