"""Block out the moving bell, hands and clapper in the nave's frame.

The hood is a real separate body. The lifted hood shares no inherited
motion with the exposed head while it rests on the server mark. A hand
or foot that carries the body bends at its elbow or knee above the floor.
"""
from dataclasses import dataclass
from math import cos, pi, sin

from beast_steps import add, angles, apply, difference, matrix, product, transpose
from giant_steps import solve
from rig_art import SIDES, ZERO

PIXELS=16/1.01
LEFT=(-27.74,0,-18.33,0,-4,0)
RIGHT=(27.74,0,-16.04,0,5,0)
RIM=34.86
CENTER=3.5*PIXELS
POST=3.4*PIXELS


@dataclass(frozen=True)
class Pose:
    back: tuple=ZERO
    shift: tuple=ZERO
    bell: tuple=(18,0,-24)
    crown: tuple=(6.53,60.92,-15.31)
    left: tuple=LEFT
    right: tuple=RIGHT
    chime: tuple=ZERO
    grip: tuple=()
    tide: tuple=ZERO


def interpolate(a,b,t):
    return tuple(x+(y-x)*t for x,y in zip(a,b))


def stance(c,poses,*,cycle=False):
    """The six hand values give x, clearance, z and absolute attitude.
    Position the grip on the hammer *after* moving the bell. On the
    ground the clapper's end is independent of the hauling shoulders.
    """
    joints=c.rig.joints
    chains={}
    turns={}
    moves={}
    for s,n in SIDES:
        for group in (('thigh','shin','boot'),('shoulder','cuff','knuckles')):
            chain=tuple(joints[k+'_'+n] for k in group)
            chains[group[0],s]=chain
    wreck=joints['wreck'].point
    bell=joints['bell'].point
    tongue=joints['tongue'].point

    def key(j,t,rot,pos=None):
        turns.setdefault(j,{})[t]=rot
        if pos is not None:moves.setdefault(j,{})[t]=pos

    def limb(bones,t,parent,anchor,palm,pole,rot):
        origin=add(anchor,apply(parent,difference(bones[0].point,wreck)))
        fix=solve(bones,origin,parent,palm,pole,rot)
        for i,j in enumerate(bones):
            key(j.name,t,fix[i+1],fix[0] if not i else None)

    for time,pose in poses:
        t=time/c.seconds
        r=matrix(pose.back)
        pivot=add(wreck,pose.shift)
        key('wreck',t,pose.back,pose.shift)
        key('bell',t,pose.bell,difference(pose.crown,bell))
        key('brine',t,pose.tide)
        if pose.grip:
            # The clapper has been pulled out of the hood and grasped.
            # Compensate for the rotation of its old parent until it returns.
            turn=transpose(matrix(pose.bell))
            local=apply(turn,difference(pose.grip,pose.crown))
            key('tongue',t,angles(turn),difference(local,difference(tongue,bell)))
        else:key('tongue',t,pose.chime,(0,5.41,0))
        walk=cycle=='walk'
        kneel=cycle=='bed'
        for s,n in SIDES:
            phase=2*pi*(t+(0 if s==1 else .5))
            lead=max(0,sin(phase))**2 if walk else 0
            travel=cos(phase)*5.43 if walk else 0
            foot=(s*(15.3 if kneel else 12.4),5.26+lead*4.32,
                  10.7 if kneel else 6.7+travel-.4*s)
            toe=matrix((-7*lead,-s*(11 if kneel else 6),0))
            limb(chains['thigh',s],t,r,pivot,foot,(s*.71,-.3,-1),toe)
            x,dy,z,pitch,yaw,roll=pose.left if s<0 else pose.right
            if walk:
                high=max(0,-sin(phase))**2
                dy+=5.76*high
                z-=travel*1.18
                pitch+=9*high
            hand=(x,11.89+dy,z)
            # Widen the elbows progressively as the hands reach the rim.
            guide=(s*.91,-.19-min(1,dy/33),.67)
            limb(chains['shoulder',s],t,r,pivot,hand,guide,matrix((pitch,yaw,roll)))
    for n,keys in turns.items():c.rot(n,keys)
    for n,keys in moves.items():
        if any(k!=ZERO for k in keys.values()):c.move(n,keys)


def breath(rig,mode,sec):
    c=rig.clip(mode,sec,True)
    count=32 if mode=='walk' else 16
    poses=[]
    for i in range(count+1):
        phase=2*pi*i/count
        a,b=sin(phase),cos(phase)
        if mode=='bed':
            p=Pose((-12+.83*a,1,-3+.61*b),(0,-5.8+.35*b,0),
                   (-8+a,0,-15+b),(2.1,50.74+.35*b,-18.7),
                   (-32,0,-24,0,-13,0),(31,0,-23,0,9,0),(a,0,3*b))
        elif mode=='walk':
            p=Pose((-3+1.3*b,5*a,2.4*a),(a,.7*cos(phase*2),-1),
                   (16+4*b,6*a,-23+4*a),(5.6-2*a,60.5+.7*cos(phase*2),-16+2*b),
                   chime=(-13*b,0,-9*a))
        else:
            p=Pose((.97*b,1.6*a,.87*a),(.54*a,.53*b,0),
                   (20+2*b,2.61*a,-24-2.4*a),(6.35-.74*a,60.9+.54*b,-16-.61*b),
                   chime=(5*a,0,-6*b))
        poses.append((sec*i/count,p))
    stance(c,poses,cycle=mode)
    c.sway('railing',(2,1.6,2.1),.41)
    for i in range(6):c.sway('rag'+str(i),(4,-3,3),i*.09,(0,0,-2))


def exchange(rig,name,beats):
    c=rig.clip(name,beats[-1][0])
    rows=[beats[0]]
    for (start,a),(stop,b) in zip(beats,beats[1:]):
        n=1 if a==b else (8 if stop-start>.1 else 5)
        for j in range(1,n):
            t=j/n
            ease=t*t*(3-2*t)
            aa=a.grip
            bb=b.grip
            if bool(aa)!=bool(bb):
                def carry(pose):
                    return add(pose.crown,apply(matrix(pose.bell),(0,-6.59,0)))
                aa=aa or carry(a)
                bb=bb or carry(b)
            pair=[(getattr(a,k),getattr(b,k)) if k!='grip' else (aa,bb)
                  for k in Pose.__dataclass_fields__]
            rows.append((start+(stop-start)*t,Pose(*(interpolate(x,y,ease) for x,y in pair))))
        rows.append((stop,b))
    stance(c,rows)
    c.rot('railing',{t/c.seconds:(-p.back[0]*.48,-p.back[1]*.24,-p.back[2]*.54)
                     for t,p in beats})
    for i in range(6):
        # Keep the drapery above the kneeling knee and out of the
        # hammer's swing. The outer canvas is shorter and lags.
        c.rot('rag'+str(i),{t/c.seconds:(-p.back[0]*.73+max(0,-p.shift[1]-3)*4,
                            i-3,-p.back[2]*.63+4*sin(i*.71+t*6)*(t>0))
                            for t,p in beats})


def belfry(r):
    for name,duration in [('bed',5.2),('idle',4.35),('walk',1.91)]:
        breath(r,name,duration)
    rest=Pose()
    brace=Pose((-7,0,0),(0,-2,-2),(8,0,-14),(2,53,-19))
    bare=Pose((8,0,4),(0,-2,1),(47,3,-19),(1,55,-14),
              (-32,3,-15,8,-11,2),(32,4,-15,7,14,-3),(-12,0,9))
    def blow(name,wind,hit,follow=rest,*,hold=.12):
        exchange(r,name,[(0,rest),(.63,wind),(.82,wind),
                         (1,hit),(1+hold,hit),(1.52,follow),(1.83,rest)])
    blow('m1',brace,bare)
    blow('m2',rest,brace)
    blow('m3',bare,Pose((-10,1,-2),(0,-4,-1),(-4,0,-18),(3,52,-19),
                        (-31,0,-21,0,-8,0),(29,0,-22,0,7,0)))
    # A low forearm sweep into an opposite backhand, then a headlong run.
    load=Pose((-5,-20,2),(0,-1,-2),(10,-8,-23),(4,54,-16),
              (-41,13,-14,32,13,27),RIGHT)
    blow('m4',load,Pose((-8,14,-3),(0,-1,-4),(21,10,-11),(-3,54,-18),
                        (-26,8,-33,16,26,-12),RIGHT,(8,0,18)),brace)
    draw=Pose((4,13,-6),(0,1,0),(11,9,-16),(3,59,-14),
              LEFT,(38,25,-21,43,-13,-21))
    blow('m12',draw,Pose((-8,-13,4),(0,-1,-3),(29,-7,-11),(4,54,-18),
                         LEFT,(41,5,-21,13,-22,7),(-8,0,-19)),brace)
    ram=Pose((-13,0,-2),(0,-3,-6),(49,0,-5),(0,46,-27),
             (-27,2,-18,6,-12,0),(27,2,-17,5,11,0),(-22,0,0))
    blow('m7',brace,ram,brace)
    blow('m8',brace,draw)
    # Winded. The free arm takes the weight while the chain drags behind it.
    blow('m9',brace,Pose((5,3,-6),(0,-2.1,2),(32,5,-17),(-1,55,-14),
                         (-29,1,-12,2,1,2),(26,0,-19,0,7,0),(-6,1,12)))
    shelter=Pose((-18,0,-1),(0,-4,-2),(6,0,-5),(0,43,-22),
                 (-20,14,-22,31,-11,4),(20,14,-22,31,11,-4))
    blow('m10',brace,shelter,shelter)
    # The closing net comes down on both sides of the prey.
    blow('m13',shelter,Pose((-12,-3,0),(0,-2.1,-4),(23,0,-9),(0,51,-24),
                            (-18,0,-28,0,-12,0),(18,0,-28,0,12,0),(23,0,0)),brace)
    blow('m17',ram,Pose((6,7,3),(1,-.7,3),(51,-9,12),(-3,54,-16),
                         (-31,4,-17,7,-13,3),(29,0,-11,0,9,0),(-27,0,18)),brace)
    blow('open',brace,bare,bare)
    # The pull and both flooded strikes have separate hand shapes.
    raised=Pose((4,0,-1),(0,1,-1),(26,0,-16),(0,60,-13),
                (-34,37,-16,64,8,13),(34,37,-16,64,-8,-13))
    slam=Pose((-14,0,0),(0,-2.7,-5),(19,0,-13),(0,51,-21),
              (-17,0,8.4-2.2*PIXELS,0,-5,0),(17,0,8.4-2.2*PIXELS,0,5,0))
    blow('m6',raised,slam,brace,hold=.31)
    blow('m15',bare,Pose((-11,0,0),(0,-2.1,-3),(-3,0,-8),(0,50,-21),
                         (-22,0,-23,0,-6,0),(22,0,-23,0,6,0)),brace)
    haul=Pose((4,0,-2),(0,1,0),(21,0,-11),(0,60,-13),
              (-12,37,-23,52,8,16),(12,37,-23,52,-8,-16),grip=(0,58,-29))
    drive=Pose((-15,0,1),(0,-2,-4),(14,0,-8),(1,49,-22),
               (-12,0,-23,0,-1,0),(12,0,-23,0,1,0),grip=(0,17.03,-2*PIXELS))
    blow('m5',haul,drive,brace)
    def planted(tug):
        return Pose((-21+tug,0,0),(0,-3+tug*.36,-9),(11+tug*2,0,-7),
                    (2,48+tug,-30+tug),
                    (-12.74,0,8.57-POST,0,2,0),(12.74,0,8.57-POST,0,-2,0),
                    grip=(0,16.71,-POST))
    lodged=planted(0)
    exchange(r,'m16',[(0,rest),(.57,haul),(.8,haul),(1,lodged),(1.55,lodged)])
    exchange(r,'stuck',[(0,lodged),(.26,planted(2)),(.38,lodged),(.61,planted(3)),
                        (.84,lodged),(1.2,planted(2.5)),(1.51,lodged),(1.8,planted(3))])
    # Aim the mouth in its two sectors and then fling it overhead.
    def peal(angle):
        return Pose((3,angle*.16,0),(0,0,-2),(84,angle,0),(0,54,-15),
                    (-26,23,-17,24,-8,15),(26,23,-17,24,8,-15),
                    chime=(-31,0,-11))
    blow('m14',brace,peal(32),bare)
    blow('m11',brace,peal(-55),bare)
    blow('m18',peal(0),raised,bare)
    blow('cast',bare,peal(0))
    chime=Pose((-1,0,-3),(0,-.31,-1),(17,3,-38),(2,55,-16),
               LEFT,(16,29,-18,12,21,25),(-31,0,-24))
    exchange(r,'ring',[(0,rest),(.79,draw),(1,chime),(1.14,draw),(1.35,draw),
                       (1.5,chime),(1.76,bare)])
    # The real mark is supplied by the client while the hood is in flight.
    # At rest here the rim touches the 3.5 block datum, not the rope end.
    lift=Pose((6,0,0),(0,0,-2),(2,0,-3),(0,73,-21),
              (-20,38,-19,52,-15,8),(20,38,-19,52,15,-8))
    dropped=Pose((-13,0,0),(0,-2,-4),ZERO,(0,56-RIM+.19,-CENTER),
                 (-25,0,-26,0,-4,0),(25,0,-26,0,4,0),
                 grip=(0,17.54,-CENTER),tide=(-84,0,0))
    exchange(r,'cover',[(0,rest),(.64,lift),(.79,lift),(1,dropped),(2.19,dropped),
                        (2.39,lift),(2.5,rest)])
    exchange(r,'die',[(0,rest),(.33,bare),(.77,shelter),(1,brace)])
