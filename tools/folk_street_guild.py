"""The guild counter, fur mantle, forge and herbalist."""
from math import cos,sin,radians
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,S,L,U,B,D,panel,PALM as Y
from folk_window_seams import belt,skirt,pouch,border,chart
from folk_window_caps import brass,leaf


def badge(p):
    # The registration seal on the guild doors and its stamped impression.
    return chart(p,'keepers',[
        '   11    11   ',
        '  132    231  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  1222332221  ',
        '     1321     ',
        '      12      ',
        '      21      ',
        '      1       '])


def scroll(b,x,y,z,w=1,lean=0):
    center=(x,y,z)
    def roll(ink,dy,r,h):
        bevel(b,ink,x,y+dy*w,z,r*w,h*w,r*w,.222,pivot=center,rz=lean)
    roll(U,0,1.524,5.766)
    for s in S:
        roll('wash',s*2.726,1.596,.322)
        roll(D,s*2.916,.964,.146)
        roll(U,s*3.016,.483,.132)
    roll(L,.36,1.77,.741)
    roll(B,.576,1.822,.236)


def quill(b,x,y,z,tip='heather'):
    stem=[(x+.161,y-2.977,z),(x-.115,y+2.064,z),
          (x-.419,y+5.816,z+.194),(x-1.718,y+8.37,z+.208)]
    b.path(D,stem,.279,.281)
    strip(b,'ink',stem[0],(x+.273,y-3.446,z),.277,.27,end=(.064,.064))
    if tip=='heather':
        # The counter signer's wide, ivory vane has a single violet dip.
        # Keep the shaft, nib and contact plane identical while writing.
        for s in S:
            for k,w in enumerate((.975,1.476,1.636,1.329,.977)):
                u=x-.177-.049*k*k
                v=y+1.859+k*1.015-.134*s
                sweep=.181+.123*k
                strip(b,'cream',(u,v,z-.036),(u+s*w-sweep,v+1.717,z+.087),
                      1.248,.753,end=(.496,.558))
        panel(b,tip,(x-1.173,y+7.137,z+.082,2.228),
              (x-1.971,y+8.963,z+.125,.453),d=.696)
        strip(b,'wash',stem[1],stem[2],.283,.959)
        strip(b,'wash',stem[2],stem[3],.235,.774)
    else:
        for s in S:
            for k in range(5):
                u=x-.132-.143*k*k*.41
                v=y+2.237+k*1.012-.149*s
                w=1.377-.084*k if s==1 else 1.392-.167*k
                strip(b,'cream' if k<4 else tip,(u,v,z-.048),
                      (u+s*w-.467,v+1.726,z+.081),1.093,.716,end=(.436,.48))
        strip(b,'wash',stem[1],stem[2],.164,.693)
        strip(b,'wash',stem[2],stem[3],.129,.542)
    bevel(b,G,x-.056,y+.234,z,.492,1.146,.578,.214)


def phial(b,x,y,z,ink,size):
    # An octagonal glass wall, short waxed neck, lip and plug. The
    # liquid is one inset below the shoulder with a bright meniscus.
    def r(t,q):return R(y+size*t,q*size,q*size,.29*size*q,x,z)
    bands(b,['blown','silver','blown','mist','blown','gull'],
          r(-1.279,1.414),r(-1.069,2.064),r(-.594,2.391),
          r(.246,2.391),r(.791,1.526),r(.907,1.039),r(1.437,1.011))
    bands(b,['silver','mist'],r(1.342,1.274),r(1.536,1.442),r(1.678,1.338))
    cut(b,L,r(1.669,.867),r(2.042,1.067))
    # The glass is painted on solid, cut faces. Leave a continuous
    # crescent on the lower edge and smaller broken lights at the rim.
    bands(b,ink,r(-1.035,1.993),r(-.574,2.452),r(.162,2.458))
    for s in S:
        xx=x+s*.738*size
        strip(b,'mist',(xx,y-.913*size,z-.779*size),
              (x+s*.915*size,y-.264*size,z-.892*size),.179*size,.302*size)
        strip(b,'gull',(x+s*.915*size,y-.264*size,z-.892*size),
              (x+s*.843*size,y+.179*size,z-.949*size),.186*size,.267*size)
    def streak(mat,u,v,d,w,h):
        b.box(mat,x+u*size,y+v*size,z-d*size,w*size,h*size,.137*size)
    streak('white',.441,-.171,1.238,.237,.743)
    streak('white',.226,.15,1.234,.281,.166)
    streak('mist',-.142,-.976,1.059,.751,.156)
    streak('white',.154,1.556,.727,.821,.179)
    streak(ink,-.212,.21,1.178,.526,.139)


def shawl(p,f,ink,edge,dy=0):
    a=p.cape
    q=f.chest
    d=f.deep
    y=20.327+dy
    cut(a,ink,R(y-.773,q+5.291,d+4.268,1.681,0,.89),
        R(24.676,q*.881,d*.971,.961,0,.447))
    bevel(a,ink,0,24.234,.188,q*.866,2.004,d*1.083,.259)
    for s in S:
        x=s*(q*.5+.614)
        panel(a,ink,(x,y,-d*.416,4.02),(s*1.57,24.488,-d*.372,2.733),
              d=2.673,fall=-s*.227)
        strip(a,ink,(x,y,-d*.576),(s*.243,22.121+dy,-d*.511-1.298),2.091,1.468)
        strip(a,edge,(x,y-.723,-d*.576-.72),(s*.139,21.251+dy,-d*.511-1.765),.337,.363)


def planted_grip(p,f,s,y,z,strap):
    # Bind the fingers to the staff or haft. They stay wrapped around
    # the same cylinder as it rocks in the forearm on each step.
    x=s*f.shoulder
    wrist='right' if s>0 else 'left'
    palm='gear' if strap else 'skin'
    edge='links' if strap else 'skin'
    a=p.grip[s].joint('wrapped_'+wrist,x,y,z)
    r=f.palm
    bevel(a,palm,x+s*.35*r,y+.29*r,z+.41*r,2.041*r,2.364*r,1.567*r,.277)
    for n in range(4):
        off=(n-1.5)*r*.542
        reach=.126*r*abs(n-1.76)
        end=x-s*(.707*r-reach)
        bevel(a,palm,x+s*.919*r,y+off+.284*r,z-.332*r,.672*r,.629*r,1.112*r,.177,
              rz=s*(n-1)*3)
        strip(a,edge,(x+s*.986*r,y+off+.26*r,z-.486*r),
              (end,y+off+.399*r,z-.583*r+reach*.371),.521*r,.682*r,
              end=(.437*r,.491*r),lap=.149*r)
    strip(a,palm,(x-s*.901*r,y+.112*r,z+.818*r),
          (x-s*.862*r,y+.991*r,z-.112*r),.761*r,.721*r)
    bevel(a,edge,x-s*.567*r,y+1.345*r,z-.313*r,.951*r,.634*r,.771*r,.28,rz=s*23)


def steady(b,x,y,z,r,wide=False):
    # The hand comes under the spine of the book, then the fingers turn
    # up its outer edge. Draw the second joints in the moving prop frame.
    a=b.joint('cradle',x,y,z)
    offset=1.107 if wide else .93
    bevel(a,'skin',x+offset*r,y-.318*r,z+1.214*r,2.742*r,1.169*r,2.976*r,.25,ry=-21)
    for i in range(4):
        q=x+(.601*i-.863)*r
        h=(.836,1.173,1.046,.781)[i]*r
        strip(a,'skin',(q+.719*r,y-.374*r,z+.458*r),
              (q,y-.163*r,z-.113*r),.583*r,.732*r)
        strip(a,'skin',(q,y-.179*r,z-.111*r),
              (q-.244*r,y+h,z-.146*r),.589*r,.612*r,end=(.454*r,.485*r))
    strip(a,'skin',(x+1.976*r,y-.232*r,z+1.252*r),
          (x+2.337*r,y+1.017*r,z+.557*r),.729*r,.879*r,end=(.632*r,.684*r))


def pinch(p,f,z):
    x=-f.shoulder
    a=p.grip[-1].joint('pinch',x,Y,z)
    bevel(a,'skin',x-.265,Y-.026,z+.496,1.59,1.693,1.361,.226,rz=-8)
    for n in range(3):
        bevel(a,'skin',x-.327+n*.12,Y+.711-.602*n,z-.416,
              1.133-.119*n,.642-.058*n,.794-.078*n,.226,rz=18)
    strip(a,'skin',(x+.634,Y-.476,z+.561),(x+.418,Y+.833,z-.106),.587,.636)


def register(p,f):
    x=f.shoulder
    crest=badge(p)
    a=p.grip[1]
    # Open book. Paired vellum blocks, three tipped leaves, two scored
    # boards and a ribbon meet at the spine rather than forming a slab.
    for s in S:
        v=-s*24
        hinge=(x,Y+.063,-1.798)
        def board(ink,dx,dy,z,w,h,d,face=None):
            bevel(a,ink,x+s*dx,Y+dy,z,w,h,d,.135,pivot=hinge,
                  ry=v,rz=7*s,north=face)
        board(F,2.786,2.476,-1.821,5.574,5.874,.451)
        board(U,2.686,2.556,-1.23,5.247,5.391,.773)
        board(U,2.707,2.527,-.727,5.327,5.547,.194)
        for k in range(3):
            board('cream',2.671,5.038+.117*k,-.671+.164*k,5.011,.294,.42)
        board(G,5.253,4.738,-2.059,.673,.787,.181)
        board(G,5.132,.01,-2.061,.641,.697,.181)
        board(G,2.553,2.394,-2.071,2.732,2.656,.226)
        board(F,2.557,2.418,-2.193,2.503,2.423,.158,crest)
    bevel(a,D,x,Y+2.459,-1.724,.789,5.927,1.463,.222)
    for k in range(3):bevel(a,G,x,Y+.36+k*1.834,-1.741,.942,.28,1.591,.19)
    strip(a,'berryred',(x+.491,Y+1.172,-1.421),(x+.426,Y-1.266,-.958),.424,.163)
    steady(a,x,Y-.387,-2.361,f.palm)
    quill(p.grip[-1],-x,Y,-1.161)
    pinch(p,f,-1.16)
    shawl(p,f,A,G,.171)
    a=p.trim
    # Pale, turned-out collar over the linen and a raised shield clasp.
    for s in S:
        strip(a,U,(s*.249,21.825,-3.617),(s*1.876,25.318,-1.147),
              1.268,.741,end=(.864,.712))
        strip(a,G,(s*1.429,21.495,-4.115),(s*5.382,20.413,-3.914),
              .369,.431)
        panel(a,U,(s*.764,17.638,-2.912,1.011),(s*.56,20.739,-3.128,.823),
              d=.624,fall=s*.241)
    panel(a,G,(0,19.461,-4.265,1.784),(0,22.857,-4.298,3.471),d=.799)
    panel(a,A,(0,19.847,-4.757,1.543),(0,22.513,-4.737,2.982),d=.298,face=crest)
    strip(a,G,(-.883,19.525,-4.484),(0,19.071,-4.493),.419,.351)
    strip(a,G,(.883,19.525,-4.484),(0,19.071,-4.493),.419,.351)
    for s in S:
        strip(a,G,(s*1.248,22.397,-4.294),(s*3.217,24.139,-2.269),.271,.354)
        strip(a,D,(s*.697,16.281,-2.584),(s*5.494,12.218,-2.636),.771,.531)
    belt(p,f,D,'lock',0,1.693)
    low=4.487 if f.girl else 7.811
    skirt(p,f,F,low,16.467 if f.girl else 13.073,9.95,folds=11)
    a=p.skirt
    # Cream lining projects beyond the overlaid tabard on three sides.
    panel(a,U,(-.371,low+1.278,-5.471,8.093),(0,16.176,-2.74,4.912),d=.689,fall=.038)
    panel(a,A,(-.356,low+2.893,-5.572,6.114),(0,16.036,-3.139,3.882),d=.668,fall=.027)
    panel(a,A,(-.365,low+3.079,-5.995,5.946),(-.314,low+4.596,-5.653,5.554),d=.171,face=border(p))
    if f.first:
        # Broad folds shade the apron. Let the hem kick to one side.
        for s in S:
            strip(a,'lapis',(-.297+s*.863,13.996,-3.894),(-.317+s*1.693,low+4.335,-5.783),
                  .5,.391,end=(.801,.468))
            strip(a,'cream',(-.352+s*2.622,10.128,-4.604),(-.394+s*3.623,low+1.236,-5.527),
                  .296,.414,end=(.671,.523))
    for k in range(3):
        strip(a,L,(-2.37+k*1.517,15.756,-3.343),(-.973+1.249*k,13.986,-3.891),.644,.453)
        bevel(a,G,-1.747+k*1.477,14.914,-3.731,.462,.461,.247,.19,rz=31)
    for s in S:pouch(p.pack,s*6.276,11.631,-1.683,3.312,4.232,2.586,roll=s*8)
    phial(p.pack,5.326,11.411,-4.916,'frost',1.219)
    strip(p.pack,B,(4.827,13.469,-3.611),(4.119,15.776,-2.571),.432,.422)
    for n in range(2):scroll(p.pack,-5.476+n*1.371,12.012,-3.94,.827,-24+n*11)
    for s in S:
        bevel(p.arms[s],A,s*x,22.533,.103,4.536,3.224,4.779,.216,rz=s*17)
        bevel(p.arms[s],G,s*x,21.163,.124,4.672,.261,4.832,.172,rz=s*17)
    # The blue bow sits at the curl's root, just behind the near ear.
    b=p.head.joint('ribbon',3.922,28.616,3.836)
    # Knot above the turning shoulder, with the tie embedded in
    # the hair. Both sleeves pass underneath through a full signature.
    lift=.38 if f.first else 0
    out=.61 if f.first else 0
    bevel(b,A,4.971+out,28.708+lift,3.448,2.426,2.314,2.441,.269)
    bevel(b,G,5.243+out,28.676+lift,3.422,1.142,2.485,2.676,.193,rz=8)
    for s in S:
        # Two folded loops fan out above unequal, gold-tipped ends.
        reach=8.917-.381*s
        end=(reach,28.293+s*1.332,2.574+s*.362)
        strip(b,A,(4.961+out,28.749+lift,2.889),end,1.08,.947,end=(2.23,1.395))
        strip(b,F,(5.129+out,28.739+lift,4.338),end,1.266,1.088,end=(2.074,1.292))
        hem=8.426+s*.931
        drop=(25.508 if f.first else 25.093)+s*.551
        back=5.849-s*1.337
        strip(b,A,(5.368+out,28.821+lift,3.942),(hem,drop,back),1.341,1.213,end=(1.736,1.192))
        bevel(b,G,hem,drop,back,1.747,.497,1.236,.178,rz=s*13)
    p.motion.append(('ribbon',(5.3,3.14,4.76),.36))


def gatekey(a,x):
    # The staff's ferrule touches the floor at Y-18.593. The open
    # wards face outboard, leaving the keeper room to step beside it.
    z=-1.077
    bevel(a,D,x,Y-.147,z,1.232,20.136,1.309,.221)
    bevel(a,'marigold',x,Y-14.017,z,1.291,7.447,1.414,.213)
    strip(a,L,(x+.292,Y-9.832,z-.641),(x+.292,Y+9.719,z-.638),.237,.179)
    for dy,h in ((-17.887,1.412),(-10.337,.938),(4.017,.946),(8.924,1.214)):
        bevel(a,'marigold',x,Y+dy,z,1.981,h,1.827,.184)
        bevel(a,G,x,Y+dy+h*.316,z-.021,2.064,.241,1.916,.186)
    # The illustrated bow has three square lobes and a fork above
    # the socket. Join them in depth so the opening reads in profile.
    def bar(dx,dy,w,h,d):
        bevel(a,'marigold',x+dx,Y+dy,z,w,h,d,.081)
        # Flat brass inlay sits below the chamfer. Only the casting
        # itself needs a silhouette when viewed across the square.
        a.box(G,x+dx+.024,Y+dy+.127,z-d*.496,w*.921,h-.188,.257)
    bar(0,8.994,4.473,.962,1.901)
    bar(0,14.281,2.684,.896,1.912)
    for s in S:
        bar(s*1.129,13.337,.861,1.927,1.881)
        bar(s*2.061,12.561,2.717,.863,1.813)
        bar(s*3.117,11.329,.917,2.647,1.914)
        bar(s*2.601,10.038,1.662,.876,1.773)
        bar(s*1.831,9.561,.836,1.372,1.862)
        strip(a,'marigold',(x+s*.083,Y+9.448,z-.077),
              (x+s*.594,Y+10.661,z-.086),.544,1.084,end=(.491,1.242))
        bevel(a,G,x+s*.629,Y+10.626,z-.147,.641,.729,1.243,.184,rz=-s*9)
    # Two blunt teeth with a deep rectangular bite between them.
    bar(1.769,-12.114,3.847,1.031,1.649)
    bar(1.73,-15.334,3.881,1.064,1.677)
    bar(3.333,-12.684,.976,1.449,1.733)
    bar(3.318,-14.916,.991,1.367,1.751)
    bar(1.116,-13.667,1.021,2.793,1.689)


def keeper(p,f):
    x=f.shoulder
    crest=badge(p)
    belt(p,f,D,B,0,2.469)
    skirt(p,f,A,6.413,15.012,10.067,folds=8)
    a=p.cape
    panel(a,F,(0,3.254,5.034,23.278),(0,24.837,2.391,12.736),d=3.129)
    a.box(G,0,3.551,5.064,23.476,.831,3.323)
    for s in S:
        panel(a,A,(s*10.147,3.597,-.451,6.264),(s*6.267,24.031,-.181,3.941),d=9.062,
              fall=s*.214)
        panel(a,G,(s*9.307,3.776,-5.134,6.257),(s*6.127,23.178,-4.048,3.661),d=.592,fall=s*.214)
        panel(a,A,(s*9.416,4.711,-5.661,5.019),(s*6.09,22.842,-4.541,2.839),d=.64,fall=s*.21)
        panel(a,A,(s*9.686,5.383,-6.132,4.517),(s*8.316,11.631,-5.853,3.899),
              d=.234,face=crest,fall=s*.213)
        strip(p.skirt,G,(s*3.459,5.741,-5.217),(s*2.981,15.932,-4.376),.317,.412)
        strip(p.body,L,(s*.629,17.664,-4.067),(s*4.589,23.326,-3.498),1.069,1.049)
    a=p.cape
    # Soft mantle of separate fur tufts. Stack two rows on the near
    # shoulder so the collar rises against the neck, then falls in tips.
    for n in range(15):
        t=radians(-31+n*17.286)
        x0=8.298*cos(t)
        z=4.716*sin(t)
        y=25.627-1.483*abs(cos(t))
        bevel(a,'cream' if n%2 else U,x0,y,z,3.333,3.332,3.677,.271,ry=14*n,rz=-23*cos(t))
        strip(a,'cream',(x0,y+.42,z-.78),(x0+.976*cos(t),y-1.814,z-1.182),1.947,2.181,
              end=(1.063,1.316))
    line=chart(p,'mantleLeaf',[
        '         2  ',
        '        22  ',
        '        21  ',
        '     1  1   ',
        '     12 1   ',
        '     122  2 ',
        '       1 22 ',
        '       121  ',
        '  222  1    ',
        '   11221    ',
        '       1    ',
        ' 2     1    ',
        ' 121   11   ',
        '   111111   ',
        '        1   '])
    for s in S:
        for index,(dx,h,z) in enumerate(((4.83,25.567,-2.227),(6.872,25.081,-3.378),
                (8.231,24.017,-3.043),(9.394,23.138,-1.873))):
            if f.first:
                # A deep stole on this coat. Carry the tufts over
                # the blue lapels so their tips break the straight seam.
                h+=.476-.14*index
                z-=.743
            # A sloping ridge catches the light above the scalloped
            # tufts. Each section rolls from the neck into the next.
            bands(a,'pique' if index==0 else 'cream',
                  R(h-1.381,2.747,2.883,.793,s*(dx+.427),z-.312,-s*.276),
                  R(h+.139,3.483,3.644,1.006,s*dx,z,-s*(.143+.082*index)),
                  R(h+1.477-.078*index,2.167,2.416,.627,s*(dx-.56),z+.211,-s*.341))
            strip(a,'pique' if index%2 else U,(s*(dx-.627),h+.36,z-.921),
                  (s*(dx-.267),h-1.976,z-1.693),1.992,2.103,end=(1.267,1.117))
            strip(a,'cream',(s*(dx+.079),h-.591,z-1.274),
                  (s*(dx+.671),h-2.761-.223*index,z-1.931),1.839,2.083,end=(.786,1.037))
            strip(a,'pique',(s*(dx-.441),h+.342,z-1.211),
                  (s*(dx+.269),h-1.111-(index%2)*.377,z-2.037),1.58,1.687,
                  end=(1.157,.737))
        # A short fur fringe folds over the farthest sleeve. Keep the
        # deepest tips behind the moving fist and in front of the cape.
        for n in range(3):
            edge=8.253+.866*n
            strip(a,U if n==2 else 'cream',(s*edge,23.137-.29*n,-3.321+.837*n),
                  (s*(edge+.846),20.393-.307*n,-4.181+.874*n),
                  1.551,1.741,end=(1.041-.149*n,1.131))
        panel(a,A,(s*5.339,17.327,-5.114,5.327),(s*4.473,22.967,-4.064,4.412),
              d=1.132,face=line)
        strip(a,G,(s*7.923,17.541,-5.428),(s*2.634,17.871,-5.597),.639,.542)
        strip(a,G,(s*2.756,17.671,-5.564),(s*3.139,22.519,-4.895),.349,.511)
    # A raised brass clasp and the seal of the guild. Face the two
    # bevelled wax disks outward so the die leaves an octagonal border.
    b=p.trim
    bevel(b,D,0,16.879,-4.777,6.147,2.147,1.009,.132,rz=-3)
    bevel(b,G,.087,16.857,-5.417,3.217,2.731,.611,.135,rz=-3)
    bevel(b,B,.097,16.857,-5.746,2.238,1.78,.291,.146,rz=-3)
    strip(b,G,(.221,16.751,-5.939),(1.583,16.692,-5.947),.414,.291)
    panel(b,'cream',(-2.813,9.526,-5.582,3.682),(-2.188,16.211,-4.897,3.319),
          d=.716,fall=.071)
    for s in S:
        strip(b,'berryred',(-2.241,14.043,-5.694),
              (-2.451+.275*s,10.81+.162*s,-6.092),.449,.368)
    bevel(b,'berryred',-2.433,14.064,-5.738,2.868,.641,2.831,.277,rx=90)
    bevel(b,'ruby',-2.443,14.053,-6.139,2.271,.341,2.264,.267,rx=90)
    b.hoop('berryred',-2.458,14.057,-6.339,.859,.226,.269,n=8)
    for s in S:
        strip(b,'berryred',(-2.447,14.533,-6.348),
              (-2.441+.507*s,13.683,-6.358),.234,.316)
    # A notched pennon hangs from the outer mantle just behind the
    # key-hand. The two tails part at the crest, clear of the heel.
    rear=2.119 if f.first else 0
    strip(a,G,(8.974,23.174,1.527),(11.43,22.369,2.673+rear),.506,.456)
    a.hoop(G,11.431,22.347,2.664+rear,.389,.214,.404,n=8)
    pennon=a.joint('guild_pennon',11.431,22.347,2.664+rear)
    mark=chart(p,'gateflower',[
        '    22    ',
        ' 1  13  1 ',
        '  1  2 1  ',
        '2  2  2  1',
        '221 22 122',
        '1  2  2  2',
        '  1  2 1  ',
        ' 1  31  1 ',
        '    22    '])
    panel(pennon,G,(13.932,12.817,-.802+rear,4.832),(11.463,22.179,2.706+rear,2.326),d=.457,fall=-.298)
    panel(pennon,F,(13.839,13.349,-.99+rear,4.156),(11.561,21.918,2.367+rear,1.838),d=.312,fall=-.284)
    panel(pennon,F,(13.415,14.383,-.679+rear,3.178),(12.564,17.812,.536+rear,2.832),d=.311,face=mark)
    for s in S:
        panel(pennon,G,(13.916+s*2.116,10.117-s*.311,-1.682+rear,.627),
              (13.753+s*1.128,13.513,-.658+rear,2.41),d=.451,fall=.429*s)
        panel(pennon,F,(13.939+s*1.898,11.089-s*.31,-1.763+rear,.316),
              (13.788+s*1.017,13.844,-.876+rear,2.116),d=.271)
    p.motion.append(('guild_pennon',(5.271,3.841,3.127),.117))
    a=p.grip[1]
    planted_grip(p,f,1,Y,-1.077,False)
    gatekey(a,x)
    if not f.first:
        scroll(p.grip[-1],-x,Y,-1.286,1.248,23)
    else:
        # The seal roll sits on the belt when the key-bearer is at rest.
        pouch(p.pack,-8.048,11.786,-4.687,3.468,4.876,2.913,roll=9)
        bevel(p.trim,L,3.876,14.99,-4.113,2.493,2.923,.917,.189,rz=-7)
        for n in range(3):
            bevel(p.trim,G,3.587+n*.213,14.213-n*.941,-4.666,1.492,.49,.477,.221,rz=15)


def hide(p,part,rows):
    # One square of stamped, scuffed leather on each panel. Keep the
    # chosen dye in the larger fields, with ash, rubbed edges and a few
    # orange flecks where the hide faces the fire at knee height.
    ink={
        ' ': (B,1),'0': (B,2),'1': (F,1),'2': (F,2),'3': (F,3),
        '4': (F,4),'e': ('gear',2),'s': ('saddle',2),'t': ('sorrel',3),
        'c': ('crust',1),'o': ('sorrel',4),'*': ('crust',3),
    }
    width=len(rows[0])
    assert all(len(row)==width for row in rows),part
    return p.rig.texture('forge_'+part,width,len(rows),lambda x,y:ink[rows[y][x]])


def leathers(p,f):
    bib=hide(p,'bib',[
        '33443343444334333',
        '22223333233322223',
        '21222222223332222',
        '11221112222221232',
        '11222212212211222',
        '02112322112221132',
        '02212222012222222',
        '01112112211222111',
        '11111101111211121',
        '00011110011111110',
    ])
    flap=hide(p,'flap',[
        '334333333434',
        '222233222323',
        '112222212222',
        '112212122223',
        '212212211122',
        '022211112232',
        '012212223322',
        '210322233222',
        '2332222233ss',
        '322232333ss4',
        '211122233323',
    ])
    char=hide(p,'char',[
        '01111100001111100110',
        '00111000001111001010',
        '11111011111101011112',
        '21121111011011112122',
        '01222111111121112222',
        '01222110111111222221',
        '11222100001111122221',
        '11121100001111222232',
        '21111011111012122222',
        '222111120112222222s2',
        '21222112222212222332',
        '2212211221122222ss2s',
        '21222111221232223s2s',
        '2322222122232233sssc',
        '23323321323232s3sssc',
        '22223233s23332s3scoc',
        '22323233222s3ssscsoc',
        '23223s3ss3s3ssscso**',
        '22333s233ssssscoooc*',
        '223323sss33stcoococo',
    ])
    a=p.body
    panel(a,F,(0,15.684,-4.014,11.317),(0,21.274,-4.223,9.984),d=1.116,face=bib)
    bevel(a,A,0,21.225,-4.576,10.219,.568,.717,.149)
    for s in S:
        bevel(a,'links',s*4.344,20.688,-4.957,.562,.579,.326,.181,rz=s*12)
        strip(a,B,(s*5.021,21.271,-4.494),(s*5.668,15.984,-4.277),.41,.609)
    strip(a,B,(-2.694,16.448,-5.148),(3.784,22.266,-4.839),1.686,.836)
    strip(a,D,(-2.547,16.367,-5.479),(3.687,22.093,-5.162),1.351,.391)
    bevel(a,'gear',.522,19.375,-5.577,2.368,2.416,.493,.148,rz=41)
    bevel(a,'marigold',.522,19.375,-5.814,2.147,2.191,.319,.133,rz=41)
    bevel(a,B,.522,19.375,-6.027,1.342,1.446,.217,.126,rz=41)
    strip(a,'links',(.028,18.89,-6.177),(.723,19.469,-6.168),.311,.281)
    # The actual waist belt is forward of both hides. A second raised
    # strap carries the buckle, pin, adjustment holes and rivets.
    belt(p,f,F,B,0,1.996,angle=-4,plain=True)
    bevel(a,B,0,16.704,-4.948,12.083,2.068,1.183,.184,rz=-3)
    bevel(a,D,0,16.731,-5.484,11.863,1.539,.423,.163,rz=-3)
    bevel(a,A,0,17.571,-5.527,11.781,.227,.317,.159,rz=-3)
    for s in S:
        bevel(a,G,-2.559,16.71+s*1.061,-5.932,3.347,.493,.712,.169,rz=5)
        bevel(a,G,-2.559+s*1.429,16.714+s*.136,-5.931,.538,2.294,.721,.174,rz=5)
    bevel(a,B,-2.569,16.725,-5.836,2.561,1.857,.539,.161,rz=5)
    bevel(a,G,-3.481,16.641,-6.348,1.632,.392,.437,.17,rz=5)
    for n in range(4):
        bevel(a,'stout',n*1.29+.143,16.733-n*.061,-5.714,.469,.378,.263,.216)
    for s in S:
        strip(a,A,(s*5.81,16.513,-4.767),(s*5.241,20.623,-4.361),.686,.754)
    bevel(a,'gear',5.356,16.448,-5.536,.672,2.031,.816,.151,rz=4)
    skirt(p,f,B,4.819,17.271,10.749,folds=8)
    a=p.trim.joint('work_apron',0,16.127,-4.192)
    panel(a,F,(-.844,5.276,-5.883,12.761),(-.191,16.244,-4.187,9.923),d=.931,
          face=char,fall=.085)
    for s in S:
        strip(a,B,(-.826+s*6.237,5.277+s*.507,-6.124),(-.189+s*4.863,15.974,-4.562),
              .338,.474)
    # The fire-side pocket has a thick returned lip, a dark underside
    # and wear at its outside corner. Let the seams follow the panel.
    panel(a,B,(-2.278,9.633,-5.879,6.974),(-1.851,15.449,-4.873,6.386),
          d=1.038,fall=-.054)
    panel(a,F,(-2.266,10.099,-6.331,6.661),(-1.857,15.587,-5.239,6.027),
          d=.572,face=flap,fall=-.054)
    strip(a,A,(-5.496,10.243,-6.674),(.977,9.982,-6.681),.319,.356)
    bevel(a,B,-1.839,15.234,-5.579,6.079,.588,.827,.142,rz=-3)
    for x in (-4.641,.795):
        bevel(a,'gear',x,15.177,-5.941,.339,.362,.327,.188)
    for x,y in ((-5.341,7.639),(-3.382,6.61),(-4.226,7.223),(-5.926,6.331),
                (-1.721,6.87),(-5.129,8.997),(-2.951,6.258)):
        bevel(a,'sorrel' if y>7 else 'crust',x,y,-6.514+(y-5.321)*.145,
              .412,.446,.226,.181,rz=x*25)
    return a


def smith_tools(p,a):
    # Open jaws with a pivot and two forged handles. Silver arrises
    # catch the light on the dark leather even across the workroom.
    t=a.joint('smith_tongs',2.357,15.897,-5.871)
    strip(t,B,(2.327,16.713,-5.736),(2.316,14.749,-6.183),.779,.594)
    bevel(t,'links',2.331,16.487,-6.141,.526,.427,.339,.193)
    for s in S:
        top=(2.37+s*.714,14.964,-6.198)
        cheek=(2.37+s*1.179,13.923,-6.396)
        base=(2.37+s*.842,13.011,-6.548)
        pin=(2.37+s*.021,12.446,-6.668+s*.141)
        grip=(2.37-s*.612,11.649,-6.744+s*.129)
        end=(2.37-s*.973,6.79-s*.156,-7.094)
        for start,finish in ((top,cheek),(cheek,base),(base,pin),(pin,grip)):
            strip(t,'shears',start,finish,.723,.668,lap=.221)
        strip(t,'iron',grip,end,.731,.752,end=(.613,.716))
        strip(t,'silver',(grip[0]-.067*s,grip[1],grip[2]-.312),
              (end[0]+.031*s,end[1]+.124,end[2]-.283),.356,.251)
        bevel(t,'links',end[0],end[1],end[2],.697,.487,.718,.187,rz=-s*7)
    bevel(t,'links',2.371,12.471,-6.973,1.051,1.067,.621,.269,rx=90)
    bevel(t,'silver',2.371,12.471,-7.258,.671,.396,.703,.244,rx=90)
    p.motion.append(('smith_tongs',(1.671,1.212,3.421),.53))
    pouch(p.pack,7.324,11.659,-3.043,4.347,6.298,3.879,roll=8)
    bevel(a,'gear',5.318,14.311,-5.511,1.646,2.791,1.014,.157,rz=-7)
    strip(a,G,(5.789,14.697,-5.837),(7.998,12.891,-5.411),.541,.626)
    strip(a,G,(7.871,12.886,-5.569),(7.753,14.179,-5.429),.487,.533)
    cloth=a.joint('smith_towel',5.781,13.913,-5.616)
    for k in range(3):
        x=5.008+k*.872
        hem=5.221+(k%2)*.413+(k-1)*-.517
        z=-6.742+.237*k
        panel(cloth,'cream' if k%2 else U,(x+.463,hem,z,1.233),
              (x,14.168-.244*k,-5.769+.128*k,1.191),d=.991,fall=-.317)
        for y,w in ((hem+.961,.449),(hem+1.667,.214)):
            bevel(cloth,'plum',x+.352,y,z-.387,1.237,w,.309,.145,rz=-17)
    p.motion.append(('smith_towel',(2.343,2.67,4.339),.19))


def forge(p,f):
    # Diagonal leather fastening, burnished buckles, a scorched breast,
    # ash, long tongs and the hand towel tucked into the right hip.
    a=p.body
    # An open shirt high over the apron and a lower leather
    # strap with a cast buckle. Leave the forearm burn visible.
    panel(a,'skin',(.097,20.488,-4.391,2.618),(.043,24.873,-2.819,4.867),
          d=1.152,face='shell_light')
    for s in S:
        strip(a,U,(s*1.079,20.691,-4.676),(s*2.559,24.743,-3.166),.791,.851)
        strip(a,F,(s*4.171,18.491,-4.114),(s*4.671,24.891,-2.391),1.557,1.265)
        strip(a,F,(s*4.653,24.859,-2.361),(s*4.785,24.857,2.936),1.539,1.167)
        strip(a,F,(s*4.771,24.826,2.891),(s*4.044,16.064,4.227),1.468,1.028)
        bevel(a,G,s*4.337,20.438,-4.514,1.538,.556,.398,.17,rz=s*7)
    smith_tools(p,leathers(p,f))
    x=f.shoulder
    b=p.grip[1]
    planted_grip(p,f,1,Y,-1.317,True)
    # Twin crosses of soot follow the outside of the hammer forearm.
    for s in S:
        for n,(h,d,r) in enumerate(((17.612,.489,.672),(17.118,-.161,1.03),
                                     (17.441,-.871,.653),(17.896,-.209,.617))):
            bevel(p.fore[s],B if n%2 else L,s*1.496+s*x,h,d,.816,r,r*.972,.227,rz=13*s)
    # Grasp the haft near its foot. Let the ferrule show below the
    # little finger and pass in front of the apron on the downstroke.
    bevel(b,B,x,Y+3.728,-1.317,1.274,12.819,1.227,.198)
    # The forge head is slightly narrower than the square peen of
    # the other smiths. Carry it across the near shoulder, presenting
    # the inlaid upper arris to the visitor instead of a flat butt.
    scale=.865 if f.first else 1
    def iron(dx,dy,dz,w,h,d,hue,bevelled=0,**orientation):
        x0=x+scale*dx
        y0=Y+8.437+scale*dy
        z0=-1.237+scale*dz
        if bevelled:
            bevel(b,hue,x0,y0,z0,w*scale,h*scale,d*scale,bevelled*scale,**orientation)
        else:
            b.box(hue,x0,y0,z0,w*scale,h*scale,d*scale,**orientation)
    iron(0,0,0,5.573,4.239,7.64,'mallet',.209)
    for s in S:
        iron(0,.001,-.061+s*3.622,5.816,4.497,.927,'gear',.174)
        iron(0,.001,-.061+s*4.026,5.361,4.141,.457,'links',.186)
        iron(s*2.064,2.174,-.235,.341,.263,2.697,'marigold')
        iron(s*2.814,1.213,-1.587,.137,.534,1.133,'marigold',rx=s*16)
        iron(s*1.841,2.102,-2.46,.483,.392,.991,'marigold',.178,ry=s*26)
        iron(s*1.136,2.11,2.563,1.046,.317,.534,'gear',.133,ry=-s*11)
    iron(0,2.184,-.957,1.727,.287,.747,'marigold',ry=29)
    if f.first:
        for s in S:
            iron(2.842*s,.691,1.87,.316,.691,1.271,'marigold',.118,rx=-s*21)
            # Inset corners follow the long side as the peen rolls
            # towards the viewer. Leave the striking faces unadorned.
            for end in S:
                iron(2.794*s,-1.738,2.541*end,.283,.424,1.152,'marigold')
                iron(2.801*s,-1.371,2.966*end,.291,.818,.336,G)
            iron(2.797*s,.113,-.011,.293,.644,.623,'marigold',.1,rx=45)
            iron(2.838*s,.112,-.018,.261,.311,.334,G,.127,rx=45)


def flowering_stem(a,x,y,z,count,scale,*,sweep=0):
    # Distinct bells hang on short pedicels. Keep air between the two
    # sprays so the silhouette reads even in the distance models.
    end=(x+.34*scale+sweep,y-(count*1.216-.18)*scale,z+.15)
    strip(a,'seaweed',(x,y+.325,z),end,.149,.172,end=(.101,.134))
    for i in range(count):
        side=1 if i%2 else -1
        t=(i+.54)/count
        h=y-t*(y-end[1])
        u=x+(.288+sweep)*t
        r=(.785-.067*i)*scale
        p=u+side*1.142*r
        strip(a,'seaweed',(u,h+.213,z),(p,h-.063,z-.103),.135,.119)
        bands(a,['heather','frost'],R(h-.991*r,1.884*r,1.717*r,.36*r,p,z-.261),
              R(h-.438*r,1.548*r,1.526*r,.31*r,p,z-.192),
              R(h+.079*r,.346*r,.474*r,.087*r,p,z-.128))
        bevel(a,'heather',p+.2*r,h-1.034*r,z-.629*r,.93*r,.64*r,.81*r,.237,rz=-21*side)
        bevel(a,'frost',p-.524*r,h-.811*r,z-.882*r,.536*r,.521*r,.336*r,.119,rz=17*side)


def mortar(p,f):
    # The pestle, hand and rounded cup all follow the same solved grip.
    # The heel of the palm bears the load. Four fingers fan out over
    # the front of the bowl and the thumb braces it from the near side.
    x=f.shoulder
    a=p.grip[1]
    z=-2.112
    def rim(h,width):
        return R(Y+h,width,width*.988,width*.287,x,z)
    bands(a,['porphyry','tuff','porphyry','tuff','porphyry'],
          rim(.159,2.881),rim(.429,3.817),rim(.856,4.432),rim(2.716,5.129),
          rim(3.517,5.36),rim(3.839,5.516))
    cut(a,'pumice',rim(3.799,5.714),rim(4.159,5.734))
    cut(a,'gear',rim(4.151,4.836),rim(4.241,4.915))
    for n in range(12):
        t=radians(n*30)
        bevel(a,'pumice' if n in (1,5,6,7,9,10) else 'porphyry',
              x+2.613*cos(t),Y+4.268,z+2.586*sin(t),
              1.483,.464,.676,.167,ry=-30*n-90)
    strip(a,'claypestle',(x-.242,Y+3.868,z+.231),(x-2.327,Y+7.166,z+.817),
          1.27,1.138,end=(.943,.988))
    bevel(a,'porphyry',x-2.303,Y+7.093,z+.862,1.348,.537,1.332,.201,rx=9,rz=31)
    bevel(a,'claypestle',x-2.524,Y+7.52,z+.926,1.406,.711,1.391,.217,rx=9,rz=31)
    b=a.joint('cradle',x,Y,z)
    strip(b,'skin',(x+.096,Y+.086,-.087),(x+.478,Y-.112,z-1.689),1.797,1.442,
          end=(2.279,1.183))
    bevel(b,'skin',x+.319,Y-.073,z-1.542,2.956,1.265,1.988,.317,ry=-11)
    for i in range(4):
        u=(i-1.5)*.565
        h=(1.016,1.398,1.279,.989)[i]
        strip(b,'skin',(x+u+.374,Y-.195,z-1.964),
              (x+u,Y+.373,z-2.206),.636,.734)
        strip(b,'skin',(x+u,Y+.247,z-2.173),
              (x+u-.436,Y+h,z-2.312+.179*u*u),.581,.672,end=(.493,.471))
    strip(b,'skin',(x+1.382,Y+.151,z-1.421),(x+1.91,Y+1.723,z-1.739),
          .971,.929,end=(.733,.757))
    strip(b,'skin',(x+1.896,Y+1.611,z-1.747),(x+1.267,Y+2.024,z-2.02),
          .741,.756,end=(.647,.702))


def herbalist(p,f):
    shawl(p,f,A,'shamrock',.889)
    for s in S:
        x=s*f.shoulder
        # Flared cap over a gathered linen sleeve.
        bands(p.arms[s],F,R(20.948,4.979,5.184,.981,x,.044,s*.203),
              R(22.38,4.231,4.727,.937,x-s*.257,.139,s*.21),
              R(24.367,3.341,3.988,.779,x-s*.871,.188,s*.331))
        cut(p.arms[s],A,R(20.884,5.202,5.311,1.039,x,.013,s*.203),
            R(21.415,5.041,5.267,1.049,x,.043,s*.203))
        for k in range(3):
            bevel(p.arms[s],'shamrock',x+s*(k-1)*.846,21.613+(k-1)*.221,
                  -2.521,.399,.393,.236,.179,rz=s*38)
        # Woven border curls around the edge of the detached sleeve.
        ribbon=p.arms[s]
        strip(ribbon,'chamomile',(x+s*2.221,20.697,-1.632),(x-s*.816,21.382,-2.447),
              .369,.464)
        for k in range(3):
            bevel(ribbon,'chamomile',x+s*(1.57-k*.84),20.995+k*.162,-2.439,
                  .347,.534,.395,.086,rz=31*s)
        strip(p.trim,'yarrow',(s*2.215,24.137,-2.816),(s*.286,21.097,-4.692),
              .887,.882,end=(.646,.664))
        strip(p.trim,G,(s*1.613,24.159,-2.353),(s*.618,21.132,-3.836),.286,.286)
        bevel(p.trim,G,s*.592,21.686,-3.941,.742,.746,.643,.227,rz=s*39)
    for s in S:
        strip(p.body,F,(s*3.436,19.214,-1.237),(s*2.414,15.737,-1.921),
              1.849,1.728,end=(1.421,1.627))
        strip(p.body,'shamrock',(s*2.863,19.073,-2.038),(s*2.013,15.819,-2.523),
              .352,.467)
    belt(p,f,D,L,-.429,1.993)
    low=3.474 if f.girl else 6.754
    skirt(p,f,'cream',low,13.351,8.312,folds=9,edge=U)
    for s in S:
        x=6.453*s
        y=low+1.212+s*.341
        a=p.skirt
        panel(a,F,(x,y,-.048,5.71),(s*2.891,15.66,.147,2.823),d=7.404,fall=s*.24)
        panel(a,A,(x,y+.632,-3.778,4.873),(s*2.911,15.313,-1.893,2.048),
              d=1.191,fall=s*.261)
        strip(a,'shamrock',(s*4.927,y+.49,-4.383),(s*1.336,14.917,-2.477),.422,.388)
        pouch(p.pack,x,12.348,-1.953,3.973,4.967,3.016,roll=s*11)
        for k in range(4):
            leaf(p.pack,x+(k-1.5)*.576,14.023,-1.318+.511*(k%2),1.364,3.626+.651*(k%2),
                 (k-1.5)*33,'shamrock','seaweed')
    a=p.skirt
    panel(a,F,(3.516,7.821,-4.682,6.381),(.612,15.227,-2.463,5.312),d=.867,fall=-.519)
    strip(a,A,(.298,9.491,-4.965),(6.547,6.237,-5.043),.484,.512)
    for n in range(2):
        u=7.51+n*.733
        h=13.826-.46*n
        d=-3.324-n*.389
        strip(p.pack,'seaweed',(5.993,15.353,-2.534),(u,h,d),.336,.316)
        flowering_stem(p.pack,u,h,d,5-n,.984-n*.079,sweep=1.934+n*1.108)
    for s in S:
        for j in range(3):
            u=6.137+.243*j+.583*s
            z=-3.874-j*.284
            high=13.937-j*1.312
            strip(p.pack,'yarrow',(6.351,14.436,-3.312),(u,high,z),.217,.269)
            leaf(p.pack,u,high-1.454,z,1.147-.103*j,3.812-.36*j,174+s*(25-4*j),
                 'chamomile','yarrow')
    strip(p.pack,G,(5.666,13.324,-4.007),(7.517,12.656,-4.151),.484,.544)
    for k in range(4):
        if k<3:
            leaf(p.pack,-6.973-.864*k,15.417+.316*k,-3.336,1.312,
                 4.226-k*.338,6+14*k,'chervil','yarrow')
        bevel(p.pack,'chamomile',-5.717-.773*k,14.117+.192*k,-3.521,
              .92,.847,.906,.236,rz=21*k)
    strip(p.pack,'chamomile',(-5.277,13.179,-3.594),(-8.067,13.803,-3.321),.49,.485)
    for n,ink in enumerate(('chervil','lilac')):
        x=2.767-n*2.614
        strip(p.trim,D,(x,14.926,-3.089),(x,12.76+n*.367,-4.858),.574,.651)
        # Hot white edges pick the bottles out of the darker overskirt.
        y,z,r=11.261+n*.641,-5.247,1.021-n*.117
        phial(a,x,y,z,ink,r)
    a=p.head
    # Bound cloth turns from the brow over a soft crown into a
    # three-fold tail and a light sprig at the ear.
    bands(a,F,R(30.71,9.322,7.663,1.794,.956,.529,-.19),
          R(32.542,10.773,9.61,2.001,1.113,.496,-.152),
          R(34.096,8.617,8.218,2.131,1.264,.796,-.073),
          R(34.74,5.332,5.211,1.683,.612,.911,-.044))
    # The stripes round the arch in front of the hair. Their endpoints
    # lie on the brim below and tuck into the first folds at the rear.
    def moss(x,y):
        return ('thorn',3 if x==0 else 4) if x<3 else ('shamrock',2 if x==3 else 1)
    woven=p.rig.texture('summerStripe',6,5,moss)
    for n in range(6):
        x=1.538*n-3.003
        h=32.331-.129*x-.043*x*x
        bands(a,'shamrock',
              R(h-.489,1.632,1.719,.319,x,-3.677+.039*x*x,-.239),
              R(h+.959,1.676,2.071,.321,x+.174,-3.393+.037*x*x,-.183),
              R(34.418-.069*x*x,1.697,2.833,.353,x+.577,-2.144+.013*x*x,-.061),
              R(34.931-.043*x*x,1.522,3.014,.369,x+.593,-.048,-.073),
              north=woven,up=woven)
        band='shamrock' if n%2 else A
        strip(a,band,(x+.583,34.741-.041*x*x,.341),
              (x+.372,33.159-.031*x*x,4.136),1.618,1.092,end=(1.498,.671))
    strip(a,'thorn',(-3.657,32.102,-3.382),(1.276,31.623,-4.117),1.216,.851)
    strip(a,A,(1.198,31.648,-4.119),(5.318,29.727,-3.213),1.171,.991)
    strip(a,'shamrock',(-3.113,32.708,-3.258),(1.311,32.147,-4.091),.366,.853)
    strip(a,'shamrock',(1.281,32.114,-4.114),(5.381,30.202,-3.289),.442,.854)
    strip(a,'canary',(-3.308,32.289,-3.731),(1.206,31.937,-4.481),.263,.343)
    strip(a,'canary',(1.206,31.937,-4.481),(4.288,30.611,-3.992),.273,.366)
    for n in range(3):
        x=4.591+n*.942
        panel(a,A if n==1 else F,(x,25.419+n*1.388,2.308+n*.837,1.807),
              (3.238+n*.671,32.484-n*.312,1.347+n*.687,2.538),
              d=2.726,fall=-.477)
        bevel(a,'shamrock',x,26.196+n*1.411,2.349+n*.837,2.037,.682,2.798,.198,rz=-21)
    sprig=a.joint('sprig',4.471,30.047,-2.677)
    sprig.path('seaweed',[(4.811,29.824,-3.006),(7.911,26.921,-3.56),
                           (10.196,24.817,-4.141),(11.668,20.817,-4.931)],.213,.243)
    for n in range(5):
        u=radians(72*n)
        bevel(sprig,'lilac' if n%2 else 'frost',4.832+.893*cos(u),29.743+.92*sin(u),
              -3.981,.964,1.416,1.161,.253,rz=72*n-90)
    bevel(sprig,'marigold',4.833,29.734,-4.531,.819,.816,.578,.227)
    # A long spray follows the outside edge of the scarf. Splay it
    # away from the shoulder as the chin tilts toward the lifted hand.
    flowering_stem(sprig,7.966,27.347,-3.781,3,.912,sweep=4.157)
    leaf(sprig,9.213,25.639,-4.021,.781,2.053,-68)
    leaf(sprig,10.584,23.921,-4.741,.84,2.074,-118)
    for n in range(3):
        leaf(sprig,11.421,22.413,-4.871,.732,3.316,151+n*19)
    p.motion.append(('sprig',(6.721,4.147,5.277),.33))
    mortar(p,f)
    x=f.shoulder
    b=p.grip[-1]
    pinch(p,f,-.985)
    stem=[(-x-.467,Y-1.469,-.981),(-x+.972,Y+3.984,-1.044),
          (-x+2.363,Y+4.346,-1.119),(-x+3.515,Y+4.06,-1.166)]
    b.path('seaweed',stem,.246,.307)
    leaf(b,-x+.921,Y+3.408,-.968,.937,1.719,28)
    leaf(b,-x+.881,Y+3.776,-1.102,1.137,1.847,-51)
    leaf(b,-x+2.217,Y+4.317,-1.071,.961,1.547,21)
    leaf(b,-x+2.913,Y+4.174,-1.171,.793,1.492,-48)
    flowering_stem(b,-x+3.691,Y+3.956,-1.299,3,.527)
    flowering_stem(b,-x+1.332,Y+3.647,-1.264,2,.892)


def guild(p,f):
    (register,keeper,forge,herbalist)[f.job](p,f)
