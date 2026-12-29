"""Heads for the two road sheets. Keep the baseline eyes readable at
a distance and removable for the close acting pass. Hair, whiskers and
eyewear are their own objects behind or in front of the performing face.
"""
from math import sin,cos,pi
from carving import ring as R,cut,bands,bevel,strip
from folk_window_cut import H,F,K,E,G,S,B
from folk_window_head import lock,coil
from folk_window_caps import brass,bloom
from folk_road_cut import (MILLER,NETWEAVER,BOATWRIGHT,TUTOR,DELVER,FACTOR,RUNESMITH,
    COURIER,PAPERMAKER,BEEKEEPER,SHEPHERD,HERBALIST,LIGHTKEEPER,ASSAYER,SURVEYOR,LOOKOUT)
from sect_anatomy import swatch

# Cheek and jaw span, chin, brow angle, eye opening, lip width, smile, gaze.
SHAPE=(
    (7.227,5.963,25.093,-9,0,2.393,.33,-.08),
    (6.319,4.478,25.589,-5,1.071,1.873,.216,-.19),
    (6.978,5.326,25.126,9,.869,1.942,.142,-.18),
    (6.116,4.231,25.592,8,.809,1.563,-.057,-.176),
    (6.857,4.923,25.168,12,0,2.041,-.27,-.196),
    (6.479,4.476,25.513,-6,.773,1.762,.241,-.274),
    (6.832,5.337,25.094,4,.986,1.844,.064,-.192),
    (6.584,4.519,25.531,8,1.132,1.853,.236,-.123),
    (6.791,4.797,25.248,15,.729,1.673,-.063,-.156),
    (6.637,4.791,25.391,8,1.09,1.814,.21,-.112),
    (7.126,5.737,25.069,-7,0,2.286,.361,0),
    (6.342,4.472,25.612,-2,1.217,1.811,.289,-.219),
    (7.596,5.863,25.083,11,.957,1.926,-.083,-.118),
    (6.531,4.948,25.44,14,.988,1.896,.19,-.242),
    (6.421,4.593,25.44,6,1.141,1.601,.096,-.095),
    (6.352,4.516,25.436,14,.787,1.563,-.053,-.126),
)


def portrait(p,f):
    j=f.job
    h=p.head
    w,jaw,chin,*eyes=SHAPE[j]
    swatch(p,'cheeks',H,('2222222','2333332','3333333','3333333','3333333','3333333','3333333'))
    swatch(p,'curl',K,('33332','33222','22222','22222','22221'))
    swatch(p,'ear',H,('2222','2112','2222','2232'))
    swatch(p,'shine',E,('00000','00000','11111','11222','22222','23332'))
    bands(h,H,R(chin,jaw,4.781,.649,0,-.549),
          R(26.224,jaw*.514+w*.513,5.53,.789,0,-.414),
          R(27.293,w,6.109,.716,0,-.264),north='shell_light')
    cut(h,H,R(27.293,w,6.109,.716,0,-.264),
        R(30.684,w+.262,6.666,.827,0,.006),north='cheeks')
    cut(h,H,R(30.684,w+.262,6.666,.827,0,.006),R(32.214,w*.927,6.038,1.136,0,.012))
    cut(h,K,R(26.819,w+.29,3.126,.613,0,1.582),
        R(31.962,w+1.186,4.676,.896,0,1.697),south='curl')
    bands(h,K,R(30.782,w+.562,6.926,1.191),R(31.736,w+1.081,7.072,1.497),
          R(32.719,w-.071,5.988,1.447),north='curl')
    for s in S:
        x=s*w*.529
        bevel(h,H,x,27.946,-1.127,1.296,1.842,1.477,.246,rz=-s*13)
        bevel(h,H,x+s*.229,27.964,-1.79,.791,1.166,.423,.228,north='ear')
        bevel(h,H,x+s*.238,27.516,-1.949,.661,.58,.36,.208)
        cut(h,K,R(28.112,1.037,2.236,.21,x,-1.846,.236*s),
            R(31.733,1.377,3.296,.346,x,-1.593),north='curl')
        lock(h,x,29.918,1.147,1.429,4.716,2.873,-s*6)
        if j in (NETWEAVER,TUTOR,FACTOR,COURIER,BEEKEEPER,HERBALIST,ASSAYER):
            z=-2.118
            x+=s*.176
            bevel(h,G,x,27.197,z,.316,.579,.389)
            if j in (FACTOR,HERBALIST):
                h.hoop(G,x,26.653,z,.499,.259,.323,8)
            elif j==TUTOR:
                bevel(h,G,x,26.313,z,.447,.953,.461,.178)
                brass(h,x,25.722,z,.293,.187)
            else:
                bevel(h,G,x,26.576,z,.844,.913,.479,.104,rz=-s*7)
                h.box('marigold',x,26.511,z-.248,.478,.574,.118,rz=-s*7)
    expression(p,f,*eyes)
    if j in (MILLER,BOATWRIGHT,DELVER,RUNESMITH,PAPERMAKER,SHEPHERD,LIGHTKEEPER):
        whiskers(p,f,w)
    if j in (SURVEYOR,RUNESMITH,ASSAYER):spectacles(p,f,w)
    coiffure(p,f,w)


def expression(p,f,slope,lid,mouth,rise,gaze):
    a=p.face
    eyes=p.rig.joints['still_eyes']
    j=f.job
    for s in S:
        x=s*1.49
        y=28.42
        if lid:
            eyes.box('white',x,y,-3.363,1.541,lid,.141,north='vellum')
            eyes.box(E,x+gaze,y,-3.453,.934,lid+.043,.136,north='shine')
            eyes.box('hairline',x+gaze,y+.043,-3.537,.571,lid*.723,.091)
            eyes.box('white',x+gaze+.176,y+.219,-3.611,.212,.21,.093,north='vellum')
            a.box('hairline',x,y+.486*lid,-3.553,1.59,.223,.173,rz=s*slope*.334)
            if f.girl:
                a.box('hairline',x+.779*s,y+lid*.519,-3.504,.421,.191,.157,rz=s*17)
        else:
            for side in S:
                v=x+side*.337
                lean=side*(-18 if j!=DELVER else 14)
                eyes.box(E,v,y-.106,-3.46,.783,.377,.178,rz=lean,north='shine')
                eyes.box('hairline',v,y-.104,-3.567,.757,.258,.142,rz=lean)
        h=1.154+.164*(s==1 and j in (FACTOR,ASSAYER,SURVEYOR))
        a.box(K,x,y+h,-3.497,1.793,.601 if f.stocky or f.senior else .369,.444,rz=s*slope)
        a.box(K,x+s*.867,y+h+slope*.016-.126,-3.456,.537,.309,.347,rz=s*(slope-24))
        p.lids.box(H,x,y+1.296,-2.664,1.899,max(lid,.71)+.434,.271,north='shell_light')
        p.lids.box('hairline',x,y+.817,-2.739,1.818,.161,.189)
        if j==HERBALIST:
            for k in range(4):
                a.box('peaches',s*(1.273+.321*k),27.624+.086*(k%2),-3.331,.136,.136,.115)
        if f.senior:
            a.box(H,x+s*.723,y-.552,-3.379,.463,.112,.172,rz=-18*s,north='ear')
    width=1.169 if j==MILLER else .831 if f.stocky or f.senior else .532
    bevel(a,H,0,27.732,-3.512,width,.607,.86,.197)
    if j==MILLER:bevel(a,H,0,27.851,-3.961,1.174,.728,.91,.174)
    a.box(H,0,27.466,-3.681,width,.193,.756,north='ear')
    m=p.mouth
    if j==SURVEYOR:
        bevel(m,'lip',0,26.951,-3.411,1.111,.631,.299,.276)
        m.box('sift',0,27.161,-3.591,.913,.163,.131)
    else:
        m.box('lip',0,27.019,-3.442,mouth*.794,.174,.218)
        for s in S:
            m.box('lip',s*.431*mouth,27.031+rise*.369,-3.444,mouth*.311,.172,.211,rz=86*rise*s)


def whiskers(p,f,w):
    j=f.job
    h=p.head
    if j==MILLER:
        for s in S:
            strip(h,K,(s*.121,27.29,-3.811),(s*1.543,27.16,-4.107),.63,.788,end=(.836,.947))
            strip(h,K,(s*1.417,27.169,-4.123),(s*2.611,27.324,-3.882),.839,.899,end=(.653,.712))
            strip(h,K,(s*2.541,27.301,-3.918),(s*2.987,27.711,-3.571),.617,.647,end=(.257,.324))
        return
    if j==DELVER:
        swatch(p,'shadow',H,('1212','2122','2212'))
        for s in S:
            for k in range(4):
                h.box(H,s*(.166+k*.432),26.167+.177*(k%2),-3.219,.362,.441,.159,north='shadow')
            strip(h,H,(1.527*s,26.483,-3.183),(2.796*s,27.052,-2.79),.493,.325,north='shadow')
        return
    if j==PAPERMAKER:
        for s in S:
            strip(h,K,(.087*s,27.319,-3.679),(1.32*s,27.201,-3.981),.497,.66)
            strip(h,K,(1.32*s,27.201,-3.981),(1.713*s,24.327,-4.343),.503,.687,end=(.241,.493))
            strip(h,K,(.58*s,25.884,-3.287),(.541*s,21.158,-4.032),
                  1.612,1.617,end=(.869,1.017),north='curl')
        return
    heavy=j in (BOATWRIGHT,RUNESMITH,LIGHTKEEPER)
    low=24.873 if j in (RUNESMITH,LIGHTKEEPER) else 25.054
    cut(h,K,R(low,w*.744,4.373,.619,0,-1.157),
        R(26.383,w*.922,5.449,.826,0,-.924),north='curl')
    for s in S:
        x=s*w*.445
        strip(h,K,(x,26.048,-2.543),(x,28.032,-2.16),1.14,1.572,end=(.972,1.299))
        for k in range(3):
            u=s*(.527+1.063*k)
            lock(h,u,low+.731+.207*k,-3.456+.177*k,1.388,1.728+.183*k,1.313,7*s-6*k)
        if heavy:
            strip(h,K,(.077*s,27.322,-3.769),(1.231*s,27.268,-3.753),.47,.549,end=(.513,.627))
            strip(h,K,(1.176*s,27.317,-3.781),(1.877*s,26.957,-3.642),.57,.667,end=(.449,.545))


def spectacles(p,f,w):
    h=p.head
    j=f.job
    for s in S:
        x=s*1.576
        if j==ASSAYER:
            v=x*1.231
            y=32.067-s*.193
            bevel(h,'gear',v,y,-3.548,3.344,3.238,1.864,.249,rz=-s*13)
            bevel(h,'misty',v,y,-4.443,2.658,2.689,.57,.234,rz=-s*13)
            h.hoop(G,v,y,-4.714,1.472,.423,.683,8)
            h.box('sift',v+.61,y+.62,-4.994,.334,1.223,.118,rz=39)
            strip(h,B,(v+s*1.372,y,-3.773),(s*(w*.547+.381),30.1,-1.759),.939,.761)
            continue
        if j==SURVEYOR:
            for k in S:
                h.box(G,x,28.427+k*.838,-3.867,2.223,.233,.227,rz=3)
                h.box(G,x+k*1.061,28.427,-3.847,.251,1.819,.237)
        else:
            h.hoop(G,x,28.419,-3.928,1.126,.241,.604,11)
            h.box('cornflower',x+.668,28.73,-4.181,.176,.683,.119,rz=-27)
        strip(h,G,(s*2.601,28.416,-3.869),(s*(w*.538+.418),28.842,-1.713),.266,.316)
    h.box(G,0,32.021 if j==ASSAYER else 28.624,-4.048,1.047,.316,.239)


def braid(p,points,r,clasp,red=False):
    # The band lies against the bodice. Keep the long lower mass on the
    # chest so the entire braid doesn't sweep through the arm on a glance.
    b=p.body.joint('braid',*points[0])
    for i,(x,y,z) in enumerate(points):
        side=(-1)**i
        q=r*(1-i*.018)
        if i:strip(b,K,points[i-1],(x,y,z),q*1.573,q*1.489,north='curl')
        lock(b,x+side*.387*q,y,z,1.721*q,1.946*q,1.956*q,side*33)
        lock(b,x-side*.441*q,y-.319*q,z-.339*q,1.331*q,1.772*q,1.742*q,-side*38)
        if i in clasp:
            bevel(b,G if not red else 'bast',x,y-.61*q,z-.108,2.313*q,.561*q,2.243*q,
                  .217,rz=-side*9)
    x,y,z=points[-1]
    lock(b,x+.131,y-1.668*r,z,1.727*r,2.166*r,1.923*r,11)
    if red:
        for s in S:
            strip(b,'cream',(x,y-.439,z-1.299),(x+s*1.294,y-.146,z-1.639),.432,.459)
            strip(b,'cream',(x+s*.179,y-.374,z-1.299),(x+s*.927,y-3.911,z-1.724),.329,.376)
    p.motion.append(('braid',(1.617,2.281,2.134),.428))


def stream(a,points,mat,width,depth,r=.67):
    count=len(points)-1
    for i,(start,end) in enumerate(zip(points,points[1:])):
        u=1-i/count*r
        t=1-(i+1)/count*r
        strip(a,mat,start,end,width*u,depth*u,end=(width*t,depth*t),lap=.267,
              north='curl' if mat==K else None)


def pony(p,j):
    h=p.head
    u=1.534 if j==TUTOR else .937
    for s in S:
        lock(h,u+s*.663,32.671,2.739,2.469,2.829,3.063,s*16)
    bevel(h,'hairline' if j==TUTOR else 'ruby',u,33.213,4.222,2.596,2.774,1.497,.211,rz=13)
    a=h.joint('queue',u,33.213,4.222)
    if j==TUTOR:
        # Several independent bent locks form the cloud of silver hair.
        # The lower ends turn back in different directions.
        paths=(
            ((1.5,33,4.4),(3.3,34,6),(5.7,33.7,6.7),(7.7,31,7.6),(10,30.4,8),
             (12.8,30.2,8.4),(14.1,28.7,8.9),(15.9,27.3,8.7),(16.3,25.5,8.5)),
            ((1.4,32.9,4),(3.7,31.7,5.4),(5.2,30.1,6.2),(7.5,29.3,6.5),
             (10.2,28.9,7.2),(12.4,27,7.7),(12.2,24.7,8.1),(11.1,22.8,8.6),
             (11.8,21,8.4),(13.2,19.7,7.8),(13,18.5,7.2)),
            ((1.7,32,4.2),(3.4,30.3,4.7),(5,29,5.3),(6.4,28.6,6.3),
             (7.7,26.7,6.8),(8.6,24.3,7.1),(10.1,23.7,7.1),(10.6,22.9,7)),
            ((2.1,32.4,4.1),(4.1,33.6,4.7),(6.2,32,4.8),(7.3,30.1,5.3),
             (9.3,29.3,5.5),(11.5,28.3,5.2),(13,26.4,5.8),(15.9,24.9,5.1),(16.8,23,4.7)),
            ((1.2,33.1,3.8),(2.7,32.4,4.9),(4.1,30.2,5.2),(4.7,27.8,5.3),
             (6.4,26.6,6.1),(7.4,24.2,6.6),(7.3,22.2,7.1),(8.5,21.3,7.6)),
            ((1.7,33.4,4.3),(3.3,34.1,6),(6.1,33.5,6.4),(7.8,31.8,6.3),
             (9.3,31.1,6.4),(11.6,31.7,6.8),(13.1,31.6,6.9),(14.2,30.6,7.2)),
        )
        for i,path in enumerate(paths):
            stream(a,path,K,2.641-i*.197,2.061-i*.117,.796)
        p.motion.append(('queue',(4.738,6.91,4.762),.54))
        return
    stream(a,((.94,33.2,4.18),(2.9,34.6,5.47),(5.7,34.3,5.66),
              (7.6,31.3,6.2),(8.8,28.6,7),(11.4,27.8,7.4)),
           K,3.627,3.719,.49)
    stream(a,((.74,33.1,4.43),(2.3,33.7,6.47),(5.2,32.8,7.2),
              (6.1,30.3,7.7),(8.2,28.1,8.1),(8.9,26.6,8.9)),K,2.621,3.224,.44)
    stream(a,((1.3,33.6,4.6),(3.3,34.1,5),(6.7,33.3,4.6),(8,32.6,4.7),
              (11.3,32.2,4.6),(12.9,31.4,4.3)),B,1.136,.543,.237)
    stream(a,((1.31,32.8,4.41),(4.2,33.1,4.6),(7.5,31.4,4.4),
              (10,29,5.1),(12.4,28.4,5.3),(14.1,27.1,4.91)),'ruby',.996,.569,.18)
    p.motion.append(('queue',(8.229,10.721,8.157),.56))


def coiffure(p,f,w):
    j=f.job
    h=p.head
    for s in S:
        x=w*.538*s
        if j==MILLER:
            for k in range(4):
                coil(h,x+.491*s,28.729+.697*sin(k*1.9)-.373*k,-1.673+1.657*k,
                     1.122+.084*k,s*(17*k-13))
        elif j in (NETWEAVER,FACTOR,HERBALIST):
            root=.381 if j==HERBALIST else -.126
            lock(h,root+s*1.969,31.429,-3.376,1.636,3.718,1.788,s*54)
            lock(h,x*.901,30.246,-3.163,1.318,2.791,1.741,s*18)
            lock(h,x+.407*s,29.253,-2.867,1.384,1.926,1.337,s*39)
            lock(h,x+.619*s,27.919,-2.878,.793,1.409,.966,-s*26)
            for i in range(3):
                coil(h,x,28.937-.724*i,1.826*i,1.341,s*(9+i*18))
        elif j in (TUTOR,COURIER,ASSAYER,LOOKOUT):
            root=.49 if j in (TUTOR,COURIER) else -.707
            lock(h,root+1.659*s,31.529,-3.362,1.746,3.816,1.618,58*s)
            lock(h,x*.983,30.338,-3.109,1.489,2.846,1.629,s*24)
            if j==TUTOR:
                lock(h,x+.779*s,29.666,-2.621,1.283,2.761,1.621,s*58)
                if s<0:
                    lock(h,x-.826,28.264,-2.772,.713,2.159,.961,-s*24)
                    lock(h,x-.813,26.982,-2.713,.58,1.221,.616,s*23)
            else:
                lock(h,x*.889,28.087,-2.407,1.126,3.943 if j==LOOKOUT else 2.491,1.228,-s*4)
                lock(h,x+s*.714,28.977,1.08,1.862,4.134,2.904,-s*27)
        elif j in (BEEKEEPER,SURVEYOR):
            for k in range(7):
                t=k*.579
                coil(h,sin(t)*s*(w*.553+.614),30.918-1.022*sin(t*1.2)+.516*cos(9*t),
                     -3.681*cos(t),1.154,s*17*(k-4))
            for k in range(3):
                coil(h,x+.431*s,28.554-k*.916,.749+1.34*k,1.328,s*34)
        elif j==RUNESMITH:
            for k in range(3):
                stream(h,((x*.46,32.6,-2.859+k*.86),(x,32.367,-2.181+k*.938),
                        (x+.37*s,31.603,1.432+k*.696),(.569*s+1.913,31.816,4.427)),
                       K,1.986,1.964,.259)
        elif j==PAPERMAKER:
            lock(h,x*.94,29.367,-2.212,.776,3.639,1.142,s*11)
            lock(h,x*.527,31.486,-3.042,1.408,4.046,1.878,s*74)
        elif j==SHEPHERD:
            for k in range(4):
                t=k*1.57
                lock(h,x*(.329+k*.269),32.431-.617*k+.417*s,-2.467+k*.571,
                     1.686,3.536+.491*cos(t),2.746,s*(-22-11*k))
                lock(h,x*.946,28.249+.47*k,k+.212,1.372,3.53,2.232,-s*(49-k*5))
        elif j in (DELVER,BOATWRIGHT,LIGHTKEEPER):
            lock(h,x*.973,29.549,-2.131,1.112,3.736,2.316,s*9)
            lock(h,x,28.142,1.752,1.83,4.117,2.486,-s*24)
            if j==DELVER:
                lock(h,x*.683,30.366,-3.123,1.218,2.197,1.478,s*17)
    if j==NETWEAVER:
        braid(p,[(3.4,27.4,1.12),(3.91,26.04,-.442),(4.11,24.924,-2.11),
                 (4.11,23.33,-2.856),(3.776,21.52,-3.273),(3.54,19.879,-3.61),
                 (3.36,18.147,-3.872)],1.143,(2,4,6))
    elif j==FACTOR:
        braid(p,[(2.74,27.718,2.173),(3.747,26.125,2.442),(4.413,24.357,2.789),
                 (5.311,22.899,2.93),(6.146,20.967,3.161),(6.91,19.044,3.223),
                 (7.343,17.247,3.174),(7.92,15.377,3.153),(8.164,13.679,3.121),
                 (8.561,11.811,2.727)],1.283,(9,))
    elif j==HERBALIST:
        braid(p,[(3.062,27.682,.765),(3.816,26.129,-.127),(4.362,24.677,-1.744),
                 (4.769,22.866,-2.939),(5.114,21.337,-3.514),(5.227,19.694,-3.918),
                 (5.189,18.056,-4.186),(5.447,16.361,-4.179)],1.078,(7,),True)
        bloom(h,3.162,30.79,-3.977,.521,'sift','canary')
        strip(h,'shamrock',(3.117,30.664,-3.613),(4.711,32.113,-2.809),.627,.386)
    elif j in (TUTOR,COURIER):
        pony(p,j)
    elif j==RUNESMITH:
        bevel(h,G,2.083,31.168,4.258,2.717,2.896,1.427,.197,rz=16)
        b=h.joint('queue',2.083,31.21,4.212)
        for k in range(8):
            t=k*pi/4
            stream(b,((2.26,31.112,4.332),(3.227+1.213*cos(t),31.246+1.231*sin(t),5.978),
                      (4.174+2.611*cos(t),30.827+2.667*sin(t),7.219),
                      (5.329+2.828*cos(t),30.629+2.941*sin(t),7.481)),
                   K,1.517,1.753,.219)
        p.motion.append(('queue',(6.494,3.77,3.646),.216))
    elif j==PAPERMAKER:
        coil(h,.847,33.391,2.327,1.881,1)
        bevel(h,G,1.442,32.854,3.268,2.309,1.107,2.136,.19,rz=18)
        bevel(h,G,1.863,33.353,2.119,6.984,.273,.321,.212,rz=-19)
        stream(h,((1.429,33.276,3.217),(2.634,32.049,4.289),
                  (3.996,29.012,4.317),(4.264,25.311,4.947)),K,1.757,1.798,.21)
    elif j==ASSAYER:
        for k in range(7):
            t=k*pi*2/7
            coil(h,2.297+2.367*cos(t),31.317+2.138*sin(t),3.734,1.539,31+k*22)
    elif j==LOOKOUT:
        a=h.joint('queue',1.013,29.672,3.089)
        stream(a,((1.039,29.664,3.073),(2.526,28.693,4.742),
                  (4.967,26.643,5.157),(6.617,24.067,6.117)),K,3.546,3.114,.279)
        stream(a,((2.417,28.776,4.361),(5.961,27.341,5.237),(8.657,27.079,4.561),
                  (10.877,25.582,4.117)),F,1.556,.496,.183)
        p.motion.append(('queue',(4.433,5.816,4.879),.237))
