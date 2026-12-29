"""Stances for the Hollow Matron. Plant the last segment of each leg
in the ward, then bend the upper links into the shell above it.
"""
from math import cos, pi, sin, sqrt
from beast_steps import (add, align, angles, apply, difference, frame, hinge_point,
                         length, matrix, product, scale, transpose)
from rig_art import SIDES, ZERO


def footwork(c,mode,reach=0):
    """The first legs lead the high sweep and its low return. The
    second row carries the body underneath. The rear pair cocks for
    thistledown. On the thread all eight points fold under the dome.
    """
    hanging=mode=='bed'
    walking=mode=='walk'
    if mode in ('idle','walk','bed'):
        keys=[i/32 for i in range(33)]
    elif mode=='m20':
        keys=[k/30 for k in range(31)]
    else:
        keys=(0,.079,.156,.24,.315,.3416,.4,.47,.48,.49,.5,.51,.52,.53,.54,.55,.56,
              .59,.62,.642,.671,.713,.749,.777,.803,.824,.8416,.881,.918,.954,1)
    torso={t:frame(c,'heart',t,spherical=True) for t in keys}
    for side,n in SIDES:
        for j in range(4):
            tag=n+str(j)
            hip,shin,tip=[c.rig.joints[key+tag] for key in ('leg_','shin_','tip_')]
            toe=(tip.point[0]+side*1.4,.31,tip.point[2]-1.23)
            femur=difference(shin.point,hip.point)
            tibia=difference(tip.point,shin.point)
            point=difference(toe,tip.point)
            first,second=length(femur),length(tibia)
            pivots={}
            elbows={}
            wrists={}
            points={}
            for t in keys:
                parent,p=torso[t]
                base=add(p,apply(parent,hip.point))
                pitch,yaw,roll=0,0,0
                if hanging:
                    phase=2*pi*(t+j*.13+side*.04)
                    target=(side*(10.7+1.41*j+sin(phase)),6.31+j*4.77+cos(phase),-12.76+6.61*j)
                    roll=-side*(23.31+3*sin(phase))
                    pitch=7.13-j*5.71
                    bend=(side*1.31,.97,(j-1.5)*.71)
                elif mode=='m20':
                    # Follow the first impact and then lock the feet.
                    target=add(toe,(side*3.21,0,-2.91 if j<2 else 2.19))
                    bend=(side*.63,1.21,(j-1.5)*.43)
                elif walking:
                    phase=2*pi*(t+j*.5+.5*(side>0))
                    swing=sin(phase)
                    lift=max(0,cos(phase))**2
                    target=add(toe,(-side*1.71*lift,4.41*lift,-4.17*swing))
                    pitch=12*lift
                    roll=-7.91*side*lift
                    bend=femur
                elif mode=='idle':
                    target=toe
                    bend=femur
                else:
                    target,turn=reach_to(mode,reach,side,j,toe,t)
                    pitch,yaw,roll=turn
                    bend=(side*(.91 if j<2 else .44),1.17,(j-1.5)*.47)
                foot=matrix((pitch,yaw,roll))
                ankle=difference(target,apply(foot,point))
                chord=difference(ankle,base)
                distance=length(chord)
                span=min(first+second-.39,max(abs(first-second)+.43,distance))
                slide=scale(chord,1-span/distance)
                base=add(base,slide)
                elbow=hinge_point(base,ankle,bend,first,second)
                upper=align(femur,difference(elbow,base))
                lower=align(tibia,difference(ankle,elbow))
                pivots[t]=apply(transpose(parent),slide)
                elbows[t]=angles(product(transpose(parent),upper))
                wrists[t]=angles(product(transpose(upper),lower))
                points[t]=angles(product(transpose(lower),foot))
            c.move(hip,pivots).rot(hip,elbows)
            c.rot(shin,wrists).rot(tip,points)


def reach_to(mode,reach,s,j,toe,t):
    wind=min(1,t/.3416)
    snap=min(1,max(0,(t-.47)/.09))
    release=min(1,max(0,(t-.62)/.2216))
    rise=wind*(1-snap)
    hit=snap*(1-release)
    spread,height,step,pitch,yaw,roll=0,0,0,0,0,0
    if mode in ('m5','m8') and j==0:
        high=mode=='m5'
        direction=1 if high else -1
        height=(24.3 if high else 9.31)*rise+(25.3 if high else 2.13)*hit
        sweep=direction*(17.44*rise-14.76*hit)
        spread=sweep-s*(6.91*rise+8.11*hit)
        step=-3.61*rise-(8.61+3.11*s*direction)*hit
        pitch=(54 if high else 27)*hit+34*rise
        yaw=-direction*43*hit
        roll=-s*13*rise-sweep*.83
    elif mode=='m16' and j==0:
        spread=s*(18.11*rise+3.47*hit)
        height=9.71*rise+5.74*hit
        step=-9.71*hit
        pitch=24*hit
        roll=-19*s*hit
    elif mode=='m19' and j<2:
        spread=-s*(19.73 if j==0 else 7.41)*hit
        height=(14.73 if j==0 else 8.17)*rise+(4.17 if j==0 else .41)*hit
        step=-(7.43 if s>0 else 1.31)*hit
        pitch=22*hit
    elif mode in ('m18','m6','m21') and j==3:
        spread=s*(7.41*rise+3.63*hit)
        height=5.53*rise+10.47*hit
        step=-2.17*rise+8.41*hit
        pitch=-23*hit
        roll=11*s*hit
    elif mode in ('m10','m11','m17') and j<3:
        lift=max(0,sin(2*pi*t+j*pi+s*pi/2))**2
        height=lift*(rise+hit)*7.26
        step=(rise+hit)*4.41*cos(2*pi*t+j*pi+s*pi/2)
        pitch=lift*19*(rise+hit)
    elif mode in ('m3','m14','open','die'):
        spread=s*(2.43*rise+5.11*hit)
        if mode=='m14':
            height=6*rise*(1+sin(2*pi*t+s*j))
            pitch=s*17*rise
    elif j==0 or j==1 and mode in ('m13','m15','m7'):
        h=(4.31+abs(reach)*.26)*(1-j*.27)
        if mode in ('m15','m13'):h*=1.47
        height=h*rise
        spread=s*(3.31*rise-2.71*hit)
        step=2.73*rise-(6.31 if j==0 else 3.13)*hit
        pitch=rise*21
        roll=-s*23*rise
    return add(toe,(spread,height,step)),(pitch,yaw,roll)


def silk_origin(c,spit):
    # HollowMatron.spool() fixes the launch point at head() with a
    # further 0.4 block of elevation for the glob. The web comes from
    # between the palps. The torso turns behind that exact point.
    face=c.rig.joints['head']
    muzzle=(0,23.11,-25.79)
    target=scale((0,1.3 if spit else .9,-1.4),16/.805)
    pose=matrix((3.29 if spit else -7.11,0,0))
    pivot=difference(target,apply(pose,difference(muzzle,face.point)))
    parent,at=frame(c,'heart',.56,spherical=True)
    hit=angles(product(transpose(parent),pose))
    shift=difference(apply(transpose(parent),difference(pivot,at)),face.point)
    c.attack(face,(9,7,1),hit,(-3,-6,0))
    c.attack(face,ZERO,shift,ZERO,move=True)


def buried(c):
    """Thirty ticks caught in the ground. The head works around the
    immovable points rather than pulling a pair of fangs through stone.
    """
    body=c.rig.joints['heart']
    head=c.rig.joints['head']
    turns={}
    shifts={}
    for tick in range(31):
        phase=tick/30
        wrench=sin(pi*tick/4)
        charge=sin(phase*pi)
        turns[phase]=(-13.47+2.11*wrench,2.47*charge,1.1*cos(phase*pi*4))
        shifts[phase]=(.47*charge,-2.21+wrench*.51,-1.76+.71*charge)
    c.move(body,shifts).rot(body,turns)
    sockets={n:{} for _,n in SIDES}
    turns={}
    shifts={}
    for tick in range(31):
        t=tick/30
        torso,at=frame(c,'heart',t,spherical=True)
        wrench=sin(pi*tick/4)
        desired=matrix((-14.17+3.49*wrench,0,0))
        for side,n in SIDES:
            pivot=c.rig.joints['fang_'+n].point
            tip=(side*1.43,12.31,-27.71)
            tooth=difference(tip,pivot)
            mark=(side*2.41,-.49,-1.4*16/.805)
            # Slide the upper jaw's pivot along the circle of the
            # fang's length. Neither contact point drifts with the jaw.
            dx=mark[0]-pivot[0]
            dz=-4.71+.63*wrench
            dy=-sqrt(length(tooth)**2-dx*dx-dz*dz)
            hinge=difference(mark,(dx,dy,dz))
            pose=align(tooth,(dx,dy,dz))
            sockets[n][t]=angles(product(transpose(desired),pose))
            root=difference(hinge,apply(desired,difference(pivot,head.point)))
        turns[t]=angles(product(transpose(torso),desired))
        shifts[t]=difference(apply(transpose(torso),difference(root,at)),head.point)
    c.move(head,shifts).rot(head,turns)
    c.sway('chapel',(1.37,1.21,.74),base=(14,0,0),cycles=3)
    for s,n in SIDES:
        c.rot('fang_'+n,sockets[n])
        c.sway('palp_'+n,(9,11*s,8),s*.17,base=(12,s*21,-s*19),cycles=3)
    footwork(c,'m20')
