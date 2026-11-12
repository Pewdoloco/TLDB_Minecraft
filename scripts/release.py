"""Релизная сборка — отдельно от рабочей (dev) копии. Рабочие клиент и сервер не трогает.

  python -I scripts/release.py server   — собрать или обновить релизный сервер: <release>/server
  python -I scripts/release.py client   — архив для друга (импорт в CurseForge): <release>/The Long Dark Below <версия>.zip
  python -I scripts/release.py all      — и то и другое

Источник — то же, что раскладывает modsync: моды по mods.lock.json и mods_local/, конфиги рабочей копии
(проверены в игре) с config/ проекта поверх dev-файлов, датапаки datapacks/ без datapacks/dev.

Сервер. Первый раз: копия движка (libraries, run.bat, …) и чистые настройки (командные блоки выключены);
мир создастся при первом старте. Повторно: обновляет только моды, конфиги и датапаки; мир не трогает —
новые механики приходят в существующий мир (кроме генерации: новые структуры/руды — только в новых чанках).
"""
import json
import re
import shutil
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modsync as ms  # noqa: E402

ROOT, PACK = ms.ROOT, ms.PACK
REL = Path(PACK["paths"]["release"])
WORK_SERVER = Path(PACK["paths"]["server"])
WORK_CLIENT = Path(PACK["paths"]["client"])
VERSION = PACK.get("version", "1.0")
NAME = "The Long Dark Below"
DEV_ONLY = sorted(p.relative_to(ROOT / "config_dev").as_posix()
                  for p in (ROOT / "config_dev").rglob("*") if p.is_file()) if (ROOT / "config_dev").exists() else []


def sync_mods(dst, side):
    dst.mkdir(parents=True, exist_ok=True)
    local = ms.local_mods()
    want = {n: local.get(n, ms.MODS / n) for n in ms.wanted(side)}
    for p in dst.glob("*.jar"):
        if p.name not in want:
            p.unlink()
            print(f"- {side} mod: {p.name}")
    for n, src in sorted(want.items()):
        d = dst / n
        same = d.exists() and d.stat().st_size == src.stat().st_size and (n not in local or d.read_bytes() == src.read_bytes())
        if not same:
            shutil.copy2(src, d)
            print(f"+ {side} mod: {n}")
    return len(want)


def release_config(live, dst):
    """Живые конфиги рабочей копии; файлы из config_dev — заменить релизными из config/ или убрать."""
    if dst.exists():
        shutil.rmtree(dst)
    shutil.copytree(live, dst)
    for rel in DEV_ONLY:
        src = ROOT / "config" / rel
        if src.exists():
            shutil.copy2(src, dst / rel)
        elif (dst / rel).exists():
            (dst / rel).unlink()
            print(f"- config (dev): {rel}")


def release_datapacks(target):
    target.mkdir(parents=True, exist_ok=True)
    src = ROOT / "datapacks"
    packs = [p for p in src.iterdir() if p.is_dir() and (p / "pack.mcmeta").exists()]
    packs += sorted((src / "vendor").glob("*.zip"))
    for p in (src / "dev").iterdir() if (src / "dev").exists() else []:
        if (target / p.name).exists():
            shutil.rmtree(target / p.name)
            print(f"- datapack (dev): {p.name}")
    for p in packs:
        d = target / p.name
        if d.is_dir():
            shutil.rmtree(d)
        if p.is_dir():
            shutil.copytree(p, d)
        else:
            shutil.copy2(p, d)
    print(f"  датапаки: {', '.join(p.name for p in packs)}")


def server():
    s = REL / "server"
    fresh = not (s / "libraries").exists()
    s.mkdir(parents=True, exist_ok=True)
    if fresh:
        print(f"Новый релизный сервер: {s}")
        shutil.copytree(WORK_SERVER / "libraries", s / "libraries")
        for f in ("run.bat", "run.sh", "user_jvm_args.txt", "eula.txt", "ops.json"):
            if (WORK_SERVER / f).exists():
                shutil.copy2(WORK_SERVER / f, s / f)
        props = (WORK_SERVER / "server.properties").read_text(encoding="utf-8")
        props = re.sub(r"(?m)^enable-command-block=.*$", "enable-command-block=false", props)
        props = re.sub(r"(?m)^level-name=.*$", "level-name=world", props)
        props = re.sub(r"(?m)^level-seed=.*$", "level-seed=", props)
        (s / "server.properties").write_text(props, encoding="utf-8")
    else:
        print(f"Обновляю релизный сервер (мир не трогаю): {s}")
    n = sync_mods(s / "mods", "server")
    release_config(WORK_SERVER / "config", s / "config")
    if (WORK_SERVER / "defaultconfigs").exists():
        if (s / "defaultconfigs").exists():
            shutil.rmtree(s / "defaultconfigs")
        shutil.copytree(WORK_SERVER / "defaultconfigs", s / "defaultconfigs")
    level = re.search(r"(?m)^level-name=(.*)$", (s / "server.properties").read_text(encoding="utf-8")).group(1).strip() or "world"
    release_datapacks(s / level / "datapacks")
    print(f"Сервер готов: модов {n}, мир «{level}»{' (создастся при первом старте)' if not (s / level / 'level.dat').exists() else ''}")


def resourcepack_order():
    line = next((l for l in (WORK_CLIENT / "options.txt").read_text(encoding="utf-8").splitlines()
                 if l.startswith("resourcePacks:")), None)
    return line, re.findall(r'"file/([^"]+)"', line or "")


def client():
    c = REL / "client"
    ov = c / "overrides"
    ov.mkdir(parents=True, exist_ok=True)
    n = sync_mods(ov / "mods", "client")
    release_config(WORK_CLIENT / "config", ov / "config")
    if (WORK_CLIENT / "defaultconfigs").exists():
        if (ov / "defaultconfigs").exists():
            shutil.rmtree(ov / "defaultconfigs")
        shutil.copytree(WORK_CLIENT / "defaultconfigs", ov / "defaultconfigs")
    line, packs = resourcepack_order()
    rp = ov / "resourcepacks"
    if rp.exists():
        shutil.rmtree(rp)
    rp.mkdir()
    for f in packs:
        shutil.copy2(WORK_CLIENT / "resourcepacks" / f, rp / f)
    # Только язык и порядок ресурс-паков (tldb_ru — последним, выше всех); остальное игра заполнит сама.
    (ov / "options.txt").write_text(f"lang:ru_ru\n{line}\nincompatibleResourcePacks:[]\n", encoding="utf-8")
    manifest = {
        "minecraft": {"version": PACK["minecraft"], "modLoaders": [{"id": f"neoforge-{PACK['loader_version']}", "primary": True}]},
        "manifestType": "minecraftModpack", "manifestVersion": 1,
        "name": NAME, "version": VERSION, "author": NAME, "files": [], "overrides": "overrides",
    }
    (c / "manifest.json").write_text(json.dumps(manifest, indent=1, ensure_ascii=False), encoding="utf-8")
    howto = (ROOT / "docs" / "FRIEND_INSTALL.txt").read_text(encoding="utf-8")
    zp = REL / f"{NAME} {VERSION}.zip"
    with zipfile.ZipFile(zp, "w", zipfile.ZIP_DEFLATED) as z:
        z.write(c / "manifest.json", "manifest.json")
        z.writestr("Как установить.txt", howto)
        for f in sorted(ov.rglob("*")):
            if f.is_file():
                z.write(f, f.relative_to(c).as_posix())
    (REL / "Как установить.txt").write_text(howto, encoding="utf-8")
    print(f"Клиент для друга: {zp} ({zp.stat().st_size // (1024 * 1024)} МБ, модов {n}, ресурс-паки: {', '.join(packs)})")


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "all"
    if cmd in ("server", "all"):
        server()
    if cmd in ("client", "all"):
        client()
