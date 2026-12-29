"""Thirty work costumes for the open windows of Oathhold.

All proportions, garments, hair and embroidery are built here in sixteenths.
Keep the hand and collar pivots in register with LampHands. Tools, loose
objects and the moving face are articulated by the renderer.
"""
from folk_art import Person, SWATCH, SKINS
from folk_city import A, F, K, E
from folk_window_cut import frame, move, Fit, MUSIC, TEA, INK, READER
from folk_palette import weave

# SillFolk.Job order. Two different patterns per craft. Each keeps four
# independent dye choices for complexion, hair, outer cloth, edge and iris.
ROLES = (
    ('copper', 'rouge', 'linen', 'linen', 1.22),
    ('coal', 'silk', 'rose', 'linen', .91),
    ('dust', 'bay', 'fern', 'linen', .96),
    ('bark', 'merlot', 'wine', 'linen', 1.235),
    ('honey', 'peacock', 'sedge', 'linen', .926),
    ('dust', 'lapis', 'gold', 'indigo', 1.02),
    ('raven', 'pine', 'sage', 'linen', 1.017),
    ('raven', 'grape', 'purple', 'lilac', 1.185),
    ('dust', 'orchid', 'purple', 'linen', .91),
    ('coal', 'lapis', 'blue', 'linen', .917),
    ('peaches', 'rouge', 'linen', 'linen', .91),
    ('coal', 'silk', 'rose', 'silk', .90),
    ('canary', 'sail', 'rouge', 'linen', 1.265),
    ('coal', 'bay', 'fern', 'linen', .974),
    ('raven', 'lapis', 'rouge', 'lapis', .926),
)
WOOL = {
    'rouge': '70192b 941c30 b92338 dd3c48 f17659',
    'linen': 'aa6344 d59560 e8b780 ffdda4 ffefca',
    'silk': '570e29 76102a a61537 c71b42 eb4562',
    'rose': '9d1030 c6183b e12747 fa4a65 ff8490',
    'bay': '173329 24492f 2c5d39 477741 72954e',
    'fern': '364927 577236 809b3a b6c743 e1d976',
    'bark': '1d1320 311f24 4c2c26 673b2c 8c5240',
    'merlot': '39131c 5a1e23 772528 903333 bd4f3d',
    'wine': '431626 782329 943338 b94741 e36452',
    'honey': '9e4620 c87427 e69338 f9b951 ffe18b',
    'peacock': '082432 0c3b41 0b5357 206b68 348886',
    'sedge': '09625f 017e6a 23a38c 61ceb1 95ebc3',
    'lapis': '101632 1c2852 2c4180 455ca1 7185bd',
    'pine': '132029 1c3232 37443b 4c6050 879169',
    'plum': '300f32 50143c 782255 9d326c c64d90',
    'purple': '4e215c 7f2686 9c38a6 c25ac8 e398e3',
    'lilac': '64356b 8d508b ad67a0 ce8ec1 e9b9de',
    'orchid': '2f1337 401940 5d245b 823d85 ae62ac',
    'sail': '121331 192147 233068 334582 5762a8',
    'saffron': 'a45125 da7920 f3a832 ffcd49 fff1a2',
    'polish': '712c24 914527 b95f32 e5883e f8bc66',
    'pearl': 'b88672 d9b193 f3d5b1 ffeac8 fff6e4',
    'claret': '310d21 590f21 840f30 a8133a ca2953',
    'swirl': '110c17 1c1220 271c27 332431 4e3943',
    'flax': 'a1765a c4966b e3b67a ffdcad fff0ce',
    'suede': '231925 3a2322 573428 77432e a96035',
    'saddle': '381e1b 6a3826 97502e c57646 eba862',
    'cocoa': '130f1b 292026 402c29 593f34 875e47',
    'shale': '231721 39303c 55414a 77606b a48274',
    'berryred': '42111d 76192a 9d2235 c93342 f05559',
    'breadcloth': '732915 9d3d16 c56228 e7843d ffa769',
    'dust': '967b72 b19a91 d4b6a2 f0d9c2 fff4df',
    'wash': 'a25b3e ba8258 dfab78 f7cf9d ffe8bc',
    'lock': '2c2021 4c3730 775333 aa7340 cd935c',
    'hairline': '0e0b15 17111a 1d1620 271b21 3a2828',
    'ruby': '570717 95122d c62440 f34b55 ff9980',
    'goldfoil': '8a410f c56c1c ffad29 ffd063 fff2aa',
    'seaweed': '20291b 344326 53622c 798933 abc951',
    'shamrock': '242819 3f5f30 628440 89ae43 b3cf56',
    'lap': '0f1a2b 1d263e 333b52 4b516c 777586',
    'canary': '8f451e b2682b e79f44 f4c165 f3dfa6',
    'pepper': '412123 7f332b a5442f cc6147 e89e6b',
    'shell': 'a9614a d99161 f2bb7d fbd098 ffe9bf',
    'falcon': '512019 a54c23 cc752e eca854 ffd47d',
    'stout': '170e18 241622 392729 553328 744932',
    'seaglass': '091924 0e272d 214149 43666b 85a18f',
    'marigold': '7d321d a45f1b d69128 f4bd45 ffe28a',
    'hazel': '200f15 3b2118 5a3521 78482c b57b47',
    'grape': '230f31 451947 662763 914284 cb69ae',
    'indianred': '4e1323 8e2028 b6282d dd4335 f7775d',
    'rind': '204324 396b39 53904c 84b263 d7de85',
    'peaches': '67291f a23d28 c55933 db7c41 f5a84d',
    'stamp': '311715 63171c 99241e c43026 f95c41',
}
RAMPS = {**SWATCH, **WOOL}


def dyes(keys):
    return tuple(RAMPS[x] for x in keys)


def tailor(index):
    job, girl = divmod(index, 2)
    locks, coat, trim, shirt, width = ROLES[job]
    if girl:
        width *= .952
    cloth = (coat, ('wine', 'bay', 'pine', 'merlot', 'peacock', 'lapis')[job%6],
             ('orchid', 'silk', 'pine', 'rouge', 'peacock', 'sail')[job%6], coat)
    lining = (trim, 'saffron', ('rose', 'linen', 'fern', 'lapis', 'sedge')[job%5], 'pearl')
    hair = (locks, 'bark', 'copper' if job%3 else 'honey', 'swirl')
    if job in (MUSIC, TEA, INK):
        hair = (locks, 'grey', 'swirl', 'silver')
    swatches = {
        'skin': (0, tuple(SKINS[n] for n in (3, 6, 5, 7))),
        K: (2, dyes(hair)), A: (4, dyes(cloth)), F: (6, dyes(lining)),
        E: (8, dyes(('bark', 'glass', 'jade', 'chestnut'))),
    }
    p = Person('sill_'+str(index), 3, K, A, shirt, 'indigo' if job%3 else 'belt',
               width=width, eye=E, smile=1, face=job*5+girl, bald=True,
               dyes={**WOOL, **{k: v[1][0] for k, v in swatches.items()}})
    p.swatches = swatches
    cut = Fit(job, girl)
    frame(p, cut)
    from folk_window_head import portrait
    from folk_window_caps import millinery
    from folk_window_tailor import torso, sleeves
    from folk_window_feet import shoes
    from folk_window_shop import workwear
    portrait(p, cut)
    millinery(p, cut)
    torso(p, cut)
    sleeves(p, cut)
    shoes(p, cut)
    if job < READER:
        workwear(p, cut)
    else:
        from folk_window_carry import outing
        outing(p, cut)
    move(p, cut)
    return p


def write(g):
    for index in range(len(ROLES)*2):
        p = tailor(index)
        weave(p.rig, p.swatches).write(g)
