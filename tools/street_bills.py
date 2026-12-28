"""Eight hanging street signs for Oathhold. Designs drawn in 56-pixel cells.

The lacquer, tassels and enamel mounts are shared. The vignettes are
individual prints. Rendering never opens a reference or a source image.
"""

from math import cos, pi, sin
from PIL import Image
from lantern_register import (
    BAY, BLACK, BLUE, BRASS, CHIP, COAL, CORAL, EMBER, GLOW, GOLD, GREEN,
    HONEY, IRIS, IVORY, JADE, MIST, NIGHT, PEN, PETAL, PINE, POOL, Print,
    RIND, ROSE, RUSSET, SEA, SHADE, SKY, VERMILION, VIRID, WHITE,
)

LAKE = '#046678'
MULBERRY = '#300e2f'
AURORA = '#68fff1'
SUN = '#ffeb89'
ORANGE = '#f77a18'
SILVER = '#e0cce4'
SHADOW = '#985678'
DUSK = '#653463'
RUBY = '#bf0828'


def stud(a,x,y,r=2,jewel=False):
    a.oval(x,y,r+1,r+1,PEN)
    a.oval(x,y,r,r,POOL if jewel else GOLD)
    if r>1:
        a.oval(x,y+.5,r-1,r-1,LAKE if jewel else RUSSET)
        a.oval(x-.5,y-1,r-1,r-1,GLOW if jewel else HONEY)
    a.dot(x-1,y-1,WHITE)


def mount(bg,rim):
    p=Print(56,56)
    # Carved top rail with a little arch for the knot.
    path=[(6,14),(10,8),(22,8),(24,6),(31,6),(33,8),
          (45,8),(49,13),(49,44),(45,48),(33,48),(28,53),
          (23,48),(10,48),(6,44),(6,14)]
    for c,w in ((PEN,6),(EMBER,4),(BRASS,3),(HONEY,2),(IVORY,1)):
        p.line(c,path,w)
    p.panel(bg,path)
    for y in range(10,47):
        for x in range(9+(y%2),47,2):
            if (x*7+y*19)%41<3:
                p.dot(x,y,rim)
    for s in (-1,1):
        def xy(u,v):
            return 28+s*u,v
        p.line(RUBY,[xy(0,2),xy(19,7),xy(24,11),xy(24,17)],2)
        p.line(CORAL,[xy(1,1),xy(19,6),xy(25,11),xy(25,13)])
        p.line(GOLD,[xy(19,7),xy(22,12),xy(22,43),xy(18,48),xy(5,48)])
        p.line(WHITE,[xy(8,7),xy(15,7)])
        p.line(IVORY,[xy(22,15),xy(22,30)])
        p.panel(COAL,[xy(24,14),xy(26,15),xy(27,25),xy(23,26)])
        p.line(VERMILION,[xy(25,16),xy(26,24)],2)
        p.line(CORAL,[xy(25,17),xy(25,21)])
        stud(p,*xy(19,7))
        stud(p,*xy(25,14),1)
        stud(p,*xy(2,3),1)
    p.line(RUBY,[(28,2),(28,9)],2)
    p.line(CORAL,[(28,3),(28,8)])
    stud(p,28,2,1)
    return p


def brass(a):
    for x,y in ((11,32),(13,40),(42,23)):
        a.oval(x+1,y,4,2,DUSK)
        a.oval(x+2,y-1,3,2,SHADOW)
        a.oval(x+2,y-1,2,1,DUSK)
        a.line(SILVER,[(x-2,y),(x+1,y-3),(x+3,y-3)])
    a.glitter(42,14,1,SUN)
    a.glitter(13,25,1,PETAL)
    # Cantilever and turning bracket.
    a.line(RUSSET,[(10,22),(10,11),(25,11),(25,19)],3)
    a.line(IVORY,[(9,22),(9,10),(25,10),(25,12)])
    a.line(BRASS,[(10,18),(13,18),(16,15),(16,13),(11,13)])
    a.line(HONEY,[(10,17),(13,17),(15,15)])
    # The red wren, beak to the east.
    a.panel(VERMILION,[(24,13),(30,14),(33,11),(36,12),(32,16),(28,16)],COAL)
    a.oval(34,12,2,2,CORAL)
    a.dot(35,12,PEN)
    a.line(GOLD,[(36,12),(38,13)])
    a.line(PETAL,[(26,13),(30,14),(33,11)])
    a.line(RUBY,[(27,14),(31,15),(33,14)])
    a.line(GOLD,[(29,16),(30,18)])
    for c,r in ((PEN,5),(BRASS,4),(IVORY,3),(PEN,2)):
        a.oval(26,19,r,r-1,c)
    # Five cast bands over a dark bronze bell, tilted on its hook.
    a.panel(EMBER,[(16,39),(19,26),(20,21),(23,19),(31,17),(36,19),
                   (39,24),(43,30),(46,33),(35,40),(20,43)],PEN)
    a.panel(BRASS,[(18,38),(21,23),(24,20),(32,18),(37,21),(40,30)])
    a.panel(GOLD,[(23,34),(23,22),(28,19),(31,23),(34,32)])
    a.panel(IVORY,[(25,34),(25,23),(27,20),(28,28),(30,32)])
    a.line(CHIP,[(19,27),(22,24),(30,21),(36,21),(38,22)],2)
    a.line(WHITE,[(20,24),(23,21),(29,19),(33,19)])
    a.line(HONEY,[(21,26),(24,23),(30,22),(36,22)])
    a.line(CHIP,[(20,32),(23,30),(33,26),(39,26)],2)
    for x,y in ((22,29),(28,25),(36,23)):
        a.glitter(x,y,1,WHITE)
        a.dot(x,y,RUBY)
    a.line(RIND,[(20,32),(27,26),(29,26),(34,22),(36,22)])
    for x,y in ((22,30),(28,26),(33,24)):
        a.oval(x,y,2,2,COAL)
        a.line(PETAL,[(x,y-2),(x,y+1)])
        a.line(WHITE,[(x-1,y),(x+1,y)])
        a.dot(x,y,RUBY)
    a.line(HONEY,[(18,37),(21,33),(30,29),(39,28),(42,29)],2)
    a.line(WHITE,[(22,32),(28,30),(34,29)])
    a.panel(RIND,[(16,40),(20,36),(27,33),(36,31),(43,31),(46,33),
                  (44,37),(37,40),(26,43),(18,43)],GOLD)
    a.panel(PEN,[(18,40),(22,36),(34,32),(42,32),(44,34),(35,34),(24,39)])
    a.line(IVORY,[(16,40),(20,36),(27,33),(36,31),(42,31)])
    a.line(EMBER,[(30,34),(32,42)],3)
    a.line(HONEY,[(29,34),(31,41)])
    stud(a,32,42,3)
    a.glitter(31,40,1)


def guild(a):
    a.glitter(28,11,1,SUN)
    a.glitter(44,28,1,SUN)
    a.glitter(12,36,1,PETAL)
    # Stitched cloth and two ash staves in a sailor's hitch.
    for x,y,r,h in ((10,21,31,47),(27,25,17,47),(12,12,24,47)):
        a.line(PEN,[(x,y),(r,h)],4)
        a.line(EMBER,[(x,y),(r,h)],2)
        a.line(GOLD,[(x-1,y),(r-1,h)])
        a.panel(HONEY,[(x-2,y-3),(x-2,y+1),(x+3,y+3)],BRASS)
        a.dot(x-1,y,WHITE)
    a.panel(ROSE,[(23,26),(34,25),(46,33),(40,34),(45,41),
                  (35,39),(28,36),(20,37)],GOLD)
    a.panel(VERMILION,[(24,29),(30,27),(43,32),(39,33),(40,36),(26,33),(22,36)])
    a.oval(34,32,2,2,IVORY)
    for j in range(8):
        t=pi*j/4
        a.line(WHITE,[(34+2*cos(t),32+2*sin(t)),(34+4*cos(t),32+4*sin(t))])
    a.panel(BAY,[(13,16),(19,12),(23,12),(30,14),(34,13),(39,10),
                 (46,10),(41,14),(46,15),(41,18),(45,21),(38,21),
                 (31,27),(26,28),(20,32)],GOLD)
    a.panel(POOL,[(14,16),(21,13),(28,15),(32,16),(40,11),(43,11),(38,15),
                  (44,16),(38,18),(43,20),(37,20),(31,25),(23,26),(20,29)])
    a.panel(SKY,[(28,15),(33,15),(39,11),(38,15),(36,20),(32,23)])
    a.line(AURORA,[(15,16),(20,13),(23,13),(28,15),(33,15),(40,11),(44,11)])
    a.line(GLOW,[(38,19),(41,20),(44,20)])
    for x,y in ((21,36),(14,17),(19,31)):
        a.line(PEN,[(x-1,y),(x+2,y-1)],3)
        a.line(IVORY,[(x-1,y),(x+2,y-1)])
    for j,c in ((1,PEN),(0,GOLD)):
        def stroke(*v):
            a.line(c,[(x+j,y+j) for x,y in v])
        a.oval(25+j,16+j,2,2,c)
        a.oval(25+j,16+j,1,1,BAY)
        stroke((25,18),(26,26))
        stroke((21,20),(29,19))
        stroke((20,21),(20,23),(22,25),(26,26),(30,23),(31,20))
        stroke((20,21),(22,22))
        stroke((29,21),(31,20))
    a.line(IVORY,[(24,18),(25,25)])
    a.line(SUN,[(20,21),(22,24),(26,25),(31,21)])
    a.dot(24,15,WHITE)
    a.line(VERMILION,[(22,38),(17,43),(16,47)],2)
    a.line(PETAL,[(19,40),(16,46)])
    a.line(RUBY,[(20,38),(25,36)],2)
    a.line(CORAL,[(20,37),(24,36)])


def lion(a):
    a.panel(COAL,[(10,22),(18,13),(37,13),(46,22),(45,37),
                  (41,45),(36,41),(29,47),(17,43),(10,45)],PEN)
    a.oval(28,30,18,14,VERMILION,RUBY)
    for s in (-1,1):
        def xy(u,v):
            return 28+s*u,v

        def line(c,points,w=1):
            a.line(c,[xy(u,v) for u,v in points],w)

        def panel(c,points,k=None):
            a.panel(c,[xy(u,v) for u,v in points],k)

        for u,v in ((9,17),(14,20)):
            a.oval(*xy(u,v),5,5,RUBY,PEN)
            a.oval(*xy(u,v),4,4,CORAL)
            a.oval(*xy(u,v+1),3,3,COAL)
        for u in (18,13,7):
            panel(RUBY,[(u-3,32),(u+1,31),(u+2,37),(u,43),(u-1,40),(u-5,45)])
            line(CORAL,[(u,34),(u+1,37),(u-2,40)],2)
        stud(a,*xy(18,31),2)
        for radius,c,y in ((9,PEN,25),(8,RUBY,25),(7,WHITE,25),(6,RIND,25),(5,PEN,25),
                           (4,BRASS,25),(3,PEN,24)):
            a.oval(*xy(9,y),radius,radius,c)
        a.oval(9*s+27,23,1,1,WHITE)
        a.dot(9*s+30,27,IVORY)
        panel(SHADOW,[(2,23),(7,17),(10,16),(16,17),(19,15),(18,18),
                      (20,19),(17,21),(20,22),(18,24),(12,21),(8,21),(4,25)])
        panel(SILVER,[(2,21),(8,16),(13,16),(20,18),(17,19),(19,21),
                      (16,22),(11,19),(6,21),(4,24)])
        line(WHITE,[(3,22),(7,17),(10,16),(15,17),(17,18)],3)
        line(WHITE,[(5,19),(9,16),(9,14)])
        line(WHITE,[(15,18),(18,16)])
        line(PETAL,[(10,17),(14,18),(16,20)])
        panel(SILVER,[(1,39),(11,35),(9,41),(8,40),(6,45),(5,43),(1,47)])
        line(WHITE,[(8,38),(6,42),(6,40),(3,44)],2)
    a.oval(28,35,10,7,PEN)
    a.oval(28,35,9,6,RUBY)
    a.oval(28,34,8,5,MULBERRY)
    a.oval(28,37,5,2,VERMILION)
    for s in (-1,1):
        for u,v in ((1,39),(4,38),(6,36)):
            a.oval(28+s*u,v,1,1,WHITE)
        a.line(SHADOW,[(28,31),(28+8*s,34),(28+15*s,36)],5)
        a.line(SILVER,[(28,30),(28+7*s,33),(28+15*s,34)],5)
        a.line(WHITE,[(28,30),(28+8*s,32),(28+15*s,33)],3)
        a.line(WHITE,[(28+11*s,33),(28+16*s,31)],2)
        a.line(PETAL,[(28+4*s,32),(28+7*s,32)])
        a.line(WHITE,[(28+8*s,32),(28+10*s,35)])
        stud(a,28+s*4,28,2)
    for x in (19,37):
        a.oval(x,24,4,4,BLACK)
        a.oval(x-1,23,1,1,WHITE)
        a.dot(x+2,25,SKY)
        a.line(HONEY,[(x-3,27),(x-2,28),(x+2,28),(x+4,26)])
    for y,r in ((21,3),(27,3)):
        stud(a,28,y,r,True)
    a.panel(GOLD,[(23,17),(28,9),(33,17),(29,19),(25,19)],RUSSET)
    a.line(CHIP,[(25,15),(28,16),(31,15)])
    a.line(IVORY,[(25,14),(28,15),(31,14)])
    a.line(WHITE,[(28,9),(27,12)],2)


def crane(a):
    # Dawn over High Bell. Each of the two fans has a separate wrist.
    ivory='#fff3df'
    down='#e7c6c2'
    edge='#b08695'
    ink='#1a102b'
    smoke='#534069'
    for x,y in ((17,45),(45,30)):
        a.line(GREEN,[(x-7,y),(x-3,y),(x-2,y-2),(x+1,y-2),(x+6,y)])
        a.oval(x,y-1,3,1,SEA)
        a.oval(x,y-1,1,0,JADE)
        a.dot(x+4,y-1,POOL)
    a.glitter(29,13,1,SUN)
    a.glitter(45,38,1,GLOW)
    a.glitter(45,15,1,IVORY)
    # A lamp with a silk hem, brass hoops and a low wick.
    a.panel(RUSSET,[(28,38),(30,34),(34,33),(39,34),(41,37),(38,44),(31,44)],PEN)
    a.panel(RUBY,[(29,38),(31,35),(34,34),(38,35),(40,38),(38,43),(31,43)])
    a.panel(VERMILION,[(30,39),(31,36),(36,35),(39,37),(37,43),(31,43)])
    a.panel(ORANGE,[(30,39),(31,37),(38,37),(39,40),(37,43),(31,43)])
    a.line(GOLD,[(29,38),(31,35),(34,34),(37,34),(40,37),(39,40)])
    a.line(CORAL,[(32,36),(33,42),(36,42),(37,36)])
    a.line(IVORY,[(31,40),(32,39),(34,40),(36,38),(38,39)])
    a.oval(34,42,3,2,HONEY)
    a.oval(34,44,3,1,EMBER)
    a.oval(34,44,2,1,GOLD)
    a.line(WHITE,[(34,42),(34,44)],2)
    # The trailing feet separate as they turn against the water.
    for j in (0,2):
        pts=[(10,41+j),(14,38+j),(16,37+j),(22,32+j)]
        a.line(PEN,pts,2)
        a.line(edge,pts)
        a.dot(12,39+j,ivory)
        a.dot(17,36+j,BRASS)
    a.line(ink,[(31,30),(36,29),(39,24),(42,22)],3)
    a.line(WHITE,[(31,29),(36,28),(39,23),(42,22)])
    a.oval(41,22,2,1,ink)
    a.line(WHITE,[(39,22),(42,21)])
    a.line(RUBY,[(40,21),(41,20),(43,20)])
    a.line(CORAL,[(41,20),(42,20)])
    a.dot(42,22,HONEY)
    a.line(BRASS,[(43,22),(47,21)])
    a.line(IVORY,[(43,21),(45,21)])
    # Far wing opens past the crown.
    a.panel(edge,[(26,29),(26,21),(37,13),(43,11),(36,20),(31,29)])
    for i,(x,y) in enumerate(((43,11),(40,11),(37,12),(35,12),(33,14),(31,15),(29,17),(27,18))):
        u=33-i
        a.line(down,[(u,24),(x-2,y+3),(x,y)],2)
        a.line(ivory,[(u,23),(x-2,y+2),(x,y)])
    for i in range(5):
        a.line(ink,[(28,27),(28-i,22),(32-i,19+i)],2)
        a.line(smoke,[(29,26),(31-i,20+i)])
    for i in range(5):
        x=36-i
        a.line(down,[(29,29),(x-3,23+i),(x,19+i)],3)
        a.line(ivory,[(28,29),(x-4,23+i),(x,19+i)])
    a.panel(edge,[(11,32),(20,32),(26,26),(32,28),(36,30),(22,35),(13,36),(16,34)])
    a.panel(down,[(12,33),(21,31),(27,26),(32,28),(36,30),(23,34),(14,35),(17,33)])
    a.line(IVORY,[(15,35),(22,33),(29,29),(35,30)],2)
    for y in (31,33,35):
        a.line(ivory,[(12,y),(15,y),(23,y-3)])
    a.line(GOLD,[(21,35),(25,34),(29,32)])
    a.panel(edge,[(25,31),(15,27),(10,20),(12,16),(17,16),(20,11),(24,12),(28,22),(29,27),(31,29)])
    for i,(x,y) in enumerate(((10,24),(10,21),(9,18),(10,15),(11,12),(14,11),(17,11),(20,11),(23,11))):
        u=17+i
        a.line(down,[(u+2,26),(u,21),(x+1,y+3),(x,y)],2)
        a.line(ivory,[(u+2,25),(u,20),(x+1,y+3),(x,y)])
        a.line(WHITE,[(x,y),(x+(i<6),y+2)])
        a.dot(x,y,WHITE)
    for i in range(6):
        x=14+i//2
        a.line(ink,[(x,24+i),(23,23+i),(26,26+i)],3)
        if i%2==1:a.line(smoke,[(x,24+i),(22,23+i)])
        a.dot(x,24+i,edge)
    for j in range(6):
        x=20+j//2
        y=18+j*2
        a.line(edge,[(x,y),(26,23+j),(29,28)],3)
        a.line(down,[(x,y),(26,23+j),(29,28)],2)
        a.line(ivory,[(x,y),(25,22+j),(29,28)])
    a.line(ivory,[(22,30),(26,29),(30,29)])
    a.line(WHITE,[(23,14),(27,22),(29,27),(32,29)])
    for x,y in ((11,30),(23,39),(43,45),(29,16)):
        a.line(ROSE,[(x-1,y+1),(x+1,y)])
        a.dot(x,y,PETAL)


def little_moon(a):
    # The current curls twice. Four different white caps break over it.
    marine='#0b49a0'
    mist='#81cbff'
    ink='#035589'
    milk='#ffe1b9'
    tide=[(28,15),(21,14),(15,18),(11,24),(10,30),(12,36),
          (16,40),(24,44),(35,45),(42,43),(46,39)]
    a.line(SEA,tide,5)
    a.line(marine,tide,3)
    a.line(SKY,tide)
    a.line(mist,[(12,28),(13,34),(16,37),(23,42),(28,43)])
    a.line(WHITE,[(10,31),(11,35),(14,39),(16,40)])
    for x,y,g in ((9,22,1),(9,30,1),(15,17,1),(20,13,1),(46,29,-1),(16,42,1),(46,40,-1)):
        path=[(x,y+2),(x+g,y),(x+3*g,y-2),(x+5*g,y-2),(x+6*g,y-1),(x+6*g,y+1),(x+5*g,y+1)]
        if y==13:
            path=path[1:]
        a.line(ink,[(u,v+2) for u,v in path],3)
        a.line(mist,[(u,v+1) for u,v in path],2)
        a.line(WHITE,path)
        a.dot(x+2*g,y-2,WHITE)
        a.dot(x+4*g,y-3,WHITE)
    a.glitter(42,14,1,HONEY)
    for x,y in ((11,15),(40,24),(46,34),(36,28),(28,40),(25,16),(17,25)):
        a.dot(x,y,WHITE)
    # Ivory rays start on the two lobes of the forked tail.
    a.panel(milk,[(26,21),(32,17),(33,14),(31,9),(35,10),(38,14),
        (38,18),(41,19),(45,17),(42,22),(38,24),(34,24),(29,22)],WHITE)
    for path in [
        [(27,21),(33,17),(34,14),(33,10)],
        [(28,21),(35,17),(36,14),(35,12)],
        [(29,21),(36,19),(40,20),(43,19)],
        [(29,21),(36,21),(41,21)],
        [(29,22),(33,23),(38,23)]
    ]:
        a.line(BRASS,path)
    a.line(WHITE,[(27,20),(32,16),(33,13),(31,9)])
    a.line(WHITE,[(36,18),(39,19),(43,18)])
    a.line(WHITE,[(32,21),(38,22),(40,22)])
    # Side fins behind the curve of the back.
    for x,y in ((23,33),(18,26),(30,27),(25,36)):
        a.panel(IVORY,[(x,y),(x-4,y-1),(x-7,y-4),(x-6,y),(x-3,y+2),(x+1,y+2)],WHITE)
        a.line(BRASS,[(x,y+1),(x-4,y),(x-5,y-1)])
    a.panel(milk,[(30,31),(30,26),(29,24),(34,27),(35,32)],WHITE)
    a.line(GOLD,[(31,27),(33,30),(33,32)])
    a.panel(milk,[(31,37),(26,40),(22,39),(19,37),(24,37),(25,35)],WHITE)
    a.line(BRASS,[(22,38),(26,39),(30,37)])
    # One continuous white belly and a broken run of red scales.
    a.panel(WHITE,[(30,21),(23,20),(19,23),(18,27),(19,31),(23,35),(30,38),
                   (35,39),(38,37),(38,34),(33,31),(29,28),(25,27),(24,24),(29,23)])
    a.panel(milk,[(19,25),(20,30),(24,34),(31,37),(28,37),(22,34),(19,30)])
    a.panel(VERMILION,[(29,21),(24,20),(20,23),(20,28),(23,32),(30,36),
                       (33,33),(31,30),(27,29),(24,26),(24,24),(29,22)])
    for x,y in ((27,21),(24,22),(22,24),(22,27),(25,29),(24,31),(27,33),(29,31)):
        a.line(EMBER,[(x+1,y-1),(x,y-1),(x-1,y),(x,y+1)])
        a.line(HONEY,[(x+1,y-1),(x,y-1),(x-1,y),(x,y+1),(x+1,y+1)])
        a.dot(x+1,y,CORAL)
    a.line(IVORY,[(27,21),(28,22)])
    # A split lip, chin and two hairlines.
    a.oval(35,35,5,4,milk,WHITE)
    a.panel(CORAL,[(30,33),(32,30),(36,31),(39,33),(39,36),(36,35),(33,34),(31,36)])
    a.line(VERMILION,[(32,33),(35,32),(37,33)],2)
    a.line(HONEY,[(31,33),(32,31),(35,31)])
    a.line(WHITE,[(33,38),(36,38),(38,37),(40,37),(41,38),(40,38)])
    a.line(IVORY,[(40,36),(42,37),(43,39),(42,40)])
    a.line(milk,[(37,37),(36,40),(34,41)])
    a.oval(34,35,2,2,IVORY)
    a.oval(34,35,1,1,BLACK)
    a.dot(34,34,WHITE)
    a.dot(35,36,BRASS)
    a.line(WHITE,[(23,43),(30,44),(36,44),(39,43)])
    a.dot(28,41,WHITE)


def horse(a):
    gold='#ffc642'
    bone='#fff1dc'
    ochre='#be5736'
    purple='#462288'
    cape='#10266c'
    leather='#5b1431'
    a.glitter(12,14,1,HONEY)
    a.glitter(44,18,1,PETAL)
    a.glitter(43,36,1,IVORY)
    for x,y in ((14,21),(39,12),(14,27),(44,41),(23,17)):
        a.line(PETAL,[(x,y),(x+2,y-1)])
    # The split plume curls in opposite directions at the ends.
    a.panel(BLUE,[(31,15),(27,12),(20,12),(15,15),(14,19),(16,22),(19,23),
                  (17,20),(19,18),(19,21),(22,17),(27,16)],PEN)
    a.line(IRIS,[(16,21),(16,17),(21,14),(29,14)],2)
    a.line(SKY,[(15,18),(18,15),(24,13)])
    a.line(cape,[(18,20),(20,16),(26,15)])
    a.panel(VERMILION,[(31,15),(30,11),(27,8),(21,8),(16,12),(24,11),(28,13)],
            COAL)
    a.line(CORAL,[(18,11),(22,9),(27,9),(30,12)])
    a.line(ROSE,[(25,10),(28,11),(30,14)])
    a.line(CORAL,[(17,11),(21,9),(26,9),(29,11)])
    a.line(VERMILION,[(20,11),(24,10),(28,12)])
    # A cream mane. Locks have staggered crests and ends.
    a.panel(ochre,[(30,17),(20,21),(13,26),(10,40),(20,36),(32,29)])
    for x,y,h in ((24,21,6),(19,26,7),(16,31,8),(15,36,5)):
        a.line(SHADOW,[(x+5,y-2),(x,y),(x-4,y),(x-6,y+2),(x-7,y+h)],3)
        a.line(bone,[(x+6,y-3),(x+1,y-1),(x-4,y),(x-6,y+2),(x-7,y+h-1)],2)
        a.line(SILVER,[(x+3,y),(x,y+2),(x-4,y+3),(x-5,y+h)])
        a.line(IVORY,[(x+1,y),(x-3,y+2),(x-6,y+h)])
    # Checked cloth follows the neck. The rider's colours repeat below.
    a.panel(cape,[(29,20),(33,24),(38,46),(27,48),(11,46),(9,42),(19,35)],RIND)
    for x,y in ((25,27),(18,35),(29,36),(12,41),(22,42),(33,42)):
        a.panel(VERMILION,[(x,y),(x+5,y+1),(x+4,min(46,y+6)),(x-2,min(46,y+5))],COAL)
        a.line(CORAL,[(x,y+1),(x+3,y+2)])
    a.line(BLUE,[(13,41),(17,41),(17,43),(15,45)])
    a.line(purple,[(23,31),(19,36),(16,41)])
    a.line(BLUE,[(30,30),(32,34),(34,40)])
    # Two partial reins, still visible underneath the nose.
    for path in ([(24,30),(37,35),(41,34)],[(11,39),(21,34),(35,39),(41,34)]):
        a.line(leather,path,3)
        a.line(BRASS,path,2)
        a.line(IVORY,path)
    for x,y in ((23,34),(28,36),(34,38),(39,37)):
        a.line(BRASS,[(x,y),(x-1,y+5),(x+1,y+5),(x,y)],2)
        a.line(IVORY,[(x,y+2),(x,y+5)])
        a.dot(x,y,WHITE)
    # Jaw, ears and pale nose under a blue chamfron.
    a.panel(bone,[(27,22),(29,17),(34,13),(34,17),(38,14),(38,19),(42,23),
        (46,30),(45,34),(42,35),(39,33),(37,29),(32,28),(29,25)],PEN)
    a.line(SHADOW,[(31,24),(34,28),(38,29),(41,33)])
    a.line(BRASS,[(30,19),(33,15),(33,18)])
    a.line(SILVER,[(36,18),(38,16),(37,19)])
    a.panel(IRIS,[(25,26),(29,18),(37,17),(40,21),(43,25),(45,28),
        (40,31),(39,28),(34,26),(31,23),(29,28)],PEN)
    a.line(NIGHT,[(27,25),(30,20),(34,19),(38,19),(42,24),(44,28)],2)
    a.line(IVORY,[(26,24),(30,18),(37,17),(40,21),(45,28)])
    a.line(gold,[(41,29),(38,26),(34,25),(31,22),(28,28)])
    a.line(WHITE,[(34,20),(38,20),(41,24)])
    a.oval(36,22,2,2,bone)
    a.oval(36,22,1,1,BLACK)
    a.dot(36,21,WHITE)
    a.line(IVORY,[(34,21),(36,20),(39,23)])
    a.dot(40,25,GOLD)
    a.line(PEN,[(39,30),(41,28),(46,28)],3)
    a.line(gold,[(39,30),(42,28),(45,28)])
    a.oval(43,32,2,2,bone)
    a.line(EMBER,[(43,31),(44,32)])
    a.dot(43,32,PEN)
    a.oval(38,31,2,2,gold)
    a.oval(38,31,1,1,leather)
    a.line(gold,[(27,22),(37,30)])
    a.oval(29,22,4,4,PEN)
    a.oval(29,22,3,3,gold)
    a.oval(29,22,2,2,CHIP)
    for j in range(6):
        a.dot(29+2*cos(j*pi/3),22+2*sin(j*pi/3),IVORY)
    a.dot(29,22,HONEY)
    a.line(GOLD,[(29,18),(29,14),(32,14)])
    a.dot(30,15,WHITE)
    # Two ears above the brow and the line of the lower eyelid.
    a.panel(bone,[(31,17),(34,13),(34,16)],IVORY)
    a.line(ochre,[(32,17),(33,15)])
    a.line(bone,[(36,16),(38,14),(38,17)])
    a.dot(37,16,BRASS)
    a.line(SHADOW,[(35,23),(37,23)])
    a.dot(36,23,PEN)
    a.dot(37,22,PEN)
    a.line(SILVER,[(18,28),(14,31),(11,37)])
    a.line(WHITE,[(18,26),(13,30),(10,36)])
    a.line(BRASS,[(34,39),(35,44)])
    a.line(gold,[(33,23),(34,25),(38,27)])
    a.line(IVORY,[(10,44),(13,47),(23,47)])
    for x,y in ((13,25),(43,20),(41,44)):
        a.line(ROSE,[(x-1,y+1),(x+1,y-1)])
        a.dot(x+1,y-1,PETAL)


def hitch(a):
    # A sailor's leather glove with the double loop across the cuff.
    # The ends dip into the waves at the bottom of the sign.
    skin='#b74922'
    seam='#742037'
    for x,y in ((13,17),(43,15),(42,30),(14,34)):
        a.glitter(x,y,1,GLOW)
    a.line(BAY,[(9,38),(15,36),(19,38),(26,37),(34,36),(42,38),(46,36)],2)
    a.line(SKY,[(11,39),(15,38),(20,40),(26,39),(35,38),(43,40)],2)
    a.line(WHITE,[(13,38),(16,37),(19,38)])
    a.line(AURORA,[(35,37),(41,38),(45,36)])
    # Rope passes behind the thumb before it wraps the wrist.
    path=[(14,45),(13,41),(14,38),(19,35),(20,31),(18,26),(18,21),(22,16),
          (27,14),(35,14),(40,17),(43,21),(42,25),(38,30),(34,31)]
    a.line(PEN,path,5)
    a.line(BRASS,path,3)
    a.line(IVORY,path)
    for x,y in ((16,37),(18,22),(39,17),(43,22),(41,26)):
        a.line(RUSSET,[(x-1,y-1),(x+1,y+1)])
    a.panel(seam,[(22,38),(23,31),(18,27),(15,23),(15,20),(18,19),(23,23),
                  (23,15),(25,13),(27,14),(29,11),(31,12),(32,14),(34,13),
                  (36,15),(36,18),(39,17),(40,22),(37,27),(33,32),(36,38)],PEN)
    a.panel(skin,[(23,34),(24,29),(20,27),(16,22),(17,21),(24,25),(26,21),(35,21),(36,26),(32,31),(33,34)])
    for x,y,b in ((24,15,23),(28,12,21),(32,14,22),(36,18,23)):
        a.box(x,y,x+2,b,skin)
        a.line(ORANGE,[(x,y+1),(x,b-1)],2)
        a.line(HONEY,[(x,y+3),(x,y),(x+1,y-1)])
        a.line(GLOW,[(x,y),(x+1,y)])
        a.line(RUSSET,[(x+1,b-3),(x+2,b-4)])
    a.line(HONEY,[(17,20),(21,23),(24,27),(24,29)],2)
    a.line(GOLD,[(24,24),(27,22),(32,22)])
    a.line(ORANGE,[(26,25),(30,24),(33,25),(30,27),(26,29)],2)
    a.panel(seam,[(22,32),(34,31),(37,41),(21,42)],PEN)
    a.panel(VERMILION,[(23,33),(33,33),(35,39),(23,40)])
    a.line(ROSE,[(23,33),(22,40)],2)
    a.line(GOLD,[(22,40),(29,41),(36,39)],2)
    a.line(IVORY,[(22,40),(28,40)])
    for path in ([(21,30),(25,32),(35,34),(40,32),(42,33),(43,36),(40,37),(35,34)],
                 [(21,35),(25,34),(34,31),(37,27),(40,27),(40,30),(35,32),(39,41),(42,43)]):
        a.line(PEN,path,5)
        a.line(GOLD,path,3)
        a.line(WHITE,path)
    stud(a,34,33,2,True)
    a.line(HONEY,[(39,42),(39,44),(42,42)])
    a.glitter(19,12,1,IVORY)
    a.line(SKY,[(18,45),(24,44),(28,45),(33,44),(36,45)])


def rope_dog(p):
    # Like the keeper over the gable. The far ear picks up a warm rim,
    # the rope dips twice and the blue side of the coat faces the water.
    blue,grey,edge='#202136','#444461','#82789b'
    peach,cream,red='#f6ac55','#ffe4ad','#f82239'
    p.line(JADE,[(10,25),(10,16),(17,11)])
    p.line(GLOW,[(44,12),(46,15),(46,22)])
    p.glitter(15,17,2,WHITE)
    p.glitter(42,14,1,HONEY)
    p.glitter(43,21,1,IVORY)
    p.panel(blue,[(14,45),(19,31),(24,26),(34,28),(40,45)],BLACK)
    p.panel(cream,[(23,33),(30,31),(33,35),(28,45),(22,39)])
    p.panel('#9f1329',[(20,32),(27,35),(34,34),(34,38),(27,40),(19,37)],PEN)
    p.line(red,[(20,33),(27,36),(33,35)])
    p.dot(22,35,CORAL)
    stud(p,27,41,3)
    # Far ear and brow.
    p.panel(blue,[(34,16),(38,17),(41,23),(46,28),(45,32),(39,32),(34,26)],BLACK)
    p.line(grey,[(38,19),(41,25),(45,28)])
    p.line(ORANGE,[(39,28),(42,30),(44,29)])
    p.panel(blue,[(19,27),(20,17),(24,12),(32,11),(37,13),(39,18),(38,26),
                  (33,33),(24,33)],BLACK)
    p.line(grey,[(21,21),(22,16),(26,13),(32,12),(35,13)],2)
    p.panel(RUSSET,[(22,25),(28,23),(32,25),(32,31),(26,32),(22,30)])
    p.line(peach,[(23,27),(29,24),(33,25)],2)
    p.panel(cream,[(30,12),(33,12),(34,17),(32,24),(28,25),(31,16)])
    p.line(WHITE,[(31,12),(32,15),(32,18)])
    for x,y in ((26,21),(36,19)):
        p.oval(x,y,3,3,BLACK)
        p.oval(x,y,2,2,IVORY)
        p.oval(x+1,y,2,2,RUSSET)
        p.oval(x+1,y,1,1,BLACK)
        p.dot(x,y-1,WHITE)
        p.dot(x+1,y+2,GOLD)
        p.line(ORANGE,[(x-2,y-4),(x,y-5),(x+1,y-5)],2)
        p.line(HONEY,[(x-2,y-5),(x,y-6)])
    p.panel('#0d101d',[(21,15),(18,18),(15,25),(11,29),(12,34),(15,36),(20,35),(24,30),(23,23)],PEN)
    p.panel(blue,[(21,17),(16,26),(12,29),(14,33),(18,34),(22,29)])
    p.line(grey,[(21,17),(17,25),(14,29),(15,32)],2)
    p.line(edge,[(21,17),(18,21),(17,25)])
    p.line(RUSSET,[(22,26),(21,30),(18,33)])
    # The jaw is visible under the line.
    p.oval(33,29,6,5,BLACK)
    p.oval(33,30,5,3,peach)
    p.line(IVORY,[(31,31),(35,31),(36,30)],2)
    line=[(13,44),(17,39),(24,32),(28,28),(35,27),(40,31),(42,38),(46,42)]
    for c,w in ((PEN,6),(COAL,5),(red,3)):
        p.line(c,line,w)
    p.line(CORAL,[(13,43),(20,35),(27,28)])
    for x,y in ((16,39),(20,35),(24,31),(40,31),(44,39)):
        p.line(VERMILION,[(x-1,y-1),(x+1,y+1)],2)
        p.dot(x-1,y-1,IVORY)
    p.oval(42,35,4,3,PEN)
    p.oval(42,35,3,2,red)
    p.line(CORAL,[(40,36),(43,34),(44,34)])
    p.dot(41,35,IVORY)
    p.panel(cream,[(24,28),(27,24),(32,20),(37,20),(41,23),(41,26),(38,28),
                   (35,27),(33,29),(28,30)],RIND)
    p.oval(32,25,4,3,IVORY)
    p.oval(38,24,2,2,IVORY)
    p.line(WHITE,[(27,25),(32,21),(37,21)])
    p.dot(30,26,peach)
    p.dot(28,27,peach)
    p.panel(BLACK,[(32,22),(34,20),(38,20),(39,22),(36,25),(34,25)])
    p.line(edge,[(33,22),(34,21),(37,21)])
    p.dot(34,21,WHITE)
    p.line(IVORY,[(13,45),(16,45)])
    p.line(SKY,[(19,45),(21,44),(26,46),(34,44),(38,45)])


SCENES = [(brass,MULBERRY,DUSK),(guild,NIGHT,SEA),(lion,PINE,GREEN),(crane,'#023f35',PINE),
          (little_moon,'#022c30','#10425c'),(horse,'#40091e','#610d2b'),(hitch,'#10133b','#163c67'),
          (rope_dog,'#006969','#188677')]


def miniature(a,i):
    # The compact print keeps a one-pixel arc and outline at GUI scale 1.
    p=Print(36,36)
    p.im.paste(a.im.resize((36,36),Image.Resampling.NEAREST))
    for x in (4,31):
        p.line(GOLD,[(x,8),(x,28)])
        p.line(IVORY,[(x,10),(x,17)])
    p.line(IVORY,[(7,5),(14,5),(15,4),(20,4),(21,5),(29,5)])
    p.line(GOLD,[(4,28),(7,31),(14,31),(18,34),(22,31),(29,31),(31,28)])
    if i==0:
        p.line(IVORY,[(11,24),(16,21),(24,19),(27,20)])
        p.line(EMBER,[(19,22),(20,26)])
        stud(p,20,27,2)
        p.dot(22,7,BLACK)
    if i==1:
        p.panel(POOL,[(11,11),(15,9),(21,11),(19,14),(14,17)])
        p.oval(16,10,1,1,IVORY)
        p.dot(16,10,PINE)
        p.line(NIGHT,[(17,12),(17,17)])
        p.line(IVORY,[(16,11),(16,17)])
        p.line(GOLD,[(14,12),(18,12)])
        p.line(PEN,[(13,15),(16,18),(20,14)])
        p.line(HONEY,[(12,14),(13,15),(16,17),(20,13)])
        p.dot(13,14,GOLD)
        p.dot(19,13,GOLD)
    if i==2:
        for x in (12,24):
            p.oval(x,16,3,3,WHITE)
            p.oval(x,16,2,2,BLACK)
            p.dot(x-1,15,WHITE)
            p.line(GOLD,[(x-1,17),(x,18),(x+2,17)])
        p.line(RIND,[(13,22),(15,25),(19,26),(22,24),(23,22)])
        p.line(WHITE,[(15,23),(17,24),(20,24),(21,23)])
    if i==3:
        p.line(WHITE,[(9,8),(14,12),(18,18),(22,19),(25,17),(26,15)])
        p.line(IVORY,[(18,16),(23,10),(26,8)])
        p.line(IVORY,[(9,23),(17,20),(20,19)])
        p.line(VERMILION,[(25,14),(27,13)])
        p.line(HONEY,[(28,14),(30,13)])
        p.dot(27,14,BLACK)
        p.oval(22,25,3,2,ORANGE)
        p.line(IVORY,[(20,25),(21,24),(22,25),(23,24),(24,25)])
        p.line(WHITE,[(22,25),(22,27)])
    if i==4:
        p.line(WHITE,[(12,16),(13,20),(16,22),(20,24)])
        p.line(IVORY,[(17,13),(20,12),(21,9),(20,6)])
        p.line(WHITE,[(19,13),(24,14),(27,13)])
        p.line(BRASS,[(22,15),(25,15)])
        p.line(WHITE,[(20,24),(23,24),(25,23),(26,24)])
        p.oval(22,22,1,1,IVORY)
        p.dot(22,22,BLACK)
        p.dot(22,21,CORAL)
        p.line(HONEY,[(18,19),(16,19),(16,20),(17,21)])
        p.line(WHITE,[(7,17),(8,15),(10,15),(11,16)])
    if i==5:
        p.line(SKY,[(10,12),(12,10),(18,9)])
        p.line(CORAL,[(13,7),(17,6),(19,8)])
        p.line(IVORY,[(9,18),(12,16),(16,15)])
        p.line(IVORY,[(6,25),(11,22),(17,15)])
        p.line(HONEY,[(19,12),(24,11),(28,17)])
        p.line(HONEY,[(9,26),(14,22),(23,25),(26,21)])
        p.line(HONEY,[(15,19),(24,22)])
        p.oval(23,14,1,1,WHITE)
        p.dot(23,14,BLACK)
        p.line(WHITE,[(26,20),(28,19),(29,21)])
        p.dot(28,20,PEN)
        stud(p,18,14,2)
    if i==6:
        for x,y in ((15,10),(18,8),(21,9),(23,12)):
            p.line(HONEY,[(x,y),(x,y+4)])
            p.dot(x,y,WHITE)
        p.line(RIND,[(14,19),(19,21),(23,21)],3)
        p.line(WHITE,[(14,19),(17,20),(22,21),(26,23),(27,22),(26,21),(22,21)])
        p.line(HONEY,[(14,23),(21,20),(24,18),(25,18),(26,19),(22,21),(25,26)])
        p.line(SKY,[(13,29),(16,28),(19,29),(23,28)])
        stud(p,22,21,1,True)
    if i==7:
        p.line(IVORY,[(17,17),(20,15),(25,15),(25,16)])
        p.line(WHITE,[(18,17),(21,17)])
        p.oval(23,14,2,1,BLACK)
        p.dot(22,13,IVORY)
        p.line(CORAL,[(9,27),(16,20),(18,19)],2)
        p.line(CORAL,[(25,19),(27,22),(27,24)],2)
        p.line(IVORY,[(20,20),(22,20)])
        p.oval(17,13,2,2,BLACK)
        p.dot(16,13,WHITE)
        p.dot(17,14,RUSSET)
        p.dot(18,12,IVORY)
        p.line(HONEY,[(16,11),(18,10)])
        p.line(SILVER,[(13,12),(10,17)])
        stud(p,17,26,2)
    stud(p,18,32,1,True)
    return p.im


def signs():
    sheet=Image.new('RGBA',(448,160))
    for i,(paint,bg,edge) in enumerate(SCENES):
        sign=mount(bg,edge)
        paint(sign)
        stud(sign,28,50,2,True)
        sheet.paste(sign.im,(56*i,0))
        sheet.paste(miniature(sign,i),(36*i,56))
    backing=Print(222,68)
    backing.box(0,0,221,67,PINE)
    for i in range(10,222,13):
        for j in range(4,67,9):
            x=i+(j%2)*5
            backing.line('#073539',[(x-1,j-1),(x+1,j+1)])
            backing.dot(x+1,j-1,BLACK)
    for y in (0,66):
        backing.line(LAKE,[(6,y),(215,y)])
        for x in range(9,222,34):
            backing.line(GOLD,[(x-1,y),(x+1,y)])
    sheet.paste(backing.im,(0,92))
    return sheet
