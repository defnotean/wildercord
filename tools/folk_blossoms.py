"""Kimono cuts and seasonal work at the Sakura settlement."""
from folk_art import Person, HAND as X, S, SWATCH, purse, star, roll, brim
from folk_motion import Motion,hold,say
from folk_inns import (Y,H,B,G,I,L,C,W,M,apron,sleeved,beard,bun,barrel,
                       earring,conical,fish,scroll,basket)


P='blossom'
K='raven'
U='indigo'
A='kimono'
F='lining'
J='obi'
STYLES=(
    ('tea_master',0,'grey','moss','chestnut',L),
    ('maiden',3,K,'white',C,'berry'),
    ('swordsmith',7,'coal',U,'skin',B),
    ('lantern_maker',1,'raven','sea',U,L),
    ('hostess',3,'cloud','berry','mulberry','mist'),
    ('koi_fisher',1,'coal','blue',U,'straw'),
)


def family(index,v,**kw):
    name,tone,hair,coat,inside,trim=STYLES[index]
    if v:
        tone=((3,7),(6,2),(1,4),(4,6),(7,1),(5,3))[index][v-1]
        hair=('silver','copper','chestnut','coal','blond','grey')[(index+v*2)%6]
        if index==1:
            inside,trim=(('berry','mulberry'),('carmine','ochre'))[v-1]
        else:
            coat=(U,'berry','jade','blue','moss','sea')[(index+v+1)%6]
    colors={A:SWATCH[coat],J:SWATCH[trim]}
    if inside=='skin':
        from folk_art import SKINS
        colors[F]=SKINS[tone]
    else:colors[F]=SWATCH[inside]
    p=Person(name if v==0 else name+'_'+str(v),tone,hair,A,F,U,dyes=colors,face=5*index+v,**kw)
    if v==1:
        p.hair.box(hair,2.6,29.75,-4.45,1.94,3.31,1.01,rz=-18)
        for s in S:earring(p.head,s)
    if v==2:
        p.hair.box(hair,-3.7,27.81,-4.03,1.36,5.77,1.53,rz=6)
        p.hair.box(hair,3.7,28.14,-3.73,1.39,5.31,1.64,rz=-4)
        for j in range(3):
            p.face.box('chestnut',2.16+j*.66,26.37-(j%2)*.41,-4.35,.23,.26,.17)
    return p


def flower(h,x,y,z,r=1,mat=P):
    for j in range(5):
        h.box(mat,x,y+.81*r,z,1.14*r,1.17*r,.67*r,rz=j*72,pivot=(x,y,z))
    h.box('lantern',x,y,z-.31*r,.86*r,.84*r,.42*r,rz=46)


def knot(h,x,y,z,mat=C,r=1,side=1):
    for s in S:
        h.box(mat,x+s*1.87*r,y+.19*r,z,2.91*r,2.06*r,1.55*r,rz=12*s)
        h.box(mat,x+s*1.51*r,y-2.31*r,z,1.37*r,(4.33+s*.61)*r,.88*r,rz=25*s)
    h.box(mat,x,y,z-.46*side,1.94*r,1.94*r,1.74*r,rz=11)


def sleeves(p,mat,edge,drop):
    for s in S:
        a=p.arms[s]
        a.box(mat,s*X,19.11,.47,4.84,6.13,5.38,rz=s*6)
        a.box(mat,s*X,18.4-drop*.5,1.53,4.83,drop,4.92,rx=-13)
        a.box(edge,s*X,18.64-drop,1.53+drop*.08,5.17,.79,5.18,rx=-13)
        p.fore[s].box(mat,s*X,15.54,-.31,4.36,3.41,5.08)
        p.fore[s].box(edge,s*X,14.21,-.31,4.41,.84,5.13)


def kimono(p,hem=2.4,full=True):
    b=p.body
    p.robe(F,J,hem)
    b.box(A,0,18.41,.11,8.61,8.33,5.84)
    for s in S:
        b.box(L,1.15*s,20.81,-2.96,2.03,6.94,.91,rz=-s*33)
        b.box(F,2.4*s,19.55,-3.14,1.4,8.57,.96,rz=-s*34)
        b.box(A,3.13*s,18.81,-3.34,.88,8.33,.74,rz=-s*36)
        for j in range(2):
            p.skirt.box(F if full else A,s*(1.71+j*2.16),6.81,-3.8+.31*j,
                        2,11.95-hem,1.12,ry=-s*11,rz=s*(6+j*3))
    b.box(J,0,14.41,-.51,p.width*9.46,3.49,7.2)
    for s in S:b.box(F,0,14.41+s*1.44,-.51,p.width*9.57,.47,7.27)
    b.box(L,0,14.44,-4.22,9.52,.64,.67,rz=3)
    star(b,.08,14.42,-4.82,J,.9)
    if full:knot(p.pack,0,15.53,5.46,J,1.31,-1)


def tea_master(v=0):
    p=family(0,v,age=True,smile=1,brow=-4)
    h=p.head
    hair=p.hair_color
    bun(p,-.8,33.27,2.5,2.51)
    h.box('wood',-2.64,33.27,2.51,11.49,.91,.85,rz=7)
    h.box(M,-8.19,32.62,2.51,1.01,1.19,1.18)
    beard(p,curled=True)
    plait=h.joint('plait',0,24.56,-4.23)
    for j in range(4):
        plait.box(hair,(-1)**j*.25,24.42-j*1.08,-4.41-.28*j,
                  2.61-j*.24,1.57,1.63,rz=(-1)**j*21)
    plait.box(G,.01,20.51,-5.47,1.53,.76,1.37)
    plait.box(hair,0,19.57,-5.5,1.86,1.54,1.64)
    p.motion.append(('plait',(-6,4,4),.2))
    kimono(p,2.98,False)
    sleeves(p,A,'moss',8.8)
    for s in S:flower(p.arms[s],X*s,16.83,-2.49,1.16,'ochre')
    p.skirt.box(L,.03,9.5,-4.74,6.1,7.29,1.07)
    star(p.skirt,0,9.75,-5.41,A,1.59)
    purse(p.skirt,-4.21,11.32,-3.04,3.18)
    a=p.grip[1]
    barrel(a,X,Y+2.95,-1.01,W,5.34,3.12)
    barrel(a,X,Y+4.46,-1.01,'blue',4.17,.63)
    barrel(a,X,Y+4.93,-1.01,W,3.34,.54)
    barrel(a,X,Y+5.47,-1.01,U,1.32,.66)
    a.path(W,[(X+1.33,Y+2.36,-1.03),(X+3.11,Y+2.51,-.96),(X+5.36,Y+4.11,-.87)],1.21)
    a.box('blue',X+5.26,Y+4.04,-.91,1.01,1.67,1.57,rz=39)
    a.hoop('blue',X-2.7,Y+2.94,-1.01,1.47,.62,n=7)
    flower(a,X,Y+3.13,-3.81,.84,'blue')
    cu=p.grip[-1]
    barrel(cu,-X,Y+2.07,-1.37,'blue',3.54,1.73)
    barrel(cu,-X,Y+2.96,-1.37,L,3.91,.46)
    barrel(cu,-X,Y+3.18,-1.37,'moss',2.88,.18)
    m=Motion(p,hold(23,60,1,out=23,reach=-3),hold(7,66,0,reach=17,out=17),free=0,
             look=(-2,0,3),torso=(-4,5,-2),pace=1.14,step=16,phase=.4)
    a=m.work(5.14)
    m.arms(a,1,{.21:hold(18,55,0,out=17),.42:hold(41,71,6,out=19,reach=4),
                .66:hold(37,62,0,out=23),.81:hold(13,63,1,out=31)})
    m.arms(a,-1,{.22:hold(38,94,-4,reach=34),.41:hold(38,94,-10,reach=36),
                 .67:hold(21,54,-1,out=16)})
    m.turn(a,'head',{.16:(-16,11,4),.32:(9,15,0),.56:(-3,-23,3),.8:(-7,8,0)})
    m.soften(a)
    return p


def maiden(v=0):
    p=family(1,v,smile=1,eye='berry',brow=-6)
    h=p.head
    hair=p.hair_color
    p.locks(-1)
    bun(p,-3.3,31.21,3.06,2.67)
    for j in range(3):
        flower(h,-3.71-j*.53,32.12-j*.98,-3.37+j*.09,1.13-j*.09)
    for j in range(2):
        x=-5.49-j*1.49
        q=h.joint('bells'+str(j),x,30.15,-3.47)
        for k in range(5+j):
            q.box(P if k%2 else W,x,29.57-k*.79,-3.5,.73,.78,.66,rz=11*(-1)**k)
        q.box(G,x,25.61-j*.79,-3.52,.95,1.05,.88)
        q.box(C,x,24.47-j*.79,-3.56,1.16,1.61,.74,rz=3)
        p.motion.append(('bells'+str(j),(8,0,6+3*j),.13*j))
    for s in S:
        p.hair.box(hair,3.46*s,26.93,-4.14,1.23,6.83,1.23,rz=-5*s)
        ribbon=h.joint('locks'+str(s+1),s*2.98,27.09,4.08)
        for j in range(4):
            ribbon.box(hair,s*(2.47+.69*j),27.13-j*4.05,4.7+j,
                       4.83-j*.37,5.16,3.47-j*.33,rx=-11,rz=s*(15-6*j))
        p.motion.append((ribbon.name,(4,8,4*s),.23*s))
    kimono(p,1.96)
    sleeves(p,A,J,10.88)
    knot(p.body,1.91,14.32,-4.8,F,1.19)
    flower(p.body,1.99,14.22,-6.31,.73)
    for s in S:
        a=p.arms[s]
        a.beam('chestnut',(s*7.63,8,-.3),(s*5.37,13.1,-.96),.39,.52)
        for j in range(3):
            flower(a,s*(7.42-.78*j),9.63+j*1.59,-.51-j*.31,.65)
        for j in range(3):
            x=s*(1.81+1.47*j)
            p.skirt.box(F,x,7.44,-4.09+.17*j,1.69,10.47,.78,rz=s*(4+4.31*j),ry=9*s)
            p.skirt.box(J,x+s*.71,7.19,-4.44+.17*j,.26,10.11,.44,rz=s*(4+4.31*j))
        leg=p.legs[s]
        leg.box(W,s*2.09,2.71,-.21,3.86,3.26,4.54)
        leg.box(W,s*2.09,1.89,-1.36,4.05,1.76,4.77)
        leg.box(C,s*2.09,2.23,-2.69,4.14,.74,2.08,rx=15)
    a=p.grip[1]
    a.box('wood',X,Y+2.6,-1.43,1.22,20.42,1.22)
    a.box(G,X,Y+12.83,-1.43,1.56,1.52,1.67)
    for s in S:
        flap=a.joint('shide'+str(s+1),X,Y+11.77,-1.37)
        for j in range(6):
            flap.box(W,X+s*(.73+j*.85+(-1)**j*.51),Y+11.11-j*1.26,
                     -1.18-j*.09,2.07,1.76,.33,rz=s*(41 if j%2 else 16))
        p.motion.append((flap.name,(7,13,4),.1*s))
    m=Motion(p,hold(14,71,-9,out=31,roll=-18,reach=-7),hold(10,21,5,out=37),
             torso=(2,14,-2),look=(3,-10,7),step=16,phase=.31)
    a=m.work(4.75)
    m.arms(a,1,{.14:hold(36,79,2,out=14),
        .27:hold(38,42,-32,reach=41,roll=39),.44:hold(58,54,-37,reach=-23,roll=-47),
        .6:hold(36,43,-31,reach=39,roll=38),.71:hold(37,83,-4,out=21)})
    m.arms(a,-1,{.28:hold(31,7,-3,out=19),.47:hold(6,13,-2,out=67),.69:hold(14,58,0,out=8)})
    m.turn(a,'head',{.2:(4,25,6),.46:(-3,-42,-3),.59:(3,18,-3),.82:(-17,-3,0)})
    m.turn(a,'body',{.27:(-2,21,-6),.44:(-4,-15,-3),.58:(-3,18,7),.81:(-11,4,0)})
    for i in range(2):
        m.turn(a,'shide'+str(2*i),{.18:(-18,0,-14),.3:(21,18,-32),.48:(35,-13,49),
                                   .64:(13,7,-23),.82:(2,11,9)})
    m.soften(a)
    return p


def swordsmith(v=0):
    p=family(2,v,smile=1,brow=8,eye='brass',width=1.07)
    h=p.head
    dye=p.hair_color
    bun(p,1,32.86,4.05,3.36,True)
    p.locks()
    h.box(W,0,30.13,-.32,9.69,1.42,9.77,rz=-4)
    knot(h,-4.57,30.58,-3.56,W,.61)
    for j in range(4):
        p.hair.box(dye,-2.74-j*1.43,31.5-j*.41,-4.15,1.41,2.27,1.68,rz=38-j*19)
    for s in S:
        earring(h,s)
        p.arms[s].box('skin',X*s,19.49,.11,4.11,5.96,4.67)
        p.arms[s].box(W,s*X,17.6,.08,4.87,1.71,5.16,rz=7*s)
        p.legs[s].box(B,2.09*s,4.66,-.23,4.11,2,4.74)
    p.cuffs(H,B,B)
    apron(p,A,B,10,4.5)
    p.body.box(A,0,21.25,.03,8.39,1.93,5.73,rz=-6)
    for s in S:
        p.body.box(U,s*2.64,20.42,-3.59,1.16,5.91,1.01,rz=-s*23)
    b=p.skirt
    for j in range(2):
        for k in range(2):
            b.hoop('mist',-2.26+j*3.67,5.39+j*1.04,-4.43-j*.22,
                   1.66+k*1.28,.74,.49,8,7,173)
    for j in range(3):
        x=5.1+j*.82
        b.box('iron',x,10.27,-1.14+j*.82,.76,6+j,.85,rz=4*j)
        b.hoop('iron',x-.23*j,13.87+.51*j,-1.14+j*.82,.76,.52,.54,7)
    p.body.box(L,0,13.66,-4.42,10.51,1.51,.86,rz=4)
    knot(p.body,1.66,13.63,-5.31,L,.87)
    a=p.grip[-1]
    a.box('wood',-X,Y+2.82,-1.23,1.71,12.8,1.74)
    a.box('iron',-X,Y+7.92,-1.11,4.14,3.94,6.48)
    for s in S:a.box('mist',-X,Y+7.92,-1.11+s*3.19,3.63,3.53,.91)
    a.box(M,-X,Y+10,-1.11,.97,.52,1.43)
    m=Motion(p,hold(14,65,27,out=31,reach=42),hold(30,57,-24,out=31,roll=-19,reach=-4),
             torso=(3,-12,6),look=(-4,16,-6),phase=.09,free=1,greet='nod',pace=.87)
    a=m.work(3.87)
    m.arms(a,-1,{.15:hold(50,78,27,out=26),.22:hold(73,85,39,out=21),
        .29:hold(58,12,-83,out=11,reach=19),.34:hold(49,27,-67,reach=21),
        .52:hold(71,74,25,out=21),.59:hold(56,13,-86,out=9,reach=18),
        .66:hold(48,24,-72,reach=17),.84:hold(47,49,-46)})
    m.turn(a,'body',{.2:(7,-21,-4),.29:(-22,16,8),.34:(-14,14,4),.51:(4,-17,-6),
                     .59:(-23,18,7),.71:(-12,12,1)})
    m.turn(a,'head',{.2:(-19,-9,3),.3:(-5,1,8),.52:(-18,4,-4),.66:(-6,-9,4),.8:(-8,3,-6)})
    m.arms(a,1,{.22:hold(13,48,7,out=26),.33:hold(-12,21,-9,out=44),.62:hold(-14,16,-4,out=42)})
    m.soften(a)
    return p


def lantern_maker(v=0):
    p=family(3,v,smile=1,eye='ink',width=.96)
    h=p.head
    dye=p.hair_color
    p.locks()
    bun(p,2.19,28.71,4.91,1.92,True)
    h.box(dye,.01,23.86,-3.81,2.34,1.11,1.16,rz=6)
    for s in S:
        h.box(dye,.85*s,24.15,-4.21,.54,1.32,.63,rz=7*s)
        h.box(dye,3.94*s,27.56,-2.74,1.07,4.51,2.69,rz=-11*s)
    h.box(W,.19,31.12,.26,10.02,2.59,10.01,rx=2,rz=9)
    h.box(W,-.16,32.27,.3,8.65,1.57,9.17,rz=-7)
    knot(h,5.34,29.33,1.53,W,.86)
    for j in range(5):
        x=j*2-4
        h.box(U,x,31.13+x*.16,-4.79,.61,.73,.28,rz=45)
        h.box(U,x+.79,30.49+x*.16,-4.78,.47,.51,.31,rz=42)
        h.box(U,x,32.54,-4.3,.91,.71,.42,rz=41)
    p.robe(A,'sage',7.16)
    sleeves(p,A,'mist',5.41)
    p.cuffs(F,L)
    for s in S:
        a=p.arms[s]
        for j in range(3):
            a.box(L,X*s,21.21-2.23*j,.05,5.14,.67,6.09,rz=7*s)
        p.body.box(L,1.14*s,20.44,-2.68,1.7,7.76,1.07,rz=-s*29)
        p.body.box(F,2.33*s,18.12,-3.11,2.36,10.4,1.03,rz=-s*14)
        p.skirt.box(F,s*2.04,9.07,-3.62,3.94,6.31,1.12,rz=s*6)
        for j in range(2):
            p.legs[s].box(L,s*2.09,4.43+j,-.11,4,.74,4.13,rz=s*7)
    p.body.box(B,0,13.76,-.76,9.22,2.51,6.62)
    knot(p.body,-2.17,13.62,-4.36,L,.87)
    purse(p.skirt,4.53,11.72,-3.57,3.07,H)
    for j in range(3):
        x=3.41+j*1.16
        p.body.box('straw',x,14.24,-4.33,.51,4.51+j*.69,.62,rz=12-9*j)
        p.body.box(U if j!=1 else P,x-.45+j*.37,16.69+.31*j,-4.35,.68,1.43,.77,rz=12-9*j)
    a=p.grip[-1]
    a.box('wood',-.31,Y+.67,-.41,27.33,1.32,1.37)
    for x in (-13.6,-12,-3,4.7,10.1,12.55):
        a.box(M if x in (-13.6,12.55) else B,x,Y+.67,-.41,.74,1.71,1.76)
    x=10.05
    lamp=a.joint('lamp',x,Y+.32,-.43)
    lamp.box(B,x,Y-1,-.44,.54,3.46,.52)
    barrel(lamp,x,Y-2.64,-.44,B,4.56,1.34)
    barrel(lamp,x,Y-13.04,-.44,B,4.46,1.31)
    lit=lamp.joint('lit_paper',x,Y-1,-.42)
    for s in S:
        barrel(lit,x,Y-7.79+s*3.9,-.44,P,6.31,1.38)
        for j in range(3):
            d=j*1.06+.59
            barrel(lit,x,Y-7.79+s*d,-.44,'lantern',8.12,1.09)
            barrel(lit,x,Y-8.13+s*d,-.44,'ochre',8.21,.19)
    for j in range(4):
        q=x-1.63+j*1.02
        lamp.beam('chestnut',(q,Y-11.08+j*1.29,-4.54),
                  (q+1.02,Y-9.79+j*1.29,-4.54),.34,.29)
        flower(lamp,q+.79*(-1)**j,Y-10.28+j*1.29,-4.71,.69 if j%2 else .49,C)
    p.motion.append(('lamp',(6,11,5),.2))
    m=Motion(p,hold(-3,19,22,out=11),hold(31,90,0,roll=6,out=27),
             torso=(2,-11,-3),look=(8,9,-3),phase=.49,free=1,greet='nod')
    a=m.work(4.19)
    m.arms(a,-1,{.14:hold(33,99,4,roll=7,out=24),.38:hold(52,41,-4,roll=3,out=16),
                 .76:hold(55,47,-3,roll=2,out=12),.88:hold(42,88,1,roll=-3,out=24)})
    m.arms(a,1,{.22:hold(9,29,12,out=34),.44:hold(50,18,0,out=22),
                .57:hold(45,21,5,out=37),.67:hold(42,18,0,out=17),.82:hold(18,41,13,out=26)})
    m.turn(a,'lamp',{.28:(17,-5,-6),.46:(-14,-11,6),.61:(10,16,-5),.74:(-3,-7,2),.9:(6,7,-5)})
    m.turn(a,'head',{.22:(-16,-26,-6),.58:(-21,-38,11),.78:(-8,-41,5),.9:(5,2,1)})
    m.soften(a)
    return p


def hostess(v=0):
    p=family(4,v,brow=-11,age=True,eye='berry',smile=1,width=1.07)
    h=p.head
    p.locks()
    bun(p,3.08,29,4.01,3.02,True)
    for j in range(3):flower(h,4.34+j*.64,30.23-j*1.23,-2.56,1-j*.12)
    h.box(W,-.51,32.63,-1.48,6.64,1.54,5.69,rx=-6,rz=4)
    h.box(W,-.45,33.38,-1.49,5.95,1.51,4.69,rx=4,rz=-2)
    h.box(W,-.67,32.14,-4.06,5.87,1.43,1.71,rx=6,rz=3)
    kimono(p,1.96)
    sleeves(p,A,'berry',9.23)
    for s in S:
        a=p.arms[s]
        for j in range(3):
            flower(p.skirt,(4.31-1.24*j)*s,4.19+j*1.84,-4.14,.99-.13*j)
            flower(a,s*(6.58+j*.81),11.98+j*1.66,-.71-j*.74,.88)
    knot(p.body,-1.81,14.01,-4.84,J,1.19)
    p.skirt.box(L,0,8.08,-4.81,5.93,7.36,1.02,rx=-4)
    p.skirt.hoop(H,0,7.61,-5.42,1.93,.61,.34,7,191,349)
    for j in [-1,0,1]:
        x=j*1.03
        p.skirt.path(H,[(x,7.33,-5.38),(x-.25,8.11,-5.38),(x+.33,9.13,-5.39),(x,9.86,-5.39)],.45)
    a=p.grip[-1]
    for j in range(3):
        y=Y+2.6+j*1.84
        x=-X-.66+.24*(-1)**j
        a.box(W,x,y,-.51,6.67,1.88,5.37,ry=4*j-4,rz=j-1)
        a.box('mist',x,y-.41,-3.34,5.61,.22,.49)
        a.box(W,x,y+.23,-3.29,6.59,.91,.91,rz=-2)
        flower(a,x+1.6-j,y+.08,-3.81,.61)
    m=Motion(p,hold(9,74,15,reach=16,out=16),hold(21,57,-3,out=26,roll=2),
             torso=(3,-5,-2),look=(6,6,9),phase=.14,free=1,step=12,greet='wave',pace=1.06)
    a=m.work(4.14)
    m.arms(a,1,{.16:hold(44,77,4,out=17),.33:hold(63,75,4,reach=27),
                .56:hold(61,76,2,reach=29),.68:hold(33,51,11,out=35),.77:hold(49,52,3,out=36)})
    m.arms(a,-1,{.23:hold(19,65,0,out=31),.61:hold(19,67,-4,out=27),.81:hold(34,54,1,out=23)})
    m.turn(a,'head',{.16:(4,9,7),.34:(4,17,-13),.42:(9,13,-15),.5:(2,13,-14),
                     .56:(8,14,-11),.68:(2,5,6),.89:(4,-9,3)})
    m.turn(a,'body',{.27:(-4,3,2),.4:(4,2,5),.46:(1,3,3),.5:(4,3,4),.79:(-3,-15,-5)})
    say(a)
    m.soften(a)
    return p


def koi_fisher(v=0):
    p=family(5,v,age=True,brow=3,smile=1,width=1.09)
    p.locks()
    beard(p,short=True)
    conical(p,slope=-1)
    for j in range(4):p.mouth.box(W,.58*(j-1.5),25.22,-4.46,.54,.53,.43)
    kimono(p,5.82,False)
    b=p.skirt
    for s in S:
        a=p.arms[s]
        a.box(A,s*X,20.03,0,4.39,5.83,4.74)
        p.fore[s].box(B,s*X,14.41,-.12,3.7,1.26,3.95)
        for j in range(5):
            a.box('straw',s*(4.88+j*1.29),20.62-j*.71,0,
                  1.81,6.43-j*.49,5.79,rz=s*46)
            a.box('ochre' if j%2 else L,s*(5.31+j*1.29),20.16-j*.71,-2.92,
                  .5,6.22-j*.47,.62,rz=s*46)
        for j in range(2):
            b.hoop('mist',3.79*s,6.03,-4.11,1.16+j*1.44,.66,.59,6,17,163)
    p.cape.box('ochre',0,17.31,4.28,13.38,10.45,2.47,rx=-18)
    for j in range(13):
        x=j-6
        for k in range(2):
            p.cape.box('straw' if (j+k)%3 else 'ochre',x*1.27,16.31+k*2.67,
                       6.04+k,1.81,16.73-k*4.26+j%3,1.55,rx=-18-k*8,rz=x*4)
    a=p.grip[1]
    a.box(L,X,Y-2.92,-1.48,.46,6.22,.46)
    a=p.grip[1].joint('koi',X,Y-.72,-1.48)
    fish(a,X,Y-5,-1.53,True)
    p.motion.append(('koi',(8,15,7),.31))
    a=p.grip[-1]
    a.path('wood',[(-X,Y-6,-.62),(-X,Y+9,-.62),(-X-1.4,Y+13.97,-1.17),
                   (-X-4,Y+16,-1.67),(-X-7,Y+16.64,-1.71)],.94)
    for y in (-5.5,-3,2,4.5,7,9.1):
        a.box(L,-X,Y+y,-.62,1.28,.69,1.24)
    a.box(B,-X,Y-4.26,-.66,1.31,1.37,1.28)
    x=-X-7
    thread=a.joint('thread',x,Y+16.57,-1.75)
    thread.box(L,x,Y+5.09,-1.74,.15,23.09,.15)
    thread.box('mist',x,Y,-1.74,.69,2.71,.63)
    thread.box(C,x,Y+1.39,-1.74,.92,1.26,.84)
    thread.hoop('silver',x-.58,Y-6.38,-1.74,.61,.27,.31,6,-180,0)
    p.motion.append(('thread',(-3,6,3),.52))
    basket(b,-5.32,10.55,-1.44,5.98)
    m=Motion(p,hold(14,47,3,out=12),hold(15,49,0,out=21,roll=-4),
             torso=(1,-12,-3),look=(9,8,2),free=0,greet='nod',phase=.29,step=21)
    a=m.work(5.91)
    m.arms(a,1,{.22:hold(24,77,3,out=21),.33:hold(51,79,2,out=27),
                .53:hold(54,84,1,out=31),.69:hold(41,67,2,out=22),.86:hold(12,48,2)})
    m.turn(a,'koi',{.16:(4,11,12),.31:(8,34,-9),.38:(-8,-11,8),.44:(7,24,-8),
                    .53:(-6,41,17),.63:(-11,13,-8),.78:(-21,34,-4),.9:(8,13,2)})
    m.turn(a,'head',{.2:(-26,-16,-5),.38:(-4,-41,-5),.56:(3,-34,7),.75:(-11,-9,2),.87:(6,20,-4)})
    m.turn(a,'body',{.36:(4,-8,0),.59:(7,23,-2),.86:(-4,-12,3)})
    m.soften(a)
    return p


PEOPLE=(tea_master,maiden,swordsmith,lantern_maker,hostess,koi_fisher)


def write(g):
    for actor in PEOPLE:
        for v in range(3):
            actor(v).rig.write(g)
