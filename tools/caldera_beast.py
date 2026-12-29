"""A fallen foundry, walking on the knuckles of two crucibles."""
from math import pi,cos,sin,degrees
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig,SIDES,offset,backhand
from giant_steps import plant


def giant_colossus():
    r=Rig('overhaul/giant_colossus',{
        'pitch':'0e0913 180f1b 231720 32202c 462934',
        'stone':'17121b 261d26 372b33 4c3d47 634f5b',
        'scoria':'1c1222 302432 483440 62464b 8f6660',
        'ash':'201826 3b303b 55434b 71545a a8776e',
        'rim':'2b111a 4b1c1f 8b2d20 bf4927 e77334',
        'trunk':'1e1117 3b1d19 633322 884125 b7753d',
        'log':'47201e 733422 9f562d d5894a e8ac6e',
        'brass':'381e14 734327 965d2e c88741 edb757',
        'gilt':'713f23 a55c2c e39741 f1b75f fff285',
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

    def forge(x,y):
        # The bases of the chimney slats are still glowing white-hot.
        if x in (0,7):return 'ember',1+y//7
        if y<5:return 'ember',2
        if x in (1,6) or y<10:return 'vein',2+(x+y//4)%2
        return 'metal',1+int(y>13)+(x+y)%2
    r.texture('grate',8,20,forge)

    def rift(x,y):
        # Branching cooling seam in the tilted basalt columns.
        a=(8,7,7,7,8,9,9,9,9,9,7,5,4,4,4,4,5,6,6,6,5,5,4,4)[y]
        arm=3<=y<=10 and x==min(15,17-y)
        if x==a or arm:return 'metal' if 8<=y<13 else 'vein',3-(x+y)%3
        if x==a+1 or abs(x-(17-y))==1 and 3<=y<=10:return 'ember',2
        if abs(x-a)<3:return 'rim',2
        k=(x//3+int(y/4)+((x+2*y)%11==1))%3
        return ('scoria' if y<3 else 'stone'),k+1
    r.texture('fissure',16,24,rift)

    def billet(j,p,q,w):
        # A split oak centre protrudes from each iron rib.
        strip(j,'trunk',p,q,w*1.1,w,end=(w,w*.87),up='log')
        for u in (-.28,.12):
            strip(j,'log',offset(p,x=w*u,z=-w*.49),offset(q,x=w*u,z=-w*.43),
                  .64,.59,end=(.33,.46))

    def basalt(j,p,q,w,hot=False):
        strip(j,'scoria' if hot else 'stone',p,q,w,w*.95,lap=.47,end=(w*.92,w*.9),
              north='fissure' if hot else 'scoria',up='ash')
        bevel(j,'ash',*q,w*.99,1.87,w*.93,rx=19,rz=(-11 if p[0]>0 else 7))
    hips=r.root.joint('foundation',0,19,4)
    torso=hips.joint('basin',0,24,3)
    neck=torso.joint('brow',0,36,-12)
    jaw=neck.joint('jaw',0,31,-14)
    bands(hips,('pitch','stone','rim'),R(13,12,11,3,0,6),R(18,21,16,4,0,5),
          R(23,19,16,4,0,3),R(28,24,18,3,0,2))
    bands(torso,('pitch','ember','pitch'),R(20,16,12,3,0,3),R(26,26,20,6,0,1),
          R(37,37,28,6,0,1),R(44,33,27,5,0,2))
    bands(torso,('pitch','stone'),R(15.4,5,7,1.8,0,-3),R(28,23,14,4,0,-6),R(44,29,14,5,0,-6))
    # Back-slung pressure staves protect the cooled lip when viewed
    # from the opposite side of the ridge.
    for i in range(-2,3):
        strip(torso,'stone',(i*4.25,21.94+.81*abs(i),10.06),(i*5.61,40.81,15.81-.93*abs(i)),
              4.84,4.36,end=(6.3,6.51),south='fissure' if i%2 else 'scoria',up='ash')
        strip(torso,'ash',(i*4.25,31,13.23),(i*4.94,35.94,14.93),4.94,3.87,end=(4.51,5.43))
    # Exposed caldera. A central pool, deep lining and two
    # broken rims, canted down towards the tiny inset face.
    well=torso.joint('crater',0,41,2)
    bands(well,('pitch','ember','vein'),R(37,22,22,6,0,2),R(46,28,28,8,0,2),
          R(49,26.5,26.5,7.8,0,2),R(50.2,23.5,23.5,7,0,2),up='melt')
    for i in range(16):
        a=i*pi/8
        x,z=sin(a),-cos(a)
        h=(0,1,3,6,5,6,8,6,8,10,6,8,6,3,3,2)[i]
        # Flaring scorched inner wall. The back wall is taller and
        # catches the bright orange light just above the lava line.
        strip(well,'ember',(x*13,45,2+z*13),(x*15,48.9+.54*h,2+z*15),6.5,5.67)
        p=x*12.5,36.7,2+z*12.5
        q=x*16,49+h,2+z*16
        strip(well,'stone',p,q,6.84,6.81,end=(5.73,5.61),
              north='fissure' if i in (1,3,9,14) else 'scoria')
        bevel(well,'ash' if i%3==0 else 'scoria',*q,5.96,2.53,5.71,.17,
              ry=-degrees(a),rx=4+i%3,rz=(-6,5,-2,1)[i%4])
        if i%3==0:
            bevel(well,'stone',x*12.61,48+h*.61,2+z*12.61,3.36,4.2,3.02,ry=-degrees(a))
    # The wall has broken open by the north spillway. Dark
    # crust floats in the pool, displaced around the brighter runnels.
    for x,z,w in ((-7,-4,3.8),(2,-6,4.3),(4.7,5,3.),(-5.7,9,4.7)):
        bevel(well,'rim',x,50.17,z,w+.74,.83,w*.92)
        bevel(well,'stone',x,50.45,z,w,1.51,w*.72,rz=x,ry=z*3,up='ash')
    taper(well,('vein','metal','vein','ember'),(-2.23,50,-8,2.35),
          (-2.97,50.74,-12.72,2.48),(-3.17,49.46,-17.35,1.79),
          (-3.11,44.27,-17.44,1.23),(-1.13,40.02,-15.4,1.02))
    strip(well,'metal',(-3.47,49.14,-17.96),(-3.43,46.6,-17.98),.57,.61)
    for s in (-1,1):
        taper(well,('vein','ember','vein'),(s*5,50.2,-9,.87),(s*5.8,50.72,-14.5,.98),
              (s*5.28,43.3,-15.7,.85),(s*6.8,39,-14.3,.69))
    # Low coal mask beneath a heavy uneven overhang.
    keel(neck,('stone','pitch'),(-10,0,36,15,16,.25),(-18.1,0,35.4,17,14,.29),(-21.2,0,35,12,10,.19))
    bevel(neck,'rim',0,37,-20.32,13,4,3.02)
    bevel(neck,'pitch',0,35.3,-21.29,12.2,6.2,2.41)
    keel(neck,('trunk','scoria'),(-21.3,0,34.1,4.7,3.6,.23),(-23.4,0,33.8,5.2,2.89,.23),
         (-24.6,0,33.6,3.81,2.46,.15))
    bevel(neck,'log',0,34.95,-23.95,3.49,.7,1.04)
    bands(neck,('scoria','ash'),R(37.81,4.2,5.5,.77,0,-21.7),R(42.25,8.83,8.1,1.66,0,-20.8),
          R(43.2,7.69,7.55,1.04,0,-20.93))
    bevel(jaw,'pitch',0,31.65,-21.47,7.27,.91,2.36)
    cut(jaw,'stone',R(28.74,6.7,4.05,.85,0,-19.79),R(31.31,8.59,4.36,.86,0,-20.42))
    taper(jaw,('trunk','rim'),(0,30,-17.9,5.2,5.6),(0,25.11,-17.3,4.3,4.2),(0,21,-16,1.01,1.52))
    for s,n in SIDES:
        bevel(neck,'ember',s*3.27,36.38,-22.45,3.65,1.83,1.29,.26,rz=s*22)
        bevel(neck,'gold',s*3.01,36.46,-23.05,1.51,.71,.46,rz=s*20)
        strip(neck,'stone',(s*.35,36.82,-23.52),(s*6.72,39.26,-22.58),1.72,1.76,end=(2.92,2.96))
        cross(neck,('scoria','scoria'),s,(.42,40.09,-21.25,4.49,7.49,.19),
              (5.9,40.41,-20.13,6.79,9.04,.15),(10.05,40.73,-18.89,4.91,7.02,.21),up='ash')
        bevel(neck,'ash',5.7*s,43.22,-20.3,8.62,1.11,7.91,rx=-7,ry=-s*14,rz=s*3)
        taper(neck,('stone','scoria'),(s*6.55,40.15,-18.9,5.8,4.2),
              (s*7.03,34.33,-19.65,4,5.09),(s*7.6,28.38,-19.27,2.09,3.2))
        strip(neck,'ash',(s*6.91,35.42,-22.19),(s*7.42,29.56,-21.58),1.12,.76,end=(.48,.43))
        strip(neck,'scoria',(s*1.64,34.34,-23.2),(s*3.7,32.4,-22.8),1.8,1.87,end=(1.3,1.45))
        strip(neck,'ash',(s*.28,42.95,-25.67),(s*6.17,43.65,-24.91),.89,1.77)
        bevel(neck,'stone',s*2.14,40.39,-24.48,4.35,4.94,2.08,.13,ry=s*7,rz=s*4,up='ash')
        bevel(neck,'scoria',s*6.33,40.51,-23.95,4.09,4.75,2.13,.12,ry=-s*9,rz=s*2,up='ash')
        strip(jaw,'trunk',(s*1.43,28.51,-20.34),(s*.78,21.07,-17.99),
              2.45,3.47,end=(1.32,2.53),north='rim')
        for i in range(2):
            x=s*(1.68+2.68*i)
            taper(jaw,('pitch','rim'),(x,30.6,-18.22,3.51,5.1),(x,26.4,-17.42,2.9,4),
                  (x*.81,23.46+2*i,-16.77,1.62,2.94))
        strip(torso,'scoria',(s*8.6,33,-10.17),(s*13.2,43.89,-10.32),4.58,5.7,
              end=(4.12,5.44),north='cooling',up='ash')
        for i in range(3):
            z=-8+i*9
            strip(torso,'stone',(s*(7+i),22,z),(s*19.7,39,z-2),6,7,end=(10,9.62),
                  north='fissure' if i!=1 else 'scoria')
            billet(torso,(s*10,34,z),(s*(21+i),47,z+1),4.11)
        thigh=hips.joint('thigh_'+n,8*s,19,6)
        shin=thigh.joint('hock_'+n,12*s,11,3)
        strip(thigh,'pitch',(7*s,20,5),(12*s,11,3),13,14,end=(10,11))
        for i in range(2):
            billet(thigh,((8+i*3.7)*s,19,0),(s*(12+i*3.7),10,-1.03),3.7)
        strip(thigh,'stone',(11*s,20,6),(15*s,10,5),8,12,end=(4.8,9.34),up='ash')
        bevel(thigh,'scoria',s*15.4,14.9,-1.4,5.25,4.75,5.5,rx=9,rz=-s*23)
        strip(shin,'stone',(12*s,13,3),(13*s,5,8),9,10,end=(6.7,8.81),north='cooling')
        foot=shin.joint('sole_'+n,12*s,4.71,5)
        bands(foot,'pitch',R(.31,13,15,2.42,s*13,5),R(3.2,13.4,16.3,3.42,s*13,5),
              R(7.2,9.61,13,2.83,s*13,6))
        for i in range(3):
            x,z=s*(8.87+i*4.31),-1.3+(i-1)**2
            cut(foot,'scoria',R(.16,4.2,7.15,1.1,x,z),R(4.81,3.78,6.91,.81,x,z+1.16))
        vent=torso.joint('foundry_'+n,20*s,40,1)
        base=(17.32*s,42.57,2)
        lip=(23.61*s,55.87,2)
        strip(vent,'ember',base,lip,10,10,end=(7.79,7.79))
        for i in range(8):
            x,z=cos(i*pi/4),sin(i*pi/4)
            p,q=offset(base,x=x*5,z=z*5),offset(lip,x=x*4,z=z*4)
            strip(vent,'stone',p,q,1.71,1.77,end=(1.45,1.58))
            a=(i+.5)*pi/4
            u,v=cos(a),sin(a)
            strip(vent,'vein',offset(base,x=4.89*u,z=4.89*v),offset(lip,x=3.87*u,z=3.87*v),
                  2.37,2.45,end=(1.89,2.06),north='grate',south='grate',east='grate',west='grate')
        bevel(vent,'stone',*lip,11.38,3.86,11.38,.28,rz=-s*22)
        bevel(vent,'ash',s*24.29,57.6,2,11.48,1.17,11.48,.28,rz=-s*22)
        bevel(vent,'pitch',s*24.48,58.09,2,8.75,.74,8.75,.28,rz=-s*22)
        arm=torso.joint('bicep_'+n,s*19,36,0)
        elbow=arm.joint('pillar_'+n,s*28,24,-6)
        fist=elbow.joint('crucible_'+n,s*24,14,-16)
        taper(torso,('vein','ember','vein','metal','ember'),(13.25*s,43.3,-13.4,1.14),
              (13.01*s,40.88,-14.89,1.31),(16.77*s,39.71,-14.1,1.02),
              (17.32*s,35.74,-14.02,1.31),(19*s,32.94,-13.86,.93),(19.48*s,30,-12.1,1.17))
        strip(arm,'ember',(21*s,39,0),(28*s,22,-7),15.4,16,end=(12.7,13))
        bands(arm,('stone','scoria'),R(32,13,14,4,s*23,-1),R(40,18,19,5,s*22,-1),
              R(44,11,13,4,s*21,-1),rx=-9,rz=-s*14,north='fissure')
        for i in range(3):
            x=s*(14.79+5.6*i)
            if i!=1:
                billet(arm,(x+3.9*s,35.17,-10.3),(x-.76*s,47.92-i*1.64,-10.66),3.87)
            else:
                strip(arm,'stone',(x+3.9*s,35.17,-10.06),(x-.17*s,41,-9.86),
                      8.48,8.79,end=(6.42,6.91),up='ash')
            strip(arm,'stone',(x+5*s,22,-12),(x,37-i,-8),4.92,6.45,end=(5.66,8.5),
                  north='fissure' if i==1 else 'scoria',up='ash')
        for i in range(4):
            x=s*(16+i*4.42)
            strip(arm,'stone',(x+6.6*s,20,-1.46),(x,40-i*.4,5.71-.8*abs(i-1)),
                  4.9,6.11,end=(5.65,6.79),south='fissure' if i%2 else 'scoria',up='ash')
        strip(arm,'scoria',(s*34.91,20.72,-5.16),(s*28.4,39,-.7),5.72,8.62,
              end=(5.41,11.97),east='fissure',west='fissure')
        billet(arm,(s*29.5,21,-8.7),(s*27.2,36,-5.7),5.15)
        cross(arm,('scoria','stone'),s,(24,38,-4,8,16,.18),(29.2,37,-4,8.7,17,.23),
              (34.2,34,-4,4.71,11,.26))
        for i in range(2):
            x=(29+i*3.56)*s
            strip(arm,'scoria',(x,36.4,-11.4),(x+3*s,32.7,-11.6),4.61,5.53,
                  end=(4.41,4.8),up='ash')
        bands(elbow,('ember','pitch'),R(12,18,18,5,s*24,-17),R(23,17.3,18,5.12,s*28,-11),
              R(28,14,15,4.11,s*28,-6))
        for i in range(4):
            x=s*(17.5+4.83*i)
            basalt(elbow,(x,14,-23),(x+3.1*s,24+(i%2)*4-i,-14),4.71,i==1)
            if i>1:
                billet(elbow,(x,18,-5),(x+5.42*s,32-i,-6),4.6)
        for i in range(3):
            x=s*(21.71+4.7*i)
            strip(elbow,'stone',(x,13.76,-24.81),(x+3.2*s,22+(i%2)*5.28,-17.74),
                  5.55,6.81,end=(4.51,6.64),north='fissure' if i!=2 else 'scoria',up='ash')
        for i in range(3):
            z=-16+i*5.38
            basalt(elbow,(31*s,12,z),(s*36,21+i,z+5.54),5.59,i==0)
        for i in range(3):
            x=s*(21.59+5.77*i)
            strip(elbow,'stone',(x,12.6,-10.71),(x+3*s,24.3,-3.31),6.01,5.42,
                  end=(5.73,6.9),south='cooling' if i==1 else 'scoria')
        # The binding slopes outward together with all four knuckles.
        # Build the rivets in its local frame so the silhouette reads
        # correctly in backhand as well as on the planted fist.
        p=(24*s,13.25,-17.96)
        turn={'rz':-s*14,'pivot':p}
        bevel(fist,'pitch',24*s,10,-17.41,20,12,21,.22)
        bevel(fist,'brass',*p,21.41,5.77,23.45,.24,**turn)
        for y in (10.55,15.94):
            bevel(fist,'gilt',s*24,y,-17.96,21.8,.61,23.84,.24,**turn)
        for u in (-1,1):
            for v in (-1,0,1):
                # Square studs. A lip of dark forged iron under each
                # cap leaves a readable shadow even at arena distance.
                bevel(fist,'trunk',s*24+v*6.34,13.18,-17.96+u*11.82,
                      3.64,3.58,1.42,.08,**turn)
                bevel(fist,'gilt',s*24+v*6.34,13.39,-17.96+u*12.39,
                      2.82,2.79,1.65,.11,up='gilt',**turn)
                bevel(fist,'trunk',s*24+u*10.72,13.18,-17.96+v*7.09,
                      1.41,3.64,3.67,.08,**turn)
                bevel(fist,'gilt',s*24+u*11.29,13.39,-17.96+v*7.09,
                      1.71,2.73,2.84,.11,**turn)
        bevel(fist,'ember',24*s,6.51,-18.33,18.4,8.82,17.11,.21)
        for i in range(4):
            k=i-1.5
            x=s*(24+k*4.92)
            z=-23+.74*abs(k)
            h=8.47-k*.87
            join=4.33+(.85,-.55,.15,1.22)[i]
            bands(fist,('pitch','stone'),R(.16,4.18,10,1.22,x-s*.73,z+.25),
                  R(3.41,4.74,13.41,.93,x,z),R(h+2.95,4.52,13.72,1,x+s*.97,z+1.11),
                  north='cooling' if i==2 else 'scoria')
            strip(fist,'scoria',(x,join+.92,-28.1+abs(k)),(x+s*1.18,h+1.93,-26.72+abs(k)),
                  4.52,5.74,end=(4.31,4.93),up='ash')
            strip(fist,'stone',(x,join,-27.93+abs(k)),(x-s*.91,1.34,-26.84+abs(k)),
                  4.51,5.67,end=(4.04,4.9),north='scoria')
            if i>0:
                taper(fist,('ember','vein','metal'),
                      (x-s*2.34,1.76,-29.48+abs(k),.42),
                      (x-s*2.16,join+.13,-30.78+abs(k),.87),
                      (x-s*2.39,h-.37,-30.39+abs(k),.71),
                      (x-s*1.73,h+3.29,-29.25+abs(k),.44))
            strip(fist,'ember',(x-1.94,join+.06,-30.66+abs(k)),
                  (x+1.95,join+.25,-30.66+abs(k)),.63,.72)
            bevel(fist,'stone',x+s*.29,join+2.67,-29.65+abs(k),
                  4.26,3.92,3.11,.16,up='ash',rz=s*(6+i*3),rx=8)
            strip(fist,'stone',(x-.39*s,2.67,-18.13),(x+s*.51,6.39,-10.22),4.89,5.41,
                  end=(4.73,6.89),south='fissure' if i==1 else 'stone',down='scoria')
        taper(fist,'scoria',(s*15.96,10.37,-14,6.33,10),(s*13.72,5.07,-17,5.11,7.22),
              (s*15.92,2.55,-20.36,4.13,5.63))
        taper(hips,('rim','ember','rim'),(s*9.91,23,-6.45,1.71),
              (s*8.66,20.21,-5.65,1.46),(s*6.42,18.77,-4.13,.81),(s*6.27,16,-.46,.48))
        strip(hips,'stone',(s*7.32,22,-6.66),(s*3.31,14.37,-1.94),4.32,5.4,
              end=(3.94,3.42))
    foundry_motion(r)
    for name,c in r.clips.items():
        for _,n in SIDES:
            plant(c,name.split('.')[-1],('thigh_'+n,'hock_'+n,'sole_'+n),
                  ('bicep_'+n,'pillar_'+n,'crucible_'+n),[],iron=True)
    backhand(r,'m2','m28')
    return r


def foundry_motion(r):
    for step in (False,True):
        c=r.clip('walk' if step else 'idle',1.93 if step else 4.25,True)
        c.sway('root',(0,.43 if step else .21,0),.22,(0,1.31,0),cycles=2,move=True)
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
            c.sway('foundry_'+n,(3,s*1.41,s*2),phase+.28)
    # Weight over the pivots, shoulder lead, arm at lift and
    # impact, backhand twist, squat and vent opening angles.
    motions={
        'cast':(-6,13,0,8,26,4,-28),'open':(5,-21,0,2,-8,9,17),
        'die':(17,-24,-1,32,-17,6,37),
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
        c.attack('foundation',(lean*.36,-wind*.36,lead*4),(bow*.49,wind*.43,-lead*8 if not dead else 8),
                 (bow*.22,wind*.19,3*lead if not dead else 10))
        c.attack('basin',(lean*.64,-wind*.64,-lead*7),(bow*.51,wind*.57,lead*7),
                 (bow*.37,wind*.27,-2*lead))
        c.attack('root',(0,1,-.14),(0,-6 if dead else -2 if bow<-8 else .4,-3.2 if drive>45 else -.74),
                 (0,-7 if dead else -1,-1),move=True,rest=(0,1.31,0))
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
