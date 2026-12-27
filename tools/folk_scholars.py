"""Sorel's sky. Each tool and ornament is drawn around its working pivot."""
from math import cos, sin, pi

from folk_art import Person, S, HAND as X, star, purse
from folk_dawn import lively, curls, U, J, V, K
from folk_inns import Y, G, B, H, W, L, M, I, C, earring, beard, bun
from folk_motion import Motion, hold

R='raven'
P='blossom'
T='glass'
D='blue'
Z='jade'


def sparks(a,x,y,z,r=.56):
    a.box(G,x,y,z,r*.42,r*3.77,r*.35)
    a.box(G,x,y,z,r*3.39,r*.43,r*.39)
    a.box('lantern',x,y,z-r*.124,r*1.01,r*.973,r*.348,rz=45)


def noon(h,x,y,z,r):
    h.hoop(G,x,y,z,r,.334,.357,12)
    h.box(M,x,y,z+.115,r*1.578,r*1.643,.48,rz=45)
    h.box(G,x,y,z-.116,r*1.339,r*1.469,.33)
    for j in range(8):
        a=j*pi/4
        h.beam(G,(x+r*cos(a),y+r*sin(a),z),(x+r*1.684*cos(a),y+r*1.684*sin(a),z),r*.33,.52)
    for s in S:h.box(B,x+.339*r*s,y+r*.104,z-.329,.241*r,.221*r,.29,rz=12*s)
    h.box(H,x,y-r*.324,z-.369,r*.471,.173,.19)


def lens(h,x):
    # The shoulder is fully extended. Rest the eyepiece above the fist
    # and extend the large drawtube past the focus ring.
    h.box(B,x,Y+.488,-.196,1.674,5.94,1.641)
    h.box(M,x,Y+2.761,-.244,2.136,2.354,2.039)
    for z,r,l,c in [(1.839,.575,1.71,B),(.458,.726,2.271,M),(-1.84,.944,3.49,H),
                    (-4.415,1.213,2.474,B),(-7.346,1.633,3.468,H),(-9.41,1.864,1.014,M)]:
        for a in (0,45):h.box(c,x,Y+3.97,z,r*1.825,r*1.825,l,rz=a)
        h.hoop(G,x,Y+3.97,z-l*.423,r,.33,.482,8)
    h.hoop(I,x,Y+3.97,-9.921,1.534,.41,.298,12)
    for a in (0,45):h.box(T,x,Y+3.97,-9.98,2.442,2.442,.209,rz=a)
    h.box('wisp',x-.661,Y+4.757,-10.129,1.024,.433,.213,rz=33)
    h.box('wisp',x+.739,Y+3.444,-10.183,.433,.518,.127)


def sorel():
    p=Person('dawn_sorel',7,'cloud',U,U,'violet',width=1.085,eye=H,brow=13,smile=1,age=True,face=10)
    h,b=p.head,p.body
    curls(p,False,2)
    p.cuffs(U,G)
    p.robe(U,G,1.17)
    p.cloak('violet',G,18)
    for s in S:
        bun(p,s*5.498,30.59,2.638,2.826,True)
        for j in range(3):
            p.hair.box(W,s*(3.68+j*.9),30.872+j*.571,-3.34+j,.987,2.182,2.324,rx=39,rz=46*s)
        h.hoop(G,s*1.939,27.516,-4.925,1.315,.254,.322,12)
        h.beam(G,(s*3.236,27.432,-4.868),(s*4.85,27.561,.084),.241,.288)
        h.path(G,[(0,32.15,-4.911),(s*3.342,31.859,-4.984),(s*5.29,30.687,-3.554),(s*5.01,29.41,.074)],.416)
        sparks(h,s*3.67,31.766,-5.34,.672)
        h.box(G,s*5.27,26.213,-.484,.412,1.681,.433)
        sparks(h,s*5.27,25.315,-.684,.813)
        p.face.box('berry',s*2.67,26.083,-4.276,1.635,.334,.163)
        for i in range(2):
            b.box(G,s*(1.226+i*1.311),20.112,-3.155,.564,6.279-i*.464,.391,rz=-s*29)
        p.arms[s].box(G,X*s,22.074,.134,4.883,1.53,5.015,rz=-s*9)
        noon(p.arms[s],X*s,22.022,-2.636,1.469)
        # Bell sleeves fan out beyond the elbow.
        a=p.fore[s]
        for j in range(3):
            a.box(G if j==2 else U,X*s,16.978-j*1.106,.146,4.271+.441*j,1.309 if j!=2 else .551,4.431+.428*j)
        sparks(a,X*s,16.35,-2.386,.528)
        p.skirt.box('violet',s*3.84,6.612,-3.396,2.36,9.91,1.5,rz=8*s)
        for j in range(3):
            sparks(p.skirt,(3.784+.747*(j%2))*s,4.111+j*3,-4.317,.361+.117*j)
        p.skirt.box(G,s*4.723,3.033,-4.179,2.223,.351,.227,rz=27*s)
    h.box(G,0,27.638,-4.932,1.37,.25,.35)
    sparks(h,0,32.44,-5.138,1.253)
    p.mouth.box('lip',0,25.401,-4.465,2.254,1.015,.206)
    p.mouth.box(W,0,25.656,-4.623,1.977,.327,.167)
    noon(p.skirt,0,5.957,-4.227,1.836)
    orr=lively(p,b,'dial',(3.321,14.256,-3.759),(3,11,7))
    orr.hoop(G,3.27,12.206,-3.944,1.912,.358,.46)
    orr.box(M,3.27,12.206,-4.124,.36,3.925,.376,rz=-26)
    orr.box(G,3.27,12.206,-4.354,4.233,.372,.397,rz=17)
    orr.box('lantern',3.27,12.206,-4.674,1.485,1.498,.517,rz=27)
    cage=lively(p,orr,'firefly',(4.597,11.147,-4.068),(12,4,15),.61)
    cage.box(G,4.644,10.221,-4.171,.453,2.619,.466)
    cage.box('lantern',4.679,8.151,-4.099,1.536,2.082,1.64)
    for s in S:
        cage.box(G,4.679,8.151+s*1.147,-4.099,1.942,.618,2.038)
        cage.box(M,4.679+s*.824,8.151,-5,.298,2.547,.261)
    lens(p.grip[-1],-X)
    m=Motion(p,hold(14,41,2,out=17,reach=14,swing=58),hold(29,51,41,out=18,turn=7),
             step=18,pace=1.21,greet='wave',free=1,look=(5,-4,7),breath=5.349)
    a=m.work(7.332)
    m.turn(a,'body',{.169:(-3,-5,0),.298:(4,-9,2),.526:(5,12,2),.646:(4,9,1),.82:(-6,0,0)})
    m.turn(a,'head',{.125:(-9,11,4),.274:(12,6,1),.512:(13,6,1),.63:(10,7,1),.812:(-13,24,4)})
    m.arms(a,-1,{.144:hold(43,51,16,out=24),
                  .234:hold(89,21,13,reach=17,out=14),
                  .292:hold(108,11,12,reach=23,out=6),.512:hold(108,11,13,reach=23,out=6),
                  .638:hold(106,13,9,reach=23,out=6),.727:hold(56,61,16,out=21),
                  .85:hold(31,66,32,out=19,turn=15)})
    m.arms(a,1,{.175:hold(3,54,5,out=17,swing=34),.266:hold(46,36,-3,out=15,reach=28,swing=25),
                .564:hold(41,46,-6,out=19,reach=33,swing=23),.794:hold(14,33,5,out=22,reach=17,swing=38)})
    m.soften(a)
    return p


def atlas(p):
    # Use coordinates local to a rigid spine. Hinge a single flyleaf
    # from there when Tal loses his place.
    a=p.grip[1]
    x=X-5.154
    y=Y+.186
    z=-3.319
    a.box(U,x,y,z,1.321,7.773,1.312)
    a.box(L,x,y,z+1.165,.785,7.361,1.386)
    for j in (-3.574,-2.875,0,2.875,3.574):
        a.box(G,x,y+j,z,1.398,.258,1.473)
    for s in S:
        q=x+3.183*s
        a.box(U,q,y,z+1.013,5.907,7.932,.663,ry=-s*21)
        a.box(L,q-.34*s,y,z+1.796,5.398,7.193,1.515,ry=-s*21)
        a.box(W,q-.562*s,y+.072,z+2.504,5.455,7.107,.27,ry=-s*21)
        for j in S:
            a.box(G,q,y+3.579*j,z+.636,5.82,.211,.254,ry=-s*21)
            a.box(G,q+2.57*j*s,y,z+.611+.986*j,.263,7.488,.244)
            for k in S:
                a.box(G,q+2.064*j*s,y+3.06*k,z+.462+.758*j,.654,.629,.209,rz=45)
    sparks(a,x+3.133,y+.398,z+.52,1.037)
    # White whale swimming over the lettering.
    a.box(T,x-2.967,y-.131,z+.378,3.107,1.61,.312,ry=21)
    a.box(W,x-3.048,y-.811,z+.331,3.287,.479,.388,ry=21)
    a.box(I,x-4.011,y+.18,z+.596,.336,.343,.326)
    a.box('glass',x-1.369,y+.59,z-.258,1.534,.727,.278,rz=36)
    for j in range(2):
        a.box(M,x-3.133,y-2.441+j*.381,z+.58,3.271-.661*j,.187,.277,ry=21)
    leaf=a.joint('flyleaf',x,y,z+1.819)
    leaf.box(W,x+2.642,y,z+1.781,5.341,7.034,.25)
    for j in range(8):
        leaf.box(M,x+2.27,y+2.61-.712*j,z+1.931,2.691+.576*(j%3),.187,.148)
    w=lively(p,a,'bookmark',(x-1.104,y+2.42,z+1.56),(17,0,-8))
    w.box(L,x-1.43,y+4.301,z+1.72,.579,3.194,.423,rz=15)
    for s in S:
        w.box(W,x-1.839+s*.736,y+6.002,z+1.712,1.991,1.077,.816,rz=36*s)


def tal():
    p=Person('dawn_tal',3,'copper',B,'sage','iron',width=.911,eye=D,brow=-16,smile=1,face=27)
    h=p.head
    curls(p,True,2)
    for j in range(5):
        for k in range(2):
            p.hair.box('copper',-4.82+j*2.295,31.33+.652*k+.891*(j%2),-1.834+k*3.192,
                       3.728,3.527,4.218,rz=27+43*j,rx=-21+j*9)
        p.hair.box(V,-4.386+j*2.261,31.938+.72*(j%2),-4.007,1.675,.521,.936,rz=26-14*j)
    h.box('copper',.131,31.37,-4.228,2.079,3.968,2.771,rx=12,rz=41)
    p.scarf(C,'berry')
    for s in S:
        h.box(K,s*5.071,28.977,.953,1.22,4.523,3.816,rx=-29)
        for i in range(5):p.face.box(H,s*(1.322+.489*i),26.502-.336*(i%2),-4.34,.221,.233,.248)
        a=p.arms[s]
        a.box('sage',X*s,17.74,0,4.714,2.342,4.967)
        a.box('moss',X*s,18.482,.044,4.77,.381,5.061)
        a.box(L,X*s,17.242,0,4.716,.341,4.992)
        p.trim.box(H,s*2.796,18.022,-2.64,.947,7.341,.642,rz=s*(-11))
        p.trim.box(M,s*2.69,16.668,-3.031,1.31,.754,.363)
        p.legs[s].box('mist',s*2.041,6.726,0,4.12,1.387,4.421)
        p.legs[s].box(G,s*2.074,4.143,-1.947,1.59,1.081,.328)
        p.legs[s].box(B,s*2.074,4.143,-2.11,.827,.545,.241)
    end=lively(p,p.body,'scarf',(3.423,22.63,1.44),(11,9,7))
    end.box(C,4.485,15.476,3.997,2.988,15.61,1.88,rx=-18,rz=11)
    for j in range(4):end.box('berry',4.802+j*.746,7.018,6.521,.436,2.302,.545,rz=9-j*4)
    end.box(V,5.919,9.116,6.175,3.083,.547,2.11,rx=-16,rz=11)
    sat=lively(p,p.body,'satchel',(-3.692,13.73,-2.081),(9,4,4),.57)
    sat.box(H,-4.286,10.937,-1.945,3.879,4.953,2.794,rz=-12)
    sat.box(B,-4.085,12.007,-2.27,3.964,2.747,3.035,rz=-12)
    sat.box(G,-4.216,11.257,-3.929,1.343,1.386,.556,rz=-11)
    scroll=lively(p,p.body,'scroll',(3.238,13.265,-2.394),(-4,9,11))
    scroll.box(L,3.449,10.052,-2.617,2.164,7.357,2.031,ry=33,rz=9)
    scroll.box(C,3.347,10.933,-2.617,2.238,.797,2.119,ry=33,rz=9)
    atlas(p)
    holdbook=hold(47,52,-19,reach=9,out=3)
    m=Motion(p,holdbook,holdbook,step=25,pace=.928,free=0,greet='nod',look=(-14,3,2),torso=(-5,4,-1),phase=.453)
    a=m.work(5.671)
    m.turn(a,'head',{.08:(-15,-13,3),.258:(-24,-4,4),.361:(-14,17,-2),.483:(-18,11,-2),
                     .546:(-21,-3,-4),.663:(-12,8,3),.771:(6,19,1),.86:(2,23,6)})
    m.turn(a,'body',{.273:(-7,-5,2),.563:(-3,6,0),.764:(1,11,-1),.859:(1,13,-2)})
    for s in S:
        m.arms(a,s,{.148:hold(51,48,-17,reach=9,out=3),.421:hold(51,47,-15,reach=9,out=3),
                    .63:hold(48,49,-18,reach=9,out=3),.802:hold(31,57,-36,reach=12,out=4),
                    .86:hold(32,59,-34,reach=12,out=4)})
    m.turn(a,'flyleaf',{.001:(0,-21,0),.289:(0,-21,0),.4:(1,-44,1),.51:(-1,-121,2),
                        .533:(-2,-149,0),.572:(1,-136,0),.658:(0,-157,0),.981:(0,-157,0)})
    m.soften(a)
    return p


def lily(a,x,y,z,r):
    for j in range(6):
        t=j*pi/3+.34
        a.box('berry',x+r*.6*cos(t),y+r*.6*sin(t),z,r*1.312,r*.722,r*.519,rz=t*180/pi)
        a.box(P,x+r*.66*cos(t),y+r*.66*sin(t),z-r*.218,r*1.324,r*.621,r*.461,rz=t*180/pi)
        a.box(W,x+r*cos(t),y+r*sin(t),z-r*.453,r*.439,r*.156,r*.184,rz=t*180/pi)
    a.box(G,x,y,z-r*.619,r*.572,r*.583,r*.517,rz=32)


def butterfly(p):
    h=lively(p,p.grip[-1],'angler',(-X,Y,-2.14),(8,-17,7),.271)
    x=-X
    y=Y+2.427
    z=-2.419
    h.box(R,x,y,z,.646,.722,3.461,rx=-7)
    h.box(I,x,y+.193,z-1.666,.871,.781,.833)
    for s in S:
        h.beam(I,(x,y+.362,z-1.914),(x+s*.834,y+1.266,z-2.72),.158)
        h.box('wisp',x+s*.834,y+1.266,z-2.72,.356,.352,.391)
        h.beam(I,(x,y,z),(x+s*.883,y-1.243,z-.4),.153)
        a=h.joint('wing_'+str(s+1),x+.25*s,y,z)
        for j in range(5):
            u=x+s*(.586+.822*j)
            v=z-.59-.637*j
            span=1.47+sin(.731*j)*2.581
            a.box(I,u,y,v,.92,.37,span+.722)
            a.box(D if j>2 else T,u,y,v-.251,.881,.464,span)
            a.box('wisp' if j<3 else T,u,y,v-.133,.856,.488,span*.569)
            a.box(I,u,y,v-.34,.946,.603,.153,ry=17*s)
            a.box(W,u,y,v-span*.5-.219,.254,.544,.26)
            if j<4:
                a.box(I,u,y,z+.947+.214*j,.893,.41,2.297)
                a.box('blue',u,y,z+.807+.227*j,.861,.476,1.427)
                a.box('wisp',u,y,z+.806+.221*j,.853,.545,.574)
        a.box(I,x+s*4.487,y,z-3.388,.558,.421,2.684)
        a.box('gem',x+s*4.402,y,z-3.912,.681,.501,.791)
        p.motion.append(('wing_'+str(s+1),(0,s*7,s*32),.673))


def aster():
    p=Person('dawn_aster',0,R,Z,Z,'jade',eye=K,width=.89,smile=2,brow=3,face=12)
    h,b=p.head,p.body
    for i in range(7):
        p.hair.box(R,-3.98+1.322*i,30.48,-4.256,1.619,3.017-(i%3)*.174,1.468,rz=17-i*3)
    for s in S:
        h.box(R,s*4.65,26.796,-.61,2.215,6.435,6.451,rz=6*s)
        for j in range(3):
            p.hair.box('coal',s*(4.796+j*.356),26.367,-3.422+1.812*j,1.423,5.341+j*.472,2.517,
                       rx=-19+j*17,rz=14*s)
        earring(h,s,s*4.44,25.93,-3.81)
        p.face.box(P,s*3.097,26.471,-4.324,1.549,.534,.182,rz=-9*s)
        p.arms[s].box(L,s*X,17.702,0,4.681,2.437,4.945,rz=9*s)
        p.arms[s].box(W,s*X,16.844,0,4.793,.466,5.149,rz=9*s)
        p.fore[s].box(B,s*X,14.117,0,3.498,.852,4.119)
        b.box(W,s*1.141,21.524,-2.64,.913,4.862,.478,rz=-s*33)
        p.legs[s].box(Z,s*2.065,8.996,0,4.151,6.61,4.658)
        p.legs[s].box('sage',s*2.1,6.024,0,4.169,1.394,4.723)
        p.legs[s].box(W,s*2.069,3.993,-.091,3.725,3.013,4.007)
        p.legs[s].box(L,s*2.031,2.611,-2.951,3.316,1.349,1.763)
    # Pleated straw brim. The edge slopes down slightly on the left.
    hat=lively(p,h,'shade',(0,31.35,0),(2,-3,3),.14)
    for r in range(5):
        w=16.373-r*2.04
        for j in range(2):
            hat.box('straw',0,31.194+1.058*r,-.157,w,1.311,w,rz=-7,ry=22+j*45)
    for j in range(16):
        t=j*pi/8
        u,v=8.33*cos(t),8.33*sin(t)
        hat.box(M,u,31.131-u*.127,v,3.473,.639,.924,ry=-90-j*22.5)
        hat.beam(L,(u,31.721-u*.127,v),(u*.256,35.916-u*.034,v*.256),.231)
    for j in range(4):
        hat.box('sage',6.16+j*.703,32.181-j*1.385,-6.419,2.859,1.649,1.173,rz=59-j*41)
    lily(hat,5.368,32.962,-6.541,2.769)
    frond=lively(p,hat,'trail',(7.659,31.546,-4.015),(14,0,11))
    frond.box('moss',8.389,28.533,-3.917,.26,7.103,.396,rz=8)
    for j in range(5):frond.box('sage',8.338+(-1)**j*.59,30.58-j*1.54,-4.132,1.149,1.86,.617,rz=(-1)**j*43)
    b.box(L,0,19.542,-2.948,.856,8.663,.418,rz=-39)
    b.box('berry',0,14.626,0,8.581,2.635,6.26,rz=4)
    b.box('mulberry',0,14.863,0,8.716,.619,6.503,rz=-6)
    for j in range(3):lily(b,-1.27-j*.674,17.053+j*1.315,-3.29,.65-j*.096)
    a=p.skirt
    a.box(L,-1.993,10.219,-3.411,4.972,8.773,1.229,rz=-11)
    a.beam('sage',(-.083,6.413,-4.19),(-3.44,12.851,-4.162),.316)
    lily(a,-1.696,8.048,-4.26,1.08)
    lily(a,-3.51,10.817,-4.29,.767)
    a.box(Z,3.041,9.914,-2.944,4.587,8.496,1.467,rz=12)
    for s in S:
        a.box('berry',3+s,13.762,-3.507,2.311,1.746,1.584,rz=s*26)
        a.box('berry',3.566+.716*s,10.461,-4.02,1.173,5.483,.77,rz=15+s*14)
    can=p.grip[1]
    can.hoop('iron',X,10.632,-.329,2.45,.596,.75)
    for j in range(2):
        can.box('silver',X,6.266,-.441,5.413,5.519,5.448,ry=45*j)
        for s in S:can.box('iron',X,6.266+s*2.36,-.441,5.634,.586,5.642,ry=45*j)
    can.beam('silver',(X+1.964,5.606,-.57),(X+5.982,10.047,-2.062),1.136,1.274)
    can.box('iron',X+6.013,10.131,-2.145,2.243,.692,2.327,rz=-39)
    lily(can,X,6.308,-3.327,1.361)
    butterfly(p)
    m=Motion(p,hold(4,13,0,out=22),hold(66,21,-3,reach=-14,out=18),torso=(0,-13,-2),look=(3,27,-6),
             free=0,greet='nod',step=21,pace=.96,phase=.446)
    a=m.work(6.837)
    m.arms(a,-1,{.158:hold(79,13,-4,out=19,reach=4),.261:hold(73,26,8,out=8,reach=9),
                  .463:hold(91,4,3,out=27,reach=-23),.573:hold(76,25,9,out=19,reach=-18),
                  .743:hold(65,14,1,out=13,reach=-16),.857:hold(73,19,-6,out=12,reach=11)})
    m.arms(a,1,{.322:hold(21,11,3,out=28,roll=7),.608:hold(9,17,-6,out=19,roll=-12),.87:hold(22,14,7,out=17)})
    m.turn(a,'head',{.139:(-5,16,-8),.233:(-2,22,-4),.48:(14,36,-7),.589:(6,32,5),
                     .739:(-5,32,1),.89:(-2,16,4)})
    m.turn(a,'body',{.151:(-5,-7,2),.327:(-3,-9,4),.497:(3,-23,-6),.769:(-2,-13,0)})
    m.turn(a,'angler',{.273:(0,-8,2),.396:(-17,21,9),.472:(13,54,4),.591:(6,35,6),.781:(-22,-27,-4)})
    a.move('angler',{0:(0,0,0),.26:(0,0,0),.364:(-.8,3,-1),.459:(-3,5,2),.63:(-3,4,-3),.741:(0,0,0),1:(0,0,0)})
    for s in S:
        m.turn(a,'wing_'+str(s+1),{j/40:(0,6*s,s*(31+34*cos(j*pi*(1 if 10<=j<=30 else .75)))) for j in range(1,40)})
    m.soften(a)
    return p


def perrin(formal=False):
    p=Person('wedding_perrin' if formal else 'dawn_perrin',1,R,'violet',J,'coal',width=.943,eye=H,age=True,smile=1,brow=23,face=11,
             dyes={'violet':'10102b 0c1844 13226d 32378b 4e6ebe','sea':'150523 23214e 2f3779 3e65b7 86a9e1'} if formal else None)
    h,b=p.head,p.body
    p.cuffs(J,G,W)
    for j in range(5):
        h.box(R,-4.086+1.929*j,31.026+.611*j,-1.531+j*.442,3.394,3.051,7.351,ry=-19,rz=-43,rx=-21)
        p.hair.box('coal',-4.331+1.953*j,31.267+.637*j,-4.217+j*.378,3.249,1.193,3.632,ry=-19,rz=21,rx=-21)
    for s in S:
        h.box(R,s*4.619,29.272,.557,1.538,3.661,7.941,rx=-18)
        for j in range(3):
            h.box('grey' if j%2==0 else 'cloud',s*5.083,29.861-.711*j,
                  -.978-j*.61,1.43,1.348,7.229-2.278*j,rx=-19)
        p.face.box(R,s*1.832,29.023,-4.732,2.64,.827,.716,rz=s*16)
        p.mouth.box(R,s*1.423,26.074,-4.956,3.263,.812,1.235,rz=-s*16)
        p.mouth.box(R,s*2.921,25.854,-5.331,1.579,.83,1.348,rz=17*s)
        p.mouth.box(R,s*3.715,26.536,-5.213,.626,1.516,.762,rz=22*s)
        p.mouth.box(R,s*3.293,27.004,-5.182,.934,.558,.656,rz=-38*s)
        p.fore[s].box(W,s*X,14.298,.054,4.162,1.025,4.517)
        for i in range(3):
            p.arms[s].box(G,s*X,20.456+i*.728,-2.253,4.588,.277,.317,rz=s*6)
        # Coattails hang separately. Inlaid ivory keys down the right side,
        # matching the rank that opens over the stage.
        a=lively(p,b,'tail_'+str(s+1),(s*2.883,17.169,1.317),(-11,s*3,9*s),.51+s*.12)
        a.box(J,s*4.331,11.127,2.662,3.761,16.975,4.483,rx=-21,rz=s*13)
        a.box(T,s*4.015,11.022,.492,3.611,15.678,1.949,rx=-21,rz=s*13)
        a.box(G,s*5.806,11.143,-.539,.413,16.383,.442,rx=-21,rz=s*13)
        a.box(J,s*3.281,7.546,5.672,5.835,12.401,1.773,rx=-18,rz=14*s)
        a.box(G,s*4.676,2.014,7.757,5.889,.573,1.901,rx=-18,rz=14*s)
        for j in range(3):
            a.box(G,s*(4.398+j*.661),11.449-j*2.851,-.561+j,1.928,2.659,.481,rx=-25,rz=18*s)
            a.box(D,s*(4.398+j*.661),11.49-j*2.851,-.746+j,1.452,1.849,.447,rx=-27,rz=11*s)
            a.box('wisp',s*(4.398+j*.661),11.672-j*2.851,-.893+j,.936,.844,.371,rx=-24,rz=13*s)
        b.box(J,s*3.35,17.677,-2.516,2.197,10.522,1.331,rz=-16*s)
        b.box(G,s*2.232,17.977,-3.358,.402,10.527,.432,rz=-16*s)
        b.box(T,s*3.457,21.437,-2.821,2.651,2.537,1.078,rz=21*s)
        b.box(G,s*3.621,22.365,-3.211,2.612,.414,.378,rz=21*s)
        b.box(J,s*2.724,22.933,-.193,1.033,3.321,5.646,rz=s*13)
        p.legs[s].box('coal',2.072*s,4.697,-.14,3.921,6.548,4.203)
        p.legs[s].box(I,2.071*s,1.232,-1.022,4.124,2.414,5.559)
        p.legs[s].box(G,2.075*s,2.212,-3.317,1.626,.894,1.209)
    for j in range(11):
        x=2.728+.176*j
        z=-3.368+.055*j
        p.skirt.box(W,x,14.351-.839*j,z,2.432,.763,.414,rz=11)
        if j%7 not in (0,3):p.skirt.box(I,x+.534,14.052-.839*j,z-.244,1.437,.33,.332,rz=11)
    a=lively(p,b,'jab',(0,22.73,-3.274),(8,3,3))
    for s in S:
        for i in range(3):
            a.box(W,.663*s+i*.26*s,21.874-1.322*i,-3.883+.34*i,1.571,2.441,.978,rz=s*(18-5*i))
    a.box(L,0,20.777,-4.161,1.142,4.151,.817)
    star(a,0,22.182,-4.523,'wisp',1.412)
    fob=lively(p,b,'fob',(-2.051,14.432,-3.174),(5,3,17))
    fob.path(G,[(-3.621,14.2,-3.67),(-3.271,10.25,-3.552),(-2.62,9.84,-3.554),(-1.121,12.234,-3.361)],.293)
    fob.hoop(G,-1.33,11.784,-3.484,1.434,.453,.858)
    fob.box(L,-1.33,11.784,-3.484,2.119,2.153,.718)
    fob.box(I,-1.33,12.024,-3.911,.286,1.261,.258,rz=19)
    fob.box(I,-1.033,11.944,-3.936,.962,.23,.216,rz=31)
    if formal:return p
    stick=p.grip[1]
    stick.box(B,X,Y+.641,-.943,.788,4.141,.814)
    stick.box(G,X,Y+5.983,-.943,.417,7.318,.447)
    sparks(stick,X,Y+9.983,-.943,.957)
    m=Motion(p,hold(52,45,-35,reach=-16,out=22,roll=-27),hold(19,50,6,out=29),
             step=26,pace=1.057,look=(6,7,-5),torso=(3,-7,-4),free=-1,greet='bow',phase=.294)
    a=m.work(5.214)
    m.turn(a,'body',{.12:(-7,-9,-5),.34:(6,13,2),.545:(1,-8,4),.699:(10,-17,5),
                     .746:(6,-14,3),.834:(-16,17,-6),.917:(-6,11,-2)})
    m.turn(a,'head',{.076:(-13,-11,-3),.224:(12,4,3),.412:(-5,26,-7),.613:(3,-19,1),
                     .684:(14,-11,-6),.773:(17,-6,-7),.821:(-26,6,3),.903:(-9,11,-2)})
    m.arms(a,1,{.076:hold(44,36,-67,out=32,reach=18,roll=22),.18:hold(75,54,-22,out=29,roll=-43),
                .244:hold(59,45,-52,out=39,roll=-71),.305:hold(81,52,-32,out=29,reach=-12,roll=-24),
                .362:hold(42,38,-79,out=18,reach=33,roll=11),.454:hold(71,39,-23,out=22,reach=22,roll=41),
                .53:hold(64,33,-49,out=58,reach=-14,roll=-32),.638:hold(106,38,-22,out=49,reach=-11),
                .747:hold(121,24,-28,out=43,reach=-9,roll=16),.798:hold(79,33,-42,out=26,reach=12),
                .832:hold(26,46,-106,out=13,reach=24),.892:hold(43,29,-72,out=19,reach=4)})
    m.arms(a,-1,{.15:hold(12,38,-13,out=12),.288:hold(34,63,19,reach=-17,out=33),
                 .458:hold(34,46,4,reach=8,out=23),.632:hold(64,28,-17,reach=-19,out=34),
                 .754:hold(97,13,-7,out=29,reach=-19),.857:hold(26,27,-9,out=9,reach=24)})
    m.soften(a)
    return p


def write(g):
    for create in (sorel,tal,aster,perrin):create().rig.write(g)
