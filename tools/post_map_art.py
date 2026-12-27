"""Pennyweight's postal atlas, drawn at its intended GUI resolution.
Coordinates come from the square walls and canals, expressed in map pixels.
Only street blocks are abbreviated. The sixteen pins use world positions.
"""
from math import sin,cos,pi
from random import Random
from PIL import Image,ImageDraw

INE='#180f26'
NIGHT='#0c162c'
INK='#361c2c'
HIDE='#6b3133'
LOW='#985032'
OAK='#ad6236'
BRASS='#c3803a'
GOLD='#efb448'
WARM='#ffda77'
BONE='#fff1b3'
WHITE='#fffbe1'
PAPER='#ffe5af'
CLAY='#e6ae71'
RED='#aa1b27'
VERMILION='#ed4031'
RUBY='#770e27'
TEAL='#094458'
POOL='#09707a'
TIDE='#27a7a3'
COLD='#7ee4c2'
DARK='#111f3c'
print_rng=None
book=None
art=None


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


def paper(x,y,r,b,lit):
    for n,c in enumerate((INE,LOW if lit else BRASS,WARM,BRASS if lit else LOW,BONE if lit else DARK,
                          CLAY if lit else DARK,PAPER if lit else NIGHT)):
        rect(x+n,y+n,r-n,b-n,c)
    for j in range(2300):
        u=print_rng.randint(x+6,r-7)
        v=print_rng.randint(y+6,b-7)
        dot(u,v,print_rng.choice(('#ffdead','#ffe9b8','#ffedbe') if lit else ('#10182e','#131a30','#091229')))
    for i in range(x+11,r-9,4):
        for k in (y+8,b-8):rect(i,k,i+1,k,BRASS if lit else LOW)
    for i in range(y+11,b-9,4):
        for k in (x+8,r-8):rect(k,i,k,i+1,BRASS if lit else LOW)


def scribe():
    for x in (0,226):
        for k,c in enumerate((INE,HIDE,BRASS,WARM,LOW,DARK,INE)):
            rect(x+k,k,x+225-k,247-k,c)
        for u,s in ((x,1),(x+225,-1)):
            for v,t in ((0,1),(247,-1)):
                for j in range(4,25):
                    dot(u+s*j,v+t*4,GOLD)
                    dot(u+s*4,v+t*j,GOLD)
                stroke([(u+s*3,v+t*13),(u+s*14,v+t*3)],WARM,2)
                disc(u+s*6,v+t*6,3,LOW)
                disc(u+s*6,v+t*6,2,GOLD)
                dot(u+s*6,v+t*5,WHITE)
    paper(6,6,223,241,True)
    paper(231,6,445,241,False)
    for x in (235,441):
        for y in (12,235):
            s=1 if x<300 else -1
            t=1 if y<60 else -1
            for a,b in ((1,0),(0,1)):
                line=[(0,0),(1,11),(7,18),(11,17),(12,14),(11,12),(9,13)]
                stroke([(x+s*(4+a*u+b*v),y+t*(4+b*u+a*v)) for u,v in line],GOLD)
                for j in range(4,10):
                    dot(x+s*(j+4),y+t*(j+4),BRASS)
            spark(x+6*s,y+6*t,2)
    rect(224,2,229,246,INE)
    for y in (22,111,204):
        rect(219,y,234,y+21,INE)
        for i in range(14):
            c=[LOW,GOLD,WARM,BONE,GOLD,BRASS,LOW,BRASS,WARM,WHITE,GOLD,BRASS,LOW,HIDE][i]
            rect(220+i,y+1,220+i,y+19,c)
        for k in (2,17):
            rect(220,y+k,233,y+k+1,LOW)
            rect(220,y+k,227,y+k,GOLD)
        for u in (222,231):
            disc(u,y+10,1,OAK)
            dot(u,y+9,BONE)


def blossom(x,y):
    for u,v in ((-1,-1),(-1,1),(1,-1),(1,1)):
        disc(x+2*u,y+2*v,2,'#22574a')
        disc(x+2*u+1,y+2*v-1,1,'#70a549')
    disc(x,y,3,'#752133')
    for u,v in ((-1,0),(0,-1),(1,0),(0,1)):
        disc(x+2*u,y+2*v,1,'#fd7b85')
        dot(x+2*u,y+2*v-1,'#fff2d8')
    dot(x,y,GOLD)


def tree(x,y):
    disc(x,y+1,4,'#172e35')
    disc(x,y-2,3,'#224838')
    disc(x-2,y,2,'#488343')
    disc(x+1,y-1,2,'#72a340')
    stroke([(x-1,y-2),(x+1,y-3)],'#c6d749')


def flag(x,y,c=RED):
    stroke([(x,y),(x,y-8)],INE)
    shape([(x+1,y-8),(x+9,y-7),(x+7,y-5),(x+9,y-4),(x+1,y-5)],c,INK)
    stroke([(x+2,y-7),(x+5,y-7)],VERMILION)
    dot(x,y-9,GOLD)


def steeple(x,y,red=False,tip=6):
    rect(x-3,y-8,x+3,y,CLAY,INK)
    rect(x-2,y-7,x,y-1,BONE)
    rect(x-1,y-6,x-1,y-4,NIGHT)
    rect(x+1,y-6,x+1,y-4,HIDE)
    hue='#4e68a1' if not red else '#b73c2b'
    shape([(x-4,y-8),(x,y-8-tip),(x+4,y-8)],hue,INK)
    stroke([(x-3,y-9),(x-1,y-7-tip)],'#83aec6' if not red else GOLD)
    dot(x,y-9-tip,GOLD)


def keep(x,y):
    rect(x-15,y-8,x+15,y+9,CLAY,INK)
    for i in (-7,7):steeple(x+i,y-3,False,5)
    steeple(x,y-6,False,9)
    flag(x,y-23)
    rect(x-12,y-5,x+12,y+8,PAPER,INK)
    for i in (-13,-6,6,13):steeple(x+i,y+8,False,7 if abs(i)==6 else 4)
    rect(x-4,y-5,x+4,y+8,WHITE,INK)
    for i in (-4,0,4):rect(x+i-1,y-7,x+i+1,y-4,WARM,INK)
    disc(x,y+3,2,RUBY,INK)
    rect(x-2,y+4,x+2,y+8,RUBY)
    rect(x,y+2,x,y+8,BRASS)
    dot(x,y+4,WHITE)


def house(x,y,c):
    low,mid,hi=[('#802730','#bc402b','#ed873e'),('#262851','#44578f','#6e97bc'),
                ('#5e2144','#a53a5b','#eb7185'),('#124355','#147574','#54b997')][c]
    w=print_rng.choice((2,3,4))
    h=print_rng.choice((3,4,5))
    rect(x-w,y-h,x+w,y,print_rng.choice((PAPER,'#e69e68',BONE)),INK)
    rect(x+w-1,y-h,x+w-1,y-1,LOW)
    for u in range(x-w+2,x+w-1,3):rect(u,y-h+2,u,y-1,NIGHT)
    y-=h
    rect(x-1,y-5,x,y-2,INK)
    shape([(x-w-1,y),(x-w+1,y-4),(x+w-1,y-4),(x+w+1,y)],mid,INK)
    stroke([(x-w,y-1),(x-w+1,y-3),(x+w-1,y-3)],hi)
    if w>2:
        dot(x+1,y-2,low)
        dot(x+w-1,y-1,hi)


def wall(x,y,w,dy,n):
    for j in range(n):
        u=x+w*j;v=y+dy*j
        for k,c in enumerate((INK,WHITE,'#ecc286',LOW,HIDE,INK)):
            dot(u+dy*k,v+w*k,c)
        if j%4==0:
            for a in range(3):
                dot(u+w*a-dy,v+dy*a-w,INK if a!=1 else BONE)
                dot(u+w*a-dy*2,v+dy*a-w*2,INK)
        if j%5==2:dot(u+dy*3,v+w*3,PAPER)


def tower(x,y,colour=GOLD):
    rect(x-5,y-4,x+5,y+6,OAK,INK)
    rect(x-4,y-3,x,y+5,CLAY)
    rect(x-3,y-3,x-2,y+5,PAPER)
    rect(x-1,y+2,x,y+4,INK)
    for i,c in enumerate((INK,OAK,CLAY,PAPER,INE)):
        art.ellipse((x-6,y-2-i,x+6,y+3-i),fill=c,outline=None)
    art.ellipse((x-5,y-5,x+4,y-2),fill=HIDE,outline=BRASS)
    for u,v in ((-4,-6),(0,-7),(4,-6),(-3,-3),(1,-2),(5,-3),(-6,-4)):
        rect(x+u-1,y+v-1,x+u+1,y+v+1,BONE,INK)
    dot(x,y-5,colour)



def map_block(x,y):
    for u in range(-80,81,9):
        for v in range(-79,81,7):
            if abs(u)<5 or abs(v)<5:continue
            i=int(u>0)+2*int(v>0)
            a=x+u+print_rng.randint(-1,1);b=y+v+2+print_rng.randint(-1,2)
            if print_rng.random()<.174:tree(a,b)
            else:house(a,b,i)
    for k,c in enumerate((INK,LOW,BONE,BRASS,TIDE,POOL,TEAL,TIDE,CLAY,INK)):
        d=62-k
        rect(x-d,y-d,x+d,y+d,None,c)
    for i in range(28):
        a=print_rng.randint(-50,51)
        for s in (-1,1):
            stroke([(x+a,y+57*s),(x+a+2,y+57*s)],COLD)
            dot(x+57*s,y+a,COLD)
    for j in (-1,1):
        for k in (-1,1):
            for i in range(2):
                a,b=x+(36 if i else 58)*j,y+(58 if i else 36)*k
                u,v=(0,1) if i else (1,0)
                stroke([(a-6*u,b-6*v),(a+6*u,b+6*v)],INK,7)
                stroke([(a-6*u,b-6*v),(a+6*u,b+6*v)],CLAY,5)
                for n in range(-5,6,2):
                    stroke([(a+n*u-2*v,b+n*v-2*u),(a+n*u+2*v,b+n*v+2*u)],BONE,1)
            for i in range(2):
                if print_rng.random()<.53:blossom(x+(24+i*7)*j,y+41*k)
        for i in range(14):
            a=print_rng.randint(-74,74)
            if abs(a)>6:
                tree(x+93*j,y+a)
                if j<0 or abs(a)>68:tree(x+a,y+93*j)
        for i in (1,-1):
            blossom(x+96*j,y+94*i)
            blossom(x+88*j,y+97*i)
    for w,c in ((9,HIDE),(7,CLAY),(5,BONE)):
        stroke([(x-81,y),(x+81,y)],c,w)
        stroke([(x,y-88),(x,y+88)],c,w)
    for d in range(-82,83,3):
        dot(x+d,y,BRASS)
        dot(x,y+d,BRASS)
    # The abbey, exchange, arena and eastern docks.
    for j in (-1,1):
        steeple(x-5,y+j*56+6,j>0)
        steeple(x+5,y+j*56+6,j>0)
        steeple(x,y+j*56+4,j>0,8)
    for r,c in enumerate((INK,LOW,WHITE,GOLD,LOW,INK,CLAY,PAPER)):
        disc(x-55,y,10-r,c)
    for j in range(10):
        a=2*pi*j/10
        dot(x-55+7*cos(a),y+7*sin(a),INK)
    rect(x+45,y-21,x+85,y+21,POOL,INE)
    for j in range(24):
        r=print_rng.randint(46,82)
        t=print_rng.randint(-19,18)
        stroke([(x+r,y+t),(x+r+1,y+t)],TIDE)
    for j in range(-2,3):
        r=x+print_rng.randint(53,62)
        a=y+j*8
        rect(x+45,a-1,r,a+1,BRASS,INK)
        if j%2:
            u=r+8
            stroke([(u,a-6),(u,a+2)],INK)
            shape([(u+1,a-8),(u+6,a-2),(u+1,a-2)],BONE,NIGHT)
            shape([(u-1,a-6),(u-4,a-1),(u-1,a-1)],CLAY,INK)
            shape([(u-7,a),(u+7,a),(u+4,a+3),(u-4,a+3)],RED,INK)
    for n,c in enumerate((INK,TEAL,POOL,TIDE,LOW,PAPER)):
        k=24-n
        rect(x-k,y-k,x+k,y+k,c)
    for s in (-1,1):
        for t in (-1,1):
            tree(x+s*16,y+t*14)
            blossom(x+s*10,y+t*14)
    for r in (20,86):
        wall(x-r,y-r,1,0,r*2)
        wall(x-r,y+r-5,1,0,r*2)
        wall(x-r,y-r,0,1,r*2)
        wall(x+r-5,y-r,0,1,r*2)
        for s in (-1,1):
            for t in (-1,1):
                a=x+s*(r-2);b=y+t*(r-2)
                tower(a,b)
                if r>50:
                    flag(a,b-7)
                    art.arc((x-86,y-6,x-72,y+6),40,270,fill=BRASS)
        if r>50:
            for i in (-1,1):
                for a,b in ((x+83*i,y),(x,y+83*i)):
                    rect(a-7,b-9,a+7,b+6,CLAY,INK)
                    rect(a-6,b-8,a+6,b+1,RUBY,INK)
                    rect(a-3,b+2,a+3,b+6,HIDE,INE)
                    rect(a-3,b-6,a+3,b-2,None,GOLD)
                    stroke([(a-3,b-6),(a,b-4),(a+3,b-6)],GOLD)
                    flag(a,b-9)
    keep(x,y+3)
    compass(x-91,y+95)


def compass(x,y):
    disc(x,y,9,PAPER,OAK)
    disc(x,y,7,PAPER,INK)
    for i in range(8):
        a=i*pi/4
        u,v=cos(a),sin(a)
        r=11 if i%2==0 else 6
        tip=x+r*u,y+r*v
        shape([(x-3*v,y+3*u),tip,(x+3*v,y-3*u)],INK)
        shape([(x-1.9*v,y+1.9*u),tip,(x,y)],GOLD)
    disc(x,y,2,VERMILION,INK)


def starry(cx,cy):
    for j in range(3):
        art.arc((cx-65+j*3,cy-58+j*2,cx+65-j*3,cy+58-j*2),198,342,fill=(BRASS,LOW,WARM)[j])
    for j in range(1,25):
        a=j*pi/26
        u,v=round(cx+70*cos(a)),round(cy-62*sin(a))
        if j%4==1:spark(u,v,2,GOLD)
        else:disc(u,v,1,WARM if j%2 else BRASS)
    spark(cx,cy-59,5)
    for s in (-1,1):
        x=cx+s*75
        stroke([(x,cy+3),(x+s*4,cy-4),(x+s*6,cy-12),(x+s*6,cy-21)],GOLD)
        for j in range(3):
            u=x+(4+j)*s
            v=cy-3-j*4
            shape([(u,v),(u-4*s,v-1),(u-6*s,v-6),(u-2*s,v-4)],BRASS)
            stroke([(u-4*s,v-4),(u,v)],WARM)
            shape([(u+s,v),(u+5*s,v-1),(u+7*s,v-6),(u+4*s,v-5)],GOLD)
        spark(x+s*6,cy-23,3)
        for j in range(4):
            u=cx+s*(44+j*9)
            v=cy-23-j*4
            spark(u,v,2 if j%2 else 1,BRASS)


def feather(x,y,u,v,w,c):
    a,b=u-x,v-y
    f=w/max(1,(a*a+b*b)**.5)
    p,q=-b*f,a*f
    shape([(x,y),(x+.35*a+p,y+.35*b+q),(u,v),(x+.35*a-p,y+.35*b-q)],c,LOW)
    stroke([(x,y),(x+.85*a,y+.85*b)],WHITE)


def courier(x,y):
    for i in range(6):feather(x-10,y,x-40+i*2,y+4+i*3,3.4,BONE if i%2 else WARM)
    for i in range(10):feather(x+2,y-1,x-18-2*i,y-36+3*i,4.6,GOLD)
    shape([(x-18,y+3),(x+4,y-7),(x+14,y-10),(x+20,y-17),(x+26,y-18),(x+30,y-15),
           (x+29,y-11),(x+23,y-10),(x+20,y-4),(x+18,y+2),(x+11,y+8),(x-1,y+11)],GOLD,LOW)
    shape([(x-16,y+2),(x+12,y-8),(x+17,y-16),(x+24,y-18),(x+28,y-14),(x+22,y-12),
           (x+17,y-8),(x+15,y-3),(x+10,y+3),(x,y+6)],BONE)
    stroke([(x+11,y-6),(x+18,y-17),(x+24,y-19),(x+29,y-16)],WHITE)
    disc(x+24,y-15,2,INK)
    dot(x+23,y-16,WHITE)
    shape([(x+28,y-15),(x+35,y-11),(x+27,y-12)],GOLD,LOW)
    for j in range(13):
        u=x-32-14*sin(j*.26)
        v=y-51+4*j
        feather(x-6+j*.49,y-14+j*1.69,u,v,5.48,WARM if j%2 else BONE)
    shape([(x+7,y-5),(x-5,y-23),(x-32,y-40),(x-21,y-28),(x-28,y-27),
           (x-18,y-18),(x-24,y-18),(x-11,y-9),(x-17,y-10),(x-7,y-4),(x+1,y+3)],GOLD,BRASS)
    stroke([(x+6,y-5),(x-6,y-22),(x-29,y-38)],WHITE,2)
    for j in range(4):
        for k in range(j,5):
            u=x-2-j*3-k*2
            v=y-4-j*6-k*2
            stroke([(u+3,v),(u-2,v-3),(u,v)],BONE)
    stroke([(x+13,y-8),(x+19,y-4),(x+12,y+2),(x-6,y+11)],RUBY,4)
    stroke([(x+13,y-9),(x+19,y-5),(x+11,y+1),(x-6,y+9)],RED,2)
    for i in range(6):
        dot(x+14-i*3,y-i*(-1)+1,WHITE)
    shape([(x-20,y+5),(x-5,y+8),(x-8,y+22),(x-23,y+18)],RUBY,WARM)
    shape([(x-20,y+5),(x-5,y+8),(x-6,y+14),(x-21,y+11)],RED,BRASS)
    rect(x-15,y+10,x-12,y+14,GOLD,LOW)
    dot(x-14,y+11,WHITE)
    shape([(x+31,y-8),(x+48,y-11),(x+51,y),(x+33,y+4)],BONE,BRASS)
    stroke([(x+32,y-7),(x+42,y-3),(x+48,y-10)],LOW)
    disc(x+42,y-3,2,RED,RUBY)
    dot(x+41,y-4,VERMILION)



def tag(x,y,w,h,c,edge):
    a,b=w//2,h//2
    for i,tint in enumerate((INE,BRASS,WARM,edge,c)):
        r,t=a-i,b-i
        shape([(x-r+6,y-t),(x+r-6,y-t),(x+r,y-t+6),(x+r,y+t-6),
               (x+r-6,y+t),(x-r+6,y+t),(x-r,y+t-6),(x-r,y-t+6)],tint)


def plaque(x,y):
    for s in (-1,1):
        for u in (-1,1):
            disc(x+s*42,y+u*12,8,None,BRASS)
            disc(x+s*42,y+u*12,6,None,GOLD)
            stroke([(x+s*32,y+u*18),(x+s*13,y+u*18),(x,y+u*22)],BRASS)
            for j in range(4):
                dot(x+s*(12+j*4),y+u*16,WARM)
        spark(x+88*s,y,4)
    tag(x,y,174,28,PAPER,LOW)
    for s in (-1,1):spark(x+77*s,y,2,LOW)
    for u in (-1,1):
        a,b=x,y+u*16
        shape([(a,b+4),(a+4,b),(a,b-4),(a-4,b)],GOLD,LOW)
        dot(a,b,WHITE)
    rect(x-88,185,x+88,185,BRASS)
    for i in range(6):
        for s in (-1,1):
            dot(x+s*(37+i*7),185,WARM)
    spark(x,185,2)
    for s in (-1,1):spark(x+88*s,185,1)


def pins():
    for row in range(3):
        for i in range(16):
            x,y=10+i*22,268+row*24
            edge=[RUBY,TEAL,LOW][row]
            fill=[RED,POOL,PAPER][row]
            g=[WHITE,WHITE,INK][row]
            shape([(x-8,y-6),(x-4,y-9),(x+4,y-9),(x+8,y-6),(x+8,y+5),(x,y+10),(x-8,y+5)],WARM,INE)
            shape([(x-6,y-5),(x-3,y-7),(x+3,y-7),(x+6,y-5),(x+6,y+4),(x,y+8),(x-6,y+4)],fill,edge)
            if i==0:
                disc(x,y-1,4,None,g)
                stroke([(x-2,y-4),(x+2,y+2)],g)
                stroke([(x+2,y-4),(x-2,y+2)],g)
                stroke([(x,y-5),(x,y+3)],g)
                stroke([(x-4,y-1),(x+4,y-1)],g)
            elif i==1:
                for k in (-1,0,1):
                    u=x+k*3
                    rect(u-1,y-5+abs(k)*2,u,y+3,g)
                rect(x-4,y+2,x+4,y+3,g)
            elif i==2:
                rect(x-4,y-3,x+2,y+1,g)
                rect(x+3,y-3,x+4,y,None,g)
                rect(x-4,y+3,x+3,y+3,g)
                dot(x,y-5,g);dot(x-2,y-5,g)
            elif i==3:
                rect(x-4,y-4,x+4,y+2,None,g)
                stroke([(x-4,y-4),(x,y-1),(x+4,y-4)],g)
            elif i==4:
                disc(x,y-1,3,None,g)
                stroke([(x-5,y),(x+5,y-2)],g)
                dot(x+3,y-5,g)
            elif i==5:
                for j in (-4,-1,2):
                    rect(x-4,y+j,x+4,y+j+1,g)
                    dot(x+(2 if j==-1 else -2),y+j,fill)
            elif i==6:
                for s in (-1,1):
                    disc(x+3*s,y-3,2,g)
                    disc(x+2*s,y+1,1,g)
                rect(x,y-3,x,y+4,g)
            elif i==7:
                for j in range(-2,3):rect(x+2*j,y-abs(j)*2,x+2*j,y+3,g)
                stroke([(x-5,y+3),(x+5,y+3)],g)
            elif i==8:
                # The eye of the tail feather.
                shape([(x,y-6),(x+4,y-3),(x+3,y),(x,y+5),(x-3,y),(x-4,y-3)],g)
                disc(x,y-2,2,fill)
                dot(x,y-2,g)
            elif i==9:
                rect(x-2,y-5,x+4,y,g)
                rect(x-2,y,x-1,y+3,g)
                rect(x+3,y,x+4,y+3,g)
                rect(x-4,y-4,x-3,y+2,g)
                dot(x-5,y+2,g)
                dot(x-3,y-3,fill)
            elif i==10:
                for k in range(3):
                    u=k+2
                    rect(x-u,y-3+3*k,x+u,y-2+3*k,g)
                dot(x,y-5,g)
            elif i==11:
                rect(x-3,y-3,x+3,y+1,None,g)
                rect(x-1,y-4,x+1,y+2,None,g)
                rect(x-2,y-5,x+2,y-5,g)
                rect(x,y+2,x,y+4,g)
            elif i==12:
                stroke([(x+4,y+1),(x+4,y-3),(x+2,y-5),(x-1,y-5),(x-4,y-2),
                        (x-4,y+1),(x-2,y+3),(x+1,y+3),(x+2,y+2),(x+2,y-1),
                        (x+1,y-2),(x-1,y-2),(x-2,y-1),(x-2,y),(x,y)],g)
            elif i==13:
                shape([(x,y-5),(x+2,y-2),(x+5,y-3),(x+2,y+1),(x,y+2),
                       (x-2,y+1),(x-5,y-3),(x-2,y-2)],g)
                rect(x,y+1,x,y+4,g);dot(x,y-1,fill)
            elif i==14:
                disc(x,y-1,4,g)
                disc(x,y-1,2,fill)
                rect(x-5,y+3,x+5,y+4,g);dot(x,y-6,g)
            else:
                shape([(x-5,y-4),(x-2,y-2),(x+1,y-4),(x+4,y-3),(x+5,y),
                       (x+2,y+2),(x,y+2),(x-2,y),(x-5,y+2)],g)
                dot(x+3,y-2,fill)
                rect(x-1,y+3,x+2,y+4,g)
    for j,(c,t) in enumerate(((PAPER,LOW),(WARM,RED),(DARK,BRASS),(POOL,WARM))):
        x=47+j*98;y=355
        tag(x,y,88,26,c,t)
        for s in (-1,1):dot(x+s*37,y,t)


def write(g):
    global print_rng,book,art
    print_rng=Random(783242)
    book=Image.new('RGBA',(512,512))
    art=ImageDraw.Draw(book)
    scribe()
    map_block(116,124)
    starry(338,77)
    courier(336,68)
    plaque(338,108)
    pins()
    target=g.ASSETS/'textures/gui/pennyweight.png'
    target.parent.mkdir(parents=True,exist_ok=True)
    book.save(target)
