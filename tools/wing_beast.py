"""A glacier hatchling. Three fingers of each sail pull sheets of blue
ice taut. Smaller crystalline scales continue into the tail's vane."""
from math import sin,radians
from beast_steps import claws,carriage,hinge_point,difference,length,angles,matrix,align,apply,transpose,product
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset, add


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
        v=y+abs(x-8)*.81
        if 19<=v<21:return 'ivory',2
        if v>=21:return 'ivorytip',3
        return 'ivorytip',2+(v<14)+(v<6)
    r.texture('plates',16,20,mail)
    r.texture('rib',17,19,breast)

    def point(b,base,tip,w,kinds=('scale','ice','snow')):
        def at(t):return tuple(a+t*(z-a) for a,z in zip(base,tip))
        taper(b,kinds,(*base,w*.79,w*.76),(*at(.46),w*.92,w*.71),
              (*at(.74),w*.57,w*.46),(*tip,.18,.23))

    body=r.root.joint('keel',0,18,3)
    keel(body,('deep','scale','scale','deep'),(17.56,0,17.09,9.64,9.67,.26),
         (11.31,0,17.33,14.74,12.41,.29),(1.4,0,17.86,12.27,12.81,.28),
         (-9.1,0,19.91,15.71,15.41,.29),(-16.19,0,21.58,10.73,14.27,.27),
         east='plates',west='plates')
    keel(body,'ivorytip',(12.31,0,13.91,6.47,4.21,.21),(2.01,0,13.44,8.34,4.27,.26),
         (-9.34,0,13.31,10.37,4.21,.29),(-16.61,0,16.69,8.79,5.73,.26))
    for j in range(6):
        point(body,(0,22,j*4-4),(0,29.41+j%2,4.51+j*4),3.31,('deep','blade','snow'))
    for s,_ in SIDES:
        for j in range(5):
            point(body,(s*2.37,21.87,j*4-4),(s*5.73,27.86-j*.53,5.71+j*4),2.67,('scale','blade','snow'))

    # Sweep the individual throat plates along an S. The lower cervical
    # column can bow before the head pitches and turns independently.
    neck=body.joint('throat',0,20.89,-13.83)
    throat=neck.joint('crest',0,34.86,-13.94)
    rings=[(12.31,4.73,4.91,-10.96),(16.41,11.91,9.14,-12.41),
           (20.89,14.17,13.03,-13.83),(25.71,12.11,12.41,-13.91),
           (30.33,10.79,11.83,-13.67),(34.86,9.13,10.37,-13.94),
           (38.89,8.74,9.44,-15.67),(42.64,7.34,9.21,-18.41),
           (45.49,6.97,8.81,-21.11),(48.61,7.79,8.21,-23.51)]
    def vertebra(v):
        y,w,d,z=v
        return R(y,w,d,min(w,d)*.29,0,z)
    def plate(v,low):
        y,w,d,z=v
        wide=w*.63
        return R(y+(.61 if not low else -.41),wide,2.63,.49,0,z-d*.46)
    for i,(a,b) in enumerate(zip(rings,rings[1:])):
        at=body if i<2 else neck if i<5 else throat
        cut(at,'scale',vertebra(a),vertebra(b),east='plates',west='plates')
        cut(at,'ivorytip',plate(a,True),plate(b,False),north='rib')
        y,w,d,z=a
        for s,n in SIDES:
            strip(at,'ivorytip',(0,y-.27,z-d*.46-1.34),(s*w*.32,y+1.31,z-d*.46-.84),
                  .67,.49,end=(.91,.67))
            if i>=2:
                strip(at,'skim',(s*w*.34,y+.26,z-d*.43),(s*b[1]*.36,b[0]+.24,b[3]-b[2]*.43),
                      1.23,1.51,end=(1.04,1.19))
                point(at,(s*w*.39,y+1.54,z+.31),(s*w*.56,y+3.71,z+d*.67),2.13)
    # The collar overlaps the lower plate when the chest inhales.
    bands(body,'ivorytip',R(18.07,8.71,3.21,.61,0,-19.14),
          R(21.19,9.19,3.33,.73,0,-19.81),R(24.63,8.11,2.87,.77,0,-18.63))
    bevel(neck,'scale',0,34.69,-14.06,8.97,6.84,9.17,.28)
    for s,_ in SIDES:
        for i in range(3):
            point(body,(s*(4.6+i*.37),17.83+i*1.63,-15.01),
                  (s*(7.39+i*.47),24.77+i*1.97,-12.67),2.71,('scale','skim','ice'))
    head=throat.joint('skull',0,41,-19)
    keel(head,('scale','deep','ice','skim'),(-14.92,0,42.31,6.47,7.09,.31),
         (-21.11,0,42.33,9.21,7.73,.3),(-25.42,0,41.93,8.03,6.21,.27),
         (-30.33,0,41.14,5.16,4.39,.28),(-35.16,0,40.14,3.39,2.44,.29))
    keel(head,'gullet',(-24.73,0,39.37,6.46,1.31,.27),(-34.84,0,39.06,3.31,.57,.24))
    jaw=head.joint('jaw',0,39.1,-23.74)
    keel(jaw,'ivorytip',(-23.19,0,38.44,6.61,2.71,.29),(-28.43,0,38.29,5.47,1.76,.26),
         (-34.91,0,38.47,3.11,.96,.27))
    keel(jaw,'gullet',(-24.89,0,39.33,4.13,.83,.29),(-32.81,0,39.21,2.83,.46,.21))
    point(head,(0,45.16,-21.61),(0,50.83,-11),2.87,('ice','snow','ice'))
    for j in range(3):
        point(head,(0,43.31-.86*j,-24.26-2.71*j),(0,49.11-2.39*j,-19.41-2.87*j),
              2.44-j*.47,('skim','ice','snow'))
    for s,n in SIDES:
        taper(head,'cave',(s*2.36,41.29,-30.54,.91,1.61),(s*3.91,41.86,-27.71,1.79,2.19),
              (s*4.47,42.91,-23.43,.91,1.89))
        strip(head,'eye',(s*3.14,41.57,-29.59),(s*4.41,42.17,-26.41),.93,1.21,end=(1.03,1.13))
        bevel(head,'eye',s*4.61,41.94,-27.36,1.24,1.16,1.83,.24,rx=14)
        bevel(head,'cave',s*5.19,41.94,-27.76,.23,1.23,.26,.24,rz=s*9)
        lid=head.joint('lid_'+n,s*1.79,41.91,-27.53)
        bevel(lid,'scale',s*1.81,41.93,-27.51,1.86,1.67,3.13,.21,rx=14)
        bevel(lid,'deep',s*2.73,41.61,-27.44,.29,.43,2.81,.19,rx=14)
        taper(head,'ice',(s*2.13,42.43,-31.46,1.17,1.23),
              (s*4.69,43.33,-26.14,1.67,1.69),(s*6.43,46.48,-20.47,.28,.41))
        taper(head,'snow',(s*2.29,42.77,-31.03,.77,.73),
              (s*4.67,43.87,-26.23,1.06,.81),(s*6.21,46.71,-20.46,.17,.31))
        bevel(head,'deep',s*1.67,40.91,-34.54,.61,.57,1.31,.27,rz=s*14)
        for j in range(3):
            strip(head,'ivorytip',(s*(1.63+.31*j),39.53,-33+2.41*j),
                  (s*(1.42+.29*j),38.47,-32.67+2.41*j),.48,.64,end=(.17,.24))
        horn=head.joint('horn_'+n,s*3.54,44.7,-21)
        # Paired ivory horns first sweep back almost horizontally, then
        # curl up into hooked tips. The shorter pair frames the brow.
        taper(horn,('ivory','ivorytip','ivorytip','ivorytip'),
              (s*3.76,44.31,-22.33,2.17),(s*5.87,46.46,-15.71,2.03),
              (s*7.43,47.13,-9.63,1.33),(s*7.61,48.31,-7.61,.97),(s*7.43,51.67,-4.61,.17))
        taper(horn,'ivorytip',(s*6.07,46.53,-13.89,1.21),(s*7.41,48.14,-12.91,.71),
              (s*7.01,49.17,-12.37,.17))
        taper(horn,('ivory','ivorytip','ivorytip','ivorytip'),
              (s*1.71,44.96,-23.91,1.84),(s*2.69,48.17,-20.41,1.69),
              (s*3.76,50.27,-17.44,1.46),(s*3.84,51.51,-15.17,.93),(s*4.19,54.74,-13.37,.21))
        for j in range(5):
            point(head,(s*4.03,44.71-j*1.41,-21.61),
                  (s*(6.91+j*.67),46.73-j*3.41,-5.19+j*.48),3.43,('blade','snow','snow'))
            point(head,(s*4.13,43.77-j*1.31,-22.61),
                  (s*(8.74+j*.53),45.37-j*2.69,-10.11+j*.39),3.17,('ice','blade','snow'))
            if j<4:
                point(head,(s*4.21,43.41-j*1.41,-23.89),
                      (s*(8.73+j*.53),45.11-j*2.63,-14.37+j*.69),2.61,('skim','snow','ice'))
        for j in range(3):
            point(throat,(s*2.97,39.03+j*2.31,-14.61-j*1.93),
                  (s*(5.43+j*.51),37.07+j*3.69,-4.13-j*1.77),
                  3.01,('deep','blade','snow'))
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
            edge=(17*y+5*x)%11
            if (x*17+y*9)%67==5:return 'light',1
            if u>36 or u>33 and y%5==3:return 'ice',4
            if u>=29 and edge<2:return 'snow',3
            return 'ice',max(0,min(4,u//9+((x*3+y*7)%23==2)))
        cloth=r.texture('frost_'+n,40,9,fabric)
        outline=[(9.51,25.51,27.69,3.27),(13.73,28.31,30.31,3.17),(16.41,27.83,56.83,2.63),
                 (19.43,26.14,55.24,2.73),(21.63,23.71,53.14,2.97),(22.71,18.71,52.21,3.01),
                 (23.93,22.63,51.41,3.16),(26.19,25.87,48.11,3.31),(28.91,27.01,45.11,3.66),
                 (31.11,25.63,42.21,3.91),(32.97,22.13,39.71,4.27),(34.39,17.47,37.21,4.81),
                 (35.43,10.67,35.21,5.11),(36.19,23.71,33.51,5.47),(38.01,31.41,32.19,5.71)]
        cross(sail,'ice',s,*[(x,(low+high)*.5,z,high-low,1.01,.13) for x,low,high,z in outline],
              north=cloth,south=cloth)
        crown=(s*16.57,57.11,2)
        taper(sail,'deep',(*crown,3.12),(s*25.86,48.76,2.55,2.37),
              (s*33.19,39.16,3.47,1.69),(s*38.41,31.19,5.16,.31))
        taper(sail,'scale',(s*16.47,58.29,2.21,1.73),(s*25.81,49.61,2.87,1.21),
              (s*33.21,39.67,3.71,.43))
        for x,y in ((22.71,18.71),(35.43,10.67),(37.91,32.13)):
            taper(sail,'deep',(*crown,2.63),(s*(16.57+x)*.5,(57.11+y)*.5,1.93,1.48),
                  (s*x,y,3.61,.57))
            point(sail,(s*x,y+1.44,4.04),(s*(x+1.03),y-2.19,3.87),1.37,('scale','ice','light'))
        point(sail,crown,(s*29.31,53.16,8.31),2.13,('deep','scale','ice'))
        for i,(x,low,high,z) in enumerate(outline[2:-1]):
            if i in (3,10):continue
            strip(sail,'snow' if i%3 else 'ice',(s*x,low+2.71,z),
                  (s*(x-.41),low-1.17-(i%3)*.54,z),.97,.87,end=(.17,.21))
        for rear in [False,True]:
            stem=('back_' if rear else 'front_')+n
            z=11 if rear else -9
            hip=(s*6.3,19,z)
            knee=(s*10.64,10.67,8.47 if rear else -12.04)
            a=(s*(12.26 if rear else 10.51),3.11,14.17 if rear else -21.47)
            leg=body.joint(stem,*hip)
            strip(leg,'scale',hip,knee,7.07 if rear else 5.04,6.31,end=(3.71,4.31))
            bevel(leg,'deep',s*7.37,17.81,z,6.37,8.61,8.17,.29,rx=16,rz=20*s,north='plates')
            strip(leg,'skim',(s*7.14,20.11,z-1.16),knee,4.23,5.01,end=(2.83,3.31))
            for j in range(3):
                point(leg,(s*8,16+j*2.31,z-1),((12+j)*s,21+j*3.37,z+4.6),
                      3.37,('deep','skim','ice'))
                point(leg,(s*8.4,15+j*2.33,z-2),((12+j)*s,19+j*2.73,z+1.11),
                      2.69,('scale','ice','snow'))
            bevel(leg,'ice',*knee,4.03,4.16,4.43,.24,rz=29*s)
            calf=leg.joint('ankle_'+stem,*knee)
            if rear:
                hock=(s*12.67,9.03,15.64)
                taper(calf,('deep','scale'),(*knee,3.97),(*hock,3.33),(*a,2.71))
                bevel(calf,'skim',*hock,3.23,3.46,3.71,.27)
                point(calf,hock,offset(hock,y=3.91,z=3.17),1.81)
            else:
                strip(calf,'scale',knee,a,4.41,4.17,end=(2.56,3.13),east='plates',west='plates')
                point(calf,offset(knee,x=s*.74),offset(knee,x=s*3.39,y=5.31,z=4.47),3.03)
                point(calf,offset(a,x=s*.67,y=2.63,z=3.74),offset(knee,x=s*2.14,y=2.91,z=1.31),2.41)
            foot=calf.joint('toe_'+stem,*a)
            bevel(foot,'scale',*offset(a,y=-.67),5.94,3.79,5.41,.28,north='plates')
            for i in (-1,0,1):
                toe=offset(a,x=i*2.09,z=-1.93)
                taper(foot,('scale','ivorytip','ivorytip'),(*toe,2.19,2.04),
                      (*offset(toe,x=i*.33,y=-.19,z=-1.79),1.91,1.84),
                      (*offset(toe,x=i*.62,y=-1.44,z=-3.61),1.21,1.16),
                      (*offset(toe,x=i*.93,y=-2.91,z=-4.47),.14,.17))
    # Taper and turn around the right flank. The overlapping plates hide
    # each seam while the tail sweeps, and the terminal quills curve away
    # from the planted forefoot.
    path=[(0,17,13),(-5,15.67,23),(-15,14,29),(-26,11.46,26),
          (-33,9.21,17),(-36,8.43,6),(-36,7.26,-6),(-33,6.04,-16),(-28,5.61,-24)]
    branch=body
    for j,(a,b) in enumerate(zip(path,path[1:])):
        branch=branch.joint('tail'+str(j),*a)
        w=10-j*.86
        strip(branch,'scale',a,b,w,w,end=(w-.86,w-.86),lap=1.71,east='plates',west='plates')
        bevel(branch,'scale',*a,w*.98,w*.98,w*.97,.29)
        strip(branch,'skim',offset(a,y=w*.26),offset(b,y=w*.21),w*.76,w*.73,end=(w*.63,w*.61),lap=.71)
        strip(branch,'ivorytip',offset(a,y=-w*.41),offset(b,y=-(w-.86)*.41),w*.46,w*.24,
              end=(w*.41,w*.21),lap=.63)
        for i,f in enumerate((0,.43)):
            v=tuple(x+(y-x)*f for x,y in zip(a,b))
            point(branch,offset(v,y=w*.32),offset(b,y=w*.58+3.31-1.31*i,z=-1.17*i),
                  3.21,('blade','snow','snow'))
        if j>1:
            for s,n in SIDES:
                point(branch,offset(a,x=s*w*.29),offset(b,x=s*3.87,y=1.74,z=-3.37),3.21,('blade','snow','ice'))
    for i in range(-3,4):
        taper(branch,('blade','snow','ice' if i%2 else 'snow'),
              (*path[-1],2.37,2.31),(-26-i*.57,6.07-.17*abs(i),-28+i*1.09,3.31,2.31),
              (-23.13-i*.97,5.31-.19*abs(i),-32+i*1.37,2.61,1.79),
              (-21.31-i*1.39,1.83+.24*abs(i),-38+i*2.07,.17,.23))
    head.translate(0,6.73,-4.31)
    for s,n in SIDES:
        sail=r.joints['wrist_'+n]
        sail.translate(s*2.5,3.75,-1)
        strip(r.joints['arm_'+n],'scale',(s*20,33,3),(s*22.5,39,1.5),3.71,3.67,end=(2.11,2.31))
        for j in range(5):
            point(sail,(s*(17+j*3.19),57-j*3.47,1),(s*(21+j*3.31),57.11-j*3.53,.91),
                  1.51,('deep','scale','ice'))
    for label,t,walk in [('idle',3.67,False),('walk',1.29,True)]:
        c=r.clip(label,t,True)
        c.sway(body,(0,1.21 if walk else .51,0),.3,(0,.65,0),cycles=2 if walk else 1,move=True)
        c.sway(body,(2,5 if walk else 1.3,2))
        c.sway(neck,(2.71,3.14,1.71),.21,(-3,7 if walk else 22,-6))
        c.sway(throat,(-2,4,1),.31,(2,7 if walk else 15,22))
        c.sway(head,(2,6,3),.61,(3,13 if walk else 52,-6))
        c.sway(jaw,(1.7,0,0),.49,(-1.31,0,0))
        for s,n in SIDES:
            c.sway('arm_'+n,(6,-7*s,7*s),.33,(4,7*s,2*s))
            c.sway('wrist_'+n,(3,8*s,3*s),.57,(4,3*s,-4*s))
            c.sway('horn_'+n,(2,0,s*2),.4)
            c.move('lid_'+n,{0:ZERO,.43:ZERO,.447:(s*2.89,0,0),.47:ZERO,1:ZERO})
            for back in [True,False]:
                part=('back_' if back else 'front_')+n
                claws(c,part,s,back,label)
        carriage(c,path,label)
    c=r.clip('bed',5.11,True)
    # The drake's sleeping puff originates 0.8 blocks sideways from a
    # point 1.2 blocks ahead and 0.9 blocks up. Tuck the nose back there.
    def aim(base,facing,snout,guide):
        a=difference(throat.point,neck.point)
        b=difference(head.point,throat.point)
        root=add(neck.point,base)
        skull=difference(snout,apply(facing,(0,-2.28,-16.03)))
        assert length(difference(skull,root))<length(a)+length(b)
        hinge=hinge_point(root,skull,guide,length(a),length(b))
        first=align(a,difference(hinge,root))
        second=align(b,difference(skull,hinge))
        return (angles(first),angles(product(transpose(first),second)),
                angles(product(transpose(second),facing)))

    rest=(0,-7.71,.19)
    fold,bow,look=aim(rest,matrix((4,-62,6)),(-12.91,14.49,-19.46),(-8.41,4.71,10.61))
    c.sway(body,(0,.31,0),.11,rest,move=True)
    c.sway(neck,(.41,.39,0),.2,fold)
    c.sway(throat,(.31,.17,.21),.2,bow)
    c.sway(head,(.29,.21,0),.5,look)
    for s,n in SIDES:
        c.sway('arm_'+n,(1,1,1),.41,(36,-26*s,4*s))
        c.sway('wrist_'+n,(1,0,1*s),.39,(46,-23*s,-24*s))
        c.move('lid_'+n,{0:(s*2.89,0,0),1:(s*2.89,0,0)})
        claws(c,'front_'+n,s,False,'bed')
        claws(c,'back_'+n,s,True,'bed')
    carriage(c,path,'bed')

    for side in (-1,1):
        # The server sweeps outwards for 24 ticks and, when fierce, back
        # along the same arc. A single time axis serves both durations.
        c=r.clip('m7' if side>0 else 'breath_reverse',3.4)
        move={0:ZERO,9/68:(0,1,2)}
        sway={0:ZERO,9/68:(11,0,0)}
        curl={0:ZERO,9/68:(-9,0,0)}
        turn={0:ZERO,9/68:(-7,0,0)}
        gape={0:ZERO,9/68:(-7,0,0),18/68:(-24,0,0)}
        for tick in range(49):
            t=(20+tick)/68
            yaw=side*70*(abs(tick-24)/12-1)
            lean=sin(radians(yaw))
            move[t]=(3.83*lean,3.67,-2.63-5.71*lean*lean)
            facing=matrix((-6,yaw,0))
            # The upper lip is the aim point. Keep it close to the fixed
            # origin at height and distance 2.6 blocks (scale .99).
            snout=(-1.36*lean,41.36,-41.64)
            sway[t],curl[t],turn[t]=aim(move[t],facing,snout,(-lean*1.47,9.51,4.26))
            gape[t]=(-28-2.11*sin(tick*.71),0,0)
        c.move(body,move)
        c.rot(body,{0:ZERO,1:ZERO})
        c.rot(neck,sway)
        c.rot(throat,curl)
        c.rot(head,turn)
        c.rot(jaw,gape)
        for s,n in SIDES:
            c.move('lid_'+n,{0:ZERO,1:ZERO})
            c.rot('arm_'+n,{0:ZERO,.11:(-2,4*s,-3*s),20/68:(4,6*s,18*s),
                            44/68:(1,-9*s,14*s),1:(4,6*s,18*s)})
            c.rot('wrist_'+n,{0:ZERO,.11:(7,4*s,-6*s),20/68:(7,11*s,-9*s),
                              44/68:(9,4*s,-6*s),1:(7,11*s,-9*s)})
            claws(c,'front_'+n,s,False,'spray')
            claws(c,'back_'+n,s,True,'spray')
        carriage(c,path,'spray')

    for name,t,heave,pitch,yaw,flap,jaws,sweep in [
        ('m1',2.22,5,13,-31,37,17,9),('m2',1.48,2,6,21,13,6,7),
        ('m3',1.77,-4,42,-16,-7,0,-11),('m4',1.61,-2,38,-22,44,34,5),
        ('m5',1.7,2,4,-53,9,8,35),('m6',1.45,4,9,13,59,22,-8),
        ('m8',1.28,5,29,-8,52,21,12),
        ('m9',1.51,7,0,17,27,4,-16),('m10',1.42,-3,19,-6,-3,3,4),
        ('m11',1.8,5,-4,26,28,28,-13),('m12',1.59,-4,34,14,-32,16,-7),
        ('m13',1.57,-4.61,8,-17,-33,12,18),('m14',1.89,7,-22,-5,51,33,8),
        ('m15',1.36,-4.09,19,27,-14,0,10),('m16',2.07,-3,0,-7,53,8,19),
        ('m17',1.45,-4,13,-23,-18,14,10),('open',1.54,-3,18,11,6,4,9),
        ('cast',1.75,4,23,9,31,34,-7),('die',2.27,-4.13,35,-19,-28,0,8)]:
        c=r.clip(name,t)
        c.attack(body,(0,-1,2),(0,heave,-2),(0,.7,-1),move=True)
        c.attack(body,(7,-yaw*.55,1),(-9,yaw*.61,4),(-2,6,2))
        c.attack(neck,(15,yaw,-8),(-pitch,-yaw,6),(-3,-8,3))
        c.attack(throat,(-5,-11,2),(-pitch*.51,12,-3),at=.55)
        c.attack(head,(-11,-yaw,5),(pitch*.43,yaw,-7),(3,4,1),at=.55)
        if name=='m4':c.attack(jaw,(-jaws,0,0),(2,0,0),(-7,0,0))
        else:c.attack(jaw,(-2,0,0),(-jaws,0,0),(-3,0,0))
        for s,n in SIDES:
            # On low attacks the elbow absorbs the downstroke. Limit
            # extension before the outermost ice finger meets the floor.
            low={'m4':11,'m6':26,'m8':27,'m16':7}.get(name,flap*.68)
            c.attack('arm_'+n,(7,-21*s,flap*.52*s),(-7,s*17,-low*s),(0,-11*s,13*s))
            c.attack('wrist_'+n,(18,-27*s,14*s),(-19,14*s,-flap*.48*s),at=.59)
            claws(c,'front_'+n,s,False,name)
            claws(c,'back_'+n,s,True,name)
        carriage(c,path,name,sweep)
    return r
