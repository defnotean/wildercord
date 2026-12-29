"""Reconcile StreetSurveyTest with source, resources, and Bedrock carriers.

python tools/living_inventory.py <native.log> --out artifacts/review/life
Use --compare with an earlier actors.tsv to fail when types are added or removed.
No names, chat, coordinates, or unrelated log data are copied from the client.
"""
from collections import Counter, defaultdict
import argparse
import csv
import hashlib
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/wildercord"
MAIN = ROOT / "src/main/java/dev/wildercord"
CLIENT = ROOT / "src/client/java/dev/wildercord/client"


def read(file):
    return file.read_text(encoding="utf8", errors="replace")


def write(path, header, data):
    with path.open("w", newline="", encoding="utf8") as f:
        w = csv.writer(f, delimiter="\t", lineterminator="\n")
        w.writerow(header.split())
        w.writerows(data)


def extract(log):
    tables = defaultdict(list)
    for line in log.splitlines():
        m = re.search(r"(?:^|\[STDOUT\]: )(ACTOR-[A-Z]+|STREET-[A-Z]+) (.*)", line)
        if m:
            tables[m[1]].append(m[2])
    rows = [s.split("|") for s in tables["ACTOR-ROLL"]]
    if (not tables["ACTOR-END"] or len(rows) != int(tables["ACTOR-END"][0].split()[0])
            or any(len(r) != 8 for r in rows) or len({r[0] for r in rows}) != len(rows)):
        raise ValueError("No complete, unique entity inventory. Run the street-survey native client.")
    return tables, rows


FIND = {
    "placement": r"EntitySpawnReason\.|\.spawn\(|\.addFreshEntity\(|\.spawnCitizen\(|\.summon\(",
    "family": r"\b(?:breedOffspring|getBreedOffspring|setTame|setOwner|setVariant|setSchool|promote|convertTo|transformInto)\(",
    "goals": r"goalSelector\.|targetSelector\.|customServerAiStep\(|registerGoals\(|\.getNavigation\(\)\.moveTo\(",
    "saving": r"addAdditionalSaveData\(|readAdditionalSaveData\(|AttachmentRegistry\.|SavedDataType[<(]",
    "wire": r"\bimplements CustomPacketPayload|PayloadTypeRegistry\.|\.registerGlobalReceiver\(",
    "sounds": r"\b(?:playLocalSound|playSound|playSeededSound|playNotifySound|sound|playAt)\(|SoundEvents\.|WildercordSounds\.",
    "actions": r"\b(?:mobInteract|interactAt|openMenu|openTradingScreen|setPose|setAnimation|playAnimation)\(",
    "social": r"\b(?:FolkTalk|FolkBook|SectTalk|LaneShift|SupperBook|Daybreak|Playbill|OathholdLaw|SectCompany)\.",
    "variant": r"\b(?:[a-zA-Z0-9]+Variant|[a-zA-Z0-9]+Breed|[a-zA-Z0-9]+Role|[a-zA-Z0-9]+Colour|[a-zA-Z0-9]+School|skinTone|setStyle)\(",
}
SITE = re.compile("|".join("(?P<" + k + ">" + v + ")" for k, v in FIND.items()))


def sites(out):
    hits = []
    declared = []
    for root in (MAIN, CLIENT):
        for file in sorted(root.rglob("*.java")):
            rel = file.relative_to(ROOT).as_posix()
            for n, line in enumerate(read(file).splitlines(), 1):
                if line.lstrip().startswith(("//", "/*", "*")):
                    continue
                types = set(m.lastgroup for m in SITE.finditer(line))
                for kind in sorted(types):
                    hits.append((kind, rel, n, line.strip()[:180]))
                for m in re.finditer(r"static\s+(?:final\s+)?EntityType<([\w.]+)>\s+(\w+)\s*[=;]", line):
                    declared.append((m[1], m[2], rel, n))
    write(out / "callers.tsv", "area path line excerpt", hits)
    write(out / "type_fields.tsv", "class field path line", declared)
    return Counter(r[0] for r in hits)


def sounds(out):
    events = json.loads(read(ASSETS / "sounds.json"))
    lang = json.loads(read(ASSETS / "lang/en_us.json"))
    folder = ASSETS / "sounds"
    files = {f.relative_to(folder).with_suffix("").as_posix(): f for f in folder.rglob("*.ogg")}
    usage = defaultdict(list)
    rows = []
    for key, event in sorted(events.items()):
        subtitle = event.get("subtitle", "")
        for ref in event["sounds"]:
            spec = {"name": ref} if isinstance(ref, str) else ref
            path = spec["name"].removeprefix("wildercord:")
            if spec.get("type") == "event":
                state = "event"
            elif path in files:
                usage[path].append(key)
                state = "installed"
            else:
                state = "external" if ":" in path else "missing"
            rows.append((key, path, state, spec.get("attenuation_distance", ""), subtitle, lang.get(subtitle, "")))
    hashes = defaultdict(list)
    for path, file in files.items():
        hashes[hashlib.sha256(file.read_bytes()).hexdigest()].append(path)
    write(out / "sound_events.tsv", "event name state range key caption", rows)
    write(out / "tracks.tsv", "track bytes shared_by exact_duplicates",
          ((path, files[path].stat().st_size, ",".join(usage[path]), ",".join(sorted(set(paths) - {path})))
           for digest, paths in sorted(hashes.items()) for path in sorted(paths)))
    return {"events": len(events), "clips": len(files), "unique_files": len(hashes),
            "unreferenced": sum(not usage[p] for p in files),
            "missing": sum(row[2] == "missing" for row in rows), "bytes": sum(f.stat().st_size for f in files.values())}


def inventory(log, out, compare=None):
    out.mkdir(parents=True, exist_ok=True)
    tables, rows = extract(log)
    bridge = json.loads(read(RES / "wildercord-bedrock-mappings.json"))["entities"]
    grouped = Counter()
    seen = set()
    lines = []
    for row in sorted(rows):
        ident, group, summon, base, classes, goals, size, renderer = row
        namespace = ident.split(":")[0]
        mob = "net.minecraft.world.entity.Mob" in classes.split(",")
        alive = "net.minecraft.world.entity.LivingEntity" in classes.split(",")
        kind = "mob" if mob else "living" if alive else "context" if not size else "other"
        grouped[namespace + "/" + kind] += 1
        seen.add(ident)
        rep = bridge.get(ident, {}).get("javaCarrierEntity", "vanilla" if namespace == "minecraft" else "unmapped")
        lines.append((ident, kind, group, summon, classes.split(",")[0], base, classes, goals, size, renderer, rep))
    write(out / "actors.tsv", "id category group summon class base inheritance default_goals dimensions renderer carrier", lines)
    write(out / "jobs.tsv", "office role posts", (s.split("|") for s in tables["ACTOR-JOB"]))
    write(out / "schools.tsv", "index school ranks", (s.split("|") for s in tables["ACTOR-SCHOOL"]))
    summary = {"types": dict(sorted(grouped.items())), "posts": tables["ACTOR-PLACES"],
               "carrier_only": sorted(set(bridge) - seen),
               "carrier_missing": sorted(k for k in seen - set(bridge) if k.startswith("wildercord:")),
               "observations": {k: v for k, v in tables.items() if k.startswith("STREET-")},
               "source_matches": sites(out), "sound": sounds(out)}
    if __package__:
        from .living_families import pages
    else:
        from living_families import pages
    pages(out, out, ROOT)
    if compare:
        with compare.open(encoding="utf8") as f:
            old = {r["id"] for r in csv.DictReader(f, delimiter="\t")}
        summary["added"] = sorted(seen - old)
        summary["removed"] = sorted(old - seen)
    (out / "survey.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf8")
    print(json.dumps({k: v for k, v in summary.items() if k != "observations"}, indent=2))
    if summary.get("added") or summary.get("removed"):
        raise SystemExit("Entity types changed. Review family behaviour, renderers, and carrier fallbacks.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log", type=Path)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--compare", type=Path)
    args = parser.parse_args()
    inventory(read(args.log), args.out, args.compare)
