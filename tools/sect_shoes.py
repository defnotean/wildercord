"""School footwear. A planted heel, a shallow arch, and a flexible forefoot.

The rest solver measures the rear heel and toe binding under the folded
leg. Keep both bearing surfaces fixed while carving the uppers. Metal
work is set into the tongue, clear of the rolling edge of the toe.
"""
from carving import ring as R, bands, bevel, cut, strip
from sect_anatomy import HIP
from sect_art import C, M


def sole(a,x,w,ink,heel,toe,h,r):
    """Split the heel from the tread, leaving space below the arch."""
    cut(a,ink,R(0,w,heel-.173,r,x,(heel+.173)/2),
        R(h,w+.018,heel-.088,r*.861,x,(heel+.088)/2))
    cut(a,ink,R(0,w,toe-.679,r,x,-(toe+.679)/2),
        R(h,w+.027,toe-.568,r*.908,x,-(toe+.568)/2))
    cut(a,ink,R(h*.37,w-.442,1.883,.269,x,-.286),
        R(h+.093,w-.156,2.63,.311,x,-.191))


def shoe(p,s,width=1.06):
    name=p.role
    a=p.rig.joints['foot_'+('right' if s>0 else 'left')]
    x=HIP*s
    sole(a,x,3.08*width,'sole',1.585,2.645,.46,.47)
    cut(a,'clog',R(.46,3.12*width,4.28,.41,x,-.53),R(.63,3.03*width,4.18,.42,x,-.53))
    if name=='angler':
        sandals(a,x,s)
        return

    # Tongue height, toe spread, toe rise, taper, lining, leather, strap.
    rise,spread,lift,taper,lining,leather,tie={
        'copyist':   (1.806,2.656,1.174,.572,'rice','clog','laces'),
        'orchard':   (1.937,2.974,1.257,.442,'laces','glove','solewrap'),
        'sprinter':  (1.751,2.811,1.13,.489,'laces','clog','solewrap'),
        'votary':    (1.927,2.873,1.283,.417,'rice','glove','laces'),
        'runner':    (1.773,2.717,1.181,.463,'solewrap','clog','glove'),
        'sleeper':   (2.009,2.863,1.316,.563,'rice','bead','clog'),
        'dancer':    (1.74,2.674,1.141,.668,'silkshade','sable',C),
        'herbalist': (1.893,2.847,1.259,.492,'solewrap','clog','glove'),
        'wanderer':  (1.952,2.901,1.249,.437,'laces' if s<0 else 'solewrap','glove','clog'),
        'reader':    (1.832,2.708,1.19,.532,'rice','sable','glove')
    }[name]
    w=spread*width
    # The last is asymmetric at the inner toe. Turn the facets down to
    # the front edge of the tread, and pull the upper in at the heel.
    tip=x-s*.074
    bands(a,leather,R(.577,3.01*width,2.796,.438,x,-1.121),
          R(.979,w,2.612,taper,tip,-1.203),
          R(lift,w-.291,2.242,taper*.953,tip,-1.232,0,.058))
    cut(a,leather,R(.568,2.833*width,2.677,.486,x,.149),
        R(1.463,2.394*width,2.118,.48,x,.212,.012*s,.093))
    cut(a,lining,R(.926,2.413*width,2.874,.537,x,-.441),
        R(rise,2.082*width,2.271,.491,x,-.152,-s*.038,.087))
    # Binding across the end takes the weight on a kneeling pose.
    cut(a,'sable' if name=='dancer' else 'clog',R(.594,w+.079,.688,.266,x,-2.269),
        R(1.235,w-.267,.441,.196,tip,-2.2845))
    for d in (-1,1):
        strip(a,leather,(x+d*w*.451,.706,-1.947),(x+d*1.143,1.438,.916),
              .331,.407,end=(.264,.298))
    if name=='copyist':
        # White stockings peep through the rounded opening.
        strap(a,x,'clog',1.297,-1.416,.349,.082)
        bevel(a,'oath',x+1.183*s,1.22,-1.056,.347,.267,.511,rz=s*13)
        bevel(a,'wheat',x+1.29*s,1.284,-1.144,.211,.234,.294,rz=s*26)
    elif name=='orchard':
        strap(a,x,tie,1.412,-1.41,.46,-.146*s)
        heelcap(a,x,'solewrap',1.579)
        bevel(a,'welt',x,1.031,-2.264,1.916,.13,.268,.157)
    elif name=='sprinter':
        overlap(a,x,1.621,.422,leather,tie,s)
        bevel(a,'solewrap',x,1.251,-1.918,1.749,.116,.617,.151,rx=-13)
    elif name=='votary':
        strap(a,x,'sable',1.284,-1.688,.556,.277*s)
        strap(a,x,'solewrap',1.677,-1.03,.306,-.302*s)
        heelcap(a,x,leather,1.665)
    elif name=='runner':
        overlap(a,x,1.651,.388,'solewrap',leather,s)
        bevel(a,'wheat',x+1.206*s,1.29,-1.313,.367,.387,.461,rz=s*31)
        bevel(a,'glove',x+1.264*s,1.303,-1.352,.312,.211,.232,rz=s*31)
    elif name=='sleeper':
        heelcap(a,x,'solewrap',1.726)
        strap(a,x,tie,1.406,-1.38,.647,.141*s)
        for j in (-1,0,1):
            bevel(a,'laces',x+.677*j,1.736-.043*abs(j),-1.03,.839,.421,.688,.287,rz=j*9)
    elif name=='dancer':
        overlap(a,x,1.639,.329,leather,tie,s)
        bevel(a,M,x,1.446,-1.579,.339,.194,.367,.219,ry=46)
    elif name=='herbalist':
        heelcap(a,x,'glove',1.661)
        for j in range(2):
            strap(a,x,'solewrap' if j else tie,1.354+.277*j,-1.652+.493*j,.341,.071*s)
        bevel(a,'welt',x+.957*s,1.497,-1.116,.389,.311,.401,rz=s*12)
    elif name=='wanderer':
        strap(a,x,tie,1.346,-1.594,.491,-.136*s)
        strap(a,x,'solewrap',1.746,-1.029,.337,.187*s)
        heelcap(a,x,leather,1.534)
        # The left calf is wrapped in linen, the right still in leather.
        if s<0:
            strip(a,'laces',(x-1.249,1.201,-.844),(x+.783,1.987,-.909),.401,.336)
        else:
            bevel(a,'welt',x+1.206,1.102,-1.08,.214,.267,.466,rz=-11)
    elif name=='reader':
        heelcap(a,x,'clog',1.442)
        strap(a,x,tie,1.328,-1.453,.457,-.179*s)
        bevel(a,'solewrap',x,1.422,-1.581,.452,.212,.496,.23,ry=36)


def strap(a,x,dye,height,z,thick,skew):
    """Two short tapered halves pass around the instep."""
    for d in (-1,1):
        strip(a,dye,(x+d*1.409,.805,z+d*skew),
              (x+d*.881,height-.054,z+d*skew*.391),.337,thick)
        strip(a,dye,(x+d*.884,height-.053,z+d*skew*.39),
              (x-d*.02,height+.108,z),.278,thick)


def overlap(a,x,h,t,a1,a2,s):
    for d in (-1,1):
        v=d*s
        z=-1.514-.109*v
        strip(a,a1 if d<0 else a2,(x-v*1.384,.844,z-.404),(x-v*.577,h-.182,z-.061),.284,t)
        strip(a,a1 if d<0 else a2,(x-v*.577,h-.182,z-.061),(x+v*.816,h+.124,z+.491),.228,t)


def heelcap(a,x,ink,h):
    cut(a,ink,R(.612,2.367,.597,.144,x,1.132),R(h,2.123,.414,.092,x,1.198))


def sandals(a,x,s):
    # An exposed forefoot rests on a low board. There is no shoe cap
    # behind the toes. The longest toe remains the kneeling support.
    bands(a,'skin',R(.569,2.586,2.081,.392,x,-1.328),
          R(.936,2.869,1.866,.377,x,-1.414),
          R(1.473,2.487,1.384,.326,x,-1.157,0,.144))
    cut(a,'laces',R(.571,2.468,2.891,.376,x,.116),
        R(1.886,2.237,2.178,.493,x,-.026,0,.178))
    for j in range(4):
        w=(.704,.62,.568,.498)[j]
        h=.776-.041*j
        z=-2.314+.036*j*j
        bevel(a,'skin',x+s*(j-1.5)*.73,1.0065-j*.021,z,w,h,1.067,.163)
    strap(a,x,'glove',1.466,-1.473,.634,s*.166)
    for d in (-1,1):
        strip(a,'clog',(x+d*1.391,.683,-1.531),(x+d*1.047,1.796,.727),.444,.391)
    heelcap(a,x,'solewrap',1.387)


def court(p,s,size,ink):
    a=p.rig.joints['foot_'+('right' if s>0 else 'left')]
    x=HIP*s
    name=p.role
    sole(a,x,3.61*size,'brogue',1.715,2.935,.57,.51)
    # The binding and the rolled toe stay clear of the inlay when
    # kneeling. They take turns bearing weight during a low stance.
    cut(a,ink,R(.57,3.68*size,4.66,.51,x,-.61),R(1.31,3.39*size,4.41,.52,x,-.61,0,.09))
    bevel(a,'brogue',x,.65,-.61,3.71*size,.17,4.7,.157)
    # Front of tongue, width at the ankle, heel height, upper.
    rise,throat,heel,back={
        'intermediate': (1.973,2.574,1.638,'raven_trim'),
        'inner':        (1.854,2.423,1.497,'wine'),
        'ringer':       (1.926,2.438,1.38,'leather'),
        'sentinel':     (1.963,2.607,1.707,'felt'),
        'instructor':   (2.014,2.638,1.662,'brogue'),
        'elder':        (1.868,2.469,1.571,'wine'),
        'archivist':    (1.938,2.412,1.489,'lacquer'),
        'sweeper':      (1.821,2.324,1.381,'leather'),
        'gardener':     (1.847,2.437,1.711,'boot')
    }[name]
    cut(a,ink,R(1.061,3.24*size,3.767,.538,x,-.531),
        R(rise,throat*size,2.455,.44,x,.088,-.023*s,.074))
    cut(a,back,R(.918,2.894*size,.806,.177,x,1.132),
        R(heel,2.518*size,.576,.139,x,1.195,-.029*s,-.091))
    def tongue(dye,w,y,z,pitch,depth=.77):
        bevel(a,dye,x,y,z,w*size,.321,depth,.169,rx=pitch)
    def quarters(tone,tilt):
        for d in (-1,1):
            strip(a,tone,(x+d*1.481*size,.937,-1.914),
                  (x+d*1.206*size,1.538+d*s*tilt,.891),.312*size,.394)
    if name=='intermediate':
        quarters(back,.106)
        tongue(ink,2.336,1.391,-1.825,-22,1.142)
        tongue('shadowgold',1.343,1.626,-1.521,-29,.329)
        bevel(a,M,x,1.694,-1.483,.634,.268,.559,.188,rx=-32,ry=42)
        strip(a,'shadowgold',(x,1.689,-1.473),(x,1.882,-1.22),.411,.212)
    elif name=='inner':
        tongue(back,2.058,1.301,-1.999,-18,1.064)
        tongue('raven_trim',1.589,1.51,-1.717,-22,.827)
        for d in (-1,1):
            strip(a,'shadowgold',(x+d*.983,1.402,-1.924),
                  (x,1.649,-1.411),.116,.154)
    elif name=='ringer':
        quarters('leather',-.147)
        tongue('lacquer',2.114,1.367,-1.871,-26,.872)
        strip(a,'leather',(x-.926*s,1.273,-2.082),(x+.884*s,1.731,-1.109),.311,.502)
        bevel(a,'shadowgold',x+.901*s,1.561,-1.274,.593,.416,.612,.19,ry=41)
        bevel(a,M,x+.903*s,1.631,-1.361,.328,.35,.417,.176,ry=41)
    elif name=='sentinel':
        for j in range(3):
            tongue('lacquer' if j%2 else 'felt',2.674-j*.207,1.247+j*.205,
                   -2.106+j*.384,-17-j*4,.629)
        tongue('shadowgold',1.219,1.671,-1.544,-21,.134)
        for d in (-1,1):
            bevel(a,'shadowgold',x+1.139*d,1.236,-1.932,.259,.263,.269,ry=45)
    elif name=='instructor':
        quarters('brogue',.033)
        tongue('boot',2.501,1.357,-1.831,-21,1.203)
        tongue('lacquer',2.411,1.486,-1.724,-25,.664)
        tongue('leather',2.276,1.682,-1.328,-24,.476)
        bevel(a,'gold_edge',x+.213*s,1.742,-1.487,1.056,.221,.423,.181,rx=-26)
        bevel(a,'shadowgold',x+.245*s,1.748,-1.608,.339,.151,.442,.169,rx=-23)
    elif name=='elder':
        tongue('wine',2.341,1.379,-1.829,-17,1.173)
        for d in (-1,1):
            strip(a,'shadowgold',(x+1.039*d,1.348,-1.903),(x-.558*d,1.653,-1.377),.151,.221)
        bevel(a,'gold_edge',x,1.685,-1.592,.372,.206,.411,.216,ry=44)
    elif name=='archivist':
        tongue('lacquer',2.159,1.415,-1.782,-23,.961)
        tongue('leather',1.963,1.652,-1.297,-21,.341)
        bevel(a,'shadowgold',x-.189*s,1.706,-1.514,.751,.213,.447,rz=s*8)
        bevel(a,'gold_edge',x-.167*s,1.803,-1.617,.427,.121,.216,rz=s*8)
    elif name=='sweeper':
        tongue('leather',2.462,1.306,-1.751,-18,1.231)
        tongue('boot',1.982,1.55,-1.273,-16,.651)
        for j in range(3):
            bevel(a,'grout',x+s*(.533+.116*j),1.123+.06*j,-2.134+j*.136,
                  .46,.161,.236,rz=-s*13)
    elif name=='gardener':
        quarters('leather',.07)
        tongue('leather',2.288,1.389,-1.743,-31,1.113)
        for j in range(2):
            tongue('brogue',1.918,1.478+.16*j,-1.694+.32*j,-28,.267)
        bevel(a,'shadowgold',x+1.247*s,1.216,-1.068,.367,.543,.611,.216,rz=s*12)
