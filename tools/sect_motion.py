"""Training exercises. The intermediate partner shows a short form
and the inner disciple meets the blow. The common count is 96 ticks.
Practice steel never participates in an actual attack.
"""
from folk_motion import Motion,hold



# Each tuple gives the start elevation, the cut, how far the elbow
# opens out, the hip coil and the lean into the strike.
FORMS={
    'ember':(47,-117,26,-38,-21),
    'gale':(-139,-47,67,51,-5),
    'stone':(22,-136,8,-13,-27),
    'rime':(-34,-91,9,-60,-9),
    'thunder':(83,-103,22,-31,-18),
    'verdant':(-68,-16,41,-56,-3),
    'hollow':(-122,-88,53,27,-24),
    'starlit':(66,-47,58,52,4),
    'hourglass':(-6,-127,26,36,-2),
    'crimson':(-111,-29,33,-68,-10),
    'tide':(-129,-58,48,58,-17),
    'iron':(15,-94,9,-8,-29),
    'dune':(-122,-113,63,-55,-20),
    'echo':(34,-60,36,31,4),
    'dawn':(-145,-13,14,-33,-4),
    'venom':(-71,-96,43,-59,-26)
}


def practice(m,k,name,form):
    start,cut,spread,twist,lean=FORMS[form]
    a=m.work(4.8,name)
    high=start>0
    first=hold(91 if high else 11,55 if high else 39,start,reach=12,out=spread,roll=22 if high else -10)
    finish=hold(84+lean*.4,12,cut,reach=21,out=13,roll=8)
    cross=hold(45,48,-41,reach=26,out=17,roll=73)
    draw=hold(21,64,-18,reach=17,out=20,roll=-26)
    rest=hold(12,23,-28,out=8,roll=-19)
    attack=hold(69,21,-84,reach=31,out=17,roll=-7)
    guard=hold(45,54,-15,reach=52,out=23,roll=62)
    # Outer class drills by count. Two more experienced sword hands
    # alternate attack / interception and return / redirection.
    if k==0:
        m.arms(a,1,{.08:draw,.23:first,.31:first,.415:finish,.51:finish,.68:cross,.79:draw,.93:rest})
        m.arms(a,-1,{.15:hold(13,62,68,reach=46),.34:hold(46,34,74,reach=55),
                      .45:hold(64,17,73,reach=34),.61:hold(41,42,88,reach=37),.8:hold(21,52,63,reach=39)})
    elif k==1:
        m.arms(a,1,{.13:cross,.25:first,.32:first,.41:finish,.49:finish,.64:draw,.71:attack,.81:attack,.94:cross})
        m.arms(a,-1,{.12:hold(38,22,74,reach=18),.31:hold(78,14,97,out=16),
                      .44:hold(-36,16,-18,out=54),.67:hold(36,64,93),.73:hold(6,37,37,out=34)})
    elif k==2:
        m.arms(a,1,{.085:draw,.22:first,.31:first,.4:finish,.46:finish,
                      .55:cross,.65:guard,.735:guard,.83:hold(43,58,-8,reach=21,out=47),.94:draw})
        m.arms(a,-1,{.17:hold(48,31,84,reach=32),.32:hold(82,18,112,out=28),
                      .4:hold(-26,24,-5,out=57),.55:hold(-6,12,5,out=36),
                      .68:hold(48,30,91,reach=22),.76:hold(33,64,84,reach=33)})
    else:
        first=hold(86 if high else 14,51 if high else 41,start,reach=12,out=spread,roll=21)
        m.arms(a,1,{.08:cross,.23:guard,.28:guard,.37:guard,.414:hold(38,61,-8,reach=55,out=26,roll=63),
                    .52:cross,.625:first,.712:attack,.78:attack,.93:draw})
        m.arms(a,-1,{.17:hold(43,59,110,reach=22),.32:hold(18,41,66,out=58),
                    .45:hold(8,38,43,out=62),.6:hold(64,25,82,reach=28),.72:hold(0,15,20,out=52)})
    if k!=3:
        m.turn(a,'body',{.13:(-6,twist*.37,0),.25:(3,twist,-5),.315:(5,twist,-9),
                         .41:(lean,-twist*.51,7),.47:(lean+2,-twist*.54,7),.61:(-5,13,2),
                         .69:(-3,16,0),.73:(-12,27,4),.82:(-9,5,2)})
        m.turn(a,'head',{.19:(-4,-twist*.53,-2),.33:(-3,-twist*.73,6),.411:(-lean*.65,twist*.4,-4),
                         .54:(1,-4,1),.71:(6,-15,0),.9:(0,0,0)})
        t=.4
    else:
        m.turn(a,'body',{.12:(-4,10,1),.32:(-2,-13,8),.39:(6,-13,3),.45:(8,-17,12),
                         .53:(1,twist*.38,8),.624:(4,twist,-7),.721:(lean,-twist*.54,1),.8:(-6,12,3)})
        m.turn(a,'head',{.19:(-3,4,-5),.4:(-7,12,-11),.59:(2,-twist*.67,0),
                         .72:(-lean*.59,twist*.32,-5),.89:(1,-6,-4)})
        t=.72
    # The leading foot plants before weight transfers. The sash follows.
    m.turn(a,'leg_right',{.17:(5,8,9),t-.12:(24,26,15),t-.05:(23,17,12),t:(20,3,13),t+.14:(14,2,15),.93:(4,4,6)})
    m.turn(a,'leg_left',{.13:(-11,-18,-9),t-.09:(-13,-29,-17),t:(-28,-35,-14),t+.13:(-25,-26,-15),.96:(-2,-7,-3)})
    m.turn(a,'root',{.15:(0,-.24,.3),t-.1:(0,-.69,.77),t:(0,-1.11,-1.63),t+.12:(0,-.94,-1.27),.92:(0,0,0)},True)
    m.turn(a,'hem',{t-.12:(-6,-5,3),t:(-14,twist*.29,-4),t+.1:(-8,-twist*.24,3)})
    if k>=2:
        m.turn(a,'cape',{t-.08:(-5,-7,3),t+.05:(-46,twist*.34,11),t+.19:(-21,-twist*.38,-7)})
    if 'fall' in m.p.rig.joints:
        m.turn(a,'fall',{t-.12:(-8,-17,9),t+.03:(-28,33,17),t+.2:(-15,-23,-14)})
    m.soften(a)


def study(p,k):
    from sect_art import HOUSES
    if k<4:
        right=(hold(24,42,-23,reach=31,out=3,roll=-39),hold(27,33,-37,reach=1,out=13,roll=-46),
               hold(27,38,-58,reach=12,out=16,roll=117),hold(18,33,-41,reach=-4,out=18,roll=117))[k]
        left=(hold(22,38,72,reach=39,out=3),hold(51,53,104,reach=-14,out=31),
              hold(38,41,83,reach=23,out=23),hold(31,98,119,out=21,reach=-29))[k]
        m=Motion(p,right,left,torso=((-4,6,1),(-7,16,-4),(-4,23,-5),(3,8,-2))[k],
                 look=(4,(0,-11,-18,-10)[k],1),phase=k*.22,step=28-k*3,pace=.78+k*.11,
                 greet='bow',breath=3.47+k*.57,free=0)
        for a in p.rig.clips.values():
            if 'leg_left' not in a.tracks:
                a.rot('leg_left',{0:(-6-k,-11,-7-k)})
                a.rot('leg_right',{0:(5+k,9,8+k)})
        stillness(m,k)
        for form in HOUSES:
            practice(m,k,'form_'+form,form)
        return
    if k==4:
        m=Motion(p,hold(48,57,86,reach=16,out=3,swing=59),hold(57,75,111,reach=25,out=3,swing=38),
                 look=(-5,6,-3),torso=(3,-12,0),step=19,pace=1.18,greet='nod',free=0)
        a=m.work(4.8)
        # Call the cadence and correct a student's angle.
        m.arms(a,1,{.17:hold(21,72,92,reach=38),.27:hold(45,83,128,out=33),
                    .39:hold(85,17,106,reach=26),.51:hold(72,14,86,reach=14),
                    .61:hold(44,56,96,out=28),.71:hold(77,13,90,out=24),.84:hold(18,24,42,out=11)})
        m.turn(a,'head',{.13:(-4,24,-3),.3:(1,28,0),.43:(-11,22,0),.56:(2,-4,2),
                        .64:(-1,-24,3),.75:(-14,-21,-2),.91:(1,1,1)})
        m.turn(a,'body',{.28:(-5,12,-4),.43:(-13,15,6),.61:(-5,-23,-2),.72:(-11,-19,5)})
        m.turn(a,'mouth',{.3:(0,-.55,-.13),.36:(0,-.14,-.03),.43:(0,-.66,-.3),
            .48:(0,0,0),.64:(0,0,0),.7:(0,-.68,-.23),.75:(0,-.16,-.07)},True)
    elif k==5:
        m=Motion(p,hold(19,44,-5,reach=12,out=14,roll=-10),hold(26,97,24,reach=-41,out=33,roll=-62),
                 torso=(0,11,3),look=(-5,-13,-5),step=16,free=0)
        a=m.work(5.3)
        m.turn(a,'body',{.22:(-11,12,-5),.64:(-15,9,-4),.87:(0,-5,3)})
        m.turn(a,'head',{.23:(-19,17,-5),.41:(-21,7,-3),.58:(-20,13,-9),.85:(4,-8,4)})
        m.arms(a,1,{.23:hold(37,48,-35,reach=27),.63:hold(36,43,-35,reach=28)})
        m.arms(a,-1,{.22:hold(37,49,36,reach=51),.29:hold(46,48,47,reach=53),
            .37:hold(51,43,32,reach=54),.44:hold(44,54,45,reach=48),.52:hold(37,41,38,reach=52),
            .62:hold(49,42,51,reach=47),.77:hold(27,76,18,reach=19)})
    elif k==6:
        m=Motion(p,hold(1,12,13),hold(22,59,-9,out=15,reach=-17,roll=16),look=(-7,9,3),step=26,pace=.84,
                 phase=.18,torso=(-6,-8,1),free=1,greet='wave')
        a=m.work(3.3)
        m.arms(a,-1,{.18:hold(21,43,5,reach=-27,out=36,roll=12),
                   .37:hold(12,59,2,reach=25,out=7,roll=2),.46:hold(15,61,0,reach=43,out=6),
                   .62:hold(19,47,-3,reach=-18,out=31,roll=13),
                   .8:hold(13,58,-1,reach=39,out=6),.86:hold(16,58,0,reach=41,out=7)})
        m.arms(a,1,{.19:hold(43,62,98,reach=47),.41:hold(35,45,83,reach=23),
                   .62:hold(44,58,99,reach=48),.84:hold(41,41,80,reach=22)})
        a.sway('body',(5,23,4),.43,(-14,0,4),2)
        a.sway('head',(-2,11,3),.22,(-12,-6,0),2)
    else:
        m=Motion(p,hold(21,39,44,out=26),hold(21,92,-9,reach=-47,out=38,roll=-7),
                 look=(3,-15,-4),torso=(1,13,-3),step=14,pace=1.31,greet='nod',free=0,breath=5.7)
        a=m.work(6.4)
        m.arms(a,-1,{.22:hold(29,73,-4,out=38,reach=-46),.39:hold(43,63,-15,out=25,reach=-38),
                      .62:hold(51,69,-1,reach=-28,out=26),.78:hold(32,74,4,out=32,reach=-38)})
        m.arms(a,1,{.27:hold(6,41,56,out=47),.43:hold(61,47,83,out=57),
                     .63:hold(32,76,101,reach=65),.85:hold(6,81,79,reach=57)})
        m.turn(a,'head',{.15:(-6,23,5),.33:(4,26,0),.49:(16,7,1),.69:(11,6,-7),.81:(1,21,-3)})
        a.sway('root',(0,1.22,0),-.25,(0,1.22,0),move=True)
        a.sway('cape',(13,14,6),.23,(-22,0,0),2)
        for c in p.rig.clips.values():
            c.rot('pearl',{i/12:(12,60*i,9) for i in range(13)})
            if c is a:
                c.move('pearl',{0:(0,0,0),.28:(0,2,0),.46:(1,9,-2),.61:(0,8,1),.77:(0,2,0),1:(0,0,0)})
            else:c.sway('pearl',(0,.83,.32),.03,move=True)
    m.soften(a)
    stillness(m,k)


def stillness(m,k):
    """Kneel at the night's vigil. Keep the sword well above the floor."""
    a=m.work(5.8+k*.17,'vigil')
    a.rot('leg_right',{0:(-79,14,7)})
    a.rot('leg_left',{0:(-81,-14,-7)})
    a.sway('root',(0,.23,0),.25,(0,-6.77,0),move=True)
    a.sway('body',(2,.77,0),.06,(-5,0,0))
    a.sway('head',(2.46,2,1),.16,(-12,0,1))
    a.move('blink',{0:(0,-1.3,-1.13)})
    a.sway('hem',(1.1,.46,1.1),.56,(-58,0,0))
    a.sway('cape',(2,.45,1),.49,(-41,0,0))
    if k<=3:
        m.arms(a,1,{i:hold(14,63,-7,reach=24,out=8,roll=-33) for i in (0,1)})
        m.arms(a,-1,{i:hold(5,84,99,reach=61,out=2) for i in (0,1)})
    elif k==6:
        m.arms(a,-1,{i:hold(20,81,28,out=26) for i in (0,1)})
    m.soften(a)
