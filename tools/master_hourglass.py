"""The keeper of the glass. Two little clock faces, one driven wheel
on the heavy side and a sandglass suspended on the pin of the hat."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath
from master_needle import S,Loom,cheeks,cap,stockings,torso,belt


def dye(p):
    colours(p,{
        'skin':'7e392c b15436 d67a4d f3a375 ffc99b',
        'beard':'695361 957a7b bfa8a6 e0cac2 f6e3d5',
        'snow':'7f686b a08b88 cab3aa f2dfcd fff8e4',
        'lip':'6c2921 9d4431 aa5132 b16141 c36846',
        'coal':'100d15 1d1317 251411 3d221e 573526',
        'rosewood':'200f16 2e1a1b 432928 623832 895339',
        'chocolate':'1b1118 2c1c20 40282a 5c3930 875239',
        'indigo':'141826 20263e 323555 4f5373 757588',
        'bronze':'3f1d16 6a351d a15b2f c98242 e2a751',
        'gold':'692c14 924619 c4732f f6a64b ffd16f',
        'ore':'63301c 8f461e b56521 d88529 e99e41',
        'vellum':'986048 b67a57 d49970 eaba93 ffd9b2',
        'sand':'995625 c37827 ec9a33 fdc353 fff4ab'
    })
    a=Loom(p,'scroll',21,68,'vellum',3,8)
    a.outline('bronze',1,2)
    for y in (28,47):a.line('rosewood',(6,y),(15,y),v=2,r=1)
    a.line('bronze',(7,28),(7,33),(14,41),(14,47),v=2)
    a.line('bronze',(14,28),(14,33),(7,41),(7,47),v=2)
    a.fill('ore',(8,33),(13,33),(10,37))
    a.fill('ore',(8,46),(13,46),(10,42))
    for x,s in ((2,1),(18,-1)):a.line('bronze',(x,61),(x+s*4,61),(x+s*4,64),(x+s*2,64),(x+s*2,63),v=2)
    a=Loom(p,'lapis',15,48,'indigo',2,9)
    a.line('bronze',(0,45),(14,45),v=3,r=1)
    a.line('bronze',(4,40),(7,40),(7,43),(4,43),(4,41),v=3)
    a=Loom(p,'cut_gold',13,24,'ore',3,7)
    a.outline('gold',1,3)
    a=Loom(p,'strap',9,18,'chocolate',2,9)
    a.line('bronze',(0,12),(8,12))


def clock(a,x,y,z,w):
    # Ivory dial, minute indices and hands are in the same face plane.
    a.hoop('bronze',x,y,z,.908*w,.276*w,.589*w,n=12)
    bevel(a,'bronze',x,y,z+.119,1.864*w,.547*w,1.838*w,.277,rx=90)
    bevel(a,'gold',x,y,z-.181,1.644*w,.216*w,1.648*w,.297,rx=90)
    for i in range(12):
        phi=i*pi/6
        a.box('rosewood',x+sin(phi)*w*.701,y+cos(phi)*w*.717,z-.346,
              .117*w,(.299 if i%3==0 else .161)*w,.149,rz=-i*30)
    for v,u in ((.019,.484),(-.367,.241)):
        strip(a,'rosewood',(x,y,z-.348),(x+v*w,y+u*w,z-.366),.121*w,.164)
    bevel(a,'bronze',x,y,z-.443,.248*w,.261*w,.163)


def hat(p):
    h=p.head
    cheeks(p,1.409,.778,.274,13,-.089,old=True,jaw=.583)
    cap(p,'beard',4.249,3.672)
    for s in S:
        for j in range(3):
            x=s*(1.476+j*.149)
            y=2.72-.524*j
            bevel(h,'beard',x,y,-.364,1.237,1.236,2.438,rz=-s*11)
        h.box('snow',s*1.06,1.918,-1.697,.714,.269,.169,rz=s*11)
        h.box('beard',s*.868,1.113,-1.584,.462,.066,.089,rz=s*7)
        strip(h,'snow',(.044*s,.698,-1.712),(.829*s,.183,-1.846),.572,.51,end=(.382,.33))
        strip(h,'beard',(.658*s,.311,-1.841),(s*1.068,-.111,-1.792),.481,.343,end=(.149,.192))
        strip(h,'beard',(s*1.287,.031,-.936),(s*1.729,1.031,-.299),.437,.771)
        clock(h,s*2.157,1.418,-1.657,.917)
        for k in S:bevel(h,'bronze',s*2.329,1.358+k*.768,-.356,.531,.447,.991)
    cut(h,'skin',R(.823,.632,.558,.167,0,-1.752),R(1.591,.389,.378,.109,0,-1.519))
    h.box('lip',0,.796,-1.986,.404,.124,.116)
    h.box('snow',0,-.112,-1.343,1.079,.552,.881)
    cut(h,'beard',R(-2.044,.164,.236,.047,0,-1.886),R(-.233,.85,.788,.238,0,-1.392))
    cut(h,'snow',R(-1.94,.137,.207,.046,.04,-1.974),R(-.421,.356,.261,.079,.073,-1.724))
    for i in range(5):
        x=(i-2)*.658
        h.box('beard' if i%2==0 else 'snow',x,3.042+.152*(i%2),-1.238,.838,.775,1.029,rz=18)
        h.box('snow',x,3.277,-1.398,.67,.511,.837,rz=18)
    bevel(h,'chocolate',0,4.37,0,3.107,1.72,3.246)
    for j in S:bevel(h,'bronze',0,4.378+j*.771,0,3.532,.286,3.538)
    bevel(h,'beard',-1.013,5.788,.219,2.434,1.187,2.493,rz=12)
    bevel(h,'snow',-.939,6.441,.261,1.717,.551,1.663,rz=16)
    h.box('rosewood',-.013,4.467,.156,5.411,.316,.413)
    for s in S:bevel(h,'bronze',s*2.779,4.459,.179,.677,.543,.731)
    for s in S:
        bevel(h,'bronze',.019,4.951+s*1.101,-1.836,1.909,.374,1.548)
        bevel(h,'gold',.006,4.966+s*1.113,-1.839,1.968,.211,1.592)
        h.box('gold',s*.734,4.944,-1.876,.159,2.134,.246)
        strip(h,'beard',(-.553*s,4.028,-2.134),(.552*s,5.925,-2.131),.083,.104)
    cut(h,'sand',R(4.069,1.036,.969,.269,0,-1.835),R(4.536,.143,.144,.037,0,-1.831))
    cut(h,'sand',R(4.971,.143,.168,.038,0,-1.824),R(5.491,1.074,1.047,.273,0,-1.812))
    h.box('sun',0,4.821,-1.899,.041,.819,.091)


def wheel(a):
    # Build teeth around a buried wooden hub. This gear is on the
    # jaw side of the wearer's right shoulder, not mirrored.
    x,y,z=-.467,-.217,-1.961
    a.hoop('bronze',x,y,z,1.844,.522,.611,n=16)
    a.hoop('gold',x,y,z-.261,1.201,.254,.244,n=14)
    for i in range(8):
        phi=i*pi*.25
        u,v=sin(phi),cos(phi)
        bevel(a,'bronze',x+u*2.038,y+v*2.038,z,.783,.596,.811,.126,rz=-i*45)
        bevel(a,'gold',x+u*1.208,y+v*1.208,z-.341,.37,.461,.286,.173,rz=-i*45)
        if i%2==0:strip(a,'bronze',(x,y,z-.331),(x+1.181*u,y+1.181*v,z-.364),.171,.261)
    bevel(a,'gold',x,y,z-.411,.624,.627,.397)
    bevel(a,'chocolate',x,y,z-.627,.311,.315,.244)


def cuirass(p):
    m=torso(p,'rosewood',depth=3.417,collar=1.003)
    a=p.chest
    bevel(a,'chocolate',0,4.161,.194,4.317,1.446,2.69)
    for s in S:
        strip(a,'indigo',(s*1.135,2.479,-1.53),(s*1.792,5.168,-.777),1.134,1.212)
        strip(a,'bronze',(s*1.589,2.228,-1.527),(s*2.19,5.311,-.728),.229,.317)
        cut(a,'indigo',R(-.126,1.537,.526,.141,s*.338,-1.882),
            R(4.092,1.761,.681,.16,s*1.666,-1.329),north='lapis')
        strip(a,'bronze',(.253*s,.102,-2.243),(s*1.871,4.058,-1.774),.119,.214)
        strip(a,'rosewood',(s*1.702,-.183,-1.906),(s*2.174,4.789,-1.32),.683,.621)
        a.box('bronze',s*1.891,1.426,-2.14,.67,.647,.277,rz=-s*9)
        a.box('gold',s*1.902,1.483,-2.267,.194,.218,.153)
        a.hoop('bronze',s*1.797,.831,-2.182,.447,.193,.227,n=8)
    for i in range(2):
        y=-.629+1.547*i
        a.path('gold',[(-.851,y+.271,-2.289),(-.814,y-.377,-2.334),(-.517,y-.627,-2.409),
                       (.447,y-.633,-2.407),(.886,y-.282,-2.313),(.863,y+.308,-2.274)],.146,.176)
        for s in S:bevel(a,'bronze',s*.867,y+.342,-2.233,.487,.519,.309)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bevel(a,'bronze',s*.571,-.113,-.169,2.079,1.959,3.078,rz=-s*23)
        bands(a,'ore',R(-m.upper-.64,1.897,2.136,.451),R(-2.831,2.539,2.622,.585),
              R(-.178,2.201,2.427,.498),R(.677,1.903,2.111,.387))
        bevel(a,'chocolate',s*.23,-.222,.063,2.986,2.261,3.311,rz=-s*37)
        bevel(a,'bronze',s*.294,-.942,.039,3.138,.466,3.44,rz=-s*31)
        if s<0:
            bevel(a,'rosewood',-.477,-.234,-.136,3.667,3.694,3.164,rz=9)
            wheel(a)
        else:
            strip(a,'bronze',(-.784,.996,-1.683),(.683,-.21,-1.793),.435,.477)
            bevel(a,'bronze',.517,-.332,-1.647,1.013,.937,.42)
            bevel(a,'gold',.518,-.311,-1.871,.511,.484,.161)
        cut(f,'rosewood',R(-4.059,1.627,1.788,.291),
            R(.477,2.14,2.474,.512),north='strap')
        cut(f,'ore',R(-1.681,2.986,2.935,.611,.0,.01,-s*.433),
            R(.039,2.179,2.534,.588))
        for j,y in enumerate((-1.439,-2.918,-3.871)):
            w=(2.951,1.94,1.789)[j]
            bevel(f,'bronze' if j else 'gold',0,y,0,w,.356,w+.239,rz=s*(-24+j*8))
        hand(p,b,s,curve=.474,fan=.343)
    belt(p,'chocolate','bronze',1.561,4.149,5.072)
    bevel(p.hips,'rosewood',0,m.sash,0,5.231,.927,4.226)
    for j in range(4):
        x=(j-1.5)*1.167
        bevel(p.hips,'bronze',x,m.sash,-2.199,.809,1.166,.489)
        p.hips.box('gold',x,m.sash,-2.429,.474,.812,.234)
        p.hips.box('chocolate',x,m.sash,-2.607,.273,.483,.172)
    for s in S:
        x=1.646*s
        strip(p.hips,'bronze',(x,m.sash-.617,-2.264),(x+.074*s,.551,-2.436),.41,.427)


def travelling_coat(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'rosewood','chocolate','chocolate','rosewood',size=1.244,welt='bronze')
        bevel(b,'rosewood',0,-m.calf+.719,0,2.489,.831,2.588)
        bevel(c,'bronze',.171*s,-.854,-2.103,1.156,.338,.637,rx=19)
        cut(t,'chocolate',R(-10.792,4.223,.64,.174,1.171*s,1.167,.418*s),
            R(2.609,3.114,.659,.179,0,.43))
        cut(a,'rosewood',R(-10.269,3.478,4.557,.673,.509*s,.088,-.367*s),
            R(2.273,2.66,4.116,.631,0,.0))
        cut(a,'indigo',R(-9.678,2.438,.493,.133,-.01*s,-2.436,-.261*s),
            R(2.47,1.861,.422,.119,-.142*s,-1.969),north='lapis')
        cut(a,'ore',R(-7.051,2.711,4.889,.791,s*1.588,-.094,-.454*s),
            R(2.426,1.678,3.583,.448,s*.337,.011),north='cut_gold')
        cut(a,'rosewood',R(-1.813,2.268,.648,.144,s*1.239,-2.178,-.497*s),
            R(2.436,1.67,.584,.139,s*.412,-2.144),north='strap')
        cut(a,'gold',R(-1.921,2.436,.66,.149,s*1.271,-2.273,-.497*s),
            R(-1.627,2.414,.676,.139,s*1.174,-2.227,-.499*s))
        cut(a,'chocolate',R(-4.741,1.471,3.816,.448,s*2.751,.116,-s*.427),
            R(2.946,.929,3.619,.397,s*.719,.073))
    cut(p.hips,'ore',R(-10.258,1.503,.571,.183,.239,-2.086,-.311),
        R(1.669,1.674,.513,.171,.31,-1.934))
    cut(p.hips,'vellum',R(-8.233,3.489,.627,.179,.009,-2.533),
        R(2.419,2.759,.531,.143,0,-2.112))
    cut(p.ribbons,'vellum',R(-11.049,2.726,.438,.144,.039,.323),
        R(-.682,2.024,.416,.163,0,-.117),north='scroll')


def robe(p):
    dye(p)
    hat(p)
    cuirass(p)
    travelling_coat(p)
    sheath(p,'rosewood','bronze','ore')
