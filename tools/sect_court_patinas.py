"""A tied topknot and turned scales for the instructor. The feet of
the two brooms and the rim of the rush hat are staged on real marks."""
from math import pi, sin, cos, radians
from carving import ring as R, cut, bands, strip, bevel
from folk_motion import product, matrix
from rig_art import SIDES
from sect_anatomy import HIP, PALM, SHOULDER, HINGE, yarn
from sect_court_stitch import C, M, LINEN, DARK, SHADE
from sect_court_heirlooms import lock


def captain(p):
    """Slicked temples, exposed widow's peak and folded knot. Part
    the hair above the scar so the travelling line stays visible."""
    from sect_court_heads import silk_stream
    from sect_court_heirlooms import embroidery
    embroidery(p,True)
    yarn(p,{'locks':'1a1117 281921 392329 503336 704649',
            'strand':'2c1a21 38232b 4d3237 674041 804b46',
            'raven_trim':'130f15 21151b 2b1c23 422831 513138'})
    def comb(ink,*points):
        lock(p.hair,ink,*points,pattern='curls')
    h=p.head
    bands(h,'locks',R(25.633,4.996,2.728,.616,0,1.873),
          R(27.888,7.878,4.824,1.141,0,1.299),
          R(30.93,8.566,5.471,1.237,0,1.124),south='curls')
    bands(h,'locks',R(30.667,7.291,6.237,1.314),
          R(31.924,8.383,6.951,1.629,.112,.151),
          R(33.186,6.983,5.623,1.433,.397,.469),
          R(33.953,4.115,4.279,.929,.868,.983),north='curls')
    for s in (-1,1):
        comb('locks',(2.263*s,33.165,.686,2.466,3.739),
             (3.526*s,31.886,-.819,1.897,4.081),
             (3.793*s,29.897,-1.033,1.651,3.879),
             (3.594*s,28.679,-1.391,1.406,2.767))
        comb('raven_trim',(2.886*s,31.581,-1.779,1.824,3.422),
             (3.257*s,30.144,-2.176,1.538,2.468),
             (3.574*s,28.072,-2.161,.996,1.566),
             (3.393*s,26.582,-2.186,.958,1.314))
        comb('locks',(1.344*s,33.521,-.612,2.373,3.751),
             (2.136*s,32.233,-2.136,1.894,3.057),
             (2.633*s,31.451,-2.592,1.468,1.789),
             (3.391*s,30.741,-2.489,1.073,1.337))
    for j in range(5):
        x=(j-2)*1.418
        comb('raven_trim' if j%2==1 else 'locks',
             (.639+.678*x,33.576,1.177,2.537,2.418),
             (x,31.138,3.013,2.47,2.567),
             (x*1.066,28.481,3.417,2.197,2.328),
             (x*.943+.211,26.047,3.831,1.984,1.982),
             (x+1.353,24.859+.264*abs(j-2),4.187,1.107,1.377))
    comb('locks',(.716,33.912,.107,2.771,3.791),
         (.239,32.561,-2.153,2.051,3.167),
         (.058,31.308,-3.027,1.446,1.673),
         (-.364,30.503,-3.311,.889,1.197),
         (-.723,30.227,-3.387,.281,.449))
    bands(h,'raven_trim',R(32.017,4.577,3.493,.783,1.121,2.516),
          R(34.398,3.744,3.212,.679,1.543,2.432),
          R(35.993,4.217,3.729,.899,1.737,2.652),north='curls')
    # Rolled loop, tight centre and two loose tails above the collar.
    bands(h,'locks',R(34.926,3.226,3.317,.718,1.513,2.267),
          R(35.927,3.756,3.219,.791,1.739,2.167),
          R(36.798,2.874,2.678,.664,2.064,2.197),north='curls',south='curls')
    comb('strand',(2.674,36.411,2.294,1.319,1.978),
         (3.113,35.929,2.12,1.484,2.876),
         (3.777,35.279,2.188,1.527,2.261),
         (3.644,34.458,2.391,.899,1.408))
    comb('locks',(1.469,36.666,1.99,1.917,2.162),
         (.876,36.251,1.897,2.413,3.009),
         (.849,35.051,1.612,2.126,2.445))
    hinge=(1.643,34.379,2.023)
    for ink,y,w,hgt in ((SHADE,33.913,4.28,.692),(C,34.351,4.435,.637),(SHADE,34.769,4.273,.364)):
        bevel(p.hair,ink,1.61,y,2.113,w,hgt,4.229,rz=-8,pivot=hinge)
    bevel(h,C,3.662,34.041,1.208,1.258,1.083,1.713,rz=14)
    silk_stream(p,h,'knot_tail',[(3.679,34.029,1.251),(4.717,33.176,1.449),
                (5.358,32.526,1.712),(6.367,32.576,1.928)],C,.541,.453,(3.18,5.02,3.8))
    silk_stream(p,h,'knot_tip',[(3.692,33.883,1.833),(4.427,32.121,2.048),
                (5.132,31.398,2.187)],SHADE,.491,.452,(5.118,3.225,5.836))


def beard(p):
    """Follow the angles of the jaw. Keep the mouth open between
    the heavy moustache and the centre of the split chin."""
    a=p.face
    for s,_ in SIDES:
        bands(a,'raven_trim',R(25.944,.814,1.044,.184,s*3.156,-2.34),
              R(27.192,.861,1.316,.193,s*3.462,-2.437),
              R(29.345,1.064,1.653,.266,s*3.527,-2.439))
        strip(a,'locks',(s*3.518,26.385,-2.531),(s*2.454,26.056,-2.829),
              .861,1.022,end=(.672,1.293))
        strip(a,'raven_trim',(s*2.576,26.048,-2.974),(s*1.384,26.022,-3.456),
              .648,1.123,end=(.674,.961))
        strip(a,'raven_trim',(s*1.611,26.038,-3.432),(s*1.374,27.253,-3.707),
              .742,.854,end=(.714,.697))
        strip(a,'locks',(s*1.483,27.208,-3.763),(s*.807,27.594,-3.641),
              .427,.625,end=(.518,.675))
        strip(a,'locks',(s*.886,27.541,-3.649),(.084*s,27.617,-3.589),
              .61,.706,end=(.433,.534))
        bands(a,'locks',R(25.351,1.261,1.102,.244,s*.844,-3.252),
              R(25.961,1.594,1.308,.261,s*.85,-3.349),
              R(26.307,1.129,1.217,.214,s*1.053,-3.398))
    bands(a,'raven_trim',R(25.072,1.586,1.172,.307,0,-3.451),
          R(25.877,1.694,1.362,.293,0,-3.571),R(26.621,.814,.994,.241,0,-3.643))
    # Crossed scar under the right eye and the tension between the brows.
    strip(a,'lip',(1.493,27.979,-3.444),(2.584,26.741,-3.344),
          .194,.117,end=(.117,.087))
    strip(a,'blush',(1.396,28.114,-3.488),(2.452,26.664,-3.487),
          .148,.086,end=(.111,.115))
    a.box('lip',1.853,27.648,-3.526,.62,.113,.107,rz=19)
    a.box('blush',.082,30.108,-3.294,.168,.873,.163,rz=17)
    a.box('blush',-.101,30.126,-3.288,.14,.713,.129,rz=-14)


def plates(p,s):
    """Two lamellar scales over a rolled sleeve, with the turned
    metal edging cut directly into the sloping shoulder."""
    a=p.body
    x=s*4.821
    for j,(ink,y,w,d) in enumerate(((SHADE,24.612,3.982,5.481),
                                     (DARK,23.806,4.683,6.192),
                                     ('felt',22.655,4.876,6.241))):
        cx=x+s*.347*j
        def rim(h,trim,tx):
            return R(y+h,w+trim,d+trim,.771,cx+s*tx,-.667,-s*.413)
        bands(a,('brogue',M if j==1 else 'shadowgold',ink),
              rim(-.874,.012,.098),rim(-.574,.112,.084),
              rim(-.286,.11,.066),rim(.497,-.354,-.113))
        if j==1:
            for n in range(3):
                q=x+s*(n*.731-.672)
                a.box(M,q,24.179-.307*n,-3.889,.437,.427,.363,rz=-17*s)
    # The gold inset turns over the lower rim, then up over the
    # leather shell in the same direction as the sleeve underneath.
    path=((3.211*s,24.219,-3.498),(3.791*s,23.336,-3.824),
          (5.418*s,22.823,-3.931),(5.982*s,23.268,-3.891),
          (6.928*s,23.018,-3.727))
    for a1,a2 in zip(path,path[1:]):
        strip(a,M,a1,a2,.401,.488)
    bevel(a,'leather',4.112*s,24.371,-2.082,.73,1.774,2.621,rz=-s*21)
    bevel(a,M,4.067*s,24.812,-2.392,.754,.381,2.081,rz=-s*21)
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,C,R(19.239,4.514,5.179,.888,x,.124),
          R(20.126,4.98,5.396,.963,x,-.067),
          R(21.471,4.746,5.024,.866,x,.146),
          R(24.327,3.118,4.237,.733,x,.147))
    bands(a,SHADE,R(19.108,4.861,5.449,1.128,x,.172),
          R(19.928,5.076,5.694,1.126,x,.15),R(20.634,4.981,5.51,.946,x,.148))
    # The uppermost scale is tied over the sleeve. It follows the
    # arm, keeping the turn of its gold border above the bare elbow
    # in both the folded rest and a lifted grip.
    bands(a,('shadowgold',DARK),R(20.744,4.34,1.68,.358,x+.454*s,-2.091,-.221*s),
          R(21.137,4.362,1.71,.367,x+.412*s,-2.113,-.247*s),
          R(23.741,3.763,1.488,.301,x+.264*s,-1.796,-.241*s))
    strip(a,M,(x-1.213*s,21.517,-2.836),(x-.346*s,21.297,-2.922),.296,.408)
    strip(a,M,(x-.346*s,21.297,-2.922),(x+.248*s,21.862,-2.884),.27,.419)
    strip(a,M,(x+.248*s,21.862,-2.884),(x+1.756*s,21.476,-2.789),.29,.396)
    for j in range(3):
        bevel(a,'shadowgold',x+s*(.154+j*.711),22.614-.179*j,-2.893,.378,.42,.287,.189)
    cut(a,'skin',R(17.448,3.556,3.718,.814,x,.114),
        R(20.536,4.118,4.183,.823,x,-.032))
    a=p.fore[s]
    bands(a,'skin',R(14.791,2.522,2.712,.489,x,-.179),
          R(17.001,3.717,3.758,.817,x,.074),R(18.164,3.774,3.782,.839,x,.027),
          R(19.311,3.126,3.334,.733,x,-.039))
    bands(a,DARK,R(13.857,2.99,3.137,.61,x,-.136),R(15.007,3.313,3.387,.707,x,-.057),
          R(16.233,3.836,3.811,.779,x,.059))
    for k,d in enumerate((3.397,3.961)):
        bevel(a,M,x,14.044+1.914*k,-.03,d,.617,d+.096,corner=.241)
        bevel(a,'brogue',x,14.382+1.884*k,-.037,d+.071,.188,d+.193)
    a=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bands(a,'felt',R(PALM-1.441,1.926,2.19,.369,x,-.292),
          R(PALM-.336,2.576,2.648,.646,x,-.287),R(PALM+.897,2.468,2.666,.667,x,-.179))
    for n in range(4):
        bevel(a,DARK,x-.093*s,PALM+.496-.454*n,-1.364,2.051,.432,.544,rz=-s*6)
    strip(a,DARK,(x-.713*s,PALM+.677,-.176),(x-.961*s,PALM+.076,-1.379),
          .769,.869,end=(.741,.787))


def belt(p,s):
    """A single overlapping fauld at each hip. The thigh below it
    carries the longer split lower panel, with no independent bars."""
    a=p.skirt
    x=s*4.122
    cut(a,C,R(10.918,5.168,5.827,.771,x,-.029,-s*.178),
        R(18.614,2.828,4.963,.534,x*.57,.013),north='sidefold')
    def edge(h,w,dep,q,z):
        return R(h,w,dep,.629,q*s,z,-s*.294)
    bands(a,('leather',M,DARK),
          edge(13.573,5.231,6.803,4.367,-.151),
          edge(13.848,5.292,6.949,4.299,-.158),
          edge(14.224,5.317,6.976,4.238,-.163),
          edge(17.927,3.142,5.816,2.513,-.128))
    strip(a,'shadowgold',(s*2.813,14.741,-3.606),(s*2.576,15.612,-3.427),.457,.426)
    strip(a,M,(s*2.457,15.573,-3.538),(s*1.716,15.687,-3.446),.36,.456)
    strip(a,M,(s*1.748,15.466,-3.421),(s*1.736,16.828,-3.13),.394,.42)
    a.box(M,s*2.637,16.857,-3.144,1.243,1.674,.63,rz=-s*6)
    a.box('leather',s*2.634,16.857,-3.509,.648,1.166,.356,rz=-s*6)
    bands(a,C,R(9.532,3.514,1.143,.194,4.568*s,-3.211,-s*.177),
          R(10.354,3.593,1.123,.194,4.437*s,-3.186,-s*.179),
          R(15.811,3.187,1.233,.178,2.861*s,-2.677),north='sidefold')
    a=p.legs[s]
    # The curved dark guard carries a gold binding at the front and
    # back. Edge rings share vertices with the large panel above them.
    def rim(y,w,d,x,z):
        return R(y,w,d,.619,x*s,z,-s*.142)
    bands(a,('brogue','shadowgold',M,DARK),
          rim(5.623,4.915,7.092,3.416,-.282),
          rim(5.882,4.922,7.219,3.37,-.299),
          rim(6.174,4.932,7.224,3.33,-.311),
          rim(6.369,4.927,7.238,3.283,-.317),
          rim(10.736,3.888,6.482,2.984,-.201))
    for n in range(3):
        a.box(M,s*(4.939-.843*n),6.294+.429*n,-3.981,.901,.382,.273,rz=-s*7)
        a.box('shadowgold',s*(4.576-.84*n),6.412+.428*n,-3.926,.337,.91,.347)
    # Ankle gaiter and a single turned gold welt above each boot.
    a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
    bevel(a,'brogue',s*HIP,2.911,.041,3.374,.911,3.232)
    bevel(a,M,s*HIP,2.477,.016,3.459,.437,3.318)
    bevel(a,'leather',s*HIP,3.676,.012,3.268,1.014,3.126)


def tabard(p):
    a=p.skirt
    cut(a,SHADE,R(5.644,5.445,1.491,.326,.496,-4.167,.079),
        R(17.628,3.729,1.183,.254,.218,-3.277),north='sidefold')
    cut(a,M,R(7.319,5.087,.943,.144,-.646,-4.481,-.096),
        R(17.561,4.177,.711,.114,-.41,-3.486))
    cut(a,C,R(7.927,4.403,.574,.081,-.671,-4.884,-.094),
        R(17.477,3.572,.677,.119,-.421,-3.764))
    cut(a,C,R(11.081,4.128,.443,.087,-.471,-4.667,-.061),
        R(16.976,3.669,.452,.092,-.437,-4.036),north='bird')
    # Stepped square framing, staggered above the central lower fold.
    for s in (-1,1):
        rail=[(-.511+s*2.012,12.149,-4.944),(-.574+s*2.171,10.537,-5.013),
              (-.576+s*1.456,10.416,-5.148),(-.583+s*1.461,9.616,-5.219),
              (-.598+s*.697,9.606,-5.169)]
        for u,v in zip(rail,rail[1:]):
            strip(a,M,u,v,.419,.391)
    a.box(M,-.661,7.962,-5.331,4.341,.475,.471,rz=-4)
    a.box('shadowgold',-.69,7.631,-5.138,3.733,.622,.547,rz=-4)
    # The straps bind the central mantle to the sheath. Only the outer
    # corners flap free. If the centre follows the cape independently,
    # the sheath can cut right through it on the long rearward stride.
    for s in (-1,1):
        cut(p.pack,DARK,R(10.777,5.63,1.632,.268,s*3.723,4.063,-.311*s),
            R(24.273,5.455,1.697,.335,s*2.653,1.927))
        cut(p.pack,SHADE,R(11.154,1.303,.919,.208,s*5.748,4.289,-.347*s),
            R(23.602,1.141,.917,.191,s*4.816,2.287))
        cut(p.cape,'felt',R(11.022,1.827,1.437,.326,s*6.286,3.126,-.248*s),
            R(23.557,1.704,1.374,.298,s*4.913,1.419))
        cut(p.cape,SHADE,R(11.073,.806,1.282,.178,s*6.928,3.219,-.228*s),
            R(23.461,.646,1.23,.136,s*5.318,1.664))


# Brim and index finger marks are in the head and right-palm rest
# spaces respectively. The same rim location drives the sculpt and IK.
HAT=(.349,31.424,.089)
SLOPE=matrix((9,-2,-8.8))
FINGER=(.73,-1.35,-.824)
TIP_RIB=150


def spot(radius,y,n):
    from sect_court_pose import plus, mul
    u=radians(n)
    return plus(HAT,mul(SLOPE,(radius*sin(u),y-HAT[1],radius*cos(u))))


def tip(a):
    """Track the actual rim through breathing and head turns. Aim the
    index finger from the hand instead of pulling the hat by the wrist."""
    from sect_court_pose import plus, sub, mul, place, local, sample
    from sect_footing import replace
    spine_pin=(0,HINGE,0)
    skull=a.rig.joints['head'].point
    edge=spot(8.271,31.159,TIP_RIB)
    wrist=matrix((-8,-17,154))
    paths={k:{} for k in ('arm_right','fore_right','grip_right','hand_right')}
    times={j*a.seconds/16 for j in range(17)}
    for key in ('head','body'):
        times.update(float(t) for t in a.tracks[key]['rotation'])
    for t in sorted(times):
        u=min(1,t/a.seconds)
        spine=matrix(sample(a,'body',t))
        head=product(spine,matrix(sample(a,'head',t)))
        centre=plus(spine_pin,mul(spine,sub(skull,spine_pin)))
        contact=plus(centre,mul(head,sub(edge,skull)))
        target=sub(contact,mul(wrist,FINGER))
        upper,fore=place(spine,1,target,(.891,-.04,-.23))
        paths['arm_right'][u]=local(spine,upper)
        paths['fore_right'][u]=local(upper,fore)
        paths['grip_right'][u]=local(fore,wrist)
        paths['hand_right'][u]=paths['grip_right'][u]
    for k,track in paths.items():replace(a,k,track)


def clear_straw(a):
    """A broom lifted in transit. The left hand supports the bamboo
    throughout the lower half of the stride and swings the tips away
    from the feet. The empty arm and both legs keep their own rhythm."""
    from sect_court_pose import sample, place, local
    from sect_footing import replace
    # See the way ahead over the load while lifting the stave past
    # the brim. The exaggerated downward glance is for the sweep.
    for rotation in a.tracks['head']['rotation'].values():
        rotation[0]=round(rotation[0]+19.446,4)
    paths={k:{} for k in ('arm_left','fore_left','grip_left','hand_left')}
    for j in range(17):
        u=j/16
        phase=2*pi*u
        spine=matrix(sample(a,'body',u*a.seconds))
        target=(-8.883+.369*sin(phase),22.379+.227*cos(2*phase),
                -5.764+.694*cos(phase))
        upper,fore=place(spine,-1,target,(-.697,-1,.623))
        grip=matrix((8.737+2.619*sin(phase),-3.142+1.121*sin(phase),
                     6.349+.84*cos(phase)))
        paths['arm_left'][u]=local(spine,upper)
        paths['fore_left'][u]=local(upper,fore)
        paths['grip_left'][u]=local(fore,grip)
        paths['hand_left'][u]=paths['grip_left'][u]
    for k,track in paths.items():replace(a,k,track)


def woven_hat(p):
    from sect_court_heads import silk_stream
    from sect_anatomy import angles
    h=p.head
    a=p.hair
    def at(y,d):return R(y,d,d,.2929*d,HAT[0],HAT[2])
    # Two concentric octagons share the same tilted axis. A deeper
    # rolled edge shadows the weave beneath the crown, not the eyes.
    for j in (0,22.5):
        r=angles(product(SLOPE,matrix((0,j,0))))
        turn=dict(rx=r[0],ry=r[1],rz=r[2],pivot=HAT)
        bands(h,('underside','bamboo','rush','bamboo'),
              at(30.878,15.684),at(31.042,16.613),at(31.409,16.439),
              at(34.139,3.39),at(34.692,3.047),**turn)
    # Woven ring segments turn over each radial rib. Only a few ends
    # are broken to suggest a well-used, hand-woven working hat.
    for n in range(24):
        angle=n*15
        start=spot(8.271,31.159,angle)
        r='bamboo' if n%3==0 else 'rush'
        strip(a,r,start,spot(1.459,34.423,angle),.311,.376)
        strip(a,'underside',spot(8.041,30.972,angle),spot(3.877,31.031,angle),
              .267,.238)
        strip(a,r,spot(8.237,31.146,angle-7.8),spot(8.237,31.146,angle+7.8),
              .572,.636)
        strip(a,'bamboo',spot(6.347,32.073,angle-7.9),spot(6.347,32.073,angle+7.9),
              .224,.31)
        if n in (1,3,5,9,15,17,19,23):
            strip(a,r,start,spot(8.481,30.54-(n%3)*.152,angle+.8),.267,.386)
    silk_stream(p,h,'loose_rush',
                [spot(8.291,31.093,98),spot(8.669,29.994,99),
                 spot(9.321,28.138,103),spot(9.61,27.941,105)],
                'bamboo',.283,.256,(4.378,3.3,4.7))
    strip(a,'leather',spot(8.039,31.084,87),spot(8.418,29.971,87),.418,.546)
    strip(a,'bamboo',spot(8.443,30.047,87),spot(8.681,29.242,88),.546,.633)


def broom_hand(p,s):
    """The long index hooks the brim. Narrow fingers on the other
    hand reach around the stave from behind."""
    x=s*SHOULDER
    y=PALM
    a=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bevel(a,'skin',x,y,-.134,1.569,1.858,1.536)
    if s>0:
        for j in range(3):
            u=x-.52+.422*j
            strip(a,'skin',(u,y-.839,-.348),(u,y-.782,-1.164),.486,.472)
            strip(a,'skin',(u,y-.811,-1.114),(u,y-.137,-1.226),.422,.493)
        strip(a,'skin',(x+.481,y-.429,-.349),(x+.641,y-.917,-.773),
              .537,.623,end=(.454,.476))
        strip(a,'skin',(x+.597,y-.868,-.703),
              (x+FINGER[0],y+FINGER[1],FINGER[2]-.24),.431,.476,end=(.392,.453))
        strip(a,'skin',(x-.678,y+.617,-.232),(x-.881,y-.175,-1.183),
              .698,.734,end=(.566,.656))
    else:
        for j in range(4):
            v=y+.679-j*.436
            strip(a,'skin',(x-.849,v,-.284),(x-.639,v-.037,-.947),.441,.586)
            strip(a,'skin',(x-.716,v-.018,-.894),(x+.457,v-.147,-1.013),
                  .411,.458,end=(.359,.428))
        strip(a,'skin',(x+.586,y-.173,-.234),(x+.727,y+.658,-1.029),
              .633,.713,end=(.539,.577))


def under_brim(p):
    """Bare nape, layered dark bangs and loose, windblown tips.
    Leave a low crown beneath the pitched underside of the hat."""
    h=p.head
    a=p.hair
    def tufts(ink,*points):
        lock(a,ink,*points,pattern='curls')
    bands(h,'locks',R(26.413,4.432,2.163,.499,.384,1.811),
          R(28.371,7.118,4.542,.981,.026,1.287),
          R(30.981,7.873,5.898,1.318,.024,.553,-.149,-.159),south='curls')
    cut(h,'locks',R(30.192,7.151,6.591,.98),
        R(31.738,6.893,5.723,1.171,0,.235,-.146,-.137),north='curls')
    cut(h,'raven_trim',R(29.791,5.719,1.117,.234,0,-2.93,-.099),
        R(30.808,6.416,1.122,.263,0,-2.841,-.124),north='curls')
    for j in range(6):
        x=(j-2.5)*1.196
        # The start of each tuft follows the tilted, rolled rim.
        tufts('locks' if j%2 else 'raven_trim',
              (x*.896,30.876-.163*x,2.171,1.849,2.448),
              (x,29.356-.123*x,2.869,2.176,2.264),
              (.96*x-.21,27.64-.079*x,2.691,1.881,1.921),
              (x-.877,26.822+.33*sin(j),2.174,1.109,1.414),
              (x-1.183,26.331+.318*sin(j),1.667,.317,.637))
    for s in (-1,1):
        tufts('raven_trim',(s*3.034,30.682,-.463,1.81,2.661),
              (s*3.847,29.219,-.041,1.849,2.417),
              (s*3.896,28.029,.396,1.693,1.889),
              (s*4.227,27.314,.776,.982,1.181),
              (s*4.784,27.004,1.273,.317,.518))
        tufts('locks',(s*2.599,31.331,-1.939,1.836,2.609),
              (s*3.217,29.918,-2.386,1.469,1.747),
              (s*3.117,28.454,-2.773,1.131,1.246),
              (s*2.978,26.987,-2.433,.818,1.392),
              (s*3.271,26.382+.121*s,-2.387,.682,.687))
        tufts('locks',(s*3.341,30.967,-.843,1.514,2.588),
              (s*3.779,29.631,-1.273,1.678,2.118),
              (s*4.341,28.819,-1.714,.934,1.368),
              (s*4.783,28.521,-1.411,.447,.654))
    tufts('strand',(.717,31.597,-2.081,1.778,2.933),
          (.516,30.761,-3.163,1.337,1.654),
          (.042,29.812,-3.646,.921,1.273),
          (-.21,28.836,-3.583,.463,.817),(-.379,28.386,-3.492,.262,.452))
    tufts('locks',(.866,31.86,-1.79,1.861,2.738),
          (1.376,30.867,-2.776,1.748,1.934),
          (1.528,30.102,-3.259,1.421,1.193),
          (1.363,29.082,-3.512,.656,.812))
    tufts('strand',(1.631,31.671,-1.316,2.037,2.497),
          (2.526,30.463,-2.662,1.872,2.187),
          (3.206,29.763,-3.128,1.356,1.693),
          (3.914,28.976,-2.824,.968,.916),
          (4.583,28.751,-2.21,.363,.542))
    tufts('locks',(-.803,31.681,-1.95,2.113,2.841),
          (-1.487,30.746,-2.998,1.892,2.039),
          (-1.861,29.944,-3.471,1.698,1.477),
          (-2.639,29.411,-3.415,.984,.938))
    tufts('strand',(-1.676,31.802,-1.423,1.974,2.814),
          (-2.568,30.956,-2.628,1.863,2.196),
          (-3.713,30.073,-2.713,1.6,1.898),
          (-4.589,29.768,-2.269,1.192,1.416),
          (-5.051,29.437,-1.617,.646,1.114))
    for s,_ in SIDES:
        for j in range(2):
            p.face.box('lip',s*(1.398+j*.337),27.748,-3.327,.108,.261,.069,rz=-19)


def wrapping(p):
    """Overlap a short inner lapel and a long outer one. The red cord
    fastens the towel, the patches and the flask strap at the waist."""
    a=p.trim
    cut(a,'skin',R(22.119,1.076,.477,.088,.186,-2.318),
        R(24.83,2.596,1.2,.218,.079,-1.151))
    for s,_ in SIDES:
        strip(a,LINEN,(1.298*s,24.703,-1.517),(-.289*s,22.253,-2.616),.689,.603)
        strip(a,'woven',(1.913*s,24.619,-1.632),(.597*s,22.083,-2.399),1.194,.917)
        strip(a,'binding',(2.236*s,24.575,-1.926),(.903*s,22.237,-2.83),.219,.391)
        end=18.078 if s<0 else 20.207
        strip(a,'woven',(.584*s,22.208,-2.453),(-1.717*s,end,-2.362),1.142,.823)
        strip(a,'binding',(.883*s,22.176,-2.804),(-1.473*s,end,-2.633),.297,.381)
        strip(a,DARK,(1.885*s,24.749,1.108),(1.542*s,18.191,2.279),.598,.663)
        strip(a,'binding',(1.626*s,24.719,1.419),(1.321*s,18.063,2.499),.227,.362)
        bevel(a,C,0,17.903+s*.203,0,6.836,.612,4.878,rz=4*s)
    # Broken twist and knot on the worn waist cord.
    for j in range(10):
        x=-2.902+.606*j
        strip(a,C if j%3 else SHADE,(x,17.537,-2.437),(x+.498,18.224,-2.531),
              .324,.341)
    bevel(a,SHADE,.216,17.767,-2.652,1.263,.965,.766,rz=-17)
    strip(a,'leather',(-.23,17.524,-2.963),(.643,18.105,-2.956),.43,.347)
    strip(a,C,(.161,17.93,-2.66),(1.872,17.294,-2.883),.377,.541)
    strip(a,'oak',(-2.967,18.281,1.939),(2.948,23.914,1.818),.696,.813)
    # The opposite tail of the towel passes over the same shoulder.
    for j in range(3):
        x=1.496+j*.803
        strip(a,LINEN,(x,24.623,.537),(x+.216,23.934,2.314),.885,1.112)
        cut(a,LINEN,R(20.083+.43*j,1.144,1.096,.273,x+.377,2.719),
            R(24.392,1.093,1.207,.197,x+.175,1.997),south='wraps')
        strip(a,'pale',(x+.16,19.788+.41*j,-3.467),
              (x+.217,19.091+.34*j,-3.641),.309,.324)
        strip(a,LINEN,(x+.673,19.896+.414*j,-3.416),
              (x+.531,19.321+.367*j,-3.716),.427,.442)
    strip(a,'pale',(-2.683,17.211,-2.178),(-3.651,14.209,-2.371),1.339,.683)
    strip(a,LINEN,(-2.791,17.131,-2.303),(-4.176,14.731,-2.671),.759,.784)
    a=p.skirt
    cut(a,'binding',R(10.766,.674,.429,.081,-.581,-3.021,.063),
        R(17.533,.458,.44,.088,-.429,-2.718))
    for s in (-1,1):
        cut(a,'woven',R(9.121,2.711,.817,.193,s*3.757,3.033,-.118*s),
            R(17.743,1.604,.719,.118,s*2.519,2.127))


def mending(p,s):
    """The most worn patches travel with the knee that bears them.
    A shorter lining comes into view along the other trouser leg."""
    from sect_court_service import patch
    a=p.legs[s]
    low=7.258 if s>0 else 8.873
    x=s*2.394
    bands(a,'woven',R(low,3.485,1.467,.269,x,-2.976,-.068*s),
          R(10.214,4.944,1.333,.217,x,-2.613,-.112*s),
          R(14.937,3.913,1.275,.244,1.942*s,-2.451))
    cut(a,'linen_coat',R(low+.493,2.497,.688,.148,1.6*s,-3.668,.137*s),
        R(14.897,1.762,.737,.172,1.183*s,-2.782))
    cut(a,'linen_coat',R(low+.242,1.329,3.483,.217,4.097*s,-1.667,.291*s),
        R(14.837,1.087,3.413,.181,3.779*s,-1.097))
    strip(a,'binding',(s*.563,low+.869,-3.854),
          (s*.461,14.657,-3.084),.296,.276)
    if s>0:
        patch(a,2.642,8.487,-3.934,2.686,2.927)
        patch(a,3.931,10.717,-3.416,.787,1.179)
        for j in range(3):
            x=1.831+j*.716
            y=7.357+(j%2)*.241
            cut(a,'darn',R(y-.702,.814,.477,.111,x+.081,-3.722),
                R(y+.467,.91,.53,.117,x,-3.761))
    else:
        patch(a,-1.568,10.618,-3.783,1.727,1.969)
        patch(a,-3.711,9.873,-3.293,.836,1.438)
        a.box('darn',-2.773,9.108,-3.67,.984,.949,.536,rz=-7)
        a.box('binding',-1.662,13.958,-3.306,.352,1.879,.467,rz=16)
    a=p.arms[s]
    x=SHOULDER*s
    # A rolled sleeve with a dark opening and one tucked-up corner.
    bands(a,'woven',R(19.287,4.189,4.245,.809,x,.124,.211*s),
          R(19.754,4.483,4.629,.887,x,.113,.224*s),
          R(20.734,4.048,4.351,.818,x,.132,.136*s))
    cut(a,'binding',R(19.719,4.492,4.694,.889,x,.107,.231*s),
        R(19.947,4.488,4.681,.89,x,.107,.217*s))
    if s==1:
        patch(a,4.426,21.327,-2.018,1.141,1.217)
    else:
        strip(a,'darn',(x+.581,19.986,-2.013),(x+.898,20.772,-2.124),.329,.287)
