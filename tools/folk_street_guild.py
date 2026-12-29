"""The guild counter, fur mantle, forge and herbalist."""
from math import cos,sin,radians
from carving import ring as R,cut,bands,strip,bevel
from folk_window_cut import A,F,G,S,L,U,B,D,panel,PALM as Y
from folk_window_seams import belt,skirt,pouch,border,chart,goldleaf
from folk_window_caps import brass,leaf


def badge(p):
    # The registration seal on the guild doors and its stamped impression.
    return chart(p,'keepers',[
        '   11    11   ',
        '  132    231  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  13  22  31  ',
        '  1222332221  ',
        '     1321     ',
        '      12      ',
        '      21      ',
        '      1       '])


def scroll(b,x,y,z,w=1,lean=0):
    center=(x,y,z)
    def roll(ink,dy,r,h):
        bevel(b,ink,x,y+dy*w,z,r*w,h*w,r*w,.222,pivot=center,rz=lean)
    roll(U,0,1.524,5.766)
    for s in S:
        roll('wash',s*2.726,1.596,.322)
        roll(D,s*2.916,.964,.146)
        roll(U,s*3.016,.483,.132)
    roll(L,.36,1.77,.741)
    roll(B,.576,1.822,.236)


def quill(b,x,y,z,tip='heather'):
    stem=[(x+.161,y-2.977,z),(x-.115,y+2.064,z),
          (x-.419,y+5.816,z+.194),(x-1.718,y+8.37,z+.208)]
    b.path(D,stem,.279,.281)
    strip(b,'ink',stem[0],(x+.273,y-3.446,z),.277,.27,end=(.064,.064))
    for s in S:
        for k in range(5):
            u=x-.132-.143*k*k*.41
            v=y+2.237+k*1.012-.149*s
            w=1.377-.084*k if s==1 else 1.392-.167*k
            strip(b,'cream' if k<4 else tip,(u,v,z-.048),
                  (u+s*w-.467,v+1.726,z+.081),1.093,.716,end=(.436,.48))
    strip(b,'wash',stem[1],stem[2],.164,.693)
    strip(b,'wash',stem[2],stem[3],.129,.542)
    bevel(b,G,x-.056,y+.234,z,.492,1.146,.578,.214)


def phial(b,x,y,z,ink,size):
    def r(t,q):return R(y+size*t,q*size,q*size,.189*size*q,x,z)
    bands(b,['gull','mist','silver','silver'],r(-1.211,1.95),r(-1.074,2.447),r(.693,2.398),
          r(1.232,1.126),r(1.617,1.162))
    bevel(b,L,x,y+size*1.761,z,1.02*size,.658*size,1.068*size,.212)
    bevel(b,ink,x,y-.211*size,z,2.391*size,1.471*size,2.47*size,.233)
    b.box('white',x+.57*size,y+.211*size,z-1.268*size,.256*size,.648*size,.13)
    b.box('white',x+.346*size,y+.46*size,z-1.281*size,.313*size,.212*size,.116)


def shawl(p,f,ink,edge,dy=0):
    a=p.cape
    q=f.chest
    d=f.deep
    y=20.327+dy
    cut(a,ink,R(y-.773,q+5.291,d+4.268,1.681,0,.89),
        R(24.676,q*.881,d*.971,.961,0,.447))
    bevel(a,ink,0,24.234,.188,q*.866,2.004,d*1.083,.259)
    for s in S:
        x=s*(q*.5+.614)
        panel(a,ink,(x,y,-d*.416,4.02),(s*1.57,24.488,-d*.372,2.733),
              d=2.673,fall=-s*.227)
        strip(a,ink,(x,y,-d*.576),(s*.243,22.121+dy,-d*.511-1.298),2.091,1.468)
        strip(a,edge,(x,y-.723,-d*.576-.72),(s*.139,21.251+dy,-d*.511-1.765),.337,.363)


def register(p,f):
    x=f.shoulder
    crest=badge(p)
    a=p.grip[1]
    # Open book. Paired vellum blocks, three tipped leaves, two scored
    # boards and a ribbon meet at the spine rather than forming a slab.
    for s in S:
        v=-s*19
        hinge=(x,Y+.063,-1.798)
        def board(ink,dx,dy,z,w,h,d,face=None):
            bevel(a,ink,x+s*dx,Y+dy,z,w,h,d,.135,pivot=hinge,
                  ry=v,rz=7*s,north=face)
        board(F,2.461,2.24,-1.821,4.928,5.347,.451)
        board(U,2.37,2.332,-1.23,4.672,4.919,.773)
        board(A,2.411,2.312,-.727,4.857,5.131,.194)
        for k in range(3):
            board('cream',2.348,4.511+.117*k,-.671+.164*k,4.457,.294,.42)
        board(G,4.497,4.48,-2.059,.673,.787,.181)
        board(G,4.508,.01,-2.061,.641,.697,.181)
        board(G,2.387,2.32,-2.071,2.727,2.592,.226)
        board(F,2.392,2.373,-2.193,2.377,2.262,.158,crest)
    bevel(a,D,x,Y+2.197,-1.724,.789,5.489,1.463,.222)
    for k in range(3):bevel(a,G,x,Y+.36+k*1.834,-1.741,.942,.28,1.591,.19)
    strip(a,'berryred',(x+.491,Y+1.172,-1.421),(x+.426,Y-1.266,-.958),.424,.163)
    quill(p.grip[-1],-x,Y,-1.161)
    shawl(p,f,A,G,.171)
    a=p.trim
    panel(a,G,(0,19.128,-4.166,1.174),(0,22.718,-4.198,3.281),d=.627)
    panel(a,A,(0,19.417,-4.567,1.102),(0,22.451,-4.579,2.846),d=.238,face=crest)
    for s in S:
        strip(a,G,(s*1.248,22.397,-4.294),(s*3.217,24.139,-2.269),.271,.354)
        strip(a,D,(s*.697,16.281,-2.584),(s*5.494,12.218,-2.636),.771,.531)
    belt(p,f,D,'lock',0,1.693)
    low=4.487 if f.girl else 7.811
    skirt(p,f,F,low,16.467 if f.girl else 13.073,9.95,folds=11)
    a=p.skirt
    panel(a,U,(0,low+1.292,-5.213,7.21),(0,16.611,-2.647,4.821),d=.694)
    panel(a,A,(0,low+2.489,-5.571,6.743),(0,16.483,-2.977,4.47),d=.648)
    panel(a,A,(0,low+2.713,-5.97,6.494),(0,low+4.237,-5.579,6.14),d=.161,face=border(p))
    for s in S:pouch(p.pack,s*6.276,11.631,-1.683,3.312,4.232,2.586,roll=s*8)
    phial(p.pack,4.941,11.726,-4.467,'frost',.982)
    strip(p.pack,B,(4.827,13.469,-3.611),(4.119,15.776,-2.571),.432,.422)
    for n in range(2):scroll(p.pack,-5.476+n*1.371,12.012,-3.94,.827,-24+n*11)
    for s in S:
        bevel(p.arms[s],A,s*x,22.533,.103,4.536,3.224,4.779,.216,rz=s*17)
        bevel(p.arms[s],G,s*x,21.163,.124,4.672,.261,4.832,.172,rz=s*17)
    # The blue bow sits at the curl's root, just behind the near ear.
    b=p.head.joint('ribbon',3.922,28.616,3.836)
    bevel(b,A,4.267,28.628,3.881,2.123,2.11,2.311,.227)
    for s in S:
        strip(b,A,(4.166,28.597,3.565),(7.127,28.392+s*1.379,3.22),1.632,1.816,
              end=(2.741,2.413))
        strip(b,A,(4.871,28.821,3.682),(6.437+1.374*s,24.893+s*.714,3.846),1.418,1.17)
        bevel(b,G,6.421+s*1.361,24.929+s*.71,3.856,1.572,.558,1.261,.164,rz=s*11)
    p.motion.append(('ribbon',(5.3,3.14,4.76),.36))


def keeper(p,f):
    x=f.shoulder
    crest=badge(p)
    belt(p,f,D,B,0,2.469)
    skirt(p,f,A,6.413,15.012,10.067,folds=8)
    a=p.cape
    panel(a,F,(0,3.254,5.034,23.278),(0,24.837,2.391,12.736),d=3.129)
    a.box(G,0,3.551,5.064,23.476,.831,3.323)
    for s in S:
        panel(a,A,(s*10.147,3.597,-.451,6.264),(s*6.267,24.031,-.181,3.941),d=9.062,
              fall=s*.214)
        panel(a,G,(s*9.307,3.776,-5.134,6.257),(s*6.127,23.178,-4.048,3.661),d=.592,fall=s*.214)
        panel(a,A,(s*9.416,4.711,-5.661,5.019),(s*6.09,22.842,-4.541,2.839),d=.64,fall=s*.21)
        panel(a,A,(s*9.686,5.383,-6.132,4.517),(s*8.316,11.631,-5.853,3.899),
              d=.234,face=crest,fall=s*.213)
        strip(p.skirt,G,(s*3.459,5.741,-5.217),(s*2.981,15.932,-4.376),.317,.412)
        strip(p.body,L,(s*.629,17.664,-4.067),(s*4.589,23.326,-3.498),1.069,1.049)
    a=p.cape
    # Soft mantle of separate fur tufts. Stack two rows on the near
    # shoulder so the collar rises against the neck, then falls in tips.
    for n in range(15):
        t=radians(-31+n*17.286)
        x0=8.298*cos(t)
        z=4.716*sin(t)
        y=25.627-1.483*abs(cos(t))
        bevel(a,'cream' if n%2 else U,x0,y,z,3.333,3.332,3.677,.271,ry=14*n,rz=-23*cos(t))
        strip(a,'cream',(x0,y+.42,z-.78),(x0+.976*cos(t),y-1.814,z-1.182),1.947,2.181,
              end=(1.063,1.316))
    line=goldleaf(p)
    for s in S:
        for index,(dx,h,z) in enumerate(((4.83,25.567,-2.227),(6.872,25.081,-3.378),
                (8.231,24.017,-3.043),(9.394,23.421,-1.873))):
            bevel(a,'cream',s*dx,h,z,3.427,2.716,3.796,.273,
                  rz=-s*(14+index*4),ry=s*(12-index*7))
            strip(a,'pique' if index%2 else U,(s*(dx-.627),h+.36,z-.921),
                  (s*(dx-.267),h-1.821,z-1.693),1.992,2.103,end=(1.517,1.337))
            strip(a,'cream',(s*(dx+.079),h-.591,z-1.274),
                  (s*(dx+.671),h-2.741,z-1.931),1.839,2.083,end=(.786,1.037))
        panel(a,A,(s*5.339,17.327,-5.114,5.327),(s*4.473,22.967,-4.064,4.412),
              d=1.132,face=line)
        strip(a,G,(s*7.923,17.541,-5.428),(s*2.634,17.871,-5.597),.639,.542)
        strip(a,G,(s*2.756,17.671,-5.564),(s*3.139,22.519,-4.895),.349,.511)
    panel(p.trim,'cream',(-2.436,9.526,-5.582,3.031),(-1.884,16.991,-4.516,3.114),d=.716)
    brass(p.trim,-2.167,14.214,-5.357,1.079,.429)
    bevel(p.trim,'berryred',-2.187,14.183,-5.734,2.514,2.457,.642,.237,rz=17)
    bevel(p.trim,'ruby',-2.151,14.187,-6.049,1.691,1.591,.377,.203,rz=37)
    for s in S:
        strip(p.trim,'berryred',(-2.241,14.043,-5.693),
              (-2.241+.342*s,11.681+.376*s,-5.992),.417,.347)
    a=p.grip[1]
    bevel(a,D,x,Y-2.518,-1.077,1.08,30.704,1.164,.252)
    for dy,h in ((-17.887,1.412),(-10.736,.768),(3.877,.772),(11.433,1.311)):
        bevel(a,G,x,Y+dy,-1.077,1.656,h,1.621,.202)
    # The key bow is open in the centre. Short teeth engage the lower shaft.
    path=[(-1.503,11.734),(-3.231,13.341),(-3.231,15.211),(-1.397,15.641),
          (-1.397,17.314),(1.397,17.314),(1.397,15.641),(3.231,15.211),
          (3.231,13.341),(1.503,11.734),(-1.503,11.734)]
    a.path(G,[(x+q,Y+d,-1.044) for q,d in path],1.081,1.954,.361)
    a.box(G,x,Y+12.711,-1.062,.927,2.431,1.298)
    a.box(G,x,Y+13.879,-1.062,2.306,.78,1.164)
    a.path(G,[(x,Y-12.489,-1.072),(x+3.127,Y-12.489,-1.072),
              (x+3.127,Y-14.697,-1.072),(x+1.327,Y-14.697,-1.072)],1.134,1.494,.38)
    scroll(p.grip[-1],-x,Y,-1.286,1.248,23)


def forge(p,f):
    # Diagonal leather fastening, burnished buckles, a scorched breast,
    # ash, long tongs and the hand towel tucked into the right hip.
    a=p.body
    for s in S:
        strip(a,F,(s*4.171,18.491,-4.114),(s*4.671,24.891,-2.391),1.557,1.265)
        strip(a,F,(s*4.653,24.859,-2.361),(s*4.785,24.857,2.936),1.539,1.167)
        strip(a,F,(s*4.771,24.826,2.891),(s*4.044,16.064,4.227),1.468,1.028)
        bevel(a,G,s*4.337,20.438,-4.514,1.538,.556,.398,.17,rz=s*7)
    panel(a,A,(0,15.684,-3.89,11.014),(0,21.013,-4.176,9.604),d=1.029)
    strip(a,B,(-2.691,16.513,-4.796),(3.398,21.797,-4.184),1.552,.689)
    bevel(a,G,-.028,18.894,-4.929,2.097,2.19,.529,.158,rz=41)
    bevel(a,F,-.028,18.894,-5.265,1.212,1.311,.263,.134,rz=41)
    belt(p,f,F,B,0,1.914)
    a=p.skirt
    skirt(p,f,F,4.979,17.537,10.691,folds=8)
    a=p.trim.joint('work_apron',0,16.127,-4.192)
    panel(a,A,(-.844,5.276,-5.883,12.761),(-.191,16.244,-4.187,9.923),d=.931,fall=.085)
    panel(a,'kiln',(-2.317,9.291,-5.773,7.106),(-1.593,15.595,-4.767,6.087),d=.712,fall=-.081)
    for n in range(18):
        x=4.14-1.763*(n%6)+.346*cos(n)
        y=5.837+1.139*(n//6)+.471*cos(3*n)
        z=-6.423+(y-5.321)*.131
        a.box('breadcloth' if n%3 else 'lock',x,y,z,.611+.124*(n%4),.736,.196,rz=19*n)
    a.hoop('links',2.173,13.211,-5.729,1.389,.484,.762,9)
    for s in S:
        strip(a,'iron',(2.164,12.129,-5.643),(2.177+s*.792,6.177,-6.471),.536,.669)
    bevel(a,'silver',2.164,11.735,-6.079,.724,.727,.273,.159)
    pouch(p.pack,7.06,11.628,-2.397,4.688,6.466,3.773,roll=8)
    for k in range(3):
        panel(a,U,(4.381+k*.741,5.998+.361*k,-5.833+.369*k,1.211),
              (4.283+k*.528,14.829,-4.022+.183*k,1.131),d=1.071,fall=-.327)
        a.box('plum',4.39+k*.747,7.692+.323*k,-6.179+.339*k,1.271,.427,.247,rz=-18)
    x=f.shoulder
    b=p.grip[1]
    bevel(b,B,x,Y+2.714,-1.317,1.274,14.848,1.227,.198)
    bevel(b,D,x,Y-3.497,-1.307,1.673,1.191,1.648,.191)
    bevel(b,'mallet',x,Y+8.437,-1.237,5.573,4.239,7.64,.209)
    for s in S:
        bevel(b,'gear',x,Y+8.438,-1.298+s*3.622,5.816,4.497,.927,.174)
        bevel(b,'links',x,Y+8.438,-1.298+s*4.026,5.361,4.141,.457,.186)
        b.box('marigold',x+s*2.064,Y+10.611,-1.472,.341,.263,2.697)
        b.box('marigold',x+s*2.814,Y+9.65,-2.824,.137,.534,1.133,rx=s*16)
    b.box('marigold',x,Y+10.621,-2.194,1.727,.287,.747,ry=29)


def wisteria(b,x,y,z,n,scale=1):
    b.beam('seaweed',(x,y+.677*scale,z),(x+.516*scale,y-1.092*n*scale,z+.179),.231*scale)
    for k in range(n):
        y0=y-.966*k*scale
        u=x+.184*k*scale
        for s in S:
            r=scale*(1.139-k*.099)
            bevel(b,'heather' if (k+s)%2 else 'frost',u+s*r*.561,y0+.173*s,z-.392*r,
                  1.113*r,1.293*r,1.228*r,.257,rz=s*36)
        bevel(b,'frost',u,y0-.431*scale,z-.811*scale,.864*scale,.919*scale,.88*scale,.243,rz=41)


def herbalist(p,f):
    shawl(p,f,A,'shamrock')
    for s in S:
        bevel(p.arms[s],F,s*f.shoulder,22.641,.112,4.472,3.532,4.984,.201,rz=s*24)
        bevel(p.arms[s],A,s*f.shoulder,21.203,.071,4.879,.531,5.108,.171,rz=s*24)
    belt(p,f,D,L,-.429,1.993)
    low=3.474 if f.girl else 6.754
    skirt(p,f,'cream',low,13.351,8.312,folds=9,edge=U)
    for s in S:
        x=6.453*s
        y=low+1.212+s*.341
        a=p.skirt
        panel(a,F,(x,y,-.048,5.71),(s*2.891,15.66,.147,2.823),d=7.404,fall=s*.24)
        panel(a,A,(x,y+.632,-3.778,4.873),(s*2.911,15.313,-1.893,2.048),
              d=1.191,fall=s*.261)
        strip(a,'shamrock',(s*4.927,y+.49,-4.383),(s*1.336,14.917,-2.477),.422,.388)
        pouch(p.pack,x,12.348,-1.953,3.973,4.967,3.016,roll=s*11)
        for k in range(4):
            leaf(p.pack,x+(k-1.5)*.576,14.023,-1.318+.511*(k%2),1.364,3.626+.651*(k%2),
                 (k-1.5)*33,'shamrock','seaweed')
    a=p.skirt
    panel(a,F,(3.511,6.141,-4.493,7.236),(-1.538,15.288,-2.443,5.888),d=.867,fall=.519)
    strip(a,A,(-.116,4.33,-5.057),(7.028,8.013,-4.851),.486,.498)
    wisteria(p.pack,7.381,13.823,-2.936,4,.942)
    for n,ink in enumerate(('shamrock','frost')):
        x=3.076-n*2.614
        strip(p.trim,D,(x,14.878,-3.089),(x,12.214+n*.668,-4.617),.626,.634)
        phial(a,x,11.168+n*.53,-4.798,ink,1.027-n*.138)
    a=p.head
    for n in range(5):
        t=(n-2)*1.566
        bevel(a,A if n%2 else F,t+.837,33.033-.154*t,.039,
              2.892,3.246+.629*cos(.691*t),8.849+.911*cos(t*.596),.203,rz=-3-7*n)
    bevel(a,A,1.182,32.07,-.083,10.486,.989,10.317,.18,rz=-8)
    panel(a,F,(5.211,26.574,2.341,3.543),(2.949,32.821,1.114,3.361),d=3.189,fall=-.663)
    bevel(a,'shamrock',5.217,27.641,2.417,3.49,.546,3.211,.164,rz=-33)
    sprig=a.joint('sprig',4.471,30.047,-2.677)
    wisteria(sprig,4.398,30.413,-2.779,5,.929)
    for n in range(3):
        leaf(sprig,4.36,25.811,-2.463,.818,3.437,129+n*23)
    p.motion.append(('sprig',(6.721,4.147,5.277),.33))
    # Stone mortar with its own lip. Lash the stone to the pressed palm.
    x=f.shoulder
    a=p.grip[1]
    bands(a,['gear','iron','links'],R(Y+.36,3.419,3.533,.776,x,-.476),
          R(Y+1.016,4.316,4.261,.932,x,-.496),R(Y+3.376,5.136,5.178,1.161,x,-.506),
          R(Y+3.879,5.437,5.439,1.137,x,-.516))
    bevel(a,'iron',x,Y+3.811,-.51,5.814,.689,5.893,.207)
    bevel(a,'gear',x,Y+4.163,-.51,4.911,.119,4.969,.222)
    strip(a,'links',(x-.182,Y+3.991,-.619),(x-1.781,Y+7.238,-.621),1.065,1.059)
    bevel(a,'iron',x-1.839,Y+7.321,-.622,1.39,1.162,1.42,.208,rz=24)
    b=p.grip[-1]
    strip(b,'seaweed',(-x-.467,Y-1.469,-.981),(-x+1.092,Y+3.931,-1.044),.288,.351)
    leaf(b,-x+.921,Y+3.408,-.968,.926,2.327,47)
    leaf(b,-x+.881,Y+3.776,-1.102,.927,2.436,-51)
    wisteria(b,-x+1.769,Y+3.417,-1.141,3,.687)


def guild(p,f):
    (register,keeper,forge,herbalist)[f.job](p,f)
