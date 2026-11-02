"""AmbientSounds: убрать резкие переходы «с дорожки на дорожку».

    python -I scripts/gen_ambient_fix.py <путь к AmbientSounds_*.jar>

Как устроен мод: звук из нескольких файлов играет текущий файл length тиков (0,05 с), затем
transition шагов сводит его со следующим внахлёст. Если файл кончается раньше — следующий начинается сразу,
на полной громкости, без затухания. У части звуков length нет вовсе (ветер в горах, зима, гроза, птицы джунглей),
у лёгкого ветра — 50–250 с при файлах 60–79 с: файл доходит до конца и начинается заново со стыком.

Пишет оверрайды в resourcepack/tldb_ru/assets/ambientsounds/basic/{regions,sound_collections}/ — только файлы,
где есть что править: length + transition укладываются в самый короткий файл звука (с запасом 2 с); случайный старт с середины файла выключаем в ambientsounds-client.json.
Звуки с паузами (pause — птицы, волки) и из одного файла не трогаем. Отдельно: гроза под землёй (storm.away) — только у самой поверхности. Перезапускать после обновления мода.
"""
import json
import os
import struct
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "resourcepack", "tldb_ru", "assets", "ambientsounds", "basic")
STEP = 0.05      # секунд в шаге AmbientSounds (fastTick — каждый тик клиента)
MARGIN = 40      # шагов запаса до конца файла (2 с)
DEFAULT_TR = 200  # 10 с перехода, если не задан


def main(jar):
    z = zipfile.ZipFile(jar)
    names = set(z.namelist())
    events = json.loads(z.read("assets/ambientsounds/sounds.json"))

    def seconds(ev):
        ns, p = ev.split(":")
        ent = events.get(p)
        if not ent:
            return None
        s = ent["sounds"][0]
        s = s["name"] if isinstance(s, dict) else s
        n2, p2 = s.split(":") if ":" in s else (ns, s)
        path = f"assets/{n2}/sounds/{p2}.ogg"
        if path not in names:
            return None
        b = z.read(path)
        granule = struct.unpack("<q", b[b.rfind(b"OggS") + 6:][:8])[0]
        j = b.find(b"\x01vorbis")
        rate = struct.unpack("<I", b[j + 12:j + 16])[0]
        return granule / rate

    changed = []
    for n in sorted(names):
        sub = next((d for d in ("regions/", "sound_collections/") if n.startswith("assets/ambientsounds/basic/" + d)), None)
        if not sub or not n.endswith(".json"):
            continue
        d = json.loads(z.read(n))
        touched = False
        for s in d.get("sounds", []):
            files = s.get("files", [])
            if len(files) < 2 or "pause" in s:
                continue
            durs = [seconds(f) for f in files]
            if None in durs:
                continue
            shortest = int(min(durs) / STEP)
            tr = min(s.get("transition", DEFAULT_TR), shortest // 3)
            cap = shortest - tr - MARGIN
            length = s.get("length")
            if length and length.get("max", 0) <= cap:
                continue
            lo = min(length["min"], cap) if length else cap // 2
            s["length"] = {"min": max(cap // 2, lo), "max": cap}
            s["transition"] = min(s.get("transition", tr), tr)
            touched = True
            changed.append(f"{n.split('/')[-1][:-5]}/{s['name']}: файлы {[round(x) for x in durs]} с -> "
                           f"звучит {s['length']['min'] * STEP:.0f}–{cap * STEP:.0f} с, переход {tr * STEP:.0f} с")
        if os.path.basename(n) == "storm.away.json":
            # Приглушённая гроза «из-под крыши» по умолчанию слышна до 30 блоков под поверхностью — в глухой
            # пещере это странно. Оставляем её под навесом и у входа: тише с 4 блоков вглубь, тишина с 12.
            d["relative-height"] = {"min": -12, "fade": 8}
            touched = True
            changed.append("storm.away: гроза под землёй до -12 бл. (было -30)")
        if touched:
            dst = os.path.join(OUT, sub, os.path.basename(n))
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            open(dst, "w", encoding="utf-8").write(json.dumps(d, indent=4, ensure_ascii=False) + "\n")
    print("\n".join(changed))


if __name__ == "__main__":
    main(sys.argv[1])
