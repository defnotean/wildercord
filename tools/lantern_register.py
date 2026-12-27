"""A brass lantern register for Oathhold.

Ten small painted panes, the harbour at sundown, a music-box case and
the player's brass fittings. All coordinates are native screen pixels.
"""
from math import cos, hypot, pi, sin
from random import Random
from PIL import Image, ImageDraw


PEN = '#180d22'
RIND = '#37142b'
CHIP = '#69262a'
EMBER = '#a44120'
RUSSET = '#c66219'
BRASS = '#ee941c'
GOLD = '#ffbd33'
HONEY = '#ffdc5d'
IVORY = '#fff6b4'
WHITE = '#fffdf2'
BLACK = '#030f1c'
PINE = '#04252b'
GREEN = '#044337'
VIRID = '#006457'
JADE = '#00a57a'
GLOW = '#56ecd8'
BAY = '#035676'
POOL = '#08a5c1'
SEA = '#102a60'
NIGHT = '#171447'
BLUE = '#194ccc'
SKY = '#29b4f0'
MIST = '#c6e7ff'
CLOUD = '#939adb'
IRIS = '#56559a'
SHADE = '#42205d'
ROSE = '#b21e44'
COAL = '#7f1230'
VERMILION = '#ee2438'
CORAL = '#ff6531'
PETAL = '#ffb3ba'
LIME = '#e6f657'
LEAF = '#65c22d'
MOSS = '#237229'


class Print:
    def __init__(self, w, h, seed=8):
        self.im = Image.new('RGBA', (w,h))
        self.g = ImageDraw.Draw(self.im)
        self.r = Random(seed)
        self.w, self.h = w,h

    def dot(self,x,y,c):
        self.g.point((round(x),round(y)),c)

    def box(self,x,y,r,b,c,k=None):
        self.g.rectangle((round(x),round(y),round(r),round(b)),c,k)

    def oval(self,x,y,w,h,c,k=None):
        self.g.ellipse((round(x-w),round(y-h),round(x+w),round(y+h)),c,k)

    def line(self,c,points,w=1):
        self.g.line([(round(x),round(y)) for x,y in points],c,width=w)

    def panel(self,c,points,k=None):
        self.g.polygon([(round(x),round(y)) for x,y in points],c,k)

    def tilt(self,c,x,y,r,b,k=None):
        self.panel(c,[(x,y),(r,y-2),(r,b-2),(x,b)],k)

    def glitter(self,x,y,n,c=WHITE):
        self.box(x-n,y,x+n,y,c)
        self.box(x,y-n-1,x,y+n+1,c)
        if n>=3:
            self.box(x-1,y-1,x+1,y+1,c)
            self.dot(x,y,WHITE)

    def sun(self,x,y,r):
        for i,c in enumerate((CORAL,GOLD,HONEY,IVORY)):
            self.oval(x,y,r+3-i,r+3-i,c)
        self.box(x-8,y+2,x+5,y+2,WHITE)

    def band(self,top,bottom,palette):
        for y in range(top,bottom+1):
            j = (len(palette)-1)*(y-top)/(bottom+1-top)
            self.box(0,y,self.w-1,y,palette[int(j)])
            for i in range(5):
                x = self.r.randrange(self.w)
                if self.r.random()<j%1:self.box(x,y,x+self.r.randrange(2,9),y,palette[int(j)+1])

    def cloud(self,x,y,size,rim,silk,ink):
        for j,c in enumerate((rim,silk,ink)):
            for i in range(size):
                r = 1+min(i*2,(size-i)*2,3+int(sin(i*4.7)*1.4))
                self.oval(x+i*3,y+j*2,r,r,c)
            self.box(x-2,y+1+j,x+size*3,y+3+j,c)
        self.box(x+2,y+5,x+size*2,y+5,silk)

    def stars(self,n,h,c=IVORY):
        for _ in range(n):
            self.dot(self.r.randrange(self.w),self.r.randrange(h),self.r.choice((PETAL,c,MIST)))

    def sky(self):
        self.band(0,72,('#312787','#3740b5',BLUE,'#2672da',SKY,'#79dbff',MIST,IVORY))
        for i in range(7):
            self.cloud(self.r.choice((-8,23)),self.r.randrange(16,66),self.r.randrange(4,9),WHITE,MIST,CLOUD)

    def dusk(self):
        self.band(0,72,(PEN,NIGHT,'#163691','#51408f','#944187','#d45677','#fc805b','#ffcd81'))
        self.stars(42,53)

    def sea(self,y,palette=(NIGHT,SEA,BAY,POOL)):
        self.band(y,self.h-1,palette)
        for _ in range(2*(self.h-y)):
            u,v=self.r.randrange(self.w),self.r.randrange(y,self.h)
            self.box(u,v,u+self.r.randrange(0,6),v,self.r.choice(palette))

    def flower(self,x,y):
        self.oval(x,y,3,3,CHIP)
        for a,b in ((0,-1),(1,0),(0,1),(-1,0)):
            self.box(x+a*2-1,y+b*2-1,x+a*2+1,y+b*2+1,PETAL)
            self.dot(x+a*2,y+b*2,WHITE)
        self.box(x-1,y-1,x+1,y+1,BRASS)
        self.dot(x,y,HONEY)

    def lamp(self,x,y):
        self.line(PEN,[(x,y-19),(x,y)])
        self.box(x-3,y-4,x+3,y+5,VERMILION,RIND)
        self.box(x-2,y-2,x+2,y+3,CORAL)
        self.box(x-1,y-2,x+1,y+2,HONEY)
        self.dot(x,y,WHITE)
        self.box(x-2,y-5,x+2,y-4,BRASS)
        self.box(x-2,y+5,x+2,y+5,GOLD)
        self.box(x,y+6,x,y+8,VERMILION)

    def tile(self,x,y,w,h,c,tip=False):
        self.box(x-w,y-h,x+w,y,c,PEN)
        self.box(x-w+1,y-h,x,y-1,IVORY)
        self.box(x+w-1,y-h,x+w-1,y-1,IRIS)
        r = 2*w+1 if tip else w+1
        self.panel(CORAL,[(x-w-1,y-h),(x,y-h-r),(x+w+1,y-h)],RIND)
        self.line(GOLD,[(x-w,y-h),(x,y-h-r+1)])
        if tip:self.box(x,y-h-r-2,x,y-h-r,HONEY)
        for v in range(y-h+2,y,4):
            self.box(x-1,v,x-1,v+1,SEA)
            self.dot(x+1,v,CHIP)


def trawler(a):
    a.band(0,63,('#a43655','#f05631','#ff9540','#ffbb5a','#ffdc8c',MIST,SKY))
    for j in range(-4,5):
        t = pi*j/9
        a.line(EMBER,[(19,28),(19+34*sin(t),28-34*cos(t))])
    a.oval(19,26,17,17,None,ROSE)
    a.sun(19,26,10)
    a.cloud(-6,32,6,WHITE,MIST,CLOUD)
    a.cloud(28,30,9,WHITE,MIST,CLOUD)
    a.sea(56,(SEA,BAY,POOL,GLOW))
    a.panel(SEA,[(0,43),(3,36),(7,41),(19,50),(38,36),(40,57),(0,60)])
    for x in (9,17,28):
        y = 23 if x==17 else 33
        a.line(PEN,[(x,y),(x,48)],2)
        a.line(HONEY,[(x,y+1),(x,46)])
        a.line(PEN,[(x-11,49),(x,y+4),(x+10,44)])
        a.box(x-3,y+6,x+3,y+6,RIND)
    a.panel(VERMILION,[(18,21),(25,22),(23,24),(18,24)])
    a.tilt(IVORY,5,46,23,53,PEN)
    a.tilt(WHITE,13,40,24,47,PEN)
    a.line(ROSE,[(12,39),(24,37)],2)
    for x in (15,18,21):a.box(x,41,x+1,43,SEA)
    for x in range(6,23,3):a.box(x,47,x+1,48,PEN)
    a.panel(COAL,[(2,51),(23,48),(35,42),(35,48),(30,59),(8,62)],PEN)
    a.panel(VERMILION,[(5,52),(28,48),(23,57),(9,60)])
    a.line(PEN,[(2,51),(21,49),(35,43)],2)
    a.line(GOLD,[(3,52),(22,50),(34,45)])
    for i in range(5):a.dot(9+i*4,54-i,HONEY)
    a.line(WHITE,[(6,58),(17,57),(26,53)])
    for i in range(4):
        y=58+i*4
        for x in range(-4,44,10):
            t = x+(i%2)*5
            a.panel(BAY,[(t,y+4),(t+5,y-1),(t+11,y+2),(t+10,y+6)])
            a.line(GLOW,[(t,y+3),(t+5,y-2),(t+9,y)])
            a.line(WHITE,[(t+2,y),(t+5,y-2),(t+8,y-2)])


def butterfly(a):
    a.sky()
    a.panel(GREEN,[(0,66),(19,54),(35,53),(39,45),(39,75),(0,75)])
    for x,y,w,h in ((26,61,3,7),(33,59,3,12),(14,67,4,6),(3,69,3,4),(20,75,6,10)):
        a.tile(x,y,w,h,PETAL,x==33)
    for s in (0,1):
        ps=[(20+s,29),(19,37),(12+s,42),(11,47+s),(15,50),(13,55),(6,57+s),(0,64)]
        a.line(RIND,ps,2)
        a.line((VERMILION,GOLD)[s],ps)
    for s in (-1,1):
        def wing(col,points,k=None):
            a.panel(col,[(19+x*s,29+y-3*s) for x,y in points],k)
        wing(ROSE,[(0,1),(2,-6),(8,-11),(17,-15),(17,-8),(13,-2),(9,0),(13,4),(11,10),(6,13),(1,8)],PEN)
        wing(CORAL,[(1,0),(4,-6),(14,-12),(12,-6),(8,-3)])
        wing(HONEY,[(2,-1),(6,-6),(13,-10),(9,-5)])
        wing(BRASS,[(1,1),(8,1),(10,6),(7,10),(4,8)])
        wing(HONEY,[(3,2),(8,3),(7,8)])
        a.line(COAL,[(19+2*s,29-3*s),(19+13*s,20-3*s)])
        a.line(COAL,[(19+s,30-3*s),(19+8*s,37-3*s)])
        a.line(IVORY,[(19+6*s,24-3*s),(19+11*s,20-3*s)])
        for x,y in ((15,-10),(13,-5),(6,-7),(6,10),(11,5),(9,8),(10,-1)):
            a.dot(19+x*s,29+y-3*s,WHITE)
        a.line(PEN,[(19,26),(18+3*s,21),(18+5*s,20)])
    a.line(PEN,[(18,25),(20,32)],3)
    a.line(GOLD,[(19,26),(20,31)])
    a.dot(17,21,WHITE)
    a.glitter(8,13,1)


def wheel(a):
    a.dusk()
    a.oval(14,12,5,5,IVORY)
    a.oval(16,10,5,5,SEA)
    a.sea(61,(NIGHT,SEA,IRIS,ROSE))
    for x in range(0,43,4):
        y=a.r.randrange(53,60)
        a.box(x,y,x+3,61,PEN)
        a.dot(x+1,y+1,HONEY)
        for _ in range(3):
            v=a.r.randrange(62,75)
            a.box(x,v,x+2,v,a.r.choice((VERMILION,GOLD,WHITE)))
    for i in range(14):
        t=pi*i/7
        a.line(i%2 and CORAL or RUSSET,[(19,37),(19+18*cos(t),37+18*sin(t))])
    for r,c in ((18,BRASS),(16,ROSE),(9,CORAL)):
        a.oval(19,37,r,r,None,c)
    for x in (7,31):
        a.line(PEN,[(19,37),(x,61)],3)
        a.line(VERMILION,[(19,37),(x,61)],2)
        a.line(HONEY,[(19,37),(x,61)])
    for i in range(14):
        t=pi*i/7
        x,y=round(19+18*cos(t)),round(37+18*sin(t))
        a.box(x-2,y-1,x+2,y+3,VERMILION,RIND)
        a.box(x-1,y,x+1,y+1,HONEY)
        a.dot(x,y,WHITE)
    a.oval(19,37,4,4,VERMILION,PEN)
    a.oval(19,37,2,2,GOLD)
    a.glitter(19,37,1)
    a.glitter(29,16,1)

def whale(a):
    a.sky()
    a.cloud(-3,54,9,WHITE,PETAL,CLOUD)
    a.cloud(19,60,8,IVORY,PETAL,IRIS)
    a.cloud(4,72,10,MIST,CLOUD,IRIS)
    a.tile(14,30,3,6,PETAL)
    a.tile(25,26,4,11,'#ffbe82',True)
    a.tile(32,27,3,7,IVORY)
    a.tile(19,27,3,8,MIST,True)
    a.tile(37,25,3,10,WHITE)
    a.line(GREEN,[(6,33),(14,28),(25,25),(34,24),(40,21)],6)
    a.line(LEAF,[(5,33),(14,28),(25,25),(34,24),(40,21)],3)
    for x in range(6,37,4):
        a.dot(x,31-(x-6)*.33,LIME)
    a.panel(SEA,[(0,39),(8,30),(21,26),(31,25),(40,19),(40,36),(32,44),(21,49),(9,48),(3,45)],PEN)
    a.line(BAY,[(2,38),(11,31),(22,28),(33,26),(40,23)],3)
    for x in range(10,35,4):
        a.dot(x,33-x*.14,SKY)
    a.panel(MIST,[(1,41),(7,40),(20,40),(33,36),(27,43),(22,47),(12,47),(5,45)],PEN)
    for x in (5,9,13,17):
        a.line(IRIS,[(x,41),(x+4,45 if x==5 else 47)])
    a.line(WHITE,[(2,42),(11,40),(20,40)])
    a.panel(BLUE,[(20,38),(31,41),(36,46),(38,55),(33,53),(27,49),(21,46)],PEN)
    a.line(POOL,[(3,37),(10,33),(23,29),(32,27)])
    a.line(MIST,[(5,35),(12,32),(18,31)])
    a.line(SKY,[(22,39),(31,42),(36,47)])
    a.oval(15,36,2,2,PEN,GOLD)
    a.dot(14,35,WHITE)
    a.glitter(5,22,1)


def wedding(a):
    a.dusk()
    for x in (0,1,16,36):
        a.line(PEN,[(20,3),(x,14),(x-9,18)],2)
    a.lamp(7,23)
    a.lamp(19,18)
    a.lamp(31,22)
    a.sea(60,(PEN,NIGHT,IRIS,ROSE))
    for s in (-1,1):
        x=19+12*s
        a.line(EMBER,[(x,53),(x-2*s,66),(x-5*s,67)],2)
        neck=[(x,51),(x-3*s,44),(x,36),(x-1*s,33),(x-6*s,31)]
        for w,c in ((7,PEN),(5,CLOUD),(3,WHITE)):
            a.line(c,neck,w)
        a.oval(x-6*s,31,4,3,WHITE,PEN)
        a.dot(x-6*s,31,PEN)
        a.line(BRASS,[(x-9*s,31),(x-12*s,34)],2)
        a.oval(x,51,8,9,MIST,PEN)
        a.oval(x+3*s,51,5,6,WHITE)
        for j in range(3):
            p=x+j*2*s
            a.line(CLOUD,[(p,50-j),(p-2*s,52),(p,56),(p+2*s,57)])
        a.line(PEN,[(0 if s<0 else 39,52),(x,68),(x-s*9,72)],3)
        for i in range(6):a.flower(x+s*a.r.randrange(-12,10),a.r.randrange(66,75))
    for x,y in ((8,15),(20,10),(27,11),(34,16),(1,25)):
        a.flower(x,y)
    a.glitter(19,50,2,HONEY)


def hat(a):
    a.band(0,72,(PEN,NIGHT,SEA,BAY,SEA,NIGHT))
    for _ in range(55):
        x,y=a.r.randrange(-1,44),a.r.randrange(4,66)
        a.line(a.r.choice((CLOUD,BAY,SKY)),[(x,y),(x-1,y+6)])
        if a.r.random()<.35:a.dot(x-1,y+7,WHITE)
    a.oval(18,34,13,13,GOLD,CHIP)
    for j in range(4):
        for i in range(13):
            t=.57*pi+i*.23
            a.dot(18+(12-j*2)*sin(t),34+(12-j*2)*cos(t),(IVORY,BRASS)[i%2])
    a.line(IVORY,[(7,32),(10,26),(15,24),(21,23)])
    a.line(ROSE,[(6,40),(13,34),(32,28)],6)
    a.line(VERMILION,[(6,39),(13,33),(32,27)],3)
    a.panel(RUSSET,[(0,48),(7,38),(16,32),(28,28),(37,27),(43,33),(38,40),(13,54),(0,57)],RIND)
    a.panel(CHIP,[(0,54),(7,44),(16,39),(31,32),(39,32),(39,43),(7,55)])
    for j in range(3):
        a.line((IVORY,BRASS,HONEY)[j],[(0,49+j*2),(10,38+j*2),(23,31+j*2),(36,27+j*2),(40,29+j*2)],2)
    for x in range(12,37,4):
        a.line(RUSSET,[(x,48-.48*x),(x+2,51-.48*x)])
    a.line(GOLD,[(4,54),(19,47),(34,41)])
    a.panel(VERMILION,[(10,37),(3,34),(2,38),(7,41),(1,64),(6,60),(11,45),(12,52),(16,55),(12,40),(14,31),(10,32)],RIND)
    a.oval(10,38,2,2,CORAL,COAL)
    a.line(PETAL,[(6,37),(8,38)])
    a.line(LEAF,[(23,72),(22,62),(26,58)],2)
    a.panel(LEAF,[(22,64),(17,61),(11,55),(18,56),(21,58)],MOSS)
    a.line(LIME,[(12,55),(20,58),(22,62)])
    a.panel(LEAF,[(23,64),(27,57),(36,54),(32,60)],MOSS)
    a.line(LIME,[(23,62),(28,57),(35,55)])
    a.glitter(34,58,1,WHITE)
    for x in range(0,42,3):
        a.oval(x,72,a.r.randrange(2,6),a.r.randrange(1,5),GREEN,MOSS)


def cable(a):
    a.sky()
    a.panel(BAY,[(0,43),(25,56),(38,40),(41,65),(0,62)])
    a.sea(56,(SEA,BAY,POOL,SKY))
    for x in (30,37,26,1,9):a.tile(x,65 if x>=25 else 61,3,a.r.randrange(3,11),PETAL)
    a.line(PEN,[(-2,22),(40,6)],4)
    a.line(HONEY,[(-2,22),(40,6)])
    a.line(PEN,[(19,14),(15,22),(19,25)],4)
    a.line(BRASS,[(19,14),(15,22),(19,25)],2)
    for x in (17,22):a.oval(x,21-x*.4,2,2,BRASS,PEN)
    a.panel(RUSSET,[(7,30),(11,25),(21,22),(28,25),(31,29),(31,44),(27,49),(15,51),(7,47)],PEN)
    a.line(HONEY,[(8,29),(20,25),(25,25),(30,28)],2)
    a.box(8,29,30,44,GOLD,CHIP)
    for j,(x,w) in enumerate(((9,4),(14,6),(21,5),(27,3))):
        a.box(x,30,x+w-1,42,SEA,PEN)
        a.box(x+1,31,x+w-2 if w>3 else x+1,40,CLOUD)
        a.box(x+1,34,x+1,38,WHITE)
        a.dot(x+1,32,MIST)
    a.line(IVORY,[(8,44),(16,45),(30,44)])
    a.line(GOLD,[(9,46),(16,49),(27,47)],2)
    a.oval(19,46,2,2,HONEY,CHIP)
    a.dot(19,46,WHITE)
    a.panel(WHITE,[(15,54),(16,64),(9,64)])
    a.box(7,65,18,66,COAL)
    a.box(10,67,16,67,IVORY)


def owl(a):
    a.dusk()
    for x in (2,9,32,38):
        a.box(x,0,x+1,45,GREEN)
        a.line(VIRID,[(x,25),(x-6,17)])
    a.oval(19,47,18,24,GREEN,PEN)
    a.oval(19,32,16,14,JADE,PEN)
    for j in range(5):
        for x in range(6,37,5):
            y=41+(x*j)%5+j*4
            a.panel(VIRID,[(x-3,y),(x,y-2),(x+2,y+1),(x-1,y+6)],PINE)
            a.line(GLOW,[(x-2,y),(x+1,y+1)])
    for s in (-1,1):
        x=19+7*s
        a.oval(x,32,7,8,IVORY,PEN)
        a.oval(x-s,32,6,6,HONEY,CHIP)
        a.oval(x-s,32,3,4,BLACK,CHIP)
        a.dot(x,30,WHITE)
        a.dot(x-2,31,WHITE)
        a.panel(GREEN,[(19,30),(x+s*7,23),(x+s*11,13),(x+s,19),(19,24)],PEN)
        a.line(JADE,[(19,27),(x,21),(x+s*9,16)],2)
        a.line(HONEY,[(19,30),(x+s*8,22)])
        a.panel(COAL,[(19,50),(x+6*s,45),(x+7*s,59),(19,64)],PEN)
        a.line(IVORY,[(19,48),(x+5*s,44),(x+7*s,45),(19,50)])
        a.line(BRASS,[(19,51),(x+5*s,47),(x+6*s,58),(19,62)])
        a.glitter(x,54,2,HONEY)
        for j in range(3):a.oval(x+j*2*s,62-j*.5,1,2,GOLD,CHIP)
    a.panel(BRASS,[(16,39),(19,36),(22,39),(19,44)],CHIP)
    a.line(HONEY,[(19,37),(19,41)])
    a.line(BRASS,[(19,50),(19,63)],2)
    a.glitter(19,13,1)


def swan(a):
    a.dusk()
    a.cloud(-4,21,8,PETAL,'#e3839f',IRIS)
    a.cloud(21,14,9,PETAL,'#e3839f',IRIS)
    a.panel(SEA,[(0,34),(8,30),(14,33),(29,27),(39,23),(42,45),(0,43)])
    a.panel(PEN,[(0,43),(22,34),(34,29),(41,32),(38,48),(1,49)])
    for x in (21,23,28,32,37,39):
        y=a.r.randrange(34,39)
        a.box(x,y,x,y+1,BRASS)
        a.dot(x,y,IVORY)
    a.sea(42,(NIGHT,SEA,IRIS,ROSE))
    for i in range(25):
        x,y=a.r.randrange(39),a.r.randrange(46,73)
        a.box(x,y,x+2,y,a.r.choice((CLOUD,HONEY,IRIS,SEA)))
    a.panel(PETAL,[(5,52),(14,36),(9,32),(4,33),(9,27),(18,33),(13,47),(23,41),(36,33),(29,55),(15,57)],RIND)
    a.panel(WHITE,[(6,51),(14,36),(7,31),(9,28),(16,34),(12,51)])
    a.panel(BRASS,[(2,35),(7,29),(8,32)])
    a.dot(10,30,PEN)
    a.panel(MIST,[(8,52),(15,45),(35,37),(28,54),(16,56)],IRIS)
    a.panel(WHITE,[(13,45),(23,53),(24,45),(34,35),(21,42)],IRIS)
    a.panel(IVORY,[(10,52),(16,47),(21,55)])
    a.line(WHITE,[(6,53),(17,56),(28,55)])
    for x,y in ((3,59),(16,67),(34,61)):
        a.box(x-3,y-4,x+3,y+3,BRASS,ROSE)
        a.box(x-2,y-3,x+2,y+2,HONEY)
        a.box(x-1,y-2,x,y+2,WHITE)
        a.box(x-4,y+4,x+4,y+4,VERMILION)
        a.box(x-2,y+6,x+2,y+6,HONEY)
    a.glitter(24,22,1)


def marigold(a):
    a.dusk()
    for x in range(0,40,6):a.tile(x,78,3,a.r.randrange(3,12),IRIS)
    ribbon=[(-4,49),(3,54),(10,55),(16,52),(21,45),(29,43),(37,45),(43,38)]
    for w,c in ((11,PEN),(9,BRASS),(7,HONEY),(6,VERMILION),(3,ROSE)):
        a.line(c,ribbon,w)
    for x,y in ribbon:
        a.line(PEN,[(x,y+3),(x+3,71)],2)
        a.line(GOLD,[(x-2,y-3),(x+1,y+1),(x+3,y-1)])
    for x,y in ((34,13),(40,20),(42,29),(41,38),(35,44)):
        a.panel(CORAL,[(21,26),(x-6,y+2),(x,y),(x-4,y+6),(25,35)],RIND)
        a.line(GOLD,[(22,30),(x-5,y+3),(x,y)])
    a.panel(VERMILION,[(6,33),(4,26),(7,24),(15,26),(22,20),(28,21),(33,28),(28,36),(17,41),(7,42),(4,38),(17,34)],PEN)
    a.line(GOLD,[(6,25),(14,26),(20,20),(27,21),(35,15)],3)
    a.panel(COAL,[(5,29),(24,31),(19,37),(6,39)])
    a.line(IVORY,[(5,28),(15,30),(24,30)],2)
    a.line(IVORY,[(5,39),(13,37),(23,33)],2)
    for x in (7,10,13,16):
        a.line(WHITE,[(x,30),(x,31+x%2)])
        a.dot(x,37-x//5,WHITE)
    a.oval(21,25,4,4,IVORY,PEN)
    a.oval(20,25,2,3,VIRID,PEN)
    a.dot(19,24,WHITE)
    a.line(HONEY,[(5,27),(2,24),(4,20),(11,21)])
    a.line(BRASS,[(7,42),(10,46),(16,47)])
    a.line(HONEY,[(24,20),(26,15),(32,11),(35,13),(34,15)],2)
    a.line(PEN,[(7,27),(8,27)])
    a.line(HONEY,[(26,25),(29,22),(37,21)])
    a.line(HONEY,[(27,29),(31,27),(37,28)])
    a.line(GOLD,[(24,33),(31,34),(36,37)])
    a.line(IVORY,[(9,42),(12,47),(15,48)])
    a.line(BRASS,[(13,41),(16,44),(17,47)])
    a.glitter(11,15,1)
    a.glitter(29,29,1,HONEY)

PANES = (trawler,butterfly,wheel,whale,wedding,hat,cable,owl,swan,marigold)


def arch(a,x,y,r,h,c,out=None):
    a.panel(c,[(x-r,y+h),(x-r,y+r-1),(x-r+2,y+r-6),(x-r+5,y+r-10),
        (x-r+9,y+r-13),(x,y),(x+r-9,y+r-13),(x+r-5,y+r-10),
        (x+r-2,y+r-6),(x+r,y+r-1),(x+r,y+h)],out)


def frame(a,x,y,i):
    arch(a,x,y,22,75,GOLD,PEN)
    arch(a,x,y+2,21,72,CHIP,IVORY)
    arch(a,x,y+3,20,70,RIND,BRASS)
    arch(a,x,y+4,19,68,BLACK,PEN)
    m=Print(39,73)
    arch(m,19,5,18,66,WHITE)
    p=Print(39,73,9+i)
    PANES[i](p)
    a.im.paste(p.im,(x-19,y),m.im.getchannel('A'))
    for s in (-1,1):
        a.box(x+s*19,y+24,x+s*19,y+69,CHIP)
        a.box(x+s*20,y+28,x+s*20,y+51,HONEY)
        a.dot(x+s*20,y+70,WHITE)
    a.box(x-17,y+74,x+17,y+74,BRASS)
    a.box(x-16,y+74,x-6,y+74,WHITE)

def sundown():
    p=Print(196,61,54)
    p.band(0,37,('#554787','#8261a4','#ac7cb0','#db8499','#ff9984','#ffb56d','#ffda87',IVORY))
    p.sun(174,28,5)
    for x,y,n in ((0,21,13),(13,8,9),(45,12,9),(119,16,14),(180,13,7),(175,5,5),(92,21,10)):
        p.cloud(x,y,n,'#ffe3bc','#ffb798','#e17a81')
    for i in range(27):
        x=p.r.randrange(1,195)
        y=p.r.randrange(4,24)
        p.box(x,y,x+p.r.randrange(3,9),y,p.r.choice((PETAL,'#ffb678','#ffda9b')))
    p.panel(IRIS,[(0,33),(21,22),(54,31),(85,15),(139,25),(166,34),(192,28),(196,33),(196,41),(0,41)])
    p.panel(SHADE,[(0,46),(14,27),(26,24),(43,30),(72,25),(95,31),(102,22),(134,29),(146,34),(174,40),(0,51)])
    p.sea(36,(SEA,BAY,'#067885','#01829c',POOL))
    for i in range(60):
        x,y=p.r.randrange(67,195),p.r.randrange(37,60)
        p.box(x,y,x+p.r.randrange(1,5),y,p.r.choice(('#479cc5',GLOW,MIST)))
    for y in range(36,60):
        x=p.r.randrange(-4,4)
        p.box(170+x,y,176+x,y,p.r.choice((HONEY,IVORY,BRASS,WHITE)))
    for x,y in ((1,29),(21,32),(37,29),(54,25),(68,25),(109,25),(128,27),(147,31)):
        for i in range(4):
            p.tile(x+i*5,y+i,2,4,PETAL)
    p.panel(SEA,[(34,29),(71,18),(86,19),(110,22),(144,34),(134,41),(66,52),(0,57)])
    for x in range(52,131,8):
        p.box(x,28,x+6,38,BAY)
        p.oval(x+3,35,3,5,SEA)
    p.box(52,27,135,29,IVORY,CHIP)
    for x in range(54,133,8):p.box(x,29,x+1,36,PETAL)
    for x,w,h in ((60,2,6),(66,2,8),(74,3,7),(82,3,14),(91,4,16),(99,3,11),(108,2,9),(114,2,7)):
        p.tile(x,27,w,h,WHITE,True)
    p.box(90,3,90,15,IVORY)
    p.box(91,0,91,16,WHITE)
    p.box(92,5,92,15,PETAL)
    p.box(91,1,95,2,GOLD)
    p.box(91,16,91,19,ROSE)
    p.box(73,24,112,26,PETAL,PEN)
    for x,y in ((57,32),(67,30),(80,29),(86,28),(93,29),(101,29),(111,30),(119,32),(126,33),(136,35)):
        p.oval(x,y,5,3,PINE)
        p.oval(x,y-1,4,2,VIRID)
        p.box(x-4,y-2,x,y-2,LEAF)
    for i in range(24):
        x=21+i*5
        y=round(48-i*.43)
        w=p.r.choice((2,3,4))
        p.tile(x,y,w,p.r.randrange(3,9),p.r.choice((CORAL,PETAL,'#f9bc7e')))
    p.line(PEN,[(0,56),(70,45),(144,37)],3)
    p.line(IVORY,[(4,54),(70,44),(144,36)])
    p.line(BRASS,[(4,56),(70,46),(143,38)])
    for i in range(12):
        x=2+i*8
        p.tile(x,round(57-i*.5),p.r.randrange(3,6),p.r.randrange(4,11),PETAL)
    p.tile(48,45,4,18,PETAL,True)
    p.tile(31,51,5,10,PETAL)
    p.tile(13,56,5,11,PETAL)
    p.tile(72,53,3,9,PETAL,True)
    p.line(PEN,[(0,49),(57,53),(92,59)],5)
    p.line(IVORY,[(0,46),(58,51),(97,58)],2)
    for i in range(6):
        p.tile(14+i*12,65,5,p.r.randrange(5,12),CORAL)
    for x,y,k in ((157,52,6),(117,54,4),(100,49,3),(185,42,2)):
        p.line(PEN,[(x-k-1,y),(x+k,y)],2)
        p.box(x,y-2*k-2,x,y,PEN)
        p.panel(WHITE,[(x-1,y-2*k),(x-1,y-2),(x-k,y-2)])
        p.panel(IVORY,[(x+1,y-2*k+2),(x+1,y-2),(x+k-1,y-2)])
        p.box(x-k+2,y+2,x+k-2,y+2,HONEY)
    for x,y,k in ((137,6,4),(151,10,2),(132,13,2),(46,9,3)):
        p.line(PEN,[(x-k,y-1),(x-1,y),(x,y+1),(x+1,y-1),(x+k,y-3)])
    p.line(PEN,[(0,6),(12,4),(24,0)],3)
    p.line(BRASS,[(0,7),(11,5),(24,0)])
    p.lamp(13,21)
    p.line(PEN,[(13,16),(13,5)],2)
    p.line(PEN,[(193,61),(176,59),(187,51),(195,43)],5)
    for x,y in ((0,49),(4,53),(11,58),(16,61),(179,59),(185,53),(191,50),(195,45)):
        p.oval(x,y,6,5,GREEN)
        p.oval(x+4,y+1,3,2,LEAF)
        p.flower(x,y)
        p.dot(x+3,y+3,PETAL)
        p.dot(x-4,y+1,IVORY)
    return p.im


def cut(a,x,y,r,b,s,c,k=None):
    a.panel(c,[(x+s,y),(r-s,y),(r,y+s),(r,b-s),(r-s,b),(x+s,b),(x,b-s),(x,y+s)],k)


def gilt(a,x,y,r,b,s,c=PINE):
    for j,k in enumerate((PEN,RUSSET,IVORY,BRASS,CHIP,BLACK,VIRID,c)):
        cut(a,x+j,y+j,r-j,b-j,max(1,s-j*.57),k)
    a.box(x+s,y+1,r-s,y+1,GOLD)
    a.box(x+s,b-2,r-s,b-2,BRASS)
    for i in range(x+s+13,r-s-10,32):
        a.box(i,y+1,i+6,y+1,WHITE)
        a.box(i+8,y+1,i+16,y+1,RUSSET)
        a.box(i,b-3,i+13,b-3,HONEY)
    for x1 in (x+2,r-2):
        for v in range(y+s+20,b-s-10,42):
            a.box(x1,v,x1,v+6,WHITE)
            a.box(x1,v+8,x1,v+19,RUSSET)


def gem(a,x,y,r,glass=JADE,lit=GLOW):
    for i,c in enumerate((CHIP,HONEY,RIND,glass)):
        n=r-i
        if n<=0:break
        a.panel(c,[(x,y-n),(x+n,y),(x,y+n),(x-n,y)])
    a.dot(x-1,y-1,lit)
    a.dot(x,y,WHITE)


def rose(a,x,y,s=1,t=1):
    def path(points):
        return [(x+s*i,y+t*j) for i,j in points]
    a.line(BRASS,path([(0,17),(1,9),(6,4),(16,1),(29,0)]),2)
    a.line(HONEY,path([(2,10),(7,4),(16,2)]))
    for i,j in ((3,10),(13,3),(18,2),(25,0)):
        a.panel(MOSS,path([(i,j),(i+7,j+1),(i+10,j+5),(i+4,j+5)]),PEN)
        a.line(LIME,path([(i+1,j+1),(i+5,j+2),(i+7,j+4)]))
        a.line(GOLD,path([(i-2,j-1),(i,j-2),(i+4,j-2)]))
    for i,j in ((2,9),(7,5),(11,2),(15,6)):
        a.flower(x+s*i,y+t*j)
    a.glitter(x+s*23,y+t*6,1,IVORY)


def wings(a,x,y):
    a.oval(x,y+1,21,15,PINE,PEN)
    a.oval(x,y+1,20,14,GREEN,HONEY)
    for s in (-1,1):
        def p(q):
            return [(x+s*u,y+v) for u,v in q]
        a.line(CHIP,p([(10,4),(34,8),(50,3),(63,-4),(72,2),(69,8),(65,8),(64,5)]),4)
        a.line(HONEY,p([(10,4),(34,8),(50,3),(63,-4),(72,2),(69,8),(65,8),(64,5)]),2)
        a.line(IVORY,p([(58,-1),(62,-4),(67,-3)]))
        for i in range(6):
            v=5-i*3
            u=26+i*7
            a.panel(BRASS,p([(11,9),(23,v+1),(u-5,v),(u,v-3),(u-5,v+5),(u-12,v+7),(15,14)]),CHIP)
            a.line(HONEY,p([(16,8),(22,v+2),(u-5,v+1),(u-2,v)]),2)
            a.line(IVORY,p([(23,v+2),(u-5,v+1),(u-2,v)]))
        a.line(CHIP,p([(11,6),(16,6),(20,3),(22,-4),(26,-8),(33,-9),(38,-6),(37,-2),(32,1)]),5)
        a.line(GOLD,p([(11,6),(16,6),(20,3),(22,-4),(26,-8),(33,-9),(38,-6),(37,-2),(32,1)]),3)
        a.line(WHITE,p([(16,5),(19,3),(21,-4),(26,-9),(33,-10)]))
        gem(a,x+21*s,y+6,4,RUSSET,HONEY)
    for s in (-1,1):
        for i in range(5):
            u=24+6*i
            v=9-4*i
            a.line(CHIP,[(x+s*(u+1),y+v),(x+s*(u+5),y+v-1),(x+s*(u+9),y+v-4)])
            a.line(IVORY,[(x+s*(u+1),y+v-1),(x+s*(u+4),y+v-2)])
        a.line(HONEY,[(x+12*s,y-7),(x+16*s,y-4)])
        a.line(HONEY,[(x+13*s,y-2),(x+17*s,y)])
    a.panel(BRASS,[(x-11,y-1),(x-7,y-6),(x,y-11),(x+8,y-6),(x+11,y-1),(x+7,y+12),(x,y+17),(x-7,y+12)],PEN)
    a.panel(CORAL,[(x-8,y-1),(x,y-4),(x+8,y-1),(x+6,y+11),(x,y+13),(x-6,y+11)],RIND)
    a.panel(HONEY,[(x-6,y),(x,y-2),(x+6,y),(x+4,y+9),(x,y+11),(x-4,y+9)])
    for s in (-1,1):
        a.line(PEN,[(x,y-10),(x+5*s,y-5),(x+4*s,y+11),(x,y+13)])
        a.line(HONEY,[(x,y-10),(x+8*s,y-4)])
    a.box(x-10,y-3,x+10,y-1,IVORY,CHIP)
    a.box(x-2,y+1,x+2,y+8,IVORY)
    a.glitter(x,y+5,3,WHITE)
    a.dot(x+5,y+3,HONEY)
    a.dot(x-5,y+3,HONEY)
    a.box(x-7,y+12,x+7,y+14,GOLD,CHIP)
    gem(a,x,y-10,4,CORAL,HONEY)
    gem(a,x,y+16,4,GOLD,WHITE)

def music_box(a):
    for x in (42,439):
        cut(a,x-12,244,x+12,269,5,BRASS,PEN)
        cut(a,x-8,252,x+8,267,3,GOLD,CHIP)
        a.box(x-6,256,x+2,266,RUSSET)
        a.box(x+1,256,x+2,266,IVORY)
    gilt(a,19,213,461,261,12,GREEN)
    for s in (-1,1):
        x=240+s*160
        rose(a,x,238,s,1)
        rose(a,x+s*44,251,-s,-1)
        gem(a,x,244,13,ROSE,WHITE)
        a.glitter(x,244,7,IVORY)
        a.line(GOLD,[(x-14,244),(x,242),(x+14,244),(x,246),(x-14,244)])
        a.line(GOLD,[(x,232),(x+2,244),(x,256),(x-2,244),(x,232)])
        a.dot(x,244,WHITE)
    a.line(CHIP,[(460,245),(466,245),(466,251),(475,251)],5)
    a.line(BRASS,[(460,245),(466,245),(466,251),(475,251)],3)
    a.line(IVORY,[(460,244),(467,244),(467,250),(475,250)])
    a.oval(474,251,5,7,BRASS,PEN)
    a.oval(473,250,3,6,HONEY,CHIP)
    a.box(473,246,473,250,WHITE)
    cut(a,133,227,347,259,9,GOLD,CHIP)
    cut(a,134,228,346,258,9,PEN,HONEY)
    for x in (142,156,321,335):
        cut(a,x-2,231,x+2,256,2,BRASS,CHIP)
        a.box(x,234,x,254,HONEY)
        a.box(x-3,241,x+3,246,GOLD,CHIP)
    for i,c in enumerate((EMBER,BRASS,HONEY,IVORY,'#ffe2a8','#ffce78','#eca044',RUSSET)):
        a.box(160,231+i*3,320,233+i*3,c)
    for y in (237,240,243,246,249):a.box(160,y,320,y,'#e9963b')
    for x in range(159,318,2):
        y=round(2+10*abs(cos(x*.038))**9*a.r.random())
        a.box(x,256-y,x+1,256,CHIP)
        if y>=7:
            a.line(PEN,[(x,257-y),(x,254-y)])
            a.dot(x,258-y,GOLD)
    for x in range(162,318,4):
        h=a.r.randrange(2,6)
        a.box(x,252-h,x+3,252,CHIP)
        a.box(x,251-h,x+2,251-h,EMBER)
        a.dot(x+1,253-h,HONEY)
    for x in (172,191,194,281,300,304):
        a.box(x,243,x+1,248,CHIP)
        a.line(CHIP,[(x,241),(x,243)])
    a.box(160,252,320,256,CHIP)
    a.box(160,257,320,258,BRASS)
    for x in (159,320):a.box(x,233,x+1,251,CHIP)
    for s in (-1,1):
        x=240+126*s
        a.panel(GOLD,[(x-s*5,243),(x+s*4,239),(x+s*2,243),(x+s*4,247)],CHIP)
        a.dot(x,243,WHITE)


def register(a):
    music_box(a)
    gilt(a,1,12,478,226,19)
    cut(a,12,22,467,216,10,GREEN,BRASS)
    cut(a,13,23,466,215,10,PINE,BLACK)
    for x in range(30,233,8):
        for y in range(28,209,8):
            a.line('#053535',[(x-3,y),(x,y-3),(x+3,y),(x,y+3),(x-3,y)])
            a.dot(x,y,GREEN)
    for s in (-1,1):
        for x,k in ((17,1),(461,-1)):
            rose(a,x,26 if s==1 else 212,k,s)
    for i in range(10):
        x,y=39+i%5*43,41+i//5*85
        frame(a,x,y,i)
        gem(a,x,y+3,5,JADE,GLOW)
    for x in (39,82,125,168,211):
        gem(a,x,121,3,GOLD,IVORY)
        gem(a,x,206,3,GOLD,IVORY)
    a.box(241,19,248,220,PEN)
    for i,c in enumerate((CHIP,BRASS,HONEY,IVORY,GOLD,RUSSET)):
        a.box(242+i,20,242+i,220,c)
    for y in (60,84,165,189):
        cut(a,238,y-12,251,y+12,2,BRASS,PEN)
        for i,c in enumerate((CHIP,EMBER,GOLD,HONEY,IVORY,GOLD,BRASS,RUSSET,CHIP,BRASS)):
            a.box(240+i,y-11,240+i,y+11,c)
        for j in (-11,0,11):
            a.box(238,y+j,251,y+j+1,CHIP)
            a.box(240,y+j,250,y+j,IVORY)
    for y in (110,123,136,149):
        gem(a,244,y,4,JADE)
    for i,c in enumerate((PEN,BRASS,HONEY,CHIP,'#c9753c','#ffcf83','#fff1ce')):
        cut(a,253+i,21+i,470-i,217-i,14-i,c)
    for i in range(650):
        x=a.r.randrange(261,461)
        y=a.r.randrange(28,208)
        a.box(x,y,x+a.r.randrange(4),y,a.r.choice(('#ffedc3','#fff6d6','#ffefc8')))
    for s in (-1,1):
        for x in (267,455):
            sign=1 if x==267 else -1
            v=29 if s==1 else 208
            a.line(RUSSET,[(x+15*sign,v),(x+4*sign,v),(x-4*sign,v+7*s),(x-4*sign,v+18*s)])
            gem(a,x+9*sign,v,3,CORAL,HONEY)
            a.line(BRASS,[(x+6*sign,v+1*s),(x,v+8*s),(x,v+12*s),(x+4*sign,v+8*s)])
    for i,c in enumerate((BRASS,CHIP,IVORY)):
        a.box(262+i,45+i,461-i,109-i,c)
    a.im.paste(sundown(),(264,47))
    for s in (-1,1):
        h=362+83*s
        a.box(h-9,116,h+9,116,RUSSET)
        gem(a,h,116,4,CORAL,HONEY)
        a.box(273,182,450,182,'#ecbe77')
        gem(a,362,182,4,JADE,MIST)
    for x in (268,333,398):
        button(a,x,189,GREEN)
    wings(a,243,15)


def button(a,x,y,c):
    for n,k in enumerate((PEN,BRASS,HONEY,BLACK,c)):
        cut(a,x+n,y+n,x+58-n,y+17-n,max(1,6-n),k)
    a.box(x+10,y+2,x+25,y+2,IVORY)
    a.box(x+28,y+2,x+41,y+2,BRASS)
    a.dot(x+6,y+8,HONEY)
    a.dot(x+52,y+8,HONEY)


def fittings(a):
    # Cut-outs are drawn on the same sheet as the book.
    for j,c in enumerate((VIRID,COAL,ROSE,SEA,IRIS,RIND)):
        button(a,61*j,272,c)
    for j,c in enumerate((GOLD,GLOW,WHITE)):
        x=22+j*47
        y=304
        arch(a,x,y,22,75,None,c)
        arch(a,x,y+1,21,73,None,c)
        a.box(x-20,y+73,x+20,y+74,c)
        for s in (-1,1):
            a.glitter(x+20*s,y+71,2,c)
            a.glitter(x+17*s,y+13,1,c)
        a.glitter(x,y+2,3,WHITE)
    for j,c in enumerate((BRASS,GLOW,HONEY)):
        x=156+j*23
        gem(a,x,314,9,JADE if j==1 else RUSSET,c)
        if j==2:
            a.glitter(x,314,5,HONEY)
            a.glitter(x,314,3,WHITE)
        if j==1:a.line(WHITE,[(x-4,314),(x-1,317),(x+4,311)],2)
    for j in range(4):
        x=233+j*26
        y=315
        for s in (-1,1):
            w,h=((12,6),(11,2),(8,0),(10,3))[j]
            a.panel(HONEY,[(x,y+1),(x+s*(w-4),y-h-1),(x+w*s,y-h-3),(x+(w-2)*s,y-h+3),(x+3*s,y+4)],PEN)
            a.line(WHITE,[(x+s,y+1),(x+(w-1)*s,y-h-1)])
        a.panel(CORAL,[(x,y-4),(x-3,y+6),(x,y+4),(x+3,y+6)],CHIP)
        a.dot(x,y,WHITE)
    cut(a,226,338,331,353,5,PINE,CHIP)
    cut(a,227,339,330,352,5,None,BRASS)
    gem(a,233,345,4,JADE,GLOW)
    gem(a,324,345,4,JADE,GLOW)
    for j in range(2):
        x=160+22*j
        cut(a,x-9,334,x+9,352,5,VIRID if j else GREEN,BRASS)
        a.line(HONEY,[(x-4,339),(x+4,347)],2)
        a.line(HONEY,[(x-4,347),(x+4,339)],2)


def paint():
    a=Print(480,384,69)
    register(a)
    fittings(a)
    return a.im


def write(g):
    target=g.ASSETS/'textures/gui/lantern_register.png'
    target.parent.mkdir(parents=True,exist_ok=True)
    paint().save(target)
