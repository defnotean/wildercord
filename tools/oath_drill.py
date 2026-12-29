"""Oathbound footwork, blade arcs and two-bone arm solves.

Sample hand FIRST. Keep every piece of armour (including both hands of
the falcon) attached to its grip, then work back to elbows and shoulders.
No resource is resampled from a rendered pose.
"""
from math import atan2, asin, degrees, radians, cos, sin, pi, sqrt, dist
from rig_art import ZERO, SIDES, add, offset


def sub(a,b):
    return tuple(x-y for x,y in zip(a,b))


def scale(v,k):
    return tuple(a*k for a in v)


def dot(a,b):
    return sum(x*y for x,y in zip(a,b))


def unit(v):
    return scale(v,1/max(1e-9,sqrt(dot(v,v))))


def lerp(a,b,k):
    return add(a,scale(sub(b,a),k))


def turn(x,y,z,pitch,yaw,roll):
    a,b,c=map(radians,(pitch,yaw,roll))
    y,z=y*cos(a)-z*sin(a),z*cos(a)+y*sin(a)
    x,z=x*cos(b)+z*sin(b),z*cos(b)-x*sin(b)
    return x*cos(c)-y*sin(c),y*cos(c)+x*sin(c),z


def grip_rotation(heading,elevation,roll):
    # Author with compass angle, elevation and cut plane. Convert
    # Ry*Rx*Rz to Bedrock's Rz*Ry*Rx. The blade extends along -Z.
    a,b,c=map(radians,(heading,elevation,roll))
    p,q,t=cos(a),cos(b),cos(c)
    u,v,w=sin(a),sin(b),sin(c)
    m00=p*t+u*v*w
    m10=q*w
    m20=p*v*w-u*t
    m21=p*v*t+u*w
    m22=p*q
    if abs(m20)>.99999999:
        return degrees(atan2(v,q*t)),degrees(asin(min(1,max(-1,-m20)))),0
    return tuple(map(degrees,(atan2(m21,m22),asin(-m20),atan2(m10,m00))))


def along(p,q):
    x,y,z=sub(q,p)
    return degrees(atan2(-z,sqrt(x*x+y*y))),0,degrees(atan2(x,-y))


def reach(shoulder,wrist,bend,length):
    axis=unit(sub(wrist,shoulder))
    hinge=unit(sub(bend,scale(axis,dot(bend,axis))))
    height=sqrt(max(.04,length*length-dist(shoulder,wrist)**2*.25))
    return add(lerp(shoulder,wrist,.5),scale(hinge,height))


# Palm, off hand, torso inclination / yaw / bank, hips, step and billow.
# Yaw increases towards the shield. All distances are authored in pixels.
REST={
 'bastion': ((16,18,-7,-37,-35,-6),(-13.3,16.93,-9.3,19,-1,-4),(-3,-8,1),(0,0,0),0,0),
 'champion':((15.33,31.91,4.13,95.46,1.98,-2),(-11.1,15.53,-4.17,12,-56,66),(2,13,3),(0,0,0),0,0),
 'falcon':((11.7,14.38,-9.54,74,2.15,0),ZERO+ZERO,(-16,-31,-5),(0,0,0),0,0),
 'marshal':((11.3,20.64,-6.66,-58,-25.4,-5),(-10.01,18.36,-10.2,11,3,2),(3,-6,-2),(0,0,0),0,0)
}
REACH={'captain':(7.38,22.16,7.62),'bastion':(10.18,27.78,9.83),'champion':(6.28,27.24,8.32),
       'falcon':(6.35,23.54,9.4),'marshal':(7.23,27.4,8.34)}


def between(a,b,k):
    return tuple(lerp(x,y,k) if isinstance(x,tuple) else x+(y-x)*k for x,y in zip(a,b))


def shift(a,hand=ZERO+ZERO,off=ZERO+ZERO,lean=ZERO,hips=ZERO,step=0,cloth=0):
    p,q,b,h,x,f=a
    return add(p,hand),add(q,off),add(b,lean),add(h,hips),x+step,f+cloth


def solve(r,kind,pose,flutter=0,walk=False,unarmed=False):
    p,q,lean,hips,x,f=pose
    spread,y,length=REACH[kind]
    pivot=r.joints['breast'].point
    out={}
    def put(name,angle=ZERO,where=ZERO):
        out[name]=(angle,where)
    def shoulder(side):
        v=sub((side*spread,y,0),pivot)
        return add(add(pivot,hips),turn(*v,*lean))

    put('breast',lean,hips)
    put('mask',(-lean[0]*.67+flutter*1.61,-lean[1]*.78,-lean[2]*.8+flutter*.61))
    if kind=='captain':
        put('plume',(-.37*f-.14*x,flutter*9+.24*f,.51*f+7*flutter))
        put('purse',(3+.31*x+3*flutter,2*flutter,.14*f-1.4*flutter))
        put('knot',(-.63*f+flutter*5,-7+flutter*8+f*.86,flutter*6))
    if kind=='champion':
        put('crest',(4+f*.42,4-flutter*7-f*.9,2+f*.18-flutter*4+2))
    if kind=='marshal':
        put('halo',(0,0,f*.29+flutter*8))
        put('crest',(-3+f*.08,-7+flutter*5,f*.22+6))
        put('standard',(f*.31+flutter*3,-12+f*.62+flutter*7,flutter*6))
    def shoulder_limit(hold,side):
        start=shoulder(side)
        diff=sub(hold[:3],start)
        radius=length*1.975
        return add(start,scale(unit(diff),min(radius,dist(start,hold[:3]))))+hold[3:]

    p=shoulder_limit(p,1)
    sword=grip_rotation(*p[3:])
    if kind=='falcon' and not unarmed:
        # Slide the guide hand down the haft. If the blade is cast
        # too far for the second hand to follow, release and balance.
        point=shoulder(-1)
        axis=turn(0,0,-1,*sword)
        v=sub(point,p[:3])
        center=dot(v,axis)
        radius=length*1.952
        half=sqrt(max(0,radius*radius-dot(v,v)+center*center))
        forward=min(16.87,max(4.54,center+half))
        wrist=add(p[:3],scale(axis,forward))
        q=wrist+p[3:]
        if dist(wrist,point)>radius+.6:
            q=lerp(q,(-10,15,-4,-49,-35,31),min(1,(dist(wrist,point)-radius-.6)/3))
    q=shoulder_limit(q,-1)
    for s,n in SIDES:
        joint=shoulder(s)
        hold=p if s>0 else q
        wrist=hold[:3]
        rot=sword if s>0 else grip_rotation(*q[3:])
        put('sword' if s>0 else 'off',rot,wrist)
        elbow=reach(joint,wrist,(s*.68,-.87,1.17),length*.946)
        put(n+'_arm',along(joint,elbow),joint)
        put(n+'_cuff',along(elbow,wrist),elbow)
        bend=abs(x)*.47
        thigh=s*x-bend
        lift=max(0,s*x)*.63 if walk else max(0,abs(x)-7)*.54
        put(n+'_thigh',(thigh,lean[1]*.26,s*bend*.26),offset(hips,y=lift*.078))
        put(n+'_greave',(-thigh*.64-lift*.81,0,0))
        put(n+'_fold',(s*x*.7-3-abs(f)*.29,-s*f*.33,s*abs(f)*.26))
        if n+'_wing' in r.joints:
            put(n+'_wing',(f*.14,s*f*.14,s*(flutter*3+f*.4)))
        if n+'_train' in r.joints:
            put(n+'_train',(-f*.28-flutter*4+s*x*.17,s*f*.24,s*(f*.09+flutter*2)))
        if n+'_mantle' in r.joints:
            put(n+'_mantle',(-f*.51-flutter*7+s*x*.2,s*f*.4,s*(f*.13+flutter*5)))
    return out


def cross(a,b):
    x,y,z=a
    u,v,w=b
    return y*w-z*v,z*u-x*w,x*v-y*u


def rot_to(v,w):
    a,b=unit(v),unit(w)
    return unit((*cross(a,b),1+dot(a,b)))


def apply(q,v):
    t=scale(cross(q[:3],v),2)
    return add(add(v,scale(t,q[3])),cross(q[:3],t))


def times(a,b):
    p,q=a[:3],b[:3]
    return (*add(add(scale(p,b[3]),scale(q,a[3])),cross(p,q)),a[3]*b[3]-dot(p,q))


def xyz(q):
    x,y,z,w=unit(q)
    return tuple(map(degrees,(
        atan2(2*(w*x+y*z),1-2*(x*x+y*y)),
        asin(max(-1,min(1,2*(w*y-z*x)))),
        atan2(2*(w*z+x*y),1-2*(y*y+z*z)))))


def plant(data,side,n,h,k,ankle,u,w,hip,aim_foot,lift):
    """Two links and a free ankle, in the same frame as the held steel."""
    thigh,shin,boot=n+'_thigh',n+'_greave',n+'_boot'
    axis=unit(sub(aim_foot,hip))
    gap=max(.01,dist(hip,aim_foot))
    pole=(.26*side,0,-1)
    bend=unit(sub(pole,scale(axis,dot(axis,pole))))
    d=(u*u-w*w+gap*gap)/2/gap
    knee=add(add(hip,scale(axis,d)),scale(bend,sqrt(max(.09,u*u-d*d))))
    thigh_q=rot_to(sub(k,h),sub(knee,hip))
    undo=(-thigh_q[0],-thigh_q[1],-thigh_q[2],thigh_q[3])
    foot_q=rot_to(sub(ankle,k),sub(aim_foot,knee))
    # Absorb reach error in the overlapping plate above the knee.
    pivot=sub(aim_foot,apply(foot_q,sub(ankle,k)))
    # A separate ankle lets the greave fold while the sole lies
    # flush against the sand. Pull the toe up on the free step.
    rise=radians(3.46*lift)*.5
    sole=times((-foot_q[0],-foot_q[1],-foot_q[2],foot_q[3]),(sin(rise),0,0,cos(rise)))
    data[boot]=(xyz(sole),(0,0,0))
    data[thigh]=(xyz(thigh_q),sub(hip,h))
    data[shin]=(xyz(times(undo,foot_q)),sub(apply(undo,sub(pivot,hip)),sub(k,h)))


def stance(r,kind,values,name,phase):
    """Resting feet stay put through a breath. While walking, the planted
    toe travels back under the hip and each free foot rolls forward."""
    for s,k in SIDES:
        h=r.joints[k+'_thigh'].point
        knee=r.joints[k+'_greave'].point
        ankle=r.joints[k+'_boot'].point
        u,w=dist(h,knee),dist(ankle,knee)
        step=rise=0.
        if name=='walk':
            t=((phase+(.5 if s<0 else 0))%1)*2
            size={'champion':5.82,'bastion':5.44,'falcon':5.92,'marshal':4.83}[kind]
            if t<1:
                step=size*(2*t-1)
            else:
                t-=1
                rise=sin(t*pi)**2*3.56
                step=size*(1-2*t*t*(3-2*t))
        x=s*2.31 if kind=='falcon' else 0
        z=-s*.58 if kind=='bastion' else 0
        target=offset(ankle,x=x,y=rise+(.14 if kind=='falcon' else -.09),z=z+step)
        hip=add(h,values[k+'_thigh'][1])
        plant(values,s,k,h,knee,ankle,u,w,hip,target,rise)


def clip(r,kind,name,duration,states,loop=False):
    c=r.clip(name,duration,loop)
    tracks={}
    for t,(pose,flutter) in sorted(states.items()):
        values=solve(r,kind,pose,flutter,name=='walk',name in ('bunk','mess','relief'))
        if kind in ('falcon','champion','bastion','marshal') and name in (
                'idle','walk','inspect','relief','kneel','mess','rehearse'):
            stance(r,kind,values,name,t/duration)
        if kind=='falcon' and name=='m7':
            # Pivot on the far boot and thrust the right sabaton through
            # center. At full extension the steel toe points forward.
            a,b=values['right_thigh']
            v=min(1,max(0,(t-.65)/.35),max(0,(1.63-t)/.5))
            # Narrow a wide guard before lifting. The original planted
            # foot skimmed a centred opponent with the outermost spur.
            seat=max(0,min(1,(t-.55)/.21,(1.09-t)/.23))
            values['right_thigh']=lerp(a,(57,6,-37),v),offset(b,x=-v*6.48-2.46*seat,y=v*2.24,z=-v*1.16)
            a,b=values['right_greave']
            values['right_greave']=lerp(a,(8,-6,12),v),b
        for bone,channels in values.items():
            for k,v in enumerate(channels):
                tracks.setdefault((bone,k),{})[t/duration]=v
    for (bone,channel),values in tracks.items():
        if not any(any(v) for v in values.values()):
            continue
        if len(set(values.values()))==1:
            values={0:values[0]}
        (c.move if channel else c.rot)(bone,values)


def living(r,kind):
    rest=REST[kind]
    for walking in (False,True):
        t={}
        for i in range(17):
            phase=i*pi/8
            a,b,c=sin(phase),cos(phase),sin(phase*2)
            if kind=='champion':
                moving=shift(rest,(b*.5,1.08*c,.57*a,2*a,.91*c,-2*c),(a,1-b,-a*6.5,0,c*8,5*a),
                       (c*3.9,9*a,-1.2*b),(1.12*a,.39-.69*abs(b),-1.04*b),19*a,9+3*c)
                waiting=shift(rest,(0,.31*a,0,.97*b,1.18*a,b),(a*.44,-a*.39,b,0,4*b,3*a),
                       (a,1.76*b,-.9*a),(.48*b,.23*a,0),.91*b,3*a)
            elif kind=='bastion':
                # Lead with the armoured shoulder, lifting the lower
                # shield corner as it rolls over the advancing boot.
                moving=shift(rest,(2*b,1.56+.48*c,4.11*a,8*a,3.24*c,9*b),
                       (1.1*b,1.49+.071*c-.53*b,-3.21*a,-6*a,2*b,6*b),(4*c,5*a,6*b),
                       (1.44*b,.71-.94*abs(b),-.37*c),13.7*a,5+4*c)
                waiting=shift(rest,(0,.42*b,a,2.77*a,.44*a,.3*b),(0,.47*b,0,a,b,-a),
                       (.98*b,a,.57*b),(0,.36*b,0),0,1.8*c)
            elif kind=='marshal':
                moving=shift(rest,(.64*b,.94*c,3*a,9*b,1.99+.28*c,6*b),
                       (0,.71*c,-2.49*a,-5*a,2*b,2*a),(c,4*a,2.51*b),(.72*b,.37*c,0),13*a,7+c*6)
                waiting=shift(rest,(.27*a,.68*a,b*.3,1.8*b,1.16*a,4*a),
                       (.56*b,a*.29,0,3*a,b,3*b),(.84*a,1.72*b,.66*b),(0,.49*a,0),0,3*b)
            else:
                moving=shift(rest,(1.49*a,.48+1.36*c,2.69*a,11*a,1.23+2.41*c,-4*b),
                       lean=(4*c-8,11*a,5*b),hips=(1.76*b,.92*c,-.68*c),step=19*a,cloth=13+5*c)
                waiting=shift(rest,(.88*a,.54*a,1.12*b,4*b,1.89*a,3*c),
                       lean=(1.91*b,3.51*a,1.91*b),hips=(.89*a,.43*c,0),step=1.44*a,cloth=4*c)
            if kind=='bastion':
                waiting=shift(waiting,(-1,1.21,-.45,13,-5.62,4),(-1.48,1.076,0,-7,0,3),lean=(1,3,-1))
            elif kind=='champion':
                waiting=shift(waiting,(0,1.07,.66,-2,1.87,0),(-.57,-1.71,0,1,0,0),
                              lean=(1,-5,0),cloth=1.74)
            elif kind=='marshal':
                # Lift the resting point clear of the ground through the low breath.
                waiting=shift(waiting,(.47,-1,0,8,2.9,0),(-1.89,0,0,-9,0,0),lean=(-1,3,1))
            else:
                waiting=shift(waiting,(1.02,-.35,0,-10,0,0),lean=(-5,1,0),hips=(0,-1.38,0))
                moving=shift(moving,hips=(0,-.71,0))
            t[i/16]=(moving if walking else waiting,a)
        seconds={'champion':(3.03,1.17),'bastion':(4.41,1.72),'marshal':(3.78,1.51),'falcon':(2.48,.95)}[kind][walking]
        clip(r,kind,'walk' if walking else 'idle',seconds,{k*seconds:v for k,v in t.items()},True)


def high(kind,yaw=-24,tilt=77):
    p,q,_,_,_,_=REST[kind]
    if kind=='falcon':
        return (5,21,-7,yaw,tilt,0),q,(8,13,5),(0,1,0),-9,-16
    return (8,34,-7,yaw,tilt,2),q,(9,-11,5),(0,1,0),-10,-12


def rush(kind,heading=0,height=19,level=-4,slide=0):
    p,q,_,_,_,_=REST[kind]
    if kind=='falcon':
        return (slide,height,-7,heading,level,0),q,(-31,14,-13),(1,-1,-5),17,29
    return ((slide,height,-19,heading,level,0),offset(q,x=-3,y=3,z=6)+(13,-11,-14),
            (-21,29,-7),(1,-1,-4),13,26)


def aim(kind,yaw,lift,bank,twist,step=0,heave=0):
    _,q,_,_,_,_=REST[kind]
    if kind=='falcon':
        return ((6.83,15+heave,-8,yaw,lift,bank),q,
            (-19,twist,-8),(0,-.47,-1),step,abs(twist)*.21)
    other=(-12.47,21,-.41,-12,-37,42) if kind=='champion' else shift(REST[kind],off=(-1,2,4,-12,5,-5))[1]
    return ((12,22+heave,-9,yaw,lift,bank),other,
            (-8,twist,-4),(0,0,-1),step,abs(twist)*.23)


def slash(kind,direction,angle=0,height=17,extent=102):
    # Every interval has its own draw, bite and exit. Banking the
    # cutting plane keeps the bevel perpendicular to the wound.
    a=direction
    h=height
    f=kind=='falcon'
    if f:
        start=((9*a,h+angle*.31,-5,-extent*a,angle,87*a),ZERO+ZERO,
               (-15,-57*a,-7*a),(-.92*a,-1,0),-11*a,-12*a)
        middle=((1.51*a,h,-6.93,4*a,0,90*a-angle),ZERO+ZERO,
                (-26,12*a,6*a),(0,-1,-4),11*a,13*a)
        end=((-7*a,h-angle*.24,-4,extent*a,-angle,90*a),ZERO+ZERO,
              (-20,73*a,10*a),(-1*a,-2,-3),14*a,28*a)
    else:
        low=max(-17,min(17,-angle))
        start=aim(kind,-extent*a,angle,a*89,-49*a,-8*a,h-20+angle*.23)
        end=aim(kind,extent*a+13,low,a*88,53*a,14*a,h-22-angle*.23)
        if a<0:
            start=shift(start,(-15.4,0,0,12,0,0))
            end=shift(end,(1.16,0,0,-14,0,0))
        else:
            end=shift(end,(-17.83,0,0,-11,0,0))
        middle=((1.38*a,h,-17.4,3*a,-1,a*90-angle),start[1],
                (-17,19*a,-11*a),(0,-1,-4),12*a,17*a)
    return start,middle,end


def thrust(kind,side=1,level=-4,height=19):
    f=kind=='falcon'
    wind=aim(kind,side*18,level+5,side*7,-39,-13,height-(17 if f else 22))
    wind=shift(wind,(-3,-1,10,0,0,0),lean=(5,-3,-3))
    midpoint=rush(kind,side*2,height,level)
    return wind,midpoint,shift(midpoint,(.5,0,.5,side*3,2,side*9),hips=(0,1,-.49),cloth=4)


def chop(kind,lean=0,high_angle=93,drop=-21):
    ready=high(kind,-lean,high_angle)
    f=kind=='falcon'
    cut=rush(kind,0,19 if f else 22,-7)
    end=shift(cut,(0,-5,2,lean,drop+7,4),lean=(-6,5,-4),hips=(0,-1,-1),cloth=8)
    return ready,cut,end


def rising(kind,angle=49,side=1):
    f=kind=='falcon'
    wind=aim(kind,-angle*side,-12,28*side,-39*side,-12,-3.7)
    hit=rush(kind,0,15,.3)
    return wind,hit,high(kind,angle*side,62 if f else 54)


def whirl(kind,sign,height,lean=0):
    # Bake a full rotation (including hips) in sixteen increments so the
    # client never slerps the shortest path back across the front.
    states=[]
    for j in range(17):
        angle=(-90+360*j/16)*sign
        pitch=lean*cos(j*pi/8)
        falcon=kind=='falcon'
        palm=turn(3.4 if falcon else 6.4,height-j*.13,-6.7 if falcon else -11,0,angle,0)
        other=turn(-9.21,20,-7.72,0,angle,0)
        states.append((palm+(angle,pitch,sign*89),other+(angle+12,0,0),
                       (-11,angle+18,3*sign),(0,-1.41,-1),11*sin(j*pi/4),22*sign))
    return tuple(states)


def brace(kind,depth=10,offset_x=-1,level=17):
    p,q,_,_,_,_=REST[kind]
    return ((14,18,-4,-46,-18,-8),(offset_x,level,-depth,0,0,0),
            (-9,-27,3),(-1,-1,-2),-6,8)


def bash(kind,angle=0):
    wind=brace(kind,11,-6)
    hit=shift(brace(kind,21,0,17.84),off=(0,0,0,angle,3,0),lean=(-12,-12,3),
              hips=(-1,0,-3),step=17,cloth=18)
    return wind,hit,shift(hit,(0,-2,3,0,-7,7),off=(2,1,-1,0,2,-7),lean=(-2,-5,3),cloth=5)


def invocation(kind,yaw=0,reach=42):
    lift=high(kind,yaw,reach)
    draw=shift(REST[kind],(-1,1,1,9,6,-7),off=(-2,3,0,4,4,9),lean=(-8,11,7),step=-4)
    release=shift(lift,(1,1,1,-7,-4,9),off=(0,3,0,7,2,4),lean=(2,8,-4),cloth=16)
    return draw,lift,release


def dip(kind):
    return shift(REST[kind],(0,-4,1,-11,-4,0),off=(0,-1.91,3,-21,0,15),
                 lean=(-29,13,-7),hips=(0,-3,-1),step=14,cloth=12)


def recoil(kind):
    back=shift(REST[kind],(2,4,3,12,17,11),off=(-1,4,3,12,6,-21),
               lean=(17,-11,-8),hips=(0,.12,1.63),step=-13,cloth=14)
    return back,dip(kind),shift(dip(kind),lean=(8,6,4),step=-7)


def champion_book(k):
    low=aim(k,41,26,17,42,-10,6)
    guard=shift(low,(-8,-4,-6,0,0,0),lean=(1,-32,0))
    pommel=(shift(guard,(1,0,10,-196,-37,-8)),
            ((0,18,-18,180,2,-3),guard[1],(-18,18,-8),(0,-1,-5),15,26),
            ((0,17,-18,188,-6,9),guard[1],(-19,24,-6),(0,-1,-5.2),16,27))
    rain=chop(k,7,71,-16)
    rain=(shift(rain[0],(0,6,-3,0,0,0),hips=(1,5,1),step=12),rain[1],shift(rain[2],lean=(-12,5,0)))
    bind=thrust(k,1,-6,18)
    catch=(guard,bind[1],shift(bind[2],(1,4,0,64,13,65),lean=(1,18,-4)))
    return guard,{
        1:[slash(k,1,16,18,89)],
        2:[slash(k,-1,0,18,124)],
        3:[pommel],
        4:[chop(k,0,112,-24)],
        5:[recoil(k)],
        6:[thrust(k,1,0,20)],
        7:[rising(k,66,1)],
        8:[slash(k,1,29,19,74),slash(k,-1,28,17,88)],
        9:[slash(k,-1,3,21,53),slash(k,1,-12,17,51),thrust(k,-1,-9,21),rising(k,32,-1)],
        10:[whirl(k,-1,19,4)],
        11:[slash(k,1,-7,14,96)],
        12:[(guard,*slash(k,-1,-27,20,87)[1:])],
        13:[slash(k,1,-3,9,128)],
        14:[rain],
        15:[catch],
        16:[whirl(k,1,20,7),whirl(k,1,14,-1),whirl(k,1,21,-6),whirl(k,1,17,3),whirl(k,1,12,6)],
        17:[chop(k,13,82,-18)],
        18:[slash(k,-1,21,18,89),whirl(k,1,18,0)]
    }


def bastion_book(k):
    guard=brace(k,13)
    plant=shift(guard,off=(-3,-1,-3,-7,-7,6),step=9)
    hammer=chop(k,-13,105,-43)
    block=bash(k,9)
    sprint=(plant,block[1],shift(block[2],lean=(3,0,1),step=-4))
    leap=invocation(k,-18,72)
    leap=(shift(leap[1],(0,7,1,0,0,0),hips=(0,6,0),step=-7),
          shift(hammer[1],lean=(-13,0,0)),shift(hammer[2],hips=(0,-3,0)))
    heave=(shift(REST[k],(-1,-6,-2,-12,9,1),lean=(-11,-21,-9),step=-8),
           shift(block[1],hand=(-14,-5,-15,27,31,0),lean=(0,53,0),off=(-12,1,19,47,0,0)),
           shift(high(k,37,18),hand=(-5,0,-3,0,0,0)))
    def pitch(t):
        return (shift(guard,off=(-4,10,7,-39,37,31)),
                shift(plant,off=(5,6,-2,t,-12,41)),shift(plant,off=(8,2,-2,t+24,-24,69)))
    return guard,{
        1:[(guard,plant,guard)],
        2:[sprint],
        3:[hammer],
        4:[bash(k)],
        5:[slash(k,1,12,17,98)],
        6:[recoil(k)],
        7:[pitch(-15)],
        8:[(shift(guard,step=-19,hips=(0,4,0)),dip(k),plant)],
        9:[chop(k,9,113,-37)],
        10:[block],
        11:[whirl(k,1,17,4)],
        12:[heave],
        13:[leap],
        14:[bash(k,22),slash(k,-1,-14,16,104)],
        15:[pitch(41),pitch(-37),pitch(0)],
        16:[slash(k,-1,1,8,131)],
        17:[invocation(k,-57,34)],
        18:[(high(k,-9,45),dip(k),shift(dip(k),lean=(5,0,0),step=-8))],
        19:[(high(k,0,132),leap[1],hammer[2])]
    }


def falcon_book(k):
    grip=aim(k,31,25,-3,-24,-11,1)
    hook=thrust(k,1,0,16)
    hook=(shift(hook[0],(0,1,0,-46,4,-21)),hook[1],shift(hook[2],(3,2,6,33,2,-16)))
    leap=chop(k,7,83,-21)
    leap=(shift(leap[0],(0,4,1,0,0,0),hips=(0,4,1),step=-8),leap[1],dip(k))
    kick=shift(grip,(1,1,-3,3,0,0),step=15,lean=(-8,8,11))
    jab=thrust(k,-1,2,17)
    clone=slash(k,1,-19,19,117)
    return grip,{
        1:[whirl(k,1,17)],
        2:[jab],
        3:[hook],
        4:[leap],
        5:[recoil(k)],
        6:[slash(k,-1,6,11,116)],
        7:[(grip,kick,shift(kick,lean=(-6,0,0),step=5))],
        8:[thrust(k,1,3,19),thrust(k,-1,0,13),thrust(k,1,-2,20)],
        9:[whirl(k,-1,15,-7),whirl(k,-1,20,6),whirl(k,-1,12,-4)],
        10:[thrust(k,1,-3,21)],
        11:[whirl(k,-1,9,0)],
        12:[(high(k,-53,21),rush(k,0,20,-3),shift(rush(k,9),lean=(-5,17,0)))],
        13:[(shift(grip,step=25),dip(k),shift(dip(k),hand=(1,3,0,4,3,12)))],
        14:[rising(k,69,-1)],
        15:[clone,slash(k,-1,-4,16,118)],
        16:[whirl(k,1,19,8),whirl(k,-1,12,7)],
        17:[chop(k,-19,71,-15)],
        18:[(high(k,0,97),shift(dip(k),(1,0,-6,-41,3,48)),leap[2])]
    }


def marshal_book(k):
    guard=brace(k,14,-5)
    dawn=invocation(k,3,85)
    call=invocation(k,-23,62)
    fence=thrust(k,-1,0,18)
    reward=shift(dip(k),(-6,2,-3,29,1,-4))
    charge=bash(k,21)
    return guard,{
        1:[dawn],
        2:[fence],
        3:[slash(k,1,4,18,104)],
        4:[(dawn[1],reward,shift(reward,lean=(4,11,0)))],
        5:[recoil(k)],
        6:[slash(k,-1,17,16,131)],
        7:[thrust(k,1,-3,21)],
        8:[invocation(k,-63,39)],
        9:[call],
        10:[charge],
        11:[(dawn[1],rush(k,0,22,-6),shift(rush(k),hand=(1,1,0,0,6,1)))],
        12:[bash(k,-9)],
        13:[rising(k,56,1)],
        14:[(guard,shift(reward,hand=(-2,3,1,3,-1,0)),reward)],
        15:[(high(k,23,66),dawn[1],shift(dawn[2],off=(0,5,0,1,3,5)))],
        16:[(guard,*slash(k,-1,21,17,71)[1:])],
        17:[(invocation(k,37,32)[1],shift(dip(k),lean=(3,4,-9)),guard)],
        18:[chop(k,7,92,-26)]
    }


def sequence(r,kind,label,strokes):
    rest=REST[kind]
    extra=(len(strokes)-1)*.7
    first=strokes[0][0]
    last=strokes[-1][-1]
    length=2+extra
    t={0:(rest,0),.23:(shift(between(rest,first,.41),hips=(0,-.89,.7),cloth=-2),.44),
       .58:(shift(first,lean=(1.6,-2.33,1),hips=(0,.44,.24)),1),
       .72:(first,.41),1.31+extra:(shift(last,lean=(-2,3,1.12),cloth=3),-.67),
       1.63+extra:(between(last,rest,.37),-1),length:(rest,0)}
    for i,group in enumerate(strokes):
        base=.8+.7*i
        for j,pose in enumerate(group):
            u=j/(len(group)-1)
            t[round(base+.4*u,5)]=(pose,.3-u)
        if i>0:
            before=strokes[i-1][-1]
            t[round(base-.21,5)]=(shift(before,lean=(-2,3,0),cloth=4),-.98)
            t[round(base-.09,5)]=(group[0],.83)
    clip(r,kind,label,length,t)


def infighting(kind):
    # Compact levers. Keep the other hand out of the work. The falcon
    # catches the staff in both hands automatically in solve().
    p,q,*_=REST[kind]
    if kind=='bastion':
        # Catch the blow at a slant, straighten the thick shield at the
        # elbow and drop the weight behind its near rim.
        wind=((15,19,-4,-38,-29,6),(-11,19,-5,49,-5,9),
              (3,16,3),(0,-.6,1),-8,-6)
        press=((14,21,-2,-56,-18,23),(-1.8,17,-8,32,1,5),
               (-8,-14,1),(-.7,-1.3,-.9),5,9)
        full=((16,19,-3,-63,-16,27),(1,16.7,-15,4,4,-4),
              (-16,-32,-5),(-1,-1.6,-3.1),12,17)
        pull=shift(press,off=(0,.7,-1,-9,4,3),lean=(-1,-4,1),cloth=4)
    elif kind=='champion':
        # Withdraw the blade behind the shoulder. The ruby pommel comes
        # down the centre while the free palm covers the jaw.
        wind=((10.1,25,-3,148,24,-13),(-6,24,-8,46,8,18),
              (4,-34,-4),(0,-.4,.9),-11,-9)
        press=((3.4,20,-7,167,15,-9),(-8,22,-7,20,-8,21),
               (-7,-5,-6),(0,-1,-.8),-2,5)
        full=((-1.8,16,-14,194,6,5),(-10,20,-2,6,-25,35),
              (-18,29,-7),(1,-1.8,-2.6),13,23)
        pull=shift(press,hand=(-2,1,-2,20,-1,5),lean=(-4,17,3),step=6,cloth=9)
    elif kind=='falcon':
        # A short staff check, left hand sliding. No overhead windmill.
        wind=((10,14,-4,116,27,-10),q,(-5,-27,-10),(1,-1.9,.7),-6,-3)
        press=((8,16,-7,92,9,-8),q,(-11,-4,-8),(0,-1.2,-1),-1,10)
        full=((7.5,19,-16,81,-5,-11),q,(-24,11,-4),(0,-1,-4),16,21)
        pull=shift(press,hand=(1,2,-4,-13,-1,6),lean=(-5,5,6),step=10,cloth=7)
    else:
        # The marshal sinks low, then rolls the light shield up the
        # forearm and takes the chin with its top edge.
        wind=((10,22,0,-71,-12,8),(-9,13,-5,12,38,24),
              (-16,23,7),(-1,-3,1),-9,-5)
        press=((12,21,1,-55,-23,15),(-2,14,-7,6,27,11),
               (-13,-5,4),(0,-2,-1),-3,4)
        full=((13,19,-1,-59,-13,8),(1,22,-14,-7,-14,-11),
              (-6,-31,-7),(1,.1,-3),12,19)
        pull=shift(press,off=(1,4,-3,-11,-31,-17),lean=(6,-12,-4),step=8,cloth=6)
    # A compressed hold followed by the strike and the check. On the
    # yielding variant move the rear foot first and strike on the plant.
    yield_back=(shift(wind,hips=(0,-.94,-.36),step=-3,cloth=4),
                shift(press,lean=(5,0,0),step=-13,cloth=-9),
                shift(full,hips=(0,-.5,1.3),step=-18,cloth=-22),
                shift(pull,step=-14,cloth=-8))
    return (wind,press,full,pull),yield_back


def barracks(r,k):
    rest=REST[k]
    span,top,_=REACH[k]
    def empty(a,b,lean=ZERO,hips=ZERO):
        return a,b,lean,hips,0,2

    # Same shoulder span, both gauntlets folded on the breastplate.
    height=top-7
    down=empty((2,height,-7,6,-42,24),(-2,height-4,-8,-3,-41,-16),(0,2,0))
    d={'bastion':5.15,'champion':4.21,'falcon':3.97,'marshal':4.75}[k]
    clip(r,k,'bunk',d,{0:(down,0),d*.41:(shift(down,(0,0,-.47,0,0,2),(0,0,-.35,0,0,1),
        lean=(-1,0,0),hips=(0,0,-.36)),.34),d:(down,0)},True)
    night=r.clips['animation.'+r.name+'.bunk']
    night.rot('root',{0:(90,180,0)})
    night.move('root',{0:(0,3.99,top+1.79)})
    # The other arm supports the wrist when the wearer lifts the visor.
    low=empty((span,height,-8,1,-9,0),(-span,height-4,-5,1,-30,0),(-2,0,0))
    high=empty((1,top+3.31,-9.46,3,23,0),(-4,top,-8,5,21,-25),(7,4,-2))
    clip(r,k,'mess',4.84,{0:(low,0),.7:(high,.24),1.21:(shift(high,lean=(-7,0,1)),.85),
        1.49:(high,.4),2.31:(low,-.2),3.22:(high,.62),3.67:(shift(high,lean=(-6,2,2)),.24),4.84:(low,0)})
    show=empty((1.2,top-4,-13,.6,1,0),(-span,height,-6,-21,36,3),(-6,14,3))
    clip(r,k,'relief',4.42,{0:(low,0),.57:(show,.6),1.11:(shift(show,lean=(-6,1,2)),.25),
        1.93:(show,.05),3.14:(shift(show,(-1,1,-1,3,2,0)),.41),4.42:(low,0)})
    clip(r,k,'inspect',4.6,{0:(rest,0),1.1:(shift(rest,lean=(-6,24,4),cloth=6),1),
        2:(shift(rest,lean=(-3,17,1)),.48),3.34:(shift(rest,lean=(6,-23,-5),cloth=8),-.71),4.6:(rest,0)},True)
    lowered=shift(rest,lean=(-8,0,1),hips=(0,-.62,0),step=3)
    clip(r,k,'kneel',4.93,{0:(lowered,0),2.02:(shift(lowered,lean=(-3,9,2),cloth=2),.4),4.93:(lowered,0)},True)
    a,b,c=invocation(k,3,37)
    clip(r,k,'rehearse',4.88,{0:(rest,0),.9:(a,-.4),1.44:(b,.3),2.13:(c,1),
        3.64:(a,.4),4.88:(rest,0)})


def drill(r,kind):
    living(r,kind)
    barracks(r,kind)
    guard,book={'falcon':falcon_book,'champion':champion_book,
                'marshal':marshal_book,'bastion':bastion_book}[kind](kind)
    check,draw=infighting(kind)
    book[20]=[check]
    book[21]=[draw]
    for move,strokes in book.items():
        sequence(r,kind,'m'+str(move),strokes)
    rest=REST[kind]
    dip_pose=dip(kind)
    clip(r,kind,'guard',1.5,{0:(rest,0),.55:(guard,1),
         1:(shift(guard,off=(0,.32,0,0,-1,0),cloth=2),0),1.5:(guard,-1)})
    sequence(r,kind,'cast',[invocation(kind,-9,43)])
    sequence(r,kind,'open',[(guard,dip_pose,rest)])
    clip(r,kind,'die',1,{0:(rest,0),.32:(recoil(kind)[0],.66),
         .75:(dip_pose,-1),1:(shift(dip_pose,hand=(-2,-6,-2,-11,1,-22),
            off=(3,-2,-2,-16,2,39),hips=(-1,-4,0),lean=(-13,2,-6)),0)})
    return r
