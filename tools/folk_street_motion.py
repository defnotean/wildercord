"""Author palms in the chest frame. The hand and its carrying surface
move as one. The long key, cane, broom and halberd rest on the ground.
"""
from math import sin,pi,radians,hypot,degrees,atan2
from rig_art import SIDES
from sect_anatomy import set_pose,stand,SHOULDER,TOP,ELBOW,PALM,angles,transpose
from sect_youth import solve
from folk_motion import matrix, product
from folk_street_stalls import BREAD_LOAD,MARKET_LOAD
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)


# Body, head, stance (spread, yaw, step, leading side), right and left
# palm goals. The pole determines the elbow silhouette. A third rotation
# places the grip in the chest frame, independently of the elbow.
POSES=(
    ((1,-3,-1),(10,17,-3),(6.1,12,2.7,1),
     ((6.184,17.214,-7.067),(1,-1,.24),(16,-8,-6)),
     ((-7.327,18.973,-5.731),(-1,-.96,.44),(11,-11,14))),
    ((1,-11,1),(18,15,-2),(11.8,14,2.2,-1),
     ((9.378,18.984,-6.603),(1,-1,.56),(0,7,-5.9)),
     ((-7.017,15.163,-4.47),(-1,-.43,.79),(17,8,-29))),
    ((2,-4,-1),(12,16,-5),(13.1,16,3.1,1),
     ((6.391,23.114,-7.237),(1,-.51,.19),(28,21,-38)),
     ((-8.203,16.423,-3.346),(-1,-.27,.331),(0,0,-3))),
    ((-1,13,1),(26,8,4),(7.8,14,1.1,1),
     ((.169,18.245,-6.433),(1,-1.323,.471),(-2,-3,0)),
     ((-10.166,28.857,-4.628),(-.69,-1,.24),(7,-8,-11))),
    ((-2,11,-1),(14,7,-4),(5.31,13,2.7,1),
     ((5.761,*BREAD_LOAD),(1,-1,.3),(0,0,0)),
     ((-5.761,*BREAD_LOAD),(-1,-1,.3),(0,0,0))),
    ((0,6,1),(21,11,-6),(6.51,19,2.867,1),
     ((4.871,17.167,-3.771),(1,.11,.14),(12,-21,-23)),
     ((-6.717,22.456,-4.743),(-1,-1,.13),(-4,7,27))),
    ((1,-5,-.7),(13,11,3),(11.513,16,3.717,1),
     ((9.071,16.733,-5.836),(1,-1,.09),(-4,-6,2)),
     ((-10.126,26.391,-6.143),(-1,-1,.23),(2,-11,3))),
    ((1,0,-1),(15,8,3),(4.7,10,1.93,-1),
     ((5.186,17.421,-7.177),(1,-.84,.47),(-2,-7,1)),
     ((-7.688,21.911,-5.67),(-1,-1,.42),(4,-8,14))),
    ((1,3,1),(13,9,1),(6.31,8,2.227,-1),
     ((3.747,17.897,-6.979),(1,-.171,.133),(4,-27,-18)),
     ((-8.449,24.473,-4.782),(-1,-1.4,-.19),(5,-18,7))),
    ((1,-5,1),(17,4,4),(8.24,18,2.897,1),
     ((13.167,22.118,-3.616),(.31,-1,.593),(9,-8,-13)),
     ((-5.707,23.831,-5.927),(-1,-1,.43),(3,8,3))),
    ((1,-11,1),(4,7,-5),(12.21,19,3.671,-1),
     ((7.041,14.401,-2.468),(1,-.25,.77),(189,7,14)),
     ((-4.244,17.451,-3.471),(-1,-.19,.17),(0,0,0))),
    ((0,-8,-2),(23,14,2),(5.4,11,3.183,1),
     ((6.132,20.437,-5.018),(1,-.53,.71),(1,-26,2)),
     ((-11.463,25.607,-4.997),(-1,-.81,.27),(0,-8,0))),
    ((-1,-10,-1),(12,29,-2),(16.94,19,2.64,1),
     ((10.031,21.888,-2.584),(.173,-1,.664),(0,6,.8)),
     ((-5.693,18.21,-3.992),(-1,-.094,.29),(2,9,3))),
    ((0,-11,-2),(18,16,-4),(6.524,16,4.311,1),
     ((8.432,15.562,-2.493),(1,-1,.21),(0,4,0)),
     ((-6.984,22.343,-4.572),(-1,-1,.21),(0,-8,9))),
    ((-2,7,-2),(20,17,3),(5.1,14,3.517,1),
     ((5.561,*MARKET_LOAD),(1,-1,.27),(0,0,0)),
     ((-5.561,*MARKET_LOAD),(-1,-1,.27),(0,0,0))),
    ((-2,1,-1),(16,8,1),(5.334,14,3.647,1),
     ((4.613,17.161,-5.462),(1,-.208,.027),(5,-13,-1)),
     ((-9.373,18.271,-5.273),(-1,-.81,.074),(1,5,4.1))),
)
TIDE=(
    (((.218,17.977,-6.414),(1,-.737,.519),(-7,-13,-11)),
     ((-9.371,16.723,-4.819),(-1,-.71,.41),(0,7,0))),
    (((7.747,16.761,-5.487),(1,-.88,.54),(0,4,0)),
     ((-8.049,16.126,-4.719),(-1,-.61,.74),(0,9,0))),
    (((8.417,19.741,-4.633),(1,-1,.33),(-3,-3,7)),
     ((-9.913,17.341,-5.223),(-1,-.66,.29),(0,4,0))),
)


def reach(f,s,hand):
    position,pole,tool=hand
    x,y,z=position
    if f.job==SWEEP and hasattr(f,'workshop'):
        # The brush and pail hang from their wrists. Follow the tighter
        # pivot here too, including the outswing past a leading boot.
        x*=.867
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


def hand_pose(f,s):
    # In the illustrated register the clerk offers the gilt edge out
    # over the near hip. The pen hand is bent and level with the clasp.
    # Return to the same contact surface for every writing stroke.
    if f.first and f.job==DESK:
        if s>0:return (7.317,16.992,-6.611),(.29,-1,.253),(-16,3,3)
        return (-7.877,20.531,-5.993),(-.919,-1.82,.166),(4,-7,17)
    if f.first and f.job==MASTER and s>0:
        return (9.888,18.813,-5.617),(1,-.788,.19),(0,11,-5.9)
    if f.first and f.job==SMITH:
        # The haft sits in the notch ahead of the shoulder. Fold the free
        # elbow back and let the glove touch the outside of the hip belt.
        if s>0:return (4.836,22.394,-5.563),(1.42,-.911,.137),(23,53,-34)
        return (-7.087,15.931,-2.789),(-1,.143,.022),(1,3,-12)
    if f.first and f.job==SWEEP and not getattr(f,'onstage',False) and not hasattr(f,'workshop'):
        if s>0:return (8.821,15.758,-2.711),(1,-1,.21),(0,4,0)
        # On the ground, carry the fan outside the near boot. The
        # floor solver still sights the lowest twig on every frame.
        return (-7.511,22.343,-5.276),(-1,-.81,.23),(3,-8,-2)
    if f.first and f.job==HERALD and s>0:
        # Reach past the cordon with an upturned palm. These exposed
        # fingers follow the forearm rather than the trumpet socket.
        return (11.761,23.173,-5.572),(.331,-1,.554),(9,-8,-13)
    if f.first and f.job==HERB:
        # The mortar sits across the forearm. Present the bloom high
        # enough to study, with the elbow out of the hanging spray.
        if s>0:return (-.817,18.292,-6.214),(1.346,-1.058,.551),(-2,1,-1)
        return (-10.72,28.489,-4.731),(-.836,-1.722,.213),(6,-6,-8)
    if f.first and f.job==TAILOR:
        if s>0:return (4.996,16.986,-3.263),(1.212,.013,-.271),(17,-19,-25)
        return (-6.322,23.766,-4.526),(-.767,-1.764,.418),(3,-13,31)
    if f.first and f.job==MASON:
        # Rest one palm on the outside edge of the belt. The whole
        # shaft should lean out from the leg with the mallet on stone.
        if s>0:return (7.927,14.493,-1.497),(1,-.847,.173),(187,8,14.51)
        return (-4.153,17.131,-2.981),(-1,.117,.259),(1,-11,16)
    if f.first and f.job==NOBLE:
        # Fold the free sleeve along the edge of the train. Keep the other
        # wrist on the bird's head while the hand turns outward.
        if s>0:return (4.074,17.119,-5.313),(1,-.332,.218),(-16,-31,-8)
        return (-9.606,18.213,-5.978),(-1,-.98,.32),(2,9,6)
    if f.first and f.job==SCHOLAR:
        if s>0:return (5.694,17.471,-7.129),(1,-.674,.137),(-2,2,1)
        return (-6.411,21.618,-6.239),(-.833,-1.358,.326),(-4,-6,12)
    if f.first and f.job==CLERIC:
        if s>0:return (6.088,20.256,-5.343),(1,-.679,.611),(-9,-18,-9)
        return (-10.583,26.628,-4.763),(-1,-.937,.382),(3,-12,-4)
    # The illustrated keeper wears a belt seal. His three colleagues
    # carry the full scroll in front of the mantle, past the elbow.
    if s<0 and f.job==MASTER and not f.first:
        return (-8.771,17.338,-6.633),(-1,-.43,.79),(3,3,-39)
    pair=TIDE[f.v-1] if f.job==SAILOR and f.v else POSES[f.job][3:]
    return pair[int(s<0)]


def offsets(f):
    torso,head,stance=POSES[f.job][:3]
    # Leave the apprentices' cuts free to settle into their own habits.
    # Turning the clerk's chest exposes the upper surface of the ledger.
    if f.first:
        if f.job==DESK:
            torso,head,stance=(0,4,-2),(11,15,-1),(7.29,15,1.48,1)
        elif f.job==MASTER:
            torso,head,stance=(0,-7,0),(13,17,-1),(10.671,17,1.33,-1)
        elif f.job==SMITH:
            torso,head,stance=(0,6,-2),(16,17,-5),(11.899,18,1.563,1)
        elif f.job==SWEEP and not getattr(f,'onstage',False) and not hasattr(f,'workshop'):
            torso,head,stance=(0,-3,-3),(12,27,-5),(7.612,18,3.516,1)
        elif f.job==HERALD:
            torso,head,stance=(1,3,0),(17,12,1),(9.337,23,2.511,1)
        elif f.job==HERB:
            torso,head,stance=(1,6,-1),(13,14,-9),(6.26,13,1.071,1)
        elif f.job==TAILOR:
            # Heel back beneath the train, light forward foot out.
            torso,head,stance=(-2,3,-3),(14,15,-5),(10.41,14,3.717,1)
        elif f.job==WATCH:
            # Both heels and both grips are shared with the combat draw.
            head=(11,22,-1)
        elif f.job==CLERIC:
            torso,head,stance=(1,-6,-2),(19,18,-3),(7.404,11,3.188,1)
        elif f.job==MASON:
            torso,head,stance=(1,-3,-1),(11,23,-6),(10.357,16,1.989,-1)
        elif f.job==NOBLE:
            torso,head,stance=(-2,5,-2),(17,22,-1),(6.962,18,1.835,1)
        elif f.job==SCHOLAR:
            torso,head,stance=(0,2,-1),(19,14,-5),(6.744,14,1.663,-1)
    if f.job==SAILOR and f.v:
        torso,head,stance=(
            ((1,-6,1),(6,12,4),(6.31,13,1.817,-1)),
            ((-2,3,-1),(8,7,1),(7.17,12,3.043,1)),
            ((-1,-4,1),(5,4,1),(9.71,15,2.756,1)))[f.v-1]
    if not f.first:
        a,b,c=head
        head=a-3+f.v,b+(5,7,-8,11)[f.v],c+(1,4,-4,-6)[f.v]
    joints={'body':torso,'head':head}
    for s,side in SIDES:
        hand=hand_pose(f,s)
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
        (.117,7.387,23.618,-7.317,36,9,-22),
        (.231,8.424,26.388,-6.517,33,1,-8),
        (.269,8.447,24.623,-8.237,1,2,-6),
        (.313,6.761,20.711,-8.573,-49,1,-4),
        (.34,4.298,19.792,-7.811,-86,0,0),
        (.392,4.461,19.521,-8.513,-63,-3,-2),
        (.488,7.316,22.113,-8.477,-16,-4,-4),
        (.58,8.291,25.068,-7.027,23,0,-7),
        (.628,8.191,22.672,-8.393,-16,-2,-9),
        (.69,5.147,20.157,-7.935,-86,0,0),
        (.77,4.824,19.382,-8.511,-67,1,-3),
        (.867,8.113,20.677,-7.643,3,4,-9),
        (.937,6.641,23.192,-7.267,30,19,-36)),
    (HERB,1):(
        (.21,1.146,17.661,-6.798,1,7,3),
        (.53,1.391,16.867,-6.726,4,-8,-4),
        (.7,1.372,16.981,-6.712,1,-4,-1)),
    (HERB,-1):(
        # Smell the blossom at arm's length, then turn the wrist and
        # lower the trailing flowers over the mortar below the chin.
        (.181,-9.721,25.127,-5.217,7,-7,5),
        (.336,-7.591,23.169,-7.322,1,3,-29),
        (.486,-2.221,23.975,-7.577,3,1,-57),
        (.613,-1.991,24.282,-7.334,-2,3,-62),
        (.728,-2.351,24.208,-7.695,1,1,-57),
        # Lift the second cluster past the pestle before drawing it back.
        (.807,-5.231,24.806,-8.134,4,-3,-34),
        (.883,-8.473,24.319,-6.898,5,-7,-13)),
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
        (.23,4.717,17.593,-7.336,3,-9,-3),
        (.47,4.781,17.948,-7.339,-2,-5,2),
        (.682,5.347,17.981,-7.246,-3,-8,7)),
    (BANKER,-1):(
        (.136,-6.321,23.891,-6.817,11,-3,7),
        (.344,-3.741,23.42,-7.334,12,5,-11),
        (.479,-3.667,23.474,-7.227,8,4,11),
        (.681,-4.399,22.139,-7.212,5,9,-8),
        (.821,-7.171,21.169,-6.929,3,-18,7)),
    (MASON,1):(
        (.188,7.267,16.157,-4.919,217,-1,4),
        (.328,7.776,21.169,-7.43,316,7,4),
        (.432,7.818,23.18,-7.193,341,3,17),
        (.563,8.337,20.867,-6.844,291,-7,-8),
        (.742,7.939,17.164,-5.518,247,3,-11)),
    (CLERIC,1):(
        # Trace the blessing with the free hand as the censer passes.
        # Settle over the hanging stole while the chains swing out.
        (.188,5.573,20.912,-6.237,6,-21,4),
        (.334,5.882,22.475,-6.942,-8,-28,-7),
        (.491,4.637,21.846,-7.813,-16,-26,-17),
        (.666,4.311,20.826,-7.628,-6,-31,-13),
        (.817,5.319,20.164,-6.391,3,-23,-2)),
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
# At closure both tips meet on the centreline of the pivot.
SHEARS=degrees(atan2(1.785,9.473-2.437))


def cutting(a):
    for s,side in SIDES:
        key='snip'+str(1+s)
        # Keep the four original snips. Greater force never folds the
        # blades through one another, leaving an open V on the far side.
        values=a.tracks[key]['rotation']
        continuous(a,key,{float(second)/a.seconds:(0,0,-s*SHEARS*min(1,abs(rot[2])/15))
                          for second,rot in values.items()})


# On duty the sentry rests the ferrule on the ground and stands
# one hand higher up the haft. The grip returns to the combat hold
# for walking and the two-handed defence. No new weapon geometry.
POST_GRIP=5.721

# Ground-bearing socket, tool length, depth and lowest brass or reed allowance.
FLOOR={(MASTER,1):(18.593,-.837,.132),(NOBLE,-1):(17.94,-.557,.129),
       (WATCH,1):(16.031,-1.12,.096),(SWEEP,-1):(21.59,-1.239,.472)}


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
    wrist=a.rig.joints[name].data['parent']=='fore_'+side
    result={}
    for i in range(17):
        t=i/16
        upper=matrix(shift(a,'arm_'+side,t))
        if wrist:upper=product(upper,matrix(shift(a,'fore_'+side,t)))
        body=matrix(shift(a,'body',t))
        follow=shift(a,'arm_'+side,max(0,t-.109/a.seconds))[0]
        lag=follow-shift(a,'arm_'+side,t)[0]
        hang=matrix((3+.27*lag+2.671*sin(2*pi*t+s*.21),0,s*4.811))
        result[t]=angles(product(transpose(product(body,upper)),hang))
    continuous(a,name,result)


def level(a,t,hand,world,job,s):
    x,y,z=hand
    length,dz,allowance=FLOOR[job,s]
    if job==WATCH:length+=POST_GRIP
    torso=matrix(shift(a,'body',t))
    if job==SWEEP:
        # The bundle is a fan. At a rake, its outside twigs touch
        # the paving before the central handle would reach the floor.
        allowance+=4.377*abs(sin(radians(world[2])))+1.657*abs(sin(radians(world[0])))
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


# Mouthpiece length and side-fired throat. The horn is sighted from the
# speaker's moving lip, so it doesn't bury itself in a cheek on a turn.
HORN_AXIS=(-34,0,84)
HORN_MOUNT=(0,3.323,-.707)
HORN_THROAT=3.524
CALL=(
    (0,2.171,4,14,-7),(.143,2.611,9,16,-2),(.241,1.563,1,3,-3),
    (.367,1.519,-4,6,-7),(.638,1.534,3,9,-6),
    (.817,2.773,5,17,6),(1,2.171,4,14,-7))


def announce(a,t,name,open_call=False):
    if name=='work':
        distance,*tool=interpolate(t,CALL)
    else:
        distance,*tool=CALL[0][1:]
    if open_call:
        # Angle the opening out towards the listeners without breaking
        # the axis where the bell meets the mouthpiece on a turn.
        take=1-min(1,min(t,1-t)/.143) if name=='work' else 1
        tool[1]-=30.2*take
        tool[2]-=1.7*take
        distance-=.293*take
    lip=apply(matrix(shift(a,'head',t)),(-.856,1.435,-3.81))
    # Extend the bore to the mouth and recover the handle from it.
    along=apply(matrix(HORN_AXIS),(0,-HORN_THROAT-distance,0))
    offset=apply(matrix(tool),tuple(x+y for x,y in zip(HORN_MOUNT,along)))
    return lip[0]-offset[0],25.19+lip[1]-offset[1],lip[2]-offset[2],*tool


# Keep the fan below the eyes, raise the catch outside the coat, and
# bring the beam of the scale to eye level with the other arm free.
WATERFRONT={
    (0,-1):((.226,-11.063,27.491,-6.219,-1,-13,0),
            (.443,-11.743,26.676,-7.114,0,18,0),
            (.631,-11.731,24.516,-6.073,0,-11,-1),
            (.822,-10.341,23.614,-6.739,-2,-7,-3)),
    (1,1):((.17,-.831,18.823,-5.972,1,-7,-11),
           (.425,.132,18.217,-6.731,-1,4,-12),
           (.614,1.233,18.793,-6.192,4,-17,-27),
           (.802,2.721,17.261,-5.383,5,-7,8)),
    (1,-1):((.51,-9.683,17.161,-5.074,0,-9,0),
            (.732,-11.261,22.447,-5.251,0,-11,0),
            (.887,-10.351,20.76,-5.114,2,-3,-1)),
    (2,1):((.24,7.931,20.833,-6.177,0,4,0),
           (.51,7.691,25.43,-7.663,0,-9,0),
           (.77,8.293,21.473,-6.916,0,-6,0)),
    (2,-1):((.24,-8.393,22.846,-5.617,0,11,0),
            (.51,-7.678,20.188,-6.617,0,12,0),
            (.77,-7.986,19.207,-5.817,0,-7,0)),
    (3,-1):((.29,-9.691,19.973,-6.154,0,7,0),
            (.51,-8.912,21.332,-8.013,0,3,0),
            (.63,-10.092,17.521,-5.464,0,-9,0)),
    (3,1):((.22,10.191,21.924,-6.537,-4,16,2),
           (.46,8.911,23.021,-7.812,4,-14,9),
           (.53,12.121,19.283,-4.673,-8,-7,-9),
           (.734,9.621,20.893,-5.697,-3,-4,-4)),
}


def balances(a):
    # The beam may tip under a test weight. Each hanging brass pan
    # hangs from its own end of the beam, swinging only a few degrees.
    axis='carried_net'
    clock={n/32 for n in range(33)}
    clock.update(min(float(t)/a.seconds,1) for t in a.tracks.get(axis,{}).get('rotation',{}))
    for side in (-1,1):
        track={}
        for t in clock:
            swing=shift(a,axis,t)
            lag=shift(a,axis,max(0,t-.124/a.seconds))
            q=matrix((.319*lag[0],swing[1],.177*lag[2]))
            track[t]=angles(product(transpose(matrix(swing)),q))
        continuous(a,'balance_'+str(side+1),track)


def direct(a,f,s,side,name,aside):
    job=f.job
    work=name=='work'
    ground=(job,s) in FLOOR
    writing=job==DESK and work
    trumpet=job==HERALD and s<0
    hanging={(CLERIC,-1):'censer',(SWEEP,1):'pail'}.get((job,s))
    if job==SAILOR and s<0:hanging='bait' if f.v==3 else 'cod'
    balanced=job in (HERB,SCHOLAR) and s==1 or hanging or job==SAILOR and f.v==2
    cargo=job in (BAKER,MARKET)
    guided=WORK.get((job,s)) if work else aside.get(s)
    if work and job==SAILOR:guided=WATERFRONT.get((f.v,s))
    if work and job==MASTER and s<0 and not f.first:
        # Offer the scroll above the bracer, then turn the seal inward
        # while reading it before lowering the off hand.
        guided=((.19,-9.321,18.678,-6.982,6,11,-47),
                (.48,-7.972,20.672,-8.361,-7,11,-38),
                (.71,-6.942,21.017,-8.621,-11,4,-28))
    if name=='repair' and job==MASON and s==1:guided=REPAIR
    if not (cargo or ground or guided or writing or trumpet or balanced
            or job==MASON and s==1):return False
    hand=hand_pose(f,s)
    initial,pole,tool=hand
    rest=(*initial,*tool)
    frames=[(0,*rest),*(guided or []),(1,*rest)]
    if name=='repair':
        # The rapid repair cycle starts at the low guard and returns there.
        frames[0]=(0,7.117,16.163,-4.341,204,2,6)
        frames[-1]=(1,*frames[0][1:])
    times={i/16 for i in range(17)}
    times.update(frame[0] for frame in frames)
    if trumpet:
        times.update(float(t)/a.seconds for t in a.tracks['head']['rotation'])
        if work:
            times.update(frame[0] for frame in CALL)
            times.update(i/48 for i in range(48))
    if writing:
        times.update(frame[0] for frame in (*STROKE,*WORK[DESK,1]))
        times.update((.088,.832,.924))
        times.update(i/64 for i in range(11,49))
    for joint in (('apples','loaves') if cargo else ('body',)):
        for track in a.tracks.get(joint,{}).values():
            times.update(min(1,float(t)/a.seconds) for t in track)
    names=('arm_'+side,'fore_'+side,'grip_'+side)
    curves=[{}, {}, {}]
    pendulum={}
    if hanging:
        times.update(float(t)/a.seconds for t in a.tracks[hanging]['rotation'])
    for t in sorted(times):
        v=write(t,rest) if writing and s<0 else interpolate(t,frames)
        if trumpet:v=announce(a,t,name,f.first)
        palm=v[:3]
        orient=v[3:]
        if cargo:
            basket='loaves' if job==BAKER else 'apples'
            rot=matrix(shift(a,basket,t))
            offset=shift(a,basket,t,'position')
            p=apply(rot,(initial[0],0,0))
            palm=(p[0]+offset[0],initial[1]+p[1]+offset[1],initial[2]+p[2]+offset[2])
        if hanging:
            # The pin at the palm is free to turn. Counter the wrist so
            # a hanging censer or pail doesn't follow the hand's roll.
            px,py,pz=shift(a,hanging,t)
            k={
                'censer':.691 if work else .351,
                'pail':.679 if work else .546,
                'cod':.521 if work else .414,
                'bait':.661 if work else .417,
            }[hanging]
            outward=3.431 if hanging=='pail' else 0
            if hanging=='cod' and not f.v:outward=-4.137
            sway=matrix((k*px,.621*py,k*pz+outward))
            pendulum[t]=angles(product(transpose(matrix(orient)),sway))
        if balanced:orient=angles(product(transpose(matrix(shift(a,'body',t))),matrix(orient)))
        if ground:palm,orient=level(a,t,palm,orient,job,s)
        if job==HERB and s==1 and name=='greet':
            # Offer the bowl at arm's length, clear of the falling collar.
            x,y,z=palm
            bow=sin(pi*t)**2
            palm=x+1.547*bow,y+.716*bow,z-(2.311 if f.first else 1.689)*bow
        if job==SCHOLAR and s==1 and name=='greet':
            x,y,z=palm
            bow=sin(pi*t)**2
            palm=x+.467*bow,y+.627*bow,z-.937*bow
        if job==MASON and s==1 and name in ('idle','talk','greet'):
            # Ease the hammer back toward the street as the right shoulder rises.
            x,y,z=palm
            roll=shift(a,'body',t)[2]
            palm=x,y-.061*max(0,roll),z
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
    if job==WATCH and ground:
        # Translation takes place in the forearm frame, before the
        # wrist rotates. Slide the haft, then offset the leather back
        # along its own axis. The solver still controls the actual hand.
        a.move('grip_right',{t:apply(matrix(v),(0,-POST_GRIP,0)) for t,v in curves[2].items()})
        a.move('gauntlet_hold',{0:(0,POST_GRIP,0)})
    if hanging:continuous(a,hanging,pendulum)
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


def low_edges(cape):
    # Use the real chamfered endpoints of gold tassels and fur binding.
    # The crown, shoulders, etc. cannot reach the road in these actions.
    for box in cape.boxes:
        x,y,z=box['origin']
        w,h,d=box['size']
        if y>6:continue
        pivot=box.get('pivot',(0,0,0))
        rotate=matrix(box.get('rotation',(0,0,0)))
        ends=box.get('wildercord_sections',[(0,0,w,d,0,0,0)]*2)
        for i,(dx,dz,width,depth,r,tilt,fall) in enumerate(ends):
            for u,v in ((r,0),(0,r)):
                for sx in (-1,1):
                    for sz in (-1,1):
                        a=sx*(width*.5-u)
                        b=sz*(depth*.5-v)
                        p=(x+w*.5+dx+a,y+h*i+a*tilt+b*fall,z+d*.5+dz+b)
                        q=apply(rotate,tuple(t-o for t,o in zip(p,pivot)))
                        if q[1]+pivot[1]<1.741:
                            yield tuple(t+o-s for t,o,s in zip(q,pivot,cape.point))


def train(a):
    # Roll the train around the shoulders on a deep bow, just far enough
    # for its lowest corner to clear the paving. The short side floats.
    cape=a.rig.joints['cape']
    points=tuple(low_edges(cape))
    clock={n/32 for n in range(33)}
    for joint in ('cape','body','root'):
        for track in a.tracks.get(joint,{}).values():
            clock.update(min(float(t)/a.seconds,1) for t in track)
    result={}
    for t in clock:
        body=matrix(shift(a,'body',t))
        dx,dy,dz=shift(a,'cape',t,'position')
        x,y,z=cape.point
        height=14.18+shift(a,'root',t,'position')[1]+apply(body,(x+dx,y+dy-14.18,z+dz))[1]
        pitch,yaw,roll=shift(a,'cape',t)
        for _ in range(4):
            row=product(body,matrix((pitch,yaw,roll)))[1]
            low,side=min((height+sum(v*u for v,u in zip(row,p)),p[0]) for p in points)
            if low>.116:break
            roll+=degrees((.123-low)/side)
        result[t]=(pitch,yaw,roll)
    continuous(a,'cape',result)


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
        if f.first and f.job in (MASON,NOBLE) and name in ('idle','work','walk','talk','greet'):
            # Leave a little visible neck between the collar and chin.
            y=.379 if f.job==MASON else .557
            track=a.tracks.get('head',{}).get('position')
            if track:
                for xyz in track.values():xyz[1]=round(xyz[1]+y,5)
            else:a.move('head',{0:(0,y,0),1:(0,y,0)})
        if name=='walk':
            from folk_street_walk import walking
            walking(a,f)
            if f.job in (HERALD,NOBLE):train(a)
            continue
        if name in ('work','greet','talk','repair'):
            stand(a,*stance)
        if name=='work' and f.job==TAILOR:cutting(a)
        if name=='work' and f.job==SAILOR and f.v==3:
            # Follow the crab on the right, flinching back from its claws.
            for joint in ('head','body'):
                for key in a.tracks[joint]['rotation'].values():
                    key[1],key[2]=-key[1],-key[2]
        if name in ('study','drink','lunch','row'):
            for d in a.tracks['root']['position'].values():
                d[1]=round(d[1]-2.84,5)
        if name in ('idle','work','greet','talk','repair'):
            from folk_street_habits import business
            aside=business(a,f) if name=='idle' else {}
            for s,side in SIDES:
                if not direct(a,f,s,side,name,aside) and name!='idle':
                    settle(a,base,side)
        if f.job in (SMITH,MASON) and name in ('idle','work','greet','talk','repair'):
            apron(a,f,name)
        if f.job in (HERALD,NOBLE) and name in ('idle','work','greet','talk'):
            train(a)
        if f.job==SAILOR and f.v==2 and name in ('idle','work','greet','talk'):
            balances(a)
        if f.job==DESK and f.first:
            if name=='sleep':set_pose(a,'drape_left',(-7,-17,5))
            else:cuff(a,-1,'left')
        if f.job in (CLERIC,SCHOLAR,NOBLE):
            for s,side in SIDES:
                if name=='sleep':set_pose(a,'drape_'+side,(-7,s*17,-s*5))
                else:cuff(a,s,side)
