"""Report full-health endgame bouts independently of the seven standard controls.

python tools/master_endurance.py <output> <duels-first receipt> <duels-final receipt>
For the late parry strategy use guard-first and guard-final in a separate folder.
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
    "guard-first": (0, "dev.wildercord.aura.world.MasterLastGuardFirstTest"),
    "guard-final": (8, "dev.wildercord.aura.world.MasterLastGuardFinalTest"),
}
PREFIX = re.compile(r"^\[[^\]]+\] \[Server thread/INFO\] \(Minecraft\) \[STDOUT\]: ENDURANCE (.*)$")
LIMIT = 2160
FIELDS = set(("format limit index school catches attacks hits warnings pressure taps armour ticks steel guardTicks "
              "secondsOfStrength firstMiddle firstLate max hp playerEnd absorption remaining aura credited result").split())
OPENINGS = ("RECOVERY", "STANCE", "BREATH", "BRACE")
NAMES = {"master": "Clear", "guest": "Loss", "both": "Both fell", "time": "Alive ≥"}
SUMMARY = ("index school result ticks seconds playerEnd max remaining firstMiddle firstLate pressureBeats "
           "pressureContacts pressureLostHealth pressureBlocks warnings repeats distinct longestRun escapes "
           "fullGuards taps catches strategy ripostes attempts landed breaks attackDamage lostHealth lostAbsorption steel credited").split()


def inspect(row):
    """Bound every event by its live server clock and check the first-clear reward."""
    require(type(row) is dict and integer(row.get("format"), 1, 2), "Unknown duel revision")
    current = row["format"] == 2
    require(set(row) == FIELDS | ({"strategy"} if current else set()), "Unrecognized full duel protocol")
    require(not current or row["strategy"] in ("first", "last"), "Unknown guard strategy")
    index, ticks = row["index"], row["ticks"]
    require(integer(index, 0, 15) and SCHOOLS[index] == row["school"], "School mismatch")
    who = row["school"]
    require(row["limit"] == LIMIT and integer(ticks, 1, LIMIT),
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
    fields = {"tick", "phase", "at", "range", "charge", "before", "after", "broke"}
    if current:
        fields.add("riposte")
    used, last_answer, level = -1, -146, 0
    for swing in row["attacks"]:
        require(type(swing) is dict and set(swing) == fields
                and integer(swing["tick"], max(last+20, row["warnings"][0]["tick"]+2), ticks-1)
                and swing["at"] in OPENINGS and integer(swing["phase"], 0, 2)
                and number(swing["range"], 0, 2.88) and number(swing["charge"], .99, 1)
                and number(swing["before"], .000001, row["max"])
                and number(swing["after"], 0, row["max"]) and type(swing["broke"]) is bool
                and (not swing["broke"] or swing["at"] == "BRACE"), f"Illegal counter for {who}")
        last = swing["tick"]
        rank = swing.get("riposte", 0)
        require(integer(rank, 0, 3), f"Illegal riposte rank for {who}")
        if rank:
            # A caught edge supersedes any previous opening. A single
            # defender cannot spend the same catch twice.
            eligible = next((t for t in reversed(row["catches"]) if t < last), -1)
            require(eligible > used and last-eligible <= 42 and swing["at"] != "BRACE" and
                    swing["before"] > swing["after"], f"Unbacked riposte for {who}")
            require(rank == 1 or (last-last_answer <= 145 and rank == min(3, level+1)),
                    f"Impossible riposte sequence for {who}")
            used, last_answer, level = eligible, last, rank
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
    require(len({(r["format"], r.get("strategy")) for r in rows.values()}) == 1,
            "Mixed duel protocols or strategies in one suite")
    return rows


PASS_HEADER = re.compile(PREFIX.pattern.replace("ENDURANCE", "MASTER_PASS"))
PASS_FIELDS = ("school tick pose force blocking guarding armour beforePlate afterPlate afterMagic "
               "health shield endHealth endShield accepted").split()


def contacts(log, rows):
    """Health actually lost and pre-cap damage are different on a lethal blow."""
    result = {}
    for line in log.splitlines():
        found = PASS_HEADER.fullmatch(line)
        if not found:
            continue
        event = json.loads(found[1], object_pairs_hook=unique_fields)
        require(set(event) == set(PASS_FIELDS), "Invalid contact fields")
        i = event["school"]
        require(integer(i) and i in rows, "Contact from a different shard")
        require(integer(event["tick"], 0, rows[i]["ticks"]) and integer(event["pose"], -1, 255),
                "Contact outside this bout")
        require(all(type(event[k]) is bool for k in ("blocking", "guarding", "accepted")),
                "Expected boolean contact flags")
        require(integer(event["armour"]) and number(event["force"]), "Invalid armour or force")
        for k in ("beforePlate", "afterPlate", "afterMagic"):
            require(event[k] == -1 or number(event[k]), "Invalid damage stage")
        for a, b in (("health", "endHealth"), ("shield", "endShield")):
            require(number(event[a]) and number(event[b], 0, event[a]), "Invalid health change inside a blow")
        loss = event["health"]-event["endHealth"] + event["shield"]-event["endShield"]
        require(loss <= .0001 or event["accepted"] and event["afterMagic"] > 0, "Unaccounted damage")
        school = result.setdefault(i, [])
        require(not school or event["tick"] >= school[-1]["tick"], "Reversed contact clock")
        school.append({**event, "school": rows[i]["school"], "lost": round(loss, 4)})
    return result


def read(receipts, partial=False, passes=None):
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
        shard = parse(log, first)
        if passes is not None:
            passes.update(contacts(log, shard))
        strategy = "last" if suite.startswith("guard-") else "first"
        require(shard[first].get("strategy", "first") == strategy, "Unexpected strategy in suite")
        require(records.keys().isdisjoint(shard), "Duplicate school results")
        records.update(shard)
    require(head and (partial or len(records) == 16), "Need both endurance suites")
    require(len({(r["format"], r.get("strategy")) for r in records.values()}) == 1,
            "Use one duel protocol and guard strategy per report")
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
    result.update(strategy=row.get("strategy", "first"),
                  ripostes=sum(s["riposte"] > 0 for s in attacks) if row["format"] == 2 else "",
                  seconds=row["ticks"]/20, pressureBeats=p["beats"], pressureContacts=p["contacts"],
                  pressureLostHealth=p["wounds"], pressureBlocks=p["blocks"], warnings=len(cues),
                  repeats=repeats, longestRun=longest, distinct=len({c["move"] for c in cues}),
                  escapes=p["beats"]-p["contacts"], fullGuards=row["guardTicks"], catches=len(row["catches"]),
                  attempts=len(attacks), landed=sum(s["before"]>s["after"] for s in attacks),
                  breaks=sum(s["broke"] for s in attacks),
                  attackDamage=round(sum(max(0, s["before"]-s["after"]) for s in attacks), 3),
                  lostHealth=round(sum(s["health"] for s in row["hits"]), 3),
                  lostAbsorption=round(sum(s["shield"] for s in row["hits"]), 3))
    return result


def report(folder, head, launches, records, passes=None):
    rows = [score(r) for r in records]
    folder.mkdir(exist_ok=True, parents=True)
    table(folder/"Endurance.tsv", SUMMARY, rows)
    events = [{"school": r["school"], "riposte": "", **a} for r in records for a in r["attacks"]]
    table(folder/"Endurance-swings.tsv", "school tick phase at charge range before after broke riposte".split(), events)
    for name, fields in (("warnings", "school tick move phase"), ("hits", "school tick health shield")):
        table(folder/f"Endurance-{name}.tsv", fields.split(),
              ({"school": r["school"], **e} for r in records for e in r[name]))
    strategy = ("The challenger waits for the final visible edge of a named technique."
                if rows[0]["strategy"] == "last" else "The challenger taps at the first eligible edge.")
    lines = ["# Full-health Sword Master duels", "", f"{head} · {len(rows)}/16 schools", "", strategy, "",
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
    lines.extend(["", "| School | Result | Middle | Late | Master HP left | Player HP left | Counter hits | Braces broken | Aura catches | Ripostes | Steel |",
                  "|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|"])
    for r in rows:
        lines.append("| " + " | ".join((r["school"].title(), f"{NAMES[r['result']]} {r['seconds']:.2f}s",
            elapsed(r["firstMiddle"]), elapsed(r["firstLate"]), f"{r['remaining']:.1f}", f"{r['playerEnd']:.1f}",
            ratio(r["landed"],r["attempts"]), str(r["breaks"]), ratio(r["catches"],r["taps"]),
            str(r["ripostes"]) if r["ripostes"] != "" else "n/a", str(r["steel"]))) + " |")
    lines.extend(["", "A counter is an ordinary charged maul swing during a displayed opening or at a visible guard. "
                  "An Aura catch includes a reflected crescent. A riposte counts a distinct perfect guard followed "
                  "by a confirmed return stroke. Older logs omit this field. Phase times are the first observed ticks after crossing each threshold. "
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
    if passes:
        table(folder/"Endurance-contacts.tsv", PASS_FIELDS+["lost"],
              (e for i in sorted(passes) for e in passes[i]))
        section = ["## Incoming blows", "",
                   "A pass is an attempt at the damage hook. Some are blocked or rejected. "
                   "Post-armour force includes enchantments before remaining health limits a lethal hit. "
                   "Loss counts health and absorption actually removed. A pose belongs to the current tick "
                   "and can differ from the attack that launched a travelling projectile. "
                   "A missing sample is marked with a dash.", "",
                   "| School | Passes | Dealt damage | Largest post-armour force | Largest loss | Tick of largest loss |",
                   "|---|---:|---:|---:|---:|---:|"]
        for r in rows:
            hits = passes.get(r["index"], [])
            losses = [e for e in hits if e["lost"] > 0]
            peak = max(losses, key=lambda e: e["lost"], default=None)
            force = max((e["afterMagic"] for e in hits), default=-1)
            section.append("| " + " | ".join((r["school"].title(), str(len(hits)) if hits else "–",
                str(len(losses)) if hits else "–", f"{force:.2f}" if force >= 0 else "–",
                f"{peak['lost']:.2f}" if peak else ("0" if hits else "–"),
                str(peak["tick"]) if peak else "–")) + " |")
        at = lines.index("## Native receipts")
        lines[at:at] = section+[""]
    (folder/"Master-endurance.md").write_text("\n".join(lines)+"\n", encoding="utf-8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("receipts", type=Path, nargs="+")
    parser.add_argument("--partial", action="store_true")
    args = parser.parse_args()
    samples = {}
    report(args.output, *read(args.receipts, args.partial, samples), passes=samples)
