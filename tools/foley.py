"""Edit and validate local mono Foley without a network or runtime dependency."""
import argparse
from hashlib import sha256
from pathlib import Path
import subprocess

TOOLS = Path(__file__).resolve().parent
TAKES = TOOLS / "feel/takes"
SOUNDS = TOOLS.parent / "src/main/resources/assets/wildercord/sounds"


def captions(bank, cues):
    return {f"subtitles.wildercord.{bank}_{name}": words for name, (words, _, _) in cues.items()}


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


def add_sounds(bank, cues, events, kit):
    for key, distance, stem, _ in files(bank, cues):
        if key in events and kit.get(key) != {"part": bank}:
            raise ValueError("Name conflict " + key)
        group = events.setdefault(key, {"subtitle": "subtitles.wildercord." + key, "sounds": []})
        group["sounds"].append({"name": f"wildercord:{bank}/{stem}", "attenuation_distance": distance})
        kit[key] = {"part": bank}


def source(bank, reel, sources):
    path = TAKES / ("runes" if bank == "matter" else bank) / (reel + ".flac")
    if sha256(path.read_bytes()).hexdigest() != sources[reel]:
        raise ValueError(f"Wrong master for {reel}")
    return path


def build(bank, sources, cues):
    import numpy as np
    from scipy.signal import butter, sosfilt
    cache = {}
    folder = SOUNDS / bank
    folder.mkdir(parents=True, exist_ok=True)
    highpass = butter(2, 32, "highpass", fs=32000, output="sos")
    for _, _, stem, (reel, start, stop) in files(bank, cues):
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
        if int.from_bytes(info[6:14], "little") != (end-start)*320:
            raise ValueError(f"Stale length {stem}")
    if reels != sources.keys() or {p.stem for p in (SOUNDS / bank).glob("*.ogg")} != expected:
        raise ValueError(f"Unassigned {bank} recording")


def main(bank, sources, cues):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build", action="store_true")
    if parser.parse_args().build:
        build(bank, sources, cues)
    check(bank, sources, cues)
    print(len(cues), "events from", len(list(files(bank, cues))), "individual cuts")
