"""Inventory silhouettes and metal ramps for WilderCord equipment."""
from pixel_tools import (
    Tile, ramp, INK, WHITE, CLEAR, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    VIOLET, BLUE, ICE, AZURE, JADE, MOSS,
)
from staff_art import mint

ASH = ramp('200e1b 341929 4b2330 73303b ab3e36 ef7352')
ROCK = ramp('222125 403e41 676161 96908b bdb8b1 edeae2')
OLIVE = ramp('242219 434121 65672b 929042 bcc25b f1eca1')
PEARL = ramp('211841 3e3066 706397 9e90d9 cbc5ef fcf7ff')
NAVY = ramp('0b1027 101945 202872 3646a4 5368db b4c4ff')
SUITS = {
    'emberweave':(ASH,GOLD,FLAME), 'rimebound':(ICE,STEEL,ICE),
    'stonebound':(ROCK,WOOD,MOSS),
}
UNIQUE = set(('abyssal_diving_helm bathysphere_chestplate kelp_weave_greaves trench_boots '
              'mossveil_cowl mirror_thread_mantle reedwater_waders rootbound_greaves '
              'sovereign_crown sovereigns_mantle dewglass_spectacles breath_sash').split())
NAMES = UNIQUE | {s+'_'+piece for s in SUITS for piece in ('helmet','chestplate','leggings','boots')}


def side(mirror):
    def points(*coords):
        if not mirror:
            return coords
        return tuple(31-c if i%2==0 else c for i,c in enumerate(coords))
    return points


def horn(p,flip,x=0,y=0,small=False):
    def curve(*coords):
        m = .68 if small else 1.0
        return side(flip)(*(round(c*m)+(x if i%2==0 else y) for i,c in enumerate(coords)))
    p.fill(RED[0],*curve(11,13,5,15,1,11,2,7,7,4,9,1,9,6,6,9))
    p.fill(COPPER[2],*curve(10,12,5,13,2,10,3,7,7,5,9,1,8,6,5,9))
    p.fill(GOLD[3],*curve(3,11,3,8,6,6,9,2,7,6,6,9))
    p.line(GOLD[5],*curve(3,10,4,7,7,5))
    p.line(RED[2],*curve(3,12,7,10,9,12),w=2)


def frost(p,x,y,w,h):
    p.fill(ICE[0],x,y,x+w,y+h//2,x,y+h,x-w,y+h//2)
    p.fill(ICE[2],x,y+1,x+w-1,y+h//2,x,y+h-1,x-w+1,y+h//2)
    p.fill(ICE[4],x,y+1,x,y+h-1,x-w+1,y+h//2)
    p.fill(ICE[5],x,y+1,x,y+h//2,x-w+1,y+h//2)
    p.line(ICE[3],x+1,y+2,x+w-1,y+h//2)
    p.spot(WHITE,x-1,y+h//2-1)


def moss(p,x,y):
    p.fill(MOSS[0],x-5,y+4,x-4,y,x-1,y-2,x+4,y-1,x+5,y+4,x+2,y+2,x,y+5,x-1,y+2)
    p.fill(MOSS[2],x-4,y+2,x-3,y,x,y-1,x+4,y,x+4,y+2,x+2,y+1,x,y+4,x-1,y+1)
    p.line(MOSS[3],x-4,y+2,x-2,y,x+2,y-1,w=2)
    p.spot(MOSS[4],x-3,y+1,x-2,y,x,y)


def blaze(p,x,y):
    p.fill(FLAME[1],x-2,y+5,x-6,y,x-5,y-4,x-3,y-1,x-1,y,x,y-6,x+2,y-2,x+5,y-4,
           x+5,y+1,x+1,y+5)
    p.line(FLAME[3],x-4,y-2,x-4,y,x,y+4,x+4,y,x+4,y-2,w=2)
    p.line(FLAME[4],x-3,y-1,x,y+2,x+3,y-1)
    p.line(GOLD[5],x,y-3,x,y+4)


def helmet(p,key,mat,trim,accent):
    ember,ice = key=='emberweave',key=='rimebound'
    p.fill(mat[0],4,14,6,9,11,5,15,3,21,5,26,9,28,15,27,24,21,28,10,28,4,23)
    for right in (False,True):
        q=side(right)
        p.fill(mat[2 if right else 3],*q(5,14,8,8,14,5,16,6,15,19,9,17))
        p.fill(mat[1],*q(4,16,11,20,11,28,5,23))
        p.line(mat[4],*q(6,13,10,8,14,6))
        p.fill(INK,*q(7,15,16,19,16,29,12,27,7,22))
        if ember:
            horn(p,right,0,0)
            p.line(GOLD[1],*q(7,14,15,18,15,20,7,16,7,23,11,26,11,29),w=2)
            p.line(GOLD[4 if right else 5],*q(7,14,15,18),w=2)
            p.line(GOLD[3],*q(7,16,7,23,11,26,11,29))
            for x in (9,13):
                a,b = q(x,19 if x==9 else 21)
                p.bar(FLAME[2],a,b,a+1,b+4)
                p.line(FLAME[4],a,b+1,a,b+3)
        elif ice:
            x,y=q(6,5)
            frost(p,x,y,3,12)
            p.line(STEEL[2],*q(6,14,15,18,15,28,7,23,7,15),w=3)
            p.line(STEEL[5],*q(6,14,15,18,15,28,7,23,7,15))
            for x in (10,13):
                p.line(STEEL[3],*q(x,17,x,24),w=2)
                p.line(STEEL[5],*q(x,17,x,23))
            p.fill(ICE[2],*q(3,21,9,24,9,28,5,25))
            p.line(ICE[5],*q(3,21,8,24))
        else:
            p.fill(ROCK[3],*q(6,18,10,21,15,21,14,30,7,25))
            p.line(ROCK[5],*q(7,19,14,21,14,29))
            p.line(ROCK[1],*q(10,22,10,26),w=2)
            p.line(ROCK[5],*q(6,16,13,18))
            p.dot(WOOD,*q(5,16),2)
            moss(p,*q(9,8))
            p.line(MOSS[2],*q(6,21,4,24,8,27),w=2)
    if ember:
        blaze(p,15,10)
    elif ice:
        p.fill(STEEL[4],8,13,10,9,15,6,21,9,23,13,15,17)
        p.line(STEEL[5],10,9,15,15,21,10)
        frost(p,15,1,5,14)
    else:
        p.fill(ROCK[1],12,9,16,3,20,3,17,8,17,17,15,20,12,17)
        p.fill(ROCK[4],13,9,16,4,19,4,16,8,16,17,13,17)
        p.line(ROCK[5],13,14,13,9,16,4)
        p.dot(COPPER,15,13)


def coat(p,key,mat,trim,accent):
    ember,ice,rock = key=='emberweave',key=='rimebound',key=='stonebound'
    p.fill(mat[0],7,6,12,3,19,3,24,6,29,18,24,19,23,26,16,30,8,26,7,19,2,18)
    p.oval(trim[1],10,3,21,9)
    p.oval(INK,11,4,20,8)
    for right in (False,True):
        q=side(right)
        lit=3 if not right else 2
        p.fill(mat[lit],*q(7,8,10,6,16,11,16,26,10,23,7,16))
        p.line(trim[4],*q(10,5,11,7,15,10),w=2)
        p.line(trim[5],*q(11,4,15,3))
        p.fill(mat[0],*q(7,16,11,21,9,28,5,26,7,21))
        p.fill(mat[lit],*q(8,19,10,21,9,26,6,25))
        p.line(trim[4],*q(6,22,9,23))
        p.fill(mat[lit],*q(6,9,10,11,6,18,2,17))
        p.line(mat[4],*q(3,17,7,13))
        for y in (19,23):
            p.fill(mat[0],*q(9,y-4,16,y+1,16,y+7,10,y+2))
            p.fill(mat[lit],*q(10,y-2,16,y+2,16,y+6,10,y+1))
            p.line(accent[2] if ember else mat[4],*q(10,y-1,15,y+3))
        p.fill(mat[0],*q(1,13,2,7,6,4,10,5,12,11,7,13,4,16))
        p.fill(mat[lit],*q(2,12,3,7,6,5,9,6,11,10,6,12,4,15))
        p.line(mat[4],*q(3,9,6,6,9,7))
        p.line(trim[3],*q(1,13,4,15,9,11),w=2)
        if ember:
            horn(p,right,0,3,True)
            horn(p,not right,17,1,True)
        if ice:
            p.fill(ICE[1],*q(2,2,8,7,10,12,6,12,3,9))
            p.fill(ICE[4],*q(3,3,7,7,9,11,5,9))
            p.line(WHITE,*q(3,3,4,8,7,11))
            p.line(ICE[5],*q(1,8,4,10,5,13),w=2)
        if rock:
            moss(p,*q(6,6))
            p.line(MOSS[2],*q(8,14,12,16),w=2)
        p.dot(trim,*q(10,10),2)
    if ember:
        blaze(p,15,15)
    elif ice:
        frost(p,15,9,6,13)
    elif rock:
        p.fill(ROCK[1],9,15,15,10,22,15,17,20,14,20)
        p.fill(ROCK[3],9,15,15,10,22,15,16,17)
        p.line(ROCK[4],10,15,15,10,16,17)
        p.cord(WOOD,9,22,15,24,22,22,w=2)
        p.dot(COPPER,15,24)
    else:
        port(p,15,14,6)
        for s in (-1,1):
            x=16 if s==1 else 15
            p.cord(STEEL,x+8*s,13,x+12*s,17,x+12*s,22,x+7*s,25,w=3)
            p.line(STEEL[0],x+10*s,18,x+14*s,18)
            p.line(STEEL[0],x+10*s,21,x+14*s,21)
            p.dot(GOLD,x+5*s,22)
        p.cord(GOLD,9,26,22,26,w=2)

def legs(p,key,mat,trim,accent):
    p.bar(mat[0],7,3,24,10)
    for right in (False,True):
        q=side(right)
        p.fill(mat[0],*q(6,6,15,8,12,29,4,29,5,19,3,12))
        p.fill(mat[1],*q(5,10,14,9,10,27,5,28))
        p.fill(mat[3],*q(5,9,13,10,10,20,5,23))
        p.line(mat[4],*q(5,11,7,18,5,23))
        p.fill(mat[0],*q(9,5,14,6,13,10,8,16,2,15,6,9))
        p.fill(mat[3],*q(9,6,13,6,12,10,8,15,3,14,7,9))
        p.line(trim[4],*q(3,14,7,15,12,10,13,8),w=2)
        p.fill(mat[3],*q(6,23,10,21,11,27,5,29))
        p.line(trim[4],*q(5,28,8,25,11,28),w=2)
        x,y=q(8,19)
        if key=='rimebound':
            frost(p,x,14,5,11)
            p.line(ICE[5],*q(4,10,8,7,12,7))
        elif key=='emberweave':
            p.jewel(GOLD,x,y,5,5)
            p.jewel(RED,x,y,4,4)
            p.line(FLAME[3],*q(4,13,8,9,10,10,11,7),w=2)
            p.line(GOLD[4],*q(4,13,8,10,10,11))
        elif key=='stonebound':
            moss(p,*q(8,8))
            p.dot(COPPER,*q(7,14))
            p.fill(ROCK[1],*q(3,18,8,15,13,18,12,22,9,24,4,22))
            p.fill(ROCK[3],*q(4,18,8,16,12,18,9,23,5,21))
            p.fill(ROCK[4],*q(4,18,8,16,10,18,7,20))
            p.line(MOSS[2],*q(5,26,8,24,12,26),w=2)
        elif key=='kelp':
            for n in (4,9):
                p.fill(MOSS[1],*q(n+1,6,n+5,7,n+3,15,n-2,19,n,13))
                p.line(MOSS[3],*q(n+3,7,n+2,13,n-1,17),w=2)
                p.line(MOSS[4],*q(n+2,8,n+1,12,n-1,15))
            p.dot(OLIVE,x,19,4)
            p.line(MOSS[3],*q(8,19,5,24,5,27),w=3)
            p.line(MOSS[4],*q(8,19,11,24,10,28))
    p.cord(trim,7,4,24,4)
    p.bar(trim[0],12,1,19,7)
    p.bar(trim[4],13,2,18,6)
    p.bar(trim[0],14,3,17,5)
    p.line(trim[5],13,2,16,2)


def boots(p,key,mat,trim,accent):
    for x,y in ((2,2),(15,5)):
        def q(*coords):
            return tuple(v+(x if i%2==0 else y) for i,v in enumerate(coords))
        p.fill(mat[0],*q(5,2,14,1,14,23,10,25,1,25,0,22,1,19,6,16))
        p.fill(mat[2],*q(5,3,13,2,13,22,8,24,1,23,2,19,7,16))
        p.fill(mat[3],*q(2,20,7,17,10,18,10,22,7,23,1,22))
        p.line(mat[4],*q(2,20,6,18,8,19),w=2)
        p.line(mat[5],*q(3,20,5,19))
        p.line(trim[2],*q(1,24,8,24,14,22),w=2)
        p.line(trim[4],*q(1,23,7,23,11,22))
        p.fill(mat[3],*q(6,3,11,4,10,14,7,15))
        p.line(mat[4],*q(7,4,7,12))
        p.fill(mat[1],*q(4,2,9,0,15,1,15,6,10,8,4,6))
        p.fill(INK,*q(5,2,9,1,14,2,10,4))
        p.line(trim[3],*q(4,2,10,5,15,2),w=2)
        p.line(trim[5],*q(4,2,10,5,13,3))
        p.line(trim[1],*q(4,17,8,15,13,17),w=3)
        p.line(trim[4],*q(4,16,8,14,13,16))
        if key=='emberweave':
            p.line(FLAME[2],*q(7,14,11,11,9,9,13,6),w=2)
            p.line(FLAME[4],*q(7,14,11,11,9,9,13,6))
            p.line(RED[3],*q(3,20,7,19,8,21))
            p.line(GOLD[3],*q(5,7,2,3,3,0),w=2)
            p.line(GOLD[5],*q(4,6,2,3,3,0))
        elif key=='rimebound':
            p.fill(ICE[2],*q(6,9,13,4,15,0,15,8,8,15))
            p.fill(ICE[4],*q(5,3,8,7,8,14,5,10))
            p.line(ICE[5],*q(8,14,12,6,15,2),w=2)
            p.line(ICE[4],*q(5,6,8,10))
            p.line(STEEL[5],*q(5,15,9,17,14,14),w=2)
        elif key=='stonebound':
            p.fill(ROCK[2],*q(5,5,11,5,11,10,6,11))
            moss(p,x+9,y+4)
            p.dot(COPPER,x+12,y+9)
            p.line(MOSS[2],*q(5,17,8,15,11,17),w=3)
            p.dot(COPPER,x+12,y+18)
        elif key=='reedwater':
            p.fill(BONE[3],*q(4,3,9,4,15,2,14,6,15,9,11,7,7,10,3,8))
            p.line(BONE[5],*q(4,2,8,5,14,3),w=2)
            p.line(BONE[4],*q(6,5,5,8))
            p.line(OLIVE[3],*q(6,16,10,16,11,17),w=2)
            p.line(OLIVE[5],*q(7,11,7,14))
        elif key=='trench':
            p.line(WOOD[2],*q(5,8,14,7),w=4)
            p.line(WOOD[4],*q(5,7,14,6))
            p.bar(GOLD[3],*q(6,6,10,9))
            p.bar(GOLD[0],*q(7,7,9,8))
            p.line(GOLD[5],*q(6,6,9,6))
            p.dot(GOLD,x+7,y+16)
            p.line(AZURE[0],*q(1,23,7,24,14,22),w=3)
            p.line(AZURE[3],*q(1,22,7,23,13,21))
            p.spot(INK,*q(3,24,6,24,9,24))


def port(p,x,y,r):
    p.orb(GOLD,x,y,r)
    p.oval(AZURE[0],x-r+2,y-r+2,x+r-2,y+r-2)
    p.oval(AZURE[2],x-r+3,y-r+3,x+r-3,y+r-3)
    p.oval(AZURE[3],x-r+4,y-r+3,x+1,y+2)
    p.line(AZURE[4],x-2,y-r+4,x,y-r+4)
    for s in (-1,1):
        d = r//3
        p.line(GOLD[1],x+d*s,y-r+3,x+d*s,y+r-3)
        p.line(GOLD[3],x+d*s,y-r+3,x+d*s,y+r-3)
    p.line(GOLD[1],x-r+2,y,x+r-2,y,w=2)
    p.line(GOLD[3],x-r+2,y,x+r-2,y)
    p.spot(WHITE,x-1,y-2,x,y-2,x+1,y+1)


def diving(p):
    p.bar(GOLD[1],12,1,19,5)
    p.line(GOLD[5],12,1,19,1)
    p.orb(GOLD,15,15,12)
    p.fill(GOLD[1],7,20,23,20,27,28,22,30,10,30,5,28)
    p.line(GOLD[4],8,28,14,29,22,28,w=2)
    p.line(GOLD[3],7,23,15,25,23,23,w=2)
    for x,s in ((3,1),(28,-1)):
        p.oval(GOLD[0],x-2,9,x+2,20)
        p.oval(GOLD[2],x-1,10,x+1,19)
        p.line(GOLD[0],x,12,x,17)
        p.line(GOLD[5],x-1,11,x-1,16)
        p.cord(STEEL,x+2*s,20,x,23,x,26,x+3*s,28,w=2)
        p.line(STEEL[0],x-1,23,x+1,23)
        p.dot(GOLD,x+6*s,26)
    port(p,15,15,9)


def roots(p):
    for right in (False,True):
        q=side(right)
        p.fill(WOOD[0],*q(2,2,8,5,14,2,12,14,13,22,15,27,11,26,9,30,6,27,1,29,4,22))
        p.fill(WOOD[2],*q(3,4,8,7,13,4,10,16,12,24,8,26,4,26,6,20))
        p.line(WOOD[4],*q(4,6,7,10,7,20,3,27),w=2)
        p.line(WOOD[3],*q(12,6,10,10,9,19,12,25),w=2)
        p.line(BONE[4],*q(3,4,8,7,13,4))
        p.line(WOOD[1],*q(9,7,8,16,9,21),w=2)
        for x in (3,8,13):
            p.line(WOOD[1],*q(8,22,x,28),w=3)
            p.line(BONE[3],*q(8,21,x,27))
        p.line(MOSS[1],*q(2,20,10,14,13,9),w=3)
        p.line(MOSS[3],*q(2,20,10,14,13,9))
        p.line(MOSS[2],*q(4,11,8,15,11,19),w=2)
        p.line(MOSS[4],*q(2,10,5,13,7,13))
        p.fill(MOSS[2],*q(1,6,5,8,5,11,2,10))
        p.line(MOSS[4],*q(1,7,4,9))


def hood(p,mat,trim,short):
    top=1
    end=23 if short else 13
    p.fill(mat[0],2,end,7,end//2,12,top+1,17,top,21,3,25,end//2,29,end,17,end+4,12,end+4)
    for right in (False,True):
        q=side(right)
        p.fill(mat[2 if right else 3],*q(3,end,8,end//2,14,2,16,2,16,end-2,11,end+1))
        p.line(mat[4],*q(4,end-1,10,end//2,15,3))
        p.fill(mat[0],*q(5,end,15,end//2+1,16,end+3,11,end+2))
        p.line(trim[4],*q(13,end+3,5,end,15,end//2+1),w=2)
        if short:
            mint(p,*q(8,10))
            moss(p,*q(7,25))
            p.line(MOSS[4],*q(5,19,10,13))
        else:
            p.line(PEARL[5],*q(5,end-1,15,end//2+1))
    if short:
        p.fill(MOSS[0],6,22,15,13,16,13,25,22,17,26,14,26)
        p.fill(MOSS[1],11,23,16,20,20,23,16,26)
        p.line(MOSS[2],6,21,15,13,17,13,24,20)
        p.line(MOSS[3],12,7,15,4,19,4)
        p.line(MOSS[4],13,7,16,5,18,5)
    else:
        frost(p,15,2,3,6)


def cape(p,royal):
    mat,trim = (NAVY,GOLD) if royal else (PEARL,BONE)
    p.fill(mat[0],7,6,15,4,24,6,30,25,21,30,11,30,1,25)
    p.bar(mat[1],10,9,21,26)
    p.fill(mat[2],13,13,17,13,19,27,12,27)
    if royal:
        p.oval(NAVY[0],9,1,22,8)
        p.line(NAVY[3],9,4,15,8,22,4,w=3)
        p.line(GOLD[4],9,2,15,8,22,2,w=2)
    else:
        hood(p,PEARL,BONE,False)
    y=9 if royal else 15
    for right in (False,True):
        q=side(right)
        p.fill(mat[2],*q(8,y,14,y,11,29,7,27,2,25))
        p.fill(mat[3],*q(9,y+2,13,y+2,7,24,3,25))
        p.line(mat[1],*q(10,y+4,6,26))
        p.line(trim[3],*q(2,25,6,27,8,25,11,29,13,y),w=2)
        p.line(trim[5],*q(2,25,6,27,8,25,11,29))
        p.line(trim[4],*q(10,27,12,19))
        p.fill(trim[0],*q(1,y+3,6,y-3,10,y-4,15,y,10,y+4,6,y+5))
        p.fill(trim[3] if royal else PEARL[3],*q(2,y+3,6,y-2,10,y-3,14,y,10,y+3,5,y+4))
        p.line(trim[5],*q(2,y+3,8,y-2,11,y-2),w=2)
        p.line(trim[4],*q(4,y+4,9,y+3,13,y))
        if not royal:
            p.line(PEARL[5],*q(8,18,4,24))
            p.line(VIOLET[4],*q(7,22,9,20))
            p.line(ICE[5],*q(11,17,9,25))
    p.jewel(GOLD,15,y,5,5)
    p.jewel(AZURE if royal else ICE,15,y,3,3)


def crown(p):
    p.fill(GOLD[0],1,8,7,14,9,7,13,13,16,2,19,13,23,7,25,14,30,8,26,26,6,26)
    p.fill(GOLD[2],2,10,7,16,9,10,13,15,16,5,19,15,23,10,25,16,29,10,25,25,7,25)
    p.fill(GOLD[3],3,13,9,19,15,13,23,18,28,14,25,23,7,23)
    for x,y in ((3,10),(9,9),(16,5),(23,9),(28,10)):
        p.jewel(GOLD,x,y,3 if 5<x<26 else 2,4)
    p.oval(GOLD[1],5,22,26,28)
    p.oval(GOLD[0],8,25,23,28)
    p.line(GOLD[4],6,24,12,22,20,22,25,24,w=2)
    p.line(GOLD[4],3,12,7,17,10,16,13,16,16,8,19,16,22,17,25,17,28,12)
    p.jewel(GOLD,16,17,6,7)
    p.jewel(AZURE,16,17,4,5)
    p.dot(GOLD,8,20)
    p.dot(GOLD,23,20)


def glasses(p):
    p.cord(GOLD,6,19,25,19)
    for x in (8,23):
        p.cord(GOLD,x-5,15,x,6,x+3,5,x+5,8,w=2)
        p.orb(GOLD,x,19,7)
        p.orb(AZURE,x,19,5)
        p.line(AZURE[3],x-3,22,x+3,16)
        p.line(WHITE,x-4,19,x,15,w=2)
        p.line(AZURE[5],x,23,x+3,21)


def sash(p):
    for right in (False,True):
        q=side(right)
        p.fill(PEARL[1],*q(2,6,7,3,16,5,16,14,13,29,8,26,2,27,10,14,4,16))
        p.fill(PEARL[4],*q(11,14,15,15,12,27,8,24,3,26))
        p.fill(PEARL[4],*q(3,6,7,4,16,8,14,14,3,13))
        p.line(WHITE,*q(3,7,9,10,14,10),w=2)
        p.line(PEARL[5],*q(13,12,8,24),w=2)
        p.line(PEARL[3],*q(4,11,14,13))
    p.cord(GOLD,15,8,15,14,w=5)
    p.line(GOLD[5],14,9,14,13)


def draw(name):
    p=Tile()
    if name=='abyssal_diving_helm':
        diving(p)
    elif name=='bathysphere_chestplate':
        coat(p,'ocean',AZURE,GOLD,ICE)
    elif name=='kelp_weave_greaves':
        legs(p,'kelp',JADE,GOLD,MOSS)
    elif name=='trench_boots':
        boots(p,'trench',WOOD,COPPER,GOLD)
    elif name=='mossveil_cowl':
        hood(p,MOSS,OLIVE,True)
    elif name=='reedwater_waders':
        boots(p,'reedwater',OLIVE,BONE,OLIVE)
    elif name=='rootbound_greaves':
        roots(p)
    elif name in ('sovereigns_mantle','mirror_thread_mantle'):
        cape(p,name=='sovereigns_mantle')
    elif name=='sovereign_crown':
        crown(p)
    elif name=='dewglass_spectacles':
        glasses(p)
    elif name=='breath_sash':
        sash(p)
    else:
        key,piece = name.split('_')
        {'helmet':helmet,'chestplate':coat,'leggings':legs,'boots':boots}[piece](p,key,*SUITS[key])
    return p.finish()
