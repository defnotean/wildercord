"""Tidefolk with segmented gill fins, illuminated jewels and trailing bells."""
from folk_art import Person,HAND as X,S,SWATCH,star,roll,brim,purse
from folk_motion import Motion,hold
from folk_inns import (Y,H,B,G,I,L,C,W,M,barrel,earring,basket,dial,bun)
from folk_blossoms import flower,knot,sleeves


ABYSS=(
    '2c194d 604989 9a8ac8 cac8ed fef1fd',
    '0b3447 256063 4a998e 83c6b6 e2fcdc',
    '482358 72467e a670a1 e2abd5 fff8f5',
    '191839 293569 436799 629ac3 b3eafa',
    '391732 682852 a54269 dc7883 ffc7a5',
    '113840 295b54 628b68 b4be76 f9eea9',
    '180e2e 452445 704567 a16e88 f7b1c4',
    '193559 3b5e99 62a6bf 98f2ed ebffe9',
    '351e21 6b382e 99634c cf9962 fce29b',
)
D='deep'
T='fin'
A='silk'
F='trim'
R='shell'
Q='foam'
U='indigo'
P='blossom'
STYLES=(
    ('pearl_jeweler','violet','violet','mulberry'),
    ('abyssal_cartographer','sea','blue','sea'),
    ('kelp_alchemist','cloud','indigo','blue'),
)


def tides(index,v,**kw):
    name,hair,coat,trim=STYLES[index]
    if v:
        hair=('blond','ink','copper','mist','violet','sea')[(v-1)*3+index]
        coat=('sea','sage','berry','blue','mulberry','jade')[(v-1)*3+index]
        trim=('moss','ochre','mulberry','mist','violet','indigo')[(v-1)*3+index]
    colors={'skin':ABYSS[v*3+index],D:SWATCH[hair],A:SWATCH[coat],F:SWATCH[trim],
            T:SWATCH[(P,'wisp','sage')[v]],
            R:'784263 be7689 e9adad ffdcbd fff7ed',Q:'117367 29b884 93f5bd f1fed0 fffde5'}
    p=Person(name if not v else name+'_'+str(v),0,D,A,F,U,dyes=colors,face=index+8*v,**kw)
    h=p.head
    p.locks(v-1 if v!=1 else 1)
    for s in S:
        a=h.joint('fin'+str(s+1),s*4.39,26.67,0)
        for j in range(4):
            a.box(T,(4.53+j*.69)*s,26.91+j*.31,.11+.17*j,1.16,3.54-j*.52,1.16,rz=9*s)
        for j in range(3):
            a.beam('skin',(s*4.46,26.44,-.36),
                   (s*(7.82-j*.67),29.07-j*2.01,1.33-j*.37),.46,.66)
        p.motion.append((a.name,(8,13*s,7*s),.35*s))
        for j in range(3+v):
            p.face.box(T,s*(2.32+j*.41),26.57-j%2*.41,-4.3,.32,.27,.26,rz=34)
        if v==1:
            p.hair.box(D,s*3.86,28.02,-4.12,1.54,5.11,1.33,rz=8*s)
            p.hair.box(D,s*1.66,30.92,-4.39,2.56,2.81,1.61,rz=17*s)
        if v==2:
            earring(h,s,5.71,25.26,-.11)
            p.hair.box(D,1.86*s,30.91,-4.73,3.07,1.61,1.47,rz=-11)
    return p


def scallop(a,x,y,z,r=1):
    for j in range(-2,3):
        k=(2-abs(j))*.47
        a.box(R if j%2 else L,x,y+(1.03+k*.5)*r,z,
              1.09*r,(2.33+k)*r,1.57*r,rz=j*22,pivot=(x,y,z))
        a.box(R,x,y+r,z-.76*r,.34*r,2.04*r,.33*r,rz=j*22,pivot=(x,y,z))
    a.box(G,x,y-.23*r,z,1.66*r,.89*r,1.74*r)


def pearl_jeweler(v=0):
    p=tides(0,v,smile=1,brow=-7,eye='gem',width=.93)
    h=p.head
    h.box(G,0,30.66,0,9.74,.84,9.57,rz=3)
    scallop(h,0,30.92,-4.89,1.12)
    for s in S:
        for j in range(3):
            h.box(G,s*(1.76+1.12*j),32.59-.53*j,-4.17,.67,3.24-j*.53,.71,rz=-s*(17+j*13))
            h.box(R,s*(2.29+1.26*j),33.91-.62*j,-4.31,1.06,1.11,.97,rz=45)
        locks=h.joint('wave'+str(s+1),s*3.23,28,3.87)
        for j in range(5):
            x=s*(4.37+j)
            y=27.46-j*3.81
            locks.box(D,x,y,4.71+j*.84,5.52-.32*j,5.4,5.77-j*.35,rx=-13,ry=25,rz=23*s)
            locks.box(D,x+s*2.67,y-.96,3.38+j*.84,1.97,4.31,2.18,rx=9,rz=s*(-1)**j*21)
        locks.box(D,s*10.88,11.52,8.31,3.66,3.84,3.92,rz=-36*s)
        p.motion.append((locks.name,(5,12,6*s),.37*s))
        a=h.joint('pearl'+str(s+1),s*6.04,27.34,.88)
        a.box(G,s*6.04,24.36,.88,.33,5.94,.38)
        for j in range(3):a.box(R,s*6.04,26.25-j*2,.91,.91,1.24,.94,rz=45)
        p.motion.append((a.name,(9,6,8*s),.16*s))
    coral=h.joint('coral',4.75,29,1.64)
    for j in range(3):
        x=5.41+j*2.01
        coral.beam('berry',(x,29.46+j*.31,1.62),(x+2.16,29.92+j*.32,1.64),.91)
        coral.path(P,[(x,29.67+j*.33,1.61),(x-.34,31.37+j*.71,1.59),
                      (x+.39,32.34+j*.71,1.62)],.83)
        coral.box(R,x+.46,32.54+j*.71,1.66,1.14,1.22,1.24,rz=19)
    p.robe(A,R,1.34)
    sleeves(p,F,R,8.6)
    p.cuffs(F,G)
    p.cloak(A,F,17)
    for s in S:
        p.body.box(F,2.12*s,19.72,-2.93,2.31,8.38,1,rz=-34*s)
        p.body.box(G,2.04*s,19.59,-3.52,.47,8.21,.51,rz=-34*s)
        p.skirt.box(F,3.09*s,7.05,-3.36,2.31,11.19,1.51,rz=16*s)
        p.skirt.box(R,3.61*s,7.11,-4.11,.72,11.56,.62,rz=16*s)
        for j in range(5):
            x=j*.93*s
            p.trim.box(R,x,19.67+j*j*.23,-3.95+j*.14,1.07,.95,1.08,rz=45)
            p.skirt.box(R,x,8.24+j*j*.21,-4.27,.91,.91,.93,rz=45)
        for j in range(2):
            p.fore[s].box(G,s*X,13.41+j*1.69,-.16,4.21,.83,4.36,rz=4*s)
    p.body.box(G,0,14.68,-.17,9.18,2.26,6.88)
    p.body.box(F,0,14.68,-.17,9.24,.84,6.99)
    scallop(p.skirt,-3.32,9.64,-4.57,.83)
    star(p.body,0,14.61,-3.99,'gem',1.49)
    a=p.grip[-1].joint('lit_orb',-X,Y,-.71)
    barrel(a,-X,Y+4.06,-.83,R,3.49,2.33)
    a.box(W,-X,Y+4.06,-.83,2.44,3.48,2.48,ry=29)
    a.hoop('lantern',-X,Y+4.06,-.83,2.14,.35,.31,n=10)
    for j in range(3):
        a.box('lantern',-X+1.61*(-1)**j,Y+3.08+j*1.51,-2,.47,.51,.47,rz=42)
    m=Motion(p,hold(17,32,-21,out=32),hold(39,78,-2,reach=-7,out=39,roll=-5),
             look=(4,6,-5),torso=(1,-11,-2),step=13,pace=1.21,phase=.21,free=1)
    a=m.work(5.68)
    m.arms(a,-1,{.24:hold(56,73,0,out=37),.51:hold(28,57,3,reach=17,out=12),
                 .74:hold(44,67,0,out=16),.87:hold(38,83,0,out=19)})
    m.arms(a,1,{.26:hold(11,58,9,out=21),.52:hold(36,61,2,reach=46),
                .66:hold(41,58,1,reach=49),.84:hold(29,76,1,out=36)})
    m.turn(a,'head',{.19:(9,33,7),.47:(-9,18,-2),.75:(-6,27,9),.88:(5,24,1)})
    m.turn(a,'body',{.27:(5,-14,1),.5:(-4,9,-4),.74:(0,19,1)})
    a.sway('lit_orb',(0,1.66,0),.46,(0,1.39,0),cycles=2,move=True)
    a.sway('lit_orb',(0,39,0),.24)
    m.soften(a)
    return p


def cartographer(v=0):
    p=tides(1,v,eye='sea',brow=4,smile=1)
    h=p.head
    shell=h.joint('bell',0,30,0)
    brim(shell,M,32.69,5.78,3.47,rx=9,rz=-6)
    brim(shell,G,30.95,5.89,.99,rx=9,rz=-6)
    brim(shell,H,34.66,4.27,1.17,rx=9,rz=-6)
    shell.box(M,0,29.67,4.5,10.13,6.01,3.47,rx=11,rz=-6)
    shell.box('glass',-.61,33.16,-5.44,4.64,4.5,1.77,rx=-12)
    shell.hoop(G,-.61,33.16,-6.29,2.72,.9,1.4,10)
    shell.box('wisp',-1.74,33.85,-6.44,1.76,.57,.37,rz=33)
    for s in S:
        shell.box(M,s*5.1,30.93,.21,2.46,5.05,5.39,rx=12)
        shell.box(B,s*6.24,30.93,.21,.93,4.99,4.86,rx=12)
        for j in range(8):
            shell.box(G,s*6.72,33.47,.21,.81,.74,2.35,rx=j*45,pivot=(s*6.72,30.93,.21))
        for j in range(3):
            shell.box('brass',s*6.89,30.93+(j-1)*1.41,.21,.57,.44,4.56-1.51*(j!=1),rx=11)
        p.body.box(L,s*1.63,19.37,-2.89,1.77,8.98,.77,rz=-28*s)
        p.body.box(B,s*3.16,19.24,-3.1,1.51,9.37,.66,rz=-12*s)
        p.arms[s].box(A,s*X,19.21,0,4.79,6.48,5.46,rz=s*5)
        p.arms[s].box(F,s*X,17.29,0,5.03,2.61,5.77,rz=s*5)
        p.fore[s].box(F,s*X,16.58,.04,3.71,2.91,3.92)
        p.trim.box(M,s*3.29,20.42,-3.63,2.42,2.37,.62,rz=s*12)
        star(p.trim,s*3.29,20.42,-3.98,B,.97)
        p.legs[s].box(M,s*2.09,4.47,0,4.01,.61,4.11)
    p.robe(A,L,6.58)
    p.body.box(B,0,14,-.11,9.61,2.45,7.13,rz=4)
    p.body.box(G,1.31,14.13,-3.81,2.11,2.27,.58,rz=4)
    p.body.box(B,1.32,14.13,-4.12,1.21,1.33,.41,rz=4)
    p.skirt.box(L,0,9.65,-4.16,2.54,6.43,.84,rz=-4)
    p.skirt.box(H,-3.33,12.58,-4.04,1.31,4.53,.67)
    dial(p.skirt,-3.33,10.27,-4.58)
    p.pack.box(H,1.2,17,5.63,9.61,11.14,5.76)
    for y in [13,20]:p.pack.box(B,1.24,y,5.63,9.99,1.67,6.11)
    for j in range(3):
        x=1.04+j*2.87
        y=22.21+j%2
        p.pack.box(L,x,y,6.09,2.39,11.81,2.6,rz=-11*j)
        p.pack.box(B,x+j*1.04,y+5.77,6,1.14,.51,1.22,rz=-11*j)
        p.pack.box(M,x+j*.47,y+2.57,6.09,2.86,.82,3,rz=-11*j)
    a=p.grip[1]
    a.box(H,X,Y,-1,1.82,1.81,11.98)
    for j,(z,w) in enumerate([(5,2.55),(-2,2.43),(-3.26,3),(-5,3.36),(-7,3.79)]):
        a.box(M if j%2 else G,X,Y,z,w,w,1.32,rz=13)
    a.box('glass',X,Y,-7.73,2.78,2.78,.54)
    # The map's coastline is a hand-drawn 16 by 20 tile on rolled paper.
    def map_pixel(x,y):
        t=(x+y*3)%8
        if x in (0,15) or y in (0,19):return H,2
        r=(x-4)**2+(y-5)**2
        if (4<=r<=11 or r<=16 and (x==4 or y==5)):return B,1
        if y>9 and (x==3 or y==12) and x<6 and y<15:return C,3
        if 17<=x+y+y//5+t//4<=21:return F,3
        return L,3 if t>1 else 2
    p.rig.texture('map',16,20,map_pixel)
    a=p.grip[-1]
    a.box(L,-X+.72,Y+2.96,-2.27,7.41,9.47,.46,north='map')
    for s in S:
        a.box(L,-X+.71,Y+2.96+4.43*s,-2.24,7.91,1.01,1.43,rx=23)
        a.box(H,-X+4.64,Y+2.96+4.43*s,-2.24,.16,.61,.64)
    m=Motion(p,hold(8,23,23,out=22,turn=59),
             hold(19,43,17,reach=-8,out=24,roll=-9),look=(-3,12,4),torso=(-4,7,-2),
             phase=.42,greet='nod',free=0,step=23)
    a=m.work(6.11)
    m.arms(a,1,{.14:hold(16,61,1,out=21,turn=31),
        .31:hold(74,69,4,reach=27,out=4,turn=12),.57:hold(73,68,4,reach=26,out=4,turn=-7),
        .73:hold(51,48,-14,out=17,turn=14),.89:hold(7,44,16,turn=61)})
    m.arms(a,-1,{.16:hold(28,61,17,reach=6,out=21),.34:hold(11,33,24,out=23),
                 .59:hold(9,33,25,out=16),.8:hold(36,48,13,reach=8,out=26)})
    m.turn(a,'head',{.1:(-11,16,7),.31:(4,7,-4),.57:(4,-5,-6),.82:(-9,16,-5)})
    m.turn(a,'body',{.21:(-1,-6,-4),.34:(3,16,1),.55:(4,-31,5),.8:(-4,2,-4)})
    m.soften(a)
    return p


def alchemist(v=0):
    p=tides(2,v,brow=-12,smile=1,age=True,eye='mulberry')
    h=p.head
    p.robe(A,F,2.13)
    sleeves(p,A,F,10.71)
    p.cuffs(F,G)
    p.cloak(A,'gem',18)
    for j in range(4):
        brim(h,'gem' if j>0 else 'mist',30.74+j*1.41,7.16-.96*j,1.96,rx=5,rz=-6)
    dome=h.joint('lit_bell',0,30,0)
    for j in range(12):
        dome.box('wisp',0,29.89,-6.66,3.73,.69,.69,ry=j*30,pivot=(0,30,0))
        dome.box('mist',0,32.61,-5.05,.62,6.64,.61,rx=35,ry=j*30,pivot=(0,32.61,0))
    for s in S:
        for j in range(3):
            x=s*(6.29+j*.44)
            z=j*2.3-.31
            a=h.joint('lit_tendril'+str(s+1)+str(j),x,30,z)
            for k in range(4+j):
                a.box('wisp' if k%3==0 else 'gem',x+s*(k*.69),29.79-k*1.83,z+k*.55,
                      .76,2.51,.89,rx=-13,rz=s*(11+21*(-1)**k))
            p.motion.append((a.name,(-6,9+s,13*s),j*.13+.1))
        x=s*3.87
        a=h.joint('twist'+str(s+1),x,26.74,-2.76)
        for j in range(5):
            a.box(D,x+.36*(-1)**j,26.28-j*1.49,-3.26-j*.52,2.42,2.07,2.44,rz=38*(-1)**j)
        a.box(G,x,19.21,-5.56,2.24,.91,2.49)
        a.box(D,x,18,-5.71,2.07,1.91,2.13,rz=7)
        p.motion.append((a.name,(6,4,4),.11*s))
        p.body.box(G,s*2,19.31,-3.16,1.93,8.32,.97,rz=-s*31)
        p.body.box(F,s*2.81,19.12,-3.51,1.22,8.51,.64,rz=-s*32)
        p.skirt.box('mist',s*2.71,4.34,-4.21,5.16,.81,.61,rz=31*s)
        star(p.skirt,s*4.41,6.24,-4.18,R,1.03)
    p.body.box(L,0,13.94,0,9.27,2.07,6.82)
    knot(p.body,-2.02,14.11,-4.39,G,1.01)
    p.skirt.box('ochre',-.34,10.1,-4.06,3.06,6.67,1.27)
    star(p.skirt,-.31,9.79,-4.88,F,1.24)
    a=p.skirt
    basket(a,4.27,11.14,-3.43,5.41)
    for j in range(5):
        x=2.18+j*1.06
        a.box('moss' if j%2 else 'jade',x,15.11+j%2,-4.26,.79,5.61+j%2,.78,rz=28-j*14)
    a.box('glass',3.96,14.31,-5.82,2.16,3.47,1.79,rz=-15)
    a.box('gem',4.64,16.64,-5.82,1.16,2.47,1.39,rz=-15)
    a.box(H,5.02,17.67,-5.82,1.37,.81,1.41,rz=-15)
    x=-X
    a=p.grip[-1].joint('lit_bottle',x,Y,-1)
    for y,w,mat in [(2,4.81,'jade'),(3.08,6.31,Q),(4.1,5.97,'jade'),(5.12,4.82,Q),
                    (6.1,2.91,Q),(7.14,1.71,'wisp'),(8,2.63,'wisp')]:
        barrel(a,x,Y+y,-1,mat,w,1.12)
    a.box(H,x,Y+8.81,-1,1.61,.79,1.61)
    for j in [-1,0,1]:
        u=x-2.08+j*.87
        a.path(Q,[(u,Y+4.38,-3.08+j*.21),(u-1.06,Y+1,-3.23),(u,Y-.34+j*.71,-3.26),
                  (u-1.42,Y-2.11+j*.27,-3.23)],.39)
    m=Motion(p,hold(5,24,1,out=21),hold(25,82,-3,out=29,reach=-5),phase=.09,step=15,
             look=(1,11,6),torso=(-8,-4,-2),pace=1.24,free=1)
    a=m.work(5.27)
    m.arms(a,-1,{.17:hold(47,77,-2,out=27),.3:hold(33,61,-8,out=24,roll=-29),
                 .48:hold(42,82,4,out=23,roll=28),.61:hold(29,53,-3,out=21,roll=-26),
                 .76:hold(32,72,1,out=19,roll=4)})
    m.arms(a,1,{.27:hold(17,32,-3,out=22),.58:hold(29,57,9,reach=46),.81:hold(51,59,0,reach=35)})
    m.turn(a,'head',{.21:(10,31,-6),.34:(-5,26,1),.53:(4,32,8),.78:(-3,14,-5)})
    m.soften(a)
    return p


PEOPLE=(pearl_jeweler,cartographer,alchemist)


def write(g):
    for actor in PEOPLE:
        for v in range(3):
            actor(v).rig.write(g)
