"""Original dry training-yard Foley, commissioned for this game via Sound.

The nine local 32 kHz mono lossless reels retain the individual takes. All
numbers are centiseconds relative to the specified section on that reel.
The release only needs the trimmed Oggs. No runtime synthesis or network.
Run python tools/yard_sounds.py --build and python tools/feel/build.py --merge.
The language table comes from generate_assets.write_lang as usual.
"""
import argparse
from hashlib import sha256
from pathlib import Path
import subprocess

TOOLS = Path(__file__).resolve().parent
TAKES = TOOLS / "feel/takes"
SOUNDS = TOOLS.parent / "src/main/resources/assets/wildercord/sounds/yard"
SOURCE = {
    "copper": (300, "2c4aad471f33d1edf1b742da3c62135bc1ab098f7e5edf2200f7ccf4d11bebfb"),
    "sluice": (300, "61b56e7a76b7813e7a6a6565e5d29c5d1eee9ac717e1041d37e7df5ee75b9c16"),
    "edge": (320, "3a23613fd771fbd568f5781ca6b7378bba2cb79fe3c4ab2c2ed1eff06b658f37"),
    "bind": (320, "c819a1ca659eeeea5addaad6e099f594c3092b81432fb3c77b21baddde65cbc5"),
    "rustle": (250, "97bee71beeb1d6f912301bfe349edfcf566c5b0641fe6103d66ca0ceb21e0a37"),
    "forge": (210, "a4aebc3b42403fdcc068f04ea8f9cb986625ef5a109053db6e567e463ce41189"),
    "air": (180, "1c33e4018399a4307c7e5171ffd937601b71cea3443bf7ce866dff15a930218e"),
    "dress": (220, "6d289ec5307330285ea0aef2983c72990b9de4a2680ffb0bb13532072ae1a187"),
    "draw": (250, "4380a162c2832c46c4bc24bb5e3b4578d1acac4b53119cf773fa975adefbd8ef"),
}
# A different event for each action so a delayed ring or a pommel
# blow never plays in place of an uncommitted feint.
CUES = {
    "fault": ("Stone plates split", 18, [("copper", 0, 0, 57), ("copper", 5, 0, 62)]),
    "conductor": ("Conductor arcs", 19, [("copper", 1, 0, 28), ("copper", 6, 0, 27)]),
    "undertow": ("Undertow surges", 17, [("sluice", 0, 7, 81), ("sluice", 2, 99, 171)]),
    "bloom": ("Roots burst open", 17, [("copper", 8, 0, 56), ("sluice", 6, 1, 55)]),
    "rewind": ("Blade draws time back", 14, [("edge", 2, 0, 34), ("edge", 5, 0, 35)]),
    # These are heard from the passing edge, not from the wielder's chest.
    "pass_light": ("A blade whispers past", 6, [("edge", 0, 35, 57), ("edge", 3, 21, 46)]),
    "pass_heavy": ("A heavy blade rushes past", 8, [("edge", 1, 7, 47), ("edge", 4, 25, 64)]),
    "pass_point": ("A point slips past", 6, [("edge", 2, 19, 44), ("edge", 5, 11, 33)]),
    "scrape_stone": ("Steel skips off stone", 12, [("bind", 0, 33, 62), ("bind", 2, 18, 43)]),
    "scrape_wood": ("Steel grazes wood", 10, [("rustle", 3, 21, 62), ("rustle", 4, 7, 56)]),
    "scrape_metal": ("Steel rasps on metal", 14, [("bind", 1, 20, 44), ("bind", 6, 4, 36)]),
    "scrape_soil": ("A blade scatters grit", 9, [("rustle", 0, 24, 74), ("rustle", 2, 27, 68)]),
    "lever": ("A shield wrenches aside", 14, [("bind", 4, 2, 66), ("bind", 7, 92, 116)]),
    "tap": ("Sword tips touch", 12, [("forge", 0, 12, 92), ("forge", 6, 7, 71)]),
    "glance": ("Steel glances away", 15, [("forge", 1, 2, 89), ("forge", 2, 4, 111)]),
    "stop": ("Blow caught on the guard", 17, [("forge", 3, 2, 92)]),
    "bind": ("Blades grind together", 10, [("forge", 4, 3, 76), ("forge", 5, 24, 105)]),
    "shield": ("Shield takes a heavy blow", 18, [("forge", 7, 8, 102)]),
    "swing": ("Blade whips by", 12, [("air", 1, 8, 74), ("air", 3, 17, 75), ("air", 6, 16, 64)]),
    "cut": ("Heavy blade sweeps past", 15, [("air", 0, 28, 77), ("air", 2, 3, 60)]),
    "thrust": ("Point darts forward", 10, [("air", 4, 17, 81)]),
    "rise": ("Sword whistles upwards", 13, [("air", 5, 25, 88), ("air", 7, 62, 142)]),
    "turn": ("Sleeves snap", 7, [("dress", 0, 26, 91), ("dress", 1, 3, 90)]),
    "grip": ("Leather grip tightens", 6, [("dress", 2, 36, 85), ("dress", 3, 71, 143)]),
    "plates": ("Armour shifts", 10, [("dress", 7, 25, 81), ("dress", 8, 21, 85)]),
    "plant": ("Boot strikes stone", 9, [("dress", 5, 11, 65)]),
    "pivot": ("Boot scrapes grit", 9, [("dress", 6, 16, 71)]),
    "check": ("Body check", 10, [("dress", 9, 14, 77)]),
    "draw": ("Sword drawn", 16, [("draw", 2, 21, 113)]),
    "loose": ("Blade slips free", 9, [("draw", 1, 2, 75), ("draw", 3, 9, 73)]),
    "seat": ("Sword clicks into its sheath", 9, [("draw", 4, 5, 87)]),
    "pressure": ("Steel strains against steel", 13, [("draw", 5, 144, 181)]),
}


def captions():
    return {"subtitles.wildercord.yard_" + k: v[0] for k, v in CUES.items()}


def files():
    for name, (_, distance, pieces) in CUES.items():
        for i, part in enumerate(pieces):
            yield "yard_" + name, distance, f"{name}_{i+1}", part


def add_sounds(events, kit):
    for key, distance, stem, _ in files():
        if key in events and kit.get(key) != {"part": "yard"}:
            raise ValueError("Name conflict " + key)
        group = events.setdefault(key, {"subtitle": "subtitles.wildercord." + key, "sounds": []})
        group["sounds"].append({"name": "wildercord:yard/" + stem, "attenuation_distance": distance})
        kit[key] = {"part": "yard"}


def source(name):
    path = TAKES / (name + ".flac")
    if sha256(path.read_bytes()).hexdigest() != SOURCE[name][1]:
        raise ValueError(f"Wrong master for {name}")
    return path


# Offset in the finished take, source, section, cut in/out, relative
# peak, reverse. These are rendered off-line to a single positional clip.
# The stone and wire both need an abrupt start, with their tails giving
# the two takes independent character. A backwards aspiration meets a
# forward scabbard stop, so the reversal ends on an actual collision.
LAYERS = {
    "fault_1": [(7, "sluice", 5, 0, 33, .67, False),
                (19, "rustle", 2, 10, 45, .37, False)],
    "fault_2": [(0, "bind", 6, 4, 28, 1.21, False),
                (14, "sluice", 5, 0, 31, 1.06, False)],
    "conductor_1": [(3, "copper", 2, 1, 11, .78, False)],
    "conductor_2": [(0, "copper", 9, 1, 11, 1.16, False),
                    (4, "draw", 3, 12, 34, .36, True)],
    "undertow_1": [(9, "sluice", 3, 40, 66, .41, False)],
    "undertow_2": [(0, "sluice", 1, 55, 108, .71, False)],
    "bloom_1": [(11, "sluice", 4, 60, 102, .39, False)],
    "bloom_2": [(4, "rustle", 0, 8, 57, .92, False),
                (8, "copper", 4, 33, 78, .55, False)],
    "rewind_1": [(0, "copper", 3, 0, 24, .64, True),
                 (19, "draw", 4, 5, 20, .84, False)],
    "rewind_2": [(0, "copper", 4, 17, 43, .73, True),
                 (21, "rustle", 2, 11, 25, .83, False)],
}


# A single bright transient can put the body of a recording 5 dB below
# its alternate. Relative knee and maximum sample for each affected take.
BODY = {"scrape_metal_2": (.325, .76), "scrape_soil_1": (.43, .605),
        "stop_1": (.205, .585), "bind_1": (.72, .735)}

# The old quiet lead-in added 20–30 ms to an already confirmed
# strike. Keep each source range and length. Move its own attack to
# the front of the cut and pad the end, never play before contact.
LEAD_MS = {"tap_1": 20, "tap_2": 14, "glance_1": 23, "glance_2": 24,
           "shield_1": 17, "stop_1": 19}
CEILINGS = {"tap_1": .64, "tap_2": .705, "glance_1": .71, "bind_2": .64, "bloom_2": .69}


def align_contact(stem, y):
    import numpy as np
    advance = LEAD_MS[stem] * 32
    result = np.pad(y[advance:], (0, advance))
    if stem == "glance_1":
        # This take has a louder return at 221 ms. Keep the ringing
        # tail behind the initial glancing contact, avoiding a second hit.
        u = np.clip((np.arange(len(y))/32 - 62)/66, 0., 1.)
        result *= 1. - .89*u*u*(3. - 2.*u)
    return result


def settle(y, knee):
    """Ride the gain over the strongest peaks without clipping the waveform."""
    import numpy as np
    # Three milliseconds each side, eased over a four-millisecond window.
    # The gain is centred, preserving the warning and contact clock.
    peak = np.max(np.abs(y))
    env = np.lib.stride_tricks.sliding_window_view(np.pad(np.abs(y), 96), 193).max(axis=1)
    gain = np.minimum(1, knee * peak / np.maximum(env, 1.e-8))
    window = np.hanning(129)
    envelope = np.convolve(np.pad(gain, 64, mode="edge"), window / window.sum(), mode="valid")
    return y * envelope


def build():
    import numpy as np
    cache = {}
    SOUNDS.mkdir(parents=True, exist_ok=True)
    def section(name, take, start, stop):
        if name not in cache:
            raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(source(name)), "-ar", "32000",
                                  "-ac", "1", "-f", "f32le", "-"], stdout=subprocess.PIPE, check=True)
            cache[name] = np.frombuffer(raw.stdout, "<f4").astype(float)
        a = take * SOURCE[name][0]
        y = cache[name][(a+start)*320:(a+stop)*320].copy()
        return y - y.mean()

    for _, _, stem, spec in files():
        y = section(*spec)
        if stem.startswith("rewind_"):
            y = y[::-1].copy()
        peak = np.max(np.abs(y))
        for offset, name, take, start, end, gain, reverse in LAYERS.get(stem, ()):
            layer = section(name, take, start, end)
            if reverse:
                layer = layer[::-1].copy()
            layer *= gain * peak / max(.0001, np.max(np.abs(layer)))
            layer[:64] *= np.linspace(0, 1, 64)
            layer[-512:] *= np.linspace(1, 0, 512)
            at = offset*320
            count = min(len(layer), len(y)-at)
            if count <= 0:
                raise ValueError("Late layer in " + stem)
            y[at:at+count] += layer[:count]
        if stem in LEAD_MS:
            y = align_contact(stem, y)
        y[:128] *= np.linspace(0, 1, 128)
        y[-1152:] *= np.linspace(1, 0, 1152)**2
        ceiling = CEILINGS.get(stem, .76)
        if stem in BODY:
            knee, ceiling = BODY[stem]
            y = settle(y, knee)
        rms = np.mean(y.reshape(-1, 320)**2, axis=1)**.5
        if rms.max() < .003:
            raise ValueError(f"Silent take {stem}")
        # Retain the low-level rub of the grip and space around the
        # transients. Mix pressure and apparent distance at the contact.
        y *= min(ceiling / np.max(np.abs(y)), .18 / np.percentile(rms, 96))
        into = SOUNDS / (stem + ".ogg")
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", "32000", "-ac", "1",
                        "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                        "-c:a", "libvorbis", "-q:a", "5", str(into)], input=y.astype("<f4").tobytes(), check=True)


def measure(stem, samples):
    """Measure a 4x reconstruction of the encoded take, including codec overshoot."""
    import numpy as np
    if len(samples) < 12800 or not np.all(np.isfinite(samples)):
        raise ValueError(f"Invalid contact audio {stem}")
    peak = np.max(np.abs(samples))
    if peak < .001 or peak > 10**(-1.8 / 20):
        raise ValueError(f"Reconstructed peak outside limits for {stem}: {peak:.4f}")
    # The native captures used the same 290 ms window for every pass
    # and surface. A short take contributes silence after its ending.
    window = 290 * 128
    sample = samples[:window]
    level = 10 * np.log10(max(1.e-12, np.sum(sample**2) / window))
    if not -25.5 <= level <= -20.5:
        raise ValueError(f"Contact level outside limits for {stem}: {level:.2f} dBFS")
    return level, 20 * np.log10(peak)


def contact_level(stem, samples):
    """Measure the actual attack and peak after 4x decoding."""
    import numpy as np
    if len(samples) < 200*128 or not np.all(np.isfinite(samples)):
        raise ValueError(f"Invalid steel recording {stem}")
    peak = np.max(abs(samples))
    if peak < .001 or peak > 10**(-1.8/20):
        raise ValueError(f"Reconstructed peak outside limits for {stem}: {peak:.4f}")
    ms = len(samples)//128
    power = np.mean(samples[:ms*128].reshape(ms, 128)**2, axis=1)
    loud = np.convolve(power, np.full(200, .005), mode="valid").max()
    level = 10*np.log10(max(1.e-12, loud))
    if not -25.5 <= level <= -15.5:
        raise ValueError(f"Contact level outside limits for {stem}: {level:.2f} dBFS")
    five = np.convolve(power, np.full(5, .2), mode="valid")
    attack = int(np.argmax(five >= .001))
    strongest = int(np.argmax(five)) + 2
    if stem in LEAD_MS:
        if five.max() < .001 or attack > 12 or strongest > 45:
            raise ValueError(f"Late strike {stem}: onset {attack}, peak {strongest} ms")
        if five[145:].max() > five.max() * .5:
            raise ValueError(f"Second strike in {stem}")
    return level, 20*np.log10(peak), attack, strongest


def check_steel():
    groups = {}
    for key, _, stem, _ in files():
        if stem not in LEAD_MS and not stem.startswith("bind_") and stem != "bloom_2":
            continue
        level, peak, start, summit = contact_level(stem, decode(stem))
        print(f"{stem}   200 ms {level:.2f} dBFS   4x peak {peak:.2f} dBFS   start {start} ms   strongest {summit} ms")
        groups.setdefault(key, []).append(level)
    for key in ("yard_tap", "yard_glance", "yard_bind"):
        levels = groups[key]
        if len(levels) < 2 or max(levels) - min(levels) > 1.8:
            raise ValueError(f"Unmatched alternate contacts for {key}")
    if min(groups["yard_stop"]) < max(groups["yard_tap"]) + 2:
        raise ValueError("A hard stop needs greater weight than a touch")
    return groups


def decode(stem):
    import numpy as np
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(SOUNDS / (stem + ".ogg")),
                          "-ar", "128000", "-ac", "1", "-f", "f32le", "-"],
                         stdout=subprocess.PIPE, check=True)
    return np.frombuffer(raw.stdout, "<f4").astype(float)


def check_levels():
    """Decode the seven families together before accepting a new master."""
    pairs = {}
    for key, _, stem, _ in files():
        if not key.startswith(("yard_scrape_", "yard_pass_")):
            continue
        level, peak = measure(stem, decode(stem))
        print(f"{stem}   290 ms {level:.2f} dBFS   reconstructed peak {peak:.2f} dBFS")
        pairs.setdefault(key, []).append(level)
    if not pairs:
        raise ValueError("No close passes or scrapes")
    for key, levels in pairs.items():
        limit = 1.2 if key in ("yard_scrape_metal", "yard_scrape_soil") else 2.6
        if len(levels) < 2 or max(levels) - min(levels) > limit:
            raise ValueError(f"Unmatched alternates for {key}")
    return pairs


def check():
    for key in SOURCE:
        source(key)
    hashes = set()
    expected = set()
    for _, _, stem, (name, _, start, end) in files():
        expected.add(stem)
        path = SOUNDS / (stem + ".ogg")
        raw = path.read_bytes()
        digest = sha256(raw).hexdigest()
        if digest in hashes or raw[:4] != b"OggS" or b"vorbis" not in raw[:128] or not 0 <= start < end <= SOURCE[name][0]:
            raise ValueError(f"Check {stem}")
        hashes.add(digest)
    if {p.stem for p in SOUNDS.glob("*.ogg")} != expected:
        raise ValueError("Unassigned yard recording")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build", action="store_true")
    parser.add_argument("--levels", action="store_true", help="Measure close passes, scrapes and contacts")
    args = parser.parse_args()
    if args.build:
        build()
    check()
    if args.build or args.levels:
        check_levels()
        check_steel()
    print(len(CUES), "events from", len(list(files())), "individual cuts")
