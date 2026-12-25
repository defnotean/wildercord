"""Twenty staffs, including independent silhouettes for the greater focuses."""
from pixel_tools import (
    Tile, WHITE, INK, CLEAR, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    VIOLET, BLUE, ICE, AZURE, JADE, MOSS,
)

# Haft, binding and emitted light.
LACQUER = {
    'fire':    (WOOD, GOLD, FLAME),
    'frost':   (STEEL, BLUE, ICE),
    'earth':   (WOOD, GOLD, JADE),
    'arcane':  (VIOLET, GOLD, VIOLET),
    'storm':   (BLUE, STEEL, GOLD),
    'wind':    (BONE, STEEL, AZURE),
    'life':    (WOOD, MOSS, JADE),
    'void':    (EBONY, VIOLET, VIOLET),
    'time':    (WOOD, GOLD, GOLD),
    'blood':   (BONE, RED, RED),
}


def rod(p, shaft, metal, long=False):
    end = 26 if long else 21
    p.line(shaft[0],3,28,end,31-end,w=5)
    p.line(shaft[2],3,28,end,31-end,w=3)
    p.line(shaft[4],3,27,end-1,31-end)
    p.line(shaft[3],4,27,end,31-end)
    for n in (4,10,15):
        p.line(metal[0],n-2,30-n,n+1,33-n,w=2)
        p.line(metal[3],n-1,29-n,n+2,32-n,w=2)
        p.line(metal[5],n-1,29-n,n,30-n)
        p.spot(metal[2],n+2,32-n)
    p.dot(metal,3,28)


def kindle(p,x=0,y=0):
    p.fill(FLAME[0],13+x,12+y,16+x,8+y,16+x,11+y,20+x,7+y,25+x,6+y,
           29+x,1+y,29+x,8+y,27+x,13+y,21+x,18+y,15+x,17+y)
    p.fill(FLAME[2],14+x,12+y,16+x,13+y,21+x,8+y,25+x,7+y,28+x,4+y,
           27+x,10+y,24+x,14+y,20+x,16+y,15+x,16+y)
    p.fill(FLAME[3],15+x,13+y,21+x,9+y,26+x,8+y,28+x,5+y,25+x,11+y,20+x,14+y)
    p.fill(FLAME[4],16+x,12+y,22+x,9+y,25+x,9+y,23+x,11+y,20+x,11+y,18+x,14+y)
    p.line(FLAME[5],17+x,12+y,20+x,10+y,22+x,10+y,w=2)
    p.spot(WHITE,19+x,11+y,26+x,7+y)


def mint(p, x,y, big=False):
    p.fill(MOSS[0],x-5,y,x-4,y-3,x-1,y-5,x+1,y-2,x+5,y-6,x+5,y-2,x+2,y+2,x-3,y+2)
    p.fill(MOSS[3],x-4,y-1,x-2,y-4,x+1,y,x+4,y-5,x+4,y-1,x+1,y+1)
    p.line(MOSS[4],x-3,y-2,x-2,y-3,x,y)
    p.line(MOSS[5],x+1,y-1,x+3,y-3)
    if big:
        p.line(MOSS[1],x,y+2,x+1,y-1)


def vortex(p,x,y,mat):
    p.oval(mat[0],x-7,y-7,x+7,y+7)
    p.oval(mat[2],x-6,y-6,x+6,y+6)
    p.line(mat[3],x-5,y+2,x-5,y-1,x-1,y-5,x+3,y-5,x+5,y-2,w=2)
    p.line(mat[5],x+5,y-1,x+2,y-4,x,y-4,x-3,y-1,x-3,y+1,x-1,y+3,x+1,y+3,
           x+3,y+1,x+3,y-1,x+1,y-2,x-1,y)
    p.line(mat[4],x-5,y+2,x-2,y+5,x+1,y+5,x+4,y+3)
    p.line(mat[4],x+1,y-1,x,y+1,x-1,y+1)
    p.spot(WHITE,x,y,x+1,y-1,x-4,y-1)


def bolt(p,x=0,y=0):
    p.fill(GOLD[0],24+x,3+y,30+x,1+y,25+x,8+y,30+x,8+y,17+x,19+y,21+x,11+y,15+x,11+y)
    p.fill(GOLD[3],24+x,4+y,28+x,2+y,23+x,9+y,28+x,9+y,19+x,16+y,23+x,10+y,17+x,10+y)
    p.fill(GOLD[4],24+x,4+y,28+x,2+y,21+x,9+y,18+x,9+y)
    p.line(WHITE,18+x,9+y,25+x,4+y)
    p.line(GOLD[5],22+x,10+y,26+x,10+y,20+x,15+y)


def sprig(p, key):
    if key=='fire':
        mint(p,12,12)
        p.cord(WOOD,10,21,14,16,13,10,15,5)
        p.cord(WOOD,14,18,21,18,27,12)
        p.cord(GOLD,15,12,16,15,21,16)
        kindle(p)
        p.line(GOLD[4],14,13,16,16,20,17)
    elif key=='frost':
        p.fill(ICE[0],12,13,18,5,30,1,25,13,18,20)
        p.fill(ICE[3],14,13,19,6,28,3,24,12,18,18)
        p.fill(ICE[4],14,13,19,6,28,3,20,11,16,16)
        p.fill(ICE[1],20,11,24,12,18,18)
        p.line(WHITE,14,14,20,7,28,3,24,8)
        p.line(ICE[5],18,7,22,9,24,12)
        p.line(ICE[2],13,12,18,8)
        p.cord(STEEL,12,11,13,16,17,19,21,19)
        p.line(STEEL[5],6,24,10,20)
    elif key=='earth':
        p.orb(STEEL,21,10,9)
        p.fill(STEEL[1],13,10,16,5,24,3,29,8,26,13,19,18,14,15)
        p.fill(STEEL[4],14,9,17,5,23,4,21,6,18,6,17,10)
        p.fill(STEEL[3],24,11,28,8,27,13,23,15)
        p.jewel(JADE,21,10,5,5)
        p.glint(ICE,21,10)
        mint(p,14,9)
        mint(p,21,6)
        mint(p,14,17)
        p.line(GOLD[5],10,17,14,21)
    elif key=='arcane':
        p.fill(VIOLET[0],12,13,17,5,29,1,29,12,19,20)
        p.fill(VIOLET[2],14,13,18,6,28,2,27,12,19,18)
        p.fill(VIOLET[4],14,13,18,6,28,2,20,11)
        p.fill(VIOLET[3],14,13,20,11,19,18)
        p.line(VIOLET[5],15,12,18,6,23,9,27,12)
        p.line(WHITE,17,7,21,6,27,3)
        p.line(VIOLET[1],20,11,27,5)
        p.cord(GOLD,10,16,10,11,14,8,w=2)
        p.cord(GOLD,15,21,20,21,24,17,w=2)
        p.glint(VIOLET,17,9)
    elif key=='storm':
        p.cord(BLUE,15,17,12,12,13,8,17,5)
        p.cord(BLUE,14,17,19,20,24,17,25,14)
        p.line(ICE[4],6,25,7,22,10,22,12,18)
        bolt(p)
    elif key=='wind':
        p.orb(STEEL,21,10,9)
        vortex(p,21,10,AZURE)
        p.cord(BONE,12,13,12,17,17,19)
        for x,y in ((8,15),(15,23)):
            p.fill(COPPER[0],x-3,y-3,x,y-2,x,y-4,x+3,y,x+2,y+3,x-3,y)
            p.line(COPPER[3],x-2,y-2,x+2,y+1,w=2)
            p.spot(COPPER[5],x-1,y-1)
    elif key=='life':
        p.cord(MOSS,6,27,5,21,12,21,13,11,16,7,w=2)
        mint(p,9,20)
        p.cord(WOOD,13,17,19,17,23,13)
        p.fill(JADE[0],16,9,21,4,29,1,28,11,23,15,17,14)
        p.fill(JADE[3],17,9,21,5,28,2,27,10,22,14,18,13)
        p.fill(JADE[1],18,13,28,2,26,10,22,14)
        p.line(JADE[5],18,9,22,5,26,4)
        p.glint(JADE,21,7)
        p.cord(MOSS,15,16,15,11,13,8,w=2)
        p.cord(MOSS,16,16,23,14,27,15,w=2)
    elif key=='void':
        p.fill(EBONY[0],12,12,16,4,22,2,25,3,19,6,17,11,20,15,25,15,30,11,28,16,21,20,14,18)
        p.line(EBONY[3],15,16,14,12,17,5,22,3,17,8,16,13,19,16,25,17,28,15,w=2)
        p.line(EBONY[5],13,12,17,5,21,3)
        p.fill(VIOLET[2],17,10,23,5,26,5,30,9,25,14,22,14)
        p.fill(VIOLET[4],18,10,23,7,26,7,29,9,25,12,22,12)
        p.line(VIOLET[5],21,9,25,8,27,10)
        p.line(INK,24,6,23,13,w=2)
        p.spot(WHITE,23,8)
        p.jewel(VIOLET,13,18,3,3)
    elif key=='time':
        p.line(WOOD[0],7,24,6,19,10,16,13,18,10,21,w=4)
        p.line(WOOD[4],7,24,6,19,10,16,12,18,10,20,9,19)
        p.line(WOOD[0],11,23,13,25,16,23,16,20,19,18,w=4)
        p.line(WOOD[3],11,23,13,25,16,23,16,20,19,18)
        p.fill(STEEL[0],17,3,29,8,22,20,11,14)
        p.fill(ICE[5],18,5,27,9,20,11,21,18,13,14,19,11)
        p.fill(GOLD[4],19,7,25,9,20,11)
        p.fill(GOLD[3],14,14,19,13,20,17)
        p.line(GOLD[5],18,14,20,10)
        p.line(STEEL[4],14,12,17,11,16,7)
        p.line(STEEL[4],22,16,22,13,26,11)
        p.line(GOLD[5],18,9,20,10)
        p.cord(GOLD,17,2,29,8)
        p.cord(GOLD,11,14,22,20)
    elif key=='blood':
        p.cord(EBONY,15,16,14,10,17,4)
        p.cord(EBONY,15,17,22,17,28,12)
        p.fill(RED[0],18,11,28,1,29,11,25,15,20,15)
        p.fill(RED[2],19,11,27,3,27,11,24,14,20,14)
        p.fill(RED[4],20,10,26,5,23,11,20,12)
        p.line(WHITE,21,10,24,7)
        p.line(RED[2],8,23,11,22,12,19)
        p.fill(EBONY[2],10,17,9,12,15,16,20,22,15,21)
        p.line(EBONY[4],10,14,13,18,12,19)


def wing(p,x,y,side,mat):
    for i in range(3):
        a,b = x+side*i,y-3*i
        p.fill(mat[0],a,b+4,a+8*side,b+1,a+10*side,b-3,a+3*side,b-1,a,b)
        p.fill(mat[3],a,b+3,a+7*side,b+1,a+9*side,b-2,a+3*side,b)
        p.line(mat[5],a+2*side,b,a+8*side,b-2)


def crown(p, key):
    if key=='fire':
        p.line(FLAME[3],3,28,6,24,9,23,11,19,14,19)
        p.fill(GOLD[0],10,19,8,15,9,10,17,3,13,10,17,15,21,18,26,14,
               30,8,29,17,23,22,18,22,15,20)
        p.fill(GOLD[2],10,17,10,11,14,7,12,12,18,16,23,18,29,12,28,17,23,21,16,20)
        p.line(GOLD[5],10,15,11,10,15,6)
        p.line(GOLD[4],18,19,23,19,28,15,w=2)
        kindle(p,-1,0)
        p.line(FLAME[3],16,10,19,5,23,3,26,2)
        p.fill(FLAME[2],14,13,17,5,22,2,21,6,23,9)
        p.line(FLAME[5],16,10,18,7,20,8,23,10,23,12)
        p.fill(FLAME[4],15,12,18,9,23,10,21,14,18,13)
        p.spot(WHITE,17,10,18,10,19,10,17,11)
        p.dot(GOLD,13,18,4)
        p.dot(JADE,13,18)
    elif key=='frost':
        # Light and shadow facets share the center but every ray has its own tip.
        tips = [(19,1),(28,3),(30,12),(28,21),(19,23),(10,21),(8,12),(10,3)]
        inner = [(21,7),(24,10),(24,14),(21,17),(17,17),(14,14),(14,10),(17,7)]
        for i,(x,y) in enumerate(tips):
            p.fill(ICE[3],*inner[i-1],x,y,19,12)
            p.fill(ICE[1],*inner[i],x,y,19,12)
            p.line(ICE[4],x,y,19,12)
            p.line(ICE[5],x,y,*inner[i-1])
        p.line(WHITE,11,12,27,12)
        p.line(WHITE,19,4,19,20)
        p.dot(STEEL,11,20)
        p.dot(ICE,3,28)
    elif key=='earth':
        p.cord(MOSS,3,26,6,27,7,22,14,22,14,16,w=2)
        mint(p,8,24)
        p.jewel(JADE,14,10,5,8)
        p.jewel(JADE,25,10,5,8)
        p.jewel(JADE,20,9,6,9)
        p.line(JADE[4],20,4,20,16)
        for x,y in [(10,12),(26,12),(12,16),(24,16),(19,18)]:
            p.fill(STEEL[0],x-3,y-2,x,y-4,x+4,y-1,x+3,y+4,x-2,y+3)
            p.fill(STEEL[2],x-2,y-2,x,y-3,x+3,y-1,x+2,y+3,x-2,y+2)
            p.fill(STEEL[4],x-2,y-2,x,y-3,x+2,y-1,x-1,y+1)
            p.line(BONE[5],x-2,y-2,x,y-3)
        p.line(MOSS[3],9,18,13,16,15,17)
        p.line(GOLD[3],13,18,16,21,w=2)
    elif key=='arcane':
        p.cord(GOLD,6,25,7,22,10,22,11,19,w=1)
        p.fill(GOLD[0],29,15,26,20,21,22,15,21,10,17,9,10,12,5,17,2,23,1,
               28,3,21,4,16,8,16,13,20,17,24,18)
        p.fill(GOLD[3],27,17,23,20,16,20,11,16,10,10,13,5,19,2,25,2,19,4,
               15,8,15,14,20,18,24,19)
        p.line(GOLD[5],11,13,11,9,15,4,19,3,24,2,w=2)
        p.line(GOLD[1],12,16,15,17,14,12,15,7)
        p.jewel(VIOLET,23,11,7,7)
        p.line(VIOLET[5],17,11,29,11)
        p.line(WHITE,23,5,23,16)
        p.dot(GOLD,13,18,3)
        p.dot(VIOLET,13,18)
    elif key=='storm':
        p.line(ICE[4],4,27,6,24,9,24,10,21,14,20)
        wing(p,15,13,-1,BLUE)
        wing(p,22,14,1,BLUE)
        for x,y,r in ((23,7,5),(15,7,6),(26,10,4),(11,10,4),(19,10,6)):
            p.orb(BLUE,x,y,r)
            p.oval(STEEL[4],x-r+1,y-r+1,x,y-r+3)
            p.spot(WHITE,x-2,y-r+2)
        bolt(p,-3,3)
        p.line(GOLD[4],17,17,13,22,17,21,15,24)
    elif key=='wind':
        p.line(ICE[3],4,29,10,23,11,18)
        wing(p,16,16,-1,STEEL)
        p.fill(STEEL[0],16,16,20,15,27,22,27,29,23,24,23,28,17,22)
        p.fill(STEEL[4],18,17,22,18,26,22,26,26,22,21,22,26,18,21)
        p.line(WHITE,18,18,23,23)
        p.orb(STEEL,21,10,9)
        vortex(p,21,10,AZURE)
        p.dot(STEEL,13,17,4)
        p.jewel(AZURE,13,17,3,3)
    elif key=='life':
        p.cord(MOSS,5,21,10,21,13,17,w=2)
        p.cord(WOOD,13,20,17,14,15,6,w=4)
        p.cord(WOOD,16,16,24,14,26,9,w=4)
        p.cord(WOOD,15,16,10,14,6,9,w=3)
        # Boughs overhang the fork below the fruit.
        for x,y,r in ((7,9,5),(13,6,5),(19,5,4),(24,7,5),(10,10,5),
                      (27,11,3),(6,11,4),(23,11,4),(17,8,5)):
            p.orb(MOSS,x,y,r)
            p.line(MOSS[4],x-2,y-1,x,y-3,x+1,y-2)
            p.spot(MOSS[1],x-1,y+1,x+2,y+2)
        p.line(WOOD[4],12,19,16,16,14,12)
        p.jewel(GOLD,17,13,4,5)
        p.glint(GOLD,17,13)
        mint(p,10,19)
    elif key=='void':
        p.fill(EBONY[1],6,20,13,15,10,8,18,10,16,4,25,11,29,18,23,16,
               22,21,17,20,13,23)
        p.cord(EBONY,11,19,10,10,14,5,20,2)
        p.cord(EBONY,12,17,18,21,23,21,28,16)
        p.orb(VIOLET,21,11,8)
        p.line(VIOLET[5],15,13,15,10,18,6,22,5,26,7,27,10,w=2)
        p.line(VIOLET[4],23,16,27,13,27,8)
        p.oval(INK,17,7,25,15)
        p.fill(EBONY[2],12,10,14,4,17,2,19,3,19,10,16,6)
        p.line(EBONY[4],12,9,15,4,17,3)
        p.fill(EBONY[2],19,18,23,18,29,13,28,20,22,23)
        p.fill(EBONY[1],21,4,25,1,29,2,30,9,26,6)
        p.line(EBONY[4],22,4,26,2,29,4,30,9)
        p.fill(EBONY[2],13,16,8,15,8,11,10,6,15,5,11,11,16,15)
        p.line(EBONY[4],8,12,11,6,15,5)
        p.line(VIOLET[4],21,14,24,12,25,9)
        p.line(EBONY[4],21,18,24,18,28,15)
        p.jewel(VIOLET,11,20,3,4)
    elif key=='time':
        p.orb(GOLD,20,11,10)
        for x,y in ((11,7),(15,3),(21,2),(27,5),(29,11),(28,16),(24,20),(19,20)):
            p.dot(GOLD,x,y)
        p.rim(GOLD[4],11,2,29,20)
        p.oval(EBONY[0],12,3,28,19)
        p.rim(GOLD[2],12,3,28,19)
        for x,y in ((20,4),(27,11),(20,18),(13,11),(15,6),(25,6),(25,16),(15,16)):
            p.spot(GOLD[4],x,y)
        p.line(GOLD[3],15,7,20,11,26,5,w=2)
        p.line(GOLD[5],16,7,20,10,25,5)
        p.dot(GOLD,20,11)
        p.fill(RED[1],6,12,16,16,12,24,3,19)
        p.fill(RED[4],7,13,14,16,9,17,11,22,5,19,9,17)
        p.line(WHITE,7,14,9,16,12,16)
        p.cord(GOLD,6,12,16,16,w=2)
        p.cord(GOLD,3,19,12,23,w=2)
    elif key=='blood':
        for side in (-1,1):
            def bat(*coords):
                return tuple(17+side*a if i%2==0 else a for i,a in enumerate(coords))
            p.fill(RED[0],*bat(0,10,6,4,9,1,12,6,13,16,10,13,6,14,4,18,0,15))
            p.fill(RED[2],*bat(1,10,7,5,9,3,11,7,12,13,9,11,5,13,3,16,1,14))
            p.line(RED[4],*bat(0,10,7,5,9,3,11,7))
            p.line(RED[0],*bat(8,6,6,12))
        p.cord(BONE,9,15,15,19,21,18,w=2)
        p.fill(RED[0],10,9,14,6,17,9,20,6,24,9,23,13,17,19,11,13)
        p.fill(RED[3],11,10,14,7,17,10,20,7,23,10,22,13,17,17,12,13)
        p.fill(RED[1],13,11,17,12,20,10,17,17)
        p.line(RED[5],12,10,14,8,17,11,21,8)
        p.line(RED[4],17,11,17,16)
        p.dot(RED,10,21,2)

def draw(name, phase):
    key = name.removeprefix('greater_').removesuffix('_staff')
    greater = name.startswith('greater_')
    p = Tile()
    shaft,band,light = LACQUER[key]
    if greater and key in ('fire','arcane','storm','time'):
        shaft = EBONY
    rod(p,shaft,band)
    if greater:
        crown(p,key)
    else:
        sprig(p,key)
    p.shimmer(phase,21,10,light)
    return p.finish()
