"""Thalassor's original Sound studio recordings, edited in centiseconds.

The first two reels hold physical attacks. The third is the gill and
throat performance. Attenuation reaches a diver across the arena.
"""
import foley

BANK = "thalassor"
SOURCE = {
    "sea_hunt": "6cf69743e9d8530562b01d7821af9366421b669b2285965c980285099debaab4",
    "sea_cord": "0fffa4a863a85574c0145f2babfef5cf2ecf0de21bef3a760ebac04249087dc4",
    "sea_call": "545c372190ae071e22aedb71d88322afceafc66a3b2e243343bacf32c59f89f9",
}
CUES = {
    "jet_draw": ("Pressure builds in the siphon", 29, [("sea_hunt", 52, 107)]),
    "jet_break": ("Jet of water bursts", 32, [("sea_cord", 962, 992)]),
    "eddy_draw": ("Current turns inward", 31, [("sea_hunt", 789, 843)]),
    "eddy_crush": ("Eddy collapses", 32, [("sea_hunt", 320, 350)]),
    "jaw_open": ("Heavy jaw opens", 28, [("sea_hunt", 1279, 1330)]),
    "jaw_snap": ("Jaws slam shut", 31, [("sea_hunt", 1599, 1627)]),
    "lure_glow": ("Lure swells", 28, [("sea_hunt", 1918, 1973)]),
    "lure_burst": ("Lure splits", 31, [("sea_hunt", 2245, 2276)]),
    "net_pull": ("Soaked net stretches", 28, [("sea_cord", 76, 127)]),
    "net_close": ("Ropes snap taut", 29, [("sea_cord", 313, 342)]),
    "breach_dive": ("Thalassor dives", 34, [("sea_cord", 729, 784)]),
    "breach_surge": ("Thalassor breaches", 37, [("sea_cord", 1601, 1633)]),
    "tail_coil": ("Tail curls back", 28, [("sea_cord", 1454, 1504)]),
    "tail_whip": ("Tail lashes out", 31, [("sea_cord", 2231, 2260)]),
    "breath": ("Gills draw breath", 17, [("sea_call", 1600, 1696)]),
    "hurt": ("Thalassor groans", 28, [("sea_call", 2242, 2432)]),
    "death": ("Thalassor sinks", 40, [("sea_call", 320, 757)]),
    "call": ("Thalassor calls the shoal", 41, [("sea_call", 974, 1120)]),
    "roar": ("Thalassor bellows", 44, [("sea_call", 1280, 1540)]),
}


def captions():
    return foley.captions(BANK, CUES)


def add_sounds(events, kit):
    foley.add_sounds(BANK, CUES, events, kit, part="monster")


def check():
    foley.check(BANK, SOURCE, CUES)


if __name__ == "__main__":
    foley.main(BANK, SOURCE, CUES)
