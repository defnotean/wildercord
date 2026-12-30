"""The cobra. Scales climb the gold-bound hood. The snake on the
right arm coils in opposite arcs as the elbow bends."""
from math import cos,sin,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath,shoe
from master_needle import S,Loom,belt,torso


def dyes(p):
    colours(p,{
        'skin':'894336 b06245 d5875e f8af7f ffcc9e',
        'mask':'0b0a12 18131b 24182b 38283f 59405f',
        'plum':'1a0e1a 28132c 4f295c 65397a 834e99',
        'scale':'100e25 251840 583883 7553a6 926bbb',
        'violet':'24173b 352156 6747a7 896ac9 a590e9',
        'sable':'0c0912 17111a 251927 392838 533b50',
        'gold':'794219 a95d24 cf802d f7b946 ffdf82',
        'brass':'522418 793519 99521e c6802e f4ae42',
        'acid':'806322 a49925 d3c636 e9e343 ffff83',
        'boot':'130d1a 22182d 35203d 522e63 784885'
    })
    for i in range(3):
        a=Loom(p,'serpent'+str(i),21,30,'scale',2,0)
        for j in range(5):
            for k in range(-1,4):
                x=k*8-4*(j%2)
                y=j*6
                a.fill('scale',(x,y),(x+8,y),(x+8,y+5),(x+4,y+7),(x,y+5),v=1+(k+j)%2)
                a.line('plum',(x,y+5),(x+4,y+7),(x+8,y+5),v=0)
                a.line('violet',(x+1,y+1),(x+7,y+1),v=3)
                a.line('violet',(x+1,y+1),(x+4,y+2),(x+6,y+1),v=4)
        if i:a.outline('gold',2,2)
    a=Loom(p,'hood',24,15,'scale',3,6)
    a.line('gold',(0,13),(23,13),r=1)
    a=Loom(p,'single',9,12,'scale',3,7)
    a.fill('scale',(0,1),(8,1),(7,6),(1,8),v=2)
    a.line('violet',(0,7),(3,9),(8,6),r=1)
    a.line('plum',(0,10),(8,11),v=1)
    a=Loom(p,'hood_tile',25,10,'plum',2,0)
    for j in range(3):
        a.fill('scale',(j*8,0),(j*8+7,0),(j*8+5,8),(j*8,9),v=2)
        a.line('violet',(8*j,1),(j*8+5,1),(j*8+6,3),v=2)
        a.line('plum',(8*j,2),(j*8,9),(j*8+6,6),v=1)
    a=Loom(p,'snakeskin',13,11,'gold',3,0)
    a.line('brass',(3,0),(5,5),(3,10),v=1)
    a.line('brass',(9,0),(11,5),(9,10),v=2)
    a.line('gold',(0,2),(12,2),v=4,r=1)
    a.line('brass',(0,9),(12,9),v=2)
    a=Loom(p,'tongue',9,38,'acid',3,5)
    a.fill('acid',(1,0),(3,0),(7,37),(2,37),v=2)
    a.line('acid',(2,1),(6,23),(6,37),v=4,r=1)
    a.line('acid',(1,1),(4,28),(3,37),v=1)
    a=Loom(p,'inset',13,31,'sable',2,0)
    a.fill('sable',(0,1),(5,10),(11,13),(9,24),(2,28),v=3)
    a.line('sable',(1,20),(7,17),(11,9),v=4)


def head(p):
    h=p.head
    bands(h,'mask',R(.013,1.423,2.116,.426,0,-.173),R(.867,2.641,2.866,.564),
          R(2.787,3.181,3.039,.586),R(3.807,2.844,2.651,.628,0,.166))
    cut(h,'skin',R(-.215,.666,.678,.147,0,-.979),
        R(.287,1.193,.578,.196,0,-1.146,.193))
    cut(h,'mask',R(.044,.429,.441,.18,-.081,-1.362),
        R(1.107,2.461,.712,.244,0,-1.354))
    for s in S:
        strip(h,'mask',(s*1.387,1.633,-1.218),(s*.181,.669,-1.723),.343,.388)
        strip(h,'violet',(s*1.418,2.859,-1.138),(s*2.466,1.733,-1.042),.461,.592,end=(.079,.143))
        strip(h,'plum',(s*1.423,2.432,-1.063),(s*2.544,1.019,-.996),.52,.799,end=(.089,.112))
        strip(h,'mask',(s*1.483,2.078,-1.14),(s*1.23,.024,-.968),.521,.554,end=(.123,.211))
        h.box('sable',s*.696,1.713,-1.536,1.192,.591,.337,rz=s*21)
        h.box('acid',s*.704,1.681,-1.779,.839,.227,.217,rz=s*21)
        h.box('seed',s*.693,1.684,-1.901,.761,.179,.077,rz=s*21)
        h.box('brass',s*.739,1.691,-1.96,.083,.183,.066,rz=s*17)
        p.eyes(*h.boxes[-3:])
        h.box('violet',s*.73,1.631,-1.867,.749,.068,.064,rz=-s*11)
        p.lids(h.boxes[-1])
    cut(h,'plum',R(1.518,.166,.189,.051,0,-1.891),
        R(3.851,.711,.582,.197,0,-1.42))
    # The snake's face over the mask. A separate pair of luminous
    # eyes stays open when the master closes their own.
    for s in S:
        bevel(h,'violet',.821*s,4.698,-1.247,1.946,1.618,2.781,.217,rz=s*21)
        bevel(h,'mask',1.074*s,4.415,-2.677,1.161,.688,.298,.175,rz=s*36)
        h.box('acid',s*1.089,4.566,-2.848,1.006,.378,.227,rz=s*36)
        h.box('seed',s*1.082,4.591,-2.989,.832,.232,.097,rz=s*36)
        bevel(h,'violet',s*.768,3.931,-2.062,1.514,.716,1.694)
        bevel(h,'gold',s*.771,3.57,-2.366,1.401,.257,1.224)
        strip(h,'gold',(s*.824,3.596,-2.347),(s*.692,2.829,-2.433),.361,.391,end=(.233,.258))
        strip(h,'ivory',(s*.692,2.839,-2.427),(s*.453,2.241,-2.519),.264,.248,end=(.053,.083))
        # Eight ranks spread, then fold back toward the collar.
        for i in range(8):
            y=4.809-i*.797
            w=(2.811,3.618,4.157,4.4,4.154,3.539,2.871,2.215)[i]
            z=.766-.166*min(i,3)+.256*max(i-4,0)
            x=s*(w*.5+.413)
            cut(h,'plum',R(y-.577,w-.318,2.439,.474,x,z,.043*s),
                R(y+.237,w,2.379,.511,x,z+.054),north='hood_tile',south='hood_tile')
            bevel(h,'scale',s*(w+.136),y-.173,z-.848,1.214,.853,1.184,
                  rz=s*(41-i*12),north='hood_tile')
            edge=(s*(w+.601),y-.173,z-1.477)
            if i>0:strip(h,'gold',prev,edge,.214,.284)
            prev=edge
            if i<2:
                bevel(h,'violet',s*(w-.489),y+.034,z-1.093,1.21,.883,1.236,
                      rz=s*(-21+i*3),north='single')
    bevel(h,'scale',0,4.603,.117,2.217,1.593,2.991,.312)
    bevel(h,'violet',0,4.376,-1.936,1.22,.977,1.336)


def coil(a,r,y,sign,turns):
    n=round(turns*14)
    path=[]
    for j in range(n+1):
        phi=(j/14)*pi*2*sign
        w=r-.298*j/n
        path.append((w*sin(phi),y-2.016*j/14,-w*cos(phi)))
    for k,(u,v) in enumerate(zip(path,path[1:])):
        strip(a,'brass',u,v,.718,.668,end=(.694,.655),lap=.127)
        x,h,z=u
        q,vh,r0=v
        strip(a,'gold',(x*1.168,h+.048,z*1.178),(q*1.168,vh+.048,r0*1.178),
              .609,.474,lap=.062,north='snakeskin',south='snakeskin')
        if k%2==0:
            bevel(a,'gold',x*1.289,h+.137,z*1.297,.258,.219,.288)


def jacket(p):
    m=torso(p,'sable','mask',depth=2.413,collar=1.809,bust=.232)
    a=p.chest
    strip(a,'gold',(.378,4.981,-.924),(.623,1.644,-1.668),.18,.296)
    strip(a,'gold',(.638,1.694,-1.694),(-.249,.042,-1.427),.173,.192)
    strip(a,'gold',(-.238,.049,-1.482),(-1.779,.968,-1.224),.133,.184)
    for i in range(3):
        for j in range(3):
            x=-1.832+.878*j+.172*i
            y=4.36-i*.937-.478*j
            z=-1.703-.087*j-.184*i
            cut(a,'scale',R(y-.844,.359,.366,.079,x+.377,z-.212,.218),
                R(y+.523,1.202,.612,.152,x,z),north='single')
    for s,a,f,b in p.sides('arm','forearm','hand'):
        cut(a,'mask',R(-m.upper-.316,1.217,1.349,.274),R(.373,1.851,1.913,.384))
        cut(f,'sable',R(.716-m.reach,.882,1.023,.218),R(.479,1.382,1.427,.328))
        bevel(a,'plum',0,.241,-.017,1.978,.846,2.156,rz=-s*18)
        if s<0:
            coil(a,1.129,.1,-1,2.191)
            coil(f,.849,-.229,1,1.817)
            bevel(a,'gold',-.172,.239,-.961,1.821,.677,.806,rz=11)
            for i in range(2):
                cut(a,'violet',R(-.309-i*.323,.632,.416,.149,-.311+i*.847,-1.261),
                    R(.964-i*.147,1.227,.579,.253,-.346+i*.842,-.863),north='single')
            bevel(f,'gold',0,-4.336,-.013,1.291,.319,1.457)
        else:
            bevel(a,'gold',0,-3.863,.07,1.538,.381,1.639,rz=11)
            bevel(f,'plum',0,-1.354,.108,1.354,1.483,1.626)
            bevel(f,'gold',0,-3.882,.029,1.253,.296,1.346)
        cut(f,'boot',R(-5.143,1.461,.734,.192,0,-.271,s*.55),
            R(-4.159,1.102,1.246,.352))
        hand(p,b,s,curve=.544,fan=.331)
    a=p.hips
    belt(p,'plum','mask',1.227,2.786,3.344)
    bevel(a,'violet',0,m.sash+.614,0,3.542,.637,2.873,rz=-8)
    bevel(a,'brass',.292,m.sash,-1.569,.969,.787,.432,.171)
    a.box('gold',.271,m.sash,-1.781,.781,.642,.179)
    a.box('boot',.284,m.sash,-1.892,.472,.417,.154)
    for s in S:a.box('gold',.28+s*.887,m.sash+.114,-1.459,.649,.308,.336)
    b=p.ribbons
    for i in range(2):
        x=1.131+1.309*i
        y=-4.712-i*1.577
        z=-.874+.338*i
        # Each sash bends twice. One falls nearly straight, the
        # other rolls outward and exposes its darker underside.
        tip=1.461+i*3.28
        bands(b,'acid',R(-10.366-1.745*i,.966,.413,.156,tip,z+.377,.702*(-1)**i),
              R(-8.379-i*1.135,1.526,.547,.199,tip+.351,z+.255,-.491*(-1)**i),
              R(y,1.31,.449,.139,x,z,.536*(-1)**i),
              R(-.441,.841,.348,.127,.326,.011),north='tongue')
        cut(b,'acid',R(-10.859-i*1.763,.227,.211,.062,tip-.449,z+.408),
            R(-9.387-i*1.683,.827,.37,.137,tip,z+.301),north='tongue')


def hem(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'sable',R(-m.thigh-.473,2.641,3.01,.63,-.117*s),R(-m.thigh+1.271,3.511,3.471,.706,.019*s),
              R(-3.681,3.331,3.441,.616,-s*.153),R(2.656,2.273,2.741,.521),north='inset')
        cut(b,'sable',R(-1.672,2.022,2.211,.461),R(.519,2.841,2.878,.552,-s*.063))
        cut(b,'boot',R(-m.calf-.413,1.339,1.427,.331),R(-.811,1.917,2.118,.459))
        for i in range(2):
            w=1.633+.791*i
            bevel(b,'gold' if i else 'mask',0,-m.calf+.621+i*3.291,0,w,.422,w+.164,rz=-s*8)
        if s<0:
            cut(b,'scale',R(-m.calf+.624,1.582,.423,.159,0,-.684),
                R(-.862,2.149,.518,.139,0,-.961),north='serpent0')
            strip(b,'gold',(0,-m.calf+.692,-.917),(0,-1.13,-1.214),.189,.171)
            strip(b,'gold',(-.936,-1.988,-1.271),(.879,-2.017,-1.218),.177,.144)
        shoe(p,c,s,'boot','mask','gold')
        for j in S:c.box('gold',j*.641,-1.064,-2.369,.151,.598,.179,rz=j*13)
        c.box('gold',0,-.836,-2.421,1.199,.171,.133)
        cut(t,'plum',R(-9.319,3.169,.681,.247,s*.896,.643,.717*s),
            R(2.071,1.895,.716,.221,.114*s,.233),south='serpent2')
        if s<0:
            cut(a,'scale',R(-7.573,3.363,3.988,.697,-1.256,-.016,.641),
                R(2.749,1.751,2.646,.423,-.392,.016),north='serpent1')
            cut(a,'plum',R(-2.931,3.392,.414,.119,-.399,-2.079,.349),
                R(2.649,2.529,.391,.129,-.229,-1.452),north='serpent1')
            for j in range(3):
                x=-.977-j*.367
                y=2.593-j*1.037
                for i in range(3):
                    u=x+.907*i
                    cut(a,'violet',R(y-1.439,.414,.435,.124,u-.239,-2.389+j*.093,.309),
                        R(y+.318,1.221,.529,.136,u,-2.172+j*.086,.343),north='single')
        else:
            cut(a,'plum',R(-10.154,2.316,.514,.199,.354,-1.813,-.692),
                R(2.673,1.477,.431,.113,-.091,-1.512),north='serpent2')


def robe(p):
    dyes(p)
    head(p)
    jacket(p)
    hem(p)
    sheath(p,'sable','gold','plum')
