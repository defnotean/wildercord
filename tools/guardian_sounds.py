"""Breaths, body sounds and reactions of the trials, Hollow Bell and Kiln Widow.

Original Sound recording sessions. Preserve the single physical address of the
creature by laying short material details into the voice before encoding.
Source ranges and offsets are in centiseconds.
"""
import argparse
import foley

BANK = "guardian"
SOURCE = {
    "kharvok": "fda9c8341ef9fa3c8164fd9886d808c4e9d961fd17440ee1f492f7d01e4b8dac",
    "nyxara": "18a68a9b766818693f06b8c245a53324fd145443c8caff94705590d4d2a2eaad",
    "vaelkhor": "67a1f71884a42f59273ea2b74b813852cf02b40fae955bfb2ffa20330fc459db",
    "shutters": "9629a617ef30166198393accbb57a1afa8451596088c602ea1e15edd877a9fed",
    "bronze": "886d6439c0a9f50834f3a3de3ec47a891554a16881c47419b4443afecdea3fab",
    "clapper": "b0dc11812dc15f69613c8e54f77136248e43502eb01b3189b6b42022d0720fc3",
    "timbers": "e0919966d74c0d5210220e378c586ec86adde518627be5b90e06ee141ec33d7d",
    "glaze": "38b766438c227bb1532f0d83b4da2954ce1e962295504d9e15c05b0ddb95f857",
    "firebox": "bd471f4bb3023fdb900cf908439a5d1e61c886b4110a13788a8d83a549752311",
    "vigil_furnace": "aa4aa89d7ad29291eef338eb9455bc6dac44ade0859d77b8b8914122368e3833",
    "vigil_belfry": "f9dd1f52e9822795b9c26c1f59780c4021df8a10230ff4e2071c5310770fa134",
    "vigil_vessel": "ed5fb54858914dd23a54cdf4f9debd2bbbf750763951508d62985c1906b82986",
    "vigil_hauling": "5b3c6b2b99e473428ba4b90c54cd0623602784f60eaffb04815d920f454ee061",
    "vigil_embers": "bad106913b5bc227b35c86c019e3e10b8dc9d10dd2be7643650792bd2f0d35dc",
}
CUES = {
    "kharvok_breath": ("Kharvok's bellows draw air", 12,
                       [("kharvok", 13, 188), ("kharvok", 1308, 1398)]),
    "kharvok_hurt": ("Kharvok's iron hide buckles", 16,
                     [("kharvok", 322, 367), ("kharvok", 1600, 1638)]),
    "kharvok_rise": ("Kharvok stokes the furnace", 22, [("kharvok", 2005, 2185)]),
    "kharvok_death": ("Kharvok's furnace collapses", 24, [("kharvok", 647, 932)]),
    "nyxara_breath": ("Nyxara's wings quiver", 12, [("nyxara", 35, 162), ("nyxara", 190, 248)]),
    "nyxara_hurt": ("Nyxara's wings snag", 16, [("nyxara", 1627, 1672)]),
    "nyxara_rise": ("Nyxara's wings unfurl", 22, [("nyxara", 801, 972)]),
    "nyxara_death": ("Nyxara's wings fall still", 24, [("nyxara", 1964, 2251)]),
    "vaelkhor_breath": ("Vaelkhor breathes between the plates", 12,
                        [("vaelkhor", 21, 161), ("vaelkhor", 1289, 1427)]),
    "vaelkhor_hurt": ("Vaelkhor's armour rings", 16, [("vaelkhor", 320, 365)]),
    "vaelkhor_rise": ("Vaelkhor's bell awakens", 22, [("vaelkhor", 1950, 2130)]),
    "vaelkhor_death": ("Vaelkhor's last bell fades", 24, [("vaelkhor", 678, 978)]),
    "hollow_bell_toll": ("Hollow Bell tolls", 21,
        [("vigil_belfry", 16, 102), ("vigil_belfry", 396, 482), ("vigil_belfry", 749, 835)]),
    "hollow_bell_rim": ("Cracked bronze rings", 21,
        [("bronze", 216, 265), ("bronze", 592, 641), ("bronze", 966, 1015)]),
    "hollow_bell_knock": ("Clapper strikes bronze", 21,
        [("clapper", 23, 55), ("clapper", 353, 385), ("clapper", 686, 718)]),
    "hollow_bell_chain": ("Bell chains tighten", 17,
        [("vigil_hauling", 204, 264), ("vigil_hauling", 371, 431), ("vigil_hauling", 535, 595)]),
    "hollow_bell_frame": ("Bell frame strains", 17,
        [("timbers", 19, 114), ("timbers", 577, 672), ("timbers", 1158, 1253)]),
    "hollow_bell_fall": ("Hollow Bell collapses", 21,
        [("timbers", 230, 455), ("timbers", 799, 1024), ("timbers", 1356, 1581)]),
    "kiln_widow_draw": ("Kiln Widow draws air", 17,
        [("vigil_furnace", 89, 166), ("vigil_furnace", 402, 479), ("vigil_furnace", 719, 796)]),
    "kiln_widow_blast": ("Chimneys erupt", 21,
        [("vigil_furnace", 25, 83), ("vigil_furnace", 319, 377), ("vigil_furnace", 598, 656)]),
    "kiln_widow_slag": ("Molten glaze spits", 21,
        [("glaze", 20, 70), ("glaze", 336, 386), ("glaze", 669, 719)]),
    "kiln_widow_sherd": ("Porcelain splits", 21,
        [("vigil_vessel", 48, 84), ("vigil_vessel", 365, 401), ("vigil_vessel", 709, 745)]),
    "kiln_widow_claw": ("Iron claws strike", 21,
        [("firebox", 15, 43), ("firebox", 481, 509), ("firebox", 949, 977)]),
    "kiln_widow_out": ("Kiln Widow gutters out", 21,
        [("vigil_embers", 18, 214), ("vigil_embers", 376, 572), ("vigil_embers", 740, 936)]),
}
# A shell collapses as the bellow fades. Nyxara drops splinters while
# her wings slow down. The bronze bell speaks before its owner does.
LAYER = {
    "kharvok_hurt_1": (682, 718, 2, .48),
    "kharvok_hurt_2": (724, 755, 3, .51),
    "kharvok_rise_1": (764, 840, 83, .39),
    "kharvok_death_1": (988, 1115, 127, .85),
    "nyxara_hurt_1": (1320, 1362, 0, .65),
    "nyxara_death_1": (1651, 1816, 117, .64),
    "vaelkhor_hurt_1": (420, 459, 3, .39),
    "vaelkhor_rise_1": (0, 178, 0, .68),
    "vaelkhor_death_1": (187, 419, 56, .48),
}


# Pair the contact transient with a separately recorded resonator.
# Each take has its own starting point. All times are centiseconds.
MATERIAL = {
    "hollow_bell_toll": ("bronze", (3, 380, 756), 0, 55, 0.51),
    "hollow_bell_rim": ("vigil_belfry", (115, 496, 853), 0, 47, 0.41),
    "hollow_bell_knock": ("vigil_hauling", (143, 305, 699), 0, 24, 0.36),
    "hollow_bell_chain": ("clapper", (161, 510, 841), 8, 39, 0.73),
    "hollow_bell_frame": ("vigil_hauling", (329, 443, 764), 16, 41, 0.37),
    "hollow_bell_fall": ("vigil_belfry", (171, 550, 909), 4, 197, 0.69),
    "kiln_widow_blast": ("vigil_vessel", (99, 412, 757), 0, 43, 0.44),
    "kiln_widow_slag": ("vigil_furnace", (866, 921, 996), 0, 49, 0.7),
    "kiln_widow_sherd": ("glaze", (176, 505, 835), 0, 29, 0.39),
    "kiln_widow_claw": ("vigil_hauling", (103, 674, 732), 0, 23, 0.63),
    "kiln_widow_out": ("firebox", (157, 632, 1097), 16, 68, 0.78),
}

# A single hard peak was pushing three otherwise distinct takes 5–9 dB
# below their peers. Preserve every trim, attack time and layer address.
BODY = {"hollow_bell_chain_1": .355, "kiln_widow_sherd_2": .455, "kiln_widow_sherd_3": .50}


def material(name, body, excerpt):
    import numpy as np
    event, index = name.rsplit("_", 1)
    i = int(index) - 1
    if event == "kiln_widow_draw":
        # An intake grows through the windup, with a quick stop at release.
        from scipy.signal import butter, sosfilt
        body = sosfilt(butter(2, (1150, 1580, 1930)[i], fs=32000, output="sos"), body)
        body *= np.sin(np.linspace(.03, np.pi/2, len(body))) ** (1.7, 1.3, 1.5)[i]
    else:
        source, starts, offset, count, strength = MATERIAL[event]
        start = starts[i]
        part = excerpt(source, start, start + count)
        if event.endswith("_rim"):
            # The loose edge vibrates above the muted note from the casting.
            from scipy.signal import butter, sosfilt
            part = sosfilt(butter(2, 510, "highpass", fs=32000, output="sos"), part)
        offset *= 320
        body[offset:offset + len(part)] += strength * part
    if name in BODY:
        from yard_sounds import settle
        body = settle(body, BODY[name])
    # Control the mix after adding both layers. Preserve the envelope and
    # relative strength of short attacks without amplifying quiet tails.
    window = body[:min(len(body), 9280)]
    scale = min(.63 / np.max(abs(body)), .097 / np.mean(body**2)**.5,
                .13 / np.mean(window**2)**.5)
    return body * min(scale, 3.5)

def overlay(name, body, excerpt):
    import numpy as np
    if name.startswith(("hollow_bell_", "kiln_widow_")):
        return material(name, body, excerpt)
    if name in LAYER:
        start, end, at, level = LAYER[name]
        tap = excerpt("shutters", start, end)
        if name == "nyxara_death_1":
            body *= np.linspace(1., .086, len(body))
        offset = at * 320
        body[offset:offset + len(tap)] += level * tap
        body *= min(1., .68 / abs(body).max(), .088 / np.sqrt(np.mean(body * body)))
    return body


def captions():
    return {"subtitles.wildercord." + name: words for name, (words, _, _) in CUES.items()}


def add_sounds(events, kit):
    volumes = {"breath": .46, "hurt": .77, "rise": .89, "death": .91,
        "toll": 0.79,
        "rim": 0.76,
        "knock": 0.78,
        "chain": 0.83,
        "frame": 0.72,
        "fall": 0.87,
        "draw": 0.75,
        "blast": 0.87,
        "slag": 0.78,
        "sherd": 0.77,
        "claw": 0.77,
        "out": 0.92,
    }
    for name, (_, radius, cuts) in CUES.items():
        if name in events or name in kit:
            raise ValueError("Already registered " + name)
        category = name.rsplit("_", 1)[1]
        variants = [{"name": f"wildercord:{BANK}/{name}_{i+1}", "attenuation_distance": radius,
                     "volume": volumes[category]} for i in range(len(cuts))]
        events[name] = {"sounds": variants, "subtitle": "subtitles.wildercord." + name}
        kit[name] = {"part": "monster"}


def measure(name, samples):
    """Read 4x reconstructed audio. Times start at the decoded leading edge."""
    import numpy as np
    if len(samples) < 200*128 or not np.isfinite(samples).all():
        raise ValueError("Missing guardian audio " + name)
    peak = np.max(np.abs(samples))
    if peak < .001 or peak > 10**(-1.8/20):
        raise ValueError(f"{name} reconstructed peak {peak:.4f}")
    # One-millisecond energies. Measure the strongest 200 ms so a long
    # mechanical decay does not raise the level of its leading impact.
    ms = len(samples)//128
    power = np.mean(samples[:128*ms].reshape(ms, 128)**2, axis=1)
    hot = np.convolve(power, np.full(200, 1/200), mode="valid").max()
    level = 10*np.log10(max(1.e-12, hot))
    if not -24.5 <= level <= -13.5:
        raise ValueError(f"{name} energy over 200 ms {level:.2f} dBFS")
    attack = np.flatnonzero(np.convolve(power, np.full(5, .2), mode="valid") >= 10**(-36/10))
    if not len(attack):
        raise ValueError("No audible attack " + name)
    first = int(attack[0])
    # Air intake, loading the frame and the final collapse follow a
    # longer action. Attacks have to speak inside the contact tick.
    role = name.rsplit("_", 2)[-2]
    limit = 30 if role in ("toll", "rim", "knock", "blast", "slag", "sherd", "claw") else 120
    if first > limit:
        raise ValueError(f"{name} late attack at {first} ms")
    return level, 20*np.log10(peak), first


def check_levels():
    """Check decoded Hollow Bell and Kiln Widow alternates after encoding."""
    import numpy as np
    import subprocess
    groups = {}
    for _, _, name, _ in foley.files(BANK, CUES):
        if not name.startswith(("hollow_bell_", "kiln_widow_")):
            continue
        path = foley.SOUNDS / BANK / (name + ".ogg")
        result = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-ar", "128000",
                                 "-ac", "1", "-f", "f32le", "-"], stdout=subprocess.PIPE, check=True)
        level, peak, ms = measure(name, np.frombuffer(result.stdout, "<f4").astype(float))
        print(f"{name}  200 ms {level:.2f} dBFS  4x peak {peak:.2f} dBFS  onset {ms} ms")
        groups.setdefault(name.rsplit("_", 1)[0], []).append(level)
    if not groups:
        raise ValueError("No guardian alternates")
    for key, levels in groups.items():
        spread = 1.4 if key in ("hollow_bell_chain", "kiln_widow_sherd") else 3.4
        if len(levels) < 3 or max(levels)-min(levels) > spread:
            raise ValueError(f"Unmatched alternates for {key}")
    return groups


def check():
    foley.source(BANK, "shutters", SOURCE)
    voices = {key: value for key, value in SOURCE.items() if key != "shutters"}
    foley.check(BANK, voices, CUES)
    booked = {}
    for key, (_, _, cuts) in CUES.items():
        for i, (reel, a, b) in enumerate(cuts):
            booked.setdefault(reel, []).append((a, b, key))
            if key in MATERIAL:
                part, starts, at, n, weight = MATERIAL[key]
                if len(starts) != len(cuts) or not 0 < n <= b-a-at or at < 0 or not 0 < weight <= 1:
                    raise ValueError("Invalid layer on " + key)
                booked.setdefault(part, []).append((starts[i], starts[i]+n, key))
    for takes in booked.values():
        last = 0
        for start, end, key in sorted(takes):
            if start < last:
                raise ValueError("Repeated layer on " + key)
            last = end
    duration = {name: end - start for _, _, name, (_, start, end) in foley.files(BANK, CUES)}
    last = 0
    for start, end, at, gain, name in sorted((*layer, name) for name, layer in LAYER.items()):
        if start < last or not 0 < end-start <= duration[name]-at or at < 0 or not 0 < gain <= 1:
            raise ValueError("Invalid material layer " + name)
        last = end


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build", action="store_true")
    parser.add_argument("--levels", action="store_true", help="Measure encoded Bell and Widow alternates")
    args = parser.parse_args()
    if args.build:
        foley.build(BANK, SOURCE, CUES, overlay=overlay)
    check()
    if args.build or args.levels:
        check_levels()
    print(len(CUES), "guardian events and", len(list(foley.files(BANK, CUES))), "performances")
