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
    potion, overlay = load(z, "potion"), load(z, "potion_overlay")
    phial(potion, overlay, 1).save(os.path.join(OUT, "phial.png"))
    phial(potion, overlay, 0.5).save(os.path.join(OUT, "phial_half.png"))
    phial(potion, overlay, 0).save(os.path.join(OUT, "phial_empty.png"))
    print("ok:", sorted(os.listdir(OUT)))


if __name__ == "__main__":
    main(sys.argv[1])
