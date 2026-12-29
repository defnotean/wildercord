"""The lantern stays on the crook until its little retaining hook lifts.
The crook and its spade share the same grip during every shovel stroke.
The free hand gestures independently and the trailing sleeve hangs down.
"""
from dataclasses import dataclass, replace
from math import cos, pi, sin
from beast_steps import add, angles, apply, difference, matrix, product, transpose
from giant_steps import solve, surface
from rig_art import SIDES, ZERO

PIXELS=16/.94
GAUNTLET=(13.3,37.5,-10)
PALM=(-17.03,41.1,-8.94)
GLOW=(23.3,30.37,-10)
HOOK=(10,10.7,0)
HANG=(0,17.83,0)
POINT=(0,-37.49,0)


def plant(x,z,tilt=ZERO,y=.24):
    return (*difference((x,y,z),apply(matrix(tilt),POINT)),*tilt)


@dataclass(frozen=True)
class Beat:
    waist: float=0
    rise: float=0
    look: tuple=(1,15,-2)
    wrist: tuple=plant(13.24,-10.1)
    offer: tuple=(*PALM,0,0,0)
    swing: tuple=ZERO
    lift: float=0


def drift(sec,mode):
    count=24 if mode=='walk' else 16
    walking=mode=='walk'
    for i in range(count+1):
        t=i/count
        a=2*pi*t
        turn=sin(a)
        breath=cos(a)
        weight=max(0,turn)**2 if walking else 0
        rod=plant(13.24,-10.1+(3.91*breath if walking else 0),
                  (-7*weight,3.93*turn,-1.3*turn),.24+weight*4.31)
        yield t*sec,Beat(1.7*turn,.46+.42*breath,
                         (1+2.1*turn,15+4.41*breath,-3+2.1*breath),rod,
                         (-17.14+.39*turn,41.43+.84*breath,-8.94+.72*turn,5.1*turn,6*breath,-6*turn),
                         ((9 if walking else 1.64)*turn,4.31*turn,(7 if walking else 1.6)*breath))


def between(a,b,t):
    def lerp(x,y):
        if isinstance(x,tuple):return tuple(lerp(i,j) for i,j in zip(x,y))
        return x+(y-x)*t
    return Beat(*(lerp(getattr(a,key),getattr(b,key)) for key in Beat.__dataclass_fields__))


def transition(beats):
    yield beats[0]
    for (a,p),(b,q) in zip(beats,beats[1:]):
        delta=max(abs(i-j) for i,j in zip(p.wrist[3:]+p.swing,q.wrist[3:]+q.swing))
        n=1 if p==q else (14 if delta>=40 else 10 if delta>20 else 6)
        for j in range(1,n):
            t=j/n
            yield a+(b-a)*t,between(p,q,t*t*(3-2*t))
        yield b,q


def perform(c,poses,name):
    turns={}
    offsets={}
    joints=c.rig.joints
    root=joints['mantle']
    minimum=min(y for x,y,z in surface(root))
    y0=max(0,.27-minimum)
    def key(b,t,turn,shift=None):
        turns.setdefault(b,{})[t]=turn
        if shift is not None:offsets.setdefault(b,{})[t]=shift
    arms={s:tuple(joints[k+'_'+n] for k in ('sleeve','fore','palm')) for s,n in SIDES}
    for sec,p in poses:
        t=sec/c.seconds
        # A rotation can lower the point between two individually
        # clear marks. Only the two strokes in the soil permit that.
        if name not in ('grave','spade'):
            tip=p.wrist[1]+apply(matrix(p.wrist[3:]),POINT)[1]
            if tip<.24:
                u=list(p.wrist)
                u[1]+=.24-tip
                p=replace(p,wrist=tuple(u))
        turn=(0,p.waist,0)
        shift=(0,y0+p.rise,0)
        key('mantle',t,turn,shift)
        key('cowl',t,(p.look[0],p.look[1]-p.waist,p.look[2]))
        r=matrix(turn)
        for s,n in SIDES:
            end=p.wrist if s==1 else p.offer
            wrist=matrix(end[3:])
            chain=arms[s]
            start=add(add(root.point,shift),apply(r,difference(chain[0].point,root.point)))
            a,b,d,e=solve(chain,start,r,end[:3],(s*.31,-1,.81),wrist)
            key(chain[0].name,t,b,a)
            key(chain[1].name,t,d)
            key(chain[2].name,t,e)
            down=matrix((-.68*p.rise,p.waist*.76,-s*min(13,p.rise*1.7)))
            key('cuff_'+n,t,angles(product(matrix(e),product(transpose(wrist),down))))
        # Push old joints into the bell's actual centre, freeing the
        # loose lamp to leave the crook in two graveyard ceremonies.
        hook=add(p.wrist[:3],apply(matrix(p.wrist[3:]),HOOK))
        cage=difference(hook,apply(matrix(p.swing),HANG))
        if p.lift:
            high=(0,PIXELS*4.3,-PIXELS*.3)
            cage=tuple(u+(v-u)*p.lift for u,v in zip(cage,high))
        key('beacon',t,p.swing,difference(cage,GLOW))
    for joint,values in turns.items():c.rot(joint,values)
    for joint,values in offsets.items():
        if any(v!=ZERO for v in values.values()):c.move(joint,values)
    calm=name in ('idle','walk')
    for i in range(9):
        # The lower four traces slide across the floor. Breathing
        # and turns are strongest at the raised, windward ends.
        limit=(1,1,1,1,.66,.4,.15,0,0)[i]
        if calm:
            amp=1.26 if name=='walk' else .77
            c.sway('ribbon'+str(i),(3*limit,-8*amp,7*limit),i*.087)
            c.sway('tail'+str(i),(4*limit,9*amp,6*limit),i*.087-.13)
        else:
            bias=poses[-1][0]
            q=max(.1,min(.88,.94/bias))
            c.rot('ribbon'+str(i),{0:ZERO,.39*q:(-3*limit,13,6*limit),q:(-5*limit,-13,-8*limit),1:ZERO})
            c.rot('tail'+str(i),{0:ZERO,.47*q:(3*limit,-8,7*limit),q:(6*limit,14,-6*limit),1:ZERO})
    # The three flames balance around the palm, then chase one another
    # through every deliberate beckoning or throwing gesture.
    for j in range(3):
        if calm:
            c.sway('wisp'+str(j),(.91,1.61,.71),j*.31,move=True)
        else:
            marks={}
            for sec,p in poses:
                a=sec*5+2*pi*j/3
                x,y,z=difference(p.offer[:3],PALM)
                marks[sec/c.seconds]=(x*.81+1.43*sin(a),y*.71+1.39*cos(a),z+.71*sin(a))
            c.move('wisp'+str(j),marks)


def procession(r):
    for name,sec in [('idle',4.6),('walk',2.13)]:
        perform(r.clip(name,sec,True),list(drift(sec,name)),name)
    rest=Beat()
    def flow(name,beats):perform(r.clip(name,beats[-1][0]),list(transition(beats)),name)
    def attack(name,prep,hit,after=rest):
        flow(name,[(0,rest),(.62,prep),(.77,prep),(1,hit),(1.11,hit),(1.51,after),(1.83,rest)])
    lean=Beat(-5,.37,(12,0,7),plant(13.14,-11.91,(-3,0,3)),(-13,34,-7,7,19,21),(3,0,-2))
    open_palm=Beat(6,1.3,(-8,16,-4),plant(13.24,-10.1),
                   (-16,46,-9,13,6,-24),(1,0,4))
    # In the first harvest the pointed shoe scythes at ankle height.
    # The hook returns at shoulder height. A dark third beat plants it.
    set_back=Beat(-14,1,(-9,8,-11),(14,41,-9,-13,17,25),
                  (-9,39,-16,31,-16,41),(5,11,-13))
    rake=Beat(12,.51,(1,2,5),plant(0,-20.31,(16,0,-14)),
              (-19,39,-8,8,-13,-11),(-22,-3,24))
    high=Beat(31,2.53,(-13,38,4),(1,41,-14,23,28,9),
              (-17,35,-4,13,-11,13),(28,17,-31))
    part=Beat(-26,.94,(7,-46,13),(15.4,38,-3,6,-23,27),
              (-10,42,-13,-17,38,41),(9,15,25))
    attack('m1',lean,Beat(4,2.3,(-16,7,-3),plant(13.24,-10.1),
                          (-13,49,-7,19,5,-39),(1,-3,6)))
    attack('m2',rest,lean)
    attack('m3',open_palm,Beat(-8,.11,(21,-5,9),plant(13.21,-10.4),
                              (-14,32,-7,11,7,-19),(-3,1,11)))
    attack('m4',set_back,rake,high)
    attack('m5',high,part)
    attack('m6',open_palm,Beat(-14,.41,(19,-14,3),plant(16.11,-9.71),
                              (-12,33,-11,4,19,-17),(-11,7,4)))
    attack('m7',set_back,Beat(8,.23,(11,8,-7),plant(1,-19,(13,0,-16)),
                              (-13,34,-9,12,21,-12),(16,9,6)),lean)
    attack('m8',high,Beat(-16,2,(-6,-43,-9),(16,41,-3,17,-18,-8),
                          (-11,39,-15,22,47,-16),(12,14,7)))
    attack('m9',lean,open_palm)
    attack('m10',high,Beat(5,1.93,(-13,1,-5),(14,46,-8,-7,9,12),
                            (-11,49,-8,26,8,-31),(-11,3,19)))
    attack('m11',lean,Beat(-11,1.74,(-12,-8,9),(17,42,-7,13,-12,16),
                           (-18,45,-4,31,18,-38),(6,9,13)),open_palm)
    attack('m12',high,Beat(13,.71,(3,6,-9),plant(10.1,-21,(17,0,-2)),
                           (-13,39,-13,9,-27,8),(6,9,13)),part)
    attack('m13',part,high,lean)
    attack('m14',part,Beat(18,2.3,(-4,31,-3),plant(13.24,-10.1),
                           (-14,41,-12,13,7,19),(9,4,5)))
    attack('m15',lean,Beat(4,.37,(8,-4,9),(13,41,-8,11,17,-12),
                           (-8,36,-13,6,19,-16),(17,-21,6)))
    attack('m16',lean,Beat(0,2.1,(-1,0,-3),(7,41,-14,17,21,-7),
                           (-2,39,-16,14,31,-29),(11,-8,13)))
    flow('open',[(0,rest),(.61,lean),(1.07,lean),(1.44,rest)])
    attack('cast',lean,open_palm)
    flow('die',[(0,rest),(.28,open_palm),(.86,lean),(1,lean)])
    flow('orbit',[(0,rest),(.43,open_palm),(1,open_palm),(2,open_palm)])
    # In the rite the flame rises from its hanger and the brass point
    # stays on the ground. The two hands are open as it comes down.
    high_flame=Beat(5,1.41,(-26,0,-6),plant(13.24,-10.1),
                    (-10.1,51.7,-8.9,14,12,-43),(0,7,0),1)
    flow('rite',[(0,rest),(.23,high_flame),(.89,high_flame),(1,open_palm),(1.23,rest)])
    # The trapped crook twists in the bearer’s hand, out and back.
    hook=Beat(18,.77,(7,-3,-7),(6,34,-16,7,53,13),(-8,37,-15,11,14,-13),(14,-15,-21))
    strain=Beat(11,1.07,(-4,0,14),(9,37,-15,-3,48,-13),(-6,37,-13,13,29,-17),(-8,13,11))
    flow('hook',[(0,rest),(.73,set_back),(1,hook),(1.11,hook),(1.44,strain)])
    flow('snag',[(0,hook),(.29,strain),(.51,hook),(.78,strain),(.91,hook),
                 (1.29,strain),(1.43,hook),(1.6,strain)])
    # The spoke that marks a grave hits 1.1 blocks along the committed aim.
    grave=Beat(14,.17,(21,0,-8),plant(0,-PIXELS*1.1,(13,0,-12),-.56),
               (-12,31,-12,23,16,26),(4,10,3))
    flow('grave',[(0,rest),(.69,set_back),(.78,set_back),(1,grave),(2.9,grave)])
    dig=Beat(-11,.17,(17,-11,-3),plant(PIXELS*1.1,-PIXELS*.6,(0,0,8),-.83),
             (-9,39,-12,31,23,-11),(1,-4,-2))
    cast=Beat(-18,1.1,(-14,-17,2),(13,42,-7,34,1,13),
              (-9,47,-8,19,7,-41),(29,-4,14))
    flow('spade',[(0,rest),(.33,dig),(.86,dig),(1,cast),(1.23,open_palm)])
    snuff=Beat(17,1.3,(16,-5,0),(3,44,-13,8,1,16),
               (-3,42,-12,5,7,-19),(6,-5,-21))
    flow('snuff',[(0,rest),(.73,snuff),(1,snuff),(1.21,lean)])
