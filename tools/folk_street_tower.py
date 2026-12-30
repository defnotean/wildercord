"""The stands, the scaffold, the sanctuary and the watchtower.

Keep garb, loose trimmings and the guard's brasswork out of damaging
geometry. In particular the guard has the same GripRight in every cut.
"""
from math import cos,sin,radians
from rig_art import SIDES,vector
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,S,U,D,L,B,panel,PALM as Y
from folk_window_seams import belt,skirt,pouch,chart,goldleaf
from folk_window_caps import brass,leaf,star
from folk_street_guild import scroll,planted_grip
from folk_street_motion import HORN_AXIS,HORN_MOUNT,HORN_THROAT
from folk_portraits import HERALD


def arena(p):
    return chart(p,'amphitheatre',[
        '            211121',
        '         22111111112',
        '       111111111111111',
        '     122   11   11   122',
        '     11    11   11    11',
        '    011    11   11    110',
        '    222222222222222222222',
        '    111111111111111111111',
        '    11   11   11   11   11',
        '   211   11   11   11   11',
        '   111   11   11   11   112',
        '  12222222222222222222222222',
        '  11111111111111111111111111',
        ' ',
        '     2                  2',
        '   2 21                12 2',
        '   21221              12212',
        '    1111              1111',
        '      11 2          2 11',
        '    22 121          121 22',
        '     11121          12111',
        '       1111  1   1 1111',
        '         1 111121111 1',
        '         2111    11112',
        '       222          222',
    ])


def horn(g,x,flared=False):
    # A side-fired speaking trumpet. The throat sits next to the lips,
    # and the half-open bell has a lip, a shaded interior and a bore.
    z=HORN_MOUNT[2]-.24
    y=Y+HORN_MOUNT[1]
    strip(g,B,(x,Y-1.188,z),(x,y,z),.848,1.118)
    bevel(g,G,x,Y-.989,z,1.284,.439,1.372,.243)
    def r(t,d):return R(y+t,d,d,d*.291,x,z)
    axis=dict(rx=HORN_AXIS[0],rz=HORN_AXIS[2],pivot=(x,y,z))
    bands(g,[G,'marigold',G,'bellmetal','bellmetal','marigold',G],
          r(-HORN_THROAT,2.041),r(-2.929,2.288),r(-2.388,1.497),r(-2.134,1.802),
          r(1.544,3.146),r(4.416,4.979),r(6.261,7.142),r(7.111,7.463),**axis)
    for t,d in ((-1.134,2.471),(1.477,3.611),(4.381,5.509)):
        bevel(g,G,x,y+t,z,d,.276,d,.287,**axis)
    if flared:
        # A rolled lip around the flare catches light as the caller turns.
        bevel(g,'marigold',x,y+6.653,z,7.526,.427,7.526,.291,**axis)
        bevel(g,G,x,y+6.956,z,7.641,.214,7.641,.291,**axis)
        bevel(g,'marigold',x,y-2.476,z,2.317,.258,2.317,.291,**axis)
    bands(g,['marigold',L,B,'stout'],r(7.08,6.875),r(7.167,6.323),r(7.28,5.731),
          r(7.331,4.327),r(7.392,2.484),**axis)


def welcome(p,f):
    # The upturned palm presents the competitors. The open fingers are
    # on the replaceable hand so a live gesture can take precedence.
    x=f.shoulder
    a=p.rig.joints['static_fingers_right']
    a.boxes.clear()
    bevel(a,'skin',x,Y-.673,-.21,2.246,1.866,.991,.202,rz=-6)
    for n,length in enumerate((1.593,1.891,1.747,1.309)):
        r=n-1.5
        base=(x+r*.499,Y-1.287,-.161)
        knuckle=(x+r*.693,Y-1.198-length*.657,-.247-.069*n)
        tip=(x+r*.864,Y-1.161-length,-.572-.089*n)
        strip(a,'skin',base,knuckle,.482,.611,end=(.458,.518))
        strip(a,'skin',knuckle,tip,.449,.511,end=(.338,.397))
    strip(a,'skin',(x-1.031,Y+.114,-.133),(x-1.316,Y-.696,-.971),.767,.794)
    strip(a,'skin',(x-1.316,Y-.696,-.971),(x-1.187,Y-1.238,-1.612),.617,.676)
    planted_grip(p,f,-1,Y,-.947,False)


def herald(p,f):
    welcome(p,f)
    h=p.head
    # The laurel follows the hair from behind the ear up to the temple.
    # Leave the parting and forehead open between its two sprays.
    for s in S:
        path=[(s*3.697,27.553,2.589),(s*4.668,28.211,-.728),
              (s*4.601,29.043,-2.623),(s*3.929,30.386,-3.192),
              (s*3.166,31.565,-3.352)]
        h.path('marigold',path,.393,.467,.166)
        for k,(x,y,z) in enumerate(path[1:]):
            leaf(h,x,y,z-.219,.915,1.779,s*(-34+k*16),G,'marigold')
            leaf(h,x-s*.068,y-.136,z-.276,.839,1.642,s*(45+k*7),G,'marigold')
    b=p.body
    for s in S:
        cut(b,U,R(23.044,1.469,2.187,.324,s*1.172,-1.824),
            R(25.493,1.373,2.278,.321,s*1.713,-1.123,-s*.386))
        strip(b,U,(s*.756,23.188,-2.506),(s*2.677,25.911,-1.651),1.481,1.217)
        strip(b,F,(s*3.287,24.408,-1.739),(s*1.733,22.338,-2.986),2.077,.931)
        strip(b,D,(s*3.227,16.412,-2.167),(s*3.661,23.967,-1.877),1.167,.986)
        strip(b,G,(s*3.526,21.292,-3.059),(s*4.729,24.421,-2.064),.632,.617)
        brass(b,s*3.553,21.771,-3.514,.512,.264)
        a=p.arms[s]
        x=s*f.shoulder
        for n in (0,1):
            strip(a,A if n else F,(x+s*(.546+n*.712),24.657,-.732),
                  (x+s*(.916+n*.721),21.651,-1.927),.811,1.298)
        bevel(a,G,x+s*1.717,22.678,-1.983,.541,.531,.441,.172)
        bevel(a,F,x,23.172,.04,4.693,3.321,5.019,.218,rz=-s*13)
        bevel(a,A,x+s*.271,21.173,.037,4.737,1.288,4.984,.204,rz=-s*9)
        bevel(a,U,x,19.162,-.019,4.233,2.147,4.691,.227)
        a=p.fore[s]
        bands(a,U,R(15.167,3.777,3.913,.887,x,-.123,s*.106),
              R(16.219,4.623,4.73,1.017,x,-.137,s*.103),
              R(18.266,4.448,4.542,.937,x,-.083,s*.083))
        bevel(a,F,x,14.986,-.131,3.771,1.121,4.012,.192,rz=s*6)
        a=p.legs[s]
        x=s*2.17
        bands(a,'cream',R(7.816,3.498,4.187,.921,x),R(8.976,4.544,5.31,1.061,x),
              R(12.083,5.167,5.996,1.274,x),R(15.984,3.943,4.331,.884,x))
        for k in range(4):
            t=radians(7+k*90)
            def r(y,w,u,d):return R(y,w,w,.146,x+u*cos(t),d*sin(t))
            bands(a,F,r(7.911,.766,1.397,1.966),r(9.128,1.182,2.019,2.396),
                  r(12.257,1.256,2.319,2.884),r(15.414,.86,1.824,2.027))
        strip(a,F,(x+s*1.783,14.642,-1.732),(x+s*1.946,11.426,-2.444),
              1.211,.983,end=(1.49,1.267))
        strip(a,F,(x+s*1.946,11.426,-2.444),(x+s*1.478,8.176,-1.483),
              1.379,1.271,end=(.917,1.222))
        bevel(a,'cream',x,7.377,.031,3.864,1.651,4.272,.187,rz=-s*4)
    belt(p,f,D,L,0,1.541,plain=True)
    pouch(p.trim,3.899,15.539,-2.568,2.328,3.076,1.546,roll=-14)
    scroll(p.trim,5.021,14.003,-1.573,1.167,-17)
    b=p.cape
    for n in range(-4,5):
        c=n/4
        z=6.711-5.798*c*c
        y=5.626+1.787*c+1.141*cos(n*3.76)
        cut(b,F if n%3==1 else A,R(y,3.812,2.143,.432,c*9.314,z,c*.216),
            R(24.669,2.419,2.196,.433,c*4.348,2.645-c*c,-.21*c))
        bevel(b,G,c*9.27,y+.38,z,3.927,.886,2.397,.168,rz=c*12)
        if n%2==0:
            strip(b,'marigold',(c*9.294,y+.276,z),(c*9.331,y-1.051,z),.448,.47)
            bevel(b,G,c*9.361,y-1.367,z,.819,1.282,.924,.172,rz=c*15)
    q=b.joint('announcement',0,23.358,2.593)
    panel(q,F,(-8.776,9.466,2.089,3.819),(-3.824,23.142,2.162,2.643),
          d=2.521,fall=.271)
    p.motion.append(('announcement',(5.297,4.331,-7.69),.17))
    b=p.trim
    bevel(b,A,0,22.917,-2.89,5.698,1.275,1.188,.266,rz=-4)
    panel(b,A,(-1.032,13.036,-3.925,7.081),(0,23.281,-2.989,5.903),
          d=.722,fall=.064,face=arena(p))
    for s in S:
        strip(b,G,(s*2.873,23.171,-3.321),(s*3.476-.997,13.213,-4.187),.446,.439)
        strip(b,G,(s*3.48-.997,13.213,-4.188),(-1.334,10.946,-4.739),.539,.539)
    cut(b,A,R(10.893,.769,.768,.174,-1.331,-4.614),R(13.239,7.113,.822,.167,-1.031,-3.934))
    horn(p.grip[-1],-f.shoulder,f.first)

def stonework(p,a):
    def dust(x,y):
        white=(x-4)**2+(y-24)**2<13 or (x-7)**2+(y-21)**2<7 or (x-19)**2+(y-26)**2<14
        fleck=y>13 and (x*31+y*197+x*y*11)%107<max(2,(y-13)*.88)
        if white or fleck:
            return ('plaster',3 if (x*7+y*11)%17<10 else 2)
        return None
    worn=p.rig.texture('plaster_fleck',26,29,dust)
    tools=a
    a=a.joint('work_apron',0,16.473,-3.093)
    panel(a,A,(.083,5.361,-4.163,10.384),(0,16.624,-3.097,6.872),
          d=.968,face=worn,fall=.053)
    # Leather roll with a folded lip. Separate chisel slots are recessed
    # behind it. The tools move with the chest as she lifts the stone.
    panel(a,D,(-.127,10.973,-3.837,6.378),(-.154,15.766,-3.467,6.014),d=.799,fall=.09)
    for i in range(-1,2):
        u=i*1.629
        panel(a,A,(u,11.023,-4.084,1.551),(u-.109,15.704,-3.848,1.593),d=.625,fall=.09)
    bevel(a,'cocoa',-.086,15.881,-3.821,6.581,.971,1.394,.163,rz=4)
    bevel(a,L,-.086,15.932,-3.961,6.713,.713,1.313,.163,rz=4)
    strip(a,L,(-2.977,15.55,-3.974),(-4.851,5.677,-4.543),.369,.392,end=(.437,.346))
    strip(a,L,(2.768,15.936,-3.912),(4.938,5.52,-4.533),.378,.401,end=(.428,.334))
    for s in S:
        # A softer return at the side, with the lining just showing
        # beside the thigh. Fold the top of the pocket behind the belt.
        panel(a,L,(4.363*s,5.663+.22*s,-3.986,2.418),(2.862*s,15.414,-3.149,1.436),
              d=1.061,fall=.233*s)
        panel(a,D,(4.173*s,6.074+.166*s,-4.352,.697),(2.876*s,13.352,-3.817,.254),
              d=.431,fall=.201*s)
        strip(a,D,(s*2.803,7.146,-4.46),(s*3.152,10.573,-4.112),.132,.272,end=(.178,.209))
    for s in S:
        bevel(a,'marigold',s*2.614,15.86+s*.141,-4.329,.341,.368,.197,.134)
    # Two chisels, mallet and a brass square. The cutout is open.
    for i in (-1,0,1):
        x=i*1.629
        y=20.311 if not i else 18.723+.173*i
        strip(tools,'cocoa',(x,15.741,-3.98),(x*1.341,y,-3.798),.741,.749)
        strip(tools,L,(x+.076,15.923,-4.252),(x*1.341+.091,y,-4.083),.361,.271)
        bevel(tools,'gear',x*1.267,y-.397,-3.848,.816,1.796,1.067,.159,rz=-12*i)
        if i:
            bevel(tools,'shears',x*1.277,y-.179,-3.989,.733,1.496,1.061,.166,rz=-12*i)
            bevel(tools,'pique',x*1.366,y+.474,-3.991,.767,.18,1.077,.159,rz=-12*i)
        else:
            bevel(tools,'shears',0,y+.149,-3.867,2.387,1.173,1.448,.156,rz=2)
            bevel(tools,'pique',-.019,y+.529,-4.079,2.434,.17,1.101,.144,rz=2)
            bevel(tools,'links',0,y+.187,-4.479,.911,1.072,.441,.143,rz=2)
    pts=[(-4.547,10.769,-4.667),(-3.096,14.946,-4.528),(-.393,11.669,-4.779)]
    for k in range(3):
        p0,p1=pts[k],pts[(k+1)%3]
        strip(a,'bellmetal',p0,p1,.829,.611)
        strip(a,G,(*p0[:2],p0[2]-.266),(*p1[:2],p1[2]-.266),.612,.327)
        x,y,z=p0
        bevel(a,'marigold',x,y,z-.431,.296,.314,.169,.111)
    strip(a,G,(2.787,16.196,-3.557),(3.367,12.775,-3.797),.293,.264)
    a.hoop(G,2.892,15.481,-3.969,.469,.271,.347,8)
    bevel(a,'straw',3.336,12.376,-3.878,.733,1.552,.834,.163,rz=8)


def mason(p,f):
    h=p.head
    rosette=chart(p,'hammerflowers',[
        '         2 2',
        '   2 2    2',
        '    2    2 2',
        '   2 2',
        ' ',
        '         2 2',
        '   2 2    2',
        '    2    2 2',
        '   2 2',
    ])
    # The folded headscarf clears the asymmetric locks at the left temple.
    cut(h,F,R(29.11,5.731,7.353,1.321,2.351,.937,-.711),
        R(33.62,5.463,6.651,1.476,2.347,.883,-.207),north=rosette)
    cut(h,F,R(28.446,4.018,3.891,.971,4.277,1.747),
        R(32.095,3.683,4.878,.99,6.142,1.471,-.137),north=rosette)
    strip(h,F,(.078,33.043,-1.091),(4.322,28.937,-2.577),1.747,3.118)
    strip(h,'morning',(1.747,32.688,-2.313),(4.534,29.213,-3.041),.593,1.324)
    bevel(h,F,5.276,28.234,.987,1.814,1.863,2.477,.211,rz=17)
    for n in S:
        strip(h,F,(5.317,28.141,1.496),(5.219+n*.726,25.698+n*.637,.82),.618,1.366,
              end=(1.247,1.621))
    b=p.pack
    # Keep the satchel high on the near shoulder. The two tall plans
    # fan past the outside of the scarf in the standing silhouette.
    bevel(b,D,4.773,18.087,6.326,7.679,10.129,5.716,.181,rz=-17)
    for x,y,r,z in ((5.537,24.417,-14,7.992),(7.899,26.447,-17,7.137),
                    (9.629,24.554,-23,5.946)):
        scroll(b,x,y,z,1.447,r)
        bevel(b,B,x-.611,y-1.741,z,2.682,1.373,2.773,.211,rz=r)
    bevel(b,'lock',5.952,22.577,6.331,8.718,1.149,6.016,.189,rz=-19)
    strip(b,D,(6.772,13.316,6.374),(9.121,21.773,6.319),
          1.831,5.013,end=(2.187,4.619))
    strip(b,L,(2.227,14.463,2.136),(3.414,22.732,4.493),
          3.528,2.369,end=(4.174,3.617))
    a=p.body
    panel(a,A,(0,16.128,-2.638,6.343),(0,22.853,-2.313,5.314),d=1.039)
    bevel(a,L,0,22.484,-2.671,5.398,.616,.726,.164)
    panel(a,'cocoa',(0,16.472,-3.046,5.991),(0,19.616,-2.943,5.486),d=.475)
    for i in range(-1,2):
        bevel(a,A,1.618*i,19.813,-3.081,1.449,4.217,.314,.119,rz=i*-5)
    for s in S:
        path=[(s*2.224,18.651,-2.441),(s*2.517,22.611,-2.464),
              (s*2.479,24.853,-.736),(s*2.541,24.617,1.918),(s*2.369,20.116,3.061)]
        a.path(D,path,.827,.984,.222)
        bevel(a,L,s*2.416,21.341,-2.917,.774,1.582,.534,.16,rz=-7*s)
        strip(a,'cream',(s*.276,23.119,-2.599),(s*1.689,24.564,-1.614),
              .621,.561,end=(1.111,.762))
        bevel(a,G,s*2.446,21.78,-3.209,.694,.861,.419,.131,rz=-7*s)
        bevel(a,'marigold',s*2.446,21.893,-3.478,.268,.331,.156,.116)
        q=p.skirt
        panel(q,'wash',(s*2.789,7.128,-.168,5.143),(s*1.878,16.733,.028,3.396),d=5.314,fall=.101*s)
        bevel(q,'cream',s*3.631,7.511,-.221,3.571,.917,5.461,.226,rz=s*9)
        leg=p.legs[s]
        u=s*2.07
        bands(leg,'quiet',R(4.693,3.736,4.173,.716,u),
              R(6.929,4.093,4.715,.823,u),R(10.727,3.813,4.424,.763,u))
        bevel(leg,'gear',u,5.046,-.031,3.849,.871,4.316,.189,rz=s*4)
        strip(q,F,(s*3.059,17.264,-1.291),(s*5.211,10.171,-1.477),
              1.161,2.397,end=(2.217,3.464))
        strip(q,'morning',(s*3.541,16.819,-1.814),(s*5.814,11.611,-2.063),
              1.121,1.611,end=(1.238,1.851))
    belt(p,f,F,'morning',.537,1.637,-5,True)
    belt(p,f,D,'straw',.009,.631,-3,True)
    pouch(p.skirt,-4.757,12.477,-1.436,2.363,4.122,3.467,roll=9)
    stonework(p,p.trim)
    a=p.grip[1]
    x=f.shoulder
    bevel(a,L,x,Y+4.287,-.547,1.264,12.485,1.217,.219)
    for n in range(4):
        bevel(a,'lock',x,Y+1.378*n,-.54,1.293,.298,1.251,.226,rz=8)
    bevel(a,'gear',x,Y+8.374,-.575,1.77,1.052,1.718,.223)
    # Rough limestone, chipped corners and a dark socket. The load is
    # stone at the striking faces, with no wide metal blade silhouette.
    def chip(u,v):
        h=(u*37+v*53+u*v*3)%113
        if h<19 or (u-4)**2+(v-9)**2<4:
            return 'plaster',1 if h<23 else 3
        return None
    flint=p.rig.texture('weathered_stone',14,13,chip)
    def slab(t,w,d):return R(Y+t+.561,w,d,.621,x,-.541)
    bands(a,'plaster',slab(8.226,4.317,3.617),slab(8.717,5.178,4.349),
          slab(12.293,5.267,4.222),slab(12.777,4.719,3.376),
          north=flint,south=flint)
    bevel(a,'links',x,Y+8.719,-.558,2.103,.547,2.227,.161)
    bevel(a,'mallet',x,Y+13.285,-.579,1.363,.476,1.36,.173)
    planted_grip(p,f,1,Y,-.547,False)


def plume(p):
    rows=[
        '      f',
        '     fl  f',
        '   f ll lf',
        '   flllll  f',
        '   llsslllff',
        '   ls22slff',
        '  fs2uu2sll',
        '  ls2dd2sll',
        '   l222sll f',
        '    sslllf',
        '   lllsll',
        '   fslsllf',
        '  flsl  lf',
        '  fll',
        '  ll  f',
        '   l  f  f',
        '   fllfl f',
        '   lllllff f',
        '   lssslfff',
        '  fs222slf',
        '  ls2uu2sll',
        '   s2dd2sll',
        '   ls22sll',
        '  flssllff',
        '  lsslll',
        ' lss  l',
        ' fl',
    ]
    def ink(x,y):
        if x>=len(rows[y]):return None
        key=rows[y][x]
        return {'l':('asea',2),'f':('asea',3),'s':('seaweed',2),
                'u':('morning',3),'d':('indigo',2),'2':(G,2)}.get(key)
    return p.rig.texture('feather_fan',14,len(rows),ink)


def rays(h):
    # Copper disc within the sunburst. The raised rim catches at an
    # oblique angle while the interior remains in the shadow of the hair.
    for n in range(8):
        t=radians((n-3.5)*22.5)
        strip(h,'willow',(-4.683*cos(t),30.34-4.683*sin(t),4.654),
              (4.683*cos(t),30.34+4.683*sin(t),4.654),1.862,.577)
    h.hoop('marigold',0,30.34,3.981,4.894,1.617,1.731,n=16)
    h.hoop(G,0,30.34,3.381,5.267,.617,1.091,n=16)
    for i in range(-5,6):
        t=radians(i*22.5)
        v=8.033 if i%2==0 else 7.806
        d=cos(t);e=sin(t)
        strip(h,'marigold',(e*4.431,30.346+d*4.431,3.641),
              (e*v,30.346+d*v,3.641),.596,.78,end=(.69,.71))
        strip(h,G,(e*5.441,30.346+d*5.441,3.211),(e*v,30.346+d*v,3.211),.316,.331)
    # Follow the skull from the bridge above the brows down behind the ear.
    for s in S:
        for n in range(7):
            for hue,y,z,thickness,depth in ((G,30.427,.061,.758,.763),
                                             ('marigold',30.697,.096,.321,.792),
                                             (U,29.966,.117,.287,.633)):
                def at(i):
                    t=radians(i*18)
                    return s*(4.427+z)*sin(t),y+1.237*cos(t),.346-(4.137+z)*cos(t)
                strip(h,hue,at(n),at(n+1),thickness,depth)


def blessing(p,f):
    # The back of the right hand is above the drape. The opposite palm
    # turns up. Its thumb passes through the loop at the top of the chain.
    x=f.shoulder
    b=p.rig.joints['static_fingers_right']
    b.boxes.clear()
    for i in range(4):
        u=x+(i-1.5)*.566
        z=-.21+.151*(i-1.5)**2
        strip(b,'skin',(u,Y-.261,z),(u+.043,Y-1.364,z),.569,.81)
        strip(b,'skin',(u+.043,Y-1.364,z),(u-.034,Y-1.647,z+.997),
              .487,.612,end=(.471,.576))
    strip(b,'skin',(x-1.141,Y+.511,-.161),(x-1.292,Y-.717,-.209),.864,.941)
    x=-x
    b=p.grip[-1].joint('offering',x,Y,-.24)
    bevel(b,'skin',x-.527,Y-.013,-.296,2.584,1.266,2.663,.203,rz=-17)
    for n in range(4):
        w=(n-1.5)*.618
        v=(1.352,1.633,1.554,1.086)[n]
        a=(x-1.421,Y+.073,-.337+w)
        knuckle=(x-1.361-v*.831,Y+.631,-.623+w*1.137)
        tip=(x-1.612-v*.919,Y+.612+v,-.868+w*1.278)
        strip(b,'skin',a,knuckle,.673,.633,end=(.598,.578))
        strip(b,'skin',knuckle,tip,.616,.591,end=(.463,.454))
    strip(b,'skin',(x+.664,Y-.194,-.733),(x+.541,Y+.976,-1.362),.836,.949)
    strip(b,'skin',(x+.541,Y+.976,-1.362),(x-.094,Y+1.423,-1.611),.711,.813)


def vessel(p,x):
    a=p.grip[-1]
    a.hoop('gear',x+.147,Y-.281,-1.434,.907,.247,.333,n=11)
    a.hoop(G,x+.147,Y-.281,-1.561,.906,.116,.16,n=11)
    b=a.joint('censer',x,Y-1.197,-1.434)
    stem=Y-1.597
    strip(b,L,(x,stem+.673,-1.434),(x,stem-1.396,-1.434),.417,.461)
    b.hoop(G,x,stem-1.826,-1.434,.548,.284,.377,n=8)
    for n in range(3):
        u=radians(n*120-30)
        def pos(t):return x+cos(u)*1.407*t,stem-2.156-t*5.921,-1.434-sin(u)*1.414*t
        strip(b,'gear',pos(0),pos(1),.223,.216)
        for k in range(5):
            bevel(b,G,*pos(.111+k*.207),.354,.501,.429,.228,rz=(n-1)*11)
    def ring(v,w):return R(stem-v,w,w,w*.266,x,-1.434)
    bands(b,[G,'bellmetal',G,'gear',G,'marigold',G,'bellmetal'],
          ring(12.794,1.867),ring(12.229,2.274),ring(11.963,1.372),
          ring(10.637,3.714),ring(9.461,3.871),ring(9.043,4.274),
          ring(8.679,3.671),ring(8.114,3.183),ring(7.091,1.681))
    bevel(b,G,x,stem-6.896,-1.434,1.333,.663,1.377,.159)
    for h,r in ((8.174,1.578),(10.778,1.828),(12.153,1.084)):
        cut(b,'marigold',ring(h+.123,r*2+.172),ring(h-.139,r*2+.211))
    e=b.joint('lit_embers',x,stem-10,-1.434)
    for j in range(10):
        t=radians(36*j)
        bevel(e,'light',x+1.898*cos(t),stem-10.038,-1.434+1.897*sin(t),.512,.744,.517,.193)
        bevel(e,'gear',x+1.439*cos(t),stem-8.064,-1.434+1.431*sin(t),.431,.537,.429,.171)
    p.motion.append(('censer',(8,13,7),.41))


def cleric(p,f):
    rays(p.head)
    blessing(p,f)
    skirt(p,f,A,.836,16.576,10.486,folds=10,edge='marigold',fall=.027)
    feather=plume(p)
    front=chart(p,'sanctuary',[
        '       2',
        '   2  23   2',
        '    2 22  2',
        '     21112',
        '    2122211',
        ' 2211213121122',
        '    2122211',
        '     21112',
        '    2 22  2',
        '   2  23   2',
        '       2',
        '',
        '   12     21',
        '  221  1  122',
        '    11 2 11',
        '     12121',
        '      121',
        '       1',
    ])
    b=p.body
    bevel(b,'bellmetal',0,23.397,-.14,7.957,2.487,5.643,.221)
    # Knot and loose ends descend from the pectoral. The teal stripe
    # continues down the inside of each feathered panel.
    panel(p.skirt,'gear',(0,9.782,-4.527,1.142),(0,16.868,-3.372,.773),d=.801)
    bevel(p.skirt,G,0,10.427,-4.548,1.219,.671,.942,.173)
    for s,side in SIDES:
        x=s*f.shoulder
        c=p.cape
        panel(c,F,(s*6.381,4.427,2.273,6.771),(s*2.921,24.073,2.13,4.437),
              d=3.369,fall=.094*s,face=front,back=front)
        strip(b,G,(s*2.741,23.834,-2.366),(0,20.511,-3.489),.391,.441)
        strip(b,L,(s*1.274,17.061,-3.491),(s*2.884,24.717,-2.483),.487,.587)
        panel(b,F,(s*2.664,14.674,-2.793,2.456),(s*2.512,23.718,-2.271,2.227),d=.827)
        panel(b,U,(s*3.227,17.546,-3.247,2.617),(s*3.591,24.63,-1.862,4.841),
              d=.937,fall=s*.297,face=front,lean=s*-.274)
        strip(b,'marigold',(s*4.597,17.942,-3.566),(s*6.019,23.996,-2.146),.368,.501)
        strip(b,'gear',(s*2.062,17.127,-3.479),(s*1.368,25.243,-2.244),.393,.817)
        a=p.skirt
        panel(a,F,(s*4.092,1.267,-4.117,3.687),(s*2.821,15.819,-2.487,2.092),
              d=1.621,fall=s*.04)
        panel(a,U,(s*4.837,5.637,-5.228,4.317),(s*3.522,16.278,-3.181,3.391),
              d=.812,face=feather,fall=s*.091)
        panel(a,F,(s*2.477,1.13,-5.074,.794),(s*1.722,16.278,-3.19,.469),d=.873)
        strip(a,G,(s*1.968,2.363,-5.384),(s*2.936,2.517,-5.351),.512,.441)
        for k in S:
            strip(a,'marigold',(s*(4.863+k*2.169),5.572,-5.398),(s*(3.414+k*1.581),16.275,-3.424),
                  .325,.489)
        bevel(a,G,s*4.817,5.748,-5.271,4.768,.347,.971,.163,rz=s*6)
        for n in range(3):
            y=5.131+.129*n
            u=s*(3.517+1.36*n)
            strip(a,G,(u,5.941,-5.271),(u,y-.149,-5.347),.216,.219)
            bevel(a,'bellmetal',u,y-.441,-5.393,.461,.931,.519,.201,rz=-4*s)
        upper=p.arms[s]
        cuff=upper.joint('drape_'+side,x,18.617,.071)
        # Attach each inner sleeve to the forearm. The outer embroidered
        # cuff turns back under gravity from a separate pin at the elbow.
        # Sweep the lower hem of the offering sleeve back so the vessel
        # can swing across the body, including the release of a blessing.
        tuck=.692 if s<0 else 0
        cut(cuff,'wash',R(10.088,4.614,3.984,1.124,x+s*.283,.674+tuck),
            R(19.613,3.83,4.033,.958,x,.046))
        for n in S:
            panel(cuff,A,(x+n*2.067,10.054,.534+tuck,1.356),
                  (x+n*1.593,19.233,.211,1.167),d=4.133,fall=.11*n,face=front)
            bevel(cuff,G,x+n*1.971,10.316,.536+tuck,1.664,.437,4.412,.117,rz=7*n)
        bevel(cuff,U,x,10.432,.514+tuck,5.023,.721,4.476,.186)
        # Dark linen inside the sleeve and open bands on the cuff.
        panel(cuff,'gear',(x,11.148,-1.414+tuck,2.741),(x,18.513,-1.941+tuck*.393,2.216),d=.557)
        panel(cuff,'wash',(x+s*.288,11.43,-1.737+tuck,1.393),
              (x+s*.167,16.758,-1.919+tuck*.394,1.113),d=.474)
        wrist=p.fore[s]
        bevel(wrist,A,x,15.973,-.214,4.197,2.693,4.636,.194,rz=s*6)
        bevel(wrist,G,x,15.576,-.217,4.321,.513,4.712,.219,rz=s*6)
    panel(b,'wash',(0,15.742,-3.286,3.826),(0,20.469,-3.123,3.734),d=.782)
    bevel(b,U,0,18.431,-3.558,3.839,3.992,.394,.121)
    for s in S:
        strip(b,'marigold',(s*1.876,16.492,-3.717),(s*1.876,20.334,-3.717),.269,.297)
        strip(b,'marigold',(-1.869,18.437+s*1.921,-3.717),(1.869,18.437+s*1.921,-3.717),
              .259,.322)
        bevel(b,G,s*1.137,21.522,-3.378,.764,.397,.592,.183,rz=s*27)
    star(b,0,18.431,-3.904,1.417,6,'marigold')
    brass(b,0,18.412,-4.032,.71,.242)
    vessel(p,-f.shoulder)

def halberd(a,x):
    # Preserve the working steel, haft and lower counterweight. The
    # simulator walks only the nondyed boxes on this exact joint.
    a.box('wood',x,Y+1.97,-1.36,1.23,36,1.26)
    for j in (-15,-9,9,13,17):
        a.box('gold',x,Y+j,-1.36,1.62,1.14,1.61)
    # The spear, beak and flared edge are all working steel. Build the
    # silhouette in the blade plane, with a thin bevel seen end on.
    a.box('iron',x,Y+15.882,-1.405,1.682,6.257,1.776)
    for n in range(5):
        a.box('silver' if n>2 else 'links',x,Y+19.432+n*.874,-1.41,
              1.742-n*.335,1.126,1.497-n*.272)
    a.box('gear',x+.291,Y+15.394,-1.417,5.553,1.843,1.219)
    a.box('iron',x+1.722,Y+15.367,-1.406,2.913,2.363,1.274)
    # The belly of the axe narrows at the haft, bows out at the bit
    # and hooks back at the heel. Keep the diamond tip on the reverse.
    for side in S:
        # Use the same rotated solids in both renderers and in OathSteel.
        # Leave a real notch between the inner heel and the socket.
        a.box('iron',x+2.746,Y+15.347+side*1.344,-1.399,2.327,1.426,1.153,rz=side*31)
        a.box('mist',x+3.866,Y+15.347+side*1.517,-1.416,1.733,3.438,.981,rz=side*3)
        a.box('silver',x+4.891,Y+15.347+side*1.391,-1.408,.741,2.936,.537,rz=side*4)
        reach=1.153 if side<0 else .904
        a.box('mist',x+3.546,Y+15.347+side*(2.627+.793*reach),-1.414,
              1.211,1.849*reach,.835,rz=side*14)
        a.box('silver',x+4.236,Y+15.347+side*(2.655+.849*reach),-1.407,
              .757,2.147*reach,.542,rz=side*31)
        a.box('silver',x+3.318,Y+15.347+side*(2.652+2.013*reach),-1.41,
              .561,1.474*reach,.421,rz=side*29)
        a.box('gear',x-.149,Y+15.292,-1.416+side*.818,.876,.878,.36,rz=45)
        a.box('silver',x-.149,Y+15.292,-1.416+side*1.014,.447,.449,.123,rz=45)
    a.box('iron',x-2.426,Y+15.463,-1.425,1.722,1.316,1.051)
    a.box('mist',x-3.171,Y+15.463,-1.408,1.342,1.317,.798,rz=45)
    a.box('silver',x-3.69,Y+15.468,-1.419,.986,.995,.361,rz=45)
    # A pair of cloth tails under the lower socket. No damage from these.
    for s in S:
        a.box(F,x+.953*s,Y+9.089,-1.434,.756,4.288,1.134,rz=s*9)
    a.box(F,x,Y+8.806,-2.064,.691,4.607,.701,rz=-3)
    a.box(F,x,Y+11.316,-1.398,1.903,1.188,1.887)


def casque(p,f):
    b=p.head
    bands(b,['gear','links','gear'],R(29.714,9.761,9.472,2.171,0,-.16),
          R(30.347,9.791,9.761,2.093,0,-.127),R(32.84,9.071,9.166,2.169),
          R(34.418,4.859,5.183,1.217,0,.419))
    bevel(b,'links',0,30.224,-.28,10.016,.836,9.917,.219)
    bevel(b,'silver',0,29.776,-.28,10.089,.281,9.937,.212)
    bevel(b,'gear',0,29.513,-.274,9.943,.302,9.716,.213)
    for s in S:
        panel(b,'gear',(s*5.111,26.023,.997,1.983),(s*4.119,30.079,.521,1.364),
              d=6.394,fall=s*.184)
        panel(b,'links',(s*5.232,26.274,.847,1.993),(s*4.327,28.391,.589,1.481),
              d=6.797,fall=s*.174,lean=.317*s)
        bevel(b,'silver',s*5.166,26.141,.842,2.14,.401,6.937,.145,rz=s*9)
        strip(b,'iron',(s*4.133,29.837,-3.318),(s*5.767,26.169,-2.496),.471,.642)
        strip(b,'links',(s*1.627,33.983,-1.714),(s*3.577,31.533,-3.947),
              1.231,.643,end=(1.726,.871))
        strip(b,'silver',(s*2.051,33.246,-2.247),(s*3.983,30.597,-3.686),
              .334,.481,end=(.374,.477))
        for n in range(3):
            x=s*(1.613+n*1.023)
            bevel(b,'silver',x,30.548,-5.197+.116*n*n,.327,.341,.314,.193)
    b.path('silver',[(0,28.933,-5.324),(0,30.582,-5.243),(0,32.758,-4.827),
                     (0,34.517,-2.294),(0,34.549,2.967),(0,32.654,4.669)],1.062,.607,.137)
    bevel(b,'iron',0,29.864,-5.327,.613,2.267,.314,.173,rx=4)
    bevel(b,'silver',0,28.976,-5.384,1.091,.827,.467,.172,rx=4)
    bevel(b,'gear',0,34.527,.468,2.617,1.452,2.969,.21)
    bevel(b,G,0,35.127,.591,2.093,.672,2.341,.203)
    a=b.joint('crest',0,35.391,.601)
    # Arch from the socket in a broad curve, then hang free of the
    # helmet. Split the vane into shorter stepped feathers along the keel.
    sweep=[(.117,35.691,.667),(1.09,36.587,.76),(2.394,37.193,.739),
           (3.757,37.271,.774),(5.152,36.748,.863),(6.143,35.825,.931),
           (6.684,34.623,1.123),(6.924,33.037,1.277),(6.811,31.528,1.439),
           (6.528,30.172,1.621)]
    for n,((x,y,z),end) in enumerate(zip(sweep,sweep[1:])):
        w=2.567 if n<6 else 2.346-.479*(n-6)
        strip(a,A,(x,y,z),end,w,2.637,end=(w if n<8 else .672,2.113),lap=.411)
        t=radians(32-n*13)
        dx,dy=sin(t),-cos(t)
        length=1.637+sin(radians(n*23))*.514
        strip(a,F,(x+.219,y-.231,z-.661),(x+length*dx,y+length*dy,z-1.043),
              1.683,1.719,end=(.811,1.164))
    p.motion.append(('crest',(8,6,3),.16))


def guard(p,f):
    casque(p,f)
    halberd(p.grip[1],f.shoulder)
    for s in S:
        x=f.shoulder*s
        a=p.arms[s]
        for k in range(3):
            u=x+s*(.181+.126*k)
            w=4.639-.386*k
            d=5.043-.461*k
            y=23.061-k*1.212
            bands(a,'links',R(y-.996,w,d,w*.246,u,.017,-s*.266),
                  R(y+.247,w*.955,d*.939,w*.226,u-s*.127,.024,-s*.184),
                  R(y+.697,w*.756,d*.791,w*.184,u-s*.451,.049,-s*.139))
            if k!=2:
                bevel(a,'silver',u,y-.794,.033,w+.083,.238,d+.108,.242,rz=-15*s)
            else:
                for i in range(9):
                    t=radians(i*40)
                    bevel(a,'iron' if i%2 else 'links',u+1.806*sin(t),y+.134*(i%2),
                          1.947*cos(t),.798,.942,.857,.188,ry=40*i,rz=-19*s)
        # Roll the cap over the shoulder in two arcs. The bright
        # piping follows the rim and the shorter lames fold under it.
        strip(a,'links',(x-s*1.567,24.041,-.762),(x+s*.589,23.903,-.864),
              1.267,2.956,end=(1.069,2.901))
        strip(a,'links',(x+s*.489,23.96,-.864),(x+s*2.169,22.408,-1.089),
              1.025,2.806,end=(.685,2.134))
        strip(a,'silver',(x-s*1.529,23.582,-2.461),(x+s*.273,23.253,-2.489),
              .258,.334,end=(.26,.344))
        strip(a,'silver',(x+s*.243,23.264,-2.489),(x+s*2.087,21.773,-2.21),
              .262,.341,end=(.189,.276))
        wrist=p.fore[s]
        bevel(wrist,'links',x,16.487,.027,3.611,3.441,3.847,.214,rz=-s*6)
        for n in S:
            bevel(wrist,'silver',x,16.617+n*1.377,-.021,3.809,.529,4.027,.218,rz=-s*6)
        for n in range(7):
            t=radians(n*360/7)
            bevel(a,'links',x+1.671*sin(t),19.326,.044+1.786*cos(t),1.007,1.092,1.187,.213,
                  rz=s*21,ry=n*360/7)
        q=p.skirt
        panel(q,A,(s*5.313,7.977,-.148,4.473),(s*3.426,16.196,-.112,3.132),
              d=5.447,fall=.161*s)
        for n in range(4):
            u=s*(2.363+n*.716)
            panel(q,'links' if n%2 else 'gear',(u+s*.828,9.919,-3.184+n*.146,1.142),
                  (u*.899,15.924,-2.787+n*.109,.941),d=.977,fall=.11*s)
            for k in range(3):
                bevel(q,'silver' if k==2 else 'links',u+s*.747-k*.067,
                      10.264+k*1.126,-3.701+n*.132,1.146,.681,.693,.168,rz=s*8)
        for n in range(2):
            panel(p.cape,F if n else A,(s*(2.094+4.341*n),4.737+1.243*n,5.472-n*1.928,5.381),
                  (s*(1.27+2.844*n),24.227,2.711-n*.569,3.356),d=2.614,fall=.164*s)
    b=p.body
    bevel(b,'links',0,24.046,-.151,6.397,2.289,5.783,.227)
    bevel(b,'silver',0,24.811,-.197,6.568,.517,5.793,.231)
    for n in range(7):
        bevel(b,'iron',(n-3)*.719,24.259,-3.206,.439,1.36,.451,.207,rz=9)
    panel(b,A,(0,15.748,-2.669,6.162),(0,23.967,-2.951,7.911),d=1.243)
    for s in S:
        strip(b,F,(s*1.751,17.638,-3.294),(s*1.902,22.831,-3.637),.827,.381)
        strip(b,'cream',(s*2.943,22.193,-3.464),(s*4.297,24.917,-1.576),
              .706,.621,end=(.992,1.073))
    for s in S:
        strip(b,'cream',(s*3.026,15.829,-3.124),(s*3.78,23.461,-3.495),.47,.499)
        strip(b,'cream',(s*3.683,23.484,-3.048),(s*4.859,25.172,-.862),.813,1.136)
        brass(b,s*3.687,22.896,-3.633,.491,.248)
    bevel(b,'cream',0,20.041,-3.883,4.363,2.639,.718,.173)
    for n in range(-1,2):
        bevel(b,U,1.726*n,21.443,-3.921,.843,.976,.614,.136)
    bevel(b,A,0,19.254,-4.242,1.396,1.613,.377,.119)
    for s in S:
        bevel(b,A,s*1.475,20.051,-4.248,.483,.633,.294,.142)
        bevel(b,'cream',s*1.721,18.952,-4.024,.811,.958,.512,.173)
        bevel(b,'silver',s*3.646,23.681,-3.171,.691,.601,.534,.203,rz=s*13)
    belt(p,f,D,'gear',.41,1.579,angle=-6)
    pouch(p.skirt,4.936,13.874,-3.531,3.622,3.876,2.657,roll=-13)
    strip(p.skirt,D,(3.531,16.348,-3.316),(3.148,10.534,-4.593),.754,.913)
    for n in range(2):
        bevel(p.skirt,G,3.466-.161*n,15.421-1.39*n,-4.317-.331*n,
              .778,.652,.393,.182,rz=-7)
    bevel(b,D,0,16.662,-3.471,6.071,1.337,.692,.188,rz=-6)
    bevel(b,G,-.061,16.633,-3.869,2.171,1.872,.488,.163,rz=-6)
    bevel(b,B,-.058,16.633,-4.127,1.469,1.202,.249,.163,rz=-6)
    strip(b,G,(-.178,16.739,-4.279),(.827,16.661,-4.229),.283,.274)
    a=p.skirt
    panel(a,A,(-.193,7.411,-4.034,5.147),(0,16.451,-2.98,4.477),d=.681)
    for s in S:
        strip(a,'cream',(s*2.401-.177,7.373,-4.14),(s*2.114,16.367,-3.098),.527,.697)
        panel(a,'cream',(s*1.931-.197,5.866,-4.33,1.474),
              (s*1.894-.188,7.796,-4.041,1.467),d=.637,fall=-.194*s)
    bevel(a,'cream',-.193,7.746,-4.057,4.612,.947,.752,.171)
    bevel(a,'cream',-.193,8.564,-4.014,1.139,.978,.799,.159)


def tower(p,f):
    (herald,mason,cleric,guard)[f.job-HERALD](p,f)
