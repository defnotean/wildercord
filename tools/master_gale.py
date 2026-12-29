"""A green bamboo rain hat, dark braid and a single egret sleeve."""
from math import pi,cos,sin
from carving import bevel,bands,cut,strip,ring as R
from master_measures import colours,sheath
from master_needle import S,Loom,cheeks,cap,limb,stockings,torso,belt,tassel


def dyes(p):
    colours(p,{
        'skin':'82413a b85a3f e18155 f7a976 ffc88f',
        'pine':'132126 193036 26464a 395e61 527575',
        'pine_light':'29474c 426467 678684 8eaa9e bbcec0',
        'sea_glass':'5d7063 839987 adc0a7 c1d1bd dee2c5',
        'canopy':'4b483d 716d5c 918d74 aaa98b d7d3b2',
        'fog':'765e60 a69089 c4afa2 e3d2bf f2e8da',
        'plume':'8d7d83 b29895 e4cfc2 f9e7dc fff8e9',
        'raven':'14141d 201c29 2c2736 3a3245 67505c',
        'ribbon':'1a4c5c 2c6976 3a9399 55b5b5 7bdcd3'
    })
    for sheet,ink in [('reeds','pine_light'),('fronds','pine'),('ashore','pine_light')]:
        a=Loom(p,sheet,22,42,ink,2,10)
        a.outline('sea_glass',1,3)
        for s,x,y in [(-1,8,36),(1,15,29),(-1,8,22),(1,15,13),(-1,10,6)]:
            a.fill('ivory',(x,y),(x+4*s,y-3),(x+3*s,y-8),(x+s,y-6))
        a.line('ivory',(2,39),(8,37),(14,31),(14,25),(8,19),(10,12),(17,8),(17,4))
        a.line('ivory',(3,39),(9,37),(15,31),(15,25),(9,19),(11,12),v=4)
    feather=Loom(p,'quill',10,24,'plume',3,0)
    feather.fill('plume',(0,0),(0,23),(3,23),(4,4),v=2)
    feather.line('plume',(5,3),(5,18),(6,23),v=4)


def rainhat(p):
    h=p.head
    cheeks(p,1.699,.784,.177,13,covered=True,gaze=.018)
    cap(p,w=3.63,high=4.11)
    for s in S:
        for j in range(3):
            x=s*(1.487+j*.31)
            h.box('raven',x,2.714-j*.181,-1.344+j*.17,.386,1.931-j*.16,.64,rz=s*(5+j*9))
        h.path('raven',[(s*1.791,2.49,-.92),(s*2.314,1.574,-.74),
                        (s*2.311,.956,-.67),(s*2.134,.686,-.55)],.25,.316)
        h.box('pine_light',s*1.758,.927,-.771,.142,.748,.128)
        h.box('silver',s*1.773,1.261,-.794,.183,.223,.251)
    cut(h,'pine',R(-.118,1.873,2.293,.521,0,-.521,.0,-.18),
        R(1.128,3.04,3.043,.51,0,-.278))
    for s in S:
        strip(h,'pine',(0,1.126,-1.977),(1.386*s,.998,-1.318),.473,.318)
        strip(h,'pine_light',(0,1.183,-2.083),(1.337*s,1.091,-1.46),.112,.164)
    # Ribbed annular canopy. Facets are deliberately broad along the
    # brim, with separate, inset spokes and a small metal finial.
    cut(h,'canopy',R(2.552,10.884,10.869,3.087,0,.019,-.02,-.058),
        R(3.034,10.909,10.886,3.17,0,.049,-.02,-.058))
    cut(h,'sea_glass',R(3.011,10.713,10.672,3.094,0,.049,-.02,-.058),
        R(5.617,1.18,1.193,.322))
    cut(h,'silver',R(2.79,11.103,11.019,3.143,0,.033,-.02,-.058),
        R(3.177,11.173,11.054,3.163,0,.029,-.02,-.058))
    for i in range(8):
        phi=(i+.5)*pi*.25
        x=5.921*sin(phi)
        z=5.921*cos(phi)
        strip(h,'silver' if i%2 else 'canopy',(x,3.225-x*.02-z*.058,z),
              (.63*sin(phi),5.621,.63*cos(phi)),.379,.416,end=(.182,.221))
        h.box('silver',x,3.07-x*.02-z*.058,z,.76,.78,.82,ry=45*i)
    for y,r,mat in [(5.47,2.068,'silver'),(5.882,1.512,'pine'),(6.147,1.673,'silver'),(6.513,.819,'steel')]:
        bevel(h,mat,0,y,0,r,.343,r,corner=.315)
    # Long, jointed twist of hair on the wearer's right.
    a=p.ponytail
    for i in range(18):
        x=-.714-min(i*.533,3.963)-i*.073
        y=-3.36-i*.731
        z=-2.96-min(1.117,i*.101)
        w=1.493-i*.038
        a.box('raven',x,y,z,w,1.224,w,rz=27 if i%2 else -27)
        a.box('raven',x+.46*(-1)**i,y-.25,z-.131-w*.393,.718,.925,.671,rz=31*(-1)**i)
        if i==5 or i==13:bevel(a,'gold',x,y,z,w+.16,.438,w+.251,rz=11)
    a.box('raven',-5.927,-16.481,-4.079,.683,1.511,.871,rz=-7)
    a=p.band_tails
    for k,path in enumerate([
        [(.421,.264,-3.3),(3.59,-.57,-3.05),(5.13,-.534,-2.413),(6.019,-1.121,-1.671),(7.464,-.791,-1.523)],
        [(.211,.298,-3.32),(3.393,-.918,-2.941),(5.51,-1.831,-2.34),(6.05,-3.746,-1.87),(7.08,-4.372,-2.16)],
        [(1.927,-1.89,-3.78),(3.827,-4.12,-3.61),(4.43,-6.617,-3.403),(5.588,-8.314,-3.018),(5.009,-10.348,-2.73)]]):
        a.path('ribbon',path,.41+k*.164,.298,.114)


def feathers(a,x,y,z,w,n,sign=-1):
    for i in range(n):
        t=(i-(n-1)*.5)
        side=x+t*.824
        reach=2.694+(.361 if i%2 else 0)-.256*t
        cut(a,'plume',R(y-reach,.288,.47,.111,side+sign*(.836-.181*t),z-.23-.224*(i%2),.32*sign),
              R(y,w,.79,.209,side,z+.023*i,.21*sign),north='quill')


def costume(p):
    m=torso(p,'sea_glass',depth=2.179,armhole=1.059,bust=.468)
    a=p.chest
    for s in S:
        strip(a,'pine',(s*.51,1.92,-1.431),(s*1.56,4.322,-.751),.292,.331)
    cut(a,'pine_light',R(-.541,1.917,.311,.105,-.533,-1.591),R(3.973,1.857,.338,.117,1.174,-1.595),
        north='ashore')
    strip(a,'pine',(-1.593,-.572,-1.698),(.837,4.123,-1.746),.167,.164)
    for k in range(3):
        bevel(a,'pine' if k!=1 else 'depth',0,5.11-.35*k,-.043,2.327+.531*k,.612,2.243+.291*k,
              corner=.26,rz=8-7*k)
    belt(p,'pine','sea_glass',1.362,2.664,3.047)
    p.hips.box('silver',0,3.162,-1.552,.941,.914,.361,rz=45)
    p.hips.box('pine',0,3.151,-1.766,.633,.614,.142,rz=45)
    p.hips.box('silver',0,3.15,-1.867,.247,.246,.152,rz=45)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        limb(p,a,f,b,s,size=.978)
        if s<0:
            bevel(a,'plume',0,-1.346,0,1.781,.593,1.86,rz=-12)
            for j in range(3):
                feathers(a,-.073-j*.053,-3.688+j*1.25,-.75-j*.13,1.261,3)
            for j in range(2):
                feathers(f,-.138,-2.174+j*1.476,-.833-j*.209,1.278,4)
            for k in range(3):
                z=-.747+k*.411
                x=-2.491+k*.499
                y=-8.223-k*.574
                cut(f,'plume',R(y,.23,.296,.094,x,z,.33),
                    R(-2.534,1.096,.941,.291,x+1.189,z+.14),north='quill')
                cut(f,'plume',R(y+2.11,.24,.286,.091,x-.074,z-.37,.14),
                    R(-2.88,1.17,.948,.253,x+.611,z-.161),north='quill')
            cut(f,'plume',R(-10.128,.249,.38,.09,-.33,.629),
                R(-2.391,2.461,1.588,.376,-.776,.946,.321),north='quill')
            cut(f,'plume',R(-8.101,.154,.28,.042,.49,.783),
                R(-2.575,1.532,.845,.306,-.393,.84),north='quill')
        else:
            for i in range(5):
                w=1.06+i*.069
                bevel(f,'sea_glass' if i%2 else 'pine',0,-3.951+i*.573,0,w,.49,w+.104,rz=11)
            bevel(f,'pine',0,-4.163,0,1.113,.39,1.218)
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'depth','depth','ivory','canopy',size=.93)
        strip(a,'pine_light',(0,-m.thigh,-.73),(s*.079,-2.946,-1.03),.202,.271)
        b.path('canopy',[(s*.173,-4.083,-.684),(-s*.456,-3.715,-.727),(s*.43,-3.103,-.863),
                          (-s*.373,-2.573,-.862),(-s*.533,-2.752,-.86)],.114,.122)
        bands(b,'ivory',R(-m.calf-.481,1.321,1.503,.313),R(-m.calf+1.33,1.216,1.389,.311),
            R(-m.calf+2.756,1.582,1.693,.319))
        for j in range(3):
            w=1.463+j*.119
            bevel(b,'pine_light' if j==1 else 'ivory',0,-m.calf+.397+j*1.18,0,w,.374,w+.138,rz=-8*s)
        bevel(c,'ivory',0,.232,0,1.499,.627,1.46)
        # The tunic panels are staggered front and back, so the crossed
        # knees remain legible below the embroidered diagonal.
        cut(t,'pine',R(-7.519,3.56,.571,.199,s*.601,.314,s*.513),
            R(3.33,1.98,.482,.179,-s*.291,-.316),south='fronds')
        cut(p.hips,'sea_glass',R(-5.497,2.01,3.564,.438,s*2.299,.044,-.301*s),
            R(2.91,.894,2.141,.239,1.033*s,.011),north='reeds')
    cut(p.hips,'pine',R(-5.491,4.276,.341,.122,-.686,-1.924,.37),
        R(2.913,2.361,.369,.131,-.126,-1.66),north='fronds')
    cut(p.hips,'pine_light',R(-3.72,2.197,.397,.149,1.572,-2.223,.81),
        R(2.79,1.12,.342,.119,.437,-1.795),north='reeds')
    for s in S:
        strip(p.hips,'pine',(s*.21,3.02,-1.672),(s*1.88,.588,-1.752),.288,.334)
    for j in range(3):bevel(p.ribbons,'gold' if j!=1 else 'foam',-.113,-.91-j*.372,0,.351,.349,.37)
    tassel(p.ribbons,'gold','ivory',-.113,-1.917,0,1.966,.428)


def robe(p):
    dyes(p)
    rainhat(p)
    costume(p)
    sheath(p,'depth','silver','pine')
