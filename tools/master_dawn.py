"""The elder at sunrise. Separate rays on an open arc, soft white
feathers, a low pair of open cuffs, and the sun over a bank of clouds."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import hand,colours,sheath,shoe
from master_needle import S,Loom,cap,cheeks,belt,torso


def dyes(p):
    colours(p,{
        'skin':'532127 753222 984e2f b86b42 dd8d5b',
        'lip':'581f1c 6a261c 813322 9f4931 ad5c42',
        'snow':'9c736f c1978a edd6d2 fff7eb fffefb',
        'cloud':'9a6f58 bc8b72 dbad89 f5d8b3 fff8db',
        'cream':'8d6044 b08362 d6ab7c edbb81 ffe5b2',
        'linen':'986f5b bf9274 e0b492 fde2bd fff6d6',
        'gold':'7e3310 ae5216 d8821d ffa835 ffd66c',
        'gold_light':'9b5110 ca7717 ee9c20 ffbd45 ffe298',
        'sunset':'641913 932d12 c75117 eb681f f99533',
        'sunrise':'8d3418 b44b18 eb651a f9962c ffd164'
    })
    a=Loom(p,'dawn',46,76,'linen',3,12)
    for i in range(11):
        phi=(i-5)*pi/10
        a.line('gold',(23+17*sin(phi),54-17*cos(phi)),(23+25*sin(phi),54-25*cos(phi)),r=1)
    a.dot('cream',23,54,4,18)
    a.dot('sunrise',23,54,2,16)
    a.fill('sunset',(0,53),(45,53),(45,75),(0,75),v=2)
    a.line('gold',(0,0),(1,74),(44,74),(45,0),r=1)
    for x,y,r in ((8,57,9),(23,61,10),(37,58,7),(26,69,9),(8,71,8),(39,67,9)):
        a.arc('cream',x,y,r,r*.77,161,349,v=4,r=2)
        a.line('cream',(x-r-1,y+1),(x+r-2,y+1),v=4,r=1)
        a.arc('gold_light',x,y,r*.71,r*.497,174,352,v=3)
    a.line('gold_light',(24,68),(41,66),(41,60))
    a=Loom(p,'priest',25,41,'linen',3,9)
    a.outline('gold',2)
    a.line('gold_light',(4,38),(4,30),(12,30),(12,36),(9,36),(9,34),r=1)
    a=Loom(p,'robes',18,40,'sunset',2,10)
    a.fill('sunset',(6,0),(10,4),(11,39),(4,39),v=3)
    a=Loom(p,'feather',12,20,'snow',3,9)
    a.fill('snow',(0,11),(10,19),(0,19),v=1)
    a.line('snow',(9,3),(4,17),v=4)
    a.line('snow',(6,1),(6,18),v=4)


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
                  (x+1.696*sin(phi),y+1.696*cos(phi),z),.321,.411,end=(.229,.311))
        bevel(a,'gold',x,y,z,r*2.139,.476,r*2.139,.299,rx=90)
        bevel(a,'gold_light',x,y,z-.239,r*1.471,.478,r*1.471,.299,rx=90)
        bevel(a,'sun',x-.114,y+.126,z-.486,.279,.186,.29,.264,rx=90)


def beard(p):
    h=p.head
    cheeks(p,1.971,.786,.214,-4,.267,jaw=.616,smile=7,old=True)
    cap(p,'snow',3.863,3.846)
    for s in S:
        for i in range(4):
            y=2.892-i*.774
            bevel(h,'snow',s*(1.689+i*.081),y,.068,.776,1.043,2.083,rz=s*(13-i*7))
        bevel(h,'skin',s*1.829,1.175,-.703,.611,.861,.74)
        bevel(h,'lip',s*1.841,1.237,-1.046,.309,.529,.129)
        strip(h,'snow',(s*.147,2.481,-1.739),(s*.793,2.569,-1.737),.358,.291)
        strip(h,'snow',(s*.832,2.571,-1.741),(s*1.303,2.497,-1.644),.277,.288)
        strip(h,'snow',(s*.021,1.299,-1.801),(s*.829,1.186,-1.793),.344,.347)
        strip(h,'snow',(s*.765,1.219,-1.793),(s*.967,.851,-1.723),.376,.399)
        for j in range(3):
            x=s*(.461+j*.411)
            y=.097+j*.198
            z=-1.682+.239*j
            bevel(h,'snow',x,y,z,.741,1.381-j*.127,.811,rz=s*(11+j))
            bevel(h,'snow',s*(.143+j*.618),3.891-j*.351,-1.218,.824,.819,.971,rz=s*15)
    h.box('lip',0,1.421,-1.697,.517,.193,.114)
    h.box('skin',0,1.577,-1.807,.543,.251,.191)
    h.box('tooth',0,1.006,-1.647,1.219,.107,.183,rz=1)
    bevel(h,'snow',0,-.016,-1.789,.977,1.119,.876)
    bevel(h,'snow',.219,3.649,-1.656,.722,.808,.764,rz=13)
    sun(h,0,2.143,.718,3.276,True)


def vestments(p):
    m=torso(p,'linen','skin',depth=3.219)
    a=p.chest
    cut(a,'cream',R(-.829,2.134,.491,.164,0,-1.771),R(3.878,2.416,.513,.18,0,-1.566))
    bevel(a,'snow',0,4.449,.499,5.739,1.571,2.044)
    for s in S:
        strip(a,'snow',(s*1.516,4.576,-.948),(s*3.713,3.894,-.428),1.11,1.641)
        strip(a,'gold',(s*1.912,4.654,-1.347),(-s*1.981,1.241,-1.847),.214,.249)
        strip(a,'gold',(s*.228,2.584,-1.998),(s*2.531,.331,-1.451),.128,.173)
        for j in range(4):
            x=s*(1.349+j*.541)
            y=4.921-j*.46
            for k in range(2):
                cut(a,'snow',R(y-1.38-k*.673,.43,.641,.189,x+s*.837,-1.478-k*.413,.283*s),
                    R(y+.579-k*.268,1.302,1.206,.298,x,-.974-k*.349),north='feather')
    sun(a,0,2.113,-2.099,.983,False)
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
    for s,a,f,b in p.sides('arm','forearm','hand'):
        cut(a,'linen',R(-4.816,2.563,2.813,.578),R(.461,2.471,2.764,.527))
        # Overlapping flight feathers, with a short, rose-shadowed
        # layer on top and individual raised spines below the collar.
        for i in range(3):
            for j in range(3):
                x=s*(.039+j*.518)
                y=.681-i*1.221
                z=-1.418+j*.872
                out=(1.317+.178*i+.132*j)*s
                cut(a,'snow',R(y-2.214-.264*j,.316,.536,.13,x+out,z-.316,-.617*s),
                    R(y,1.597,1.696,.411,x,z),north='feather')
                if j==0:
                    strip(a,'snow',(x+.064*s,y-.046,z-.856),
                        (x+out*.927,y-2.116,z-.609),.116,.155)
                    cut(a,'snow',
                        R(y-1.149,.419,.447,.115,x+.904*s,z-.761,-.192*s),
                        R(y+.509,1.498,.657,.206,x-.244*s,z-.661),north='feather')
                if j==1:
                    cut(a,'snow',R(y-1.562,.33,.57,.152,x+1.988*s,z-.693,.357*s),
                        R(y+.361,1.477,1.066,.342,x+.234*s,z-.434),north='feather')
        for j in range(3):
            y=-12.648-j*.548
            x=-s*(2.078-j*.451)
            cut(a,'linen',R(y,1.929,.927,.268,x,-.716+j*.614,-.512*s),
                R(-3.081,1.424,.729,.228,.011,-1.129+j*.756),north='priest')
        cut(a,'linen',R(-12.647,.971,.697,.237,-s*2.469,-2.037,-s*.511),
            R(-5.119,.898,.641,.233,-s*.177,-1.781))
        strip(a,'gold',(-s*1.891,-12.138,-2.376),(-s*.027,-5.149,-2.043),.211,.136)
        cut(f,'linen',R(-4.014,3.196,3.373,.668),
            R(.373,2.437,2.763,.536))
        for i in range(3):
            w=3.319-i*.141
            bevel(f,'gold_light',0,-3.899+i*.834,.023,w,.381,w+.284)
        bevel(f,'cream',0,-4.087,.041,2.916,.367,3.118)
        bevel(f,'skin',0,-4.174,.037,1.361,1.143,1.423)
        hand(p,b,s,curve=.429,fan=.514)


def robe_layers(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        cut(a,'sunset',R(-m.thigh-.683,3.966,4.377,.78,.231*s,.093),
            R(2.471,2.771,3.867,.577),north='robes')
        cut(b,'sunset',R(-m.calf-.879,4.653,4.629,.827,.059*s,.073),
            R(.342,3.764,4.146,.742,.197*s,.082),north='robes')
        shoe(p,c,s,'linen','gold','gold_light')
        cut(t,'sunset',R(-14.011,4.081,.851,.251,s*1.497,1.006,-.126*s),
            R(2.293,2.386,.576,.169,.076*s,.358),south='robes')
        for j in range(3):
            x=s*(1.414+j*.417)
            y=-8.241-2.207*j
            cut(a,'linen',R(y,2.719,3.819,.769,x,.261,.398*s),
                R(2.961,1.212,3.114,.476,.316*s,.039),north='priest')
            cut(a,'linen',R(y+.783,2.511,.538,.162,x-.422*s,-2.174+j*.204,.187*s),
                R(2.931,1.478,.427,.136,.281*s,-1.801+.091*j),north='priest')
        cut(a,'snow',R(-3.377,1.839,.422,.144,s*.638,-2.059,.43*s),
            R(3.217,.899,.472,.127,-s*.258,-1.74))
    cut(p.hips,'sunset',R(-13.883,4.912,.719,.216,.15,-2.454),
        R(2.609,2.778,.557,.156,.431,-1.846),north='robes')
    cut(p.hips,'linen',R(-11.436,5.236,.561,.222,.254,-2.989,.237),
        R(2.277,2.498,.476,.184,.411,-2.072),north='dawn')


def robe(p):
    dyes(p)
    beard(p)
    vestments(p)
    robe_layers(p)
    sheath(p,'cream','gold','sunset')
