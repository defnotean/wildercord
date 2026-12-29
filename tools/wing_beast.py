"""A glacier hatchling. Three fingers of each sail pull sheets of blue
ice taut. Smaller crystalline scales continue into the tail's vane."""
from math import sin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset


def frost_wyrmling():
    r=Rig('overhaul/frost_wyrmling',{
        'cave':'070b1b 0e1828 112136 244461 397491',
        'deep':'102036 18304a 254868 407798 659fbf',
        'scale':'163453 265b7d 3788b3 65b9e2 c2faff',
        'skim':'23617f 328caa 4fbfd8 84e6f1 c6ffff',
        'ice':'46749d 78adc9 9bcee1 c2f1f8 f5fffa',
        'blade':'474d87 6379a8 91a6d2 cbdaff f3f5ff',
        'snow':'6d85b6 96add9 c2d5ff dcffff ffffff',
        'ivory':'795648 aa7960 c99d77 f6d7aa fff6e3',
        'ivorytip':'9c7e77 bea894 e4cdb1 f7eace fffffa',
        'gullet':'210e29 361638 632952 89395d cc5e79',
        'light':'36affc 67f6ff e5ffff',
        'eye':'1a8ad4 00eaff ffffff'
    },{'light':'glow','eye':'eyes'})

    def mail(x,y):
        j=y//5
        a=abs((x+4*j)%8-4)
        return ('deep',2) if y%5>=4-a//2 else ('skim' if j%2 else 'scale',min(4,4-y%5-int(a>=3)))
    def breast(x,y):
        v=(y+(abs(x-8)+1)//2)%17
        if v==16:return 'ivory',2
        return 'ivorytip',max(1,min(4,3-(v>11)+(v<3)))
    r.texture('plates',16,20,mail)
    r.texture('rib',17,19,breast)

    def point(b,base,tip,w,kinds=('scale','ice','snow')):
        def at(t):return tuple(a+t*(z-a) for a,z in zip(base,tip))
        taper(b,kinds,(*base,w*.79,w*.76),(*at(.46),w*.92,w*.71),
              (*at(.74),w*.57,w*.46),(*tip,.18,.23))

    body=r.root.joint('keel',0,18,3)
    keel(body,('deep','scale','scale','deep'),(17.56,0,18.19,9.64,8.27,.26),
         (11.31,0,18.73,13.92,11.32,.29),(1.4,0,18.26,10.13,10.11,.28),
         (-9.1,0,19.91,15.71,15.41,.29),(-16.19,0,21.58,10.73,14.27,.27),
         east='plates',west='plates')
    bands(body,'ivorytip',R(11.27,3.27,2.09,.41,0,-10.43),R(14.33,7.27,3.81,.69,0,-15.88),
          R(19.31,9.61,3.41,.61,0,-17.14),R(25.69,7.31,3.12,.61,0,-17.83))
    for j in range(3):
        w=(3.61,4.69,4.11)[j]
        for s,n in SIDES:
            strip(body,'ivorytip',(s*w,16.11+j*4.3,-17.11),(0,13.62+j*4.17,-19.61),
                  2.71,1.47,end=(2.19,1.04))
    for j in range(6):
        point(body,(0,22,j*4-4),(0,29.41+j%2,4.51+j*4),3.31,('deep','blade','snow'))
    # The smooth S begins at a broad shoulder and sweeps into a tapered
    # muzzle. Each pale breast plate overlaps the next like the gorget.
    neck=body.joint('throat',0,24,-12)
    bands(neck,'scale',R(21.03,13.27,13.83,3.61,0,-12.67),R(28.27,10.24,11.37,2.84,0,-14.16),
          R(35.31,7.61,9.41,2.21,0,-14.17),R(43.41,6.31,8.11,1.84,0,-16.36),
          west='plates',east='plates')
    for j in range(5):
        y=23.21+j*4.04
        z=-19.97+sin(j*.73)*.38
        w=8.16-j*.93
        cut(neck,'ivorytip',R(y,w-.46,1.44,.29,0,z),R(y+4.59,w+.31,1.74,.33,0,z+.11),north='rib')
    throat=neck.joint('crest',0,35,-12.35)
    bands(throat,'skim',R(30.51,6.73,8.69,2.14,0,-12.91),R(36.81,6.03,8.64,1.97,0,-15.61),
          R(41.93,7.02,8.33,2.23,0,-20.43),north='rib')
    head=throat.joint('skull',0,41,-19)
    keel(head,('scale','deep','ice','skim'),(-14.92,0,42.51,6.47,7.23,.31),
         (-21.11,0,42.33,10.41,8.57,.3),(-25.42,0,41.93,9.13,6.83,.27),
         (-30.33,0,41.14,5.76,4.61,.28),(-35.16,0,40.14,3.73,2.73,.29))
    keel(head,'gullet',(-24.73,0,39.14,6.63,1.76,.27),(-34.84,0,39.04,3.37,.94,.24))
    jaw=head.joint('jaw',0,39.1,-23.74)
    keel(jaw,'ivorytip',(-23.19,0,38.19,6.63,3.01,.29),(-28.43,0,37.91,5.67,2.38,.26),
         (-34.91,0,38.37,3.28,1.21,.27))
    point(head,(0,45.69,-21.61),(0,51.34,-11),2.87,('ice','snow','ice'))
    for s,n in SIDES:
        strip(head,'cave',(s*2.81,41.57,-30.71),(s*4.87,43.31,-24.38),1.48,2.63,end=(2.17,2.67))
        strip(head,'eye',(s*3.03,41.91,-30.51),(s*5.16,42.92,-26.91),.63,.96,end=(.94,1.02))
        bevel(head,'cave',s*4.43,42.41,-28.69,.41,1.16,.67,.24,rz=s*9)
        taper(head,'snow',(s*2.13,42.87,-31.46,1.24,1.23),
              (s*4.93,44.06,-26.14,1.67,1.69),(s*7.16,46.67,-20.47,.28,.41))
        bevel(head,'deep',s*1.67,40.91,-34.54,.61,.57,1.31,.27,rz=s*14)
        for j in range(3):
            strip(head,'ivorytip',(s*(1.63+.31*j),39.46,-33+2.41*j),
                  (s*(1.42+.29*j),38.47,-32.67+2.41*j),.53,.72,end=(.17,.24))
        horn=head.joint('horn_'+n,s*4.53,44.7,-18)
        taper(horn,('ivory','ivorytip','ivory','ivorytip'),
              (s*3.88,44.56,-19,2.61),(s*6.53,48.64,-13.67,2.36),
              (s*9.81,50.66,-7.11,1.88),(s*12.04,52.41,-5.49,1.24),(s*12.81,55.69,-2.86,.16))
        taper(horn,'ivorytip',(s*9.01,50.36,-8.11,1.36),(s*11.31,52.11,-7.73,.96),
              (s*11.87,53.24,-8.21,.14))
        for j in range(4):
            point(head,(5*s,44-j*1.62,-19.5),
                  ((10+j*1.7)*s,47-j*3,-10+j*1.3),3.7,
                  ('scale','ice','snow') if j%2 else ('blade','snow','ice'))
        for j in range(4):
            point(neck,(s*3.41,28.54+j*4.01,-11.9),((5+j*.69)*s,32.37+j*4.31,-3.7),2.83,
                  ('scale','ice','snow'))
        for j in range(4):
            point(head,(s*4.01,45.31-j*1.37,-21.47),
                  (s*(8.63+j*.91),46.21-j*2.63,-6.18+j*1.37),3.46,('scale','blade','snow'))
        # Continuous scalloped sheets, illuminated where the leading
        # edge tears into little spurs of ice. Each spar sits in front.
        wing=body.joint('arm_'+n,s*6,23,-6)
        cross(wing,'ice',s,(5.81,21.83,-2.77,3.91,1.27,.21),
              (11.38,25.37,-.13,8.19,1.01,.21),(18.94,29.73,2.87,8.71,1.09,.21),
              (22.08,30.73,3.21,9.24,.98,.21))
        taper(wing,'deep',(s*5.03,23.51,-5,4.63),(s*11.41,30.18,-1.27,3.47),
              (s*21.64,34.81,2.73,3.86))
        strip(wing,'scale',(s*6,25,-6),(s*21.53,36,2),2.63,2.81,end=(1.43,1.69))
        bevel(wing,'ice',s*19,34,1,4.71,3.67,4.54,.27,rz=42*s)
        sail=wing.joint('wrist_'+n,s*20,33,3)
        strip(sail,'deep',(s*20,33,2),(s*16.57,57.11,2),3.64,4.03,end=(2.27,2.11))
        strip(sail,'ice',(s*19,35,.2),(s*16.14,56.71,.2),1.49,1.17,end=(.64,.89))
        point(sail,(s*16.57,57.11,1),(s*13.47,54.11,-2.11),2.01,('ivory','ivorytip','snow'))
        def fabric(x,y,sign=s):
            u=39-x if sign>0 else x
            if (x*17+y*9)%67==5:return 'light',1
            if u>36 or u>33 and y%5==3:return 'ice',4
            return 'ice',max(0,min(4,u//9+((x*3+y*7)%23==2)))
        cloth=r.texture('frost_'+n,40,9,fabric)
        outline=[(9.51,25.51,27.69,3.27),(13.73,28.31,30.31,3.17),(16.41,27.83,56.83,2.63),
                 (19.43,26.14,55.74,2.73),(22.69,21.31,53.14,2.97),(23.71,17.67,52.21,3.01),
                 (24.93,21.63,51.41,3.16),(28.69,25.87,48.11,3.31),(31.91,27.01,45.11,3.66),
                 (34.11,25.63,42.21,3.91),(37.97,22.13,37.71,4.27),(40.39,16.49,34.49,4.81),
                 (41.91,8.67,32.21,5.11),(42.41,23.71,31.34,5.47),(43.31,26.67,29.61,5.71)]
        cross(sail,'ice',s,*[(x,(low+high)*.5,z,high-low,1.01,.13) for x,low,high,z in outline],
              north=cloth,south=cloth)
        crown=(s*16.57,57.11,2)
        taper(sail,'deep',(*crown,3.12),(s*28.74,48.76,2.55,2.37),
              (s*37.41,39.16,3.47,1.69),(s*44.89,28.11,5.16,.31))
        taper(sail,'scale',(s*16.47,58.29,2.21,1.73),(s*28.71,49.61,2.87,1.21),
              (s*37.16,39.67,3.71,.43))
        for x,y in ((23.71,17.67),(41.91,8.67),(43.31,26.67)):
            taper(sail,'deep',(*crown,2.63),(s*(16.57+x)*.5,(57.11+y)*.5,1.93,1.48),
                  (s*x,y,3.61,.57))
            point(sail,(s*x,y+1.44,4.04),(s*(x+1.03),y-2.67,3.87),1.37,('scale','ice','light'))
        point(sail,crown,(s*30.19,52.31,8.31),2.13,('deep','scale','ice'))
        for rear in [False,True]:
            stem=('back_' if rear else 'front_')+n
            z=11 if rear else -9
            leg=body.joint(stem,s*6.3,19,z)
            knee=(s*11,11,z+(4 if rear else -6))
            strip(leg,'scale',(s*6.3,20,z),knee,6.12 if rear else 4.86,6.31,end=(3.61,4.11))
            bevel(leg,'deep',s*8.25,18.37,z,6.13,9.12,8.41,.27,rx=16,rz=20*s,north='plates')
            strip(leg,'skim',(s*7.14,20.11,z-1.16),(s*10.61,14.37,z-3.57),4.19,5.17,end=(2.83,3.31))
            for j in range(2):
                point(leg,(s*9,17+j*3,z),((14+j)*s,22+j*4,z+6),3.43,('deep','scale','light'))
            bevel(leg,'ice',*knee,3.84,4.46,4.14,.24,rz=29*s)
            foot=leg.joint('ankle_'+stem,*knee)
            a=(s*(12 if rear else 14),3,z-(10 if not rear else 2))
            strip(foot,'deep',knee,a,3.96,4.11,end=(2.67,3.11))
            bevel(foot,'scale',*a,6.17,4.33,6.19,.27,north='plates')
            for i in (-1,0,1):
                toe=offset(a,x=i*2.21,z=-2.24)
                taper(foot,('scale','ivorytip','ivorytip'),(*toe,2.36,2.21),
                      (*offset(toe,x=i*.36,y=.17,z=-1.74),1.93,1.84),
                      (*offset(toe,x=i*.71,y=-1.17,z=-3.66),1.29,1.24),
                      (*offset(toe,x=i*.97,y=-2.97,z=-4.67),.16,.23))
    path=[(0,18,13),(-4,16,23),(-13,14,31),(-25,10,30),(-32,7,20),(-34,6,7),
          (-33,6,-4),(-28,6,-12),(-21,6,-20)]
    branch=body
    for j,(a,b) in enumerate(zip(path,path[1:])):
        branch=branch.joint('tail'+str(j),*a)
        w=10-j*.92
        strip(branch,'scale',a,b,w,w,end=(w-.92,w-.92),lap=1.67)
        strip(branch,'skim',offset(a,y=w*.26),offset(b,y=w*.21),w*.76,w*.73,end=(w*.63,w*.61),lap=.71)
        point(branch,offset(a,y=w*.31),offset(b,y=w*.71+3.16),3.34,('deep','blade','snow'))
        if j>2:
            for s,n in SIDES:
                point(branch,a,offset(b,x=s*4.11,y=1.47,z=-3.37),3.43,('blade','snow','ice'))
    for i in range(-4,5):
        taper(branch,('blade','snow','ice' if i%2 else 'snow'),
              (*path[-1],2.31,2.56),(-17+i*1.09,6.39-.26*abs(i),-25+i*2.11,3.83,2.12),
              (-11+i*1.91,4.66-.31*abs(i),-28+i*2.47,2.93,1.87),
              (-9+i*2.33,1.33+.21*abs(i),-34+i*2.31,.17,.23))
    throat.translate(0,7.88,-1.77)
    for s,n in SIDES:
        sail=r.joints['wrist_'+n]
        sail.translate(s*2.5,3.75,-1)
        strip(r.joints['arm_'+n],'scale',(s*20,33,3),(s*22.5,39,1.5),3.71,3.67,end=(2.11,2.31))
        for j in range(5):
            point(sail,(s*(17+j*4),57-j*3.47,1),(s*(22+j*4.11),57.11-j*3.53,.91),
                  1.51,('deep','scale','ice'))
    for label,t,walk in [('idle',3.67,False),('walk',1.29,True)]:
        c=r.clip(label,t,True)
        c.sway(body,(0,1.21 if walk else .51,0),.3,(0,.65,0),cycles=2 if walk else 1,move=True)
        c.sway(body,(2,5 if walk else 1.3,2))
        c.sway(neck,(5,5,2),.21)
        c.sway(throat,(-3,4,1),.31)
        c.sway(head,(2,6,4),.61,(-9,12,0))
        c.sway(jaw,(3,0,0),.49,(-4,0,0))
        for s,n in SIDES:
            c.sway('arm_'+n,(6,-7*s,7*s),.33,(4,7*s,2*s))
            c.sway('wrist_'+n,(3,8*s,3*s),.57,(4,3*s,-4*s))
            c.sway('horn_'+n,(2,0,s*2),.4)
            for back in [True,False]:
                part=('back_' if back else 'front_')+n
                phase=s*.25+(.5 if back else 0)
                c.sway(part,(22 if walk else 2,0,s*2),phase)
                c.sway('ankle_'+part,(-17 if walk else -1,0,0),phase+.19)
        for j in range(8):c.sway('tail'+str(j),(1,6 if walk else 3,0),.23-.084*j)
    c=r.clip('bed',5.11,True)
    c.sway(body,(0,.4,0),.11,(0,-7,1),move=True)
    c.sway(neck,(2,1,0),.2,(-53,30,-24))
    c.sway(throat,(1,1,1),.2,(-7,45,-14))
    c.sway(head,(2,2,0),.5,(31,38,-11))
    for s,n in SIDES:
        c.sway('arm_'+n,(2,1,1),.41,(33,-41*s,-22*s))
        c.sway('wrist_'+n,(2,0,2*s),.39,(23,-14*s,28*s))
        c.sway('front_'+n,(1,0,1),.31,(37,0,14*s))
        c.sway('back_'+n,(1,0,0),.57,(-41,3,12*s))
    for j in range(8):c.sway('tail'+str(j),(1,2,0),j*.11,(0,-4,0))

    for name,t,heave,pitch,yaw,flap,jaws,sweep in [
        ('m1',2.22,5,13,-31,37,17,9),('m2',1.48,2,6,21,13,6,7),
        ('m3',1.77,-4,42,-16,-7,0,-11),('m4',1.61,-2,38,-22,44,34,5),
        ('m5',1.7,2,4,-53,9,8,35),('m6',1.45,4,9,13,59,22,-8),
        ('m7',1.86,-1,26,18,23,31,-7),('m8',1.28,5,29,-8,52,21,12),
        ('m9',1.51,7,0,17,27,4,-16),('m10',1.42,-3,19,-6,-3,3,4),
        ('m11',1.8,5,-4,26,28,28,-13),('m12',1.59,-4,34,14,-32,16,-7),
        ('m13',1.57,-5,8,-17,-33,12,18),('m14',1.89,7,-22,-5,51,33,8),
        ('m15',1.36,-5,19,27,-14,0,10),('m16',2.07,-3,0,-7,53,8,19),
        ('m17',1.45,-4,13,-23,-18,14,10),('open',1.54,-3,18,11,6,4,9),
        ('cast',1.75,4,23,9,31,34,-7),('die',2.27,-9,35,-19,-28,0,8)]:
        c=r.clip(name,t)
        c.attack(body,(0,-1,2),(0,heave,-2),(0,.7,-1),move=True)
        c.attack(body,(7,-yaw*.55,1),(-9,yaw*.61,4),(-2,6,2))
        c.attack(neck,(15,yaw,-8),(-pitch,-yaw,6),(-3,-8,3))
        c.attack(throat,(-5,-11,2),(-pitch*.51,12,-3),at=.55)
        c.attack(head,(-11,-yaw,5),(pitch*.43,yaw,-7),(3,4,1),at=.55)
        if name=='m4':c.attack(jaw,(-jaws,0,0),(2,0,0),(-7,0,0))
        else:c.attack(jaw,(-2,0,0),(-jaws,0,0),(-3,0,0))
        for s,n in SIDES:
            c.attack('arm_'+n,(7,-21*s,flap*.52*s),(-7,s*17,-flap*.68*s),(0,-11*s,13*s))
            c.attack('wrist_'+n,(18,-27*s,14*s),(-19,14*s,-flap*.48*s),at=.59)
            c.attack('front_'+n,(19,-s*13,s*12),(-12,7*s,-s*2))
            c.attack('back_'+n,(-13,3*s,3*s),(15,-4*s,4*s))
        for j in range(8):
            c.attack('tail'+str(j),(2,-sweep*.65,0),(-2,sweep,0),(1,3,0),at=.49+.018*j)
    return r
