"""Working clothes, rank thread and the wear of a pupil's trade."""
from carving import ring as R, cut, bands, bevel, strip
from sect_art import C,F,M
from sect_anatomy import SHOULDER, HIP, PALM, swatch, hand
from sect_shoes import shoe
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
    strip(a,inside,(-.473,21.969,-2.17),(1.436*width,24.93,-1.926),.531,.311)
    strip(a,lapel,(-.214,21.926,-2.284),(1.76*width,24.86,-2.051),.774,.329)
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


def loose(p,s,ink=U):
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,ink,R(18.018,3.541,3.478,.613,x),R(19.381,3.323,3.609,.671,x),
          R(21.579,2.715,3.042,.643,x),R(23.556,2.569,2.953,.61,x-s*.361),
          R(24.333,1.977,2.318,.507,x-s*.978,0,-s*.181),north='linen')
    bevel(a,P,x,18.436,0,3.729,.766,3.69,.191,rz=s*4)
    bevel(a,ink,x,19.031,-.069,3.811,1.174,3.774,.187,rz=s*4,north='linen')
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
          R(hemline+1.327,width,4.713,.754,x),R(max(7.447,hemline+1.978),width+.26,4.871,.862,x,-.077),
          R(15.834,3.193,3.495,.63,x*.911),north='fold' if ink==B else None if ink==K else 'linen')
    bevel(a,ink,x,hemline+.321,0,width*.834,.583,3.891,.176,rz=-s*3)
    strip(a,ink,(x+width*.351*s,hemline+1.21,-1.888),(x+.622*s,14.156,-1.599),.811,.721)


def scholar(p):
    from sect_youth_field import paper_cuffs, paper_hem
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
        hand(p,s,'skin',size=.811)
        frill(p,s)
        paper_cuffs(p,s)
    # Wide, two-tone obi and the satchel of stoppered scroll tubes.
    paper_hem(p)
    p.trim.box(F,-.796,15.951,-2.952,1.293,2.32,.474,rz=-3)
    p.trim.box(B,-1.48,16.016,-3.078,.249,3.818,.332,rz=-2)
    strip(p.pack,G,(4.562,13.997,-2.425),(-.963,17.926,-2.693),.541,.326)
    a=p.pack
    bevel(a,G,4.697,11.826,-1.511,4.883,5.313,2.128,.109,rz=11)
    # Folded leather along the bottom and a sewn gusset under the tubes.
    bevel(a,K,5.239,9.262,-1.781,5.191,.517,2.531,.126,rz=11)
    bevel(a,'solewrap',7.101,11.777,-1.76,.636,5.288,2.031,.136,rz=11)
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
    a.hoop('sedge',3.176,13.437,-3.241,.531,.296,.27,n=8)
    a.box(M,3.181,13.473,-3.429,.359,.466,.198,rz=41)
    bevel(a,'laces',3.131,13.488,-3.567,.211,.254,.162,.218,rz=43)
    for k in range(2):
        strip(p.skirt,C,(5.479-k*1.076,4.763+k*1.271,.37),(4.16-k*.81,11.119,.26),.867,.529)


def orchard(p):
    from sect_youth_field import smock
    blouse(p,U,.989,U,'silkshade')
    belt(p,G,B,'welt',17.775,5.907)
    hem(p,U,5.538,13.632,6.374,6.642)
    sail(p.skirt,C,6.232,17.334,8.574,5.33,-.501,-3.331,top=-.103,z1=-2.619,thick=.598)
    sail(p.skirt,C,6.092,17.063,4.445,2.587,-1.679,-3.492,top=-1.133,z1=-2.86)
    sail(p.skirt,C,7.131,17.343,2.465,1.016,3.246,-3.216,top=2.038,z1=-2.736)
    for s,_ in SIDES:
        anklets(p,s)
        pant(p,s,'clog',3.206,3.883)
        hand(p,s,'skin',size=.902)
        smock(p,s)
        strip(p.body,K,(s*1.371,21.969,-2.568),(s*1.671,24.847,-1.591),.457,.276)
    a=p.trim
    bevel(a,C,0,20.744,-2.471,4.218,4.443,.442,.147,north='field_bird')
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
    from sect_youth_field import sprint
    blouse(p,C,.948,U,'oath')
    sprint(p)
    belt(p,B,M,'wheat',18.527,5.729)
    for s,_ in SIDES:
        bare(p,s,s==1)
        gloves(p,s)
        hand_bone=p.rig.joints['hand_'+('right' if s==1 else 'left')]
        strip(hand_bone,G,(s*(SHOULDER+.421),PALM-.883,-.194),
              (s*(SHOULDER+.423),PALM+.271,-.129),1.242,1.719)
        for j in range(3):
            y=PALM+.631-.494*j
            bevel(hand_bone,W,s*(SHOULDER+.099),y,-1.15,1.794,.466,.526,.23,rz=s*3)
        strip(hand_bone,G,(s*(SHOULDER-.948),PALM-.646,-1.031),
              (s*(SHOULDER-.96),PALM+.367,-.473),.601,.692)
        anklets(p,s)
        pant(p,s,B,3.878,5.48)
        # The red overgown opens all the way to the hip at the front.
        sail(p.skirt,C,5.064,17.713,2.463,1.257,s*5.727,-1.561,top=s*2.757,z1=-1.397,fall=s*.103)
        sail(p.skirt,C,5.177,17.818,2.276,1.699,s*4.427,-2.102,top=s*2.432,z1=-2.01)
        sail(p.skirt,U,5.839,17.668,1.384,.936,s*6.754,-1.996,top=s*2.133,z1=-2.121,fall=s*.312)
        strip(p.skirt,C,(s*5.924,4.914,1.771),(s*2.741,17.59,.811),2.371,2.461)
        strip(p.skirt,G,(s*4.798,5.167,2.058),(s*2.335,17.533,1.688),3.011,1.917)
    a=p.skirt
    sail(a,U,6.493,17.601,4.007,2.937,.138,-2.942,top=.281,z1=-2.612)
    sail(a,U,5.805,17.492,1.517,1.271,.547,-3.144,top=.638,z1=-2.713)
    tabard(p,C,-.657,3.937,3.064,9.479,-3.484,-2.821)
    strip(p.trim,'wheat',(2.721,17.365,-2.112),(-2.583,17.401,-2.231),.414,.967)
    p.trim.hoop(M,1.948,17.514,-2.972,.419,.257,.304,n=8)
    strip(a,C,(4.736,11.178,-2.717),(1.977,17.241,-2.787),.609,.498)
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
    {1:scholar,2:orchard,3:sprinter,4:beads,5:short_coat,6:frost,7:festival,
     8:kitchen,9:lone,10:reeds,11:archive}[i](p)


def bead(a,x,y,z,d):
    bands(a,'bead',R(y-d*.481,d*.578,d*.546,d*.147,x,z),R(y-d*.233,d*.913,d*.917,d*.23,x,z),
          R(y+d*.172,d,d,d*.274,x,z),R(y+d*.473,d*.58,d*.611,d*.141,x,z))
    a.box('solewrap',x+d*.091,y+d*.283,z-d*.443,d*.157,d*.149,d*.104)
    a.box('laces',x+d*.073,y+d*.271,z-d*.505,d*.087,d*.091,d*.062)


def pendant(p,tag,x,y,z,l=1,jade=False):
    a=p.skirt.joint(tag,x,y,z)
    ribbon='oath'
    a.beam(ribbon,(x,y,z),(x,y-1.409*l,z-.314),.326*l)
    bevel(a,M,x,y-.933*l,z-.231,.838*l,.642*l,.706*l)
    a.hoop('sedge' if jade else M,x,y-2.037*l,z-.481,.743*l,.323*l,.311*l,n=10)
    a.box('wheat',x,y-2.118*l,z-.465,.556*l,.558*l,.172*l,rz=34)
    strip(a,M,(x,y-3.94*l,z-.838),(x,y-2.521*l,z-.519),.228*l,.239*l)
    bevel(a,M,x,y-3.262*l,z-.732,.497*l,.526*l,.476*l)
    cut(a,ribbon,R(y-6.275*l,.936*l,.614*l,.105*l,x,z-1.244),
        R(y-3.826*l,.512*l,.537*l,.085*l,x,z-.789))
    strip(a,C,(x+.167*l,y-6.245*l,z-1.559),(x+.168*l,y-3.914*l,z-1.043),.182*l,.143*l)
    p.motion.append((tag,(3.729,7.146,6.386),l*.173))


def girdle(a,y=18.117,w=6.276):
    bevel(a,B,0,y,-.051,w,1.982,4.412,.183)
    bevel(a,K,0,y+.847,-.072,w+.092,.547,4.624,.196)
    bevel(a,C,0,y-.11,-.15,w+.464,.824,4.684,.189,rz=-2)
    strip(a,C,(w*.439,y-.164,-1.904),(-.62,y+.21,-2.53),.532,.637)
    strip(a,'oath',(-w*.441,y-.304,-2.015),(-.52,y+.287,-2.584),.719,.741)
    bevel(a,C,-.803,y-.033,-2.877,1.587,.977,.882,.197,rz=8)
    a.box('oath',-.697,y-.009,-3.242,.378,.951,.456,rz=8)


def ribbed(p,s,ink=F):
    x=s*HIP
    a=p.legs[s]
    bands(a,ink,R(4.402,4.379,3.987,.793,x),R(5.373,5.798,4.777,.816,x),
          R(6.69,6.124,4.898,.862,x),R(9.791,5.172,4.507,.665,x),R(15.363,3.423,3.884,.648,x*.913))
    bevel(a,ink,x,5.29,.026,5.807,.716,4.826,.171,rz=-s*4)
    for j in range(-2,3):
        strip(a,ink,(x+j*1.183,5.976,-2.23+j*j*.088),(x+j*.713,14.492,-1.881),
              1.081,.417,end=(.612,.334))
    a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
    for n in range(2):bevel(a,G,x,2.793+.939*n,.127,2.622+.259*n,.494,2.733+.227*n,.21,rz=s*(6-n*11))


def beads(p):
    # Slim waist under the broad training shoulder. One side is uncovered,
    # the other is wrapped in an unbroken length of silk.
    b=p.body
    bands(b,'skin',R(18.426,6.509,4.29,.994),R(22.112,7.594,4.561,1.104),
          R(24.294,8.149,4.617,1.063),R(25.326,6.836,4.28,1.153),
          R(26.206,3.281,2.627,.547),north='cheek')
    cut(b,'skin',R(22.191,2.642,1.051,.196,1.751,-2.095,-.03),R(24.71,3.312,1.384,.264,1.702,-1.824,.129),
        north='cheek')
    for j in range(2):
        bevel(b,'skin',1.817,20.847+j*.881,-2.016,1.794,1.047,.963,.183,rz=7,north='cheek')
    cut(b,U,R(18.632,6.081,4.693,.813,-.583,-.163),R(25.538,3.091,4.99,.791,-2.49,-.142),
        north='linen')
    cut(b,U,R(20.01,3.199,.358,.073,-1.957,-2.884),R(24.63,2.702,.392,.066,-2.338,-2.721),
        north='gilt_flight')
    strip(b,U,(3.203,19.554,-2.597),(-1.549,25.953,-2.261),1.138,.738)
    strip(b,U,(3.238,19.391,-2.671),(-.269,22.704,-2.786),.664,.429)
    strip(b,U,(3.297,19.133,1.949),(-1.567,25.883,1.971),1.869,.884)
    girdle(p.trim,18.668,7.176)
    for s,_ in SIDES:
        anklets(p,s)
        ribbed(p,s)
        hand(p,s,'skin',size=1.467 if s==1 else 1.233)
        palm=p.rig.joints['hand_right' if s==1 else 'hand_left']
        # Three clenched fingertips and a folded thumb, overlapping the
        # inner palm. The outside of the little finger angles inward.
        for j in range(3):
            x=s*(SHOULDER-.623+.704*j)
            cut(palm,'skin',R(PALM-1.198+.103*j,.584,.979,.177,x-.143*s,-.706),
                R(PALM-.195,.741,1.089,.183,x,-.887),north='cheek')
        strip(palm,'skin',(s*(SHOULDER-1.218),PALM-.619,-1.412),
              (s*(SHOULDER-1.019),PALM+.496,-.564),.778,.753)
    x=SHOULDER
    a=p.arms[1]
    bands(a,'skin',R(17.703,2.291,2.386,.491,x),R(19.514,2.967,2.981,.698,x),
          R(21.193,3.053,3.281,.667,x),R(22.67,2.635,3.116,.763,x),north='cheek')
    bands(a,'skin',R(21.497,2.787,3.337,.728,x),R(23.247,3.623,3.827,.911,x-.187),
          R(24.756,3.439,3.543,.819,x-.517),R(25.429,2.136,2.582,.586,x-1.158),north='cheek')
    a=p.fore[1]
    bands(a,'skin',R(14.517,2.363,2.467,.527,x,-.187),R(17.529,3.284,3.231,.856,x),
          R(18.836,2.446,2.528,.521,x),north='cheek')
    for x1,z1 in [(1.493,0),(.994,-.949),(.038,-1.422),(-1.073,-.98),
                  (-1.531,-.053),(-1.118,.992),(-.161,1.464),(1.137,1.037)]:
        bead(a,x+x1,15.141+x1*.151,z1-.219,1.069)
    from sect_youth_field import vow
    vow(p)
    bevel(p.fore[-1],G,-x,15.36,-.155,2.948,.966,2.981,.229)
    # Each prayer bead has four facets around the lower cut and one gleam.
    knots=[(2.918,26.286,.167),(2.493,26.078,-1.812),(1.849,25.17,-2.832),
                  (.877,23.899,-3.581),(-.184,22.532,-3.859),(-1.337,23.919,-3.603),
                  (-1.993,25.319,-2.732),(-2.437,26.372,-1.27),(-2.732,26.502,.584),
                  (-1.891,26.432,2.09),(-.384,25.784,2.714),(1.136,25.799,2.554),(2.467,26.191,1.894)]
    b.path(B,[*knots,knots[0]],.249)
    for x,y,z in knots:bead(b,x,y,z,1.841)
    # A silk cord ties the two crossing panels down over the waist.
    strip(p.trim,B,(3.381,18.671,-2.091),(.481,19.189,-3.104),.818,.662)
    strip(p.trim,C,(3.219,18.546,-2.339),(-.358,18.796,-3.176),.444,.521)
    strip(p.trim,'oath',(-.496,18.526,-3.122),(-3.319,18.264,-2.529),.738,.691)
    bevel(p.trim,C,-.728,18.639,-3.372,1.462,1.109,.733,.21,rz=4)
    sail(p.skirt,U,8.851,18.031,6.873,3.966,4.184,-3.213,top=1.891,z1=-2.424,fall=.119)
    sail(p.skirt,U,9.427,17.963,3.776,3.367,1.189,-3.374,top=1.512,z1=-2.464,fall=-.037)
    sail(p.skirt,U,6.422,18.071,1.659,1.267,7.889,-1.391,top=3.242,z1=-1.961,fall=.791)
    sail(p.skirt,U,10.031,18.055,1.631,.942,-6.427,-1.77,top=-3.21,z1=-1.742)
    strip(p.skirt,P,(6.338,9.739,-3.196),(1.716,17.716,-2.664),.29,.412)
    sail(p.skirt,C,7.733,18.64,1.398,1.193,-1.211,-3.706,top=-.681,z1=-3.126)
    sail(p.skirt,C,10.143,18.479,1.074,.876,-2.662,-3.518,top=-1.132,z1=-3.173)
    pendant(p,'tie',1.748,18.487,-2.951,1.297)


def short_coat(p):
    from sect_youth_courtyard import red_coat,runner_cuff,waster_trail
    red_coat(p)
    for s,key in SIDES:
        x=s*SHOULDER
        bare(p,s)
        runner_cuff(p,s)
        hand(p,s,G,size=.836 if s<0 else 1.012)
        if s<0:
            left=p.rig.joints['hand_left']
            # The palm is turned across the shoulder. Each exposed
            # knuckle folds over the tilted wooden grip, then curls in.
            for k in range(4):
                u,v,w=k*.387,k*.289,k*.059
                strip(left,'skin',(-5.214+u,13.736+v,.219+w),
                      (-5.329+u,14.036+v,-1.037+w),.481,.537)
                strip(left,'skin',(-5.329+u,14.036+v,-1.037+w),
                      (-4.809+u,13.436+v,-1.298+w),.498,.562,end=(.401,.429))
        anklets(p,s,G)
        pant(p,s,B,3.636,5.55)
        a=p.rig.joints['shin_'+key]
        bevel(a,M,s*HIP,2.867,.051,2.841,.523,2.882,.201,rz=-s*4,north='band')
    girdle(p.trim,17.81,5.529)
    satchel(p,1,3.931,15.741,-2.336,3.129)
    a=p.pack
    strip(a,K,(4.473,16.73,-2.718),(3.27,18.039,-2.331),.594,.442)
    strip(a,G,(5.351,14.571,-2.811),(5.061,17.387,-2.481),.31,.721)
    bevel(a,'wheat',3.949,16.83,-3.671,.818,.188,.236,.166,rz=8)
    a.hoop(M,4.218,15.799,-3.873,.343,.162,.154,n=8)
    strip(p.trim,G,(3.027,17.221,-2.191),(1.294,17.773,-2.719),.623,.496)
    bevel(p.trim,M,2.68,17.493,-2.833,.431,.826,.317,.212,rz=12)
    waster_trail(p)
    pendant(p,'tie',1.247,17.45,-2.746,1.01)


def gourd(p,tag,x,y,z):
    a=p.trim.joint(tag,x,y,z)
    a.beam(G,(x,y,z),(x,y-1.324,z-.205),.384)
    bevel(a,M,x,y-1.452,z-.226,1.078,.689,1.173,.246)
    bands(a,'wheat',R(y-4.13,1.696,1.671,.462,x,z-.381),R(y-3.636,2.491,2.491,.697,x,z-.383),
          R(y-2.379,2.552,2.573,.637,x,z-.401),R(y-1.779,1.571,1.588,.434,x,z-.267))
    bevel(a,'pearl',x,y-2.648,z-.388,2.631,.242,2.644,.26)
    p.motion.append((tag,(4.59,9.189,7.433),.06))


def frost(p):
    from sect_youth_courtyard import fleece,storm_cuff,cloak
    blouse(p,U,.902,U,B)
    girdle(p.trim,18.891,5.592)
    strip(p.body,B,(1.843,24.809,-2.043),(-.161,21.967,-2.477),.367,.279)
    strip(p.body,B,(-1.919,24.63,-2.189),(.017,21.899,-2.537),.331,.268)
    for s,_ in SIDES:
        hand(p,s,G,size=.971)
        anklets(p,s)
        pant(p,s,B,3.419,4.651)
        storm_cuff(p,s)
    fleece(p)
    cloak(p)
    sail(p.skirt,'solewrap',5.172,18.678,2.984,2.714,-2.51,-2.514,top=-1.861,z1=-2.418)
    sail(p.skirt,U,5.767,18.73,1.648,.949,4.981,-2.781,top=2.209,z1=-2.447,fall=.28)
    sail(p.skirt,U,4.259,18.74,1.92,1.479,6.34,-1.491,top=3.325,z1=-1.619,fall=.177)
    sail(p.skirt,C,12.387,19.017,1.042,.978,4.371,-3.186,top=.217,z1=-2.917)
    sail(p.skirt,C,9.971,18.944,.883,.71,-1.067,-3.124,top=-.584,z1=-3.113)
    sail(p.skirt,C,7.931,18.783,.974,.917,-2.214,-3.261,top=-.874,z1=-3.171)
    strip(p.trim,G,(-2.439,18.173,-2.977),(-2.697,23.043,-2.319),.344,.322)
    # The red tie continues between the two hanging panels under the
    # small bottle. A doubled collar lies against the chest.
    strip(p.trim,B,(-.237,22.314,-2.553),(1.37,24.679,-2.202),.359,.316)
    strip(p.trim,U,(1.974,19.411,-2.603),(-1.942,24.317,-2.571),1.151,.564)
    strip(p.trim,W,(2.271,19.719,-2.834),(-1.627,24.639,-2.838),.27,.269)
    strip(p.trim,K,(-2.083,25.012,-1.871),(-1.327,23.783,-2.527),.592,.441)
    bevel(p.trim,C,-.526,18.721,-2.986,1.644,1.131,.951,rz=-12)
    strip(p.trim,C,(2.403,18.765,-2.29),(-.527,18.83,-2.889),.702,.657)
    strip(p.trim,'oath',(-.484,18.627,-3.18),(-2.572,18.441,-2.61),.572,.677)
    sail(p.skirt,C,8.565,18.676,.977,.865,-1.932,-3.436,top=-.562,z1=-3.058,
         thick=.363,fall=-.023)
    sail(p.skirt,'oath',10.331,18.625,.387,.36,-.674,-3.371,top=-.269,z1=-3.133,
         thick=.357,fall=.084)
    gourd(p,'lantern',-2.536,19.126,-3.159)
    a=p.trim.joint('dried_herb',-2.631,15.383,-3.489)
    for j in range(6):
        x=-2.631
        y=15.172-.416*j
        strip(a,'sedge',(x+(-1)**j*(.72-.057*j),y-1.777,-3.319),(x,y,-3.389),.382,.317)
    p.motion.append((a.name,(6,4,8),.253))


def festival(p):
    from sect_youth_courtyard import kimono,skirts
    blouse(p,U,.911,U,C)
    girdle(p.trim,18.438,5.497)
    hem(p,C,.917,12.873,7.711,5.694,lining='oath')
    for s,suffix in SIDES:
        anklets(p,s)
        pant(p,s,C,2.112,3.781)
        hand(p,s,'skin',size=.861)
        kimono(p,s,suffix)
    skirts(p)
    pendant(p,'lantern',-1.401,14.164,-4.773,1.294,True)


def kitchen(p):
    from sect_youth_courtyard import folded_linen,bowl_hand,gathering
    blouse(p,U,.937,U,G)
    belt(p,G,B,'welt',18.187,5.471)
    hem(p,C,4.618,12.018,6.139,6.272,lining='oath')
    for s,_ in SIDES:
        anklets(p,s,G)
        hand(p,s,G,size=1.029)
        folded_linen(p,s)
        x=SHOULDER*s
        bevel(p.fore[s],G,x,14.91,-.071,1.979,1.891,2.167,.226,rz=4*s)
        bevel(p.fore[s],K,x,15.433,-.088,2.272,.422,2.388,.213)
        strip(p.body,'solewrap',(s*1.39,22.77,-2.393),(s*2.016,24.784,-1.698),.519,.346)
        bevel(p.trim,'welt',s*1.301,23.136,-2.388,.407,.484,.213,.211)
        sail(p.skirt,C,4.931,17.56,1.939,1.091,5.377*s,-2.107,top=2.482*s,z1=-1.462,fall=-s*.108)
        sail(p.skirt,'oath',4.549,17.798,1.174,.634,4.489*s,-2.526,top=2.473*s,z1=-1.676)
        strip(p.skirt,C,(s*4.427,5.077,1.898),(s*2.044,17.761,1.751),2.944,1.771)
    gathering(p)
    bowl_hand(p)
    sail(p.body,U,18.871,23.149,5.316,3.134,0,-2.556,z1=-2.412)
    p.trim.box(W,0,23.086,-2.642,3.768,.198,.216)
    a=p.skirt
    sail(a,U,6.687,17.613,8.067,4.62,-.301,-3.746,top=-.071,z1=-2.637,thick=.367)
    sail(a,U,8.109,14.533,5.789,4.81,-.667,-4.214,top=-.582,z1=-3.517,
         thick=.327,face='gilt_flight')
    a.box('welt',-.401,7.783,-4.091,7.429,.123,.238)
    a.box('silkshade',-.386,7.466,-4.162,7.612,.095,.147)
    for s in (-1,1):
        x=-.274+s*3.421
        strip(a,'welt',(x,7.618,-4.079),(s*1.949,17.511,-2.797),.133,.127)
        a.box('welt',x-s*.427,8.043,-4.088,.843,.179,.124)
        a.box('welt',x-s*.769,8.234,-4.109,.184,.564,.124)
    # One leather pocket and a canvas pocket for roots and a stoppered jar.
    a=p.pack
    strip(a,G,(4.912,11.957,-2.536),(2.296,18.133,-2.194),.761,.547)
    for q in (0,1):
        x,y,z=5.109-q*2.378,12.046+q*.074,-1.626-q*1.161
        ink=U if q else 'solewrap'
        bevel(a,ink,x,y,z,2.573,4.837,2.19,.121,rz=7)
        bevel(a,K if not q else 'laces',x-.141,y+1.748,z,2.777,.931,2.383,.127,rz=7)
        a.box('welt',x+.843,y+.171,z-1.148,.181,4.118,.201,rz=7)
        a.box('welt',x-.76,y+.063,z-1.143,.13,4.167,.176,rz=7)
        a.box('welt',x,y-1.223,z-1.216,2.149,.186,.155,rz=7)
    for k,(x,y,z,lean) in enumerate([(5.372,15.487,-1.593,-29),(4.957,15.811,-1.38,-4),
                                        (4.486,15.348,-1.652,22),(4.262,15.035,-2.128,51)]):
        bevel(a,'sedge',x,y,z,.783,2.362,.736,.191,rz=lean)
    # The canvas turns over the rim and leaves the jar's lid exposed.
    bevel(a,W,2.523,15.083,-2.789,.996,2.362,1.176,.236,rz=-4)
    strip(a,'silkshade',(1.806,10.079,-4.021),(1.373,13.992,-4.138),.284,.319)
    strip(a,'silkshade',(3.583,10.234,-4.164),(3.311,13.836,-4.193),.207,.321)
    bevel(a,G,2.491,13.879,-3.969,2.671,.793,.487,.107,rz=7)
    bevel(a,'solewrap',2.443,13.797,-4.219,2.724,.411,.236,.092,rz=7)
    bevel(a,'wheat',2.588,16.439,-2.717,.887,.698,1.011,.284,rz=-4)
    bevel(a,G,2.984,13.498,-4.146,.953,.81,.314,.135,rz=7)
    bevel(a,M,2.984,13.548,-4.353,.389,.434,.144,.214)


def lone(p):
    blouse(p,U,.944,U,B)
    belt(p,G,B,'wheat',18.169,5.692)
    # The near trouser leg is gathered higher than its mate. Only the
    # left calf is wrapped in undyed linen below the hem.
    for s,suffix in SIDES:
        anklets(p,s,W if s==-1 else G)
        pant(p,s,B,6.87 if s<0 else 6.317,4.077)
        x=s*HIP
        b=p.rig.joints['shin_'+suffix]
        for j in range(4):
            y=2.477+j*1.143
            w=2.483+.114*j
            bevel(b,'silkshade' if s<0 else 'solewrap',x,y,-.019,w,.429,w+.211,.192,
                  rz=s*(9 if j in (1,3) else -5))
        hand(p,s,G,size=1.031)
    loose(p,1)
    bare(p,-1)
    x=SHOULDER
    a=p.arms[1]
    bevel(a,'solewrap',x,22.666,.013,2.964,.511,3.141,.202,rz=-6)
    bevel(a,U,x,20.478,-.024,3.348,1.497,3.382,.234,rz=7,north='linen')
    a=p.fore[1]
    bands(a,G,R(14.302,2.177,2.238,.417,x,-.181),R(16.703,2.484,2.586,.476,x))
    for n in range(3):
        bevel(a,K,x,14.743+n*1.24,-.128,2.579+.077*n,.457,2.647+.11*n,.194,rz=-3+n*3)
        if n:bevel(a,'wheat',x,15.006+n*1.237,-.143,2.547+n*.093,.303,2.712+n*.13,.197)
    strip(p.body,G,(2.216,17.724,-2.414),(-1.957,24.071,-2.209),1.166,.427)
    a=p.skirt
    sail(a,U,12.817,17.933,3.082,1.637,-1.624,-2.543,top=-.718,z1=-2.127,fall=.076)
    sail(a,C,11.232,17.823,1.031,.745,.753,-2.992,top=.512,z1=-2.676,fall=-.22)
    sail(a,'oath',10.223,17.931,.814,.607,-.158,-2.819,top=.101,z1=-2.713)
    a.hoop(M,.862,18.451,-2.674,.487,.226,.233,n=8)
    strip(a,M,(.769,12.038,-3.247),(.941,18.211,-2.832),.141,.177)
    strip(a,'solewrap',(4.243,12.671,-1.931),(2.108,17.911,-2.414),1.011,.696)
    bevel(a,'solewrap',3.466,14.829,-2.723,1.751,2.596,.973,.181,rz=23)
    a.box('welt',3.318,15.354,-3.172,1.825,.663,.323,rz=23)
    a.box(M,3.312,15.367,-3.419,.396,.382,.177)
    from sect_youth_river import banner
    banner(p)


def parasol(p):
    from math import pi,cos,sin,sqrt
    from sect_anatomy import angles,transpose
    from folk_motion import matrix,product
    # A pitched paper cone. Every rib starts at the wooden boss and
    # follows one seam. The opening and the crown are both modeled.
    x,y,z=1.96,32.261,12.837
    a=p.pack.joint('parasol',x,y,z)
    face=(40,-3,-16)
    rot=matrix(face)
    def axis(v):
        return tuple(sum(q*r for q,r in zip(row,v)) for row in rot)
    def at(u,d,w):
        dx,dy,dz=axis((u,d,w))
        return x+dx,y+dy,z+dz
    n=24
    slope=.218
    unit=1/sqrt(1+slope*slope)
    radius=8.486
    origin=x,y,z
    for j in range(n):
        t=j*2*pi/n
        c,s=cos(t),sin(t)
        basis=transpose(((-s,0,c),(c*unit,-slope*unit,s*unit),(c*slope*unit,unit,s*slope*unit)))
        pitch,yaw,roll=angles(product(rot,basis))
        cut(a,'wheat' if j%4 else 'willow',R(y+.224,.218,.167,.037,x,z),
            R(y+radius/unit,2.251,.223,.048,x,z),rx=pitch,ry=yaw,rz=roll,pivot=origin)
        phi=t+pi/n
        rim=at(radius*cos(phi),-radius*slope,radius*sin(phi))
        a.beam('solewrap',at(0,-.213,0),rim,.167,.211)
        prev=at(radius*cos(phi-2*pi/n),-radius*slope,radius*sin(phi-2*pi/n))
        a.beam('pearl',prev,rim,.631,.49,lap=.131)
        strip(a,'willow',at(6.344*cos(phi),-6.344*slope-.16,6.344*sin(phi)),rim,.217,.223)
        bevel(a,'solewrap',*rim,.247,.678,.257,rz=13)
        for ring in (2.833,5.863,7.414):
            level=-slope*ring-.169
            a.beam('solewrap',at(ring*cos(t-pi/n),level,ring*sin(t-pi/n)),
                   at(ring*cos(phi),level,ring*sin(phi)),.141,.146)
    bevel(a,'solewrap',x,y,z,1.769,1.677,1.732,.228)
    for j in range(2):
        bevel(a,'willow',*at(0,-.639+.139*j,0),2.382-.218*j,.247,2.48-.221*j,.085,
              rx=face[0],ry=face[1],rz=face[2])
    cord=at(0,-.554,0)
    strip(a,G,(3.106,15.821,2.037),cord,.591,.591)
    # The brass weight and forked cord fall from a lower rib, well
    # clear of the pole and the knot during a cast.
    x1,y1,z1=at(3.248,-radius*slope,7.84)
    tag=a.joint('dry_tie',x1,y1,z1)
    tag.box('solewrap',x1,y1-1.689,z1,.157,3.371,.185)
    bevel(tag,M,x1,y1-3.517,z1,.521,.481,.516)
    tag.hoop(G,x1,y1-2.519,z1,.371,.201,.211,n=8)
    x2,y2,z2=at(2.091,-radius*slope,8.219)
    strip(a,'solewrap',(x1,y1-.071,z1),(x2,y2,z2),.194,.167)
    strip(tag,'solewrap',(x1,y1-.467,z1),(x1+.916,y1-2.439,z1-.341),.153,.151)
    bevel(tag,M,x1+.896,y1-2.574,z1-.314,.397,.435,.457)
    bevel(tag,K,x1+.956,y1-3.717,z1-.351,.51,1.923,.417,rz=-7)
    bevel(tag,C,x1,y1-4.63,z1,.584,1.826,.379)
    p.motion.extend((('parasol',(1.914,2.917,1.201),.27),('dry_tie',(6,3,9),.38)))


def reeds(p):
    blouse(p,C,.962,C,'wheat')
    belt(p,G,M,'wheat',18.607,5.766)
    for s,suffix in SIDES:
        bare(p,s)
        hand(p,s,'skin',size=1.037)
        x=s*SHOULDER
        for j in range(2):
            bevel(p.fore[s],G,x,14.897+j*.636,-.201,2.423,.594,2.489,.22,rz=s*4)
        anklets(p,s)
        ribbed(p,s,U)
        sail(p.skirt,C,10.377,18.414,1.122,1.236,s*4.628,-2.074,top=s*2.392,z1=-2.174,fall=-s*.197)
    from sect_youth_river import creel
    creel(p)
    a=p.skirt
    strip(a,'oath',(3.841,10.361,-2.975),(1.919,17.692,-2.617),.826,.533)
    a.hoop(M,.849,17.79,-2.916,.426,.237,.226,n=8)
    strip(a,M,(1.121,13.078,-3.356),(.904,17.614,-2.982),.192,.186)
    strip(p.trim,G,(-4.496,15.476,-1.984),(-2.39,18.241,-2.542),.38,.364)
    gourd(p,'lantern',-4.789,15.768,-2.033)
    # The willow creel has a dark lid and two buckled shoulder loops.
    a=p.pack
    x,y,z=5.633,12.989,1.271
    cut(a,'willow',R(y-2.274,4.12,3.278,.682,x,z),R(y+2.471,4.277,3.842,.863,x,z))
    for s in (-1,1):
        a.beam(G,(x+s*1.391,y+1.962,z+.43),(s*1.279,18.549,.926),.587)
        a.beam('welt',(x+s*1.119,y-2.173,z-1.671),(x+s*1.211,y+1.87,z-1.95),.167)
    for j in range(5):
        bevel(a,'welt',x,y-1.972+j*.841,z,4.26+.06*j,.365,3.491+j*.141,.196)
    bevel(a,'solewrap',x,y+1.898,z,4.66,.716,4.027,.206)
    bevel(a,'wheat',x,y+2.289,z,4.715,.42,4.062,.207)
    parasol(p)


def archive(p):
    from sect_youth_river import desk_cuff, book_skirt
    blouse(p,U,.894,C,U)
    belt(p,G,C,B,18.871,5.591)
    hem(p,C,2.877,13.689,7.256,5.611,lining='oath')
    for s,suffix in SIDES:
        anklets(p,s,G)
        hand(p,s,'skin',size=.857)
        frill(p,s,'rice','solewrap')
        x=SHOULDER*s
        a=p.fore[s]
        # Red lining underneath a turned cuff, weighted into two points.
        desk_cuff(p,s)
        a=a.joint('silk_'+suffix,x,16.331,-.172)
        point=10.507 if s<0 else 11.891
        cut(a,U,R(point,1.911,2.376,.476,x-s*.71,-.971,.402*s),
            R(16.593,3.764,3.196,.637,x,-.158),north='linen')
        sail(a,C,point-.317,16.621,.724,.519,x-s*1.093,-2.014,top=x-s*1.533,z1=-1.693,
             thick=.831,fall=-s*.311)
        sail(a,U,point+.108,16.697,1.177,1.33,x-s*.492,-2.406,top=x+s*1.013,z1=-1.317,fall=s*.218)
        strip(a,U,(x-s*1.291,point+.37,-1.224),(x-s*.516,16.251,-.891),.918,1.637)
        a=p.skirt
        sail(a,C,3.461,17.762,2.121,1.243,5.807*s,-2.133,top=s*2.323,z1=-2.096,fall=.171*s)
        sail(a,U,5.137,17.398,2.682,1.226,7.174*s,-2.011,top=s*2.516,z1=-2.197,fall=-s*.376)
        sail(a,U,5.984,17.377,2.497,1.219,6.241*s,-2.538,top=s*2.18,z1=-2.192,fall=-s*.217)
        a.box('superfine',6.826*s,6.074,-2.696,2.876,.209,.134,rz=-s*21)
        for k in range(2):
            a.box('welt',(6.031+k*.792)*s,6.799-k*.247,-2.747,.86,.116,.139,rz=-s*21)
    a=p.skirt
    sail(a,U,4.054,17.564,3.767,2.786,.349,-4.093,top=.431,z1=-2.572,thick=.419)
    strip(p.body,'solewrap',(3.766,13.044,-2.321),(-2.124,24.796,-2.137),.491,.423)
    a=p.pack
    strip(a,G,(6.823,14.158,.571),(3.73,24.633,1.106),.763,.691)
    bevel(a,G,5.949,14.317,-.023,4.758,4.536,2.796,.119,rz=17)
    a.box('solewrap',5.741,14.897,-1.516,4.791,2.913,.35,rz=17)
    a.box(W,6.013,14.718,-1.849,1.689,3.228,.417,rz=17)
    a.box('welt',5.707,14.957,-2.11,2.038,.199,.243,rz=17)
    a.box('welt',6.119,14.679,-2.148,.141,2.496,.154,rz=17)
    a.box(K,5.608,15.713,-1.586,5.121,.693,.971,rz=17)
    a.box(M,4.214,15.264,-2.067,.918,.739,.346,rz=17)
    sail(p.cape,'oath',8.469,25.738,1.014,.731,7.146,2.62,top=2.676,z1=2.169,fall=-.32)
    sail(p.cape,C,13.317,26.67,1.231,.938,6.68,2.638,top=2.812,z1=2.427,fall=-.198)
    a=p.trim.joint('book_knot',3.396,16.357,-2.716)
    a.beam('wheat',(3.39,16.41,-2.719),(4.163,10.797,-3.549),.297)
    for dx,dy in ((.62,0),(-.62,0),(0,.62),(0,-.62)):
        bevel(a,U,3.796+dx,13.526+dy,-3.311,.802,.811,.563,.206,rz=45)
    a.box(C,3.834,13.467,-3.674,.833,.831,.406,rz=45)
    bevel(a,M,3.797,13.521,-3.849,.388,.427,.312)
    cut(a,M,R(7.534,1.109,.882,.166,4.683,-3.997),R(10.983,.664,.691,.133,4.121,-3.533))
    p.motion.append((a.name,(3.31,6.611,8.327),.14))
    book_skirt(p)
