"""Storm halberdier. A hunting helm, swept pinions and the three talons
of each articulated sabaton. Both hands stay on the solved polearm.
"""
from rig_art import SIDES
from oath_drill import turn
from carving import ring as R, bands, cut, strip, bevel
from oath_armour import shifted, point


def talons(thigh,shin,boot,s,w):
    knee=shin.point
    end=boot.point
    # The high knight strikes with the talons in pass seven. Keep both
    # sabatons fitted exactly to those original contact surfaces.
    x,y,z=end
    boot.box('blue',x,1.75,z-1.16,6.32,2.63,6.37,ry=-s*21)
    for j in range(-1,2):
        tx=x+j*2.07
        boot.box('steel',tx,1.25,z-4.01+abs(j)*.37,1.57,2.17,3.17,rx=7)
        boot.box('lunar',tx,.61,z-5.87+abs(j)*.36,1,.98,1.44,rx=-22)
    # The shaft does not run straight down to the instep. An angled
    # hock under the rear of each knee distinguishes the high guard.
    hock=shifted(point(knee,end,.589),s*.139,.473,1.779)
    strip(shin,'mail',knee,hock,3.132,3.183,end=(2.393,2.436),lap=.68)
    strip(shin,'iron',hock,end,2.443,2.559,end=(2.691,2.587),lap=.781)
    strip(shin,'blue',shifted(knee,z=-.873),shifted(end,z=-.758),2.816,2.034,end=(1.763,1.473))
    strip(shin,'lunar',shifted(knee,z=-1.864),shifted(end,z=-1.493),.634,.581,end=(.447,.467))
    strip(shin,'silver',shifted(hock,z=1.019),shifted(hock,s*.741,1.074,2.898),
          .951,.972,end=(.218,.248))
    for j in (-1,1):
        strip(shin,'lunar',shifted(end,y=1.362,z=-1.863),shifted(end,1.997*j,.158,-.88),
              .486,.532,end=(.536,.611))
    bevel(shin,'blue',*knee,w*1.11,w*.996,w*1.089,rz=-s*23)
    q=shifted(knee,s*.729,y=.07,z=-1.853)
    a=shifted(q,s*2.568,1.481,-1.764)
    strip(shin,'blue',shifted(q,-1.316*s),a,3.018,1.624,end=(.252,.468))
    strip(shin,'lunar',shifted(q,-1.239*s,.982,-.726),a,.647,.548,end=(.114,.181))
    strip(shin,'steel',shifted(q,-.404*s,-.861,-.886),a,.513,.518,end=(.161,.204))
    for i in range(2):
        u=point(thigh.point,knee,.19+.28*i)
        v=point(thigh.point,knee,.52+.263*i)
        strip(thigh,'blue',u,v,4.563-.311*i,4.427,end=(4.918-.29*i,4.696))
        strip(thigh,'lunar',shifted(u,1.811*s,1.673,-.228),
              shifted(v,1.917*s,1.31,-.386),.513,.679)
        strip(thigh,'steel',shifted(v,-s*1.214,.832,-2.136),
              shifted(v,s*2.276,-.817,-1.489),.589,.637)


# The falcon sights down the shaft even when the body is square to
# the camera. Turn the plates in the rest mesh so the mask and feather
# pivots still follow the original attack, patrol and duty animations.
SIGHT=24
CROWN=(-1.853,29,-1.463)


def sight(vertex):
    x,y,z=vertex
    dx,_,dz=turn(x-CROWN[0],0,z-CROWN[2],0,SIGHT,0)
    return dx+CROWN[0],y,dz+CROWN[2]


def vane(a,ink,start,finish,*args,**kw):
    strip(a,ink,sight(start),sight(finish),*args,**kw)


def pinions(wing,s):
    # Fold the vanes in staggered bronze sockets. A convex ridge and
    # silver edge leave a dark gap between two neighbouring feathers.
    base=(-1.841+s*3.08,29.491,-1.926)
    for j in range(4):
        u=shifted(base,x=-.384*j*s,y=.722*j,z=.368*j)
        end=(-1.841+s*(8.725+j*2.398),31.218+2.896*j,5.613+1.495*j+(3.7 if s<0 else 0))
        mid=shifted(point(u,end,.46),s*.813,-.749,.379)
        w=1.817+j*.16
        vane(wing,'lunar',u,mid,w,1.484,end=(w+.177,1.64),lap=.416)
        vane(wing,'silver',mid,end,w+.177,1.617,end=(.34,.496),lap=.617)
        vane(wing,'glint',shifted(u,y=.324,z=-.682),shifted(mid,y=.481,z=-.82),
              .667,.471,end=(.819,.372))
        vane(wing,'glint',shifted(mid,y=.532,z=-.686),shifted(end,y=.163,z=-.186),
              .841,.637,end=(.233,.261))
        vane(wing,'steel',shifted(mid,y=-.624,z=-.48),shifted(end,y=-.389,z=-.118),
              .557,.396,end=(.074,.137))
    bevel(wing,'lunar',*base,1.116,2.117,2.106,rx=44,ry=SIGHT,pivot=CROWN)
    bevel(wing,'iron',*shifted(base,s*.517),.716,1.326,1.319,rx=44,ry=SIGHT,pivot=CROWN)
    bevel(wing,'glint',*shifted(base,s*.878),.571,.521,.516,rx=44,ry=SIGHT,pivot=CROWN)


def bill(h):
    # The two halves of a swept beak are a single continuous visor
    # on the mask pivot. Recessed blue glass also reads from the side.
    x=-1.853
    bands(h,'mail',R(25.706,3.826,3.821,.731,x+.791,-.935),
          R(27.996,5.793,6.367,1.214,x+.317,-1.409),
          R(31.171,6.661,7.132,1.442,x,-1.463),
          R(32.422,4.422,5.216,.927,x,-1.158),ry=SIGHT,pivot=CROWN)
    for s,n in SIDES:
        p=(x+2.853*s,29.313,-.274)
        q=(x+2.319*s,28.781,-4.796)
        v=(x+1.168*s-.84,28.718,-7.51)
        vane(h,'blue',shifted(p,-s*.238,1.328),shifted(q,-s*.18,1.574),2.546,2.395)
        vane(h,'night',p,q,1.476,2.216,end=(1.531,2.227))
        vane(h,'night',q,v,1.583,2.168,end=(.637,1.18))
        for u,t in ((p,q),(q,v)):
            vane(h,'aqua',shifted(u,.63*s,.168),shifted(t,.63*s,.144),
                  .574,.531,end=(.664,.438))
            vane(h,'lunar',shifted(u,.432*s,.986),shifted(t,.541*s,.993),
                  .933,.752,end=(.786,.669))
            vane(h,'blue',shifted(u,.191*s,-.928),shifted(t,.122*s,-.787),
                  1.14,.924,end=(1.327,.962))
        # A continuous strip of cold light sits in the long cavity
        # under the brow. Keep it proud of the inner plate on each side.
        edge=(x+3.916*s,29.417,-1.491)
        side=(x+3.357*s,29.017,-5.279)
        point=(x+1.317*s-.789,28.176,-7.848)
        for one,two in ((edge,side),(side,point)):
            vane(h,'night',one,two,1.086,1.771,end=(.993,1.486))
            vane(h,'aqua',shifted(one,.697*s,.087,-.227),shifted(two,.727*s,.083,-.266),
                  .643,.651,end=(.624,.526),lap=.357)
            vane(h,'glint',shifted(one,.276*s,.838),shifted(two,.266*s,.681),
                  .694,.519,end=(.541,.369))
        bevel(h,'aqua',*shifted(side,.71*s,.117,-.247),
              .768,.564,.677,ry=SIGHT,pivot=CROWN)
        vane(h,'steel',shifted(p,s*.214,.431),shifted(p,s*.171,-1.977),
              .848,.941,end=(.667,.693))
        pinions(h.joint(n+'_wing',s*4.8,30,-1.91),s)
    u=(x,32.094,1.627)
    v=(x-.277,31.151,-4.373)
    w=(x-.911,29.447,-7.907)
    tip=(x-1.948,26.247,-10.890)
    for a,b,start,end in ((u,v,3.741,3.414),(v,w,3.411,2.786),(w,tip,2.811,.362)):
        vane(h,'blue' if a==u else 'lunar',a,b,start,start*.759,end=(end,end*.799),lap=.59)
        vane(h,'silver',shifted(a,y=start*.29,z=-.211),shifted(b,y=end*.32,z=-.367),
              start*.519,start*.337,end=(end*.516,end*.357),lap=.348)
        vane(h,'glint',shifted(a,y=start*.438,z=-.337),shifted(b,y=end*.461,z=-.444),
              start*.143,.243,end=(end*.209,.172))
    vane(h,'steel',shifted(w,y=-1.021),shifted(tip,y=-.527,z=.16),
          1.463,1.096,end=(.262,.218))


def cover(a,s):
    # Taller on the near shoulder. The cowl overlaps the socket, while
    # the moving cuff and its elbow spur are solved independently.
    x=s*6.316
    cut(a,'mail',R(22.413,4.664,5.77,1.044,x,-.482,-s*.29),
        R(25.621,4.166,5.604,.802,x-s*.551,-.161,-s*.231))
    cut(a,'blue',R(22.813,6.041,6.126,1.124,x,-.328,-s*.319),
        R(25.613,4.891,5.043,.862,x-s*.767,-.032,-s*.214))
    for u in (-1,1):
        strip(a,'silver',(x-1.737*s,24.01,2.63*u),(x+3.193*s,22.069,2.449*u),
              .667,.813,end=(.467,.914))
    bands(a,['lunar','blue'],R(24.028,5.871,6.853,1.455,x,-.286,-s*.216),
          R(24.686,5.876,6.721,1.414,x,-.275,-s*.217),
          R(26.731,3.233,4.317,.733,x-s*1.241,-.312,-s*.232))
    strip(a,'lunar',(x-1.461*s,26.879,-1.877),(x+.437*s,25.121,-3.471),1.049,.579)
    strip(a,'glint',(x+1.177*s,25.357,-2.473),(x+2.91*s,23.683,-2.461),.417,.511)


def skirt(a,s):
    for j in range(2):
        x=(3.347+1.559*j)*s
        u=(x,14.071,-.211)
        v=(x+s*1.844,7.004+1.619*j,2.296+1.071*j)
        strip(a,'navy' if j else 'blue',u,v,3.138,2.776,end=(3.611,1.254))
        strip(a,'lunar',shifted(u,x=1.128*s,z=-1.217),
              shifted(v,x=1.561*s,z=-.822),.533,.628,end=(.32,.317))


def scarf(a,s):
    # One curling streamer above a broader swallowtail. Give the
    # underside its own blue tone when the rider turns away.
    if s<0:
        rail=[(-4.133,23.771,2.121),(1.784,24.379,3.637),(7.526,26.133,4.571),
              (12.916,29.431,5.878),(16.431,32.245,7.139),(20.117,33.468,8.526),
              (23.941,33.846,9.818),(26.871,32.726,10.611),(28.168,30.224,11.447)]
        for i,(u,v) in enumerate(zip(rail,rail[1:])):
            w=2.381 if i<3 else 3.322 if i<6 else 1.473
            strip(a,'ocean',u,v,w,2.469,end=(w*.938,1.827),lap=.489)
            strip(a,'ultramarine',shifted(u,y=.812,z=-.651),shifted(v,y=.831,z=-.714),
                  .589*w,1.173,end=(w*.59,.914),lap=.427)
        return
    rail=[(3.913,24.472,2.397),(9.527,24.671,3.896),(15.419,23.796,5.764),
          (21.048,24.271,7.088),(26.482,24.179,8.934),(30.661,22.137,10.473),
          (31.814,19.329,11.367)]
    for j,(u,v) in enumerate(zip(rail,rail[1:])):
        w=(5.159,6.581,7.214,6.486,5.813,3.726)[j]
        strip(a,'navy',u,v,w,2.742,lap=1.062)
        strip(a,'ocean',shifted(u,y=.632,z=-1.362),shifted(v,y=.537,z=-1.326),w*.979,1.177,lap=1.381)
        strip(a,'ultramarine',shifted(u,y=2.267,z=-1.657),shifted(v,y=2.289,z=-1.693),1.615,1.067,lap=.916)
        if j<5:
            strip(a,'lunar',shifted(u,y=-2.477,z=-2.028),shifted(v,y=-2.521,z=-2.049),.587,.975,lap=.669)
    for k in range(2):
        bend=[(16.794,22.048,6.817),(21.867,19.821,7.472),(25.017,18.357,8.233),
              (26.925-k*2.131,16.571-k*.623,8.21),(27.379-k*2.72,13.813-k*.377,8.027)]
        for j,(u,v) in enumerate(zip(bend,bend[1:])):
            w=3.327-.39*j-.771*k
            strip(a,'navy' if k else 'ocean',u,v,w,1.824,end=(w*.799,1.438),lap=.533)
        strip(a,'blue' if k else 'ultramarine',bend[-1],shifted(bend[-1],x=-1.824,y=-1.816),
              1.944-k*.439,1.671,end=(.491,.649))
    for j in range(4):
        u=(13.162+j*1.831,25.139-j*.228,2.134+j*.487)
        v=shifted(u,x=3.017-j*.253,y=-1.683-.138*j,z=.589)
        strip(a,'lunar',u,v,1.147,.644,end=(.512,.435))
    strip(a,'glint',(12.017,25.578,2.113),(22.158,23.923,4.486),.411,.481)


def falcon(r):
    body=r.root.joint('breast',0,13.5,0)
    bands(body,['mail','blue','navy'],R(11.747,7.926,4.783,1.312),
          R(15.614,6.482,4.47,.891,-.354,-.386),R(21.869,9.487,6.038,1.367,-.887,-.274),
          R(24.637,10.164,5.474,1.172,-.638,.081))
    for s,n in SIDES:
        cover(body,s)
        strip(body,'blue',(s*.251,18.51,-3.067),(s*5.291,22.773,-2.051),3.421,1.471,end=(4.231,1.73))
        strip(body,'lunar',(s*.047,18.419,-3.826),(s*5.457,21.719,-2.908),.477,.47)
        strip(body,'silver',(s*.113,14.031,-2.713),(s*3.593,15.811,-2.142),.467,.548)
        strip(body,'gold',(s*.413,20.273,-3.886),(s*2.278,21.096,-3.724),.478,.581,end=(.147,.362))
        skirt(body.joint(n+'_fold',s*5.12,14.39,0),s)
        scarf(body.joint(n+'_mantle',s*4.22,24.22,3.04),s)
    cut(body,'mail',R(23.372,5.148,4.669,.931,-.536,-.319),R(27.506,4.077,4.126,.934,-1.466,-1.046))
    for j in range(3):
        x=-.938-j*.231
        bevel(body,'navy' if j==0 else 'ocean',x,24.247+j*.951,-.632,
              9.247-j*.694,1.783,7.157-j*.276,rz=10-j*9)
        strip(body,'ultramarine',(x-3.487,23.387+j*.527,-2.413),
              (x+3.022,24.269+j*1.337,-3.031),1.123,1.088)
    bevel(body,'mail',0,14.339,0,7.892,1.417,5.846)
    bevel(body,'lunar',0,14.683,0,7.96,.482,5.931)
    bevel(body,'steel',0,14.361,-3.318,1.786,1.816,.877,rz=45)
    bevel(body,'blue',0,14.322,-3.875,1.046,1.046,.432,rz=45)
    tab=r.joints['right_fold']
    cut(tab,'lunar',R(8.573,5.871,.826,.187,1.537,-9.641,-.472),
        R(14.113,3.224,.684,.146,.08,-3.244))
    cut(tab,'ocean',R(9.108,5.383,.479,.099,1.537,-9.942,-.462),
        R(14.113,2.823,.404,.079,.08,-3.577))
    for j in range(3):
        u=(2.39-j*.118,10.366+j*.631,-8.896+j*.486)
        strip(tab,'lunar',u,shifted(u,x=-1.943+j*.217,y=.794+j*.269,z=.513),
              .447,.344,end=(.261,.233))
    bill(body.joint('mask',0,26,-1.71))
