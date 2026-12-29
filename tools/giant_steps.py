"""Ground two giants of very different build without changing their timings.

A rigid limb is solved between three pivots. The knee or inner elbow
selects the bend plane. Fingers and knuckles are sampled from the actual
sculpture, including bevels, rather than a constant wrist-to-ground offset.
"""
from math import cos, pi, sin
from beast_steps import (difference,scale,length,align,angles,apply,transpose,
                         product,matrix,hinge_point,arc_turn,normal,dot)
from rig_art import ZERO, add, offset


def surface(joint):
    for cube in joint.boxes:
        x,y,z=cube['origin']
        w,h,d=cube['size']
        center=x+w/2,y+h/2,z+d/2
        pivot=cube.get('pivot',center)
        rotate=matrix(cube.get('rotation',ZERO))
        def transform(v):
            return add(pivot,apply(rotate,difference(v,pivot)))
        if 'wildercord_sections' in cube:
            for k,(u,v,a,b,r,i,j) in enumerate(cube['wildercord_sections']):
                a,b=a/2,b/2
                for dx,dz in ((r-a,-b),(a-r,-b),(a,r-b),(a,b-r),
                              (a-r,b),(r-a,b),(-a,b-r),(-a,r-b)):
                    yield transform((center[0]+u+dx,y+k*h+i*dx+j*dz,center[2]+v+dz))
        else:
            for i in (x,x+w):
                for j in (y,y+h):
                    for k in (z,z+d):
                        yield transform((i,j,k))


def at(c,t):
    """Share parent matrices within this sample while calculating both hands."""
    frames={None:(matrix(ZERO),ZERO)}
    def frame(name):
        if name in frames:return frames[name]
        joint=c.rig.joints[name]
        r,p=frame(joint.data.get('parent'))
        def sample(channel):
            keys=c.tracks.get(name,{}).get(channel)
            rotation=channel=='rotation'
            if not keys:return matrix(ZERO) if rotation else ZERO
            rows=[(float(k)/c.seconds,v) for k,v in keys.items()]
            for (a,u),(b,v) in zip(rows,rows[1:]):
                if t<=b:
                    f=max(0,(t-a)/(b-a))
                    if rotation:return arc_turn(u,v,f)
                    return add(scale(u,1-f),scale(v,f))
            return matrix(rows[-1][1]) if rotation else rows[-1][1]
        pos=add(p,apply(r,add(joint.point,sample('position'))))
        turn=product(r,sample('rotation'))
        frames[name]=(turn,difference(pos,apply(turn,joint.point)))
        return frames[name]
    return frame


def solve(joints,base,parent,target,guide,orient,start=None,next_joint=None):
    shoulder,bend,tip=joints
    upper=difference(bend.point,shoulder.point)
    lower=difference(tip.point,bend.point)
    reach=difference(target,base)
    span=max(.001,length(reach))
    a,b=length(upper),length(lower)
    # A small scapular glide so the links never lengthen or reverse.
    shift=scale(reach,1-min(a+b-.13,max(abs(a-b)+.13,span))/span)
    base=add(base,shift)
    if abs(dot(normal(guide),normal(reach)))>.99999:
        guide=add(guide,(1,0,.37))
    hinge=hinge_point(base,target,guide,a,b)
    def turn(before,link,v):
        if before is None:return align(link,v)
        return product(align(apply(before,link),v),before)
    first=turn(start,upper,difference(hinge,base))
    second=turn(next_joint,lower,difference(target,hinge))
    return (apply(transpose(parent),shift),angles(product(transpose(parent),first)),
            angles(product(transpose(first),second)),angles(product(transpose(second),orient)))


def plant(c,mode,leg,arm,digits,*,iron=False):
    # The extra samples lie on either side of the same contact marker
    # as the upper body. Only the walk uses a regular cadence.
    keys=(0,.06,.12,.18,.24,.29,.317,.3416,.41,.47,.4775,.485,.4925,.50,.5075,
          .515,.5225,.53,.5375,.545,.5525,.56,.59,.62,.638,.656,.675,.704,.73,
          .758,.785,.812,.832,.8416,.88,.92,.96,1)
    if iron and mode=='die':keys=sorted(set(keys)|{i/80 for i in range(81)})
    if mode=='walk':keys=[i/32 for i in range(33)]
    if mode=='idle':keys=[i/16 for i in range(17)]
    loaded=mode in ('m4','m8','m9','m27')
    def chain(path):return tuple(c.rig.joints[k] for k in path)
    legs=chain(leg)
    arms=chain(arm)
    top,shin,foot=legs
    shoulder,elbow,wrist=arms
    s=1 if shoulder.point[0]>0 else -1
    contact={j.name:tuple(surface(j)) for j in (wrist,*chain(digits))}
    soles={}
    palms={}
    for t in keys:
        frame=at(c,t)
        def locate(j):
            r,v=frame(j.name)
            return add(apply(r,j.point),v)
        r,v=frame(top.data['parent'])
        hip=add(apply(r,top.point),v)
        f=foot.point
        phase=2*pi*(t+(0 if s==1 else .5))
        step=max(0,sin(phase))**2 if mode=='walk' else 0
        stamp=0
        if mode=='m1' and s==1:
            stamp=min(1,t/.3416,max(0,(.56-t)/.09))
        trail=cos(phase)*(5.91 if iron else 6.41) if mode=='walk' else (0 if iron else -2.71*s)
        settle=.24 if mode=='die' else 0
        pos=offset(f,x=.47*s*step,y=step*4.76+stamp*8.74+settle,z=trail-stamp*6.21)
        orientation=matrix((-8*step-11*stamp,-s*(5 if iron else 8),0))
        soles[t]=solve(legs,hip,r,pos,(s*.46,-.23,-1),orientation)

        # Meet the hammer's cloud at the server's projected distance.
        # Keep the articulated finger curl authored for the current beat.
        upper,lower,hand=(frame(j.name)[0] for j in arms)
        pivot=locate(wrist)
        weight=min(1,max(0,(t-.47)/.09),max(0,(.8416-t)/.2216)) if loaded else 0
        rest=0
        if iron:
            if mode=='m9':weight=min(1,max(0,(1.-t)/.212))
            elif mode in ('idle','walk'):
                rest=1.
            elif mode=='die':
                rest=max(0,min(1,(t-.425)/.122),1-t/.19)
            else:
                rest=max(0,1-t/.19,1-(1-t)/.18)
        if iron and mode=='m9':
            orient=arc_turn((0,-s*6,0),(0,-s*4,s*4),weight)
        elif rest:
            orient=arc_turn(angles(hand),(0,-s*6,0),rest)
        elif weight:
            orient=arc_turn(angles(hand),(0,-s*4,s*4 if iron else -s*4),weight)
        else:
            orient=hand
        # Replace the original palm's orientation but keep the pose
        # of every finger relative to it.
        row=product(orient,transpose(hand))[1]
        floor=100.
        for name,points in contact.items():
            r1,p=frame(name)
            x,y,z=apply(transpose(r1),row)
            local=dot(row,difference(p,pivot))
            floor=min(floor,local+min(a*x+b*y+d*z for a,b,d in points))
        limit=.41-.23*weight-.23*rest-floor
        x,y,z=pivot
        if iron and mode=='m9':
            x,y,z=(s*21.58,limit,-18.21+.71*s)
        if weight:
            # BrambleGiantFight projects the crack one block beyond the
            # half-width. A lodged fist remains another 0.2 farther on.
            depth=1.425+(1.2 if mode=='m9' else 1)
            distance=-depth*16/(1.64 if iron else 1.5)
            target=(s*(11.1 if iron else 8.41),limit,distance+(3.7648 if iron else -.641))
            x,y,z=add(scale((x,y,z),1-weight),scale(target,weight))
        if rest:
            phase=2*pi*(t+(0 if s<0 else .5))
            high=max(0,sin(phase))**2 if mode=='walk' else 0
            z0=-18.21+(5.77*cos(phase) if mode=='walk' else .71*s)
            palm=(s*21.58,limit+high*5.66,z0)
            x,y,z=add(scale((x,y,z),1-rest),scale(palm,rest))
        target=(x,max(limit,y),z)
        r,_=frame(shoulder.data['parent'])
        base=locate(shoulder)
        guide=difference(locate(elbow),base)
        if rest:guide=add(scale(guide,1-rest),scale((15*s,-3.4,8),rest))
        if weight:guide=add(scale(guide,1-weight),scale((16*s,-5,8),weight))
        palms[t]=solve(arms,base,r,target,guide,orient,upper,lower)
    for group,poses in ((legs,soles),(arms,palms)):
        for j in group:c.tracks.pop(j.name,None)
        c.move(group[0],{t:values[0] for t,values in poses.items()})
        for i,j in enumerate(group):
            c.rot(j,{t:values[1+i] for t,values in poses.items()})
