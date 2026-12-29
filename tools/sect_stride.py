"""Ground the extended school legs in walks and solitary drill.
Paired sparring is driven independently by FencerFit. Keyframes are
spelled out here so distant clients can sample the same ankle track.
"""
from math import atan2, degrees, cos, sin, pi, sqrt, radians, hypot
from sect_anatomy import HIP, HIGH, KNEE, BOOT, angles, transpose, matrix, product
from rig_art import SIDES

A=HIGH-KNEE
B=KNEE-BOOT
MAX=A+B-.024


def aim(v):
    x,y,z=v
    return degrees(atan2(-z,hypot(x,y))),0,degrees(atan2(x,-y))


def offset(a,b):return tuple(x-y for x,y in zip(a,b))


def hinge(s,v,turn,pitch):
    d=hypot(*v)
    assert abs(A-B)<d<A+B,(s,v,d)
    axis=tuple(x/d for x in v)
    projection=(A*A-B*B+d*d)/(2*d)
    bend=sqrt(A*A-projection*projection)
    # The knee leads the toe. Leave enough turn-out for the cloth.
    pole=(s*.38-sin(radians(turn))*.38,.04,-1)
    along=sum(a*b for a,b in zip(pole,axis))
    normal=tuple(x-y*along for x,y in zip(pole,axis))
    length=hypot(*normal)
    joint=tuple(a*projection+b*bend/length for a,b in zip(axis,normal))
    thigh=aim(joint)
    shin=matrix(aim(offset(v,joint)))
    local=angles(product(transpose(matrix(thigh)),shin))
    shoe=angles(product(transpose(shin),matrix((pitch,turn,0))))
    return thigh,local,shoe


def ground(clip,marks):
    """Fit both legs together. Lower the pelvis just enough for the more
    extended leg and take the remaining difference up at the bent knee."""
    tracks={}
    root={}
    def key(t,body,feet):
        x,y,z=body
        lift=y
        for s,(dx,raise_by,dz,turn,pitch) in feet.items():
            reach=MAX*MAX-(dx-x-s*HIP)**2-(dz-z)**2
            assert reach>0,(x,y,z,feet)
            lift=min(lift,BOOT+raise_by+sqrt(reach)-HIGH)
        root[t]=x,lift,z
        for s,suffix in SIDES:
            dx,raise_by,dz,turn,pitch=feet[s]
            v=(dx-x-s*HIP,BOOT+raise_by-HIGH-lift,dz-z)
            for part,key in zip(('leg_','shin_','foot_'),hinge(s,v,turn,pitch)):
                tracks.setdefault(part+suffix,{})[t]=key
    # Shorten an interval when a knee folds quickly. Quaternion
    # interpolation keeps the shoe level at either end, but straightens
    # the leg through the middle. Insert a new solve on the same path.
    def divide(a,b,depth):
        start,first=a
        end,last=b
        if depth==0 or (end-start)*clip.seconds<.0003:return
        if not any(abs(i-j)>12 for track in tracks.values()
                   for i,j in zip(track[start],track[end])):return
        def average(v,w):return tuple((i+j)/2 for i,j in zip(v,w))
        t=(start+end)*.5
        feet={s:average(v,last[s]) for s,v in first.items()}
        key(t,average(root[start],root[end]),feet)
        divide(a,(t,feet),depth-1)
        divide((t,feet),b,depth-1)
    pairs=[]
    for t,body,feet in marks:
        key(t,body,feet)
        pairs.append((t,feet))
    for a,b in zip(pairs,pairs[1:]):divide(a,b,6)
    clip.tracks.setdefault('root',{}).pop('position',None)
    clip.move('root',root)
    for name,keys in tracks.items():
        clip.tracks.setdefault(name,{}).pop('rotation',None)
        clip.rot(name,keys)


def walk(clip,i,name):
    # Keep the original period and the upper body's contralateral swing.
    # Each shoe stays down for half a cycle, the rear toe is last to leave.
    original=clip.tracks['leg_right']['rotation']
    arc=max(abs(p[0]) for p in original.values())
    step=2.64+arc*.074
    if name=='pursue':step+=.661
    if i in (7,13,17):step*=.74
    speed=1.43 if name=='pursue' else .74 if name in ('laden','porter') else 1
    width=2.38+(i*7%5)*.091
    bank=.36+(i%3)*.083
    rise=speed*(1.37+.078*(i*3%5))
    marks=[]
    for k in range(17):
        t=k/16
        feet={}
        for s,_ in SIDES:
            u=(t+.25 if s==1 else t+.75)%1
            air=sin(2*pi*u) if u<.5 else 0
            z=step*(cos(2*pi*u) if u<.5 else (u-.75)*4)
            pitch=-14*speed*air*cos(2*pi*u)
            feet[s]=(s*(width+.17*air),rise*air,z,-s*(8+i%6+air*3),pitch)
        body=(-bank*cos(2*pi*t),-.71+.35*cos(4*pi*t),0)
        marks.append((t,body,feet))
    ground(clip,marks)


def at(tr,t):
    if not tr:return 0,0,0
    a,p=tr[0]
    if t<=a:return p
    for b,q in tr[1:]:
        if t<=b:
            return tuple(x+(y-x)*(t-a)/(b-a) for x,y in zip(p,q))
        a,p=b,q
    return p


def drill(clip,i,school):
    """Advance on the cut. The rear foot holds until the front sole
    lands. A second change of weight brings the leading foot home."""
    from sect_art import HOUSES
    n=list(HOUSES).index(school)
    def keys(name,channel):
        return [(float(k)/clip.seconds,v) for k,v in clip.tracks.get(name,{}).get(channel,{}).items()]
    right=keys('leg_right','rotation')
    left=keys('leg_left','rotation')
    root=keys('root','position')
    if not root or not right or not left:return
    # Key the step to each form's own loading and recoil.
    load=min(root,key=lambda row:row[1][1])[0]
    forward=max(right,key=lambda row:row[1][0])[0]
    start=max(.07,min(forward,load)-.077)
    plant=min(.85,max(start+.081,min(load,forward)+.024))
    recover=min(.93,max(plant+.071,load+.077))
    end=min(.985,recover+.095)
    points={0,1,start,(start+plant)*.5,plant,recover,(recover+end)*.5,end}
    points.update(t for t,v in root)
    points.update(t for t,v in left+right)
    base=2.8+(n*3%7)*.19
    stride=4.04+((n*7+i)%9)*.21
    marks=[]
    for t in sorted(points):
        x,y,z=at(root,t)
        if start<t<plant:f=(t-start)/(plant-start)
        elif plant<=t<=recover:f=1
        elif recover<t<end:f=1-(t-recover)/(end-recover)
        else:f=0
        lift=sin(pi*f)
        f=f*f*(3-2*f)
        feet={
            1:(base+f*.64,lift*(.96+.093*(n%5)),-1.48-f*stride,-13-f*5,-9*lift),
            -1:(-base,0,1.84,23+(i%3)*4,0)}
        marks.append((t,(x,y-.23,z),feet))
    ground(clip,marks)


def follow(p,i):
    from sect_footing import posture, entrances
    for tag,clip in p.rig.clips.items():
        name=tag.split('.')[-1]
        if name in ('idle','greet','stalk','doze','vigil'):
            posture(clip,i,name)
        if name in ('walk','amble','porter','laden','pursue'):
            walk(clip,i,name)
        if name.startswith('form_') and 'shin_right' not in clip.tracks:
            drill(clip,i,name[5:])
        if name=='draw':
            step=clip.tracks.get('root',{}).get('position')
            if step:
                ground(clip,[(float(t)/clip.seconds,point,{1:(3.86,0,-3.39,-17,0),-1:(-3.31,0,1.5,19,0)})
                             for t,point in step.items()])
    entrances(p.rig,i)
