"""The lamplighter, hot spring hostess, and koi fisher at Sakura."""
from math import sin, cos, radians
from carving import ring as R, bevel, cut, strip, bands
from folk_troupe import line, ring, disc, flare, purse, chart, buckle
from folk_faces import profile, variation, parting, bun, whiskers, lock
from folk_manners import perform
from folk_shrine import A, F, J, wrap, fold, petals, pleats, drop, levels
from folk_wayhouse import rushes
from folk_reeds import basket, hat, bamboo, fish
from rig_art import SIDES, ZERO


def painted_lamp(p):
    a=p.grip[-1]
    strip(a,'tea',(-5.694,0,0),(22.468,0,0),.889,.967)
    for j,x in enumerate((-5.541,-3.193,5.427,14.621,20.279,22.16)):
        bevel(a,'bark' if j not in (0,5) else 'straw',x,0,0,.716,1.163,1.147)
    q=a.joint('lamp',20.293,0,0)
    x=20.293
    ring(q,'bark',x,-.516,0,.631,.291)
    strip(q,'bark',(x,-.723,0),(x,-2.278,0),.372,.476)
    for s in (-1,1):
        strip(q,'bark',(x,-2.273,0),(x+1.621*s,-3.603,0),.373,.428)
    disc(q,'bark',x,-3.709,0,4.893,.814)
    disc(q,'bark',x,-14.679,0,5.028,.883)
    disc(q,'night',x,-15.433,0,3.429,.669)
    lit=q.joint('lit_paper',x,-3.94,0)
    for s in (-1,1):
        for j in range(5):
            y=-9.147+(j+.5)*s
            w=9.197-max(0,j-2)*1.218
            disc(lit,'lantern' if j<4 else 'ochre',x,y,0,w,1.171)
            disc(lit,'ochre' if j<4 else 'carmine',x,y+.414*s,0,w+.113,.141)
    line(q,'strap',[(x-1.87,-13.733,-2.931),(x-.981,-11.68,-4.431),
                     (x+.307,-9.281,-4.631),(x+1.447,-6.433,-3.658)],.237,.284)
    for j in range(5):
        dx=(-1.182,.131,-1.427,1.021,2.004)[j]
        z=(-3.821,-4.554,-4.666,-4.773,-3.942)[j]
        petals(q,x+dx,-12.896+j*1.781,z,.664 if j%2==0 else .816,'carmine')


def lights(p):
    h=profile(p,7.184,shore=True,mouth='smile',iris='raven',brow=-8,chin=23.653,gaze=-.314,cheek=.318)
    d=p.hair_color
    parting(p,-1,drop=.237)
    bun(h,d,3.191,28.433,3.114,1.819)
    variation(p)
    # Three uneven tufts and stubble run out toward the jaw. Keep
    # exposed skin between them, like the small fork on his plate.
    for j in range(-2,3):
        x=j*.738
        y=24.014+.183*abs(j)
        strip(h,d,(x,24.493+(j+2)%2*.072,-3.181),
              (x+.147,y-.556+.134*(j%2),-3.716+.074*abs(j)),
              .557,.737,end=(.671-.116*abs(j),.588))
    for s,_ in SIDES:
        for j in range(2):
            bevel(h,d,s*(1.91+.361*j),24.538+j*.361,-2.953+.204*j,
                  .337,.596-j*.104,.426,rz=3*s)
        lock(h,d,[(s*2.596,30.336,-2.611),(s*3.883,29.227,-2.463),
                  (s*4.701,28.896,-1.964),(s*4.933,28.171,-1.393)],1.174,1.366,.653)
        lock(h,d,[(s*2.141,28.961,3.119),(s*3.167,26.191,3.287),
                  (s*4.276,25.547,3.149),(s*4.851,26.032,3.325)],1.891,1.977,.311)
    disc(h,'milk',.223,31.026,.612,8.419,2.731,8.394,rz=-8)
    disc(h,'milk',.527,32.322,.829,6.514,1.027,6.851,rz=-6)
    fold(h,3.877,28.237,1.434,.812,'milk')
    for s,_ in SIDES:
        for j in range(4):
            bevel(h,'indigo',s*(3.979-j*.286),31.031+.271*(j%2),-.937+j*1.522,
                  .486,.611,.667,rz=s*31,rx=19)
    bevel(h,'indigo',4.902,27.939,.806,.681,.983,.226,rz=33)
    bevel(h,'indigo',3.133,28.233,.628,.592,.604,.164,rz=51)
    for j in range(7):
        x=3.573-j*1.111
        y=30.983-.176*x
        z=-3.716+.061*x*x
        bevel(h,'indigo',x,y,z,.628,.734,.291,rz=34+j*9)
        bevel(h,'indigo',x+.397,y+.693,z+.022,.361,.371,.264,rz=49)
    wrap(p,A,F,slim=True,waist=15.579)
    p.trousers(F,stock='skin',shoe='tea',wrap=F,sandals=True,flare=1.253)
    # Cropped split trousers and a narrow overlapped inner robe.
    pleats(p,F,7.824,10.809,7.543,15.447)
    cut(p.body,'skin',R(20.742,.392,.61,.061,0,-2.617),
        R(23.572,3.416,1.631,.273,0,-1.629))
    strip(p.body,'flour',(-1.641,22.633,-2.271),(.874,16.284,-3.079),1.587,.859)
    strip(p.skirt,'chalk',(-.394,15.447,-3.814),(-.091,7.962,-4.366),.936,.709)
    strip(p.skirt,'flour',(-2.916,15.093,-3.456),(-3.979,6.734,-4.382),.759,.687)
    p.belt('night',15.667,8.317,6.707,2.294,None)
    fold(p.body,-1.896,15.658,-3.775,.742,'flour')
    b=p.body
    for s,_ in SIDES:
        p.sleeve(s,A,size=1.064)
        p.hand(s,style='flat' if s>0 else 'grasp')
        u=p.arms[s]
        cut(u,A,R(16.343,4.783,4.994,.94,p.x*s),R(22.616,3.241,4.127,.698,p.x*s))
        for j in range(3):
            k=4.771-j*.484
            bevel(u,'chalk',p.x*s,17.194+j*1.985,0,k,.697,k+.657,rz=-s*6)
        strip(b,F,(s*2.674,22.841,-2.139),(s*1.756,16.234,-2.986),1.118,.676)
        strip(p.skirt,A,(s*6.039,6.479,-1.246),(s*3.177,16.388,-1.694),
              3.543,3.821,end=(2.914,2.197))
        strip(p.skirt,F,(s*3.964,6.52,-3.189),(s*2.531,15.232,-2.843),1.331,.691)
        for j in range(3):
            strip(p.skirt,'chalk',(s*(4.75-j*.273),7.34+j*2.314,-3.274),
                  (s*(7.218-j*.636),7.734+j*2.299,-2.716),.693,.689)
        cut(p.shins[s],F,R(4.426,5.354,5.194,.894,p.hips*s,.268),
            R(9.793,4.596,4.743,.711,p.hips*s,-.069))
    purse(p.skirt,3.811,12.012,-4.111,3.493,4.521,'tea','straw',-9)
    for j in range(3):
        x=3.217+j*.933
        strip(p.skirt,'honey',(x,13.787,-4.437),(x-.381+j*.432,17.539+j*.581,-4.246),.451,.491)
        disc(p.skirt,'strap' if j!=1 else 'mist',x-.381+j*.432,17.736+j*.593,-4.235,.668,1.177)
    painted_lamp(p)
    a=perform(p,4.19,(7.386,12.893,-2.191,3,18,-6),(-7.487,22.897,-1.689,1,-21,12),
              body=(1,8,-1),look=(9,16,-4),free=1,pace=.97,speed=3.28,phase=.274,
              l={.14:(-7.636,23.804,-1.236,4,-21,8),.38:(-7.865,22.796,-1.272,2,-21,5),
                 .58:(-7.981,22.447,-1.234,-4,-22,4),.82:(-7.864,22.791,-1.383,3,-23,8)},
              r={.22:(7.443,16.146,-1.411,2,-20,13),.44:(10.127,16.207,1.561,-8,-44,64),
                 .63:(10.842,17.796,1.981,-7,-54,71),.81:(7.751,14.013,-1.719,0,31,8)},
              lean={.24:(0,-8,1),.542:(-3,-16,-3),.78:(-1,-12,-2)},
              watch={.22:(-16,-26,-6),.58:(-21,-38,11),.78:(-8,-41,5),.9:(5,2,1)})
    a.rot('lamp',{0:(0,0,-11),.19:(5,6,-8),.42:(6,-5,-1),.59:(7,3,-6),
                  .73:(-6,8,-4),.89:(-7,3,-8),1:(0,0,-11)})
    for clip in p.rig.clips.values():
        if clip is not a:clip.sway('lamp',(4.731,7.412,3.962),.111,(0,0,-11))
    return p


def towels(h):
    for j in range(3):
        y=1.453+j*1.679
        x=(j-1)*.337
        a=-3+j*4
        bevel(h,'milk',x,y,-.261,6.697-j*.184,1.836,4.119,rz=a)
        bevel(h,'white',x+.163,y-.177,-.434,6.951-j*.164,1.146,4.268,rz=a)
        bevel(h,'milk',x+.072,y+.114,-2.277,6.583-j*.235,1.233,.826,rz=a)
        petals(h,x-1.607,y+.081,-2.643,.561+j*.06)


def soak(p):
    h=profile(p,8.219,shore=True,mouth='laugh',age=True,brow=-12,squint=True,blush='blossom',
              chin=23.386,depth=3.566,cheek=1.034)
    d=p.hair_color
    bun(h,d,3.719,28.913,2.617,2.743,16)
    parting(p,1,drop=.081)
    for s,_ in SIDES:
        lock(h,d,[(s*2.324,30.613,-1.091),(s*3.829,29.761,-2.618),
                  (s*4.372,28.051,-1.769),(s*4.729,27.491,-1.16)],1.841,1.566,.713)
        lock(h,d,[(s*3.669,28.322,-1.021),(s*4.186,26.971,-.863),
                  (s*4.041,26.099,-.814),(s*3.517,25.246,-.191)],1.653,1.732,.599)
    variation(p)
    for j in range(3):
        x=4.467+j*.38
        petals(h,x,30.32-j*.697,-2.314,1.123-j*.086)
        if j>0:disc(h,'velvet',x,28.077-j*.377,-2.295,.581,1.51)
    bevel(h,'white',0,31.843,-.611,6.283,1.567,6.489,rz=6)
    bevel(h,'milk',0,32.466,-.56,6.623,1.113,6.441,rz=6)
    for j in range(5):
        x=(j-2)*1.115
        bevel(h,'milk',x,32.331+.077*x,-.572,1.411,1.407,6.702-.169*abs(x),
              rz=9-3*j,rx=7-3*abs(j-2))
        bevel(h,'white',x,31.732+.098*x,-3.379+.111*abs(x),1.439,.691,1.523,rz=11-j*4)
    wrap(p,A,F,waist=16.291)
    p.trousers(F,stock='milk',shoe='milk',wrap='berry',sandals=True)
    pleats(p,A,1.913,13.668,8.278,16.067,1.099)
    b=p.body
    a=p.skirt
    cut(a,'flour',R(5.059,7.031,1.142,.197,-.544,-4.429),
        R(16.411,5.487,.831,.126,-.044,-3.281))
    for j in range(-1,2):
        x=-1.158+j*.917
        line(a,'smoke',[(x,7.017,-5.106),(x+.211,7.926,-4.911),
             (x-.208,8.739,-4.83),(x+.24,9.672,-4.706)],.264,.359)
    ring(a,'smoke',-1.153,7.896,-4.838,1.887,.39,.451,n=8,start=200,stop=346)
    bevel(b,J,0,16.483,-.423,9.462,3.041,7.459)
    bevel(b,'blossom',0,16.693,-.497,9.547,.561,7.576,rz=-4)
    fold(b,-.746,16.016,-4.626,1.231,J)
    strip(b,J,(-1.326,15.67,-5.176),(-2.164,10.679,-5.631),.827,.692,end=(1.372,.726))
    for j in range(5):
        petals(a,4.911-j*.363,3.181+j*2.217,-3.899+j*.124,.931+j%2*.433)
    for s,_ in SIDES:
        p.sleeve(s,A,under='skin',size=1.068)
        p.hand(s,style='palm' if s<0 else 'flat')
    # Petal-lined folds open at the elbows so one hand can touch her cheek.
    for s,side in SIDES:
        q=p.fore[s].joint('drape_'+side,s*p.x,p.elbow,0)
        # A broad sleeve suspended from the upper arm, above the wrist.
        x=s*p.x
        y=p.elbow
        cut(q,A,R(y-8.663,5.651,3.537,.638,x+s*1.284,1.251,s*.217),
            R(y+.736,4.012,3.941,.893,x,.139))
        strip(q,F,(x+3.926*s,y-8.231,.038),(x+s*1.821,y+.426,-1.033),.686,.813)
        for j in range(3):
            petals(q,x+(1+j%2*1.243)*s,y-7.514+j*1.87,-.499-j*.261,1.034+.251*(j%2))
    towels(p.grip[-1])
    perform(p,4.14,(4.16,24.316,-3.636,7,38,-166,.246,-1,-.714),(-7.237,18.374,-4.869,-2,6,2),
            body=(1,7,-2),look=(9,8,-8),speed=2.263,phase=.488,pace=1.224,blink=False,
            r={.16:(4.482,22.117,-4.422,3,37,-156),.33:(3.751,24.994,-3.522,-1,64,-161),
               .48:(4.11,24.132,-3.522,-1,64,-164),.68:(5.826,20.579,-4.921,-3,49,-77),
               .846:(6.921,19.43,-5.183,-11,27,-37)},
            l={.23:(-7.633,18.546,-4.673,0,7,2),.61:(-7.494,18.289,-4.689,1,1,0),
               .81:(-5.334,19.577,-6.06,-2,4,-2)},
            watch={.16:(4,9,7),.34:(4,17,-13),.42:(9,13,-15),.5:(2,13,-14),.76:(4,11,-3)},
            lean={.27:(-4,3,2),.4:(4,2,5),.46:(1,3,3),.5:(4,3,4),.79:(-3,-15,-5)})
    levels(p)
    return p


def fishing(p):
    h=profile(p,8.226,shore=True,mouth='laugh',brow=-8,age=True,squint=True,nose=.991,depth=3.641,chin=23.643)
    parting(p,1,height=.106)
    whiskers(p,w=1.039,beard=1.567,grin=True)
    bevel(p.mouth,'white',0,25.682,-p.depth-.396,2.422,.413,.183)
    variation(p)
    brim=hat(h,'straw','honey',10.037)
    # Radial battens and concentric binding under his broad straw hat.
    # The exposed underside sits higher than the fisher's thick brows.
    for j in range(16):
        t=radians(j*22.5+11.25)
        x,z=sin(t),cos(t)
        strip(brim,'tea',(x*4.428,29.614,z*4.428),
              (x*9.946,29.077,z*9.946),.331,.379,end=(.517,.314))
        bevel(brim,'honey',9.927*x,29.471,9.927*z,2.638,.871,.547,
              ry=11.25+j*22.5)
    wrap(p,A,F,waist=16.547)
    p.trousers('night',stock='skin',shoe='tea',sandals=True,wrap='bark',flare=1.257)
    p.belt('chalk',16.379,10.686,7.318,1.142,None)
    b=p.body
    buckle(b,-.837,16.323,-4.182,1.5,1.087,'straw','tea')
    for j in (-1,1):
        strip(p.skirt,'chalk',(-1.28+.487*j,16.427,-4.297),
              (-1.619+1.417*j,12.739-.357*j,-4.892),.779,.762,end=(1.077,.773))
    pleats(p,A,6.39,13.129,8.732,15.683)
    a=p.skirt
    for s,_ in SIDES:
        p.sleeve(s,'skin',cuff='clove' if s>0 else None,size=1.127)
        p.hand(s)
        for j in range(2):
            ring(a,'mist',s*3.979,6.763,-4.868,1.716+j*1.087,.544,.479,
                 n=7,start=5,stop=175)
        line(b,'chalk',[(s*1.189,22.983,-2.466),(0,20.149,-3.071),(-s*1.016,17.463,-3.744)],.673)
        x=s*p.hips
        bevel(p.shins[s],'night',x,5.792,.118,4.917,2.761,5.137)
        bevel(p.shins[s],'clove',x,4.431,.016,4.729,.623,4.861)
    rushes(p,'straw','honey')
    # Extra long straw on the catch side extends over the creel. Underlap
    # each rank with the one above, leaving the rod arm free to bend.
    for j in range(6):
        z=3.182+j*.376
        x=6.171+.717*j
        strip(p.cape,'honey',(x-.642,20.891-1.227*j,z),
              (x+3.216+j*.329,5.187+.823*j,z+1.647),2.426,2.013,end=(1.442,1.763))
        strip(p.cape,'straw',(4.213,22.136,-.611+j*.698),
              (11.893+.631*j,18.381-1.329*j,z-.742),2.516,2.858,end=(1.947,1.992))
        strip(p.cape,'honey',(5.517,21.936,-.483+j*.682),
              (12.732+.812*j,19.426-1.483*j,z-.684),1.176,1.024,end=(.926,.778))
        strip(b,'straw',(3.821+j*.376,22.694,-1.751+j*.52),
              (6.917+j*.887,18.766-j*.417,-2.993+j*.651),2.093,1.53,end=(1.506,1.184))
        strip(b,'honey',(3.683+j*.317,22.843,-2.092+j*.516),
              (7.821+j*.712,19.316-j*.333,-3.571+j*.579),.484,.666)
    for j in range(10):
        x=j-4.5
        z=6.291+.241*(j%3)
        strip(p.cape,'straw' if j%2 else 'honey',(x*.853,22.894,3.239),
              (x*2.831+2.351,7.421+j%3*1.476,z),2.061,1.679,end=(1.347,1.217))
    for x,y,z in [(8.171,6.843,1.127),(-8.517,6.834,1.427)]:
        basket(a,x,y,z,4.684,5.967)
        disc(a,'tea',x,y+2.881,z,3.889,5.242,3.929)
        line(a,'straw',[(x+1.771,y+5.831,z),(x*.876,y+8.617,z-.821),
                       (x-.941,y+5.879,z)],.477)
    u=p.grip[1]
    line(u,'flour',[(.117,-.266,-.531),(-.347,-3.011,-.923)],.342)
    catch=u.joint('koi',0,-.674,-.713)
    fish(catch,-.944,-5.579,-1.381,1.569,koi=True)
    p.motion.append(('koi',(7,9.443,5.419),.453))
    q=p.grip[-1]
    x,y,z=bamboo(q,-1,-17.354,1.231)
    thread=q.joint('thread',x,y,z)
    line(thread,'straw',[(x,y,z),(x+.539,y-7.321,z+.633),(x+2.644,y-17.481,z+2.736),
                        (x+5.342,y-22.671,z+4.961)],.181,.191)
    disc(thread,'carmine',x+2.411,y-16.383,z+2.493,.614,1.059,rz=13)
    disc(thread,'chalk',x+2.608,y-17.349,z+2.718,.578,1.132,rz=13)
    ring(thread,'silver',x+5.716,y-22.571,z+4.947,.427,.207,n=6,start=-180,stop=0)
    p.motion.append(('thread',(-3,4,4),.462))
    perform(p,5.91,(4.793,14.147,-4.791,1,4,6,1.173,-.17,.492),
            (-9.151,19.111,-4.176,1,-3,-3),body=(1,7,-1),look=(10,9,-3),
            phase=.318,speed=2.383,pace=1.207,blink=False,
            r={.22:(5.071,16.321,-5.473,5,3,4),.33:(6.914,20.583,-5.445,-3,21,8),
               .47:(7.42,20.316,-5.747,-6,12,18),.64:(6.971,18.446,-4.393,-3,3,-2),
               .794:(5.591,14.906,-5.026,0,5,3)},
            l={.26:(-8.927,19.432,-4.003,-2,2,-2),.51:(-8.991,19.629,-3.673,-1,4,0),
               .82:(-9.539,19.117,-4.387,0,4,2)},
            walking={1:{0:(5.231,15.312,-5.711,2,7,6,1.121,-.18,.501),
                        .5:(5.631,15.831,-5.879,-3,3,12,1.074,-.19,.462),
                        1:(5.231,15.312,-5.711,2,7,6,1.121,-.18,.501)},
                     -1:{0:(-9.113,19.477,-5.126,9,0,-6),.5:(-8.913,19.516,-4.948,2,2,-2),
                          1:(-9.113,19.477,-5.126,9,0,-6)}},
            watch={.2:(-21,-16,-5),.38:(-4,-31,-5),.56:(3,-24,7),.75:(-11,-9,2),.87:(6,20,-4)},
            lean={.36:(4,-8,0),.59:(7,17,-2),.86:(-4,-12,3)})
    for clip in p.rig.clips.values():clip.rot('brim',{0:(11,0,-6)})
    return p
