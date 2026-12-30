"""The bell teacher. Forks are set into gilt ear pieces. Chimes hang
from overlapping shoulder lames, with embroidered voices on the coat."""
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath,shoe
from master_needle import S,Loom,cap,cheeks,belt,torso


def dyes(p):
    colours(p,{
        'skin':'a64a3c ca6a4b f6ae9b ffd1b7 ffe6cc',
        'lip':'681d2f 8e282c ad352f be4439 d45946',
        'berry':'261029 3d1b46 6e317b 944598 b95fb4',
        'berry_shade':'150e1f 24122f 391d42 4f2858 733b79',
        'orchid':'361739 612462 954996 bf6cba ed9dd3',
        'plum':'1b0e1d 281229 381935 502448 763967',
        'lilac':'4a2448 774378 945a99 ba75b5 dc9ad0',
        'linen':'be8470 e0ae89 f8d8b6 fff1d5 fffcf2',
        'damask':'9e6657 bf8d6f dda987 f1c9a2 ffe7c8',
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
        a.line('glass',*[(x,y+1.083) for x,y in pts],v=3)
        a.line('floe',*pts,v=2)
        a.line('berry_shade',(0,21),(30,21))
        a.line('lilac',(0,23),(30,23),r=1,v=4)
        if j==1:a.line('lilac',(30,0),(30,23),r=1)
    # Each enamel pulse sits in the exposed part of its own tier.
    # Keep the top of the note below the next overlap.
    for j in range(3):
        h=(39,32,25)[j]
        a=Loom(p,'chime'+str(j),29,h,'orchid',2,7)
        a.fill('berry',(0,0),(9,0),(4,h-3),(0,h-2),v=2)
        a.fill('lilac',(23,1),(28,1),(28,h-4),(22,h-2),v=3)
        a.line('plum',(0,h-1),(28,h-1),v=3)
        a.line('lilac',(0,h-2),(28,h-2),v=4)
        if j!=1:
            y=h-6
            pts=[(0,y),(6,y),(8,y-2),(10,y),(11,y),(14,y-5),
                 (16,y+1),(18,y-4),(20,y-1),(24,y-1),(27,y-3)]
            a.line('glass',*[(x,z+1) for x,z in pts],v=3)
            a.line('floe',*pts,v=2)
        else:
            a.line('berry_shade',(1,h-4),(15,h-4),(28,h-5),v=3)
    a=Loom(p,'pleats',21,22,'berry',2,7)
    a.line('lilac',(0,19),(20,19),v=3,r=1)
    a=Loom(p,'linen_trouser',17,32,'linen',3,11)
    a.fill('damask',(1,3),(5,9),(9,31),(1,31),v=3)
    a.fill('linen',(8,6),(13,0),(17,23),(16,28),v=4)
    a.line('linen',(1,5),(7,26),(13,31),v=4)
    a.line('damask',(0,27),(10,26),(16,22),v=3)
    a.line('linen',(2,27),(11,27),(16,23),v=4)
    a=Loom(p,'fringe',11,18,'berry',3,9)
    a.line('berry_shade',(8,3),(7,17))
    a.line('lilac',(2,2),(3,8),(3,12),v=1)


def bell(a,x,y,z,r):
    a.box('brass',x,y+.561*r,z,.151*r,1.368*r,.134*r)
    bevel(a,'gold',x,y+.147*r,z,.381*r,.311*r,.36*r)
    bands(a,'brass',R(y-.499*r,.799*r,.761*r,.21*r,x,z),
          R(y-.242*r,.567*r,.612*r,.151*r,x,z),
          R(y+.096*r,.416*r,.491*r,.142*r,x,z))
    bevel(a,'gold',x,y-.498*r,z,.897*r,.196*r,.885*r,.264)
    bevel(a,'plum',x,y-.644*r,z,.861*r,.147*r,.844*r,.248)
    bevel(a,'brass',x,y-.822*r,z,.32*r,.327*r,.346*r)
    a.box('gold',x-.118*r,y-.22*r,z-.382*r,.16*r,.372*r,.132*r)
    a.box('linen',x-.179*r,y-.191*r,z-.459*r,.072*r,.179*r,.112*r)


def tuning(p):
    h=p.head
    cheeks(p,1.85,.889,.119,1,.084,jaw=.337,blush=True,smile=6,gaze=.017,arch=.028)
    cap(p,'berry_shade',4.464,4.493)
    # One little lifted corner and a short shadow under the lip.
    strip(h,'lip',(.237,.825,-1.569),(.481,.917,-1.484),.051,.082,end=(.023,.037))
    strip(h,'blossom',(-.11,.708,-1.528),(.208,.732,-1.526),.041,.049)
    h.box('skin',.053,1.176,-1.531,.143,.132,.113)
    for s in S:
        strip(h,'berry_shade',(s*.966,2.097,-1.766),(s*1.243,2.254,-1.722),
              .079,.092,end=(.05,.046))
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
            strip(h,'glass',(x,2.686,-.291),(u,2.939,-.287),.401,.578)
            bevel(h,'glass',u,3.924,-.288,.391,2.153,.587)
            h.box('floe',u-.021,3.978,-.631,.21,2.084,.074)
        bell(h,x,.274,-.276,1.286)
    h.path('berry',[(.297,3.327,-.698),(.058,4.511,-.316),(-.913,4.859,-.177),
                    (-1.812,4.772,-.187),(-2.197,4.693,-.253)],.336,.517,.094)
    for j,(x,y,w,n,turn) in enumerate([
        (-1.967,2.387,.81,2.377,-25),(-1.477,2.871,.889,2.069,-27),
        (-1.131,3.212,.727,1.887,-36),(-.688,3.469,.72,1.672,-27),
        (-.061,3.183,.469,2.116,9),(.718,3.643,.861,1.464,26),
        (1.594,3.041,.753,1.927,19),(1.837,1.794,.597,1.727,0)]):
        h.box('berry',x,y,-1.467+.021*j,w,n,.837,rz=turn,north='fringe')
        if j in (0,2,3,6):
            strip(h,'lilac',(x-.093, y+.42, -1.913),(x-.01,y-.209,-1.819),.134,.142)
    strip(h,'berry',(-1.723,2.243,-1.629),(-1.224,1.386,-1.929),.518,.391,end=(.137,.113))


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
        strip(a,'orchid',(s*.623,4.661,-.431),(s*1.113,3.407,-1.361),.571,.461)
        bevel(a,'lilac',s*1.237,.457,-1.531,1.658,.187,.522)
    bevel(a,'gold',.016,3.614,-1.488,.786,.588,.49,.138)
    a.box('plum',.011,3.614,-1.759,.503,.299,.226)
    bevel(p.torso,'gold',0,4.023,.054,3.072,.407,2.491)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'skin',R(-m.upper-.317,.998,1.129,.214),R(-1.853,1.323,1.282,.329),
              R(.032,1.537,1.591,.347),R(.583,1.051,1.117,.274))
        for j in range(3):
            x=s*(.053+j*.254)
            y=-.696-j*.569
            w=2.309+j*.402
            bevel(a,'berry_shade',x,y,.062,w,.677,2.661+j*.192,.266,rz=-s*(17+j*3))
            bevel(a,'orchid' if j==0 else 'berry',x,y+.181,.015,w+.129,.531,2.721+j*.191,.287,rz=-s*(17+j*3))
            strip(a,'lilac',(x-s*w*.361,y+.397,-1.419-j*.103),(x+s*w*.399,y-.209,-1.422-j*.103),.141,.187)
        for j in range(3):
            x=s*(-.484+j*1.016)
            bell(a,x,-2.327-j*.311,-1.547+j*.084,1.031-j*.037)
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
    bevel(b,'gold',.66,-1.731,-.418,.888,.911,.271)
    b.box('plum',.662,-1.729,-.586,.459,.437,.113)


def panels(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'linen',R(-m.thigh-.517,3.676,3.882,.849,s*.131),
            R(-m.thigh+2.976,2.789,3.311,.676),R(2.083,2.213,2.491,.561))
        bands(b,'linen',R(-m.calf+2.576,2.41,2.671,.578),R(-m.calf+3.137,3.487,3.29,.714),
            R(-m.calf+4.088,4.117,4.069,.928,s*.151),R(.411,3.681,3.853,.872,s*.131))
        bevel(b,'linen',0,-m.calf+2.964,0,2.593,.749,2.757,.229,rz=16*s)
        # Each trouser gathers in one long fold, with a diagonal
        # break across the cuff. Avoid stamping every short band.
        cut(b,'linen',R(-m.calf+3.131,2.182,.644,.141,-s*.192,-1.702,.374*s),
            R(.741,2.757,.662,.166,s*.163,-2.011,-.224*s),north='linen_trouser')
        cut(a,'linen',R(-m.thigh-.737,2.614,.559,.124,s*.044,-2.062,-.293*s),
            R(.634,1.644,.461,.132,-s*.396,-1.471),north='linen_trouser')
        # Bias-cut gussets meet at the knee, then tuck in above the
        # shoe. The inside crease runs the opposite way on the lead leg.
        bias=.189 if s>0 else -.073
        cut(a,'linen',R(-m.thigh-.603,1.043,.627,.186,s*1.078,-1.958,.461*s),
            R(-2.174,.357,.42,.116,s*.068,-1.632),north='linen_trouser')
        cut(b,'linen',R(-m.calf+3.122+bias,.734,.688,.193,s*.263,-1.689,.289*s),
            R(.413,1.184,.738,.17,s*1.156,-1.967,.28*s),north='linen_trouser')
        cut(b,'linen',R(-m.calf+2.729-bias,1.829,.976,.193,-s*.018,-1.378,-.489*s),
            R(-m.calf+3.922,.567,.646,.159,-s*.849,-1.832),north='linen_trouser')
        cut(b,'boot',R(-m.calf-.333,1.221,1.293,.322),R(-m.calf+2.957,1.781,1.887,.414))
        for i in range(2):
            bevel(b,'gold' if i else 'berry_shade',0,-m.calf+.567+1.688*i,0,1.532+.233*i,.334,1.773+.217*i)
        b.box('gold',-.266*s,-m.calf+2.287,-.944,.246,.872,.179)
        shoe(p,c,s,'boot','gold')
        cut(t,'berry_shade',R(-10.937,4.016,.617,.176,s*2.131,1.297,.733*s),
            R(2.476,1.824,.744,.238,.017*s,.134),north='voice3',south='voice1')
        cut(a,'berry',R(-8.233,1.676,3.838,.498,s*2.562,.016,.359*s),
            R(2.536,.843,2.849,.381,s*.292,.171),north='voice2')
        for j in range(3 if s<0 else 2):
            x=s*(1.924-.693*j)
            y=-8.456+j*2.983+s*.462+(1.172 if s>0 else 0)
            z=-2.679-.181*j
            w=3.041-j*.248
            cut(a,'plum',R(y-.304,w+.178,.433,.144,x+s*.078,z+.295,.431*s),
                R(2.337,1.377,.399,.121,-.158*s,-1.574),north='pleats')
            cut(a,'orchid',R(y,w,.426,.131,x,z,.407*s),
                R(2.647,1.391,.397,.132,-.171*s,-1.714-j*.103),north='chime'+str(j))
        if s<0:
            cut(a,'berry_shade',R(.783,2.496,.411,.118,-.197,-2.452,-.12),
                R(2.587,1.45,.513,.161,-.159,-1.821),north='pleats')


def robe(p):
    dyes(p)
    tuning(p)
    shoulders(p)
    panels(p)
    sheath(p,'plum','gold','berry')
