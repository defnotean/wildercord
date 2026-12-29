"""Load the bear's front pads and rear hocks against each change of weight.

The wrist and its five digit centres remain untouched in the server's
active half-turn. The guiding forefoot and pads do the balancing work.
"""
from math import cos, pi, sin
from rig_art import SIDES, ZERO, add
from beast_steps import (align,angles,apply,arc_turn,difference,dot,
                         matrix,product,scale,transpose)
from giant_steps import at, solve, surface


def key_times(mode):
    if mode=='idle':return [i/16 for i in range(17)]
    if mode=='walk':return [i/32 for i in range(33)]
    if mode in ('m2','m15'):
        return sorted({i/32 for i in range(33)}|{.18,.198,.23,.78,.825,.889})
    if mode in ('m5','die'):
        return sorted({i/64 for i in range(65)}|
                      {.3416,.47,.56,.62,.8416}|{.47+.0025*i for i in range(37)})
    return (0,.085,.171,.256,.307,.3416,.41,.47,.485,.50,.515,.53,.545,.56,.62,
            .654,.688,.722,.756,.79,.821,.8416,.901,.96,1)


def low(points,row):
    a,b,c=row
    return min(a*x+b*y+c*z for x,y,z in points)


def support(c,mode,keys,model):
    # In a roll the shoulder, moss-covered trunk or flank becomes
    # the support. Rotate onto it, never through it.
    fall=mode in ('die','m5')
    if not fall and mode not in ('m6','m10','m11'):return
    selected=model if fall else {'bib':model['bib'],'hump':model['hump']}
    root={}
    for t in keys:
        frame=at(c,t)
        floor=100
        for name,points in selected.items():
            if not points:continue
            turn,p=frame(name)
            floor=min(floor,p[1]+low(points,turn[1]))
        x,y,z=frame('root')[1]
        root[t]=x,y+max(0,(.42 if fall else .27)-floor),z
    c.tracks['root'].pop('position')
    c.move('root',root)


def gait(c,mode,keys,model,side,n):
    """One stride and its quiet counterpart share the same footprint.
    The leading paw reaches in while the opposite hind foot steps out.
    """
    def bones(*names):
        return [c.rig.joints[k+'_'+n] for k in names]
    arms=bones('arm','elbow','paw')
    shoulder,bend,front=arms
    hip,heel=bones('thigh','heel')
    rear_bone=difference(heel.point,hip.point)
    poses={}
    steps={}
    rear=[difference(p,heel.point) for p in model[heel.name]]
    fore=[difference(p,front.point) for p in model[front.name]]
    floor=.19
    for t in keys:
        frame=at(c,t)
        def place(j):
            rot,offset=frame(j.name)
            return add(offset,apply(rot,j.point))
        phase=2*pi*(t+(.5 if side<0 else 0))
        def stride(a):
            if mode=='idle':return 0,0
            return max(0,cos(a))**2,-sin(a)
        high,run=stride(phase)
        # Broad sole with a slight inward turn. At rest the nose
        # hangs above the gap between the two leading forelegs.
        yaw=side*5-2
        hand=matrix((8*high,yaw,side*2.1*high))
        height=floor-low(fore,hand[1])+5.1*high
        sx=side*15.58+1.04+side*high*1.71
        z=-17.79+side*1.48+5.74*run
        target=(sx,height,z)
        poses[t]=solve(arms,place(shoulder),frame('hump')[0],target,
                       (side*6.7,-5.3,8.6),hand)
        high,run=stride(phase+.41*pi)
        paw=matrix((12*high,-side*9.1,side*2.87*high))
        y=floor-low(rear,paw[1])+4.6*high
        aim=(side*13.56-3.67+side*.99*high,y,14.15-side*1.81+4.94*run)
        link=difference(aim,place(hip))
        start=align(rear_bone,link)
        parent=transpose(frame('hips')[0])
        glide=apply(parent,difference(link,apply(start,rear_bone)))
        steps[t]=glide,angles(product(parent,start)),angles(product(transpose(start),paw))
    for joints,plans in [(arms,poses),((hip,heel),steps)]:
        for j in joints:c.tracks.pop(j.name,None)
        c.move(joints[0],{k:v[0] for k,v in plans.items()})
        for i,j in enumerate(joints):
            c.rot(j,{k:v[1+i] for k,v in plans.items()})


def brace(c,mode,keys,model,s,n):
    """On a strike the shoulder follows its authored arc. Flex the
    unweighted wrist as it closes, fold the heel as weight shifts, then
    slide the scapula up the ribs only as far as required for contact.
    """
    rake=mode in ('m2','m15')
    live=rake and (s>0)==(mode=='m15')
    # A fallen bear has no obligation to keep its feet under its body.
    if mode in ('die','m5'):return
    for arm,knuckle in [('arm','paw'),('thigh','heel')]:
        front=arm=='arm'
        limb=arm+'_'+n
        tip=knuckle+'_'+n
        joint=c.rig.joints[limb]
        values={}
        rotations={}
        for t in keys:
            frame=at(c,t)
            pivot=c.rig.joints[tip].point
            pose,v=frame(tip)
            p=add(v,apply(pose,pivot))
            support=frame(c.rig.joints[tip].data['parent'])[0]
            previous=frame(joint.data['parent'])[0]
            turn,displacement=frame(limb)
            base=add(apply(turn,joint.point),displacement)
            adjusted=pose
            height=p[1]-pivot[1]
            if not (live and front):
                # Unload the fingers during big gestures. Just before
                # touchdown bring the pad level with the forest floor.
                w=min(1,max(0,1-height/4.6))
                if rake and not front:w=1
                if not front and mode=='m11':w*=max(0,1-6*min(t,1-t))
                yaw=angles(pose)[1]
                adjusted=arc_turn(angles(pose),(0,yaw,0),w)
                rotations[t]=angles(product(transpose(support),adjusted))
            floor=p[1]-dot(adjusted[1],pivot)+low(model[tip],adjusted[1])
            delta=max(0,.26-floor)
            if not front and mode not in ('m6','m11'):delta=.22-floor
            if front and rake and not live:delta=.22-floor
            if front and live and .3125<=t<=.6875:
                # Exact loaded contact position from TimberRake.paw.
                assert floor>.2
                values[t]=(0,-.7,-3)
            else:
                parent_origin=frame(joint.data['parent'])[1]
                local=apply(transpose(previous),difference(add(base,(0,delta,0)),parent_origin))
                values[t]=difference(local,joint.point)
        c.tracks[limb].pop('position',None)
        c.move(limb,values)
        if rotations:
            c.tracks[tip].pop('rotation')
            c.rot(tip,rotations)


def footsteps(r):
    body={key:tuple(surface(j)) for key,j in r.joints.items()}
    for k,c in r.clips.items():
        mode=k.split('.')[-1]
        keys=key_times(mode)
        support(c,mode,keys,body)
        for s,n in SIDES:
            if mode in ('idle','walk'):
                gait(c,mode,keys,body,s,n)
            else:
                brace(c,mode,keys,body,s,n)
