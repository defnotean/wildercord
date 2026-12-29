"""Kharvok, the walking crucible. Forked pincer, counterweighted hammer,
rotating hearth and six legs moving in opposing tripods.
"""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset, sin, cos, radians, pi


def kharvok():
    r=Rig('trials/kharvok',{
        'shade':'160e19 241724 33212b 482936 704151',
        'steel':'1f1625 342634 4f3b47 735765 a48d85',
        'iron':'1c1115 341f27 543235 764744 a26453',
        'copper':'4e1e24 823226 b54c2f d87749 f99e6b',
        'rust':'381822 542326 83332c ae5040 d87e61',
        'gold':'70301b ab5523 d78739 f7ae56 ffe59b',
        'verdigris':'183033 25504c 32766b 62987c 99c59e',
        'scar':'232334 503346 846456 bd8462 e1a964',
        'coals':'9c1e06 ff5f05 ffa81f',
        'flare':'ea530a ffbd13 fff382',
        'white':'ffb335 fff087 fffbdc',
    },{'coals':'glow','flare':'glow','white':'glow'})
    def patina(x,y):
        if x in (1,14) and y in (1,10):
            return 'gold',3
        # Broad worn patches on the old copper, held by four pins.
        if y in (0,11):return 'copper',3 if not y else 1
        if (x-7-(y//3))**2+(y-6)**2<15 or (x+2*y)%23==0 or x<4 and y in (5,6,7):
            return 'verdigris',2+(x*3+y*11)%13//10
        return 'copper',2 if y<9 and (x+y*2)%19>1 else 1
    def scar(x,y):
        if x in (3,22) and y in (2,11):
            return 'gold',2
        if (x in (12,13) and 3<=y<=10 or y in (5,6) and 7<=x<=18 or
                x in (9,16) and y in (4,7)):
            return 'gold',3
        if y==1 or y==12:
            return 'scar',2
        if (x-2*y)%7<2 and (x*7+y)%13<4:
            return 'scar',1
    r.texture('patina',16,12,patina)
    r.texture('stamp',26,14,scar)
    chassis=r.root.joint('chassis',0,17,0)
    bands(chassis,('shade','iron','rust'),R(10.48,16.4,17.2,4.37),R(12.82,25.41,25.72,6.15),
          R(16.89,32.47,30.24,7.51),R(20.48,33.36,33.36,8.5))
    # Octagonal turret with deep-set windows and brass struts.
    deck=chassis.joint('turntable',0,22,0)
    for j in range(8):
        a=45*j
        def arcbox(mat,x,y,z,w,h,d,**uv):
            deck.box(mat,x,y,z,w,h,d,ry=a,pivot=(0,22,0),**uv)
        arcbox('copper',0,21,-16,14.47,4.23,4.7)
        arcbox('iron',0,26,-14.88,13.66,7.52,4.72)
        arcbox('shade',0,26,-17,10.29,6.34,2.41)
        arcbox('coals',0,26,-18.2,8.54,4.52,1.2)
        arcbox('flare',0,25.95,-18.89,6.54,3.47,.61)
        arcbox('white',0,25.76,-19.25,4.12,2.51,.29)
        for k in (-1,1):
            arcbox('iron',k*6.71,24.89,-18.57,.71,12.73,.74)
            arcbox('gold',k*5.4,30.32,-18.16,.76,.81,.69)
            arcbox('iron',k*2.26,25.9,-19.74,.88,5.61,1.13)
            arcbox('gold',k*4.11,21,-18.45,1.19,1.21,.93)
        arcbox('rust',0,30.29,-15.63,14.32,3.41,4.48)
        arcbox('copper',0,30.94,-16.2,14.22,1.32,4.81)
        arcbox('rust',0,33.53,-12.97,12.38,4.21,4.86)
    bands(deck,('iron','copper','rust','copper'),R(31.51,28.3,28.3,8.29),
          R(33.3,27.28,27.28,8.08),R(35.61,20.69,20.69,6.1),
          R(36.22,17.87,17.87,5.19),R(37.18,15.49,15.49,4.58))
    # Exhaust baffles descend in steps behind the ring. Their irregular
    # heights leave the chimney and travelling firebox unobstructed.
    for s,n in SIDES:
        for j in range(4):
            height=(5.4,8.28,6.65,9.72)[j]
            x=s*(15.24-j*2.84)
            z=2.11+j*2.67
            bevel(deck,'iron',x,31.61+height*.5,z,2.61,height,3.08,.18)
            bevel(deck,'steel',x,31.58+height,z,2.69,.51,3.15,.15)
        taper(deck,'iron',(s*5.04,39.51,4,1.04),(s*7.41,41.01,4.41,1.04),
              (s*11.73,41.01,4.21,1.04),(s*12.49,40.44,4.18,1.07),(s*12.49,34.31,4.13,1.07))
        bevel(deck,'gold',s*10.62,41,4.29,1.12,1.56,1.56)
    pot=deck.joint('chimney',0,37,0)
    bands(pot,('iron','coals','rust','iron','steel'),
          R(35.49,13.64,13.64,3.78),R(37.87,12.83,12.83,3.77),
          R(41.69,11.46,11.46,3.38),R(42.7,10.83,10.83,3.09),
          R(48.93,10.74,10.74,3.07),R(50.58,12.31,12.31,3.54))
    for j in range(8):
        bevel(pot,'copper',2.51,39.67,-5.54,.97,4.03,1.49,.21,ry=j*45,pivot=(0,39.67,0))
        bevel(pot,'flare',-.36,39.71,-5.89,3.31,3.53,.76,.17,ry=j*45,pivot=(0,39.67,0))
        bevel(pot,'shade',2.14,45.78,-4.87,.53,6.09,.73,.18,ry=j*45,pivot=(0,45.78,0))
    bevel(pot,'coals',0,50.58,0,10.16,.48,10.16,.27)
    bevel(pot,'flare',0,50.91,0,7.63,.36,7.63,.27)
    prow=deck.joint('mask',0,23,-16)
    bevel(prow,'steel',0,20.79,-18.21,7.21,5.91,3.81,.18,rx=7)
    bevel(prow,'copper',0,20.42,-19.12,5.38,4.46,3.09,.18,rx=8)
    bevel(prow,'rust',0,20.37,-20.72,2.19,2.17,.81,.21)
    for s,n in SIDES:
        bevel(prow,'gold',s*1.88,20.99,-20.71,.69,.69,.71,.22)
        # Fore, middle and aft leg pairs do not share pivots, so they
        # can lift in two alternating tripods while the turret turns.
        for i in range(3):
            front=1-i
            z=-11*front
            x=s*(12.1 if front else 15)
            hip=chassis.joint('hip_'+n+str(i),x,16.97,z)
            p=(x,16.97,z)
            q=(x+s*(9.7 if front else 12.6),18.31,z-6.61*front)
            tip=offset(q,s*5.48,-8.51,-7*front)
            toe=offset(tip,s*.91,-9.41,-2.22*front)
            bevel(hip,'iron',*p,7.12,6.85,7.1,.24,ry=s*front*26)
            strip(hip,'shade',p,q,5.09,5.54,end=(4.62,4.95))
            strip(hip,'rust',offset(p,y=.79),offset(q,y=.87),4.92,5.37,end=(4.01,4.61))
            bevel(hip,'gold',*q,5.33,5.27,5.14,.25,ry=s*front*26)
            leg=hip.joint('shin_'+n+str(i),*q)
            mid=tuple((a+b)*.5 for a,b in zip(q,tip))
            strip(leg,'iron',q,tip,5.69,6.06,end=(4.58,4.95),lap=.6)
            for a,b,w,u in [(q,mid,7.66,6.94),(mid,tip,6.58,5.69)]:
                strip(leg,'copper',offset(a,s*.31,.67,-.14),offset(b,s*.31,.49,-.14),
                      w,w+.26,end=(u,u+.41),lap=.38,north='patina',south='patina',east='patina',west='patina')
            strip(leg,'rust',offset(mid,y=.69),offset(mid,y=-.61),7.34,7.41,end=(7.01,7.19))
            bevel(leg,'gold',*offset(mid,z=-3.57),1.62,1.61,1.12,.29)
            foot=leg.joint('talon_'+n+str(i),*tip)
            x2,y2,z2=toe
            # Asymmetric load points break up the silhouette of the six
            # walking legs without moving a hip, knee or ankle pivot.
            x2+=s*(-3.71,1.73,-1.04)[i]
            bands(foot,('rust','copper','iron'),
                  R(.02,1.67,2.09,.38,x2,z2),
                  R(4.87,2.87,3.09,.61,(x2+tip[0])*.5,z2+front),
                  R(tip[1]-.16,5.14,5.37,.81,tip[0],tip[2]),
                  R(tip[1]+2.37,5.58,5.49,1.06,tip[0],tip[2]))
            bevel(foot,'copper',*offset(tip,z=-2.74),1.73,1.71,1.27,.25,rz=45)
        arm=deck.joint('arm_'+n,s*14.54,26.31,-1.82)
        strip(arm,'iron',(s*14,26.2,-1.8),(s*29.41,30.56,-6.77),4.81,5.17,end=(4.22,4.73))
        strip(arm,'gold',(s*18,27.2,-3.13),(s*21.04,28.13,-4.31),6.92,7.41,end=(6.75,7.12))
        bevel(arm,'gold',s*19.61,27.73,-7.33,1.45,1.51,1.04,.27)
        bevel(arm,'rust',s*29.34,30.36,-6.71,7.12,7.79,8.28,.25,rz=45)
        bevel(arm,'gold',s*29.34,30.36,-11.06,4.1,1.59,4.13,.29,rx=-90)
        bevel(arm,'iron',s*29.34,30.36,-11.93,2.21,.73,2.19,.29,rx=-90)
        tool=arm.joint('tool_'+n,s*29.34,30.36,-6.71)
        if s==1:
            # Throwing arm with a broad grooved head. The smaller upper
            # handle and the bronze rings rotate with the pivot.
            haft=tool.joint('counterturn',29.34,30.36,-6.71)
            target=haft
            def hammer(mat,x,y,w,h,d,**surfaces):
                target.box(mat,x,y,-6.77,w,h,d,rz=-19,pivot=(29.34,30.36,-6.71),**surfaces)
            hammer('shade',29.34,39.51,5.33,23.61,5.49)
            for y in (36.23,43.76,48.21):
                hammer('gold',29.34,y,7.37,2.78,7.87)
            target=haft.joint('edge',29.34,30.36,-6.71)
            hammer('iron',29.34,49.88,10,6.49,9.84)
            hammer('steel',29.34,55.31,22.35,9.34,13.44,north='stamp',south='stamp')
            hammer('iron',29.34,60.2,26.57,2.73,16.74)
            hammer('scar',29.34,61.39,26.74,.77,16.93)
            for side in (-1,1):
                hammer('gold',29.34+side*8.32,51.11,2.41,2.89,15.26)
        else:
            strip(tool,'rust',(-29,30,-7),(-34,37,-9),6.02,6.13,end=(5.01,5.78))
            bevel(tool,'iron',-34,37.8,-9,8.42,6.81,8.16,.28,rz=13)
            bevel(tool,'gold',-34,37.8,-13.78,5.41,1.81,5.43,.29,rx=-90)
            bevel(tool,'rust',-34,37.8,-14.94,3.13,.81,3.17,.29,rx=-90)
            for d,claw in SIDES:
                finger=tool.joint('pincer_'+claw,-34+d*2,38.11,-9)
                def prong(x,y,z,w):return -34+d*x,y,z,w,w*1.24
                taper(finger,('iron','rust','copper','copper','rust','copper'),
                      prong(1,39,-9,4.56),prong(6.13,42.37,-10,5.51),
                      prong(7.86,45.49,-10.69,5.63),prong(8.01,49.67,-11.69,4.47),
                      prong(6.81,53.03,-12.41,3.24),prong(5.39,55.27,-12.19,2.23),
                      prong(3.19,56.72,-12.08,.21))
                strip(finger,'rust',(-34+d*6.57,45.16,-10.69),(-34+d*3.87,47.34,-11.09),
                      2.33,3.74,end=(.19,.57))

    for name,tempo in [('idle',3.19),('stride',1.36)]:
        c=r.clip(name,tempo,True)
        c.sway(deck,(0,1.13,0),move=True).sway(deck,(1.8,7,1.2),.24)
        c.sway(pot,(0,1.12,0),.36,cycles=2,move=True)
        c.sway(prow,(6,3,-4),.1)
        for s,n in SIDES:
            c.sway('arm_'+n,(5,2,-s*5.42),.31+s*.06)
            c.sway('tool_'+n,(4*s,7,s*8),.19)
            c.sway('pincer_'+n,(0,0,s*6),.44)
            if name=='stride':
                for i in range(3):
                    phase=(i+(1 if s>0 else 0))%2
                    gait=[(0,0,-4.5),(.25,0,.24),(.50,0,4.5),(.6,2.71,4.9),
                          (.75,5.61,0),(.92,2.41,-4.15),(1,0,-4.5)]
                    keys={round((t+.5*phase)%1,3):(s*1.67*h/5,h,z) for t,h,z in gait}
                    keys[1]=keys[0]
                    c.move('hip_'+n+str(i),keys)
                    c.rot('shin_'+n+str(i),{t:(0,0,s*pos[1]*1.6) for t,pos in keys.items()})
                    c.rot('talon_'+n+str(i),{t:(0,0,-s*pos[1]*3.23) for t,pos in keys.items()})
    for name,duration,at,hammer,clamp,turn,pressure in [
        ('chain_shackle',2.12,.48,18,78,-31,3),
        ('crucible_meltdown',3.1,.66,31,46,0,10),
        ('riveter',1.93,.48,115,22,-28,4),
        ('slag_walk',1.57,.55,54,68,21,6),
        ('shear_press',1.61,.57,88,79,24,2),
        ('bellows_burst',2.09,.56,21,28,0,9)]:
        c=r.clip(name,duration)
        c.attack(deck,(4,-turn,3),(-3,turn,-4),(3,4,1),at)
        c.attack(deck,(0,1.43,.5),(0,-2.43,-.86),ZERO,at,True)
        c.attack('arm_right',(13,12,21),(18,26,-14),(1,4,-6),at)
        c.attack('tool_right',(27,11,21),(-hammer+16,-12,-12),(-hammer*.41,0,6),at)
        c.attack('arm_left',(18,8,-16),(7,-28,11),(2,-5,7),at)
        c.attack('tool_left',(12,4,13),(-clamp,-7,-13),(-clamp*.76,0,-9),at)
        c.attack(pot,(0,pressure,0),(0,0,0),(0,pressure*.45,0),at,True)
        c.attack(prow,(21,12,4),(-16,-18,-11),(5,0,0),at)
        for s,n in SIDES:
            c.attack('pincer_'+n,(0,0,-21*s),(0,0,12*s),(0,0,7*s),at)
            for i in range(3):
                c.attack('hip_'+n+str(i),(0,4*s,0),(0,-s*4,0),ZERO,at-.03*i)
    # A right-to-centre piston. The feet clamp first. Pressure rises
    # while the upper turntable traverses. The head lands before the
    # delayed ground fracture and stays embedded for the warning.
    c=r.clip('anvil_shatter',2.5)
    def press(joint,braced,open_,near,hit,spring,move=False):
        c.keys(joint,{0:ZERO,.17:braced,.298:braced,.322:open_,
                      .367:near,.4:hit,.438:spring,.49:hit,.674:hit,
                      .815:tuple((a+b)*.5 for a,b in zip(open_,hit)),1:ZERO},
               'position' if move else 'rotation')
    press(deck,(0,-19,0),(0,3,0),(0,22,0),(0,30,0),(0,32,0))
    press(deck,(0,3,1),(0,1,-1),(0,-1,-2),(0,-1,-3),(0,1,-2),True)
    press('arm_right',(6,17,21),(0,24,9),(0,38,1),(0,45,0),(0,46,0))
    press('tool_right',(20,-11,-9),(-51,-22,-6),(-104,-35,-2),
          (-151,-40,0),(-147,-40,0))
    c.rot('counterturn',{0:ZERO,.255:(0,0,19),.69:(0,0,19),1:ZERO})
    press('arm_left',(3,8,-18),(7,-23,-11),(7,-37,6),(16,-52,19),(21,-54,17))
    press('tool_left',(-51,2,13),(-38,4,6),(-15,-7,-13),(2,7,-32),(-4,9,-22))
    press(prow,(21,18,4),(11,3,3),(1,-20,1),(-16,-30,0),(-19,-32,-3))
    press(pot,(0,7,0),(0,9,0),(0,8,0),ZERO,(0,6,0),True)
    for s,n in SIDES:
        press('pincer_'+n,(0,0,-14*s),(0,0,-19*s),(0,0,12*s),(0,0,9*s),(0,0,14*s))
        for i in range(3):
            c.move('hip_'+n+str(i),{0:ZERO,.08+i*.037:(2.1*s,2.1,0),
                    .14+i*.042:(3*s,-.4,0),.4:(3*s,-.5,0),.683:(3*s,-.43,0),1:ZERO})
            c.rot('talon_'+n+str(i),{0:ZERO,.22:(0,0,s*9),.62:(0,0,s*9),1:ZERO})
    return r.intent()
