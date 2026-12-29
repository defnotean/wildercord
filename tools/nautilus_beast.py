"""Flooded library carried in a nautilus shell. The two front arms have
real pen and scroll joints. The six free arms curl independently."""
from math import cos, sin, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, arc, offset


def tide_scribe():
    r=Rig('overhaul/tide_scribe',{
        'deep':'030b1a 091127 142039 1d3452 375071',
        'teal':'07182a 0c3246 165065 287587 489da2',
        'sea':'103446 216175 368594 5daaa4 9ccebc',
        'pad':'68453a b48362 dfa881 ffe2ba fff3c9',
        'cream':'825846 b88264 dfb587 f6dfb9 fff7da',
        'white':'a17662 cc9c7b eacaa2 f7e6c9 fffff1',
        'ochre':'502624 874024 ba6e2b ecaa45 ffe18a',
        'gold':'663015 985526 d98b2f f4c653 fff5ae',
        'wood':'281528 462034 693133 994d3e ce8057',
        'lapis':'121b40 1c3264 22478d 3a72c4 6da6e1',
        'turquoise':'066283 17d6df 8effff',
        'star':'50ccda bffffd fffff0',
        'lamp':'ab370c ff9822 fff4a2',
    },{'turquoise':'eyes','star':'eyes','lamp':'glow'})

    def tide(x,y):
        if y==18 or x==0:return 'ochre',2
        if y>=17:return 'lapis',1
        if y>=10 and y+round(2.1*cos((x+1)*.45))>=13:
            return 'lapis',1+(x+y)%3
        d=(x-12)**2+(y-10)**2
        if d<44 and (x-10)**2+(y-11)**2>16 and not (x<11 and y>10):
            return ('white',4) if d>36 and (x+y)%3 else ('lapis',3 if y<8 else 2)
        if (x,y) in [(4,8),(6,3),(11,2),(3,3),(7,6),(10,9),(11,8)]:return 'white',4
        if y>=8 and x>=14 and x+y>25:return 'lapis',2 if x%4 else 1
        return 'cream',3 if y<15 else 2
    def page(x,y):
        if x in (0,19):return 'ochre',2
        if y in (0,28):return 'wood',3
        if y<13:
            if y in (3,5,8,10) and (x*7+y)%8 and 3<=x<17:return 'wood',2+(x%3==0)
            return 'cream',2
        return tide(x,4+y-13)
    r.texture('wave',20,19,tide)
    r.texture('treaty',20,29,page)
    body=r.joint('mantle',0,26,0)
    bands(body,('deep','deep'),R(17.72,8.97,9.18,2.19,0,-1.51),R(23.04,17.13,16.39,4.16,0,-.84),
          R(30.78,19.43,17.78,4.69,0,.21))
    keel(body,'deep',(-5.41,0,24.89,18.71,11.43,.27),(-9.88,0,24.11,13.93,9.03,.28))
    crown=body.joint('carapace',0,30,1)
    # Binding ribs radiate from the library's arch. At the far side
    # the last panel disappears into the raised lip of the whorl.
    bands(crown,'cream',R(26.74,29.69,16.79,4.19,0,1),
          R(31.14,37.47,22.41,6.82,0,1),R(37.18,38.11,25.41,7.42,0,1),
          R(42.73,33.17,22.23,6.51,0,1),R(47.54,25.42,19.54,5.41,0,1),
          R(50.64,14.94,13.84,3.47,0,1),R(51.66,5.01,5.49,1.21,0,1))
    for k,a in enumerate([12,46,80,114,148]):
        cut(crown,'cream',R(42.06,5.83,6.93,.15,0,-9.01),
            R(51.71,11.54,6.21,.21,0,-8.91),rz=a-90,pivot=(0,32.8,0),north='wave')
        cut(crown,'gold',R(41.61,5.62,1.39,.17,0,-12.48),
            R(42.99,6.61,1.67,.23,0,-12.56),rz=a-90,pivot=(0,32.8,0))
    for a in [-5,29,63,97,131,165]:
        strip(crown,'ochre',arc(0,32.8,9.43,a,-12.16),arc(0,32.8,19.6,a,-12.16),
              1.06,1.67,end=(1.22,1.62))
        p=arc(0,32.8,19,a,-12.17)
        bevel(crown,'gold',*p,1.65,1.67,1.84,.21,rz=a-90)
        strip(crown,'gold',p,arc(0,32.8,20,a,1.41),1.16,1.36)
    bevel(crown,'wood',4.41,33.88,-10.42,20.46,10.98,4.63)
    for tier in range(2):
        for i in range(9):
            x=13.31-i*1.89
            material=('deep','lapis','wood','ochre','teal')[(3*i+tier)%5]
            h=2.8+(7*i+tier*2)%6*.25
            crown.box(material,x,29.65+h/2+tier*5,-12.71,1.62,h,1.4)
            crown.box('gold',x,30.42+tier*5,-13.49,1.34,.31,.19)
        bevel(crown,'ochre',5.61,29.42+tier*5,-12.35,19.43,.86,3.2)
    for j in range(4):
        bevel(crown,'wood',j*5.31-2.79,34.13,-13.01,.72,10.11,1.53)
    # Continuous raised nautilus lip. The outer edge fans out of the
    # shell with no hole between the chambers.
    wheel=crown.joint('whorl',-11.19,34.2,-12.8)
    keel(wheel,'cream',(-7.11,-11.19,34.2,17.3,17.9,.31),(-14.2,-11.19,34.2,15.9,15.3,.29))
    def spiral(i):
        return arc(-11.19,34.2,.49+i*.398,-161-i*20.51,-16.47+i*.082)
    for i in range(24):
        p,q=spiral(i),spiral(i+1)
        size=1.39+i*.146
        outer=size+.146
        strip(wheel,'white' if i%5 else 'gold',p,q,size,1.41+i*.14,
              end=(outer,1.55+i*.14),lap=.41)
        strip(wheel,'ochre',offset(p,z=-1.04-i*.069),offset(q,z=-1.11-i*.069),
              .14+i*.007,.19)
    # Amber lamp on the library side, a smaller pendant on the whorl.
    for s,n in SIDES:
        x=s*18.17
        lamp=crown.joint('lamp_'+n,x,32.5,-3)
        if s>0:
            bevel(lamp,'ochre',x,32.06,-3,.71,4.67,.71)
            bevel(lamp,'lamp',x,28.51,-3,2.1,3.05,2.21)
            for y in (26.93,30.12):bevel(lamp,'gold',x,y,-3,2.71,.63,2.81)
            for dx in (-1,1):bevel(lamp,'ochre',x+dx*.93,28.39,-4,.29,3.21,.36)
        else:
            for i in range(4):bevel(lamp,'ochre',x,31.26-i*1.38,-3,.41,1.68,.38,.16,rz=(-1)**i*13)
            bevel(lamp,'gold',x,25.17,-3,1.14,2.71,1.31)
            bevel(lamp,'lapis',x,25.11,-3.68,.67,1.54,.39)
        for x2 in (7.01,13.01):
            bevel(crown,'gold',s*x2,26.91,-7.41,.41,3.71,.49)
            bevel(crown,'lapis',s*x2,24.68,-7.41,.96,1.36,.93)
        bevel(body,'deep',s*3.91,23.93,-9.43,5.29,4.18,2.41,.24,rz=s*19)
        strip(body,'turquoise',(s*2.35,23.01,-10.87),(s*5.07,24.64,-10.79),.59,.69,end=(1.22,.81))
        bevel(body,'star',s*4.11,24.04,-11.29,.53,.68,.27,.18,rz=s*29)
        strip(body,'deep',(s*1.13,24.11,-10.68),(s*6.39,27.08,-10.14),1.06,1.31,end=(1.48,1.73))
    for k,(ink,w) in enumerate((('ochre',4.81),('gold',4.18),('lapis',2.73),('turquoise',1.46))):
        bevel(body,ink,0,29,-13.89-k*.79,w,1.51,w,.17,rx=-90,rz=45)
    for s,n in SIDES:
        for i,curve in enumerate([
            [(1.7,21,-8),(1.93,13.1,-10),(6.5,9.5,-14),(5.29,4.57,-15),(1,4,-15.2),(.9,6.3,-15.6)],
            [(6,20,-4),(8,15,-5),(14,11,-6),(17,13.4,-7),(16,16,-7.3),(14,15.4,-8)],
            [(6.3,22,2),(10,16,4),(19,10,7),(25,11,6),(26.21,15,5),(22.41,16,4)],
            [(7,22,-1),(11,19,-1),(18,18,-3),(22,21,-8),(20,23,-10),(18,21,-11)]]):
            if s>0 and i==0:
                curve=[(1.7,21,-8),(4,13,-11),(10,10,-14),(11.7,6,-14),(9,3.8,-13),(7.7,5.6,-12)]
            curve=[(s*x,y,z) for x,y,z in curve]
            if i==3:
                curve[3:]=[(s*21.9,22.3,-6.33),(s*22.6,23.1,-9.28),(s*21.3,21.2,-10.44)]
            branch=body
            for k,(p,q) in enumerate(zip(curve,curve[1:])):
                width=(4.5,3.71,2.87,2.04,1.42)[k]
                branch=branch.joint(f'arm_{n}_{i}_{k}',*p)
                shade=('deep','teal','teal','sea','sea')[k] if i!=2 else 'deep'
                # Curve every segment through the shared joint tangent.
                # Only the saddle points are built into a moving segment.
                a=curve[max(k-1,0)]
                d=curve[min(k+2,5)]
                points=[]
                for f in (0,.5,1):
                    u=tuple(p0+(q0-p0)*(3*f*f-2*f**3)+(q0-a0)*f*(1-f)**2*.49
                            -(d0-p0)*f*f*(1-f)*.49 for a0,p0,q0,d0 in zip(a,p,q,d))
                    points.append((*u,width-.59*f))
                taper(branch,shade,*points)
                if k:
                    bevel(branch,shade,*p,width*.98,width*.93,width*.98,.29)
                if k and k<4:
                    for u in (.24,.74) if i==0 else (.53,):
                        mid=tuple(v+(w-v)*u for v,w in zip(p,q))
                        bevel(branch,'pad',*offset(mid,z=-.46*width),.48*width,.46,.48*width,.28,rx=-90)
                        bevel(branch,'deep',*offset(mid,z=-.46*width-.27),.22*width,.25,.22*width,.27,rx=-90)
                if k==4 and i<3:
                    taper(branch,shade,(*q,.91),(*offset(q,s*.69,-.71,-.34),.67),
                          (*offset(q,s*1.13,-.36,-.54),.23))
                if k==2 and i==3:
                    item=branch.joint('quill' if s>0 else 'scroll',*q)
                    if s>0:
                        bands(item,'white',R(24.08,1.11,.86,.17,23.83,-8.69),
                              R(29.47,6.96,1.52,.25,25.32,-8.71),
                              R(35.84,5.99,1.39,.19,28.16,-8.49),
                              R(41.86,.33,.54,.11,30.23,-8.39))
                        strip(item,'gold',(18.91,15.12,-9),(25.51,28.01,-9),.85,1.01,end=(1.19,1.13))
                        strip(item,'ochre',(19,15,-9),(20.6,18,-9),.41,.46,end=(1.31,1.26))
                        bevel(item,'turquoise',18.93,14.68,-9,.61,.71,.69,.26,rz=-34)
                        for f in range(8):
                            x,y=23.51+f*.87,24.17+f*2.11
                            w=(2.41,3.17,3.71,4.01,3.72,3.1,2.41,1.37)[f]
                            for side in (-1,1):
                                strip(item,'white',(x,y,-9),(x+w*side+.41,y+2.97+(.17*f),-8.76),
                                      1.79,1.07,end=(.34,.49))
                        strip(item,'cream',(22.91,23.11,-9.51),(30.35,42.31,-9.64),
                              .67,.54,end=(.14,.21))
                    else:
                        bevel(item,'cream',-21.5,14.3,-9,10.7,13,.93,.18,rz=10,north='treaty')
                        for y,x in [(7.9,-20.4),(20.7,-22.6)]:
                            bevel(item,'cream',x,y,-9,12.27,2.31,2.42,.27,rz=10)
                            for side in [-1,1]:
                                bevel(item,'gold',x+side*5.89,y+side*1.05,-9,1.41,3.13,3.12,.23,rz=10)
                        taper(item,'ochre',(-28.51,19.81,-9,.42),(-28.71,15.39,-9,.39),(-28.46,12.17,-9,.31))
                        bevel(item,'gold',-28.46,11.34,-9,.97,2.09,.94)
    for name,duration,speed in [('idle',3.73,1),('walk',1.64,1.41)]:
        c=r.clip(name,duration,True)
        c.sway(body,(0,1.18*speed,0),move=True)
        c.sway(body,(2.7,3.4,3.1),.12)
        c.sway(crown,(-3,1,3.1),.25)
        c.sway(wheel,(0,0,7),.33)
        c.sway('scroll',(5,7,-4),.27)
        c.sway('quill',(6,1,-5),.56)
        for s,n in SIDES:
            c.sway('lamp_'+n,(6,4,8),.64+s*.05)
            for i in range(4):
                for k in range(5):
                    c.sway(f'arm_{n}_{i}_{k}',(3+k*.96,2+k,s*(4.2+k*.86)),i*.18-k*.087+s*.08)
    # A quill flick, two-handed stroke, spiral, surge, ink, flying folios,
    # breaker, dive and the tide call. Offsets are in model pixels.
    for name,t,pitch,yaw,roll,lift,pen,scroll in [
        ('m1',1.37,12,-18,8,1,56,-9),('m2',1.51,16,28,-12,3,-48,22),
        ('m3',1.88,6,14,23,4,31,37),('m4',1.43,28,9,4,3,19,-21),
        ('m5',1.44,39,-7,6,3,-15,24),('m6',1.67,11,19,-13,2,-11,66),
        ('m7',1.75,29,-8,-8,6,32,39),('m8',1.86,52,23,0,6,-13,-14),
        ('m9',2.06,14,0,0,4,73,67),('cast',1.63,8,-25,6,3,34,48),
        ('open',1.66,-14,2,-5,-3,-18,-6),('die',1.8,-35,22,23,-9,-19,-13)]:
        c=r.clip(name,t)
        c.attack(body,(pitch,-yaw,roll),(-pitch*.71,yaw,-roll*.61),(-7,2,0))
        c.attack(body,(0,lift,2),(0,-.35*lift,-3),(0,-.76,0),move=True)
        c.attack(crown,(-11,2,-roll),(16,0,roll*.67))
        c.attack(wheel,(0,0,-17),(0,0,43))
        c.attack('quill',(0,16,pen*.7),(42,-31,-pen),(27,-4,-5))
        c.attack('scroll',(-13,-7,-scroll*.4),(33,35,scroll*.5))
        for s,n in SIDES:
            liftArm=scroll if s<0 else pen
            c.attack('lamp_'+n,(17,-5,s*12),(-24,9,s*19))
            for i in range(4):
                k=liftArm if i==3 else 12+i*6
                c.attack(f'arm_{n}_{i}_0',(-k*.68,-s*k*.32,s*k*.58),(k,s*26,-s*k*.4))
                c.attack(f'arm_{n}_{i}_2',(-8,-s*17,14*s),(31,s*k*.44,-25*s),at=.61)
                c.attack(f'arm_{n}_{i}_4',(7,15*s,12*s),(33,-11*s,-26*s),at=.67)
    return r
