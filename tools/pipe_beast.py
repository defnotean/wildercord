"""The Storm Conductor has a pipe organ in each wing and a turbine
inside its sternum. The hanging pipes strike from the shoulder outward."""
from math import radians, cos, sin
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
        if y>11: return ('brass' if y==12 else 'ink'),2
        if x==1: return 'snow',4
        if x==3: return 'steel',1
    r.texture('banner',7,16,pennant)
    r.texture('pipe',4,14,reed)
    chest=r.joint('thunder',0,29,0)
    chest.box('ink',0,28.5,1,17,15,14,rz=45)
    chest.box('blue',0,28.4,1,14,19.1,14.65)
    chest.box('ink',0,29,-6,13.75,13.75,4.14)
    chest.hoop('brass',0,29,-7.5,8.56,3,5,12)
    chest.hoop('gold',0,29,-10.16,8.17,1.25,1.65,12)
    chest.hoop('steel',0,29,-9.24,6.94,1,1.9)
    core=chest.joint('turbine',0,29,-10)
    for k in range(8):
        a=k*45
        core.beam('blue',arc(0,29,2.23,a,-9.65),arc(0,29,6.59,a+27,-9.65),2.36,1.4)
        core.beam('bolt',arc(0,29,2.09,a,-10.43),arc(0,29,6,a+22,-10.43),1.42,.69)
    core.box('arc',0,29,-10.53,3.46,3.46,3.53,rz=45)
    throat=chest.joint('throat',0,35,1)
    throat.beam('ivory',(0,33,1),(0,42,-3),8.36,9)
    throat.beam('blue',(0,32,3),(0,42,-1),9.12,6)
    throat.box('brass',0,37,-1,11,2.51,10,rx=-14)
    head=throat.joint('crown',0,41,-2)
    head.box('ivory',0,42.4,-5.24,11,9.66,11.41)
    head.box('blue',0,46.2,-4,10,4,11.71,rx=8)
    head.box('gold',0,47,-4,2.15,3.21,12.38,rx=8)
    head.box('ink',0,42.17,-10.57,10.17,4.18,3)
    head.box('brass',0,40.31,-12.4,4.96,2.53,6.46,rx=9)
    beak=head.joint('beak',0,42.5,-11.46)
    beak.box('gold',0,42.37,-13.9,4.64,2.99,6.33,rx=9)
    beak.box('gold',0,41.15,-16.88,2.91,2.86,3.11,rx=29)
    beak.box('brass',0,39.85,-18.1,1.55,1.85,1.37,rx=21)
    for s,n in SIDES:
        head.box('iris',3.45*s,42.52,-12.17,3.43,1.64,.61,rz=s*25)
        head.box('snow',3.86*s,44.3,-10.57,7.66,2.49,5.43,rz=s*22)
        for k in range(4):
            head.beam(('gold','snow','blue','ivory')[k],(s*4.23,46.3-k*1.79,-6),
                (s*(6.73+k*.68),50-k*3.46,3+k*1.6),2.72,2.86)
        wing=chest.joint('shoulder_'+n,s*8.1,32.4,1)
        wing.beam('brass',(s*6.5,30,0),(s*20.5,36.5,4),4.53,6.26)
        wing.beam('gold',(s*7.61,30.26,-3.45),(s*21.68,36.74,.28),1.52,1.3)
        wing.box('blue',s*16.75,35.65,3.25,8.55,7.24,7.3,rz=27*s)
        for i in range(3):
            wing.box('snow',s*(9.65+3.54*i),34.7+1.87*i,1+i,5.9,2.42,6.7,rz=27*s)
            wing.box('gold',s*(10.71+3.51*i),32+i*1.76,-1+i,1.85,2.73,1.4,rz=27*s)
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
            pipe.box('steel',x,(high+low)/2,z,3.11,length,3.74,north='pipe')
            pipe.box('gold',x,low+length*.116,z,3.48,1.04,4.04)
            pipe.box('brass',x,high-.04,z,3.69,3.66,5.05)
            pipe.box('blue',x,low-.15,z,2.74,1.56,3.45)
            pipe.box('bolt',x,low-.94,z,1.5,.49,1.41)
            if j in [1,6]:
                pipe.box('blue',x,low+2.6,z-2.32,4.24,12.45,.98,north='banner')
        hand.beam('blue',(18*s,34,4),(39*s,46,10),4.72,5.11)
        hand.beam('gold',(17*s,33,1.34),(40.41*s,46.7,7.77),1.92,1.6)
        hand.beam('snow',(19*s,36.43,4),(36*s,45.79,9),2.04,3.4)
        rod=wing.joint('fork_'+n,s*18,36,-1.55)
        rod.box('brass',s*18,41,-1.6,1.61,15.1,1.84)
        for h in [35.32,42.83,46]:
            rod.box('gold',s*18,h,-1.6,2.85,1.38,2.94)
        rod.box('gold',s*18,48.3,-1.6,6.02,1.55,2.23)
        for side in [-1,1]:
            rod.box('gold',s*18+2.29*side,51,-1.6,1.63,5.9,1.62)
            rod.box('arc',s*18+2.29*side,54,-1.6,1.44,1.65,1.55)
        rod.box('bolt',s*18,51,-1.6,1.87,1.92,2.27,rz=45)
        # Little forked arcs run along the two charged prongs.
        charge=rod.joint('spark_'+n,s*18,54,-1.6)
        charge.path('arc',[(s*x,y,-1.6) for x,y in [(15.7,54),(14,55.3),(13,54.84),(11.7,56.48)]],.61)
        charge.path('bolt',[(s*x,y,-1.6) for x,y in [(20.3,54),(22,56),(24,54.8),(25,57),(28,56.43),(30,58.9)]],.78)
        charge.beam('arc',(22*s,56,-1.6),(21.3*s,58.2,-1.7),.46)
        tail=chest.joint('train_'+n,s*2,24,3)
        for i in range(5):
            y=2+i*2.36
            x=(3+i*3.14)*s
            end=(x,y,7+i*2.28)
            base=(s*(1.4+i*.9),22+i,2)
            tail.beam('blue' if i%2==0 else 'ivory',base,end,4.69,3.21)
            tail.beam('gold' if i%2==0 else 'snow',offset(base,z=-1.69),offset(end,y=3,z=-1.69),1.91,.89)
            tail.box('gold',*end,2.73,2.56,2.52,rz=s*(45-i*8))
        claw=chest.joint('talon_'+n,s*6,24,0)
        claw.box('ivory',s*7,20,-2,5.53,7,5.42,rx=17)
        for k in range(3):
            claw.box('brass',s*(5.2+k*1.72),16,-3,1.6,3.8,3.05,rx=26)
            claw.box('gold',s*(5.2+k*1.72),14.7,-4.52,1.29,2.64,1.87)
    chest.box('gold',0,19,-4,4.75,5.4,3.38,rz=45)
    chest.box('bolt',0,19,-6,2.21,2.65,1.7,rz=45)
    for clip,duration,speed in [('idle',2.94,.58),('walk',1.42,1.16)]:
        c=r.clip(clip,duration,True)
        c.sway(chest,(0,1.82*speed,0),move=True)
        c.sway(chest,(4,2,2),.21)
        c.sway(head,(-4.4,13,2),.33)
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
