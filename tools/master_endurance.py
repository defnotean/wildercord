"""Report full-health endgame bouts independently of the seven standard controls.

python tools/master_endurance.py <output> <duels-first receipt> <duels-final receipt>
Use --partial for one finished shard. Never count a timeout as a clear or loss.
"""

import argparse
import json
from pathlib import Path
import re
from statistics import median

try:
    from .master_results import SCHOOLS, checked_log, elapsed, ratio, require, table
    from .master_outcomes import PRESSURE, integer, number, unique_fields
except ImportError:
    from master_results import SCHOOLS, checked_log, elapsed, ratio, require, table
    from master_outcomes import PRESSURE, integer, number, unique_fields


SHARDS = {
    "duels-first": (0, "dev.wildercord.aura.world.MasterFirstEightTest"),
    "duels-final": (8, "dev.wildercord.aura.world.MasterFinalEightTest"),
}
PREFIX = re.compile(r"^\[[^\]]+\] \[Server thread/INFO\] \(Minecraft\) \[STDOUT\]: ENDURANCE (.*)$")
LIMIT = 2160
FIELDS = set(("format limit index school catches attacks hits warnings pressure taps armour ticks steel guardTicks "
              "secondsOfStrength firstMiddle firstLate max hp playerEnd absorption remaining aura credited result").split())
OPENINGS = ("RECOVERY", "STANCE", "BREATH", "BRACE")
NAMES = {"master": "Clear", "guest": "Loss", "both": "Both fell", "time": "Alive ≥"}
SUMMARY = ("index school result ticks seconds playerEnd max remaining firstMiddle firstLate pressureBeats "
           "pressureContacts pressureLostHealth pressureBlocks warnings repeats distinct longestRun escapes "
           "fullGuards taps catches attempts landed breaks attackDamage lostHealth lostAbsorption steel credited").split()


def inspect(row):
    """Bound every event by its live server clock and check the first-clear reward."""
    require(type(row) is dict and set(row) == FIELDS, "Unrecognized full duel protocol")
    index, ticks = row["index"], row["ticks"]
    require(integer(index, 0, 15) and SCHOOLS[index] == row["school"], "School mismatch")
    who = row["school"]
    require(row["format"] == 1 and row["limit"] == LIMIT and integer(ticks, 1, LIMIT),
            f"Wrong duration for {who}")
    require(row["hp"] == row["armour"] == 20 and number(row["absorption"], .01, 16) and
            integer(row["secondsOfStrength"], 1, 90) and number(row["aura"]) and
            number(row["max"], 1000) and number(row["remaining"], 0, row["max"]) and
            number(row["playerEnd"], 0, 20), f"Loadout or health mismatch for {who}")
    guest_alive, host_alive = row["playerEnd"] > 0, row["remaining"] > 0
    outcome = ("time" if host_alive else "master") if guest_alive else ("guest" if host_alive else "both")
    require(row["result"] == outcome and row["credited"] is (outcome == "master") and
            integer(row["steel"]) and row["steel"] == (2 if row["credited"] else 0) and
            (outcome != "time" or ticks == LIMIT), f"Endpoint, credit or steel mismatch for {who}")
    require(integer(row["firstMiddle"], -1, ticks-1) and integer(row["firstLate"], -1, ticks-1)
            and (row["firstLate"] < 0 or 0 <= row["firstMiddle"] <= row["firstLate"]),
            f"Impossible phase order for {who}")
    require(integer(row["taps"], 0, ticks) and integer(row["guardTicks"], 0, ticks) and
            all(type(row[f]) is list for f in ("catches", "hits", "warnings", "attacks")) and
            row["warnings"] and len(row["catches"]) <= row["taps"], f"Missing action record for {who}")
    pressure = row["pressure"]
    require(type(pressure) is dict and set(pressure) == set(PRESSURE)
            and all(integer(v, 0, ticks) for v in pressure.values())
            and pressure["wounds"] + pressure["blocks"] <= pressure["contacts"] <= pressure["beats"]
            and pressure["catches"] <= min(pressure["blocks"], pressure["binds"]),
            f"Overlapping technique results for {who}")
    last = -1
    for t in row["catches"]:
        require(integer(t, last+1, ticks-1), f"Duplicate guard turn for {who}")
        last = t
    last = -1
    for cue in row["warnings"]:
        require(set(cue) == {"tick", "move", "phase"} and integer(cue["tick"], last+1, ticks-1) and
                integer(cue["move"], -5000, 5000) and cue["move"] and integer(cue["phase"], 0, 2),
                f"Bad announcement for {who}")
        last = cue["tick"]
    last = -1
    for loss in row["hits"]:
        require(set(loss) == {"tick", "health", "shield"} and integer(loss["tick"], last, ticks-1) and
                number(loss["health"], 0, 20) and number(loss["shield"], 0, 16) and
                loss["health"] + loss["shield"] > 0, f"Bad loss for {who}")
        last = loss["tick"]
    require(sum(e["health"] for e in row["hits"]) + row["playerEnd"] >= row["hp"] - .001,
            f"Missing health loss for {who}")
    last = -20
    for swing in row["attacks"]:
        require(set(swing) == {"tick", "phase", "at", "range", "charge", "before", "after", "broke"}
                and integer(swing["tick"], max(last+20, row["warnings"][0]["tick"]+2), ticks-1)
                and swing["at"] in OPENINGS and integer(swing["phase"], 0, 2)
                and number(swing["range"], 0, 2.88) and number(swing["charge"], .99, 1)
                and number(swing["before"], .000001, row["max"])
                and number(swing["after"], 0, row["max"]) and type(swing["broke"]) is bool
                and (not swing["broke"] or swing["at"] == "BRACE"), f"Illegal counter for {who}")
        last = swing["tick"]
    return index


def parse(log, first):
    rows = {}
    for line in log.splitlines():
        match = PREFIX.fullmatch(line)
        if match:
            row = json.loads(match[1], object_pairs_hook=unique_fields)
            index = inspect(row)
            require(index not in rows, f"Repeated school {index}")
            rows[index] = row
    require(set(rows) == set(range(first, first+8)), f"Expected schools {first} to {first+7}")
    return rows


def read(receipts, partial=False):
    launches, records, head = {}, {}, None
    for folder in receipts:
        suite = json.loads((folder/"result.json").read_bytes())["suite"]
        require(suite in SHARDS and suite not in launches, f"Unexpected or duplicated suite {suite}")
        first, entry = SHARDS[suite]
        sha, launch, log = checked_log(folder, suite, entry)
        require((head is None or head == sha) and launch not in launches.values(),
                "Use independent receipts on the same candidate")
        head = sha
        launches[suite] = launch
        records.update(parse(log, first))
    require(head and (partial or launches.keys() == SHARDS.keys()), "Need both endurance suites")
    require(len({r["max"] for r in records.values()}) == 1, "Master health differed across schools")
    return head, launches, [records[i] for i in sorted(records)]


def score(row):
    inspect(row)
    p = row["pressure"]
    result = {k: row[k] for k in SUMMARY if k in row and k not in ("warnings", "catches")}
    cues = row["warnings"]
    repeats, longest, run = 0, 1, 1
    for a, b in zip(cues, cues[1:]):
        if a["move"] == b["move"]:
            run += 1
            repeats += 1
            longest = max(longest, run)
        else:
            run = 1
    attacks = row["attacks"]
    result.update(seconds=row["ticks"]/20, pressureBeats=p["beats"], pressureContacts=p["contacts"],
                  pressureLostHealth=p["wounds"], pressureBlocks=p["blocks"], warnings=len(cues),
                  repeats=repeats, longestRun=longest, distinct=len({c["move"] for c in cues}),
                  escapes=p["beats"]-p["contacts"], fullGuards=row["guardTicks"], catches=len(row["catches"]),
                  attempts=len(attacks), landed=sum(s["before"]>s["after"] for s in attacks),
                  breaks=sum(s["broke"] for s in attacks),
                  attackDamage=round(sum(max(0, s["before"]-s["after"]) for s in attacks), 3),
                  lostHealth=round(sum(s["health"] for s in row["hits"]), 3),
                  lostAbsorption=round(sum(s["shield"] for s in row["hits"]), 3))
    return result


def report(folder, head, launches, records):
    rows = [score(r) for r in records]
    folder.mkdir(exist_ok=True, parents=True)
    table(folder/"Endurance.tsv", SUMMARY, rows)
    events = [{"school": r["school"], **a} for r in records for a in r["attacks"]]
    table(folder/"Endurance-swings.tsv", "school tick phase at charge range before after broke".split(), events)
    for name, fields in (("warnings", "school tick move phase"), ("hits", "school tick health shield")):
        table(folder/f"Endurance-{name}.tsv", fields.split(),
              ({"school": r["school"], **e} for r in records for e in r[name]))
    lines = ["# Full-health Sword Master duels", "", f"{head} · {len(rows)}/16 schools", "",
             "These are independent Survival simulations watched by one client. Each starts with 20 base HP, "
             "a supplied Crimson Sovereign build, Protection IV netherite, a shield and a Sharpness V Bulwark Maul. "
             "The fixture supplies prior boss history, a Soulforged Mountainfeller bond and five anvil tempers. "
             "Each visitor consumes one enchanted golden apple and one Strength II potion before admission. "
             "Their effects run on the normal clocks. Natural regeneration is disabled. Crimson can still heal.", "",
             f"Each master starts at its live maximum of {records[0]['max']:g} HP. A clear requires a kill, "
             "a school victory and two pieces of Master's Steel. Elapsed times use 20 server ticks per second. "
             "A survivor at 108 seconds has an unresolved encounter. No stage is forced. These runs use a "
             "different build from the seven controls and stay outside their averages.", ""]
    for outcome, label in (("master", "Victories"), ("guest", "Losses"), ("both", "Both fell"), ("time", "Unresolved")):
        times = [r["seconds"] for r in rows if r["result"] == outcome]
        timing = f", median {median(times):.2f}s" if times and outcome != "time" else ""
        lines.append(f"- {label} {len(times)}{timing}")
    lines.extend(["", "| School | Result | Middle | Late | Master HP left | Player HP left | Counter hits | Braces broken | Aura catches | Steel |",
                  "|---|---|---|---|---:|---:|---:|---:|---:|---:|"])
    for r in rows:
        lines.append("| " + " | ".join((r["school"].title(), f"{NAMES[r['result']]} {r['seconds']:.2f}s",
            elapsed(r["firstMiddle"]), elapsed(r["firstLate"]), f"{r['remaining']:.1f}", f"{r['playerEnd']:.1f}",
            ratio(r["landed"],r["attempts"]), str(r["breaks"]), ratio(r["catches"],r["taps"]), str(r["steel"]))) + " |")
    lines.extend(["", "A counter is an ordinary charged maul swing during a displayed opening or at a visible guard. "
                  "An Aura catch includes a reflected crescent. Phase times are the first observed ticks after crossing each threshold. "
                  "The photographs sample surviving encounters and the server receipts establish outcomes.", "",
                  "| School | Repeated declarations | Longest run | Technique contact | Missed | Lost health on contact |",
                  "|---|---:|---:|---:|---:|---:|"])
    for r in rows:
        lines.append("| " + " | ".join((r["school"].title(),ratio(r["repeats"],r["warnings"]-1),str(r["longestRun"]),
            ratio(r["pressureContacts"],r["pressureBeats"]),ratio(r["escapes"],r["pressureBeats"]),
            ratio(r["pressureLostHealth"],r["pressureContacts"]))) + " |")
    lines.extend(["", "These are technique beats recorded by the encounter. The health log also covers other "
                  "attacks, hazards and absorption. Repetition counts adjacent equal move declarations.", "",
                  "## Native receipts", "", *[f"- {s} · {i}" for s, i in sorted(launches.items())]])
    (folder/"Master-endurance.md").write_text("\n".join(lines)+"\n", encoding="utf-8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("receipts", type=Path, nargs="+")
    parser.add_argument("--partial", action="store_true")
    args = parser.parse_args()
    report(args.output, *read(args.receipts, args.partial))
