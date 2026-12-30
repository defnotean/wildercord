"""A wax-red pair of sickles, a single ridge of scale armour and
separate ribbon ends carried by the existing hair, hip and cuff bones."""
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath
from master_needle import S,Loom,cap,cheeks,stockings,belt,torso,tassel
from master_tailor import gem


def dyes(p):
    colours(p,{
        'skin':'984642 c2725c f5ac85 ffd29f ffe6c8',
        'lip':'711628 851827 a51d26 d33131 f84a32',
        'raven':'0f0d17 1c131e 29202c 3d2e38 5b434e',
        'lacquer':'210f16 34131e 511927 772433 a23442',
        'wine':'391122 621f2a 90303e b53647 de5158',
        'scarlet':'51101c 851627 af2533 d7333e fd4843',
        'rose':'4c181c 8d3032 c24a44 f5715c ffbea0',
        'onyx':'130f19 201724 2b202d 40323e 60494f',
        'gold':'763025 ac522b d88a4d f5b76a ffdfa0',
        'boot':'110d16 1e151f 311f2c 422d37 603945'
    })
    for i in range(2):
        a=Loom(p,'cloud'+str(i),38,42,'wine',2+i,14)
        a.fill('lacquer',(3,0),(8,0),(15,36),(12,38),(6,39),v=2)
        a.fill('scarlet',(21,0),(24,0),(29,33),(26,31),(21,26),v=2)
        # The gold only follows the hem. On the longer tiers it
        # curls back into itself, once at each end of the border.
        a.line('gold',(0,39),(37,39),v=3,r=1)
        a.line('rose',(0,37),(37,37),v=2)
        for x,y in [(10,31),(27,28)]:
            a.line('gold',(x-9,38),(x-7,y+4),(x-7,y),(x-3,y-4),
                (x+2,y-4),(x+6,y),(x+6,y+4),(x+3,y+7),
                (x-1,y+7),(x-3,y+3),(x+2,y+1),v=3,r=1)
            a.line('gold',(x-6,y),(x-3,y-3),(x+2,y-3),v=4)
        a.line('gold',(31,34),(35,29),(37,21),v=3,r=1)
        a.line('scarlet',(2,0),(2,29),v=3)
    a=Loom(p,'red_steel',26,15,'lacquer',2,14)
    a.fill('wine',(0,0),(13,0),(23,14),(14,14))
    a.line('rose',(0,1),(25,1))
    a.line('gold',(0,13),(7,11),(13,13),(20,11),(25,13))
    a.arc('gold',6,8,4,3,35,291)
    a=Loom(p,'stocking',17,38,'onyx',2,13)
    a.fill('onyx',(10,0),(12,0),(15,37),(10,37),v=3)


def scarlet(p):
    h=p.head
    cheeks(p,1.616,.768,.133,11,.033,gaze=.079,smile=3,jaw=.389)
    cap(p,'raven',3.684,3.477)
    h.box('lip',.014,.729,-1.594,.626,.106,.124,rz=2)
    h.box('skin',0,1.268,-1.684,.166,.131,.092)
    for s in S:
        strip(h,'raven',(s*.917,1.836,-1.758),(s*1.331,2.069,-1.734),
                .093,.106,end=(.032,.046))
        bevel(h,'raven',s*1.737,1.416,-.159,.719,1.357,.871,rz=s*11)
        h.path('raven',[(s*.079,2.566,-1.746),(s*.526,3.233,-1.633),(s*1.279,3.251,-1.524),
                        (s*1.498,2.951,-1.456),(s*1.511,2.117,-1.341)],.513,.671)
        x=1.512*s
        strip(h,'raven',(x,2.683,-1.409),(s*1.364,.869 if s<0 else -.219,-1.412),
              .392,.481,end=(.151,.258))
        strip(h,'raven',(s*.918,3.369,-1.81),(s*.951,2.229,-1.826),.412,.39,end=(.214,.132))
        h.box('gold',s*1.433,.532,-.764,.147,.501,.191)
        h.box('gold',s*1.429,.099,-.77,.219,.443,.234)
    # The heavy knot is behind the left horn. A separate bow emerges
    # below the first gold ring and passes into the animated tails.
    bands(h,'raven',R(3.161,1.793,1.801,.421,-1.102,.641),
          R(4.441,2.644,2.67,.663,-1.301,.69),R(5.323,2.117,1.881,.477,-1.526,.781),
          R(5.683,1.066,1.226,.301,-1.664,.718))
    for j in range(3):
        h.box('raven',-1.783+j*.538,4.626,-.193,.758,1.347,.996,rz=32-j*12)
    for s in S:
        h.path('scarlet',[(.147*s,3.779,-.832),(.316*s,4.934,-.809),(.816*s,5.199,-.851),
                          (1.058*s,4.947,-.874),(1.043*s,4.566,-.87),(.678*s,4.151,-.878)],.424,.571)
        horn=[(1.242,3.774,-.229),(2.296,4.001,-.177),(3.231,4.771,-.257),
              (3.243,5.959,-.221),(2.851,6.946,-.184),(1.684,8.261,-.163)]
        for j,(u,v) in enumerate(zip(horn,horn[1:])):
            w=(.861,1.124,1.059,.892,.551,.049)
            x,y,z=u
            tx,ty,tz=v
            strip(h,'wine',(s*x,y,z),(s*tx,ty,tz),w[j],w[j]*1.219,end=(w[j+1],w[j+1]*1.223),lap=.039)
            strip(h,'scarlet',(s*(x-.084),y,z-w[j]*.541),
                  (s*(tx-.082),ty,tz-w[j+1]*.559),w[j]*.397,w[j]*.266,
                  end=(w[j+1]*.389,w[j+1]*.251),lap=.018)
            if j in (1,2,3):
                bevel(h,'lacquer',s*x,y,z,w[j]+.126,.192,w[j]*1.316,rz=s*(-26+j*8))
        for i in range(2):
            bevel(h,'gold',s*(1.411+i*.271),3.861+i*.071,-.183,.287,1.141,1.178,rz=s*14)
        bevel(h,'gold',s*1.412,3.671,-.861,.412,.422,.407,rz=45)
        h.box('ruby',s*1.412,3.673,-1.098,.175,.178,.114,rz=45)
    h.path('wine',[(-1.692,3.436,-.093),(-3.346,3.997,.107),(-4.338,3.747,.157),
                   (-4.637,3.134,.246),(-4.291,2.376,.193),(-3.26,2.421,.078),
                   (-1.743,3.227,-.137)],.454,.596)
    h.path('wine',[(-4.594,3.253,.146),(-3.593,2.998,-.18),(-1.826,3.274,-.198)],.371,.583)
    h.box('gold',-2.131,2.379,-.328,.539,.621,.599)
    h.box('lacquer',-2.119,2.383,-.649,.281,.287,.126)
    tassel(h,'gold','scarlet',-2.128,1.651,-.329,1.819,.41)
    for k,path in enumerate([
        [(-1.733,3.018),(-3.427,.369),(-5.641,-.744),(-6.112,-1.457),(-6.017,-2.469)],
        [(-2.104,3.23),(-2.671,.262),(-3.751,-2.388),(-5.813,-3.447),(-6.379,-5.083),(-6.038,-6.936)],
        [(-1.362,2.779),(-2.238,-.196),(-3.709,-3.719),(-4.807,-6.52),(-4.538,-8.348)],
        [(-1.581,2.037),(-2.198,-1.867),(-3.448,-5.758),(-3.289,-8.693)]]):
        a=p.band_tails
        a.path('scarlet' if k<2 else 'wine',[(x,y-5,-4.359+k*.613) for x,y in path],
               .648+.138*k,.458,.168)


def blades(p):
    m=torso(p,'onyx',depth=2.327,bust=.562,armhole=1.249)
    a=p.chest
    cut(a,'skin',R(2.551,2.561,1.736,.399,-.667,-.301),
        R(3.524,3.073,1.721,.482,-.621,-.153))
    strip(a,'onyx',(-1.647,1.696,-1.749),(1.342,3.633,-.961),.613,.476)
    strip(a,'wine',(-.733,-.053,-1.449),(1.514,3.49,-1.731),.481,.559)
    strip(a,'gold',(-.963,.162,-1.735),(1.346,3.434,-1.916),.119,.154)
    for s in S:
        bevel(a,'lacquer',.528*s,4.149,.031,.813,1.347,1.53,rz=-s*9)
        strip(a,'gold',(.516*s,4.841,-.691),(.041*s,3.771,-.891),.083,.137)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        if s<0:
            bands(a,'skin',R(-4.373,.987,1.024,.217),
                  R(-1.673,1.266,1.392,.267),R(.098,1.561,1.656,.368),R(.513,1.071,1.237,.318))
            bevel(a,'boot',0,-2.311,.013,1.372,.467,1.544,rz=-7)
            cut(f,'skin',R(-2.876,.946,.954,.198),R(-1.394,1.197,1.36,.311))
            cut(f,'skin',R(-1.391,1.196,1.364,.31),R(.339,.983,1.012,.217))
            cut(f,'onyx',R(-4.506,.941,.933,.218),R(-2.137,1.283,1.322,.293))
            bevel(f,'wine',0,-2.841,0,1.289,.571,1.296,rz=-9)
            bevel(f,'scarlet',0,-4.147,0,1.391,.426,1.214,rz=9)
            for j in S:
                f.hoop('scarlet',j*.766,-4.184,-.239,.513,.288,.42,n=7)
                f.path('wine' if j>0 else 'scarlet',[(0,-4.147,-.116),(j*.762,-5.167,.041),
                       (-1.625,-6.448,.313+j*.379),(-2.184,-8.122,.437+j*.591),(-1.936,-9.417,.869+j*.734)],
                       .547,.383,.108)
                bevel(f,'gold',j*.674,-4.488,-.557,.366,.241,.21,rz=14*j)
        else:
            cut(a,'lacquer',R(-4.391,1.494,1.539,.371),R(.529,2.098,2.072,.441))
            for i in range(3):
                y=-1.751+1.023*i
                x=.461+.122*i
                w=2.764+.28*i
                d=2.351+.296*i
                bevel(a,'lacquer',x,y,0,w,1.387,d,.212,rz=-(36-3*i),north='red_steel')
                # The raised scroll tips sit outside the edge of each scale.
                strip(a,'wine',(x+.635,y-.319,-.313),(x+w*.672,y-1.031,-.027),
                      .789,d*.77,end=(.082,.39))
                strip(a,'rose',(x-1.178,y+.882,-d*.531),(x+1.361,y-.268,-d*.533),.141,.172)
                bevel(a,'gold',x-.377,y+.281,-d*.548,.246,.27,.204,rz=45)
            strip(a,'wine',(.029,.551,-.116),(3.113,1.841,-.059),1.58,2.239,end=(.247,1.358))
            strip(a,'rose',(.042,1.258,-1.18),(3.12,1.946,-.681),.19,.215,end=(.064,.131))
            cut(f,'onyx',R(-4.447,.927,1.037,.218),R(.488,1.768,1.682,.336))
            bevel(f,'wine',.034,-.422,.067,2.139,.782,1.961,rz=8)
            bevel(f,'boot',0,-3.983,.016,1.08,.691,1.164)
            bevel(f,'gold',0,-3.824,.014,1.089,.184,1.164)
        hand(p,b,s,curve=.422,fan=.192)
    belt(p,'boot','wine',1.553,2.771,3.172)
    for j in range(2):
        bevel(p.hips,'scarlet',0,m.sash-.447+.86*j,-.08,3.439,.192,2.962,rz=4)
    bevel(p.hips,'wine',0,m.sash+.539,-.094,3.226,.348,2.713,rz=4)
    bevel(p.hips,'wine',0,m.sash-1.193,-.066,3.976,.709,3.119,rz=11)
    bevel(p.hips,'gold',.411,m.sash,-1.678,1.267,.976,.417,.151)
    p.hips.box('wine',.41,m.sash,-1.948,.889,.574,.19)
    p.hips.box('ruby',.425,m.sash,-2.082,.297,.381,.171,rz=45)
    r=p.ribbons
    for j in range(2):
        y=-4.917-2.779*j
        cut(r,'scarlet',R(y,.576+.391*j,.388,.173,.662-j*.688,-.354+j*.169,.213),
            R(-.318,.341,.337,.126,.552,.169*j))
    strip(r,'wine',(.419,.024,-.082),(.497,-1.379,-.52),.528,.397)
    gem(r,'gold','wine',.531,-1.673,-.66,.41)


def train(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'onyx','onyx','boot','boot',size=.914)
        if s>0:
            cut(a,'skin',R(-4.693,1.692,1.917,.393),R(-1.317,1.916,2.329,.427))
        cut(a,'onyx',R(-m.thigh-.208,1.494,1.642,.326),R(-4.431,1.73,1.983,.411),north='stocking')
        bevel(a,'lacquer',0,-4.447,.084,1.83,.38,2.066)
        cut(b,'boot',R(-m.calf-.361,1.211,1.26,.311),R(-m.calf+2.449,1.831,1.622,.331))
        for i in S:strip(b,'gold',(i*.716,-m.calf+2.606,-.842),(0,-m.calf+1.762,-.813),.187,.177)
        bevel(b,'gold',0,-m.calf+.337,0,1.329,.226,1.429)
        for i in S:strip(c,'gold',(i*.504,-1.401,-2.364),(0,-1.149,-2.386),.151,.136)
        # The back tails hang behind the moving legs. Only the left
        # edge of the trail is long. The right stocking remains visible.
        for j in range(3):
            x=(1.273+j*.324) if s>0 else -2.221-j*1.122
            y=-8.564-j*.743 if s>0 else -9.147-j*1.466
            cut(t,'wine',R(y,2.746,.60,.208,x,.973+j*.568,-s*.483),
                R(2.167,1.531,.53,.171,s*.183,.448+j*.301),
                north='cloud1' if j==0 else 'lacquer',south='cloud0')
        for j in range(2):
            cut(a,'lacquer',R(-1.318-j*1.76,1.908,2.829,.447,s*1.064,.217,-s*.513),
                R(1.951,1.469,2.677,.491,-s*.261,.16),north='cloud1' if j==0 else 'wine')
    # Split brocade. Dark facing shows between the independent flounces
    # when the knee bends. Keep the bottom band above the right boot.
    for i,(x,y,w,z) in enumerate([(-2.493,-11.001,3.343,-1.619),
            (-2.077,-7.651,4.251,-2.253),
            (-1.593,-3.157,3.841,-2.533)]):
        bone=p.hips if i==2 else p.leg_r
        top=(-6.621,-2.984,1.833)[i]
        root=(-1.113,-.551,.33)[i]
        depth=(-1.138,-1.471,-2.067)[i]
        cut(bone,'lacquer',R(y-.383,w-.031,.443,.144,x+.044,z+.097,.603),
            R(top,2.321,.384,.153,root,depth,.367))
        cut(bone,'wine',R(y,w,.429,.121,x,z,.623),
            R(top+.381,2.321,.421,.172,root,depth-.227,.327),north='cloud'+str(i%2))
    cut(p.hips,'onyx',R(-6.832,1.847,.36,.129,.796,-1.866,.59),
        R(1.343,.817,.327,.126,.317,-1.48))
    strip(p.hips,'gold',(-.105,-7.312,-2.099),(1.632,-6.301,-2.108),.214,.169)
    # The knot carries a separate loose strip between the two flounces.
    cut(p.hips,'scarlet',R(-7.817,.853,.312,.124,-.554,-2.944,.343),
        R(1.813,.619,.353,.109,.622,-2.048))
    strip(p.hips,'wine',(-.588,-7.737,-3.134),(.632,1.729,-2.231),.166,.132)


def robe(p):
    dyes(p)
    scarlet(p)
    blades(p)
    train(p)
    sheath(p,'onyx','gold','wine')
