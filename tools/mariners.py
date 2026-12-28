"""The sixteen enamel stops of the mariner's chart.

The big roundels and their hand-tuned small print share a punch.
All paths use integer pixels at 56 x 56. No source bitmaps.
"""
from math import cos, pi, sin

from lantern_register import (
    BLACK, BLUE, BRASS, BAY, CHIP, CLOUD, COAL, CORAL, EMBER, GLOW, GOLD,
    GREEN, HONEY, IRIS, IVORY, JADE, LEAF, LIME, MIST, MOSS, NIGHT, PEN,
    PETAL, PINE, POOL, Print, RIND, ROSE, RUSSET, SEA, SHADE, SKY,
    VERMILION, VIRID, WHITE,
)
from PIL import Image, ImageDraw

PEACH = '#ff9959'
MINT = '#a7ffe6'
ORCHID = '#ff73a9'
GLASS = '#08bebe'
ULTRAMARINE = '#13258c'


def rim(a, n):
    r = n // 2
    mask = Image.new('L', (n,n))
    ImageDraw.Draw(mask).ellipse((1,1,n-2,n-2),255)
    a.im.putalpha(mask)
    def run(t,x,y,start,end,c):
        a.g.arc((t+x,t+y,n-1-t+x,n-1-t+y),start,end,fill=c)
    for t,c in enumerate((PEN,RUSSET,HONEY,CHIP)[:4 if n==56 else 3]):
        run(t,0,0,0,360,c)
    for i in range(0,360,45):
        run(1,0,0,i+3,i+20,IVORY)
        run(2,0,0,i+22,i+41,BRASS)
        if n>30:
            run(3,0,0,i+20,i+32,GOLD)
            run(2,0,0,i+12,i+25,WHITE)
    if n>30:
        for x,y in [(2,r),(r,2),(r,n-3),(n-3,r)]:
            a.oval(x,y,2,2,BRASS,CHIP)
            a.line(WHITE,[(x-1,y),(x,y-1)])
            a.dot(x+1,y,IVORY)


def ships(a):
    a.band(0,35,(NIGHT,SHADE,IRIS,'#b75ba6',PETAL,PEACH))
    a.cloud(5,21,4,WHITE,PETAL,IRIS)
    a.cloud(43,16,5,IVORY,PETAL,IRIS)
    a.stars(16,18)
    a.box(0,36,56,56,BAY)
    for x,y in ((32,4),(15,17)):
        a.line(PEN,[(x-4,35),(x,y),(x+2,y+1),(x+15,y+23)])
        a.line(HONEY,[(x-3,35),(x+1,y+1)])
        for i in range(4 if x==32 else 3):
            u=x-i-4
            v=y+i*6+2
            w=8+i*2 if x==32 else 5+i
            a.panel(ROSE,[(x+2,v-2),(u-w,v+5),(u-w-3,v+11),(x+3,v+5)],COAL)
            a.panel(VERMILION,[(x,v),(u-w+1,v+5),(u-w-1,v+9),(u+2,v+6)])
            a.line(BRASS,[(u-w-2,v+5),(x+2,v-1)])
            a.line(IVORY,[(u-2,v+1),(x+2,v-1)])
    a.panel(CHIP,[(6,34),(27,36),(46,23),(37,42),(16,48)],PEN)
    a.panel(VERMILION,[(11,37),(27,38),(43,28),(32,41),(16,43)])
    a.box(15,33,27,36,PEN)
    a.line(BRASS,[(17,33),(27,33),(30,35)])
    for x in range(17,27,3):a.dot(x,35,WHITE)
    a.line(HONEY,[(9,34),(25,36),(33,33),(44,24),(47,24)],2)
    a.line(IVORY,[(32,33),(43,24),(47,24)])
    a.line(BRASS,[(17,44),(31,40),(39,36)])
    for x in range(14,32,4):
        a.dot(x,38 if x<29 else 37,IVORY)
    for x,y in [(3,32),(17,42),(28,40),(41,36),(8,41),(34,45)]:
        a.panel(POOL,[(x-7,y+8),(x+3,y),(x+9,y+3),(x+3,y+5),(x+5,y+13),(x-6,y+16)],SEA)
        a.line(MINT,[(x-7,y+10),(x+1,y+1),(x+5,y+1),(x+9,y+5)],2)
        a.line(WHITE,[(x-5,y+6),(x+1,y),(x+4,y),(x+6,y+2)])
        a.line(GLOW,[(x-3,y+11),(x+2,y+5),(x+1,y+9)])


def ray(a):
    a.band(0,55,(BLACK,NIGHT,ULTRAMARINE,SEA,NIGHT))
    a.stars(32,51)
    for x,y in [(11,11),(47,22),(16,41),(27,46)]:
        a.glitter(x,y,1,HONEY)
    a.line(GOLD,[(25,22),(35,16),(42,12),(43,9),(40,7),(28,6),(25,9)])
    a.line(POOL,[(12,47),(8,34),(11,30),(14,31),(19,37),(22,38)])
    a.line(SKY,[(39,21),(43,18),(49,17)])
    a.line(BRASS,[(38,29),(38,39)])
    a.panel(IVORY,[(5,11),(18,18),(29,17),(39,25),(47,27),(52,23),(44,32),
                   (30,33),(22,39),(22,34),(17,33),(13,37),(14,30),(8,22)],GOLD)
    a.panel(BAY,[(6,13),(18,19),(29,18),(39,26),(46,28),(50,26),(42,30),
                 (30,31),(27,32),(23,36),(23,32),(18,31),(15,34),(16,29),(10,22)])
    a.panel(GLASS,[(9,17),(17,20),(25,20),(18,23),(16,27)])
    a.panel(POOL,[(19,30),(28,19),(38,26),(43,28),(31,27),(25,31)])
    for x,y in [(11,18),(16,21),(19,23),(24,21),(27,24),(31,22),(23,27),(29,29),(34,25),(39,28)]:
        a.oval(x,y,1,1,GOLD)
        a.dot(x,y-1,IVORY)
    a.dot(17,29,WHITE)
    a.dot(24,32,WHITE)
    a.oval(38,40,6,6,'#702839')
    a.oval(38,40,4,5,BRASS,RIND)
    a.box(36,37,40,43,HONEY)
    a.box(37,37,38,42,WHITE)
    a.box(34,35,42,36,EMBER)
    a.box(36,34,40,34,IVORY)
    a.line(GOLD,[(34,44),(41,44)])
    a.line(GOLD,[(35,35),(38,32),(41,35)])
    a.line(WHITE,[(36,35),(39,35)])
    a.line(BRASS,[(39,37),(39,42)])
    a.dot(38,46,HONEY)


def rescue(a):
    a.band(0,40,(COAL,VERMILION,CORAL,PEACH,GOLD))
    a.sun(35,39,6)
    a.box(0,40,55,55,SEA)
    for y in range(40,52):
        x=a.r.randrange(28,36)
        a.box(x,y,x+a.r.randint(3,12),y,HONEY if y%2 else CORAL)
    a.cloud(3,25,5,IVORY,HONEY,PEACH)
    # Outer wing, tail, near wing
    for x,y,strokes in [
            (24,21,[(14,20),(11,15),(12,10),(15,7),(19,5),(24,4),(28,5),(32,7),(34,11),(34,15)]),
            (31,22,[(42,8),(47,11),(49,15),(51,19),(51,23),(48,27),(45,29),(41,31)])]:
        for j,(u,v) in enumerate(strokes):
            mid=x+(u-x)*.77,y+(v-y)*.77
            a.line(PEN,[(x,y),mid,(u,v)],4)
            a.line(BAY,[(x,y),mid,(u,v)],3)
            a.line(POOL,[(x,y),mid],2)
            a.line(GLASS,[(x+(u-x)*.21,y+(v-y)*.21),(u,v)])
            a.dot(u,v,GOLD)
        a.line(HONEY,[(x+(u-x)*.39,y+(v-y)*.39) for u,v in strokes])
        a.line(PINE,[(x+(u-x)*.26,y+(v-y)*.26) for u,v in strokes],2)
    for i in range(4):
        a.line(SEA,[(32,22),(42+i,31+i)],3)
        a.line(GLOW,[(31,23),(43+i,31+i)])
    a.panel(CORAL,[(16,28),(24,18),(33,20),(39,27),(28,26),(23,32)],PEN)
    a.line(IVORY,[(21,29),(24,24),(29,23),(33,24)],2)
    a.line(GLOW,[(18,25),(25,18),(31,19),(37,24)],2)
    a.oval(20,27,5,4,VERMILION,PEN)
    a.line(SEA,[(16,28),(19,24),(24,24)],2)
    a.oval(19,27,2,2,PEN)
    a.dot(19,26,WHITE)
    a.oval(17,39,8,7,COAL,CHIP)
    for i in range(8):
        for t in range(3):
            a.g.arc((10+t,33+t,24-t,45-t),45*i+20,45*i+65,WHITE if i%2 else VERMILION)
    a.oval(17,39,4,3,SEA,PEN)
    a.line(BRASS,[(13,42),(16,46),(20,46)])
    a.panel(BLACK,[(15,27),(14,37),(20,29)])
    a.line(IVORY,[(15,32),(14,37)])
    a.line(WHITE,[(19,29),(22,28)])
    a.dot(22,27,HONEY)


def swords(a):
    a.band(0,39,(SEA,BLUE,SKY,MIST,PEACH))
    a.cloud(7,26,5,IVORY,PETAL,CLOUD)
    a.box(0,40,55,55,BRASS)
    for j in range(3):
        x=36+6*j
        y=32-j*3
        a.box(x,y,x+5,40,IVORY)
        a.box(x+3,y,x+5,40,PEACH)
        a.box(x+1,y+2,x+1,y+3,SHADE)
        a.panel(ROSE,[(x-1,y),(x+6,y),(x+3,y-4)])
    a.panel(HONEY,[(5,46),(36,37),(55,38),(55,55),(8,55)])
    for s,hilt,light,shade,colour in [(1,VERMILION,CORAL,COAL,ROSE),(-1,BLUE,SKY,NIGHT,SEA)]:
        def pts(*xy):
            return [(28+s*(x-28),y) for x,y in xy]
        a.panel(hilt,pts((16,13),(10,9),(7,15),(4,19),(2,17),(4,26),(9,23),(10,17),(12,14),(18,15)),shade)
        a.line(light,pts((17,11),(10,10),(7,14),(7,17),(3,19)))
        a.line(PEN,pts((13,8),(21,19)),5)
        a.line(hilt,pts((13,8),(21,19)),3)
        a.line(IVORY,pts((13,8),(21,19)))
        a.panel(CLOUD,pts((17,20),(22,17),(39,44),(40,49),(36,47)),PEN)
        a.line(WHITE,pts((18,20),(36,46),(39,47)),2)
        a.line(IVORY,pts((21,19),(36,42)))
        a.line(PEN,pts((14,25),(15,22),(23,16),(27,15)),5)
        a.line(BRASS,pts((14,25),(15,22),(23,16),(27,15)),3)
        a.line(IVORY,pts((13,25),(14,22),(23,15),(26,15)))
        for x,y in [(13,8),(20,19)]:
            x=28+s*(x-28)
            a.oval(x,y,2,2,GOLD,CHIP)
            a.dot(x,y-1,WHITE)


def cat(a):
    a.band(0,55,(BLACK,SEA,ULTRAMARINE,IRIS,BLUE))
    a.stars(23,36)
    a.line(GOLD,[(7,36),(9,27),(15,28),(16,35),(23,33)],5)
    a.line(IVORY,[(7,32),(8,27),(12,26)],2)
    a.oval(23,33,9,8,RUSSET,CHIP)
    a.oval(30,25,12,11,PEACH,CHIP)
    for s in [-1,1]:
        x=30+s*10
        a.panel(PEACH,[(x-s*6,17),(x+s,10),(x+s,25)],CHIP)
        a.panel(PETAL,[(x-s*3,18),(x,13),(x,20)])
        a.line(IVORY,[(x-s*6,17),(x+s,10)])
        a.oval(30+4*s,28,5,5,IVORY)
        a.oval(31+s*5,23,2,3,BLACK)
        a.dot(31+s*5,22,WHITE)
        a.line(SKY,[(31+s*5,25),(32+s*5,25)])
        a.line(RUSSET,[(30+9*s,24),(30+11*s,23)])
        a.line(WHITE,[(31+6*s,28),(31+15*s,26)])
        a.line(WHITE,[(31+6*s,29),(31+14*s,30)])
    a.box(30,15,31,18,RUSSET)
    a.dot(27,17,CHIP)
    a.dot(34,17,CHIP)
    a.panel(ROSE,[(29,26),(33,26),(31,28)])
    a.line(CHIP,[(29,29),(31,28),(33,29)])
    a.line(HONEY,[(0,32),(28,36),(55,31)],2)
    a.panel(WHITE,[(6,34),(29,37),(47,34),(47,50),(10,54)],CLOUD)
    for x in (10,19,32,42):
        a.panel(CLOUD,[(x,37),(x,51),(x+3,52)])
        a.line(MIST,[(x,37),(x-2,51)],2)
    for x in (21,38):
        a.oval(x,35,4,3,IVORY,CHIP)
        a.oval(x,34,3,2,PEACH)
        for n in (-1,1):
            a.dot(x+n,37,RUSSET)
    for x,y in [(10,37),(16,42),(22,47),(14,10),(39,9),(10,15)]:
        a.line(MOSS,[(x-4,y-3),(x+3,y+4)],2)
        for i in range(3):
            a.oval(x+2*i,y-i,2,3,IRIS,SHADE)
            a.oval(x+2*i,y-i-1,1,1,ORCHID)
        a.line(LEAF,[(x+1,y-3),(x+5,y-5)],2)


def bloom(a):
    a.band(0,55,(PINE,NIGHT,BLACK,PINE))
    a.stars(28,50)
    def leaves(x,y,angle):
        def p(u,v):
            return x+u*cos(angle)-v*sin(angle),y+v*cos(angle)+u*sin(angle)
        a.panel(GREEN,[p(0,0),p(4,-7),p(11,-7),p(21,0),p(9,6),p(3,5)],GOLD)
        a.panel(VIRID,[p(0,0),p(5,-5),p(11,-6),p(20,0)])
        a.line(LEAF,[p(0,0),p(18,0)])
        for i in range(5,13,4):
            a.line(JADE,[p(i,0),p(i+4,-4)])
    for d in [.28,1.9,2.78,4.8,5.55]:
        leaves(27+5*cos(d),26+6*sin(d),d)
    a.line(GOLD,[(26,30),(30,36),(31,50),(30,54)])
    a.line(GOLD,[(31,46),(39,43)])
    a.oval(39,42,5,5,COAL,GOLD)
    a.oval(38,41,3,4,VERMILION)
    a.line(PETAL,[(36,41),(39,39),(42,40)],2)
    for size,n,phase in [(12,8,.4),(7,6,.5),(4,5,0)]:
        for j in range(n):
            theta=(j+phase)*pi*2/n
            x,y=25+size*cos(theta),24+size*.94*sin(theta)
            r=round(size*.38+2)
            a.oval(x,y,r,r,ROSE,COAL)
            a.oval(x,y-1,r-1,r-1,VERMILION)
            angle=round(theta*180/pi)
            if j%2:
                a.oval(x,y-1,r-2,r-2,ORCHID)
            a.g.arc((x-r,y-r,x+r,y+r),angle-80,angle+74,IVORY,width=1)
            a.g.arc((x-r+1,y-r+1,x+r-1,y+r-1),angle-83,angle+66,PETAL)
            a.line(PETAL,[(x,y),(x+cos(theta)*(r-2),y+sin(theta)*(r-2))])
    a.oval(25,25,5,3,COAL)
    for x,y in ((20,22),(22,20),(25,23),(27,20),(30,22),(23,24),(28,24)):
        a.line(GOLD,[(25,28),(x,y)])
        a.dot(x,y,WHITE)
    a.line(PETAL,[(18,27),(23,31),(28,31),(33,28)],2)


def moth(a):
    a.band(0,55,(PEN,SHADE,'#68205d',ROSE,IRIS))
    a.stars(38,52)
    a.cloud(3,40,6,PETAL,ORCHID,IRIS)
    a.cloud(37,43,6,PETAL,ORCHID,IRIS)
    for s in [-1,1]:
        def p(*pairs):
            return [(27.5+s*x,y) for x,y in pairs]
        a.line(HONEY,p((0,20),(4,12),(12,8)),2)
        a.line(WHITE,p((0,18),(5,11),(11,8)))
        for i in range(3):
            a.line(BRASS,p((5+i,12-i),(3+i,8-i)))
        a.panel(CORAL,p((1,23),(12,20),(17,29),(14,35),(8,38),(3,50),(4,36)),HONEY)
        a.panel(GLOW,p((1,25),(12,21),(16,29),(13,34),(7,37),(4,45),(5,33)),GLASS)
        a.oval(27.5+s*10,31,3,3,IVORY,ROSE)
        a.oval(27.5+s*10,31,2,2,SEA)
        a.dot(27.5+s*10,30,WHITE)
        a.panel(ROSE,p((1,21),(8,15),(18,14),(24,20),(22,29),(14,30),(3,26)),HONEY)
        a.panel(POOL,p((1,21),(9,16),(18,15),(23,20),(21,27),(13,28),(2,25)),PETAL)
        for u,v in [(10,16),(16,15),(21,18),(22,23),(19,27),(14,27)]:
            a.line(GLOW,p((2,22),(u,v)))
            a.dot(27.5+s*u,v,IVORY)
        a.line(HONEY,p((1,24),(6,19),(10,19)))
        a.oval(27.5+s*10,19,2,2,BAY,HONEY)
        a.line(BRASS,p((0,20),(1,23),(0,34)),2)
    a.box(27,19,28,27,IVORY)
    a.oval(27.5,19,2,2,WHITE,HONEY)


def brass(a):
    a.band(0,55,(NIGHT,ULTRAMARINE,BLUE,SKY,'#ffa288',ORCHID))
    a.cloud(34,40,7,WHITE,PETAL,IRIS)
    a.cloud(4,32,4,IVORY,PEACH,CLOUD)
    a.box(11,34,22,52,GREEN,PINE)
    a.box(14,30,19,49,GLASS)
    a.line(HONEY,[(17,24),(17,39)])
    a.oval(17,32,7,5,JADE,PINE)
    a.box(10,34,24,41,PEN,BRASS)
    for x in (11,14,17,20,23):
        a.box(x,35,x,40,IVORY)
        a.dot(x,30,IVORY)
    a.box(9,41,24,42,HONEY,CHIP)
    for cx,cy,k in [(23,18,1),(39,30,.75)]:
        def p(*points):
            return [(cx+x*k,cy+y*k) for x,y in points]
        a.panel(BRASS,p((-3,-1),(-6,-9),(1,-13),(0,-8),(7,-2)),CHIP)
        a.panel(GOLD,p((-4,-1),(-12,-4),(-16,-2),(-11,0),(-9,6),(-3,2)),CHIP)
        a.line(IVORY,p((-15,-3),(-10,-3),(-3,0)))
        a.panel(GOLD,p((-6,-2),(0,-5),(6,-3),(10,-5),(15,-3),(9,-2),(6,2),(-4,3)),PEN)
        a.panel(GOLD,p((-2,0),(-7,-6),(-15,-8),(-10,-3),(-8,1)),CHIP)
        a.panel(BRASS,p((-4,1),(-7,7),(-13,10),(-4,9),(4,3),(5,1)),CHIP)
        for j in range(2):
            a.line(IVORY,p((-9+j*4,8),(-4+j*4,5),(-1+j*4,1)))
        a.line(IVORY,p((-13,-7),(-7,-5),(-3,-1)))
        a.line(HONEY,p((-3,2),(5,1),(8,-1)))
        a.oval(cx,cy,3*k,3*k,BAY,RUSSET)
        a.oval(cx,cy,2*k,2*k,SKY,IVORY)
        a.oval(cx+9*k,cy-3*k,1,1,BLACK)
        a.dot(cx+8*k,cy-5*k,WHITE)


def post(a):
    a.band(0,55,(BLACK,PINE,GREEN,VIRID,GREEN))
    a.stars(24,49)
    a.line(MINT,[(42,8),(40,12),(31,15),(30,17),(37,16)])
    a.line(GLOW,[(42,14),(49,14),(45,15)])
    a.line(VIRID,[(6,40),(16,36),(9,43),(15,42)],2)
    a.line(HONEY,[(9,30),(4,25),(14,12),(21,10),(27,23)],3)
    a.line(VERMILION,[(9,30),(4,25),(14,12),(21,10),(27,23)],2)
    a.panel(PETAL,[(7,24),(43,13),(50,34),(14,45)],PEN)
    a.panel(IVORY,[(8,24),(43,14),(49,33),(14,44)])
    a.line(PEACH,[(14,44),(24,27),(31,26),(49,34)],2)
    a.panel(WHITE,[(8,24),(43,14),(32,32),(26,34)],BRASS)
    a.line(IVORY,[(21,23),(37,18)],2)
    a.line(ROSE,[(12,35),(46,24)])
    for i in range(9):
        a.dot(13+i*4,35-round(i*1.25),WHITE)
    a.line(VERMILION,[(30,28),(37,38),(44,44)],3)
    a.line(BRASS,[(29,28),(37,38),(44,43)])
    a.line(VERMILION,[(29,31),(26,44),(28,48)],3)
    a.line(PETAL,[(28,32),(25,44)])
    a.oval(29,29,7,7,ROSE,COAL)
    a.oval(29,29,6,6,COAL,VERMILION)
    a.panel(VERMILION,[(24,28),(26,25),(29,27),(32,25),(34,28),(29,34)])
    a.line(PETAL,[(25,28),(26,26),(28,27),(29,28),(31,26),(33,27)])
    a.dot(26,27,WHITE)


def bell(a):
    a.band(0,55,(BLACK,NIGHT,ULTRAMARINE,IRIS,ORCHID))
    a.oval(20,22,13,13,HONEY)
    a.oval(25,19,13,13,NIGHT)
    a.stars(32,40)
    a.glitter(10,16,1,WHITE)
    a.glitter(43,14,1,IVORY)
    a.cloud(8,42,7,WHITE,PETAL,IRIS)
    a.cloud(34,45,6,IVORY,ORCHID,IRIS)
    a.line(GOLD,[(34,3),(31,10),(32,14)],2)
    a.panel(IRIS,[(32,12),(24,11),(21,16),(17,18),(6,28),(9,36),(13,27),(20,25),(28,18),(32,18)],PETAL)
    a.line(ORCHID,[(33,15),(26,14),(20,22),(11,26),(8,32)],2)
    a.oval(32,15,4,5,PEN,HONEY)
    a.oval(32,15,2,4,NIGHT,BRASS)
    a.panel(CLOUD,[(32,15),(39,20),(38,26),(40,32),(44,36),(39,40),(14,33),(17,30),(22,27),(24,20)],PEN)
    a.panel(IRIS,[(32,16),(38,20),(37,26),(39,33),(42,36),(28,33),(34,23)],SHADE)
    a.line(IVORY,[(22,28),(25,21),(29,18),(32,17)],2)
    a.line(WHITE,[(24,25),(26,21)])
    a.line(BRASS,[(24,21),(31,21),(37,25)])
    a.line(IVORY,[(25,20),(32,20),(37,24)])
    a.line(CHIP,[(17,30),(28,30),(40,34)],2)
    a.line(HONEY,[(18,29),(28,29),(39,33)])
    a.panel(PEN,[(14,33),(20,31),(28,32),(41,35),(44,38),(36,40),(27,40),(17,37)],GOLD)
    a.line(IVORY,[(16,32),(22,31),(30,32),(33,33)])
    a.line(BRASS,[(29,35),(27,41)])
    a.oval(26,41,3,3,BRASS,CHIP)
    a.oval(25,40,1,1,WHITE)
    a.glitter(30,26,2,HONEY)


def cart(a):
    a.band(0,55,(SEA,BLUE,IRIS,PEACH,PETAL,BAY))
    a.cloud(1,22,6,WHITE,PETAL,IRIS)
    a.box(0,35,55,56,POOL)
    a.line(GLOW,[(0,37),(54,37)])
    a.box(0,42,55,55,HONEY)
    for x in (12,36,44):
        a.box(x-1,13,x+1,39,RUSSET,CHIP)
        a.line(HONEY,[(x,13),(x,32)])
    a.line(CHIP,[(43,17),(48,19),(48,25)],2)
    a.oval(48,25,3,4,GOLD,CHIP)
    a.box(47,24,49,27,WHITE)
    for start,c in ((14,LEAF),(21,MOSS),(30,CORAL),(35,GOLD)):
        for j in range(5):
            x=start+2*j-3
            y=30-j*(4-j)//2
            a.oval(x,y,2,2,c,GREEN if c in (LEAF,MOSS) else EMBER)
            a.dot(x,y-1,LIME)
    a.panel(ROSE,[(10,32),(39,29),(44,31),(42,39),(11,41)],PEN)
    a.box(37,32,38,44,CHIP)
    a.line(BRASS,[(10,33),(42,30),(45,31)],2)
    a.line(HONEY,[(12,32),(37,30)])
    a.line(HONEY,[(21,39),(41,37)])
    a.line(RUSSET,[(26,38),(52,35)],3)
    a.panel(COAL,[(36,10),(45,18),(40,18),(36,17)],CHIP)
    for i in range(6):
        x=14+i*4
        y=13-i//2
        colour=VERMILION if i%2 else WHITE
        a.panel(colour,[(x,y),(x+4,y),(x,21-i//2),(x-5,21-i//2)])
        a.box(x-5,21-i//2,x-1,23-i//2,ROSE if i%2 else PETAL)
        a.line(CORAL if i%2 else IVORY,[(x,y),(x-4,20-i//2)])
        a.dot(x-3,24-i//2,CHIP)
    a.line(GOLD,[(13,13),(37,10)])
    a.panel(IVORY,[(11,32),(20,32),(12,39)])
    a.oval(23,41,8,8,RUSSET,PEN)
    a.oval(23,41,6,6,COAL,HONEY)
    for i in range(8):
        a.line(GOLD,[(23,41),(23+6*cos(i*pi/4),41+6*sin(i*pi/4))])
    a.oval(23,41,2,2,BRASS,CHIP)
    a.dot(23,40,WHITE)


def broth(a):
    a.band(0,55,(PINE,GREEN,BAY,GLASS,PINE))
    for x in (15,20):
        a.line(GLOW,[(x,27),(x-4,24),(x-3,21),(x+5,17),(x+6,14),(x+1,9)],2)
        a.line(IVORY,[(x-2,21),(x+6,17),(x+6,14)])
    a.box(19,44,36,48,GOLD,CHIP)
    a.panel(EMBER,[(6,30),(10,37),(18,44),(28,46),(37,44),(44,37),(49,29)],CHIP)
    a.line(PEACH,[(10,36),(21,41),(30,42),(44,37)])
    for x,h in ((15,39),(21,41),(28,42),(35,41),(41,38)):
        a.panel(BRASS,[(x-3,h-4),(x,h),(x+3,h-4),(x,h+2)])
        a.dot(x,h-2,IVORY)
    a.oval(27,29,22,7,IVORY,CHIP)
    a.oval(27,29,20,5,RUSSET,GOLD)
    for i in range(3):
        a.oval(16+i*2,29,5,3,LEAF,GREEN)
    for y in (11,15):
        a.line(PEN,[(21,y+5),(52,y-2)],3)
        a.line(CORAL,[(21,y+4),(52,y-3)])
        a.line(HONEY,[(22,y+5),(36,y+2)])
    for j in range(4):
        x=22+j*2
        a.line(GOLD,[(x,16),(x+1,20),(x-1,28),(x+6,30),(x+3,32)],2)
        a.line(IVORY,[(x+1,15),(x+2,20),(x,28),(x+7,30)])
    a.oval(38,28,6,4,WHITE,PEACH)
    a.oval(38,28,3,2,BRASS)
    a.dot(37,27,HONEY)
    a.line(IVORY,[(11,33),(21,35),(36,35),(44,33)])

def hearing(a):
    # A folded charter in front of the gold arch over the six offices.
    # Dark blue enamel surrounds a stepped crown, parchment and wax.
    a.box(0,0,55,55,NIGHT)
    a.oval(26,24,24,24,ULTRAMARINE)
    for x in range(5,52,3):
        for y in range(6,51,3):
            v=(x+y-24)**2
            c=('#3f60d8','#1736a8','#1e37b4','#25288b','#0f1a73')[min(4,v//316)]
            a.box(x,y,x+2,y+2,c if a.r.random()<.78 else ULTRAMARINE)
    for s in (-1,1):
        x=28+s*18
        a.line(HONEY,[(x-3*s,21),(x-s,19),(x+s,20),(x+2*s,23)])
        a.dot(x-2*s,20,WHITE)
        a.glitter(x-5*s,41,1,GOLD)
    a.line(HONEY,[(24,9),(26,8),(28,10),(30,8),(32,9)])
    a.dot(28,7,WHITE)
    # The palmettes sit clear of each other at both print sizes.
    a.panel(CHIP,[(15,17),(25,21),(28,12),(31,21),(41,17),(39,26),(17,26)])
    a.panel(BRASS,[(15,16),(25,20),(28,11),(31,20),(41,16),(38,24),(18,24)],HONEY)
    a.box(18,22,38,25,EMBER)
    a.box(18,22,38,23,GOLD)
    a.box(19,22,37,22,IVORY)
    for x,h,k in ((16,16,3),(28,13,4),(40,16,3)):
        a.panel(CHIP,[(x-k,h+1),(x,h-k),(x+k,h+1),(x,h+k+2)])
        a.panel(BRASS,[(x-k,h),(x,h-k-1),(x+k,h),(x,h+k)],IVORY)
        a.box(x-1,h,x+1,21,HONEY)
        a.box(x,h-k,x,21,IVORY)
        a.dot(x,h,WHITE)
        a.dot(x+1,h+1,GOLD)
    a.box(27,18,29,24,GOLD)
    a.box(27,17,27,23,IVORY)
    a.dot(28,22,WHITE)
    # Two pointed tongues under a seal, with the inner corners cut back.
    for s in (-1,1):
        x=28+s*4
        a.panel(ROSE,[(x-3,33),(x+3,33),(x+4+2*s,47),(x+s*2,44),(x-4+2*s,47)],GOLD)
        a.line(VERMILION,[(x,36),(x+s*2,43)],4)
        a.line('#ff6455',[(x-2*s,40),(x-s,43)])
    # Curl the parchment out, then back under the mouth of the roll.
    a.box(11,30,45,38,CHIP)
    a.panel('#cc8441',[(9,26),(21,28),(35,28),(46,26),(46,37),(35,38),(21,38),(9,37)])
    a.panel('#ffd392',[(9,25),(21,27),(35,27),(46,25),(46,35),(35,37),(21,37),(9,35)])
    a.line(IVORY,[(10,26),(21,28),(35,28),(45,26)],3)
    a.box(13,30,42,33,'#ffeabb')
    for x,s in ((11,1),(45,-1)):
        a.oval(x,35,4,4,CHIP)
        a.box(x-3,26,x+3,34,'#ffce8c')
        a.oval(x,26,3,2,IVORY)
        a.oval(x,35,3,3,'#efac6d')
        a.oval(x,35,2,2,EMBER)
        a.dot(x,36,RUSSET)
        a.box(x-1,26,x,32,IVORY)
        a.line(WHITE,[(x-s*2,31),(x-s*2,26),(x,25)])
        a.line('#bc6d2e',[(x+s*3,27),(x+s*3,33)])
        a.line('#d69752',[(x+s*4,34),(x+s*9,35)])
        a.line(WHITE,[(x+s*4,27),(x+s*8,28)])
    a.oval(28,34,8,8,PEN)
    a.oval(28,33,7,7,VERMILION,COAL)
    a.oval(28,33,5,5,COAL,'#fc4543')
    a.line('#ff7257',[(22,32),(23,30),(26,27),(30,27)])
    a.glitter(28,33,3,VERMILION)
    a.box(26,32,30,32,'#ff775d')
    a.box(27,30,27,35,'#ff7053')
    a.dot(27,32,IVORY)
    a.dot(25,28,PETAL)
    a.dot(31,39,CORAL)


def small_hearing(a):
    # Redraw both scroll ends and leave one full dark pixel between
    # the crown and the wax even on a 28-pixel tray.
    a.oval(14,14,12,12,ULTRAMARINE)
    a.oval(11,12,9,8,'#1633bc')
    a.box(9,9,18,11,EMBER)
    a.box(10,9,17,10,BRASS)
    a.box(9,10,18,10,IVORY)
    a.box(10,11,17,11,GOLD)
    for x,y in ((9,8),(14,6),(18,8)):
        a.box(x,y,x+1,10,EMBER)
        a.dot(x,y+2,IVORY)
        a.glitter(x,y,1,HONEY)
        a.box(x,y,x,10,BRASS)
        a.dot(x,y,WHITE)
        a.dot(x,y+1,IVORY)
    a.box(6,14,21,18,'#efb564')
    a.box(7,18,20,18,EMBER)
    a.box(6,14,21,16,'#ffe2ae')
    for x in (6,21):
        a.box(x-1,13,x+1,17,IVORY)
        a.oval(x,17,1,1,RUSSET)
        a.dot(x,16,WHITE)
        a.dot(x,17,CHIP)
    for x in (11,17):
        a.box(x-1,18,x+1,22,BRASS)
        a.box(x-1,18,x+1,21,VERMILION)
        a.dot(x,22,ULTRAMARINE)
        a.dot(x,21,ROSE)
    a.oval(14,16,4,4,COAL)
    a.oval(14,16,3,3,VERMILION)
    a.oval(14,16,2,2,COAL)
    a.box(13,16,15,16,'#ff6149')
    a.box(14,15,14,17,'#ff6149')
    a.dot(13,14,PETAL)
    a.dot(13,13,IVORY)
    a.dot(8,20,HONEY)
    a.dot(19,20,HONEY)
    a.dot(10,17,IVORY)
    a.dot(8,13,WHITE)
    a.dot(19,13,WHITE)
    a.dot(13,10,IVORY)
    a.dot(9,9,IVORY)
    a.dot(18,9,IVORY)


def quilt(a):
    # Orange fox on indigo cloth with a hooked needle following
    # the last red stitch. Leave a cool edge between fur and hem.
    a.box(0,0,55,55,NIGHT)
    a.oval(27,27,23,23,'#142078')
    for x in range(7,51,4):
        for y in range(8,50,4):
            if ((x+y)//4)&1:
                a.box(x,y,x+3,y+3,'#232d9e')
            a.dot(x+1,y+1,'#494dba')
    for x,y in ((25,9),(44,34),(18,41),(9,23)):
        a.glitter(x,y,1,HONEY)
    a.panel(PEN,[(8,11),(18,13),(23,18),(28,18),(37,12),(42,12),(39,24),
                 (40,31),(30,36),(26,41),(22,41),(18,36),(8,32),(12,26)])
    a.panel(RUSSET,[(10,13),(18,15),(24,21),(30,21),(40,13),(37,24),(38,30),
                    (30,34),(24,40),(14,33),(10,31),(14,26)])
    a.panel('#f34824',[(12,15),(19,18),(23,23),(29,22),(37,16),(35,25),
                       (37,29),(26,36),(23,37),(12,30),(15,25)])
    a.panel('#ff8c19',[(14,23),(17,18),(21,20),(29,20),(35,18),(35,25),
                       (31,28),(25,34),(21,32),(16,29),(13,27)])
    for s in (-1,1):
        def p(dx,y):return (25+s*dx,y)
        a.panel(COAL,[p(7,22),p(12,16),p(10,24)])
        a.panel(ROSE,[p(9,21),p(11,18),p(10,22)])
        a.panel(IVORY,[p(0,35),p(7,29),p(12,28),p(13,31),p(4,36),p(0,40)])
        a.panel(WHITE,[p(0,34),p(5,30),p(12,29),p(7,32),p(0,36)])
        a.line(PEN,[p(8,26),p(6,28),p(4,28)],2)
        a.dot(*p(7,26),WHITE)
        a.line(HONEY,[p(2,22),p(6,21)])
    a.box(23,34,27,36,PEN)
    a.dot(24,34,SKY)
    a.line(PETAL,[(16,38),(19,41),(26,43),(32,42),(36,40)])
    a.line(ROSE,[(15,38),(18,41),(25,44),(32,43),(37,40),(40,35),(40,29),(45,24)],2)
    a.line(WHITE,[(35,42),(45,16)],2)
    a.line(SKY,[(36,43),(46,18)])
    a.oval(45,19,2,4,IVORY)
    a.line(PEN,[(46,17),(45,20)])
    a.line(ROSE,[(41,16),(45,19),(49,20),(50,23),(49,28)])
    a.dot(43,16,PETAL)
    a.glitter(43,25,1,WHITE)


def small_quilt(a):
    palette = [NIGHT,ULTRAMARINE,'#e53818','#ffa91a',IVORY,WHITE,PEN,HONEY]
    for y,row in enumerate((
        '21111111111112','22311111111322','26231111113262',
        '26323333332362','12333333333321','32333333333323',
        '12363333336321','24266333366242','45542333324554',
        '14455433455441','11244566544211','11122466422111',
        '11111244211111','11111122111111')):
        for x,c in enumerate(row):
            a.dot(6+x,6+y,palette[int(c)])
    a.line(ROSE,[(10,20),(12,22),(17,21),(19,19),(20,14)])
    a.line(IVORY,[(17,21),(22,9)])
    a.dot(21,11,WHITE)
    a.dot(22,11,ROSE)
    a.dot(12,7,HONEY)
    a.dot(14,20,WHITE)


def kingfisher(a):
    # The witness who swore she saw a wing, before anybody made one.
    # Dawn seen from the water, behind the long straight bill.
    a.box(0,0,55,55,NIGHT)
    a.box(0,23,55,55,'#182264')
    a.box(0,38,55,55,'#151855')
    for i in range(9):
        t=pi+i*pi/8
        r=19 if i%2 else 22
        a.line(GOLD,[(26+cos(t)*10,27+sin(t)*10),(26+cos(t)*r,27+sin(t)*r)],2)
    a.oval(26,26,13,13,GOLD,RUSSET)
    a.oval(26,25,12,12,HONEY)
    a.oval(26,25,10,10,IVORY)
    a.box(0,26,55,41,'#14215a')
    a.line(HONEY,[(9,26),(23,26)])
    a.line(GOLD,[(13,28),(20,28)])
    a.line(IVORY,[(15,24),(24,24)])
    a.line(BLUE,[(11,38),(20,38)])
    a.line(POOL,[(16,40),(19,40)])
    # Breast, bib and shoulder.
    a.panel(BLACK,[(19,29),(45,22),(53,35),(49,53),(18,55),(20,42),(23,37),(18,34)])
    a.panel('#ab3517',[(19,32),(39,30),(36,50),(24,53),(20,49),(21,42),(24,37)])
    a.panel('#fa5b14',[(19,32),(36,33),(27,45),(26,52),(20,49),(22,41),(25,37)])
    a.panel('#ff9b20',[(20,33),(25,33),(30,37),(25,43),(23,50),(21,48),(23,41),(26,37)])
    a.line(HONEY,[(20,33),(26,34),(28,36),(24,42),(23,46)],2)
    a.line(IVORY,[(21,33),(24,34),(26,35)])
    a.panel(SEA,[(28,52),(30,42),(35,37),(43,35),(51,39),(48,51),(37,54)])
    a.panel('#006d99',[(30,53),(31,44),(35,39),(40,37),(50,41),(42,53)])
    for dx,dy in ((31,44),(35,40),(40,40),(35,46),(42,44)):
        a.panel(POOL,[(dx,dy),(dx+3,dy-2),(dx+7,dy+3),(dx+4,dy+4),(dx,dy+3)])
        a.line('#13dede',[(dx,dy+2),(dx,dy),(dx+3,dy-2),(dx+5,dy)])
        a.dot(dx+2,dy-1,GLOW)
    # Crest has a cut edge, white cheeks dip down at the nape.
    a.panel(BLACK,[(17,29),(19,24),(24,19),(30,17),(41,17),(46,20),(51,26),(48,26),
                   (52,33),(49,33),(51,40),(44,37),(34,37),(26,33)])
    a.panel(SEA,[(19,29),(27,22),(40,20),(49,25),(46,25),(51,32),(48,32),(50,39),
                 (43,36),(34,36),(25,32)])
    a.panel('#1468b1',[(19,28),(23,21),(30,18),(40,18),(48,23),(43,23),(49,28),(40,25),(30,25)])
    a.panel('#05bdcf',[(18,28),(23,22),(30,18),(40,18),(45,21),(36,20),(41,22),(32,22),(26,25)])
    a.line('#54fff5',[(21,25),(26,21),(31,19),(36,19)],2)
    a.line('#d8fffa',[(26,21),(29,20)])
    a.line(GLOW,[(31,22),(35,21)])
    a.line(SKY,[(40,21),(44,22)])
    a.line(POOL,[(43,23),(46,25)])
    a.panel(BLACK,[(17,31),(21,27),(30,24),(41,24),(31,29),(27,32)])
    a.panel(CLOUD,[(30,31),(35,27),(40,27),(46,32),(49,37),(39,33)])
    a.panel(WHITE,[(30,31),(35,27),(40,27),(45,32),(47,35),(40,32)])
    a.line(IVORY,[(37,28),(40,28),(43,31)])
    a.oval(29,28,4,4,BLACK)
    a.oval(29,28,3,3,EMBER)
    a.oval(29,28,2,2,GOLD)
    a.oval(29,28,1,1,PEN)
    a.box(27,26,28,27,WHITE)
    a.dot(30,30,IVORY)
    # Needle beak. The point stops one pixel inside the inner rim.
    a.panel(BLACK,[(4,35),(18,28),(22,28),(26,32)])
    a.panel('#414271',[(5,34),(19,29),(23,31)])
    a.line(CLOUD,[(7,33),(18,29),(21,29)])
    a.line(MIST,[(12,31),(17,29)])
    a.line(CORAL,[(18,28),(22,27)])
    a.line(GOLD,[(19,27),(21,27)])


def small_kingfisher(a):
    # A second cut of the same design. Preserve a single catchlight.
    a.box(0,0,27,27,NIGHT)
    for x,y in [(4,11),(6,7),(10,5),(14,3),(18,5),(22,8)]:
        a.line(GOLD,[(x,y),(13,13)])
    a.oval(13,13,6,6,HONEY)
    a.oval(13,13,4,4,IVORY)
    a.box(0,13,27,27,'#162066')
    a.line(GOLD,[(5,13),(11,13)])
    a.panel(BLACK,[(9,15),(12,10),(17,8),(21,9),(24,12),(23,12),(27,20),(15,27),(9,25),(11,19)])
    a.panel('#ff7119',[(9,16),(17,17),(13,23),(13,26),(10,24),(12,19)])
    a.line(HONEY,[(10,16),(14,18),(11,22),(11,24)])
    a.panel(BAY,[(14,25),(16,20),(21,18),(25,21),(23,25)])
    a.line(POOL,[(15,24),(17,21),(19,20),(23,22)],3)
    a.line(GLOW,[(16,22),(17,20),(20,20),(21,21)])
    a.panel('#1468b1',[(9,14),(12,11),(17,9),(20,9),(24,12),(19,11),(15,12)])
    a.line('#18eeee',[(10,13),(13,10),(17,9),(20,10)])
    a.line(MINT,[(13,10),(16,9)])
    a.line('#0970ae',[(11,13),(16,11),(20,11),(23,13)])
    a.line(POOL,[(12,12),(17,10),(21,11)])
    a.line(SEA,[(16,13),(19,12),(23,13),(24,15)])
    a.line('#89adcf',[(16,15),(20,16),(24,18)])
    a.panel(WHITE,[(16,15),(19,13),(21,14),(24,18),(21,16)])
    a.line(SEA,[(12,16),(17,17),(23,19)])
    a.oval(14,14,2,2,BLACK)
    a.oval(14,14,1,1,GOLD)
    a.dot(14,14,BLACK)
    a.dot(13,13,WHITE)
    a.dot(13,15,BRASS)
    a.dot(15,13,RUSSET)
    a.dot(14,15,HONEY)
    a.dot(15,15,EMBER)
    a.panel(BLACK,[(2,17),(9,14),(12,15)])
    a.line('#464874',[(4,16),(9,15),(11,15)])
    a.line(CLOUD,[(4,16),(9,14)])
    a.dot(9,14,WHITE)
    a.dot(10,14,BRASS)


def basket(a):
    # Split tail, the bright edge of the lower jaw and a different
    # weave on alternate rows. The print has its own small punch.
    a.band(0,55,('#065977',BAY,'#03446a','#003455','#04243e','#04112a'))
    for x,y in ((9,12),(17,6),(27,7),(32,17),(10,36),(42,24)):
        a.dot(x,y,POOL)
    a.line(MIST,[(18,20),(27,14),(38,8)])
    a.panel(WHITE,[(26,13),(28,12),(32,7),(30,11),(34,10),(30,13),(26,18),(28,14),(24,15)])
    a.dot(30,12,IVORY)
    a.oval(41,29,6,5,RUSSET,PEN)
    a.oval(41,29,5,4,GOLD)
    a.oval(41,29,3,2,BLACK,CHIP)
    a.line(IVORY,[(39,25),(42,25),(45,27)])
    a.panel(COAL,[(28,31),(36,24),(34,19),(34,11),(39,15),(41,18),(48,15),(46,21),(41,26),(38,33)],PEN)
    a.panel(VERMILION,[(31,30),(38,24),(35,18),(35,13),(40,18),(40,20),(47,16),(44,22),(39,26),(37,30)])
    a.line(CORAL,[(35,14),(36,18),(39,22),(43,19),(46,18)])
    a.line(PEACH,[(36,16),(37,19),(39,22)])
    a.line(PETAL,[(34,30),(38,26),(39,23)])
    a.line(IVORY,[(36,29),(38,27)])
    a.line(ROSE,[(38,17),(40,21),(43,20)])
    a.panel(SEA,[(6,20),(12,18),(18,18),(25,20),(31,23),(36,29),(28,36),(11,31),(4,23),(9,24)],BLACK)
    a.panel(CLOUD,[(7,20),(15,19),(23,20),(29,23),(34,29),(24,31),(12,31),(6,24),(11,26)])
    a.panel(WHITE,[(7,20),(10,21),(12,25),(19,25),(23,28),(29,28),(31,32),(13,31),(6,24),(11,26)])
    for x,y in ((8,20),(16,19),(23,21),(26,22),(29,24)):
        a.line(MIST,[(x,y),(x+3,y+1)])
    a.line(IVORY,[(7,20),(11,19),(17,19)])
    for x,y in ((22,21),(26,23),(30,25),(23,25),(27,27)):
        a.line(IRIS,[(x,y),(x+1,y+2),(x+3,y+3)])
        a.dot(x+2,y+3,MIST)
    for x,c in ((21,SEA),(18,IRIS)):
        a.line(c,[(x,22),(x,26),(x-1,28),(x-3,29)])
        a.dot(x-1,27,MIST)
    a.oval(14,23,3,3,SEA)
    a.oval(14,23,2,2,GOLD)
    a.oval(14,23,1,1,BLACK)
    a.dot(13,22,WHITE)
    a.dot(14,25,HONEY)
    for x in (12,43):
        a.oval(x,34,5,5,GOLD,PEN)
        a.oval(x,34,3,3,CHIP)
        a.oval(x,34,2,2,BLACK)
        a.line(IVORY,[(x-4,33),(x-3,31),(x-1,30)])
    a.panel(CHIP,[(10,30),(44,30),(39,44),(35,47),(19,47),(15,45)],PEN)
    a.panel(RUSSET,[(12,32),(42,32),(38,44),(35,46),(20,46),(16,44)])
    for j in range(4):
        y=33+j*3
        left=13+j*1.5
        a.box(left,y+2,41-j*1.5,y+2,EMBER)
        for x in range(14-3*(j%2),42,6):
            lo=max(x,round(left))
            hi=min(x+4,round(41-j*1.5))
            if hi-lo<1:
                continue
            a.box(lo,y,hi,y+1,GOLD if x<31 else BRASS)
            a.box(lo,y,hi-1,y,HONEY if x<31 else GOLD)
            if x<31:
                a.dot(lo,y,IVORY)
            a.box(hi+1,y-1,hi+1,y+1,CHIP)
    a.box(10,29,44,33,CHIP,PEN)
    a.box(11,29,43,31,GOLD)
    a.line(IVORY,[(12,30),(20,29),(40,29)])
    for x in range(13,45,5):
        a.line(RUSSET,[(x,29),(x-2,31),(x-2,32)])
        a.line(HONEY,[(x+1,29),(x-1,31)])
    a.line(WHITE,[(18,29),(22,29)])
    a.dot(16,30,IVORY)
    for x in (13,42):
        a.line(CHIP,[(x,29),(x-1,33),(x,36)],4)
        a.line(GOLD,[(x,29),(x-1,32),(x,35)],2)
        a.dot(x,29,IVORY)


def small_basket(a):
    a.band(0,13,('#065977',BAY,'#03446a','#003455'))
    a.line(MIST,[(10,9),(15,6),(19,5)])
    a.line(WHITE,[(16,3),(13,9)])
    a.box(14,6,15,7,IVORY)
    a.dot(14,6,WHITE)
    a.panel(ROSE,[(15,15),(18,12),(17,6),(20,9),(24,7),(22,11),(18,15)])
    a.line(VERMILION,[(17,14),(20,10),(23,9)],2)
    a.line(CORAL,[(17,7),(19,11),(23,9)])
    a.line(PETAL,[(17,14),(19,12)])
    a.panel(CLOUD,[(3,10),(8,9),(12,10),(17,14),(8,15),(4,13),(2,11),(6,13)],BLACK)
    a.line(MIST,[(4,10),(7,9),(10,10)])
    a.line(WHITE,[(3,12),(7,14),(12,14)])
    a.line(SEA,[(11,11),(11,13),(10,14)])
    a.line(IVORY,[(6,13),(8,13),(10,12)])
    a.line(WHITE,[(3,10),(6,9),(8,9)])
    a.line(IRIS,[(11,10),(13,11),(15,13)])
    a.dot(12,12,MIST)
    a.dot(12,13,IVORY)
    a.dot(14,13,MIST)
    a.oval(7,11,1,1,HONEY)
    a.dot(7,11,BLACK)
    a.dot(6,10,WHITE)
    a.box(6,14,21,16,CHIP)
    a.box(6,14,21,14,IVORY)
    a.box(6,15,21,15,GOLD)
    for x in (7,11,15,19):
        a.line(RUSSET,[(x,14),(x-1,15)])
    a.box(7,18,20,18,RUSSET)
    a.box(8,20,19,20,CHIP)
    for y in (17,19,21):
        a.box(7+(y-17)//2,y,20-(y-17)//2,y,GOLD)
        for x in range(9+(y-17)%4,20-(y-17)//2,4):
            a.dot(x,y,CHIP)
            a.dot(x+1,y,IVORY)
            a.dot(x+2,y,HONEY)


def die(art,i):
    a=Print(56,56,940+i)
    art(a)
    rim(a,56)
    return a.im


def badge(source,i):
    a=Print(28,28,130+i)
    a.im.paste(source.resize((28,28),Image.Resampling.NEAREST),(0,0))
    # At half size the eyes, hilts and rope fittings need a new
    # silhouette. Put back the light side of each small object.
    if i==0:
        a.line(HONEY,[(4,17),(13,18),(19,15),(22,12)])
        for u in (9,11,13):
            a.dot(u,16,IVORY)
    if i==1:
        a.line(HONEY,[(16,17),(19,16),(21,17)])
        a.box(18,18,20,21,GOLD)
        a.box(19,18,19,21,WHITE)
        a.box(17,22,20,22,BRASS)
        a.dot(19,23,IVORY)
        a.dot(9,15,IVORY)
        a.dot(12,15,IVORY)
    if i==2:
        a.oval(8,19,4,3,VERMILION)
        a.box(7,16,9,22,IVORY)
        a.box(4,19,12,19,WHITE)
        a.oval(8,19,2,1,SEA,BLACK)
        a.line(PEN,[(8,14),(7,17)])
        a.dot(9,13,WHITE)
        a.line(GLOW,[(9,11),(13,9),(17,10)])
    if i==3:
        for x,s in ((7,1),(20,-1)):
            a.line(PEN,[(x,5),(x+s*3,9)],3)
            a.line(BRASS,[(x,5),(x+s*3,9)])
            a.line(IVORY,[(x,11),(x+s*5,8)])
            a.dot(x,5,WHITE)
            a.dot(x+3*s,10,CHIP)
    if i==4:
        for x in (12,17):
            a.oval(x,11,1,1,PEN)
            a.dot(x,10,WHITE)
            a.dot(x+1,11,SKY)
        a.box(14,13,15,13,ROSE)
        a.dot(14,14,CHIP)
    if i==5:
        a.oval(12,12,2,2,COAL)
        for x,y in [(12,11),(13,10),(10,11),(11,13),(14,12)]:
            a.dot(x,y,HONEY)
    if i==6:
        a.line(IVORY,[(13,10),(13,14)])
        for x in (8,18):
            a.dot(x,15,WHITE)
    if i==7:
        for x,y in [(11,9),(19,15)]:
            a.line(IVORY,[(x-4,y-3),(x-2,y-1),(x,y)])
            a.line(HONEY,[(x-4,y+4),(x+1,y+1),(x+4,y)])
            a.dot(x,y,BAY)
            a.dot(x+3,y-1,PEN)
    if i==8:
        a.line(PETAL,[(12,13),(13,13),(14,14),(15,13),(16,13)])
        a.line(BRASS,[(13,15),(14,16),(15,15)])
    if i==9:
        a.line(WHITE,[(10,14),(13,10),(15,9)])
        a.line(HONEY,[(9,15),(14,15),(20,17)])
        a.dot(13,20,IVORY)
    if i==10:
        a.oval(11,20,4,4,COAL,PEN)
        a.oval(11,20,3,3,RIND,HONEY)
        a.line(BRASS,[(11,17),(11,23)])
        a.line(BRASS,[(8,20),(14,20)])
        a.dot(11,20,WHITE)
    if i==11:
        a.line(IVORY,[(7,17),(12,18),(19,17)])
        a.box(18,14,19,14,BRASS)
        a.dot(19,13,IVORY)
    if i==12:
        small_hearing(a)
    if i==13:
        small_quilt(a)
    if i==14:
        small_kingfisher(a)
    if i==15:
        small_basket(a)
    rim(a,28)
    return a.im


def tray():
    arts=[ships,ray,rescue,swords,cat,bloom,moth,brass,post,bell,cart,broth,hearing,quilt,kingfisher,basket]
    sheet=Image.new('RGBA',(224,336))
    for i,art in enumerate(arts):
        b=die(art,i)
        sheet.paste(b,((i%4)*56,(i//4)*56))
        sheet.paste(badge(b,i),((i%4)*28,224+(i//4)*28))
    return sheet
