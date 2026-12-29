"""Face planes, expressions and the separate coils, knots and plaits.

Leave eyelids, lips, brows and the resting irises on the replaceable
joints. Spectacles and the jeweler's lens stay attached to the skull.
"""
from math import sin,cos,radians
from carving import ring as R,cut,bands,bevel,strip
from sect_anatomy import swatch
from folk_window_cut import H,K,E,F,G,S
from folk_window_head import lock,coil
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)

# Cheekbone span, chin span and height, brow, eye opening, mouth, corner.
SHAPES=(
    (6.463,4.439,25.619,-5,1.223,1.812,.277),
    (7.658,5.217,25.133,9,.572,1.981,-.113),
    (7.518,5.457,25.067,6,.916,2.694,.33),
    (6.317,4.406,25.581,-9,1.235,1.694,.19),
    (7.266,5.118,25.211,-8,1.027,2.29,.342),
    (6.193,4.339,25.344,3,.893,1.824,.149),
    (7.384,5.463,25.178,9,.836,2.487,.291),
    (6.287,4.447,25.512,-3,1.083,1.718,.18),
    (6.872,4.729,25.379,4,.877,1.726,.241),
    (6.913,4.796,25.294,-5,.951,2.518,.327),
    (6.327,4.287,25.61,13,.847,1.892,.147),
    (7.061,4.773,25.137,-9,1.087,1.824,.146),
    (6.626,4.936,25.329,16,.827,1.639,-.114),
    (6.131,4.092,25.604,-14,1.178,1.987,.203),
    (7.031,4.938,25.331,-5,1.092,2.236,.324),
    (6.192,4.528,25.587,2,.742,1.947,.139),
)


def portrait(p,f):
    j=f.job
    h=p.head
    # Paint the chin as a continuation of the cheek, not an outline.
    swatch(p,'cheeks',H,['222222222222','233333333332','333333333333','333333333333',
        '333333333333','333333333333','333333333333','333333333333','333333333333'])
    swatch(p,'curl',K,['33332','33222','22222','22222','22221'])
    swatch(p,'ear',H,['2222','2112','2122','2222','2332'])
    swatch(p,'shine',E,['00000','00000','11111','11222','22222','23332'])
    w,jaw,chin,brows,lid,mouth,tilt=SHAPES[j]
    if not f.first:
        w+=(-.157,-.343,.22,-.119)[f.v]
        jaw+=(.173,-.251,.292,-.219)[f.v]
        chin+=(.077,-.063,-.144,.089)[f.v]
        brows+=(6,4,-7,-5)[f.v]
        lid+=(.013,.095,-.076,.082)[f.v]
        if j==SAILOR:
            w-=.487
            brows=(9,-3,-1,3)[f.v]
            tilt=(.291,.324,.112,.171)[f.v]
    cut(p.body,H,R(23.661,f.neck*1.246,f.neck*1.18,.417,0,-.138),
        R(26.711,f.neck,f.neck+.162,.413,0,.053))
    r1=R(chin,jaw,4.751,.619,0,-.557)
    r2=R(26.217,jaw*.527+w*.497,5.56,.782,0,-.418)
    r3=R(27.293,w,6.109,.716,0,-.264)
    r4=R(30.677,w+.251,6.672,.811,0,.008)
    bands(h,H,r1,r2,r3,north='shell_light')
    cut(h,H,r3,r4,north='cheeks')
    cut(h,H,r4,R(32.024,w*.925,6.061,1.102,0,.043))
    cut(h,K,R(26.984,w,3.018,.493,0,1.436),R(31.792,w+1.23,4.383,.889,0,1.783),south='curl')
    bevel(h,K,0,30.245,1.498,w+1.063,4.246,4.673,.247)
    bands(h,K,R(30.763,w+.56,6.97,1.134),R(31.728,w+1.077,7.147,1.418),
          R(32.916,w-.137,5.848,1.481),north='curl')
    for s in S:
        x=s*w*.524
        bevel(h,H,x,27.811,-1.219,1.265,1.854,1.497,.227,rz=-s*13)
        bevel(h,H,x+s*.194,27.818,-1.934,.768,1.192,.412,.223,north='ear')
        bevel(h,H,x+s*.213,27.412,-2.097,.611,.496,.294,.214)
        t=s*(w*.5+.112)
        cut(h,K,R(28.29,1.063,2.139,.228,t,-1.848,.341*s),
            R(31.617,1.432,3.262,.349,t,-1.593),north='curl')
        lock(h,t,29.756,1.084,1.407,4.184,2.783,-s*7)
        if f.girl or (f.alt and s>0 and j!=SAILOR):
            if j in (DESK,HERB,SCHOLAR,BANKER,WATCH):
                bevel(h,G,x+s*.168,26.881,-1.99,.327,.637,.369)
                bevel(h,G,x+s*.246,26.379,-2.007,.864,.972,.618,.122,rz=-s*7)
                h.box('light',x+s*.238,26.372,-2.347,.478,.661,.17,rz=-s*7)
            elif j!=BAKER:
                h.hoop(G,x+.216*s,26.723,-1.964,.569,.235,.298,8)
    expression(p,f,w,brows,lid,mouth,tilt)
    coiffure(p,f,w)
    if j in (TAILOR,SCHOLAR,BANKER):
        eyewear(p,f,w)
    if not f.girl:
        whiskers(p,f,w)


def expression(p,f,w,slope,lid,mouth,rise):
    face=p.face
    eyes=p.rig.joints['still_eyes']
    j=f.job
    close=f.first and j in (SMITH,BAKER,TAILOR,SAILOR,HERALD)
    if f.v==2 and j in (HERB,NOBLE):close=True
    for s in S:
        x=s*1.49
        y=28.42
        if close:
            for sign in (-1,1):
                eyes.box(E,x+sign*.323,y-.127,-3.452,.784,.388,.171,rz=-sign*19,north='shine')
                eyes.box('hairline',x+sign*.328,y-.106,-3.567,.748,.264,.144,rz=-sign*19)
        else:
            eyes.box('white',x,y,-3.36,1.507,lid,.136,north='vellum')
            eyes.box(E,x-s*.114,y,-3.455,.937,lid+.046,.127,north='shine')
            eyes.box('hairline',x-s*.108,y+.067,-3.536,.577,lid*.729,.079)
            eyes.box('white',x-s*.16+.197,y+.206,-3.611,.219,.226,.092,north='vellum')
            face.box('hairline',x,y+lid*.498,-3.552,1.568,.224,.175,rz=s*slope*.353)
        if f.girl:
            face.box('hairline',x+s*.776,y+(-.164 if close else lid*.514),-3.509,.448,.191,.144,rz=s*18)
        thick=.563 if f.stocky or f.senior or j==WATCH else .344
        high=1.197+.149*(s==1 and j in (BANKER,MASON,HERALD,SWEEP))
        face.box(K,x,y+high,-3.504,1.83,thick,.435,rz=s*slope)
        face.box(K,x+s*.878,y+high+slope*.015-.115,-3.452,.482,.297,.347,rz=s*(slope-27))
        p.lids.box(H,x,y+1.291,-2.681,1.984,lid+.461,.234,north='shell_light')
        p.lids.box('hairline',x,y+.783,-2.792,1.938,.179,.179)
        if j in (DESK,MASON,SWEEP) or f.alt:
            for k in range(3):
                face.box(H,s*(1.16+.361*k),27.615+.19*(k%2),-3.354,.162,.142,.114,north='ear')
        if f.senior:
            face.box(H,x+s*.733,y-.563,-3.397,.441,.113,.16,rz=-17*s,north='ear')
    width=.833 if f.stocky or f.senior else .586
    bevel(face,H,0,27.726,-3.541,width,.641,.849,.174)
    face.box(H,0,27.482,-3.656,width,.194,.742,north='ear')
    m=p.mouth
    if j in (DESK,SMITH,BAKER,HERALD,MARKET) or j==SAILOR and f.v<2:
        h=1.146 if j==HERALD else .838 if j in (DESK,MARKET,SAILOR) else .661 if j==SMITH else .523
        cut(m,'lip',R(27.187-h,mouth*.561,.217,.031,0,-3.477),
            R(27.241,mouth,.238,.024,0,-3.452),north=None)
        m.box('white',0,27.111,-3.594,mouth*.819,.174,.129,north='vellum')
        if h>.68:m.box('blossom',-.078,26.556,-3.601,mouth*.432,.16,.136)
    else:m.box('lip',0,27.013,-3.421,mouth*.821,.176,.238)
    for s in S:
        m.box('lip',s*.432*mouth,27.049+rise*.342,-3.451,mouth*.313,.171,.192,rz=s*84*rise)


def eyewear(p,f,w):
    a=p.head.joint('eyewear',0,28.42,-3.866)
    j=f.job
    for s in ((-1,) if j==BANKER else S):
        x=s*1.489
        if j==TAILOR:
            for q in S:
                a.box(G,x,28.459+q*.795,-3.884,2.036,.154,.227)
                a.box(G,x+q*.976,28.458,-3.883,.166,1.697,.211,rz=s*4)
        else:
            a.hoop(G,x,28.389,-3.915,1.104 if j==SCHOLAR else .907,.186,.223,10)
        a.box('white',x+.598,29.101,-4.061,.523,.119,.161,rz=-39)
        a.beam('marigold',(x+s*1.024,28.523,-3.866),(s*w*.523,28.498,-2.108),.169,.153)
        if j in (BANKER,TAILOR):
            end=(s*3.684,27.821,-1.077)
            pts=[(x+s*.774,27.843,-3.976),(s*2.64,25.017,-3.913),
                 (s*3.179,24.706,-3.584),(s*3.577,25.423,-2.763),end]
            a.path(G,pts,.126,.138,.093)
            for n in range(4):
                bevel(a,'marigold',x+s*(.824+.094*n),27.129-.512*n,-3.987,
                      .224,.259,.257,.213,rz=s*24)
    if j!=BANKER:a.box(G,0,28.534,-3.867,1.046,.174,.227)


def coif(b,side,width,volume,tight=1):
    # Soft, offset ringlets with a broken contour at the ear.
    for i,(a,h,z,r) in enumerate(((.141,31.71,-3.461,1.271),(.63,31.151,-3.278,1.106),
            (.846,30.413,-2.884,1.296),(1.042,29.773,-1.734,1.113),
            (1.176,29.453,-.114,1.309),(1.081,30.887,.984,1.426),
            (.674,32.123,.291,1.298))):
        coil(b,a*width*.577*side,h+.171*side,z,r*volume,side*(11+i*8),side*(i-3)*6)
    for n in range(tight):
        x,z,y=(1.121,1.614,27.733) if not n else (.843,2.533,26.424)
        coil(b,side*x*width*.572,y,z,1.491*volume,-side*33)
        coil(b,side*x*width*.642,y,z+1.588,1.563*volume,side*13)


def plait(p,name,start,end,r=1,metal=G):
    x,y,z=start
    a=p.head.joint(name,x,y,z)
    n=6 if y-end[1]>7 else 4
    for i in range(n):
        t=i/(n-1)
        X,Y,Z=[q*(1-t)+b*t for q,b in zip(start,end)]
        sign=1 if i%2 else -1
        lock(a,X+.294*r*sign,Y,Z,1.819*r,2.197*r,1.957*r,sign*37,6*sign)
        lock(a,X-.407*r*sign,Y-.367*r,Z-.431*r,1.333*r,1.73*r,1.464*r,-sign*32)
    x,y,z=end
    bevel(a,metal,x,y-.627*r,z,1.893*r,.792*r,2.082*r,.223,rz=-8)
    lock(a,x+.181*r,y-1.719*r,z,1.73*r,1.681*r,1.798*r,8)
    p.motion.append((name,(4.131,2.84,3.647),.307+x*.039))


def knot(p,x,y,z,r):
    k=p.hair
    for n in range(7):
        u=radians(n*360/7)
        lock(k,x+r*cos(u),y+r*sin(u),z,1.468*r,1.64*r,2.049*r,n*51+13)
    bevel(k,F,x,y-.902*r,z-.061,3.168*r,.612*r,3.187*r,.25,rz=-7)


def coiffure(p,f,w):
    j=f.job
    k=p.hair
    part=(-1,1,1,-1)[f.v]
    if j==SAILOR and not f.v:
        for s in S:
            lock(k,s*3.233,29.399,-1.842,1.692,3.382,1.149,-s*9)
    elif j==SAILOR and f.v==2:
        for s in S:
            lock(k,s*3.417,29.166,-2.219,1.184,2.596,1.491,s*3)
            for n in range(3):
                lock(k,s*(3.994-.173*n),29.988-.897*n,-.184+n*.997,
                     2.447,1.137,2.977,s*(16-14*n),-8*s)
    elif j==TAILOR and f.first:
        # Away from his forehead. One dark waved crest and two curls
        # behind the ears leave the glasses and their chain in daylight.
        for s in S:
            lock(k,s*2.679,31.124,-2.426,2.312,1.816,2.392,s*-31,s*-21)
            lock(k,s*3.401,30.511,-1.269,1.898,2.526,3.282,s*-34,s*16)
            coil(k,s*3.719,30.327,.862,1.449,-s*21)
            coil(k,s*3.974,28.947,2.422,1.623,-s*29)
            lock(k,s*2.876,28.182,2.976,3.352,1.686,3.012,s*17)
        lock(k,.59,32.285,-2.633,2.453,2.309,3.236,-24,13,16)
        lock(k,-.904,31.456,-3.287,1.897,1.482,2.014,26,11,-12)
    elif j==SMITH and f.first:
        # Hair swept into a knot, temples clipped back on both sides.
        # Keep his raised brow exposed under the bright forelock.
        for s in S:
            lock(k,s*3.243,30.902,-2.341,1.923,2.276,2.829,s*-23,s*-13)
            lock(k,s*3.944,29.924,-1.157,1.388,2.766,2.492,-s*13,s*9)
            lock(k,s*3.56,30.116,1.266,2.281,2.711,3.066,-s*23,-s*14)
        lock(k,-1.22,32.16,-2.731,3.839,1.461,2.177,-12,3,16)
        lock(k,1.08,31.674,-3.207,3.367,1.658,2.043,-13,2,-7)
        lock(k,2.345,31.186,-3.074,2.19,1.672,1.971,-31,-7,12)
    elif j==DESK and f.first:
        # Offset the part to leave the far brow and ear in daylight.
        for s in S:
            for n,(x,h,z,r) in enumerate(((2.937,31.271,-2.501,1.297),
                    (3.831,30.731,-1.287,1.269),(4.572,29.271,-.824,1.311),
                    (4.383,27.216,-.253,1.173),(3.996,28.172,1.861,1.652),
                    (3.642,30.291,2.031,1.436),(2.117,32.518,.517,1.557))):
                coil(k,x*s,h-.328*s,z,r,-s*(14+n*13),s*19)
        coil(k,-.916,32.733,-2.517,1.478,-22,8)
        coil(k,1.028,32.276,-2.816,1.277,21)
        coil(k,2.347,31.039,-3.168,1.046,-38)
        lock(k,3.764,28.918,-2.459,1.117,2.347,1.583,-39)
    elif j in (DESK,HERB,BAKER,TAILOR,SCHOLAR,BANKER,HERALD,MARKET) and f.v!=2:
        for s in S:
            loops=2 if f.girl and j in (BANKER,MARKET,SCHOLAR) else 1
            coif(k,s,w,1.182 if j in (BANKER,MARKET,DESK) else 1.04,loops)
    elif j==MASON and f.girl:
        for i in range(5):
            coil(k,-1.364-i*.799,32.041-i*.587,-3.517+i*.463,1.336,-52+i*11)
        for i in range(3):
            coil(k,-5.441+i*.439,29.736-i*1.366,-.311,1.12,-28+i*11)
        lock(k,2.186,30.966,-3.529,3.239,1.348,1.119,26)
        lock(k,3.174,29.952,-2.771,1.24,2.323,1.723,16)
    elif j in (MASTER,CLERIC,NOBLE):
        # Comb silver hair back over the temple in steps. The high
        # hairline leaves visible space between the brows and the crown.
        for s in S:
            for i in range(3):
                lock(k,s*(w*.361+i*.666),31.527-i*.991,-2.197+i*1.421,
                     2.036,1.736,3.191,s*(-33+6*i),-12*s,23)
            lock(k,s*w*.482,28.245,1.824,1.832,2.319,3.782,-s*16,0,24)
            lock(k,s*3.146,27.823,3.217,2.116,1.943,3.064,-s*28)
        if j==MASTER:
            lock(k,.122,32.351,-1.969,4.247,1.629,3.781,-4,1,15)
            lock(k,2.263,31.688,-2.976,2.213,1.421,1.743,23,-21,11)
            if not f.alt:
                lock(k,3.157,29.147,3.897,3.919,2.141,2.827,21,14)
                lock(k,4.766,28.341,4.512,2.637,1.684,2.367,-11,16)
        elif j==NOBLE:
            lock(k,part*.663,31.979,-2.435,2.597,1.987,3.128,21*part,22*part,-16)
            lock(k,-part*1.36,32.541,-2.214,2.041,1.773,3.341,-11*part,-23*part,13)
            lock(k,-part*1.233,31.004,-3.187,3.126,1.418,1.823,27*part)
            for s in S:
                lock(k,s*3.294,29.371,-1.663,2.272,1.527,2.738,-s*17,14)
    else:
        for i in range(5):
            x=(i-2)*1.274
            lock(k,part*x,31.27+.133*x,-3.478+.105*x*x,
                 1.548,2.741-i*.129,1.872,-part*(11+8*i),-12*part)
        for s in S:
            lock(k,s*w*.548,29.357,.063,1.426,3.611,2.361,-11*s)
            lock(k,s*w*.417,28.297,2.449,1.824,2.916,2.989,s*26)
    if f.alt and j!=SAILOR:
        lock(k,-1.137*part,30.728,-3.889,1.387,2.043,.963,-31*part)
        lock(k,2.107*part,30.756,-3.752,1.162,2.592,.887,31*part)
    if j==SMITH:
        knot(p,3.702 if f.first else 2.874,32.557,2.793,1.659)
    if j==BANKER or j==MARKET:
        knot(p,1.369,27.878,5.198,1.847)
        for n in range(4):
            coil(k,3.797+.667*n,25.671+.793*n,4.58,1.442,16+n*9)
    if f.girl and j not in (MASON,HERALD):
        for s in (S if f.alt else [1]):
            name='braid'+str(1+s)
            if j==WATCH or j==SAILOR and f.v in (1,3):
                plait(p,name,(s*3.526,27.749,.019),(s*4.664,20.078,-4.334),1.047)
            elif j in (HERB,DESK,SCHOLAR,TAILOR,BANKER):
                plait(p,name,(s*3.149,28.459,2.7),(s*4.21,24.016,4.414),.981,F)
            else:plait(p,name,(s*3.237,28.479,2.566),(s*4.278,19.357,4.832),1.153,F)


def whiskers(p,f,w):
    i=f.job
    q=p.head
    if i==TAILOR:
        cut(q,K,R(25.243,.947,.548,.126,.096,-2.764),
                R(25.637,1.279,.399,.109,.066,-2.968))
        q.box(K,.134,25.652,-3.111,.271,.343,.184,rz=-4)
        return
    if f.v==2 and i not in (MASTER,CLERIC,SAILOR,SMITH):
        lock(q,-.174,25.802,-3.252,1.814,.597,1.211,6)
        lock(q,.21,26.034,-3.421,.395,.536,.814,-4)
        return
    if i not in (MASTER,SMITH,SAILOR,CLERIC,WATCH):return
    if i==SAILOR and f.v==2:
        for s in S:
            lock(q,s*1.134,27.422,-3.941,.641,2.433,1.166,s*81)
            lock(q,s*2.291,27.581,-3.937,.639,1.319,.941,-s*49)
        return
    if i in (MASTER,CLERIC):
        winter_beard(p,f,w)
        return
    chin={SMITH:25.271,SAILOR:23.674,WATCH:24.889}[i]
    if f.alt:chin+=.193 if i==SMITH else .694
    for s in S:
        lock(q,s*w*.461,27.199,-1.967,1.393,3.839,2.519,-s*8)
        lock(q,s*w*.359,26.439,-2.617,1.788,2.43,2.153,s*19)
        if i!=SMITH:
            lock(q,s*1.481,27.386,-3.827,.648,3.057,1.167,s*75)
            lock(q,s*2.276,26.696,-3.937,.633,1.666,1.164,s*29)
    high=25.793
    cut(q,K,R(chin,w*.729,4.013,.912,0,-2.031),R(high,w*1.13,4.994,1.193,0,-1.739),north='curl')
    for n in range(6):
        x=(n-2.5)*w*.156
        y=chin+.157*x*x
        length=max(.733,high-y+.242)
        lock(q,x,y+length*.474,-3.889+.074*x*x,w*.209,length,2.072,x*4)
    if i==SMITH:
        for s in S:
            # The open space between the two bound braids extends all
            # the way down from the jawline over the shirt opening.
            lock(q,s*1.834,27.463,-3.757,.541,1.891,.673,s*72)
            plait(p,'beard_'+str(1+s),(s*2.792,26.099,-3.097),
                  (s*3.261,21.847+s*.383,-4.771),.932,'gear')


def winter_beard(p,f,w):
    q=p.head
    master=f.job==MASTER
    chin=(23.471 if master else 21.973)+.621*f.alt
    for s in S:
        lock(q,s*w*.467,27.198,-1.964,1.271,3.651,2.021,-s*4)
        lock(q,s*w*.397,26.122,-2.861,1.992,2.194,2.178,s*12)
        # The moustache parts directly beneath the nose, turning out
        # over the cheek. Keep the corners of the mouth visible below it.
        strip(q,K,(s*.034,27.583,-4.069),(s*1.407,27.339,-4.159),
              .642,.967,end=(.786,1.173))
        strip(q,K,(s*1.368,27.372,-4.133),(s*2.431,26.782,-4.082),
              .843,1.219,end=(.737,.931))
        strip(q,K,(s*2.324,26.788,-4.138),(s*2.944,26.632,-3.978),
              .814,1.014,end=(.428,.657))
    # A deep, rounded beard in staggered sections. Shorter layers on
    # the sides make the cleric’s chin read in profile below the circlet.
    bands(q,K,R(chin,w*.397,3.016,.719,0,-2.683),
          R(chin+.773,w*.846,4.069,.986,0,-2.468),
          R(25.622,w*1.114,4.731,1.051,0,-2.136),
          R(26.423,w*.934,4.647,1.127,0,-1.948),north='curl')
    for n in range(-3,4):
        x=n*w*.136
        y=chin+(.113 if master else .143)*x*x+.169*abs(n%2)
        top=26.388-.053*x*x
        mid=top+(y-top)*.36
        bands(q,K,R(y,1.023,1.459,.263,x*.914,-4.357+.119*x*x),
              R(mid,1.469,1.767,.318,x*1.055,-4.291+.103*x*x),
              R(top,1.417,1.524,.263,x*.907,-3.897+.068*x*x),north='curl')
    if master and not f.alt:
        tie=q.joint('knot',0,24.041,-4.336)
        bands(tie,K,R(19.191,1.727,1.913,.417,0,-5.111),
              R(20.312,2.724,2.695,.613,0,-5.041),
              R(21.613,1.913,2.047,.442,0,-4.916),
              R(23.248,3.284,3.317,.722,0,-4.614),
              R(24.461,2.814,2.881,.669,0,-4.039),north='curl')
        for s in S:
            lock(tie,s*.817,20.076,-5.481,1.249,1.751,1.912,-s*5)
        bevel(tie,G,0,21.469,-4.973,2.502,.782,2.576,.207,rz=4)
        bevel(tie,'marigold',0,21.378,-4.953,2.597,.277,2.691,.214,rz=4)
        p.motion.append(('knot',(3.193,2.314,3.067),.307))
