"""Acoustic identities shared by the teaching cut and the player's own art.

The rehearsal, release and landing are three independent server events.
An airborne blade never carries a contact sample. Each of the three air
takes and three landings has its own recording and material. Offsets are
milliseconds inside a single positional sound, never extra game channels.
Source reels are checked against their original production manifests.
"""
from dataclasses import dataclass, replace
from functools import lru_cache, partial
from math import gcd
import subprocess

import numpy as np
from scipy.signal import resample_poly
from feel.core import sa
import foley
import house_sounds
import rune_sounds
import yard_sounds


@dataclass(frozen=True)
class Lesson:
    cue: str
    # Preparation for the named form, followed by the simpler guard.
    # Time in ms, take, relative amplitude and playback rate percent.
    draw: tuple
    brace: tuple
    rush: tuple
    touch: tuple
    # Delay of the trailing material, steel rate, pass weight and tail.
    delay: int
    rate: int
    mass: float
    tail: int


# The three reels use the bank's published names. y = yard, h = house.
# The remainder come from the elemental effects recordings.
LESSONS = {
    "ember": Lesson("kindling_draw",
        ((0,"y.loose",.75,92),(68,"wick",.66,111),(138,"flare",1,87),(381,"spit",.33,113)),
        ((0,"y.grip",.67,108),(7,"light",.88,90),(132,"coal",.39,113)),
        ("flare","burn","pyre"), ("spit","coal","light"), 26,97,1.03,470),
    "gale": Lesson("tailwind",
        ((0,"h.silk",.71,129),(17,"inhale",1,113),(208,"y.loose.1",.92,124),(235,"gust",.41,126)),
        ((0,"y.turn.1",.92,121),(17,"billow",.64,129)),
        ("gust","billow","drift"), ("snap","slam","snap.2"), 8,125,.66,355),
    "stone": Lesson("unmoved",
        ((0,"y.plant",.96,83),(38,"roll",.67,83),(209,"y.plates",.82,76),(358,"knock.1",.57,72)),
        ((0,"y.plates.1",.78,85),(41,"scree",1,88),(185,"knock",.67,79)),
        ("roll","slide","scree"), ("fracture","strike","knock.1"), 63,75,1.64,645),
    "rime": Lesson("winters_hush",
        ((0,"y.pressure",.52,122),(17,"rime",.82,110),(228,"strain",.84,107),(405,"crunch",.61,114)),
        ((0,"y.loose",.59,103),(31,"crunch",.77,112),(192,"rime",.41,131)),
        ("rime","strain","melt"), ("shard","shelf","crunch"), 46,107,.88,588),
    "thunder": Lesson("crackle",
        ((0,"h.tongs",.57,121),(9,"charge",.85,114),(98,"short",.94,127),(182,"thunder",.52,123)),
        ((0,"y.grip.1",.68,125),(3,"static",.79,96),(204,"arc",.66,139)),
        ("static","charge","arc"), ("fork","short","thunder"), 16,122,1.34,460),
    "verdant": Lesson("rooted_parry",
        ((0,"wood",.72,82),(31,"vine",.88,96),(126,"trunk",.69,93),(371,"leaves",.63,119)),
        ((0,"y.grip",.59,84),(24,"leaves",.88,118),(94,"vine",.67,124)),
        ("leaves","vine","seed"), ("trunk","wood","vine"), 65,87,1.16,622),
    "hollow": Lesson("null_parry",
        ((0,"y.pressure",.89,68),(15,"-vacuum",.78,113),(192,"y.grip",.56,87),(242,"crush",.81,97)),
        ((0,"y.loose.1",.72,74),(10,"vacuum",.97,84)),
        ("vacuum","warp","-crush"), ("crush","warp.1","stop"), 30,71,1.42,515),
    "starlit": Lesson("star_needle",
        ((0,"y.loose",.93,113),(14,"glint.1",.57,96),(86,"clear",.35,87),(245,"glint.2",.38,103)),
        ((0,"h.silk",.78,88),(7,"y.pressure",.64,133),(51,"glint",.44,113)),
        ("glint","shimmer","glint.1"), ("shatter","chime.1","clear"), 37,117,.77,504),
    "hourglass": Lesson("stopped_moment",
        ((0,"wind",.82,113),(72,"-y.loose.1",.73,115),(272,"notch",.9,78),(384,"switch",.88,84)),
        ((0,"y.grip",.65,118),(44,"notch",.92,98),(170,"grains",.69,125)),
        ("-grains","spring","-wind"), ("switch","latch","latch.1"), 41,92,.87,482),
    "crimson": Lesson("sanguine_parry",
        ((0,"heart",.99,94),(38,"y.grip.1",.68,91),(165,"heart.1",.88,112),(203,"breath",.6,83)),
        ((0,"y.turn",.74,79),(13,"heart.1",.88,91),(162,"heart",.71,106)),
        ("flow","breath","race"), ("heart.1","gasp","heart"), 55,94,1.35,423),
    "tide": Lesson("riptide_cut",
        ((0,"y.loose.1",.86,89),(7,"lift",.84,103),(203,"slosh",.68,94),(284,"spray",.59,133)),
        ((0,"h.oar",.71,128),(32,"pool",.77,99),(143,"y.grip.1",.79,104)),
        ("spray","lift","surge"), ("slosh","surge","spray"), 49,98,1.07,638),
    "iron": Lesson("forge_charge",
        ((0,"h.tongs",.87,79),(45,"h.bellows",.61,118),(116,"h.hone",.77,94),(303,"y.plates.1",.84,84)),
        ((0,"y.plates",.83,89),(52,"y.pressure",.58,78),(198,"h.tongs",.62,113)),
        ("h.bellows","h.flue","y.pressure"), ("h.heavy","h.tongs","h.ring"), 22,82,1.56,530),
    "dune": Lesson("grit_flick",
        ((0,"y.pivot",.97,96),(24,"sand",.79,126),(169,"y.loose",.62,115),(210,"slide",.69,134)),
        ((0,"h.cloth",.79,129),(27,"grains",.74,121),(108,"y.pivot",.67,128)),
        ("sand","grains","slide"), ("scree","slide","sand"), 40,112,.98,407),
    "echo": Lesson("resonant_chord",
        ((0,"y.loose",.9,104),(14,"bowl",.38,106),(124,"y.loose",.37,100),(249,"y.loose",.16,93)),
        ((0,"y.pressure",.84,92),(73,"y.pressure",.37,83),(191,"shimmer",.32,88)),
        ("bowl","shimmer","-clear"), ("gong","bowl","chime.1"), 94,105,.89,585),
    "dawn": Lesson("first_light",
        ((0,"y.draw",.89,122),(45,"h.toll.1",.39,124),(108,"h.silk",.63,94),(251,"shimmer",.35,94)),
        ((0,"h.silk",.67,102),(14,"y.loose.1",.87,104),(107,"h.toll",.34,115)),
        ("shimmer","h.silk","inhale"), ("h.ring","clear","h.toll.1"), 72,103,.96,602),
    "venom": Lesson("serpent_slither",
        ((0,"h.cloth",.84,87),(42,"y.pressure",.65,103),(119,"h.quench",.68,138),(251,"sip",.43,129)),
        ((0,"y.turn.1",.77,113),(25,"h.quench",.58,132),(132,"breath",.46,115)),
        ("h.quench","h.silk","h.cloth"), ("sip","h.quench","vine"), 63,118,.76,410),
}

# The contact takes have distinct attacks. Keep their physical onset at
# zero in the timeline, with the magical response following the steel.
AIR = ("y.cut", "y.cut.1", "y.thrust", "y.rise", "y.rise.1",
       "y.pass_heavy", "y.pass_heavy.1", "y.pass_light", "y.pass_light.1",
       "y.pass_point", "y.pass_point.1")
EDGE = ("y.tap", "y.tap.1", "y.stop", "y.glance", "y.glance.1", "y.bind", "y.bind.1")


@lru_cache(maxsize=32)
def reel(bank, key):
    if bank == "y":
        path = yard_sounds.source(key)
    else:
        spec = house_sounds if bank == "h" else rune_sounds
        path = foley.source(spec.BANK, key, spec.SOURCE)
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-ar", "32000",
                          "-ac", "1", "-f", "f32le", "-"], stdout=subprocess.PIPE, check=True)
    return np.frombuffer(raw.stdout, "<f4").astype(float), 32000


@lru_cache(maxsize=200)
def extract(label):
    bits = label.lstrip("-").split(".")
    bank = bits.pop(0) if bits[0] in ("y", "h") else "r"
    cue = bits.pop(0)
    idx = int(bits[0]) if bits else 0
    recipes = {"y":yard_sounds, "h":house_sounds, "r":rune_sounds}
    key, *cut = recipes[bank].CUES[cue][2][idx]
    if bank == "y":
        take, start, end = cut
        offset = take*yard_sounds.SOURCE[key][0]
    else:
        start, end = cut
        offset = 0
    audio, rate = reel(bank, key)
    lo, hi = (round((offset+n)*rate/100) for n in (start, end))
    x = audio[lo:hi]
    if hi > len(audio)+rate//30 or len(x) < rate//18:
        raise ValueError(f"Invalid reel slice for {label}")
    x = x - x.mean()
    if label.startswith("-"):
        x = x[::-1].copy()
    if rate != sa.SR:
        scale = gcd(rate, sa.SR)
        x = resample_poly(x, sa.SR//scale, rate//scale)
    x = sa.highpass(x, 48)
    # Find the first rustle, retaining a few milliseconds before it.
    n = sa.SR//400
    blocks = x[:len(x)//n*n].reshape(-1,n)
    body = np.sqrt((blocks**2).mean(axis=1))
    peak = body.max()
    if peak < 1e-5:
        raise ValueError(f"Silent source for {label}")
    x = x[max(0, np.argmax(body > .085*peak)-2)*n:].copy()
    x[:100] *= np.linspace(0,1,100)
    x[-720:] *= np.linspace(1,0,720)**2
    # Preserve the bite of an attack without letting a single hot sample
    # bury the body of the recording.
    return x / max(2.55*peak, .67*np.abs(x).max())


def track(label, percent, length):
    # Rate is authored per action. The three attacks use separate
    # physical recordings, even when their release rates are similar.
    x = extract(label)
    n = min(round(len(x)*100/percent), length)
    if n <= 0:
        raise ValueError(f"Layer outside cue for {label}")
    x = np.interp(np.arange(n)*percent/100, np.arange(len(x)), x)
    end = min(n//3, sa.SR//12)
    x[-end:] *= np.linspace(1, 0, end)**2
    return x


def mix(layers, duration, role, weight, reflections=()):
    y = np.zeros(round(duration*sa.SR/1000))
    for delay, label, level, pitch in layers:
        start = round(delay*sa.SR/1000)
        x = track(label, pitch, len(y)-start)
        y[start:start+len(x)] += x*level
    # Weights above one stress the muscular push, below one expose the
    # passing high edge. Reflections only belong to the forked Echo sword.
    y += .86*(weight-1)*sa.lowpass(y, 610)
    if reflections:
        front = y.copy()
        for ms, amplitude in reflections:
            n = round(ms*sa.SR/1000)
            y[n:] += amplitude*sa.lowpass(front[:-n], 3750)
    if role == "impact":
        # The high velocity part of the contact must precede the ring.
        y *= .4 + .76*np.exp(-np.arange(len(y))/(sa.SR*.109))
    y = np.tanh(1.32*y)
    y = sa.lowpass(y, 6690, 6)
    y += .41*sa.bandpass(y, 474, 3300)
    # Grade for short, distinct cues in a crowd. Trim only the quiet
    # lead-in and tame isolated metal transients before the common
    # loudness pass. Leave room for the lossy codec and nearby voices.
    width = sa.SR//400
    blocks = y[:len(y)//width*width].reshape(-1,width)
    envelope = np.sqrt((blocks**2).mean(axis=1))
    start = max(0, np.argmax(envelope > envelope.max()*.128)-2)*width
    y = y[start:]
    target = {"impact":4.39, "cast":4.83, "effect":5.24}[role]
    for _ in range(3):
        level = sa.loudness(y)
        if np.abs(y).max() <= level*target:
            break
        knee = max(1e-6, level*target*.86)
        y = knee*np.tanh(y/knee)
    return .84*sa.finish(y, role, fade_in=.0015, fade_out=.042, soften=7780)


def build(name, action, role, variant, rng):
    plan = LESSONS[name]
    if action == "draw":
        return mix(plan.draw, max(650, plan.tail+235), role, plan.mass)
    if action == "brace":
        return mix(plan.brace, max(420, plan.tail+45), role, plan.mass)
    i = tuple(LESSONS).index(name)
    rank = (i*3+variant*5)
    trail = ((91,.44),(177,.19)) if name == "echo" else ()
    if action == "swing":
        rate = plan.rate+(0,-7,9)[variant]
        air = AIR[rank%len(AIR)]
        cloth = ("y.turn","y.turn.1","h.silk")[(i+variant)%3]
        material = plan.rush[variant]
        layers = [(0, air, 1, rate), (0, cloth, .36, 102+variant*8),
                  (plan.delay, material, .57, (108, 96, 123)[variant])]
        return mix(layers, plan.tail, role, plan.mass, trail)
    if action != "impact":
        raise ValueError(action)
    metal = EDGE[rank%len(EDGE)]
    layers = [(0, metal, .93, plan.rate), (2, "y.check", .51*plan.mass, 82+variant*13),
              (plan.delay//3, plan.touch[variant], .78, (100,115,87)[variant])]
    return mix(layers, plan.tail+15, role, plan.mass, trail)


def assignments():
    for name, plan in LESSONS.items():
        yield "aura_art_"+plan.cue, (name, "draw")
        for suffix, action in (("art","brace"),("swing","swing"),("impact","impact")):
            yield f"aura_{name}_{suffix}", (name,action)


def orchestrate(events):
    jobs = dict(assignments())
    seen = set()
    for ev in events:
        if ev.name not in jobs:
            yield ev
            continue
        name, action = jobs[ev.name]
        if ev.variants != (3 if action in ("swing","impact") else 1) or ev.name in seen:
            raise ValueError(f"Unexpected sword event {ev.name}")
        seen.add(ev.name)
        yield replace(ev, build=partial(build, name, action, ev.role))
    if seen != set(jobs):
        raise ValueError(f"Missing school cues {sorted(jobs.keys()-seen)}")
