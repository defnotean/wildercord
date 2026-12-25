"""Vaelkhor is a walking silence. A cathedral crown floats over a bell,
with moving strips of cloak and two disconnected articulated gauntlets."""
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
        'gold':'4b2e27 8d5629 c58b45 eebc6d ffe6a1',
        'rim':'835021 ae7737 e6aa55 f8d683 fff1bf',
        'lamp':'0d6385 30ddd4 b1fff5',
        'star':'3ae0da b1fff3 edfffb',
    },{'lamp':'glow','star':'glow'})
    def banner(x,y):
        if abs(x-5) in (4,5):
            return 'gold',3 if x==1 else 1
        if y in (0,1,18,19):
            return 'gold',3
        if (abs(x-5)+abs(y-10) in (3,4)) or (x==5 and 3<=y<=16):
            return 'rim',2
        if abs(x-5)==1 and y==10:
            return 'lamp',3
        if x in (2,8):
            return 'depth',2
    r.texture('standard',11,21,banner)
    def tile(x,y):
        if x in (0,8) or y in (0,15) or abs(x-4)==abs(y-7):
            return 'gold',1
        if x==4 or y==7:
            return 'star',2
        return 'lamp',1+(x+y)%3
    r.texture('glass',9,16,tile)
    def boss(x,y):
        if abs(x-6)+abs(y-6)==5:
            return 'rim',2
        if abs(x-6)+abs(y-6)<4:
            return 'lamp',2
        if x in (1,11) or y in (1,11):
            return 'gold',1
    r.texture('inlay',13,13,boss)

    robe=r.root.joint('mantle',0,33,0)
    robe.box('void',0,31,1,28,23,14)
    robe.box('slate',0,34,4.74,32,20,12.46,south='standard')
    robe.box('void',0,33,-4.1,24,19,8)
    for s,n in SIDES:
        robe.box('depth',s*14,30,-1,6.82,24,13,rz=-s*9)
        robe.box('iron',s*11.61,32.27,-6,4,22,6.21,rz=-s*4)
        robe.beam('gold',(s*11.43,40,-10),(s*8.66,21,-9.26),1.01,1.7)
        # Thin hanging strips at unequal depths, separately hinged at the yoke.
        for i,(x,y,z,w,h) in enumerate([(15,40,-7.15,5.24,22),(12.9,25,-7.32,4.78,16.41),
                                        (9,22,-5,5.9,10),(4.1,20,-3,5.7,11),(13,34,5,9,22),
                                        (6,31,8,9,21),(18,33,-2,4,15)]):
            strip=robe.joint('banner_'+n+str(i),x*s,y,z)
            mat=('teal','depth','slate','depth')[i%4]
            sides={'north':'standard'} if i in (0,3) else {'south':'standard'} if i==5 else {}
            strip.box(mat,x*s,y-h/2,z,w,h,2.81,**sides)
            strip.box('gold',x*s,y-h*.93,z,w+.48,.81,3.07)
            for j in range(3):
                tip=(i*3+2*j)%5+1
                strip.box('rim' if j==0 and i in (0,1) else mat,s*(x+(j-1)*w/3),y-h-tip*.48,
                          z,w/3,tip,1.65)
    train=robe.joint('standard',0,21,-8.83)
    train.box('teal',0,13.1,-8.53,8.57,16.37,3.49,north='standard')
    train.box('teal',0,5.33,-8.47,5.06,4.12,2.76,rz=45)
    train.box('gold',0,3.62,-8.64,2.03,3.24,2.27,rz=45)
    for s,n in SIDES:
        robe.beam('gold',(s*10.77,24.52,-9),(0,18.2,-10.86),1.83,1.64)
        robe.beam('rim',(s*10.77,23.82,-10),(0,17.28,-11.92),.6,.75)
    train.box('gold',0,18.36,-11.09,4,4,1.94,rz=45)
    train.box('lamp',0,18.36,-12.21,2.15,2.15,1.07,rz=45)
    crown=robe.joint('cathedral',0,43,-1)
    crown.box('slate',0,45,0,32,9,21)
    crown.box('gold',0,48.21,.3,34,1.73,22)
    crown.box('iron',0,50.32,.3,31,3.23,19)
    crown.box('depth',0,53.32,1,24,4.74,17)
    for s,n in SIDES:
        crown.beam('gold',(s*18.23,39.4,-11),(0,46.86,-13.43),3.26,3.35)
        crown.beam('rim',(s*18.31,38.69,-12.76),(0,45.99,-15.22),.83,.84)
        crown.beam('umber',(s*18.86,40.21,-11.61),(0,47.85,-14),1.54,2.37)
        crown.box('teal',s*16.6,44.62,0,4.53,9.23,22.87,rz=-s*5)
        crown.box('gold',s*17.41,39.74,0,3.33,2.43,24.71)
        crown.box('rim',s*18.42,40.19,-12.45,2.33,2.36,2.45,rz=45)
        for i in range(3):
            crown.box('gold',s*(6.48+4.28*i),46.78-1.6*i,-11.34,1.08,5.37,4.6)
    # Recesses between the flying buttresses spill light from both sides.
    for i,(x,y,z,w,h) in enumerate([(0,46,-11.66,7.6,13),(-8,44,-8.68,5.31,10),(8,44,-8.68,5.31,10),
                                     (-15,41,-6,4.42,12),(15,41,-6,4.42,12),
                                     (-12,48,6.7,6,8),(12,48,6.7,6,8),(0,50,7.14,8,9)]):
        tower=crown.joint('tower_'+str(i),x,y,z)
        tower.box('slate',x,y+h*.47,z,w,h,w,north='glass',south='glass')
        tower.box('gold',x,y-.04,z,w+1.3,1.53,w+1.24)
        for s,_ in SIDES:
            tower.box('gold',x+s*w*.46,y+h*.47,z-w*.47,.91,h+.23,1.49)
            tower.beam('gold',(x+s*w*.56,y+h-.26,z-w*.53),(x,y+h+w*.61,z-w*.53),1.07,1.14)
        tower.box('teal',x,y+h+1.51,z,w*.77,3.77,w*.72)
        tower.box('lamp',x,y+h+.74,z-w*.44,w*.43,1.92,1.28)
        tower.box('gold',x,y+h+3.71,z,1.63,4.39,1.68)
        tower.box('rim',x,y+h+5.91,z,.76,2.84,1.03)
        if i in (0,3,4,5,6):
            tower.box('rim',x,y+h+5.72,z,3.76,.86,.96)
    # The face is a hanging bell. The clapper can lag behind the swing.
    bell=crown.joint('great_bell',0,43,-10.7)
    bell.hoop('gold',0,42.51,-10.7,1.9,.93,1.2,n=8)
    for i,(y,w,h,mat) in enumerate([(39,5,2.23,'rim'),(37,7,2.3,'gold'),(34,8.97,4.51,'gold'),
                                    (31.44,10.61,1.49,'umber'),(30.44,12.57,1.67,'rim')]):
        bell.box(mat,0,y,-10.82,w,h,w*.83)
    bell.box('gold',0,34.33,-14.78,7.84,4.11,.84,north='inlay')
    bell.box('void',0,29.41,-10.82,10,.73,8.41)
    clapper=bell.joint('clapper',0,33,-10.82)
    clapper.box('gold',0,29.72,-10.82,1.39,6.91,1.31)
    clapper.box('rim',0,26.92,-10.82,2.6,2.74,2.71,rz=45)
    clapper.box('star',0,26.92,-12.21,1.23,1.33,.97,rz=45)

    for s,n in SIDES:
        x=28*s
        arm=robe.joint('vambrace_'+n,x,24,1)
        arm.box('depth',x,24,1,9.32,11.47,10.41,rx=-14)
        arm.box('teal',x,14,4,5.71,14.53,2.74,rx=-15,north='standard')
        arm.box('slate',x+s*3.14,17,3,3.16,11.19,2.68)
        arm.box('gold',x,23.45,-3,11.78,13.98,6.33,rz=s*15)
        arm.box('umber',x,24,-5,10.43,12.42,4.45,rz=s*15)
        arm.box('rim',x,24,-6,11.04,13.47,1.41,rz=s*15)
        hand=arm.joint('palm_'+n,x,25,-7)
        hand.box('iron',x,26,-10.92,10.64,12.36,9.67,rz=s*14)
        hand.box('gold',x,26.71,-11.63,10.79,10.21,9.62,rz=s*14,north='inlay')
        closed=s==1
        for i in range(4):
            p=(x+s*(3.81-2.54*i),30.31+(1 if i in (1,2) else 0),-11.6)
            knuckle=hand.joint('finger_'+n+str(i),*p)
            reach=4.12 if closed else 4.65
            q=offset(p,s*(1.31-i*.87) if not closed else 0,2.78 if closed else reach,
                     -2.33 if closed else -1.34)
            tip=offset(q,0,-3.51 if closed else 2.21,-3.58)
            knuckle.beam('gold',p,q,2.39,3.93)
            knuckle.box('umber',*q,2.31,2.44,3.69)
            second=knuckle.joint('tip_'+n+str(i),*q)
            second.beam('rim',q,tip,2.16,2.81)
            second.box('gold',*tip,2.12,2.3,2.63)
            if closed:
                second.box('rim',p[0],28.34,-16.69,2.28,3.69,2.46)
        hand.beam('gold',(x-s*4.72,22.56,-10.42),(x-s*7,26.3,-12.55),3.15,4.22)
        hand.box('rim',x-s*6.4,27.18,-14,3.59,3.62,4.17,rz=s*32)
    pole=r.joints['palm_right'].joint('halberd',28,27,-13)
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
        c.sway(robe,(0,1.39,0),move=True).sway(robe,(1.3,3.61,2.27),.27)
        c.sway(crown,(-1.5,-3.4,-1.73),.22)
        c.sway(train,(5*amt,-6,5),.66)
        c.sway(bell,(4,0,9),.48).sway(clapper,(-5,0,19),.33)
        c.sway(pole,(7,-5,-6),.71,base=(3,0,-11))
        for s,n in SIDES:
            c.sway('vambrace_'+n,(0,2.31*amt,1.34),s*.31,move=True)
            c.sway('palm_'+n,(3,6,3),s*.26)
            for i in range(7):
                c.sway('banner_'+n+str(i),(6*amt,11,s*8),.61+i*.11)
            if s<0:
                for i in range(4):
                    c.sway('finger_'+n+str(i),(-9,2,4),.39+i*.071)
                    c.sway('tip_'+n+str(i),(-13,0,0),.35+i*.071)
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
