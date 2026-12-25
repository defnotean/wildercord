"""Kharvok, the walking crucible. Forked pincer, counterweighted hammer,
rotating hearth and six legs moving in opposing tripods.
"""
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
        if abs(x-y)<2 or (x*17+y*9)%14<=2 and y<9:
            return 'verdigris',x%4
        if y in (5,6) and 0<x<16 and x%5:
            return 'copper',1 if y==5 else 3
        if abs(x-y)<4:
            return 'verdigris',2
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
    chassis.box('shade',0,17,0,32,9,28)
    chassis.box('iron',0,15,0,25,8,23)
    chassis.box('rust',0,18,0,26,7,34)
    # Octagonal turret with deep-set windows and brass struts.
    deck=chassis.joint('turntable',0,22,0)
    for j in range(8):
        a=45*j
        def arcbox(mat,x,y,z,w,h,d,**uv):
            deck.box(mat,x,y,z,w,h,d,ry=a,pivot=(0,22,0),**uv)
        arcbox('copper',0,21,-16,14.47,4.23,4.7,north='patina')
        arcbox('iron',0,26,-14.88,13.66,7.52,4.72)
        arcbox('shade',0,26,-17,10.29,6.34,2.41)
        arcbox('coals',0,26,-18.2,8.54,4.52,1.2)
        arcbox('flare',0,25.95,-18.89,6.54,3.47,.61)
        arcbox('white',0,25.76,-19.25,4.12,2.51,.29)
        for k in (-1,1):
            arcbox('iron',k*2.26,25.9,-19.74,.88,5.61,1.13)
            arcbox('gold',k*4.11,21,-18.45,1.19,1.21,.93)
        arcbox('rust',0,30.29,-15.63,14.32,3.41,4.48)
        arcbox('copper',0,30.94,-16.2,14.22,1.32,4.81)
        arcbox('rust',0,33.53,-12.97,12.38,4.21,4.86)
    deck.box('rust',0,33,0,22,7,22)
    deck.box('copper',0,36,0,18.91,2.81,18.9)
    deck.box('shade',0,37.11,0,16,2.24,16)
    # A vertically travelling firebox under the cap.
    pot=deck.joint('chimney',0,37,0)
    pot.box('iron',0,39.26,0,11.23,6.71,11.23)
    pot.box('coals',0,40.72,0,9.42,7.77,11.61)
    pot.box('flare',0,40.13,-5.8,6.01,4.91,.71)
    for s,n in SIDES:
        pot.box('copper',s*3.21,40.75,-6.13,1.18,7.94,1.12)
        pot.box('shade',s*5.53,40.75,-5.36,2.15,8.11,3.33)
        deck.path('iron',[(s*6,37,4),(s*9,41,5),(s*13,41,5),(s*15,37,4),(s*15,31,4)],1.86)
        deck.box('gold',s*12.38,41,5,1.52,2.56,2.56)
    pot.box('steel',0,44.47,0,13.36,2.26,13.36)
    pot.box('coals',0,45.67,0,10.15,.46,10.15)
    pot.box('flare',0,46,0,7.13,.35,7.13)
    for s,n in SIDES:
        pot.box('iron',s*5.76,46,0,1.86,2.38,13.5)
        pot.box('iron',0,46,s*5.76,9.71,2.38,1.82)
    prow=deck.joint('mask',0,23,-16)
    prow.box('steel',0,21.33,-18.62,8.53,5.11,3.88,rx=6)
    prow.box('copper',0,20.7,-21.1,6.84,3.63,2.67,rx=8)
    for s,n in SIDES:
        prow.box('shade',s*2.34,20.62,-22.16,3.58,2.34,1.87,rz=s*17)
        prow.box('flare',s*2.43,20.59,-23.28,2.69,1.16,.53,rz=s*17)
        prow.box('gold',s*4.6,17.66,-20.19,2.71,5.94,2.19,rz=-s*29)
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
            hip.box('iron',*p,8.14,7.53,7.86,ry=s*front*26)
            hip.beam('shade',p,q,5.47,5.74)
            hip.beam('copper',offset(p,y=.48),offset(q,y=.48),6.44,6.79,north='patina',up='patina')
            hip.box('gold',*q,5.73,5.67,5.56,ry=s*front*26)
            leg=hip.joint('shin_'+n+str(i),*q)
            leg.beam('iron',q,tip,6.68,7.16,lap=.58)
            leg.beam('copper',offset(q,s*.31,.42,-.25),offset(tip,s*.31,.42,-.25),
                     7.53,7.74,lap=.12,north='patina',south='patina',east='patina',west='patina')
            leg.box('verdigris',*offset(tip,y=.99),6.51,3.27,6.63,ry=s*front*26)
            foot=leg.joint('talon_'+n+str(i),*tip)
            foot.box('iron',*tip,5.38,4.19,5.31,ry=s*front*26)
            foot.beam('rust',tip,offset(toe,y=2.51),4.91,4.78)
            foot.beam('shade',offset(tip,y=-3.87),toe,3.08,2.91,lap=0)
            foot.box('copper',*offset(tip,z=-2.74),2.1,2.16,1.56,rz=45)
        arm=deck.joint('arm_'+n,s*14.54,26.31,-1.82)
        arm.beam('iron',(s*14,26.2,-1.8),(s*29.41,30.56,-6.77),5.86,5.91)
        arm.beam('copper',(s*18,27.2,-3.13),(s*24.79,29.16,-5.48),7.63,7.18,north='patina')
        arm.box('rust',s*29.34,30.36,-6.71,8.18,8.44,8.64,rz=45)
        arm.box('gold',s*29.34,30.36,-11.25,4.82,4.82,1.69,rz=45)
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
            tool.beam('rust',(-29,30,-7),(-34,37,-9),6.77)
            tool.box('steel',-34,37.8,-9,9.76,6.33,8.44,rz=13)
            tool.box('gold',-34,37.8,-14.02,5.76,5.43,1.81,rz=45)
            tool.box('coals',-34,37.8,-15.12,2.76,2.81,.85,rz=45)
            for d,claw in SIDES:
                finger=tool.joint('pincer_'+claw,-34+d*2,38.11,-9)
                path=[(-34+d*dx,y,z) for dx,y,z in [(1,39,-9),(6,43,-10),(7.17,48,-11),
                                                        (6.39,52,-12),(4,55,-12)]]
                for j,(a,b) in enumerate(zip(path,path[1:])):
                    finger.beam(('rust','copper','copper','gold')[j],a,b,5.4-j*1.17,6.31-j*1.34,lap=.92)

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
