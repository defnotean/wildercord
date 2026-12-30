"""The astronomer's chart. The gold meridians follow the deep blue
fabric between glittering points on her left shoulder and split train."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath
from master_needle import S,Loom,cheeks,cap,torso,stockings,belt,star
from master_tailor import gem


def dyes(p):
    colours(p,{
        'skin':'532025 793325 b26a41 d28654 f6ad71',
        'lip':'39151c 4e1b1a 6e231e 812f21 9d4129',
        'midnight':'11101b 181629 23203b 332f50 544e72',
        'corona':'181635 28214a 3d3982 514ba1 8277d3',
        'indigo':'231a34 2c234b 3a335e 504181 7266a3',
        'royal':'131336 1e275b 263c7b 32579f 7199d9',
        'ivory':'946449 bc916c efcba0 ffe1be fff1e3',
        'sundial':'79411b b67524 e49b37 fac04e ffe393',
        'gold':'69301b 91551d c4812c f0b247 ffd573',
        'boot':'0d0c16 171520 211f2d 2d283f 403b54'
    })
    def cross(a,x,y,r):
        a.line('sundial',(x-r*.719,y),(x+r*.694,y))
        a.line('sundial',(x,y-r),(x,y+r))
        a.dot('sundial',x,y,4,int(r*.35))
    a=Loom(p,'cluster',26,30,'corona',2,8)
    for x,y,r in [(3,4,1),(13,8,3),(6,21,4),(22,16,2),(18,26,1)]:cross(a,x,y,r)
    a.line('sundial',(0,26),(26,26))
    a=Loom(p,'meridian',35,67,'indigo',2,21)
    a.outline('sundial',1)
    a.arc('sundial',34,64,29,27,165,274)
    a.arc('sundial',33,69,24,17,184,281,v=2)
    a.line('sundial',(3,34),(28,47),(33,57))
    a.line('sundial',(3,59),(15,50),(22,43),(33,39))
    for x,y,r in [(12,39,2),(23,27,4),(6,23,2)]:cross(a,x,y,r)
    a=Loom(p,'night',29,62,'midnight',3,10)
    for x,y,r in [(13,23,4),(21,44,2),(8,36,2),(8,55,1),(5,9,2),(21,3,3)]:cross(a,x,y,r)
    a.line('gold',(0,59),(28,59),r=1)
    a=Loom(p,'wing',29,18,'corona',2,0)
    for x,y,r in [(12,7,4)]:cross(a,x,y,r)
    a.outline('sundial',1,2,top=False)
    a.line('gold',(1,14),(7,14),(10,16),(18,16),(19,14),(26,14),v=4)
    a.line('corona',(0,2),(21,2),(25,0),v=4)
    a=Loom(p,'sash',16,39,'ivory',3,10)
    a.line('gold',(0,33),(4,33),(8,29),(15,29))
    a.line('gold',(0,37),(15,37),r=1)


def starwheel(a,x,y,z,r,metal,lamp):
    for j in range(8):
        phi=j*pi*.25
        u=sin(phi)*r
        v=cos(phi)*r
        w=.157 if j%2 else .242
        n=.871 if j%2 else 1.076
        strip(a,metal,(x+u*.118,y+v*.118,z),(x+u*n,y+v*n,z),w*r,w*r,end=(w*r*.416,w*r*.569),lap=.021)
        if r>1:
            bevel(a,'sundial',x+u*n,y+v*n,z,.281,.292,.279,rz=j*45)
            bevel(a,'sun',x+u*n,y+v*n,z-.136,.153,.168,.099,rz=45)
            strip(a,'sundial',(x+u*.341,y+v*.341,z-.117),(x+u*.83*n,y+v*.83*n,z-.092),
                  w*r*.511,.104,end=(w*r*.383,.086))
    gem(a,'gold',lamp,x,y,z-.142,r*.253)


def firmament(p):
    h=p.head
    cheeks(p,1.714,.829,.133,3,.023,jaw=.476,gaze=-.065,arch=.052)
    cap(p,'midnight',3.558,3.436)
    h.box('skin',.024,1.226,-1.591,.187,.177,.108)
    h.box('lip',-.009,1.076,-1.611,.147,.046,.076)
    h.box('lip',.033,.706,-1.551,.327,.067,.079,rz=-1)
    for s in S:
        h.hoop('gold',s*1.511,.674,-1.451,.339,.111,.133,n=8)
        bevel(h,'sundial',s*1.536,.133,-1.499,.379,1.031,.342)
        h.box('sun',s*1.481,.211,-1.688,.131,.611,.093)
        bevel(h,'gold',s*1.548,-.415,-1.518,.391,.399,.278,rz=45)
        for j in range(4):
            z=.881-j*.497
            x=s*(.941-j*.139)
            y=3.116+j*.216
            h.path('midnight',[(x*.529,y,z),(x+s*.491,y-.513,z-.049),
                     (x+s*1.423,y-1.486,z),(x+s*1.784,y-2.239,z+.088),
                     (x+s*1.749,y-3.106,z+.082),(x+s*1.451,y-3.617,z+.089)],.728,.693,.185)
    for i in range(3):
        h.path('midnight',[(.077,3.321-.236*i,-1.484),(-.717,3.267-.314*i,-1.552),
                           (-1.512,2.623-i*.283,-1.456),(-1.983,1.987-i*.283,-1.209),
                           (-2.689,1.641-.324*i,-.917)],.623,.731,.211)
        h.path('indigo',[(-.447,3.291-i*.257,-1.759),(-1.201,2.869-i*.236,-1.789),
                         (-1.787,2.071-i*.259,-1.632),(-2.459,1.867-i*.372,-1.287)],.314,.41)
    for j in range(2):
        h.path('ivory',[(.508,3.446,-1.173),(.869,3.312,-1.434),(1.296,2.863,-1.711+j*.361),
                         (1.481+j*.326,1.759,-1.687+j*.366),(1.891+j*.331,.957,-1.198+j*.26),
                         (1.849+j*.411,.059-j*.191,-1.114+j*.327)],.548,.628,.124)
        bevel(h,'midnight',2.227+.051*j,1.063,.17+j*.714,1.096,1.313,1.213,rz=-11)
        bevel(h,'midnight',-2.218+.247*j,1.044,-.041+j*.668,1.129,1.413,1.437,rz=11)
    for s in S:
        # Floating engraved panels above the short bob.
        bottom=2.734
        cut(h,'corona',R(bottom,4.017,.868,.238,3.338*s,.881,-s*.235),
            R(4.467,4.31,.892,.257,3.376*s,.857,.329*s),north='wing',south='wing')
        cut(h,'corona',R(1.883,1.913,.934,.241,3.813*s,.881,.024*s),
            R(3.092,2.51,.971,.233,3.819*s,.821,-s*.168),north='wing')
        strip(h,'gold',(s*1.441,3.116,.352),(s*3.128,2.687,.351),.174,.159)
        h.path('gold',[(s*2.818,2.613,.336),(s*2.941,1.893,.337),(s*4.709,1.876,.343),
                       (s*4.824,2.364,.372),(s*5.481,2.331,.368),(s*5.482,5.082,.396)],.18,.196,.057)
        h.path('corona',[(s*2.118,3.896,1.007),(s*3.427,4.431,1.216),
                         (s*4.288,5.042,1.291),(s*4.552,6.299,1.334)],.694,1.056)
        strip(h,'corona',(s*4.568,6.188,1.283),(s*4.387,6.755,1.393),.533,.791,end=(.106,.132))
        h.path('sundial',[(s*1.298,3.921,.332),(s*3.453,4.326,.369),
                          (s*4.243,4.661,.367),(s*5.471,5.064,.421)],.188,.18)
        star(h,s*3.886,3.186,.251,'sundial','sun',.539)
        star(h,s*2.838,3.543,.212,'sundial','sun',.236)
        gem(h,'gold','sun',s*4.573,5.778,.817,.194)
    starwheel(h,0,6.656,.851,2.238,'gold','sun')
    bevel(h,'sundial',0,4.29,.496,.433,.383,.481)
    for s in S:
        bevel(h,'sun',s*.848,5.763,.369,.157,.174,.163,rz=45)


def mantle(p):
    m=torso(p,'midnight',depth=2.307,bust=.179,collar=1.21)
    a=p.chest
    cut(a,'ivory',R(1.391,.317,.463,.109,.638,-1.267),
        R(4.717,1.148,.622,.237,-.536,-.841))
    strip(a,'gold',(-1.264,3.908,-1.133),(.412,1.266,-1.594),.232,.263)
    strip(a,'gold',(.431,1.219,-1.511),(.927,3.541,-1.134),.117,.186)
    for i in range(2):
        cut(a,'indigo',R(2.19-i*.283,4.793,.574,.198,-.429,-1.607-i*.143,-.137),
            R(3.612-i*.417,4.927,.538,.211,-.431,-1.493-i*.137,-.116),north='cluster')
    strip(a,'gold',(-2.715,3.639,-1.714),(.641,2.422,-2.119),.156,.143)
    strip(a,'gold',(-2.694,2.201,-2.148),(.681,2.327,-2.13),.116,.173)
    gem(a,'gold','ivory',1.071,2.327,-2.193,.391)
    belt(p,'boot','gold',1.217,2.668,3.214)
    bevel(p.hips,'gold',.698,m.sash,-1.527,.797,.819,.313)
    p.hips.box('boot',.701,m.sash,-1.704,.49,.544,.181)
    p.hips.box('sundial',.707,m.sash,-1.821,.249,.264,.131)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'midnight',R(-m.upper-.247,.933,1.097,.226),R(-2.166,1.183,1.137,.292),
              R(-.132,1.427,1.391,.318),R(.563,1.041,1.258,.286))
        cut(f,'midnight',R(1-m.reach,.961,.983,.243),R(.453,1.296,1.359,.336))
        bevel(f,'gold',0,-3.869 if s<0 else -.117,0,1.262,.374,1.286)
        bevel(f,'midnight',0,-4.201,.023,1.317,.449,1.259,rz=s*8)
        if s<0:
            strip(f,'gold',(-.361,-3.943,-.413),(-.353,-2.493,-.611),.143,.211)
            for j in range(3):
                cut(a,'corona',R(-1.652-j*1.537,2.813,3.147,.517,-.576,.284,.501),
                    R(.289-j*.738,2.064,2.851,.477,-.314,.054,.317),north='cluster',south='cluster')
                strip(a,'gold',(-1.745,-2.187-j*1.537,-1.366),(.427,-1.113-j*1.537,-1.366),.178,.139)
                star(a,-.858,-1.085-j*1.537,-1.363,'sundial','sun',.227)
            hand(p,b,s,curve=.214)
        else:
            bevel(a,'indigo',0,.117,.021,1.536,.957,1.867,rz=-17)
            hand(p,b,s,curve=.934,fan=.648)
    # Shoulder fall sits under the draped furthest layer, so the
    # forward hand can move without pulling the long train across it.
    a=p.coat_r
    for j in range(3):
        cut(a,'corona',R(-7.472-j*1.69,2.254,.548,.163,-3.49-j*.627,.933+j*.117,.727),
            R(7.147-j*.635,2.204,.597,.166,-.893,.094+j*.163,.191),north='cluster',south='cluster')
        strip(a,'sundial',(-4.457-j*.627,-8.104-j*1.69,.698+j*.117),
              (-1.687,6.522-j*.635,-.164+j*.163),.131,.137)
        star(a,-3.682-j*.621,-6.59-j*1.69,.423+j*.117,'sundial','sun',.309)


def skirt(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'midnight','boot','boot','char',size=.891)
        if s<0:
            cut(b,'indigo',R(-m.calf+.761,1.386,1.421,.312),R(-m.calf+4.911,1.791,1.903,.41))
            strip(b,'gold',(0,-m.calf+.498,-.899),(0,-m.calf+4.986,-1.058),.237,.232)
            bevel(b,'sundial',0,-m.calf+4.139,.013,2.058,.408,2.049,rz=3)
        bevel(b,'boot',0,-m.calf+.524,.014,1.668,.554,1.735)
        b.box('gold',-.163*s,-m.calf+.537,-.887,.578,.479,.21)
        cut(t,'midnight',R(-12.578,4.956,.741,.176,s*1.822,.785,-s*.537),
            R(3.098,1.739,.512,.211,0,.033),south='night')
        cut(a,'midnight',R(-11.382,2.136,3.832,.531,s*2.089,.129,-s*.522),
            R(2.918,.818,2.192,.271,.259*s,.012))
        cut(a,'midnight',R(-9.372,3.956,.476,.163,.139*s,-1.737,-s*.311),
            R(2.929,1.728,.376,.154,-.447*s,-1.443),north='night')
        if s<0:
            cut(a,'indigo',R(-9.211,3.789,.477,.135,-.866,-2.218,.484),
                R(2.847,2.358,.392,.133,.467,-1.642),north='meridian')
            cut(a,'indigo',R(.047,2.878,.581,.151,-.09,-1.748,.653),
                R(2.818,2.037,.541,.167,.194,-1.381),north='night')
            for x,y in ((-1.611,-5.739),(-.221,-3.364)):
                star(a,x,y,-2.309-y*.028,'sundial','sun',.377)
    cut(p.hips,'midnight',R(-11.807,3.934,.619,.199,.012,.964,.069),
        R(1.711,1.947,.481,.117,0,.642))
    r=p.ribbons
    for j in range(3):
        z=-.681+j*.249
        cut(r,'ivory',R(-7.278-j*2.321,1.268,.421,.158,1.019+j*.643,z-.273,.361*(-1)**j),
            R(-.542,1.138,.421,.144,.833,z),north='sash')
    cut(r,'ivory',R(-8.51,1.28,.419,.152,3.456,-.499,-.271),
        R(-.873,.956,.371,.144,.917,-.341),north='sash')
    bevel(r,'ivory',.783,-.768,-.739,1.481,.786,.99,rz=-12)
    strip(r,'gold',(.141,-1.191,-.754),(-.436,-3.662,-1.291),.147,.152)
    starwheel(r,-.463,-4.334,-1.317,1.033,'gold','sun')


def robe(p):
    dyes(p)
    firmament(p)
    mantle(p)
    skirt(p)
    sheath(p,'boot','gold','indigo')
