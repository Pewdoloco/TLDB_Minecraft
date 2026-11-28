"""Текстуры толкиновских находок из ванильных (16×16), без чужих картинок.

    python -I scripts/gen_textures.py <путь к клиентскому 1.21.1.jar>

Пишет в resourcepack/tldb_ru/assets/tldb/textures/item/:
- dweller_blade.png — железный меч, воронёная сталь, тёмные руны по долу (обычный вид);
- dweller_blade_lit.png — лезвие светится голубым, руны горят (рядом Cave Dweller);
- guard_horn_pale.png / guard_horn_red.png — рог стража: бледный (протрубил недавно) и красный (следующий раз — ярость);
- mountain_heart.png / mountain_heart_awake.png — сердце горы: тёплый тёмный камень с янтарной жилкой (спит)
  и раскалённое, как угли (у хозяина последнее сердце); *_tired — то же, когда гора устала (недавно спасала);
- deep_ear.png / deep_ear_model.png — «Ухо глубин»: подзорная труба → старая бронза с патиной, линза — тёмное железо
  (иконка и текстура объёмной модели в руке; модель в руке — из «3D Default», если он есть);
- lembas_bag.png / lembas_bag_empty.png — «Свёрток лембаса»: свёрток лембаса в зелёных листьях, перевязанный
  бечёвкой; пустая — развёрнутый лист и развязанная бечёвка (нарисованы по клеткам);
- ithil_*.png — иконки кольчуги «лунного серебра»; надетая — отделка tldb:ithil (trims/models/armor/ithil*.png,
  палитра trims/color_palettes/ithil.png, атлас minecraft/atlases/armor_trims.json);
- bard_bow*.png — «Лук Барда» (обычный и натянутый; *_ready — тёмная тетива: готов к чёрной стреле);
  black_arrow.png — «Чёрная стрела»;
- depth_pick.png — «Кирка мастера глубин»: тёмная гномья сталь с золотыми бликами;
- phial.png / phial_half.png / phial_empty.png — хрустальная склянка с серебряной крышкой: полная звёздного света,
  наполовину, пустая (по заряду).
"""
import io
import os
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "resourcepack", "tldb_ru", "assets", "tldb", "textures", "item")


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def load(z, name):
    return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/item/{name}.png"))).convert("RGBA")


def is_blade(x, y, rgb):
    # Лезвие — диагональ сверху справа; гарда, рукоять и навершие — ниже-левее.
    if (x, y) == (7, 8):
        return True
    return y <= 9 and x >= 6 and x + y >= 14 and rgb != hexc("6b6b6b")


def blade(src, lit):
    im = src.copy()
    if lit:
        pal = {"ffffff": "f0fdff", "d8d8d8": "aef2ff", "bebebe": "4fe0ff", "969696": "7fd8f0",
               "444444": "2b8fb3", "181818": "1a5f7f"}
    else:
        pal = {"ffffff": "dfe7f2", "d8d8d8": "aeb9cc", "bebebe": "4a5a7a", "969696": "8592a8",
               "444444": "2f3a4c", "181818": "141a24"}
    guard = {"444444": "3b4557", "6b6b6b": "6f7c93", "969696": "a3afc4", "181818": "1a1f29"}
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            h = "%02x%02x%02x" % (r, g, b)
            if is_blade(x, y, (r, g, b)) and h in pal:
                im.putpixel((x, y), hexc(pal[h]) + (255,))
            elif not is_blade(x, y, (r, g, b)) and h in guard and y <= 10:
                im.putpixel((x, y), hexc(guard[h]) + (255,))
    return im


def phial(potion, overlay, level):
    """level: 1 — полный, 0.5 — наполовину, 0 — пустой."""
    im = potion.copy()
    cap = {"d46d49": "c8ced8", "a94725": "8a93a3", "973716": "6b7383", "ccafa5": "e6eaf1"}
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            h = "%02x%02x%02x" % (r, g, b)
            if a and h in cap:
                im.putpixel((x, y), hexc(cap[h]) + (255,))
    rows = [y for y in range(16) if any(overlay.getpixel((x, y))[3] for x in range(16))]
    top = rows[0] + round((1 - level) * len(rows)) if level > 0 else 99
    for y in range(16):
        for x in range(16):
            o = overlay.getpixel((x, y))
            if not o[3]:
                continue
            if y >= top:
                v = o[0] / 255.0  # 0.39…1.0 — объём жидкости
                if level >= 1:
                    c = (int(150 + 105 * v), int(205 + 50 * v), 255)
                else:
                    c = (int(110 + 90 * v), int(150 + 70 * v), int(200 + 40 * v))
                im.putpixel((x, y), c + (255,))
            elif level == 0 and o[0] > 200:
                im.putpixel((x, y), (205, 220, 235, 255))  # блик на пустом стекле
    if level >= 1:
        for x, y in ((8, 10), (9, 12), (7, 11)):
            im.putpixel((x, y), (255, 255, 236, 255))  # искры звезды
    return im


def horn(src, mode):
    im = src.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            lum = (r * 0.3 + g * 0.59 + b * 0.11) / 255.0
            if mode == "pale":
                c = tuple(int(v + (238 - v) * 0.6) for v in (r, g, b))
            else:
                c = (int(90 + 165 * lum), int(20 + 60 * lum), int(15 + 45 * lum))
            im.putpixel((x, y), c + (a,))
    return im


HEART_CRACKS = [(7, 3), (7, 4), (6, 5), (7, 6), (8, 7), (8, 8), (9, 9), (8, 10), (9, 11), (10, 12),
                (5, 8), (6, 8), (7, 8), (4, 9), (10, 6), (11, 5), (9, 7)]


def mountain_heart(src, awake, tired=False):
    """Камень с трещинами: спит — серый тёплый камень, жилки тускло-янтарные; проснулось — жилки горят, как магма."""
    im = src.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            lum = (r * 0.3 + g * 0.59 + b * 0.11) / 255.0
            base = (int(50 + 95 * lum), int(46 + 85 * lum), int(44 + 72 * lum))
            if awake:
                base = (int(40 + 70 * lum), int(32 + 50 * lum), int(30 + 40 * lum))
            im.putpixel((x, y), base + (a,))
    for i, (x, y) in enumerate(HEART_CRACKS):
        if not im.getpixel((x, y))[3]:
            continue
        if awake and tired:
            c = (196, 120, 60) if i % 3 == 0 else (150, 80, 40)  # тлеет
        elif awake:
            c = (255, 214, 92) if i % 3 == 0 else (250, 140, 30)
        elif tired:
            c = (104, 92, 80) if i % 3 == 0 else (84, 74, 66)  # остывшие, пепельные
        else:
            c = (176, 118, 52) if i % 3 == 0 else (128, 86, 44)
        im.putpixel((x, y), c + (255,))
    return im


ROOT_PACKS = r"D:\Games\curseforge\Instances\The Long Dark Below\resourcepacks"
MODELS = os.path.join(ROOT, "resourcepack", "tldb_ru", "assets")


def spyglass_models(z, three_d):
    """Подзорная труба: custom_model_data 1 → «Ухо глубин» (иконка и модель в руке). Модель в руке берём из «3D Default»
    (он выше ванили в списке паков, и наш файл её заменяет), иначе — ванильную."""
    import json as _json
    icon = _json.loads(z.read("assets/minecraft/models/item/spyglass.json"))
    icon["overrides"] = [{"predicate": {"custom_model_data": 1}, "model": "tldb:item/deep_ear"},
                         {"predicate": {"custom_model_data": 2}, "model": "tldb:item/deep_ear_active"}]
    hand = _json.loads(z.read("assets/minecraft/models/item/spyglass_in_hand.json"))
    if os.path.exists(three_d):
        tz = zipfile.ZipFile(three_d)
        n = "assets/minecraft/models/item/spyglass_in_hand.json"
        if n in tz.namelist():
            hand = _json.loads(tz.read(n))
    hand["overrides"] = [{"predicate": {"custom_model_data": 1}, "model": "tldb:item/deep_ear_in_hand"},
                         {"predicate": {"custom_model_data": 2}, "model": "tldb:item/deep_ear_active_in_hand"}]
    out = {
        "minecraft/models/item/spyglass.json": icon,
        "minecraft/models/item/spyglass_in_hand.json": hand,
        "tldb/models/item/deep_ear.json": {"parent": "minecraft:item/generated", "textures": {"layer0": "tldb:item/deep_ear"}},
        "tldb/models/item/deep_ear_in_hand.json": {"parent": "minecraft:item/spyglass_in_hand",
                                                    "textures": {"spyglass": "tldb:item/deep_ear_model"}},
        "tldb/models/item/deep_ear_active.json": {"parent": "minecraft:item/generated", "textures": {"layer0": "tldb:item/deep_ear_active"}},
        "tldb/models/item/deep_ear_active_in_hand.json": {"parent": "minecraft:item/spyglass_in_hand",
                                                           "textures": {"spyglass": "tldb:item/deep_ear_model_active"}},
    }
    for rel, obj in out.items():
        q = os.path.join(MODELS, rel)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        open(q, "w", encoding="utf-8").write(_json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


# «Свёрток лембаса» — свёрток лембаса: лепёшки в зелёных листьях, крест-накрест бечёвка (рисунок 16×16, по клеткам).
LEMBAS_FULL = [
    "................",
    ".......tT.......",
    "......t..t......",
    "..oooooTtooooo..",
    ".oLLLLLtTLLLLLo.",
    ".oMMMMMtTMMMMMo.",
    ".oCcMMMtTMMMcCo.",
    ".oCcDDDtTDDDcCo.",
    ".ottttttTttttto.",
    ".oLLLLLtTLLLLLo.",
    ".oMMMMMtTMMMMMo.",
    ".oCcMMMtTMMMcCo.",
    ".oCcDDDtTDDDcCo.",
    ".oDDDDDtTDDDDDo.",
    "..oooooooooooo..",
    "................",
]
LEMBAS_EMPTY = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "...ooooooooo....",
    "..oLLLLLLLLLo...",
    ".oLMMMMMMMMMLo..",
    ".oMMMMDMMMMMMo..",
    ".oDDDDDDDDDDDo..",
    "..ooooooooooo.t.",
    "............tt..",
    "..........tt....",
    "................",
]
LEMBAS_COLORS = {
    "o": (28, 58, 24), "L": (118, 192, 82), "M": (74, 150, 56), "D": (46, 108, 38),
    "C": (214, 166, 104), "c": (168, 120, 70), "t": (206, 190, 146), "T": (150, 134, 96),
}


def lembas_bag(rows):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch in LEMBAS_COLORS:
                im.putpixel((x, y), LEMBAS_COLORS[ch] + (255,))
    return im


def leather_models(z):
    import json as _json
    m = _json.loads(z.read("assets/minecraft/models/item/leather.json"))
    m["overrides"] = [{"predicate": {"custom_model_data": 1}, "model": "tldb:item/lembas_bag"},
                      {"predicate": {"custom_model_data": 1, "damage": 0.99}, "model": "tldb:item/lembas_bag_empty"}]
    out = {"minecraft/models/item/leather.json": m}
    for n in ("lembas_bag", "lembas_bag_empty"):
        out[f"tldb/models/item/{n}.json"] = {"parent": "minecraft:item/generated", "textures": {"layer0": f"tldb:item/{n}"}}
    for rel, obj in out.items():
        q = os.path.join(MODELS, rel)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        open(q, "w", encoding="utf-8").write(_json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


# «Лунное серебро» — второй комплект кольчуги: те же кольца, чуть голубее и светлее.
ITHIL_TINT = (0.93, 0.98, 1.14)
ITHIL_LIFT = 10


def ithil_px(r, g, b):
    return tuple(max(0, min(255, int(c * k) + ITHIL_LIFT)) for c, k in zip((r, g, b), ITHIL_TINT))


def ithil_icon(src):
    im = src.copy()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if a:
                im.putpixel((x, y), ithil_px(r, g, b) + (a,))
    return im


def ithil_armor(z):
    """Надетая броня: отделка tldb:ithil во всю кольчугу. Слои кольчуги → 8 ступеней ключевой палитры отделок,
    а палитра материала tldb_ithil — средняя яркость каждой ступени, подкрашенная (игра красит отделку сама)."""
    import json as _json
    key = Image.open(io.BytesIO(z.read("assets/minecraft/textures/trims/color_palettes/trim_palette.png"))).convert("RGBA")
    keys = [key.getpixel((i, 0)) for i in range(key.width)]
    order = sorted(range(len(keys)), key=lambda i: sum(keys[i][:3]))  # от тёмной к светлой
    layers = {n: Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/models/armor/chainmail_layer_{i}.png"))).convert("RGBA")
              for n, i in (("ithil", 1), ("ithil_leggings", 2))}
    lums = sorted({int(0.3 * r + 0.59 * g + 0.11 * b) for im in layers.values() for (r, g, b, a) in (im.getpixel((x, y)) for y in range(im.height) for x in range(im.width)) if a})
    lo, hi = lums[0], lums[-1]
    sums = [[0, 0] for _ in keys]
    tex_dir = os.path.join(MODELS, "tldb", "textures", "trims", "models", "armor")
    os.makedirs(tex_dir, exist_ok=True)
    for name, im in layers.items():
        out = Image.new("RGBA", im.size, (0, 0, 0, 0))
        for y in range(im.height):
            for x in range(im.width):
                r, g, b, a = im.getpixel((x, y))
                if not a:
                    continue
                l = int(0.3 * r + 0.59 * g + 0.11 * b)
                step = min(len(keys) - 1, (l - lo) * len(keys) // max(1, hi - lo + 1))
                k = order[step]
                sums[k][0] += l
                sums[k][1] += 1
                out.putpixel((x, y), keys[k][:3] + (a,))
        out.save(os.path.join(tex_dir, name + ".png"))
    pal = Image.new("RGBA", key.size, (0, 0, 0, 255))
    for i in range(len(keys)):
        l = sums[i][0] // sums[i][1] if sums[i][1] else lo + (hi - lo) * order.index(i) // (len(keys) - 1)
        pal.putpixel((i, 0), ithil_px(l, l, l) + (255,))
    pal_dir = os.path.join(MODELS, "tldb", "textures", "trims", "color_palettes")
    os.makedirs(pal_dir, exist_ok=True)
    pal.save(os.path.join(pal_dir, "ithil.png"))
    atlas = {"sources": [{"type": "paletted_permutations",
                          "textures": ["tldb:trims/models/armor/ithil", "tldb:trims/models/armor/ithil_leggings"],
                          "palette_key": "trims/color_palettes/trim_palette",
                          "permutations": {"tldb_ithil": "tldb:trims/color_palettes/ithil"}}]}
    q = os.path.join(MODELS, "minecraft", "atlases", "armor_trims.json")
    os.makedirs(os.path.dirname(q), exist_ok=True)
    open(q, "w", encoding="utf-8").write(_json.dumps(atlas, indent=2) + "\n")
    # Иконки: ванильные модели кольчуги + в конце custom_model_data 1 → своя иконка (последнее совпадение побеждает).
    for part in ("helmet", "chestplate", "leggings", "boots"):
        ithil_icon(load(z, f"chainmail_{part}")).save(os.path.join(OUT, f"ithil_{part}.png"))
        m = _json.loads(z.read(f"assets/minecraft/models/item/chainmail_{part}.json"))
        m["overrides"] = m.get("overrides", []) + [{"predicate": {"custom_model_data": 1}, "model": f"tldb:item/ithil_{part}"}]
        for rel, obj in ((f"minecraft/models/item/chainmail_{part}.json", m),
                         (f"tldb/models/item/ithil_{part}.json",
                          {"parent": "minecraft:item/generated", "textures": {"layer0": f"tldb:item/ithil_{part}"}})):
            q = os.path.join(MODELS, rel)
            os.makedirs(os.path.dirname(q), exist_ok=True)
            open(q, "w", encoding="utf-8").write(_json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


# «Лук Барда»: чёрный тис, бронзовая обмотка; тетива светлая жильная, а когда готов к чёрной стреле — тёмная.
BARD_WOOD = {(73, 54, 21): (48, 30, 28), (137, 103, 39): (92, 58, 46), (104, 78, 30): (70, 44, 36), (40, 30, 11): (26, 16, 16)}
BARD_GRIP = {(107, 107, 107): (138, 104, 52), (150, 150, 150): (196, 160, 84)}
BOW_STRING = (68, 68, 68)


def bard_bow(src, ready):
    im = src.copy()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            c = (r, g, b)
            if c == BOW_STRING:
                c = (24, 20, 28) if ready else (150, 142, 124)
            else:
                c = BARD_WOOD.get(c, BARD_GRIP.get(c, c))
            im.putpixel((x, y), c + (a,))
    return im


def black_arrow(src):
    """Наконечник — тёмное железо, древко — чёрное, оперение — тёмно-серое."""
    im = src.copy()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            l = (r * 0.3 + g * 0.59 + b * 0.11) / 255.0
            if r == g == b:
                c = (int(28 + 70 * l), int(28 + 70 * l), int(34 + 80 * l)) if x >= 9 else                     (int(22 + 60 * l), int(22 + 60 * l), int(26 + 66 * l))
            else:
                c = (int(14 + 40 * l), int(11 + 32 * l), int(11 + 30 * l))
            im.putpixel((x, y), c + (a,))
    return im


def bard_models(z):
    import json as _json
    out = {}
    bow = _json.loads(z.read("assets/minecraft/models/item/bow.json"))
    over = bow["overrides"]
    states = [({}, ""), ({"pulling": 1}, "_pulling_0"), ({"pulling": 1, "pull": 0.65}, "_pulling_1"),
              ({"pulling": 1, "pull": 0.9}, "_pulling_2")]
    for cmd, suffix in ((1, ""), (2, "_ready")):
        for pred, st in states:
            name = f"bard_bow{st}{suffix}"
            over.append({"predicate": {"custom_model_data": cmd, **pred}, "model": f"tldb:item/{name}"})
            out[f"tldb/models/item/{name}.json"] = {"parent": "minecraft:item/bow", "textures": {"layer0": f"tldb:item/{name}"}}
            src = load(z, "bow" + st)
            bard_bow(src, cmd == 2).save(os.path.join(OUT, name + ".png"))
    out["minecraft/models/item/bow.json"] = bow
    arrow = _json.loads(z.read("assets/minecraft/models/item/arrow.json"))
    arrow["overrides"] = [{"predicate": {"custom_model_data": 1}, "model": "tldb:item/black_arrow"}]
    out["minecraft/models/item/arrow.json"] = arrow
    out["tldb/models/item/black_arrow.json"] = {"parent": "minecraft:item/generated", "textures": {"layer0": "tldb:item/black_arrow"}}
    black_arrow(load(z, "arrow")).save(os.path.join(OUT, "black_arrow.png"))
    for rel, obj in out.items():
        q = os.path.join(MODELS, rel)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        open(q, "w", encoding="utf-8").write(_json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


# Кирка мастера глубин: алмазная голова → тёмная гномья сталь, самые светлые блики — золото.
DEPTH_PICK = {(8, 37, 32): (24, 24, 30), (14, 63, 54): (50, 50, 58), (39, 178, 154): (112, 114, 126),
              (43, 199, 172): (146, 148, 160), (51, 235, 203): (224, 184, 96)}


def depth_pick(z):
    import json as _json
    im = load(z, "diamond_pickaxe")
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if a:
                im.putpixel((x, y), DEPTH_PICK.get((r, g, b), (r, g, b)) + (a,))
    im.save(os.path.join(OUT, "depth_pick.png"))
    model = _json.loads(z.read("assets/minecraft/models/item/diamond_pickaxe.json"))
    model["overrides"] = [{"predicate": {"custom_model_data": 1}, "model": "tldb:item/depth_pick"}]
    out = {"minecraft/models/item/diamond_pickaxe.json": model,
           "tldb/models/item/depth_pick.json": {"parent": "minecraft:item/handheld", "textures": {"layer0": "tldb:item/depth_pick"}}}
    for rel, obj in out.items():
        q = os.path.join(MODELS, rel)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        open(q, "w", encoding="utf-8").write(_json.dumps(obj, indent=2, ensure_ascii=False) + chr(10))


def deep_ear(src, active=False):
    """Медь → потемневшая бронза с зелёной патиной; линза → тёмное горло. active — «слышит»: патина светится
    бледно-зелёным, в горле — светлая искра."""
    im = src.copy()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            lum = (r * 0.3 + g * 0.59 + b * 0.11) / 255.0
            if (b > g and r > g) or (b > r and g > r):  # линза (бирюзовое стекло) → тёмное горло рожка
                c = (int(40 + 70 * lum), int(42 + 70 * lum), int(48 + 74 * lum))
                if active and lum > 0.7:
                    c = (200, 255, 225)
            elif r > b + 30:  # медь
                patina = (x * 7 + y * 13) % 5 == 0
                c = ((int(120 + 90 * lum), int(220 + 35 * lum), int(170 + 60 * lum)) if active else
                     (int(60 + 80 * lum), int(95 + 90 * lum), int(80 + 70 * lum))) if patina else \
                    (int(90 + 120 * lum), int(70 + 85 * lum), int(40 + 45 * lum))
            else:
                c = (r, g, b)
            im.putpixel((x, y), c + (a,))
    return im


def main(jar):
    z = zipfile.ZipFile(jar)
    os.makedirs(OUT, exist_ok=True)
    sword = load(z, "iron_sword")
    blade(sword, False).save(os.path.join(OUT, "dweller_blade.png"))
    blade(sword, True).save(os.path.join(OUT, "dweller_blade_lit.png"))
    goat = load(z, "goat_horn")
    horn(goat, "pale").save(os.path.join(OUT, "guard_horn_pale.png"))
    horn(goat, "red").save(os.path.join(OUT, "guard_horn_red.png"))
    sea = load(z, "heart_of_the_sea")
    mountain_heart(sea, False).save(os.path.join(OUT, "mountain_heart.png"))
    mountain_heart(sea, True).save(os.path.join(OUT, "mountain_heart_awake.png"))
    mountain_heart(sea, False, True).save(os.path.join(OUT, "mountain_heart_tired.png"))
    mountain_heart(sea, True, True).save(os.path.join(OUT, "mountain_heart_awake_tired.png"))
    deep_ear(load(z, "spyglass")).save(os.path.join(OUT, "deep_ear.png"))
    deep_ear(load(z, "spyglass"), True).save(os.path.join(OUT, "deep_ear_active.png"))
    model_src = load(z, "spyglass_model")
    three_d = os.path.join(ROOT_PACKS, "3D Default 1.20+ v1.16.0.zip")
    if os.path.exists(three_d):
        tz = zipfile.ZipFile(three_d)
        if "assets/minecraft/textures/item/spyglass_model.png" in tz.namelist():
            model_src = Image.open(io.BytesIO(tz.read("assets/minecraft/textures/item/spyglass_model.png"))).convert("RGBA")
    deep_ear(model_src).save(os.path.join(OUT, "deep_ear_model.png"))
    deep_ear(model_src, True).save(os.path.join(OUT, "deep_ear_model_active.png"))
    spyglass_models(z, three_d)
    lembas_bag(LEMBAS_FULL).save(os.path.join(OUT, "lembas_bag.png"))
    lembas_bag(LEMBAS_EMPTY).save(os.path.join(OUT, "lembas_bag_empty.png"))
    leather_models(z)
    ithil_armor(z)
    bard_models(z)
    depth_pick(z)
    diving_textures(z)
    potion, overlay = load(z, "potion"), load(z, "potion_overlay")
    phial(potion, overlay, 1).save(os.path.join(OUT, "phial.png"))
    phial(potion, overlay, 0.5).save(os.path.join(OUT, "phial_half.png"))
    phial(potion, overlay, 0).save(os.path.join(OUT, "phial_empty.png"))
    print("ok:", sorted(os.listdir(OUT)))


def diving_textures(z):
    """Vanilla leather/barrel materials on the original 64x32 armour UVs.

    Only Simple Diving Gear resources are emitted. The helmet UVs and item are
    retained verbatim; no mod JAR, attributes or model geometry are modified.
    Run with <client-1.21.1.jar> --diving-only for a surgical rebuild.
    """
    import json
    from pathlib import Path

    dest = Path(ROOT) / "resourcepack/tldb_ru/assets/simpledivegear"
    textures = dest / "textures/models/armor"
    textures.mkdir(parents=True, exist_ok=True)

    def vanilla(path):
        return Image.open(io.BytesIO(z.read("assets/minecraft/textures/" + path + ".png"))).convert("RGBA")

    def leather(image):
        # The mod has no vanilla leather tint provider, so bake the default dye colour.
        image = image.copy()
        for y in range(image.height):
            for x in range(image.width):
                r, g, b, a = image.getpixel((x, y))
                if a:
                    image.putpixel((x, y), (r * 160 // 255, g * 101 // 255, b * 64 // 255, a))
        return image

    iron = vanilla("models/armor/iron_layer_1")

    def trim(image, box):
        for y in range(box[1], box[3]):
            for x in range(box[0], box[2]):
                if image.getpixel((x, y))[3]:
                    image.putpixel((x, y), iron.getpixel((x, y)))

    with zipfile.ZipFile(Path(ROOT) / "mods/simpledivegear-10.0.0.jar") as mod:
        original = Image.open(io.BytesIO(mod.read(
            "assets/simpledivegear/textures/models/armor/divegear_layer_1.png"))).convert("RGBA")
    outer = original.copy()
    boots = leather(vanilla("models/armor/leather_layer_1"))
    boots.alpha_composite(vanilla("models/armor/leather_layer_1_overlay"))
    trim(boots, (0, 26, 16, 28))
    trim(boots, (4, 30, 8, 32))
    outer.paste(boots.crop((0, 16, 16, 32)), (0, 16))

    # Each box is one standard humanoid body face. Wood remains at vanilla density.
    side, top = vanilla("block/barrel_side"), vanilla("block/barrel_top")
    for box in [(16, 20, 20, 32), (20, 20, 28, 32), (28, 20, 32, 32), (32, 20, 40, 32)]:
        outer.paste(side.resize((box[2] - box[0], 12), Image.Resampling.NEAREST), box[:2])
    for box in [(20, 16, 28, 20), (28, 16, 36, 20)]:
        outer.paste(top.resize((8, 4), Image.Resampling.NEAREST), box[:2])

    legs = leather(vanilla("models/armor/leather_layer_2"))
    legs.alpha_composite(vanilla("models/armor/leather_layer_2_overlay"))
    trim(legs, (16, 20, 40, 21))
    # Small reinforced knee edges, rather than an iron suit.
    for x in (4, 7):
        trim(legs, (x, 25, x + 1, 28))
    assert outer.size == legs.size == (64, 32)
    assert outer.crop((0, 0, 32, 16)).tobytes() == original.crop((0, 0, 32, 16)).tobytes(), "helmet UV changed"
    outer.save(textures / "divegear_layer_1.png")
    legs.save(textures / "divegear_layer_2.png")

    icons = dest / "textures/item"
    icons.mkdir(parents=True, exist_ok=True)
    for native, target in [("leather_leggings", "divelegs"), ("leather_boots", "diveboots")]:
        icon = leather(vanilla("item/" + native))
        icon.alpha_composite(vanilla("item/" + native + "_overlay"))
        # Preserve the vanilla item silhouette; reinforce the waist/cuffs and toes.
        bands = (4, 10) if target == "diveboots" else (2, 7)
        for y in bands:
            for x in range(16):
                if icon.getpixel((x, y))[3]:
                    shade = 150 + ((x + y) % 3) * 22
                    icon.putpixel((x, y), (shade, shade, shade, 255))
        icon.save(icons / (target + ".png"))
    models = dest / "models/item"
    models.mkdir(parents=True, exist_ok=True)
    # Match the worn armour body (8x12x4), not the 16x16x16 barrel block.
    # Minecraft model UVs use 0..16 independently on each axis of the 64x32 atlas.
    tank_model = {
        "parent": "minecraft:block/block",
        "textures": {"tank": "simpledivegear:models/armor/divegear_layer_1",
                     "particle": "minecraft:block/barrel_side"},
        "elements": [{"from": [4, 2, 6], "to": [12, 14, 10], "faces": {
            "north": {"uv": [5, 10, 7, 16], "texture": "#tank"},
            "south": {"uv": [8, 10, 10, 16], "texture": "#tank"},
            "west": {"uv": [4, 10, 5, 16], "texture": "#tank"},
            "east": {"uv": [7, 10, 8, 16], "texture": "#tank"},
            "up": {"uv": [5, 8, 7, 10], "texture": "#tank"},
            "down": {"uv": [7, 8, 9, 10], "texture": "#tank"}}}],
        "display": {
            "gui": {"rotation": [15, 25, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]}}
    }
    (models / "divechest.json").write_text(json.dumps(tank_model, indent=2) + "\n", encoding="utf-8")
    # Armour textures live outside block/ and item/ and are not automatically stitched.
    # Register the existing atlas sprite rather than duplicating its PNG for the item.
    atlas_path = Path(ROOT) / "resourcepack/tldb_ru/assets/minecraft/atlases/blocks.json"
    atlas_path.parent.mkdir(parents=True, exist_ok=True)
    atlas = json.loads(atlas_path.read_text(encoding="utf-8")) if atlas_path.exists() else {"sources": []}
    entry = {"type": "minecraft:single", "resource": "simpledivegear:models/armor/divegear_layer_1"}
    if entry not in atlas["sources"]:
        atlas["sources"].append(entry)
    atlas_path.write_text(json.dumps(atlas, indent=2) + "\n", encoding="utf-8")
    print("ok: Simple Diving Gear vanilla materials; original helmet retained")


if __name__ == "__main__":
    if "--diving-only" in sys.argv[2:]:
        with zipfile.ZipFile(sys.argv[1]) as vanilla_jar:
            diving_textures(vanilla_jar)
    else:
        main(sys.argv[1])
