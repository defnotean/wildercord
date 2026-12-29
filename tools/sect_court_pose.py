"""Block a gesture by its actual marks in the courtyard.
All wrist targets are expressed in the standing figure's space. The
forearm and clavicle arrive there together. The relative orientation
of a tool can then be solved without compensating the clip by eye.
"""
from math import atan2, degrees, hypot, sqrt
from folk_motion import matrix, product, blink
from sect_anatomy import (angles, transpose, SHOULDER, TOP, ELBOW, PALM,
                          HINGE, set_pose, stand)


def length(p):return sqrt(sum(k*k for k in p))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def plus(a,b):return tuple(x+y for x,y in zip(a,b))
def scale(v,x):return tuple(x*n for n in v)
def mul(m,v):return tuple(sum(a*b for a,b in zip(row,v)) for row in m)
def local(parent,child):return angles(product(transpose(parent),child))


def lower(direction,rest):
    x,y,z=direction
    plunge=atan2(-z,hypot(x,y))-atan2(rest[1],rest[0])
    return matrix((degrees(plunge),0,degrees(atan2(x,-y))))


def place(spine,s,target,hint):
    """Bend toward the indicated pole while maintaining both bone lengths."""
    socket=plus((0,HINGE,0),mul(spine,(s*SHOULDER,TOP-HINGE,.12)))
    first=(TOP-ELBOW,.12)
    second=(ELBOW-PALM,.24)
    p=sub(target,socket)
    distance=length(p)
    if not .31<distance<length(first)+length(second):
        raise ValueError(('Unreachable mark',target,distance))
    axis=scale(p,1/distance)
    along=(distance**2+length(first)**2-length(second)**2)/(2*distance)
    normal=sub(hint,scale(axis,sum(a*b for a,b in zip(hint,axis))))
    joint=plus(scale(axis,along),scale(normal,sqrt(max(0,length(first)**2-along**2))/length(normal)))
    return lower(joint,first),lower(sub(p,joint),second)


def ease(p,i):
    name='animation.'+p.role+'.at_ease'
    if name in p.rig.clips:return p.rig.clips[name]
    a=p.rig.clip('at_ease',4.267+.29*(i%7),True)
    blink(a,.564+i*.011)
    for name,amp,phase in p.motion:
        if name not in a.tracks:a.sway(name,amp,phase)
    return a


def carry(a,side,spine,target,hint,tool,palm=None,breath=.66):
    tag='right' if side>0 else 'left'
    upper,fore=place(spine,side,target,hint)
    set_pose(a,'arm_'+tag,local(spine,upper),(.84*breath,.92*breath,.54*breath),.24+side*.12)
    set_pose(a,'fore_'+tag,local(upper,fore),(-1.36*breath,.36*breath,.48*breath),.18+side*.12)
    set_pose(a,'grip_'+tag,local(fore,matrix(tool)))
    set_pose(a,'hand_'+tag,local(fore,matrix(palm or tool)))
    return upper,fore


def wide_guard(a):
    """Set the rear heel before bending into the forward knee.

    Solve the ankles to the same height despite the different knee
    bends and outward angles of the feet. The weight stays forward.
    """
    from math import acos, cos, radians
    from sect_anatomy import HIGH, BOOT, KNEE
    reach=8.492
    a.tracks.pop('root',None)
    a.move('root',{0:(0,BOOT+reach-HIGH,0)})
    for side,s,thigh,bearing,toe in (('right',1,55.25,-11.7,-54.7),('left',-1,60.4,-17.3,28.25)):
        shin=degrees(acos((reach-(HIGH-KNEE)*cos(radians(thigh)))/(KNEE-BOOT)))
        turn=matrix((0,bearing,0))
        upper=product(turn,matrix((0,0,s*thigh)))
        lower=product(turn,matrix((0,0,s*shin)))
        set_pose(a,'leg_'+side,angles(upper))
        set_pose(a,'shin_'+side,local(upper,lower))
        set_pose(a,'foot_'+side,local(lower,matrix((0,toe,0))))


def ready(p,i):
    a=ease(p,i)
    if i==12:
        body=(-8,14,1.33)
        gaze=(-4,21,-3.43)
        wide_guard(a)
        carry(a,1,matrix(body),(9.614,24.873,-7.213),(.839,.217,.611),(.33,-7.6,125),breath=.42)
        carry(a,-1,matrix(body),(-9.532,19.652,-4.442),(-1,.391,.749),(9,-2,-97),breath=.79)
        set_pose(a,'white_knot',(16,-4,45),(3,2.426,3.541),.423)
        set_pose(a,'blade_knot',(0,0,-125.6),(3,.51,3.131),.381)
        set_pose(a,'hem',(16,-2,5),(1.71,2.24,1.34),.317)
    else:
        body=(5.7,21,2.4)
        gaze=(7.25,22,-6.2)
        stand(a,7,12,4)
        right,_=carry(a,1,matrix(body),(6.117,16.273,-6.126),(.918,-.233,.81),(-1.62,-8,123.76),breath=.39)
        left,fore=carry(a,-1,matrix(body),(-8.622,25.712,-3.421),(-.493,-1,.031),(4,3,-156),(-4,-7,141),.36)
        set_pose(a,'linen_cuff_l',local(fore,matrix((-6,3,-6))),(1.663,1.98,1.376),.218)
        for s,upper,rot in ((1,right,(-11,-11,10)),(-1,left,(-6,12,13))):
            set_pose(a,'hanging_'+str(s),local(upper,matrix(rot)),(2,1.93,1.72),.163*s)
        set_pose(a,'hem',(-4,-8,-3),(.52,1.81,.33),.274)
    set_pose(a,'body',body,(.793,1.137,.467),.13)
    set_pose(a,'head',gaze,(-1.087,2.013,.824),.27)
    set_pose(a,'cape',(-14,-7,-3),(4.78,3.13,1.92),.35)


def sample(clip,name,t,channel='rotation'):
    keys=clip.tracks.get(name,{}).get(channel,{})
    if not keys:return (0.,0.,0.)
    previous=None
    for mark,v in keys.items():
        now=float(mark)
        if now>=t:
            if previous is None:return v
            progress=(t-previous[0])/(now-previous[0])
            return tuple(x+(y-x)*progress for x,y in zip(previous[1],v))
        previous=(now,v)
    return previous[1]


def settle(p,i):
    """Keep the open edges of the sleeves hanging even at the top
    of a cut. Re-express gravity in the moving arm's space. The cloth
    trails the shoulder and settles behind it on the recovery."""
    from math import pi, sin
    if i in (14,15,20):
        from sect_court_houses import clothe
        clothe(p,i)
    for key,a in p.rig.clips.items():
        name=key.rsplit('.',1)[1]
        if i in (19,20) and name=='walk':
            from sect_court_patinas import clear_straw
            clear_straw(a)
        if i in (12,13):
            from sect_court_silk import motion
            motion(a,name,i)
        if i in (17,18) and name in ('walk','amble'):
            from sect_court_heirlooms import gather
            gather(a,i)
        if i==17:
            from sect_court_heirlooms import waves
            waves(a,name)
        if i==18:
            from sect_court_heirlooms import pages
            pages(a,name)
        if i==13:
            from sect_court_silk import pleats
            pleats(a,name)
        if name in ('sleep','at_ease') or name=='idle' and i==17:continue
        hanging=(('hanging_1',1,False),('hanging_-1',-1,False),
                 ('linen_cuff',-1,True),('linen_cuff_l',-1,True),('linen_cuff_r',1,True))
        layers=[row for row in hanging if row[0] in p.rig.joints]
        seated=name in ('doze','vigil')
        train=i==17 and not seated
        if not layers and not train:continue
        times={0.,a.seconds}
        for joint in ('body','arm_right','fore_right','arm_left','fore_left','hem','root'):
            for channel in a.tracks.get(joint,{}).values():
                times.update(float(t) for t in channel)
        poses={part:{} for part,s,fore in layers}
        if train:poses['hem']={}
        for t in sorted(times):
            u=max(0,min(1,t/a.seconds))
            roll,yaw,bank=sample(a,'body',t)
            parent=matrix((roll,yaw,bank))
            # A small visible delay costs no per-frame solver at runtime.
            previous=sample(a,'body',(t-.14)%a.seconds)
            lag=min(13,max(-13,(previous[1]-yaw)*.29))
            bend=sin(2*pi*u)
            if train:
                turn=sample(a,'hem',t)[1]
                out=matrix((-.65+1.2*bend,turn*.51+yaw*.51+lag,bank*.032))
                poses['hem'][u]=local(parent,out)
            for part,s,fore in layers:
                suffix='right' if s>0 else 'left'
                upper=product(parent,matrix(sample(a,'arm_'+suffix,t)))
                anchor=product(upper,matrix(sample(a,'fore_'+suffix,t))) if fore else upper
                free=sin(2*pi*(u-.21*s))
                pull=-49 if seated else -6+2.1*free
                flare=s*(9+14*int(seated)) if fore else 2*s
                out=matrix((pull if not fore else pull*.83,
                            -s*7+yaw*.43+lag+free*2,flare+1.6*bend))
                poses[part][u]=local(anchor,out)
        for node,keys in poses.items():
            a.tracks.setdefault(node,{}).pop('rotation',None)
            a.rot(node,keys)
