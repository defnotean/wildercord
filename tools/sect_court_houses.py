"""School bell, gate and garden.

These three have no matched concept plate. The finer tailoring, weaving,
hair cuts and clasp designs are inferred from the existing portraits and
the equipment of their actual jobs. All three keep their original colours,
features, working tools, combat grips and choice of school.
"""
from carving import ring as R, bands, cut, strip, bevel
from folk_motion import matrix
from rig_art import SIDES
from sect_anatomy import yarn, HIP, SHOULDER, PALM
from sect_court_stitch import C, M, F, LINEN, DARK, SHADE, RIM, lozenge
from sect_court_heirlooms import embroidery


def coil(a,ink,*marks):
    chart='curls' if ink=='locks' else 'fine_thread' if ink=='strand' else 'under_thread'
    def section(q):
        x,y,z,w,d=q
        return R(y,w,d,min(w,d)*.237,x,z)
    for top,base in zip(marks,marks[1:]):
        cut(a,ink,section(base),section(top),north=chart,south=chart,east=chart,west=chart)


def hairline(p,i):
    # Ember's ringer and gardener retain copper hair. Tight burnished
    # plaits and softly lit, loose loops separate them from behind.
    from folk_art import SWATCH
    from sect_court_stitch import dye
    colours={
        14:('461b1c 7a2920 ad4022 de632b fca14b',
            '662022 98321c c64c27 f07b38 f8b666',
            '2f1119 57201c 812b1d aa4425 d96433'),
        15:('2d202a 564552 817482 b5a39f dbccbc',
            '53414d 7f717c b3a3a1 d4c7c1 f2e6d1',
            '2a202a 40323c 655764 8f7e84 b5a3a5'),
        20:('391720 612320 933726 b95736 e78944',
            '5a2422 843227 b64e30 d77a46 f1a95e',
            '351720 4a1921 762922 98442a c65d3b')}
    # The other schools already chose their own hair colours.
    if i!=14 or dye(p.rig.skin.color['locks'],range(5))==SWATCH['copper']:
        yarn(p,dict(zip(('locks','strand','raven_trim'),colours[i])))
    for label,tone in (('fine_thread','strand'),('under_thread','raven_trim')):
        def weave(x,y,ink=tone):
            if x==0 or x==9:return ink,1
            if x in (2,3) or x==7 and y<5:return ink,3 if y>3 else 4
            return ink,2 if y<=6 else 1
        p.rig.texture(label,10,11,weave)
    h=p.head
    width=.939 if i==15 else .909
    bands(h,'raven_trim',R(26.218,4.931*width,2.272,.517,0,1.928),
          R(27.813,7.061*width,4.197,.803,0,1.495),
          R(30.957,7.863*width,5.354,1.061,0,.894),south='under_thread')
    bands(h,'locks',R(30.472,7.264*width,6.459,1.052,0,-.072),
          R(31.651,7.822*width,6.993,1.321,.081,.111),
          R(32.862,6.284*width,5.713,1.133,.163,.398),
          R(33.439,4.221*width,3.879,.869,.347,.618),north='curls',south='curls')
    for j in range(5):
        x=(j-2)*1.232*width
        fall=27.193-abs(x)*.104 if i==15 else 26.472+abs(x)*.249
        high=1.382 if i==14 else .821 if i==15 else .417
        coil(p.hair,'locks' if j%2 else 'raven_trim',
             (.416+high*x*.516,33.192,1.397,1.787,2.991),
             (.868*x,31.527,2.923,1.974,2.329),
             (1.066*x,29.573,3.287,1.986,2.203),
             (x+.217,fall+.739,3.207,1.649,1.371),
             (.829*x+.177,fall,2.62,.969,.974))
    for s in (-1,1):
        coil(p.hair,'raven_trim',(2.731*s,31.444,-.338,1.784,3.166),
             (3.294*s,29.723,-.221,1.651,3.137),
             (3.212*s,27.493,.327,1.489,2.226),
             (3.609*s,26.301,1.123,.79,1.661))
    for s in (-1,1):
        coil(p.hair,'strand',(2.651*s,32.217,.988,1.416,2.598),
             (3.481*s,30.928,1.179,1.248,2.651),
             (3.617*s,29.379,1.553,1.123,2.079),
             (3.592*s,27.936,1.961,.881,1.298),
             (3.257*s,27.284,2.558,.427,.734))
        # One short curl behind each ear keeps the profile legible.
        coil(p.hair,'locks',(3.172*s,30.897,-.931,1.117,2.016),
             (3.548*s,29.622,-.59,1.072,1.639),
             (3.542*s,28.679,.236,.86,1.591),
             (3.669*s,27.363,.813,.512,.913))
    if i==14:ringlet(p)
    elif i==15:part(p)
    else:vine(p)


def ringlet(p):
    a=p.hair
    # A high bound loop and a long, asymmetrical copper sweep. Leave
    # the right temple open for the thinner of the two bells.
    bands(a,'locks',R(32.521,3.198,3.259,.721,.711,1.723),
          R(34.18,3.667,3.238,.89,.671,1.864),
          R(35.729,3.241,3.126,.824,.918,2.071),
          R(36.518,2.114,2.119,.591,1.161,2.121),
          north='curls',south='curls')
    coil(a,'strand',(1.409,36.407,1.619,1.537,1.793),
         (1.996,35.612,1.586,1.476,2.047),(1.47,34.189,1.278,1.276,1.291))
    for j in range(2):
        bevel(a,C if not j else M,.68,33.799+j*.398,1.799,3.93,.551-.289*j,3.74,rz=-9)
    strip(a,'leather',(-2.319,33.703,1.544),(3.218,34.893,1.653),.279,.473)
    lozenge(a,-2.247,33.708,1.533,1.133,C)
    for j in range(3):
        x=-.699+j*.624
        y=33.387-j*.252
        coil(a,'locks' if j!=1 else 'strand',
             (x,y,-.628,1.892,3.081),(x+.386,y-1.347,-2.519,1.781,2.087),
             (x+1.549,y-2.277,-3.198,1.372,1.258),
             (x+2.309,y-2.606,-3.286,.874,.871),
             (x+3.092,y-2.891,-2.803,.411,.587))
    coil(a,'strand',(-.973,33.346,-.232,1.923,2.811),
         (-1.848,32.154,-2.36,1.596,1.913),(-2.429,30.632,-3.094,1.251,1.426),
         (-2.607,29.281,-3.213,.724,1.017),(-2.993,28.817,-2.939,.217,.479))
    for s in (-1,1):
        coil(a,'locks',(1.823*s,32.992,-.401,1.965,3.171),
             (2.675*s,31.814,-1.571,1.763,2.816),
             (3.297*s,30.366,-2.11,1.43,2.09),
             (3.471*s,29.191,-2.286,1.242,1.617),
             (3.273*s,28.144,-2.194,.859,1.173))
        coil(a,'strand',(3.029*s,31.172,-1.27,1.193,2.271),
             (3.753*s,29.937,-1.276,1.061,1.849),
             (3.757*s,28.723,-1.596,.741,1.272),
             (3.297*s,27.419,-1.751,.343,.591))
        for k in range(4):
            x=(1.513+.311*k)*s
            p.face.box('freckles',x,27.662-.153*(k%2),-3.319,.139,.148,.068)


def part(p):
    """Sweep back from the temples. A grey roll across the nape
    continues into the ebony knot pin below the silver twist."""
    a=p.hair
    for s in (-1,1):
        coil(a,'locks',(.418*s,33.168,-1.213,2.083,2.822),
             (.844*s,32.446,-2.688,1.897,1.921),
             (1.771*s,31.525,-3.138,1.695,1.479),
             (2.891*s,30.721,-2.851,1.422,1.279),
             (3.468*s,29.711,-2.532,.891,1.214))
        coil(a,'strand',(1.286*s,33.381,-.628,1.947,2.821),
             (2.131*s,32.388,-2.317,1.647,1.982),
             (3.049*s,31.261,-2.359,1.564,1.876),
             (3.618*s,29.473,-2.053,1.261,1.61),
             (3.372*s,27.593,-2.188,.871,1.274),
             (3.545*s,26.257,-1.873,.519,.86))
        coil(a,'locks',(2.594*s,32.413,.329,1.884,3.841),
             (3.571*s,30.826,.139,1.379,3.482),
             (3.727*s,28.651,.446,1.234,2.571),
             (3.214*s,26.893,1.112,1.217,1.983),
             (3.582*s,25.577,1.82,.594,1.078))
    # A small central peak conceals the break between the curved sides.
    coil(a,'raven_trim',(.179,33.493,-.079,1.437,2.918),
         (.086,32.019,-2.317,1.517,1.944),
         (-.256,31.138,-3.123,.931,1.144),(-.576,30.526,-3.114,.389,.803))
    bands(a,'locks',R(31.717,4.301,2.918,.759,.51,2.632),
          R(33.723,3.61,3.162,.816,.773,2.097),
          R(35.618,3.347,2.898,.763,.921,2.153),
          R(36.011,2.131,2.263,.441,1.04,2.381),north='curls',south='curls')
    for s,_ in SIDES:
        coil(a,'strand',(.814+.718*s,35.973,2.31,1.323,2.048),
             (.837+1.391*s,35.36,2.142,1.439,2.421),
             (.859+1.197*s,34.168,1.873,1.177,1.793))
    bevel(a,DARK,.837,33.861,1.811,3.966,1.249,3.774)
    bevel(a,M,.837,34.209,1.834,4.021,.298,3.836)
    strip(a,M,(-2.228,34.194,1.531),(3.671,34.482,1.731),.337,.431)
    for s,_ in SIDES:
        strip(a,M,(.817+s*.62,33.844,-.147),(.671+s*1.37,35.219,.278),
              .458,.481,end=(.262,.327))
        strip(a,RIM,(.813+s*.691,33.927,-.274),(.766+s*1.984,34.483,-.131),
              .371,.423,end=(.193,.311))
    lozenge(a,.811,34.113,-.333,1.049,C)


def vine(p):
    """Soft, offset part. The twin loops over the ears leave the
    back of the neck free for the flowers in the carrying basket."""
    a=p.hair
    for s in (-1,1):
        coil(a,'locks',(1.472*s,33.161,.633,2.007,3.38),
             (2.763*s,32.261,.247,1.916,3.682),
             (3.427*s,30.77,.093,1.706,3.593),
             (3.791*s,28.717,.419,1.216,2.267),
             (3.374*s,27.22,.831,.847,1.79))
        coil(a,'strand',(2.123*s,32.376,1.112,1.916,2.643),
             (3.49*s,31.861,1.338,2.114,2.294),
             (3.962*s,30.726,1.621,1.986,2.137),
             (3.898*s,29.324,1.324,1.698,1.993),
             (3.272*s,28.792,.764,1.446,1.271))
        coil(a,'raven_trim',(3.067*s,32.109,-.336,1.169,2.87),
             (4.021*s,31.373,.313,1.236,2.339),
             (4.423*s,30.329,.749,1.348,2.318),
             (4.011*s,29.261,.913,.981,1.97))
        coil(a,'locks',(2.741*s,31.483,-1.611,1.538,2.441),
             (3.031*s,30.137,-2.284,1.208,1.777),
             (2.966*s,28.541,-2.888,.826,1.129),
             (3.264*s,27.187,-2.812,.719,.871),
             (3.008*s,26.647,-2.524,.396,.548))
    for k in range(3):
        y=33.512-.119*k
        x=.916-.604*k
        coil(a,'strand' if k==1 else 'locks',
             (x,y,-.067,1.817,2.938),(x-.518,y-.841,-2.014,1.963,2.154),
             (x-.965,y-2.147,-3.219,1.477,1.613),
             (x-1.764,y-2.972,-3.618,1.106,1.162),
             (x-2.578,y-3.487,-3.461,.504,.715))
    coil(a,'locks',(1.069,33.287,-.317,1.471,3.05),
         (1.669,32.702,-2.448,1.468,1.926),
         (1.816,31.305,-3.099,1.69,1.657),
         (2.338,30.251,-3.184,1.062,1.161),
         (2.884,29.686,-2.976,.517,.766))
    coil(a,'strand',(1.681,33.164,-.267,1.613,2.341),
         (2.379,32.183,-2.129,1.363,1.913),
         (2.954,31.049,-2.57,1.291,1.624),
         (3.514,30.422,-2.117,.878,1.126))
    for s in (-1,1):
        for k in range(3):
            p.face.box('freckles',s*(1.288+.416*k),27.863-k*.129,-3.318,.097,.097,.061)


def whiskers(p):
    # Split the pale ends around a warm grey root. Both mouth corners
    # stay visible to the expression rig even at full lip opening.
    a=p.head
    for s,_ in SIDES:
        strip(a,'strand',(s*.614,29.296,-3.564),(s*1.851,29.622,-3.628),
              .249,.197,end=(.354,.217))
        strip(a,'strand',(s*1.744,29.608,-3.658),(s*2.653,30.122,-3.417),
              .317,.209,end=(.128,.195))
        a.box('freckles',s*1.922,27.849,-3.322,.987,.12,.093,rz=9*s)
        a.box('freckles',s*2.076,27.598,-3.323,.476,.112,.091,rz=16*s)
        a.box('freckles',s*2.244,27.351,-3.263,.212,.316,.117,rz=24*s)
        coil(a,'locks',(s*2.979,27.729,-2.047,.768,1.561),
             (s*2.856,26.724,-2.088,1.012,1.656),
             (s*2.202,26.198,-2.397,.783,1.214),
             (s*1.606,25.937,-2.931,.668,.876))
        strip(a,'raven_trim',(s*.093,27.557,-3.472),(s*1.334,27.166,-3.664),
              .471,.419,end=(.652,.528))
        strip(a,'strand',(s*.137,27.704,-3.614),(s*1.281,27.336,-3.794),
              .298,.329,end=(.432,.387))
        coil(a,'locks',(s*1.337,27.341,-3.63,.671,.711),
             (s*1.756,26.793,-3.837,.783,.726),
             (s*2.173,26.282,-3.663,.677,.731),
             (s*2.607,26.129,-3.127,.329,.378))
        coil(a,'strand',(s*1.16,27.427,-3.806,.418,.528),
             (s*1.554,26.769,-3.934,.519,.486),
             (s*1.929,26.147,-4.021,.386,.381),
             (s*1.796,25.604,-4.116,.233,.191))
        coil(a,'locks',(s*1.094,26.266,-2.938,1.154,1.026),
             (s*.98,25.534,-3.295,1.029,1.193),
             (s*.922,24.916,-3.332,.826,.931),
             (s*1.296,24.32+.321*(s>0),-3.19,.249,.47))
    coil(a,'raven_trim',(.064,26.484,-2.923,1.976,1.287),
         (.106,25.766,-3.138,2.077,1.327),(.162,24.827,-3.36,1.721,1.186),
         (.311,24.104,-3.487,1.056,.914),(.124,23.636,-3.367,.409,.427))
    coil(a,'strand',(.011,26.369,-3.494,.974,.762),
         (-.131,25.714,-3.726,1.079,.785),(.212,24.784,-3.795,.874,.819),
         (.398,24.047,-3.754,.446,.561))


def plait(p,s,flowers=False):
    """Braid two narrow lengths over a core. Each crossing descends
    from the previous one without the large square beads."""
    from sect_court_watch import bell
    name='braid_'+('east' if s>0 else 'west')
    if flowers:
        path=[(3.477*s,29.549,.463),(3.861*s,28.297,.537),
              (4.168*s,27.253,.171),(4.231*s,26.108,-.017),
              (4.539*s,25.131,.42)]
    elif s>0:
        path=[(3.158,28.854,-1.382),(3.643,27.552,-2.157),
              (3.393,26.342,-3.361),(2.884,25.092,-3.766),
              (2.553,23.864,-4.029),(2.027,22.741,-3.881),
              (1.971,21.79,-3.775)]
    else:
        path=[(-3.151,28.763,1.141),(-3.297,27.522,2.346),
              (-2.908,26.403,3.216),(-2.69,25.173,3.734),
              (-2.893,23.971,3.986),(-3.191,22.754,4.158),
              (-3.246,21.613,4.121),(-3.132,20.568,4.044)]
    h=p.head.joint(name,*path[0])
    bevel(p.head,'locks',*path[0],1.296,1.562,1.739)
    bevel(h,'raven_trim',*path[0],1.181,1.263,1.336)
    for k,((x,y,z),(xx,yy,zz)) in enumerate(zip(path,path[1:])):
        wide=(1.024-.051*k)*(.879 if flowers else 1)
        ink='locks' if k%2 else 'strand'
        strip(h,'raven_trim',(x,y,z),(xx,yy,zz),wide,wide,lap=.424)
        for side in (-1,1):
            x1=x+side*.412*wide
            x2=xx-side*.437*wide
            z1=z-.391*wide*side
            z2=zz+.286*wide*side
            strip(h,ink if side>0 else 'locks',(x1,y+.127,z1),
                  (x2,yy-.095,z2),wide*.73,wide*.814,lap=.276)
            strip(h,'strand' if k%2 else 'locks',(x1,y-.029,z-.253),
                  (x2,yy+.008,zz-.279),wide*.42,wide*.519,lap=.201)
    x,y,z=path[-1]
    if flowers:
        bevel(h,'leaf',x,y+.076,z,1.362,.727,1.234)
        bevel(h,'mend',x,y-.116,z,1.401,.196,1.29)
        strip(h,'strand',(x,y,z),(x+s*.524,y-.982,z+.337),
              .573,.614,end=(.873,.798))
        strip(h,C,(x,y+.139,z),(x+s*1.074,y-1.491,z-.731),
              .477,.394,end=(.298,.173))
    else:
        bevel(h,C,x,y+.126,z,1.412,.644,1.296)
        bevel(h,M,x,y-.017,z,1.474,.223,1.394)
        strip(h,'raven_trim',(x,y,z),(x+s*.437,y-1.353,z+.258),
              .687,.649,end=(1.008,.899))
        strip(h,M,(x,y-.017,z-.306),(x+s*.372,y-.579,z-.594),.173,.24)
        bell(h,x+s*.382,y-.639,z-.628,.726)
    p.motion.append((name,(2.41,2.38,3.68),.481+.168*s))


def watchcoat(p,senior):
    """Laced forepart over a fitted waist. The peaked back collar
    rolls under the clasp instead of forming a rigid cylinder."""
    embroidery(p,True)
    a=p.body
    extra=.278 if senior else 0
    def rib(y,w,d,z=0):
        return R(y,w+extra,d+.36*extra,.631,0,z)
    bands(a,DARK,rib(13.534,6.718,4.172,.112),rib(15.998,5.878,3.821,.086),
          rib(17.628,4.976,3.46),rib(19.477,5.337,3.693),
          rib(21.693,6.127,4.286,-.164),rib(23.469,6.362,3.924,-.112),
          rib(24.416,4.758,3.183,-.008))
    bands(a,'skin',R(23.79,2.68,2.796,.476,0,-.123),
          R(25.368,1.977+extra,2.014,.417,0,-.062),
          R(26.774,2.231+extra,2.327,.427,0,-.067))
    a=p.trim
    bands(a,SHADE,R(23.701,5.071,3.061,.589,0,.522),
          R(24.626,4.109,2.713,.614,0,.526),R(25.097,3.804,2.572,.636,0,.602))
    for s,_ in SIDES:
        # Shoulder seams are attached at the socket. A strap crosses
        # the back in the opposite direction to the turned outer lapel.
        strip(a,C,(1.683*s,24.368,.069),(3.982*s,23.433,.141),
              1.232,3.167,end=(1.627,3.21))
        strip(a,M,(2.173*s,24.62,-1.463),(3.932*s,23.681,-1.511),
              .281,.331)
        top=(1.316*s,24.829,-1.11)
        mid=(1.67*s,23.491,-2.182)
        foot=(-1.697*s,19.128 if s<0 else 20.459,-2.354)
        strip(a,LINEN,top,mid,.853,.771)
        strip(a,LINEN,mid,foot,.667,.511,north='wraps')
        x=s*2.266
        strip(a,C,(x,24.333,-1.541),(x*.867,22.941,-2.373),
              .954,.714)
        end=(-s*.898,19.273 if s<0 else 20.174,-2.488)
        strip(a,C,(x*.884,23.018,-2.356),end,.981,.614)
        strip(a,'shadowgold',(x,23.799,-2.497),(-s*.66,end[1]+.119,-2.789),.24,.318)
        strip(a,'leather',(2.52*s,23.81,1.641),(-s*1.429,18.429,2.119),.838,.677)
        strip(a,M,(2.594*s,23.887,1.977),(-s*1.328,18.416,2.371),.161,.191)
        strip(a,SHADE,(2.831*s,22.737,-1.211),(2.441*s,18.887,-.746),.661,1.747)
    bands(a,DARK,R(16.931,6.071+extra,4.171,.493),
          R(17.743,5.827+extra,4.019,.53),
          R(18.948,6.097+extra,4.273,.561))
    for j in (-1,1):
        bevel(a,C,0,17.913+j*.462,0,6.274+extra,.423,4.468,rz=4*j)
        a.box(M,0,17.914+j*.473,-2.271,5.522,.126,.174,rz=4*j)
        a.box(M,j*2.157,17.934,-2.246,.417,1.15,.357,rz=j*4)
        bevel(a,'leather',j*2.866,17.826,-1.233,.736,1.219,2.061)
    lozenge(a,-.176,17.929,-2.516,1.221,C)
    if senior:
        for j in range(2):
            y=19.109+j*.817
            width=5.921+j*.316
            bands(a,('steel','iron'),R(y-.194,width,4.413,.714),
                  R(y+.029,width+.139,4.54,.816),R(y+.727,width+.196,4.481,.82))
            for s in (-1,1):
                bevel(a,'leather',s*2.137,y+.319,-1.992,.531,.761,.648)
                bevel(a,M,s*2.136,y+.264,-2.289,.291,.261,.21)


def watch_sleeve(p,s,senior):
    """Light scalloped scales over a narrow elbow and a wrapped
    wrist. The gate officer wears a tongue of brass on each vane."""
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,C if senior else F,R(17.861,1.926,2.144,.428,x,.061),
          R(19.971,2.744,2.897,.651,x,.087),
          R(22.381,3.051,3.393,.713,x,.134),
          R(23.724,2.856,3.211,.54,x,.08),
          R(24.162,1.837,2.373,.464,x,.046))
    bands(a,(DARK,M,DARK),R(18.708,2.611,2.807,.454,x,.056),
          R(18.961,2.931,3.112,.492,x,.066),
          R(19.227,2.942,3.144,.492,x,.073),R(19.884,2.971,3.117,.514,x,.091))
    for j in range(2):
        y=21.084+j*1.414
        size=3.528-.26*j+(.126 if senior else 0)
        depth=3.913-.247*j
        k=x+s*.164
        def row(d,t,w,q):
            return R(y+d,size+w,depth+w,.61,k+s*q,.093,-t*s)
        bands(a,(SHADE,M,C,SHADE),row(-.91,.161,0,.13),row(-.582,.146,.081,.106),
              row(-.324,.194,.086,.088),row(.654,.179,-.106,-.008),
              row(1.303,.241,-.479,-.317))
    if senior:
        for j in range(3):
            root=(x-.697*s,21.596+j*.467,-1.911)
            middle=(x+.813*s,21.992+j*.661,-2.167)
            tip=(x+(1.948-.396*j)*s,22.344+j*.992,-1.669)
            strip(a,'shadowgold',root,middle,.491,.436,end=(.478,.488))
            strip(a,M,middle,tip,.468,.437,end=(.131,.214))
    else:
        lozenge(a,x+.317*s,22.514,-1.933,.831,C)
        strip(a,'leather',(x-.982*s,22.031,-1.623),(x+.716*s,20.094,-1.734),.384,.413)
    a=p.fore[s]
    q=1.079 if senior else 1
    bands(a,DARK,R(13.681,1.577*q,1.694*q,.323,x,-.182),
          R(15.386,1.971*q,2.037*q,.413,x,-.104),
          R(17.536,2.219*q,2.283*q,.486,x,.077),
          R(18.891,2.152*q,2.201*q,.47,x,.073))
    for j in range(2):
        v=14.568+2.701*j
        w=q*(1.933+.334*j)
        bevel(a,C if senior else 'leather',x,v,-.058,w,.896,w+.102)
        bevel(a,M,x,v-.368,-.064,w+.117,.224,w+.181)
    if senior:
        bevel(a,SHADE,x,15.919,-1.192,1.429,3.087,.477)
        strip(a,M,(x-.284*s,14.711,-1.453),(x+.281*s,17.361,-1.389),.209,.246)
        lozenge(a,x,16.113,-1.504,.699,DARK)
    else:
        bevel(a,'leather',x,15.932,-.113,2.088,.829,2.13,rz=s*6)
        a.box(RIM,x,15.916,-1.219,.692,.536,.221,rz=5*s)
    hand(p,s,1.031 if senior else .964)


def hand(p,s,scale):
    """Short glove seams curl back around the occupied palm. Keep
    the hand pivot exactly coincident with the original steel grip."""
    x=s*SHOULDER
    a=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bevel(a,'skin',x,PALM,-.114,1.542*scale,1.977*scale,1.313*scale)
    for n in range(4):
        y=PALM+(.679-.451*n)*scale
        strip(a,'skin',(x+.648*s,y,-.234),(x+.676*s,y-.071,-.939),
              .419,.523,end=(.438,.504))
        strip(a,'skin',(x+.689*s,y-.034,-.907),(x-.441*s,y-.117,-1.041),
              .415,.476,end=(.359,.463))
    strip(a,'skin',(x-.612*s,PALM+.549,-.147),(x-.856*s,PALM+.237,-.881),
          .666,.59,end=(.572,.551))
    strip(a,'skin',(x-.808*s,PALM+.298,-.806),(x-.337*s,PALM-.149,-1.214),
          .567,.583,end=(.403,.437))


def panel(p,senior):
    """Keep the ceremonial facing inside the existing physical fold.
    The flight emblem is woven squarely across its middle, leaving
    independently cut turns at the bottom of the embroidery."""
    a=p.skirt
    w=4.22 if senior else 3.654
    y=5.469 if senior else 8.342
    length=17.772-y
    cut(a,M,R(y,1.174*w,1.052,.224,-.341,-3.621,.157),
        R(17.772,w,.694,.126,0,-2.168))
    cloth=C if senior else DARK
    cut(a,cloth,R(y+.343,1.019*w,.639,.107,-.278,-4.01,.151),
        R(17.618,.9*w,.621,.108,0,-2.576),north='sidefold' if senior else 'lacquer')
    def mark(d):
        u=d/length
        return R(y+d,w*(.97-.051*u),.324,.073,-.259+.245*u,-4.269+1.479*u,.148*(1-u))
    cut(a,cloth,mark(2.037),mark(2.018+w*1.491),north='bird' if senior else 'duskbird')
    a.box(M,-.349,y+.637,-4.37,w,.463,.262,rz=8,north='braid')
    for s in (-1,1):
        x=-.3+s*.397*w
        a.box(M,x,y+1.247+s*.229,-4.266,.363,1.371,.339,rz=4)
        a.box(M,x-s*.369,y+1.796+s*.183,-4.152,1.041,.327,.341,rz=7)
    if senior:
        lozenge(a,-.083,15.628,-3.279,.911,SHADE)
        for s in (-1,1):
            strip(a,M,(1.718*s,15.278,-3.363),(.196*s,14.423,-3.417),.272,.31)


def clothe(p,i):
    """The thigh scales and the flower apron both meet a moving
    panel. Sample their actual front bevels once per template."""
    from sect_footing import contours
    fronts={name:tuple((x,y,z) for x,y,z in contours(p.legs[s])
                       if z<-.854 and abs(s*HIP+x)<4.833)
            for s,name in SIDES}
    for key,a in p.rig.clips.items():
        name=key.rsplit('.',1)[1]
        if name in ('sleep','doze','vigil'):continue  # fitted by the sitting rig
        turn_cloth(a,name,i,fronts)


def turn_cloth(a,name,i,fronts):
    """Stage the light panel over each advancing thigh. Pose the cloth
    from the upcoming planted stride without changing either foot, any
    shoulder, the position of the blade or the bell's impact tick."""
    from copy import deepcopy
    from types import SimpleNamespace
    from math import atan2, degrees, atan
    from rig_art import Clip
    from folk_motion import product
    from sect_anatomy import HINGE, HIGH, transpose
    from sect_court_pose import plus, sub, mul, sample, local
    from sect_court_silk import thin
    from sect_stride import follow
    from sect_footing import replace, arc
    keys=('root','leg_right','leg_left','shin_left','shin_right')
    draft=Clip(a.rig,a.seconds,a.data['loop'])
    draft.tracks.update({k:deepcopy(a.tracks[k]) for k in keys if k in a.tracks})
    follow(SimpleNamespace(rig=SimpleNamespace(clips={name:draft})),i)
    times={j*a.seconds/16 for j in range(17)}
    for src,parts in ((a,('body','hem')),(draft,('root','leg_right','leg_left'))):
        for part in parts:
            for channel in src.tracks.get(part,{}).values():
                times.update(float(t) for t in channel)
    # Through the tightest reversals a linearly interpolated shift would
    # lift the belt away from the wearer. Add a key only as it turns.
    past=sorted(times)
    for start,end in zip(past,past[1:]):
        u,v=sample(a,'body',start),sample(a,'body',end)
        steps=min(6,1+int(max(abs(x-y) for x,y in zip(u,v))/12))
        times.update(start+(end-start)*j/steps for j in range(1,steps))
    def track(clip,part):
        # Sample the same shortest arc as the client between stance keys.
        keys=clip.tracks.get(part,{}).get('rotation',{})
        marks=[(float(t),v) for t,v in keys.items()]
        if not marks:return lambda t:matrix((0,0,0))
        arcs=[(a,b,arc(p,q)) for (a,p),(b,q) in zip(marks,marks[1:])]
        def at(t):
            for a,b,m in arcs:
                if t<=b:return m(min(1,max(0,(t-a)/(b-a))))
            return matrix(marks[-1][1])
        return at
    frames={}
    spine=track(a,'body')
    knees={k:track(draft,'leg_'+k) for _,k in SIDES}
    drop=12.051 if i==15 else 9.359 if i==20 else 8.953
    slope=degrees(atan((1.031 if i==20 else 1.482)/drop))
    top=(0,0,-2.446)
    for t in sorted(times):
        pose=sample(a,'body',t)
        body=spine(t)
        base=plus((0,HINGE,0),mul(body,(0,17.52-HINGE,0)))
        anchor=plus(base,mul(body,top))
        turn=.31*pose[1]+sample(a,'hem',t)[1]*.29
        inv=transpose(matrix((0,turn,0)))
        pressure=0
        for s,k in SIDES:
            basis=product(inv,knees[k](t))
            x,y,z=mul(inv,sub((s*HIP,HIGH,0),anchor))
            (a1,b1,c1),(a2,b2,c2),(a3,b3,c3)=basis
            for u,v,w in fronts[k]:
                dx=abs(x+a1*u+b1*v+c1*w)
                if dx>=3.188:continue
                dy=y+a2*u+b2*v+c2*w
                dz=z+a3*u+b3*v+c3*w
                if dy>-.517 or dz>-.171:continue
                edge=min(1,(3.188-dx)*.966)
                angle=degrees(atan2(-dz-.121,max(1.917,-dy)))-slope
                pressure=max(pressure,angle*edge)
        frames[t]=body,turn,min(54.607,pressure+1.981)
    angles={}
    shift={}
    for t,(body,turn,pitch) in frames.items():
        for when,(_,_,q) in frames.items():
            d=abs(when-t)
            if a.data['loop']:d=min(d,abs(d-a.seconds))
            if d<.139:pitch=max(pitch,q*(1-(d/.139)**2))
        u=min(1,t/a.seconds)
        out=matrix((pitch,turn,0))
        angles[u]=local(body,out)
        # Rotate around the real fastening in front of the waist.
        shift[u]=sub(top,mul(transpose(body),mul(out,top)))
    replace(a,'hem',thin(angles,.118))
    replace(a,'hem',thin(shift,.019),True)
