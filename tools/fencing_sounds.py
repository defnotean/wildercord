"""Dry steel for paired practice. Run python tools/fencing_sounds.py --build
and python tools/feel/build.py --merge. Re-run with --check for a byte
comparison and measurements on the decoded assets.

Original Sound effects recorded for this game. Two dry reels, no speech
or music. The two masters under feel/takes preserve every section at the
32 kHz game sampling rate. No runtime synthesis. Pressure starts with
blades already touching. Do not add a fresh attack there.
"""
import argparse
from functools import lru_cache
from hashlib import sha256
from pathlib import Path
import subprocess

import yard_sounds as yard

HERE = Path(__file__).resolve().parent
OUT = HERE.parent / "src/main/resources/assets/wildercord/sounds/fencing"
REELS = {"temper": (2400, "2ac793753867123dfbe79cf563e7818a2b40fab0bb2eda72b63eadd00f3f1eaf"),
         "bearing": (3000, "0dc82072ee949a938a35f7804757cbd398b4ea78ac003a1db4dec138ac6be544")}
# Original reel, slot, section-relative in and out (ms), relative level.
# The saw of a moving bind must not carry a second clang into a hold.
CUTS = {
    "tap": (
        (("temper", 4, -9, 340, 1), ("bearing", 4, 0, 326, .35)),
        (("temper", 0, 167, 520, 1), ("bearing", 4, 9, 316, .14)),
        (("temper", 9, -7, 350, 1), ("bearing", 3, 0, 355, .27)),
        (("temper", 5, -6, 340, .88), ("bearing", 2, 0, 340, .49))),
    "glance": (
        (("temper", 1, 97, 244, .92), ("bearing", 4, 0, 461, .47)),
        (("temper", 11, 264, 415, 1), ("bearing", 0, 3, 273, .22)),
        (("temper", 2, 49, 460, .94), ("bearing", 1, -7, 460, .64)),
        (("temper", 6, 495, 921, 1), ("bearing", 3, -3, 448, .45))),
    "stop": (
        (("bearing", 4, -2, 679, 1), ("temper", 2, 51, 407, .47)),
        (("bearing", 0, 0, 704, .91), ("temper", 3, 15, 360, .63)),
        (("bearing", 1, -7, 512, .77), ("bearing", 8, 37, 440, 1)),
        (("bearing", 3, -4, 554, .92), ("temper", 10, -8, 452, .66))),
    "bind": (
        (("bearing", 5, 120, 482, 1),),
        (("temper", 7, 188, 504, .9), ("bearing", 5, 422, 757, .27))),
    "pressure": (
        (("bearing", 6, 119, 756, 1), ("temper", 8, 315, 693, .62)),
        (("bearing", 7, 80, 663, .94), ("bearing", 5, 446, 1116, .42))),
}

# Target dBFS in the loudest 200 ms of each mix.
LEVEL = {"tap": -23.3, "glance": -20.7, "stop": -17.8, "bind": -23.0, "pressure": -21.3}


def clips():
    for action, options in CUTS.items():
        for i, score in enumerate(options):
            yield action, f"{action}_{i}", score


def add_sounds(events, kit):
    for action, stem, _ in clips():
        channel = "yard_steel_" + stem
        if channel in events or channel in kit:
            raise ValueError("Repeated name " + channel)
        events[channel] = {"subtitle": "subtitles.wildercord.yard_" + action,
                           "sounds": [{"name": "wildercord:fencing/" + stem,
                                       "attenuation_distance": yard.CUES[action][1]}]}
        kit[channel] = {"part": "yard"}


def source(name):
    path = yard.TAKES / (name + ".flac")
    if sha256(path.read_bytes()).hexdigest() != REELS[name][1]:
        raise ValueError(f"Changed steel reel {name}")
    return path


@lru_cache(maxsize=2)
def read(name):
    import numpy as np
    raw = subprocess.check_output(["ffmpeg", "-v", "error", "-i", str(source(name)),
                                   "-ar", "32000", "-ac", "1", "-f", "f32le", "-"])
    return np.frombuffer(raw, "<f4").astype(float)


def strength(y):
    import numpy as np
    power = np.mean(y.reshape(-1, 32)**2, axis=1)
    return (np.convolve(power, np.full(200, .005), mode="valid").max())**.5


def render(action, score):
    import numpy as np
    from scipy.signal import butter, sosfilt
    result = np.zeros(max(end - begin for _, _, begin, end, _ in score)*32)
    for name, take, begin, end, amount in score:
        base = take * REELS[name][0]
        if base + begin < 0 or begin < -12 or end > REELS[name][0] or begin >= end:
            raise ValueError("Invalid edit")
        part = read(name)[(base+begin)*32:(base+end)*32].copy()
        part -= part.mean()
        # The late ringing of the free end dies sooner under a firm grip.
        part[:36] *= np.linspace(0, 1, 36)
        part[-1184:] *= np.linspace(1, 0, 1184)**2
        result[:len(part)] += part * amount / np.max(abs(part))
    result = sosfilt(butter(2, (90, 10500), btype="bandpass", fs=32000, output="sos"), result)
    result = yard.settle(result, .51 if action in ("bind", "pressure") else .34)
    level = 10**(LEVEL[action]/20)
    result *= level / strength(result)
    if np.max(abs(result)) > .69:
        # A tightly damped tang can have high crest factor. Ride the
        # impact instead of increasing the gain of the whole recording.
        result = yard.settle(result, .69 / np.max(abs(result)))
        result *= min(.705/np.max(abs(result)), level / strength(result))
    return result


def encode(action, score):
    return subprocess.check_output(["ffmpeg", "-v", "error", "-f", "f32le", "-ar", "32000",
        "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
        "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "5", "-f", "ogg", "-"],
        input=render(action, score).astype("<f4").tobytes())


def check():
    for key in REELS:
        source(key)
    hashes = set()
    paths = set()
    for action, stem, spec in clips():
        path = OUT / (stem + ".ogg")
        raw = path.read_bytes()
        digest = sha256(raw).digest()
        if digest in hashes or raw[:4] != b"OggS" or b"vorbis" not in raw[:128]:
            raise ValueError("Duplicate or invalid " + stem)
        hashes.add(digest)
        paths.add(path)
    if paths != set(OUT.glob("*.ogg")):
        raise ValueError("Unassigned contacts")


def measurements():
    import numpy as np
    rows = []
    for action, stem, _ in clips():
        raw = subprocess.check_output(["ffmpeg", "-v", "error", "-i", str(OUT / (stem + ".ogg")),
                                      "-ar", "128000", "-ac", "1", "-f", "f32le", "-"])
        y = np.frombuffer(raw, "<f4").astype(float)
        level, peak, start, summit = yard.contact_level(stem, y)
        if action not in ("bind", "pressure"):
            power = np.mean(y[:len(y)//128*128].reshape(-1, 128)**2, axis=1)
            envelope = np.convolve(power, np.full(5, .2), mode="valid")
            if max(envelope[145:]) > envelope.max() * .5:
                raise ValueError("Second impact " + stem)
        rows.append((action, stem, level, peak, start, summit))
    return rows


def validate(rows):
    for action, stem, level, peak, start, summit in rows:
        if abs(level - LEVEL[action]) > .95 or peak > -1.8:
            raise ValueError("Level outside contact range " + stem)
        if action not in ("bind", "pressure"):
            if start > 12 or summit > 45:
                raise ValueError("Late impact " + stem)
        elif start > 55 or summit < 60:
            raise ValueError("Scrape too late or too percussive " + stem)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    flags = parser.add_mutually_exclusive_group()
    flags.add_argument("--build", action="store_true")
    flags.add_argument("--check", action="store_true")
    args = parser.parse_args()
    if args.build or args.check:
        OUT.mkdir(parents=True, exist_ok=True)
        for action, stem, score in clips():
            target = OUT / (stem + ".ogg")
            raw = encode(action, score)
            if args.build:
                target.write_bytes(raw)
            elif target.read_bytes() != raw:
                raise ValueError("Check " + stem)
    check()
    rows = measurements()
    validate(rows)
    for action, stem, level, peak, start, summit in rows:
        print(f"{stem} {level:.2f} {peak:.2f} {start} {summit}")
