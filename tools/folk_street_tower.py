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
from folk_street_guild import scroll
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


def horn(g,x):
    # A side-fired speaking trumpet. The throat sits next to the lips,
    # and the half-open bell has a lip, a shaded interior and a bore.
    z=-.947
    y=Y+3.323
    strip(g,B,(x,Y-1.188,z),(x,y,z),.848,1.118)
    bevel(g,G,x,Y-.989,z,1.284,.439,1.372,.243)
    def r(t,d):return R(y+t,d,d,d*.291,x,z)
    axis=dict(rx=-34,rz=84,pivot=(x,y,z))
    bands(g,[G,'marigold',G,'bellmetal','bellmetal','marigold',G],
          r(-3.524,2.041),r(-2.929,2.288),r(-2.388,1.497),r(-2.134,1.802),
          r(1.544,3.146),r(4.416,4.979),r(6.261,7.142),r(7.111,7.463),**axis)
    for t,d in ((-1.134,2.471),(1.477,3.611),(4.381,5.509)):
        bevel(g,G,x,y+t,z,d,.276,d,.287,**axis)
    bands(g,['marigold',L,B,'stout'],r(7.08,6.875),r(7.167,6.323),r(7.28,5.731),
          r(7.331,4.327),r(7.392,2.484),**axis)


def herald(p,f):
    h=p.head
    for s in S:
        path=[(s*4.035,28.318,2.389),(s*5.961,28.671,-1.417),
              (s*5.499,29.634,-3.411),(s*4.148,30.759,-4.89),(s*1.934,32.489,-4.937)]
        h.path('marigold',path,.417,.482,.153)
        for k,(x,y,z) in enumerate(path[1:]):
            for n in S:
                leaf(h,x,y,z-.341,.921,2.129,s*(n*41+18+k*7),G,'marigold')
    b=p.body
    for s in S:
        strip(b,U,(s*.756,23.188,-2.506),(s*2.677,25.911,-1.651),1.481,1.217)
        strip(b,F,(s*3.287,24.408,-1.739),(s*1.733,22.338,-2.986),2.077,.931)
        strip(b,D,(s*3.227,16.412,-2.167),(s*3.661,23.967,-1.877),1.167,.986)
        strip(b,G,(s*3.526,21.292,-3.059),(s*4.729,24.421,-2.064),.632,.617)
        brass(b,s*3.553,21.771,-3.514,.512,.264)
        a=p.arms[s]
        x=s*f.shoulder
        bevel(a,F,x,23.172,.04,4.693,3.321,5.019,.218,rz=-s*13)
        bevel(a,A,x+s*.271,21.173,.037,4.737,1.288,4.984,.204,rz=-s*9)
        bevel(a,U,x,19.162,-.019,4.233,2.147,4.691,.227)
        a=p.fore[s]
        bevel(a,U,x,16.749,-.131,4.607,2.976,4.82,.221,rz=s*6)
        bevel(a,F,x,14.986,-.131,4.194,1.121,4.307,.192,rz=s*6)
        a=p.legs[s]
        x=s*2.17
        bands(a,'cream',R(7.816,3.498,4.187,.921,x),R(8.976,4.544,5.31,1.061,x),
              R(12.083,5.167,5.996,1.274,x),R(15.984,3.943,4.331,.884,x))
        for k in range(4):
            t=radians(22+k*90)
            def r(y,w,u,d):return R(y,w,w,.146,x+u*cos(t),d*sin(t))
            bands(a,F,r(7.911,.766,1.397,1.966),r(9.128,1.182,2.019,2.396),
                  r(12.257,1.256,2.319,2.884),r(15.414,.86,1.824,2.027))
        bevel(a,'wash',x,7.377,.031,3.864,1.414,4.272,.187,rz=-s*4)
    belt(p,f,D,L,0,1.541,plain=True)
    pouch(p.trim,3.899,15.539,-2.568,2.328,3.076,1.546,roll=-14)
    scroll(p.trim,5.021,14.003,-1.573,1.167,-17)
    b=p.cape
    for n in range(-4,5):
        c=n/4
        z=6.711-5.798*c*c
        y=5.133+.818*c+1.413*cos(n*3.76)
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
    horn(p.grip[-1],-f.shoulder)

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
    panel(a,A,(.109,5.559,-4.131,7.947),(0,16.624,-3.097,6.567),
          d=.968,face=worn,fall=.053)
    panel(a,D,(-.214,11.139,-3.844,5.981),(-.154,15.992,-3.361,5.336),d=.797,fall=.09)
    bevel(a,A,-.086,15.893,-3.608,5.676,.774,1.372,.166,rz=4)
    for s in S:
        bevel(a,'marigold',s*2.614,15.86+s*.141,-4.329,.341,.368,.197,.134)
    # Two chisels, mallet and a brass square. The cutout is open.
    for i in (-1,0,1):
        x=i*1.413
        y=20.057 if not i else 18.356+.471*i
        strip(tools,L,(x,15.597,-3.829),(x*1.337,y,-3.619),.473,.593)
        bevel(tools,'links',x*1.277,y-.286,-3.626,.783,1.626,1.039,.182,rz=-11*i)
        if not i:
            bevel(tools,'silver',0,y+.274,-3.639,2.228,1.014,1.383,.141,rz=3)
    pts=[(-4.547,10.769,-4.667),(-3.096,14.946,-4.528),(-.393,11.669,-4.779)]
    for k in range(3):
        strip(a,G,pts[k],pts[(k+1)%3],.624,.583)
        x,y,z=pts[k]
        bevel(a,'marigold',x,y,z-.337,.226,.266,.144,.113)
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
    bevel(b,D,2.743,18.67,4.741,7.523,10.923,4.797,.194,rz=-11)
    for i in range(3):
        x=1.268+2.454*i
        y=25.087+(0,1.816,-.185)[i]
        r=-9-i*4
        scroll(b,x,y,4.636,1.481,r)
        bevel(b,B,x-.581,y-1.346,4.624,2.811,1.369,2.988,.193,rz=r)
    bevel(b,'lock',3.783,23.149,4.761,8.396,1.34,5.134,.187,rz=-14)
    a=p.body
    panel(a,A,(0,16.128,-2.559,6.271),(0,22.428,-2.313,5.037),d=.877)
    for s in S:
        path=[(s*2.224,18.651,-2.441),(s*2.517,22.611,-2.464),
              (s*2.479,24.853,-.736),(s*2.541,24.617,1.918),(s*2.727,19.68,3.087)]
        a.path(D,path,.827,.984,.222)
        bevel(a,L,s*2.416,21.341,-2.917,.774,1.582,.534,.16,rz=-7*s)
        bevel(a,G,s*2.446,21.78,-3.209,.429,.614,.338,.131,rz=-7*s)
        q=p.skirt
        panel(q,'wash',(s*2.451,7.327,-.168,5.138),(s*1.878,16.733,.028,3.396),d=5.173,fall=.101*s)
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
    bevel(a,L,x,Y+4.091,-.547,1.264,12.091,1.217,.219)
    for n in range(4):
        bevel(a,'lock',x,Y+1.378*n,-.54,1.293,.298,1.251,.226,rz=8)
    bevel(a,'gear',x,Y+7.916,-.575,1.77,1.052,1.718,.223)
    bevel(a,'mallet',x,Y+10.566,-.576,5.834,3.772,3.751,.165)
    bevel(a,'links',x,Y+10.541,-.594,.857,4.219,4.074,.161)
    for s in S:
        bevel(a,'links',x+2.708*s,Y+10.593,-.574,.873,3.593,3.861,.161)
        bevel(a,'silver',x+s*2.479,Y+9.476,-2.547,.72,1.014,.236,.166,rz=12*s)
    bevel(a,B,x,Y+12.786,-.579,1.113,.554,1.139,.149)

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
        return {'l':('verdigris',3),'f':('shamrock',3),'s':('seaweed',2),
                'u':('morning',2),'d':('indigo',1),'2':(G,2)}.get(key)
    return p.rig.texture('feather_fan',14,len(rows),ink)


def rays(h):
    h.hoop('marigold',0,30.34,3.981,4.894,1.617,1.731,n=16)
    h.hoop(G,0,30.34,3.381,5.267,.617,1.091,n=16)
    for i in range(-5,6):
        t=radians(i*22.5)
        v=8.033 if i%2==0 else 7.806
        d=cos(t);e=sin(t)
        strip(h,'marigold',(e*4.431,30.346+d*4.431,3.641),
              (e*v,30.346+d*v,3.641),.596,.78,end=(.69,.71))
        strip(h,G,(e*5.441,30.346+d*5.441,3.211),(e*v,30.346+d*v,3.211),.316,.331)
    bevel(h,G,0,31.514,.31,9.674,1.248,8.724,.253,rz=-6)
    bevel(h,U,0,31.314,.288,9.779,.621,8.939,.247,rz=-6)


def vessel(p,x):
    a=p.grip[-1]
    a.hoop(G,x,Y-.213,-.961,1.169,.456,.477,n=9)
    b=a.joint('censer',x,Y-.871,-.967)
    b.hoop(G,x,Y-1.841,-.961,.538,.266,.337,n=8)
    for n in range(3):
        u=radians(n*120-30)
        def pos(t):return x+cos(u)*1.883*t,Y-2.156-t*5.731,-1.101-sin(u)*1.816*t
        strip(b,'gear',pos(0),pos(1),.223,.216)
        for k in range(5):
            bevel(b,G,*pos(.111+k*.207),.354,.501,.429,.228,rz=(n-1)*11)
    def ring(v,w):return R(Y-v,w,w,w*.266,x,-1.127)
    bands(b,[G,'bellmetal',G,'gear',G,'marigold',G,'bellmetal'],
          ring(12.794,2.534),ring(12.2,2.833),ring(11.746,1.673),
          ring(10.637,4.343),ring(9.461,4.433),ring(9.043,4.946),
          ring(8.679,4.281),ring(8.114,4.293),ring(7.091,1.743))
    bevel(b,G,x,Y-6.896,-1.114,1.333,.663,1.377,.159)
    e=b.joint('lit_embers',x,Y-10,-1.74)
    for j in range(10):
        t=radians(36*j)
        bevel(e,'light',x+2.147*cos(t),Y-10.038,-1.129+2.141*sin(t),.469,.669,.416,.203)
    p.motion.append(('censer',(8,13,7),.41))


def cleric(p,f):
    rays(p.head)
    skirt(p,f,A,1.173,16.576,10.486,folds=10,edge='marigold',fall=.027)
    feather=plume(p)
    front=goldleaf(p)
    b=p.body
    bevel(b,'bellmetal',0,23.397,-.14,7.957,2.487,5.643,.221)
    for s,side in SIDES:
        x=s*f.shoulder
        c=p.cape
        panel(c,F,(s*6.381,4.427,2.273,6.771),(s*2.921,24.073,2.13,4.437),
              d=3.369,fall=.094*s,face=front,back=front)
        strip(b,G,(s*2.741,23.834,-2.366),(0,20.511,-3.489),.391,.441)
        panel(b,F,(s*2.664,14.674,-2.793,2.456),(s*2.512,23.718,-2.271,2.227),d=.827)
        panel(b,U,(s*3.889,15.272,-3.116,3.317),(s*3.342,24.63,-1.862,4.272),
              d=.864,fall=s*.101,face=front)
        a=p.skirt
        panel(a,F,(s*4.092,1.267,-4.117,3.687),(s*2.821,15.819,-2.487,2.092),
              d=1.621,fall=s*.04)
        panel(a,U,(s*4.837,5.637,-5.228,4.317),(s*3.522,16.278,-3.181,3.391),
              d=.812,face=feather,fall=s*.091)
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
        cut(cuff,'wash',R(10.088,4.614,3.984,1.124,x+s*.283,.674),
            R(19.613,3.83,4.033,.958,x,.046))
        for n in S:
            panel(cuff,A,(x+n*2.067,10.054,.534,1.356),
                  (x+n*1.593,19.233,.211,1.167),d=4.133,fall=.11*n,face=front)
            bevel(cuff,G,x+n*1.971,10.316,.536,1.664,.437,4.412,.117,rz=7*n)
        bevel(cuff,U,x,10.432,.514,5.023,.721,4.476,.186)
        wrist=p.fore[s]
        bevel(wrist,A,x,15.973,-.214,4.197,2.693,4.636,.194,rz=s*6)
        bevel(wrist,G,x,15.576,-.217,4.321,.513,4.712,.219,rz=s*6)
    panel(b,'wash',(0,15.742,-3.286,3.826),(0,20.469,-3.123,3.734),d=.782)
    bevel(b,U,0,18.431,-3.558,3.839,3.992,.394,.121)
    star(b,0,18.431,-3.904,1.417,6,'marigold')
    brass(b,0,18.412,-4.032,.71,.242)
    vessel(p,-f.shoulder)

def halberd(a,x):
    # Preserve the working steel, haft and lower counterweight. The
    # simulator walks only the nondyed boxes on this exact joint.
    a.box('wood',x,Y+1.97,-1.36,1.23,36,1.26)
    for j in (-15,-9,9,13,17):
        a.box('gold',x,Y+j,-1.36,1.62,1.14,1.61)
    a.box('iron',x,Y+16.26,-1.44,2.07,6.63,2.44)
    for j in range(4):
        a.box('silver',x,Y+19.91+j*.99,-1.41,2.01-j*.42,1.33,1.96-j*.38)
    a.box('iron',x+.44,Y+15.34,-1.41,8.21,2.74,1.82)
    a.box('mist',x+3.44,Y+15.29,-1.41,2.77,5.23,1.68)
    for s in S:
        a.box('silver',x+5.17,Y+15.29+1.51*s,-1.41,1.04,4.74,1.13,rz=-s*9)
        a.box('mist',x+4.16,Y+15.29+3.21*s,-1.41,2.29,2.41,1.14,rz=-s*21)
        a.box(F,x+.96*s,Y+9,-1.43,1.03,4.41,.77,rz=s*11)
    scale=(.888,1.047,.931)
    anchor=(x,Y+15,-1.41)
    for box in a.boxes:
        if box['origin'][1]+.5*box['size'][1]<=Y+12:continue
        for key in ('origin','pivot'):
            if key in box:box[key]=vector(b+(u-b)*s for u,s,b in zip(box[key],scale,anchor))
        box['size']=vector(w*s for w,s in zip(box['size'],scale))
    a.box('iron',x-3.271,Y+15.637,-1.487,2.696,1.354,1.538,rz=-16)
    a.box('silver',x-4.847,Y+15.306,-1.48,1.61,.937,.961,rz=-15)


def casque(p,f):
    b=p.head
    bands(b,['gear','links','gear'],R(29.714,9.761,9.472,2.171,0,-.16),
          R(30.347,9.791,9.761,2.093,0,-.127),R(32.84,9.071,9.166,2.169),
          R(34.418,4.859,5.183,1.217,0,.419))
    bevel(b,'links',0,30.374,-.28,10.066,.769,9.964,.219)
    bevel(b,'silver',0,29.932,-.28,10.139,.281,9.966,.212)
    for s in S:
        panel(b,'gear',(s*5.111,26.023,.997,1.983),(s*4.119,30.079,.521,1.364),
              d=6.394,fall=s*.184)
        panel(b,'links',(s*5.232,26.274,.847,1.993),(s*4.327,28.391,.589,1.481),
              d=6.797,fall=s*.174,lean=.317*s)
        bevel(b,'silver',s*5.166,26.141,.842,2.14,.401,6.937,.145,rz=s*9)
        strip(b,'iron',(s*4.133,29.837,-3.318),(s*5.767,26.169,-2.496),.471,.642)
        for n in range(3):
            x=s*(1.613+n*1.023)
            bevel(b,'silver',x,30.548,-5.197+.116*n*n,.327,.341,.314,.193)
    b.path('silver',[(0,28.933,-5.324),(0,30.582,-5.243),(0,32.758,-4.827),
                     (0,34.517,-2.294),(0,34.549,2.967),(0,32.654,4.669)],1.062,.607,.137)
    bevel(b,'iron',0,29.992,-5.327,.613,2.011,.314,.173,rx=4)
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
            u=x+s*(.631+.203*k)
            w=5.717-.387*k
            d=5.913-.294*k
            y=23.716-k*1.561
            cut(a,'links',R(y-.916,w,d,w*.201,u,.017,-s*.303),
                R(y+.827,w*.781,d*.833,w*.168,u-s*.411,.016,-s*.241))
            bevel(a,'silver',u,y-.679,.033,w+.241,.427,d+.271,.209,rz=-18*s)
        strip(a,'iron',(x-s*1.521,24.377,-1.024),(x+s*2.911,22.947,-1.564),
              1.223,2.919,end=(.773,2.361))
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
        strip(b,'cream',(s*3.026,15.829,-3.124),(s*3.78,23.461,-3.495),.47,.499)
        strip(b,'cream',(s*3.683,23.484,-3.048),(s*4.859,25.172,-.862),.813,1.136)
        brass(b,s*3.687,22.896,-3.633,.491,.248)
    bevel(b,'cream',0,20.041,-3.639,4.227,2.639,.687,.173)
    for n in range(-1,2):
        bevel(b,U,1.726*n,21.443,-3.673,.843,.976,.614,.136)
    bevel(b,A,0,19.254,-3.999,1.396,1.613,.377,.119)
    belt(p,f,D,'gear',.41,1.579,angle=-6)
    pouch(p.skirt,4.418,13.673,-3.017,3.354,3.487,2.388,roll=-13)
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
