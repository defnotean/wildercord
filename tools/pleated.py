"""The three folds at Eight Ladles. Opaque 32 pixel originals.
A flag and a sail, a bun with curling arms and a sleeping cat. The
shape of each fold tells June's father what he is about to taste.
"""
from pixel_tools import Tile, INK, WHITE, ramp

# Light falls across the dough from the left. Cool glaze on the far edge.
D = ramp('56192d 8c3826 b85f34 da8540 ffbc66 ffe1a3 fff2c8 fffff3')
F = ramp('53111f 832109 ba3b09 e56509 fa8b0a ffc41c ffee77 fffec4')
C = ramp('32071e 72031a a7091b d31812 f7380b ff6b1d ffa441 fff5af')
L = ramp('10231f 1d3e10 376609 699407 9cc815 d8f33b dcff96')
S = ramp('151830 0b3c61 036a8a 07a8ad 2ae2d3 a9fff0 edfffe')
P = ramp('690528 981332 da3055 ff5471 ff92ad ffc9bf fff5d2')


def leaf(p, x, y, u, v):
    # Folding tip, shadow under filling and broken vein.
    p.fill(L[1], x,y, x+4,y-3, u-3,y-4, u,y-1, u-4,v-2,
           u-9,v, x+8,v, x+3,y+1)
    p.fill(L[3], x,y, x+4,y-3, x+12,y-2, x+8,v-1, x+3,y+1)
    p.line(L[5], x+1,y, x+4,y-2, x+6,y-2)
    p.line(L[4], x+1,y, x+5,y+1, x+8,v-1, u-9,v-1, u-3,v-3)
    p.line(L[2], x+11,v-3, x+14,v-1, u-9,v-2, u-5,v-4, u-2,y-1)
    p.line(L[4], u-4,y-2, u-1,y-1)
    p.spot(L[6],x+2,y-1,x+8,v-1)


def billow(p, x, y, s):
    p.fill(S[0], x+3*s,y+4, x,y+3, x-s,y+1, x,y-1, x+2*s,y-2,
           x+4*s,y-1, x+5*s,y+1, x+8*s,y+2, x+6*s,y+4)
    p.fill(S[3], x+4*s,y+3, x,y+2, x,y, x+s,y-1, x+3*s,y-1,
           x+5*s,y+2, x+7*s,y+2, x+6*s,y+3)
    p.line(S[1], x+s,y+2, x+s,y+1, x+3*s,y+1, x+5*s,y+2, x+6*s,y+2)
    p.line(S[5], x,y+1, x+s,y-1, x+3*s,y-1, x+4*s,y)
    p.spot(S[4], x+s,y, x+2*s,y, x+3*s,y, x+6*s,y+3)
    p.spot(S[6], x+s,y-1, x+2*s,y-1)


def pennant():
    p = Tile()
    p.fill(L[1], 8,29, 11,25, 20,23, 20,27, 16,29)
    p.fill(L[3], 9,28, 12,25, 18,27, 16,29, 13,28)
    p.line(L[5], 9,28, 12,26, 17,28)
    billow(p, 2,22,1)
    billow(p, 28,22,-1)
    billow(p, 26,24,-1)
    billow(p, 22,25,-1)
    billow(p, 4,24,1)
    p.fill(L[1],7,29,10,25,21,25,17,29,14,30,11,29,9,29)
    p.fill(L[3],8,29,11,26,19,26,17,28,14,29,11,28)
    p.line(L[5],8,29,10,27,14,28,18,27)
    # Crescent of fried dough, crimped with a thumb.
    p.fill(F[0], 3,16, 9,17, 22,17, 28,15, 26,21,
           21,25, 18,26, 11,26, 6,23, 4,20)
    p.oval(F[1], 5,16,25,24)
    p.oval(F[3], 7,17,24,22)
    p.fill(F[4], 3,15, 6,17, 11,18, 18,18, 24,17, 27,15,
           25,20, 22,22, 20,24, 15,25, 10,24, 6,21)
    p.line(F[2], 5,17, 6,20, 9,22, 12,24, 18,24, 23,21, 26,18)
    for x,y,s in ((7,18,-1), (11,19,-1), (15,20,1), (19,19,1), (23,18,1)):
        p.fill(F[2], x,y, x-2,y+2, x-1,y+4, x+2,y+3)
        p.line(F[1], x-1,y+2, x,y, x+s,y+1)
        p.spot(F[0], x,y+1)
        p.line(F[4], x+1,y+2, x-1,y+4)
        p.spot(F[6], x-1,y+3)
    p.line(F[5], 4,15, 7,17, 11,18, 19,18, 24,16, 27,14)
    p.line(F[7], 4,15, 8,17, 12,18, 15,18)
    p.line(F[6], 12,18, 13,20, 15,19, 16,19, 17,20, 18,18, 20,17, 21,18, 24,16)
    for x,y,s in ((5,14,1),(26,13,-1)):
        p.oval(F[2], x-2,y-1,x+1,y+2)
        p.line(F[5],x-2,y+1,x-1,y-1,x+1,y-1,x+1,y+1,x,y+1)
        p.spot(F[7],x-1,y-1,x,y-1)
        p.spot(F[0],x,y)
    # Wind in the sail.
    p.fill(D[1], 14,3, 22,9, 24,12, 24,15, 18,15, 8,17)
    p.fill(D[5], 15,4, 21,9, 23,12, 23,14, 18,14, 9,16)
    p.fill(D[6], 15,5, 20,9, 23,13, 17,13, 10,16)
    p.fill(D[7], 15,5, 16,7, 15,10, 11,15)
    p.line(D[3], 17,7, 16,10, 13,14)
    p.line(D[4], 20,9, 19,11, 16,13)
    p.line(D[7], 18,8, 17,11, 15,13)
    p.line(S[5], 20,8, 22,10, 23,12)
    p.line(F[0], 8,17, 13,7, 14,2, w=2)
    p.line(F[5], 8,16, 12,8, 14,2)
    p.fill(C[1], 3,4, 7,4, 10,2, 14,2, 13,5, 10,5,
           8,7, 3,7, 6,6)
    p.fill(C[3], 4,4, 7,4, 10,2, 13,2, 13,4, 10,4, 8,6, 5,6, 7,5)
    p.line(C[4], 4,4, 7,5, 10,3, 13,3)
    p.line(P[4], 6,4, 10,2, 12,2)
    p.line(C[3],3,7,6,7,9,6)
    p.line(C[5],3,4,6,5,8,4)
    p.spot(C[4],4,7,7,6,8,5)
    # Give the two tips of the pennant a notch of clear sky.
    p.bar((0,0,0,0),3,6,5,6)
    p.line(F[3], 14,4, 15,1)
    p.spot(F[7], 14,1)
    p.line(D[6],7,17,9,17,12,18)
    p.spot(F[6],12,22,13,24,17,23,21,21,8,20,23,20)
    p.line(F[2],13,24,15,25,18,24)
    p.line(F[5],13,24,14,24)
    p.spot(F[1],5,15,26,14)
    p.spot(F[6],5,14,27,13)
    return p.finish()


def octopus():
    p = Tile()
    leaf(p,1,24,30,29)
    # Rear pair of arms, pale steamed undersides.
    for x,y,s in ((4,17,1),(27,18,-1)):
        p.oval(C[0],x-3,y-1,x+3,y+5)
        p.oval(D[3],x-2,y,x+2,y+4)
        p.line(D[5],x-2*s,y+1,x-s,y+3,x+s,y+4)
        p.oval(C[2],x-2,y-2,x+2,y+2)
        p.line(C[4],x-2*s,y+1,x-2*s,y,x-s,y-1,x+s,y-1,x+s,y)
        p.spot(C[6],x-s,y-1,x,y-1)
        p.line(C[0],x,y,x,y+1,x+2*s,y+2)
    p.oval(C[0],5,6,26,24)
    p.fill(C[1], 5,12,8,9,13,6,20,6,25,10,26,13,25,17,
           22,20,20,22,15,22,8,20,6,18)
    p.fill(C[2], 6,12,9,9,14,6,20,7,24,10,25,13,24,16,21,19,13,20,8,17)
    p.fill(C[3], 7,13,9,9,14,6,19,6,23,10,24,15,20,17,13,18,9,16)
    # Pleats fan out from the tight yellow knot.
    p.fill(C[4],8,12,10,9,15,6,17,6,20,9,22,13,17,12,15,16,10,14)
    p.fill(C[1],6,16,8,11,12,8,13,6,10,10)
    p.line(C[0],14,7,13,9,10,12)
    p.line(C[6],14,8,13,10,12,11)
    p.line(C[5],15,8,15,10,14,13)
    p.line(C[7],15,8,15,9)
    p.line(C[1],16,6,18,10,18,13)
    p.line(C[0],18,6,20,9,23,11,24,14)
    p.line(C[5],19,7,22,10,23,13)
    p.line(C[5],7,11,10,9,11,9)
    p.line(C[6],8,12,10,10)
    p.line(S[5],6,12,7,10,10,8)
    p.line(S[4],21,7,24,9,25,11)
    p.spot(WHITE,8,10,11,8,14,11)
    # Crimped knot.
    p.fill(C[0],10,6,11,4,13,4,15,3,18,3,21,5,19,8,17,7,15,8,13,7,11,8)
    p.fill(F[3],10,5,13,4,15,2,17,2,18,3,20,3,20,5,21,5,
           19,7,17,6,15,7,13,6,11,7,12,6)
    p.line(F[1],11,5,13,5,15,6,15,3)
    p.line(F[1],16,5,18,4,19,4)
    p.line(F[5],10,5,12,4,13,4,15,2,17,2)
    p.line(F[5],11,6,13,5,15,6,17,5,19,6,20,5)
    p.spot(F[7],11,4,13,5,15,6,16,2,18,3,19,3,20,5)
    # Two black sesame seeds and a tubular mouth.
    for x in (11,20):
        p.oval(C[1],x-2,13,x+1,17)
        p.oval(INK,x-2,13,x+1,16)
        p.spot(WHITE,x-1,13,x-1,14)
        p.spot(P[2],x,16)
    p.oval(C[0],13,15,18,20)
    p.oval(C[4],13,15,18,19)
    p.line(C[6],13,17,14,16,16,15,17,16)
    p.oval(C[1],14,16,17,18)
    p.spot(C[0],15,17,16,17)
    p.spot(C[7],14,16,17,18)
    # Hooked forearms. Draw one pointing up and one pointing down.
    p.oval(C[0],4,18,13,26)
    p.oval(C[2],5,18,12,25)
    p.oval(D[3],7,20,13,25)
    p.oval(D[5],7,21,12,24)
    p.fill(C[1],10,20,12,19,13,22,12,23,10,22,8,22)
    p.line(C[4],5,22,6,20,9,19,11,19,12,20)
    p.line(C[6],5,21,7,19,9,19)
    p.line(C[0],8,22,10,21,11,22,13,22)
    p.line(D[7],8,22,8,23,10,24)
    p.oval(C[0],16,18,26,26)
    p.oval(C[2],17,18,25,25)
    p.oval(D[4],17,20,24,25)
    p.oval(D[6],18,21,23,25)
    p.fill(C[2],17,19,18,18,21,20,23,21,22,23,19,23,17,22)
    p.line(C[4],18,19,19,21,21,22,22,21)
    p.line(C[0],19,19,20,21,22,21,21,20)
    p.line(C[4],21,19,23,19,25,21)
    p.spot(C[6],21,19,22,19,19,21)
    p.line(D[7],23,22,22,24,20,24)
    p.fill(C[0],12,22,14,19,16,20,18,22,16,25,17,26,17,27,16,28,
           13,28,11,26)
    p.fill(C[3],12,22,14,19,16,20,17,22,15,26,16,27,13,27,12,26)
    p.line(C[4],12,25,13,22,15,20)
    p.line(C[6],12,24,13,21,14,21)
    p.line(D[4],16,22,15,24,15,26,16,27)
    p.spot(D[6],16,23,16,26)
    p.line(C[0],14,20,16,20,18,19)
    p.line(C[5],14,19,16,19,17,18)
    p.spot(C[2],13,18,18,17,19,16)
    p.spot(C[6],6,20,10,19,16,21,24,21)
    p.spot(C[4],7,20,14,22,22,20)
    p.line(C[0],23,20,22,20,21,21,19,20)
    p.line(C[6],22,19,23,19,24,20)
    p.line(S[5],22,8,24,9,25,11)
    return p.finish()


def dozy():
    p = Tile()
    leaf(p,1,23,30,27)
    # A pinch at the back of the bun forms the crimp.
    p.oval(D[0],6,8,28,24)
    p.fill(D[3],6,14,10,8,14,7,16,5,18,7,20,6,21,8,25,10,
           28,14,28,18,25,22,18,23)
    p.fill(D[5],7,12,11,8,15,7,16,5,18,7,20,6,21,8,25,10,
           27,14,27,18,23,21,15,19)
    p.fill(D[6],8,12,12,8,15,8,16,6,18,8,21,8,24,10,26,14,22,12,18,13)
    p.line(D[4],10,12,14,9,16,8,17,12)
    p.line(D[3],16,6,17,8,21,10,23,14)
    p.line(D[2],21,9,24,10,26,13)
    p.line(D[7],10,9,13,8,15,8)
    p.line(D[7],18,7,20,8,24,9)
    p.spot(S[5],12,7,16,5,20,6,25,10)
    # Dark stripes on the curled tail.
    p.fill(D[0],16,23,20,20,22,16,23,14,25,13,27,14,28,17,26,22,21,24,19,25)
    p.fill(F[3],18,23,21,20,23,16,24,14,26,14,27,16,26,20,24,22,21,23)
    p.line(D[5],23,17,24,15,26,14,27,16)
    p.line(D[1],23,17,25,17,27,19)
    p.line(D[4],22,18,24,18,26,20)
    p.line(F[1],21,19,23,20,24,22)
    p.line(D[5],21,20,22,21,23,22)
    # Face and ear.
    p.oval(D[0],2,10,21,23)
    p.fill(D[1],4,14,5,10,8,7,12,11,15,12,20,9,21,11,20,16,17,19)
    p.fill(D[5],5,13,6,10,8,8,12,12)
    p.fill(P[3],6,13,7,10,8,9,10,12)
    p.line(P[2],8,9,9,11)
    p.oval(D[4],2,11,20,22)
    p.oval(D[5],2,11,20,21)
    p.oval(D[6],3,11,19,20)
    p.oval(D[7],6,12,14,16)
    p.fill(D[2],13,11,16,12,19,10,20,10,20,15,19,17,16,16,14,14)
    p.fill(F[3],13,11,16,12,18,11,20,15,19,16,16,15,14,13)
    p.fill(D[0],16,12,20,9,20,15)
    p.fill(P[3],17,12,19,11,19,13)
    p.spot(D[2],14,12,15,13,17,15,18,15)
    p.spot(D[7],5,11,6,10,7,9,8,8,16,11,17,10)
    p.line(S[5],3,14,5,12)
    p.line(INK,5,15,6,14,7,14,8,15)
    p.line(INK,12,16,13,15,15,15,16,16)
    p.line(D[0],8,17,9,18,10,17,11,18,12,18,13,17)
    p.line(D[0],10,16,10,17)
    p.spot(D[1],9,16)
    p.line(D[1],3,15,4,16)
    p.line(D[1],3,17,5,17)
    p.line(D[1],3,19,5,18)
    p.line(D[1],16,17,18,17)
    p.line(D[1],16,18,18,19)
    p.line(D[1],15,19,16,20)
    p.spot(P[4],6,16,7,16,14,17,15,17)
    # Keep both triangular ears in silhouette.
    p.line(D[0],5,10,8,7,11,10)
    p.line(D[7],5,12,6,10,8,8,10,10)
    p.line(P[3],7,10,8,9,9,10)
    p.line(P[2],7,11,9,10)
    p.line(D[0],13,10,15,11,19,9,20,10,20,13)
    p.line(D[3],16,12,19,10)
    p.line(P[4],17,12,18,11,19,11)
    p.line(D[1],20,18,22,15,24,13,26,13)
    p.spot(D[5],4,16,4,18,16,17,16,19)
    p.line(D[2],4,19,7,19,9,20,11,20,13,20,15,22)
    # Little paws with three toes each.
    for x,y in ((6,21),(12,22)):
        p.oval(D[1],x-3,y-2,x+3,y+2)
        p.oval(D[4],x-2,y-2,x+2,y+2)
        p.oval(D[6],x-2,y-2,x+2,y+1)
        p.line(D[7],x-2,y-1,x-1,y-2,x+1,y-2)
        p.spot(D[2],x-1,y+1,x-1,y+2,x+1,y+1)
    # Pink spiral of fish cake.
    p.oval(D[0],16,21,23,26)
    p.oval(D[5],16,21,22,26)
    p.oval(D[7],16,21,22,25)
    p.line(P[3],20,21,18,21,17,22,17,24,18,25,20,25,21,24,21,23,20,22,19,22,19,23)
    p.line(P[4],20,21,21,22)
    p.spot(P[2],18,21,17,23,20,25,19,23)
    p.spot(D[0],16,22,16,25)
    p.spot(D[7],18,24,20,23,18,22)
    p.line(D[1],9,21,9,22)
    p.spot(D[4],5,19,7,19,11,20,13,20)
    return p.finish()


BUNS = {
    'red_sail_dumpling': ('Red Sail Dumpling', pennant, "Dolphin's Grace for 75 seconds"),
    'eight_arm_dumpling': ('Eight Arm Dumpling', octopus, 'Fire Resistance for 90 seconds'),
    'other_boot_dumpling': ('Other Boot Dumpling', dozy, 'Slow Falling for 45 seconds'),
}


def write(g, lang):
    for item, (title, draw, benefit) in BUNS.items():
        lang['item.wildercord.'+item] = title
        lang['tooltip.wildercord.'+item] = benefit
        g.save(draw(), g.ASSETS / f'textures/item/{item}.png')
        g.item_model(item, item)
        g.write_json(g.ASSETS / f'items/{item}.json',
                     {'model': {'type': 'minecraft:model', 'model': f'wildercord:item/{item}'}})
    lang['tooltip.wildercord.eight_ladles'] = 'Eight Ladles   ·   Pressed by hand'
