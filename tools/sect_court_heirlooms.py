"""The elder's silver waves and the archivist's loose sleeves.

The fastening, the falling mass and the tips turn on different bones.
The embroidery is drawn in stitches on the local school dye charts.
"""
from math import pi, sin, cos
from carving import ring as R, bands, bevel, cut, strip
from folk_motion import product, matrix
from rig_art import SIDES
from sect_anatomy import yarn
from sect_court_stitch import C, M, DARK, RIM, SHADE, LINEN, lozenge, drop


def embroidery(p,elder):
    """A raised, split wing over the neck. The two tail feathers turn
    back under the lower foot. Use a lower flight on the dark sleeve."""
    strokes=set()
    def cord(*pts):
        for (x,y,w),(x1,y1,w1) in zip(pts,pts[1:]):
            n=max(abs(x-x1),abs(y-y1))*3
            for j in range(n+1):
                u=j/n
                a=x+(x1-x)*u
                b=y+(y1-y)*u
                r=.744*(w+(w1-w)*u)
                for xx in range(round(a)-3,round(a)+4):
                    for yy in range(round(b)-3,round(b)+4):
                        if (xx-a)**2+(yy-b)**2<r*r:strokes.add((xx,yy))
    def neck():
        cord((21,26,.5),(26,25,2.1),(29,22,1.9),(30,18,1.2),
             (29,15,1.1),(30,13,1.3),(32,12,1.52),(35,14,.5))
        cord((32,13,1.4),(35,13,.94),(37,15,.26))
        cord((31,12,.55),(30,10,.75),(31,8,.46))
        cord((32,12,.76),(33,10,.51),(36,9,.26))
        cord((27,24,1.03),(29,27,.88),(29,29,.83),(26,31,.38))
        cord((25,25,.83),(24,28,.73),(23,30,.47),(21,30,.39))
        strokes.discard((32,12))
    neck()
    cord((26,24,.6),(23,21,1.83),(20,17,2.45),(20,13,1.69),
         (22,9,1.34),(26,5,.92),(27,2,.41))
    cord((24,22,.78),(23,16,1.56),(24,13,1.16),(27,10,.8),(28,7,.45))
    cord((26,23,.78),(26,19,1.04),(26,17,.66),(28,15,.38))
    cord((22,22,1.58),(17,18,1.63),(15,14,1.18),(16,10,.77),(18,7,.42))
    cord((23,23,1.41),(16,21,1.78),(12,18,1.55),(10,14,.71),(10,11,.42))
    cord((21,24,1.34),(15,24,1.25),(11,22,.96),(9,20,.63),(7,17,.38))
    cord((20,25,1.17),(16,26,1.34),(11,25,.87),(6,24,.37))
    cord((27,24,1.12),(25,25,1.96),(20,27,1.46),(17,30,1.28),
         (14,33,1.9),(10,34,1.29),(6,34,.8),(3,36,.42))
    cord((20,27,1.56),(15,28,1.12),(10,28,1.18),(7,30,.66),(5,31,.38))
    cord((17,29,.97),(13,31,.97),(9,31,.38))
    cord((24,27,1.28),(21,31,1.17),(17,35,1.37),(14,37,.93),(10,38,.3))
    cord((31,21,.61),(32,20,.89),(34,18,1.21),(37,17,.39))
    gold=frozenset(strokes)
    def field(x,y,base,thread,wide=False,flip=False):
        a=41-x if flip else x
        b=y
        if wide:
            # Turn the wing towards the outside edge on narrow sleeves.
            a=min(41,round((a-5)*1.14))
            b=round(1.21*y-7)
        if (a,b) in gold:
            return thread,4 if (a,b-1) not in gold else 2 if (a,b+1) not in gold else 3
        if (a-1,b-1) in gold:return ('shadowgold',2) if thread==M else (thread,1)
        if base==LINEN:return LINEN,3 if x%13 not in (0,1) else 2
        return base,3 if x%14 in (3,4,5) else 1 if x%14 in (0,1) else 2
    p.rig.paint['bird']=(42,42,lambda x,y:field(x,y,C,M,not elder))
    p.rig.paint['duskbird']=(42,42,lambda x,y:field(x,y,DARK,M,True))
    if not elder:
        p.rig.paint['cinnabar']=(42,42,lambda x,y:field(x,y,LINEN,C,False,True))
    p.rig.texture('silk_cloud',26,19,lambda x,y:cloud(x,y))


def cloud(x,y):
    if y>=17:return M,3 if y==17 else 2
    if y==14 or x in (0,1,24,25) and y>=12:return 'pale',1
    if y>14:return LINEN,3
    for a,b in ((5,11),(11,8),(17,10),(22,7)):
        r=(x-a)**2+(y-b)**2
        if 5<=r<14 and (y<b+1 or x>a):return M,3
        if 14<=r<20 and y<=b+1:return 'pale',2
        if x==a and y==b:return M,2
        if b+1<y<=13 and a<x<a+3:return M,3
    return LINEN,2 if x in (0,1,8,9,21) else 3


def lock(a,ink,*marks,pattern=None):
    """A continuous tapered lock. Match each pair of end sections so
    their highlights flow across the corners rather than showing caps."""
    def section(point):
        x,y,z,w,d=point
        return R(y,w,d,min(w,d)*.23,x,z)
    if not pattern:
        pattern='silver_line' if ink=='locks' else 'silver_light' if ink=='strand' else 'silver_shade'
    for hi,lo in zip(marks,marks[1:]):
        if hi[1]-.08>lo[1]:
            cut(a,ink,section(lo),section(hi),north=pattern,south=pattern)
        else:
            strip(a,ink,hi[:3],lo[:3],hi[3],hi[4],end=lo[3:],north=pattern,south=pattern)


def silver_root(p):
    # Lower warm shadows, a cool full light on the high sweep. These
    # are the elder's own hair colours in all sixteen houses.
    yarn(p,{'locks':'735765 9e8588 cfb5ac edd4c6 fff0d9',
            'strand':'997780 be9e9b e1c3b6 f1ddd1 fff3e6',
            'raven_trim':'694959 8b6973 ad9193 ccb1ae ead2c1'})
    for tone,ink in (('line','locks'),('light','strand'),('shade','raven_trim')):
        def fibre(x,y,dye=ink):
            edge=x if x<6 else 11-x
            if edge==0:return dye,1 if x==0 else 2
            if x in (3,4) or x==8 and y<5:return dye,4 if y<6 else 3
            if x in (6,7):return dye,2
            return dye,3
        p.rig.texture('silver_'+tone,12,12,fibre)
    h=p.head
    a=p.hair
    bands(h,'locks',R(26.123,4.723,2.672,.467,0,1.73),
          R(27.623,7.121,4.956,.816,0,1.289),
          R(30.978,7.794,6.29,1.213,0,.693),south='silver_shade')
    bands(h,'locks',R(30.849,7.715,6.914,1.29),
          R(32.023,7.353,7.627,1.42,.068,.122),
          R(33.657,5.437,5.856,1.301,.278,.482),
          R(34.129,3.527,3.524,.881,.833,1.331),south='silver_line')
    # A small reverse curl under the pin conceals the join to the nape.
    bands(h,'locks',R(29.139,6.563,3.219,.742,.41,2.893),
          R(31.46,7.097,4.259,.934,.381,3.201),
          R(33.291,5.09,4.614,.762,1.298,2.421),
          R(34.333,3.952,3.479,.776,1.686,2.211),south='silver_line')
    for s in (-1,1):
        lock(a,'raven_trim',(2.42*s,32.617,-.771,2.035,3.65),
             (3.339*s,30.57,.317,2.316,4.188),
             (3.71*s,28.733,.491,1.951,3.121),
             (3.571*s,26.576,1.214,1.547,2.114),
             (3.999*s,24.608,2.286,.971,1.556))
        lock(a,'locks',(2.616*s,32.953,-.152,1.618,3.106),
             (3.743*s,31.16,.673,1.521,3.501),
             (4.049*s,29.498,1.229,1.447,3.27),
             (3.856*s,27.121,2.387,1.06,2.731))
        lock(a,'strand',(1.174*s,33.433,2.461,2.803,2.683),
             (2.185*s,32.373,3.369,2.507,2.151),
             (2.727*s,30.524,3.533,2.505,1.954),
             (2.644*s,28.557,3.763,2.264,1.704))
    # Paired waves straddle a centre part framing the three mark leaves.
    lock(a,'locks',(.178,34.264,1.658,2.224,3.451),
         (-.122,33.938,-1.432,2.163,3.037),
         (-.183,32.916,-3.173,1.956,1.781),
         (-.173,31.37,-3.163,1.626,1.178),
         (.241,30.989,-3.044,.96,.898))
    for s,swivel in ((-1,-.117),(1,.168)):
        lock(a,'strand',(.241+swivel,34.291,.628,2.177,3.086),
             (.716*s+swivel,33.551,-2.219,1.991,2.941),
             (.934*s+swivel,32.359,-3.277,1.753,1.687),
             (1.316*s+swivel,31.481,-3.603,1.232,1.306),
             (1.913*s+swivel,30.179,-3.682,.471,.752))
    for s,dx in ((-1,-.24),(1,.393)):
        lock(a,'strand',(.329,33.965,0,2.072,3.68),
             (.783*s+dx,33.17,-2.329,2.186,2.213),
             (1.473*s+dx,31.937,-3.172,1.628,1.624),
             (1.873*s+dx,30.853,-3.342,.973,1.302),
             (2.442*s+dx,30.082,-3.384,.529,.771))
        lock(a,'locks',(1.616*s,33.484,-1.136,1.871,2.869),
             (2.497*s,32.342,-2.911,1.8,1.95),
             (3.221*s,30.698,-2.873,1.296,2.065),
             (3.302*s,29.439,-3.063,.81,1.703),
             (3.641*s,28.192,-2.991,.43,.724))
        lock(a,'strand',(2.443*s,32.508,-1.012,1.717,3.284),
             (3.521*s,31.226,-2.077,1.673,2.389),
             (4.123*s,30.013,-1.643,1.386,1.84),
             (4.667*s,29.291,-.373,.719,1.306),
             (4.888*s,29.151,.688,.296,.625))
        # A tucked lock catches the roots of both free temple strands.
        lock(h,'locks',(2.892*s,30.559,-2.593,1.463,1.876),
             (3.121*s,29.361,-2.908,1.124,1.337),
             (3.396*s,28.616,-2.683,.518,.593))
        temple=h.joint('temple_'+str(s),s*3.149,29.563,-3.062)
        lock(temple,'strand',(3.026*s,30.027,-3.356,.881,1.054),
             (3.092*s,27.236,-3.213,.818,.931),
             (3.329*s,24.876,-3.132,.783,.922),
             (3.727*s,23.164,-3.299,.652,.664),
             (3.709*s,21.361 if s==1 else 22.171,-3.223,.51,.621),
             (3.213*s,20.867 if s==1 else 21.558,-3.328,.16,.282))
        if s>0:p.motion.append((temple.name,(2.4,1.3,2.1),.11*s))
    embroidery(p,True)


def silver_hair(p):
    h,a=p.head,p.hair
    # The swept comb has four folded tips on each side of a red stone.
    # A short gilt bridge and the narrow ribbon beneath it support the
    # two hanging drops. Keep the top of the pin visible from behind.
    bevel(a,SHADE,2.358,33.611,1.283,3.406,.841,3.288,rz=-9)
    strip(a,'shadowgold',(.582,32.875,1.342),(4.107,33.269,.896),1.108,1.427)
    lozenge(a,2.519,33.514,-.249,1.296,C)
    for j,(x,y,d) in enumerate(((1.834,35.793,1.207),(3.241,35.996,.676),
                                 (4.586,35.264,.294),(5.033,34.612,.261))):
        strip(a,M,(2.673,33.328,.237),(x*.54+1.461,y-.482,d+.048),
              .686,.722,end=(.835,.711))
        strip(a,RIM,(x*.54+1.461,y-.597,d+.048),(x,y,d),.836,.734,
              end=(.155,.29))
    for j,(xx,yy,bend) in enumerate(((6.794,34.558,.841),(7.047,33.417,.839),
                                     (6.648,32.392,.654),(5.814,31.574,.466))):
        z=.259-.18*j
        root=(3.336,32.837-j*.148,z)
        mid=(4.891+.236*j,yy-.588+.179*j,z+.115)
        strip(a,'shadowgold',root,mid,.758,.741,end=(bend,.691))
        strip(a,M,(root[0],root[1]+.17,z-.264),
              (mid[0],mid[1]+.23,z-.226),.68,.452,end=(bend,.573))
        strip(a,RIM,(mid[0]-.085,mid[1]+.18,z-.161),
              (xx,yy,z+.171),bend,.694,end=(.178,.152),lap=.27)
    for s in (-1,1):
        lozenge(a,3.911,32.939,.147+1.447*s,1.037,C)
    strip(a,M,(1.131,32.451,1.047),(9.934,31.677,-1.333),.224,.381)
    for k,x in enumerate((9.694,8.163)):
        z=-1.372+.349*k
        lozenge(a,x,31.662+k*.133,z,.728,C)
        drop(p,h,'pin_'+str(k),x,31.594+k*.146,z,3.878-.637*k,C if k==0 else M)
    for j in range(5):
        bevel(a,M,8.202+j*.372,31.457-.322*sin(j*pi/4),-1.084-j*.062,.247,.227,.271)
    # A soft, close collar of hair sits above the actual swept waves.
    # The lower bundles are individually articulated near the shoulder
    # rather than hanging as a single rigid weight from the head.
    b=h.joint('fall',.33,31.693,3.456)
    waves=[b.joint('salt_0',2.693,24.859,5.74),
           b.joint('salt_1',7.023,24.923,6.076)]
    tip=waves[1].joint('silver_tip',11.901,19.12,7.634)
    for k in range(6):
        x=-3.534+k*1.313
        z=3.874+.569*(k%3)
        w=2.422 if k not in (0,5) else 1.98
        depth=2.456 if k%2 else 2.993
        ink=('locks','strand','raven_trim','locks','raven_trim','strand')[k]
        q=x+2.387+.431*k
        y=24.983-.168*k
        start=(q,y,z+1.579,w+.349,depth)
        lock(b,ink,(x*.69,32.274,3.141,w,2.796),
             (x,30.823,z,w,depth),(x+.282,28.679,z+.541,w+.211,depth),
             (x+.967+.278*k,26.699,z+1.171,w+.283,depth),start)
        a=waves[k//3]
        f=q+3.616+.352*k
        mid=(f,20.044-.279*k,z+3.133,w+.43,depth)
        lock(a,ink,(q-.239,y+.471,z+1.541,w+.293,depth),
             (q+1.372,y-2.161,z+2.413,w+.463,depth+.378),
             (q+3.031+.213*k,y-3.252,z+2.836,w+.398,depth+.268),mid)
        a=tip if k>2 else a
        stop=11.583-1.099*k if k<3 else 8.221+1.916*(k-3)
        end=f+1.08-.38*(k%3)
        lock(a,ink,(f-.107,mid[1]+.49,z+3.104,w+.41,depth),
             (f+1.311,mid[1]-1.875,z+3.82,w+.246,depth+.169),
             (f+1.866,stop+3.023,z+4.29,w-.02,depth-.087),
             (end+.931,stop+1.578,z+3.761,w-.289,depth-.667),
             (end,stop+.351,z+3.282,w*.613,depth*.468),
             (end-1.418,stop,z+3.142,.261,.354))
    # Loose waves leave air between their tips. Curve the longest
    # light edge back towards the body in front of the darker bundle.
    lock(b,'strand',(2.104,33.029,2.289,2.386,2.414),
         (3.67,31.614,2.563,2.265,2.441),(4.168,29.326,2.73,2.116,2.219),
         (4.929,27.537,3.082,1.951,2.151),(6.561,26.198,3.814,1.723,2.063),
         (8.314,25.409,4.921,1.197,1.509))
    lock(waves[1],'strand',(7.638,25.778,4.217,1.638,1.718),
         (10.231,25.08,4.892,1.997,1.471),(12.133,24.183,5.143,2.19,1.974),
         (14.138,22.45,5.191,1.713,1.776),(15.389,20.716,5.663,1.649,1.623),
         (15.518,19.029,6.306,1.092,1.077),(15.044,18.076,6.643,.302,.453))
    lock(waves[1],'locks',(6.913,25.293,6.654,1.992,2.271),
         (9.477,23.721,7.676,2.131,2.489),(12.875,22.977,8.799,1.976,1.826),
         (15.253,21.617,8.527,1.705,1.16),(16.826,19.82,8.492,1.437,1.031),
         (17.114,18.367,8.117,.907,.744),(16.663,17.449,8.247,.269,.287))
    lock(tip,'strand',(11.473,20.056,6.419,1.347,1.279),
         (13.592,18.182,6.443,1.643,1.427),(14.639,16.412,6.478,1.756,1.407),
         (14.486,14.917,6.799,1.413,1.133),(13.619,13.264,7.521,.902,.936),
         (12.419,12.741,7.814,.318,.429))
    for j in (b,*waves):
        p.motion.append((j.name,(2.86,3.117,3.081),.11+.019*len(p.motion)))


def waves(a,name):
    """Keep the mass behind the collarbone as the head turns. The
    longest tip follows the movement of the outer sweep a beat later."""
    from sect_court_pose import sample, local
    from sect_court_silk import thin
    from sect_footing import replace
    paths={part:{} for part in ('fall','salt_0','salt_1','silver_tip','temple_-1')}
    times={j*a.seconds/16 for j in range(17)}
    for key in ('body','head'):
        for marks in a.tracks.get(key,{}).values():
            times.update(float(t) for t in marks)
    for t in sorted(times):
        u=min(1,t/a.seconds)
        pitch,yaw,tilt=sample(a,'body',t)
        head=sample(a,'head',t)
        past=sample(a,'body',(t-.263)%a.seconds if a.data['loop'] else max(0,t-.263))
        lag=min(14,max(-14,past[1]-yaw))
        sway=sin(2*pi*(u-.137))
        back=sin(2*pi*(u+.153))
        rest=name in ('vigil','doze')
        wind=13 if name in ('walk','amble') else 4 if name=='work' else 0
        if name=='sleep':
            skull=product(matrix((pitch,yaw,tilt)),matrix(head))
            poses={'fall':local(skull,matrix((14,12,2))),
                   'salt_0':(7,9,11),'salt_1':(8,10,18),'silver_tip':(5,-5,12)}
        else:
            skull=product(matrix((pitch,yaw,tilt)),matrix(head))
            root=matrix((max(-13,min(6,.31*pitch+head[0]*.12))-1.1+1.22*sway,
                         min(12,max(-12,yaw*.37+head[1]*.12+lag*.23+2.41*back)),
                         (2.6 if rest else .14)+1.53*sway))
            poses={'fall':local(skull,root),
                   'salt_0':((-18 if rest else -3)-wind*.46+1.81*back,
                             lag*.37+3.21*sway,(9 if rest else 2)+3.19*back),
                   'salt_1':((-21 if rest else -5)-wind+2.86*back,
                             -4.19+lag*.47+3.11*back,(15 if rest else 1)+3.96*sway),
                   'silver_tip':((-16 if rest else 3)+3.91*sway,
                                 lag*.21+4.21*back,(6 if rest else 2)+4.99*back)}
        poses['temple_-1']=(2.61*back,1.614*sway,1.29*sway)
        for part,turn in poses.items():paths[part][u]=turn
    for k,marks in paths.items():replace(a,k,thin(marks,.147))


def gather(a,i):
    """Catch the long train on the downward beat of the walk. Let the
    ankle emerge at each turn. Resolve the lift under the torso without
    pulling either shoulder or raising the leg."""
    from sect_anatomy import transpose
    from sect_court_pose import sample, mul
    from sect_footing import replace
    marks={}
    for j in range(17):
        u=j/16
        beat=.5-.5*cos(4*pi*u)
        rise=.28+.71*beat if i==17 else .06+.181*beat
        frame=matrix(sample(a,'body',u*a.seconds))
        marks[u]=mul(transpose(frame),(0,rise,0))
    replace(a,'hem',marks,True)


def archive_root(p):
    """The scholar wears an off-centre cap, exposing a large rolled
    forelock against the brim. Turn the dark tips up past the ears."""
    yarn(p,{'locks':'200f15 301a22 46262a 5d3336 804240',
            'raven_trim':'1a1018 23121c 391e23 4a2831 673e3d',
            'strand':'2d171e 432228 533038 703d39 92584d'})
    for tone,ink in (('light','strand'),('shade','raven_trim')):
        def curl(x,y,dye=ink):
            if x==0 or x==7:return dye,1
            if x in (1,4,5):return dye,3 if y<4 else 2
            return dye,2 if y<7 else 1
        p.rig.texture('quill_'+tone,8,11,curl)
    def brush(ink,*sections):
        lock(p.hair,ink,*sections,
             pattern='quill_light' if ink=='strand' else 'curls' if ink=='locks' else 'quill_shade')
    h=p.head
    bands(h,'locks',R(26.115,4.261,2.669,.536,0,1.834),
          R(28.861,7.393,4.518,.873,.068,1.357),
          R(31.792,7.663,5.984,1.182,0,.767),south='curls')
    bands(h,'locks',R(30.99,6.966,6.263,1.152,0,-.169),
          R(32.248,7.209,6.636,1.219,-.17,.154),
          R(33.79,5.347,5.776,1.224,-.461,.331),north='curls')
    for k in range(5):
        x=(k-2)*1.218
        brush('locks' if k%2 else 'raven_trim',(x*.879,32.41,2.187,2.125,3.006),
              (x,30.18,2.999,2.316,2.573),(x*.959,28.09,3.343,1.881,2.177),
              (x+.68,26.799+.152*(k%2),3.768,1.679,1.835),
              (x+1.128,26.123,3.813,.623,.832))
    for s in (-1,1):
        brush('raven_trim',(2.019*s,32.367,-.316,2.452,3.649),
              (3.66*s,30.113,.163,2.711,3.068),
              (3.719*s,28.163,.712,1.884,2.713),
              (4.153*s,27.079,1.375,1.319,1.922),
              (4.793*s,26.413,1.732,.45,.713))
        brush('locks',(2.399*s,32.183,-.292,2.169,4.372),
              (3.482*s,30.374,-.448,1.776,3.761),
              (4.406*s,29.269,-.119,1.557,2.331),
              (5.167*s,28.962,.308,1.193,1.541),
              (5.469*s,28.808,1.205,.482,.736))
        brush('raven_trim',(2.469*s,31.965,-1.791,1.713,2.77),
              (3.014*s,29.197,-2.501,1.029,1.397),
              (3.197*s,26.799,-2.667,.776,.914),
              ((3.193 if s>0 else 3.652)*s,24.998 if s>0 else 25.718,
               -2.593,.481,.677))
    for k,ink in enumerate(('raven_trim','locks','strand')):
        # Longer waves cascade down the scroll side of the face.
        y=31.771+.561*k
        z=-3.481+.272*k
        brush(ink,(-.198,33.416,-1.491,2.224,2.296),
              (.438+.156*k,y,-2.863,2.103,2.121),
              (1.419+.391*k,y-1.734,z+.249,1.744,1.677),
              (2.812+.684*k,y-2.603,z+.222,1.502,1.228),
              (4.016+.487*k,y-2.946,z+.848,.94,1.133),
              (4.862+.386*k,y-3.101,z+2.074,.382,.411))
    brush('locks',(-.352,33.349,-1.336,2.661,3.127),
          (-1.678,32.399,-2.671,1.813,2.279),
          (-2.312,31.107,-3.279,1.537,1.522),
          (-2.496,29.833,-3.368,1.183,1.052),
          (-2.979,28.599,-3.462,.674,.762),(-3.519,28.14,-3.178,.24,.418))
    brush('strand',(-1.469,33.641,-.439,1.851,3.421),
          (-2.741,32.397,-2.017,1.412,2.291),
          (-3.297,31.153,-2.766,1.719,1.673),
          (-4.301,30.321,-2.215,1.172,1.29),
          (-4.981,29.638,-1.614,.353,.692))
    # The low knot is gathered, but leaves a pair of free locks.
    knot=h.joint('fall',.638,28.843,3.263)
    bands(knot,'raven_trim',R(26.996,2.591,2.252,.466,.676,3.812),
          R(28.217,3.473,2.384,.572,.711,3.428),
          R(29.372,3.227,2.036,.447,.576,3.071),south='curls')
    bevel(knot,SHADE,.731,27.357,3.694,3.417,1.079,2.826,rz=-7)
    bevel(knot,M,.707,27.412,3.708,3.463,.233,2.851,rz=-7)
    for j in range(3):
        lock(knot,'locks' if j!=1 else 'strand',
             (.742+.577*(j-1),27.046,3.671,1.516,2.642),
             (1.27+1.153*(j-1),25.346,4.182,2.344,2.197),
             (1.128+1.139*(j-1),22.282,4.636,2.099,1.877),
             (1.735+1.423*(j-1),19.512+.413*j,5.318,1.324,1.042),
             (2.533+1.389*(j-1),18.681+.441*j,5.716,.33,.591),pattern='curls')
    p.motion.append(('fall',(4.66,5.276,4.932),.173))


def archive_cap(p):
    h=p.head
    hinge=(0,35.692,.209)
    incline=dict(rz=-13.4,pivot=hinge)
    # Double central band, folded back and a raised gilt welt. A light
    # paper panel sits a little forward of the darker temple flaps.
    bands(h,(DARK,M,RIM,SHADE,C),R(31.419,6.961,6.393,1.061,.161,-.019),
          R(31.866,7.326,6.981,1.046,.161,-.019),
          R(32.117,7.423,7.018,1.066,.161,-.019),
          R(32.264,7.298,6.923,1.021,.161,-.019),
          R(35.172,6.765,6.282,.731,.255,.188),
          R(35.89,6.32,5.774,.683,.291,.28),**incline)
    cut(h,C,R(32.171,4.942,.611,.095,-.131,-3.518),
        R(35.826,4.033,.586,.124,-.091,-2.779),north='bird',**incline)
    cut(h,M,R(31.819,5.497,.649,.141,.013,-3.549),
        R(32.246,5.419,.641,.124,.013,-3.482),north='braid',**incline)
    for s in (-1,1):
        bands(h,C,R(32.054,.547,4.549,.122,3.287*s,.367),
              R(33.293,.702,4.386,.153,3.484*s,.342),
              R(35.873,.538,3.199,.111,3.211*s,.503),**incline)
        cut(h,DARK,R(32.519,.541,2.181,.11,3.641*s,.575),
            R(34.669,.364,1.387,.081,3.597*s,.412),**incline)
    strip(h,SHADE,(2.091,32.336,.024),(6.493,33.427,-.424),.549,1.12)
    strip(h,C,(2.966,32.623,.02),(6.451,33.548,-.48),.151,1.246)
    bevel(h,M,6.311,33.41,-.407,.419,.593,1.126,rz=11)
    drop(p,h,'drop_1',6.43,33.31,-.479,5.311,C)
    strip(h,'leather',(6.247,33.398,-.486),(7.247,31.041,-.565),.249,.351)
    h.box('leather',7.397,30.762,-.57,.392,1.538,.35,rz=19)
    h.box(M,7.064,31.61,-.52,.348,.477,.364,rz=21)


def archive_cuff(p,joint,s):
    """Red lining, an ivory return and an embroidered fly. The short
    side rides up against the scroll case. The long side falls clear
    of the writing hand. The corner hangs from a second seam."""
    from sect_anatomy import SHOULDER
    x=SHOULDER*s
    right=s>0
    label='r' if right else 'l'
    shift=1.412 if right else 0
    def hoop(y,dx,z,w,d,angle=0):
        return R(y,w,d,min(w,d)*.194,x+s*dx,z,angle*s)
    def seam(y,dx,z):
        return x+s*dx,y,z
    bands(joint,SHADE,
          hoop(4.417+shift,2.117,.991,3.851,1.474,-.269),
          hoop(8.108,1.517,1.217,4.282,1.636,-.18),
          hoop(13.331,.614,1.183,3.872,1.913),
          hoop(16.433,.067,.764,3.127,1.889))
    # Curved, doubled-back edge over the reverse of the wrist.
    bands(joint,LINEN,
          hoop(2.975+shift,3.657,1.117,1.319,1.761,-.219),
          hoop(5.732+shift*.4,3.826,1.727,3.872,1.332,.377),
          hoop(8.151+shift*.2,2.539,2.136,4.452,1.066,.24),
          hoop(12.638,1.617,1.788,3.714,1.142),
          hoop(15.923,.518,1.324,2.813,1.148))
    strip(joint,'pale',seam(5.367+shift*.4,3.429,2.263),
          seam(8.624+shift*.2,4.546,2.483),.539,.469,end=(.758,.621))
    # A narrow border remains visible between the darker layers.
    bands(joint,C,
          hoop(4.691+shift,1.482,.021,2.807,1.162,-.272),
          hoop(8.632,.913,.129,3.361,1.271,-.11),
          hoop(13.426,.439,.159,3.569,1.522),
          hoop(16.627,-.084,.041,3.316,1.683))
    bands(joint,LINEN,
          hoop(5.614+shift,.496,-.627,2.167,.727,-.424),
          hoop(9.491,.119,-.704,2.617,.812),
          hoop(16.813,-.44,-.514,2.469,1.491))
    strip(joint,M,seam(6.127+shift,-.478,-.991),seam(16.599,-1.573,-1.131),
          .353,.325,end=(.268,.497))
    # The lower embroidered corner can swing, even while the wrist
    # is holding still. Allow a long lap at the join for the turn.
    mid=10.212+.282*shift
    a=joint.joint('cloud_'+label,*seam(mid,1.581,-.778))
    peak=6.723+shift
    cut(joint,LINEN,
        hoop(mid-.753,1.96,-.838,4.938,1.213,.287),
        hoop(13.417,1.083,-.882,4.319,1.234,.147),north='wraps')
    cut(joint,LINEN,
        hoop(13.417,1.083,-.882,4.319,1.234,.147),
        hoop(16.82,.187,-.611,3.311,1.532,.103),north='wraps')
    strip(joint,'pale',seam(mid-.68,.201,-1.442),
          seam(16.647,-1.137,-1.366),.574,.394,end=(.413,.454))
    # Overlapping folds conceal the back of the cut even in profile.
    cut(a,LINEN,
        hoop(3.638+shift,3.347,.679,1.559,1.719,.037),
        hoop(peak+.891,2.958,.713,5.063,2.531,.422))
    cut(a,LINEN,
        hoop(peak,2.886,-.607,5.283,1.334,.39),
        hoop(mid+.617,1.682,-.919,4.661,1.324,.213),north='silk_cloud')
    strip(a,M,seam(peak-.93,.237,-1.299),
          seam(peak+1.031,5.479,-1.297),.244,.324)
    strip(a,M,seam(peak-.962,.233,-1.31),
          seam(mid+.487,-.51,-1.512),.287,.329)
    strip(a,'pale',seam(peak-.892,.435,-1.254),
          seam(3.886+shift,3.301,.543),.679,.657,end=(.913,.699))
    strip(a,'pale',seam(peak+1.046,5.308,-1.033),
          seam(3.912+shift,3.581,1.11),.593,.726,end=(.777,.815))
    # The inner lining remains visible from close, over the rolled rim.
    cut(a,SHADE,
        hoop(3.782+shift,3.324,-.301,.915,.654,.073),
        hoop(peak+.183,2.706,-.437,4.392,1.059,.388))
    cut(a,C,
        hoop(4.397+shift,3.249,-.724,.782,.272,.049),
        hoop(peak+.035,2.714,-1.019,3.638,.426,.372),north='sidefold')
    strip(a,'pale',seam(peak+.91,5.391,-1.211),
          seam(3.868+shift,3.683,-.433),.661,.539,end=(.496,.536))
    strip(a,LINEN,seam(peak-.866,.296,-1.287),
          seam(3.959+shift,3.138,-.413),.582,.731,end=(.517,.641))


def pages(a,name):
    """Release the two sleeve corners at different times. Measure the
    sweep from each of the moving arms, tapering it on the cushion."""
    from sect_court_pose import sample
    from sect_court_silk import thin
    from sect_footing import replace
    for s,side in SIDES:
        k='cloud_'+side[0]
        fore='fore_'+side
        upper='arm_'+side
        marks={}
        times={j*a.seconds/16 for j in range(17)}
        for part in (fore,upper):
            times.update(float(t) for t in a.tracks.get(part,{}).get('rotation',{}))
        for t in sorted(times):
            u=min(1,t/a.seconds)
            past=(t-.179)%a.seconds if a.data['loop'] else max(0,t-.179)
            turn=sample(a,upper,t)
            then=sample(a,upper,past)
            delay=sample(a,fore,past)[0]-sample(a,fore,t)[0]
            lead=min(11,max(-11,.27*(then[0]-turn[0])+.13*delay))
            shift=min(9,max(-9,.32*(then[2]-turn[2])))
            beat=sin(2*pi*(u-.177*s))
            breath=sin(2*pi*(u+.077*s))
            quiet=name in ('doze','vigil','sleep')
            marks[u]=(-1 if quiet else 3.317*beat+lead,
                      2*s+breath*.711 if quiet else 3.622*s+2.631*breath+shift*.52,
                      1.4*s if quiet else 3.114*s+2.753*breath+shift*.37)
        replace(a,k,thin(marks,.102))


def archive_hand(p,s):
    """Wrap the thumb over the case rim or pinch the calligraphy
    brush. Keep the centre of either palm at its active item socket."""
    from sect_anatomy import SHOULDER, PALM
    x,y=SHOULDER*s,PALM
    hand=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bevel(hand,'skin',x,y,-.013,1.594,1.976,1.246)
    if s>0:
        for n in range(4):
            dy=.713-.474*n
            reach=1.259+.141*sin(n)
            bevel(hand,'skin',x+.061,y+dy,-.676,1.437,.403,.688,rz=-4)
            strip(hand,'skin',(x+.438,y+dy,-.861),
                  (x+reach,y+dy-.057,-1.175),.445,.493,end=(.371,.482))
        strip(hand,'skin',(x-.632,y+.258,-.37),(x-.527,y+1.12,-.766),
              .683,.651,end=(.604,.629))
        strip(hand,'skin',(x-.579,y+1.078,-.782),(x+.203,y+1.237,-.934),
              .582,.641,end=(.428,.558))
    else:
        for n in range(4):
            dx=-.697+.452*n
            upper=.842-.118*n
            strip(hand,'skin',(x+dx,y+upper,-.179),(x+dx,y+upper+.064,-.953),
                  .427,.534,end=(.394,.463))
            strip(hand,'skin',(x+dx,y+upper+.084,-.887),
                  (x+dx+.071,y-.156-.166*n,-1.069),.411,.533,end=(.371,.436))
        strip(hand,'skin',(x+.671,y-.781,-.034),(x+.872,y-.573,-.916),
              .627,.738,end=(.677,.602))
        strip(hand,'skin',(x+.873,y-.593,-.87),(x+.296,y-.054,-1.246),
              .626,.694,end=(.454,.473))


def archive_back(p):
    """The cloud border returns on two matching back panels."""
    a=p.skirt
    for s in (-1,1):
        cut(a,LINEN,R(3.41,3.619,1.362,.244,4.422*s,4.589,-.29*s),
            R(17.814,1.294,.88,.175,1.832*s,2.41),south='wraps')
        cut(a,LINEN,R(3.58,3.849,.737,.146,4.411*s,5.087,-.295*s),
            R(6.813,3.114,.648,.128,3.778*s,4.717,-.164*s),south='silk_cloud')
        strip(a,'shadowgold',(2.51*s,3.943,5.486),(1.148*s,17.763,2.812),.236,.333)
        strip(a,C,(2.104*s,3.143,5.313),(.913*s,17.908,2.685),.449,.38)
    cut(a,SHADE,R(9.763,3.782,.744,.156,0,3.83),
        R(18.396,2.544,.639,.135,0,2.381),south='bird')
    for s in (-1,1):
        strip(p.trim,LINEN,(2.656*s,24.039,1.884),(1.783*s,18.523,2.338),1.184,.844)
        strip(p.trim,M,(2.184*s,24.241,2.114),(1.287*s,18.591,2.826),.244,.467)
