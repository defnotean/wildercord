"""Oathhold workwear and civic dress. Geometry stays attached to individual
fingers, elbows, shoulders and packs while the shifts and errands run.
Each occupation has four cuts. Fabric, trim, hair, eye and skin dyes are
selected independently from a single sheet by the saved citizen record.
"""
from math import cos,radians,sin
from folk_art import Person, HAND as X, S, SWATCH, SKINS, purse, star, roll, brim
from folk_motion import Motion,hold,say
from folk_palette import weave
from folk_inns import (Y,H,B,G,I,L,C,W,M,apron,sleeved,beard,bun,barrel,
                       earring,conical,fish,scroll,basket,glasses,shawl)
from folk_blossoms import flower,knot,sleeves


A='doublet'
F='facing'
K='tresses'
U='indigo'
D='iron'
E='iris'
P='blossom'
CLOTH=(
    ('guild_receptionist','copper','blue','indigo'),
    ('guild_master','silver','indigo','blue'),
    ('blacksmith','blond','hide','belt'),
    ('alchemist','coal','moss','sage'),
    ('baker','chestnut','white','blue'),
    ('clothier','raven','berry','mulberry'),
    ('fishmonger','copper','sage','blue'),
    ('scholar','raven','indigo','violet'),
    ('banker','coal','jade','moss'),
    ('arena_promoter','chestnut','carmine','berry'),
    ('artisan','copper','hide','blue'),
    ('cleric','silver','white','sea'),
    ('watchman','coal','indigo','blue'),
    ('sweeper','copper','sage','moss'),
    ('townsfolk','coal','ochre','indigo'),
    ('noble','silver','mulberry','berry'),
)
TIME=(4.61,5.19,3.06,4.38,4.73,3.58,5.62,4.92,4.03,4.91,3.87,6.73,5.24,3.16,4.54,5.47)


def choices(color,opts):
    names=[color]+[k for k in opts if k!=color]
    return tuple(SWATCH[k] for k in names[:4])


def citizen(i,v,*,brow=1,smile=1,age=False,width=1,shirt=L,boots=U,hair='short',bearded=False):
    name,dye,body,face=CLOTH[i]
    woman=v%2
    alt=v>1
    if alt:
        dye=('chestnut','grey','coal','blond','raven')[i%5]
    # Vary the shades within the livery of each profession.
    colors=choices(body,{
        'blue':('indigo','sea','violet'),
        'indigo':('violet','blue','sea'),
        'hide':('belt','brass','chestnut'),
        'moss':('jade','sage','sea'),
        'white':('paper','mist','grey'),
        'sage':('moss','sea','mist'),
        'berry':('mulberry','carmine','violet'),
        'carmine':('berry','ochre','mulberry'),
        'jade':('moss','sea','blue'),
        'ochre':('berry','moss','blue'),
        'mulberry':('indigo','berry','violet'),
    }[body])
    swatches={
        'skin':(0,tuple(SKINS[n] for n in (3,6,5,7))),
        K:(2,choices(dye,('chestnut','grey','raven','blond') if i%2==0 else
                             ('chestnut','copper','raven','silver'))),
        A:(4,colors),
        F:(6,choices(face,('indigo','berry','sea','sage') if i%2==0 else
                           ('indigo','mist','violet','moss'))),
        E:(8,choices('chestnut',('sea','blue','brass')))
    }
    p=Person('city_'+name+('_'+str(v) if v else ''),3,K,A,shirt,boots,
             width=width+(.07 if alt else -.01)-.036*woman,
             eye=E,brow=brow+(3 if alt else -1),age=age or alt and i%2==0,
             smile=smile,face=7*i+v,dyes={k:m[1][0] for k,m in swatches.items()})
    p.swatches=swatches
    p.trade=i
    p.fold=v
    p.cut=v
    h=p.head
    p.locks(-1 if alt else 1)
    if alt:
        h.box(K,-2.76,29.81,-4.45,2.34,3.21,1.39,rz=-22)
        p.hair.box(K,-3.81,28.23,-3.76,1.13,4.37,1.43,rz=-14)
        p.hair.box(K,2.57,30.57,-4.46,3.82,1.51,1.21,rz=13)
        for j in range(4):
            p.face.box('chestnut',1.91+j*.56,26.34-.41*(j%2),-4.29,.24,.28,.24)
    if hair=='curl':
        for s in S:
            for j in range(5 if woman else 3):
                p.hair.box(K,(3.53+(j%2)*1.11)*s,31.69-j*1.87,-3.57+.86*j,
                           2.73,2.49,2.83,rx=24,ry=13,rz=(-1)**j*31)
            p.hair.box(K,s*1.35,31.37,-4.23,2.64,2.61,1.81,rz=s*21)
    if bearded and not woman:
        beard(p,short=alt,curled=alt and i!=6)
    if woman:
        for s in S:earring(h,s,4.87,25.26,-1.56)
        if not alt and hair in ('curl','bun'):
            bun(p,2.03,29.72,4.19,2.73,hair=='curl')
        if hair!='short':
            for side in ([1,-1] if alt else [1]):
                braid=h.joint('braid'+str(1+side),3.29*side,27.86,3.52)
                for j in range(6):
                    braid.box(K,side*(3+(-1)**j*.49),27.18-j*1.69,4.25+j*.41,
                              3.07-j*.17,2.66,2.91-j*.16,rz=30*(-1)**j)
                braid.box(F,side*3.14,17.64,6.41,2.84,1,2.44)
                braid.box(K,side*3.14,16.07,6.74,2.38,2.51,2.27,rz=6*side)
                p.motion.append((braid.name,(9,4,7),.12*side))
        p.body.box(F,0,19.14,-2.83,7.53,3.16,.84)
        for s in S:p.body.box(A,s*2.26,20.08,-3.21,1.28,6.02,.76,rz=-24*s)
    if alt and not woman:
        h.box(K,0,25.32,3.54,8.57,4.09,3.07)
        p.hair.box(K,3.44,29.32,-4.16,1.21,3.48,1.64,rz=-24)
        if not bearded:
            h.box(K,0,23.62,-3.77,2.61,1.29,1.23)
            earring(h,1)
    return p


def finish(p,m,a):
    from folk_gallery import gallery
    from folk_errands import journey
    m.soften(a)
    gallery(p,m)
    journey(p,m)
    if p.trade==10:
        # The repair crews swing exactly on the live work timer.
        a=m.work(.8,'repair')
        m.arms(a,1,{.23:hold(61,82,17,out=28),.39:hold(72,83,34,out=21),
                    .57:hold(57,18,-87,out=9,reach=21),.69:hold(51,24,-73,reach=16)})
        m.turn(a,'body',{.32:(5,14,3),.56:(-24,-21,-3),.71:(-17,-15,-2)})
        m.turn(a,'head',{.4:(-16,-9,7),.58:(-8,3,0)})
        m.soften(a)
    return p


def clothes(p,length=6,lining=F,buttons=True,wide=False):
    p.robe(A,lining,length)
    b=p.body
    b.box(A,0,20,-.53,p.width*8.71,5.71,5.19)
    b.box(W,0,21.65,-2.67,3.31,3.61,1.71)
    for s in S:
        b.box(lining,s*2.05,20.63,-3.37,2.04,6.39,1.04,rz=-21*s)
        b.box(G,s*1.47,20.62,-3.94,.37,6.11,.38,rz=-21*s)
        p.skirt.box(lining,s*3.29,(length+12.73)*.5,-3.84,1.48,12.54-length,1.06,rz=s*12)
        if wide:
            p.skirt.box(A,s*5.13,(length+12.41)*.5,-.19,2.63,12.56-length,7.76,rz=s*15)
        if buttons:
            for j in range(3):p.trim.box(G,s*.97,18.41-j*1.68,-3.51,.59,.67,.54,rz=s*17)
        p.arms[s].box(A,s*X,20.49,.01,4.51,5.16,5.24,rz=s*3)
        p.arms[s].box(lining,s*X,17.92,.01,4.69,.87,5.36,rz=s*4)
    b.box(B,0,13.66,-.16,9.33*p.width,1.89,7.16)
    b.box(G,0,13.66,-3.91,2.74,2.03,.49)
    b.box(H,0,13.66,-4.21,1.61,1.06,.37)


def feather(h,x,y,z,mat,angle,unit=1):
    for j in range(6):
        for s in S:
            a=radians(angle)
            u=(.84-.11*j)*unit*s
            t=(1.34+j*1.17)*unit
            h.box(mat,x+u*cos(a)-t*sin(a),y+u*sin(a)+t*cos(a),z,
                  (1.31-j*.12)*unit,2.19*unit,.77*unit,rz=angle-33*s)
    h.box(L,x,y+3.54*unit,z-.34,.34*unit,8.45*unit,.46*unit,rz=angle,pivot=(x,y,z))


def codex(a,x,y,z,mat,w=6.04):
    a.box(L,x,y,z,w-.27,6.94,2.01)
    for s in S:a.box(mat,x,y,z+s*1.13,w,7.26,.49)
    a.box(mat,x-w*.5,y,z,.78,7.26,2.91)
    for j in [-2,0,2]:
        a.box(G,x-w*.5,y+j,z,.96,.42,3.06)
    star(a,x,y,z-1.38,mat,1.62)


def flask(h,x,y,z,mat):
    h.box(mat,x,y,z,2.78,2.83,2.68)
    h.box('glass',x,y+1.51,z,1.61,1.38,1.58)
    h.box('silver',x,y+2.18,z,2.21,.66,1.94)
    h.box(H,x,y+2.82,z,1.46,.94,1.48)
    h.box(W,x-.67,y+.46,z-1.35,.51,1.17,.29)


def desk(v=1):
    p=citizen(0,v,brow=-6,hair='curl')
    clothes(p,4.79 if v%2 else 7.36,wide=v%2)
    p.cuffs(L,W)
    a=p.head
    knot(a,1.83,28.61,5.41,A,1.21,-1)
    p.skirt.box(W,0,9.98,-4.02,6.36,6.28,.77)
    p.skirt.box(A,0,10.51,-4.56,4.31,5.44,.68)
    p.skirt.box(G,0,8.11,-4.83,4.36,.51,.53)
    shawl(p,A,G)
    p.body.box(G,0,20.43,-4.07,3.29,3.46,.76,rz=16)
    star(p.body,0,20.42,-4.61,A,1.59)
    purse(p.skirt,-4.31,11,-2.21,3.26)
    flask(p.skirt,4.69,11.36,-3.32,'gem')
    a=p.grip[1]
    for s in S:
        a.box(L,X+s*2.51,Y+2.13,-1.02,5.44,5.16,1.72,rx=19,ry=-s*14)
        a.box(F,X+s*2.58,Y+2.39,-2.08,5.66,5.46,.69,rx=18,ry=-s*14)
        star(a,X+s*2.69,Y+2.41,-2.71,'brass',1.08)
        a.box(G,X+s*4.99,Y+4.48,-.61,1.04,1.07,1.09,ry=-s*14)
    a.box(H,X,Y+2.16,-2.67,.89,5.51,1.06,rx=17)
    a=p.grip[-1]
    a.box(I,-X,Y+.43,-.96,.58,6.56,.59,rz=17)
    feather(a,-X-.77,Y+2.81,-.96,W,19,1.22)
    a.box('gem',-X-4.06,Y+12.04,-1,.78,1.72,.87,rz=23)
    m=Motion(p,hold(17,64,0,out=23,turn=7),hold(28,71,-12,out=21,reach=-4),
             free=0,greet='nod',look=(5,4,-5),torso=(1,7,1),step=21,phase=.34)
    a=m.work(TIME[0])
    m.arms(a,1,{.15:hold(29,61,14,reach=29),.67:hold(33,64,12,reach=37),.78:hold(28,70,7,reach=21)})
    m.arms(a,-1,{.18:hold(42,68,3,reach=31),.32:hold(51,57,27,reach=44,swing=17),
                 .39:hold(52,58,21,reach=39,swing=7),.44:hold(54,61,27,reach=41,swing=11),
                 .62:hold(48,61,27,reach=34,swing=4),.76:hold(24,68,5,reach=13)})
    m.turn(a,'head',{.19:(-18,-23,4),.41:(-19,-9,1),.56:(-16,-16,5),.7:(-18,3,7),.86:(9,15,3)})
    return finish(p,m,a)


def master(v=0):
    p=citizen(1,v,brow=9,smile=0,age=True,width=1.09,hair='plait',bearded=True)
    clothes(p,4.21)
    p.cuffs(A,G,B)
    p.cloak(A,G,19.27)
    for s in S:
        p.arms[s].box(A,X*s,21.03,.09,6.04,3.91,6.87,rz=12*s)
        p.arms[s].box(G,X*s,19.07,.14,6.29,.68,7.02,rz=12*s)
        for j in range(4):
            p.arms[s].box(W,(3.89+1.55*j)*s,23.26-j*.51,.06,
                          2.71,2.32-j*.15,6.48-j*.32,rx=11*j,rz=-s*(8+j*6))
        p.skirt.box(G,4.29*s,9.31,-4.27,.64,9.83,.57,rz=7*s)
        p.skirt.box(G,s*4.64,5.05,-4.08,2.51,.77,.63,rz=15*s)
        p.trim.box(H,s*2.26,17.64,-3.87,1.53,7.03,1.21,rz=-29*s)
        p.trim.box(G,s*2.46,17.91,-4.49,1.83,2.13,.41,rz=-29*s)
    p.head.box(W,-.3,30.83,-4.62,4.9,2.34,1.41,rz=13)
    p.head.box(K,2.37,30.51,-4.77,3.18,2.96,1.16,rz=31)
    if v==0:
        q=p.head.joint('knot',0,24,-4.23)
        for j in range(4):
            q.box(K,.24*(-1)**j,23.93-j*1.38,-5.4-j*.23,3.83-j*.48,2.43,2.41,rz=17*(-1)**j)
        q.box(G,0,19.61,-6.35,2.71,1.08,2.8)
        q.box(K,0,18.4,-6.59,2.46,2.11,2.11)
        p.motion.append(('knot',(4,6,5),.13))
    p.skirt.box(L,-2.01,11.24,-4.69,3.32,6.32,.86,rz=-9)
    p.skirt.hoop(C,-1.84,12.24,-5.31,1.06,.84,.69,8)
    p.skirt.box('berry',-1.84,12.24,-5.34,1.61,1.66,.76)
    a=p.grip[1]
    a.box('wood',X,Y-1.44,-1,1.23,28.52,1.26)
    for y in [-14.94,-8,5.4,12]:a.box(G,X,Y+y,-1,1.84,1.48,1.81)
    a.hoop(G,X,Y+16.18,-1,3.66,1.37,2.31,n=8)
    a.box(G,X,Y+19.89,-1,2.42,1.13,2.53)
    star(a,X,Y+16.19,-.98,'lantern',1.91)
    for s in S:
        a.box(F,X+s*1.16,Y+7.58,-.77,1.51,6.19,.72,rz=9*s)
        a.box(G,X+s*1.22,Y+4.62,-.81,2.39,.91,.86,rz=19*s)
    scroll(p,-1)
    m=Motion(p,hold(13,53,-4,out=25,roll=-4),hold(9,31,-44,out=9,roll=-18),
             free=0,greet='nod',look=(7,-6,0),torso=(1,-12,-2),pace=1.17,step=14,phase=.45)
    a=m.work(TIME[1])
    m.arms(a,1,{.29:hold(17,62,-1,out=24),.36:hold(6,39,0,out=23),.46:hold(9,49,-2,out=25)})
    m.arms(a,-1,{.19:hold(31,56,-26,out=28),.48:hold(41,66,-12,out=14,reach=31),
                 .71:hold(41,81,-22,out=19,reach=23)})
    m.turn(a,'head',{.23:(12,-17,-4),.39:(-5,-7,1),.62:(-14,16,2),.83:(4,23,-4)})
    m.turn(a,'body',{.24:(6,-6,3),.4:(-6,6,-3),.69:(-4,-8,3)})
    say(a)
    return finish(p,m,a)


def hammer(a,x,y,w=1,wood='wood'):
    a.box(wood,x,y+3.41,-1.07,1.73*w,15.43,1.71*w)
    for u in (-3,2,6):
        a.box(B,x,y+u,-1.07,2*w,.67,1.94*w)
    a.box(D,x,y+8.56,-1.13,4.22*w,3.94*w,7.03*w)
    for s in S:
        a.box('mist',x,y+8.56,-1.13+s*3.47*w,3.97*w,3.63*w,1.18*w)
        a.box(M,x+2.23*w,y+8.57,-1.11,.47,1.16*w,1.16*w,rz=44)
    a.box(M,x,y+10.54*w,-1.11,1.16,.51,1.53)


def smith(v=0):
    p=citizen(2,v,brow=13,smile=1,width=1.12,hair='bun',bearded=True,boots=B)
    p.cuffs(H,B,'coal')
    apron(p,A,F,n=3.64)
    sleeved(p,L)
    h=p.head
    h.box(K,0,31.72,-4.31,6.43,2.43,1.71,rz=16)
    bun(p,-.46,33.1,2.06,2.73)
    if not v:
        for s in S:
            for j in range(4):
                h.box(K,2.26*s+.28*(-1)**j,24.61-j*1.56,-4.97-.13*j,
                      1.76,1.83,2.11,rz=(-1)**j*31)
            h.box(G,2.26*s,19.11,-5.43,2.04,.95,2.14)
    for s in S:
        p.fore[s].box('skin',X*s,15.8,.14,3.61,2.31,4.02)
        p.fore[s].box(F,X*s,14.61,-.16,4.36,2.06,4.44)
        p.legs[s].box(B,s*2.09,6.11,.08,3.91,1.81,4.29)
        p.legs[s].box(M,s*2.09,5.81,-2.16,1.41,.94,.44)
        p.skirt.box(F,s*3.91,8.28,-4.01,.61,8.92,.81)
    p.body.box(B,0,18.81,-3.81,1.48,11.32,.81,rz=43)
    p.trim.box(M,.31,18.49,-4.43,2.36,2.34,.48,rz=44)
    p.trim.box(B,.31,18.49,-4.74,1.43,1.51,.43,rz=44)
    for j in range(11):
        x=(j*7%13-6)*.65
        p.skirt.box(M if j%2 else H,x,4.78+j%4-.22*x,-4.36,.64,.53,.28,rz=j*13)
    purse(p.skirt,4.91,11.81,-1.45,3.76)
    a=p.skirt
    a.box(L,5.34,9.14,-3.04,2.07,7.19,1.06,rz=7)
    a.hoop(D,4.71,12.57,-3.84,1.01,.71,.78,8)
    for s in S:
        a.beam(D,(4.77,12,-3.89),(4.78+s*.96,7.17,-4.04),.44,.63)
    hammer(p.grip[1],X,Y,1.18)
    m=Motion(p,hold(27,97,45,out=29,roll=-7),hold(26,61,31,reach=42,out=24),
             torso=(2,14,4),look=(11,-14,-4),phase=.16,greet='nod',pace=.98)
    a=m.work(TIME[2])
    m.arms(a,1,{.13:hold(53,99,39,out=25),.24:hold(74,83,33,out=21),
                .34:hold(55,14,-76,out=15,reach=25),.39:hold(47,29,-58,reach=26),
                .58:hold(63,81,23,out=31),.69:hold(51,19,-74,out=14,reach=19),
                .77:hold(45,25,-62,reach=14),.93:hold(24,79,22,out=24)})
    m.arms(a,-1,{.25:hold(3,23,-14,out=26),.42:hold(-13,12,0,out=37),
                 .61:hold(3,23,5,out=23),.8:hold(-10,21,-4,out=31)})
    m.turn(a,'body',{.21:(7,25,7),.34:(-28,-21,-7),.4:(-22,-17,-5),
                     .59:(9,21,4),.69:(-24,-18,-7),.81:(-16,-14,-5)})
    m.turn(a,'head',{.27:(-18,-11,4),.37:(-1,16,3),.59:(-19,-12,-4),.71:(-1,11,3)})
    return finish(p,m,a)


def herb(v=1):
    p=citizen(3,v,hair='curl',brow=-4)
    p.robe(L,W,2.61 if v%2 else 6.13)
    p.cuffs(W,L)
    p.cloak(A,F,15.41)
    shawl(p,A,G)
    h=p.head
    h.box(F,.31,31.21,.48,10.06,2.7,10.18,rz=14)
    h.box(A,1.23,32.74,1.11,9.64,2.46,9.78,rz=-5)
    h.box('sage',2.44,32.31,4.56,7.32,5.38,5.33,rx=-12,rz=22)
    h.box(A,3.14,29.41,5.31,5.36,4.48,3.16,rz=21)
    flower(h,4.67,30.63,-3.63,1.03,'gem')
    spray=h.joint('sprig',4.61,30,-2.47)
    for j in range(6):
        spray.box('gem' if j<4 else 'moss',5.16+j*.22,29.66-j*1.23,-1.92,1.21,1.56,1.21,rz=34*(-1)**j)
    p.motion.append(('sprig',(11,9,6),.33))
    for s in S:
        p.body.box(A,s*2.42,17.43,-2.71,2.39,10.54,1.44,rz=-s*11)
        p.skirt.box(A,s*2.64,8.66,-3.6,4.97,7.31,1.12,rz=s*23)
        p.skirt.box(F,2.89*s,6.01,-3.88,5.24,1.21,1.39,rz=s*23)
        p.trim.box(B,s*2.93,17.16,-3.81,.89,7.59,.77,rz=s*16)
        p.arms[s].box(W,X*s,19.13,0,4.37,6.14,4.71)
    p.body.box(B,0,13.64,-.37,9.37,2.03,7.46)
    purse(p.skirt,-4.28,11.41,-2.87,3.37)
    for j in range(2):
        flask(p.skirt,4.44-2.66*j,10.91,-4.31,'jade' if j==0 else 'gem')
    basket(p.pack,1.17,18.76,6.48,10.07)
    for j in range(7):
        x=(j-2)*1.61
        a=p.pack
        yy=26.97+j%3
        a.beam('moss',(x*.61,21,6.39),(x*1.38,yy,7.39),.51)
        a.box('sage',x*.97,yy-1.37,6.47,1.69,3.36,1.77,rz=-x*8)
        flower(a,x*1.29,yy,7.71,1.17,'gem' if j%2 else P)
    a=p.grip[1]
    for j in range(4):barrel(a,X,Y+1.67+j*.91,-.67,'mist' if j==3 else D,4.44+j*.88,.97)
    barrel(a,X,Y+4.88,-.67,'moss',5.72,.37)
    a.box(L,X+.28,Y+6.93,-.41,1.28,5.93,1.33,rz=-17)
    a=p.grip[-1]
    a.box('moss',-X,Y+2.17,-1,.59,7.53,.58,rz=17)
    for s in S:
        for j in range(2):
            a.box('sage',-X-1.21+s*(1.23+j*.47),Y+6.41-j,-1.12,1.38,3.27,.91,rz=s*(44+27*j))
            flower(a,-X-1+s*1.69,Y+4.24-j*1.66,-1.17,.83-j*.21,'gem')
    m=Motion(p,hold(18,62,-1,out=13,reach=26),hold(29,79,1,out=23,roll=-13),
             look=(1,11,4),torso=(-1,-11,1),phase=.51,step=19,free=0)
    a=m.work(TIME[3])
    m.arms(a,-1,{.21:hold(51,66,-2,out=27),.31:hold(53,72,1,out=12),
        .48:hold(29,51,-14,out=15,reach=21),.62:hold(42,63,-16,out=13,reach=18),.79:hold(27,51,1,out=19)})
    m.arms(a,1,{.28:hold(23,63,-1,reach=27),.61:hold(32,67,3,reach=31),.79:hold(25,61,0,reach=23)})
    m.turn(a,'head',{.23:(6,28,-7),.42:(-11,11,5),.58:(-16,-8,4),.77:(-5,-4,-6),.88:(1,11,9)})
    return finish(p,m,a)


def baker(v=1):
    p=citizen(4,v,brow=-8,hair='plait',width=1.09,bearded=True,boots='chestnut')
    p.robe(F,L,2.11 if v%2 else 5.81)
    p.cuffs(W,L)
    apron(p,A,F,10.37,4.3)
    h=p.head
    h.box(A,.31,32.39,.71,9.93,3.76,9.17,rx=9,rz=12)
    h.box(A,1.01,31.09,3.64,10.54,6.11,6.61,rx=-12,rz=21)
    h.box(W,.65,31.89,-3.28,9.39,2.81,2.66,rx=-13,rz=2)
    knot(h,.33,28,6.83,F,1.04,-1)
    for s in S:
        p.arms[s].box(A,X*s,19.07,.37,5.07,5.72,5.97,rz=s*4)
        p.arms[s].box(W,X*s,17.46,.37,5.42,1.58,6.31,rz=9*s)
        p.skirt.box(G,s*2.03,4.86,-4.58,3.83,.47,.31)
        p.skirt.box(G,s*3.92,9.26,-4.39,.43,8.07,.41)
    a=p.skirt
    a.box(M,0,7.88,-4.44,.46,4.66,.36)
    for j in range(3):
        for s in S:a.box('straw',s*.75,7.81+j*1.12,-4.58,.76,1.89,.56,rz=-49*s)
    purse(a,5.48,10.41,-2.42,3.41,'mist')
    for s in [-1,0,1]:
        a.box('straw',5.54+s*.96,13.54,-3.09,.37,6.44,.38,rz=-s*11)
        a.box('ochre',5.62+s*1.34,15.74,-3.14,.83,2.83,.76,rz=-s*11)
    # Basket has its own channel. Keep it between both wrists on a walk.
    a=p.body.joint('loaves',0,15.48,-7.35)
    basket(a,0,15.52,-7.35,10.31)
    for j in range(3):
        x=(j-1)*3.41
        y=19.44+(j%2)*.63
        a.box('ochre',x,y,-6.41,2.79,6.82,3.31,rx=14,rz=-x*5)
        a.box('straw',x*1.29,y+3.19,-5.86,2.43,1.71,2.76,rx=22,rz=-x*5)
        for k in [-1,0,1]:
            a.box(L,x+k*x*.17,y+1.16*k,-7.98+k*.36,2.29,.57,.73,rz=23)
    a.box('straw',0,19.22,-9.08,8.62,3.44,3.46)
    for j in range(4):a.box(L,-3.09+j*2.01,19.62,-10.71,.69,2.32,.58,rz=-26)
    p.motion.append(('loaves',(1,1,1.1),.14))
    m=Motion(p,hold(17,42,-8,reach=3),hold(17,42,-8,reach=3),free=0,
             greet='nod',step=16,torso=(1,-9,-1),look=(7,11,4),phase=.32)
    a=m.work(TIME[4])
    for s in S:
        m.arms(a,s,{.19:hold(21,42,-9,reach=6),.4:hold(25,47,-11,reach=4),
                    .61:hold(28,39,-14,reach=4),.78:hold(20,45,-7,reach=7)})
    m.turn(a,'loaves',{.17:(0,.44,-.72),.4:(0,1.51,-1.24),.61:(0,1.16,-1.67),.78:(0,.5,-.32)},True)
    m.turn(a,'body',{.17:(-4,17,-2),.42:(2,14,-7),.65:(-1,-21,-4),.79:(-4,-28,2)})
    m.turn(a,'head',{.14:(-6,17,5),.36:(8,19,6),.66:(7,-15,9),.83:(-6,-4,6)})
    return finish(p,m,a)


def tailor(v=0):
    p=citizen(5,v,width=.94,hair='curl',brow=5,boots='coal')
    clothes(p,7.33)
    p.cloak(A,G,14.2)
    glasses(p)
    p.cuffs(A,W)
    h=p.head
    h.box(K,-2.01,31.81,-3.84,5.62,2.39,2.68,rz=-21)
    for s in S:
        a=p.trim
        a.box('straw',s*3.34,17.47,-4.66,1.11,12.06,.44,rz=-s*6)
        for j in range(8):
            a.box(H,s*(2.69+j*.16),12.51+j*1.31,-4.94,.69 if j%2 else .46,.28,.31,rz=-6*s)
        p.legs[s].box(G,s*2.09,2.36,-3.41,1.81,1.16,.48)
        p.legs[s].box(B,s*2.09,2.36,-3.69,.97,.59,.37)
    a=p.arms[1]
    a.box(F,X,18.69,-2.41,4.01,2.53,2.42)
    for j in range(4):
        x=X-1.39+j
        a.box('silver',x,20.11,-3.34,.21,2.16,.26,rz=17-j*11)
        a.box(P if j%2 else 'lantern',x+.13*j-.24,21.12,-3.33,.62,.62,.53,rz=45)
    a=p.grip[-1]
    for s in S:
        wing=a.joint('snip'+str(s+1),-X,Y+3.41,-1.44)
        wing.hoop(G,-X+1.16*s,Y+.73,-1.46+1.36*s,1.07,.6,.63,8)
        wing.beam(D,(-X+1.56*s,Y+1.53,-1.46+1.36*s),(-X,Y+3.51,-1.46+.37*s),.78,.86)
        wing.box('silver',-X-s*1.34,Y+6.43,-1.46+.37*s,1.39,6.67,.81,rz=s*24)
        wing.box('mist',-X-s*2.96,Y+10.34,-1.46+.37*s,.83,3.51,.83,rz=s*21)
    a.box(G,-X,Y+3.41,-1.46,1.36,1.33,2.06,rz=39)
    a=p.pack
    for j in range(3):
        x=-4.1+j*3.77
        a.box(F if j==0 else A if j==1 else 'blue',x,18.27-j,6.21,3.78,16.18-j*2,4.16,rz=-x*3)
        a.box(L,x*1.41,26.53-j*2,6.21,2.21,.69,2.31,rz=-x*3)
    a.box(H,0,16.64,6.33,12.41,2.21,4.61)
    roll(p.grip[1],X,Y+2.77,-.31,8,1.71,F,A)
    m=Motion(p,hold(14,68,-4,reach=26),hold(16,67,-4,out=29,roll=-21),
             look=(7,6,-5),torso=(2,-9,-3),free=0,greet='nod',phase=.3)
    a=m.work(TIME[5])
    m.arms(a,-1,{.21:hold(21,85,-23,out=17),.37:hold(31,46,-51,reach=26,turn=31),
                 .66:hold(31,49,-47,reach=31,turn=28),.82:hold(19,65,0,out=18)})
    m.arms(a,1,{.22:hold(23,68,1,reach=31),.59:hold(21,64,5,reach=32),.81:hold(19,68,-4,reach=26)})
    for s in S:m.turn(a,'snip'+str(s+1),{t:(0,0,-s*r) for t,r in (
        (.21,4),(.32,15),(.39,1),(.46,22),(.51,4),(.58,23),(.63,4),(.69,21),(.84,4))})
    m.turn(a,'head',{.32:(-16,5,6),.58:(-19,14,-3),.78:(-5,-6,7),.9:(9,3,-6)})
    return finish(p,m,a)


def creel(p,side):
    a=p.pack
    x=2.8*side
    a.box('straw',x,18.13,6.28,10.27,11.03,6.24)
    for j in range(6):
        a.box(H if j%4 else B,x,13.28+j*1.94,6.36,10.88,.68,6.82)
    for j in range(6):
        a.box('ochre',x+1.79*j-4.52,17.9,9.51,.62,10.29,.47)
    a.box(B,x,23.64,6.17,9.46,.7,5.42)
    for j in range(3):fish(a,x+(j-1)*2.97,24.68-1.36*(j%2),6.94,j==2)
    lid=a.joint('creel',x,23.69,9.74)
    lid.box('straw',x,23.69,6.21,11.06,1.61,7.13,rx=33,pivot=(x,23.69,9.74))
    lid.box(H,x,23.69,6.21,11.23,.59,7.35,rx=33,pivot=(x,23.69,9.74))
    p.motion.append(('creel',(9,0,0),.34))


def dockhand(p,tool):
    p.scarf('sea',L)
    p.cuffs('skin',L,B)
    apron(p,B,'straw',11.16,5)
    h=p.head
    brim(h,'sea',31.19,7.18,1.11,rx=2,rz=6)
    brim(h,'sea',32.65,5.97,2.37,rz=6)
    brim(h,F,34.26,5.63,1.2,rz=6)
    for j in range(4):
        p.body.box('sea' if j%2 else L,0,16.05+j*1.52,-4.17,8.26,1.54,.54)
    for s in S:
        for j in range(5):p.arms[s].box('sea' if j%2 else L,X*s,17.06+j*1.21,.06,4.74,1.26,5.11)
        p.legs[s].box('coal',2.1*s,4.51,-.07,4.13,4.39,4.17)
    creel(p,-1)
    a=p.cape
    for j in range(7):
        a.box(L,1.08+j*1.56,14.61,8.64,.54,18.06,.52,rx=-13,rz=7)
    for j in range(10):
        a.box('straw',6.97-j*.22,6.58+j*1.68,10.29-j*.37,10.97,.53,.57,rz=7)
    for j in range(3):
        x=X+1.31-j*1.61
        p.arms[1].box('straw',x,21.67,-.96,1.14,3.17,8.21,rx=-12,rz=14)
        p.arms[1].box(L,x,18.06,-3.6,.67,7.63,.66,rz=-7)
        p.arms[1].box(C if j!=1 else W,x,16.08+j*1.98,-3.58,1.75,2,1.77)
        a.box(C if j!=1 else W,2+j*4,8.77+j*4.84,9.73-j*1.09,2.61,2.9,2.77)
    a=tool
    for j in range(4):
        a.box('straw',X+1.46*j,Y-.01,-.92,.53,12.51,.56,rz=-6)
    for j in range(8):a.box(L,X+2.21,Y-5.46+j*1.54,-.97,5.06,.48,.62,rz=4)
    for j in range(2):
        x=X-1.79-j*1.88
        a.box('straw',x,Y-1.01+j,-1.16,.46,6.24,.46)
        a.box(C,x,Y-4.19+j,-1.14,1.36,1.83,1.42)
        a.box(W,x,Y-5.41+j,-1.12,1.16,.83,1.31)


def shoremist(p,tool):
    for i in range(6):
        r=8.79-i*1.338
        brim(p.head,'straw' if i!=1 else 'ochre',31.07+i*1.07,r,1.25,rz=3)
    brim(p.head,H,36.68,1.63,.81)
    for j in range(10):
        for i in range(5):
            t=radians(j*36)
            r=7.23-i*1.284
            p.head.box('ochre',r*sin(t),31.66+i*1.07,-r*cos(t),.49,.52,.52)
    h=p.head
    for s in S:
        length=4.36+s*1.25
        charm=h.joint('shell'+str(1+s),6.56*s,31,-4.84)
        x=6.56*s
        charm.box(C,x,31-length*.5,-4.84,.55,length,.51)
        knot(charm,x,30.57,-4.84,C,.42)
        for j in range(3):
            charm.box(L if j%2 else W,x+(j-1)*.56,31-length,-4.84,.74,2.04,.78,rz=(j-1)*21)
        p.motion.append((charm.name,(15,7,7),.26*s))
    creel(p,-1)
    apron(p,'blue',U,10.6,6)
    p.scarf(C,W)
    p.cuffs(C,'berry')
    for s in S:
        a=p.arms[s]
        a.box(C,X*s,19.24,.23,5.29,7.17,6.46,rz=-s*6)
        a.box('berry',X*s,16.37,.21,5.39,.7,6.54)
        a.path(L,[(X*s,16.73,-3.21),(X*s,19,-3.21),((X+1)*s,19.67,-3.21),
                 ((X+1)*s,21.56,-3.21)],.57)
        for j in range(2):a.box(W,(X-.64+j*.84)*s,18.48+j*1.84,-3.17,.67,2.1,.57,rz=34*s)
    knot(p.trim,2.18,14.01,-4.63,U,.87)
    for j in range(-4,5):
        tool.box(H,X,Y+3,-1.28,.55,6.29,.64,rz=j*14,pivot=(X,Y,-1.28))
        tool.box('mist' if j%2 else L,X,Y+5.77,-1.34,1.75,3.84,.54,rz=j*14,pivot=(X,Y,-1.34))
        tool.box(F,X,Y+7.42,-1.28,1.96,1.14,.74,rz=j*14,pivot=(X,Y,-1.28))


def coastguard(p,tool):
    h=p.head
    brim(h,U,32.28,6.67,2.87,rz=3)
    brim(h,F,33.77,7.09,1.11,rz=3)
    h.box('coal',0,30.6,-4.97,10.27,.86,4.37,rx=-9,rz=3)
    h.box(M,0,31.23,-5.24,10.09,.48,2.36,rz=3)
    h.box(G,0,32.94,-8.17,1.72,2.91,1.5,rz=3)
    h.box(G,0,33.11,-8.24,3.11,.87,1.66,rz=3)
    h.box(M,0,31.37,-7.19,10.24,.54,1.54,rz=3)
    p.scarf(U,L)
    p.cuffs(U,M,I)
    apron(p,U,M,10.14,5.7)
    for s in S:
        p.arms[s].box(U,X*s,19.14,0,4.71,7.11,5.47)
        p.arms[s].box('gold',X*s,22.77,0,4.97,.94,5.73)
        p.trim.box(U,s*1.68,20.11,-4.48,2.41,6.21,.67,rz=-33*s)
        p.trim.box(M,s*2.13,20.18,-4.83,.58,6.27,.52,rz=-33*s)
        for j in range(2):p.trim.box(G,1.96*s,15.39+j*1.93,-4.49,1.17,1.15,.64)
        for j in range(2):p.pack.hoop('straw' if j else H,4.36*s,18.19,6.48+j,
                                     5.87+j*.86,1.13,2.67,13)
        for j in range(3):
            p.pack.box(C if j==1 else L,9.66*s,17.79+j*1.79,4.77,3.36,1.87,3.24)
    tool.box(M,X,Y-.99,-.95,.59,3.18,.66)
    tool.box(G,X,Y-2.56,-.91,7.94,.62,.65)
    for s in S:
        tool.box(G,X+3.34*s,Y-4.61,-.94,.36,4.23,.41)
        tool.box(M,X+3.34*s,Y-6.64,-.95,3.44,.86,3.36)
        tool.box(G,X+3.34*s,Y-7.16,-.95,2.31,.46,2.26)


def nightdiver(p,tool):
    from folk_inns import lantern
    h=p.head
    for j in range(3):brim(h,C,31.76+j*1.14,6.31-j*.41,1.81,rz=9-7*j)
    knot(h,-2.19,35.59,-3.74,C,1.64)
    h.box(C,-1.96,37.62,-2.82,1.68,3.11,1.99,rz=24)
    for s in S:
        h.hoop(M,s*2.05,31.97,-6.54,1.72,.81,1.04,n=8)
        h.box('blue',s*2.05,31.97,-6.29,2.98,2.98,.83)
        h.box('mist',s*2.05-.57,32.49,-6.91,.64,1.14,.33,rz=-42)
    p.scarf('berry',L)
    p.cuffs('ochre',L)
    apron(p,U,'mulberry',11.34,6.24)
    knot(p.trim,.83,14.1,-5.01,'mulberry',1)
    for s in S:
        a=p.arms[s]
        a.box('ochre',X*s,19.01,.03,5.51,7.73,6.31)
        a.box(L,X*s,15.48,.03,5.61,1.17,6.44)
        a.box(B,X*s,18.53,-3.31,.59,5.51,.37,rz=18*s)
        for j in range(2):
            flower(a,(X+1.09-j*1.61)*s,17.62+j*2.64,-3.36,.73,L)
    for j in range(2):
        a=p.arms[1]
        x=X+1.07*j
        y=22.74+j*1.32
        z=-3.03+3.46*j
        a.box('wisp',x,y,z,3.49,3.42,3.54,rz=14)
        a.box('straw',x,y,z,.47,3.56,3.84,rz=14)
        a.box('straw',x,y,z,3.55,.42,3.76,rz=14)
        a.box(W,x-1.1,y+1.05,z-1.79,.69,.81,.43)
    a=p.pack
    for j in range(6):
        a.box(U,-3,12.67+j*2.45,7.68,12.32,.82,7.21)
        a.box('blue',-8.69+j*2.26,19.12,11.14,.72,14.36,.7)
    for s in S:
        for j in range(3):a.box('blue',-3+5.81*s,19.12,5.18+2.38*j,.68,14.05,.72)
        a.box('straw',-3,19.08+6.28*s,7.66,12.71,.94,7.58)
        a.box(C,-3,18.79+4.11*s,7.73,.88,6.38,1.17)
        a.box('ochre',-3+s*3.61,20.43,7.73,3.21,2.77,3.16,rz=-s*26)
    a.box(C,-3,18.63,7.68,7.47,3.34,4.04)
    lantern(tool,X,Y,-.57,'bait',wood='gold')
    p.motion.append(('bait',(14,6,5),.12))


def embroidery(p,v):
    """The four original hems are painted on a 26 by 18 loom. Use
    the same palette indices as the threads in the sleeve and sash."""
    mat=(B,'blue',U,U)[v]
    sea=[['.']*26 for _ in range(18)]
    def stitch(x,y,rows):
        for j,row in enumerate(rows):
            for i,k in enumerate(row):
                if k!='.' and 0<=y+j<18 and 0<=x+i<26:sea[y+j][x+i]=k
    if v==0:
        stitch(2,2,(
            '.........ff...........',
            '........fwf...........',
            '.......wwww.......ff..',
            '....fffffffffff..ff...',
            '..fffffhhhhhfffffff...',
            '.fffXffffffffffwwf....',
            'ffffffhffffffffffff...',
            '..wwwwhhwwwww....fff..',
            '....hhhhhhh........ff.',
            '........hh............'))
    elif v==1:
        stitch(2,1,(
            '.........ffffffff....',
            '......ffffwwwwwfff...',
            '....fffwwww...fff.f..',
            '...ffww...ww..ff..ff.',
            '..ffw...bb.ww.....f..',
            '..fw...bb...w........',
            '.ff...bb....w...ff...',
            '.fw..b....f......ff..',
            'ff..b..fffff......ff.',
            'f..bb.ff...fff.....f.',
            'f..b.ff..b...ff..ff..',
            '...b.f..bb....fff....',
            '..bb....b............'))
        for i in (1,4,22):stitch(i,2+i%4,('f',))
    elif v==2:
        for k in (2,21):
            for i in range(18):stitch(k,i,('h',))
        stitch(9,2,(
            '...hh...',
            '..h..h..',
            '..h..h..',
            'hhffffhh',
            '...hh...',
            '...hh...',
            'f..hh..f',
            'hh.hh.hh',
            '.hffffh.',
            '...hh...'))
    else:
        stitch(2,2,(
            '....ff..........ff....',
            '..fff............fff..',
            '.ff....f......f....ff.',
            '.ff...ff......ff...ff.',
            '..ffff..f....f..ffff..',
            '....f..ffffffff..f....',
            '....ffffffffffffff....',
            '.fff..fffffffffff.fff.',
            'f...ff.wwwwwwww.ff...f',
            '...f....ff..ff....f...',
            '..f....f......f....f..'))
    for k in (-6,7,20):
        stitch(k,12 if v==0 or v==3 else 13,(
            '...ffff........',
            '..ff..ff.....ff',
            '.ff.ww.ff..wff.',
            'ff.wwww.fffff..',
            'f.wbbbbwwwww..b',
            'wwwbbbbbbbbbwww'))
    inks={'h':('straw',2),'X':(I,0),'f':(L,3),'w':('mist',2),'b':('sea',2)}
    p.rig.texture('apron',26,18,lambda x,y:inks.get(sea[y][x]))
    low=(5,5.39,5.66,5.94)[v]
    p.skirt.box(mat,0,(low+13.03)/2,-4.22,(11.13,10.54,10.09,11.29)[v],13.03-low,.38,
                rx=-4,north='apron')


def cargo(a,v):
    if v==0:
        a.box('mist',-X,Y-2.88,-1.22,2.26,6.06,2.61)
        a.box('silver',-X,Y-6.71,-1.22,4.13,6.56,3.42)
        a.box('mist',-X-1.61,Y-6.36,-1.34,1.36,6.58,3.43)
        for s in S:
            a.box(D,-X+s*.86,Y+1.76,-1.03,1.71,3.07,1.77,rz=-s*32)
            a.box(D,-X+s*1.78,Y-7.21,-1.21,1.34,2.81,1.32,rz=32*s)
        a.box('mist',-X,Y-10.05,-1.19,3.69,2.56,3.17)
        a.box(G,-X+.44,Y-9.84,-2.92,1.71,1.59,.45)
        a.box(I,-X+.41,Y-9.84,-3.21,1.13,1.13,.46)
    elif v==1:
        # A silver stringer of two red sea bream to go with the fan.
        for s in S:
            x=-X+1.78*s
            a.box(B,-X+.83*s,Y-2.04,-1.57,.42,5.47,.46,rz=19*s)
            a.hoop(G,x,Y-4,-1.64,.76,.43,.41,n=7)
            y=Y-6.71+.88*s
            a.box(C,x,y,-1.37,2.96,4.18,2.38,rz=-13*s)
            a.box('ochre',x-s*.31,y-.133,-2.13,2.49,3.79,1.17,rz=-11*s)
            a.box(W,x+s*.16,y+.26,-2.44,2.6,.86,.67,rz=-11*s)
            a.box(L,x+s*.41,y+1.37,-2.59,1.03,1.04,.6)
            a.box(I,x+s*.41,y+1.37,-2.93,.69,.69,.31)
            for j in S:a.box(C,x+.73*j-s*.76,y-2.56,-1.74,1.31,2.36,1.28,rz=37*j)
    elif v==2:
        # A ring of stamped weights for the hand balance.
        a.hoop(M,-X,Y-2.3,-1.79,2.71,.69,.78,n=12)
        for j in range(3):
            x=-X-2.35+2.09*j
            y=Y-5.84+(j-1)**2
            a.box(M,x,y,-1.71,.48,3.82,.69)
            a.box(D,x,y-1.32,-1.71,1.94,2+j*.81,1.99)
            a.box(G,x,y-2.51-j*.35,-1.71,2.06,.59,2.16)
            a.box('silver',x,y-1.36,-2.75,.97,.91,.37,rz=45)
    else:
        # One blue crab. The claws and swimmerets work independently.
        a.box('blue',-X,Y-3.29,-2.38,5.79,4.03,3.27)
        a.box('sea',-X,Y-3.54,-3.48,5.06,3.18,1.69)
        a.box(L,-X,Y-4.73,-3.59,4.02,.97,1.64)
        for s in S:
            x=-X+2*s
            a.box('ochre',x,Y-1.41,-4.02,1.31,1.44,.99)
            a.box(I,x,Y-1.32,-4.59,.94,1.11,.6)
            a.box(W,x+.19,Y-1.09,-4.91,.42,.42,.28)
            joint=a.joint('claw'+str(s+1),x,Y-3.03,-2.53)
            joint.box('blue',x+1.44*s,Y-2.31,-2.32,1.27,3.24,1.19,rz=-41*s)
            joint.box(C,x+2.93*s,Y-1.47,-2.83,2.77,2.74,2.07,rz=27*s)
            joint.box('ochre',x+3.91*s,Y-.35,-2.84,1.17,2.29,1.56,rz=32*s)
            joint.box('carmine',x+1.93*s,Y-.21,-2.84,1.16,1.97,1.54,rz=-29*s)
            for j in range(3):
                z=-2.11+j*.54
                a.box('blue',x+1.84*s,Y-3.57-j*.72,z,2.37,.66,.54,rz=23*s)
                a.box('mist',x+(3.07-j*.22)*s,Y-4.05-j*.93,z,.62,1.93,.57,rz=17*s)


def sailor(v=0):
    p=citizen(6,v,brow=(7,2,5,1)[v],hair='plait',width=(1.16,1,1.03,.99)[v],
              bearded=True,age=v==0)
    tool=p.grip[1].joint('carried_net',X,Y,-.24)
    (dockhand,shoremist,coastguard,nightdiver)[v](p,tool)
    a=p.grip[-1].joint('cod',-X,Y-.3,-1.06)
    cargo(a,v)
    embroidery(p,v)
    p.motion.append(('cod',((9,13,5),(6,18,9),(3,4,4),(8,14,12))[v],.23+v*.13))
    m=Motion(p,(hold(11,39,1,out=18),hold(26,54,-4,out=19),hold(7,42,3,out=11),hold(16,33,1,out=25))[v],
             (hold(14,62,-3,out=27),hold(7,28,3,out=19),hold(18,35,2,out=18),hold(19,71,3,out=27))[v],
             torso=((2,-16,-4),(1,11,3),(-3,-9,1),(4,-21,-3))[v],
             look=((6,17,1),(-1,-13,4),(3,10,0),(5,24,-6))[v],
             greet='nod',free=0,phase=.14+v*.21)
    a=m.work(TIME[6])
    if v==0:
        m.arms(a,-1,{.22:hold(51,77,-7,out=26),.38:hold(53,86,3,out=32),.62:hold(51,71,4,out=36),
                     .71:hold(35,63,3,out=26),.85:hold(31,68,-2,out=23)})
        m.turn(a,'cod',{.22:(-8,11,17),.35:(11,-27,-16),.5:(-14,26,22),
                        .64:(21,-14,-12),.72:(-11,23,7),.87:(-4,-6,-6)})
        m.turn(a,'head',{.21:(1,39,2),.37:(-4,31,4),.61:(4,-6,7),.86:(-4,16,1)})
        m.turn(a,'body',{.23:(5,-6,-2),.49:(3,16,-7),.78:(-2,-3,-4)})
    elif v==1:
        m.arms(a,1,{.19:hold(42,81,1,out=14),.42:hold(46,78,9,out=10),.65:hold(18,38,1,out=24)})
        for s in S:m.turn(a,'shell'+str(s+1),{.3:(10,-8,7*s),.41:(1,9,-9*s),.6:(11,-9,5*s)})
        m.turn(a,'carried_net',{t:(x,12,8) for t,x in ((.16,-28),(.23,19),(.29,-27),
                 (.35,27),(.41,-25),(.47,22),(.53,-18),(.59,17),(.64,-22))})
        m.turn(a,'head',{.2:(4,4,6),.52:(0,-12,3),.69:(-21,28,-8),.86:(1,3,5)})
        m.arms(a,-1,{.58:hold(9,43,0,out=29),.74:hold(39,67,9,out=29),.9:hold(31,42,3,out=27)})
        m.turn(a,'body',{.27:(-3,13,2),.69:(5,-24,-5),.87:(4,-12,-3)})
    elif v==2:
        m.arms(a,1,{.24:hold(22,61,0,out=17),.51:hold(42,67,0,out=24),.77:hold(33,62,0,out=20)})
        m.arms(a,-1,{.24:hold(49,71,-5,out=21),.51:hold(36,66,0,out=17),.77:hold(35,62,0,out=21)})
        m.turn(a,'carried_net',{.31:(-4,6,19),.52:(3,15,-17),.66:(-3,11,9),.77:(0,-5,1)})
        m.turn(a,'cod',{.24:(-8,13,-16),.56:(6,-18,9),.73:(5,6,2)})
        m.turn(a,'head',{.23:(-15,29,0),.43:(-17,-35,4),.56:(-17,31,-4),.77:(-3,0,0)})
    else:
        m.arms(a,-1,{.22:hold(31,71,2,out=18),.46:hold(39,78,3,out=22),
                     .53:hold(14,39,0,out=43),.73:hold(28,53,7,out=31)})
        m.arms(a,1,{.29:hold(32,55,2,out=16),.51:hold(37,69,9,out=22),.63:hold(11,34,1,out=31)})
        for s in S:
            m.turn(a,'claw'+str(s+1),{t:(0,0,s*r) for t,r in (
                (.28,-14),(.38,12),(.43,-6),(.51,37),(.54,-32),(.58,29),(.63,-14),(.76,18))})
        m.turn(a,'head',{.32:(-21,25,-5),.49:(-8,26,-5),.55:(16,38,-7),.76:(1,-6,9)})
        m.turn(a,'body',{.21:(3,-12,5),.48:(8,-19,2),.55:(-9,-27,-9),.71:(1,-15,-5)})
        m.turn(a,'bait',{.49:(-17,11,16),.53:(22,-14,26),.59:(-19,-6,-11),.71:(-7,8,11)})
    say(a)
    p.bend_knees()
    rowing(p,m)
    angling(p,m)
    return finish(p,m,a)


def angling(p,m):
    """A forward throw, two nods of the cork and a short upwards strike.
    The last three joints bow behind the wrist, then rush ahead of it.
    Keys coincide with the world events in QuayAngler, at twenty ticks/s.
    """
    on=p.grip[1].joint('kit_line',X,Y,-.24)
    on.box('wood',X,Y+3,-.24,1.31,17.8,1.23)
    on.box('hide',X,Y-.38,-.24,1.7,6.4,1.64)
    for y in (-5.6,2.91,6.33,10.68):
        on.box(G,X,Y+y,-.24,1.54,.74,1.55)
    on.box('iron',X-1.54,Y+3.83,-.23,2.34,2.62,2.61)
    on.box('straw',X-1.6,Y+3.81,-.23,1.5,2.89,2.91)
    on.box(G,X-3.21,Y+4.41,-.23,1.42,.8,.84)
    for i in range(3):
        y=Y+11.61+7.72*i
        on=on.joint('reed_'+str(i),X,y,-.24)
        size=1.19-.22*i
        on.box('wood' if i==0 else 'straw',X,y+3.91,-.24,size,8.01,size)
        on.box(U,X,y+7.35,-.24,size+.35,.81,size+.35)
        on.box(G,X,y+6.87,-.24,size+.29,.22,size+.24)
    eye=on.joint('rod_eye',X,Y+35,-.24)
    eye.box('silver',X,Y+35.2,-.24,.86,1.01,.86)

    a=p.rig.clip('cast',9.2,False)
    def times(d):
        return {t/184:v for t,v in d.items()}
    tilt=3*(p.fold%2)-2
    a.move('root',times({0:(0,0,0),14:(0,-.6,.13),25:(0,-.86,-.78),42:(0,0,0),
        107:(0,-.16,-.19),113:(0,-1.03,-.86),121:(0,-.24,.51),153:(0,-.2,0),184:(0,0,0)}))
    m.turn(a,'body',times({10:(5,13,-2),17:(9,19,-3),24:(-16,-9,-6),31:(-13,-11,-6),
        43:(-5,3,2),78:(-6,1,2),105:(-7,2,2),114:(-15,1,-3),121:(9,11,1),
        130:(4,7,1),145:(-8,-4,3),159:(-11,-18,2),169:(-6,-12,1)}))
    m.turn(a,'head',times({8:(3,-12,1),17:(-4,-20,-1),26:(11,8,3),42:(-6,-4,1),
        68:(-5,4,4),78:(-8,-8,-4),91:(-7,1,1),107:(-9,-6,3),117:(-2,0,0),
        126:(-12,-10,1),148:(-9,13,2),158:(-17,21,-1),172:(-10,29,3)}))
    m.arms(a,1,times({
        0:hold(21,53,-19,out=24),12:hold(41,75,17,out=30),17:hold(69,66,51,out=34),
        21:hold(68,45,14,out=28),25:hold(53,19,-53,out=17),
        31:hold(50,17,-65,out=16),43:hold(32,34,-56+tilt,out=11),
        66:hold(26,39,-61+tilt,out=12),76:hold(23,43,-58+tilt,out=11),
        80:hold(27,41,-63+tilt,out=12),96:hold(25,38,-59+tilt,out=13),
        111:hold(31,31,-64+tilt,out=10),115:hold(38,28,-63,out=9),
        121:hold(57,64,-18,out=18),128:hold(38,71,-26,out=15),
        138:hold(29,72,-33,out=19),146:hold(43,64,-17,out=20),
        158:hold(37,65,-21,out=24),169:hold(21,55,-27,out=31),184:hold(16,41,-7,out=25)}))
    m.arms(a,-1,times({
        0:hold(7,28,out=15),18:hold(37,35,out=16),24:hold(-11,29,out=27),
        40:hold(11,55,out=18),52:hold(31,47,out=4,swing=-48),
        99:hold(23,49,out=3,swing=-46),114:hold(34,44,out=1,swing=-46),
        123:hold(36,53,out=5,swing=-37),129:hold(25,67,out=4,swing=-41),
        137:hold(29,52,out=2,swing=-40),148:hold(44,37,out=12,swing=-16),
        158:hold(64,19,out=15),171:hold(22,43,out=22),184:hold(14,27,out=16)}))
    for i in range(3):
        shape={0:0,12:-4,17:-11,22:14,26:24,30:-17,34:5,40:-4,48:-2,71:-4,78:-10,84:-3,
               104:-3,113:-13,121:-21,130:-12,141:-9,148:-6,156:-12,160:4,166:-3,184:0}
        a.rot('reed_'+str(i),times({k:(v*(.38+i*.31),0,0) for k,v in shape.items()}))
    m.turn(a,'leg_right',times({13:(-6,8,3),25:(-12,14,6),39:(-4,12,4),116:(-9,9,7),126:(-6,10,4)}))
    m.turn(a,'leg_left',times({16:(9,0,0),24:(16,1,0),68:(7,2,0),114:(14,1,-3),129:(6,1,0)}))
    m.turn(a,'shin_left',times({24:(-17,0,0),68:(-6,0,0),114:(-14,0,0),129:(-6,0,0)}))
    m.soften(a)


def rowing(p,m):
    """One full circuit, sampled at the boat's actual paddle angle.
    Feet brace in the hull. Reach at the catch, drive at the shoulders,
    then bring the hands in on the return. No pack or wares at the oars.
    """
    a=p.rig.clip('row',1,True)
    sway=-1 if p.fold%2 else 1
    a.move('root',{0:(0,-3.4,.32),.21:(0,-3.8,-.1),.56:(0,-3.46,.24),
                   .77:(0,-3.64,.46),1:(0,-3.4,.32)})
    m.turn(a,'body',{0:(-3,0,0),.19:(-13,2*sway,0),.32:(-12,0,2*sway),
                     .55:(6,-3*sway,-sway),.72:(11,-sway,0),.88:(6,2*sway,0),1:(-3,0,0)})
    m.turn(a,'head',{0:(-4,2*sway,0),.29:(8,-sway,0),.45:(2,4*sway,-1),
                     .7:(-9,0,1),.91:(-7,sway,0),1:(-4,2*sway,0)})
    m.turn(a,'hem',{0:(58,0,0),.3:(63,0,0),.71:(54,0,0),1:(58,0,0)})
    for i,suffix in ((-1,'left'),(1,'right')):
        lead=i*sway
        m.turn(a,'leg_'+suffix,{0:(84+lead*3,-i*13,2*i),1:(84+lead*3,-i*13,2*i)})
        m.turn(a,'shin_'+suffix,{0:(-81,0,0),1:(-81,0,0)})
        m.turn(a,'foot_'+suffix,{0:(5,0,0),1:(5,0,0)})
        ready=hold(7,57,out=27)
        m.arms(a,i,{0:ready,.14:hold(26,35,out=28),.28:hold(32,17,out=26),
                    .41:hold(19,27,out=27),.62:hold(-18,56,out=36),
                    .74:hold(-27,81,out=34),.86:hold(-21,84,out=29),1:ready})
    # Blink and look around on the slower base clock, not on every stroke.


def scholar(v=1):
    p=citizen(7,v,brow=-4,hair='curl',age=True,width=.95)
    clothes(p,1.78,wide=v%2)
    p.cloak(A,G,18.2)
    sleeves(p,A,G,7.61)
    glasses(p)
    h=p.head
    h.box(A,0,32,0,9.51,2.43,9.94,rz=-7)
    h.box(F,.43,33.11,.29,13.17,1.42,12.74,rx=9,ry=-11,rz=-9)
    h.box(A,.51,33.53,.19,13.08,1.04,12.64,rx=9,ry=-11,rz=-9)
    star(h,0,32.49,-5.49,A,1.31)
    a=h.joint('tassel',7.09,31.59,-2.71)
    a.box(G,7.09,29.08,-2.71,.54,5.46,.61)
    a.box(L,7.09,27.16,-2.67,1.11,1.21,1.22,rz=45)
    a.box('ochre',7.09,24.88,-2.71,1.47,3.51,1.42)
    p.motion.append(('tassel',(7,4,13),.14))
    p.skirt.box(W,-.09,7.47,-4.51,3.64,10.71,.7)
    star(p.skirt,-3.46,5.71,-4.93,A,1.23)
    purse(p.skirt,-4.69,12.19,-3.66,3.06)
    a=p.skirt.joint('armillary',3.67,13.51,-4.23)
    a.box(G,3.67,12.11,-4.21,.54,3.37,.56)
    a.hoop(G,3.69,9,-4.56,2.09,.59,.64,9)
    a.box(G,3.68,9,-4.61,5.31,.49,.54,rz=-27)
    a.box(L,3.68,9,-4.61,.39,5.34,.56,rz=-19)
    a.box('wisp',3.67,9,-4.83,1.33,1.27,1.06,rz=37)
    p.motion.append(('armillary',(3,11,5),.32))
    a=p.grip[1]
    for j,mat in enumerate([A,'berry',F]):
        y=Y+2.64+1.93*j
        x=X-.31+j%2*.66
        a.box(L,x,y,-.83,6.39,1.56,4.43,ry=5-j*4)
        for s in S:
            a.box(mat,x,y+.82*s,-.83,6.61,.39,4.77,ry=5-j*4)
            a.box(G,x+s*2.24,y,-3.14,.49,1.89,.66)
        a.box(mat,x,y,-3.03,6.53,1.71,.53)
        star(a,x,y,-3.46,'brass',.69)
    a=p.grip[-1]
    a.box(D,-X,Y+1.34,-1,.58,7.61,.71,rz=11)
    feather(a,-X-.61,Y+4.13,-1.02,W,18,1.19)
    m=Motion(p,hold(24,61,1,out=21),hold(9,64,-21,out=26,roll=-12),
             free=0,torso=(-2,-8,-1),look=(3,6,1),phase=.39,step=12,pace=1.11)
    a=m.work(TIME[7])
    m.arms(a,1,{.3:hold(16,66,1,out=23),.63:hold(18,63,0,out=26)})
    m.arms(a,-1,{.22:hold(29,73,-11,out=31),.41:hold(57,74,0,out=22,roll=-8),
                 .51:hold(49,63,11,out=24,roll=-17),.68:hold(37,76,-6,out=32)})
    m.turn(a,'head',{.2:(14,19,2),.39:(19,29,-6),.52:(15,31,-8),.73:(-8,-17,6)})
    m.turn(a,'body',{.29:(4,11,3),.61:(7,-11,-5),.8:(-4,6,-1)})
    return finish(p,m,a)


GUILD=(desk,master,smith,herb,baker,tailor,sailor,scholar)
