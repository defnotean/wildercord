"""Rusk's bell. All strokes are native inventory pixels. The lower lip
turns around a dark mouth on the same sloping axis as the enamel."""
from pixel_tools import Tile, GOLD as G, BLUE as B, RED as R, INK, WHITE


BELL = (
    '.................##.....#####...',
    '...............##tt#...#*ffee#..',
    '..............#pturt#.#fbddef#..',
    '....####......#ptrrss#fb#..#b*#.',
    '...#tutt##...#ptrfrrrre##...#bd#',
    '..#tfrsrtt##.#tfrrrfrpppp#..#fe#',
    '.#trrrfsrrrp#prpsssppruttp#.#be#',
    '#tpppppqsrrrrrsppsssptrsrpr#eea#',
    '.#####prfsssssrpppppprrrrpttea#.',
    '.....##prrfrfpppraadepppprrstr#.',
    '....#tttprrppssrbef*eedapprrtr#.',
    '...#tssrrrrssraad**fedcddpqrrp#.',
    '..#tsrrfsfsf#acd**eedcddcepqrp#.',
    '.#tsrfrrrrrpacffeeedcbdcdfpqp#..',
    '.#tfrppppp#afff311110deeefep#...',
    '#trpp#####ae124210e0111eecea#...',
    '#rp##....#efe332f111e2110eca#...',
    '#p#.....#a311c211ee1111210ca#...',
    '.#.....#a2dd2b21cfeec01112ca#...',
    '......#aefeee211102011ee110#....',
    '......#edcfeeeedee10f11ed0a#....',
    '.....#ddff*eeddcdeeff11fcda#....',
    '....#eeefefedccbdcddeeeec0a#....',
    '.....#baaaaaaaaabeefdcbaea#.....',
    '.....#deaaaaacddcca#abbdea#.....',
    '......#ddbbac**feca##aaee#......',
    '.......##dcbcefeecaa##a#ed#.....',
    '.........#ddbdefdcabbba#de#.....',
    '..........##dcccccabbbacc#......',
    '............##ddcbbcbcbdd#......',
    '..............####cdddcc#.......',
    '..................#####.........',
)


def draw():
    # Warm gold, cobalt, scarlet, specular white and the ink outline.
    palette = dict(zip('abcdef012345pqrstu*#', G+B+R+(WHITE,INK), strict=True))
    p = Tile()
    assert len(BELL) == 32
    for y, row in enumerate(BELL):
        assert len(row) == 32
        for x, cell in enumerate(row):
            if cell != '.':
                p.spot(palette[cell], x, y)
    return p.image


LANG={
    'item.wildercord.rusks_bell':"Rusk's Bell",
    'entity.wildercord.rusk':'Rusk',
}


def write(g):
    g.save(draw(), g.ASSETS / 'textures/item/rusks_bell.png')
    g.item_model('rusks_bell','rusks_bell')
    g.write_json(g.ASSETS / 'items/rusks_bell.json',{
        'model':{'type':'minecraft:model','model':'wildercord:item/rusks_bell'}
    })
