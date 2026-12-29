"""Working clothes, rank thread and the wear of a pupil's trade."""
from carving import ring as R, cut, bands, bevel, strip
from sect_art import C,F,M
from sect_anatomy import SHOULDER, HIP, TOP, ELBOW, PALM, swatch, shoe, hand
from rig_art import SIDES

U='rice'
B='sable'
P='silkshade'
G='glove'
K='clog'
W='laces'


def blouse(p,ink,width=1,lapel=U,inside=K,band=18.1,depth=1):
    a=p.body
    def r(y,w,d,dy=0):return R(y,w*width,d*depth,.214*d,0,dy)
    bands(a,ink,r(16.813,5.879,3.893),r(band+.397,5.217,3.644),
          r(21.637,6.519,4.327,-.079),r(23.556,7.29,3.99),r(24.477,5.87,3.7),
          r(24.841,2.813,3.24),north='linen' if ink==U else None)
    # Each lapel has an inner facing. Their edges meet just above the sash.
    cut(a,'skin',R(23.617,.254,.277,.054,0,-2.151),R(24.997,2.029,.456,.082,0,-1.788),north='cheek')
    strip(a,inside,(-.667,21.814,-2.283),(1.436*width,24.93,-1.926),.531,.311)
    strip(a,lapel,(-.139,21.817,-2.41),(1.76*width,24.86,-2.051),.774,.329)
    strip(a,inside,(1.886*width,band+.591,-2.123),(-1.631*width,24.913,-1.951),.998,.416)
    strip(a,lapel,(1.705*width,band+.429,-2.29),(-2.071*width,24.747,-2.141),1.223,.379)
    strip(a,inside,(.928*width,band+.472,-2.398),(-2.682*width,24.332,-2.035),.201,.39)
    # Two small raised wool folds on the back.
    for s in (-1,1):
        strip(a,ink,(s*1.339,band+.435,1.711),(s*2.571,23.9,1.547),.69,.541)


def belt(p,ink=K,rope=C,metal=M,y=18.071,w=5.92):
    a=p.trim
    bevel(a,ink,0,y,-.059,w,2.177,4.341,.203)
    bevel(a,ink,0,y+.822,-.086,w+.053,.581,4.47,.201)
    bevel(a,ink,0,y-1.019,-.131,w+.43,.624,4.684,.196)
    bevel(a,rope,0,y+.073,-.116,w+.324,.487,4.613,.18,rz=-2)
    a.box(metal,.04,y+.031,-2.471,w*.624,.158,.134,rz=-2)
    a.box(ink,.714,y-.681,-2.529,w*.724,.537,.239,rz=8)
    a.box(ink,-.676,y-.743,-2.591,w*.714,.486,.241,rz=-9)


def sail(a,ink,low,high,w,h,x=0,z=-3.123,*,top=0,z1=-2.167,thick=.284,fall=0,face=None):
    """A folded panel between two hems, sized independently at each end."""
    edge=.21*min(thick,w,h)
    cut(a,ink,R(low,w,thick,edge,x,z,fall),R(high,h,thick,edge,top,z1),
        north=face or ('linen' if ink==U else None))


def tabard(p,ink,x,base,top,low,z=-3.628,z1=-2.672,*,tail=0,thread=M):
    # Centre fall of embroidered silk. The bird is woven into the lower cut.
    a=p.skirt
    band=low+.524
    high=17.644
    mid=min(low+base*1.309,high-.62)
    def r(y):
        u=(y-low)/(high-low)
        return R(y,base+(top-base)*u,.303,.061,x+tail*u,z+(z1-z)*u)
    cut(a,ink,r(low),r(band))
    cut(a,ink,r(band),r(mid),north='phoenix')
    cut(a,ink,r(mid),r(high))
    a.box(thread,x,low+.381,z-.192,base-.231,.137,.128)
    for s in (-1,1):
        strip(a,thread,(x+s*(base*.5-.181),low+.376,z-.18),(x+tail+s*(top*.5-.173),17.449,z1-.151),.106,.098)
        a.box(thread,x+s*(base*.5-.272),low+.565,z-.185,.233,.347,.101)


def hem(p,ink,low,width,depth=6.449,up=6.242,lining=P,folds=True):
    a=p.skirt
    cut(a,ink,R(low,width,depth,1.053),R(17.61,up,4.109,.846),
        north='linen' if ink==U else None,south='linen' if ink==U else None)
    if not folds:return
    for s in (-1,1):
        x=width*.315*s
        edge=up*.289*s
        sail(a,ink,low-.413,17.303,width*.216,up*.201,x,-depth*.489,
             top=edge,z1=-2.07,fall=-s*.08)
        sail(a,lining,low+.113,17.287,width*.046,up*.031,width*.391*s,-depth*.458,
             top=up*.343*s,z1=-2.193,fall=s*.166)
        strip(a,ink,(s*(width*.491),low+.37,.579),(up*.463*s,17.631,.318),.714,2.11)
        strip(a,ink,(s*width*.281,low+.104,depth*.485),(up*.294*s,17.511,1.944),width*.169,.486)


def satchel(p,side=1,x=4.787,y=13.493,z=-1.687,w=3.192,*,strap=True):
    a=p.pack
    x*=side
    if strap:
        strip(a,K,(x*.831,y+.336,z-.746),(side*2.647,17.889,-1.686),.616,.371)
        strip(a,G,(x*.941,y+.387,z+.731),(side*2.84,17.491,1.532),.401,.443)
    bevel(a,'solewrap',x,y,z,w,3.151,2.041,.106,rz=side*8)
    a.box('welt',x,y+.428,z-.893,w+.071,1.469,.564,rz=side*8)
    a.box(G,x+.229*side,y-.109,z-1.218,.578,2.113,.239,rz=side*8)
    a.box(M,x+.17*side,y+.116,z-1.397,.644,.475,.216,rz=side*8)
    a.box('wheat',x+.18*side,y-.193,z-1.419,.336,.537,.182)
    for s in (-1,1):
        a.box(G,x+s*(w*.5-.226),y+s*side*.223,z-1.047,.211,2.948,.195,rz=side*8)


def frill(p,s,ink=U,ribbon=F):
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,ink,R(18.314,2.346,2.586,.533,x),R(21.472,2.523,2.91,.594,x),
          R(23.556,2.299,2.776,.523,x-s*.343),R(24.327,1.768,2.07,.433,x-s*.908,0,-s*.174),
          north='linen')
    bevel(a,ribbon,x,21.416,0,2.748,.778,3.138,.233,rz=s*6)
    bevel(a,ribbon,x,21.142,0,2.854,.292,3.164,.211,rz=s*6)
    # The work sleeve is pulled back to free both hands. Its folded
    # lining drapes under the forearm as that elbow opens and closes.
    a=p.fore[s]
    bands(a,ink,R(16.478,3.496,3.684,.461,x),R(17.552,3.982,4.144,.617,x),
          R(18.731,3.143,3.526,.561,x),R(19.233,2.673,2.714,.472,x),north='linen')
    bevel(a,ink,x,16.907,0,3.754,.725,3.994,.162,rz=-s*4,north='linen')
    for k in range(2):
        a.box(ink,x+s*(1.593+k*.276),16.988+k*.621,-.144,1.37+k*.53,2.687-.213*k,3.197,
              rz=-s*(19+k*7),north='linen')


def loose(p,s,ink=U):
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,ink,R(18.018,3.891,3.694,.597,x),R(19.381,3.61,3.762,.651,x),
          R(21.579,2.715,3.042,.643,x),R(23.556,2.569,2.953,.61,x-s*.361),
          R(24.333,1.977,2.318,.507,x-s*.978,0,-s*.181),north='linen')
    bevel(a,P,x,18.436,0,3.959,.766,3.827,.191,rz=s*4)
    bevel(a,ink,x,19.031,-.069,4.198,1.235,4.012,.187,rz=s*4,north='linen')
    bevel(a,ink,x,20.171,.041,3.547,.334,3.631,.212,rz=-s*6)


def bare(p,s,band=False):
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,'skin',R(17.721,1.74,1.794,.447,x),R(19.113,1.921,1.994,.497,x),
          R(21.737,2.209,2.328,.569,x),R(23.444,2.291,2.638,.687,x-s*.189),
          R(24.325,1.53,2,.401,x-s*.534,0,-s*.114),north='cheek')
    if band:
        bevel(a,'wheat',x,21.217,0,2.407,.872,2.619,.224,rz=5*s)
        bevel(a,M,x,21.265,0,2.458,.637,2.684,.234,rz=5*s,north='band')


def gloves(p,s):
    x=s*SHOULDER
    a=p.fore[s]
    hand(p,s,G,size=.964)
    cut(a,G,R(14.544,2.106,2.073,.377,x,-.176),R(17.741,2.413,2.484,.486,x,-.072))
    for n in range(3):
        y=14.717+n*1.324
        w=2.408+n*.158
        bevel(a,G if n!=1 else K,x,y,-.113,w,.619,w+.073,.202,rz=s*(n*5-5))
        if n:bevel(a,M,x,y-.224,-.156,w+.068,.245,w+.079,.198,rz=s*(n*5-5),north='band')


def anklets(p,s,wrap=W):
    j=p.rig.joints
    a=j['shin_'+('right' if s>0 else 'left')]
    x=s*HIP
    bands(a,wrap,R(1.111,1.957,2.114,.492,x),R(2.528,2.244,2.387,.499,x),
          R(5.317,2.538,2.724,.553,x),R(7.771,2.358,2.619,.502,x))
    bevel(a,K,x,2.224,-.013,2.464,.519,2.536,.191,rz=s*5)
    shoe(p,s,width=1.06)


def pant(p,s,ink=B,hemline=3.71,width=4.744):
    a=p.legs[s]
    x=HIP*s
    bands(a,[G if ink==B else ink,ink,ink,ink],
          R(hemline,width*.823,3.687,.657,x),R(hemline+.831,width*.926,4.327,.779,x),
          R(hemline+1.327,width,4.713,.754,x),R(7.447,width+.26,4.871,.862,x,-.077),
          R(15.834,3.193,3.495,.63,x*.911),north='fold' if ink==B else 'linen')
    bevel(a,ink,x,hemline+.321,0,width*.834,.583,3.891,.176,rz=-s*3)
    strip(a,ink,(x+width*.351*s,hemline+1.21,-1.888),(x+.622*s,14.156,-1.599),.811,.721)


def scholar(p):
    blouse(p,F,.973,U,F)
    belt(p,B,G,F,18.676,5.627)
    hem(p,B,9.884,11.94,6.071,6.221,folds=False)
    hem(p,U,7.457,10.273,6.431,5.992)
    for s,suffix in SIDES:
        sail(p.skirt,U,10.069,17.457,1.836,1.123,s*4.733,-2.622,top=s*2.459,z1=-2.084,fall=s*.198)
        sail(p.skirt,P,8.505,17.37,1.137,.739,s*3.356,-3.288,top=s*2.188,z1=-2.281,fall=.17*s)
        a=p.legs[s]
        x=HIP*s
        bands(a,'skin',R(6.712,2.118,2.488,.505,x),R(8.407,2.389,2.641,.54,x),R(12.23,2.798,3.181,.612,x),
              north='cheek')
        a=p.rig.joints['shin_'+suffix]
        cut(a,'skin',R(3.382,2.186,2.392,.51,x),R(7.49,2.325,2.561,.587,x),north='cheek')
        cut(a,U,R(1.149,2.013,2.158,.467,x),R(4.163,2.561,2.594,.48,x))
        bevel(a,'oath',x,2.929,.021,2.731,.446,2.736,.149,rz=s*5)
        bevel(a,U,x,3.81,.083,2.964,1.073,2.917,.167,rz=-s*3)
        bevel(a,U,x,3.37,-.073,2.878,.267,2.874,.131)
        shoe(p,s,width=1.078)
        hand(p,s,'skin',size=.936)
        frill(p,s)
    # Wide, two-tone obi and the satchel of stoppered scroll tubes.
    tabard(p,F,-.523,5.046,3.842,8.827,-3.653,-2.601,tail=.294)
    p.trim.box(F,-.796,15.951,-2.952,1.293,2.32,.474,rz=-3)
    p.trim.box(B,-1.48,16.016,-3.078,.249,3.818,.332,rz=-2)
    strip(p.pack,G,(4.562,13.997,-2.425),(-.963,17.926,-2.693),.541,.326)
    a=p.pack
    bevel(a,G,4.697,11.826,-1.511,4.883,5.313,2.128,.109,rz=11)
    a.box('solewrap',4.617,11.617,-2.619,4.689,4.561,.38,rz=11)
    for q in (-1,1):
        x=5.579+q*.766
        y=12.713-q*.361
        bevel(a,W,x,y,-3.107,1.193,5.457,1.26,.3,rz=10)
        for s in (-1,1):bevel(a,'welt',x-s*.451,y+s*2.376,-3.11,1.297,.635,1.351,.268,rz=10)
    a.box(G,5.68,12.671,-3.927,3.564,.919,.446,rz=10)
    for j in range(3):bevel(a,'wheat',4.67+j*.936,12.511+j*.151,-4.197,.271,.234,.212)
    a.box(G,3.333,12.55,-2.941,1.284,4.639,.367,rz=11)
    a.box(M,3.19,12.407,-3.178,.47,1.899,.33,rz=11)
    a.hoop('sedge',3.176,13.437,-3.241,.483,.289,.27,n=8)
    a.box(M,3.181,13.473,-3.429,.281,.418,.168)
    for k in range(2):
        strip(p.skirt,C,(5.479-k*1.076,4.763+k*1.271,.37),(4.16-k*.81,11.119,.26),.867,.529)


def orchard(p):
    blouse(p,U,.989,U,'silkshade')
    belt(p,G,B,'welt',17.775,5.907)
    hem(p,U,5.09,13.939,6.374,6.642)
    sail(p.skirt,C,6.232,17.334,8.574,5.33,-.501,-3.331,top=-.103,z1=-2.619,thick=.598)
    sail(p.skirt,C,6.092,17.063,4.445,2.587,-1.679,-3.492,top=-1.133,z1=-2.86)
    sail(p.skirt,C,7.131,17.343,2.465,1.016,3.246,-3.216,top=2.038,z1=-2.736)
    for s,_ in SIDES:
        anklets(p,s)
        pant(p,s,'clog',3.47,3.983)
        hand(p,s,'skin',size=.902)
        loose(p,s)
        strip(p.body,K,(s*1.371,21.969,-2.568),(s*1.671,24.847,-1.591),.457,.276)
    a=p.trim
    bevel(a,C,0,20.744,-2.471,4.218,4.443,.442,.147,north='phoenix')
    a.box(C,0,22.797,-2.7,4.237,.464,.201)
    for s in (-1,1):
        a.box('oath',s*1.465,22.853,-2.773,.541,.716,.215)
        a.box('wheat',s*1.465,22.869,-2.897,.151,.313,.182)
    satchel(p,1,5.13,13.084,-1.316)
    p.pack.box(K,5.089,15.046,-1.303,2.317,1.024,1.67,rz=8)
    a=p.skirt.joint('sickle',2.559,16.43,-2.933)
    a.beam(G,(2.559,16.43,-2.933),(2.712,9.624,-3.71),.247)
    bevel(a,'wheat',2.714,9.489,-3.689,.474,.627,.518)
    cut(a,M,R(7.807,.759,.681,.152,2.733,-3.786),R(9.141,.369,.432,.082,2.716,-3.687))
    p.motion.append(('sickle',(4,7,8),.32))


def sprinter(p):
    blouse(p,C,1,U,'oath')
    belt(p,B,M,'wheat',18.527,5.729)
    for s,_ in SIDES:
        bare(p,s,s==1)
        gloves(p,s)
        hand_bone=p.rig.joints['hand_'+('right' if s==1 else 'left')]
        for j in range(2):
            hand_bone.box(W,s*SHOULDER,PALM+.379-.413*j,-1.22,1.69,.392,.43,rz=s*3)
        anklets(p,s)
        pant(p,s,B,2.978,5.48)
        # The red overgown opens all the way to the hip at the front.
        sail(p.skirt,C,4.371,17.713,2.463,1.257,s*5.727,-1.561,top=s*2.757,z1=-1.397,fall=s*.103)
        sail(p.skirt,C,4.833,17.818,2.276,1.699,s*4.427,-2.102,top=s*2.432,z1=-2.01)
        sail(p.skirt,U,5.839,17.668,1.384,.936,s*6.754,-1.996,top=s*2.133,z1=-2.121,fall=s*.312)
        strip(p.skirt,C,(s*5.924,4.032,1.771),(s*2.741,17.59,.811),2.371,2.461)
        strip(p.skirt,G,(s*4.798,5.167,2.058),(s*2.335,17.533,1.688),3.011,1.917)
    a=p.skirt
    sail(a,U,6.493,17.601,4.007,2.937,.138,-2.942,top=.281,z1=-2.612)
    sail(a,U,5.805,17.492,1.517,1.271,.547,-3.144,top=.638,z1=-2.713)
    tabard(p,C,-.657,3.937,3.064,9.479,-3.484,-2.821)
    strip(p.trim,'wheat',(2.721,17.365,-2.112),(-2.583,17.401,-2.231),.414,.967)
    p.trim.hoop(M,1.948,17.514,-2.972,.419,.257,.304,n=8)
    strip(a,C,(4.23,11.718,-2.41),(1.977,17.241,-2.787),.609,.498)
    for j in range(4):
        a.box(M,2.293+j*.337,16.563-j*.876,-3.019+j*.052,.41,.171,.131,rz=-21)
    for j in range(6):
        p.trim.box(M,1.318-j*.688,17.397,-2.916,.426,.336,.323,rz=-38)


def dress(p,i):
    swatch(p,'linen',U,['22333333333322','23333333333332','23333433333332','23333443333332',
                     '23333443333332','23333433333332','23333333333332','23333333333332',
                     '23333333333332','23333333333332','22333333233332','22233322233322'])
    swatch(p,'fold',B,['11221222322121','11222222322221','12222222322221','12222222322221',
                     '12222222322221','12222222322221','12222222322221','12222222322221',
                     '12222222322221','12222222322221','12222222322221','11121222222111'])
    {1:scholar,2:orchard,3:sprinter}[i](p)
