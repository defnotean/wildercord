"""A fallen foundry, walking on the knuckles of two crucibles."""
from math import pi,cos,sin,degrees
from rig_art import Rig,SIDES,ZERO,offset,backhand


def giant_colossus():
    r=Rig('overhaul/giant_colossus',{
        'pitch':'0e0913 180f1b 231720 32202c 462934',
        'stone':'130e1c 201921 32242c 54404a 70525b',
        'scoria':'1c1222 302432 483440 62464b 8f6660',
        'ash':'201826 3b303b 55434b 71545a a8776e',
        'rim':'2b111a 4b1c1f 8b2d20 bf4927 e77334',
        'trunk':'1e1117 3b1d19 633322 884125 b7753d',
        'log':'47201e 733422 9f562d d5894a e8ac6e',
        'brass':'391c15 733915 ad6328 de9641 ffd26a',
        'gilt':'6b3420 8f512b db8c3f fbc453 fffe91',
        'ember':'a81508 cd2408 eb3805 ff5108 ff7e0c',
        'vein':'d72903 ec4003 fe6410 ff9921 ffc924',
        'metal':'d53504 ff6303 ffac18 ffe25a fff686',
        'gold':'eb4707 ff8813 ffd13c fff393 fffecd'
    },{'ember':'glow','vein':'glow','metal':'glow','gold':'eyes'})

    def crack(x,y):
        a=(2,2,3,3,4,5,5,6,5,5,4,4,3,3,4,5)[y]
        if x==a:return 'vein',3 if y%3==1 else 1
        if x==a+1:return 'ember',2
        if abs(x-a)<3:return 'rim',2
        return 'stone',2+(x+y*3)%2-(y>13)
    r.texture('cooling',10,16,crack)

    def lake(x,y):
        d=((x-15.5)**2+(y-15.5)**2)**.5
        if d>16:return 'pitch',2
        if d>14:return 'ember',1
        w=(x//3+int(d)*2+y//4+3*(x//5))%9
        return ('vein' if w<3 else 'metal',1+w%4)
    r.texture('melt',32,32,lake)

    def basalt(j,p,q,w,hot=False):
        j.beam('scoria' if hot else 'stone',p,q,w,w*.95,lap=1.1,north='cooling' if hot else 'scoria')
        j.beam('ash',offset(q,y=-1),offset(q,y=1),w+.41,w+.3)
    hips=r.root.joint('foundation',0,19,4)
    torso=hips.joint('basin',0,24,3)
    neck=torso.joint('brow',0,36,-12)
    jaw=neck.joint('jaw',0,31,-14)
    hips.box('pitch',0,20,5,23,14,16)
    hips.box('rim',0,25,3,16,16,15)
    torso.box('ember',0,34,-1,34,23,21)
    torso.box('pitch',0,34,3,36,20,27)
    torso.box('stone',0,32,-9,28,17,12,rx=-13)
    # Exposed caldera. A central pool, deep lining and two
    # broken rims, canted down towards the tiny inset face.
    well=torso.joint('crater',0,41,2)
    well.box('pitch',0,42,2,25,9,25)
    well.box('ember',0,47,2,24,3,24,up='melt')
    well.box('vein',0,49.3,2,19,2.6,19,up='melt')
    for i in range(16):
        a=i*pi/8
        x,z=sin(a),-cos(a)
        h=(-2,0,2,5,4,6,9,7,8,11,6,8,6,3,3,0)[i]
        # Flaring, scorched inner wall. Only core and fissures glow.
        well.box('ember',x*13,46+h*.35,2+z*13,5.29,5+h*.56,3,ry=-degrees(a))
        well.beam('stone',(x*12.5,37,2+z*12.5),(x*16,49+h,2+z*16),5.74,5.35,
                  north='cooling' if i in (1,3,9,14) else 'scoria')
        well.box('ash' if i%3==0 else 'scoria',x*15.95,49+h,2+z*15.95,5.96,2.43,5.71,ry=-degrees(a))
        if i%2:
            well.box('ember',x*16.32,50+h,2+z*16.32,.82,.72,4.48,ry=-degrees(a))
    # Low coal mask beneath a heavy uneven overhang.
    neck.box('pitch',0,35,-15,16,13,9,-8)
    neck.box('rim',0,37,-18.9,13,6,4)
    neck.box('pitch',0,33,-20,9,4,3)
    neck.box('stone',0,35,-22,4.04,4.3,2.4,-16)
    neck.box('scoria',0,40.4,-20.1,7,4.19,5.95,-12)
    neck.box('ash',0,42.51,-19.9,6.66,.9,5.8)
    jaw.box('ember',0,31,-20,9,1.4,2.8)
    jaw.box('stone',0,29.57,-20,9,2.41,4,-7)
    jaw.box('rim',0,26,-17,6,6,6,15)
    for s,n in SIDES:
        neck.box('vein',s*4.65,37,-21.5,5.48,2.68,1.71,rz=s*16)
        neck.box('gold',s*3.72,37,-22.44,2.32,1.67,.65,rz=s*13)
        neck.box('stone',s*6.96,40.79,-19.66,8.57,4.52,6.89,rx=-11,ry=s*-11,rz=s*13)
        neck.box('ash',s*6.96,43.16,-19.41,8.73,1.29,6.81,ry=-s*11,rz=s*13)
        neck.beam('scoria',(s*7,36,-19.58),(s*8.5,29,-20),3.6,4)
        neck.box('ash',s*3,34,-21.65,3.31,2.7,2.56,rz=s*15)
        jaw.beam('rim',(s*4,31,-18),(s*2.8,24,-16),2.8,3.58)
        jaw.box('stone',s*3.87,30.71,-21.07,1.77,2.75,2.1)
        for i in range(3):
            z=-8+i*9
            torso.beam('stone',(s*(8+i),24,z),(s*19,39,z-2),9,9,lap=2,
                       north='cooling' if i!=1 else 'scoria')
            torso.beam('trunk',(s*10,34,z),(s*(21+i),47,z+1),4.09,6.31,up='log')
        thigh=hips.joint('thigh_'+n,8*s,19,6)
        shin=thigh.joint('hock_'+n,12*s,11,3)
        thigh.beam('pitch',(7*s,20,5),(12*s,11,3),12,13)
        thigh.beam('trunk',(9*s,19,0),(14*s,12,-2),7,7,up='log')
        thigh.beam('stone',(11*s,20,6),(15*s,10,5),6,10)
        shin.beam('stone',(12*s,13,3),(13*s,5,8),9,10,north='cooling')
        shin.box('pitch',13*s,4,6,13,7,16)
        for i in range(3):
            shin.box('scoria',s*(8.6+i*4.41),2.73,-1+(i-1)**2,4.42,5.42,7.4,rx=16)
        vent=torso.joint('foundry_'+n,20*s,40,1)
        base=(20*s,41,2)
        lip=(25*s,54,2)
        vent.beam('ember',base,lip,8,8)
        vent.beam('stone',offset(base,z=-4.5),offset(lip,z=-4.5),.93,1.58)
        for i in (-1,1):
            vent.beam('metal',offset(base,x=i*1.8,z=-4.18),offset(lip,x=i*1.8,z=-4.18),2.81,1.38)
            for j in (-1,1):
                vent.beam('stone',offset(base,x=i*4,z=j*4),offset(lip,x=i*4,z=j*4),2.1)
        vent.box('scoria',*lip,12,4.25,12,rz=-s*22)
        vent.box('pitch',s*25.61,55.89,2,8,1.18,8,rz=-s*22)
        vent.box('ember',s*25.91,56.65,2,6,.64,6,rz=-s*22)
        arm=torso.joint('bicep_'+n,s*19,36,0)
        elbow=arm.joint('pillar_'+n,s*28,24,-6)
        fist=elbow.joint('crucible_'+n,s*24,14,-16)
        arm.beam('ember',(21*s,39,0),(28*s,22,-7),15,15)
        arm.box('stone',s*22,39,-1,16,10,17,-11,-12*s,-17*s)
        arm.box('scoria',s*23,42,-2,14,8,15,6,0,-11*s,north='cooling')
        for i in range(3):
            x=s*(15+5.6*i)
            arm.beam('trunk',(x,37,-9),(x+4*s,47,-8),4.51,6,up='log')
            arm.beam('log',(x+1.65*s,40,-12.27),(x+4*s,47,-11),.9,1.15)
            arm.beam('scoria',(x+5*s,24,-14),(x,37-i,-8),4.89,7.42,north='cooling' if i==2 else 'stone')
        elbow.beam('ember',(28*s,26,-5),(24*s,13,-16),16,16)
        elbow.box('pitch',s*29,21,-7,16,15,15,21,0,-13*s)
        for i in range(4):
            x=s*(17.5+4.83*i)
            basalt(elbow,(x,14,-23),(x+3.1*s,26+(i%2)*3,-14),4.41,i==1)
            if i>1:
                elbow.beam('trunk',(x,18,-5),(x+5.42*s,32,-6),4.6,6,up='log')
        # A brass binding below each wrist, with raised rivets.
        fist.box('pitch',24*s,11,-17,20,11,22)
        fist.box('brass',24*s,13.25,-17,21,5,23)
        for y in (11,15.42):
            fist.box('gilt',24*s,y,-17,21.52,1,23.52)
        for x in (16,21.5,27,32.5):
            fist.box('gilt',x*s,13.21,-29.1,2.37,2.38,1.87,rz=10*s)
        for z in (-25,-19,-13,-8):
            fist.box('brass',s*34.81,13.22,z,2,2.47,2.47)
        fist.box('ember',24*s,6.47,-19,18,8,18)
        for i in range(4):
            x=s*(16.95+i*4.91)
            k=abs(i-1.5)
            fist.box('stone',x,5.68,-23+k,4.44,10.24,13,8,0,s*(i-1.5)*2,
                     north='cooling' if i==2 else 'scoria')
            fist.box('scoria',x,8.68,-29+k,4.38,3.5,4,9,0,0)
            fist.box('pitch',x,3.71,-28+k,4.33,4.8,4,19,0,0,north='stone')
        fist.box('scoria',s*15,7,-16,5,8,10,13,s*17,-13*s)
    foundry_motion(r)
    backhand(r,'m2','m28')
    return r


def foundry_motion(r):
    for step in (False,True):
        c=r.clip('walk' if step else 'idle',1.93 if step else 4.25,True)
        c.sway('foundation',(1.7,6,3.6) if step else (1,0,.31))
        c.sway('basin',(-2.17,-10,-1.4) if step else (1.31,1.47,.47),.18)
        c.sway('brow',(2,5,1),.41)
        c.sway('crater',(1.62,.91,.3),.22,(-17,0,0))
        c.sway('jaw',(4.7,0,0),.46,(-5,0,0))
        for s,n in SIDES:
            phase=.5 if s==1 else 0
            c.sway('bicep_'+n,(19,3*s,3*s) if step else (-.84,1.7*s,s*.78),phase)
            c.sway('pillar_'+n,(-12,0,-2*s) if step else (-.9,-s*1.62,s*.81),phase+.17)
            c.sway('crucible_'+n,(-18,0,-2*s) if step else (1,-s,s),phase-.09)
            c.sway('thigh_'+n,(-25,0,3*s) if step else (-1.41,-s*.53,.71),phase)
            c.sway('hock_'+n,(18,s,-2*s) if step else (1,0,-.71),phase+.17)
            c.sway('foundry_'+n,(3,s*1.41,s*2),phase+.28)
            if step:
                for limb,delta in [('bicep_',1),('thigh_',-1)]:
                    c.move(limb+n,{i/16:(0,max(0,delta*s*cos(i*pi/8))*5,-2.4*delta*s*sin(i*pi/8))
                                     for i in range(17)})
    # Weight over the pivots, shoulder lead, arm at lift and
    # impact, backhand twist, squat and vent opening angles.
    motions={
        'cast':(-6,13,0,8,26,4,-28),'open':(5,-21,0,2,-8,9,17),
        'die':(17,-33,-1,32,-29,6,37),
        'm1':(9,-14,-1,19,8,5,3),'m2':(0,3,1,78,46,54,8),
        'm3':(21,-6,1,122,29,22,-8),'m4':(12,-9,0,30,10,4,-23),
        'm5':(-6,4,-1,-14,65,22,-2),'m6':(8,14,-1,59,94,11,-4),
        'm7':(13,-20,-1,34,28,23,13),'m8':(29,-11,0,117,8,4,11),
        'm9':(-12,-18,0,8,7,0,16),'m10':(-5,6,0,-21,22,0,-21),
        'm11':(-8,21,0,-4,61,4,-36),'m12':(-14,24,0,12,53,7,18),
        'm13':(18,-12,1,126,15,19,12),  # foundry press, left / right / both
        'm14':(15,-11,-1,114,16,11,8),
        'm15':(31,-13,0,124,19,6,22),
        'm16':(-8,13,-1,48,-8,29,-23),  # tapping runnels
        'm17':(3,-4,1,54,22,24,-19),
        'm18':(14,-14,0,19,-4,6,-26),
        'm19':(-4,4,1,-19,62,26,-4),    # piston rush
        'm20':(1,7,-1,-31,58,22,4),
        'm21':(-10,17,0,5,74,0,-9),
        'm22':(-6,4,0,9,36,2,-28),     # chimney volleys
        'm23':(17,-9,1,74,22,11,-24),
        'm24':(-10,15,0,31,91,4,-31),
        'm25':(14,4,1,58,39,59,8),     # mill wheel
        'm26':(8,3,-1,65,51,62,13),
        'm27':(27,-15,0,88,4,3,15)
    }
    for name,(lean,bow,lead,raise_arm,drive,yaw,vents) in motions.items():
        c=r.clip(name,1.95)
        dead=name=='die'
        wind=lead*yaw
        c.attack('foundation',(lean*.36,-wind*.36,lead*4),(bow*.49,wind*.43,-lead*8 if not dead else 72),
                 (bow*.22,wind*.19,3*lead if not dead else 81))
        c.attack('basin',(lean*.64,-wind*.64,-lead*7),(bow*.51,wind*.57,lead*7),
                 (bow*.37,wind*.27,-2*lead))
        c.attack('root',(0,1,-.14),(0,-6 if dead else -2 if bow<-8 else .4,-3.2 if drive>45 else -.74),
                 (0,-5 if dead else -1,-1),move=True)
        c.attack('brow',(-lean*.67,wind*.46,lead*5),(-bow*.37,-wind*.48,-lead*4),
                 (7,-wind*.15,lead*3))
        c.attack('jaw',(-6,0,0),(-31 if not lead else -14,0,0),(-18,0,0))
        c.attack('crater',(-6 if vents>=0 else -21,-wind*.31,lead*6),
                 (-29 if vents<0 else -14,wind*.42,-lead*3),(3,0,lead*2),rest=(-17,0,0))
        for s,n in SIDES:
            live=not lead or lead==s
            reach=drive if live else -bow*.77
            c.attack('bicep_'+n,((raise_arm if live else -lean*.7),-s*yaw*.42,
                     s*(22 if live else -4)),(reach,s*yaw*.48,
                     -s*(yaw*.78 if live else -5)),(reach*.34,3*s,-2*s))
            c.attack('pillar_'+n,((12 if live else 4),s*14,7*s),
                     (-6 if live else 4,-s*17,s*3),(11,0,s*5))
            c.attack('crucible_'+n,((-8 if live else -2),s*13,-9*s),
                     (-14 if live else 3,-s*8,10*s),(-1,0,-3*s))
            c.attack('foundry_'+n,(-vents*.4,0,vents*.52*s),(vents,0,-vents*s*.63),(3,0,-s*2))
            c.attack('thigh_'+n,(-lean*.41+(-17 if name=='m1' and live else 0),0,6*s),
                     (-bow*.48,-wind*.33,-2*s),(-bow*.22,0,2*s))
            c.attack('hock_'+n,(lean*.16,2*s,0),(bow*.31,s*6,-4*s))
