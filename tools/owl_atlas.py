"""The Seventh Pane. An illuminated pocket atlas for eight roads.
The landscape, owl, glassblower and miniature schools are drawn here,
one atlas pixel at a time. There are no raster inputs.
"""
from math import sin, cos, pi, floor, hypot
from random import Random
from PIL import Image, ImageDraw

INK='#180e28'
PEN='#34112a'
DARK='#070e2d'
COVER='#63172a'
WINE='#8e1726'
RUBY='#c91632'
FIRE='#ff4720'
BRICK='#872e22'
BURNT='#bb5f1a'
BRASS='#e88c13'
GOLD='#ffbd20'
WARM='#ffdd54'
BONE='#fff2aa'
WHITE='#fffdf5'
PAPER='#ffedbc'
CLAY='#e7b779'
SEA='#00265a'
SHOAL='#0066a4'
MINT='#52f7eb'
TEAL='#06898c'
SKY='#33caff'
BLUE='#0355c8'
WATER='#0d99ef'
INDIGO='#1b1376'
DUSK='#413291'
PURPLE='#7321e7'
VIOLET='#c233ff'
PINK='#ff94fa'
LIME='#d4f031'
LEAF='#31bc21'
GREEN='#008341'
FIR='#004337'
PINS=((114,48),(164,71),(182,113),(164,159),(114,183),(64,159),(44,113),(64,71))




def rect(x,y,r,b,c,edge=None):
    art.rectangle((int(x),int(y),int(r),int(b)),fill=c,outline=edge)


def stroke(line,c,w=1):
    art.line([(round(x),round(y)) for x,y in line],fill=c,width=w)


def shape(line,c,edge=None):
    art.polygon([(round(x),round(y)) for x,y in line],fill=c,outline=edge)


def disc(x,y,r,c,edge=None):
    art.ellipse((x-r,y-r,x+r,y+r),fill=c,outline=edge)


def dot(x,y,c):
    art.point((int(x),int(y)),fill=c)


def spark(x,y,r,c=WARM):
    stroke([(x-r,y),(x+r,y)],c)
    stroke([(x,y-r-1),(x,y+r+1)],c)
    if r>=3:shape([(x-2,y),(x,y-3),(x+2,y),(x,y+3)],c)
    dot(x,y,WHITE)




def oval(x,y,w,h,col,edge=None):
    art.ellipse((x-w,y-h,x+w,y+h),fill=col,outline=edge)


def ribbon(points,a,b,c):
    for ink,w in ((a,5),(b,3),(c,1)):
        stroke(points,ink,w)


def gem(x,y,r,a,b,c):
    shape([(x-r,y),(x,y-r),(x+r,y),(x,y+r)],a)
    shape([(x-r+1,y),(x,y-r+1),(x+r-1,y),(x,y+r-1)],b)
    stroke([(x-r+2,y),(x,y-r+2),(x+r-2,y)],c)
    dot(x-1,y-1,WHITE)


def ornament(x,y,u,v):
    def path(points,ink,width=1):
        stroke([(x+i*u,y+j*v) for i,j in points],ink,width)
    path([(0,21),(2,18),(4,17),(7,12),(14,7),(18,7),(20,5),(21,1)],BURNT,3)
    path([(0,21),(2,18),(4,17),(7,12),(15,6),(18,7),(20,5),(21,1)],WARM)
    path([(1,9),(6,13),(12,11),(12,7),(10,4),(8,6),(10,8)],GOLD)
    path([(6,3),(6,6),(9,10),(13,10),(16,12),(15,15),(13,14)],BRASS)
    for a,b in ((8,1),(1,6),(6,6),(9,8),(4,9)):
        gem(x+a*u,y+b*v,3,DUSK,VIOLET,PINK)
    spark(x+7*u,y+6*v,1,BONE)
    for a,b in ((18,6),(3,15),(0,22)):
        gem(x+a*u,y+b*v,2,BURNT,GOLD,BONE)


def cover():
    for x in (4,209):
        for k,c in enumerate((INK,BRICK,'#bd4b32',PEN,COVER,'#892331','#60121f','#40132b')):
            rect(x+k,4+k,x+205-k,230-k,c)
        for i in range(x+14,x+187,5):
            for j in (8,226):
                rect(i,j,i+2,j,BRASS)
                dot(i,j,WARM)
        for j in range(21,215,5):
            u=x+4 if x<40 else x+201
            rect(u,j,u,j+2,BRASS)
            dot(u,j,WARM)
        for k,c in enumerate((PEN,BRICK,'#cb7e43',CLAY,'#a95939','#d99056','#f5bc75','#ffe1a1',PAPER)):
            rect(x+5+k,10+k,x+200-k,223-k,c)
        for i in range(140):
            u=rng.randint(x+10,x+186)
            v=rng.choice((11,12,14,218,220,221))
            stroke([(u,v),(u+rng.randint(2,9),v)],rng.choice((BURNT,BRICK,CLAY,'#ffed99')))
    for i,c in enumerate((BRICK,BURNT,'#9c4022','#522229',PEN,INK,'#4e1822',BRICK,CLAY)):
        rect(205+i,14,205+i,220,c)
    for j in range(13,224,18):
        rect(204,j-1,214,j+3,INK)
        rect(205,j,213,j+2,BURNT)
        rect(206,j,212,j,WARM)
        dot(206,j,WHITE)
    for x,s in ((2,1),(415,-1)):
        for y,t in ((2,1),(233,-1)):
            for k,c in enumerate((PEN,BURNT,BRASS,BONE,GOLD,BRICK,WARM,BRASS)):
                shape([(x+s*k,y+t*k),(x+s*(26-k),y+t*k),(x+s*(24-k),y+t*(6+k//2)),
                       (x+s*(9-k//2),y+t*(16-k)),(x+s*(6+k//2),y+t*(25-k)),(x+s*k,y+t*(26-k))],c)
            gem(x+s*8,y+t*8,5,BRICK,GOLD,BONE)
            for u,v in ((5,15),(15,5),(4,21),(20,4)):
                dot(x+s*u,y+t*v,BONE)
        rect(min(x,x+21*s),98,max(x,x+21*s),128,PEN)
        for k,c in enumerate((BRICK,WARM,BURNT,PEN,COVER)):
            a,b=x+s*k,x+s*(20-k)
            rect(min(a,b),99+k,max(a,b),127-k,c)
        spark(x+s*10,113,5,GOLD)
        gem(x+s*10,113,3,BRICK,GOLD,BONE)

    rect(216,16,393,213,PAPER)
    rect(219,18,391,211,None,BRICK)
    rect(220,19,390,210,None,BRASS)
    rect(221,20,389,209,None,'#ffda8b')
    for j in range(2758):
        dot(rng.randint(222,388),rng.randint(22,208),rng.choice(('#ffebad','#fff0c5','#fee8b1','#ffdfa1','#fee9b5')))
    for x,s in ((220,1),(390,-1)):
        for y,t in ((19,1),(210,-1)):
            for u,v in ((0,8),(1,10),(2,5),(4,3),(6,2),(10,1)):
                gem(x+s*u,y+t*v,2,WINE,BRASS,GOLD)
            gem(x+s*4,y+t*4,3,BRICK,RUBY,WARM)
    for y in (19,210):gem(306,y,5,BRICK,RUBY,BONE)
    for k,c in enumerate((PEN,GOLD,WINE,RUBY)):
        shape([(224+k,3+k),(240-k,3+k),(240-k,37-k*2),(232,29-k),(224+k,37-2*k)],c)
    spark(232,17,4,WARM)


def peak(x,y,r):
    shape([(x-r,y),(x-r*.41,y-r*.6),(x,y-r),(x+r*.19,y-r*.66),(x+r*.37,y-r*.63),
           (x+r*.828,y-r*.167),(x+r,y)],'#6d557e',DARK)
    shape([(x-r+1,y),(x,y-r+1),(x-r*.26,y-r*.217)],'#c58987')
    shape([(x,y-r+2),(x+r*.49,y-r*.267),(x+r*.331,y-r*.175)],'#934581')
    shape([(x-r*.8,y-r*.118),(x,y-r),(x+r*.7,y-r*.193),(x+r*.19,y-r*.583),(x+r*.134,y-r*.315),
           (x,y-r*.679),(x-r*.322,y-r*.261),(x-r*.32,y-r*.483)],WHITE)


def island(x,y,r,kind):
    oval(x,y+2,r+3,4,SHOAL,SEA)
    oval(x-1,y+3,r,2,TEAL)
    oval(x,y+1,r+1,3,CLAY)
    oval(x,y,r,3,FIR)
    for i in range(r):
        u=rng.randint(x-r+1,x+r-1)
        v=rng.randint(y-2,y)
        rect(u-1,v-1,u+1,v+1,rng.choice((LEAF,GREEN,FIR)))
        dot(u,v-1,LIME)
    if kind==1:
        peak(x-4,y-2,r//2)
        peak(x+4,y-1,r//2+2)
    if kind==2:
        for i in (-1,0,1):
            u=x+i*3
            rect(u-1,y-6,u+1,y-2,'#f8bf8c')
            rect(u,y-6,u,y-3,PEN)
            shape([(u-2,y-6),(u,y-(13 if i==0 else 10)),(u+2,y-6)],PINK)
            dot(u,y-8,WHITE)
    dot(x+1,y+4,MINT)


def sea():
    rect(23,16,203,213,SEA,BRASS)
    rect(24,17,202,212,None,DARK)
    for j in range(1100):
        u=rng.randrange(25,199)
        v=rng.randrange(18,211)
        stroke([(u,v),(u+2,v-1)],rng.choice(('#003466','#013769','#012052','#01265b')))
    for x,s in ((25,1),(201,-1)):
        for y,t in ((19,1),(210,-1)):
            ornament(x,y,s,t)
            stroke([(x+s*18,y+3*t),(x+s*42,y+3*t),(x+s*55,y+t),(x+s*64,y+2*t),
                    (x+s*66,y+6*t),(x+s*63,y+7*t),(x+s*62,y+5*t)],GOLD)
            gem(x+s*40,y+4*t,3,BURNT,GOLD,WARM)
    for t in (20,210):spark(114,t,5)
    for spec in ((43,51,9,2),(71,39,15,1),(87,27,4,0),(142,29,7,0),(165,39,10,2),(182,45,11,1),
                 (33,69,5,0),(32,84,4,0),(93,71,5,0),(96,86,9,1),(132,80,11,1),(193,87,6,2),
                 (30,141,5,0),(37,181,5,1),(48,193,9,2),(75,202,12,1),(97,153,9,1),(78,130,8,0),
                 (150,132,10,1),(132,151,6,0),(193,145,6,0),(193,180,6,1),(174,193,9,2),(149,202,12,1)):
        island(*spec)
    for i,(x,y) in enumerate(PINS):
        for u,v in ((PINS[(i+1)%8]),(114,114)):
            d=hypot(u-x,v-y)
            for k in range(0,round(d),5):
                r=round(x+(u-x)*k/d)
                q=round(y+(v-y)*k/d)
                disc(r,q,1,GOLD)
                dot(r,q-1,BONE)

def badge(n,x,y):
    bg=['#540d23','#0070d9','#964121','#163356','#086641','#e3390a','#151555','#220856'][n]
    disc(x+1,y+1,21,INK)
    disc(x,y,21,BURNT,DARK)
    disc(x,y,20,WARM,GOLD)
    disc(x,y,19,BRICK)
    disc(x,y,18,bg,PEN)
    for j in range(18):
        a=(j+7)*pi/13
        u=x+round(sin(a)*16)
        v=y+round(cos(a)*16)
        dot(u,v,BONE if n in (1,6) else BRASS)
    if n==0:
        for t,c in ((-11,'#a61036'),(-8,'#ea3a20'),(-4,'#ff9922'),(-2,GOLD)):
            stroke([(x-12,y+t),(x+12,y+t)],c,3)
        shape([(x-16,y+5),(x-8,y-3),(x-4,y-9),(x+3,y-9),(x+6,y-5),(x+14,y+3),(x+16,y+6),
               (x+9,y+12),(x-7,y+11)],'#5a0e18',PEN)
        for s in (-1,1):
            stroke([(x+2*s,y-9),(x+4*s,y-7),(x+6*s,y),(x+12*s,y+3)],FIRE,3)
            stroke([(x+s,y-9),(x+4*s,y-6),(x+4*s,y-3),(x+7*s,y+1),(x+11*s,y+2)],GOLD)
            stroke([(x+s,y-8),(x+s,y-12),(x+s*4,y-15)],GOLD)
        stroke([(x,y-15),(x,y-4),(x-3,y)],WARM)
        shape([(x-12,y+4),(x+11,y+4),(x+10,y+8),(x+4,y+9),(x+3,y+11),(x+6,y+13),(x+6,y+15),
               (x-6,y+15),(x-6,y+13),(x-3,y+11),(x-4,y+9),(x-9,y+8)],'#47416b',DARK)
        rect(x-10,y+5,x+9,y+6,'#938abb')
        rect(x-10,y+4,x+9,y+4,WHITE)
        rect(x-5,y+13,x+3,y+13,PINK)
        stroke([(x-3,y+8),(x-3,y+11)],'#b4b3fe')
    if n==1:
        for j in range(4):
            oval(x-11+j*6,y+6,5,4,WHITE,'#80c9ff')
            disc(x-10+j*6,y+4,4,WHITE)
        shape([(x-7,y+6),(x+11,y+6),(x+7,y+13),(x+2,y+16),(x-4,y+15)],DUSK,DARK)
        for u in (-5,-1,3,7):
            rect(x+u,y-3,x+u+2,y+5,CLAY,PEN)
            rect(x+u,y-3,x+u,y+5,WHITE)
        rect(x-7,y+5,x+11,y+6,BONE)
        rect(x-9,y+7,x+11,y+8,'#9493ed')
        shape([(x-8,y-4),(x+2,y-10),(x+12,y-4)],WHITE,PEN)
        stroke([(x-6,y-4),(x+2,y-8),(x+10,y-4)],'#9291b9')
        stroke([(x-14,y-4),(x-9,y-8),(x-4,y-8),(x+1,y-12),(x+6,y-12),(x+5,y-14),(x+3,y-13)],WHITE)
        stroke([(x-10,y-11),(x-7,y-13),(x-1,y-13)],MINT)
        spark(x-11,y-1,2,WHITE)
    if n==2:
        for x0,y0,w,h in ((-15,-6,7,11),(-10,-11,7,16),(-5,-15,9,13),(4,-13,5,10),(8,-10,5,15),
                          (10,-5,6,11),(-7,-5,6,14),(-3,-3,10,10),(-12,1,5,9),(-9,8,9,5),(0,6,6,8)):
            u=x+x0;v=y+y0
            rect(u,v,u+w,v+h,BRASS,BRICK)
            rect(u,v,u+w,v+1,GOLD)
            rect(u,v,u+1,v+h-1,WARM)
            rect(u+w-1,v+2,u+w,v+h,BURNT)
            dot(u,v,WHITE)
        stroke([(x-2,y+14),(x+6,y)],PEN,5)
        stroke([(x-2,y+14),(x+6,y)],BRICK,3)
        stroke([(x-3,y+14),(x+5,y)],GOLD)
        shape([(x-12,y-2),(x-7,y-5),(x+1,y-4),(x+8,y-2),(x+12,y+3),(x+12,y+8),(x+9,y+5),
               (x+4,y+2),(x,y),(x-4,y-2)],'#6561a0',DARK)
        stroke([(x-9,y-3),(x-6,y-4),(x+1,y-3),(x+7,y-1),(x+10,y+3)],WHITE)
        stroke([(x+2,y+1),(x+5,y-4)],DARK,2)
    if n==3:
        for s in (-1,1):
            for j in range(10):
                u=x+s*rng.randint(6,14);v=y+rng.randint(-7,6)
                rect(u-1,v,u+1,v+4,rng.choice((DUSK,'#9384b1',INDIGO)))
            for j in range(6):
                u=x+s*(4+j*2);v=y-12+j
                disc(u,v,3,LEAF,FIR)
                dot(u-1,v-2,LIME)
        shape([(x-12,y+8),(x+13,y+7),(x+8,y+14),(x,y+17),(x-8,y+14)],WATER,TEAL)
        shape([(x-6,y+7),(x-5,y-8),(x-2,y-13),(x+7,y-14),(x+4,y-8),(x+4,y+7)],WATER)
        for j in range(5):
            u=x-5+2*j
            stroke([(u+4,y-13),(u+2,y-12),(u,y-7),(u-1,y+4),(u-3,y+7)],WHITE if j%2==0 else MINT,2)
        for j in range(4):oval(x-6+4*j,y+7,3,2,WHITE)
        for i in range(9):rect(x+rng.randint(-6,2),y+9+i%4,x+rng.randint(3,8),y+9+i%4,MINT if i%3 else WHITE)
    if n==4:
        oval(x,y-2,16,13,'#a2f049')
        oval(x,y+9,12,4,LEAF,FIR)
        oval(x,y+12,9,3,LIME)
        for i in range(36):
            a=rng.uniform(-pi,pi)
            u=x+round(cos(a)*rng.randint(2,12));v=y-7+round(.55*sin(a)*rng.randint(2,11))
            c=rng.choice((GREEN,LEAF,'#71cd18',LIME))
            disc(u,v,3,c,GREEN)
            stroke([(u-2,v),(u-1,v-2),(u+1,v-2)],'#ebfa41')
        for s in (-1,1):
            ribbon([(x+s*8,y+13),(x+s*2,y+9),(x+s,y+3),(x+s*4,y-1),(x+s*10,y-3)],PEN,BRICK,'#e58927')
            stroke([(x+s*5,y-1),(x+s*6,y-5)],BRICK,2)
        ribbon([(x-1,y+12),(x,y+3),(x-2,y-2),(x,y-7)],BRICK,BURNT,GOLD)
        for k in (-8,-4,0,5,9):dot(x+k,y-9,WHITE)
    if n==5:
        oval(x,y-2,16,9,'#ff7313')
        oval(x,y,16,5,GOLD)
        for s in (-1,1):
            for j in range(3):
                disc(x+s*(j*3+7),y-3-j%2,2,BONE)
        for i in range(12):
            a=i*pi/6
            stroke([(x,y-8),(x+8*cos(a),y-8+8*sin(a))],WARM)
        disc(x,y-8,4,WHITE)
        oval(x,y+9,11,5,BURNT,BRICK)
        oval(x,y+6,14,5,BONE,BRICK)
        oval(x,y+6,11,4,'#f5b341',BRICK)
        for k in range(-9,10,3):dot(x+k,y+9,PEN)
        shape([(x-8,y+7),(x,y+7),(x+6,y-4)],BRICK,PEN)
        stroke([(x-1,y+6),(x+6,y-5)],WHITE)
    if n==6:
        for k in range(14):dot(x+rng.randint(-12,12),y+rng.randint(-11,1),WHITE)
        for u,v,r in ((7,-7,4),(-7,-10,2),(12,-2,2),(-11,-4,1)):spark(x+u,y+v,r,WHITE)
        for u,v,r in ((-7,8,9),(0,10,14),(7,10,7)):
            shape([(x+u-r,y+v),(x+u,y+v-r),(x+u+r,y+v)],'#464fab',INDIGO)
            shape([(x+u-r+2,y+v-1),(x+u,y+v-r),(x+u+1,y+v-r+3)],'#9dc7ff')
            shape([(x+u-r//2,y+v-r//2),(x+u,y+v-r-1),(x+u+r//2,y+v-r//2),
                   (x+u,y+v-r+3),(x+u-2,y+v-r+6),(x+u-2,y+v-r+4)],WHITE)
        for k in range(-10,11,3):
            shape([(x+k-2,y+12),(x+k,y+rng.randint(5,9)),(x+k+2,y+13)],DARK)
    if n==7:
        for s in (-1,1):
            for i,k in enumerate((3,7,10,13,15)):
                u=x+s*k;v=y-15+i*2
                shape([(u-4,v+2),(u+2,v+1),(u,v+6+i)],DUSK)
                stroke([(u+s,v+2),(u,v+6+i)],VIOLET)
        for k in range(-3,4):
            u=x+k*3;v=y-8+3*abs(k)
            rect(u-1,v,u+1,y+8,PURPLE)
            rect(u,v,u,y+8,PINK)
            dot(u,v,WHITE)
            stroke([(u-1,v+2),(u-1,y+4)],WHITE)
        oval(x,y+9,10,3,INDIGO,PEN)
        oval(x,y+7,9,2,VIOLET)
        stroke([(x-5,y+7),(x+4,y+6)],WHITE)
        spark(x+3,y-6,2,PINK)
    # Burnish the raised edge after painting the enamel.
    for j in (18,19,20):
        oval(x,y,j,j,None,BRICK if j==18 else WARM if j==19 else GOLD)
    for s in (-1,1):
        gem(x,y+s*20,4,BRICK,GOLD,BONE)
        for m in (-1,1):
            stroke([(x+m*4,y+s*18),(x+m*1,y+s*20)],BRASS)
        dot(x,y+s*20,WHITE)
        dot(x+s*19,y-4,BONE)

def quill(x,y,u,v,w,outer,mid,high,edge=GOLD):
    a=u-x;b=v-y
    z=hypot(a,b)
    dx=w*b/z;dy=-w*a/z
    def at(t,q):
        return (x+a*t+dx*q,y+b*t+dy*q)
    shape([at(0,0),at(.27,1),at(.67,.76),at(.84,.46),at(1,0),at(.71,-.78),at(.3,-1)],outer,INK)
    shape([at(.21,0),at(.48,.61),at(.9,.07),at(.63,-.49)],mid)
    stroke([at(.19,.88),at(.62,.91),at(1,0)],edge)
    stroke([at(.38,0),at(.71,.19)],high)
    dot(*at(.46,.06),BONE)


def courier(x,y):
    for j in (-2,-1,0,1,2):
        quill(x+j,y+6,x+j*7,y+34-abs(j)*6,6,INDIGO,PURPLE,VIOLET)
    for s in (-1,1):
        for i,(u,v) in enumerate(((38,-17),(45,-14),(43,-8),(40,-1),(35,5),(30,10),(22,15),(15,15))):
            a=19-i*2;b=-6+i*2
            quill(x+a*s,y+b,x+u*s,y+v,5,INDIGO,VIOLET if i%2==0 else PURPLE,PINK)
        for i,(u,v) in enumerate(((34,-12),(31,-6),(28,0),(23,6),(18,10))):
            quill(x+6*s,y+2,x+u*s,y+v,5,BLUE,SKY,MINT,BRASS)
        points=[(x+9*s,y-2),(x+13*s,y-1),(x+17*s,y-3),(x+20*s,y-9),(x+24*s,y-14),(x+30*s,y-16),(x+35*s,y-20)]
        ribbon(points,PEN,BRASS,BONE)
        for i in range(5):dot(x+(i*4+13)*s,y+2-3*i,WHITE)
        gem(x+21*s,y-10,3,INDIGO,BLUE,WHITE)
    oval(x,y+4,12,15,DUSK,INK)
    for s in (-1,1):
        for i in range(2):
            quill(x+4*s,y-3,x+s*(9-3*i),y+10+i*4,5,INDIGO,BLUE,SKY)
        oval(x+4*s,y+17,4,3,BRASS,PEN)
        for k in range(-1,2):
            oval(x+s*4+2*k,y+17,1,2,GOLD,BRICK)
            dot(x+s*4+2*k,y+16,WHITE)
    gem(x,y+8,6,PEN,SKY,BONE)
    gem(x,y+2,5,INDIGO,VIOLET,PINK)
    oval(x,y-8,12,9,BLUE,INK)
    for s in (-1,1):
        u=x+s*5;v=y-8
        for r,c in ((6,INK),(5,GOLD),(4,BONE),(3,BRASS),(2,DARK)):disc(u,v,r,c)
        dot(u-1,v-1,WHITE)
        quill(x,y-12,x+14*s,y-20,4,INDIGO,SKY,MINT)
        stroke([(x,y-11),(u,y-14),(x+10*s,y-15),(x+13*s,y-18)],BONE)
        stroke([(u-3,v-1),(u-2,v-3),(u+2,v-3),(u+3,v-1)],WARM)
        stroke([(u-4,v+3),(u,v+5),(u+4,v+3)],GOLD)
        dot(u-1,v-1,WHITE)
        dot(u+1,v+1,BRASS)
        for i in range(3):
            dot(x+s*(15+i*7),y+1-3*i,BONE)
    gem(x,y-6,3,BRICK,GOLD,BONE)
    spark(x,y-28,5,WARM)


def dragon():
    # The furnace is built from eight little courses of brick,
    # with a receding arched mouth and a single crown of fire.
    oval(361,205,26,2,CLAY)
    rect(370,159,381,166,INK)
    for j,w in enumerate((6,8,11,14,15,15,15,15)):
        y=163+j*5
        rect(374-w,y,374+w,y+5,INK)
        for k in range(-w+1,w,7):
            u=min(k+5,w-1)
            col=('#55405e','#463450','#6e526b')[rng.randrange(3)]
            rect(374+k,y+1,374+u,y+4,col)
            if u>k:rect(374+k,y+1,374+u-1,y+1,'#98738b')
    rect(367,160,383,163,INK)
    rect(367,160,383,161,DUSK)
    stroke([(374,159),(375,155),(379,152),(378,150),(370,149),(369,146),(372,144),(380,145),(383,143),(382,140),(377,138),(372,140)],'#bd76b8',2)
    stroke([(377,159),(383,154),(382,151),(376,149),(374,146),(380,142)],'#e5a7d8')
    for w,c in ((10,INK),(9,BRICK),(8,PEN),(6,FIRE),(5,GOLD),(3,BONE)):
        oval(375,187,w,w+2,c)
        rect(375-w,187,375+w,192,c)
    shape([(373,192),(371,188),(374,189),(375,182),(378,188),(379,185),(378,192)],WHITE)
    rect(362,192,388,194,INK)
    rect(365,192,385,193,BRASS)
    oval(352,204,19,2,CLAY)
    # Tail curls round the seat, forearms grip the blowpipe.
    oval(355,197,16,9,RUBY,INK)
    oval(355,197,12,7,'#ff3122',PEN)
    stroke([(353,203),(353,197),(358,194),(363,198),(361,201)],WINE,2)
    oval(344,191,10,12,WINE,INK)
    shape([(336,180),(344,177),(354,167),(353,165),(360,165),(365,171),(363,180),(355,189),
           (352,202),(337,202),(335,197),(333,191)],RUBY,PEN)
    shape([(342,185),(352,181),(356,174),(356,171),(360,174),(357,182),(348,190),(348,198),(352,202),
           (340,201),(338,196)],'#ffbf6a',PEN)
    for a,b in ((344,184),(349,181),(353,178),(354,175),(340,190),(339,194),(340,198)):
        stroke([(a,b),(a+3,b+2),(a+5,b+2)],BONE,2)
    for k in range(8):
        a=364-max(0,k-3)*2;b=165+3*k
        shape([(a-3,b),(a+3,b-3),(a,b+3)],BRICK)
        dot(a,b,WARM)
        dot(a-3,b+2,FIRE)
        dot(a-4,b+1,PINK)
    for x,y in ((336,202),(352,203)):
        oval(x,y,6,3,RUBY,PEN)
        for k in (-4,-1,2):
            dot(x+k,y+1,BONE)
            dot(x+k+1,y,BONE)
    points=[(368,195),(374,198),(374,201),(371,205),(365,206),(357,204),(351,204),(347,207)]
    stroke(points,INK,6)
    stroke(points,RUBY,4)
    stroke([(x,y-2) for x,y in points],GOLD)
    for k in (-1,0,1):dot(358+k*2,198+k,FIRE)
    for q in ([(336,186),(334,180),(334,176)],[(353,183),(348,188),(341,184),(336,177)]):
        stroke(q,PEN,6)
        stroke(q,WINE,4)
        stroke([(x-1,y-1) for x,y in q],FIRE)
    shape([(337,170),(340,164),(344,162),(349,158),(357,159),(364,164),(362,170),(357,173),
           (351,173),(345,176),(337,175),(335,173)],RUBY,INK)
    for i in (0,4):
        stroke([(344+i,164),(346+i,158),(350+i,156),(353+i,152)],PEN,3)
        stroke([(344+i,164),(346+i,158),(350+i,156),(353+i,152)],GOLD)
        stroke([(348+i,157),(347+i,154)],BRASS)
    for k in range(3):
        quill(352,164+k*2,364+k,157+k*4,3,WINE,FIRE,WARM,BRICK)
    stroke([(345,167),(348,165),(351,164)],PEN,3)
    stroke([(345,167),(348,166),(350,165)],GOLD)
    dot(347,166,WHITE)
    stroke([(337,173),(341,174),(346,171),(350,170)],PEN,2)
    stroke([(338,175),(341,175),(346,172),(349,171)],GOLD)
    dot(339,171,INK)
    stroke([(340,171),(336,167),(330,167),(327,164),(330,162),(331,164)],BRASS)
    stroke([(339,172),(328,171),(325,167),(321,168),(320,172),(322,173)],BURNT)
    stroke([(358,175),(355,180),(350,184),(348,186),(345,186)],BONE,3)
    stroke([(347,181),(349,183),(352,184)],CLAY)
    stroke([(338,165),(341,164),(343,165)],FIRE)
    dot(347,166,WHITE)
    for n in range(3):
        dot(360+3*n,192+n,BRASS)
        dot(362+3*n,195+n,FIRE)
    stroke([(348,207),(351,205),(357,204),(366,206),(372,204),(375,200),(374,196)],GOLD)
    # Glowing orb.
    rect(309,198,332,200,INK)
    for k in (311,320,329):
        rect(k,199,k+2,205,PEN)
        dot(k,201,BRASS)
    oval(320,192,10,6,PURPLE,PEN)
    oval(320,191,9,5,BLUE,GOLD)
    for i in range(7):
        u=314+i*2
        stroke([(u,190),(u+1,191+i%2),(u-1,194)],rng.choice((PINK,MINT,VIOLET)))
    oval(320,190,7,2,WARM,BRASS)
    stroke([(320,189),(339,174)],PEN,3)
    stroke([(320,189),(338,175)],BRASS)
    stroke([(321,189),(328,183)],WARM,2)
    spark(317,190,2,WHITE)
    for u,v in ((334,177),(337,176)):
        rect(u-1,v-1,u+1,v+1,FIRE,PEN)

def write(g):
    global art,book,rng
    rng=Random(884363)
    book=Image.new("RGBA",(512,512))
    art=ImageDraw.Draw(book)
    cover()
    sea()
    for i,(x,y) in enumerate(PINS):
        badge(i,x,y)
    courier(114,114)
    dragon()
    # Cursor and lamp stamps. The map itself never needs a new
    # texture when one visitor lights a room or turns a page.
    for i,col in enumerate((WARM,MINT,WHITE)):
        x=27+i*56
        for j,c in enumerate((PEN,col,WHITE)):
            oval(x,270,24-j,24-j,None,c)
        for s in (-1,1):
            for t in (-1,1):gem(x+s*17,270+t*17,3,BRICK,col,BONE)
        u=198+i*26
        gem(u,265,9,PEN,col,WHITE)
        gem(u,265,6,BRICK,'#109c72' if i==1 else WINE if i==0 else '#5f3390',col)
        if i==1:stroke([(u-3,265),(u-1,267),(u+3,263)],WHITE)
        if i==0:spark(u,265,2,WARM)
        if i==2:dot(u,265,BONE)
    for i,c in enumerate((COVER,INDIGO,'#096255','#673136')):
        for h in range(2):
            x=i*87;y=304+25*h
            for j,k in enumerate((PEN,GOLD if h else BURNT,BONE if h else WARM,c)):
                rect(x+j,y+j,x+82-j,y+20-j,k)
            for s in (5,77):gem(x+s,y+10,3,BRICK,WARM if h else BRASS,WHITE)
    for k in range(2):
        x=25+19*k
        stroke([(x-8,371),(x-5,373),(x,374),(x+5,373),(x+8,371)],PEN,5)
        stroke([(x-8,371),(x-5,373),(x,374),(x+5,373),(x+8,371)],WARM,2)
    target=g.ASSETS/'textures/gui/owl_atlas.png'
    target.parent.mkdir(parents=True,exist_ok=True)
    book.save(target)
