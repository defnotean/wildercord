"""The bell teacher. Forks are set into gilt ear pieces. Chimes hang
from overlapping shoulder lames, with embroidered voices on the coat."""
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath,shoe
from master_needle import S,Loom,cap,cheeks,belt,torso


def dyes(p):
    colours(p,{
        'skin':'a64a3c ca6a4b ea956b ffbb95 ffd6bc',
        'lip':'681d2f 8e282c ad352f be4439 d45946',
        'berry':'261029 3d1b46 5f2d67 864289 aa579e',
        'berry_shade':'150e1f 24122f 391d42 4f2858 733b79',
        'orchid':'331538 562056 763578 93458b bd6aa5',
        'plum':'1b0e1d 281229 381935 502448 763967',
        'lilac':'4a2448 774378 945a99 ba75b5 dc9ad0',
        'linen':'9b5f4a b98561 d7ab85 f2cc9d ffe6bf',
        'damask':'81583f 99644a b88763 deb58c f4d4a9',
        'brass':'6a311b 8b3918 b05c20 e68e37 f5b451',
        'gold':'642912 a55619 d78526 f9b34a ffe07f',
        'glass':'0f5e78 188aab 34b7c9 56d3d8 9afae7',
        'boot':'160c1d 231326 351936 54264c 723164'
    })
    for j in range(4):
        a=Loom(p,'voice'+str(j),31,25,'orchid' if j<2 else 'berry',2,12)
        y=15 if j%2 else 17
        pts=[(0,y),(6,y),(9,y-5),(11,y),(13,y),(16,y-9),(18,y+2),
             (21,y-3),(24,y-3),(25,y-6),(27,y-1),(30,y-1)]
        a.line('glass',*[(x,y+.743) for x,y in pts],v=3)
        a.line('floe',*pts,v=2)
        a.line('berry_shade',(0,21),(30,21))
        a.line('lilac',(0,23),(30,23),r=1)
        if j==1:a.line('lilac',(30,0),(30,23),r=1)
    a=Loom(p,'pleats',21,22,'berry',2,7)
    a.line('lilac',(0,19),(20,19),v=3,r=1)
    a=Loom(p,'linen_trouser',17,32,'linen',3,11)
    a.fill('damask',(1,3),(5,9),(9,31),(1,31),v=3)
    a.fill('linen',(8,6),(13,0),(17,23),(16,28),v=4)
    a=Loom(p,'fringe',11,18,'berry',3,9)
    a.line('berry_shade',(8,3),(7,17))
    a.line('lilac',(2,2),(3,8),(3,12),v=1)


def bell(a,x,y,z,r):
    a.box('brass',x,y+.461*r,z,.165*r,1.294*r,.151*r)
    bevel(a,'gold',x,y+.079*r,z,.364*r,.306*r,.377*r)
    cut(a,'brass',R(y-.516*r,.746*r,.738*r,.214*r,x,z),
        R(y-.004,.433*r,.464*r,.116*r,x,z))
    bevel(a,'gold',x,y-.527*r,z,.834*r,.206*r,.854*r,.288)
    bevel(a,'brass',x,y-.789*r,z,.311*r,.319*r,.316*r)
    a.box('gold',x-.119*r,y-.251*r,z-.251*r,.174*r,.389*r,.097*r)


def tuning(p):
    h=p.head
    cheeks(p,1.837,.911,.151,-4,.071,jaw=.447,roundeye=True,blush=True,smile=17,gaze=.023)
    cap(p,'berry_shade',4.464,4.493)
    h.box('lip',.016,.769,-1.641,.643,.131,.133,rz=6)
    h.box('tooth',.031,.833,-1.728,.637,.119,.093,rz=8)
    h.box('skin',.017,1.297,-1.647,.221,.121,.056)
    for s in S:
        h.box('berry_shade',s*1.069,2.137,-1.819,.453,.119,.132,rz=s*21)
        h.box('berry_shade',s*.716,2.106,-1.778,.968,.163,.132,rz=s*11)
        for j in range(4):
            x=s*(.821+j*.399)
            end=-.257+j*.169
            z=.329-.216*j
            cut(h,'berry_shade',R(end,.556,1.246,.216,x,z),
                R(3.337,.993,2.133,.279,x*.931,z-.019),north='fringe')
            strip(h,'berry',(x,1.027,z-.653),(x+.089*s,end-.137,z-.693),.417,.187,end=(.277,.243))
        # The fork is hollow, including the little wedge of sky at the root.
        x=3.378*s
        h.box('gold',s*2.631,1.613,-.132,1.387,.529,.491)
        bevel(h,'brass',s*2.773,1.572,-.156,.464,1.149,1.237)
        bevel(h,'gold',s*2.572,1.602,-.211,.268,1.283,1.268)
        bevel(h,'brass',x,1.631,-.163,.677,.731,.741)
        h.box('gold',x,1.844,-.557,.646,.256,.181)
        h.box('glass',x,2.441,-.291,.314,1.051,.438)
        for i in S:
            u=x+i*.374
            strip(h,'glass',(x,2.686,-.291),(u,2.939,-.287),.331,.451)
            bevel(h,'glass',u,3.924,-.288,.304,2.146,.453)
            h.box('floe',u-.021,3.978,-.536,.147,2.084,.074)
        bell(h,x,.437,-.164,1.191)
    h.path('berry',[(.297,3.327,-.698),(.058,4.511,-.316),(-.913,4.859,-.177),
                    (-1.812,4.772,-.187),(-2.197,4.693,-.253)],.336,.517,.094)
    for j,(x,y,w,n,turn) in enumerate([
        (-1.967,2.387,.81,2.377,-25),(-1.477,2.871,.889,2.069,-27),
        (-1.102,3.261,.811,1.881,-34),(-.564,3.291,.716,1.921,-13),
        (-.119,3.259,.532,1.743,4),(.831,3.649,.843,1.438,18),
        (1.594,3.041,.753,1.927,19),(1.837,1.794,.597,1.727,0)]):
        h.box('berry',x,y,-1.467+.021*j,w,n,.837,rz=turn,north='fringe')


def shoulders(p):
    m=torso(p,'plum',depth=2.398,bust=.438,armhole=1.366)
    a=p.chest
    cut(a,'skin',R(2.557,.969,.485,.124,.078,-1.388),
        R(3.987,1.493,1.211,.329,.091,-.596))
    for s in S:
        bevel(a,'berry',s*.568,4.439,.089,.728,1.047,1.807,rz=-s*12)
        cut(a,'orchid',R(.473,1.844,.544,.146,s*1.137,-1.466,-s*.019),
            R(3.691,1.123,.717,.194,s*1.131,-1.117,.044*s),north='voice'+str(1 if s<0 else 0))
        strip(a,'lilac',(s*.338,.627,-1.687),(s*.634,3.701,-1.481),.131,.152)
    bevel(a,'gold',.016,3.614,-1.488,.786,.588,.49,.138)
    a.box('plum',.011,3.614,-1.759,.503,.299,.226)
    bevel(p.torso,'gold',0,4.023,.054,3.072,.407,2.491)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'skin',R(-m.upper-.317,.998,1.129,.214),R(-1.853,1.323,1.282,.329),
              R(.032,1.537,1.591,.347),R(.583,1.051,1.117,.274))
        for j in range(3):
            x=s*(.119+j*.139)
            y=-.876-j*.593
            w=2.691+j*.346
            bevel(a,'berry_shade',x,y,.06,w,.643,2.571+j*.181,.261,rz=-s*(32+j*6))
            bevel(a,'berry',x,y+.111,.016,w+.093,.413,2.649+j*.174,.269,rz=-s*(31+j*6))
        for j in range(3):
            x=s*(-.817+j*1.017)
            bell(a,x,-2.499-j*.179,-1.451-j*.057,1.081-j*.044)
        cut(f,'skin',R(-4.396,.861,.968,.218),R(.378,1.397,1.272,.257))
        cut(f,'plum',R(-4.113,1.139,1.183,.248),R(-2.214,1.393,1.456,.357))
        for i in range(2):bevel(f,'gold',0,-3.769+1.521*i,0,1.221+.227*i,.233,1.294+.227*i,rz=-s*9)
        hand(p,b,s,curve=.339,fan=.359)
    belt(p,'sable','berry',1.137,2.841,3.492)
    bevel(p.hips,'gold',.467,m.sash,-1.577,.921,.861,.44,.121,rz=-7)
    p.hips.box('sable',.468,m.sash,-1.809,.579,.421,.158,rz=-7)
    b=p.ribbons
    strip(b,'plum',(.411,-.57,.113),(1.014,-3.728,.013),.341,.451)
    for i in range(2):
        x=.731+.267*i
        y=-1.949-i*2.517
        bevel(b,'gold',x,y,-.061,.528,.707,.651,rz=9)
    bell(b,1.062,-4.807,-.073,1.061)


def panels(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'linen',R(-m.thigh-.312,3.576,3.667,.813,s*.117),
              R(-m.thigh+2.976,2.789,3.311,.676),R(2.083,2.213,2.491,.561),north='linen_trouser')
        bands(b,'linen',R(-m.calf+2.698,2.42,2.581,.578),R(-m.calf+3.341,3.432,3.373,.714),
              R(-m.calf+4.314,4.18,4.372,.971,s*.13),R(.397,3.613,3.777,.826,s*.037),north='linen_trouser')
        bevel(b,'linen',0,-m.calf+2.871,0,2.753,.861,2.916,.186,rz=6*s)
        cut(b,'boot',R(-m.calf-.333,1.221,1.293,.322),R(-m.calf+2.957,1.781,1.887,.414))
        for i in range(2):
            bevel(b,'gold' if i else 'berry_shade',0,-m.calf+.567+1.688*i,0,1.532+.233*i,.334,1.773+.217*i)
        b.box('gold',-.266*s,-m.calf+2.287,-.944,.246,.872,.179)
        shoe(p,c,s,'boot','gold')
        cut(t,'berry_shade',R(-10.937,4.016,.617,.176,s*2.131,1.297,.733*s),
            R(2.476,1.824,.744,.238,.017*s,.134),north='voice3',south='voice1')
        cut(a,'berry',R(-7.921,1.441,3.677,.519,s*2.141,.011,.609*s),
            R(2.537,.821,2.674,.317,s*.237,.169),north='voice2')
        cut(a,'orchid',R(-5.437+s*.146,3.21,.451,.136,s*.522,-2.09,.374*(-s)),
            R(2.474,1.357,.384,.139,s*.163,-1.389),north='voice2')
        if s<0:
            cut(a,'berry',R(-1.913,3.361,.381,.119,-.311,-2.196,.181),
                R(2.586,1.438,.517,.151,-.161,-1.536),north='voice1')
            cut(a,'berry_shade',R(.187,2.924,.428,.119,-.117,-1.964,-.171),
                R(2.583,1.433,.517,.151,-.157,-1.657),north='pleats')


def robe(p):
    dyes(p)
    tuning(p)
    shoulders(p)
    panels(p)
    sheath(p,'plum','gold','berry')
