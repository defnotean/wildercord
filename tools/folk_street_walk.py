"""Walk cycles for the public trades. All contact solves run at export.

The Java walk clock advances by .16 per unit of vanilla walkAnimationPos,
or .64 per block before model scale. Each cycle carries the body four
half-strides. On the planted interval the sole moves back by exactly that
distance per cycle in model coordinates. Heel roll and toe-off pivot about
the actual ends of that boot. The swing joins with matching velocity.
"""
from dataclasses import dataclass,replace
from math import acos,atan2,cos,degrees,hypot,pi,radians,sin,sqrt
from rig_art import SIDES
from folk_motion import matrix,product
from sect_anatomy import angles,transpose
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)
from folk_street_basics import BOOT
from folk_street_motion import (POSES,TIDE,FLOOR,SHEARS,apply,continuous,reach,shift,apron,cuff)


@dataclass(frozen=True)
class Stride:
    reach:float     # quarter of the distance covered by one loop
    stance:float    # fraction of the loop between heel strike and toe-off
    lift:float      # clearance of the passing foot
    width:float     # stance width beyond the hip socket
    weight:float    # sideways shift over the supporting leg
    outward:float   # relaxed turnout of the foot in degrees
    heel:float      # initial toe lift
    toe:float       # push-off angle
    lean:float      # chest pitch while carrying
    shoulder:float  # opposing shoulder swing
    roll:float      # lateral counterbalance


# Larger contact arcs on the hard heels of the watch and the light shoes
# of the crier. Soft shoes under long hems clear the ground more quietly.
PATTERN=(
    Stride(5.24,.537,1.23,.24,.413, 7, 9,17,-4,5.16,1.82),  # desk: quick, book drawn in
    Stride(5.66,.582,1.02,1.38,.68,14, 6,14, 1,4.82,2.91),  # key-bearing guild master
    Stride(5.72,.568,1.46,1.31,.79,13, 9,18,-5,6.73,3.12),  # loaded shoulder
    Stride(4.86,.556,1.12,.22,.394, 8, 7,14,-3,3.71,1.38),  # steady mortar
    Stride(5.09,.586,1.19,.61,.593,11, 8,16,-3,3.02,1.54),  # high basket
    Stride(5.64,.533,1.47,.08,.423,16,13,21, 1,7.21,2.63),  # long neat steps
    Stride(5.49,.552,1.59,1.18,.78,15,10,18,-5,6.42,3.21),  # porter's waddle
    Stride(4.92,.578,1.06,.09,.391, 7, 6,12,-1,3.43,1.29),  # level stack of books
    Stride(5.28,.559,1.25,.22,.491,11,10,15, 0,4.53,1.87),  # measured counting
    Stride(6.04,.522,1.86,.69,.674,12,14,25, 2,9.11,3.47),  # projecting to the crowd
    Stride(5.83,.548,1.67,1.09,.761,14,11,22,-6,7.94,3.09),  # tools clear the knee
    Stride(4.74,.598,.937,.28,.391, 9, 5,11, 1,3.31,1.53),  # slow procession
    Stride(6.31,.529,1.86,1.031,.596, 8,13,22,-3,6.24,2.29),  # patrol in plate
    Stride(5.05,.544,1.67,.45,.541, 8,12,19,-8,7.67,2.79),  # skip past the pail
    Stride(5.13,.578,1.17,.514,.637,12, 8,15,-2,3.86,1.97),  # lower basket
    Stride(5.52,.581,1.18,.33,.459,14,11,16, 2,5.29,2.14),  # cane, upright back
)
SHORE=(
    Stride(4.96,.58,1.34,.181,.427, 8, 5,11,-3,4.73,1.91),
    Stride(5.31,.57,1.23,.781,.538,13, 9,16, 1,5.14,2.17),
    Stride(5.22,.56,1.57,.44,.49,  9, 6,13,-2,5.27,2.19),
)


def pattern(f):
    if f.job==SAILOR and f.v:
        return SHORE[f.v-1]
    g=PATTERN[f.job]
    if f.first:return g
    # Rotate the accents by trade; no temperament belongs to a body type.
    half,lift,brace,width,turn,swing=(
        (-.209,.151,.006,.152,1.735,-.377),
        (.174,-.082,-.007,.114,-2.09,.638),
        (.113,.221,-.006,.294,.473,1.521),
        (-.156,-.063,.007,-.077,2.771,-.828))[(f.job+f.v)%4]
    return replace(g,reach=g.reach+half,lift=g.lift+lift,stance=g.stance+brace,
                   width=g.width+width,outward=g.outward+turn,shoulder=g.shoulder+swing)


def ease(t):
    v=max(0,min(1,t))
    return v*v*(3-2*v)


def period(a,duration):
    # Retime secondary tracks such as braids and apron ribbons together
    # with the steps. Keep every other animation's own clock unmodified.
    for tracks in a.tracks.values():
        for name,keys in tracks.items():
            tracks[name]={str(round(float(k)/a.seconds*duration,5)):v for k,v in keys.items()}
    a.seconds=duration
    a.data['animation_length']=duration


def pass_by(t,reach,duty):
    """Distance and free-swing progress since the heel landed."""
    if t<=duty:
        return 4*reach*(t-duty*.5),0
    u=(t-duty)/(1-duty)
    z=2*reach*duty*(1-2*ease(u))+4*reach*(1-duty)*u*(1-u)*(1-2*u)
    return z,u


def boot_ends(f):
    if f.job==SAILOR:
        if f.girl:return 4.863,-.563
        if f.v==2:return 4.294,-.714
    return BOOT[f.job][3],-.714


def sole(g,s,t,boot,variation):
    # The first 8% rolls from heel to flat. A planted shoe stays fixed
    # until the heel begins to lift behind the toe at push-off.
    z,u=pass_by(t,g.reach,g.stance)
    if u:
        theta=-g.toe+(g.toe+g.heel)*ease((u-.16)/.691)
    else:
        theta=g.heel*(1-ease(t/.083))-g.toe*ease((t-g.stance+.128)/.128)
    lift=max(0,sin(pi*u))**1.44
    width=g.width+.347*lift
    toe_out=-s*(g.outward+lift*(2+variation*.7))
    length,center=boot
    pivot=center+(.5 if theta>0 else -.5)*length
    roll=radians(theta)
    diff=(1-cos(roll))*pivot+1.46*sin(roll)
    # During the free swing the toe and then heel pass over the street.
    # Ease the change of pivot in the middle of the arc.
    lift_height=g.lift*lift
    py=1.46*cos(roll)+pivot*sin(roll)+lift_height
    return (s*width+diff*sin(radians(toe_out)),py,
            z+diff*cos(radians(toe_out)),theta,toe_out)


def feet(a,f,g,boot=None):
    # A slight difference in the placement of each cut's leading foot
    # keeps the same occupation from marching in lockstep.
    if boot is None:
        boot=boot_ends(f)
    variation=getattr(f,'v',0)
    high,low=7.35,5.73
    total=high+low
    frames={}
    times={i/32 for i in range(33)}
    for origin in (0,.5):
        for mark in (.083,g.stance-.128,g.stance):
            times.add((origin+mark)%1)
    for t in sorted(times):
        q=2*pi*t
        x=g.weight*sin(q-.073*pi)+.051*sin(q*2+.371*variation)
        bound=0
        goals={}
        for s,side in SIDES:
            phase=(t if s==1 else t+.5)%1
            dx,y,z,roll,yaw=sole(g,s,phase,boot,variation)
            dx-=x
            # Limit extension slightly before locking the knee.
            peak=sqrt((total-.073)**2-dx*dx-z*z)+y-14.54
            bound=min(bound,peak)
            goals[side]=(dx,y,z,roll,yaw)
        frames[t]=(x,bound,goals)
    floor=min(v[1] for v in frames.values())
    root={}
    targets={side:({},{},{}) for s,side in SIDES}
    for t,(x,bound,goals) in frames.items():
        # Compress at weight acceptance and rise through mid-stance,
        # with the carrying shoulder delayed slightly behind the hip.
        wave=.5-.5*cos(4*pi*(t-.036))
        height=min(bound,floor-.114+(-floor-.167)*wave)
        root[t]=(x,height,0)
        for side,(dx,y,z,roll,yaw) in goals.items():
            vertical=14.54+height-y
            d=hypot(dx,vertical,z)
            knee=-degrees(acos((d*d-high*high-low*low)/(2*high*low)))
            pitch=degrees(acos((high*high+d*d-low*low)/(2*high*d))+
                          atan2(-z,hypot(vertical,dx)))
            sway=degrees(atan2(dx,vertical))
            sole_rot=matrix((roll,yaw,0))
            thigh,shin,boot=targets[side]
            thigh[t]=(pitch,0,sway)
            shin[t]=(knee,0,0)
            boot[t]=angles(product(transpose(matrix((pitch+knee,0,sway))),sole_rot))
    a.tracks.pop('root',None)
    a.move('root',root)
    for side,parts in targets.items():
        for key,track in zip(('leg_','shin_','foot_'),parts):
            continuous(a,key+side,track)
    return root


def shoulders(a,f,g,root):
    home,look=POSES[f.job][:2]
    body={}
    eyes={}
    pack={}
    mantle={}
    hem={}
    clears={}
    tails={}
    for t,(dx,rise,_) in root.items():
        q=2*pi*t
        # The arm opposite the advancing leg comes forward with the
        # shoulder. Hold the eyes steady while the trunk turns under them.
        nod=sin(2*q+.083)
        load=g.weight
        turn=-g.shoulder*cos(q-.137)
        lean=g.roll*sin(q-.262)
        forward=g.lean-(.641+load*.6)*nod
        body[t]=(forward,.593*home[1]+turn,.53*home[2]+lean)
        eyes[t]=(.541*look[0]-forward*.474+.387*sin(2*q-.617),
                 .576*look[1]-.817*turn+.669*sin(q-.157),
                 .48*look[2]-.761*lean)
        pack[t]=(-2.476+.964*sin(2*q-1.173),-turn*.413,-lean*.441)
        train=9.617 if f.job==NOBLE else 0
        mantle[t]=(-7.227-forward*.69+3.269*sin(2*q-.673),
                    -turn*.541+1.037*sin(q),-lean*.743+train)
        if f.job in (NOBLE,HERALD):tails[t]=(0,max(0,-rise-.516),0)
        # Follow a long skirt through the hips, keeping the hem clear
        # on both weight transfers. The apron has a separate hinge.
        hem[t]=(-forward*.927+1.786*sin(2*q+.627),
                -turn*.876-.341*home[1],-lean*.93)
        if f.job in (CLERIC,SCHOLAR,SAILOR,HERB,MARKET):
            clears[t]=(0,max(0,-rise-.394),0)
    for k,d in (('body',body),('head',eyes),('pack',pack),('cape',mantle),('hem',hem)):
        continuous(a,k,d)
    if tails:
        a.tracks['cape'].pop('position',None)
        a.move('cape',tails)
    if clears:
        a.tracks['hem'].pop('position',None)
        a.move('hem',clears)


def basket(a,f,t,rise):
    # Rotate the shared load about its own centre against the shoulder
    # roll. The wrists follow the two sides of this same transformed rim.
    q=2*pi*t
    carrying=f.job==BAKER
    pitch,yaw,turn=shift(a,'body',t)
    level=(-.811*pitch+.61*sin(q*2-.71),-.171*yaw,-.927*turn+.487*cos(q+.331))
    dx=.12*sin(q-.14)
    dy=-rise*.377+.041*sin(q*2)
    dz=(-.146 if carrying else -.093)+.101*cos(q*2-.113)
    # The workshop smock pulls in at the shoulder. Carry the same
    # trug slightly closer to the waist during the moving stride.
    if hasattr(f,'workshop'):dz+=.233
    return level,(dx,dy,dz)


def carried(a,f,t,s,initial,pose,rise):
    # Stance-specific targets are in chest space. Each note describes
    # what must stay at rest and what can follow the free arm's swing.
    j=f.job
    x,y,z=initial
    pitch,yaw,roll=pose
    q=2*pi*t
    front=s*cos(q-.186)
    swing=s*sin(q-.221)
    pulse=sin(2*q-.413)
    body=shift(a,'body',t)
    dx,turn,tilt=body
    if j in (BAKER,MARKET):
        orientation,offset=basket(a,f,t,rise)
        p=apply(matrix(orientation),(x,0,0))
        return (p[0]+offset[0],y+p[1]+offset[1],z+p[2]+offset[2]),orientation
    if j==DESK:
        if s>0:  # open register
            x,y,z=5.156,18.043-rise*.248,-7.759
            pitch,yaw,roll=12-dx*.691,-4-turn*.217,-tilt*.811
        else:
            x,y,z=-6.417,18.516+.33*pulse,-4.617+1.417*front
            pitch,yaw,roll=7+5.9*front,-18,26+3.899*swing
    elif j==MASTER:
        # Seal roll tucked in the off hand.
        if f.first:
            x,y,z=-6.967,16.34+.24*pulse,-5.167+.817*front
            pitch,yaw,roll=9+8*front,9,-36
        else:
            x,y,z=-8.741,17.36+.242*pulse,-6.851+.312*front
            pitch,yaw,roll=3+3.67*front,4,-39-2.3*pulse
    elif j==SMITH:
        if s>0:  # roll the haft into the shoulder on weight acceptance
            x,y,z=6.731,23.453+.213*pulse,-7.071+.216*front
            pitch,yaw,roll=29-2.331*pulse,16-.187*turn,-37-.59*tilt
        else:
            x,y,z=-8.771,15.231+.77*front*front,-.527+3.914*front
            pitch,yaw,roll=7-19*front,4,6
    elif j==HERB:
        if s>0:  # mortar and pestle
            x,y,z=.981,17.571-rise*.25,-6.972
            pitch,yaw,roll=-dx,1,-tilt
        else:
            x,y,z=-8.731,21.177+.26*pulse,-5.371+.937*front
            pitch,yaw,roll=12+3.14*front,-14,21+3*swing
    elif j==TAILOR:
        if s>0:  # clear the tape with the pin cushion
            x,y,z=4.837,15.513+.64*front*front,-1.523+3.91*front
            pitch,yaw,roll=13-13*front,0,5
        else:
            x,y,z=-6.644,18.359+.34*pulse,-4.482+.653*front
            pitch,yaw,roll=1.961-3*front,-5,19+.747*swing
    elif j==SAILOR:
        if f.v==0:  # catch and folded net
            x,y,z=(9.133,17.462+.423*pulse,-5.891+.649*front) if s>0 else (
                -10.416,22.136+.574*pulse,-5.678+.669*front)
            pitch,yaw,roll=-dx+4*front,4,-tilt+2.673*swing
        elif f.v==1:  # fan clears the stringer
            if s>0:
                x,y,z=2.091,17.721+.21*pulse,-5.748+.217*front
                pitch,yaw,roll=5,-13,-15+5.967*swing
            else:
                x,y,z=-10.433,18.197+.227*pulse,-5.113+.277*front
                pitch,yaw,roll=-dx+4*front,-3,-tilt+1.491*swing
        elif f.v==2:  # scales level, weights lag
            if s>0:
                x,y,z=8.271,17.816-rise*.187,-6.027+.344*front
                pitch,yaw,roll=-dx,-4,-tilt
            else:
                x,y,z=-9.117,17.407+.311*pulse,-4.781+.836*front
                pitch,yaw,roll=-dx+3*front,7,-tilt+1.291*swing
        elif s<0:  # lamp on a loose bail
            x,y,z=-10.527,18.373+.229*pulse,-5.129+.511*front
            pitch,yaw,roll=-dx+2*front,-2,-tilt
        else:
            x,y,z=7.713,19.647+.413*pulse,-6.347+.675*front
            pitch,yaw,roll=-dx+4*front,-6,-tilt+4.731
    elif j==SCHOLAR:
        if s>0:
            x,y,z=5.117,17.475-rise*.19,-7.061+.149*front
            pitch,yaw,roll=-dx,-7,-tilt
        else:
            x,y,z=-6.823,18.349+.223*pulse,-4.316+1.337*front
            pitch,yaw,roll=9-3*front,-7,14+2*swing
    elif j==BANKER:
        if s>0:
            x,y,z=3.916,17.938-.118*rise,-6.753+.113*front
            pitch,yaw,roll=4,-11,-9
        else:
            x,y,z=-6.372,21.428+.493*pulse,-5.936+.661*front
            pitch,yaw,roll=8-4*front,-13,9+3.317*swing
    elif j==HERALD:
        if s>0:  # pass around the cloak's outer fold on the return
            x,y,z=8.821+.739*swing+1.204*front,17.076+.781*front*front,-2.061+3.187*front
            pitch,yaw,roll=4+13*front,-7,-6
        else:
            x,y,z=-7.493,17.963+.517*pulse,-6.212+.917*front
            pitch,yaw,roll=11+7.137*front,15,26+4.529*swing
    elif j==MASON:
        if s>0:  # head down outside the knee with room under the mallet
            x,y,z=8.232,15.768-rise*.419,-1.717+2.41*front
            pitch,yaw,roll=181-dx-7.137*front,4,9-tilt
        else:
            x,y,z=-4.316,17.172+.26*pulse,-3.571+.216*front
    elif j==CLERIC:
        if s>0:
            x,y,z=7.748,17.673+.241*pulse,-4.891+.821*front
            pitch,yaw,roll=12-4*front,-9,-11
        else:
            x,y,z=-9.273,22.497+.261*pulse,-5.314+1.143*front
            pitch,yaw,roll=-dx,4,-tilt
    elif j==WATCH:
        if s>0:
            # The halberd clears the street on the march. Its rear shoe
            # stays high enough to swing past a greave on the inside step.
            x,y,z=11.174,17.181-rise*.91,-2.726+.867*front
            pitch,yaw,roll=4.411-dx+.947*front,3,-5.317-tilt
        else:
            x,y,z=-6.129,16.076+.763*front*front,-1.372+4.216*front
            pitch,yaw,roll=3-23*front,9,3
    elif j==SWEEP:
        if s>0:
            x,y,z=8.433,16.433+.317*pulse,-2.347+1.426*front
            pitch,yaw,roll=-dx,2,-tilt
        else:
            # Carry the fan ahead of the shin. As the broom lifts out
            # of the resting lean it must pass in front of the toe.
            x,y,z=-9.368,24.074-rise*.91,-6.286+.886*front
            pitch,yaw,roll=10.117-dx+.481*front,-7,-11.289-tilt
    elif j==NOBLE:
        x,y,z=4.619,17.067+.174*pulse,-5.467+.37*front
        pitch,yaw,roll=7,-11,2
    return (x,y,z),(pitch,yaw,roll)


def normal(a):
    d=hypot(*a)
    return tuple(x/d for x in a)


def support(a,f,g,s,t,root):
    """A cane takes weight opposite its owner's forward foot.

    Solve for the palm height from the known ferrule and shaft length,
    then orient the grip around that direction. The tip stays still in
    street coordinates until the trailing hand lifts it for the return.
    """
    long=f.job==MASTER
    phase=(t-(.53 if long else .013))%1
    duty=.403 if long else .443
    step,u=pass_by(phase,g.reach,duty)
    x=(10.423 if long else -8.137)+.139*s*sin(2*pi*t)
    z=-7.213+step*.173 if long else -4.391+step*.213
    swing=max(0,sin(pi*u))**1.24
    tip_x=(11.283 if long else -7.331)+s*.417*swing
    tip_z=(-3.861 if long else -4.631)+step
    length,dz,relief=FLOOR[f.job,s]
    target_y=relief+.174+swing*(1.168 if long else .973)
    return planted(a,t,root,(x,z),(tip_x,target_y,tip_z),length,dz)


def planted(a,t,root,handle,contact,length,dz):
    # The street and carried staff use the same grip frame. The target
    # is in world coordinates, the elbow and handle in chest space.
    x,z=handle
    tip_x,target_y,tip_z=contact
    tx,ty,tz=root
    chest=matrix(shift(a,'body',t))
    px,py,pz=apply(transpose(chest),(tip_x-tx,target_y-ty-14.18,tip_z-tz))
    py+=14.18
    y=py+sqrt(length*length+dz*dz-(px-x)**2-(pz-z)**2)
    up=normal((x-px,y-py,z-pz))
    a0,b0,c0=up
    axis=apply(transpose(chest),(1,0,0))
    dot=sum(k*v for k,v in zip(axis,up))
    right=normal(tuple(k-dot*v for k,v in zip(axis,up)))
    i,j,k=right
    front=(j*c0-k*b0,k*a0-i*c0,i*b0-j*a0)
    transform=transpose((right,up,front))
    correction=matrix((degrees(atan2(dz,length)),0,0))
    return (x,y,z),angles(product(transform,correction))


def hands(a,f,g,root):
    j=f.job
    poses=TIDE[f.v-1] if j==SAILOR and f.v else POSES[j][3:]
    if j in (BAKER,MARKET):
        load='loaves' if j==BAKER else 'apples'
        keys={t:basket(a,f,t,offset[1]) for t,offset in root.items()}
        continuous(a,load,{t:rot for t,(rot,_) in keys.items()})
        a.tracks[load].pop('position',None)
        a.move(load,{t:pos for t,(_,pos) in keys.items()})
    for s,side in SIDES:
        initial,pole,pose=poses[int(s<0)]
        planted=(j,s) in ((MASTER,1),(NOBLE,-1))
        if j==SMITH and s<0 or j in (HERALD,TAILOR) and s>0 or j==WATCH and s<0:
            pole=(s*.497,.137,.867)
        curves=({}, {}, {})
        for t,offset in root.items():
            if planted:
                palm,tool=support(a,f,g,s,t,offset)
            else:
                palm,tool=carried(a,f,t,s,initial,pose,offset[1])
            try:arm=reach(f,s,(palm,pole,tool))
            except ValueError as e:raise ValueError((j,s,t,palm)) from e
            for curve,v in zip(curves,arm):
                curve[t]=v
        for key,curve in zip(('arm_','fore_','grip_'),curves):
            continuous(a,key+side,curve)
    # Hanging weights follow the wrist a little late. The shears stay
    # closed while passing people, unlike the open cutting gesture.
    for key,pitch,yaw,roll in (('censer',5.671,3.158,2.671),('pail',7.391,3.937,2.179),
                               ('bait',6.148,2.819,2.347),('cod',4.131,4.371,1.937)):
        if key not in a.tracks:continue
        outward=3.431 if key=='pail' else -2.973 if key=='bait' else 0
        if key=='cod':
            # A short stringer needs to hang outside the flared wet hem.
            outward=(-2.161,-3.129,0,0)[f.v]
        continuous(a,key,{t:(pitch*cos(2*pi*t-.646),yaw*sin(2*pi*t+.398),
                             roll*sin(2*pi*t-.441)+outward) for t in root})
    if j==TAILOR:
        for s,side in SIDES:
            continuous(a,'snip'+str(1+s),{0:(0,0,-SHEARS*s)})


def walking(a,f):
    g=pattern(f)
    period(a,round(.16*g.reach,5))
    root=feet(a,f,g)
    shoulders(a,f,g,root)
    hands(a,f,g,root)
    if f.job in (SMITH,MASON):
        apron(a,f,'walk')
    if f.job in (CLERIC,SCHOLAR,NOBLE):
        for s,side in SIDES:cuff(a,s,side)
    from folk_street_drape import folds
    folds(a,f,root)
