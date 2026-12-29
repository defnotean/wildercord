"""The instructor keeps his blade sheathed. The elder carries a flame
without touching it. Their equipment is secured to the back and to
the open palm respectively, leaving the shared action rig free.
"""
from rig_art import SIDES
from carving import ring as R, bevel, cut, strip, bands
from sect_art import Y, C, M, F
from folk_art import HAND
from sect_anatomy import SHOULDER, PALM, set_pose, stand
from sect_court_stitch import (LINEN, RIM, DARK, SHADE, lozenge, plume, drop, boots,
                               trousers, fist, doublet)
from sect_court_heads import silk_stream
from sect_court_pose import carry, matrix, local


def harness(p):
    a=p.pack
    # A heavy wooden scabbard passes through the suspension at the
    # back of the shoulder. Two bright rings divide its leather mouth.
    def point(t):return (5.087+(.465 if t>0 else .507)*t,24.584+.922*t,3.914-.157*t)
    strip(a,DARK,point(-21.41),point(.21),2.011,1.364)
    strip(a,SHADE,point(-20.4),point(-19.69),2.116,1.529)
    strip(a,M,point(-21.454),point(-20.47),2.147,1.549)
    strip(a,M,point(-1.134),point(.119),2.256,1.76)
    strip(a,'brogue',point(.039),point(5.77),1.339,1.308)
    for k in range(7):
        strip(a,'leather' if k%2 else 'felt',point(.137+k*.737),point(.839+k*.737),1.429,1.397)
    a.box(M,5.069,24.419,4.336,6.511,.664,1.991,rz=-28)
    a.box(RIM,5.009,24.388,3.279,6.563,.237,.651,rz=-28)
    strip(a,M,point(5.219),point(6.407),2.142,1.991)
    lozenge(a,7.817,29.887,1.944,1.017,DARK)
    strip(a,'leather',point(5.724),(8.596,29.617,2.853),.446,.721)
    drop(p,a,'pennon',8.596,29.617,2.853,7.329,C,1.38)
    for t in (-5.381,-13.087):
        strip(a,'leather',point(t-.719),point(t+.683),2.523,1.838)
        strip(a,'shadowgold',point(t-.149),point(t+.162),2.644,1.868)


def instructor(p):
    from sect_court_patinas import beard, plates, belt, tabard
    beard(p)
    harness(p)
    doublet(p,DARK,1.237,17.964)
    a=p.trim
    bevel(a,C,0,24.554,.243,5.139,1.201,4.117)
    for s,_ in SIDES:
        strip(a,SHADE,(1.961*s,25.223,-1.377),(-.74*s,22.098,-3.117),1.314,.861)
        strip(a,C,(2.51*s,25.016,-1.247),(-.218*s,21.729,-3.357),.604,.731)
        strip(a,'pale' if s>0 else M,(1.592*s,25.037,-1.733),(-.817*s,22.384,-3.462),.473,.414)
    bevel(a,SHADE,0,17.931,0,8.241,1.61,5.721)
    bevel(a,DARK,0,18.838,-.483,8.147,.654,5.627)
    a.box(M,-.113,17.951,-3.733,2.839,1.874,.831)
    a.box(DARK,-.113,17.951,-3.98,1.978,1.251,.362)
    a.box(RIM,-.113,17.951,-4.193,1.398,.779,.213,north='flame')
    for s,_ in SIDES:
        plates(p,s)
        trousers(p,s,1.163,flared=True)
        boots(p,s,1.171,tall=False)
        belt(p,s)
    tabard(p)
    from sect_court_teacher import head_fit
    head_fit(p)


def folded(p):
    from sect_court_teacher import speech_fit
    speech_fit(p)
    a=p.rig.clips['animation.instructor.idle']
    body=(-3.79,28.371,-.411)
    spine=matrix(body)
    stand(a,14.376,17.63,-5.112)
    # The hips follow part of the turn. Keep the forward knee behind
    # the apron and the bracers facing the class.
    hips=(0,22.691,0)
    set_pose(a,'root',hips)
    set_pose(a,'body',local(matrix(hips),spine),(.61,1.017,.281),.11)
    set_pose(a,'head',(10.314,16.333,.313),(-1.79,3.68,.682),.29)
    set_pose(a,'hem',(-2,-1.663,-1),(1.142,1.436,.69),.28)
    carry(a,1,spine,(-1.938,22.012,-6.799),(1.276,-.791,-.476),(0,0,-111),breath=.31)
    carry(a,-1,spine,(-.823,20.776,-3.717),(-1.697,-.491,-1.198),(0,0,113),breath=.267)


def seal(p):
    """A free ember in a faceted cage over the left hand."""
    x=-HAND
    a=p.grip[-1].joint('kit_ember',x,Y,-.24)
    cy=Y+4.481
    z=-.487
    b=a.joint('pearl',x,cy,z)
    for n in (0,45):
        bands(b,[F,C,C],R(cy-2.094,.116,.136,.022,x,z),R(cy-.414,2.279,2.271,.396,x,z),
              R(cy+.464,2.283,2.267,.384,x,z),R(cy+2.252,.121,.111,.027,x,z),ry=n)
    for s,_ in SIDES:
        b.box(SHADE,x,cy,z+s*1.235,1.094,1.082,.234,rz=45)
        b.box(C,x,cy+.308,z+s*1.261,.748,.813,.251,rz=45)
        for side,_ in SIDES:
            strip(b,'fire',(x,cy+s*2.117,z),(x+1.378*side,cy,z),.144,.139)
            strip(b,'fire',(x,cy+s*2.117,z),(x,cy,z+1.387*side),.144,.139)
    for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
        # A narrow reflected flame in each face. The sharpest glint
        # travels from one facet to the next as the seal turns.
        strip(b,RIM,(x+dx*1.263,cy+.164,z+dz*1.263),
              (x+dx*.407,cy+1.68,z+dz*.407),.194,.196,end=(.052,.083))
    c=b.joint('orbit',x,cy,z)
    for n,(dx,dy,dz) in enumerate(((2,-.419,.632),(1.89,1.064,-.679),(.681,2.761,-.487),
                                   (-1.943,.136,.414),(-2.227,-.884,-.692),(-1.57,-1.48,.384))):
        c.box('fire',x+dx,cy+dy,z+dz,.323,.36,.341,rz=45)
        if n in (0,2,4):c.box(F,x+dx+.33,cy+dy-.34,z+dz,.44,.18,.162,rz=22)
    p.motion.append(('orbit',(12,46,18),.294))
    for side,_ in SIDES:
        q=[(x+2.374*side,cy+side*.587,z-.096),(x+2.312*side,cy+.981*side,z-.39),
           (x+1.315*side,cy+1.476*side,z-.672),(x+.978*side,cy+1.912*side,z-.586)]
        c.path('fire',q,.259,.227)
        strip(c,F,(x+side*2.144,cy+.726*side,z-.372),
              (x+side*1.496,cy+1.291*side,z-.66),.394,.329,end=(.267,.307))


def palm(p):
    a=p.rig.joints['hand_left']
    x=-SHOULDER
    y=PALM
    cut(a,'skin',R(y-.433,1.653,1.638,.353,x,-.239),R(y+.214,1.688,1.71,.417,x,-.236))
    for k in range(4):
        z=-.983+.479*k
        n=(.782,1.033,1.144,.902)[k]
        strip(a,'skin',(x-.612,y-.114,z),(x-.661-n,y+.153,z),.437,.44)
        strip(a,'skin',(x-.661-n,y+.149,z),(x-.954-n,y+.59,z),.397,.409)
    strip(a,'skin',(x+.411,y,-.779),(x+.043,y+.531,-1.361),.532,.468)


def trim_train(p):
    a=p.trim
    # A crossed, wine-coloured collar rises over the light shift.
    # Follow the two edges independently as they tuck into the sash.
    for s in (-1,1):
        strip(a,SHADE,(s*1.277,25.082,-1.316),(s*2.341,23.534,-2.366),
              1.163,.773,end=(1.233,.716),lap=.271)
        cut(a,C,R(20.087,1.676,.623,.148,-s*.547,-2.791),
            R(23.716,1.494,.607,.139,s*2.329,-2.271))
        strip(a,'shadowgold',(s*2.246,23.744,-2.619),(-s*.376,20.511,-3.092),
              .197,.252,end=(.291,.249),lap=.131)
        strip(a,DARK,(s*3.216,23.591,-2.341),(s*1.121,19.437,-2.724),
              1.221,.511,end=(.868,.449),lap=.193)
        p.mouth.box('lip',-.089+s*.365,27.059,-3.234,.216,.116,.168,rz=13*s)
    # Under the separate red tassels, a folded front panel carries the
    # stepped gold key. A gap beside it shows the inner ivory skirt.
    b=p.skirt
    cut(b,C,R(.934,4.877,.487,.097,-2.417,-5.366,.037),
        R(17.964,1.958,.427,.083,-.916,-2.958),north='sidefold')
    strip(b,M,(-4.683,1.434,-5.602),(-1.833,17.511,-3.187),
          .353,.442,end=(.263,.371))
    strip(b,'shadowgold',(-.094,1.088,-5.543),(-.216,17.431,-3.116),
          .178,.362,end=(.234,.244))
    strip(b,M,(-4.748,1.206,-5.564),(-.194,1.009,-5.692),.284,.379)
    for s in (-1,1):
        corner=((-2.419+s*1.936,2.931,-5.533),(-2.419+s*1.826,2.312,-5.624),
                (-2.419+s*1.024,2.244,-5.642),(-2.419+s*1.077,1.758,-5.697))
        for p0,p1 in zip(corner,corner[1:]):
            strip(b,M,p0,p1,.307,.361)
    lozenge(b,-2.416,2.651,-5.542,.847,SHADE)
    # A long narrow pendant rises to a two-pronged clasp, with one
    # bright joint working against the direction of the outer silk.
    for k,(y,z,size) in enumerate(((18.023,-3.367,1.181),(16.723,-3.821,1.123),(9.466,-5.419,1.243))):
        lozenge(a,-.661,y,z,size,C)
        for s,_ in SIDES:
            plume(a,(-.61+s*.346,y+.199,z),(-.618+s*1.617,y+.988,z+.251),.426)
    drop(p,a,'belt_fire',-.644,16.679,-3.955,5.278,C)
    drop(p,a,'long_knot',-.68,9.466,-5.921,5.682,M)
    strip(a,M,(-.651,9.498,-5.459),(-.61,13.17,-4.45),.26,.302)
    for s,_ in SIDES:
        b=p.skirt
        cut(b,DARK,R(.389,4.517,4.146,.826,11.78*s,.369),
            R(16.731,1.481,2.322,.296,2.733*s,.537))
        strip(b,M,(s*13.774,.488,-1.536),(s*3.256,16.514,-1.967),.526,.536)
        strip(b,RIM,(s*13.774,.657,-1.836),(s*10.083,.657,-1.796),.386,.637)


def elder(p):
    from sect_court_duel import long_sleeve, drape, train
    from sect_court_heirlooms import silver_hair
    silver_hair(p)
    doublet(p,SHADE,.964,18.847,inner=True)
    for s,_ in SIDES:
        long_sleeve(p,s,True)
        # Turn the lowest vanes around a second, rounded brooch.
        for k in range(2):
            z=-3.024+.18*k
            strip(p.body,'shadowgold',(s*3.437,23.071,z),(s*5.273,23.161+.592*k,z),
                  .626,.437,end=(.711,.536))
            strip(p.body,RIM,(s*5.182,23.257+.571*k,z-.081),
                  (s*(6.813+.411*k),23.597+1.199*k,z+.067),
                  .551,.487,end=(.228,.199))
        lozenge(p.body,s*3.748,23.16,-3.293,1.091,C)
        strip(p.trim,LINEN,(s*.633,24.961,-1.396),(s*2.338,23.618,-1.882),.386,.554)
        drape(p,s,True)
        boots(p,s,.871)
        trousers(p,s,.896)
    train(p,True)
    trim_train(p)
    # The outer robe has two crimson revers above the near-black
    # lining. Their cut follows the two pleats framing the train.
    for s,_ in SIDES:
        cut(p.skirt,C,R(3.676,3.553,1.408,.278,s*11.981,-.609,.392*s),
            R(14.497,1.724,1.392,.291,s*3.637,-1.616,.173*s),north='sidefold')
        cut(p.cape,SHADE,R(3.024,5.814,1.939,.421,s*10.971,3.977,.609*s),
            R(23.857,2.493,2.471,.464,s*3.557,1.826))
        cut(p.cape,C,R(6.346,5.617,1.142,.234,s*11.374,2.473,.493*s),
            R(23.816,2.073,1.83,.298,s*3.781,.672))
        strip(p.trim,DARK,(s*2.736,24.682,-1.818),(s*1.537,19.338,-2.082),1.041,.973)
        strip(p.trim,'shadowgold',(s*2.592,24.117,-2.369),(s*1.157,19.347,-2.556),.271,.43)
    # The crimson sash continues to the far side of her body before
    # turning twice around the free sleeve, separated from the train.
    silk_stream(p,p.body,'elder_sash',[(2.617,23.821,-1.203),(6.319,22.107,-1.693),
                (10.128,20.391,-1.176),(13.948,18.071,.612),(15.144,15.416,1.632),
                (14.361,13.612,1.979)],C,1.166,.773,(5.31,4.36,7.113))
    silk_stream(p,p.body,'elder_ribbon',[(-3.323,22.849,.381),(-7.948,21.386,.714),
                (-11.453,20.111,1.61),(-14.28,17.731,3.144),(-14.937,13.374,4.291),
                (-12.611,11.567,4.694),(-12.761,9.141,4.72)],C,1.019,.848,(4.7,6.41,7.108))
    # Weighty parchment-coloured lining, red inner skin and the dark
    # brocade over the nearer sleeve. Keep the opening visibly hollow.
    sleeve=p.rig.joints['hanging_1']
    cut(sleeve,DARK,R(12.429,7.017,.537,.126,7.892,-.131,.223),
        R(21.15,3.369,.421,.102,4.416,-.99))
    cut(sleeve,C,R(10.682,7.041,.679,.139,8.451,.258,.214),
        R(12.997,6.638,.628,.131,7.726,.161))
    cut(sleeve,DARK,R(12.313,6.992,.492,.099,7.934,-.742,-.103),
        R(17.218,5.398,.47,.107,5.781,-1.091),north='duskbird')
    strip(sleeve,M,(4.384,12.688,-.946),(11.543,11.991,-.986),.312,.47)
    cut(sleeve,LINEN,R(8.132,7.461,1.186,.214,9.826,-.218,.475),
        R(12.668,7.029,.961,.211,7.818,-.494))
    cut(sleeve,C,R(10.376,7.673,.843,.191,8.799,-.583,.234),
        R(12.818,7.06,.682,.133,7.684,-.546))
    strip(sleeve,'pale',(6.129,6.388,-.417),(13.447,9.839,-.917),.426,.537)
    silk_stream(p,p.body,'sleeve_tie',[(3.416,23.711,-1.611),(6.359,22.164,-1.011),
           (9.807,21.433,1.25),(11.897,19.216,2.39),(13.127,17.513,2.618)],
           C,.396,.532,(5.376,6.612,4.789))
    fist(p,1,.96)
    palm(p)
    seal(p)
    fringe=p.fore[-1].joint('linen_cuff',-SHOULDER,PALM+1.016,-.211)
    for j,(cloth,dx,dy,z) in enumerate(((SHADE,2.36,1.417,.976),(C,1.71,2.207,.131),
                                        (DARK,1.891,3.472,-.417),(LINEN,1.466,4.314,-.969))):
        cut(fringe,cloth,R(dy,3.796,1.477,.278,-SHOULDER+dx,z+1.74,-.427),
            R(PALM+1.426,1.997,1.276,.241,-SHOULDER,z,-.386))
    # A dark band crosses the folded linen and reveals the red
    # facing beneath it on the inside and the trailing edge.
    cut(fringe,C,R(4.89,1.727,1.41,.264,-SHOULDER+3.941,.748,-.327),
        R(PALM+1.277,.909,.717,.166,-SHOULDER+.916,-.413))
    strip(fringe,'pale',(-SHOULDER+2.311,3.868,.327),(-SHOULDER-.273,14.797,-1.87),.524,.453)
    strip(fringe,DARK,(-SHOULDER+3.124,3.739,.143),(-SHOULDER+.541,14.297,-1.499),.609,.617)
    strip(fringe,M,(-SHOULDER+.117,4.904,.217),(-SHOULDER-1.068,14.901,-1.512),.262,.312)
    strip(fringe,M,(-SHOULDER+.091,5.014,.217),(-SHOULDER+3.476,3.617,.618),.283,.463)
    # The folded-back linen turns twice at the opening. Only the
    # rolled outer seam covers the back of the raised hand.
    x=-SHOULDER
    cut(fringe,C,R(3.713,.883,.862,.198,x-.653,.772,-.123),
        R(14.898,.739,.779,.157,x-1.036,-1.14,-.191))
    cut(fringe,LINEN,R(3.625,.578,.877,.123,x+.14,.569,-.113),
        R(14.988,.611,.716,.142,x-.451,-1.222))
    strip(fringe,'pale',(x-.643,14.416,-1.551),(x+.183,3.827,.151),
          .231,.217,end=(.357,.289))
    strip(fringe,M,(x+.141,4.219,.289),(x+3.446,2.986,.696),.223,.284)
    p.motion.append(('linen_cuff',(3,4.23,3.33),.71))


def invocation(p):
    for name in ('scold','sorry'):
        # Lift the side of the train with the forward shoulder.
        p.rig.clips['animation.elder.'+name].move('hem',{0:(0,.134,0)})
    a=p.rig.clips['animation.elder.idle']
    # Only the sunward facet rolls into view. The tall axis stays
    # over the open palm instead of rolling along with the orbit.
    for frame in a.tracks['pearl']['rotation'].values():
        frame[0],frame[2]=2.363,-1.641
    body=(4.793,22.777,.617)
    spine=matrix(body)
    stand(a,4.21,8,2)
    set_pose(a,'body',body,(.59,1.23,.518),.124)
    set_pose(a,'head',(14.433,19.11,-3.612),(-1.261,2.79,.652),.287)
    set_pose(a,'hem',(-4,-10,-2.51),(.32,1.266,.291),.263)
    set_pose(a,'cape',(-8,-7,-2.1),(2.619,3.218,1.276),.31)
    right,_=carry(a,1,spine,(7.743,15.056,2.168),(.47,-.18,.53),(0,-16,12),breath=.32)
    left,fore=carry(a,-1,spine,(-8.016,25.987,-4.122),(-.68,-1,.18),(0,0,1),breath=.214)
    set_pose(a,'linen_cuff',local(fore,matrix((4,-11,-12.8))),(.797,.842,.88),.28)
    for s,upper,rot in ((1,right,(3,5,5)),(-1,left,(-7,13,17))):
        set_pose(a,'hanging_'+str(s),local(upper,matrix(rot)),(1.518,1.93,1.51),.174*s)
