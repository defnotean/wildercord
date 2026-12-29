"""Original dry training-yard Foley, commissioned for this game via Sound.

The four local 32 kHz mono lossless reels retain the individual takes. All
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
    "forge": (210, "a4aebc3b42403fdcc068f04ea8f9cb986625ef5a109053db6e567e463ce41189"),
    "air": (180, "1c33e4018399a4307c7e5171ffd937601b71cea3443bf7ce866dff15a930218e"),
    "dress": (220, "6d289ec5307330285ea0aef2983c72990b9de4a2680ffb0bb13532072ae1a187"),
    "draw": (250, "4380a162c2832c46c4bc24bb5e3b4578d1acac4b53119cf773fa975adefbd8ef"),
}
# A different event for each action so a delayed ring or a pommel
# blow never plays in place of an uncommitted feint.
CUES = {
    "tap": ("Sword tips touch", 12, [("forge", 0, 12, 92), ("forge", 6, 7, 71)]),
    "glance": ("Steel glances away", 15, [("forge", 1, 2, 89), ("forge", 2, 4, 111)]),
    "stop": ("Blow caught on the guard", 17, [("forge", 3, 2, 92)]),
    "bind": ("Blades grind together", 10, [("forge", 4, 0, 98), ("forge", 5, 3, 105)]),
    "shield": ("Shield takes a heavy blow", 18, [("forge", 7, 8, 102)]),
    "swing": ("Blade whips by", 12, [("air", 1, 8, 74), ("air", 3, 17, 75), ("air", 6, 16, 64)]),
    "cut": ("Heavy blade sweeps past", 15, [("air", 0, 28, 77), ("air", 2, 3, 60)]),
    "thrust": ("Point darts forward", 10, [("air", 4, 17, 81)]),
    "rise": ("Sword whistles upwards", 13, [("air", 5, 25, 88), ("air", 7, 62, 142)]),
    "turn": ("Sleeves snap", 7, [("dress", 0, 13, 91), ("dress", 1, 0, 90)]),
    "grip": ("Leather grip tightens", 6, [("dress", 2, 18, 85), ("dress", 3, 71, 143)]),
    "plates": ("Armour shifts", 10, [("dress", 7, 4, 81), ("dress", 8, 15, 85)]),
    "plant": ("Boot strikes stone", 9, [("dress", 5, 11, 65)]),
    "pivot": ("Boot scrapes grit", 9, [("dress", 6, 11, 71)]),
    "check": ("Body check", 10, [("dress", 9, 12, 77)]),
    "draw": ("Sword drawn", 16, [("draw", 2, 2, 113)]),
    "loose": ("Blade slips free", 9, [("draw", 1, 2, 75), ("draw", 3, 9, 73)]),
    "seat": ("Sword clicks into its sheath", 9, [("draw", 4, 5, 87)]),
    "pressure": ("Steel strains against steel", 13, [("draw", 5, 8, 181)]),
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


def build():
    import numpy as np
    cache = {}
    SOUNDS.mkdir(parents=True, exist_ok=True)
    for _, _, stem, (name, take, start, stop) in files():
        if name not in cache:
            raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(source(name)), "-ar", "32000",
                                  "-ac", "1", "-f", "f32le", "-"], stdout=subprocess.PIPE, check=True)
            cache[name] = np.frombuffer(raw.stdout, "<f4").astype(float)
        a = take * SOURCE[name][0]
        y = cache[name][(a+start)*320:(a+stop)*320].copy()
        y -= y.mean()
        y[:128] *= np.linspace(0, 1, 128)
        y[-1152:] *= np.linspace(1, 0, 1152)**2
        rms = np.mean(y.reshape(-1, 320)**2, axis=1)**.5
        if rms.max() < .003:
            raise ValueError(f"Silent take {stem}")
        # Retain the low-level rub of the grip and space around the
        # transients. Mix pressure and apparent distance at the contact.
        y *= min(.76 / np.max(np.abs(y)), .18 / np.percentile(rms, 96))
        into = SOUNDS / (stem + ".ogg")
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", "32000", "-ac", "1",
                        "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                        "-c:a", "libvorbis", "-q:a", "5", str(into)], input=y.astype("<f4").tobytes(), check=True)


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
    if parser.parse_args().build:
        build()
    check()
    print(len(CUES), "events from", len(list(files())), "individual cuts")
