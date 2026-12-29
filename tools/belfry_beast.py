"""Hollow Bell. A split arch holds the bell aloft. Its mouth has no clapper.
The fragments of the tower move as separate counterweights on the downbeat.
"""
from math import radians, cos, sin, tan, pi, hypot, degrees, atan2
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset


def hollow_bell():
    r=Rig('overhaul/hollow_bell',{
        'core':'0a0b18 111624 102630 134045 1e605d',
        'iron':'150e1a 261925 3d2630 624337 956148',
        'patina':'193330 2e5047 437763 67a18b 9ac6a4',
        'bronze':'321d1b 513527 79512d a77241 cc9659',
        'gold':'703c20 955c31 c28242 eeb368 ffda95',
        'edge':'a05f32 c78546 e9b66d ffd993 fff0bd',
        'stone':'302430 473936 665652 897268 c6aa8a',
        'cap':'5a4340 7c635a 9f836f c7a98c e4d0b1',
        'moss':'272215 433e13 6b611c 9b8d24 ceb535',
        'bud':'153648 126476 36a0b1 63ccd3 c1fff0',
        'purple':'250e37 501956 742f89 ab4dbe d089eb',
        'lilac':'69267f b550c7 ffcaff',
        'call':'0e686c 3fdbce d2ffdf',
        'gills':'166a8b 44cee9 a8ffff',
    },{'call':'eyes','gills':'glow','lilac':'glow'})

    def aged(x,y):
        k=(13*(x//2)+7*(y//3)+x//3+3*(y//4))%31
        m=2+(1 if k<5 else -1 if k>27 else 0)
        if k<9 or y>15 and k<20:return 'patina',m
        if y in (2,3,18):return 'gold',1 if y==3 else 2
        return 'bronze',m

    def moulding(x,y):
        if y<1:return 'gold',2+y
        if y>=6:return 'bronze',1
        if (x//3+y//3)%4 and y>1:return 'patina',2+(y+x)%2
        return 'bronze',1+int(y!=5)

    def lancet(x,y):
        d=abs(x-6)
        trim=int(abs(d-2.8)+abs(y-7)==2.2 or abs(d-2)+abs(y-7)==3)
        if y+d<6:return 'stone',2
        if d>=5 or y+d<8:return 'cap',4 if d==5 or y+d==6 else 2
        if trim or (d==0 and y>10):return 'bronze',2
        if d==2 and y in (11,12):return 'call',1
        return 'core',1

    r.texture('tarnish',11,22,aged)
    r.texture('drip',14,7,moulding)
    r.texture('slit',13,15,lancet)

    # A true hollow cone. Keep the glancing turquoise reflection inside
    # the bell so the silhouette reads cleanly above the broken tower.
    bell=r.root.joint('bell',0,47,0)
    def belt(y0,y1,rad0,rad1,depth,mat,art=None):
        def level(y,rad):
            w=2*(rad+depth*.23)*tan(pi/16)
            return R(y,w,depth,min(w,depth)*.068,0,-rad)
        for i in range(16):
            cut(bell,mat,level(y0,rad0),level(y1,rad1),pivot=ZERO,ry=-i*22.5,
                **({'north':art} if art else {}))
    belt(17.42,18.44,16.26,16.11,2.11,'gold')
    belt(18.37,23.83,16.08,13.43,2.17,'bronze','drip')
    belt(23.67,24.97,13.94,13.59,2.38,'gold')
    belt(24.96,31.79,13.26,11.54,2.18,'bronze','tarnish')
    belt(31.66,41.45,11.55,10.01,2.21,'bronze','tarnish')
    belt(41.22,42.76,10.42,10.27,2.61,'gold')
    belt(42.51,45.38,10.06,9.76,2.06,'bronze','tarnish')
    belt(45.13,46.68,10.68,10.59,2.51,'gold')
    bevel(bell,'iron',0,46.53,0,21.85,1.73,21.85,.295)
    bevel(bell,'core',0,41.15,0,19.5,3.11,19.5,.29)
    belt(17.57,20.06,15.21,13.59,.93,'core')
    belt(19.96,25,13.64,11.62,.91,'core')
    belt(24.77,39,11.61,8.39,.81,'patina')
    belt(24.76,25.53,11.06,10.93,.69,'call')
    belt(21.11,21.76,12.69,12.26,.66,'patina')
    # The glow has depth and a narrow central source.
    bands(bell,('call','patina','core'),R(16.75,3.2,3.2,.94),R(18.26,7.41,7.41,2.11),
          R(21.79,16.12,16.12,4.67),R(27,21.53,21.53,6.24))
    for i in range(12):
        a=pi*i/6
        x,z=sin(a),-cos(a)
        if i%3==0:
            def p(side,y,delta=0):
                rad=14.51-.208*(y-26)+delta
                return x*rad+cos(a)*side,y,z*rad+sin(a)*side
            for sign,_ in SIDES:
                taper(bell,'gold',(*p(sign*4.48,25),1.21),(*p(sign*4.48,33),1.12),
                      (*p(sign*3.61,36.2),1.06),(*p(0,39.6),1.09))
                bell.beam('edge',p(sign*3.2,25.4),p(sign*3.2,31.84),.48,.81)
                bevel(bell,'gold',*p(sign*4.18,33),1.26,1.31,1.33,ry=-i*30)
            for dx,y in [(0,35.4),(1.66,33.51),(-1.66,33.51)]:
                bevel(bell,'gold',*p(dx,y,.41),3.61,1.18,3.61,.29,rx=-90,ry=-i*30)
                bevel(bell,'core',*p(dx,y,.76),2.46,1.34,2.47,.29,rx=-90,ry=-i*30)
            bell.beam('gold',p(0,25,.18),p(0,32.47,.34),.53,.67)
            bevel(bell,'edge',*p(0,46.05,1.46),1.71,1.91,1.83,rz=45)
    # A small, broken chapel sits on the crown.
    bevel(bell,'gold',0,47.41,0,10.26,1.21,10.26)
    bell.box('bronze',0,50.6,0,8.7,5.79,8.7,north='slit',south='slit')
    for s,_ in SIDES:
        bell.box('iron',s*2.5,54.51,0,6.83,1.52,10.65,rz=-s*42)
        bell.box('gold',s*2.53,54.71,-5.09,7.21,1.23,1.52,rz=-s*42)
        for f in (-1,1):
            x,z=s*4.31,f*4.31
            bevel(bell,'gold',x,50.52,z,1.18,8.43,1.18)
            taper(bell,'edge',(x,54.11,z,1.64),(x,56.58,z,.18))
    taper(bell,'gold',(0,56.48,0,1.61),(0,59.68,0,.21))
    bell.box('edge',0,58.12,0,1.95,.93,1.19)
    def growth(b,x,y,z,size,side):
        for dx,h,w in [(0,8,2.43),(-2.34,5,1.97),(2.34,4.06,1.63)]:
            u=x+dx*size
            p=(u,y,z)
            q=(u+(dx*.85+side*.5)*size,y+h*size,z+.23*size)
            taper(b,'purple',(*p,w*size),(*q,w*size*.83),
                  (*offset(q,x=dx*.31*size,y=1.34*size),.11))
            taper(b,'lilac',(*offset(p,z=-w*size*.48),.24*size),
                  (*offset(q,z=-w*size*.42),.37*size))
    def fungus(b,x,y,z,size):
        def level(h,d):return R(y+h*size,d*size,d*size,d*size*.299,x,z)
        bevel(b,'cap',x,y+1.95*size,z,1.22*size,4.3*size,1.22*size)
        bands(b,('gills','bud','bud'),level(3.1,3.2),level(3.71,5.52),
              level(4.82,4.41),level(5.34,1.76))
    growth(bell,-6.51,46.6,-1.57,1.06,-1)
    growth(bell,5.76,46.46,1,.57,1)
    fungus(bell,8.71,45.74,-4.21,1.01)
    fungus(bell,-10.88,24.31,-9.26,.83)
    fungus(bell,-14.11,24.03,-6.71,.53)
    fungus(bell,-8.57,42.32,-6.03,.69)
    # Chain hung from one rim, across the crown, loose on one side.
    def chain(parent,points):
        count=0
        for p,q in zip(points,points[1:]):
            steps=max(1,round(hypot(*(b-a for a,b in zip(p,q)))/1.41))
            def at(i):return tuple(a+(b-a)*i/steps for a,b in zip(p,q))
            for n in range(steps):
                parent.beam('iron',at(n),at(n+1),.65+count%2*.57,1.21-count%2*.57,lap=.37)
                count+=1
    chain(bell,[(4.9,46.87,-9.71),(6.78,41.11,-9.61),(7.44,35.71,-10.41),
                (9.42,30.86,-10.13),(14.37,27.97,-8.41),(17.24,20.81,-5.81),
                (18.52,13.4,-3.71),(16.98,10.61,-1.41),(13.81,12.54,.71),
                (13.31,18.61,1.83)])
    for i in range(6):
        x=7.82+i*.76
        taper(bell,'moss',(x,46.62,-7.18,1.24),(x,45.01,-7.41,1.11),
              (x+.34,43.34-3*(i%2),-7.69,.31))
    # Fragments of the belfry. The upper and lower pieces part independently.
    for s,n in SIDES:
        base=r.root.joint('arch_'+n,s*25,32,3)
        high=base.joint('vault_'+n,s*26,43,2)
        low=base.joint('spoke_'+n,s*26,21,3)
        # Broken limestone, capstones and deep lancet slits.
        def arch(part,x,y,w,h,depth):
            for q in (-1,1):
                u=x+q*w*.41
                bevel(part,'stone',u,y+h*.36,3,w*.23,h*.74,depth,.13)
                bevel(part,'cap',u,y+.76,3,w*.36,1.53,depth+.61,.12)
                taper(part,'cap',(u,y+h*.66,3,w*.29,depth+.31),
                      (x+q*w*.26,y+h*.87,3,w*.26,depth+.27),
                      (x,y+h,3,w*.19,depth))
                taper(part,'cap',(u,y+h*.61,-.33,.67),(x+q*w*.14,y+h*.74,-.33,.72),
                      (x,y+h*.56,-.33,.37))
        arch(high,s*24.93,38.41,8.22,12.02,6.54)
        cross(high,('cap','stone','stone','cap'),s,
              (13.06,56.53,2.91,3.52,6.29,.13),(17.54,55.62,3,4.11,6.42,.13),
              (21.21,53.87,3,4.72,6.87,.11),(25.76,50.59,3,5.73,7.13,.11),
              (28.71,46.81,3,6.43,7.22,.11))
        taper(high,'cap',(s*13.18,58.48,2.82,1.38,7.12),(s*19.74,57.11,2.84,1.32,7.34),
              (s*27.69,51.72,2.8,1.52,7.36))
        for k in range(3):
            bevel(high,'moss',s*(26+k),52-k,0,1.79,2.64,2.47)
            taper(high,'moss',(s*(26+k),52-k,-.56,1.44),(s*(27+k),46-k,-.81,.81),
                  (s*(27+k),43-k*2,-.72,.33))
        if s>0:
            arch(low,s*27.61,21.54,6.94,10.51,5.84)
            bevel(low,'cap',s*27.36,33.1,3.12,8.35,1.91,7.17,rz=7*s)
            fungus(low,27.3,34,3,.94)
            fungus(low,24.7,34.25,1,.62)
        else:
            cross(low,('stone','cap'),s,(24.24,33,3,2.82,6.11,.12),
                  (28.91,32.1,3,3.23,6.57,.14),(30.4,31.21,3,3.72,7.33,.11))
            bevel(low,'stone',-29.97,27.31,3,3.09,8.91,5.71,rz=-5)
            growth(low,-27.61,33.9,2.63,.89,-1)
        cross(low,('cap','stone','cap'),s,(16.46,13.46,3,2.62,5.36,.11),
              (21.09,14.31,3,3.41,6.11,.12),(25.17,17.46,3,4.92,6.41,.11),
              (26.29,18.73,3,4.03,5.12,.11))
        growth(low,s*21.5,17,-.42,.71,s)
        for k in (0,1):
            taper(low,'moss',(s*(22+k),18.51,-.64,1.47),
                  (s*(22.72+k),15.31,-1.17,.84),(s*(22.17+k),10.74+k*2,-.67,.24))
        # A cable suspends the little bells at unequal heights. Alternate
        # broad and end-on links, so the coils read from either side.
        chain(high,[(s*26.81,46.59,2),(s*23.44,44.42,1.74),
                    (s*19.39,46.49,1.76),(s*16.18,51.77,2.21)])
        for k in range(2):
            x=s*(21.54-k*5.77)
            z=1.31-k*1.2
            y=(51.87+2.76*k)
            chime=high.joint('chime_'+n+str(k),x,y,z)
            hang=15.44-(s+1)*1.32-k*5.62
            lowest=y-hang
            chain(chime,[(x,y,z),(x,lowest,z)])
            bevel(chime,'gold',x,lowest,z,1.44,1.36,1.39,rz=45)
            bands(chime,('gold','bronze','gold'),
                  R(lowest-4.17,3.61,3.61,1.03,x,z),R(lowest-3.29,3.66,3.66,1.05,x,z),
                  R(lowest-2.46,2.48,2.48,.72,x,z),R(lowest-.44,1.95,1.95,.56,x,z))
            bevel(chime,'bronze',x,lowest-4.54,z,1.09,1.13,1.07)
        foot=r.root.joint('ruin_'+n,s*11,.1,-1)
        foot.box('stone',s*12,1.44,1,8.1,2.87,10,ry=s*23)
        foot.box('cap',s*12.42,3.3,1,6.32,1.45,8.61,ry=s*23)
        foot.box('stone',s*11.5,6,2,3.26,5.92,4.27)
        foot.box('moss',s*12.47,8,1.42,3.71,1.43,4.02)
        foot.box('stone',s*16.4,6.41,1,3.37,3.11,4.65,ry=6,rz=-18*s)
        foot.box('cap',s*7.48,5,-1.61,2.47,9.36,3.44)
        foot.box('stone',s*5,2,-4.47,7,3.84,4.61)
        foot.box('cap',s*6.5,3.6,-4.24,6.1,1.23,4.97)
        foot.box('moss',s*4,4.45,-4.24,3.47,1.12,3.26)
        if s<0:growth(foot,-10,3,-3,.66,-1)
        else:fungus(foot,7,4.13,-4.5,1)
    altar=r.root.joint('apse',0,0,0)
    altar.box('stone',0,4.77,1.4,10.76,9.48,5.31,north='slit')
    for s,_ in SIDES:
        altar.box('cap',s*2.83,10,1.43,8.25,1.77,6.14,rz=-s*37)
    for q in (-1,1):
        bevel(altar,'cap',q*3.51,4.82,-1.35,1.18,8.91,1.21)
        taper(altar,'cap',(q*3.51,7.94,-1.36,1.17),(0,11.36,-1.36,1.16))
        bevel(altar,'core',q*1.26,4.26,-1.51,2.03,5.13,.37)
    for dx,y in [(0,9.21),(1.12,7.85),(-1.12,7.85)]:
        bevel(altar,'cap',dx,y,-1.26,2.63,.98,2.64,.29,rx=-90)
        bevel(altar,'core',dx,y,-1.63,1.56,.76,1.56,.28,rx=-90)
    altar.box('cap',0,.62,-5.84,7,1.25,4.4)
    for x,y,z,w in [(15,2.11,-6,4.41),(8,1.13,-8,4.21),(5,1.19,-9,2.98),
                    (-9,1.46,-7,4.41),(-15,1.9,-4.74,3.61)]:
        bevel(altar,'stone',x,y,z,w,y*2,w*.89,ry=x*16)
        bevel(altar,'moss',x+.53,y*2,z,w*.86,.77,w*.74,ry=x*17)

    for name,span,energy in [('idle',4.1,1),('walk',2.74,2.3)]:
        c=r.clip(name,span,True)
        c.sway('bell',(3.9*energy,2.2,4.5*energy))
        c.sway('bell',(0,1.83*energy,0),.18,(0,2.75,0),cycles=2,move=True)
        for s,n in SIDES:
            p=.25*s
            c.sway('arch_'+n,(0,2.4*energy,s*2.5),p)
            c.sway('arch_'+n,(.88*s,1.45*energy,.65),p+.23,(s*2.64,0,0),move=True)
            c.sway('spoke_'+n,(5,0,s*4),p+.41)
            c.sway('vault_'+n,(2,0,s*1.14),.42)
            for k in range(2):
                c.sway('chime_'+n+str(k),(3.3*energy,0,(5+3*k)*energy),p+.16*k,cycles=2)
    # Bell angle and fall, twist of the stone, spread, side that leads.
    # The small bells overshoot their support, then swing back past it.
    sounds=[
        ((-15,0,0),(17,0,0),  6,5,6,0),    # toll
        ((4,6,-19),(7,0,22),  2,-4,8,1),   # clapper
        ((0,-14,0),(-2,26,0), 5,12,4,-1),  # chord
        ((-6,-22,6),(8,28,-9),4,10,11,1),
        ((-26,0,-5),(30,0,5),2,-8,6,-1),
        ((-12,6,22),(12,-16,-23),6,9,3,0),
        ((-8,0,-7),(15,6,9),8,1,9,-1),
        ((4,-10,21),(11,0,-29),1,-12,11,-1),
        ((0,29,-4),(-4,-36,6),6,18,5,1),
        ((-6,21,-13),(7,-15,17),3,13,7,-1),
        ((-32,0,0),(36,0,0),6,-11,9,0),
        ((13,8,26),(-21,-24,-28),8,11,6,1)
    ]
    extra=[
        ('cast',((-18,4,5),(21,-5,-8),5,5,6,0)),
        ('open',((11,0,3),(18,9,-11),1,-6,4,1)),
        ('die',((0,0,-3),(33,10,17),7,-12,9,-1))
    ]
    for name,(a,b,rise,yaw,spread,lead) in extra+[('m'+str(i+1),q) for i,q in enumerate(sounds)]:
        dying=name=='die'
        c=r.clip(name,1.64)
        c.attack('bell',a,b,tuple(-t*.39 for t in b),rest=(48,15,12) if dying else ZERO)
        c.attack('bell',(0,rise,1),(0,-3.6,-1.5),(0,1,0),move=True,rest=(4,-15,3) if dying else ZERO)
        c.attack('apse',(0,0,0),(0,2.68+rise*.3,-.81),move=True)
        for s,n in SIDES:
            u=s*lead
            push=spread*(1+.37*u)
            c.attack('arch_'+n,(-2-u*3,s*yaw,-s*3),(5+u*4,-s*yaw*1.74,s*9),(1,0,0))
            c.attack('arch_'+n,(-s*1.64,2+u*4,0),(s*push,4-u*6,-3+u*7),(s*1.3,0,-1),
                     move=True,rest=(s*8,-14,4) if dying else ZERO)
            c.attack('vault_'+n,(0,0,-s*4),(0,0,s*(4+push)),(0,0,s))
            c.attack('spoke_'+n,(0,0,s*7),(-6,s*10,s*(10+push)),(4,0,s*2))
            c.attack('ruin_'+n,ZERO,(0,3+u,0),(0,.3,0),move=True)
            for k in range(2):
                swing=s*(18+push+6*k)
                c.attack('chime_'+n+str(k),(11+u*9,0,-s*14),(-12,0,-swing),
                         (7-u*4,0,swing*.85),at=.6+.06*k)
    return r
