"""Merchants, officials, repair workers and passersby of Oathhold."""
from folk_city import GUILD, TIME, Motion, hold, say, citizen, finish
from folk_palette import weave


def banker(v=1):
    p=citizen(8,v)
    m=Motion(p,hold(16,63,2,out=16,reach=28),hold(24,77,-3,out=18,roll=-7),
             look=(7,13,-4),torso=(1,-7,3),free=0,greet='nod',step=16,phase=.18)
    a=m.work(TIME[8])
    m.arms(a,-1,{.23:hold(52,67,0,reach=26,out=11),.51:hold(49,66,6,reach=31,out=12),
                 .7:hold(39,64,3,out=22),.82:hold(15,53,1,out=28)})
    m.turn(a,'shilling',{.17:(4,11,6),.32:(-5,54,-2),.48:(3,123,4),.79:(4,43,-7)})
    m.turn(a,'head',{.18:(-1,23,6),.35:(2,11,-9),.49:(-5,17,8),.74:(-9,28,-6)})
    return finish(p,m,a)


def herald(v=0):
    p=citizen(9,v)
    m=Motion(p,hold(9,21,15,out=39),hold(14,58,-9,out=26,turn=39),
             torso=(3,11,1),look=(9,-9,-3),free=1,greet='wave',pace=.86,phase=.28)
    a=m.work(TIME[9])
    m.arms(a,-1,{.14:hold(33,76,-1,reach=38,out=9,turn=21),
                 .3:hold(44,61,9,reach=45,out=3,turn=3),
                 .69:hold(44,62,11,reach=44,out=4,turn=-11),.82:hold(31,57,-4,reach=24,out=17)})
    m.arms(a,1,{.23:hold(44,27,0,out=78),.39:hold(21,53,6,out=46),
                .51:hold(35,47,12,out=87),.7:hold(47,31,4,out=63)})
    m.turn(a,'head',{.19:(-4,2,4),.31:(5,-4,4),.6:(8,7,-2),.81:(2,11,-3)})
    m.turn(a,'body',{.23:(1,-29,6),.38:(6,-12,3),.66:(9,27,-4),.84:(0,13,-6)})
    say(a)
    return finish(p,m,a)


def artisan(v=1):
    p=citizen(10,v)
    m=Motion(p,hold(10,24,-108,out=17,roll=-14),hold(19,54,16,reach=31,out=21),
             look=(-2,-6,5),torso=(0,13,1),greet='nod',phase=.34)
    a=m.work(TIME[10])
    m.arms(a,1,{.18:hold(19,29,-73,out=24),.32:hold(34,69,-13,out=23),
                .49:hold(39,81,-17,out=21),.66:hold(29,36,-68,out=21),
                .73:hold(21,21,-97,out=18)})
    m.arms(a,-1,{.4:hold(16,44,11,out=19,reach=23),.62:hold(3,33,0,out=21)})
    m.turn(a,'head',{.14:(-13,-13,3),.32:(3,-31,-7),.51:(-3,-26,9),
                     .73:(-14,-21,7),.85:(-7,21,-4)})
    # The page rests on the left palm. Work the graphite in short
    # strokes, lift the point, sight along the edge and re-seat it.
    r=m.work(4.8,'rubbing')
    support=hold(25,61,-9,out=5,reach=16)
    m.arms(r,-1,{0:support,.31:hold(26,62,-8,out=5,reach=16),
                 .68:hold(26,61,-9,out=4,reach=15),
                 .85:hold(29,63,-7,out=4,reach=15),1:support})
    high=hold(27,74,-13,out=3,reach=28,roll=-21)
    near=hold(31,71,-16,out=2,reach=34,roll=-29)
    far=hold(24,71,-12,out=4,reach=22,roll=-11)
    m.arms(r,1,{0:high,.05:near,.12:far,.18:near,.24:far,.295:near,.36:far,
                .402:hold(27,79,-9,out=4,reach=31,roll=-23),
                .46:near,.537:far,.606:near,.66:far,.72:near,
                .809:hold(29,85,-9,out=7,reach=20,roll=-6),
                .917:hold(27,77,-9,out=6,reach=26,roll=-7),1:high})
    m.turn(r,'head',{0:(-19,4,3),.22:(-17,-3,-2),.422:(-22,8,7),
                     .669:(-16,-6,1),.83:(-5,5,-4),1:(-19,4,3)})
    m.turn(r,'body',{0:(-9,-2,1),.43:(-12,1,1),.7:(-10,-3,3),
                     .867:(-4,-1,-2),1:(-9,-2,1)})
    m.soften(r)
    return finish(p,m,a)


def cleric(v=0):
    p=citizen(11,v)
    m=Motion(p,hold(11,51,-8,out=29),hold(19,66,-4,out=24),torso=(1,-12,-2),
             look=(9,12,4),step=11,pace=1.34,free=1,greet='bow',phase=.34)
    a=m.work(TIME[11])
    m.arms(a,1,{.19:hold(27,27,1,out=38),.36:hold(54,36,6,out=41),
                .61:hold(64,41,-6,out=48),.78:hold(31,48,13,out=36)})
    m.arms(a,-1,{.26:hold(32,66,2,out=32),.49:hold(36,72,1,reach=21),
                 .73:hold(37,68,-6,out=36)})
    m.turn(a,'censer',{.19:(11,13,19),.31:(-8,-23,-17),.47:(26,14,-24),
                       .62:(-13,-7,18),.75:(6,11,22),.89:(-6,-11,-9)})
    m.turn(a,'head',{.26:(16,-4,3),.53:(11,16,-6),.76:(-17,-3,4)})
    m.turn(a,'body',{.26:(6,-3,-4),.53:(3,17,4),.81:(-15,-1,0)})
    return finish(p,m,a)


def watch(v=1):
    p=citizen(12,v)
    m=Motion(p,hold(11,59,1,out=19,roll=-4),hold(19,57,-8,out=21,reach=41),
             look=(3,-9,-1),torso=(2,13,-2),step=25,pace=.94,phase=.28,greet='nod',free=-1)
    a=m.work(TIME[12])
    m.turn(a,'head',{.17:(1,-36,-6),.33:(-9,-34,1),.51:(0,7,4),.67:(6,39,0),.86:(-4,28,-3)})
    m.turn(a,'body',{.21:(-3,-16,-4),.49:(1,4,-3),.72:(0,24,4)})
    m.arms(a,1,{.24:hold(13,58,4,out=21,roll=-12),.59:hold(17,54,1,out=12),
                .72:hold(19,57,1,out=16,roll=-4)})
    m.arms(a,-1,{.34:hold(16,56,-6,out=24),.58:hold(74,73,6,out=11,reach=19),
                 .75:hold(71,76,13,out=13,reach=26),.82:hold(56,51,1,out=21)})
    return finish(p,m,a)


def sweeper(v=0,*,workshop=None):
    p=citizen(13,v,workshop=workshop)
    m=Motion(p,hold(6,18,-1,out=22),hold(17,54,1,out=19,roll=8),
             look=(1,17,4),torso=(-8,-13,-1),free=0,phase=.4,greet='nod')
    a=m.work(TIME[13])
    m.arms(a,-1,{.14:hold(23,43,11,out=35,roll=-17),.31:hold(28,41,7,reach=24,roll=22),
                 .51:hold(21,41,11,out=33,roll=-19),.68:hold(29,41,4,reach=24,roll=21),
                 .86:hold(21,43,10,out=21,roll=-4)})
    m.arms(a,1,{.23:hold(-8,14,7,out=27),.53:hold(8,19,10,out=31),.77:hold(-2,18,8,out=27)})
    m.turn(a,'body',{.16:(-12,13,4),.31:(-14,-19,-3),.48:(-11,19,1),.68:(-13,-16,-3),.85:(-7,6,4)})
    m.turn(a,'head',{.19:(-15,24,1),.33:(-14,-8,-3),.52:(-16,23,4),.73:(-13,3,-4)})
    a.sway('pail',(-9,6,8),.39,cycles=2)
    return finish(p,m,a)


def market(v=1,*,workshop=None):
    p=citizen(14,v,workshop=workshop)
    m=Motion(p,hold(23,46,1),hold(23,46,1),free=0,look=(6,-11,-3),
             torso=(2,19,3),step=16,phase=.36,greet='nod')
    a=m.work(TIME[14])
    m.turn(a,'head',{.19:(-13,-3,6),.32:(-11,-13,1),.58:(13,-27,-6),.77:(8,21,3),.86:(4,16,6)})
    m.turn(a,'body',{.22:(-1,-6,-2),.43:(1,4,1),.62:(0,-11,-4),.81:(2,11,4)})
    m.arms(a,1,{.19:hold(24,51,1,reach=6),.36:hold(35,65,9,reach=34),.48:hold(21,56,6,reach=19),
                .64:hold(36,68,-9,reach=14,out=39),.77:hold(26,51,1,out=24)})
    m.arms(a,-1,{.34:hold(24,47,0,reach=9),.68:hold(16,62,0,reach=9)})
    # Preserve both grip locations on the rim when a fitted jacket
    # draws the shoulder sockets closer together.
    arc={.26:(-.41,.43,-.13),.46:(-.91,.14,-.21),.67:(-1.21,.51,-.07)}
    if workshop:arc={t:(x*.68,y,z+.218) for t,(x,y,z) in arc.items()}
    m.turn(a,'apples',arc,True)
    say(a)
    return finish(p,m,a)


def noble(v=0):
    p=citizen(15,v)
    m=Motion(p,hold(-8,39,2,out=14,reach=11),hold(9,54,-2,out=16),
             torso=(5,-9,-1),look=(14,9,-4),greet='nod',free=1,step=13,pace=1.17,phase=.11)
    a=m.work(TIME[15])
    m.arms(a,1,{.19:hold(3,49,0,out=31),.36:hold(31,87,-3,reach=28),
                .48:hold(36,96,1,reach=37),.56:hold(32,87,4,reach=26),
                .62:hold(28,94,1,reach=34),.79:hold(8,51,1,out=23)})
    m.turn(a,'head',{.16:(9,-9,3),.31:(0,-36,1),.52:(-4,-19,6),.76:(13,19,1),.91:(17,11,-3)})
    m.turn(a,'body',{.31:(1,12,7),.6:(1,-4,-7),.86:(8,-16,-3)})
    return finish(p,m,a)


PEOPLE=GUILD+(banker,herald,artisan,cleric,watch,sweeper,market,noble)


def off_watch(p,i,v):
    # The pillow is the origin. Each of the four cuts rests its weight
    # differently, on a shoulder, curled round a knee or facing the ceiling.
    breath=4.32+.148*((i*5+3*v)%11)
    a=p.rig.clip('sleep',breath,True)
    tip=(-1,1,-1,1)[v]
    yaw=(7,23,36,1)[v]*tip
    a.rot('root',{0:(90,180,0)})
    a.move('root',{0:(0,2.377,25.994)})
    a.move('blink',{0:(0,-1.3,-1.13)})
    a.sway('body',(1.19,.94,.24),.1,(1,yaw,tip*1.19))
    a.sway('head',(1.61,1.97,1.06),.22,(4,tip*(21-v*3),tip*4))
    for s,k in ((-1,'left'),(1,'right')):
        arm=s==tip
        a.rot('arm_'+k,{0:((24 if arm else 12),s*(37 if arm else 8),s*5)})
        a.sway('fore_'+k,(1.22,1.46,1),.09,(51 if arm else 23,s*(28 if arm else 9),0))
        a.rot('leg_'+k,{0:((19 if arm and v in (1,2) else 3),yaw*.51,s*3)})
        a.rot('shin_'+k,{0:(-29 if arm and v in (1,2) else -6,0,0)})


def write(g):
    from folk_portraits import SAILOR,refine
    def save(p,i,v):
        assert (p.trade,p.fold)==(i,v)
        off_watch(p,i,v)
        refine(p,i,v)
        weave(p.rig,p.swatches).write(g)

    for i,actor in enumerate(PEOPLE):
        for v in range(4):save(actor(v),i,v)
    # The same dockhand in rain gear, still cut zero in saved worlds.
    save(PEOPLE[SAILOR](0,rain=True),SAILOR,0)
    from folk_workshop import CUTS
    for alias,(i,v,*_) in CUTS.items():
        save(PEOPLE[i](v,workshop=alias),i,v)
    from folk_masques import write as stage
    stage(g)
