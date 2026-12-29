"""Sewing for the second court. The figure, facial anchors, house dyes
and every hand socket belong to the original youth rig. A fitted hood,
loose locks and embroidery are drawn independently for each wearer.
"""
from math import sin, cos, pi
from carving import ring as R, cut, bands, bevel, strip
from rig_art import SIDES
from sect_anatomy import HIP, SHOULDER, yarn
from sect_art import C, M


LINEN='rice'
PURL='laces'
DARK='sable'
KNOT='oath'


def charts(p,i,sewn=False):
    # Derive the underlayer and its highlights from each house's hair.
    # Do not substitute Ember's copper, brown, green or black outside it.
    def dye(key,levels):
        bank=p.rig.skin.color[key]
        return ' '.join(bytes(bank[j]).hex() for j in levels)
    yarn(p,{'deep_locks':dye('locks',(0,0,1,2,3)),
            'outer_locks':dye('locks',(0,1,2,3,4)),
            'braid_shine':dye('locks',(0,1,3,3,4)),
            'loose_locks':dye('locks',(0,1,1,2,3)),
            'hearth':dye(C,(0,0,1,2,3)),
            'casing':dye(M,(0,1,2,3,3))})
    for j,ink in enumerate(('deep_locks','outer_locks','braid_shine','loose_locks')):
        def strokes(x,y,q=ink,v=j):
            shift=(y+v)//8
            if x in (0,11):return q,1
            if x in (2+shift,7-shift) and 2<y<9:return q,3
            if x==3 and y<6:return q,4 if v==2 else 3
            if 7<x<11 and y>7:return q,1
            return q,2
        p.rig.texture('tuft_'+str(j),12,13,strokes)
        if i==5 or sewn:
            def flowing(x,y,q=ink):
                if x in (0,13):return q,1
                return q,3 if x in (3,4,9) else 2
            p.rig.texture('tail_'+ink,14,6,flowing)
    flight(p,i,sewn)


def flight(p,i,sewn=False):
    """A flying house bird in twisted gold. The long outer wing is
    visible around the curved front of the sleeve, the tail turns
    up again at the binding. Sew on the resident's own cloth."""
    stitches=set()
    def feather(*path):
        for (x0,y0,w0),(x1,y1,w1) in zip(path,path[1:]):
            n=max(abs(x1-x0),abs(y1-y0))*2
            for k in range(n+1):
                u=k/n
                x,y=x0+u*(x1-x0),y0+u*(y1-y0)
                r=(w0+(w1-w0)*u)*.667
                for xx in range(round(x)-2,round(x)+3):
                    for yy in range(round(y)-2,round(y)+3):
                        if (xx-x)**2+(yy-y)**2<=r*r:stitches.add((xx,yy))
    feather((22,24,2),(27,22,2.6),(30,19,1.8),(28,13,1.4),(31,11,1.7),
            (34,11,1.2),(36,13,.48))
    feather((30,11,.9),(30,9,.8),(29,7,.35))
    feather((31,11,.85),(32,8,.81),(35,7,.37))
    for track in (
            ((25,21,2.1),(21,17,1.9),(18,14,1.6),(15,9,1.3),(14,4,.45)),
            ((24,23,1.8),(19,20,1.7),(15,16,1.6),(11,10,1.1),(10,6,.4)),
            ((22,23,1.62),(18,22,1.63),(12,18,1.52),(8,13,1.12),(6,9,.36)),
            ((22,24,1.4),(16,24,1.62),(11,22,1.43),(6,19,1.16),(3,16,.38)),
            ((21,24,1.36),(15,26,1.34),(11,26,1.22),(6,24,.39)),
            ((25,20,1.05),(23,14,1.43),(20,10,1.18),(20,3,.37)),
            ((27,19,.94),(27,14,1.13),(24,8,.84),(25,5,.41)),
            ((24,25,1.5),(28,26,1.36),(30,29,.89),(34,30,.41)),
            ((24,25,1.55),(20,29,1.5),(15,32,1.26),(10,35,1.13),(8,39,1.03),
             (10,42,.84),(15,42,.82),(17,40,.74),(15,38,.61),(13,39,.37)),
            ((23,26,.9),(25,30,1.29),(24,34,1.51),(21,37,1.04),(19,42,1.21),
             (22,45,1.13),(28,45,.79),(31,43,.91),(31,40,.77),(29,39,.42)),
            ((25,28,.79),(29,32,1.03),(35,34,.94),(37,37,.46)),
            ((19,29,.87),(15,29,.91),(9,30,.81),(6,33,.42))):
        feather(*track)
    golden=frozenset(stitches)
    def sew(ground,mirror):
        def stitch(x,y):
            a=39-x if mirror else x
            if (a,y) in golden:return M,4 if (a,y-1) not in golden else 3
            if (a-1,y-1) in golden:return 'casing',2
            if ground==LINEN:return ground,3 if x not in (1,8,31) else 2
            return ground,1 if x<3 else 2+int(x in (7,8,21))
        return stitch
    p.rig.texture('gilt_flight',40,49,sew(LINEN,i in (5,6)))
    if i==5 or sewn:p.rig.texture('copper_flight',40,49,sew(C,False))


def lock(a,tone,*rows):
    """Curved facets run all the way to the end of each lock. Drape
    at arbitrary angles with a bevel across both broad faces."""
    ink=('deep_locks','outer_locks','braid_shine','loose_locks')[tone]
    chart='tuft_'+str(tone)
    def rim(q):
        x,y,z,w,d=q
        return R(y,w,d,min(w,d)*.247,x,z)
    for top,bottom in zip(rows,rows[1:]):
        cut(a,ink,rim(bottom),rim(top),north=chart,south=chart,west=chart,east=chart)


def crown(p,i):
    """Rounded cap with a taper behind the ears. Stop at the neckline
    so the chin can follow the next person without dragging the coat."""
    a=p.head
    scale={5:.942,6:.894,7:.96,8:.951}[i]
    bands(a,'deep_locks',R(26.548,5.079*scale,2.654,.566,0,1.528),
          R(27.984,7.421*scale,4.311,.917,0,1.306),
          R(30.998,7.984*scale,5.576,1.253,0,.803),north='tuft_0',south='tuft_0')
    bands(a,'outer_locks',R(30.793,7.457*scale,6.143,1.228,0,-.108),
          R(31.804,7.89*scale,6.83,1.402,0,-.12),
          R(32.877,6.362*scale,5.916,1.157,.18,.15),
          R(33.427,4.258*scale,3.751,1.027,.237,.442),north='tuft_1',south='tuft_1')
    for s,_ in SIDES:
        lock(a,3,(2.878*s,31.637,-.917,1.887,3.73),
             (3.343*s,29.984,-1.016,1.69,3.511),
             (3.404*s,28.741,-.259,1.496,2.842),
             (3.247*s,27.648,.718,.913,1.392))
    if i==6:return
    for j in range(5):
        x=(j-2)*1.254
        end=(27.211 if i==5 else 25.843)+abs(x)*.187
        lock(p.hair,3 if j in (1,4) else 1,
             (x*.487+.283,33.147,.864,1.961,2.449),
             (x*.932+.086,31.886,2.343,1.82,2.248),
             (x*1.141,30.223,3.156,1.813,1.81),
             (x*1.216,28.452,3.032,1.66,1.513),
             (x+.436,end,2.378,.906,.827))


def fleece(p):
    """Tuck separate soft tufts against a thin backing. Offset the
    visible row from the deeper wool so the edge reads even in profile."""
    a=p.body
    for s,_ in SIDES:
        r=4.084*s
        bands(a,PURL,R(22.871,3.996,4.747,1.01,r+.223*s,.238,-.181*s),
              R(24.283,4.519,5.42,1.13,r,.102,-.123*s),
              R(25.212,3.381,3.767,.823,r-.221*s,.068,-.071*s))
        def tuft(x,y,z,w,h,d,j):
            low=PURL if j%3 else 'silkshade'
            mid=LINEN if j%4 else PURL
            high=LINEN if j%5 else 'butter'
            bands(a,[low,mid,high],
                  R(y-h*.553,w*.716,d*.702,.179*min(w,d),x+s*.167,z+.113),
                  R(y-h*.337,w,d,.236*min(w,d),x+s*.098,z-.076),
                  R(y+h*.317,w*.942,d,.231*min(w,d),x,z),
                  R(y+h*.548,w*.751,d*.721,.186*min(w,d),x-.049*s,z+.054))
        for row in range(3):
            for j in range(5-row):
                u=(j-(4-row)*.5)*1.041
                y=23.441+row*.813-.164*u+.227*((row+j)%2)
                w=1.146+.207*((j+row*2)%3)
                z=-2.793+.147*abs(u)+.11*row
                tuft(r+s*u,y,z,w,1.113+.13*row,1.464+.21*(j%2),row*5+j)
        for row in range(2):
            for j in range(4):
                x=r+s*(2.007-.278*row-.114*(j-2)**2)
                y=23.598+row*.846+.199*(j%2)
                tuft(x,y,-1.281+j*1.213,1.517-.148*row,1.386,1.763,j+row)
        for j in range(4):
            tuft(r+(j-1.5)*1.085*s,24.129+.193*(j%2),2.349,1.431,1.604,1.484,j)


def storm_cuff(p,s):
    """The linen is narrow at the shoulder. The inner brown glove
    is inset a few threads inside an oblique, turned-back cuff."""
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,LINEN,R(18.081,2.989,3.13,.664,x),
          R(21.727,2.891,3.016,.653,x-.137*s),
          R(23.54,2.64,2.994,.655,x-.331*s),
          R(24.042,2.039,2.237,.491,x-.669*s),north='linen')
    bevel(a,PURL,x,18.922,-.058,3.072,.517,3.274,rz=-s*5)
    a=p.fore[s]
    bands(a,LINEN,R(14.352,3.953,4.011,.797,x+.364*s,-.442,-.127*s,.139),
          R(15.486,3.764,3.716,.831,x+.219*s,-.269,-.164*s),
          R(17.241,3.248,3.366,.687,x+.108*s,-.163),
          R(18.916,3.014,3.171,.647,x,-.036),north='linen')
    bands(a,[PURL,LINEN],R(13.827,4.278,4.238,.882,x+.383*s,-.477,-.187*s,.126),
          R(14.169,4.354,4.289,.873,x+.377*s,-.439,-.176*s,.139),
          R(14.912,4.033,4.07,.813,x+.373*s,-.412,-.171*s,.152),north='linen')
    cut(a,DARK,R(13.77,3.396,3.257,.699,x+.402*s,-.453,-.182*s,.134),
        R(14.343,3.261,3.224,.658,x+.417*s,-.431,-.189*s,.161))
    strip(a,PURL,(x+s*.961,18.358,-1.13),(x+s*1.779,14.117,-1.831),
          .299,.429,end=(.347,.36))
    # A short triangular return beside the hand, as in the tucked sleeve.
    cut(a,LINEN,R(11.658,.594,1.58,.129,x+1.897*s,-.698,-.472*s),
        R(16.81,1.49,3.617,.326,x+1.497*s,-.513,-.083*s),north='linen')
    strip(a,PURL,(x+s*2.051,14.823,.779),(x+s*1.853,11.638,-1.127),
          .459,.519,end=(.313,.42))


def cloak(p):
    """Two long white overpanels and a capeline. The gold wing sits
    below the lantern, clear of the inside seam."""
    from sect_youth_cloth import sail
    a=p.cape
    # Each seam has a lighter fold and an inner shadow.
    for s,_ in SIDES:
        cut(a,'silkshade',R(4.238,3.303,2.373,.528,s*4.693,3.786,.184*s),
            R(23.499,2.347,2.386,.472,s*2.689,1.963))
        cut(a,LINEN,R(4.522,3.291,3.137,.634,s*5.268,2.946,.31*s),
            R(23.611,2.239,2.817,.531,s*3.259,1.473),north='linen',south='linen')
        cut(a,PURL,R(5.164,1.739,2.734,.361,s*6.578,1.148,.413*s),
            R(23.647,1.584,2.297,.317,s*4.759,1.371),north='linen')
        strip(a,LINEN,(s*6.685,5.979,.781),(s*5.132,23.238,.612),
              1.179,2.018,end=(.724,1.647))
        sail(a,LINEN,4.313,23.298,2.645,1.75,s*4.089,4.919,
             top=s*2.943,z1=2.113,thick=.873,fall=.224*s)
        sail(a,LINEN,3.576,23.287,2.86,1.972,s*1.403,5.19,
             top=s*.883,z1=2.311,thick=1.019,fall=-.152*s)
        strip(a,PURL,(2.934*s,22.944,2.83),(4.661*s,5.273,5.193),.338,.38)
    sail(a,LINEN,5.741,24.37,11.253,9.268,0,3.773,top=0,z1=2.213,thick=1.211)
    for s,_ in SIDES:
        sail(a,PURL,4.61,24.314,1.368,.711,2.668*s,5.071,top=s*1.651,z1=2.207,thick=.518,fall=.228*s)
        sail(a,LINEN,4.959,24.263,.963,.821,2.772*s,5.313,top=s*1.799,z1=2.569,thick=.471,fall=.133*s)
        cut(a,LINEN,R(6.771,1.722,3.881,.331,s*5.451,-.519,.306*s),
            R(22.864,1.603,2.634,.314,s*4.12,.249),north='linen')
    # A narrow welt on the open fore-edge. Each layer bends a little
    # more than the one beneath to give a stepped, inset lining.
    sail(a,'silkshade',8.472,24.42,5.29,2.656,-5.492,-3.004,top=-3.881,z1=-2.392,
         thick=.728,fall=-.372)
    sail(a,LINEN,8.736,24.557,5.031,2.727,-5.748,-3.842,top=-3.814,z1=-2.367,
         thick=.753,fall=-.39)
    sail(a,LINEN,9.588,15.356,4.855,4.432,-5.833,-4.27,top=-5.719,z1=-4.211,
         thick=.374,fall=-.356,face='gilt_flight')
    sail(a,LINEN,8.309,24.294,1.572,1.332,-7.351,-1.812,top=-4.71,z1=-2.067,
         thick=.737,fall=-.387)
    strip(a,'superfine',(-3.437,9.493,-4.323),(-7.897,11.221,-4.412),.146,.161)
    strip(a,PURL,(-3.242,8.46,-4.252),(-3.052,23.48,-2.91),.257,.28)
    # Two thin inner panels follow the front of the cloak. The one
    # on the near side folds back beneath the gloved hand.
    sail(a,LINEN,6.243,23.434,2.121,1.186,5.831,-2.161,top=4.076,z1=-2.091,
         thick=.728,fall=.177)
    sail(a,PURL,5.891,23.712,1.478,.781,4.639,-2.444,top=3.941,z1=-2.044,
         thick=.536,fall=.23)
    sail(a,'superfine',6.553,21.169,.363,.241,4.013,-2.711,top=3.681,z1=-2.358,
         thick=.213,fall=.274)
    sail(a,LINEN,8.054,21.173,1.688,1.063,-8.561,-2.091,top=-5.224,z1=-2.103,
         thick=1.435,fall=-.382)
    sail(a,PURL,6.981,18.559,1.339,.947,-7.386,-1.638,top=-5.312,z1=-2.311,
         thick=1.217,fall=-.392)
    for s in (-1,1):
        x=-5.498+s*1.176
        strip(a,PURL,(x,15.218,-3.874),(x*.801,23.197,-3.081),.145,.178)


def gloss(a,dye,path,widths,depths=None):
    """Taper a flowing stroke in three dimensions. The outside edges
    overlap a little so the turn stays closed from the reverse angle."""
    for j,(q,r) in enumerate(zip(path,path[1:])):
        w,v=widths[j:j+2]
        z,t=(depths[j:j+2] if depths else (w*1.09,v*1.09))
        ends={}
        if dye in ('outer_locks','loose_locks','braid_shine'):
            ends=dict.fromkeys(('north','south','east','west','up','down'),'tail_'+dye)
        strip(a,dye,q,r,w,z,end=(v,t),lap=min(.524,.43*min(w,v)),**ends)


def cascade(p):
    """A separate arc for each hank. The longer strand on the outside
    of the sweep is slender, the wide one falls behind the nape."""
    h=p.head
    for name,x,end in (('cascade',.26,9.874),('sweep_east',3.253,9.538),
                       ('sweep_west',-2.61,10.764)):
        flow=h.joint(name,x,29.733,2.847)
        for j in range(3):
            x0=x+(j-1)*1.263
            extra=.273*j-.318
            x1=x0*1.157+.929+extra
            x2=x0*1.439+1.482+.128*j+.392*(1 if x>2 else -1 if x<0 else 0)
            drop=end+2.173*(j%2)-.42*(j==2)
            z=5.352+.412*j
            tone=(1,3,0)[j]
            lock(flow,tone,(x0,30.512,2.337,2.116,2.23),
                 (x0+.102,27.511,2.718,2.154,2.587),
                 (x0+.331,24.923,3.697,2.079,2.627),
                 (x1,20.156,4.327,1.984,2.083),
                 (x2,15.188+extra,z-.412,1.496,1.819),
                 (x2+.377*(1-j),drop+1.147,z,1.124,1.26),
                 (x2+.867*(1-j)+.249,drop,z+.266,.431,.661))
            if j!=2:
                lock(flow,2 if j==1 else 3,
                     (x0+.517,29.679,3.019,.621,1.328),
                     (x0+.819,24.827,4.749,.727,1.315),
                     (x1+.543,20.321,5.026,.714,1.163),
                     (x2+.415,15.281,z+.307,.502,.949),
                     (x2+.217,drop+.846,z+.431,.293,.39))
        p.motion.append((name,(4.411,2.919,3.198),x*.097))


def camellia(p):
    """A center cup and six curved outer petals. Both tassels
    are suspended from the underside, not in the wearer's hair."""
    h=p.head
    for x,y,z,r in ((4.333,31.474,-3.333,1.102),(5.127,30.417,-2.77,.688)):
        for j in range(6):
            u,v=sin(j*pi/3+.21),cos(j*pi/3+.21)
            mid=(x+u*.956*r,y+v*.956*r,z-.233)
            strip(h,KNOT,(x+u*.168*r,y+v*.168*r,z),mid,
                  .616*r,.716*r,end=(1.128*r,1.066*r))
            strip(h,C,mid,(x+u*1.594*r,y+v*1.594*r,z-.173),
                  1.173*r,1.052*r,end=(.841*r,.64*r),lap=.139)
            strip(h,'hearth',(x+u*.261*r,y+v*.261*r,z-.683*r),
                  (x+u*.927*r,y+v*.927*r,z-.731*r),.259*r,.161*r,
                  end=(.139*r,.126*r))
        bevel(h,'wheat',x,y,z-.388*r,1.071*r,1.082*r,.806*r,rz=28)
        for dx,dy in ((.017,.31),(.271,-.157),(-.276,-.136)):
            bevel(h,M,x+dx*r,y+dy*r,z-.781*r,.312*r,.364*r,.312*r)
    for tag,x,n in (('petals',6.376,4.196),('petals_inner',5.323,4.175)):
        tassel=h.joint(tag,x,30.506,-2.801)
        stem=30.51-n
        strip(tassel,KNOT,(x,30.542,-2.701),(x,28.476,-2.962),.193,.223)
        bevel(tassel,M,x,29.088,-2.912,.582,.658,.613)
        bevel(tassel,'wheat',x,28.197,-2.989,.621,.458,.646,rz=8)
        cut(tassel,C,R(stem,.551,.573,.119,x-.073,-3.09),
            R(28.177,.353,.444,.074,x,-2.993))
        strip(tassel,KNOT,(x+.068,28.116,-3.183),(x+.083,stem,-3.334),.137,.108)
        p.motion.append((tag,(5,3,9),4.4 if tag=='petals' else 3.816))


def hemline(p,i=7):
    """The dancer and reader both have long trains. Bending at the
    knees should part the hanging silk and gather the outer edge.
    Resolve against the final authored step, including the heel
    landing, once for the shared template. Never move a fighter."""
    from copy import deepcopy
    from types import SimpleNamespace
    from rig_art import Clip
    from sect_footing import contours
    from sect_stride import follow
    # Use one pivot at the belt even on the outer panels that live
    # on the cape bone. The cape rotates around the shoulders at rest.
    def limit(name):
        from math import hypot, atan2
        aft=name!='lap_panel'
        dy,dz=(5.88,2.27) if name=='cape' else (0,0)
        edge=set()
        for _,y,z in contours(p.rig.joints[name]):
            drop=-y-dy
            if drop<11:continue
            reach=z+dz
            edge.add((hypot(drop,reach),atan2(-reach if aft else reach,drop)))
        return tuple(sorted(edge,reverse=True))
    rims={name:limit(name) for name in ('hem','lap_panel','lap_gusset','cape')}
    for tag,clip in p.rig.clips.items():
        name=tag.rsplit('.',1)[1]
        if name in ('doze','vigil','sleep','stalk'):continue
        keys=('root','leg_right','leg_left','shin_left','shin_right')
        step=Clip(clip.rig,clip.seconds,clip.data['loop'])
        step.tracks.update({k:deepcopy(clip.tracks[k]) for k in keys if k in clip.tracks})
        follow(SimpleNamespace(rig=SimpleNamespace(clips={name:step})),i)
        gather(clip,step,rims)


def gather(a,step,rims):
    from math import acos, degrees, atan2
    from folk_motion import matrix,product
    from sect_anatomy import HINGE,HIGH,transpose
    from sect_court_pose import sample
    from sect_footing import add,minus,mul,relative,turn,replace,arc
    from sect_court_silk import thin
    times={j*a.seconds/16 for j in range(17)}
    for src,parts in ((a,('body','hem','cape')),(step,('root','leg_right','leg_left'))):
        for part in parts:
            for channel in src.tracks.get(part,{}).values():
                times.update(float(t) for t in channel)
    # Fast changes in facing need some extra marks between main poses.
    marks=sorted(times)
    for t,u in zip(marks,marks[1:]):
        v,w=sample(a,'body',t),sample(a,'body',u)
        split=min(7,1+int(max(abs(x-y) for x,y in zip(v,w))/11))
        times.update(t+(u-t)*j/split for j in range(1,split))
    # A cut can turn the shoulders almost ninety degrees in one
    # interval. Match the renderer's quaternion arc through that turn.
    keys=a.tracks.get('body',{}).get('rotation',{})
    poses=[(float(t),rot) for t,rot in keys.items()]
    arcs=[(t,u,arc(p,q)) for (t,p),(u,q) in zip(poses,poses[1:])]
    frames={}
    for t in sorted(times):
        body=sample(a,'body',t)
        b=matrix(body)
        for x,y,path in arcs:
            if x<=t<=y:
                b=path((t-x)/(y-x))
                break
        waist=add((0,HINGE,0),mul(b,(0,17.52-HINGE,0)))
        height=waist[1]+sample(step,'root',t,'position')[1]-.158
        pleat=sample(a,'hem',t)
        sweep=body[1]*.88+pleat[1]*.51
        # A front fold carried forward by the thigh leaves its outer
        # corners free to trail behind. Measure in the wearer's frame.
        hip=transpose(turn(0,sweep))
        knee=0
        for sign,side in SIDES:
            leg=matrix(sample(step,'leg_'+side,t))
            start=(sign*HIP,HIGH,0)
            for depth,y in ((2.116,-5.679),(2.27,-8.54),(2.16,-11.329)):
                spot=add(start,mul(leg,(0,y,-depth)))
                x,h,z=mul(hip,minus(spot,waist))
                if z>=-2.32 or h>=-.2 or abs(x)>6.568:continue
                knee=max(knee,degrees(atan2(-z-2.16,-h))-6.071)
        angles={}
        for key,edge in rims.items():
            # For each cross section solve the first opening beyond
            # the low point. Roll is removed from the free edge.
            value=0
            for r,offset in edge:
                if height>=r:break
                value=max(value,degrees(offset+acos(max(-1,height/r))))
            drift=abs(pleat[0])*.246
            if key=='lap_panel':value=max(value,min(33,knee))
            angles[key]=max(drift,.8+value)
        frames[t]=b,sweep,angles
    tracks={k:{} for k in rims}
    offsets={}
    for t,(b,sweep,angle) in frames.items():
        # Lift slightly ahead of the foot and let the edge settle
        # a fraction later so adjacent short cuts flow into one another.
        target=angle.copy()
        for q,(_,_,other) in frames.items():
            d=abs(t-q)
            if a.data['loop']:d=min(d,abs(a.seconds-d))
            if d>.198:continue
            for k in rims:target[k]=max(target[k],other[k]*(1-(d/.198)**2))
        u=min(1,t/a.seconds)
        rear=turn(-target['hem'],sweep)
        mantle=turn(-target['cape'],sweep)
        tracks['hem'][u]=relative(b,rear)
        tracks['cape'][u]=relative(b,mantle)
        tracks['lap_panel'][u]=relative(rear,turn(target['lap_panel'],sweep))
        tracks['lap_gusset'][u]=relative(rear,turn(-target['lap_gusset'],sweep))
        anchor=(0,5.88,2.27)
        offsets[u]=minus(mul(product(transpose(b),mantle),anchor),anchor)
    for key,path in tracks.items():replace(a,key,thin(path,.083))
    replace(a,'cape',thin(offsets,.014),True)


def kimono(p,s,side):
    """A red facing turns back over the pleated under-sleeve. The
    outer half widens just below the elbow and narrows into a point."""
    from sect_youth_cloth import sail
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,LINEN,R(18.096,3.004,3.317,.691,x),
          R(19.422,2.766,2.811,.626,x+.09*s),
          R(20.583,2.144,2.354,.556,x),
          R(23.441,1.978,2.648,.519,x-.354*s),
          R(24.177,1.376,1.854,.321,x-.756*s),north='linen')
    bevel(a,C,x,21.471,-.083,2.436,.683,2.766,.205,rz=-s*6)
    bevel(a,KNOT,x,21.568,-.076,2.521,.281,2.804,.211,rz=-s*6)
    bevel(a,PURL,x,19.622,-.043,2.813,.39,2.998,rz=s*8)
    a=p.fore[s]
    bands(a,LINEN,R(14.68,2.688,2.824,.647,x,-.159),
          R(15.359,3.107,3.119,.733,x,-.126),
          R(17.928,3.382,3.477,.662,x,-.066),
          R(18.919,2.898,2.977,.614,x),north='linen')
    bevel(a,KNOT,x,15.077,-.139,3.239,.398,3.249,rz=s*4)
    bevel(a,LINEN,x,14.786,-.146,3.187,.344,3.168,rz=s*4)
    a=a.joint('silk_'+side,x,16.892,-.242)
    bands(a,LINEN,R(8.49,2.646,1.743,.369,x-s*1.764,-1.091,.34*s),
          R(10.639,4.879,2.249,.487,x-s*1.216,-1.136,.38*s),
          R(13.758,5.627,2.549,.519,x-s*.375,-.754,.266*s),
          R(16.712,5.061,2.817,.576,x-.054*s,-.334,.068*s),
          R(17.748,3.881,2.476,.531,x,-.216,-.079*s),north='linen')
    # Three overlapping turns at the elbow and two slender returns
    # on the reverse. Vary each lower edge against the straight border.
    for j in range(3):
        q=x+s*(1.348-j*1.571)
        u=x+s*(1.474-j*.839)
        y=11.741-j*1.34
        z=-1.779-j*.196
        sail(a,LINEN,y,16.949,1.033+j*.344,1.73,q,z,top=u,z1=-1.77,
             thick=.658,fall=.464*s)
        strip(a,PURL,(q+s*.354,y+.063,z-.319),(u+s*.81,16.886,-2.073),.158,.193)
    strip(a,LINEN,(x+s*2.262,14.428,-.739),(x-.519*s,9.273,-.936),
          1.481,2.347,end=(1.392,2.168))
    sail(a,C,8.478,17.14,.429,.384,x-s*2.651,-2.327,
         top=x-s*1.738,z1=-1.962,thick=.378,fall=.321*s)
    sail(a,LINEN,8.116,17.178,.822,.572,x-s*3.234,-2.296,
         top=x-s*2.261,z1=-1.949,thick=.453,fall=.358*s)
    strip(a,PURL,(x-s*3.417,8.291,-2.412),(x-s*2.454,16.591,-2.198),
          .171,.219)
    strip(a,PURL,(x+s*.633,10.223,.313),(x+s*2.711,14.381,.687),.816,1.286)
    strip(a,LINEN,(x-.984*s,8.783,.081),(x+.161*s,16.838,.803),1.277,.974)
    strip(a,PURL,(x-s*2.276,8.412,.081),(x-s*1.12,16.239,.614),.71,.81)


def skirts(p):
    """Alternating deep red, cream and shadowed pleats. The wide
    outer leaf turns up at the binding. Use a short geometric key
    pattern on the centre leaf and a real textile edge on the back."""
    from sect_youth_cloth import sail
    a=p.skirt
    for s,_ in SIDES:
        sail(p.cape,LINEN,.974,17.451,3.718,1.464,s*7.052,2.508,
             top=s*1.878,z1=1.717,thick=1.712,fall=-s*.118)
        sail(p.cape,PURL,1.213,17.229,.956,.673,s*7.87,3.631,
             top=s*2.162,z1=2.221,thick=.538,fall=-s*.261)
        sail(p.cape,LINEN,1.381,17.328,2.082,1.209,s*6.716,3.727,
             top=s*1.737,z1=2.111,thick=.533,fall=-s*.081)
        sail(a,LINEN,1.389,17.521,3.477,1.573,s*6.238,-2.092,
             top=s*2.217,z1=-1.789,fall=.124*s)
        sail(a,LINEN,1.683,17.353,2.207,1.272,s*4.621,-3.212,
             top=s*2.17,z1=-2.041,fall=.153*s)
        sail(a,C,2.01,17.562,1.415,.659,s*4.829,-3.532,top=s*2.099,z1=-2.469)
        sail(a,'hearth',1.197,17.42,.552,.471,s*3.832,-3.748,top=s*1.786,z1=-2.471)
        # The back had a single flat plane from the waist to the ground.
        sail(a,'hearth',1.114,17.324,.984,.531,s*3.489,3.997,
             top=s*1.652,z1=2.142,thick=.389,fall=.084*s)
        sail(a,C,1.377,17.318,1.848,.718,s*2.451,4.134,
             top=s*.977,z1=2.108,thick=.438,fall=-.136*s)
        sail(a,LINEN,1.871,17.158,1.842,.981,s*5.13,3.884,
             top=s*2.191,z1=2.056,thick=.624,fall=.119*s)
        strip(a,PURL,(s*4.243,2.142,4.284),(s*6.187,2.36,4.238),.23,.154)
    sail(a,KNOT,1.029,17.312,3.087,1.575,.088,4.041,top=0,z1=1.844,thick=.474)
    sail(a,LINEN,1.263,17.314,3.519,2.077,-1.141,-4.11,top=-.219,z1=-2.708,thick=.551)
    sail(a,LINEN,1.739,17.26,2.71,1.612,-2.271,-4.422,top=-1.133,z1=-2.731)
    sail(a,C,1.098,17.518,2.223,1.291,2.159,-4.233,top=.66,z1=-2.526)
    sail(a,KNOT,1.154,17.412,.539,.337,.721,-4.361,top=.273,z1=-2.623)
    sail(a,LINEN,2.112,17.537,5.193,1.756,5.394,-4.119,top=1.137,z1=-2.721,
         thick=.542,fall=.172)
    sail(a,LINEN,3.228,8.911,4.572,3.329,5.429,-4.561,top=3.873,z1=-3.973,
         thick=.317,face='gilt_flight',fall=.115)
    strip(a,'superfine',(2.936,2.369,-4.518),(7.864,3.241,-4.444),.151,.153)
    strip(a,PURL,(2.703,2.418,-4.44),(1.752,11.479,-3.662),.171,.184)
    for j in range(3):
        x=-2.097+j*.8
        strip(a,'superfine',(x,2.133,-4.667),(x+.001,2.563,-4.667),.137,.116)
        strip(a,'superfine',(x,2.532,-4.661),(x+.432,2.532,-4.661),.147,.167)
        strip(a,'superfine',(x+.443,2.108,-4.668),(x+.438,2.557,-4.672),.131,.117)
        strip(a,'superfine',(x+.448,2.102,-4.663),(x+.812,2.106,-4.656),.152,.131)


def bow(a,x,y,z,s,r,ends):
    """Two loops caught under a small overhand knot."""
    for q in (-1,1):
        u=x+q*r*.928
        strip(a,C,(x,y,z),(u,y+r*.358,z-.049),.571*r,.544*r,
              end=(r*.808,r*.714))
        strip(a,KNOT,(x,y-.061,z),(u,y-r*.092,z-.034),.322*r,.466*r,
              end=(.411*r,.491*r))
        if ends:
            gloss(a,C,[(x+.371*q,y-.103,z),(x+.79*q,y-1.047,z-.107),
                  (x+1.642*q,y-2.547-.249*q*s,z+.058)],(.364,.521,.59),
                  (.247,.303,.367))
    bevel(a,KNOT,x,y-.078,z-.221,.787*r,.927*r,.769*r,rz=7*s)
    strip(a,C,(x-.23*r,y-.39*r,z-.507*r),(x+.097*r,y+.313*r,z-.544*r),r*.514,r*.286)


def plait(p,s):
    h=p.head
    name='braid_'+('east' if s>0 else 'west')
    x=s*4.783
    a=h.joint(name,x,27.286,-.064)
    # Two crossed lengths wind round the darker core. The moves of
    # the two lengths are mirrored on the back, visible over a shoulder.
    count=7 if s>0 else 8
    def point(t):
        u=t/count
        return (s*(4.646+(2.617 if s>0 else 4.238)*u+
                   (1.318 if s>0 else .671)*sin(pi*u*.856)),
                27.486-t*(1.961 if s>0 else 1.682),
                .053+(1.973 if s>0 else 1.517)*u-.526*sin(pi*u))
    for j in range(count):
        x,y,z=point(j)
        u,v,w=point(j+1)
        r=1-.341*j/count
        d=(-1)**j*s
        mx=(x+u)*.5
        mz=(z+w)*.5
        lock(a,0,(x,y+.117, z,2.11*r,2.217*r),
             (mx,y-.847,mz,2.462*r,2.323*r),
             (u,v-.121,w,2.002*r,2.123*r))
        for k in (-1,1):
            tint=1 if k==1 or j%3 else 2
            dx=k*d*r
            dz=k*r
            lock(a,tint,(x-.696*dx,y+.389,z+.309*dz,1.439*r,1.871*r),
                 (mx-.696*dx,y-.327,mz+1.049*dz,1.679*r,1.842*r),
                 (mx+.054*dx,y-.981,mz+1.312*dz,1.459*r,1.732*r),
                 (u+.643*dx,v+.147,w+.942*dz,1.153*r,1.477*r),
                 (u+.856*dx,v-.522,w+.312*dz,.931*r,1.079*r))
            lock(a,3 if k*d>0 else 1,
                 (x+dx*.826,y+.238,z+.237*dz,1.239*r,1.61*r),
                 (mx+dx*1.07,y-.448,mz+.391*dz,1.386*r,1.603*r),
                 (u+dx*.816,v+.202,w+.146*dz,.881*r,1.216*r))
        if j in (2,4):
            bevel(a,M,mx+.326*d,y-.963,mz-2.12*r,.311,.353,.254,rz=38)
    for t in (1.019,count-.236):
        x,y,z=point(t)
        r=1-.239*t/count
        bevel(a,KNOT,x,y,z,2.974*r,.451*r,3.133*r,rz=s*5)
        bow(a,x,y,z-1.579*r,s,1.142*r,t>2)
    # Cloth points and a fan of three free hair ends below the knot.
    x,y,z=point(count-.118)
    for j in (-1,0,1):
        end=y-4.906-(.579 if not j else .324*j)
        x0=x+j*.433
        lock(a,2 if j==1 else 1,(x0,y+.138,z+.362*j,1.113,1.636),
             (x+.728*j,y-1.939,z+.536*j,1.199,1.551),
             (x+1.109*j,end+.394,z+.426*j,.949,1.013),
             (x+1.063*j,end,z+.409*j,.674,.686))
    p.motion.append((name,(4.312,3.74*s,3.233*s),.331*s))


def folded_linen(p,s):
    a=p.arms[s]
    x=s*SHOULDER
    bands(a,LINEN,R(18.117,2.969,3.18,.674,x,.061),
          R(19.588,3.131,3.294,.712,x+.083*s,-.04),
          R(21.627,2.687,2.749,.609,x+.056*s,.042),
          R(23.561,2.357,2.829,.596,x-.273*s,-.022),
          R(24.128,1.729,2.042,.481,x-.718*s,.01,-s*.112),north='linen')
    bevel(a,PURL,x,18.361,.031,3.27,.616,3.471,rz=s*5)
    bevel(a,LINEN,x,18.779,-.037,3.437,.783,3.586,rz=s*5,north='linen')
    bevel(a,LINEN,x+.026*s,19.321,.011,3.409,.549,3.454,rz=-s*2)
    strip(a,PURL,(x+s*1.189,19.184,-.99),(x+s*.468,21.887,-1.31),.279,.336)
    strip(a,LINEN,(x+s*1.017,19.317,-1.123),(x+s*.428,21.371,-1.344),.376,.414,
          end=(.263,.19))

def bowl_hand(p):
    """Three visible fingers cradle the bowl against the palm. The
    fourth remains tucked into the glove. Close on the haft again
    when a different job takes the bowl away."""
    a=p.rig.joints['hand_left']
    b=a.joint('cup_fingers',-3.821,13.196,.167)
    for index in range(3):
        t=index-1
        start=(-3.882+.131*t,13.183-.049*t,.043-.377*t)
        middle=(-3.348+.238*t,12.584-.147*t,.618-.307*t)
        tip=(-2.817+.229*t,12.159-.168*t,1.117-.276*t)
        strip(b,'glove',start,middle,.448,.521,end=(.437,.457),lap=.15)
        strip(b,'glove',middle,tip,.427,.486,end=(.347,.419),lap=.137)
        bevel(b,'skin',*tip,.349,.377,.417,rz=17)


def gathering(p):
    """Turn the reverse pleats over the hips. The seam at the back
    needs to clear the raised leg as well as the front bib."""
    from sect_youth_cloth import sail
    for s,_ in SIDES:
        a=p.skirt
        sail(a,C,4.782,17.478,3.773,2.641,2.917*s,3.576,
             top=1.442*s,z1=2.141,thick=.679,fall=.117*s)
        sail(a,'hearth',5.417,17.213,1.074,.742,4.589*s,3.436,
             top=2.168*s,z1=2.151,thick=.589,fall=.183*s)
        sail(a,KNOT,5.121,17.52,.513,.348,1.49*s,3.969,
             top=.761*s,z1=2.327,thick=.193,fall=.102*s)
        sail(a,'hearth',5.206,17.519,.467,.359,5.403*s,-2.626,
             top=2.53*s,z1=-1.671,thick=.172)
        strip(p.trim,'glove',(s*2.413,23.896,1.483),
              (s*1.527,18.473,2.209),.491,.437)
        strip(p.trim,'solewrap',(s*2.451,24.614,.448),
              (s*2.337,23.713,1.786),.471,.441)
        strip(p.trim,'solewrap',(s*2.541,24.632,.491),
              (s*1.937,24.132,-1.789),.498,.437)
        strip(p.trim,'glove',(s*1.94,24.143,-1.755),
              (s*1.379,22.757,-2.219),.469,.327)
        bevel(p.trim,'welt',s*1.491,23.172,-2.567,.671,.338,.241)
        bevel(p.trim,M,s*1.512,23.093,-2.734,.196,.196,.107)
    sail(p.skirt,C,4.998,17.731,3.132,1.721,0,3.714,
         top=0,z1=2.141,thick=.591)
    # A crossed tie for the back of the apron.
    for s,_ in SIDES:
        strip(p.trim,'glove',(2.76*s,17.664,.93),(.103,17.781,2.569),.512,.491)
        gloss(p.trim,'solewrap',[(0,17.871,2.369),(s*.521,17.162,2.782),
              (s*1.336,14.809-.293*s,2.917)],(.412,.472,.557),(.313,.283,.311))
    bevel(p.trim,'glove',0,17.619,2.337,1.116,.929,.957,rz=16)



def red_coat(p):
    """The courier's open-front jacket. Cross the dark under-vest at
    the chest and turn the folded gold binding around the collar."""
    a=p.body
    bands(a,'skin',R(17.482,5.367,3.748,.841,0,.078),
          R(18.967,4.694,3.241,.841,0,.057),
          R(20.173,5.039,3.576,.911,0,-.062),
          R(22.141,5.678,3.737,.829,0,-.062),north='cheek')
    bands(a,'glove',R(20.116,5.227,3.931,.791,0,-.091),
          R(21.48,5.786,4.094,.873,0,-.142),
          R(22.674,6.209,4.208,.871,0,-.119),
          R(23.705,6.523,3.769,.862),
          R(24.442,4.568,3.172,.741))
    cut(a,'skin',R(22.931,.328,.476,.092,0,-2.344),
        R(24.864,3.178,.479,.087,0,-1.463),north='cheek')
    bands(a,LINEN,R(19.842,5.107,3.961,.741,0,-.053),
          R(20.337,5.347,4.098,.869,0,-.142),
          R(20.731,5.414,4.116,.786,0,-.162))
    bevel(a,PURL,0,20.62,-.146,5.432,.191,4.224,rz=-2)
    for s,_ in SIDES:
        ink=DARK if s>0 else 'solewrap'
        strip(a,ink,(1.831*s,21.312,-2.314),(-1.941*s,24.377,-1.914),
              .717,.42,end=(.428,.49))
        strip(a,C,(1.269*s,24.341,-1.191),(1.623*s,24.317,1.227),1.263,1.136)
        # The lower fold turns into the open sleeve, without a
        # straight rectangular plaque on the shoulder.
        bands(a,C,R(20.691,1.587,1.032,.218,s*2.412,-1.671,-s*.122),
              R(22.021,1.677,.943,.206,s*2.339,-1.961,-s*.087),
              R(23.834,1.873,1.183,.244,s*2.316,-1.729,-s*.156),
              R(24.452,1.313,1.344,.24,s*2.034,-1.191,-s*.214),north='stole')
        bands(a,C,R(20.593,1.425,3.167,.314,s*2.72,.269,-s*.096),
              R(22.039,1.38,3.53,.277,s*2.897,.138),
              R(23.921,1.608,3.87,.401,s*2.884,.08),
              R(24.411,1.567,2.942,.352,s*2.441,.072,-s*.163))
        edge=[(s*1.653,20.554,-2.252),(s*1.475,22.016,-2.439),
              (s*1.312,23.877,-2.312),(s*1.391,24.521,-1.597)]
        gloss(a,M,edge,(.196,.287,.28,.197),(.263,.252,.366,.423))
        strip(a,M,(s*1.682,20.833,-2.201),(s*3.131,20.7,-1.916),.204,.167)
        strip(a,M,(s*3.104,20.721,-1.771),(s*3.139,20.653,1.613),.191,.247)
        strip(a,'hearth',(s*2.469,21.254,2.09),(s*3.104,23.753,1.711),
              .626,.458,end=(.887,.411))
    a=p.trim
    cut(a,C,R(20.59,5.999,1.05,.227,0,1.598),
        R(24.171,6.192,1.669,.329,0,1.421))
    bevel(a,M,.033,20.777,1.971,6.243,.231,.531)
    for s,_ in SIDES:
        strip(a,KNOT,(s*2.766,20.89,1.986),(s*2.161,23.791,2.311),.293,.299)
    bevel(a,'glove',0,16.433,.116,6.514,1.874,4.448)
    bevel(a,KNOT,0,16.804,.191,6.227,.408,4.641,rz=4)


def runner_cuff(p,s):
    x=SHOULDER*s
    a=p.arms[s]
    bands(a,C,R(19.81,3.517,3.507,.819,x,-.011),
          R(21.11,3.279,3.417,.701,x,-.018),
          R(22.314,2.953,3.25,.673,x-.114*s),
          R(23.573,2.878,3.041,.596,x-.381*s),
          R(24.17,1.911,2.361,.447,x-.648*s),north='stole')
    cut(a,C,R(20.607,2.791,.843,.179,x,-1.658,-s*.069),
        R(23.767,2.38,.761,.138,x-.361*s,-1.41,-s*.17),
        north='copper_flight' if s>0 else 'stole')
    for j in range(2):
        size=3.847-j*.213
        bevel(a,M,x,19.871+.643*j,-.104,size,.217,size-.03,rz=4*s)
    bevel(a,KNOT,x,20.134,-.063,3.743,.452,3.781,rz=4*s)
    bevel(a,DARK,x,19.712,-.082,3.027,.328,3.241,rz=4*s)
    a=p.fore[s]
    cut(a,'glove',R(14.202,1.829,1.916,.441,x,-.198),R(16.878,2.083,2.193,.499,x,-.079))
    for k in range(3):
        size=2.146+k*.104
        bevel(a,'clog',x,14.67+k*.971,-.123,size,.491,size+.097,rz=s*(3-k*5))
        if k!=1:
            bevel(a,'solewrap',x,14.551+k*.971,-.146,size+.029,.153,size+.133,rz=s*(3-k*5))
    bevel(a,M,x+s*.917,15.762,-.56,.274,.337,.226,rz=s*11)


def waster_trail(p):
    from sect_youth_cloth import sail
    a=p.skirt
    sail(a,LINEN,7.089,17.532,5.347,2.956,-3.678,-2.672,top=-1.587,z1=-2.394,fall=.217)
    sail(a,PURL,7.633,17.522,1.523,.596,-5.919,-2.799,top=-2.821,z1=-2.191,fall=.243)
    sail(a,LINEN,8.131,14.778,4.573,3.542,-4.139,-3.132,top=-2.941,z1=-2.871,
         fall=.219,face='gilt_flight')
    sail(a,LINEN,7.406,17.523,1.697,.916,6.343,-1.404,top=1.898,z1=-1.723,fall=.14)
    strip(a,'superfine',(-6.056,7.337,-3.096),(-1.624,8.219,-3.084),.16,.153)
    strip(a,'welt',(-1.841,8.078,-3.019),(-.481,17.365,-2.724),.132,.177)
    for s,_ in SIDES:
        bevel(a,C,s*2.833,16.809,.177,1.466,.648,3.693,rz=-13*s)
    for k in range(2):
        a=p.skirt.joint('belt_tail_'+str(k),3.172,16.566,.314)
        gloss(a,C,[(3.173,16.583,.349),(4.177,13.026,.027),
              (6.23+.414*k,10.487,.565*k),(8.383+.753*k,7.37+1.094*k,.537),
              (9.883+.319*k,4.396+1.37*k,.663)],(.79,.92,1.013,.91,.611),(.391,.363,.344,.276,.233))
        p.motion.append((a.name,(8,9,6),.161+k*.209))
