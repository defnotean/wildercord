"""Faces and hair at the summit. No hairline lives on the face chart.
The swept front locks, ears, jaw, temple and eye line have separate
planes. The head remains readable on the far rig without its ornaments.
"""
from rig_art import SIDES
from sect_court_silk import trailing, crest, feather
from carving import cut, ring as R, bands, strip, bevel
from sect_court_stitch import C, M, F, RIM, LINEN, SHADE, drop, lozenge, plume


def face(p,i):
    crown=p.head
    f=p.face
    eye=p.rig.joints['still_eyes']
    girth={12:1.01,13:.966,14:.914,15:.972,16:1.142,17:.977,18:.989,19:.96,20:.916}[i]
    width=6.54*girth
    # Move the chin forward under the central plane, round the temple
    # and pinch the jaw. Keep the eye plane still for the live features.
    rings=(R(25.89,4.36*girth,4.26,.63,0,-.696),
           R(26.33,5.49*girth,5.22,.76,0,-.519),
           R(27.14,6.37*girth,5.98,.8,0,-.23),
           R(30.53,width,6.18,.539 if i in (14,15,20) else .69,0,-.13),R(31.98,6.04*girth,5.72,1.06,0,.02))
    bands(crown,'skin',*rings[:3])
    cut(crown,'skin',rings[2],rings[3],north='warm_cheeks')
    cut(crown,'skin',rings[3],rings[4])
    gap={12:1.51,13:1.43,14:1.42,15:1.48,16:1.59,17:1.49,18:1.44,19:1.47,20:1.56}[i]
    brow={12:24,13:14,14:10,15:12,16:19,17:2,18:4,19:-8,20:-12}[i]
    thickness={12:.59,13:.378,14:.38,15:.44,16:.73,17:.293,18:.347,19:.36,20:.33}[i]
    slant={12:8,13:5,14:6,15:5,16:7,17:-1,18:3,19:-7,20:-3}[i]
    for s,_ in SIDES:
        x=s*gap
        y=28.45
        w=1.77 if i in (12,16) else 1.67
        # Brows, sclera, iris and lash can be handed over independently
        # from the base of the head to the moving dialogue rig.
        if i!=19:
            h={12:.943,13:.894,16:.657,17:.606,18:.723,14:.827,15:.709,20:.839}.get(i,.897)
            eye.box('sun',x,y,-3.259,w,h,.114,rz=s*slant)
            eye.box('ember_eye',x-.15,y,-3.338,1.032,h+.071,.109,rz=2*s,north='eye_fire')
            eye.box('lash',x-.174,y+.074,-3.407,.573,h*.84,.071)
            eye.box('sun',x+.111,y+.116,-3.449,.233,.247,.06)
            f.box('lash',x,y+(.351 if i==17 else .453),-3.404,w+.073,.24,.225,rz=s*slant)
            if i in (13,14,17,20):
                f.box('lash',x+s*.884,y+.539,-3.43,.43,.209,.172,rz=s*22)
                f.box('blush',x+s*.396,27.78,-3.254,.77,.23,.103,rz=s*4)
        else:
            eye.box('lash',x,y,-3.36,1.25,.35,.199,rz=s*6)
            eye.box('lash',x-s*.714,y-.11,-3.37,.61,.284,.183,rz=s*34)
            eye.box('lash',x+s*.617,y-.109,-3.37,.51,.296,.187,rz=-s*31)
            f.box('blush',x+s*.232,27.76,-3.257,.97,.28,.085)
        f.box('raven_trim' if i!=17 else 'lash',x+s*.018,29.376,-3.505,2.245,thickness,.271,rz=s*brow)
        f.box('locks' if i!=17 else 'lash',x+s*.982,29.376+brow*.016,-3.486,.48,.73*thickness,.28,rz=5*s)
        p.lids.box('skin',x,29.732,-2.564,2.17,1.18,.149)
        p.lids.box('lash',x,29.257,-2.68,1.75,.164,.135,rz=s*slant)
        bevel(crown,'skin',s*(width/2+.083),27.95,-1.41,1.238,1.56,1.52,rz=s*7)
        bevel(crown,'blush',s*(width/2+.18),28.11,-2.122,.552,.754,.277)
        crown.box('skin',s*(width/2+.089),27.99,-2.249,.316,.444,.147)
    f.box('skin',-.061,27.789,-3.312,.329,.233,.234,rz=-13)
    w={12:1.06,13:.794,14:1.12,15:1.08,16:1.44,17:1.09,18:1.48,19:1.947,20:1.6}[i]
    p.mouth.box('lip',-.091,27.04,-3.233,w,.149 if i not in (12,16) else .181,.178,rz=2 if i in (13,17) else -2)
    if i in (14,18,19,20):
        for s,_ in SIDES:
            p.mouth.box('lip',s*w*.49-.091,27.121,-3.235,.382,.124,.184,rz=s*22)
        if i in (14,19):
            p.mouth.box('sun',-.091,27.153,-3.344,w*.861,.128,.093)
    if i in (13,17):
        for s,_ in SIDES:
            drop(p,crown,'earring_'+str(s),s*3.55,27.394,-1.821,1.28 if i==13 else 1.75,M,1.52)
    if i==17:
        for s,_ in SIDES:
            f.box(C,s*.147,30.339,-3.369,.162,.792,.193,rz=s*19)
        f.box('fire',0,30.1,-3.413,.43,.43,.192,rz=45)
        strip(f,C,(0,30.134,-3.491),(0,30.983,-3.486),.273,.216,end=(.081,.123))


def crown(p,i):
    if i in (14,15,20):
        from sect_court_houses import hairline
        hairline(p,i)
        return
    if i==19:
        from sect_court_patinas import under_brim
        under_brim(p)
        return
    if i==16:
        from sect_court_patinas import captain
        captain(p)
        return
    if i==17:
        from sect_court_heirlooms import silver_root
        silver_root(p)
        return
    if i==18:
        from sect_court_heirlooms import archive_root
        archive_root(p)
        return
    h=p.head
    a=p.hair
    w=1.036 if i==15 else 1
    # Part the hair with the high point close to the temple rather
    # than laying a flat cap on the forehead.
    bands(h,'locks',R(26.16,4.72*w,2.73,.52,0,1.742),
          R(27.66,7.35*w,4.54,.77,0,1.34),R(31.65,8.12*w,5.81,1.28,0,.93))
    bands(h,'locks',R(30.72,7.67*w,6.993,1.04),R(32.37,8.13*w,7.21,1.29),R(33.818,5.47*w,5.88,1.12,0,.226))
    for s,_ in SIDES:
        cut(h,'locks',R(28.31,1.22,2.364,.26,s*3.08*w,-2.17),R(31.42,1.74,3.27,.34,s*3.281*w,-1.64))
        cut(h,'locks',R(26.39,1.17,1.931,.28,s*2.761*w,.38),R(30.68,1.49,3.81,.38,s*3.58*w,.58))
        a.box('raven_trim',s*3.562*w,28.043,.46,1.347,3.543,1.623,rz=-s*12)
    # Overlapping bricks catch grazing light along the back braid.
    for t in range(6):
        x=(t-2.5)*1.23
        a.box('locks',x,30.226-abs(x)*.28,3.051,1.725,5.125,1.68,rx=12,rz=-x*6,south='curls')
    for t in range(4):
        x=(t-1.5)*1.623
        a.box('locks',x,33.133-abs(x)*.113,1.912,2.092,2.482,3.168,rx=-23,rz=-x*11,south='curls')


def lock(a,x,y,z,w,h,d,angle,pitch=0,twist=0,ink='locks'):
    a.box(ink,x,y,z,w,h,d,rx=pitch,ry=twist,rz=angle,north='curls' if ink=='locks' else ink)


def sweep(p,i):
    """Parted court hair. The loose locks follow the shoulder in a second
    joint while the more tightly gathered root follows the temple."""
    a=p.hair
    h=p.head
    gentle=i in (13,17)
    sign=1 if i not in (14,20) else -1
    for x,y,z,w,d,length,angle,pitch in (
            (2.41,32.15,-2.073,2.12,3.1,4.221,52,-4),(1.17,32.484,-2.251,1.67,2.76,3.612,24,-6),
            (.279,32.08,-2.871,1.436,2.361,3.256,16,12),(-1.047,32.17,-2.641,1.379,2.08,3.139,-25,-8),
            (-2.399,31.92,-2.314,1.873,2.273,3.322,-46,2),(-3.44,30.65,-2.131,1.493,2.58,3.226,-29,-6),
            (-3.984,29.934,-2.712,.916,1.62,2.129,-9,3),(-2.964,30.21,-3.473,1.102,1.33,2.296,-10,-9),
            (3.182,31.323,-2.697,1.372,2.236,3.237,48,-2),(2.584,31.106,-3.308,1.215,1.593,2.364,67,-9),
            (2.963,29.842,-3.231,.879,1.531,2.48,9,4),(3.167,27.609,-3.273,.691,1.184,2.169,3,2),
            (3.624,30.214,-1.274,1.424,3.572,2.648,39,-8)):
        lock(a,x*sign,y+(.27 if gentle else 0),z,w,length,d,angle*sign,pitch)
    if i==12:
        lock(a,1.843,32.394,-3.56,1.18,3.89,1.343,43,10)
        lock(a,.743,31.633,-3.756,.78,1.537,.98,18,4)
        lock(a,3.387,29.119,-3.166,.896,2.631,1.158,15,7)
    if gentle:
        lock(a,2.043,32.554,-3.313,1.174,3.602,1.392,57,10)
        lock(a,3.49,29.475,-2.362,.844,2.839,1.452,7,7)
        lock(a,3.37,31.392,-3.095,.819,2.289,1.331,46,-5)
    if i in (12,13,17):
        for s in (-1,1):
            b=h.joint('temple_'+str(s),s*2.91,28.999,-3.05)
            near=s>0
            lock(b,s*2.994,27.381,-3.084,.541,2.984,.854,4*s,0)
            if not near:
                lock(b,s*2.72,25.317,-2.844,.602,1.883,.738,s*8,19)
                continue
            lock(b,3.084,25.263,-3.24,.709,2.549,.853,4,9)
            lock(b,3.243,23.46,-3.327,.727,2.09,.76,19,1)
            lock(b,3.491,21.624,-3.277,.641,2.133,.671,-7,1)
            lock(b,3.386,20.224,-3.264,.54,1.247,.531,-9,2,ink='raven_trim')
            p.motion.append((b.name,(3.71,2.92,4.63),.18))


def bun(p,tied=C,scale=1,royal=False):
    h=p.head
    a=p.hair
    cx=.631
    y=34.147
    z=1.461
    for k in range(4):
        x=cx+(k-1.5)*1.113*scale
        lock(h,x,y+1.42*scale-.41*abs(x-cx),z+.493*scale,1.483*scale,3.092*scale,
             3.553*scale,8*(k-1.51),-23)
    lock(a,cx+.301,y+1.59*scale,z-1.31*scale,3.789*scale,1.19*scale,1.22*scale,3,-16)
    lock(a,cx+.17,y+2.392*scale,z+.327*scale,3.37*scale,1.223*scale,2.75*scale,4,9)
    bevel(h,tied,cx,y+.181,z,4.74*scale,1.016*scale,4.56*scale,rz=-4)
    if not royal:return
    lozenge(a,cx,34.419,z-2.582*scale,1.13*scale)
    for s,_ in SIDES:
        a.box(M,cx+1.102*scale*s,34.719,z-2.133*scale,.536*scale,1.454*scale,.79,rz=-s*25)
        a.box(RIM,cx+1.553*scale*s,34.243,z-1.77*scale,.58,.786,.76,rz=-s*36)
    a.box(M,3.06,34.232,z,3.315,.399,.439,rz=2)
    a.box(RIM,4.814,34.197,z,.59,.556,.63,rz=41)


def silk_stream(p,joint,name,points,material,w,d,amp):
    a=joint.joint(name,*points[0])
    for n,(start,end) in enumerate(zip(points,points[1:])):
        a.beam(material,start,end,w,d,lap=.33*w)
        if n%2==0:
            a.beam(SHADE if material==C else 'raven_trim',
                   (*start[:2],start[2]+d*.316),(*end[:2],end[2]+d*.316),w*1.095,d*.39,lap=.14*w)
    p.motion.append((a.name,amp,.29+.183*len(p.motion)))
    return a


def knot(p):
    bun(p,M,1,True)
    h=p.head
    silk_stream(p,h,'knot_tail',[(4.682,34.242,1.59),(5.113,33.002,2.356),
                (6.721,32.54,3.02),(7.914,31.63,3.454)],F,.386,.347,(5,7,8.1))
    silk_stream(p,h,'knot_tip',[(4.49,34.177,1.822),(4.412,33.191,2.763),
                (5.167,32.151,3.513),(5.316,31.01,3.968)],LINEN,.326,.29,(4,8,6.7))
    trailing(p)


def wing(a,x,y,z,s=1,size=1):
    for dx,dy,dz,w in ((4.29,2.57,.56,.911),(4.112,1.35,.03,.932),(3.261,.379,-.19,.814),
                      (2.152,-.212,-.33,.77)):
        plume(a,(x+s*.27*size,y,z),(x+s*dx*size,y+dy*size,z+dz*size),w*size)
    lozenge(a,x,y,z-.11,.77*size)


def long_tail(p):
    h=p.head
    a=p.hair
    b=crest(p)
    bevel(h,C,.718,33.254,2.417,4.187,1.731,4.319,rz=-19)
    bevel(a,M,1.541,33.791,.786,2.12,.62,1.784,rz=-27)
    feather(a,2.849,33.267,-1.629,1,size=1.038,diadem=True)
    plume(a,(2.842,33.176,-1.457),(3.498,35.335,-.641),.737)
    for n,z in enumerate((.629,2.698)):
        a.box(M,3.92,33.017,z,1.831,.512,.647,rz=-17)
        drop(p,h,'ear_tail_'+str(n),4.43,33.05,z,3.79+n*1.14)
    p.motion.append((b.name,(5.22,5.61,4.12),.19))
    silk_stream(p,b,'knot_tail',[(2.364,33.129,2.361),(3.967,31.421,2.329),(4.761,29.532,2.616),
              (7.793,27.657,2.517),(9.329,26.431,2.119)],C,.621,.469,(6.18,7.53,4.831))
    a=silk_stream(p,b,'knot_tip',[(3.554,33.353,4.314),(5.842,32.114,3.412),(8.627,29.373,3.694),
              (11.553,28.838,4.641),(12.243,27.651,4.996)],C,.428,.412,(5.74,4.83,6.4))
    drop(p,a,'tail_end',12.243,27.721,4.996,2.18)
