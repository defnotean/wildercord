"""A blink travels over the eye's real corneal profile. The outside of
the lid is fur and the edge remains a thin dark lash. Each shrine's
sentinel differentially tenses and relaxes before its own casts.
"""
from math import sin,cos,hypot
from rig_art import SIDES,add
from encounter_sculpture import cross,taper
from beast_steps import angles,apply,difference,product,transpose
from giant_steps import at,surface


def lid(skull,s,n,kind,y,z,profile):
    joint=skull.joint('lid_'+n,4*s,y+1.14,z+4.57)
    cover=[]
    rim=[]
    for i,(a,b,c,h) in enumerate(profile):
        w=a+(-.34 if i==0 else .36 if i==4 else 0)
        top=y+b+h*.5+.94
        edge=y+b-.42*h+.11
        depth=z+c-.96
        cover.append((w,(top+edge)*.5,depth,top-edge,.76,.22))
        rim.append((s*w,edge,depth-.24,.31,.42))
    cross(joint,'shade' if kind=='kuro' else 'coat',s,*cover)
    taper(joint,'night',*rim)


def close_eyes(c,kind,mode):
    for side,n in SIDES:
        eye='lid_'+n
        if mode=='die':
            values={0:72,.23:57,.39:11,.53:0,1:0}
        elif mode=='open':
            values={0:72,.32:61,.51:13,.56:0,.61:1,.76:49,1:72}
        elif mode=='idle':
            center={'freya':.62,'kuro':.73,'yuki':.38}[kind]
            speed={'freya':.059,'kuro':.037,'yuki':.046}[kind]
            k=center+side*.0023
            values={0:72,k-speed:72,k-speed*.44:11,k-.007:0,k+.008:0,
                    k+speed*.51:33,k+speed*1.26:72,1:72}
        elif mode=='walk':
            values={0:72,.21:63,.41:72,.59:61,.79:72,1:72}
        else:
            # Narrow the eyes while assessing the line of a strike. Open
            # before release and keep vision clear through the hit.
            load={'freya':27,'kuro':19,'yuki':24}[kind]
            values={0:72,.29:load+side,.39:load,.47:49,.52:72,.69:72,.87:44,1:72}
        c.rot(eye,{t:(a,0,0) for t,a in values.items()})
        # As it rolls under the brow the lid retracts into the skull.
        # Keep both the dark rim and its fur below the head silhouette.
        c.move(eye,{t:(0,-.059*a,.067*a) for t,a in values.items()})


def arrange(r,kind):
    points={name:tuple(surface(j)) for name,j in r.joints.items()}
    for name,c in r.clips.items():
        mode=name.split('.')[-1]
        if kind=='odie':
            for s,n in SIDES:
                eye='smile_'+n
                if mode in ('idle','walk'):
                    c.sway(eye,(1.3,0,s*3.34),.21*s)
                    c.sway(eye,(0,.21,0),.21*s,move=True)
                else:
                    c.attack(eye,(0,0,s*4.67),(0,0,-s*7.33))
                    c.attack(eye,(0,.31,0),(0,-.29,0),move=True)
        else:close_eyes(c,kind,mode)
        if kind=='kuro':
            # The crescent pins the outer fold so it sits clear of his face.
            c.rot('crescent',{0:(0,34,0),1:(0,34,0)})
        if mode not in ('idle','walk') or kind=='kuro':
            action(c,kind,mode,points)


def lift(turn,amount):
    return apply(transpose(turn),(0,amount,0))


def height(frame,points):
    turn,offset=frame
    a,b,c=turn[1]
    return offset[1]+min(a*x+b*y+c*z for x,y,z in points)


def off_floor(name,pending,pose,base,clearance):
    # Transport an entire hanging accessory around its actual suspension
    # point. All its links keep their length. The lowest point selects the
    # fold, so the distal end of a ribbon cannot sweep through a step.
    turn,parent=pose(name)
    at=add(apply(turn,pending[name][0]),parent)
    rows=[]
    for part in pending[name][1]:
        r,p=pose(part)
        for v in pending[name][2][part]:
            rows.append(difference(add(apply(r,v),p),at))
    x,_,z=min(rows,key=lambda v:v[1])
    h=hypot(x,z)
    target=clearance-base-at[1]
    if min(v[1] for v in rows)>target or h<.03:return turn
    u,w=x/h,z/h
    section=[(a*u+c*w,b) for a,b,c in rows]
    low,high=0.,1.43
    for i in range(12):
        f=.5*(low+high)
        a,b=sin(f),cos(f)
        if min(y*b+d*a for d,y in section)>=target:
            high=f
        else:low=f
    a,b=sin(high),cos(high)
    result=((1+(b-1)*u*u,-a*u,(b-1)*u*w),
            (a*u,b,a*w),((b-1)*w*u,-a*w,1+(b-1)*w*w))
    return product(result,turn)


def phase_keys(mode):
    # Include the discontinuities in velocity, especially at a hard
    # landing. Times are fractions prior to the common strike marker.
    points={0,.071,.14,.21,.256,.29,.31,.3416,.39,.44,.47,.482,.494,
            .506,.518,.53,.54,.55,.56,.581,.599,.62,.643,.666,.69,.71,.73,
            .75,.771,.792,.816,.84,.8416,.87,.91,.96,1}
    if mode=='die':
        points.update(.47+i*.0025 for i in range(37))
        points.update(i/48 for i in range(49))
    return sorted(points)


def action(c,kind,mode,points):
    """Plant the loaded forefoot and heels, let an intended hop rise
    freely, and transfer weight to the body during a roll or a crouch.
    Fields still use the server's original contacts and travel.
    """
    limbs={stem+n:(stem+n,end+n) for s,n in SIDES for stem,end in [('arm_','toe_'),('leg_','heel_')]}
    limb_names={v for names in limbs.values() for v in names}
    tail=tuple(k for k in points if k.startswith('tail_'))
    hang={}
    if kind=='kuro':
        for s,n in SIDES:
            for j in range(2):
                key=n+'_cloak_'+str(j)
                hang[key]=(c.rig.joints[key].point,(key,n+'_silk_'+str(j)),points)
    if kind=='odie' and mode!='die':
        # Neither fringe should carry the weight of the cat when his
        # shoulders dip. Turn around each real tie and keep the braid.
        for s,n in SIDES:
            key='robe_'+n
            hang[key]=(c.rig.joints[key].point,(key,),points)
    hanging={v for _,names,_ in hang.values() for v in names}
    body=[k for k,p in points.items() if p and k not in hanging|limb_names and k not in tail]
    times=[i/32 for i in range(33)] if c.data['loop'] else phase_keys(mode)
    roll=mode=='die'
    turns={key:{} for key in hang}
    first={}
    # Relieve the billowing silk before applying weight to the paws.
    for t in times:
        f=at(c,t)
        for key,(_,names,_) in hang.items():
            parent=f(c.rig.joints[key].data['parent'])[0]
            rot=f(key)[0]
            if min(height(f(v),points[v]) for v in names)<.31:
                rot=off_floor(key,hang,f,0,.33)
            turns[key][t]=angles(product(transpose(parent),rot))
    for key,values in turns.items():
        c.tracks[key].pop('rotation')
        c.rot(key,values)
    if c.data['loop']:return
    legs={k:{} for k in limbs}
    root={}
    for t in times:
        f=at(c,t)
        support=min(height(f(n),points[n]) for n in [*body,*hanging])
        cloud=min(height(f(n),points[n]) for n in tail)
        soles={key:min(height(f(n),points[n]) for n in names) for key,names in limbs.items()}
        floor=min(soles.values())
        if roll:
            gap=.37-min(support,floor,cloud)
        else:
            gap=max(0,.27-support,.28-floor-2.7,.32-cloud-1.9)
        x,y,z=f('root')[1]
        root[t]=(x,y+gap,z)
        first[t]=lift(f('hips')[0],max(0,.28-cloud-gap))
        for key,h in soles.items():
            shoulder=f(c.rig.joints[key].data['parent'])[0]
            legs[key][t]=lift(shoulder,max(0,.28-h-gap))
    c.tracks['root'].pop('position')
    c.move('root',root)
    for k,v in {'tail_0':first,**legs}.items():
        if any(any(q) for q in v.values()):c.move(k,v)
