"""Working measurements, dyes and pivots of the Oathhold trades.

Coordinates match the live two-link solve in LampHands. A positive X lies
on the actor's right. Shoulder width is the centre of the joint, not the
outside of the sleeve. The two patterns keep matching grip sockets.
"""
from carving import ring as R, cut
from folk_art import S
from folk_city import A, F, K, E
from folk_motion import Motion, hold
from rig_art import SIDES
from sect_anatomy import pivot, skin, swatch

BREAD,CLOTH,TEA,IRON,HORSE,INK,FISH,CASH,MUSIC,READER,LUNCH,DANCER,ROWER,BLOOMS,PORTER = range(15)
G='goldfoil'
U='linen'
L='saddle'
B='cocoa'
D='suede'
H='skin'
X=2.07
TOP=23.44
ELBOW=18.41
PALM=13.56

SHOULDER=(7.01,3.84,4.43,7.32,4.37,4.26,4.54,5.24,4.08,3.83,3.74,3.71,6.83,4.18,3.92)
# Width under arms, narrowest girth, fullest cut below waist,
# depth at chest, depth at waist, height of the band, width at neck.
BODY=(
    (13.66,13.19,13.92,8.53,8.15,15.71,3.933),
    (6.96,4.943,6.68,4.32,3.81,16.91,2.031),
    (7.872,6.38,7.66,4.85,4.41,15.842,2.295),
    (14.04,13.81,14.08,8.92,8.833,15.33,4.097),
    (7.791,6.69,7.29,5.38,4.67,16.31,2.971),
    (7.857,6.891,7.81,5.24,4.78,15.271,2.786),
    (8.537,7.04,7.93,5.911,5.081,15.918,2.776),
    (9.904,8.64,10.275,6.63,5.913,16.42,2.987),
    (7.364,5.96,7.39,4.787,4.488,15.68,2.431),
    (6.673,5.362,7.04,4.53,3.732,16.841,2.135),
    (6.396,5.427,6.21,4.462,3.971,17.124,2.087),
    (6.456,4.974,6.414,4.389,3.712,17.116,2.026),
    (12.922,11.876,12.47,7.69,7.15,15.837,3.873),
    (7.604,5.975,7.29,4.497,4.137,16.602,2.396),
    (6.981,5.824,6.837,4.651,4.019,16.788,2.134),
)
# Basic wear, idle wrist carriage, gaze, unoccupied hand and steps.
HABIT=(
    ((17,42,10), (21,36,7), (1,6,-4), 1,18),
    ((10,47,15), (23,69,17), (4,13,-7),-1,17),
    ((14,64,10), (11,41,7), (-4,9,3),1,14),
    ((17,56,15), (22,45,9), (-5,12,7),1,17),
    ((19,49,8), (12,36,12), (2,11,-8),-1,16),
    ((18,49,6), (16,55,13), (-3,9,-4),1,16),
    ((12,26,16), (24,76,23), (10,16,-7),-1,24),
    ((19,31,8), (17,73,17), (7,13,-4),-1,13),
    ((21,49,9), (17,32,12), (-4,14,-2),1,14),
    ((8,42,11), (15,53,9), (9,-7,-5),-1,18),
    ((6,39,12), (10,39,11), (6,-12,-7),-1,25),
    ((9,18,36), (14,69,21), (8,13,-11),1,26),
    ((20,58,15), (1,27,22), (8,12,-4),-1,21),
    ((5,49,16), (11,56,9), (6,8,-6),-1,15),
    ((-7,11,14), (27,66,13), (5,7,-3),-1,28),
)


class Fit:
    def __init__(self, job, girl):
        self.job = job
        self.girl = girl
        self.shoulder = SHOULDER[job]
        self.stocky = job in (BREAD,IRON,ROWER)
        self.senior = job in (INK,MUSIC,TEA)
        self.palm = (1.38 if self.stocky else 1.12 if job in (INK,CASH,FISH)
                     else .93 if job in (CLOTH,DANCER,READER,LUNCH,BLOOMS) else 1.)
        (self.chest, self.waist, self.hip, self.deep,
         self.depth, self.band, self.neck) = BODY[job]
        self.full = job in (TEA,INK) or girl and job in (CLOTH,DANCER,BLOOMS,READER,CASH)


def paint(kind,x,y,w,h):
    # Small patches of woven colour. Bright trims must read even in an
    # unlit house. Broad dark cloth holds one shadow down the trailing edge.
    v=3 if kind in (U,'dust','wash','pearl','flax','shell',G,'white','ruby') else 2
    key=(19*(x//2)+13*(y//3)+11*w+17*h)%31
    if h>=4 and y==h-1:v-=1
    elif w>=5 and x==w-1:v-=1
    elif h>=4 and y==0:v+=1
    elif w>=5 and x==0 and key<15:v+=1
    elif min(w,h)>=4:
        if key in (5,14):v+=1
        if key in (3,21,22):v-=1
    return kind,v


def frame(p,f):
    p.bend_knees()
    j=p.rig.joints
    for joint in j.values():joint.boxes.clear()
    bank=p.rig.skin
    bank.tiles.clear()
    bank.shelves.clear()
    for mat in bank.color:
        bank.brushes[mat]=skin if mat==H else paint
    for im in bank.textures.values():im.paste((0,0,0,0),(0,0,*im.size))
    pivot(p.body,0,14.18,0)
    pivot(p.head,0,25.19,0)
    pivot(p.face,0,25.19,0)
    pivot(p.mouth,0,27.02,-3.197)
    pivot(p.lids,0,29.71,-3.573)
    pivot(p.hair,0,30.117,.239)
    pivot(p.trim,0,f.band,0)
    pivot(p.skirt,0,f.band,0)
    pivot(p.pack,0,21.89,2.397)
    pivot(p.cape,0,23.848,2.439)
    p.head.joint('still_eyes',0,25.19,0)
    for s,side in SIDES:
        x=f.shoulder*s
        pivot(p.legs[s],s*X,14.54,0)
        pivot(j['shin_'+side],s*X,7.19,0)
        pivot(j['foot_'+side],s*X,1.46,0)
        pivot(p.arms[s],x,TOP,.12)
        pivot(p.fore[s],x,ELBOW,0)
        pivot(p.grip[s],x,PALM,-.24)
        p.fore[s].joint('static_fingers_'+side,x,PALM,-.24)
    swatch(p,'loft',U,['22222222','23333332','23334432','33333332','33333333',
                       '33433333','33333333','33333323','33333322','23222222'])
    swatch(p,'shell_light',H,['3333333','3333333','3333333','3333333','3333333'])
    swatch(p,'wool',A,['22122332','22322232','32322322','22322232','22222322',
                  '12212221','12212121','12112211','12212211','12112111'])
    swatch(p,'vellum','white',['3443','4444','4443'])


def panel(b,ink,bottom,top,*,d=.39,fall=0,lean=0,depth=0,face=None,back=None):
    """Tailor a tapered fall of cloth. Both ends are (x, height, z, width)."""
    u,y,w,h=bottom
    x,a,z,t=top
    r=min(d,h,t)*.153
    cut(b,ink,R(y,h,d,r,u,w,fall,depth),R(a,t,d,r,x,z,lean),
        north=face,south=back)


def move(p,f):
    # These five clips are also available without dynamic work IK.
    # The shop animation uses both live hands and a shared work clock.
    j=f.job
    a,b,look,side,step=HABIT[j]
    def hand(v):return hold(v[0],v[1],out=v[2])
    m=Motion(p,hand(a),hand(b),torso=(-2,3.76,-.573),look=look,step=step,
             pace=1.17-step*.009,free=side,greet='nod' if f.senior or f.stocky else 'wave',
             phase=(j*.127+f.girl*.107)%.914,breath=3.94+.24*(j%7))
    act=m.work(2.81+(j%6)*.176)
    for s,start in ((1,a),(-1,b)):
        r=start[1]
        pause=.236 if s==side else .446
        m.arms(act,s,{pause:hold(start[0]+7,r+19,out=start[2]+3),
                      pause+.217:hold(start[0]+10,r+13,out=start[2]),
                      pause+.463:hold(start[0]-2,r-7,out=start[2]+4)})
    m.turn(act,'head',{.252:(look[0]-11,look[1]+6,3),.778:(look[0]+3,look[1]-7,look[2])})
    m.soften(act)
