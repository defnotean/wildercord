"""The mountain oath. Four graduated fault plates, an iron muzzle,
two weighted braids, a knotted climbing rope and split lamellar skirts."""
from carving import bevel,bands,cut,strip,ring as R
from master_measures import colours,hand,sheath,shoe
from master_needle import S,Loom,cheeks,cap,tassel,pad
from master_tailor import gem


def dyes(p):
    colours(p,{
        'skin':'4d1f21 824332 c16e51 e09169 fdb481',
        'rock':'241923 47333a 60464a 826761 998078',
        'slate':'2e2730 43343f 76585a 916e6a b8a49a',
        'iron_edge':'281c21 47333a 765246 ac7962 c3ac8a',
        'cord':'5b2320 953618 b74622 e17538 ffaf4d',
        'strata':'6e3218 ac4c19 e79032 ffbe4e ffe091',
        'vent':'942d13 c64c12 f3891c ffc648 ffffbd',
        'obsidian':'08070b 100b10 18131e 231924 413340',
        'plait':'18151c 302331 443440 655762 8a737e'
    })
    # A ridge of light follows the twist, with the dark under-strand
    # visible between turns even at the far end of the practice terrace.
    coil=Loom(p,'twist',8,11,'plait',2,0)
    coil.fill('obsidian',(0,0),(3,4),(1,9),(0,10),v=3)
    coil.line('plait',(2,1),(4,3),(5,7),(3,9),v=3,r=1)
    coil.line('plait',(3,2),(5,4),v=4)
    for i in range(4):
        band=Loom(p,'fault'+str(i),22,12,'slate',2,8+i)
        band.line('iron_edge',(0,1),(13,0),(21,1),v=3)
        band.line('rock',(0,9),(15,10),(21,9),v=1,r=1)
        band.line('slate',(3,2),(12,3),v=3)
    a=Loom(p,'landfall',18,36,'cord',2,0)
    a.outline('strata',1,3)
    for y in (21,29):
        a.line('strata',(1,y+1),(5,y-1),(8,y-5),(12,y-2),(16,y),v=3,r=1)
        a.line('strata',(6,y-3),(8,y-6),(12,y-3),v=4)
    for name in ('left_layer','right_layer'):
        a=Loom(p,name,17,22,'rock',1,9)
        a.fill('slate',(0,2),(7,2),(5,13),(0,16),v=2)
        a.fill('rock',(10,0),(16,0),(16,16),(13,15),(10,7),v=2)
        a.line('iron_edge',(4,3),(2,13),(1,15),v=3)
        a.line('obsidian',(0,15),(8,18),(16,14),v=3,r=1)
        a.line('strata' if name=='left_layer' else 'iron_edge',(0,17),(8,20),(16,16),v=3,r=1)
        if name=='left_layer':a.line('vent',(7,19),(11,17),(15,16),v=4)
    for name in ('cliff','mantle'):
        a=Loom(p,name,32,21,'rock',2,12)
        a.fill('slate',(1,0),(4,0),(18,20),(11,20),v=2)
        a.line('strata',(0,3),(6,6),(14,5),(18,10),(24,9),(31,14),v=2,r=2)
        a.line('vent',(0,3),(6,6),(14,5),(18,10),(24,9),(31,14),v=3,r=1)
        a.line('strata',(18,10),(16,14),(21,19),v=3,r=1)


def crown(p):
    h=p.head
    cheeks(p,1.881,.813,.263,19,covered=True,ear=False)
    cap(p,'obsidian',4.14,4.23)
    cut(h,'rock',R(-.034,2.131,2.514,.442,0,-.517),R(1.166,3.249,3.097,.511,0,-.378))
    bevel(h,'slate',0,.836,-2.029,.798,1.378,.668)
    h.box('iron_edge',0,.681,-2.374,.435,1.148,.123)
    for s in S:
        h.box('rock',s*.936,.766,-1.889,1.036,.821,.439,ry=-s*18)
        h.box('obsidian',s*1.419,1.94,-1.113,.322,1.493,1.135,rz=s*7)
        h.box('obsidian',s*1.764,2.339,-.932,.471,1.541,1.114,rz=s*9)
    bevel(h,'rock',0,3.358,0,4.698,1.517,4.242,corner=.18)
    bevel(h,'iron_edge',0,2.959,-.087,4.982,.464,4.376)
    bevel(h,'obsidian',0,3.987,0,4.608,.342,4.073)
    for s in S:
        h.box('obsidian',s*2.209,4.329,-.129,.712,1.727,1.551)
        h.box('rock',s*2.201,5.132,-.129,.733,.221,1.622)
        h.box('rock',s*2.628,4.019,.784,.758,.812,1.117)
        h.box('gold',s*2.413,1.146,-.783,.541,.857,1.146)
    bevel(h,'obsidian',0,4.621,0,1.09,1.451,1.424)
    bevel(h,'rock',0,5.362,0,1.176,.172,1.569)
    gem(h,'strata','sun',0,3.499,-2.43,.839)
    # The short strands turn with the jaw. Below the gold ferrules the
    # thick plaits lie against the cuirass even when the head turns.
    for s in S:
        for j in range(3):
            h.box('obsidian',s*(1.868+.193*j),1.96-.516*j,-1.469,.814,.804,.796,rz=s*26)
        bevel(h,'strata',s*2.237,.764,-1.694,.667,.681,.79)
        h.box('obsidian',s*2.383,.316,-1.75,.911,.771,.916,rz=s*22)
        for j in range(10):
            x=s*(2.276-.046*j+.098*(-1)**j)
            y=6.062-.611*j
            z=-2.216-1.176*min(j/3,1)
            a=p.chest
            a.box('obsidian',x,y,z,1.027,1.016,.977,rz=s*(29 if j%2 else -32))
            direction=s*(-1)**j
            bevel(a,'plait',x+direction*.172,y-.04,z-.441,.796,.868,.532,.267,
                  rz=-direction*33,north='twist')
            if j in (1,2,5,6,7):
                strip(a,'plait',(x-.28*direction,y-.412,z-.648),
                      (x+.47*direction,y+.123,z-.713),.186,.156,end=(.119,.108))
            if j in (4,8):
                bevel(a,'strata',x,y-.111,z-.164,1.209,.708,1.389)
                a.box('vent',x-.071*s,y-.001,z-.826,.509,.411,.148)
        p.chest.box('obsidian',s*1.988,.098,-3.119,.871,1.284,.816,rz=-s*16)
    for s in S:
        for j in range(4):
            p.ponytail.box('obsidian',s*(1.018+.178*j),-3.299-.834*j,-2.844,
                           1.566,1.819,1.496,rz=s*(21 if j%2 else -27))


def armour(p):
    m=p.measure
    bands(p.torso,'rock',R(-.21,5.418,4.231,.77),R(3.174,5.732,4.232,.744),R(4.54,5.92,4.467,.828))
    bands(p.chest,'rock',R(-.674,5.511,4.13,.723),R(1.412,6.794,4.947,.737),
          R(2.997,7.206,4.999,.819),R(4.378,6.998,4.279,.881))
    cut(p.chest,'skin',R(4.03,3.402,2.52,.681,0,-.164),R(6.183,2.201,2.028,.421))
    cut(p.chest,'slate',R(1.209,4.16,.371,.159,0,-2.512),R(4.282,5.56,.489,.144,0,-2.271),
        north='mantle')
    cut(p.chest,'slate',R(.137,4.641,.284,.111,0,2.39),R(3.883,6.037,.346,.12,0,2.344),south='cliff')
    for s in S:
        strip(p.chest,'strata',(s*.669,1.281,-2.477),(s*2.701,.56,-2.141),.337,.447)
    p.chest.box('strata',0,1.337,-2.604,1.398,.411,.402)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'skin',R(-m.upper-.42,2.077,2.453,.472),R(-3.881,2.218,2.391,.508),
              R(-2.607,2.944,2.873,.659),R(-.417,3.064,3.104,.711),R(.77,2.317,2.661,.491))
        cut(a,'skin',R(-3.627,1.839,.816,.28,-.091*s,-.977),
            R(-1.927,2.333,1.62,.42,.063*s,-.964))
        # The arm already flares out at rest. Counter its lean so
        # the four close-fitting plates form one sweeping shoulder.
        for i in range(4):
            d=4.288-i*.209
            w=3.292-i*.151
            x=(.972-i*.331)*s
            y=-2.177+i*1.176
            a0=-s*(38-i*1.91)
            plate='cliff' if s>0 else 'mantle'
            bevel(a,'rock',x,y,0,w,1.827,d,corner=.174,rz=a0,
                  north='fault'+str(i),south=plate if i==2 else 'rock')
            pad(a,'slate','iron_edge',x+s*.234,y+.306,0,w+.067,d+.076,.758,a0)
            if i in (1,2):
                # Branches meet the fault in the lower plate.
                path=[(-1.393,.731),(-.437,.256),(-.517,.59),(.297,.076),
                      (.201,-.387),(.741,-.83),(1.433,-1.065)]
                z=-d*.524
                if i==2:
                    path=[(-.146,-.687),(.663,-.412),(1.051,-.752),(1.506,-.931)]
                a.path('strata',[(x+u*s,y+v,z) for u,v in path],.293,.349)
                a.path('vent',[(x+u*s,y+v,z-.122) for u,v in path],.174,.188)
                if i==1:
                    a.path('sun',[(x+u*s,y+v,z-.178) for u,v in path[2:5]],.097,.122)
        cut(f,'skin',R(-m.reach+.541,1.692,1.889,.477),R(.463,2.228,2.431,.521))
        cut(f,'rock',R(-4.329,2.107,2.057,.391),R(-.311,3.096,3.024,.64))
        for j in range(3):
            width=2.504+j*.338
            pad(f,'rock','iron_edge',.038*s,-3.643+j*1.18,0,width,width+.241,.918,-s*(4+j*4))
        f.box('slate',0,-2.144,-1.611,.872,3.099,.61,rz=s*4)
        f.path('strata',[(-s*.426,-2.87,-1.951),(s*.213,-2.407,-2),
                          (s*.111,-1.638,-2.031),(s*.56,-1.289,-2.074)],.226,.173)
        hand(p,b,s,'rock','skin',curve=.54)


def cinch(p):
    a=p.hips
    y=p.measure.sash
    bevel(a,'obsidian',0,y,0,6.199,1.932,4.954)
    for k in range(2):
        bevel(a,'cord',0,y+.057+k*.598,0,6.263,.65,5.122,rz=3-k*4)
        for j in range(8):
            a.box('cord',-2.274+j*.589,y+.091+.528*k,-2.453,
                  .571,.713,.362,rz=32-65*k)
    for i in range(2):
        x=.097+i*.301
        a.path('cord',[(x-1.162,y-.736,-2.519),(x-.681,y+.446,-2.944),(x+.377,y+.52,-3.192),
                       (x+1.002,y-.261,-3.19),(x-.238,y-.823,-3.282),(x-.727,y-1.697,-3.486)],.489,.548)
    for k in range(6):
        x=-1.952+.686*k
        bevel(a,'cord',x,y+.283,-2.871,.777,.971,.682,.296,rz=32)
        strip(a,'strata',(x-.28,y+.22,-3.193),(x+.064,y+.659,-3.167),
              .119,.159,end=(.087,.089))
    b=p.ribbons
    for k in range(2):
        x=.872+k*1.237
        y=-4.913-k*.707
        b.path('cord',[(.149,-.876,-1.113),(x-.487,-1.682,-1.022),(x,-2.864,-1.243),(x,y,-1.294)],.629,.593,.086)
        bevel(b,'strata',x,y,-1.277,.903,1.113,.947)
        if k:tassel(b,'strata','cord',x,y-.428,-1.266,2.373,.831)
    b.path('cord',[(-.471,-.811,-.988),(-1.571,-1.822,-1.11),(-1.491,-2.581,-1.054),
                   (-.711,-2.867,-1.19),(-.568,-2.438,-1.271)],.474,.58)


def greaves(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'rock',R(-m.thigh-.525,5.051,5.342,1.152,s*.427),R(-m.thigh+.319,5.103,5.364,1.135,s*.392),
              R(-3.696,4.697,4.962,.926,s*.241),R(1.768,3.854,4.829,.759))
        bands(b,'rock',R(-m.calf+3.547,3.424,3.521,.616),R(-m.calf+4.129,4.413,4.48,.947),
              R(-m.calf+5.399,5.239,5.484,1.14,s*.391),R(.581,5.147,5.367,1.109,s*.42))
        cut(b,'obsidian',R(-m.calf-.519,2.128,2.317,.489),R(-m.calf+4.216,2.867,2.822,.617))
        for i in range(2):
            w=2.856+.257*i
            pad(b,'rock','slate',0,-m.calf+.665+2.236*i,.019,w,w+.15,.673,-s*6)
            b.box('strata',-.237*s,-m.calf+.771+2.229*i,-w*.54,.722,.798,.386)
        shoe(p,c,s,'rock','obsidian','iron_edge')
        for j in (-1,0,1):
            c.box('slate',j*.711,-1.05,-2.007,.609,1.103,1.06,rx=13)
        # Overlapping flake armour separates at the knee. A darker
        # rear panel rolls away with the previous cut's momentum.
        # The inner lip breaks forward past the cloth. Successive
        # tiles have a visible undercut, not a continuous sheet.
        for row in range(5):
            x=s*(.687+row*.385)
            y=1.418-1.733*row
            z=-2.598-.161*row
            cut(a,'obsidian',R(y-1.509,2.353,.543,.181,x,z,-.347*s),
                R(y+.868,2.193,.477,.136,x-.462*s,z+.378))
            cut(a,'rock',R(y-1.382,2.464,.499,.141,x-.053*s,z-.208,-.328*s),
                R(y+.714,2.257,.39,.133,x-.419*s,z+.222),
                north='left_layer' if row in (0,2,4) else 'right_layer')
            # A narrower, higher outer lap leaves the centre ridge free.
            cut(a,'slate',R(y-.946,1.263,.521,.145,x+.868*s,z-.448,-.273*s),
                R(y+.811,1.071,.447,.147,x+.341*s,z+.084))
            metal='strata' if row in (1,4) else 'iron_edge'
            strip(a,metal,(x+.271*s,y-.794,z-.713),
                (x+1.467*s,y-1.062,z-.677),.196,.211,end=(.235,.217))
            strip(a,metal,(x-1.251*s,y-1.049,z-.463),
                (x-.321*s,y-1.451,z-.506),.223,.201,end=(.272,.238))
            strip(a,'slate',(x-.331*s,y-1.308,z-.501),
                (x+.631*s,y-1.074,z-.513),.261,.214)
            cut(a,'rock',R(y-1.207,1.221,4.137,.439,x+1.077*s,.064,-s*.398),
                R(y+.887,1.032,3.839,.41,x+.699*s,.159))
        cut(t,'rock',R(-8.882,5.291,.568,.167,s*.781,1.452,-s*.399),R(2.594,3.162,.623,.182,0,.674),south='mantle')
    cut(p.hips,'cord',R(-7.708,3.886,.496,.177,.039,-3.332),
        R(2.587,3.049,.395,.11,.149,-2.492),north='landfall')
    cut(p.hips,'cord',R(-9.172,2.446,.549,.136,-.376,-2.977,.546),
        R(-7.21,3.493,.502,.16,.026,-2.939))


def robe(p):
    dyes(p)
    crown(p)
    armour(p)
    cinch(p)
    greaves(p)
    sheath(p,'obsidian','strata','cord')
