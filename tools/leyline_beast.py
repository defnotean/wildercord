"""Vaelkhor is a walking silence. A cathedral crown floats over a bell,
with moving strips of cloak and two disconnected articulated gauntlets."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset, sin, cos, radians


def vaelkhor():
    r=Rig('trials/vaelkhor',{
        'void':'050814 091124 0d1426 111e2b 1d2938',
        'iron':'101123 23223b 343047 514258 77667a',
        'slate':'091428 152b3d 233e54 355970 568393',
        'depth':'0a1928 103344 135267 196888 328694',
        'teal':'122433 1f4450 246776 34949a 53bbc1',
        'sky':'164960 277e8d 3eacb1 7ed9d1 b4fff0',
        'umber':'291627 4b2d2e 714637 a17149 db9858',
        'gold':'482319 905127 c57f3a e8ae64 ffe5a0',
        'rim':'835021 ae7737 e6aa55 f8d683 fff1bf',
        'lamp':'095268 1ababa 7affec',
        'star':'20c2b3 86eee3 c6ffff',
    },{'lamp':'glow','star':'glow'})
    def banner(x,y):
        if x in (0,16):return 'gold',3 if y%7 else 2
        if x in (1,15) and y>16 or y==30 and x not in (5,6,10,11):return 'rim',2
        if ((x in (7,8,9) and 14<=y<=29) or (18<=y<=20 and 4<=x<=12) or
                (y in (15,23) and x in (4,12)) or (x in (6,10) and y in (14,25,26))):
            return 'rim',3 if (x+y)%7 else 2
        if x in (3,4,12,13) and y<13:return 'teal',2
        if (x+y*3)%61<2:return 'gold',2
        if x>=11:return 'depth',2 if x!=13 else 3
        return 'teal',2 if 3<x<6 or x==10 else 1
    r.texture('standard',17,33,banner)
    def tile(x,y):
        h=abs(x-10)
        if h>8:return 'depth',1
        if h>7 or y>31:return 'gold',2
        if y in (29,30):return 'rim',2
        diamond=abs((y+5)%13-6)
        if h==diamond:return 'depth' if y<10 else 'lamp',2 if y<10 else 0
        if h+abs(y-24)<8 or y==27:return 'star',1+int(h<3)
        if h==diamond-1 or h<=1:return 'star',0
        return 'lamp',1+int(y>16)+int((x//3+y//5)%5==0)
    r.texture('glass',21,35,tile)

    def chancel(x,y):
        # A second depth behind the bell. Keep the central opening dark.
        i=abs(x-15)
        if i>11:return 'slate',2 if i%3==1 else 1
        if y>22+(i%3)*2 and i in (4,7,8,9):return 'depth',1
        if i==11:return 'depth',2
        return 'void',0 if y<19 else int((x//2+y//9)%5==0)
    r.texture('recess',31,32,chancel)

    def ring_face(x,y):
        if y in (0,7):return 'rim',2
        if x%7==1:return 'gold',2
        return 'gold',3 if 3<=x%7<=5 else 1
    r.texture('voice',21,8,ring_face)
    robe=r.root.joint('mantle',0,33,0)
    bands(robe,('void','slate'),R(19.67,13.38,8.19,1.83,0,-.46),
          R(26.14,22.17,14.41,3.61,0,.38),R(50.41,29.44,20.82,4.97,0,2.64),south='standard')
    cut(robe,'void',R(19.13,10.67,6.14,.96,0,-5.79),R(51.01,25.61,10.71,1.31,0,-4.91),north='recess')
    for s,n in SIDES:
        strip(robe,'depth',(s*13.51,20.47,-1.04),(s*13.65,50.23,-1.06),3.11,9.14,end=(6.74,12.49))
        strip(robe,'iron',(s*8.77,21.97,-6.67),(s*12.21,51.72,-7.17),2.51,4.01,end=(3.17,6.11))
        strip(robe,'gold',(s*11.43,49,-10),(s*8.51,21,-9.26),.91,1.49,end=(.53,.86))
        # Thin hanging strips at unequal depths, separately hinged at the yoke.
        for i,(x,y,z,w,h) in enumerate([(13.7,49,-10.65,5.61,23.76),(12.9,30,-8.72,5.78,14.42),
                                        (8,25,-5.8,4.9,12),(4.1,22,-3,4.7,8),(11.8,44,5,8,25),
                                        (6,38,8,8,22),(16,47,-2,4.91,21)]):
            cloth=robe.joint('banner_'+n+str(i),x*s,y,z)
            mat=('teal','depth','slate','depth')[i%4]
            sides={'north':'standard'} if i in (0,1) else {'south':'standard'} if i==5 else {}
            x1=x*s
            x2=x1+s*(3.18 if i in (0,4,6) else -.7)
            z2=z+(-2.91 if i in (0,1) else .61)
            h=h*(1.06 if i in (0,2) else 1.19)
            cut(cloth,mat,R(y-h,w*.76,1.07,.21,x2,z2,.13*s),R(y+.23,w,2.19,.29,x1,z),**sides)
            strip(cloth,'gold' if i<3 else 'depth',
                  (x2-.39*w,y-h+1.27-.049*w*s,z2-.48),(x2+.39*w,y-h+1.27+.049*w*s,z2-.48),
                  .41,.56,end=(.49,.66))
            for j in range(3):
                tip=(i*3+2*j)%5+1
                xx=x2+s*(j-1)*w*.24
                strip(cloth,'rim' if j==0 and i in (0,1) else mat,
                      (xx,y-h+.87,z2-.12),(xx+s*.24,y-h-tip,z2-.29),w*.26,.94,end=(.31,.32))
    train=robe.joint('standard',0,23,-8.83)
    cut(train,'teal',R(8.31,6.76,1.97,.39,0,-9.03),R(23.34,9.41,2.27,.48,0,-9.47),north='standard')
    cut(train,'depth',R(2.26,.85,.78,.16,0,-9.01),R(10.17,5.79,1.72,.31,0,-8.99))
    bevel(train,'gold',0,8.39,-10.28,2.13,2.83,.91,.21,rz=45)
    for s,n in SIDES:
        strip(robe,'gold',(s*10.77,27.73,-9),(0,20.47,-10.86),1.27,1.51,end=(1.16,1.27))
        strip(robe,'rim',(s*10.77,27.05,-10),(0,19.74,-11.92),.54,.75)
    bevel(train,'gold',0,20.43,-11.09,2.31,2.34,1.94,.21,rz=45)
    bevel(train,'rim',0,20.43,-12.21,1.37,1.37,1.07,.21,rz=45)
    crown=robe.joint('cathedral',0,43,-1)
    bands(crown,('slate','gold','iron','depth'),
          R(40.63,31.01,19.71,4.36,0,.41),R(47.39,32.31,20.47,5.41,0,.38),
          R(48.69,32.77,21.06,5.89,0,.31),R(50.69,28.29,19.21,4.78,0,.46),
          R(54.43,20.87,15.61,3.87,0,1),east='standard',west='standard')
    for s,n in SIDES:
        crown.beam('gold',(s*18.23,39.4,-11),(0,46.86,-13.43),3.26,3.35)
        crown.beam('rim',(s*18.31,38.69,-12.76),(0,45.99,-15.22),.83,.84)
        crown.beam('umber',(s*18.86,40.21,-11.61),(0,47.85,-14),1.54,2.37)
        cut(crown,'depth',R(39.67,4.51,22.87,1.21,s*16.17,0),R(49.29,3.29,16.51,.91,s*16.54,0),east='glass',west='glass')
        crown.box('gold',s*17.41,39.74,0,3.33,2.43,24.71)
        crown.box('rim',s*18.42,40.19,-12.45,2.33,2.36,2.45,rz=45)
        for i in range(3):
            crown.box('gold',s*(6.48+4.28*i),46.78-1.6*i,-11.34,1.08,5.37,4.6)
    # Recesses between the flying buttresses spill light from both sides.
    for i,(x,y,z,w,h) in enumerate([(0,46,-11.66,7.6,13),(-8,44,-8.68,5.31,10),(8,44,-8.68,5.31,10),
                                     (-15,41,-6,4.42,12),(15,41,-6,4.42,12),
                                     (-12,48,6.7,6,8),(12,48,6.7,6,8),(0,50,7.14,8,9)]):
        tower=crown.joint('tower_'+str(i),x,y,z)
        # Arched stained glass in a pointed recess. Set the smaller
        # towers behind the central lancet and pitch each roof separately.
        front=i<5
        z=z-(2.84 if i in (1,2) else 5.31 if i in (3,4) else 0)
        h=h-(.74 if i==0 else 4.4 if i==7 else 2.71 if i in (3,4) else 1.21)
        cut(tower,'slate',R(y-.31,w,w,.61,x,z),R(y+h,w*.83,w*.85,.52,x,z),
            north='glass',south='glass')
        bevel(tower,'gold',x,y-.04,z,w+1.3,1.53,w+1.24,.16)
        for s,_ in SIDES:
            strip(tower,'gold',(x+s*w*.46,y-.28,z-w*.47),
                  (x+s*w*.39,y+h-.07,z-w*.46),.88,1.29,end=(.63,.77))
            strip(tower,'gold',(x+s*w*.45,y+h-.24,z-w*.53),
                  (x,y+h+w*.59,z-w*.53),.89,1.16,end=(.71,.88))
        cut(tower,'teal',R(y+h-.31,w*.89,w*.83,.54,x,z),
            R(y+h+w*.71,.54,.54,.14,x,z))
        cut(tower,'lamp' if front else 'depth',R(y+h-.13,w*.63,1.07,.27,x,z-w*.43),
            R(y+h+w*.42,.24,.36,.09,x,z-w*.43))
        y+=w*.41+(1.44 if i==0 else 0)
        bevel(tower,'gold',x,y+h+1.36,z,1.22,3.79,1.18,.21)
        bevel(tower,'rim',x,y+h+3.57,z,.79,3.72,.93,.19)
        if i in (0,3,4,5,6):
            bevel(tower,'rim',x,y+h+4.11,z,2.91,.83,.78)
    # The face is a hanging bell. The clapper can lag behind the swing.
    bell=crown.joint('great_bell',0,43,-10.7)
    bell.hoop('gold',0,42.43,-10.7,2.14,.91,1.2,n=8)
    bands(bell,('rim','umber','gold','gold','rim'),
          R(30.92,9.77,9.77,2.81,0,-10.82),R(31.82,9.41,9.41,2.73,0,-10.82),
          R(32.91,7.08,7.08,2.06,0,-10.82),R(36.09,6.61,6.61,1.93,0,-10.82),
          R(38.24,5.23,5.23,1.51,0,-10.82),R(40.94,2.31,2.31,.67,0,-10.82),north='voice',south='voice')
    bevel(bell,'gold',0,34.82,-14.31,1.23,1.29,.77,.19,rz=45)
    bevel(bell,'void',0,30.91,-10.82,8.89,.48,8.89,.29)
    clapper=bell.joint('clapper',0,33,-10.82)
    bevel(clapper,'gold',0,30.66,-10.82,.97,5.37,1.24,.23)
    bevel(clapper,'rim',0,28.58,-10.82,1.74,1.92,1.87,.28)
    bevel(clapper,'gold',0,28.56,-11.76,.88,.91,.56,.23,rz=45)

    crown.translate(0,8.11,0)
    for s,n in SIDES:
        x=28*s
        arm=robe.joint('vambrace_'+n,x,24,1)
        strip(arm,'depth',(s*18.41,24.31,5.36),(x,24,.31),7.41,8.11,end=(9.22,9.73))
        cut(arm,'teal',R(4.94,2.51,.87,.19,x-s*2.7,2.31),R(21.83,5.61,2.39,.41,x-s*1.71,1.87),
            north='standard')
        cut(arm,'slate',R(6.61,.63,.67,.16,x+s*1.01,3.21),R(22.11,3.87,1.76,.41,x+s*1.27,2.93))
        keel(arm,('gold','umber','rim'),(2.49,x,24,11.03,11.12,.28),(-1.47,x,24,10.22,10.31,.29),
             (-4.47,x,24,9.39,9.37,.29),(-5.86,x,24,9.62,9.61,.28))
        hand=arm.joint('palm_'+n,x,25,-7)
        if s>0:
            # The shaft and fingers turn together around the web of the
            # glove. Keep the striking edge on its independent socket.
            pole=hand.joint('halberd',28,27,-13)
            keel(hand,'umber',(-5.11,x,24.41,7.67,7.91,.27),(-10.68,x,26.17,8.6,9.71,.24))
            bevel(pole,'umber',x,26.89,-11.37,8.37,9.67,4.11,.26,rz=-4)
            for i in range(4):
                y=30.86-i*2.58
                p=(32.02,y-.48,-11.19)
                q=(31.74-.13*i,y+.32,-15.71)
                tip=(26.67+.33*i,y+.14,-16.62)
                knuckle=pole.joint('finger_right'+str(i),*p)
                strip(knuckle,'umber',p,q,2.64,2.46,end=(2.71,2.66))
                bevel(knuckle,'gold',*q,2.62,2.47,2.68,.12,ry=-9)
                second=knuckle.joint('tip_right'+str(i),*q)
                strip(second,'gold',q,tip,2.35,2.63,end=(2.29,2.61),up='rim')
                bevel(second,'rim',*tip,2.22,2.39,2.31,.23,ry=22,rz=4)
                strip(second,'umber',tip,offset(tip,-.86,-.24,2.71),2.13,2.2,
                      end=(1.83,1.66))
            strip(pole,'gold',(24.32,24.91,-10.42),(23.51,30.18,-13.17),
                  3.11,3.72,end=(2.93,3.21))
            bevel(pole,'rim',24.61,31.08,-14.38,3.96,2.74,3.27,.22,rz=21)
        else:
            # An open hand about to toll. Stagger all four fingers
            # and turn the far knuckles towards the bell.
            keel(hand,'umber',(-5.21,x,24.71,7.71,7.79,.27),(-12.27,x,26,10.17,10.43,.21))
            bevel(hand,'umber',x,25.91,-12.94,8.29,2.68,8.19,.26,rx=-90,rz=s*14)
            for i,(p,q,tip) in enumerate((
                    ((-32.36,27.04,-11.71),(-35.72,29.88,-13.52),(-35.61,32.89,-16.64)),
                    ((-31.76,29.47,-11.43),(-33.03,34.16,-12.74),(-32.39,36.44,-17.47)),
                    ((-29.13,30.46,-11.78),(-28.37,35.77,-12.62),(-27.17,37.34,-17.69)),
                    ((-26.55,29.94,-12.74),(-23.71,34.49,-13.27),(-21.37,35.87,-17.34)))):
                knuckle=hand.joint('finger_left'+str(i),*p)
                strip(knuckle,'umber',p,q,2.71,3.16,end=(2.74,3.31))
                bevel(knuckle,'gold',*q,2.83,2.74,3.25,.17,rz=i*10-11)
                second=knuckle.joint('tip_left'+str(i),*q)
                strip(second,'umber',q,tip,2.49,2.86,end=(2.38,2.77))
                bevel(second,'gold',*tip,2.82,2.91,3.23,.16,rx=-43-i*9,rz=i*14-29,up='rim')
            strip(hand,'gold',(-24.31,24.36,-11.31),(-18.64,27.5,-14.88),
                  3.67,4.29,end=(3.33,4.27))
            bevel(hand,'rim',-17.86,28.15,-17.69,3.64,3.72,4.42,.19,ry=-13,rz=-27)
    def weapon(mat,x,y,z,w,h,d,roll=0):
        target.box(mat,x,y,z,w,h,d,rz=roll)
    target=pole
    weapon('umber',28,30,-13,2.24,53,2.46)
    for y in (8,12,18,37,44,54):
        weapon('gold',28,y,-13,3.28,2.26,3.27)
    weapon('gold',28,5.57,-13,2.64,4.23,2.77)
    weapon('rim',28,2.83,-13,1.46,3.38,1.65)
    target=pole.joint("edge",28,27,-13)
    weapon('gold',28,50.33,-13,4.23,11.46,3.5)
    weapon('rim',28,58.94,-13,3.68,6.84,2.33)
    weapon('rim',28,63.43,-13,1.56,4.77,1.58)
    weapon('gold',31.36,50.19,-13,17.98,3.51,3.55)
    weapon('rim',22.66,50.19,-13,4.57,1.69,1.78)
    target.hoop('gold',30.41,50.31,-13,10.68,4.71,3.35,n=8,start=-56,stop=59)
    target.hoop('rim',30.41,50.31,-13,12.98,1.71,2.45,n=9,start=-62,stop=63)
    weapon('gold',28,50.23,-15.21,4.16,4.21,1.59,45)
    weapon('lamp',28,50.23,-16.27,2.52,2.51,.86,45)

    for name,length,amt in [('idle',4.6,1),('stride',2.28,1.63)]:
        c=r.clip(name,length,True)
        c.sway(robe,(0,1.06,0),move=True).sway(robe,(1.3,2.71,1.28),.27)
        c.sway(crown,(-1.5,-3.4,-1.73),.22)
        c.sway(train,(5*amt,-6,5),.66)
        c.sway(bell,(4,0,9),.48).sway(clapper,(-5,0,19),.33)
        c.sway(pole,(4,-5,-1.71),.71,base=(3,0,8.44))
        for s,n in SIDES:
            c.sway('vambrace_'+n,(0,1.41*amt,1.34),s*.31,
                   base=(2.33 if s>0 else -.48,8.71 if s>0 else 1.97,0),move=True)
            c.sway('palm_'+n,(3,6,3),s*.26,base=(-6,9,-28) if s<0 else ZERO)
            for i in range(7):
                c.sway('banner_'+n+str(i),(6*amt,11,s*8),.61+i*.11)
            if s<0:
                for i in range(4):
                    c.sway('finger_'+n+str(i),(-9,2,4),.39+i*.071)
                    c.sway('tip_'+n+str(i),(-13,0,0),.35+i*.071,base=(-21,-7,3))
    for name,seconds,at,cleave,ring,bind in [
        ('bell_toll_conduit',2.36,.56,16,54,24),
        ('leyline_cataclysm',3.14,.63,41,45,74),
        ('sentence',2.04,.56,88,16,38),
        ('vespers',2.16,.47,14,67,11),
        ('spires',2.48,.56,36,15,49),
        ('tithe',2.03,.43,29,34,64)]:
        c=r.clip(name,seconds)
        c.attack(robe,(5,-cleave*.24,-4),(-11,cleave*.19,3),(-4,0,0),at)
        c.attack(robe,(0,5,2),(0,1.3,-3.41),(0,.5,0),at,True)
        c.attack(crown,(11,6,0),(-15,0,0),(4,0,-6),at+.04)
        c.attack(bell,(-7,0,-ring),(-19,0,ring),(7,0,-ring*.59),at)
        c.attack(clapper,(-9,0,23),(0,0,-36),ZERO,at+.045)
        c.attack(pole,(31,0,-19),(-cleave,0,9),(-cleave*.6,0,5),at)
        c.attack(train,(-16,0,-11),(9,-3,5),(-7,7,0),at+.05)
        for s,n in SIDES:
            c.attack('vambrace_'+n,(s*5,6,6),(-s*6,2,-11),(s*1,0,-2),at,True)
            c.attack('palm_'+n,(6,-16*s,-s*13),(-8,17*s,s*16),ZERO,at)
            for i in range(7):
                c.attack('banner_'+n+str(i),(3,-s*11,s*9),(14,s*21,s*19),(-6,0,-s*3),at+.009*i)
        for i in range(4):
            c.attack('finger_left'+str(i),(9,3,-i*5),(-bind,0,0),(-bind*.6,0,0),at+.01*i)
            c.attack('tip_left'+str(i),(5,0,0),(-bind*.91,0,0),ZERO,at+.043)
        for i in range(8):
            c.attack('tower_'+str(i),(0,i%3+1,0),(0,bind*.09,0),ZERO,at+.012*i,True)
    # The gauntlet first catches the weight with the butt of the spear
    # braced in its palm. At release it carries the blade across the
    # chest. The banners and the tongue of the bell trail the arrest.
    c=r.clip('halberd_cleave',1.68)
    def sweep(joint,wind,open_,near,hit,pass_,finish,recoil,move=False,rest=ZERO):
        c.keys(joint,{0:rest,.29:wind,.445:wind,.47:open_,.536:near,
                      .59524:hit,.652:pass_,.706:finish,.831:recoil,1:rest},
               'position' if move else 'rotation')
    sweep(robe,(0,-57,-4),(0,-49,-2),(0,-7,0),(0,36,0),
          (0,78,3),(1,103,5),(0,57,4))
    sweep(robe,(0,2.75,4),(0,2.19,2),(0,-1.21,-2),(0,-2.82,-3.11),
          (0,-2.36,-3.54),(0,-1.01,-1),(0,1.37,.66),True)
    sweep('vambrace_right',(6,12,6),(6,10,3),(2,2,-1),
          (0,-1,-1.41),(-2,-2,0),(-4,1,4),(-3,9,6),True)
    sweep(pole,(-26,0,-23),(-48,0,-11),(-92,0,-3),
          (-109,0,0),(-114,-4,-7),(-112,-6,-16),(-61,14,-23))
    sweep('palm_right',(2,-2,13),(3,0,8),(0,0,0),ZERO,
          (6,-7,-5),(11,-10,-11),(4,-8,-13))
    sweep('vambrace_left',(-6,-5,-5),(-5,-5,0),(1,-1,5),(3,9,11),
          (4,11,7),(5,6,5),(-2,-3,-4),True)
    sweep('palm_left',(-43,-18,31),(-46,-20,19),(-24,-13,9),
          (-8,24,26),(9,32,31),(14,27,21),(-8,11,-7))
    sweep(crown,(-8,51,4),(-9,47,2),(-4,7,0),(4,-28,0),
          (6,-56,-3),(6,-69,-5),(-3,-44,-3))
    sweep(train,(-11,33,2),(-12,39,1),(-16,17,-6),(-14,-23,-12),
          (-11,-42,-19),(-7,-64,-11),(6,-27,11))
    sweep(bell,(0,1,-13),(0,3,-12),(-7,-6,16),(2,-8,32),
          (3,8,22),(3,5,-21),(0,0,8))
    sweep(clapper,(0,1,15),(0,3,19),(-7,-6,-15),(2,-8,-29),
          (3,8,26),(3,5,33),(0,0,-22))
    for s,n in SIDES:
        for i in range(7):
            k=i/6
            c.rot('banner_'+n+str(i),{0:ZERO,.39:(5,12,9*s),
                   .47:(1,11,11*s),.622+k*.06:(19,-43-12*k,-26),
                   .79+k*.03:(-4,27,16),1:ZERO})
    for j in range(4):
        c.rot('finger_left'+str(j),{0:ZERO,.43:(-57-3*j,2,11-j*6),.61:(8,0,0),.74:(14,4,6-j*3),1:ZERO})
        c.rot('tip_left'+str(j),{0:ZERO,.44:(-54,0,0),.63:(13,0,0),1:ZERO})
    return r.intent()
