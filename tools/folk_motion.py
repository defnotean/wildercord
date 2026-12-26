"""Every resident has a rest carriage, a gait, a salutation and a trade.
All angles are degrees in local parent space. The hand's final pitch is
absolute in the plane of its arm so long tools stay level during a stride.
"""
from math import asin,atan2,cos,degrees,radians,sin
from rig_art import SIDES,ZERO,add


def matrix(angles):
    x,y,z=map(radians,angles)
    a,b,c,d,e,f=cos(x),sin(x),cos(y),sin(y),cos(z),sin(z)
    return ((e*c,e*d*b-f*a,e*d*a+f*b),
            (f*c,f*d*b+e*a,f*d*a-e*b),(-d,c*b,c*a))


def product(l,r):
    return tuple(tuple(sum(x*y for x,y in zip(row,col)) for col in zip(*r)) for row in l)


def hold(upper=4,elbow=16,tilt=0,*,reach=0,out=6,swing=0,roll=0,turn=0):
    """Solve a wrist orientation in the body's frame after the upper arm
    turns and the elbow folds. In particular a pole stays vertical while
    a shoulder opens. Angles use the renderer's Z-Y-X composition order."""
    a,b=(upper,reach,out),(elbow,swing,0)
    fore=product(matrix(a),matrix(b))
    m=product(list(zip(*fore)),matrix((tilt,turn,roll)))
    pitch=atan2(m[2][1],m[2][2])
    yaw=asin(min(1,max(-1,-m[2][0])))
    twist=atan2(m[1][0],m[0][0])
    return a,b,tuple(map(degrees,(pitch,yaw,twist)))


def facing(s,arm):
    return tuple((x,s*y,s*z) for x,y,z in arm)


def blink(a,t=.71):
    closed=(0,-1.3,-1.13)
    dt=min(.07,.064/a.seconds)
    a.move('blink',{0:ZERO,t-dt*1.3:ZERO,t:closed,t+dt:closed,t+dt*2.1:ZERO,1:ZERO})


def say(a):
    a.move('mouth',{t:(0,-d,-d*.65) for t,d in (
        (0,0),(.07,.36),(.11,.13),(.17,.3),(.22,0),(.28,.23),(.32,.1),
        (.4,.48),(.49,.17),(.53,0),(.64,0),(.68,.4),(.71,.09),
        (.78,.29),(.81,.12),(.85,.27),(.91,0),(1,0))})


class Motion:
    def __init__(self,p,right,left,*,torso=ZERO,look=ZERO,step=24,pace=1,
                 free=-1,greet='bow',phase=.1,breath=4.6):
        self.p=p
        self.torso=torso
        self.look=look
        self.phase=phase
        self.pose={'body':torso,'head':look}
        for s,side in SIDES:
            for part,angles in zip(('arm','fore','grip'),facing(s,right if s>0 else left)):
                self.pose[part+'_'+side]=angles
        a=p.rig.clip('idle',breath,True)
        self.soften(a)
        a=p.rig.clip('walk',pace,True)
        for s,suffix in SIDES:
            alpha=1 if free==s else .31
            k='arm_'+suffix
            a.sway(k,(-s*alpha*step*.93,1.3,2.4),.05,self.pose[k])
            a.sway('leg_'+suffix,(step*s,0,s),0,(-1,0,s*.9))
        a.sway('body',(1.7,step*.2,2.7),.46,add(torso,(-4,0,0)))
        a.sway('head',(-1.3,-step*.17,-1.4),.52,look)
        a.sway('root',(0,.21,0),.25,(0,.19,0),2,True)
        a.sway('cape',(6.8,1.8,2),.24,(-11,0,0),2)
        a.sway('pack',(2.1,2.1,0),.31,(-2,0,0),2)
        a.sway('hem',(4,5.8,1),.55,(-5,0,0))
        self.soften(a,False)
        a=p.rig.clip('greet',1.55,False)
        if greet=='wave':
            side='right' if free==1 else 'left'
            self.turn(a,'arm_'+side,{.22:(53,0,87*free),.57:(54,1,84*free),.77:(39,0,61*free)})
            self.turn(a,'fore_'+side,{.24:(49,0,56*free),.35:(70,0,77*free),
                       .48:(52,0,51*free),.62:(64,0,77*free),.75:(38,0,42*free)})
            self.turn(a,'head',{.34:(7,2,7*free),.7:(-4,5,2*free)})
        elif greet=='nod':
            self.turn(a,'head',{.18:(6,0,0),.36:(-16,0,-3),.48:(1,2,-2),.58:(-7,0,0),.78:(2,0,0)})
            self.turn(a,'body',{.44:(-5,0,0)})
        else:
            self.turn(a,'head',{.34:(-11,0,1),.67:(-10,0,0)})
            self.turn(a,'body',{.3:(-17,1,0),.52:(-24,0,0),.71:(-16,0,1)})
            a.move('blink',{0:ZERO,.23:ZERO,.29:(0,-1.3,-1.13),.63:(0,-1.3,-1.13),.71:ZERO,1:ZERO})
        self.soften(a)
        a=p.rig.clip('talk',2.35,True)
        say(a)
        self.turn(a,'head',{.18:(-6,5,-3),.29:(-2,5,-2),.54:(4,-3,2),.72:(-5,1,1),.83:(2,2,0)})
        self.turn(a,'body',{.19:(-3,4,-2),.48:(1,0,0),.81:(-2,-5,1)})
        if free:
            side='right' if free==1 else 'left'
            self.turn(a,'arm_'+side,{.26:(17,5*free,21*free),.55:(8,0,15*free),.75:(27,10*free,17*free)})
            self.turn(a,'fore_'+side,{.24:(66,5*free,4*free),.5:(41,0,0),.73:(64,-7*free,0)})
        self.soften(a)

    def turn(self,a,k,poses,move=False):
        rest=ZERO if move else self.pose.get(k,ZERO)
        a.keys(k,{0:rest,1:rest,**poses},'position' if move else 'rotation')

    def arms(self,a,s,beats):
        for i,k in enumerate(('arm','fore','grip')):
            self.turn(a,k+('_right' if s==1 else '_left'),{t:facing(s,pose)[i] for t,pose in beats.items()})

    def soften(self,a,eyes=True):
        # Fill only empty channels. A job can key the complete gesture.
        if not a.tracks.get('blink') and eyes:
            blink(a,.58+self.phase*.27)
        for key,base in self.pose.items():
            if 'rotation' in a.tracks.get(key,{}):
                continue
            if key=='body':
                swing=(1.49,2.07,1.18)
            elif key=='head':
                swing=(-2.54,-4.33,1.6)
            elif key.startswith('grip'):
                swing=(-1.09,0,0)
            else:
                swing=(1.4,0,1.3)
            a.sway(key,swing,self.phase+(0 if key=='body' else .16),base)
        for k,v,shift in [('pack',1.14,.06),('hem',1.39,.19),('cape',2.81,.28)]:
            if 'rotation' not in a.tracks.get(k,{}):
                a.sway(k,(v,v*.69,-v*.43),self.phase+shift,(-v*.8,0,0))
        for k,amp,offset in getattr(self.p,'motion',()):
            if k in a.tracks:
                continue
            a.sway(k,amp,self.phase+offset)
        return a

    def work(self,seconds=3.2,name='work'):
        return self.p.rig.clip(name,seconds,True)
