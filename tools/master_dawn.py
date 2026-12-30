"""The elder at sunrise. Separate rays on an open arc, soft white
feathers, a low pair of open cuffs, and the sun over a bank of clouds."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import hand,colours,sheath,shoe
from master_needle import S,Loom,cap,cheeks,belt,torso


def dyes(p):
    colours(p,{
        'skin':'5e242a 843c28 a64d34 c97a4f e49863',
        'lip':'581f1c 6a261c 813322 9f4931 ad5c42',
        'snow':'b77c66 d8aa92 f8e0d1 fff6eb fffffc',
        'cloud':'9a6f58 c38872 edc7ad ffeada fffbf4',
        'cream':'8d6044 b08362 d6ab7c edbb81 ffe5b2',
        'linen':'986f5b bf9274 f3ceae ffead9 fff8ed',
        'gold':'ab5116 cf761e ed9735 ffba4d ffe097',
        'gold_light':'9b5110 ca7717 ee9c20 ffbd45 ffe298',
        'sunset':'832918 b34626 e05825 f98233 ffb251',
        'sunrise':'8d3418 b44b18 eb651a f9962c ffd164'
    })
    a=Loom(p,'dawn',46,88,'linen',3,14)
    for i in range(9):
        phi=(i-4)*pi/8
        a.line('gold',(23+15*sin(phi),56-15*cos(phi)),(23+25*sin(phi),56-24*cos(phi)),r=1)
    a.dot('gold_light',23,56,4,16)
    a.dot('sunrise',23,56,3,14)
    a.dot('sunset',23,59,3,13)
    a.fill('sunset',(0,55),(45,55),(45,87),(0,87),v=2)
    # The light runs out into a single bank with two hooked curls.
    # Leave the half sun clear of the embroidered crest.
    a.fill('sunrise',(0,56),(8,53),(20,57),(27,62),(38,57),(45,58),
           (45,72),(36,76),(24,70),(9,69),(0,71),v=2)
    a.line('gold_light',(1,57),(10,55),(18,57),(26,62),(29,66),r=2,v=4)
    a.line('snow',(1,56),(10,54),(18,56),(26,61),(30,66),r=1,v=4)
    a.line('gold_light',(27,60),(34,55),(42,54),(45,56),r=2,v=3)
    a.line('snow',(27,60),(34,55),(42,54),(45,56),r=1,v=4)
    a.line('snow',(1,64),(10,63),(17,64),(22,67),v=4,r=1)
    a.line('gold_light',(1,80),(9,78),(14,72),(22,70),(27,65),(35,64),(39,67),(39,71),
           (33,73),(31,70),(34,68),r=2,v=4)
    a.line('snow',(1,80),(9,78),(14,72),(22,70),(27,65),(35,64),(39,67),(39,71),
           (33,73),(31,70),(34,68),r=1,v=4)
    a.line('snow',(18,77),(24,74),(32,78),(45,77),r=1,v=4)
    a.outline('gold_light',1,4)
    a=Loom(p,'priest',25,41,'linen',3,9)
    a.outline('gold',1)
    a.line('gold_light',(4,38),(4,30),(12,30),(12,36),(9,36),(9,34),r=1)
    a=Loom(p,'robes',18,40,'sunset',2,10)
    a.fill('sunset',(6,0),(10,4),(11,39),(4,39),v=3)
    a.fill('sunset',(13,0),(17,0),(17,39),(14,39),v=1)
    a.line('sunrise',(3,1),(2,19),(1,39),v=1)
    a.line('sunrise',(8,8),(7,20),(7,39),v=2)
    a=Loom(p,'feather',14,27,'snow',3,0)
    a.fill('cloud',(0,5),(2,8),(13,24),(8,26),(0,26),v=2)
    for y in (3,12,20):
        a.line('snow',(1,y-3),(7,y+1),(13,y-3),v=4)
    a.line('snow',(7,0),(7,26),v=4,r=1)
    a.fill('snow',(6,20),(11,22),(10,27),(4,27),v=3)
    a=Loom(p,'vest',23,35,'linen',3,11)
    for x in (2,7,15,20):
        a.line('cloud',(x,6),(x,34),v=2)
    a.outline('cream',2,3)


def sun(a,x,y,z,r,floating):
    if floating:
        curve=[(x+cos(i*pi/16)*r,y+sin(i*pi/16)*r,z) for i in range(-1,18)]
        a.path('gold',curve,.586,.491,.077)
        a.path('gold_light',[(u,v,w-.236) for u,v,w in curve],.278,.14,.181)
        for j in range(9):
            phi=(j-4)*pi*.141
            u,v=sin(phi),cos(phi)
            def at(t):return x+u*(r+t),y+v*(r+t),z
            strip(a,'gold',at(.481),at(1.367),.641,.594,end=(.491,.496))
            strip(a,'gold_light',at(1.394),at(2.871),.467,.467,end=(.059,.073))
            strip(a,'sun',at(2.296),at(2.91),.163,.161,end=(.038,.041))
    else:
        for i in range(10):
            phi=i*pi*.2
            strip(a,'gold',(x+r*.943*sin(phi),y+r*.943*cos(phi),z),
                  (x+1.859*sin(phi),y+1.859*cos(phi),z),.434,.516,end=(.239,.301))
        bevel(a,'gold',x,y,z,r*2.139,.476,r*2.139,.299,rx=90)
        bevel(a,'gold_light',x,y,z-.254,r*1.711,.511,r*1.711,.281,rx=90)
        a.hoop('gold',x,y,z-.516,r*.756,.133,.173,n=12)
        bevel(a,'sun',x,y,z-.536,r*.993,.157,r*.993,.228,rx=90)
        bevel(a,'snow',x-.208,y+.212,z-.65,.201,.091,.225,.264,rx=90)


def beard(p):
    h=p.head
    cheeks(p,1.93,.786,.201,-4,.23,jaw=.556,smile=10,old=True)
    cap(p,'snow',3.863,3.846)
    for s in S:
        for i in range(4):
            y=2.892-i*.774
            bevel(h,'snow',s*(1.689+i*.081),y,.068,.776,1.043,2.083,rz=s*(13-i*7))
        bevel(h,'skin',s*1.829,1.175,-.703,.611,.861,.74)
        bevel(h,'lip',s*1.841,1.237,-1.046,.309,.529,.129)
        strip(h,'snow',(s*.242,2.494,-1.739),(s*.804,2.627,-1.737),.305,.25)
        strip(h,'snow',(s*.762,2.62,-1.741),(s*1.278,2.485,-1.644),.287,.288,end=(.174,.211))
        strip(h,'snow',(s*.013,1.288,-1.839),(s*.731,1.195,-1.824),.267,.364)
        strip(h,'snow',(s*.668,1.227,-1.829),(s*.921,.826,-1.717),.323,.381,end=(.252,.334))
        for j in range(3):
            x=s*(.414+j*.394)
            y=.179+j*.201
            z=-1.682+.239*j
            bevel(h,'snow',x,y,z,.773,1.329-j*.104,.886,rz=s*(11+j))
            bevel(h,'snow',s*(.143+j*.618),3.891-j*.351,-1.218,.824,.819,.971,rz=s*15)
    h.box('lip',0,1.421,-1.697,.517,.193,.114)
    h.box('skin',0,1.577,-1.807,.543,.251,.191)
    h.box('lip',0,.841,-1.766,1.208,.372,.176,rz=1)
    h.box('tooth',0,.949,-1.856,1.127,.159,.109,rz=1)
    bevel(h,'snow',0,-.016,-1.789,.977,1.119,.876)
    bevel(h,'snow',.219,3.649,-1.656,.722,.808,.764,rz=13)
    sun(h,0,2.143,.718,3.276,True)


def vestments(p):
    m=torso(p,'linen','skin',depth=3.219)
    a=p.chest
    cut(a,'cream',R(-.887,2.134,.491,.164,0,-1.771),R(3.878,2.416,.513,.18,0,-1.566),north='vest')
    bevel(a,'snow',0,4.449,.499,5.739,1.571,2.044)
    for s in S:
        strip(a,'snow',(s*1.516,4.576,-.948),(s*3.713,3.894,-.428),1.11,1.641)
        strip(a,'snow',(s*.241,2.522,-2.016),(s*2.076,4.534,-1.915),.921,.443)
        strip(a,'gold_light',(s*.134,2.311,-2.196),(s*1.871,4.219,-2.189),.231,.206)
        strip(a,'cream',(s*.644,1.536,-2.156),(s*2.151,.462,-1.788),.414,.317)
        strip(a,'gold',(s*.628,1.656,-2.262),(s*2.184,.562,-1.944),.192,.198)
        for i in range(3):
            bevel(a,'gold_light',s*(.91+.419*i),1.469-.271*i,-2.258+.081*i,.313,.34,.296,rz=45)
        for j in range(4):
            x=s*(1.349+j*.541)
            y=4.958-j*.447+.077*(j%2)
            for k in range(2):
                cut(a,'snow',R(y-1.796-k*.684-.13*(j%2),.722,.62,.151,x+s*(.942+k*.138),-1.873-k*.46,.347*s),
                    R(y+.579-k*.268,1.302,1.206,.298,x,-.974-k*.349),north='feather')
    sun(a,0,2.331,-2.529,1.043,False)
    bevel(a,'snow',0,4.481,1.306,5.184,1.317,1.552)
    belt(p,'gold','gold_light',1.341,3.581,4.43)
    a=p.hips
    for j in range(6):
        bevel(a,'gold_light',-1.734+.689*j,m.sash,-1.806,.491,.879,.384)
    a=p.ribbons
    bevel(a,'gold',0,-1.683,-.339,.521,3.477,.621)
    bevel(a,'gold_light',0,-.209,-.367,.737,.861,.608)
    for s in S:
        bevel(a,'gold',.443*s,-4.131,-.367,.189,2.597,.243)
    bevel(a,'gold',0,-5.348,-.347,1.083,.268,.336)
    bevel(p.hips,'gold',0,m.sash,-2.207,1.114,.973,.388)
    p.hips.box('cream',0,m.sash,-2.422,.61,.51,.184)
    a.box('linen',0,-4.069,-.441,.605,2.246,.163)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        cut(a,'linen',R(-4.816,2.563,2.813,.578),R(.461,2.471,2.764,.527))
        # Overlapping flight feathers, with a short, rose-shadowed
        # layer on top and individual raised spines below the collar.
        for i in range(3):
            # Offset each overlapping row toward the viewer. Keep a
            # continuous downy mass on the shoulder behind the tips.
            y=1.284-i*1.153
            z=-1.68+i*.381
            bevel(a,'snow',s*.241,y-.749,.079,2.524,1.823,3.214,.279,rz=-s*12)
            for j in range(3):
                x=s*(j*.954-.916+(.119 if i==1 else -.049))
                d=.384*s*(1+j*.434)
                h=y-.193*j+.117*((j+i)%2)
                reach=1.87+j*.232+.298*((i+j)%2)
                front=z-.638+j*.112
                bands(a,'snow',R(h-reach,1.107,.682,.156,x+d,front-.129,-.386*s),
                      R(h-reach*.586,1.343,.789,.194,x+d*.794,front,-.102*s),
                      R(h+.166,1.294,.821,.262,x,front+.119),north='feather')
                bevel(a,'cloud',x+d,h-reach+.072,front-.062,1.178,.181,.759,.217,rz=-s*21)
            cut(a,'snow',R(y-2.371,1.349,2.84,.411,1.896*s,-.044,-.296*s),
                R(y,1.291,2.891,.462,s*.941,.014),north='feather')
        for j in range(3):
            y=-12.648-j*.548
            x=-s*(2.078-j*.451)
            cut(a,'linen',R(y,1.929,.927,.268,x,-.716+j*.614,-.512*s),
                R(-3.081,1.424,.729,.228,.011,-1.129+j*.756),north='priest')
        cut(a,'linen',R(-12.647,.971,.697,.237,-s*2.469,-2.037,-s*.511),
            R(-5.119,.898,.641,.233,-s*.177,-1.781))
        strip(a,'gold',(-s*1.891,-12.138,-2.376),(-s*.027,-5.149,-2.043),.211,.136)
        bands(f,'linen',R(-4.366,3.561,3.636,.794),R(-2.412,3.119,3.411,.712),R(.414,2.491,2.813,.594))
        for i in range(3):
            w=3.693-i*.191
            bevel(f,'gold_light',0,-4.136+i*.895,.024,w,.404,w+.348)
            bevel(f,'snow',0,-3.715+i*.895,.024,w-.071,.362,w+.295)
        bevel(f,'cream',0,-4.286,.049,3.186,.411,3.429)
        bevel(f,'skin',0,-4.174,.037,1.361,1.143,1.423)
        hand(p,b,s,curve=.283,fan=.683)


def robe_layers(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        cut(a,'sunset',R(-m.thigh-.683,3.966,4.377,.78,.231*s,.093),
            R(2.471,2.771,3.867,.577),north='robes')
        cut(b,'sunset',R(-m.calf-.467,4.278,4.371,.791,.059*s,.073),
            R(.342,3.764,4.146,.742,.197*s,.082),north='robes')
        shoe(p,c,s,'linen','gold','gold_light')
        cut(t,'sunset',R(-14.011,4.081,.851,.251,s*1.497,1.006,-.126*s),
            R(2.293,2.386,.576,.169,.076*s,.358),south='robes')
        # Thin pleats swing below the scalloped sky. Their depth steps
        # forward from the sides into the opening between the stoles.
        for j in range(3):
            x=s*(j*1.145-1.161)
            z=-2.703+j*.231
            y=-m.calf-.173-.241*(2-j)
            cut(b,'sunset',R(y,1.542,.391,.139,x,z,.133*s),
                R(.572,1.203,.37,.118,x*.793,-2.103+j*.133),north='robes')
        for j in range(3):
            x=s*(1.583+j*.768)
            y=-5.541-2.889*j
            cut(a,'linen',R(y,2.762,3.792,.769,x,.261,.398*s),
                R(2.961,1.212,3.114,.476,.316*s,.039),north='priest')
            cut(a,'linen',R(y+.521,2.653,.538,.162,x-.117*s,-2.585+j*.18,.317*s),
                R(2.931,1.478,.427,.136,.281*s,-1.801+.091*j),north='priest')
        cut(a,'snow',R(-3.377,1.839,.422,.144,s*.638,-2.059,.43*s),
            R(3.217,.899,.472,.127,-s*.258,-1.74))
    cut(p.hips,'sunset',R(-13.346,5.656,.559,.177,.062,-2.674),
        R(2.609,2.778,.557,.156,.431,-1.846),north='robes')
    cut(p.hips,'linen',R(-10.828,4.662,.456,.143,.031,-3.117,.078),
        R(2.297,2.799,.461,.172,.211,-2.032),north='dawn')


def robe(p):
    dyes(p)
    beard(p)
    vestments(p)
    robe_layers(p)
    sheath(p,'cream','gold','sunset')
