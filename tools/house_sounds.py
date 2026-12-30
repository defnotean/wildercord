"""Original street and household performances for Wildercord, made with Sound.

The local 32 kHz mono PCM-24 masters retain each performance. Cuts use
absolute centiseconds. Only the encoded Oggs ship in the mod. The shared
editor checks sources, overlapping cuts, silence and reproducibility.
"""
import foley

BANK = "house"
SOURCE = {
    "marigold_boltcopper": "cf150d064740ab5acddbc90daaf1883d44e23881bca00eaae46c4d4e1c4e6aff",
    "bank_canaledge": "e485c721ce4652502e0a9082953cf5c7d82435e8ea919ba4891c20ef4e9a1620",
    "bank_graphitedesk": "996fa6d76eb25982ffab84315b609297f7d1047502714078bb92a17f87311653",
    "filing": "8be7a27d120df0d73d94cab6c884468786e5b09a350d1086b35a7b588d0997e0",
    "board": "80948211b32f857c94a5969c71648202fc3589b450603c5369a7f297eeaf40fa",
    "whittle": "45514c2b8066faf7e26581f14c6641cd139436e2246831f2fc07eee9e61bb312",
    "crafts": "d25d8003e355a214524ffef1ca97067a81f86613803d5aa7895fe289a5643a63",
    "mooring": "c7c3058ea5f546bb8444be8cd92c8888e0a3d282955424513c7aff54cccdf336",
    "smith": "ef1e413297ff6a3c09d36b8afd67ca2da1958ba3a51359e67479e2a1b8d7fc13",
    "hearth": "f097d5fc1228a877ae7133f46271c402ef9bd915253dca47e3a2c57729d6d5c9",
    "satchel": "9a1c89a219c725d3ec746ab7b59777c1fb08d6f0052de9f93e09ba6b4ab6309d",
    "academy": "3eb697fd07bdaa9693b783fe336c4ff3b346f00d64aebb872dc1b069a1010cad",
    "barrow": "92bcd80c5c458ae72d6889521d9a1e9a904ffadda2037da25678bd925000d991",
    "belfry": "d704802f91689162a62af8570d5892e14d3f26c643554b68ceba11a53ee77c7e",
    "verdure": "a0b233acbec0318cf049617f3546a5feb1d70fb8880123f47566dd489415ac4a",
    "shorebird": "27448de3bb556a78fe0bb39412a6202a2c20f3c9da69422bffabfa610710f5f5",
    "parchment": "4beebedc7ff891aab3def816b5e3ad8ac7af10bcdf599383cec604ff1d2ee139",
    "brass": "a382b120f4bfdc6b054e27bd375b1a6703e8a509f694f2e873334cb3535a51b8",
    "anvil": "e9275573cd31e58439aa4103490f866979ccf4ddcdd68c83f53ff473845280bf",
}
# Subtitle, audible radius and mutually exclusive alternatives.
CUES = {
    "copper_low": ("Copper taps wood", 10, [
        ("marigold_boltcopper", 18, 104), ("marigold_boltcopper", 579, 668)]),
    "copper_high": ("Coins touch", 10, [
        ("marigold_boltcopper", 197, 260), ("marigold_boltcopper", 387, 458)]),
    "roll": ("Pin rolls over the board", 7, [("crafts", 0, 89), ("board", 5, 128)]),
    "pestle": ("Pestle taps the bowl", 7, [("crafts", 956, 1019), ("board", 977, 1062), ("board", 1619, 1712)]),
    "file": ("File scrapes brass", 9, [("crafts", 1288, 1368), ("filing", 3, 66), ("filing", 315, 381), ("filing", 636, 726), ("filing", 957, 1029)]),
    "spring": ("Clockwork winds", 7, [("whittle", 8, 68), ("whittle", 72, 124)]),
    "chip": ("Wood shaving breaks", 7, [("whittle", 138, 181), ("whittle", 319, 360)]),
    "brush": ("Brush on paper", 6, [("whittle", 667, 728)]),
    "fan": ("Fan snaps open", 7, [("whittle", 1277, 1319)]),
    "windlass": ("Winch turns", 8, [("whittle", 1598, 1756)]),
    "land": ("Catch lands", 8, [("whittle", 1916, 1996)]),
    "broom": ("Broom scrapes stone", 8, [("academy", 0, 72), ("academy", 363, 588), ("academy", 1290, 1433)]),
    "chalk": ("Chalk chips", 8, [("academy", 638, 701)]),
    "silk": ("Banner stirs", 10, [("academy", 997, 1217)]),
    "cloth": ("Cloth snaps", 12, [("academy", 1440, 1589)]),
    "rig": ("Hawser creaks", 15, [("mooring", 0, 303)]),
    "block": ("Pulley taps the mast", 15, [("mooring", 344, 458), ("mooring", 529, 581)]),
    "hull": ("Hull groans", 17, [("mooring", 640, 923)]),
    # Record the water at the piles separately from a ferry's wake.
    "lapping": ("Water laps against a quay", 17, [
        ("bank_canaledge", 7, 563), ("bank_canaledge", 643, 1276), ("bank_canaledge", 1331, 1910)]),
    "graphite": ("Pencil rubs across paper", 7, [
        ("bank_graphitedesk", 20, 189), ("bank_graphitedesk", 257, 429)]),
    "crease": ("Paper folds", 7, [
        ("bank_graphitedesk", 544, 676), ("bank_graphitedesk", 948, 1080)]),
    "wake": ("Water laps at the pier", 10, [("mooring", 1371, 1578)]),
    "oar": ("Oar dips", 14, [("mooring", 1593, 1890), ("mooring", 1980, 2212)]),
    "billet": ("Hammer strikes iron", 15, [("smith", 0, 82), ("smith", 320, 514)]),
    "bellows": ("Bellows hiss", 11, [("smith", 661, 873)]),
    "rasp": ("Rasp slides", 8, [("smith", 1283, 1419)]),
    "tongs": ("Tongs grip metal", 9, [("smith", 1599, 1714)]),
    "flue": ("Air roars in the flue", 10, [("smith", 2033, 2218)]),
    "stir": ("Spoon taps the pot", 8, [("hearth", 45, 167), ("hearth", 188, 313)]),
    "lid": ("Pot lid lifts", 8, [("hearth", 314, 423)]),
    "cups": ("Dishes clink", 9, [("hearth", 638, 797)]),
    "wipe": ("Napkin brushes the table", 6, [("hearth", 950, 1078)]),
    "chop": ("Knife taps the board", 8, [("hearth", 1275, 1380), ("hearth", 1596, 1699)]),
    "pour": ("Water pours", 8, [("hearth", 1921, 2215)]),
    "token": ("Token skitters", 8, [("satchel", 952, 1110)]),
    "purse": ("Purse rustles", 6, [("satchel", 1292, 1389)]),
    "bolt": ("Fabric unrolls", 9, [("satchel", 1598, 1888)]),
    "snip": ("Shears snip", 8, [("satchel", 2069, 2170)]),
    "cart": ("Cart rolls past", 16, [("barrow", 10, 270), ("barrow", 313, 570)]),
    "knock": ("Knocking on wood", 12, [("barrow", 956, 1117)]),
    "stairs": ("Steps on the stairs", 9, [("barrow", 1274, 1411), ("barrow", 1442, 1565)]),
    "shutter": ("Shutter rattles", 12, [("barrow", 1598, 1814)]),
    "hinge": ("Window opens", 9, [("barrow", 1919, 2159)]),
    "toll": ("Bronze bell tolls", 40, [("belfry", 0, 310), ("belfry", 1275, 1592)]),
    "chit": ("Counter bell rings", 9, [("belfry", 317, 369)]),
    "click": ("Small keys click", 9, [("belfry", 953, 1087)]),
    "unlatch": ("Door unlatches", 10, [("belfry", 1608, 1813)]),
    "shut": ("Heavy door closes", 15, [("belfry", 1916, 2160)]),
    "gull": ("Gull calls", 25, [("shorebird", 317, 557)]),
    "wing": ("Wings beat", 17, [("shorebird", 636, 951)]),
    "line": ("Fishing line unspools", 9, [("shorebird", 1271, 1451)]),
    "float": ("Float dips", 9, [("shorebird", 1596, 1707)]),
    "catch": ("Fish thrashes", 12, [("shorebird", 1915, 2221)]),
    "drop": ("Drop falls", 8, [("verdure", 636, 701)]),
    "leaf": ("Leaves rustle", 9, [("verdure", 959, 1128)]),
    "turn": ("Page turns", 7, [("parchment", 638, 756), ("parchment", 1277, 1440)]),
    "write": ("Quill scratches", 7, [("parchment", 1596, 1858)]),
    "tear": ("Paper tears", 7, [("parchment", 1914, 1973)]),
    "coin": ("Coins clink", 8, [("brass", 0, 125), ("brass", 326, 479)]),
    "pocket": ("Change jingles", 7, [("brass", 636, 838)]),
    "latch": ("Brass latch snaps", 8, [("brass", 1260, 1356)]),
    "count": ("Coins settle", 8, [("brass", 1914, 2120)]),
    "ring": ("Anvil rings", 23, [("anvil", 0, 269)]),
    "heavy": ("Hammer strikes steel", 17, [("anvil", 317, 414), ("anvil", 637, 741)]),
    "sheet": ("Metal clangs", 21, [("anvil", 956, 1106)]),
    "quench": ("Quench hisses", 13, [("anvil", 1593, 1859)]),
    "hone": ("Whetstone scrapes", 9, [("anvil", 1921, 2069), ("filing", 1935, 2075)]),
}


CUES = foley.Cuts(CUES, "copper_high copper_low graphite crease roll pestle file spring chip brush fan windlass land broom chalk billet bellows rasp tongs flue stir lid cups chop pour token snip knock stairs shutter hinge toll chit unlatch shut turn write coin heavy sheet ring quench hone".split())

LABELS = {
    "title": "Wildercord sound",
    "level": "%s  %s%%",
    "hint": "Press to lower by 10%. Press at zero to return to full.",
    "soft.on": "Quiet mix on",
    "soft.off": "Quiet mix off",
    "soft.tip": "Keep direct speech clear and soften loud fights and sudden sounds.",
    "default": "Restore defaults",
    "speech": "Direct speech",
    "speech.tip": "Friends, shopkeepers and other people talking to you. Muting leaves the subtitles and faces active.",
    "chatter": "Nearby talk",
    "chatter.tip": "Conversations between people you happen to pass.",
    "combat": "Blades and Aura",
    "combat.tip": "Practice bouts, weapons, armour, master techniques and guard breaks.",
    "magic": "Magic",
    "magic.tip": "Spell materials, charges, casting marks and the sound of impact.",
    "creatures": "Creatures",
    "creatures.tip": "Wildercord animals, hostile creatures and boss calls.",
    "street": "Surroundings",
    "street.tip": "Work, kitchens, boats, weather and the outdoors.",
    "music": "Music",
    "music.tip": "Regional pieces and battle music, under Minecraft's music setting.",
    "items": "Items",
    "items.tip": "Handling items, coins, paper and equipment."
}


def captions():
    return {**foley.captions(BANK, CUES), **{"screen.wildercord.mix." + k: v for k, v in LABELS.items()}}


def add_sounds(events, kit):
    foley.add_sounds(BANK, CUES, events, kit)


def check():
    foley.check(BANK, SOURCE, CUES)


if __name__ == "__main__":
    foley.main(BANK, SOURCE, CUES)
