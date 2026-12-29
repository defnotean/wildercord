"""The orchard bell. Two hand-built rigs in sixteenths of a block.
The flowers on the woven blanket also appear on the keeper's apron."""
from math import cos, radians, sin
from orchard_sow import buttercup
from folk_art import Person, HAND as X, S
from folk_inns import Y, H, B, M, G, I, L, C, W, earring, glasses, barrel, shawl
from folk_motion import Motion, hold

FOIL='straw'
BLOOM='blossom'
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


def write(g):
    pella().write(g)
    buttercup().write(g)
