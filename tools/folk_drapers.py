"""The people of Seven Streets. Model units are sixteenths of a block.
Every working implement is built in the same space as its owner's palm.
"""
from math import sin,cos,pi
from folk_art import Person, S, HAND as X, star, purse
from folk_dawn import lively,curls,U,J,V,K
from folk_inns import Y,G,B,H,W,L,M,I,C,bun
from folk_motion import Motion,hold
from folk_scholars import sparks

R='raven'
P='blossom'
T='glass'
A='berry'
O='ochre'
D='blue'
SAPPHIRE={'blue':'0c0934 101762 1a389e 3061e2 789cff',
          'sea':'062837 064b69 048784 22c1b4 8df9e2'}


def pip(h,x,y,z,r,petal=P):
    for i in range(5):
        a=2*pi*i/5
        h.box(petal,x+r*.53*sin(a),y+r*.53*cos(a),z,.684*r,.914*r,.566*r,rz=-72*i)
    h.box(G,x,y,z-.356*r,.557*r,.519*r,.368*r,rz=45)
    h.box('lantern',x,y,z-.571*r,.288*r,.325*r,.223*r)


def eye(h,x,y,z,r):
    h.box(J,x,y+.34*r,z,1.48*r,2.114*r,.373*r,rz=45)
    h.box(G,x,y,z-.186*r,1.523*r,1.701*r,.519*r,rz=45)
    h.box(T,x,y-.173*r,z-.458*r,1.139*r,1.101*r,.279*r,rz=45)
    h.box(U,x,y-.327*r,z-.645*r,.803*r,.753*r,.131*r,rz=19)
    h.box('wisp',x+.247*r,y-.087*r,z-.772*r,.324*r,.387*r,.19*r)


def needlework(p):
    # Pull a ribbon off the rule. Let the free end follow the wrist with
    # two delays so the lower fold arrives after the hand.
    h=p.grip[1]
    h.box('straw',X,Y+.932,-.57,1.324,12.006,.894)
    for j in range(17):
        h.box(B,X+.374,Y+6.46-.646*j,-1.07,.721 if j%4==0 else .41,.137,.148)
    h.box(G,X,Y+6.868,-.57,1.531,.624,1.087)
    h.box(G,X,Y-5.039,-.57,1.472,.624,1.087)
    silk=lively(p,h,'ribbon',(X+.23,Y+4.51,-.361),(6,8,13))
    silk.box(D,X+.42,Y+4.823,-.461,2.498,1.611,1.931,rz=23)
    silk.path(D,[(X+.46,Y+4.704,-.717),(X+3.172,Y+5.517,-1.193),
                 (X+5.242,Y+4.551,-2.373),(X+4.916,Y+1.766,-1.673)],1.369,.626)
    tip=lively(p,silk,'ribbon_tip',(X+4.916,Y+1.816,-1.676),(-21,-11,27),.463)
    pts=[(X+4.997,Y+2.113,-1.734),(X+4.03,Y-.836,-.277),(X+5.016,Y-3.201,.614),
         (X+4.496,Y-6.111,.379),(X+6.271,Y-7.859,-.039)]
    tip.path(D,pts,1.486,.624)
    tip.path(J,[(x+.519,y,z-.318) for x,y,z in pts],.243,.241)


def vera(formal=False):
    p=Person('wedding_vera' if formal else 'dawn_vera',2,R,D,D,U,width=.872,eye=K,brow=-7,smile=1,age=True,dyes=({**SAPPHIRE,'blue':'651332 8d1332 db2543 ff5960 ffc39b','sea':'7e4524 b15319 e78a35 ffdf8a fff5d3'} if formal else SAPPHIRE),face=17)
    h,b=p.head,p.body
    curls(p,False,3)
    p.cuffs(D,G)
    for s in S:
        bun(p,4.447*s,32.361,1.477,3.241,True)
        for i in range(5):
            h.box('coal' if i%2==0 else R,s*(.573+.927*i),31.919+.273*i,-3.752+.58*i,
                  1.785,2.983,2.697,rz=-47*s,rx=18)
            h.box(G,s*(3.464+.448*i),33.14-.647*i,-1.471,1.065,.791,1.274,rz=-33*s)
        a=lively(p,h,'ring_'+str(s+1),(s*4.909,26.879,-1.753),(-6,4,18),.216*s)
        a.hoop(G,s*4.974,25.342,-1.867,1.318,.482,.553,12)
        a.box('lantern',s*4.981,24.236,-1.938,.719,.371,.635)
        h.box(G,s*4.862,26.714,-1.79,.674,.568,.741,rz=45)
        p.face.box(A,s*2.939,26.074,-4.29,1.491,.261,.291,rz=s*9)
        b.box(D,s*3.034,21.092,-1.724,2.089,4.199,3.497,rz=s*13)
        p.arms[s].box(D,s*X,20.191,0,4.747,4.797,5.389,rz=s*11)
        p.arms[s].box(U,s*X,18.481,0,4.132,.784,4.824)
        p.fore[s].box(D,s*X,15.228,0,4.557,3.106,4.49)
        for j in (-1,1):
            p.fore[s].box(G,s*X,15.275+j*1.285,0,4.671,.512,4.611)
        star(p.fore[s],s*X,15.372,-2.448,'wisp',1.181)
        p.legs[s].box(D,s*2.061,1.44,-1.117,4.04,2.416,5.983)
        p.legs[s].box(G,s*2.043,2.4,-3.251,1.509,.913,1.691)
    clip=lively(p,h,'pin',(3.64,31.793,-3.911),(4,5,-6))
    clip.beam(G,(2.781,30.814,-3.771),(7.892,37.313,-2.387),.531)
    for j in range(4):
        clip.box(J if j%2==0 else 'jade',5.785+.844*j,34.131+j*.57,-3.131,
                 2.719,4.443,.56,rz=-27-11*j)
    eye(clip,5.951,34.691,-3.992,1.619)
    sparks(clip,4.328,32.632,-4.819,1.139)
    b.box(J,0,14.64,-.166,8.373,2.657,6.203)
    for y in (13.6,15.681):b.box(G,0,y,.078,8.591,.447,6.816)
    b.box(J,0,19.911,-2.829,9.122,2.197,.7,rz=-29)
    b.box(G,0,20.021,-3.173,9.086,.514,.321,rz=-29)
    eye(b,0,14.781,-3.293,1.137)
    k=p.skirt
    for i in range(6):
        y=12.666-i*1.894
        width=9.635+i*1.241
        k.box(D,0,y,.191,width,2.138,6.822+i*.754)
        k.box(U,0,y-.848,.082,width+.14,.382,6.961+i*.754)
        for s in S:
            x=s*(width*.5-1.782)
            k.box(G,x,y,-3.557-.367*i,.423,2.451,.337,rz=14*s,rx=11)
        k.box(J,0,y,-3.522-.371*i,3.646+.519*i,2.139,.765,rx=11)
        for s in S:k.box(G,s*(1.815+.265*i),y,-4.022-.387*i,.392,2.214,.224,rx=11,rz=s*9)
    for j in range(3):eye(k,0,11.689-3.224*j,-4.671-.61*j,1.031+j*.233)
    for s in S:
        k.box(G,s*4.103,2.714,-5.384,7.731,.544,.786)
        for j in range(2):sparks(k,s*(3.472+j*1.78),9.217-j*3.578,-4.983-j*.613,.746)
    if formal:return p
    shears=lively(p,b,'shears',(-3.05,14.327,-3.723),(7,5,-12))
    for s in S:
        shears.hoop(G,-3.193+s*.843,12.962,-4.737,.791,.271,.481,9)
        shears.beam('silver',(-3.193+s*.791,12.241,-4.728),(-3.193-s*.397,8.456,-4.87),.285)
    shears.box(M,-3.193,10.6,-5.193,.497,.597,.319)
    for j in range(2):
        x=-5.626-j*1.349
        q=lively(p,b,'bobbin'+str(j),(x,14.281,-1.694),(-8,4,14),.22*j)
        q.beam(G,(-3.116,14.19,-1.897),(x,11.941,-1.882),.297)
        q.box(O if j else D,x,10.159,-1.881,1.529,2.952,1.522)
        for s in S:q.box(G,x,10.159+1.443*s,-1.824,1.759,.549,1.776)
    needlework(p)
    m=Motion(p,hold(23,58,-4,out=24,roll=-17),hold(-27,82,4,out=27,swing=31),
             look=(3,9,4),torso=(-1,-6,1),step=19,pace=.967,free=-1,greet='nod',phase=.359)
    a=m.work(6.732)
    m.turn(a,'head',{.14:(-9,-27,-3),.35:(-16,5,-11),.454:(-22,9,-2),.61:(6,-35,4),
                     .73:(19,-24,2),.808:(3,-18,-2),.883:(-12,2,3)})
    m.turn(a,'body',{.16:(-3,-11,5),.35:(-13,2,1),.48:(-9,0,2),.632:(4,8,5),.793:(0,13,2),.897:(-4,-2,0)})
    m.arms(a,1,{.16:hold(48,46,8,out=21,roll=29),.301:hold(42,33,-14,reach=28,roll=72),
                .439:hold(24,38,-5,reach=24,roll=81),.586:hold(63,44,14,reach=-22,out=35,roll=6),
                .74:hold(76,53,-9,out=41,reach=-7,roll=-19),.821:hold(47,27,-18,out=28),.917:hold(32,28,0,out=32)})
    m.arms(a,-1,{.151:hold(19,58,17,swing=33,out=13),.299:hold(29,41,9,out=6,reach=25),
                 .443:hold(13,57,29,reach=12,out=9),.57:hold(22,32,7,out=51),.739:hold(31,46,-38,out=41),
                 .862:hold(9,29,7,out=16)})
    m.turn(a,'ribbon_tip',{.26:(-31,11,-19),.441:(3,6,-9),.563:(27,23,-44),.639:(-7,4,27),.796:(-44,-21,43),.865:(17,7,-12)})
    m.soften(a)
    return p


def measure(p):
    # The beam pivots in the hanging ring. Both suspensions turn back
    # by the same angle so the pans remain level while Bala compares lots.
    a=p.grip[-1]
    x,y,z=-X,Y-1.26,-1.379
    a.hoop(G,x,y,z,1.561,.431,.49,10)
    a.box(G,x,y-1.592,z,.607,1.416,.723)
    q=lively(p,a,'beam',(x,y-2,z),(0,0,7))
    q.box(M,x,y-2,z,8.187,.62,.625)
    q.box(G,x,y-2,z-.27,8.615,.31,.347)
    star(q,x,y-2,z-.444,T,1.281)
    for s in S:
        u=x+4*s
        q.box(G,u,y-2,z,.831,.866,.773,rz=45)
        v=lively(p,q,'pan_'+str(s+1),(u,y-2,z),(0,0,-7))
        for j in range(3):
            dx=1.901*cos(2*pi*j/3)
            dz=1.901*sin(2*pi*j/3)
            v.beam(G,(u,y-2,z),(u+dx,y-6.982,z+dz),.213)
        for j in range(3):
            w=2.371+j*.731
            v.box(M if j<2 else G,u,y-7.91+j*.493,z,w,.668,w,ry=25)
        for j in range(4):
            w=3.01-j*.657
            v.box(C if s==1 else O,u,y-6.547+j*.372,z,w,.487,w,ry=27*j)


def bala():
    p=Person('dawn_bala',5,'cloud',C,A,B,width=1.242,eye='ink',age=True,smile=1,brow=22,face=19)
    h,b=p.head,p.body
    p.cuffs(C,G)
    p.robe(C,M,6.14)
    for j in range(5):
        w=12.14+2.169*sin(.816*j)
        h.box(O if j%2==0 else M,0,30.67+1.1*j,0,w,2.123,w*.814,ry=j*11)
    for s in S:
        for j in range(4):
            col=O if s==1 and j!=2 else C if j<=2 else 'straw'
            h.box(col,s*(2.62+.43*j),31.618+j*.896,-3.722+.164*j,9.142-j*.712,1.994,4.418,
                  rx=11,ry=s*19,rz=s*26)
        # White eyebrows and a double curl to the moustache.
        h.box('grey',s*2.204,29.133,-4.591,3.422,.997,.922,rz=s*17)
        p.face.box(W,s*2.043,29.339,-4.982,2.894,.54,.325,rz=s*17)
        m=p.mouth
        m.box('silver',1.977*s,25.926,-5.013,4.682,1.251,1.379,rz=-s*23)
        m.box('cloud',1.951*s,26.449,-5.493,4.332,.837,1.016,rz=-s*26)
        m.box(W,2.293*s,26.483,-6.034,3.692,.447,.417,rz=-s*22)
        m.box('silver',4.695*s,25.493,-5.379,3.084,1.361,1.414,rz=s*27)
        m.box('cloud',5.792*s,26.611,-5.429,1.202,2.146,1.912,rz=-s*31)
        m.box(W,5.113*s,27.591,-5.583,1.851,.862,1.141,rz=-s*21)
        h.box('grey',s*4.331,27.962,-1.086,1.563,4.341,4.911,rz=-14*s)
        h.box('cloud',s*4.425,26.883,1.419,1.637,4.595,3.499,rz=-18*s)
        for j in range(4):
            b.box(G,s*(3.079-j*.44),21.34-j*1.317,-3.634,1.241,.543,.547,rz=s*27)
        b.box(M,s*4.442,18.381,-3.286,.693,8.025,.466,rz=s*7)
        p.arms[s].box(C,s*X,19.675,0,5.012,5.535,5.49,rz=-s*8)
        p.fore[s].box(C,s*X,15.567,.147,4.611,3.556,4.871)
        for j in (13.966,15.185):
            p.fore[s].box(G,s*X,j,.146,4.838,.697,5.033)
        for j in range(4):
            p.legs[s].box('straw',2.093*s,3.121+j*1.133,-2.036,2.349,.447,.471,rz=s*25*(-1)**j)
        p.legs[s].box(L,s*2.211,7.043,.014,4.055,2.413,4.575)
        p.skirt.box(G,s*2.761,7.033,-3.756,6.117,.494,.683)
        for j in range(2):
            sparks(p.skirt,s*(1.973+j*2.462),8.304,-4.037,.679)
    h.box(C,3.751,36.098,.926,5.657,3.116,6.063,rz=21)
    h.box('straw',4.218,37.211,-.172,4.244,2.384,4.908,rz=31)
    a=lively(p,h,'silk_tip',(5.664,32.683,1.615),(11,4,9))
    a.box(C,6.139,29.067,1.786,3.067,8.284,3.234,rz=11)
    for i in range(4):a.box(G,5.73+.622*i,24.213,1.541,.362,2.527+sin(i),1.361,rz=8)
    h.box(G,2.491,33.388,-6.617,2.688,3.738,.862,rz=-27)
    h.box(T,2.491,33.429,-7.139,1.873,2.478,.671,rz=-27)
    sparks(h,3.103,34.172,-7.638,.717)
    b.box(W,0,21.115,-3.013,3.69,4.216,.741,rz=45)
    star(b,0,18.613,-3.624,'lantern',1.64)
    b.box(B,0,14.136,-.134,11.551,2.579,7.339)
    b.box(G,0,14.071,-3.921,3.015,1.771,.91)
    a=lively(p,b,'scarf',(-2.813,14.79,-3.817),(4,7,9))
    a.box('mulberry',-3.154,10.821,-4.486,3.147,7.817,1.347,rz=-8)
    for j in range(3):
        sparks(a,-3.284+j*.236,8.384+j*2,-5.139,.699)
        a.box(G,-4.761+j*1.242,6.734,-4.679,.446,2.031,.575)
    for j in range(2):
        u=2.316+j*2.758
        v=11.938-j
        a=lively(p,b,'bag'+str(j),(u,14.228,-3.947),(9,-3,5))
        a.box(C if j==0 else O,u,v,-4.083,2.795,2.49,2.513,rz=j*12)
        a.box(G,u,v+1.156,-4.216,1.711,.553,1.774)
        a.box(H,u,v+1.836,-4.162,1.182,1.173,1.262)
    measure(p)
    m=Motion(p,hold(-14,61,9,swing=22,out=24),hold(45,71,-6,reach=-6,out=27),
             look=(-6,14,3),torso=(-3,2,-3),step=18,pace=1.117,free=1,greet='nod',phase=.191)
    a=m.work(7.167)
    m.turn(a,'head',{.119:(-17,14,4),.281:(-10,24,9),.358:(-19,21,9),.472:(-11,-4,0),
                     .567:(-11,31,-7),.709:(3,-6,2),.788:(14,17,4),.891:(-6,29,1)})
    m.turn(a,'body',{.193:(-12,9,2),.377:(-3,11,-4),.644:(5,9,6),.78:(3,1,4),.891:(-7,5,-2)})
    m.arms(a,1,{.14:hold(9,28,8,out=18),.25:hold(36,27,33,reach=15),.346:hold(49,31,0,reach=29),
                .444:hold(47,42,26,reach=25),.586:hold(9,57,-8,out=16),.677:hold(15,77,-33,out=27),
                .716:hold(26,99,19,out=21),.763:hold(7,101,42,out=18),.86:hold(15,21,-16,out=18)})
    m.arms(a,-1,{.192:hold(43,64,-2,out=18),.337:hold(59,63,3,out=14),.519:hold(71,59,4,out=23),
                 .673:hold(83,49,-6,out=38),.779:hold(86,44,1,out=34),.893:hold(49,59,6,out=23)})
    for k,s in [('beam',1),('pan_0',-1),('pan_2',-1)]:
        m.turn(a,k,{t:(0,0,i*s) for t,i in ((.119,8),(.214,-5),(.379,19),(.466,11),(.591,-16),(.732,-5),(.861,4))})
    m.soften(a)
    return p


def cake_stand(p):
    a=p.grip[-1]
    x=-X
    a.box(B,x,Y+.94,-.682,1.439,5.53,1.771)
    a.box(G,x,Y+3.313,-.684,2.808,1.37,2.818)
    for r in (0,45):
        a.box(H,x,Y+4.067,-.684,8.211,.921,8.304,ry=r)
        a.box(G,x,Y+4.415,-.684,8.351,.456,8.521,ry=r)
    for j in range(3):
        w=6.248-j*1.206
        y=Y+5.586+j*1.896
        for r in (0,45):
            a.box(P if j!=1 else W,x,y,-.684,w,1.968,w,ry=r)
            a.box(W if j!=1 else P,x,y+.847,-.684,w+.181,.497,w+.136,ry=r)
        for i in range(6):
            u=i*pi/3
            a.box(W if j!=1 else A,x+sin(u)*w*.52,y-.548,-.684+cos(u)*w*.52,.652,.623,.715,rz=41)
        pip(a,x+(1 if j%2==0 else -1)*w*.241,y,-.683-w*.571,.711,A)
    y=Y+10.782
    a.box(W,x,y+.219,-.737,3.04,1.38,1.581,rz=-14)
    a.box(W,x-1.637,y+1.433,-.738,.817,2.541,.806,rz=13)
    a.box(W,x-1.17,y+2.481,-.746,1.589,.995,1.133,rz=14)
    a.box(I,x-.969,y+2.544,-1.313,.215,.255,.091)
    a.box(O,x-.288,y+2.238,-.836,.791,.328,.486,rz=-17)
    for j in range(3):
        a.box('paper',x+.717+j*.536,y+1.184+j*.178,-1.46,1.821,.539,.66,rz=41-j*9)


def june():
    p=Person('dawn_june',3,'copper',A,W,C,width=1.227,eye=J,brow=-13,smile=2,face=7)
    h,b=p.head,p.body
    curls(p,True,2)
    p.cuffs(L,W)
    for s in S:
        for j in range(5):
            p.face.box(H,s*(2.11+j*.374),26.368-.387*(j%2),-4.356,.226,.236,.183)
            h.box(K if j%2==1 else 'copper',s*(4.582+j*.229),28.461-.611*j,
                  -1.154+j*.937,2.588,2.091,2.783,rz=s*31,ry=j*27)
        p.face.box(P,s*2.674,25.992,-4.298,1.632,.556,.196,rz=6*s)
        for j in range(3):
            p.arms[s].box(W,s*X,20.737,0,5.254,4.676,5.193,rx=13*j,rz=21*j)
        p.arms[s].box(L,s*X,18.331,0,4.856,.889,5.161)
        p.fore[s].box(W,s*X,15.462,.093,4.258,3.041,4.371)
        p.fore[s].box(P,s*X,14.437,.097,4.432,.669,4.432)
        b.box(W,3.902*s,20.971,-2.996,1.216,5.352,1.507,rz=s*21)
        b.box(W,0,17.111,-3.234,9.521,3.282,1.019)
        b.box(L,0,14.221,-.107,11.177,1.385,8.118)
        b.box(A,4.142*s,14.846,4.539,6.477,4.508,2.071,rz=s*17)
        a=lively(p,b,'bow'+str(s+1),(2.151*s,14.142,4.511),(14,5,12))
        a.box(P,4.535*s,9.591,6.072,3.118,10.443,1.173,rx=-9,rz=s*23)
        p.legs[s].box(C,s*2.065,1.636,-1.124,4.069,2.274,5.483)
    h.box(L,0,32.123,.194,12.784,3.114,9.518,rz=-9,rx=-16)
    h.box(W,.33,34.671,.371,11.971,5.427,11.366,rz=-9,rx=-17)
    for i in range(9):
        a=2*pi*i/9
        h.box(W,4.692*cos(a),34.786-.7*cos(a),4.122*sin(a)+.366,
              4.241,5.138,4.207,rx=23,rz=-15+23*cos(a),ry=40*i)
    pip(h,4.181,32.371,-5.114,3.273)
    pip(h,5.332,30.013,-4.692,1.754,W)
    for j in range(3):
        w=12.187+2.811*j
        y=11.394-2.98*j
        z=8.753+1.716*j
        p.skirt.box(A,0,y-.354,0,w-.389,4.977,z)
        p.skirt.box(P,0,y,.078,w,3.072,z+.344)
        p.skirt.box(L,0,y-1.117,.075,w+.215,.611,z+.461)
        for s in S:
            pip(p.skirt,s*(5.191+j*1.37),y-.27,-z*.58,.989,A if j%2 else W)
    apron=p.skirt
    apron.box(W,0,9.827,-5.371,9.388,9.123,1.083,rx=14)
    for i in range(8):
        x=-4.361+1.241*i
        apron.box(W,x,5.243+.054*x*x,-6.762,1.488,1.528,.781,rz=29)
        apron.box(O,x,12.597+.71*cos(i*3),-5.229,.948,1.664,.514,rx=16)
    for s in S:
        apron.beam('jade',(0,5.311,-7.014),(s*3.946,8.196,-6.466),.244)
        pip(apron,s*2.826,7.282,-6.869,1.091)
    apron.box(L,5.321,10.614,-5.552,2.741,6.536,1.471,rz=9)
    apron.box(C,5.743,8.614,-5.571,2.739,.539,1.734,rz=9)
    pip(b,.341,20.624,-3.647,1.329)
    cake_stand(p)
    m=Motion(p,hold(-11,83,-19,out=17,swing=38),hold(47,57,-2,out=31,reach=-22),
             look=(4,4,5),torso=(1,-5,4),step=17,pace=1.097,greet='wave',free=1,phase=.341)
    a=m.work(5.437)
    m.turn(a,'head',{.15:(8,17,2),.278:(-4,32,-7),.439:(-18,19,3),.56:(-4,4,11),
                     .659:(13,-11,-5),.738:(3,-16,-2),.841:(13,-6,4)})
    m.turn(a,'body',{.171:(2,7,3),.387:(-6,11,-2),.529:(-5,-8,1),.721:(3,-17,3),.834:(0,-18,1)})
    m.arms(a,-1,{.163:hold(54,41,0,out=32,reach=-21,roll=-2),.305:hold(43,58,6,out=19,reach=-14,turn=24),
                 .472:hold(28,47,5,out=4,reach=11,turn=-11),.593:hold(26,37,6,reach=17,out=7,turn=-43),
                 .706:hold(36,38,-2,out=21),.812:hold(53,51,-3,out=42,reach=-14,turn=-21)})
    m.arms(a,1,{.187:hold(21,79,-6,reach=9),.313:hold(66,59,-7,reach=24,out=13),.44:hold(81,51,-3,reach=21),
                .559:hold(43,72,-6,reach=29),.679:hold(17,77,5,out=19),.764:hold(24,27,1,out=37),
                .813:hold(18,59,11,out=46),.891:hold(35,61,11,out=36)})
    m.soften(a)
    return p


def branch(a,x,y,z,r=1):
    a.path(H,[(x,y,z),(x-1.319*r,y+2.735*r,z+.637*r),
              (x-.534*r,y+5.524*r,z+.913*r),(x+.637*r,y+8.011*r,z+.736*r)],.542*r)
    for j in range(3):
        s=(-1)**j
        v=y+(3.306+j*1.937)*r
        u=x+(s*2.983-1.171+j*.393)*r
        a.beam(H,(x-r+j*.456*r,v,z+.675*r),(u,v+1.052*r,z),.312*r)
        a.box(O,u,v-.094*r,z,r*2.346,r*1.983,r*2.122,ry=27*j)
        a.box('copper',u,v-.877*r,z,1.982*r,.564*r,1.872*r)
        a.box('lantern',u+.706*r,v+.232*r,z-1.116*r,.544*r,.604*r,.335*r)
        a.box('jade',u,v+1.044*r,z,1.308*r,.379*r,1.483*r,ry=27)
        a.box('moss',u+s*1.049*r,v+1.363*r,z,2.458*r,.588*r,1.054*r,rz=22*s)


def light(p):
    a=p.grip[-1]
    x=-X
    a.box(B,x,Y+3.97,-.926,.632,15.356,.799)
    for h in (-3.783,4.729,11.71):
        a.box(M,x,Y+h,-.911,.981,.624,1.078)
    u=x-6.47
    a.beam(H,(x+.377,Y+10.812,-.896),(u,Y+12.87,-.796),.566,.632)
    a.box(G,u,Y+12.842,-.756,1.24,1.294,1.238,rz=29)
    bot=Y+4.776
    q=lively(p,a,'lantern',(u,Y+12.826,-.951),(-11,8,-17))
    q.hoop(G,u,bot+6.955,-.941,1.057,.333,.55,10)
    for i in range(2):
        q.box(C,u,bot+3.052,-1.088,5.337,5.738,5.391,ry=i*45)
        for j in range(2):q.box(M,u,bot+5.833*j,-1,5.636,.565,5.613,ry=i*45)
    for j in range(8):
        angle=pi*j/4
        q.box(B,u+sin(angle)*3.511,bot+2.909,-1.073+cos(angle)*3.511,.392,5.527,.399)
    q.box('lantern',u,bot+2.936,-4.069,3.213,3.126,.539,rz=45)
    pip(q,u,bot+2.936,-4.411,1.788,C)
    tass=lively(p,q,'tassels',(u,bot,-1.006),(-13,7,17),.576)
    tass.box(G,u,bot-.924,-1.023,.921,1.673,.982)
    tass.box(C,u,bot-1.751,-1.028,1.482,1.583,1.421,rz=45)
    for j in range(5):
        tass.box('cinder' if j%3==1 else C,u+.438*(j-2),bot-3.663,-1.071,.366,3.229+.363*cos(j),1.092,rz=3*(j-2))


def ivo():
    p=Person('dawn_ivo',6,R,'moss','sage',B,width=.917,eye=K,brow=11,smile=2,face=9)
    h,b=p.head,p.body
    p.locks(-1)
    p.cuffs(L,H)
    p.robe('moss',B,6.288)
    for i in range(6):
        r=18.372-i*2.235
        y=30.773+i*.94
        for j in (0,45):
            h.box(M if i==0 else 'straw',-.566,y,.15,r,1.173,r,rx=-9,ry=j,rz=6)
        for j in range(6):
            a=pi*j/3
            h.box('straw',-.56+r*.497*cos(a),y+.079*r*cos(a),.15+r*.496*sin(a),
                  1.146,1.128,1.726,ry=30*j,rz=7)
    h.box(H,0,36.23,0,5,.733,4.719,rz=6)
    for s in S:
        p.arms[s].box('moss',X*s,19.625,.23,4.161,5.616,4.787,rz=s*6)
        p.arms[s].box(L,X*s,17.786,.114,4.741,1.401,4.882)
        p.fore[s].box(L,X*s,16.687,.211,4.067,.876,4.22)
        b.box(H,s*3.361,20.421,-2.877,1.219,6.019,.786,rz=s*11)
        b.box(M,s*3.127,19.138,-3.391,1.164,1.078,.621)
        b.box(L,s*2.083,21.331,-3.149,.973,5.257,.726,rz=s*41)
        h.box(R,s*3.822,29.399,-4.476,1.736,3.973,1.307,rz=21*s)
        h.box(C,s*4.734,27.257,1.11,.737,4.421,1.66)
        for j in range(4):
            p.legs[s].box(L,s*2.031,2.638+j*1.296,-.03,3.773,.733,3.826,rz=(1-2*(j%2))*11)
    braid=lively(p,h,'queue',(3.711,27.576,3.417),(-9,7,11))
    for i in range(8):
        braid.box(R if i%2==0 else I,4.629+i*.398,27.721-1.68*i,3.718+i*.396,3.028,3.038,3.695,rz=(-1)**i*32)
        if i%5==1:braid.box(C,4.692+i*.43,27.188-i*1.712,3.744+i*.417,3.369,.991,3.985,rz=13)
    b.box(H,.44,16.177,-3.053,6.586,5.687,1.194)
    b.box(B,-.507,14.121,-.168,10.231,1.579,7.026)
    b.box(M,1.861,14.309,-3.685,2.131,1.628,.911)
    b.box(M,.426,16.642,-3.705,4.401,1.297,.463)
    apron=lively(p,b,'apron',(.717,14.649,-3.457),(-8,2,7))
    apron.box(H,.723,10.331,-4.048,7.169,7.433,1.257,rx=9)
    apron.box(O,.713,8.989,-4.691,5.741,2.851,.635,rx=9)
    apron.box(L,4.716,11.143,-3.346,2.646,6.888,1.136,rz=21)
    for s in S:
        apron.beam('silver',(-2.613+s*.444,12.89,-5.121),(-2.613-s*.563,10.555,-5.375),.417)
        apron.box(C,-2.613-s*.689,9.946,-5.483,.663,2.232,.591,rz=-14*s)
    for i in range(4):
        p.pack.box('straw',0,12.916+2.361*i,5.295,9.011+i*.786,2.474,5.832)
        p.pack.box(H,0,13.736+2.361*i,5.327,9.243+i*.81,.623,6.294)
    branch(p.pack,.746,17.047,6.611,1.167)
    branch(p.grip[1],X,Y+.507,-.718,1.066)
    light(p)
    m=Motion(p,hold(15,39,-19,out=19,roll=-18),hold(33,49,1,out=31,roll=-8),
             step=28,pace=.886,look=(7,-7,-5),torso=(1,-4,2),greet='nod',free=0,phase=.537)
    a=m.work(6.912)
    m.turn(a,'body',{.12:(-5,3,-4),.277:(-9,9,-5),.373:(-3,12,4),.589:(4,-13,6),.783:(6,-8,-4),.896:(-9,3,-2)})
    m.turn(a,'head',{.144:(-8,-26,-1),.294:(-14,-19,6),.416:(4,9,6),.534:(18,21,-3),
                     .682:(27,13,-2),.757:(21,29,6),.866:(-3,3,3)})
    m.arms(a,1,{.135:hold(25,49,-28,out=21),.246:hold(42,61,-17,out=24,turn=39),.317:hold(41,43,-64,out=17,roll=24),
                .404:hold(26,48,-33,out=27),.592:hold(12,39,-42,out=29),.756:hold(23,26,-51,out=36),
                .839:hold(11,19,-39,out=21),.933:hold(4,31,-31,out=23)})
    m.arms(a,-1,{.215:hold(21,39,11,out=23),.34:hold(17,41,13,out=24),.489:hold(48,64,-9,out=36,roll=7),
                 .61:hold(64,59,-12,out=29,roll=-12),.735:hold(82,61,-17,out=28,roll=-9),
                 .839:hold(33,27,-7,out=38),.918:hold(21,44,-3,out=29)})
    m.turn(a,'lantern',{.194:(11,-19,9),.393:(5,-8,-5),.471:(23,14,12),.538:(17,28,-14),
                        .647:(9,14,-7),.79:(-27,-19,16),.887:(12,32,8),.949:(6,17,-3)})
    m.soften(a)
    return p


def write(g):
    for create in (vera,bala,june,ivo):create().rig.write(g)
