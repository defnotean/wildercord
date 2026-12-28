"""Small field studies for the naturalists. Six native 64-pixel paintings.

The portraits are a set of opaque colour clusters and single-pixel cuts.
The little proofs below the paintings fit the brass card rack.
"""

from math import cos, pi, sin
from PIL import Image
from lantern_register import (
    BAY, BLACK, BLUE, BRASS, CHIP, CLOUD, COAL, CORAL, EMBER, GLOW, GOLD,
    GREEN, HONEY, IRIS, IVORY, JADE, LEAF, LIME, MIST, MOSS, NIGHT, PEN,
    PETAL, PINE, POOL, Print, RIND, ROSE, RUSSET, SEA, SHADE, SKY,
    VERMILION, VIRID, WHITE,
)

WINE = '#710929'
GARNET = '#4d1227'
RAISIN = '#340e22'
CREAM = '#ffe2b6'
APRICOT = '#f59e64'
BIRCH = '#ab5842'
COCOA = '#682327'
SADDLE = '#a53418'
FOX = '#e45611'
MINT = '#93ffea'
FROST = '#d8fffe'
EBONY = '#05061a'
INK = '#1b1445'
VIOLET = '#5935aa'
LILAC = '#a995e8'
PEARL = '#ffdfec'
AZURE = '#3f67dc'
NIGHTSHADE = '#2e224c'


def octagon(n):
    b=63-n
    u=9+(n+1)//2
    v=63-u
    return [(u,n),(v,n),(b,u),(b,v),(v,b),(u,b),(n,v),(n,u),(u,n)]


def gild(a):
    # Eight short corner joins and a rolled edge.
    mat=Print(64,64)
    mat.panel(WHITE,octagon(3))
    a.im.putalpha(mat.im.getchannel(3))
    for i,c in enumerate((EBONY,BRASS,WINE,GOLD)):
        a.line(c,octagon(i))
    for d in (-1,1):
        def pos(x,y):
            return 32+d*x,y
        a.line(IVORY,[pos(2,1),pos(23,1),pos(30,8),pos(30,31)])
        a.line(RUSSET,[pos(30,33),pos(30,55),pos(23,62),pos(2,62)])
        a.line(BRASS,[pos(7,60),pos(21,60),pos(28,53),pos(28,44)])
        a.line(WHITE,[pos(24,2),pos(25,3)])
        a.line(IVORY,[pos(24,61),pos(27,58)])
        a.line(PEN,[pos(5,3),pos(9,1),pos(11,3),pos(10,5)],4)
        a.line(GOLD,[pos(5,3),pos(9,1),pos(11,3),pos(10,5)],2)
        a.line(IVORY,[pos(5,3),pos(8,1),pos(9,1)])
        a.line(EMBER,[pos(5,5),pos(9,3)])
        a.dot(*pos(29,4),IVORY)
        for v in (-1,1):
            a.dot(*pos(30+v,32),IVORY)
            a.dot(*pos(30,32+v),IVORY)
        a.dot(*pos(30,32),RUSSET)
    a.box(30,60,33,63,BRASS,CHIP)
    a.box(31,61,32,62,IVORY)
    a.oval(32,4,5,5,GOLD,PEN)
    a.oval(32,4,3,4,PINE,RUSSET)
    a.oval(32,3,2,2,POOL)
    a.box(30,2,32,4,GLOW)
    a.dot(31,2,WHITE)
    a.dot(32,2,WHITE)
    a.dot(33,6,JADE)


def pine(a,x,y,r,k):
    a.box(x,y,x+1,y+3*r,k)
    for i in range(4):
        d=(i+1)*r//4
        j=y+(i-1)*r//2
        a.panel(k,[(x,j),(x+d,j+r),(x,j+r-1),(x-d,j+r)])


def velvet(a):
    a.band(0,63,(EBONY,'#03172b','#052341','#093455',BAY,'#00839b',PINE))
    a.stars(20,34,GLOW)
    a.oval(46,18,12,12,MIST)
    a.oval(45,17,12,12,WHITE)
    a.oval(41,17,12,12,'#04203a')
    a.line(MIST,[(52,19),(51,23),(47,28),(43,29)])
    for x in range(4,64,6):
        pine(a,x,a.r.randrange(31,47),7,PINE)
    for x,y in [(6,23),(14,31),(50,43),(56,34),(61,28)]:
        pine(a,x,y,10,BLACK)

    # The right antler is turned edge-on. The light repeats along
    # the upper rim of the near beam and ends in short forked tines.
    for points,w in [
        ([(34,28),(37,23),(38,19),(37,13),(34,8)],3),
        ([(36,26),(42,22),(44,17),(43,13)],2),
        ([(37,23),(45,23),(48,20),(49,17)],2),
        ([(37,18),(33,17),(29,14)],2),
        ([(43,20),(46,16),(46,13)],1),
        ([(36,15),(33,12)],1),
        ([(31,28),(27,23),(20,20),(13,20),(8,18),(5,15)],4),
        ([(17,20),(15,16),(15,12),(18,7),(20,5)],3),
        ([(15,15),(19,10),(24,8),(27,8)],2),
        ([(15,17),(11,14),(10,9),(12,5)],3),
        ([(11,15),(7,13),(5,10)],2),
        ([(21,20),(19,16),(19,13)],2),
        ([(27,23),(29,18),(28,14)],2),
        ([(25,22),(23,18),(23,15)],2),
        ([(22,21),(16,23),(11,23),(8,21)],2)
    ]:
        a.line(PINE,points,w+2)
        a.line(JADE,points,w+1)
        a.line(GLOW,points,w)
        a.line(FROST,[(x,y-w//2) for x,y in points])
        a.dot(*points[-1],WHITE)
    for x,y in ((10,13),(16,20),(37,23),(43,18),(21,10)):
        a.glitter(x,y,1)
    a.panel(RAISIN,[(0,43),(9,44),(15,45),(21,33),(27,27),(32,25),(38,26),
                    (42,30),(48,32),(47,37),(42,38),(38,41),(42,47),
                    (39,46),(43,53),(41,52),(44,62),(0,62)])
    a.panel(COCOA,[(1,45),(15,46),(25,29),(37,26),(46,33),(46,36),(34,40),
                  (36,54),(33,61),(5,62)])
    a.panel(SADDLE,[(1,46),(14,47),(10,55),(16,51),(22,59),(16,56),(14,62),(1,58)])
    a.line(CREAM,[(3,44),(10,44),(15,45)])
    a.line(FOX,[(4,45),(12,46),(15,46)])
    for x,y in [(8,48),(16,54),(13,49),(18,52),(11,56)]:
        a.line(APRICOT,[(x,y),(x-1,y+2)])
        a.dot(x,y,IVORY)
    a.panel(SADDLE,[(14,43),(20,36),(17,36),(25,29),(36,26),(41,30),(46,32),
                    (32,35),(28,41),(28,47),(22,41),(24,49),(24,53),(20,49),
                    (16,52),(16,48),(12,49)])
    a.panel(FOX,[(19,42),(24,34),(22,36),(26,29),(35,26),(39,28),(44,32),
                 (36,34),(34,36),(28,36),(23,40),(25,36)])
    a.line(APRICOT,[(14,41),(17,38),(22,36),(20,36)])
    a.line(IVORY,[(17,36),(19,36),(24,32)])
    a.panel(BIRCH,[(30,35),(42,33),(46,34),(46,37),(38,40),(40,45),
                   (38,44),(42,50),(39,49),(42,57),(39,55),(39,61),
                   (36,61),(33,52),(29,50),(31,49),(27,45),(28,40)])
    a.panel(CREAM,[(31,36),(42,33),(46,34),(46,36),(35,39),(38,44),(36,43),
                   (40,49),(37,48),(41,56),(36,51),(36,55),(30,46),(33,47),
                   (30,42),(32,44),(30,39),(26,41)])
    a.panel(APRICOT,[(24,39),(29,34),(36,35),(41,32),(46,33),(43,36),(33,36)])
    a.line(CHIP,[(29,39),(34,39),(38,38),(44,37)])
    a.line(WHITE,[(32,41),(33,44),(35,46)])
    a.line(IVORY,[(34,42),(37,46),(41,48)])
    a.line(WHITE,[(41,30),(44,31),(47,32)])
    a.line(APRICOT,[(37,26),(41,29),(42,32)],2)
    a.line(CREAM,[(32,29),(34,28),(36,28),(38,29),(42,32)])
    a.panel(BLACK,[(31,30),(34,29),(36,29),(39,32),(35,32),(33,31)])
    a.box(35,30,36,31,JADE)
    a.dot(35,30,WHITE)
    a.dot(36,31,GLOW)
    a.line(IVORY,[(34,33),(38,33)])
    a.oval(46,33,2,2,PEN)
    a.line(BLACK,[(43,35),(45,35),(46,34)])
    a.dot(46,32,MIST)
    for x,y in ((25,34),(30,34),(28,32),(28,36),(32,35),(32,26)):
        a.box(x,y,x+1,y,CREAM)
        a.dot(x,y,WHITE)
    for x,y in [(14,47),(18,41),(22,43),(27,49),(16,52)]:
        a.line(COCOA,[(x,y),(x-1,y+4)],2)
        a.line(FOX,[(x-1,y),(x-2,y+2)])
    a.panel(SADDLE,[(27,30),(21,25),(17,24),(19,30),(23,32),(27,31)],PEN)
    a.line(CREAM,[(18,25),(20,25),(26,29)])
    a.line(APRICOT,[(20,27),(22,30),(25,30)],2)
    a.line(COCOA,[(20,27),(24,29)])


def willow(a):
    a.band(0,63,(NIGHT,'#151365','#282099','#282497',AZURE,LILAC))
    a.stars(54,30)
    for x,y in ((17,7),(15,11),(12,12),(31,10),(53,14)):
        a.line(AZURE,[(x,y),(x-5,y+5)])
        a.line(MIST,[(x-2,y+2),(x-5,y+5)])
        a.dot(x-5,y+5,WHITE)
    a.panel(IRIS,[(31,36),(42,28),(45,29),(54,23),(63,31),(63,48),(28,45)])
    a.line(MIST,[(37,32),(42,28),(45,29),(54,23),(60,26)],2)
    a.line(CLOUD,[(42,29),(41,31),(39,32),(38,34)])
    a.panel(NIGHT,[(39,37),(45,31),(48,31),(53,26),(50,31),(51,34),
                   (54,31),(54,29),(59,27),(64,30),(64,54),(35,45)])
    a.line(MIST,[(55,42),(55,38),(59,35),(61,35)])
    for x,y in [(5,33),(11,32),(16,35),(24,35),(54,44),(61,32)]:
        pine(a,x,y,6,NIGHT)
    for y,shade in ((40,IRIS),(42,AZURE),(45,CLOUD),(48,WHITE),(52,MIST)):
        for x in range(-4,68,4):
            a.oval(x,y+a.r.randrange(-3,3),6,3,shade)
    a.sea(52,(MIST,CLOUD,MIST,WHITE,MIST))
    a.oval(35,51,21,3,CLOUD)
    a.line(IRIS,[(20,51),(37,51),(50,49)],2)
    a.oval(52,43,4,4,MIST,IRIS)
    a.line(WHITE,[(49,43),(51,40),(53,41),(55,42)],2)
    # Far ear folded, the nearer ear lit up from the inside.
    a.panel(IRIS,[(22,22),(25,16),(33,11),(43,7),(47,8),(43,13),(29,23)],INK)
    a.panel('#913f81',[(28,17),(35,10),(40,8),(46,7),(44,10),(36,16)])
    a.panel(GARNET,[(39,11),(42,8),(46,7),(45,10),(40,13)])
    a.panel(CLOUD,[(23,21),(29,14),(37,10),(34,15),(36,14),(28,21)])
    a.line(PEARL,[(23,20),(29,14),(36,10)],2)
    a.panel(WHITE,[(26,22),(36,15),(46,11),(57,12),(55,16),(45,23),(38,25),(25,25)],INK)
    a.panel('#f67699',[(31,22),(37,16),(46,12),(56,12),(52,16),(46,21),(40,23)])
    a.line(ROSE,[(33,21),(39,16),(46,13),(52,12)],2)
    a.panel(GARNET,[(44,14),(50,11),(56,12),(50,17),(46,18),(47,16)])
    a.line(NIGHT,[(44,14),(51,12),(56,12),(51,16)])
    a.line(PEARL,[(33,23),(38,22),(40,21),(39,23),(45,21)])
    a.line(CLOUD,[(32,24),(39,24),(44,23),(50,19)])
    a.oval(38,40,14,10,IRIS,INK)
    a.oval(36,38,15,10,CLOUD)
    a.oval(35,36,14,8,MIST)
    a.line(WHITE,[(26,31),(32,29),(40,30),(48,34),(51,39)],2)
    a.panel(PEARL,[(28,32),(32,30),(41,32),(34,33),(35,35),(30,33)])
    a.panel(CLOUD,[(16,34),(18,28),(31,28),(36,36),(35,43),
                   (29,48),(18,46),(19,44),(16,39),(17,39)])
    a.panel(WHITE,[(15,36),(18,29),(25,31),(22,33),(24,34),(20,37),(22,36),
                   (21,40),(22,44),(19,42),(16,38),(15,39),(16,35)])
    a.line(PEARL,[(22,37),(25,35),(24,39),(26,37),(25,41)],2)
    a.oval(41,42,8,7,LILAC)
    a.oval(41,41,8,6,MIST)
    a.line(WHITE,[(33,43),(34,39),(38,36),(43,36),(47,39)],2)
    a.line(CLOUD,[(48,42),(47,45),(41,47),(38,46)],2)
    for x,y in [(37,47),(39,44),(42,45),(46,41),(44,47),(49,43),(23,38),(29,36)]:
        a.line(CLOUD,[(x-1,y-1),(x,y)])
    for x,y in ((22,48),(36,48),(26,49)):
        a.oval(x,y,5,2.5,PEARL,IRIS)
        a.line(WHITE,[(x-4,y),(x-2,y-2),(x+2,y-2)],2)
        a.line(CLOUD,[(x-2,y),(x-3,y+2)])
        a.line(MIST,[(x,y+2),(x+4,y+1),(x+4,y)])
    a.line(MIST,[(19,38),(23,45),(22,47)],3)
    a.line(WHITE,[(27,39),(28,44),(25,48)],3)
    a.line(CLOUD,[(31,40),(30,45),(28,48)],2)
    # The cheek overlaps both shoulders.
    a.panel(CLOUD,[(15,27),(17,22),(21,19),(28,19),(33,23),(32,25),(35,27),(32,27),
                   (35,30),(31,29),(32,32),(28,31),(28,33),(21,31),(16,30)],IRIS)
    a.panel(MIST,[(15,28),(18,22),(23,19),(27,20),(32,23),(30,24),(32,26),
                  (30,26),(32,30),(27,28),(27,31),(24,29),(23,30),(18,29)])
    a.panel(WHITE,[(15,27),(18,23),(21,20),(26,20),(30,22),(25,22),(24,25),
                   (29,27),(25,27),(28,29),(22,28),(21,30),(18,28)])
    a.line(PEARL,[(18,27),(20,26),(26,27)],2)
    a.line(IRIS,[(15,26),(16,29),(19,29)])
    a.line(INK,[(20,25),(22,23),(25,22),(27,23)])
    a.oval(23.5,24,2.5,2,EBONY)
    a.box(23,25,24,25,COAL)
    a.dot(23,23,WHITE)
    a.dot(25,24,CLOUD)
    a.line(ROSE,[(14,26),(16,27),(17,26)])
    a.dot(15,26,VERMILION)
    for side in (-1,1):
        a.line(MIST,[(15,28),(13,28+side),(10,28+3*side)])
    a.line(IRIS,[(22,44),(21,45),(21,47),(20,50)])
    a.line(CLOUD,[(25,36),(24,41),(25,45),(23,48)])
    a.line(CLOUD,[(38,36),(42,37),(40,37)])
    a.line(WHITE,[(37,37),(41,38)])
    for x,y in ((5,50),(7,45),(7,39),(9,54)):
        a.line(INK,[(6,54),(x,y),(x-1,y-8)],2)
        a.line(MIST,[(x+1,y),(x,y-8)])
        a.line(WHITE,[(x-2,y-7),(x,y-4),(x+3,y-6)])
    for x,y in ((12,47),(14,51),(9,54)):
        a.line(INK,[(x-5,y+7),(x-3,y+2),(x,y)])
        a.oval(x,y,2.5,2.5,VERMILION,WINE)
        a.line(WINE,[(x,y+2),(x+2,y),(x+1,y+1)],2)
        a.dot(x-1,y-1,WHITE)


def nutmeg(a):
    a.band(0,63,(RIND,COCOA,BIRCH,RUSSET,BRASS,CREAM,HONEY))
    for x in (51,40,6,15,22):
        a.line(RAISIN,[(x+2,41),(x+1,19),(x-3,8),(x-3,4)],4)
        a.line(SADDLE,[(x,31),(x,13),(x+6,5)],2)
    a.panel('#d87d37',[(7,4),(23,4),(49,29),(23,28)])
    a.panel('#ffbd58',[(11,4),(15,4),(32,22),(23,20)])
    a.line(HONEY,[(18,5),(33,22)],2)
    a.line(IVORY,[(18,5),(24,14)])
    a.oval(15,7,5,5,HONEY)
    a.glitter(16,7,4)
    for _ in range(37):
        x,y=a.r.randrange(5,61),a.r.randrange(5,29)
        a.box(x,y,x+a.r.randrange(1,4),y+1,a.r.choice((GOLD,BRASS,EMBER,IVORY)))
    # Fan of dark needle bundles, catching the sunlight at their tips.
    a.oval(29,37,23,19,RAISIN,PEN)
    a.oval(34,37,18,18,COCOA)
    for j in reversed(range(7)):
        for i in reversed(range(11)):
            t=(i+j%2*.5)*.227-.767
            x=31-sin(t)*(12+j*2.02)
            y=38-cos(t)*(9+j*1.67)
            dx=-7.61*cos(t*.761)-3*sin(t)
            dy=-6*cos(t*1.22)+4*sin(t)+.41*j
            u,v=x+dx,y+dy
            pts=[(u,v),(x+.3*dy,y-.312*dx),(x+1,y+1),(x-.26*dy,y+.279*dx)]
            a.panel(RAISIN,pts)
            a.panel(COCOA,[(u,v),(x-1+.24*abs(dy),y+.24*dx),(x,y)])
            a.line(BIRCH,[(u,v),(x+.19*abs(dy),y+.231*dx)])
            a.line(BRASS if j>3 else APRICOT,[(u,v),(u-dx*.58,v-dy*.71-.84)])
            a.line(IVORY if j>=4 or i%4==0 else CREAM,[(u,v),(u-dx*.26,v-dy*.27-.53)])
    for j in range(5):
        for i in range(6):
            x=40-6*i-j*3
            y=21+round(.75*i*i-.94*i)+4*j
            if x>8 and y<=46:
                m=1 if i>=4 else -2 if i<2 else 0
                a.line(RAISIN,[(x,y),(x+4,y-m+2)],3)
                a.line(SADDLE,[(x,y),(x+4,y-m+1)],2)
                a.line(GOLD if j<3 else APRICOT,[(x,y),(x+2,y-m)])
                a.dot(x,y,IVORY)
    a.panel(BIRCH,[(31,35),(34,27),(42,23),(45,26),(46,24),(48,27),(49,31),
                   (55,32),(52,37),(47,41),(45,49),(42,53),(41,51),(37,53),(35,51),
                   (31,53),(31,49),(26,51),(27,46),(24,47),(25,42)])
    a.panel(APRICOT,[(22,43),(29,35),(27,35),(36,29),(34,28),(44,24),(48,29),
                     (50,31),(56,31),(52,36),(45,40),(43,47),(40,44),(38,50),
                     (36,47),(31,50),(33,44),(29,48),(29,43)])
    a.panel(CREAM,[(31,38),(34,34),(31,34),(36,32),(34,30),(38,30),(37,28),
                   (44,25),(47,28),(45,28),(49,32),(56,31),(53,35),(47,38),
                   (43,44),(44,40),(39,45),(40,41),(35,45),(37,40),(31,42),(34,38)])
    a.oval(31,30,4,4,APRICOT)
    a.oval(31,30,3,3,COCOA)
    a.line(BIRCH,[(30,32),(30,30),(31,29),(32,30)])
    a.line(CREAM,[(27,30),(28,27),(31,26),(33,27)])
    a.line(WHITE,[(36,30),(41,27),(45,26)])
    a.line(WHITE,[(47,28),(49,31),(55,31)])
    a.panel(BIRCH,[(36,35),(41,30),(44,30),(47,33),(44,35)])
    a.oval(42,32,3,2.5,EBONY)
    a.line(EMBER,[(41,34),(44,34)])
    a.dot(41,31,WHITE)
    a.dot(42,31,WHITE)
    a.dot(44,33,GOLD)
    a.line(APRICOT,[(36,36),(40,35),(46,35),(51,34)],2)
    a.box(41,34,43,34,EBONY)
    a.line(COCOA,[(44,35),(48,36),(53,34),(55,32)])
    a.line(CREAM,[(40,44),(38,48),(40,47)])
    a.line(CREAM,[(36,43),(34,47)])
    a.line(APRICOT,[(39,49),(38,51),(41,48)])
    a.oval(55,31,2,1.5,RAISIN,WINE)
    a.line(WHITE,[(54,30),(55,30)])
    for x,y in [(42,39),(39,39),(33,44),(49,33),(28,41),(38,44),(44,37),(35,47)]:
        a.line(WHITE if y<43 else CREAM,[(x,y),(x-1,y+1)])

    def oak(x,y,size,r,shade,c,sun):
        def tip(u,v):
            xx,yy=u*size,v*size
            return x+xx*cos(r)-yy*sin(r),y+xx*sin(r)+yy*cos(r)
        shape=[(0,-7),(2,-5),(1,-3),(5,-5),(5,-2),(2,0),
               (6,-1),(5,2),(1,3),(2,4),(1,5),(0,5)]
        path=[tip(i,j) for i,j in shape]+[tip(-i,j) for i,j in shape[::-1]]
        a.panel(c,path,shade)
        a.line(shade,[tip(0,-4),tip(0,6)])
        for u in (-1,1):
            a.line(shade,[tip(0,1),tip(3*u,-2)])
            a.line(sun,[tip(0,-7),tip(2*u,-5)])
            a.line(sun,[tip(3*u,-4),tip(4*u,-5)])
            a.line(sun,[tip(2*u,0),tip(5*u,-1)])
    oak(11,14,.88,2.36,GARNET,VERMILION,BRASS)
    oak(7,8,.64,2.15,EMBER,GOLD,WHITE)
    oak(47,7,1.17,2.83,WINE,CORAL,BRASS)
    oak(40,10,.69,2.2,EMBER,BRASS,HONEY)
    for x,y,n,r,c in [(9,51,1.33,-.38,FOX),(16,55,1.43,1.013,VERMILION),
                      (27,57,1.12,.61,ROSE),(37,57,.91,-.59,BRASS),
                      (50,52,1.42,.18,WINE),(57,47,.94,-.627,CORAL)]:
        oak(x,y,n,r,COCOA if c==BRASS else RAISIN,c,GOLD if c!=WINE else VERMILION)


def evening(a):
    a.band(0,63,(INK,EBONY,'#100a29',PEN,EBONY,INK))
    for side in (-1,1):
        def p(u,v):
            return 32+u*side,v

        def fill(k,pts,edge=None):
            a.panel(k,[p(*q) for q in pts],edge)

        def draw(k,pts,r=1):
            a.line(k,[p(*q) for q in pts],r)

        # The night garden
        for start,y,dy in [(8,62,-1),(23,6,1),(26,49,-1)]:
            draw(SHADE,[(start,y),(start+11,y+9*dy),(start+16,y+11*dy)],2)
            for i in range(4):
                x=start+4*i
                v=y+3*dy*i
                for d in (1,-1):
                    fill(VIOLET if dy<0 else SHADE,[(x,v),(x+d*3,v+dy*4),(x+d*4,v+dy*7),
                        (x+d,v+dy*6),(x,v+dy*3)])
                    draw(SHADE if dy>0 else IRIS,[(x,v),(x+d*2,v+dy*4)])
        for x,y in ((10,12),(6,31),(21,43),(26,36),(8,51),(24,16)):
            x,y=p(x+a.r.randint(-3,3),y+a.r.randint(-2,2))
            a.oval(x,y,2,2,COCOA)
            a.oval(x,y,1,1,HONEY)
            a.dot(x,y,WHITE)
        # Pink hind wings with a swallowtail and a moon-shaped ocellus.
        pink='#fb42ad'
        red='#b20f6f'
        fill(CREAM,[(2,25),(14,30),(19,35),(19,40),(16,45),(13,46),(13,51),
                    (11,54),(10,48),(6,46),(3,43),(2,38)],RAISIN)
        fill(red,[(3,29),(13,31),(18,36),(18,39),(16,43),(12,45),
                  (11,50),(10,46),(6,45),(4,42),(3,39)])
        for u,v in [(7,44),(10,46),(13,44),(16,42),(17,39)]:
            fill(pink,[(4,30),(u+1,v-5),(u,v),(u-2,v-3)])
            draw(PETAL,[(u-1,v-3),(u,v)])
        a.oval(*p(10,39),4,4,SHADE,NIGHT)
        a.oval(*p(10,39),3,3,HONEY)
        a.oval(*p(10,38),2,2,SHADE)
        a.dot(*p(11,39),PETAL)
        a.dot(*p(12,36),IVORY)
        # Gold seam on the forewing, alternating jade and pale green.
        fill(IVORY,[(2,25),(11,20),(19,17),(26,17),(30,20),(28,24),(25,28),
                    (21,34),(15,35),(8,33),(4,30)],COCOA)
        fill(GREEN,[(3,26),(13,21),(22,18),(27,19),(28,21),
                    (24,27),(20,33),(15,34),(9,32)])
        for i,(u,v) in enumerate(((13,33),(17,33),(21,31),(24,27),(27,23),(28,20))):
            fill((JADE,GLOW,POOL,VIRID,BAY,JADE)[i],[(4,26),(u-2,v-2),(u,v),(u+1,v-2)])
            draw(MINT,[(5,26),(u-3,v-2),(u,v)])
        draw(GOLD,[(2,25),(10,21),(20,17),(26,17),(29,19)])
        draw(WHITE,[(5,24),(12,21),(18,19)])
        a.oval(*p(15,25),3,3,HONEY)
        a.oval(*p(16,24),2,2,VIRID)
        a.oval(*p(21,28),1.4,1.4,IVORY)
        a.oval(*p(25,22),1,1,GOLD)
        draw(HONEY,[(8,32),(13,34),(20,34)])
        draw(GOLD,[(0,23),(2,17),(6,13),(10,11),(14,11),(15,13),(14,15),(12,15)])
        for i in range(5):
            draw(GOLD,[(2+i,18-i),(5+i,18-i)])
            a.dot(*p(6+i,18-i),CREAM)
        a.oval(*p(2,24),1.8,2,POOL,PEN)
        a.dot(*p(2,23),WHITE)
    a.panel(BRASS,[(29,26),(35,26),(34,37),(32,43),(30,37)],CHIP)
    for y in range(39,30,-3):
        r=2 if y<38 else 1
        a.oval(32,y,r,1,HONEY)
        a.dot(32,y,IVORY)
    a.oval(30,24,1,1,POOL,BLACK)
    a.oval(34,24,1,1,POOL,BLACK)
    a.dot(30,24,MINT)
    a.dot(34,24,MINT)
    a.line(GOLD,[(31,21),(27,14),(22,11),(20,11)])
    a.line(GOLD,[(33,21),(37,14),(42,11),(44,11)])
    a.oval(32,28,4,4,BRASS,SADDLE)
    a.oval(32,27,3,3,CREAM)
    for i in (-3,-1,1,3):
        a.line(IVORY,[(32,26),(32+i,30),(32+i,32-abs(i)//2)])
    a.box(31,22,33,25,BRASS)
    a.box(31,22,32,24,IVORY)


def pilfer(a):
    a.band(0,63,('#060c3c','#202065','#483480','#7b3678','#e15a43',BRASS,HONEY))
    for j,(x,y,w) in enumerate([(3,17,12),(44,15,9),(49,12,10),(36,21,6),(53,20,12)]):
        a.panel('#6d3058',[(x-w,y+11),(x-3,y+7),(x,y),(x+w,y),(x+w+3,y+9),(x+w+9,y+13)])
        a.panel('#b54c56',[(x-1,y+2),(x,y),(x+w-1,y),(x+w,y+5),(x+4,y+6),(x+4,y+2)])
        a.line(BRASS,[(x-6,y+10),(x-1,y+6),(x,y),(x+w-1,y)])
        a.line(APRICOT,[(x+1,y),(x+1,y+4)])
        a.box(x+w//2,y+2,x+w//2+1,y+6,COCOA)
    for i in range(8):
        y=26+4*i
        x=a.r.randint(-5,45)
        a.panel(SHADE,[(x-6,y+4),(x+6,y-1),(x+14,y-1),(x+17,y),(x+22,y),(x+30,y+4)])
        a.line(APRICOT,[(x-6,y+3),(x+4,y),(x+12,y)])
    # Long ears start well behind the brow.
    a.panel(SADDLE,[(10,24),(12,13),(17,4),(21,11),(22,21)],PEN)
    a.panel(RAISIN,[(11,19),(13,11),(17,5),(20,12),(19,17),(17,12),(14,18)])
    a.line(WHITE,[(10,21),(11,14),(16,6)])
    a.line(GOLD,[(14,18),(14,21),(17,16)])
    a.panel(COCOA,[(11,25),(17,20),(28,20),(32,27),(35,28),(33,29),(38,32),(36,32),
                   (40,37),(42,45),(46,50),(50,63),(15,63),(11,48),(11,41),
                   (16,34),(7,32),(6,30),(10,28)],PEN)
    a.panel(SADDLE,[(16,38),(25,27),(32,30),(36,34),(32,33),(38,38),(35,38),(40,43),
                    (34,40),(35,43),(30,38),(24,46),(25,42),(17,53)])
    a.line(FOX,[(18,44),(23,37),(24,40),(28,34),(32,37)],2)
    a.panel(APRICOT,[(14,35),(11,32),(23,30),(26,33),(23,40),(24,38),
                     (18,47),(20,44),(17,52),(16,57),(12,52),(13,54),
                     (9,47),(10,43),(7,46),(10,40)])
    a.panel(CREAM,[(13,31),(23,33),(18,39),(19,37),(14,44),(13,48),(12,46),(13,51),
                   (10,46),(11,43),(7,44),(12,39),(10,40),(12,37),(16,35)])
    a.line(WHITE,[(8,45),(13,40),(12,41),(16,38)])
    a.line(BIRCH,[(13,34),(18,34),(15,37),(19,36)],2)
    a.panel(FOX,[(8,28),(11,23),(18,19),(23,18),(31,10),(42,5),(39,19),(30,28),
                 (33,29),(29,28),(31,31),(24,29),(12,32),(6,31)])
    a.panel(BRASS,[(8,28),(11,24),(21,19),(27,14),(26,18),(18,23),(14,27)])
    a.line(CREAM,[(12,22),(18,20),(27,14),(40,6)])
    a.line(IVORY,[(21,19),(24,18),(29,13)])
    a.panel(RAISIN,[(23,23),(29,17),(35,10),(42,5),(41,13),(36,22),(32,27)])
    a.line(EBONY,[(33,13),(41,5),(40,11)],2)
    a.panel(COCOA,[(26,23),(37,12),(40,9),(37,19),(31,26)])
    a.panel(APRICOT,[(24,24),(33,17),(31,18),(37,14),(38,12),(35,20),(36,18),(31,25)])
    a.panel(CREAM,[(25,23),(31,19),(30,21),(35,17),(32,22),(33,22),(30,24)])
    a.panel(CREAM,[(8,29),(14,29),(22,27),(25,27),(28,30),(26,29),(30,33),
                   (24,31),(27,34),(19,32),(14,33),(8,32),(6,30)])
    a.line(WHITE,[(8,30),(14,29),(23,27),(26,28)])
    a.line(PEN,[(7,31),(13,31),(16,30)])
    a.line(WHITE,[(15,25),(17,23),(22,22)])
    a.panel(BLACK,[(13,29),(15,25),(18,24),(23,24),(20,26)])
    a.box(17,25,19,26,BRASS)
    a.dot(18,25,PEN)
    a.dot(17,25,WHITE)
    a.line(EBONY,[(9,25),(11,26),(11,28)],2)
    a.dot(10,27,GOLD)
    a.oval(7,30,2,1.5,EBONY)
    a.dot(6,29,WHITE)
    a.dot(7,29,WHITE)
    a.panel(CREAM,[(12,34),(14,36),(11,36),(10,38),(14,37)])
    a.line(APRICOT,[(17,43),(14,48),(15,47),(14,51)])
    a.line(WHITE,[(15,39),(12,43),(12,42),(11,46)])
    a.line(CREAM,[(26,31),(29,33),(28,32),(31,35)])
    a.line(SADDLE,[(23,44),(26,42),(25,45),(30,40),(30,41),(32,45)])
    a.line(FOX,[(21,47),(26,43),(23,47)])
    a.line(COCOA,[(16,58),(19,49),(18,52),(22,48)])
    a.line(CORAL,[(12,25),(14,24),(14,26)])
    a.line(IVORY,[(28,18),(31,14),(35,11)])
    # The end of the tail is a flame, sweeping back on itself.
    a.panel(WINE,[(20,62),(24,52),(31,48),(39,48),(35,42),(40,34),(40,38),(46,30),
                  (43,26),(49,26),(54,30),(55,27),(60,32),(59,39),(54,43),
                  (61,38),(55,50),(56,54),(53,61)],RAISIN)
    a.panel(FOX,[(21,62),(25,53),(30,49),(38,50),(41,48),(36,41),(41,35),(40,39),
                 (47,30),(43,27),(51,28),(56,35),(56,30),(59,36),(56,40),
                 (51,42),(57,41),(51,48),(54,53),(49,60)])
    a.panel(GOLD,[(22,60),(24,55),(31,49),(29,52),(38,51),(41,48),(37,42),
                  (39,37),(39,41),(46,35),(48,31),(45,28),(51,30),(53,36),(55,32),
                  (56,37),(50,41),(53,40),(45,46),(47,50),(49,47),(47,54),(40,60)])
    a.panel(IVORY,[(25,60),(32,55),(31,57),(41,51),(38,52),(42,47),(40,42),
                   (41,40),(43,44),(43,40),(50,34),(48,38),(54,36),(52,39),
                   (46,41),(45,46),(43,47),(44,51),(46,50),(43,54),(34,58)])
    a.line(CORAL,[(28,58),(35,54),(32,54),(37,52)])
    a.line(WHITE,[(40,44),(40,41),(45,37)])
    for x,y in ((43,33),(55,24),(34,48),(32,45),(57,45),(53,43)):
        a.line(HONEY,[(x-1,y+2),(x,y)])


def marsh(a):
    olive='#94a722'
    bronze='#85601d'
    bough='#374e18'
    a.band(0,63,(PINE,GREEN,BAY,VIRID,POOL,BAY,PINE))
    for x in range(5,58,3):
        y=a.r.randrange(4,19)
        a.line(bough,[(x,3),(x,y)],2)
        a.line(MOSS,[(x+1,4),(x+1,y)])
        if x>35 and x%2==0:
            for i in range(3):
                a.oval(x+i%2,y-i*2,1,1,LILAC if i==0 else VIOLET)
                a.dot(x,y-i*2,PEARL)
    a.panel(BAY,[(49,40),(52,24),(54,17),(63,15),(63,51)])
    for y in (15,32,39):
        a.line(MINT,[(48,y+2),(59,y),(60,y),(63,y+2)],2)
        for x in (52,54,57,59,60):
            a.line(a.r.choice((MIST,POOL,SKY)),[(x,y+1),(x-1,min(y+14,46))],2)
            a.dot(x,y+1,WHITE)
    a.sea(43,(BAY,POOL,PINE,BAY,POOL))
    for i in range(42):
        x,y=a.r.randrange(35,64),a.r.randrange(41,62)
        a.line(a.r.choice((GLOW,MINT,SKY,POOL)),[(x,y),(x+3,y)])
    a.oval(19,54,26,6,PINE)
    a.oval(26,54,18,4,bough)
    # Far foot and neck.
    a.panel(bronze,[(32,42),(43,38),(48,42),(49,50),(34,49)],PEN)
    a.line(HONEY,[(42,39),(46,41),(48,48)],2)
    a.panel(bronze,[(30,36),(36,32),(40,22),(44,17),(49,15),
                    (54,16),(55,20),(54,25),(47,30),(43,37),(39,42),(31,46)],PEN)
    a.panel(olive,[(36,33),(40,24),(42,20),(46,17),(52,16),(54,19),(54,24),
                   (47,28),(45,30),(42,38),(38,40)])
    a.panel(GOLD,[(37,40),(42,34),(42,30),(46,27),(49,22),(54,21),
                  (54,24),(47,29),(42,37)])
    a.line(IVORY,[(37,39),(42,35),(44,30),(48,27),(54,24)])
    a.line(HONEY,[(41,23),(44,18),(47,17),(52,17),(54,19)],2)
    a.line(CREAM,[(40,24),(42,19),(48,16),(53,16)])
    for x,y in ((40,28),(41,30),(43,27),(44,25),(39,33),(50,19)):
        a.oval(x,y,1,1,bronze)
        a.dot(x+1,y-1,HONEY)
    a.line(PEN,[(46,23),(49,24),(54,22)])
    a.line(IVORY,[(49,25),(52,24)])
    a.oval(46,21,3,2.5,EBONY,bronze)
    a.oval(46,21,1,1,BRASS)
    a.dot(46,20,WHITE)
    a.dot(47,22,IVORY)
    a.dot(52,20,PEN)
    # The forefoot appears from behind the jagged lip.
    a.oval(22,43,16,7,bronze,PEN)
    a.oval(30,45,6,9,bronze,BLACK)
    for i in range(4):
        for j in range(3):
            x,y=28+j*3-i,39+i*3
            a.oval(x,y,2,2,olive if j<2 else BRASS,bough)
            a.box(x-1,y-1,x+1,y,HONEY)
            a.dot(x,y-1,CREAM)
    for x in (25,28,31):
        a.line(IVORY,[(x,51),(x+1,50)])
    a.panel(PEN,[(0,26),(12,20),(25,18),(34,21),(40,27),(38,33),(27,40),
                 (21,41),(10,44),(7,44),(0,42)])
    a.panel(INK,[(0,34),(27,21),(38,27),(38,31),(31,37),(20,40),(7,42),(0,41)])
    for x,y in [(7,40),(15,38),(22,36),(30,33)]:
        a.panel(BIRCH,[(x-4,y+2),(x-3,y-4),(x+1,y-7),(x+5,y-4),(x+4,y)],PEN)
        a.line(IVORY,[(x-2,y+1),(x+4,y-2)])
        a.line(CLOUD,[(x+3,y-4),(x+4,y-3)])
    a.panel(bough,[(0,38),(0,27),(14,18),(31,19),(38,27),(25,31),(14,35)])
    for i in range(83):
        x=a.r.randrange(2,35)
        y=a.r.randrange(23,40-x//3)
        a.oval(x,y,2,1,a.r.choice((MOSS,LEAF,bough,olive)))
        a.dot(x-1,y-1,LIME)
    for x,y in [(6,34),(12,35),(18,30),(27,26),(10,22)]:
        a.line(bough,[(x,y),(x-1,y+11)])
        for i in range(5):
            a.dot(x-i%2,y+i*2,LEAF)
            a.dot(x+1-i%2,y+i*2,LIME)
    for x,y in ((10,13),(18,11)):
        a.line(LEAF,[(x-2,y+10),(x,y+2)],2)
        a.line(LIME,[(x,y+8),(x+3,y+4),(x+6,y+4)])
        for i in range(5):
            u=round(x+3.3*sin(i*2*pi/5))
            v=round(y-3.1*cos(i*2*pi/5))
            a.oval(u,v,3,2,AZURE,NIGHT)
            a.line(SKY,[(u-1,v-1),(u+1,v-1)],2)
            a.dot(u,v-2,MIST)
            a.line(LILAC,[(u,v),(x,y)])
        a.oval(x,y,2,2,VIOLET)
        a.oval(x,y+1,1,1,HONEY)
        a.dot(x-1,y,IVORY)
    for x,y,r in ((26,20,5),(19,22,4),(23,26,3),(11,34,4)):
        a.box(x-1,y,x+1,y+r,CREAM,bronze)
        a.panel(VERMILION,[(x-r,y+1),(x-r+1,y-1),(x-1,y-3),(x+2,y-2),(x+r,y+1)],COCOA)
        a.line(CORAL,[(x-r+2,y-1),(x,y-2)])
        for i in (-2,0,2):
            a.dot(x+i,y-(1 if i==0 else 0),WHITE)
    for i in range(32):
        x,y=a.r.randrange(3,37),a.r.randrange(53,59)
        a.oval(x,y,2,1,a.r.choice((PINE,LEAF,bough,GREEN)))
        a.dot(x-1,y-1,LIME)
    a.panel('#4c3c19',[(13,45),(24,41),(22,48),(17,49),(9,47),(7,44)])
    for i in range(4):
        a.line(bronze,[(11+i*3,45),(13+i*3,47-i)])
    for j in range(3):
        for i in range(2):
            x=41+4*i+j
            y=42+j*3
            a.oval(x,y,1,2,olive if i else bough)
            a.dot(x,y-1,HONEY if i else LEAF)
    a.line(GREEN,[(35,50),(39,49),(46,49),(48,50)])
    a.line(MINT,[(43,50),(49,50),(52,49)])
    a.line(PINE,[(48,36),(55,34),(60,35)],2)
    a.line(WHITE,[(52,33),(57,32),(60,33)])
    a.line(IVORY,[(41,27),(43,25)])
    a.oval(18,55,4,2,IRIS,EBONY)
    a.line(MIST,[(15,54),(17,53),(19,53)])


def album(n=6):
    out=Image.new('RGBA',(384,100))
    for i,f in enumerate(PAINT[:n]):
        a=Print(64,64,2013+i)
        f(a)
        gild(a)
        out.paste(a.im,(i*64,0))
        out.paste(a.im.resize((36,36),Image.Resampling.NEAREST),(i*36,64))
    return out


PAINT=(velvet,willow,nutmeg,evening,pilfer,marsh,)
