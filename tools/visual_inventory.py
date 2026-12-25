"""Reconcile game content, generated sprites and dispatch tables without launching Minecraft."""
import json
import re
from collections import Counter, defaultdict
from pathlib import Path
from PIL import Image
from generate_assets import read_runes, ASSETS, DATA, ROOT


def inventory():
    source = ROOT / "src/main/java/dev/wildercord"
    runes = read_runes()
    effects = {r["path"] for r in runes if r["family"] == "effect"}
    cases = json.loads((ASSETS / "items/rune.json").read_text())["model"]["cases"]
    assert {r["path"] for r in runes} == {c["when"].split(":")[1] for c in cases}
    flights = (source / "cast/FlightBodies.java").read_text()
    admitted = set(re.findall(r'"(?:wildercord:)?([a-z_0-9]+)"', flights))
    print("Runes", len(runes), Counter(r["element"] or r["family"] for r in runes))
    print("FlightBodies", len(effects & admitted), "outside", len(effects - admitted))
    for r in runes:
        for path in [f'item/rune/{r["path"]}', f'particle/circle/{r["path"]}_mark',
                     f'particle/circle/{r["path"]}_band']:
            assert (ASSETS / "textures" / (path + ".png")).is_file(), path
    files = sorted((ASSETS / "textures/item").rglob("*.png"))
    pixels = defaultdict(list)
    sizes = Counter()
    for path in files:
        with Image.open(path) as im:
            sizes[im.width] += 1
            pixels[im.size, im.convert("RGBA").tobytes()].append(path.stem)
    print("Item definitions", len(list((ASSETS / "items").rglob("*.json"))),
          "sprites", len(files), "widths", sizes, "distinct", len(pixels))
    print("Largest repeats", sorted((v for v in pixels.values() if len(v)>1), key=len, reverse=True)[:4])
    structures = sorted((DATA / "worldgen/structure").glob("*.json"))
    print("Structures", len(structures), Counter(json.loads(p.read_text())["type"] for p in structures))
    print("Boss bar sources", sorted(p.stem for p in source.rglob("*.java") if "ServerBossEvent" in p.read_text(encoding="utf8")))
    for tree in ("main", "client", "test", "gametest"):
        files = list((ROOT / "src" / tree).rglob("*.java"))
        print(tree, len(files), "Java files", sum(p.stat().st_size for p in files), "bytes")


if __name__ == "__main__":
    inventory()

