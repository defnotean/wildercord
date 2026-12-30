"""The sand teacher. A sun pin gathers the turban. Three lengths of
scarlet weather cloth and a fourth sash trail from the right hip."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import hand,sheath,colours,shoe
from master_needle import S,cheeks,cap,torso,belt,Loom


def dye(p):
    colours(p,{
        'skin':'482123 71331e 95502c b0673e d58952',
        'raven':'120d14 1d1119 27161d 452828 684137',
        'sunset':'712e15 984719 bc631d e38a2e f4b04f',
        'gold':'833f1a ae591e df8028 ffb34a ffdd8e',
        'brass':'582917 77351b 9a5424 cb7931 ec9942',
        'cinnabar':'451520 701822 a52e2b c54234 e15a41',
        'leather':'2b1518 402022 562f25 784434 9b643c',
        'earth':'190e16 30191c 4a2824 6c3b29 945a33',
        'sable':'130e18 22131e 331d29 482833 714037',
        'linen':'a47057 c58c67 fbd1a9 ffead4 fff8e9',
        'binding':'60412d 8c5a3b b67d56 d8ac85 f7d7ad',
        'fawn':'70341f 98481c b86525 d7842f efa344'
    })
    for i,mat in enumerate(('leather','earth','fawn','linen')):
        a=Loom(p,'bordered'+str(i),25,43,mat,2 if i<2 else 3,8)
        a.outline('brass',1,2)
        a.line('gold',(1,37),(9,37),(9,33),(13,33),(13,38),(25,38),r=1)
        a.line('brass',(0,4),(3,4),(3,10),(0,10),v=2)
        a.line('leather' if i<2 else 'binding',(0,26),(6,26),(6,22),(9,22),(9,25),(23,25),v=3)
    a=Loom(p,'strap',14,15,'earth',2,11)
    a.line('brass',(0,12),(14,12),v=3)
    a=Loom(p,'cloth',15,31,'linen',3,9)
    a.fill('linen',(10,0),(14,4),(13,31),(8,31),(11,13),v=2)
    a.line('linen',(1,7),(6,18),(10,25),(11,30),v=4)
    a.fill('binding',(0,20),(5,25),(6,30),(1,30),v=2)
    a=Loom(p,'gauze',28,9,'linen',3,0)
    a.line('binding',(0,8),(18,8),(27,6),v=2)
    a.line('linen',(3,2),(14,0),(24,0),v=4)
    a.line('linen',(6,8),(9,2),(11,0),v=2)
    a.line('linen',(16,4),(20,1),(23,1),v=4)


def circlet(p):
    h=p.head
    cheeks(p,1.916,.882,.227,16,covered=True,gaze=-.046)
    cap(p,'raven',3.981,3.611)
    for s in S:
        strip(h,'raven',(1.428*s,3.222,-.858),(s*1.562,1.207,-1.296),.631,.811,end=(.311,.624))
        strip(h,'raven',(1.137*s,3.556,-1.527),(s*.519,2.288,-1.611),.487,.529,end=(.139,.177))
    # The scarf sits immediately below the eyelids. Its lower fold
    # wraps all the way around the nape.
    bands(h,'brass',R(-.871,2.681,2.612,.468),
          R(.154,3.639,3.521,.689,0,-.226),R(1.147,3.991,3.263,.744,0,-.364))
    bevel(h,'sunset',0,.959,-1.347,3.953,.579,1.914,.144,rz=5)
    bevel(h,'sunset',.211,.244,-1.478,3.648,.661,1.94,.154,rz=23)
    strip(h,'gold',(-1.644,.976,-2.145),(.621,1.337,-2.401),.118,.128)
    strip(h,'brass',(-1.257,-.281,-2.411),(1.493,.916,-2.437),.127,.108)
    bevel(h,'brass',-.047,-.36,-.168,3.511,.51,3.874,.181,rz=-8)
    bevel(h,'sunset',.238,-.51,-.31,3.717,.473,3.943,.171,rz=12)
    # High wrapped layers, with the front two crossing over one brow.
    bands(h,'linen',R(2.659,4.741,4.351,1.027),
          R(3.897,5.362,5.041,1.333),R(5.146,4.112,4.095,.963),
          R(5.489,2.249,2.676,.657))
    for j in range(3):
        w=5.581-j*.465
        z=-.053+j*.061
        bevel(h,'binding',-.217,3.001+j*.659,z,w+.057,.174,w-.277,.379,rz=19-j*4)
        bevel(h,'linen',-.232,3.401+j*.659,z,w,.633,w-.366,.389,rz=19-j*4,north='gauze')
    for s in S:
        strip(h,'linen',(s*2.459,2.636,-1.477),(.307,3.778,-2.487),.779,.811,end=(.699,.629))
        strip(h,'linen',(s*1.963,2.734,-1.648),(.371,3.442,-2.583),.325,.276)
    for j in range(2):
        u=(-2.042+j*.412,2.542+j*1.29,-2.149)
        v=(.916+j*.166,4.005+.881*j,-2.694+.122*j)
        strip(h,'binding',u,v,.86,.689)
        strip(h,'linen',(u[0],u[1]+.126,u[2]-.159),(v[0],v[1]+.112,v[2]-.124),.68,.582)
    bevel(h,'linen',-.272,5.264,.312,3.614,.794,3.234,.312,rz=9,north='gauze')
    for x in (-.74,-1.569,-1.876):
        strip(h,'raven',(x+.188,2.91,-1.809),(x,2.09 if x>-.8 else 1.123,-1.953),
              .346,.309,end=(.084,.116))
    # A round convex pin, eight rays and a suspended pair of tabs.
    x,y,z=1.776,4.443,-2.276
    bevel(h,'brass',x,y,z,1.863,.572,1.926,.282,rx=90)
    bevel(h,'gold',x,y,z-.319,1.477,.519,1.573,.269,rx=90)
    bevel(h,'sun',x-.12,y+.247,z-.593,.297,.208,.217,rz=29)
    h.hoop('brass',x,y,z-.568,.551,.103,.174,n=10)
    h.hoop('gold',x,y,z-.577,.787,.079,.167,n=12)
    for j in range(8):
        u,v=sin(j*pi/4),cos(j*pi/4)
        strip(h,'gold',(x+.741*u,y+.741*v,z),(x+1.846*u,y+1.846*v,z),
              .337,.467,end=(.261,.313))
    for j in range(2):
        x=2.313+.383*j
        h.box('brass',x,3.061,-1.848,.177,2.116,.228)
        bevel(h,'gold',x,2.427-.829*j,-1.864,.317,1.317,.417,rz=-9)
        bevel(h,'sun',x,2.633-.829*j,-2.049,.17,.16,.049)


def winds(p):
    a=p.band_tails
    for j,path in enumerate([
        [(-.911,.191),(-2.466,-.041),(-3.681,.643),(-4.592,.398),(-5.013,-.323)],
        [(-.956,-.546),(-2.317,-.94),(-4.629,-1.381),(-5.878,-2.402),(-6.517,-4.212)],
        [(-.729,-.578),(-2.831,-1.679),(-4.917,-3.079),(-5.894,-5.283),(-6.419,-7.633)]]):
        strand=[(x,y-5,-3.647-.117*j) for x,y in path]
        a.path('cinnabar',strand,.614+.126*j,.355,.093)
        u,v,z=strand[-1]
        for side in S:
            strip(a,'cinnabar',strand[-1],(u-.519+side*.344,v-.829-side*.238,z+.229),
                  .351,.314,end=(.138,.133))
    p.chest.path('cinnabar',[(-2.891,4.539,.173),(-1.997,4.671,-1.221),
                  (-.433,3.753,-1.976),(1.246,3.131,-2.064),(2.26,4.307,-.818),
                  (2.762,4.046,.148),(2.98,2.178,.223),(3.808,1.291,-.071),
                  (5.179,.141,.13),(6.431,-.821,.747),(6.927,-1.976,1.119)],.893,.731,.164)
    p.chest.path('cinnabar',[(-2.199,4.937,-.703),(-.547,4.616,-1.737),
                   (1.289,3.966,-1.908),(2.037,4.347,-1.268)],.571,.571)
    p.chest.path('cinnabar',[(2.042,4.337,-.939),(2.849,3.986,-1.054),
                    (3.531,2.384,-1.089),(4.658,1.708,-.774),(5.786,1.064,-.289)],.659,.548,.097)
    p.coat_r.path('cinnabar',[(-.467,1.842,-.184),(-2.726,-1.618,-.193),
                    (-3.827,-2.881,.413),(-4.814,-4.107,.196),(-5.572,-6.059,.867)],.74,.432,.184)


def buckle(a,x,y,z,r):
    bevel(a,'brass',x,y,z,1.14*r,1.108*r,.47*r)
    bevel(a,'gold',x,y,z-.174*r,.951*r,.927*r,.372*r)
    a.box('earth',x,y,z-.392*r,.651*r,.629*r,.211*r)


def jacket(p):
    m=torso(p,'leather','linen',depth=3.154,collar=1.332)
    a=p.chest
    for j in range(3):
        bevel(a,'earth',0,.33+j*.813,.023,4.189+j*.281,.206,3.371+j*.04)
        strip(a,'leather',(-1.567,.434+j*.836,-1.714),(-1.524,1.071+j*.834,-1.791),.437,.182)
    for x in (-1.173,-.598,.227,.916,1.497):
        strip(a,'earth',(x,.289,-1.832),(x,3.421,-1.581),.169,.259)
        strip(a,'leather',(x-.131,.316,-1.855),(x-.131,3.364,-1.604),.122,.229)
    strip(a,'earth',(-2.084,.083,-1.722),(2.231,3.713,-1.366),.568,.589)
    strip(a,'brass',(-1.957,.012,-2.029),(1.986,3.357,-1.793),.211,.159)
    buckle(a,-.542,1.464,-2.051,.726)
    buckle(a,-1.518,3.079,-1.69,.643)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        cut(a,'linen',R(-4.761,2.106,2.218,.416),R(.617,1.897,2.066,.391))
        cut(a,'linen',R(-4.113,2.731,2.919,.526,.093*s,.061,-s*.061),
            R(-2.769,1.917,2.171,.51),north='cloth')
        bevel(a,'linen',0,-4.013,.082,2.789,.713,3.159,.194,rz=-s*8)
        if s<0:
            for j in range(2):
                x=-.537-j*.241
                y=-.071-j*1.172
                bevel(a,'leather',x,y,0,3.347,1.447,3.551,rz=27,north='strap')
                bevel(a,'brass',x-.171,y-.462,0,3.452,.326,3.681,rz=27)
                for u in S:
                    bevel(a,'brass',x+.902*u,y+.384*u+.213,-1.839,.313,.32,.214,rz=22)
        cut(a,'linen',R(-3.809,1.474,.487,.139,.163*s,-1.371,.436*s),
            R(-1.469,.963,.45,.107,.113*s,-1.096),north='cloth')
        cut(f,'sable',R(-m.reach+.603,1.173,1.314,.282),R(.437,1.796,1.931,.426))
        for i in range(3):
            w=1.426+i*.27
            bevel(f,'gold' if i else 'earth',0,-4.106+i*1.429,.036,w,.374,w+.091,rz=-s*8)
        hand(p,b,s,curve=.367,fan=.219)
    belt(p,'sable','earth',1.497,3.842,4.131)
    bevel(p.hips,'leather',0,m.sash+.246,0,4.371,.577,3.917)
    buckle(p.hips,.686,m.sash,-2.178,1.139)
    for s in S:
        bevel(p.hips,'cinnabar',.617*s,1.927,-.143,3.691,.614,3.841,rz=-s*21)
    for i in range(2):
        x=-.271-i*1.169
        y=-4.219+.91*i
        strip(p.ribbons,'leather',(-.419-i*.41,-.267,-.126),(x,y,-.639),.394,.439)
        for k in range(3):
            z=-.384-.103*k
            bevel(p.ribbons,'gold',x+.103,y*(k+1)*.306,z,.494,.519,.621)
        bevel(p.ribbons,'brass',x,y,-.631,.691,.763,.867)


def coat(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'linen',R(-m.thigh-.671,3.722,3.987,.793,s*.097),
              R(-m.thigh+1.416,3.411,3.816,.778,-s*.119),R(2.619,2.776,3.433,.611))
        bands(b,'linen',R(-m.calf+2.938,2.201,2.497,.521),R(-m.calf+3.828,3.517,3.764,.684),
              R(-1.719,3.806,4.122,.894,.096*s),R(.708,3.714,3.979,.835,.108*s))
        bevel(b,'linen',0,-m.calf+3.243,.037,3.074,.998,3.384,.214,rz=s*19)
        cut(b,'linen',R(-m.calf+3.317,2.687,.62,.185,-s*.133,-2.039,.461*s),
            R(.725,2.982,.595,.162,s*.048,-2.126,-.227*s),north='cloth')
        cut(a,'linen',R(-m.thigh-.545,2.497,.487,.127,s*.073,-2.153,.271*s),
            R(.651,1.761,.411,.141,-s*.194,-1.967),north='cloth')
        cut(a,'linen',R(-m.thigh+.381,1.423,.578,.163,-.458*s,-2.213,.617*s),
            R(-1.339,1.176,.493,.139,.083*s,-1.795),north='cloth')
        cut(b,'linen',R(-m.calf+3.472,1.866,.489,.146,-.387*s,-2.118,-.397*s),
            R(.194,.653,.427,.132,.626*s,-2.141),north='cloth')
        cut(b,'sable',R(-m.calf-.392,1.471,1.624,.29),R(-m.calf+3.437,1.677,1.914,.367))
        for i in range(3):
            w=1.79+i*.115
            bevel(b,'earth',0,-m.calf+.416+1.057*i,.016,w,.474,w+.144,rz=s*(12 if i%2 else -9))
        shoe(p,c,s,'sable','earth','brass')
        bevel(c,'brass',.167*s,-1.038,-2.232,1.368,.311,.732,rx=18)
        for j in range(2):
            cut(t,'earth',R(-11.094+j*.983,3.617,.749,.239,s*(2.028+j*.749),1.483+.419*j,.481*s),
                R(2.406,1.973,.716,.211,.14*s,.267+j*.146),south='bordered'+str(j))
        cut(a,'leather',R(-8.922,2.358,4.306,.735,2.611*s,.169,.371*s),
            R(2.839,1.511,3.474,.439,s*.431,.088),north='bordered0')
        for i in range(3):
            x=s*(1.256+i*1.033)
            y=-4.547-i*2.381+.814*s
            z=-3.081+i*.341
            name=2 if (s>0 and i==0) else (i%2)
            cut(a,'leather',R(y,2.367,.456,.165,x,z,s*.301),
                R(2.361,1.663,.427,.163,(-.041+i*.423)*s,-2.249+.184*i),
                north='bordered'+str(name))
            strip(a,'gold',(x-s*.988,y-.282,z-.239),(x+s*.994,y+.379,z-.232),.134,.129)
        cut(a,'cinnabar',R(-1.538,2.377,.461,.172,1.098*s,-2.871,-.652*s),
            R(1.911,1.382,.43,.151,.067*s,-2.314,-.277*s))
        strip(a,'cinnabar',(1.989*s,-2.007,-3.086),(.166*s,.246,-2.811),.478,.291)
        cut(a,'cinnabar',R(-.514,2.27,3.847,.617,s*.934,-.121,-.586*s),
            R(2.546,1.732,3.438,.44,s*.133,-.157))
        cut(t,'cinnabar',R(-9.791,1.071,.551,.149,s*4.443,1.979,.317*s),
            R(1.729,.751,.406,.13,s*.647,.983))
    cut(p.hips,'linen',R(-6.213,1.326,.552,.181,.316,-2.521,-.134),
        R(1.971,.762,.417,.138,.296,-1.919),north='bordered3')


def robe(p):
    dye(p)
    circlet(p)
    winds(p)
    jacket(p)
    coat(p)
    sheath(p,'sable','gold','leather')
