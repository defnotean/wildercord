"""The archivist's traveling desk and the sweeper's patched uniform."""
from math import radians, sin, cos, pi
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, Y
from sect_anatomy import SHOULDER, HIP, PALM, set_pose, stand, yarn
from sect_court_stitch import LINEN, DARK, SHADE, boots, trousers, drop, lozenge, doublet
from sect_court_heads import silk_stream
from sect_court_pose import carry, local, matrix, place
from folk_art import HAND


def papyrus(p):
    def corner(x,y):
        if x<2 or y>21:return M,4 if x+y==1 else 2
        if y>18 and x<7:return M,3
        if y>14 and (x*29+y*31)%49<13:return M,3
        if abs(4-((x-10)**2+(y-16)**2)**.5)<1 and x<14:return M,3
        if abs(2.5-((x-14)**2+(y-18)**2)**.5)<.92 and x>12:return M,3
        return LINEN,3 if x<13 and x!=6 else 2
    p.rig.texture('corner',18,24,corner)


def scholar(p):
    from sect_court_heirlooms import embroidery, archive_cap
    embroidery(p,False)
    archive_cap(p)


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
        top=y+7.071+s*.091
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
    # Coil the belt under the clasp. Two small return folds overlap
    # the painted red tabs instead of covering the flying bird.
    bevel(p.trim,DARK,0,18.369,-.489,6.436,.641,4.991,corner=.224)
    for s in (-1,1):
        strip(p.trim,SHADE,(.173,18.82,-2.924),(s*3.164,18.759,-2.926),
              .441,.457,end=(.544,.414))
        bevel(p.trim,M,s*2.359,18.61,-3.182,.319,.711,.371,rz=-s*17)
    lozenge(p.trim,-.224,18.787,-3.216,1.596,C)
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
    # A small fold reaches over the elbow where the loose silk opens.
    bands(a,C,R(18.193,3.781,4.317,.819,x,.248),
          R(18.987,4.187,4.593,.941,x,.134),R(20.391,3.932,4.531,.783,x,.177))
    a=p.fore[s]
    bands(a,'skin',R(PALM-.157,1.544,1.734,.331,x,-.247),
          R(PALM+.991,1.698,1.883,.374,x,-.137),
          R(15.72,1.883,1.959,.436,x,-.042))
    cut(a,LINEN,R(15.52,3.377,3.801,.533,x,.028),R(19.093,3.816,4.146,.573,x,.134))
    bevel(a,M,x,15.862,.003,3.479,.376,3.864)
    bevel(a,SHADE,x,15.379,.012,3.574,.646,3.958)
    from sect_court_heirlooms import archive_cuff, archive_hand
    archive_hand(p,s)
    a=p.fore[s].joint('linen_cuff_'+('r' if s>0 else 'l'),x,15.829,.182)
    archive_cuff(p,a,s)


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
        strip(p.trim,SHADE,(s*2.715,18.776,-2.461),(s*3.32,24.109,-1.948),
              .934,.491,end=(.776,.552),lap=.161)
        strip(p.trim,M,(s*2.958,18.812,-2.667),(s*3.646,24.12,-2.091),.244,.37)
        strip(p.trim,C,(s*2.028,23.62,-2.163),(-s*.061,20.618,-2.893),
              .727,.326,end=(.58,.379))
        strip(p.trim,'leather',(s*1.871,24.891,-1.249),(s*2.194,23.684,-1.896),.517,.417)
    scholar_cloth(p)
    from sect_court_heirlooms import archive_back
    archive_back(p)
    scrolls(p)


def taking_notes(p):
    a=p.rig.clips['animation.archivist.at_ease']
    body=(2.341,18.785,-2.492)
    spine=matrix(body)
    stand(a,13.917,15.5,-2)
    set_pose(a,'body',body,(.837,1.061,.51),.147)
    set_pose(a,'head',(4.977,11.264,-2.981),(-1.186,2.34,.67),.17)
    set_pose(a,'hem',(-2,-9,1),(.729,1.364,.715),.342)
    _,r=carry(a,1,spine,(3.246,19.603,-4.691),(.81,-1,.74),(0,-13,-11),breath=.37)
    _,l=carry(a,-1,spine,(-8.168,26.825,-3.411),(-.37,-1,.053),(21.743,-.61,-51.5),(-13.51,1.62,-139),.515)
    set_pose(a,'linen_cuff_r',local(r,matrix((-7.717,-11.5,4.94))),(2.619,3.277,2.869),.143)
    set_pose(a,'linen_cuff_l',local(l,matrix((-7,9.1,3.874))),(3.08,2.489,1.931),.376)


def broom(p):
    # Unequal tied clumps around a lacquered bamboo stave. The bristle
    # tips are raked so the planted tool is almost flush at eight degrees.
    x=-HAND
    y=Y
    z=-.24
    a=p.rig.joints.get('kit_broom')
    if a is None:a=p.grip[-1].joint('kit_broom',x,y,z)
    else:a.boxes.clear()
    if p.role=='sweeper':
        bevel(a,'bamboo',x,y+1.24,z,.883,19.11,.938)
        bevel(a,'oak',x,y+10.431,z,.979,.373,.989)
        bevel(a,'rush',x,y+10.681,z,.934,.141,.949)
    else:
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
    strap=[(3.269,23.291,.172),(4.197,21.531,-.876),(4.294,19.607,-2.364),(3.922,18.166,-4.214)]
    a.path('oak',strap,.574,.498)
    x=3.922
    z=-4.214
    y=15.521
    a=a.joint('flask',x,y+2.54,z)
    bevel(a,'oak',x,y+2.476,z,1.397,.737,1.223,corner=.229)
    bevel(a,'binding',x,y+2.626,z,1.47,.287,1.382,corner=.244)
    bands(a,'oak',R(y-2.43,2.161,2.358,.684,x+.188,z),R(y-1.426,3.562,3.697,.926,x+.216,z),
          R(y+.406,3.817,3.652,1.05,x,z),R(y+1.499,2.329,2.506,.764,x-.046,z),
          R(y+2.148,1.178,1.323,.381,x-.138,z))
    bevel(a,'leather',x-.088,y+2.264,z,1.226,.634,1.577)
    bevel(a,M,x,y-.062,z,3.937,.47,3.801,corner=.272)
    lozenge(a,x+.131,y-.142,z-1.908,1.203,'leather')
    for s,_ in SIDES:
        strip(a,'leather',(x+s*1.014,y-1.919,z-.851),
              (x+s*1.488,y+.429,z-1.091),.331,.521)
        strip(a,'leather',(x+s*1.481,y+.389,z-1.064),
              (x+s*.314,y+2.194,z-.491),.323,.421)
        strip(a,'oak',(x+s*.457,y+2.127,z-.647),
              (x+s*.184,y+2.847,z-.058),.369,.454)
    p.motion.append(('flask',(3,3.16,4.4),.28))
    strip(p.trim,'binding',(1.249,18.133,-2.639),(1.739,17.644,-4.756),.394,.438)
    drop(p,p.trim,'key',1.781,17.692,-4.779,5.768,C)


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
    from sect_court_patinas import wrapping
    wrapping(p)
    patch(a,-2.039,21.128,-2.012,1.133,1.484)
    # A clean towel draped in three unequal folds over the right shoulder.
    for j in range(3):
        x=1.461+.818*j
        strip(a,LINEN,(x,24.613,.936),(x,24.269,-2.327),.956,1.067)
        cut(a,LINEN,R(19.64+.41*j,1.159,1.256,.236,x+.37,-3.002),
            R(24.673,.96,1.161,.201,x,-2.128),north='wraps')
        a.box('pale',x+.359,20.047+.418*j,-3.633,1.131,.266,.216)
    a=p.skirt
    cut(a,'linen_coat',R(10.374,9.637,5.874,.826,0,.396,-.093),
        R(17.867,6.521,4.417,.771))
    for j in range(4):
        x=(j-1.5)*2.193
        cut(a,'linen_coat' if j%2 else 'woven',
            R(12.652-.213*j,2.14,.772,.149,x,-2.863,.151),
            R(17.647,1.57,.622,.101,x*.589,-2.161))
    from sect_court_patinas import broom_hand, mending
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
        broom_hand(p,s)
        a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
        boots(p,s,.887,tall=False)
        a.boxes.clear()
        cut(a,'skin',R(1.303,2.055,2.37,.53,HIP*s),R(7.599,2.52,2.67,.536,HIP*s))
        for k in range(2):
            bevel(a,DARK,HIP*s,2.198+k*.574,.013,2.397,.546,2.562)
        bevel(a,M,HIP*s,1.864,.047,2.427,.271,2.593)
        trousers(p,s,.916)
        mending(p,s)


def sweeper(p):
    yarn(p,{'linen_coat':'32262a 554444 725a56 947770 b29382',
            'woven':'271c21 413238 604c4c 806961 a48670',
            'binding':'2b1f26 4c3737 796052 866b55 b88f75',
            'darn':'68493c 88685b b48a74 d7aa90 efcca9',
            'oak':'381f22 633827 8d502f ad703f d2905b',
            'bamboo':'683726 8e502a bd7c3c e4a554 f6c873',
            'underside':'49271f 693d23 88532b ac6b32 d4924b',
            'rush':'8d4f2c b4763e de9f53 f6be6b ffe0a0'})
    from sect_court_patinas import woven_hat
    woven_hat(p)
    gourd(p)
    laundry(p)
    broom(p)


def tips_hat(p):
    a=p.rig.clips['animation.sweeper.at_ease']
    body=(-2.41,20.317,7.268)
    spine=matrix(body)
    stand(a,8.663,17,6)
    set_pose(a,'body',body,(.578,.711,.391),.14)
    set_pose(a,'head',(7.31,8.93,-11.86),(-.926,1.232,.781),.17)
    set_pose(a,'hem',(3,-7,-2),(1.14,1.84,.76),.271)
    from sect_court_patinas import tip
    tip(a)
    carry(a,-1,spine,(-9.417,20.386,-4.797),(-.594,-1,.426),(0,0,7.75),breath=.11)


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
            # Wait just outside the pull. The two clips interpolate
            # locally at each arm joint, including during a slow start.
            reach=.5*(1-cos(u)) if moving else -.062+.029*sin(u)
            lift=max(0,-sin(u))**2*(1.33 if moving else .03)
            turn=-9+21*reach
            body=(-6.968-4*reach,turn,1.36-4.5*reach)
            if p.role=='sweeper' and not moving:body=(-4.872,-2.936,4.019)
            spine=matrix(body)
            put('body',body)
            # The brim clears the handle as he brings it back, then
            # his gaze drops to the leading straw for the next stroke.
            check=(24.943*reach+10.564*lift if moving else 4.641) if p.role=='sweeper' else 0
            put('head',(-8-4.3*reach+1.1*cos(u)+check,2+7.821*reach+.46*sin(u),.88-1.2*reach))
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
