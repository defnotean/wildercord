"""Crimson duelist. The greatsword rests behind a closed, fluted sallet."""
from rig_art import SIDES
from carving import ring as R, bands, cut, strip, bevel
from oath_armour import point, shifted, star


def casque(h):
    # The jaw is narrower than the crown. The sight slit is sunk into
    # an iron bed between the separate polished cheekpieces.
    bands(h,'iron',R(29.381,2.796,3.141,.707,0,-.547),
          R(30.612,3.664,4.157,.894,0,-.377),R(33.756,4.871,4.932,.965,0,-.351),
          R(35.261,3.837,4.116,.874,0,-.289),R(36.069,1.989,2.584,.51,0,-.067))
    cut(h,'night',R(29.972,1.364,1.245,.24,0,-2.482),R(33.864,4.744,1.129,.249,0,-2.629))
    for s,_ in SIDES:
        # An arched skull plate runs over the ear and turns under the neck.
        cut(h,'silver',R(29.71,.981,3.479,.221,s*1.437,-.18,.384*s),
            R(33.622,1.311,4.876,.296,s*2.016,-.13,.262*s))
        cut(h,'steel',R(29.676,1.042,1.021,.196,s*.93,-2.615,.18*s),
            R(32.68,1.797,1.35,.271,s*1.478,-2.453,.472*s))
        strip(h,'glint',(.463*s,29.71,-3.142),(.674*s,32.317,-3.301),.229,.262)
        strip(h,'silver',(s*.194,33.491,-3.049),(s*2.072,34.291,-2.317),
              1.672,1.309,end=(1.214,.911))
        strip(h,'glint',(.033*s,33.091,-3.791),(s*2.414,34.342,-2.664),.219,.263)
        strip(h,'steel',(.144*s,33.802,-3.143),(.74*s,35.731,-1.646),1.213,1.979,end=(1.65,1.819))
        strip(h,'pearl',(1.966*s,34.347,-2.382),(.723*s,35.887,-.933),.481,1.183)
        strip(h,'iron',(s*.082,32.692,-3.276),(s*2.213,33.704,-2.763),.871,.462)
        strip(h,'red',(s*.033,32.714,-3.461),(s*2.093,33.715,-3.013),.562,.463,end=(.194,.391))
        strip(h,'rose',(s*.017,32.753,-3.637),(s*1.427,33.421,-3.357),.136,.137,end=(.09,.132))
        bevel(h,'silver',s*2.521,33.436,-.472,.662,1.496,1.431,rx=47)
        bevel(h,'pearl',s*2.902,33.423,-.429,.236,.667,.669,rx=47)
    strip(h,'red',(0,29.926,-3.239),(0,32.804,-3.481),.167,.262,end=(.459,.483))
    strip(h,'rose',(0,30.704,-3.412),(0,32.79,-3.715),.079,.128,end=(.113,.131))
    # Raised central comb emerges through the parted horsehair.
    strip(h,'silver',(0,33.131,-3.348),(0,37.537,-1.306),1.424,1.646,end=(.332,.683))
    strip(h,'glint',(0,33.493,-4.179),(0,37.62,-1.641),.312,.333,end=(.118,.201))
    strip(h,'steel',(0,35.863,.617),(0,37.421,-1.382),1.623,1.331,end=(.451,.621))
    bevel(h,'brass',0,36.061,.356,1.571,1.079,1.846)
    bevel(h,'gold',0,36.354,.353,1.641,.267,1.923)


def horsehair(h):
    crest=h.joint('crest',0,39.26,-.21)
    # Climb over the shoulder guard before falling behind the sword.
    # Leave room for both the crest's sway and the rising step.
    path=[(0,35.876,.412),(.645,39.621,.856),(-.603,42.337,3.246),
          (-3.241,43.919,6.378),(-5.922,43.432,9.262),(-7.919,42.176,11.292),
          (-10.587,41.217,12.897),(-14.919,41.526,13.899),(-18.841,42.351,14.641),
          (-21.81,43.065,15.207),(-24.566,42.255,16.169),(-26.083,40.748,16.721)]
    for j,(u,v) in enumerate(zip(path,path[1:])):
        w=2.11 if j==0 else 3.469 if j<8 else 3.467-(j-7)*.593
        strip(crest,'wine',u,v,w,w*.82,lap=.54*w)
        strip(crest,'garnet',shifted(u,y=.721,z=-.731),shifted(v,y=.893,z=-.873),
              w*.742,w*.617,lap=.453*w)
        if j>0:crest.beam('silk',shifted(u,y=1.651,z=-1.156),shifted(v,y=1.653,z=-1.187),
                          .741,.653,lap=.432)
    crest.path('silk',[(-12.818,42.319,12.574),(-16.361,44.436,12.564),(-18.894,44.917,12.924),
              (-21.689,44.461,13.687),(-24.63,43.33,14.82),(-27.541,40.701,15.946)],.477,.59)
    curl=[(-6.732,42.673,10.752),(-8.831,39.634,12.703),(-10.423,36.282,13.408),
          (-12.057,33.623,14.036),(-15.74,31.656,14.737),(-20.697,30.327,15.322),
          (-24.813,28.524,15.617),(-26.747,25.424,16.114),(-26.317,22.764,16.231),
          (-24.844,21.082,16.218),(-22.651,20.641,16.123)]
    for j,(u,v) in enumerate(zip(curl,curl[1:])):
        w=3.215 if j<6 else 3.214-(j-5)*.633
        strip(crest,'wine',u,v,w,w*.83,lap=1.046)
        strip(crest,'garnet',shifted(u,y=.567,z=-.741),shifted(v,y=.477,z=-.724),
              w*.716,w*.73,lap=.939)
    crest.path('ruby',[(-7.051,42.243,12.032),(-9.661,37.635,15.11),(-13.678,33.837,16.329),
              (-19.332,31.685,17.302),(-25.968,30.307,17.95),(-29.181,27.132,18.707),
              (-29.863,23.834,18.928),(-29.218,22.134,18.722),(-27.811,21.648,18.321)],2.273,2.145,lap=.722)
    crest.path('silk',[(-15.644,31.377,13.753),(-20.842,30.628,14.281),(-25.431,28.961,14.901),
              (-27.414,26.727,15.223),(-28.079,24.761,15.423),(-27.149,21.624,15.544)],.716,.796)
    crest.path('garnet',[(-16.23,31.043,14.664),(-19.761,28.354,14.337),(-21.22,26.923,14.429),
               (-22.784,24.971,14.196),(-22.712,22.798,14.284),(-20.881,20.584,14.355),
               (-21.375,19.563,14.392)],1.035,1.123)


def pauldrons(body,s):
    # Trumpet-shaped plates with a sharpened outer point and engraved
    # scroll. The underside follows the shoulder when the sword rises.
    r=lambda y,x,w,d,q:R(y,w,d,.647,s*x,.322,q*s)
    cut(body,'iron',r(26.339,6.188,4.381,4.708,-.162),r(28.72,6.157,3.471,4.298,-.112))
    bands(body,['silver','steel'],r(27.027,6.689,5.863,5.522,-.063),
          r(28.216,6.561,5.486,5.263,.121),r(29.532,5.751,4.476,4.249,-.206))
    strip(body,'glint',(s*3.484,28.534,-1.699),(s*5.674,30.018,-1.663),.487,.741)
    strip(body,'glint',(s*5.573,29.977,-1.727),(s*9.739,28.676,-1.628),.348,.583)
    strip(body,'pearl',(s*6.014,28.691,-2.093),(s*10.121,28.423,-1.392),1.759,1.038,end=(.172,.372))
    strip(body,'glint',(s*4.047,27.251,-2.269),(s*9.521,26.813,-2.058),.436,.452)
    body.path('gold',[(s*4.512,27.58,-2.582),(s*5.94,28.464,-2.571),(s*7.042,28.722,-2.362),
              (s*7.711,28.192,-2.43),(s*6.969,27.671,-2.612)],.264,.302)
    strip(body,'gold',(s*4.432,27.519,-2.581),(s*7.982,27.266,-2.556),.227,.219)


def hauberk(body):
    bands(body,['mail','steel','steel','steel'],
          R(15.921,7.272,4.998,1.164),R(18.965,6.363,4.582,.918),
          R(23.327,7.471,5.447,.985),R(26.817,9.876,5.965,1.416),R(28.613,6.349,4.742,1.229))
    # Taper from the gorget to the lower lames of the cuirass.
    for s,_ in SIDES:
        cut(body,'silver',R(18.843,2.713,1.459,.283,s*1.292,-1.782,.175*s),
            R(26.893,4.179,2.447,.484,s*1.969,-2.268,.27*s))
        strip(body,'glint',(s*1.104,19.413,-2.587),(s*1.526,26.957,-3.401),.367,.497)
        strip(body,'glint',(s*.087,25.399,-3.512),(s*4.136,28.698,-2.279),.572,.617)
        strip(body,'pearl',(s*2.318,19.346,-2.49),(s*3.144,25.303,-3.336),.316,.441)
        pauldrons(body,s)
        # A turned edge rises from the clasp to a high lance rest.
        strip(body,'steel',(s*4.283,26.899,-2.581),(s*6.108,30.714,-1.844),
              1.764,.872,end=(.354,.811))
        strip(body,'glint',(s*3.712,27.13,-2.83),(s*6.078,30.873,-2.202),
              .485,.412,end=(.212,.29))
        strip(body,'gold',(s*4.977,27.218,-3.017),(s*5.982,29.337,-2.58),
              .224,.24,end=(.167,.224))
    bands(body,'silver',R(27.193,4.992,4.618,.947),R(29.057,6.538,5.853,1.097),
          R(30.071,6.049,5.239,1.137))
    for s,_ in SIDES:
        strip(body,'glint',(s*.019,27.293,-2.471),(s*3.111,29.763,-1.911),.651,.496)
    # Diagonal sash anchors under the left rosette. Three raised folds
    # continue into the cape at the back of the same shoulder.
    line=[(4.418,19.391,-1.934),(2.979,21.449,-3.318),(-.617,24.683,-3.865),
          (-4.291,27.248,-3.119),(-5.286,28.778,-1.378),(-5.766,29.73,1.871)]
    for u,v in zip(line,line[1:]):
        strip(body,'ruby',u,v,2.519,1.347,lap=.664)
        strip(body,'silk',shifted(u,y=.697,z=-.537),shifted(v,y=.708,z=-.536),.692,.614,lap=.327)
        strip(body,'garnet',shifted(u,y=-.386,z=-.648),shifted(v,y=-.437,z=-.627),.813,.581,lap=.35)
    strip(body,'ruby',(-4.59,26.835,-3.193),(-4.822,23.726,-3.285),1.089,.532)
    bevel(body,'gold',-4.833,23.97,-3.261,1.337,.472,.72)
    star(body,-4.429,26.895,-3.841,1.464,10,'gold','brass','red')


def tassets(panel,s):
    # Overlap like shingles, with a separate gilt arris on the front.
    for j in range(3):
        y=16.902-2.071*j
        x=s*(3.753+.616*j)
        d=4.497+.464*j
        z=-.291-.457*j*s
        slope=-s*.829
        a=R(y,3.932,d,.688,x,z,slope)
        b=R(y+2.461,3.218,d-.566,.564,x-.685*s,z+.289*s,slope-.05*s)
        cut(panel,'steel',a,b)
        strip(panel,'glint',(x-1.836*s,y+1.488,z-d*.489),
              (x+1.919*s,y-1.53,z-d*.462),.394,.56)
        strip(panel,'pearl',(x-.481*s,y+1.778,z-d*.526),
              (x+1.546*s,y-.659,z-d*.475),.962,.346,end=(.251,.343))


def belt(body):
    bevel(body,'brass',0,19.142,0,7.628,1.419,5.224,rz=6)
    bevel(body,'steel',0,19.391,0,7.594,.868,5.417,rz=6)
    for j in range(3):
        strip(body,'silk' if j==1 else 'ruby',(-1.781,19.417+.481*j,-2.362),
              (-6.422,17.473+.516*j,-.189),1.032,1.118)
    for s,_ in SIDES:
        x=1.53+s*1.784
        body.box('gold',x,19.19+.283*s,-3.154,1.387,1.867,.537,rz=45)
        body.box('iron',x,19.19+.283*s,-3.451,.773,1.064,.399,rz=45)
        body.box('glint',x,19.52+.286*s,-3.727,.362,.349,.236,rz=45)


def streamer(body):
    # Front streamer worn over the forward leg, with a cut-away point.
    cut(body,'garnet',R(10.872,4.248,.893,.164,7.889,-9.867,-.396),
        R(18.902,3.116,.773,.136,2.341,-3.71,-.23))
    for s,_ in SIDES:
        strip(body,'gold',(7.878+s*2.094,10.871-s*.826,-10.176),
              (2.343+s*1.51,18.936-s*.311,-3.988),.287,.529)
    strip(body,'gold',(5.739,11.707,-10.19),(10.022,10.034,-10.195),.433,.552)
    body.box('garnet',6.487,13.332,-8.628,2.63,3.183,.431,rx=35,rz=23,north='lily_garnet')


def train(a,s):
    # Two independently animated panels. Horizontal sections describe
    # real folded volumes, even across the inside of the two tails.
    if s>0:
        rail=[(6.366,-16.461,11.348,6.416,.423),
              (9.128,-13.831,13.732,6.108,.381),
              (13.824,-10.386,12.931,5.577,.163),
              (19.673,-6.852,11.729,5.163,.062),
              (27.863,-2.648,9.526,3.884,.281)]
    else:
        rail=[(10.421,-30.122,11.163,9.007,.357),
              (13.853,-26.517,12.046,8.261,-.057),
              (16.112,-21.628,14.586,7.745,-.012),
              (19.893,-14.214,13.23,6.727,.177),
              (23.638,-9.724,10.083,5.493,.511),
              (28.541,-4.434,6.197,3.981,.274)]
    for i,j in enumerate((-.39,-.127,.14,.378)):
        dz=(0,.675,.041,.868)[i]
        mat=('ruby','garnet','wine','ruby')[i]
        def section(k):
            y,x,w,z,angle=k
            return R(y+j*w*angle,w*.366,1.281,.218,x+j*w,z+dz,angle)
        bands(a,mat,*[section(k) for k in rail])
    # The lining closes behind the two open folds. Its rolled back
    # follows the same irregular edge all the way around the wearer.
    for i,t in enumerate((-.312,.071,.416)):
        def back(k):
            y,x,w,z,angle=k
            return R(y+t*w*angle,w*.417,1.382,.22,x+t*w,z+1.547+(.34 if i==1 else 0),angle)
        bands(a,('wine','garnet','ruby')[i],*[back(k) for k in rail])
    for t in (-.396,-.137,.116,.337):
        if s<0 and t<-.19:continue
        u=6.923 if s>0 else 8.804
        j=(.43-abs(t))*.84
        x=-4.776 if s>0 else -17.618
        bands(a,'wine' if t<0 else 'ruby',
            R(u-(1.662 if t<0 else 0),5.889,1.744,.241,x+t*19.21,10.698+j,t*.94),
            R(16.22,6.644,1.744,.211,x*.722+t*18.621,8.793+j,t*.63),
            R(25.912,3.833,1.277,.277,x*.237+t*9.723,5.763+j,t*.56))
    def at(k,j):
        y,x,w,z,slope=rail[k]
        return x+w*j,y+w*j*slope,z-.39
    for side in (-.521,.541):
        for k in range(len(rail)-1):
            u,v=at(k,side),at(k+1,side)
            strip(a,'gold',u,v,.456,.759,lap=.377)
            strip(a,'brass',shifted(u,z=2.573),shifted(v,z=2.573),.517,.763,lap=.432)
    u,v=at(0,-.524),at(0,.554)
    strip(a,'gold',u,v,.591,1.131,lap=.421)
    strip(a,'gold',shifted(u,z=2.246),shifted(v,z=2.246),.616,1.156,lap=.417)
    x,y,z=point(u,v,.42)
    a.box('ruby',x+1.873,y+2.686,z-.953,4.067,4.214,.673,
          rx=-7,rz=-19,north='lily_ruby')
    a.box('ruby',x+2.049,y+2.623,z+2.366,4.103,4.324,.578,
          rx=-7,rz=-19,south='lily_ruby')


def champion(r):
    body=r.root.joint('breast',0,17,0)
    hauberk(body)
    belt(body)
    for s,n in SIDES:
        tassets(body.joint(n+'_fold',s*4.73,18.72,0),s)
        train(body.joint(n+'_mantle',s*3.33,28,3.37),s)
    streamer(r.joints['right_fold'])
    helm=body.joint('mask',0,28.27,-.46)
    casque(helm)
    horsehair(helm)
