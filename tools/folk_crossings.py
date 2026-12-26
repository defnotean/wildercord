"""Sixteen working people met between inns. Each tool starts in the
grip's coordinate frame. UUID dyes only vary cloth, skin, hair and irises.
"""
from math import cos,sin,radians
from folk_art import Person,HAND as X,S,SWATCH,SKINS,purse,brim,roll,star
from folk_motion import Motion,hold,say
from folk_palette import weave
from folk_inns import (apron,sleeved,bun,beard,barrel,earring,lantern,shawl,
                       conical,goggles,scroll,glasses,basket,Y,H,B,M,G,I,L,C,W)
from folk_blossoms import flower

A,F,K,E='coat','facing','locks','iris'
V='indigo'
T='straw'
D='iron'
Q='silver'
R='chestnut'
O='ochre'


def tones(first,*more):
    return tuple(SWATCH[x] for x in ([first]+[z for z in more if z!=first])[:4])


def worker(name,shade,mane,cloth,cuff,*,width=1,brow=0,smile=1,years=False,face=0):
    # Tone zero matches the design at the workbench.
    skin=[shade]+[t for t in (7,0,1,5) if t!=shade]
    sw={
        'skin':(0,tuple(SKINS[i] for i in skin[:4])),
        K:(2,tones(mane,'raven','grey','chestnut','copper') if not years else
              tones(mane,'grey','silver','coal','blond')),
        A:(4,tones(cloth,'sea','indigo','mulberry','moss')),
        F:(6,tones(cuff,'paper','blue','carmine','sage')),
        E:(8,tones('chestnut','sea','blue','jade')),
    }
    p=Person('road_'+name,shade,K,A,F,B,eye=E,width=width,age=years,face=face,brow=brow,smile=smile,
             dyes={k:v[0] for k,(_,v) in sw.items()})
    p.swatches=sw
    return p


def kerchief(p,cloth):
    h=p.head
    h.box(cloth,0,31.76,.36,10,2.98,10.17,rx=7)
    h.box(cloth,-.48,33.22,1,9.21,1.93,8.48,rx=16,rz=6)
    h.box(cloth,-1.76,31.22,4.96,5.89,3.09,3.64,rz=-12)
    h.box(L,-3.11,30.4,4.79,2.57,2.52,3.76,rz=17)
    h.box(cloth,-5.27,28.25,6.38,2.75,6.28,1.43,rx=21,rz=-24)
    for j in range(6):
        h.box(L,j*1.44-3.72,31.34+j*.08,-4.72,.79,.42,.29,rz=30)


def braid(p,s):
    a=p.hair
    for j in range(7):
        a.box(K,s*(4.66+sin(j*.47)),29.86-j*1.56,1.41-j*.68,2.3,2.74,2.5,rz=s*(16 if j%2==0 else -19))
    a.box(G,4.8*s,21.76,-2.28,2.77,1.04,2.92)
    a.box(K,4.59*s,19.56,-2.79,2.49,3.22,2.73,rz=10*s)


def wheat(h,x,y,z):
    for j in range(-2,3):
        h.box(T,x+j*.23,y+2,z,.34,10.4,.37,rz=-j*8)
        high=y+8-abs(j)*1.2
        for k in range(3):
            h.box(T if k!=1 else G,x+j*1.04,high+k*.91,z-.29*(j%2),.9,1.52,1,rz=-j*8+18*(-1)**k)
    h.box(B,x,y+2.52,z,2.94,1.23,1.99,rz=-10)


def miller():
    p=worker('miller',0,'grey','chestnut','paper',years=True,width=1.19,brow=9,face=2)
    h=p.head
    beard(p,curled=True)
    for s in S:
        for j in range(3):
            h.box(K,s*(4.42+.38*j),30.36-j*.77,1.67,2.41,3.13,5.71,rx=23,rz=17*s)
    brim(h,B,31.8,6.36,.94,rx=-4,rz=11)
    h.box(A,.15,33.64,.42,12.32,3.41,10.63,rz=11)
    h.box(A,.15,35.03,.42,10.58,1.96,8.93,rz=11)
    h.box(O,4.62,33.2,-3.03,.71,5.04,1.04,rz=-39)
    h.box(T,6.25,35.19,-3.04,1.26,3.18,1.61,rz=-38)
    sleeved(p,F)
    apron(p,F,B,11.78,5.71)
    for i in range(7):
        p.skirt.box(W,-3.2+i,6.41+cos(i*2.19)*.35,-4.14,.82,.58,.19)
    for j in range(4):
        p.body.box(O,-1.4+j*.55,16+j*.88,-4.61,1.12,.73,.45,rz=17)
    wheat(p.grip[1],X,Y,-1.15)
    a=p.grip[-1]
    a.box(H,-X,Y,-2.64,1.3,1.15,5.44)
    barrel(a,-X,Y,-7.14,'brass',5.3,2.67)
    barrel(a,-X,Y+1.44,-7.14,W,4.89,.8)
    barrel(a,-X,Y+2.02,-7.14,W,3.55,.52)
    m=Motion(p,hold(6,62,-11,out=26,roll=-15),hold(16,35,0,out=18),torso=(-6,-8,3),
             look=(3,8,1),greet='nod',step=17,pace=1.26,phase=.37)
    a=m.work(4.38)
    m.turn(a,'head',{.13:(-12,24,3),.41:(7,28,6),.52:(5,24,6),.74:(-13,10,2),.91:(-7,-17,5)})
    m.arms(a,-1,{.17:hold(16,55,0,out=21),.4:hold(47,85,1,out=14),.52:hold(42,88,2,roll=14),
                 .57:hold(53,78,-3,roll=-8),.62:hold(39,88,2,roll=6),.79:hold(18,42,out=17)})
    m.turn(a,'body',{.2:(-6,-2,4),.39:(3,13,-3),.68:(-5,8,-1)})
    m.soften(a)
    return p


def netweaver():
    p=worker('netweaver',7,'raven','blue','sage',width=.95,brow=-8,face=1)
    kerchief(p,A)
    braid(p,-1)
    earring(p.head,1)
    sleeved(p,F)
    p.robe(A,L,3)
    p.scarf(F,L)
    for j in range(7):
        p.skirt.box('mist',-4.5+j*1.47,4.1+sin(j*1.7)*.49,-3.86,1.24,.48,.64,rz=22*(1 if j%2 else -1))
    purse(p.body,4.16,12.13,-3.04,3.52,H)
    a=p.grip[1]
    # Rolled fishing net with hanging diamonds and two cork floats.
    a.box('straw',X,Y,-1.4,2.43,4.28,.94)
    net=a.joint('cast_net',X,Y-1,-1.45)
    for j in range(5):
        net.box(L,X-3.7+j*1.8,Y-3.5,-1.77,.26,5.98,.29,rz=24)
        net.box(L,X-3.7+j*1.8,Y-3.5,-1.92,.26,5.98,.29,rz=-24)
    for s in S:
        net.box(L,X+2.77*s,Y-1.48,-1.6,6.18,.53,.45,rz=-23*s)
        net.box(C,X+4.67*s,Y-5.19,-1.77,1.29,2.61,1.33,rz=s*9)
        net.box(W,X+4.67*s,Y-4.82,-1.78,1.41,.95,1.39,rz=s*9)
    a=p.grip[-1]
    a.box(H,-X,Y,-.75,.78,7.6,.72)
    a.box(L,-X,Y+2.5,-.7,1.22,1.84,1.36)
    a.box(T,-X,Y+4.05,-.7,.52,1.7,.55)
    m=Motion(p,hold(17,54,-7,out=18),hold(1,58,12,roll=-18),torso=(-3,-11,-3),
             look=(5,8,3),free=-1,greet='nod',step=22,pace=1.06)
    a=m.work(5.49)
    m.turn(a,'head',{.16:(-12,-15,-4),.41:(-17,-6,-2),.6:(-14,-8,-5),.76:(-1,12,3),.89:(-6,-11,-3)})
    m.arms(a,1,{.11:hold(4,82,-10,out=11),.41:hold(2,91,4,out=10),.54:hold(4,91,2,out=12),
                .66:hold(6,80,9,out=24),.72:hold(27,76,7,out=27),.86:hold(9,58,-4,out=18)})
    m.arms(a,-1,{.1:hold(6,74,6,roll=-31),.24:hold(15,92,64,out=1,swing=54,roll=-51),
                 .31:hold(7,77,99,out=0,swing=65,roll=-71),.4:hold(1,80,36,out=9,swing=40,roll=-44),
                 .54:hold(13,88,66,out=0,swing=56,roll=-69),.68:hold(19,90,27,out=33,roll=7),
                 .8:hold(13,79,-5,out=31)})
    a.rot('cast_net',{0:(0,0,0),.23:(-5,-9,16),.62:(11,3,4),.74:(-7,-4,-22),1:(0,0,0)})
    m.soften(a)
    return p


def boatwright():
    p=worker('boatwright',5,'copper','chestnut','paper',width=1.14,brow=-13,face=4)
    h=p.head
    h.box(B,0,32.12,.38,10.38,3.75,10.83)
    h.box('wood',0,34.31,.38,9.22,1.68,9.48)
    h.box(F,0,31.14,-4.07,10.21,2.57,3.17,rz=-6)
    for s in S:
        h.box(B,4.83*s,29.76,.51,1.5,6.35,5.24,rz=-5*s)
        h.box(L,5.31*s,27.4,.51,.87,2.32,4.18)
    beard(p,short=True)
    sleeved(p,F)
    apron(p,A,B,10.75,6.62)
    for j in range(4):
        p.skirt.box(C,-4+j*2.48,9.8,-4.22,1.94,6.16,.45)
        p.skirt.box(M,-.36,7.36+j*1.67,-4.49,9.75,.48,.31)
    purse(p.body,-4.92,12.68,-2.12,3.32,H)
    a=p.grip[1]
    a.box(H,X,Y,-.33,1.09,21.24,1.39)
    a.box('wood',X,Y+13.78,-.3,4.86,9.24,1.37)
    a.box(H,X,Y+18.49,-.3,3.59,1.18,1.33)
    for s in S:
        for k in [12,14.1]:
            a.box(F,X+1.15*s,Y+k,-1.11,2.65,.65,.2,rz=23*s)
    for j in range(4):
        a.box(B,X,Y+j*.54+1.3,-.27,1.53,.36,1.72)
    a=p.grip[-1]
    a.box(B,-X,Y,0,1.03,9.83,1.18)
    a.box(M,-X,Y+4.36,0,2.25,2.18,4.63)
    a.box(G,-X,Y+4.35,-2.22,2.33,2.31,1.1)
    m=Motion(p,hold(3,22,1,out=11,roll=-4),hold(12,51,11,out=18),torso=(-4,12,0),look=(2,-4,0),
             step=21,phase=.51,pace=1.21)
    a=m.work(3.86)
    m.arms(a,1,{.15:hold(11,28,3,out=16,roll=-6),.62:hold(16,18,-2,out=12),.85:hold(3,28,-6,out=9)})
    m.arms(a,-1,{.16:hold(29,76,11,out=21),.32:hold(8,41,84),.41:hold(31,53,17,out=16),
                 .5:hold(7,42,81),.56:hold(21,58,34),.62:hold(7,41,84),.76:hold(-4,33,22,out=17)})
    m.turn(a,'body',{.14:(2,11,-6),.32:(-17,-13,6),.4:(-5,14,-3),.52:(-18,-14,5),
                     .57:(-9,6,-2),.62:(-19,-18,4),.8:(-13,-6,1)})
    m.turn(a,'head',{.19:(-8,25,-3),.61:(-10,21,0),.84:(9,-42,3)})
    m.soften(a)
    return p


def tutor():
    p=worker('tutor',3,'silver','coal','blue',brow=-11,smile=0,face=3,width=.95,years=True)
    h=p.head
    # The heavy silver tail, pin and ribbons turn behind the leading shoulder.
    bun(p,1.4,33.65,3.42,2.17)
    a=h.joint('queue',1.6,33.2,4.04)
    for j in range(6):
        a.box(K,1.61+j*.41,33.07-2.55*j,5.6+2.08*j,4.18-j*.31,4.82,3.39,rx=-37,rz=j*2)
        a.box(K,-.68+j*.23,33.14-2.42*j,5.58+j*2.17,1.53,3.87,4.78,rx=43)
    p.motion.append(('queue',(8,14,4),.54))
    h.box(G,1.12,33.71,2.99,9.78,.75,.8,rz=9)
    h.box(G,0,30.36,-4.6,8.64,.57,.5,rz=-5)
    earring(h,-1)
    p.robe(A,M,3.14)
    p.cuffs(A,G)
    p.locks(1)
    for j in range(9):
        p.trim.box(F,3.91-.91*j,22.1-1.08*j,-3.04-j*.13,3.57,2.11,1.14,rz=-42)
    star(p.trim,-1.8,15.07,-5.14,'jade',.92)
    a=p.grip[1]
    for i in range(7):
        a.box(B,X,Y+2.48-i*.81,-.38,1.21,.88,1.29)
        a.box(F,X,Y+2.48-i*.81,-.38,1.26,.24,1.36,rz=10)
    a.box(G,X,Y+3.33,-.31,5.74,.71,1.91)
    a.box(G,X,Y+4.12,-.34,2,1.35,1.32)
    a.box(D,X,Y+13.95,-.34,1.73,19.41,.64)
    a.box(Q,X+.43,Y+13.97,-.62,.66,19.38,.21)
    a.box(W,X+.8,Y+13.97,-.47,.18,19.55,.69)
    a.box(Q,X+.33,Y+24.06,-.41,.86,1.8,.63,rz=-16)
    a.box(G,X,Y-2.84,0,1.8,1.21,1.55)
    a=p.grip[-1]
    a.box(I,-X,Y+7,-.29,1.94,22.49,1.84)
    for j in (-4,4,18):a.box(G,-X,Y+j,-.31,2.22,.93,2)
    m=Motion(p,hold(6,52,113,out=18,roll=-24),hold(-10,33,-26,out=13),torso=(0,-26,-4),
             look=(2,23,5),step=19,greet='nod',pace=1.25,breath=5.92)
    a=m.work(6.17)
    m.arms(a,1,{.16:hold(-17,61,37,out=24,roll=-34),.3:hold(31,55,15,out=28,roll=3),
                .46:hold(74,56,41,out=39,roll=-61),.55:hold(74,56,41,out=39,roll=-60),
                .584:hold(84,12,81,out=9,roll=-24),.64:hold(43,11,129,out=13,roll=8),
                .81:hold(31,38,117,out=26,roll=-42)})
    m.arms(a,-1,{.21:hold(2,14,-34,out=23),.53:hold(-25,13,-53,out=14),.61:hold(-38,17,-63,out=19),
                 .85:hold(-9,22,-31,out=12)})
    m.turn(a,'body',{.27:(-4,15,1),.5:(7,33,-5),.55:(4,28,-6),.59:(-14,-46,7),.69:(-17,-51,3),.81:(-5,-39,4)})
    m.turn(a,'head',{.27:(8,-15,1),.52:(-5,-21,8),.6:(3,42,-3),.79:(-4,36,0)})
    m.soften(a)
    return p


def delver():
    p=worker('delver',6,'coal','moss','chestnut',width=1.13,brow=-5,smile=-1,face=2)
    h=p.head
    beard(p,short=True)
    brim(h,B,30.92,6,.72,rx=3)
    brim(h,A,32.6,5.4,3.13)
    h.box(B,0,34.4,.3,8.41,1.44,7.88)
    h.box(H,.04,32.38,-4.81,9.82,1.34,.81)
    for z,w,mat in [(-5.53,3.51,D),(-6.07,2.84,M),(-6.54,2.13,'lantern')]:
        h.box(mat,0,32.16,z,w,w,.86)
    for j in range(4):
        p.face.box('coal',2.27+j*.29,26.31+j*.23,-4.4,.57,.37,.22)
    p.scarf('mulberry',B)
    sleeved(p,A)
    p.cuffs(B,M,B)
    p.stash()
    for s in S:
        roll(p.body,s*3.4,12.38,-3.68,3.82,.94,'hide',B)
        p.legs[s].box(A,s*2.06,6.31,-2.17,3.67,2.81,.99)
    a=p.grip[1]
    a.box(H,X,Y-.19,0,1.44,17,1.5)
    a.box(D,X,Y+5.53,0,2.46,3.31,4.53)
    for s in S:
        a.box(D,X,Y+5.69,3.49*s,1.93,1.72,4.51,rx=s*7)
        a.box(Q,X,Y+4.69,6.18*s,1.21,1.2,2.51,rx=s*32)
        a.box(Q,X,Y+3.54,7.46*s,.77,.72,2.26,rx=s*51)
    a=p.grip[-1]
    a.box('iron',-X,Y,-1.61,2.58,3.57,2,rx=28,rz=6)
    a.box(M,-X,Y+.87,-2.54,1.84,2.25,.58,rz=-16)
    m=Motion(p,hold(1,31,32,out=21),hold(0,34,18,out=12),torso=(-9,11,2),look=(-3,-11,4),
             step=17,greet='wave',pace=1.12)
    a=m.work(4.74)
    m.turn(a,'head',{.16:(-14,19,-6),.3:(-14,26,4),.54:(8,-11,6),.75:(14,-40,1),.92:(3,27,3)})
    m.arms(a,-1,{.1:hold(4,83,32,out=17),.27:hold(3,92,4,out=17,roll=32),
                 .49:hold(21,95,1,out=26),.62:hold(32,106,23,out=16,swing=41),
                 .7:hold(31,103,63,out=23,swing=46),.78:hold(14,95,57,out=31,swing=4)})
    m.arms(a,1,{.12:hold(-7,24,16,out=14),.36:hold(5,58,62,out=28),.78:hold(4,29,17,out=16)})
    m.soften(a)
    return p


def factor():
    p=worker('factor',1,'copper','mulberry','ochre',face=2,smile=1,brow=-9)
    h=p.head
    braid(p,1)
    earring(h,-1)
    brim(h,A,31.68,8.56,.91,rx=4,rz=-11)
    brim(h,G,31.61,8.82,.47,rx=4,rz=-11)
    h.box(A,-.41,33.9,0,9.65,4.01,10.02,rz=5)
    h.box(C,-.53,35.68,0,8.73,1.86,9.59,rz=-8)
    h.box(F,0,33.31,-5.14,9.19,1.64,.66,rz=5)
    star(h,-3.53,33.61,-5.56)
    p.robe(A,G,4)
    p.cuffs(A,F)
    p.scarf(F,G)
    shawl(p,A,G,True)
    for s in S:
        purse(p.body,4.24*s,11.51,-3.09,4.46,A if s<0 else H)
    for j in range(6):
        p.skirt.box(F,-4.8+j*1.66,5.87,-3.87,.98,1.65,.26,rz=37)
    # Two independently suspended dishes.
    a=p.grip[1]
    a.box(B,X,Y+1,-.7,.91,8.69,1)
    a.box(M,X,Y+5.34,-.63,10.15,.8,.77)
    a.box(G,X,Y+5.49,-.63,1.61,1.64,1.61,rz=45)
    for s in S:
        x=X+s*4.53
        a.box(G,x,Y+5.15,-.67,1.17,1.38,1.13)
        b=a.joint('pan_'+str(s+2),x,Y+5,-.64)
        for j in S:b.box(M,x+j*.91,Y+1.87,-.64,.21,6.85,.22,rz=16*j)
        barrel(b,x,Y-1.31,-.64,G,4.33,.6)
        barrel(b,x,Y-1.8,-.64,M,3.26,.58)
        p.motion.append(('pan_'+str(s+2),(5,3,6*s),.65))
    a=p.grip[-1]
    barrel(a,-X,Y-.2,-1.54,H,4.11,4.21,11)
    barrel(a,-X,Y+2.31,-1.62,T,4.69,.68)
    for j in range(6):a.box(G,-X+cos(j*1.12),Y+2.91+.13*j,-1.6+sin(j*1.12),1.52,.7,1.61,ry=42*j)
    m=Motion(p,hold(18,58,1,out=31),hold(6,43,0,out=19),torso=(1,7,6),look=(4,-11,0),
             greet='nod',step=19,pace=1.13)
    a=m.work(5.13)
    m.arms(a,1,{.24:hold(36,69,1,out=26,roll=12),.38:hold(28,72,2,out=26,roll=-13),
                .52:hold(27,73,0,out=26,roll=4),.71:hold(25,85,0,out=28,roll=2)})
    m.arms(a,-1,{.21:hold(7,58,4),.43:hold(18,62,7),.66:hold(37,66,0),.82:hold(27,55,0,roll=10)})
    m.turn(a,'head',{.15:(-12,-32,7),.33:(3,-39,-2),.57:(2,-16,0),.72:(-7,28,8),.91:(5,23,2)})
    for s in S:
        a.rot('pan_'+str(s+2),{0:(0,0,0),.24:(6,0,-17),.38:(-6,0,16),.52:(4,0,-6),.71:(2,0,-1),1:(0,0,0)})
    m.soften(a)
    return p


def runesmith():
    p=worker('runesmith',2,'coal','blue','sage',width=1.08,brow=-9,smile=0,face=2)
    h=p.head
    beard(p,short=True)
    bun(p,-1.66,33,4.71,3.4,True)
    glasses(p)
    p.stash()
    apron(p,'hide',B,9.21,5.68)
    p.cloak(A,'mist',18)
    for j in range(8):
        p.trim.box(A,-3.2,21.72-j*2.3,-4.13,3.51,2.41,1.22,rz=4)
        p.trim.box('mist',-3.2,21.72-j*2.3,-4.82,1.33,.49,.37,rz=45*(-1)**j)
    for s in S:
        purse(p.body,3.91*s,12.4,-3.27,3.23,B)
    # A bracer of nested plates, illuminated sigil on the opposite palm.
    p.arms[-1].box('iron',-X,21.28,0,5.11,4,5.39)
    for j in range(4):
        p.fore[-1].box(D if j%2 else Q,-X,16.74-j*1.45,-.1,4.73-.14*j,1.86,4.79,rz=7)
    star(p.fore[-1],-X,15.62,-2.71,'wisp')
    a=p.grip[-1]
    a.box(D,-X,Y,-.81,3.81,2.82,3.86)
    a.box(I,-X,Y,-1.1,.99,10.6,1)
    a.box(Q,-X,Y+4.67,-1.1,2.64,2.79,6.11)
    a.box(D,-X,Y+4.67,-.4,2.91,3.06,2.91)
    p.cuffs(B,M)
    a=p.grip[1]
    b=a.joint('lit_glyph',X,Y+6,-2.4)
    b.box('wisp',X,Y+5.8,-2.48,.53,7.07,.59)
    for s in S:
        for j in S:b.box('wisp',X+s*1.34,Y+6.53+j*1.3,-2.52,.46,3.97,.51,rz=45*s*j)
        b.box('wisp',X+3.71*s,Y+4.73-.81*s,-2,.93,1.03,.96,rz=45)
    m=Motion(p,hold(9,73,0,out=27),hold(-9,42,6,out=19),torso=(0,3,-1),look=(3,-14,-3),
             greet='nod',step=20,pace=1.06)
    a=m.work(5.63)
    m.arms(a,1,{.22:hold(27,83,-4,out=19),.45:hold(17,77,1,out=22),.58:hold(21,63,0,out=16),
                .65:hold(18,67,5,out=16),.86:hold(21,85,1,out=26)})
    m.arms(a,-1,{.19:hold(17,54,32,out=17),.4:hold(41,87,5,out=7),
                 .54:hold(4,79,79,out=1,swing=50),.63:hold(28,88,5,out=28),.8:hold(-2,47,14,out=28)})
    m.turn(a,'head',{.26:(8,-17,7),.47:(-9,2,-4),.61:(-4,-14,8),.88:(13,-33,2)})
    a.rot('lit_glyph',{0:(0,0,0),.28:(0,83,3),.54:(0,171,1),.65:(0,315,2),1:(0,360,0)})
    a.move('lit_glyph',{0:(0,0,0),.43:(0,1,0),.54:(0,-1,0),.71:(0,6,0),1:(0,0,0)})
    m.soften(a)
    return p


def letter(a,x,y,z,seal=C):
    a.box(L,x,y,z,5.08,3.77,.58)
    for s in S:a.box(W,x+1.07*s,y+.86,z-.24,3.12,.42,.22,rz=33*s)
    a.box(seal,x,y,z-.44,1.22,1.22,.33,rz=-24)
    a.box(G,x,y,z-.61,.33,.57,.26)


def courier():
    p=worker('courier',1,'raven','ochre','sea',width=.92,face=4,brow=-3)
    h=p.head
    a=h.joint('tail',1,33,3.93)
    for j in range(5):
        a.box(K,1.05+j*.94,34.01-j**1.47,5.47+j*2.41,3.44-j*.31,3.64,5.26,rx=12+j*9,ry=24)
    a.box(C,1.43,34.03,6.97,4.24,4.13,1.58,rx=10,rz=13)
    p.motion.append(('tail',(15,-21,9),.56))
    p.locks(-1)
    earring(h,1)
    p.cloak(F,'sage',15)
    p.scarf(F,L)
    p.cuffs(L,B)
    for s in S:
        h.box(G,s*3.81,31.02,-4.34,1.42,.46,.83,rz=-29*s)
        p.legs[s].box(L,1.94*s,6.78,-.77,4.1,2.68,4.21,rz=-9*s)
    for i in range(9):
        p.trim.box(B,3.64-i*1.1,22.89-1.14*i,-3.13,1.64,2.4,.76,rz=-37)
    purse(p.skirt,-5.61,10.44,-2.24,6.46,H)
    letter(p.body,-5.79,14.04,-2.61)
    letter(p.grip[1],X,Y+1.26,-1.87)
    b=p.grip[-1]
    roll(b,-X,Y,-2.09,4.36,.91,C,L)
    m=Motion(p,hold(17,68,-11,out=19,roll=-11),hold(-11,44,4,out=18),torso=(-5,8,2),
             look=(3,-10,3),greet='wave',free=-1,pace=.78,step=33,phase=.17)
    a=m.work(4.31)
    m.arms(a,1,{.18:hold(24,78,-9,out=12,roll=7),.32:hold(14,83,-19,out=16),
                .44:hold(55,46,-4,out=31,roll=-23),.58:hold(73,27,1,out=34,roll=16),
                .76:hold(49,44,-19,out=27,roll=-8),.85:hold(19,61,7,out=23)})
    m.arms(a,-1,{.22:hold(6,28,6,out=21),.48:hold(-19,22,4,out=27),.77:hold(7,39,9,out=17)})
    m.turn(a,'head',{.16:(-11,-17,-4),.28:(-6,-8,0),.43:(4,21,-8),.57:(6,14,11),.84:(2,8,-1)})
    m.turn(a,'body',{.18:(-5,13,-1),.46:(4,-14,-5),.64:(1,-24,4),.82:(-4,9,0)})
    say(a)
    m.soften(a)
    return p


def papermaker():
    p=worker('papermaker',3,'silver','sage','paper',face=3,brow=8,years=True,smile=0)
    bun(p,1.13,33.42,3.05,2.56)
    p.head.box(G,1.52,33.19,2.08,13.32,.52,.59,rz=17)
    beard(p)
    for s in S:
        p.head.box(K,s*1.19,21.49,-4.04,2.02,6.74,2.5,rz=-7*s,rx=-8)
    p.robe(A,F,3)
    p.cuffs(F,A)
    shawl(p,F,A,True)
    for s in S:
        for j in range(4):
            p.fore[s].box(F,s*(X+.22),14.22+j*.87,.04,5.36-j*.27,1.3,5.63-j*.33,rz=s*8)
    # Thin deckle and a reed brush.
    a=p.grip[1]
    a.box('white',X+1,Y+.9,-2,6.42,10.7,.32)
    for s in S:
        a.box('wood',X+1+3.52*s,Y+.9,-2,1.06,12.83,.98)
        a.box(H,X+1,Y+.9+s*5.68,-2,8.82,.98,1.29)
        for j in range(4):
            a.box(L,X+1+s*.53*(1+j),Y+1+2.23*j-3.61,-2.26,.31,1.87,.21,rz=-41*s)
    a=p.grip[-1]
    a.box(H,-X,Y,-.32,.63,9.54,.64)
    a.box(M,-X,Y+4.67,-.32,1.24,1.56,.92)
    a.box(L,-X,Y+6.32,-.32,1.88,2.02,.81)
    m=Motion(p,hold(12,64,4,out=16),hold(2,44,8,out=17),look=(-4,-13,2),torso=(-7,9,0),greet='bow',
             pace=1.21,step=17,phase=.27)
    a=m.work(6.34)
    m.arms(a,1,{.21:hold(3,66,51,out=18),.47:hold(11,78,72,out=9),.56:hold(26,63,65,out=3),
                .71:hold(47,76,9,out=18),.85:hold(46,64,7,out=22,roll=12)})
    m.arms(a,-1,{.12:hold(19,66,29),.32:hold(31,66,99,out=1,swing=46),.39:hold(3,57,125,swing=42),
                 .46:hold(23,61,104,out=1,swing=48),.57:hold(4,58,127,swing=31),.81:hold(4,44,46,out=19)})
    m.turn(a,'head',{.13:(-14,-4,2),.32:(-11,-4,-4),.49:(-18,-8,4),.73:(13,-19,1),.84:(8,-24,-6)})
    m.turn(a,'body',{.18:(-11,-8,3),.55:(-14,4,6),.74:(7,13,-1)})
    m.soften(a)
    return p


def beekeeper():
    p=worker('beekeeper',7,'coal','ochre','ink',face=1,brow=5,width=.95)
    h=p.head
    bun(p,-1.31,30.36,3.91,3.05,True)
    earring(h,-1)
    brim(h,G,30.72,7.82,.53,rx=4)
    for j in range(4):
        brim(h,A,31.53+j*1.4,7.62-j*1.49,1.62,rx=3)
        brim(h,T,31.65+j*1.48,7.62-j*1.49,.47,rx=3)
    # The back of the bee veil, open over the face.
    for s in S:
        h.box(G,s*6.92,22.77,1.34,.74,.76,8.71,rz=s*9)
        for j in range(5):
            h.box(L,s*6.92,26.34,j*1.78-2.36,.25,7.67,.22,rx=14*(-1)**j)
            h.box(W,s*6.92,26.34,j*1.78-2.36,.23,7.67,.21,rx=-14*(-1)**j)
        p.arms[s].box(A,s*X,21.83,.21,4.95,2.41,6.25,rz=s*13)
        p.arms[s].box(G,s*X,20.65,.21,5.23,.8,6.34,rz=s*13)
    p.robe(F,T,5.1)
    apron(p,A,B,7.43,5.66)
    p.cuffs(I,B,B)
    for j in range(2):
        for i in range(3):
            p.skirt.hoop(T,-2.12+1.72*i+.64*j,7.38+j*1.65,-4.15,.97,.28,.24,6)
    a=p.grip[1]
    a.box(B,X,Y,-1,1.2,.79,4)
    barrel(a,X,Y-1.5,-4.28,'copper',4.52,5.69)
    barrel(a,X,Y-4.37,-4.28,H,4.75,.85)
    barrel(a,X,Y+1.45,-4.28,M,4.83,.87)
    barrel(a,X,Y+2.37,-4.28,M,3.36,1.13)
    a.box(H,X,Y+3.37,-4.92,1.6,2.66,1.51,rx=-27)
    a=p.grip[-1]
    a.box(H,-X,Y,-1.3,.72,5,.88)
    a.hoop(O,-X,Y+4.52,-1.5,2.06,1.24,1.21,6)
    a.box(G,-X,Y+4.36,-1.6,2.72,2.88,.91)
    m=Motion(p,hold(13,46,3,out=23),hold(-3,39,-11,out=14),torso=(-4,8,4),look=(2,-3,-2),
             greet='bow',phase=.61,pace=1.12)
    a=m.work(4.47)
    m.turn(a,'head',{.21:(-7,-18,6),.38:(-14,12,-11),.72:(7,14,6),.86:(4,40,-4)})
    m.arms(a,1,{.16:hold(24,41,13,out=21),.37:hold(7,43,47,out=11,swing=17),
                .51:hold(13,36,37,out=8,swing=32),.83:hold(9,42,7,out=29)})
    m.arms(a,-1,{.26:hold(14,43,15,out=9),.42:hold(1,48,44,out=9),
                 .71:hold(47,62,6,out=23,roll=6),.84:hold(32,68,8,out=22,roll=32)})
    m.soften(a)
    return p


def shepherd():
    p=worker('shepherd',1,'chestnut','straw','blue',width=1.11,face=4,brow=9,years=False)
    beard(p,short=True)
    h=p.head
    for j in range(-3,4):
        h.box(K,j*1.37,33.32+cos(j*.84),-1.44,1.82,3.14,5.11,rx=17,rz=j*-9+8)
    p.scarf(F,L)
    for s in S:
        for j in range(4):
            a=p.arms[s]
            a.box(W if j%2 else L,X*s,22.1-j*1.29,0,5.3+j*.27,3,7.22-j*.29,rx=s*17,rz=16*s)
            a.box(W,(X+1.34)*s,21.7-j*1.41,-2.86,3.42,2.83,2.93,rx=41,rz=-17*s)
            p.body.box(L,3.19*s,22-j*2.83,2.65,5.78,4.41,3.43,rz=-13*s)
        p.fore[s].box(B,X*s,14.81,.02,3.81,1.41,4.01)
        p.legs[s].box(L,2.04*s,6.29,0,4.19,2.52,4.13)
    purse(p.body,-4.19,13.17,-3.33)
    a=p.grip[-1]
    a.box('wood',-X,Y+2.52,0,1.33,27.95,1.36)
    a.hoop('wood',-X-2.45,Y+16.55,0,2.49,1.56,1.6,8,0,298)
    for j in range(3):
        a.box(L,-X,Y+12+j*.81,0,2.24,.94,2.26,rz=23)
    b=a.joint('chime',-X-1.17,Y+12,0)
    b.box(C,-X-1.4,Y+9.95,0,.42,4.17,.38,rz=-12)
    barrel(b,-X-1.87,Y+7.29,0,G,2.19,2.64)
    barrel(b,-X-1.87,Y+6,0,G,3.23,.65)
    p.motion.append(('chime',(17,6,21),.73))
    m=Motion(p,hold(-12,28,0,out=18),hold(21,47,8,out=22,roll=-4),torso=(-5,-3,-4),look=(6,6,6),
             step=27,free=1,greet='wave',phase=.12)
    a=m.work(4.57)
    m.arms(a,-1,{.1:hold(24,49,-4,out=19),.32:hold(1,32,19,out=27,roll=26),
                 .49:hold(22,58,11,out=21,roll=-8),.59:hold(18,41,3,out=28),.82:hold(16,53,11,out=19)})
    m.arms(a,1,{.16:hold(11,41,3,out=17),.43:hold(38,125,71,out=12,swing=36),.51:hold(37,109,71,out=16,swing=26),
                .68:hold(59,51,22,out=51),.74:hold(33,52,8,out=68),.86:hold(17,34,17,out=27)})
    m.turn(a,'head',{.16:(-5,31,3),.29:(6,38,7),.48:(8,8,-2),.74:(7,-41,0),.88:(4,-23,3)})
    say(a)
    m.soften(a)
    return p


def herbalist():
    p=worker('herbalist',6,'copper','moss','sage',face=3,brow=3,width=.93)
    braid(p,-1)
    bun(p,2.67,32,1.92,2.62,True)
    flower(p.head,3.93,30.13,-4.41,.84,W)
    earring(p.head,1)
    p.robe(A,T,2.82)
    sleeved(p,F)
    for j in range(4):
        p.trim.box(L,1.37,13.36-j*1.72,-3.81,3.08,1.94,.52,rz=6)
        p.trim.box(A,1.27,13.36-j*1.72,-4.17,1.58,.61,.25,rz=39*(-1)**j)
    for s in S:p.body.box(B,3.29*s,20.8,-1.37,1,6.83,4.25,rz=9*s)
    basket(p.pack,0,17.31,6.56,9.73)
    for i in range(7):
        x=-6.12+i*2.04
        z=6.38+1.13*sin(i)
        y=24.6+3.57*cos(1.62*i)
        p.pack.box('jade',x*.74,21.87,z,.57,y-17.11,.54,rz=-x*4.61)
        p.pack.box('moss',x+1.24,23.31,z,3.14,1.21,.7,rz=32)
        flower(p.pack,x,y,z,.85,(W,'blossom','violet',T)[i%4])
    a=p.grip[-1]
    for j in range(3):barrel(a,-X,Y+j*.95,-2.34,D,4.72+j*.82,1.63)
    barrel(a,-X,Y+2.82,-2.34,I,5.77,.46)
    barrel(a,-X,Y+3.07,-2.34,'sage',4.18,.34)
    b=p.grip[1]
    b.box('grey',X,Y+.28,-1.34,1.11,6.26,1.19)
    barrel(b,X,Y-3.08,-1.34,D,1.86,2.02)
    m=Motion(p,hold(18,68,7,out=11,roll=-13),hold(4,62,-5,out=16),torso=(-3,4,3),
             look=(4,6,-3),pace=1.13,step=19,phase=.73)
    a=m.work(4.62)
    m.arms(a,-1,{.12:hold(9,58,4,out=-1,swing=27),.66:hold(9,58,4,out=-1,swing=27),
                 .78:hold(21,84,-8,out=4,swing=19),.86:hold(19,78,2,out=7,swing=16)})
    motions={}
    for j in range(3):
        motions[.12+.19*j]=hold(39,72,6,out=-5,swing=46,roll=-22)
        motions[.2+.19*j]=hold(22,59,5,out=-4,swing=51,roll=-26)
        motions[.26+.19*j]=hold(26,62,1,out=0,swing=57,roll=4)
    motions[.73]=hold(26,57,3,out=19)
    m.arms(a,1,motions)
    m.turn(a,'body',{.22:(-7,-4,0),.39:(-9,-6,2),.59:(-8,-7,4),.74:(-4,13,-4),.86:(4,12,-4)})
    m.turn(a,'head',{.12:(-15,9,6),.51:(-17,7,-2),.76:(-3,6,7),.89:(6,-12,2)})
    m.soften(a)
    return p


def lightkeeper():
    p=worker('lightkeeper',7,'grey','indigo','blue',face=2,brow=-6,years=True,width=1.21)
    beard(p,short=True)
    conical(p,O,.7)
    p.cuffs(A,F,B)
    p.robe(A,F,5.2)
    p.scarf(F,'mist')
    for s in S:
        for j in range(3):p.trim.box(G,s*2.55,20-j*2.34,-3.68,1.04,1.04,.75,rz=41)
        for j in range(3):
            p.skirt.box(L,s*(1.21+j*1.84),6.52+.56*sin(j*2.14),-3.83,1.84,.51,.6,rz=18*s*(-1)**j)
    for j in range(3):
        p.arms[1].hoop(T,X+.42,19.4,-2.72-j*.74,4.18,.93,1.02,n=10,start=20,stop=380)
    a=lantern(p.grip[1],X,Y,-2.05,'storm_lantern','lantern',M)
    p.motion.append(('storm_lantern',(14,6,-8),.16))
    m=Motion(p,hold(6,26,2,out=19),hold(-7,27,4,out=21),torso=(-6,9,-1),look=(7,11,-6),
             step=18,greet='wave',pace=1.22)
    a=m.work(6.11)
    m.arms(a,1,{.12:hold(22,46,2,out=19),.34:hold(21,58,3,out=31),.72:hold(45,51,6,out=26),
                .83:hold(8,66,7,out=31)})
    m.arms(a,-1,{.23:hold(59,91,12,out=23,swing=28),.32:hold(76,73,9,out=19,swing=47),
                 .59:hold(75,71,17,out=21,swing=49),.71:hold(42,103,3,out=33,swing=16),.81:hold(13,41,out=21)})
    m.turn(a,'head',{.2:(9,18,3),.38:(4,26,5),.54:(6,-8,3),.68:(-3,-13,7),.79:(-13,-21,-7)})
    m.turn(a,'body',{.14:(-9,1,2),.33:(-14,19,-4),.54:(-11,-14,1),.76:(-5,-24,4)})
    a.rot('storm_lantern',{0:(0,0,0),.19:(8,4,17),.37:(-6,4,2),.73:(13,-9,-7),
                           .86:(-19,-6,5),1:(0,0,0)})
    m.soften(a)
    return p


def assayer():
    p=worker('assayer',6,'chestnut','chestnut','white',width=1.06,face=1,brow=-7)
    bun(p,-1.44,33.34,4.51,3.29,True)
    goggles(p,32.32)
    earring(p.head,1)
    sleeved(p,F)
    p.cuffs(B,M)
    p.stash()
    apron(p,A,B,n=8)
    for s in S:purse(p.body,s*4.08,12.47,-3.86,3.89,H)
    a=p.grip[1]
    a.box(B,X,Y,-1.5,.81,6.61,.79)
    a.hoop(M,X,Y+4.85,-1.53,2.51,.79,.71,10)
    a.hoop(G,X,Y+4.85,-1.81,2.18,.43,.59,10)
    a.box('mist',X-1.37,Y+5.66,-1.89,1.04,.48,.6,rz=39)
    a=p.grip[-1].joint('lit_vein',-X,Y,-1.3)
    for i in range(-1,2):
        x=-X+i*1.46
        a.box('gem',x,Y+3.38,-1.61+i*.77,1.96,5.41-1.66*abs(i),2.13,ry=37,rz=-19*i)
        a.box('gem',x+i*.91,Y+5.81-abs(i),-1.58+i*.77,1.38,1.36,1.38,ry=37,rz=45)
        a.box('blossom',x-.5,Y+3.65,-2.75+i*.77,.32,3.22-abs(i),.2,rz=-19*i)
    m=Motion(p,hold(9,61,15,roll=11,out=11),hold(13,85,3,out=19),torso=(-6,6,-2),look=(1,12,3),
             step=19,pace=1.12,greet='nod',phase=.43)
    a=m.work(5.73)
    m.arms(a,1,{.11:hold(32,83,-9,out=2,swing=14),.28:hold(47,94,4,out=2,swing=24),
                .45:hold(49,88,4,out=3,swing=19),.56:hold(48,93,2,out=1,swing=35),
                .73:hold(4,57,21,out=19)})
    m.arms(a,-1,{.08:hold(14,68,3,out=12),.23:hold(45,51,1,out=11,swing=21),
                 .38:hold(46,47,-4,out=14,swing=21),.56:hold(42,56,3,out=11,swing=28),
                 .81:hold(18,74,7,out=26,roll=-14)})
    m.turn(a,'body',{.12:(-3,11,7),.24:(-9,13,7),.42:(-8,7,-4),.59:(-7,4,-6),.76:(2,-5,-1)})
    m.turn(a,'head',{.15:(-4,3,5),.31:(2,2,9),.47:(1,-1,3),.53:(7,1,-6),.8:(-7,16,-6)})
    a.rot('lit_vein',{0:(0,0,0),.31:(0,4,-12),.46:(0,128,10),.88:(0,239,2),1:(0,360,0)})
    m.soften(a)
    return p


def surveyor():
    p=worker('surveyor',2,'coal','blue','white',face=3,width=.956,brow=11,smile=0)
    h=p.head
    glasses(p)
    brim(h,'mist',31.83,5.98,1.06,rz=-11)
    h.box(A,1.31,33.13,.02,11.28,2.57,9.97,rx=3,rz=-13)
    h.box(A,1.84,34.51,.28,9.31,1.77,8.43,rx=-3,rz=-9)
    for j in range(5):
        h.box(K,-3.86+j*1.73,30.61-j%2*.44,-4.13,1.57,2.14,1.28,rz=19*(-1)**j)
    p.stash()
    p.scarf('sea','sage')
    p.cuffs(F,A)
    p.robe(A,F,6)
    star(p.trim,-4.74,12.51,-3.84,'glass',1.21)
    a=p.grip[-1]
    a.box('paper',-X,Y+1.82,-1.85,9.48,7.92,.45,rz=-9)
    a.box(L,-X+4.19,Y+1.81,-.71,3.49,7.83,.41,ry=-28)
    for j in range(6):
        a.box('blue',-X+j*1.15-2.51,Y+1+sin(j*1.09),-2.13,1.91,.37,.22,rz=42*cos(j))
        a.box('jade',-X+j*1.17-3.44,Y+3.53+.41*cos(j),-2.14,.64,.88,.21,rz=26)
    a=p.grip[1]
    for j in range(3):
        a.box(B,X,Y,-.91-j*3,1.9+.45*j,1.93+j*.46,4)
        a.box(M,X,Y,-2.68-j*3,2.32+.45*j,2.31+j*.46,1.22)
    a.box('glass',X,Y,-9.51,2.78,2.77,.35)
    a.box('wisp',X-.65,Y+.45,-9.73,.51,1.41,.21,rz=42)
    m=Motion(p,hold(11,54,-21,out=17),hold(9,64,38,out=14),torso=(-3,8,-3),look=(-5,12,3),
             greet='nod',step=27,pace=.93)
    a=m.work(6.24)
    m.arms(a,1,{.14:hold(18,69,13,out=23),.28:hold(63,68,6,out=-3,swing=46),
                .38:hold(68,68,8,out=-1,swing=59),.61:hold(57,77,6,out=-4,swing=38),
                .75:hold(13,36,-14,out=23)})
    m.arms(a,-1,{.15:hold(19,66,42,out=8),.29:hold(-2,27,21,out=23),
                 .57:hold(4,23,17,out=17),.76:hold(16,64,31,out=11),.89:hold(28,74,-3,out=17)})
    m.turn(a,'head',{.12:(-13,12,6),.26:(4,-1,1),.41:(5,14,0),.61:(5,-14,1),.8:(-11,18,8)})
    m.turn(a,'body',{.15:(-17,6,4),.29:(-9,22,-2),.47:(-6,35,2),.61:(-6,-17,-3),.83:(-12,13,6)})
    m.soften(a)
    return p


def lookout():
    p=worker('lookout',3,'raven','carmine','ochre',face=1,brow=-17,smile=0)
    h=p.head
    p.locks(-1)
    for j in range(5):brim(h,D if j else Q,31.49+j*.98,7.18-j*1.33,1.37)
    h.hoop(M,0,36.49,.21,1.5,.83,1.35,7)
    p.cape.box(C,1.11,27.57,5.33,3.54,16.32,1.38,rx=-27,rz=15)
    p.cape.box(K,.14,23.42,4.32,8.05,14.16,1.91,rx=-16)
    p.robe(A,G,3.92)
    p.cuffs(B,M,B)
    for s in S:
        p.arms[s].box(D,X*s,21.18,.11,5.75,3.38,6.17,rz=s*15)
        p.arms[s].box(M,X*s,22.71,0,6.11,.81,6.35,rz=s*15)
        p.arms[s].box(B,X*s,19.37,0,4.82,.95,6.03,rz=s*11)
        p.trim.box(B,s*1.51,19.14,-3.36,1.27,9.18,.76,rz=25*s)
        h.box(K,4.4*s,27.75,-1.47,1.36,6.23,2.46)
        a=p.grip[s]
        a.box(H,X*s,Y,-.93,1.21,10.44,1.44)
        a.box('wood',X*s,Y-3.24,-1.04,2.42,6.06,2.33)
        a.box(T,(X-.89)*s,Y-3.24,-1.12,.47,6.11,2.34)
        a.box(B,X*s,Y-5.32,-1.13,2.56,.61,2.49)
        a.box(C,X*s,Y+3.76,-1.13,1.86,1.27,1.91)
    m=Motion(p,hold(7,44,32,out=18),hold(11,41,21,out=16),torso=(0,-7,2),look=(8,15,-3),greet='bow',
             pace=.89,step=27,phase=.71)
    a=m.work(4.29)
    for s in S:
        strike=hold(18,47,58,out=0,swing=51,roll=-7)
        open_arm=hold(16,71,29,out=26)
        m.arms(a,s,{.14:open_arm,.27:strike,.31:hold(17,64,31,out=12),
                    .37:strike,.48:open_arm,.68:strike,.73:hold(21,53,32,out=19),.87:hold(4,58,19,out=11)})
    m.turn(a,'body',{.18:(3,2,-2),.27:(-8,-2,3),.48:(3,5,0),.68:(-14,0,2),.78:(-6,-3,-1)})
    m.turn(a,'head',{.11:(9,-31,0),.41:(4,-12,-2),.64:(4,13,1),.84:(11,36,-2)})
    m.soften(a)
    return p


PEOPLE=(miller,netweaver,boatwright,tutor,delver,factor,runesmith,courier,
        papermaker,beekeeper,shepherd,herbalist,lightkeeper,assayer,surveyor,lookout)


def write(g):
    from folk_vigil import write as vigil
    vigil(g)
    for draw in PEOPLE:
        p=draw()
        # The tools and pack stay at the bedside. The road renderer
        # selects this clip from actual occupied-bed sleep on the server.
        tip=1 if PEOPLE.index(draw)%2==1 else -1
        a=p.rig.clip('sleep',5.08+.15*PEOPLE.index(draw),True)
        a.rot('root',{0:(90,180,0)})
        a.move('root',{0:(0,1.78,23.91)})
        a.move('blink',{0:(0,-1.3,-1.13)})
        a.sway('body',(.91,1.54,0),0,(0,tip*8,0))
        a.sway('head',(1,3.6,2),.14,(2,tip*17,-3))
        for s,k in ((-1,'left'),(1,'right')):
            a.rot('arm_'+k,{0:(14,43*s,3*s)})
            a.rot('fore_'+k,{0:(33,18*s,0)})
            a.rot('leg_'+k,{0:(s*tip*4,2*s,2*s)})
        weave(p.rig,p.swatches).write(g)
