"""An articulated figure measured in sixteenths of a block.

Anatomy has its own rest lengths. The workshop's collection of hand
props is rebased once, including every animated piece of the tool. The
corresponding live two-link solve for a fencing exchange is FencerFit.
"""
from math import atan2, asin, cos, degrees, radians, sin, sqrt
from rig_art import SIDES, vector, tone
from folk_motion import product, matrix, facing
from folk_art import HAND
from sect_art import Y, C, U, M
from carving import ring as R, cut, bands, strip, bevel

HINGE=14.18
HIP=1.79
HIGH=14.54
KNEE=7.19
BOOT=1.46
SHOULDER=4.03
TOP=23.44
ELBOW=18.41
PALM=13.56
CHIN=25.89


def pivot(j,x,y,z):
    j.point=(x,y,z)
    j.data['pivot']=vector(j.point)


def skin(mat,x,y,w,h):
    # Flesh has no baked-in wood grain or dark edge at a joint. Light
    # carries over between adjacent sections of cheek, chin and arm.
    return mat,3 if w<3 or x<w-1 or h<=3 else 2


def frame(p):
    p.rig.skin.brushes['skin']=skin
    j=p.rig.joints
    pivot(p.body,0,HINGE,0)
    pivot(p.head,0,25.19,0)
    pivot(p.face,0,25.19,0)
    pivot(p.mouth,0,27.12,-3.14)
    pivot(p.lids,0,29.2,-3.49)
    pivot(p.trim,0,18,0)
    pivot(p.skirt,0,17.52,0)
    pivot(p.pack,0,21.24,2)
    pivot(p.cape,0,23.4,2.27)
    for s,suffix in SIDES:
        pivot(p.legs[s],s*HIP,HIGH,0)
        pivot(j['shin_'+suffix],s*HIP,KNEE,0)
        pivot(j['foot_'+suffix],s*HIP,BOOT,0)
        pivot(p.arms[s],s*SHOULDER,TOP,.12)
        pivot(p.fore[s],s*SHOULDER,ELBOW,0)
        # Grips are rebased after all working equipment has been made.
        p.fore[s].joint('hand_'+suffix,s*SHOULDER,PALM,-.24)
    return p


def equip(p):
    for s,_ in SIDES:
        p.grip[s].translate(s*(SHOULDER-HAND),PALM-Y,0)


def yarn(p,colors):
    bank=p.rig.skin
    for name,spec in colors.items():
        if name not in bank.order:bank.order[name]=len(bank.order)
        bank.color[name]=tone(spec)


def swatch(p,name,ink,values):
    """A chart of ramp indices in top-to-bottom reading order."""
    w=len(values[0])
    assert all(len(row)==w for row in values),name
    return p.rig.texture(name,w,len(values),lambda x,y:(ink,int(values[y][x])))


def shoe(p,s,trim='laces',hide='clog',sole='sole',width=1):
    """A flat heel, a lower raised toe and a narrow instep over the wraps."""
    x=s*HIP
    a=p.rig.joints['foot_'+('right' if s>0 else 'left')]
    bands(a,[sole,hide],R(0,3.08*width,4.23,.47,x,-.53),R(.46,3.12*width,4.28,.41,x,-.53),
          R(.63,3.03*width,4.18,.42,x,-.53))
    cut(a,hide,R(.57,2.99*width,4.11,.37,x,-.51),R(1.43,2.91*width,3.68,.47,x,-.55,0,.07))
    cut(a,hide,R(1.21,2.68*width,2.98,.46,x,-.21),R(1.98,2.31*width,2.32,.39,x,-.03,0,.12))
    a.box(trim,x,1.87,-1.08,1.97*width,.41,.35,rx=-21)
    a.box(sole,x,1.14,-2.41,2.36*width,.19,.19)
    for side in (-1,1):
        a.box('welt',x+side*1.523*width,.34,-.67,.084,.15,2.64)


def shin(p,s,stocking='laces',band='clog',scale=1):
    x=HIP*s
    a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
    def r(y,w):return R(y,w*scale,(w+.23)*scale,.47*scale,x,.03)
    bands(a,stocking,r(1.21,2.08),r(2.22,2.15),r(4.85,2.69),r(7.46,2.34))
    for k,(y,w,angle) in enumerate([(2.34,2.32,9),(3.37,2.49,-9),(4.39,2.76,7),(5.28,2.78,3)]):
        bevel(a,band,x,y,.02,w*scale,.44,(w+.23)*scale,rz=s*angle)
    strip(a,band,(x-s*.89,1.81,-1.13),(x+s*.92,2.77,-1.35),.31,.24)
    shoe(p,s,width=scale)


def hand(p,s,glove,wrap=None,size=1):
    x=s*SHOULDER
    part='right' if s>0 else 'left'
    wrist=p.fore[s]
    palm=p.rig.joints['hand_'+part]
    def r(y,w,d,back):return R(y,w*size,d*size,min(w,d)*size*.23,x,back)
    bands(wrist,'skin',r(PALM+.12,1.45,1.44,-.23),r(17.51,1.84,1.88,-.04),
          r(ELBOW+.63,1.61,1.76,0))
    if wrap:
        bevel(wrist,wrap,x,14.98,-.15,2.16*size,1.14,2.22*size)
        bevel(wrist,glove,x,15.42,-.13,2.22*size,.31,2.24*size)
    cut(palm,glove,r(PALM-.64,1.88,1.96,-.11),r(PALM+.91,1.82,1.89,-.18))
    # Individual curled fingers, thumb crossing the index, room for the haft.
    for k in range(3):
        y=PALM+.43-.51*k
        strip(palm,glove if k<2 else 'skin',(x+s*.56*size,y,-.74*size),
              (x-s*(.54-.04*k)*size,y-.092,-1.04*size),.5,.49,lap=.18)
    strip(palm,'skin',(x-s*.82*size,PALM+.64,-.18),(x-s*.92*size,PALM+.06,-.95*size),.61,.69)
    bevel(palm,'skin',x-s*.81*size,PALM-.064,-.95*size,.65,.53,.62)
    if glove!='skin':bevel(palm,glove,x,PALM+.55,-.17,2.04*size,.57,2.08*size)


def transpose(m):return tuple(zip(*m))


def angles(m):
    return tuple(map(degrees,(atan2(m[2][1],m[2][2]),asin(min(1,max(-1,-m[2][0]))),
                              atan2(m[1][0],m[0][0]))))


def arm(upper,lower,tool):
    """The elbow is specified in the torso frame. Authoring in that
    space lets an outward elbow fold back towards a particular hip."""
    fore=matrix(lower)
    return upper,angles(product(transpose(matrix(upper)),fore)),angles(product(transpose(fore),matrix(tool)))


def set_pose(clip,joint,rotation,drift=None,phase=.0):
    clip.tracks.setdefault(joint,{}).pop('rotation',None)
    if drift:clip.sway(joint,drift,phase,rotation)
    else:clip.rot(joint,{0:rotation})


def stand(clip,spread,turn=14,step=4,lead=1):
    # Solve the counterrotation at each instep. Compensate the exact
    # drop from the opened legs with the pelvis, leaving both soles flat.
    height=(HIGH-BOOT)*(1-cos(radians(spread))*cos(radians(step)))
    clip.tracks.pop('root',None)
    clip.move('root',{0:(0,-height,0)})
    for s,k in SIDES:
        thigh=(s*lead*step,0,s*spread)
        set_pose(clip,'leg_'+k,thigh)
        set_pose(clip,'shin_'+k,(0,0,0))
        level=matrix((0,-s*turn,0))
        set_pose(clip,'foot_'+k,angles(product(transpose(matrix(thigh)),level)))
