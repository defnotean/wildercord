"""Summarize master-returns separately from SevenReadsTest's seven controls.

python tools/master_rounds.py artifacts/review/vps/<launch> artifacts/review/visual/<revision>
"""
import argparse
import math
from pathlib import Path
import re

try:
    from .master_results import SCHOOLS, checked_log, ratio, require, table
except ImportError:
    from master_results import SCHOOLS, checked_log, ratio, require, table


ENTRY = "dev.wildercord.aura.world.MasterReturnTest"
PHASE = re.compile(
    r"RETURN (\d+) (\w+) phase=([12]) observed=(\d+) started=(\d+) locked=(\d+) flips=(\d+) "
    r"moving=(\d+) hp=([0-9.]+) pressure=Result\[(.+)] sequence=((?:-?\d+@\d+,)+)")
CAMERA = re.compile(
    r"RETURN_LENS (\d+) (\w+) phase=([12]) frames=(\d+) beats=(\d+) contacts=(\d+) "
    r"wounds=(\d+) hpLost=([0-9.-]+) ages=(\d+)-(\d+)")
FRAME = re.compile(r"SLEEVE frame return_(\d+)_(\d+) (-?\d+) (-?\d+) (\w+) phase=([12]) .*")
BLOCK = re.compile(r"RIM (held|release) (?:entered )?State\[(.+)]")
BOUT_FIELDS = ("index school phase observed started locked flips moving hp beats contacts wounds "
               "adjusted changed approaches sequence").split()
CAMERA_FIELDS = "index school phase frames beats contacts wounds hpLost firstTick lastTick ms audioAdvanced".split()


def names(line):
    return dict(s.split("=", 1) for s in line.split(", "))


def stamp(key, rows):
    i, name, phase = key
    i, phase = int(i), int(phase)
    require(0 <= i < len(SCHOOLS) and SCHOOLS[i] == name, f"Unknown school {name}")
    require((i, phase) not in rows, f"Duplicate report for {name} in phase {phase}")
    return i, phase


def trials(log):
    bouts, lenses, frames = {}, {}, {}
    rim = {"held": [], "release": []}
    for line in log.splitlines():
        raw = line.partition("(Minecraft) [STDOUT]: ")[2]
        if m := PHASE.fullmatch(raw):
            i, phase = stamp(m.groups()[:3], bouts)
            observed, started, locked, flips, moving = map(int, m.groups()[3:8])
            hp = float(m[9])
            seq = m[11]
            pressure = names(m[10])
            beats, contacts, wounds, adjusted, changed, approaches = (
                int(pressure[k]) for k in ("beats", "contacts", "wounds", "adjusted", "changed", "approaches"))
            require(70 <= observed <= 234 and started >= 2 and locked and 1 <= flips <= 2 and 70 <= moving <= 234
                    and 0 <= hp <= 512 and 0 <= wounds <= contacts <= beats and len(seq.split(","))-1 >= started,
                    f"Contradictory late phase {m[2]} {phase}")
            values = (i, m[2], phase, observed, started, locked, flips, moving, hp, beats, contacts, wounds,
                      adjusted, changed, approaches, seq)
            bouts[i, phase] = dict(zip(BOUT_FIELDS, values, strict=True))
        elif m := CAMERA.fullmatch(raw):
            i, phase = stamp(m.groups()[:3], lenses)
            values = (i, m[2], phase, *map(int, m.groups()[3:7]), float(m[8]), int(m[9]), int(m[10]))
            lenses[i, phase] = dict(zip(CAMERA_FIELDS[:-2], values, strict=True))
        elif m := FRAME.fullmatch(raw):
            i, n, when, size = map(int, m.groups()[:4])
            require(0 <= i < len(SCHOOLS) and SCHOOLS[i] == m[5], "Camera on an unknown school")
            first = frames.setdefault((i, int(m[6])), [])
            require(n == len(first) and (not first or when > first[-1][0]), "Broken frame order")
            first.append((when, size))
        elif m := BLOCK.fullmatch(raw):
            rim[m[1]].append(names(m[2]))
    require(len(bouts) == 2*len(SCHOOLS), "Expected 32 separate late phase trials")
    require(lenses.keys() == frames.keys() and (not lenses or (
            len(lenses) == len(SCHOOLS) and {i for i, _ in lenses} == set(range(len(SCHOOLS))))),
            "A recording must cover every school exactly once")
    for key, view in lenses.items():
        points = frames[key]
        require(view["frames"] == len(points) >= 40 and 0 <= view["firstTick"] < view["lastTick"] <= 234
                and view["wounds"] <= view["contacts"] <= view["beats"] <= bouts[key]["beats"]
                and math.isfinite(view["hpLost"]), f"Invalid camera totals {key}")
        view["ms"] = round((points[-1][0] - points[0][0])/1_000_000)
        view["audioAdvanced"] = points[-1][1] > points[0][1] > 0
    for label, events in rim.items():
        require(events and events[0]["blocking"] == "true", f"No working client shield on {label}")
        tell = next((e for e in events if e["offered"] == "1"), None)
        require(tell and int(tell["accepted"]) >= 2 and int(tell["remaining"]) >= 7, f"Missing bind on {label}")
        strike = next((e for e in events if int(e["accepted"]) > int(tell["accepted"])), None)
        require(strike and strike["hp"] == tell["hp"], f"Shield failed the initial block on {label}")
        if label == "held":
            require(strike["turned"] == "1" and strike["disabled"] == "true", "Held shield did not turn")
        else:
            require(not any(e["turned"] != "0" or e["disabled"] == "true" for e in events)
                    and any(e["blocking"] == "false" for e in events[events.index(tell)+1:events.index(strike)])
                    and strike["blocking"] == "true", "Reset shield did not avoid the bind")
    return bouts, lenses, rim


def write(folder, output):
    head, launch, log = checked_log(folder, "master-returns", ENTRY)
    bouts, lenses, rim = trials(log)
    output.mkdir(parents=True, exist_ok=True)
    table(output/"Master-phases.tsv", BOUT_FIELDS, (bouts[k] for k in sorted(bouts)))
    table(output/"Master-shield.tsv", ["response", *rim["held"][0]],
          (dict(response=k, **e) for k, rows in rim.items() for e in rows))
    text = ["# Follow-up trials", "", f"{head} · {launch}", "",
            "The local Survival client blocked Ember with a shield. Holding it through the warned bind stopped "
            "that blow and exposed the next. Lowering it and raising it again in time blocked the blow without "
            "the imposed cooldown. [Shield events](Master-shield.tsv)", "",
            "The next 32 trials use simulated Survival challengers who reverse on a schedule. At admission we "
            "set each master to 41% or 11% health once and leave regeneration on. These controlled starts do "
            "not show a natural phase transition. Counts are wounds per completed technique beat. Ordinary "
            "attacks and signature hazards can also reduce HP. [All trials](Master-phases.tsv)", "",
            "| School | 41% start | 11% start | Measured film interval | Contact in shot | HP lost in shot |",
            "|---|---|---|---|---|---|"]
    if lenses:
        table(output/"Master-cameras.tsv", CAMERA_FIELDS, (lenses[k] for k in sorted(lenses)))
    for i, name in enumerate(SCHOOLS):
        a, b = bouts[i, 1], bouts[i, 2]
        shot = lenses.get((i, 1)) or lenses.get((i, 2))
        cols = [name.title(), ratio(a["wounds"], a["beats"]), ratio(b["wounds"], b["beats"])]
        cols += ([f"{shot['ms']/1000:.2f}s", ratio(shot["contacts"], shot["beats"]),
                  f"{shot['hpLost']:.1f}"] if shot else ["—"]*3)
        text.append("| " + " | ".join(cols) + " |")
    if lenses:
        text.extend(["", "[Camera clocks](Master-cameras.tsv) give the time from first to last captured frame. "
                    "An advancing audio file clock does not establish audible playback or synchronization."])
    else:
        text.extend(["", "This launch did not record the individual school camera intervals."])
    (output/"Master-returns.md").write_text("\n".join(text)+"\n", encoding="utf-8", newline="\n")


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("receipt", type=Path)
    ap.add_argument("output", type=Path)
    args = ap.parse_args()
    write(args.receipt, args.output)
