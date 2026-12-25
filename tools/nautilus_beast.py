"""Flooded library carried in a nautilus shell. The two front arms have
real pen and scroll joints. The six free arms curl independently."""
from math import cos, sin, radians
from rig_art import Rig, SIDES, ZERO, arc, offset


def tide_scribe():
    r=Rig('overhaul/tide_scribe',{
        'deep':'030b1a 091127 142039 1d3452 375071',
        'teal':'07182a 0c3246 165065 287587 489da2',
        'sea':'103446 216175 368594 5daaa4 9ccebc',
        'pad':'68453a b48362 dfa881 ffe2ba fff3c9',
        'cream':'825846 b88264 dfb587 f6dfb9 fff7da',
        'white':'a17662 cc9c7b eacaa2 f7e6c9 fffff1',
        'ochre':'502624 874024 ba6e2b ecaa45 ffe18a',
        'gold':'663015 985526 d98b2f f4c653 fff5ae',
        'wood':'281528 462034 693133 994d3e ce8057',
        'lapis':'121b40 1c3264 22478d 3a72c4 6da6e1',
        'turquoise':'066283 17d6df 8effff',
        'star':'50ccda bffffd fffff0',
        'lamp':'ab370c ff9822 fff4a2',
    },{'turquoise':'eyes','star':'eyes','lamp':'glow'})

    def tide(x,y):
        if y==11 or x==0: return 'ochre',2
        if y>=10 or y>=6 and y+round(1.6*cos((x+1)*.84))>=8: return 'lapis',1+(x+y)%3
        if (x-7)**2+(y-5)**2<12 and (x-8)**2+(y-6)**2>4: return 'lapis',3 if y<5 else 2
        if (x,y) in [(4,5),(6,1),(10,4),(3,3),(7,6)]: return 'white',4

    def page(x,y):
        if x<2 or x>13: return 'ochre',2
        if y in (0,14): return 'wood',3
        if y in {2,4,6,8} and (x*7+y)%6 and 3<=x<=12: return 'lapis',1+(x//3+y)%3
        if y>8 and y+round(1.5*sin(x*.73))>=11: return 'lapis',2+x%2
        if x==13 and y==9: return 'turquoise',4

    r.texture('wave',13,12,tide)
    r.texture('treaty',16,15,page)
    body=r.joint('mantle',0,26,0)
    body.box('deep',0,24.6,0,16,12,14).box('teal',0,25.3,2,19,8,15)
    body.box('deep',0,22.2,-4,12,8.3,10)
    crown=body.joint('carapace',0,30,1)
    for y,w,h,d in [(30,32,6,19),(35,37,7,23),(40,34,6,21),(44,29,6,18),(48,19,4,14),(50,9,2,9)]:
        crown.box('cream',0,y,2,w,h,d)
    # Five bound panels arch over the dim shelves, each with an ink wave.
    for k,a in enumerate([168,134,100,66,32]):
        p=arc(0,32.8,14.2,a,-8.6)
        crown.box('cream',*p,9.2,9.4,6.6,rz=a-90,north='wave')
        q=arc(0,32.8,9.68,a,-12)
        crown.box('gold',*q,7.1,1.14,1,rz=a-90)
    for a in [185,151,117,83,49,15]:
        crown.beam('ochre',arc(0,32.8,9.43,a,-12.16),arc(0,32.8,19.6,a,-12.16),1.24,1.7)
        crown.box('gold',*arc(0,32.8,19,a,-12.17),2.15,2.4,2.32,rz=a-90)
    # A true ridged whorl, with an increasing radius and decreasing depth.
    crown.box('wood',-4.5,33.2,-10.5,20,9.6,4)
    for tier in range(2):
        for i in range(9):
            x=-12.47+i*1.78
            material=('deep','lapis','wood','ochre','teal')[(3*i+tier)%5]
            h=2.8+(7*i+tier*2)%6*.27
            crown.box(material,x,29.65+h/2+tier*5,-12.71,1.62,h,1.4)
            crown.box('gold',x,30.42+tier*5,-13.49,1.34,.31,.19)
        crown.box('ochre',-5.2,29.42+tier*5,-12.35,19.43,.86,3.2)
    wheel=crown.joint('whorl',10,34.2,-12.8)
    for i in range(25):
        a=22.5*i+110
        point=arc(10,34.2,1.1+i*.356,a,-15.2+i*.1)
        w=1.77+.111*i
        wheel.box('cream' if i%4 else 'ochre',*point,w,.62+i*.159,3.93+i*.11,rz=a)
        if i%3:
            wheel.box('white',*offset(point,z=-2.1-i*.055),w*.88,.46+i*.14,.53,rz=a)
    wheel.box('gold',10,34.2,-17.6,2.38,2.38,1,rz=45)
    # Amber lamps suspended on asymmetrical brackets.
    for s,n in SIDES:
        x=s*18.17
        lamp=crown.joint('lamp_'+n,x,32.5,-3)
        lamp.box('ochre',x,29,-3,.84,7,.84).box('lamp',x,24.64,-3,2.51,3.65,2.63)
        for y in [22.68,26.63]: lamp.box('gold',x,y,-3,3.63,.75,3.52)
        for dx in (-1,1): lamp.box('ochre',x+dx*1.16,24.68,-4.17,.44,3.69,.52)
        body.box('deep',s*4.21,24.53,-8.5,6.74,5.56,3.15,rz=s*15)
        body.box('turquoise',s*4.1,24.39,-10.24,4.26,1.73,.94,rz=s*25)
        body.box('star',s*4.5,24.53,-10.79,.84,1.34,.22,rz=s*25)
        body.box('teal',s*4.1,26.42,-10.4,6.74,1.22,1.25,rz=s*24)
    body.box('ochre',-.64,29,-13.05,5.69,5.69,3.32,rz=45)
    body.box('gold',-.64,29,-14.98,5.16,5.16,1.01,rz=45)
    body.box('lapis',-.64,29,-15.6,3.12,3.12,.91,rz=45)
    body.box('turquoise',-.64,29,-16.17,1.63,2.93,.52)
    for s,n in SIDES:
        for i,curve in enumerate([
            [(1.7,21,-8),(2.7,14,-10),(6.5,9.5,-14),(5.2,5.7,-15),(1,5,-15.2),(.9,7.3,-15.6)],
            [(6,20,-4),(8,15,-5),(14,11,-6),(17,13.4,-7),(16,16,-7.3),(14,15.4,-8)],
            [(6.3,22,2),(10,16,4),(17,9,7),(24,11,6),(25,15,5),(22,16,4)],
            [(7,22,-1),(11,19,-1),(18,18,-3),(22,21,-8),(20,23,-10),(18,21,-11)]]):
            if s<0 and i==0:
                curve=[(1.7,21,-8),(4,13,-11),(10,10,-14),(11.7,6,-14),(9,3.8,-13),(7.7,5.6,-12)]
            curve=[(s*x,y,z) for x,y,z in curve]
            if i==3:
                curve[3:]=[(s*21.9,22.3,-6.33),(s*22.6,23.1,-9.28),(s*21.3,21.2,-10.44)]
            branch=body
            for k,(p,q) in enumerate(zip(curve,curve[1:])):
                width=(4.5,3.71,2.87,2.04,1.42)[k]
                branch=branch.joint(f'arm_{n}_{i}_{k}',*p)
                branch.beam(('deep','teal','teal','sea','sea')[k],p,q,width,width,.6)
                if k and k<4:
                    mid=tuple((v+w)/2 for v,w in zip(p,q))
                    branch.box('pad',*offset(mid,z=-.53*width),.55*width,.54*width,.4)
                    branch.box('deep',*offset(mid,z=-.53*width-.24),.25*width,.24*width,.3)
                if k==2 and i==3:
                    item=branch.joint('quill' if s<0 else 'scroll',*q)
                    if s<0:
                        item.beam('gold',(-20,17.2,-9),(-26.5,30,-9),1.45)
                        item.beam('ochre',(-19,15,-9),(-20.6,18,-9),.77)
                        item.box('turquoise',-18.93,14.68,-9,.89,1.16,.95,rz=34)
                        for f in range(7):
                            x,y=-24.25-f*1.31,26.5+f*2
                            w=(2.15,4.15,5.05,4.87,4.15,3.2,1.8)[f]
                            item.box('white',x,y,-9,w,3.15,1.51,rz=12)
                        item.beam('cream',(-24.3,26,-9.93),(-32,38,-9.93),.76,.52)
                    else:
                        item.box('cream',21.5,14.3,-9,11,12.9,1.23,rz=-10,north='treaty')
                        for y,x in [(7.9,20.4),(20.7,22.6)]:
                            item.box('cream',x,y,-9,13,2.16,2.7,rz=-10)
                            for side in [-1,1]:
                                item.box('gold',x+side*6.3,y-side*1.1,-9,1.61,3.13,3.12,rz=-10)
    for name,duration,speed in [('idle',3.73,1),('walk',1.64,1.41)]:
        c=r.clip(name,duration,True)
        c.sway(body,(0,1.18*speed,0),move=True)
        c.sway(body,(2.7,3.4,3.1),.12)
        c.sway(crown,(-3,1,3.1),.25)
        c.sway(wheel,(0,0,7),.33)
        c.sway('scroll',(5,7,-4),.27)
        c.sway('quill',(6,1,-5),.56)
        for s,n in SIDES:
            c.sway('lamp_'+n,(6,4,8),.64+s*.05)
            for i in range(4):
                for k in range(5):
                    c.sway(f'arm_{n}_{i}_{k}',(3+k*.96,2+k,s*(4.2+k*.86)),i*.18-k*.087+s*.08)
    # A quill flick, two-handed stroke, spiral, surge, ink, flying folios,
    # breaker, dive and the tide call. Offsets are in model pixels.
    for name,t,pitch,yaw,roll,lift,pen,scroll in [
        ('m1',1.37,12,-18,8,1,56,-9),('m2',1.51,16,28,-12,3,-48,22),
        ('m3',1.88,6,14,23,4,31,37),('m4',1.43,28,9,4,3,19,-21),
        ('m5',1.44,39,-7,6,3,-15,24),('m6',1.67,11,19,-13,2,-11,66),
        ('m7',1.75,29,-8,-8,6,32,39),('m8',1.86,52,23,0,6,-13,-14),
        ('m9',2.06,14,0,0,4,73,67),('cast',1.63,8,-25,6,3,34,48),
        ('open',1.66,-14,2,-5,-3,-18,-6),('die',1.8,-35,22,23,-9,-19,-13)]:
        c=r.clip(name,t)
        c.attack(body,(pitch,-yaw,roll),(-pitch*.71,yaw,-roll*.61),(-7,2,0))
        c.attack(body,(0,lift,2),(0,-.35*lift,-3),(0,-.76,0),move=True)
        c.attack(crown,(-11,2,-roll),(16,0,roll*.67))
        c.attack(wheel,(0,0,-17),(0,0,43))
        c.attack('quill',(0,-16,-pen*.7),(42,31,pen),(27,4,5))
        c.attack('scroll',(-13,7,scroll*.4),(33,-35,-scroll*.5))
        for s,n in SIDES:
            liftArm=scroll if s>0 else pen
            c.attack('lamp_'+n,(17,-5,s*12),(-24,9,s*19))
            for i in range(4):
                k=liftArm if i==3 else 12+i*6
                c.attack(f'arm_{n}_{i}_0',(-k*.68,-s*k*.32,s*k*.58),(k,s*26,-s*k*.4))
                c.attack(f'arm_{n}_{i}_2',(-8,-s*17,14*s),(31,s*k*.44,-25*s),at=.61)
                c.attack(f'arm_{n}_{i}_4',(7,15*s,12*s),(33,-11*s,-26*s),at=.67)
    return r
