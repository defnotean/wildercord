"""Four harbour families, including independent line, catch and creel joints."""
from math import cos,sin,pi
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,S,U,panel,PALM as Y
from folk_window_seams import belt,skirt,chart
from folk_window_caps import cap,brass
from folk_inns import B,L,C,W,I,M
from folk_city import D
from rig_art import SIDES


def embroidery(p,f,rain):
    """Place each design below the sash, including the double wave
    at the bottom of the taller and narrower captain's coat panel."""
    v=f.v
    mat=(A,F,A,F)[v]
    width,height=((26,18),(32,30),(20,34),(32,30))[v]
    sea=[['.']*width for _ in range(height)]
    def stitch(x,y,rows):
        for j,row in enumerate(rows):
            for i,k in enumerate(row):
                if k!='.' and 0<=y+j<height and 0<=x+i<width:sea[y+j][x+i]=k
    if rain:
        # A silver herring and a short wave, worked in the glazed cloth.
        stitch(5,4,(
            '.....fffff........',
            '...ffwwwwwff..fff.',
            '..fwwwwwwwwwfffw..',
            '.fwfwwwwwwwwwff...',
            'fwwwwwwwwwwfffw...',
            '..fffffffff...ff..',
            '......ff........f.'))
    elif v==0:
        # Keep the oil-dark apron and flecks of salt from the guild
        # portrait. The harbour fish mark is worked in faded thread.
        for y in range(18):
            for x in range(26):
                k=(x*29+83*y+x*y*37)%101
                if k<2+.079*y*y:sea[y][x]='d' if k%3 else 'e'
        stitch(11,11,(
            '......dd.....',
            '...ddddddd..d',
            '.ddddddddddd.',
            'ddddddddddddd',
            '..dddddd.....',
            '.....dd......'))
    elif v==1:
        # The stitched breaker needs a hollow eye and a returning curl.
        # Leave a gap under the fabric knot before the crest begins.
        stitch(0,7,(
            '..........fff...................',
            '........fffffff.................',
            '.......ffffffffff...............',
            '......fffww....ff...............',
            '....ffffw..ff..ff...............',
            '....fffw..fff..ff...............',
            '...fffw...wwffff................',
            '...ffww..b...ww.................',
            '...ffw..b.........fffff.........',
            '..ffww..b.......fffffff.........',
            '..ffw...b......fffw...ff........',
            '..ffw...b.....fffw.f..ff........',
            '..ffww..b.....ffw..ffff....ff...',
            '...ffw...b....ffw...ww...ffff...',
            '...ffww...b..fffw....b...ff.ff..',
            '....fffw....ffff.....bb..fffff..',
            '.....ffff..ffffff.....bbbbfffw..',
            '..ff..fffffff..ffff....bbfffww..',
            '...ff...fff......ffffffffffww...',
            '...wfff.....ff.....ffffffww.....',
            '....wwffffffwfff..w........ff...',
            '.....wwfffww..wfffffffffffff....',
            '...............wwwfffffffww.....'))
    elif v==2:
        # The captain's double-breasted coat carries two breaking waves
        # rounded over a gilt corner, clear of his row of brass buttons.
        for j in range(height):
            stitch(0,j,('hh',))
        stitch(2,15,(
            '.............fffff',
            '............ffffff',
            '..........fffw....',
            '.........fffw...ff',
            '........fffw...fff',
            '....fffffff...ffw.',
            '...fffffffff.ffw..',
            '..fffw....ffff....',
            '.fffw..f...fff....',
            '.ffw..ff....fff...',
            '.fff..ffff...ff...',
            '..ffffff.ff..ff...',
            '...wwww..ff...fw..',
            '.........ff...fff.',
            '.........fff...fff',
            '..........ffff..ww',
            '...........ffff...',
            '.............w....'))
        for j in (32,33):stitch(0,j,('h'*width,))
    else:
        # Two separate open claws flank the sash. The feet are above the
        # border even when the hem falls across the trouser pleats.
        stitch(2,8,(
            '......ff............ff......',
            '....fff..............fff....',
            '...fff..f..........f..fff...',
            '...ff..ff..........ff..ff...',
            '...ff..ff..f....f..ff..ff...',
            '....ffff...f....f...ffff....',
            '......ff..ffffffff..ff......',
            '.......ffffffffffffff.......',
            '...ff..ffffffffffffff..ff...',
            '..ffffffffffffffffffffffff..',
            '..f....ffffffffffffff....f..',
            '.....fffwffffffffffwfff.....',
            '....ff...wwffffffww...ff....',
            '...ff...ff.wffffw.ff...ff...',
            '.......ff..........ff.......',
            '.......f............f.......'))
        for k in (-6,10,26):
            stitch(k,24,(
                '....ffff........',
                '..fff..fff......',
                'fff......fff..ff',
                '...wwwww...ffff.',
                '.www...www..ww..',
                'ww.......wwwwwww'))
    for k in ((-6,7,20) if rain else ()):
        stitch(k,12,(
            '...ffff........',
            '..ff..ff.....ff',
            '.ff.ww.ff..wff.',
            'ff.wwww.fffff..',
            'f.wbbbbwwwww..b',
            'wwwbbbbbbbbbwww'))
    inks={'h':('straw',2),'f':(L,3),'w':('mist',2),'b':('sea',2),
          'd':('shingle',2),'e':('shingle',3)}
    def nap(x,y):
        spot=inks.get(sea[y][x])
        if spot or v or rain:return spot
        k=(11*(x//3)+17*(y//3)+3*(x//2)*(y//2))%19
        shade=1 if k<5 else 2 if k<16 else 3
        if y>13 and (x*17+y*7)%16<y-11:return 'gull',2
        return A,shade
    p.rig.texture('apron',width,height,nap)
    low=(5.239,4.274,5.862,5.894)[v]
    top=15.773
    wide=(12.336,10.914,11.624,10.451)[v]
    z=(-5.877,-5.174,-4.827,-5.137)[v]
    if v==2:
        panel(p.skirt,mat,(-3.219,low,z-.537,6.171),(-1.911,top,-3.497,3.783),
              d=.926,face='apron')
    else:
        panel(p.skirt,mat,(0,low,z,wide),(0,top,-f.depth*.5-.862,f.waist+.923),
              d=.781,face='apron',fall=.061 if v==0 else -.039)


def fixed_grip(b,x,depth,scale=1):
    # Keep the fingers on the article while the wrist turns. The
    # fishing rod replaces both the article and these curled fingers.
    y=Y
    s=1 if x>0 else -1
    bevel(b,'skin',x+s*.073,y+.046,depth+.361,1.981*scale,2.217*scale,
          1.581*scale,.183,rz=-s*4)
    for n in range(4):
        h=y+(1.5-n)*.483*scale
        outer=x+s*(.836-.043*abs(1.5-n))*scale
        strip(b,'skin',(outer,h,depth+.087),(outer+s*.044,h,depth-.611*scale),
              .631*scale,.557*scale)
        strip(b,'skin',(outer,h,depth-.616*scale),
              (x-s*(.617-.143*abs(1-n))*scale,h-.063,depth-.813*scale),
              .463*scale,.711*scale,end=(.413*scale,.496*scale))
    strip(b,'skin',(x-s*.964*scale,y+.061,depth+.473),
          (x-s*.681*scale,y+.914*scale,depth-.493*scale),
          .757*scale,.876*scale)


def cargo(p,a,v,X):
    if v==0:
        # One fresh catch. The tail is in the fist and the longer belly
        # hangs free down the side of the coat, pivoting on the wrist.
        x=-X
        # A dark back and pale belly, with separate flecks of silver
        # and slate. Paint across all the tapered cuts in fish space.
        def scales(i,j):
            k=(i*19+j*37+i*j*7)%23
            edge=(i*7+j*5)%11
            if i<3:return 'gull',1 if k<11 else 2
            if i<6:return 'gull',2 if k<19 else 4
            if i<9:return 'gull',3 if k<18 else 4
            return 'silver',3 if edge<7 else 2
        flecks=p.rig.texture('shoal',12,13,scales)
        def r(v,w,d):return R(Y+v,w,d,.207*min(w,d),x,-1.183)
        bands(a,['gull','gull','gull','links'],
              r(-15.926,1.019,1.172),r(-14.677,2.778,2.573),
              r(-11.163,4.566,3.471),r(-7.275,5.416,3.881),
              r(-5.832,4.872,3.639),north=flecks,south=flecks)
        bands(a,['gull','links'],r(-5.832,4.872,3.639),
              r(-2.831,2.826,2.287),r(.664,1.448,1.479),north=flecks,south=flecks)
        for s in S:
            strip(a,'gull',(x,Y+.279,-1.291),(x+s*1.648,Y+2.846,-1.137),1.287,1.184,
                  end=(1.642,1.514))
            strip(a,'silver',(x+.743*s,Y+1.296,-1.878),(x+1.676*s,Y+2.613,-1.944),
                  .491,.347,end=(.267,.371))
            strip(a,'gull',(x+s*2.078,Y-9.883,-1.141),
                  (x+s*3.013,Y-6.923,-1.169),1.413,1.377,end=(.339,.327))
            # The eyes lie on opposite flanks. A side view sees a single iris.
            front=-1.184+s*1.359
            bevel(a,'canary',x+.423,Y-13.296,front,1.213,1.303,.549,.291,rx=s*5)
            bevel(a,I,x+.466,Y-13.294,front+s*.276,.893,.979,.331,.277)
            bevel(a,W,x+.591,Y-13.074,front+s*.47,.289,.261,.246,.174)
            strip(a,'gull',(x-.738,Y-11.934,-1.273+1.618*s),
                  (x+1.736,Y-9.177,-1.178+2.067*s),1.012,.871,end=(.443,.359))
            strip(a,'links',(x-1.619,Y-12.531,-1.218+1.176*s),
                  (x+.021,Y-11.917,-1.136+1.877*s),.269,.291)
        strip(a,'links',(x-.745,Y-15.363,-1.963),(x+.632,Y-15.204,-2.064),.241,.234)
    elif v==1:
        # Red bream on two links of the silver stringer. The second
        # hangs nearer the viewer, forward of the loose skirt on a step.
        for s in S:
            x=-X-1.193+1.457*s
            y=Y-6.814+.817*s
            z=-2.457-.876*s
            strip(a,B,(-X,Y,-1.097),(x,y+2.866,z),.361,.407)
            a.hoop(G,x,y+2.761,z,.714,.353,.389,n=8)
            strip(a,G,(x,y+2.713,z),(x,y+1.937,z),.238,.246)
            def ring(dy,dx,w,d):return R(y+dy,w,d,.241*min(w,d),x+dx,z)
            bands(a,('claret','ruby','pepper',C),
                  ring(-2.361,-.371,.917,.687),ring(-1.443,-.196,2.109,1.554),
                  ring(-.214,-.045,2.641,1.884),ring(.896,.147,2.447,1.811),
                  ring(2.229,.213,1.061,1.114))
            for j in S:
                strip(a,'claret',(x-.391,y-2.063,z),(x-.32+.837*j,y-3.317,z+.277*j),
                      .621,.544,end=(.924,.544))
                bevel(a,'cream',x+.447,y+1.155,z+j*.817,.811,.941,.467,.216,rz=-11)
                bevel(a,I,x+.497,y+1.117,z+j*1.018,.567,.616,.351,.228)
                strip(a,'ochre',(x-.691,y+.676,z+.737*j),(x+.246,y-.721,z+j*.989),
                      .456,.353,end=(.267,.252))
            strip(a,'ruby',(x-1.023,y+.39,z),(x-1.631,y-1.677,z),
                  .833,.672,end=(.282,.173))
    elif v==2:
        # A ring of stamped weights for the hand balance.
        a.hoop(M,-X,Y-1.401,-1.423,1.631,.443,.517,n=12)
        for j in range(3):
            x=-X-1.481+1.447*j
            y=Y-4.911+.716*(j-1)**2
            strip(a,M,(x,Y-2.271+.194*(j-1)**2,-1.418),
                  (x,y+.331,-1.523),.373,.463)
            bevel(a,D,x,y-.711,-1.572,1.249,1.631+j*.389,1.438,.192)
            bevel(a,G,x,y-1.697-j*.194,-1.572,1.369,.483,1.693,.169)
            bevel(a,'silver',x,y-.711,-2.267,.731,.739,.236,.189,rz=45)
    else:
        # One blue crab. The claws and swimmerets work independently.
        bands(a,['sea','blue','sea'],R(Y-5.431,3.13,2.35,.444,-X,-2.518),
              R(Y-4.125,5.93,3.63,.883,-X,-2.374),R(Y-2.667,6.21,4.023,.841,-X,-2.394),
              R(Y-1.136,4.971,3.184,.761,-X,-2.367))
        bevel(a,L,-X,Y-4.73,-3.59,4.02,.97,1.64,.173)
        strip(a,'blue',(-X,Y-1.921,-2.373),(-X,Y-.472,-.991),1.976,1.473)
        for s in S:
            x=-X+2*s
            a.box('ochre',x,Y-1.41,-4.02,1.31,1.44,.99)
            a.box(I,x,Y-1.32,-4.59,.94,1.11,.6)
            a.box(W,x+.19,Y-1.09,-4.91,.42,.42,.28)
            joint=a.joint('claw'+str(s+1),x,Y-3.03,-2.53)
            strip(joint,'blue',(x,Y-3.29,-2.42),(x+2.941*s,Y-1.46,-2.811),1.271,1.191)
            bevel(joint,C,x+2.93*s,Y-1.47,-2.83,2.77,2.74,2.07,.243,rz=27*s)
            for tint,r,k in (('ochre',3.99,3.128),('carmine',2.136,2.767)):
                strip(joint,tint,(x+r*s,Y-1.286,-2.843),(x+k*s,Y+1.187,-2.849),
                      1.357,1.474,end=(.597,.647))
            for j in range(3):
                z=-2.11+j*.54
                a.box('blue',x+1.84*s,Y-3.57-j*.72,z,2.37,.66,.54,rz=23*s)
                a.box('mist',x+(3.07-j*.22)*s,Y-4.05-j*.93,z,.62,1.93,.57,rz=17*s)



def creel(p,x,drop=0):
    b=p.pack
    bands(b,['saddle','straw','saddle'],R(12.741-drop,8.477,5.521,1.157,x,5.316),
          R(13.533-drop,8.814,5.888,1.318,x,5.419),R(23.918-drop,10.431,6.624,1.316,x,5.683),
          R(24.816-drop,10.729,6.927,1.311,x,5.711))
    for n in range(7):
        bevel(b,'lock' if n%3 else 'saddle',x,13.727-drop+n*1.612,5.447+.056*n,
              9.063+.267*n,.643,6.256+.166*n,.198)
    for n in range(6):
        u=n-2.5
        strip(b,'saddle',(x+u*1.513,13.134-drop,8.324),(x+u*1.877,24.059-drop,9.089),.39,.421)
    for n in range(3):
        u=x+(n-1)*3.823
        v=25.323-drop+(n%2)
        bevel(b,'gull',u,v,5.653,3.127,3.877,2.943,.236,rz=11-16*n)
        bevel(b,'silver',u,v+1.127,5.431,2.034,2.011,2.668,.243,rz=31)
        b.box(I,u+.242,v+1.211,4.033,.798,.84,.336)
        b.box(W,u+.474,v+1.437,3.83,.293,.279,.182)
    a=b.joint('creel',x,24.887-drop,9.211)
    bevel(a,'straw',x,24.932-drop,5.693,11.166,1.213,7.524,.188,rx=34,pivot=a.point)
    bevel(a,'marigold',x,25.354-drop,5.691,11.398,.428,7.643,.181,rx=34,pivot=a.point)
    p.motion.append(('creel',(8.21,0,0),.34))


def watch_cap(p):
    a=p.head
    def wool(x,y):
        loop=(x+(y%2))%3
        return ('indigo',1) if loop==0 else (F,2 if loop==2 else 1)
    knit=p.rig.texture('knit',3,4,wool)
    bands(a,F,R(30.284,9.677,8.674,1.922,.436,.171,-.12),
          R(31.782,10.157,9.011,2.122,.616,.358,-.117),
          R(33.393,8.519,7.861,2.01,1.034,.644,-.103),
          R(34.217,4.493,5.617,1.403,1.667,.821,-.119))
    bevel(a,'indigo',.041,31.151,-.013,10.287,1.391,8.912,.209,rz=-8)
    for n in range(9):
        u=n-4
        bevel(a,F,u*1.092,31.103-.157*u-.027*u*u,-4.621+.052*u*u,1.058,1.624,
              .621,.169,ry=-u*7,rz=-8,north=knit)
        strip(a,F,(u*1.06,31.524-.16*u,-4.327+.056*u*u),
              (.919+u*.683,33.767-.096*u-.031*u*u,-3.314+.073*u*u),.941,.64,
              end=(.587,.423),north=knit)
    # Twist the scarf behind the net. The two short ends turn back
    # over the shoulder and stay visible under the raised elbow.
    bevel(p.body,'berryred',0,24.163,-.329,10.876,2.11,7.463,.221,rz=-7)
    bevel(p.body,'claret',4.853,24.716,.964,2.367,2.663,2.883,.248,rz=-19)
    strip(p.body,'berryred',(4.879,24.457,1.136),(6.641,24.893,3.141),
          1.383,1.481,end=(2.164,1.919))
    strip(p.body,'claret',(4.893,24.844,1.388),(7.727,25.718,2.441),
          1.401,1.737,end=(1.739,1.402))
    for s in S:
        strip(p.body,'claret',(s*4.834,24.381,-2.288),(-.617,22.269,-4.154),1.464,1.497)


def rain_hat(p):
    # Stiff crown rising above a flared oilcloth brim. The back edge
    # slopes down to shed water away from the collar and creel.
    a=p.head
    bands(a,['seaglass',F,'sea',F],
          R(30.476,14.597,12.289,3.471,.04,.354,-.031,-.108),
          R(30.979,14.779,12.432,3.491,.047,.344,-.034,-.109),
          R(32.327,9.977,8.965,2.281,.212,.326,-.044,-.039),
          R(34.538,8.741,8.032,2.143,.113,.149,-.027),
          R(35.188,6.734,6.171,1.592,.113,.178,-.034))
    bevel(a,'sea',.121,32.419,.276,10.287,.761,9.267,.259,rz=-2)
    for n in range(-3,4):
        # Broken seams and a few drops high on the folded edge.
        x=1.127*n
        strip(a,F,(x,32.719,-4.261+.089*x*x),(.149+x*.823,34.881,-3.564+.062*x*x),
              .257,.323,end=(.159,.213))
        if n in (-2,-1,2):
            bevel(a,'pique',x+.374,33.579+.327*(n%2),-4.117+.077*(x+.374)**2,
                  .176,.373,.187,.221)
    for s in S:
        strip(a,'sea',(s*3.622,32.217,-3.069),(s*5.464,31.131,-4.977),.374,.477)
        strip(a,F,(s*5.043,31.171,-5.389),(s*6.911,30.717,-3.772),.313,.516)
    # Folded neck cloth and a towel tucked beneath the rope belt.
    bevel(p.body,'sea',0,24.036,-.311,10.847,1.667,7.593,.219,rz=-4)
    for s in S:
        strip(p.body,'saddle',(s*3.761,17.246,-4.398),(s*4.923,24.912,-2.491),
              1.318,1.274)
    b=p.trim
    panel(b,U,(4.998,8.233,-5.631,2.589),(4.276,16.469,-5.217,2.131),
          d=.879,fall=-.223)
    for h in (9.153,10.483):
        bevel(b,F,4.923,h,-6.025,2.614,.538,.447,.193,rz=-11)
    strip(b,'cream',(5.317,16.171,-5.751),(5.993,8.964,-6.191),
          .498,.426,end=(.621,.648))
    # Cork floats tied into a loop of rope over the outside shoulder.
    b=p.pack
    for n in range(2):
        x=7.781+1.153*n
        y=23.596-3.049*n
        strip(b,'flax',(5.912,25.076,.813),(x,y+.813,-2.797),.573,.587)
        bevel(b,'ruby',x,y,-2.968,1.721,1.897,1.713,.267,rz=-17)
        bevel(b,'cream',x+.193,y-.813,-2.981,1.687,.611,1.667,.267,rz=-17)


def oilskins(p,f,tool,*,rain=False):
    # A longer strap clears the wide brim through the lid's full swing.
    if rain:creel(p,5.183,drop=2.931)
    else:creel(p,-2.614)
    x=f.shoulder
    a=p.body
    for n in range(3):
        bevel(a,F,0,18.636+1.986*n,-.114,12.637,.963,8.277,.223)
        for s in S:
            bevel(p.arms[s],F,s*x,20.287+1.963*n,.074,5.321,1.047,5.971,.181,
                  rz=s*(4+n*3))
    for s in S:
        strip(a,D,(s*3.681,17.214,-4.368),(s*4.627,24.826,-2.732),1.371,1.227)
        brass(a,s*3.981,19.043,-4.794,.479,.236)
        bevel(p.fore[s],'gear',x*s,14.883,-.227,3.287,1.852,3.719,.193)
    bevel(a,A,0,17.897,-3.974,9.799,3.426,1.374,.164,rz=3)
    panel(a,A,(0,15.633,-4.619,11.231),(.026,19.266,-4.576,9.617),d=1.121,fall=.071)
    for s in S:
        brass(a,s*4.087,18.924,-5.226,.611,.256)
        leg=p.legs[s]
        x0=2.197*s
        bands(leg,'cocoa',R(5.041,4.817,5.113,.944,x0),R(8.476,5.493,5.512,1.103,x0),
              R(14.571,4.477,5.926,.953,x0))
        bevel(leg,'gear',x0,5.411,-.091,4.951,1.144,5.278,.188,rz=-s*4)
    skirt(p,f,'cocoa',5.361,15.871,9.291,folds=8)
    belt(p,f,'saddle','straw',.11,1.02,angle=-4,plain=True)
    b=p.trim
    strip(b,'straw',(-5.961,16.127,-4.241),(-2.713,16.29,-5.491),.826,.874)
    strip(b,'straw',(-2.713,16.29,-5.491),(3.923,16.363,-5.611),.826,.873)
    strip(b,'straw',(3.923,16.363,-5.611),(5.873,16.269,-4.217),.819,.893)
    for i in range(11):
        x0=-3.224+.636*i
        bevel(b,'flax',x0,16.382,-5.942,.316,.787,.317,.171,rz=-37)
    b.hoop('straw',2.313,15.234,-5.637,.931,.573,.649,9)
    strip(b,'flax',(2.611,16.416,-5.867),(3.531,12.631,-6.127),.553,.587)
    bevel(b,'straw',3.411,12.889,-6.108,1.119,.931,.914,.188,rz=12)
    if rain:rain_hat(p)
    else:watch_cap(p)
    # Folded lines cascade over the shoulder. The free end in the hand
    # is an actual curved diamond net, articulated separately for rowing.
    a=p.pack
    for n in range(3):
        path=[(2.646+n*1.239,22.624,5.386),(4.914+n*.761,24.894,1.553),
              (5.263+n*.737,24.833,-2.048),(5.784+n*.791,21.788,-3.284),
              (6.448+n*.819,18.756,-4.111)]
        a.path('flax' if n==1 else 'straw',path,.72,.748,.22)
        for i in range(4):
            u=5.41+.721*n+.381*i
            bevel(a,'flax',u,24.431-1.546*i,-2.876-.563*i,.989,.763,.737,.224,rz=-27)
    def point(n,k):
        return (x+.236+k*1.223+(n%2)*.607+.453*sin(.449*n)+.207*n,
                Y+2.746-1.638*n+.34*cos(k),-.484+.298*(k-2)**2+.166*n)
    for n in range(8):
        for k in range(5):
            for q in (0,1 if n%2 else -1):
                if 0<=k+q<5:
                    tool.beam('straw' if n%2 else 'flax',point(n,k),point(n+1,k+q),.413,.431,.189)
    for k in (0,4):tool.path('straw',[point(n,k) for n in range(9)],.554,.597,.199)
    for n in (0,2,4,6,8):
        for k in range(5):
            bevel(tool,'flax',*point(n,k),.539,.614,.632,.213,rz=18)
    strip(tool,'flax',(x,Y,-1.053),point(0,0),.423,.583)
    for k in range(2):
        u=x-.976-k*1.214
        strip(tool,'straw',(x,Y,-1.076),(u,Y-2.817+k,-1.927),.251,.283)
        bevel(tool,'ruby',u,Y-3.217+k,-1.941,1.149,1.649,1.231,.219)
        bevel(tool,U,u,Y-4.016+k,-1.954,1.227,.767,1.331,.221)


def rustle(p,f,night=False):
    # Contrast cuffs, crossed collar and broad sash on both shore coats.
    accent='plum' if night else 'blue'
    skirt(p,f,F,4.171 if night else 2.816,14.896,9.127,folds=8,edge='cream')
    # Small cherry flowers belong to the orange sea coat. A single
    # branching piece of coral rises up each side of the red one.
    if night:
        motif=chart(p,'harbourFlowers',[
            '           ',
            '      w    ',
            '     vww   ',
            '    wwcvw  ',
            '     wwv   ',
            '      a  aa',
            '    a a a  ',
            '  w  aaa   ',
            ' wvw aa    ',
            'wwcww a  w ',
            ' vwva a vww',
            '  w  a wwcw',
            '    aa  vw ',
            '  a aa a   ',
            '   aa a    ',
            '    aa     ',
            '    aa   w ',
            '    aa  vw ',
            '     a wwcw',
            '     a  ww ',
            '     a     '])
    else:
        motif=chart(p,'reefCoral',[
            '           ',
            '     w     ',
            '   w w     ',
            '   vvw  w  ',
            '     w vw  ',
            '     ww    ',
            ' w   vw  w ',
            ' w w  w  w ',
            ' www  w ww ',
            '   ww www  ',
            ' vv vww  vv',
            '  ww ww  w ',
            '   www  ww ',
            'ww   wwv   ',
            ' vww ww    ',
            '   wwww  ww',
            '     ww ww ',
            '     wwwv  ',
            '   w  w    ',
            '   wwwv    ',
            '     w     '])
    for s in S:
        x=s*f.shoulder
        cut(p.skirt,A,R(5.393,4.892,5.983,.456,s*6.064,-1.673,.141*s),
            R(16.046,2.416,5.983,.386,s*3.142,-.717),
            north=motif,east=motif,west=motif)
        panel(p.skirt,A,(s*6.683,5.341,-4.843,3.802),(s*4.097,15.881,-3.337,2.339),
              d=.853,fall=.174*s,face=motif)
        strip(p.skirt,'saffronred',(s*4.934,5.056,-5.449),(s*3.061,15.941,-3.812),
              .337,.401)
        strip(p.body,U,(s*2.877,24.732,-1.561),(-s*.634,19.563,-2.766),.737,.798)
        strip(p.body,'berryred',(s*3.132,24.591,-1.323),(-s*.337,19.146,-2.861),.679,.721)
        b=p.arms[s]
        bands(b,A,R(16.892,4.331,4.441,1.003,x+s*.587,.399,s*.203),
              R(19.217,4.133,4.628,.921,x+s*.379,.146,s*.068),
              R(23.617,3.911,4.169,.957,x-s*.213,.051))
        panel(b,A,(x+s*.671,16.704,-1.359,4.361),(x,23.561,-1.417,3.329),
              d=1.753,fall=s*.242,face=motif)
        # The open cuff turns the embroidery toward a passer-by at
        # either side of the stall, clear of the elbow seam.
        cut(b,A,R(16.704,1.311,3.912,.269,x+s*2.353,.258,s*.239),
            R(22.543,1.183,2.376,.241,x+s*1.357,-.286),
            east=motif,west=motif)
        bevel(b,'cream' if night else 'berryred',x+s*.659,16.723,.277,
              4.539,.693,4.786,.218,rz=s*11)
        bevel(p.fore[s],U,x,15.077,-.139,3.842,.779,4.033,.211)
        if night:
            for n in range(3):
                x0=x+s*(.452+.57*n)
                h=17.966+1.664*n
                bevel(b,'cream',x0,h,-2.704,.438,1.217,.391,.159,rz=6*s)
                bevel(b,U,x0,h,-2.718,1.234,.417,.394,.157,rz=-9*s)
                bevel(b,'canary',x0,h,-2.952,.361,.361,.208,.191)
    bevel(p.body,accent,0,16.044,-.229,f.waist+1.842,2.647,f.depth+1.302,.192,rz=-2)
    bevel(p.body,'lapis' if not night else 'violet',0,16.811,-.241,
          f.waist+1.926,.714,f.depth+1.394,.192,rz=1)
    bevel(p.trim,accent,-1.427,16.448,-3.431,1.784,1.781,1.417,.199,rz=11)
    for s in S:
        strip(p.trim,accent,(-1.29,16.318,-3.673),(-1.33+1.097*s,13.931 if night else 13.857,-4.391),
              .982,.862,end=(1.471,.756))
        strip(p.trim,accent,(-1.356,16.442,-3.516),(-1.377+s*2.183,16.748,-3.827),
              .967,.872,end=(1.511,1.021))
        strip(p.trim,'violet' if night else 'lapis',(-1.233,16.733,-3.958),
              (-1.327+s*2.084,16.834,-4.267),.234,.219)


def shoremist(p,f,tool):
    rustle(p,f)
    creel(p,4.217)
    h=p.head
    for n in range(6):
        r=18.319-2.819*n
        y=31.319+.879*n
        cut(h,'rush',R(y,r,r,.271*r),R(y+1.123,r-2.314,r-2.314,.241*(r-2.314)))
    bevel(h,'rush',0,31.489,.049,18.528,.567,18.511,.268)
    for n in range(4):
        y=31.729+n*1.113
        r=18.069-3.544*n
        bevel(h,'crumb' if n==0 else 'straw',0,y,.027,r,.377,r,.271)
    bevel(h,'rush',0,36.391,.014,2.837,.741,2.973,.267)
    bevel(h,'crumb',0,36.941,.011,1.688,.514,1.922,.238)
    for j in range(16):
        t=j*22.5
        strip(h,'crumb',(8.912*cos(t*pi/180),31.681,8.941*sin(t*pi/180)),
              (1.321*cos(t*pi/180),36.112,1.332*sin(t*pi/180)),.318,.339)
    for s in S:
        x=s*6.953
        charm=h.joint('shell'+str(1+s),x,31.951,-4.277)
        y=26.737-s*1.358
        strip(charm,'ruby',(x,31.921,-4.288),(x,y,-4.311),.21,.239)
        bevel(charm,'ruby',x,31.431,-4.476,1.039,.981,.917,.241,rz=35)
        for q in S:
            charm.hoop('ruby',x+q*.611,31.081,-4.676,.481,.211,.242,n=6)
        strip(charm,'ruby',(x,31.239,-4.476),(x+s*.337,29.334,-4.643),.241,.258)
        for n in range(4):
            bevel(charm,'flax' if n%2 else U,x+(n-1.5)*.286,y,-4.28,.437,
                  1.661,.638,.214,rz=(n-1.5)*21)
        strip(charm,'ruby',(x,31.418,-4.441),(x+s*.917,y+.317,-4.441),.244,.239)
        for n in range(-1,2):
            bevel(charm,U,x+.936*s+.361*n,y+.294,-4.427,.498,1.204,.649,.193,rz=16*n)
        p.motion.append((charm.name,(9,6,5),.26*s))
    x=f.shoulder
    for n in range(-5,6):
        pivot=(x,Y,-1.048)
        tool.box('saddle',x,Y+2.487,-1.028,.387,5.439,.446,rz=n*11,pivot=pivot)
        tool.box('mist' if n%2 else U,x,Y+5.577,-1.047,1.318,3.291,.436,rz=n*11,pivot=pivot)
        tool.box('gull',x,Y+7.109,-1.094,1.474,1.133,.521,rz=n*11,pivot=pivot)
        tool.box('silver' if n%2 else 'mist',x,Y+7.783-.236*abs(n%2),-1.137,
                 1.08,.711,.534,rz=n*11,pivot=pivot)
        tool.box('crust',x,Y+4.513,-1.293,.187,2.151,.217,rz=n*11,pivot=pivot)
    bevel(tool,G,x,Y,-1.391,.571,.627,.398,.199)


def pilot(p,f,tool):
    h=p.head
    bands(h,A,R(30.881,9.674,8.964,2.183,0,.106,.069),
          R(32.271,10.241,9.319,2.033,0,.162,.061),
          R(33.497,12.213,10.011,2.416,.11,.261,.05),
          R(34.474,10.679,9.379,2.354,.184,.489,.037),
          R(34.839,8.497,7.641,1.979,.317,.617,.027))
    bevel(h,F,0,31.329,0,10.854,.683,9.692,.247,rz=4)
    for n in range(-4,5):
        x=1.238*n
        bevel(h,'deep',x,33.828+.046*n-.023*x*x,-4.647+.059*x*x,
              1.361,1.637,1.133,.213,ry=-9*n,rz=4)
    bevel(h,'deep',0,30.914,-4.121,9.464,.619,3.471,.239,rz=4,rx=-6)
    bevel(h,F,0,30.858,-5.633,9.017,.293,.696,.232,rz=4)
    bevel(h,G,0,33.616,-5.336,1.653,1.637,.783,.181,rz=4)
    bevel(h,'marigold',0,33.691,-5.766,1.134,1.028,.269,.173,rz=4)
    bevel(h,G,0,31.569,-5.079,1.137,1.191,.641,.179,rz=4)
    skirt(p,f,A,5.463,14.821,8.744,folds=8,edge=G)
    belt(p,f,'saddle',B,0,1.465,angle=-7)
    panel(p.body,A,(-.493,15.924,-2.834,6.037),(0,22.283,-2.763,7.044),d=1.137)
    strip(p.body,F,(-.913,23.413,-3.222),(.913,20.81,-3.517),.457,.621)
    strip(p.body,A,(-.719,23.319,-3.197),(1.223,20.749,-3.51),1.538,.591)
    strip(p.body,'deep',(-.613,23.687,-3.479),(1.292,20.783,-3.905),.727,.643)
    strip(p.body,'saddle',(-4.075,16.421,-2.997),(4.773,14.616,-3.373),.743,.541)
    for n in range(4):
        bevel(p.body,'gear',1.174+n*.866,15.376-n*.187,-3.677,.379,.591,.339,.179,rz=-13)
    for s in S:
        panel(p.body,A,(s*.913,20.216,-3.264,1.641),(s*2.749,24.127,-2.661,2.794),
              d=.881,fall=.261*s)
        strip(p.body,F,(s*3.998,24.117,-2.997),(s*3.124,22.879,-3.306),.289,.497)
        strip(p.body,F,(s*3.143,22.918,-3.312),(s*3.864,22.219,-3.339),.291,.461)
        strip(p.body,F,(s*3.878,22.257,-3.327),(s*.707,20.047,-3.964),.319,.452)
        for k in range(4):
            bevel(p.trim,G,s*(1.893-.061*k),13.047+2.171*k,-3.864,.771,.824,.549,.114)
        strip(p.pack,'straw',(s*1.577,24.637,5.669),(s*5.631,25.899,6.143),1.153,1.637)
        strip(p.pack,'saddle',(s*2.173,25.593,6.168),(s*5.128,24.426,5.989),1.013,1.418)
        a=p.pack
        # Coils rise behind the shoulders. Red-tipped cork markers
        # hang at staggered levels from doubled lines.
        for n in range(3):
            a.hoop(('straw','flax','straw')[n],s*(4.147+.178*n),19.248+.272*n,5.29+n*1.113,
                   5.361-.433*n,1.107,1.494,n=14)
        for n in range(2):
            a.hoop('straw' if n else 'flax',s*(4.946-.297*n),19.231+.288*n,
                   5.147+n*.992,4.139-n*1.057,1.319,1.455,n=13)
        a.hoop('straw',s*5.467,24.478,6.149,1.71,1.027,1.511,n=10)
        strip(a,'flax',(s*3.913,24.977,4.881),(s*6.576,23.613,5.113),.596,.723)
        for n in range(7):
            theta=n*.877+.236
            u,v=s*(4.351+5.143*cos(theta)),19.494+5.139*sin(theta)
            bevel(a,'flax',u,v,5.018,1.542,.91,1.397,.189,rz=s*n*51)
        for n in range(2):
            x0=s*(8.594+n*1.339)
            base=17.591+2.476*n
            strip(a,'straw',(s*(4.392+n*1.647),25.911,5.741),
                  (x0,base+2.973,4.374),.677,.813)
            for j in range(3):
                bevel(a,C if j==1 else U,x0,base+j*1.171,4.377,
                      2.147,1.278,2.379,.211,rz=-s*11)
        strip(p.body,'suede',(s*3.687,24.231,-2.294),(s*4.179,17.812,-2.434),.801,.827)
    x=f.shoulder
    strip(tool,'marigold',(x,Y+.491,-1.131),(x,Y-2.977,-1.158),.483,.527)
    bevel(tool,G,x,Y-2.717,-1.133,6.163,.498,.682,.197)
    for s in S:
        u=x+s*2.916
        brass(tool,u,Y-2.717,-1.137,.417,.198)
        pan=tool.joint('balance_'+str(s+1),u,Y-2.717,-1.137)
        for k in (-1,0,1):
            strip(pan,G,(u,Y-2.796,-1.149),(u+k*1.104,Y-5.517,-1.114 if k else -.074),
                  .211,.219)
        cut(pan,'marigold',R(Y-6.184,1.843,1.697,.419,u,-1.074),
            R(Y-5.411,2.791,2.716,.562,u,-1.079))
        bevel(pan,G,u,Y-5.444,-1.079,2.921,.329,2.873,.187)


def diver(p,f,tool):
    rustle(p,f,True)
    h=p.head
    cap(h,'ruby',31.198,10.584,9.893,3.587,-9)
    bevel(h,C,-.393,31.964,.077,10.882,1.249,10.109,.239,rz=6)
    bevel(h,'ruby',-.611,34.148,-3.836,1.814,2.139,2.037,.211,rz=-11)
    strip(h,'ruby',(-.877,34.247,-3.987),(.857,36.421,-3.029),.854,1.713,
          end=(1.681,1.619))
    strip(h,C,(.197,35.124,-4.491),(.758,36.259,-3.748),.391,.461)
    strip(h,'suede',(-4.719,31.581,-2.773),(-2.927,31.926,-4.496),.659,.763)
    strip(h,'suede',(4.688,32.473,-2.613),(2.926,32.316,-4.498),.721,.747)
    strip(h,G,(-1.196,32.114,-5.091),(1.076,32.441,-5.113),.378,.519)
    for s in S:
        # Twin folded loops over the knot, swept back against the scarf.
        strip(h,'ruby',(-.611,34.249,-3.554),(-.619+s*4.299,34.439+s*.286,-2.164),
              1.327,1.883,end=(2.941,3.316))
        strip(h,C,(-.614,34.016,-4.073),(-.612+s*4.039,34.173+s*.387,-3.738),
              .361,.442,end=(.769,.433))
        strip(h,'ruby',(-.558,34.413,-4.243),(-.622+s*4.047,35.141+s*.343,-3.347),
              .409,.514,end=(.771,.682))
        strip(h,'ruby',(-.671+s*3.812,34.026,-2.819),
              (-.322+s*5.197,30.157+s*.947,.118),1.517,1.396,end=(1.196,2.819))
        x=s*1.677-.096
        y=32.136+s*.214
        bevel(h,'suede',x,y,-4.561,3.236,1.137,3.114,.273,rx=90)
        bevel(h,'lapis',x,y,-5.151,2.534,.661,2.523,.272,rx=90)
        h.hoop(G,x,y,-5.338,1.393,.396,.694,n=8,start=22.5,stop=382.5)
        h.box('gull',x-.236,y-.297,-5.491,1.512,.714,.189,rz=17)
        h.box(W,x+.596,y+.314,-5.531,.354,1.014,.179,rz=-37)
        a=p.arms[s]
        for k in range(2 if s==1 else 1):
            u=s*(f.shoulder+1.164*k+.361)
            y=23.472+.974*k
            z=-2.469+2.681*k
            bands(a,'sedge',R(y-1.538,1.376,1.416,.312,u,z),
                  R(y-.661,2.973,3.121,.741,u,z),R(y+.497,3.138,3.182,.788,u,z),
                  R(y+1.582,1.491,1.429,.362,u,z))
            bevel(a,'flax',u,y,z,3.265,.288,3.356,.253,rz=31)
            bevel(a,'straw',u,y,z,.271,3.237,3.337,.201,rz=34)
            bevel(a,'flax',u,y,z,3.206,3.206,.298,.219,rx=19)
            bevel(a,'flax',u,y,z-1.632,.593,.539,.353,.198,rz=27)
            a.box(W,u+.536,y+.717,z-1.409,.436,.516,.264)
    pot(p.pack)
    lamp(tool,-f.shoulder)
    p.motion.append(('bait',(14,6,5),.12))


def pot(a):
    # Open cage on the far shoulder. Both the upper and lower races
    # are carried all the way around the pot so the crabs show through.
    x=-5.691
    z=7.193
    for n in range(6):
        r=.519*(n-2.5)**2
        bevel(a,'lapis',x,13.748+2.791*n,z,11.612-r,.504,7.071-.358*r,.231)
    for s in S:
        for n in range(-2,3):
            u=x+n*2.255
            t=z+s*(3.464-.223*n*n)
            strip(a,'lapis',(u,16.352,t),(u,24.887,t),.471,.523)
            for q in S:
                strip(a,'lapis',(u,20.623+q*4.191,t),(x+n*1.734,20.638+q*7.106,
                      t-.741*s),.544,.586)
        for k in range(3):
            strip(a,'lapis',(x+s*5.681,16.397,z+1.583*(k-1)),
                  (x+s*5.694,24.938,z+1.585*(k-1)),.471,.619)
    for y,width in ((13.671,8.793),(21.96,11.939),(27.781,8.872)):
        bevel(a,'straw',x,y,z,width,.691,7.141,.216)
        for n in range(5):
            x0=x+(n-2)*width*.174
            bevel(a,'flax',x0,y,z-3.411+.116*(n-2)**2,.473,.937,.471,.173,rz=-17)
    for j in range(2):
        u=x-1.437+2.718*j
        v=23.193-5.923*j
        bevel(a,'pepper',u,v,z,5.357,2.043,4.711,.257,rz=11-j*14)
        for s in S:
            bevel(a,'saffronred',u+s*2.611,v+.664,z-.961,1.766,1.713,2.684,.173,rz=s*31)
            a.box(I,u+s*.934,v+.384,z-2.401,.439,.566,.416)
    a.hoop('straw',x,27.787,z,1.037,.561,.724,n=8)


def lamp(tool,x):
    b=tool.joint('bait',x,Y,-1.178)
    z=-1.194
    b.box(G,x,Y,z,3.413,.439,.553)
    b.box(G,x,Y-2.553,z,3.482,.384,.549)
    bevel(b,'cream',x,Y-5.594,z,3.319,3.889,3.256,.174)
    for s in S:
        b.box(G,x+s*1.537,Y-1.261,z,.434,2.821,.513)
        for k in (-1,1):
            # Pale panes are separated by one fine muntin on each face.
            b.box('white',x+.676*k,Y-5.672,z+s*1.664,1.136,2.577,.169)
            b.box('white',x+s*1.644,Y-5.591,z+.661*k,.196,2.637,1.138)
            bevel(b,M,x+s*1.599,Y-5.599,z+k*1.602,.344,3.791,.359,.196)
        b.box('canary',x,Y-5.584,z+1.672*s,.231,3.633,.281)
        b.box('canary',x+s*1.671,Y-5.595,z,.291,3.632,.237)
        bevel(b,G,x,Y-5.618+1.664*s,z,3.852,.547,3.847,.177)
        bevel(b,'marigold',x,Y-5.613+s*1.993,z,4.193,.421,4.198,.176)
    bevel(b,M,x,Y-5.658,z,3.791,.161,3.801,.179)
    cut(b,'canary',R(Y-3.593,4.153,4.171,.881,x,z),R(Y-2.861,1.456,1.397,.293,x,z))
    bevel(b,G,x,Y-2.771,z,1.138,.747,1.171,.194)
    bevel(b,M,x,Y-7.978,z,3.611,.521,3.563,.164)


def wharf(p,f,*,rain=False):
    side=-1 if f.v==3 else 1
    x=side*f.shoulder
    tool=p.grip[side].joint('carried_net',x,Y,-.24)
    if f.v==0:oilskins(p,f,tool,rain=rain)
    else:(shoremist,pilot,diver)[f.v-1](p,f,tool)
    a=p.grip[-side].joint('cod',-x,Y-.3,-1.06)
    cargo(p,a,f.v,x)
    fixed_grip(tool,x,-1.084,f.palm)
    fixed_grip(a,-x,-1.274 if f.v==1 else -1.061,f.palm)
    embroidery(p,f,rain)
    p.motion.append(('cod',((9,13,5),(6,18,9),(3,4,4),(8,14,12))[f.v],.23+f.v*.13))
