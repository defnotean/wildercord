"""Clothes worn outdoors, including the loads slung over a shoulder.

The live hand solver carries the other half of each scene. Keep books,
fan and letters in the hands separate from the items sewn to these rigs.
"""
from math import cos,sin,atan2,pi,degrees,hypot
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,H,U,G,B,D,L,S,panel
from folk_window_seams import belt,pouch,skirt,goldleaf,border,toolbag
from folk_window_caps import brass,leaf,bloom


def reader(p,f):
    # Gilt vines climb the two front flaps and the swept panels at the
    # back, below the blue hood. Cream pleats show through all the way round.
    if f.girl:
        skirt(p,f,U,3.968,15.616,9.012,folds=11,edge='wash')
    else:
        skirt(p,f,U,8.739,10.922,7.336,folds=7,edge='wash')
    a=p.body
    bevel(a,A,0,24.191,.249,9.386,2.412,6.481,.281,rz=7)
    strip(a,'lap',(-3.351,24.481,-2.031),(.474,22.871,-3.159),1.228,1.276)
    strip(a,A,(.374,22.889,-3.291),(3.784,24.496,-2.271),1.253,1.398)
    bevel(a,A,0,23.997,2.479,8.929,3.861,4.767,.293,rz=-6)
    belt(p,f,D,B,0,1.168)
    w=goldleaf(p)
    b=p.skirt
    low=6.072 if f.girl else 9.782
    for s in S:
        panel(b,A,(s*5.326,low,-4.722,7.113),(s*1.836,17.067,-2.032,2.97),
              d=1.184,fall=s*.071)
        panel(b,A,(s*5.847,low+.476,-5.394,5.63),(s*3.247,low+6.49,-3.917,4.038),
              d=.241,face=w,fall=.072*s)
        strip(b,G,(s*2.277,low+.064,-5.349),(s*.431,16.881,-2.386),.21,.211)
        b.box(G,s*5.616,low+.383,-5.347,6.831,.277,.218,rz=s*4)
    b=p.cape
    panel(b,'lap',(2.067,5.319,6.331,17.778),(.147,24.277,2.449,6.641),d=2.133,fall=.123)
    for s in S:
        x=8.633*s+1.419
        panel(b,A,(x,7.527,4.436,6.071),(s*3.483,24.234,1.61,2.714),
              d=5.047,fall=-s*.317)
        panel(b,A,(x,7.682,1.753,6.623),(s*3.381,24.073,.349,2.861),d=.691,fall=-s*.31)
        panel(b,A,(x,7.82,1.19,5.998),(s*5.561,12.739,.83,4.641),d=.384,face=w,fall=-s*.31)
        panel(b,A,(x,7.82,7.044,5.991),(s*5.561,12.739,6.214,4.641),d=.372,back=w,fall=-s*.31)
    b=p.pack
    strip(b,L,(5.438,11.757,-2.936),(2.318,24.468,1.144),.884,.634)
    pouch(b,5.771,11.634,-2.676,4.673,4.767,2.978,roll=12)
    for n in range(3):
        x=4.31+n*1.097
        h=15.314+n*.225
        b.box(D,x,h,-2.437,.593,3.896,.687,rz=-5+n*6)
        bevel(b,G,x,h+.73,-2.53,.731,.971,.813,.183,rz=-5+n*6)
        bevel(b,'silver',x,h+1.526,-2.544,.328,1.089,.437,.141,rz=-5+n*6)


def baker_apprentice(p,f):
    # The floury apron folds twice at the waist. The ends of the knot
    # sit behind the loaded arm and separate as the kitchen hand walks.
    a=p.trim
    bevel(a,D,0,17.518,0,6.346,1.726,4.878,.216)
    bevel(a,F,0,17.379,-.117,6.558,1.038,4.932,.187)
    for s in S:
        strip(a,A,(s*2.481,17.771,-1.557),(s*2.164,24.533,-1.61),1.771,1.041)
        strip(a,A,(s*2.172,24.444,-1.856),(s*2.147,24.451,1.851),1.773,.932)
        strip(a,A,(s*2.147,24.436,1.787),(s*2.631,17.672,1.793),1.541,1.081)
    a=p.skirt
    bands(a,U,R(10.388,10.277,8.537,1.586),R(13.648,8.969,7.143,1.291),
          R(17.219,5.772,4.483,.927),north='loft')
    for s in S:
        panel(a,A,(s*3.544,12.347,-3.754,3.717),(s*1.923,17.392,-2.214,2.419),
              d=.897,fall=s*.261)
        a.box('polish',s*3.415,12.732,-4.241,3.627,.156,.169,rz=s*14)
        for n in range(3):
            panel(a,U,(s*(.697+n*1.331),10.576,-4.211+n*n*.113,1.319),
                  (s*(.5+n*.78),16.367,-2.295+n*.132,.969),d=.524,fall=-s*.061)
    a=p.pack
    bevel(a,U,2.169,17.572,2.154,1.817,1.536,1.796,.191,rz=31)
    for i in range(2):
        first=(2.211,17.518,2.389)
        t=a.joint('apron_knot_'+str(i),*first)
        way=[first,(3.374,16.316+i*.84,3.935),
             (5.136,16.047-i*2.531,5.266+i*.974),(7.374+i*.211,16.283-i*3.779,6.211+i*2.66),
             (8.521+i*.836,15.674-i*4.318,6.931+i*2.987)]
        for n,(q,r) in enumerate(zip(way,way[1:])):
            strip(t,U,q,r,.834+.11*n,.539)
        p.motion.append((t.name,(6.771,3.461,9.324),.22+i*.38))
    if f.girl:
        for s in S:
            for n in range(3):
                p.face.box(H,s*(1.817+n*.313),27.607+.227*(n%2),-3.439,
                           .172,.177,.134,north='inner_ear')


def flounce(a,ink,low,high,spread,depth,swirl,full,edge=None):
    # A skirt swept high on one side. Vary the pitch of the hem around a
    # real open volume, including its hidden back and the scalloped lining.
    count=18
    for n in range(count):
        t=2*pi*n/count
        c,v=cos(t),sin(t)
        curl=(v+1)*.5
        ripple=sin(7*t+.571)*.578
        far=spread*(.826+.423*curl)
        x=v*far+swirl+v*ripple
        z=-c*(depth+ripple)
        y=low+full*max(0,v)**1.774+.568*max(c,0)+.337*sin(5*t)
        if not high>y+.447:continue
        w=2*pi*hypot(far*c,depth*v)/count*1.248
        # Resolve the inclined upper and lower centres in the original
        # horizontal frame before swivelling the panel around its seam.
        angle=atan2(depth*v,far*c)
        u=c*.061+2.739*v
        q=-c*2.051
        du=(u-x)*cos(angle)+(q-z)*sin(angle)
        dv=-(u-x)*sin(angle)+(q-z)*cos(angle)
        thickness=.636
        def r(ratio):
            return R(y+(high-y)*ratio,w*(1-ratio)+1.434*ratio,thickness,.121,
                     x+du*ratio,z+dv*ratio,(.117*cos(3*t)+.246*c*max(v,0))*(1-ratio))
        cut(a,ink,r(0),r(1),pivot=(x,y,z),ry=-degrees(angle))
        if edge:
            first=w*.434
            hue=edge if n%3 else 'marigold'
            a.box(hue,x,y+.43,z-.341,w,.363,.336,pivot=(x,y,z),ry=-degrees(angle),
                  rz=6*cos(3*t))
            if n%3:
                a.box(hue,x+first*.311,y+.932,z-.337,.347,.317,.213,
                      pivot=(x,y,z),ry=-degrees(angle),rz=34)


def stage(p,f):
    a=p.skirt
    if f.girl:
        flounce(a,'berryred',1.564,16.664,8.393,6.196,1.021,4.773)
        flounce(a,U,2.492,16.726,8.881,6.847,1.311,5.242)
        flounce(a,A,3.448,17.124,9.247,7.331,1.793,6.114,G)
        # A single higher overskirt catches the air above the rising knee.
        panel(a,A,(9.587,10.036,-3.801,9.53),(1.813,17.083,-2.356,2.344),d=1.322,fall=.174)
        panel(a,A,(7.872,9.963,-5.443,7.413),(1.637,16.812,-2.641,3.887),d=1.817,fall=.132)
        line=border(p)
        panel(a,A,(6.881,9.866,-6.476,5.736),(5.761,11.417,-5.812,4.931),
              d=.357,face=line,fall=.084,lean=.074)
    else:
        skirt(p,f,A,10.179,9.471,6.489,folds=6,edge=G)
        panel(a,A,(4.939,6.527,.781,5.414),(1.824,16.916,.422,1.831),d=2.381,fall=.514)
    belt(p,f,'berryred',G,0,1.173,angle=-6,plain=True)
    a=p.trim.joint('girdle',0,16.941,-2.216)
    tags=[]
    for n in range(7):
        t=n/6
        x=2.949-5.878*t
        y=16.934-1.781*sin(pi*t)+.479*t
        z=-1.868-2.368*sin(pi*t)
        tags.append((x,y,z))
        bevel(a,G,x,y-.392,z-.229,.307,.867,.238,.161,rz=-21)
        brass(a,x+.141,y-.912-.23*(n%2),z-.312,.439,.269)
    a.path(G,tags,.282,.251)
    for x,y,z in (tags[0],tags[-1]):
        brass(a,x,y,z,.472,.417)
    p.motion.append((a.name,(4.471,2.446,3.718),.314))


def brass_anchor(a,x,y,z,q=1):
    a.hoop(G,x,y+1.039*q,z,.283*q,.153*q,.226*q,n=7)
    a.box(G,x,y,z,.218*q,1.878*q,.264*q)
    a.box(G,x,y+.536*q,z,1.326*q,.188*q,.264*q)
    for s in S:
        a.box(G,x+s*.398*q,y-.67*q,z,.977*q,.184*q,.263*q,rz=s*21)
        a.box(G,x+s*.866*q,y-.336*q,z,.207*q,.591*q,.267*q,rz=-s*22)


def sailor(p,f):
    a=p.body
    z=-f.deep*.5-.199
    for i in range(4):
        y=17.06+1.947*i
        bevel(a,A,0,y,-.043,12.289+.458*min(i,2),1.203,7.661+.159*i,.216)
    for s in S:
        strip(a,A,(s*3.813,15.719,z-.448),(s*4.691,24.314,z+.516),1.444,.876)
        strip(a,A,(s*4.686,24.191,z+.511),(s*4.819,24.258,3.386),1.583,1.214)
        strip(a,A,(s*4.861,24.316,3.382),(s*3.903,16.792,4.071),1.361,.899)
        for i in range(4):
            x=s*(3.893+i*.193)
            bevel(a,G,x,17.03+1.956*i,z-.966+.157*i,.667,.714,.398,.257,rz=27)
            a.box('marigold',x,17.051+1.957*i,z-1.179+.157*i,.218,.167,.093)
    a=p.skirt
    skirt(p,f,A,10.171,15.872,9.228,top=12.457,depth=7.221,folds=10)
    belt(p,f,B,'stout',0,2.331)
    toolbag(p,f,4.682,11.806,-4.364,5.679,4.443,2.397,roll=8,hinge=False)
    brass_anchor(p.pack,4.719,11.857,-5.922,1.394)
    knot(p,f,False)
    coil(p,f)


def coil(p,f):
    # The coil wraps behind the elbow and passes under the hand. Two
    # courses are twisted in phase with lighter whipping at the turns.
    b=p.pack.joint('hawser',6.541,24.217,1.341)
    m=30
    def at(n,r):
        t=2*pi*n/m
        return (8.294+r*.73+4.428*cos(t)+1.127*sin(t),
                18.131+6.681*sin(t)+r*.691,
                .323+r*1.024+1.484*cos(t)-.418*sin(t))
    for r in (0,1):
        for n in range(m):
            here,there=at(n,r),at(n+1,r)
            w=1.571-.062*r
            strip(b,'canary' if (n+r)%3 else 'straw',here,there,w,w,lap=.374)
            x,y,z=(.28*q+.72*v for q,v in zip(here,there))
            b.box('flax',x,y,z-.721,.241,1.316,.218,rz=12*n+34)
    strip(b,'canary',(11.481,15.284,1.085),(11.979,8.014,.617),1.132,1.243)
    for n in range(3):
        bevel(b,'flax',11.937,8.613+n*.349,.627,1.328,.246,1.272,.233,rz=-4)
    p.motion.append((b.name,(3.262,3.377,4.71),.24))


def knot(p,f,trail):
    a=p.body
    w=8.156 if trail else 10.166
    d=6.149 if trail else 8.495
    bevel(a,'berryred',0,24.461,.283,w,1.964,d,.216,rz=-5)
    bevel(a,'indianred',0,24.274,.169,w+.237,.623,d+.237,.224,rz=4)
    if not trail:
        bevel(a,F,-.133,23.642,-4.183,2.316,1.886,1.866,.233,rz=7)
        strip(a,'berryred',(.413,23.121,-4.181),(-1.021,19.842,-4.697),1.673,.902)
        strip(a,F,(-.738,23.373,-4.031),(-2.119,20.693,-4.262),1.177,1.134)
        return
    b=a.joint('courier_scarf',1.206,24.771,2.818)
    points=[(1.063,24.684,2.584),(3.613,25.117,4.429),(5.366,24.614,6.913),
            (7.627,25.63,8.727),(9.227,27.426,9.981),(11.677,27.857,10.368)]
    for n,(first,second) in enumerate(zip(points,points[1:])):
        strip(b,'indianred' if n%2 else F,first,second,1.529+n*.097,1.614,lap=.348)
    p.motion.append((b.name,(6.713,4.911,6.131),.247))


def florist(p,f):
    if f.girl:
        skirt(p,f,U,1.746,18.671,10.979,folds=10)
        skirt(p,f,A,4.253,18.516,10.68,folds=9)
    else:skirt(p,f,A,8.614,12.534,8.111,folds=7,edge='flax')
    low=4.442 if f.girl else 7.719
    a=p.skirt
    panel(a,A,(-1.127,low,-5.788,9.777),(-.251,16.646,-2.461,4.228),
          d=.626,face=goldleaf(p,True),fall=-.077)
    for s in S:
        strip(a,'bay',(-1.069+s*4.733,low,-6.098),(s*1.996,16.727,-2.616),.248,.267)
    belt(p,f,D,B,0,1.438)
    a=p.pack
    strip(a,L,(6.953,7.73,-3.678),(-2.021,24.436,-1.857),.684,.553)
    x,y,z=7.386,9.217,-3.316
    bevel(a,'saddle',x,y,z,3.026,3.426,2.63,.131,rz=17)
    bevel(a,'canary',x-.381,y+1.277,z,3.319,.519,2.819,.154,rz=17)
    for i in range(4):
        top=(x-1.637+i*.783,y+4.173+1.036*(i%2),z+.83-.492*i)
        a.beam('seaweed',(x-.169,y+.661,z),top,.227,.218)
        bloom(a,*top,.421,'ruby' if i%2 else 'flax')
    leaf(a,6.761,10.376,-3.101,.861,3.456,-16)
    leaf(a,6.728,10.521,-3.186,.998,2.789,25)
    strip(a,L,(4.661,11.351,-4.607),(4.609,12.322,-3.597),1.381,.353)
    b=a.joint('pruners',4.286,11.791,-4.717)
    bevel(b,L,4.387,9.254,-4.917,.819,3.943,.837,.166,rz=7)
    bevel(b,G,4.119,11.083,-4.991,1.206,1.041,.83,.157)
    for s in S:
        strip(b,'silver',(4.096,11.433,-4.771),(4.207+s*.874,12.744,-4.756),.548,.564)
        strip(b,'silver',(4.197+s*.871,12.703,-4.776),(4.19+s*.937,13.994,-4.611),
              .564,.46,end=(.113,.171))
    p.motion.append(('pruners',(4.732,4.872,6.16),.393))


def courier(p,f):
    belt(p,f,B,L,0,1.734)
    a=p.skirt
    for s in S:
        panel(a,A,(s*3.749,10.738,-3.324,6.091),(s*1.674,16.953,-2.013,3.195),
              d=1.679,fall=-s*.177)
        strip(a,G,(s*.737,10.731,-4.249),(s*.217,16.131,-2.829),.378,.293)
        panel(a,A,(s*5.671,6.84,2.431,6.862),(s*2.286,16.658,.661,3.196),
              d=4.417,fall=-s*.511)
        panel(a,A,(s*5.693,6.857,.222,6.835),(s*2.239,16.661,-1.466,3.127),
              d=.579,fall=-s*.519)
        a.box(G,s*5.736,7.096,-.166,7.013,.473,.307,rz=-s*27)
        strip(a,G,(s*2.637,8.423,-.088),(s*1.084,16.627,-1.474),.447,.347)
    panel(p.cape,'lap',(0,5.896,5.483,12.363),(0,16.742,2.11,6.347),d=3.233)
    knot(p,f,True)
    a=p.pack
    strip(a,L,(4.894,13.631,-2.301),(-2.679,24.268,-1.916),1.088,.588)
    strip(a,G,(4.621,13.164,-2.644),(-2.729,23.529,-2.329),.157,.183)
    a.box(G,-1.534,22.656,-2.747,1.113,1.121,.439,rz=39)
    a.box('berryred',-1.534,22.658,-3.001,.651,.689,.311,rz=38)
    pouch(a,4.266,13.227,-1.214,3.449,4.183,2.534,roll=13)
    mailbag(p,f)


def mailbag(p,f):
    a=p.pack
    x,y,z=1.341,16.736,6.914
    # Both straps reach the back. The plate on the outward end of the
    # satchel carries a second wax seal, separate from the letter in hand.
    for s in S:
        a.path(D,[(s*2.921,14.841,-.494),(s*3.019,23.917,-1.859),
                  (s*3.131,24.438,1.429),(s*3.458,22.141,4.017)],1.07,.851)
    bevel(a,D,x,y,z,10.986,11.138,6.631,.134,rz=5)
    bevel(a,B,x+.387,y-4.419,z,11.412,1.482,6.943,.11,rz=5)
    bevel(a,L,x-.279,y+3.441,z,11.32,4.713,6.947,.126,rz=5)
    bevel(a,D,x-.442,y+5.764,z,11.038,.877,6.794,.163,rz=5)
    for s in S:
        x0=x+s*3.527
        a.box(B,x0,y,z,1.136,12.449,7.416,rz=5)
        a.box(L,x0,y,z,.755,12.514,7.486,rz=5)
        a.box(G,x0+.153,y-1.103,z+3.851,1.533,1.589,.51,rz=5)
        a.box(D,x0+.153,y-1.113,z+4.171,.956,.87,.276,rz=5)
        a.box('wash',x+s*5.693,y+2.214,z,.779,.81,6.423)
    for i in range(3):
        bevel(a,'flax' if i!=1 else 'saddle',x-3.131+i*2.919,y+6.853,z-.939,
              2.814,2.731+.437*i,4.328,.127,rz=7)
        a.box(U,x-3.233+i*2.871,y+7.117,z-.951,.317,2.736+.431*i,4.448,rz=7)
    # Folded note strapped to the visible side, with a red seal over the V.
    x,y,z=7.199,17.894,6.329
    bevel(a,'linen',x,y,z,.813,4.138,5.661,.156,rx=9)
    for s in S:
        a.beam('wash',(x+.447,y-.207,z),(x+.448,y+1.923+s*.41,z+s*2.767),.147,.18)
    bevel(a,'stamp',x+.633,y-.113,z,.414,1.442,1.563,.171,rx=39)
    bevel(a,'ruby',x+.864,y-.094,z,.167,.976,1.084,.237,rx=31)


def outing(p,f):
    (reader,baker_apprentice,stage,sailor,florist,courier)[f.job-9](p,f)
