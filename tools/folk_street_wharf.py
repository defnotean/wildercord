"""Four harbour families, including independent line, catch and creel joints."""
from math import cos,sin,pi
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,S,U,panel,PALM as Y
from folk_window_seams import belt,skirt,chart
from folk_window_caps import cap,brass
from folk_inns import B,L,C,W,I,M
from folk_city import D


def embroidery(p,f):
    """The four original hems are painted on a 26 by 18 loom. Use
    the same palette indices as the threads in the sleeve and sash."""
    v=f.v
    mat=(A,F,A,F)[v]
    sea=[['.']*26 for _ in range(18)]
    def stitch(x,y,rows):
        for j,row in enumerate(rows):
            for i,k in enumerate(row):
                if k!='.' and 0<=y+j<18 and 0<=x+i<26:sea[y+j][x+i]=k
    if v==0:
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
        stitch(2,1,(
            '.........ffffffff....',
            '......ffffwwwwwfff...',
            '....fffwwww...fff.f..',
            '...ffww...ww..ff..ff.',
            '..ffw...bb.ww.....f..',
            '..fw...bb...w........',
            '.ff...bb....w...ff...',
            '.fw..b....f......ff..',
            'ff..b..fffff......ff.',
            'f..bb.ff...fff.....f.',
            'f..b.ff..b...ff..ff..',
            '...b.f..bb....fff....',
            '..bb....b............'))
        for i in (1,4,22):stitch(i,2+i%4,('f',))
    elif v==2:
        for k in (2,21):
            for i in range(18):stitch(k,i,('h',))
        stitch(9,2,(
            '...hh...',
            '..h..h..',
            '..h..h..',
            'hhffffhh',
            '...hh...',
            '...hh...',
            'f..hh..f',
            'hh.hh.hh',
            '.hffffh.',
            '...hh...'))
    else:
        stitch(2,2,(
            '....ff..........ff....',
            '..fff............fff..',
            '.ff....f......f....ff.',
            '.ff...ff......ff...ff.',
            '..ffff..f....f..ffff..',
            '....f..ffffffff..f....',
            '....ffffffffffffff....',
            '.fff..fffffffffff.fff.',
            'f...ff.wwwwwwww.ff...f',
            '...f....ff..ff....f...',
            '..f....f......f....f..'))
    for k in (() if not v else (-6,7,20)):
        stitch(k,12 if v==0 or v==3 else 13,(
            '...ffff........',
            '..ff..ff.....ff',
            '.ff.ww.ff..wff.',
            'ff.wwww.fffff..',
            'f.wbbbbwwwww..b',
            'wwwbbbbbbbbbwww'))
    inks={'h':('straw',2),'f':(L,3),'w':('mist',2),'b':('sea',2),
          'd':('shingle',2),'e':('shingle',3)}
    p.rig.texture('apron',26,18,lambda x,y:inks.get(sea[y][x]))
    low=(5.239,4.147,5.743,6.861)[v]
    top=15.773
    wide=(12.336,11.341,11.624,11.164)[v]
    z=(-5.877,-5.034,-4.754,-4.812)[v]
    if v==2:
        panel(p.skirt,mat,(-3.171,low,z-.537,6.218),(-1.823,top,-3.497,3.639),
              d=.926,face='apron')
    else:
        panel(p.skirt,mat,(0,low,z,wide),(0,top,-f.depth*.5-.862,f.waist+.923),
              d=.781,face='apron',fall=.061 if v==0 else -.039)


def cargo(a,v,X):
    if v==0:
        # One fresh catch. The tail is in the fist and the longer belly
        # hangs free down the side of the coat, pivoting on the wrist.
        x=-X
        bands(a,['gull','gull','silver','gull','links'],
              R(Y-15.637,.821,1.196,.157,x,-1.174),
              R(Y-14.117,2.726,2.357,.481,x,-1.174),
              R(Y-9.683,4.561,3.566,.797,x,-1.154),
              R(Y-6.213,4.573,3.639,.751,x,-1.234),
              R(Y-2.839,2.317,2.149,.484,x,-1.187),
              R(Y+.616,1.231,1.472,.218,x,-1.164))
        for s in S:
            strip(a,'links',(x,Y+.397,-1.291),(x+s*1.611,Y+2.536,-1.137),.811,1.182,
                  end=(1.369,1.477))
            strip(a,'gull',(x+s*2.03,Y-9.149,-1.141),
                  (x+s*2.871,Y-7.077,-1.169),1.211,1.373,end=(.327,.251))
            bevel(a,'canary',x+s*.766,Y-12.741,-2.339,.941,1.184,.479,.191,rz=17*s)
            bevel(a,I,x+s*.781,Y-12.681,-2.61,.663,.819,.311,.186)
        for k in range(5):
            a.box('mist',x-.916,Y-5.881-k*1.141,-2.927,.717,.629,.347,rz=16*k)
    elif v==1:
        # A silver stringer of two red sea bream to go with the fan.
        for s in S:
            x=-X+1.78*s
            strip(a,B,(-X,Y,-1.033),(x,Y-4.216,-1.638),.376,.428)
            a.hoop(G,x,Y-4,-1.64,.76,.43,.41,n=7)
            y=Y-6.71+.88*s
            strip(a,G,(x,Y-3.311,-1.591),(x,y+1.799,-1.617),.291,.311)
            bands(a,[C,'ochre',C],R(y-2.197,1.139,1.269,.239,x-s*.58,-1.531),
                  R(y-.699,3.097,2.492,.631,x-s*.22,-1.511),R(y+1.389,2.979,2.539,.596,x+s*.197,-1.57),
                  R(y+2.238,1.477,1.639,.391,x+s*.317,-1.524))
            a.box(W,x+s*.16,y+.26,-2.44,2.6,.86,.67,rz=-11*s)
            a.box(L,x+s*.41,y+1.37,-2.59,1.03,1.04,.6)
            a.box(I,x+s*.41,y+1.37,-2.93,.69,.69,.31)
            for j in S:a.box(C,x+.73*j-s*.76,y-2.56,-1.74,1.31,2.36,1.28,rz=37*j)
    elif v==2:
        # A ring of stamped weights for the hand balance.
        a.hoop(M,-X,Y-2.3,-1.79,2.71,.69,.78,n=12)
        for j in range(3):
            x=-X-2.35+2.09*j
            y=Y-5.84+(j-1)**2
            a.box(M,x,y,-1.71,.48,3.82,.69)
            a.box(D,x,y-1.32,-1.71,1.94,2+j*.81,1.99)
            a.box(G,x,y-2.51-j*.35,-1.71,2.06,.59,2.16)
            a.box('silver',x,y-1.36,-2.75,.97,.91,.37,rz=45)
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



def creel(p,x):
    b=p.pack
    bands(b,['saddle','straw','saddle'],R(12.741,8.477,5.521,1.157,x,5.316),
          R(13.533,8.814,5.888,1.318,x,5.419),R(23.918,10.431,6.624,1.316,x,5.683),
          R(24.816,10.729,6.927,1.311,x,5.711))
    for n in range(7):
        bevel(b,'lock' if n%3 else 'saddle',x,13.727+n*1.612,5.447+.056*n,
              9.063+.267*n,.643,6.256+.166*n,.198)
    for n in range(6):
        u=n-2.5
        strip(b,'saddle',(x+u*1.513,13.134,8.324),(x+u*1.877,24.059,9.089),.39,.421)
    for n in range(3):
        u=x+(n-1)*3.823
        v=25.323+(n%2)
        bevel(b,'gull',u,v,5.653,3.127,3.877,2.943,.236,rz=11-16*n)
        bevel(b,'silver',u,v+1.127,5.431,2.034,2.011,2.668,.243,rz=31)
        b.box(I,u+.242,v+1.211,4.033,.798,.84,.336)
        b.box(W,u+.474,v+1.437,3.83,.293,.279,.182)
    a=b.joint('creel',x,24.887,9.211)
    bevel(a,'straw',x,24.932,5.693,11.166,1.213,7.524,.188,rx=34,pivot=a.point)
    bevel(a,'marigold',x,25.354,5.691,11.398,.428,7.643,.181,rx=34,pivot=a.point)
    p.motion.append(('creel',(8.21,0,0),.34))


def oilskins(p,f,tool):
    creel(p,-2.614)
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
    bevel(a,A,0,17.947,-3.849,9.266,3.316,1.291,.147,rz=3)
    belt(p,f,'saddle','straw',.11,1.02,angle=-4,plain=True)
    a=p.head
    bands(a,F,R(30.284,9.677,8.674,1.922,.436,.171,-.12),
          R(31.782,10.157,9.011,2.122,.616,.358,-.117),
          R(33.686,8.591,8.113,2.01,1.034,.644,-.07),
          R(34.273,5.497,6.096,1.558,1.339,.821,-.08))
    bevel(a,'indigo',.041,31.151,-.013,10.287,1.391,8.912,.209,rz=-8)
    for n in range(9):
        u=n-4
        bevel(a,F,u*1.092,31.127-.16*u,-4.621+.052*u*u,1.021,1.519,
              .621,.169,ry=-u*7,rz=-8)
        strip(a,F,(u*1.06,31.524-.16*u,-4.327+.056*u*u),
              (.817+u*.783,33.763-.081*u,-3.312+.063*u*u),.729,.531,end=(.473,.391))
    bevel(p.body,'berryred',0,24.163,-.329,10.876,2.11,7.463,.221,rz=-7)
    for s in S:
        strip(p.body,'claret',(s*4.834,24.381,-2.288),(-.617,22.269,-4.154),1.464,1.497)
    # Folded lines cascade over the shoulder. The free end in the hand
    # is an actual curved diamond net, articulated separately for rowing.
    a=p.pack
    for n in range(3):
        path=[(2.646+n*1.239,22.624,5.386),(4.914+n*.761,24.894,1.553),
              (5.263+n*.737,24.833,-2.048),(5.784+n*.791,21.788,-3.284),
              (6.448+n*.819,18.756,-4.111)]
        a.path('flax' if n==1 else 'straw',path,.694,.714,.22)
    def point(n,k):
        return (x+.113+k*.986+(n%2)*.487+.643*sin(.449*n),Y+2.817-1.457*n+.34*cos(k),
                -.417+.27*(k-2)**2+.223*n)
    for n in range(8):
        for k in range(5):
            for q in (0,1 if n%2 else -1):
                if 0<=k+q<5:
                    tool.beam('straw' if n%2 else 'flax',point(n,k),point(n+1,k+q),.271,.314,.109)
    for k in (0,4):tool.path('canary',[point(n,k) for n in range(9)],.47,.514,.122)
    for k in range(2):
        u=x-1.364-k*1.316
        strip(tool,'straw',(x,Y,-1.076),(u,Y-2.817+k,-1.11),.251,.283)
        bevel(tool,'ruby',u,Y-3.217+k,-1.114,1.149,1.649,1.231,.219)
        bevel(tool,U,u,Y-4.016+k,-1.117,1.227,.767,1.331,.221)


def rustle(p,f,night=False):
    # Contrast cuffs, crossed collar and broad sash on both shore coats.
    accent='plum' if night else 'blue'
    skirt(p,f,F,4.171 if night else 2.816,14.896,9.127,folds=8,edge='cream')
    motif=chart(p,'branch',[
        '   w         w',
        '  wvw   w   vw',
        '  vww  vww  w',
        '   wvw ww  vw',
        '      wv  wv',
        '  w    www  w',
        '  wvw  ww  ww',
        '    wwwwwwww',
        '       ww',
        '       ww'])
    for s in S:
        x=s*f.shoulder
        panel(p.skirt,A,(s*6.154,5.393,-1.673,5.056),(s*3.142,16.046,-.717,2.416),
              d=5.983,fall=.141*s,face=motif)
        strip(p.body,U,(s*2.877,24.732,-1.561),(-s*.634,19.563,-2.766),.737,.798)
        strip(p.body,'berryred',(s*3.132,24.591,-1.323),(-s*.337,19.146,-2.861),.679,.721)
        b=p.arms[s]
        panel(b,A,(x+s*.779,15.917,-1.111,4.829),(x,23.317,-.347,3.641),
              d=3.767,fall=s*.21,face=motif)
        bevel(p.fore[s],U,x,14.872,-.139,4.094,.717,4.603,.239)
    bevel(p.body,accent,0,16.044,-.229,f.waist+1.842,2.647,f.depth+1.302,.192,rz=-2)
    bevel(p.body,'lapis' if not night else 'violet',0,16.811,-.241,
          f.waist+1.926,.714,f.depth+1.394,.192,rz=1)
    bevel(p.trim,accent,-1.427,16.448,-3.431,1.784,1.781,1.417,.199,rz=11)
    for s in S:
        strip(p.trim,accent,(-1.29,16.318,-3.673),(-1.33+1.23*s,12.34,-4.124),1.069,.814)


def shoremist(p,f,tool):
    rustle(p,f)
    creel(p,2.922)
    h=p.head
    for n in range(6):
        r=18.319-2.819*n
        y=31.319+.879*n
        cut(h,'rush',R(y,r,r,.271*r),R(y+1.123,r-2.314,r-2.314,.241*(r-2.314)))
    bevel(h,'rush',0,31.489,.049,18.528,.567,18.511,.268)
    for j in range(16):
        t=j*22.5
        strip(h,'crumb',(8.912*cos(t*pi/180),31.681,8.941*sin(t*pi/180)),
              (1.321*cos(t*pi/180),36.112,1.332*sin(t*pi/180)),.318,.339)
    for s in S:
        x=s*6.953
        charm=h.joint('shell'+str(1+s),x,31.951,-4.277)
        y=27.577-s*1.326
        strip(charm,'ruby',(x,31.921,-4.288),(x,y,-4.311),.21,.239)
        bevel(charm,'ruby',x,31.431,-4.476,1.039,.981,.917,.241,rz=35)
        for q in S:
            charm.hoop('ruby',x+q*.611,31.081,-4.676,.481,.211,.242,n=6)
        strip(charm,'ruby',(x,31.239,-4.476),(x+s*.337,29.334,-4.643),.241,.258)
        for n in range(4):
            bevel(charm,'flax' if n%2 else U,x+(n-1.5)*.286,y,-4.28,.437,
                  1.661,.638,.214,rz=(n-1.5)*21)
        p.motion.append((charm.name,(9,6,5),.26*s))
    x=f.shoulder
    for n in range(-5,6):
        pivot=(x,Y,-1.048)
        tool.box('saddle',x,Y+2.487,-1.028,.387,5.439,.446,rz=n*11,pivot=pivot)
        tool.box('mist' if n%2 else U,x,Y+5.577,-1.047,1.318,3.291,.436,rz=n*11,pivot=pivot)
        tool.box('gull',x,Y+7.109,-1.094,1.474,1.133,.521,rz=n*11,pivot=pivot)
    bevel(tool,G,x,Y,-1.391,.571,.627,.398,.199)


def pilot(p,f,tool):
    h=p.head
    bands(h,A,R(30.881,9.674,8.964,2.183,0,.106,.069),
          R(32.271,10.241,9.319,2.033,0,.162,.061),
          R(33.497,12.213,10.011,2.416,.11,.261,.05),
          R(34.474,10.679,9.379,2.354,.184,.489,.037),
          R(34.839,8.497,7.641,1.979,.317,.617,.027))
    bevel(h,F,0,31.329,0,10.854,.683,9.692,.247,rz=4)
    bevel(h,'deep',0,30.914,-4.121,9.464,.619,3.471,.239,rz=4,rx=-6)
    bevel(h,F,0,30.858,-5.633,9.017,.293,.696,.232,rz=4)
    brass(h,0,33.169,-5.148,.784,.419)
    skirt(p,f,A,4.424,15.813,9.311,folds=8,edge=G)
    belt(p,f,'saddle',B,0,1.465,angle=-7)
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
        for n in range(2):
            a.hoop('straw' if n else 'saddle',s*3.837,18.723,5.613+n*1.817,
                   5.927-.451*n,1.258,2.369,n=16)
        for k in range(3):
            bevel(a,C if k==1 else U,s*9.346,17.459+1.427*k,5.398,2.872,1.512,3.013,.173)
    x=f.shoulder
    strip(tool,'marigold',(x,Y+.491,-1.131),(x,Y-2.977,-1.158),.483,.527)
    bevel(tool,G,x,Y-2.717,-1.133,6.163,.498,.682,.197)
    for s in S:
        u=x+s*2.916
        for k in (-1,0,1):
            strip(tool,G,(u,Y-2.796,-1.149),(u+k*1.072,Y-5.487,-1.067),.141,.169)
        cut(tool,'marigold',R(Y-6.118,1.831,1.693,.419,u,-1.074),
            R(Y-5.411,2.791,2.716,.562,u,-1.079))
        bevel(tool,G,u,Y-5.444,-1.079,2.921,.329,2.873,.187)


def diver(p,f,tool):
    rustle(p,f,True)
    h=p.head
    cap(h,'ruby',31.198,10.584,9.893,3.587,-9)
    bevel(h,C,-.393,31.964,.077,10.882,1.249,10.109,.239,rz=6)
    bevel(h,'ruby',-.613,34.818,-3.431,2.317,2.477,2.137,.221,rz=-31)
    for s in S:
        strip(h,'ruby',(-.631,34.917,-3.46),(-.617+s*3.014,35.611,-2.671),1.742,2.183,
              end=(2.516,3.246))
        h.hoop(G,s*1.841,31.981,-4.721,1.308,.388,.793,n=9)
        bevel(h,'seaglass',s*1.846,31.98,-4.656,2.47,2.47,.931,.214,rz=17)
        h.box('silver',s*1.866+.567,32.391,-5.163,.406,1.119,.174,rz=-37)
        a=p.arms[s]
        for k in range(2 if s==1 else 1):
            u=s*(f.shoulder+.986*k)
            y=23.828+.472*k
            z=-2.343+2.743*k
            bevel(a,'sedge',u,y,z,2.617,2.543,2.697,.275,rz=11)
            bevel(a,'canary',u,y,z,2.716,.277,2.736,.253,rz=11)
            bevel(a,'canary',u,y,z,.318,2.67,2.813,.147,rz=-17)
            a.box(W,u+.561,y+.686,z-1.347,.436,.516,.264)
    a=p.pack
    for k in range(6):
        bevel(a,'lapis',-2.661,13.111+2.411*k,6.697,11.137,.668,7.127,.212)
        a.box('lapis',-7.673+2.023*k,19.247,10.14,.528,12.462,.578)
    for s in S:
        bevel(a,'canary',-2.66,19.18+s*6.277,6.693,11.328,.752,7.313,.217)
        for n in range(3):
            a.box('lapis',-2.659+s*5.369,19.181,4.831+2.071*n,.608,12.239,.614)
        bevel(a,'ruby',-2.781+s*3.664,21.441,6.763,2.711,2.613,3.191,.183,rz=s*23)
    bevel(a,'pepper',-2.736,19.118,6.627,7.243,3.844,4.239,.214)
    x=f.shoulder
    b=tool.joint('bait',x,Y,-1.178)
    b.hoop(G,x,Y-1.291,-1.141,1.493,.413,.561,8)
    bevel(b,'light',x,Y-5.127,-1.12,3.696,4.106,3.637,.182)
    bevel(b,'canary',x,Y-5.133,-1.117,3.736,2.139,3.714,.213)
    for m in S:b.box('light',x+m*.673,Y-5.11,-3.013,.419,4.026,.213)
    for n in S:
        bevel(b,'marigold',x,Y-5.139+n*1.952,-1.121,4.291,.928,4.318,.179)
        bevel(b,G,x,Y-5.146+n*2.421,-1.121,3.321,.559,3.312,.213)
        for s in S:
            bevel(b,G,x+s*1.638,Y-5.121,-1.127+n*1.677,.343,4.213,.347,.116)
    p.motion.append(('bait',(14,6,5),.12))


def wharf(p,f):
    x=f.shoulder
    tool=p.grip[1].joint('carried_net',x,Y,-.24)
    (oilskins,shoremist,pilot,diver)[f.v](p,f,tool)
    a=p.grip[-1].joint('cod',-x,Y-.3,-1.06)
    cargo(a,f.v,x)
    embroidery(p,f)
    p.motion.append(('cod',((9,13,5),(6,18,9),(3,4,4),(8,14,12))[f.v],.23+f.v*.13))
