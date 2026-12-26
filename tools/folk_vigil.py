"""The orchard bell. Two hand-built rigs in sixteenths of a block.
The flowers on the woven blanket also appear on the keeper's apron."""
from math import cos, radians, sin
from rig_art import Rig
from folk_art import Person, SWATCH, HAND as X, S
from folk_inns import Y, H, B, M, G, I, L, C, W, earring, glasses, barrel, shawl
from folk_motion import Motion, hold

FOIL='straw'
BLOOM='blossom'
PINK='rose'
SEED='berry'
GRASS='sage'
BROWN='chestnut'


def daisy(a,x,y,z,r=1,mat=G,core='ochre'):
    for i in range(5):
        k=i*72+9
        a.box(mat,x+r*.77*sin(radians(k)),y+r*.77*cos(radians(k)),z,
              r*.82,r*.91,r*.44,rz=-k)
    a.box(core,x,y,z-r*.29,r,r,r*.49,rz=-9)


def pella():
    p=Person('sister_pella',7,'cloud',C,C,B,eye=BROWN,width=1.13,
             face=13,age=True,smile=1,brow=8)
    p.locks(-1)
    h=p.head
    # Bonnet built round a roll at the nape. The band follows the folds.
    h.box(L,0,31.77,.67,11.43,5.13,9.84,rx=9)
    h.box(L,0,31.54,4.17,11.77,7.19,7.27,rx=-21)
    h.box(W,0,32.91,-4.07,7.58,2.66,4.51,rx=8)
    h.box(C,0,34.13,-2.78,7.05,.9,.84,rx=8)
    for s in S:
        h.box(W,s*4.35,31.07,-3.71,2.45,5.71,4.92,rz=s*36)
        h.box(L,s*5.21,28.35,-.53,1.36,6.95,8.58,rz=s*6)
        h.box(C,s*4.63,31.91,-2.77,1.36,5.77,.93,rz=s*36)
        h.box(C,s*5.89,28.17,-2.77,.52,4.17,.96,rz=s*6)
        h.box('cloud',s*3.58,29.81,-3.81,1.34,1.95,1.9,rz=s*31)
        earring(h,s,4.71,25.48,-2.14)
    glasses(p)
    for j in range(6):
        x=4.51-j*.24
        z=-2.28-min(3,j)*.88
        p.hair.box('cloud',x,26.73-j*1.11,z,2.17,1.99,1.97,rz=(-1)**j*26)
        p.hair.box(W,x+.34,27.03-j*1.11,z-.75,1.43,.48,.67,rz=(-1)**j*26)
    p.hair.box(C,3.06,20.01,-4.83,1.8,.76,1.92)
    p.hair.box('cloud',3.07,18.64,-4.66,1.84,2.36,1.61,rz=-13)
    shawl(p,L,C)
    p.cuffs(C,W)
    p.body.box(G,0,21.2,-4.59,2.64,2.64,.68,rz=8)
    p.body.box('berry',0,21.2,-4.97,2.18,2.18,.41,rz=8)
    daisy(p.trim,0,21.2,-5.21,.62,L)
    for j in range(3):
        p.trim.box(G,0,15.14+j*1.35,-3.13,.47,.47,.52)
    a=p.skirt
    for j in range(4):
        a.box(L if j==3 else C,0,12.1-j*2.41,0,10.58+j*.84,2.94,7.93+j*.48)
        for s in S:a.box(SEED if j<3 else L,s*(5.04+.44*j),12.21-j*2.44,0,1.71,3.64,6.71,rz=s*8)
    a.box(W,0,9.27,-4.44,9.15,8.22,.96,rx=-5)
    a.box(L,0,13.08,-.19,10.94,1.09,8.93)
    a.box(C,0,5.72,-5.35,8.94,.46,.24)
    a.box(BLOOM,0,7.46,-5.35,2.61,1.71,.46)
    for s in S:
        a.box(SEED,s*.54,7.49,-5.61,.39,.72,.22)
        a.box(GRASS,2.46*s,8.01,-5.11,.32,3.01,.29,rz=-16*s)
        a.box(GRASS,3.14*s,8.01,-5.12,.44,1.13,.36,rz=-41*s)
        daisy(a,2.76*s,10.04,-5.15,.71,C,L)
        a.box(L,4.37*s,9.22,-4.46,.89,7.93,1.14,rz=s*7)
    # Strap, bent willow and three rings of stitching.
    h=p.grip[1]
    x=X+1.58
    barrel(h,x,Y-4.26,-1.19,'wood',6.71,3.98)
    for j in range(3):
        barrel(h,x,Y-5.43+j*1.29,-1.19,FOIL,7.01,.68,5)
    h.path(M,[(x-2.97,Y-2.66,-1.19),(x-2.29,Y+.41,-1.19),(x,Y+1,-1.19),
              (x+2.29,Y+.51,-1.19),(x+3,Y-2.72,-1.19)],.67)
    barrel(h,x-.87,Y-2.04,-2.56,'ochre',2.61,2.43)
    barrel(h,x-.87,Y-.76,-2.56,L,2.74,.68)
    barrel(h,x-.87,Y-.41,-2.56,B,1.93,.39)
    h.box('ochre',x+1.42,Y-2.26,-1.82,1.48,3.14,1.56,rz=-22)
    for j in range(3):h.box(GRASS,x+2.02,Y-.34,-1.65,.47,2.41,.49,rz=29*j-48)
    a=p.grip[-1]
    a.box('wood',-X,Y+2.36,-1.96,.9,8.72,.94)
    for j in range(4):
        barrel(a,-X,Y+5.68+j*.74,-1.96,G if j<3 else 'ochre',2.52 if j in (0,3) else 2.96,.43)
    a.box('ochre',-X-1.06,Y+4.89,-2.71,.48,1.97,.48)
    m=Motion(p,hold(9,46,0,out=14),hold(13,47,1,out=12,roll=-14),step=16,free=0,look=(-6,5,1),
             greet='nod',phase=.34,torso=(-2,1,0))
    a=m.work(5.78)
    m.turn(a,'body',{.24:(-9,7,1),.51:(-6,1,0),.68:(-13,-12,3),.79:(-6,-6,1)})
    m.turn(a,'head',{.12:(-11,-9,2),.31:(-17,-22,3),.51:(1,-6,4),.64:(-10,18,1),.87:(-2,11,-6)})
    m.arms(a,-1,{.18:hold(32,71,92,reach=23,out=8,swing=26),.32:hold(32,69,118,reach=25,out=9,swing=29),
                 .43:hold(26,68,83,reach=12,out=12,swing=18),.63:hold(51,39,79,out=11),
                 .72:hold(31,32,105,out=14),.84:hold(29,51,23,out=14)})
    m.arms(a,1,{.17:hold(18,67,0,out=7),.34:hold(22,61,2,out=4),.66:hold(6,23,0,out=18)})
    m.soften(a)
    return p.rig


def buttercup():
    colors={**SWATCH,PINK:'70293e ba4d5e e47778 ff9e92 ffc8a1',
            'pink':'71223b a13151 d6556b fa807b ffa38d'}
    r=Rig('folk/buttercup',colors,{})
    b=r.root.joint('body',0,7,0)
    b.box(PINK,0,8.47,1.21,11.71,9.05,14.8)
    b.box(PINK,0,8.83,1.2,10.39,9.19,15.91)
    b.box(PINK,0,8.88,1.24,12.19,6.77,13.78)
    tail=b.joint('tail',0,10,8.63)
    tail.path(PINK,[(0,9.92,8.54),(-.41,10.67,10.52),(-.62,12.86,10.57),(.28,13.72,10.57),
                    (1.99,13.46,10.56),(2.72,12.24,10.41),(2.41,11.32,10.43),(1.13,11.64,10.39)],.83)
    h=b.joint('head',0,10,-5.1)
    h.box(PINK,0,10.92,-7,10.01,8.52,8.22)
    h.box(PINK,0,10.73,-6.84,10.49,7.42,7.61)
    h.box(PINK,0,10.22,-7.62,9.08,8.46,7.22)
    h.box('pink',0,9.97,-11.9,5.27,3.67,2.44)
    h.box('pink',0,10.04,-11.92,5.99,2.69,2)
    lids=h.joint('blink',0,12,-10.7)
    for s in S:
        h.box(SEED,1.13*s,10.11,-13.17,.72,1.47,.31)
        h.box(PINK,3.77*s,9.03,-10.21,3.04,3.28,2.51,rz=s*11)
        h.box('pupil',3.27*s,12.04,-11.36,1.28,1.44,.41)
        h.box('pupil',3.86*s,12.59,-11.41,.88,.38,.33)
        h.box(W,3.02*s,12.48,-11.6,.53,.49,.23)
        lids.box(PINK,3.43*s,12,-10.52,2.21,1.87,.39)
        lids.box('pupil',3.36*s,11.77,-10.78,1.69,.27,.39)
        lids.box('pupil',4.26*s,11.96,-10.76,.52,.29,.41,rz=s*48)
        ear=h.joint('ear_'+str(s),s*4.03,14,-7.57)
        if s==1:
            ear.box(BROWN,5.79,15.14,-7.94,4.77,1.56,3.93,rz=-21)
            ear.box(BROWN,7.46,13.02,-8.53,2.02,4.98,4.31,rz=-24,rx=7)
            ear.box(BROWN,7.99,11.39,-8.94,1.56,2.21,3.42,rz=-7)
        else:
            ear.box(PINK,-5.43,15.84,-7.29,3.97,5.11,1.98,rz=29)
            ear.box(PINK,-7.04,17.96,-7.39,2.76,2.09,1.89,rz=15)
            ear.box('pink',-5.86,16.07,-8.28,2.78,3.54,.54,rz=23)
    h.box(GRASS,-3.26,15.78,-9.28,4.86,1.26,1.41,rz=9)
    daisy(h,-4.13,15.59,-9.98,1.19)
    daisy(h,-2.23,15.09,-10.13,.92)
    # The chest bell has its own hinge. A shortened clapper clears the
    # ground as the patient pushes up on her front legs.
    b.box(GRASS,0,8.77,-4.56,12.31,9.11,2.16)
    b.box(G,0,8.82,-5.47,12.52,9.29,.53)
    bell=b.joint('bell',0,6.32,-6.27)
    bell.box(M,0,6.06,-6.68,2.03,1.77,1.2)
    barrel(bell,0,5.26,-7.17,G,2.15,1.73)
    barrel(bell,0,4.58,-7.17,G,2.97,.69)
    bell.box(M,0,3.97,-7.21,.92,.88,.93)
    b.box(C,0,13.3,2.69,11.37,1.74,9.37)
    for s in S:
        b.box(C,s*5.64,11.11,2.67,1.58,5.99,9.38)
        for z in (-1.43,6.71):
            b.box(G,0,14.23,z,12.04,.4,.57)
            b.box(G,6.44*s,11.43,z,.32,5.36,.57)
        b.box(FOIL,6.47*s,8.88,2.61,.37,.43,8.67)
        for j in range(5):
            z=j*1.87-1.05
            b.box(G,6.12*s,7.76,z,.91,1.74,.84)
            b.box(SEED,6.12*s,6.82,z,1,1.51,.99)
        for z,y in ((2.64,11.41),(1.49,11.41),(3.79,11.41),(2.64,10.26),(2.64,12.56)):
            b.box(FOIL,s*6.49,y,z,.29,1.21,1.21,rx=36)
        for z in (.09,5.14):
            b.box(GRASS,s*6.46,10.67,z,.23,.86,1.48,rx=43)
        for i,z in enumerate((-3.17,5.94)):
            limb=r.root.joint('hoof_'+str(s)+'_'+str(i),s*3.62,5.19,z)
            limb.box(PINK,s*3.62,3.6,z,3.51,4.28,3.98)
            limb.box(PINK,s*3.62,1.87,z,3.19,2.64,3.37)
            for d in S:
                limb.box(B,s*3.62+d*.84,.79,z-.41,1.55,1.57,3.27,rx=-7)
    poses(r)
    return r


def poses(r):
    for name,sec,height,drop,ear in (
          ('cold',2.76,-3.38,-15,86),('awake',3.2,-3.34,-3,62),
          ('standing',3.84,-.29,4,23),('idle',4.85,0,5,0),('walk',1.04,.27,7,0)):
        a=r.clip(name,sec,True)
        walk=name=='walk'
        sick=name=='cold'
        low=height<-2
        a.sway('root',(0,.22 if walk else .04,0),.31,(0,height,0),2 if walk else 1,True)
        a.sway('body',(1.7 if not sick else 2.16,0,2.93 if walk else .71),.73)
        if sick:
            a.move('body',{t:(0,y,0) for t,y in ((0,0),(.11,.19),(.22,.11),(.32,.33),(.42,.22),(.55,.38),(.89,0), (1,0))})
        a.sway('tail',(2.7 if low else 17,4 if low else 22,6 if low else 39),.28,(0,2,6),2)
        a.sway('head',(1.7 if sick else 5,2 if sick else 12,2 if sick else 4.8),.43,(drop,0,3))
        a.sway('bell',(1 if low else 14,1.96,3 if low else 19),.11,(24 if low else 0,0,0),2)
        a.sway('ear_-1',(3,7,5 if low else 12),.64,(0,0,ear))
        a.rot('ear_1',{0:(0,0,0),.52:(0,0,1),.58:(0,1,11 if sick else 32),
                       .61:(2,-2,3),.69:(0,1,11),.75:(1,0,0),1:(0,0,0)})
        shut=(0,0,-1.28)
        if sick:a.move('blink',{0:shut})
        else:a.move('blink',{0:(0,0,0),.33:(0,0,0),.35:shut,.39:shut,.42:(0,0,0),1:(0,0,0)})
        for s in S:
            for j in range(2):
                k=1 if j==0 else -1
                rest=k*(85 if low else 16 if name=='standing' else 3)
                a.sway('hoof_'+str(s)+'_'+str(j),(33*s*k if walk else .8,0,0),0,(rest,0,0))


def write(g):
    pella().write(g)
    buttercup().write(g)
