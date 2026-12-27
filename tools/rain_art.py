"""The Pocket Monsoon. Separate folds taper to three points along
the gilt edge of the tail. A tiny bell hangs from the short fin.
All measurements are inventory pixels.
"""
from pixel_tools import Tile, INK, WHITE, GOLD as G, ramp

P=ramp('5e3040 a76345 cd8b59 ebb37d ffe1ab fff7df')
C=ramp('322f65 004b82 0086b5 08ccdd 63f6f5 e2ffff')
A=ramp('180a3f 13174a 1b2895 2154dd 579dff a8e0ff')
R=ramp('570b23 95151c d7260c fb3b0d ff6236 ffa65b')


def silver_fins(p):
    # Three different folds. Keep the upper pennant tall, split
    # out a narrow space below it and swing the lower tip back.
    p.fill(R[0],19,13,21,10,21,7,23,5,27,4,28,3,27,1,
           29,2,29,5,27,8,27,10,24,10,21,14)
    p.fill(R[2],21,11,22,7,24,5,27,5,28,4,28,5,25,8,25,9,23,9)
    p.fill(R[3],22,9,22,7,24,5,26,5,24,6)
    p.line(G[3],20,12,21,10,21,7,23,5,27,4,28,3,27,1,29,2,29,5,27,7)
    p.line(G[5],21,8,22,6,24,5,26,4)
    p.spot(WHITE,23,5,28,2)
    p.line(R[4],23,8,24,7,26,6)
    p.fill(R[1],19,12,22,10,25,8,28,8,29,9,30,7,30,10,28,12,24,12,22,13,19,13)
    p.line(R[3],21,12,24,10,27,9,29,10)
    p.line(R[4],24,10,26,10)
    p.line(G[4],21,11,25,8,27,8,29,9,30,7,30,10,28,12,25,12)
    p.line(G[5],23,9,25,8,26,8)
    p.spot(WHITE,25,8,30,8)
    p.fill(R[0],19,12,23,11,25,11,28,14,29,14,30,13,29,15,27,16,24,16,21,13,19,13)
    p.line(R[2],21,12,25,12,26,14,28,15,24,15,22,13)
    p.line(R[4],21,12,24,12,27,14)
    p.line(G[3],20,12,23,11,25,11,28,14,29,14,30,13,29,15,27,16,24,16,21,13,19,13)
    p.line(G[5],22,11,25,11,26,12)
    p.line(R[1],19,11,20,12,20,14)
    # Curl of cloud.
    p.fill(C[1],8,21,11,21,13,23,17,21,19,19,21,19,23,18,23,17,22,17,22,18,20,18,20,17,22,16,
           23,16,24,17,24,18,22,20,22,21,20,20,18,21,17,24,15,25,12,25,11,24,10,24,9,23)
    p.line(C[3],10,22,11,24,13,24,14,23,16,23,19,20,22,19,23,18,23,17,22,17,21,18)
    p.line(C[4],20,18,20,17,22,16,23,16,24,17,24,18,22,20)
    p.spot(C[5],20,17,22,16,22,20,17,24)
    p.line(C[3],11,24,14,25,16,25,18,23,19,21,21,20,22,21)
    p.line(C[4],12,24,15,25,17,24)


def bail(p):
    # Brass grip, with indigo bindings.
    p.line(G[1],9,12,8,10,8,8,9,6,12,3,15,2,17,2,19,3,20,5,20,7,18,10,w=3)
    p.line(G[3],8,11,7,9,8,6,10,4,14,2,17,2,19,3,20,5,20,7,18,10,w=2)
    p.line(G[4],8,10,7,9,8,6,10,4,14,2,17,2,19,3,20,5,20,7,18,10)
    p.line(G[5],8,7,9,5,12,3)
    p.spot(WHITE,9,5,10,4,12,3,19,3)
    p.line(G[2],9,10,9,8,10,6,13,3)
    p.fill(A[0],13,1,16,1,17,2,16,4,14,4,13,3)
    p.bar(A[2],13,1,16,3)
    for u in (13,15):
        p.line(A[4],u,1,u+1,2)
        p.line(A[1],u,2,u,3)
    p.spot(A[5],13,1,15,1)
    p.spot(A[0],17,3,14,4)


def enamel(p):
    # Flat underside with a warm reflected light.
    p.fill(P[1],5,17,7,14,9,12,16,10,19,10,21,11,21,13,19,17,16,21,13,23,9,23,6,21)
    p.fill(P[3],5,17,7,14,10,12,16,10,18,10,21,11,20,14,18,17,15,21,12,22,9,22,6,20)
    p.fill(P[4],5,17,7,14,10,12,16,10,19,11,19,13,17,16,15,20,12,21,8,21,6,19)
    p.fill(P[5],5,17,7,14,10,12,14,12,15,14,14,17,10,19,7,19,6,18)
    # Tail socket and enamelled scales.
    p.line(G[2],19,11,20,12,20,14,19,15,19,16)
    p.line(G[3],17,12,19,14,19,16)
    p.line(G[5],18,13,19,14)
    p.line(G[2],16,14,17,13,18,14,18,16)
    p.line(P[5],15,14,16,15,16,17)
    p.fill(R[2],12,12,15,11,17,11,19,12,19,13,18,13,17,12,17,13,15,14,15,16,14,15,13,14,12,14)
    p.line(R[3],12,12,14,12,15,13,15,14)
    p.line(R[4],13,12,14,12)
    p.spot(R[5],15,13,17,11)
    p.line(P[5],13,11,15,12,16,13)
    p.line(R[1],13,14,14,14,15,15)
    p.line(R[3],13,13,14,13,15,14)
    p.line(P[5],10,13,11,12,12,13)
    # Vermilion spot above the eye.
    p.fill(R[2],6,16,8,14,9,14,9,15,8,16)
    p.spot(R[3],7,15,8,15,9,14)
    p.spot(R[5],8,14)
    p.line(WHITE,6,17,8,17,10,15,11,14)
    p.oval(G[1],9,15,13,19)
    p.oval(G[4],10,16,13,19)
    p.oval(INK,9,15,12,18)
    p.spot(A[1],11,17,10,18)
    p.spot(WHITE,10,16)
    p.spot(G[5],12,19,13,17)
    p.line(G[2],8,20,9,19,11,21,12,21,13,20)
    p.spot(G[5],9,19,13,20)
    # The opening underneath the handle.
    p.line(G[1],9,12,12,11,16,10,18,10,w=3)
    p.line(G[4],9,12,11,10,16,9,18,10)
    p.line(INK,11,11,13,10,16,10)
    p.line(G[5],10,12,14,11,17,11)
    p.oval(G[2],7,10,10,13)
    p.oval(G[2],16,9,18,11)
    p.line(G[5],7,12,8,11,9,11)
    p.line(G[5],16,10,17,9,18,9)
    p.spot(G[1],9,12,17,10)
    p.spot(WHITE,8,11,16,10,12,12)


def spout(p):
    # Bulged fin and the clapper that makes the drops.
    p.fill(G[2],13,18,16,16,18,16,19,17,18,18,19,19,18,20,16,20)
    p.fill(R[1],14,18,16,17,18,17,17,18,18,19,17,20,15,19)
    p.line(R[3],15,18,17,17,18,17)
    p.line(R[4],15,18,17,19,18,19)
    p.line(G[5],14,17,16,16,18,16)
    p.line(G[3],13,18,16,20,18,20)
    p.spot(WHITE,17,16)
    p.spot(G[0],16,20)
    p.oval(G[1],14,21,17,24)
    p.bar(G[3],15,21,16,23)
    p.line(G[4],14,22,17,22)
    p.spot(WHITE,15,21,14,22)
    p.spot(INK,16,23,16,24)
    p.spot(G[5],15,23,16,20)
    p.line(C[4],12,24,12,23,13,22,14,22)
    p.spot(C[5],13,22)
    # Looking into an elliptical nozzle. The two edges have
    # different thicknesses because the spout points left.
    p.fill(G[1],2,19,6,17,7,17,8,18,8,20,5,23)
    p.fill(G[3],2,19,6,17,7,18,7,19,5,21)
    p.line(G[5],3,19,6,18,7,18)
    p.line(G[4],5,22,8,20)
    p.line(G[2],6,17,8,19)
    p.fill(G[2],2,18,4,18,6,20,6,22,5,23,3,23,2,21)
    p.fill(G[0],2,19,4,19,5,21,5,22,3,22,2,21)
    p.line(G[5],2,19,3,18,4,18,5,19,6,21)
    p.line(G[4],6,21,5,23,4,23)
    p.spot(WHITE,4,18,6,18)
    p.line(G[1],3,21,4,22)
    # Drops. Each has its own white sheen and dark meniscus.
    p.line(C[3],3,21,1,22,1,23,2,23)
    p.spot(WHITE,1,22)
    p.fill(C[2],4,23,4,25,3,26,3,25)
    p.spot(C[4],4,25,3,26)
    p.spot(WHITE,3,25)
    p.fill(C[2],2,26,1,28,1,29,2,30,3,30,4,29,3,28,3,27)
    p.fill(C[3],2,27,1,29,3,29,3,28)
    p.spot(C[4],1,29,3,30,4,29)
    p.spot(WHITE,2,28)


def monsoon():
    p=Tile()
    silver_fins(p)
    bail(p)
    enamel(p)
    spout(p)
    # Distinguish each piece of enamel with a darker edge. Keep the
    # gap to the right of the brass handle and both forks of the tail.
    clear=(0,0,0,0)
    p.spot(clear,21,6,21,7,21,8,21,9,22,6,27,7,28,7,29,7,28,12,27,12,26,12)
    p.spot(G[3],22,7,22,8,21,10)
    p.line(G[4],26,6,28,5)
    p.line(R[1],22,10,23,9,24,9)
    p.line(R[0],24,11,25,11,26,11)
    p.line(R[3],25,9,27,9,28,10)
    p.spot(G[3],27,11,28,11)
    p.line(R[2],24,14,26,15,27,15,29,14)
    p.line(R[4],23,13,25,14)
    p.line(G[4],23,11,24,11,26,13,28,14)
    p.spot(WHITE,26,8,23,11)
    # Round white cheek and a single pinpoint in the iris.
    p.line(P[5],9,15,11,14,12,14,13,15)
    p.line(P[5],8,17,9,16,10,15,12,15)
    p.line(WHITE,8,16,9,15)
    p.line(R[2],6,16,7,15,8,15)
    p.line(R[3],7,15,8,14,9,14)
    p.line(P[4],8,18,9,19,10,20,11,20,12,20,14,18)
    p.oval(G[1],9,15,13,19)
    p.oval(G[4],10,16,13,19)
    p.oval(INK,9,15,12,18)
    p.spot(WHITE,10,16)
    p.spot(A[1],11,17,10,18)
    p.spot(WHITE,9,15)
    p.spot(G[2],28,15,29,14,30,13)
    p.spot(G[5],12,19,13,17)
    # Fold the near fin over the flank. A white ring at the base
    # separates the bell from the cloud and the fin above.
    p.line(G[0],15,20,16,21,17,21)
    p.line(R[0],14,19,17,20,18,19)
    p.line(R[2],15,18,17,19)
    p.line(G[5],14,17,17,16,18,16)
    p.line(G[2],15,20,16,20)
    p.bar(G[0],15,21,17,24)
    p.bar(G[3],15,22,17,23)
    p.line(G[5],15,22,16,22)
    p.spot(WHITE,15,22)
    p.spot(INK,16,23)
    p.spot(G[1],14,23,18,23)
    p.spot(G[4],16,21,15,24,17,24)
    p.line(C[2],10,23,10,24,12,25)
    p.line(C[3],11,24,13,25)
    p.line(C[4],12,24,12,23,13,22,14,22)
    p.spot(C[5],13,22,23,17,21,18)
    p.spot(WHITE,1,23,3,25,3,29)
    p.spot(C[3],3,21,1,29,4,25)
    p.spot(G[1],1,20,2,21,6,22)
    p.line(G[4],1,20,2,19,3,18,4,18)
    p.line(G[5],4,18,6,20,6,21)
    p.spot(WHITE,3,18,6,20)
    p.line(G[0],1,21,3,23,5,23)
    p.line(G[3],2,22,4,23)
    p.line(G[5],6,22,5,23)
    p.line(G[1],2,21,2,20,3,19)
    p.line(C[3],2,22,3,21)
    p.spot(WHITE,1,23)
    return p.finish()


LANG={
    'item.wildercord.pocket_monsoon':'Pocket Monsoon',
    'item.wildercord.pocket_monsoon.desc':'Water the rows and coax young crops into leaf.',
    'item.wildercord.pocket_monsoon.wind':'Use in open air to ride a little rainfish.',
    'item.wildercord.pocket_monsoon.dive':'Dive to build speed and climb to spend it.',
    'entity.wildercord.rainfish':'Rainfish',
}


def write(g):
    key='pocket_monsoon'
    g.save(monsoon(),g.ASSETS / ('textures/item/'+key+'.png'))
    g.item_model(key,key)
    g.write_json(g.ASSETS / ('items/'+key+'.json'),{
        'model':{'type':'minecraft:model','model':'wildercord:item/'+key}
    })
