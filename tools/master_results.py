"""Compare two passed seven-reads receipts from the same arena protocol.

python tools/master_results.py artifacts/review/vps/<earlier> artifacts/review/vps/<later> artifacts/review/visual/<revision>
"""
import argparse
import csv
import hashlib
import json
import math
import re
from dataclasses import dataclass, field
from pathlib import Path


SCHOOLS = ("ember gale stone rime thunder verdant hollow starlit "
           "hourglass crimson tide iron dune echo dawn venom").split()
RESPONSES = ("BOW", "CIRCLE", "HUG", "READ", "SHIELD", "STEP", "YIELD")
FIELDS = ("index school response ticks chains consecutive threats untouched losses hp first20 "
          "step stepOf shield raised full arrow swings returned returnedOf punished dealt probes "
          "offering recognized habits sequence").split()
EXTRA = ("beats contacts wounds blocks catches binds shieldRest approaches adjusted "
         "changed retorts start stopped end").split()
TURNS = "turns longest attempts correct wrong".split()
ENTRY = "dev.wildercord.aura.world.SevenReadsTest"
IDENTITY = re.compile(r"^\[[^]]+\] \[Server thread/INFO\] \(Minecraft\) \[STDOUT\]: "
                      r"(SEVEN|PRESSURE|FOOTWORK) (\d+) (\w+) (\w+) (.+)$")

# The route, matching later form and response are design notes. Their
# appearance in a particular trial is recorded separately by the game.
LESSONS = {
    "ember": "Bellows opens with a heavy downward chop. A loose turn becomes Bonfire Heart after the first phase. Jump its ankle cut, leave the burning lanes and save a step for the drop.",
    "gale": "Watch the raised knee. The chase runs outside the shoulder. A repeated right escape can draw Swallow Stairs late. Wait for both vaults and jump the sweep.",
    "stone": "Two hands on the hilt, little lateral drift. Dolmen Press can replace the low stamps. Get around the overhead or meet the brace with an axe.",
    "rime": "The point comes to rest before a glide. Whiteout Shards can follow a repeated left escape late. Change direction between the broad cut and the newly aimed thrust.",
    "thunder": "The hand waits at the scabbard. A lateral escape can draw two aimed drops and a fast draw in place of the early switch. Keep moving through the third warning and avoid clustering under the rods.",
    "verdant": "A low sowing motion precedes the hook. Late right escapes can draw Trellis Vault. Jump the low entry, then dodge the new hook separately.",
    "hollow": "The turned back hides a low cut. The approach crosses the old firing line. A late left exit can call both flanks of Noonday Void. Abandon the mark and sprint against the pull.",
    "starlit": "Follow the raised point. Five Lanterns can become Hunting Stars after a repeated lateral escape. Leave each fresh mark and watch the last lift.",
    "hourglass": "The second approach step comes earlier in the lower phases. A retreat can exchange the pendulum for Borrowed Second. Leave the old line empty until the return.",
    "crimson": "Two fast crossing hooks can close into a scissor. A late rush can invite Three Claws. Wait through both passing cuts, jump the last turn and strike in recovery.",
    "tide": "Row back, then break forward. A close entry can go from Split Stream to Whirlpool Stair. Stay outside the two hooks and let the undertow finish.",
    "iron": "A square advance under a tight guard. The left escape can lead to Battering Line. Sidestep the ram, then leave the hammer's newly chosen spot.",
    "dune": "A sliding crescent alternates shoulders on successive approaches. The late right escape can call Shifting Sickle. Jump the pass and clear the opposite flank.",
    "echo": "The opening angle repeats in pairs. A familiar lateral escape can draw Answering Bells. Sidestep the second point, then stay clear of the original mark.",
    "dawn": "The salute opens a fan of light. Closing late can draw Sky Ladder. Jump, duck, then dodge the newly raised mark. Look away as the sun gathers.",
    "venom": "A folded wrist opens to a long point. A repeated right escape can call Snake's Nest. Clear the low turn and both stabs, then stay clear of the curling tip.",
}


@dataclass(frozen=True)
class Run:
    head: str
    launch: str
    rows: dict
    pressure: dict
    footwork: dict = field(default_factory=dict)


def require(ok, why):
    if not ok:
        raise ValueError(why)


def read_values(data, names, key):
    row = {}
    for item in data.split():
        name, sep, value = item.partition("=")
        require(sep and value and name not in row, f"Malformed value for {key}")
        if name in ("step", "returned"):
            require(re.fullmatch(r"\d+/\d+", value), f"Missing denominator for {key}")
            value, row[name + "Of"] = value.split("/")
        row[name] = value
    require(set(row) == set(names), f"Unexpected fields for {key}")
    for name, value in row.items():
        if name in ("sequence", "shield", "end"):
            continue
        if name in ("hp", "dealt"):
            require(math.isfinite(float(value)) and float(value) >= 0, f"Bad {name} for {key}")
            continue
        require(re.fullmatch(r"\d+", value) or (name in ("first20", "stopped") and value == "-1"),
                f"Bad {name} for {key}")
        row[name] = int(value)
    return row


def parse(log, *, need_pressure=False, include_turns=False):
    rows, extra, footwork = {}, {}, {}
    for line in log.splitlines():
        item = IDENTITY.fullmatch(line)
        if not item:
            continue
        family, number, school, reply, values = item.groups()
        index = int(number)
        key = (index, reply)
        require(0 <= index < len(SCHOOLS) and SCHOOLS[index] == school and reply in RESPONSES,
                f"Unknown school or response {key}")
        if family == "FOOTWORK":
            require(key not in footwork, f"Duplicate footwork sample for {key}")
            footwork[key] = read_values(values, TURNS, key)
            continue
        if family == "PRESSURE":
            require(key not in extra, f"Duplicate pressure sample for {key}")
            extra[key] = read_values(values, EXTRA, key)
            continue
        require(key not in rows, f"Duplicate sample for {key}")
        # The first 112-bout control predates the four observation counts.
        # Keep absent evidence absent and reject any mixed schema.
        expected = FIELDS[3:] if need_pressure or " probes=" in values else FIELDS[3:-5]+["sequence"]
        r = read_values(values, expected, key)
        if rows:
            previous = next(iter(rows.values()))
            require(("probes" in previous) == ("probes" in r), "Mixed measurement formats")
        r.update(index=index, school=school, response=reply)
        require(0 < r["ticks"] <= 442 and r["chains"] and r["threats"], f"Empty fight for {key}")
        require(r["shield"] in ("true", "false") and r["step"] <= r["stepOf"]
                and r["returned"] <= r["returnedOf"] <= r["swings"] and r["full"] <= r["swings"]
                and r["untouched"] <= r["threats"] and r["first20"] <= r["ticks"],
                f"Contradictory sample for {key}")
        require(reply != "SHIELD" or r["raised"], f"No working shield for {key}")
        require(reply != "HUG" or r["full"], f"No charged swing for {key}")
        require(re.fullmatch(r"(-?\d+@\d+,)+", r["sequence"]), f"Malformed attack list for {key}")
        starts = [tuple(map(int, s.split("@"))) for s in r["sequence"][:-1].split(",")]
        require(len(starts) == r["chains"] and all(at <= r["ticks"] for _, at in starts)
                and all(a[1] < b[1] for a, b in zip(starts, starts[1:]))
                and sum(a[0] == b[0] for a, b in zip(starts, starts[1:])) == r["consecutive"],
                f"Attack sequence disagrees with counts for {key}")
        rows[key] = r
    require(len(rows) == len(SCHOOLS)*len(RESPONSES), "Need seven approaches for every school")
    require(not (need_pressure or extra) or extra.keys() == rows.keys(), "Missing pressure samples")
    for key, p in extra.items():
        r = rows[key]
        require(p["end"] in ("guest", "master", "time") and ((p["stopped"] < 0) == (p["end"] == "time"))
                and p["wounds"] + p["blocks"] <= p["contacts"] <= p["beats"]
                and p["catches"] <= min(p["binds"], p["blocks"])
                and (not p["catches"] or p["shieldRest"] and key[1] == "SHIELD")
                and p["retorts"] <= r["arrow"] + r["swings"]
                and p["start"] == int(r["sequence"].split(",", 1)[0].split("@")[1]),
                f"Contradictory pressure sample for {key}")
    if footwork:
        require(footwork.keys() == rows.keys() == extra.keys(), "Missing alternating turns")
        for key, t in footwork.items():
            require(t["longest"] <= min(8, t["turns"]) and t["turns"] <= rows[key]["chains"]
                    and (not t["attempts"] or t["longest"] >= 4)
                    and t["correct"] + t["wrong"] <= t["attempts"] <= extra[key]["adjusted"],
                    f"Contradictory footwork sample for {key}")
    return (rows, extra, footwork) if include_turns else (rows, extra)


def checked_log(folder, suite, entry):
    return checked_suite(folder, suite, [entry])


def checked_suite(folder, suite, entries):
    result = json.loads((folder/"result.json").read_bytes())
    manifest = json.loads((folder/"manifest.json").read_bytes())
    head = result["head"]
    launch = result["launchId"]
    require(re.fullmatch("[0-9a-f]{40}", head) and re.fullmatch("[0-9a-f-]{36}", launch)
            and result["suite"] == suite and result["status"] == "passed"
            and result["verificationIssues"] == [] and manifest["verificationIssues"] == []
            and manifest["focusedClientGate"] == "passed" and manifest["completedEntries"] == entries
            and manifest["provenance"]["checkoutSha"] == head and manifest["provenance"]["launchId"] == launch,
            f"Incomplete {suite} receipt in {folder}")
    commands = [cmd for cmd in result["commands"] if cmd.get("log") == "native.log"]
    raw = (folder/"native.log").read_bytes()
    require(len(commands) == 1 and commands[0]["exit"] == 0
            and hashlib.sha256(raw).hexdigest() == commands[0]["logSha256"], "Receipt/log mismatch")
    return head, launch, raw.decode("utf-8", errors="replace")


def read_run(folder, *, need_pressure=False):
    head, launch, log = checked_log(folder, "seven-reads", ENTRY)
    return Run(head, launch, *parse(log, need_pressure=need_pressure, include_turns=True))


def table(path, fields, rows):
    with path.open("w", encoding="utf-8", newline="") as out:
        w = csv.DictWriter(out, fields, delimiter="\t", lineterminator="\n")
        w.writeheader()
        w.writerows(rows)


def ratio(n, d):
    return f"{n}/{d} ({n/d:.0%})" if d else "—"


def elapsed(t):
    return "—" if t < 0 else f"{t/20:.2f}s"


def scored(r, p):
    return (ratio(p["wounds"], p["beats"]), ratio(p["beats"]-p["contacts"], p["beats"]),
            ratio(p["retorts"], r["swings"]+r["arrow"]),
            ratio(r["consecutive"], r["chains"]-1), ratio(r["returned"], r["returnedOf"]))


def report(before, after):
    note = [
        "# Sixteen masters in the practice rings", "",
        f"Earlier run {before.head} · {before.launch}",
        "", f"Current run {after.head} · {after.launch}", "",
        "Seven fixed responses per school in Minecraft. One server-controlled Fabric challenger per ring, eight rings at a time. "
        "Normal difficulty, 512 HP, iron chestplate, shield, diamond sword or bow, Sovereign Gale. "
        "Each bout lasts at most 442 ticks. Timings below assume 20 ticks per second. "
        "The challenger respects an imposed shield cooldown. These single trials do not estimate an ordinary player's win rate.", "",
        "## At a glance", "",
        "| Response | HP loss events before → now | No loss before → now | Same move twice before → now | Current clean escapes from technique beats |",
        "|---|---|---|---|---|",
    ]
    for action in RESPONSES:
        keys = [(i, action) for i in range(len(SCHOOLS))]
        old, new = ([run.rows[key] for key in keys] for run in (before, after))
        def pair(f):
            return f"{f(old)} → {f(new)}"
        losses = pair(lambda rows: sum(r["losses"] for r in rows))
        clean = pair(lambda rows: sum(r["losses"] == 0 for r in rows))
        repeat = pair(lambda rows: sum(r["consecutive"] for r in rows))
        misses = sum(after.pressure[k]["beats"]-after.pressure[k]["contacts"] for k in keys)
        beats = sum(after.pressure[k]["beats"] for k in keys)
        note.append(f"| {action} | {losses} | {clean} | {repeat} | {ratio(misses, beats)} |")
    note.extend([
        "", "## How to read a bout", "",
        "BOW keeps distance and shoots. CIRCLE orbits. HUG rushes in and attacks. READ saves a step for late warnings and counters recovery. "
        "SHIELD keeps the board raised when available. STEP tries a lateral step every 23 ticks. YIELD retreats without shooting.", "",
        "HP loss events count ticks with a net loss from any cause, including a projectile or condition. "
        "A technique beat counts one completed named or school-form strike against the current challenger. "
        "A contact needs a valid physical crossing and admission. An escape means no admitted contact. "
        "A wound requires a net health loss on that very strike. Blocks and invulnerability can prevent it.", "",
        "The reply column counts challenger attacks followed by lost health within eleven ticks, once per attempt. It measures timing alone. "
        "Repeats count identical consecutive attack starts. Counters count recovery attacks that landed. "
        "The first 20 HP lost and the actual finish are separate. A dash means no event or no attempts. "
        "Earlier runs lack contact measurements, so only like-for-like fields are paired. "
        "Later-phase examples below describe the move choices. The 112 control bouts are separate from any late-phase fixtures.", "",
        "[Original fields](Seven-replies.tsv) · [Additional measurements](Master-pressure.tsv)",
    ])
    if after.footwork:
        note.extend([
            "", "## Alternating exits", "",
            "The timing challenger alternates sides. A master can estimate the next departure only after "
            "four consecutive visible turns. These counts describe opening marks against READ. A matching "
            "direction can still miss. Unresolved guesses include pauses, injury, sight breaks and interrupted cuts. "
            "The longest observed run is capped at eight.", "",
            "[All seven responses per school](Master-footwork.tsv)", "",
            "| School | Visible turns | Longest alternating run | Adjusted marks | Same side as forecast | Other side | Unresolved |",
            "|---|---|---|---|---|---|---|",
        ])
        for i, name in enumerate(SCHOOLS):
            t = after.footwork[i, "READ"]
            unresolved = t["attempts"] - t["correct"] - t["wrong"]
            note.append(f"| {name.title()} | {t['turns']} | {t['longest']} | {t['attempts']} | "
                        f"{t['correct']} | {t['wrong']} | {unresolved} |")
    for i, name in enumerate(SCHOOLS):
        entries = [after.pressure[i, action] for action in RESPONSES]
        def total(label):
            return sum(e[label] for e in entries)
        note.extend([
            "", f"## {name.title()}", "", LESSONS[name], "",
            f"Across seven approaches the master began {total('approaches')} pursuit routes, changed {total('changed')} first forms "
            f"and adjusted {total('adjusted')} opening marks after seeing repeated exits. "
            f"Of {total('blocks')} confirmed shield blocks, {total('catches')} held binds turned the shield. "
            f"The master signalled {total('binds')} binds.", "",
            "| Response | Losses before → now | First 20 before → now | Wounds | Escapes | Replies | Repeats | Counters | Finish |",
            "|---|---|---|---|---|---|---|---|---|",
        ])
        for action in RESPONSES:
            key = (i, action)
            a, r, p = before.rows[key], after.rows[key], after.pressure[key]
            stop = "time limit" if p["end"] == "time" else f"{p['end']} fell at {elapsed(p['stopped'])}"
            note.append(f"| {action} | {a['losses']} → {r['losses']} | {elapsed(a['first20'])} → {elapsed(r['first20'])} | "
                        + " | ".join(scored(r, p)) + f" | {stop} |")
    return "\n".join(note)+"\n"


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("earlier", type=Path)
    ap.add_argument("later", type=Path)
    ap.add_argument("output", type=Path)
    args = ap.parse_args()
    earlier = read_run(args.earlier)
    later = read_run(args.later, need_pressure=True)
    require(earlier.launch != later.launch, "Expected two different launches")
    summary = report(earlier, later)
    args.output.mkdir(parents=True, exist_ok=True)
    keys = sorted(later.rows)
    table(args.output/"Seven-replies.tsv", FIELDS, (later.rows[k] for k in keys))
    table(args.output/"Master-pressure.tsv", FIELDS[:3]+EXTRA,
          (dict(index=i, school=SCHOOLS[i], response=how, **later.pressure[i, how]) for i, how in keys))
    if later.footwork:
        table(args.output/"Master-footwork.tsv", FIELDS[:3]+TURNS,
              (dict(index=i, school=SCHOOLS[i], response=how, **later.footwork[i, how]) for i, how in keys))
    (args.output/"Master-comparison.md").write_text(summary, encoding="utf-8", newline="\n")
    for line in summary.splitlines()[8:19]:
        print(line.replace("→", "->").replace("—", "-"))


if __name__ == "__main__":
    main()
