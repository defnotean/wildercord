"""Mulberry paper, the hive, lambing field and herbalist's garden."""
from math import sin,cos,pi
from carving import ring as R,cut,bands,bevel,strip
from folk_window_cut import A,F,G,B,D,S,panel,PALM as Y
from folk_window_caps import bloom,leaf
from folk_window_seams import chart,skirt,pouch,belt
from folk_street_guild import wisteria
from folk_road_cut import PAPERMAKER
from folk_road_work import SUPPORT
from folk_road_seams import bead,ties,basket,tassel


def moss(a,x,y,z,q=1,lean=0):
    for k in range(7):
        t=k*2.71
        v=.719+.259*cos(t)
        bevel(a,'trefoil' if k%3 else 'arbor',x+q*.81*cos(t),y+q*.61*sin(t),z+q*.561*sin(2*t),
              v*q*1.547,v*q*1.641,v*q*1.77,.246,rz=21*k+lean,ry=41*k)


def papermaker(p,f):
    a=p.body
    for s in S:
        strip(a,F,(s*2.137,24.919,-1.179),(-s*.931,21.891,-3.167),1.334,1.037)
        panel(p.cape,F,(s*4.881,10.193,2.714,6.482),(s*2.911,24.498,1.314,4.418),
              d=4.592,fall=.217*s,lean=-.257*s)
        panel(p.cape,'trefoil',(s*5.877,12.948,2.011,5.167),
              (s*4.073,24.624,1.422,4.293),d=4.754,fall=.19*s)
        for k in range(4):
            moss(p.cape,s*(4.31+k*.866),24.766-3.376*k,1.217+k*.679,1.439,s*7)
        for k in range(7):
            x=s*(1.694+k*.874)
            low=9.114+.529*k%1.1
            strip(p.cape,'sift',(x,low-1.481,3.611),(x*.943,low+1.873,3.361),.387,.663)
        b=p.arms[s]
        strip(b,A,(s*f.shoulder,24.374,0),(s*f.shoulder,19.434,1.273),4.671,4.437)
        for k in range(3):
            moss(b,s*(f.shoulder+.377+k*.379),24.912-1.727*k,-1.277+.426*k,1.114)
        b=p.fore[s]
        if s>0:
            for k in range(2):
                bevel(b,F,s*f.shoulder,15.772+1.631*k,0,
                      5.409-.456*k,.613,5.746-.174*k,.21,rz=s*4)
    skirt(p,f,A,4.28,13.321,8.522,folds=9)
    for s in S:
        panel(p.skirt,A,(s*2.171,4.389,-4.234,4.32),(s*1.219,16.473,-2.629,2.536),
              d=.941,fall=s*.186)
        panel(p.skirt,F,(s*4.31,9.014,-2.546,3.889),(s*2.756,16.764,-1.878,3.127),
              d=1.789,fall=.196*s)
        for n in range(5):
            x=s*(2.874+.732*n)
            strip(p.skirt,'cream',(x,9.192+.117*n,-3.343),(x+s*.121,7.683+.273*(n%3),-3.652),
                  .332,.429)
    belt(p,f,'canvas',F,wide=.967,plain=True)
    for s in S:
        panel(p.skirt,'bast',(s*1.157,7.611+.727*s,-4.813,1.139),
              (s*.362,17.267,-2.911,.946),d=.494)
    # Paper fibres are painted at the loom. The two rails pass through
    # both fists in chest space and leave the entire illuminated sheet free.
    origin,right,left,_=SUPPORT[PAPERMAKER]
    b=p.body.joint('grip_screen',*origin[:3])
    x,y,z=origin[:3]
    def paper(u,v):
        k=(u*19+v*41+u*v*131)%97
        if (u+v*2//3)%17 in (0,1) and k<87 or (u-v//3)%9==3 and k<56:
            return 'white',3 if k<37 else 2
        return 'sift',2 if k%9 in (0,2,5) else 3
    p.rig.texture('fibres',20,27,paper)
    bevel(b,'cream',x,y+.416,z,6.897,9.871,.337,.094,north='fibres',south='fibres')
    for dx,dy,dz in (right,left):
        u=x+dx
        bevel(b,D,u,y+.387,z-.3,.746,10.81,.797,.217)
        bevel(b,'reed',u+.139,y+.396,z-.706,.269,10.133,.222,.19)
    for s in S:
        v=y+.421+s*5.161
        bevel(b,'lock',x,v,z-.314,8.099,.846,.879,.177)
        for k in S:
            bevel(b,'reed',x+k*3.51,v,z-.314,.617,1.161,1.173,.198)
            b.box(G,x+k*3.51,v,z-.927,.266,.271,.184)


def beekeeper(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    bands(h,A,R(29.836,17.477,15.741,3.816),R(30.671,17.197,15.423,3.971),
          R(32.537,12.641,11.561,2.871),R(34.192,8.733,8.137,2.271),
          R(35.414,5.136,4.813,1.211),R(35.818,3.221,3.317,.979))
    for k,(y,w,d) in enumerate(((29.987,17.749,15.884),(31.331,15.946,14.273),
                                 (32.769,12.489,11.413),(34.087,9.139,8.57),(35.09,6.591,6.149))):
        bevel(h,'canary' if k%2==0 else 'light',0,y,0,w,.38,d,.237)
    # Open diamond veil. The front two panels are folded to the sides,
    # leaving the eyes and speaking face entirely clear.
    a=h.joint('veil',0,29.921,0)
    def knot(k,r):
        t=-pi*.258+(k+.5*(r%2))*pi*.092
        return ((8.344+r*.293)*cos(t),29.861-1.342*r,(7.636+.31*r)*sin(t))
    for r in range(5):
        for k in range(17):
            for u in (0,1 if r%2 else -1):
                if 0<=k+u<17:
                    a.beam('sift',knot(k,r),knot(k+u,r+1),.128,.142,.037)
    for k in range(16):strip(a,'canary',knot(k,5),knot(k+1,5),.362,.381)
    for k in (0,16):
        strip(a,G,knot(k,0),knot(k,5),.223,.239)
    p.motion.append(('veil',(.777,.637,1.157),.116))
    b=p.body
    for s in S:
        strip(b,A,(s*2.929,24.711,-1.532),(-.777*s,20.159,-3.329),1.487,.862)
        strip(b,'reed',(s*3.441,24.317,-1.698),(s*.049,20.173,-3.398),.222,.313)
    strip(b,A,(-2.671,24.716,-2.189),(.486,20.223,-3.447),1.498,1.376)
    strip(b,'reed',(-2.671,24.716,-2.443),(.486,20.224,-3.954),.239,.337)
    strip(b,F,(2.788,24.716,-1.811),(.069,20.376,-3.272),.918,1.114)
    belt(p,f,D,'lock',wide=1.164,plain=True)
    bevel(p.trim,'bast',0,17.32,-.129,7.63,.769,5.721,.218)
    ties(p.trim,-.331,17.239,-3.253,'bast',1.127)
    skirt(p,f,F,6.053,14.433,9.324,folds=8)
    def wax(x,y):
        i=(x+(y//8%2)*3)%6
        k=y%8
        if (i in (0,5) and k in (2,3,4,5)) or k in (1,6) and i in (1,4) or k in (0,7) and i in (2,3):
            return 'bast',4
        return A,3 if (y//8+x//6)%2 else 2
    p.rig.texture('wax',16,24,wax)
    for s in S:
        x=s*3.227
        panel(p.skirt,A,(x,8.292,-4.73,4.831),(s*1.771,16.849,-2.766,2.717),
              d=.683,fall=-s*.203,face='wax')
        panel(p.skirt,A,(x,8.173,-4.771,4.886),(x*.924,8.879,-4.617,4.771),
              d=.803,fall=-s*.201,lean=-s*.199)
        panel(p.skirt,F,(s*1.077,8.143,-5.023,.689),(s*.238,16.469,-3.029,.486),d=.483)
    pouch(p.trim,-4.691,12.962,-3.711,3.417,3.187,2.266,strap='reed')
    basket(p.trim,6.439,13.128,-1.447,4.416,3.97,3.814,3)
    strip(p.trim,D,(3.013,17.442,-1.946),(5.787,14.886,-1.226),1.023,.919)
    for k in range(3):
        bevel(p.trim,A,5.411+1.108*k,15.417+.56*(k%2),-1.432,
              1.391,2.431,1.127,.204,rz=17*k-13)
    b=p.grip[-1]
    x=-6.98
    z=-1.009
    strip(b,B,(-f.shoulder,Y+1.671,z),(-f.shoulder,Y-1.176,z),.813,.817)
    for s in S:
        strip(b,'brass',(-f.shoulder,Y+1.239*s,z),(x,Y+1.341*s,z),.381,.478)
    bellows=b.joint('bellows',x+1.487,Y+1.383,z)
    bevel(bellows,'kiln',x+1.671,Y,z,.561,3.411,2.119,.168,rz=9)
    bands(b,'kiln',R(Y-1.863,2.756,2.667,.693,x,z),
          R(Y+1.428,2.814,2.741,.669,x,z),R(Y+2.797,.651,.633,.169,x,z))
    for y,w in ((Y-1.728,3.033),(Y+1.376,3.032),(Y+2.669,1.071)):
        bevel(b,'falcon',x,y,z,w,.369,w,.224)
    bevel(b,'brass',x,16.634,z,.587,1.041,.576,.243)
    b.joint('smoke_socket',x,17.16,z)


def fleece(a,x,y,z,q,angle):
    bevel(a,A,x,y,z,2.067*q,1.946*q,2.179*q,.231,rz=angle,ry=angle*.691)
    bevel(a,'cream',x-.267*q,y+.501*q,z-.271*q,
          1.768*q,1.364*q,1.858*q,.212,rz=angle+17,ry=angle*1.214)
    bevel(a,A,x+.393*q,y-.377*q,z-.442*q,
          1.644*q,1.611*q,1.611*q,.211,rz=angle-19)


def shepherd(p,f):
    b=p.cape
    cut(b,A,R(8.092,17.774,4.741,1.177,0,5.387,.137),
        R(24.674,11.829,5.629,1.491,0,1.489))
    # Four rows of overlapping fleece across the back, with a front split
    # at the leading arm to accommodate the moving crook.
    for j in range(5):
        w=6.284+j*.721
        for k in range(7):
            t=pi*(k-.22)/6
            fleece(b,w*cos(t),23.691-3.031*j+.637*cos(7*k)+.613*cos(t),
                   2.889+.574*j+sin(t)*3.281,1.366+.117*cos(j*4+k*3),19*k+11*j)
    for s in S:
        for k in range(5):
            u=s*(1.317+1.689*k)
            y=22.633+.71*sin(k*.76)-1.222*k
            z=-3.613+.587*max(0,k-1)
            fleece(b,u,y,z,1.327+sin(3*k+s)*.129,17*k+19*s)
            fleece(b,u,y+2.171,z+.926,1.313,7*k+31*s)
    a=p.body
    bevel(a,F,0,24.136,.183,8.681,2.619,6.993,.234,rz=-6)
    for s in S:
        strip(a,F,(s*3.754,24.68,-1.562),(-1.244,21.216,-4.714),2.023,1.937)
        strip(a,'seine',(s*4.01,24.921,-1.759),(-.849,22.772,-5.113),1.131,1.743)
    panel(a,F,(-1.511,19.837,-6.022,.873),(0,24.837,-3.111,8.131),
          d=1.599,fall=-.517,lean=-.217)
    strip(a,'lap',(-1.271,20.816,-6.271),(3.947,23.972,-3.711),.791,.82)
    strip(a,F,(-1.419,21.538,-5.971),(-3.843,23.786,-3.719),1.033,.84)
    belt(p,f,D,'bast',angle=-3)
    pouch(p.trim,1.183,14.898,-4.113,4.471,3.291,2.226,roll=-9,strap='reed')
    for s in S:
        panel(p.skirt,'bast',(3.172*s,9.883,-3.856,5.387),(s*1.574,15.94,-3.13,3.112),
              d=.729,fall=-s*.311)
    a=p.grip[1]
    x=f.shoulder
    z=-1.009
    bevel(a,'lock',x,Y-4.517,z,1.079,26.06,1.069,.194)
    arc=[(x,Y+8.391,z),(x+1.379,Y+10.381,z),(x+1.511,Y+12.083,z),
         (x+.211,Y+13.48,z),(x-2.174,Y+13.511,z),(x-3.332,Y+12.294,z),
         (x-3.184,Y+10.614,z),(x-2.057,Y+10.514,z),(x-2.008,Y+11.394,z)]
    for i,(u,v) in enumerate(zip(arc,arc[1:])):
        strip(a,'reed' if i==3 else 'lock',u,v,1.151,1.176,lap=.38)
    for k in range(3):
        bevel(a,'bast' if k!=1 else B,x+.193*k,Y+7.516+.663*k,z,
              1.624,.511,1.581,.225,rz=19-8*k)
    a=a.joint('chime',x+.561,Y+8.397,z)
    v=x+1.79
    strip(a,'stamp',(x+.561,Y+8.397,z),(v,Y+7.319,z),.369,.393)
    strip(a,B,(v,Y+7.319,z),(v,Y+5.718,z),.257,.316)
    a.hoop('marigold',v,Y+5.311,z,.511,.286,.336,7)
    cut(a,G,R(Y+2.584,2.616,2.49,.681,v,z),R(Y+5.089,1.313,1.337,.379,v,z))
    bevel(a,'marigold',v,Y+2.713,z,2.871,.427,2.79,.244)
    bead(a,v,Y+2.164,z,.693,'brass')
    p.motion.append(('chime',(11,7,16),.73))


def herbalist(p,f):
    a=p.body
    for s in S:
        strip(a,A,(s*2.131,24.737,-1.419),(-s*1.413,20.669,-2.759),.993,.788)
        strip(a,'bast',(s*1.973,24.886,-1.483),(-s*1.564,20.974,-3.059),.287,.336)
        strip(a,'reed',(s*3.144,23.937,-2.212),(s*3.231,24.758,2.917),.817,.792)
        strip(a,'lock',(s*3.454,24.429,2.816),(s*2.431,17.491,3.184),.961,.926)
    belt(p,f,'briar','reed',wide=1.417,plain=True)
    skirt(p,f,A,3.012,21.119,13.537,folds=13,edge=F,off=1.976,fall=-.133)
    chart(p,'queen',('......l......','.....lsl.....','..l..lsl..l..','..ll.lsl.ll..',
                     '..lfl.s.lfl..','...lflslfl...','....llsll....','......s......',
                     'll....s....ll','lfl...s...lfl','.lfll.s.llfl.','...lllslll...',
                     '......s......','..ll..s..ll..','...lf.s.fl...','....llsll....',
                     '......s......','......s......'))
    panel(p.skirt,'cream',(-2.881,5.931,-6.273,5.414),(.438,16.918,-2.777,3.284),
          d=.796,fall=.288,face='queen')
    panel(p.skirt,A,(6.031,2.899,-5.796,5.239),(1.567,16.716,-2.471,2.823),d=1.11,fall=.19)
    for i in range(3):
        x=2.639+2.108*i
        y=9.949+1.831*cos(4*i)
        strip(p.trim,D,(2.447,16.86,-3.22),(x,y,-5.82),.238,.261)
        if i==1:pouch(p.trim,x,y-.713,-5.726,2.278,2.119,1.49,roll=-11,strap='reed')
        else:tassel(p.trim,x,y,-5.817,.787,'reed','bast')
    b=p.pack
    basket(b,3.393,20.169,5.511,7.689,7.016,6.043,5)
    for s in S:
        strip(b,D,(s*2.573,22.791,3.373),(3.179+s*2.718,22.334,4.197),1.11,.908)
    # The basket follows the trunk. The stems bend from their actual
    # attachment, keeping blossoms behind the braid as the head turns.
    c=b.joint('garden',3.416,23.378,5.479)
    for k in range(8):
        t=2*pi*k/8
        x=4.721+4.746*cos(t)
        y=27.911+2.63*sin(t)
        z=5.337+2.86*sin(5*t)
        strip(c,'trefoil',(3.427+2.07*cos(t),22.119,5.271+1.378*sin(t)),(x,y,z),.291,.336)
        leaf(c,x,y-.594,z,1.493,2.72,39*cos(t),'briar','arbor')
        leaf(c,x-.157,y-.842,z,1.391,2.126,73*cos(t),'shamrock','trefoil')
    for k,(x,y,z) in enumerate(((7.123,26.636,3.836),(5.312,25.374,2.748),(6.29,28.467,4.239),
                                (4.86,26.877,3.966),(7.394,26.416,6.533))):
        bloom(c,x,y,z,.714 if k!=2 else .621,'sift' if k%2==0 else 'canary','ambercomb')
    wisteria(c,5.079,31.672,5.177,5,.836)
    p.motion.append(('garden',(2.37,3.91,2.02),.174))
    x=f.shoulder
    z=-1.396
    b=p.grip[1]
    bands(b,'links',R(Y+.606,3.796,3.733,.794,x,z),
          R(Y+1.313,4.873,4.691,1.216,x,z),R(Y+2.141,5.382,5.186,1.281,x,z))
    bevel(b,'trefoil',x,Y+2.163,z,4.688,.197,4.536,.247)
    for k in range(12):
        t=k*pi/6
        bevel(b,'links' if k%3 else 'misty',x+2.43*cos(t),Y+2.471,z+2.413*sin(t),
              .663,.983,1.526,.192,ry=-30*k)
    b=p.grip[-1]
    x=-x
    bevel(b,'links',x,Y-.787,-1.05,1.029,5.417,1.027,.246)
    bevel(b,'gear',x,Y-3.289,-1.05,1.421,1.246,1.39,.261)
    bevel(b,'misty',x,Y+1.76,-1.05,1.144,.664,1.184,.228)
