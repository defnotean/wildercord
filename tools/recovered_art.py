"""Treasures in the courier's satchel. Drawn by hand in the 32px grid."""
from math import cos, sin, pi
from pixel_tools import (
    Tile, WHITE, INK, CLEAR, GOLD, BLUE, AZURE, ICE, VIOLET, WOOD, MOSS,
    BONE, STEEL, EBONY, FLAME, ROSE, JADE, COPPER, RED, ramp,
)

ORDER = (
    'torc lantern spool antlers flute collar bell key '
    'skiff divider forks bellows ledger cup quill rods '
    'eclipse canteen gauntlet mask shield horn paw whorl '
    'porcelain mitt fan crescent boot satchel fireflies milepost '
    'ember rime thunder gale stone verdant hollow starlit '
    'hourglass crimson tide iron dune echo dawn venom '
).split()
GLASS = ramp('10263e 215260 347c83 59b4b1 a5f2d1 f6ffe4')
SUN = ramp('4a1707 974615 c4762c deaa57 f6d58c fff2c8')
INKSTONE = ramp('0d0e23 1d2032 42354b 675268 c79796 fbe5cf')


def path(p, mat, *xy, w=2):
    p.line(mat[0],*xy,w=w+2)
    p.line(mat[2],*xy,w=w)
    p.line(mat[4],*(q-(i%2) for i,q in enumerate(xy)))


def ribbon(p, mat, *xy):
    p.fill(mat[1],*xy)
    p.line(mat[3],*xy)
    p.line(mat[5],*xy[:6])


def loop(p,mat,x,y,r):
    p.rim(mat[0],x-r,y-r,x+r,y+r,w=3)
    p.rim(mat[3],x-r,y-r,x+r,y+r,w=2)
    p.line(mat[5],x-r,y-1,x-1,y-r,x+1,y-r)


def flower(p,x,y,mat=ROSE):
    for u,v in [(-2,0),(2,0),(0,-2),(1,2),(-1,2)]:
        p.oval(mat[3],x+u-1,y+v-1,x+u+1,y+v+1)
        p.spot(mat[5],x+u,y+v-1)
    p.dot(GOLD,x,y,1)


def guards(p,key):
    if key=='torc':
        for s in (-1,1):
            def u(x):
                return x if s<0 else 31-x
            curve=(u(13),4,u(7),6,u(4),10,u(3),15,u(5),20,u(10),24,u(15),25)
            p.line(JADE[0],*curve,w=5)
            p.line(JADE[2],*curve,w=3)
            p.line(JADE[4],u(13),3,u(7),5,u(3),10,u(2),14)
            p.line(JADE[3],u(5),13,u(6),18,u(10),22)
            for x,y in [(5,8),(4,13),(5,18),(8,22),(12,24)]:
                p.line(JADE[1],u(x-2),y+1,u(x),y-1,u(x+1),y-1)
                p.spot(JADE[4],u(x-2),y,u(x),y-2)
            p.fill(GOLD[3],u(6),19,u(10),14,u(9),20)
            p.line(GOLD[5],u(6),18,u(10),14)
        p.fill(JADE[1],11,23,13,20,19,20,22,23,21,26,17,28,11,27)
        p.line(JADE[4],11,22,14,20,18,20,21,22)
        p.line(JADE[3],11,25,16,26,20,25)
        p.dot(MOSS,15,23,2)
        p.line(JADE[3],17,21,20,22,20,24,18,26)
        p.line(JADE[5],11,23,14,21,17,21)
        p.spot(INK,12,23)
        p.line(RED[3],11,24,9,25,8,24)
        p.spot(RED[4],8,26)
    elif key=='lantern':
        path(p,WOOD,3,29,5,19,3,13,7,7,12,3,20,2,23,5,22,8,19,8,w=3)
        loop(p,GOLD,18,8,3)
        p.fill(GOLD[0],8,14,15,9,21,9,28,14,28,25,21,29,14,29,8,25)
        p.fill(FLAME[2],9,15,27,15,27,24,22,27,13,27,9,24)
        p.bar(GOLD[2],14,16,22,26)
        p.fill(FLAME[4],14,24,15,21,18,19,19,16,21,20,20,24,16,26)
        p.line(WHITE,16,24,17,22,19,21,18,24,w=2)
        p.fill(SUN[3],9,14,16,10,20,10,27,14)
        p.line(SUN[5],10,13,15,10,21,10)
        for x in (8,13,23,28):
            p.line(GOLD[1],18,10,x,14,x,25,w=2)
            p.line(GOLD[4],x-1,15,x-1,24)
        p.line(GOLD[1],8,14,14,15,22,15,28,14)
        p.line(GOLD[4],8,25,14,28,22,28,28,25)
        p.line(GOLD[5],13,16,13,22)
        p.glint(GOLD,20,11)
    elif key=='spool':
        p.oval(EBONY[2],3,20,21,26)
        p.rim(STEEL[3],3,20,21,26)
        p.bar(VIOLET[1],6,8,18,22)
        p.oval(VIOLET[2],6,19,18,23)
        for i in range(7):
            y=8+i*2
            p.line(VIOLET[3],6,y,10,y+1,16,y,18,y-1)
            p.line(VIOLET[4],8,y,11,y+1,12,y)
        p.oval(EBONY[2],3,3,21,10)
        p.rim(STEEL[4],3,3,21,10)
        p.line(STEEL[4],7,5,9,5,13,8,15,5,17,5)
        p.glint(STEEL,12,6,1)
        p.line(VIOLET[3],27,7,28,11,23,16,23,19,28,23,28,26,23,28,15,27,11,29,w=2)
        p.line(VIOLET[5],23,18,29,23,28,25)
        p.line(VIOLET[4],24,27,22,28,16,27,13,28,12,29)
        p.line(INK,3,28,27,5,w=3)
        p.line(STEEL[3],3,28,27,5,w=2)
        p.line(WHITE,3,27,27,4)
        p.rim(STEEL[5],24,3,29,8)
    elif key=='antlers':
        p.fill(EBONY[2],2,28,5,24,12,24,22,22,29,24,24,28,16,29)
        p.line(EBONY[4],3,27,8,24,16,26,21,24,28,24)
        p.jewel(FLAME,15,22,6,6)
        p.line(RED[3],10,21,13,18,16,21,20,21)
        p.glint(GOLD,14,23)
        for s in (-1,1):
            def branch(*xy,w=2):
                path(p,BONE,*(15+s*v if i%2==0 else v for i,v in enumerate(xy)),w=w)
            branch(5,26,6,22,10,17,12,10,11,4,w=3)
            branch(9,18,6,14,5,10)
            branch(12,11,9,8,7,3)
            branch(8,20,12,19,14,15,w=1)
            p.line(BONE[5],15+s*5,23,15+s*10,16)
    elif key=='flute':
        p.fill(ICE[1],2,29,6,19,22,4,24,2,29,7,25,9,10,25)
        p.fill(ICE[3],3,28,7,19,24,3,28,7,24,9,11,23)
        p.line(ICE[5],3,28,8,19,23,4,25,4)
        p.line(ICE[4],4,28,25,7)
        for x in (11,15,19):
            p.oval(ICE[5],x-2,29-x,x+1,32-x)
            p.oval(ICE[0],x-1,29-x,x+1,31-x)
        path(p,BLUE,22,7,23,15,21,21,15,23,9,22,w=1)
        for x in (6,21):
            y=26-x
            p.line(BLUE[1],x-1,y,x+3,y+4,w=4)
            p.line(BLUE[4],x-1,y-1,x+4,y+3)
        p.glint(ICE,24,4)
    elif key=='collar':
        p.rim(RED[1],2,4,29,17,w=4)
        p.rim(RED[4],2,4,29,17)
        p.line(RED[2],3,11,7,14,16,16,23,14,28,11,w=5)
        p.line(RED[4],3,9,8,12,15,13,25,11)
        for x in [7,10,13]:
            p.spot(RED[0],x,14+x//10)
        p.line(GOLD[1],22,11,28,8,29,14,23,17,22,11,w=4)
        p.line(GOLD[4],22,11,28,8,29,14,23,17,22,11,w=2)
        p.line(GOLD[5],22,12,22,10,26,8)
        p.line(GOLD[2],15,13,15,19,w=3)
        p.orb(GOLD,15,22,6)
        p.line(EBONY[0],15,18,15,29,w=3)
        p.line(STEEL[5],15,18,15,29)
        p.line(STEEL[0],11,21,19,21,w=3)
        p.line(STEEL[4],11,21,19,21)
        p.spot(WHITE,15,19,16,24,16,25)
    elif key=='bell':
        loop(p,SUN,14,5,4)
        for i in range(5):
            x=19+i*2
            p.rim(GLASS[2],x-1,3+i*4,x+2,8+i*4,w=2)
            p.spot(SUN[4],x,3+i*4)
        p.fill(GLASS[1],2,23,6,15,7,10,11,7,18,7,21,10,23,17,26,23)
        p.fill(GLASS[3],4,22,8,14,9,9,14,8,18,9,19,14,21,21)
        p.line(GLASS[4],6,19,10,10,14,9)
        p.line(SUN[4],7,12,12,10,19,10,21,12)
        p.line(GLASS[1],6,19,12,15,17,17,21,16,24,18)
        p.line(SUN[4],5,18,11,14,15,16,18,14,22,14)
        p.spot(GLASS[1],14,13,15,13,19,16,18,13)
        p.oval(GLASS[0],2,19,26,26)
        p.rim(SUN[3],2,19,26,26,w=2)
        p.line(SUN[5],4,21,9,19,15,19)
        p.line(SUN[3],14,21,14,29,w=3)
        p.line(SUN[4],10,25,10,27,14,29,18,27,18,25,w=2)
        p.line(SUN[5],13,22,13,27)
        p.glint(SUN,10,12)
    elif key=='key':
        path(p,STEEL,5,27,15,14,w=4)
        p.line(STEEL[1],5,19,10,22,11,24,6,28,w=2)
        for x,y in [(3,21),(6,17)]:
            p.line(STEEL[3],x,y,x+5,y+4,w=2)
            p.line(STEEL[5],x,y-1,x+4,y+2)
        p.line(STEEL[5],6,27,16,14)
        p.line(STEEL[4],4,27,6,29)
        path(p,VIOLET,21,4,26,6,27,10,25,16,w=1)
        p.fill(VIOLET[3],25,13,29,23,27,26,22,24)
        p.line(VIOLET[5],25,15,23,23)
        p.dot(STEEL,25,15)
        loop(p,STEEL,17,5,4)
        p.fill(EBONY[2],6,9,13,5,20,5,24,10,19,17,12,17)
        p.line(STEEL[3],7,9,13,5,20,5,24,10,19,17,12,17,7,9,w=2)
        p.fill(STEEL[5],8,10,14,8,20,9,22,12,16,14,11,13)
        p.orb(VIOLET,15,11,3)
        p.line(VIOLET[0],15,9,15,13)
        p.line(STEEL[5],9,8,13,5,19,5)
        p.glint(STEEL,11,21,1)

    elif key=='skiff':
        p.line(SUN[1],15,3,13,21,w=3)
        p.fill(RED[2],10,5,27,3,23,10,22,17,13,15,5,17,9,11)
        p.fill(RED[3],11,5,25,4,21,8,18,14,8,15)
        p.line(RED[5],10,5,22,4)
        p.line(RED[4],7,15,12,13,21,15)
        path(p,SUN,7,5,27,3,w=1)
        path(p,SUN,16,2,13,22,w=1)
        p.line(SUN[3],3,22,9,6)
        p.fill(SUN[1],2,19,8,21,19,18,25,16,28,13,26,21,19,25,8,28,4,26)
        p.line(SUN[3],2,19,5,24,8,25,20,22,26,18,28,13,w=3)
        p.line(SUN[5],2,19,5,23,9,24,19,21,26,17,28,13)
        p.line(SUN[4],6,27,16,25,22,23)
        for x,y in [(5,22),(10,23),(17,21),(24,18)]:
            p.line(WOOD[1],x,y,x+1,y+4)
            p.spot(SUN[5],x+1,y)
        path(p,WOOD,15,19,26,28,w=1)
        p.fill(WOOD[3],21,25,23,23,29,27,27,29)
    elif key=='divider':
        p.line(GOLD[3],16,7,16,16)
        p.orb(AZURE,16,18,7)
        p.rim(GOLD[3],9,11,23,25)
        p.fill(ICE[4],11,16,17,12,15,19,12,21)
        p.line(WHITE,11,16,15,13,18,13,20,15)
        p.line(AZURE[5],17,23,20,21,21,18)
        p.glint(ICE,13,15)
        for s in (-1,1):
            p.fill(SUN[1],16+s*3,4,16+s*10,16,16+s*13,29,16+s*7,20,16,5)
            p.fill(SUN[3],16+s*3,5,16+s*10,16,16+s*12,26,16+s*8,19)
            p.line(SUN[5],16+s*3,7,16+s*8,15,16+s*12,26)
            p.dot(GOLD,16+s*9,17,2)
        p.orb(GOLD,16,5,4)
        p.dot(EBONY,16,5)
    elif key=='forks':
        for i in range(4):
            x,y=3+i*6,4+i%2
            p.line(STEEL[2],x+2,y+7,x+2,26,w=2)
            p.line(STEEL[4],x+1,y+10,x+1,25)
            p.dot(STEEL,x+2,26,1)
            p.line(STEEL[2],x,y,x,12,x+2,14,x+4,12,x+4,y,w=2)
            p.line(STEEL[5],x,y,x,11,x+2,13,x+4,11,x+4,y)
        p.line(AZURE[1],3,17,15,19,24,16,w=5)
        p.line(GLASS[4],3,15,12,17,21,16)
        p.line(AZURE[3],3,18,15,19,22,16)
        ribbon(p,AZURE,21,16,26,12,28,13,29,17,24,18,27,20,28,27,25,29,24,22,20,18)
        p.dot(GLASS,22,17,2)
    elif key=='bellows':
        p.line(INKSTONE[2],16,9,20,3,27,5,25,13,w=4)
        p.line(SUN[3],18,4,20,2,27,4)
        p.fill(INKSTONE[2],6,23,9,12,14,6,24,9,29,15,28,23,24,27,9,26)
        p.fill(INKSTONE[1],8,24,16,22,23,13,27,15,27,21,24,24,15,26)
        for i in range(5):
            x,y=6+i*2,21-i*3
            p.fill(FLAME[1],x,y,x+2,y-4,x+7,y,x+8,y+3)
            p.fill(FLAME[3],x,y,x+1,y-3,x+5,y,x+7,y+3)
            p.line(FLAME[5],x+1,y-3,x+5,y-1,x+6,y+1)
        path(p,INKSTONE,8,25,15,25,23,12,18,8,14,7,w=2)
        p.line(FLAME[3],20,23,21,20,24,18,24,15)
        p.line(FLAME[4],23,23,25,21,25,18)
        path(p,GOLD,2,28,9,25,w=3)
        p.dot(STEEL,11,24,2)
        p.dot(STEEL,23,12,2)


def feather(p,blue):
    base,barb,light=(BLUE,ICE,ICE) if blue else (RED,FLAME,GOLD)
    p.fill(base[1],4,25,6,16,10,12,11,15,13,9,19,6,19,9,24,7,24,3,20,2,26,2,29,7,
           27,14,24,18,17,20,21,21,11,24,7,23)
    for x,y,dx,dy in [(6,23,1,-7),(9,20,0,-7),(12,17,3,-9),(15,14,4,-8),(19,11,6,-5)]:
        p.fill(base[3],x,y,x+dx,y+dy,x+dx+2,y+dy+3,x+1,y)
        p.line(barb[4],x,y-1,x+dx,y+dy+3,x+dx+2,y+dy)
    for x,y,dx in [(7,23,9),(11,19,9),(14,17,10),(17,13,10),(20,10,8)]:
        p.fill(base[3],x,y,x+dx,y-3,x+dx-5,y+1,x+1,y+2)
        p.line(barb[3],x+1,y,x+dx-4,y-1,x+dx,y-4)
    p.line(base[0],3,29,14,16,23,9,25,4,w=2)
    p.line(light[5],2,29,11,18,23,8,25,4)
    p.line(barb[4],21,2,26,2,28,5)
    p.glint(light,17,12)


def depths(p,key):
    if key=='ledger':
        p.fill(GOLD[1],2,24,6,5,22,4,29,10,24,29,4,27)
        p.line(GOLD[4],3,25,22,27,24,25,28,11)
        p.line(BONE[4],4,23,21,25,24,21)
        ribbon(p,ROSE,2,22,6,3,28,6,22,24,4,22,3,21)
        path(p,ROSE,8,3,4,23,w=3)
        for y in (5,11,18):
            p.line(SUN[3],6-(y//8),y,9-(y//8),y)
        p.line(ROSE[3],10,10,14,8,18,10,14,12,10,10)
        p.dot(GOLD,14,10,1)
        p.fill(STEEL[4],11,23,15,14,20,6,29,2,26,8,22,9,24,10,20,15)
        p.line(WHITE,14,18,17,11,22,5,28,2)
        p.line(EBONY[2],10,25,20,12,28,4)
        p.line(WOOD[1],16,14,25,15,27,18,w=4)
        p.line(SUN[4],17,12,24,13,27,15)
        p.orb(GOLD,16,15,3)
        p.glint(GOLD,16,15)
        p.line(GOLD[3],4,18,4,22,9,22)
        p.line(ROSE[4],10,4,18,5)
        p.line(GOLD[4],22,20,21,23,18,23)
        p.line(WHITE,16,11,19,8,21,8)
        p.line(STEEL[2],21,9,23,9,25,7)
    elif key=='cup':
        loop(p,GOLD,24,11,5)
        p.fill(INKSTONE[3],4,13,8,7,14,4,21,2,24,4,26,17,23,24,25,27,20,28,17,25,9,24)
        p.fill(INKSTONE[1],7,15,13,19,25,11,24,19,19,24,12,23)
        p.fill(FLAME[1],6,12,13,6,20,4,21,8,14,15,8,16)
        p.fill(FLAME[3],6,13,10,10,20,8,14,15,10,16,8,27,4,28,6,21)
        p.oval(FLAME[2],2,26,14,29)
        p.line(FLAME[4],3,28,7,26,11,28,w=2)
        p.line(FLAME[4],6,27,8,14,12,12,17,12,19,9,w=2)
        p.line(FLAME[5],6,24,7,16,10,13,15,12)
        p.line(INKSTONE[4],4,12,10,6,16,4,21,3)
        p.line(FLAME[3],14,23,16,18,20,17,21,13,25,10)
        p.line(FLAME[4],15,21,16,18,20,17)
        p.line(INKSTONE[3],16,17,18,13,20,11,21,7,23,4)
        p.spot(SUN[4],19,14,24,16,11,9)
        p.glint(FLAME,10,13)
    elif key=='quill':
        feather(p,True)
        p.bar(CLEAR,19,1,28,2)
        p.fill(ICE[3],17,9,21,6,29,2,27,7,21,10)
        p.line(ICE[5],18,9,24,4,29,2)
        p.line(BLUE[0],16,16,28,3)
        p.line(ICE[5],21,11,27,6)
        p.fill(BLUE[2],9,18,16,16,21,22,29,22,25,27,11,29,2,26,3,21)
        p.fill(ICE[4],19,21,24,23,29,22,26,25,18,26,9,29)
        p.line(ICE[1],14,26,22,24,28,23)
        p.line(ICE[5],16,28,25,26,29,22)
        p.oval(GOLD[1],8,15,18,19)
        p.rim(GOLD[4],8,15,18,18)
        p.line(ICE[5],14,16,21,10)
        p.orb(BONE,9,23,6)
        p.line(STEEL[1],6,27,5,24,6,21,9,20,12,22,12,24,10,26,8,25,8,23,10,23)
        p.line(WHITE,5,21,9,19,12,21)
    elif key=='rods':
        p.fill(INKSTONE[2],2,28,6,22,13,19,19,19,27,22,30,28)
        p.line(SUN[4],2,27,6,22,15,19,26,22,29,28,3,28)
        p.line(GOLD[2],9,28,15,19,21,28)
        p.jewel(GOLD,15,24,2,3)
        for x,y in [(6,21),(16,19),(25,21)]:
            p.bar(GOLD[2],x-1,y-3,x+1,y)
            p.line(GOLD[4],x-1,y-4,x+1,y-4)
            path(p,SUN,x,y-4,x+1,y-9,x-3,y-10,x+1,y-17,w=1)
            p.line(GOLD[5],x-3,y-10,x+1,y-17)
        p.line(VIOLET[2],7,4,10,7,17,2,14,5,23,7,26,4,w=3)
        p.line(VIOLET[5],7,4,10,7,16,2,14,5,23,7,26,4)
        p.glint(VIOLET,16,3)
    elif key=='eclipse':
        p.oval(BLUE[1],2,2,28,29)
        p.rim(GOLD[4],2,2,28,29,w=2)
        p.rim(BLUE[4],4,4,26,27)
        p.oval(CLEAR,10,5,32,26)
        p.rim(SUN[3],9,5,31,26,w=2)
        p.bar(CLEAR,27,6,31,24)
        for x,y in [(7,11),(13,5),(18,5),(13,25),(8,21)]:
            p.dot(GOLD,x,y,1)
        p.oval(INK,11,7,27,24)
        p.rim(VIOLET[3],11,7,27,24,w=2)
        p.rim(VIOLET[5],12,8,26,23)
        p.jewel(GOLD,25,15,5,6)
        p.glint(GOLD,25,15)
    elif key=='canteen':
        p.orb(WOOD,16,18,11)
        p.line(MOSS[2],10,26,9,22,15,12,15,7,w=3)
        p.line(MOSS[4],9,20,15,12,16,7)
        p.line(MOSS[2],16,28,22,22,23,17,20,12,w=4)
        p.line(MOSS[3],14,28,21,21,22,16)
        p.line(SUN[4],7,22,10,23,18,18,22,14,19,9,w=2)
        p.fill(MOSS[2],3,19,3,13,10,9,12,10,6,18,1,23)
        p.fill(MOSS[3],4,15,4,12,11,10,9,13)
        p.fill(MOSS[3],18,10,24,6,27,6,30,10,25,9,23,13)
        p.bar(SUN[2],12,4,19,9)
        p.oval(WOOD[3],11,2,20,6)
        p.line(SUN[4],11,5,14,2,18,2,21,5)
        p.line(GOLD[4],11,8,20,8)
        flower(p,22,11,BONE)
        flower(p,7,15,BONE)
        flower(p,15,24,BONE)
    elif key=='gauntlet':
        p.fill(INKSTONE[1],2,24,11,12,14,4,21,2,28,9,24,18,17,23,12,29,6,28)
        p.fill(FLAME[2],6,25,11,17,13,8,21,4,26,13,20,17,15,21,12,26)
        p.line(GOLD[3],14,21,16,16,21,14,22,9,w=2)
        for x,y in [(9,21),(8,18),(14,10),(18,6),(23,7),(26,11),(23,15),(17,13),(20,19),(14,23)]:
            p.fill(INKSTONE[2],x-3,y-2,x,y-3,x+3,y-1,x+2,y+2,x-2,y+3)
            p.line(INKSTONE[4],x-3,y-2,x,y-3,x+2,y-2)
            p.line(INKSTONE[1],x-2,y+2,x+1,y+2,x+2,y)
        path(p,SUN,4,20,12,28,w=2)
        p.line(FLAME[4],13,17,14,15,17,16,17,14,20,12)
        p.dot(GOLD,8,24)
    elif key=='mask':
        for s in [-1,1]:
            def wing(mat,*xy):
                p.fill(mat,*(15+s*v if n%2==0 else v for n,v in enumerate(xy)))
            wing(VIOLET[2],0,16,6,10,11,9,14,3,14,13,12,17,12,23,6,27,1,23)
            wing(VIOLET[4],5,13,12,9,14,4,13,12,10,14)
            wing(EBONY[1],0,16,4,13,11,12,13,16,10,23,6,25,0,22)
            p.line(GOLD[4],15,16,15+s*5,12,15+s*10,12,15+s*13,15)
            p.line(SUN[3],15,21,15+s*6,25,15+s*10,23,15+s*12,19)
            wing(VIOLET[3],2,20,5,16,10,15,7,20)
            p.line(VIOLET[5],15+s*4,19,15+s*8,16)
        p.jewel(GOLD,15,13,3,6)
        p.jewel(GOLD,15,21,2,3)

    elif key=='shield':
        for s in (-1,1):
            def face(c,*xy):
                p.fill(c,*(16+s*v if n%2==0 else v for n,v in enumerate(xy)))
            face(STEEL[3],0,2,7,6,13,9,12,17,9,22,0,29)
            face(GLASS[1],0,5,6,8,11,10,9,18,0,27)
            p.line(STEEL[5],16,2,16+7*s,7,16+13*s,9)
            p.line(STEEL[4],16,29,16+9*s,22,16+11*s,18)
            face(STEEL[2],0,6,5,11,10,10,6,15,8,18,3,18,0,24)
            p.line(STEEL[4],16+s,9,16+5*s,12,16+9*s,10)
            face(BONE[2],5,12,10,8,10,5,7,2,7,6,3,9)
            p.line(BONE[5],16+6*s,10,16+10*s,6,16+7*s,2)
            p.line(INK,16+2*s,16,16+6*s,13,w=3)
            p.line(AZURE[4],16+2*s,16,16+5*s,14)
            p.spot(WHITE,16+3*s,15)
        p.jewel(STEEL,16,11,3,7)
        p.line(STEEL[5],16,13,16,22)
        p.dot(GLASS,16,22)
    elif key=='horn':
        p.fill(GLASS[1],5,22,5,12,12,5,24,3,29,11,28,19,19,18,13,21,14,26,10,28)
        p.fill(AZURE[3],7,22,8,12,13,6,22,5,19,14,12,18,12,23)
        for x,y in [(5,17),(6,11),(11,6)]:
            ribbon(p,STEEL,x+2,y+2,x-2,y-4,x+3,y-2,x+6,y)
        p.line(AZURE[5],6,19,10,11,17,7)
        p.line(AZURE[2],12,10,13,15,16,16)
        p.oval(GOLD[3],17,2,29,20)
        p.oval(GLASS[1],19,4,28,18)
        p.line(GLASS[5],21,5,24,3,26,5)
        p.line(AZURE[3],22,16,25,12,27,10,28,7)
        p.line(AZURE[5],20,14,23,13,25,11)
        p.line(WHITE,18,11,19,7)
        loop(p,GLASS,14,21,4)
        p.dot(AZURE,14,21)
        path(p,SUN,9,23,3,28,w=4)
        p.line(GOLD[4],4,25,7,28)
        p.glint(AZURE,13,9)
    elif key=='paw':
        loop(p,MOSS,17,6,4)
        p.line(MOSS[3],17,3,24,7,27,15,w=2)
        p.dot(RED,24,8,3)
        p.fill(WOOD[1],4,23,5,15,13,7,18,8,25,13,28,20,25,25,10,25)
        for x,y in [(6,19),(11,21),(17,21),(23,19)]:
            p.oval(WOOD[2],x-3,y-5,x+4,y+4)
            p.line(WOOD[4],x-2,y,x,y-4,x+2,y-4)
            p.line(WOOD[3],x-1,y-1,x+3,y-6)
            p.fill(BONE[3],x-1,y+2,x+1,y+1,x+3,y+2,x+2,y+5,x-2,y+8)
            p.line(BONE[5],x-2,y+8,x-1,y+4,x,y+2,x+2,y+2)
        p.line(WOOD[4],7,16,13,10,17,9,20,11)
        p.line(SUN[3],11,12,15,9,18,10)
        path(p,MOSS,12,8,19,10,w=2)
    elif key=='whorl':
        p.orb(WOOD,16,16,10)
        p.orb(RED,16,16,8)
        p.line(GOLD[4],11,19,11,16,15,12,21,13,22,16,19,19,15,19,14,17,18,16,w=2)
        p.line(GOLD[5],12,16,15,13,18,13)
        for i in range(12):
            a=i*pi/6
            def polar(x,y):
                return 16+round(cos(a)*x-sin(a)*y),16+round(sin(a)*x+cos(a)*y)
            p.fill(BONE[1],*polar(7,-1),*polar(9,-4),*polar(13,-2),*polar(14,4),*polar(11,2),*polar(8,3))
            p.fill(BONE[3],*polar(8,-1),*polar(10,-3),*polar(13,-1),*polar(14,4),*polar(11,1))
            p.line(BONE[5],*polar(9,-1),*polar(11,-2),*polar(13,0),*polar(14,4))
        p.glint(FLAME,15,15)


def returners(p,key):
    if key=='porcelain':
        loop(p,GOLD,15,4,3)
        p.fill(ICE[2],13,21,18,20,17,26,14,30,8,29,12,26)
        p.line(ICE[4],9,29,13,26,14,22)
        p.glint(ICE,15,25,1)
        p.oval(BONE[4],5,5,26,19)
        p.oval(STEEL[5],7,5,24,17)
        for x,s in [(7,1),(24,-1)]:
            p.fill(BONE[5],x,12,x,3,x+s*7,7)
            p.fill(ROSE[4],x+s,9,x+s,5,x+s*4,7)
            p.line(INK,x+s*2,11,x+s*4,9,x+s*6,10)
            p.line(ROSE[3],x,13,x+s*3,12)
        p.glint(BLUE,16,7,2)
        p.spot(RED[2],15,12,16,12,16,13)
        p.line(EBONY[3],13,13,14,14,16,13,17,14,19,13)
        p.oval(EBONY[2],6,16,25,20)
        p.rim(SUN[4],6,16,25,20)
        p.dot(GOLD,15,19)
    elif key=='mitt':
        p.fill(WOOD[1],7,28,9,22,4,14,6,7,14,3,23,7,24,14,28,10,30,15,22,22,23,27)
        p.oval(WOOD[3],5,5,25,23)
        p.line(WOOD[4],21,19,27,12,29,13,28,16,w=2)
        for x,y in [(6,10),(11,6),(17,5),(22,8)]:
            p.orb(WOOD,x,y,4)
            p.oval(ROSE[2],x-2,y-2,x+2,y+2)
            p.oval((255,119,116),x-1,y-2,x+1,y+1)
            p.spot(ROSE[5],x-1,y-1)
        p.line(WOOD[1],6,16,13,18,24,15,w=2)
        p.line(WOOD[1],8,19,14,21,22,19)
        p.oval(ROSE[2],10,11,20,17)
        p.oval(ROSE[4],11,10,19,15)
        p.oval((255,122,121),11,10,19,15)
        p.line(ROSE[5],12,12,14,11,16,11)
        p.line(WOOD[4],18,19,21,18,24,16)
        p.bar(WOOD[3],8,22,22,27)
        p.line(RED[2],7,23,21,23,w=3)
        p.line(RED[4],9,22,20,22)
        p.line(RED[3],14,28,16,24,21,29,w=2)
        p.dot(RED,16,23,2)
    elif key=='fan':
        p.fill(ROSE[3],1,12,5,7,10,4,17,3,23,5,29,11,30,14,16,21,3,15)
        for x,y in [(1,12),(6,7),(10,4),(15,4),(20,5),(25,7),(29,12)]:
            p.line(ROSE[5],16,21,x,y,w=2)
            p.line(ROSE[4],16,21,x+1,y)
            p.line(GOLD[3],16,21,(x+16)//2,(y+20)//2)
        p.line(SUN[4],2,14,16,21,29,14,w=2)
        p.line(WOOD[1],4,12,12,10,17,7,23,7)
        flower(p,11,11)
        flower(p,20,7)
        flower(p,25,11)
        p.line(MOSS[4],8,24,12,21,16,22,21,21,24,24)
        p.fill(MOSS[3],16,22,13,29,19,29)
        p.line(MOSS[5],15,25,15,29)
        p.dot(GOLD,16,21)
        p.dot(ROSE,11,11,2)
        p.dot(ROSE,20,7,2)
        p.dot(ROSE,25,11,2)
    elif key=='crescent':
        for s in (-1,1):
            def side(c,*xy):
                p.fill(c,*(15+s*v if n%2==0 else v for n,v in enumerate(xy)))
            side(VIOLET[3],11,14,14,16,14,27,10,23)
            side(EBONY[1],0,8,5,9,12,3,12,17,9,22,0,25)
            side(VIOLET[1],7,9,11,5,11,12)
            p.line(STEEL[3],15,7,15+s*5,9,15+12*s,3,15+12*s,16,15+9*s,22,15,25)
            p.line(SUN[3],15+s,18,15+s*6,13,15+s*10,12)
            side(VIOLET[3],2,19,6,15,10,14,7,18)
            p.line(VIOLET[5],15+s*4,18,15+s*8,15)
            p.dot(VIOLET,15+12*s,16)
        p.oval(STEEL[4],11,8,19,15)
        p.oval(EBONY[1],13,7,18,13)
        p.jewel(GOLD,15,22,2,3)

    elif key=='boot':
        p.fill(INKSTONE[2],2,28,3,21,10,16,13,15,11,6,23,4,27,7,26,19,28,27)
        p.fill(INKSTONE[3],3,23,6,19,14,17,13,8,20,6,19,20,13,24)
        p.line(INKSTONE[4],3,24,6,20,11,18,14,18)
        p.line(INKSTONE[1],2,26,17,25,22,23,28,23,w=2)
        for x in [6,11,16,23]:
            p.line(INKSTONE[1],x,25,x+1,28)
        p.line(INKSTONE[4],2,27,6,27,9,26,14,26)
        p.line(INKSTONE[1],7,24,9,21,12,21,12,23,10,23)
        p.line(INKSTONE[2],10,8,13,5,22,4,27,7,w=5)
        p.line(INKSTONE[4],11,8,15,7,20,7,21,4)
        p.line(MOSS[2],10,11,12,6,16,4,24,4,w=3)
        p.line(MOSS[4],10,7,14,4,20,3,23,4)
        p.spot(MOSS[5],14,4,21,3,23,2)
        p.line(SUN[2],11,14,20,14,26,11,w=3)
        p.line(SUN[4],12,13,19,13,26,10)
        p.line(WOOD[4],18,19,21,13,24,20,w=2)
        p.dot(COPPER,21,13,2)
    elif key=='satchel':
        path(p,GLASS,8,9,19,3,25,3,28,6,25,18,w=3)
        p.fill(WOOD[1],4,27,4,13,8,7,24,7,27,11,29,22,24,27,11,29)
        p.fill(WOOD[2],5,25,6,14,21,14,22,26,10,27)
        p.line(WOOD[3],4,24,5,27,11,28,24,26,26,22)
        p.fill(WOOD[3],4,12,7,6,23,6,26,10,22,18,4,19)
        p.fill(WOOD[2],5,12,10,7,23,7,24,12,21,17,4,18)
        p.line(SUN[3],4,10,7,6,19,6,24,7)
        p.line(WOOD[1],5,19,20,18,23,16,w=2)
        p.line(WOOD[4],6,18,20,17,22,16)
        p.line(WOOD[1],15,17,15,27,w=5)
        p.line(SUN[2],16,18,16,27)
        p.orb(GOLD,15,19,4)
        p.glint(GOLD,14,18)
        path(p,GLASS,3,23,8,15,15,8,21,4,w=3)
        p.line(SUN[3],7,16,10,19,7,22,4,19,7,16)
        p.fill(BONE[4],22,13,29,10,28,18,23,21)
        p.line(WOOD[1],22,13,25,16,29,11)
        p.dot(RED,26,15,2)
        p.line(WOOD[4],23,20,28,18)
    elif key=='fireflies':
        p.fill(GLASS[2],3,25,5,17,10,11,6,6,12,3,19,5,24,4,21,11,27,21,26,27,16,29,5,27)
        p.fill(GLASS[1],6,23,9,16,14,12,19,13,25,20,24,25,17,27,11,26)
        p.line(GLASS[4],3,25,5,17,11,10,6,6,13,3,20,5,24,4)
        p.line(GLASS[3],4,24,10,26,14,28,22,28,26,25)
        for x in (9,15,21):
            p.line(GLASS[3],x,5,x+1,10,x-2,15)
        for x,y in [(10,20),(16,15),(20,23)]:
            p.line(GLASS[4],x-3,y-1,x,y-2,x+2,y+1,x+3,y)
            p.dot(GOLD,x,y,2)
            p.glint(GOLD,x,y,2)
        p.line(RED[2],9,9,21,10,27,16,w=2)
        p.line(RED[4],9,8,21,9,26,6,27,8,23,10,19,6,22,5,22,10)
        p.line(SUN[3],24,13,25,17,26,19,w=2)
        p.line(GOLD[4],27,13,29,18,w=2)
        p.dot(RED,22,9)
    elif key=='milepost':
        path(p,WOOD,15,28,16,5,w=3)
        p.line(GOLD[4],10,5,21,5)
        p.line(GOLD[3],12,2,20,8)
        p.orb(GOLD,16,5,4)
        p.glint(GOLD,15,4)
        for y,s,mat in [(10,1,RED),(18,-1,BLUE)]:
            p.fill(SUN[2],15-8*s,y,15+8*s,y-1,15+8*s,y-3,15+14*s,y+2,15+8*s,y+6,15+8*s,y+5,15-8*s,y+6)
            p.line(SUN[4],15-8*s,y,15+8*s,y-1,15+8*s,y-3,15+14*s,y+2)
            p.line(mat[1],15-3*s,y+3,15+10*s,y+2,w=3)
            p.line(mat[4],15-4*s,y+2,15+11*s,y+2)
            p.fill(mat[3],15+7*s,y-1,15+12*s,y+2,15+7*s,y+5)
            p.line(mat[4],15+7*s,y-1,15+12*s,y+2)
            p.line(mat[1],15+12*s,y+2,15+7*s,y+5)
            p.spot(SUN[5],15-7*s,y+2)
            p.line(INKSTONE[0],15-7*s,y+6,15+4*s,y+6)
        p.oval(INKSTONE[2],8,26,23,29)
        p.line(INKSTONE[4],9,28,13,26,18,26)
        p.line(MOSS[4],18,28,22,24,25,24)
        p.spot(MOSS[3],19,26,18,24,17,25,10,26)


def masters(p,key):
    if key=='ember':
        feather(p,False)
        p.bar(CLEAR,18,1,28,3)
        p.line(FLAME[4],21,5,23,3,26,3,28,5)
        p.line(FLAME[3],5,25,3,21,4,17,6,15)
        p.line(GOLD[5],4,22,5,19,6,18)
        p.line(GOLD[4],5,24,11,22,16,22)
        p.jewel(RED,6,25,3,4)
        p.glint(FLAME,14,16)
    elif key=='rime':
        for j in range(6):
            angle=j*pi/3
            def a(x,y):
                return 16+round(x*cos(angle)-y*sin(angle)),15+round(x*sin(angle)+y*cos(angle))
            p.line(STEEL[2],16,15,*a(0,12),w=3)
            p.line(ICE[5],16,15,*a(0,12))
            p.fill(ICE[2],*a(0,14),*a(-2,10),*a(0,7),*a(2,10))
            p.fill(ICE[4],*a(0,14),*a(-2,10),*a(0,7))
            p.line(ICE[5],*a(0,14),*a(2,10),*a(0,7))
            for s in (-1,1):
                p.line(ICE[3],*a(0,6),*a(3*s,9),w=2)
                p.line(ICE[5],*a(0,4),*a(3*s,7))
        p.jewel(STEEL,16,15,6,7)
        p.jewel(AZURE,16,15,4,5)
    elif key=='thunder':
        p.oval(GOLD[2],5,19,27,27)
        p.fill(VIOLET[1],4,12,28,12,26,23,18,26,9,25,5,23)
        p.oval(VIOLET[2],4,7,28,16)
        p.rim(GOLD[4],4,7,28,16)
        for u in (6,21):
            p.line(GOLD[2],u,14,u+3,23,u+6,16)
            p.dot(GOLD,u,14,1)
        for s in (-1,1):
            x=16+s*12
            p.line(VIOLET[3],x,12,x+s,21,x+s*2,26,w=2)
            p.dot(GOLD,x+s,21)
            path(p,GOLD,x,3,16+s*4,9,16+s*6,9,16-s*2,13,w=1)
            p.line(VIOLET[2],x,3,x-s*4,6,w=3)
            p.dot(GOLD,x,3,1)
        p.fill(GOLD[4],16,17,20,17,17,20,20,20,13,25,16,21,13,21)
        p.spot(GOLD[5],17,17,18,17)
    elif key=='gale':
        ribbon(p,GLASS,4,14,10,17,16,18,23,14,27,13,29,14,28,17,26,15,16,21,9,20,4,17)
        ribbon(p,GLASS,5,15,11,21,17,24,23,22,28,23,29,26,27,29,25,26,18,28,10,25,5,21)
        p.fill(GLASS[4],12,24,19,25,26,23,19,26)
        for i in range(7):
            x,y=6+i*2,11-i
            p.fill(STEEL[3],x,y,28-i,2+2*i,25-i,7+2*i,x+2,y+6)
        for i in reversed(range(6)):
            p.fill(STEEL[4],5+i,12,28-i*2,2+i*3,22-i*2,9+i*2,8+i,15)
            p.line(WHITE,6+i,11,12+i,9,28-2*i,2+3*i)
            p.line(STEEL[3],12+i,15,20-i,12+i,22-2*i,9+2*i)
        p.line(WHITE,6,12,10,8,19,6,28,2)
        for j in range(5):
            ax,ay=17-j,8+j
            bx,by=28-2*j,5+3*j
            p.fill(STEEL[4],ax,ay,bx,by,bx-2,by+2,ax-3,ay+2)
            p.line(STEEL[2],ax,ay+1,bx-2,by+2,bx,by)
            p.line(WHITE,ax,ay,bx,by)
        p.orb(GLASS,6,14,4)
        p.rim(GOLD[4],3,11,9,17)
        p.glint(GOLD,6,14)

    elif key=='stone':
        p.fill(INKSTONE[2],6,29,7,24,10,22,12,12,8,10,7,4,11,4,11,7,14,7,14,3,18,3,18,7,21,7,
               21,4,25,4,24,11,20,13,22,22,25,24,26,29)
        p.fill(STEEL[2],9,26,13,22,14,13,18,13,17,22,21,26)
        for x,y in ((7,4),(14,3),(21,4)):
            p.line(STEEL[4],x+1,y+4,x,y,x+3,y)
        p.line(INKSTONE[1],8,10,15,12,23,10,w=2)
        p.line(STEEL[3],8,9,13,10,20,10)
        p.line(STEEL[4],7,25,11,23,22,23)
        p.line(INKSTONE[1],7,26,24,26)
        p.line(JADE[4],20,9,16,12,16,16,12,18,13,21,19,24,18,27)
        p.glint(JADE,15,16,1)
        for x,y in [(7,8),(19,7),(8,23),(17,24),(21,18)]:
            p.line(MOSS[2],x,y+2,x+1,y,x+4,y+1,w=2)
            p.spot(MOSS[4],x,y,x+2,y-1,x+3,y)
    elif key=='verdant':
        p.line(MOSS[2],13,29,9,21,8,14,11,8,17,4,24,5,27,9,25,13,22,14,20,10,w=3)
        p.line(MOSS[5],12,28,8,21,7,14,10,8,17,3,24,4,27,9,25,13,22,14,20,11)
        for x,y,s in [(10,25,-1),(11,23,1),(8,20,-1),(9,18,1),(7,15,-1),(9,13,1),
                      (9,10,-1),(12,8,1),(15,5,-1),(18,5,1),(22,5,1)]:
            p.fill(MOSS[2],x,y,x+2*s,y-4,x+6*s,y-4,x+4*s,y-1)
            p.line(MOSS[4],x,y,x+3*s,y-4,x+6*s,y-4)
            p.spot(MOSS[5],x+3*s,y-3)
        p.line(MOSS[3],26,8,26,12,23,13,20,12,20,9,23,9,23,11,w=2)
        p.line(MOSS[5],19,12,19,9,21,8,23,9)
        p.line(SUN[4],23,14,23,18)
        p.orb(ICE,23,21,4)
        p.rim(BONE[4],19,17,27,25)
        p.glint(ICE,21,20)
    elif key=='hollow':
        p.fill(VIOLET[1],16,2,21,7,24,20,16,29,8,21,12,6)
        p.fill(VIOLET[3],16,2,15,12,8,21,12,6)
        p.fill(VIOLET[0],16,3,18,10,23,19,16,26,14,17)
        p.fill(INK,10,18,16,12,16,9,19,15,18,24,15,28)
        p.line(VIOLET[4],16,2,12,6,8,21,15,28)
        p.line(VIOLET[3],16,27,19,22,17,18,14,17,16,14)
        p.line(VIOLET[5],11,7,16,2,19,5)
        p.line(VIOLET[4],23,20,20,23,18,28)
        for x,y in [(6,9),(5,17),(24,8),(27,16),(24,25),(9,26)]:
            p.jewel(VIOLET,x,y,2,3)
    elif key=='starlit':
        p.fill(GOLD[2],7,28,10,25,14,24,14,20,18,20,18,24,22,25,25,28)
        p.line(SUN[4],8,27,14,25,20,25,23,27)
        p.orb(BLUE,16,13,8)
        p.line(ICE[4],11,8,21,18)
        p.line(ICE[4],11,18,21,8)
        p.glint(ICE,16,13,6)
        loop(p,SUN,16,13,10)
        p.jewel(GOLD,16,3,2,2)
        for s in (-1,1):
            pts=[(2,6),(4,3),(10,4),(21,11),(28,17),(29,21),(26,23),(19,21),(10,15),(4,10),(2,6)]
            coords=[v for x,y in pts for v in (x if s<0 else 31-x,y)]
            p.line(GOLD[2],*coords,w=2)
            p.line(SUN[4],*coords)
        p.glint(ICE,16,13,3)
    elif key=='hourglass':
        p.fill(STEEL[2],5,10,19,4,20,11,16,15,23,17,26,21,12,27,11,20,14,16,8,15)
        p.fill(FLAME[3],8,11,18,8,16,15,14,15)
        p.fill(GOLD[3],13,24,17,18,24,21,22,24)
        p.line(GOLD[5],9,11,18,8)
        p.line(WHITE,15,14,17,19)
        p.line(ICE[5],7,11,10,14,14,15)
        p.line(STEEL[4],13,20,14,17,16,16,21,17)
        for x,y in [(3,10),(21,4)]:
            path(p,WOOD,x,y,x+6,y+15,w=2)
            p.dot(SUN,x+3,y+8,2)
        for x,y in [(3,9),(9,27)]:
            path(p,WOOD,x,y,x+4,y-3,x+15,y-6,x+18,y-5,w=4)
            p.line(SUN[4],x,y-2,x+6,y-5,x+14,y-7,x+18,y-7)
        p.glint(GOLD,18,20)
    elif key=='crimson':
        p.fill(RED[2],3,12,7,7,12,7,15,10,18,7,23,7,26,12,24,18,15,27,5,18)
        p.fill(RED[1],4,14,11,16,15,12,23,16,15,27)
        p.fill(ROSE[3],4,12,8,7,12,7,15,11,10,15)
        p.fill(ROSE[4],18,8,22,7,25,11,20,11,16,14)
        p.fill(RED[3],8,18,12,14,15,17,15,25)
        p.line(RED[4],3,13,11,16,15,26,22,16,25,13)
        p.line(ROSE[5],4,11,8,7,11,7,15,11)
        p.line(RED[3],15,15,20,19,26,19,29,9,28,5,26,7,26,24)
        p.line(RED[4],17,16,22,16,28,10)
        p.line(SUN[3],3,28,15,16,w=2)
        p.line(GOLD[5],2,28,9,21)
        path(p,SUN,16,15,27,4,w=1)
        p.rim(GOLD[5],24,2,29,7)
        p.line(RED[4],26,23,27,27,w=3)
        p.dot(GOLD,26,22)
    elif key=='tide':
        p.line(ICE[2],19,7,12,7,7,12,5,18,10,24,16,27,24,25,28,21,w=5)
        p.fill(GLASS[3],4,16,5,10,13,4,21,3,25,7,21,11,14,12,8,19)
        p.fill(STEEL[4],15,6,20,3,24,5,26,7,22,10,18,10)
        p.dot(AZURE,22,6)
        p.line(WHITE,5,17,7,11,13,6,19,3)
        p.fill(ICE[4],9,16,13,12,20,11,14,16,10,18)
        p.line(WHITE,10,17,16,12,20,11)
        p.fill(STEEL[4],13,25,25,22,29,15,28,23,21,28,14,28,20,26)
        p.line(WHITE,12,25,20,24,27,19)
        p.line(GLASS[4],4,16,6,23,12,27,18,28)
        for x,y in [(9,14),(12,11),(15,8),(10,10),(14,7)]:
            p.line(SUN[4],x-1,y-1,x,y+1,x+1,y)
        for x,y in [(13,18),(15,20),(18,21),(21,20),(24,18)]:
            p.dot(BONE,x,y,1)
    elif key=='iron':
        loop(p,SUN,5,26,3)
        path(p,EBONY,5,26,21,10,w=5)
        for i in range(4):
            x=5+3*i
            p.line(STEEL[3],x-2,29-x,x+2,33-x)
            p.spot(SUN[4],x-2,29-x)
        p.fill(STEEL[1],9,9,15,2,29,12,25,21,19,19,17,17,15,17)
        p.fill(STEEL[3],10,8,15,2,29,12,25,16)
        p.line(STEEL[5],10,8,15,2,26,9)
        for x,y in [(10,6),(21,14)]:
            p.fill(STEEL[2],x,y,x+4,y-4,x+8,y-1,x+4,y+6,x,y+3)
            p.line(STEEL[4],x,y,x+4,y-4,x+8,y-1,x+4,y+5,x,y+3,x,y)
            p.spot(WHITE,x+2,y+1)
        p.jewel(SUN,18,12,3,4)

    elif key=='dune':
        for x,y,r in [(16,25,13),(14,19,10),(17,13,6),(15,8,5)]:
            p.fill(WOOD[1],x-r,y+1,x-r+3,y-5,x+1,y-7,x+r-2,y-4,x+r,y+1,x,y+2)
            p.fill(WOOD[3],x-r,y,x-r+3,y-5,x+1,y-7,x+2,y-4,x-3,y+1)
            p.fill(SUN[3],x-r+3,y-5,x+1,y-7,x+4,y-5,x-1,y-3)
            p.line(BONE[4],x-r+1,y-2,x-r+4,y-5,x+1,y-7)
        path(p,GOLD,7,11,10,16,20,15,23,12,w=3)
        ribbon(p,GOLD,18,15,20,25,18,29,13,27,16,20,15,14)
        p.line(GOLD[4],18,16,17,24,15,27)
        ribbon(p,GOLD,19,15,21,18,27,26,24,29,21,26,18,19)
        p.orb(GOLD,19,16,3)
        p.line(GOLD[5],9,13,12,15,18,15)
    elif key=='echo':
        p.fill(EBONY[2],2,4,8,5,15,3,23,5,29,4,28,10,23,9,14,7,7,11,3,9)
        p.line(VIOLET[4],3,4,8,5,15,3,23,5,29,4)
        p.line(VIOLET[2],3,8,5,6,9,7,6,9,16,6,26,8,24,6)
        for x,y,h in [(8,13,11),(16,11,18),(24,13,11)]:
            p.line(VIOLET[2],x,6,x,y,w=2)
            p.dot(SUN,x,y,2)
            p.bar(GOLD[1],x-2,y+1,x+2,y+h)
            p.bar(SUN[4],x-1,y+1,x,y+h-1)
            p.line(BONE[5],x-1,y+2,x-1,y+6)
            p.line(GOLD[2],x-2,y+8,x+1,y+6)
            p.line(EBONY[1],x-1,y+h,x+1,y+h)
            p.line(GOLD[3],x-2,y+h-1,x+2,y+h-1)
    elif key=='dawn':
        for i in range(13):
            a=i*pi/12
            r=14 if i%2==0 else 11
            p.line(GOLD[4],16,17,16+round(cos(a)*r),17-round(sin(a)*r))
        p.orb(GOLD,16,17,9)
        p.rim(GOLD[5],8,9,24,25)
        p.oval(GOLD[4],10,11,22,23)
        p.line(RED[2],4,22,9,19,13,21,18,18,26,23,w=5)
        for x,y in ((7,19),(14,21),(20,18),(26,21)):
            p.orb(RED,x,y,4)
            p.line(SUN[4],x-3,y,x-1,y-3,x+1,y-3,x+3,y-1)
        p.line(RED[3],9,29,12,25,22,22,w=3)
        p.line(ROSE[4],9,28,13,24,21,22)
        flower(p,21,23,ROSE)
        p.glint(GOLD,12,13)
    elif key=='venom':
        p.fill(VIOLET[1],5,9,10,3,16,5,22,3,27,8,24,14,19,18,24,23,21,28,11,28,7,23,13,16)
        p.fill(EBONY[1],7,9,13,6,19,6,25,9,18,16,14,16)
        p.line(VIOLET[4],8,14,6,9,12,4,16,6,21,3,26,9,23,14)
        p.orb(VIOLET,16,22,8)
        p.bar(STEEL[2],13,9,19,16)
        for y in (10,14):
            p.line(STEEL[4],12,y,20,y)
        p.fill(MOSS[2],10,20,16,18,21,19,22,22,20,26,17,28,11,25)
        p.fill(JADE[3],10,20,16,18,21,19,18,21,12,22)
        p.line(MOSS[5],10,20,17,18,21,19)
        p.rim(STEEL[4],8,15,24,29)
        p.glint(MOSS,14,22)
        for s in [-1,1]:
            p.fill(STEEL[3],16,4,16+6*s,3,16+10*s,7,16+5*s,9,16,8)
            p.line(STEEL[5],16,4,16+6*s,3,16+10*s,7)
            p.line(WHITE,16+5*s,8,16+4*s,12)
            p.dot(MOSS,16+4*s,6)
        p.jewel(VIOLET,16,28,3,2)


def draw(key):
    p=Tile()
    for artist in (guards,depths,returners,masters):
        artist(p,key)
    assert p.image.getbbox(),key
    return p.finish()


def write(g):
    for key in ORDER:
        name = 'courier_satchel' if key == 'satchel' else 'recovered/' + key
        g.save(draw(key), g.ASSETS / ('textures/item/' + name + '.png'))
        g.item_model(name, name)
        g.write_json(g.ASSETS / ('items/' + name + '.json'), {
            'model': {'type': 'minecraft:model', 'model': 'wildercord:item/' + name}
        })
    g.write_json(g.DATA / 'recipe/courier_satchel.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': ['minecraft:leather', 'minecraft:rabbit_hide', 'minecraft:paper', 'minecraft:string'],
        'result': {'id': 'wildercord:courier_satchel'}
    })
    g.unlock_advancement('wildercord:courier_satchel', 'minecraft:rabbit_hide')
