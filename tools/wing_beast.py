"""A glacier hatchling. Three fingers of each sail pull sheets of blue
ice taut. Smaller crystalline scales continue into the tail's vane."""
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
        v=(y+(abs(x-8)+1)//2)%6
        if v==5:return 'ivory',2
        return 'ivorytip',min(4,2+(v<4)+(v==0))
    def panel(x,y):
        if (x*5+y*3)%103==13:return 'light',2
        if y>24-x//5:return 'ice',3-(x%3==0)
        return ('scale' if y<8 else 'skim',min(4,1+y//14+(x+y//5)%5//4))
    r.texture('plates',16,20,mail)
    r.texture('rib',17,25,breast)
    r.texture('sail',14,27,panel)

    def point(b,base,tip,w,kinds=('scale','ice','snow')):
        def at(t):return tuple(a+t*(z-a) for a,z in zip(base,tip))
        for i,(a,z,t) in enumerate([(0,.43,1),(.42,.77,.64),(.76,1,.32)]):
            b.beam(kinds[i],at(a),at(z),w*t,w*t*.82)

    body=r.root.joint('keel',0,18,3)
    body.box('deep',0,17.8,2,16,13.6,30.5,rx=-3)
    body.box('scale',0,20.7,1.3,15.45,12.23,28,rx=5,west='plates',east='plates')
    body.box('ivorytip',0,15.8,-8.5,14,11.13,15.5,rx=11,north='rib')
    body.box('scale',0,23,-11,16.1,15.2,12.3,rx=18,north='rib',west='plates',east='plates')
    body.box('ivorytip',0,21.7,-16.67,10,14,5.05,rx=18,north='rib')
    for j in range(6):
        point(body,(0,24,j*4-4),(0,31+j%2,6+j*4),4.32,('deep','blade','snow'))
    # An S-curve from the thick base of the throat to a narrow fox-like muzzle.
    neck=body.joint('throat',0,24,-12)
    neck.box('scale',0,29.6,-13.22,11.2,17,11.32,rx=9,north='rib',west='plates',east='plates')
    neck.box('ivorytip',0,29.85,-18.41,6.8,14.5,3,rx=9,north='rib')
    throat=neck.joint('crest',0,35,-12.35)
    throat.box('skim',0,37,-15.88,10.5,12.55,10.37,rx=-36,north='rib')
    head=throat.joint('skull',0,41,-19)
    head.box('scale',0,42.3,-20.2,12.22,10,12.5,rx=-5)
    head.box('deep',0,41.8,-26.25,11.74,5.6,4.5,rx=-4)
    head.box('ice',0,43.18,-27.5,7.28,4.73,10.5,rx=-11)
    head.box('scale',0,40.75,-30.33,7.56,4.16,9.8,rx=-9)
    head.box('skim',0,40.63,-34.62,7.81,3.2,3.3,rx=-11)
    head.box('gullet',0,38.8,-29.64,6.41,1.9,10.21,rx=-11)
    jaw=head.joint('jaw',0,39.1,-23.74)
    jaw.box('ivorytip',0,37.56,-29.07,7.47,2.6,12,rx=-5)
    jaw.box('gullet',0,38.46,-29.26,6.83,1.59,9.71,rx=-5)
    point(head,(0,46.3,-21.6),(0,52,-11),3.23,('ice','snow','ice'))
    for s,n in SIDES:
        head.box('cave',4.51*s,42.49,-28.45,3.34,3.68,2.7,rz=29*s)
        head.box('eye',4.33*s,42.54,-29.77,2.79,1.72,1,rz=26*s)
        head.box('cave',4.51*s,42.49,-30.3,.69,2.1,.39,rz=9*s)
        head.box('snow',5.26*s,44.98,-26.5,5.78,1.93,9.86,rx=11,rz=25*s)
        head.box('deep',2.42*s,41,-36.26,1.27,1.32,.85,rz=16*s)
        for j in range(3):
            head.box('ivorytip',s*3.3,38.77,-33+2.6*j,1.07,3.48-j*.52,1.17,rx=8)
        horn=head.joint('horn_'+n,s*4.53,44.7,-18)
        horn.beam('ivory',(s*3.88,44.56,-19),(s*9.75,49,-11.8),3.86)
        horn.beam('ivorytip',(s*9.75,49,-11.8),(s*12.88,50.8,-6),2.35)
        horn.beam('ivorytip',(s*12.88,50.8,-6),(s*14.44,55,-2),1.21)
        for j in range(4):
            point(head,(5*s,44-j*1.62,-19.5),
                  ((10+j*1.7)*s,47-j*3,-10+j*1.3),3.7,
                  ('scale','ice','snow') if j%2 else ('blade','snow','ice'))
        for j in range(4):
            point(neck,(s*4.34,25+j*3.01,-11),((8+j)*s,28+j*4.11,-1),3.75,
                  ('deep','blade','snow'))
        # The long thumb points skyward. A forearm carries the folded wing away
        # from the spine. Layer the membrane behind the struts to reveal the veins.
        wing=body.joint('arm_'+n,s*6,23,-6)
        wing.beam('deep',(s*5,23,-5),(s*21,34,3),5.32)
        wing.beam('scale',(s*6,25,-6),(s*21,36,2),2.63)
        wing.box('ice',s*19,34,1,5.54,4.1,6,rz=42*s)
        sail=wing.joint('wrist_'+n,s*20,33,3)
        sail.beam('deep',(s*20,33,2),(s*23,55,2),4.31)
        sail.beam('ice',(s*19,35,.2),(s*22,54,.2),1.62)
        point(sail,(s*22,53,1),(s*19,57,-4),3.2,('ivory','ivorytip','snow'))
        # Variable hem lengths produce three arched scallops. Individual sheet
        # panels catch different bands of blue under the upper arm.
        for j,(start,end) in enumerate([(33,20),(39,24),(52,26),(53,24),
                   (52,20),(51,24),(50,30),(48,31),(46,27),(43,21),(40,17),
                   (38,24),(36,28),(34,31),(31,29),(29,26)]):
            x=15.15+2.49*j
            z=4.44+.15*j
            sail.box('scale',s*x,(start+end)/2,z,2.57,start-end,1.3,north='sail',south='sail')
            sail.box('ice',s*x,end+.24,z,2.57,1.44,1.58)
        crown=(s*22,54,2)
        sail.path('deep',[crown,(s*35,49,2.6),(s*47,38,4.13),(s*54,27,5)],3.25)
        sail.path('scale',[offset(crown,y=1.42),(s*35,50.4,2.7),(s*47,39.5,4.13)],1.67)
        for x,y in [(25,20),(40,17),(54,26)]:
            sail.beam('deep',crown,(s*x,y,4.4),1.74)
            point(sail,(s*x,y+2,4.4),(s*(x+2.2),y-3.9,3.6),2.33,('scale','ice','light'))
        point(sail,crown,(s*36,54,8.3),2.27,('deep','scale','ice'))
        for rear in [False,True]:
            stem=('back_' if rear else 'front_')+n
            z=11 if rear else -9
            leg=body.joint(stem,s*6.3,19,z)
            knee=(s*11,11,z+(4 if rear else -6))
            leg.beam('scale',(s*6.3,20,z),knee,6.6 if rear else 5.45,7.22)
            leg.box('deep',s*8.25,18.37,z,7.8,9.55,9.21,rx=16,rz=20*s,north='plates')
            leg.box('skim',s*10,17,z-3,5.5,7,6,rx=23,rz=14*s,north='plates')
            for j in range(2):
                point(leg,(s*9,17+j*3,z),((14+j)*s,22+j*4,z+6),3.07,('deep','scale','light'))
            leg.box('ice',*knee,5.11,5.74,5.36,rz=29*s)
            foot=leg.joint('ankle_'+stem,*knee)
            a=(s*(12 if rear else 14),3,z-(10 if not rear else 2))
            foot.beam('deep',knee,a,4.73)
            foot.box('scale',*a,7.6,5.11,7.73,north='plates')
            for i in [-1,0,1]:
                toe=offset(a,x=i*2.41,z=-3.23)
                foot.box('ivory',*toe,2.32,4.3,4.55,ry=-i*13,rx=-18)
                foot.box('ivorytip',*offset(toe,x=i*.45,y=-1.12,z=-2.3),1.45,2.38,3.58,rx=-14)
    path=[(0,18,13),(-4,16,23),(-13,14,31),(-25,10,30),(-32,7,20),(-34,6,7),
          (-33,6,-4),(-28,6,-12),(-21,6,-20)]
    branch=body
    for j,(a,b) in enumerate(zip(path,path[1:])):
        branch=branch.joint('tail'+str(j),*a)
        w=10-j*.92
        branch.beam('scale',a,b,w,w,lap=1.65)
        branch.beam('skim',offset(a,y=w*.26),offset(b,y=w*.26),w*.8,w*.82,.57)
        point(branch,offset(a,y=w*.31),offset(b,y=w*.88+3.6),3.76,('deep','blade','snow'))
        if j>3:
            for s,n in SIDES:
                point(branch,a,offset(b,x=s*5,y=1,z=-4),3.17,('blade','snow','ice'))
    for i in [-2,-1,0,1,2]:
        point(branch,path[-1],(-12+i*2.55,4+abs(i),-30+i*2.59),3.92,
              ('scale','blade','snow') if i%2 else ('blade','snow','light'))
    for label,t,walk in [('idle',3.67,False),('walk',1.29,True)]:
        c=r.clip(label,t,True)
        c.sway(body,(0,1.21 if walk else .51,0),.3,(0,.65,0),cycles=2 if walk else 1,move=True)
        c.sway(body,(2,5 if walk else 1.3,2))
        c.sway(neck,(5,5,2),.21)
        c.sway(throat,(-3,4,1),.31)
        c.sway(head,(2,6,4),.61,(0,7,0))
        c.sway(jaw,(3,0,0),.49,(-4,0,0))
        for s,n in SIDES:
            c.sway('arm_'+n,(6,-7*s,7*s),.33)
            c.sway('wrist_'+n,(3,8*s,3*s),.57,(0,-14*s,-2*s))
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
    c.sway(throat,(1,1,1),.2,(-9,38,-14))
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
