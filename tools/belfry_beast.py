"""Hollow Bell. A split arch holds the bell aloft. Its mouth has no clapper.
The fragments of the tower move as separate counterweights on the downbeat.
"""
from math import radians, cos, sin, tan, pi, hypot, degrees, atan2
from rig_art import Rig, ZERO, SIDES, offset


def hollow_bell():
    r=Rig('overhaul/hollow_bell',{
        'core':'0a0b18 111624 102630 134045 1e605d',
        'iron':'150e1a 261925 3d2630 624337 956148',
        'patina':'12232c 1a383a 2c6156 579682 88c7a7',
        'bronze':'281622 432424 784025 a8642d d6984b',
        'gold':'562818 8b491f c58139 ebb760 ffe097',
        'edge':'a7552d cc8638 e9ab52 ffde87 fff6c3',
        'stone':'25202d 3a3440 635754 908276 b59f7f',
        'cap':'453543 726266 948377 bea98d dfc79e',
        'moss':'151523 263322 444d27 74762c bca446',
        'bud':'173348 126376 2b92a4 63ccd3 c1fff0',
        'purple':'250e37 501956 742f89 ab4dbe d089eb',
        'lilac':'69267f b550c7 ffcaff',
        'call':'0e686c 3fdbce d2ffdf',
        'gills':'166a8b 44cee9 a8ffff',
    },{'call':'eyes','gills':'glow','lilac':'glow'})

    def aged(x,y):
        k=(13*x+7*y+(x//3)*9+3*(y//4))%37
        m=2+(1 if k<7 else -1 if k>29 else 0)
        if (2*(x//2)+3*(y//4)+x%2-y//3)%12 in (1,2,3) or (y>18 and k%4):
            return 'patina',m
        if y in (2,3,18):return 'gold',1 if y==3 else 2
        if x in (0,10):return 'bronze',1 if x else 3
        return 'bronze',m

    def moulding(x,y):
        if y<2:return 'edge',2+y
        if y>=6:return 'iron',1
        if x%7 in (1,2,3) and y<6:return 'patina',3 if y==3 else 2
        if x%7==5 and y==4:return 'gold',4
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

    # Twelve curved staves leave an open cavity, including on the underside.
    bell=r.root.joint('bell',0,47,0)
    def belt(y0,y1,rad0,rad1,depth,mat,art=None):
        reach=(rad1+rad0)/2
        width=2*max(rad0,rad1)*tan(pi/12)+.15
        slope=degrees(atan2(rad0-rad1,y1-y0))
        for i in range(12):
            a=pi*i/6
            bell.box(mat,sin(a)*reach,(y0+y1)/2,-cos(a)*reach,
                     width,hypot(y1-y0,rad1-rad0)+.14,depth,
                     rx=slope,ry=-i*30,**({'north':art} if art else {}))
    belt(18,21,15.65,14.76,2.01,'gold')
    belt(20,24.51,15,12.21,2.18,'bronze','drip')
    belt(24.31,26,12.81,12.48,2.71,'gold')
    belt(25.67,41.45,12.09,9.31,2.2,'bronze','tarnish')
    belt(41.22,43,9.67,9.5,2.79,'gold')
    belt(43,47,9.11,6.08,2.14,'patina')
    bell.box('iron',0,46.53,0,13.85,2.3,13.85)
    bell.box('core',0,41.15,0,15.5,3.11,15.5)
    belt(17.72,18.68,14.64,14.66,.88,'call')
    belt(17.04,18.59,13.48,13.97,1.18,'patina')
    belt(16.39,17.38,12.51,12.99,1.48,'call')
    belt(15.57,16.62,10.39,12,1.07,'gills')
    belt(15.91,17.57,9.58,10,1.61,'call')
    for i in range(8):
        a=i*pi*.25
        bell.box('gills',sin(a)*11.6,15.64-i%3*.51,-cos(a)*11.6,1.28,2.94+i%3*.76,1.07,ry=-i*45)
    belt(18.72,20,14,13.4,1.12,'iron')
    belt(20.06,25,13.33,10.89,.89,'core')
    belt(25.7,39,10.7,8,.8,'core')
    belt(26,27,10.14,9.91,.66,'call')
    belt(21.1,21.76,12.69,12.26,.66,'patina')
    for i in range(12):
        a=pi*i/6
        x,z=sin(a),-cos(a)
        bell.box('edge',x*16.07,19.81,z*16.07,2.09,2.36,1.96,ry=-i*30,rz=45)
        bell.box('bronze',x*10.23,42.23,z*10.23,1.92,2.4,1.51,ry=-i*30)
        bell.box('edge',x*11.15,42.24,z*11.15,.94,1.51,.79,ry=-i*30)
        if i%3!=0:
            bell.box('gold',x*11.73,32.7,z*11.73,.83,14.68,1.12,rx=10,ry=-i*30)
            bell.box('patina',x*12.08,32,z*12.08,2.92,4.32,1.29,rx=10,ry=-i*30,rz=45)
        else:
            for sign,_ in SIDES:
                def p(side,y,delta=0):
                    rad=13.25-.165*(y-26)+delta
                    return (x*rad+cos(a)*side*sign,y,z*rad+sin(a)*side*sign)
                bell.path('gold',[p(4.28,26),p(4.28,33),p(3.47,36.2),p(0,39.6)],1.23,1.29)
                bell.beam('edge',p(3.2,26.4),p(3.2,32.84),.64,.84)
                bell.box('gold',*p(4.14,33),1.86,1.86,1.63,ry=-i*30)
            for dx,y in [(0,35.4),(1.69,33.52),(-1.69,33.52)]:
                bell.box('gold',*p(dx,y,.38),2.67,2.67,1.13,ry=-i*30,rz=45)
                bell.box('core',*p(dx,y,.74),1.7,1.7,1.3,ry=-i*30,rz=45)
            bell.box('call',*p(0,30.47,.45),1.15,4.16,.73,rx=10,ry=-i*30)

    # A small, broken chapel sits on the crown.
    bell.box('gold',0,48,0,11.73,2,11.73)
    bell.box('bronze',0,50.6,0,8.7,5,8.7,north='slit',south='slit')
    for s,_ in SIDES:
        bell.box('iron',s*2.5,54.51,0,6.83,1.52,10.65,rz=-s*42)
        bell.box('gold',s*2.53,54.71,-5.59,7.21,1.23,1.52,rz=-s*42)
        for f in (-1,1):
            x,z=s*4.68,f*4.68
            bell.box('gold',x,50.52,z,1.18,8.43,1.18)
            bell.box('edge',x,54.8,z,1.68,1.68,1.68,rz=45)
    bell.box('edge',0,57.78,0,1.6,4.6,1.6)
    bell.box('gold',0,59.98,0,2.26,2.26,2.26,rz=45)
    bell.box('call',0,60,-1.1,1.26,1.26,1,rz=45)

    def growth(b,x,y,z,size,side):
        for dx,h,w in [(0,8,2.2),(-2.34,5,1.81),(2.34,4.06,1.32)]:
            u=x+dx*size
            p=(u,y,z)
            q=(u+(dx*.85+side*.5)*size,y+h*size,z+.23*size)
            b.beam('purple',p,q,w*size)
            b.beam('lilac',offset(p,z=-w*size*.48),offset(q,z=-w*size*.48),.45*size)
            b.box('purple',*q,w*size*.81,w*size*.81,w*size*.8,rz=45)
    def fungus(b,x,y,z,size):
        b.box('cap',x,y+1.95*size,z,1.22*size,4.3*size,1.22*size)
        b.box('gills',x,y+3.49*size,z,4.38*size,.8*size,4.13*size)
        b.box('bud',x,y+4.3*size,z,5.24*size,1.22*size,4.81*size)
        b.box('bud',x,y+5.24*size,z,3.52*size,1.13*size,3.51*size)
    growth(bell,6.08,45,-1.53,1.09,1)
    growth(bell,-5.76,46,1,.66,-1)
    fungus(bell,-8.17,44,-4.21,1.34)
    fungus(bell,11.98,24.6,-9.26,.88)
    # Fragments of the belfry. The upper and lower pieces part independently.
    for s,n in SIDES:
        base=r.root.joint('arch_'+n,s*25,32,3)
        high=base.joint('vault_'+n,s*26,43,2)
        low=base.joint('spoke_'+n,s*26,21,3)
        # Broken limestone, capstones and deep lancet slits.
        high.box('stone',s*24.2,45,3,6.2,10,8,north='slit')
        high.box('stone',s*25,38.9,3,4,4.8,6)
        high.box('cap',s*25.36,42.16,2.35,7.16,1.59,9.09)
        high.box('cap',s*26.1,51.6,3,4.18,6.84,8.56,rz=s*27)
        high.box('stone',s*21.1,52,3,7.25,5.93,7.93,rz=s*31)
        high.box('stone',s*17.32,55.74,3.17,5.8,4.13,7.62,rz=s*21)
        high.box('cap',s*13.16,56.5,2.85,3.95,4.7,6.83,rz=s*12)
        high.box('cap',s*19,55.56,2.73,15.03,1.86,9.23,rz=s*25)
        high.box('stone',s*16.7,53.46,2.88,3.28,4,5.31,rz=s*25)
        high.box('moss',s*26.4,50.6,1,5.33,1.6,5.32)
        for k in range(3):
            high.box('moss',s*(26+k),50-k,0,1.4,2,1.64)
            high.box('moss',s*(27+k),47-k,.7,1.04,3+k*2,.83,rz=-7*s)
        low.box('stone',s*26.82,27.45,3.3,5.79,13.23,7.41,north='slit')
        low.box('cap',s*26.3,33.1,3.12,7.15,2.8,8.72,rz=7*s)
        low.box('stone',s*24.75,19,3.4,6.31,6.16,7.62,rz=-31*s)
        low.box('stone',s*20,14.78,3,6.13,5.47,6.72,rz=-37*s)
        low.box('cap',s*24.23,15.74,2.95,10.39,1.67,8.51,rz=41*s)
        low.box('moss',s*28.1,22.3,-.5,1.73,4,1.6)
        low.box('moss',s*28.7,18.72,-1.3,1.02,5.25,1.1,rz=s*6)
        if s>0:
            growth(low,s*26,34,3.1,.95,s)
            fungus(high,27,51,2,.85)
        else:
            fungus(low,-27.3,34,3,1.15)
            fungus(low,-24.7,34.25,1,.63)
            growth(low,-21.5,17,-.42,.75,s)
        # A cable suspends the little bells at unequal heights. Alternate
        # broad and end-on links, so the coils read from either side.
        for k in range(2):
            x=s*(20.47-k*5.3)
            z=1.31-k*1.2
            y=(49.71+3.67*k)
            chime=high.joint('chime_'+n+str(k),x,y,z)
            hang=8.64+(s+1)*1.96+k*10.2
            for j in range(round(hang/1.95)):
                w=1.23 if j%2==0 else .73
                chime.box('iron',x,y-2*j-.69,z,w,2.61,1.96-w*.63)
                if j%2==0:chime.box('bronze',x-.15,y-2*j+.21,z-.39,.86,.76,.68)
            lowest=y-hang
            chime.box('edge',x,lowest,z,1.76,1.78,1.98,rz=45)
            chime.box('bronze',x,lowest-1.76,z,2.86,3.2,2.93)
            chime.box('gold',x,lowest-3.24,z,3.77,1.6,3.77)
            chime.box('edge',x,lowest-3.96,z,4.26,.96,4.41)
            chime.box('call',x,lowest-4.8,z,1.64,1.12,1.66)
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
    altar.box('call',0,5,-1.37,2.05,2.05,.64,rz=45)
    altar.box('cap',0,.62,-5.84,7,1.25,4.4)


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
