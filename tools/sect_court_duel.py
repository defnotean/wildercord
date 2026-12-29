"""Two grades in a school. Training steel, a court blade, a split
mantle and a ceremonial train. Practice retains the forged live sword.
"""
from math import radians, sin, cos
from rig_art import SIDES
from folk_art import HAND
from carving import cut, bands, ring as R, strip, bevel
from sect_art import Y
from sect_anatomy import SHOULDER, PALM, HIP
from sect_court_stitch import (C,F,M,SHADE,RIM,DARK,LINEN,lozenge,drop,plume,
                               doublet,boots,trousers,bare_arm,fist)
from sect_court_heads import wing, silk_stream
from sect_court_silk import feather, brocade, mantle, neckline


def blade(p,royal):
    a=p.grip[1].joint('kit_court',HAND,Y,-.24)
    x=HAND
    z=-.24
    band=.873 if royal else .762
    bevel(a,DARK,x,Y-.33,z,band,4.923,band)
    for k in range(7):
        bevel(a,'shadowgold' if k in (0,6) else 'brogue',x,Y-2.51+k*.698,z,band+.107,
              .227,band+.14)
    bevel(a,M,x,Y-2.952,z,1.065,.697,1.12)
    if not royal:
        drop(p,a,'blade_knot',x,Y-3.03,z,5.874,C,1)
    # Pinned crosspiece with backswept ends. Both faces of the blade
    # have separately cut fullers and glinting edge bevels.
    a.box(M,x,Y+1.957,z,3.519,.778,1.331)
    lozenge(a,x,Y+2.011,z-.623,1.179,C if royal else 'shadowgold')
    for s,_ in SIDES:
        strip(a,M,(x+s*1.522,Y+1.952,z),(x+s*1.964,Y+1.353,z),.422,.936)
        strip(a,RIM,(x+s*.682,Y+2.11,z-.42),(x+s*1.822,Y+2.023,z-.42),.245,.68)
        if royal:
            plume(a,(x+s*.863,Y+2.174,z),(x+s*1.882,Y+3.668,z),.567)
            plume(a,(x+s*.67,Y+2.362,z-.17),(x+s*1.159,Y+4.329,z-.13),.462)
    start=Y+2.122
    tip=Y+(25.19 if royal else 17.91)
    edge=tip-(1.98 if royal else 1.572)
    w=1.267 if royal else 1.472
    cut(a,'steel',R(start,w,.532,.157,x,z),R(edge,w*.93,.421,.131,x,z))
    cut(a,'steel',R(edge,w*.93,.421,.131,x,z),R(tip,.082,.126,.027,x,z))
    for s,_ in SIDES:
        a.beam('sun' if royal else 'white',(x+s*w*.457,start,z),(x+s*w*.438,edge,z),.141,.238)
        a.beam('sun' if royal else 'white',(x+s*w*.438,edge,z),(x,tip,z),.126,.182)
    for t,_ in SIDES:
        def inset(y,width):
            return R(y,width,.156,.038,x,z+t*(.259-.066*(y-start)/(tip-start)))
        cut(a,M if royal else 'iron',inset(start,.93),inset(edge,.71))
        cut(a,M if royal else 'iron',inset(edge,.71),inset(tip-.31,.089))
        if royal:
            strip(a,C,(x,start+.371,z+t*.347),(x,edge-.431,z+t*.278),.676,.109,end=(.395,.11))
            for k in range(8):
                a.box(RIM,x-.047,start+1.42+k*2.34,z+t*(.42-k*.008),.288,.48,.091,rz=36)
        else:
            strip(a,'steel',(x,start+.371,z+t*.353),(x,edge-.22,z+t*.289),.394,.086,end=(.296,.09))


def fingers(p,royal):
    a=p.rig.joints['hand_left']
    x=-SHOULDER
    y=PALM
    bevel(a,'skin',x,y,-.17,1.56,1.49,.968)
    for k in range(4):
        u=x+(k-1.5)*.377
        b=a.joint('digit_'+str(k),u,y-.534,-.152)
        length=1.999 if k in (1,2) else 1.751 if k==0 else 1.216
        if royal:length=(1.062,1.181,1.94,1.827)[k]
        angle=.036 if royal else (k-1.5)*.051
        step=.857 if k==1 else .72
        if royal and k<2:
            strip(b,'skin',(u,y-.417,-.13),(u,y-.91,-.252),.443,.581)
            strip(b,'skin',(u,y-.919,-.252),(u,y-.98,-1.093),.424,.428)
        else:
            strip(b,'skin',(u,y-.471,-.13),(u+angle,y-.502-step,-.21),.415,.429)
            strip(b,'skin',(u+angle,y-.502-step,-.21),(u+2*angle,y-.488-length,-.31),
                  .408,.41,end=(.355,.371))
    if royal:
        strip(a,'skin',(x+.586,y+.211,-.362),(x+.538,y-.127,-.996),.572,.61)
        strip(a,'skin',(x+.538,y-.127,-.996),(x-.274,y-.538,-1.046),.493,.461)
    else:
        strip(a,'skin',(x+.591,y+.249,-.243),(x+1.224,y-.556,-.663),.512,.577)
        strip(a,'skin',(x+1.224,y-.556,-.663),(x+1.416,y-.992,-.731),.431,.431)


def field_sleeve(p,s):
    x=SHOULDER*s
    a=p.arms[s]
    bands(a,C,R(18.79,4.09,4.372,.813,x,.18),R(22.262,3.522,4.253,.863,x,.22),
          R(23.713,3.532,3.82,.74,x,.241),R(24.49,2.44,3.041,.561,x,.217))
    cut(a,SHADE,R(18.246,4.362,4.597,.719,x,.211),R(19.17,4.396,4.573,.698,x,.189))
    cut(a,SHADE,R(17.289,4.216,5.779,.91,x,.761,-.39*s),
        R(21.843,4.922,5.223,.813,x,.486,-.117*s))
    bevel(a,C,x,18.143,.778,4.231,.596,5.951,rz=-s*17)
    bare_arm(p,s,1.029)
    a=p.fore[s]
    cut(a,LINEN,R(16.145,3.217,3.111,.592,x,.029),R(18.936,3.27,3.615,.77,x,.179))
    bevel(a,LINEN,x,17.113,.123,3.793,1.53,3.922,north='wraps')
    bevel(a,'leather',x,16.071,.012,2.451,.383,2.477)
    a=p.trim
    # Wing pad. The two-plane gold edge terminates on a downward
    # point at the front, with the overlapping tile anchored behind.
    cut(a,SHADE,R(21.796,5.746,5.016,.635,x+.91*s,.13),
        R(24.942,3.716,4.732,.543,x-.316*s,.082))
    cut(a,C,R(21.944,5.131,.467,.103,x+.861*s,-2.61,.316*s),
        R(24.731,3.744,.461,.103,x-.233*s,-2.396,.056*s),north='bird')
    a.box(M,x+.934*s,21.987,-2.657,5.296,.32,.561,rz=17*s)
    a.box(RIM,x+.946*s,22.182,-2.941,5.28,.167,.207,rz=17*s)
    strip(a,M,(x-1.826*s,24.721,-2.49),(x-1.567*s,21.478,-2.842),.3,.45)
    cut(a,C,R(21.442,3.66,3.874,.51,x+s*3.617,.041,-.377*s),
        R(23.123,3.71,3.977,.554,x+2.79*s,.034,-.221*s))
    a.box(F,x+s*3.564,21.387,-1.884,3.663,.41,.598,rz=-s*22)


def field_skirt(p):
    a=p.skirt
    cut(a,DARK,R(7.168,10.19,6.019,1.144,0,2.136),
        R(16.946,6.446,4.433,.714,0,.328))
    for s,_ in SIDES:
        b=p.legs[s]
        # Shortened side drapes follow the thigh into a kneeling stance.
        cut(b,C,R(9.966,5.771,6.16,.864,s*2.326,.118),
            R(15.224,4.398,5.491,.763,s*1.92,.036),north='sidefold',south='sidefold')
        cut(b,M,R(9.81,5.887,6.256,.795,s*2.325,.118),R(10.352,5.879,6.24,.862,s*2.331,.115),north='braid')
        b.box(F,s*2.598,12.197,-2.926,1.089,4.143,.382,rz=6*s)
        b.box(M,s*3.124,12.21,-3.151,.205,4.226,.144,rz=6*s)
        b.box(M,s*3.052,10.454,-3.192,.728,.728,.156,rz=45)
        b.box(C,s*3.052,10.454,-3.295,.365,.365,.123,rz=45)
    # Two long knife pleats and a narrow ivory stole show between
    # the legs as the court opens into the low left guard.
    cut(a,SHADE,R(6.4,6.34,1.039,.206,.4,-1.241,.046),
        R(16.92,4.361,1.244,.258,.53,-1.648),north='sidefold')
    for s,_ in SIDES:
        cut(a,C,R(5.685+.469*s,1.526,.422,.087,2.391*s,-1.748),
            R(16.864,.947,.437,.11,.973*s,-2.147))
    cut(a,LINEN,R(5.533,4.149,.589,.132,.533,-3.002,-.069),
        R(16.966,2.177,.511,.129,-.623,-2.359),north='wraps')
    a.box(M,.535,5.932,-3.349,4.26,.602,.237,rz=-4,north='braid')
    for s,_ in SIDES:
        a.box(M,.535+s*1.861,6.249,-3.339,.296,.832,.275)
    drop(p,p.trim,'white_knot',1.09,17.261,-3.614,6.011,LINEN,1.46)
    # Room to flare beyond the front thigh in the low stance. Anchor
    # the loose end at the belt so it does not turn into a trouser cuff.
    cut(p.skirt,C,R(10.817,6.418,1.253,.264,9.491,-.925,-.419),
        R(16.257,3.207,.862,.169,3.148,-1.941,-.356),north='sidefold')
    strip(p.skirt,F,(11.964,9.332,-1.117),(3.632,16.191,-2.31),.77,.678)
    strip(p.skirt,M,(12.527,9.36,-1.461),(6.429,11.897,-1.541),.359,.381)
    silk_stream(p,p.skirt,'half_sash',[(2.981,17.718,.514),(5.14,14.577,.783),(9.56,11.848,1.192),
                (12.756,9.297,.98),(13.719,7.811,.647)],C,.956,.633,(5.68,3.419,3.17))


def field(p):
    doublet(p,high=18.612)
    for s,_ in SIDES:
        field_sleeve(p,s)
        trousers(p,s)
        boots(p,s)
    fist(p,1,1.186)
    fingers(p,False)
    field_skirt(p)
    blade(p,False)
    a=p.cape
    for s,_ in SIDES:
        cut(a,SHADE,R(16.457 if s>0 else 17.462,4.963,1.147,.249,s*4.37,5.28,s*.23),
            R(23.588,4.347,1.657,.284,s*2.077,1.987))
        a.box(F,4.427*s,16.799 if s>0 else 17.722,5.742,4.838,.62,.417,rz=s*12)


def long_sleeve(p,s,elder=False):
    ink=DARK if elder else C
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,ink,R(18.414,3.912,4.367,.897,x,.369),R(20.912,3.577,4.184,.74,x,.33),
          R(23.574,3.028,3.725,.681,x,.042),R(24.319,2.328,2.842,.54,x))
    # Overlapping bright pinions give the shoulder its long outer
    # contour. Anchor at the clavicle so an upturned hand stays free.
    a=p.body
    if elder:
        wing(a,s*3.384,23.26,-2.614,s,.951)
        plume(a,(s*3.476,23.217,-2.569),(s*5.221,22.49,-2.588),.723)
    else:
        feather(a,s*3.426,23.386,-2.669,s,1.068)
    wing(a,s*3.731,23.382,.23,s,.842)
    a.box('shadowgold',s*3.945,23.937,-.375,.811,1.27,2.74,rz=-s*43)
    bare_arm(p,s,.971)
    a=p.fore[s]
    cuff=0 if elder or s>0 else 1.031
    cut(a,LINEN,R(15.088+cuff,3.463,3.37,.688,x,.26),R(18.711,3.028,3.182,.617,x))
    cut(a,ink,R(15.718+cuff,3.867,4.032,.716,x,.351),R(18.943,3.68,3.877,.726,x,.367))
    bevel(a,M,x,16.04+cuff,.314,4.023,.41,4.024)
    cut(a,ink,R(16.213+cuff,3.725,.592,.136,x,-1.669),
        R(18.713,3.364,.531,.121,x,-1.449),north='meander')


def drape(p,s,elder=False):
    ink=DARK if elder else C
    # The under-arm slit exposes the linen, lined all the way to the
    # point of the free folds. The free corner has its own motion.
    x=s*SHOULDER
    a=p.arms[s].joint('hanging_'+str(s),x,20.927,.648)
    p.motion.append((a.name,(3.5,3.84,3.26),.13 if s==1 else .41))
    edge=8.86 if s==1 else 9.94
    for n,(mat,dx,down,z) in enumerate(((SHADE,5.621,-1.67,2.39),(LINEN,4.916,-.62,1.203),(ink,5.22,.71,.061))):
        cut(a,mat,R(edge+down,5.633,2.068,.332,x+s*dx,z+1.646,-s*.393),
            R(22.232,3.058,2.002,.467,x+.423*s,z-.591,.014*s),north='sidefold' if mat==C else mat)
    strip(a,M,(x+s*2.549,edge+1.755,.901),(x+s*7.982,edge-.36,.902),.417,.522)
    strip(a,RIM,(x+s*2.549,edge+1.614,.605),(x+s*7.982,edge-.477,.599),.166,.226)
    strip(a,M,(x+s*2.573,edge+1.667,.957),(x+s*.084,20.521,-1.336),.296,.344)


def train(p,elder=False):
    a=p.skirt
    outer=DARK if elder else C
    rear=front=a
    if not elder:
        brocade(p)
        front=a.joint('silk_front',0,17.438,-2.257)
        rear=a.joint('silk_back',0,17.438,1.935)
    # Contrasting base and two traversing fan-folds. They rise from
    # narrow roots beneath the belt and spread only near the floor.
    bands(a,SHADE,R(.376,19.32,11.96,2.43,0,1.288),R(5.687,14.042,9.133,1.783,0,.63),
          R(13.43,8.577,5.77,1.113,0,.17),R(18.26,5.827,4.12,.817))
    if not elder:
        cut(rear,SHADE,R(.716,18.741,2.03,.427,0,6.117),R(17.756,5.637,1.327,.293,0,1.628),south='court_reverse')
        cut(front,C,R(.865,15.817,2.54,.356,0,-3.372),R(17.269,6.116,1.126,.23,0,-1.835),north='sidefold')
    for s,_ in SIDES:
        a=rear
        for t in range(3):
            q=s*(6.837+2.064*t)
            level=.428+.188*t
            bottom=R(level,5.411,4.851,1.022,q,1.298+t*1.361)
            top=R(17.59,2.137,2.271,.463,(1.341+.517*t)*s,1.318)
            cut(a,SHADE if t==1 else outer,bottom,top)
            cut(a,M if elder else SHADE,bottom,R(level+.472,5.501,4.983,.91,q,1.298+t*1.361))
        a=front
        cut(a,LINEN,R(.56,5.45,1.027,.186,s*2.566,-4.51),
            R(17.849,1.795,1.081,.214,s*.832,-1.986),north='wraps')
        cut(a,outer,R(1.161,6.418,1.878,.354,s*5.751,-3.449),
            R(17.874,1.93,1.419,.337,s*1.791,-1.658),north='sidefold' if not elder else 'scuff')
        cut(a,outer,R(1.284,6.931,2.443,.611,s*8.507,-1.638),
            R(17.569,2.383,1.683,.366,s*2.449,-1.432))
        a.box(M,s*8.46,1.526,-2.847,6.61,.428,.472,rz=s*3,north='braid')
        strip(a,M,(s*8.465,1.54,-2.797),(s*3.19,16.071,-2.263),.498,.601)
    # An offset red front placket. Small gold leaves catch the light
    # along the long diagonal under the hanging sword arm.
    cut(a,C,R(.497,3.296,.54,.123,-.891,-5.404),R(18.469,1.111,.498,.113,-.366,-2.577))
    for s,_ in SIDES:
        strip(a,M,(-.891+s*1.584,.516,-5.603),(-.366+s*.534,18.327,-2.823),.244,.264)
    a.box(M,-.892,.724,-5.688,3.396,.256,.32,north='braid')
    cut(a,LINEN,R(1.451,8.612,1.347,.216,7.465,-3.559,.019),
        R(17.822,2.596,1.094,.241,1.414,-2.225))
    cut(a,C,R(2.197,8.338,.523,.123,7.419,-4.738,-.224),R(18.164,2.066,.49,.119,1.323,-2.587))
    cut(a,C,R(2.245,8.147,.468,.107,7.442,-5.163,-.224),
        R(10.32,5.322,.392,.092,4.362,-3.932,.024),north='bird' if elder else 'court_flight')
    strip(a,M,(3.398,3.106,-5.471),(11.529,1.344,-5.478),.478,.524)
    strip(a,RIM,(3.462,3.337,-5.525),(11.481,1.591,-5.555),.172,.375)
    strip(a,M,(3.115,3.154,-5.367),(0,18.117,-2.927),.36,.39)
    for x,y in ((6.741,2.877),(7.622,2.764)):
        a.box(M,x,y,-5.522,.859,.785,.159,rz=45)
        a.box(C,x,y,-5.641,.41,.393,.146,rz=45)
    b=p.cape
    for s,_ in SIDES:
        cut(b,outer,R(2.044,9.16,1.58,.32,5.241*s,5.573,.138*s),
            R(23.128,3.476,1.534,.333,2.031*s,1.968),south=outer if elder else 'court_reverse')
        b.box(M,5.24*s,2.169,5.75,8.96,.417,1.866,rz=s*7)
    silk_stream(p,p.trim,'belt_ribbon',[(-2.342,18.087,-1.991),(-4.439,13.653,-2.681),
                   (-9.833,10.614,-1.882),(-11.365,7.563,-.79),(-10.72,5.337,-.381)],
                   C,1.062,.527,(4.293,4.87,7.212))
    if elder:return
    mantle(p)
    drop(p,p.trim,'pendant',-.314,18.318,-3.411,5.571,C)
    drop(p,p.trim,'silk_knot',-.711,12.894,-4.399,6.874,M)


def ceremony(p):
    doublet(p,high=19.344,inner=True)
    neckline(p)
    for s,_ in SIDES:
        long_sleeve(p,s)
        drape(p,s)
        boots(p,s,.847)
        trousers(p,s,.727)
    train(p)
    # The left hand is always free for the two-finger declaration.
    # A second lining travels with that wrist wherever it goes.
    x=-SHOULDER
    cuff=p.fore[-1].joint('linen_cuff_l',x,15.261,-.178)
    for j,(mat,dx,y,z,w) in enumerate(((SHADE,-1.103,5.282,1.993,5.816),(C,-.667,6.173,.412,5.438),
                                       (LINEN,.183,8.239,-.833,3.849))):
        cut(cuff,mat,R(y,w,1.328,.219,x+dx,z+1.917,-.518),
            R(14.773,2.479 if mat!=LINEN else 1.827,1.385,.253,x+.023,z+.643,-.087))
    strip(cuff,'pale',(x-.548,14.66,-.798),(x+.128,8.144,.648),.518,.466)
    strip(cuff,M,(x-1.627,9.211,.354),(x+2.038,7.269,.323),.307,.418)
    strip(cuff,M,(x+1.327,14.638,-.389),(x+2.086,7.203,.416),.266,.361)
    p.motion.append(('linen_cuff_l',(3.17,3.58,2.91),.32))
    for s,_ in SIDES:
        a=p.rig.joints['hanging_'+str(s)]
        cut(a,C,R(8.18 if s>0 else 7.631,6.356,1.584,.326,10.749*s,1.363,-.386*s),
            R(20.837,2.446,1.254,.263,4.742*s,-.046),north='sidefold')
        strip(a,RIM,(7.802*s,9.321,.881),(13.89*s,6.997,.831),.296,.424)
        for t in range(2):
            x1=(3.177+1.094*t)*s
            x2=(11.413+1.587*t)*s
            silk_stream(p,p.cape,'tippet_'+str(s)+'_'+str(t),[(x1,21.69,1.881),
                (s*(6.49+1.423*t),18.156,1.721),(x2*.923,12.316+t*.641,1.317),
                (x2*1.121,9.517+t*1.217,.571),(x2*1.178,8.116+t*1.179,1.112),
                (x2*1.029,6.451+t*1.142,1.923)],C if t==0 else SHADE,.93,.611,(5,3.91,6.127))
    blade(p,True)
    fingers(p,True)
    fist(p,1,1.034)
