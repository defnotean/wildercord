"""The Returning Gardens. A paper herbarium and tiny canal scene.
Draw directly on the atlas grid. Shares only the register's drawing
primitives. There are no inputs from a reference image or screenshot.
"""
from math import sin, cos, pi, hypot
from lantern_register import Print, cut, gem

INK = '#180e28'
COFFEE = '#4a1722'
CHESTNUT = '#833124'
SIENNA = '#b44d19'
BRONZE = '#e68420'
GOLD = '#ffbe32'
SUN = '#ffdf71'
BONE = '#fff4bd'
SNOW = '#fffff5'
CLAY = '#d28b51'
PAPER = '#ffedbc'
PINK = '#ff6f9e'
PLUM = '#6c1452'
RUBY = '#ad0c3b'
FIRE = '#ff391d'
WOOD = '#732734'
NIGHT = '#041723'
SEA = '#00212c'
EMERALD = '#004343'
MOSS = '#067457'
GREEN = '#48b236'
LIME = '#c3ef51'
MINT = '#91ffe3'
WHITE = '#ebffff'
SKY = '#39d9f3'
BLUE = '#2265db'
DENIM = '#302291'
PURPLE = '#7e2dcc'
SHELL = '#bf76ff'
LAVENDER = '#f5cbfb'


def bow(a, color, p, q, r, width=1):
    """Quadratic stroke, joining once-rounded pixels."""
    path = []
    for k in range(17):
        t = k / 16
        path.append(tuple(p[j]*(1-t)**2 + 2*q[j]*(1-t)*t + r[j]*t*t for j in range(2)))
    a.line(color, path, width)


def blade(a, x, y, u, v, width, colors, notch=0, side=0):
    """Two sides of a fold taper to a single point."""
    ink, dark, light, vein = colors
    dx, dy = u-x, v-y
    l = max(.01, hypot(dx, dy))
    def pt(d, w):
        offset = width*w + side*4*d*(1-d)
        return x+dx*d+offset*dy/l, y+dy*d-offset*dx/l
    tip = pt(1-notch, 0)
    leaf = [pt(.02,0), pt(.24,.74), pt(.58,1), pt(.9,.42), pt(1,notch),
            tip, pt(1,-notch), pt(.8,-.81), pt(.51,-1), pt(.14,-.42)]
    a.panel(dark, leaf, ink)
    a.panel(light, [pt(.13,0), pt(.29,.54), pt(.59,.81), pt(.88,.30), tip, pt(.51,.06)])
    a.line(vein, [pt(.024,0), pt(.58,.04), pt(.97-notch,.05)])
    if width > 3:
        a.line(vein, [pt(.51,.71), pt(.734,.539)])


FOLIAGE = (NIGHT, '#096740', '#70bb33', LIME)
TENDER = (NIGHT, '#28934d', '#8bda5d', '#e6ff88')
COIL = (COFFEE, SIENNA, GOLD, BONE)
LILAC = (PLUM, PURPLE, SHELL, LAVENDER)
CORNFLOWER = ('#190c57', '#2f37d8', '#49b6ff', WHITE)
MIRROR = ('#042344', '#007879', '#19e6be', WHITE)
MARIGOLD = (CHESTNUT, '#f76b09', GOLD, '#ffef73')


def stalk(a, p, mid, q):
    bow(a, NIGHT, p, mid, q, 3)
    bow(a, GREEN, p, mid, q, 2)
    bow(a, LIME, p, mid, q)


def star(a, x, y, n, r, w, palette, phase=0):
    for i in range(n):
        t = 2*pi*i/n+phase
        blade(a, x, y, x+cos(t)*r, y+sin(t)*r, w, palette, side=1)


def anther(a, x, y, size):
    a.oval(x, y, size, size, SIENNA, COFFEE)
    for i in range(0, size*8, 3):
        t = i*pi/4
        r = size * (.5 if i % 2 else .82)
        a.dot(x+cos(t)*r, y+sin(t)*r, GOLD if i%5 else BONE)
    a.dot(x-1, y-1, BONE)


def grapes(a, x, y, n):
    a.line(MOSS, [(x,y-2),(x,y+n*3)])
    for k in range(n+1):
        s = -1 if k%2 else 1
        w = 4 if k+1<n else 3 if k<n else 1
        u, v = x+s*w*.5, y+k*3
        a.oval(u, v, w, 3, PURPLE, PLUM)
        a.oval(u-1, v-1, w-1, 2, SHELL)
        a.box(u-1, v-2, u, v-2, LAVENDER)


def lilac(a, x, y):
    stalk(a, (x-32,y+8), (x-8,y-28), (x+31,y-6))
    for s in (-1,1):
        blade(a, x-7, y-10, x+31*s, y-19, 5, FOLIAGE, side=2)
        blade(a, x+17*s, y-11, x+34*s, y, 4, TENDER, side=3)
        blade(a, x+20*s, y-10, x+30*s, y+11, 4, FOLIAGE)
    for i,n in enumerate((3,5,8,6,3)):
        u, v = x+(i-2)*8, y-9+abs(i-2)*2
        grapes(a, u, v, n)
    for i in range(5):
        blade(a, x,y-9,x-14+i*7,y-19+(i%2)*5,2,FOLIAGE)


def daisy(a, x, y):
    for s in (-1,1):
        blade(a, x, y+20, x+35*s, y+3, 6, FOLIAGE, side=4)
        blade(a, x+11*s, y+13, x+26*s, y-10, 4, TENDER)
    star(a, x, y-2, 13, 19, 3.66, MARIGOLD)
    star(a, x, y-2, 13, 14, 2.8, MARIGOLD, pi/13)
    anther(a, x, y-2, 8)
    a.oval(x,y-2,4,4,COFFEE)
    for i in range(11):
        a.dot(x+1+3*cos(i*2.39),y-2+3*sin(i*2.39),BRONZE)


def rose(a, x, y):
    for s in (-1,1):
        blade(a,x+1,y+19,x+s*24,y+8,5,FOLIAGE)
        blade(a,x+16*s,y+16,x+34*s,y-4,5,TENDER,side=4)
        stalk(a,(x+8*s,y+18),(x+28*s,y+10),(x+26*s,y-9))
        a.oval(x+26*s,y-10,3,5,RUBY,PLUM)
        a.oval(x+26*s-1,y-11,2,3,FIRE)
        a.dot(x+26*s,y-13,PINK)
    a.oval(x, y-1, 19, 16, RUBY, PLUM)
    for l, n in enumerate((6,5,4,3)):
        for i in range(n):
            k=pi*2*i/n+l*1.3
            r=21-l*4
            def pt(angle, dist):
                return x+r*dist*cos(k+angle), y-2+r*.82*dist*sin(k+angle)
            a.panel([RUBY, '#fe1145', '#c0154a', FIRE][l],
                    [pt(-.77,.36),pt(-.56,.81),pt(-.31,1),pt(.17,.91),pt(.43,.97),
                     pt(.65,.804),pt(.76,.50),pt(.43,.31),pt(-.316,.61)],PLUM)
            a.line(PINK,[pt(-.51,.8),pt(-.28,.937),pt(.13,.86),pt(.33,.92)],2)
            a.line('#ffe29e',[pt(-.39,.925),pt(-.162,.919)])
    a.oval(x,y-2,3,2,PLUM)
    a.line(SUN,[(x-3,y-2),(x-1,y-4),(x+3,y-4),(x+1,y-2)])


def gemleaf(a, x, y):
    for s in (-1,1):
        for dx,dy in ((33,2),(28,-7),(16,-13)):
            blade(a,x,y+19,x+s*dx,y+dy,6,FOLIAGE)
    for i in range(3):
        for k in range(8):
            angle=k*pi/4+i*.45
            r=26-i*6
            blade(a,x,y+5-i*2,x+r*cos(angle),y-i*2-5+r*.63*sin(angle),6-i*1.25,MIRROR)
    gem(a,x,y-3,5,MOSS,MINT)

def aster(a,x,y):
    for s in (-1,1):
        for r,q in ((34,-6),(26,1),(33,11)):
            blade(a,x,y+19,x+r*s,y+q,3.41,FOLIAGE,side=s*5)
    star(a,x,y-1,5,21,6.1,LILAC,.28)
    star(a,x,y-1,5,17.4,4.41,(DENIM,'#8c42f5','#ec96fe',SNOW),.871)
    for i in range(9):
        k=2.398*i
        u,v=x+8*cos(k),y+5*sin(k)-4
        a.line(BONE,[(x,y),(u,v)])
        a.oval(u,v,1,1,GOLD)
    anther(a,x,y,3)


def fan(a,x,y):
    for s in (-1,1):
        blade(a,x,y+21,x+s*28,y+10,5,FOLIAGE)
        blade(a,x+s*17,y+16,x+s*32,y-6,4,TENDER,side=-4)
        bow(a,LIME,(x+s*8,y+19),(x+s*37,y+14),(x+s*37,y),1)
        star(a,x+s*36,y,5,6,2,CORNFLOWER)
    for i in range(-5,6):
        angle=i*.22
        r=37-abs(i)*1.4
        blade(a,x,y+17,x+r*sin(angle),y+17-r*cos(angle),4.46,CORNFLOWER,.07,side=-2)
    for i in range(-5,6):
        t=i*.24
        a.line(GOLD,[(x,y+17),(x+13*sin(t),y+18-13*cos(t))],2)
        a.dot(x+14*sin(t),y+18-14*cos(t),BONE)
    a.oval(x,y+17,4,2,SIENNA,GOLD)


def bells(a,x,y):
    for s in (-1,1):
        blade(a,x-7*s,y+18,x+s*31,y-10,5,FOLIAGE,side=s*4)
        blade(a,x-s*13,y+17,x+s*33,y+11,4,TENDER,side=s*4)
    for i,(u,v) in enumerate(((-22,0),(-6,6),(11,-4),(24,2))):
        u+=x
        v+=y
        stalk(a,(x-17,y+17),(x-7,y-34-i),(u,v-7))
        a.oval(u,v+10,2,3,BRONZE,INK)
        a.oval(u,v+9,1,2,SUN)
        a.panel(BLUE,[(u-9,v+6),(u-6,v+1),(u-5,v-4),(u,v-7),(u+5,v-4),
            (u+6,v+2),(u+9,v+7),(u+6,v+6),(u+4,v+8),(u+1,v+6),
            (u-3,v+9),(u-6,v+6)],DENIM)
        for j in range(-5,6,4):
            blade(a,u,v-6,u+j,v+6-j%2,2.66,(BLUE,SKY,'#94f3ff',WHITE))
        a.line(MINT,[(u-7,v+5),(u-3,v+7),(u,v+5),(u+4,v+6),(u+7,v+5)])


def mint(a,x,y):
    stalk(a,(x-1,y+22),(x-5,y+8),(x+4,y-11))
    for s in (1,-1):
        for j in range(3):
            u,v=x+s*(27+j*2.4),y+12-j*9
            blade(a,x-1,y+18-j*7,u,v,6,FOLIAGE if j%2 else TENDER,side=2*s)
            for i in range(1,6):
                q=x+(u-x)*i/7
                r=v+(y+18-j*7-v)*(1-i/7)
                a.line(LIME,[(q,r),(q+s*4,r-3)])
        stalk(a,(x,y+8),(x+8*s,y-12),(x+19*s,y-15))
    for i,(u,v) in enumerate(((19,-14),(-19,-13),(2,-7),(7,-17),(-5,-15))):
        u+=x
        v+=y
        star(a,u,v,5,6,2.22,(MOSS,'#87d9aa',BONE,SNOW),.89*i)
        a.oval(u,v,1,1,GOLD)


FLOWERS=(lilac,daisy,rose,gemleaf,aster,fan,bells,mint)


def corner(a,x,y,s,v):
    def pt(dx,dy):
        return x+dx*s,y+dy*v
    for t in (.18,.51,.83,1.28):
        blade(a,*pt(1,1),*pt(15*cos(t),15*sin(t)),1.97,COIL)
    for (xx,yy) in ((0,18),(18,0)):
        a.oval(*pt(xx,yy),1,1,GOLD)
    a.line(BONE,[pt(1,6),pt(1,1),pt(7,1)])
    a.dot(x,y,GOLD)


def board(a):
    # Emerald leather, fan corners, stepped brass hinges, cream fore-edge.
    for i,c in enumerate((INK,'#00383f','#16957e',INK,'#005049','#0e7261',EMERALD)):
        cut(a,3+i,1+i,488-i,237-i,9,c)
    for s in (-1,1):
        for x,y in ((240+s*96,4),(240+s*130,234)):
            a.box(x-6,y-1,x+7,y+1,COFFEE)
            a.box(x-6,y,x+5,y,GOLD)
            a.box(x-5,y,x-2,y,SUN)
        for y in (63,162):
            x=7 if s<0 else 484
            cut(a,x-7,y-8,x+7,y+8,3,COFFEE)
            a.box(x-5,y-6,x+5,y+6,SIENNA,BRONZE)
            for i,c in enumerate((GOLD,BONE,BRONZE,SIENNA,COFFEE)):
                a.box(x-4,y-2+i,x+4,y-2+i,c)
            for i in (-1,1):
                a.dot(x,y+5*i,BONE)
    for i,c in enumerate((INK,BRONZE,CHESTNUT,SIENNA,GOLD,COFFEE,CLAY,SUN,SIENNA)):
        cut(a,11+i//2,6+i//2,480-i//2,234-i,7,c)
    for j in range(2):
        x,r=(15,241) if j==0 else (251,476)
        for k,c in enumerate((COFFEE,BRONZE,SUN,SIENNA,GOLD,PAPER if j else SEA)):
            cut(a,x+k,5+k,r-k,227-k,6,c)
        for i in range(720):
            u=a.r.randrange(x+8,r-7)
            v=a.r.randrange(12,221)
            a.dot(u,v,a.r.choice(('#ffe5ab','#fdebbd','#fff2c8') if j else ('#022633','#062433','#003538')))
        for u in (x+4,r-4):
            a.box(u,15,u,217,CLAY if j else BRONZE)
            for v in (16,216):
                a.oval(u,v,1,1,GOLD)
        for v in (13,220):
            a.box(x+13,v,r-13,v,'#edb769' if j else SIENNA)
            for u in range(x+15,r-17,13):
                a.box(u,v,u+4,v,GOLD)
    # Copper bands across a ridged leather spine.
    a.panel('#c61739',[(237,215),(253,215),(253,245),(245,240),(237,245)],INK)
    for x in (239,251):
        a.box(x,223,x,242,BRONZE)
    cut(a,231,1,260,232,6,INK)
    for x,c in enumerate((COFFEE,BRONZE,COFFEE,CHESTNUT,SIENNA,WOOD,COFFEE,CHESTNUT,WOOD,COFFEE,INK,COFFEE,INK,COFFEE)):
        a.box(232+x,6,232+x,227,c)
        a.box(259-x,6,259-x,227,c)
    for y in (4,18,109,207,224):
        for j,c in enumerate((COFFEE,GOLD,SIENNA,BRONZE,SIENNA,COFFEE)):
            bow(a,c,(232,y+2+j),(246,y-2+j),(259,y+2+j))
        a.box(238,y+1,242,y+1,BONE)
    for y in (27,169):
        bow(a,LIME,(244,y-4),(265,y+17),(237,y+27),2)
        bow(a,GREEN,(238,y+27),(236,y+33),(253,min(222,y+51)),2)
        for k in (-1,1):
            blade(a,249,y+15,245+k*12,y+5,3,TENDER)
        for i in range(2):
            u,v=(241+9*i,y+12+i*14)
            star(a,u,v,5,8,3.36,CORNFLOWER,.21*i)
            a.oval(u,v,1,2,BONE)
    # A working pair of shears.
    for s in (-1,1):
        x=246+s*7
        a.oval(x,91,7,13,GOLD,INK)
        a.oval(x,91,5,11,BRONZE,BONE)
        a.oval(x,91,4,9,COFFEE,SIENNA)
        a.line(GOLD,[(x,101),(246,115)],3)
        blade(a,246,113,246-6*s,156,2.6,COIL,side=s)
    gem(a,246,115,5,SIENNA,BONE)


def orchard(a):
    for i in range(5):
        v=14+i*51
        for s in (-1,1):
            bow(a,SIENNA,(125,v+6),(119+s*13,v-6),(125+s*92,v+3),2)
            bow(a,GOLD,(125,v+6),(125+s*12,v-6),(125+s*92,v+3))
            for sign in (-1,1):
                if (i==0 and sign<0) or (i==4 and sign>0):
                    continue
                blade(a,125,v,125+s*12,v+10*sign,2,COIL)
                blade(a,125+s*88,v+2*sign,125+s*83,v+13*sign,1.86,COIL)
        if i!=4:
            a.box(124,v+3,126,v+50,SIENNA)
            a.box(125,v+3,125,v+50,SUN)
            for u,k in ((125,-1),(125,1),(24,1),(227,-1)):
                for h in (-1,1):
                    bow(a,BRONZE,(u,v+13),(u+k*14,v+24),(u,v+40))
                    blade(a,u+k*6,v+26,u+k*9,v+26+h*8,1.6,COIL)
        gem(a,125,v+1,4,MOSS,SUN)
    for x,s in ((22,1),(229,-1)):
        for y,k in ((14,1),(219,-1)):
            corner(a,x,y,s,k)
    for i,fn in enumerate(FLOWERS):
        fn(a,75+(i%2)*100,41+(i//2)*51)

def waterfront(a):
    # Last light on the masonry of the First Bridge.
    a.band(0,44,('#6020ac','#c54299','#ed5876','#ff8569','#ffab46',
                 '#ffcd57','#ffdc65','#ff8b46','#ed503d'))
    for _ in range(34):
        x,y=a.r.randint(32,145),a.r.randint(9,36)
        a.box(x,y,x+a.r.randint(2,21),y,a.r.choice(('#ffebb5','#fd7770','#ffd767')))
    a.sun(103,24,7)
    for y,color in ((26,SNOW),(28,'#ffd042'),(31,'#ff9c38')):
        a.box(91,y,117,y,color)
    for x in range(57,141,3):
        y=39-int(abs(x-100)*.216)-a.r.randint(0,7)
        a.box(x,y,x+3,46,'#aa3964')
        a.box(x,y,x,42,'#fc7043')
        a.dot(x+2,y+2,SUN)
    # A lead roof, bell tower, observatory and steep storefronts in perspective.
    for x,y,r in ((66,25,9),(125,28,6)):
        a.oval(x,y+3,r,r,'#064575',INK)
        bow(a,SKY,(x-r+1,y+4),(x-1,y-10),(x+r-1,y+4))
        for k in (-1,0,1):
            a.line('#29a7b9',[(x,y-r+4),(x+k*3,y-1),(x+k*4,y+4)])
        a.box(x,y-r-2,x,y+3-r,INK)
        a.dot(x,y-r-2,SUN)
        a.box(x-r,y+4,x+r,44,'#424071',GOLD)
        for u in range(x-r+2,x+r,4):
            a.box(u,y+5,u+1,y+10,INK)
            a.box(u+1,y+5,u+1,y+8,BRONZE)
    for x,y,r in ((56,6,3),(77,14,2),(132,11,3),(144,7,2)):
        a.box(x-r,y+10,x+r,43,'#432f61',INK)
        a.panel('#065079',[(x-r-2,y+11),(x,y+2),(x+r+2,y+11)],INK)
        a.line(SKY,[(x,y+2),(x+2,y+10)])
        a.box(x,y,x,y+2,BRONZE)
        a.box(x-1,y+12,x,y+15,SUN)
        a.box(x+r-1,y+12,x+r-1,39,BRONZE)
        a.box(x-r,y+17,x+r,y+17,INK)
    a.band(44,79,('#285096','#007e9d','#39acbb','#145284','#092953','#113882'))
    for i in range(380):
        x,y=a.r.randrange(199),a.r.randrange(44,78)
        distance=abs(x-100)+a.r.randint(-7,7)
        palette=(BONE,GOLD,'#fa8f32','#ff896f',SUN,WHITE) if distance<11 else (
            SKY,'#094070','#56ebdf','#004067','#aca5db','#008095')
        a.box(x,y,x+1+a.r.randrange(2+int((y-41)*.23)),y,a.r.choice(palette))
    # Two climbing streets.
    for s in (-1,1):
        for j in range(7):
            x=100+s*(23+j*5+j*j*1.12)
            w=6+j*2
            y=35-j*2.5+a.r.randrange(-3,3)
            b=44+1.99*j
            wall=a.r.choice(('#f5ab67','#ec7957','#ffd496'))
            cut(a,x-w,y,x+w,b,1,wall,INK)
            a.box(x-w+1,y+2,x+w-1,y+3,COFFEE)
            a.panel('#00405c',[(x-w-2,y+1),(x-w*.32,y-5),(x+w*.45,y-6),(x+w+2,y+1)],NIGHT)
            a.line('#319eaf',[(x-w,y),(x-w*.32,y-5),(x+w*.45,y-6)])
            a.line('#ffddac',[(x-w-1,y+1),(x+w+1,y+1)])
            for u in range(round(x-w+2),round(x+w),4):
                a.oval(u,y+5,1,2,INK)
                a.box(u,y+5,u,y+7,BRONZE)
                if j>=2:
                    a.box(u,y+10,u+1,b-1,'#352042')
                    a.dot(u,y+10,SUN)
                if j>=3:
                    a.dot(u+2,y+8,PINK)
                    a.dot(u+1,y+9,GREEN)
            a.box(x-w,b,x+w,b+1,'#173960')
            a.box(x-w,b,x+w,b,'#ffb568')
            a.line(GOLD,[(x-w/2,b+2),(x+w/2,b+2)])
            if j==4:
                a.panel('#027180',[(x-3,y+2),(x+2,y+2),(x+2,y+14),(x,y+17),(x-3,y+14)],GOLD)
                a.glitter(x,y+9,1,SUN)
        # The stone landing.
        a.panel('#ffda88',[(100+24*s,44),(100+65*s,54),(100+65*s,58)])
        a.line(INK,[(100+24*s,44),(100+65*s,58)])
    # Arch, balusters, bridge rails.
    for x in range(70,131):
        d=abs(x-100)
        y=36+int(.0075*d*d)
        b=44 if d>=17 else 46-round((1-(d/17)**2)**.5*6)
        a.box(x,y,x,b,'#3d2140')
        if x%3==0:
            a.box(x,y-1,x,y+2,INK)
        if b>y+2:
            a.box(x,y+2,x,b-1,CLAY if x%5 else BRONZE)
        a.dot(x,y+1,BONE)
        a.dot(x,y-1,'#8a4652')
    for x in (78,120):
        a.box(x-1,38,x+1,45,COFFEE)
        a.box(x,37,x,44,GOLD)
        a.dot(x,36,WHITE)
    a.band(73,82,('#e5804d','#ffe6a1','#ffc273','#b55052','#f7a05c','#ffc280'))
    for x in range(16,184,14):
        a.line(CHESTNUT,[(x,73),(x+(x-100)*.28,82)])
    for y in (73,77,81):
        a.box(11,y,189,y,COFFEE)
    for x in (40,159):
        a.box(x-2,58,x+2,73,CLAY,INK)
        a.box(x,60,x+1,71,BONE)
        a.box(x-3,57,x+3,60,GOLD,COFFEE)
        a.oval(x,56,3,3,GOLD,COFFEE)
        a.dot(x-1,55,WHITE)

def pergola(a):
    a.box(0,0,199,7,COFFEE,INK)
    for i,c in enumerate((GOLD,BRONZE,CHESTNUT,INK)):
        a.box(5,i+6,194,i+6,c)
    for s in (-1,1):
        x=99+75*s
        bow(a,INK,(x,34),(x,11),(x-27*s,8),7)
        bow(a,WOOD,(x,33),(x,11),(x-27*s,8),4)
        bow(a,GOLD,(x,33),(x,11),(x-27*s,8))
        a.box(x-4,8,x+4,80,WOOD,INK)
        a.box(x-3,10,x-2,77,BRONZE)
        a.box(x+2,10,x+2,77,CHESTNUT)
        for j in range(5):
            v=7+j*12
            bow(a,INK,(x-6,v),(x-3,v+6),(x+5,v+10),5)
            bow(a,CHESTNUT,(x-6,v),(x-3,v+6),(x+5,v+10),3)
            bow(a,BRONZE,(x-6,v-1),(x-3,v+5),(x+5,v+9))
        for j,c in enumerate((COFFEE,BRONZE,GOLD)):
            cut(a,x-7+j,66+j,x+7-j,79-j,2,c)
        a.box(x-4,69,x+4,78,CLAY,BONE)
        # Swagging ivy and violet pendant blooms.
        for i in range(23):
            u=99+s*i*4.3
            v=3+round(2*sin(i*.6+s))
            if i>18:
                v+=(i-18)*1.3
            blade(a,u,v,u+s*7,v+4,3,FOLIAGE)
            if i%3==1:
                for j in range(a.r.randrange(4,8)):
                    r=(1.15-j*.081)*3
                    h=v+2+j*2.2
                    a.oval(u-j%2,h,r,2,PLUM)
                    a.oval(u+j%2-1,h,r-1,2,SHELL)
                    a.dot(u+j%2,h-1,LAVENDER)
        for j in (0,1):
            u=x+(12 if j else -15)*s
            v=25-3*j
            a.line(COFFEE,[(u,8),(u,v)])
            a.oval(u,v-5,2,2,GOLD,INK)
            cut(a,u-5,v-3,u+5,v+12,2,SIENNA,INK)
            a.box(u-3,v-1,u+3,v+10,GOLD,BRONZE)
            a.oval(u,v+4,2,5,BONE)
            a.panel(CHESTNUT,[(u-7,v),(u,v-5),(u+7,v)],INK)
            a.box(u-5,v,u+5,v,SUN)
            a.box(u-5,v+10,u+5,v+11,BRONZE,INK)
            a.line(GOLD,[(u,v+12),(u,v+14)],2)
        # Foreground climbing roses.
        for i in range(24):
            u=99+s*a.r.randint(66,99)
            v=a.r.randrange(60,83)+int(abs(u-x)*.42)
            blade(a,u,84,u+s*4,v-11,4.9,FOLIAGE)
            if i%2==0 or i>16:
                star(a,u,v,5,4.34,2.43,(PLUM,'#da285a',PINK,'#fff4df') if i%3 else (SIENNA,BRONZE,BONE,WHITE),i)
                a.dot(u,v,SUN)


def kneel(a,s):
    x=99+33*s
    def p(dx,dy):
        return x-s*dx,dy
    def fill(c,points,k=INK):
        a.panel(c,[p(*pt) for pt in points],k)
    a.oval(x,78,14,2,'#691f4b')
    a.oval(*p(-8,75),6,2,COFFEE,INK)
    fill(MOSS,[(-10,70),(-7,62),(4,64),(9,69),(11,76),(6,77),(-8,76)])
    fill(EMERALD,[(-10,73),(-6,66),(-1,73),(5,76),(-9,76)],None)
    a.line(GREEN,[p(-3,67),p(4,70),p(8,75)])
    fill(BONE,[(-8,65),(-7,60),(-2,54),(2,55),(5,61),(2,66)])
    a.line(BRONZE,[p(-8,65),p(2,65)])
    fill(CLAY,[(-2,52),(-4,49),(2,46),(7,50),(5,55),(1,56)])
    a.dot(*p(4,53),INK)
    a.oval(*p(-1,49),6,4,COFFEE,INK)
    if s<0:
        a.oval(*p(0,47),6,4,GOLD,COFFEE)
        fill(BRONZE,[(-10,47),(-4,45),(4,45),(11,51),(5,51),(-6,49)])
        a.line(SUN,[p(-8,47),p(1,47),p(10,50)])
    else:
        a.oval(*p(-6,45),3,4,CHESTNUT,INK)
        bow(a,SIENNA,p(-6,51),p(-1,44),p(5,50))
        a.dot(*p(-5,46),SUN)
        a.dot(*p(-4,47),PINK)
    # Two different grips on the spouts.
    delta=2 if s>0 else 0
    def arm(end,h):
        a.line(COFFEE,[p(1,58),p(3,65),p(end,h)],4)
        a.line(CLAY,[p(1,58),p(3,65),p(end,h)],2)
    arm(11,59+delta)
    a.oval(*p(12,63+delta),4,4,BRONZE,INK)
    a.oval(*p(12,63+delta),2,2,'#0d807f')
    fill(BRONZE,[(12,65+delta),(21,62+delta),(23,63+delta),(14,68+delta)])
    fill(GOLD,[(8,66+delta),(11,60+delta),(18,63+delta),(15,70+delta)])
    a.line(BONE,[p(12,62+delta),p(10,66+delta)])
    a.oval(*p(14,62+delta),3,1,SIENNA,COFFEE)
    arm(10,66+delta)
    fill(PAPER,[(-1,55),(3,57),(4,62),(-1,65),(-3,60)])
    a.line(WHITE,[p(-1,57),p(1,61)])
    for i,c in enumerate(('#0b4998',SKY,WHITE)):
        bow(a,c,p(22,63+delta+i),p(26,62+delta+i),p(30-i,75))


def canal():
    a=Print(200,83,121)
    waterfront(a)
    pergola(a)
    kneel(a,-1)
    kneel(a,1)
    bow(a,INK,(99,79),(100,57),(98,49),2)
    for i in range(5):
        s=1-i%2*2
        blade(a,99,68-i*4,100+s*(10-i),60-i*4,3,TENDER)
    cut(a,86,74,113,85,3,BRONZE,COFFEE)
    a.box(90,75,109,80,SIENNA,GOLD)
    for i in (-1,1):
        blade(a,99,81,99+i*8,77,2,COIL)
    a.box(88,73,111,74,GOLD)
    gem(a,99,79,3,MOSS,LIME)
    return a


def spread(a):
    board(a)
    orchard(a)
    a.im.alpha_composite(canal().im,(266,16))
    for j,c in enumerate((COFFEE,GOLD,SIENNA)):
        a.box(264+j,14+j,467-j,100-j,None,c)
    for x,s in ((264,1),(467,-1)):
        for y,t in ((14,1),(100,-1)):
            corner(a,x,y,s,t)
    for u in (274,458):
        gem(a,u,110,4,MOSS,GOLD)
    a.box(274,117,458,117,CLAY)
    a.box(274,119,458,119,'#f2c477')
    gem(a,366,118,4,SIENNA,BONE)

def crest(a,x,y,k):
    edge,inner=((SUN,MINT),(BRONZE,SUN))[k]
    for s in (-1,1):
        for t in (-1,1):
            u,v=x+s*45,y+t*21
            a.line(inner,[(u-s*30,v),(u-5*s,v),(u,v-5*t),(u,v-t*14)],2 if not k else 1)
            a.line(edge,[(u-s*38,v+t),(u-4*s,v+t),(u+s,v-4*t),(u+s,v-t*14)])
            a.dot(u-s*30,v+t,WHITE)
            a.oval(u-3*s,v-3*t,2,2,inner,INK)
            if not k:
                blade(a,u-1*s,v-1*t,u-s*13,v-6*t,2.44,MIRROR)
                blade(a,u-1*s,v-1*t,u-s*5,v-13*t,2.44,MIRROR)
                a.glitter(u-3*s,v-3*t,1,WHITE)


def chip(a,x,y,k):
    cut(a,x,y,x+62,y+17,6,COFFEE)
    cut(a,x+1,y+1,x+61,y+16,5,GOLD if k==1 else BRONZE)
    cut(a,x+2,y+2,x+60,y+15,4,(EMERALD,MOSS,'#673942')[k],INK)
    a.box(x+9,y+2,x+53,y+2,(MOSS,GREEN,CLAY)[k])
    for u,s in ((x+4,1),(x+58,-1)):
        gem(a,u,y+8,4,SIENNA if k==2 else RUBY,SUN)
        a.dot(u+s,y+7,BONE)


def bead(a,x,y,k):
    a.oval(x,y,7,7,NIGHT,BRONZE)
    if k==0:
        a.box(x-3,y-1,x+4,y,BRONZE)
        for i in (-3,3):
            a.line(SUN,[(x+i,y-3),(x+i,y+2)])
    elif k==1:
        blade(a,x-4,y+4,x+3,y-5,3,COIL)
    elif k==2:
        a.oval(x,y+1,4,4,BLUE,MINT)
        a.panel(SKY,[(x-3,y),(x,y-5),(x+3,y)])
        a.line(WHITE,[(x-1,y-1),(x-2,y+1)])
    elif k==3:
        for s in (-1,1):
            blade(a,x,y+2,x+5*s,y-4,2,TENDER)
        a.box(x,y+1,x,y+4,LIME)
    else:
        star(a,x,y,5,6,2.3,MARIGOLD,-pi/2)
        a.oval(x,y,2,2,SIENNA,COFFEE)
        a.dot(x,y,BONE)


def paint():
    a=Print(512,352,71)
    spread(a)
    for i in range(2):
        crest(a,48+i*98,274,i)
    for i in range(3):
        chip(a,i*64,303,i)
    for i in range(5):
        bead(a,i*16+7,332,i)
    for k in range(3):
        x,y=89+k*22,332
        for s in (-1,1):
            blade(a,x,y,x+s*(9-k*3),y-6-k,3.6,MARIGOLD)
            blade(a,x,y,x+s*(6-k*2),y+5,2.67,CORNFLOWER)
            a.line(GOLD,[(x,y-1),(x+3*s,y-6)])
        a.box(x,y-3,x,y+5,INK)
        a.dot(x,y-3,BONE)
    return a.im


def write(g):
    target=g.ASSETS/'textures/gui/returning_gardens.png'
    target.parent.mkdir(parents=True,exist_ok=True)
    paint().save(target)
