"""Sister Pella and the orchard bell. Measurements are sixteenths of a block.
The apron and Buttercup's blanket share the small five-petal stitch.
"""
from math import cos, pi, radians, sin
from carving import ring as R, cut, bands, strip, bevel
from folk_art import Person, S
from folk_motion import Motion, hold
from folk_windows import WOOL
from folk_window_cut import Fit, TEA, frame, panel, A, F, K, E, H, G, U, B, TOP, ELBOW, PALM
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
    H:'33161b 582218 79351f 994626 c86b39',
    E:'150e11 2a130f 542416 88461c c48642',
    U:'90523e b68159 d4a477 f1cda4 fde5c6',
    'dust':'806267 ac8e8a d8c5bf ebdcda fff2e5',
    'pinknose':'842629 c8554c e97666 fb9588 ffc3ab',
    'willow':'642b1c 954825 b26234 dc8842 ffaf50',
    'amber':'792a0a b85011 e3780b ffab14 ffd64d',
    'lip':'1f0a10 391010 551615 7e2720 a6422e',
}


def spectacles(p):
    # Slim rectangular brass half-glasses. The pupils look over the
    # bridge and the stems go behind both ears, under the plaits.
    a=p.head.joint('reading_glasses',0,25.19,0)
    for s in S:
        x=s*1.482
        for t in (-1,1):
            bevel(a,G,x,27.893+t*.413,-3.957,1.702,.125,.146,.138)
            bevel(a,G,x+t*.868,27.893,-3.958,.127,.883,.153,.178,rz=-t*4)
            bevel(a,'white',x+t*.803,28.334,-4.02,.212,.099,.133)
        strip(a,G,(s*2.32,28.115,-3.926),(s*3.328,28.273,-2.227),.134,.142)
        strip(a,G,(s*3.328,28.273,-2.227),(s*3.417,28.07,-1.421),.144,.144)
        strip(a,G,(s*.604,28.106,-3.959),(0,28.29,-4.047),.142,.138)
        strip(a,'dust',(s*2.683,28.006,-2.93),(s*2.34,27.968,-3.807),.112,.106)
        # A little curved brass drop sits below the lobe.
        x=s*3.664
        bevel(a,G,x,27.359,-1.871,.223,.437,.279)
        for t in (-1,1):
            bevel(a,G,x+t*.221,26.8,-1.899,.16,.559,.192)
            bevel(a,G,x,26.8+t*.297,-1.9,.542,.167,.211)


def bonnet(p):
    h=p.head
    # Drawstring gathering the hair into a soft roll, tucked behind
    # the crown. The coif runs all the way down to the nape.
    bands(h,'flax',R(26.716,6.775,3.65,1.201,0,2.094),
          R(29.39,10.421,5.79,1.787,0,2.883),
          R(32.764,10.734,7.291,2.327,0,2.235),
          R(34.693,8.38,6.44,2.17,0,1.779),
          R(35.744,5.469,4.55,1.466,0,1.906),rx=-9)
    for i in range(9):
        t=i*pi/8
        x,z=5.069*cos(t),3.202+2.204*sin(t)
        bands(h,U,R(28.234,2.028,1.773,.41,x*.806,z-.867),
              R(30.079,2.342,2.204,.562,x,z+.033),
              R(33.134,2.231,2.195,.613,x*.957,z-.072),
              R(35.346,1.531,1.618,.425,x*.572,z-1.46))
    # Angular arch. Each fold overlaps behind the next one. The dark
    # ribbon follows the same curve as the brim instead of piercing it.
    crown=((0,33.73),(2.012,33.35),(3.813,32.411),(4.791,30.49),(5.151,28.38),(4.679,27.142))
    for s in S:
        for i,((x,y),(u,v)) in enumerate(zip(crown,crown[1:])):
            for ink,z,d,w in ((U,-.769,5.2,1.42),(RIBBON,-2.388,.467,1.765),
                              ('pearl',-3.213,1.43,1.612),(U,-3.978,.47,1.459)):
                strip(h,ink,(s*u,v,z),(s*x,y,z),w,d,lap=.375)
        for i in range(4):
            x=3.241-i*.82
            y=30.004+(.497*i)
            strip(h,K,(s*x,y-.537,-3.046),(s*(x-.694),y+.431,-3.032),
                  1.032,1.436,lap=.31,north='curl')
            bevel(h,'dust',s*(x-.132),y-.161,-3.756,.534,.301,.192,rz=-s*32)
    # A loose braid over the right shoulder. Its tail and red tie use
    # a separate pivot below the ear so looking about cannot lift them
    # from the bodice.
    b=p.body.joint('plait',3.31,26.473,-1.122)
    knots=((3.29,26.686,-1.11),(3.784,25.783,-1.441),(3.814,25.217,-2.531),
           (3.402,24.46,-3.192),(2.931,23.762,-3.556),(2.758,23.076,-3.64))
    for i,((x,y,z),(u,v,w)) in enumerate(zip(knots,knots[1:])):
        for t in S:
            strip(b,K,(u+t*.388,v-.138,w),(x-t*.411,y+.261,z-.182*t),1.228,1.331,lap=.219,
                  north='curl')
    bevel(b,RIBBON,2.762,22.771,-3.679,1.499,.511,1.497)
    bands(b,K,R(20.678,.806,.774,.281,2.616,-3.861),R(21.448,1.552,1.258,.411,2.671,-3.799),
          R(22.557,1.113,.957,.287,2.763,-3.686),north='curl')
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
        bands(b,A,r(17.527,2.457,2.694),r(19.319,3.317,3.378),
              r(22.738,3.199,3.472),r(24.164,2.84,2.928),r(24.584,1.791,2.063))
        bands(b,U,R(21.483,3.817,5.488,1.189,x,.063,-s*.419),
              R(22.861,3.512,5.217,1.018,x,.025,-s*.414),
              R(24.591,2.613,3.87,.841,x-s*.569,.108,-s*.332),
              R(24.856,1.38,3.17,.579,x-s*1.117,0,-s*.214))
        cut(b,U,R(21.731,3.899,5.606,1.157,x,.063,-s*.409),
            R(22.757,3.716,5.477,1.046,x,.031,-s*.415),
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


def dress(p,f):
    # Three different hems let one glimpse the underskirt as she walks.
    skirt(p,f,U,2.44,14.326,10.016,top=11.296,depth=8.069,band=7.361,folds=12)
    skirt(p,f,OLD,4.064,14.361,10.538,top=11.416,depth=8.297,band=10.12,folds=10)
    skirt(p,f,A,5.448,14.212,10.977,top=7.012,depth=4.709,folds=12)
    b=p.skirt
    bands(b,U,R(17.912,7.427,5.224,1.556),R(18.273,7.241,5.096,1.562),
          R(19.202,7.126,5.167,1.721),R(19.419,7.26,5.292,1.631))
    cut(b,'flax',R(18.303,7.395,5.22,1.571),R(18.538,7.369,5.244,1.542))
    panel(b,U,(0,6.721,-5.836,6.674),(0,12.301,-4.534,5.494),d=.225,face='orchard')
    panel(b,U,(0,12.291,-4.534,5.494),(0,18.142,-2.598,4.119),d=.238,face='loft')
    for s in S:
        panel(b,RIBBON,(s*2.623,12.249,-4.543,.249),(s*1.917,18.201,-2.611,.209),
              d=.286,face='braid')
        panel(b,U,(s*3.584,7.627,-5.23,1.491),(s*2.18,18.121,-2.219,1.016),d=.299)
        panel(b,U,(s*4.498,8.627,-4.608,1.598),(s*2.619,18.129,-1.792,1.013),d=.427)
        panel(b,'pearl',(s*4.559,8.93,-4.776,1.593),(s*4.374,10.115,-4.439,1.482),
              d=.394,face='rose_border')
        panel(b,'flax',(s*1.711,12.293,-4.511,.181),(s*1.125,18.139,-2.676,.397),d=.327)


def basket(p,f):
    # A loop hooked at the elbow, with gravity relative to the carried
    # wrist. The jar shouldn't follow the turn of her knuckles.
    x=f.shoulder
    y=ELBOW-1.009
    a=p.fore[1].joint('willow',x,y,0)
    x+=2.086
    z=-3.964
    for s in S:
        points=((x-2.151,y+1.638,.067),(x-1.422+s*2.237,y+.307,z*.29),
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
    for i in range(16):
        t=(i+.23)*2*pi/16
        dx,dz=cos(t),sin(t)
        strip(a,'willow' if i%2 else HONEY,(x+dx*2.666,y-3.418,z+dz*2.101),
              (x+dx*3.424,y-.039,z+dz*2.601),.442,.481)
    cut(a,'willow',r(-.496,6.897),r(.093,7.024))
    cut(a,F,r(-.157,7.065),r(.154,7.014))
    # Glazed honey jar with a tied cloth lid.
    x-=.776
    z-=.629
    def g(d,w):return R(y+d,w,w,w*.271,x,z)
    bands(a,'amber',g(-.363,2.427),g(.741,2.64),g(1.255,1.963),g(1.486,1.746))
    bevel(a,'white',x+.824,y+.647,z-1.097,.223,.642,.124)
    bands(a,U,g(1.066,2.739),g(1.668,2.05),g(2.011,2.343),g(2.229,2.016))
    cut(a,B,g(1.498,2.351),g(1.708,2.324))
    for i in range(8):
        t=i*pi/4
        bevel(a,U,x+cos(t)*1.114,y+1.236,z+sin(t)*1.111,.624,.645,.614,rz=16*cos(t))
    x+=2.479
    z+=.295
    strip(a,'amber',(x-.631,y-.539,z),(x+.336,y+1.196,z),1.114,1.023,end=(1.377,1.329))
    for j in range(3):
        strip(a,'seaweed',(x+.294,y+1.057,z),(x+.624+j*.512,y+2.681-j*.261,z+j*.316),
              .32,.382,end=(.621,.502))


def dipper(p,f):
    a=p.grip[-1]
    # Close fingers around the shaft. Point of attachment to the left
    # palm is kept inside the grip through the full stirring motion.
    x=-f.shoulder
    z=-.829
    y=PALM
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
    # narrow angle to put the spoon by her temple, well clear of the brim.
    r=hold(17,68,16,reach=28,swing=24,out=19)
    l=hold(27,111,-4,reach=-13,out=21,roll=-24)
    p.motion=[('plait',(2.7,1.8,2.1),.48),('drip',(1.036,.8,1.6),.37)]
    m=Motion(p,r,l,step=12,free=0,look=(-3,-6,2),greet='nod',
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
    portrait(p,f,coif=False)
    spectacles(p)
    bonnet(p)
    shoes(p,f)
    bodice(p,f)
    dress(p,f)
    basket(p,f)
    dipper(p,f)
    gestures(p)
    return p.rig


def write(g):
    pella().write(g)
    buttercup().write(g)
