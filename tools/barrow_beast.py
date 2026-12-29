"""The Gravekeeper, an empty stone coffin bearing a pair of loose doors.
A chained censer balances the iron digging blade in the opposite hand."""
from math import sin, cos, pi, degrees, atan2
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import keel, taper
from beast_steps import add, align, apply, angles, difference, frame, length, matrix, product, transpose
from rig_art import Rig, SIDES, ZERO, arc, vector


def gravekeeper():
    r=Rig('overhaul/gravekeeper',{
        'pit':'030314 090519 10091c 191226 342439',
        'slate':'201524 312636 4e404d 746373 a8908c',
        'carving':'392734 54404b 735e60 968881 c7a889',
        'porphyry':'291725 503049 784467 a76580 d08794',
        'brass':'482318 824321 b46c2c e39e4e f9cf71',
        'gold':'85422c bf7339 df9b46 f3c76b fff1a3',
        'bone':'725041 ab8160 d8ae88 f0cfa8 fff0d5',
        'sinew':'260f27 3e173b 652153 902f72 b5448b',
        'purple':'231330 401745 671c62 8b287b ba49ad',
        'iron':'201827 382f44 5a4954 928272 bca28e',
        'glass':'25183c 472859 6a397a 9f60bc d291ef',
        'wood':'341b1d 5a2f21 7f4127 ae6236 ca8c4f',
        'flame':'6910c1 c84fff f4caff',
        'stare':'a626ba f528ff ffe6fc',
        'pearl':'d039ef ffaff5 ffffff',
    },{'stare':'eyes','pearl':'eyes','flame':'glow'})
    def stone(x,y):
        if x in [0,9] or y in (0,31): return 'brass',2
        if x in [1,8]: return 'iron',3
        if y%9==2 and x in (2,7): return 'gold',3
        if y%7==4 and x==4: return 'porphyry',2
        if (y+(x>5))%6==0:return 'slate',1
        if (y+2*x)%17==3 and x<5:return 'carving',2
        if (y+2*x)%17==4 and x<5:return 'carving',3
    def edge(x,y):
        if x in (0,14):return 'iron',3
        if y==0 or y==1 and x<7:return 'carving',4
        if y in (6,11,12) and x in (2,12):return 'gold',3
        if x==7:return 'brass',1
        if (y-2*x)%13<2 and y<7:return 'slate',1
        if y>12:return 'iron',1
    r.texture('door',10,32,stone)
    r.texture('spade',15,15,edge)
    trunk=r.joint('coffin',0,25,0)
    bands(trunk,'slate',R(9.14,11.01,9.37,1.71,0,2.1),R(25.39,20.71,13.61,2.47,0,2),
          R(41.43,22.83,13.89,2.61,0,2),R(49.68,5.19,11.42,1.64,0,1.61))
    cut(trunk,'pit',R(14.73,10.71,4.39,.67,0,-4.52),R(44.39,19.52,4.35,.69,0,-4.52))
    bevel(trunk,'iron',0,28,8.61,13.14,29.93,3.79)
    bevel(trunk,'brass',0,30,10.63,1.11,25.1,.64)
    bevel(trunk,'brass',0,35,10.63,12.61,1.02,.74)
    gaze=trunk.joint('gaze',0,32.43,-6.85)

    def skull(b,x,y,z,s):
        keel(b,'gold',(z+1.67*s,x,y,2.1*s,2.83*s,.27),(z,x,y,3.66*s,3.34*s,.28),
             (z-1.31*s,x,y,3.25*s,3.17*s,.29))
        bevel(b,'gold',x,y-1.68*s,z-.14*s,2.39*s,1.48*s,2.64*s,.24)
        bevel(b,'pit',x,y-.84*s,z-1.34*s,.53*s,.69*s,.41*s,.26,rz=45)
        for i in (-1,1):
            bevel(b,'pit',x+i*.83*s,y-.09*s,z-1.45*s,1.09*s,.69*s,1.03*s,.26,rx=-90)
            bevel(b,'pit',x+i*.41*s,y-2.04*s,z-1.48*s,.19*s,.89*s,.39*s)

    for s,n in SIDES:
        taper(gaze,'purple',(s*1.67,36.02,-6.87,.14),(s*1.67,33.37,-7.01,1.17),
              (s*1.67,30.71,-6.87,.12))
        taper(gaze,'stare',(s*1.67,35.83,-7.11,.16),(s*1.67,33.36,-7.41,.63),
              (s*1.67,30.96,-7.14,.17))
        bevel(gaze,'pearl',s*1.67,33.31,-7.78,.56,1.08,.26)
        trunk.box('brass',s*8.34,28,-6.01,1.09,31,2.67)
        trunk.box('iron',s*10.1,28,-5.22,2.25,36,3.61)
        trunk.beam('slate',(s*12,43,0),(0,51,0),5.2,13.72)
        trunk.beam('carving',(s*12.33,43.7,-6),(0,51.34,-6),3.4,4.56)
        trunk.beam('gold',(s*10,42,-7.59),(0,48.31,-7.59),1.23,1.91)
        trunk.beam('brass',(s*7.81,39.33,-6.69),(0,44.91,-6.69),1.07,1.81)
        for j in range(3):
            x=s*(3.16+3.79*j)
            bevel(trunk,'slate',x,50.53-2.51*j,-5.87,.49,3.79,4.67,.19,rz=-s*31)
            bevel(trunk,'carving',x,52.04-2.51*j,-5.9,3.24,.73,4.71,.18,rz=-s*31)
        door=trunk.joint('door_'+n,s*10,31,-7)
        x=s*10.46
        cut(door,'slate',R(10.61,6.04,5.64,.79,s*7.57,-9.03,-s*.39),
            R(43.84,9.11,6.01,.97,s*12.28,-9.13,s*.47),north='door')
        bevel(door,'carving',s*12.36,43.96,-9.24,9.49,1.87,6.71,.13,rz=s*24)
        bevel(door,'brass',s*7.62,10.67,-9.24,6.62,1.39,6.14,.16,rz=-s*19)
        strip(door,'gold',(s*8.3,14.81,-12.21),(s*12.41,41.81,-12.34),.66,.81)
        strip(door,'gold',(s*9.01,37.51,-12.53),(s*14.14,37.91,-12.57),.71,.79)
        strip(door,'gold',(s*7.24,16.87,-12.39),(s*10.33,16.91,-12.37),.57,.61)
        for side in (-1,1):
            strip(door,'brass',(s*(7.57+side*2.77),10.73-1.12*side,-11.81),
                  (s*(12.28+side*4.03),43.84+1.91*side,-12.03),.49,.73)
        skull(door,x,31.83,-13.09,1.03)
        # The chains catch on the side of each door and swing freely.
        # One ring hangs lower, as if it lost a link to an old burial.
        x=s*14.21
        y=29.36
        z=-8.47
        end=9 if s>0 else 7
        strip(door,'iron',(s*12.49,y,z),(x,y,z),1.73,2.73)
        bevel(door,'brass',x,y,z,1.77,1.39,1.61)
        chain=door.joint('chain_'+n,x,y,z)
        for k in range(end):
            u=y-.52-k*2.39
            if k%2:
                bevel(chain,'iron',x,u,z,.63,3.51,1.93,.2)
            else:
                for dx in (-1,1):
                    bevel(chain,'iron',x+dx*.79,u,z,.53,2.86,.78)
                    bevel(chain,'iron',x,u+1.33*dx,z,1.47,.59,.77)
        v=u-3.16
        chain.hoop('brass',x,v,z,1.83,.67,.77,8)
        bevel(chain,'gold',x,v-2.09,z,.71,1.03,.86,rz=45)
        # The two hands are suspended from the stumps of the dead king's sleeves.
        sleeve=trunk.joint('sleeve_'+n,s*9.6,31,1)
        strip(sleeve,'sinew',(s*9.24,29.7,1),(s*19.84,23.18,2),7.41,7.67,end=(5.83,5.98))
        strip(sleeve,'slate',(s*14.31,25,1),(s*19.16,22.81,2),6.79,6.51,end=(8.22,8.49))
        # A ragged outer wrap trails the elbow clear of both chains.
        # Vary the edge on the two arms instead of mirroring a fringe.
        for k in range(5):
            x=s*(16.71+k*1.39)
            h=((12.78,9.14,8.72,4.51,9.66) if s>0 else (11.31,9.73,14.11,7.93,11.37))[k]
            z=3.34-(k-2)**2*.51
            taper(sleeve,'purple' if k%2 else 'sinew',(x,23.83,z,1.93,2.06),
                  (x+s*1.21,19.41,z+.73,2.18,1.84),(x+s*1.27,h+3.44,z+.96,1.52,1.44),
                  (x+s*1.97,h,z+.83,.23,.31))
            if k in (0,3):
                strip(sleeve,'sinew',(x+s,20.17,z-.71),(x+s*.76,h+2.16,z-.89),
                      1.14,.87,end=(.17,.21))
        hand=sleeve.joint('fist_'+n,20*s,23,1)
        strip(hand,'bone',(19*s,23.37,2),(25.04*s,27.31,-5.89),3.66,3.73,end=(2.76,2.53))
        bevel(hand,'iron',22.63*s,25.13,-3.97,5.46,2.13,5.41,.29,rx=28,rz=19*s)
        if s>0:
            # The shaft passes between a tucked thumb and four stacked
            # knuckles. Both end joints stay in the handle's parent frame.
            bevel(hand,'bone',24.79,28.43,-5.51,5.94,6.63,3.71,.22,rz=-12)
            for k in range(4):
                y=25.93+1.84*k
                x=24.93+.38*k
                taper(hand,'bone',(x+1.93,y-.29,-5.81,1.81,2.11),
                      (x+2.64,y-.46,-8.89,1.71,1.97),(x+1.49,y-.13,-10.19,1.74,1.81),
                      (x-1.47,y+.59,-10.13,1.61,1.51),(x-2.17,y+.74,-8.71,1.33,1.44))
            taper(hand,'bone',(21.21,26.19,-5.91,2.17),(21.69,29.27,-7.71,2.13),
                  (23.44,31.41,-8.87,1.88),(25.17,31.86,-9.24,1.53))
        else:
            bevel(hand,'bone',-25.41,28.56,-6.57,6.98,6.43,4.71,.26,rz=9)
            for k in range(4):
                x=-22.41-k*1.84
                y=31.25+(1.16 if k in (1,2) else -.19)
                taper(hand,'bone',(x,29.38,-6.49,1.57,1.93),(x,y,-7.47,1.59,1.83),
                      (x-.51,y-.73,-10.39,1.56,1.79),(x-.49,y-4.19,-11.06,1.48,1.47),
                      (x-.26,y-5.31,-9.47,1.27,1.34))
            taper(hand,'bone',(-22.31,27.08,-7.13,1.97),(-21.46,28.41,-9.63,1.66),
                  (-23.13,29.31,-11.31,1.51))
    skull(trunk,0,47.37,-9.16,1.43)
    gaze.translate(0,-1.27,0)
    bevel(trunk,'carving',0,51.6,-1.18,3.21,3.16,14.16,.23)
    bevel(trunk,'gold',0,51.47,-9.37,.93,3.89,1.73)
    bevel(trunk,'brass',0,51.81,-9.34,3.59,.81,1.53)
    for i in range(7):
        x=(i-3)*2.37
        tail=trunk.joint('burial_silk'+str(i),x,22,-7.46)
        length=(13,16,19,21,18,17,15)[i]
        direction=(i-3)*.39
        taper(tail,'sinew' if i%3 else 'purple',(x,23.91,-7.31,3.23,2.91),
              (x*.73,16.53,-8.49,3.64,2.69),(x-direction,10.01,-9.17,2.67,2.11),
              (x-1.17,22.13-length,-9.71,.27,.39))
        strip(tail,'purple',(x,18.37,-10.41),(x-.83,24.11-length,-10.36),1.61,.9,end=(.17,.21))
        if 2<=i<=4:
            # One side of the shroud unfurls from behind the left eye,
            # twists over the chest, and splits over the lower rail.
            dx=(i-3)*1.04
            ink=('sinew','purple','porphyry')[i-2]
            taper(tail,ink,(dx-3.17,30.17,-7.21,1.16,1.43),
                  (dx-2.17,26.66,-8.66,1.74,1.36),(dx-.29,22.44,-10.13,2.39,1.52),
                  (dx+1.76,18.61,-12.14,2.14,1.47),(dx+3.07,13.46,-13.28,1.73,1.39),
                  (dx+2.62,9.63-2.31*(i-2),-13.19,.24,.37))
        strip(tail,'porphyry',(x,19.49,-9.66),(x+.71,27.21-length,-10.71),.57,.63,end=(.16,.29))
    # The shovel hangs on the portrait's left and the censer on its
    # right. Mirror both arms' acceleration with the exchanged props.
    spade=r.joints['fist_right'].joint('spade',25.3,29,-8)
    strip(spade,'wood',(22.23,13.79,-8),(28.93,45,-8),1.97,1.91)
    spade.hoop('gold',22.1,13.63,-8,1.94,.91,1.11,8)
    bevel(spade,'brass',22.39,16.31,-8,3.16,2.84,3.17,.26,rz=-12)
    bevel(spade,'gold',22.7,17.45,-8,3.67,.89,3.39,.21,rz=-12)
    bevel(spade,'brass',27.13,37.33,-8,2.93,2.94,2.78,.26,rz=-12)
    bevel(spade,'gold',27.49,38.36,-8,3.16,1.28,3.17,.26,rz=-12)
    bands(spade,('iron','carving'),R(38.89,12.51,2.46,.39,27.39,-8,.21),
          R(49.14,12.91,2.86,.51,29.73,-8,.21),R(53.21,1.47,2.66,.38,30.61,-8,.21),north='spade')
    strip(spade,'gold',(27.31,38.83,-9.37),(30.17,50.91,-9.61),.81,.74)
    strip(spade,'gold',(26.93,47.49,-9.53),(31.87,46.31,-9.62),.81,.83)
    for s,n in SIDES:
        strip(spade,'slate',(27.36+s*5.74,37.66+s*1.19,-8.14),
              (29.73+s*5.84,49.11+s*1.21,-8.16),2.01,3.14)
        strip(spade,'bone',(27.29+s*6.67,37.16+s*1.24,-8.31),
              (29.78+s*6.74,49.19+s*1.25,-8.33),.61,3.27)
    lamp=r.joints['fist_left'].joint('censer',-25.33,28,-8)
    lamp.hoop('iron',-25.31,24.27,-8,2.67,.97,1.09,8)
    bevel(lamp,'iron',-25.31,21.41,-8,2.47,2.17,2.41)
    bands(lamp,('brass','iron','brass'),R(16.97,9.54,9.54,1.89,-25.32,-8),
          R(17.93,9.61,9.61,1.95,-25.32,-8),R(19.87,5.71,5.71,1.44,-25.32,-8),
          R(20.94,5.61,5.61,1.31,-25.32,-8))
    bands(lamp,('glass','flame','flame'),R(8.61,4.81,4.79,1.27,-25.32,-8),
          R(10.61,5.23,5.27,1.71,-25.32,-8),R(12.93,2.71,2.63,.64,-26.11,-8),
          R(15.94,.39,.34,.13,-25.53,-8))
    taper(lamp,('flame','pearl'),(-24.31,9.53,-10.71,2.03),(-23.79,12.36,-10.76,.93),
          (-24.59,14.71,-10.71,.17))
    taper(lamp,'flame',(-26.31,9.23,-9.53,1.88),(-27.71,10.92,-9.54,1.17),
          (-27.41,12.16,-9.23,.19))
    bevel(lamp,'slate',-25.32,8.21,-8,9.52,1.87,9.51,.22)
    bevel(lamp,'gold',-25.32,7.61,-8,9.54,.47,9.54,.22)
    strip(lamp,'purple',(-25.32,7.53,-8),(-25.32,3.84,-8),3.31,3.31,end=(.23,.39))
    for i in range(8):
        p=arc(-25.32,-8,4.36,i*45+22.5)
        bevel(lamp,'iron',p[0],12.76,p[1],.57,9,.61,.21)
        bevel(lamp,'gold',p[0],17.57,p[1],.97,.71,.96,.19)

    # Slim the reliquary inside the elbows. Leave the action wrist
    # pivots and the shovel edge in their original physical positions.
    def narrow(v):
        x,y,z=v
        return x*.807,y,z
    for name in ('coffin','door_left','door_right'):
        part=r.joints[name]
        part.point=narrow(part.point)
        part.data['pivot']=vector(part.point)
        for box in part.boxes:
            for field in ('origin','size','pivot'):
                if field in box:box[field]=vector(narrow(box[field]))
            for section in box.get('wildercord_sections',[]):
                x,z,w,d,edge,rise,drop=section
                section[:]=vector((x*.807,z,w*.807,d,edge*.807,rise/.807,drop))
    for s,n in SIDES:
        r.joints['chain_'+n].translate(-2.53*s,0,0)

    for clip,t,walk in [('idle',4.12,False),('walk',1.86,True)]:
        c=r.clip(clip,t,True)
        c.sway(trunk,(.41,.53,0),base=(0,1.58,0),move=True)
        c.sway(trunk,(6 if walk else 2,3.71,1.66),.19)
        c.sway(gaze,(.66,-.53,0),.4,move=True)
        for i in range(7): c.sway('burial_silk'+str(i),(-16 if walk else -6,3,-5),i*.09)
        c.sway(spade,(-3,4,-3),.65)
        for s,n in SIDES:
            c.sway('chain_'+n,(10 if walk else 4,3,7),.53+s*.04)
            c.sway('door_'+n,(1,4*s,s*1.74),.18,base=(0,s*6,0))
            c.sway('sleeve_'+n,(4,4*s,2*s),s*.25,base=(0,s*8,-14 if s>0 else -8))
            c.sway('sleeve_'+n,(.39*s,0,0),s*.17,base=(-3.11 if s>0 else 4.14,0,0),move=True)
            c.sway('fist_'+n,(3,5,-3*s),.25,base=(0,-s*8,14 if s>0 else 2))
        pendulum(c,walking=walk)
    # Rest pivots are unchanged except for the exchanged tools. The
    # shoulder now sends the shovel in front of the doors. Each row
    # supplies the coffin, sleeve, wrist and tool at the release marker.
    contact={
        'm1':((-5,19,-4),(-17,31,4),(-13,8,-13),(-48,2,-20)),
        'm2':((-3,24,-2),(-18,39,1),(-23,13,-7),(-20,-4,-47)),
        'm3':((0,9,0),(-8,37,4),(-6,-14,1),(-5,5,60)),
        'm7':((-9,16,-2),(-14,36,0),(-11,7,-7),(-78,-22,-51)),
        'm8':((-11,21,2),(-16,36,0),(-13,8,-7),(-74,-17,-46)),
        'm9':((-12,12,-3),(-25,16,2),(-19,9,-9),(-30,-10,-60)),
        'm10':((0,8,-1),(-8,39,3),(-18,-14,-5),(-25,24,64)),
        'm12':((-12,21,0),(-17,37,-2),(-12,-11,-4),(-90,-9,-33)),
    }
    for name,spadeArc,yaw,left,right,seal,tip,duration in [
        ('m1',82,46,51,-19,14,8,1.65),('m2',37,28,31,-15,-9,4,1.68),
        ('m3',13,0,14,14,-48,1,1.4),('m4',26,-6,13,8,22,6,1.58),
        ('m5',9,0,16,22,38,-15,1.6),('m6',19,4,-17,32,-34,15,2.14),
        ('m7',61,-27,17,41,23,11,1.76),('m8',12,-9,-9,58,16,24,1.7),
        ('m9',53,-48,35,36,17,9,1.32),('m10',22,3,35,-22,46,-1,1.51),
        ('m11',45,9,26,12,-22,4,1.34),('m12',7,-14,51,57,32,-21,2.26),
        ('m13',26,0,-11,18,7,14,1.56),('cast',9,6,18,44,27,-15,1.89),
        ('open',29,4,19,11,46,-18,1.63),('die',41,-14,-6,-8,53,-46,2.42)]:
        c=r.clip(name,duration)
        pose=contact.get(name,((-tip*.7,-yaw,8),(-19,17,5),(-19,-3,-21),(-20,spadeArc*.5,spadeArc)))
        if name=='m1':
            c.attack(trunk,(-5,-29,3),pose[0],(-5,35,2))
        else:
            c.attack(trunk,(tip,-yaw,-5),pose[0],(5,-6,0))
        c.attack(trunk,(0,2.6,2),(0,-1.72,-3),(0,0,-.63),move=True)
        c.attack(gaze,(.93,0,0),(-.76,.8,-2),ZERO,move=True)
        # The heavy blade moves before the loose lantern. A torsional wind-up
        # turns the biting edge of the spade across the front of the coffin.
        if name=='m1':
            c.attack(spade,(-75,-10,-37),pose[3],(-71,12,-7))
        else:
            c.attack(spade,(-14,0,-spadeArc*.7),pose[3],(3,-27,9))
        for s,n in SIDES:
            strength=left if s>0 else right
            if s>0 and name=='m1':
                c.attack('sleeve_'+n,(2,9,6),pose[1],(-15,42,4))
                c.attack('fist_'+n,(8,-13,-2),pose[2],(-18,8,-14))
            else:
                c.attack('sleeve_'+n,(-strength*.3,13*s,strength*s),pose[1] if s>0 else (-19,-17,-5))
                c.attack('fist_'+n,(32,-13*s,9*s),pose[2] if s>0 else (-19,3,21))
            c.attack('door_'+n,(3,seal*s,-s*3),(1,-s*27,s*6))
            c.attack('chain_'+n,(16,21,3*s),(-26,19*s,-13*s),(11,3,5),at=.65)
        for i in range(7):
            c.attack('burial_silk'+str(i),(-11,-13,10),(39,5,-11),
                     (21 if name=='die' else 13,9,-7),at=.51+i*.01)
            if name=='die':
                c.attack('burial_silk'+str(i),(0,1.34,0),(0,1.67,0),move=True)
        pendulum(c,strike=True)
    return r


def pendulum(c,walking=False,strike=False):
    """The cage swings from the palm under gravity, with a short lag
    behind the wrist. Lift the free shoulder on low shovel passes.
    """
    beats=[k/24 for k in range(25)]
    if strike:
        beats=[0,.091,.179,.252,.292,.326,.3416,.392,.45,.47,.48,.49,.5,.51,.52,.53,.54,
               .55,.56,.583,.6,.62,.644,.671,.706,.743,.78,.811,.8416,.879,.914,.956,1]
    anchor=c.rig.joints['censer'].point
    lifts={}
    twists={}
    for t in beats:
        parent,origin=frame(c,'fist_left',t,spherical=True)
        wrist=add(origin,apply(parent,anchor))
        if strike:
            torso,centre=frame(c,'coffin',t,spherical=True)
            upper,_=frame(c,'sleeve_left',t,spherical=True)
            pivot=add(centre,apply(torso,c.rig.joints['sleeve_left'].point))
            a=difference(wrist,pivot)
            x,y,z=a
            if wrist[1]<25.71:
                y=25.71-pivot[1]
                shrink=((length(a)**2-y*y)/(x*x+z*z))**.5
                lift=align(a,(shrink*x,y,shrink*z))
                upper=product(lift,upper)
                parent=product(lift,parent)
            lifts[t]=angles(product(transpose(torso),upper))
            pull=min(1,t/.3416)
            turn=min(1,max(0,(t-.47)/.2))
            release=min(1,max(0,(t-.67)/.33))
            pitch=(-13*pull*(1-turn)+24*turn)*(1-release)
            roll=(11*pull*(1-turn)-17*turn)*(1-release)
        else:
            pitch=(8 if walking else 4)*sin(2*pi*t+.39)
            roll=(6 if walking else 3)*cos(2*pi*t-.51)
        # A turn of the wrist rotates the suspension ring. The weight
        # of the lamp keeps its long axis near the world vertical.
        yaw=degrees(atan2(parent[0][2],parent[2][2]))
        desired=matrix((pitch,yaw*.54,roll))
        twists[t]=angles(product(transpose(parent),desired))
    if strike:
        c.tracks['sleeve_left'].pop('rotation')
        c.rot('sleeve_left',lifts)
    c.rot('censer',twists)
