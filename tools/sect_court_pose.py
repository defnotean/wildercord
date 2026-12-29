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


def ready(p,i):
    a=ease(p,i)
    if i==12:
        body=(-8,10,-6)
        gaze=(-2,15,6)
        stand(a,41,43,-7)
        carry(a,1,matrix(body),(11.352,22.383,-6.28),(.39,.23,.66),(1,-3,124),breath=.42)
        carry(a,-1,matrix(body),(-9.936,18.787,-4.319),(-1,.18,.7),(2,-8,-99),breath=.79)
        set_pose(a,'blade_knot',(0,0,-124.6),(3,.51,3.131),.381)
        set_pose(a,'hem',(-4,-2,4),(1.71,2.24,1.34),.317)
    else:
        body=(4.5,20,4)
        gaze=(4,16,-3)
        stand(a,7,12,4)
        right,_=carry(a,1,matrix(body),(7.438,16.214,-4.714),(.91,-.1,.85),(2,-8,121),breath=.39)
        left,_=carry(a,-1,matrix(body),(-7.336,25.96,-4.17),(-1,-1,.2),(4,3,-156),(-1,-2,151),.36)
        for s,upper,rot in ((1,right,(-11,-11,10)),(-1,left,(-6,12,13))):
            set_pose(a,'hanging_'+str(s),local(upper,matrix(rot)),(2,1.93,1.72),.163*s)
        set_pose(a,'hem',(-4,-8,-3),(.52,1.81,.33),.274)
    set_pose(a,'body',body,(.793,1.137,.467),.13)
    set_pose(a,'head',gaze,(-1.087,2.013,.824),.27)
    set_pose(a,'cape',(-14,-7,-3),(4.78,3.13,1.92),.35)
