"""An agate-banded dune worm. Independent jaws hinge around an open throat."""
from math import cos, sin, pi, radians, degrees, hypot, atan2
from rig_art import Rig, ZERO, SIDES, offset


def sandmaw_wyrm():
    r=Rig('overhaul/sandmaw_wyrm',{
        'jet':'0c0712 1a1021 241c31 493444 836353',
        'scale':'311521 5b3026 8a5231 b97b43 ecab69',
        'sand':'54271a 83402a bf8049 e7b678 ffeaaf',
        'cap':'814025 a55c36 de9c61 f4c184 ffdfa4',
        'agate':'341220 581925 8e2424 c33d26 f5804c',
        'scar':'451925 8c2638 b6392b dd5531 ff8541',
        'gold':'663016 a2561b d4871a ffac36 ffe494',
        'ivory':'924c31 d6a371 f7ddae fff1d4 fffff2',
        'bone':'6f3225 9e5537 d68d55 e4bf85 fce0b5',
        'dark':'09050b 150a10 22111b 361429 462132',
        'pulp':'2d0817 571124 8c1c23 a93128 e64f2f',
        'vein':'bb380a f5801f fff498',
        'spark':'860b09 e42d0c ffc937'
    },{'vein':'glow','spark':'eyes'})

    def geode(x,y):
        d=round(hypot((x-8)*1.05+1.22*sin(.75*y),y-8)*1.14)
        if d<=7:
            return [('agate',0),('agate',1),('scar',2),('scar',2),('scar',4),
                    ('agate',2),('agate',3),('cap',4)][d]
        if d==8:return 'sand',1
        return 'sand',2 if y<5 else 1

    def stone(x,y):
        if y==10:return 'scale',1
        if y==9 or (y==8 and x%7<3):return 'gold',3
        if y==0:return 'cap',4
        if x in (0,12):return 'scale',1
        if (x+2*y+3)%12<2:return 'cap',3
        return 'sand',1+(x<7)+(y<6)

    def enamel(x,y):
        if x==0 or x==8:return 'bone',2
        if y<2+int(x%3==1):return 'bone',2+(x%2)
        if x==6 and y<8:return 'bone',3
        return 'ivory',3+int(x<4)
    r.texture('strata',13,11,stone)
    r.texture('geode',17,17,geode)
    r.texture('tooth',9,11,enamel)

    def segment(owner,i,x,y,z,rad):
        owner.box('jet',x,y,z,rad*1.59,15.3,rad*1.58,ry=22.5*i)
        for k in range(8):
            angle=k*45+22.5*(i%2)
            a=radians(angle)
            u,v=sin(a),-cos(a)
            def panel(mat,d,up,width,height,thick,rx,**tex):
                owner.box(mat,x+u*d,y+up,z+v*d,width,height,thick,rx,-angle,**tex)
            panel('scale',rad*.91,-1,rad*.85,13.44,2.5,10)
            panel('sand',rad,0,rad*.93,11.4,2.29,17,north='geode' if (k+2*i)%3==1 else 'strata')
            panel('cap',rad+1.12,-2.11,rad*.62,9.8,1.47,17,north='geode' if k%3==1 else 'strata')
            panel('gold',rad+2.07,-6.38,rad*.77,1.26,1.73,14)
            panel('gold',rad+1.54,-7.13,2.27,2.27,2.28,0)
            if v>.19:
                base=(x+u*(rad-.4),y+2,z+v*(rad-.4))
                tip=(x+u*(rad+5.84),y+7.24,z+v*(rad+5.84))
                owner.beam('jet',base,tip,3.97)
                owner.beam('jet',tip,offset(tip,u*2.29,3,v*2.29),1.98)
            elif k%2==0:
                panel('vein',rad+1,1.76,.74,4.18,1.19,17)

    # The first visible plates come out of the ground at an angle,
    # followed by progressively shorter vertebrae under the jaw.
    tail=r.root.joint('foot',0,0,0)
    waist=tail.joint('waist',0,11,3)
    neck=waist.joint('neck',0,24,1)
    skull=neck.joint('cowl',0,37,-2)
    segment(tail,0,0,4,2,12.9)
    segment(waist,1,0,16,3,12.3)
    segment(neck,2,0,28,0,11.8)
    # The second arc breaks the surface off the right cheek. Shift
    # each vertebra so even a head-on silhouette has two humps.
    back=r.root.joint('back',-12,0,14)
    back.beam('jet',(-11,3.4,13),(-42,2,43),15,16)
    for j in range(9):
        b=(j+1)*pi/10
        z=29-16.5*cos(b)
        x=-28+16*cos(b)
        y=-3.1+24.8*sin(b)
        def arc(mat,u,h,d,w,l,t,tilt=0,**faces):
            # Column normals rotate up over the crown. Each plate
            # meets the next under a narrow lap of dark gold.
            dz=h*sin(b)-d*cos(b)
            theta=pi*.243
            back.box(mat,x+u*cos(theta)-dz*sin(theta),y+d*sin(b)+h*cos(b),
                     z+u*sin(theta)+dz*cos(theta),w,l,t,rx=degrees(b)+tilt,ry=-degrees(theta),**faces)
        arc('jet',0,0,0,18.61,9.42,19.58)
        arc('scale',0,0,.73,20.8,8.73,20.7,east='geode',west='geode')
        for side,_ in SIDES:
            arc('sand',side*7.54,0,2.19,7.4,7.27,19.56,east='geode',west='geode')
            arc('gold',side*10.54,-2.88,1.8,2.14,1.55,20.9)
            arc('sand',side*11.2,.21,3.56,.92,5.63,13.6,east='strata',west='strata')
            arc('cap',side*8.4,0,11.6,5.38,7.9,3.54)
        arc('cap',0,0,11.73,15.8,8.54,4.24,north='strata')
        arc('gold',0,-2.81,14.16,18.11,2.07,1.81)
        arc('jet',0,0,16.27,4.61,4.1,8.31,21)
        arc('jet',0,1.3,19.56,2.56,2.59,6.13,17)

    # The cavity recedes past the ring of inner teeth. The last plate
    # hides the neck even viewed from below, but no face fills the mouth.
    y0=46.25
    skull.box('dark',0,y0,-3,22.3,22.3,11.44)
    skull.box('jet',0,y0,4,20.4,20.4,6.31,rz=45)
    throat=skull.joint('throat',0,y0,-10)
    for i in range(12):
        a=i*30
        x,y=sin(radians(a)),cos(radians(a))
        def ring(owner,mat,d,z,w,h,length,rx=0,**surfaces):
            owner.box(mat,d*x,y0+d*y,z,w,h,length,rx=rx,rz=-a,**surfaces)
        ring(skull,'jet',12.08,-4.6,7.42,6.23,18.2)
        ring(skull,'scale',15.22,-5.69,8.94,4.84,16.94,7)
        ring(skull,'sand',16.94,-5.37,9.82,3.26,14.31,5,up='geode' if i%2==0 else 'strata')
        ring(skull,'cap',17.43,-11.92,10.38,3.42,3.92,4,north='strata')
        ring(skull,'gold',18.75,-12,10.41,1.47,2.16,5)
        if i%3==0:
            ring(skull,'jet',19.72,-3,5.19,7.17,4.75,34)
            ring(skull,'jet',23,-.21,2.26,5.26,2.31,34)
        ring(throat,'pulp',9.45,-12,5.84,3.77,7.18,-18)
        ring(throat,'dark',7.53,-9.84,4.64,2.93,6.61,-17)
        ring(throat,'pulp',6.04,-8.93,3.71,2.15,3.19,-11)
        if i%2==0:ring(throat,'spark',6.63,-10.93,1.76,.88,1.33,4)
        ring(throat,'bone',8.94,-14,2.71,4.82,2.76,-48)
        ring(throat,'ivory',7.62,-12.89,1.4,2.84,1.68,-48)
        ring(throat,'bone',6.1,-10.55,1.06,3.35,1.26,-51)
    # Hooked mandibles have their own centres of rotation and a pair of
    # recurved flanking blades. Each opens into the next mandible's gap.
    for j in range(4):
        a=45+90*j
        x,y=sin(radians(a)),cos(radians(a))
        plate=skull.joint('jaw_'+str(j),x*13.83,y0+y*13.83,-9.43)
        tusk=plate.joint('tusk_'+str(j),x*14,y0+y*14,-17.32)
        def jaw(owner,mat,off,d,z,w,h,length,rx=0,**tex):
            owner.box(mat,x*d+y*off,y0+y*d-x*off,z,w,h,length,rx=rx,rz=-a,**tex)
        jaw(plate,'jet',0,13.45,-13,16.49,7.71,11.92,14)
        jaw(plate,'pulp',0,10.17,-15,13.24,3.98,8.25,14)
        jaw(plate,'gold',0,16.7,-13.32,15.33,3.77,10.32,15)
        jaw(plate,'sand',0,17.67,-13.11,13.43,3.7,9.46,15,up='geode')
        jaw(plate,'agate',0,19.07,-12.82,8,2.14,7.92,15,up='geode')
        jaw(plate,'cap',0,15.83,-18.28,13.84,4.92,4.92,north='geode')
        jaw(plate,'vein',0,16.33,-20.54,11.44,.84,1.01)
        jaw(tusk,'bone',0,13.4,-20.3,12.67,5.47,5.64,-3)
        jaw(tusk,'ivory',0,13.16,-23.45,8.79,4.21,5.41,-14,north='tooth')
        jaw(tusk,'ivory',0,11.72,-26.74,5.38,3.69,4.58,-31,north='tooth')
        jaw(tusk,'ivory',0,9.56,-29.01,4.23,2.59,4.66,-47)
        jaw(tusk,'ivory',0,7.07,-30.44,2.51,1.91,3.56,-66)
        jaw(tusk,'ivory',0,5.11,-31.28,1.36,1.01,2.74,-73)
        for s,_ in SIDES:
            jaw(tusk,'bone',s*5.41,12.36,-21.24,3.91,3.55,5.12,-12)
            jaw(tusk,'ivory',s*5.54,11.41,-23.92,2.51,3.19,4.42,-26)
            jaw(tusk,'ivory',s*5.38,10.09,-26.16,1.67,1.67,2.91,-47)
            jaw(plate,'bone',s*5.13,9.02,-18.53,2.19,4.67,2.84,-11)
            jaw(plate,'ivory',s*4.64,6.52,-18.47,1.4,2.71,1.78,-2)
            jaw(plate,'ivory',s*1.62,7.89,-20.08,1.78,5.78,1.91,-4)

    def flare(j,angle):
        a=pi/4+j*pi/2
        return (angle*cos(a),-angle*sin(a),0)

    for name,duration,w in [('idle',3.12,1),('walk',1.33,1.78)]:
        c=r.clip(name,duration,True)
        c.sway('foot',(2,4*w,3*w),.12,(-10,0,-12))
        c.sway('waist',(-2*w,2,3*w),.02,(11,0,20))
        c.sway('neck',(3*w,-3,3*w),.85,(5,0,7))
        c.sway('cowl',(-4*w,-3,-2*w),.31,(-11,0,-16))
        c.sway('throat',(0,0,6),.5,cycles=2)
        c.sway('throat',(0,0,1.44),.36,cycles=2,move=True)
        c.sway('back',(0,1.68*w,1.5*w),0,(0,-1,0),move=True)
        for j in range(4):
            c.sway('jaw_'+str(j),flare(j,4.61*w),.21*j,flare(j,6.12),cycles=2)
            c.sway('tusk_'+str(j),flare(j,3.15*w),.21*j-.11,cycles=2)

    # Curl, recoil and follow-through down three vertebrae. A jaw can
    # be charging, catching or dumping sand independently of the back.
    moves=[
        (  4,-19,  2,12, 4,  0,-10), # tunnel
        (-14,  7, -6, 4,12, 10,  1), # rumble
        (-21, 13,  9, 1,36, 21,  7), # surface
        (  8,-47,-13,21, 2,-24, -4), # dive
        ( 23,-72,  8,24,-8, -9,-19), # slam
        (-42,-58,  2,17, 9,  9,-17), # jaw stuck
        ( 14,-16,-15,-4,34,  6,  0), # spit
        ( 19,-61, -4,43,-9,-15,-26), # gulp
        (-31,  6, 23,-4, 3, 17, -9), # swallow
        ( -6, 33,-24,22,42, 31, -8), # choke
        ( 14,-23, 18,27,-5, 23,-20), # funnel
        (-14, 25, -8, 0,39, 38, -7), # geyser
        ( -1, -9, 34,-6, 5, 19,  4), # quills
        ( 32,-58, 13,12,28, 11, -7), # leap
        (-63,-73,-14,31,11, 12,-22), # beached
        (-11, 22, 32, 7,32,  8,  5), # thrash
        ( 16, -7,-37,23,13,  5,  8), # shed armour
        ( 12,-45,-29,21,-2, -8, -3), # shear left
        (  7,-37, 31,24,-1, 13, -5)  # shear right
    ]
    extra=[('cast',(18,-25,16,12,19,5,3)),('open',(-13,8,-14,18,33,8,1)),
           ('die',(11,-65,-31,0,28,8,-25))]
    for name,(rear,whip,twist,jaw,clamp,pitch,lift) in extra+[('m'+str(i+1),q) for i,q in enumerate(moves)]:
        c=r.clip(name,1.81)
        for part,f,k in [('foot',.27,.48),('waist',.42,.77),('neck',.31,1)]:
            c.attack(part,(rear*f,twist*.41*k,-twist*f*.64),(whip*f,-twist*.48*k,twist*f),
                     (whip*f*.44,twist*.33*k,twist*f*.39),rest=(-27,0,-13) if name=='die' else ZERO)
        c.attack('foot',(0,-2,0),(0,lift,-1.6),(0,lift*.47,0),move=True)
        c.attack('cowl',(.26*rear,0,-twist*.59),(pitch,twist*.26,-twist*.69),(pitch*.47,0,4))
        c.attack('throat',(0,0,twist),(0,0,-twist*1.4))
        c.attack('throat',(0,0,2.36),(0,0,-2.87),move=True)
        c.attack('back',(0,lift*.21-2,1),(0,4.21-abs(lift)*.64,1.8),(0,-2,0),move=True)
        c.attack('back',(-rear*.34,twist*.36,4),(-whip*.21,-twist*.69,-7))
        for j in range(4):
            lead=1 if j==0 or j==3 else .88
            c.attack('jaw_'+str(j),flare(j,lead*jaw),flare(j,clamp),flare(j,(jaw+clamp)*.4))
            c.attack('tusk_'+str(j),flare(j,jaw*.37),flare(j,clamp*.32),flare(j,-3.7),at=.575)
    return r
