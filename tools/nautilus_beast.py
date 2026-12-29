"""Flooded library carried in a nautilus shell. The two front arms have
real pen and scroll joints. The six free arms curl independently."""
from math import cos, sin, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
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
        if y==18 or x==0:return 'ochre',2
        if y>=17:return 'lapis',1
        if y>=10 and y+round(2.1*cos((x+1)*.45))>=12:
            return 'lapis',1+(x+y)%3
        d=(x-12)**2+(y-10)**2
        if d<44 and (x-11)**2+(y-11)**2>19 and not (x<11 and y>10):
            return ('white',4) if d>36 and (x+y)%3 else ('lapis',3 if y<8 else 2)
        if (x,y) in [(4,8),(6,3),(11,2),(3,3),(7,6),(10,9),(11,8)]:return 'white',4
        if y>=8 and x>=14 and x+y>25:return 'lapis',2 if x%4 else 1
        return 'cream',3 if y<15 else 2
    def page(x,y):
        if x in (0,19):return 'ochre',2
        if y in (0,28):return 'wood',3
        if y<13:
            if y in (3,5,8,10) and (x*7+y)%8 and 3<=x<17:return 'wood',2+(x%3==0)
            return 'cream',2
        return tide(x,4+y-13)
    r.texture('wave',20,19,tide)
    r.texture('treaty',20,29,page)
    body=r.joint('mantle',0,23,0)
    bands(body,('deep','deep'),R(15.97,8.67,9.18,2.19,0,-1.51),R(20.37,16.73,16.09,4.16,0,-.84),
          R(28.11,19.06,17.78,4.69,0,.21))
    keel(body,'deep',(-5.41,0,21.26,18.39,11.43,.27),(-9.88,0,20.98,13.93,9.03,.28))
    crown=body.joint('carapace',0,27,1)
    # A swelling shell with an overhanging lip. Six raised rails run
    # over its back, from the wave panels to the small rear fan.
    keel(crown,('cream','cream','white','cream'),(15.36,-2.09,37.17,9.43,7.21,.29),
         (13.41,-1.49,37.31,22.97,15.33,.31),(8.94,-1.01,37.54,33.17,21.46,.31),
         (1.47,0,37.16,38.27,24.14,.31),(-10.51,0,37.27,36.61,23.47,.31))
    center=29.76
    for k,a in enumerate([11,45,79,113,147,178]):
        # Each shell panel has a faint peak and a gilded gutter over its books.
        inner=(14.11,12.17,10.79,10.79,10.79,13.21)[k]
        high=20.61 if k!=5 else 19.14
        cut(crown,'white',R(center+inner,6.61,6.89,.19,0,-9.23),
            R(center+high,12.41,7.14,.29,0,-8.87),rz=a-90,pivot=(0,center,0),north='wave')
        for side in (-1,1):
            if k==0:continue
            strip(crown,'gold',arc(0,center,inner+1.27,a,-12.86),
                  arc(0,center,inner+.31,a+side*17.04,-12.84),1.13,1.31,end=(1.21,1.34))
        strip(crown,'cream',arc(0,center,high+.31,a,-9.13),
              arc(0,center,high+.39,a,1.36),1.56,1.39)
    for a in [-6,28,62,96,130,164]:
        strip(crown,'ochre',arc(0,center,13.19 if a==28 else 10.11,a,-12.16),arc(0,center,21.33,a,-12.16),
              1.06,1.67,end=(1.22,1.62))
        p=arc(0,center,21.29,a,-12.17)
        bevel(crown,'gold',*p,1.71,1.67,1.94,.21,rz=a-90)
        taper(crown,'gold',(*p,1.34),(*arc(0,center,21.53,a,1.41),1.09),
              (*arc(0,32.61,17.04,a,9.17),1.23),(*arc(0,34.83,12.71,a,13.61),.93),
              (*arc(0,36.74,5.39,a,15.36),.67))
        strip(crown,'gold',arc(0,center,21.39,a,-1.39),arc(0,center,21.17,a,2.31),1.61,1.63)
    bevel(crown,'wood',4.41,30.71,-10.42,20.46,11.23,4.63)
    bevel(crown,'wood',.81,37.29,-10.48,13.16,5.21,4.49)
    for tier in range(3):
        count=(9,9,6)[tier]
        for i in range(count):
            x=13.31-i*1.89-(4.43 if tier==2 else 0)
            material=('deep','lapis','wood','ochre','teal')[(3*i+tier)%5]
            h=3.04+(7*i+tier*2)%6*.25
            base=25.87+tier*5.16
            crown.box(material,x,base+h/2,-12.71,1.61,h,1.41)
            crown.box('gold',x,base+.97,-13.49,1.34,.31,.19)
            if (i+tier)%3==0:crown.box('cream',x,base+h-.93,-13.53,1.23,.34,.19)
        bevel(crown,'ochre',5.61 if tier<2 else 3.11,25.61+tier*5.16,-12.35,
              19.43 if tier<2 else 13.73,.89,3.29)
    for j in range(4):
        bevel(crown,'wood',j*5.31-2.79,31.33 if j>1 else 32.21,-13.01,.81,
              11.37 if j>1 else 14.16,1.53)
    for i in range(2):
        x=4.47+7.91*i
        taper(crown,'gold',(x-4.17,24.33,-13.78,.87),(x,25.91,-13.76,.96),
              (x+4.17,24.33,-13.78,.87))
    bevel(crown,'wood',15.83,29.33,-11.11,2.47,9.43,4.33)
    bevel(crown,'gold',16.57,28.91,-13.06,.74,9.17,1.03)
    taper(crown,'gold',(13.77,34.19,-13.56,.91),(16.57,31.51,-13.41,.97),(16.71,28.11,-13.11,.93))
    # An outboard gallery supports the swinging lantern.
    for i in range(3):
        x=13.34-i*4.17
        y=44.61+i*2.26
        z=-3.61
        bevel(crown,'ochre',x,y,z,1.47,5.34,1.47)
        bevel(crown,'gold',x,y+2.61,z,2.31,1.16,1.97)
        strip(crown,'ochre',(x,y+1.41,z),(x,y+1.41,-11.37),1.04,1.04)
    strip(crown,'gold',(17.31,43.91,-4.13),(4.79,50.64,-3.84),1.11,1.43)
    # The nacre whorl grows a little wider at every turn. A seam follows
    # its inside edge, while thicker radial bands mark the chambers.
    wheel=crown.joint('whorl',-11.79,31.74,-12.8)
    keel(wheel,'cream',(-7.11,-11.79,31.74,16.37,16.61,.31),(-14.79,-11.79,31.74,14.23,14.67,.29))
    def spiral(i):
        width=.91+.106*i
        radius=.31+.084*i+.00231*i*i
        a=-29-i*18.02
        z=-16.47+i*.057
        return arc(-11.79,31.74,radius,a,z),width,a
    for i in range(40):
        p,w,a=spiral(i)
        q,v,b=spiral(i+1)
        shade='gold' if i in (11,19,25,32,37) else 'white' if i%5!=0 else 'cream'
        strip(wheel,shade,p,q,w,w*.71+1.61,end=(v,v*.71+1.61),lap=.31*w)
        a1=arc(p[0],p[1],w*.43,a,p[2]-.356*w-.86)
        b1=arc(q[0],q[1],v*.43,b,q[2]-.356*v-.86)
        strip(wheel,'wood',a1,b1,.19+i*.009,.26,lap=.23)
        if i>19 and i%3==0:
            ink='gold' if i%6==1 else 'cream'
            strip(wheel,ink,arc(p[0],p[1],-.37*w,a,p[2]-.36*w-.86),a1,.41,.31)
    # Amber lamp on the library side, a smaller pendant on the whorl.
    for s,n in SIDES:
        x=s*18.17
        lamp=crown.joint('lamp_'+n,x,32.5,-3)
        if s>0:
            bevel(lamp,'ochre',x,32.06,-3,.71,4.67,.71)
            bevel(lamp,'lamp',x,28.51,-3,2.71,3.05,2.41)
            for y in (26.93,30.12):bevel(lamp,'gold',x,y,-3,3.17,.63,3.11)
            for dx in (-1,1):bevel(lamp,'ochre',x+dx*1.17,28.39,-4.18,.29,3.21,.36)
            strip(crown,'ochre',(17.41,42.91,-6.41),(20.99,42.14,-10.71),1.31,1.49)
            bevel(crown,'gold',20.99,42.11,-10.71,1.91,1.61,1.71)
            bevel(lamp,'gold',x,25.69,-3,.71,1.97,.69)
            lamp.translate(2.79,9.81,-7.47)
        else:
            for i in range(4):bevel(lamp,'ochre',x,31.26-i*1.38,-3,.41,1.68,.38,.16,rz=(-1)**i*13)
            bevel(lamp,'gold',x,25.17,-3,1.14,2.71,1.31)
            bevel(lamp,'lapis',x,25.11,-3.68,.67,1.54,.39)
            lamp.translate(-1.34,.31,-4.91)
        for x2 in (7.01,13.01):
            bevel(crown,'gold',s*x2,24.46,-7.41,.41,4.01,.49)
            bevel(crown,'lapis',s*x2,21.96,-7.41,.96,1.36,.93)
        bevel(body,'deep',s*3.91,20.29,-9.43,5.29,4.18,2.41,.24,rz=s*19)
        strip(body,'turquoise',(s*2.29,19.37,-10.87),(s*5.21,21.03,-10.79),.73,.69,end=(1.38,.91))
        bevel(body,'star',s*4.11,20.41,-11.29,.54,.67,.24,.18,rz=s*29)
        strip(body,'deep',(s*1.13,20.47,-10.68),(s*6.39,23.44,-10.14),1.06,1.31,end=(1.48,1.73))
        bevel(crown,'gold',s*2.37,25.44,-13.93,2.19,1.31,1.63)
    for k,(ink,w) in enumerate((('ochre',4.96),('gold',4.29),('lapis',2.91),('turquoise',1.46))):
        bevel(crown,ink,0,25.37,-13.89-k*.79,w,1.51,w,.17,rx=-90,rz=45)
    for y in (22.37,28.44):
        bevel(crown,'gold',0,y,-14.46,1.23,1.37,1.21,.17,rz=45)
    for s,n in SIDES:
        for i,curve in enumerate([
            [(1.71,18.33,-8),(2.41,12.31,-11),(7.36,9.71,-14),(8.56,5.49,-15),(6.17,3.87,-15.2),(4.43,5.31,-15.6)],
            [(6,18.81,-4),(8,14.36,-5),(14,12.87,-5),(17.81,16.01,-5),(16,18.91,-6.3),(14,17.61,-8)],
            [(6.3,19.04,2),(10,13.41,4),(17.26,8.43,7),(23.31,8.26,6),(24.26,12.61,5),(20.47,13.17,4)],
            [(7,18.97,-1),(11,16.16,-1),(17.31,18.71,-3),(22.07,21.63,-8.81),(23.73,22.47,-10.74),(21.71,21.34,-11.93)]]):
            if s>0 and i==0:
                curve=[(1.71,18.37,-8),(4,12.41,-11),(10.17,9.17,-14),(11.7,6.13,-14),(9,3.8,-13),(7.7,5.6,-12)]
            if s>0 and i==1:
                curve=[(6,18.81,-4),(8.13,15.01,-5),(13.21,14.41,-6),(15.73,18.14,-7),(13.76,20.23,-8),(11.17,18.91,-8.6)]
            if s<0 and i==2:
                curve=[(4.91,18.14,4),(6.11,12.39,5),(4.11,7.47,2),(.26,5.11,0),(.86,2.91,-1),(2.11,3.13,-2)]
            if s<0 and i==3:
                curve=[(6.43,18.64,-2),(11.63,16.9,-3),(16.73,20.1,-5),(21.63,19.56,-9),(22.81,18.67,-11.03),(21.11,17.13,-11.81)]
            curve=[(s*x,y,z) for x,y,z in curve]
            branch=body
            for k,(p,q) in enumerate(zip(curve,curve[1:])):
                width=(4.96,4.23,3.23,2.36,1.76)[k]
                branch=branch.joint(f'arm_{n}_{i}_{k}',*p)
                shade=('deep','teal','teal','sea','sea')[k] if i!=2 else 'deep'
                # Curve every segment through the shared joint tangent.
                # Only the saddle points are built into a moving segment.
                a=curve[max(k-1,0)]
                d=curve[min(k+2,5)]
                points=[]
                for f in (0,.5,1):
                    u=tuple(p0+(q0-p0)*(3*f*f-2*f**3)+(q0-a0)*f*(1-f)**2*.49
                            -(d0-p0)*f*f*(1-f)*.49 for a0,p0,q0,d0 in zip(a,p,q,d))
                    points.append((*u,width-.59*f))
                taper(branch,shade,*points)
                if k:
                    bevel(branch,shade,*p,width*.98,width*.93,width*.98,.29)
                if k and k<4 and i!=2:
                    for u in (.24,.74) if i==0 else (.53,):
                        mid=tuple(v+(w-v)*u for v,w in zip(p,q))
                        bevel(branch,'pad',*offset(mid,z=-.46*width),.53*width,.46,.54*width,.28,rx=-90)
                        bevel(branch,'deep',*offset(mid,z=-.46*width-.27),.26*width,.25,.26*width,.27,rx=-90)
                if k==4 and i<3:
                    taper(branch,shade,(*q,.91),(*offset(q,s*.69,-.71,-.34),.67),
                          (*offset(q,s*1.13,-.36,-.54),.23))
                if k==2 and i==3:
                    item=branch.joint('quill' if s>0 else 'scroll',*q)
                    if s>0:
                        bands(item,'white',R(22.84,1.13,.89,.17,22.71,-8.69),
                              R(29.47,6.42,1.52,.25,25.09,-8.71),
                              R(35.84,6.14,1.39,.19,27.74,-8.49),
                              R(43.11,.33,.54,.11,29.61,-8.39))
                        strip(item,'gold',(17.97,13.11,-9),(25.51,28.01,-9),1.19,1.13,end=(1.36,1.23))
                        strip(item,'ochre',(17.69,12.71,-9.01),(19.66,16.81,-9),.39,.46,end=(1.61,1.43))
                        bevel(item,'turquoise',17.71,12.49,-9,.69,.87,.76,.26,rz=-34)
                        bevel(item,'gold',22.77,23.61,-9.21,2.87,3.31,1.89,.29,rz=19)
                        bevel(item,'lapis',22.77,23.61,-10.34,1.39,1.89,.71,.24,rz=19)
                        for f in range(8):
                            x,y=23.51+f*.82,24.17+f*2.14
                            w=(2.41,3.17,3.71,4.01,3.72,3.1,2.41,1.37)[f]
                            for side in (-1,1):
                                strip(item,'white',(x,y,-9),(x+w*side+1.23,y+3.71+(.09*f),-8.76),
                                      2.07,1.39,end=(.56,.47))
                        strip(item,'cream',(22.91,23.11,-9.81),(29.79,43.04,-9.64),
                              .71,.54,end=(.14,.21))
                    else:
                        bevel(item,'cream',-20.43,11.34,-9,9.69,13.61,.93,.18,rz=10,north='treaty')
                        for y,x in [(4.7,-19.31),(17.93,-21.67)]:
                            bevel(item,'cream',x,y,-9,11.83,2.31,2.42,.27,rz=10)
                            for side in [-1,1]:
                                bevel(item,'gold',x+side*5.61,y+side*.99,-9,1.41,3.13,3.12,.23,rz=10)
                        taper(item,'ochre',(-27.17,17.11,-9,.42),(-27.37,12.67,-9,.39),(-26.96,9.41,-9,.31))
                        bevel(item,'gold',-26.96,8.31,-9,.97,2.09,.94)
                    # The last two segments curl over the shaft and follow
                    # its stroke. Their bases stay fixed around the grip.
                    branch=item
    for name,duration,speed in [('idle',3.73,1),('walk',1.64,1.41)]:
        c=r.clip(name,duration,True)
        c.sway(body,(0,1.09*speed,0),base=(0,.71,0),move=True)
        c.sway(body,(2.4,2.9,1.71),.12)
        c.sway(crown,(-2.46,1,1.77),.25)
        c.sway(wheel,(0,0,7),.33)
        c.sway('scroll',(5,7,-4),.27)
        c.sway('quill',(5,1,-4),.56,(0,0,-6))
        for s,n in SIDES:
            c.sway('lamp_'+n,(6,4,8),.64+s*.05)
            for i in range(4):
                for k in range(5):
                    amp=.43 if i==3 else .57 if i==2 else .88
                    c.sway(f'arm_{n}_{i}_{k}',(amp*(3+k*.96),2+k,s*amp*(4.2+k*.86)),i*.18-k*.087+s*.08)
    # A quill flick, two-handed stroke, spiral, surge, ink, flying folios,
    # breaker, dive and the tide call. Offsets are in model pixels.
    for name,t,pitch,yaw,roll,lift,pen,scroll in [
        ('m1',1.37,12,-18,8,1.71,56,-9),('m2',1.51,16,28,-12,3,-48,22),
        ('m3',1.88,6,14,23,4,31,37),('m4',1.43,28,9,4,3,19,-21),
        ('m5',1.44,39,-7,6,3,-15,24),('m6',1.67,11,19,-13,2,-11,66),
        ('m7',1.75,29,-8,-8,6,32,39),('m8',1.86,36,23,0,6,-13,-14),
        ('m9',2.06,14,0,0,4,73,67),('cast',1.63,8,-25,6,3,34,48),
        ('open',1.66,-14,2,-5,-3,-18,-6),('die',1.8,-35,22,23,-9,-19,-13)]:
        c=r.clip(name,t)
        c.attack(body,(pitch,-yaw,roll),(-pitch*.71,yaw,-roll*.61),(-7,2,0))
        # Fold the lower arms as the tools strike. The spread, turn and
        # dive have different clearances for the quill and the close hand.
        height={'m1':3.71,'m2':1.38,'m3':2.46,'m4':2.39,'m5':3.11,'m6':1.31,
                'm7':1.77,'m8':5.13,'m9':2.61,'cast':1.11,'open':1.04,'die':-.67}[name]
        c.attack(body,(0,1.67 if name=='open' else lift,2),(0,height,-3),(0,.74,0),move=True)
        c.attack(crown,(-11,2,-roll),(16,0,roll*.67))
        c.attack(wheel,(0,0,-17),(0,0,43))
        c.attack('quill',(0,16,pen*.7),(36,-24,-pen*.74),(17,-4,-5))
        c.attack('scroll',(-13,-7,-scroll*.4),(26,31,scroll*.5))
        for s,n in SIDES:
            liftArm=scroll if s<0 else pen
            c.attack('lamp_'+n,(17,-5,s*12),(-24,9,s*19))
            for i in range(4):
                k=liftArm if i==3 else 12+i*6
                if i==3 and name=='m8':k*=.56
                if s>0 and i==3:k*=.81
                c.attack(f'arm_{n}_{i}_0',(-k*.68,-s*k*.32,s*k*.58),(k,s*26,-s*k*.4))
                bend=45 if i==0 else 31
                c.attack(f'arm_{n}_{i}_2',(-8,-s*17,14*s),(bend,s*k*.44,-25*s),at=.61)
                c.attack(f'arm_{n}_{i}_4',(7,15*s,12*s),(33,-11*s,-26*s),at=.67)
    return r
