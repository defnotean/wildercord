"""A barrow deer with charcoal limbs, ivory death mask and a hovering
coal sun. Flexion at shoulder, carpus, hock and hoof is kept separate."""
from math import cos, sin, radians
from rig_art import Rig, SIDES, ZERO, arc, offset


def ashen_stag():
    r=Rig('overhaul/ashen_stag',{
        'pitch':'0c0916 13111c 211c2a 33222d 554049',
        'ash':'20141c 35242c 493638 644542 785853',
        'smoke':'221425 322538 443849 665467 917377',
        'bark':'1d111c 31121a 4f2122 752f26 9f4231',
        'ivory':'614135 885442 b17f60 d1a277 f4d399',
        'bone':'774036 9b6650 c2906f f1c598 fff0c7',
        'iron':'311f24 472e33 664449 855851 a5795e',
        'blood':'4b030e 870715 b51816 db2719 f74621',
        'coal':'950612 d51917 ff4721',
        'fire':'b22312 fb430c ffa127',
        'eye':'db2a08 ff600e fffeb6',
        'sun':'ab0d11 f52b0b ff924a',
    },{'coal':'glow','fire':'glow','sun':'glow','eye':'eyes'})

    def fracture(x,y):
        if (x==3+y//2 or x==12-y//2 or x==4+y%7 and y>5): return 'coal',3
        if x==5 and y in (6,8): return 'fire',4
        if (x+y//3)%5<1: return 'ash',1
    r.texture('split',16,13,fracture)
    back=r.joint('back',0,29,2)
    back.box('pitch',0,30,1,13.2,12,31.6,rx=-3)
    back.box('ash',0,31,-9.04,15.04,14.9,15.12,rx=11,east='split',west='split')
    back.box('bark',0,27,-12.4,11.6,11,9.6,rx=16,north='split')
    back.box('ash',0,29.45,14.6,14.53,14,13,rx=-9,east='split',west='split')
    for k in range(7):
        back.box('pitch',0,37.62-.41*k,-10.34+4.21*k,5.8,4.48,6.63,rx=36)
        back.box('coal',0,38.17-.41*k,-10.26+4.21*k,6.07,1.11,4.98,rx=36)
    neck=back.joint('withers',0,32,-11)
    neck.beam('pitch',(0,32,-11.6),(0,46.6,-19.33),11.73,10.94)
    neck.beam('bark',(0,31,-15.52),(0,45,-20.72),9.21,9,north='split')
    neck.beam('coal',(0,32.71,-21.07),(0,41.88,-23.41),1.64,1.34)
    for i in range(5):
        neck.box('ash',0,46-i*2.67,-14+i*1.71,7.86,4.19,9.62,rx=-32)
        neck.box('fire',0,47-i*2.67,-12.72+i*1.71,6.72,1.42,9.16,rx=-32)
    mask=neck.joint('mask',0,45.76,-20)
    mask.box('ivory',0,46.15,-22.88,10.97,10.24,10,rx=-21)
    mask.box('bone',0,48.65,-25.62,9.21,6.8,6.64,rx=-25)
    mask.box('bone',0,43.74,-28.51,7.74,6.47,9.71,rx=-26)
    mask.box('ivory',0,41.56,-33,5.53,5.4,5.75,rx=-26)
    mask.box('pitch',0,40.87,-35.31,4.31,3.4,1.39,rx=-26)
    jaw=mask.joint('jaw',0,42,-25)
    jaw.box('pitch',0,39.35,-30,5.61,2.37,9.61,rx=-21)
    jaw.box('ivory',0,38.45,-30.33,4.68,1.04,8.83,rx=-21)
    for s,n in SIDES:
        mask.box('pitch',s*4.46,45.41,-27.2,4.28,4.24,4.49,rx=-18,rz=s*23)
        mask.box('eye',s*4.41,45.38,-29.51,1.84,1.41,1.08,rz=s*23)
        mask.box('bone',s*4.35,47.71,-27.74,6.82,1.97,4.67,rx=-16,rz=s*24)
        mask.box('ivory',s*5.14,43.75,-27.56,1.85,1.67,5.18,rx=-18,rz=12*s)
        mask.box('pitch',s*1.86,41.94,-34.81,1.16,1.78,2,rz=-s*21)
        mask.beam('ash',(s*4.63,48,-21),(s*12,50.7,-15),3.23,4.26)
        mask.beam('blood',(s*5.1,48.32,-22),(s*10,49.65,-17),1.39,2.72)
        for i in range(3):
            mask.box('bone',s*2.91,40.77-i*.56,-29.4-i*1.34,.89,2.16,1.11,rx=-19)
        # Charred trees sprouting from either side of the split crown.
        antler=mask.joint('antler_'+n,s*3.4,49.89,-22)
        def fork(points,w):
            pts=[(s*x,y,z) for x,y,z in points]
            for k,(p,q) in enumerate(zip(pts,pts[1:])):
                size=w*(1-.49*k/len(points))
                antler.beam('bark' if k<len(pts)-2 else 'blood',p,q,size)
                antler.beam('coal',offset(p,z=-size*.51),offset(q,z=-size*.51),size*.29,.5)
                antler.box('ash',*p,size*1.18,size*.86,size*1.02,rz=-s*21)
            antler.box('fire',*pts[-1],w*.42,w*.91,w*.56,rz=-s*21)
        fork([(3,49,-22),(9,54,-20),(17,55.7,-18),(25,55,-14),(31,59,-10),(32,64,-9)],3.61)
        fork([(10,54.6,-20),(11,60,-18),(15,64,-16),(14,68,-14),(18,71,-11)],2.38)
        fork([(15,64,-16),(20,65,-14),(22,68,-11)],1.46)
        fork([(18,56,-18),(24,61,-18),(24,65,-18),(27.5,69,-17)],2.32)
        fork([(24,60,-18),(28,62,-15),(30,68,-15)],1.53)
        fork([(25,55,-15),(30,53,-14),(35,56,-12),(37,60,-10)],2.12)
        fork([(31,59,-10),(34,63,-10),(38,65,-9)],1.43)
        # Negative space between the ribs shows the hot interior.
        for j in range(5):
            z=-4.56+2.57*j
            rib=[(s*4.89,36.66-j*.21,z),(s*7.2,33.38,z-.6),
                 (s*7.84,27.76+j*.34,z+.21),(s*5.33,24.51+j*.35,z+1.58)]
            back.path('ivory' if j%2 else 'bone',rib,1.34,1.28)
            back.box('coal',s*6.79,29.23,z+.96,.88,7,.58,rx=12)
        for i in range(5):
            neck.box('ash',s*(5.46+i*.31),41.47-i*3.11,-18.66+i*1.28,2.74,8.38,7.87,rx=-31,rz=s*12)
            neck.box('fire' if i%2 else 'coal',s*(6.7+i*.21),41.23-i*3.11,-18.83+i*1.28,
                     .77,4.54,6.61,rx=-31,rz=s*12)
        for f,z in enumerate([-11.4,14.11]):
            # Each hoof follows a folded pastern. The rear hock hinges toward the tail.
            prefix=n+str(f)
            shoulder=r.joint('limb_'+prefix,s*6,31,z)
            knee=(s*6.1,16.1,z+(3.34 if f else 1.15))
            wrist=(s*6.1,6.2,z+(-.52 if f else -.27))
            shoulder.box('ash',s*6,26,z,6.21,11.7,7.75,rx=-16 if f else 14,east='split',west='split')
            shoulder.beam('pitch',(s*6,29,z),knee,4.42,5.25)
            shoulder.box('blood',s*6,20,z+1.45,5.26,1.11,5.69)
            shoulder.box('iron',*knee,4.67,4.45,4.92,rx=-34 if f else 23)
            shin=shoulder.joint('hock_'+prefix,*knee)
            shin.beam('ash',knee,wrist,2.69,3.31)
            shin.beam('coal',offset(knee,x=s*1.34),offset(wrist,x=s*1.34),.63)
            hoof=shin.joint('hoof_'+prefix,*wrist)
            hoof.box('bark',s*6,6.12,z,3.29,3.56,3.41)
            hoof.box('coal',s*6,5.47,z,3.33,.72,3.5)
            for t in [-1,1]:
                hoof.box('pitch',s*6+t*1.12,2.55,z-.92,2.14,4.8,5.43,rx=11,rz=t*3)
                hoof.box('ash',s*6+t*1.12,.71,z-1.3,2.28,1.41,5.75)

    eclipse=mask.joint('eclipse',0,62,-16)
    eclipse.box('pitch',0,62,-16,9.23,9.23,2.13)
    eclipse.box('pitch',0,62,-16.1,9.05,9.05,2.33,rz=45)
    eclipse.hoop('sun',0,62,-17.2,6.03,1.07,1.33,16)
    eclipse.hoop('blood',0,62,-15.77,6.61,1.13,1.21,17)
    eclipse.box('smoke',-4.22,59.2,-18.59,9.4,1.39,1.12)
    eclipse.box('smoke',5.24,64.15,-18.41,7.31,.83,1.17)
    tail=back.joint('tail',0,33,18)
    for k in range(4):
        x=(-4.41+k*2.94)
        tail.beam('ash',(x,34.3,17),(x,27-k,28.2+k),3.66,5.41)
        tail.beam('coal',(x,33.7,19),(x,29-k,29+k),1.24,3.58)
        tail.beam('pitch',(x,28.4-k,27.2+k),(x,21-k*1.64,32.4+k),2.62,3.37)
    for key,duration,walk in [('idle',3.69,False),('walk',1.43,True)]:
        c=r.clip(key,duration,True)
        c.sway(back,(2.56 if walk else .94,1,1.22),.16)
        c.sway(back,(.2,1.06 if walk else .44,0),.16,cycles=2 if walk else 1,move=True)
        c.sway(neck,(-3,7,1.33))
        c.sway(mask,(3,6,-3.26),.085)
        c.sway(tail,(-9,16,3),.41)
        c.sway(eclipse,(0,.92,0),.32,move=True)
        for s,n in SIDES:
            c.sway('antler_'+n,(1.42,0,1.43),.11+s*.03)
            for j in range(2):
                if not walk: continue
                k=n+str(j)
                p=(.5 if s<0 else 0)+j*.38
                angles={}; lifts={}
                for step in range(17):
                    a=(step/16+p)*6.2831853
                    fold=max(0,sin(a))
                    angles[step/16]=(fold*(34 if j else -27),0,0)
                    lifts[step/16]=(0,fold*2.42,0)
                c.sway('limb_'+k,(23,0,1.6),p+.25)
                c.move('limb_'+k,lifts)
                c.rot('hock_'+k,angles)
                c.sway('hoof_'+k,(-17,0,1),p+.25)
    bed=r.clip('bed',1.9,True)
    bed.sway(back,(0,.54,0),base=(0,-16,0),move=True)
    bed.sway(neck,(1.83,0,0),base=(-28,23,0))
    bed.sway(mask,(1.29,2,0),.16,base=(-21,-16,6))
    for s,n in SIDES:
        for j in range(2):
            k=n+str(j)
            bed.sway('limb_'+k,(0,.27,0),base=(0,-16,0),move=True)
            bed.sway('limb_'+k,(1,0,0),base=(64 if j==0 else -63,0,3*s))
            bed.sway('hock_'+k,(1,0,0),base=(-128 if j==0 else 124,0,0))
    for j,(length,nod,turn,rear,kick,fore,halo) in enumerate([
        (2,32,-6,0,0,2,2),(1.6,7,9,0,0,6,2),(1.86,-12,14,0,0,8,-1),
        (1.42,-46,14,3,0,28,1),(1.3,-31,-26,-15,68,8,-2),(1.76,9,3,29,0,63,4),
        (1.54,-54,3,3,7,16,6),(1.32,13,31,18,0,49,4),(1.7,-16,9,0,0,6,1),
        (1.56,-51,16,4,0,23,-5),(1.41,-44,-18,4,9,29,6),(1.64,27,-33,13,0,25,4),
        (2.41,24,15,21,0,44,7),(1.86,-18,49,3,0,19,-3),(1.8,-29,11,4,0,15,-3),
        (1.67,-45,23,8,0,24,-4),(1.4,-26,-39,-4,7,21,3),(1.56,-18,38,-6,18,11,-6),
        (2.21,23,-6,25,0,39,9),(1.34,-35,-17,12,3,28,5),(1.95,21,22,13,0,29,6),
        (1.73,-23,9,1,0,2,-5),(2.14,-28,-19,-9,42,33,-8)]):
        key='m'+str(j+1) if j<20 else ('cast','open','die')[j-20]
        c=r.clip(key,length)
        c.attack(back,(rear,-turn*.25,-3),(-rear*.43,turn*.31,2),(2,1,1))
        c.attack(back,(0,abs(rear)*.19,2),(0,-1,-2),ZERO,move=True)
        c.attack(neck,(nod,-turn*.7,-4),(-nod*.71,turn*.9,5),(1,-8,1))
        c.attack(mask,(nod*.34,-turn*.5,3),(-nod*.42,turn*.31,-8),at=.58)
        c.attack(jaw,(3,0,0),(-23,0,0))
        c.attack(eclipse,(0,halo,-2),(0,-2,0),ZERO,move=True)
        c.attack(tail,(-31,3,6),(28,37,5),at=.61)
        for s,n in SIDES:
            c.attack('antler_'+n,(-4,0,-s*3),(6,s*5,3*s),at=.61)
            c.attack('limb_'+n+'0',(fore+s*5,1,6*s),(-14+s*6,0,-4*s))
            c.attack('limb_'+n+'0',(0,rear*.46,0),(0,0,0),move=True)
            c.attack('hock_'+n+'0',(-fore*.66,0,0),(11,0,0),at=.55)
            c.attack('limb_'+n+'1',(kick*.33,0,2*s),(-kick,1,8*s))
            c.attack('hock_'+n+'1',(-kick*.22,0,0),(kick*.14,0,0))
    return r


def ember_deer():
    """One translucent pass for a member of the herd. A long spine, narrow
    muzzle and flickering tail distinguish the runners from their caller."""
    r=Rig('overhaul/ember_deer',{
        'haze':'59101a 973026 c94520 fa7530 ffac45',
        'coal':'2b1021 57151d 8e1a1a c6371b ee6c22',
        'stag':'8c180b b83711 dc551b f99221 ffb83e',
        'heat':'d8370d ff8820 fff4a8',
        'halo':'f97712 ffd752 fffff0',
    },{})
    spine=r.root.joint('spine',0,21,3)
    spine.box('haze',0,21,0,10.7,9,24,rx=-4)
    spine.box('stag',0,23,-1,9.8,7.4,27,rx=-6)
    spine.box('heat',0,24.3,3.7,5.5,3.55,24,rx=-4)
    spine.box('haze',0,22.2,-10,11.89,13,9.7,rx=-15)
    neck=spine.joint('neck',0,24,-10)
    neck.beam('stag',(0,23,-11),(0,33.2,-18),7.63,8)
    neck.beam('heat',(0,21.6,-13),(0,32,-20),4.1,3.5)
    neck.box('stag',0,33.44,-19.6,8,7.81,9.91,rx=-9)
    neck.box('heat',0,31,-25,5.5,4.75,6.42,rx=-21)
    neck.box('coal',0,30.4,-28,5,2.91,2.7,rx=-18)
    tail=spine.joint('tail',0,23,12)
    tail.beam('heat',(0,23.5,12),(0,28,19),4.22)
    tail.beam('halo',(0,28,19),(0,28.4,26.5),1.86)
    for s,n in SIDES:
        neck.box('halo',s*3.4,34.21,-24,2.3,2.12,2.29,rz=25*s)
        neck.beam('coal',(s*2,34.6,-16),(s*8,38,-12.9),2.57)
        neck.path('heat',[(s*2.8,36,-18),(s*6.6,41,-12),(s*10,44,-7)],1.76)
        neck.beam('halo',(s*6.53,41,-11.9),(s*6.53,44,-14),1.26)
        neck.beam('halo',(s*10,44,-7),(s*12,48,-6),1.14)
        for j in range(3):
            spine.box('heat',s*5.25,21.5,-5+j*4,1,8-j*1.36,1.72,rx=29)
            neck.beam('haze',(s*2.6,34-j*3.44,-17+j*2),(s*3.86,34-j*2.63,-7+j*3),2.67)
        for rear in [True,False]:
            z=9 if rear else -9
            part=('rear_' if rear else 'fore_')+n
            foot=(s*4,3,z)
            knee=(s*4,11.32,z+(3 if rear else -2.5))
            hip=spine.joint(part,s*4,21,z)
            hip.beam('coal',hip.point,knee,4,5.44)
            hip.box('haze',s*4,19.7,z,5.6,8.6,7)
            hip.box('heat',*knee,3.74,3.76,3.86)
            shin=hip.joint('shin_'+part,*knee)
            shin.beam('stag',knee,foot,2.22)
            shin.box('halo',*foot,2.8,2.41,3.36)
            shin.box('coal',s*4,1.44,z-1.13,3.24,2.78,4.56,rx=8)
    c=r.clip('walk',.53,True)
    c.sway(spine,(7.3,1.42,2.5),.2)
    c.sway(spine,(0,2.72,0),.11,(0,3.4,0),move=True)
    c.sway(neck,(-8,3,0),.34,(-10,0,0))
    c.sway(tail,(17,11,2),.3)
    for s,n in SIDES:
        for rear in [False,True]:
            k=('rear_' if rear else 'fore_')+n
            phase=.09*s+(.52 if rear else 0)
            c.sway(k,(48 if rear else 51,0,s*2),phase)
            c.sway('shin_'+k,(-37,0,0),phase-.11,(24 if rear else -22,0,0))
    return r
