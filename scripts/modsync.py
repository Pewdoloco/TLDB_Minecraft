"""Единый источник модов сборки.

  python -I scripts/modsync.py fetch    — скачать недостающие моды из modpack.json в mods/ (Modrinth, проверка sha512),
                                         записать точные версии в mods.lock.json
  python -I scripts/modsync.py deploy   — разложить mods/ в клиент и сервер по полю side
  python -I scripts/modsync.py server   — обновить только рабочий сервер
  python -I scripts/modsync.py client   — обновить только рабочий клиент
  python -I scripts/modsync.py status   — показать расхождения клиента/сервера с lock-файлом

deploy удаляет из клиента/сервера только jar-файлы, которые сам туда положил раньше
(список в mods.lock.json → "deployed"), чужие файлы не трогает.
"""
import hashlib
import io
import json
import zipfile
import shutil
import sys
import urllib.parse
import urllib.request
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
PACK = json.loads((ROOT / "modpack.json").read_text(encoding="utf-8"))
PACK["paths"] = {name: str(ROOT / path) for name, path in PACK["paths"].items()}
LOCK_PATH = ROOT / "mods.lock.json"
MODS = ROOT / "mods"
UA = {"User-Agent": "the-long-dark-below-modsync"}


def load_lock():
    if LOCK_PATH.exists():
        return json.loads(LOCK_PATH.read_text(encoding="utf-8"))
    return {"mods": {}, "deployed": {"client": [], "server": []}}


def save_lock(lock):
    LOCK_PATH.write_text(json.dumps(lock, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")


def api(url):
    return json.load(urllib.request.urlopen(urllib.request.Request(url, headers=UA)))


def cf_latest(kind, slug, file_id=None):
    """CurseForge через CFWidget: новейший файл под нашу версию (для модов — ещё и под загрузчик)."""
    d = api(f"https://api.cfwidget.com/minecraft/{kind}/{slug}")
    loader = {"neoforge": "NeoForge"}.get(PACK["loader"], PACK["loader"])
    files = [f for f in d.get("files", []) if PACK["minecraft"] in f.get("versions", [])
             and (kind != "mc-mods" or loader in f.get("versions", []))]
    if file_id is not None:
        files = [f for f in files if int(f["id"]) == int(file_id)]
    if not files:
        sys.exit(f"!! CF {slug}: нет файла под {PACK['minecraft']}" + (f" с ID {file_id}" if file_id is not None else ""))
    f = max(files, key=lambda x: x["uploaded_at"])
    fid = int(f["id"])
    url = f"https://mediafilez.forgecdn.net/files/{fid // 1000}/{fid % 1000}/{urllib.parse.quote(f['name'])}"
    return {"version": str(fid), "file": f["name"], "url": url}


def fetch():
    lock = load_lock()
    MODS.mkdir(exist_ok=True)
    q = urllib.parse.urlencode({"loaders": json.dumps([PACK["loader"]]),
                                "game_versions": json.dumps([PACK["minecraft"]])})
    for m in PACK["mods"]:
        slug = m["slug"]
        pinned = lock["mods"].get(slug)
        if pinned and (MODS / pinned["file"]).exists():
            continue
        if m.get("cf"):
            info = cf_latest("mc-mods", slug, m.get("cf_file_id"))
            data = urllib.request.urlopen(urllib.request.Request(info["url"], headers=UA)).read()
            if pinned and info["file"] == pinned["file"] and hashlib.sha512(data).hexdigest() != pinned["sha512"]:
                sys.exit(f"!! CF {slug}: sha512 не совпал с закреплённым файлом")
            jar = zipfile.ZipFile(io.BytesIO(data))
            if "META-INF/neoforge.mods.toml" not in jar.namelist() and "META-INF/mods.toml" not in jar.namelist():
                sys.exit(f"!! CF {slug}: в jar нет метаданных NeoForge")
            (MODS / info["file"]).write_bytes(data)
            lock["mods"][slug] = {**info, "sha512": hashlib.sha512(data).hexdigest(), "source": "curseforge", "requires": []}
            print(f"+ {slug:24} {info['file']} (CurseForge)")
            continue
        if "version_id" in m:
            # Ручной пин: мультиверсионные jar (1.21–26.x) помечены как 1.21.1, но новейшие из них на деле не грузятся
            v = api(f"https://api.modrinth.com/v2/version/{m['version_id']}")
        else:
            versions = api(f"https://api.modrinth.com/v2/project/{slug}/version?{q}")
            if not versions:
                sys.exit(f"!! {slug}: нет версии под {PACK['minecraft']} {PACK['loader']}")
            v = versions[0]
        f = next((x for x in v["files"] if x["primary"]), v["files"][0])
        data = urllib.request.urlopen(urllib.request.Request(f["url"], headers=UA)).read()
        if hashlib.sha512(data).hexdigest() != f["hashes"]["sha512"]:
            sys.exit(f"!! {slug}: sha512 не совпал, файл не сохранён")
        jar = zipfile.ZipFile(io.BytesIO(data))
        names = set(jar.namelist())
        manifest = jar.read("META-INF/MANIFEST.MF").decode("utf-8", "replace") if "META-INF/MANIFEST.MF" in names else ""
        # Обычный мод — neoforge.mods.toml; библиотеки/языковые провайдеры (Kotlin for Forge) — FMLModType в манифесте
        if not (names & {"META-INF/neoforge.mods.toml", "META-INF/mods.toml"} or "FMLModType" in manifest):
            sys.exit(f"!! {slug}: в jar нет метаданных NeoForge (только {', '.join(n for n in names if n.endswith('mod.json')) or '—'}), не сохранён")
        (MODS / f["filename"]).write_bytes(data)
        lock["mods"][slug] = {"version": v["version_number"], "file": f["filename"],
                              "url": f["url"], "sha512": f["hashes"]["sha512"],
                              "requires": [d["project_id"] for d in v["dependencies"]
                                           if d["dependency_type"] == "required" and d.get("project_id")]}
        print(f"+ {slug:24} {f['filename']}")
    save_lock(lock)
    fetch_resourcepacks(lock)
    check_deps(lock)


def fetch_resourcepacks(lock):
    """modpack.json → resourcepacks: ресурс-паки с Modrinth (loader minecraft) в resourcepacks_dl/."""
    rp_dir = ROOT / "resourcepacks_dl"
    rp_dir.mkdir(exist_ok=True)
    rps = lock.setdefault("resourcepacks", {})
    q = urllib.parse.urlencode({"loaders": json.dumps(["minecraft"]), "game_versions": json.dumps([PACK["minecraft"]])})
    for r in PACK.get("resourcepacks", []):
        slug = r["slug"]
        if slug in rps and (rp_dir / rps[slug]["file"]).exists():
            continue
        if r.get("cf"):
            info = cf_latest("texture-packs", slug)
            data = urllib.request.urlopen(urllib.request.Request(info["url"], headers=UA)).read()
            (rp_dir / info["file"]).write_bytes(data)
            rps[slug] = {**info, "sha512": hashlib.sha512(data).hexdigest(), "source": "curseforge"}
            print(f"+ rp {slug:22} {info['file']} (CurseForge)")
            continue
        versions = api(f"https://api.modrinth.com/v2/project/{slug}/version?{q}")
        if not versions:
            sys.exit(f"!! resourcepack {slug}: нет версии под {PACK['minecraft']}")
        v = versions[0]
        f = next((x for x in v["files"] if x["primary"]), v["files"][0])
        data = urllib.request.urlopen(urllib.request.Request(f["url"], headers=UA)).read()
        if hashlib.sha512(data).hexdigest() != f["hashes"]["sha512"]:
            sys.exit(f"!! resourcepack {slug}: sha512 не совпал")
        (rp_dir / f["filename"]).write_bytes(data)
        rps[slug] = {"version": v["version_number"], "file": f["filename"], "url": f["url"], "sha512": f["hashes"]["sha512"]}
        print(f"+ rp {slug:22} {f['filename']}")
    save_lock(lock)


def check_deps(lock):
    """Предупреждает о required-зависимостях (по метаданным Modrinth), которых нет в modpack.json."""
    need = {r for m in lock["mods"].values() for r in m.get("requires", [])}
    if not need:
        return
    projects = api("https://api.modrinth.com/v2/projects?" + urllib.parse.urlencode({"ids": json.dumps(sorted(need))}))
    have = {m["slug"] for m in PACK["mods"]}
    for p in projects:
        if p["slug"] not in have:
            users = [s for s, m in lock["mods"].items() if p["id"] in m.get("requires", [])]
            print(f"?? нет зависимости {p['slug']} (нужна: {', '.join(users)}) — проверить, не только ли для Fabric")


def wanted(side):
    lock = load_lock()
    return {lock["mods"][m["slug"]]["file"] for m in PACK["mods"]
            if m["side"] in (side, "both") and m["slug"] in lock["mods"]} | set(local_mods(side))


def local_mods(side=None):
    """Моды не с Modrinth/CurseForge: mods_local/*.jar — на обе стороны (наши, см. build_fixes.py),
    mods_local/client/*.jar — только клиент (сторонние, скачанные вручную). {имя: путь}."""
    found = {p.name: p for p in (ROOT / "mods_local").glob("*.jar")}
    if side in (None, "client"):
        found |= {p.name: p for p in (ROOT / "mods_local/client").glob("*.jar")}
    return found


def deploy(sides=("client", "server")):
    lock = load_lock()
    for side in sides:
        target = Path(PACK["paths"][side]) / "mods"
        target.mkdir(parents=True, exist_ok=True)
        want = wanted(side)
        for old in set(lock["deployed"][side]) - want:
            p = target / old
            if p.exists():
                p.unlink()
                print(f"- {side}: {old}")
        for name in sorted(want):
            src, dst = local_mods().get(name, MODS / name), target / name
            changed = not dst.exists() or dst.stat().st_size != src.stat().st_size
            if not changed and name in local_mods():  # наши jar пересобираются — сравниваем содержимое
                changed = dst.read_bytes() != src.read_bytes()
            if changed:
                shutil.copy2(src, dst)
                print(f"+ {side}: {name}")
        lock["deployed"][side] = sorted(want)
    save_lock(lock)
    deploy_configs(sides)
    if "server" in sides:
        deploy_datapacks()
    if "client" in sides:
        deploy_resourcepacks(lock)


def deploy_resourcepacks(lock):
    target = Path(PACK["paths"]["client"]) / "resourcepacks"
    target.mkdir(parents=True, exist_ok=True)
    for slug, r in lock.get("resourcepacks", {}).items():
        src, dst = ROOT / "resourcepacks_dl" / r["file"], target / r["file"]
        if src.exists() and (not dst.exists() or dst.stat().st_size != src.stat().st_size):
            shutil.copy2(src, dst)
            print(f"+ client resourcepack: {r['file']}")
    for d in sorted((ROOT / "resourcepack").iterdir()):
        if (d / "pack.mcmeta").exists():
            deploy_local_resourcepack(d, target / f"{d.name}.zip")


def deploy_local_resourcepack(src, dst):
    """resourcepack/<пак>/ → <client>/resourcepacks/<пак>.zip; перепаковываем, только если содержимое изменилось."""
    import io, zipfile
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as z:
        for f in sorted(src.rglob("*")):
            if f.is_file():
                info = zipfile.ZipInfo(f.relative_to(src).as_posix(), date_time=(2024, 1, 1, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                z.writestr(info, f.read_bytes())
    data = buf.getvalue()
    if not dst.exists() or dst.read_bytes() != data:
        dst.write_bytes(data)
        print(f"+ client resourcepack: {dst.name}")


def deploy_configs(sides):
    """config/** (+ config_dev/** в dev) поверх config/ клиента и сервера.
    Защита: если файл на месте изменился после нашей прошлой раскладки (игрок в настройках или сам мод
    переписал) — НЕ перезаписываем, а предупреждаем. Забрать изменения в мастер: modsync.py pull <side> <путь>."""
    lock = load_lock()
    deployed = lock.setdefault("deployed_configs", {})
    roots = [ROOT / "config"] + ([ROOT / "config_dev"] if PACK.get("dev") else [])
    for side in sides:
        for src, f in sorted((r, p) for r in roots if r.exists() for p in r.rglob("*") if p.is_file()):
            rel = f.relative_to(src).as_posix()
            dst = Path(PACK["paths"][side]) / "config" / rel
            key = f"{side}:{rel}"
            want = hashlib.sha256(f.read_bytes()).hexdigest()
            if dst.exists():
                have = hashlib.sha256(dst.read_bytes()).hexdigest()
                if have == want:
                    deployed[key] = want
                    continue
                if key in deployed and have != deployed[key]:
                    print(f"!! {side} config: {rel} изменён на месте после раскладки — не трогаю (modsync.py pull {side} {rel})")
                    continue
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(f, dst)
            deployed[key] = want
            print(f"+ {side} config: {rel}{' (dev)' if src.name == 'config_dev' else ''}")
    save_lock(lock)


def pull(side, rel):
    """Забрать изменённый на месте конфиг в мастер-копию проекта."""
    src = Path(PACK["paths"][side]) / "config" / rel
    dst = ROOT / "config" / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(src, dst)
    lock = load_lock()
    lock.setdefault("deployed_configs", {})[f"{side}:{rel}"] = hashlib.sha256(dst.read_bytes()).hexdigest()
    save_lock(lock)
    print(f"pulled {side}:{rel} -> config/{rel}")

def deploy_datapacks():
    """datapacks/<пак> и datapacks/vendor/*.zip → <server>/<level-name>/datapacks (полная замена наших паков)."""
    server = Path(PACK["paths"]["server"])
    props = server / "server.properties"
    level = "world"
    if props.exists():
        for line in props.read_text(encoding="utf-8").splitlines():
            if line.startswith("level-name="):
                level = line.split("=", 1)[1].strip() or level
    target = server / level / "datapacks"
    target.mkdir(parents=True, exist_ok=True)
    src = ROOT / "datapacks"
    packs = [p for p in src.iterdir() if p.is_dir() and (p / "pack.mcmeta").exists()]
    packs += sorted((src / "vendor").glob("*.zip"))
    dev = src / "dev"
    if dev.exists():
        dev_packs = [p for p in dev.iterdir() if p.is_dir() and (p / "pack.mcmeta").exists()]
        if PACK.get("dev"):
            packs += dev_packs
        else:
            for p in dev_packs:  # релизный режим: убрать dev-паки из мира
                if (target / p.name).exists():
                    shutil.rmtree(target / p.name)
                    print(f"- datapack (dev): {p.name}")
    for p in packs:
        dst = target / p.name
        if dst.is_dir():
            shutil.rmtree(dst)
        if p.is_dir():
            shutil.copytree(p, dst)
        else:
            shutil.copy2(p, dst)
        print(f"+ datapack: {p.name}")


def status():
    for side in ("client", "server"):
        target = Path(PACK["paths"][side]) / "mods"
        have = {p.name for p in target.glob("*.jar")} if target.exists() else set()
        want = wanted(side)
        print(f"[{side}] {len(have & want)}/{len(want)} на месте")
        for n in sorted(want - have):
            print(f"   не хватает: {n}")
        for n in sorted(have - want):
            print(f"   лишний (не из modpack.json): {n}")


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "status"
    if cmd == "pull":
        pull(sys.argv[2], sys.argv[3])
    elif cmd in ("client", "server"):
        deploy((cmd,))
    else:
        {"fetch": fetch, "deploy": deploy, "status": status}[cmd]()
