"""The makers of Wind Street. Geometry, expressions, tools and movement
are constructed here in the same local frames as the harbour witnesses."""
from math import cos, sin, pi

from folk_art import Person, HAND as X, S, star, purse
from folk_inns import Y, G, B, H, W, L, M, I, C, earring, bun
from folk_dawn import lively, overskirt, U, J, V
from folk_motion import Motion, hold

T='straw'
Q='berry'
F='silver'
P='blossom'
BLUE='blue'


def braid(p,s,mat,x,y,z,amount):
    for k in range(amount):
        v=(k%2)*2-1
        p.hair.box(mat,s*(x+.212*v),y-k*1.135,z+.173*v,1.518,1.93,1.453,rz=-s*v*27,rx=v*23)


def ren():
    p=Person('dawn_ren',7,'grey',L,L,U,width=1.106,eye=H,face=23,age=True,brow=5,smile=1)
    b=p.body
    bun(p,1.741,31.655,4.526,3.352,True)
    for j in range(7):
        k=j-3
        p.hair.box('grey',k*1.304,30.542+.562*(j%2),-4.113+.081*k*k,1.694,1.233,1.452,rz=k*14)
        p.hair.box('grey',k*1.136,32.274+.234*(j%2),3.044,1.832,2.766,2.562,rz=-k*13)
    for s in S:
        braid(p,s,'grey',4.21,30.01,-2.86,3)
        braid(p,s,'grey',4.327,30.23,2.549,4)
        earring(p.head,s,4.821,25.253,-1.091)
        p.face.box('coal',s*2.025,29.221,-4.683,2.281,.502,.336,rz=s*4)
        p.face.box('skin',s*2.868,26.512,-4.276,.731,.201,.156,rz=s*13)
    p.head.box(C,0,31.856,-.326,9.669,1.509,9.612,rx=13,rz=3)
    p.hair.box(C,0,32.194,-.863,9.741,1.056,9.198,rx=9,rz=3)
    p.head.box(C,4.689,29.863,2.787,2.124,1.921,2.374,rz=37)
    tails=lively(p,p.head,'band_ends',(4.888,29.947,2.873),(-5,13,7))
    tails.box(C,5.857,27.792,3.924,1.874,5.134,.758,rz=28,rx=-17)
    tails.box(C,7.046,25.162,4.988,1.525,2.769,.649,rz=11)
    tails.box('berry',4.776,26.444,4.328,1.617,5.962,.701,rz=15,rx=-23)

    b.box(C,0,17.048,-2.771,7.648,6.319,.979)
    b.box(C,0,17.838,-3.416,4.851,2.747,.532)
    b.box(C,0,18.971,-3.769,5.255,.705,.606)
    p.trim.box(M,0,18.49,-4.039,.578,.559,.274)
    b.box(B,0,13.434,-.117,10.325,1.927,6.791,rz=-3)
    b.box(G,0,13.417,-3.644,2.695,1.733,.491,rz=-3)
    b.box(B,.106,13.451,-3.922,1.766,.918,.255,rz=-3)
    for s in S:
        b.box(C,s*3.253,21.265,-2.849,1.323,4.72,1.095,rz=-s*7)
        b.box(G,s*3.228,20.318,-3.571,1.667,1.614,.56)
        b.box(B,s*3.219,20.173,-3.932,.931,.743,.214)
        p.arms[s].box(L,X*s,17.642,0,4.373,1.962,4.836,rz=s*3)
        p.arms[s].box(W,X*s,17.437,0,4.483,.54,4.866)
        leg=p.legs[s]
        leg.box(C,s*2.199,9.348,0,4.197,7.149,4.577)
        leg.box(C,s*2.199,6.153,0,4.441,1.115,4.844)
        leg.box(U,s*2.163,5.053,0,4.16,1.221,4.273)
        leg.box(B,s*2.103,3.281,-.031,3.938,2.542,3.985)
        leg.box(M,s*2.791,3.421,-2.204,1.42,1.031,.576)
    k=p.legs[-1]
    k.box(C,-2.237,8.622,-2.398,3.797,3.527,.632,rz=6)
    k.hoop(W,-2.226,9.821,-2.818,.334,.193,.161,7)
    k.box(W,-2.214,8.564,-2.847,.324,2.187,.216)
    k.box(W,-2.214,9.076,-2.867,1.66,.249,.21)
    k.path(W,[(-3.61,8.414,-2.826),(-3.231,7.868,-2.826),(-2.204,7.423,-2.826),
              (-1.239,7.839,-2.826),(-.883,8.356,-2.826)],.311,.205)
    purse(p.trim,-4.233,11.741,-2.443,3.293)
    for j in range(3):
        x=-5.258+j*1.034
        p.trim.box(F,x,14.227,-3.595,.396,2.728,.433)
        p.trim.box('wood',x,15.472+j*.331,-3.656,.76,1.783,.79,rz=(j-1)*10)
        p.trim.box(M,x,14.773,-3.657,.827,.416,.825)
    # A doubled coil with bindings at the hand and at the knee.
    rope=lively(p,p.grip[1],'coils',(X,Y,-1.769),(5,9,4),.43)
    for k in range(4):
        pts=[]
        for j in range(17):
            a=j*pi/8
            pts.append((X+(2.349+.121*k)*sin(a)+.354*k,
                        Y-4.563+(4.828+.286*k)*cos(a),-1.684-.588*k+.149*sin(a*4)))
        rope.path(G if k%2 else T,pts,.747,.731,.212)
    for s in S:
        rope.box(L,X+.71+s*2.668,Y-6.552,-2.514,1.566,1.443,2.995,rz=-16*s)
        rope.hoop(G,X+s*1.24,Y-10.335,-2.369,1.781,.759,.642,11)

    m=Motion(p,hold(8,39,-2,out=22,roll=-8),hold(-27,69,29,reach=32,out=46,swing=16),
             torso=(1,-14,3),look=(1,8,-5),phase=.52,free=0,greet='nod',pace=1.06,breath=4.43)
    a=m.work(6.342)
    m.turn(a,'head',{.12:(-16,-16,3),.31:(-23,-28,-5),.58:(-21,23,2),.76:(5,21,-7),.9:(9,0,2)})
    m.turn(a,'body',{.19:(-9,-6,1),.36:(-7,5,-3),.57:(-11,19,-1),.78:(3,7,5)})
    m.arms(a,1,{.15:hold(27,47,-3,out=26),.28:hold(56,39,-9,out=14),.42:hold(27,62,4,reach=21),
                .6:hold(31,32,7,out=21),.8:hold(16,34,1,out=26)})
    m.arms(a,-1,{.22:hold(21,41,23,out=18),.4:hold(48,43,13,reach=36,out=3),
                 .57:hold(58,56,12,reach=32),.69:hold(63,17,25,out=19),.85:hold(16,23,32,out=43)})
    m.turn(a,'coils',{.21:(11,7,3),.36:(-8,14,-9),.52:(10,-8,12),.76:(-19,12,11),.92:(9,-7,-4)})
    m.soften(a)
    return p


def miri():
    p=Person('dawn_miri',1,'coal',U,L,U,width=.887,eye='chestnut',face=14,brow=8,smile=1)
    for s in S:
        bun(p,s*5.531,31.703,1.077,2.391,True)
        p.head.box(C,s*4.49,31.824,-1.274,2.34,1.682,2.263,rz=21*s)
        r=lively(p,p.head,'tie_'+('r' if s>0 else 'l'),(s*5,31,-2.72),(12,9,11),.51 if s<0 else .06)
        for j in S:
            r.box(C,s*(4.961+.636*j),31.383,-2.693,1.24,2.186,1.32,rz=s*j*49)
        r.box(C,s*5.245,29.287,-2.922,.958,4.315,.57,rz=s*17)
        r.box(C,s*6.257,27.047,-2.921,1.074,2.167,.547,rz=s*36)
        braid(p,s,'coal',4.1,29.936,-3.186,4 if s<0 else 3)
        for j in range(3):
            p.hair.box('coal',s*(.658+1.316*j),31.591-j*.62,-4.319+.151*j,
                       1.878,2.083,1.32,rz=s*(37 if j!=0 else 24))
        for j in range(5):
            p.face.box(B,s*(.741+.59*j),26.553-(j%2)*.355,-4.336,.216,.216,.166)
    p.mouth.box(B,0,25.191,-4.439,2.491,.713,.277)
    p.mouth.box(W,-.168,25.442,-4.592,1.917,.339,.15)
    p.mouth.box(P,.238,24.928,-4.605,1.228,.253,.169)
    p.scarf(V,B)
    p.body.box(G,0,22.521,2.79,9.817,3.976,5.122)
    p.body.box(V,0,22.781,4.339,7.51,2.633,3.739)
    p.cloak(V,G,15.123)
    for s in S:
        p.arms[s].box(G,s*X,19.843,.21,4.524,4.21,4.924,rz=s*6)
        p.fore[s].box(W,s*X,15.721,0,3.816,1.57,4.209)
        p.body.box(V,s*3.101,18.963,-2.291,2.526,7.911,1.843,rz=-9*s)
        p.body.box(G,s*2.403,18.873,-3.211,.821,7.829,.762,rz=-9*s)
        p.skirt.box(V,s*4.582,12.063,1.034,2.818,7.196,6.353,rz=14*s)
        p.skirt.box(G,s*5.434,8.862,1.113,2.998,.771,6.482,rz=14*s)
        k=p.legs[s]
        for j in range(5):k.box(W if j%2 else U,2.076*s,10.85-1.126*j,0,3.986,1.091,4.029)
        k.box(C,2.134*s,3.424,0,3.853,4.941,3.941)
        k.box(C,2.104*s,1.769,-.983,4.163,1.812,5.901)
        k.box(L,2.13*s,5.709,0,4.109,.854,4.135)
        k.box(B,2.124*s,.616,-.874,4.218,.863,5.912)
    p.skirt.box(U,0,12.551,-2.739,7.977,5.876,1.852)
    p.body.box(U,0,17.397,-2.811,4.66,4.728,.695)
    for x,y in ((1.78,12.824),(-1.493,11.537)):
        p.skirt.box(W,x,y,-3.787,1.047,1.131,.212,rz=21)
        for j in range(4):
            p.skirt.box(W,x-.856+.398*j,y+.763+j%2*.27,-3.817,.253,.641,.176,rz=29-15*j)
    k=p.grip[-1]
    # This sketch also appears in the rescue boat. Nothing but chalk,
    # including the five outrageous points of the moustache.
    x=-X-1.357
    y=Y+.906
    z=-2.78
    k.box('iron',x,y,z,8.615,7.643,.719)
    k.box(I,x,y,z-.432,7.948,6.944,.302)
    k.hoop(W,x,y,z-.683,2.339,.196,.188,18,-44,230)
    for s in S:
        for j in range(2):
            k.box(W,x+s*(.613+j*.941),y+2.337-j*.525,z-.681,.264,1.218,.213,rz=-s*(32+j*18))
        k.hoop(W,x+s*.963,y+.077,z-.703,.413,.197,.227,5,9,174)
        k.path(W,[(x,y-.332,z-.694),(x+s*.711,y-.55,z-.694),(x+s*1.28,y-1.122,z-.694),
                  (x+s*2.273,y-1.253,z-.694),(x+s*2.787,y-.652,z-.694)],.423,.272)
        k.box(W,x+s*3.116,y+2.484,z-.717,.211,.732,.18,rz=-37*s)
    k.hoop(W,x,y-1.156,z-.695,.633,.188,.164,6,187,351)
    p.grip[1].box(W,X,Y+.452,-1.67,.554,3.47,.582,rz=-21)

    m=Motion(p,hold(19,47,-19,out=9),hold(28,54,-6,out=13,roll=-7),torso=(-4,11,-5),
             look=(8,-6,6),phase=.09,step=31,pace=.698,greet='wave',free=1,breath=3.28)
    a=m.work(4.525)
    m.turn(a,'head',{.14:(-17,18,4),.34:(-19,22,-4),.454:(-11,21,-5),.58:(7,6,4),.68:(12,-12,-8),.84:(10,-6,3)})
    m.turn(a,'body',{.19:(-8,14,1),.41:(-11,20,-3),.53:(-1,-11,-7),.7:(4,-23,-6),.879:(1,-18,1)})
    m.arms(a,-1,{.15:hold(39,42,21,out=5,roll=9,turn=27),.4:hold(36,44,29,out=7,turn=29),
                 .551:hold(72,41,-4,roll=6),.71:hold(82,38,-7,out=29,roll=15),.86:hold(68,44,-11,out=24)})
    m.arms(a,1,{.16:hold(51,54,11,reach=41,swing=27,out=0),.22:hold(62,54,6,reach=46,swing=32,out=1),
                .29:hold(39,61,7,reach=44,swing=28,out=1),.4:hold(47,54,12,reach=46,swing=25),
                .59:hold(17,16,11,out=37),.71:hold(27,1,24,out=59),.8:hold(34,47,0,out=16)})
    m.turn(a,'leg_right',{.5:(0,0,0),.61:(40,-9,6),.72:(24,-9,4),.81:(-3,0,0)})
    m.turn(a,'leg_left',{.52:(0,0,0),.62:(-7,0,-6),.815:(0,0,0)})
    m.turn(a,'root',{.5:(0,0,0),.625:(-1.81,.667,0),.73:(-1.252,.162,0),.849:(0,0,0)},True)
    m.soften(a)
    return p


def waves(a,x,y,z,s=1,mat=L):
    a.path(mat,[(x-1.417*s,y,z),(x-.811*s,y+.162,z),(x-.447*s,y+.67,z),
                (x+.127*s,y+.921,z),(x+.542*s,y+.746,z),(x+.505*s,y+.266,z),
                (x+.879*s,y+.612,z),(x+1.342*s,y+.293,z)],.318,.192,.08)


def yun():
    p=Person('dawn_yun',3,'raven',Q,Q,'raven',width=.924,face=11,smile=1,age=True,eye=I,brow=9,
             dyes={'silk':'400e2b 70213c 9b2a54 bc4576 f29aad'})
    bun(p,1.914,33.433,1.857,2.555)
    h=p.head
    a=p.hair
    for s in S:
        a.box('raven',s*2.313,31.416,-4.268,4.411,1.929,1.726,rz=-20*s)
        a.box('raven',4.29*s,28.724,-3.059,1.218,4.326,1.658,rz=-s*11)
        bang=lively(p,h,'temple_'+('r' if s>0 else 'l'),(s*4.116,29.533,-3.085),(-6,3,2),.3*s)
        bang.box('raven',s*4.223,24.131,-3.136,1.19,8.424,1.446,rz=s*3)
        bang.box('raven',s*4.181,20.437,-3.341,.832,2.716,1.095,rx=4)
        p.face.box(I,s*3.033,28.412,-4.746,.603,.213,.209,rz=19*s)
    hair=lively(p,h,'heron_mane',(0,30,3.35),(-4,6,3),.471)
    for i in range(5):
        hair.box('raven',(i-2)*1.922,23.816,4.663+.303*(i%2),2.67,16.324-abs(i-2),2.621,
                 rz=(i-2)*4,rx=-10)
    a.path('cloud',[(4.607,29.086,-3.649),(3.728,30.17,-4.81),(1.412,32.191,-4.83),
                   (.115,32.845,-3.591),(-.841,32.911,-.402)],1.121,1.291,.29)
    for i in range(2):
        a.box(M,3.338,33.332+i*.997,1.23-i*.641,9.762,.371,.391,rz=13*i-3)
        a.box(G,7.734,33.108+i*2.077,1.23-i*.641,1.171,.589,.572,rz=13*i-3)
    fold=lively(p,h,'crane',(7.594,33.14,1.075),(5,18,12),.25)
    fold.box(M,7.6,31.846,1.133,.145,2.623,.164)
    fold.box(P,7.6,30.327,1.092,1.115,1.136,.653,rz=45)
    for s in S:fold.box(P,7.6+s*.893,30.616,1.112,1.283,.486,.74,rz=29*s)

    overskirt(p,'silk',G,2.137,width=.907)
    p.skirt.box(L,0,6.232,.374,10.878,11.742,7.364)
    p.skirt.box('silk',0,6.057,-3.488,3.689,11.517,.876)
    p.skirt.box(G,0,1.859,-3.987,3.768,.719,.438)
    for s in S:
        p.body.box(L,s*1.421,20.228,-2.883,.984,6.421,.726,rz=-s*39)
        p.body.box('silk',s*2.176,19.833,-3.093,1.328,6.944,.719,rz=-s*39)
        p.skirt.box(Q,s*3.39,8.127,-4.336,4.911,9.069,.992,rz=s*14)
        p.skirt.box(G,s*3.883,4.087,-4.867,5.291,.625,.526,rz=s*15)
        waves(p.skirt,s*3.798,5.311,-4.993,s)
        sleeve=p.fore[s]
        sleeve.box(Q,s*X,15.193,1.516,4.637,5.736,8.013)
        sleeve.box('silk',s*X,15.212,3.821,4.896,6.44,5.295)
        sleeve.box(L,s*X,12.954,2.116,4.83,.829,9.163)
        sleeve.box(G,s*X,13.543,2.116,4.895,.438,9.254)
        p.arms[s].box(P,s*X,18.045,0,4.163,.774,4.643)
        p.arms[s].box(L,s*X,17.532,0,4.183,.377,4.659)
    p.body.box(J,0,14.266,-.09,9.663,2.491,6.997)
    for s in S:
        p.trim.box(J,s*1.74,14.217,-3.983,3.169,2.293,1.255,rz=s*18)
        tie=lively(p,p.body,'sash_'+('r' if s>0 else 'l'),(.511*s,14.199,-4.281),(-4,2,3),.1*s)
        tie.box(J,s*.866,10.556,-4.61,1.621,7.823+s*.851,.738,rz=s*9)
        tie.box(G,s*1.486,6.593-.41*s,-4.647,1.578,.59,.762,rz=s*9)
    star(p.trim,0,14.175,-4.667,G,.918)
    a=p.grip[-1]
    a.box(B,-X,Y+1.838,-1.811,.451,9.773,.447,rz=-6)
    a.box(G,-X+.373,Y+5.501,-1.834,.807,1.184,.766,rz=-6)
    a.box(I,-X+.481,Y+6.557,-1.826,.934,1.303,.82,rz=-6)
    a.box(I,-X+.66,Y+7.482,-1.811,.467,.816,.421,rz=-17)
    # The split bamboo frame, tide marks and yellow silk tassel.
    a=p.grip[1]
    x,y,z=X-2.54,Y-.12,-2.472
    a.box(J,x,y,z,5.66,5.66,.46,rz=45)
    a.hoop(G,x,y,z-.18,4.07,.272,.348,4)
    for i in range(2):a.box(G,x,y,z-.447,8.368,.226,.24,rz=i*90)
    for s in S:
        waves(a,x+1.727*s,y-1.079,z-.467,s,W)
        a.box(L,x+s*1.202,y+1.693,z-.411,.574,.573,.254,rz=45)
    star(a,x,y,z-.571,G,.576)
    tail=lively(p,a,'kite_tail',(x,y-4,z),(-9,4,11),.441)
    tail.box(G,x,y-4.866,z,.279,1.874,.356)
    tail.hoop(G,x,y-4.324,z,.411,.277,.323,8)
    for i in (-1,0,1):tail.box(G,x+i*.389,y-6.419,z,.444,2.412,.504,rz=i*6)

    m=Motion(p,hold(24,59,-12,out=6,reach=16,turn=6),hold(22,66,-11,out=8,roll=-16),
             torso=(2,-4,1),look=(-7,0,1),phase=.27,greet='bow',free=0,step=17,pace=1.228,breath=5.52)
    a=m.work(7.145)
    m.turn(a,'head',{.15:(-22,-19,-7),.33:(-19,-14,1),.47:(-11,9,6),.66:(2,-7,7),.81:(8,-19,-6)})
    m.turn(a,'body',{.14:(-6,3,1),.42:(-6,9,-1),.66:(2,-12,3),.81:(3,-17,0)})
    m.arms(a,-1,{.14:hold(29,58,9,reach=21,swing=11,roll=47),.31:hold(32,43,16,reach=33,swing=14,roll=47),
                 .4:hold(21,42,21,reach=29,roll=38),.56:hold(18,51,0,roll=-17),.8:hold(11,47,1,roll=-23)})
    m.arms(a,1,{.12:hold(38,43,15,reach=9,turn=-6),.33:hold(27,41,22,reach=12),
                .493:hold(32,52,2,reach=9,roll=12),.68:hold(63,42,-8,reach=16,roll=6),.8:hold(74,43,-19,out=18)})
    m.turn(a,'kite_tail',{.36:(-13,6,-16),.52:(-3,8,14),.73:(17,4,-12),.89:(3,-7,6)})
    m.soften(a)
    return p


def nim():
    p=Person('dawn_nim',6,'copper',U,U,'coal',width=.992,brow=11,face=2,eye='wood',smile=1)
    h=p.head
    h.box(J,0,30.129,-.219,9.541,1.56,9.288,rz=-4)
    h.box('jade',0,30.282,-.314,9.664,.476,9.413,rz=-4)
    for s in S:
        for j in range(4):
            x=s*(1.318+j*1.152)
            p.hair.box('copper',x,32.731-j*.589,-3.298+j*.54,1.73,3.692,1.83,
                       rx=-27+j*7,rz=-s*(14+12*j))
            p.hair.box('copper',s*4.683,30.278-.779*j,-2.174+j*1.751,
                       1.896,3.536,1.744,rx=-19-j*5,rz=s*(11*j+11))
            if j!=0:p.hair.box('chestnut',s*(5.341-j*.231),28.61-j*.864,2.336,
                             2.255,3.141,2.557,rx=-47,rz=s*24)
        p.face.box(H,s*2.48,26.52,-4.37,.307,.198,.217)
        p.face.box(H,s*2.916,26.617,-4.34,.23,.184,.205)
    p.hair.box('copper',-.722,31.858,-4.737,1.355,3.575,1.281,rz=28)
    p.mouth.box(B,0,25.326,-4.427,2.316,.783,.259,rz=-4)
    p.mouth.box(W,-.033,25.583,-4.596,1.971,.333,.147,rz=-4)
    streamer=lively(p,h,'streamer',(4.671,30.419,3.642),(11,14,13))
    for j in (0,1):
        streamer.box(J,6.377,30.021-1.482*j,4.577+j,5.038,.926,.548,ry=-23,rz=9-23*j)
        streamer.box(J,9.163,30.122-2.334*j,5.744+j,2.428,.868,.479,ry=-17,rz=-27+34*j)
    p.stash()
    for j in range(7):
        p.body.box(L if j%2==0 else J,0,21.729-.984*j,-2.815,4.913,1.011,.47)
    for s in S:
        p.body.box(U,s*3.011,18.033,-3.289,2.826,9.187,1.341,rz=-s*4)
        p.body.box(B,s*3.506,19.986,-4.127,1.138,7.163,.682,rz=9*s)
        p.trim.box(M,s*3.549,19.671,-4.624,1.473,1.243,.471)
        p.arms[s].box(BLUE,s*X,17.421,0,4.216,1.487,4.642)
        p.fore[s].box(B,s*X,14.251,0,3.701,2.282,3.967)
        for j in range(3):p.fore[s].box(H,s*X,13.421+j*.82,0,3.813,.353,4.064,rz=s*2)
        k=p.legs[s]
        k.box('coal',s*2.221,8.376,0,4.42,6.527,4.51)
        k.box('coal',s*2.221,5.678,0,4.686,1.434,4.639)
        k.box(B,2.082*s,4.408,.02,4.127,1.096,4.071)
        k.box(G,2.255*s,4.574,-2.229,1.515,1.397,.341,rz=s*6)
        k.box(B,2.255*s,4.574,-2.418,.791,.656,.202,rz=s*6)
        k.box(T,2.077*s,2.827,0,3.891,.647,3.895,rz=-s*5)
        waves(p.skirt,s*3.316,11.587,-3.56,s)
        p.skirt.box(U,s*3.168,12.729,-2.721,3.553,3.453,.987,rz=s*4)
    p.legs[1].box(H,2.682,7.468,-2.349,2.133,2.572,.29,rz=11)
    p.body.box(G,0,13.743,-.177,9.317,1.788,6.241,rz=4)
    p.trim.box(V,-1.552,13.528,-3.454,2.272,2.233,.973,rz=-11)
    tail=lively(p,p.body,'gold_ends',(-1.488,13.314,-3.318),(5,4,7),.26)
    for j in range(2):
        tail.box(G,-1.314-1.476*j,10.613,-3.557,1.463,6.296-j,.695,rz=13*j-7)

    carp=lively(p,p.pack,'mascot',(5,22.5,4.657),(12,19,18),.38)
    carp.box(V,6.84,20.34,4.764,3.046,4.514,2.844,rz=34)
    carp.box('copper',5.661,21.914,4.648,3.239,2.14,3.006,rz=34)
    carp.box(L,5.137,22.878,4.731,3.264,.589,3.247,rz=34)
    carp.hoop(W,6.267,21.878,3.046,.647,.365,.286,10)
    carp.box(I,6.267,21.878,3.033,1.057,1.054,.18,rz=25)
    for j in range(3):
        carp.box(V if j%2 else C,8.883-j*.827,17.433-j*.29,4.424+.182*j,
                 .83,3.62,.792,rz=52-19*j)
        carp.box(G,6.533+j*.388,20.182-.535*j,3.208,1.913,.27,.361,rz=33)
    # The reel turns around the wrist while the left hand pays out line.
    a=p.grip[1]
    x,y,z=X-1.145,Y+.413,-2.432
    spool=a.joint('bobbin',x,y,z)
    for i in range(3):
        spool.box(U,x,y,z-i*.131,5.729,5.746,2.146,rz=i*26)
    spool.hoop(V,x,y,z-1.618,3.182,.524,.521,16)
    spool.hoop(L,x,y,z-.117,3.193,.541,1.722,16)
    spool.hoop(V,x,y,z+1.021,3.219,.531,.66,16)
    for i in range(4):
        spool.box('copper',x,y,z-1.715,6.417,.477,.522,rz=45*i)
    a.box(G,x,y,z-2.04,1.519,1.494,.892,rz=22)
    a.box(H,x-.714,y,z-2.818,2.641,.534,.732)
    a.box(M,x-1.975,y,z-3.175,.642,.666,1.355)
    p.grip[-1].box(L,-X,Y+.674,-1.582,.134,5.677,.17,rz=-29)
    p.grip[-1].box(V,-X+.737,Y+2.055,-1.601,.751,.829,.54,rz=42)

    m=Motion(p,hold(12,56,-6,out=10,reach=9,turn=6),hold(71,46,-13,out=34,roll=-12),
             torso=(7,13,6),look=(19,20,3),phase=.42,pace=.869,breath=3.82,greet='nod',free=0)
    a=m.work(5.836)
    m.turn(a,'head',{.15:(27,17,7),.22:(31,7,9),.39:(22,-13,6),.55:(29,-24,-1),
                     .67:(19,-14,-4),.76:(-18,-9,6),.91:(4,7,4)})
    m.turn(a,'body',{.17:(5,2,1),.29:(11,-9,4),.54:(13,-6,5),.72:(6,-8,2),.87:(-5,6,-1)})
    m.arms(a,-1,{.16:hold(91,35,-19,out=33),.21:hold(59,68,-14,out=29),
                 .31:hold(119,17,-25,out=46),.51:hold(87,31,-6,out=34),
                 .63:hold(98,23,-6,out=26),.79:hold(31,47,-8,reach=34),.893:hold(48,26,-18,out=14)})
    m.arms(a,1,{.16:hold(24,66,3,reach=13),.24:hold(9,26,7,out=15),.41:hold(16,49,-1),
                .52:hold(27,67,-6,reach=18),.63:hold(6,37,-5,out=17),.8:hold(21,42,26,reach=12)})
    m.turn(a,'bobbin',{.12:(0,0,23),.21:(0,0,96),.31:(0,0,159),.49:(0,0,98),
                       .65:(0,0,51),.751:(0,0,12),.82:(0,0,-58),.93:(0,0,-22)})
    m.turn(a,'mascot',{.24:(-15,17,13),.39:(7,-14,-21),.65:(14,-8,9),.81:(5,16,-11)})
    m.turn(a,'leg_left',{.16:(11,0,-11),.3:(18,0,-17),.51:(19,0,-16),.78:(6,0,-7)})
    m.turn(a,'leg_right',{.16:(-8,0,9),.33:(-13,0,16),.52:(-12,0,14),.78:(-2,0,6)})
    m.turn(a,'root',{.157:(.338,-.35,0),.32:(.523,-.794,.17),.56:(.47,-.762,0),.811:(.1,-.126,0)},True)
    m.soften(a)
    return p


def tob():
    # The brothers have the same eyes and chestnut-red shocks of hair.
    # There is no permanent moustache. He raises the drawing on his palm.
    p=Person('dawn_tob',6,'chestnut',BLUE,BLUE,'coal',width=1.11,brow=9,eye='wood',face=2,smile=1)
    h=p.head
    p.locks(-1)
    for s in S:
        for j in range(4):
            p.hair.box('copper',s*(3.691+.382*j),29.242-.573*j,-3.051+1.483*j,
                       1.576,2.261,1.724,rx=j*16,rz=s*(14+j*11))
        p.face.box(H,s*2.48,26.53,-4.37,.31,.21,.217)
        earring(h,s,4.899,25.003,-.73)
        p.arms[s].box(U,X*s,17.371,0,4.183,2.039,4.682)
        p.arms[s].box(W,X*s,17.669,0,4.279,.526,4.753)
        p.arms[s].box(G,X*s,16.695,0,4.279,.442,4.753)
        p.body.box(U,s*2.347,19.284,-3.221,2.714,7.55,.833,rz=18*s)
        p.body.box(L,s*1.633,19.926,-3.786,.641,7.069,.558,rz=21*s)
        p.skirt.box(BLUE,s*3.939,11.437,.224,3.038,4.569,6.411,rz=13*s)
        p.skirt.box(U,s*4.264,9.627,.217,3.226,.904,6.675,rz=13*s)
        k=p.legs[s]
        k.box(U,s*2.181,8.77,0,4.173,5.918,4.293)
        k.box(B,s*2.161,4.961,.12,4.231,2.51,4.26)
        k.box(H,s*2.161,6.041,.12,4.319,.992,4.371)
    h.box(V,0,32,0,10.169,2.836,9.816,rz=5)
    h.box(V,0,33.66,.077,8.122,2.313,7.651,rz=5)
    h.box(G,0,30.835,-.093,10.41,1.176,10.007,rz=5)
    h.box('copper',-.18,30.471,-4.533,2.416,1.499,.881,rz=-32)
    h.box(C,-3.46,31.238,-5.219,1.289,1.157,.371,rz=32)
    p.scarf(C)
    for j in range(3):
        p.trim.box(G,1.262,14.829+j*1.832,-3.992,.762,.792,.425)
    purse(p.body,4.675,12.364,-2.76,3.049)
    hand=p.fore[1]
    hand.box('skin',X,12.251,-1.052,3.834,3.051,3.343)
    # The back of the hand faces the listener as the forearm comes up.
    for s in S:
        hand.path(I,[(X,Y,-2.829),(X+s*.576,Y+.183,-2.849),
                     (X+s*1.161,Y-.264,-2.832),(X+s*1.765,Y+.391,-2.844)],.414,.227)
    p.fore[-1].box(T,-X,14.617,0,3.727,.45,3.793)
    p.fore[-1].box(J,-X,15.208,0,3.758,.643,3.811)
    m=Motion(p,hold(7,33,0,out=16),hold(12,51,3,out=13,reach=18),torso=(-3,-9,1),
             look=(-2,16,-5),step=24,pace=1.078,phase=.39,greet='wave',free=-1,breath=5.083)
    a=m.work(6.173)
    m.turn(a,'head',{.146:(-27,-16,8),.32:(-17,-21,-3),.53:(0,4,0),.61:(3,-7,-5),
                     .7:(9,-8,5),.81:(8,1,2),.92:(-2,5,-2)})
    m.turn(a,'body',{.18:(-9,-8,5),.34:(-11,1,4),.49:(1,4,0),.73:(6,-9,-4),.88:(-4,-8,1)})
    m.arms(a,1,{.21:hold(18,76,-34,reach=11,out=19),.319:hold(24,68,-43,reach=21,out=13),
                .49:hold(36,111,5,reach=34,swing=27,out=-19),.66:hold(39,112,6,reach=36,swing=29,out=-17),
                .737:hold(45,97,4,reach=31,swing=27,out=-16),.86:hold(23,48,-12,out=19)})
    m.arms(a,-1,{.23:hold(21,63,2,reach=29),.44:hold(6,33,0,out=13),
                 .61:hold(-2,21,0,out=19),.87:hold(17,58,0,out=21)})
    m.soften(a)
    return p


def write(g):
    for create in (ren,miri,yun,nim,tob):
        create().rig.write(g)
