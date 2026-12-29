"""Two hand contacts and grounded footwork for the road trades.

All solves run before export. The moving shapes, object and hands sample
the same tracks, with no per-frame search or per-person runtime solver.
"""
from math import sin,cos,pi,atan2,acos,sqrt,hypot,degrees
from rig_art import SIDES,add
from sect_anatomy import stand,angles,transpose
from folk_motion import Motion,hold,matrix,product,say
from folk_street_motion import reach,shift,mix,interpolate,continuous,apply
from folk_road_cut import (NETWEAVER,BOATWRIGHT,TUTOR,DELVER,FACTOR,RUNESMITH,
    COURIER,PAPERMAKER,BEEKEEPER,SHEPHERD,HERBALIST,LIGHTKEEPER,ASSAYER,SURVEYOR,LOOKOUT)
from folk_road_work import REST,CLOCK,WORK,SUPPORT,BODY,HEAD


def gait(a,f):
    # The stance foot rolls straight past the hips. The other folds and
    # swings through with a lifted toe. Drop the hips by the loss of
    # vertical reach at both heel strikes, leaving the soles on the plane.
    j=f.job
    run=j==COURIER
    step=CLOCK[j][-1]
    lift=3.584 if run else 1.678 if j in (DELVER,SHEPHERD,SURVEYOR) else 1.164
    spread=REST[j][2][0]*.109
    high,low=7.35,5.73
    c=high+low
    root={}
    for s,k in SIDES:
        legs={}
        shins={}
        feet={}
        for i in range(25):
            t=i/24
            u=2*pi*t+(pi if s<0 else 0)
            lift_at=max(0,-sin(u))
            z=-step*cos(u)
            up=sqrt(c*c-z*z-spread*spread)-.167
            root[t]=(.276*sin(2*pi*t),up-c,0)
            y=up-lift*lift_at**1.16
            d=hypot(z,y,spread)
            knee=-degrees(acos((d*d-high*high-low*low)/(2*high*low)))
            thigh=degrees(acos((high*high+d*d-low*low)/(2*high*d))+atan2(-z,hypot(y,spread)))
            hip=degrees(atan2(spread*s,y))
            legs[t]=(thigh,0,hip)
            shins[t]=(knee,0,0)
            sole=matrix(((16 if run else 9)*lift_at*cos(u),-s*10,0))
            feet[t]=angles(product(transpose(matrix((thigh+knee,0,hip))),sole))
        for key,track in (('leg_',legs),('shin_',shins),('foot_',feet)):
            continuous(a,key+k,track)
    a.tracks.pop('root',None)
    a.move('root',root)
    if j==HERBALIST:
        a.move('hem',{t:(0,.39-v[1]*.693,0) for t,v in root.items()})


def sub(a,b):return tuple(x-y for x,y in zip(a,b))


def carry(a,f,t,action):
    j=f.job
    origin,_,_,work=SUPPORT[j]
    path=work if action=='work' else ()
    pose=interpolate(t,[(0,*origin),*path,(1,*origin)])
    x,y,z,rx,ry,rz=pose
    u=t*2*pi
    if action=='walk':
        x+=.248*cos(u)
        y+=.273*sin(2*u)
        rz+=2.716*sin(u)
    elif action in ('talk','greet') and j==PAPERMAKER:
        x-=.417*(1-cos(u))
        y-=1.846*(1-cos(u))
        rx+=6.431*(1-cos(u))
    else:
        y+=.133*sin(u)
        rx+=.732*cos(u)
        rz+=1.122*sin(u)
    # Project the object, never the individual wrist. Each ball is the
    # arm's actual reach about one shoulder, offset by its grip on the
    # panel. Both sockets stay attached even at a low point or full lift.
    attitude=rx,ry,rz
    center=x,y,z
    bounds=[]
    for s,_ in SIDES:
        grip=apply(matrix(attitude),SUPPORT[j][1 if s>0 else 2])
        bounds.append(sub((s*f.shoulder,23.44,.12),grip))
    for _ in range(12):
        fit=True
        for v in bounds:
            dist=hypot(*sub(center,v))
            if dist>9.79:
                fit=False
                center=mix(v,center,9.78/dist)
        if fit:break
    assert max(hypot(*sub(center,v)) for v in bounds)<9.8,(j,action,t)
    return center,attitude


def touch(a,j,t,palm,tool,action):
    # Height of the planted paddle or crook in the world. Its shaft may
    # sway but its brass foot may not pass through the floor during a bow.
    length,allowance=(18.697,.103) if j==BOATWRIGHT else (17.549,.211)
    if action=='walk':
        allowance+=1.137+.479*sin(t*2*pi)
    torso=matrix(shift(a,'body',t))
    floor=apply(matrix(tool),(0,-length,-1.009))
    x,y,z=palm
    rise=shift(a,'root',t,'position')[1]
    y=14.18+(allowance-rise-14.18-floor[1]-torso[1][0]*x-torso[1][2]*z)/torso[1][1]
    return (x,y,z),angles(product(transpose(torso),matrix(tool)))


def pestle(t,action,bowl,attitude):
    # The hand carrying the bowl is the reference for the grinding arm.
    # The lowest tip stays inside its concave lip while the wrist circles.
    position=apply(matrix(attitude),(0,1.913,-1.396))
    u=2*pi*t
    thrust=.44
    radius=.446
    if action=='work':
        thrust=.211+.696*(1+cos(u*3))
        radius=.874
    spin=u*(3 if action=='work' else 1)
    rot=(9*sin(spin)+2,-9,24+7*cos(spin))
    goal=add(add(bowl,position),(radius*cos(spin),thrust,radius*sin(spin)))
    return sub(goal,apply(matrix(rot),(0,-3.917,-1.05))),rot


def sight(a,t,palm,tool):
    # Make the near end of the brass telescope meet the eye. Use the
    # head's current frame rather than presuming a level instrument.
    amount=max(0,min(1,(t-.178)/.099,(.757-t)/.124))
    y=matrix(shift(a,'head',t))
    lens=add((0,25.19,0),apply(y,(-1.49,3.23,-4.316)))
    grip=sub(lens,apply(y,(0,.833,2.493)))
    return mix(palm,grip,amount),mix(tool,angles(y),amount)


def regulate(f,s,palm):
    # During a greeting the axis of a planted prop may move closer when a
    # knee straightens. Preserve the correct height and the elbow bend.
    x,y,z=palm
    dx=x-s*f.shoulder
    dy=y-23.44
    dz=z-.12
    if hypot(dx,dy,dz)>9.849:
        assert abs(dy)<9.849,(f.job,s,palm)
        r=sqrt(9.849**2-dy*dy)/hypot(dx,dz)
        palm=(s*f.shoulder+r*dx,y,.12+r*dz)
    return palm


def lace(s,palm,tool):
    # Elbow of a flexible tether. Bend towards the outside of the jacket
    # rather than pulling it through the chest when the handles come close.
    anchor=2.743*s,24.221,-2.743
    knot=add(palm,apply(matrix(tool),(.19*s,1.694,-.797)))
    axis=sub(knot,anchor)
    d=hypot(*axis)
    length=4.196
    assert d<2*length,d
    v=tuple(u/d for u in axis)
    outward=(s*.39,-1,.243)
    dot=sum(x*y for x,y in zip(v,outward))
    turn=tuple(y-dot*x for x,y in zip(v,outward))
    radius=sqrt(length**2-d*d*.25)
    bend=add(mix(anchor,knot,.5),tuple(u*radius/hypot(*turn) for u in turn))
    def point(vec):
        x,y,z=vec
        return degrees(atan2(-z,hypot(x,y))),0,degrees(atan2(x,-y))
    upper=point(sub(bend,anchor))
    lower=point(sub(knot,bend))
    return upper,angles(product(transpose(matrix(upper)),matrix(lower)))


def paths(a,f,action):
    j=f.job
    work=action=='work'
    walk=action=='walk'
    paths={}
    times={k/(24 if walk else 16) for k in range(25 if walk else 17)}
    if j==HERBALIST and work:times.update(k/36 for k in range(37))
    if j in (*SUPPORT,LOOKOUT,SURVEYOR) and work:
        # The paper's corner and clapper tethers trace tight arcs between
        # the beats. Sample those gestures more finely at bake time.
        n=176 if j==LOOKOUT else 112 if j in SUPPORT else 80
        times.update(k/n for k in range(n+1))
    if j==PAPERMAKER and action in ('talk','greet'):
        times.update(k/48 for k in range(49))
    for key in ('body','head','root'):
        for track in a.tracks.get(key,{}).values():
            times.update(min(1,float(t)/a.seconds) for t in track)
    for s,k in SIDES:
        origin=REST[j][3 if s>0 else 4][:-1]
        frames=WORK.get((j,s),()) if work else ()
        paths[s]=[(0,*origin),*frames,(1,*origin)]
        times.update(q[0] for q in frames)
    if j in SUPPORT and work:times.update(k[0] for k in SUPPORT[j][-1])
    times=sorted(times)
    props={}
    if j in SUPPORT:
        obj='grip_net' if j==NETWEAVER else 'grip_screen'
        props={t:carry(a,f,t,action) for t in times}
        continuous(a,obj,{t:r for t,(_,r) in props.items()})
        a.move(obj,{t:sub(v,SUPPORT[j][0][:3]) for t,(v,_) in props.items()})
    bowls={}
    pendant={}
    for s,side in reversed(SIDES):
        curves=[{},{},{}]
        laces=[{},{}]
        pole=REST[j][3 if s>0 else 4][-1]
        for t in times:
            u=2*pi*t
            sample=interpolate(t,paths[s])
            palm,tool=sample[:3],sample[3:]
            if props:
                center,tool=props[t]
                contact=SUPPORT[j][1 if s>0 else 2]
                palm=add(center,apply(matrix(tool),contact))
            elif j==HERBALIST and s<0:
                palm,tool=pestle(t,action,*bowls[t])
            else:
                movement=.223 if work else .14
                palm=add(palm,(0,movement*sin(u+s*.4),.087*cos(u)))
                if walk:
                    if j==COURIER:
                        palm=add(palm,(.351*s*cos(u),.752*s*sin(u),2.061*s*cos(u)))
                    else:
                        palm=add(palm,(.241*sin(u),.242*sin(2*u),.648*s*cos(u)))
                elif action=='talk':
                    palm=add(palm,(.18*cos(u),.34*(1-cos(u)),.309*sin(u)))
                if (j,s) in ((BOATWRIGHT,-1),(SHEPHERD,1)):
                    palm,tool=touch(a,j,t,palm,tool,action)
                if (j,s) in ((LIGHTKEEPER,1),(FACTOR,-1)):
                    tool=angles(product(transpose(matrix(shift(a,'body',t))),matrix(tool)))
                if j==SURVEYOR and s<0 and work:
                    palm,tool=sight(a,t,palm,tool)
            if j==TUTOR and s>0:
                torso=matrix(shift(a,'body',t))
                world=product(torso,matrix(tool))
                tip=apply(world,(0,-17.18,-.806))
                x,y,z=palm
                floor=14.18+apply(torso,(x,y-14.18,z))[1]+tip[1]+shift(a,'root',t,'position')[1]
                lift=max(0,(.781 if walk else .364)-floor)
                palm=(x,y+lift/torso[1][1],z)
                twist=sin(u)*5.2
                if work:twist+=interpolate(t,[(0,0),(.517,0),(.618,49),(.741,-19),(.84,9),(1,0)])[0]
                pendant[t]=angles(product(transpose(world),matrix((7+twist,4,-16+5*sin(u)))))
            palm=regulate(f,s,palm)
            if j==HERBALIST and s>0:bowls[t]=palm,tool
            if j==LOOKOUT:laces[0][t],laces[1][t]=lace(s,palm,tool)
            for out,rotation in zip(curves,reach(f,s,(palm,pole,tool))):
                out[t]=rotation
        # Move the wrist and its articulated cargo as one. Retaining a
        # second grip rotation here would double the turn of the tool.
        a.tracks.pop('grip_'+side,None)
        for channel,frames in zip(('arm_','fore_','hand_'),curves):
            continuous(a,channel+side,frames)


        if j==LOOKOUT:
            for part,frames in zip(('grip_lace_','thread_'),laces):
                continuous(a,part+side,frames)
    if pendant:continuous(a,'silk_knot',pendant)


def independent(a,j):
    if j==FACTOR:
        a.rot('balance',{0:(0,0,0),.24:(0,0,11),.38:(0,0,-14),
                         .51:(0,0,9),.61:(0,0,-4),.7:(0,0,1),1:(0,0,0)})
        for name in ('pan_1','pan_3'):
            a.rot(name,{0:(0,0,0),.24:(6,0,-17),.38:(-6,0,16),
                        .52:(4,0,-6),.71:(2,0,-1),1:(0,0,0)})
    if j==RUNESMITH:
        a.rot('lit_glyph',{0:(0,0,0),.28:(0,83,3),.54:(0,171,1),.65:(0,315,2),1:(0,360,0)})
        a.move('lit_glyph',{0:(0,0,0),.43:(0,1,0),.54:(0,-1,0),.71:(0,4.5,0),1:(0,0,0)})
    if j==BEEKEEPER:
        a.rot('bellows',{0:(0,0,0),.35:(0,0,-3),.443:(0,0,12),.51:(0,0,-3),
                         .57:(0,0,13),.64:(0,0,-2),1:(0,0,0)})
    if j==LIGHTKEEPER:
        a.rot('storm_lantern',{0:(0,0,0),.19:(8,4,12),.37:(-6,4,2),.73:(11,-9,-7),
                               .85:(-7,0,6),1:(0,0,0)})
    if j==ASSAYER:
        a.rot('lit_vein',{0:(0,0,0),.31:(0,4,-12),.46:(0,128,10),.88:(0,239,2),1:(0,360,0)})
    if j in (COURIER,SHEPHERD):say(a)


def rest(p,f):
    j=f.job
    a=p.rig.clip('sleep',5.08+.15*j,True)
    tip=1 if j%2 else -1
    a.rot('root',{0:(90,180,0)})
    a.move('root',{0:(0,2.377,25.994)})
    a.move('blink',{0:(0,-1.3,-1.13)})
    a.sway('body',(.91,1.54,0),0,(0,tip*(8+3*(j%4)),0))
    a.sway('head',(1,3.6,2),.14,(2,tip*17,-3))
    for s,k in SIDES:
        a.rot('arm_'+k,{0:(11+3*(j%4),35*s,5*s)})
        a.rot('fore_'+k,{0:(31+6*(s==tip),16*s,0)})
        a.rot('hand_'+k,{0:(13,8*s,0)})
        a.rot('leg_'+k,{0:(s*tip*4,2*s,2*s)})
        a.rot('shin_'+k,{0:(-6,0,0)})


def perform(p,f):
    j=f.job
    torso,head,stance=REST[j][:3]
    duration,pace,breath,greet,step=CLOCK[j]
    m=Motion(p,hold(),hold(),torso=torso,look=head,greet=greet,free=0,
             pace=pace,step=step*4.88,phase=(.127*j+.126)%.93,breath=breath)
    a=m.work(duration)
    m.turn(a,'body',BODY[j])
    m.turn(a,'head',HEAD[j])
    independent(a,j)
    m.soften(a)
    for key,clip in p.rig.clips.items():
        name=key.split('.')[-1]
        if name=='walk':gait(clip,f)
        else:stand(clip,*stance)
        paths(clip,f,name)
    rest(p,f)
