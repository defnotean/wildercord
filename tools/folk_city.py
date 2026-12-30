"""Oathhold’s citizens. Keep each spelling, shift clock and dye address
in CityDress. The four cuts share work beats while the joints and grip
poses are fitted to each occupation in folk_portraits.
"""
from math import cos,radians,sin
from folk_art import S, SWATCH, SKINS, star
from folk_motion import Motion,hold,say
from folk_inns import G,L

A='doublet'
F='facing'
K='tresses'
U='indigo'
D='iron'
E='iris'
P='blossom'
CLOTH=(
    ('guild_receptionist','copper','blue','indigo'),
    ('guild_master','silver','indigo','blue'),
    ('blacksmith','blond','hide','belt'),
    ('alchemist','coal','moss','sage'),
    ('baker','chestnut','white','blue'),
    ('clothier','raven','berry','mulberry'),
    ('fishmonger','copper','sage','blue'),
    ('scholar','raven','indigo','violet'),
    ('banker','coal','jade','moss'),
    ('arena_promoter','chestnut','carmine','berry'),
    ('artisan','copper','hide','blue'),
    ('cleric','silver','white','sea'),
    ('watchman','coal','indigo','blue'),
    ('sweeper','copper','sage','moss'),
    ('townsfolk','coal','ochre','indigo'),
    ('noble','silver','mulberry','berry'),
)
TIME=(4.61,5.19,3.06,4.38,4.73,3.58,5.62,4.92,4.03,4.91,3.87,6.73,5.24,3.16,4.54,5.47)


def choices(color,opts):
    names=[color]+[k for k in opts if k!=color]
    return tuple(SWATCH[k] for k in names[:4])


def citizen(i,v,*,rain=False,workshop=None,stage=0):
    from folk_portraits import figure
    name,dye,body,face=CLOTH[i]
    if v>1:
        dye=('chestnut','grey','coal','blond','raven')[i%5]
    # Vary the shades within the livery of each profession.
    colors=choices(body,{
        'blue':('indigo','sea','violet'),
        'indigo':('violet','blue','sea'),
        'hide':('belt','brass','chestnut'),
        'moss':('jade','sage','sea'),
        'white':('paper','mist','grey'),
        'sage':('moss','sea','mist'),
        'berry':('mulberry','carmine','violet'),
        'carmine':('berry','ochre','mulberry'),
        'jade':('moss','sea','blue'),
        'ochre':('berry','moss','blue'),
        'mulberry':('indigo','berry','violet'),
    }[body])
    swatches={
        'skin':(0,tuple(SKINS[n] for n in (3,6,5,7))),
        K:(2,choices(dye,('chestnut','grey','raven','blond') if i%2==0 else
                             ('chestnut','copper','raven','silver'))),
        A:(4,colors),
        F:(6,choices(face,('indigo','berry','sea','sage') if i%2==0 else
                           ('indigo','mist','violet','moss'))),
        E:(8,choices('chestnut',('sea','blue','brass')))
    }
    return figure(name,i,v,swatches,rain=rain,workshop=workshop,stage=stage)


def finish(p,m,a):
    from folk_gallery import gallery
    from folk_errands import journey
    m.soften(a)
    gallery(p,m)
    journey(p,m)
    if p.trade==10:
        # The repair crews swing exactly on the live work timer.
        a=m.work(.8,'repair')
        m.arms(a,1,{.23:hold(61,82,17,out=28),.39:hold(72,83,34,out=21),
                    .57:hold(57,18,-87,out=9,reach=21),.69:hold(51,24,-73,reach=16)})
        m.turn(a,'body',{.32:(5,14,3),.56:(-24,-21,-3),.71:(-17,-15,-2)})
        m.turn(a,'head',{.4:(-16,-9,7),.58:(-8,3,0)})
        m.soften(a)
    return p


def feather(h,x,y,z,mat,angle,unit=1):
    for j in range(6):
        for s in S:
            a=radians(angle)
            u=(.84-.11*j)*unit*s
            t=(1.34+j*1.17)*unit
            h.box(mat,x+u*cos(a)-t*sin(a),y+u*sin(a)+t*cos(a),z,
                  (1.31-j*.12)*unit,2.19*unit,.77*unit,rz=angle-33*s)
    h.box(L,x,y+3.54*unit,z-.34,.34*unit,8.45*unit,.46*unit,rz=angle,pivot=(x,y,z))


def codex(a,x,y,z,mat,w=6.04):
    a.box(L,x,y,z,w-.27,6.94,2.01)
    for s in S:a.box(mat,x,y,z+s*1.13,w,7.26,.49)
    a.box(mat,x-w*.5,y,z,.78,7.26,2.91)
    for j in [-2,0,2]:
        a.box(G,x-w*.5,y+j,z,.96,.42,3.06)
    star(a,x,y,z-1.38,mat,1.62)


def desk(v=1):
    p=citizen(0,v)
    m=Motion(p,hold(17,64,0,out=23,turn=7),hold(28,71,-12,out=21,reach=-4),
             free=0,greet='nod',look=(5,4,-5),torso=(1,7,1),step=21,phase=.34)
    a=m.work(TIME[0])
    m.arms(a,1,{.15:hold(29,61,14,reach=29),.67:hold(33,64,12,reach=37),.78:hold(28,70,7,reach=21)})
    m.arms(a,-1,{.18:hold(42,68,3,reach=31),.32:hold(51,57,27,reach=44,swing=17),
                 .39:hold(52,58,21,reach=39,swing=7),.44:hold(54,61,27,reach=41,swing=11),
                 .62:hold(48,61,27,reach=34,swing=4),.76:hold(24,68,5,reach=13)})
    m.turn(a,'head',{.19:(-18,-23,4),.41:(-19,-9,1),.56:(-16,-16,5),.7:(-18,3,7),.86:(9,15,3)})
    return finish(p,m,a)


def master(v=0):
    p=citizen(1,v)
    m=Motion(p,hold(13,53,-4,out=25,roll=-4),hold(9,31,-44,out=9,roll=-18),
             free=0,greet='nod',look=(7,-6,0),torso=(1,-12,-2),pace=1.17,step=14,phase=.45)
    a=m.work(TIME[1])
    m.arms(a,1,{.29:hold(17,62,-1,out=24),.36:hold(6,39,0,out=23),.46:hold(9,49,-2,out=25)})
    m.arms(a,-1,{.19:hold(31,56,-26,out=28),.48:hold(41,66,-12,out=14,reach=31),
                 .71:hold(41,81,-22,out=19,reach=23)})
    m.turn(a,'head',{.23:(12,-17,-4),.39:(-5,-7,1),.62:(-14,16,2),.83:(4,23,-4)})
    m.turn(a,'body',{.24:(6,-6,3),.4:(-6,6,-3),.69:(-4,-8,3)})
    say(a)
    return finish(p,m,a)


def smith(v=0):
    p=citizen(2,v)
    m=Motion(p,hold(27,97,45,out=29,roll=-7),hold(26,61,31,reach=42,out=24),
             torso=(2,14,4),look=(11,-14,-4),phase=.16,greet='nod',pace=.98)
    a=m.work(TIME[2])
    m.arms(a,1,{.13:hold(53,99,39,out=25),.24:hold(74,83,33,out=21),
                .34:hold(55,14,-76,out=15,reach=25),.39:hold(47,29,-58,reach=26),
                .58:hold(63,81,23,out=31),.69:hold(51,19,-74,out=14,reach=19),
                .77:hold(45,25,-62,reach=14),.93:hold(24,79,22,out=24)})
    m.arms(a,-1,{.25:hold(3,23,-14,out=26),.42:hold(-13,12,0,out=37),
                 .61:hold(3,23,5,out=23),.8:hold(-10,21,-4,out=31)})
    m.turn(a,'body',{.21:(7,25,7),.34:(-28,-21,-7),.4:(-22,-17,-5),
                     .59:(9,21,4),.69:(-24,-18,-7),.81:(-16,-14,-5)})
    m.turn(a,'head',{.27:(-18,-11,4),.37:(-1,16,3),.59:(-19,-12,-4),.71:(-1,11,3)})
    return finish(p,m,a)


def herb(v=1):
    p=citizen(3,v)
    m=Motion(p,hold(18,62,-1,out=13,reach=26),hold(29,79,1,out=23,roll=-13),
             look=(1,11,4),torso=(-1,-11,1),phase=.51,step=19,free=0)
    a=m.work(TIME[3])
    m.arms(a,-1,{.21:hold(51,66,-2,out=27),.31:hold(53,72,1,out=12),
        .48:hold(29,51,-14,out=15,reach=21),.62:hold(42,63,-16,out=13,reach=18),.79:hold(27,51,1,out=19)})
    m.arms(a,1,{.28:hold(23,63,-1,reach=27),.61:hold(32,67,3,reach=31),.79:hold(25,61,0,reach=23)})
    m.turn(a,'head',{.23:(6,28,-7),.42:(-11,11,5),.58:(-16,-8,4),.77:(-5,-4,-6),.88:(1,11,9)})
    return finish(p,m,a)


def baker(v=1):
    p=citizen(4,v)
    m=Motion(p,hold(17,42,-8,reach=3),hold(17,42,-8,reach=3),free=0,
             greet='nod',step=16,torso=(1,-9,-1),look=(7,11,4),phase=.32)
    a=m.work(TIME[4])
    for s in S:
        m.arms(a,s,{.19:hold(21,42,-9,reach=6),.4:hold(25,47,-11,reach=4),
                    .61:hold(28,39,-14,reach=4),.78:hold(20,45,-7,reach=7)})
    m.turn(a,'loaves',{.17:(0,.44,-.72),.4:(0,1.51,-1.164),.61:(0,1.265,-1.21),.78:(0,.5,-.32)},True)
    m.turn(a,'body',{.17:(-4,17,-2),.42:(2,14,-7),.65:(-1,-21,-4),.79:(-4,-28,2)})
    m.turn(a,'head',{.14:(-6,17,5),.36:(8,19,6),.66:(7,-15,9),.83:(-6,-4,6)})
    return finish(p,m,a)


def tailor(v=0):
    p=citizen(5,v)
    m=Motion(p,hold(14,68,-4,reach=26),hold(16,67,-4,out=29,roll=-21),
             look=(7,6,-5),torso=(2,-9,-3),free=0,greet='nod',phase=.3)
    a=m.work(TIME[5])
    m.arms(a,-1,{.21:hold(21,85,-23,out=17),.37:hold(31,46,-51,reach=26,turn=31),
                 .66:hold(31,49,-47,reach=31,turn=28),.82:hold(19,65,0,out=18)})
    m.arms(a,1,{.22:hold(23,68,1,reach=31),.59:hold(21,64,5,reach=32),.81:hold(19,68,-4,reach=26)})
    for s in S:m.turn(a,'snip'+str(s+1),{t:(0,0,-s*r) for t,r in (
        (.21,4),(.32,15),(.39,1),(.46,22),(.51,4),(.58,23),(.63,4),(.69,21),(.84,4))})
    m.turn(a,'head',{.32:(-16,5,6),.58:(-19,14,-3),.78:(-5,-6,7),.9:(9,3,-6)})
    return finish(p,m,a)


def sailor(v=0,*,rain=False):
    p=citizen(6,v,rain=rain)
    m=Motion(p,(hold(11,39,1,out=18),hold(26,54,-4,out=19),hold(7,42,3,out=11),hold(16,33,1,out=25))[v],
             (hold(14,62,-3,out=27),hold(7,28,3,out=19),hold(18,35,2,out=18),hold(19,71,3,out=27))[v],
             torso=((2,-16,-4),(1,11,3),(-3,-9,1),(4,-21,-3))[v],
             look=((6,17,1),(-1,-13,4),(3,10,0),(5,24,-6))[v],
             greet='nod',free=0,phase=.14+v*.21)
    a=m.work(TIME[6])
    if v==0:
        m.arms(a,-1,{.22:hold(51,77,-7,out=26),.38:hold(53,86,3,out=32),.62:hold(51,71,4,out=36),
                     .71:hold(35,63,3,out=26),.85:hold(31,68,-2,out=23)})
        m.turn(a,'cod',{.22:(-8,11,17),.35:(11,-27,-16),.5:(-14,26,22),
                        .64:(21,-14,-12),.72:(-11,23,7),.87:(-4,-6,-6)})
        m.turn(a,'head',{.21:(1,39,2),.37:(-4,31,4),.61:(4,-6,7),.86:(-4,16,1)})
        m.turn(a,'body',{.23:(5,-6,-2),.49:(3,16,-7),.78:(-2,-3,-4)})
    elif v==1:
        m.arms(a,1,{.19:hold(42,81,1,out=14),.42:hold(46,78,9,out=10),.65:hold(18,38,1,out=24)})
        for s in S:m.turn(a,'shell'+str(s+1),{.3:(10,-8,7*s),.41:(1,9,-9*s),.6:(11,-9,5*s)})
        m.turn(a,'carried_net',{t:(x,12,8) for t,x in ((.16,-28),(.23,19),(.29,-27),
                 (.35,27),(.41,-25),(.47,22),(.53,-18),(.59,17),(.64,-22))})
        m.turn(a,'head',{.2:(4,4,6),.52:(0,-12,3),.69:(-21,28,-8),.86:(1,3,5)})
        m.arms(a,-1,{.58:hold(9,43,0,out=29),.74:hold(39,67,9,out=29),.9:hold(31,42,3,out=27)})
        m.turn(a,'body',{.27:(-3,13,2),.69:(5,-24,-5),.87:(4,-12,-3)})
    elif v==2:
        m.arms(a,1,{.24:hold(22,61,0,out=17),.51:hold(42,67,0,out=24),.77:hold(33,62,0,out=20)})
        m.arms(a,-1,{.24:hold(49,71,-5,out=21),.51:hold(36,66,0,out=17),.77:hold(35,62,0,out=21)})
        m.turn(a,'carried_net',{.31:(-4,6,19),.52:(3,15,-17),.66:(-3,11,9),.77:(0,-5,1)})
        m.turn(a,'cod',{.24:(-8,13,-16),.56:(6,-18,9),.73:(5,6,2)})
        m.turn(a,'head',{.23:(-15,29,0),.43:(-17,-35,4),.56:(-17,31,-4),.77:(-3,0,0)})
    else:
        m.arms(a,-1,{.22:hold(31,71,2,out=18),.46:hold(39,78,3,out=22),
                     .53:hold(14,39,0,out=43),.73:hold(28,53,7,out=31)})
        m.arms(a,1,{.29:hold(32,55,2,out=16),.51:hold(37,69,9,out=22),.63:hold(11,34,1,out=31)})
        for s in S:
            m.turn(a,'claw'+str(s+1),{t:(0,0,s*r) for t,r in (
                (.28,-14),(.38,12),(.43,-6),(.51,37),(.54,-32),(.58,29),(.63,-14),(.76,18))})
        m.turn(a,'head',{.32:(-21,25,-5),.49:(-8,26,-5),.55:(16,38,-7),.76:(1,-6,9)})
        m.turn(a,'body',{.21:(3,-12,5),.48:(8,-19,2),.55:(-9,-27,-9),.71:(1,-15,-5)})
        m.turn(a,'bait',{.49:(-17,11,16),.53:(22,-14,26),.59:(-19,-6,-11),.71:(-7,8,11)})
    say(a)
    rowing(p,m)
    angling(p,m)
    return finish(p,m,a)


def scholar(v=1):
    p=citizen(7,v)
    m=Motion(p,hold(24,61,1,out=21),hold(9,64,-21,out=26,roll=-12),
             free=0,torso=(-2,-8,-1),look=(3,6,1),phase=.39,step=12,pace=1.11)
    a=m.work(TIME[7])
    m.arms(a,1,{.3:hold(16,66,1,out=23),.63:hold(18,63,0,out=26)})
    m.arms(a,-1,{.22:hold(29,73,-11,out=31),.41:hold(57,74,0,out=22,roll=-8),
                 .51:hold(49,63,11,out=24,roll=-17),.68:hold(37,76,-6,out=32)})
    m.turn(a,'head',{.2:(14,19,2),.39:(19,29,-6),.52:(15,31,-8),.73:(-8,-17,6)})
    m.turn(a,'body',{.29:(4,11,3),.61:(7,-11,-5),.8:(-4,6,-1)})
    return finish(p,m,a)


def angling(p,m):
    """A forward throw, two nods of the cork and a short upwards strike.
    The last three joints bow behind the wrist, then rush ahead of it.
    Keys coincide with the world events in QuayAngler, at twenty ticks/s.
    """
    from folk_window_cut import PALM as Y
    X=p.fit.shoulder
    on=p.grip[1].joint('kit_line',X,Y,-.24)
    on.box('wood',X,Y+3,-.24,1.31,17.8,1.23)
    on.box('hide',X,Y-.38,-.24,1.7,6.4,1.64)
    for y in (-5.6,2.91,6.33,10.68):
        on.box(G,X,Y+y,-.24,1.54,.74,1.55)
    on.box('iron',X-1.54,Y+3.83,-.23,2.34,2.62,2.61)
    on.box('straw',X-1.6,Y+3.81,-.23,1.5,2.89,2.91)
    on.box(G,X-3.21,Y+4.41,-.23,1.42,.8,.84)
    for i in range(3):
        y=Y+11.61+7.72*i
        on=on.joint('reed_'+str(i),X,y,-.24)
        size=1.19-.22*i
        on.box('wood' if i==0 else 'straw',X,y+3.91,-.24,size,8.01,size)
        on.box(U,X,y+7.35,-.24,size+.35,.81,size+.35)
        on.box(G,X,y+6.87,-.24,size+.29,.22,size+.24)
    eye=on.joint('rod_eye',X,Y+35,-.24)
    eye.box('silver',X,Y+35.2,-.24,.86,1.01,.86)

    a=p.rig.clip('cast',9.2,False)
    def times(d):
        return {t/184:v for t,v in d.items()}
    tilt=3*(p.fold%2)-2
    a.move('root',times({0:(0,0,0),14:(0,-.6,.13),25:(0,-.86,-.78),42:(0,0,0),
        107:(0,-.16,-.19),113:(0,-1.03,-.86),121:(0,-.24,.51),153:(0,-.2,0),184:(0,0,0)}))
    m.turn(a,'body',times({10:(5,13,-2),17:(9,19,-3),24:(-16,-9,-6),31:(-13,-11,-6),
        43:(-5,3,2),78:(-6,1,2),105:(-7,2,2),114:(-15,1,-3),121:(9,11,1),
        130:(4,7,1),145:(-8,-4,3),159:(-11,-18,2),169:(-6,-12,1)}))
    m.turn(a,'head',times({8:(3,-12,1),17:(-4,-20,-1),26:(11,8,3),42:(-6,-4,1),
        68:(-5,4,4),78:(-8,-8,-4),91:(-7,1,1),107:(-9,-6,3),117:(-2,0,0),
        126:(-12,-10,1),148:(-9,13,2),158:(-17,21,-1),172:(-10,29,3)}))
    m.arms(a,1,times({
        0:hold(21,53,-19,out=24),12:hold(41,75,17,out=30),17:hold(69,66,51,out=34),
        21:hold(68,45,14,out=28),25:hold(53,19,-53,out=17),
        31:hold(50,17,-65,out=16),43:hold(32,34,-56+tilt,out=11),
        66:hold(26,39,-61+tilt,out=12),76:hold(23,43,-58+tilt,out=11),
        80:hold(27,41,-63+tilt,out=12),96:hold(25,38,-59+tilt,out=13),
        111:hold(31,31,-64+tilt,out=10),115:hold(38,28,-63,out=9),
        121:hold(57,64,-18,out=18),128:hold(38,71,-26,out=15),
        138:hold(29,72,-33,out=19),146:hold(43,64,-17,out=20),
        158:hold(37,65,-21,out=24),169:hold(21,55,-27,out=31),184:hold(16,41,-7,out=25)}))
    m.arms(a,-1,times({
        0:hold(7,28,out=15),18:hold(37,35,out=16),24:hold(-11,29,out=27),
        40:hold(11,55,out=18),52:hold(31,47,out=4,swing=-48),
        99:hold(23,49,out=3,swing=-46),114:hold(34,44,out=1,swing=-46),
        123:hold(36,53,out=5,swing=-37),129:hold(25,67,out=4,swing=-41),
        137:hold(29,52,out=2,swing=-40),148:hold(44,37,out=12,swing=-16),
        158:hold(64,19,out=15),171:hold(22,43,out=22),184:hold(14,27,out=16)}))
    for i in range(3):
        shape={0:0,12:-4,17:-11,22:14,26:24,30:-17,34:5,40:-4,48:-2,71:-4,78:-10,84:-3,
               104:-3,113:-13,121:-21,130:-12,141:-9,148:-6,156:-12,160:4,166:-3,184:0}
        a.rot('reed_'+str(i),times({k:(v*(.38+i*.31),0,0) for k,v in shape.items()}))
    m.turn(a,'leg_right',times({13:(-6,8,3),25:(-12,14,6),39:(-4,12,4),116:(-9,9,7),126:(-6,10,4)}))
    m.turn(a,'leg_left',times({16:(9,0,0),24:(16,1,0),68:(7,2,0),114:(14,1,-3),129:(6,1,0)}))
    m.turn(a,'shin_left',times({24:(-17,0,0),68:(-6,0,0),114:(-14,0,0),129:(-6,0,0)}))
    m.soften(a)


def rowing(p,m):
    """One full circuit, sampled at the boat's actual paddle angle.
    Feet brace in the hull. Reach at the catch, drive at the shoulders,
    then bring the hands in on the return. No pack or wares at the oars.
    """
    a=p.rig.clip('row',1,True)
    sway=-1 if p.fold%2 else 1
    a.move('root',{0:(0,-3.4,.32),.21:(0,-3.8,-.1),.56:(0,-3.46,.24),
                   .77:(0,-3.64,.46),1:(0,-3.4,.32)})
    m.turn(a,'body',{0:(-3,0,0),.19:(-13,2*sway,0),.32:(-12,0,2*sway),
                     .55:(6,-3*sway,-sway),.72:(11,-sway,0),.88:(6,2*sway,0),1:(-3,0,0)})
    m.turn(a,'head',{0:(-4,2*sway,0),.29:(8,-sway,0),.45:(2,4*sway,-1),
                     .7:(-9,0,1),.91:(-7,sway,0),1:(-4,2*sway,0)})
    m.turn(a,'hem',{0:(58,0,0),.3:(63,0,0),.71:(54,0,0),1:(58,0,0)})
    for i,suffix in ((-1,'left'),(1,'right')):
        lead=i*sway
        m.turn(a,'leg_'+suffix,{0:(84+lead*3,-i*13,2*i),1:(84+lead*3,-i*13,2*i)})
        m.turn(a,'shin_'+suffix,{0:(-81,0,0),1:(-81,0,0)})
        m.turn(a,'foot_'+suffix,{0:(5,0,0),1:(5,0,0)})
        ready=hold(7,57,out=27)
        m.arms(a,i,{0:ready,.14:hold(26,35,out=28),.28:hold(32,17,out=26),
                    .41:hold(19,27,out=27),.62:hold(-18,56,out=36),
                    .74:hold(-27,81,out=34),.86:hold(-21,84,out=29),1:ready})
    # Blink and look around on the slower base clock, not on every stroke.


GUILD=(desk,master,smith,herb,baker,tailor,sailor,scholar)
