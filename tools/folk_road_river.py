"""Watermill, the two shore trades, and the sword tutor."""
from math import cos,sin
from carving import ring as R,cut,bands,bevel,strip
from folk_window_cut import A,F,G,B,D,S,panel,PALM as Y
from folk_window_seams import chart,skirt,belt,pouch
from folk_window_caps import brass,cap
from folk_road_seams import vest,coil,tassel,bead,waves,edging
from folk_road_work import SUPPORT
from folk_road_cut import NETWEAVER


def wheat(b,x,y,z,n,scale):
    for k in range(n):
        u=(k-(n-1)*.5)/n
        q=scale*(1-.176*abs(u)+.081*sin(k*7.53))
        top=(x+q*u*8.119,y+q*(7.193+.473*cos(6*k)),z+.81*sin(k*3.488))
        foot=(x-u*q*3.67,y-3.817*q,z-.563*cos(k*3))
        strip(b,'canary',foot,top,.264*q,.284*q)
        X,V,Z=top
        for r in range(3):
            side=(-1)**(r+k)
            end=(X+q*(u*1.133+.468*side),V+q*(r*.684-.298),Z)
            strip(b,'light' if r==2 else 'canary',
                  (X,V+q*(r*.684-1.224),Z),end,.762*q,.816*q,end=(.476*q,.522*q))
        strip(b,'saffron',(X,V+.663*q,Z),(X+u*1.638*q,V+2.227*q,Z),
              .592*q,.661*q,end=(.167*q,.176*q))


def miller(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    # Slouched cap, rolled leather brim and the same grain as the bundle.
    cut(h,B,R(30.523,12.417,9.134,2.261,.32,-.131),
        R(31.367,11.803,9.441,2.384,.32,.079),rz=-13)
    bands(h,A,R(30.857,12.327,9.869,2.142,.578,.163),
          R(32.216,12.178,9.999,2.631,.807,.347),
          R(33.428,9.886,8.627,2.087,.648,.372),
          R(34.016,7.774,6.349,1.736,.312,.442),
          rz=-12,pivot=(0,31.211,0))
    bevel(h,'kiln',-.916,31.317,-4.314,5.648,.893,1.426,.177,rz=-13)
    wheat(h,-3.634,31.683,-2.963,3,.356)
    strip(h,'reed',(-3.336,31.39,-3.168),(-6.821,33.767,-2.813),.231,.219)
    for k in range(3):
        bevel(h,'canary',-5.648-.623*k,33.142+.362*k,-2.889,.478,1.124,.594,.237,rz=46)
    a=p.body
    for s in S:
        u=3.843*s
        panel(a,A,(u,16.217,-3.811,4.917),(u,23.427,-3.829,3.723),d=1.254,lean=-s*.243)
        strip(a,'smock',(u,23.056,-3.726),(u*.801,24.781,-1.473),3.635,1.372)
        strip(a,A,(u*.801,24.769,-1.611),(u,24.253,2.143),3.614,1.312)
        panel(a,A,(u,16.328,3.127,5.457),(u*.831,24.173,2.269,4.486),d=1.413)
    bevel(a,B,0,20.326,-4.31,4.163,1.072,.486,.168,rz=3)
    for s in S:bevel(a,'brass',2.086*s,20.427,-4.677,.497,.512,.303)
    bevel(a,'reed',4.37,20.783,-4.412,1.73,1.899,.316,.084,rz=-6)
    for s in S:a.box('bast',4.386+s*.687,20.767,-4.61,.166,1.626,.106,rz=-6)
    skirt(p,f,A,6.276,15.572,9.842,folds=10)
    belt(p,f,B,D,wide=1.461,plain=True)
    chart(p,'flour',(
        '...........','...vv......','..vv.....q.','.vvvq...qqq','...vv......',
        '...........','.....jj....','...jjcj....','...jccjj...','....jj.....',
        '...........', 'vvvvv...vvv'))
    panel(p.skirt,F,(.289,5.856,-5.171,10.693),(0,16.726,-4.567,8.578),
          d=.737,face='flour',fall=.071)
    for j in range(3):
        u=4.291+j*.819
        panel(p.skirt,F,(u,10.107+.337*j,-5.411,.931),
              (u-.477,16.953,-4.374,1.138),d=.697,fall=.217)
        for v in (11.131,11.847):
            bevel(p.skirt,'berryred',u-.054,v+.267*j,-5.797,.961,.35,.187,.11,rz=13)
    pouch(p.trim,-5.472,13.623,-2.724,3.449,3.638,1.783,roll=7,strap=B)
    wheat(p.grip[-1],-f.shoulder,Y,-.964,11,1.061)
    # The brass scoop is open, with the flour banked below its rim.
    a=p.grip[1]
    x=f.shoulder
    strip(a,D,(x,Y+.461,1.213),(x,Y-.593,-3.381),1.073,1.142)
    bevel(a,'marigold',x,Y-.643,-3.27,1.542,1.522,.747)
    panel(a,'brass',(x,Y-3.634,-6.471,4.367),(x,Y-.816,-3.555,2.137),d=.693)
    for s in S:
        strip(a,'canary',(x+s*1.172,Y-.344,-3.516),(x+s*2.011,Y-2.068,-6.992),
              .479,.603,end=(.516,1.716))
        strip(a,G,(x+s*1.172,Y+.049,-3.499),(x+s*2.193,Y-1.736,-7.121),.249,.337)
    bevel(a,'sift',x,Y-1.653,-5.289,3.392,1.376,3.636,.237,rx=-27)
    bevel(a,'white',x-.144,Y-1.173,-5.239,2.669,1.124,2.913,.267,rx=-28)
    bevel(a,'canary',x,Y-2.993,-6.923,4.347,.429,.676,.163)


def fishnet(p):
    origin,right,left,_=SUPPORT[NETWEAVER]
    x,y,z=origin[:3]
    z-=.826
    b=p.body.joint('grip_net',*origin[:3])
    a=b.joint('cast_net',*origin[:3])
    extent=right[0]
    # Five successively shorter arcs, tied at the buoyant outer ropes.
    def knot(n,k):
        u=k/5-1
        return (u*(extent-n*.561),y-(1-u*u)*(4.284+n*.614)-n*.947,z-.563*(1-u*u))
    for n in range(5):
        for k in range(10):
            w=.352 if n in (0,4) else .197
            strip(a,'cream' if n else 'sift',knot(n,k),knot(n,k+1),w,w)
        if n:
            for k in range(11):
                strip(a,'cream',knot(n-1,k),knot(n,k),.238,.233)
    for s in S:
        x=s*extent
        for j in range(3):
            path=[(x,y+.136,z),(x+s*(.417+j*.469),y-3.618,z+.216*j),
                  (x+s*(.899+j*.479),y-7.184-j*.576,z-.187),
                  (x-s*(.186+j*.347),y-8.427-j*.652,z),
                  (x-s*(1.179-j*.473),y-4.771,z+.182),(x,y,z)]
            a.path('bast',path,.281,.267)
        u=x+1.051*s
        h=y-(10.114 if s>0 else 7.387)
        strip(a,D,(x,y,z),(u,h,z),.311,.359)
        bands(a,['ruby','berryred','cream'],R(h-1.316,1.426,1.331,.268,u,z),
              R(h-.714,2.619,2.437,.587,u,z),R(h+.174,2.717,2.681,.621,u,z),
              R(h+1.381,1.821,1.867,.452,u,z))
        bevel(a,D,u,h+1.417,z,.866,.734,.794,.208)


def netweaver(p,f):
    h=p.head
    bands(h,'cornflower',R(30.663,8.89,7.791,1.914,.32,.169),
          R(32.416,9.361,8.571,2.166,.721,.391),
          R(33.983,7.879,7.017,1.757,.921,.539),rz=-7,pivot=(0,31,0))
    for j in range(7):
        x=-2.872+.931*j
        bevel(h,'sift',x,32.479-.107*x+.19*(j%2),-4.081+.029*x*x,
              1.197,.277,.274,.168,rz=22-51*(j%2))
    bevel(h,'cornflower',4.631,30.176,2.841,2.621,2.211,2.767,.166,rz=21)
    for k in range(2):
        strip(h,'cornflower',(4.993,30.117,2.616),(7.664-k*.83,29.671-k*1.71,3.178),
              1.526,1.771,end=(1.189,1.347))
        strip(h,'cornflower',(7.612-k*.83,29.634-k*1.71,3.161),
              (8.376-k*1.531,28.83-k*2.798,2.834),1.286,1.283,end=(.503,.623))
    strip(p.body,'cream',(-3.392,24.878,-1.752),(-1.474,20.867,-2.783),1.043,.866)
    strip(p.body,'cream',(-1.497,20.864,-2.759),(1.139,18.347,-2.471),1.036,.753)
    skirt(p,f,A,2.999,16.38,10.13,folds=10,fall=-.046)
    waves(p)
    edging(p.skirt,A,3.171,16.797,10.721,'whitewater',h=4.121,drift=-.183,delta=-.071)
    bevel(p.body,A,0,19.541,-.094,7.187,1.774,5.289,.243,rz=5)
    belt(p,f,D,'reed',dy=-.771,wide=1.169,angle=2)
    pouch(p.trim,2.939,15.033,-3.647,3.289,3.219,1.813,roll=-12,strap='reed')
    strip(p.trim,'reed',(-.331,17.824,-3.171),(-.333,10.192,-4.484),.416,.454)
    tassel(p.trim,-.328,10.327,-4.577,.717,'reed','bast')
    fishnet(p)


def boatwright(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    cap(h,D,30.481,9.41,8.717,3.751,-7,.071)
    for i in range(8):
        u=i-3.5
        bevel(h,'cream',u*1.013,31.299-.11*u-.074*(i%2),-3.987+.066*u*u,
              1.273,1.627+.117*cos(i*3),1.663,.241,rz=9*(i%2)-9)
    for s in S:
        strip(h,B,(s*4.092,31.871,-.373),(s*4.974,26.157,.319),
              1.846,4.027,end=(1.786,3.898))
        strip(h,'canvas',(s*4.337,31.373,-2.361),(s*5.229,26.167,-1.819),
              .679,1.076,end=(1.278,.927))
        bevel(h,'bast',s*4.99,25.838,.234,2.29,.96,4.383,.184,rz=-s*13)
        strip(h,D,(s*5.223,25.553,-1.313),(s*5.497,24.238,-1.17),.347,.429)
    vest(p,f,B,D)
    belt(p,f,'blackstone',D,angle=3)
    skirt(p,f,A,7.953,13.386,9.391,folds=9)
    def check(x,y):
        if x%6==1 and y%5==1:return ('bast',2)
        if y%5==1 or x%6==1:return ('lock',3)
        return A,1 if x%6<3 or y%5<2 else 2+(x+y*3)%3//2
    p.rig.texture('check',9,16,check)
    for i in range(4):
        u=i-1.5
        panel(p.skirt,A,(u*3.057,8.013+.271*cos(i*7),-4.842+.424*u*u,3.551),
              (u*2.117,17.133,-3.316+.177*u*u,2.484),
              d=.99,face='check',fall=-.083)
    pouch(p.trim,3.876,13.087,-4.178,4.523,4.732,2.189,roll=-9,flap=False,strap=B)
    for i in range(3):
        u=2.416+1.109*i
        strip(p.trim,'iron' if i!=1 else 'lock',(u,14.238,-4.533),
              (u-.499,16.793-.371*i,-4.917),.657,.651)
        bevel(p.trim,'silver',u-.517,16.813-.371*i,-4.917,.737,.463,.743,.163,rz=11)
    coil(p.trim,6.047,11.521,-.923,1.988,.707,3)
    # A brass-ended tack hammer and one long paddle. The blade is carved
    # from three planks and has two continuous painted chevrons.
    x=f.shoulder
    a=p.grip[1]
    bevel(a,D,x,Y+1.871,-1.028,.767,7.888,.783,.239)
    for y in (Y+1.413,Y+3.724,Y+5.177):
        bevel(a,'marigold',x,y,-1.019,.993,.527,1.083,.207)
    strip(a,'brass',(x-1.183,Y+5.738,-1.029),(x+.216,Y+5.738,-1.029),.838,.987)
    strip(a,G,(x+.097,Y+5.738,-1.025),(x+1.324,Y+5.478,-1.027),
          .836,.921,end=(.416,.709))
    x=-x
    a=p.grip[-1]
    bevel(a,'wood',x,Y-6.861,-1.009,1.043,23.255,1.061,.214)
    bevel(a,'lock',x,Y-17.671,-1.009,1.864,2.05,1.887,.226)
    bevel(a,D,x,Y-17.473,-1.986,.223,1.017,.199,.16)
    bevel(a,D,x,Y+2.341,-1.009,1.577,.746,1.537,.219)
    for k in range(-2,3):
        u=x+.936*k
        bands(a,'wood' if k%2 else 'reed',
              R(Y+2.653,.492,.673,.093,x+k*.219,-1.009),
              R(Y+5.991,1.044,1.147,.196,u,-1.009),
              R(Y+13.681-.241*abs(k),1.021,1.224,.206,u,-1.009,.14*k))
        a.box('saddle',u-.414,Y+9.235,-1.61,.091,7.799,.119)
    for s in S:
        for k in range(2):
            strip(a,'cream',(x,Y+6.463+1.673*k,-1.631),
                  (x+s*2.327,Y+7.38+1.673*k,-1.631),.694,.203)


def tutor(p,f):
    h=p.head
    bevel(h,'marigold',0,30.576,-3.456,6.664,.488,.522,.26,rz=3)
    brass(h,-.391,30.612,-3.781,.392,.173)
    for s in S:strip(h,G,(s*3.224,30.563,-3.402),(s*3.831,30.172,-1.981),.353,.298)
    skirt(p,f,A,2.399,14.481,9.351,folds=11)
    waves(p,'smoke',True)
    waves(p)
    edging(p.skirt,A,2.71,15.273,9.913,'smoke',h=3.011)
    for i in (-1,1):
        panel(p.skirt,A,(i*.986,2.212,-5.446,1.853),(i*.633,17.282,-2.444,1.311),d=.774)
    a=p.body
    for s in S:
        strip(a,'hairline',(s*.173,22.489,-2.882),(s*2.177,24.793,-1.567),.849,.813)
        for k in range(4):
            bead(a,s*(1.739-k*.411),24.94-k*.419,-1.82-.387*k,.497,G if k!=2 else 'jade')
    brass(a,0,23.148,-3.176,.479,.226)
    belt(p,f,B,'marigold',dy=.039,wide=1.331)
    bevel(p.trim,G,0,19.062,0,6.37,.477,5.085,.194)
    for j in range(2):
        dx=1.391*j
        panel(a,F,(-1.642+dx,19.921,-2.958,2.272),
              (-4.826+dx,24.677,-2.027,2.144),d=.884,fall=-.257,lean=.277)
        panel(a,F,(1.614+dx,16.437,-2.739,2.176),
              (-1.744+dx,20.462,-2.93,2.262),d=.893,fall=-.294,lean=-.287)
    panel(p.skirt,F,(6.62,6.423,-4.824,4.041),(2.412,16.964,-3.051,3.861),
          d=1.146,fall=-.413)
    panel(p.skirt,F,(6.437,8.124,-5.468,4.569),(4.841,11.17,-4.796,4.149),
          d=.516,face='whitewater',fall=-.341,lean=-.342)
    p.trim.hoop('jade',-.673,14.686,-3.724,.786,.426,.464,9)
    strip(p.trim,G,(-.673,17.371,-3.177),(-.673,15.38,-3.736),.219,.238)
    strip(p.trim,'marigold',(-.673,13.976,-3.741),(-.673,12.516,-4.491),.284,.266)
    tassel(p.trim,-.673,12.734,-4.41,.847)
    a=p.grip[-1]
    x=-f.shoulder
    bevel(a,'nori',x,Y-5.371,-1.009,1.271,14.759,1.149,.213)
    for y in (1.734,-2.387,-12.168):
        bevel(a,'marigold',x,Y+y,-1.011,1.443,.986,1.446,.157)
        bevel(a,G,x,Y+y-.27,-1.011,1.519,.236,1.502,.142)
        bevel(a,B,x,Y+y,-1.723,.439,.421,.249,.219,rz=45)
    a=p.grip[1]
    x=f.shoulder
    bevel(a,B,x,Y,-1.037,.838,4.441,.918,.173)
    for k in range(9):
        bevel(a,F,x,Y-1.847+k*.473,-1.047,.977,.181,.969,.159,rz=-12)
    bevel(a,G,x,Y+2.269,-1.028,1.242,.753,1.217,.192)
    bevel(a,'marigold',x,Y-1.847,-1.027,3.711,.573,1.237,.207)
    bevel(a,G,x,Y-1.643,-1.029,3.926,.317,1.336,.157)
    for s in S:
        strip(a,G,(x+1.616*s,Y-1.736,-1.047),(x+1.994*s,Y-1.386,-1.047),.414,.61)
    bevel(a,G,x,Y-2.326,-1.032,1.362,.811,1.017,.196)
    # A two-sided steel ridge, the cutting edge and the drawn-out point.
    for dx,w,d,ink in ((-.204,.442,.419,'gull'),(.206,.482,.526,'silver'),(.478,.11,.237,'sift')):
        cut(a,ink,R(Y-16.071,w*.789,d*.806,.043,x+dx*.791,-1.046),
            R(Y-2.613,w,d,.047,x+dx,-1.046))
        cut(a,ink,R(Y-17.179,.071,.081,.017,x+dx*.08,-1.046),
            R(Y-16.071,w*.789,d*.806,.041,x+dx*.791,-1.046))
    # Pendant hangs on its own bearing. The world-space correction is
    # baked into each clip alongside the sword arm.
    k=a.joint('silk_knot',x,Y+2.47,-1.033)
    strip(k,'marigold',(x,Y+2.563,-1.034),(x,Y-1.931,-1.074),.149,.171)
    k.hoop('jade',x,Y-2.461,-1.083,.479,.253,.329,8)
    tassel(k,x,Y-3.238,-1.079,.797,'marigold',F)
