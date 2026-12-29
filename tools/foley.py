"""Edit and validate local mono Foley without a network or runtime dependency."""
import argparse
from hashlib import sha256
from pathlib import Path
import subprocess

TOOLS = Path(__file__).resolve().parent
TAKES = TOOLS / "feel/takes"
SOUNDS = TOOLS.parent / "src/main/resources/assets/wildercord/sounds"


class Cuts(dict):
    """An alternate acoustic print is an exclusive replacement. No doubling."""
    def __init__(self, cues, rooms):
        super().__init__(cues)
        self.rooms = frozenset(rooms)
        if not self.rooms <= self.keys():
            raise ValueError("Missing dry sound")


def captions(bank, cues):
    result = {}
    for name, (words, _, _) in cues.items():
        result[f"subtitles.wildercord.{bank}_{name}"] = words
        if name in getattr(cues, "rooms", ()):
            for print_name in ("hall", "behind"):
                result[f"subtitles.wildercord.{bank}_{print_name}_{name}"] = words
    return result


def files(bank, cues):
    sections = {}
    for key, (_, distance, pieces) in cues.items():
        for i, (reel, start, end) in enumerate(pieces):
            if start < 0 or end <= start or not 1 <= distance <= 64:
                raise ValueError(f"Bad cut {key}")
            previous = sections.setdefault(reel, [])
            for a, b in previous:
                if max(start, a) < min(end, b):
                    raise ValueError(f"Reused take {key} on {reel}")
            previous.append((start, end))
            yield f"{bank}_{key}", distance, f"{key}_{i+1}", (reel, start, end)
            if key in getattr(cues, "rooms", ()):
                for env in ("hall", "behind"):
                    # The listener already applies occlusion and an upper range
                    # limit. Preserve a little headroom at the far side of a room.
                    radius = max(12, distance) if env == "behind" else distance
                    yield f"{bank}_{env}_{key}", radius, f"{env}_{key}_{i+1}", (reel, start, end)


def add_sounds(bank, cues, events, kit, *, part=None):
    category = part or bank
    for key, distance, stem, _ in files(bank, cues):
        if key in events and kit.get(key) != {"part": category}:
            raise ValueError("Name conflict " + key)
        group = events.setdefault(key, {"subtitle": "subtitles.wildercord." + key, "sounds": []})
        group["sounds"].append({"name": f"wildercord:{bank}/{stem}", "attenuation_distance": distance})
        kit[key] = {"part": category}


def source(bank, reel, sources):
    path = TAKES / ("runes" if bank == "matter" else bank) / (reel + ".flac")
    if sha256(path.read_bytes()).hexdigest() != sources[reel]:
        raise ValueError(f"Wrong master for {reel}")
    return path


def room(y, through):
    # Some high frequencies are lost behind a wall. A short group of
    # uneven returns keeps position and the sharp leading edge in a hall.
    import numpy as np
    from scipy.signal import butter, sosfilt, fftconvolve
    rolled = sosfilt(butter(2, 1420 if through else 6200, fs=32000, output="sos"), y)
    t = np.arange(9600) / 32000.
    tail = np.random.default_rng(819).normal(size=t.size) * np.exp(-24*t) * .0036
    tail[:390] = 0
    for at, gain in ((418, .17), (733, -.12), (1273, .094), (2269, -.071), (3563, .032)):
        tail[at] += gain
    wet = np.pad(rolled if through else y, (0, len(tail))) * .88
    wet[:-1] += fftconvolve(rolled, tail)
    wet[-1024:] *= np.linspace(1, 0, 1024)**2
    return wet * min(1., .68 / max(.0001, np.max(np.abs(wet))))


def build(bank, sources, cues, *, overlay=None):
    import numpy as np
    from scipy.signal import butter, sosfilt
    cache = {}
    folder = SOUNDS / bank
    folder.mkdir(parents=True, exist_ok=True)
    highpass = butter(2, 32, "highpass", fs=32000, output="sos")
    def excerpt(reel, start, stop):
        if reel not in cache:
            raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(source(bank, reel, sources)),
                                  "-ar", "32000", "-ac", "1", "-f", "f32le", "-"],
                                 stdout=subprocess.PIPE, check=True)
            cache[reel] = sosfilt(highpass, np.frombuffer(raw.stdout, "<f4"))
        y = cache[reel][start*320:stop*320].copy()
        if len(y) != (stop - start) * 320:
            raise ValueError(f"Short master {reel}")
        y[:128] *= np.linspace(0, 1, 128)
        tail = min(3520, len(y)//6)
        y[-tail:] *= np.linspace(1, 0, tail)**2
        rms = np.mean(y.reshape(-1, 320)**2, axis=1)**.5
        if rms.max() < .00065:
            raise ValueError(f"Silent take {stem}")
        # Protect transient peaks, preserve the difference between a long
        # build and a short impact, keep quiet tails rather than gating.
        y *= min(.68 / np.max(np.abs(y)), .14 / np.percentile(rms, 94), .089 / np.mean(y*y)**.5)
        return y

    for _, _, stem, cut in files(bank, cues):
        y = excerpt(*cut)
        if overlay is not None:
            y = overlay(stem, y, excerpt)
        if stem.startswith(("hall_", "behind_")):
            y = room(y, stem.startswith("behind_"))
        into = folder / (stem + ".ogg")
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", "32000", "-ac", "1",
                        "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                        "-c:a", "libvorbis", "-q:a", "5", str(into)], input=y.astype("<f4").tobytes(), check=True)


def check(bank, sources, cues):
    for key in sources:
        source(bank, key, sources)
    expected, reels = set(), set()
    for _, _, stem, (reel, start, end) in files(bank, cues):
        reels.add(reel)
        expected.add(stem)
        raw = (SOUNDS / bank / (stem + ".ogg")).read_bytes()
        if raw[:4] != b"OggS" or b"\x01vorbis\x00\x00\x00\x00\x01\x00\x7d\x00\x00" not in raw[:128]:
            raise ValueError(f"Invalid spatial sound {stem}")
        info = raw[raw.rfind(b"OggS"):]
        extra = 9600 if stem.startswith(("hall_", "behind_")) else 0
        if int.from_bytes(info[6:14], "little") != (end-start)*320 + extra:
            raise ValueError(f"Stale length {stem}")
    if reels != sources.keys() or {p.stem for p in (SOUNDS / bank).glob("*.ogg")} != expected:
        raise ValueError(f"Unassigned {bank} recording")


def main(bank, sources, cues):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build", action="store_true")
    if parser.parse_args().build:
        build(bank, sources, cues)
    check(bank, sources, cues)
    keys = list(files(bank, cues))
    print(len({row[0] for row in keys}), "events,", len({row[3] for row in keys}),
          "individual cuts and", len(keys), "exclusive audio files")
