"""Event-leader bootwork. Keep the attacking axe and hands in grip space."""
from math import sin,cos,pi
from beast_steps import matrix,apply,difference,transpose,product
from giant_steps import at,solve,surface
from rig_art import add,SIDES,tone


def captain_dyes(r):
    # Fine marks are darkest in the hollows of the coat and beard.
    r.skin.color.update({key:tone(ramp) for key,ramp in {
        'leather':'28171c 3f2226 673637 814433 a0634a',
        'brow':'27151b 3d2028 52282a 663736 8b594b',
        'coal':'100d18 211724 322333 432c3d 57384b',
        'mail':'1d1524 2d1e2c 3d2d42 503d53 645267',
        'night':'080812 190f20 21192a 312036 52324a',
        'old':'693424 814125 a65828 cb8334 eaa148',
        'gold':'85381d bb651f d88c2a f2b43e ffd77b',
        'cloth':'5b0d1e 771120 9d1b2a b01f2e d33240',
        'wine':'2d0c16 531221 751125 8a1523 992537',
        'garnet':'400e1e 6c0c1a 861221 a0172c b92634',
        'steel':'1c1929 362b43 645064 8d7182 b2a3b9',
        'eye':'361335 491747 561957 782d78 a4509a',
        'palm':'793132 a64c39 e58057 fba27b ffc697',
    }.items()})


def floor(points,row):
    a,b,c=row
    return min(a*x+b*y+c*z for x,y,z in points)


def ease(a):
    t=max(0,min(1,a))
    return t*t*(3-2*t)


def cross_step(mode,t,s):
    """Footfall is timed against the same 0.8 to 1.2 pass as the axe."""
    x=12.67 if s>0 else -10.41
    z=1.13*s
    height=roll=twist=0
    if mode=='walk':
        phase=2*pi*(t+(.5 if s<0 else 0))
        high=max(0,cos(phase))**2
        x=s*(7.7+high*.69)
        z=-4.49*sin(phase)
        height=3.09*high
        roll=12.1*high
        twist=high*s*6
    elif mode in ('m1','m2','m3'):
        # A sidestep into the hook, a leaping chop and a pull-away.
        lead=s==(1 if mode!='m2' else -1)
        reverse=mode=='m3'
        sign=-1 if reverse else 1
        start=.73 if lead else .94
        span=.34 if mode=='m2' else .29
        lift=sin(pi*max(0,min(1,(t-start)/span)))**2
        move=ease((t-start)/span)-ease((t-1.35)/.45)
        brace=ease((t-.35)/.37)-ease((t-start)/span)
        z+=sign*((.71 if lead else 3.36)*brace-(4.32 if lead else 1.31)*move)
        x-=s*(2 if lead else 3.04)*(move+brace*.43)
        height=lift*(4.7 if mode=='m2' else 3.01)
        roll=sign*lift*(15 if lead else -7)
        twist=s*(16*move+8*lift)
    elif mode=='die':
        collapse=ease((t-.8)/.2)-ease((t-1.34)/.46)
        x-=s*2.63*collapse
        z+=5.56*collapse
        roll=-27*collapse
        twist=-19*s*collapse
    elif mode!='idle':
        weight=ease((t-.68)/.4)-ease((t-1.31)/.49)
        z+=1.81*s*weight
        twist=6*s*weight
    return x,height,z,matrix((roll,twist-(2 if s>0 else -11),0))


def board(r):
    for k,c in r.clips.items():
        mode=k.split('.')[-1]
        if mode in ('idle','walk'):
            count=16 if mode=='idle' else 32
            keys=[i/count for i in range(count+1)]
        else:
            keys=sorted({i/36 for i in range(37)}|{i/54 for i in range(24,37)}
                        |{t/1.8 for t in (.33,.61,.73,.94,1.07,1.28,1.34,1.61)})
        if mode=='die':
            # The weight of the bag carries it around the hip when he falls.
            purse=r.joints['purse']
            gold=list(surface(purse))
            translations={}
            for t in keys:
                world=at(c,t)
                turn,pos=world('purse')
                lift=max(0,.22-floor(gold,turn[1])-pos[1])
                translations[t]=apply(transpose(world('breast')[0]),(2.74*lift/4,lift,-.48*lift))
            c.move(purse,translations)
        for s,n in SIDES:
            thigh,knee,boot=limbs=[r.joints[n+'_'+part] for part in ('thigh','greave','boot')]
            corners=tuple(difference(p,boot.point) for p in surface(boot))
            strikes={}
            for t in keys:
                world=at(c,t)
                # The leg shares the pelvis's translation, independently
                # of the lean that carries the captain's belt and shoulder.
                breast=r.joints['breast']
                turn,origin=world('breast')
                hips=difference(add(origin,apply(turn,breast.point)),breast.point)
                if mode!='die':hips=add(hips,(0,-.51 if s>0 else -1.16,0))
                joint=add(thigh.point,hips)
                sec=t if mode in ('idle','walk') else t*c.seconds
                x,h,z,pose=cross_step(mode,sec,s)
                target=x,h+.154-floor(corners,pose[1]),z
                step=solve(limbs,joint,world('root')[0],target,(s*1.37,-.16,-.91),pose)
                strikes[t]=add(hips,step[0]),*step[1:]
            for j in limbs:c.tracks.pop(j.name,None)
            c.move(thigh,{t:p[0] for t,p in strikes.items()})
            for i,j in enumerate(limbs):
                c.rot(j,{t:p[i+1] for t,p in strikes.items()})


def midnight(r):
    r.skin.color.update({key:tone(ramp) for key,ramp in {
        'hair':'0e0d1e 20172e 2d1f44 3b2658 473161',
        'fringe':'18112c 271941 382456 48336a 5a427e',
        'lilac':'342552 503878 74599c 9f82c5 d1aceb',
        'violet':'110c24 20163d 362363 45338c 5f49ba',
        'twilight':'110d20 211932 342550 473369 5b4486',
        'wisp':'211a43 392a6b 50338a 7246a8 8056b8',
        'night':'0e0a18 17101f 261a2e 37253b 483051',
        'lunar':'302044 55426c 867aaf bcb0dc e9dbff',
        'shade_skin':'af5851 d87f64 f0a387 f7baa4 ffe2ce',
        'veil':'512e91 7444c3 935be6 b67ef6 d697fa',
        'haze':'6b409c 9f68ed b384fa d397ff e8bdfc',
        'andromeda':'6929b1 842cdb a347ff bf68fb f1c9ff',
    }.items()})


def low_guard(c):
    # Let the sword point hover just off the paving. The hilt and
    # knuckles turn about the wrist together as the shoulder breathes.
    joint=c.rig.joints['saber']
    edge=tuple(difference(p,joint.point) for p in surface(joint))
    angles={}
    for i in range(33):
        t=i/32
        basis,offset=at(c,t)('right_hand')
        h=offset[1]+apply(basis,joint.point)[1]
        pitch=2.71+1.29*sin(2*pi*(t+.19))
        yaw=1-2.11*sin(2*pi*(t+.14))
        a,b=-24,16
        limit=.42+.22*sin(2*pi*(t+.14))
        for k in range(18):
            z=(a+b)*.5
            direction=product(basis,matrix((pitch,yaw,z)))
            if h+floor(edge,direction[1])<limit:a=z
            else:b=z
        angles[t]=pitch,yaw,b
    c.rot('saber',angles)


def looking_glass(r):
    for key,c in r.clips.items():
        label=key.split('.')[-1]
        walk=label=='walk'
        if label=='idle':low_guard(c)
        if label in ('walk','idle'):
            keys=[i/32 for i in range(33)]
        elif label=='die':
            keys=sorted({i/48 for i in range(49)}|{.19,.285,.38,.485,.59,.685,.78})
        else:
            keys=(0,.085,.171,.256,.302,.3416,.41,.47,.485,.50,.515,.53,.545,.56,
                  .62,.654,.688,.722,.756,.79,.821,.8416,.901,.96,1)
        for s,n in SIDES:
            boot=r.joints[n+'_shoe']
            points=tuple(difference(p,boot.point) for p in surface(boot))
            if label=='die':
                # On the last step roll onto the toe. Its existing
                # fore-aft path and the kneeling shape stay intact.
                values={}
                for t in keys:
                    world=at(c,t)
                    ankle,offset=world(n+'_ankle')
                    y=add(offset,apply(ankle,boot.point))[1]+floor(points,ankle[1])
                    values[t]=apply(transpose(ankle),(0,.12-y,0))
                c.move(boot,values)
                continue
            hip=r.joints[n+'_leg']
            knee=r.joints[n+'_ankle']
            legs=hip,knee,boot
            positions={}
            for t in keys:
                world=at(c,t)
                mantle=r.joints['mantle'].point
                pose,p=world('mantle')
                shift=difference(add(p,apply(pose,mantle)),mantle)
                base=add(hip.point,shift)
                phase=(t+(.5 if s<0 else 0))*2*pi
                height=max(0,cos(phase))**2 if walk else 0
                walk_z=-4.36*sin(phase) if walk else 0
                shoulder=ease(t/.34)-ease((t-.62)/.38) if label not in ('idle','walk') else 0
                orientation=matrix((10*height,-s*(1.9+4.34*shoulder)-4,-1.1*s*height))
                x=4.34*s+.36+height*.47*s+shoulder*.57*s
                y=.13+height*2.87-floor(points,orientation[1])
                aim=x,y,.17+.51*s+walk_z+shoulder*1.39*s
                step=solve(legs,base,world('root')[0],aim,(s*.16,.03,-1),orientation)
                positions[t]=add(shift,step[0]),*step[1:]
            for leg in legs:c.tracks.pop(leg.name,None)
            c.move(hip,{t:p[0] for t,p in positions.items()})
            for i,leg in enumerate(legs):
                c.rot(leg,{t:p[i+1] for t,p in positions.items()})
