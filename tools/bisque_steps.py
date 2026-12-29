"""The kiln stands on six articulated porcelain irons.

Each shin connects a riveted hip, elbow, sliding brass cuff and a
black point. Hold the point on the court while the pot tilts above it.
"""
from math import sin, cos, pi
from rig_art import SIDES, ZERO
from beast_steps import (add, align, angles, apply, difference, frame, hinge_point,
                         length, matrix, product, transpose)


LEGS=(
    # front braziers, the wide middle pair, and the short hind pair
    ('foot', (11.46,14.41,-8.89),(18.91,18.78,-13.67),(18.23,11.63,-20.1),(16.14,.16,-22.11)),
    ('flank',(11.31,14.47,0),(24.51,20.42,-3.87),(27.85,12.71,-.97),(28.23,.16,-.11)),
    ('heel',(10.26,14.04,8.21),(22.83,17.98,14.31),(23.76,10.52,19.96),(22.35,.16,21.71)),
)


def step(mode,k,s,t):
    """Translations and rotations at the six spike tips. SHERD is a
    projected fault; the legs themselves only scissor over the pot."""
    if mode=='idle':return ZERO,ZERO
    if mode=='walk':
        phase=2*pi*(t+.5*k+.5*(s>0))
        lift=max(0,cos(phase))**2
        return (-s*1.76*lift,3.87*lift,-3.2*sin(phase)),(8*lift,0,-s*7*lift)
    if mode=='die':return (s*2.82,0,(k-1)*2.5),(4-4*k,0,11*s)
    charge=min(1,t/.3416)
    hit=min(1,max(0,(t-.47)/.09))
    hold=min(1,max(0,(.8416-t)/.2216))
    wind=charge*(1-hit)
    push=hit*hold
    if k==0:
        if mode in ('m4','m10'):
            turn=-1 if mode=='m4' else 1
            lead=s==turn
            # The leading ankle passes above the return. Both blades
            # bite at the centre, with different heights and depths.
            up=8.1 if lead else 4.72
            swing=(9.7 if lead else 6.63)*wind
            cross=(16.58 if lead else 14.78)*push
            return ((s*(swing-cross),up*wind+push*(8.48 if lead else 2.16),
                     2.62*wind-push*(3.12 if lead else .43)),
                    (23*wind-18*push,0,s*(23*wind-48*push)))
        if mode in ('m5','m8','m11'):
            return ((s*(4.86*wind-3.7*push),8.1*wind,-3.66*push),(21*wind,0,-s*9.5*wind))
        if mode in ('m1','m3','m7','m9','cast'):
            sign=-1 if mode in ('m1','m9') else 1
            if s==sign:
                return ((-s*1.46*wind,7.3*wind+2.19*push,-4.21*push),(11*wind,0,-s*13*wind))
        if mode in ('m2','m6','m12','open'):
            return ((s*(2.8*wind+1.9*push),6.1*wind,2.26*wind),(12.7*wind,0,s*16*wind))
    if k==2 and (mode=='m6' and s>0 or mode=='m12' and s<0):
        return ((s*2.31*push,2.67*push,1.76*push),(-7*push,0,s*11*push))
    return ZERO,ZERO


def footwork(c,mode):
    if mode in ('idle','walk'):
        keys=[i/32 for i in range(33)]
    else:
        keys=(0,.079,.156,.24,.315,.3416,.4,.47,.48,.49,.50,.51,.52,.53,.54,.55,.56,
              .59,.62,.642,.671,.713,.749,.777,.803,.824,.8416,.881,.918,.954,1)
    shell={t:frame(c,'pot',t,spherical=True) for t in keys}
    for s,n in SIDES:
        for k,(name,_,_,_,toe) in enumerate(LEGS):
            tag=name+'_'+n
            arm=c.rig.joints[tag]
            shin=c.rig.joints['knee_'+tag]
            spike=c.rig.joints['iron_'+tag]
            tip=(toe[0]*s,*toe[1:])
            femur=difference(shin.point,arm.point)
            tibia=difference(spike.point,shin.point)
            point=difference(tip,spike.point)
            first,second=length(femur),length(tibia)
            joints={}
            elbows={}
            irons={}
            for t,(rotation,at) in shell.items():
                motion,angles_at=step(mode,k,s,t)
                goal=add(tip,motion)
                iron=matrix(angles_at)
                ankle=difference(goal,apply(iron,point))
                start=add(at,apply(rotation,arm.point))
                chord=difference(ankle,start)
                distance=length(chord)
                if not abs(first-second)<distance<first+second:
                    raise ValueError((mode,t,tag,'leg cannot reach tile',distance))
                hip=start
                guide=(s*(1.11 if k==0 else .54),1.73,(k-1)*.39-.37)
                elbow=hinge_point(hip,ankle,guide,first,second)
                upper=align(femur,difference(elbow,hip))
                lower=align(tibia,difference(ankle,elbow))
                joints[t]=angles(product(transpose(rotation),upper))
                elbows[t]=angles(product(transpose(upper),lower))
                irons[t]=angles(product(transpose(lower),iron))
            c.rot(arm,joints)
            c.rot(shin,elbows).rot(spike,irons)
