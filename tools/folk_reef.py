"""The three coastal trades under the waterline."""
from math import cos, radians, sin

from carving import bands, bevel, cut, ring as R, strip
from folk_faces import lock, parting, profile, variation
from folk_manners import perform, matrix, relative, tween
from folk_shrine import drop, levels, pleats
from folk_troupe import buckle, chart, disc, line, medallion, mount, ring
from rig_art import SIDES, ZERO, arc


D='deep'
A='silk'
F='trim'
T='fin'
P='shell'
Q='foam'


def bead(a,mat,x,y,z,k):
    disc(a,mat,x,y,z,k,.925*k,rz=22)


def string(a,points,k,mat=P):
    line(a,'honey',points,.216*k,.257*k)
    for j,(x,y,z) in enumerate(points):
        bead(a,mat if j%5 else 'gold',x,y,z,k*(.763 if j%2 else 1))


def fins(p,size=1,*,fall=0):
    h=p.head
    for s,_ in SIDES:
        x=s*(p.temple-.482)
        z=-.527
        a=h.joint('fin'+str(s+1),x,26.874,z)
        tips=[]
        for j,(u,v,d) in enumerate(((3.872,1.783,.527),(3.049,.717,.114),
                                     (3.164,-.284,.021),(2.301,-.832,.423),
                                     (1.841,-1.812,.743))):
            tip=(x+s*(u+fall*.29)*size,26.63+(v-fall*u*.25)*size,z+d+u*fall*.148)
            tips.append(tip)
            root=(x,27.379-j*.384,z-.51)
            strip(a,T,root,tip,1.268*size,.749*size,end=(.611*size,.438*size))
            if j%2==0:
                edge=(tip[0]+s*.428,tip[1]+.143*(2-j),tip[2]-.259)
                strip(a,'skin',root,edge,.448,.563,end=(.152,.184))
        for j in range(4):
            strip(a,T,tips[j],tips[j+1],.393,.741)
        # A web lies behind each pair of spines.
        for j in range(2):
            tip=tips[1+j*2]
            strip(a,T,(x+.414*s,26.967-.607*j,z-.062),tip,1.018,1.054,
                  end=(1.262,.634),lap=.183)
        p.motion.append((a.name,(4.82,9.371*s,6.084*s),.31*s))
        for j in range(3+p.v):
            p.face.box(T,s*(1.656+.316*j),26.558-j%2*.181,
                       -p.depth-.126+.035*j,.144,.169,.178,rz=34)
    variation(p)


def fan(a,x,y,z,k):
    # Ridged valve, hinged at the gold bead below the fan.
    for j in range(-2,3):
        t=radians(23*j)
        width=(2.843-.17*abs(j))*k
        tip=(x+sin(t)*width,y+cos(t)*width,z+.17*k)
        strip(a,P if j%2 else 'spray',(x+j*.121*k,y,z),tip,
              .494*k,.871*k,end=(1.107*k,1.376*k),lap=.242*k)
        strip(a,P,(x+j*.134*k,y,z-.363*k),(tip[0],tip[1]-.291*k,z-.562*k),
              .174*k,.192*k,end=(.404*k,.181*k))
    bevel(a,'gold',x,y-.142*k,z,1.427*k,.691*k,1.279*k)


def coronet(p):
    h=p.head
    # The parted fringe curls round the cheek beneath the scallop.
    # Keep the centre open all the way down to both eyebrows.
    for s,_ in SIDES:
        lock(h,D,[(s*.677,31.162,-2.538),(s*1.73,30.692,-3.289),
                  (s*3.181,29.633,-3.157),(s*3.7,28.713,-2.74),
                  (s*3.131,27.406,-2.716)],2.097,1.617,.373)
        lock(h,D,[(s*1.576,31.511,-1.741),(s*3.451,30.119,-2.291),
                  (s*4.096,28.746,-1.737),(s*3.817,27.391,-1.679)],2.754,2.183,.529)
        lock(p.hair,D,[(s*3.067,27.706,-2.178),(s*3.452,26.667,-2.01),
                       (s*3.978,25.219,-1.537),(s*3.691,24.444,-1.247)],1.048,1.316,.351)
    for s,_ in SIDES:
        lock(h,D,[(s*1.473,31.088,-2.141),(s*3.483,29.988,-2.422),
                  (s*4.127,28.496,-1.283)],2.039,2.457,.431)
        line(h,'gold',[(0,30.389,-3.961),(s*2.339,30.773,-3.413),
                       (s*4.302,29.995,-1.487),(s*4.363,29.176,.391)],.417,.512)
        for j in range(3):
            x=s*(1.551+j*1.06)
            y=30.421-j*.239
            z=-3.354+j*.696
            tip=(x+s*(.542+.264*j),y+2.653-j*.194,z+.355*j)
            strip(h,'gold',(x,y,z),tip,.424,.478,end=(.242,.531))
            bead(h,P,*tip,.769)
            bead(h,'gold',x,y,z-.623,.619)
        a=h.joint('pearl'+str(s+1),s*4.014,25.817,-1.241)
        line(a,'honey',[(s*4.014,25.817,-1.241),(s*4.205,23.359,-1.226)],.216)
        bead(a,'gold',s*4.043,25.391,-1.221,.611)
        bead(a,P,s*4.211,23.576,-1.235,.916)
        p.motion.append((a.name,(5.236,3.019,6.711*s),.235*s))
    strip(h,'gold',(0,30.766,-3.711),(0,34.001,-3.586),.651,.642,end=(.376,.483))
    bevel(h,'gold',0,34.056,-3.611,.782,1.237,.714,rz=22)
    fan(h,0,30.339,-4.197,.918)
    coral=h.joint('coral',3.44,28.573,1.316)
    points=[(3.244,28.267,1.543),(5.528,29.643,1.879),(7.314,29.897,1.997),
            (9.047,30.673,2.347),(9.658,32.245,2.653)]
    line(coral,'petal',points,.957,.956,.177)
    for j in range(1,4):
        x,y,z=points[j]
        a=x-.774
        hgt=y+.861+j%2*.631
        line(coral,'petal',[(x,y,z),(a,hgt,z+.243),(a-.191,hgt+1.048,z+.111)],.577,.714)
        bevel(coral,'blossom',a-.124,hgt+1.044,z+.039,.864,.873,.811,rz=17)
    string(coral,[(8.326+.11*(j%2),30.411-1.175*j,2.072-j*.632) for j in range(6)],.821)
    bevel(coral,P,8.513,23.816,-1.013,.549,1.537,.619,rz=11)


def tidehair(p):
    for s,_ in SIDES:
        a=p.head.joint('wave'+str(s+1),s*3.23,28,3.87)
        # Water draws all the hair in the same direction. The shorter
        # layer follows the long wave but opens up over the shoulder.
        path=[(s*2.084,29.334,2.647),(s*2.863,26.743,4.012),
              (s*2.438+1.659,24.479,4.799),(s*1.974+3.772,21.829,5.468),
              (s*1.628+4.776,18.621,5.771),(s*1.637+6.111,16.142,6.831),
              (s*1.937+7.713,14.651,6.936),(s*1.528+8.331,12.213,6.043),
              (s*1.417+7.931,10.296,5.631)]
        lock(a,D,path,5.436,4.811,.322)
        if s>0:
            lock(a,D,[(3.813,27.973,2.664),(6.781,27.593,2.573),(9.412,26.522,2.806),
                      (10.53,24.616,2.501),(10.327,22.411,2.244),(8.514,21.719,2.113),
                      (8.363,23.485,1.992)],3.281,3.248,.384)
            lock(a,D,[(5.272,27.32,4.181),(7.811,25.873,4.141),(7.737,23.196,3.831),
                      (7.469,20.192,3.331),(8.871,18.671,2.771),(11.268,17.701,2.317),
                      (13.707,19.058,1.911),(15.911,19.216,1.471),(17.616,17.383,1.076),
                      (17.893,15.421,.906)],3.347,3.315,.608)
            lock(a,D,[(6.764,22.656,4.043),(8.642,19.329,4.411),(11.018,14.781,3.743),
                      (13.976,14.919,3.434),(15.861,13.859,2.827),(16.936,11.838,2.279),
                      (16.202,9.957,1.684),(14.986,9.523,1.312)],3.143,3.621,.423)
            lock(a,D,[(7.669,18.861,4.892),(9.341,15.267,4.634),(12.881,11.547,3.881),
                      (13.227,9.716,2.676),(12.294,8.247,2.592)],2.732,3.581,.491)
        else:
            lock(a,D,[(-4.082,28.096,2.672),(-4.024,24.917,3.627),(-2.393,23.211,5.863),
                      (-1.473,20.241,6.117),(-2.127,17.719,6.891),(-.613,16.016,7.53),
                      (1.942,15.321,7.268)],2.697,3.121,.383)
        p.motion.append((a.name,(3.032,4.127,2.847*s),.309*s))


def current(p):
    """Anchor the upper hair to the crown and let the heavier curls
    follow the current. They stay behind the shoulder when she turns
    to study a pearl in the near hand."""
    for clip in p.rig.clips.values():
        def rotations(name):
            return {float(k):v for k,v in clip.tracks[name]['rotation'].items()}
        turns=rotations('head')
        for name in ('wave0','wave2'):
            motion=rotations(name)
            del clip.tracks[name]['rotation']
            pose={}
            for t in sorted(set(motion)|set(turns)):
                x,y,z=tween(turns,t)
                dx,dy,dz=tween(motion,t)
                follow=(.18*x+dx,.14*y+dy-6,.23*z+dz)
                pose[min(1,t/clip.seconds)]=relative(matrix((x,y,z)),matrix(follow))
            clip.rot(name,pose)


def waves(a,x,y,z,k,mat=P):
    for j in range(2):
        ring(a,mat,x,y,z,(1.016+j*1.103)*k,.437*k,.496*k,n=6,start=8,stop=171)
    for u,v in ((-2.426,1.084),(1.557,2.44),(2.164,1.826)):
        bead(a,mat,x+u*k,y+v*k,z,.613*k)


def dress(p,shadow,trim,fan,top=14.278):
    """Pleated front covering the stepping legs, split train behind."""
    a=p.skirt
    pleats(p,A,.892,14.493,9.217,top,fan)
    b=p.cape
    for j in range(-2,3):
        x=fan*1.66+j*2.266
        z=5.817-.244*j*j
        cut(b,shadow,R(1.131+.181*j,3.891,3.941,.772,x,z,-.194),
            R(top+1.042,2.534,2.438,.536,j*1.618,2.046))
        strip(b,trim,(x-1.894,1.498+.176*j,z+1.931),
              (x+1.927,1.04+.151*j,z+1.893),.664,.622)
    x=fan*1.698+6.592
    cut(b,shadow,R(1.291,5.163,3.591,.676,x,4.072,-.127),
        R(15.171,2.316,2.158,.527,3.719,.811))
    cut(b,trim,R(1.621,2.287,1.844,.382,x+2.164,3.528,-.216),
        R(14.118,1.678,1.478,.317,4.047,.043))
    p.pool=('hem','cape')


def flounce(p,s,length):
    a=p.grip[s].joint('drop_'+('right' if s>0 else 'left'),0,0,0)
    # A taper flowing out into three offset streamers below the cuff.
    for j in range(3):
        x=s*(.214-j*1.239)
        y=-length+.711*j
        u=1.513-j*.614
        flare=3.517 if s>0 else -1.232
        top=(x,.058,1.558+.147*j)
        mid=(x+.413*flare+u,y*.521,1.933+.233*j)
        toe=(x+flare-.374*j,y,1.299+.196*j)
        mat=A if j==2 else F
        strip(a,mat,top,mid,1.731,2.587,end=(2.152,2.366),lap=.621)
        strip(a,mat,mid,toe,2.161,2.329,end=(2.417,2.159),lap=.561)
        strip(a,P,(toe[0],toe[1]+1.047,toe[2]-.357),toe,2.541,2.367)
        bead(a,P,toe[0]+.356,toe[1]+1.989,toe[2]-.938,.513)
    strip(a,F,(-s*2.136,1.431,1.716),(-s*.584,-.547,1.738),2.477,2.422)
    return a


def ornaments(p):
    h=profile(p,7.204,shore=True,mouth='smile',iris='gem',brow=-5,gaze=-.212,
              nose=.362,depth=3.167,ears=False,cheek=.4,chin=23.836,blush=T,arch='night')
    fins(p,1.113,fall=.528)
    coronet(p)
    tidehair(p)
    b=p.body
    p.vest(A,5.411,6.924,4.831,hip=7.316)
    # An open neckline with two graduated pearl strings, the second
    # attached to the brooch rather than floating over the bodice.
    cut(b,'skin',R(19.863,1.482,1.358,.256,0,-2.133),
        R(23.263,5.423,3.518,.328,0,-1.011))
    for j in range(2):
        string(p.trim,[(i*.764,20.448+.783*j+.084*(i-j)**2,-2.941-.375*j+.018*i*i)
                       for i in range(-4,5)],.684-j*.182)
    bevel(p.trim,'gold',-.527,19.916,-3.354,.432,.929,.461)
    bead(p.trim,P,-.527,19.473,-3.437,.798)
    p.trousers('night',stock='brine',shoe='violet',boot=True,wrap='honey')
    dress(p,D,A,1.138,15.427)
    a=p.skirt
    for s,_ in SIDES:
        # One brocade panel and one overlapping deep purple train.
        x=-3.048 if s<0 else 6.236
        mat=F if s<0 else D
        cut(a,mat,R(.819,4.258,1.767,.349,x,-4.817,-.106),
            R(14.891,1.892,1.433,.243,s*2.721,-2.98))
        strip(a,A,(x+s*1.789,1.093,-5.37),(s*3.512,14.994,-3.452),.664,.784)
    waves(a,-2.899,1.209,-5.699,1.273)
    waves(a,2.317,1.771,-5.492,.976,F)
    p.belt('gold',15.426,8.274,6.417,1.061,None)
    disc(b,F,0,15.491,0,8.441,.411,6.637)
    for j in range(2):
        string(a,[(1.369+i*.916,10.228-j*3.001+.101*(i-2)**2+.136*i,
                   -4.751-.427*j+.092*i) for i in range(-3,6)],.768-j*.133)
    medallion(b,0,14.122,-3.977,1.221,'gold',P)
    bead(a,'gold',-.872,10.617,-4.997,.783)
    strip(a,'gold',(-.997,11.082,-4.388),(-.327,13.772,-3.746),.331,.269)
    fan(a,-3.183,9.913,-4.941,.892)
    for s,_ in SIDES:
        p.sleeve(s,'skin',edge=F,size=.974)
        p.hand(s,style='palm',size=1.314 if s>0 else 1.117)
        # Silk lies on the upper arm while the skirt of the hanging
        # sleeve follows the wrist and swings freely below the forearm.
        x=s*p.x
        bands(p.fore[s],A,R(p.wrist+.871,2.739,2.967,.547,x,0),
              R(p.elbow+.396,2.851,2.991,.617,x,0))
        for j in range(2):
            bevel(p.fore[s],'gold',x,p.wrist+.578+j*.655,0,2.638,.361,2.667)
        length=8.516 if s>0 else 13.518
        drape=flounce(p,s,length)
        if s>0:
            string(drape,[(.416+.092*j,-.966*j,-.641) for j in range(5)],.577,'gold')
            bevel(drape,P,.854,-4.481,-.764,.613,1.024,.546)
    orb=p.grip[-1].joint('lit_orb',0,.546,-.623)
    bands(orb,'nacre',R(.763,1.943,2.038,.596,0,-.481),
          R(1.582,3.274,3.493,.997,0,-.511),
          R(2.951,3.036,3.276,.941,0,-.511),
          R(3.687,1.711,1.769,.461,0,-.447))
    mount(orb,'nacre',0,2.241,-2.037,1.129,.342)
    bead(orb,'white',.363,2.757,-2.298,.639)
    ring(orb,'milk',0,2.124,-1.127,1.546,.251,.218,n=11)
    for x,y in ((1.893,1.901),(-1.757,2.868),(.971,3.536)):
        bevel(orb,'milk',x,y,-1.116,.316,.386,.354,rz=42)
    a=perform(p,5.68,(11.457,15.369,-3.221,10,-69,9),
              (-10.893,23.419,-3.516,-3,-8,3),body=(1,11,1),look=(10,15,-5),
              pace=1.21,phase=.21,speed=2.162,free=1,
              r={.21:(9.389,15.112,-4.838,5,-43,6),
                 .39:(4.173,17.317,-6.871,7,17,-8),
                 .57:(1.126,20.987,-6.632,11,43,-7),
                 .66:(1.231,21.518,-6.649,9,38,-9),
                 .857:(6.013,19.393,-6.69,8,-23,4)},
              l={.22:(-10.719,23.871,-3.731,3,13,5),
                 .49:(-3.317,20.983,-6.331,2,-17,2),
                 .62:(-2.911,21.08,-6.163,-3,-12,-4),
                 .81:(-7.374,21.436,-6.017,0,7,0)},
              lean={.27:(2,17,1),.51:(-2,-8,2),.77:(1,15,0)},
              watch={.19:(5,31,-7),.48:(-11,18,3),.655:(-7,17,-2),.918:(2,24,-1)},
              greeting={1:{.32:(7.462,19.047,-6.174,10,-11,18),
                           .51:(7.279,20.698,-6.281,27,-26,18),
                           .717:(8.683,17.86,-5.074,4,-13,6)}},
              talking={1:{.17:(9.027,16.143,-5.487,3,-43,4),.41:(7.062,18.017,-5.537,4,-23,5),
                          .678:(8.347,17.617,-5.817,6,-49,4)}})
    a.move('lit_orb',{0:ZERO,.18:(0,.491,0),.36:ZERO,.517:(0,1.316,0),
                      .67:(0,1.438,0),.829:ZERO,.917:(0,.273,0),1:ZERO})
    a.sway('lit_orb',(0,29,0),.24)
    levels(p)
    current(p)
    return p


def casque(p):
    h=p.head
    parting(p,-1,height=.529,drop=.078,temple=False)
    bell=h.joint('bell',0,30,0)
    bands(bell,'bark',R(27.213,9.216,4.822,1.142,0,2.391),
          R(31.611,10.781,6.837,2.021,0,1.716),R(34.127,7.579,6.031,1.847,0,.712))
    disc(bell,'tea',0,32.267,.273,10.118,2.747,8.379,rz=-7)
    disc(bell,'strap',0,32.697,.273,10.741,.769,8.517,rz=-7)
    disc(bell,'brass',.234,33.683,.138,7.518,1.019,6.442,rz=-7)
    disc(bell,'bark',-.117,34.176,.317,6.116,.864,4.641,rz=-7)
    # Glass is mounted in a forward tilted brass cylinder. Each side
    # vent has a dark recess under its brass lattice.
    for r,z,k,mat in [(2.836,-3.711,1.013,'bark'),(2.691,-4.271,.853,'honey'),
                      (2.151,-4.792,.542,'lagoon'),(1.883,-4.961,.269,'blue')]:
        disc(bell,mat,-.573,32.783-(z+4.071)*.669,z+.217,2*r,k,rx=49,rz=-9)
    bevel(bell,'glass',-1.473,33.884,-4.621,1.079,.447,.277,rx=-49,rz=13)
    bevel(bell,'surf',-.256,33.814,-4.711,.424,.415,.296,rx=-51,rz=21)
    for s,_ in SIDES:
        x=s*4.699
        for j,(w,d,mat) in enumerate(((5.557,1.547,'strap'),(5.197,.927,'gold'),
                                     (4.624,.746,'brass'),(4.142,.549,'night'))):
            disc(bell,mat,x+s*j*.614,30.233,.043,w,d,rz=90)
        for j in range(-1,2):
            for side in (-1,1):
                bevel(bell,'honey',s*6.819,30.237+j*1.047,.051,
                      .361,.232,3.639-.446*abs(j),rx=side*47)
        for j in range(4):
            y,z=arc(0,0,2.114,45+90*j,0)[:2]
            bead(bell,'honey',s*6.826,30.233+y,.031+z,.536)
        lock(h,D,[(s*2.041,30.623,-2.732),(s*3.947,29.667,-3.047),
                  (s*5.521,29.834,-3.292),(s*6.259,28.962,-2.91)],1.781,1.747,.593)
        lock(h,D,[(s*2.488,25.479,2.944),(s*4.621,24.571,3.817),
                  (s*5.693,25.638,4.008),(s*5.991,26.728,3.181)],1.924,1.869,.447)
        lock(h,D,[(s*2.572,30.211,-2.808),(s*3.481,27.912,-2.467),
                  (s*3.267,25.859,-2.417)],1.46,1.513,.418)


def pelorus(a):
    x,y,z=-3.127,10.851,-4.737
    line(a,'honey',[(x+.313,15.247,-3.424),(x+.106,13.716,z+.583),(x,12.668,z)],.443)
    ring(a,'gold',x,y+2.518,z,.687,.361,.338)
    mount(a,'honey',x,y,z,2.097,.817)
    mount(a,'bark',x,y,z-.328,1.857,.396)
    mount(a,'paper',x,y,z-.487,1.64,.346)
    for turn in (0,45,90,135):
        a.box('tea',x,y,z-.704,.133,3.156,.154,rz=turn)
    bevel(a,'carmine',x,y,z-.841,.407,3.068,.162,rz=28)
    bead(a,'brass',x,y,z-.936,.462)


def cylinders(a):
    bevel(a,'strap',1.378,17.163,5.032,9.264,9.671,5.471)
    for y in (14.157,20.813):
        bevel(a,'bark',1.409,y,5.041,9.642,1.047,5.831)
    for j in range(3):
        x=1.894+2.147*j
        y=22.021+j%2*.743
        t=-(11+j*7)
        kw=dict(rz=t,pivot=(x,y,5.291))
        disc(a,'paper',x,y,5.291,2.351,10.747,**kw)
        disc(a,'tide',x,y+5.241,5.291,2.541,.384,**kw)
        disc(a,'tea',x,y+5.47,5.291,1.473,.227,**kw)
        disc(a,'bark',x,y-.257,5.291,2.613,1.143,**kw)
        bevel(a,'honey',x,y-.316,4.031,.641,.598,.449,**kw)


def spyglass(a):
    # The two sighting poses put the narrow eyepiece at the right eye.
    for z,w,d,mat in ((3.531,1.974,.61,'honey'),(2.141,1.697,2.537,'strap'),
                      (1.146,1.849,.477,'gold'),(-.328,1.357,2.722,'bark'),
                      (-1.589,2.078,.796,'gold'),(-2.794,2.012,2.312,'strap'),
                      (-3.923,2.461,.718,'brass'),(-4.782,2.616,1.573,'tea'),
                      (-5.627,3.033,.681,'gold'),(-6.166,3.359,.577,'honey'),
                      (-6.499,2.973,.346,'night'),(-6.694,2.561,.279,'lagoon')):
        mount(a,mat,0,0,z,w*.5,d)
    bevel(a,'surf',.381,.638,-6.873,.629,.26,.174,rz=37)


def parchment(a):
    # India ink compass, islands and the course of the current.
    legend={
        ' ':'paper','/':'tide','~':'lagoon','+':'sea','o':'brass','X':'carmine','!':'bark'
    }
    rows=(
        '        //            ',
        '   /    //     /     ~',
        '       !         ~~~~+',
        '    ooo!ooo   ~~~++~~~',
        '   o ! ! ! o ~~+~~  / ',
        '   o  !!!  o ~+~~    /',
        '  !!!!!!!!!! ~+~    / ',
        '   o  !!!  o ~+~~~    ',
        '   o ! ! ! o ~~++~  //',
        '    ooo!ooo   ~~+~    ',
        '       !    ~~~++~    ',
        ' /       ~~~++~~~     ',
        '  /     ~~++~~    /   ',
        '     ~~~~+~~    ooo   ',
        '   ~~~++++~~~  o//o   ',
        ' ~~~++~~~~++~   oo  / ',
        ' ~++~~~   ~+~~      / ',
        ' ~+~~   ~~~++~  oo    ',
        ' ~++~~~~~++~~   o/oo  ',
        ' ~~+++++++~~    o//o  ',
        '  ~~~~~~~~  o   ooo   ',
        '   /     o    o       ',
        '  /    o       o   X X',
        '     o  ///     o   X ',
        '    o   //        oX X',
        '  oo         /        ',
        '            /         ',
    )
    chart(a,'map',rows,{c:(name,3 if c in ' ~' else 2) for c,name in legend.items()})
    x,y,z=3.729,.616,-.133
    a.box('paper',x,y,z,7.694,9.777,.549,north='map',south='map')
    for s,_ in SIDES:
        yy=y+s*4.921
        disc(a,'tide',x,yy,z,1.016,8.014,rz=90)
        disc(a,'paper',x,yy+.072,z-.209,.836,8.176,rz=90)
        disc(a,'strap',x+4.163,yy+.088,z-.214,.476,.167,rz=90)
    bevel(a,'tide',7.493,y,z,.337,9.762,.639)
    for j in range(3):
        y=2.27-j*3.013
        bevel(a,'paper',.843,y,-.107,1.294,1.771,.661,rz=3*(-1)**j)


def sounding(p):
    profile(p,7.638,shore=True,mouth='quiet',iris='sea',age=False,brow=-7,gaze=-.25,
            nose=.652,depth=3.441,ears=False,cheek=.698,chin=23.962,blush=F)
    fins(p,.984,fall=1.377)
    casque(p)
    p.vest(A,6.793,7.949,5.121,hip=8.411)
    b=p.body
    pelorus(p.skirt)
    cylinders(p.pack)
    p.belt('bark',15.496,9.233,7.013,1.887,'honey',x=1.198)
    p.trousers('clove',stock='night',shoe='bark',wrap='brass',boot=True,flare=1.07)
    pleats(p,A,7.668,13.349,8.014,15.006,.087)
    cut(p.skirt,'paper',R(7.361,2.881,1.014,.221,.421,-4.371,.037),
        R(14.876,2.012,.944,.187,-.316,-3.001))
    for s,_ in SIDES:
        strip(b,'paper',(2.464*s,22.987,-2.217),
              (-1.379*s,16.431,-3.034),1.658,.992)
        strip(b,'strap',(s*3.44,22.817,-1.629),(s*2.73,15.799,-3.182),.896,.775)
        buckle(b,s*3.081,19.031,-3.049,1.149,1.661)
        p.sleeve(s,A,edge=F,rolled=True,size=1.191)
        p.hand(s,size=1.133)
        x=s*p.x
        bevel(p.arms[s],'strap',x,22.534,-.115,4.017,1.946,4.536,rz=-s*9)
        medallion(p.arms[s],x,22.238,-2.587,1.231,'honey','tea')
        # Split tail at the hip, showing a lining at the vent.
        x=s*6.438
        cut(p.cape,A,R(6.094,4.639,5.017,.847,x,2.176,s*.123),
            R(17.961,2.428,3.011,.646,s*2.684,1.314))
        strip(p.cape,F,(x+s*1.811,7.267,-.041),(x-s*2.014,6.571,-.036),1.321,.662)
    spyglass(p.grip[1])
    parchment(p.grip[-1])
    perform(p,6.11,(7.748,12.519,-3.414,-8,58,9),
            (-11.591,18.781,-4.091,3,-13,8),body=(2,14,0),look=(7,15,-4),
            phase=.42,pace=1.171,speed=3.327,
            r={.14:(8.017,16.269,-5.836,7,24,-3),.231:(4.137,23.507,-7.678,4,6,-1),
               .319:(1.541,27.387,-7.623,3,1,-2),.558:(1.541,27.387,-7.623,3,1,-2),
               .731:(6.341,19.913,-5.623,8,17,-13),.881:(7.083,13.797,-4.714,5,39,8)},
            l={.154:(-9.998,20.733,-5.091,9,-14,-11),.309:(-10.709,16.619,-3.876,1,-9,-29),
               .597:(-10.587,15.997,-3.683,-1,-8,-27),.821:(-9.438,19.343,-5.467,3,-14,-7)},
            watch={.093:(-11,29,8),.319:(3,1,-2),.558:(3,1,-2),.813:(-8,21,2)},
            lean={.152:(-4,7,-4),.317:(1,16,1),.551:(1,-23,1),.823:(-6,6,-3)},
            talking={-1:{.18:(-9.118,18.971,-5.746,5,-19,2),
                         .421:(-10.916,20.119,-4.926,8,-25,-16),
                         .798:(-10.183,18.057,-5.927,4,-17,-7)}})
    return p


def jelly(p):
    # Four narrowing tiers with moving individual lappets. The light
    # follows the umbrella and each tentacle has a separate hinge.
    h=p.head
    bell=h.joint('lit_bell',0,30,0)
    def tier(y,w):return R(y,w,w*.846,w*.284,1.443,.459,-.047)
    cut(h,'pool',tier(29.883,19.774),tier(31.682,17.648))
    cut(h,'bell',tier(31.476,17.986),tier(33.446,14.837))
    cut(h,'bell',tier(33.339,14.89),tier(34.977,9.136))
    cut(bell,'light',tier(34.786,9.036),tier(35.509,4.812))
    cut(bell,'surf',tier(29.898,19.976),tier(30.371,19.913))
    for j in range(16):
        t=radians(22.5*j)
        u,v=sin(t),cos(t)
        def pt(r,y):return (1.443+r*u,y-.047*r*u,.459+.846*r*v)
        strip(h,'bell' if j%3 else 'pool',pt(6.661,33.344),pt(9.181,30.531),2.361,1.573,
              end=(3.133,1.368),lap=.117)
        line(bell,'light',[pt(2.048,35.577),pt(4.396,35.106),pt(7.386,33.735),
                           pt(9.354,31.903),pt(10.129,29.612)],.356,.412)
        edge=pt(9.671,30.205-.287*(j%3))
        disc(bell,'surf',*edge,1.594,1.428,1.707)
        if j%2:bead(bell,'spray',*pt(6.621,33.772),.677)
        if j%4==2:bead(bell,P,*pt(5.418,34.507),.553)
    for s,_ in SIDES:
        for j in range(3):
            x=1.443+s*(8.559-j*1.645)
            z=.436+j*2.227
            y=29.778-s*.569
            a=h.joint('lit_tendril'+str(s+1)+str(j),x,y,z)
            points=[(x,y,z)]
            reach=(8,11,13)[j] if s>0 else (5,7,9)[j]
            for k in range(1,reach):
                u=sin(1.372*k+j*.377)
                # The short streamers on the bottle side fall behind the ear.
                points.append((x+u*1.107+k*(.715 if s>0 else .837),
                               y-k*(1.228 if s>0 else .942),z+.83*k))
            for k,(one,two) in enumerate(zip(points,points[1:])):
                radius=1.111-.517*k/reach
                mat=('bell','light','lilac','light')[k%4]
                strip(a,mat,one,two,radius,radius*.971,
                      end=(radius*.719,radius*.747),lap=.363)
            p.motion.append((a.name,(-5.927,8.341*s,9.788*s),j*.138+.131*s))


def pearlbraids(p):
    parting(p,1,height=.117,temple=False)
    for s,_ in SIDES:
        x=s*3.456
        lock(p.head,D,[(x*.806,29.452,-1.438),(x*1.229,28.081,-1.794),
                       (x*1.51,27.041,-.743),(x*1.193,25.681,.111)],
             2.614,2.574,.493)
        lock(p.hair,D,[(x*.773,29.807,-2.581),(x*.994,27.901,-2.911),
                       (x*1.171,26.989,-2.624),(x*1.131,25.846,-2.218)],
             1.394,1.433,.571)
        bead(p.head,'gold',x*1.211,25.921,-1.984,.931)
        bead(p.head,P,x*1.207,24.924,-1.966,.773)
        a=p.head.joint('twist'+str(s+1),x,25.835,-.829)
        for j in range(6):
            y=25.021-j*1.44
            z=(-1.611-j*.546) if s>0 else -.577+j*1.087
            b=x+(.711*s+.381*(-1)**j)
            bevel(a,D,b,y,z,2.398,1.92,2.036,rz=38*(-1)**j,rx=17)
            bevel(a,'spray',b+s*.311,y+.097,z-.94,.684,1.819,.461,rz=38*(-1)**j,rx=14)
        z=-4.821 if s>0 else 5.437
        disc(a,'gold',x+s*.593,16.874,z,2.209,.911)
        lock(a,D,[(x+s*.546,16.491,z-.122),(x+s*.438,15.791,z-.202),
                  (x+s*.522,14.931,z-.56)],1.888,1.714,.529)
        p.motion.append((a.name,(3.83,4.624,4.387*s),.171*s))


def herbbarrel(a):
    # Wicker lattice with real pieces of coral, kelp and a small
    # second phial lashed into the basket's lip.
    x,y,z=5.671,7.127,-4.783
    cut(a,'tea',R(y-2.431,5.017,3.577,.741,x,z),
        R(y+2.243,6.219,4.127,.818,x,z))
    bevel(a,'tide',x,y+2.263,z,6.636,.724,4.331)
    bevel(a,'honey',x,y-2.214,z,5.415,.463,3.831)
    for s,_ in SIDES:
        for j in range(4):
            u=x-s*(2.344-j*.867)
            strip(a,'tide',(u,y-2.168,z-1.794),(u+s*2.165,y+2.201,z-2.132),
                  .282,.357)
        strip(a,'honey',(x+s*2.412,y-1.971,z-1.613),
              (x+s*2.879,y+2.347,z-1.841),.376,.448)
    line(a,'bark',[(x+2.794,y+2.362,z),(x+2.713,y+5.494,z+.267),
                   (x+1.211,y+7.112,z+.491),(x-2.581,y+2.429,z+.683)],.592,.643)
    for j in range(5):
        u=x+1.057+.192*j
        v=y+3.317+.658*(j%2)
        d=z-.671+.327*j
        mat='sage' if j%2 else 'kelp'
        line(a,mat,[(u,y+1.931,d),(u+1.643-.487*j,v,d-.241),
                    (u+2.433-.947*j,v+1.568,d-.096)],.536,.523)
    line(a,'petal',[(x-.343,y+2.272,z),(x-.638,y+3.722,z),
                    (x-.247,y+4.711,z),(x-.468,y+5.239,z)],.577)
    line(a,'blossom',[(x-.368,y+2.937,z),(x+.761,y+3.762,z),
                       (x+.576,y+4.638,z)],.478)
    xx=x-1.879
    ll=y+3.156
    pivot=(xx,ll,z-.611)
    for j,(mat,w,h) in enumerate((('gem',1.919,1.621),('light',1.684,.461),
                                   ('brine',.847,1.523),('light',1.279,.413),
                                   ('strap',.732,.491))):
        disc(a,mat,xx,ll+(.0,.924,1.852,2.583,3.047)[j],z-.611,
             w,h,rz=21,pivot=pivot)
    bead(a,'lilac',xx+.391,ll+.134,z-1.551,.458)


def phial(q):
    a=q.joint('lit_bottle',0,.601,-.341)
    def r(y,w):return R(y,w,w*.97,w*.283,0,-.558)
    bands(a,'extract',r(.573,3.246),r(1.511,6.053),r(2.941,6.273))
    bands(a,'surf',r(2.933,6.264),r(3.767,5.777),r(5.141,2.311),r(5.292,1.351))
    disc(a,'glass',0,6.078,-.558,1.548,2.031)
    disc(a,'surf',0,7.187,-.558,2.996,.859)
    disc(a,'lagoon',0,7.621,-.558,2.058,.319)
    for s,_ in SIDES:
        line(a,'surf',[(s*1.496,.651,-1.679),(s*2.938,1.459,-1.519),
                       (s*3.207,2.246,-1.384),(s*2.843,3.899,-1.463),
                       (s*1.221,5.066,-1.432),(s*.824,5.147,-1.171),
                       (s*.776,6.82,-.976)],.259,.331)
        line(a,'white',[(s*2.197,3.558,-2.812),(s*1.514,4.266,-2.823),
                        (s*.958,4.404,-2.612)],.327,.313)
    for j in range(6):
        u=1.573-2.817*(j%3)/2
        v=1.622+j%2*.797
        bead(a,Q if j%3 else 'jade',u,v,-3.676+.193*abs(u),.341+j*.051)
    for j in range(2):
        u=-2.572+j*.873
        line(a,'kelp',[(u,1.773,-2.516),(u-.613,.346,-2.393),
                       (u-.418,-.673,-2.241),(u-1.243,-1.447,-2.572),
                       (u-.979,-2.631,-2.612),(u-1.693,-3.469-1.227*j,-2.516)],.439,.477)
        bead(a,Q,u-1.681,-3.661-1.238*j,-2.576,.487)


def infusion(p):
    profile(p,7.621,shore=True,mouth='smile',iris='mulberry',age=True,brow=-7,squint=True,
            gaze=-.229,nose=.411,depth=3.261,ears=False,cheek=.783,chin=23.836,
            blush=T,arch=D)
    fins(p,.687)
    pearlbraids(p)
    jelly(p)
    b=p.body
    p.vest(A,6.863,7.512,5.106,hip=8.251)
    p.belt('tide',15.693,8.783,6.773,1.371,'gold',x=-.726)
    p.trousers('brine',stock='night',shoe='night',boot=True,wrap='violet')
    dress(p,F,A,1.619,14.958)
    a=p.skirt
    herbbarrel(a)
    cut(a,'honey',R(7.161,3.454,1.417,.311,-1.433,-4.947),
        R(15.161,2.173,1.073,.176,-1.134,-3.414))
    medallion(a,-1.497,9.173,-5.421,1.073,'brine','tide')
    waves(a,-3.168,1.492,-5.147,1.185,'brine')
    waves(a,2.616,2.246,-5.111,1.063,'brine')
    for s,_ in SIDES:
        strip(b,'honey',(s*2.461,23.063,-2.243),(-s*1.691,16.043,-3.332),
              1.234,.861)
        p.sleeve(s,A,edge=F,tip=F,size=1.173)
        p.hand(s,style='flat' if s>0 else 'palm',size=1.164)
        x=p.x*s
        disc(p.fore[s],'gold',x,p.wrist+.433,-.131,2.893,.633)
        if s>0:
            cut(p.fore[s],A,R(p.wrist+.162,5.637,5.119,.927,x,.782),
                R(p.elbow+.467,3.579,3.837,.718,x,.317))
            bevel(p.fore[s],F,x,p.wrist+.682,.784,5.748,1.632,5.389)
            cut(p.cape,A,R(2.672,4.639,4.347,.776,11.041,.991,.137),
                R(18.431,3.684,3.761,.682,5.416,.741))
            strip(p.cape,F,(x+4.932,3.594,-1.017),(x+8.731,3.947,-1.176),1.866,.771)
        else:
            drape=drop(p,s,A,F,13.443,w=5.338)
            cut(drape,A,R(-12.083,2.667,2.071,.528,-1.247,1.934,-.264),
                R(.382,1.179,2.137,.347,.292,1.841))
            cut(drape,F,R(-11.712,1.931,1.734,.476,5.238,2.226,.131),
                R(.569,2.196,1.945,.386,3.517,1.799))
            for j in range(3):
                x=2.937+j*.213
                y=11.612-j*3.616
                strip(drape,F,(x+1.573,-y-.371,-.218),(x-.826,-y+.161,-.188),.793,.492)
                bead(drape,'brine',x-1.831,-y+.537,-.031,.667)
    phial(p.grip[-1])
    perform(p,5.27,(9.711,13.869,-4.617,-5,-17,12),
            (-11.731,21.547,-3.719,4,-13,3),body=(1,13,0),look=(11,13,-6),blink=False,
            phase=.09,speed=2.177,pace=1.24,
            r={.197:(7.019,13.211,-5.517,1,-16,4),.371:(4.931,15.311,-6.711,3,7,3),
               .579:(2.276,18.682,-6.711,4,7,-8),.746:(4.511,16.288,-6.547,9,12,16),
               .861:(6.371,14.413,-5.539,3,8,-5)},
            l={.149:(-10.836,23.716,-4.046,2,-17,-3),.289:(-9.431,20.991,-4.628,7,27,-21),
               .427:(-7.396,20.961,-5.384,6,-8,13),.591:(-5.776,18.112,-6.711,2,21,-9),
               .733:(-8.244,20.094,-6.411,4,-13,12),.848:(-10.173,21.336,-4.669,7,6,-8)},
            watch={.18:(8,24,-3),.319:(2,32,7),.518:(-6,27,-3),.756:(-2,31,-4)},
            lean={.24:(-1,19,-1),.469:(4,9,3),.614:(-4,-2,0),.837:(2,16,1)},
            talking={1:{.27:(7.629,14.669,-6.347,12,-36,-7),
                         .469:(8.431,17.608,-6.329,29,-44,-15),
                         .731:(8.687,14.698,-5.029,7,-17,3)}})
    levels(p)
    return p
