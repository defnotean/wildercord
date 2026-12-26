"""Occupational silhouettes for inns, caravans and local guides.
Offerings, tools and packs are fitted to the hand and shoulder pivots.
No external art or reference data enters these rigs."""
from folk_art import Person, HAND as X, S, star, roll, brim, purse
from folk_motion import Motion, hold, say
from sect_class import glasses, basket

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


def cook():
    p=Person("cook",0,'grey',L,L,'chestnut',width=1.22,smile=1,age=True,face=2,brow=12)
    h=p.head
    b=p.body
    # Puffed baker's cap and two curled ends on the moustache.
    beard(p,curled=True)
    for s in S:
        p.face.box('blossom',s*3.21,26.64,-4.36,1.54,.69,.25)
        h.box('grey',4.41*s,27.54,1.87,1.61,2.91,4.12,rz=s*23)
        p.face.box('grey',s*2.52,29.57,-4.72,3.05,.74,.7,rz=-s*13)
        a=p.legs[s]
        a.box(B,s*2.04,15/4,0,4.15,4.72,4.28)
        a.box(H,s*2.04,5.61,.12,4.49,.92,4.54)
    h.box(L,0,31.51,-.23,9.84,2.6,9.55)
    h.box(W,0,32.42,-.01,10.15,1.38,9.96,rz=4)
    for x,y,d in [(-4,34.66,3.81),(0,35.11,5.87),(3.53,35.28,4.47)]:
        h.box(W,x-.72,y,.23,d,4.37,9.66,rz=-x*3.49,ry=x*1.61)
        h.box(W,x-.62,y+1.42,-.41,d+.46,2.5,8.52,rx=-7,rz=6)
        h.box(W,x-.72,y,-4.42,d-.46,3.41,2.81,rz=-x*3.54)
    h.box(L,-.72,33.61,0,13.01,2.27,10.0,rz=4)
    h.box(W,-1.11,37,0,6.8,2.51,7.83,rz=5)
    sleeved(p,L)
    apron(p,L,L,11.94,5.47)
    p.scarf(C,'berry')
    b.box(C,-.74,20.58,-4.54,1.76,4.18,.85,rz=-17)
    b.box(C,-2.09,20.45,-4.38,1.48,3.12,.91,rz=18)
    b.box('paper',0,17.1,-3.81,10.2,3.75,1.84)
    b.box('paper',0,14.61,-3.93,10.94,2.19,1.77)
    p.skirt.box(C,2.83,9.19,-4.23,3.12,2.69,.42,rz=-12)
    p.skirt.box('blue',-.62,6.83,-4.34,2.64,1.96,.38,rz=7)
    for j in range(3):
        p.skirt.box('berry',1.93+j*.96,10.43-j*.21,-4.59,.21,.84,.17,rz=-12)
    # Checked towel beneath the pocket.
    t=b.joint('towel',-4.13,14.67,-4.14)
    for j in range(4):
        t.box(W if j%2 else C,-5.55+j*.97,10.06,-4.26,.98,8.31,.83,rz=-6,pivot=(-4.13,14.67,-4.14))
    for j in range(3):
        t.box(C,-4.21-.31*j,12.62-2.66*j,-4.84,4.12,.88,.21,rz=-6)
    b.box(L,-3.64,13.42,-5.14,4.79,3.48,1.01)
    for s in S:
        b.box('wood',-3.35+s,16.89,-4.92,.57,4.18,.63,rz=s*-13)
        b.box(H,-3.35+1.48*s,18.97,-4.95,1.23,1.58,1.12,rz=-s*13)
    p.motion.append(('towel',(4.5,2,2.33),.72))
    # The egg has its own pivot. Flip in the pan's coordinate system.
    a=p.grip[1]
    a.box(B,X,Y,-2.03,1.45,1.29,7.48)
    a.box('iron',X,Y,-5.55,1.48,.91,3.98)
    z=-10.52
    barrel(a,X,Y,z,'iron',9.57,1.47)
    barrel(a,X,Y+.71,z,I,8.18,.49)
    for j in range(8):
        a.box('coal',X,Y+1,z-4.47,3.97,1.7,.85,ry=45*j,pivot=(X,Y,z))
    e=a.joint('egg',X,Y+1.19,z)
    for dx,dz,w in [(-.52,.82,4.91),(1.04,-.23,3.51),(-1.14,-1.27,3.72)]:
        barrel(e,X+dx,Y+1.27,z+dz,W,w,.39)
    barrel(e,X+.25,Y+1.66,z+.21,'ochre',2.34,.73)
    barrel(e,X+.25,Y+1.98,z+.21,'lantern',1.91,.57)
    m=Motion(p,hold(23,54,-12,reach=-24,out=17),hold(-23,54,31,reach=-15,out=4,swing=36),
             torso=(-3,7,-3),look=(2,-6,3),step=17,pace=1.22,greet='wave')
    a=m.work(3.06)
    m.arms(a,1,{.11:hold(6,53,7,out=17),.24:hold(12,39,-7,out=21),
                .29:hold(40,61,-26,out=23),.44:hold(37,43,-4,out=21),
                .57:hold(22,45,5,out=20),.66:hold(8,48,-1,out=19),
                .81:hold(28,46,-8,reach=-22,out=17)})
    a.move('egg',{0:(0,0,0),.28:(0,0,0),.35:(0,8.53,-1),.44:(0,13.94,-1.5),
                    .52:(0,11.62,-1),.58:(0,5.81,0),.62:(0,0,0),1:(0,0,0)})
    a.rot('egg',{0:(0,0,0),.28:(0,0,0),.37:(98,0,0),.45:(181,0,0),
                 .54:(273,0,0),.62:(360,0,0),1:(360,0,0)})
    m.turn(a,'head',{.12:(-15,-19,4),.28:(-11,-26,7),.43:(17,-23,7),.61:(-12,-26,0),.77:(-6,14,1)})
    m.turn(a,'body',{.19:(-12,7,2),.31:(6,4,-3),.5:(0,-13,4),.67:(-7,0,0)})
    m.soften(a)
    return p


def stablemaster():
    p=Person("stablemaster",7,'chestnut','sage','moss',H,width=1.02,eye='moss',brow=9,smile=1,face=8)
    p.locks(-1)
    bun(p,1.86,34.66,2.72,3.58,True)
    for s in S:
        p.face.hoop(G,s*4.65,25.62,-.97,.91,.43,.36,8)
        for j in range(3):
            p.hair.box('chestnut',s*(4.41+j*.31),30.53-j*.95,-3.56+j*.04,1.13,1.94,1.88,rz=s*(13-16*j))
        a=p.legs[s]
        a.box(H,2.14*s,7.47,0,4.13,8.49,4.54)
        a.box(B,2.09*s,7.68,0,4.45,1.17,4.81)
        a.box(M,3.17*s,7.63,-2.57,1.26,1.12,.48)
        a.box(B,2.12*s,2,0,4.11,2.21,4.05)
        a.box(H,2.17*s,3.85,0,4.32,.88,4.58)
        p.body.box(B,3.54*s,19,-2.81,1.48,8.84,1.51,rz=-s*8)
        p.body.box(M,3.83*s,20.74,-3.26,1.56,1.51,.97)
        p.arms[s].box('sage',s*X,19.72,.26,4.54,5.88,5.26,rz=s*5)
        p.arms[s].box(L,s*X,17.48,.24,4.69,1.47,5.34,rz=s*5)
    p.body.box(L,-.16,20,-2.78,1.75,6.96,.61,rz=-23)
    p.body.box('moss',1,20.33,-3.01,2.42,6.51,.69,rz=31)
    p.cuffs(B,H,B)
    p.skirt.box('sage',.12,11.54,.09,9.24,3.24,6.65,rz=-5)
    purse(p.skirt,-4.44,10.93,-2.93,3.96)
    star(p.trim,1.2,17,-2.88,L,.78)
    roll(p.pack,0,19.16,5.71,16.75,3.03,B,L)
    roll(p.pack,0,13.91,5.32,10.79,1.52,G,'moss')
    for s in S:
        p.pack.box(B,s*3.48,20.98,1.34,1.21,3.95,8.91,rx=14)
        p.pack.box(H,s*3.54,21.86,4.2,1.39,1.62,7.12,rx=8)
    # A currycomb and reins hang independently from the fist.
    a=p.grip[1]
    a.box(B,X,Y,.24,.88,6.21,.87)
    a.box(H,X,Y+3.55,0,4.52,1.41,2.33)
    for j in range(5):a.box('straw',X-1.71+j*.87,Y+4.75,.05,.66,1.6+j%2*.34,1.97)
    r=a.joint('reins',X,Y,.28)
    for j in range(2):
        z=-1.28-j*.79
        r.path(B,[(X-1,Y,z),(X-.31,Y+1.62,z),(X+1.4,Y+.87,z),(X+2.69,Y-5.31-j*2,z),
                  (X+.92,Y-7.52-j*2,z),(X-1.35,Y-6.76-j*2,z),(X-1.93,Y-4.11,z),(X-1,Y,z)],.5)
        r.hoop(M,X+2.3,Y-5-j*2,z-.22,.85,.34,.41,8)
    p.motion.append(('reins',(5,7,3.2),.24))
    m=Motion(p,hold(19,66,-6,out=18,reach=-13),hold(6,126,88,reach=14,out=24,swing=29),
             torso=(-5,9,-4),look=(7,-9,4),pace=.97,greet='nod',step=26,phase=.44)
    a=m.work(4.02)
    m.arms(a,1,{.14:hold(21,67,10,reach=21,out=18),.31:hold(42,64,-28,reach=25),
                  .47:hold(21,48,0,reach=26),.61:hold(26,56,-18,out=36),.76:hold(21,74,1,out=34)})
    m.arms(a,-1,{.19:hold(39,71,112,reach=38,swing=26),.31:hold(42,56,92,reach=62),
                 .44:hold(41,49,71,reach=67),.52:hold(38,62,89,reach=52),.72:hold(26,79,77,reach=14)})
    a.rot('reins',{0:(0,0,0),.17:(6,8,29),.36:(28,-8,11),.55:(-16,1,-24),.72:(9,4,12),1:(0,0,0)})
    m.turn(a,'head',{.24:(-24,-14,4),.4:(-13,6,-3),.6:(-13,-19,0),.88:(8,17,-4)})
    m.soften(a)
    return p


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


def emissary():
    p=Person("emissary",4,'cloud','berry','violet','indigo',width=.98,age=True,face=17,eye='violet',brow=19,smile=-1)
    h=p.head
    glasses(p)
    for s in S:
        for j in range(3):
            barrel(h,4.86*s,26.18+j*1.49,.69,'cloud',3.25-j*.27,1.93)
        h.box(G,s*4.71,25.53,-1.28,.53,3.77,.47)
        star(h,s*4.71,23.81,-1.29,'gem',.86)
    brim(h,'indigo',31.43,5.67,2)
    brim(h,G,30.52,5.75,.68)
    a=p.head
    a.box('indigo',-.82,34.57,.51,8.62,6.7,7.9,rz=16)
    a.box('indigo',-4.14,36.48,.42,5.04,4.73,6.12,rz=39)
    a.box('indigo',-6.37,34.59,.2,2.77,3.69,2.88,rz=-20)
    star(a,.52,33.6,-4.16,'lantern',1.79)
    for t in (0,45):a.box(G,.52,33.61,-4.42,.53,5.26,.45,rz=t)
    tassel=a.joint("hatband",-6.64,33.51,.2)
    tassel.box(M,-6.65,32.17,.18,.36,3.2,.42)
    tassel.box(G,-6.63,30.39,.16,1.11,1.19,1.24)
    tassel.box('straw',-6.65,28.71,.19,1.61,2.11,1.45)
    p.motion.append(('hatband',(7.22,4.21,8.44),.4))
    p.robe('berry',L,.95)
    p.skirt.box(L,.16,6.68,-4.07,3.12,11.08,.77)
    for s in S:
        p.skirt.box('indigo',s*3.24,6.83,-3.87,2.47,11.25,.83)
        p.skirt.box(G,s*2.14,6.72,-4.34,.53,11.32,.56)
        p.body.box(L,1.6*s,19.65,-3.21,1.43,4.1,.63,rz=s*21)
        p.body.box(G,3*s,17.97,-3.01,.53,9.02,.52,rz=s*9)
        p.arms[s].box('indigo',s*X,20.18,.21,4.59,5,5.38)
        p.arms[s].box(G,s*X,17.81,.22,4.68,.55,5.53)
        star(p.arms[s],s*X,19.94,-2.61,'gem',1.12)
    p.cloak('berry',G,21.74)
    for j in range(3):
        star(p.cape,0,19-j*6.89,4.38+j*1.22,'lantern',2.06-j*.26)
    p.scarf(L)
    p.cuffs('indigo',L,'violet')
    scroll(p,1)
    m=Motion(p,hold(14,65,-23,reach=14,out=17,roll=-20),hold(4,86,86,reach=60,swing=23,out=6),
             look=(6,-6,-3),torso=(3,12,1),pace=1.23,step=16,phase=.27)
    a=m.work(5.4)
    m.turn(a,'head',{.15:(-11,-17,3),.37:(-13,5,0),.48:(0,14,-3),.61:(-3,12,1),.87:(4,-8,0)})
    m.arms(a,1,{.11:hold(31,86,-22,reach=35),.31:hold(29,73,-26,reach=31),
                .6:hold(31,65,-42,reach=12,out=14),.67:hold(42,19,-40,reach=15,out=10),.84:hold(35,26,-24,out=17)})
    m.arms(a,-1,{.11:hold(26,75,73,reach=49),.4:hold(33,92,121,reach=36,swing=27),
                 .54:hold(38,98,138,reach=38,swing=21),.77:hold(-6,61,79,out=8)})
    m.soften(a)
    return p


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


def caravaneer():
    p=Person('caravaneer',5,'coal',L,H,'chestnut',face=15,width=1.16,smile=1,eye='coal')
    p.locks()
    beard(p)
    h=p.head
    for s in S:
        earring(h,s)
        p.skirt.box(L,s*2.41,10.41,.14,5.39,6.61,6.75,rz=s*5)
        p.skirt.box('straw',s*2.58,7.3,.14,5.63,1.3,6.8,rz=s*5)
    brim(h,'ochre',32.04,5.83,3.05)
    brim(h,C,33.53,5.57,1.52)
    brim(h,'straw',34.5,5.23,1.86)
    brim(h,'ochre',35.66,4.03,1.34)
    for s in S:
        h.box('straw',2.12*s,31.47,-4.94,6.27,2.02,1.39,rz=-s*19)
        h.box('ochre',2.27*s,32.92,-4.89,6.44,1.34,1.58,rz=-s*19)
        h.box('ochre',4.74*s,32.1,-.61,1.11,3.04,7.49,rx=16)
    h.box(C,2.79,34.64,-4.23,1.48,3.81,2.76,rz=21)
    star(h,2.53,33.61,-5.79,'glass',.91)
    p.stash()
    p.cuffs(L,B)
    shawl(p,'sea',L,True)
    b=p.body
    b.box(H,.17,17.76,-4.41,1.82,14.02,1.21,rz=-42)
    b.box(M,.48,18.23,-5.12,2.23,1.91,.71,rz=45)
    b.box(B,0,13.74,-.18,10.68,2.27,7.19)
    b.box(M,0,13.61,-4.1,2.86,2.28,.72)
    b.box(B,0,13.61,-4.59,1.48,1.22,.51)
    purse(b,-4.28,11.84,-3.46,4.31)
    a=p.pack
    a.box(B,0,19.87,9.01,12.67,17.4,5.3)
    a.box(H,0,20.82,11.79,12.94,8.66,1.57)
    for j in range(3):roll(a,0,26.45+4.67*j,8.29,15.99-j*1.29,2.44,M,[C,H,B][j])
    for s in S:
        a.box('wood',s*6.84,21.9,7.86,1.21,22.17,1.26)
        a.box('straw',s*6.93,20.21,8.72,4.13,6.23,5.74,rz=s*4)
        a.box(B,s*7,22.11,8.72,4.38,.78,5.91,rz=s*4)
        a.box(B,s*7,17.62,8.72,4.46,.71,6.04)
        a.box(H,s*6.21,13.49,8.66,4.11,4.92,4.73)
        a.box(L,s*4.33,23.84,12.67,.89,19.82,1.12)
        a.box(G,s*4.33,19.82,13.42,1.84,1.72,.69)
    a=p.grip[1]
    a.path('wood',[(X,Y-12,-.33),(X,Y+10.56,-.33),(X+1.55,Y+13,-.34),
                   (X+4.56,Y+13,.01),(X+5.36,Y+10.71,0)],1.43)
    for y in (2,6,20):a.box(M,X,y,0,1.76,1.17,1.68)
    lantern(a,X+5.47,Y+10.34,-.46)
    p.motion.append(('lamp',(5.21,2,9.77),.26))
    m=Motion(p,hold(6,51,5,out=13,roll=-4),hold(23,92,79,out=9,reach=-11,swing=31),
             torso=(-9,2,3),look=(9,-3,-2),phase=.66,step=21,pace=1.1,greet='nod')
    a=m.work(5.15)
    m.arms(a,1,{.19:hold(32,67,-14,reach=-23,out=21,roll=-8),.41:hold(23,75,3,out=12,reach=14),
                .67:hold(13,68,-12,out=16),.81:hold(2,42,8,out=17)})
    m.turn(a,'head',{.16:(14,-31,3),.45:(6,18,0),.67:(0,36,-2),.79:(5,34,3)})
    m.turn(a,'body',{.15:(-4,-22,-3),.42:(-8,13,1),.64:(-9,23,2)})
    a.rot('lamp',{0:(0,0,0),.23:(13,0,14),.44:(-15,7,-23),.61:(12,9,12),.85:(-6,0,-6),1:(0,0,0)})
    m.soften(a)
    return p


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


def reedkeeper():
    p=Person('reedkeeper',6,'raven','sage','moss','indigo',brow=5,smile=1,face=6)
    h=p.head
    p.robe('sage',L,5.48)
    p.scarf('indigo','straw')
    p.cuffs('sage',L)
    p.locks()
    conical(p)
    beard(p,short=True)
    for s in S:
        p.body.box('indigo',s*1.56,17.02,-3.27,1.67,10.35,.95,rz=-s*26)
        for j in range(6):
            p.arms[s].box('straw' if j%3 else 'moss',s*(4.24+j*.87),
                20.71-j*.35,.28,1.04,5.12-j*.18,5.69,rz=s*29)
        p.body.box(L,s*3.34,17.81,-3.13,.94,10.67,.95,rz=s*17)
    p.body.box(B,0,13.77,-.25,9.6,2.16,7.41)
    p.body.box('straw',0,13.52,-4.12,9.68,1.16,.81,rz=6)
    purse(p.skirt,4.04,11.42,-3.23,4.02)
    a=p.pack
    basket(a,0,18.39,6.65,11.36)
    for j in range(5):
        x=-4.5+2.26*j
        a.box('moss' if j%2 else 'straw',x,25+j%2,6.61,.88,11.05+j%2*3.8,.77,rz=-x*4)
        a.box(B if j%2 else 'moss',x*1.34,30.54+j%2*2,6.71,1.48,3.27,1.46,rz=-x*5)
    catch=a.joint('catch',-5.08,22.21,5.21)
    fish(catch,-5.61,21.81,5.26)
    p.motion.append(('catch',(5,3,-8),.12))
    rod=p.grip[1]
    rod.path('wood',[(X,Y-13,-.32),(X,Y+6,-.32),(X+1,Y+14,-.55),
                     (X+3.55,Y+19,-.74),(X+8,Y+21.41,-1.21),(X+11.42,Y+19.66,-1.66)],1.11)
    for u in [-10,-5,2,5,10]:rod.box('straw',X+.44*(u==10),Y+u,-.28,1.47,.74,1.48)
    x=X+11.42
    bob=rod.joint('bob',x,Y+19.66,-1.66)
    bob.box(L,x,Y+9.45,-1.62,.19,20.51,.19)
    bob.box(W,x,Y+9.6,-1.61,1.12,3.2,1.11)
    bob.box(C,x,Y+10.31,-1.61,1.47,1.35,1.44)
    bob.box(B,x,Y+7.63,-1.59,.63,.87,.66)
    bob.hoop('iron',x+.76,Y-.61,-1.66,.74,.31,.3,6,180,385)
    p.motion.append(('bob',(4.73,3,-8.67),.51))
    m=Motion(p,hold(14,62,6,roll=-6,out=17),hold(7,17,21,out=11),torso=(-4,5,4),look=(6,-2,1),
             greet='wave',phase=.29,pace=.95)
    a=m.work(5.35)
    m.turn(a,'head',{.12:(-17,-23,6),.32:(8,-33,3),.46:(4,-28,3),.75:(-6,16,2)})
    m.arms(a,1,{.15:hold(22,46,-12,out=19),.28:hold(46,79,-4,out=17),
                .39:hold(65,59,-24,out=16),.46:hold(33,48,-48,out=18),
                .62:hold(24,46,-41,out=23),.85:hold(16,59,-21,out=15)})
    a.rot('bob',{0:(0,0,0),.24:(46,3,-13),.31:(58,4,-12),.44:(-6,4,13),.54:(5,-4,9),
                  .65:(74,-2,-8),.8:(23,3,7),.9:(7,0,-3),1:(0,0,0)})
    m.soften(a)
    return p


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


def cairnkeeper():
    p=Person('cairnkeeper',1,'chestnut','mist','mist',H,face=16,brow=-2,age=True)
    p.locks()
    p.cuffs('mist',L,B)
    p.robe('mist',L,5.71)
    beard(p)
    hood(p,'iron',L)
    p.cloak(C,B)
    shawl(p,C,'berry')
    p.scarf(L,'brass')
    purse(p.skirt,-3.82,11.32,-3.84,4.25)
    for s in S:
        p.arms[s].box(B,X*s,20.41,-2.88,4.44,.77,1.16)
        p.arms[s].box(B,X*s,20.41,-2.91,.81,4.26,1.22)
        p.arms[s].box('straw',X*s,19.43,-3.07,4.55,.37,1)
        for j in range(3):
            p.skirt.box(L,(1.66+1.39*j)*s,7.8+(-1)**j*.27,-3.97,1.59,.69,.56,rz=(-1)**j*s*36)
    star(p.trim,-3.68,21.63,-4.38,'lantern',1.43)
    for i in range(4):
        y=8.71+3.74*i
        p.cape.box('berry',0,y,7.86-.15*y,12.72-i,.91,1.18)
    for s in S:
        for x in (1.75,4.86):
            p.cape.box(B,s*x,14.12,5.89,.79,17.04,.77,rx=-11)
    scroll(p,-1,False)
    roll(p.pack,0,21,5.51,14.11,1.42,'straw',L)
    a=p.grip[1]
    dial(a,X,Y+2.56,-1.2)
    lid=a.joint("lid",X,Y+5.68,-1.2)
    lid.hoop(M,X,Y+8.51,-1.21,2.47,.81,.55,8,22.5,382.5)
    lid.box(G,X,Y+8.52,-1.21,4.06,4.07,.55)
    star(lid,X,Y+8.54,-1.54,'lantern',1.38)
    p.motion.append(('lid',(10,-2,0),.2))
    m=Motion(p,hold(18,65,21,reach=-11,out=21,roll=-9),hold(21,36,-12,out=12,roll=-28),
             look=(2,-11,-3),torso=(-5,9,2),free=0,step=25,phase=.51,greet='nod')
    a=m.work(5.7)
    m.arms(a,1,{.09:hold(31,77,52,reach=19),.23:hold(28,62,38,reach=29),
                .43:hold(26,63,19,reach=12,out=13),.78:hold(11,37,32,out=16)})
    m.turn(a,'head',{.14:(-16,-16,-3),.32:(-23,-12,0),.44:(8,29,3),.66:(5,-38,0),.81:(14,-39,-6)})
    m.turn(a,'body',{.24:(-11,-13,1),.51:(3,29,3),.82:(-2,-19,1)})
    a.rot("lid",{0:(0,0,0),.15:(13,0,0),.29:(-23,0,0),.66:(24,0,0),1:(0,0,0)})
    m.soften(a)
    return p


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


def kilnkeeper():
    p=Person('kilnkeeper',1,'copper',H,L,'iron',width=1.06,eye='moss',smile=1,face=7)
    p.locks()
    bun(p,-1.77,32.54,4.96,4.11,True)
    for s in S:
        h=p.head
        for j in range(3):
            h.box('copper',s*(4.18+j*.32),31-j*1.73,-3.11+j*.54,1.49,3.36,1.95,rz=26*s*(-1)**j)
        earring(h,s)
    p.hair.box('copper',-.55,34.97,0,2.05,4.93,1.65,rz=27)
    p.hair.box('copper',-1.28,36.97,0,3.32,2.01,1.67,rz=-17)
    goggles(p,32.4)
    sleeved(p,L)
    apron(p,H,B,10.24,3.25)
    p.cuffs(B,H,B)
    purse(p.skirt,-4.94,10.04,-2.93,4.1)
    for j in range(3):
        p.skirt.box('wood',-5.77+j,12.98,-3.26,.61,5.56,.81,rz=9*(1-j))
    for s in S:
        p.skirt.box('straw',1.19*s,8.26,-4.26,.92,4.74,.43,rz=-s*33)
        p.skirt.box(M,3.73*s,6.21,-4.28,.68,.67,.52)
    p.skirt.box('cinder',0,7.52,-4.39,1.56,1.78,.57,rz=45)
    a=p.grip[1]
    for s in S:
        a.path('iron',[(X+1.12*s,Y-4,-.85),(X-.42*s,Y+4,-.85),(X-2.19*s,Y+6.37,-.78),
                       (X-1.67*s,Y+8.97,-.78),(X-1.09*s,Y+9.76,-.76)],.77)
    a.box(M,X,Y+3.47,-1.21,1.61,1.52,1.22)
    a.box('coal',X,Y+8.2,-.71,3.29,2.95,3.31,rx=26,rz=19)
    a.joint('lit_coal',X,Y+8,0).box('cinder',X-.11,Y+8.57,-1.44,3.08,2.28,2.85,rx=-18,rz=6)
    for i in range(3):
        a.joint('lit_spark'+str(i),X,Y+9,-1.4).box('cinder',X-.84+i*.89,Y+9,-1.51,.63,.72,.63,rz=45)
    m=Motion(p,hold(21,64,-19,out=21,roll=-17),hold(-34,79,43,out=19,reach=-18,swing=42),
             torso=(-2,-11,-3),look=(1,21,4),step=29,pace=.88,greet='wave',phase=.16)
    a=m.work(3.8)
    m.arms(a,1,{.19:hold(31,76,-29,out=23),.23:hold(28,59,-36,out=18),
                .37:hold(33,74,-28,reach=16),.59:hold(31,66,-19,reach=28),
                .74:hold(43,49,-46,reach=13),.81:hold(12,23,-72,out=18)})
    m.turn(a,'head',{.19:(-13,-19,-3),.46:(-9,-15,0),.63:(-1,-12,7),.81:(-21,-18,0)})
    m.turn(a,'body',{.21:(-12,6,-7),.5:(3,-10,1),.81:(-13,14,6)})
    for i in range(3):
        t=.3+.157*i
        a.move('lit_spark'+str(i),{0:(0,0,0),t:(0,0,0),t+.13:((1-i)*3.71,6.88,1.75),
                             t+.22:((1-i)*6.22,8.7,3),t+.225:(0,0,0),1:(0,0,0)})
    m.soften(a)
    return p


def belowkeeper():
    p=Person('belowkeeper',4,'cloud','violet','indigo','indigo',
             dyes={'skin':'563450 8c5f79 b893a8 e1c8c7 eaddd4'},eye='wisp',brow=-4,face=2)
    p.locks(-1)
    hood(p,'indigo','mist',19)
    p.robe('indigo','mist',.91)
    p.cloak(I,'violet',21.2)
    shawl(p,'indigo','mist')
    p.cuffs('violet','mist')
    p.scarf('indigo','wisp')
    for s in S:
        a=p.arms[s]
        a.box('violet',s*X,15.41,1,4.46,8.01,4.68,rx=-16)
        a.box('mist',s*X,11.64,1.96,4.64,1.11,4.88,rx=-16)
        a.box('indigo',s*X,19.85,-2.66,2.38,2.51,.76,rz=45)
        p.body.box('mist',s*2.56,17.51,-2.91,.62,7.85,.7,rz=-s*17)
        p.skirt.box('violet',s*2.94,6.52,-3.86,2.86,10.53,.53)
        p.skirt.box('mist',s*3.21,3.66,-4.36,.63,4.51,.47,rz=s*31)
        p.skirt.box('mist',s*1.13,4.03,-4.36,.63,5.15,.47,rz=-s*19)
        star(p.skirt,2.26*s,5.87,-4.33,'wisp',.76)
    for j in range(2):
        x=-4.46+j*2.12
        bottle=p.body.joint('phial'+str(j),x,13.87,-4.72)
        bottle.hoop(G,x,12.93,-4.72,.91,.29,n=8)
        bottle.box(M,x,11.45,-4.78,1.43,1.28,1.35)
        bottle.box('glass',x,9.75,-4.7,1.86,3.58,1.71)
        bottle.box('wisp',x,9.89,-5.31,1.42,2.33,.77)
        p.motion.append(('phial'+str(j),(5,5.3,5.08),.28*j))
    glow=p.head.joint('lit_wisp',-5.11,30.43,.17)
    glow.path('wisp',[(-5.68,30.42,.19),(-8.21,31.17,.19),(-8.91,33.31,.2),
                      (-6.01,35.76,.31),(-5.82,37.31,.36),(-7.32,38.67,.46)],1.19)
    glow.box('glass',-7.54,32.64,.35,2.91,2.53,2.37,ry=26,rz=23)
    glow.box('wisp',-7.52,32.81,-.53,2.29,2.48,1.41,rz=30)
    for j in range(2):
        glow.box(G,-6.83+j,28.24,.34,.35,4.83,.47)
        glow.box('silver',-6.83+j,25.82-j*.38,.35,.66,2.24,.61)
    p.motion.append(('lit_wisp',(5.1,11,12),.3))
    a=p.grip[1]
    a.box('silver',X,Y+.27,0,1.03,13.01,1.04)
    a.box(B,X,Y,0,1.19,6.21,1.12)
    a.box(G,X,Y-5.84,0,1.92,1.72,1.92)
    a.box('wisp',X,Y-7.38,0,1.76,2.63,1.64,ry=34)
    for s in S:
        a.path('silver',[(X,Y+5.77,0),(X+2.16*s,Y+8,0),(X+2.16*s,Y+16.44,0)],.96)
        a.box('wisp',X+2.16*s,Y+16.43,0,1.12,1.44,1.2)
    m=Motion(p,hold(21,29,-16,roll=-14,out=17),hold(19,41,84,out=32,reach=-19),
             torso=(1,3,1),look=(4,-8,-8),step=13,phase=.14,breath=5.55,greet='nod')
    a=m.work(6.42)
    m.arms(a,1,{.21:hold(12,48,-29,roll=-23,out=27),.36:hold(39,56,-12,reach=18),
                .39:hold(29,66,1,reach=29),.66:hold(33,46,-2,reach=4),.8:hold(16,27,-18,out=23)})
    m.arms(a,-1,{.21:hold(11,71,109,reach=19),.36:hold(41,79,95,reach=36,swing=14),
                 .39:hold(71,23,88,reach=43),.66:hold(47,38,76,out=25),.81:hold(34,46,91,out=51)})
    m.turn(a,'head',{.17:(-6,-21,3),.38:(-15,-14,5),.59:(16,-4,7),.82:(6,12,11)})
    a.move('lit_wisp',{0:(0,0,0),.28:(-2.13,.41,0),.41:(-2.58,4.91,2),.83:(-3.11,1.26,0),1:(0,0,0)})
    m.soften(a)
    return p


PEOPLE=(cook,stablemaster,emissary,caravaneer,reedkeeper,cairnkeeper,kilnkeeper,belowkeeper)


def write(g):
    for draw in PEOPLE:draw().rig.write(g)
