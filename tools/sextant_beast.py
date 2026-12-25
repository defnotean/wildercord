"""The surveyor. A gimballed meridian, hand-cut tide charts on a
glass planet and twelve compass leaves on an independent brass wheel."""
from math import pi, cos, sin
from rig_art import Rig, ZERO, SIDES, arc, offset


def glass_cartographer():
    r=Rig('overhaul/glass_cartographer',{
        'dark':'1d121c 261924 32242a 503327 80502d',
        'iron':'1d2027 30303a 534144 84614a bb8f61',
        'brass':'48211b 77422b 985e33 c98845 efa960',
        'gold':'79351b a65820 d18830 f8be5a fde497',
        'rim':'9a5229 b77b34 ecab4d ffda78 fff8c0',
        'sea':'032339 0d3444 0e5360 197f81 3ab3a8',
        'teal':'0d3d4d 195864 247b80 42b1a9 84ddcc',
        'chart':'10495e 1f888b 50c0ae 8ee0bc dbffc9',
        'beacon':'b8641e fcc962 fffed2',
        'flare':'15a9ac 35dfde c2fffe',
    },{'beacon':'eyes','flare':'glow'})
    def glass(x,y):
        if x==y and 4<=x<=9 or x+y==15 and x>6:return 'flare',2
        if (x+3*y)%41==2:return 'beacon',2
        if (x+2*y)%17==5 or x in (1,15):return 'chart',3
        if x*y%11==0 or (x*5+y)%6==0:return 'teal',3
        return 'sea',2+(x+y)%2
    r.texture('lines',17,17,glass)
    stand=r.root.joint('stand',0,0,0)
    stand.box('dark',0,8,0,8,13,8)
    stand.box('brass',0,12,0,14,4,13)
    stand.box('iron',0,14.72,0,16,3,16)
    stand.box('gold',0,16,0,17,1.71,17)
    stand.box('dark',0,18.8,0,9,4.5,9)
    stand.box('brass',0,20,0,12,2.61,11)
    stand.hoop('rim',0,14,-8.44,3.26,.92,1.45,n=8)
    stand.box('teal',0,14,-9,3.86,3.86,2,rz=45)
    stand.box('beacon',0,14,-10.34,2.19,2.19,1.16,rz=45)
    for i in range(3):
        a=2*pi*i/3
        x,z=15*sin(a),-15*cos(a)
        leg=stand.joint('foot'+str(i),x*.37,14,z*.37)
        leg.beam('brass',leg.point,(x,2,z),4.33,4.31)
        leg.beam('gold',(x*.44,14.2,z*.44),(x*1.06,3.31,z*1.06),1.5,1.62)
        leg.box('dark',x,2,z,7.46,4.06,6,ry=-120*i)
        leg.box('rim',x,3.26,z,7.9,1.15,6.41,ry=-120*i)
        leg.box('brass',x,1.32,z,9.73,2.64,7.05,ry=-120*i)
        leg.box('iron',x*.55,13,z*.55,4.87,4.47,4.77,ry=-120*i)
        leg.box('gold',x*.75,13,z*.75,3.18,3.11,3.48,ry=-120*i,rz=45)
    # The outer ring carries kite-shaped glass leaves. Each leaf has its own
    # hinge and a golden tip that catches the light when the wheel opens.
    g=stand.joint('cardan',0,37,0)
    g.hoop('dark',0,37,0,16.65,3.7,5.15,24)
    g.hoop('brass',0,37,-2.33,17.3,2.6,2.22,24)
    g.hoop('rim',0,37,-3.49,16.55,.69,.62,24)
    petals=g.joint('compass',0,37,0)
    for i in range(12):
        a=i*30
        p=arc(0,37,18,a,0)
        j=petals.joint('petal'+str(i),*p)
        tip=arc(0,37,28.1,a,0)
        top=arc(0,37,22.2,a+7,0)
        low=arc(0,37,22.2,a-7,0)
        j.box('brass',*p,4.16,4.1,6.37,rz=a+45)
        j.box('rim',*offset(p,z=-3.47),2.82,2.82,1.32,rz=a+45)
        j.box('teal',*arc(0,37,22.3,a,0),5.17,5.17,1.12,rz=a+45,north='lines')
        j.box('chart',*arc(0,37,24.36,a,0),4.26,2.71,1.19,rz=a)
        j.path('rim',[p,top,tip,low,p],.52,.67)
        j.beam('flare',offset(p,z=-.59),offset(tip,z=-.59),.53,.46)
        j.box('gold',*tip,1.72,1.72,1.72,rz=a+45)
    globe=g.joint('globe',0,37,0)
    globe.box('sea',0,37,0,17.71,18.21,18.14,ry=45,north='lines',east='lines')
    for i in range(7):
        y=(i-3)*3.72
        w=[11.2,18.3,23.2,24.14,23.2,18.3,11.2][i]
        globe.box('teal',0,37+y,0,w,4.06,w*.78,north='lines',south='lines')
        globe.box('sea',0,37+y,0,w*.81,3.81,w,north='lines',south='lines',west='lines',east='lines')
    meridian=g.joint('meridian',0,37,0)
    meridian.hoop('brass',0,37,0,15.47,2.31,3,22)
    meridian.hoop('rim',0,37,-1.52,15.64,.94,.87,22)
    equator=g.joint('equator',0,37,0)
    equator.hoop('gold',0,37,0,19.51,2.1,3,24)
    equator.hoop('brass',0,37,-1.5,19.65,1.75,.8,24)
    for i in range(12):
        p=arc(0,37,19.74,i*30,0)
        equator.box('brass',*p,3.42,3.42,4.16,rz=i*30)
        equator.box('rim',*offset(p,z=-2.3),2.19,2.19,1.33,rz=i*30+45)
    rose=g.joint('north',0,37,-14.5)
    for j in range(8):
        p=arc(0,37,8.42 if j%2==0 else 6.15,j*45,-15)
        rose.beam('gold',rose.point,p,1.15,.71)
        rose.beam('beacon',offset(rose.point,z=-.68),offset(p,z=-.68),.47,.51)
    rose.box('rim',0,37,-15.62,4.84,4.84,2.65,rz=45)
    rose.box('sea',0,37,-17,3.42,3.42,.9,rz=45)
    rose.box('flare',0,37,-17.65,2.13,2.13,.83,rz=45)
    rose.translate(0,1.76,-2.53)
    equator.translate(0,-3.54,0)
    scope=stand.joint('scope',-12,46,-6)
    scope.beam('dark',(-7,41,1),scope.point,5)
    scope.beam('brass',scope.point,(-23,52,-18),5.3)
    scope.beam('iron',(-17,49,-12),(-24,53,-19),6.16)
    for k in [0,1,2,4,6]:
        p=(-14-k*1.45,47+k*.81,-8-k*1.54)
        scope.box('rim' if k%2 else 'gold',*p,7,7,1.74,rx=21,ry=43)
    scope.box('brass',-24,53,-19.2,8.53,8.5,3.72,rx=21,ry=43)
    scope.box('rim',-25.22,53.68,-20.65,7.45,7.43,2.43,rx=21,ry=43)
    scope.box('teal',-26.03,54.12,-21.48,5.63,5.63,1.4,rx=21,ry=43)
    scope.box('flare',-26.56,54.32,-21.95,4.45,4.4,1,rx=21,ry=43)
    bob=stand.joint('bob',-17,32,-1)
    bob.box('brass',-17,22,-1,.68,20,.66)
    for y in [27,21,16,12]:bob.box('gold',-17,y,-1,1.73,1.73,1.73,rz=45)
    bob.box('brass',-17,9,-1,4.24,4.24,4.24,rz=45)
    bob.box('rim',-17,9.1,-1,5.91,1.07,5.87)
    bob.box('beacon',-17,6,-1,1.39,4.51,1.37)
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
