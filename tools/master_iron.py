"""The iron pilgrim. A stepped bell helmet and face plates, raised
silver edges, square strap buckles and one broken chain at the waist."""
from math import sin,cos,radians
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath
from master_needle import S,Loom,belt,stockings,torso,pad


def forge(p):
    colours(p,{
        'void':'09080c 100d13 17131a 211c21 362a31',
        'steel':'30252f 594e59 8a7a81 b4a6a4 ecd7c5',
        'coal':'18151d 271f29 372f39 56444b 766064',
        'plate':'271e29 493b4b 756571 a2929a d2bdbd',
        'rim':'533d44 8a747e bb9fa1 e2c8bf f7e5d7',
        'rivet':'483337 6f5556 a38982 dbbcaa ffe9d5',
        'leather':'25151d 3a2222 572e28 7c4832 a5633f',
        'hide':'24141d 36222a 4a2d2b 684038 875844',
        'buckle':'714327 a96532 d5914c f8bb69 ffdc8d',
        'wool':'181419 241b23 342831 49353b 695056'
    })
    a=Loom(p,'face_iron',13,16,'steel',2,0)
    a.fill('plate',(7,0),(12,0),(12,16),(9,16),v=2)
    a.line('steel',(1,2),(1,12),(2,14),v=3)
    a.line('coal',(1,0),(12,0),v=2)
    for i in range(3):
        a=Loom(p,'anvil'+str(i),25,17,'plate',1+i,0)
        a.fill('steel',(2,1),(8,1),(14,16),(6,16),v=i+1)
        a.fill('coal',(17,0),(24,0),(24,14),(21,14),v=1)
        a.line('rim',(0,1),(23,1),v=i+2)
        a.line('steel',(2,1),(7,16),v=i+1)
        a.line('coal',(0,14),(24,14),v=1)
        a.line('rim',(0,16),(24,16),v=i+1)
    a=Loom(p,'mail',36,14,'coal',1,7)
    for j in range(4):
        for i in range(7):
            x=6*i+(3 if j%2 else 0)
            y=3*j
            a.arc('steel',x,y,2,2,0,180,v=3)
            a.line('coal',(x-2,y-2),(x-2,y),(x+2,y),(x+2,y-2),v=1)
    a=Loom(p,'leatherwork',28,8,'leather',3,9)
    a.line('hide',(0,0),(27,0),v=3)
    a.line('hide',(0,7),(27,7),v=1)
    for x in (3,10,17,24):
        a.dot('hide',x,4,1,1)
        a.dot('rivet',x,3,3)
    a.line('leather',(0,1),(27,1),v=4)


def helm(p):
    h=p.head
    bands(h,'void',R(-1.192,2.419,2.653,.624),R(-.121,3.217,3.459,.797),
          R(2.489,3.971,3.852,.81),R(3.511,3.249,3.479,.724))
    for s in S:
        cut(h,'coal',R(-.693,1.148,3.661,.371,s*1.811,.101,-.223*s),
            R(2.897,1.067,4.089,.367,s*1.852,.143))
        cut(h,'plate',R(-.172,1.518,.565,.197,s*.819,-1.896,.419*s),
            R(1.453,1.462,.539,.171,s*.864,-2.053,.201*s),north='face_iron')
        strip(h,'plate',(s*.153,-.464,-2.179),(s*.169,1.292,-2.351),.142,.131)
        strip(h,'steel',(s*.191,1.323,-2.341),(s*1.572,1.606,-2.311),.127,.14)
        h.box('rivet',s*1.302,1.171,-2.261,.151,.171,.106,rz=8*s)
        h.box('chalk',s*.873,1.892,-2.031,1.071,.196,.227,rz=6*s)
        h.box('chalk',s*1.309,1.979,-1.821,.241,.122,.128,rz=s*16)
    # Each plane of the brim flows into the next. The underside
    # overhangs the opening above the eyes.
    bands(h,['void','plate','coal','steel','plate','coal','rim','plate','rim','coal'],
          R(2.006,8.459,7.321,2.171),R(2.171,8.641,7.537,2.136),
          R(2.527,8.662,7.549,2.141),R(2.599,8.289,7.387,2.098),
          R(3.106,6.531,6.014,1.627),R(3.739,4.831,4.583,1.216),
          R(4.129,4.147,4.064,1.037),R(4.201,4.194,4.089,1.069),
          R(5.063,4.193,4.081,1.067),R(5.291,3.254,3.138,.856),
          R(5.432,1.472,1.403,.373))
    bevel(h,'plate',0,-.276,-1.617,1.608,.312,.449)
    for j in range(5):
        x=(j-2)*1.282
        h.box('rim',x,2.583,-3.661+.197*abs(j-2),.273,.172,.246)
        bevel(h,'rivet',x*.807,3.211,-2.866+.081*abs(j-2),.219,.249,.381)
    for j,w in enumerate((1.247,.956,1.326,1.171)):
        bevel(h,'rim' if j==3 else 'plate',0,5.378+j*.356,0,w,.374,w)
    for s in S:
        bevel(h,'plate',s*2.207,1.244,.267,.344,1.637,1.791)
        bevel(h,'steel',s*2.141,.164,-.231,.433,.437,1.189)


def mail(p):
    a=p.chest
    bands(a,'coal',R(3.493,4.491,3.668,.821),R(4.351,5.338,4.21,1.117),
          R(4.968,5.371,4.692,1.173),R(5.713,4.713,4.156,.958),north='mail',south='mail')
    for s in S:
        for j in range(5):
            x=s*(.306+j*.529)
            y=3.578+.263*j
            z=-2.376+j*j*.036
            a.box('plate',x,y+.278,z,.637,.631,.654,rz=s*24)
            a.path('steel',[(x-.318,y+.229,z-.236),(x-.131,y-.131,z-.316),
                            (x+.289,y-.16,z-.344),(x+.354,y+.223,z-.31)],.131,.149)
            a.box('coal',x-.133,y+.669,z-.288,.582,.687,.613,rz=s*52)
            a.box('steel',x+.231,y+.549,z-.519,.168,.547,.254,rz=s*19)
            a.box('steel',x+.068,y+.752,z-.488,.421,.151,.317,rz=s*32)
            if j<4:
                # The middle row passes across the plate behind the
                # raised links. Pull each low ring into its neighbour.
                dx=s*.244
                a.path('rim',[(x+dx-.254,y+.237,z-.623),(x+dx,y+.137,z-.681),
                    (x+dx+.211,y+.279,z-.611),(x+dx+.124,y+.603,z-.583),
                    (x+dx-.193,y+.622,z-.592),(x+dx-.254,y+.237,z-.623)],.114,.124)


def chest(p):
    m=torso(p,'plate','void',depth=4.116,collar=1.476)
    a=p.chest
    cut(a,'plate',R(-.074,4.584,.457,.157,0,-1.917),R(4.707,5.666,.729,.246,0,-1.873),
        north='anvil0')
    for s in S:
        cut(a,'plate',R(.329,1.208,.427,.143,s*1.917,-2.041,-.48*s),
            R(2.689,1.942,.486,.184,s*1.779,-2.116,-.626*s),north='anvil1')
    # The free end returns under the ring at the armpit. The tongue
    # crosses the breast diagonally above the three waist straps.
    strip(a,'hide',(-2.754,.874,-2.678),(1.492,3.576,-2.567),1.053,.354)
    strip(a,'leather',(-2.741,.903,-2.813),(1.517,3.593,-2.684),.827,.261)
    for i in range(5):
        u=-2.382+i*.761
        bevel(a,'rivet',u,1.197+i*.483,-2.974+i*.021,.149,.187,.143)
    for s in S:
        bevel(a,'hide',s*2.264,.473,-2.261,1.048,1.061,.536,rz=-s*18)
        bevel(a,'steel',s*2.26,.484,-2.591,.309,.293,.218)
    for j in range(2):
        a.box('rivet',-.947+j*.531,1.952+j*.344,-2.923,.17,1.116,.192,rz=32)
    mail(p)
    for j in range(3):
        y=.466+j*1.823
        w=4.993+j*.296
        d=4.691+j*.214
        a=p.chest if j==2 else p.torso
        if j==2:y-=4
        bevel(a,'hide',0,y,0,w,1.31,d,.212)
        bevel(a,'leather',.014,y,-.054,w-.044,1.079,d+.158,.212,north='leatherwork')
        x=.072+.12*j
        z=-d*.5-.231
        for s in S:
            a.box('buckle',x,y+s*.506,z,1.441,.215,.277)
            a.box('buckle',x+s*.664,y,z,.197,1.098,.276)
        a.box('buckle',x-.327,y,z-.021,.439,.113,.344)
        for s in S:
            a.box('rivet',s*1.715,y,z+.094,.177,.186,.137)


def pauldrons(p):
    m=p.measure
    for s,a,f,b in p.sides('arm','forearm','hand'):
        cut(a,'coal',R(-m.upper-.612,1.744,2.014,.432),R(.591,2.489,2.487,.569))
        bevel(a,'leather',0,-2.889,.029,2.149,.637,2.347,rz=s*8)
        for j in range(4 if s<0 else 3):
            wide=s<0
            x=(.367+j*.149)*s
            y=1.031-j*1.291 if wide else .121-j*.892
            w=4.567-j*.442 if wide else 2.47-j*.172
            d=4.826-j*.487 if wide else 3.082-j*.273
            ang=-s*(34-j*1.72 if wide else 35-j*2)
            co,si=cos(radians(ang)),sin(radians(ang))
            high=1.717 if wide else 1.266
            bevel(a,'plate',x,y,0,w,high,d,.193,rz=ang,north='anvil1' if j>1 else 'anvil2')
            # All the rims and studs follow the plate, including the
            # reflected pauldron and its shorter last two scales.
            for edge in S:
                v=edge*high*.446
                bevel(a,'rim' if edge==1 else 'coal',x-si*v,y+co*v,0,w+.11,.235,d+.166,.193,rz=ang)
            if j<3:
                for q in S if wide else (0,):
                    u,v=x+q*w*.226*co,y+q*w*.226*si
                    bevel(a,'coal',u,v,-d*.505,.557,.589,.36,rz=ang)
                    bevel(a,'rivet',u,v,-d*.51-.148,.454,.442,.366,rz=ang)
                    a.box('rim',u-.048,v+.128,-d*.51-.331,.272,.112,.108,rz=ang)
        cut(f,'plate',R(.669-m.reach,1.421,1.633,.339),R(.281,2.196,2.524,.494),north='anvil1')
        for j in range(2):
            w=1.887+j*.897
            pad(f,'rim','steel',0,-3.768+j*2.921,0,w,w+.237,.597+j*.133,-s*(6+j*5))
        if s<0:
            pad(f,'rim','plate',0,-2.217,0,2.379,2.519,.581,7)
        strip(f,'rim',(-.017,-3.828,-.93),(.111,-.339,-1.417),.239,.214)
        bevel(f,'plate',0,-4.24,-.177,1.931,.541,1.912)
        hand(p,b,s,'coal','coal',curve=.633,fan=.418)
        i=len(b.boxes)
        cut(b,'steel',R(-1.036,1.852,.618,.181,0,-.524,s*.207),
            R(.127,1.697,.463,.157,0,-.329),north='anvil0')
        p.relaxed.update(id(q) for q in b.boxes[i:])


def chain(p):
    a=p.ribbons
    # Broad oblong links alternate with edge-on ones. A turned
    # link threads the hole above, the last link has a broken end.
    for i in range(8):
        x=.687+i*.464
        y=-2.653-i*.947
        z=-.819-i*.141
        cross=.102 if i%2==0 else .417
        depth=.371 if i%2==0 else .078
        def bend(u,v):
            return (x+.901*u*cross+.436*v,y+.436*u*cross-.901*v,z+depth*u-.117*v)
        points=[bend(u,v) for u,v in ((-1,.393),(-1,-.393),(-.571,-.718),
                                    (.571,-.718),(1,-.393),(1,.393),(.571,.718),(-.571,.718))]
        if i<7:points.append(points[0])
        for j,(start,end) in enumerate(zip(points,points[1:])):
            strip(a,'steel' if j in (0,1,2,3) else 'plate',start,end,.272,.263)
        if i%2:
            strip(a,'rim',bend(-1.228,-.378),bend(-1.228,.388),.121,.279)
    strip(a,'plate',(.216,-1.527,-.744),(.687,-2.428,-.786),.236,.242)


def tassets(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'coal','coal','plate','coal',size=1.174,welt='steel')
        cut(t,'wool',R(-9.51,4.531,.851,.289,s*.247,.817,-s*.471),R(2.148,2.798,.659,.214,0,.467))
        for j in range(2):
            y=-2.284-j*1.962
            x=s*(.68+.127*j)
            z=-.236+j*.136
            cut(a,'plate',R(y,3.398+j*.203,3.848,.637,x,z,-s*.307),
                R(.267,2.973,3.071,.655,.043*s,.063),north='anvil2' if j==0 else 'anvil0')
            bevel(a,'rim',x,y+.094,z-1.904,2.336,.198,.23,rz=-s*17)
            bevel(a,'rivet',x,y+.752,z-1.945,.264,.294,.2)
        if s<0:
            cut(a,'plate',R(-6.013,3.978,3.966,.887,-.783,-.074,.383),
                R(-3.197,2.713,3.139,.654,-.487,-.038),north='anvil1')
            cut(b,'plate',R(-m.calf-.242,1.931,2.021,.43),R(.329,2.581,2.732,.639),north='anvil1')
            bevel(b,'plate',0,-.311,-1.096,2.696,1.713,1.837,rz=-17,north='anvil2')
            for j in range(2):bevel(b,'steel' if j==0 else 'plate',0,-m.calf+.534+j*2.274,0,2.581+j*.513,.747,2.713+j*.484,rz=-9)
            strip(b,'steel',(0,-m.calf+.616,-1.119),(.051,-.461,-1.478),.167,.211)
        else:
            for j in range(3):
                x=(j-1)*1.131
                y=-9.817+j*.539
                cut(a,'wool',R(y,1.463,.439,.171,x,-1.554,.427),R(-2.513,1.236,.437,.148,.237*x,-1.639))
                cut(a,'wool',R(y-.767,.251,.171,.041,x-.731,-1.571),R(y+.793,1.442,.467,.16,x,-1.633))
            bevel(b,'plate',0,-m.calf+.373,0,2.198,.717,2.266,rz=9)
        bevel(c,'plate',0,-1.241,-2.117,2.631,1.197,1.484,.174,rx=9,north='anvil1')
        for j in S:bevel(c,'rivet',j*.676,-1.179,-2.916,.214,.232,.234)
    cut(p.hips,'plate',R(-4.487,1.967,.617,.189,-.179,-2.301,-.491),
        R(.037,1.869,.508,.161,-.271,-2.112),north='anvil0')
    cut(p.hips,'steel',R(-2.279,1.594,.718,.175,-.293,-2.461,-.218),
        R(.263,1.421,.519,.188,-.274,-2.293),north='anvil1')


def robe(p):
    forge(p)
    helm(p)
    chest(p)
    pauldrons(p)
    chain(p)
    tassets(p)
    sheath(p,'coal','steel','leather')
