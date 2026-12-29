"""The archivist's traveling desk and the sweeper's patched uniform."""
from math import radians, sin, cos, pi
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, F, Y
from sect_anatomy import SHOULDER, HIP, PALM, set_pose, stand, yarn
from sect_court_stitch import (LINEN, RIM, DARK, SHADE, boots, trousers, bare_arm, fist,
                               drop, lozenge, doublet)
from sect_court_heads import lock, silk_stream
from sect_court_pose import carry, local, matrix, place
from folk_art import HAND


def papyrus(p):
    from sect_tailor import PHOENIX
    def cinnabar(x,y):
        tone=PHOENIX[y][x]
        return (C,int(tone)) if tone!=' ' else (LINEN,3)
    p.rig.texture('cinnabar',19,24,cinnabar)
    def corner(x,y):
        if x<2 or y>21:return M,4 if x+y==1 else 2
        if y>18 and x<7:return M,3
        if y>14 and (x*29+y*31)%49<13:return M,3
        if abs(4-((x-10)**2+(y-16)**2)**.5)<1 and x<14:return M,3
        if abs(2.5-((x-14)**2+(y-18)**2)**.5)<.92 and x>12:return M,3
        return LINEN,3 if x<13 and x!=6 else 2
    p.rig.texture('corner',18,24,corner)


def scholar(p):
    h=p.head
    a=p.hair
    for x,y,z,w,length,d,angle in (
            (1.878,32.313,-2.188,1.257,3.837,2.36,44),(.886,32.071,-2.711,1.129,3.182,1.981,21),
            (-.995,32.234,-2.72,1.292,3.121,2.061,-21),(-1.874,32.147,-2.284,1.317,3.537,2.118,-47),
            (2.758,31.121,-3.334,1.122,3.745,1.792,43),(3.169,30.196,-3.174,1.01,3.371,1.49,53),
            (4.143,29.824,-2.357,.825,2.481,1.173,69),(3.728,30.023,-1.767,1.621,3.434,2.137,63),
            (4.736,29.4,-.916,.926,2.184,1.254,51),(-3.476,30.539,-2.018,1.261,3.628,1.947,-53),
            (-4.592,29.741,-1.666,.844,1.946,1.39,-51),(-3.054,29.953,-2.88,1.066,3.027,1.472,-19),
            (-3.184,28.479,-3.089,.674,2.99,.925,-7),(3.249,28.538,-3.129,.823,2.676,1.092,16),
            (3.134,26.312,-2.991,.604,3.189,.766,2),(-3.264,26.994,-2.81,.564,2.535,.886,-3)):
        lock(a,x,y,z,w,length,d,angle)
    b=h.joint('fall',0,29.494,2.843)
    bands(b,'locks',R(19.279,2.963,1.556,.421,1.214,4.926),
          R(24.225,4.526,2.431,.514,1.064,3.527),R(29.992,5.079,3.611,.736,0,2.291))
    p.motion.append(('fall',(4.66,5.276,4.932),.173))
    # He never quite puts the official cap on straight. The right
    # ear of the hat has a tassel and a trailing strip of leather.
    hinge=(0,35.692,.209)
    for mat,y,w,t,d in ((DARK,31.636,7.028,.817,6.813),(M,31.947,7.178,.528,6.913),
                         (SHADE,33.691,7.046,3.481,6.66),(C,35.38,6.951,.583,6.684)):
        bevel(h,mat,.13,y,.058,w,t,d,corner=.109,rz=-12,pivot=hinge)
    h.box(C,-.14,33.768,-3.391,4.274,3.203,.482,rz=-12,pivot=hinge,north='bird')
    h.box(RIM,.16,31.91,-3.408,6.357,.297,.366,rz=-12,pivot=hinge,north='braid')
    strip(h,SHADE,(3.348,32.549,.05),(6.493,33.427,-.424),.549,1.12)
    strip(h,C,(3.238,32.685,.02),(6.451,33.548,-.48),.151,1.246)
    drop(p,h,'drop_1',6.43,33.31,-.479,5.311,C)
    h.box('leather',7.397,30.762,-.57,.392,1.538,.35,rz=19)
    h.box(M,7.064,31.61,-.52,.348,.477,.364,rz=21)


def scrolls(p):
    a=p.grip[1].joint('kit_brush',HAND,Y,-.24)
    x=HAND+1.691
    y=Y
    z=1.033
    bevel(a,DARK,x,y+.544,z,3.574,7.74,3.598)
    bevel(a,'leather',x,y+3.957,z,3.963,.897,3.941)
    bevel(a,M,x,y+3.983,z,4.013,.342,3.979)
    bevel(a,'leather',x,y-3.198,z,3.838,.756,3.819)
    bevel(a,M,x,y-3.197,z,3.914,.337,3.921)
    a.box('leather',x,y+1.167,z-1.883,2.66,3.891,.526,north='duskbird')
    for s,_ in SIDES:
        q=x+s*.871
        top=y+6.664+s*.061
        cut(a,LINEN,R(y+3.481,1.505,1.677,.45,q,z),
            R(top,1.667,1.798,.47,q+s*.137,z))
        bevel(a,'leather',q+s*.137,top,z,1.701,.364,1.86)
        bevel(a,'brogue',q+s*.137,top+.246,z,.981,.423,1.126)
        a.box('pale',q-.226,top-1.173,z-.866,.347,1.957,.216)
        a.box(M,q,y+3.921,z-2.047,.427,.798,.247)
        a.box(M,q,y-3.217,z-1.966,.412,.777,.229)
    # A calligraphy brush held diagonally across the fingers.
    a=p.grip[-1].joint('kit_pen',-HAND,Y,-.24)
    x=-HAND
    z=-.281
    bevel(a,'leather',x,y+.16,z,.417,7.671,.438)
    bevel(a,'brogue',x,y+3.197,z,.453,1.636,.459)
    bevel(a,M,x,y+2.464,z,.484,.164,.504)
    bevel(a,'brogue',x,y-3.336,z,.763,1.318,.782)
    bevel(a,M,x,y-3.844,z,.813,.197,.841)
    bands(a,['ink',LINEN,LINEN],R(y-6.137,.126,.128,.019,x-.15,z),
          R(y-5.291,.916,.819,.174,x-.071,z),R(y-4.734,1.011,1.046,.214,x,z),
          R(y-3.868,.631,.617,.124,x,z))


def scholar_cloth(p):
    a=p.skirt
    bands(a,SHADE,R(1.81,14.577,8.74,1.246,.074,.633),R(8.108,11.544,6.788,1.187,0,.181),
          R(17.862,6.316,4.814,.676,0,.051),north='sidefold')
    for s,_ in SIDES:
        cut(a,C,R(2.01,4.06,5.036,.834,6.522*s,.218,.101*s),
            R(17.75,1.686,3.417,.411,2.252*s,.117))
        cut(a,LINEN,R(3.371,4.673,1.286,.227,5.57*s,-3.813,-.234*s),
            R(18.672,1.738,1.072,.197,2.321*s,-2.141),north='wraps')
        cut(a,LINEN,R(3.638,4.43,.437,.093,5.572*s,-4.467,-.241*s),
            R(9.828,3.329,.493,.11,4.169*s,-3.748),north='cinnabar')
        strip(a,M,(s*3.332,4.134,-4.663),(s*7.892,3.051,-4.753),.263,.385)
        strip(a,M,(s*3.279,4.009,-4.653),(s*1.717,18.614,-2.671),.271,.391)
        strip(a,C,(s*3.038,3.931,-4.667),(s*1.454,18.008,-2.717),.296,.34)
    cut(a,LINEN,R(3.484,5.313,.811,.197,.406,-4.061,-.21),
        R(18.535,2.991,.698,.146,.109,-2.466),north='corner')
    cut(a,M,R(7.41,3.032,.504,.114,-1.913,-4.378),R(18.799,2.153,.414,.083,-1.392,-2.729))
    cut(a,C,R(7.868,2.596,.371,.068,-1.939,-4.619),
        R(18.381,1.759,.398,.076,-1.478,-2.996),north='sidefold')
    strip(a,M,(-3.093,8.093,-4.878),(-.67,8.052,-4.856),.336,.291)
    # Brocade belt and gilded clasps above the loose white lapel.
    bevel(p.trim,DARK,0,18.722,-.377,6.279,1.217,4.864)
    bevel(p.trim,M,0,19.212,-.377,6.513,.322,4.916)
    lozenge(p.trim,-.224,18.787,-2.826,1.389,C)
    for s,_ in SIDES:
        a.box(M,-1.938+.919*s,8.463,-4.886,.228,.989,.216)
    drop(p,p.trim,'quill',-.712,18.627,-3.491,3.28,C)
    drop(p,p.trim,'seal',1.663,17.948,-3.517,6.493,C)
    lozenge(p.trim,1.701,15.561,-3.576,1.342,'shadowgold')
    silk_stream(p,p.cape,'belt_tie',[(2.737,18.274,2.511),(5.516,13.021,3.82),
        (8.274,9.387,4.194),(10.466,4.612,4.673)],SHADE,1.394,.677,(6,8,5))


def loose_cuff(p,s):
    x=SHOULDER*s
    a=p.arms[s]
    bands(a,SHADE,R(18.47,4.008,4.336,.736,x,.164),R(21.683,3.682,4.412,.646,x,.093),
          R(24.497,3.085,3.922,.662,x,.082))
    bevel(a,M,x,22.853,.074,3.892,.427,4.413)
    a.box(C,x,22.669,-2.128,2.607,2.587,.376,north='crest')
    bare_arm(p,s,.916)
    a=p.fore[s]
    cut(a,LINEN,R(15.52,3.377,3.801,.533,x,.028),R(19.093,3.816,4.146,.573,x,.134))
    bevel(a,M,x,15.862,.003,3.479,.376,3.864)
    bevel(a,SHADE,x,15.379,.012,3.574,.646,3.958)
    fist(p,s,.998)
    a=p.fore[s].joint('linen_cuff_'+('r' if s>0 else 'l'),x,15.829,.182)
    for idx,(ink,dy,z,dx) in enumerate(((SHADE,-.92,2.06,2.836),(LINEN,-.45,.92,2.972),
                                        (C,.278,.121,2.413),(LINEN,1.082,-.88,2.023))):
        cut(a,ink,R(6.214+dy,4.374,1.51,.297,x+s*dx,z+.412,.357*s),
            R(16.293,3.157,1.635,.289,x,z,.037*s),north='corner' if ink==LINEN else ink)
    strip(a,M,(x+s*.161,6.39,-1.181),(x+s*3.957,7.815,-1.272),.267,.33)
    strip(a,M,(x+s*.066,6.511,-1.143),(x-s*1.416,16.137,-1.712),.246,.318)


def archivist(p):
    papyrus(p)
    scholar(p)
    doublet(p,C,.953,18.922)
    for s,_ in SIDES:
        strip(p.trim,LINEN,(1.538*s,24.581,-1.578),(-1.415*s,20.156,-2.65),1.293,.682)
        strip(p.trim,'shadowgold',(1.773*s,24.511,-1.942),(-1.086*s,20.146,-3.002),.39,.394)
        boots(p,s,.898,tall=False)
        trousers(p,s,.894)
        loose_cuff(p,s)
        strip(p.trim,LINEN,(s*2.446,18.212,-2.117),(s*3.176,24.384,-1.714),1.451,.621)
        strip(p.trim,M,(s*2.958,18.812,-2.416),(s*3.646,24.12,-2.017),.244,.37)
    scholar_cloth(p)
    scrolls(p)


def taking_notes(p):
    a=p.rig.clips['animation.archivist.at_ease']
    body=(1.713,13.38,-.957)
    spine=matrix(body)
    stand(a,13.917,15.5,-2)
    set_pose(a,'body',body,(.837,1.061,.51),.147)
    set_pose(a,'head',(4.277,12,-3.71),(-1.186,2.34,.67),.17)
    set_pose(a,'hem',(-2,-9,1),(.729,1.364,.715),.342)
    _,r=carry(a,1,spine,(4.957,18.462,-4.218),(.81,-1,.74),(0,-13,-11),breath=.37)
    _,l=carry(a,-1,spine,(-9.367,26.007,-4.129),(-.37,-1,.053),(3,3,-55),(0,0,-139),.515)
    set_pose(a,'linen_cuff_r',local(r,matrix((-7.717,-11.5,4.94))),(2.619,3.277,2.869),.143)
    set_pose(a,'linen_cuff_l',local(l,matrix((-7,9.1,3.874))),(3.08,2.489,1.931),.376)


def rush_hat(p):
    h=p.head
    a=p.hair
    for x,y,z,w,d,angle in (
            (3.609,30.132,-2.021,1.842,2.264,34),(2.858,29.379,-2.422,1.013,1.889,16),
            (1.564,30.56,-3.247,1.027,1.469,32),(.332,30.381,-3.641,1.121,1.281,16),
            (-.719,30.85,-3.229,.811,1.628,-11),(-1.483,30.643,-3.114,.729,1.34,-21),
            (-2.759,30.229,-2.591,1.063,2.223,-34),(-3.411,30.112,-2.001,1.429,1.841,-46),
            (-4.278,30.229,-1.148,1.17,1.86,-58),(3.969,29.781,.688,1.341,1.723,32),
            (3.974,27.971,1.168,1.152,1.573,36),(-3.683,28.457,.864,1.458,1.717,-27)):
        lock(a,x,y,z,w,2.891,d,angle)
    for s,_ in SIDES:
        lock(a,2.946*s,28.402,-2.571,.814,2.731,1.723,8*s)
    # A crooked rush cone, each radial rib tied to its own rolled edge.
    # The self-shadow on the underside needs its own dark rush swatch.
    pivot=(1.077,31.337,0)
    def at(y,w):return R(y,w,w,w*.276,1.051,0)
    for n in (0,22.5):
        turn=dict(rx=13,ry=n,rz=-13,pivot=pivot)
        cut(h,'underside',at(30.722,16.03),at(31.239,15.908),**turn)
        cut(h,'rush',at(31.23,16.087),at(34.357,3.828),**turn)
        bevel(h,'bamboo',1.051,34.539,0,3.972,.677,3.954,corner=.31,**turn)
    for n in range(18):
        alpha=n*20
        angle=radians(alpha)
        # Transform a rim point through the same two tilts as the hat.
        def spot(rad,y):
            a,b,c=rad*sin(angle),y-31.337,rad*cos(angle)
            ca,sa=cos(radians(13)),sin(radians(13))
            b,c=b*ca-c*sa,b*sa+c*ca
            ca,sa=cos(radians(-13)),sin(radians(-13))
            return a*ca-b*sa+1.077,b*ca+a*sa+31.337,c
        start=spot(7.86,31.133)
        end=spot(1.568,34.471)
        a.beam('bamboo' if n%3==0 else 'rush',start,end,.372,.496)
        a.beam('underside',spot(7.82,30.77),spot(1.12,33.442),.279,.322)
        a.box('bamboo' if n%3 else 'rush',*start,.974,.559,2.441,
              rx=13,ry=alpha-90,rz=-13)
        if n in (2,5,7,11,14,17):
            a.beam('bamboo',start,spot(8.267,30.218),.284,.466)
    # A loose end of the rush binding hangs below the brim.
    silk_stream(p,h,'loose_rush',[(8.707,29.658,-1.334),(9.286,28.233,-1.643),
                (9.643,26.713,-1.937),(10.053,26.271,-2.27)],'bamboo',.283,.256,(4.378,3.3,4.7))
    a.box('leather',9.021,29.07,-.051,.487,1.416,.631,rz=13)
    a.box('bamboo',9.231,27.979,-.077,.453,.931,.692,rz=4)


def broom(p):
    # Unequal tied clumps around a lacquered bamboo stave. The bristle
    # tips are raked so the planted tool is almost flush at eight degrees.
    x=-HAND
    y=Y
    z=-.24
    a=p.rig.joints.get('kit_broom')
    if a is None:a=p.grip[-1].joint('kit_broom',x,y,z)
    else:a.boxes.clear()
    bevel(a,'bamboo',x,y+.64,z,.883,17.91,.938)
    for k in range(6):
        q=y-7.079+k*3.086
        bevel(a,'oak',x,q,z,1.019,.382,1.097)
        bevel(a,'rush',x,q+.167,z,1.037,.142,1.113)
    for n in range(4):
        a.box('rush',x+(n-1.5)*.719,y-9.806,z,.867,2.826,.943,rz=(n-1.5)*8)
    bands(a,['bamboo','rush','rush'],R(y-19.716,6.137,3.559,.617,x,z,-.128),
          R(y-13.225,3.884,3.336,.637,x,z),R(y-10.737,2.783,2.745,.67,x,z),
          R(y-8.387,3.257,2.767,.691,x,z))
    for k in range(13):
        alpha=radians(k*360/13)
        u=x+1.619*sin(alpha)
        v=z+1.017*cos(alpha)
        w=x+3.761*sin(alpha)
        q=z+2.159*cos(alpha)
        end=y-20.016-.139*(w-x)+.147*(k%3)
        tint='rush' if k%2==1 else 'bamboo'
        strip(a,tint,(x+.827*sin(alpha),y-10.821,z+.584*cos(alpha)),(u,y-13.226,v),.619,.571)
        strip(a,tint,(u,y-13.131,v),(w,end,q),.659,.61,end=(.878,.824))
        if k%3:
            strip(a,'rush',(u,y-14.331,v),(w+.337,end+.623,q-.123),.491,.463,end=(.544,.551))
    for k in range(2):
        t=y-10.744-2.521*k
        w=3.426+.942*k
        bevel(a,'oak',x,t,z,w,.616-.113*k,3.432+.511*k)
        bevel(a,'leather',x,t+.239,z,w+.119,.226,3.527+.571*k)


def gourd(p):
    a=p.trim
    strap=[(3.269,23.291,.172),(4.298,19.76,.716),(4.715,16.089,-.276)]
    a.path('oak',strap,.574,.498)
    x=5.168
    z=-1.739
    y=14.778
    a=a.joint('flask',x,y+2.54,z)
    bands(a,'oak',R(y-2.43,2.161,2.358,.684,x+.188,z),R(y-1.426,3.562,3.697,.926,x+.216,z),
          R(y+.406,3.817,3.652,1.05,x,z),R(y+1.499,2.329,2.506,.764,x-.046,z),
          R(y+2.148,1.178,1.323,.381,x-.138,z))
    bevel(a,'leather',x-.088,y+2.264,z,1.226,.634,1.577)
    bevel(a,M,x,y-.062,z,3.937,.47,3.801,corner=.272)
    lozenge(a,x+.131,y-.142,z-1.908,1.203,'leather')
    p.motion.append(('flask',(3,3.16,4.4),.28))
    drop(p,p.trim,'key',3.183,17.901,-2.327,6.06,C)


def patch(a,x,y,z,w,h):
    a.box('darn',x,y,z,w,h,.294,rz=-6)
    for k in range(3):
        a.box('binding',x+w*.42,y-h*.29+k*.36*h,z-.157,.311,.121,.109,rz=8*k)
        a.box('binding',x-.254*w+k*.294*w,y-.438*h,z-.129,.13,.258,.134,rz=-17)


def laundry(p):
    a=p.body
    bands(a,'linen_coat',R(13.943,7.787,4.781,.772),R(18.417,6.266,4.181,.694),
          R(23.328,7.716,4.381,.823),R(24.634,4.733,3.063,.663))
    cut(a,'skin',R(23.323,2.841,2.544,.52),R(26.981,2.15,2.276,.489))
    a=p.trim
    for s,_ in SIDES:
        strip(a,DARK,(1.843*s,24.707,-1.273),(-1.517*s,18.553,-2.062),1.248,1.056)
        strip(a,'binding',(1.413*s,24.463,-1.649),(-1.781*s,18.729,-2.388),.233,.372)
        bevel(a,C,0,17.874+s*.243,0,6.634,.568,4.451,rz=5*s)
    bevel(a,'leather',-.138,17.854,-2.347,1.445,.883,.491,rz=-17)
    patch(a,-2.039,21.128,-2.012,1.133,1.484)
    # A clean towel draped in three unequal folds over the right shoulder.
    for j in range(3):
        x=1.461+.818*j
        strip(a,LINEN,(x,24.613,.936),(x,24.269,-2.327),.956,1.067)
        cut(a,LINEN,R(19.64+.41*j,1.159,1.256,.236,x+.37,-3.002),
            R(24.673,.96,1.161,.201,x,-2.128),north='wraps')
        a.box('pale',x+.359,20.047+.418*j,-3.633,1.131,.266,.216)
    strip(a,'pale',(-2.133,17.47,-2.21),(-3.547,14.37,-2.718),1.283,.664)
    a=p.skirt
    cut(a,'linen_coat',R(8.412,10.476,6.115,.821,0,.203,-.095),
        R(17.867,6.521,4.417,.771))
    for j in range(4):
        x=(j-1.5)*2.384
        cut(a,'linen_coat' if j%2 else 'woven',R(8.93-.409*j,2.642,.772,.149,x,-3.156,.157),
            R(17.647,1.57,.622,.101,x*.589,-2.116))
    # The largest patch sits over the front knee at the edge of the
    # coat, clear of the raised trouser folds.
    cut(a,'woven',R(6.871,3.143,.916,.19,3.529,-3.894,.119),
        R(12.657,2.782,.981,.19,3.112,-2.659))
    patch(a,3.456,8.381,-4.257,2.649,2.821)
    patch(a,-1.548,10.146,-3.751,1.574,1.773)
    a.box('darn',.852,12.944,-3.117,.471,2.419,.523,rz=-3)
    for s,_ in SIDES:
        a=p.arms[s]
        x=s*SHOULDER
        bands(a,'linen_coat',R(19.982,3.746,4.299,.657,x,.193),R(23.641,3.242,3.952,.782,x,.142),
              R(24.029,2.297,3.149,.74,x))
        bevel(a,'woven',x,19.916,.006,4.183,.919,4.391,rz=-s*3)
        cut(a,'skin',R(17.83,2.152,2.369,.481,x),R(20.367,2.354,2.496,.483,x))
        a=p.fore[s]
        cut(a,'skin',R(13.797,1.784,1.751,.417,x,-.168),R(18.817,2.12,2.162,.429,x))
        bevel(a,DARK,x,15.229,-.104,2.072,.911,2.283)
        fist(p,s,1.066)
        a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
        boots(p,s,.887,tall=False)
        a.boxes.clear()
        cut(a,'skin',R(1.303,2.055,2.37,.53,HIP*s),R(7.599,2.52,2.67,.536,HIP*s))
        for k in range(2):
            bevel(a,DARK,HIP*s,2.198+k*.574,.013,2.397,.546,2.562)
        bevel(a,M,HIP*s,1.864,.047,2.427,.271,2.593)
        trousers(p,s,.916)


def sweeper(p):
    yarn(p,{'linen_coat':'32262a 554444 725a56 947770 b29382',
            'woven':'271c21 413238 604c4c 806961 a48670',
            'binding':'2b1f26 4c3737 796052 866b55 b88f75',
            'darn':'68493c 88685b b48a74 d7aa90 efcca9',
            'oak':'381f22 633827 8d502f ad703f d2905b',
            'bamboo':'683726 8e502a bd7c3c e4a554 f6c873',
            'underside':'49271f 693d23 88532b ac6b32 d4924b',
            'rush':'8d4f2c b4763e de9f53 f6be6b ffe0a0'})
    rush_hat(p)
    gourd(p)
    laundry(p)
    broom(p)


def tips_hat(p):
    a=p.rig.clips['animation.sweeper.at_ease']
    body=(-2,10,3)
    spine=matrix(body)
    stand(a,8.663,17,6)
    set_pose(a,'body',body,(.578,.711,.391),.14)
    set_pose(a,'head',(5,5,-9),(-.926,1.232,.781),.17)
    set_pose(a,'hem',(3,-7,-2),(1.14,1.84,.76),.271)
    carry(a,1,spine,(6.271,29.681,-6.237),(.981,.05,-.27),(0,0,164),breath=.23)
    carry(a,-1,spine,(-8.417,20.619,-4.517),(-.594,-1,.426),(0,0,7.75),breath=.11)


def sweeping(p):
    # The broom is full length. Direct the wrist across the flagstones
    # in world coordinates so the bristles meet the floor, then lift them
    # for the reset. The opposite shoulder and the gaze turn with the pull.
    for suffix in ('work','sweep','idle'):
        a=p.rig.clips['animation.'+p.role+'.'+suffix]
        moving=suffix!='idle'
        stand(a,10.5,16,6)
        height=-next(iter(a.tracks['root']['position'].values()))[1]
        marks={}
        def put(name,rotation):marks.setdefault(name,{})[t]=rotation
        for k in range(33 if moving else 9):
            t=k/(32 if moving else 8)
            u=4*pi*t if moving else 2*pi*t
            reach=.5*(1-cos(u)) if moving else .11+.04*sin(u)
            lift=max(0,-sin(u))**2*(1.33 if moving else .03)
            turn=-9+21*reach
            body=(-6.968-4*reach,turn,1.36-4.5*reach)
            spine=matrix(body)
            put('body',body)
            put('head',(-8-4.3*reach+1.1*cos(u),2+7.821*reach+.46*sin(u),.88-1.2*reach))
            target=(-8.193+6.347*reach,20.153+height+lift,-5.372-reach*.933-.14*sin(u))
            h=(-.732,-1,.823)
            upper,fore=place(spine,-1,target,h)
            put('arm_left',local(spine,upper))
            put('fore_left',local(upper,fore))
            grip=local(fore,matrix((0,0,7.75)))
            put('grip_left',grip)
            put('hand_left',grip)
            q=(1.282+1.766*reach,20.862+.761*cos(u),-4.847)
            upper,fore=place(spine,1,q,(1,-1,.37))
            put('arm_right',local(spine,upper))
            put('fore_right',local(upper,fore))
            put('hand_right',local(fore,matrix((0,-18,-91+31*reach))))
        for key,path in marks.items():
            a.tracks.setdefault(key,{}).pop('rotation',None)
            a.rot(key,path)
