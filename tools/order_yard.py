"""Two original two-person exercises at the Order Keep.

All space is in sixteenths until export. Resolve both bearings and both
origins from a shared contact on the real gripped metal. A change of
measure affects the approach as well as the hand pose. Neither fighter's
root translation is baked into the skin: both are real moving entities.
"""
import json
from math import sqrt, atan2, asin, degrees, cos, sin, radians, pi, dist
from rig_art import SIDES, add
from oath_forge import walking_keep, crimson_duelist, storm_falcon, dawn_regent
from oath_drill import (
    REST, solve, shift, sub, scale, dot, unit, turn, between, lerp, high, aim, recoil,
    slash, rush, dip, brace, chop, rising, thrust, whirl, bash
)


def cross(a,b):
    x,y,z=a
    u,v,w=b
    return y*w-z*v,z*u-x*w,x*v-y*u


def rot_to(v,w):
    a,b=unit(v),unit(w)
    return unit((*cross(a,b),1+dot(a,b)))


def apply(q,v):
    t=scale(cross(q[:3],v),2)
    return add(add(v,scale(t,q[3])),cross(q[:3],t))


def times(a,b):
    p,q=a[:3],b[:3]
    return (*add(add(scale(p,b[3]),scale(q,a[3])),cross(p,q)),a[3]*b[3]-dot(p,q))


def xyz(q):
    x,y,z,w=unit(q)
    return tuple(map(degrees,(
        atan2(2*(w*x+y*z),1-2*(x*x+y*y)),
        asin(max(-1,min(1,2*(w*y-z*x)))),
        atan2(2*(w*z+x*y),1-2*(y*y+z*z)))))


def boots(rig,kind,frames,paths):
    """Alternate the planted foot. In the loose phase lift the sabaton,
    then plant it on the floor and bend the knee over the instep. During
    long pushes a foot can slide only after the stance runs out of room.
    """
    times_sorted=sorted(frames)
    last=times_sorted[-1]
    # Plant a boot through the middle of its support interval. Plan the
    # landing in world coordinates before lifting the trailing foot.
    for a,b in zip(times_sorted,times_sorted[1:]):
        for t in range(a+1,b):
            f=(t-a)/(b-a)
            paths[t]=lerp(paths[a],paths[b],f)
            frames[t]={n+'_thigh':((),lerp(frames[a][n+'_thigh'][1],
                frames[b][n+'_thigh'][1],f)) for _,n in SIDES}
    for side,n in SIDES:
        thigh=n+'_thigh'
        shin=n+'_greave'
        h=rig.joints[thigh].point
        k=rig.joints[shin].point
        boot=n+'_boot'
        ankle=rig.joints[boot].point
        u=dist(h,k)
        w=dist(k,ankle)
        def floor(t):
            px,pz,yaw=paths[t]
            return add((px,0,pz),turn(*ankle,0,180-yaw,0))
        stance=5 if kind=='bastion' else 4
        for time in range(last+1):
            data=frames[time]
            hip=add(h,data[thigh][1])
            px,pz,yaw=paths[time]
            phase=(time+(stance if side<0 else 0))%(2*stance)
            start=time-phase+stance//2
            a=max(0,min(last,start))
            b=max(0,min(last,start+2*stance))
            k0=max(0,(phase-stance)/stance)
            anchor=lerp(floor(a),floor(b),k0*k0*(3-2*k0))
            # Clamp at the reach of the hip, then roll out of the stride.
            ref=floor(time)
            drift=dist(ref,anchor)
            if drift>7.69:
                anchor=lerp(ref,anchor,7.69/drift)
            anchor=lerp(ref,anchor,min(1,time/6,(last-time)/6))
            lift=sin(pi*k0)*min(3.7,.26*dist(floor(a),floor(b)))
            aim_foot=add(turn(*sub(anchor,(px,0,pz)),0,yaw-180,0),(0,lift,0))
            axis=unit(sub(aim_foot,hip))
            gap=max(.01,dist(hip,aim_foot))
            pole=(.26*side,0,-1)
            bend=unit(sub(pole,scale(axis,dot(axis,pole))))
            d=(u*u-w*w+gap*gap)/2/gap
            knee=add(add(hip,scale(axis,d)),scale(bend,sqrt(max(.09,u*u-d*d))))
            thigh_q=rot_to(sub(k,h),sub(knee,hip))
            undo=(-thigh_q[0],-thigh_q[1],-thigh_q[2],thigh_q[3])
            foot_q=rot_to(sub(ankle,k),sub(aim_foot,knee))
            # Absorb reach error in the overlapping plate above the knee.
            pivot=sub(aim_foot,apply(foot_q,sub(ankle,k)))
            # A separate ankle lets the greave fold while the sole lies
            # flush against the sand. Pull the toe up on the free step.
            rise=radians(3.46*lift)*.5
            sole=times((-foot_q[0],-foot_q[1],-foot_q[2],foot_q[3]),(sin(rise),0,0,cos(rise)))
            data[boot]=(xyz(sole),(0,0,0))
            data[thigh]=(xyz(thigh_q),sub(hip,h))
            data[shin]=(xyz(times(undo,foot_q)),sub(apply(undo,sub(pivot,hip)),sub(k,h)))


def front(rig,k,pose,bone,depth,spur=0):
    move,hold=solve(rig,k,pose)['off' if bone=='board' else 'sword']
    return add(hold,turn(0,spur,-depth,*move))


def angle_at(rig,k,pose,height,depth,spur):
    hand=solve(rig,k,pose)['sword'][1]
    up=spur*cos(radians(pose[0][5]))
    target=degrees(asin(max(-1,min(1,(height-hand[1])/sqrt(depth**2+up**2))))-atan2(up,depth))
    return shift(pose,hand=(0,0,0,0,target-pose[0][4],0))


class Exercise:
    def __init__(self,one,two,rigs):
        self.ids=(one,two)
        self.skins=rigs
        self.paths={one:{},two:{}}
        self.beats={one:{},two:{}}
        self.holds=[]

    @staticmethod
    def rotate(heading,u,v):
        a=radians(heading)
        return cos(a)*u-sin(a)*v,sin(a)*u+cos(a)*v

    def pose(self,t,heading,a,b,center,first,second):
        for k,q,mark,s in zip(self.ids,(a,b),(first,second),(-1,1)):
            x,z=self.rotate(heading,*mark)
            assert t not in self.paths[k]
            self.paths[k][t]=(x+center[0],z+center[1],heading+s*90)
            self.beats[k][t]=q

    def pass_by(self,t,heading,a,b,gap,mid=0,depth=0,slip=0):
        self.pose(t,heading,a,b,(mid,depth),(-gap*.5,slip*.5),(gap*.5,-slip*.5))

    def hit(self,t,heading,a,b,depth,part,reach,mid=0,z=0,ring=True,spur=0):
        lead,reply=self.ids
        # The point on the second surface sets the height. Solve the pitch
        # of the first weapon, then put that precise point on the mark.
        q=front(self.skins[reply],reply,b,part,reach)
        a=angle_at(self.skins[lead],lead,a,q[1],depth,spur)
        p=front(self.skins[lead],lead,a,'edge',depth,spur)
        assert abs(p[1]-q[1])<.001
        first=(p[2],-p[0])
        second=(-q[2],q[0])
        u=-(first[0]+second[0])*.5
        v=-(first[1]+second[1])*.5
        dx,dz=self.rotate(heading,u,v)
        self.pose(t,heading,a,b,(mid+dx,z+dz),first,second)
        self.holds.append((t,depth,part,reach,mid+dx,q[1],z+dz,ring,spur))
        return a,b

    def export(self):
        times=sorted(self.paths[self.ids[0]])
        length=times[-1]
        rows=[]
        for k in self.ids:
            r=self.skins[k]
            frames={}
            path=self.paths[k]
            for t in times:
                q=self.beats[k][t]
                frames[t]=solve(r,k,q,sin(t*2*pi*4/length))
            boots(r,k,frames,path.copy())
            clip=r.clip('yard',length/20)
            for name in frames[0]:
                for ch in (0,1):
                    samples=range(length+1) if name.endswith(('_thigh','_greave','_boot')) else times
                    values={t/length:frames[t][name][ch] for t in samples}
                    if not any(any(v) for v in values.values()):
                        continue
                    if len(set(values.values()))==1:
                        values={0:values[0]}
                    (clip.move if ch else clip.rot)(name,values)
        for t in times:
            row=[t]
            for k in self.ids:
                x,z,yaw=self.paths[k][t]
                row+=round(x/16,6),round(z/16,6),round(yaw,4)
            rows.append(row)
        contacts=[[t,d,part,e,round(x/16,6),round(y/16,6),round(z/16,6),ring,spur]
                   for t,d,part,e,x,y,z,ring,spur in self.holds]
        return dict(steps=rows,touches=contacts)



def red(rigs):
    """The door. Stop the end of the sword twice. Step through the third cut
    and hold it at the strong, leaving the mace free to come round the side.
    """
    a,b='champion','bastion'
    fight=Exercise(a,b,rigs)
    p,hit=fight.pass_by,fight.hit
    stand,keep=REST[a],REST[b]
    load,cut,recover=slash(a,-1,14,22,96)
    wall=brace(b,14,-2,20)
    lunging=thrust(a,-1,-3,22)
    pair=high(a,6,67),brace(b,11,-5,21)
    p(0,0,stand,keep,128)
    p(9,-6,shift(stand,lean=(-6,8,2),step=7),shift(keep,step=-6),130,-3)
    p(21,-18,load,pair[1],118,2)
    p(26,-18,shift(load,(-2,1,-1,-8,1,4),step=-7),wall,119,1)
    p(29,-17,between(load,cut,.48),wall,110,1)
    v,w=hit(32,-16,cut,wall,61.5,'board',7.5,4)
    hit(35,-16,v,w,61.5,'board',7.5,6,ring=False)
    p(40,-11,shift(v,(-2,3,7,25,35,0),lean=(19,0,0)),w,108,2)
    p(48,-4,lunging[0],shift(w,off=(-5,0,3,8,0,-9)),118,5)
    v,w=hit(53,2,lunging[1],brace(b,12,-3,16),61.5,'board',7.5,12)
    hit(57,3,v,w,61.5,'board',7.5,14,ring=False)
    p(63,7,shift(lunging[0],hand=(0,-4,1,-19,-10,0)),recoil(b)[0],128,23)
    # The man in silver sees daylight and throws a cut from the roof.
    # The Bastion steps across it, sets the shield, and drives him back.
    p(72,15,*pair,111,24)
    p(81,22,high(a,18,101),bash(b)[0],99,20)
    p(85,23,high(a,10,79),wall,88,15)
    p(89,19,shift(rush(a,-40,27,34),lean=(12,-3,2)),bash(b)[1],77,10,1,-13)
    v,w=hit(93,16,rush(a,-64,26,5),shift(bash(b)[1],off=(-2,9,0,26,-8,7)),29,'board',7.5,5)
    hit(98,13,v,w,29,'board',7.5,-6,ring=False)
    v=shift(v,(3,-2,6,-3,0,-7),lean=(17,-8,7),step=-8)
    v,w=hit(105,10,v,shift(w,off=(-2,-4,0,0,0,0)),30,'board',7.5,-16,ring=False)
    mace=slash(b,1,18,24,96)
    p(111,7,aim(a,-32,43,17,-3,-9,4),mace[0],77,-20,0,-12)
    p(116,4,shift(high(a),lean=(14,9,0)),between(mace[0],mace[1],.42),78,-24)
    # Turn the head of the mace out to the sword side.
    v,w=hit(120,0,aim(a,36,22,15,7,-12,1),mace[1],29,'edge',18,-29)
    hit(124,-2,v,w,29,'edge',18,-38,ring=False)
    p(129,-5,shift(v,(4,3,8,-39,38,0),lean=(19,-23,-7)),mace[2],91,-44)
    p(137,-11,recoil(a)[0],brace(b),120,-41)
    p(145,-17,recoil(a)[1],keep,131,-35)
    p(155,-23,shift(recoil(a)[2],step=-5),shift(keep,lean=(6,-3,2)),126,-29)
    # A low invitation. Let the flanged head pass, then come up under it.
    p(167,-18,rising(a)[0],mace[0],107,-22)
    p(174,-12,dip(a),mace[1],92,-21,-6,-11)
    p(180,-6,rising(a)[0],mace[2],94,-17)
    v,w=hit(186,-4,rising(a)[1],brace(b,10,-2,13),60,'board',7.4,-14)
    hit(191,-3,v,brace(b,12,-2,23),60,'board',7.4,-9,ring=False)
    p(198,4,rising(a)[2],recoil(b)[0],114,0)
    p(205,11,slash(a,1,8,24)[0],brace(b,11,-5),117,4)
    p(210,13,between(*slash(a,1,8,24)[:2],.46),brace(b,12,-3),111,5)
    v,w=hit(214,14,slash(a,1,8,24)[1],brace(b,13,-2,24),61,'board',7.5,10)
    hit(217,14,v,w,61,'board',7.5,12,ring=False)
    p(225,11,shift(v,(5,3,6,-37,33,0),lean=(17,-24,-5)),w,110,15)
    p(234,7,high(a),keep,121,13)
    p(246,4,between(high(a),stand,.64),shift(keep,lean=(-13,3,2)),129,6)
    p(258,0,stand,keep,128)
    return fight.export()


def blue(rigs):
    """The heron. Draw out the little shield with the tip, coast past
    it, and haul it down with the actual inside spur on the backswing.
    The marshal answers by cutting into the haft, then taking the space.
    """
    a,b='falcon','marshal'
    fight=Exercise(a,b,rigs)
    p,hit=fight.pass_by,fight.hit
    slow=REST[a]
    stand=REST[b]
    toe,point,_=thrust(a,-1,1,19)
    shield=brace(b,13,-4,21)
    steel=thrust(b,1,5,25)
    def perch(k):
        return aim(a,33*k,28,7*k,26*k,-9)
    p(0,0,slow,stand,128)
    p(11,8,perch(1),shift(stand,lean=(0,-14,1),step=-7),122,4)
    p(23,17,toe,brace(b),112,9)
    p(28,18,shift(toe,(1,1,0,-12,4,0),lean=(-9,7,2)),brace(b,16,-2,26),106,12)
    p(34,16,shift(toe,(0,-4,5,-9,-7,0),hips=(0,-2,0)),brace(b,11,-3,24),115,10)
    v,w=hit(41,15,point,brace(b,18,-3,13),62,'board',7,18)
    hit(44,15,v,w,62,'board',7,21,ring=False)
    p(50,13,shift(v,(6,3,7,-13,27,0),step=-18),w,101,22)
    v,w=hit(55,9,shift(point,(0,4,1,0,0,0)),shield,62,'board',7,30)
    hit(58,8,v,w,62,'board',7,32,ring=False)
    p(64,2,perch(-1),shift(shield,off=(1,3,1,0,8,4)),106,28)
    # Long step to the unguarded side. Let the point slide past,
    # roll the edge in, then use the concave spur as a crook.
    p(73,-7,aim(a,8,9,68,-31,12),shift(shield,off=(-5,-3,4,22,11,9)),83,26,4,20)
    p(80,-11,shift(rush(a,-10,18,4),(0,0,0,0,0,84)),shift(shield,off=(-4,1,0,13,13,6)),60,19,1,15)
    hold=brace(b,17,-4,23)
    v,w=hit(86,-14,shift(rush(a,-7,17,3),(0,0,0,0,0,89)),hold,35.7,'board',7,12,spur=10.5)
    hit(92,-15,v,w,35.7,'board',7,1,ring=False,spur=10.5)
    v=shift(v,(1,-3,5,-7,0,5),lean=(19,-41,-8),hips=(1,-2,1),step=-18)
    w=shift(w,off=(2,-8,-2,6,0,-12),lean=(-17,-11,-7),hips=(0,-3,-2),step=20)
    hit(100,-14,v,w,35.7,'board',7,-17,ring=False,spur=10.5)
    p(107,-13,shift(v,(0,5,3,-27,16,48),step=6),dip(b),71,-24,-4,14)
    p(115,-8,perch(-1),steel[0],92,-30)
    # Two different crossings as the marshal chases the long weapon.
    def parry(side):
        return shift(aim(a,10*side,0,74*side,-16*side,11,4),(-4,0,0,0,0,0))
    v,w=hit(121,-4,parry(1),steel[1],46,'edge',26,-33)
    hit(124,-1,v,w,46,'edge',26,-38,ring=False)
    p(130,4,shift(v,(0,1,3,-48,-3,0),lean=(9,-19,1)),high(b,3,78),98,-40)
    v,w=hit(136,8,parry(-1),rush(b,5,28,-5),45.5,'edge',19,-42)
    hit(140,11,v,w,45.5,'edge',19,-44,ring=False)
    p(146,14,recoil(a)[0],shift(w,hand=(2,-4,0,50,-11,0)),106,-43)
    p(155,22,shift(slow,lean=(-3,8,6),step=-8),brace(b,11,-5,16),119,-31)
    # Wheel the long blade for a miss, replant, use the retreating step
    # as the draw for a low back cut. Give the fighter time to turn.
    spin=whirl(a,1,17,9)
    for j,pose in enumerate(spin):
        ready=between(shield,recoil(b)[0],sin(j*pi/16))
        p(163+2*j,19-j*1.9,pose,ready,105+19*sin(j*pi/16),-23+1.7*j)
    p(203,-14,slash(a,-1,9,16)[0],brace(b,13,-5,16),99,7)
    v,w=hit(209,-13,slash(a,-1,9,16)[1],brace(b,16,-1,16),61,'board',7,12)
    hit(212,-13,v,w,61,'board',7,13,ring=False)
    p(219,-9,shift(v,(-2,1,4,33,31,0),lean=(15,19,6)),recoil(b)[0],118,13)
    p(228,-4,high(a,11,79),steel[0],109,12)
    v,w=hit(236,1,rush(a,-8,19,0),rush(b,9,19,9),47,'edge',31,8)
    hit(240,3,v,w,47,'edge',31,6,ring=False)
    hit(247,6,shift(v,(1,4,3,7,0,0),lean=(11,0,4)),
        shift(w,(1,1,3,14,16,0),lean=(2,20,8)),47,'edge',31,0,ring=False)
    p(254,7,perch(1),high(b,7,68),111,-2)
    p(263,4,shift(slow,lean=(-12,4,0),step=12),shield,124,-3)
    p(276,0,slow,stand,128)
    return fight.export()


def shapes():
    rigs=dict(champion=crimson_duelist(),bastion=walking_keep(),falcon=storm_falcon(),marshal=dawn_regent())
    return rigs,dict(red=red(rigs),blue=blue(rigs))


def write(g):
    rigs,book=shapes()
    for r in rigs.values():
        r.write(g)
    dest=g.ASSETS/'rigs'/'order_passes.json'
    dest.parent.mkdir(parents=True,exist_ok=True)
    dest.write_text(json.dumps(book,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
