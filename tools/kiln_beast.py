"""A knuckle-walking foundry. Iron sleeves are separated by glowing seams,
while the weight of each forearm transfers to four articulated knuckles."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset


def cinder_warden():
    r=Rig('overhaul/cinder_warden',{
        'coal':'140e19 201826 302431 46313b 624546',
        'basalt':'1a131f 312334 49313d 66424a 95625b',
        'char':'19121b 271d27 483038 734139 985143',
        'iron':'191221 352c3a 433848 675864 8e7982',
        'bronze':'411b1e 722f1c a95428 eb8938 ffcd79',
        'copper':'431724 86302c b9482e e16634 ff9e49',
        'vent':'851707 e74009 ff840c',
        'melt':'ee3405 ff8208 ffd038',
        'fire':'e94809 ff9b0b ffed70',
        'eye':'9e1514 d7240f ff3d14',
        'glare':'ff5c12 ff7a08 ffd444',
    },{'vent':'glow','melt':'glow','fire':'glow','eye':'eyes','glare':'eyes'})
    def kiln(x,y):
        if x in (0,19) or y in (0,13):
            return 'coal',2
        if (y in (4,9) and x%5 not in (1,2)) or (x+3*(y//5))%9==0:
            return 'char',0
        if (x*3+y*2)%17<2 and y>4:
            return 'copper',1
    r.texture('kiln',20,14,kiln)
    def plates(x,y):
        if x in (2,13) and y in (2,11):
            return 'bronze',3
        # The fissure changes direction twice on its way across the gauntlet.
        if x in (4+y//3 if y<7 else 10-y//3,):
            return 'melt' if y<9 else 'vent',2
        if (x<3 and y in (4,10)) or (x>10 and y==7):
            return 'coal',1
    r.texture('rift',16,14,plates)
    pelvis=r.root.joint('haunches',0,15,8)
    bands(pelvis,('coal','iron','coal'),R(8.67,14,11,3,0,8),R(13.17,21,16,4.2,0,9),
          R(16.44,22,15,4,0,9),R(21.16,15,12,2.69,0,7))
    trunk=pelvis.joint('kiln',0,17,7)
    # The furnace is suspended in a round cast-iron yoke. A flared
    # lower lip and refractory bricks keep its heat inside the ribs.
    bands(trunk,'char',R(11.45,13.6,14,3.8,0,-1),R(17.8,22.4,21,5.9,0,.1),
          R(24.87,26.14,20.72,5.93,0,.42),R(33.85,29.71,18.7,4.22,0,.86),south='kiln')
    bands(trunk,('coal','iron'),R(28.19,30.31,18.21,4.47),R(34.2,28.33,19.11,5.47),
          R(37.52,23.92,16.19,4.21,0,1))
    bands(trunk,('bronze','coal','copper'),R(8.71,4.91,5.8,1,0,-7),
          R(9.6,5.11,6.2,1.26,0,-7),R(10.74,6.62,6.2,1.26,0,-7),R(12.5,7.1,6.6,1.4,0,-7))
    bands(trunk,('bronze','coal','copper','melt','bronze'),R(10.91,14,13.62,3.6,0,-6.28),
          R(11.84,16.39,17.73,4.43,0,-6.98),R(12.78,19.32,18.75,4.49,0,-7.26),
          R(13.31,20.16,19.07,4.69,0,-7.28),R(19.83,23.8,20.04,5.42,0,-7.09),
          R(21.39,25.59,21.25,5.8,0,-6.75))
    cut(trunk,'fire',R(13.89,3.16,.51,.11,0,-16.82),R(18.58,4.21,.92,.17,0,-17.14))
    for s,n in SIDES:
        for j in range(3):
            x=(2.49,5.28,8.66)[j]
            z=(-16.75,-16.75,-13.96)[j]
            strip(trunk,'bronze',(x*s,13.07,z),((x+1.09)*s,20.21,z-.47),.96,1.3,end=(1.24,1.52))
    for s,n in SIDES:
        # Reinforced stacks with open mouths and a slotted refractory lining.
        chimney=trunk.joint('stack_'+n,s*6,35,3.5)
        cx=5.19*s
        bands(chimney,('char','iron','coal','char','basalt'),
              R(33.29,10.64,10.64,2.57,cx,3.5),R(38.04,10.41,10.41,2.26,cx,3.5),
              R(39.29,10.03,10.03,2.21,cx,3.5),R(40.24,6.24,6.24,1.61,cx,3.5),
              R(46.58,6.23,6.23,1.53,cx,3.5),R(48.32,6.63,6.63,1.57,cx,3.5),south='kiln')
        for y in (40.11,44.91,46.53):
            bevel(chimney,'coal',cx,y,3.5,6.82,.43,6.85,.27)
        bevel(chimney,'vent',cx,42.11,.37,2.14,4.84,.56)
        bevel(chimney,'melt',cx,41.82,.09,1.47,3.91,.37)
        bevel(chimney,'melt',cx,48.26,3.5,5.68,.57,5.68,.23)
        for k in (-1,1):
            bevel(chimney,'iron',cx,49.32,3.5+k*3.03,6.78,1.86,1.35)
            bevel(chimney,'iron',cx+k*3.05,49.32,3.5,1.48,1.87,5.69)
        taper(trunk,'bronze',(s*7.9,39.04,4.97,1.1),(s*13.1,38.53,4.97,1.12),
              (s*14.25,37.43,4.97,1.13),(s*14.25,31.17,4.97,1.12))
        for j in (0,1):
            bevel(trunk,'char',s*(10.13+j*2.49),38.93-j*.37,4.97,.62,1.42,1.4)
        for j in range(3):
            trunk.box('bronze',s*(10.7+j*.43),30-5*j,-8.3,3.83,5.65,5.3,rz=s*(13-j*9))
            trunk.box('iron',s*(10.7+j*.43),30-5*j,-11.37,1.43,1.56,1.26)

    head=trunk.joint('brow',0,31,-7)
    keel(head,'coal',(-5,0,30,14.8,12.4,.22),(-15,0,30,15.3,12.86,.28),(-18.1,0,30,12.1,10.78,.22))
    bands(head,('basalt','iron'),R(32.19,13.67,11.41,2.58,0,-11.18),
          R(34.72,12.52,10.42,2.29,0,-11.46),R(36.58,9.47,9.35,2.1,0,-11.01),north='kiln')
    strip(head,'basalt',(0,31.94,-19.96),(0,36.82,-15.11),3.7,2.8,end=(3.2,2.68))
    bevel(head,'bronze',0,37.22,-12.15,1.43,2.35,4.67,.19,rx=15)
    bevel(head,'char',0,28.72,-19.64,6.12,2.92,4.56,.21)
    for s,n in SIDES:
        bevel(head,'basalt',s*6.72,28.79,-13.42,3.24,9.97,8.14,.25,rz=-s*8)
        bevel(head,'bronze',s*7.81,29,-13,1.94,7.14,5.63)
        bevel(head,'iron',s*8.74,29,-13,1.22,3.21,3.11,.26,rx=45)
        bevel(head,'eye',s*3.23,30.79,-18.32,2.07,1.44,1.27,.22,rz=14*s)
        bevel(head,'glare',s*3.24,30.73,-19.09,.87,.81,.51,.27,rz=14*s)
        strip(head,'basalt',(s*.14,31.82,-19.34),(s*5.49,33.3,-18.09),1.78,2.87,end=(2.21,2.53))
        strip(head,'iron',(s*.32,32.46,-20.53),(s*5.37,33.89,-19.17),.49,.81,end=(.31,.59))
        bevel(head,'coal',s*1.28,28.91,-22.09,1.16,1.12,.65,.26,rz=s*9)
    jaw=head.joint('grille',0,25,-12)
    keel(jaw,'char',(-12,0,24.37,13.47,7.69,.23),(-17.41,0,24.36,13.54,8.69,.18),
         (-21.72,0,24.28,12.71,7.18,.21))
    bevel(jaw,'vent',0,24,-21.54,11.41,5.69,1.48)
    bevel(jaw,'melt',0,23.96,-22.27,11.02,4.28,.9)
    bevel(jaw,'fire',0,23.34,-22.77,10.51,2.82,.59)
    for i in range(-3,4):
        bevel(jaw,'char',i*1.77,24,-23.08,.66,5.04,1.72,.21,rx=-5)
        bevel(jaw,'bronze',i*1.77,25.66,-24.06,.61,1.54,.58,.22)
    for y in (21.13,26.94):
        bevel(jaw,'basalt',0,y,-20.37,12.73,1.72,7.71,.15)
        bevel(jaw,'copper',0,y+.57,-23.92,10.41,.29,1.31)
        for i in range(-2,3):
            bevel(jaw,'char',i*2.32,y,-24.07,2.18,1.47,1.24,.24)
    for s,n in SIDES:
        bevel(jaw,'iron',s*6.04,24.16,-21.69,1.62,6.72,4.16)
        bevel(jaw,'bronze',s*6.14,24.37,-24.01,.9,1.11,.87)

        shoulder=trunk.joint('arm_'+n,s*12.19,31,-.7)
        # One continuous core through each joint, fractured basalt
        # sleeves above it. Keep the cracks visible in the side view.
        strip(shoulder,'vent',(s*15.1,33.26,-2.62),(s*21.66,20.19,-6.76),
              8.84,9.63,end=(7.19,8.14))
        bands(shoulder,('iron','char','melt','basalt','char'),
              R(18.79,9.13,9.51,2.71,s*21.51,-6.93,.32*s),
              R(24.87,11.26,12.17,3.21,s*20.16,-6.04,.25*s),
              R(28.07,12.47,14.73,4.34,s*18.83,-5.12,.38*s),
              R(28.89,12.49,14.33,4.43,s*18.47,-5.06,.39*s),
              R(33.36,11.73,13.87,3.69,s*16.72,-3.78,.29*s),
              R(36.67,8.97,10.08,2.79,s*15.71,-2.77,.13*s),north='rift')
        # Elbow cap and rear return pipe. At the back of the swing the
        # glowing core is still covered except for the broken joint.
        strip(shoulder,'char',(s*15.71,33.16,1.93),(s*21.61,21.11,-1.87),
              7.82,5.11,end=(5.83,4.14))
        strip(shoulder,'basalt',(s*15.71,31.16,3.91),(s*20.61,22.77,.81),
              6.12,3.61,end=(7.33,3.41))
        strip(shoulder,'melt',(s*14.61,29.31,5.11),(s*18.61,27.11,4.61),
              .61,.74,end=(.83,.97))
        for j in (0,1,2):
            bevel(shoulder,'basalt',s*(18.28+j*2.71),32.72-j*2.8,-3.7-j*.93,
                  6.82,5.32,13.26,.23,rx=9,rz=s*(27-j*4))
        taper(shoulder,'melt',(s*15.35,34.18,-10.23,.47),(s*17.06,32.3,-11.18,.8),
              (s*16.87,31.14,-12.17,.87),(s*19.23,29.92,-12.64,.93),
              (s*21.61,26.61,-12.97,.79),(s*21.47,24.57,-12.24,.63))
        elbow=shoulder.joint('elbow_'+n,s*21.66,20.19,-6.76)
        strip(elbow,'char',(s*21.48,23.36,-5.93),(s*24.96,7.64,-15.58),
              9.66,10.79,end=(12.64,13.64))
        bands(elbow,('coal','basalt','melt','char','iron','basalt'),
              R(7.46,14.21,13.92,3.15,s*24.94,-15.31,.12*s,-.07),
              R(10.26,16.43,15.71,3.33,s*24.69,-14.25,.11*s,-.09),
              R(12.87,16.63,15.58,3.88,s*24.37,-13.11,.09*s,-.13),
              R(13.72,16.14,15.3,3.51,s*24.27,-12.97,.09*s,-.14),
              R(18.84,15.07,14.13,3.38,s*23.15,-10.52,.24*s,-.14),
              R(20.76,12.43,13.53,3.81,s*22.23,-9.09,.31*s,-.12),
              R(23.27,9.74,10.47,3.06,s*21.51,-7.36,.24*s,-.1),
              north='rift',east='rift',west='rift')
        for j in (-1,0,1):
            bevel(elbow,'basalt' if j else 'char',s*(23.62+j*4.21),16.76+j*.48,-15.71+abs(j),
                  4.23,7.21,6.89,.23,rx=26,rz=s*(9-j*4))
        taper(elbow,'melt',(s*23.38,21.21,-14.64,.61),(s*22.7,18.91,-18.45,.94),
              (s*22.23,15.78,-20.26,.91),(s*24.98,14.86,-20.86,.98),
              (s*25.32,13.41,-21.64,1.28),(s*29.69,14.04,-20.21,.66))
        palm=elbow.joint('palm_'+n,s*24.86,9.6,-13.3)
        bands(palm,('coal','char','basalt'),R(1.43,13.72,11.01,2.98,s*25,-15.84),
              R(7.72,16.93,14.52,3.09,s*25,-16.98),R(10.28,17.31,14.98,3.18,s*25,-15.27),
              R(13.69,15.73,12.85,2.84,s*24.47,-12.76,.13*s))
        for j in range(4):
            x=s*(19.18+3.94*j)
            zd=-21.13+(j-1.5)**2*.61
            finger=palm.joint(n+'_knuckle_'+str(j),x,8.66,zd+1)
            h=(8.28,8.91,9.14,8.1)[j]
            bands(finger,('coal','char','iron','basalt'),
                  R(0,3.31,4.67,.68,x-s*.12,zd-.42),R(1.31,3.64,5.51,.65,x,zd-.47),
                  R(h*.45,3.71,5.95,.69,x,zd-.72),R(h*.49,3.73,5.64,.67,x,zd-.69),
                  R(h,3.82,6.14,.81,x+s*.04,zd+.32))
            bevel(finger,'basalt',x,h-.97,zd-.9,3.69,3.48,5.46,.17,rx=17)
            bevel(finger,'iron',x,1.86,zd-2.52,3.28,2.54,2.41,.21)
        bevel(palm,'char',s*17.7,5.2,-15.93,4.93,8.82,6.77,.26,rz=-s*17)
        bevel(palm,'basalt',s*17.5,3.11,-18,4.39,3.5,3.65,.26,rz=-s*17)
        thigh=pelvis.joint('leg_'+n,s*6.8,16.3,9.44)
        bevel(thigh,'char',s*8.91,12.3,9.88,10.51,12,13.21,rx=-20)
        bevel(thigh,'basalt',s*9.71,11.4,4.5,9.74,9.73,7.22,rx=-17,north='rift')
        foot=thigh.joint('foot_'+n,s*9.22,8.8,9.6)
        bevel(foot,'iron',s*9.26,6.3,10.96,9.07,9.94,8.67)
        bevel(foot,'bronze',s*9.26,6.25,10.96,10,2.68,9.83)
        bevel(foot,'coal',s*9.32,2.74,9.44,11.18,5.48,12.27)
        for j in (-1,0,1):
            bevel(foot,'basalt',s*(9.4+3.46*j),2,3,3.34,4,6.2,rx=0)

    head.translate(0,2.94,2.11)
    # A little piston travel on the shoulder leaves the fists grounded.
    idle=r.clip('idle',3.4,True)
    idle.sway(trunk,(0,.85,0),move=True).sway(head,(3,7,2),.25)
    idle.sway(jaw,(-6,0,0),.24,(-6,0,0))
    walk=r.clip('walk',1.45,True)
    walk.sway(trunk,(0,3.31,0),.25)
    walk.sway(head,(3,-3.31,-3),.25)
    walk.sway(jaw,(6,0,0),.11,(-9,0,0),2)
    for s,n in SIDES:
        idle.sway('arm_'+n,(0,-.85,0),move=True)
        idle.sway('stack_'+n,(0,.6,0),.12*s,move=True)
        # A contralateral push from the opposite hind leg. Forward is -Z.
        stages=[(0,0,-4.5),(.25,0,0),(.50,0,4.5),(.61,1.94,4.8),
                (.71,3.89,1.61),(.82,4.61,-3),(.94,1.47,-5.1),(1,0,-4.5)]
        for limb,opposite,half in [('arm_',s,1),('leg_',-s,.85)]:
            keys={round((t+(.5 if opposite<0 else 0))%1,3):(0,h*half,z*half) for t,h,z in stages}
            keys[1]=keys[0]
            walk.move(limb+n,keys)
        walk.sway('arm_'+n,(0,-3.31,0),.25)
        walk.sway('palm_'+n,(0,3,0),0)
        for i in range(4):
            idle.sway(n+'_knuckle_'+str(i),(0,2,0),i*.13)
    for action,length,at,wind,blow,tilt,roar,active in [
        ('hammerfall',1.66,.59,119,4,-16,16,0),
        ('flare_roar',2.02,.57,22,41,5,39,0),
        ('chain_sweep',1.55,.51,41,39,39,12,-1),
        ('seam',1.44,.56,102,9,16,13,1),
        ('slag',1.63,.51,81,57,-20,23,-1),
        ('bellows',2.43,.37,26,11,0,43,0),
        ('haul',1.49,.63,43,11,-28,24,1),
        ('vent',1.73,.59,21,32,-7,31,0),
        ('knuckle_run',1.73,.49,48,8,19,17,1)]:
        c=r.clip(action,length)
        # Brace, lift both arms or turn on the loaded one, then rebound.
        c.attack(trunk,(3,-tilt,0),(-2,tilt*.79,0),(0,-.14*tilt,0),at)
        c.attack(trunk,(0,2,1.8),(0,.78,-1.2),(0,1.05,-.7),at,True)
        c.attack(head,(9,tilt*.63,0),(-roar*.65,-tilt*.52,0),(-8,0,0),at)
        c.attack(jaw,(-4,0,0),(-roar,0,0),(-roar*.64,0,0),at)
        for s,n in SIDES:
            hard=s==active or active==0
            shoulder=wind if hard else 6
            reach=blow if hard else 5
            sweep=action in ('haul','chain_sweep','knuckle_run') and hard
            c.attack('arm_'+n,(shoulder,-s*16 if sweep else 0,s*(12 if hard else 3)),
                     (reach,s*29 if sweep else 0,s*(19 if sweep else 1)),
                     (reach*.41+6,0,s*3),at)
            c.attack('elbow_'+n,(14 if hard else 4,0,s*7),(9 if sweep else 3,0,0),(-2,0,s*2),at)
            c.attack('palm_'+n,(-21 if hard else 0,0,-s*11),(-6,0,s*3),(0,0,0),at)
            c.attack('stack_'+n,(0,-.88,0),(0,3.76 if roar>25 else 1.56,0),(0,.64,0),at,True)
            for i in range(4):
                c.attack(n+'_knuckle_'+str(i),(-17+i*3,0,0),(7,0,0),(-4,0,0),at)
    c=r.clip('spent_slump',1.6,True)
    c.sway(head,(4,0,1),.42,(-27,0,0)).sway(jaw,(4,0,0),0,(-13,0,0))
    c.sway(trunk,(0,.68,0),0,(0,-4,-.86),move=True)
    for s,n in SIDES:
        c.sway('arm_'+n,(0,-.68,0),0,(0,4,.86),move=True)
    return r
