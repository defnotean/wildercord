"""Actual hand positions, coordinated tools and weight transfer for traders.

An arm target is in the actor's torso frame, followed by the tool's
pitch, yaw, roll. On turns the hand keeps its purchase. In a walk the
stance foot travels under the hip while the swinging knee leads.
"""
from math import sqrt, pi, cos, sin, atan2, degrees, asin, radians
from rig_art import add, SIDES, ZERO
from folk_motion import matrix, product


def dot(u,v):return sum(a*b for a,b in zip(u,v))


def mul(v,k):return tuple(a*k for a in v)


def delta(a,b):return tuple(x-y for x,y in zip(a,b))


def normal(v):return mul(v,1/sqrt(dot(v,v)))


def angles(m):
    return tuple(map(degrees,(atan2(m[2][1],m[2][2]),asin(min(1,max(-1,-m[2][0]))),
                              atan2(m[1][0],m[0][0]))))


def relative(a,b):
    return angles(product(tuple(zip(*a)),b))


def down(direction):
    # Shortest arc from the downward axis, with no additional roll.
    x,y,z=normal(direction)
    k=1/(1-y)
    return ((1-x*x*k,-x,-x*z*k),(x,-y,z),(-x*z*k,-z,1-z*z*k))


def reach(start,end,upper,lower,pole):
    diff=delta(end,start)
    n=normal(diff)
    d=max(abs(upper-lower)+.001,min(sqrt(dot(diff,diff)),upper+lower-.002))
    side=normal(delta(pole,mul(n,dot(n,pole))))
    h=(upper*upper-lower*lower+d*d)/(2*d)
    offset=mul(side,sqrt(max(0,upper*upper-h*h)))
    a=down(add(mul(n,h),offset))
    b=down(delta(mul(n,d-h),offset))
    return a,b


def arm(p,s,target):
    pole=(s*.53,-1,.46)
    if len(target)>6:pole=target[6:9]
    a,b=reach(p.arms[s].point,target[:3],22.14-p.elbow,p.elbow-p.wrist,pole)
    return angles(a),relative(a,b),relative(b,matrix(target[3:6]))


def stride(p,s,t,length):
    phase=2*pi*t
    lift=max(0,s*sin(phase))
    z=p.lead*s+s*length*cos(phase)
    return (s*p.stance+p.weight*(1-min(1,length*.28)),p.heel+length*.519*lift,z)


def legs(p,clip,walking,speed):
    # A stance sole lies flat. Give the opposite heel clearance on a
    # stride without ever asking either knee to extend past its length.
    length=speed if walking else 0
    steps=[k/24 for k in range(25)] if walking else [0]
    root={}
    for t in steps:
        h=[]
        for s,_ in SIDES:
            x,y,z=stride(p,s,t,length)
            h.append(sqrt((12.59-p.heel)**2-(x-p.hips*s)**2-z*z)+y-12.59)
        shift=.294*sin(2*pi*t) if walking else 0
        root[t]=(shift,min(h)-(.331 if walking else .049),0)
    clip.move('root',root)
    for s,side in SIDES:
        tracks={name+'_'+side:{} for name in ('leg','shin','foot')}
        for t in steps:
            hip=add(p.legs[s].point,root[t])
            ankle=stride(p,s,t,length)
            a,b=reach(hip,ankle,5.68,6.91-p.heel,(s*.222,0,-1))
            lift=max(0,s*sin(2*pi*t))
            foot=matrix((-9.1*lift*cos(2*pi*t),-s*p.turn,0))
            for k,v in zip(tracks,(angles(a),relative(a,b),relative(b,foot))):
                tracks[k][t]=v
        for k,track in tracks.items():clip.rot(k,track)


def tween(keys,t):
    prev=0
    for end in sorted(keys):
        if end==t:return keys[end]
        if end>t:
            f=(t-prev)/(end-prev)
            return tuple(x+(y-x)*f for x,y in zip(keys[prev],keys[end]))
        prev=end
    return keys[prev]


def loop(base,changes):
    return {0:base,1:base,**(changes or {})}


def moving(p,a,s,base,beats,phase,swing,breath):
    # Sample between the authored contacts as well. Rapid elbow turns
    # need an intermediate wrist correction to keep a cup horizontal.
    keys=loop(base,beats)
    # Include the default elbow direction between explicit overrides.
    # Otherwise the shorter tuple drops the pole and the elbow snaps on
    # the first and last samples of an action.
    if any(len(v)>6 for v in keys.values()):
        keys={t:v if len(v)>6 else (*v,s*.53,-1,.46) for t,v in keys.items()}
    samples=sorted(set(keys)|{j/12 for j in range(13)})
    if beats:
        samples+= [(u+v)*.5 for u,v in zip(sorted(keys),sorted(keys)[1:])]
    tracks={j.name:{} for j in (p.arms[s],p.fore[s],p.grip[s])}
    for time in sorted(set(samples)):
        v=tween(keys,time)
        if not beats:
            wave=sin(2*pi*(time+phase+s*.029))
            v=add(v[:6],(.089*wave,.242*breath*wave,.149*wave-s*swing*cos(2*pi*time),
                         1.183*wave,1.383*breath*wave,.673*wave))+tuple(v[6:])
        upper,fore,hand=arm(p,s,v)
        for k,r in zip(tracks,(upper,fore,hand)):
            tracks[k][time]=r
    for name,keys in tracks.items():a.rot(name,keys)


def pooling(a,k):
    # A floor-length garment yields at the waist as the wearer bows.
    # Keep the vertical fold, allow a delayed turn about the vertical
    # axis, and preserve its clearance when the walking pelvis dips.
    def data(j,path):
        return {float(t):v for t,v in a.tracks[j][path].items()}
    torso=data('body','rotation')
    hem=data(k,'rotation')
    shift=data('root','position')
    del a.tracks[k]
    r={}
    v={}
    for time in sorted(set(torso)|set(hem)|set(shift)):
        x,y,z=tween(torso,time)
        i,j,l=tween(hem,time)
        r[time/a.seconds]=relative(matrix((x,y,z)),matrix((i*.11,y+j*.67,l*.098)))
        v[time/a.seconds]=(0,-tween(shift,time)[1]*.719,0)
    a.rot(k,r)
    a.move(k,v)


def perform(p,duration,right,left,*,body=(0,7,0),look=(3,5,0),speed=2.9,pace=1.13,
            phase=.19,breath=4.74,r=None,l=None,lean=None,watch=None,
            greeting=None,talking=None,walking=None,free=0,heavy=(),blink=True):
    """Fit the same profession to idle, walking, a greeting, speaking
    and work. Occupied hands never leave the tool for a generic wave.
    """
    p.seat()
    h=phase+.117*p.v
    for action,seconds in [('idle',breath+p.v*.171),('walk',pace),('greet',1.55),
                           ('talk',2.35),('work',duration)]:
        a=p.rig.clip(action,seconds,action!='greet')
        iswalk=action=='walk'
        legs(p,a,iswalk,speed)
        changes={1:None,-1:None}
        bend=turn=None
        if iswalk and walking:changes.update(walking)
        if action=='work':
            changes={1:r,-1:l}
            bend,turn=lean,watch
        if action=='greet':
            bend={.17:add(body,(-3,-3,0)),.43:add(body,(-9,2,2)),.69:add(body,(-5,1,1))}
            turn={.16:(6,-2,3),.37:(-8,-2,-3),.53:(-3,2,-4),.77:(7,-1,2)}
            if greeting:changes.update(greeting)
        if action=='talk':
            bend={.29:add(body,(-2,4,-2)),.52:body,.76:add(body,(-1,-3,1))}
            turn={.11:(-3,2,-1),.33:(4,-3,5),.53:(-5,-4,2),.72:(1,1,-1),.83:(3,2,-4)}
            if talking:changes.update(talking)
            a.move('mouth',{0:ZERO,.09:(0,-.156,-.036),.15:ZERO,.24:(0,-.278,-.073),
                            .31:(0,-.139,-.047),.42:(0,-.224,-.065),.5:ZERO,.62:ZERO,
                            .71:(0,-.213,-.053),.78:(0,-.082,-.011),.91:(0,-.267,-.058),1:ZERO})
        for s,rest in ((1,right),(-1,left)):
            reach=speed*(.731 if s==free else .114) if iswalk else 0
            moving(p,a,s,rest,changes[s],h,reach,.516 if s in heavy else 1)
        if bend:a.rot('body',loop(body,bend))
        else:
            a.sway('body',(1.581,5.13,2.33) if iswalk else (.72,1.413,.733),
                   .36 if iswalk else h,add(body,(-3,0,0)) if iswalk else body)
        if turn:a.rot('head',loop(look,turn))
        else:
            a.sway('head',(-1.221,-3.712,-1.158) if iswalk else (1.781,3.711,1.623),
                   .53 if iswalk else h+.106,look)
        if blink:
            t=.613+.173*h
            span=min(.049/seconds,.052)
            shut=(0,-1.264,-1.261)
            a.move('blink',{0:ZERO,t-1.37*span:ZERO,t:shut,t+span:shut,t+2.646*span:ZERO,1:ZERO})
        a.sway('pack',(2.216,1.94,1.51) if iswalk else (.738,.57,.66),h+.067)
        a.sway('cape',(5.372,2.81,2.24) if iswalk else (1.628,1.462,.997),
               h+.22,(-7,0,0) if iswalk else (-1.47,0,0))
        a.sway('hem',(3.08,5.17,1.68) if iswalk else (1.073,1.142,.419),h+.31,
               (-2.71,0,0) if iswalk else (0,0,0))
        for k in getattr(p,'pool',()):pooling(a,k)
        for k,amp,offset in p.motion:
            a.sway(k,mul(amp,1.43 if iswalk else 1),h+offset)
    return a
