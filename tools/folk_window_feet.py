"""Separate thigh, shin and sole blocks for each trade."""
from carving import ring as R,cut,bands,bevel
from folk_window_cut import (A,F,G,H,X,L,B,D,
    BREAD,CLOTH,TEA,IRON,HORSE,INK,FISH,CASH,MUSIC,READER,LUNCH,DANCER,ROWER,BLOOMS,PORTER)

# Width at tops of boots, cuff at the knee, trouser fabric, length of the toe.
LEGS=(
    (3.572,4.128,'suede',5.318),(2.08,6.821,'berryred',3.943),
    (2.37,4.379,D,4.322),(3.861,4.717,D,5.827),
    (2.96,4.41,'cocoa',4.957),(2.429,5.91,'lap',4.439),
    (2.504,6.228,A,4.817),(2.71,5.746,'grape',4.164),
    (2.62,5.643,D,4.371),(2.17,6.628,D,4.324),
    (2.17,6.971,'seaweed',4.569),(1.886,6.684,F,3.868),
    (3.317,6.184,'lap',5.198),(2.298,4.13,'bay',4.132),(2.229,5.126,'lap',4.749),
)


def shoes(p,f):
    j=f.job
    ankle,hem,ink,tip=LEGS[j]
    for s,suffix in ((1,'right'),(-1,'left')):
        x=s*X
        b=p.rig.joints['shin_'+suffix]
        a=p.legs[s]
        foot=p.rig.joints['foot_'+suffix]
        stage=j==DANCER and f.girl
        # Under a full dress keep a narrow stocking around the animated
        # ankle. Elsewhere each pressed front seam follows the thigh.
        bare=j in (LUNCH,FISH) or stage
        width=ankle*(.92 if bare else 1.08)
        def r(y,w,z=0):return R(y,w,w*1.096,.201*w,x,z)
        if f.full and not stage and j!=READER:
            # Inside a closed dress only the ankle is exposed. Avoid a
            # false knee projecting past the fabric during a deep bow.
            bands(b,D,r(1.161,width*.881),r(2.394,width*.916),r(3.796,width*.729,.084))
        else:
            bands(b,H if bare else D,r(1.161,width*.884),r(2.391,width*.916),
                  r(5.673,width*1.123,-.044),r(7.37,width))
        if not f.full or stage or j==READER:
            pants=H if stage else ink
            h=6.941 if stage else hem
            inside=width*1.174
            outside=width*(1.235 if f.stocky else 1.491)
            if j in (LUNCH,FISH):outside*=1.289
            if j in (BREAD,IRON):
                # Keep slack at the side of the breeches. Above the
                # turned knee the apron already covers the front.
                def thigh(y,w,z,slack):return R(y,w,w*slack,.196*w,x,z)
                bands(a,pants,thigh(6.481,inside,.453,.907),thigh(8.357,outside,.47,.917),
                      thigh(12.532,outside*1.136,.306,1),thigh(15.079,4.553,.142,1.072))
            else:
                bands(a,pants,r(max(6.481,h-.038),inside),r(8.214,outside,-.066),
                      r(12.537,outside*1.016),r(15.072,min(4.113,outside*.914)))
            if h<6.633:
                if j in (BREAD,IRON):
                    bands(b,pants,r(h,inside*.936,.093),r(h+.711,inside*.989,.219),
                          r(7.383,outside*.878,.353))
                else:
                    bands(b,pants,r(h,inside*.988),r(h+.711,inside*1.114),r(7.581,outside*.947))
            if j in (FISH,LUNCH,ROWER,HORSE,PORTER):
                q=b if h<6.633 else a
                w=outside*1.072
                y=h+.539
                cuff='wash' if j==ROWER else L if j==PORTER else ink
                bevel(q,cuff,x,y,-.018,w,1.337,w*.998,.151,rz=s*3)
                bevel(q,D if j==HORSE else cuff,x,y-.506,-.028,w+.072,.434,w*1.002,.152,rz=s*4)
                if j==FISH and s>0:patch(a,x,outside)
                if j==PORTER:
                    bevel(b,D,x,4.638,-.006,3.066,2.616,3.167,.192)
                    bevel(b,L,x,5.639,-.061,3.678,1.179,3.739,.199,rz=4)
                    bevel(b,B,x,3.984,-.026,3.318,.478,3.376,.162,rz=-4)
                    b.box(G,x+.494,3.946,-1.674,.671,.58,.298,rz=-4)
                if j==LUNCH:
                    bevel(b,'flax',x,3.149,-.016,2.231,1.849,2.44,.153)
                    bevel(b,'linen',x,3.918,-.039,2.431,.437,2.739,.161,rz=s*3)
        if stage:
            slipper(foot,b,x)
            continue
        w=ankle*(1.313 if f.stocky else 1.344)
        if j in (LUNCH,PORTER):w*=1.035
        def sole(y,scale,t,front):
            return R(y,w*scale,t,.114*w,x,front)
        hide='suede' if j in (BREAD,HORSE,ROWER,CASH) else 'cocoa'
        bands(foot,['stout',hide,hide],sole(0,1,tip,-.626),sole(.432,1.014,tip+.021,-.616),
              sole(1.263,.948,tip*.927,-.631),sole(1.783,.849,tip*.845,-.533))
        cut(foot,D,sole(1.276,.868,tip*.696,-.267),sole(2.341,.716,tip*.564,-.071))
        foot.box('stout',x,.434,-tip*.5-.589,w*.764,.21,.193)
        if j in (FISH,HORSE,PORTER,LUNCH,MUSIC,READER):
            bevel(b,D,x,2.213,-.016,w*.961,1.646,w,.151)
            bevel(b,L if j==READER else 'lock',x,2.812,-.117,w+.207,.719,w+.191,.177,rz=s*7)
            foot.box(L,x,1.743,-1.567,w*.726,.324,.61,rx=-22)
        if f.girl and j in (CLOTH,CASH,TEA,INK,BLOOMS):
            foot.box(G,x,1.602,-1.963,.719,.411,.313,rz=19)


def patch(a,x,w):
    z=-w*.55
    bevel(a,'lock',x+.137,8.366,z,2.453,2.947,.439,.109,rz=-7)
    for t in (-1,1):
        a.box('wash',x+.976*t,8.314,z-.273,.143,2.534,.124,rz=-7)
        a.box('wash',x+.124*t,8.37+1.156*t,z-.271,2.013,.117,.123,rz=-7)
    a.box('wash',x+.087,8.379,z-.254,2.092,.117,.12,rz=-7)


def slipper(b,shin,x):
    # Short stacked heel, open arch and satin tie over the instep.
    bevel(b,'berryred',x,.439,1.172,1.596,.877,1.438,.172)
    bevel(b,'stout',x,.103,1.172,1.619,.206,1.457,.171)
    bevel(b,A,x,.796,-.196,2.217,.521,3.612,.159,rx=17)
    bevel(b,A,x,.405,-1.421,2.379,.729,2.264,.221)
    bevel(b,H,x,1.029,-.912,1.962,1.041,2.39,.213,rx=19)
    bevel(b,A,x,.786,-1.891,2.246,.691,1.191,.184,rx=9)
    bevel(b,G,x,1.21,-1.237,2.298,.298,.717,.176,rx=18)
    bevel(shin,G,x,2.079,-.092,2.087,.407,2.173,.182,rz=8)
    b.box(G,x,1.371,-1.841,.667,.419,.327,rz=25)
