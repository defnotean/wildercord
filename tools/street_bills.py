"""Six hanging street signs for Oathhold. Designs drawn in 56-pixel cells.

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


SCENES = [(brass,MULBERRY,DUSK),(guild,NIGHT,SEA),(lion,PINE,GREEN)]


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
    stud(p,18,32,1,True)
    return p.im


def signs():
    sheet=Image.new('RGBA',(336,160))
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
