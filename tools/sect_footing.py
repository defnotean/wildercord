"""Planted resting postures. Only the lower body and the cloth which
lies across it are fitted here. This pass never samples or modifies a
partner exchange, practice form, action socket or weapon."""
from math import acos, degrees
from folk_motion import matrix, product
from sect_anatomy import HIGH, HIP, KNEE, BOOT, angles, transpose
from rig_art import SIDES


# Heel separation, right lead (signed), right and left turn-out, habitual
# carry of weight. The two teachers already have individual standing poses.
STANCES = (
    (3.72, 1.21, 16, 12, .19),
    (3.07, -1.47, 9, 16, -.34),
    (3.87, .93, 19, 14, .34),
    (2.85, 2.58, 6, 23, -.17),
    (2.64, -.28, 12, 12, .01),
    (3.59, -1.77, 24, 9, .36),
    (3.22, -.48, 17, 6, -.53),
    (3.02, 1.54, 17, 31, .26),
    (3.19, 1.25, 7, 19, -.13),
    (4.12, 1.88, 18, 27, .39),
    (3.29, -1.38, 26, 11, -.28),
    (3.28, -.63, 23, 9, .42),
    (3.93, 1.93, 16, 32, .28),
    (2.83, .84, 10, 13, -.09),
    (3.39, -1.61, 18, 17, .21),
    (3.81, 2.02, 15, 25, -.27),
)


def add(a,b):return tuple(x+y for x,y in zip(a,b))
def minus(a,b):return tuple(x-y for x,y in zip(a,b))
def mul(m,v):return tuple(sum(x*y for x,y in zip(row,v)) for row in m)
def relative(old,new):return angles(product(transpose(old),new))


def skin(box):
    """Actual bevel vertices including sloped hems, cuffs and soles."""
    x,y,z=box['origin']
    w,h,d=box['size']
    if 'wildercord_sections' in box:
        for j,(u,v,a,b,r,up,down) in enumerate(box['wildercord_sections']):
            a/=2
            b/=2
            for i,k in ((a-r,-b),(r-a,-b),(-a,r-b),(-a,b-r),
                        (r-a,b),(a-r,b),(a,b-r),(a,r-b)):
                yield x+w/2+u+i,y+j*h+i*up+k*down,z+d/2+v+k
    else:
        for j in range(8):
            yield x+w*(j&1),y+h*((j>>1)&1),z+d*((j>>2)&1)


def contours(part):
    for box in part.boxes:
        if 'rotation' in box:
            turn=matrix(box['rotation'])
            pin=box['pivot']
            for v in skin(box):yield minus(add(pin,mul(turn,minus(v,pin))),part.point)
        else:
            for v in skin(box):yield minus(v,part.point)


def support(points,frame):
    x,y,z=frame[1]
    return max((-(a*x+b*y+c*z) for a,b,c in points),default=0)


def turn(pitch,yaw):return product(matrix((0,yaw,0)),matrix((pitch,0,0)))


def replace(a,part,track,move=False):
    channel='position' if move else 'rotation'
    a.tracks.get(part,{}).pop(channel,None)
    a.keys(part,track,channel)


def divisions(p,i):
    """One existing cut, two hinges. Open its embroidered front over
    the knees while the inner weight of the train rests behind them.
    The neutral pose keeps the same cloth surfaces in the same place."""
    if i not in (7,8,11,18):return
    rear=p.skirt
    front=rear.joint('lap_panel',*rear.point)
    for cube in tuple(rear.boxes):
        if 'rotation' in cube:
            r=matrix(cube['rotation'])
            pin=cube['pivot']
            north=max(add(pin,mul(r,minus(v,pin)))[2] for v in skin(cube))
        else:
            north=max(v[2] for v in skin(cube))
        if north<-.95:
            rear.boxes.remove(cube)
            front.boxes.append(cube)
    assert len(rear.boxes)>2 and len(front.boxes)>7
    # Match the original perimeter. The old cut was solid all the way
    # through. Folding it backwards showed a large rectangular base.
    # Four narrow sections preserve the outline and the woven UVs.
    sides=rear.joint('lap_gusset',*rear.point)
    from rig_art import vector
    for cube in tuple(rear.boxes)[:2 if i==18 else 1]:
        rear.boxes.remove(cube)
        for s in (-1,1):
            for horizontal in (True,False):
                rims=[]
                for u,v,w,d,r,a,b in cube['wildercord_sections']:
                    if horizontal:
                        rims.append(vector((u,v+s*(d*.5-.664*r),w-.68*r,1.328*r,.66*r,a,b)))
                    else:
                        rims.append(vector((u+s*(w*.5-.824*r),v,r*1.648,d-1.906*r,r*.089,a,b)))
                layer=front if s==-1 else rear
                if not horizontal:layer=sides
                layer.boxes.append({**cube,'wildercord_sections':rims})
    if i in (8,11):
        # These two old, closed layers hid a missing upper trouser leg.
        # Provide a narrow lining between each hip and wrapped shin.
        from carving import bands, ring, strip
        for s,side in SIDES:
            a=p.rig.joints['leg_'+side]
            x=HIP*s
            bands(a,['oath', 'ink', 'ink'],
                ring(6.23,2.836,3.042,.649,x),
                ring(6.79,3.197,3.509,.683,x),
                ring(9.51,3.689,4.042,.811,x,-.105),
                ring(15.619,2.918,3.48,.649,x*.89),
                north='linen')
            strip(a,'oath',(x+s*1.12,6.51,-.88),
                  (x+s*.698,14.29,-1.219),.427,.47)


def folded(a,i):
    """Rest the insteps and the first of the two lower pleats on the
    floor. Solve around the individual cut of the trousers. A long hem
    needs the thigh closer to the horizontal than a close-fitting boot."""
    joints=a.rig.joints
    height=7.58+(i*7%5)*.184
    replace(a,'root',{0:(0,height-HIGH,0)},True)
    for s,side in SIDES:
        leg='leg_'+side
        shin='shin_'+side
        boot='foot_'+side
        sole=turn(-108-(i*7+s*3)%13,s*(3+i%6))
        foot=support(tuple(contours(joints[boot])),sole)+.032
        thigh=tuple(contours(joints[leg]))
        calf=tuple(contours(joints[shin]))
        spread=-(9+(i+s*3)%8)*s
        def pose(angle):
            upper=turn(angle,spread)
            knee=height-(HIGH-KNEE)*upper[1][1]
            d=max(-1,min(1,(knee-foot)/(KNEE-BOOT)))
            lower=turn(-degrees(acos(d)),spread*.27)
            clearance=min(height-support(thigh,upper),knee-max(1.21,support(calf,lower)))
            return clearance,upper,lower
        # The lowest safe knee allows both hips to settle back between
        # the heels. The tip of the shoe stays in contact throughout.
        lo,hi=13,83
        for _ in range(17):
            mid=(lo+hi)*.5
            if pose(mid)[0]<.058:lo=mid
            else:hi=mid
        gap,upper,lower=pose(hi)
        assert gap>.043,(i,side,gap)
        for bone,origin in ((leg,angles(upper)),(shin,relative(upper,lower)),(boot,relative(lower,sole))):
            replace(a,bone,{0:origin})


def drowse(a,i):
    """One knee higher under the relaxed hand. The other heel stretches
    forward, instead of crossing both ankles in the air."""
    from math import atan2, hypot
    height={17:7.41,7:4.59,13:4.59,12:3.02,14:3.431,15:3.38,16:3.25}.get(i,2.67+(i*5%4)*.117)
    replace(a,'root',{0:(0,height-HIGH,0)},True)
    for s,side in SIDES:
        high=(s>0)==(i%2==0)
        pitch=6 if high else 23+i%5
        yaw=-(8+(i*3+s)%7)*s
        boot='foot_'+side
        shoe=matrix((pitch,yaw,0))
        foot=support(tuple(contours(a.rig.joints[boot])),shoe)+.041
        # In the extended sitting position the shin points forward,
        # beyond the usual travel pole. Keep its fold in the same
        # plane as the toe, with a separate knee height for each leg.
        x=s*(1.71+.114*(i%7))
        z=(8.83 if high else 11.751)-.113*(i%3)
        if i in (7,8,11,13,18):
            # The hand can settle on a little bend, while both knees
            # remain inside the embroidered apron.
            z=11.798 if high else 12.541
        if i in (14,15,20):
            # The apron falls between the knees. Leave room for it
            # when settling back with the weight on the lower arm.
            spread_high={14:4.477,15:4.589,20:4.376}
            spread_low={14:4.109,15:5.037,20:4.818}
            x=s*(spread_high if high else spread_low)[i]
            z=10.792 if high else 11.864
        reach=hypot(x,z)
        spread=degrees(atan2(-x,z))
        down=height-foot
        length=hypot(reach,down)
        a1,a2=HIGH-KNEE,KNEE-BOOT
        if length>=a1+a2:
            reach=((a1+a2-.057)**2-down**2)**.5
            length=hypot(reach,down)
        line=degrees(atan2(reach,down))
        def angle(h,k):
            return degrees(acos((h*h+length*length-k*k)/(2*h*length)))
        upper=turn(line+angle(a1,a2),spread)
        lower=turn(line-angle(a2,a1),spread)
        replace(a,'leg_'+side,{0:angles(upper)})
        replace(a,'shin_'+side,{0:relative(upper,lower)})
        replace(a,boot,{0:relative(lower,shoe)})


def planted(a,i,stalk):
    from sect_stride import ground
    span,step,open_r,open_l,lean=STANCES[i]
    if stalk:
        # Keep the low shoulder and the height of the held weapon. Bend
        # at both knees with the rear heel rotated behind the body.
        step=4.72+.18*step
        marks=[(0,(0,-2,0),{
            1:(span+.51,0,-step,-8-.42*open_r,0),
            -1:(-span-.68,0,4.21+lean,18+.54*open_l,0)})]
    else:
        feet={1:(span,0,-step,-open_r,0),-1:(-span,0,step*.73,open_l,0)}
        marks=[(0,(lean,-.46-.057*abs(step),-.19*step),feet)]
    ground(a,marks)


def posture(clip,i,name):
    if name=='vigil':folded(clip,i)
    elif name=='doze':drowse(clip,i)
    elif name=='stalk':planted(clip,i,True)
    elif i<len(STANCES) and 'leg_right' in clip.tracks and 'shin_right' not in clip.tracks:
        planted(clip,i,False)
    if name in ('vigil','doze') or i in (7,8,11) or i==17 and name=='idle':
        lap(clip,i,name)


def lap(a,i,name):
    """Lay the split folds over the thighs. The longer tails and loose
    sleeves lie behind the wearer. Resolve the complete motion once at
    authoring time and use the least required opening throughout it."""
    from sect_court_pose import sample
    seated=name in ('vigil','doze')
    low=name=='doze'
    parts=a.rig.joints
    # The long central train is backed with its own underskirt. Keep
    # that panel behind the knees while the front leaf rests forward.
    wanted={'hem':(-1 if i in (7,8,11,13,17,18) and seated else 1,57 if low else 33 if seated else 0),
            'cape':(-1,46 if low else 29 if seated else 0)}
    if 'lap_panel' in parts:
        wanted['lap_panel']=(1,73 if low else 37 if seated else 31 if name=='stalk' else 0)
        wanted['lap_gusset']=(-1,54 if low else 35 if seated else 0)
    if i==13 and seated:
        wanted.update(silk_front=(1,68 if low else 56),silk_back=(-1,68 if low else 58))
    if seated:
        for joint in ('belt_ribbon','long_knot','dried_herb','dry_tie','lantern','book_knot',
                      'white_knot','belt_tail_0','belt_tail_1','seal','key','flask','rank_tie'):
            wanted[joint]=(1,0)
        for joint in ('hanging_1','hanging_-1','linen_cuff_l','linen_cuff_r',
                      'linen_cuff','silk_right','silk_left','sweep_east','braid_west',
                      'braid_east','elder_ribbon','west_wind'):
            wanted[joint]=(-1,0)
        if i==17:wanted['fall']=(-1,0)
        if i==18:
            replace(a,'cape',{0:(0,0,0)})
            wanted['belt_tie']=(-1,0)
        wanted['pack']=(-1 if i==16 else 1,0)
    frames=16 if seated else 10
    times=tuple(k/frames for k in range(frames+1))
    def skip(k):
        if k in wanted:return False
        return not any(n in chain.get(k,()) for n in wanted)
    chain={k:[] for k in parts}
    for k,j in list(parts.items())[::-1]:
        if 'parent' in j.data:
            v=chain[j.data['parent']]
            v.append(k)
            v.extend(chain[k])
    # Locations and rotations already computed for a parent can be
    # reused by every hanging sash rooted beneath it.
    poses={}
    upright=matrix((0,0,0))
    for k,j in parts.items():
        if skip(k):continue
        origins=[]
        parents=[]
        course=[]
        for idx,u in enumerate(times):
            base=u*a.seconds
            if 'parent' in j.data:
                parent=j.data['parent']
                origin,previous=poses[parent][idx]
                delta=minus(j.point,parts[parent].point)
            else:
                origin,previous,delta=(0,0,0),upright,j.point
            pos=add(delta,sample(a,k,base,'position'))
            origins.append(add(origin,mul(previous,pos)))
            parents.append(previous)
            course.append(product(previous,matrix(sample(a,k,base))))
        if k in wanted and j.boxes:
            sign,minimum=wanted[k]
            rim=tuple(contours(j))
            top=min(o[1] for o in origins)
            safe=min(o[1]-support(rim,r) for o,r in zip(origins,course))
            force=(seated and k in ('hem','cape','silk_front','silk_back','lap_panel','lap_gusset')
                   or name=='stalk' and k=='lap_panel')
            if force or safe<.13:
                if not seated and not force:
                    # Lift the skirt only by the part that touched the
                    # floor. Turning the whole garment would expose the
                    # underside when a standing wearer breathes.
                    from sect_court_silk import thin
                    rise=.165-safe
                    if k=='hem' and 'lap_panel' in parts:
                        # Its other two leaves share the waist seam.
                        for key in ('lap_panel','lap_gusset'):
                            other=tuple(contours(parts[key]))
                            rise=max(rise,max(.165+support(other,r)-o[1]
                                              for o,r in zip(origins,course)))
                    positions={}
                    for idx,u in enumerate(times):
                        delta=mul(transpose(parents[idx]),(0,rise,0))
                        positions[u]=add(sample(a,k,u*a.seconds,'position'),delta)
                        origins[idx]=add(origins[idx],(0,rise,0))
                    replace(a,k,thin(positions,.012),True)
                    poses[k]=list(zip(origins,course))
                    continue
                # Scan the actual silhouette, including tabs which run
                # farther down than the longest side of the base cut.
                def clear(deg):return top-support(rim,turn(sign*deg,0))
                bend=minimum
                while bend<92 and clear(bend)<.28:bend+=2
                if bend>91 and clear(bend)<.12:
                    # A tassel can lie on either side of the lap.
                    bend=max(range(45,128),key=clear)
                course=[]
                for u in times:
                    yaw=sample(a,'body',u*a.seconds)[1]
                    course.append(turn(sign*bend,yaw*.62))
                replace(a,k,{u:relative(pr,r) for u,pr,r in zip(times,parents,course)})
        poses[k]=list(zip(origins,course))
    if i==13 and seated:
        # The two lengths of the belt pendant share a single end. Let
        # both fold onto the lap without letting the lower charm fall.
        roots=poses['fine_trim']
        heading=angles(poses['silk_front'][0][1])[0]
        upper=turn(heading+4,4)
        lower=turn(heading-5,6)
        delta=minus(parts['silk_knot'].point,parts['pendant'].point)
        replace(a,'pendant',{u:relative(p,upper) for u,(_,p) in zip(times,roots)})
        replace(a,'silk_knot',{u:relative(p,lower) for u,(_,p) in zip(times,roots)})
        replace(a,'silk_knot',{u:minus(mul(transpose(p),mul(upper,delta)),delta)
                              for u,(_,p) in zip(times,roots)},True)


def arc(begin,end):
    """The same ZYX shortest arc as the renderer. Re-express each
    intermediate frame in local Euler angles only when writing it."""
    from math import cos, radians, sin
    def q(turn):
        x,y,z=(radians(a)*.5 for a in turn)
        a,b,c=cos(x),cos(y),cos(z)
        g,h,j=sin(x),sin(y),sin(z)
        return c*b*a+j*h*g,c*b*g-j*h*a,c*h*a+j*b*g,j*b*a-c*h*g
    first,last=q(begin),q(end)
    dot=sum(a*b for a,b in zip(first,last))
    if dot<0:last=tuple(-a for a in last)
    theta=acos(min(1,abs(dot)))
    if theta<1e-7:return lambda t:matrix(begin)
    def at(t):
        left=sin(theta*(1-t))/sin(theta)
        right=sin(theta*t)/sin(theta)
        w,x,y,z=(a*left+b*right for a,b in zip(first,last))
        return ((1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)),
                (2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)),
                (2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)))
    return at


def entrances(rig,i):
    """One short descent per resting pose shared by every house. The
    same frames played in reverse let a pupil get back to their feet."""
    clips={k.rsplit('.',1)[-1]:c for k,c in rig.clips.items()}
    # The court's pleat forecast calls the stride pass with only the
    # tracks of a single isolated pose.
    if not {'idle','vigil','doze'}<=clips.keys():return
    for name,last in (('fold','vigil'),('sit','doze')):
        entry(rig.clip(name,.6),i,clips['idle'],clips[last])


def entry(clip,i,start,end):
    from sect_court_pose import sample
    from sect_court_silk import thin
    from rig_art import ZERO
    parts=clip.rig.joints
    rotations={}
    offsets={}
    route={}
    bones=set()
    rims={}
    support_parts=('leg_right','leg_left','shin_right','shin_left','foot_right','foot_left')
    for k,j in parts.items():
        if k.startswith('kit_') or j.data.get('parent') not in bones and 'parent' in j.data:continue
        bones.add(k)
        if j.boxes and min(b['origin'][1] for b in j.boxes)<18:
            rims[k]=tuple(contours(j))
        channels=start.tracks.get(k,{}).keys()|end.tracks.get(k,{}).keys()
        rotation=arc(sample(start,k,0),sample(end,k,0))
        if 'rotation' in channels:rotations[k]={}
        first=sample(start,k,0,'position')
        last=sample(end,k,0,'position')
        if 'position' in channels or k=='hem':offsets[k]={}
        # A quiet lead from one knee, then the other. The cloth must
        # start opening beforehand so its edge never passes below the
        # stone. Keep both inclinations at either end of the arc.
        advance=0
        if k in support_parts:
            advance=.071 if k.endswith('right')==(i%2==0) else -.071
        elif k in ('hem','lap_panel','lap_gusset','cape','silk_front','silk_back','pack'):
            advance=.238
        elif k in ('body','head'):advance=.089
        route[k]=rotation,first,last,advance
    def ease(t):
        return t*t*(3-2*t)
    upright=matrix(ZERO)
    for frame in range(33):
        u=frame/32
        world={}
        lift=foot=hem=-100
        for k,(rotation,first,last,advance) in route.items():
            t=ease(u+4*advance*u*(1-u))
            j=parts[k]
            local=rotation(t)
            shift=tuple(x+t*(y-x) for x,y in zip(first,last))
            if k in rotations:rotations[k][u]=angles(local)
            if k in offsets:offsets[k][u]=shift
            parent=j.data.get('parent')
            pos,basis=world.get(parent,(ZERO,upright))
            origin=minus(j.point,parts[parent].point) if parent else j.point
            pos=add(pos,mul(basis,add(origin,shift)))
            orientation=product(basis,local)
            world[k]=pos,orientation
            if k in rims:
                correction=support(rims[k],orientation)-pos[1]
                if k in support_parts:foot=max(foot,correction)
                elif k=='hem':hem=correction
                else:lift=max(lift,correction)
        if 0<u<1:
            # Settle on the moving support point even when one heel
            # lifts. Leave a hairline between interpolated samples.
            correction=max(lift,foot)+.024
            if hem+.073>correction:
                # A stiff embroidered rim brushes the floor earlier
                # than the heel. Gather just that extra length at the
                # waist instead of raising the wearer off the ground.
                parent=parts['hem'].data['parent']
                rise=(0,hem+.073-correction,0)
                offset=mul(transpose(world[parent][1]),rise)
                offsets['hem'][u]=add(offsets['hem'][u],offset)
            offsets['root'][u]=add(offsets['root'][u],(0,correction,0))
    for k,frames in rotations.items():
        clip.rot(k,thin(frames,.025 if k in support_parts else .22))
    for k,frames in offsets.items():
        if any(v!=ZERO for v in frames.values()):
            clip.move(k,thin(frames,.006 if k in ('root','hem') else .02))
