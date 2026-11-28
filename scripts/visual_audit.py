"""Audit installed visual packs, fetch shader candidates, and measure test screenshots.

python -I -B scripts/visual_audit.py --fetch
python -I -B scripts/visual_audit.py --screenshots
Reports go to scratch/graphics. Shader source checks are preliminary evidence.
"""
import argparse
import collections
import hashlib
import io
import json
import re
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PACK = json.loads((ROOT / "modpack.json").read_text(encoding="utf-8"))
CLIENT = Path(PACK["paths"]["client"])
OUT = ROOT / "scratch/graphics"


def request(url):
    req = urllib.request.Request(url, headers={"User-Agent": "TLDB-visual-audit/1.0"})
    with urllib.request.urlopen(req, timeout=60) as response:
        return response.read()


def fetch():
    candidates = OUT / "candidates"
    candidates.mkdir(parents=True, exist_ok=True)
    manifest = []
    for slug in ("simplicissimus", "makeup-ultra-fast-shaders"):
        versions = json.loads(request(f"https://api.modrinth.com/v2/project/{slug}/version"))
        compatible = [v for v in versions if "1.21.1" in v["game_versions"]]
        version = next(iter(compatible or versions))
        file = next((f for f in version["files"] if f.get("primary")), version["files"][0])
        path = candidates / file["filename"]
        data = path.read_bytes() if path.exists() else request(file["url"])
        if hashlib.sha512(data).hexdigest() != file["hashes"]["sha512"]:
            raise ValueError(f"SHA512 mismatch: {path.name}")
        with zipfile.ZipFile(io.BytesIO(data)) as archive:
            if archive.testzip() is not None:
                raise ValueError(f"Bad shader ZIP: {path.name}")
        path.write_bytes(data)
        manifest.append({"project": slug, "version": version["version_number"], "file": path.name,
                         "url": file["url"], "sha512": file["hashes"]["sha512"],
                         "declares_1.21.1": bool(compatible)})
    project = json.loads(request("https://api.cfwidget.com/minecraft/shaders/vanilla-plus-shader"))
    file = max(project["files"], key=lambda f: f["uploaded_at"])
    fid = int(file["id"])
    name = file["name"]
    import urllib.parse
    url = f"https://mediafilez.forgecdn.net/files/{fid // 1000}/{fid % 1000:03d}/{urllib.parse.quote(name)}"
    path = candidates / name
    data = path.read_bytes() if path.exists() else request(url)
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        if archive.testzip() is not None:
            raise ValueError(f"Bad shader ZIP: {name}")
    path.write_bytes(data)
    manifest.append({"project": "vanilla-plus-shader", "version": str(fid), "file": name,
                     "url": url, "sha512": hashlib.sha512(data).hexdigest()})
    (OUT / "candidates.json").write_text(json.dumps(manifest, indent=2), encoding="utf-8")
    return manifest


def shaders():
    reports = []
    for path in sorted((OUT / "candidates").glob("*.zip")):
        uses = []
        options = []
        with zipfile.ZipFile(path) as archive:
            for name in archive.namelist():
                if not name.endswith((".fsh", ".vsh", ".glsl", ".properties")):
                    continue
                for line in archive.read(name).decode("utf-8", "replace").splitlines():
                    if re.search(r"texture(?:2D)?\s*\(\s*lightmap\b", line):
                        uses.append({"file": name, "line": line.strip()[:200]})
                    if re.search(r"^\s*#\s*define\s+\w*(EXPOSURE|BLOOM|AMBIENT|MIN_LIGHT|CAVE_LIGHT|SATURATION)\w*", line, re.I):
                        options.append({"file": name, "line": line.strip()[:200]})
        reports.append({"file": path.name, "lightmap_samples": uses[:20], "lighting_options": options[:60],
                        "render_test": "pending", "note": "Source matches alone do not prove darkness compatibility."})
    return reports


def supplemental_candidates():
    """Keep original user-proposed packs; a sidecar changes only Spook's options."""
    candidates = OUT / "candidates"
    candidates.mkdir(parents=True, exist_ok=True)
    records = []
    for name, fid, slug in (
        ("LowWater.zip", 7126972, "low-water"),
        ("optimism.zip", 5897652, "optimism-shader"),
        ("Spooklementary_v2.0.4.zip", 7296591, "spooklementary"),
    ):
        url = f"https://mediafilez.forgecdn.net/files/{fid // 1000}/{fid % 1000:03d}/{name}"
        path = candidates / name
        data = path.read_bytes() if path.exists() else request(url)
        with zipfile.ZipFile(io.BytesIO(data)) as archive:
            if archive.testzip() is not None:
                raise ValueError(f"Bad shader ZIP: {name}")
        path.write_bytes(data)
        records.append({"file": name, "url": url,
                        "page": f"https://www.curseforge.com/minecraft/shaders/{slug}/files/{fid}",
                        "sha256": hashlib.sha256(data).hexdigest(),
                        "render_test": "pending", "original_unmodified": True})
    # Pixelated blocklight is deliberately off: assess shadow pixels without
    # adding another quantization of the gradual More Darkness light transition.
    settings = {
        "PIXELATED_SHADOWS": "true", "PIXELATED_BLOCKLIGHT": "false",
        "PIXELATED_AO": "false", "PIXEL_SCALE": "1",
        "BLOCKLIGHT_FLICKERING": "0", "HAND_BLOCKLIGHT_FLICKERING": "0",
        "RANDOM_EFFECTS": "false", "PLAYER_MOOD_EFFECTS": "false",
        "EYES": "false", "BLOOD_MOON": "0", "CAVE_LIGHTING": "0",
        "DISTANCE_MIN_LIGHT": "0", "BLOOM_ENABLED": "-1",
        "MOTION_BLUR_EFFECT": "-1", "WORLD_BLUR": "0",
        "GENERATED_NORMALS": "false", "COATED_TEXTURES": "false",
        "ENTITY_GN_AND_CT": "false", "NORMAL_MAP_STRENGTH": "0",
        "GLOWING_ORE_MASTER": "0", "GLOWING_AMETHYST": "0",
        "GLOWING_LICHEN": "0", "COLORED_LIGHTING": "0",
        "XLIGHT_R": "0.75", "XLIGHT_G": "1.20", "XLIGHT_B": "1.50", "XLIGHT_I": "0.90",
    }
    with zipfile.ZipFile(candidates / "Spooklementary_v2.0.4.zip") as archive:
        common = archive.read("shaders/lib/common.glsl").decode("utf-8")
        for key, value in settings.items():
            match = re.search(r"^\s*(?://)?#define\s+" + re.escape(key) + r"(?:\s+(.*))?$", common, re.M)
            if not match:
                raise ValueError(f"Missing Spooklementary option: {key}")
            if value not in ("true", "false"):
                declaration = match.group(1) or ""
                choices = re.search(r"//\[([^\]]+)\]", declaration)
                default = declaration.split("//", 1)[0].strip()
                if choices and value != default and value not in choices.group(1).split():
                    raise ValueError(f"Unsupported Spooklementary value: {key}={value}")
    (candidates / "Spooklementary_v2.0.4.zip.txt").write_text(
        "".join(f"{key}={value}\n" for key, value in settings.items()), encoding="utf-8")
    (OUT / "shader-candidates-2026-11-21.json").write_text(
        json.dumps(records, indent=2) + "\n", encoding="utf-8")
    return records


def resources():
    from PIL import Image
    packs = []
    owners = collections.defaultdict(list)
    for path in sorted((CLIENT / "resourcepacks").glob("*.zip")):
        sizes = collections.Counter()
        with zipfile.ZipFile(path) as archive:
            names = [n for n in archive.namelist() if re.match(r"assets/[^/]+/(textures|models|optifine)/", n)]
            for name in names:
                owners[name].append(path.name)
                if name.endswith(".png"):
                    with Image.open(io.BytesIO(archive.read(name))) as image:
                        sizes[f"{image.width}x{image.height}"] += 1
            packs.append({"file": path.name, "visual_resources": len(names),
                          "item_models": sum("/models/item/" in n and n.endswith(".json") for n in names),
                          "block_models": sum("/models/block/" in n and n.endswith(".json") for n in names),
                          "entity_models": sum(n.endswith((".jem", ".jpm")) for n in names),
                          "texture_dimensions": dict(sizes.most_common(12))})
    return {"packs": packs, "overlaps": {n: values for n, values in owners.items() if len(values) > 1}}


def screenshots():
    from PIL import Image, ImageStat
    from datetime import datetime
    result = []
    verified = {}
    for manifest_path in (CLIENT / "screenshots").glob("tldb-visual-*.json"):
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
        # A complete run does not prove that Iris's main-target readback was
        # current. v1 captured stale scene textures in Photon. Keep its timing
        # reports, but never use those PNGs to approve darkness compatibility.
        if (manifest.get("schema") == "more_darkness-enableMod-v1" and manifest.get("completed")
                and manifest.get("capture_validation") == "scene_verified"):
            started = datetime.fromisoformat(manifest["started_at"].replace("Z", "+00:00")).timestamp()
            for filename in manifest.get("captures", []):
                verified[filename] = (manifest["pack"], started)
    for path in sorted((CLIENT / "screenshots").glob("tldb-visual-*.png")):
        with Image.open(path) as image:
            # A fixed center crop avoids HUD/chat and the frame border.
            gray = image.convert("L").crop((image.width // 4, image.height // 4,
                                           image.width * 3 // 4, image.height * 3 // 4))
            histogram = gray.histogram()
            count = gray.width * gray.height
            run = verified.get(path.name)
            result.append({"file": str(path), "verified_run": bool(run and path.stat().st_mtime >= run[1]),
                           "pack": run[0] if run else None, "width": image.width, "height": image.height,
                           "mean_luma": ImageStat.Stat(gray).mean[0],
                           "dark_fraction": sum(histogram[:16]) / count,
                           "clipped_fraction": sum(histogram[250:]) / count})
    return result


def compare(samples):
    """Conservative screening flags; passing is not an artistic approval."""
    by_pack = collections.defaultdict(dict)
    for sample in samples:
        if sample["verified_run"]:
            scene = Path(sample["file"]).name.split("-md", 1)[1].removesuffix(".png")
            by_pack[sample["pack"]][scene] = sample["mean_luma"]
    baseline = by_pack.get("baseline", {})
    reports = {}
    for pack, scenes in by_pack.items():
        required = ("1-cave_dark", "1-cave_torch", "1-moon_full", "1-moon_new", "1-night_vision")
        if any(key not in scenes for key in required) or any(key not in baseline for key in required):
            reports[pack] = {"status": "incomplete"}
            continue
        moon_delta = scenes["1-moon_full"] - scenes["1-moon_new"]
        reference_delta = baseline["1-moon_full"] - baseline["1-moon_new"]
        checks = {
            "dark_cave": scenes["1-cave_dark"] <= baseline["1-cave_dark"] + 2,
            "moon_phase_difference": moon_delta >= max(2, reference_delta * .5),
            "new_moon_not_brightened": scenes["1-moon_new"] <= baseline["1-moon_new"] + 5,
            "torch_visible": scenes["1-cave_torch"] > scenes["1-cave_dark"] + 3,
            "night_vision_visible": scenes["1-night_vision"] > scenes["1-cave_torch"] + 5,
        }
        reports[pack] = {"status": "manual_review" if all(checks.values()) else "rejected_by_screening",
                         "checks": checks, "moon_delta": moon_delta}
    return reports


def item_models():
    """Resolve effective parents, transforms and block-atlas sprites for our item overrides."""
    from contextlib import ExitStack

    source = ROOT / "resourcepack/tldb_ru"
    selected = next(line.split(":", 1)[1] for line in (CLIENT / "options.txt").read_text(
        encoding="utf-8").splitlines() if line.startswith("resourcePacks:"))
    vanilla = CLIENT.parent.parent / "Install/versions/1.21.1/1.21.1.jar"
    paths = [vanilla, *sorted((ROOT / "mods").glob("*.jar"))]
    paths += [CLIENT / "resourcepacks" / name.removeprefix("file/")
              for name in json.loads(selected) if name.startswith("file/")]
    with ExitStack() as stack:
        archives = [stack.enter_context(zipfile.ZipFile(path)) for path in paths]

        def reads(path):
            result = [z.read(path) for z in archives if path in z.namelist()]
            if (source / path).is_file():
                result.append((source / path).read_bytes())
            return result

        def asset(kind, name, suffix=".json"):
            ns, path = name.split(":", 1) if ":" in name else ("minecraft", name)
            data = reads(f"assets/{ns}/{kind}/{path}{suffix}")
            if not data:
                raise ValueError(f"Missing {kind} {name}")
            return data[-1]

        def resolve(name, chain=()):
            if name in chain:
                raise ValueError(f"Model parent cycle: {chain} -> {name}")
            if name.startswith(("builtin/", "minecraft:builtin/")):
                return {}
            child = json.loads(asset("models", name))
            parent = resolve(child["parent"], (*chain, name)) if "parent" in child else {}
            merged = {**parent, **child}
            for key in ("textures", "display"):
                merged[key] = {**parent.get(key, {}), **child.get(key, {})}
            return merged

        singles = set()
        for raw in reads("assets/minecraft/atlases/blocks.json"):
            for entry in json.loads(raw).get("sources", []):
                if entry.get("type", "").removeprefix("minecraft:") == "single":
                    singles.add(entry.get("sprite", entry["resource"]))

        result = []
        for path in sorted(source.glob("assets/*/models/item/*.json")):
            ns = path.relative_to(source).parts[1]
            if ns not in ("hardcore_torches", "simpledivegear"):
                continue
            model = resolve(f"{ns}:item/{path.stem}")
            if not model.get("elements"):
                raise ValueError(f"Missing geometry: {path.name}")
            sprites = set()
            for element in model["elements"]:
                for face in element["faces"].values():
                    tex = face["texture"]
                    seen = set()
                    while tex.startswith("#"):
                        if tex in seen:
                            raise ValueError(f"Texture cycle: {path.name}")
                        seen.add(tex)
                        tex = model["textures"][tex[1:]]
                    tex = tex if ":" in tex else "minecraft:" + tex
                    asset("textures", tex, ".png")
                    rel = tex.split(":", 1)[1]
                    if not rel.startswith(("block/", "item/")) and tex not in singles:
                        raise ValueError(f"Sprite not registered in block atlas: {tex}")
                    sprites.add(tex)
            if ns == "hardcore_torches":
                family = "torch" if path.stem == "smoldering_torch" else path.stem.split("_", 1)[1]
                reference = resolve("minecraft:item/" + family)
                if model["elements"] != reference["elements"] or model["display"] != reference["display"]:
                    raise ValueError(f"Geometry/scale differs from eternal variant: {path.name}")
            result.append({"model": f"{ns}:item/{path.stem}", "sprites": sorted(sprites),
                           "geometry": "resolved", "atlas": "registered"})
        report = {"models": result, "count": len(result), "failures": 0,
                  "note": "Static parent/texture/atlas/transform checks; in-game appearance still requires confirmation."}
        path = OUT / "item-models.json"
        path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"ITEM MODELS COMPLETE count={len(result)} failures=0")
        print(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--fetch", action="store_true")
    parser.add_argument("--screenshots", action="store_true")
    parser.add_argument("--new-candidates", action="store_true")
    parser.add_argument("--models", action="store_true", help="Check local item models without fetching or auditing shaders")
    args = parser.parse_args()
    OUT.mkdir(parents=True, exist_ok=True)
    if args.models:
        item_models()
        return
    if args.fetch:
        print("Fetched", len(fetch()), "shader candidates")
    if args.new_candidates:
        print("Prepared", len(supplemental_candidates()), "original shader candidates; gameplay validation pending")
    report = {"resourcepacks": resources(), "shaders": shaders()}
    if args.screenshots:
        report["screenshots"] = screenshots()
        report["screening"] = compare(report["screenshots"])
        report["measurement_note"] = "Requires completed runs AND scene_verified capture validation. Photon v1 readback captured stale scenes; its PNGs cannot approve darkness. Frame-time reports are separate."
    path = OUT / "audit.json"
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(path)
    print("Packs", len(report["resourcepacks"]["packs"]), "overlaps", len(report["resourcepacks"]["overlaps"]),
          "shaders", len(report["shaders"]))


if __name__ == "__main__":
    main()
