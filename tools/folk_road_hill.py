"""The coal face, market caravan, glyph bench and letter road."""
from math import cos,sin,pi
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,B,D,S,panel,PALM as Y
from folk_window_seams import chart,belt,pouch,skirt
from folk_window_caps import brass,star
from folk_street_guild import scroll
from folk_road_seams import vest,coil,tassel,bead,waves,basket


def delver(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    # Copper-peened tin helmet and recessed lamp, a bare ledge above the
    # raised palm. The six exposed rivets continue round the back.
    bands(h,'kiln',R(30.499,10.537,9.563,2.117),R(31.436,10.134,9.674,2.346),
          R(33.663,8.791,8.421,2.208),R(34.116,6.381,6.311,1.66))
    bevel(h,'falcon',0,30.71,-.153,11.337,.392,10.117,.238)
    for k in range(8):
        t=pi*k/4
        x,z=4.436*cos(t),4.226*sin(t)
        strip(h,'brass',(x*.786,33.642,z*.782),(x*1.074,30.991,z*1.041),.349,.514)
        bevel(h,'marigold',x*1.061,31.557,z*1.063,.493,.471,.582,.193)
    bevel(h,B,0,32.158,-4.431,7.71,1.104,.839,.143)
    bevel(h,'brass',-.323,32.131,-5.218,3.188,3.126,1.919,.271,rz=13)
    h.hoop('marigold',-.323,32.116,-6.193,1.413,.328,.612,10)
    a=h.joint('lit_helmet',-.323,32.129,-6.31)
    bevel(a,'lantern',-.323,32.133,-6.299,2.343,2.378,.626,.287)
    a.box('sift',-.681,32.354,-6.656,.873,1.897,.144)
    a.box('canary',-.344,32.214,-6.714,2.256,.147,.17)
    a=p.body
    for s in S:
        strip(a,D,(s*2.911,17.127,-3.328),(s*3.474,24.48,-2.658),.998,.984)
        strip(a,D,(s*3.473,24.465,-2.629),(s*3.241,24.448,1.946),1.056,.883)
        strip(a,D,(s*3.24,24.457,1.964),(-s*2.449,17.117,3.176),1.036,.919)
        bevel(a,'reed',s*2.893,18.771,-3.761,1.368,1.327,.497,.152,rz=-s*6)
    bevel(a,'clove',0,24.192,0,8.236,1.756,6.157,.296,rz=-6)
    for s in S:
        strip(a,'clove',(s*3.371,24.217,-1.552),(.387,22.512,-3.283),1.654,1.783)
    strip(p.cape,'clove',(2.854,24.318,2.231),(6.671,24.847,4.723),1.266,1.222)
    strip(p.cape,'clove',(6.492,24.847,4.668),(8.527,23.567,5.911),1.221,.883)
    belt(p,f,B,D,wide=1.847)
    bevel(p.trim,B,0,15.672,-.163,10.341,.814,7.387,.235,rz=7)
    pouch(p.trim,-4.376,14.192,-2.988,3.314,3.476,2.217,roll=8)
    pouch(p.trim,4.141,13.821,-2.817,3.439,3.821,2.137,roll=-8,strap=B)
    coil(p.trim,4.893,13.356,-4.397,1.841,.533,2)
    for x,ink in ((-4.971,'canary'),(-3.281,'gull'),(4.789,'bast')):
        p.trim.hoop(ink,x,15.717,-4.173,.979,.369,.438,8)
    for s,side in ((1,'right'),(-1,'left')):
        b=p.legs[s]
        bands(b,F,R(6.238,5.816,5.994,1.231,s*2.237),
              R(7.784,6.147,6.254,1.394,s*2.167),
              R(14.889,4.871,5.711,1.094,s*2.016))
        bevel(b,D,s*2.201,6.438,0,5.941,.532,6.286,.231,rz=5*s)
    chart(p,'gold_vein',('ajaaj....jq','..aqaj...j.','ja..aj..jaa','.a..jqaj..q','a.jq..a.jj.',
                       'q.aa.jq.a.','aaj....a.qj','..ajq.j..qa','qaja.ajj...','...aj.qj..j'))
    panel(p.skirt,'smock',(-3.831,6.94,-4.331,4.537),(-2.274,15.656,-3.417,3.677),
          d=.683,fall=-.127,face='gold_vein')
    for k in range(5):
        p.fore[1].box('smock',f.shoulder+.341*(k%3)-.461,16.211+.399*k,-1.538,
                      .64,.541,.258,rz=12+27*k)
    a=p.grip[1]
    x=f.shoulder
    bevel(a,'lock',x,Y-4.088,-1.009,1.038,13.526,.981,.221)
    bevel(a,B,x,Y-9.682,-1.008,1.352,1.376,1.214,.221)
    bevel(a,'iron',x,Y-10.927,-1.014,2.171,2.677,1.919,.258)
    for s in S:
        strip(a,'gear',(x+s*.771,Y-11.29,-1.01),(x+s*2.924,Y-11.11,-1.01),
              1.437,1.516,end=(1.071,1.421))
        strip(a,'silver' if s<0 else 'links',(x+s*2.824,Y-11.129,-1.01),
              (x+s*4.797,Y-9.93,-1.017),1.141,1.339,end=(.257,1.143))


def factor(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    pt=(.74,31.283,0)
    bands(h,A,R(30.521,13.166,11.041,2.924,.82,-.171),
          R(31.467,13.319,10.919,2.916,.646,.119),R(31.882,9.438,8.216,1.879,.407,.179),
          R(34.074,7.584,6.677,1.661,.578,.307),R(34.923,5.546,4.487,1.116,1.61,.659),
          rz=-13,pivot=pt)
    bevel(h,F,.519,32.117,.123,9.357,.611,8.091,.231,rz=-14,pivot=pt)
    strip(h,A,(2.268,34.13,.589),(5.736,33.233,1.368),
          3.669,3.676,end=(2.749,2.17))
    strip(h,A,(5.689,33.24,1.363),(7.591,30.117,1.311),
          2.618,2.123,end=(.84,.833))
    strip(h,'marigold',(7.588,30.166,1.315),(7.723,25.272,.422),.187,.241)
    star(h,7.723,25.271,.392,1.541,16)
    bead(h,7.651,26.743,.647,.643,G)
    tassel(h,7.923,24.447,.394,.476)
    a=p.body
    for s in S:
        panel(a,A,(s*1.641,17.426,-2.076,3.476),(s*2.373,24.233,-1.983,3.167),
              d=1.227,lean=.069*s)
        bevel(p.arms[s],A,s*f.shoulder,23.539,0,4.24,2.631,4.286,.232,rz=19*s)
        strip(a,A,(s*3.369,24.649,-.94),(s*.436,22.381,-2.628),1.826,1.377)
        strip(a,F,(s*2.427,24.613,-1.447),(-.873,22.896,-3.173),.823,.997)
    bevel(a,F,-.536,23.331,-2.039,4.411,.929,3.183,.261,rz=13)
    skirt(p,f,'cream',3.823,11.871,8.614,folds=8)
    skirt(p,f,A,4.987,14.973,9.981,folds=10,fall=-.158,edge='marigold',off=.611)
    panel(p.skirt,A,(3.462,3.36,-4.941,6.242),(1.017,17.796,-2.471,4.143),
          fall=-.315,d=1.139)
    for k in (0,1):
        panel(p.skirt,'ambercomb',(3.461,3.691+k*.715,-5.569,6.137),
              (3.437,3.974+k*.719,-5.551,6.091),fall=-.316,lean=-.316,d=.264)
    belt(p,f,D,B,angle=4)
    bevel(p.trim,D,0,16.731,-.117,7.367,.913,5.281,.27,rz=-8)
    brass(p.trim,.513,16.427,-3.019,.66,.193)
    strip(p.trim,G,(.323,16.363,-2.987),(-.191,12.077,-4.161),.293,.321)
    tassel(p.trim,-.173,12.478,-4.154,.697)
    chart(p,'stitched',('222222222222222','jj....122....jj','.j...21.12...j.',
                       '....j.121.j....','2111221.1221112','...j..121..j...',
                       '..j..21.12..j..','jj....121....jj','222222222222222'))
    bevel(p.trim,'clove',3.721,12.864,-4.557,5.221,4.783,2.491,.147,rz=5)
    bevel(p.trim,A,3.711,13.62,-5.911,5.378,2.691,.429,.096,rz=5,north='stitched')
    for k in range(5):
        tassel(p.trim,1.644+1.054*k,10.764+.091*k,-5.339,.621,F,G)
    pouch(p.trim,-4.783,14.126,-2.161,3.474,3.876,2.718,roll=9,strap='clove')
    for n in range(2):
        x=-4.485-2.767*n
        y=13.389-2.667*n
        strip(p.trim,'reed',(-2.189,17.757,-2.266),(x,y+.823,-4.24),.436,.488)
        basket(p.trim,x,y,-4.244,3.923,3.056,3.666,2)
        for k in range(6):
            t=2*pi*k/6
            bevel(p.trim,'bunting' if n else 'ambercomb',x+.938*cos(t),y+1.771+.176*cos(3*t),
                  -4.33+.911*sin(t),1.127,1.169,1.127,.19,rz=22*k)
        bevel(p.trim,'ruby' if n else 'light',x,y+2.139,-4.339,1.639,1.413,1.341,.243,rz=13)
    a=p.grip[-1]
    x=-f.shoulder
    z=-1.017
    bevel(a,D,x,Y-.761,z,.536,3.246,.559,.276)
    bevel(a,G,x,Y-1.917,z,.717,.979,.711,.234)
    b=a.joint('balance',x,Y-2.433,z)
    brass(b,x,Y-2.433,z,.593,.239)
    bevel(b,'marigold',x,Y-2.397,z,5.481,.266,.324,.219)
    for s in S:
        u=x+2.277*s
        a=b.joint('pan_'+str(s+2),u,Y-2.431,z)
        bead(b,u,Y-2.414,z,.557)
        for k in range(3):
            t=k*2*pi/3
            strip(a,'brass',(u,Y-2.391,z),(u+1.277*cos(t),Y-6.328,z+1.398*sin(t)),.151,.182)
        cut(a,'marigold',R(Y-7.016,2.279,2.271,.616,u,z),
              R(Y-6.397,3.18,3.192,.833,u,z))
        bevel(a,G,u,Y-6.349,z,3.281,.219,3.271,.297)
        p.motion.append((a.name,(3.79,1.62,3.06*s),.66+.1*s))


def runesmith(p,f):
    vest(p,f,D,B,'bast')
    skirt(p,f,F,6.37,13.414,8.624,folds=8)
    panel(p.skirt,D,(-1.647,7.095,-4.588,9.339),(-.998,16.714,-3.321,7.192),d=.917,fall=.079)
    belt(p,f,B,'lock',angle=-3)
    pouch(p.trim,-4.498,12.089,-4.027,4.546,3.627,2.167,roll=7,flap=False)
    for k in range(3):
        u=-5.477+k*1.136
        strip(p.trim,'lock',(u,12.979,-4.366),(u+.193,15.677-.301*k,-4.363),.517,.537)
        bevel(p.trim,'silver' if k==1 else 'iron',u+.199,15.951-.342*k,-4.397,
              .844,1.369,.773,.216,rz=-7)
    p.pack.box(B,2.616,19.366,4.857,4.648,8.642,4.617,rz=-16)
    for k in range(2):
        scroll(p.pack,5.276+2.187*k,23.888-.676*k,4.137,1.581-k*.284,23)
    for k in range(3):
        bevel(p.pack,D,2.223+k*.777,18.193+k*1.977,4.674,
              5.569,.791,5.228,.166,rz=-16)
    cut(p.cape,A,R(5.464,14.386,1.211,.218,0,6.162,.136),R(23.426,8.429,1.376,.247,0,2.965))
    chart(p,'idiom',('...vvvv...', '.vv..w..vv', '..vv.w.vv.', '....ww....', '..v.ww.v..',
                      '..........','..wwwww...', '..w...w...', '.wwwwwww..','.....w....',
                      '..vvvvv...', '.......v..', '.vvvvvvv..', '..........', '...vv.....',
                      '..vvv.ww..','..v.v.wv..','..v.wwww..','..v...vv..','..v...vv..',
                      '..........','.vvvvvvv..','.......v..','..vvv..v..','..v..wvv..'))
    panel(p.skirt,A,(2.869,7.044,-5.227,3.763),(2.736,17.391,-3.799,3.709),
          d=.769,fall=.172,face='idiom')
    panel(p.body,A,(2.687,16.884,-3.819,3.799),(3.353,24.74,-2.097,3.986),
          d=1.184,lean=.117,face='idiom')
    strip(p.body,A,(3.259,24.537,-2.684),(3.048,24.646,2.612),4.296,1.268)
    strip(p.body,B,(-3.677,24.537,-2.071),(.244,19.538,-3.616),1.383,1.136)
    brass(p.body,-1.113,21.158,-3.731,.524,.253)
    x=-f.shoulder
    z=-1.749
    a=p.grip[-1].joint('lit_glyph',x,Y+4.529,z)
    for s in S:
        for t in S:
            strip(a,'shimmer',(x+1.947*s,Y+4.388,z),(x,Y+4.388+t*1.724,z),.28,.319)
    strip(a,'shimmer',(x,Y+1.814,z),(x,Y+6.422,z),.344,.334)
    for k in range(7):
        t=k*pi*2/7
        a.box('wisp',x+3.172*cos(t),Y+4.552+2.711*sin(t),z+.55*sin(k*7),
              .316+.119*(k%2),.411,.427,rz=7*k)


def letter(a,x,y,z,q=1,angle=0):
    pt=x,y,z
    bevel(a,'sift',x,y,z,4.311*q,2.841*q,.398,.073,rz=angle)
    for s in S:
        a.box('canvas',x+1.064*q*s,y+.623*q,z-.217,2.477*q,.136*q,.162,
              rz=angle+30*s,pivot=pt)
        a.box('canvas',x+1.422*q*s,y-.988*q,z-.213,1.367*q,.094*q,.133,
              rz=angle-29*s,pivot=pt)
    bevel(a,'ruby',x,y,z-.304,1.162*q,1.137*q,.357,.291,rz=angle+17)
    bevel(a,'stamp',x,y,z-.528,.864*q,.863*q,.228,.253,rz=angle-9)
    a.box('indianred',x,y,z-.711,.347*q,.427*q,.141,rz=angle+34)


def courier(p,f):
    skirt(p,f,A,11.867,10.616,6.633,folds=7,edge='cream')
    for s in S:
        bevel(p.legs[s],B,s*2.073,8.632,-.042,4.649,3.677,4.976,.231)
        bevel(p.legs[s],'blackstone',s*2.073,7.217,-.073,4.773,1.266,5.143,.226,rz=s*4)
    panel(p.skirt,A,(-3.413,12.118,-2.359,5.947),(-1.388,17.488,-2.469,3.678),
          fall=.393,d=.886)
    belt(p,f,'lock',D,angle=6)
    a=p.body
    strip(a,B,(-2.784,24.309,-1.869),(-.186,20.354,-2.949),1.497,.813)
    strip(a,B,(-.223,20.431,-2.932),(4.457,15.477,-3.348),1.513,.832)
    brass(a,3.471,16.614,-3.764,.683,.257)
    a=p.trim
    # Travelling satchel has an independent shoulder hinge and webbing,
    # with two sealed letters left while the third is held out.
    b=a.joint('mailbag',4.581,16.424,-2.897)
    pouch(b,6.342,12.889,-3.517,7.311,5.542,3.829,roll=-13,flap=True,strap='lock')
    letter(b,5.941,15.727,-4.118,1.126,-16)
    letter(b,7.614,15.343,-4.386,1.067,9)
    bevel(b,B,6.227,13.768,-5.416,7.437,1.619,.779,.114,rz=-13)
    bevel(b,'ruby',6.623,13.631,-5.843,1.944,1.891,.566,.279,rz=33)
    bevel(b,'stamp',6.623,13.631,-6.171,1.117,1.127,.233,.243,rz=12)
    tassel(b,9.71,10.53,-3.766,.961,'marigold','ruby')
    p.motion.append(('mailbag',(-4.641,3.494,4.123),.467))
    a=p.body
    bevel(a,F,0,24.493,0,7.436,1.814,5.817,.232,rz=-7)
    strip(a,F,(-2.817,24.739,-1.471),(1.323,23.059,-2.896),1.39,1.477)
    strip(a,F,(1.21,23.143,-2.922),(3.939,24.687,-1.637),1.621,1.429)
    waves(p)
    b=p.cape
    panel(b,F,(9.331,20.469,6.154,8.877),(3.066,24.926,2.614,6.211),
          d=1.082,fall=.041,lean=-.179,depth=.136)
    panel(b,F,(14.417,20.071,7.188,7.179),(8.149,24.199,5.477,6.729),
          d=1.223,fall=.141,lean=.181)
    panel(b,F,(12.491,14.661,7.211,6.147),(9.214,22.697,5.823,9.718),
          d=.768,fall=-.181,lean=-.237,face='whitewater')
    panel(b,F,(7.126,15.663,6.911,4.189),(2.671,24.023,3.413,5.741),
          d=1.224,fall=-.219)
    a=p.grip[-1]
    letter(a,-f.shoulder+.196,Y+1.549,-1.189,1.19,-12)
