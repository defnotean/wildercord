"""Breaths and responses of the three trials.

Four original Sound sessions. Preserve the single physical address of the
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


def overlay(name, body, excerpt):
    import numpy as np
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
    volumes = {"breath": .46, "hurt": .77, "rise": .89, "death": .91}
    for name, (_, radius, cuts) in CUES.items():
        if name in events or name in kit:
            raise ValueError("Already registered " + name)
        category = name.rsplit("_", 1)[1]
        variants = [{"name": f"wildercord:{BANK}/{name}_{i+1}", "attenuation_distance": radius,
                     "volume": volumes[category]} for i in range(len(cuts))]
        events[name] = {"sounds": variants, "subtitle": "subtitles.wildercord." + name}
        kit[name] = {"part": "monster"}


def check():
    foley.source(BANK, "shutters", SOURCE)
    voices = {key: value for key, value in SOURCE.items() if key != "shutters"}
    foley.check(BANK, voices, CUES)
    duration = {name: end - start for _, _, name, (_, start, end) in foley.files(BANK, CUES)}
    last = 0
    for start, end, at, gain, name in sorted((*layer, name) for name, layer in LAYER.items()):
        if start < last or not 0 < end-start <= duration[name]-at or at < 0 or not 0 < gain <= 1:
            raise ValueError("Invalid material layer " + name)
        last = end


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build", action="store_true")
    if parser.parse_args().build:
        foley.build(BANK, SOURCE, CUES, overlay=overlay)
    check()
    print(len(CUES), "guardian events and", len(list(foley.files(BANK, CUES))), "performances")
