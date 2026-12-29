"""Author palms in the chest frame. The hand and its carrying surface
move as one. The long key, cane, broom and halberd rest on the ground.
"""
from math import sin,pi,radians,hypot,degrees,atan2
from rig_art import SIDES
from sect_anatomy import set_pose,stand,SHOULDER,TOP,ELBOW,PALM,angles,transpose
from sect_youth import solve
from folk_motion import matrix, product
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)


# Body, head, stance (spread, yaw, step, leading side), right and left
# palm goals. The pole determines the elbow silhouette. A third rotation
# places the grip in the chest frame, independently of the elbow.
POSES=(
    ((1,-3,-1),(10,17,-3),(6.1,12,2.7,1),
     ((6.031,15.746,-5.552),(1,-1,.24),(17,-9,-6)),
     ((-7.792,19.837,-5.369),(-1,-.96,.44),(13,-17,19))),
    ((1,-11,1),(11,14,-2),(11.8,14,2.2,-1),
     ((9.378,18.984,-6.603),(1,-1,.56),(0,7,-5.9)),
     ((-7.017,15.163,-4.47),(-1,-.43,.79),(17,8,-29))),
    ((2,-4,-1),(12,16,-5),(13.1,16,3.1,1),
     ((6.731,21.291,-6.763),(1,-.51,.19),(43,22,-33)),
     ((-7.241,16.322,-2.613),(-1,-.27,.331),(0,0,0))),
    ((-1,6,1),(11,19,8),(6.1,13,2.1,1),
     ((.211,17.376,-5.861),(1,-1,.67),(-2,-4,0)),
     ((-10.611,27.076,-4.713),(-.69,-1,.24),(7,-8,-11))),
    ((-2,7,-1),(11,-15,3),(5.31,13,4.2,1),
     ((5.761,17.282,-6.933),(1,-1,.3),(0,0,0)),
     ((-5.761,17.282,-6.933),(-1,-1,.3),(0,0,0))),
    ((0,-6,-3),(9,3,6),(9.18,16,5.3,-1),
     ((4.247,16.887,-3.736),(1,0,.05),(10,-33,-12)),
     ((-5.976,21.357,-5.217),(-1,-1,.13),(-8,4,22))),
    ((0,-11,-.7),(9,-13,5),(11.513,16,3.717,1),
     ((7.946,15.913,-4.937),(1,-1,.09),(-5,-6,4)),
     ((-9.384,25.417,-5.158),(-1,-1,.23),(3,-16,5))),
    ((1,3,-2),(8,2,-3),(4.7,10,2.11,-1),
     ((5.271,17.274,-6.671),(1,-1,.43),(-4,5,2)),
     ((-6.741,20.844,-5.67),(-1,-1,.42),(6,-8,23))),
    ((-1,2,-2),(3,6,0),(6.31,8,3.03,-1),
     ((5.483,17.568,-5.849),(1,-1,.07),(3,13,-14)),
     ((-7.914,23.925,-5.533),(-1,-1,.07),(5,-18,7))),
    ((1,-12,1),(13,-13,7),(8.24,18,4.319,1),
     ((13.676,21.899,-2.517),(.31,-1,.569),(9,-8,-13)),
     ((-5.707,23.831,-5.927),(-1,-1,.43),(3,8,3))),
    ((1,-17,1),(-1,-9,-5),(12.21,19,3.671,-1),
     ((7.415,14.91,-3.214),(1,-.25,.77),(183,4,7)),
     ((-4.244,17.451,-3.471),(-1,-.19,.17),(0,0,0))),
    ((0,-12,-2),(16,7,7),(5.4,11,3.183,1),
     ((8.677,18.651,-5.617),(1,-1,.33),(0,0,0)),
     ((-11.933,25.193,-4.976),(-1,-1,.12),(1,13,-3))),
    ((-1,-19,-1),(4,21,-1),(12.04,12,5.718,1),
     ((11.624,16.354,-2.052),(1,-1,.397),(-2,3,-5)),
     ((-5.147,16.921,-3.594),(-1,-.34,.139),(0,0,0))),
    ((1,-11,-1),(8,-13,-7),(7.3,16,5.317,1),
     ((6.848,14.943,-3.218),(1,-1,.21),(-3,4,-4)),
     ((-6.984,22.343,-4.572),(-1,-1,.21),(0,-8,-6))),
    ((-3,-21,-1),(8,-10,5),(5.1,14,4.7,1),
     ((5.561,17.731,-6.773),(1,-1,.27),(0,0,0)),
     ((-5.561,17.731,-6.773),(-1,-1,.27),(0,0,0))),
    ((1,-17,-3),(11,-14,-2),(7.73,18,4.17,-1),
     ((4.121,16.018,-2.337),(1,-.11,.37),(5,-13,-1)),
     ((-8.641,18.271,-4.547),(-1,-.81,.074),(1,8,-2))),
)
TIDE=(
    (((1.448,18.569,-5.217),(1,-.61,.81),(6,-11,-19)),
     ((-5.331,14.52,-2.588),(-1,-.71,.41),(9,9,4))),
    (((6.274,15.419,-4.143),(1,-.88,.54),(1,1,-4)),
     ((-4.461,14.617,-2.031),(-1,-.61,.74),(5,4,0))),
    (((5.212,15.941,-4.62),(1,-.66,.29),(0,2,7)),
     ((-6.923,19.312,-5.463),(-1,-1,.33),(-5,6,-6))),
)


def reach(f,s,hand):
    position,pole,tool=hand
    x,y,z=position
    # The articulated arm shares length and elbow axis with the school
    # solver. Translate the target from this trade's own shoulder first.
    x+=s*(SHOULDER-f.shoulder)
    upper,fore=solve(s,(x,y,z),pole,tool)[:2]
    a=matrix(upper)
    b=product(a,matrix(fore))
    # A hand can point straight towards the camera as it reaches out.
    # Keep the thumb on the same side of the arm through that vertical
    # plane instead of changing the reference axis mid-gesture.
    lean=degrees(atan2(.24,ELBOW-PALM))
    _,up,_=transpose(product(b,matrix((lean,0,0))))
    dx,dy,dz=up
    norm=hypot(dy,dz)
    right=(norm,-dx*dy/norm,-dx*dz/norm)
    front=(0,-dz/norm,dy/norm)
    b=product(transpose((right,up,front)),matrix((-lean,0,0)))
    return upper,angles(product(transpose(a),b)),angles(product(transpose(b),matrix(tool)))


def offsets(f):
    torso,head,stance,right,left=POSES[f.job]
    if f.job==SAILOR and f.v:
        right,left=TIDE[f.v-1]
    if not f.first:
        a,b,c=head
        head=a-3+f.v,b+(5,7,-8,11)[f.v],c+(1,4,-4,-6)[f.v]
    joints={'body':torso,'head':head}
    for s,side in SIDES:
        hand=right if s==1 else left
        for part,pose in zip(('arm','fore','grip'),reach(f,s,hand)):
            joints[part+'_'+side]=pose
    return joints,stance

# Positions and angles of carried objects, relative to the upper body.
# A pen goes down, writes a word and lifts before coming back across the
# page. For joined props the second hand follows the object itself.
WORK={
    (DESK,1):(
        (.126,3.219,17.527,-6.619,-26,-11,3),
        (.209,2.641,17.937,-6.418,-43,-9,4),
        (.394,2.123,17.776,-6.273,-47,-11,3),
        (.667,2.379,17.843,-6.384,-45,-13,3),
        (.799,3.121,17.324,-6.421,-32,-9,-2)),
    # Roll the hammer outside the smith's right shoulder, then return
    # the striking face to the same point on the anvil for both blows.
    (SMITH,1):(
        (.117,7.387,23.618,-6.947,47,9,-12),
        (.231,8.424,26.388,-6.517,33,1,-8),
        (.269,8.447,24.623,-8.237,1,2,-6),
        (.313,6.761,20.711,-8.573,-49,1,-4),
        (.34,4.297,18.321,-7.863,-76,0,0),
        (.392,4.754,18.787,-7.741,-58,-3,-2),
        (.488,7.316,22.113,-8.477,-16,-4,-4),
        (.58,8.291,25.068,-7.027,23,0,-7),
        (.628,8.191,22.672,-8.393,-16,-2,-9),
        (.69,5.146,18.392,-8.031,-74,0,0),
        (.77,5.438,18.627,-7.947,-62,1,-3),
        (.867,8.113,20.677,-7.643,3,4,-9),
        (.937,7.051,21.863,-6.848,46,19,-31)),
    (HERB,1):(
        (.21,.693,17.286,-5.637,1,7,3),
        (.53,.741,17.221,-5.677,4,-8,-4),
        (.7,.944,17.156,-5.719,1,-4,-1)),
    (HERB,-1):(
        (.181,-6.683,25.441,-6.239,7,-11,23),
        (.336,-3.242,25.018,-6.372,11,-1,39),
        (.486,-.93,22.857,-6.116,3,1,24),
        (.613,-1.16,22.544,-6.076,-7,3,34),
        (.728,-1.738,22.877,-6.229,4,-7,27),
        (.883,-6.483,24.614,-5.747,13,-11,23)),
    (TAILOR,-1):(
        (.206,-5.182,22.237,-6.318,-12,-9,8),
        (.347,-4.737,18.975,-6.217,-51,13,-21),
        (.618,-3.027,18.396,-6.694,-43,7,-39),
        (.71,-3.016,18.379,-6.613,-42,6,-42),
        (.832,-4.267,20.653,-6.339,-17,9,-12)),
    (TAILOR,1):(
        (.256,2.897,17.911,-6.117,11,-18,7),
        (.582,2.137,18.229,-6.778,17,-28,9),
        (.836,3.627,17.217,-4.817,11,-24,8)),
    (SCHOLAR,1):(
        (.23,4.121,17.713,-6.54,3,1,-3),
        (.47,4.457,17.948,-6.577,-2,6,2),
        (.682,5.121,17.981,-6.426,-3,-3,7)),
    (BANKER,-1):(
        (.136,-6.321,23.891,-6.817,11,-3,7),
        (.344,-3.741,23.42,-7.334,12,5,-11),
        (.479,-3.667,23.474,-7.227,8,4,11),
        (.681,-4.399,22.139,-7.212,5,9,-8),
        (.821,-7.171,21.169,-6.929,3,-18,7)),
    (HERALD,-1):(
        (.143,-6.134,22.631,-5.714,8,21,5),
        (.238,-4.196,23.741,-5.733,2,-13,3),
        (.358,-4.137,23.837,-5.777,0,-14,3),
        (.648,-4.272,23.744,-5.794,3,-14,3),
        (.832,-6.177,21.419,-6.121,3,9,11)),
    (MASON,1):(
        (.188,7.267,16.157,-4.919,217,-1,4),
        (.328,7.776,21.169,-7.43,316,7,4),
        (.432,7.818,23.18,-7.193,341,3,17),
        (.563,8.337,20.867,-6.844,291,-7,-8),
        (.742,7.939,17.164,-5.518,247,3,-11)),
    (CLERIC,-1):(
        (.234,-10.977,24.083,-5.937,6,2,8),
        (.468,-7.119,23.639,-8.743,3,-7,1),
        (.611,-7.784,24.23,-8.142,-9,1,-6),
        (.761,-9.627,23.136,-7.033,3,11,-1)),
    (SWEEP,-1):(
        (.14,-8.911,21.239,-4.703,8,0,-7),
        (.306,-3.944,21.277,-6.637,8,5,9),
        (.507,-8.633,21.267,-4.973,9,3,-7),
        (.672,-4.323,21.221,-6.371,7,-2,11),
        (.852,-7.281,22.013,-5.074,2,-8,1)),
}
REPAIR=(
    (.133,7.151,18.093,-5.718,223,1,5),
    (.237,7.619,24.693,-6.277,328,0,-3),
    (.388,7.927,27.013,-5.998,371,4,7),
    (.461,7.393,24.157,-6.743,321,2,5),
    (.572,5.741,18.318,-8.017,270,-4,1),
    (.614,6.021,18.453,-7.191,274,-4,3),
    (.743,7.317,18.717,-6.139,243,-2,7),
)
# Ground-bearing socket, tool length, depth and lowest brass or reed allowance.
FLOOR={(MASTER,1):(18.593,-.837,.114),(NOBLE,-1):(17.94,-.557,.087),
       (WATCH,1):(16.031,-1.12,.096),(SWEEP,-1):(21.59,-1.239,.249)}


def mix(a,b,t):
    return tuple(x+(y-x)*t for x,y in zip(a,b))


def sample(track,t):
    start=0
    previous=(0,0,0)
    for key,value in track.items():
        end=float(key)
        if t<=end:return mix(previous,value,(t-start)/(end-start)) if end>start else value
        start=end
        previous=value
    return previous


def shift(a,joint,t,kind='rotation'):
    return sample(a.tracks.get(joint,{}).get(kind,{}),t*a.seconds)


def apply(m,v):
    return tuple(sum(x*y for x,y in zip(row,v)) for row in m)


def interpolate(t,frames):
    for (t0,*begin),(t1,*end) in zip(frames,frames[1:]):
        if t<=t1:
            u=(t-t0)/(t1-t0)
            return mix(begin,end,u*u*(3-2*u))
    return frames[-1][1:]


def continuous(a,joint,keys):
    out={}
    last=None
    for t,angles in sorted(keys.items()):
        if last:
            def near(v):return tuple(x+(y-x+180)%360-180 for x,y in zip(last,v))
            x,y,z=angles
            angles=min((near(angles),near((x+180,180-y,z+180))),
                       key=lambda p:sum((x-y)**2 for x,y in zip(last,p)))
        out[t]=angles
        last=angles
    a.tracks.setdefault(joint,{}).pop('rotation',None)
    a.rot(joint,out)


def cuff(a,s,side):
    name='drape_'+side
    result={}
    for i in range(17):
        t=i/16
        upper=matrix(shift(a,'arm_'+side,t))
        body=matrix(shift(a,'body',t))
        follow=shift(a,'arm_'+side,max(0,t-.109/a.seconds))[0]
        lag=follow-shift(a,'arm_'+side,t)[0]
        hang=matrix((3+.27*lag+2.671*sin(2*pi*t+s*.21),0,s*4.811))
        result[t]=angles(product(transpose(product(body,upper)),hang))
    continuous(a,name,result)


def level(a,t,hand,world,job,s):
    x,y,z=hand
    length,dz,allowance=FLOOR[job,s]
    torso=matrix(shift(a,'body',t))
    if job==SWEEP:
        allowance+=4.87*abs(sin(radians(world[2])))+2.67*abs(sin(radians(world[0])))
    rise=shift(a,'root',t,'position')[1]
    target=matrix(world)
    foot=apply(target,(0,-length,dz))
    height=14.18
    y=height+(allowance-rise-height-foot[1]-torso[1][0]*x-torso[1][2]*z)/torso[1][1]
    return (x,y,z),angles(product(transpose(torso),target))


# The register opens with its paper facing up. In the interval below
# the left arm follows a pen stroke in the coordinate frame of the
# actual right-hand leaf. The last column is distance above the page.
STROKE=(
    (.176,-4.289,2.807,1.387),(.252,-4.173,2.696,.027),
    (.307,-3.962,3.222,.024),(.351,-3.841,2.318,.037),
    (.394,-3.487,2.871,.031),(.439,-3.296,2.574,.029),
    (.467,-3.097,2.821,.024),(.517,-2.914,2.394,.029),
    (.557,-2.624,2.731,.031),(.601,-2.211,2.337,.039),
    (.66,-1.718,2.731,.029),(.738,-1.817,3.791,1.369))


def nib(t):
    right=POSES[DESK][3]
    book=interpolate(t,[(0,*right[0],*right[2]),*WORK[DESK,1],(1,*right[0],*right[2])])
    x,y,d=interpolate(t,STROKE)
    # The exposed paper sits 1.168 units behind the outer hinge.
    # Subtract the .24-unit offset from the grip to model origin.
    offset=apply(matrix((0,24,-7)),(x,y-.063,1.169+d))
    on_leaf=(offset[0],offset[1]+.063,offset[2]-1.558)
    mark=apply(matrix(book[3:]),on_leaf)
    tool=(2.84-7.83*t,-5.21,21.1+3.38*sin(t*21))
    tip=apply(matrix(tool),(.273,-3.446,-.921))
    base=tuple(book[i]+mark[i]-tip[i] for i in range(3))
    return (*base,*tool)


def write(t,rest):
    start,end=STROKE[0][0],STROKE[-1][0]
    if t<start:
        return interpolate(t,((0,*rest),(.088,-5.217,22.617,-6.361,9,-12,19),
                              (start,*nib(start))))
    if t>end:
        return interpolate(t,((end,*nib(end)),(.832,-4.291,24.277,-6.972,5,-9,27),
                              (.924,-6.967,21.338,-5.743,10,-12,21),(1,*rest)))
    return nib(t)


def direct(a,f,s,side,name):
    job=f.job
    work=name=='work'
    ground=(job,s) in FLOOR
    writing=job==DESK and work
    bowl=job==HERB and s==1
    cargo=job in (BAKER,MARKET)
    guided=WORK.get((job,s)) if work else None
    if name=='repair' and job==MASON and s==1:guided=REPAIR
    if not (cargo or ground or guided or writing or bowl):return False
    hand=(TIDE[f.v-1] if job==SAILOR and f.v else POSES[job][3:])[int(s<0)]
    initial,pole,tool=hand
    rest=(*initial,*tool)
    frames=[(0,*rest),*(guided or []),(1,*rest)]
    if name=='repair':
        # The rapid repair cycle starts at the low guard and returns there.
        frames[0]=(0,7.117,16.163,-4.341,204,2,6)
        frames[-1]=(1,*frames[0][1:])
    times={i/16 for i in range(17)}
    times.update(frame[0] for frame in frames)
    if writing:
        times.update(frame[0] for frame in (*STROKE,*WORK[DESK,1]))
        times.update((.088,.832,.924))
        times.update(i/64 for i in range(11,49))
    for joint in (('apples','loaves') if cargo else ('body',)):
        for track in a.tracks.get(joint,{}).values():
            times.update(min(1,float(t)/a.seconds) for t in track)
    names=('arm_'+side,'fore_'+side,'grip_'+side)
    curves=[{}, {}, {}]
    for t in sorted(times):
        v=write(t,rest) if writing and s<0 else interpolate(t,frames)
        palm=v[:3]
        orient=v[3:]
        if cargo:
            basket='loaves' if job==BAKER else 'apples'
            rot=matrix(shift(a,basket,t))
            offset=shift(a,basket,t,'position')
            p=apply(rot,(initial[0],0,0))
            palm=(p[0]+offset[0],initial[1]+p[1]+offset[1],initial[2]+p[2]+offset[2])
        if bowl:orient=angles(product(transpose(matrix(shift(a,'body',t))),matrix(orient)))
        if ground:palm,orient=level(a,t,palm,orient,job,s)
        x,y,z=palm
        # Keep the wrist inside the elbow arc if a heavy tip is planted
        # during a deep bow. Only reduce horizontal reach.
        span=hypot(x-s*f.shoulder,z-.12)
        height=y-TOP
        maximum=9.869
        if hypot(span,height)>maximum:
            y=max(TOP-maximum+.03,min(TOP+maximum-.03,y))
            k=(maximum**2-(y-TOP)**2)**.5/max(.01,span)
            palm=(s*f.shoulder+(x-s*f.shoulder)*k,y,(z-.12)*k+.12)
        for poses,v in zip(curves,reach(f,s,(palm,pole,orient))):
            poses[t]=v
    for joint,keys in zip(names,curves):
        continuous(a,joint,keys)
    return True


def settle(a,base,side):
    # Keep authored one-hand actions. Gestures that initially keyed a
    # neutral rest now start and end with the trade's own carriage.
    for part in ('arm_','fore_','grip_'):
        key=part+side
        track=a.tracks.get(key,{}).get('rotation',{})
        if not track:continue
        keys={}
        small=max(max(v[j] for v in track.values())-min(v[j] for v in track.values())
                  for j in range(3))<4
        for time,value in track.items():
            t=min(1,float(time)/a.seconds)
            if small:
                delta=tuple(x-y for x,y in zip(value,next(iter(track.values()))))
                keys[t]=tuple(v+d for v,d in zip(base[key],delta))
            else:
                keys[t]=mix(base[key],value,min(1,t*5.156,(1-t)*5.156))
        continuous(a,key,keys)


def apron(a,f,name):
    # The upper bib moves with the chest. The lower leather hangs from
    # the waist, lifted by the advancing knee. Balance the underlayer
    # separately so it does not kick backward during a downward blow.
    times={i/16 for i in range(17)}
    for key in ('body','leg_right','leg_left'):
        times.update(float(t)/a.seconds for t in a.tracks.get(key,{}).get('rotation',{}))
    cloth={}
    hem={}
    for t in times:
        bend,turn,roll=shift(a,'body',t)
        old,twist,lean=shift(a,'hem',t)
        lead=max(shift(a,'leg_'+side,t)[0] for s,side in SIDES)
        advance=max(0,lead-5) if name=='walk' else 0
        open_side=.684 if f.job==MASON else .488
        give=.644 if f.job==SMITH else .816
        cloth[t]=(1.271+give*advance-.958*bend,-turn*open_side,-.376*roll)
        hem[t]=(.319*old-.914*bend,.42*twist-.23*turn,.518*lean-.267*roll)
    continuous(a,'work_apron',cloth)
    continuous(a,'hem',hem)


def fit(p,f):
    base,stance=offsets(f)
    c=p.rig.clips['animation.'+p.role+'.idle']
    stand(c,*stance)
    for joint,render in base.items():
        if joint in ('head','body'):
            set_pose(c,joint,render,(1.039,1.528,.861),.117*(f.job+f.v))
        else:set_pose(c,joint,render)
    for key,a in p.rig.clips.items():
        name=key.split('.')[-1]
        if name=='walk':
            from folk_street_walk import walking
            walking(a,f)
            continue
        if name in ('work','greet','talk','repair'):
            stand(a,*stance)
        if name in ('study','drink','lunch','row'):
            for d in a.tracks['root']['position'].values():
                d[1]=round(d[1]-2.84,5)
        if name in ('idle','work','greet','talk','repair'):
            for s,side in SIDES:
                if not direct(a,f,s,side,name) and name!='idle':
                    settle(a,base,side)
        if f.job in (SMITH,MASON) and name in ('idle','work','greet','talk','repair'):
            apron(a,f,name)
        if f.job==CLERIC:
            for s,side in SIDES:
                if name=='sleep':set_pose(a,'drape_'+side,(-7,s*17,-s*5))
                else:cuff(a,s,side)
