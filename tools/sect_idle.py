"""Individual carriage, pace and life beyond the formation.
Loose work, personal habits and a shared count for paired exercises."""
from folk_motion import Motion,hold,facing,blink,say
from rig_art import SIDES,ZERO,add

# step, seconds, torso, gaze, right and left carriage, weight, signature
# weapon (upper, elbow, inclination, reach, open, sweep) and free hand.
STEPS=(
 (29,.74,(-5,9,3),(6,-7,1), 7,21,19,36, .5,(24,42,-23,31,3,-39),(22,38,72,39,3)),
 (17,1.19,(-4,-11,3),(-3,9,-7),14,50,13,64,.2,(10,34,-29,-6,13,-23),(41,66,94,25,19)),
 (22,.94,(-7,5,-5),(-5,-11,4),3,12,0,22,.73,(11,29,-49,4,22,-42),(6,32,18,37,4)),
 (34,.71,(-8,24,-5),(5,-20,2),12,13,-2,33,.38,(17,25,-51,11,24,116),(41,32,68,-26,31)),
 (19,1.28,(1,-8,-1),(-5,8,4),13,42,13,42,.81,(28,62,-4,12,21,-18),(26,57,84,31,8)),
 (32,.68,(-4,-25,-6),(9,16,7),-4,28,8,48,.46,(16,92,32,-11,30,-21),(-18,37,16,8,32)),
 (17,1.31,(-13,7,-4),(-7,0,7),0,11,-4,9,.66,(1,33,-71,11,19,-23),(18,82,111,8,12)),
 (15,1.11,(4,22,4),(-7,-24,-6),18,45,21,55,.18,(15,41,-60,15,6,109),(24,89,113,21,12)),
 (23,1.02,(-2,-8,7),(3,10,-5),12,41,19,32,.51,(18,43,-27,14,13,-26),(15,32,48,-11,19)),
 (26,.87,(-6,-31,-3),(-8,27,1),-13,18,16,48,.03,(2,32,-76,-24,19,-28),(26,66,75,48,9)),
 (30,.78,(3,6,-6),(4,-8,9),-4,8,-7,9,.44,(26,71,-24,-12,16,-44),(3,14,24,-16,24)),
 (18,1.17,(-2,2,1),(-8,1,-3),20,41,16,48,.17,(22,34,-44,11,14,-39),(25,61,91,28,6)),
 (27,.86,(-4,23,-5),(4,-18,1),11,32,-7,24,.21,(27,38,-58,12,16,117),(38,41,83,23,23)),
 (17,1.17,(3,8,-2),(4,-10,1),14,48,1,53,.7,(18,33,-41,-4,18,117),(31,98,119,-29,21)),
 (24,.95,(-3,-22,7),(1,19,-3),21,51,8,24,.82,(18,48,-19,-8,29,-43),(26,73,91,29,4)),
 (19,1.31,(2,19,2),(-7,-17,-3),7,37,11,48,.63,(12,25,-38,6,17,112),(21,61,81,53,6)),
 (21,1.19,(2,-9,2),(-4,9,2),0,9,4,6,.74,None,None),
 (15,1.38,(1,19,-2),(1,-9,-2),14,46,8,74,.18,None,None),
 (16,1.12,(2,-2,3),(-7,9,-4),9,22,19,31,.22,None,None),
 (31,.81,(-9,6,-7),(5,-4,4),-7,13,8,18,.69,None,None),
 (23,.99,(-5,12,3),(-6,-11,-4),7,34,-6,25,.91,None,None)
)


class Day(Motion):
    def __init__(self,p,i):
        self.p=p
        self.i=i
        self.speed,self.pace,self.torso,self.look,u,e,v,f,self.phase,steel,openhand=STEPS[i]
        self.pose={'body':self.torso,'head':self.look}
        for s,a in [(1,hold(u,e,u+e,out=9)),(-1,hold(v,f,v+f,out=11))]:
            self.set(s,a)
        a=self.work(self.pace,'amble')
        for s,suffix in SIDES:
            a.sway('leg_'+suffix,(s*self.speed,2,1),.08,(0,s*2,s*2))
            key='arm_'+suffix
            a.sway(key,(-s*self.speed*.69,1,2),.05,self.pose[key])
        a.sway('body',(2,self.speed*.25,2.91),.56,(-5+self.torso[0]*.48,self.torso[1]*.27,0))
        a.sway('head',(1.38,-self.speed*.24,-1.81),.58,self.look)
        a.sway('root',(0,.29,0),.09,(0,.19,0),cycles=2,move=True)
        a.sway('cape',(5.41,4,2.9),.35,(-11,0,0),cycles=2)
        a.sway('hem',(5.22,8.3,2),.71,(-8,0,0))
        self.soften(a,False)
        if steel:
            old=self.pose.copy()
            self.set(1,hold(*steel[:3],reach=steel[3],out=steel[4],roll=steel[5]))
            self.set(-1,hold(*openhand[:3],reach=openhand[3],out=openhand[4]))
            del p.rig.clips['animation.'+p.role+'.idle']
            a=self.work(4.17+self.phase*2.88,'idle')
            a.sway('leg_right',(1.2,1.3,1),.09,(3+i%5,i%7*3,7+i%4*2))
            a.sway('leg_left',(-.72,1,1.64),.81,(-6-i%6,-8-i%4*4,-5-i%4*2))
            self.soften(a)
            self.pose=old
        # Characterful conversation. The sleepy student yawns, the
        # teacher folds arms, and the runner points while retelling a race.
        a=p.rig.clips['animation.'+p.role+'.talk']
        a.tracks.clear()
        say(a)
        k=(i*5)%9
        side=1 if i in (0,3,6,8,12,13,16,17,20) else -1
        self.arms(a,side,{.17:hold(12+k*3,27+k,42,out=16),.38:hold(21+3*k,92-k*5,111,out=11+k*3),
                          .64:hold(18,42+k*4,81,reach=11),.84:hold(17+3*k,23,41,out=14+k*2)})
        self.turn(a,'head',{.14:(-6-k,k,1),.34:(9,-6-k,6*side),.54:self.look,.68:(-2,8,-4),.76:(-11,6,-4),.89:(3,4,0)})
        self.turn(a,'body',{.14:(-5,4,-2),.48:self.torso,.72:(-6,-7,3)})
        self.soften(a)

    def set(self,sign,pose):
        for key,v in zip(('arm','fore','grip'),facing(sign,pose)):
            self.pose[key+('_right' if sign>0 else '_left')]=v

    def keep(self,a,sign,pose):
        self.arms(a,sign,{0:pose,1:pose})

    def observe(self):
        a=self.work(7.1+self.phase,'watch')
        self.turn(a,'head',{.2:(-3,-34,-4),.39:(-2,-25,2),.5:(4,3,-1),.72:(-2,28,3),.85:(0,26,-6)})
        self.turn(a,'body',{.29:(-4,-17,0),.66:(-3,13,3)})
        if self.i in (4,12,15,16,17):
            self.keep(a,1,hold(47,64,100,reach=16,swing=58))
            self.keep(a,-1,hold(56,69,111,reach=23,swing=41))
        self.soften(a)

    def listen(self):
        # Tip an ear, nod, straighten. Keep the eyes on the speaker.
        lean=2+self.i%4
        tilt=1 if self.i%3 else -1
        a=self.work(3.24+self.phase,'listen')
        self.turn(a,'body',{.12:(-lean,7*tilt,1),.67:(-lean-3,9*tilt,2),.9:(-3,3*tilt,-1)})
        self.turn(a,'head',{.16:(2,-5*tilt,6*tilt),.41:(-8,-6*tilt,5*tilt),.5:(5,-4*tilt,1),
                             .58:(-4,-6*tilt,2),.69:(6,-8*tilt,1),.84:(3,-3*tilt,-5*tilt)})
        if self.i in (1,4,8,11,13,17):
            self.arms(a,1,{.16:hold(32,99,52,reach=42),.54:hold(41,104,46,reach=37),
                           .79:hold(32,112,48,reach=41)})
            self.keep(a,-1,hold(14,86,22,swing=29,reach=54))
        elif self.i in (3,5,7,9,14,19):
            self.keep(a,1,hold(-17,56,43,out=31,reach=44))
            self.arms(a,-1,{.18:hold(27,65,12,reach=53),.43:hold(31,79,37,reach=38),
                            .77:hold(27,58,17,reach=51)})
        else:
            for s in (-1,1):self.keep(a,s,hold(14,41+3*lean,43,reach=47))
        self.soften(a)

    def goods(self):
        # Counterbalance the pail with a free arm. Cup a catch in both
        # hands. Keep the blade trailing low when crossing the woodland.
        for kind in ('porter','laden','pursue'):
            sprint=kind=='pursue'
            a=self.work(self.pace*(.88 if sprint else 1.13),kind)
            for s,side in SIDES:
                a.sway('leg_'+side,(s*self.speed*(1.27 if sprint else .86),1,2),.08,(1,s*3,s*2))
            if kind=='porter':
                self.keep(a,1,hold(8,13,4,out=26,reach=1,roll=6))
                a.sway('arm_left',(27,2,4),.03,(5,-2,-19))
            elif kind=='laden':
                for s in (-1,1):self.keep(a,s,hold(34,41,6,reach=34,out=0))
            else:
                self.keep(a,1,hold(-23,28,-133,reach=-6,out=34,roll=-28))
                a.sway('arm_left',(34,6,3),.1,(21,-11,-24))
                a.sway('fore_left',(18,3,0),.27,(46,-4,3))
            a.sway('body',(2,5,2),.55,(-16 if sprint else -6,1,4 if kind=='porter' else 0))
            a.sway('head',(2,-3,-2),.5,(-5,2,-2))
            a.sway('root',(0,.32,0),.06,(0,.06,0),cycles=2,move=True)
            a.sway('cape',(4,3,2),.71,(-29 if sprint else -11,0,0),cycles=2)
            self.soften(a,False)
        a=self.work(4.45,'stalk')
        self.keep(a,1,hold(17,49,-95,reach=13,out=28,roll=-34))
        self.keep(a,-1,hold(33,74,22,out=12,reach=39))
        a.sway('body',(2,6,1),.24,(-22,-9,7))
        a.sway('head',(5,21,2),.4,(-2,12,-2))
        a.move('root',{0:(0,-2,0)})
        a.rot('leg_right',{0:(23,15,9)})
        a.rot('leg_left',{0:(-31,-21,-11)})
        self.soften(a)

    def sitting(self):
        a=self.work(6.8,'doze')
        a.move('blink',{0:(0,-1.3,-1.13)})
        tip=-1 if self.i%2 else 1
        a.sway('body',(3,0,3),.07,(-12,6*tip,6*tip))
        a.sway('head',(6,0,5),.24,(-21,4,23*tip))
        for s,k in SIDES:
            a.rot('leg_'+k,{0:(88-s*5,8*s,3*s)})
            self.keep(a,s,hold(23,47,72,reach=8,out=13))
        a.move('root',{0:(0,-9.16,0)})
        a.rot('hem',{0:(71,0,0)})
        a.rot('cape',{0:(-59,0,0)})
        self.soften(a)
        a=self.work(5.4+self.phase,'sleep')
        a.rot('root',{0:(90,180,0)})
        a.move('root',{0:(0,1.69,23.9)})
        a.move('blink',{0:(0,-1.3,-1.13)})
        a.sway('body',(.81,1.5,0),0,(0,tip*7,0))
        a.sway('head',(2,3,2),.14,(3,tip*25,-3))
        for s,k in SIDES:
            a.rot('leg_'+k,{0:(s*tip*3,s*2,2*s)})
            self.keep(a,s,hold(11,36,42,reach=46,out=1,swing=28))
        self.soften(a,False)

    def reading(self):
        a=self.work(6.9,'study')
        self.keep(a,1,hold(38,48,-22,reach=28,out=3))
        self.keep(a,-1,hold(36,52,-20,reach=33,out=4))
        self.turn(a,'head',{.1:(-22,6,-3),.34:(-15,-3,2),.39:(-19,4,1),.72:(-21,-9,3),.83:(-12,6,0)})
        a.sway('body',(2,4,3),.37,(-4,6,-2))
        self.soften(a)
        if 'kit_brush' not in self.p.rig.joints:return
        a=self.work(4.9,'write')
        self.keep(a,1,hold(34,57,-28,reach=23,out=6))
        self.arms(a,-1,{.11:hold(45,52,12,reach=26,roll=49),.26:hold(49,64,21,reach=31,roll=27),
                         .36:hold(41,69,28,reach=29,roll=51),.43:hold(46,57,16,reach=36,roll=36),
                         .57:hold(44,64,13,reach=34,roll=45),.76:hold(37,45,11,reach=33,roll=31),
                         .88:hold(33,71,-7,reach=9,roll=15)})
        a.sway('head',(4,6,-3),.22,(-14,9,6),2)
        a.sway('body',(2,3,2),.31,(-7,6,3))
        self.soften(a)

    def food(self):
        a=self.work(4.6+self.phase,'meal')
        low=hold(31,62,-11,reach=33,out=0)
        high=hold(84,60,-9,reach=23,out=6)
        self.arms(a,1,{0:low,.16:low,.37:high,.51:high,.67:low,1:low})
        self.keep(a,-1,hold(18,41,67,reach=29,out=2))
        self.turn(a,'head',{.19:(-12,16,-2),.37:(-15,12,0),.48:(-2,18,4),.68:(-7,7,-1),.85:(1,0,0)})
        say(a)
        self.soften(a)

    def sweep(self):
        a=self.work(3.4,'sweep')
        left=hold(31,44,10,reach=-26,out=28,roll=-17)
        right=hold(27,40,2,reach=39,out=1,roll=17)
        self.arms(a,-1,{0:left,.19:right,.25:right,.48:left,.69:right,.79:right,1:left})
        self.arms(a,1,{0:hold(32,62,96,reach=44),.22:hold(37,59,86,reach=25),
                       .5:hold(29,58,93,reach=43),.72:hold(36,61,82,reach=21),1:hold(32,62,96,reach=44)})
        a.sway('body',(4,16,3),.19,(-14,0,3),2)
        a.sway('head',(-4,13,4),.21,(-11,-11,0),2)
        self.soften(a)

    def prepare(self):
        a=self.work(3.65 if self.i==8 else 4.21,'chop')
        self.keep(a,-1,hold(25,54,2,reach=41,out=4,turn=4))
        lift=hold(48,66,-53,reach=32,roll=-8)
        cut=hold(26,49,-89,reach=42,roll=-4)
        seq={0:hold(16,57,-68,reach=24)}
        for j in (0,.13,.26,.51,.64,.77):
            seq[j+.02]=lift
            seq[j+.079]=cut
            seq[j+.111]=hold(31,52,-78,reach=41,roll=-3)
        seq[.436]=hold(24,42,-88,reach=31,out=12)
        seq[1]=seq[0]
        self.arms(a,1,seq)
        a.sway('body',(3,3,1),.11,(-11,6,1),2)
        self.turn(a,'head',{.03:(-22,4,3),.34:(-16,8,1),.41:(-4,-22,3),
                             .49:(-18,4,-1),.8:(-22,4,3),.93:(-7,8,1)})
        self.soften(a)

    def pot(self):
        a=self.work(4.6,'stir')
        self.keep(a,1,hold(19,44,1,reach=27,out=3))
        self.arms(a,-1,{t:v for n in (0,.5) for t,v in (
            (n,hold(45,73,4,reach=31,out=7,roll=33)),
            (n+.14,hold(47,67,-7,reach=28,out=8,roll=19)),
            (n+.27,hold(41,72,14,reach=31,out=8,roll=28)),
            (n+.37,hold(48,65,12,reach=35,out=4,roll=41)),
            (n+.5,hold(45,73,4,reach=31,out=7,roll=33)))})
        a.sway('body',(2,4,2),.23,(-7,-6,1),2)
        a.sway('head',(-2,6,1),.16,(-18,12,2),2)
        self.soften(a)

    def haul(self):
        a=self.work(4.3,'carry')
        self.keep(a,1,hold(36,36,0,reach=37,out=0))
        self.keep(a,-1,hold(35,33,0,reach=37,out=0))
        a.sway('body',(4,1,2),.14,(-5,0,1))
        a.sway('head',(-2,9,4),.32,(-13,0,-2))
        self.soften(a)

    def water(self):
        a=self.work(3.8,'draw')
        right=hold(8,11,0,out=16)
        self.arms(a,1,{0:right,.21:hold(55,12,41,reach=9),.43:hold(59,9,73,reach=6),
            .59:hold(61,12,42,reach=11),.73:hold(43,25,16,reach=21),.88:right,1:right})
        self.arms(a,-1,{.2:hold(24,51,19),.41:hold(-27,11,-6,out=26),
            .6:hold(46,12,23,reach=38),.77:hold(36,41,14,reach=27)})
        self.turn(a,'body',{.19:(-19,4,1),.43:(-51,6,-9),.6:(-31,-4,-6),.83:(-6,-7,0)})
        self.turn(a,'head',{.22:(-14,11,-1),.46:(-9,4,2),.72:(-16,12,-3)})
        self.turn(a,'root',{.22:(0,-1,-1),.45:(0,-2,-3),.67:(0,-1,-1)},True)
        self.soften(a)

    def fishing(self):
        a=self.work(7.7,'fish')
        low=hold(18,44,-53,reach=12,out=9)
        high=hold(28,64,-29,reach=11,out=14)
        self.arms(a,1,{0:low,.36:low,.43:high,.52:high,.65:low,1:low})
        self.keep(a,-1,hold(37,42,43,reach=44,out=3))
        self.turn(a,'head',{.24:(-4,2,-3),.37:(-8,2,-3),.48:(14,12,5),.6:(-3,16,-2),.87:(-9,1,-5)})
        a.rot('line',{0:(53,0,0),.36:(53,0,0),.43:(41,0,-3),.52:(25,0,2),.65:(48,0,0),.76:(57,0,1),1:(53,0,0)})
        self.soften(a)

    def ground(self):
        a=self.work(3.87,'garden')
        a.sway('body',(9,11,4),.36,(-35,9,-3),2)
        a.sway('head',(4,4,5),.16,(-12,-6,-4))
        reach=hold(17,33,-4,reach=5,out=9)
        pull=hold(29,44,14,reach=21,out=6)
        self.arms(a,1,{0:pull,.16:reach,.34:pull,.59:reach,.74:pull,.83:reach,1:pull})
        self.keep(a,-1,hold(23,57,81,reach=11,out=14))
        self.soften(a)

    def breeze(self):
        a=self.work(3.9,'fan')
        close=hold(35,62,9,reach=16,out=23,roll=-26)
        out=hold(19,85,-17,reach=-19,out=28,roll=-7)
        self.arms(a,-1,{0:close,.22:out,.42:close,.63:out,.78:close,.91:out,1:close})
        self.keep(a,1,hold(19,48,70,reach=38))
        a.sway('head',(3,7,3),.16,(6,12,5))
        self.soften(a)

    def gong(self):
        a=self.work(4.8,'bell')
        self.arms(a,1,{.16:hold(19,63,33,reach=-4,out=23,roll=-28),
                   .28:hold(74,45,22,out=21),.37:hold(88,17,-78,reach=34,out=4),
                   .47:hold(64,57,-37,reach=24),.69:hold(14,41,-11,out=13)})
        self.turn(a,'body',{.28:(5,-17,-4),.39:(-13,12,6),.52:(-6,5,3)})
        self.soften(a)

    def mischief(self):
        a=self.work(4.11,'hide')
        self.keep(a,1,hold(-44,6,-34,reach=-23))
        self.keep(a,-1,hold(-36,8,-23,reach=-38))
        self.turn(a,'head',{.13:(11,39,2),.27:(8,43,5),.4:(3,-48,-7),.71:(5,-34,-8),.83:(-15,-4,1)})
        a.sway('body',(2,6,4),.71,(-18,-7,0))
        self.soften(a)
        a=self.work(3.7,'sorry')
        say(a)
        a.sway('body',(3,3,1.4),.17,(-21,0,0))
        a.sway('head',(5,6,4),.1,(-13,0,4),2)
        for s in (-1,1):self.keep(a,s,hold(21,48,68,reach=39,out=2))
        self.soften(a)
        a=self.work(4.16,'scold')
        say(a)
        self.keep(a,-1,hold(8,52,64,reach=71,out=21))
        self.arms(a,1,{.14:hold(26,93,117,out=18),.25:hold(68,26,89,reach=15),
                        .4:hold(35,75,110,reach=27),.55:hold(78,12,93,out=7),
                        .68:hold(52,13,63,out=14),.82:hold(31,65,98,reach=34)})
        self.turn(a,'body',{.13:(2,12,-3),.27:(-14,27,3),.41:(-6,3,1),.61:(-18,22,6),.8:(2,0,0)})
        self.turn(a,'head',{.16:(3,-9,0),.28:(3,-22,-3),.43:(7,-2,0),.56:(-3,-16,3),.74:(5,7,-6)})
        self.soften(a)


def life(p,i,k):
    from sect_tailor import carry
    d=Day(p,i)
    carry(d)
    d.sitting()
    d.listen()
    if i<16:d.goods()
    if i in (2,8):d.prepare()
    if i<16:d.water()
    d.observe()
    if i<=11 or i in (12,14,16,17,18):d.reading()
    d.mischief()
    for tool,action in [('pan',d.pot),('basket',d.haul),('pole',d.fishing),
                        ('trowel',d.ground),('fan',d.breeze),('mallet',d.gong),
                        ('broom',d.sweep),('bowl',d.food)]:
        if 'kit_'+tool in p.rig.joints:action()
