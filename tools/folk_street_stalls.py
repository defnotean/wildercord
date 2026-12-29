"""Bakery, draper, scholar and coin desk. The ledgers, tools and baskets
are in hand space, apart from the two-handed loads under body.
"""
from math import sin,cos,pi
from carving import ring as R,bevel,bands,strip
from folk_window_cut import A,F,G,D,L,U,B,S,panel,PALM as Y
from folk_window_seams import skirt,belt,goldleaf,pouch,border,wheat
from folk_window_caps import brass,leaf,star,cap
from folk_street_guild import quill,shawl,badge
from folk_portraits import BAKER,TAILOR,SCHOLAR,BANKER


def basket(p,f,bread):
    # The origin is the centre between the palms in the carrying pose.
    y=17.282 if bread else 17.731
    z=-6.933 if bread else -6.773
    r=5.667 if bread else 5.412
    name='loaves' if bread else 'apples'
    b=p.body.joint(name,0,y,z)
    for n in range(4):
        w=r-.883+.333*n
        d=2.871+.217*n
        bands(b,'saddle' if n%2 else 'lock',
              R(y-2.763+n*1.044,w*2,2*d,.418*d,0,z),
              R(y-1.737+n*1.044,w*2+.718,2*d+.51,.487*d,0,z))
        for k in range(8):
            u=(k-3.5+.18*(n%2))*w*.232
            e=z-d-.261+.071*u*u
            b.box('saddle' if (n+k)%2 else 'lock',u,y-2.257+n*1.044,e,
                  w*.238,.873,.717,ry=-u*6)
    bevel(b,'saddle',0,y+1.468,z,2*r+.942,.734,7.729,.214)
    bevel(b,'straw',0,y+1.922,z,2*r+1.176,.461,7.821,.204)
    for s in S:
        bevel(b,'marigold',s*r*.713,y+1.497,z-3.646,.782,1.748,1.019,.133,rz=-s*14)
    p.motion.append((name,(.97,1.186,1.039),.14 if bread else .21))
    if bread:
        # Three scored loaves and a round boule nestled in front.
        for k in range(3):
            x=1.691-2.737*k
            h=y+(8.537,8.137,6.228)[k]
            u=z+1.664-.653*k
            pivot=(x,y+1.147,u)
            lean=(12,25,31)[k]
            bands(b,'crust',
                  R(y+.634,2.324,2.692,.566,x,u),
                  R(h-2.761,2.776,2.964,.718,x,u),
                  R(h-.673,2.379,2.537,.592,x,u),
                  R(h+.217,1.417,1.637,.368,x,u),
                  rz=lean,pivot=pivot)
            for n in range(3):
                yy=h-4.571+n*1.727
                if yy<y+1.537:continue
                a=lean*pi/180
                cx=x-(yy-y-1.147)*sin(a)
                cy=pivot[1]+(yy-pivot[1])*cos(a)
                bevel(b,'crumb',cx+.13,cy,u-1.287,
                      1.839,.572,.481,.177,rz=lean+18)
        u=z-1.541
        bands(b,'crust',R(y+1.29,5.597,3.927,.837,2.116,u),
              R(y+2.731,6.472,4.452,1.138,2.116,u),
              R(y+4.038,5.172,3.818,1.103,2.116,u),
              R(y+4.617,3.811,2.869,.993,2.116,u),
              R(y+4.746,2.536,1.633,.547,2.116,u))
        for k in (-1,0,1):
            peak=y+4.816-.317*k*k
            dx=2.213+1.527*k
            strip(b,'crumb',(dx-.842,peak-.363,u+1.583),(dx,peak,u-.093),.583,.387)
            strip(b,'crumb',(dx,peak,u-.093),(dx+.761,peak-.811,u-1.866+.21*k*k),.614,.393)
            strip(b,'crumb',(dx+.741,peak-.784,u-1.853+.21*k*k),
                  (dx+1.029,peak-1.397,u-2.23+.335*k*k),.459,.347,end=(.147,.167))
    else:
        for n in range(9):
            x=(n%3-1)*3.371+.291*(n//3)
            h=y+2.19+.831*(n//3)+.384*sin(5*n)
            u=z-2.669+2.391*(n//3)
            apple=('ruby','indianred','berryred','pepper','ruby','shamrock')[n%6]
            bands(b,apple,R(h-1.031,1.683,1.81,.318,x,u),
                  R(h,2.696,2.639,.563,x,u),R(h+.839,2.353,2.31,.397,x,u),
                  R(h+1.148,1.544,1.497,.243,x,u))
            b.box(D,x+.083,h+1.338,u,.227,.769,.216,rz=17+n)
            if n%2:leaf(b,x,h+1.47,u,.714,1.487,49+9*n)
        panel(b,U,(-2.811,y-2.198,z-4.438,4.422),(-2.508,y+2.13,z-3.814,4.5),d=.534,fall=.167)
        for k in range(3):
            strip(b,'berryred',(-4.721+1.631*k,y-2.466,z-4.733),
                  (-4.342+1.681*k,y+2.111,z-4.089),.321,.214)
            b.box('berryred',-2.834,y-1.658+1.581*k,z-4.714+.231*k,4.181,.287,.312,
                  rz=8,rx=-4)


def baker(p,f):
    belt(p,f,D,B)
    a=p.head
    # Linen gathered into a low side knot. The bridge of the cap arches
    # over the fringe and the pleats turn under at the nape.
    bands(a,'pique',
          R(29.737,8.394,7.716,1.643,1.584,1.586,-.14),
          R(31.502,10.861,8.971,2.141,1.206,.936,-.224),
          R(33.397,9.843,8.596,2.176,.813,.617,-.161),
          R(34.699,6.751,6.931,1.649,.647,.254,-.114),
          R(35.121,4.468,4.593,1.106,.758,-.131,-.105))
    for n in range(9):
        t=-.937+n*pi/5.4
        c,s=cos(t),sin(t)
        dx=1.434+4.617*c
        dz=.489+3.711*s
        y=31.739-1.029*c-.424*s
        bands(a,'pique' if n%3 else 'cream',
              R(y-1.783,2.431,2.919,.656,dx-.653*c,dz-.33*s),
              R(y-.229,3.183,3.481,.821,dx,dz),
              R(y+1.417,2.841,2.984,.693,dx-.854*c,dz-1.119*s),
              R(y+2.596,1.984,2.013,.413,dx-2.177*c,dz-1.799*s))
    strip(a,'pique',(5.871,29.547,-.661),(4.631,32.119,-2.476),1.376,2.373)
    strip(a,'pique',(4.641,32.017,-2.471),(1.649,34.363,-2.786),1.694,2.286)
    strip(a,'pique',(1.693,34.303,-2.762),(-1.964,34.697,-2.177),1.316,2.414)
    a=p.head.joint('cap_knot',5.197,29.812,2.891)
    bevel(a,F,5.386,29.447,2.794,1.741,1.873,1.856,.218,rz=34)
    for s in S:
        strip(a,F,(5.517,29.334,2.743),(7.477+s*.979,26.573+s*1.092,2.976),1.687,1.392)
    p.motion.append(('cap_knot',(5.46,3.619,5.731),.26))
    for s in S:
        strip(p.body,F,(s*3.886,24.916,-2.417),(s*3.773,17.013,-3.617),1.441,1.231)
        strip(p.body,F,(s*3.844,24.903,-2.648),(s*4.023,24.719,2.551),1.471,1.277)
        bevel(p.body,G,s*3.798,21.271,-3.867,.729,.739,.556,.144,rz=11*s)
    bevel(p.body,F,0,19.978,-3.478,7.178,3.477,1.416,.186)
    hem=3.631 if f.girl else 7.911
    skirt(p,f,'saddle',hem,18.191 if f.girl else 14.347,10.644,folds=11)
    a=p.skirt
    panel(a,F,(-1.819,hem-.164,-5.527,7.065),(-.946,15.929,-3.434,5.341),d=.923)
    panel(a,A,(0,hem+2.011,-6.069,11.737),(0,16.718,-3.744,8.46),d=1.089,fall=-.082)
    panel(a,A,(0,hem+2.497,-6.718,6.371),(0,hem+7.774,-5.663,4.341),d=.279,face=wheat(p))
    a.box('wash',0,hem+2.341,-6.681,11.584,.268,.339,rz=-4)
    pouch(p.pack,6.613,10.021,-2.339,4.203,4.729,3.929,flap=False,roll=16,strap='wash')
    for s in (-1,0,1):
        x=6.238+s*.683
        strip(p.pack,'canary',(x,11.416,-2.397),(x+s*.886,15.347,-2.638),.253,.289)
        for k in range(3):
            bevel(p.pack,'marigold',x+s*.711,14.07+k*.708,-2.558,
                  .717,1.072,.791,.227,rz=24*s+18*(-1)**k)
    basket(p,f,True)


def tailor(p,f):
    belt(p,f,D,B,.147,1.668)
    a=p.body
    # Folded white shirt within the lapels, narrow stock at the throat.
    panel(a,'pique',(0,20.111,-2.598,.741),(0,24.289,-2.068,3.533),d=.913)
    bevel(a,'pique',0,24.478,-.111,3.746,1.481,3.372,.216)
    bevel(a,'wash',0,23.697,-2.267,1.573,.643,1.083,.223)
    for s in S:
        strip(a,F,(s*.287,20.071,-2.692),(s*2.879,24.491,-1.963),1.291,.996)
        strip(a,'pique',(s*.134,23.671,-2.473),(s*1.783,24.998,-1.452),.776,.817)
        panel(a,'pique',(s*.447,21.873,-2.963,.978),(s*.226,23.386,-2.668,.436),d=.312,fall=s*.14)
        for n in range(2):
            bevel(a,G,s*1.145,20.183+n*1.137,-2.801,.376,.364,.278,.169,rz=s*16)
        bevel(a,G,s*.896,18.732,-2.526,.489,.573,.347,.159)
    line=goldleaf(p)
    for s in S:
        q=p.skirt
        low=12.337 if s==1 else 5.576
        panel(q,A,(s*5.747,low,-1.389,3.972),(s*2.099,17.213,-.881,2.661),
              d=4.641,fall=-.321*s)
        panel(q,F,(s*5.747,low+.176,-3.721,3.994),(s*2.051,17.362,-2.501,2.791),
              d=.54,fall=-.311*s,face=None if s==1 else line)
        panel(q,A,(s*5.693,low+.647,-4.088,3.787),(s*2.313,17.446,-2.819,2.327),
              d=.286,fall=-.317*s,face=None if s==1 else line)
        panel(p.cape,A,(s*5.732,8.889,3.534,4.727),(s*2.013,23.781,1.633,3.341),
              d=2.573,fall=.382*s)
        a=p.trim
        x=s*2.641
        top=(s*2.317,24.661,-1.296)
        strip(a,G,(s*2.273,21.983,-2.933),top,.827,.386)
        strip(a,G,(x,12.591,-3.291),(s*2.263,22.089,-2.967),.891,.364)
        for n in range(14):
            a.box('marigold',x-s*n*.025,12.906+n*.626,-3.501+n*.021,
                  .719 if n%2==0 else .443,.127,.213)
    b=p.pack
    bevel(b,'indigo',-6.477,7.127,.711,5.223,8.38,5.06,.263,rz=-12)
    for y in (3.196,11.107):bevel(b,G,-6.523-.186*(y-7),y,.698,5.449,.617,5.291,.253,rz=-12)
    for k in range(3):
        x=-6.327-.891*k
        z=1.116-1.292*(k%2)
        h=15.483+.961*(k%2)
        bevel(b,(A,'indigo','plum')[k],x,h-1.741,z,1.743,9.557,1.761,.219,rz=-6-5*k)
        bevel(b,'flax',x-.314-.291*k,h+2.941,z,1.797,.581,1.821,.218,rz=-6-5*k)
        bevel(b,D,x-.374-.302*k,h+3.216,z,.816,.184,.866,.197,rz=-6-5*k)
    x=f.shoulder
    # Pin cushion attached to the working wrist above the thumb.
    b=p.fore[1]
    bevel(b,'berryred',x+1.059,15.967,-1.129,2.186,1.818,2.655,.242,rz=8)
    bevel(b,'plum',x+1.417,15.997,-1.819,1.766,1.762,2.193,.246,rz=11)
    for n in range(4):
        y=15.243+.471*n
        dx=1.517+.361*(-1)**n
        strip(b,'silver',(x+dx,y,-2.413),(x+dx+.271,y+.253*n-.31,-3.607),.157,.144)
        bevel(b,('ruby',G,'cream','heather')[n],x+dx+.271,y+.253*n-.31,-3.741,.386,.428,.419,.241)
    b=p.grip[-1]
    bevel(b,'links',-x,Y+2.419,-1.113,.893,.937,.713,.221)
    for s in S:
        blade=b.joint('snip'+str(1+s),-x,Y+2.437,-1.099)
        blade.hoop(G,-x+s*.594,Y+.141,-1.127,.584,.311,.447,8)
        strip(blade,D,(-x+s*.551,Y+.764,-1.116),(-x,Y+2.472,-1.127),.447,.479)
        strip(blade,'shears',(-x,Y+2.328,-1.052),(-x-s*1.164,Y+5.61,-1.071),1.181,.688)
        strip(blade,'shears',(-x-s*1.166,Y+5.481,-1.096),(-x-s*1.382,Y+8.742,-1.311),
              1.134,.689,end=(.133,.183))
        strip(blade,'pique',(-x-s*.689,Y+5.463,-1.429),(-x-s*1.381,Y+8.643,-1.386),
              .247,.146,end=(.063,.071))
    b.box(G,-x,Y+2.435,-1.536,.541,.527,.342,rz=16)


def scholar(p,f):
    low=1.996 if f.girl else 3.086
    belt(p,f,D,L)
    skirt(p,f,U,low,14.134,8.854,folds=10)
    a=p.skirt
    for s in S:
        panel(a,A,(s*5.883,low+1.124,-1.916,5.354),(s*1.813,16.441,-1.143,2.617),
              d=5.966,fall=-s*.29)
        x=s*3.698
        panel(a,G,(x,low+.891,-4.833,3.917),(s*1.833,16.129,-2.693,2.186),d=.637,fall=s*.318)
        panel(a,A,(x,low+1.447,-5.281,3.491),(s*1.777,16.121,-2.948,1.871),d=.431,fall=s*.306)
        star(a,x,low+3.111,-5.467,.783,27)
    b=p.cape
    panel(b,F,(0,4.481,5.341,20.24),(0,24.316,1.781,7.046),d=2.971)
    for s in S:
        panel(b,A,(s*8.861,6.17,1.813,7.15),(s*3.376,24.087,.437,3.797),d=6.11,fall=-s*.239)
        panel(b,G,(s*9.413,7.387,-1.382,.501),(s*3.441,23.868,-1.572,.389),d=.481)
        strip(b,G,(s*5.174,6.909,-1.453),(s*11.917,5.132,-1.401),.388,.491)
    shawl(p,f,A,G)
    p.body.box(U,0,23.883,-2.389,4.917,1.529,1.582,rz=9)
    brass(p.body,-.319,21.299,-4.678,.676,.324)
    a=p.head
    cap(a,A,31.316,9.328,8.586,2.482,-12,.411)
    bevel(a,F,.441,33.299,.686,13.773,.768,11.571,.073,rz=-17,ry=-8,rx=9)
    bevel(a,A,.432,33.621,.707,13.76,.756,11.636,.069,rz=-17,ry=-8,rx=9)
    star(a,.818,32.313,-4.212,.659,-23)
    a=a.joint('tassel',6.388,31.925,-2.721)
    bevel(a,G,6.387,29.157,-2.751,.209,5.632,.294,.224)
    bevel(a,'marigold',6.412,26.517,-2.744,.889,1.088,.932,.193,rz=9)
    for n in range(5):
        bevel(a,G if n%2 else 'marigold',6.381+(n-2)*.233,24.526,-2.768+.17*(n%2),
              .388,3.21,1.389,.197,rz=(n-2)*7)
    p.motion.append(('tassel',(5.212,4.133,8.847),.14))
    b=p.skirt.joint('armillary',3.683,14.443,-3.991)
    b.hoop(G,3.683,13.661,-4.068,.627,.214,.362,8)
    strip(b,L,(3.677,13.146,-4.112),(3.616,11.81,-4.523),.276,.278)
    b.hoop(G,3.631,9.919,-4.757,2.121,.377,.547,n=13)
    b.box('marigold',3.631,9.921,-4.829,5.116,.367,.737,rz=-13)
    b.box(G,3.633,9.913,-4.712,.348,5.263,.661,rz=-9)
    bevel(b,'marigold',3.628,9.923,-4.757,1.178,1.121,1.188,.263,rz=19)
    b.translate(0,0,-1.734)
    p.motion.append(('armillary',(3.13,8.443,3.996),.32))
    pouch(p.pack,-5.161,12.991,-2.644,3.73,4.278,2.529,roll=-11)
    strip(p.pack,D,(-2.474,16.088,-2.221),(-5.141,13.217,-2.419),.778,.568)
    b=p.grip[1]
    x=f.shoulder
    for k,ink in enumerate((A,'indigo','berryred')):
        h=Y+1.337+k*1.794
        u=x+.376*(k%2)
        v=7-k*5
        bevel(b,U,u,h,-.564,7.416,1.451,4.472,.111,ry=v)
        for s in S:
            bevel(b,ink,u,h+s*.752,-.584,7.622,.241,4.743,.136,ry=v)
            bevel(b,G,u+s*2.192,h,-2.924-s*.172*(k-1),.347,1.786,.441,.143,ry=v)
        bevel(b,ink,u,h,-2.874,7.611,1.731,.54,.147,ry=v)
        b.box(G,u,h,-3.221,.682,.741,.236,rz=45)
    quill(p.grip[-1],-x,Y,-1.153,'cream')


def banker(p,f):
    belt(p,f,D,B,0,1.671)
    skirt(p,f,'gear',5.883,14.124,9.174,folds=9)
    line=goldleaf(p)
    gold=border(p)
    a=p.cape
    panel(a,A,(0,3.829,5.333,18.721),(0,23.147,2.396,8.751),d=3.321)
    for s in S:
        x=s*7.881
        panel(a,A,(x,5.314,1.517,7.413),(s*3.711,23.991,1.031,3.571),d=6.591,fall=-s*.297)
        panel(a,A,(x,5.614,-1.911,7.191),(s*5.911,11.61,-1.297,5.256),d=.507,face=line,fall=-s*.29)
        panel(p.skirt,A,(s*4.191,5.617,-4.968,5.483),(s*2.169,15.913,-2.533,3.571),
              d=1.127,fall=s*.146,face=line)
        strip(p.skirt,G,(s*1.326,5.162,-5.526),(s*.36,15.93,-3.161),.386,.283)
        strip(p.body,G,(s*.242,16.151,-2.754),(s*3.279,23.959,-2.347),.317,.339)
        b=p.arms[s]
        bevel(b,A,s*f.shoulder,21.517,.088,4.693,4.679,4.981,.238,rz=s*7,north=line)
        bevel(b,A,s*f.shoulder,20.179,.021,4.883,1.836,5.163,.215,rz=s*7,north=gold)
        pouch(p.pack,s*5.133,12.927,-3.231,3.814,4.061,2.899,roll=11*s)
        strip(p.pack,D,(s*3.013,15.83,-2.532),(s*5.143,13.842,-3.157),.727,.781)
        brass(p.pack,s*4.977,13.348,-5.623,.551)
    for n in range(6):
        bevel(p.body,U,(n-2.5)*.836,23.731,-2.396,.936,2.567,1.349,.219,rz=19-9*n)
    a=p.head
    cap(a,'verdigris',31.061,10.27,9.559,3.063,-7,.617)
    bevel(a,G,.414,31.373,.117,10.93,.863,10.397,.227,rz=-7)
    bevel(a,A,.386,33.136,.044,12.417,2.479,10.668,.212,rz=-11)
    brass(a,2.892,31.498,-5.321,1.023,.374)
    feather=a.joint('goose',2.916,32.228,-4.412)
    path=[(2.739,32.417,-4.303),(4.336,34.227,-4.218),(6.496,35.038,-3.896),
          (8.871,34.556,-3.817),(10.512,32.918,-3.613),(11.456,30.391,-3.379),
          (11.849,27.627,-3.041)]
    for i,(q,r) in enumerate(zip(path,path[1:])):
        strip(feather,'asea',q,r,2.416,1.341,end=(2.098 if i!=5 else .443,1.037),lap=.41)
        leaf(feather,q[0],q[1],q[2]+.371,1.441,1.541+1.387*sin(i*.52),-56-18*i,'asea','sea')
        feather.beam('wash',(q[0],q[1],q[2]-.596),(r[0],r[1],r[2]-.591),.137,.144)
    p.motion.append(('goose',(3.811,4.699,6.744),.22))
    x=f.shoulder
    a=p.grip[1]
    bevel(a,U,x,Y+1.499,-.717,5.394,6.197,1.639,.122,rz=17)
    for s in S:bevel(a,D,x,Y+1.482,-.814+s*.921,5.687,6.336,.439,.165,rz=17)
    a.box(G,x,Y+1.481,-2.026,3.571,3.647,.284,rz=17)
    a.box(D,x,Y+1.497,-2.193,3.182,3.191,.157,rz=17,north=badge(p))
    a=p.grip[-1].joint('shilling',-x,Y+2.247,-1.183)
    a.hoop(G,-x,Y+2.242,-1.139,1.601,.369,.661,11)
    bevel(a,'marigold',-x,Y+2.239,-1.113,2.939,2.838,.491,.228,rz=11)
    for n in range(3):a.box(G,-x+(n-1)*.55,Y+2.163,-1.543,.239,1.541,.281)
    a.box(G,-x,Y+2.707,-1.531,1.594,.283,.287)


def stalls(p,f):
    {BAKER:baker,TAILOR:tailor,SCHOLAR:scholar,BANKER:banker}[f.job](p,f)
