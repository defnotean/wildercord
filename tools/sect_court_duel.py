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


def enamel(p):
    """Gold tongues in a narrow channel, mirrored on the two faces."""
    chart=(
        '.....','..2..','..2..','..3..','..3..','.33..','.32..',
        '.32.3','.2232','.232.','..2..','..2..','.....','.....',
        '....3','...33','..32.','.33..','.2..2','.2.32','.232.',
        '..2..','..22.','.2.2.','.22..','..2..','.....','.....',
        '..3..','..3..','.33..','332..','2.2.3','2..32','.232.',
        '..2..','.....','.....','...3.','..3..','..2..','..2..',
        '.32..','.2.33','2223.','..2..','..2..','.....','.....',
        '....3','...3.','..3..','.3...','32..3','.323.','..2..',
        '..2..','..2..','.22..','...2.','....2','.....','.....')
    def flame(x,y):
        k=chart[y][x]
        return (M,int(k)) if k!='.' else (C,2 if x or y%9 else 1)
    p.rig.texture('court_enamel',5,len(chart),flame)


def blade(p,royal):
    if royal:enamel(p)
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
    w=1.431 if royal else 1.472
    cut(a,'steel',R(start,w,.532,.157,x,z),R(edge,w*.93,.421,.131,x,z))
    cut(a,'steel',R(edge,w*.93,.421,.131,x,z),R(tip,.082,.126,.027,x,z))
    for s,_ in SIDES:
        a.beam('sun' if royal else 'white',(x+s*w*.457,start,z),(x+s*w*.438,edge,z),.141,.238)
        a.beam('sun' if royal else 'white',(x+s*w*.438,edge,z),(x,tip,z),.126,.182)
    for t,_ in SIDES:
        def inset(y,width):
            return R(y,width,.156,.038,x,z+t*(.259-.066*(y-start)/(tip-start)))
        cut(a,M if royal else 'iron',inset(start,1.113 if royal else .93),inset(edge,.827 if royal else .71))
        cut(a,M if royal else 'iron',inset(edge,.827 if royal else .71),inset(tip-.31,.089))
        if royal:
            strip(a,C,(x,start+.371,z+t*.347),(x,edge-.431,z+t*.278),.798,.126,
                  end=(.502,.119),north='court_enamel',south='court_enamel')
        else:
            strip(a,'steel',(x,start+.371,z+t*.353),(x,edge-.22,z+t*.289),.394,.086,end=(.296,.09))


def fingers(p,royal):
    a=p.rig.joints['hand_left']
    x=-SHOULDER
    y=PALM
    bevel(a,'skin',x,y,-.17,1.56 if royal else 1.721,1.49 if royal else 1.626,.968)
    for k in range(4):
        u=x+(k-1.5)*.377
        b=a.joint('digit_'+str(k),u,y-.534,-.152)
        length=(1.829,2.226,2.143,1.669)[k]
        if royal:length=(1.062,1.181,1.94,1.827)[k]
        angle=.036 if royal else (k-1.5)*.063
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
        strip(a,'skin',(x+.591,y+.249,-.243),(x+1.284,y-.579,-.663),.512,.577)
        strip(a,'skin',(x+1.284,y-.579,-.663),(x+1.723,y-1.168,-.631),.431,.431)


def heraldry(p):
    """The short-coat emblem sits across the upper arm. The two
    panels are woven to face one another over the breastbone."""
    plume=(
        '                   ',
        '        3          ',
        '        43         ',
        '         43    3   ',
        '    3    443  33   ',
        '     43   43332    ',
        '     443   332  3  ',
        '      443 322 33   ',
        '   3   44422333    ',
        '    43   43332     ',
        '     443  322   3  ',
        '       444222333   ',
        '    3     2222     ',
        '    433  32 233    ',
        '     34332    33   ',
        '      332 3    3   ',
        '      22 43        ',
        '     32 33    3    ',
        '    43 332   33    ',
        '    3333223332     ',
        '     232 222       ',
        '    33             ',
        '   3               ',
        '                   ')
    def thread(x,y):
        k=plume[y][x]
        if k!=' ':return M,int(k)
        if x and y and plume[y-1][x-1]!=' ':return 'shadowgold',1
        return C,1 if x<2 or y<2 else 3 if x>=15 else 2
    p.rig.texture('turning_wing',19,24,thread)
    p.rig.texture('returning_wing',19,24,lambda x,y:thread(18-x,y))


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
    # The embroidered shoulder guard rises with the arm. Its folded
    # underside clears the elbow even with the sword arm horizontal.
    a=p.arms[s]
    cut(a,SHADE,R(18.964,4.374,4.571,.73,x,.217,-.13*s),
        R(24.124,3.237,3.911,.741,x,.159,.043*s))
    cut(a,C,R(19.169,4.456,.612,.123,x-.16*s,-2.067,-.27*s),
        R(24.206,3.384,.479,.099,x-.171*s,-1.963,.056*s),
        north='turning_wing' if s<0 else 'returning_wing')
    cut(a,SHADE,R(20.058,.89,3.17,.194,x+1.829*s,-.041,-.236*s),
        R(23.672,.472,2.311,.107,x+1.538*s,-.047,-.193*s))
    # The return folds down to a pointed corner on the inside elbow.
    cut(a,SHADE,R(20.454,1.334,.566,.116,x-2.149*s,-1.911,-.371*s),
        R(23.923,.642,.456,.096,x-1.569*s,-1.941,.084*s))
    strip(a,M,(x-1.81*s,24.124,-2.072),(x-2.611*s,20.698,-2.218),
          .294,.407,end=(.382,.4),lap=.163)
    strip(a,M,(x-2.611*s,20.698,-2.218),(x-1.787*s,19.687,-2.194),
          .372,.481,end=(.292,.36),lap=.181)
    strip(a,RIM,(x-1.871*s,23.916,-2.292),(x-2.454*s,20.957,-2.395),
          .144,.187,lap=.184)
    strip(a,F,(x+1.915*s,18.587,-2.204),(x-1.784*s,19.614,-2.242),
          .362,.331,lap=.146)
    strip(a,M,(x+.849*s,18.875,-2.297),(x-1.787*s,19.63,-2.333),
          .159,.231,lap=.137)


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
        cut(a,C,R(6.733+.317*s,1.526,.422,.087,2.391*s,-1.748),
            R(16.864,.947,.437,.11,.973*s,-2.147))
    cut(a,LINEN,R(6.636,4.523,.589,.132,.633,-3.002,-.069),
        R(16.966,2.177,.511,.129,-.623,-2.359),north='wraps')
    a.box(M,.625,6.873,-3.349,4.602,.461,.237,rz=-4,north='braid')
    for s,_ in SIDES:
        a.box(M,.625+s*2.011,7.299-.116*s,-3.339,.296,1.173,.275)
        a.box(M,.625+s*1.629,7.754-.097*s,-3.352,.941,.291,.239)
        a.box(M,.625+s*1.288,7.557-.08*s,-3.373,.211,.643,.178)
        a.box('pale',.625+s*1.642,7.411-.09*s,-3.314,.491,.416,.127)
    drop(p,p.trim,'white_knot',1.241,17.441,-3.792,6.527,LINEN,1.46)
    # Room to flare beyond the front thigh in the low stance. Anchor
    # the loose end at the belt so it does not turn into a trouser cuff.
    cut(p.skirt,C,R(10.817,6.418,1.253,.264,9.491,-.925,-.419),
        R(16.257,3.207,.862,.169,3.148,-1.941,-.356),north='sidefold')
    strip(p.skirt,F,(11.964,9.332,-1.117),(3.632,16.191,-2.31),.77,.678)
    strip(p.skirt,M,(12.527,9.36,-1.461),(6.429,11.897,-1.541),.359,.381)
    silk_stream(p,p.skirt,'half_sash',[(2.981,17.718,.514),(5.14,14.577,.783),(9.56,11.848,1.192),
                (12.756,9.297,.98),(13.719,7.811,.647)],C,.956,.633,(5.68,3.419,3.17))


def field(p):
    heraldry(p)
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
    # The outer silk cuts across the pale under-sleeve on the way
    # down. Pin the three folds together along the wrist. The outermost
    # two peel apart to leave a V-shaped view of the lining.
    cut(cuff,SHADE,R(5.991,5.446,1.246,.249,x-.961,3.806,-.701),
        R(15.031,2.772,1.233,.257,x-.221,1.619,-.083))
    cut(cuff,C,R(6.746,5.139,1.337,.264,x-.736,2.141,-.641),
        R(15.136,2.182,1.421,.241,x-.082,.923,-.127))
    cut(cuff,LINEN,R(8.093,3.036,1.231,.209,x+.181,.862,-.572),
        R(15.29,1.862,1.227,.22,x+.035,-.068,-.072),north='wraps')
    cut(cuff,'pale',R(8.686,.677,.424,.094,x+.128,.157,-.427),
        R(15.266,.342,.292,.063,x-.198,-.829,-.104))
    cut(cuff,C,R(7.772,1.271,1.373,.263,x-1.836,.324,-.422),
        R(15.032,.807,1.359,.141,x-.844,-.664,-.061),north='sidefold')
    cut(cuff,SHADE,R(7.136,.697,1.215,.161,x+1.958,.673,-.534),
        R(14.964,.721,.739,.151,x+1.038,-.891,-.184))
    strip(cuff,M,(x-1.26,8.856,.004),(x+1.499,7.213,-.017),
          .233,.341,end=(.319,.217))
    strip(cuff,M,(x+1.038,14.72,-1.213),(x+1.704,7.151,-.091),
          .196,.291,end=(.267,.314))
    strip(cuff,M,(x-.756,14.831,-1.339),(x-1.306,8.756,-.234),
          .173,.198,end=(.207,.286))
    strip(cuff,F,(x-1.373,8.681,-.196),(x-2.086,7.842,-.161),
          .278,.231,end=(.34,.352))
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
