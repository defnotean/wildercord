"""A knuckle-walking foundry. Iron sleeves are separated by glowing seams,
while the weight of each forearm transfers to four articulated knuckles."""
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
        'fire':'ff820c ffdf61 fff9c0',
        'eye':'eb3212 ff6807 ffe963',
        'glare':'ffcf40 ffe15a fffff0',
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
    pelvis.box('coal',0,15,9,19,12,14)
    pelvis.box('iron',0,14,10,21,5,14)
    trunk=pelvis.joint('kiln',0,17,7)
    trunk.box('char',0,23,.2,25,19,19,rx=-12,south='kiln')
    trunk.box('coal',0,30,0,30,13,18,rx=-9)
    trunk.box('iron',0,35.3,1,27,4,17)
    trunk.box('melt',0,16,-8.56,16.4,8.7,5.84)
    trunk.box('fire',0,16,-11.55,5.45,7.97,.82)
    for i in (-3,-2,-1,1,2,3):
        trunk.box('bronze',i*2.52,16.5,-11.85,.77,8.66,1.43,rz=-i*3)
    for y,w,d in [(11.72,18,10),(12.96,22,13),(20.34,24,15)]:
        trunk.box('bronze' if y!=12.96 else 'coal',0,y,-6,w,1.67,d)
        trunk.box('copper',0,y+.56,-6.54,w+.31,.53,d)
    for s,n in SIDES:
        # Reinforced stacks with open mouths and a slotted refractory lining.
        chimney=trunk.joint('stack_'+n,s*6,35,3.5)
        chimney.box('char',s*6,41,3.5,8,15.32,8,north='kiln',south='kiln')
        for y,w,h in [(38,10,1.52),(39.45,9,1.26),(47.54,9.7,2.34)]:
            chimney.box('iron',s*6,y,3.5,w,h,w)
        chimney.box('vent',s*6,43,-.6,2.71,6.3,.78)
        chimney.box('melt',s*6,41.91,-1,1.78,4.2,.68)
        chimney.box('melt',s*6,48.75,3.5,6.87,.66,6.87)
        for k in (-1,1):
            chimney.box('basalt',s*6,49.47,3.5+k*4.24,9.6,1.81,1.34)
            chimney.box('basalt',s*6+k*4.24,49.47,3.5,1.34,1.81,7.13)
        trunk.path('bronze',[(s*8,39,6),(s*14,39,6),(s*16,37,6),(s*16,31,6)],1.53)
        for j in range(3):
            trunk.box('bronze',s*(10.7+j*.43),30-5*j,-8.3,3.83,5.65,5.3,rz=s*(13-j*9))
            trunk.box('iron',s*(10.7+j*.43),30-5*j,-11.37,1.43,1.56,1.26)

    head=trunk.joint('brow',0,31,-7)
    head.box('coal',0,30,-12,16,13.31,12)
    head.box('basalt',0,35.46,-12.2,12.36,4.57,9.74,north='kiln')
    head.box('iron',0,34.15,-13.23,5,6.72,12.07,rx=-9)
    head.box('bronze',0,32,-19.66,2.6,5.76,2.19,rx=-14)
    head.box('coal',0,28.8,-20.2,9.32,2.91,3.4)
    for s,n in SIDES:
        head.box('char',s*7.34,28.63,-13.42,3.6,11.53,8.8,rz=-s*8)
        head.box('bronze',s*8.56,29,-13,2.33,7.74,6)
        head.box('iron',s*9.44,29,-13,1.2,3.4,3.17,rx=45)
        head.box('eye',s*4.17,30.9,-18.7,4.04,2.31,1.51,rz=14*s)
        head.box('glare',s*3.78,30.77,-19.47,1.56,1.32,.51,rz=14*s)
        head.box('basalt',s*4.67,32.64,-19.43,7.36,2.02,3.5,rz=14*s)
        head.box('copper',s*4.73,33.64,-20.18,6.57,.51,2.47,rz=14*s)
        head.box('basalt',s*2.27,28.74,-22.21,2.5,1.16,.72,rz=-s*9)
    jaw=head.joint('grille',0,25,-12)
    jaw.box('char',0,24,-17.4,15.1,9.1,8)
    jaw.box('vent',0,24,-21.54,12.6,6.18,1.5)
    jaw.box('melt',0,23.64,-22.2,12,4.1,.9)
    jaw.box('fire',0,23.57,-22.85,11.97,4.46,.59)
    for i in range(-3,4):
        jaw.box('char',i*2.04,24,-23.08,.77,6.97,1.72,rx=-5)
        jaw.box('bronze',i*2.04,25.9,-24.06,.76,1.97,.41)
    for y in (20.6,27.33):
        jaw.box('basalt',0,y,-20.37,15.54,1.7,7.53)
        jaw.box('copper',0,y+.55,-23.92,13.5,.47,1.3)
    for s,n in SIDES:
        jaw.box('iron',s*7.1,24.21,-21.7,2.13,7.97,4.22)
        jaw.box('bronze',s*7.16,24.41,-24.1,1.08,1.39,.88)

        shoulder=trunk.joint('arm_'+n,s*12.19,31,-.7)
        shoulder.box('vent',s*17.7,28.9,-3,12,13,12,rx=13,rz=s*32)
        for j in range(3):
            shoulder.box(('char','basalt','coal')[j],s*(14.8+2.5*j),34.3-j*4.6,-3.5-j*1.35,
                         11.86-j,6.24,15.4,rx=14,rz=s*28,north='rift')
        shoulder.box('iron',s*21.25,21.51,-6.03,10.25,8.86,10.3,rz=s*21)
        shoulder.box('bronze',s*21.88,20.48,-6.75,11.61,3.19,11.56,rx=28,rz=s*18)
        elbow=shoulder.joint('elbow_'+n,s*21.66,20.19,-6.76)
        elbow.box('char',s*23.43,16.2,-10.45,11.21,14,11.7,rx=32,rz=10*s,
                  north='rift',south='rift',up='rift',east='rift',west='rift')
        elbow.box('melt',s*24.11,14.31,-13.8,13.13,1.08,12.65,rx=13,rz=8*s)
        elbow.box('basalt',s*26.41,16.66,-12.48,8.33,6.71,13.61,rx=12,rz=8*s,
                  north='rift',east='rift',west='rift')
        elbow.box('char',s*23.97,16.44,-9.35,13.5,9,11.74,rx=28,rz=9*s,north='rift')
        elbow.box('basalt',s*24.24,15.18,-14.34,10.34,7.79,6.29,rx=25,rz=12*s,north='rift')
        elbow.box('iron',s*24.62,12.12,-12.5,15,3.54,14.68,rx=10,rz=-s*7)
        elbow.box('bronze',s*24.67,11.82,-12.7,15.59,1.29,15.2,rx=10,rz=-s*7)
        palm=elbow.joint('palm_'+n,s*24.86,9.6,-13.3)
        palm.box('coal',s*25,6.43,-14.7,15,10.1,13.64)
        palm.box('basalt',s*25,8.71,-17,15.6,5.18,11.68,rx=13,north='rift')
        for j in range(4):
            x=s*(19.18+3.94*j)
            zd=-21.13+(j-1.5)**2*.61
            finger=palm.joint(n+'_knuckle_'+str(j),x,8.66,zd+1)
            finger.box('coal',x,3.97,zd,3.76,7.94,5.26)
            finger.box('basalt',x,5.54,zd-.87,3.65,4.55,5.11,rx=14)
            finger.box('iron',x,1.89,zd-1.72,3.43,2.86,2.23)
        palm.box('char',s*17.7,5.2,-15.93,4.93,8.82,6.77,rz=-s*17)
        palm.box('copper',s*17.5,3.11,-18,4.39,3.5,3.65,rz=-s*17)
        thigh=pelvis.joint('leg_'+n,s*6.8,16.3,9.44)
        thigh.box('char',s*8.91,12.3,9.88,10.51,12,13.21,rx=-20)
        thigh.box('basalt',s*9.71,11.4,4.5,9.74,9.73,7.22,rx=-17,north='rift')
        foot=thigh.joint('foot_'+n,s*9.22,8.8,9.6)
        foot.box('iron',s*9.26,6.3,10.96,9.07,9.94,8.67)
        foot.box('bronze',s*9.26,6.25,10.96,10,2.68,9.83)
        foot.box('coal',s*9.32,2.74,9.44,11.18,5.48,12.27)
        for j in (-1,0,1):
            foot.box('basalt',s*(9.4+3.46*j),2,3,3.34,4,6.2,rx=0)

    head.translate(0,2.94,2.11)
    trunk.box('char',0,16,-11.1,16.71,9.44,7.12)
    trunk.box('melt',0,16.62,-14.46,14.14,7.12,2.19)
    trunk.box('fire',0,16.62,-15.68,9.78,6.57,.81)
    for j in (-3,-2,-1,1,2,3):
        trunk.box('char',2.13*j,16.79,-16.12,.77,7.91,1.24,rz=-j*3)
    trunk.box('bronze',0,12.43,-14.67,16.3,1.11,4.37)
    trunk.box('copper',0,20.06,-14.67,16.3,.84,4.37)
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
