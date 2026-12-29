"""The surveyor. A gimballed meridian, hand-cut tide charts on a
glass planet and twelve compass leaves on an independent brass wheel."""
from math import pi, cos, sin, radians
from beast_steps import angles, align, matrix, product
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import taper
from rig_art import Rig, arc, offset


def glass_cartographer():
    r=Rig('overhaul/glass_cartographer',{
        'dark':'1d121c 261924 32242a 503327 80502d',
        'iron':'1d2027 30303a 534144 84614a bb8f61',
        'brass':'42241b 673b27 875733 b88144 efb775',
        'gold':'794122 ac6a2b cd8f40 efb95b ffe9a4',
        'rim':'a65a29 c97e39 efb052 ffdf8e fff8c4',
        'sea':'07283a 114353 15566a 187887 2898a0',
        'teal':'16535d 276b72 327f87 60a7aa 94d8c9',
        'chart':'235866 318e97 64b3ad a5d9cc ecfce4',
        'beacon':'b8641e fcc962 fffed2',
        'flare':'15a9ac 35dfde c2fffe',
        'frost':'124759 247180 4da6ac a2e9d9 d7f9e8',
    },{'beacon':'eyes','flare':'glow','frost':'glow'})
    def glass(x,y):
        # A broken chain of stars in each glass pennant.
        if (x,y) in [(1,1),(5,6),(7,3),(10,7),(4,9)]:return 'beacon',3
        if y==x-3 or (x+y==10 and x>5):return 'chart',4
        if (19*x+33*y)%43==2:return 'chart',4
        return 'teal',1+(x+y//3)%8//6+(x<4)+(x<2)
    r.texture('lines',12,12,glass)
    def legs(x,y):
        if x==3 and 1<y<16:return 'gold',2+y%3//2
        if y in (0,16) or x in (0,6):return 'iron',2
        return 'brass',2-((x+y)%7==2)
    r.texture('fret',7,17,legs)
    def ticks(x,y):
        if y in (0,6):return 'rim',2
        if x in (2,9) and y in (1,2):return 'gold',4
        if x in (0,6,12):return 'iron',1
        if x==5 and y==3:return 'rim',4
        return 'brass',1+(x//3)%2
    r.texture('ticks',13,7,ticks)
    stand=r.root.joint('stand',0,0,0)
    bands(stand,('iron','brass','dark','brass','iron','rim','brass','iron'),
          R(.14,6.31,6.31,1.87),R(2.43,7,7,1.96),R(3.02,6.94,6.94,1.79),
          R(11.61,7.13,7.13,1.93),R(13.23,17,17,4.76),R(15.83,18,18,5.01),
          R(16.61,18.14,18.14,5.1),R(18.94,8.26,8.26,2.33),R(22.7,9.91,9.91,2.83))
    for y,d in ((19.43,10.41),(21.37,11.67),(23.17,9.83)):
        bevel(stand,'brass',0,y,0,d,1.31,d,.29)
        bevel(stand,'gold',0,y+.51,0,d+.23,.34,d+.23,.29)
    for i in range(4):
        a=pi*i/2
        x,z=15.41*sin(a),-15.41*cos(a)
        leg=stand.joint('foot'+str(i),x*.52,15.83,z*.52)
        taper(leg,'iron',(*leg.point,4.31,3.97),(x,2.01,z,4.53,4.19),north='fret',south='fret')
        taper(leg,'brass',(x*.58,15.4,z*.58,1.37),(x*1.09,3.31,z*1.09,2.31),north='fret')
        for height,ink,w,h,d in [(.96,'brass',7.31,1.8,6.31),(2.61,'dark',6.41,1.52,4.94),
                                  (3.67,'rim',5.74,.94,4.83),(4.61,'brass',5.53,1.47,4.71)]:
            bevel(leg,ink,x,height,z,w,h,d,.16,ry=-90*i)
        bevel(leg,'iron',x*.56,14.91,z*.56,4.87,4.47,4.77,ry=-90*i)
        bevel(leg,'gold',x*.74,14.91,z*.74,3.18,3.11,3.48,ry=-90*i,rz=45)
        for y,q in ((6.11,.87),(13.54,.62)):
            bevel(leg,'dark',x*q,y,z*q,5.53,1.43,5.77,.21,ry=-90*i)
            bevel(leg,'gold',x*q,y+.44,z*q,5.76,.61,5.91,.21,ry=-90*i)
            bevel(leg,'rim',x*(q+.19),y,z*(q+.19),.83,.81,.97,.24)
        for d in (-1,1):
            strip(leg,'gold',(x*.64+1.21*d*cos(a),13.3,z*.64+1.21*d*sin(a)),
                  (x*.91+1.21*d*cos(a),6.11,z*.91+1.21*d*sin(a)),.47,.57)
        taper(stand,'iron',(x*.81,6.71,z*.81,1.63),
              (x*.41,8.17,z*.41,1.51),(x*.21,7.71,z*.21,1.49))
        bevel(stand,'gold',x*.41,8.16,z*.41,2.07,1.61,2.11)
    for s in (-1,1):
        strip(stand,'gold',(s*.84,10.74,-12),(s*.84,5.61,-16.61),.43,.46)
        bevel(stand,'rim',s*.76,8.31,-14.74,.56,.63,.63,.23)
    stand.hoop('gold',0,14,-10,2.69,.41,1,8)
    for j in range(8):
        p=arc(0,14,3.25 if j%2==0 else 2.62,j*45,-10.9)
        taper(stand,'rim',(0,14,-10.9,1.6,.96),(*p,.08,.13))
    bevel(stand,'beacon',0,14,-11.45,1.32,.51,1.31,.29,rx=-90)
    # The outer ring carries kite-shaped glass leaves. Each leaf has its own
    # hinge and a golden tip that catches the light when the wheel opens.
    g=stand.joint('cardan',0,37,0)
    g.hoop('dark',0,37,0,17.58,3.41,5.31,28)
    g.hoop('brass',0,37,-2.71,17.91,2.62,1.48,28)
    g.hoop('rim',0,37,-3.49,16.79,.57,.53,28)
    for i in range(36):
        g.box('gold',*arc(0,37,17.94,i*10,-3.53),1.44 if i%3==0 else .81,.37,.34,rz=i*10)
    petals=g.joint('compass',0,37,0)
    for i in range(12):
        a=i*30
        p=arc(0,37,18.74,a,0)
        j=petals.joint('petal'+str(i),*p)
        tip=arc(0,37,31.61,a,0)
        top=arc(0,37,24.4,a+7.91,0)
        low=arc(0,37,24.4,a-7.91,0)
        bevel(j,'brass',*p,3.28,3.31,5.93,rz=a+45)
        bevel(j,'rim',*offset(p,z=-3.09),1.57,1.52,.93,rz=a+45)
        taper(j,'teal',(*p,.43,.42),(*arc(0,37,24.13,a),6.69,.71),
              (*tip,.31,.29),north='lines',south='lines')
        j.path('rim',[p,top,tip,low,p],.36,.61)
        bevel(j,'gold',*tip,1.06,1.11,1.17,.21,rz=a+45)
    globe=g.joint('globe',0,37,0)
    # Swept longitude strips. Follow the sphere's circumference and keep
    # every meridian continuous while the planet turns in the cardan.
    def panel(i,j):
        name=f'astrolabe{i}-{j}'
        def stars(x,y):
            u,v=i*10+x,j*9-y
            if x==0:return 'frost',3 if j%3 else 2
            if y==0 and j%2:return 'frost',3
            if (u*7+v*31)%139==79:return 'beacon',3
            if (u*13+v*23)%59==0:return 'chart',4
            if (u+2*v)%37==0 or (2*u-v)%79==1:return 'chart',3
            if j>3 and (u+v)%38<4:return 'teal',4
            shine=(x//3+y//4+i)%5==0
            if j>5 and x<4:return 'frost',2+int(shine)
            if j<=1:return 'frost',1+int(shine)
            return ('teal' if j>4 else 'sea'),min(4,1+j//3+shine)
        r.texture(name,10,9,stars)
        return name
    for lat in range(8):
        def cap(k):
            a=(k-4)*pi/8
            rad=max(.71,cos(a)*11.71)
            return R(37+11.81*sin(a),rad*.402,.46,.039,0,-rad)
        for lon in range(16):
            cut(globe,'teal',cap(lat),cap(lat+1),ry=22.5*lon,
                pivot=(0,37,0),north=panel(lon,lat))
    bevel(globe,'sea',0,37,0,1.58,23.7,1.58)
    meridian=g.joint('meridian',0,37,0)
    meridian.hoop('brass',0,37,0,14.38,1.51,2.17,26)
    meridian.hoop('rim',0,37,-1.23,14.44,.42,.46,26)
    equator=g.joint('equator',0,37,0)
    equator.hoop('gold',0,37,0,20.36,1.51,2.84,28)
    equator.hoop('brass',0,37,-1.31,20.43,1.43,1.13,28)
    for i in range(12):
        p=arc(0,37,20.49,i*30,0)
        bevel(equator,'brass',*p,2.11,2.81,4.23,.19,rz=i*30)
        bevel(equator,'rim',*offset(p,z=-2.21),1.43,1.77,.67,.21,rz=i*30)
    for i in range(24):
        a=7.5+i*15
        equator.box('brass',*arc(0,37,21.06,a,-.34),.66,4.91,2.71,rz=a,east='ticks')
    for j in (-1,1):
        x=j*18.7
        strip(stand,'gold',(0,19.37,0),(x*.61,25.13,.33),.71,.76)
        strip(stand,'brass',(x*.61,25.13,.33),(x*.87,31.83,.11),.83,1.12)
        bevel(stand,'gold',x*.87,31.83,.11,1.37,2.41,2.83,.27)
    rose=g.joint('north',0,37,-14.5)
    for j in range(8):
        p=arc(0,37,5.76 if j%2==0 else 3.98,j*45,-15)
        taper(rose,'rim',(*rose.point,1.87,.66),(*p,.08,.22))
        taper(rose,'beacon',(*offset(rose.point,z=-.45),.32),(*offset(p,z=-.22),.09))
    bevel(rose,'brass',0,37,-11.03,.68,7.86,.68,.29,rx=-90)
    bevel(rose,'gold',0,37,-15,1.87,1.09,1.87,.29,rx=-90)
    bevel(rose,'flare',0,37,-15.71,.91,.53,.91,.29,rx=-90)
    rose.translate(0,2.16,-1.98)
    equator.translate(0,-.91,0)
    # The arch on top carries the axis. Its crown, spindle and foot
    # distinguish the rotation of the glass from that of the brass.
    taper(g,'brass',(0,54.1,.51,3.77,3.93),(0,54.1,-4.11,3.91,3.71),
          (0,52.3,-7.71,3.43,2.51),(0,48.14,-9.73,2.71,2.21))
    for j in (-1,1):
        taper(g,'gold',(j*1.84,54.69,-3.23,.54),(j*1.67,52.83,-7.73,.54),
              (j*1.24,48.27,-10.41,.47))
    for y,z in ((53.21,-7.84),(50.91,-9.5)):
        bevel(g,'dark',0,y,z,1.31,1.11,1.36,.21)
        bevel(g,'rim',0,y,z-.66,.73,.66,.39,.22)
    bevel(g,'gold',0,48.1,-9.23,4.36,1.23,3.94,.28)
    bevel(g,'brass',0,48.11,-5.31,2.61,1.16,7.43,.24)
    # A real drawtube with countersunk glass and stepped collars.
    scope=stand.joint('scope',-12,46,-6)
    taper(scope,'iron',(-7,41,1,2.51),(*scope.point,3.93))
    def tube(k):return -12-.52*k,46+.36*k,-6-.78*k
    taper(scope,('brass','iron','brass'),(*tube(0),3.41),(*tube(5),3.63),
          (*tube(12.71),4.21),(*tube(18.6),5.77))
    for k,d,h in [(1,4.5,1.39),(3,4.35,.69),(5,4.21,.45),(11.8,4.93,.59),
                  (13.46,5.49,1.23),(16.98,6.17,1.13),(18.47,6.04,.6)]:
        bevel(scope,'rim' if k<4 else 'gold',*tube(k),d,h,d,.3,rx=-68.97,ry=33.69)
    for k,d,h,ink in [(18.84,5.25,.41,'dark'),(19.13,4.54,.27,'sea'),
                       (19.29,3.61,.28,'teal'),(19.48,2.69,.27,'flare')]:
        bevel(scope,ink,*tube(k),d,h,d,.3,rx=-68.97,ry=33.69)
    scope.box('beacon',*offset(tube(19.72),x=.84,y=1.12),.56,.63,.54)
    for k in (13.81,16.37):
        bevel(scope,'brass',*tube(k),5.39,.71,5.47,.27,rx=-68.97,ry=33.69)
    for dx in (-.89,.89):
        strip(scope,'gold',offset(tube(4.81),x=-.3+dx,y=1.73,z=.76),
              offset(tube(12.3),x=-.38+dx,y=1.87,z=.91),.43,.49)
    # A stationary mounting bracket and telescoping sights. The two
    # scored lengths overlap through the entire draw of the plumb line.
    taper(stand,'brass',(-11.31,25.13,.37,1.26),(-17.27,32.01,-1.17,1.74),
          (-18.31,37.73,-6.63,1.87),(-18.31,37.73,-11.31,1.79))
    bevel(stand,'gold',-18.31,37.73,-11.31,2.47,2.26,2.74,.26)
    bob=stand.joint('bob',-17,32,-1)
    line=bob
    for j in range(8):
        y=31-j*2.49
        line=line.joint('line'+str(j),-17,y,-1)
        bevel(line,'brass',-17,y-.81,-1,.71 if j%2 else .93,4.21,.83,.21)
        bevel(line,'gold',-17,y-.6,-1,1.13,1.26,1.19,.21,rz=45)
    bands(line,('brass','rim','gold'),R(4.38,.15,.15,.033,-17,-1),R(9.13,3.64,3.64,1,-17,-1),
          R(9.86,3.69,3.69,1,-17,-1),R(11.38,.98,.98,.23,-17,-1))
    g.translate(0,5.73,0)
    scope.translate(0,5.73,0)
    bob.translate(-1.31,5.73,-10.31)
    # Each hinge turns about its own tangent. When the leaf passes
    # the stand it folds back clear of the base, like a quadrant arm.
    def hinge(i,angle):
        a=i*30
        return angles(product(matrix((0,0,a)),product(matrix((0,-angle,0)),matrix((0,0,-a)))))
    for key,t,walking in [('idle',15,False),('walk',6.37,True)]:
        c=r.clip(key,t,True)
        c.sway(g,(1.83,3.16,2.17),.1,cycles=3)
        c.rot(petals,{j/12:(0,0,j*30) for j in range(13)})
        c.rot(globe,{j/12:(4,-j*30,6) for j in range(13)})
        c.sway(meridian,(4,8,8),.41,(5,63,44),cycles=2)
        c.sway(equator,(3,5,7),.06,(82,1,5),cycles=2)
        c.sway(rose,(3,3,7),.62,cycles=4)
        c.sway(bob,(5,0,4),.08,cycles=7)
        c.sway(scope,(3,5,3),.73,(-4,14,-4),cycles=3)
        for i in range(12):
            def lift(k):
                a=radians(i*30+k*7.5)
                return 4*sin(2*a)+81*min(1,max(0,(-sin(a)-.53)/.31))
            c.rot('petal'+str(i),{k/48:hinge(i,lift(k)) for k in range(49)})
    # Sweep the scope, drop the bob or square the plane of the leaves.
    for name,duration,aim,tilt,turn,plumb,kick in [
        ('m1',1.69,66,11,75,9,3),('m2',1.85,6,18,30,28,-5),
        ('m3',1.91,13,-13,90,17,6),('m4',1.67,-52,-9,-61,8,1),
        ('m5',1.76,21,16,34,-32,-6),('m6',1.87,-23,27,-83,26,5),
        ('cast',1.62,13,-21,63,21,4),('open',1.43,-4,31,51,-9,-4),
        ('die',2.19,-9,57,39,-4,-11)]:
        c=r.clip(name,duration)
        c.attack(g,(0,-aim,11),(tilt,aim,-9),(-3,11,1))
        c.attack(g,(0,3,0),(0,max(-3.7,kick),0),(0,.9,0),move=True)
        # The first and second bearings are sixty degrees apart on
        # Survey's committed horizon. The tube takes aim before the pulse.
        focus=(13,aim,23)
        if name in ('m1','m4'):
            theta=radians(0 if name=='m1' else 60)
            axis=(sin(theta),-.17,-cos(theta))
            focus=angles(align((-.52,.36,-.78),axis))
        c.attack(scope,(-11,-aim,8),focus,(3,9,4),rest=(-4,14,-4))
        cast=name in ('m2','m5')
        c.attack(bob,(5,0,plumb),(0,0,0) if cast else (-9,0,-plumb),rest=(2,0,1))
        for i in range(8):
            c.attack('line'+str(i),(0,.67,0),(0,-1.24 if cast else -.41,0),
                     (0,.54,0),move=True)
        c.attack(petals,(0,0,-turn*.46),(0,0,turn),(0,0,turn*1.31))
        c.attack(globe,(0,turn,0),(-4,-turn,6))
        c.attack(meridian,(3,85,-tilt),(27,46,tilt),rest=(5,63,44))
        c.attack(equator,(82,7,9),(66,-aim,-13),(66,6,7),rest=(82,1,5))
        c.attack(rose,(0,0,-45),(0,0,45))
        c.attack(rose,(0,0,2),(0,0,-5),move=True)
        for i in range(12):
            c.attack('petal'+str(i),hinge(i,44),hinge(i,-18),hinge(i,12))
            c.attack('petal'+str(i),arc(0,0,-3,i*30),arc(0,0,6.53,i*30),move=True)
    return r
