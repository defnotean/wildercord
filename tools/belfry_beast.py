"""Hollow Bell. A split arch holds the bell aloft. Its mouth has no clapper.
The fragments of the tower move as separate counterweights on the downbeat.
"""
from math import cos, sin, tan, pi, hypot
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, taper
from rig_art import Rig, ZERO, SIDES, offset


def hollow_bell():
    r=Rig('overhaul/hollow_bell',{
        'core':'0a0b18 111624 102630 134045 1e605d',
        'iron':'150e1a 261925 3d2630 624337 956148',
        'patina':'163131 2b4b46 477366 6d9180 9fb198',
        'bronze':'402828 614239 895e37 b58047 d5995a',
        'gold':'744124 975931 c38943 efb66a ffd796',
        'edge':'a05f32 c78546 e9b66d ffd993 fff0bd',
        'stone':'36252c 4e3934 706057 988170 ccb79e',
        'cap':'60423a 78625a a78773 ccad92 ecd6b1',
        'moss':'272215 433e13 6b611c 9b8d24 ceb535',
        'bud':'153648 126476 36a0b1 63ccd3 c1fff0',
        'purple':'250e37 501956 742f89 ab4dbe d089eb',
        'lilac':'69267f b550c7 ffcaff',
        'call':'0d7275 25d9d3 a8ffea',
        'gleam':'0c3b43 14888a 50e9dc',
        'gills':'166a8b 44cee9 a8ffff',
    },{'call':'eyes','gills':'glow','lilac':'glow','gleam':'glow'})

    def aged(x,y,bank=0):
        # Patches spread down from the twin brass beads over the
        # shoulders. The rust stops before the flared lower skirt.
        p=x+bank*11
        k=(13*(p//3)+7*(y//4)+p//4+3*(y//5))%31
        m=2+(1 if k<5 else -1 if k>27 else 0)
        if y in (1,20) and x%7>1:return 'gold',1 if y==1 else 2
        if k<6 or bank==1 and x>4 and k<16 or y>15 and k<14:return 'patina',m
        return 'bronze',m

    def moulding(x,y):
        if y<1:return 'gold',2+y
        if y>=6:return 'bronze',1
        if y>=2 and (x//4+y//3)%3==1:return 'patina',2+int(x>5)
        return 'bronze',1+int(y!=5)

    def copper(x,y):
        if y==0 or y==11:return 'edge',1+int(x%5==0)
        if x==1 or x==10:return 'gold',1
        return 'bronze',2+int(y<=8 and (x//3+y//4)%3==0)

    def glow(x,y):
        if y>5+int(x/6):return 'core',2+int(y<10)
        if y>3:return 'core',4
        if y>1:return 'gleam',0
        return 'gleam',1

    def lancet(x,y):
        d=abs(x-6)
        trim=int(abs(d-2.8)+abs(y-7)==2.2 or abs(d-2)+abs(y-7)==3)
        if y+d<6:return 'stone',2
        if d>=5 or y+d<8:return 'cap',4 if d==5 or y+d==6 else 2
        if trim or (d==0 and y>10):return 'bronze',2
        if d==2 and y in (11,12):return 'call',1
        return 'core',1

    for bank in range(3):
        r.texture('tarnish'+str(bank),11,22,lambda x,y,k=bank:aged(x,y,k))
    r.texture('copper',12,12,copper)
    r.texture('inner',9,12,glow)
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
            if art=='tarnish':tile={'north':art+str((i+int(y0//4))%3)}
            elif art=='inner':tile={'south':art}
            else:tile={'north':art} if art else {}
            cut(bell,mat,level(y0,rad0),level(y1,rad1),pivot=ZERO,ry=-i*22.5,**tile)
    belt(17.42,18.44,16.26,16.11,2.11,'gold','copper')
    belt(18.37,23.83,16.08,13.43,2.17,'bronze','drip')
    belt(23.67,24.97,13.94,13.59,2.38,'gold')
    belt(24.96,31.79,13.26,11.54,2.18,'bronze','tarnish')
    belt(31.66,41.45,11.55,10.01,2.21,'bronze','tarnish')
    belt(41.22,42.76,10.42,10.27,2.61,'gold')
    belt(42.51,45.38,10.06,9.76,2.06,'bronze','tarnish')
    belt(45.13,46.68,10.68,10.59,2.51,'gold')
    bevel(bell,'iron',0,46.53,0,21.85,1.73,21.85,.295)
    bevel(bell,'core',0,41.15,0,19.5,3.11,19.5,.29)
    belt(17.57,20.06,15.21,13.59,.93,'core','inner')
    belt(19.96,25,13.64,11.62,.91,'core','inner')
    belt(24.77,39,11.61,8.39,.81,'patina')
    belt(24.76,25.53,11.06,10.93,.69,'call')
    belt(21.11,21.76,12.69,12.26,.66,'gleam')
    # The glow has depth and a narrow central source.
    # Light travels back along the casting rather than hardening to
    # a blunt disc. A shallow halo under the rim leaves a dark core.
    bands(bell,('call','gleam','gleam','core'),R(16.79,1.17,1.17,.34),R(17.69,6.33,6.33,1.86),
          R(18.24,13.39,13.39,3.87),R(20.63,21.91,21.91,6.34),R(26.41,22.76,22.76,6.58))
    for k in range(16):
        def spark(w,y,radius):
            return R(y,w,.76,.14,0,-radius)
        cut(bell,'gleam',spark(3.01,17.76,9.26),spark(1.67,19.87+(k%4)*1.09,10.88),
            pivot=ZERO,ry=-22.5*k)
    for i in range(12):
        a=pi*i/6
        x,z=sin(a),-cos(a)
        if i%3==0:
            def p(side,y,delta=0):
                rad=14.51-.208*(y-26)+delta
                return x*rad+cos(a)*side,y,z*rad+sin(a)*side
            for sign,_ in SIDES:
                taper(bell,'gold',(*p(sign*4.48,25),1.57),(*p(sign*4.48,33),1.46),
                      (*p(sign*3.61,36.2),1.43),(*p(0,39.6),1.36))
                bell.beam('edge',p(sign*3.2,25.4),p(sign*3.2,31.84),.62,.81)
                bevel(bell,'gold',*p(sign*4.18,33),1.26,1.31,1.33,ry=-i*30)
            for dx,y in [(0,35.4),(1.66,33.51),(-1.66,33.51)]:
                bevel(bell,'gold',*p(dx,y,.41),3.61,1.18,3.61,.29,rx=-90,ry=-i*30)
                bevel(bell,'core',*p(dx,y,.76),2.46,1.34,2.47,.29,rx=-90,ry=-i*30)
            bell.beam('gold',p(0,25,.18),p(0,32.47,.34),.76,.76)
            for d in (-1,1):
                bevel(bell,'edge',*p(d*4.52,25.87,.31),1.73,.83,1.47,ry=-i*30)
                bevel(bell,'bronze',*p(d*1.69,28.51,.06),2.16,4.16,.52,rx=12,ry=-i*30)
            bevel(bell,'edge',*p(0,46.05,1.46),1.71,1.91,1.83,rz=45)
    # A small, broken chapel sits on the crown.
    bevel(bell,'gold',0,47.41,0,10.26,1.21,10.26)
    bevel(bell,'bronze',0,50.61,0,8.79,6.21,8.77,.13,north='slit',south='slit')
    bevel(bell,'core',0,51.47,-4.33,4.71,1.19,7.24,.26,rx=-90)
    bevel(bell,'gold',0,48.41,-4.71,5.39,.64,1.31)
    taper(bell,'bronze',(0,48.76,-5.05,.79),(0,52.43,-5.05,.61))
    for s,_ in SIDES:
        bevel(bell,'gold',s*2.88,50.64,-4.23,.63,6.78,1.34)
        taper(bell,'gold',(s*2.88,53.46,-4.54,.79),(0,56.87,-4.94,.63))
        taper(bell,'edge',(s*1.57,51.71,-5.08,.46),(s*.81,52.87,-5.08,.57),
              (0,52.09,-5.08,.43))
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
    growth(bell,-7.19,46.42,-2.47,1.16,-1)
    growth(bell,5.76,46.46,1,.57,1)
    fungus(bell,8.71,45.74,-4.21,1.11)
    fungus(bell,7.33,46.13,-6.91,.63)
    fungus(bell,-10.88,24.31,-9.26,.83)
    fungus(bell,-14.11,24.03,-6.71,.53)
    fungus(bell,-8.76,41.96,-7.14,.83)
    fungus(bell,9.41,38.61,-7.73,.81)
    fungus(bell,-12.34,26.71,-7.76,.56)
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
    # A second draped rope joins a real eye on the upper rim.
    chain(bell,[(-4.1,47.26,-9.76),(-6.24,42.06,-9.74),(-11.89,38.11,-4.47),
                (-12.39,37.91,1.21),(-10,40.26,6.21),(-7.42,45.83,8.79)])
    for s,_ in SIDES:
        bevel(bell,'bronze',s*4.68,46.26,-10.07,2.46,2.17,2.47)
        bevel(bell,'edge',s*4.68,46.36,-11.18,1.22,1.14,.73,rz=45)
    # Fragments of the belfry. The upper and lower pieces part independently.
    for s,n in SIDES:
        base=r.root.joint('arch_'+n,s*25,32,3)
        high=base.joint('vault_'+n,s*26,43,2)
        low=base.joint('spoke_'+n,s*26,21,3)
        # Broken limestone, capstones and deep lancet slits.
        def arch(part,x,y,w,h,depth):
            for q in (-1,1):
                u=x+q*w*.41
                bevel(part,'stone',u,y+h*.36,3,w*.26,h*.74,depth,.13)
                bevel(part,'cap',u,y+h*.48,.12,w*.11,h*.63,1.1,.18)
                bevel(part,'cap',u,y+h*.61,3,w*.33,.91,depth+.46,.15)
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
        taper(high,'cap',(s*13.18,58.48,2.82,1.81,7.12),(s*19.74,57.11,2.84,1.32,7.34),
              (s*27.69,51.72,2.8,1.52,7.36))
        for j,(x,y,angle) in enumerate(((17.64,55.34,78),(21.29,53.78,63),(25.86,50.63,47))):
            bevel(high,'cap',x*s,y,.08,4.42+j*.53,1.13,1.53,rz=s*angle)
        bevel(high,'cap',s*13.11,56.56,4.62,2.23,3.47,4.11,rz=s*9)
        taper(high,'cap',(s*19.27,54.36,3,1.94,5.11),(s*20.18,50.66,3,2.49,5.31),
              (s*23.64,48.96,3,2.06,5.61))
        for k in range(3):
            bevel(high,'moss',s*(26+k),52-k,0,1.79,2.64,2.47)
            taper(high,'moss',(s*(26+k),52-k,-.56,1.44),(s*(27+k),46-k,-.81,.81),
                  (s*(27+k),43-k*2,-.72,.33))
        if s>0:
            arch(low,s*27.41,21.23,7.68,11.36,6.21)
            bevel(low,'cap',s*27.36,33.1,3.12,8.35,1.91,7.17,rz=7*s)
            fungus(low,27.3,34,3,.94)
            fungus(low,24.7,34.25,1,.62)
        else:
            cross(low,('stone','cap'),s,(24.24,33,3,2.82,6.11,.12),
                  (28.91,32.1,3,3.23,6.57,.14),(30.4,31.21,3,3.72,7.33,.11))
            bevel(low,'stone',-29.97,27.31,3,3.09,8.91,5.71,rz=-5)
            growth(low,-27.61,33.9,2.63,.97,-1)
            taper(low,'cap',(-28.92,30.78,.41,1.22),(-27.91,28.24,.21,1.17),
                  (-25.32,27.33,.41,.63))
            for j in range(2):
                taper(low,'moss',(-29.11-j,33.64-j,.31,1.42),(-30.18-j,29.64,.15,1.16),
                      (-30.44-j,24.44-j*1.84,-.36,.16))
        cross(low,('cap','stone','cap'),s,(16.46,13.46,3,2.62,5.36,.11),
              (21.09,14.31,3,3.41,6.11,.12),(25.17,17.46,3,4.92,6.41,.11),
              (26.29,18.73,3,4.03,5.12,.11))
        if s<0:
            growth(low,s*21.71,16.43,1.06,.91,s)
        else:
            bevel(low,'cap',s*25.49,19.38,3.4,4.53,3.92,5.72,rz=-7*s)
            bevel(low,'moss',s*24.41,20.97,3.42,3.44,1.24,5.74,rz=-7*s)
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
            hang=(11.17 if s<0 and k==0 else 17.47-(s+1)*1.13-k*5.26)
            lowest=y-hang
            chain(chime,[(x,y,z),(x,lowest,z)])
            bevel(chime,'gold',x,lowest,z,1.44,1.36,1.39,rz=45)
            bands(chime,('gold','bronze','gold'),
                  R(lowest-4.17,3.61,3.61,1.03,x,z),R(lowest-3.29,3.66,3.66,1.05,x,z),
                  R(lowest-2.46,2.48,2.48,.72,x,z),R(lowest-.44,1.95,1.95,.56,x,z))
            bevel(chime,'bronze',x,lowest-4.54,z,1.09,1.13,1.07)
            bevel(chime,'edge',x,lowest-3.33,z,3.82,.36,3.8,.29)
        foot=r.root.joint('ruin_'+n,s*11,.1,-1)
        bevel(foot,'stone',s*12,1.51,1,8.1,2.87,10,.14,ry=s*23)
        bevel(foot,'cap',s*12.42,3.3,1,6.32,1.45,8.61,.16,ry=s*23)
        x=s*(11.72 if s>0 else 12.43)
        h=12.74 if s>0 else 10.43
        bevel(foot,'stone',x,3.04+h*.28,2.62,3.43,h*.56,4.5,.13)
        bevel(foot,'cap',x,3.93,2.62,4.37,1.74,5.33,.12)
        bevel(foot,'cap',x,3.16+h*.53,2.62,4.11,1.24,4.96,.16)
        bevel(foot,'stone',x,3.37+h*.69,2.68,3.77,h*.31,4.76,.09)
        bevel(foot,'cap',x,3.16+h*.85,2.72,4.34,.83,5.12,.12)
        bevel(foot,'moss',x+.31,3.49+h*.85,3.56,2.84,.61,2.43,.14)
        bevel(foot,'stone',s*15.61,5.72,1,3.57,5.11,4.74,.12,ry=6,rz=-14*s)
        bevel(foot,'cap',s*7.48,6.64,-.41,2.91,13.06,3.52,.09)
        bevel(foot,'cap',s*7.48,12.94,-.47,3.73,1.34,4.06,.12)
        bevel(foot,'stone',s*5.34,2.07,-4.47,7,3.87,4.61,.12)
        bevel(foot,'cap',s*6.5,3.71,-4.24,6.1,1.23,4.97,.17)
        for i in range(5):
            x=s*(3.94+i*1.71)
            y=4.41-(.92 if i==4 else 0)
            bevel(foot,'moss',x,y,-4.31,1.93,1.21,3.74)
            taper(foot,'moss',(x,y+.19,-5.84,1.22),(x+s*.33,y-1.06,-6.93,1.05),
                  (x+s*.31,y-1.54-(i*7%3)*.61,-7.04,.19))
        if s<0:
            bevel(foot,'moss',-12,7.41,3.41,3.76,1.42,5.19,rz=-7)
            growth(foot,-16.51,6.74,1.82,.47,-1)
        else:
            fungus(foot,9.41,4.27,-1.24,.53)
    altar=r.root.joint('apse',0,0,0)
    # The doorway is recessed between two masonry jambs, with a
    # separate stone tracery head. Broken flags climb up to it.
    bevel(altar,'stone',0,5.54,2.13,12.21,10.92,6.11,.12,north='slit',south='slit')
    bevel(altar,'core',0,5.16,-1.23,5.04,8.46,.68,.09)
    for s,_ in SIDES:
        bevel(altar,'stone',s*3.46,11.84,2.11,9.03,3.44,6.41,.17,rz=-s*37)
        bevel(altar,'cap',s*3.34,12.64,2.12,9.09,1.66,7.01,.16,rz=-s*37)
        bevel(altar,'cap',s*4.24,5.92,-1.29,1.56,11.29,2.29,.15)
        bevel(altar,'stone',s*4.24,8.73,-1.16,1.98,1.24,3.07)
        bevel(altar,'cap',s*4.24,9.44,-1.11,2.41,.56,3.13,.16)
        taper(altar,'cap',(s*4.24,10.27,-1.36,1.26),(0,14.01,-1.36,1.51))
        bevel(altar,'core',s*1.47,5.66,-1.69,2.53,6.92,.61)
    for dx,y in [(0,11.06),(1.38,9.37),(-1.38,9.37)]:
        bevel(altar,'cap',dx,y,-1.93,3.19,1.21,3.18,.29,rx=-90)
        bevel(altar,'core',dx,y,-2.38,1.97,.92,1.98,.28,rx=-90)
    bevel(altar,'stone',0,.81,-6.11,7.81,1.49,4.91,.12)
    bevel(altar,'cap',0,1.61,-4.11,7.47,.76,4.36,.12)
    bevel(altar,'stone',0,2.19,-2.63,7.11,.81,3.08,.13)
    for x,y,z,w in [(16.71,1.43,-4.93,4.93),(12.92,2.11,-5.41,4.41),
                    (8,1.13,-8,4.21),(5,1.19,-9,2.98),(-9,1.46,-7,4.41),
                    (-15,1.9,-4.74,3.61),(-17.93,.93,-4.67,4.31)]:
        bevel(altar,'stone',x,y+.12,z,w,y*2,w*.89,ry=x*16)
        bevel(altar,'moss',x+.53,y*2,z,w*.86,.77,w*.74,ry=x*17)

    for name,span,energy in [('idle',4.1,1),('walk',2.74,2.3)]:
        c=r.clip(name,span,True)
        c.sway('bell',(3.17*energy,2.2,3.41*energy),base=(6.81,0,0))
        c.sway('bell',(0,1.37*energy,0),.18,(0,3.64,0),cycles=2,move=True)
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
        c.attack('bell',(0,rise+4.11,1),(0,.87,-1.5),(0,3.72,0),move=True,
                 rest=(4,-9.81,3) if dying else (0,3.64,0))
        c.attack('apse',ZERO,(0,.34+rise*.061,-.21),move=True)
        for s,n in SIDES:
            u=s*lead
            push=spread*(1+.37*u)
            c.attack('arch_'+n,(-2-u*3,s*yaw,-s*3),(5+u*4,-s*yaw*1.74,s*9),(1,0,0))
            c.attack('arch_'+n,(-s*1.64,2+u*4,0),(s*push,4-u*6,-3+u*7),(s*1.3,0,-1),
                     move=True,rest=(s*8,-9.88,4) if dying else ZERO)
            c.attack('vault_'+n,(0,0,-s*4),(0,0,s*(4+push)),(0,0,s))
            c.attack('spoke_'+n,(0,0,s*7),(-6,s*10,s*(10+push)),(4,0,s*2))
            c.attack('ruin_'+n,ZERO,(s*.79,1.11+u*.67,.31),(0,.3,0),move=True)
            for k in range(2):
                swing=s*(18+push+6*k)
                c.attack('chime_'+n+str(k),(11+u*9,0,-s*14),(-12,0,-swing),
                         (7-u*4,0,swing*.85),at=.6+.06*k)
    return r
