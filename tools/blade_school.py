"""Forged profiles drawn on the inventory diagonal. The grip and guard overlap
the heel of each blade and are inked last. See armory_art for the held models.
"""
from pixel_tools import (
    Tile, INK, CLEAR, WHITE, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    ROSE, VIOLET, BLUE, ICE, AZURE, JADE, MOSS,
)
from staff_art import rod


def grip(p, mat, metal, stud):
    p.cord(mat,3,28,12,19)
    for x in (5,8):
        p.line(mat[0],x-1,30-x,x+1,32-x)
        p.spot(metal[4],x-1,30-x)
    p.dot(metal,3,28,2)
    p.spot(stud[4],3,28)
    p.spot(WHITE,2,27)


def bevel(p, mat, left, center, right):
    """Three polylines running from the point to the guard."""
    p.fill(mat[1],*left,*right[::-1])
    p.fill(mat[3],*left,*center[::-1])
    p.line(mat[0],*right)
    p.line(mat[5],*left,w=2)
    p.line(mat[4],*center)
    for (x,y),(a,b) in zip(right,right[1:]):
        if y<b and x>=a:
            p.line(mat[2],(x-1,y),(a-1,b))
    p.spot(WHITE,left[0],left[1])


def quillons(p, metal, stud, tilt=0):
    p.cord(metal,5+tilt,15-tilt,11,20,16+tilt,26-tilt)
    p.line(metal[0],6+tilt,16-tilt,10,21,15+tilt,25-tilt)
    p.line(metal[5],5+tilt,14-tilt,11,19,17+tilt,25-tilt)
    p.dot(metal,11,20,4)
    p.jewel(stud,11,20,3,3)


def feathers(p, metal, stud):
    for i in range(3):
        x,y = 5+i*2,10+i
        p.fill(metal[0],x,y,x+5,y+6,x+6,21,x,19,x-2,16)
        p.fill(metal[3],x,y+2,x+4,y+6,x+4,19,x+1,18,x-1,15)
        p.line(metal[5],x,y+2,x+1,y+5,x+4,19)
        p.fill(metal[0],31-y,31-x,25-y,26-x,10,25-x,12,31-x,15,33-x)
        p.fill(metal[3],29-y,31-x,25-y,27-x,12,27-x,13,30-x,16,32-x)
        p.line(metal[5],29-y,31-x,26-y,30-x,12,27-x)
    p.jewel(stud,11,20,5,5)


def sun(p, x=11,y=20):
    for a,b in [(-8,-3),(-5,-7),(0,-9),(5,-6),(9,0),(7,5),(2,9),(-4,6)]:
        p.fill(GOLD[1],x+a,y+b,x-4,y,x,y-4,x+4,y,x,y+4)
        p.line(GOLD[4],x,y,x+a,y+b,w=2)
        p.spot(WHITE,x+a,y+b)
    p.orb(GOLD,x,y,5)
    p.oval(FLAME[4],x-3,y-3,x+3,y+3)
    p.line(GOLD[5],x-3,y,x,y-3,x+2,y-3)
    p.glint(GOLD,x-1,y-1)


def hook(p, x,y, mat):
    p.fill(mat[0],x,y,x+3,y-5,x+8,y-7,x+6,y-4,x+6,y-2,x+10,y+1,
           x+14,y-1,x+13,y+3,x+9,y+6,x+3,y+5)
    p.fill(mat[2],x+1,y,x+4,y-5,x+6,y-5,x+5,y-1,x+10,y+2,x+13,y+1,
           x+10,y+5,x+4,y+4)
    p.line(mat[5],x+2,y+1,x+3,y-3,x+7,y-6)
    p.line(mat[4],x+4,y+3,x+9,y+5,x+12,y+2)


def relic(p,name):
    if name=='oathkeeper':
        grip(p,EBONY,STEEL,AZURE)
        bevel(p,STEEL,[(30,1),(23,3),(8,18)],[(30,1),(11,20)],[(30,1),(28,8),(13,23)])
        p.line(AZURE[2],25,6,11,20,w=3)
        p.line(AZURE[4],26,5,11,20)
        feathers(p,STEEL,AZURE)
    elif name=='lumenedge':
        grip(p,WOOD,GOLD,GOLD)
        bevel(p,BONE,[(30,1),(22,2),(10,14),(7,15),(10,20)],[(30,1),(12,20)],
              [(30,1),(29,9),(17,21),(16,24),(11,21)])
        p.line(GOLD[3],26,5,12,19,w=3)
        p.line(GOLD[5],27,4,10,21)
        p.line(WHITE,24,2,11,15)
        sun(p)
    elif name=='fetchblade':
        grip(p,RED,GOLD,RED)
        bevel(p,RED,[(25,1),(24,7),(21,11),(12,14),(8,18)],
              [(25,1),(26,7),(22,13),(11,20)],
              [(25,1),(28,5),(28,11),(23,17),(14,22)])
        p.line(BONE[4],27,6,27,11,22,17,14,21)
        p.line(BONE[5],26,9,24,13,20,17)
        p.cord(BONE,5,15,17,26,w=4)
        for x,y in ((3,16),(6,13),(15,28),(18,25)):
            p.dot(BONE,x,y,2)
        p.jewel(RED,11,20,3,3)
    elif name.endswith('_maul'):
        hot = name=='crucible_maul'
        mat = EBONY if hot else VIOLET
        rod(p,EBONY,COPPER if hot else STEEL)
        p.fill(EBONY[0],4,9,11,2,17,1,30,14,30,20,22,27,16,26,4,15)
        p.fill(EBONY[3],5,9,12,2,16,2,29,15,22,22,18,22)
        p.fill(EBONY[1],5,9,20,23,22,22,22,25,17,25,5,14)
        p.fill(EBONY[2],22,22,29,15,29,20,23,25)
        p.line(STEEL[4],5,9,12,2,16,2)
        if hot:
            p.fill(FLAME[0],8,10,15,3,28,16,21,23)
            for x in (10,13,16,19):
                p.line(FLAME[2],x,x+1,x+6,x-5,w=3)
                p.line(FLAME[4],x+1,x,x+5,x-4,w=2)
                p.spot(FLAME[5],x+3,x-2)
            p.fill(FLAME[2],17,3,19,1,21,6,24,3,26,8,30,7,28,14)
            p.fill(FLAME[4],18,4,22,7,24,5,26,10,28,9,27,12)
            p.line(FLAME[5],8,22,12,18)
        else:
            p.line(EBONY[2],6,9,20,23,w=2)
            p.line(VIOLET[1],11,7,22,18,w=3)
            p.line(STEEL[5],9,10,15,4)
            p.line(STEEL[4],20,20,26,14)
            p.orb(STEEL,17,12,7)
            p.orb(mat,17,12,5)
            p.glint(VIOLET,16,11)
        for a,b in [(6,10),(21,24)]:
            p.line(STEEL[0],a,b,a+7,b-7,w=3)
            p.line(STEEL[4],a,b,a+7,b-7)
            p.line(STEEL[1],a,b,a,b+3)
    elif name in ('skyrend_glaive','leviathan_glaive'):
        air = name.startswith('sky')
        mat = ICE if air else JADE
        rod(p,STEEL if air else AZURE,GOLD)
        bevel(p,mat,[(27,1),(24,7),(20,10),(14,11),(11,15)],
              [(27,1),(26,8),(21,13),(14,17)],
              [(27,1),(30,7),(28,13),(23,17),(16,20)])
        p.line(mat[5],29,7,27,13,24,16,20,18)
        if air:
            feathers(p,STEEL,GOLD)
        else:
            for x,y in [(19,12),(21,10),(23,8),(24,12)]:
                p.line(MOSS[4],x-1,y,x,y+1,x+2,y)
            hook(p,8,17,GOLD)
            p.orb(AZURE,13,16,5)
            for a in (9,12,16):
                p.line(AZURE[5],12,19,a,13)
            p.dot(GOLD,11,20)
    elif name=='tide_cleaver_harpoon':
        rod(p,BLUE,STEEL)
        p.cord(BONE,8,19,14,19,13,24,9,25,8,21,w=2)
        bevel(p,STEEL,[(30,1),(20,4),(24,5),(13,8),(18,9),(8,16),(15,15),(11,20)],
              [(30,1),(12,19)],[(30,1),(27,11),(26,7),(23,18),(22,13),(15,23),(16,16),(11,20)])
        p.line(STEEL[0],19,4,23,5,18,7)
        p.line(STEEL[0],12,8,19,9,14,12)
        p.line(STEEL[0],23,19,22,12,19,17)
        p.line(ICE[4],27,4,13,18)
        p.cord(STEEL,10,16,15,21,w=2)
    elif name=='sovereign_halberd':
        rod(p,AZURE,GOLD)
        for flip in (0,1):
            def tip(*coords):
                if not flip:
                    return coords
                return tuple(31-coords[i^1] for i in range(len(coords)))
            p.fill(AZURE[0],*tip(3,18,4,11,9,5,15,3,21,4,18,6,17,10,20,14,16,17,11,14,7,14))
            p.fill(AZURE[3],*tip(4,16,5,11,10,6,16,4,19,4,16,8,17,12,14,14,10,12,7,13))
            p.fill(AZURE[1],*tip(7,13,13,8,16,7,16,11,18,13,15,15,11,12))
            p.line(AZURE[5],*tip(4,15,7,9,11,6,16,4,19,4),w=2)
            p.line(GOLD[1],*tip(4,17,8,13,12,13,16,16),w=2)
            p.line(GOLD[4],*tip(6,14,9,12,13,13,16,15))
            p.line(GOLD[2],*tip(19,4,17,7,18,11,21,12),w=3)
            p.line(GOLD[5],*tip(19,5,18,7,19,10,22,11))
            p.line(GOLD[2],*tip(11,11,15,14,20,14),w=3)
            p.line(GOLD[5],*tip(11,10,15,13,18,13))
        bevel(p,GOLD,[(30,1),(22,5),(18,12)],[(30,1),(17,14)],[(30,1),(26,9),(20,13)])
        p.dot(GOLD,17,14,5)
        p.jewel(AZURE,17,14,4,4)
    elif name=='eclipse_twinblade':
        p.cord(EBONY,10,21,21,10)
        for flip in (0,1):
            def point(x,y):
                return (31-x,31-y) if flip else (x,y)
            bevel(p,VIOLET,[point(28,1),point(24,5),point(20,6),point(19,9)],
                  [point(28,1),point(28,7),point(24,11),point(20,11)],
                  [point(28,1),point(30,5),point(30,10),point(25,16),point(23,12),point(20,12)])
            p.line(VIOLET[5],point(29,6),point(28,10),point(25,13))
            p.cord(EBONY,*point(18,6),*point(20,11),*point(25,14))
            p.dot(VIOLET,*point(19,12))
        p.jewel(VIOLET,15,16,3,3)

def treasures(p,name,phase):
    if name=='mana_crystal':
        for x,y,h,w in [(10,10,12,4),(23,8,16,5),(15,1,26,7),(5,13,11,4),(26,16,10,4),
                        (10,20,9,5),(22,20,9,5),(16,20,10,5)]:
            k = y+h//3
            p.fill(VIOLET[0],x,y,x+w,k,x+w-1,y+h-3,x,y+h,x-w+1,y+h-3,x-w,k)
            p.fill(VIOLET[2],x,y+1,x+w-1,k,x+w-1,y+h-4,x,y+h-1,x-w+1,k)
            p.fill(VIOLET[3],x-w+1,k,x+1,k+1,x,y+h-1,x-w+1,y+h-4)
            p.fill(VIOLET[4],x-w+1,k,x,y+1,x+1,k+1)
            p.line(VIOLET[5],x-w+1,k,x,y,x+w-1,k)
            p.line(VIOLET[4],x+1,k,x,y+h-2)
            p.line(VIOLET[4],x-w+1,k,x+1,k+1)
            if x==15:
                p.fill(VIOLET[1],x+1,k+1,x+w-1,k,x+w-1,16,x+1,21)
                p.fill(VIOLET[5],x,y+1,x-4,k-2,x,k)
                p.line(VIOLET[5],x,k,x+1,20)
        p.glint(VIOLET,13,10,3)
        p.glint(VIOLET,23,20,1)
        p.shimmer(phase,15,12,VIOLET,13)
    elif name=='giant_heart':
        for x,y,u,v in ((10,10,7,4),(13,11,14,2),(20,10,24,4),(22,13,28,10)):
            p.cord(RED,x,y,u,v,w=4)
            p.oval(RED[4],u-2,v-1,u+2,v+1)
            p.line(RED[0],u-1,v,u+1,v)
            p.spot(RED[5],u-2,v)
        p.fill(RED[0],2,14,6,10,14,9,19,7,25,10,28,18,25,25,20,30,13,29,6,24,3,20)
        p.fill(RED[2],3,14,7,10,16,10,20,8,26,12,27,18,24,25,20,29,13,28,7,23)
        p.fill(RED[3],4,13,10,11,14,11,19,9,25,12,24,21,18,24,13,20,9,22,4,19)
        p.fill(RED[4],5,14,10,12,14,14,15,16,8,19,5,17)
        p.line(RED[5],6,16,8,14,11,14,w=2)
        p.line(RED[1],11,17,16,13,21,13,26,16,w=3)
        p.line(RED[0],10,17,14,14,16,9,19,6,22,6,w=4)
        p.line(RED[4],10,16,13,13,15,8,18,6,22,6,w=2)
        p.line(RED[5],14,11,17,7,20,6)
        p.line(FLAME[4],12,17,15,15,19,14,18,18,15,21,17,24,17,28)
        p.line(FLAME[3],16,21,21,19,24,21)
        p.line(FLAME[4],15,21,11,22,9,24)
        p.glint(FLAME,18,16,1)
        p.shimmer(phase,16,17,RED,13)
    elif name=='wisp_lantern':
        p.rim(EBONY[0],12,1,19,9,w=3)
        p.rim(STEEL[3],13,2,18,8)
        p.fill(EBONY[0],4,12,12,6,19,6,27,12,25,27,20,30,11,30,6,27)
        p.fill(EBONY[3],5,12,12,7,19,7,26,12)
        p.fill(EBONY[1],15,7,19,7,26,12,18,12)
        p.line(STEEL[4],7,11,12,7,16,7)
        p.line(STEEL[4],21,10,23,11)
        p.line(EBONY[0],13,8,10,12)
        p.bar(BLUE[0],7,14,24,26)
        p.oval(BLUE[1],9,15,22,26)
        p.fill(ICE[3],10,22,12,17,13,20,17,14,17,18,20,16,21,22,18,26,12,25)
        p.fill(AZURE[4],12,22,13,21,14,22,16,18,19,23,17,25,13,25)
        p.fill(WHITE,14,23,16,20,17,24,15,25)
        for x in (6,9,22,25):
            p.bar(EBONY[0],x-1,13,x+1,26)
            p.line(STEEL[3],x-1,15,x-1,24)
        for y in (12,26):
            p.bar(EBONY[0],4,y,27,y+2)
            p.line(STEEL[2],5,y+1,26,y+1)
            p.line(STEEL[5],7,y+1,12,y+1)
        p.shimmer(phase,15,21,ICE,11)
    elif name=='keepers_hourglass':
        for side in (-1,1):
            for i in range(3):
                x,y=15+side*(9-i),9+i*4
                p.fill(STEEL[0],x,y,x+side*5,y-5,x+side*6,y+2,x+side,y+8,x,y+5)
                p.fill(STEEL[3],x,y+1,x+side*4,y-3,x+side*5,y+1,x,y+7)
                p.line(STEEL[5],x,y+3,x+side*4,y-3)
        p.bar(EBONY[0],7,4,23,28)
        p.fill(ICE[2],9,6,21,6,21,11,16,16,21,21,21,26,9,26,9,21,14,16,9,11)
        p.fill(AZURE[3],10,10,20,10,15,15)
        p.fill(AZURE[4],10,24,15,21,20,24)
        p.line(ICE[5],11,10,19,10)
        p.line(AZURE[5],15,13,15,22)
        p.line(ICE[4],10,20,13,17)
        p.glint(ICE,11,8,1)
        for x in (7,23):
            p.cord(GOLD,x,6,x,26,w=2)
        for y in (4,27):
            p.cord(GOLD,6,y,24,y)
            p.dot(GOLD,15,y,3)
            p.jewel(AZURE,15,y,2,2)
        p.shimmer(phase,15,16,AZURE,13)
    elif name=='cinder_heart':
        p.fill(EBONY[0],1,10,5,5,11,3,16,8,21,3,26,4,30,10,29,17,16,29,2,17)
        p.fill(EBONY[2],2,10,6,5,11,4,16,9,21,4,26,5,29,10,27,17,16,27,4,17)
        p.fill(EBONY[3],2,11,6,5,11,4,14,9,8,10,6,16)
        p.line(EBONY[5],3,10,7,5,10,5)
        p.line(EBONY[4],18,9,22,5,25,5)
        for line in ((6,5,10,10,15,12,17,16,16,19,17,23,16,28),
                     (28,8,23,9,18,14,15,12),(3,16,10,13,15,16,10,21),
                     (27,16,22,15,17,17,22,22)):
            p.line(FLAME[1],*line,w=4)
            p.line(FLAME[3],*line,w=2)
            p.line(FLAME[5],*line)
        p.glint(FLAME,16,16,2)
        p.shimmer(phase,16,15,FLAME,12)


def master(p,school):
    if school=='ember':
        grip(p,WOOD,GOLD,FLAME)
        bevel(p,EBONY,[(29,1),(21,4),(18,8),(15,8),(14,12),(10,12),(8,18)],
              [(29,1),(24,7),(21,9),(18,14),(11,19)],
              [(29,1),(29,7),(25,13),(22,13),(22,16),(16,19),(14,23)])
        p.fill(FLAME[2],13,19,18,15,19,12,20,14,25,9,25,5,26,7,29,3,28,9,
               24,13,22,13,21,16,16,20)
        p.line(FLAME[4],14,20,17,17,19,16,21,13,23,12,28,7)
        p.line(FLAME[5],16,18,20,15,21,12)
        quillons(p,COPPER,FLAME,2)
        p.line(GOLD[4],7,14,8,17,11,17)
    elif school=='gale':
        grip(p,STEEL,STEEL,JADE)
        bevel(p,JADE,[(26,1),(24,5),(20,10),(15,13),(10,14),(9,18)],
              [(26,1),(25,7),(22,12),(14,17),(11,20)],
              [(26,1),(27,7),(25,12),(19,18),(12,22)])
        p.line(BONE[5],12,17,21,11,25,6,26,1,w=2)
        p.line(JADE[4],14,18,20,14,24,10)
        feathers(p,STEEL,JADE)
    elif school=='stone':
        grip(p,EBONY,COPPER,GOLD)
        bevel(p,STEEL,[(28,2),(23,1),(18,4),(17,7),(14,7),(6,15),(7,19)],
              [(28,2),(25,6),(19,10),(18,14),(12,19)],
              [(28,2),(30,8),(24,14),(21,14),(21,17),(15,23),(11,22)])
        p.fill(EBONY[3],8,15,14,9,17,9,19,5,23,3,26,3,24,7,18,12,12,19)
        p.line(BONE[3],12,12,16,11,19,7,22,7,24,5)
        p.line(EBONY[0],15,8,15,11,18,13,20,17)
        p.line(EBONY[0],9,13,12,14,13,21)
        p.line(EBONY[0],21,3,24,7,27,9)
        p.line(FLAME[3],11,18,15,14,18,14,21,9,25,8,29,4,w=2)
        p.line(GOLD[5],14,15,18,13,21,10,25,8)
        p.line(BONE[3],8,14,12,10,14,10,16,8,18,8,23,2,26,2)
        quillons(p,WOOD,GOLD)
    elif school=='rime':
        grip(p,BLUE,STEEL,ICE)
        bevel(p,ICE,[(30,1),(23,5),(22,8),(17,10),(16,13),(10,16)],
              [(30,1),(23,9),(19,11),(18,14),(12,19)],
              [(30,1),(26,9),(24,10),(22,14),(19,14),(15,21)])
        p.line(BLUE[2],25,7,21,10,20,13,14,17)
        p.line(ICE[5],29,3,26,9,22,11,20,14,15,19)
        for x,y in [(3,11),(10,11),(19,20),(20,27)]:
            p.fill(ICE[0],x,y,8,20,12,23,13,18)
            p.fill(ICE[3],x,y,9,20,11,21,12,19)
            p.line(ICE[5],x,y,11,20)
        p.fill(ICE[2],5,14,10,18,10,12,12,19,18,21,14,22)
        p.line(ICE[5],6,15,10,18,10,14)
        p.jewel(ICE,10,21,4,4)
    elif school=='thunder':
        grip(p,WOOD,GOLD,FLAME)
        p.fill(GOLD[0],29,1,17,5,9,16,15,14,10,22,20,18,29,10,20,11)
        p.fill(GOLD[2],27,2,17,6,11,15,17,12,12,20,18,18,27,11,19,12)
        p.fill(GOLD[4],27,2,18,6,13,13,18,11,14,17,25,12,18,13)
        p.line(WHITE,13,12,19,6,27,2)
        p.line(GOLD[5],20,8,15,14,24,12,14,19)
        p.fill(GOLD[2],2,17,9,12,8,16,13,17,14,23,19,22,14,29,11,24,6,20)
        p.line(GOLD[5],3,17,8,14,7,17,11,17,15,22,18,22)
        p.fill(GOLD[0],12,22,16,23,19,21,18,25,14,29,15,26,12,24)
        p.line(GOLD[4],13,22,16,23,19,21,15,27)
        p.line(GOLD[5],14,22,17,22)
        p.jewel(FLAME,10,21,4,4)
    elif school=='verdant':
        grip(p,WOOD,MOSS,ROSE)
        bevel(p,MOSS,[(29,2),(19,4),(15,7),(13,12),(10,15),(9,20)],
              [(29,2),(22,8),(17,12),(11,20)],
              [(29,2),(27,11),(24,14),(20,14),(20,17),(13,21)])
        for x,y in [(16,14),(20,10),(24,6)]:
            p.line(MOSS[4],x-1,y-4,x,y,x+4,y-1)
        p.line(BONE[5],11,20,17,12,29,2)
        p.cord(MOSS,5,27,4,21,11,18,10,13,14,8,w=1)
        p.cord(MOSS,11,20,17,21,20,17,17,16,w=1)
        for x,y in ((6,17),(10,15),(15,20),(15,24),(11,24)):
            p.fill(ROSE[1],x-2,y-2,x+1,y-2,x+2,y+1,10,21)
            p.line(ROSE[4],x-1,y-1,10,21,w=2)
            p.spot(WHITE,x-1,y-1)
        p.dot(GOLD,10,21)
    elif school=='hollow':
        grip(p,EBONY,EBONY,VIOLET)
        for x,y in ((11,20),(17,14),(23,8)):
            p.fill(EBONY[1],x-2,y-3,x-1,y-5,x+2,y-6,x+6,y-7,x+5,y-2,x+2,y+1)
            p.fill(EBONY[3],x-1,y-3,x,y-5,x+5,y-6,x+2,y-2)
            p.line(EBONY[5],x-1,y-3,x,y-5,x+4,y-6)
            p.line(VIOLET[3],x+2,y-1,x+4,y-3)
        for x,y in ((16,15),(22,9)):
            p.line(CLEAR,x-3,y-4,x+4,y+3,w=3)
            p.line(VIOLET[4],x-1,y,x+1,y-2)
        quillons(p,EBONY,VIOLET,2)
        p.line(VIOLET[3],7,16,10,21,15,24)
        p.spot(WHITE,11,20)
    elif school=='starlit':
        grip(p,BLUE,GOLD,GOLD)
        bevel(p,BLUE,[(29,1),(23,2),(16,9),(14,13),(8,16)],
              [(29,1),(19,11),(11,20)],[(29,1),(28,8),(22,14),(18,16),(14,22)])
        p.fill(BLUE[0],28,3,24,4,10,17,13,21,26,8)
        p.line(BLUE[3],11,19,26,5,w=2)
        p.line(BONE[5],14,21,21,15,28,8,29,1)
        p.glint(ICE,23,7)
        p.glint(VIOLET,18,14)
        p.spot(WHITE,16,13,24,10,19,10,25,5)
        p.fill(GOLD[0],2,19,5,14,12,13,9,17,12,20,16,22,19,18,19,24,15,28,14,24,6,18)
        p.line(GOLD[4],3,17,6,15,10,14,8,17,14,23,18,21,16,26)
        p.glint(GOLD,11,20,5)
        p.jewel(GOLD,11,20,3,3)
    elif school=='hourglass':
        grip(p,WOOD,GOLD,GOLD)
        bevel(p,BONE,[(30,1),(25,3),(14,14)],[(30,1),(14,17)],[(30,1),(27,7),(16,18)])
        p.line(GOLD[2],14,16,25,5)
        p.cord(GOLD,3,17,15,28,w=2)
        p.orb(GOLD,12,19,8)
        p.oval(EBONY[1],6,13,18,25)
        p.rim(GOLD[4],5,12,19,26)
        p.fill(GOLD[4],9,15,15,15,15,16,12,19,15,22,15,23,9,23,9,22,12,19,9,16)
        p.line(WHITE,9,15,15,15)
        p.line(BONE[5],9,23,15,23)
        p.spot(WHITE,12,20,12,18)
    elif school=='crimson':
        grip(p,RED,EBONY,RED)
        p.fill(RED[0],9,17,12,13,17,12,18,8,23,6,24,3,28,3,30,1,
               29,6,25,9,25,13,20,15,18,19,14,20,13,23)
        p.line(RED[2],11,19,14,15,19,14,21,10,26,7,27,4,w=4)
        p.line(RED[4],10,17,13,14,17,13,19,9,23,7,25,4,28,4,30,2,w=2)
        p.line(RED[5],10,17,13,14,17,13,19,9,23,7,25,4,28,4)
        p.line(RED[3],15,19,18,18,20,14,25,12)
        p.line(CLEAR,18,19,19,15,21,14)
        p.line(CLEAR,9,14,15,13,17,11)
        p.line(CLEAR,24,13,24,9,27,8)
        p.line(RED[5],12,16,14,14,18,13,19,9,24,7,25,4,29,3)
        p.fill(RED[0],1,17,5,12,12,13,10,17,14,21,18,19,19,25,15,30,13,25,9,24,7,19)
        p.line(RED[3],2,16,6,13,11,14,9,17,14,22,17,21,18,25,15,28)
        p.fill(RED[2],2,16,6,13,9,14,8,17,6,16,4,18)
        p.fill(RED[2],14,22,17,21,18,25,16,27,15,25,13,25)
        p.line(RED[5],4,14,7,13,10,14)
        p.line(RED[4],6,13,8,17,4,18)
        p.line(RED[4],14,21,15,25,17,28)
        p.line(RED[5],16,22,17,21,18,24)
        p.line(CLEAR,1,19,4,17,6,18)
        p.line(CLEAR,12,26,15,25,16,28)
        p.jewel(RED,10,21,4,4)
    elif school=='tide':
        grip(p,BLUE,GOLD,ICE)
        p.fill(BLUE[0],10,18,14,13,20,10,22,5,27,2,30,5,27,13,19,21,12,23)
        p.fill(ICE[2],11,18,18,12,24,6,29,5,26,12,21,17,14,21)
        for x,y in ((25,6),(19,12),(11,17)):
            p.fill(ICE[0],x-5,y+4,x-5,y-2,x-3,y-5,x+1,y-5,x+4,y-2,x+4,y+4,
                   x+1,y+8,x-5,y+10,x,y+5,x,y)
            p.line(ICE[3],x-5,y+1,x-3,y-3,x+1,y-4,x+3,y,x+2,y+4,x-2,y+8,w=3)
            p.line(ICE[5],x-4,y+1,x-4,y-2,x-2,y-4,x,y-4,x+3,y-2,x+3,y+3,x-1,y+7,w=1)
            p.line(ICE[4],x-4,y-1,x-1,y-2,x+1,y+1,x-1,y+5)
            p.line(CLEAR,x-5,y+4,x-2,y,x-1,y+1,x-3,y+5,w=2)
            p.line(CLEAR,x-5,y+1,x-4,y+5,w=2)
            p.line(ICE[3],x+1,y,x+1,y+3,x-2,y+7)
            p.line(ICE[4],x+4,y+1,x+2,y+6,x-2,y+9)
            p.line(WHITE,x-4,y-2,x-1,y-4,x+1,y-4)
        p.cord(GOLD,4,19,8,17,11,21,15,23,20,19,w=2)
        p.dot(ICE,10,21,3)
    elif school=='iron':
        grip(p,EBONY,STEEL,STEEL)
        bevel(p,STEEL,[(29,2),(23,3),(9,17)],[(29,2),(11,20)],[(29,2),(28,8),(14,22)])
        p.line(STEEL[1],25,6,12,19,w=2)
        p.line(STEEL[4],24,8,12,20)
        p.line(WHITE,24,3,14,13)
        quillons(p,EBONY,STEEL,1)
        p.line(STEEL[3],4,15,7,14,16,23,17,26)
        p.line(STEEL[5],6,14,10,18)
    elif school=='dune':
        grip(p,WOOD,GOLD,FLAME)
        p.fill(GOLD[0],10,17,13,14,18,14,23,9,23,5,21,1,26,3,29,9,26,16,20,20,15,20,13,23)
        p.fill(GOLD[2],11,17,14,15,18,15,24,9,24,5,22,2,26,5,28,9,25,16,20,19,15,19,13,22)
        p.fill(BONE[3],13,17,18,16,25,9,24,4,27,9,24,16,18,18)
        p.line(GOLD[5],12,17,15,14,18,14,23,10,24,6,22,2)
        p.line(BONE[5],27,7,28,10,25,15,20,19,15,19)
        p.cord(GOLD,5,19,8,15,10,18,14,21,17,21,w=2)
        p.fill(RED[1],10,22,14,26,20,25,24,28,22,29,16,28,14,30,10,27)
        p.line(RED[3],10,23,13,27,18,26,23,28,w=2)
        p.line(RED[4],11,23,14,25,20,25)
        p.dot(RED,10,22,3)
    elif school=='echo':
        grip(p,EBONY,AZURE,AZURE)
        for x,y in ((9,17),(14,22)):
            p.line(AZURE[0],x,y,x+16,y-16,w=4)
            p.line(AZURE[3],x,y,x+16,y-16,w=2)
            p.line(AZURE[5],x,y-1,x+16,y-17)
        p.line(AZURE[3],8,16,14,23,w=3)
        p.line(AZURE[5],9,15,15,21)
        p.orb(EBONY,10,21,6)
        p.rim(AZURE[3],6,17,14,25)
        p.rim(AZURE[4],8,19,12,23)
        p.spot(WHITE,9,20)
        p.line(STEEL[4],3,22,3,19,5,16)
        p.line(STEEL[4],10,28,13,27,15,25)
    elif school=='dawn':
        grip(p,WOOD,GOLD,FLAME)
        bevel(p,GOLD,[(30,1),(23,2),(12,15),(8,16)],[(30,1),(11,20)],
              [(30,1),(29,8),(16,19),(15,23)])
        p.fill(BONE[5],29,2,25,8,15,19,12,16,24,4)
        p.line(WHITE,27,4,12,19,w=2)
        p.line(GOLD[4],26,6,15,18)
        sun(p,10,21)
    elif school=='venom':
        grip(p,EBONY,GOLD,MOSS)
        bevel(p,EBONY,[(27,1),(24,8),(20,11),(14,12),(10,15),(10,19)],
              [(27,1),(27,8),(24,13),(18,15),(12,20)],
              [(27,1),(30,7),(28,12),(23,16),(19,16),(15,22)])
        p.line(MOSS[3],28,4,29,9,26,13,22,15,18,15,14,21,w=2)
        p.line(MOSS[5],28,3,29,8,27,12,23,15,19,16,16,19)
        for x,y in ((26,13),(22,16),(17,18)):
            p.line(MOSS[4],x,y,x,y+3)
            p.spot(MOSS[5],x,y+4)
        p.cord(GOLD,6,26,12,27,14,23,11,20,5,21,3,18,6,14,10,14,w=2)
        p.fill(GOLD[2],6,12,10,12,13,15,9,17,6,15)
        p.line(GOLD[5],5,14,8,12,11,13)
        p.spot(RED[1],9,14,10,14)
        p.line(RED[4],12,16,15,16)


def draw(name,phase):
    p = Tile()
    if name.startswith('master_blade/'):
        master(p,name.removeprefix('master_blade/'))
    elif name in ('mana_crystal','cinder_heart','giant_heart','wisp_lantern','keepers_hourglass'):
        treasures(p,name,phase)
    else:
        relic(p,name)
        p.shimmer(phase,21,10,GOLD)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
