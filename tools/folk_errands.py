"""Chores and meetings for the side streets. Hands are sampled again at
render time to put a basket between the palms and hang a bucket from a
moving wrist. A seated hip rests on the actual half-block of the stool.
"""
from folk_motion import hold, say


def arms(m, a, sign, ready, beats):
    m.arms(a, sign, {0:ready, 1:ready, **beats})


def journey(p, m):
    if p.trade in (0, 1, 9, 11):
        return
    if p.trade != 6:
        p.bend_knees()
    v=p.fold
    hand=1 if (p.trade+v)%2==0 else -1
    # These reach with the walk cycle. No leg tracks override the gait.
    a=m.work(1,'trug')
    for s in (-1,1):
        r=hold(19+s,61,-8,reach=11,out=4)
        arms(m,a,s,r,{.25:hold(22,60,-7,reach=12,out=5),
                      .55:hold(19-s,62,-9,reach=11,out=4),
                      .76:hold(23,61,-7,reach=13,out=4)})
    a.sway('body',(2,2.8,2.1),.12,(-7,0,0))
    a.sway('head',(-1.7,-2,1.1),.3,(4,0,0))
    a.sway('root',(0,.193,0),.25,(0,.18,0),2,True)
    m.soften(a,False)

    for name,arm,fold in [('handle',7,18),('guide',24,57)]:
        a=m.work(1,name)
        def lift(pitch,tilt):
            return hold(arm+pitch,fold,tilt,out=23 if name=='handle' else 27,roll=2)
        arms(m,a,1,lift(0,2),{.22:lift(-8,7),.56:lift(3,-1),.8:lift(6,-9)})
        a.sway('arm_left',(22,3,4),.05,(-2,0,-9))
        a.sway('fore_left',(8,1,1),.07,(21,0,0))
        a.sway('body',(1.4,5.8,3.4),.12,(-5,0,-3))
        a.sway('head',(-2,-5,-2),.29,(4,7*hand,1))
        a.sway('root',(0,.185,0),.25,(0,.18,0),2,True)
        m.soften(a,False)

    # Follow the row of stock, leaning in to adjust a piece. The buyer
    # checks a price, turns for a second opinion and points to a choice.
    a=m.work(4.56+v*.127,'arrange')
    m.turn(a,'body',{0:(-7,0,0),.13:(-21,15,4),.27:(-17,6,1),
                     .38:(-5,-3,0),.56:(-9,-15,-6),.77:(-18,-21,-2),1:(-7,0,0)})
    m.turn(a,'head',{0:(-9,2,0),.17:(-7,-14,4),.3:(-14,-1,1),
                     .51:(4,16,3),.74:(-17,12,2),.89:(3,-6,0),1:(-9,2,0)})
    for s in (-1,1):
        r=hold(14,36,out=11)
        arms(m,a,s,r,{.14:hold(46,13,-5,reach=23,out=21) if s==1 else hold(17,32,1,out=12),
            .29:hold(24,51,-13,reach=21,out=24),.48:hold(9,61,-7,reach=36,out=14),
            .62:hold(42,28,-1,reach=19,out=11) if s==-1 else hold(-6,53,out=15),
            .76:hold(48,7,-8,reach=16,out=8),.86:hold(21,35,out=8)})
    m.soften(a)
    a=m.work(5.21+v*.19,'consider')
    a.sway('body',(4,12*hand,1),.14,(-9,0,0))
    m.turn(a,'head',{0:(-9,0,0),.19:(-12,18*hand,4),.36:(6,23*hand,-6),
                     .48:(-9,6,-3),.62:(-12,-14*hand,1),.87:(4,13,1),1:(-9,0,0)})
    arms(m,a,hand,hold(9,21,out=6),{.13:hold(36,106,7,reach=55,out=15),
        .47:hold(29,96,14,reach=53,out=21),.62:hold(54,17,0,reach=17,out=5),
        .76:hold(31,28,1,reach=17,out=14)})
    arms(m,a,-hand,hold(-9,42,out=25),{.37:hold(-12,46,out=28),.76:hold(19,47,out=9)})
    m.soften(a)

    # Four turns of 3.2 seconds each. Make the reply with the free hand.
    for name in ('answer','attend'):
        a=m.work(3.2,name)
        voice=name=='answer'
        if voice:
            say(a)
        for s in (-1,1):
            r=hold(8,26,out=14)
            if s==hand and voice:
                arms(m,a,s,r,{.16:hold(21,74,11,reach=11,out=21),.32:hold(37,55,23,out=43),
                    .43:hold(29,42,-15,out=32),.57:hold(53,59,11,out=25),
                    .74:hold(28,21,9,reach=17,out=18),.87:hold(18,53,0,out=12)})
            elif not voice and s==hand and v!=2:
                arms(m,a,s,r,{.21:hold(24,62,3,reach=19,out=15),
                    .49:hold(43,111,7,reach=62,out=32),.77:hold(36,108,11,reach=49,out=29)})
            else:
                arms(m,a,s,r,{.19:hold(-12,42,out=27),.39:hold(8,52,0,out=17),
                       .64:hold(22,48,out=13) if voice else hold(-14,57,out=26),.81:hold(13,29,out=11)})
        m.turn(a,'body',{0:(-3,0,0),.22:(-7,-hand*5,2),.47:(3,hand*10,1),
                         .71:(-8,hand*3,3),1:(-3,0,0)})
        if voice:
            m.turn(a,'head',{0:(2,1,1),.1:(-3,-7,0),.17:(5,0,3),.35:(2,-5,7),
                .49:(8,-12,2),.67:(-8,3,0),.76:(-4,2,1),.88:(6,0,3),1:(2,1,1)})
        else:
            m.turn(a,'head',{0:(2,1,1),.18:(4,3,-7),.38:(-8,-6,1),.52:(2,-5,2),
                .62:(-12,2,0),.69:(2,-3,1),.78:(-9,3,3),.84:(3,1,0),1:(2,1,1)})
        m.soften(a)

    for name in ('give','take'):
        a=m.work(2.4,name)
        for s in (-1,1):
            close=hold(24,56,5,out=2,reach=23)
            low=hold(6,31,out=12)
            before,after=(close,low) if name=='give' else (low,close)
            m.arms(a,s,{0:before,.18:before,.385:hold(56,43,-2,out=3,reach=23),
                          .503:hold(78,14,1,out=4,reach=27),.579:hold(74,18,2,out=1,reach=25),
                          .838:after,1:after})
        m.turn(a,'body',{0:(0,0,0),.27:(-8,3,1),.48:(-17,2,0),.62:(-11,0,0),.861:(2,0,0),1:(0,0,0)})
        m.turn(a,'head',{0:(1,2,0),.27:(-8,0,3),.56:(3,0,4),.69:(-7,0,0),.84:(2,-2,0),1:(1,2,0)})
        m.soften(a)
    seated(p,m,hand)


def seated(p,m,hand):
    for name in ('study','drink','lunch'):
        a=m.work(6.21+p.fold*.23,name)
        # Bottom of thigh two units below the hip joint. The slab edge
        # comes under the thighs and leaves both shins free to swing.
        a.move('root',{0:(0,-9.59,0),1:(0,-9.59,0)})
        m.turn(a,'hem',{0:(69,0,0),.66:(74,3,0),1:(69,0,0)})
        for s,suffix in [(-1,'left'),(1,'right')]:
            knee=84+s*hand*3
            opening=-s*(16 if name=='drink' else 5)
            m.turn(a,'leg_'+suffix,{0:(knee,opening,0),.38:(knee+3,opening,0),
                                   .72:(knee-2,opening*.68,0),1:(knee,opening,0)})
            a.sway('shin_'+suffix,(9 if hand==s else 4,1,1),s*.21,(-86,0,0),2)
            a.sway('foot_'+suffix,(7,0,1),s*.31,(-4,0,0),2)
        if name=='study':
            for s in (-1,1):
                rest=hold(22,68,-9,out=4,reach=16)
                arms(m,a,s,rest,{.28:hold(28,65,-4,out=4,reach=17),
                    .36:hold(29,68,-4,out=3,reach=26 if s==hand else 15),
                    .46:hold(26,58,-14,out=4,reach=18),.81:hold(24,64,-11,out=5,reach=16)})
            m.turn(a,'head',{0:(-11,-11,-3),.19:(-13,8,1),.22:(-11,-8,1),
                .27:(-17,8,2),.34:(-21,3,3),.47:(-9,-4,3),.73:(-9,9,1),
                .8:(1,22,6),.91:(1,14,4),1:(-11,-11,-3)})
            a.sway('body',(3,-5,1.5),.12,(-12,2,0))
        else:
            high=name=='drink'
            rest=hold(19,38,0,out=13,reach=14)
            arms(m,a,1,rest,{.18:hold(26,51,0,reach=14,out=9),
                .28:hold(46,73,-6,reach=13,out=14),
                .39:hold(59,82,-17 if high else -5,reach=31,out=13),
                .46:hold(63,79,-32 if high else -11,reach=28,out=14),
                .52:hold(54,81,-28 if high else -3,reach=28,out=12),
                .61:hold(34,58,0,out=14,reach=18),.77:hold(11,46,0,out=17,reach=11)})
            arms(m,a,-1,hold(8,31,out=19),{.18:hold(2,42,out=15),
                .41:hold(-9,43,out=23),.61:hold(-2,41,out=24),.74:hold(21,52,reach=24,out=7)})
            m.turn(a,'body',{0:(-6,4,-2),.14:(-9,2,-1),.33:(-4,-4,2),
                .47:(8 if high else -1,-2,-4),.68:(-4,9,3),1:(-6,4,-2)})
            m.turn(a,'head',{0:(2,4,2),.19:(-9,-9,-2),.34:(-4,-13,-4),.47:(13 if high else 0,-12,-7),
                .55:(8,-4,0),.64:(-6,6,3),.79:(2,19,-4),1:(2,4,2)})
            a.move('mouth',{0:(0,0,0),.32:(0,0,0),.42:(0,-.61,-.21),.51:(0,-.39,-.4),
                   .54:(0,0,0),.59:(0,-.28,-.24),.61:(0,0,0),1:(0,0,0)})
        m.soften(a)
