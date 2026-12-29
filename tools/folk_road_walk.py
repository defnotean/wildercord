"""Distance-driven road strides and handling while travelling.

A marked stance interval, a heel-to-toe roll and the supporting wrist all
use the same local speed as the town walkers. Carrying a full scoop calls
for a different step and shoulder action from running with a mail satchel.
The working gestures keep their original clocks.
"""
from math import sin,cos,pi
from sect_anatomy import angles,transpose
from folk_motion import matrix,product
from folk_street_motion import apply,continuous,shift
from folk_street_walk import Stride,period,feet,pass_by,planted
from folk_road_cut import (MILLER,NETWEAVER,BOATWRIGHT,TUTOR,DELVER,FACTOR,RUNESMITH,
    COURIER,BEEKEEPER,SHEPHERD,HERBALIST,LIGHTKEEPER,ASSAYER,SURVEYOR,LOOKOUT)
from folk_road_work import REST


# Half a step, support interval, rise, stance, hip travel, yaw, heel,
# toe, lean and shoulder movement. Keep both the courier's push off and
# next landing under control by exchanging support before the toe leaves.
TRAVEL=(
    Stride(4.82,.583,1.082,1.34,.79,14, 7,14,-4,3.13,2.78),  # miller, open scoop
    Stride(4.97,.558,1.217, .22,.43, 9, 8,14,-2,4.21,1.83),  # netweaver, lines across both arms
    Stride(5.61,.573,1.448,1.12,.68,13,11,18,-3,6.41,2.91),  # boatwright, paddle on the outside
    Stride(5.12,.553,1.216, .17,.47,11, 9,16, 2,5.13,1.41),  # tutor, poised
    Stride(5.81,.561,1.913,1.61,.82,14,12,19,-6,6.94,3.29),  # delver, lift over rubble
    Stride(5.21,.559,1.141, .21,.44,14, 8,13, 2,3.72,1.37),  # factor, balance suspended
    Stride(5.73,.541,1.633,1.08,.62,12,11,21,-4,6.22,2.41),  # runesmith, weighted wrist
    Stride(6.58,.506,2.812, .74,.43, 6,14,27,-9,9.78,3.81),  # courier, long driven stride
    Stride(4.61,.588,1.076, .49,.51,10, 6,11,-2,3.26,1.16),  # papermaker, screen balanced
    Stride(5.17,.552,1.414, .47,.48,11,10,17,-1,4.83,1.87),  # beekeeper, smoker held off veil
    Stride(5.77,.551,1.681,1.03,.77,15,11,23,-3,6.26,3.17),  # shepherd, crook and chime
    Stride(4.93,.563,1.137, .34,.51, 9, 7,14,-4,3.43,1.57),  # herbalist, bowl level
    Stride(5.02,.596,1.243,1.59,.86,16, 8,16,-2,5.17,2.86),  # lightkeeper, heavy sea boots
    Stride(5.34,.574,1.456,1.13,.61,11, 9,16,-5,4.84,2.17),  # assayer, satchel and lens
    Stride(6.06,.531,1.824, .46,.54, 8,13,22,-4,7.19,2.54),  # surveyor, scan the next ridge
    Stride(5.87,.529,1.817, .57,.61, 9,10,22,-2,6.12,2.46),  # lookout, keep clappers apart
)


def gait(a,f):
    j=f.job
    g=TRAVEL[j]
    period(a,round(.16*g.reach,5))
    rubber=a.rig.joints['foot_right'].boxes[0]
    length=rubber['size'][2]
    center=rubber['origin'][2]+length*.5
    root=feet(a,f,g,(length,center))
    shoulders(a,f,g,root)
    from folk_road_drape import folds
    folds(a,f,root)


def shoulders(a,f,g,root):
    j=f.job
    home,look=REST[j][:2]
    body,head,pack,cape,hem,clears=({} for _ in range(6))
    for t,(x,rise,_) in root.items():
        q=2*pi*t
        drive=j==COURIER
        turn=-g.shoulder*cos(q-.143)
        balance=g.roll*sin(q-.339)
        lean=g.lean-(1.81 if drive else .91)*sin(2*q-.147)
        yaw=home[1]*(.17 if drive else .34)
        body[t]=(lean,yaw+turn,home[2]*.49+balance)
        # Gaze settles ahead of the next step. The surveyor searches the
        # horizon while the beekeeper glances towards the smoking pot.
        scan=6.417*sin(q-.717) if j==SURVEYOR else -3.61*sin(q-.476) if j==BEEKEEPER else 0
        head[t]=(look[0]*.453-lean*.647+.483*sin(2*q-.873),
                 look[1]*.417-.763*turn+scan,look[2]*.61-.821*balance)
        pack[t]=(-2.17+.971*sin(2*q-1.29),-.281*turn,-.383*balance)
        flutter=5.97 if drive else 2.81
        train=-16.21 if drive else -9.37 if j in (RUNESMITH,LIGHTKEEPER,SURVEYOR) else -5.137
        cape[t]=(train-.48*lean+flutter*sin(2*q-.86),-.59*turn+1.47*sin(q),-.74*balance)
        # First align the belt to the hips. The cloth solve adds the
        # folds of the leading and trailing legs around that moving axis.
        hem[t]=(-lean+.91*sin(2*q+.713),-turn*.981-yaw*.739,-balance-.373*home[2])
        if j in (NETWEAVER,TUTOR,HERBALIST,FACTOR):
            keep=.613 if j==HERBALIST else .97
            clears[t]=(0,max(0,-rise-keep),0)
    for key,track in (('body',body),('head',head),('pack',pack),('cape',cape),('hem',hem)):
        continuous(a,key,track)
    if clears:
        a.tracks['hem'].pop('position',None)
        a.move('hem',clears)
    if j==LOOKOUT:
        # This sash is tied to the belt, well below the cape pivot.
        knot=(3.117,16.649-23.848,3.681-2.439)
        anchor=(3.117,16.649-23.848,2.237-2.439)
        offsets={}
        for t,rot in cape.items():
            offsets[t]=tuple(x-v for x,v in zip(anchor,apply(matrix(rot),knot)))
        a.move('cape',offsets)
    if j==COURIER:
        # The satchel rotates around the real strap attachment, riding
        # out over the forward thigh and settling behind the forearm.
        bag={}
        for t in root:
            q=2*pi*t
            leading=.5+.5*cos(q+1.021)
            bag[t]=(19.627+26.61*leading+2.37*sin(2*q-.697),
                    -9.234+2.31*sin(q-.16),20.43+16.47*leading)
        continuous(a,'mailbag',bag)
    if j==NETWEAVER:
        # The net is flexible below the fixed line between the hands.
        continuous(a,'cast_net',{t:(9.1+1.93*sin(4*pi*t-.48),0,0) for t in root})


def surface(a,j,t,origin):
    x,y,z,pitch,yaw,tilt=origin
    lean,turn,roll=shift(a,'body',t)
    rise=shift(a,'root',t,'position')[1]
    q=2*pi*t
    if j==NETWEAVER:
        return (.164*cos(q-.43),y-.377*rise+.16*sin(2*q-.419),z-.474,
                -lean-.633,-.467*turn,-roll+.83*cos(q-.71))
    return (x+.073*cos(q),y-.241*rise,z-.14,
            pitch-.83*lean+.49*sin(2*q-.417),yaw-.19*turn,tilt-.653*roll+.82*cos(q))


def staff(a,j,t):
    # Use the iron ferrule of the upturned paddle or the round heel of
    # the crook. The tip supports the load opposite the advancing foot.
    crook=j==SHEPHERD
    phase=(t-(.523 if crook else .017))%1
    step,u=pass_by(phase,TRAVEL[j].reach,.433 if crook else .427)
    swing=max(0,sin(pi*u))**1.36
    root=shift(a,'root',t,'position')
    if crook:
        handle=10.32+.213*sin(2*pi*t),-3.79+step*.217
        contact=10.841+.43*swing,.187+1.419*swing,-3.461+step
        return planted(a,t,root,handle,contact,17.547,-.769)
    handle=-9.045+.174*sin(2*pi*t),-3.811+step*.218
    contact=-9.717-.346*swing,.316+1.321*swing,-3.316+step
    return planted(a,t,root,handle,contact,18.696,-.769)


def carried(a,j,s,t,palm,tool):
    if (j,s) in ((SHEPHERD,1),(BOATWRIGHT,-1)):
        return staff(a,j,t)
    x,y,z=palm
    pitch,yaw,roll=tool
    q=2*pi*t
    front=s*cos(q-.197)
    side=s*sin(q-.264)
    pulse=sin(2*q-.573)
    lift=-shift(a,'root',t,'position')[1]
    body=shift(a,'body',t)
    level=False
    if j==MILLER:
        if s>0: # flour in an open scoop
            x,y,z=10.228,16.472+.32*lift,-3.816+.491*front
            pitch,yaw,roll=-8+2.44*pulse,-8,-3
            level=True
        else:
            x,y,z=-6.621,18.47+.28*pulse,-6.27+.834*front
            pitch,yaw,roll=7,6,21+3.81*side
    elif j==BOATWRIGHT:
        x,y,z=8.421,15.93+.57*front*front,-1.776+3.12*front
        pitch,yaw,roll=3-11*front,-7,9+3*side
    elif j==TUTOR:
        if s>0: # sword canted out, held high enough to clear the stones
            x,y,z=8.236,16.761+.649*lift,-3.317+1.41*front
            pitch,yaw,roll=9-3*front,-7,28.72+2.19*side
            level=True
        else:
            x,y,z=-4.536,17.38+.39*pulse,-3.617+.491*front
            pitch,yaw,roll=5,-12,-21
    elif j==DELVER:
        if s>0: # hold the pick outside the knee
            x,y,z=10.621,16.276+.32*lift,-2.32+1.167*front
            pitch,yaw,roll=6-7*front,15,13+2*side
        else:
            x,y,z=-6.976,21.471+.531*pulse,-5.872+1.931*front
            pitch,yaw,roll=17-5*front,-12,-19+5*side
    elif j==FACTOR:
        if s>0:
            x,y,z=4.826,16.589+.26*pulse,-2.926+1.279*front
            pitch,yaw,roll=7,-13,42+8.71*side
        else:
            x,y,z=-10.614,26.427+.36*lift,-4.181+.451*front
            pitch,yaw,roll=2,9,-1.347
            level=True
    elif j==RUNESMITH:
        if s>0:
            x,y,z=8.461,15.524+.61*front*front,-1.821+2.717*front
            pitch,yaw,roll=15-14*front,12,8+3.64*side
        else:
            x,y,z=-9.111,21.437+.647*lift,-4.837+.609*front
            pitch,yaw,roll=-3.77,17,8.43
            level=True
    elif j==COURIER:
        if s>0: # keep the bag strap against the chest
            x,y,z=2.024+.47*side,18.867+.437*pulse,-4.307+.37*front
            pitch,yaw,roll=17-3*front,-8,63+4.72*side
        else:
            x,y,z=-7.541+.624*side,23.274-1.427*front,-4.421+2.483*front
            pitch,yaw,roll=2-9*front,-13,-8+5.41*side
    elif j==BEEKEEPER:
        if s>0:
            x,y,z=5.423,16.28+.43*pulse,-2.83+1.717*front
            pitch,yaw,roll=11-9*front,-11,36+9*side
        else:
            x,y,z=-8.937,19.14+.451*lift,-4.914+.751*front
            pitch,yaw,roll=7+1.723*pulse,4,-6
            level=True
    elif j==SHEPHERD:
        x,y,z=-8.177,15.461+.61*front*front,-.914+3.167*front
        pitch,yaw,roll=7-16*front,17,-7
    elif j==HERBALIST:
        x,y,z=-.834,17.431+.46*lift,-5.917+.171*front
        pitch,yaw,roll=-1.464,11,-1.313
        level=True
    elif j==LIGHTKEEPER:
        if s>0:
            x,y,z=12.417,17.36+.46*lift,-5.831+.97*front
            pitch,yaw,roll=2+1.91*front,-4,2.33
            level=True
        else:
            x,y,z=-5.116,29.241+.391*pulse,-5.517+.347*front
            pitch,yaw,roll=-7,26,-14+3*side
    elif j==ASSAYER:
        if s>0:
            x,y,z=2.446,19.87+.434*pulse,-5.477+.713*front
            pitch,yaw,roll=5-2*front,8,13
        else:
            x,y,z=-7.84,23.191+.416*lift,-5.413+.417*front
            pitch,yaw,roll=-7,17,-4
            level=True
    elif j==SURVEYOR:
        if s>0:
            x,y,z=3.926,18.46+.46*lift,-6.517+.47*front
            pitch,yaw,roll=3,-11,-7
        else:
            x,y,z=-7.617,21.367+.371*pulse,-5.638+1.43*front
            pitch,yaw,roll=13+4.931*side,9,-12
    elif j==LOOKOUT:
        x,y,z=s*(4.119+.26*side),18.471+.491*lift,-6.141+.377*front
        pitch,yaw,roll=8+1.713*pulse,-7*s,9*s
        level=True
    if level:
        pitch,yaw,roll=angles(product(transpose(matrix(body)),matrix((pitch,yaw,roll))))
    return (x,y,z),(pitch,yaw,roll)
