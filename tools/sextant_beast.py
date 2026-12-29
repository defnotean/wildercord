"""The surveyor. A gimballed meridian, hand-cut tide charts on a
glass planet and twelve compass leaves on an independent brass wheel."""
from math import pi, cos, sin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, arc, offset


def glass_cartographer():
    r=Rig('overhaul/glass_cartographer',{
        'dark':'1d121c 261924 32242a 503327 80502d',
        'iron':'1d2027 30303a 534144 84614a bb8f61',
        'brass':'42241b 673b27 875733 b88144 efb775',
        'gold':'794122 ac6a2b cd8f40 efb95b ffe9a4',
        'rim':'a65a29 c97e39 efb052 ffdf8e fff8c4',
        'sea':'01182c 062c41 0b4b5c 126776 308995',
        'teal':'0e3d4f 175365 297686 58a7ae 95d9d3',
        'chart':'235866 318e97 64b3ad a5d9cc ecfce4',
        'beacon':'b8641e fcc962 fffed2',
        'flare':'15a9ac 35dfde c2fffe',
    },{'beacon':'eyes','flare':'glow'})
    def glass(x,y):
        # A broken chain of stars in each glass pennant.
        if (x,y) in [(1,1),(5,6),(7,3),(10,7),(4,9)]:return 'beacon',3
        if y==x-3 or (x+y==10 and x>5):return 'chart',4
        if (19*x+33*y)%43==2:return 'chart',4
        return 'teal',2+(x+y//3)%8//7+(x<2)
    r.texture('lines',12,12,glass)
    def legs(x,y):
        if x==3 and 1<y<16:return 'gold',2+y%3//2
        if y in (0,16) or x in (0,6):return 'iron',2
        return 'brass',2-((x+y)%7==2)
    r.texture('fret',7,17,legs)
    stand=r.root.joint('stand',0,0,0)
    bands(stand,('brass','dark','iron','gold','dark','brass'),
          R(10,8,8,2),R(12.3,17,17,4.72),R(13,18,18,5),
          R(15.24,18,18,5),R(16,18.11,18.11,5.1),R(18.8,9,9,2.5),R(21,13,13,3))
    bevel(stand,'gold',0,18.9,0,11,1.02,11,.29)
    for i in range(3):
        a=2*pi*i/3
        x,z=15.67*sin(a),-15.67*cos(a)
        leg=stand.joint('foot'+str(i),x*.37,14,z*.37)
        taper(leg,'brass',(*leg.point,2.91,3.33),(x,2,z,4.26,3.55),north='fret',south='fret')
        taper(leg,'iron',(x*.41,14.2,z*.41,1.62),(x*1.07,3.31,z*1.07,2.81),north='fret')
        for height,ink,w,h,d in [(1,'brass',8.9,2,7.14),(2.61,'dark',7,1.52,5.31),
                             (3.63,'rim',6.37,.87,4.94),(4.47,'brass',5.96,1.26,4.74)]:
            bevel(leg,ink,x,height,z,w,h,d,.13,ry=-120*i)
        bevel(leg,'iron',x*.56,13,z*.56,4.87,4.47,4.77,ry=-120*i)
        bevel(leg,'gold',x*.74,13,z*.74,3.18,3.11,3.48,ry=-120*i,rz=45)
        y=2*pi*(i+1)/3
        u,w=11*sin(y),-11*cos(y)
        taper(stand,'iron',(x*.7,7,z*.7,1.48),((u+x*.7)*.5,9,(w+z*.7)*.5,1.34),(u,7,w,1.48))
        bevel(stand,'gold',(u+x*.7)*.5,9,(w+z*.7)*.5,2.02,1.76,2.02)
    stand.hoop('gold',0,14,-10,2.69,.41,1,8)
    for j in range(8):
        p=arc(0,14,3.25 if j%2==0 else 2.62,j*45,-10.9)
        taper(stand,'rim',(0,14,-10.9,1.6,.96),(*p,.08,.13))
    bevel(stand,'beacon',0,14,-11.45,1.32,.51,1.31,.29,rx=-90)
    # The outer ring carries kite-shaped glass leaves. Each leaf has its own
    # hinge and a golden tip that catches the light when the wheel opens.
    g=stand.joint('cardan',0,37,0)
    g.hoop('dark',0,37,0,16.61,2.51,4.23,28)
    g.hoop('brass',0,37,-2.19,17.13,2.22,1.03,28)
    g.hoop('rim',0,37,-2.75,16.34,.39,.36,28)
    for i in range(36):
        g.box('gold',*arc(0,37,17.04,i*10,-2.84),1.3 if i%3==0 else .73,.3,.27,rz=i*10)
    petals=g.joint('compass',0,37,0)
    for i in range(12):
        a=i*30
        p=arc(0,37,18,a,0)
        j=petals.joint('petal'+str(i),*p)
        tip=arc(0,37,29.29,a,0)
        top=arc(0,37,23.2,a+7.59,0)
        low=arc(0,37,23.2,a-7.59,0)
        bevel(j,'brass',*p,3.28,3.31,5.93,rz=a+45)
        bevel(j,'rim',*offset(p,z=-3.09),1.57,1.52,.93,rz=a+45)
        taper(j,'teal',(*p,.43,.42),(*arc(0,37,23.06,a),6.03,.68),
              (*tip,.31,.29),north='lines',south='lines')
        j.path('rim',[p,top,tip,low,p],.34,.41)
        j.box('gold',*tip,1.01,1.03,1.05,rz=a+45)
    globe=g.joint('globe',0,37,0)
    # Swept longitude strips. Follow the sphere's circumference and keep
    # every meridian continuous while the planet turns in the cardan.
    def panel(i,j):
        name=f'astrolabe{i}-{j}'
        def stars(x,y):
            u,v=i*10+x,j*9-y
            if x==0:return 'chart',4 if j%3 else 3
            if y==0 and j%2:return 'teal',4
            if (u*7+v*31)%139==79:return 'beacon',3
            if (u*13+v*23)%59==0:return 'chart',4
            if (u+2*v)%61==0:return 'chart',2
            if j>3 and (u+v)%38<4:return 'teal',4
            shine=(x//3+y//4+i)%5==0
            return ('teal' if j>4 else 'sea'),min(4,1+j//3+shine)
        r.texture(name,10,9,stars)
        return name
    for lat in range(8):
        def cap(k):
            a=(k-4)*pi/8
            rad=max(.63,cos(a)*11.13)
            return R(37+11.24*sin(a),rad*.402,.46,.039,0,-rad)
        for lon in range(16):
            cut(globe,'teal',cap(lat),cap(lat+1),ry=22.5*lon,
                pivot=(0,37,0),north=panel(lon,lat))
    bevel(globe,'sea',0,37,0,1.58,22.45,1.58)
    meridian=g.joint('meridian',0,37,0)
    meridian.hoop('brass',0,37,0,14.38,1.39,1.61,26)
    meridian.hoop('rim',0,37,-.92,14.44,.42,.46,26)
    equator=g.joint('equator',0,37,0)
    equator.hoop('gold',0,37,0,19.51,1.12,2.06,28)
    equator.hoop('brass',0,37,-.93,19.65,1.05,.82,28)
    for i in range(12):
        p=arc(0,37,19.74,i*30,0)
        equator.box('brass',*p,1.64,2.34,2.86,rz=i*30)
        equator.box('rim',*offset(p,z=-1.53),.87,1.55,.71,rz=i*30)
    rose=g.joint('north',0,37,-14.5)
    for j in range(8):
        p=arc(0,37,5.76 if j%2==0 else 3.98,j*45,-15)
        taper(rose,'rim',(*rose.point,1.87,.66),(*p,.08,.22))
        taper(rose,'beacon',(*offset(rose.point,z=-.45),.32),(*offset(p,z=-.22),.09))
    bevel(rose,'brass',0,37,-11.03,.68,7.86,.68,.29,rx=-90)
    bevel(rose,'gold',0,37,-15,1.87,1.09,1.87,.29,rx=-90)
    bevel(rose,'flare',0,37,-15.71,.91,.53,.91,.29,rx=-90)
    rose.translate(0,1.26,-1.98)
    equator.translate(0,-3.54,0)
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
    bob=stand.joint('bob',-17,32,-1)
    for j in range(11):
        bevel(bob,'brass',-17,31-j*1.89,-1,.71 if j%2 else 1.19,2.39,.96)
    for y in [27,21,16,12]:bob.box('gold',-17,y,-1,1.02,1.07,1.02,rz=45)
    bands(bob,('brass','rim','gold'),R(4.38,.15,.15,.033,-17,-1),R(9.13,3.64,3.64,1,-17,-1),
          R(9.86,3.69,3.69,1,-17,-1),R(11.38,.98,.98,.23,-17,-1))
    for key,t,walking in [('idle',15,False),('walk',6.37,True)]:
        c=r.clip(key,t,True)
        c.sway(g,(3,5,3),.1,cycles=3)
        c.rot(petals,{j/12:(0,0,j*30) for j in range(13)})
        c.rot(globe,{j/12:(4,-j*30,6) for j in range(13)})
        c.sway(meridian,(11,13,22),.41,(8,68,2),cycles=2)
        c.sway(equator,(6,7,13),.06,(68,1,-8),cycles=2)
        c.sway(rose,(3,3,7),.62,cycles=4)
        c.sway(bob,(9,0,14),.08,cycles=7)
        c.sway(scope,(8,11,7),.13,cycles=3)
        for i in range(12):c.sway('petal'+str(i),(5,9,4),i/12,cycles=3)
    # Sweep the scope, drop the bob or square the plane of the leaves.
    for name,duration,aim,tilt,turn,plumb,kick in [
        ('m1',1.69,66,11,75,9,3),('m2',1.85,6,18,30,28,-5),
        ('m3',1.91,13,-13,90,17,6),('m4',1.67,-52,-9,-61,8,1),
        ('m5',1.76,21,16,34,-32,-6),('m6',1.87,-23,27,-83,26,5),
        ('cast',1.62,13,-21,63,21,4),('open',1.43,-4,31,51,-9,-4),
        ('die',2.19,-9,57,39,-4,-11)]:
        c=r.clip(name,duration)
        c.attack(g,(0,-aim,11),(tilt,aim,-9),(-3,11,1))
        c.attack(g,(0,3,0),(0,kick,0),(0,.9,0),move=True)
        c.attack(scope,(-11,-aim,8),(13,aim,23))
        c.attack(bob,(23,0,plumb),(-19,0,-plumb),at=.61)
        c.attack(bob,(0,6,0),(0,-3.2,-2),move=True)
        c.attack(petals,(0,0,-turn*.46),(0,0,turn),(0,0,turn*1.31))
        c.attack(globe,(0,turn,0),(-4,-turn,6))
        c.attack(meridian,(3,85,-tilt),(27,46,tilt),rest=(7,68,4))
        c.attack(equator,(82,7,9),(66,-aim,-13),(66,6,7),rest=(68,1,-8))
        c.attack(rose,(0,0,-45),(0,0,45))
        c.attack(rose,(0,0,2),(0,0,-5),move=True)
        for i in range(12):
            c.attack('petal'+str(i),(0,41,-18),(0,-25,15))
            c.attack('petal'+str(i),arc(0,0,-3,i*30),arc(0,0,6.53,i*30),move=True)
    return r
