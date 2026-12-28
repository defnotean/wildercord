"""Mariner's folding chart. North is at the top.

oathhold.chart is the north-to-south printing plate, measured at four
blocks to a cell against the clipped city plans. It is common to every
copy of the city. It does not contain a seed, player or saved terrain.
'.' pavement, ':' stalls, '-' quay, '~' water, '*' trees, 'W' curtain
wall, R/H/V roof bands. Keep bridges when editing the plate. Addresses
are registered separately, in block units relative to the city origin.
"""
from math import cos, sin, pi, hypot
from pathlib import Path
from random import Random

from PIL import Image
from lantern_register import (
    BLACK, BLUE, BRASS, CHIP, CLOUD, COAL, CORAL, EMBER, GLOW, GOLD, GREEN,
    HONEY, IRIS, IVORY, JADE, MIST, NIGHT, PEN, PETAL, PINE, POOL, Print,
    RIND, ROSE, RUSSET, SEA, SHADE, SKY, VERMILION, VIRID, WHITE,
    cut, gem, gilt,
)

# Each quarter is struck with one dark, one middle and one light ink.
SLATES = (
    ('#533749','#8d5354','#bf7257'),
    ('#0c454b','#247774','#54a592'),
    ('#6b282f','#b54131','#de6846'),
    ('#234354','#426677','#6b9b9b')
)
TIDE = '#076993'
WAVE = '#128eae'
PIER = '#b87239'
SHORE = '#68e1de'
BARK = '#543130'
CLAY = '#eed192'
ROAD = '#ffefbc'
SHRUB = '#598149'


def engraving():
    rows=Path(__file__).with_name('oathhold.chart').read_text(encoding='ascii').splitlines()
    assert len(rows)==512 and all(len(r)==512 and not set(r)-set('.:-~*WRHV') for r in rows)
    def plate(x,z):
        return rows[z%512][x%512]
    platework=Print(512,512,3746)
    brush=platework.im.load()
    colours={}
    for z,row in enumerate(rows):
        for x,c in enumerate(row):
            u,v=abs(x-256),abs(z-256)
            r=max(u,v)
            west,north=plate(x-1,z),plate(x,z-1)
            east,south=plate(x+1,z),plate(x,z+1)
            before=north+west
            adj=before+south+east
            shadow=any(k in 'HVWR' for k in before)
            block=(z>256)*2+(x>256)
            ink,middle,bright=SLATES[block]
            lapse=(x*79+z*53)%7
            if c=='W':
                rgb=('#3c3647','#644747','#936750','#644747','#493441')[r%5]
                if c not in before:rgb='#f2be61'
                if '.' in adj:rgb='#76444a'
            elif c=='*':
                rgb=('#355e3e' if shadow or '*' not in south+east else
                     '#93ad58' if '*' not in before else SHRUB if lapse>1 else '#759249')
                if r>245:rgb='#a1915a' if lapse else '#b19c63'
            elif c=='~':
                rgb=SHORE if adj.count('~')<4 else TIDE if lapse else WAVE
            elif c=='-':
                rgb=PIER if shadow or '~' in adj else '#f1ae62'
            elif c in 'RH':
                rgb=ink if c not in south+east else middle if c in before else bright
            elif c=='V':
                rgb=BARK if shadow else '#b8722c'
            elif c==':':
                rgb='#c7824c' if shadow else '#d29b67'
            else:
                rgb='#c09666' if shadow else CLAY if lapse else '#dfb77a'
                if min(u,v)<3 or r in (150,151,165,166,235):rgb=ROAD
            if rgb not in colours:
                colours[rgb]=tuple(bytes.fromhex(rgb[1:]))+(255,)
            brush[x,z]=colours[rgb]
    return platework

def arena(a,x,z):
    # Sand, the dark colonnade, painted standards and the eight ways in
    for r,c in [(20,BARK),(19,HONEY),(18,EMBER), (16,COAL),(15,ROSE),(13,VERMILION),(12,EMBER),
                (11,GOLD),(10,CHIP),(9,ROAD)]:
        a.oval(x,z,r,r,c)
    for j in range(16):
        angle=j*pi/8
        p=cos(angle);q=sin(angle)
        for k in range(11,19):
            a.dot(x+p*k,z+q*k,IVORY if j%2==0 else BRASS)
    for d in (-1,1):
        for h,v in ((0,d),(d,0)):
            for k in range(11,20,1):
                a.line(HONEY,[(x+h*k-v*2,z+v*k-h*2),(x+h*k+v*2,z+v*k+h*2)],2)
            a.oval(x+16*h,z+16*v,3,3,BARK,GOLD)
            a.box(x+16*h-1,z+16*v-1,x+16*h+1,z+16*v+1,ROAD)
        a.oval(x,z+d*4,1,1,BRASS)
    a.oval(x,z,2,2,VERMILION,BRASS)


def ship(a,x,z,n,colour):
    a.panel(CHIP,[(x-n,z-2),(x+n,z-3),(x+n-3,z+3),(x-n+2,z+3)],PEN)
    a.line(GOLD,[(x-n,z-2),(x,z),(x+n,z-3)])
    a.line(SHORE,[(x-n+1,z+3),(x+n-2,z+3)])
    for u,h in ((-3,7),(1,11),(n-3,8)):
        v=x+u
        a.box(v,z-h,v,z-2,PEN)
        a.panel(colour,[(v,z-h),(v+2,z-4),(v-4,z-3)],PEN)
        a.line(IVORY,[(v-1,z-h+1),(v-4,z-3)])
        a.line(HONEY,[(v-2,z-4),(v+1,z-5)])


def spire(a,x,y,k,r=3,height=7):
    a.box(x-r,y-height,x+r,y,IVORY,BARK)
    a.box(x+1,y-height,x+r-1,y-1,PIER)
    a.box(x-1,y-height+2,x-1,y-2,CHIP)
    a.panel(k,[(x-r-1,y-height),(x,y-height-r-4),(x+r+1,y-height)],PEN)
    a.line(IVORY,[(x-r,y-height-1),(x-1,y-height-r-2)])
    a.dot(x,y-height-r-4,GOLD)


def crown(a,x,y,k,clock=False):
    a.oval(x,y+1,17,4,CHIP)
    a.box(x-13,y-10,x+13,y,PIER,BARK)
    a.box(x-13,y-13,x+13,y-9,k,PEN)
    a.line(HONEY,[(x-12,y-12),(x+12,y-12)])
    for s in (-1,1):
        spire(a,x+11*s,y+1,k,3,8)
        spire(a,x+6*s,y,k,2,14)
    if clock:
        a.panel(BARK,[(x-5,y-9),(x,y-21),(x+5,y-9)],PEN)
        a.box(x-5,y-10,x+5,y,IVORY,CHIP)
        a.oval(x,y-10,6,6,IVORY,CHIP)
        a.oval(x,y-10,5,5,NIGHT,BRASS)
        a.line(WHITE,[(x,y-14),(x,y-10),(x+3,y-9)])
        a.dot(x,y-10,GOLD)
    else:
        spire(a,x,y,k,4,14)
        a.box(x-4,y-10,x+4,y,IVORY,PEN)
        a.oval(x,y-7,2,2,k,BRASS)
    a.box(x-2,y-3,x+2,y,CHIP)
    a.box(x-1,y-2,x+1,y+3,ROAD)


def belfry(a,x,z,ink):
    a.oval(x,z+1,5,3,BARK,HONEY)
    spire(a,x,z+1,ink,3,6)
    a.oval(x,z-2,2,2,GOLD,PEN)
    a.dot(x,z-3,WHITE)


def gild_map(a):
    # The procession roads and the bridges stay legible between views.
    for sign in (-1,1):
        for other in (-1,1):
            for r in (55,239):
                x,z=256+r*sign,256+r*other
                a.oval(x,z,4,4,BARK,HONEY)
                a.oval(x,z,2,2,SEA,BRASS)
                a.dot(x,z-1,WHITE)
            belfry(a,256+160*sign,256+160*other,ROSE if other<0 else POOL)
        for r in (55,239):
            for x,z in ((256+r*sign,256),(256,256+r*sign)):
                a.box(x-5,z-3,x+5,z+3,BRASS,BARK)
                a.box(x-1,z-2,x+1,z+4,ROAD)
                for i in (-4,4):
                    spire(a,x+i,z+2,BLUE,2,4)
    # Tournament, northern abbey, southern exchange, palace and belltower
    arena(a,103,256)
    crown(a,256,110,JADE)
    crown(a,256,418,ROSE,True)
    crown(a,256,229,SEA)
    belfry(a,293,224,GREEN)
    # The Red Ram above the oven doors on the upper court.
    x,z=237,241
    for s in (-1,1):
        a.oval(x+3*s,z-1,2,2,HONEY,BARK)
        a.dot(x+3*s,z-1,PEN)
        a.dot(x+3*s,z-3,IVORY)
    a.oval(x,z,2,3,VERMILION,BARK)
    a.dot(x,z,WHITE)
    a.dot(x,z+1,IVORY)
    a.dot(x-1,z-1,CHIP)
    a.dot(x+1,z-1,CHIP)
    # The fountain stands at the head of the long inner pool.
    a.oval(256,302,6,6,POOL,CHIP)
    a.oval(256,302,4,4,TIDE,SHORE)
    gem(a,256,302,3)
    for i,(x,z) in enumerate(((412,232),(437,232),(467,234),(454,250),(414,285),(435,285),(465,284))):
        ship(a,x,z,8 if i!=3 else 11,(VERMILION,IVORY,JADE,BLUE,ROSE,GOLD,IVORY)[i])
    for z,k in [(213,JADE),(278,ROSE),(301,JADE)]:
        spire(a,490,z,k,2,6)
    for z in (219,265,291):
        for x in range(405,480,14):
            a.line(SHORE,[(x,z),(x+2,z-1),(x+4,z)])


def print_chart():
    a=engraving()
    gild_map(a)
    full=a.im
    low=full.resize((256,256),Image.Resampling.BOX)
    return full,low

def pill(a,x,y,w,h,c=GREEN):
    cut(a,x,y,x+w-1,y+h-1,5,GOLD,PEN)
    cut(a,x+1,y+1,x+w-2,y+h-2,5,c,HONEY)
    a.box(x+6,y+1,x+10,y+1,WHITE)
    a.box(x+w-15,y+h-2,x+w-8,y+h-2,RUSSET)


def hinge(a,x,y):
    for j,c in enumerate((RIND,EMBER,BRASS,HONEY,IVORY,GOLD,BRASS,RUSSET)):
        a.box(x-4+j,y,x-4+j,y+22,c)
    for v in (y,y+21):
        a.box(x-6,v-1,x+5,v+1,HONEY,CHIP)
        a.box(x-3,v,x,v,WHITE)


def compass(a,x,y):
    a.oval(x,y,10,10,NIGHT,BRASS)
    a.oval(x,y,7,7,BLACK,VIRID)
    for sign in (1,-1):
        a.panel(HONEY,[(x+sign*9,y),(x,y-2),(x,y+2)],RUSSET)
        a.panel(CORAL if sign<0 else CLOUD,[(x,y+sign*10),(x-3,y),(x+3,y)],PEN)
        a.line(WHITE,[(x,y+sign*8),(x-2,y)])
    a.oval(x,y,1,1,WHITE)


def frame():
    a=Print(528,304,1928)
    gilt(a,0,0,527,303,15,BLACK)
    gilt(a,5,5,283,298,13,PINE)
    gilt(a,283,5,522,298,13,PINE)
    for y in range(17,288,4):
        for x in range(298+(y%8),509,8):
            a.dot(x,y,'#0d3b36')
            a.dot(x+1,y+1,'#0d3b36')
    # A bound copper plate. The map is printed separately so it can move.
    a.box(11,12,272,275,CHIP,GOLD)
    a.box(12,13,271,274,HONEY,RUSSET)
    a.box(13,14,270,273,BLACK)
    a.box(14,16,269,271,TIDE)
    a.box(273,19,274,268,HONEY)
    for y in range(29,269,32):
        gem(a,274,y,3)
    for x in (25,260):
        gem(a,x,9,5)
    for x,y,s,t in ((14,16,1,1),(269,16,-1,1),(14,271,1,-1),(269,271,-1,-1)):
        a.line(IVORY,[(x+7*s,y-t*3),(x-s,y-t*3),(x-3*s,y),(x-3*s,y+7*t)],2)
        gem(a,x-s,y-t,4)
    compass(a,27,286)
    # The hinged spine
    a.box(279,9,287,294,BARK,PEN)
    for y in (15,42,125,152,238,265):
        hinge(a,284,y)
    for y in (95,206):
        gem(a,283,y,6)
    # The selected ticket and a pair of stars.
    for r,c in ((31,CHIP),(30,BRASS),(29,BLACK)):
        a.oval(325,45,r,r,c)
    a.line(VIRID,[(357,28),(493,28)])
    a.line(VIRID,[(357,54),(505,54)])
    for x in (357,485):
        gem(a,x,28,3)
    for x in (356,503):
        a.glitter(x,54,2,GOLD)
    # The note and its little punched corners.
    for i,c in enumerate((PEN,BRASS,IVORY,PIER,'#fff0cf')):
        cut(a,291+i,77+i,514-i,193-i,8-i,c)
    for i in range(82):
        u=a.r.randint(298,507)
        v=a.r.randint(82,185)
        a.dot(u,v,'#fce6c1')
    for x in (304,501):
        gem(a,x,90,4)
    for x in range(309,496,4):
        a.box(x,101,x+1,101,'#deae71')
    # Two rows of eight. Keep the click centres in ChartMedals.
    for j in range(16):
        x,y,r=305+28*(j%8),213+36*(j//8),13
        for k,c in enumerate((VIRID,PEN,CHIP,BLACK)):
            a.oval(x,y,r-k,r-k,c)
    a.box(304,268,501,268,VIRID)
    for x in (301,504):
        gem(a,x,268,4)
    return a.im


def hardware():
    a=Print(256,128)
    for k in range(2):
        for x,w,c in [(0,64,SEA),(65,81,GREEN),(147,22,NIGHT),(170,48,VIRID)]:
            pill(a,x,20*k,w,19,c if not k else ROSE)
        for i in range(4):
            x=18+i*37
            y=60+k*38
            if i==0:
                for radius,value in [(18,CHIP),(17,WHITE if k else HONEY),(16,CORAL if k else GOLD)]:
                    a.oval(x,y,radius,radius,None,value)
                for s in (-1,1):
                    a.dot(x+s*17,y,WHITE)
                    a.dot(x,y+s*17,WHITE)
            elif i==1:
                # Quill point for the active stop
                a.panel(PEN,[(x-6,y-3),(x+6,y-3),(x,y+7)])
                a.oval(x,y-5,7,7,VERMILION,PEN)
                a.oval(x,y-5,6,6,ROSE,IVORY if k else GOLD)
                a.oval(x,y-5,3,3,HONEY if k else WHITE,PEN)
                a.dot(x-3,y-8,WHITE)
                a.dot(x,y+3,CORAL)
            elif i==2:
                a.panel(NIGHT,[(x,y-4),(x+4,y),(x,y+4),(x-4,y)])
                a.oval(x,y,2,2,GLOW if k else HONEY,BLACK)
                a.dot(x,y,WHITE)
            else:
                # Player, pointed north before rotation
                a.panel(WHITE,[(x-6,y+6),(x,y-8),(x+6,y+6),(x,y+4)],PEN)
                a.panel(SKY,[(x-4,y+4),(x,y-5),(x+4,y+4),(x,y+2)],SEA)
                a.line(WHITE,[(x,y-3),(x,y)])
    return a.im


def write(g):
    from mariners import tray
    from first_post import stamps
    from street_bills import signs
    from wild_portraits import album
    root=g.ASSETS/'textures/gui'
    root.mkdir(parents=True,exist_ok=True)
    full,small=print_chart()
    for name,img in [('city_detail',full),('city_plan',small),('city_medals',tray()),
                     ('city_postmarks',stamps()),('city_pennants',signs()),
                     ('city_wild',album()),('city_case',frame()),('city_pins',hardware())]:
        img.save(root/(name+'.png'))
