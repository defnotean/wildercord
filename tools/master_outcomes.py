"""Read the eight matched Sword Master outcome suites without mixing loadouts.

python tools/master_outcomes.py <output> <receipt> [<receipt> ...]
Use --partial to inspect individual pairs while a native batch is running.
Use --inspect-starts RECEIPT alone to diagnose an unequal trial without pooling it.
Use repeated --earlier for a prior set of equal-kit receipts. Point --controls
at two seven-reads receipts to report those older fixtures separately.
"""

import argparse
import json
import math
import re
from dataclasses import dataclass
from pathlib import Path
from statistics import median

try:
    from .master_results import SCHOOLS, checked_log, checked_suite, read_run, ratio, require, table
except ImportError:
    from master_results import SCHOOLS, checked_log, checked_suite, read_run, ratio, require, table


RESPONSES = ("CIRCLE", "STEP", "YIELD", "HUG", "SHIELD", "BOW", "READ")
LANES = (*RESPONSES, "FINISH")
PAIRS = {"outcomes-" + school: (i, "dev.wildercord.aura.world.Master" + school.title() + "OutcomesTest")
         for i, school in enumerate(SCHOOLS) if i % 2 == 0}
# One launch can cover several entries. It remains one receipt and
# cannot be mixed with a second copy of either independent pair.
GROUPS = {"outcomes-tide-dune": ("outcomes-tide", "outcomes-dune")}
TEST_LINE = r"^\[\d\d:\d\d:\d\d\] \[Test thread/INFO\] \(Minecraft\) \[STDOUT\]: "
SCENE = re.compile(TEST_LINE + r"WILDERCORD_NATIVE_SCENE (\{.*\})$")
CLOSED = re.compile(TEST_LINE + r"COURT_CLOSED first=(\d+) session=(\d+)$")
ROW = re.compile(r"^\[[^\]]+\] \[Server thread/INFO\] \(Minecraft\) \[STDOUT\]: COURT (.*)$")
PRESSURE = "blocks binds catches adjusted approaches beats contacts wounds changed".split()
KEYS = ("format limit index mark school mode result credited hpStart hpEnd masterStart masterMax masterEnd "
        "masterLoss restored ticks attempts steps held raised feint observed pressure attacks losses chains").split()
BASE = ("index school mode mark result credited ticks seconds firstWarning firstLoss hpEnd masterStart masterEnd "
        "masterLoss restored chains repeated unique warned held raised feint observed steps attempts").split()
RATES = ("techniqueWounds techniqueBeats bladeMisses contacts blocked binds catches adjusted changed approaches "
         "retaliations exposed attacks wounds recoveries clean ready attempted converted").split()
METRICS = BASE + RATES + ["sequence"]
LIMIT = 1080


def integer(value, low=0, high=10**6):
    return type(value) is int and low <= value <= high


def number(value, low=0, high=10**6):
    return type(value) in (int, float) and math.isfinite(value) and low <= value <= high


def unique_fields(pairs):
    result = {}
    for key, value in pairs:
        require(key not in result, f"Repeated JSON property {key}")
        result[key] = value
    return result


def inspect(row):
    """Validate observable boundaries independently of the test's pass flag."""
    require(type(row) is dict and set(row) == set(KEYS), "Unfamiliar outcome event")
    index, mode, duration = row["index"], row["mode"], row["ticks"]
    require(integer(index, 0, 15) and row["school"] == SCHOOLS[index] and mode in LANES,
            "Unknown school or play style")
    key = (index, mode)
    expected = 900 + index if mode == "FINISH" else 7 * index + RESPONSES.index(mode)
    require(integer(row["format"], 1, 2 if mode == "FINISH" else 1) and
            row["limit"] == LIMIT and row["mark"] == expected and
            integer(duration, 1, LIMIT), f"Wrong protocol or clock {key}")
    require(all(number(row[k]) for k in ("hpStart", "hpEnd", "masterStart", "masterMax", "masterEnd",
                                         "masterLoss", "restored")), f"Invalid health {key}")
    require(row["hpStart"] == 20 and row["hpEnd"] <= 20 and row["masterMax"] >= 1000 and
            row["masterStart"] == (6 if mode == "FINISH" else row["masterMax"]) and
            row["masterEnd"] <= row["masterMax"] and abs(row["masterEnd"] - row["masterStart"] +
            row["masterLoss"] - row["restored"]) < .015, f"Starting kit or master balance {key}")
    result = ("both" if not row["hpEnd"] and not row["masterEnd"] else
              "guest" if not row["hpEnd"] else "master" if not row["masterEnd"] else "time")
    require(row["result"] == result and row["credited"] is (result == "master") and
            (result != "time" or duration == LIMIT), f"Incorrect endpoint or clear {key}")
    require(all(integer(row[k], 0, duration) for k in ("attempts", "steps", "held", "raised", "feint", "observed"))
            and row["steps"] <= row["attempts"] and (mode != "STEP" or row["steps"]) and
            (mode != "SHIELD" or row["held"]), f"Impossible activity {key}")
    p = row["pressure"]
    require(set(p) == set(PRESSURE) and all(integer(n, 0, duration) for n in p.values()) and
            p["wounds"] + p["blocks"] <= p["contacts"] <= p["beats"] and
            p["catches"] <= min(p["binds"], p["blocks"]), f"Contradictory contacts {key}")
    losses, attacks, chains = row["losses"], row["attacks"], row["chains"]
    require(all(type(rows) is list for rows in (losses, attacks, chains)) and chains,
            f"No attack record {key}")
    last = 0
    for hit in losses:
        require(set(hit) == {"tick", "amount"} and integer(hit["tick"], last, duration-1) and
                number(hit["amount"], 0, 20) and hit["amount"] > 0, f"Unordered HP loss {key}")
        last = hit["tick"]
    require(abs(sum(hit["amount"] for hit in losses) + row["hpEnd"] - 20) < .001,
            f"Guest health does not balance {key}")
    if row["hpEnd"] == 0:
        require(losses and losses[-1]["tick"] == duration-1, f"Death without a terminal wound {key}")
    last = -14
    for blow in attacks:
        require(set(blow) == {"tick", "arrow", "charge", "dealt"} and
                integer(blow["tick"], last+14, duration-1) and blow["arrow"] is (mode == "BOW") and
                number(blow["charge"], .89, 1) and number(blow["dealt"]) and
                (not blow["arrow"] or blow["dealt"] == 0), f"Invalid charged attack {key}")
        last = blow["tick"]
    require((mode not in ("BOW", "HUG") or attacks) and (mode not in ("STEP", "YIELD", "CIRCLE", "SHIELD")
            or not attacks) and sum(a["dealt"] for a in attacks) <= row["masterLoss"]+.015,
            f"Wrong item use or damage {key}")
    last = -1
    for i, c in enumerate(chains):
        end = chains[i+1]["at"] if i+1 < len(chains) else duration
        require(set(c) == {"at", "move", "phase", "warnings", "open", "close", "available"}
                and integer(c["at"], last+1, duration-1) and integer(c["phase"], 0, 2)
                and integer(c["move"], -5000, 5000) and c["move"] != 0 and
                integer(c["warnings"], 0, end-c["at"]) and
                all(integer(c[k], -1, end) for k in ("open", "close", "available")),
                f"Inconsistent warning {key}")
        if c["open"] < 0:
            require(c["close"] == c["available"] == -1, f"Phantom recovery {key}")
        else:
            require(c["at"] < c["open"] < c["close"] <= end and
                    (c["available"] == -1 or c["open"] <= c["available"] < c["close"]),
                    f"Displaced opening {key}")
        last = c["at"]
    if row["format"] == 2:
        require(mode == "FINISH" and row["held"] > 0 and row["attempts"] == 0,
                f"Missing finishing defence {key}")
        require(all(any(c["available"] >= 0 and max(c["open"]+2, c["available"]) <= a["tick"] < c["close"]
                        for c in chains) for a in attacks), f"Early finishing swing {key}")
    return key


def score(row):
    inspect(row)
    chains, losses, attacks = row["chains"], row["losses"], row["attacks"]
    ticks = row["ticks"]
    windows = [c for c in chains if c["open"] >= 0]
    clean = [c for c in windows if not any(c["at"] <= h["tick"] <= c["open"] for h in losses)]
    ready = [c for c in clean if c["available"] >= 0 and
             not any(c["open"] < h["tick"] <= c["available"] for h in losses)]
    replies = [[a for a in attacks if not a["arrow"] and c["available"] <= a["tick"] < c["close"]]
               for c in ready]
    # A win or death decides the outcome. A timed-out shot near the end
    # may have too little observation time to classify as safe.
    def punished(a):
        return any(0 < loss["tick"] - a["tick"] <= 12 for loss in losses)
    exposed = [a for a in attacks if row["result"] != "time" or a["tick"]+12 < ticks or punished(a)]
    p = row["pressure"]
    r = {k: row[k] for k in BASE if k in row}
    r.update(seconds=ticks/20, firstWarning=chains[0]["at"],
             firstLoss=losses[0]["tick"] if losses else -1, chains=len(chains),
             repeated=sum(a["move"] == b["move"] for a, b in zip(chains, chains[1:])),
             unique=len({c["move"] for c in chains}), warned=sum(c["warnings"] for c in chains),
             techniqueWounds=p["wounds"], techniqueBeats=p["beats"],
             bladeMisses=p["beats"]-p["contacts"], contacts=p["contacts"], blocked=p["blocks"],
             binds=p["binds"], catches=p["catches"], adjusted=p["adjusted"], changed=p["changed"], approaches=p["approaches"],
             retaliations=sum(punished(a) for a in exposed), exposed=len(exposed), attacks=len(attacks),
             wounds=len(losses), recoveries=len(windows), clean=len(clean), ready=len(ready),
             attempted=sum(bool(plays) for plays in replies),
             converted=sum(any(a["dealt"] > 0 for a in plays) for plays in replies),
             sequence=",".join(f"{c['move']}@{c['at']}" for c in chains))
    return r


def trial_events(log, first):
    trials = {}
    for line in log.splitlines():
        match = ROW.fullmatch(line)
        if not match:
            continue
        row = json.loads(match[1], object_pairs_hook=unique_fields)
        key = inspect(row)
        require(key not in trials, f"Duplicate trial {key}")
        trials[key] = row
    expected = {(first+i, mode) for i in range(2) for mode in LANES}
    require(trials.keys() == expected, f"Expected exactly two schools with eight lanes in pair {first}")
    return trials


def parse(log, first):
    trials = trial_events(log, first)
    require(len({r["masterMax"] for r in trials.values()}) == 1, "Master health varied across lanes")
    require(len({r["format"] for k, r in trials.items() if k[1] == "FINISH"}) == 1,
            "Mixed finishing protocols in one receipt")
    return trials


@dataclass(frozen=True)
class Run:
    head: str
    launches: dict
    rows: dict


def group_events(log, launch):
    """An already verified native launch. Keep class and test-thread boundaries."""
    for line in log.splitlines():
        if "WILDERCORD_NATIVE_SCENE" in line:
            match = SCENE.fullmatch(line)
            require(match, "Malformed native scene boundary")
            event = json.loads(match[1], object_pairs_hook=unique_fields)
            require(event["launchId"] == launch, "Scene from a different launch")
            yield event["event"], event["phase"], event["suite"]
        elif "COURT_CLOSED" in line:
            match = CLOSED.fullmatch(line)
            require(match, "Malformed world closure")
            yield "closed", int(match[1]), int(match[2])
        elif ROW.fullmatch(line):
            yield "trial", None, line


def grouped_rows(events, pairs):
    events = iter(events)
    combined = {}
    for session, pair in enumerate(pairs, start=1):
        first, entry = PAIRS[pair]
        for start in [("start", "setup", entry), ("phase", "run", entry)]:
            require(next(events, None) == start, f"Missing start of {entry}")
        body = []
        event = next(events, None)
        while event and event[0] == "trial":
            body.append(event[2])
            event = next(events, None)
        require(event == ("closed", first, session), f"Unverified world closure for {entry}")
        for end in [("phase", "cleanup", entry), ("end", "returned", entry)]:
            require(next(events, None) == end, f"Missing end of {entry}")
        combined.update(parse("\n".join(body), first))
    require(next(events, None) is None, "Extra trials or scenes in the grouped launch")
    return combined


def load(folders, partial=False):
    head = None
    launches, rows, covered = {}, {}, set()
    for folder in folders:
        suite = json.loads((folder/"result.json").read_bytes())["suite"]
        pairs = GROUPS.get(suite, (suite,))
        require(all(pair in PAIRS and pair not in covered for pair in pairs),
                f"Unexpected or repeated receipt {suite}")
        if suite in GROUPS:
            sha, launch, log = checked_suite(folder, suite, [PAIRS[p][1] for p in pairs])
            current = grouped_rows(group_events(log, launch), pairs)
        else:
            first, entry = PAIRS[suite]
            sha, launch, log = checked_log(folder, suite, entry)
            current = parse(log, first)
        require((head is None or head == sha) and launch not in launches.values(),
                "Results must share a revision and have independent launches")
        head = sha
        launches[suite] = launch
        covered.update(pairs)
        rows.update(current)
    require(rows and (partial or covered == PAIRS.keys()), "Need all eight outcome pairs")
    require(len({r["masterMax"] for r in rows.values()}) == 1, "Maximum health varied across pairs")
    require(len({r["format"] for k, r in rows.items() if k[1] == "FINISH"}) == 1,
            "Mixed finishing protocols across pairs")
    return Run(head, launches, rows)


def endpoint(r):
    who = {"guest": "Loss", "master": "Clear", "both": "Both", "time": "Alive ≥"}[r["result"]]
    return f"{who} {r['seconds']:.2f}s"


def rate(rows, num, den):
    return ratio(sum(r[num] for r in rows), sum(r[den] for r in rows))


def rollup(rows, name):
    def median_time(outcome):
        seconds = [r["seconds"] for r in rows if r["result"] == outcome]
        return f"{median(seconds):.2f}s" if seconds else "—"
    def count(key):
        return sum(r["result"] == key for r in rows)
    starts = sum(r["chains"] for r in rows)
    return [name, f"{count('master')}/{count('guest')}/{count('time')}/{count('both')}",
            median_time("master"), median_time("guest"),
            rate(rows, "warned", "ticks"), rate(rows, "techniqueWounds", "techniqueBeats"),
            rate(rows, "bladeMisses", "techniqueBeats"), rate(rows, "retaliations", "exposed"),
            ratio(sum(r["repeated"] for r in rows), starts-len(rows)), rate(rows, "converted", "ready")]


def block(lines, title, groups):
    lines.extend(["", "## " + title, "",
                  "| Group | Clear / loss / time / both | Median clear | Median loss | Winding up | Wounded | Missed | Punished | Repeated | Earned returns |",
                  "|---|---|---|---|---|---|---|---|---|---|"])
    for label, group in groups:
        lines.append("| " + " | ".join(rollup(group, label)) + " |")


CHECKPOINTS = (5, 10, 20, 30, 40, 54)


def timeline(run):
    """Cumulative events and current status. Leave HP blank after a completed bout."""
    for key in sorted(run.rows):
        if key[1] == "FINISH":
            continue
        row = run.rows[key]
        for second in CHECKPOINTS:
            tick = second * 20
            seen = min(tick, row["ticks"])
            status = row["result"] if tick >= row["ticks"] else "active"
            losses = [h for h in row["losses"] if h["tick"] < seen]
            hp = max(0, 20 - sum(h["amount"] for h in losses))
            attacks = [a for a in row["attacks"] if a["tick"] < seen]
            yield dict(school=row["school"], mode=row["mode"], seconds=second, observedTicks=seen,
                       status=status, hp=round(hp, 4) if status in ("active", "time") else None,
                       lossEvents=len(losses), declared=sum(c["at"] < seen for c in row["chains"]),
                       attempts=len(attacks), damagingSwings=sum(a["dealt"] > 0 for a in attacks))


# Each visible recovery has a single first opportunity. Judge the first
# damaging strike only. A longer recovery cannot earn two clean counters.
OPENING_FIELDS = ("index school mode move phase start open close ready attempts landed damage "
                  "firstLoss observedAfter hpAfter result").split()
SAFETY_TICKS = 12


def openings(row):
    """No-loss proof for full-health recoveries. All clocks are zero based."""
    inspect(row)
    if row["mode"] == "FINISH":
        return
    for c in row["chains"]:
        if c["open"] < 0:
            continue
        available = c["available"]
        swings = [a for a in row["attacks"] if not a["arrow"] and 0 <= available <= a["tick"] < c["close"]]
        blow = next((a for a in swings if a["dealt"] > 0), None)
        first = next((h["tick"] for h in row["losses"] if h["tick"] >= c["at"]), None)
        landed = blow["tick"] if blow else None
        after = min(row["ticks"]-1-landed, SAFETY_TICKS) if blow else None
        hp = None
        if blow:
            hp = max(0, row["hpStart"] - sum(h["amount"] for h in row["losses"] if h["tick"] <= landed+after))
        if available < 0:
            status = "unavailable"
        elif first is not None and first <= available:
            status = "wounded"
        elif not swings:
            status = "unused"
        elif not blow:
            status = "missed"
        elif first is not None and first <= landed:
            status = "trade"
        elif first is not None and first <= landed+after:
            status = "hit back"
        elif after == SAFETY_TICKS:
            status = "clean"
        elif row["result"] == "master":
            status = "clear"
        else:
            status = "censored"
        yield dict(index=row["index"], school=row["school"], mode=row["mode"], move=c["move"], phase=c["phase"],
                   start=c["at"], open=c["open"], close=c["close"], ready=available if available >= 0 else None,
                   attempts=len(swings), landed=landed, damage=blow["dealt"] if blow else None, firstLoss=first,
                   observedAfter=after, hpAfter=round(hp, 4) if hp is not None else None, result=status)


def counterplay(run):
    """Keep the raw starts separate from the six-HP finishing exercise."""
    windows, endings = [], {}
    for key in sorted(run.rows):
        row = run.rows[key]
        if row["mode"] == "FINISH":
            continue
        current = list(openings(row))
        windows.extend(current)
        clean = [w for w in current if w["result"] in ("clean", "clear")]
        first = row["losses"][0] if row["losses"] else None
        endings[key] = dict(index=row["index"], school=row["school"], mode=row["mode"], result=row["result"],
            lossEvents=len(row["losses"]), firstLoss=first["tick"] if first else None,
            firstAmount=first["amount"] if first else None,
            lethalFirst=row["hpEnd"] == 0 and len(row["losses"]) == 1,
            healthLost=row["masterLoss"], regained=row["restored"],
            retained=round(row["masterStart"] - row["masterEnd"], 4),
            clean=len(clean), censored=sum(w["result"] == "censored" for w in current),
            firstMove=clean[0]["move"] if clean else None,
            firstOpening=clean[0]["open"] if clean else None,
            firstReturn=clean[0]["landed"] if clean else None)
    return windows, endings


def lethal_first(endings, school):
    deaths = [endings[school, mode] for mode in RESPONSES if endings[school, mode]["result"] in ("guest", "both")]
    return ratio(sum(d["lethalFirst"] for d in deaths), len(deaths))


def examples(text, schools, endings):
    text.extend(["", "## Clean returns and lasting damage", "",
        "A first decrease is lethal when the challenger's only recorded HP loss ends the fight. "
        "Several damage sources can share a server sample. The other columns use only the timed approach. "
        "An opening starts at the first visible recovery tick. Its first damaging return must avoid HP loss "
        "from the attack declaration through twelve ticks after that return, or end in a clean win sooner. "
        "A timeout cuts short the observation. A clean counter can still lead to a later loss.", "",
        "| School | First decrease lethal / deaths | Move ID before first clean reply | Opening → reply (ticks) | Clean replies | Censored | HP removed | HP restored | HP still missing |",
        "|---|---:|---|---|---:|---:|---:|---:|---:|"])
    for i in schools:
        r = endings[i, "READ"]
        mark = r["firstMove"] if r["firstMove"] is not None else "—"
        ticks = "—" if r["firstReturn"] is None else f"{r['firstOpening']} → {r['firstReturn']}"
        text.append(f"| {SCHOOLS[i].title()} | {lethal_first(endings, i)} | {mark} | {ticks} | {r['clean']} | {r['censored']} | "
                    f"{r['healthLost']:.2f} | {r['regained']:.2f} | {r['retained']:.2f} |")
    text.extend(["", "HP columns cover every measured health change for the master over that whole attempt. "
        "A health gain does not identify its cause. Tick zero is the bell.", "",
        "[Recovery windows](Master-openings.tsv) · [Full-start health and returns](Master-endings.tsv)"])


def lines_for(run, rows, endings=None):
    schools = sorted({key[0] for key in rows})
    text = [
        "# Survival outcomes across the schools", "",
        f"{run.head} · {len(schools)}/16 schools · {len(schools)*7} full-health starts", "",
        "One independent attempt per school and style. The challenger has 20 HP, Protection IV netherite, "
        "a Sharpness V netherite sword, a shield, a Power V bow, 64 arrows and Sovereign Gale. "
        f"The master's measured full health was {next(iter(run.rows.values()))['masterMax']:g} HP. "
        "Normal difficulty and natural healing off for the challenger. Master regeneration remains active. "
        "The local player observes Fabric Survival guests with scripted movement. Each trial runs for up to "
        "1,080 server ticks. Times assume 20 ticks per second.", "",
        "A clear requires a recorded school victory. A loss means the guest died. "
        "Alive at the limit is a censored observation. Only completed results enter the corresponding medians. "
        "The seven responses represent specific movement and item-use decisions. One run cannot estimate a human win rate.", "",
        "| School | Circle | Step | Back away | Rush | Shield | Bow | Timed |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for index in schools:
        text.append("| " + SCHOOLS[index].title() + " | " +
                    " | ".join(endpoint(rows[index, mode]) for mode in RESPONSES) + " |")
    text.extend(["", "[Each full start and action sequence](Master-outcomes.tsv)", "",
                 "Circle keeps moving laterally. Step attempts Aura Step every 23 ticks. Back away yields space. "
                 "Rush closes and swings repeatedly. Shield holds the guard. Bow draws, aims and consumes actual arrows. "
                 "Timed reads public warnings, changes sides, attempts late steps and swings in visible recovery. "
                 "Circle, step, back away and shield are passive defence controls."])
    points = list(timeline(run))
    text.extend(["", "## Challengers still fighting", "",
                 "Counts at each point include the survivors at the observation limit. "
                 "A clear ends a fight and appears separately in the outcomes.", "",
                 "| Response | " + " | ".join(f"{t}s" for t in CHECKPOINTS) + " |",
                 "|" + "---|" * (len(CHECKPOINTS)+1)])
    for mode in RESPONSES:
        alive = [sum(p["status"] in ("active", "time") for p in points
                     if p["mode"] == mode and p["seconds"] == sec) for sec in CHECKPOINTS]
        text.append("| " + mode.title() + " | " + " | ".join(map(str, alive)) + " |")
    text.extend(["", "[HP and actions at every checkpoint](Master-timeline.tsv)"])
    block(text, "By response", [(m.title(), [rows[i, m] for i in schools]) for m in RESPONSES])
    block(text, "By school", [(SCHOOLS[i].title(), [rows[i, m] for m in RESPONSES]) for i in schools])
    examples(text, schools, endings if endings is not None else counterplay(run)[1])
    text.extend(["", "## Reading the measures", "",
                 "- Winding up counts observed warning ticks divided by the entire fight, including the opening pause.",
                 "- Wounded and missed use completed technique beats. A miss requires no blade contact. "
                 "Blocks and other contacts without damage count in neither numerator. "
                 "The HP loss trace also includes hazards and ordinary attacks.",
                 "- Punished counts sword swings and bow shots followed by HP loss within the next 12 ticks. "
                 "An unanswered swing near the time limit is left unscored. This measures timing and does not imply causation.",
                 "- Repeated counts identical consecutive move IDs over adjacent pairs within individual trials. "
                 "Negative IDs denote ordinary or specialist animations. Positive IDs denote named techniques.",
                 "- Earned returns count visible recoveries after avoiding HP loss through the first charged, in-range "
                 "sword opportunity with sight of the master. One or more damaging swings during that opportunity earn "
                 "a single conversion. A held shield, an undrawn sword or distance can leave no opportunity. "
                 "A dash denotes a missing denominator.", "",
                 "## Independent late counters", "",
                 ("A separate guest stayed close behind a shield and waited two ticks into a visible recovery. "
                  if run.rows[schools[0], "FINISH"]["format"] == 2 else
                  "A separate timing guest used the original stepping routine. ") +
                 "Each master was set to 6 HP once at admission. "
                 "The master could regenerate and fight freely. These are finishing attempts. "
                 "They do not contribute to the full-health results or their medians.", "",
                 "| School | Finish from 6 HP | Master HP left | Regained | Damage dealt | Returns |",
                 "|---|---|---|---|---|---|"])
    for i in schools:
        r = rows[i, "FINISH"]
        text.append(f"| {SCHOOLS[i].title()} | {endpoint(r)} | {r['masterEnd']:.1f} | "
                    f"{r['restored']:.1f} | {r['masterLoss']:.1f} | {ratio(r['converted'], r['ready'])} |")
    text.extend(["", "[Finishing attempts](Master-finishes.tsv) · [Server events](Master-trial-events.jsonl)",
                 "", "## Native receipts", ""])
    text.extend(f"- {name} · {run.launches[name]}" for name in sorted(run.launches))
    return text


def paired(previous, current):
    require(previous.rows.keys() == current.rows.keys() and previous.head != current.head,
            "Compare equal coverage on two revisions")
    for key in previous.rows:
        a, b = previous.rows[key], current.rows[key]
        if key[1] == "FINISH":
            # The finishing exercises are independent and never enter the
            # full-health matched table. Still validate both event streams.
            inspect(a)
            inspect(b)
            continue
        require(all(a[k] == b[k] for k in ("format", "mark", "limit", "hpStart", "masterMax", "masterStart")),
                f"Mismatched starts {key}")
    return [(score(previous.rows[k]), score(current.rows[k])) for k in sorted(current.rows) if k[1] != "FINISH"]


def write(out, current, earlier=None):
    comparisons = paired(earlier, current) if earlier else None
    rows = {k: score(current.rows[k]) for k in sorted(current.rows)}
    out.mkdir(parents=True, exist_ok=True)
    for name, end in (("outcomes", False), ("finishes", True)):
        table(out/f"Master-{name}.tsv", METRICS,
              (r for k, r in rows.items() if (k[1] == "FINISH") == end))
    (out/"Master-trial-events.jsonl").write_text(
        "".join(json.dumps(current.rows[k], separators=(",", ":")) + "\n" for k in rows),
        encoding="utf-8", newline="\n")
    points = list(timeline(current))
    table(out/"Master-timeline.tsv", list(points[0]), points)
    windows, endings = counterplay(current)
    table(out/"Master-openings.tsv", OPENING_FIELDS, windows)
    table(out/"Master-endings.tsv", list(next(iter(endings.values()))), endings.values())
    text = lines_for(current, rows, endings)
    if comparisons:
        names = ["school", "mode"]
        fields = ["result", "seconds", "repeated", "chains", "warned", "ticks", *RATES]
        keys = [*names, *(tag+k.title() for k in fields for tag in ("old", "new"))]
        data = []
        for a, b in comparisons:
            pair = {k: a[k] for k in names}
            for k in fields:
                pair.update({"old"+k.title(): a[k], "new"+k.title(): b[k]})
            data.append(pair)
        table(out/"Master-matched.tsv", keys, data)
        text.extend(["", "## Matched starts", "", f"Earlier revision {earlier.head}", ""])
        text.extend(f"- {s} · {earlier.launches[s]}" for s in sorted(earlier.launches))
        text.extend(["", "[Each matched attempt](Master-matched.tsv)"])
        old_ends = counterplay(earlier)[1]
        health = []
        for k, new in endings.items():
            old = old_ends[k]
            pair = {name: new[name] for name in ("school","mode")}
            for field in new:
                if field not in ("school","mode","index"):
                    label = field[0].upper()+field[1:]
                    pair.update({"old"+label:old[field], "new"+label:new[field]})
            health.append(pair)
        table(out/"Master-matched-health.tsv",list(health[0]),health)
        text.extend(["", "[Matched health and returns](Master-matched-health.tsv)", "",
                     "The first pair compares deaths on the first HP decrease across all seven starts. "
                     "Clean replies and final missing HP use the timed approach alone.", "",
                     "| School | Earlier first decrease lethal / deaths | Now | Earlier clean replies | Now | Earlier HP missing | Now |",
                     "|---|---:|---:|---:|---:|---:|---:|"])
        for i in sorted({k[0] for k in endings}):
            old, new = old_ends[i,"READ"], endings[i,"READ"]
            text.append(f"| {SCHOOLS[i].title()} | {lethal_first(old_ends, i)} | {lethal_first(endings, i)} | "
                        f"{old['clean']} | {new['clean']} | {old['retained']:.2f} | {new['retained']:.2f} |")
        block(text, "Earlier and current timing runs",
              [(tag, [p[i] for p in comparisons if p[i]["mode"] == "READ"])
               for i, tag in enumerate(("Earlier", "Current"))])
    (out/"Master-outcomes.md").write_text("\n".join(text)+"\n", encoding="utf-8", newline="\n")


def older_score(run, key):
    """The original fixture predates recovery windows and ordinary HP."""
    r = run.rows[key]
    p = run.pressure.get(key)
    row = dict(revision=run.head, receipt=run.launch, school=r["school"], mode=r["response"],
               ticks=r["ticks"], chains=r["chains"], repeated=r["consecutive"],
               seen=r.get("recognized"), losses=r["losses"], lost=float(r["hp"]), first20=r["first20"],
               recoveryHits=r["returned"], recoveryTries=r["returnedOf"], attempts=r["swings"]+r["arrow"],
               sequence=r["sequence"])
    row.update({k: p[k] if p else None for k in (
        "beats", "contacts", "wounds", "blocks", "binds", "catches", "retorts", "end", "stopped")})
    return row


def compare_controls(out, before, after):
    """Compare previously completed SevenReadsTest launches on their own protocol."""
    require(before.head != after.head and before.rows.keys() == after.rows.keys(), "Matched control runs required")
    rows = [older_score(run, key) for key in sorted(before.rows) for run in (before, after)]
    out.mkdir(parents=True, exist_ok=True)
    table(out/"Master-controls.tsv", list(rows[0]), rows)
    lines = ["# Original 512 HP controls", "", f"Earlier {before.head} · {before.launch}",
             "", f"Current {after.head} · {after.launch}", "",
             "Seven fixed approaches per school, 442 ticks at most. The guest used a diamond sword or bow, "
             "iron chestplate, shield and Sovereign Gale. A 20 HP loss threshold on this enlarged pool "
             "does not establish a death. Recovery hit counts concern attempted strikes only. "
             "Missing contact or death records remain blank. The bow fixture launches arrows on schedule. "
             "These results stand separately from the 20 HP endgame gear trials.", "",
             "| Style | Run | Repeated | Wounds | Blade misses | Punished | Recovery hits | Clean bouts | Guest deaths | Median death |",
             "|---|---|---|---|---|---|---|---|---|---|"]
    for style in RESPONSES:
        for name, run in (("Earlier", before), ("Current", after)):
            pack = [r for r in rows if r["mode"] == style and r["revision"] == run.head]
            repeats = ratio(sum(r["repeated"] for r in pack), sum(r["chains"]-1 for r in pack))
            hit = escaped = punished = deaths = duration = "—"
            if run.pressure:
                total = sum(r["beats"] for r in pack)
                hit = ratio(sum(r["wounds"] for r in pack), total)
                escaped = ratio(sum(r["beats"]-r["contacts"] for r in pack), total)
                punished = rate(pack, "retorts", "attempts")
                times = [r["stopped"] for r in pack if r["end"] == "guest"]
                deaths = str(len(times))
                if times:
                    duration = f"{median(times)/20:.2f}s"
            lines.append("| " + " | ".join([style.title(), name, repeats, hit, escaped, punished,
                         rate(pack, "recoveryHits", "recoveryTries"),
                         str(sum(r["lost"] == 0 for r in pack)), deaths, duration]) + " |")
    lines.extend(["", "[Individual controls on both revisions](Master-controls.tsv)", "",
                  "Wounds and blade misses use completed technique beats. Punished indicates a guest attack "
                  "followed by HP loss one to eleven ticks later in this earlier protocol. Repetition counts adjacent "
                  "pairs. A clean bout has no HP loss."])
    (out/"Master-controls.md").write_text("\n".join(lines)+"\n", encoding="utf-8", newline="\n")


def inspect_starts(out, folder):
    """Diagnostic only. Retain the independent validation of each event."""
    suite = json.loads((folder/"result.json").read_bytes())["suite"]
    require(suite in PAIRS, "Expected one outcome pair")
    first, entry = PAIRS[suite]
    head, launch, log = checked_log(folder, suite, entry)
    rows = trial_events(log, first)
    maxima = sorted({r["masterMax"] for r in rows.values()})
    out.mkdir(parents=True, exist_ok=True)
    text = ["# Trial admission check", "", f"{head} · {launch} · {suite}", "",
            "Diagnostic only. These rows do not enter any comparison or rating.", "",
            ("Equal maximum health in this receipt." if len(maxima) == 1 else
             "**Excluded from comparisons.** The master started with different maximum health across lanes."), "",
            "| School | Play | Protocol | Master maximum | Starting HP | First guest attack (tick) | Damage | Restored | Result |",
            "|---|---|---|---|---|---|---|---|---|"]
    for i in (first, first+1):
        for mode in LANES:
            row = rows[i, mode]
            first_attack = row["attacks"][0]["tick"] if row["attacks"] else "–"
            text.append(f"| {row['school']} | {mode} | {row['format']} | {row['masterMax']:g} | {row['masterStart']:g} | "
                        f"{first_attack} | {row['masterLoss']:.2f} | {row['restored']:.2f} | {endpoint(score(row))} |")
    (out/f"Admission-{suite}-{launch}.md").write_text("\n".join(text)+"\n", encoding="utf-8", newline="\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("receipts", type=Path, nargs="*")
    parser.add_argument("--earlier", action="append", type=Path, default=[])
    parser.add_argument("--partial", action="store_true")
    parser.add_argument("--controls", type=Path, nargs=2, metavar=("OLD", "NEW"))
    parser.add_argument("--inspect-starts", type=Path, metavar="RECEIPT")
    args = parser.parse_args()
    if args.inspect_starts:
        if args.receipts or args.earlier or args.controls or args.partial:
            parser.error("--inspect-starts checks one receipt in isolation")
        inspect_starts(args.output, args.inspect_starts)
        raise SystemExit(0)
    if not (args.receipts or args.controls) or args.earlier and not args.receipts:
        parser.error("Supply native outcome receipts or two --controls receipts")
    if args.receipts:
        write(args.output, load(args.receipts, args.partial), load(args.earlier, args.partial) if args.earlier else None)
    if args.controls:
        compare_controls(args.output, *(read_run(folder) for folder in args.controls))
