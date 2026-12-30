"""Cut original performances, or regenerate all timing from the playable tracks.

python tools/performance.py --check        # audit the committed clips, no models needed
python tools/performance.py --align        # forced alignment from those same clips
python tools/performance.py --master esme=...wav --master hua=...wav --align
python tools/performance.py --master cuff=...wav --master pebble=...wav --master slate=...wav --align
python tools/feel/build.py --merge         # regenerate both sound registries after alignment

The private source recordings are optional. Cutting verifies each SHA-256 first.
Use Python 3.12, FFmpeg 8.1.1 with libvorbis for cutting and PocketSphinx 5.0.4
with its English acoustic model for transcription timing. No network calls.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

HERE = Path(__file__).resolve().parent
ASSETS = HERE.parent / "src/main/resources/assets/wildercord"
BOOK = HERE / "performers.json"
SCORE = ASSETS / "performances.json"
PRONOUNCE = {"windowsill": "W IH N D OW S IH L",
             "knot's": "N AA T S", "burn's": "B ER N Z", "bluecap": "B L UW K AE P",
             "towel's": "T AW AH L Z", "knocker": "N AA K ER", "nail's": "N EY L Z",
             "diagram's": "D AY AH G R AE M Z", "flattest": "F L AE T AH S T",
             "handle's": "HH AE N D AH L Z", "laundress": "L AO N D R AH S",
             "needle's": "N IY D AH L Z", "owl's": "AW L Z", "rinsed": "R IH N S T",
             "shelf's": "SH EH L F S", "sweepings": "S W IY P IH NG Z",
             "thumbprint": "TH AH M P R IH N T",
             "dustpan": "D AH S T P AE N", "civilised": "S IH V AH L AY Z D",
             "toast's": "T OW S T S", "loaf's": "L OW F S",
             "unpick": "AH N P IH K", "dor": "D AO R", "dor's": "D AO R Z",
             "flyspeck": "F L AY S P EH K", "kea": "K IY AH", "gorse": "G AO R S", "tickling": "T IH K AH L IH NG",
             "signboards": "S AY N B AO R D Z"}
FRAMES = 100


def script():
    return json.loads(BOOK.read_text(encoding="utf-8"))


def line_key(actor, person, take):
    # A public scene uses one set of turn IDs across its performers.
    key = person.get("scene", actor) + "/" + take["key"]
    if not re.fullmatch("[a-z0-9_]+/[a-z0-9_]+", key):
        raise ValueError(key)
    return key


def tracks():
    book = script()
    language = book["language"]
    seen = set()
    for actor, person in book["cast"].items():
        for take in person["takes"]:
            key = line_key(actor, person, take)
            if key in seen:
                raise ValueError(key)
            seen.add(key)
            yield key, person, take, f"voice/{language}/{key}"


def name(key):
    return "voice_" + key.replace("/", "_")


def captions():
    return {"subtitles.wildercord." + name(key): f"{person['name']} \u2014 {take['text']}"
            for key, person, take, _ in tracks()}


def refresh_captions():
    """Update the existing block in place. The full language generator
    also generates world data, models and item art, outside an audio cut.
    Leave the positions and wording of all other entries alone.
    """
    path = ASSETS / "lang/en_us.json"
    current = json.loads(path.read_text(encoding="utf-8"))
    wanted = captions()
    value = {}
    inserted = False
    for key, words in current.items():
        if key.startswith("subtitles.wildercord.voice_"):
            if not inserted:
                value.update(wanted)
                inserted = True
        else:
            value[key] = words
    if not inserted:
        value.update(wanted)
    if current != value:
        path.write_text(json.dumps(value, indent=2, ensure_ascii=False) + "\n", encoding="utf-8", newline="\n")


def add_sounds(events, kit):
    for key, _, _, file in tracks():
        event = name(key)
        if event in events:
            raise ValueError(event)
        events[event] = {"subtitle": "subtitles.wildercord." + event,
                         "sounds": [{"name": "wildercord:" + file, "attenuation_distance": 14}]}
        kit[event] = {"part": "voice"}


def read(path, rate):
    import numpy as np
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-ar", str(rate),
                          "-ac", "1", "-f", "f32le", "-"], check=True, capture_output=True)
    return np.frombuffer(raw.stdout, dtype="<f4")


def reply_spacing(wave, window, pause_ms):
    """Shorten dead air inside a response before phonetic alignment.

    The cut list is optional per take. Retain the edges of a pause, including
    soft speech, breaths and attacks. Clip only the quiet middle. Older scenes
    without an edit decision retain their original sample clock and file hash.
    """
    if pause_ms is None:
        return wave
    if not (isinstance(pause_ms, int) and 220 <= pause_ms <= 900 and pause_ms % 10 == 0):
        raise ValueError("Invalid pause in milliseconds")
    import numpy as np
    keep = pause_ms // 10
    quiet = np.max(np.abs(wave.reshape(-1, window)), axis=1) < .0018
    changes = np.flatnonzero(np.diff(np.r_[False, quiet, False]))
    pieces = []
    begin = 0
    for left, right in changes.reshape(-1, 2):
        if left == 0 or right == len(quiet) or right-left <= keep+4:
            continue
        edge = (left + keep//2) * window
        tail = (right - (keep - keep//2)) * window
        # 10 ms fades into silence on each side of this splice. No overlap
        # with either syllable, even for the shortest permitted pause.
        first = wave[begin:edge].copy()
        first[-window:] *= np.linspace(1, 0, window)
        pieces.append(first)
        pieces.append(wave[tail:tail+window] * np.linspace(0, 1, window, dtype=wave.dtype))
        begin = tail + window
    return np.concatenate([*pieces, wave[begin:]]) if pieces else wave


def cut(actor, path, person):
    """Keep breaths and the actor's dynamics. Use one gain per performance."""
    import numpy as np
    if hashlib.sha256(path.read_bytes()).hexdigest() != person["source"]:
        raise ValueError(f"Wrong master for {actor}")
    rate = 32000
    signal = read(path, rate)
    window = rate // FRAMES
    rms = np.mean(signal[:len(signal)//window*window].reshape(-1, window)**2, axis=1)**0.5
    peak = np.max(np.abs(signal))
    gain = min(.8 / peak, .14 / np.percentile(rms, 97))
    takes = person["takes"]
    cuts = [0]
    for a, b in zip(takes, takes[1:]):
        mid = int((a["end"] + b["start"]) * .5 * FRAMES)
        # A quiet 110 ms window at the seam. Resolve ties toward the midpoint.
        div = min(range(mid-24, mid+25), key=lambda n: max(rms[n-5:n+6]) + .000015 * abs(mid-n))
        if max(rms[div-5:div+6]) > .007:
            raise ValueError(f"Check the boundary after {actor}/{a['key']}")
        cuts.append(div)
    cuts.append(len(rms))
    for i, take in enumerate(takes):
        key = line_key(actor, person, take)
        lo, hi = cuts[i:i+2]
        # Room clicks and false starts can be present before a clean
        # reading. Keep the retake boundary in the production manifest.
        if "in" in take:
            at = round(take["in"] * FRAMES)
            if not lo <= at < hi or rms[at] > .007:
                raise ValueError(f"Bad take boundary on {key}")
            lo = at
        if "out" in take:
            at = round(take["out"] * FRAMES)
            if not lo < at < hi or rms[at] > .007:
                raise ValueError(f"Bad end boundary on {key}")
            hi = at
        active = np.nonzero(rms[lo:hi] > .0017)[0]
        if not active.size:
            raise ValueError(f"Silent recording on {key}")
        start, end = max(lo, lo + active[0] - 8), min(hi, lo + active[-1] + 13)
        wave = signal[start*window:end*window] * gain
        wave = reply_spacing(wave, window, take.get("pause_ms"))
        wave[:window] *= np.linspace(0, 1, window)
        wave[-window:] *= np.linspace(1, 0, window)
        file = ASSETS / "sounds/voice" / script()["language"] / (key + ".ogg")
        file.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", str(rate), "-ac", "1",
                        "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                        "-c:a", "libvorbis", "-q:a", "4", str(file)], input=wave.astype("<f4").tobytes(), check=True)
        print(f"{key:20} {start/100:.2f}..{end/100:.2f}  {peak*gain:.3f}")


def spoken_words(text):
    # A typographical apostrophe is part of one spoken contraction. A
    # detached final 's' otherwise aligns to the name of the letter.
    return re.findall("[a-z]+(?:'[a-z]+)?", text.lower().replace("’", "'"))


def require_dictionary(dec, lines):
    missing = sorted({w for text in lines for w in spoken_words(text)
                      if w not in PRONOUNCE and not dec.lookup_word(w)})
    if missing:
        raise ValueError("Missing pronunciations for " + ", ".join(missing))


def align(dec, file, take):
    import numpy as np
    raw = read(file, 16000)
    wave = np.clip(np.rint(raw*32767), -32767, 32767).astype("<i2").tobytes()
    words = spoken_words(take["text"])
    for word in words:
        if not dec.lookup_word(word):
            dec.add_word(word, PRONOUNCE[word], True)
    dec.set_align_text(" ".join(words))

    def decode():
        dec.start_utt()
        dec.process_raw(wave, False, True)
        dec.end_utt()

    decode()
    dec.set_alignment()
    decode()
    phones = []
    ranges = []
    for word in dec.get_alignment():
        if not word.name.startswith("<"):
            ranges.append([word.name, word.start, word.duration])
        for phone in word:
            if phone.duration > 0:
                phones.append([phone.name, phone.start, phone.duration])
    if [r[0].split("(")[0] for r in ranges] != words or not phones:
        raise ValueError(f"Check transcript of {file.name}: {ranges}")
    # The recogniser can include digital silence in the first and last phone.
    # Mark long rests explicitly, including those between clauses. Never drive
    # jaw height with the loudness envelope (quiet consonants still articulate).
    rms = np.mean(raw[:len(raw)//160*160].reshape(-1, 160)**2, axis=1)**0.5
    rests = []
    start = None
    for t, quiet in enumerate([*(rms < .00085), False]):
        if quiet and start is None:
            start = t
        if not quiet and start is not None:
            if t-start >= (6 if start == 0 or t == len(rms) else 14):
                rests.append([start + (2 if start else 0), t - (2 if t < len(rms) else 0)])
            start = None
    return {"ms": round(len(raw)/16), "phones": phones, "words": ranges, "rests": rests}


def build():
    from pocketsphinx import Decoder
    # Find every missing pronunciation before decoding hundreds of takes.
    require_dictionary(Decoder(loglevel="ERROR", samprate=16000, lm=None),
                       (take["text"] for _, _, take, _ in tracks()))
    book = script()
    out = {"language": book["language"], "source": book["source"], "clock": FRAMES, "lines": {}}
    for key, person, take, stem in tracks():
        path = ASSETS / "sounds" / (stem + ".ogg")
        dec = Decoder(loglevel="ERROR", samprate=16000, lm=None, beam=1e-150, wbeam=1e-120,
                      pbeam=1e-100, bestpath=False, remove_noise=True)
        score = align(dec, path, take)
        out["lines"][key] = {"speaker": person["name"], "event": name(key), "text": take["text"],
                             "delivery": take["cue"], "track": hashlib.sha256(path.read_bytes()).hexdigest(), **score}
    SCORE.write_text(json.dumps(out, separators=(",", ":"), ensure_ascii=False).replace('},"', '},\n"') + "\n",
                     encoding="utf-8", newline="\n")


def check():
    # Catch a stale language file during the sound-only audit as well
    # as in the Java integration suite. A present but mismatched subtitle
    # is just as misleading as a missing one.
    lang = json.loads((ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))
    for key, words in captions().items():
        if lang.get(key) != words:
            raise ValueError(f"Stale subtitle {key}. Regenerate the English language file.")

    out = json.loads(SCORE.read_text(encoding="utf-8"))
    count = size = ms = nphones = 0
    for key, person, take, stem in tracks():
        raw = (ASSETS / "sounds" / (stem + ".ogg")).read_bytes()
        row = out["lines"][key]
        if (not raw.startswith(b"OggS") or row["track"] != hashlib.sha256(raw).hexdigest()
                or row["event"] != name(key) or row["speaker"] != person["name"] or row["text"] != take["text"]
                or row["delivery"] != take["cue"] or not row["phones"] or not row["words"]):
            raise ValueError(f"Stale performance {key}")
        last = 0
        for phone, frame, duration in row["phones"]:
            if not phone or duration < 1 or frame < last or (frame+duration)*10 > row["ms"]+30:
                raise ValueError(f"{key} at {frame} for {duration}")
            last = frame+duration
            nphones += 1
        count += 1
        size += len(raw)
        ms += row["ms"]
    if len(out["lines"]) != count or out["clock"] != FRAMES or out["language"] != script()["language"]:
        raise ValueError("Unexpected lines or timebase")
    print(f"{count} lines, {ms} ms, {nphones} phonemes including rests, {size} encoded bytes")


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--master", action="append", default=[], metavar="ACTOR=FILE")
    p.add_argument("--align", action="store_true")
    p.add_argument("--check", action="store_true")
    args = p.parse_args()
    for item in args.master:
        part, source = item.split("=", 1)
        cut(part, Path(source), script()["cast"][part])
    if args.align:
        build()
        refresh_captions()
    if args.check or args.align or not args.master:
        check()
