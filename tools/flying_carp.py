"""Sun Carp and River Carp. Native 32 by 32 palette drawings.
The fish keep their different silhouettes at 16 pixels, one banking
over the reel and the other going straight across the slot."""
from pixel_tools import (Tile, WHITE, INK, GOLD as G, WOOD as W, RED as R,
                         BONE as L, BLUE as B, FLAME as F, AZURE as A, ramp)

SILK=ramp('571227 961827 c2432f f19162 f5d190 fff4c7')
REEL=ramp('130e29 241c48 373676 4d59ac 7896e3 cbdbfe')
KNOT=ramp('501023 b81124 ec3137 ff7427 ffad31 ffed9d')


def spool(p,red):
    m=W if red else REEL
    y=0 if red else 1
    p.fill(m[0],6,26+y,8,25+y,10,29+y,10,30,8,30)
    p.line(m[3],7,26+y,9,29+y)
    p.spot(G[3],8,29+y,9,29+y)
    p.oval(m[0],7,22+y,11,27+y)
    p.oval(m[2],7,22+y,10,26+y)
    p.line(m[4],8,22+y,9,22+y,10,23+y)
    p.bar(G[1],4,23+y,9,26+y)
    for x in (6,7,8,9):
        p.line(G[x%2+2],x,23+y,x,25+y)
        p.spot(G[4+x%2],x,23+y)
    p.spot(WHITE,8,23+y)
    p.oval(m[0],2,22+y,6,27+y)
    p.oval(m[3],2,22+y,6,26+y)
    p.oval(m[1],2,23+y,5,26+y)
    p.spot(m[5],4,22+y,5,22+y)
    jewel=R if red else G
    p.bar(jewel[2],3,24+y,4,25+y)
    p.spot(WHITE,3,24+y)
    p.spot(jewel[4],4,24+y,3,25+y)
    p.spot(G[3],2,24+y,4,23+y,5,25+y)


def eye(p,x,y):
    # A dark red border, gold bezel and a point of reflected light.
    shades={'a':G[0],'b':INK,'s':REEL[1],'c':G[2],'d':G[4],'e':G[5],'w':WHITE}
    for j, row in enumerate((".adda.","aewbwa","adbbwa","acswwa",".acca.")):
        for i, cell in enumerate(row):
            if cell!='.':
                p.spot(shades[cell],x+i-2,y+j-2)


def scale(p,x,y,red):
    r=R if red else B
    p.oval(r[0],x-2,y-2,x+2,y+3)
    p.oval(G[3],x-2,y-2,x+2,y+2)
    p.oval(SILK[4] if red else A[3],x-2,y-2,x+1,y+1)
    if red:
        p.bar(L[5],x-1,y-2,x,y)
        p.spot(WHITE,x,y-2,x+1,y-1)
        p.spot(SILK[3],x-2,y,x-1,y+1)
        p.spot(G[5],x+1,y+1)
    else:
        p.line(A[5],x-2,y,x-1,y-1,x,y,x+1,y-1)
        p.spot(A[2],x,y+1,x-1,y+1)
        p.spot(A[4],x+1,y-2,x-1,y-2)


def sun():
    p=Tile()
    p.line(G[3],2,11,2,15,4,18,7,21,7,23)
    p.spot(G[5],2,14,4,18,6,20)
    spool(p,True)
    for n in (0,3):
        p.line(G[2],10+n,7+n,14+n,7+n,17+n,9+n)
        p.line(G[5],9+n,6+n,15+n,6+n,18+n,8+n)
    p.line(G[5],10,6,13,4,17,4,19,6,17,5,15,6,13,8)
    p.line(G[3],15,7,17,8,19,11)
    p.glint(G,13,4,1)
    p.line(G[4],7,12,7,16,8,18,10,19,10,17,12,16)
    p.line(G[2],8,14,9,17,10,18)
    p.line(G[4],13,15,13,18,16,20,17,18,19,18,17,16)
    p.line(G[3],14,16,15,18,16,19)

    # Broad red and vermilion folds with two loose gold ends.
    p.fill(R[1],16,14,21,13,24,11,27,11,29,13,29,16,27,14,25,15,23,17,20,17,
           24,20,28,20,30,23,30,25,26,22,20,23,18,20,19,24,17,22,17,19,18,16)
    p.fill(R[3],18,14,24,11,27,11,29,14,26,13,23,14)
    p.line(F[3],20,15,23,16,26,14)
    p.line(G[4],20,14,25,12,27,13,29,17,30,18)
    p.line(G[5],22,13,25,12)
    p.fill(R[3],19,15,22,17,24,20,28,20,30,23,26,22,23,22,20,19)
    p.line(F[3],20,17,23,21,28,22,30,24)
    p.line(G[4],25,22,28,23,29,25,28,27,w=2)
    p.spot(G[5],26,22,28,23,29,24)
    p.line(R[3],18,18,18,21,19,23,22,24)
    p.line(G[3],18,17,20,22,22,24,25,24,27,26,26,28,28,29)
    p.line(R[2],18,18,18,20,19,22)
    p.line(G[4],20,22,21,24,23,25,25,25,26,26)
    p.line(G[4],26,27,26,28,27,29,29,29)
    p.line(G[4],20,22,21,24,25,24)
    p.line(G[5],21,23,23,24)

    p.fill(R[0],3,11,5,3,9,4,14,7,19,11,20,14,18,17,13,17,8,14)
    p.fill(R[2],4,10,5,3,10,5,16,9,19,12,19,15,14,16,9,14)
    p.fill(R[3],5,3,10,5,15,7,18,10,19,13,14,12,11,10,7,11,5,10)
    p.line(F[3],5,3,9,4,14,7,17,10)
    p.line(F[4],7,4,9,5,11,5)
    p.spot(F[5],8,4)
    for x,y in ((17,13),(14,14),(15,11),(11,13),(13,10)):
        scale(p,x,y,True)
    p.fill(R[3],6,4,11,6,12,8,10,10,6,10)
    p.line(R[2],4,9,7,10,8,11)
    p.fill(R[2],5,4,8,5,12,7,12,9,9,12,5,10)
    p.fill(R[3],6,4,10,5,13,8,10,10,6,9)
    p.line(F[3],7,4,11,6,13,8)
    p.spot(F[4],8,4,9,5,11,6)
    eye(p,9,8)
    p.line(F[1],7,12,10,12,12,10)
    p.line(L[5],8,13,10,13,12,11)
    p.fill(L[3],1,7,4,3,5,2,6,2,7,5,6,8,4,11,2,11,1,10)
    p.fill(L[5],1,7,4,3,5,2,6,2,6,6,3,10,1,10)
    p.fill(R[0],2,7,4,4,5,4,5,6,3,9,2,9)
    p.line(R[1],2,9,4,7)
    p.spot(R[2],2,8,3,8)
    p.line(WHITE,2,5,4,2,5,2)
    p.line(L[4],2,10,4,10,6,7)
    p.spot(G[3],1,12,3,12,2,11)
    p.spot(G[5],2,12)
    return p.finish()


def river():
    p=Tile()
    p.line(G[3],3,17,4,20,8,22,8,24)
    p.spot(G[5],4,20,6,21)
    spool(p,False)
    p.line(G[3],6,11,10,10,13,7,16,7,19,9,15,8,13,11)
    p.line(G[5],8,10,12,7,16,7,18,8)
    p.line(G[3],15,12,18,10,20,11)
    p.line(G[2],9,17,12,21,15,22,15,19,11,17)
    p.line(G[4],10,18,12,20,15,22)
    p.line(G[5],11,17,12,20)
    p.line(G[4],15,17,18,19,20,19,22,17,18,16)
    p.line(G[2],17,17,18,18,20,19)
    p.line(G[3],21,12,20,6,22,4,24,4,27,5,29,2,30,2,w=2)
    p.line(G[5],20,8,21,5,23,4,26,4)
    p.line(G[4],21,13,26,10,28,11,30,9)
    p.line(G[5],25,11,26,10,27,10)
    p.line(G[4],23,11,25,10,28,11,30,9)

    p.fill(B[1],18,13,21,10,23,6,26,5,28,5,30,3,30,6,27,7,25,11,23,13,
           27,14,30,13,30,15,28,17,25,17,22,15,19,15)
    p.fill(B[3],20,12,23,8,27,6,25,10,23,12)
    p.line(A[4],21,12,24,7,28,6)
    p.fill(A[5],20,11,23,6,26,5,28,5,30,3,30,6,26,7,24,6)
    p.line(B[4],22,10,25,7,28,6)
    p.fill(B[3],20,14,23,13,27,14,30,13,27,16,24,15)
    p.line(B[4],23,14,26,15,28,15,30,13,w=2)
    p.line(A[5],25,14,27,14,30,13)
    p.line(A[5],24,16,27,17,29,16,30,14)

    p.fill(B[0],3,10,9,10,17,11,21,13,21,15,18,18,10,20,4,18)
    p.fill(B[1],3,10,12,11,19,12,21,14,18,17,12,19,6,18)
    p.fill(B[2],3,10,10,10,18,11,21,13,16,16,11,17,4,15)
    p.line(B[3],4,10,10,11,17,11)
    p.line(B[4],4,10,8,10)
    p.line(A[3],5,17,7,16,9,18,12,18)
    p.line(A[5],6,16,8,16,10,18,12,18)
    for x,y in ((18,14),(15,16),(15,13),(12,16),(12,12)):
        scale(p,x,y,False)
    p.line(B[2],5,11,8,11,11,12)
    p.fill(B[2],5,10,8,11,11,11,11,15,9,16,5,15)
    p.line(B[4],5,10,8,11,10,11)
    eye(p,8,13)
    p.fill(L[3],1,13,2,10,4,9,5,10,5,14,4,17,3,18,1,17)
    p.fill(L[5],1,13,2,10,4,9,5,10,4,15,3,17,1,17)
    p.fill(B[0],2,13,3,11,3,15,2,16)
    p.line(B[1],2,15,3,13)
    p.spot(B[2],2,16)
    p.spot(WHITE,2,10,3,9,4,9,4,10)
    p.spot(G[4],2,18,3,18,4,18)
    p.spot(G[5],3,17,3,19)
    p.glint(G,11,9,1)
    return p.finish()


LANG={
    'item.wildercord.sun_carp':'Sun Carp',
    'item.wildercord.river_carp':'River Carp',
    'item.wildercord.sun_carp.wind':'Pull to climb. The line eases your descent.',
    'item.wildercord.river_carp.wind':'Pull to sail forward. The line eases your descent.',
    'item.wildercord.carp.reel':'24 seconds between gusts. Visit Nim to swap sails.',
}


def write(g):
    for key,draw in (('sun_carp',sun),('river_carp',river)):
        g.save(draw(),g.ASSETS / ('textures/item/'+key+'.png'))
        g.item_model(key,key)
        g.write_json(g.ASSETS / ('items/'+key+'.json'),{
            'model':{'type':'minecraft:model','model':'wildercord:item/'+key}
        })
