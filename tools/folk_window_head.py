"""Profiles, coiffures and resting expressions.

The still face has its own hideable joints. Keep the planes at the
same depth as StreetFace so the live eye direction, lips and eyebrows
replace the neutral ones without changing the outline of the head.
"""
from math import sin,cos
from carving import ring as R,cut,bands,bevel
from folk_window_cut import (F,K,E,H,G,S,
    BREAD,CLOTH,TEA,IRON,HORSE,INK,FISH,CASH,MUSIC,READER,LUNCH,DANCER,ROWER,BLOOMS,PORTER)
from sect_anatomy import swatch

# Temple to temple, jaw, level of the chin, forehead, brow inclination,
# eye opening, width of the smile, rise at each corner.
SHAPES=(
    (7.821,5.389,25.11,31.813,-7,1.059,2.656,.43),
    (5.96,4.68,25.718,31.681,-6,.967,1.776,.163),
    (6.37,4.241,25.193,31.981,-4,1.022,1.922,.122),
    (8.137,5.412,24.967,31.692,19,.827,1.731,-.21),
    (6.61,4.893,25.383,31.706,-12,.712,1.782,.217),
    (6.29,4.493,25.274,31.898,6,1.079,1.514,-.048),
    (6.49,4.519,25.341,31.392,-14,.918,2.578,.326),
    (7.438,5.116,25.426,31.596,-5,.83,2.033,.237),
    (6.174,3.973,25.029,31.862,3,1.037,1.532,.112),
    (5.853,4.089,25.686,31.779,5,1.092,1.917,.271),
    (5.918,3.849,25.56,31.769,-8,1.096,2.145,.313),
    (5.89,4.149,25.72,31.535,-5,.911,1.786,.224),
    (7.123,5.893,25.181,31.674,-2,.983,1.959,.113),
    (6.011,4.133,25.621,31.721,-9,1.015,2.102,.269),
    (5.868,4.543,25.588,31.41,-1,1.052,1.692,.169),
)


def portrait(p,f,*,coif=True,chin_line=None):
    j=f.job
    width,jaw,chin,top,slope,opening,mouth,smile=SHAPES[j]
    h=p.head
    swatch(p,'skin_face',H,['221111111122','222222222222','223333333322','233333333332',
        '333333333333','333333333333','333333333333','333333333333','333333333333',
        '333333333333','333333333333','233333333332'])
    swatch(p,'curl',K,['2333232','3232232','3222122','2222222','2222121','2221221','2112111'])
    swatch(p,'inner_ear',H,['2212','2112','2122','2223','2333'])
    swatch(p,'pupil_light',E,['000000','000000','111111','112211','222221','233322'])
    cut(p.body,H,R(23.517,f.neck*1.283,f.neck*1.213,.431,0,-.212),
        R(26.467,f.neck,f.neck+.146,.41,0,.024))
    # Jaw planes turn in twice below the cheeks. Leave room for the mouth
    # plate and the turn of the neck under a raised chin.
    r1=R(chin,jaw,4.918,.559,0,-.572)
    r2=R(26.218,jaw*.484+width*.538,5.697,.817,0,-.396)
    r3=R(27.246,width,6.102,.757,0,-.266)
    r4=R(top,width+.332,6.619,.799,0,-.022)
    bands(h,H,*(chin_line or (r1,r2)),r3,north='shell_light')
    cut(h,H,r3,r4,north='skin_face')
    bevel(h,K,0,30.981,1.621,width+1.356,3.727,4.26,.249)
    cut(h,K,R(26.771,width-.176,2.83,.432,0,1.549),
        R(30.073,width+1.327,4.051,.746,0,1.713),south='curl')
    bands(h,K,R(top-.934,width+.648,6.866,1.036),
          R(top+.328,width+1.051,7.203,1.408),R(top+1.432,width-.127,6.224,1.361),north='curl')
    for s in S:
        x=s*width*.516
        bevel(h,H,x,27.771,-1.204,1.233,1.761,1.346,.208,rz=-s*7)
        bevel(h,H,x+s*.267,27.846,-1.848,.747,1.097,.407,.201,north='inner_ear')
        bevel(h,H,x+s*.208,27.431,-2.041,.581,.437,.281,.171)
        t=s*(width*.5+.141)
        cut(h,K,R(28.318,1.066,2.134,.227,t,-1.976,.361*s),
            R(31.688,1.514,3.361,.336,t,-1.542),north='curl')
        bevel(h,K,t,29.674,.99,1.387,4.103,2.844,.247,rz=-s*7,north='curl')
    still(p,f,slope,opening,mouth,smile,glasses=coif)
    if not coif:return
    if j in (CLOTH,DANCER,CASH,READER,BLOOMS):
        if f.girl:ringlets(p,f)
        else:short_curls(p,f)
    elif j in (TEA,INK,MUSIC):
        silver(p,f)
    elif j in (LUNCH,HORSE,BREAD):
        chestnut(p,f)
    else:
        windswept(p,f)
    if f.girl and j in (IRON,FISH,ROWER,PORTER,INK,MUSIC):
        knot(p,f)
    if not f.girl and j in (BREAD,IRON,INK,FISH,HORSE,MUSIC,ROWER):
        whiskers(p,f)


def still(p,f,slope,h,w,tilt,*,glasses=True):
    j=f.job
    a=p.face
    b=p.rig.joints['still_eyes']
    for s in S:
        x=s*1.49
        y=28.42
        close=j in (CLOTH,DANCER,HORSE)
        if close:
            for i in (-1,1):
                b.box(E,x+i*.31,y-.161,-3.462,.781,.322,.144,rz=-i*17,north='pupil_light')
                b.box('hairline',x+i*.31,y-.104,-3.554,.764,.214,.119,rz=-i*17)
        else:
            b.box('white',x,y,-3.355,1.517,h,.126,north='vellum')
            b.box(E,x-s*.093,y,-3.445,.984,h+.031,.134,north='pupil_light')
            b.box('hairline',x-s*.105,y+.059,-3.527,.634,h*.753,.084)
            b.box('white',x+.117-s*.124,y+.19,-3.593,.221,.236,.083,north='vellum')
            a.box('hairline',x,y+h*.467,-3.539,1.626,.214,.138,rz=s*slope*.272)
        if f.girl:
            a.box('hairline',x+s*.809,y+(.412 if not close else -.104),-3.512,.461,.204,.115,rz=s*16)
        a.box(K,x,y+1.312,-3.483,1.839,.523 if f.senior or f.stocky else .317,.439,rz=s*slope)
        a.box(K,x+s*.924,y+1.163+slope*.014,-3.445,.381,.277,.344,rz=s*(slope-24))
        p.lids.box(H,x,y+1.231,-2.617,1.846,h+.453,.232,north='shell_light')
        p.lids.box('hairline',x,y+.822,-2.673,1.79,.148,.164)
        if glasses and j in (TEA,MUSIC):
            a.hoop('goldfoil' if j==TEA else 'cocoa',x,28.314,-3.882,
                   1.069 if j==TEA else 1.116,.142 if j==TEA else .231,.237,n=8)
            a.beam('saddle',(x+s*1.049,28.469,-3.863),(s*3.226,28.677,-2.509),.155)
            a.box('white',x+.678,29.064,-4.018,.448,.129,.147,rz=-34)
    if glasses and j in (TEA,MUSIC):a.box('saddle',0,28.378,-3.891,.871,.144,.25)
    nose=.862 if f.stocky or f.senior else .629
    bevel(a,H,0,27.716,-3.549,nose,.661,.842,.162)
    a.box(H,.031,27.438,-3.617,nose*.969,.167,.763,north='inner_ear')
    a=p.mouth
    if j in (BREAD,FISH,LUNCH,READER,BLOOMS):
        smile=.647 if j in (BREAD,FISH,LUNCH) else .349
        cut(a,'lip',R(27.14-smile,w*.734,.243,.027,0,-3.451),R(27.167,w,.234,.026,0,-3.436))
        a.box('white',0,27.055,-3.598,w*.789,.157,.164,north='vellum')
    else:
        a.box('lip',0,27.019,-3.449,w*.781,.142,.207)
    for s in S:
        a.box('lip',s*w*.433,27.072+tilt*.36,-3.472,w*.282,.167,.153,rz=36*s*tilt/.392)


def lock(b,x,y,z,width,h,d,lean,turn=0,tilt=0):
    bevel(b,K,x,y,z,width,h,d,.187,rz=lean,ry=turn,rx=tilt,north='curl',south='curl')


def coil(b,x,y,z,r,off,turn=0):
    # Three facets around a shaded centre. Alternate the direction of
    # winding to keep the locks separate in profile.
    lock(b,x,y,z,1.716*r,1.863*r,1.929*r,off,turn)
    lock(b,x-.361*r,y+.427*r,z-.427*r,.942*r,1.281*r,1.469*r,off+27,turn)
    lock(b,x+.41*r,y-.341*r,z-.302*r,.918*r,1.094*r,1.564*r,off-19,turn)


def short_curls(p,f):
    # Short at the temples, longer at the back for the travelling reader.
    k=p.hair
    j=f.job
    part=-1 if j in (CASH,CLOTH,READER) else 1
    for i in range(5):
        t=i-1.82
        coil(k,part*t*1.576,31.223+.334*t,-3.231+.198*t*t,1.066,-part*(16+6*i),8*i)
    for s in S:
        for n in range(4):
            coil(k,s*3.648,29.737-.213*n if j!=CASH else 30.098,s*.229-1.769+n*1.539,
                 1.093+.091*n,24*s+27*n)
        lock(k,s*3.401,28.657,-1.473,.862,2.718,1.627,s*7)
        if j in (CASH,READER):
            for i in range(2):
                coil(k,s*(2.754-i*.543),27.926-i*1.454,2.677+i*.76,1.324,s*18)
    if j==DANCER:
        knot(p,f)
        p.head.hoop(G,3.427,26.843,-1.865,.636,.223,.257,n=8)


def ringlets(p,f):
    j=f.job
    k=p.hair
    for s in S:
        for i,(x,y,z,d,v) in enumerate([(1.142,31.792,-3.551,1.09,22),
                                         (2.723,31.302,-3.221,1.194,32),
                                         (3.738,30.079,-2.593,1.131,29),
                                         (4.292,28.959,-1.531,1.093,27),
                                         (4.716,28.697,.229,1.364,11),
                                         (4.547,30.947,.987,1.638,26),
                                         (3.687,32.443,.32,1.132,53)]):
            coil(k,x*s,y+s*.216,z,d,s*v,s*(i-4)*5)
        for i,(x,y,z,v) in enumerate([(4.03,27.136,.651,1.27),(5.054,27.018,1.312,1.169),
                  (3.749,28.494,2.86,1.736),(3.653,25.921,1.839,1.057),(4.187,31.697,2.23,1.212)]):
            coil(k,s*x,y+.086*s,z,v,17*s+11*i)
        if f.girl:
            x=s*3.588
            bevel(p.head,G,x,26.894,-1.976,.321,.63,.339)
            if j in (CLOTH,CASH,DANCER,BLOOMS):
                p.head.box(G,x,26.174,-1.992,1.182,1.268,.511)
                p.head.box('suede',x,26.177,-2.251,.629,.783,.122)
                p.head.box(G,x,26.212,-2.342,.241,.322,.132)
            else:bevel(p.head,G,x,26.397,-2.041,.624,.673,.459,.243,rz=s*37)
    length={CLOTH:3,CASH:3,DANCER:5,READER:6,BLOOMS:3}[j]
    for strand in range(-2,3):
        a=p.hair.joint('ringlet_'+str(strand+2),strand*1.661,31.384,2.832)
        for n in range(length):
            x=strand*1.974+.779*cos(1.57*n+strand)
            y=30.914-2.184*n-.738*sin(strand*1.31+n*.27)
            z=2.881+min(n,3)*1.075+.178*n+1.873*cos(strand*.8)
            size=1.669-max(n-1,0)*.111
            coil(a,x,y,z,size,-17+32*sin(n*1.65+strand),19*strand)
            if j==READER and (n+strand)%4==2:
                bevel(a,G,x,y-.243,z,size*2.129,.679,size*2.003,.246,rz=13)
        p.motion.append((a.name,(3.886+.431*strand,2.717,4.421),strand*.193))


def silver(p,f):
    j=f.job
    k=p.hair
    for s in S:
        for i,(x,y,z,w,h,d,roll) in enumerate((
               (1.427,31.517,-3.317,1.466,3.731,1.694,61),
               (2.782,31.072,-3.169,1.677,2.916,1.853,42),
               (3.664,30.269,-2.437,1.32,2.724,1.811,17),
               (3.981,29.639,-1.717,1.739,2.128,2.428,-31),
               (4.416,29.121,-.214,1.51,2.392,1.893,-49),
               (4.129,27.74,.648,1.61,2.951,1.918,46),
               (4.39,27.037,1.27,1.417,2.427,1.657,72),
               (3.336,26.892,2.293,2.166,2.825,2.229,39))):
            if j==INK and i<2:continue
            lock(k,s*x,y+.281*s,z,w,h,d,roll*s,s*(i%3)*9)
        if j==TEA and f.girl:
            bevel(p.head,'sea',s*3.511,26.826,-1.896,.497,1.326,.484,.241,rz=s*6)
            bevel(p.head,G,s*3.481,27.281,-1.882,.526,.312,.561)
    if j==MUSIC:
        lock(k,-2.914,30.917,-3.62,1.439,3.631,1.317,74)
        lock(k,-4.747,31.396,-3.14,1.131,2.711,1.398,49)
    elif j==TEA:
        lock(k,1.524,31.596,-3.854,1.261,4.316,1.61,52)
        lock(k,3.534,30.437,-3.413,1.249,2.648,1.546,79)
        if f.girl:
            bands(p.head,K,R(31.074,3.612,3.183,.81,1.217,2.314),R(33.411,5.227,4.852,1.24,1.514,2.287),
                  R(34.946,4.396,4.141,.961,1.671,2.196),R(35.69,2.631,3.393,.631,1.596,2.019))
            for i in range(5):
                lock(k,-.413+1.041*i,33.714+.481*sin(i*.83),1.674,1.431,2.513,3.841,11-i*7)
            bevel(k,'bay',1.124,32.36,1.836,5.026,.593,4.741,.263,rz=-8)


def chestnut(p,f):
    j=f.job
    b=p.hair
    w=3.737 if j==BREAD else 3.331
    for s in S:
        for n in range(3):
            if j==HORSE and s>0 and n==0:
                lock(b,3.523,29.389,-1.799,1.261,1.686,1.41,16)
                continue
            coil(b,(w+.428*cos(n*.761))*s,30.498-n*1.316,-2.404+1.76*n,
                 1.177 if n==0 else 1.073,s*(18+13*n))
        for n in range(3):
            lock(b,(w+.563)*s,27.333+n*1.57,.873+n*.832,1.647,2.143,2.506,(63-17*n)*s)
        if j==LUNCH or f.girl:
            for n in range(3):
                coil(b,s*(.72+n*1.196),31.474-.353*n,-3.429+n*.264,1.034,s*(17+n*17))
            coil(b,s*3.731,26.98,1.402,1.232,36*s)
            coil(b,s*4.629,29.288,-1.016,1.094,14*s)
        if j==HORSE:
            if s>0:
                lock(b,1.122,30.619,-3.195,.764,2.327,1.074,73)
                continue
            lock(b,1.397*s,31.191,-3.624,1.167,3.551,1.643,62*s)
            lock(b,3.047*s,30.81,-3.302,1.133,2.261,1.227,33*s)
            lock(b,4.617*s,30.199,-2.757,.842,2.071,1.195,-61*s)
            lock(b,5.421*s,30.613,-2.708,.866,1.419,1.396,-22*s)
    if f.girl and j==BREAD:knot(p,f)


def windswept(p,f):
    k=p.hair
    for s in S:
        for n in range(3):
            lock(k,s*(3.286+n*.351),29.471-n*1.331,-2.234+n*1.726,
                 1.521,2.944,2.142,(15+n*7)*s)
            lock(k,s*(3.916-n*.331),30.397-n*.981,.916+n*1.531,
                 1.636,2.964,1.869,-s*(26+13*n))
        if f.job==IRON:
            bevel(p.head,G,s*4.196,27.126,-1.713,.423,.552,.416,.188)
            p.head.hoop(G,s*4.341,26.637,-1.786,.493,.276,.401,n=7)
    if f.job in (PORTER,FISH):
        lock(k,2.83,30.698,-3.454,1.154,3.518,1.691,39)
        lock(k,-2.677,31.144,-3.105,1.248,2.731,1.275,-31)
        lock(k,1.626,31.077,-3.617,1.162,2.693,1.452,69)


def knot(p,f):
    a=p.hair.joint('tail',.421,30.361,3.462)
    for k in range(5):
        lock(a,.491+.774*k,30.618-1.417*k,3.164+.734*k,2.783-.274*k,3.321,2.314,-31+k*16)
    bevel(a,F,2.149,28.56,4.863,3.217,.783,2.719,.237,rz=14)
    p.motion.append(('tail',(5,7,9),.362))


def whiskers(p,f):
    j=f.job
    h=p.head
    if j==HORSE:
        for s in S:
            lock(h,s*1.133,27.423,-3.872,.586,2.631,.778,82*s)
            lock(h,s*2.168,27.563,-3.876,.586,1.256,.863,-51*s)
        lock(h,0,25.53,-3.302,2.372,.944,1.673,3)
        return
    if j==MUSIC:
        for s in S:
            lock(h,s*.952,27.461,-3.751,.403,1.963,.766,s*76)
        lock(h,0,25.299,-3.317,2.183,1.214,1.784,6)
        lock(h,.621,25.318,-3.823,.816,1.362,.961,-3)
        return
    low,w,front,high={
        BREAD:(23.283,9.931,-3.713,26.066),
        IRON:(23.129,10.519,-3.886,26.479),
        INK:(22.684,6.267,-3.918,26.74),
        FISH:(25.124,7.211,-3.251,26.277),
        ROWER:(24.17,8.427,-3.696,26.774),
    }[j]
    cut(h,K,R(low,w*.736,3.358,.711,0,front+1.38),
        R(high,w,4.824,1.127,0,front+1.596),north='curl')
    for s in S:
        outer=w*(.419 if j in (IRON,BREAD) else .439)
        lock(h,s*outer,27.383,-2.098,1.316,3.549,2.001,-11*s)
        lock(h,s*(outer-.536),26.168,-2.967,1.528,2.594,1.987,8*s)
        lock(h,s*(outer-.823),low+1.614,front+.488,1.269,2.586,1.946,16*s)
        for n in range(3):
            tall=high-low+.189-.139*n
            point=.081*n*n if j in (IRON,BREAD) else 0
            lock(h,s*(.454+.941*n)*w/8.53,low+tall*.52+point,front-.428+.192*n,
                 w*.149,tall,1.49,s*(2*n+2))
        if j!=INK:
            lock(h,s*1.097,27.574,-3.941,.514 if j!=ROWER else .624,2.238,1.014,s*83)
            lock(h,s*2.148,27.074,-3.914,.599,1.056,1.039,s*33)
        else:
            lock(h,s*1.013,27.257,-3.845,.704,2.493,1.212,s*72)
            lock(h,s*1.899,26.582,-3.781,.913,2.167,1.154,s*28)
