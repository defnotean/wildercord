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


def fabric(index,v):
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
    return name,tone,hair,colors


def family(index,v,**kw):
    name,tone,hair,colors=fabric(index,v)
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


def fitted(index,v,*args,**kw):
    from folk_troupe import Actor
    name,tone,hair,colors=fabric(index,v)
    if v==0:
        # Each original trade has its own local palette. The alternate
        # households retain their material and skin choices from fabric().
        if index==0:
            colors[A]='37241d 504021 6b5824 856c31 b49049'
            colors[F]='37151a 53251b 743726 974d33 bf7347'
        if index==1:
            colors[A]='b4838a d6aaa5 f4d5c7 ffe6d9 fff9ed'
            colors[F]='5a121d 852126 a52b27 cd3b2d ef6741'
        if index==2:
            colors[A]='1b1525 302036 422e48 573958 785571'
            colors['skin']='41151a 6b2a20 883b29 a85331 c67b48'
        if index==3:
            colors[A]='1a222d 27424a 396162 567d75 739d91'
            colors['skin']='864136 af623f d88551 eda56e f6be88'
        if index==4:
            colors[A]='371222 5c1a2c 7d2240 a23356 c95770'
            colors[J]='653959 8d4f79 b16c9b dc9aca fcbbe2'
        if index==5:
            colors[A]='151323 23233e 30325a 45537a 6072a0'
            colors['skin']='6c2e24 9b4d31 c36c3a e59358 f5ad71'
    return Actor(name,tone,hair,*args,dyes=colors,variant=v,**kw)


def tea_master(v=0):
    from folk_shrine import serve
    return serve(fitted(0,v,4.138,1.906,4.778,lead=.381,mass=1.074,length=10.484))


def maiden(v=0):
    from folk_shrine import purify
    return purify(fitted(1,v,3.572,1.63,2.784,lead=.898,mass=.936,length=10.277))


def swordsmith(v=0):
    from folk_shrine import forge
    return forge(fitted(2,v,4.648,2.241,5.643,lead=.926,mass=1.123,length=10.659))


def lantern_maker(v=0):
    from folk_fair import lights
    return lights(fitted(3,v,3.897,1.814,4.363,lead=.642,mass=.972,length=10.296))


def hostess(v=0):
    from folk_fair import soak
    return soak(fitted(4,v,4.038,1.964,3.489,lead=.596,mass=1.081,length=10.133))


def koi_fisher(v=0):
    from folk_fair import fishing
    return fishing(fitted(5,v,4.726,2.172,5.119,lead=.778,mass=1.192,length=10.241))


PEOPLE=(tea_master,maiden,swordsmith,lantern_maker,hostess,koi_fisher)


def write(g):
    for actor in PEOPLE:
        for v in range(3):
            actor(v).rig.write(g)
