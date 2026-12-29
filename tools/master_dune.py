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
        'gold':'78381c 94471b bd6c23 f29836 ffc859',
        'brass':'582917 77351b 9a5424 cb7931 ec9942',
        'cinnabar':'44131a 65151b 8c2323 b42b25 d34932',
        'leather':'2b1518 402022 562f25 784434 9b643c',
        'earth':'190e16 30191c 4a2824 6c3b29 945a33',
        'sable':'130e18 22131e 331d29 482833 714037',
        'linen':'805139 ad7450 d6a779 f2cfaa ffedcc',
        'binding':'60412d 8c5a3b b67d56 d8ac85 f7d7ad',
        'fawn':'70341f 98481c b86525 d7842f efa344'
    })
    for i,mat in enumerate(('leather','earth','fawn','linen')):
        a=Loom(p,'bordered'+str(i),23,43,mat,2 if i<2 else 3,8)
        a.outline('gold',2,3)
        a.line('gold',(1,37),(9,37),(9,33),(13,33),(13,38),(21,38),r=1)
        a.line('brass',(0,4),(3,4),(3,10),(0,10),v=2)
        a.line('gold',(3,21),(7,21),(7,15),(2,15),v=3)
    a=Loom(p,'strap',14,15,'earth',2,11)
    a.line('brass',(0,12),(14,12),v=3)
    a=Loom(p,'cloth',15,31,'linen',3,9)
    a.fill('linen',(10,0),(14,4),(13,31),(8,31),(11,13),v=2)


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
    bevel(h,'brass',-.047,-.36,-.168,3.511,.51,3.874,.181,rz=-8)
    bevel(h,'sunset',.238,-.51,-.31,3.717,.473,3.943,.171,rz=12)
    # High wrapped layers, with the front two crossing over one brow.
    bands(h,'linen',R(2.659,4.741,4.351,1.027),
          R(3.897,5.362,5.041,1.333),R(5.146,4.112,4.095,.963),
          R(5.489,2.249,2.676,.657))
    for j in range(3):
        w=5.581-j*.465
        z=-.053+j*.061
        bevel(h,'binding',-.217,3.007+j*.632,z,w+.048,.111,w-.327,.269,rz=17-j*3)
        bevel(h,'linen',-.233,3.309+j*.632,z,w,.621,w-.373,.257,rz=17-j*3)
    for s in S:
        strip(h,'linen',(s*2.492,2.328,-1.267),(.101,3.718,-2.428),.746,.761,
              end=(.687,.634))
        strip(h,'linen',(s*1.973,2.631,-1.63),(.269,3.416,-2.567),.321,.311)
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
        a.path('cinnabar',[(x,y-5,-3.647-.117*j) for x,y in path],.478+.138*j,.356,.151)
    p.chest.path('cinnabar',[(-2.891,4.539,.173),(-1.997,4.671,-1.221),
                  (-.433,3.753,-1.976),(1.246,3.131,-2.064),(2.26,4.307,-.818),
                  (2.762,4.046,.148),(2.98,2.178,.223),(3.808,1.291,-.071),
                  (5.179,.141,.13),(6.431,-.821,.747),(6.927,-1.976,1.119)],.687,.629,.22)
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
                x=-.428-j*.286
                y=.111-j*1.013
                bevel(a,'leather',x,y,0,2.917,1.259,3.31,rz=38,north='strap')
                bevel(a,'brass',x-.171,y-.426,0,2.936,.222,3.519,rz=37)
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
        bands(a,'linen',R(-m.thigh-.671,3.722,3.987,.793,-s*.141),
              R(-m.thigh+1.416,3.411,3.816,.778,-s*.119),R(2.619,2.776,3.433,.611),north='cloth')
        bands(b,'linen',R(-m.calf+2.986,2.617,2.826,.481),R(-m.calf+3.596,3.481,3.733,.638),
              R(-1.829,3.939,4.041,.813,-.156*s),R(.708,3.763,3.971,.734,-.184*s),north='cloth')
        bevel(b,'linen',0,-m.calf+3.091,.039,2.915,.907,2.936,.164,rz=s*9)
        cut(b,'sable',R(-m.calf-.392,1.471,1.624,.29),R(-m.calf+3.437,1.677,1.914,.367))
        for i in range(3):
            w=1.79+i*.115
            bevel(b,'earth',0,-m.calf+.416+1.057*i,.016,w,.474,w+.144,rz=s*(12 if i%2 else -9))
        shoe(p,c,s,'sable','earth','brass')
        bevel(c,'brass',.167*s,-1.038,-2.232,1.368,.311,.732,rx=18)
        for j in range(2):
            cut(t,'earth',R(-11.697+j*.977,3.791,.785,.251,s*(1.872+j*.644),1.483+.419*j,.481*s),
                R(2.406,1.973,.716,.211,.14*s,.267+j*.146),south='bordered'+str(j))
        cut(a,'leather',R(-9.406,2.462,4.497,.731,2.024*s,.098,.269*s),
            R(2.839,1.517,3.471,.386,s*.378,.059),north='bordered0')
        for i in range(2):
            x=s*(1.176+i*.979)
            y=-7.804-i*1.126 + 1.771*s
            cut(a,'leather',R(y,2.924,.489,.144,x,-2.291+i*.139,s*.397),
                R(2.338,1.359,.541,.184,-.577*s,-1.973),north='bordered'+str((i+1 if s>0 else 1-i)))
        cut(a,'cinnabar',R(-.514,2.27,3.847,.617,s*.934,-.121,-.586*s),
            R(2.546,1.732,3.438,.44,s*.133,-.157))
    cut(p.hips,'linen',R(-4.331,1.164,.552,.181,.316,-2.191,-.134),
        R(1.971,.762,.417,.138,.296,-1.919),north='bordered3')


def robe(p):
    dye(p)
    circlet(p)
    winds(p)
    jacket(p)
    coat(p)
    sheath(p,'sable','gold','leather')
