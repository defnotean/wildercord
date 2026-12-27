"""A Wedding for Seven Streets. Two people share a dance floor, keeping
the lead's right hand and the other dancer's left free for a long ribbon.
The walk is solved in floor space before either clip is baked.
"""
from math import sin,cos,pi,radians,degrees,atan2,asin,acos,hypot,sqrt,floor
from folk_motion import Motion,hold,matrix,product
from folk_drapers import vera,pip
from folk_scholars import perrin,sparks
from folk_dawn import lively
from folk_art import S, HAND as X

G='gold'
W='white'
D='indigo'
C='carmine'
A='glass'
END=490


def ready(sign):
    bride=sign<0
    p=vera(True) if bride else perrin(True)
    p.bend_knees()
    # The original thread is on the two ribbon hands. The pin goes
    # on the other lapel where Vera can reach it on the way back.
    p.fore[-sign].box(D,-sign*X,13.593,-.13,4.472,.83,4.32)
    if bride:
        h=p.head
        for j in range(-4,5):
            x=j*1.331
            y=33.3+.312*(4-abs(j))
            z=-3.46+.151*j*j
            h.box(G,x,y,z,1.946,1.956,.637,rz=-j*13)
            pip(h,x,y+.493,z-.382,.834 if j%2 else 1.304,W if j%2 else 'blossom')
        for s in S:
            q=lively(p,h,'veil_'+str(s+1),(s*3.421,33.521,3.73),(-9,6,8),.563+s*.24)
            for j in range(5):
                x=s*(3.476+.714*j)
                y=31.416-4.134*j
                z=4.388+1.502*j
                q.box(W,x,y,z,4.874,4.713,.568,rx=-20,rz=s*9)
                q.box(G,x+s*2.037,y,z-.341,.596,4.692,.4,rx=-20,rz=s*9)
                pip(q,x,y,z+.291,1.097,'blossom')
            for j in range(3):
                q.beam(G,(x+s*(1-j),y-1.93,z+.52),(x+s*(1.52-j),y-5.261+j*.74,z+1.6),.254)
            for j in range(4):
                x=s*(3.371+j*1.534)
                pip(p.skirt,x,3.224+.533*sin(j*1.647),-5.986+j*.18,.918,W)
        p.body.box(W,0,18.783,-2.678,7.984,2.041,.853,rz=26)
        pip(p.body,2.454,19.561,-3.613,1.734,'carmine')
        for i in range(3):
            sparks(p.body,-2.422+i*1.467,17.188+i*.77,-3.727,.573)
    else:
        # One last fitting.
        p.body.beam(G,(1.442,18.109,-3.81),(4.366,21.712,-3.798),.234)
        p.body.box('lantern',4.361,21.658,-3.874,.831,.853,.791,rz=26)
        for s in S:
            p.body.box(C,s*1.158,22.274,-4.716,2.449,1.647,.633,rz=-s*22)
            p.arms[s].box(G,s*X,23.002,.142,4.649,.773,4.318,rz=-s*7)
            for j in range(4):
                p.arms[s].box(G,s*(X+2.136),21.641,j*1.062-1.464,.368,2.623+.386*j,.388,rz=s*8)
        p.body.box(G,0,22.353,-5.181,1.273,1.543,.61,rz=45)
        pip(p.body,-2.991,20.542,-3.768,1.653,C)
        for j in range(4):p.body.box(W,.3,18.516-j*1.712,-3.229,.487,.568,.391)
    return p


def ease(t,a,b):
    f=max(0,min(1,(t-a)/(b-a)))
    return f*f*(3-2*f)


def curve(t,*pairs):
    prev=pairs[0]
    for v in pairs[1:]:
        if t<=v[0]:return prev[1]+(v[1]-prev[1])*ease(t,prev[0],v[0])
        prev=v
    return prev[1]


def place(t,s):
    # The meeting, two bows, a walk in a ring, the underarm turn.
    # Vera makes the last adjustment to the pin. They draw apart until
    # the thread is taut and come back to the same place for a curtain call.
    r=curve(t,(0,2.69),(58,1.137),(84,.914),(132,1.373),(176,.901),(213,1.724),
            (261,1.162),(294,.798),(347,.622),(359,.661),(396,1.986),(429,1.161),(466,.682),(490,.686))
    a=curve(t,(0,0),(52,-11),(98,7),(209,185),(263,173),(331,193),(375,231),(452,360),(490,360))
    z=curve(t,(0,-1.936),(62,0),(122,.26),(236,.061),(284,.417),(370,-.218),(466,.601),(490,.601))
    cx=curve(t,(0,0),(63,.12),(155,-.317),(263,.241),(354,-.128),(490,0))
    yaw=a+curve(t,(0,-12*s),(20,-6*s),(61,-82*s),(111,-90*s),(181,-74*s),(201,-88*s),
                (283,-90*s),(307,-80*s),(336,-69*s),(363,-81*s),(394,-99*s),(436,-72*s),(470,-12*s),(490,0))
    if s<0:
        yaw+=360*ease(t,207,268)-360*ease(t,368,425)
    else:
        yaw+=curve(t,(0,0),(204,0),(235,-19),(275,0),(337,-12),(357,0),(490,0))
    return cx+s*r*cos(radians(a)),z-s*r*sin(radians(a)),yaw


def foot_at(t,s,i,unit):
    x,z,a=place(t,s)
    half=2.12+.19*sin(.102*t+s)
    lead=i*.511*s
    return (x/unit-half*i*cos(radians(a))+lead*sin(radians(a)),
            z/unit+half*i*sin(radians(a))+lead*cos(radians(a)),a-7*i)


def stride(t,s,i,unit):
    # Each heel remains still for a little over half its cycle. Plant
    # on the floor in world space. Only a moving foot lifts.
    step=14
    phase=7 if i==s else 0
    prev=floor((t+phase)/step)*step-phase
    u=foot_at(prev,s,i,unit)
    v=foot_at(prev+step,s,i,unit)
    g=ease(t,prev+3.6,prev+step-3.6)
    w=min(1,hypot(v[0]-u[0],v[1]-u[1])*.267+abs(v[2]-u[2])*.007)
    x,z,a=tuple(a+(b-a)*g for a,b in zip(u,v))
    h=sin(pi*g)*1.761*w
    return x,z,a,h


def orientation(r):
    return (degrees(atan2(r[2][1],r[2][2])),degrees(asin(max(-1,min(1,-r[2][0])))),degrees(atan2(r[1][0],r[0][0])))


def steps(p,clip,s):
    unit=(.921 if s<0 else 1.023)/16
    names={1:'right',-1:'left'}
    tracks={}
    def key(k,t,pos,move=False):
        tracks.setdefault((k,move),{})[t/END]=pos
    # A bent knee takes the extra height under the body. Match the sole
    # angle to the floor by cancelling both joint frames at the boot.
    worst=0
    for t in range(0,END+1):
        x,z,a=place(t,s)
        c=cos(radians(a))
        b=sin(radians(a))
        x,z=x/unit,z/unit
        rise=-.375-.24*cos(pi*t/3.5)-1.161*(ease(t,52,66)-ease(t,66,79))-.93*(ease(t,302,319)-ease(t,322,344))
        sol={}
        for i in S:
            u,v,yaw,h=stride(t,s,i,unit)
            lateral=-(u-x)*c+(v-z)*b-2.07*i
            fwd=(u-x)*b+(v-z)*c
            sol[i]=lateral,fwd,yaw-a,h
            worst=max(worst,hypot(lateral,fwd))
            rise=min(rise,h+sqrt(max(.01,10.061**2-lateral*lateral-fwd*fwd))-10.08)
        key('root',t,(-x,rise,-z),True)
        key('root',t,(0,a,0))
        for i,(dx,dz,yaw,h) in sol.items():
            dy=10.08+rise-h
            dist=hypot(dx,dy,dz)
            lean=degrees(atan2(dx,dy))
            knee=acos(max(-1,min(1,(dist**2-5.79**2-4.29**2)/(2*5.79*4.29))))
            pitch=atan2(dz,hypot(dx,dy))+atan2(4.29*sin(knee),5.79+4.29*cos(knee))
            high=(degrees(pitch),0,lean)
            low=(-degrees(knee),0,0)
            shoe=orientation(product(list(zip(*product(matrix(high),matrix(low)))),matrix((0,yaw,0))))
            key('leg_'+names[i],t,high)
            key('shin_'+names[i],t,low)
            key('foot_'+names[i],t,shoe)
    assert worst<9.8,worst
    # Evaluate the saved channels independently. Both contact position
    # and sole angle must agree with the flat landing at every tick.
    for t in range(END+1):
        base=tracks['root',True][t/END]
        body=matrix(tracks['root',False][t/END])
        for i in S:
            target=stride(t,s,i,unit)
            def offset(o,m,v):
                return tuple(a+sum(b*c for b,c in zip(row,v)) for a,row in zip(o,m))
            sole=offset(base,body,(i*2.07,11.7,0))
            m=body
            for joint,length in [('leg_',5.79),('shin_',4.29),('foot_',1.62)]:
                m=product(m,matrix(tracks[joint+names[i],False][t/END]))
                sole=offset(sole,m,(0,-length,0))
            assert hypot(sole[0]+target[0],sole[1]-target[3],sole[2]+target[1])<.004,(s,t,i,sole,target)
            assert m[1][1]>.9999

    for (k,move),track in tracks.items():clip.keys(k,track,'position' if move else 'rotation')


def dance(s):
    p=ready(s)
    bride=s<0
    first=hold(14,32,-7,out=17,roll=9)
    m=Motion(p,first,first,phase=.371 if bride else .761,free=1,step=16)
    a=p.rig.clip('promise',END/20,False)
    steps(p,a,s)
    def pose(k,*entries):
        m.turn(a,k,{j/END:t for j,t in entries})
    def arm(i,*entries):
        m.arms(a,i,{j/END:t for j,t in entries})
    # Rise from the bow at slightly different times. The two coat hems
    # drag through turns independently. Vera leads the second turn.
    pose('body',(21,(-4,4*s,6*s)),(44,(-3,-9*s,-3*s)),(55,(1,2,1)),(62 if bride else 69,(-27 if bride else -44,4*s,0)),
         (83,(5,7*s,3*s)),(121,(3,16*s,7*s)),(152,(-7,2*s,2*s)),(184,(-7,-9*s,-8*s)),(205,(7,11*s,-3*s)),
         (223,(11,-17*s,9*s)),(248,(7,8*s,7*s)),(262,(-3,21*s,-5*s)),(275,(-5,-4*s,3*s)),(294,(-3,-6*s,-2*s)),
         (318,(-9 if bride else -18,3,4*s)),(338,(10 if bride else -19,-11*s,6*s)),(352,(3 if bride else -8,-7*s,1)),
         (370,(5,4,12*s)),(397,(7,16*s,-7*s)),(428,(-4,3,-6*s)),(451,(-1,16*s,4*s)),(465,(2,9*s,-6*s)),
         (478,(-21,0,-3*s)))
    pose('head',(19,(1,17*s,3*s)),(34,(2,-29*s,0)),(62,(-14,0,5*s)),(78,(11,-7*s,6)),
         (129,(2,-18*s,-7*s)),(157,(-8,12*s,3*s)),(195,(7,-12*s,5*s)),(221,(4,41 if bride else 12,8*s)),
         (246,(10,-33 if bride else -7,3*s)),(274,(1,6,2*s)),(295,(-13,2,-6*s)),(311,(-7,3,-2)),
         (329,(-3 if bride else -17,12*s,6*s)),(349,(11 if bride else 2,4*s,12*s)),
         (382,(4,-19*s,3*s)),(418,(-2,29*s,7*s)),(441,(2,-21*s,0)),(462,(2,-33*s,10*s)),
         (471,(5,-7*s,-1)),(478,(-14,1,-3)))
    pose('hem',(54,(4,8,-3*s)),(96,(2,-6,2*s)),(180,(-4,-13,0)),(195,(3,14,5*s)),
         (214,(-6,-21,6*s)),(235,(-14 if bride else 2,-57 if bride else 19,7*s)),
         (261,(-4,-24,6*s)),(277,(4,13,-4*s)),(324,(-7,9*s,2*s)),
         (396,(-14,47 if bride else -21,-9*s)),(424,(-5,-10,8*s)),(461,(3,5,-5*s)))
    if bride:
        for i in S:
            pose('veil_'+str(i+1),(67,(-7,11*i,7*i)),(163,(-11,-11,12*i)),(211,(-17,-5,3*i)),(238,(-19,-47,15*i)),
                 (257,(-23,-41,18*i)),(271,(-2,9,4*i)),(308,(-9,-5,7*i)),(345,(5,3,5*i)),(371,(-9,14,3*i)),
                 (408,(-28,26,17*i)),(443,(-16,-19,6*i)),(472,(-8,4,4*i)))
    a.move('blink',{(t+j)/END:(0,-1.39 if j==2 else 0,0)
                    for t in (12,61 if bride else 69,110,181,247,327,363,432,479) for j in (0,2,4)})
    arm(-s,(24,hold(19,60,-22,out=25)),(49,hold(38,35,-14,out=16)),(67,hold(7,51,-18,out=7,reach=28)),
        (94,hold(47,49,12,out=19)),(140,hold(36,46,6,out=9)),(177,hold(27,59,13,out=18)),
        (205,hold(54,61,-13,out=17)),(226,hold(105 if bride else 91,35,-27,out=24)),
        (247,hold(116 if bride else 94,32,-19,out=22)),(269,hold(42,59,-12,out=17)),
        (298,hold(24,41,-6,out=16)),(329,hold(31,31,7,out=24)),(346,hold(62,38,-15,out=21)),
        (368,hold(46,45,13,out=11)),(398,hold(82,14,-4,out=28)),(425,hold(64,32,0,out=14)),
        (451,hold(26,45,-13,out=28)),(468,hold(3,51,-13,out=7)),(481,hold(-9,36,-11,out=7)))
    if bride:
        arm(-1,(33,hold(3,12,-5,out=34)),(64,hold(-4,24,-5,out=57)),(89,hold(24,13,4,out=36)),
            (152,hold(15,17,28,out=78)),(185,hold(-11,32,-14,out=58)),(218,hold(34,39,-23,out=42)),
            (245,hold(13,61,-13,out=26)),(263,hold(7,37,-9,out=33)),(291,hold(41,69,-13,out=19)),
            (323,hold(57,41,0,out=11,reach=12)),(341,hold(84,21,0,out=4,reach=12)),
            (346,hold(79,28,-22,out=7,reach=19)),(360,hold(41,74,12,out=16,reach=13)),(377,hold(4,38,1,out=46)),
            (405,hold(0,31,4,out=83)),(445,hold(19,56,-9,out=29)),(462,hold(61,64,14,out=57)),(481,hold(1,17,-22,out=54)))
    else:
        arm(1,(28,hold(31,47,0,out=19,reach=32)),(52,hold(31,65,-19,out=18,reach=46)),
            (67,hold(14,97,-31,reach=59)),(91,hold(4,21,-12,out=19)),(123,hold(-9,13,-19,out=55)),
            (164,hold(-13,18,-12,out=37)),(204,hold(-21,31,-12,out=64)),(243,hold(13,27,-21,out=72)),
            (276,hold(31,58,4,out=26,reach=23)),(304,hold(36,81,-14,out=9,reach=27)),
            (327,hold(8,32,2,out=23)),(352,hold(-11,17,1,out=32)),(388,hold(8,24,-15,out=53)),
            (411,hold(-7,21,22,out=63)),(441,hold(47,53,0,out=32)),(461,hold(22,49,-8,out=12,reach=21)),(479,hold(21,82,0,reach=46)))
    m.soften(a,False)
    return p


def write(g):
    for i in S:dance(i).rig.write(g)
