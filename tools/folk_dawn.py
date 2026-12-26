"""The people in the register. The siblings share the red scarf and
the copper freckles, but have different builds, balance and rhythms.
Tools and fabric move in the local frame of the hand that carries them.
All surfaces, meshes and clips are built here without reference images."""
from folk_art import Person, HAND as X, S, star, purse, roll
from folk_inns import Y, G, B, H, W, L, M, I, C, earring, beard, bun, glasses
from folk_city import codex, feather
from folk_motion import Motion, hold

U='indigo'
J='sea'
V='ochre'
K='chestnut'


def lively(p,parent,name,pivot,sway,offset=.22):
    p.motion.append((name,sway,offset))
    return parent.joint(name,*pivot)


def family(p):
    for s in S:
        for j in range(4):
            p.face.box('hide',s*(1.86+.53*j),26.54-.27*(j%2),-4.321,.185,.161,.206)
    earring(p.head,-1,4.71,25.87,-1.025)


def curls(p,sides,drop=2):
    for s in S:
        for j in range(4):
            p.hair.box(p.hair_color,s*(.62+j*1.23),31.15+.32*(j%2)-.441*j,
                       -4.284+j*.33,1.866,2.723,1.536,rx=-16+j*11,rz=s*34)
        for j in range(drop):
            p.hair.box(p.hair_color,s*(4.062+.427*(j%2)),29.56-j*1.562,
                       -3.43+j*.256,1.386,2.456,1.449,rx=19,rz=(1-2*(j%2))*s*26)
        if sides:
            for j in range(3):
                p.hair.box(p.hair_color,s*4.59,28.323+1.14*(j%2),-1.048+j*1.662,
                           2.178,2.341,2.441,rx=j*23,rz=43*s)


def kit():
    p=Person('dawn_kit',6,K,U,U,H,width=.891,eye='wood',brow=-7,smile=1,face=7)
    family(p)
    b=p.body
    curls(p,True,2)
    for i,(x,rx,rz) in enumerate(((-3,9,-15),(-1,-21,-33),(1,-4,27),(3,-18,44))):
        p.hair.box(K,x,32.271+(i%2)*.54,-2.16,2.68,2.587,3.782,rx=rx,rz=rz)
    p.hair.box(K,1.17,30.135,-4.651,1.674,3.627,1.78,rz=-31)
    p.trim.box(W,0,17.834,-2.784,5.618,6.783,.957)
    for j in range(4):
        p.trim.box(U,0,15.389+j*1.648,-3.293,5.218,.678,.182)
    p.scarf(C)
    tie=lively(p,b,'scarf_tail',(3.15,22.26,1.55),(8,11,-13))
    tie.path(C,[(3,22.21,1.66),(6.7,22.29,4.936),(9.25,20.36,5.881),(11.78,20.56,6.261)],1.433,.633)
    tie.path(C,[(3,21.65,1.94),(7.1,20.17,4.31),(9.43,18.26,5.64)],1.267,.743)
    p.cuffs(U,G)
    for s in S:
        b.box(U,s*3.006,17.482,-3.232,2.939,7.813,.853,rz=-s*14)
        b.box('blue',s*3.821,13.792,-2.734,2.216,2.694,.896,rz=-s*11)
        leg=p.legs[s]
        leg.box(H,s*2.091,6.507,0,4.032,1.163,4.268)
        leg.box(W if s<0 else I,s*2.089,5.514,0,4.05,1.064,4.142)
        leg.box(G if s>0 else M,s*2.55,3.104,-2.016,1.714,1.24,.568)
        leg.box(U if s>0 else B,s*2.55,3.151,-2.392,.911,.603,.183)
    for j in range(3):
        p.trim.box(G,3.71-j*.738,14.891+2.442*j,-3.851,.694,.7,.446,rz=19)
    p.trim.box(B,-1.176,17.738,-3.923,1.038,10.314,.528,rz=-32)
    purse(p.trim,-4.47,12.78,-2.031,3.191)
    # A hand-sewn knee and the cast of the second lamp key.
    leg=p.legs[1]
    leg.box(U,2.127,8.294,-2.118,3.027,2.162,.382,rz=7)
    for s in S:
        for j in range(3):leg.box(L,1+j,8.313+s*1.148,-2.392,.217,.516,.215,rz=9)
    a=p.grip[1]
    a.box(M,X,Y-.68,-1.193,.793,8.12,.784)
    for y in (-4.539,-3.092,2.254):a.box(G,X,Y+y,-1.193,1.35,.631,1.34)
    a.box(G,X+.826,Y-4.133,-1.193,2.448,.593,1.136)
    a.box(M,X+1.954,Y-3.567,-1.193,.633,1.211,.982)
    for u,v in ((0,5.881),(-1.353,4.434),(1.353,4.434)):
        a.hoop(G,X+u,Y+v,-1.193,1.058,.591,.736,9)
    a.box(G,X,Y+3.624,-1.194,.773,1.907,.899)
    a=p.grip[-1]
    a.box(B,-X,Y+2.938,-1.622,.665,13.013,.687)
    a.box(G,-X,Y+9.548,-1.622,.971,1.034,.941)
    silk=lively(p,a,'pennon',(-X,Y+7,-1.64),(5,14,-6),.8)
    for j in range(5):
        silk.box(W if j==2 else C,-X-.75-j*1.374,Y+6.7-j*.454,-1.57-j*.441,
                 1.65,4.81-j*.716,.449,ry=-18)
    silk.box(C,-X-3.194,Y+3.534,-2.657,.761,2.39,.309,rz=-23)
    m=Motion(p,hold(14,47,-9,out=26),hold(13,49,-16,out=27,roll=-19),
             torso=(1,-7,2),look=(3,3,-7),step=32,pace=.74,phase=.11,greet='nod',free=0,breath=3.47)
    a=m.work(4.781)
    m.arms(a,1,{.14:hold(25,47,8,reach=6,out=11),.23:hold(72,58,-15,out=26,roll=-17),
                .32:hold(86,49,-18,out=31,roll=-9),.45:hold(79,48,-11,out=29,roll=9),
                .63:hold(81,57,-14,out=24),.77:hold(33,72,8,reach=15),.91:hold(18,47,7,out=25)})
    m.arms(a,-1,{.21:hold(10,39,-11,out=32,roll=-14),.51:hold(-5,26,-18,out=32,roll=-26),
                 .89:hold(16,57,-9,out=24,roll=-16)})
    m.turn(a,'head',{.17:(-9,-23,5),.29:(13,-22,11),.56:(19,-26,-9),.81:(-12,-17,5)})
    m.turn(a,'body',{.13:(-5,-7,2),.34:(9,-12,-6),.61:(4,-16,3),.83:(-5,-11,7)})
    m.turn(a,'pennon',{.24:(7,-28,0),.49:(-5,21,-8),.71:(4,-31,4)})
    m.soften(a)
    return p


def jo():
    p=Person('dawn_jo',7,'silver',U,U,W,width=1.18,age=True,eye='wood',face=3,smile=1)
    h=p.head
    p.cuffs(U,G)
    # A broken braid of salt-grey twists under the crown.
    for s in S:
        for j in range(5):
            for k in range(2):
                p.hair.box('silver',s*(4.17+.54*k+(.69 if j in (1,2) else 0)),29.411-1.649*k-j*.587,
                           -3.18+1.754*j,1.983,2.477,2.062,rx=j*17,rz=31*(s-k))
        p.hair.box('silver',s*3.12,29.979,-4.15,2.78,1.55,1.26,rz=s*19)
        earring(h,s,5.207,25.384,-1.813)
        p.hair.box(G,s*4.83,25.108,1.955,1.69,1.49,1.73)
    h.box(U,0,32.664,.32,10.921,3.163,9.286,rz=-3)
    h.box(U,0,33.766,.418,9.384,2.341,8.769,rz=-3)
    h.box(I,0,30.844,-.111,10.362,1.46,9.954)
    h.box(G,0,30.644,-.151,10.423,.594,10.063)
    h.box(I,0,30.066,-5.028,8.824,.704,3.451,rx=-7)
    h.box(G,0,32.427,-5.062,.56,3.109,.48)
    h.hoop(G,0,33.686,-5.011,.544,.349,.362,8)
    h.hoop(G,0,32.908,-5.094,1.457,.493,.336,8,205,335)
    h.box(G,0,32.862,-5.114,2.261,.37,.39)
    # A broad roll of orange wool and a coat on either side of the white trousers.
    p.body.box(V,0,13.683,0,11.668,2.56,7.537,rz=6)
    p.body.box(V,-3.461,13.414,-3.989,2.9,2.793,2.074,rz=-12)
    for s in S:
        l=p.legs[s]
        l.box(W,2.327*s,8.021,0,4.792,8.511,5.184)
        l.box(U,2.341*s,5.055,0,4.934,.678,5.311)
        l.box('blue',2.341*s,6.04,0,4.921,.422,5.32)
        p.arms[s].box(G,X*s,22.297,0,5.94,1.281,5.631,rz=s*8)
        for j in range(5):
            p.arms[s].box(M if j%2 else G,s*(8.47-abs(j-2)*.163),20.978,.964*(j-2),
                          .775,2.163-.247*abs(j-2),.746,rz=s*9)
        p.body.box('blue',3.531*s,19.311,-3.495,2.781,7.824,1,rz=-12*s)
        p.trim.box(G,3.633*s,19.371,-4.024,.614,7.204,.298,rz=-12*s)
        for i in range(3):
            p.cape.box(U,s*(4.909+i*.614),12.046-2.775*i,1.11,
                       2.79,3.231,6.96,rz=11*s)
            p.cape.box(G,s*(4.714+i*.617),12.093-2.776*i,-2.390,
                       1.124,3.007,.55,rz=11*s)
    end=lively(p,p.body,'orange_sash',(-3.617,13.022,-4.015),(6.14,-8.25,5.38),.543)
    end.box(V,-3.994,10.633,-4.085,2.34,5.722,1.268,rz=-9)
    for i in range(3):end.box(L,-4.199,8.74+i*.601,-4.764,2.072,.287,.183,rz=-9)
    # The scrap of foil becomes a folded boat. The little red triangle
    # recalls the one folded from the boy's shirt.
    a=p.grip[1]
    x=X-2.806
    a.box(M,x,Y+1.484,-1.646,4.48,.674,2.428)
    for s in S:
        a.box(G,x+1.47*s,Y+2.124,-1.607,3.944,1.428,2.763,rz=21*s)
        a.box(L,x+2.007*s,Y+2.78,-2.986,3.558,.293,.409,rz=21*s)
        a.box(V,x+.687*s,Y+2.816,-1.997,1.551,2.177,1.178,rz=s*42)
    a.box(G,x,Y+3.832,-1.921,1.35,1.331,.781,rz=45)
    a.box(C,x+.405,Y+4.584,-1.933,1.12,.444,.342,rz=-13)
    m=Motion(p,hold(18,72,-6,reach=29,out=-5),hold(18,70,6,reach=29,out=-4),
             torso=(-4,2,-2),look=(-14,4,-6),step=17,pace=1.18,phase=.33,greet='bow',free=0,breath=5.63)
    a=m.work(6.217)
    for s in S:
        m.arms(a,s,{.141:hold(15,66,-9,reach=29,out=-6),.342:hold(33,72,-4,reach=27,out=-6),
                    .523:hold(46,49,6,reach=23,out=-5),.626:hold(47,46,6,reach=23,out=-5),
                    .77:hold(33,58,-9,reach=26,out=-4),.927:hold(26,61,-6,reach=30,out=-6)})
    m.turn(a,'body',{.147:(-9,-11,-2),.389:(2,4,4),.625:(-6,9,-1),.794:(-8,5,-3)})
    m.turn(a,'head',{.128:(-13,-8,-2),.327:(4,6,-7),.552:(11,18,4),.77:(-2,11,-3)})
    m.soften(a)
    return p


def overskirt(p,base,accent,low,*,width=1,open_front=False):
    hem=p.skirt
    for j in range(3):
        height=(12.977-low)/3
        y=12.977-(j+.5)*height
        w=(9.31+j*1.644)*width
        hem.box(base,0,y,.318,w,height+.31,7.31+j*.793)
        hem.box(accent,0,y-height*.5,.359,w+.31,.554,7.59+j*.798)
        for s in S:
            x=(w*.5-1.261)*s
            hem.box(base,x,y,-2.863-j*.493,2.881,height+.35,1.91,rz=s*12)
            if open_front:
                hem.box(U,x,y+.576,-3.276-j*.516,3.332,height+.691,1.464,rz=s*22)
                hem.box(G,x-s*1.187,y+.115,-4.17-j*.562,.573,height+.845,.357,rz=s*22)


def ties(p,mat):
    k=lively(p,p.body,'ribbon',(0,14,3.75),(8.3,7.1,-4.3))
    k.box(mat,0,13.479,4.224,2.849,2.483,1.722,rz=19)
    for s in S:
        k.box(mat,2.469*s,13.51,4.326,3.876,2.81,1.368,rz=25*s)
        k.box(mat,1.845*s,10.483,5.797,1.826,6.573,.816,rx=-17,rz=s*24)


def sen():
    p=Person('dawn_sen',5,'raven','blue','blue','coal',width=.975,smile=1,face=21,brow=3)
    p.locks()
    h=p.head
    bun(p,2.21,26.21,4.184,2.824,True)
    # Stiff linen folded over the crown, with a gilt flower on one side.
    h.box(W,0,32.489,1.015,9.929,1.73,8.877,rx=8)
    h.box(W,0,29.988,3.263,10.046,4.628,3.842,rx=17)
    h.box('cloud',0,32.824,1.101,8.329,1.57,7.346,rx=8)
    for s in S:
        h.box(W,4.397*s,30.154,.811,2.136,5.786,8.077,rx=14,rz=s*17)
        h.box(W,4.793*s,28.561,1.593,2.363,4.757,6.262,rz=-s*9)
        p.hair.box('coal',3.839*s,29.92,-3.948,1.324,2.973,1.88,rz=28*s)
        earring(h,s,4.54,25.686,-1.25)
        p.arms[s].box(W,X*s,17.604,0,4.57,2.048,4.749,rx=7,rz=-8*s)
        p.arms[s].box(L,X*s,16.861,0,4.625,.505,4.864,rz=-8*s)
        p.body.box(W,2.764*s,19.913,-2.902,1.603,6.991,.938,rz=-s*14)
    star(h,4.419,31.11,-3.29,V,1.35)
    overskirt(p,'blue',U,3.29)
    ties(p,C)
    p.body.box(W,0,16.88,-3.256,6.12,7.465,.746)
    p.skirt.box(W,0,10.27,-4.281,8.181,6.587,1.19,rx=10)
    for i in range(7):
        p.skirt.box(H,1.097*(i-3),7.511,-5.396,.584,.236,.211)
    p.body.box(W,0,13.535,0,9.13,2.01,6.646)
    p.skirt.box(L,3.207,11.186,-5.221,3.761,2.824,1.501,rz=-9)
    p.skirt.box(W,3.391,12.278,-5.48,3.772,.57,1.46,rz=-9)
    p.skirt.box(M,3.973,12.868,-5.453,1.17,1.417,.91)
    p.skirt.box('glass',3.973,13.52,-5.489,.85,.571,.679)
    p.skirt.box(W,2.516,13.029,-5.433,1.181,1.541,1.329,rz=19)
    # Keep the bundle fixed to the cradling wrist. Thread is drawn
    # up through the last seam and loops over the other thumb.
    a=p.grip[1]
    x=X-1.879
    a.box(W,x,Y+1.087,-1.852,6.671,3.812,3.627,rz=-6)
    a.box('cloud',x,Y+2.77,-1.574,5.693,1.447,3.48,rz=-6)
    a.box(L,x+.58,Y+.878,-1.87,1.114,4.418,3.975,rz=-8)
    a.box(C,x-1.411,Y+1.161,-3.801,1.871,.539,.311)
    a.box(C,x-1.411,Y+1.161,-3.819,.682,1.788,.318)
    a=p.grip[-1]
    a.beam('silver',(-X-.699,Y-.83,-1.79),(-X+.479,Y+1.65,-2.047),.253)
    a.path(C,[(-X+.48,Y+1.417,-2.083),(-X+1.44,Y+.668,-2.18),(-X+.773,Y-2.746,-2.218),
              (-X-.97,Y-2.991,-2.14),(-X-.533,Y-.39,-2.241)],.205,.157)
    m=Motion(p,hold(17,65,-2,reach=31,out=-7),hold(19,73,32,reach=23,out=-9),
             torso=(-7,6,2),look=(-17,6,4),step=19,pace=1.12,phase=.52,greet='nod',free=0,breath=5.113)
    a=m.work(5.562)
    m.arms(a,1,{.17:hold(22,74,6,reach=32,out=-5),.541:hold(23,78,2,reach=33,out=-7),
                .723:hold(15,69,-5,reach=29,out=-9)})
    m.arms(a,-1,{.131:hold(33,77,12,reach=27,out=-12),.264:hold(28,49,21,reach=35,out=-14),
                 .311:hold(26,62,17,reach=37,out=-11),.397:hold(56,72,27,out=19),
                 .572:hold(49,74,-8,out=27),.72:hold(22,63,21,reach=17,out=4),
                 .827:hold(18,63,17,reach=32,out=-11)})
    m.turn(a,'head',{.233:(-23,6,-8),.374:(-7,18,-2),.472:(9,31,6),.731:(-13,9,3),.92:(-21,-5,-3)})
    m.turn(a,'body',{.24:(-11,9,2),.41:(-1,4,7),.558:(2,-11,6),.85:(-9,5,1)})
    m.soften(a)
    return p


def cal():
    p=Person('dawn_cal',3,'silver',J,J,B,width=.89,bald=True,eye='wood',brow=-13,age=True,face=18)
    glasses(p)
    h=p.head
    # Two wisps above a bare brow and a short pencil beard.
    h.box('silver',0,28.56,3.975,8.592,5.386,1.633)
    for s in S:
        for j in range(4):
            p.hair.box('silver',s*(4.144+.401*(j%2)),28.896-.476*(j%2),-1.481+1.614*j,
                       2.184,3.284,2.355,rx=j*27+18,rz=23*s)
        p.hair.beam('silver',(s*3.871,30.136,-2.381),(s*2.92,31.594,-2.82),1.172)
        p.mouth.box('silver',s*1.314,26.032,-4.69,2.407,.736,.65,rz=-11*s)
        p.face.box('grey',2.994*s,26.331,-4.335,1.328,.172,.173,rz=21*s)
    for j in range(3):
        h.box('silver',-.884+.91*j,23.487,-4.451,.974,3.817-.748*abs(j-1),1.581,rx=-18,rz=(j-1)*11)
    p.robe('coal',B,3.14)
    p.cloak(J,M,18.645)
    p.cuffs(J,L)
    a=p.trim
    a.box(L,0,19.34,-2.701,3.134,6.341,.868)
    for s in S:
        a.box('jade',s*2.692,19.71,-2.814,2.973,5.649,1.186,rz=-31*s)
        p.skirt.box(J,s*4.136,8.886,-3.284,3.518,9.316,1.868,rz=-9*s)
    a.box(V,-2.78,18.492,-3.46,1.446,1.098,.727,rz=-17)
    p.skirt.box(H,-.336,9.835,-4.18,6.116,7.896,.857,rz=3)
    for j in range(6):
        p.skirt.box(U,-2.187+.19*j*j,8.376-.695*(j%2),-4.68,1.338-j*.167,1.571-j*.174,.23,rz=j*19)
    a.box(U,.718,13.36,-3.46,2.176,2.137,1.673)
    a.box(M,.717,14.504,-3.589,1.687,.671,1.53)
    a.path(G,[(3.321,14.321,-3.346),(4.325,12.587,-3.888),(3.534,10.348,-4.561)],.377)
    p.skirt.box(L,3.544,9.442,-4.742,2.311,2.359,.701)
    p.skirt.hoop(G,3.54,9.442,-5.143,1.267,.415,.567,9)
    p.skirt.beam(I,(3.54,9.44,-5.336),(2.948,10.068,-5.336),.217)
    b=p.grip[-1]
    x=-X+2.052
    codex(b,x,Y+1.459,-2.48,C,6.785)
    for s in S:
        for t in S:b.box(M,x+3.179*s,Y+1.46+t*3.229,-3.917,1.224,1.187,.485)
    b.box(G,x+3.13,Y+1.46,-3.925,1.72,1.4,.48)
    a=p.grip[1]
    a.beam(I,(X-2.163,Y-2.756,-1.847),(X+1.463,Y+3.229,-1.496),.538)
    a.box(M,X-1.731,Y-1.937,-1.815,.755,.883,.721,rz=-32)
    feather(a,X+1.169,Y+2.45,-1.49,W,-29,1.047)
    m=Motion(p,hold(18,65,21,out=2,reach=21),hold(12,58,-14,out=2,reach=18),
             torso=(-7,-2,-2),look=(-9,7,-1),step=20,pace=1.24,phase=.18,greet='nod',free=0)
    a=m.work(6.843)
    # Read the margin, make three strokes, lift the pen, turn to the crowd.
    m.arms(a,1,{.12:hold(22,72,7,out=-5,reach=38,roll=6),.17:hold(19,63,15,out=-2,reach=33),
                .21:hold(22,72,7,out=-4,reach=33),.269:hold(19,63,16,out=1,reach=29),
                .31:hold(21,67,6,out=-2,reach=26),.365:hold(14,61,16,out=1,reach=26),
                .44:hold(27,81,2,out=16),.71:hold(21,77,16,out=21),
                .837:hold(28,74,19,out=8,reach=11)})
    m.arms(a,-1,{.13:hold(18,73,-17,out=-2,reach=14),.39:hold(15,68,-21,out=-2,reach=14),
                 .62:hold(6,51,-7,out=4,reach=17),.78:hold(2,49,-6,out=4,reach=19)})
    m.turn(a,'head',{.132:(-16,15,3),.366:(-18,6,-7),.472:(-7,21,-3),.596:(14,33,6),.79:(9,-19,0)})
    m.turn(a,'body',{.238:(-11,11,-2),.369:(-11,9,-4),.56:(-1,18,3),.81:(-4,-11,-3)})
    m.soften(a)
    return p


def bell(a,x,y,z,r,*,held=False):
    # The shoulder bells have a square little crown. A wider lip on
    # the handbell gives it a very different profile on the upswing.
    if held:
        a.box(B,x,y+r*1.256,z,r*.441,r*2.256,r*.446)
        a.box(M,x,y+r*2.338,z,r*.667,r*.462,r*.656)
    for i,(w,ht) in enumerate(((.73,.538),(1.302,.851),(1.669,.326),(2.192,.329))):
        y-=ht*r*.5
        a.box(M if i==2 else G,x,y,z,r*w,r*ht+.076,r*w)
        y-=ht*r*.5
    a.box(I,x,y-.016,z,r*1.536,.211,r*1.536)
    a.box(M,x,y-r*.19,z,r*.499,r*.619,r*.499)


def nessa():
    p=Person('dawn_nessa',6,K,C,C,H,width=.954,eye='wood',brow=6,smile=1,face=12)
    family(p)
    p.locks(-1)
    for j in range(4):
        p.hair.box(K,2.583-j*1.66,31.732-abs(1-j)*.635,-3.871,2.179,2.662,2.318,rx=24,rz=-43)
    h=p.head
    h.box(C,0,31.218,1.162,9.412,1.167,7.546,rx=-6,rz=-9)
    h.box(C,3.341,26.764,4.572,3.639,2.442,2.158,rz=22)
    braid=lively(p,h,'plait',(3.916,26.593,4.648),(3.2,5,6.7))
    for j in range(7):
        d=1-2*(j%2)
        braid.box(K,4.265+.763*j+.533*d,25.879-1.465*j,4.754-.092*j,2.523-j*.126,
                  2.616,2.688-j*.11,rz=21+49*d)
        braid.box(B,4.748+.772*j,26.299-1.473*j,3.843-j*.05,2.211-j*.112,.647,.946,rz=18+32*d)
    braid.box(C,9.236,16.313,3.939,2.092,.953,2.198,rz=21)
    braid.box(K,9.918,14.924,3.765,1.823,2.122,1.662,rz=27)
    for s in S:
        braid.box(C,10.462+s*.61,15.097+s*.903,4.091,4.154,.873,.567,rz=26+s*24)
        p.arms[s].box('berry',s*X,20.313,.045,4.852,4.156,5.165,rz=12*s)
        p.arms[s].box(W,s*X,17.957,.045,4.447,1.216,4.82,rz=5*s)
        p.trim.box(L,1.765*s,21.694,-2.727,1.341,4.013,.978,rz=-s*40)
        for j in range(3):
            p.fore[s].box(L,s*X,13.957+j*.746,.033,3.91,.631,3.973,rz=s*(7-5*j))
        p.legs[s].box(M,s*2.021,3.311,-2.172,2.616,.779,.468,rz=s*18)
        p.trim.box(B,.2*s,18.221,-3.386-s*.288,1.564,12.815,.674,rz=s*41)
        p.trim.box(M,2.799*s,20.834,-3.578-s*.302,.746,1.91,.746,rz=s*34)
        bell(p.trim,s*2.894,18.806-s*1.188,-3.687-s*.478,.853)
        bell(p.skirt,5.031*s,12.351,-3.871,.908)
    bell(p.trim,.317,14.623,-4.226,1.087)
    overskirt(p,C,L,4,width=.932,open_front=True)
    a=p.grip[-1]
    bell(a,-X,Y-1.761,-1.142,2.034,held=True)
    m=Motion(p,hold(6,25,2,out=18),hold(11,39,6,out=28),
             torso=(-2,17,-2),look=(4,-11,5),step=31,pace=.887,greet='wave',free=1)
    a=m.work(5.298)
    # The first stroke is hesitant. By the second she is leaning
    # into the bell, free hand raised to beckon the rest of the crowd.
    m.arms(a,-1,{.13:hold(5,36,-12,out=24),.242:hold(45,22,71,out=36),
                 .318:hold(21,18,-29,out=29),.48:hold(13,25,7,out=22),
                 .59:hold(79,46,88,out=35),.657:hold(63,14,21,out=37),
                 .72:hold(36,14,-29,out=31),.83:hold(9,31,17,out=29)})
    m.arms(a,1,{.19:hold(13,56,12,reach=27),.399:hold(11,68,6,reach=32),
                .559:hold(41,72,13,out=55),.665:hold(69,58,29,out=42),
                .731:hold(50,47,25,out=44),.812:hold(5,31,8,out=33)})
    m.turn(a,'plait',{.256:(12,17,-7),.397:(-11,2,5),.58:(8,23,-4),.729:(-16,-3,16),.821:(6,16,-12)})
    m.turn(a,'body',{.149:(-7,23,-4),.25:(3,-11,4),.331:(-6,-17,-2),.482:(-5,22,-1),
                     .594:(9,12,7),.684:(-9,-21,-6),.897:(1,11,2)})
    m.turn(a,'head',{.161:(-13,31,8),.32:(7,9,-6),.522:(9,-23,-3),.7:(16,-28,3),.795:(10,21,2)})
    m.soften(a)
    return p


def lou():
    olive='moss'
    p=Person('dawn_lou',3,'copper',olive,olive,B,width=1.019,eye='jade',brow=11,face=10,smile=1)
    h=p.head
    curls(p,False,3)
    bun(p,1.538,31.76,3.981,3.283,True)
    for j in range(5):
        h.box(J,1.116,32.237-j*.741,-1.442+j*1.365,9.827,1.653,1.702,rx=24,rz=7)
    h.box(J,4.368,28.229,2.982,2.492,2.477,2.676,rz=19)
    tail=lively(p,h,'silk',(4.468,28.42,2.97),(-6,11,-7))
    tail.path(J,[(4.431,28.488,3.146),(7.472,26.624,4.533),(9.527,22.911,4.903)],1.881,.782)
    tail.path(J,[(4.431,28.488,3.146),(5.716,24.382,5.689),(8.243,23.76,6.086)],1.481,.766)
    earring(h,1,4.777,25.975,-.683)
    for s in S:
        p.trim.box(L,s*1.67,21.821,-2.906,4.224,1.01,1.062,rz=s*29)
        p.arms[s].box(olive,s*X,20.011,.2,4.546,4.616,5.142,rz=s*8)
        p.arms[s].box(L,s*X,17.561,.2,4.683,1.43,5.185,rz=-s*7)
        p.fore[s].box(W,s*X,16.741,.14,4.177,.763,4.444)
    overskirt(p,olive,'straw',2.926)
    ties(p,'straw')
    a=p.skirt
    a.box('sage',3.575,6.794,-4.751,3.702,3.867,1.039,rz=6)
    for j in range(4):
        a.box(L,2.024+j*.944,4.716+j*.099,-5.311,.247,.782,.228,rz=-12)
    # Bright shears and a purse embroidered with a little tree.
    a.box(J,4.12,10.991,-4.949,4.417,3.887,1.617,rz=-4)
    for j in range(3):
        a.box(G,4.124,10.958,-5.881,.277,2.869-.466*j,.25,rz=52*(j-1))
    a.box(C,4.117,13.566,-4.922,1.422,1.996,1.353)
    a.box(M,4.117,14.479,-4.92,1.664,.349,1.526)
    for i in (0,1):
        a.hoop(G,5.216+i*1.686,14.785,-4.284,.818,.354,.449,8)
        a.beam(M,(5.216+i*1.686,13.917,-4.278),(6.824-1.389*i,9.295,-4.119),.33)
    # She shows the green name inside Len's coat before refolding it.
    a=p.grip[-1]
    x=-X+1.957
    a.box('coal',x,Y-1.736,-2.596,6.689,9.894,2.991,rz=-4)
    a.box('mist',x,Y+2.859,-1.917,7.558,2.78,5.847,rx=-13,rz=-6)
    for s in S:
        a.box('iron',x+s*3.312,Y-1.556,-3.726,2.018,9.878,2.637,rz=s*11)
        a.box('grey',x+s*2.396,Y+.782,-4.456,2.497,5.128,1.991,rz=-s*36)
    for j in range(3):
        a.box(M,x-.84,Y-2.237-1.563*j,-4.315,.722,.688,.446)
    a.box(L,x+1.665,Y+.261,-5.762,2.54,2.906,.455,rz=7)
    for j in range(3):
        a.box('jade',x+1+j*.642,Y+.492-.523*j,-6.019,.342,.843,.218,rz=j*17)
    a.beam(G,(x+.64,Y+3.553,-4.641),(x+1.531,Y+1.487,-5.811),.231)
    m=Motion(p,hold(26,54,37,reach=45,out=-12),hold(23,76,7,out=2,reach=23),
             torso=(1,-6,4),look=(-6,11,-3),step=23,pace=1.049,phase=.3,greet='nod',free=0)
    a=m.work(6.114)
    m.arms(a,1,{.129:hold(24,71,19,reach=46,out=-12),.26:hold(16,51,27,reach=39,out=-3),
                .388:hold(26,56,47,reach=7,out=13),.566:hold(23,44,13,reach=17,out=7),
                .734:hold(41,59,21,reach=47,out=-14),.79:hold(39,67,32,reach=49,out=-13),
                .86:hold(34,69,28,reach=51,out=-14)})
    m.arms(a,-1,{.151:hold(28,71,6,out=-3,reach=26),.336:hold(46,56,11,out=4,reach=19,roll=9),
                 .586:hold(45,59,12,out=6,reach=14,roll=6),.778:hold(22,74,5,out=2,reach=19)})
    m.turn(a,'head',{.14:(-19,17,-7),.261:(-9,23,-3),.469:(6,-14,7),.6:(7,11,8),.831:(-15,14,-11)})
    m.turn(a,'body',{.16:(-6,12,5),.331:(-4,-13,-2),.593:(0,-26,-6),.818:(-4,9,7)})
    m.soften(a)
    return p



def partners(lead):
    # Two neighbours: one in the red of the bell tower, one in lamplight
    # blue. White cuffs accent the joined hands through the exchange.
    coat=C if lead else U
    color='raven' if lead else 'blond'
    p=Person('dawn_pip' if lead else 'dawn_fer',2 if lead else 0,color,coat,coat,B,
             brow=-4 if lead else 9,eye='wood' if lead else 'glass',face=11 if lead else 2,
             smile=1,width=.94 if lead else 1.05)
    p.locks(1 if lead else -1)
    b=p.trim
    h=p.head
    if lead:
        bun(p,-2.083,31.819,2.827,2.841,True)
        h.box(V,0,30.289,.577,9.872,1.147,8.979,rx=-6,rz=6)
        for s in S:
            earring(h,s,4.951,25.476,-1.245)
            for j in range(3):
                star(h,s*(3.724-1.473*j),30.077+j*.287,-4.42,C,.701)
        ties(p,W)
        # Separate, light-going flounces on a turning skirt. Leave the
        # lower legs free so that each crossing step stays visible.
        for j in range(3):
            w=9.824+j*1.893
            p.skirt.box(C,0,11.817-j*1.672,0,w,2.301,7.254+.92*j)
            p.skirt.box(W,0,10.668-j*1.672,0,w+.657,.556,7.793+j*.931)
            p.skirt.box(M,0,11.133-j*1.672,0,w+.391,.355,7.727+j*.931)
            for s in S:p.skirt.box('berry',s*(w*.5-1.3),11.803-j*1.669,-3.241-j*.606,2.661,1.59,1.421,rz=s*14)
    else:
        for j in range(4):
            p.hair.box(color,-3.18+j*1.72,31.98-.21*j,-3.19,2.436,3.414,2.74,rx=22,rz=41)
        p.scarf(W)
        for s in S:
            p.skirt.box(U,s*3.24,10.944,1.966,3.213,6.951,6.092,rz=-s*17)
            b.box('blue',s*2.744,18.405,-3.051,1.432,7.763,1.14,rz=-s*21)
            b.box(G,s*3.167,19.636,-3.728,.726,1.904,.563,rz=-s*21)
        tail=lively(p,p.body,'ribbon',(0,15.53,2.724),(-4,8,4))
        tail.box(U,0,10.57,4.687,8.98,9.152,1.322,rx=-21)
        tail.box(W,0,6.631,6.42,9.177,1.911,1.549,rx=-21)
    p.cuffs(coat,W,W)
    for s in S:
        p.arms[s].box(W,s*X,20.824,.1,4.603,3.243,4.769,rz=9*s)
        p.arms[s].box(M,s*X,19.237,.1,4.411,.642,4.592,rz=9*s)
        b.box(W,s*1.475,20.597,-2.869,1.067,4.855,.613,rz=-s*46)
        p.legs[s].box(L if lead else H,s*2.076,5.474,.02,4.02,3.381,4.173)
        p.legs[s].box(G,s*2.104,3.843,.031,4.137,.728,4.211)
    b.box(M,0,14.281,-2.857,8.946,1.785,1.05,rz=-9)
    for j in range(3):b.box(G,0,16.2+j*1.264,-3.219,.725,.761,.371,rz=45)
    star(b,2.373,14.034,-3.572,'glass',1.538)
    p.bend_knees()
    m=Motion(p,hold(8,16,11,out=12),hold(8,16,11,out=12),greet='bow',step=28,free=0)
    w=m.work(4.03)
    m.arms(w,1,{.21:hold(14,38,2,reach=21),.63:hold(4,78,32,reach=34)})
    m.soften(w)
    reel(p,m,lead)
    return p


def reel(p,m,lead):
    # Exactly 240 server ticks. Keys are marked on the same beats as
    # Maying.step so a client arriving mid-circle sees both partners.
    a=m.work(12,'round')
    def mark(keys):
        return {x/240:v for x,v in keys.items()}
    def angle(k,keys):
        m.turn(a,k,mark(keys))
    d=1 if lead else -1
    angle('body',{0:(-1,0,0),9:(-16 if lead else -29,9*d,-2),15:(-14 if lead else -26,9*d,-3),
        23:(3,-8*d,5),31:(-4,13*d,-6),39:(3,-14*d,4),52:(-3,6*d,1),61:(-5,-5,2),
        81:(5,12,-4),97:(4,5,7),115:(-6,-5,-9),135:(4,11,5),146:(3,5,1),
        155:(2,-23*d,11*d),171:(6,17*d,-8*d),185:(-8,22*d,4*d),
        195:(2,12*d,7),205:(1,-10*d,2),216:(-24 if lead else -17,2,-5),228:(-21,0,-4),236:(2,-4,1)})
    angle('head',{6:(-11,-4,1),14:(-17,7,4),25:(7,-6,4),42:(-3,4,-8),
        51:(12,3,2),83:(-2,-21,1),98:(13,-16,-2),123:(7,21,8),141:(11,-31*d,0),
        162:(-2,-26*d,-4),175:(-11,36*d,11),188:(5,-23*d,0),205:(7,0,4),220:(-18,-5,-6)})
    angle('hem',{8:(-17,-3,0),16:(-16,3,-2),28:(-6,18,4),46:(-14,-17,-4),
        60:(-8,3,2),77:(-14,11,-5),111:(-21,17,-3),148:(-7,-11,5),161:(-28,37*d,-4),
        178:(-29,-21*d,-8),194:(-13,16*d,6),216:(-11,0,0)})
    angle('ribbon',{15:(7,13,3),40:(-33,-11,4),78:(-48,11,-8),116:(-21,27,11),
        140:(-29,1,4),167:(-52,-25*d,14*d),189:(-18,33*d,-12*d),211:(-9,21,-11)})
    heights={0:(0,0,0),10:(0,-1.561 if lead else -.25,0),17:(0,-1.429 if lead else -.254,0),
             21:(0,.182,0),214:(0,-1.102 if not lead else -.341,0),225:(0,-1.105 if not lead else -.181,0)}
    # Stagger footfalls at the outside of the turn. Each ankle
    # counters the knee bend before its sole plants again.
    for s,side in ((1,'right'),(-1,'left')):
        bow=hold(18,83,43,reach=42,out=-9) if s==d else hold(-15,8,12,out=41)
        pair=hold(71,21,88,reach=25,out=3) if d*s==1 else hold(48,45,63,reach=23,out=5)
        rise=hold(101,29,122,reach=19,out=16)
        rest=hold(7,18,3,out=14)
        m.arms(a,s,mark({0:rest,9:bow,16:bow,26:hold(11,27,33,out=64),36:hold(21,19,36,out=31),
            44:hold(36,38,32,out=31),52:pair,59:pair,72:hold(66,36,87,reach=13,out=7),
            83:hold(39,53,47,out=23) if d*s==1 else rise,
            105:hold(32,23,51,out=79) if d*s==1 else rise,118:rise if d*s==1 else hold(36,32,51,out=72),
            132:rise if d*s==1 else hold(52,34,61,out=42),144:pair,
            153:hold(11,18,22,out=72),165:hold(38,42,72,out=92) if s==d else bow,
            176:hold(15,41,63,out=82),189:hold(-9,13,23,out=69),199:hold(18,26,16,out=21),
            210:hold(113,35,151,reach=7,out=41),217:bow,225:bow,236:rest,240:rest}))
        flex=31 if lead else 9
        leg={10:(flex*.67,s*13,s*8),16:(flex*.58,s*13,s*7)}
        knee={10:(-flex,0,0),16:(-flex,0,0)}
        foot={10:(flex*.33,0,0),16:(flex*.41,0,0)}
        for j,(x,n) in enumerate(((23,14),(38,14),(52,12),(64,11),(75,10),(85,9),(94,9),(103,9),(112,10),
                                  (122,11),(133,12),(145,10),(155,9),(164,10),(174,11),(186,12),(198,11))):
            transit=56<=x<=145
            forward=(j%2==0)==(s==d)
            lunge=(19 if transit else 32) if forward else (-9 if transit else -16)
            middle=x+n*.5
            shin=50 if forward else 6
            opening=s*(24 if transit and forward else 6)
            leg[x]=(4,1,3*s)
            leg[middle]=(lunge,s*8,opening)
            knee[x]=(-7,0,0)
            knee[middle]=(-shin,0,0)
            foot[x]=(3,0,0)
            foot[middle]=(11 if forward else 16,0,-opening*.5)
            heights[x]=(0,-.353,0)
            heights[middle]=(0,.129 if transit else .254,0)
        leg[208]=(0,0,4*s)
        leg[219]=(11 if lead else 21,7*s,s*9)
        leg[227]=(8 if lead else 21,7*s,s*9)
        knee[208]=(0,0,0)
        knee[219]=(-14 if lead else -34,0,0)
        knee[227]=(-13 if lead else -34,0,0)
        foot[208]=(0,0,0)
        foot[219]=(6 if lead else 13,0,0)
        angle('leg_'+side,leg)
        angle('shin_'+side,knee)
        angle('foot_'+side,foot)
    m.turn(a,'root',mark(heights),True)
    m.soften(a)


def write(g):
    for actor in (kit,jo,sen,cal,nessa,lou):
        actor().rig.write(g)
    for lead in (False,True):
        partners(lead).rig.write(g)
