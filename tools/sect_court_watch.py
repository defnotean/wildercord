"""The two sentries. One keeps time, the other keeps the gate roll."""
from math import sin, pi
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, F, Y
from sect_anatomy import HIP, SHOULDER, set_pose, stand
from sect_court_stitch import (LINEN, RIM, DARK, SHADE, boots, bare_arm, fist,
                               drop, lozenge, plume, doublet)
from sect_court_heads import lock, bun, sweep
from sect_court_pose import carry, matrix
from folk_art import HAND


def bell(a,x,y,z,size):
    def r(d,w):return R(y+d*size,w*size,w*size,w*.25*size,x,z)
    bands(a,[RIM,M,'shadowgold'],r(-.74,1.36),r(-.48,1.31),r(.17,.87),r(.33,.53))
    bevel(a,DARK,x,y-.77*size,z,1.22*size,.117*size,1.24*size)
    bevel(a,M,x,y-.89*size,z,.419*size,.58*size,.418*size)
    a.box(RIM,x+size*.184,y-.293*size,z-.521*size,.147*size,.497*size,.142*size,rz=13)


def braids(p,s,flowers=False):
    """Gather each pair at the ear. The bell ringer wears one braid
    in front and one behind the shoulder to leave room for a sword."""
    name='braid_'+('east' if s>0 else 'west')
    x=s*3.442
    y=28.121
    z=1.28 if flowers or s<0 else -1.327
    h=p.head.joint(name,x,y,z)
    n=10 if flowers else 7
    for j in range(n):
        u=j/n
        x=s*(3.45+1.786*sin(u*pi*.89)+2.563*u) if flowers else s*(3.542+1.171*sin(u*5.9))
        if flowers:
            z=1.438+2.153*sin(u*pi*.99)
        elif s<0:
            z=1.268+2.426*sin(u*pi*.68)
        else:
            z=-1.654-2.31*min(1,u*3.21)
            x-=1.38*u
        y=27.981-(1.316 if flowers else 1.197)*j
        width=1.383-u*.421
        turn=38 if j%2 else -28
        bevel(h,'locks',x,y,z,width*1.52,width*1.489,width*1.513,rz=turn*s)
        lock(h,x-s*.161,y+.128,z-width*.621,width*1.299,width*.714,width*.734,s*turn)
        lock(h,x+s*.108,y-.33,z-width*.686,width*1.12,width*.257,width*.48,s*turn,ink='raven_trim')
    z-=.287
    bevel(h,C,x,y-.847,z,1.714,.974,1.887,rz=6*s)
    bevel(h,M,x,y-.968,z,1.767,.286,1.926,rz=6*s)
    strip(h,'raven_trim',(x,y-1.156,z),(x+.521*s,y-2.657,z+.301),.72,.79,end=(1.189,1.061))
    if flowers:
        strip(h,C,(x,y-.762,z),(x+1.129*s,y-2.44,z-.24),.419,.382,end=(.615,.463))
    else:bell(h,x+.386*s,y-1.557,z-.596,.78)
    p.motion.append((name,(2.41,2.38,3.68),.481+.168*s))


def copper(p):
    sweep(p,14)
    bun(p,C,.911)
    a=p.head
    bevel(a,M,.669,34.291,1.461,4.484,.353,4.28,rz=-4)
    a.box('leather',.724,34.289,1.413,6.237,.381,.497,rz=3)
    lozenge(a,-2.52,34.18,1.413,.856)
    for s,_ in SIDES:
        # Copper curls frame the cheek, clear of the mouth plane.
        lock(a,3.811*s,29.007,-1.755,1.051,2.963,1.432,-16*s,6)
        lock(a,3.981*s,27.266,-1.962,1.429,1.878,1.431,24*s,9)
        lock(a,3.501*s,26.485,-2.281,.81,1.036,.929,-12*s,11)
        for k in range(3):
            x=(1.7+.31*k)*s
            a.box('freckles',x,27.722-.124*(k%2),-3.327,.124,.139,.061)
        braids(p,s)


def silver(p):
    h=p.head
    a=p.hair
    # The swept-back grey temples rise higher than the students'.
    bun(p,DARK,.917)
    for s,_ in SIDES:
        for j in range(3):
            lock(a,s*(.89+j*1.116),32.627-j*.579,-2.566,1.975,3.099,2.854,-s*(42-6*j),12)
        strip(a,'locks',(3.747*s,27.239,-2.113),(3.422*s,31.564,-1.946),1.313,2.31,
              end=(1.867,3.029),north='curls')
        lock(a,3.418*s,29.071,-3.145,.667,2.783,.827,9*s,11)
        lock(a,3.627*s,26.893,-2.248,1.127,2.651,1.216,-12*s)
        h.box('strand',s*1.33,29.499,-3.651,1.88,.234,.16,rz=s*12)
        h.box('freckles',s*1.934,27.783,-3.305,1.006,.127,.109,rz=s*11)
        strip(h,'raven_trim',(s*.078,27.519,-3.409),(s*2.262,26.63,-3.327),.577,.523,
              end=(.399,.428))
        strip(h,'strand',(s*.066,27.581,-3.509),(s*2.329,26.741,-3.401),.501,.413,
              end=(.287,.372))
        strip(h,'locks',(s*2.172,26.746,-3.402),(s*2.389,25.889,-3.214),.416,.431,
              end=(.227,.243))
        x=.589+s*1.468
        bevel(h,M,x,34.746,-.661,.589,1.667,.764,rz=-s*26)
        bevel(h,RIM,x+s*.556,34.468,-.393,.428,.862,.654,rz=-s*39)
    bevel(h,M,.601,34.108,1.487,4.911,.403,4.617,rz=-4)
    bevel(h,'shadowgold',.601,34.379,1.49,4.871,.143,4.438,rz=-4)
    lozenge(h,.589,34.64,-.768,1.03)
    cut(h,'locks',R(25.288,1.78,1.588,.43,0,-2.821),R(26.484,3.314,1.779,.396,0,-2.742))
    strip(h,'strand',(.103,26.29,-3.168),(-.086,24.916,-3.681),1.67,.927,end=(.861,.48))
    h.box(M,.781,34.42,1.412,6.217,.417,.67,rz=4)


def sleeves(p,s,senior):
    a=p.arms[s]
    x=SHOULDER*s
    # Stagger the shoulder scales. The narrow top ends above the
    # shoulder socket so the arm can rise through the collar.
    bands(a,C if senior else F,R(17.923,2.317,2.504,.518,x),R(20.48,3.869,4.067,.739,x),
          R(23.581,2.841,3.882,.603,x),R(24.11,1.83,2.751,.399,x))
    bevel(a,DARK,x,19.669,0,3.826,.822,3.968)
    bevel(a,M,x,19.36,0,3.717,.239,3.892)
    for j in range(2):
        y=21.883+j*1.497
        w=4.168-j*.421
        d=4.819-j*.612
        k=x+.342*s
        cut(a,SHADE,R(y-.881,w,d,.632,k,.092,-.18*s),
            R(y+1.237,w-.807,d-1.054,.618,k-.336*s,.112,-.15*s))
        bevel(a,M,k,y-.706,.092,w+.019,.437,d+.086,rz=-s*10,north='braid')
        bevel(a,C,k,y-.106,.102,w-.083,.894,d-.106,rz=-s*10)
    if senior:
        for j in range(3):
            plume(a,(x-.876*s,22.156+j*.34,-2.016),
                  (x+(2.531-j*.388)*s,22.761+j*1.067,-1.969-.046*j),.587)
    else:
        lozenge(a,x+.458*s,22.994,-2.171,.966)
    bare_arm(p,s,1.077 if senior else .94)
    a=p.fore[s]
    q=1.17 if senior else 1
    for j in range(2):
        v=14.831+2.384*j
        w=q*(2.178+.194*j)
        bevel(a,C if senior else DARK,x,v,-.094,w,1.059,w+.081)
        bevel(a,M,x,v-.381,-.094,w+.097,.278,w+.168)
    if senior:
        bevel(a,SHADE,x,16.062,-1.277,1.778,3.173,.601)
        strip(a,M,(x-.317*s,14.716,-1.582),(x+.327*s,17.639,-1.682),.283,.296)
        lozenge(a,x,16.277,-1.662,.898,DARK)
    else:
        bevel(a,'leather',x,15.987,-.117,2.248,.877,2.342)
        a.box(RIM,x,15.968,-1.296,.921,.712,.291,rz=5*s)
    fist(p,s,1.085 if senior else .971)


def skirts(p,senior):
    # Ringer's fitted guard is cut at the knee. The sentinel's heavier
    # tassets fall outside the shins, with a separately jointed back.
    height=6.64 if senior else 9.513
    for s,_ in SIDES:
        # Each stack rides a separate thigh. The bent knee need not
        # pass through a rigid leg guard to take a step.
        a=p.legs[s]
        x=2.767*s
        z=.042
        cut(a,DARK,R(height,4.517,6.208,.669,x,z,-s*.224),
            R(16.77,2.714,4.463,.638,2.021*s,z))
        n=4 if senior else 3
        for j in range(n):
            t=j/n
            y=height+(16.613-height)*t
            u=x*(1-.259*t)
            d=6.73-2.039*t
            k=4.597-1.63*t
            stripe=M if j==0 or not senior and j==2 else 'shadowgold'
            bevel(a,stripe,u,y,z,k+.16,.434,d+.087,rz=-s*8)
            cut(a,'iron' if senior else 'felt',R(y+.049,k,d,.59,u,z,-s*.147),
                R(y+(16.613-height)/n+.16,k-.351,d-.61,.547,u-.247*s,z,-s*.139))
            if senior or j==0:
                lozenge(a,u+1.076*s,y+1.017,z-d*.5+.015,.917,DARK)
            a.box('leather',u+1.683*s,y+.967,.196,k*.283,2.017,1.063,rz=s*9)
    a=p.skirt
    w=4.22 if senior else 3.654
    y=height-1.171
    cut(a,M,R(y,1.174*w,1.052,.224,-.341,-3.621,.157),
        R(17.772,w,.694,.126,0,-2.168))
    cut(a,C if senior else DARK,R(y+.343,1.019*w,.639,.107,-.278,-4.01,.151),
        R(17.618,.9*w,.621,.108,0,-2.576),north='bird' if senior else 'duskbird')
    a.box(M,-.349,y+.637,-4.37,w,.463,.262,rz=8,north='braid')
    cut(p.cape,SHADE,R(height-.891,9.541,1.137,.182,0,3.558,.087),
        R(17.822,5.826,1.31,.221,0,1.926))
    if senior:
        for s,_ in SIDES:
            strip(p.cape,C,(3.226*s,23.312,1.961),(6.117*s,height-1.19,4.204),
                  1.382,.973,end=(1.94,1.207))
            strip(p.cape,M,(3.469*s,23.187,2.466),(6.749*s,height-1.12,4.606),.36,.447)


def roll_and_keys(p):
    a=p.trim
    x=3.858
    z=-.89
    # The gate roll is tied through a leather case. The two brass keys
    # swing together on a second loop below the far knot.
    bevel(a,'leather',x,15.719,z,1.488,4.157,1.597,rz=11)
    bevel(a,LINEN,x-.432,17.871,z,1.251,1.171,1.301,rz=11)
    bevel(a,M,x-.192,16.819,z,1.708,.458,1.816,rz=11)
    b=a.joint('ward_keys',-3.08,17.72,-2.168)
    b.hoop(M,-3.469,16.791,-2.441,.879,.233,.254,n=9)
    for s,_ in SIDES:
        x=-3.491+s*.45
        y=15.083+s*.271
        bevel(b,M,x,y,-2.497,.294,2.291,.338)
        b.box(RIM,x+.147*s,y-.817,-2.49,.685,.491,.331)
    p.motion.append(('ward_keys',(5.37,6.186,7.1),.37))


def marshal(p,senior):
    if senior:silver(p)
    else:copper(p)
    doublet(p,DARK,1.046 if senior else .965,17.99,True)
    a=p.trim
    bevel(a,SHADE,0,24.341,-.35,4.363,1.437,3.896)
    bevel(a,M,0,24.634,-.35,4.391,.284,3.962)
    for s,_ in SIDES:
        strip(a,C,(s*2.286,24.43,-1.43),(-s*1.151,19.436,-2.642),
              1.239,.966,end=(1.18,.71))
        strip(a,RIM,(s*2.694,24.183,-1.901),(-s*.979,19.19,-2.964),.293,.377)
        sleeves(p,s,senior)
        x=HIP*s
        bands(p.legs[s],'felt',R(5.864,2.858,2.883,.618,x),
              R(7.823,3.754,3.998,.619,x+.266*s),R(14.918,3.362,4.01,.609,x))
        boots(p,s,.976 if senior else .913)
    if senior:
        for j in range(2):
            bevel(a,'iron',0,19.713+j*.9,0,6.632+j*.312,.924,4.586+j*.208)
            bevel(a,'steel',0,19.47+j*.9,0,6.759+j*.331,.258,4.694+j*.216)
        roll_and_keys(p)
    else:
        b=a.joint('chime',-2.671,18.627,-2.321)
        b.path(C,[(-2.671,18.51,-2.356),(-3.261,16.871,-2.843),(-3.004,15.744,-3.437)],.346)
        bell(b,-2.987,15.594,-3.446,1.369)
        p.motion.append(('chime',(5.812,7.32,11.83),.279))
        drop(p,a,'rank_tie',2.153,17.841,-2.727,5.364,C)
    skirts(p,senior)


def hammer(p):
    a=p.rig.joints['kit_mallet']
    a.boxes.clear()
    x=HAND
    y=Y
    z=-.24
    bevel(a,'leather',x,y+3.772,z,1.064,16.456,1.133)
    for j in range(5):
        bevel(a,C if j%2 else SHADE,x,y+(j-2)*.865,z,1.244,.783,1.312,rz=-6)
    for j in (-1,1):
        bevel(a,M,x,y+j*2.283,z,1.281,.49,1.341)
    bevel(a,M,x,y-4.327,z,1.49,.652,1.634)
    # Brass bosses enclose the end grain, with the striking face left bare.
    strip(a,'leather',(x,y+10,z-3.629),(x,y+10,z+3.729),3.288,3.697)
    strip(a,C,(x,y+10,z-1.84),(x,y+10,z+1.84),3.582,3.817)
    for s in (-1,1):
        strip(a,M,(x,y+10,z+s*1.881),(x,y+10,z+s*2.429),3.67,3.946)
        strip(a,'shadowgold',(x,y+10,z+s*3.197),(x,y+10,z+s*3.577),3.448,3.843)
        a.box(M,x+s*1.817,y+10,z,.311,1.898,1.897,rx=45)
        a.box(SHADE,x+s*2.011,y+10,z,.143,1.138,1.137,rx=45)


def on_watch(p,i):
    a=p.rig.clips['animation.'+p.role+'.idle']
    if i==14:
        # Preserve the existing .37 bell contact, but plant a lead foot
        # and lean into the mallet, with the other hand out for balance.
        gong=p.rig.clips['animation.ringer.bell']
        stand(gong,18,18,11)
        for joint,path in {
            'arm_left':{0:(9,-4,-8),.26:(14,6,-21),.37:(-27,-11,-34),
                        .49:(-14,-6,-21),.77:(9,-4,-8),1:(9,-4,-8)},
            'fore_left':{0:(43,-11,4),.26:(51,-18,-4),.37:(31,-7,2),
                         .49:(24,-13,1),.77:(43,-11,4),1:(43,-11,4)},
            'head':{0:(2,-4,-4),.25:(6,13,3),.37:(4,-5,-3),
                    .53:(7,-8,-4),.78:(1,-2,1),1:(2,-4,-4)}
            }.items():
            gong.tracks.setdefault(joint,{}).pop('rotation',None)
            gong.rot(joint,path)
        body=(-2,-14,3)
        look=(3,21,-4)
        stand(a,14,17,8)
        carry(a,1,matrix(body),(7.461,18.264,-5.719),(.741,-1,.301),(-8,11,-39),breath=.84)
        carry(a,-1,matrix(body),(-3.316,20.241,-4.533),(-.874,-1,.081),
              (1,7,156),breath=.83)
        set_pose(a,'hem',(-4,-3,-3),(.927,1.67,1.018),.173)
    else:
        body=(-3,11,-3)
        look=(-1,-16,3)
        stand(a,11,21,6,lead=-1)
        carry(a,1,matrix(body),(3.717,16.532,-6.526),(.67,-1,.55),
              (-4,19,107),breath=.33)
        carry(a,-1,matrix(body),(-2.129,19.281,-6.046),(-1,-1,.71),
              (5,19,127),breath=.45)
        set_pose(a,'hem',(-1,-4,3),(.613,1.27,.68),.61)
    set_pose(a,'body',body,(.681,.941,.681),.18)
    set_pose(a,'head',look,(-.824,2.624,.717),.38)
    set_pose(a,'cape',(-6,0,0),(2.531,2.687,.621),.42)
