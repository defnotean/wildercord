"""The instructor keeps his blade sheathed. The elder carries a flame
without touching it. Their equipment is secured to the back and to
the open palm respectively, leaving the shared action rig free.
"""
from rig_art import SIDES
from carving import ring as R, bevel, cut, strip, bands
from sect_art import Y, C, M, F
from folk_art import HAND
from sect_anatomy import SHOULDER, PALM, HIP, set_pose, stand
from sect_court_stitch import (LINEN, RIM, DARK, SHADE, lozenge, plume, drop, boots,
                               trousers, bare_arm, fist, doublet)
from sect_court_heads import lock, silk_stream, wing, sweep
from sect_court_pose import carry, matrix, local


def marshal(p):
    h=p.head
    a=p.hair
    # Widow's peak. Tight, backward-combed temples behind the loose
    # sideburn. The diagonal scar is visible between beard and brow.
    for s,_ in SIDES:
        lock(a,s*2.304,31.589,-2.448,1.595,3.541,2.172,52*s,2)
        lock(a,s*3.388,30.128,-2.212,1.11,2.418,2.033,21*s,8)
        lock(a,s*3.644,29.476,-2.599,.777,3.179,1.505,-5*s,-5)
        lock(a,s*3.961,30.317,-.526,1.263,2.114,3.266,-9*s,11)
        lock(a,s*3.258,31.321,.612,1.496,2.276,3.897,9*s,35)
        h.box('locks',s*2.384,27.083,2.952,2.115,3.138,1.493,rz=s*16)
    lock(a,.538,31.663,-2.995,1.291,2.928,1.266,31,17)
    lock(a,-.525,31.822,-2.956,1.613,2.785,1.661,-14,19)
    lock(a,-1.456,32.919,-1.433,1.519,2.482,3.31,-41,2)
    # Low red knot and windblown binding.
    for k,(x,y,z,w,d,bend) in enumerate((
            (.768,33.965,2.357,3.728,3.218,11),(.847,34.753,2.558,3.146,2.744,-6),
            (1.349,34.936,3.229,2.441,2.772,-8),(2.349,34.217,2.861,1.127,2.144,11))):
        lock(h,x,y,z,w,1.226,d,bend)
    bevel(h,C,1.677,34.241,1.469,4.624,.919,4.732,rz=-7)
    bevel(a,SHADE,2.581,34.177,-.051,2.55,.38,1.179,rz=11)
    silk_stream(p,h,'knot_tail',[(3.184,33.368,1.943),(4.791,31.718,2.493),
                (6.256,31.328,2.786)],C,.491,.318,(3.18,5.02,3.8))
    silk_stream(p,h,'knot_tip',[(2.041,33.435,2.537),(3.829,31.21,2.788),
                (4.952,30.177,2.638)],SHADE,.442,.411,(5.118,3.225,5.836))
    a=p.face
    for s,_ in SIDES:
        a.box('locks',s*3.371,27.472,-2.682,.703,3.353,1.153,rz=-s*4)
        a.box('raven_trim',s*2.822,26.178,-2.692,1.738,.652,1.45,rz=-s*12)
        a.box('raven_trim',s*2.115,26.317,-3.029,1.779,.71,.854,rz=s*3)
        a.box('locks',s*.719,27.559,-3.484,1.739,.432,.416,rz=-s*9)
        a.box('raven_trim',s*1.497,26.883,-3.562,.627,1.36,.649,rz=s*9)
        a.box('locks',s*1.119,26.059,-3.536,1.267,.931,.876,rz=-s*6)
    a.box('raven_trim',0,25.882,-3.571,1.624,1.11,1.066)
    a.box('locks',-.139,26.128,-3.945,.961,.966,.558)
    a.box('blush',1.953,27.806,-3.381,.288,1.601,.241,rz=-31)
    a.box('lip',2.177,27.53,-3.476,.163,.54,.152,rz=-30)
    a.box('blush',1.746,28.182,-3.594,.592,.156,.194,rz=17)
    a.box('blush',.082,30.108,-3.294,.168,.873,.163,rz=17)
    a.box('blush',-.101,30.126,-3.288,.14,.713,.129,rz=-14)


def harness(p):
    a=p.pack
    # A heavy wooden scabbard passes through the suspension at the
    # back of the shoulder. Two bright rings divide its leather mouth.
    def point(t):return (5.783+.583*t,24.577+.891*t,3.624)
    strip(a,DARK,point(-21.41),point(.21),2.011,1.364)
    strip(a,SHADE,point(-20.4),point(-19.69),2.116,1.529)
    strip(a,M,point(-21.454),point(-20.47),2.147,1.549)
    strip(a,M,point(-1.134),point(.119),2.256,1.76)
    strip(a,'brogue',point(.039),point(6.59),1.326,1.291)
    for k in range(7):
        strip(a,'leather' if k%2 else 'felt',point(.413+k*.802),point(1.094+k*.802),1.421,1.354)
    a.box(M,5.467,24.092,4.116,6.391,.664,1.991,rz=-29)
    a.box(RIM,5.509,24.311,3.226,6.449,.237,.651,rz=-29)
    strip(a,M,point(5.942),point(7.042),1.922,1.794)
    lozenge(a,9.671,30.346,2.773,.817,DARK)
    drop(p,a,'pennon',10.269,30.254,3.811,8.261,C,1.38)


def plates(p,s):
    a=p.body
    # Each shoulder has a raised lip, a stepped border and a return
    # around the back. Two lower scales travel with the upper arm.
    x=5.681*s
    for idx,(y,w,d) in enumerate(((24.579,4.133,5.488),(23.721,4.774,6.027),(22.583,5.102,6.092))):
        q=x+idx*.37*s
        cut(a,DARK,R(y-.724,w,d,.854,q,-.611,-s*.42),
            R(y+.39,w-.733,d-.672,.731,q-.19*s,-.542,-s*.32))
        a.box(M if idx==2 else 'shadowgold',q,y-.539,-d*.49-.712,w,.413,.324,rz=-s*21)
    for j in range(4):
        a.box(M,x+s*(j-1.48)*.898,24.169-.31*j,-3.578,.783,.581,.333,
              rz=-s*17)
    a.box(M,x+.42*s,23.651,-3.729,.491,1.469,.233,rz=-s*19)
    a.box(RIM,x+.549*s,23.218,-3.826,.977,.382,.203,rz=-s*19)
    strip(a,SHADE,(x-1.902*s,25.114,-2.142),(x-1.463*s,22.803,-2.737),.659,.696)
    x=s*SHOULDER
    a=p.arms[s]
    bands(a,C,R(19.882,4.813,5.055,.861,x,-.062),R(22.109,4.257,4.975,.899,x,.086),
          R(24.264,3.021,4.157,.731,x,.147))
    cut(a,SHADE,R(19.686,4.956,5.149,.928,x,.046),R(20.679,4.939,5.37,.91,x,.024))
    cut(a,'skin',R(17.844,3.556,3.596,.749,x,.074),
        R(20.535,4.093,4.166,.881,x,-.069))
    a=p.fore[s]
    bands(a,'skin',R(14.819,2.531,2.841,.539,x,-.197),R(17.994,3.546,3.583,.739,x,.022),
          R(19.141,3.242,3.224,.66,x,.071))
    cut(a,DARK,R(13.928,2.996,3.149,.549,x,-.13),R(16.331,3.599,3.65,.699,x,.02))
    for k,d in enumerate((3.205,3.56)):
        bevel(a,M,x,14.282+1.84*k,-.053,d,.421,d+.128,corner=.215)
        bevel(a,'brogue',x,14.475+1.841*k,-.053,d+.119,.176,d+.15)
    fist(p,s,1.159)
    a=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bevel(a,DARK,x,PALM,-.238,2.951,2.65,2.916)
    bevel(a,M,x,PALM-.82,-.273,2.988,.464,3.023)


def instructor(p):
    marshal(p)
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
        trousers(p,s,1.464,flared=True)
        boots(p,s,1.22,tall=False)
        a=p.skirt
        x=s*4.16
        cut(a,C,R(10.368,5.63,5.256,.649,x,0,-s*.103),
            R(18.791,2.811,4.943,.509,x*.567,.109),north='sidefold')
        cut(a,DARK,R(13.788,5.846,5.797,.797,x,.072,-s*.287),
            R(18.091,3.078,5.119,.679,x*.517,.085))
        a.box(M,x,13.96,-2.784,5.928,.483,.391,rz=-s*16)
        for j in range(3):
            a.box('shadowgold',x-s*(2.427-.86*j),14.808-.47*j,-2.899,.866,.421,.374)
        a.box(M,s*2.463,16.89,-2.944,1.294,1.896,.478)
        a.box('leather',s*2.463,16.923,-3.228,.698,1.271,.331)
        a=p.legs[s]
        # Short crimson underskirt steps out between the back folds.
        cut(a,C,R(9.826,3.154,.74,.133,s*3.174,-4.291,-.169*s),
            R(16.483,2.716,.716,.131,s*2.193,-2.938),north='sidefold')
        cut(a,DARK,R(13.962,4.014,.681,.138,s*3.781,-3.581,-.281*s),
            R(17.11,3.859,.654,.132,s*2.292,-2.894))
        strip(a,'shadowgold',(s*5.796,13.391,-3.967),(s*1.734,14.533,-3.967),.42,.457)
        a.box('shadowgold',s*3.791,5.582,-2.363,4.249,.887,3.677)
        a.box(M,s*3.418,5.713,-3.978,3.934,.493,.257)
        for j in range(3):
            a.box(M,s*(4.78-.978*j),6.247+.433*j,-4.263,1.068,.462,.237)
            a.box('shadowgold',s*(4.506-.978*j),6.427+.433*j,-4.131,.44,1.141,.388)
    a=p.skirt
    cut(a,SHADE,R(6.567,5.188,1.123,.186,.93,-4.423),
        R(17.036,3.224,1.014,.128,.372,-2.793),north='sidefold')
    cut(a,M,R(8.123,4.32,.648,.113,-.682,-4.764),R(17.331,3.39,.498,.099,-.44,-2.992))
    cut(a,C,R(8.764,3.782,.42,.127,-.682,-5.144),
        R(17.267,3.114,.421,.086,-.44,-3.453),north='bird')
    for k,w in enumerate((4.367,3.16,1.724)):
        a.box(M,-.682,8.783-.473*k,-5.124,w,.54,.381,north='braid')
    for s,_ in SIDES:
        a.box(M,-.682+1.421*s,9.28,-5.232,.59,1.336,.409)
    a=p.cape
    for s,_ in SIDES:
        cut(a,DARK,R(10.133,6.521,1.641,.283,s*4.114,4.58,-.34*s),
            R(24.121,5.362,1.844,.369,s*2.682,1.969))


def folded(p):
    a=p.rig.clips['animation.instructor.idle']
    body=(-2,12,.23)
    spine=matrix(body)
    stand(a,14.94,19,-5)
    set_pose(a,'body',body,(.61,1.017,.281),.11)
    set_pose(a,'head',(11.736,17,.373),(-1.79,3.68,.682),.29)
    set_pose(a,'hem',(-2,-6,-1),(1.142,1.436,.69),.28)
    carry(a,1,spine,(.941,22.278,-6.647),(1.61,-.574,-.539),(0,0,-111),breath=.31)
    carry(a,-1,spine,(-.837,21.38,-4.138),(-1.812,-.74,-.521),(0,0,113),breath=.267)


def silver_hair(p):
    sweep(p,17)
    h=p.head
    a=p.hair
    # A split coronet, scrolls behind each ear and a long bronze pin.
    bevel(h,DARK,1.324,33.227,1.976,3.73,1.961,3.854)
    bevel(a,M,1.224,33.391,.387,3.941,.74,1.035,rz=-14)
    lozenge(a,1.266,33.892,-.176,1.134,C)
    for k in range(3):
        plume(a,(1.267+k*.516,33.897,.217),(2.017+k*.976,35.619-k*.117,.114),.738)
    wing(a,2.097,32.905,.026,1,1.017)
    strip(a,M,(.5,32.853,.136),(9.874,31.569,-1.673),.219,.352)
    for k,x in enumerate((9.694,8.276)):
        lozenge(a,x,31.598+k*.14,-1.578,.581,C)
        drop(p,h,'pin_'+str(k),x,31.504+k*.16,-1.547,3.551-.573*k,C if k==0 else M)
    # Overlapping streams, carried at different depths and different
    # rhythms to give the falling mass a pale edge from either side.
    b=h.joint('fall',0,31.836,3.532)
    for k in range(5):
        y=32-k*.279
        x=(k-2)*1.35
        end=5.167+2.373*k
        z=3.632+1.061*(k%3)
        line=[(x,y,2.423),(x+.273,y-2.327,z),(x+1.15,y-5.324,z+.654),
              (x+3.862,y-8.219,z+1.529),(x+7.341,y-9.751-.519*k,z+2.334),
              (end-1.036,y-12.739-.474*k,z+3.436),(end+.374,y-15.463-.344*k,z+3.831),
              (end-.726,y-17.89-.338*k,z+3.67)]
        for n,(u,v) in enumerate(zip(line,line[1:])):
            w=2.611-.156*n
            b.beam('raven_trim' if k in (1,3) else 'locks',u,v,w,w+.486,lap=.454)
            b.beam('strand',(*u[:2],u[2]-.391*w),(*v[:2],v[2]-.391*w),w*.681,w*.472,lap=.397)
    # Soft intermediate folds join the long locks. Close the dark
    # negative space between the two windblown silver curls.
    for y,x,z,w in ((25.216,6.143,4.476,2.583),(23.911,9.48,5.264,2.197),
                    (21.556,12.514,6.182,1.827),(18.114,14.479,6.142,1.718)):
        lock(b,x,y,z,w,5.718,w+1.917,63-(25.216-y)*8,-6)
        lock(b,x+.671,y+.447,z-.874,w*.591,4.778,w,63-(25.216-y)*8,-6,ink='strand')
    p.motion.append(('fall',(4.16,5.37,6.17),.48))
    for k in (0,1):
        q=[(1.06,31.372-k*.617,2.871),(4.013,28.374,3.633),(5.368,26.38-k,3.858),
           (8.692,25.359-1.57*k,4.146),(11.924,25.084-2.11*k,4.687),
           (14.728,23.568-2.713*k,4.834),(15.591,21.51-2.931*k,5.621),
           (15.461,20.011-2.791*k,5.726)]
        a=silk_stream(p,b,'salt_'+str(k),q,'strand',1.209-.447*k,1.433-.621*k,
                      (5.86,3.74,3.93+1.35*k))
        a.box('locks',q[-1][0]+.361,q[-1][1]+.17,q[-1][2],.614,.738,1.076)


def seal(p):
    """A free ember in a faceted cage over the left hand."""
    x=-HAND
    a=p.grip[-1].joint('kit_ember',x,Y,-.24)
    cy=Y+4.634
    z=-.487
    b=a.joint('pearl',x,cy,z)
    for n in (0,45):
        bands(b,[F,C,C],R(cy-2.094,.116,.136,.022,x,z),R(cy-.491,1.918,1.917,.283,x,z),
              R(cy+.426,1.928,1.923,.284,x,z),R(cy+2.252,.121,.111,.027,x,z),ry=n)
    for s,_ in SIDES:
        b.box(SHADE,x,cy,z+s*1.088,.918,.918,.216,rz=45)
        b.box(C,x,cy+.308,z+s*1.101,.711,.711,.246,rz=45)
        for side,_ in SIDES:
            strip(b,'fire',(x,cy+s*2.117,z),(x+1.334*side,cy,z),.116,.139)
            strip(b,'fire',(x,cy+s*2.117,z),(x,cy,z+1.334*side),.131,.128)
    c=b.joint('orbit',x,cy,z)
    for n,(dx,dy,dz) in enumerate(((2,-.419,.632),(1.89,1.064,-.679),(.681,2.761,-.487),
                                   (-1.943,.136,.414),(-2.227,-.884,-.692),(-1.57,-1.48,.384))):
        c.box('fire',x+dx,cy+dy,z+dz,.323,.36,.341,rz=45)
        if n in (0,2,4):c.box(F,x+dx+.33,cy+dy-.34,z+dz,.44,.18,.162,rz=22)
    p.motion.append(('orbit',(12,46,18),.294))
    for side,_ in SIDES:
        q=[(x+2.374*side,cy+side*.587,z-.096),(x+2.312*side,cy+.981*side,z-.39),
           (x+1.315*side,cy+1.476*side,z-.672),(x+.978*side,cy+1.912*side,z-.586)]
        c.path('fire',q,.163,.172)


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
    # A long narrow pendant rises to a two-pronged clasp, with one
    # bright joint working against the direction of the outer silk.
    a=p.trim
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
    silver_hair(p)
    doublet(p,C,.964,18.847,inner=True)
    for s,_ in SIDES:
        long_sleeve(p,s,True)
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
    p.motion.append(('linen_cuff',(3,4.23,3.33),.71))


def invocation(p):
    a=p.rig.clips['animation.elder.idle']
    body=(4.171,17,2.5)
    spine=matrix(body)
    stand(a,4.21,8,2)
    set_pose(a,'body',body,(.59,1.23,.518),.124)
    set_pose(a,'head',(7.91,14,-2.47),(-1.261,2.79,.652),.287)
    set_pose(a,'hem',(-4,-10,-2.51),(.32,1.266,.291),.263)
    set_pose(a,'cape',(-8,-7,-2.1),(2.619,3.218,1.276),.31)
    right,_=carry(a,1,spine,(7.334,14.723,1.419),(.47,-.18,.53),(0,-16,12),breath=.32)
    left,fore=carry(a,-1,spine,(-11.031,25.994,-3.109),(-.326,-1,.237),(0,-5,-3),breath=.214)
    set_pose(a,'linen_cuff',local(fore,matrix((4,-12,-13))),(.797,.842,.88),.28)
    for s,upper,rot in ((1,right,(-3,4,0)),(-1,left,(-7,13,17))):
        set_pose(a,'hanging_'+str(s),local(upper,matrix(rot)),(1.518,1.93,1.51),.174*s)
