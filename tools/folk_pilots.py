"""The pilots. Rivets, cloth, hair, beads, charts and workshop tools
are cuboids drawn here. Coordinates are sixteenths of a block and each
worker's grip resolves relative to the moving shoulder and elbow.
"""
from math import sin,cos,pi,radians
from folk_art import Person, S, HAND as X, star, purse
from folk_dawn import lively
from folk_inns import Y,G,B,H,W,L,M,I,C,bun
from folk_motion import Motion,hold

D='blue'
A='sea'
R='raven'
O='ochre'
N='indigo'
SCARLET={'carmine':'3d0920 890e27 bb1630 f83431 ff8a4b',
         'blue':'081333 102358 203884 2854c9 6eb3ff'}
TIDAL={**SCARLET,'sea':'003045 00637a 038ea4 33c3c7 86fbed',
       'mint':'366160 589b94 8dc8b0 b5f4c4 f6ffe0',
       'wave':'082348 0c5977 1389a6 3bc7de a7f6fc'}


def boot(p,s,leather,hem,top):
    a=p.legs[s]
    u=2.093*s
    a.box(leather,u,3.327,-.136,3.872,4.122,4.104)
    a.box(leather,u,1.956,-1.173,3.947,1.534,5.104)
    a.box(hem,u,.662,-.776,4.147,.88,5.581)
    a.box(top,u,5.32,.024,4.032,1.284,4.074)
    a.box(G,u,4.327,-.096,4.043,.515,4.369)
    a.box(M,u+s*.731,4.367,-2.328,.86,.872,.33,rz=45)


def drop(p,s,dye):
    h=p.head
    x=4.644*s
    a=lively(p,h,'pendant_'+str(s+1),(x,26.751,-1.432),(-9,4,16),.206*s)
    h.box(G,x,26.75,-1.441,.719,.673,.621,rz=45)
    a.box(M,x,26.265,-1.47,.343,1.07,.463)
    a.box(G,x,25.221,-1.47,1.188,1.871,.761)
    a.box(dye,x,25.221,-1.843,.695,1.339,.167)
    a.box('lantern',x-.194,25.509,-1.951,.194,.334,.138)


def braid(a,x,y,z,r,mat,band,rz=0):
    a.box(mat,x,y,z,r,r*1.09,r,rz=rz,ry=31)
    a.box(mat,x+.231*r,y-.056*r,z-.291*r,.641*r,.811*r,.714*r,rz=rz-28)
    a.box(band,x-.219*r,y+.184*r,z-.204*r,.441*r,.972*r,.692*r,rz=rz+22)


def pleat(a,s,k,x,y,z,r,h,fabric,edging):
    # A narrower line of cloth shows the seam between two pleats.
    a.box(fabric,s*x,y,z,r,h,1.223,rz=s*k)
    a.box(edging,s*(x-r*.367),y,z-.631,r*.166,h,.357,rz=s*k)
    a.box(edging,s*(x+h*.5*sin(radians(k))),y-h*.483,z-.481,r+.333,.596,.672,rz=s*k)


def compass(p):
    x,y,z=-X,Y+2.894,-2.382
    a=p.grip[-1]
    a.box(B,x,y-2.571,z,.882,1.815,1.074)
    a.box(G,x,y-2.431,z,1.489,1.194,1.372)
    a.box(L,x,y,z,4.417,4.33,.63)
    a.box(W,x,y,z,4.223,4.404,.774,rz=45)
    for j in range(4):
        a.box(L,x,y,z,4.899,2.626,.752,rz=j*45)
    a.hoop(M,x,y,z,2.876,.721,1.214,18)
    a.hoop(G,x,y,z-.45,2.738,.498,.663,16)
    a.hoop(G,x,y+3.68,z,1.018,.347,.473,10)
    a.box(M,x,y+2.829,z,.717,.707,.653)
    for j in range(16):
        t=j*pi/8
        a.box(I if j%4 else G,x+2.193*sin(t),y+2.193*cos(t),z-.444,
              .13 if j%4 else .272,.393 if j%4 else .568,.221,rz=-j*22.5)
    for j in range(4):
        a.box(N,x,y,z-.492,.182,3.48,.198,rz=45*j)
    hand=lively(p,a,'needle',(x,y,z-.781),(0,0,37))
    for s in S:
        hand.box(C if s>0 else D,x,y+s*.782,z-.773,.576,1.687,.36)
        hand.box(C if s>0 else D,x,y+s*1.713,z-.778,.336,.641,.32)
    hand.box(G,x,y,z-1.051,.663,.623,.311,rz=45)


def min_hollis():
    p=Person('dawn_min',0,'cloud',A,W,B,width=.876,eye='chestnut',
             face=6,smile=1,brow=1,age=True,dyes=TIDAL)
    b,h=p.body,p.head
    p.cuffs(W)
    p.robe(C,G,3.37)
    # Two white sea curls gathered into a pinned coil.
    for s in S:
        h.box('grey',4.198*s,29.225,.893,2.445,5.378,7.13,rz=-9*s)
        for i in range(4):
            h.box('cloud',s*(1.071+i*.827),32.843-i*.829,-3.592+i*.317,2.223,3.637,2.484,
                  rz=53*s,rx=10)
            h.box(W,s*(.613+i*.94),32.777-i*.862,-4.546+i*.265,.741,2.223,.774,rz=45*s)
        a=p.face
        a.hoop(G,2.377*s,26.774,-5.291,1.301,.187,.362,12)
        a.box(G,s*3.968,27.091,-3.584,.266,.263,3.651,ry=s*8)
        a.box(W,s*2.842,26.318,-5.46,.663,.152,.193,rz=s*47)
        a.box('grey',s*2.611,29.036,-4.558,2.678,.339,.429,rz=s*7)
        drop(p,s,A)
        # The ivory shirt gathers into the cuff.
        p.arms[s].box(W,s*X,19.848,.221,4.468,4.488,4.747,rz=8*s)
        p.fore[s].box(W,s*X,15.977,0,4.653,2.953,4.514,rx=13)
        b.box(A,2.162*s,18.734,-2.534,2.271,8.04,1.712,rz=-11*s)
        b.box(G,1.065*s,18.94,-3.314,.476,8.063,.59,rz=-10*s)
        b.box(B,2.512*s,13.82,-2.887,2.297,1.342,.752)
        star(b,s*2.415,20.789,-3.554,'lantern',.424)
        boot(p,s,H,B,C)
        for j in range(3):
            u=1.122+j*2.006
            pleat(p.skirt,s,8+j*5,u,7.828+j*.063,-3.607+j*.598,2.439,9.061-j*.296,C,'berry')
        pleat(p.skirt,s,19,3.964,9.116,-4.447,4.384,7.863,A,G)
        # The map of the island on her skirts.
        for j,(u,v,w) in enumerate(((4.13,11.08,1.71),(3.931,10.411,2.22),(3.619,9.721,1.29),
                                     (4.683,9.145,2.745),(5.667,8.661,.875),(3.119,7.558,.833))):
            p.skirt.box('straw',s*u,v,-5.202,w,.73,.316,rz=11*s)
        star(p.skirt,5.24*s,6.791,-5.302,'lantern',.609)
    p.face.box(G,0,26.983,-5.284,2.343,.214,.323)
    bun(p,3.888,34.034,2.476,3.632)
    for i in range(14):
        t=2*pi*i/8.75
        r=3.471-i*.207
        h.box('cloud',4.64+r*cos(t),34.09+r*sin(t),.639-i*.092,1.711,2.182,1.737,rz=42*i)
    h.box(C,1.912,35.451,1.188,.479,6.247,.534,rz=25)
    h.box(C,.666,38.12,1.19,1.17,1.144,1.149,rz=31)
    # Blue chart tube over the shoulder.
    for i in range(10):
        x=i*.858-1.38
        p.pack.box(N,x,15.573+i*1.772,4.451,3.428,2.519,3.447,rz=-26)
        if i in (0,5,8,9):
            p.pack.box(G,x,15.616+i*1.772,4.438,3.934,.686,3.831,rz=-26)
    star(b,0,21.57,-3.011,C,.967)
    purse(b,-3.498,12.844,-3.371,2.643)
    compass(p)
    m=Motion(p,hold(18,41,14,swing=31,out=13),hold(31,49,6,out=17,turn=-12),
             look=(-6,5,4),torso=(-1,2,-1),step=19,pace=1.016,free=1,greet='nod',phase=.314)
    a=m.work(7.171)
    m.turn(a,'body',{.199:(-8,3,-4),.471:(-12,6,-4),.562:(1,-4,1),.73:(-1,-19,4),.862:(3,11,2)})
    m.turn(a,'head',{.137:(-16,15,6),.226:(-24,19,2),.357:(-9,8,-7),.466:(-16,11,4),
                     .562:(1,-8,0),.698:(16,-23,-9),.752:(7,-26,0),.871:(-8,21,6)})
    m.arms(a,-1,{.16:hold(47,55,2,out=13),.265:hold(54,62,13,out=11),.446:hold(38,59,3,out=19),
                 .579:hold(19,44,9,out=26),.772:hold(14,41,14,out=27),.888:hold(44,48,-2,out=22)})
    m.arms(a,1,{.112:hold(29,57,21,reach=13,swing=33),.224:hold(41,46,36,reach=23,swing=44),
                .422:hold(49,64,-16,reach=34,swing=21),.576:hold(61,72,6,out=16),.695:hold(92,24,7,out=36),
                .741:hold(95,14,19,out=42),.87:hold(32,61,17,out=23)})
    m.turn(a,'needle',{.131:(0,0,67),.361:(0,0,-157),.553:(0,0,-112),.637:(0,0,-138),.844:(0,0,31)})
    m.soften(a)
    return p


def sprat(a,x,y,z,s,dye='silver',d=1):
    a.box(dye,x,y,z,1.32,3.315,1.481,rz=d*s*9)
    a.box('mist',x+s*.578,y,z,.708,2.99,1.268,rz=d*s*10)
    a.box(W,x-s*.349,y,z-.336,.668,2.851,1.188,rz=d*s*9)
    a.box(dye,x-.33*s,y+d*1.533,z,1.125,1.132,1.024,rz=d*s*8)
    a.box(I,x-.457*s,y+d*1.44,z-.579,.478,.447,.237,rz=45)
    a.box(W,x-.49*s,y+d*1.494,z-.727,.207,.188,.143)
    a.box('mist',x+.491*s,y-d*1.843,z,.827,1.146,.738,rz=14*s)
    for k in S:
        a.box(dye,x+.569*s+.522*k,y-d*2.586,z,1.061,1.679,.613,rz=39*k)
        a.box('mist',x+.756*k,y+d*.224,z-.579,.549,1.389,.512,rz=d*k*42)


def creel(p):
    x,y,z=X,Y-.226,-1.186
    a=lively(p,p.grip[1],'creel',(x,y,z),(3,-9,6),.615)
    for i in range(10):
        t=pi*(i+.5)/10
        a.box('straw',x+2.863*cos(t),y-2.699+2.793*sin(t),z,.485,1.078,.556,rz=18*i+9)
    for j in range(4):
        u=5.028+.397*j
        a.box(H,x,y-6.235+j*.989,z,u,1.037,3.774+.158*j)
        if j>0:a.box(B,x,y-6.339+j*.978,z,u+.075,.568,3.868+.166*j)
        a.box('straw',x,y-5.812+j*.944,z,u+.316,.442,4.02+.167*j)
    for k in range(-2,3):
        a.box('straw',x+k*1.094,y-4.759,z-2.251,.436,3.658,.439,rz=k*-5)
    for k in S:
        sprat(a,x+k*1.129,y-2.68,z+.119,-k,'silver' if k>0 else 'mist')
    u=-X
    b=lively(p,p.grip[-1],'breakfast',(u,Y,-1.783),(-5,0,9))
    b.box('silver',u,Y-.891,-1.974,.927,2.296,.914)
    sprat(b,u+.236,Y-4.361,-1.924,-1,d=-1)


def osa():
    p=Person('dawn_osa',7,R,D,'mint',N,width=.972,eye='chestnut',face=8,brow=13,smile=2,dyes=TIDAL)
    h,b=p.head,p.body
    for j in range(3):
        # Ropes of hair turn over a coral comb.
        for i in range(13):
            u=pi*i/12
            x=(3.127+.747*j)*cos(u)+.41*sin(j*5)
            y=31.61+(4.028+j*.999)*sin(u)
            z=-1.41+2*j-.31*sin(3*u)
            braid(h,x,y,z,1.739+(2-j)*.226,R,'coal' if j==0 else R,15*i)
    for s in S:
        for i in range(6):
            p.face.box('copper',s*(1.754+.329*i),26.751-.11*(i*i%5),-4.394,.17+.094*(i%2),.187,.186)
        p.face.box(R,3*s,28.55,-4.762,1.311,.331,.292,rz=19*s)
        drop(p,s,O)
        for i in range(5):
            braid(h,s*(.41+i*1.084),31.811-1.331*i+.926*sin(i*.72),-3.96+i*.898,1.913,R,R,61*s)
            h.box(W,s*(.88+i*.967),31.866+.179*i-.158*i*i,-5.12+.628*i,.594,.62,.706,rz=37)
        lock=lively(p,h,'ringlets_'+str(s+1),(s*4.402,30,1.433),(7,11,5.33))
        for i in range(10):
            x=s*(4.231+sin(i*.512)*.886)
            y=30.174-i*1.179
            z=1.244+i*.483
            braid(lock,x,y,z,1.812-i*.087,R,'coal',s*19)
            if i in (1,5,8):
                lock.box(W,x,y,z,2.016-i*.08,.448,2.147-i*.074,rz=s*9)
        lock.box(O,s*3.221,18.519,5.97,1.02,1.34,1.18,rz=18)
        for i in range(7):
            h.box(W,s*(2.747+.507*i),36.369-i*.414,2.924-i*.72,.531,.571,.517,ry=39)
        p.arms[s].box('mint',X*s,20.219,.154,4.621,4.322,5.121,rz=19*s)
        p.fore[s].box('mint',X*s,16.073,.139,4.197,2.639,4.641,rx=-14)
        p.fore[s].box(W,X*s,14.994,.038,4.238,.698,4.522)
        p.fore[s].box(G,X*s,13.847,-.138,3.827,.541,4.038)
        b.box(N,3.194*s,20.761,-2.982,1.878,5.62,.881,rz=-13*s)
        b.box(G,3.817*s,21.651,-3.452,.496,3.728,.394,rz=-13*s)
        b.box(G,s*3.072,19.769,-3.581,1.348,.966,.434)
        # Whitecaps in the smock, three tiers of translucent-looking fins.
        for j in range(5):
            b.box(W,s*(.442+.589*j),17.977+.639*cos(1.49*j),-2.864,.714,.389,.398,rz=-31*s)
        for j in range(3):
            width=3.234+j*.856
            p.skirt.box('wave',s*(4.081+j*.679),9.11+j*1.21,1.082-j*1.28,width,8.756-j*1.77,3.164,
                        rz=s*(22+j*9),rx=12)
            p.skirt.box('mint',s*(5.17+j*1.151),5.747+j*1.878,1.387-j*1.184,width+.371,.712,3.776,rz=s*(22+j*9))
        p.legs[s].box(N,s*2.142,8.178,.044,4.921,6.654,5.127,ry=s*10)
        boot(p,s,N,G,I)
    h.box(C,.043,32.958,-3.854,.733,4.714,1.263,rz=-7)
    for s in S:
        h.box(C,s*.774,33.216,-3.768,.621,2.697,1.088,rz=s*-48)
        h.box(O,s*1.666,34.442,-3.814,.668,1.391,.97,rz=s*-9)
    p.mouth.box(I,0,25.674,-4.472,2.437,.952,.337)
    p.mouth.box(W,0,25.98,-4.626,2.364,.378,.209)
    p.mouth.box('blossom',.018,25.337,-4.684,1.588,.334,.186)
    b.box(D,0,18.413,-1.077,5.797,3.96,3.633)
    b.box(W,0,19.919,-2.927,5.611,.437,.389)
    b.box(O,0,14.528,0,9.137,2.759,6.237)
    b.box('copper',-.42,14.74,-3.23,8.39,.365,.38)
    b.box(O,-2.47,14.47,-3.78,2.356,2.113,1.473,rz=39)
    for j in range(2):
        a=lively(p,b,'sash_'+str(j),(-2.51,14.451,-3.471),(7,-11,9),.192+j*.281)
        a.box(O,-3.362-.823*j,10.761+j*.654,-3.818,1.613,7.946-j*1.196,.731,rz=-(14+11*j))
        a.box(G,-4.228-1.325*j,7.162+j*1.395,-3.924,1.673,.518,.917,rz=-(14+11*j))
    creel(p)
    m=Motion(p,hold(14,33,3,out=25),hold(48,81,8,out=27),
             look=(3,15,1),torso=(3,1,-4),step=27,pace=.828,free=-1,greet='nod',phase=.786)
    a=m.work(5.864)
    m.turn(a,'body',{.15:(-12,6,-4),.277:(4,-7,8),.426:(11,-8,4),.641:(6,11,-2),.747:(-7,4,6),.844:(-13,-5,-7)})
    m.turn(a,'head',{.135:(-21,-15,8),.229:(-5,19,8),.384:(23,21,8),.479:(28,12,-6),
                     .634:(19,-18,-4),.728:(-8,-16,7),.863:(-14,12,1),.918:(4,19,-2)})
    m.arms(a,1,{.086:hold(32,39,-12,out=27),.216:hold(16,22,4,out=32),.33:hold(11,16,7,out=26),
                .584:hold(9,28,3,out=29),.734:hold(23,47,-13,out=23),.85:hold(36,37,-4,out=32)})
    m.arms(a,-1,{.106:hold(31,38,2,reach=16,swing=42),.172:hold(28,47,0,reach=28,swing=58),
                 .278:hold(71,65,11,out=31),.377:hold(96,47,6,out=18),.439:hold(121,43,15,out=34),
                 .546:hold(91,39,18,out=17),.622:hold(81,61,17,out=28),.793:hold(32,74,2,out=13),
                 .85:hold(41,64,-8,out=16)})
    m.turn(a,'breakfast',{.175:(0,0,-17),.324:(4,12,31),.458:(-3,-7,-21),.569:(8,-29,17),
                          .648:(4,5,-22),.782:(7,12,19),.868:(6,4,-9)})
    m.soften(a)
    return p


def pressure(p):
    a=p.grip[-1]
    x,y,z=-X+3.417,Y-.389,-1.911
    # Cast spokes and an enamel rim worn through on one handle.
    b=lively(p,a,'valve',(-X,y,z),(0,0,4))
    for i in range(3):
        b.box(G,x,y,z,.867,6.916,.714,rz=i*60)
        b.box(M,x,y,z+.45,1.013,6.843,.26,rz=i*60)
    b.hoop('wine',x,y,z+.213,3.592,1.232,1.083,14)
    b.hoop(C,x,y,z-.314,3.652,.882,1.123,14)
    b.box(M,x,y,z,2.375,2.249,1.372,rz=45)
    b.box(G,x,y,z-.614,1.717,1.791,1.178,rz=12)
    b.box(M,x,y,z-1.171,.969,.912,.562,rz=45)
    for j in range(7):
        t=pi*j/6
        b.box('copper',x+3.833*cos(t),y+3.833*sin(t),z-.868,.623,.242,.144,rz=j*30)


def sea_helmet(p):
    # The circular opening frames his face. Both hinges sit behind his
    # ears. The great weight stays on the shoulders when he turns to laugh.
    h=p.pack
    for j in range(6):
        w=(11.7,13.454,14.23,13.883,11.799,8.128)[j]
        h.box('verdigris',0,28.117+j*1.778,5.317-j*.447,w,2.493,w*.798,rx=-13)
        if j in (0,1,3,5):
            h.box(M if j%2 else G,0,28.671+j*1.772,5.361-j*.413,w+.437,.472,w*.829,rx=-13)
    for s in S:
        for j in range(8):
            # The screw ring follows the brass neck band to the rear.
            t=(j-3)*pi/10
            h.box(G,s*6.487*cos(t),31.74+6.345*sin(t),.717-1.871*sin(t),
                  1.162,2.534,1.623,rz=s*j*18-s*54,rx=14)
            h.box(M,s*6.539*cos(t),31.785+6.313*sin(t),-.274-1.862*sin(t),
                  .512,.534,.657,rz=45)
        for j in range(12):
            t=pi*j/6
            h.box(G,s*6.755,33.585+2.402*sin(t),4.426+2.417*cos(t),1.742,.81,1.519,rx=-30*j+90)
        h.box(I,s*7.231,33.517,4.415,1.076,4.034,4.188,rx=25)
        h.box(G,s*7.799,33.483,4.391,.593,.443,4.448)
        h.box(G,s*7.799,33.483,4.391,.541,4.517,.435)
        for j in range(8):
            dx=5.14+1.113*sin(pi*j/7)
            h.box('iron',s*dx,23.182-j*1.067,1.978+.415*j,1.723,1.541,1.848,rx=-19)
    h.box(N,0,37.073,1.126,5.013,4.73,1.251,rx=-32)
    h.hoop(G,0,37.347,.473,3.094,.919,1.228,12)
    h.box(M,0,37.312,-.166,5.771,.642,.725)
    h.box(G,0,37.361,-.201,.643,5.654,.631)
    h.box('wisp',-1.114,38.57,-.274,1.593,1.462,.423)


def bram():
    dyes={**SCARLET,'verdigris':'233036 305154 558777 89ba90 cde3a4',
          'wine':'1b1019 501a1c 722329 9b332b d65531',
          'copper':'521e1c 89241a cd5113 ff8525 ffc650'}
    p=Person('dawn_bram',3,'copper','wine','wine',H,width=1.287,
             eye='blue',brow=16,smile=2,age=True,face=4,bald=True,dyes=dyes)
    b,h=p.body,p.head
    sea_helmet(p)
    p.cuffs(B,G,H)
    for s in S:
        h.box('grey',s*4.033,28.483,1.349,2.384,4.601,5.777,rz=-19*s)
        for j in range(4):
            h.box('cloud',s*(4.376+.254*j),29.378-.523*j,-1.183+.814*j,
                  2.383,2.423,2.611,rz=-23*s,rx=27)
        h.box('copper',s*2.315,29.263,-4.361,3.081,1.084,1.021,rz=s*17)
        a=p.mouth
        # A drooping double curl parts with the jaw.
        for j in range(5):
            x=s*(.924+j*1.172)
            y=(26.399,26.179,25.544,25.09,25.582)[j]
            a.box('copper',x,y,-5.273,1.958,1.883-j*.137,1.464,rz=s*(-23+j*12))
            a.box(O,x-.169*s,y+.374,-5.93,1.667,.585,.533,rz=s*(-23+j*12))
        a.box(O,s*5.956,26.361,-5.416,.68,1.696,.755,rz=-s*17)
        h.box('grey',s*3.514,24.814,-2.964,1.451,2.207,1.835,rz=-s*23)
        p.arms[s].box('wine',s*X,19.149,.147,5.724,5.401,6.112,rz=s*15)
        p.arms[s].box('copper',s*X,20.742,.038,5.719,1.042,6.379,rz=s*10)
        p.fore[s].box(M,s*X,16.367,.015,4.573,2.015,4.779)
        p.fore[s].box(G,s*X,15.978,.089,4.736,.847,4.965)
        for j in range(9):
            t=j*.479
            x=s*(4.327+.971*sin(.453*j))
            b.box('iron' if j%2 else I,x,23.057-.972*j,-2.194+.931*cos(t),1.374,1.388,1.371,rz=-s*16)
            if j in (2,6):b.box(G,x,23.01-.977*j,-2.231+.941*cos(t),1.611,.539,1.696,rz=-s*16)
        b.box(B,2.548*s,17.516,-3.706,.944,9.239,.877,rz=-9*s)
        for y in (15.632,18.986):b.box(G,s*(2.439+.144*(y-16)),y,-4.131,1.681,.782,.654)
        boot(p,s,H,G,B)
        p.legs[s].box('wine',s*2.256,8.944,.074,4.892,4.319,5.088)
        p.legs[s].box(M,s*2.473,5.438,-2.187,3.264,2.711,.791)
        p.legs[s].box(G,s*2.473,5.438,-2.603,2.462,1.807,.337)
        for k in range(3):p.legs[s].box(G,s*2.122+(k-1)*1.182,1.316,-3.587,.407,.436,.417)
    for i in range(14):
        a=pi*i/7
        b.box(O,5.973*sin(a),12.136,3.802*cos(a),3.216,2.538,1.783,ry=i*180/7)
        b.box('straw',5.998*sin(a),12.143,3.867*cos(a),.419,2.863,1.914,ry=i*180/7)
        b.box(G,5.441*sin(a),22.155,3.603*cos(a),2.641,1.297,1.279,ry=i*180/7)
    b.box(M,0,17.531,-3.512,1.26,6.182,.561)
    b.box(G,0,13.711,-4.188,2.603,1.975,.784)
    star(b,2.889,20.317,-4.681,'glass',1.377)
    p.mouth.box(I,0,24.766,-4.428,3.598,1.413,.842)
    p.mouth.box('blossom',0,24.351,-4.913,2.315,.512,.235)
    p.mouth.box(W,.057,25.245,-4.947,3.262,.565,.343)
    h.box('skin',0,26.954,-5.015,2.413,1.477,1.661)
    h.box('blossom',.058,27.163,-5.845,1.798,.896,.408)
    h.box(I,-2.017,30.044,-4.708,2.299,2.338,1.346,rz=-18)
    h.hoop(G,-2.043,30.091,-5.158,1.414,.381,.719,10)
    h.box('wisp',-1.701,30.626,-5.562,.546,.479,.225)
    pressure(p)
    m=Motion(p,hold(-7,34,-17,out=33,swing=24),hold(41,51,6,out=19),
             look=(4,10,-3),torso=(4,6,3),step=16,pace=1.267,free=1,greet='bow',phase=.054)
    a=m.work(6.383)
    m.turn(a,'head',{.095:(-17,18,-2),.243:(-21,11,6),.31:(-17,17,-3),.449:(-12,-11,0),
                     .59:(6,-17,-4),.668:(16,-6,3),.73:(12,1,-4),.795:(17,3,1),.915:(-2,14,3)})
    m.turn(a,'body',{.162:(-9,14,-1),.238:(-12,12,7),.349:(-8,-6,3),.51:(0,-12,-6),
                     .652:(11,-6,-5),.716:(6,-2,-6),.776:(12,1,-4),.931:(3,0,9)})
    m.arms(a,-1,{.102:hold(31,43,8,out=16),.253:hold(54,51,12,out=27,roll=-42),
                 .347:hold(35,51,8,out=11,roll=24),.522:hold(52,57,3,out=27,roll=-24),
                 .638:hold(36,41,8,out=31),.782:hold(22,67,18,out=36),.913:hold(23,57,24,out=27)})
    m.arms(a,1,{.123:hold(29,67,1,reach=19,swing=39),.257:hold(41,69,3,reach=18,swing=43),
                .345:hold(32,33,8,out=9,reach=14),.464:hold(46,63,7,reach=22,swing=34),
                .641:hold(27,81,-7,out=43),.767:hold(-8,24,5,out=42),.897:hold(6,26,-8,out=26)})
    m.turn(a,'mouth',{.566:(0,0,0),.65:(0,-.217,-.156),.738:(0,-.051,-.062),.783:(0,-.324,-.23)},True)
    m.soften(a)
    return p


def lens_pose(view):
    # Solve the actual two pivots, including the 0.12 / 0.24 forward
    # offsets. Recompose all three rotations and check the rim against
    # the eye before the animation is allowed into a resource pack.
    from math import atan2,degrees,dist,hypot,sqrt
    from folk_motion import matrix,product,facing
    from folk_wedding import orientation

    def plus(a,b,t=1):
        return tuple(x+y*t for x,y in zip(a,b))
    def dot(a,b):
        return sum(x*y for x,y in zip(a,b))
    def scale(a,t):
        return tuple(x*t for x in a)
    def mul(a,b):
        return tuple(dot(row,b) for row in a)
    def inverse(a):
        return list(zip(*a))
    def r(v,f,h):
        pitch=atan2(hypot(v[0],v[2]),-v[1])-atan2(f,h)
        yaw=atan2(-v[0],-v[2])
        return matrix((degrees(pitch),degrees(yaw),0))

    goal=matrix(view)
    eye=plus((0,23.25,0),mul(goal,(-1.782,4.56,-5.371)))
    start=(-X,21.25,.12)
    target=plus(eye,mul(goal,(0,3.276,1.22)),-1)
    d=dist(target,start)
    a,b=hypot(4.73,.12),hypot(4.05,.24)
    if not abs(a-b)<d<a+b:raise ValueError(('glass out of reach',view,d))
    n=scale(plus(target,start,-1),1/d)
    pole=(-.82,-1,-.12)
    perp=plus(pole,n,-dot(n,pole))
    run=(a*a-b*b+d*d)/(2*d)
    elbow=plus(plus(start,n,run),perp,sqrt((a*a-run*run)/dot(perp,perp)))
    shoulder=r(plus(elbow,start,-1),.12,4.73)
    fore=r(plus(target,elbow,-1),.24,4.05)
    pose=tuple(orientation(q) for q in (shoulder,product(inverse(shoulder),fore),product(inverse(fore),goal)))
    out=start
    cur=matrix((0,0,0))
    for k,v in zip(pose,((0,-4.73,-.12),(0,-4.05,-.24),(0,3.276,1.22))):
        cur=product(cur,matrix(k))
        out=plus(out,mul(cur,v))
    if dist(out,eye)>1e-5:raise ValueError(('lens contact',out,eye))
    return facing(-1,pose)


def glass(p):
    h=p.grip[-1]
    x,y,z=-X,Y+3.276,-.24
    # A sliding brass telescope. Its near face is exactly 1.22 behind
    # the hand, in the local orientation solved by lens_pose.
    for j,(a,b,r,dye) in enumerate(((1.22,-.741,.693,I),(.614,-3.431,.978,G),
                                     (-.315,-3.011,1.013,M),(-3.104,-6.78,1.279,H),
                                     (-3.172,-3.785,1.39,G),(-5.982,-7.013,1.589,G))):
        for k in (0,45):h.box(dye,x,y,z+(a+b)*.5,r*1.888,r*1.888,a-b,rz=k)
    h.hoop(M,x,y,z-7.084,1.719,.638,.816,12)
    h.hoop(G,x,y,z-7.381,1.619,.371,.461,12)
    h.box('glass',x,y,z-7.23,2.416,2.398,.428,rz=26)
    h.box('wisp',x+.361,y+.313,z-7.487,1.072,1.419,.236,rz=19)
    h.box(B,x,Y+1.436,z,1.064,2.897,1.521)
    h.box(G,x,Y+1.539,z,1.315,.518,1.699)
    for i in range(3):
        h.box(N,x+1.057,Y+1.779+i*.566,z-.419,1.137,.65,1.577,rz=23)


def embroidery(a,s):
    # A small koi picked out in ivory, crimson and gold. The fin and
    # dorsal spots follow the tilted front gore of the coat.
    def stitch(col,x,y,w,h,rz,forward):
        a.box(col,s*x,y,-3.937-forward,w,h,.344,rz=s*rz)
    stitch(G,3.981,9.937,2.418,4.19,-31,.27)
    stitch(W,3.948,9.879,1.997,3.783,-31,.487)
    stitch(W,3.34,10.817,2.013,1.939,21,.607)
    stitch(C,4.11,9.997,1.204,.695,68,.763)
    stitch(C,3.394,11.497,1.302,.759,-27,.813)
    stitch(I,2.992,10.823,.39,.413,45,.846)
    stitch(W,5.01,7.722,.919,2.358,23,.392)
    stitch(W,3.98,6.879,2.278,.876,29,.326)
    stitch(G,5.715,6.463,1.843,.418,-52,.311)
    stitch(O,5.302,10.45,.743,1.837,-62,.573)
    for j in range(3):stitch('wave',4.72+j*.661,5.876-.673*sin(j*1.399),1.537,.611,28*j,.51)


def rei():
    p=Person('dawn_rei',6,N,C,W,N,width=.924,eye='chestnut',brow=19,smile=1,
             face=22,dyes={**TIDAL,'indigo':'070619 171129 231d40 413c63 757195'})
    b,h=p.body,p.head
    p.cuffs(N,G,N)
    h.box(N,1.123,33.142,2.558,4.163,4.557,4.895,rz=-31)
    for j in range(4):
        h.box(N,1.524+j*1.02,36.286-.611*j,4.086+j*1.423,3.904-j*.44,
              5.276-j*.611,4.414,rz=33+j*6,rx=-32+j*17)
        h.box('mist',1.812+j*1.36,37.78-.939*j,2.176+1.38*j,2.344,.374,1.599,rz=27)
    h.box(G,1.091,34.329,2.933,4.453,1.585,4.358,rz=-23)
    for s in S:
        for j in range(3):
            # The wing badge is pinned either side of the knot.
            h.box(G,s*(4.442-.416*j)+1.036,35.71-.732*j,1.879,
                  4.671-j*.418,.941,.824,rz=s*(26-j*12),ry=-s*26)
        for j in range(4):
            h.box(N,s*(1.323+j*1.301),31.451-j*.491,-4.045+j*1.343,2.063,4.017+.711*j,2.027,
                  rz=-s*(28+8*j),rx=22)
        h.box(N,4.476*s,27.834,-2.93,1.268,4.16,1.942,rz=s*13)
        h.box(G,4.848*s,26.135,-1.676,.688,1.035,.739,rz=29)
        h.box(B,s*2.038,31.089,-4.715,4.09,2.68,.919,rz=s*12)
        h.box(O,s*2.112,31.248,-5.274,2.372,2.118,.437,rz=12*s)
        h.hoop(G,s*2.119,31.186,-5.212,1.541,.537,.977,8)
        h.box(L,s*2.412,31.581,-5.671,.427,.981,.225,rz=28)
        b.box(W,s*.977,17.301,-2.722,2.383,9.443,.648,rz=-8*s)
        b.box(C,2.923*s,18.682,-2.251,2.942,8.674,1.813,rz=-11*s)
        b.box(G,1.912*s,18.786,-3.186,.538,8.426,.546,rz=-11*s)
        b.box(B,1.718*s,13.626,-3.21,3.367,1.999,.731)
        for j in range(3):
            b.box(M,1.407*s,15.742+j*2.136,-3.378,1.824,.716,.617)
            b.box(G,1.929*s,15.785+j*2.136,-3.747,.667,.759,.397)
            p.arms[s].box(G,X*s,18.681+j*1.278,-2.371,2.113,.477,.431,rz=s*27*(-1)**j)
        p.arms[s].box(C,s*X,19.871,.161,4.311,5.56,4.744,rz=6*s)
        p.arms[s].box(G,s*X,22.137,-.011,4.8,.539,4.784,rz=6*s)
        p.fore[s].box(W,s*X,16.67,.022,4.731,1.353,4.929,rz=11*s)
        p.fore[s].box(G,s*X,16.089,-.133,4.49,.541,4.713)
        boot(p,s,N,I,N)
        k=p.skirt
        k.box(W,1.381*s,9.594,-3.17,2.631,7.659,.925,rz=s*8)
        pleat(k,s,19,4.278,8.859,-3.487,4.15,9.573,C,G)
        for j in range(3):
            k.box(C,s*(5.199+.431*j),8.418-.518*j,-1.39+1.483*j,3.03,10.715,
                  2.196,rz=18*s,ry=19*s)
            k.box(G,s*(6.847+.429*j),3.224-.528*j,-1.51+1.483*j,3.193,.746,2.28,rz=18*s)
        embroidery(k,s)
    p.face.box(H,2.52,28.813,-4.816,.258,2.539,.276,rz=-31)
    p.face.box('skin',2.268,28.921,-4.92,.224,2.27,.237,rz=-31)
    p.mouth.box(B,-.831,25.511,-4.417,1.523,.264,.247,rz=-9)
    star(b,0,13.774,-3.824,I,1.11)
    purse(b,-4.23,13.04,-2.593,2.991)
    b.box('berry',0,22.972,-.481,9.413,1.86,5.388)
    b.box(C,.094,22.471,-2.007,10.073,1.674,3.293,rz=12)
    b.box('berry',-1.971,23.291,-2.667,5.211,1.083,2.246,rz=-15)
    for j in range(2):
        q=lively(p,b,'pennant_'+str(j),(2.881,22.876,2.435),(-15+j*8,13,-8-j*9),.172*j)
        for i in range(5):
            q.box(C if i%2==0 else 'berry',3.277+i*1.397,22.824-2.145*j+1.359*sin(i*1.731+j),
                  2.167+i*1.386,3.283-i*.152,2.527-i*.194,.794,ry=-43,rz=31*cos(i*1.761+j))
    glass(p)
    m=Motion(p,hold(-18,42,-24,out=29,swing=39),hold(24,53,31,out=24,turn=-17),
             look=(-4,14,3),torso=(2,6,-2),step=31,pace=.711,free=1,greet='wave',phase=.487)
    a=m.work(5.587)
    eyes={.081:(-11,11,6),.197:(-5,19,4),.287:(3,12,3),.817:(6,16,0),.946:(-7,-9,1)}
    pose={.146:hold(41,52,34,out=29),.231:hold(66,53,20,out=26,roll=8),
          .291:hold(86,35,13,reach=11,out=7),.784:hold(83,46,19,out=27),.92:hold(36,61,32,out=21)}
    for j in range(42):
        t=.338+j*.00941
        q=j/41.
        eyes[t]=(7+4.33*sin(q*2*pi),14-8*cos(q*pi),1.284*cos(q*pi))
        pose[t]=lens_pose(eyes[t])
    m.turn(a,'head',eyes)
    m.arms(a,-1,pose)
    m.arms(a,1,{.125:hold(-11,39,-6,out=28,swing=24),.23:hold(11,79,26,out=32),
                .346:hold(-9,31,22,out=18),.525:hold(-18,33,-19,out=31,swing=31),
                .673:hold(8,39,-21,out=48),.769:hold(42,16,49,out=77),.888:hold(38,28,29,out=53)})
    m.turn(a,'body',{.181:(-4,-11,3),.28:(2,-14,3),.356:(0,-11,-3),.641:(3,12,2),.724:(2,10,4),
                     .793:(5,-4,2),.874:(-3,-16,4)})
    m.soften(a)
    return p


def rain_hat(p):
    # The back of the brim kicks up over the basket. A little sun
    # hangs below the line of patches on the right.
    h=p.head
    hat=lively(p,h,'listening',(0,31.4,0),(2,1,2),.336)
    for i in range(8):
        r=10.678-i*1.241
        y=30.819+.882*i
        mat=D if i==2 else 'linen'
        for j in range(4):
            hat.box(mat,0,y,.196,r*1.85,1.017,r*.79,ry=45*j)
    for j in range(4):
        hat.box(D,0,32.763,.122,14.492,.671,6.294,ry=45*j)
    for j in range(3):
        x=3.331+1.831*j
        y=34.557-.761*j
        z=-6.15+.395*j
        hat.box('moss',x-.754,y-.363,z,.799,1.994,.697,rz=-52)
        hat.box('berry',x,y,z-.364,2.216,2.217,.828,rz=45)
        for s in range(5):
            t=s*pi*.4
            hat.box(C,x+.86*sin(t),y+.86*cos(t),z-.904,1.078,1.165,.581,rz=-72*s)
        hat.box(G,x,y,z-1.269,.931,.81,.429,rz=28)
        hat.box('lantern',x-.184,y+.092,z-1.48,.33,.312,.131,rz=21)
    sun=lively(p,hat,'hat_charm',(7.02,31.389,-6.381),(5,5,16),.338)
    sun.box(G,7.02,30.675,-6.381,.276,2.378,.341)
    sun.box('lantern',7.02,29.379,-6.381,1.717,1.744,.715)
    sun.box(G,7.02,29.379,-6.381,1.814,1.824,.694,rz=45)
    for j in range(8):
        t=j*pi/4
        sun.box(G,7.02+1.377*cos(t),29.379+1.377*sin(t),-6.381,.817,.32,.341,rz=45*j)
    for s in S:
        sun.box(I,7.02+.392*s,29.479,-6.746,.187,.23,.164)
    sun.box(M,7.02,29.036,-6.752,.414,.197,.163)


def sweet_fig(h,x,y,z,r=1,cut=False):
    h.box('mulberry',x,y-.392*r,z,2.826*r,2.632*r,2.597*r,ry=15)
    h.box('violet',x,y-.243*r,z,3.184*r,2.462*r,1.851*r,ry=4)
    h.box('mulberry',x,y+1.113*r,z,1.876*r,1.447*r,1.815*r,rz=21)
    h.box('moss',x-.391*r,y+1.914*r,z,.658*r,.913*r,.773*r,rz=24)
    h.box('jade',x+.826*r,y+1.818*r,z,1.722*r,.766*r,.681*r,rz=31)
    if cut:
        h.box(L,x,y,z-1.253*r,2.52*r,2.789*r,.539*r,rx=-9)
        h.box(C,x,y-.065*r,z-1.497*r,2.182*r,2.435*r,.346*r,rx=-9)
        h.box('lip',x,y-.011*r,z-1.662*r,1.296*r,1.444*r,.238*r,rx=-9)
        for j in range(9):
            t=j*pi/4.5
            h.box(G if j%3 else W,x+.732*r*sin(t),y+.81*r*cos(t),z-(1.787+.134*cos(t))*r,
                  .222*r,.382*r,.313*r,rz=-40*j)


def fig_basket(p):
    a=p.pack
    for j in range(7):
        y=12.16+1.41*j
        w=10.481+.571*j
        a.box('straw' if j%2 else H,0,y,7.172,w,1.528,7.119+.177*j)
        for s in S:
            a.box('straw' if j%2==0 else M,w*.504*s,y,7.262,.372,.942,7.364)
            a.box(B,s*(5.327+j*.271),y,7.624,.435,1.679,.731)
            a.box(L,s*(5.431+j*.271),y,7.624,.392,1.479,.392)
    for i in range(7):
        a.box(M,(i-3)*1.972,16.68,11.36,.436,9.074,.524)
    for i in range(5):
        sweet_fig(a,(i-2)*2.501,22.218+1.044*sin(i*2.32),8.83-1.036*cos(i*2.86),.926)
    for s in S:
        sweet_fig(a,5.042*s,22.163,5.649,.899)
    a.box('straw',0,24.121,10.942,14.291,.981,7.781,rx=17)
    a.box(M,0,24.529,10.772,12.836,1.033,6.385,rx=17)
    a.box('straw',0,25.432,10.692,9.164,1.269,4.416,rx=17)
    a.box(B,0,26.118,10.522,3.62,.761,1.372,rx=17)

def tam():
    dyes={**TIDAL,'linen':'805840 c9a689 f2d7ba fff6ef ffffff',
          'orange':'5c1528 9b2e1e d44c19 ff7923 ffb94e',
          'violet':'2a1035 511553 7c2073 bf4193 fa8db7',
          'mulberry':'351641 602054 a73283 ca4999 ff92c3',
          'cloud':'927968 b19786 dac8bc f6ede3 fffff7'}
    p=Person('dawn_tam',5,'cloud','orange','orange','sage',
             width=1.081,face=4,brow=9,smile=2,age=True,dyes=dyes)
    b,h=p.body,p.head
    rain_hat(p)
    fig_basket(p)
    for s in S:
        # Moustache in two locks with an independent laughing chin.
        for i in range(3):
            h.box('grey',4.336*s,28.891-1.273*i,.75+1.34*i,2.362,3.678,2.147,rz=19*s)
            h.box('cloud',4.55*s,28.665-1.095*i,-.425+i*1.326,1.384,2.798,1.662,rz=22*s)
            p.face.box('linen',s*(.47+.92*i),26.015-.211*i*i,-4.648+.172*i,
                       1.413,1.229,1.053,rz=-s*(11+i*21))
            p.face.box('cloud',s*(1.104+i),29.524-.204*i,-4.373,
                       1.194,.983,.894,rz=-s*(3+11*i))
        h.box('cloud',3.695*s,26.724,4.261,2.457,3.033,2.703,rz=29*s)
        p.mouth.box('cloud',.58*s,23.859,-4.406,1.358,1.942,1.418,rz=-22*s)
        p.mouth.box('linen',.381*s,23.672,-5.01,.954,1.381,.615,rz=-15*s)
        # Crossed bands of the robe, padded shoulder straps.
        b.box(L,s*1.378,19.945,-2.679,1.673,7.419,.837,rz=-s*30)
        b.box(W,s*1.035,20.113,-2.998,1.083,7.223,.493,rz=-s*30)
        b.box('orange',s*3.189,16.119,-2.729,2.536,10.583,1.139,rz=-s*8)
        b.box(C,s*2.978,17.771,-3.322,.661,7.337,.328,rz=-s*18)
        b.box(B,s*3.948,18.111,-3.398,1.126,8.747,1.129,rz=-s*7)
        b.box('straw',s*3.864,19.481,-3.711,.714,6.096,.639,rz=-s*7)
        b.box(M,s*3.661,18.364,-4.067,1.461,.929,.382,rz=-s*7)
        b.box('straw',s*4.118,22.943,1.231,1.169,1.171,8.133,rx=-3)
        # Orange hems with two tiny embroidered persimmons.
        a=p.skirt
        a.box('orange',s*4.072,10.761,-1.554,3.327,8.036,2.961,rz=s*11)
        a.box(C,s*3.269,10.741,-3.079,.691,7.711,.737,rz=s*11)
        for j in range(2):
            x=s*(4.797-j*.596)
            y=8.637+3.678*j
            a.box(O,x,y,-3.445,1.643,1.574,.38,rz=19)
            a.box('lantern',x,y,-3.727,1.147,1.253,.32,rz=45)
            a.box('jade',x+.346,y+.953,-3.586,1.023,.531,.378,rz=25)
        a=p.fore[s]
        a.box('orange',s*X,15.271,0,4.767,4.561,5.264)
        a.box(C,s*X,13.861,0,4.877,.537,5.367)
        a.box(W,s*X,13.21,0,4.451,.961,4.917)
        a.box(L,s*X,12.717,0,4.143,.443,4.49)
        a=p.legs[s]
        x=s*2.074
        a.box('mulberry',x,8.828,.04,4.447,6.172,5.022)
        a.box('violet',x,6.964,-.341,4.222,2.511,4.757)
        a.box('skin',x,3.67,-.138,3.893,3.931,4.097)
        a.box('skin',x,1.411,-2.245,3.964,1.317,3.263)
        a.box('moss',x,2.271,-1.027,4.061,.882,5.178)
        a.box('moss',x,3.436,0,4.134,.716,4.235)
        a.box('straw',x,.544,-1.013,4.092,1.017,5.881)
        for j in range(3):
            a.box('skin',x+j-1,1.459,-3.591,1.118,.947,1.027)
    p.face.box('skin',0,26.556,-4.956,1.628,1.016,1.138,rz=4)
    b.box(D,0,13.442,-2.27,8.341,2.472,2.708)
    b.box(G,0,13.733,-3.993,2.643,1.863,.391)
    b.box(D,0,13.747,-4.241,1.658,1.073,.341)
    a=p.skirt
    a.box(D,0,8.752,-3.293,6.967,6.931,1.456,rx=4)
    # A long cloud spirals over the apron fringe.
    for j in range(9):
        a.box(W if j%2 else D,j*.771-3.093,5.04,-3.612,.656,1.039,.689)
    for j in range(15):
        t=j*.758
        r=.219+j*.076
        a.box(L,1.217+r*sin(t),8.244+r*cos(t),-4.119,.678,.679,.382)
    for j in range(8):
        a.box(W,-3.217+j*.509,7.722+.494*sin(j*.872),-4.254,.819,.617,.379)
    sweet_fig(p.grip[1],X,Y+2.116,-1.731,1.041,True)
    # Is it raining? Hold a palm out, test with the other hand.
    # Turn the open fig up to the sky to catch the first drop.
    m=Motion(p,hold(17,56,-6,out=31),hold(23,28,16,out=27),
             look=(-3,-14,2),torso=(6,-5,-2),step=21,pace=.672,free=-1,greet='nod',phase=.213)
    a=m.work(7.416)
    m.turn(a,'head',{.154:(-15,-28,-4),.257:(16,6,4),.361:(21,13,0),.458:(26,20,4),
                     .579:(-7,29,-9),.641:(-17,17,4),.762:(-3,-17,2),.847:(14,7,2),.921:(5,3,-5)})
    m.turn(a,'body',{.176:(11,-10,-8),.288:(-7,11,-4),.418:(-9,14,-1),.564:(6,16,-8),
                     .662:(14,8,-2),.775:(8,-13,4),.86:(-7,-6,3)})
    m.arms(a,-1,{.136:hold(8,24,6,out=31),.265:hold(47,57,63,out=49,turn=21),
                 .332:hold(68,41,88,out=52,turn=30),.466:hold(92,24,81,out=56,turn=21),
                 .557:hold(49,58,72,out=33),.653:hold(28,58,74,out=11,swing=22),
                 .72:hold(12,53,43,out=24),.869:hold(34,27,42,out=43)})
    m.arms(a,1,{.161:hold(27,52,9,out=21),.391:hold(13,38,6,out=38),
                .532:hold(11,49,9,out=44),.714:hold(37,35,16,out=31),
                .799:hold(61,37,31,out=23),.869:hold(78,36,59,out=21),.914:hold(58,34,39,out=22)})
    m.soften(a)
    return p


def write(g):
    for actor in (min_hollis,osa,bram,rei,tam):
        actor().rig.write(g)
