"""Occupational silhouettes for inns, caravans and local guides.
Offerings, tools and packs are fitted to the hand and shoulder pivots.
No external art or reference data enters these rigs."""
from folk_art import Person, HAND as X, S, star, roll, brim, purse
from folk_motion import Motion, hold, say
from sect_class import glasses, basket
from folk_hearth import cook, stablemaster, emissary, caravaneer
from folk_wayhouse import reedkeeper, cairnkeeper, kilnkeeper, belowkeeper

Y=12.47
H='hide'
B='belt'
G='gold'
I='ink'
L='paper'
C='carmine'
W='white'
M='brass'


def bun(p,x,y,z,r=2.6,curly=False):
    h=p.head
    dye=p.hair_color
    h.box(dye,x,y,z,r*1.83,r*1.76,r*1.93,ry=25,rz=-15)
    h.box(dye,x,y,z,r*1.99,r*1.72,r*1.87,rx=31,rz=12)
    if curly:
        for s in S:
            a=p.hair
            a.box(dye,x+s*r*.93,y+.51,z-.6,r*.81,r*1.44,r*.86,rz=s*37)
            a.box(dye,x+s*r*.52,y+r*.73,z+1.03,r*1.24,r*.96,r*1.17,rx=-28)
            a.box(dye,x+s*r*.61,y+r*.32,z-1.61,r*.94,r*1.1,r*.85,rx=-17)
    h.box(G,x,y-r*.64,z-.95,r*1.28,.9,r*1.94,ry=26)


def beard(p,short=False,curled=False):
    d=p.hair_color
    m=p.mouth
    h=p.head
    for s in S:
        m.box(d,s*1.21,26.12,-4.93,2.87,1.09,1.16,rz=s*(-12 if short else -6))
        if curled:m.box(d,s*2.81,26.41,-4.71,1.39,.9,1.06,rz=29*s)
        h.box(d,s*4,25.98,-2.22,1.08,3,3.2,rz=11*s)
        if not curled:
            h.box(d,s*3.21,24.87,-3.63,2.13,2.86,2.65,rz=9*s)
    if curled:return
    h.box(d,0,24.19,-3.12,6.7,1.31 if short else 3.16,3.32)
    if not short:
        for j in range(5):
            x=(j-2)*1.39
            h.box(d,x,23.35+.15*abs(x),-4.35,1.53,3.68-.21*abs(x),2,rx=-19)
            p.face.box(d,x+.13,22.8+.17*abs(x),-5.14,.61,2.9-.14*abs(x),.73,rx=-21)


def barrel(h,x,y,z,mat,w,ht,r=0):
    h.box(mat,x,y,z,w,ht,w*.75,ry=r)
    h.box(mat,x,y,z,w*.72,ht+.02,w,ry=r)
    h.box(mat,x,y,z,w*.79,ht+.04,w*.79,ry=r+45)


def apron(p,cloth,band,wide=10,n=5):
    a=p.body
    a.box(cloth,0,17.41,-3.19*p.width,7.21,7.73,1.02)
    for s in S:
        a.box(band,3.01*s,21.15,-3.03*p.width,1.03,4.76,.86,rz=-12*s)
        a.box(band,3.51*s,22.99,.17,.97,.84,7.23)
        a.box(M,s*2.76,20.99,-3.88*p.width,.87,1.04,.28)
    a.box(band,0,13.75,-.17,9.11*p.width,1.91,7.71*p.width)
    a.box(G,.12,13.77,-4.13*p.width,2.51,1.66,.53)
    a.box(B,.12,13.77,-4.43*p.width,1.31,.72,.28)
    p.skirt.box(cloth,0,(13+n)/2,-3.23,wide,13-n,1.64,rx=-4)
    p.skirt.box(band,0,n,-3.51,wide+.11,.57,1.81,rx=-4)


def sleeved(p,mat):
    for s in S:
        a=p.arms[s]
        a.box(mat,X*s,18.23,0,4.32,2.11,4.71)
        a.box(mat,X*s,17.38,0,4.67,1.12,4.88,rz=6*s)
        a.box('skin',X*s,16.81,0,3.47,1.66,3.51)


def scroll(p,s,sealed=True):
    h=p.grip[s]
    x=X*s
    barrel(h,x,Y,-1.23,L,2.42,9.78)
    barrel(h,x,Y,-1.23,'wood',1.93,10.39)
    for t in S:
        h.box(C,x,Y+t*3.13,-1.23,2.74,.68,2.58)
        h.box(G,x,Y+t*3.57,-1.32,2.58,.36,2.71)
    if sealed:
        h.box('berry',x,Y+2.31,-2.74,2.21,1.89,.93,rz=-21)
        star(h,x,Y+2.35,-3.2,'lantern',.61)


def earring(h,s,x=4.72,y=25.74,z=-.69):
    h.box(M,x*s,y+.67,z,.56,.73,.71)
    h.hoop(G,x*s,y,z,.83,.4,.34,n=8)


def lantern(h,x,y,z,name="lamp",glow='lantern',wood=B):
    a=h.joint(name,x,y,z)
    a.box(M,x,y-1,z,.59,2.48,.62)
    a.box(wood,x,y-2.31,z,3.03,1.16,3.09)
    a.box(M,x,y-2.76,z,4.12,.48,4.1)
    a.joint('lit_'+name,x,y-4.8,z).box(glow,x,y-4.8,z,3.29,4,3.29)
    for s in S:
        for t in S:a.box(wood,x+1.56*s,y-4.91,z+1.57*t,.44,4.19,.43)
    a.box(wood,x,y-6.93,z,4.12,.87,4.08)
    a.box(M,x,y-7.43,z,3.31,.35,3.47)
    return a


def shawl(p,cloth,edge,fringe=False):
    p.scarf(cloth,edge)
    for s in S:
        a=p.arms[s]
        a.box(cloth,X*s,20.44,.17,5.19,4.89,5.78,rz=14*s)
        a.box(edge,X*s,18.37,.17,5.8,.87,6.05,rz=14*s)
        for j in range(4):
            x=X*s+(j-1.48)*1.09
            a.box(edge,x,19.12-.51*s*(1.5-j),-2.77,1.18,1.1,.57,rz=s*45)
            if fringe:a.box(edge,x,17.49-.49*s*(1.5-j),-2.79,.67,1.58+(j%2),.73)
        p.body.box(cloth,s*2.11,21.51,-2.68,6.88,4.58,2.32,rz=s*25)
        p.body.box(edge,s*2.41,19.84,-3.25,6.55,.73,1.49,rz=s*25)


def conical(p,cloth='straw',slope=1):
    h=p.head
    for i in range(5):
        brim(h,cloth if i!=1 else 'ochre',31.03+i*1.11,8.46-i*1.42,1.33,rx=-3,rz=4*slope)
    for j in range(8):
        h.box('wood',0,33.52,-4.98,.51,.39,9.2,rx=23,ry=j*45,pivot=(0,35.44,0))
    brim(h,B,35.97,1.32,1.04)


def fish(h,x,y,z,red=False):
    skin=W if red else 'silver'
    trim='ochre' if red else 'sea'
    h.box(skin,x,y,z,3.04,5.67,2.36,rz=-6)
    h.box(trim,x,y+.55,z-.58,2.31,2.47,1.54,rz=-15)
    h.box(trim,x+.21,y+2.31,z,2.92,2.11,2.42,rz=-4)
    h.box(skin,x-.34,y-3.34,z,2.03,2.36,1.41,rz=-12)
    for s in S:
        h.box(skin,x-.51+.67*s,y-4.67,z,1.47,2.18,1.12,rz=s*26)
        h.box(trim,x-.51+.73*s,y-5.52,z,1.49,.95,1.17,rz=s*26)
        h.box(skin,x+1.42*s,y-.41,z-.61,1.44,2.19,.61,rz=28*s)
        h.box(I,x+.19+s*.98,y+1.97,z-1.33,.67,.63,.39)


def hood(p,mat,edge,peak=0):
    h=p.head
    for s in S:
        h.box(mat,4.73*s,28.04,-.57,1.93,9.32,9.72,rz=10*s)
        h.box(edge,4.73*s,28.13,-5.02,1.04,8.7,1.48,rz=10*s)
        h.box(mat,2.79*s,32.52,-.51,6.54,2.28,10.97,rz=-s*21)
        h.box(edge,2.67*s,32.17,-5.48,6.07,1.01,1.26,rz=-s*21)
    h.box(mat,0,33.88,0,4.77,2.11,9.56)
    h.box(mat,0,28.42,4.68,10.11,10.34,3.02)
    if peak:
        h.box(mat,0,34.64,4.17,6.23,3.17,6.49,rx=22,rz=peak)
        h.box(mat,0,33.44,7.68,3.72,3.26,4.91,rx=26)


def dial(a,x,y,z):
    for mat,r in [(B,2.84),(G,2.46),(L,1.94)]:
        a.hoop(mat,x,y,z,r,.75,.82,8,start=22.5,stop=382.5)
    a.box(L,x,y,z,3.6,3.63,.88)
    a.box(C,x-.56,y+1,z-.56,.81,2.46,.41,rz=30)
    a.box(I,x+.56,y-1,z-.56,.79,2.46,.41,rz=30)
    a.box(G,x,y,z-.86,.81,.81,.59,rz=45)


def goggles(p,high=31.9):
    h=p.head
    h.box(B,0,high,.01,10.22,2.01,9.21)
    h.box(M,0,high,-4.92,2.39,.78,.73)
    for s in S:
        x=s*2.73
        h.hoop(B,x,high,-4.87,2.32,.98,1.64,n=8,start=22.5,stop=382.5)
        h.hoop(G,x,high,-5.65,2.19,.57,.77,n=8,start=22.5,stop=382.5)
        h.box('iron',x,high,-4.98,3.79,3.71,1.59)
        p.hair.box('silver',x-.69,high+.81,-5.89,1.97,.62,.36,rz=28)
        p.hair.box('silver',x+.34,high+.29,-5.91,.74,.44,.36,rz=26)


PEOPLE=(cook,stablemaster,emissary,caravaneer,reedkeeper,cairnkeeper,kilnkeeper,belowkeeper)


def write(g):
    for draw in PEOPLE:draw().rig.write(g)
