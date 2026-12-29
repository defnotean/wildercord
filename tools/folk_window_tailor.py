"""Upper garments, rolled sleeves, gauntlets and the hands inside them."""
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import (A,F,H,S,G,U,B,D,PALM,panel,
    BREAD,CLOTH,TEA,IRON,HORSE,INK,FISH,CASH,MUSIC,READER,LUNCH,DANCER,ROWER,BLOOMS,PORTER)


def torso(p,f):
    j=f.job
    a=p.body
    ink=(U,A,U,A,A,A,U,A,U,A,A,A,U,A,A)[j]
    w=f.chest
    n=f.neck
    y=f.band
    d=f.deep
    waist=f.waist
    # Separate thickness and width at each seam. A loose linen shirt
    # blouses over the belt, a formal gown follows the line of the stays.
    extra=.486 if j in (BREAD,TEA,FISH,LUNCH,MUSIC) else .13
    bottom=19.383 if j==DANCER and f.girl else y
    if bottom!=y:
        bands(a,H,R(14.192,f.hip,4.211,.771),
              R(y+.413,waist,3.624,.717),R(20.726,5.602,4.177,.814),north='shell_light')
    else:
        cut(a,ink,R(12.797,f.hip,f.depth+.323,.189*f.depth),
            R(y+.129,waist+.17,f.depth,.201*f.depth))
    def r(h,width,deep,z=0):return R(h,width,deep,.209*deep,0,z)
    if j in (BREAD,IRON,CASH):
        # A rounded shirt rolls in above the band. Bias the fullness
        # rearward so wrists still reach a crowded counter cleanly.
        bust=21.467 if j==CASH else 20.743
        belly=.453 if j==BREAD else .187
        bands(a,ink,r(bottom-.176,waist+.126,f.depth),
              r(bottom+.744,waist+belly,f.depth+.17,-.016),
              r((bust+bottom)*.497,w+.632,d+.32,.012),
              r(bust,w+.851,d+.396,-.078),
              r(22.921,w+.576,d*.969,.017),
              r(24.066,w*.957,d*.892,.117),
              r(24.718,w*.691,d*.701,.087),r(25.174,n+.747,n+.776),
              north='loft' if ink==U else None)
    else:
        bands(a,ink,r(bottom-.176,waist+.23,f.depth),
              r(bottom+.866,waist+extra,f.depth+.213,-.039),
              r(21.403,w,d,-.139),r(23.218,w+.618,d*.962),
              r(24.423,w*.858,d*.868),r(25.087,n+.764,n+.751),
              north='loft' if ink==U else None)
    if j!=ROWER:
        collar(p,f,ink)
    if j==DANCER and f.girl:
        bevel(a,'berryred',0,19.674,-.128,5.659,.589,4.367,.192)
        a.box(G,0,19.579,-2.356,3.966,.161,.174)
        bevel(a,F,-2.673,20.439,-1.431,1.134,1.241,1.199,.229,rz=-19)
    if j in (HORSE,FISH,MUSIC,LUNCH,BLOOMS):
        vest(p,f)
    if j in (PORTER,INK,READER,IRON):
        # Opposed coat fronts, over a short visible glimpse of the shirt.
        for s in S:
            x=s*(waist*.312)
            panel(a,A,(x,y+.058,-f.depth*.498,waist*.408),
                  (s*w*.284,23.637,-d*.48,w*.415),d=.646,fall=.114*s)
            strip(a,'lap' if j!=IRON else D,(x*.411,y+.127,-f.depth*.5-.298),
                  (s*w*.14,23.523,-d*.5-.207),.284,.227)
        if f.girl:
            for k in range(3):
                bevel(a,G,1.138,y+1.341+k*1.486,-f.depth*.5-.417-k*.081,.401,.461,.299)
    if f.girl and j in (TEA,IRON,HORSE,FISH,ROWER,LUNCH):
        # A pair of waist darts hand stitched from the front of the belt.
        for s in S:
            strip(a,ink,(s*waist*.214,y+.103,-f.depth*.51),(s*w*.274,21.377,-d*.526),.308,.276)


def collar(p,f,ink):
    j=f.job
    b=p.body
    plunging=j in (CLOTH,DANCER,CASH)
    y=21.964 if plunging else 22.746
    w=f.neck*(1.017 if plunging else .659)
    depth=-f.deep*.5
    cap=-f.neck*.5-.164
    cut(b,H,R(y,.269,.352,.067,0,depth-.213),R(25.097,w*1.712,.764,.102,0,cap),
        north='shell_light')
    for s in S:
        color=ink if j in (LUNCH,FISH,MUSIC,BREAD) else F
        strip(b,color,(s*.234,y+.112,depth-.366),(s*w,24.839,cap-.294),
              .698 if plunging else .981,.416,end=(1.07,.649))
        if plunging:
            strip(b,G if j==CLOTH else 'berryred' if j==DANCER else 'grape',
                (s*.524,y+.014,depth-.641),(s*(w+.346),24.576,cap-.517),.178,.217)
            strip(b,G,(s*.099,23.291,depth-.487),(s*(w*.817),24.863,cap-.503),.201,.194)
            bevel(b,G,s*(w*.441),24.046,-f.deep*.455-.234,.338,.339,.271)
    if plunging:
        bevel(b,G,0,23.286,depth-.617,.768,.703,.448,.231,rz=38)
        b.box('ruby' if j!=CASH else 'gem',0,23.286,depth-.887,.371,.397,.189,rz=38)


def vest(p,f):
    a=p.body
    j=f.job
    outer=A if j in (MUSIC,FISH,HORSE) else U if j==LUNCH else 'bay'
    inner=U if j!=LUNCH else 'berryred'
    for s in S:
        x=s*f.waist*.387
        z=-f.depth*.463
        panel(a,outer,(x,f.band+.057,z,1.622),(s*f.chest*.401,23.999,-f.deep*.427,1.917),
              d=1.281,fall=-s*.127)
        strip(a,outer,(s*f.chest*.374,23.679,-f.deep*.398),
              (s*f.chest*.322,24.36,f.deep*.339),1.638,1.166)
        strip(a,outer,(s*f.chest*.297,24.306,f.deep*.369),(x,f.band,f.depth*.434),1.451,1.221)
        strip(a,B,(s*(abs(x)-.881),f.band+.052,z-.431),
              (s*(f.chest*.401-.883),23.96,-f.deep*.481),.202,.317)
    if j in (HORSE,LUNCH):
        panel(a,inner,(0,f.band,-f.depth*.508,3.862),
              (0,22.812,-f.deep*.523,3.916),d=.491)
        for k in range(3):
            a.box(B,.068,18.764+k*1.181,-f.depth*.5-.513,.357,.331,.362,rz=28)


def sleeves(p,f):
    for s,suffix in ((1,'right'),(-1,'left')):
        j=f.job
        arm=p.arms[s]
        wrist=p.fore[s]
        x=s*f.shoulder
        palm=f.palm
        d=(4.384,1.829,2.153,4.539,2.437,2.309,2.648,2.939,2.019,2.019,
           1.928,1.781,3.754,2.141,1.974)[j]
        def section(y,q,z=0):
            return R(y,q,q*1.052,.209*q,x,z)
        bands(arm,H,section(17.638,d*.806),section(20.026,d),section(22.836,d*1.078),
              R(24.194,d*.719,d*.772,d*.172,x-.293*s,.061),north='shell_light')
        hand(p,f,s,suffix,d)
        if j in (DANCER,CLOTH,CASH,INK,PORTER):
            mantle(p,f,s,d)
        else:
            linen(p,f,s,d)
        if j==IRON:
            cut(wrist,D,section(14.386,3.917,-.169),section(17.987,4.887,-.051))
            bevel(wrist,B,x,14.667,-.126,4.081,.542,4.289,.203)
            bevel(wrist,B,x,17.686,-.048,4.937,.607,5.181,.217)
            for k in range(2):
                bevel(wrist,'suede',x,15.404+1.426*k,-.108,4.204+.241*k,.293,4.411+.26*k,.197)
        if j==ROWER and s>0:tattoo(p,f)
        if j in (CASH,DANCER,CLOTH):
            for k in range(2 if j!=CLOTH else 1):
                w=2.336*palm+k*.081
                bevel(wrist,G,x,14.514+.557*k,-.184,w,.431,w+.23,.228,rz=-s*(4+k))
                bevel(wrist,'marigold',x,14.369+.557*k,-.192,w+.043,.106,w+.281,.219,rz=-s*(4+k))


def hand(p,f,s,suffix,d):
    wrist=p.fore[s]
    palm=f.palm
    x=s*f.shoulder
    def r(y,q,z):return R(y,q,q*1.076,.218*q,x,z)
    bands(wrist,H,r(PALM+.172,palm*1.438,-.231),r(15.382,palm*1.587,-.137),
          r(17.257,d*.968,-.042),r(18.987,d*.812,.046),north='shell_light')
    cut(wrist,H,r(PALM-.871*palm,1.826*palm,-.193),r(PALM+.951*palm,1.972*palm,-.188),
        north='shell_light')
    fingers=p.rig.joints['static_fingers_'+suffix]
    # The live acting pass takes over these joints with a pinch, grasp or
    # open palm. Leave the supporting palm on the forearm in both passes.
    for i in range(4):
        x0=x+s*(i-1.522)*.454*palm
        y=PALM-.139*palm+(.139 if i in (1,2) else 0)
        bevel(fingers,H,x0,y,-.99*palm,.462*palm,1.23*palm,.686*palm,.208,rx=18)
        bevel(fingers,H,x0,y-.613*palm,-.639*palm,.433*palm,.579*palm,.677*palm,.172,rx=33)
    strip(fingers,H,(x-s*.816*palm,PALM+.563*palm,-.483),
          (x-s*.91*palm,PALM-.075*palm,-1.173*palm),.544*palm,.701*palm)


def linen(p,f,s,d):
    j=f.job
    a=p.arms[s]
    x=s*f.shoulder
    w=d+(1.974 if j in (BREAD,IRON) else 1.62 if f.stocky else 1.235)
    y=20.089 if j in (BREAD,FISH,ROWER,IRON,READER) else 18.718
    def r(h,width,off=0,slant=0):
        return R(h,width,width*1.089,.196*width,x-s*off,.061,s*slant)
    if j in (BREAD,IRON):
        bands(a,U,r(y-.631,w*.891),r(y+.471,w*1.068,-.113,-.09),
              r(21.369,w*1.092,-.217,-.11),r(22.861,w*1.019,-.197,-.142),
              r(24.097,w*.936,.047,-.147),r(24.953,w*.81,.373,-.149),
              r(25.468,w*.541,.742,-.157),north='loft')
        # Roll away from the crook of the arm. The forearm itself
        # transitions from a full elbow to the working wrist.
        b=p.fore[s]
        def wrist(y,q):return R(y,q,q*1.041,q*.237,x,-.079)
        bands(b,H,wrist(14.61,2.37),wrist(15.873,d*.864),
              wrist(17.593,d*1.069),wrist(18.726,d*.894),north='shell_light')
    else:
        bands(a,U,r(y-.489,w*.89),r(y+.644,w*1.106,.061,-.03),
              r(22.49,w*1.047,.203),r(23.98,w*.974,.467),r(24.861,w*.696,.777,-.139),
              north='loft')
    roll='flax' if j in (BREAD,READER,MUSIC,TEA) else U
    bevel(a,roll,x,y+.273,-.017,w*1.14,1.071,w*1.219,.237,rz=s*9)
    bevel(a,'wash',x,y-.217,-.066,w*1.156,.214,w*1.23,.239,rz=s*9)
    bevel(a,U,x,y-.571,-.018,w*1.122,.723,w*1.193,.217,rz=-s*2,north='loft')
    strip(a,roll,(x+s*w*.351,y-.495,-.393*w),(x+s*w*.422,y+1.379,-.334*w),.78,.663)
    if j==TEA:
        bevel(a,'bay',x,y+.526,.033,w*1.141,.492,w*1.241,.217,rz=s*9)
        a.box(G,x+s*.882,y+.626,-.597*w,.227,.231,.207,rz=s*9)
    if j in (READER,TEA,BLOOMS,HORSE):
        ink=A if j!=BLOOMS else U
        cut(a,ink,r(22.03,w*1.183,.184,-.251),
            r(24.681,w*.92,.688,-.217),north='wool' if ink==A else 'loft')
    if j==ROWER:
        for i in range(2):
            w0=w*1.079+.286*i
            bevel(a,A,x-s*(.297 if not i else .119),23.369-i*2.126,.077,w0,1.043,w0*1.071,.238,
                 rz=-s*(8-i*6))


def mantle(p,f,s,d):
    j=f.job
    a=p.arms[s]
    x=s*f.shoulder
    w=d+(1.264 if j!=CASH else 1.768)
    def r(y,width,offset=0,z=.053):
        return R(y,width,width*1.061,.183*width,x+s*offset,z)
    if j==DANCER and f.girl:
        bevel(a,'berryred',x,22.774,.012,2.152,.714,2.31,.214,rz=-s*7)
        cut(a,A,r(18.109,w*1.217),r(22.347,2.269))
    else:
        bands(a,A,r(18.024,w*.943),r(21.492,w*1.164),r(23.681,w*.959,-.138),
              r(24.495,w*.76,-.481))
    if j==CASH:
        damask(p,f,s,w)
        return
    if j==INK:
        bevel(a,F,x-s*.317,22.729,.12,w*1.20,1.921,w*1.338,.178,rz=-s*14)
        bevel(a,G,x-s*.244,22.077,.103,w*1.242,.286,w*1.359,.171,rz=-s*14)
    a=p.fore[s]
    y=15.071 if j in (PORTER,INK) else 15.756
    width=w*(1.054 if j==PORTER else 1.484 if j==CLOTH else 1.314)
    shift=(.197 if j==PORTER else .782)
    bands(a,A,r(y-.333,width*.939,shift),r(y+.431,width,shift),
          r(18.968,w*.943),north='wool')
    cuff=U if j==CLOTH else G
    bevel(a,cuff,x+s*shift,y-.158,.08,width*1.049,.636,width*1.101,.176,rz=s*4)
    bevel(a,'wash' if j==CLOTH else F,x+s*shift,y+.344,.093,width*1.068,.387,width*1.122,.179,rz=s*4)
    if j==PORTER:
        bevel(p.arms[s],G,x,21.266,.118,w*1.166,.631,w*1.207,.197,rz=-s*7)
        return
    if j in (DANCER,CLOTH):
        # The outside of the bell overhangs the elbow, opening toward
        # the wrist so the cuff never covers a working hand.
        cut(a,U if j==CLOTH else A,
            R(y-1.017,1.127,width*.617,.216,x+s*(shift+width*.409),.148,s*.583),
            R(18.381,1.439,w*.872,.299,x+s*w*.417,.159))
        strip(a,cuff,(x+s*(shift+width*.418),y-.721,-width*.411),
              (x+s*(shift+width*.506),y+1.123,-width*.371),.547,.542)


def damask(p,f,s,w):
    """Curved shoulder cloth and bell cuffs with a visible dark lining.
    Turn the gold embroidery around the seam, leaving the wrist open."""
    x=s*f.shoulder
    a=p.arms[s]
    def r(y,q,c,z=.149,angle=-.18):
        return R(y,q,q*1.137,.239*q,x+s*c,z,s*angle)
    bands(a,[G,'grape',A,F],r(20.988,w*1.292,.364),
          r(21.447,w*1.291,.306),r(21.863,w*1.223,.147),
          r(23.773,w*1.107,-.119),r(24.831,w*.759,-.633))
    for k in range(3):
        a.box(G,x+s*(1.493-k*.987),22.117+.237*k,-2.931+.133*abs(1-k),
              .381,.331,.251,rz=27*s)
    fore=p.fore[s]
    if s>0:
        # The broad outside pleat falls clear of the bracelet hand.
        low=15.417
        width=6.37
    else:
        low=16.213
        width=5.864
    bands(fore,['grape',A],r(low,width,.709,.161,-.074),
          r(low+.731,width*1.031,.737),r(18.991,w*1.046,.214))
    bevel(fore,'grape',x+s*.713,low-.124,.132,width*.944,.337,width*1.056,.221,rz=-s*4)
    bevel(fore,G,x+s*.734,low+.449,.117,width*1.043,.323,width*1.211,.221,rz=-s*5)
    bevel(fore,'marigold',x+s*.751,low+1.192,.098,width*1.008,.726,width*1.174,.222,rz=-s*6)
    for k in range(4):
        fore.box(G,x+s*(2.317-k*1.104),low+1.137+.103*k,-width*.559+.071*(k-2)**2,
                 .511,.546,.281,rz=45)
    panel(fore,A,(x+s*3.633,low-2.717,.472,1.281),(x+s*2.741,19.033,.034,1.763),
          d=4.123,fall=-s*.31)
    strip(fore,G,(x+s*4.033,low-2.638,-1.711),(x+s*3.844,low+.604,-2.436),.291,.396)
    strip(fore,'marigold',(x+s*3.643,low-2.401,-1.763),(x+s*3.222,low+.887,-2.776),.669,.481)


def tattoo(p,f):
    a=p.fore[1]
    x=f.shoulder
    z=-1.629
    ink='lap'
    a.hoop(ink,x,17.362,z-.122,.292,.181,.257,n=7)
    a.beam(ink,(x,17.114,z-.162),(x,15.139,z+.197),.214,.256)
    a.beam(ink,(x-.662,16.703,z-.096),(x+.658,16.703,z-.096),.211,.212)
    for s in S:
        a.beam(ink,(x,15.106,z+.211),(x+.679*s,15.417,z+.077),.233,.23)
        a.box(ink,x+.753*s,15.612,z+.071,.273,.612,.241,rz=27*s)
