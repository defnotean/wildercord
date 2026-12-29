"""Balance articulated forelegs and hind legs against a moving rib cage."""
from math import pi, sin, cos, sqrt, acos, asin, atan2, degrees, radians
from rig_art import ZERO,add
from folk_motion import matrix,product


def difference(a,b):
    return tuple(x-y for x,y in zip(a,b))


def scale(a,t):
    return tuple(x*t for x in a)


def dot(a,b):
    return sum(x*y for x,y in zip(a,b))


def length(a):
    return sqrt(dot(a,a))


def normal(a):
    return scale(a,1/length(a))


def transpose(m):
    return tuple(zip(*m))


def apply(m,v):
    return tuple(dot(row,v) for row in m)


def align(a,b):
    """Shortest rotation from a resting limb to the solved direction."""
    i,j,k=normal(a)
    l,m,n=normal(b)
    x,y,z=j*n-k*m,k*l-i*n,i*m-j*l
    t=1/(1+i*l+j*m+k*n)
    return ((1-(y*y+z*z)*t,x*y*t-z,x*z*t+y),
            (x*y*t+z,1-(x*x+z*z)*t,y*z*t-x),
            (x*z*t-y,y*z*t+x,1-(x*x+y*y)*t))


def angles(m):
    return tuple(map(degrees,(atan2(m[2][1],m[2][2]),asin(max(-1,min(1,-m[2][0]))),
                               atan2(m[1][0],m[0][0]))))


def arc_turn(a,b,f):
    """Follow the shorter quaternion arc of a fast-rotating prop or limb."""
    def quaternion(v):
        p,q,r=(.5*radians(i) for i in v)
        x,y,z=cos(p),cos(q),cos(r)
        i,j,k=sin(p),sin(q),sin(r)
        return x*y*z+i*j*k,i*y*z-x*j*k,x*j*z+i*y*k,x*y*k-i*j*z
    left,right=quaternion(a),quaternion(b)
    d=dot(left,right)
    if d<0:
        right=scale(right,-1)
        d=-d
    if d>.999999:
        out=add(scale(left,1-f),scale(right,f))
    else:
        theta=acos(d)
        out=add(scale(left,sin(theta*(1-f))),scale(right,sin(theta*f)))
    w,x,y,z=normal(out)
    return ((1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)),
            (2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)),
            (2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)))


def frame(c,name,t,*,spherical=False):
    """Parent frame at a fraction of this clip before the strike warp."""
    if name is None:return matrix(ZERO),ZERO
    joint=c.rig.joints[name]
    r,p=frame(c,joint.data.get('parent'),t,spherical=spherical)
    def sample(channel):
        keys=c.tracks.get(name,{}).get(channel)
        if not keys:return ZERO
        rows=[(float(k)/c.seconds,v) for k,v in keys.items()]
        for (a,u),(b,v) in zip(rows,rows[1:]):
            if t<=b:
                f=max(0,(t-a)/(b-a))
                if spherical and channel=='rotation':return angles(arc_turn(u,v,f))
                return add(scale(u,1-f),scale(v,f))
        return rows[-1][1]
    at=add(p,apply(r,add(joint.point,sample('position'))))
    turn=product(r,matrix(sample('rotation')))
    return turn,difference(at,apply(turn,joint.point))


def hinge_point(a,b,guide,upper,lower):
    """Knee on the two-link circle closest to the resting bend plane."""
    limb=difference(b,a)
    span=length(limb)
    axis=normal(limb)
    along=(span*span+upper*upper-lower*lower)/(2*span)
    bend=normal(difference(guide,scale(axis,dot(guide,axis))))
    return add(a,add(scale(axis,along),scale(bend,sqrt(max(0,upper*upper-along*along)))))


def times(mode):
    if mode=='spray':return [t/68 for t in (0,9,14,18,*range(20,69,2))]
    if mode in ('idle','walk','bed'):
        count=32 if mode=='walk' else 8
        return [i/count for i in range(count+1)]
    # Keep the planted segment, commitment and recovery extrema.
    return (0,.17,.3416,.47,.4925,.515,.5375,.56,.62,.68,.76,.8416,.92,1)


def claws(c,part,side,rear,mode):
    walk=mode=='walk'
    upper=c.rig.joints[part]
    lower=c.rig.joints['ankle_'+part]
    toe=c.rig.joints['toe_'+part]
    hip,k,foot=upper.point,lower.point,toe.point
    thigh=difference(k,hip)
    shin=difference(foot,k)
    ul,ll=length(thigh),length(shin)
    turns={}
    hocks={}
    pads={}
    slide={}
    for t in times(mode):
        phase=(t+(.5 if side<0 else 0)+(.5 if rear else 0))*2*pi
        height=max(0,cos(phase))**2 if walk else 0
        stride=sin(phase) if walk else 0
        target=add(foot,(side*height*.37,height*2.47,-3.19*stride))
        parent,offset=frame(c,upper.data['parent'],t)
        base=add(offset,apply(parent,hip))
        yaw=0
        guide=apply(parent,thigh)
        if mode=='bed':
            target=(side*13.41,foot[1],10.37 if rear else -16.71)
            guide=(side*5,-3,-7 if rear else 4)
        elif mode=='spray':
            target=add(foot,(side*.31,.14,-5.83 if not rear else -3.07))
        elif mode not in ('idle','walk'):
            yaw=degrees(atan2(parent[0][2],parent[2][2]))
            delta=apply(matrix((0,yaw,0)),difference(foot,hip))
            height=max(0,base[1]-hip[1])
            target=(base[0]+delta[0],foot[1]+height+.54,base[2]+delta[2])
            height=min(height*.39,1)
            guide=apply(matrix((0,yaw,0)),thigh)
        vector=difference(target,base)
        # Let the scapula glide with a reaching foreleg. This keeps the
        # bones at their authored lengths throughout the stride.
        shift=scale(normal(vector),max(0,length(vector)-ul-ll+.47))
        base=add(base,shift)
        slide[t]=apply(transpose(parent),shift)
        joint=hinge_point(base,target,guide,ul,ll)
        first=product(align(apply(parent,thigh),difference(joint,base)),parent)
        second=product(align(apply(first,shin),difference(target,joint)),first)
        turns[t]=angles(product(transpose(parent),first))
        hocks[t]=angles(product(transpose(first),second))
        pads[t]=angles(product(transpose(second),matrix((-8*height,yaw-side*(11 if rear else 6),0))))
    c.move(upper,slide)
    c.rot(upper,turns)
    c.rot(lower,hocks)
    c.rot(toe,pads)



def carriage(c,path,mode,sweep=0):
    """Solve the trailing spine from base to tip, giving each joint a
    horizontal sweep and relaxing changes in hip height along the spine.
    Keep the cartilaginous tip above the ice when the body pitches down.
    """
    keys=[{} for p in path[1:]]
    for t in times(mode):
        parent,offset=frame(c,c.rig.joints['tail0'].data['parent'],t)
        point=add(offset,apply(parent,path[0]))
        lift=point[1]-path[0][1]
        heading=degrees(atan2(parent[0][2],parent[2][2]))
        for j,(a,b) in enumerate(zip(path,path[1:])):
            if mode=='bed':
                yaw=(1,1,1,4,3,4,-11,-38)[j]+.83*sin(2*pi*t+.3*j)
            elif mode in ('idle','walk'):
                yaw=heading*.37+(2.36 if mode=='walk' else 1.19)*sin(2*pi*(t+.23-.084*j))
                yaw*=min(j+1,3)
            else:
                # Hold until the strike and then let the tip catch up.
                u=max(0,t-j*.008)
                ease=max(0,min(1,(u-.4)/.16))
                carry=min(1,u/.33)
                settle=max(0,min(1,(u-.64)/.29))
                yaw=heading+sweep*(-.51*carry+1.28*ease)*(1+.11*j)*(1-settle)
            target=b[1]+lift*max(0,1-(j+1)/6)**2
            if mode=='bed':target+=(0,0,0,0,0,.71,2.21,4.36)[j]
            d=difference(b,a)
            desired=matrix((0,yaw,0))
            x,y,z=apply(desired,d)
            rise=target-point[1]
            k=sqrt(max(.001,dot(d,d)-rise*rise)/(x*x+z*z))
            chord=(x*k,rise,z*k)
            pose=product(align((x,y,z),chord),desired)
            keys[j][t]=angles(product(transpose(parent),pose))
            point=add(point,chord)
            parent=pose
    for j,key in enumerate(keys):c.rot('tail'+str(j),key)
