"""The Storm Conductor has a pipe organ in each wing and a turbine
inside its sternum. The hanging pipes strike from the shoulder outward."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, arc, offset


def storm_conductor():
    r=Rig('overhaul/storm_conductor',{
        'ink':'090d20 171831 201d40 3b4064 5b6391',
        'blue':'0c1033 181d52 242e85 364fb1 5676de',
        'steel':'272640 44466a 6c7096 a5a4bf ffeace',
        'ivory':'6b5360 b1a3a1 e5d5cb f5e9dc fffbf1',
        'snow':'847286 b2a7ae dfdae2 fff0e1 fffffd',
        'brass':'4e2519 7e411e b4712d e29a43 ffdb77',
        'gold':'8b4825 bc7627 e7a640 ffd15d fff4ae',
        'iris':'0b69a6 21caff c2ffff',
        'bolt':'174aea 187dff 86ffff',
        'arc':'2980ed 70e1ff eaffff'
    },{'iris':'eyes','bolt':'glow','arc':'glow'})
    def pennant(x,y):
        if x in (0,10) or y in (0,21):return 'gold',3
        if x in (1,9) or y in (1,20):return 'brass',2
        if (x==5 and 8<=y<=14) or (y==11 and 3<=x<=7) or (y==12 and 4<=x<=6):return 'gold',4
        if x==5 and y==7:return 'bolt',3
        return 'blue',1+(x>3)
    def train(x,y):
        # The long runner below the jewel has a split arrow and a silver hem.
        h=abs(x-5)
        if h>=4:return 'snow',2 if h==4 else 1
        if y<24:
            if h==3:return 'gold',2
            if (h==1 and 4<=y<=14) or (h==0 and 14<=y<=16):return 'gold',3
            if (h<=1 and y==20) or (h==0 and 18<=y<=22):return 'gold',2
        if y>=28-h or (h==2 and y==24):return 'snow',2
        if y==27-h:return 'gold',2
        return 'blue',1+(x>3)
    def reed(x,y):
        if y>=21:return 'ink' if y>22 else 'blue',2
        if y in (18,19):return 'gold',2 if y==18 else 3
        if x==1:return 'snow',3
        if x==5:return 'steel',1
        return 'snow',2 if x<4 else 1
    r.texture('banner',11,22,pennant)
    r.texture('ribbon',11,30,train)
    r.texture('pipe',6,24,reed)
    chest=r.joint('thunder',0,29,0)
    keel(chest,('blue','ink','blue'),(7,0,29,7.31,10.31,.31),(1.01,0,29,14.11,15.14,.28),
         (-4.21,0,29,12.61,13.96,.29),(-7.39,0,29,9.59,10.81,.29))
    chest.hoop('brass',0,29,-7.21,6.13,2.06,4.85,12)
    chest.hoop('gold',0,29,-9.81,5.81,.91,1.52,12)
    chest.hoop('steel',0,29,-8.87,4.98,.83,2.31)
    core=chest.joint('turbine',0,29,-10)
    for k in range(8):
        a=k*45
        def swirl(mat,z,w):
            taper(core,mat,(*arc(0,29,.83,a,z),w*.67,.63),
                  (*arc(0,29,2.68,a+19,z),w,.78),
                  (*arc(0,29,4.12,a+39,z),w*.76,.54),
                  (*arc(0,29,4.77,a+54,z),w*.19,.49))
        swirl('blue',-9.06,2.01)
        swirl('bolt',-9.62,1.11)
        swirl('arc',-10.18,.46)
        bevel(chest,'brass',*arc(0,29,6.19,a,-8.92),2.41,1.79,3.86,.21,rz=a)
        bevel(chest,'gold',*arc(0,29,6.16,a,-10.78),1.31,1.37,.69,.21,rz=a)
        if k%2==0:bevel(chest,'blue',*arc(0,29,6.17,a,-11.16),.86,.79,.53,.21,rz=a)
    bevel(core,'iris',0,29,-10.53,2.65,2.64,2.66,.28,rx=-90)
    bevel(core,'arc',0,29,-11.91,1.47,.93,1.46,.28,rx=-90)
    throat=chest.joint('throat',0,35,1)
    bands(throat,('blue','ivory','snow'),R(32.19,8.51,7.85,2.21,0,.91),
          R(35.04,6.01,6.83,1.71,0,-.31),R(38.26,4.04,4.94,1.37,0,-1.38),
          R(42.71,5.53,5.27,1.64,0,-2.04))
    bevel(throat,'brass',0,35.08,-1,7.94,1.37,7.46,.29,rx=-14)
    for y,w in [(37,2.89),(38.51,2.41),(40.16,2.04)]:
        taper(throat,'snow',(0,y+1.03,-3.11,w,1.71),(0,y,-3.91,w,1.86),(0,y-1.71,-4.81,.49,.36))
    head=throat.joint('crown',0,41,-2)
    keel(head,('ivory','snow','snow'),(2.17,0,41.29,4.39,4.16,.28),(-.19,0,41.02,6.73,6.91,.29),
         (-3.76,0,40.83,5.87,5.56,.26),(-5.49,0,40.21,3.63,2.89,.27))
    keel(head,'blue',(3.13,0,43.71,6.71,2.71,.27),(-1.96,0,43.29,6.89,3.13,.26),
         (-5.79,0,42.21,2.93,2.36,.26))
    taper(head,'gold',(0,42.31,-5.81,1.21),(0,44.51,-2.69,1.62),
          (0,45.71,-.31,1.83),(0,46.39,3.01,.17))
    keel(head,'ink',(-4.73,0,39.44,3.11,1.02,.28),(-8.42,0,39.19,.78,.39,.28))
    beak=head.joint('beak',0,41.28,-5.13)
    keel(beak,('gold','gold','brass'),(-4.76,0,40.86,3.56,2.23,.23),
         (-7.08,0,40.41,2.73,1.84,.28),(-8.92,0,39.5,1.31,1.79,.23),
         (-9.36,0,38.08,.39,.54,.23))
    for s,n in SIDES:
        # The eye remains visible in profile, between a snow brow and the blue cheek bars.
        taper(head,'ink',(s*1.18,40.87,-5.83,.91,1.49),(s*2.93,41.27,-3.49,1.71,1.94),
              (s*3.51,41.06,-.39,1.27,2.34))
        bevel(head,'iris',s*3.67,41.31,-3.43,1.03,1.06,2.09,.17,rx=14)
        strip(head,'iris',(s*1.46,41.03,-5.74),(s*3.67,41.39,-3.52),.89,.94,end=(.86,.91))
        taper(head,'snow',(s*1.19,41.74,-5.83,1.06,1.26),(s*3.84,42.47,-2.27,1.39,1.51),
              (s*4.39,43.36,1.23,.87,1.03))
        strip(head,'brass',(s*1.19,41.03,-6.11),(s*.84,40.72,-7.19),.33,.31,end=(.17,.16))
        # High gold crest, a pale upper vane and three blue flight quills.
        for i,(ink,y,fall,z,w) in enumerate([('gold',44.61,1.93,5.46,1.36),
                                             ('snow',43.41,1.29,8.42,1.56),
                                             ('blue',43.03,.78,8.61,1.91),
                                             ('ivory',41.66,-.32,9.01,1.62),
                                             ('blue',40.39,-.86,7.43,1.71),
                                             ('blue',39.43,-2.91,6.23,1.83)]):
            x=s*(2.67 if i!=2 else 2.81)
            keel(head,ink,(z,s*3.87,y+fall,.26,.31,.2),(z*.52,s*3.54,y+fall*.48,1.53,w,.23),
                 (-.64,x,y,2.37,w*1.17,.23))
            if i in (1,2,5):strip(head,'steel' if i==5 else 'snow',(x,y+.37,2.12),
                                    (s*3.89,y+fall,z-.77),.77,.59,end=(.19,.24))
        for k in range(3):
            y=40.67-.73*k
            z=-2.34+1.24*k
            taper(head,'snow' if k!=1 else 'ivory',(s*3.19,y,z,1.47,1.54),
                  (s*3.53,y-.73,z+1.39,1.41,1.69),(s*(3.73-.11*k),y-1.03-k*.63,z+3.24,.19,.26))
            strip(throat,'snow' if k!=1 else 'ivory',(s*(1.53+k*.34),39.46,-3.47+k*1.84),
                  (s*(3.23+k*.44),35.71-k*.69,-4.63+k*1.82),1.96,2.11,end=(.17,.26))
        wing=chest.joint('shoulder_'+n,s*5.59,31.11,1)
        strip(wing,'brass',(s*4.92,30.31,.31),(s*16.76,34.63,2.46),3.19,5.14,end=(2.96,3.83))
        strip(wing,'gold',(s*5.11,29.87,-2.39),(s*16.91,34.16,-.61),1.31,1.17)
        strip(wing,'blue',(s*9.47,32.86,1.16),(s*19.83,40.18,3.79),4.86,5.27,end=(1.04,1.86))
        # The shoulder tiers overlap the organ. The ivory line breaks into
        # individual coverts where the wing bends.
        for i in range(4):
            u=5.76+i*2.44
            v=33.29+i*1.39
            sweep=1.21 if i!=3 else 2.11
            strip(wing,'ivory',(s*u,v,-1.31+i*.69),(s*(u+4.17),v+sweep,-.71+i*.63),
                  2.17,3.37,end=(.64,1.86))
            strip(wing,'snow',(s*(u-.21),v+.76,-1.94+i*.53),(s*(u+4.31),v+sweep+.69,-.87+i*.53),
                  1.61,2.34,end=(.24,.81))
            strip(wing,'blue',(s*u,v-1.54,-.84+i*.43),(s*(u+5.14),v+sweep-.51,.19+i*.53),
                  1.94,2.61,end=(.64,1.86))
        for i in range(3):
            strip(wing,'blue',(s*14.21,35.49+i*1.17,-.16),(s*(19.18+i*.41),36.84+i*1.73,1.91),
                  1.63,2.39,end=(.56,1.31))
            strip(wing,'gold',(s*16.71,36.81+i*1.41,.14),(s*17.29,37.06+i*1.41,.36),
                  .59,1.77)
        hand=wing.joint('wing_'+n,s*15.26,34.91,3.37)
        lengths=(5.69,9.41,13.13,17.04,20.42,23.29,20.56,18.11,16.14,13.17,10.04)
        for j,length in enumerate(lengths):
            # Bell-shaped pipes lengthen towards the wrist. Tags hang two
            # pipes beyond the longest one, with a gilt clapper below each.
            x=(7.34+j*2.39)*s
            high=29+j*.89+max(0,j-3)*.81
            low=high-length
            z=2.61+j*.46
            parent=wing if j<4 else hand
            pipe=parent.joint(f'pipe_{n}{j}',x,high,z)
            bevel(pipe,'steel',x,(high+low)/2,z,2.21,length,2.71,.17,north='pipe',south='pipe')
            mark='gold' if 6<=j<=8 else 'blue'
            bevel(pipe,mark,x,low+length*.116,z,2.42,.69,2.89)
            bevel(pipe,'brass',x,high-.04,z,2.49,2.56,3.36)
            cut(pipe,mark,R(low-1.82,1.14,1.39,.29,x,z),R(low+1.27,2.17,2.76,.51,x,z))
            bevel(pipe,'bolt',x,low-1.89,z,.96,.31,1.19)
            if j==6:
                x1=x-s*.47
                bevel(pipe,'blue',x1,low+2.13,z-2.57,4.57,8.91,.86,.12,north='banner',south='banner')
                bevel(pipe,'gold',x1,low-3.66,z-2.57,.56,3.67,.69)
                cross(pipe,'gold',s,(abs(x1)-.69,low-6.31,z-2.57,2.21,1.07,.19),
                      (abs(x1)+1.49,low-4.71,z-2.57,2.54,.97,.19))
        strip(hand,'brass',(14*s,33,2.71),(32.86*s,45.76,6.14),2.63,4.26,end=(1.69,2.71))
        strip(hand,'gold',(14*s,32.46,.46),(33.23*s,45.71,4.27),1.17,1.06,end=(.81,1.17))
        strip(hand,'gold',(15*s,35.61,2.81),(33.21*s,47.07,6.17),.83,1.71,end=(1.13,1.44))
        for j in range(4):
            parent=wing if j<2 else hand
            x=8.91+j*4.11
            y=32.33+j*1.31+max(0,j-1)*1.19
            bevel(parent,'gold',s*x,y,-1.53+.71*j,.96,4.61,1.23,.19)
            bevel(parent,'brass',s*x,y+2.13,-1.53+.71*j,1.31,.81,1.94,.21)
        rod=wing.joint('fork_'+n,s*18,36,-1.55)
        bevel(rod,'brass',s*18,41,-1.6,1.47,15.17,1.79,.26)
        for h in [35.32,42.83,46]:
            bevel(rod,'gold',s*18,h,-1.6,2.66,1.13,2.73,.26)
        for side in (-1,1):
            taper(rod,'gold',(s*18,48.03,-1.61,1.27),(s*18+2.35*side,49.11,-1.63,1.44),
                  (s*18+2.36*side,51.76,-1.62,1.49),(s*18+1.95*side,54.31,-1.61,.39))
        taper(rod,'arc',(s*18,50.11,-1.63,.21),(s*18,53.01,-1.62,.71),
              (s*18,54.86,-1.62,.31))
        # Little forked arcs run along the two charged prongs.
        charge=rod.joint('spark_'+n,s*18,54,-1.6)
        taper(charge,'arc',(18*s,52.71,-1.61,.69),(17.89*s,54.63,-1.61,.66),
              (15.7*s,54,-1.61,.39))
        taper(charge,'bolt',(18*s,53.23,-1.61,.43),(19.14*s,55.01,-1.61,.69),
              (20.3*s,54,-1.61,.39))
        charge.path('arc',[(s*x,y,-1.6) for x,y in [(15.7,54),(14,55.3),(13,54.84),(11.7,56.48)]],.61)
        charge.path('bolt',[(s*x,y,-1.6) for x,y in [(20.3,54),(22,56),(24,54.8),(25,57),(28,56.43),(30,58.9)]],.78)
        charge.beam('arc',(22*s,56,-1.6),(21.3*s,58.2,-1.7),.46)
        rod.translate(-2.71*s,-6.49,-.24)
        tail=chest.joint('train_'+n,s*2,24,3)
        def vane(root,knee,tip,w,ink,rib=False):
            # Flattened overlapping feathers with a central quill.
            x,y,z=tip
            a,b,c=knee
            cut(tail,ink,R(y,.46,.41,.11,x,z),R(b,w,1.43,.29,a,c))
            cut(tail,ink,R(b,w,1.43,.29,a,c),R(root[1],w*.71,1.47,.27,root[0],root[2]))
            if rib:
                taper(tail,'snow' if ink!='blue' else 'steel',(*offset(root,z=-.77),.36,.28),
                      (*offset(knee,z=-.77),.27,.24),(*offset(tip,y=.49,z=-.46),.13,.13))
        for i in range(4):
            y=1.87+i*2.36
            x=(4.31+i*3.31)*s
            tip=(x,y,4.36+i*.97)
            base=(s*(1.23+i*.74),22+i,2)
            knee=(x*.86,y+4.46,3.01+i*.77)
            vane(base,knee,tip,3.89,'blue',i==3)
            vane(offset(base,z=-2.28),offset(knee,y=3.11,z=-2.57),offset(tip,y=3.17,z=-2.63),
                 4.01,'ivory' if i%2 else 'snow',True)
        for i in range(3):
            x=s*(3.44+3.41*i)
            y=8.61+i*2.67
            z=-2.73+i*.31
            vane((s*(1.73+i*1.27),24.51,-2.6),(x*.81,y+2.41,z),(x,y,z+.89),4.13,
                 'blue' if i==2 else 'ivory',i==0)
            vane((s*(1.37+i*1.19),25.36,-4.01),(x*.74,y+5.79,z-1.43),(x,y+3.11,z-1.41),3.84,
                 'snow' if i!=1 else 'ivory',True)
        claw=chest.joint('talon_'+n,s*4,24,0)
        strip(claw,'ivory',(s*3.18,23.81,.91),(s*4.43,19.81,.19),3.29,3.11,end=(1.91,2.06))
        for k in range(3):
            x=s*(3.31+k*1.04)
            taper(claw,('brass','gold'),(x,20.01,.11,.96),(x,18.21,-.51,.89),(x,17.66,-1.83,.16))
    # A white fishtail point and layered scales below the central pendant.
    cut(chest,'blue',R(3.23,4.93,1.61,.31,0,-4.64),R(22.31,5.24,2.61,.41,0,-5.04),
        north='ribbon',south='ribbon')
    cut(chest,'snow',R(1.49,.26,.34,.11,0,-4.46),R(3.31,4.87,1.69,.31,0,-4.67))
    for y,w in [(16.84,2.73),(19.67,3.11),(22.23,3.56)]:
        cut(chest,'blue',R(y-2.31,.47,.61,.17,0,-7.11),R(y+1.31,w,1.42,.23,0,-6.83))
        for s,_ in SIDES:
            strip(chest,'gold',(s*w*.51,y+1.39,-7.47),(s*w*.36,y-1.47,-7.49),.61,.64)
            strip(chest,'gold',(s*w*.37,y-1.41,-7.49),(0,y-2.39,-7.41),.69,.61)
    chest.box('gold',0,22.46,-8.37,2.97,3.47,3.73,rz=45)
    chest.box('bolt',0,22.46,-10.34,1.23,1.67,1.04,rz=45)
    for clip,duration,speed in [('idle',2.94,.58),('walk',1.42,1.16)]:
        c=r.clip(clip,duration,True)
        c.sway(chest,(0,1.18*speed,0),base=(0,.69,0),move=True)
        c.sway(chest,(4,2,2),.21)
        c.sway(head,(-3.8,5.1,2),.33,(1,67 if clip=='idle' else 21,-2))
        c.sway(beak,(7,0,0),.48,cycles=2)
        c.rot(core,{k/12:(0,0,k*30) for k in range(13)})
        for s,n in SIDES:
            c.sway('shoulder_'+n,(3,5*s,13*speed*s),.18)
            c.sway('wing_'+n,(2,-6*s,13*s*speed),.09)
            c.sway('spark_'+n,(9,11,3),.13*s,cycles=4)
            c.sway('fork_'+n,(-6,5,-11*s*speed),.09)
            c.sway('train_'+n,(6,7*s,4*s),.68)
            c.sway('talon_'+n,(-6,0,-5*s),.62,(-26,0,-8*s))
            for j in range(len(lengths)): c.sway(f'pipe_{n}{j}',(6,-2,-14*s*speed),.18-j*.021)
    for i,(w,h,cast,yaw,duration) in enumerate([
        (42,29,21,0,1.61),(29,40,8,12,1.68),(13,23,7,-24,1.24),(55,-4,16,0,1.92),
        (-23,39,22,29,1.52),(37,16,41,0,1.47),(19,36,13,-31,1.33),(51,26,28,5,1.91),
        (28,18,-11,-44,1.86),(14,25,23,41,1.41),(26,-2,14,-16,1.6),(-18,27,-19,0,1.8),
        (47,54,-27,38,2.1)]):
        key='m'+str(i+1) if i<10 else ('cast','open','die')[i-10]
        c=r.clip(key,duration)
        c.attack(chest,(cast,yaw,-yaw*.4),(-cast*.83,-yaw*.77,yaw*.4),(-4,2,-5))
        c.attack(chest,(0,2,1),(0,3.26 if key=='m5' else .31,-2),ZERO,move=True)
        c.attack(head,(16,-yaw*.4,-6),(-21,0,6))
        c.attack(beak,(-12,0,0),(17,0,0))
        c.rot(core,{j/16:(0,0,j*(21+cast*.23)) for j in range(17)})
        for s,n in SIDES:
            c.attack('shoulder_'+n,(-5,-s*19,w*s+yaw*.4),(6,s*23,-h*s+yaw*.4),(-3,0,-6*s))
            c.attack('wing_'+n,(-13,s*4,-s*17),(6,-s*11,s*17),at=.6)
            c.attack('spark_'+n,(3,-16,4),(18,21,12))
            c.attack('fork_'+n,(-19,8,-s*w*.41),(-56,0,s*h*.72))
            c.attack('train_'+n,(4,0,-6*s),(-23,7*s,17*s),at=.59)
            c.attack('talon_'+n,(12,0,-8*s),(59,-s*18,3*s))
            for j in range(len(lengths)):
                c.attack(f'pipe_{n}{j}',(-7,0,-w*s*.7),(23,0,h*s*.72),at=.53+.011*j)
    return r
