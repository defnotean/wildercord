"""Three calls from the ring. In the gallery the merchants put down
their wares. Different spectators shift weight, recoil, wave or applaud.
"""
from folk_motion import hold,say


def gallery(p,m):
    v=p.fold
    s=1 if (p.trade+v)%2 else -1
    # Collect the hands on the rail. Follow the blade, then the eyes.
    a=m.work(3,'hush')
    m.turn(a,'body',{.13:(-9,5*s,1),.23:(-18,11*s,4*s),
                     .52:(-15,-13*s,-3*s),.74:(-13,-18*s,-2*s),.91:(-6,0,2*s)})
    m.turn(a,'head',{.09:(9,19*s,4),.21:(15,-4,-3*s),.46:(7,-24*s,2*s),
                     .68:(12,-9*s,4*s),.92:(13,10*s,0)})
    for j in (-1,1):
        high=j==s and v in (1,2)
        m.arms(a,j,{.16:hold(21,54,4,reach=13,out=11),
                    .29:hold(56,77,1,reach=36,out=27) if high else hold(19,32,0,reach=12,out=3),
                    .74:hold(58,88,4,reach=24,out=33) if high else hold(13,42,0,reach=7,out=7),
                    .88:hold(12,33,0,out=9)})
    m.soften(a)

    # One abrupt recoil. The hands come up after the shoulders.
    a=m.work(3,'gasp')
    m.turn(a,'body',{.08:(-15,4,2),.14:(14,11*s,7*s),.2:(10,-3,4*s),
                     .39:(6,-9*s,-4*s),.57:(-12,14*s,-2),.89:(-6,3,1)})
    m.turn(a,'head',{.09:(10,-5,2),.18:(-11,-11*s,-6*s),.32:(12,-4*s,3*s),
                     .56:(8,23*s,4),.77:(8,-9,3),.9:(-2,7,0)})
    for j in (-1,1):
        m.arms(a,j,{.08:hold(17,45,3,out=8),.16:hold(-9,56,-2,out=51),
                    .27:hold(48,106,25,reach=32,out=22) if j==s else hold(17,53,1,out=49),
                    .54:hold(37,92,-1,reach=34,out=21),.73:hold(9,41,6,reach=18)})
    a.move('mouth',{0:(0,0,0),.09:(0,0,0),.18:(0,-.93,-.54),
                    .42:(0,-.4,-.3),.71:(0,-.08,-.06),1:(0,0,0)})
    m.soften(a)

    a=m.work(3,'cheer')
    if v==0:
        # Meet palms four times. Pitch the wrists in slightly at contact.
        for j in (-1,1):
            keys={}
            for i in range(4):
                t=.16+.2*i
                keys[round(t-.07,2)]=hold(19,101,13,reach=4,out=32)
                keys[round(t,2)]=hold(32,76,0,reach=39,out=1,swing=13)
                keys[round(t+.021,3)]=hold(32,76,0,reach=39,out=1,swing=13)
            m.arms(a,j,keys)
        m.turn(a,'body',{.2:(-4,9,1),.38:(6,-6,3),.58:(-6,-19,1),.76:(4,3,-2)})
    elif v==1:
        # Point to the winner and turn to the next person along.
        m.arms(a,s,{.11:hold(11,92,0,out=18),.25:hold(73,9,-1,out=9),
                    .42:hold(82,6,-1,out=16),.69:hold(113,17,0,out=18),.81:hold(84,7)})
        m.arms(a,-s,{.2:hold(-7,64,0,out=26),.38:hold(19,76,0,out=16),
                     .47:hold(12,60,0,out=77),.73:hold(21,29,0,out=69)})
        m.turn(a,'body',{.18:(-14,-27*s,6*s),.4:(-8,-23*s,3*s),
                         .55:(-6,31*s,-6*s),.71:(6,35*s,5*s),.87:(-8,2,0)})
    else:
        for j in (-1,1):
            if j!=s and v==3:
                m.arms(a,j,{.31:hold(14,58,-3,out=29),.54:hold(-24,45,7,out=41),
                            .79:hold(8,44,6,out=39)})
                continue
            m.arms(a,j,{.1:hold(13,96,0,out=26),.22:hold(139,28,0,out=32),
                        .31:hold(100,51,7,out=19),.43:hold(144,26,0,out=17),
                        .58:hold(88,60,-7,out=26),.71:hold(146,28,0,out=26),
                        .8:hold(117,36,9,out=39),.92:hold(43,61,0,out=31)})
        m.turn(a,'body',{.09:(-19,6,0),.22:(6,6,6*s),.33:(-6,-11,-8*s),
                         .43:(10,1,-6*s),.56:(-11,11,5*s),.72:(9,0,4*s),.91:(-6,-3,0)})
        if v==2:
            m.turn(a,'root',{.12:(0,0,0),.21:(0,3.21,0),.28:(0,0,0),.33:(0,0,0),
                             .43:(0,3.73,0),.52:(0,0,0),.59:(0,0,0),.7:(0,2.74,0),.77:(0,0,0)},True)
            m.turn(a,'leg_left',{.18:(-24,0,-6),.31:(0,0,0),.43:(16,0,-8),.53:(0,0,0)})
            m.turn(a,'leg_right',{.18:(15,0,6),.31:(0,0,0),.43:(-21,0,4),.53:(0,0,0)})
    m.turn(a,'head',{.1:(10,-5,3),.21:(-9,-14*s,6),.38:(2,11*s,3*s),
                     .56:(-7,31*s,-9*s),.73:(-4,-16*s,6*s),.89:(5,13,1)})
    say(a)
    m.soften(a)
