"""The nine workers behind the shop sills. Handheld goods are dynamic."""
from math import sin,cos,pi
from carving import ring as R,bands,strip,bevel
from folk_window_cut import A,F,G,U,S,L,D,B,panel
from folk_window_seams import wheat,silk,sprig,border,belt,skirt,pouch,toolbag
from folk_window_caps import leaf,brass


def oven(p,f):
    # Welo carries the rolling cloth and the extra pin in a side sheath.
    a=p.body
    for s in S:
        strip(a,'berryred',(s*4.437,19.908,-4.981),(s*5.672,24.967,-3.899),1.43,1.219)
        strip(a,A,(s*5.673,24.931,-3.931),(s*5.478,24.991,3.877),1.538,1.347)
        strip(a,'berryred',(s*5.467,24.923,3.777),(s*4.386,16.541,4.771),1.313,.969)
        bevel(p.trim,B,s*4.261,20.247,-5.243,1.231,1.412,.366,.167)
        bevel(p.trim,G,s*4.276,20.419,-5.443,.771,.691,.334,.171,rz=14*s)
    # The bib passes over the front of the shirt. The narrowest part
    # of the apron is just below the side ties, above the knees.
    bands(a,A,R(13.549,16.339,9.799,2.218,0,-.079),
          R(15.151,15.899,9.766,2.167,0,-.094),
          R(17.061,16.437,9.941,2.481,0,-.209),
          R(18.699,14.819,9.88,2.309,0,-.219),
          R(20.231,10.568,9.837,1.374,0,-.117))
    bevel(a,'berryred',0,20.173,-4.668,10.572,.41,1.058,.188)
    b=p.skirt
    low=6.171 if not f.girl else 5.341
    # Give both knees clearance during the rolling stroke. The outer
    # panels turn back toward the side seam, leaving a stepped hem.
    # Only the inner panel covers the gap between the knees. The
    # lighter returns hang on either side and kick out as he plants.
    panel(b,A,(0,low,-6.797,10.418),(0,15.871,-4.978,12.898),d=.774)
    for s in S:
        panel(b,A,(s*6.303,low+1.611,-5.205,2.973),
              (s*6.363,15.577,-4.249,2.064),d=2.331,fall=.477*s)
        panel(b,'berryred',(s*5.843,low+.967,-6.391,1.883),
              (s*5.574,15.776,-5.031,1.081),d=.672,fall=.557*s)
        panel(b,'berryred',(s*4.871,low+.009,-7.137,.718),
              (s*5.323,15.021,-5.433,.597),d=.356,fall=.059*s)
        for k in range(2):
            h=low+.463+.237*(k%2)
            b.box(G,s*(4.595-k*1.218),h,-7.174,1.074,.522,.237,rx=-11)
            if k%2==0:b.box(G,s*(4.755-k*1.244),h+.37,-7.124,.411,.669,.273,rx=-11)
    mark=wheat(p)
    panel(b,A,(0,low+.186,-7.232,5.261),(0,low+5.537,-6.283,4.904),d=.179,face=mark)
    belt(p,f,D,B,-.911,1.294,plain=True)
    b=p.pack
    # Soft folds and two dyed lines woven across a tucked towel.
    for i in range(3):
        x=7.183+i*1.176
        z=-4.739+.859*i
        panel(b,F,(x+1.294,6.971+.31*i,z-.226,1.549),(x-.413,14.962,z,.977),d=1.083,fall=-.117)
        for y in (7.928,8.539):
            b.box(A,x+1.124,y+.259*i,z-.776,1.691,.314,.337,rz=7,ry=-27)
    strip(b,D,(7.389,14.179,.273),(9.142,11.924,.391),.906,1.056)
    bevel(b,'wood',9.251,10.447,.161,2.147,6.197,2.237,.247,rz=19)
    bevel(b,'lock',9.35,10.717,.112,2.422,1.273,2.379,.196,rz=19)
    bevel(b,D,7.996,14.242,.108,1.194,2.183,1.41,.211,rz=19)


def seamstress(p,f):
    a=p.body
    for s in S:
        strip(a,'berryred',(s*1.437,17.384,-2.027),(s*3.409,23.536,-1.523),.779,.378)
        strip(a,F,(s*1.688,17.463,-2.071),(s*3.222,23.646,-1.866),.226,.272)
        strip(a,A,(s*2.541,24.682,-1.711),(s*3.174,24.087,1.62),1.368,1.041)
    if f.girl:
        skirt(p,f,A,1.456,19.713,10.49,top=5.631,depth=4.419,folds=10,edge=G)
        b=p.skirt
        panel(b,U,(-1.297,1.599,-5.633,7.367),(-.483,16.787,-2.344,1.343),d=.549)
        panel(b,U,(-1.309,2.251,-6.124,6.824),(-1.091,7.042,-5.122,4.793),d=.189,face=silk(p))
        for s in S:
            x=-1.299+s*4.61
            panel(b,A,(x,2.156,-5.684,2.487),(-.451+s*1.077,16.881,-2.384,1.092),
                  d=.683,fall=.119*s)
            for n in range(3):
                b.box(G,x+.247*s+n*.688,2.532+n*.141,-6.071,.549,.218,.201,rz=3.1*s)
            b.box(G,x+.219*s,2.889,-6.077,.226,.823,.181)
    else:
        skirt(p,f,A,9.734,10.217,6.367,folds=6,edge=G)
        panel(p.skirt,U,(-.666,9.331,-3.674,5.693),(.084,16.44,-2.498,3.518),d=.383,face=silk(p))
    belt(p,f,D,B,.03,1.444)
    strip(p.trim,L,(1.569,16.981,-2.529),(1.982,15.311,-3.654),.311,.282)
    # Gold scissors through a belt loop. Two hollow finger holes and a
    # single brass pivot, with the honed edges of both blades visible.
    a=p.trim
    a.hoop(G,1.092,14.866,-3.607,.771,.286,.412,n=9)
    a.hoop(G,2.637,15.429,-3.597,.756,.287,.417,n=9)
    a.beam(G,(1.468,14.287,-3.611),(2.66,13.626,-3.952),.351,.33)
    a.beam(G,(2.48,14.874,-3.647),(2.519,13.448,-3.929),.289,.341)
    strip(a,'goldfoil',(2.594,13.736,-3.891),(4.537,10.604,-4.291),.623,.279,end=(.171,.229))
    strip(a,'marigold',(2.372,13.692,-3.793),(4.051,10.657,-4.363),.492,.259,end=(.172,.212))
    bevel(a,'flax',2.563,13.791,-4.132,.534,.531,.233,.237)
    strip(a,'saddle',(-1.954,16.672,-2.096),(-4.727,13.197,-3.07),.344,.287)
    # Spool cushion and glass-headed pins at three angles.
    x=-4.672 if f.girl else -3.922
    y=12.26
    bevel(a,'berryred',x,y,-2.951,3.391,2.944,2.781,.249,rz=-13)
    for i in range(4):
        bevel(a,'ruby',x-1.09+.749*i,y+.137*i,-3.741,.837,2.111,1.468,.182,rz=-13)
        top=x-1.881+1.21*i
        h=y+2.733+.512*((i+1)%3)
        a.beam('silver',(x-.842+i*.517,y+.842,-3.589),(top,h,-3.583),.116)
        bevel(a,('goldfoil','glass','flax','ruby')[i],top,h,-3.599,.459,.477,.459,.276,rz=-14)


def chemist(p,f):
    # Rita's leaf-green cape has an open front. The dying folds stop
    # above the skirt, with the embroidered apron visible between them.
    skirt(p,f,A,1.639,16.388,9.647,folds=10)
    b=p.skirt
    panel(b,U,(-.119,4.319,-5.042,8.931),(-.063,16.327,-2.497,4.489),d=.524)
    panel(b,U,(-.122,5.048,-5.284,6.421),(-.095,11.329,-4.002,5.341),d=.313,face=sprig(p))
    for s in S:
        panel(b,'bay',(s*5.642,3.43,-3.873,2.117),(s*2.768,15.831,-2.349,1.085),
              d=.793,fall=s*.213)
        strip(b,'seaweed',(s*4.588,4.323,-5.319),(s*2.379,15.991,-2.71),.151,.189)
    a=p.cape
    panel(a,A,(0,4.716,5.112,19.062),(0,24.136,2.062,9.411),d=2.141)
    for s in S:
        panel(a,A,(s*8.689,5.421,2.572,3.879),(s*4.52,24.263,.328,2.621),
              d=5.52,fall=-s*.341)
        strip(a,'bay',(s*9.527,5.447,.327),(s*4.768,24.53,-.768),1.473,2.621)
        strip(a,'seaweed',(s*10.244,5.379,.146),(s*5.21,24.137,-1.214),.306,.522)
    a=p.body
    bevel(a,A,0,24.413,.221,9.937,2.052,5.634,.227)
    for s in S:
        strip(a,A,(s*.201,22.368,-2.771),(s*4.544,24.721,-1.049),2.647,2.277)
        strip(a,'seaweed',(s*.136,22.911,-3.874),(s*4.961,25.292,-1.161),.437,.618)
    brass(a,.143,22.641,-3.809,.547)
    belt(p,f,D,'lock')
    b=p.pack
    strip(b,D,(2.216,15.761,-2.693),(5.764,11.622,-3.131),.568,.531)
    pouch(b,5.386,10.891,-2.631,5.881,3.331,2.539,flap=False,roll=11)
    for n,ink in enumerate(('ruby','marigold','gem')):
        x=3.734+1.639*n
        y=13.19+.339*n
        z=-2.973
        bevel(b,ink,x,y,z,1.311,1.467,1.384,.251,rz=9)
        bevel(b,'flax',x-.144,y+.911,z,.829,.683,.804,.238,rz=9)
        bevel(b,L,x-.217,y+1.427,z,.796,.52,.822,.234,rz=9)
        b.box('white',x+.327,y+.16,z-.661,.181,.496,.129,rz=9)
    for j in range(3):
        leaf(b,7.191,12.988,.197,.994,3.918,-21-j*17)


def locksmith(p,f):
    # The two long wine-red fronts overlap, then swing free below the
    # buckle. A black doublet shows between the points at the knee.
    a=p.body
    for s in S:
        x=s*5.145
        strip(a,D,(x,16.931,-4.832),(s*6.441,25.021,-4.024),1.722,1.116)
        strip(a,A,(x,16.939,-5.343),(s*6.436,25.069,-4.417),1.133,.614)
        strip(a,D,(s*6.469,25.031,-4.024),(s*6.439,24.942,3.86),1.729,1.366)
        strip(a,D,(s*6.422,24.937,3.843),(s*4.677,15.541,4.622),1.687,.987)
        a.box(G,s*5.531,19.75,-5.533,1.184,1.266,.484,rz=-s*9)
        a.box(D,s*5.548,19.758,-5.814,.637,.713,.213,rz=-s*9)
        for n in range(2):
            a.box(L,s*2.429,18.13+n*2.034,-4.933,1.617,.588,.497)
            a.box(G,s*2.179,18.167+n*2.016,-5.223,.589,.661,.283)
    a=p.skirt
    for s in S:
        panel(a,B,(s*4.116,6.346,-3.833,8.529),(s*3.607,15.491,-2.783,7.073),
              d=3.269,fall=s*.161)
        panel(a,A,(s*6.258,7.713,-5.987,6.532),(s*4.239,15.773,-4.644,5.742),
              d=1.019,fall=s*.174)
        strip(a,'wine',(s*3.304,7.251,-6.447),(s*1.592,15.121,-5.282),.372,.411)
        strip(a,'marigold',(s*3.659,7.557,-6.571),(s*2.112,15.224,-5.379),.187,.197)
        for k in range(3):
            b=3.826-.432*k
            a.box('polish',s*b,8.654+2.109*k,-6.59+.331*k,1.066,.181,.229,rz=12*s)
            a.box('polish',s*b,8.629+2.084*k,-6.617+.338*k,.177,.733,.221,rz=12*s,rx=-8)
    belt(p,f,B,D,0,2.618)
    for side in S:
        a=p.trim
        for n in range(3):
            bevel(a,'stout',side*(2.029+n*1.136),15.317,-5.183,.216,.236,.215,.273)
        a.box(D,side*5.697,15.34,-5.204,.971,2.947,.601)
        a.box(L,side*5.711,15.178,-5.577,.594,2.713,.231)
    toolbag(p,f,7.197,11.194,-5.446,6.167,4.733,2.923,roll=9)


def carver(p,f):
    a=p.body
    for s in S:
        strip(a,A,(s*1.226,16.264,-2.689),(s*2.933,24.367,-2.158),2.173,.863)
        strip(a,B,(s*2.297,17.236,-3.221),(s*3.801,23.941,-2.638),.31,.303)
        strip(a,F,(s*2.113,17.29,-3.257),(s*3.472,23.928,-2.644),.143,.231)
        panel(p.skirt,A,(s*4.053,8.711,1.49,2.147),(s*2.563,16.399,1.751,2.113),d=2.991,fall=.311*s)
    belt(p,f,B,D,-.062,1.837,plain=True)
    # Hinge exactly at the edge of the work surface. During a sitting the
    # lap panel rises with the knees and the lower lip turns down again.
    b=a.joint('shavings',0,16.691,-2.818)
    front=b.joint('turn_under',0,11.055,-2.818)
    panel(b,'lock',(0,11.041,-2.819,10.526),(0,16.693,-2.819,7.428),d=.647)
    panel(front,L,(.216,8.324,-2.909,4.479),(0,11.198,-2.819,10.526),d=.619,fall=.173)
    panel(front,'lock',(.223,8.791,-3.242,2.867),(.031,11.177,-3.134,5.971),d=.237,fall=.117)
    for s in S:
        strip(b,L,(s*4.836,11.062,-3.142),(s*3.161,16.573,-3.112),.854,.437)
        strip(front,'canary',(s*1.948,8.648+s*.287,-3.298),(s*4.822,11.061,-3.226),.434,.289)
        for k in range(2):
            front.box('marigold',s*(2.52+k),9.673+k*.891,-3.158,.418,.312,.312,rz=s*19)
    for i,(x,y,d) in enumerate(((-1.214,13.071,.248),(.593,13.571,.384),
                                (-.366,12.44,.319),(1.867,12.167,.251),(.964,11.243,.437),
                                (-1.917,11.663,.33),(-.747,11.472,.269))):
        b.hoop('canary' if i%2 else U,x,y,-3.424,d,.183,.593,n=5,start=43,stop=297)
    for n in range(4):
        strip(front,'flax' if n%2 else 'canary',(n-1.633,11.379,-3.571),
              (n-1.299,10.641-.163*(n%2),-3.279),.299,.317)


def painter(p,f):
    # Closed blue mantle, a gold-edged overlap, quiver of rolled charts
    # and compass with four points set into the brass suspension ring.
    skirt(p,f,A,2.496,14.494,8.533,folds=8)
    a=p.skirt
    panel(a,B,(0,2.411,-4.547,3.613),(0,15.391,-2.483,1.017),d=.796)
    for s in S:
        panel(a,A,(s*4.213,2.863,-4.571,5.787),(s*1.642,17.179,-2.761,3.348),d=.56,fall=.087*s)
        strip(a,G,(s*1.407,2.689,-4.846),(s*.157,17.747,-3.184),.523,.296)
        a.box(G,s*3.773,3.224,-4.936,5.639,.579,.272,rz=s*4)
        a.box('goldfoil',s*2.338,4.772,-4.799,.312,.593,.256,rz=7)
    b=p.cape
    panel(b,A,(0,17.549,3.961,13.667),(0,24.739,1.537,7.422),d=1.572)
    for s in S:
        strip(b,A,(s*6.207,17.834,1.542),(s*3.887,23.736,1.041),2.879,4.086)
        strip(b,G,(s*6.671,18.083,.112),(s*5.94,17.549,3.407),.241,.241)
    a=p.body
    bevel(a,A,0,24.084,.287,9.191,2.482,6.672,.205)
    strip(a,'lap',(-1.323,21.846,-3.416),(3.966,24.458,-2.311),1.119,.819)
    strip(a,A,(-1.187,21.56,-3.671),(3.763,24.194,-2.697),.841,.616)
    strip(a,L,(5.493,11.378,.086),(-3.128,24.823,2.061),1.182,.969)
    belt(p,f,D,L)
    b=p.pack
    x,y,z=6.791,13.462,1.451
    pouch(b,x,y,z,4.877,7.292,4.617,roll=14)
    for i in range(3):
        q=x+(1-i)*1.344+.812
        h=y+5.843+.876*(i%2)
        t=z+(1-i)*.739
        angle=-21+i*6
        bevel(b,'flax',q,h,t,1.358,5.726,1.387,.229,rz=angle)
        bevel(b,U,q+.723,h+2.654,t,1.414,.397,1.428,.237,rz=angle)
        bevel(b,L,q+.824,h+2.847,t,.884,.218,.869,.217,rz=angle)
        bevel(b,'wash',q+.839,h+2.954,t,.537,.061,.527,.224,rz=angle)
    brass(b,4.876,14.347,-1.199,.449)
    a=b.joint('lodestone',4.873,14.631,-1.334)
    a.hoop(G,4.824,13.644,-1.724,.623,.287,.337,n=8)
    a.hoop(G,4.814,11.447,-1.911,1.744,.437,.782,n=12)
    bevel(a,'seaglass',4.764,11.437,-1.863,3.237,3.212,.339,.234,rz=22)
    for i in range(4):
        a.box('flax' if i%2 else G,4.81,11.417,-2.129,.267,3.031,.211,rz=i*45)
    a.box('ruby',4.819,11.431,-2.285,.431,2.828,.361,rz=22)
    a.box(G,4.811,11.446,-2.539,.603,.634,.246,rz=45)
    p.motion.append(('lodestone',(6.38,4.45,7.81),.2))


def fisher(p,f):
    # The sling begins behind the left shoulder and catches a folded
    # net at the right hip. The other line belongs to the live catch.
    b=p.body
    for z in (-1,1):
        strip(b,D,(4.808,14.974,z*2.822),(1.317,19.409,z*3.624),.934,.741)
        strip(b,D,(1.317,19.409,z*3.624),(-2.813,24.746,z*2.791),.964,.771)
    for s in S:
        strip(b,U,(s*.131,19.58,-3.162),(s*1.645,24.731,-2.019),1.103,.562)
        strip(b,F,(s*3.112,16.417,-2.291),(s*3.61,23.79,-2.421),.684,.613)
    bevel(p.skirt,A,0,14.026,.075,8.441,2.328,6.183,.219)
    belt(p,f,D,L,0,2.112,angle=-4)
    pouch(p.pack,-4.233,12.834,-2.119,2.728,3.472,2.183,roll=-7)
    b=p.pack
    b.hoop(L,4.973,15.873,-1.568,.758,.336,.488,n=7)
    a=b.joint('casting_net',5.229,15.841,-1.297)
    strip(a,D,(5.2,15.801,-1.36),(7.249,13.692,-.918),.711,.738)
    # Every diamond shares an edge with the next one. A second, offset
    # half of the mesh gives the net a round back in profile.
    def point(row,k):
        t=2*pi*(k+.5*(row%2))/8
        r=(.816,1.613,2.363,2.186,1.662,.672)[row]
        return (5.822+row*.821+r*cos(t),14.663-row*1.457+.411*cos(t),
                -.128-.179*row+r*.716*sin(t))
    for row in range(5):
        for k in range(8):
            a.beam('canary',point(row,k),point(row+1,k),.243,.256,lap=.157)
            a.beam('flax',point(row,k),point(row+1,k+(1 if row%2 else -1)),.214,.227,lap=.143)
    for k in range(8):
        a.beam('canary',point(0,k),point(0,k+1),.431,.419,lap=.21)
        a.beam('canary',point(5,k),point(5,k+1),.287,.273)
    p.motion.append((a.name,(4.89,8.11,4.37),.334))


def money(p,f):
    belt(p,f,D,B,.047,1.986)
    if f.girl:
        skirt(p,f,A,1.517,21.41,12.13,folds=11,depth=7.357)
        panel(p.skirt,'grape',(.113,1.534,-6.195,7.811),(.018,16.273,-3.696,4.667),d=.891)
    else:
        skirt(p,f,A,8.027,13.791,8.574,folds=7,edge=G)
    b=p.cape
    low=4.926 if f.girl else 8.07
    panel(b,A,(0,low,5.166,19.681),(0,24.683,1.994,11.017),d=2.049)
    design=border(p)
    for s in S:
        panel(b,A,(s*8.31,low+.929,1.73,6.894),(s*5.247,23.827,.883,4.137),
              d=5.051,fall=-s*.343)
        panel(b,A,(s*8.233,low+.744,-1.057,7.118),(s*6.014,21.751,-1.028,4.758),
              d=.571,fall=-s*.342)
        panel(b,G,(s*8.182,low+.762,-1.446,7.073),(s*8.05,low+1.113,-1.348,7.034),
              fall=-s*.311,lean=-s*.307)
        panel(b,A,(s*7.921,low+1.264,-1.481,6.991),(s*7.632,low+3.729,-1.392,6.699),d=.311,
              fall=-s*.32,lean=-s*.31,face=design)
        strip(b,G,(s*11.601,low-.036,-1.186),(s*8.373,21.604,-1.063),.494,.837)
    a=p.trim
    a.box(G,-2.183,21.613,-3.979,1.728,1.727,.732,rz=45)
    a.box('gem',-2.18,21.607,-4.409,1.113,1.112,.354,rz=45)
    a.box('pearl',-1.961,21.86,-4.612,.303,.312,.169,rz=45)
    toolbag(p,f,5.963,10.611,-4.425,4.447,4.813,2.601,roll=8,hinge=False)
    brass(p.pack,6.039,10.884,-6.413,.711)
    p.pack.box('ruby',6.047,10.912,-6.81,.659,.631,.261,rz=37)


def music(p,f):
    a=p.body
    for s in S:
        strip(a,A,(s*2.157,15.86,-2.359),(s*2.731,24.439,-1.851),1.577,.719)
        a.box(L,s*2.629,20.233,-2.788,.142,6.817,.13,rz=-s*4)
    belt(p,f,D,B,wide=1.637)
    skirt(p,f,A,8.173,12.646,7.631,folds=9,edge='polish')
    panel(p.skirt,A,(.087,7.738,-4.068,5.622),(.149,15.626,-2.717,2.891),d=.549)
    p.skirt.box('polish',-.421,8.673,-4.431,4.796,.173,.218)
    panel(p.cape,A,(0,8.938,3.942,12.478),(0,23.932,2.239,7.693),d=1.062)
    toolbag(p,f,3.947,11.789,-3.238,5.622,4.198,2.488,roll=8,hinge=False)
    b=p.pack
    strip(b,'silver',(3.649,12.922,-3.226),(2.626,15.636,-3.231),.293,.317,end=(.723,.523))
    bevel(b,'silver',2.709,15.672,-3.213,.834,1.413,.689,.284,rz=21)


def workwear(p,f):
    (oven,seamstress,chemist,locksmith,carver,painter,fisher,money,music)[f.job](p,f)
