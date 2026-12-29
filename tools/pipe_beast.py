"""The Storm Conductor has a pipe organ in each wing and a turbine
inside its sternum. The hanging pipes strike from the shoulder outward."""
from math import radians, cos, sin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, arc, offset


def storm_conductor():
    r=Rig('overhaul/storm_conductor',{
        'ink':'090d20 171831 201d40 3b4064 5b6391',
        'blue':'0d123d 1d2361 283b92 3d5aca 6786ec',
        'steel':'272640 44466a 6c7096 a5a4bf ffeace',
        'ivory':'805c57 ae8776 e0c5ad f6e8d3 fffbe9',
        'snow':'847286 b2a7ae dfdae2 fff0e1 fffffd',
        'brass':'4e2519 7e411e b4712d e29a43 ffdb77',
        'gold':'8b4825 bc7627 e7a640 ffd15d fff4ae',
        'iris':'0b69a6 21caff c2ffff',
        'bolt':'174aea 187dff 86ffff',
        'arc':'2980ed 70e1ff eaffff'
    },{'iris':'eyes','bolt':'glow','arc':'glow'})
    def pennant(x,y):
        if x in (0,6) or y in (0,15): return 'gold',3
        if (x==3 and 4<=y<=12) or (y==7 and 1<=x<=5) or (y==8 and 2<=x<=4): return 'gold',4
        if x==3 and y==3: return 'bolt',4
    def reed(x,y):
        if y>=21:return 'ink' if y>22 else 'blue',2
        if y in (18,19):return 'gold',2 if y==18 else 3
        if x==1:return 'snow',3
        if x==5:return 'steel',1
        return 'snow',2 if x<4 else 1
    r.texture('banner',7,16,pennant)
    r.texture('pipe',6,24,reed)
    chest=r.joint('thunder',0,29,0)
    keel(chest,('blue','ink','blue'),(9,0,29,10.29,14.64,.31),(2.31,0,29,19.81,20.71,.28),
         (-5.61,0,29,17.76,18.36,.29),(-8.71,0,29,14.19,14.39,.29))
    chest.hoop('brass',0,29,-7.5,8.56,3,5,12)
    chest.hoop('gold',0,29,-10.16,8.17,1.25,1.65,12)
    chest.hoop('steel',0,29,-9.24,6.94,1,1.9)
    core=chest.joint('turbine',0,29,-10)
    for k in range(8):
        a=k*45
        def swirl(mat,z,w):
            taper(core,mat,(*arc(0,29,1.19,a,z),w*.68,.63),
                  (*arc(0,29,3.76,a+19,z),w,.78),
                  (*arc(0,29,5.83,a+39,z),w*.76,.54),
                  (*arc(0,29,6.71,a+54,z),w*.19,.49))
        swirl('blue',-9.06,2.71)
        swirl('bolt',-9.62,1.66)
        swirl('arc',-10.18,.58)
        bevel(chest,'brass',*arc(0,29,8.33,a+22.5,-10.07),2.89,2.21,3.46,.21,rz=a+22.5)
    bevel(core,'iris',0,29,-10.53,3.73,2.64,3.71,.28,rx=-90)
    bevel(core,'arc',0,29,-11.91,2.11,.93,2.14,.28,rx=-90)
    throat=chest.joint('throat',0,35,1)
    bands(throat,('blue','ivory','snow'),R(32.19,10.61,10.11,2.67,0,.91),
          R(36.54,8.71,8.23,2.33,0,-.31),R(39.53,6.34,6.87,1.76,0,-1.68),
          R(45.11,7.37,7.21,2.23,0,-3.79))
    bevel(throat,'brass',0,37,-1,9.21,2.43,9.21,.29,rx=-14)
    head=throat.joint('crown',0,41,-2)
    keel(head,('ivory','snow','ink'),(.69,0,43,6.41,6.82,.28),(-5.34,0,43,9.91,9.06,.29),
         (-9.46,0,42.73,8.56,6.81,.28),(-11.86,0,42.31,5.21,3.91,.28))
    keel(head,'blue',(3.31,0,46.32,8.84,3.63,.27),(-6.06,0,46.02,9.96,3.84,.26),
         (-12.04,0,44.11,4.01,2.71,.26))
    taper(head,'gold',(0,44.51,-12.04,1.27),(0,47.56,-7.63,2.12),
          (0,49.21,-3.71,2.19),(0,50.78,1.67,.21))
    strip(head,'brass',(0,40.38,-10.23),(0,40.24,-15.73),3.96,1.94,end=(1.11,.69))
    beak=head.joint('beak',0,42.5,-11.46)
    keel(beak,('gold','gold','brass'),(-10.09,0,42.41,4.31,3.68,.24),
         (-13.91,0,42.17,3.56,2.34,.28),(-16.72,0,40.61,1.89,2.02,.23),
         (-17.71,0,38.82,.47,.81,.23))
    for s,n in SIDES:
        strip(head,'ink',(s*1.11,42.28,-11.66),(s*4.31,43.09,-9.36),
              2.16,1.71,end=(2.41,1.91))
        strip(head,'iris',(s*1.57,42.21,-12.64),(s*3.79,42.98,-10.82),1.04,.94,end=(.63,.51))
        strip(head,'snow',(s*1.17,43.46,-12.11),(s*6.46,45.27,-6.21),1.23,1.87,end=(1.96,2.11))
        for k in range(6):
            mat=('gold','snow','blue','steel','ivory','blue')[k]
            x=s*(3.14+k*.23)
            y=46.23-k*1.29
            taper(head,mat,(x,y,-6.14,2.31,3.11),(x+s*1.66,y+1.46-k*.52,-.81,2.73,3.52),
                  (x+s*(3.23+k*.19),y+3.11-k*1.37,5.71+(k%3)*1.27,.17,.36))
        for k in range(3):
            strip(throat,'snow' if k!=1 else 'ivory',(s*(2.1+k*.53),40.71,-5.71+k*2.17),
                  (s*(4.44+k*.57),36.87-k*.89,-6.87+k*2.32),2.46,2.67,end=(.17,.26))
        wing=chest.joint('shoulder_'+n,s*8.1,32.4,1)
        strip(wing,'brass',(s*6.5,30,0),(s*20.5,36.5,4),4.53,6.26,end=(3.34,4.36))
        strip(wing,'gold',(s*7.61,30.26,-3.45),(s*21.68,36.74,.28),1.52,1.3)
        strip(wing,'blue',(s*13.41,34.49,2.37),(s*22.31,40.76,4.51),
              5.47,7.17,end=(1.34,2.31))
        for i in range(4):
            u=8.37+i*3.43
            v=33.47+i*1.84
            strip(wing,'snow' if i<3 else 'blue',(s*u,v,-.21+i),(s*(u+6.37),v+3.41,1.43+i),
                  2.57,4.79,end=(.47,1.71))
            bevel(wing,'gold',s*(u+.9),v-1.91,-1+i,1.46,2.14,1.53,.24,rz=23*s)
        hand=wing.joint('wing_'+n,s*18,36,4)
        for j in range(8):
            # Tube lengths decrease away from the body, like the pipes of a pan flute.
            x=(12.3+j*3.48)*s
            high=30+j*1.86
            length=16.24+6.07*cos((j-1)*.486)
            low=high-length
            z=3.8+j*.89
            parent=wing if j<2 else hand
            pipe=parent.joint(f'pipe_{n}{j}',x,high,z)
            bevel(pipe,'steel',x,(high+low)/2,z,3.17,length,3.61,.17,north='pipe',south='pipe')
            bevel(pipe,'gold' if j>2 else 'blue',x,low+length*.116,z,3.46,.87,3.84)
            bevel(pipe,'brass',x,high-.04,z,3.49,3.38,4.79)
            cut(pipe,'blue',R(low-2.31,1.31,1.72,.31,x,z),R(low+1.67,2.89,3.47,.59,x,z))
            bevel(pipe,'bolt',x,low-2.31,z,1.26,.42,1.61)
            if j==4:
                x1=x-s*.71
                bevel(pipe,'blue',x1,low+1.57,z-3.17,5.46,13.41,1.03,.14,north='banner')
                bevel(pipe,'gold',x1,low-6.81,z-3.18,.67,4.24,.74)
                strip(pipe,'gold',(x1,low-8.56,z-3.18),(x1-s*1.91,low-11.17,z-3.58),
                      1.37,1.06,end=(.51,.53))
        strip(hand,'brass',(18*s,34,4),(39*s,46,10),3.64,5.04,end=(2.26,3.33))
        strip(hand,'gold',(17*s,33,1.34),(40.41*s,46.7,7.77),1.92,1.6,end=(1.46,1.58))
        strip(hand,'gold',(19*s,36.43,4),(39.76*s,48.16,9),1.11,2.42,end=(1.77,2.06))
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
        tail=chest.joint('train_'+n,s*2,24,3)
        for i in range(5):
            y=2+i*2.36
            x=(3.13+i*3.72)*s
            end=(x,y,4.71+i*1.4)
            base=(s*(1.4+i*.9),22+i,2)
            color='blue' if i%2==0 else 'ivory'
            def spray(base,end,w,mat):
                p=tuple(.33*a+.67*b for a,b in zip(base,end))
                taper(tail,mat,(*base,w*.69,1.86),(*p,w,1.84),(*end,.23,.36))
            spray(base,offset(end,y=-3.11),4.86,color)
            spray(offset(base,z=-2.27),offset(end,y=.74,z=-2.48),4.22,'ivory' if i%2 else 'snow')
            spray(offset(base,z=-3.96),offset(end,y=6.63,z=-4.39),4.18,'snow')
        for i in range(3):
            x=s*(3.36+3.23*i)
            spray((s*(1.73+i*1.28),22.63,.31),(x,6.83+i*3.17,-.8),4.79,
                  'snow' if i!=1 else 'ivory')
        claw=chest.joint('talon_'+n,s*6,24,0)
        strip(claw,'ivory',(s*5.18,23.71,-1.37),(s*6.43,17.63,-3.08),
              4.65,4.29,end=(2.71,2.91))
        for k in range(3):
            x=s*(4.91+k*1.43)
            taper(claw,('brass','gold'),(x,18.03,-3.12,1.21),(x,15.51,-4.14,1.16),(x,14.67,-5.74,.21))
    head.translate(0,2.31,-.68)
    # The central pennon steps down between the folded talons.
    cut(chest,'blue',R(-2.11,3.87,1.73,.38,0,-3.91),R(20.91,6.01,2.79,.57,0,-4.06),north='banner')
    cut(chest,'ivory',R(-5.41,.31,.27,.09,0,-3.91),R(-2.01,4.71,1.69,.41,0,-3.91))
    for s,_ in SIDES:
        strip(chest,'gold',(s*2.89,17.61,-5.71),(s*2.11,-1.81,-4.89),.61,.74,end=(.27,.41))
    chest.box('gold',0,19,-4,4.75,5.4,3.38,rz=45)
    chest.box('bolt',0,19,-6,2.21,2.65,1.7,rz=45)
    for clip,duration,speed in [('idle',2.94,.58),('walk',1.42,1.16)]:
        c=r.clip(clip,duration,True)
        c.sway(chest,(0,1.82*speed,0),move=True)
        c.sway(chest,(4,2,2),.21)
        c.sway(head,(-3.8,8.1,2),.33,(1,43 if clip=='idle' else 16,-2))
        c.sway(beak,(7,0,0),.48,cycles=2)
        c.rot(core,{k/12:(0,0,k*30) for k in range(13)})
        for s,n in SIDES:
            c.sway('shoulder_'+n,(3,5*s,18*speed*s),.18)
            c.sway('wing_'+n,(2,-6*s,13*s*speed),.09)
            c.sway('spark_'+n,(9,11,3),.13*s,cycles=4)
            c.sway('fork_'+n,(-6,5,-11*s*speed),.09)
            c.sway('train_'+n,(6,7*s,8*s),.68)
            c.sway('talon_'+n,(-6,0,-5*s),.62)
            for j in range(8): c.sway(f'pipe_{n}{j}',(6,-2,-14*s*speed),.18-j*.021)
    for i,(w,h,cast,yaw,duration) in enumerate([
        (42,29,21,0,1.61),(29,40,8,12,1.68),(13,23,7,-24,1.24),(55,-4,16,0,1.92),
        (-23,60,22,29,1.52),(37,16,41,0,1.47),(19,36,13,-31,1.33),(51,26,28,5,1.91),
        (28,18,-11,-44,1.86),(14,25,23,41,1.41),(26,-2,14,-16,1.6),(-18,27,-19,0,1.8),
        (47,54,-27,38,2.1)]):
        key='m'+str(i+1) if i<10 else ('cast','open','die')[i-10]
        c=r.clip(key,duration)
        c.attack(chest,(cast,yaw,-yaw*.4),(-cast*.83,-yaw*.77,yaw*.4),(-4,2,-5))
        c.attack(chest,(0,2,1),(0,-1,-2),ZERO,move=True)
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
            for j in range(8):
                c.attack(f'pipe_{n}{j}',(-7,0,-w*s*.7),(23,0,h*s*.72),at=.53+.011*j)
    return r
