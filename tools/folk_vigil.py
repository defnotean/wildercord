"""Sister Pella and the orchard bell. Measurements are sixteenths of a block.
The apron and Buttercup's blanket share the small five-petal stitch.
"""
from math import cos, pi, radians, sin
from carving import ring as R, cut, bands, strip, bevel
from folk_art import Person, S
from folk_motion import Motion, hold
from folk_windows import WOOL
from folk_window_cut import Fit, TEA, X, frame, panel, A, F, K, E, H, G, U, B, TOP, ELBOW, PALM
from folk_window_feet import shoes
from folk_window_head import portrait
from folk_window_seams import skirt, chart
from folk_window_tailor import hand
from sect_anatomy import swatch
from orchard_sow import buttercup

RIBBON='berryred'
OLD='wineberry'
HONEY='marigold'
PALETTE={
    **WOOL,
    K:'544449 85717a bda7a6 e0d4d0 fff4e2',
    A:'490f16 721822 9d2628 bf372d e15c3b',
    OLD:'320c17 511019 7e191c 981d25 ca3426',
    F:'984427 bd7743 e19e58 f5bd6b fdd892',
    H:'431c1e 692818 984324 b3562e db8050',
    E:'150e11 2a130f 542416 88461c c48642',
    U:'a36549 c7956c e2b188 f5d1a9 ffebca',
    'dust':'806267 ac8e8a d8c5bf ebdcda fff2e5',
    'pinknose':'842629 c8554c e97666 fb9588 ffc3ab',
    'willow':'642b1c 954825 b26234 dc8842 ffaf50',
    'amber':'792a0a b85011 e3780b ffab14 ffd64d',
    'lip':'1f0a10 391010 551615 7e2720 a6422e',
    'rouge':'672424 953521 b4472c c45735 d86841',
    'peach':'92301c b24128 d56240 ea8058 f29673',
    'cranberry':'571417 831622 a72125 bc362b e45539',
    'clove':'4b271b 723418 954823 bb662a e29647',
    'silver_lock':'956d65 bfa099 e3c8bb f5e6d8 fff7ea',
}


def smile(p):
    # The heavier lower lip and upturned corners are all carried by the
    # resting mouth. They disappear together when the spoken rig takes over.
    a=p.mouth
    a.boxes.clear()
    bevel(a,'peach',0,26.874,-3.417,1.116,.309,.279)
    bevel(a,'lip',0,26.962,-3.526,.994,.144,.194)
    for s in S:
        strip(a,'lip',(s*.49,26.963,-3.496),(s*1.047,27.089,-3.447),.124,.187)
        strip(a,'lip',(s*1.015,27.079,-3.451),(s*1.307,27.332,-3.475),.113,.157)
        bevel(a,'lip',s*1.275,27.274,-3.459,.149,.266,.167,rz=s*11)
        # Broad, softly stepped cheeks under the lower edge of the frames.
        b=p.face
        bands(b,H,R(26.889,.661,.394,.087,s*1.943,-2.971),
              R(27.196,1.443,.624,.162,s*1.963,-3.071),
              R(27.652,1.594,.561,.156,s*2.011,-3.101))
        bevel(b,'rouge',s*2.164,27.307,-3.374,.769,.233,.142,rz=s*6)
        bevel(b,'rouge',s*1.795,27.193,-3.374,.281,.158,.112)
        bevel(b,H,s*2.182,27.38,-3.459,.177,.119,.082)
        strip(b,'silver_lock',(s*.764,29.543,-3.716),(s*1.551,29.719,-3.715),
              .267,.186,end=(.345,.155))
        strip(b,'silver_lock',(s*1.51,29.72,-3.709),(s*2.208,29.499,-3.648),
              .352,.244,end=(.164,.131))
        # A small second catchlight in each lower iris moves with the lids.
        p.rig.joints['still_eyes'].box('white',s*1.597,28.214,-3.596,.103,.122,.089)


def spectacles(p):
    # Slim rectangular brass half-glasses. The pupils look over the
    # bridge and the stems go behind both ears, under the plaits.
    a=p.head.joint('reading_glasses',0,25.19,0)
    for s in S:
        x=s*1.428
        # Leave both pupils over the top wire, even on a downward glance.
        for t in (-1,1):
            bevel(a,G,x,27.69+t*.316,-3.992,1.593,.124,.166,.122)
            bevel(a,G,x+t*.796,27.69,-3.993,.122,.699,.158,.158,rz=-t*4)
            bevel(a,'white',x+t*.741,28.015,-4.061,.189,.076,.122)
        strip(a,G,(s*2.213,27.963,-3.984),(s*3.316,28.24,-2.234),.138,.142)
        strip(a,G,(s*3.316,28.24,-2.234),(s*3.417,28.07,-1.421),.144,.144)
        strip(a,G,(s*.614,27.839,-3.998),(s*.273,27.999,-4.078),.128,.144)
        strip(a,G,(s*.273,27.999,-4.078),(0,28.008,-4.082),.128,.144)
        strip(a,'dust',(s*2.683,27.936,-2.93),(s*2.34,27.827,-3.824),.112,.106)
        # A little curved brass drop sits below the lobe.
        x=s*3.628
        bevel(a,G,x,27.277,-2.351,.236,.554,.361)
        bevel(a,'amber',x,27.122,-2.457,.268,.274,.282)
        for t in (-1,1):
            bevel(a,G,x+t*.239,26.677,-2.415,.174,.648,.235)
            bevel(a,G,x,26.677+t*.323,-2.418,.627,.185,.237)


def bonnet(p):
    h=p.head
    # High gathered crown with two smaller folds falling towards the
    # nape. Keep the face opening fixed while lifting the back of the cap.
    bands(h,'flax',R(26.716,6.775,3.65,1.201,0,2.094),
          R(29.39,10.421,5.79,1.787,0,2.883),
          R(33.041,10.497,7.08,2.227,0,2.594),
          R(35.164,8.47,6.63,1.85,0,2.596),
          R(36.596,6.291,5.043,1.171,0,2.985),rx=-5)
    bands(h,U,R(35.454,6.973,4.854,1.39,0,2.661),
          R(36.812,5.633,4.011,1.194,0,2.779),
          R(37.059,4.673,3.214,.985,0,2.591))
    for i in range(9):
        t=i*pi/8
        x,z=5.069*cos(t),3.202+2.204*sin(t)
        bands(h,U,R(28.234,2.028,1.773,.41,x*.806,z-.867),
              R(30.079,2.342,2.204,.562,x,z+.033),
              R(33.479,2.131,2.275,.613,x*.938,z+.036),
              R(35.816,1.733,1.874,.393,x*.732,z-.651),
              R(36.372,1.236,1.411,.322,x*.515,z-1.041))
    # Two turned-back edges above each ear break the round cap into
    # three overlapping linen folds. Their high points recede at the nape.
    for s in S:
        for i in range(3):
            y=28.942+i*2.047
            x=s*(5.198-i*.562)
            z=.969+i*.942
            bands(h,'flax',R(y-.877,1.126,2.854,.312,x*.871,z-.588),
                  R(y-.332,1.657,4.038,.371,x,z),
                  R(y+1.81,1.628,3.761,.431,x*.81,z+.394),
                  R(y+2.607,.986,2.727,.32,x*.647,z+.492))
            strip(h,U,(x*1.084,y-.411,z-1.613),
                  (x*.925,y+1.858,z-1.344),.524,.799,end=(.69,.473))
    # The centre is gently flattened by the drawstring. The narrower
    # outermost fold tucks behind the ear where the braid emerges.
    crown=((0,33.94),(1.497,33.747),(2.861,33.195),(3.832,32.101),
           (4.339,30.606),(4.596,29.179),(4.488,27.823))
    for s in S:
        for i,((x,y),(u,v)) in enumerate(zip(crown,crown[1:])):
            tuck=.079*max(i-1,0)
            for ink,z,d,w in ((U,-.586,5.132,1.019),('cranberry',-2.48,.496,1.472),
                              ('pearl',-3.287,1.095,1.148),(U,-3.979,.424,1.134),
                              ('flax',-4.163,.176,.886)):
                # Small depth differences keep the layered hems apart in
                # profile when the lantern moves across the fabric.
                front=z+tuck
                strip(h,ink,(s*u,v,front+.033),(s*x,y,front),w,d,lap=.197)
            # A narrow visible stripe folds back over the top of the brim.
            # The join is under a square tab, above the centre curl.
            a=.48
            vx,vy=u-x,v-y
            n=(vx*vx+vy*vy)**.5
            dx,dy=-vy*a/n,vx*a/n
            strip(h,'cranberry',(s*(u+dx),v+dy,-2.675+tuck),
                  (s*(x+dx),y+dy,-2.683+tuck),.256,.375,lap=.213)
        for i,(x,y) in enumerate(((3.233,29.832),(2.722,30.421),(1.922,30.918),(.995,31.185),(.304,31.211))):
            # Several short curls, with the silver streak on each turn.
            bevel(h,K,s*x,y+.247,-3.029,1.461,1.604,1.407,.316,rz=-s*(31-4*i),north='curl')
            bevel(h,'silver_lock',s*(x-.095),y+.018,-3.673,.992,.721,.482,.241,rz=-s*(36-i*6))
            bevel(h,'pearl',s*(x-.226),y+.163,-3.905,.359,.198,.131,rz=-s*(28-i*5))
            bevel(h,'dust',s*(x+.195),y-.226,-3.727,.297,.261,.191,rz=-s*14)
        for i in (0,1):
            bevel(h,K,s*(3.371+i*.181),29.091-i*.393,-2.584,1.219,1.361,1.484,.327,
                  ry=13*s,rz=-s*19,north='curl')
    bevel(h,'flax',0,34.516,-2.184,1.673,.576,1.271,.22,rx=-8)
    bevel(h,'cranberry',0,34.646,-2.688,1.42,.179,.362,.154)
    # A loose braid over the right shoulder. Its tail and red tie use
    # a separate pivot below the ear so looking about cannot lift them
    # from the bodice.
    b=p.body.joint('plait',3.31,26.473,-1.122)
    knots=((3.29,26.686,-1.11),(3.784,25.783,-1.441),(3.814,25.217,-2.531),
           (3.296,24.46,-3.384),(2.76,23.762,-3.693),(2.491,23.076,-3.728))
    for i,((x,y,z),(u,v,w)) in enumerate(zip(knots,knots[1:])):
        for t in S:
            strip(b,'silver_lock' if t==(-1)**i else K,(u+t*.388,v-.138,w),(x-t*.411,y+.261,z-.182*t),1.228,1.331,lap=.219,
                  north='curl')
    bevel(b,RIBBON,2.539,22.713,-3.816,1.557,.511,1.531)
    bands(b,K,R(20.678,.806,.774,.281,2.616,-3.861),R(21.448,1.552,1.258,.411,2.671,-3.799),
          R(22.557,1.113,.957,.287,2.555,-3.821),north='curl')
    for i in (-1,0,1):
        bevel(b,'dust',2.629+i*.37,21.398-abs(i)*.041,-4.366,.323,1.1-.29*abs(i),.364,rz=-i*9)


def embroidery(p):
    chart(p,'rose_border',(
        ' w    v      w    v      w    v',
        '   p       p       p       p  ',
        '  prp     prp     prp     prp ',
        'rrrprrrrrrrprrrrrrrprrrrrrrprr',
        '  prp     prp     prp     prp ',
        '   p       p       p       p  ',
        'q    q     q     q      q    q',
    ))
    # A chart on the broad lower panel. Small gathers and the two
    # returns are separate solids which curve back round the hip.
    rows=(
        '            ',
        '       f    ',
        '        s   ',
        '      p     ',
        '     prp    ',
        '    pr2rp   ',
        '     prp    ',
        '   l  p f   ',
        '   fl lls   ',
        '    lss     ',
        '      l  ff ',
        '   f  s fll ',
        '   fl slss  ',
        '    sls     ',
        '      l     ',
        '   s  l f   ',
        '   lllslf   ',
        '     ssl    ',
        '      sl    ',
        '   fl  sl s ',
        '    ll  sll ',
        '      sl sl ',
        '        ls  ',
        '      l  ssl',
        '       lllss',
        '            ',
    )
    pig=(
        '   mmmmmmm   ',
        '  mtttttttm  ',
        ' mtttttttttm ',
        'mttto ttto tm',
        'mttto ttto tm',
        'mttto ttto tm',
        ' mtttttttttm ',
        '  mtttttttm  ',
        '   mmmmmmm   ')
    def sample(x,y):
        if x in (0,1,36,37) or y in (27,28):return RIBBON,2+(x+y)%2
        if 12<=x<=24 and 13<=y<=21:
            c=pig[y-13][x-12]
            if c=='m':return 'pinknose',1
            if c in ('t',' '):return 'pinknose',3
            if c=='o':return RIBBON,1
        if y<len(rows) and min(x,37-x)<12:
            c=rows[y][min(x,37-x)]
            if c=='f':return 'shamrock',3
            if c in ('l','s'):return 'seaweed',2+(c=='l')
            if c in ('r','p'):return 'ruby',2+(c=='p')
            if c=='2':return HONEY,3
        return U,2 if (x//2*13+y//3*7)%23==0 or y==31 else 3+int((x+y//3*7)%23==5)
    p.rig.texture('orchard',38,32,sample)
    swatch(p,'braid',RIBBON,('22123','33223','22322','12221','22223','12221','33223','22122'))


def bodice(p,f):
    a=p.body
    bands(a,A,R(14.72,7.41,5.032,1.549),R(18.812,6.579,4.584,1.491,0,-.144),
          R(20.974,8.023,5.311,1.449,0,-.391),R(22.313,8.026,5.166,1.507,0,-.396),
          R(23.706,7.631,4.87,1.581,0,-.143),R(24.471,5.346,4.381,1.465))
    for s in S:
        panel(a,OLD,(s*1.757,18.907,-2.284,.141),(s*2.126,21.788,-2.928,.216),d=.334)
    panel(a,OLD,(0,18.94,-2.568,.747),(0,21.062,-3.193,.776),d=.283)
    panel(a,OLD,(0,21.032,-3.182,.779),(0,23.161,-2.988,.727),d=.267)
    for y,z in ((19.673,-2.934),(20.628,-3.227),(21.576,-3.319)):
        bevel(a,F,-.017,y,z,.342,.273,.237)
    # Two linen capes meet at the clasp. The scallops follow the
    # shoulders through a lift of the basket or dipper.
    bands(a,U,R(23.107,9.047,5.97,1.871),R(24.401,7.328,5.23,1.693),
          R(24.979,4.104,3.826,1.281),R(25.145,3.279,3.287,1.047))
    for s,suffix in ((1,'right'),(-1,'left')):
        strip(a,U,(s*.116,22.659,-3.314),(s*2.488,24.254,-2.2),.975,.625)
        strip(a,'pearl',(s*.169,22.593,-3.595),(s*2.324,24.08,-2.581),.219,.241)
        x=f.shoulder*s
        b=p.arms[s]
        def r(y,w,d,z=0):return R(y,w,d,min(w,d)*.285,x,z)
        bands(b,A,r(17.527,2.457,2.694),r(19.319,3.067,3.26),
              r(22.472,3.038,3.31),r(23.581,2.385,2.619),r(24.007,1.345,1.72))
        bands(b,U,R(21.483,3.415,5.016,1.046,x-s*.133,.063,-s*.419),
              R(22.861,3.238,4.888,.934,x-s*.173,.025,-s*.414),
              R(24.537,2.622,3.979,.841,x-s*.421,.094,-s*.314),
              R(24.856,1.38,3.17,.579,x-s*1.117,0,-s*.214))
        cut(b,U,R(21.731,3.501,5.126,1.023,x-s*.133,.063,-s*.409),
            R(22.757,3.437,5.085,1.017,x-s*.16,.031,-s*.415),
            north='rose_border',south='rose_border',east='rose_border',west='rose_border')
        hand(p,f,s,suffix,2.076)
        b=p.fore[s]
        bands(b,A,r(15.203,2.78,2.881,-.193),r(16.759,2.907,3.045,-.085),
              r(18.58,3.201,3.42),r(19.584,2.216,2.484))
        cut(b,U,r(14.814,2.49,2.732,-.187),r(15.931,2.963,3.242,-.111))
        cut(b,'pearl',r(15.067,2.696,3.018,-.185),r(15.388,2.819,3.092,-.164))
    bevel(a,G,0,22.818,-3.474,1.774,1.731,.413,.136,rz=7)
    bevel(a,RIBBON,0,22.834,-3.676,1.467,1.427,.249,.131,rz=7)
    for i in range(5):
        t=2*pi*i/5-.113
        bevel(a,'pearl',.383*sin(t),22.829+.383*cos(t),-3.829,.343,.326,.166)
    bevel(a,'ruby',0,22.831,-3.936,.361,.341,.159)


def pleats(b,ink,low,w,d,length,folds,light):
    # Each pressed fold has a broad light face, a deep turned edge and
    # its own hem height. Break the silhouette right through to the back.
    for i in range(folds):
        v=2*pi*(i+.42)/folds
        co,si=cos(v),sin(v)
        x=w*.468*co*(1+.13*(1-abs(co)))
        z=d*.475*si*(1+.101*abs(co))
        size=pi*(w*abs(si)+d*abs(co))*.874/folds
        y=low-.091+.207*sin(5*v)+.11*cos(11*v)
        lean=.164*sin(3*v)
        cut(b,light if i%4==1 else ink,
            R(y,size,.878,.102,x,z,lean),
            R(y+length,size*.698,.449,.076,x,z-length*.206,lean*.31),
            ry=90-v*180/pi,pivot=(x,y,z))
        # The shadow sits on the recessed return of the fold.
        cut(b,ink,R(y+.058,.238,.911,.078,x+si*.419*size,z-co*.419*size),
            R(y+length-.128,.193,.428,.065,x+si*.298*size,z-co*.298*size-length*.189),
            ry=90-v*180/pi,pivot=(x,y,z))


def dress(p,f):
    # Three different hems let one glimpse the underskirt as she walks.
    skirt(p,f,U,3.038,14.526,9.729,top=10.664,depth=7.426,band=7.883,folds=11)
    skirt(p,f,OLD,4.971,14.129,10.142,top=10.983,depth=7.859,band=10.676,folds=11)
    skirt(p,f,A,6.592,13.977,10.619,top=7.012,depth=4.709,folds=10)
    b=p.skirt
    pleats(b,U,2.926,14.526,9.729,2.237,20,'pearl')
    pleats(b,OLD,4.863,14.129,10.142,2.372,18,A)
    pleats(b,A,6.574,14.061,10.619,3.469,16,RIBBON)
    bands(b,U,R(17.912,7.427,5.224,1.556),R(18.273,7.241,5.096,1.562),
          R(19.202,7.126,5.167,1.721),R(19.419,7.26,5.292,1.631))
    cut(b,'flax',R(18.303,7.395,5.22,1.571),R(18.538,7.369,5.244,1.542))
    panel(b,U,(0,7.943,-5.609,6.412),(0,12.301,-4.534,5.494),d=.225,face='orchard')
    panel(b,U,(0,12.291,-4.534,5.494),(0,18.142,-2.598,4.119),d=.238,face='loft')
    for s in S:
        panel(b,RIBBON,(s*2.623,12.249,-4.543,.249),(s*1.917,18.201,-2.611,.209),
              d=.286,face='braid')
        panel(b,U,(s*3.586,8.494,-5.116,1.417),(s*2.18,18.121,-2.219,1.016),d=.299)
        panel(b,U,(s*4.498,8.821,-4.625,1.512),(s*2.619,18.129,-1.792,1.013),d=.427)
        panel(b,'pearl',(s*4.559,8.93,-4.776,1.593),(s*4.374,10.115,-4.439,1.482),
              d=.394,face='rose_border')
        panel(b,'flax',(s*1.711,12.293,-4.511,.181),(s*1.125,18.139,-2.676,.397),d=.327)


def basket(p,f):
    # A loop hooked at the elbow, with gravity relative to the carried
    # wrist. The jar shouldn't follow the turn of her knuckles.
    x=f.shoulder
    y=ELBOW-1.009
    a=p.fore[1].joint('willow',x,y,0)
    x+=1.818
    z=-4.251
    for s in S:
        points=((x-1.883,y+1.638,.067),(x-1.422+s*2.237,y+.307,z*.29),
                (x-.518+s*2.792,y-1.109,z*.699),
                (x+s*2.914,y-2.13,z),(x+s*3.069,y-5.827,z))
        for lo,hi in zip(points,points[1:]):
            strip(a,'willow',lo,hi,.603,.488,lap=.131)
            strip(a,F,(lo[0],lo[1],lo[2]-.139),(hi[0],hi[1],hi[2]-.139),.482,.312)
    # Alternate a pale binding with the red horizontal weft. Wedges at
    # the corners make the bottom narrower than the opening.
    y-=5.131
    def r(d,w):return R(y+d,w,w*.759,w*.242,x,z)
    bands(a,'willow',r(-3.691,4.421),r(-3.212,5.497),r(-.314,6.484),r(0,6.517))
    for i in range(5):
        q=-3.003+.602*i
        w=5.769+.273*i
        cut(a,(F,'willow',RIBBON,'willow',F)[i],r(q,w),r(q+.439,w+.033))
    # Pass the red reed in front of alternating uprights. Leave the
    # dark course visible between them and stitch the pale rim.
    for i in range(24):
        t=(i+.23)*2*pi/24
        dx,dz=cos(t),sin(t)
        for v,w in ((-2.442,3.115),(-1.714,3.211),(-.978,3.347)):
            if (i+int(-v*2.8))%2==0:continue
            bevel(a,RIBBON if v==-1.714 else 'clove',x+dx*w,y+v,z+dz*w*.767,
                  .866,.464,.417,.133,ry=90-t*180/pi)
        bevel(a,'clove' if i%3 else F,x+dx*3.416,y-.164,z+dz*2.661,
              .728,.546,.399,.191,ry=90-t*180/pi)
    for i in range(16):
        t=(i+.23)*2*pi/16
        dx,dz=cos(t),sin(t)
        strip(a,'willow' if i%2 else 'clove',(x+dx*2.666,y-3.418,z+dz*2.101),
              (x+dx*3.424,y-.039,z+dz*2.601),.442,.481)
    cut(a,'willow',r(-.496,6.897),r(.093,7.024))
    cut(a,F,r(-.157,7.065),r(.154,7.014))
    # Glazed honey jar with a tied cloth lid.
    x-=.776
    z-=.629
    def g(d,w):return R(y+d,w,w,w*.271,x,z)
    bands(a,'amber',g(-.363,2.427),g(.892,2.754),g(1.417,1.969),g(1.566,1.746))
    cut(a,F,g(.356,2.697),g(.479,2.714))
    cut(a,'willow',g(1.028,2.716),g(1.147,2.596))
    bevel(a,'white',x+.824,y+.647,z-1.097,.223,.642,.124)
    bands(a,U,g(1.066,2.739),g(1.668,2.05),g(2.011,2.343),g(2.229,2.016))
    cut(a,B,g(1.498,2.351),g(1.708,2.324))
    for i in range(8):
        t=i*pi/4
        bevel(a,U,x+cos(t)*1.114,y+1.236,z+sin(t)*1.111,.624,.645,.614,rz=16*cos(t))
    x+=2.479
    z+=.295
    strip(a,'amber',(x-.631,y-.539,z),(x+.336,y+1.196,z),1.114,1.023,end=(1.377,1.329))
    for j in range(5):
        u=(j-2)*.608
        strip(a,'seaweed' if j%2 else 'shamrock',(x+.274,y+1.008,z),
              (x+.911+u,y+3.364-abs(u)*.71,z+.355*sin(j*4)),.285,.391,end=(.562,.551))


def dipper(p,f):
    a=p.grip[-1]
    # Close fingers around the shaft. Point of attachment to the left
    # palm is kept inside the grip through the full stirring motion.
    x=-f.shoulder
    z=-.829
    y=PALM
    # Put the wrapping fingers in the staff's local frame. A turn of
    # the forearm alone cannot preserve contact with a rotating dipper.
    p.rig.joints['static_fingers_left'].boxes.clear()
    for i in range(4):
        v=y+.711-.428*i
        bevel(a,H,x-.267,v,z-.324,.62,.426,.72,rz=-9)
        strip(a,H,(x-.327,v-.038,z-.471),(x+.289,v-.142,z-.457),.392,.409,lap=.176)
        bevel(a,H,x+.34,v-.122,z-.303,.341,.406,.391,rx=14)
    strip(a,H,(x+.713,y+.25,z+.502),(x+.359,y+.83,z-.033),.639,.614)
    bevel(a,H,x+.282,y+.677,z-.256,.472,.596,.516,rz=18)
    def r(d,w):return R(y+d,w,w,w*.287,x,z)
    bands(a,'saddle',r(-1.883,.482),r(-1.706,.681),r(.358,.578),r(3.839,.429),r(4.751,.632))
    bands(a,'willow',r(3.064,1.208),r(3.728,1.559),r(4.887,1.542),r(5.349,1.061))
    for i,w in enumerate((1.667,1.977,2.066,1.952,1.562)):
        t=3.083+i*.498
        cut(a,'amber' if i%2==0 else F,r(t,w*.967),r(t+.317,w))
    # A drop stretches when she turns the dipper over.
    b=a.joint('drip',x-.881,y+4.205,z-.248)
    cut(b,'amber',R(y+2.168,.234,.241,.058,x-1.113,z-.252),
         R(y+4.157,.174,.174,.074,x-.879,z-.252))
    bevel(b,G,x-1.124,y+2.21,z-.242,.418,.517,.377)
    bevel(b,'white',x-1.263,y+2.267,z-.41,.117,.183,.098)


def gestures(p):
    # Her palm rests in front of the knot. The other elbow holds a
    # narrow angle to put the dipper by her temple, well clear of the brim.
    r=hold(16,69,17,reach=26,swing=23,out=16)
    l=hold(23,109,-4,reach=-11,out=15,roll=-22)
    p.motion=[('plait',(2.7,1.8,2.1),.48),('drip',(1.036,.8,1.6),.37)]
    m=Motion(p,r,l,step=12,free=0,look=(2,-4,-3),greet='nod',
             breath=4.73,pace=1.257,phase=.34,torso=(-1,-2,0))
    a=m.work(5.78)
    m.turn(a,'body',{.18:(-7,3,1),.36:(-9,7,3),.47:(-6,1,0),.64:(-8,-4,3),.86:(-3,-3,0)})
    m.turn(a,'head',{.09:(-9,3,1),.29:(-21,12,3),.45:(-12,9,4),.56:(-7,16,2),
                     .67:(2,-9,-4),.78:(1,-11,-3),.88:(-3,-5,0)})
    m.arms(a,-1,{.11:hold(19,96,16,out=12,roll=-6),.21:hold(36,49,56,out=5,reach=22,swing=11,roll=18),
                 .29:hold(47,36,61,out=6,reach=22,swing=12,roll=24),
                 .36:hold(39,51,51,out=7,reach=22,swing=12,roll=22),
                 .49:hold(37,79,4,reach=8,out=11,roll=-4),
                 .62:hold(38,98,7,reach=-3,out=12,roll=-21),
                 .76:hold(34,102,-3,reach=-3,out=16,roll=-27),
                 .84:hold(19,106,3,out=18,roll=-22)})
    lift={.16:hold(23,74,23,reach=21,out=18,swing=19),
          .32:hold(31,68,25,reach=19,out=16,swing=18),
          .43:hold(29,64,24,reach=17,out=18,swing=22),
          .59:hold(11,68,14,reach=27,out=22,swing=24),
          .86:hold(15,65,17,reach=27,out=19,swing=23)}
    m.arms(a,1,lift)
    m.soften(a)
    # Counter-rotate the handle at the forearm pivot. As she walks
    # the jar swings through a very shallow arc against the cloth.
    def steady(pose):
        (u,reach,out),(elbow,swing,_),_=pose
        return hold(u,elbow,2,reach=reach,out=out,swing=swing,turn=-6,roll=-2)[2]
    for key,clip in p.rig.clips.items():
        if clip==a:
            clip.rot('willow',{0:steady(r),1:steady(r),**{t:steady(pose) for t,pose in lift.items()}})
        else:
            clip.sway('willow',(4.6,1.3,2.2) if key.endswith('walk') else (1.7,1.5,1.4),.16,steady(r))


def pella():
    f=Fit(TEA,True)
    f.band=18.661
    p=Person('sister_pella',7,K,A,A,B,eye=E,age=True,face=13,bald=True,dyes=PALETTE)
    frame(p,f)
    embroidery(p)
    # Broad cheek pads taper to a small chin above the neck. Keep the
    # speaking and resting sockets centred on the same eyes and lips.
    portrait(p,f,coif=False,chin_line=(
        R(25.907,3.056,3.583,.719,0,-.606),
        R(26.131,4.641,4.882,.819,0,-.554),
        R(26.621,5.858,5.637,.981,0,-.461)))
    smile(p)
    spectacles(p)
    bonnet(p)
    shoes(p,f)
    for s,side in ((1,'right'),(-1,'left')):
        boot=p.rig.joints['foot_'+side]
        bevel(boot,'clove',s*X,1.041,-2.279,2.187,.829,1.958,.16,rx=4)
        strip(boot,'saddle',(s*X-.934,1.39,-2.124),(s*X+.934,1.39,-2.124),.157,.529)
    bodice(p,f)
    dress(p,f)
    basket(p,f)
    dipper(p,f)
    gestures(p)
    return p.rig


def write(g):
    pella().write(g)
    buttercup().write(g)
