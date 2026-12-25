"""The Gravekeeper, an empty stone coffin bearing a pair of loose doors.
A chained censer balances the iron digging blade in the opposite hand."""
from rig_art import Rig, SIDES, ZERO, arc, offset


def gravekeeper():
    r=Rig('overhaul/gravekeeper',{
        'pit':'050514 0b0918 110c20 251831 483045',
        'slate':'1c1425 33263a 46374a 68556a 967883',
        'carving':'392734 54404b 735e60 968881 c7a889',
        'porphyry':'291725 503049 784467 a76580 d08794',
        'brass':'482318 824321 b46c2c e39e4e f9cf71',
        'gold':'85422c bf7339 df9b46 f3c76b fff1a3',
        'bone':'664132 986b4c c59567 ecc88e fff4d6',
        'sinew':'33152e 502044 78245d a44276 d5769b',
        'purple':'231330 401745 671c62 8b287b ba49ad',
        'iron':'201827 382f44 5a4954 928272 bca28e',
        'glass':'43164c 792566 aa4594 ce69aa f2b1d4',
        'flame':'6910c1 c84fff f4caff',
        'stare':'a626ba f528ff ffe6fc',
        'pearl':'d039ef ffaff5 ffffff',
    },{'stare':'eyes','pearl':'eyes','flame':'glow'})
    def stone(x,y):
        if x in [0,9] or y in (0,31): return 'brass',2
        if x in [1,8]: return 'iron',3
        if y%9==2 and x in (2,7): return 'gold',3
        if y%7==4 and x==4: return 'porphyry',2
    r.texture('door',10,32,stone)
    trunk=r.joint('coffin',0,25,0)
    trunk.box('slate',0,28,2,22,34,13)
    trunk.box('pit',0,29,-4.52,18,32,4.35)
    trunk.box('iron',0,28,9,14,30,3.87)
    trunk.box('brass',0,30,11.3,1.48,26,.84)
    trunk.box('brass',0,35,11.3,13,1.31,.84)
    gaze=trunk.joint('gaze',0,34,-6.85)

    def skull(b,x,y,z,s):
        b.box('bone',x,y,z,4.34*s,3.74*s,2.91*s)
        b.box('gold',x,y-2.02*s,z,2.9*s,1.45*s,2.57*s)
        for i in [-1,1]:
            b.box('pit',x+i*1.06*s,y-.2*s,z-1.45*s,1.32*s,1.32*s,.73*s,rz=12*i)
            b.box('pit',x+i*.51*s,y-2.3*s,z-1.33*s,.37*s,1.03*s,.41*s)

    for s,n in SIDES:
        gaze.box('purple',s*2.91,33.28,-6.73,2.41,6.3,1.01)
        gaze.box('stare',s*2.91,33.31,-7.41,.99,5.07,.76)
        gaze.box('pearl',s*2.91,33.31,-7.82,1.13,1.52,.46)
        trunk.box('brass',s*8.34,28,-6.01,1.09,31,2.67)
        trunk.box('iron',s*10.1,28,-5.22,2.25,36,3.61)
        trunk.beam('slate',(s*12,43,0),(0,51,0),5.2,13.72)
        trunk.beam('carving',(s*12.33,43.7,-6),(0,51.34,-6),3.4,4.56)
        trunk.beam('gold',(s*10,42,-7.59),(0,48.31,-7.59),1.49,1.91)
        door=trunk.joint('door_'+n,s*10,31,-7)
        x=s*10.46
        door.box('slate',x,27.37,-9.13,8.98,33.63,6.32,rz=-s*9,north='door')
        door.box('carving',s*13.22,43.96,-9.24,9.59,2.36,7.45,rz=-s*9)
        door.box('brass',s*8.06,10.67,-9.24,9.21,1.61,7.25,rz=-s*9)
        door.box('gold',x,27,-12.76,.89,27,1.12,rz=-s*9)
        door.box('gold',s*11.84,35.55,-12.77,6.17,1.19,1.22,rz=-s*9)
        skull(door,x,27.8,-13.33,.87)
        chain=door.joint('chain_'+n,s*13.12,25.1,-9)
        for k in range(6):
            z=-9.6
            x=s*(13.12+.57*k)
            if k%2:
                chain.box('brass',x,24-k*3.05,z,1,4.72,2.34,rz=s*11)
            else:
                for dx in [-1,1]:
                    chain.box('iron',x+dx,24-k*3.05,z,.92,3.68,1.82,rz=s*11)
                    chain.box('iron',x,24-k*3.05+1.87*dx,z,2.35,.93,1.83,rz=s*11)
        chain.hoop('brass',s*16.7,6,-9.52,2.01,.86,1,8)
        # The two hands are suspended from the stumps of the dead king's sleeves.
        sleeve=trunk.joint('sleeve_'+n,s*9.6,31,1)
        sleeve.beam('sinew',(s*9.24,29.7,1),(s*19.84,23.18,2),7.94)
        sleeve.beam('slate',(s*14.31,25,1),(s*19.16,22.81,2),8.55,8.69)
        for k in range(3):
            sleeve.box('purple',s*(16+k*1.84),18.13-k*2,3,2.11,14-k,4.34,rz=s*11)
        hand=sleeve.joint('fist_'+n,20*s,23,1)
        hand.beam('bone',(19*s,23.37,2),(25.04*s,27.31,-5.89),4.34)
        hand.box('gold',23.64*s,26,-4.54,7.41,3.32,7.3,rx=28,rz=19*s)
        hand.box('bone',25.41*s,28.56,-7,7.41,7.93,5.65)
        for k in range(4):
            hand.box('bone',s*(22.61+k*1.82),30.23,-9.73,1.68,4.72,3.29,rz=s*(-13+k*5))
            hand.box('bone',s*(22.91+k*1.68),27.83,-11.34,1.52,2.72,2.57,rx=17)
        hand.box('bone',s*22,27,-10,2.2,3.42,2.81,rz=-32*s)
    skull(trunk,0,47,-8.1,1.69)
    for i in range(7):
        x=(i-3)*2.37
        tail=trunk.joint('burial_silk'+str(i),x,22,-7.46)
        length=[13,19,21,22,18,16,12][i]
        tail.box('sinew' if i%3 else 'purple',x,21-length/2,-7.11,3.32,length,3.71,rz=(i-3)*-6)
        tail.box('purple',x-.76,24-length*.52,-9.01,1.14,length*.73,1.2,rz=(i-3)*-5)
        tail.box('porphyry',x+.32,24-length*.61,-9.46,.61,length*.54,.81)
    hand=r.joints['fist_left']
    spade=hand.joint('spade',-25.3,29,-8)
    spade.beam('brass',(-21,8,-8),(-28.93,45,-8),2.42,2.5)
    spade.box('gold',-21,8,-8,4,4,4,rz=12)
    spade.box('gold',-27.49,38.36,-8,4.28,2.8,3.62,rz=12)
    spade.box('iron',-29,47,-8,13,12.23,3.84,rz=12)
    spade.box('carving',-30.31,53,-8,9.88,2.14,3.94,rz=12)
    spade.box('gold',-29.12,46.2,-10.12,1.22,16.27,.98,rz=12)
    spade.box('gold',-29.64,48.61,-10.43,7.86,1.17,1.01,rz=12)
    spade.box('stare',-29.64,48.61,-11.17,1.67,1.67,.76,rz=57)
    for s,n in SIDES:
        spade.box('slate',-29.12+s*6,46+s*1.26,-8,3.22,15.12,4.54,rz=12)
        spade.box('bone',-29.15+s*7.53,46+s*1.58,-8,1.33,15.55,4.84,rz=12)
    lamp=r.joints['fist_right'].joint('censer',25.33,28,-8)
    lamp.hoop('brass',25.31,23,-8,3.26,1.37,1.32,9)
    lamp.box('slate',25.32,17.68,-8,9.52,2.23,9.5)
    lamp.box('brass',25.32,19.21,-8,6.59,1.73,6.51)
    lamp.box('flame',25.32,12.7,-8,6.83,8.31,6.83)
    lamp.box('pearl',25.32,11.7,-11.39,2.68,5.66,1.25,rz=13)
    lamp.box('slate',25.32,8.14,-8,9.52,2.28,9.51)
    lamp.box('gold',25.32,6.57,-8,6.44,1.14,6.43)
    for x in [-3.91,3.91]:
        for z in [-3.91,3.91]: lamp.box('brass',25.32+x,12.76,-8+z,1.11,9,1.14)

    for clip,t,walk in [('idle',4.12,False),('walk',1.86,True)]:
        c=r.clip(clip,t,True)
        c.sway(trunk,(.51,1.25,0),move=True)
        c.sway(trunk,(8 if walk else 2,5,3),.19)
        c.sway(gaze,(.66,-.53,0),.4,move=True)
        for i in range(7): c.sway('burial_silk'+str(i),(-16 if walk else -6,3,-5),i*.09)
        c.sway(lamp,(9,6,11),.38)
        c.sway(spade,(-3,4,-3),.65)
        for s,n in SIDES:
            c.sway('chain_'+n,(10 if walk else 4,3,7),.53+s*.04)
            c.sway('door_'+n,(1,7*s,s*2),.18)
            c.sway('sleeve_'+n,(5,4*s,3*s),s*.25)
            c.sway('fist_'+n,(4,5,-3*s),.25)
    for name,spadeArc,yaw,left,right,seal,tip,duration in [
        ('m1',82,46,51,-19,14,8,1.65),('m2',37,28,31,-15,-9,4,1.68),
        ('m3',13,0,14,14,-48,1,1.4),('m4',26,-6,13,8,22,6,1.58),
        ('m5',9,0,16,22,38,-15,1.6),('m6',19,4,-17,32,-34,15,2.14),
        ('m7',61,-27,17,41,23,11,1.76),('m8',12,-9,-9,58,16,24,1.7),
        ('m9',53,-48,35,36,17,9,1.32),('m10',22,3,35,-22,46,-1,1.51),
        ('m11',45,9,26,12,-22,4,1.34),('m12',7,-14,51,57,32,-21,2.26),
        ('m13',26,0,-11,18,7,14,1.56),('cast',9,6,18,44,27,-15,1.89),
        ('open',29,4,19,11,46,-18,1.63),('die',41,-14,-6,-8,53,-46,2.42)]:
        c=r.clip(name,duration)
        c.attack(trunk,(tip,-yaw,5),(-tip*.7,yaw,-8),(5,6,0))
        c.attack(trunk,(0,2.6,2),(0,-1.72,-3),(0,0,-.63),move=True)
        c.attack(gaze,(.93,0,0),(-.76,.8,-2),ZERO,move=True)
        # The heavy blade moves before the loose lantern. A torsional wind-up
        # turns the biting edge of the spade across the front of the coffin.
        c.attack(spade,(-14,0,spadeArc*.7),(-20,-spadeArc*.5,-spadeArc),(3,27,-9),at=.57)
        c.attack(lamp,(-23,12,2),(41,-16,-21),(-5,4,14),at=.67)
        for s,n in SIDES:
            strength=left if s<0 else right
            c.attack('sleeve_'+n,(-strength*.3,13*s,strength*s),(-19,-54*s,5*s))
            c.attack('fist_'+n,(32,-13*s,9*s),(-19,3,-21*s))
            c.attack('door_'+n,(3,seal*s,-s*3),(1,-s*27,s*6))
            c.attack('chain_'+n,(16,21,3*s),(-26,19*s,-13*s),(11,3,5),at=.65)
        for i in range(7):
            c.attack('burial_silk'+str(i),(-7,-13,12),(26,5,-11),at=.59+i*.01)
    return r
