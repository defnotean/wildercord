"""The two sentries. One keeps time, the other keeps the gate roll."""
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, Y
from sect_anatomy import HIP, set_pose, stand
from sect_court_stitch import LINEN, RIM, DARK, SHADE, boots, drop, lozenge
from sect_court_pose import carry, matrix
from folk_art import HAND


def bell(a,x,y,z,size):
    def r(d,w):return R(y+d*size,w*size,w*size,w*.25*size,x,z)
    bands(a,[RIM,M,'shadowgold'],r(-.74,1.36),r(-.48,1.31),r(.17,.87),r(.33,.53))
    bevel(a,DARK,x,y-.77*size,z,1.22*size,.117*size,1.24*size)
    bevel(a,M,x,y-.89*size,z,.419*size,.58*size,.418*size)
    a.box(RIM,x+size*.184,y-.293*size,z-.521*size,.147*size,.497*size,.142*size,rz=13)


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
            R(16.77,2.714,4.463 if senior else 3.861,.638,2.021*s,z))
        n=4 if senior else 3
        for j in range(n):
            t=j/n
            y=height+(16.613-height)*t
            u=x*(1-.259*t)
            d=6.73-2.039*t
            k=4.597-1.63*t
            stripe=M if j==0 or not senior and j==2 else 'shadowgold'
            bevel(a,stripe,u,y,z,k+.16,.434,d+.087,rz=-s*8)
            if j==0:
                # The inside of the greave shows in a seated pose.
                # Leave a brass welt around the dark inner lining.
                bevel(a,DARK,u-.021*s,y-.206,z,k-.436,.179,d-.621,rz=-s*8)
            # The first scale runs under the waistband. Trim the
            # hidden edge so it cannot peek out through the front
            # facing when the torso turns against the planted thigh.
            rim=.61 if senior or j<n-1 else 1.611
            cut(a,'iron' if senior else 'felt',R(y+.049,k,d,.59,u,z,-s*.147),
                R(y+(16.613-height)/n+.16,k-.351,d-rim,.547,u-.247*s,z,-s*.139))
            if senior or j==0:
                lozenge(a,u+1.076*s,y+1.017,z-d*.5+.015,.917,DARK)
            a.box('leather',u+1.683*s,y+.967,.196,k*.283,2.017,1.063,rz=s*9)
    from sect_court_houses import panel
    panel(p,senior)
    cut(p.cape,DARK,R(16.334,5.911,1.308,.194,0,1.977),
        R(23.116,4.992,1.03,.207,0,1.822))
    for s in (-1,1):
        strip(p.cape,C,(2.014*s,22.997,1.823),
              (3.122*s,16.837,2.224),.634,.626,end=(.852,.784))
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
    from sect_court_houses import whiskers, plait
    if senior:whiskers(p)
    else:
        for s,_ in SIDES:plait(p,s)
    from sect_court_houses import watchcoat, watch_sleeve
    watchcoat(p,senior)
    a=p.trim
    for s,_ in SIDES:
        watch_sleeve(p,s,senior)
        x=HIP*s
        bands(p.legs[s],'felt',R(5.864,2.858,2.883,.618,x),
              R(7.823,3.754,3.998,.619,x+.266*s),R(14.918,3.362,4.01,.609,x))
        boots(p,s,.976 if senior else .913)
    if senior:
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
