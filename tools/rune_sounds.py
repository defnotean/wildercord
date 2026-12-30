"""Original elemental material performances for Wildercord, made with Sound.

The local 32 kHz mono PCM-24 masters retain each performance. Cuts use
absolute centiseconds. Only the encoded Oggs ship in the mod. The shared
editor checks sources, overlapping cuts, silence and reproducibility.
"""
import foley

BANK = "matter"
SOURCE = {
    "fray": "4ee9cfc53733b0c5638432d5f6677b6ddb64fd64ab7b44b72c2e95432d449d00",
    "sea_glass": "1f2da3464e2860f6191820cc9268c7c603f66f4c76a97641c619c861fb724a66",
    "sea_air": "4c17cac81a959a48ddf8ffd3fdf8d3973d405e16aeb1448e3729a2a9e15bcad7",
    "kindling": "f0703a1b30cbb4335b5f899f5683df4b3ddda255941623a646261abfd836f82d",
    "sleet": "a021685191561774e2c4edfc16695f98135a36e0f9d31e8cf46c121e24362e97",
    "tarn": "73729cef15d31352c44d22d90e3b2c171b5bf01051c3242367dd6d442d7b31ac",
    "granite": "4c773109529062e075ef8b8c6faa78dcf4b8456aa827d121d2f8b55832db8f6c",
    "branch": "75ea4332632351c4219a14cb9f0bfa1690c2f6ad9f780fa6fa5b2f274e286456",
    "squall": "0eab0c1f423a701e0fd1c41be8a7ae3ef99ccdd5b14df51275f219a7f47777d7",
    "fulgur": "435ca0c929e5232c7c513cfd6ab68fa7a03e4931fab4545417543a6f6df9339e",
    "hollow": "df9fe680b61f5d2333750bf8b30e8e3613411494381fc01f819ff57aef5dfca0",
    "pulse": "6ddc2437aaac13ecb91f5dfbbdd62b7132023a28fb5cccd1b21b7e35d03b4841",
    "glass": "88d7f190e0ec5a038f459cd9867d229bcc1f72945c6ef7a591753f2e66136543",
    "prism": "0ff20f8c9226a2d50bbad9d77de839599328707cebe2384673fd7b1163a3b0d9",
}
# Subtitle, audible radius and mutually exclusive alternatives.
CUES = {
    "light": ("Tinder kindles", 9, [("kindling", 74, 154)]),
    "coal": ("Coals crackle", 9, [("kindling", 366, 448)]),
    "flare": ("Flame lashes out", 20, [("kindling", 640, 802)]),
    "burn": ("Flames feed", 13, [("kindling", 981, 1250)]),
    "pyre": ("Fire roars", 24, [("kindling", 1275, 1460)]),
    "spit": ("Sparks pop", 11, [("kindling", 1595, 1789)]),
    "ash": ("Heat dies away", 12, [("kindling", 1915, 2100)]),
    "wick": ("Wick catches", 8, [("kindling", 2140, 2214)]),
    "rime": ("Rime spreads", 10, [("sleet", 316, 626)]),
    "strain": ("Ice groans", 18, [("sleet", 626, 956)]),
    "shard": ("Icicles scatter", 16, [("sleet", 956, 1187)]),
    "shelf": ("Ice cracks open", 22, [("sleet", 1270, 1500)]),
    "crunch": ("Frost crunches", 11, [("sleet", 1597, 1745)]),
    "melt": ("Ice melts", 8, [("sleet", 1966, 2100)]),
    "pool": ("Water rings", 12, [("tarn", 0, 256)]),
    "spray": ("Spray spatters", 9, [("tarn", 323, 507)]),
    "lift": ("Water rises", 17, [("tarn", 680, 934)]),
    "slosh": ("Water sloshes", 14, [("tarn", 955, 1153)]),
    "surge": ("Wave breaks", 26, [("tarn", 1328, 1804)]),
    "sip": ("Water gulps", 10, [("tarn", 1916, 2100)]),
    "sand": ("Sand shifts", 8, [("granite", 36, 252)]),
    "scree": ("Pebbles tumble", 10, [("granite", 326, 599)]),
    "roll": ("Stone rumbles", 18, [("granite", 638, 938)]),
    "strike": ("Stone strikes", 17, [("granite", 938, 1105)]),
    "fracture": ("Rock splits", 24, [("granite", 1265, 1534)]),
    "knock": ("Rocks clack", 14, [("granite", 1590, 1645), ("granite", 1755, 1810), ("sea_glass", 1595, 1655), ("sea_air", 1323, 1347)]),
    "slide": ("Grit slides", 11, [("granite", 1911, 2082)]),
    "wood": ("Wood knocks", 12, [("branch", 636, 779)]),
    "vine": ("Stems snap", 11, [("branch", 970, 1220)]),
    "trunk": ("Timber thuds", 19, [("branch", 1286, 1450)]),
    "seed": ("Pod bursts", 10, [("branch", 1653, 1728)]),
    "leaves": ("Leaves flutter", 10, [("branch", 1912, 2080), ("sea_glass", 641, 727), ("sea_air", 397, 569)]),
    "inhale": ("Air draws in", 9, [("squall", 78, 175)]),
    "billow": ("Wind gathers", 12, [("squall", 428, 628)]),
    "slam": ("Air slams down", 20, [("squall", 686, 878)]),
    "snap": ("Wind cracks", 16, [("squall", 954, 1088), ("sea_air", 637, 670), ("sea_air", 2240, 2280)]),
    "gust": ("Gust sweeps past", 20, [("squall", 1588, 1870), ("sea_glass", 1930, 1984), ("sea_air", 1619, 1779)]),
    "drift": ("Wind trails off", 12, [("squall", 1915, 2112)]),
    "static": ("Static builds", 10, [("fulgur", 105, 360)]),
    "charge": ("Sparks gather", 11, [("fulgur", 477, 610)]),
    "short": ("Charge leaps", 16, [("fulgur", 620, 846)]),
    "arc": ("Sparks jump", 14, [("fulgur", 873, 1074)]),
    "fork": ("Lightning cracks", 30, [("fulgur", 1276, 1500)]),
    "thunder": ("Thunder rolls", 34, [("fulgur", 1594, 1927)]),
    "vacuum": ("Air thins", 16, [("hollow", 695, 962)]),
    "crush": ("Space buckles", 22, [("hollow", 962, 1229)]),
    "warp": ("Pressure bends", 19, [("hollow", 1274, 1542), ("hollow", 1913, 2141)]),
    "heart": ("Heart beats", 8, [("pulse", 2, 68), ("pulse", 319, 401)]),
    "flow": ("Blood flows", 9, [("pulse", 657, 929)]),
    "breath": ("Breath catches", 9, [("pulse", 961, 1083)]),
    "race": ("Heart races", 13, [("pulse", 1283, 1548)]),
    "gasp": ("Pulse skips", 13, [("pulse", 1600, 1767)]),
    "stop": ("Pulse ebbs", 10, [("pulse", 1920, 2018)]),
    "notch": ("Clock ticks", 10, [("glass", 310, 337)]),
    "wind": ("Gears wind", 12, [("glass", 355, 617)]),
    "switch": ("Catch snaps", 12, [("glass", 629, 741)]),
    "latch": ("Latch closes", 10, [("glass", 950, 1000), ("glass", 1596, 1750), ("sea_air", 962, 996)]),
    "spring": ("Spring unwinds", 15, [("glass", 1275, 1490)]),
    "grains": ("Hourglass empties", 8, [("glass", 1980, 2189)]),
    "bowl": ("Crystal hums", 13, [("prism", 0, 294)]),
    "shimmer": ("Harmonics rise", 12, [("prism", 352, 604)]),
    "chime": ("Bell chimes", 15, [("prism", 635, 752), ("sea_glass", 0, 163)]),
    "clear": ("Crystal rings", 18, [("prism", 951, 1144)]),
    "gong": ("Gong resounds", 24, [("prism", 1273, 1599)]),
    "glint": ("Glass tinkles", 10, [("prism", 1615, 1813), ("sea_glass", 318, 374), ("sea_air", 0, 113)]),
    "shatter": ("Crystal scatters", 14, [("prism", 1922, 2052)]),
    "unravel": ("Binding snaps", 14, [
        ("fray", 18, 130), ("fray", 336, 460), ("fray", 658, 790), ("fray", 973, 1150),
    ]),
    "cinch": ("Cord draws tight", 18, [
        ("fray", 1319, 1496), ("fray", 1662, 1789), ("fray", 1992, 2162),
    ]),
}


def captions():
    return foley.captions(BANK, CUES)


def add_sounds(events, kit):
    foley.add_sounds(BANK, CUES, events, kit)


def check():
    foley.check(BANK, SOURCE, CUES)


if __name__ == "__main__":
    foley.main(BANK, SOURCE, CUES)
