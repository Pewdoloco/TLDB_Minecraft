"""Релизная сборка — отдельно от рабочей (dev) копии. Рабочие клиент и сервер не трогает.

  python -I scripts/release.py server --output <папка> — собрать или обновить релизный сервер
  python -I scripts/release.py client --output <папка> — архив для импорта в CurseForge
  python -I scripts/release.py all --output <папка>    — и то и другое

Источник — то же, что раскладывает modsync: моды по mods.lock.json и mods_local/, конфиги рабочей копии
(проверены в игре) с config/ проекта поверх dev-файлов, датапаки datapacks/ без datapacks/dev.

Сервер. Первый раз: копия движка (libraries, run.bat, …) и чистые настройки (командные блоки выключены);
мир создастся при первом старте. Повторно: обновляет только моды, конфиги и датапаки; мир не трогает —
новые механики приходят в существующий мир (кроме генерации: новые структуры/руды — только в новых чанках).
"""
import argparse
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
BASELINE_CONFIG_OVERRIDES = ()
FROM_BASELINE = False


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


def release_config(live, dst, side):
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
    if side == "server":
        for rel in BASELINE_CONFIG_OVERRIDES:
            target = dst / rel
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(ROOT / "config" / rel, target)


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
            if FROM_BASELINE and f == "ops.json":
                continue
            if (WORK_SERVER / f).exists():
                shutil.copy2(WORK_SERVER / f, s / f)
        if FROM_BASELINE:
            shutil.copy2(ROOT / "server" / "run.bat", s / "run.bat")
        props = (WORK_SERVER / "server.properties").read_text(encoding="utf-8")
        props = re.sub(r"(?m)^enable-command-block=.*$", "enable-command-block=false", props)
        props = re.sub(r"(?m)^level-name=.*$", "level-name=world", props)
        props = re.sub(r"(?m)^level-seed=.*$", "level-seed=", props)
        (s / "server.properties").write_text(props, encoding="utf-8")
    else:
        print(f"Обновляю релизный сервер (мир не трогаю): {s}")
    n = sync_mods(s / "mods", "server")
    release_config(WORK_SERVER / "config", s / "config", "server")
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
    release_config(WORK_CLIENT / "config", ov / "config", "client")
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
    # Language/resource-pack order; keep the new editor from sharing Iris's default K shortcut.
    equipment_key = "key_key.enhancedequipmentdisplay.open_config:key.keyboard.unknown\n" if any(
        m["slug"] == "enhanced-equipment-display" for m in PACK["mods"]) else ""
    (ov / "options.txt").write_text(f"lang:ru_ru\n{line}\nincompatibleResourcePacks:[]\n{equipment_key}", encoding="utf-8")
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


def main():
    global REL, WORK_SERVER, WORK_CLIENT, VERSION, BASELINE_CONFIG_OVERRIDES, FROM_BASELINE
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("command", nargs="?", choices=("server", "client", "all"), default="all")
    parser.add_argument("--baseline", type=Path, help="существующий комплект с server/ и client/overrides/")
    parser.add_argument("--output", type=Path, required=True, help="каталог финального комплекта")
    parser.add_argument("--version", help="версия в клиентском манифесте и имени архива")
    parser.add_argument("--server-config", action="append", type=Path, default=[],
                        help="путь внутри config/, который нужно наложить на серверный конфиг исходного релиза")
    args = parser.parse_args()
    if args.baseline:
        if not args.output:
            parser.error("--baseline требует --output")
        baseline = args.baseline.resolve()
        output = args.output.resolve()
        if output == baseline or output.is_relative_to(baseline) or baseline.is_relative_to(output):
            parser.error("выходной каталог и исходный релиз должны быть разными")
        if output.exists():
            parser.error("--baseline требует новый выходной каталог")
        WORK_SERVER = baseline / "server"
        WORK_CLIENT = baseline / "client" / "overrides"
        FROM_BASELINE = True
        for relative in args.server_config:
            source = (ROOT / "config" / relative).resolve()
            if relative.is_absolute() or ".." in relative.parts or not source.is_relative_to(ROOT / "config") or not source.is_file():
                parser.error(f"не найден файл внутри config/: {relative}")
        BASELINE_CONFIG_OVERRIDES = args.server_config
    elif args.server_config:
        parser.error("--server-config требует --baseline")
    if args.output:
        REL = args.output.resolve()
    if args.version:
        if not re.fullmatch(r"[0-9]+(?:\.[0-9]+)*(?:[-+][A-Za-z0-9.-]+)?", args.version):
            parser.error("некорректный формат версии")
        VERSION = args.version
    if args.command in ("server", "all"):
        server()
    if args.command in ("client", "all"):
        client()
    if FROM_BASELINE and args.command in ("server", "all"):
        host_guide = (ROOT / "docs" / "HOST_INSTALL.txt").read_text(encoding="utf-8")
        (REL / "Как запустить сервер.txt").write_text(host_guide, encoding="utf-8")


if __name__ == "__main__":
    main()
