"""A living terrace. The shrine and the pine are attached to the
shell, not to the neck. Separate root feet carry the stone in a slow gait."""
from math import sin, cos, radians, pi
from beast_steps import (align, angles, apply, difference, frame, hinge_point,
                         length, matrix, product, scale, transpose)
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, add


def root_guardian():
    r=Rig('overhaul/root_guardian',{
        'soil':'181014 261414 39211c 593022 783d27',
        'bark':'2d1717 502b20 75402a 9b5b33 cc8b4d',
        'wood':'4c2318 703821 9e633b c38545 e3ae68',
        'moss':'131b0f 26310c 3b4c10 606818 819225',
        'leaf':'364011 576012 7b8219 a1ac2d c1cc44',
        'tip':'3c370d 686413 989322 c6c332 e4d949',
        'stone':'302325 493737 665047 8e7965 aa9474',
        'ashlar':'64443b 79615c ab907e c7ac91 e5cdac',
        'bone':'644234 91694b b58c65 dcac72 f5d994',
        'shade':'100e12 151912 1b2210 413819 654721',
        'torch':'a6380b ff8a0b fff188',
        'spark':'ffb416 ffde25 fffec2',
        'pollen':'ce7521 ffbf22 ffe96f',
    },{'spark':'eyes','pollen':'eyes','torch':'glow'})

    def lintel(x,y):
        if x in (0,13) or y in (0,11): return 'stone',1
        if x in (1,12) or y in (1,10):return 'ashlar',4
        if (x==3 and 3<=y<=8 or y==3 and 3<=x<=10 or x==10 and 3<=y<=7
                or y==7 and 6<=x<=10 or y==6 and x in (6,7)):return 'stone',1
        if 2<=x<=11 and 2<=y<=9:return 'ashlar',2+(x+2*y)%17//14
        if y in (10,9) and x in (9,10): return 'moss',3
    def pine(x,y):
        if (x//3+2*y+x*x//5)%5<=1: return 'leaf',min(4,max(0,5-y))
        if (x*23+y*7)%11<3: return 'moss',2
    r.texture('relief',14,12,lintel)
    r.texture('needles',18,6,pine)

    shell=r.joint('citadel',0,18,1)
    bands(shell,('soil','bark','stone','moss','leaf'),
          R(6.84,22.43,21.46,5.31,0,1.93),R(12.17,32.11,32.37,8.21,0,1.41),
          R(18.94,39.83,39.72,9.47,0,.91),R(26.21,36.16,35.78,8.71,0,.64),
          R(30.37,29.76,30.82,6.86,0,.21),R(32.17,20.78,27.13,5.41,0,.31))
    def fringe(branch,x,y,z,scale,seed):
        for j in range(5):
            h=scale*(1.11+((j*7+seed*13)%9)*.41)
            xx=x+(j-2)*scale*1.22
            strip(branch,'moss' if j%2 else 'leaf',(xx,y,z),(xx-.31,y-h,z-.81),
                  1.76*scale,1.98*scale,end=(.29,.43))
    for s,n in SIDES:
        # Slabs slope away from the moss and wrap around the shell.
        for i in range(4):
            z=i*10-14
            x=s*(19-(i in (0,3))*3)
            angle=(-31,-19,-28,-16)[i]*s
            bevel(shell,'stone',x,20.4,z,8.72,9.31,10.14,.17,
                  rz=angle,ry=s*(i-1.5)*14,east='relief',west='relief')
            bevel(shell,'ashlar',x+s*2.47,19.89,z+.13,4.74,7.76,9.13,.15,
                  rz=angle,ry=s*(i-1.5)*14,east='relief',west='relief')
            bevel(shell,'moss',x-s,25.58,z,9.5,3,10.35,.24,rz=17*s)
            bevel(shell,'leaf',x-1.8*s,27.16,z,7.71,1.71,7.97,.21,rz=17*s)
            for j in (0,2):
                u=z+(j-1)*2.39
                strip(shell,'leaf',(x+s*3.25,24.61,u),(x+s*5.06,19.34+j,u-.31),
                      1.84,2.23,end=(.41,.58))
        for k in range(4):
            z=-12.31+k*8.42
            x=s*(21.57+(k%3)*.41)
            y=17.77+(k%4)*1.31
            taper(shell,'leaf',(s*18.71,27.41,z,2.61,3.27),
                  (x,24.94,z-.31,2.17,2.11),(s*24.34,y+2.73,z+.19,1.29,1.64),
                  (s*24.27,y,z+.34,.31))
        for j in range(2):
            x=s*(5.1+j*10)
            bevel(shell,'stone',x,23.7-j*2,-16,10.3,8.1,7.52,.14,rx=-11,rz=-j*16*s)
            bevel(shell,'ashlar',x,24-j*2,-18.19,10.31,4.27,3.76,.14,rx=-13,rz=-j*16*s)
            bevel(shell,'moss',x,28-j*2,-16,10.8,2.35,8.3,.23,rz=-j*16*s)
            fringe(shell,x,28.53-j*2,-19.83,1.34,j+s)
        # Longer carved stones tilt forward on the leading edge.
        # Frame the spiral with one raised lip and a sinking black seam.
        bevel(shell,'stone',s*17.9,20.71,-17.96,9.84,8.86,6.11,
              .11,rx=-14,ry=-s*13,rz=-s*18)
        bevel(shell,'ashlar',s*17.9,20.91,-20.63,8.66,7.47,2.78,
              .11,rx=-13,ry=-s*13,rz=-s*18,north='relief')
        bevel(shell,'moss',s*17.31,25.51,-17.34,10.07,2.37,8.54,.17,rz=-s*17)
        fringe(shell,s*16.37,26.01,-21.63,1.12,s+5)
        for j in range(3):
            x=s*(8.61+j*4.26)
            y=30.11-j*1.19
            if s<0:continue
            bevel(shell,'stone',x,y,-11.12+j*2.67,5.23,5.11-j*.63,5.91,.11,rz=-s*11)
            bevel(shell,'leaf',x-.33*s,y+2.01,-11.71+j*2.67,5.37,1.39,6.11)
        vine=shell.joint('vine_'+n,s*18,25,-18)
        fringe(vine,s*16,26.03,-20.04,1.17,3+s)
        # The armour and crown move over four rooted feet. Wrap a
        # second growth over the elbow, breaking over the nail beds.
        for k,z in enumerate((-12.41,13.61)):
            d=1 if k==0 else -1
            tag=n+str(k)
            hip=shell.joint('leg_'+tag,s*12.21,17.49,z)
            bands(hip,('bark','soil','bark'),R(8.53,9.35,10.13,2.21,s*15.57,z+2.74*d),
                  R(11.91,10.91,10.37,2.93,s*15.89,z+1.74*d),
                  R(16.21,11.71,11.92,3.41,s*13.74,z),R(20.53,10.81,11.87,3.61,s*12.31,z-.61*d))
            for j in (-1,0,1):
                x=s*(14.23+j*2.89)
                taper(hip,('bark','wood'),(x-s*1.57,18.83,z-4.21,3.37),
                      (x+s*.86,12.43,z-4.34,3.11),(x+s*1.11,10.27,z-3.14,1.72))
            shin=hip.joint('brace_'+tag,s*15.81,10.37,z+2.47*d)
            bands(shin,('bark','soil','bark'),
                  R(.93,11.47,10.11,3.31,s*16.43,z-3.48*d),
                  R(4.63,9.17,8.81,2.71,s*16.7,z-1.77*d),
                  R(9.73,10.19,8.93,2.99,s*15.63,z+2.73*d),
                  R(12.36,9.61,9.17,2.66,s*15.97,z+2.41*d))
            x0=s*16.83
            z0=z-3.48*d
            foot=shin.joint('pad_'+tag,x0,1.62,z0)
            bands(foot,('soil','bark','wood'),
                  R(-3.47,14.31,12.79,3.91,x0,z0-.61),
                  R(-1.23,14.91,13.23,3.41,x0,z0-.33),
                  R(1.47,13.41,11.37,3.61,x0,z0+.33),R(3.27,10.11,9.48,3.24,x0,z0))
            for j in (-1,0,1):
                x=x0+s*j*4.21
                y=.42-abs(j)*.51
                u=z0+abs(j)*.94
                taper(foot,('wood','bark'),(x-s*1.27,3.21,u-2.11,3.21),
                      (x+s*.71,.27,u-4.93,2.44),(x+s*1.17,-2.17,u-6.06,2.19))
                bands(foot,('stone','ashlar'),R(-3.62,3.72,4.61,.76,x,u-6.27),
                      R(-1.57,3.47,4.39,.71,x,u-6.11),R(y,2.83,3.37,.61,x-s*.17,u-5.81))
            for j in (-1,0,1):
                x=s*(16.33+j*3.11)
                for sign in (-1,1):
                    # The grain crosses the front and back faces in
                    # opposing twists, with the exposed sapwood on top.
                    p=(x-s*.61,12.93,z+2.47*d+sign*3.13)
                    q=(x-s*1.21,8.53,z+1.93*d+sign*4.11)
                    v=(x+s*.44,4.83,z-.81*d+sign*4.36)
                    w=(x+s*1.37,1.22,z0+sign*4.47)
                    taper(shin,('bark','wood','wood'),(*p,2.93),(*q,2.33),(*v,2.34),(*w,1.77))
            for side in (-1,1):
                taper(shin,('bark','wood','bark'),(x0+s*4.31,11.91,z+2.52*d+side,3.69),
                      (x0+s*4.67,6.23,z-.06*d+side*1.31,2.88),
                      (x0+s*5.67,3.53,z0+side*1.81,2.63),(x0+s*6.21,1.22,z0+side*2.26,1.07))
            bevel(shin,'moss',x0,11.19,z+2.41*d,10.77,3.38,10.41,.28)
            bevel(shin,'leaf',x0+.11*s,10.79,z+2.41*d-3.87,8.31,2.51,4.11,.27)
            bevel(shin,'leaf',x0,12.83,z+2.49*d,8.31,1.31,7.31,.24)
            fringe(shin,s*16.23,11.69,z+2.44*d-4.61,1.28,k+s+3)
            for j in (-1,0,1):
                u=z+2.44*d+2.41*j
                strip(shin,'leaf',(s*21.26,11.77,u),(s*22.41,6.46-1.71*j,u-.63),
                      2.16,2.44,end=(.37,.53))
            fringe(foot,s*16.33,2.51,z0-4.67,.86,k+s+5)
            bevel(foot,'leaf',x0,2.44,z0-4.16,4.61,1.87,4.37,.29,rz=s*11)
            taper(foot,'bark',(x0+s*4.11,1.37,z0+.47,2.74),
                  (x0+s*7.13,-.28,z0-.87,2.12),(x0+s*7.62,-3.27,z0-2.13,1.17))
    for i in range(3):
        x=(i-1)*10.31
        bevel(shell,'ashlar',x,20.64,19.11,10.33,8.91,4.11,.17,rx=16,ry=(i-1)*13,south='relief')
        bevel(shell,'leaf',x,25.23,18.67,10.57,2.42,5.47,rx=16,ry=(i-1)*13)
        fringe(shell,x,25.11,21.73,1.33,i)
        taper(shell,'bark',(11,32.68,7.86,3.71),(8+x*.36,30.14,11.3,2.57),
              (x+.71,28.11,17.34,2.03),(x+1.88,23.46,21.74,.47))
    neck=shell.joint('neck',0,14,-10)
    keel(neck,'soil',(-8,0,14,14.67,12.27,.23),(-18.46,0,15,12.45,11.69,.31))
    head=neck.joint('mask',0,16,-20)
    keel(head,('soil','bark','wood'),(-16.33,0,15.91,13.11,12.13,.3),
         (-22.82,0,15.73,14.71,11.65,.26),(-28.13,0,15.39,9.17,8.63,.29),
         (-32.21,0,14.73,4.84,4.11,.21))
    jaw=head.joint('jaw',0,11.52,-23)
    keel(jaw,'wood',(-22.01,0,11.72,10.73,4.07,.27),(-27.19,0,11.66,6.76,3.41,.31),
         (-31.63,0,12.22,3.36,2.01,.29))
    bevel(jaw,'soil',0,12.71,-28.93,5.81,.61,4.13,.19)
    bevel(head,'moss',0,21.03,-22.27,9.97,1.93,8.31,.24)
    keel(head,('bark','bone'),(-22.47,0,20.17,7.31,3.91,.29),
         (-27.19,0,19.19,5.43,3.91,.24),(-32.19,0,15.36,2.49,1.31,.21))
    for s,n in SIDES:
        strip(head,'shade',(s*1.87,16.61,-30.34),(s*5.79,18.11,-25.49),1.71,2.76,end=(2.81,3.47))
        strip(head,'spark',(s*3.39,16.89,-30.46),(s*4.96,17.61,-28.67),.61,.94,end=(1.14,1.27))
        taper(head,'wood',(s*1.51,17.54,-31.71,1.49),(s*3.86,19.41,-28.81,2.46),
              (s*8.19,20.91,-24.31,.62))
        bevel(head,'shade',s*1.47,14.13,-32.17,.79,1.36,.61,.28,rz=-s*24)
        strip(head,'bark',(s*3.63,14.17,-29.11),(s*3.01,11.93,-30.29),.79,.83,end=(.15,.26))
        taper(head,('bone','wood','bone','bone'),
              (s*3.01,18.37,-25.41,3.43),(s*7.14,21.43,-24.76,2.89),
              (s*10.43,23.58,-23.37,2.28),(s*12.11,27.04,-22.27,1.39),
              (s*14.79,30.32,-21.37,.28))
        taper(head,'wood',(s*9.11,22.43,-24.37,1.91),(s*9.86,25.91,-24.37,1.19),
              (s*11.81,27.63,-24.41,.23))
        taper(head,'wood',(s*7.18,21.43,-24.46,1.31),(s*6.48,24.16,-24.13,.94),
              (s*7.27,27.08,-23.56,.17))
        taper(head,'bark',(s*4.27,16.24,-27.31,2.37),(s*8.31,14.93,-24.74,2.31),
              (s*10.81,12.63,-21.84,1.97),(s*11.07,9.71,-19.17,.44))
        taper(head,'wood',(s*4.02,15.39,-29.17,1.26),(s*7.19,16.73,-27.19,1.14),
              (s*9.53,15.67,-25.07,.23))
        fringe(head,s*5.31,14.31,-26.69,1.24,s+3)
        if s==-1:
            fringe(head,0,11.86,-29.63,1.22,s+7)
            taper(head,'leaf',(0,12.42,-28.81,2.29),(.71,8.49,-29.1,1.71),(.49,4.91,-28.73,.31))
    # The outer procession climbs the near flank and turns at the
    # lamp. Stone steps show between the two fallen keystones.
    for i in range(5):
        x=-21.03+i*2.53
        z=-2.73-i*1.12
        y=28.03+i*1.43
        bevel(shell,'stone',x,y-1.37,z,3.72,3.17,7.11,.13)
        bevel(shell,'ashlar',x,y+.38,z,3.71,.74,7.13,.12)
        bevel(shell,'bone',x-1.83,y+.42,z,.36,.61,7.17,.17)
    gate=(-9.21,-6.15)
    x,z=gate
    bevel(shell,'stone',x,32.88,z,12.01,3.63,6.73,.16)
    bevel(shell,'ashlar',x,34.79,z,12.27,1.14,6.87,.11)
    for s,n in SIDES:
        u=x+4.93*s
        bevel(shell,'ashlar',u,39.21,z,1.89,9.11,2.63)
        bevel(shell,'stone',u,35.97,z,2.64,1.42,3.31)
        bevel(shell,'bone',u,42.45,z,3.07,1.73,3.19)
        bevel(shell,'ashlar',u,43.43,z,3.63,.63,3.69)
        strip(shell,'ashlar',(x,46.19,z),(x+s*5.67,43.83,z),1.91,3.73,end=(1.61,4.27))
        bevel(shell,'ashlar',x+s*6.1,43.71,z,2.69,1.49,4.31)
    bevel(shell,'bone',x,43.48,z,11.36,1.06,3.53)
    for j in range(4):
        u=1.38+j*2.33
        h=2.16+((j*7)%4)
        bevel(shell,'ashlar',u,32+h*.46,-8.33+j*.74,2.19,h,3.76,.16,rz=j*3)
    lantern=shell.joint('lantern',x,43.35,z)
    bevel(lantern,'wood',x,42.39,z,1.33,2.13,1.33)
    bevel(lantern,'soil',x,41.08,z,4.17,.86,4.13)
    bevel(lantern,'bark',x,37.23,z,3.61,.83,3.61)
    bevel(lantern,'torch',x,39.11,z,3.29,3.74,3.23)
    bevel(lantern,'spark',x,38.97,z-1.71,1.77,2.81,.47)
    for s,n in SIDES:
        bevel(lantern,'bark',x+1.71*s,39.11,z-1.57,.41,3.51,.49)
    for x,y,z in [(-20.73,29.74,3.21),(14,31.18,7),(-12,31.67,7)]:
        bevel(shell,'stone',x,y,z,2.74,4.51,2.79)
        bevel(shell,'bark',x,y+2.23,z,3.36,.79,3.36)
        bevel(shell,'torch',x,y+3.82,z,2.23,2.73,2.24)
        for s,n in SIDES:
            bevel(shell,'soil',x+1.21*s,y+3.82,z-1.08,.37,2.91,.39)
        bevel(shell,'soil',x,y+5.37,z,3.41,.64,3.47)
        taper(shell,'wood',(x,y+5.53,z,2.83),(x,y+7.29,z,.47))
    pine=shell.joint('pine',5,30,6)
    # A windswept tree. The roots twist in opposite directions around the
    # little stairs, and the weight of the crown leans beyond the lantern.
    for i in range(5):
        side=-1 if i%2 else 1
        taper(shell,('bark','wood','bark','wood'),
              (12.41,34.11,5.84,3.71),(11.66+side*(2.31+i),32.11,1.17,3.27),
              (11.51+side*(4.39+i*.93),30.81,-5.83,2.44),
              (10.76+side*(5.71+i*1.07),28.67,-11.91,1.71),
              (11.84+side*(6.29+i*.89),25.63,-16.91,.47))
    stem=[(12,27,6),(13.67,34.34,4.14),(11.16,38.17,1.17),
          (6.37,42.77,1.31),(4.07,47.67,3.61),(-3.86,51.22,3.77),(-5.91,54.49,3.31)]
    taper(pine,'bark',*[(x,y,z,7.87-i*.87) for i,(x,y,z) in enumerate(stem)])
    # Two lifted fibres braid along the front of the trunk.
    for side in (-1,1):
        taper(pine,'wood' if side>0 else 'soil',
              (12+side*2.31,29,3.67,2.31),(13-side*2.06,35,1.37,2.28),
              (11-side*1.89,38.31,-1.39,2.23),(8+side*.74,41.11,-1.47,1.77),
              (6+side*.23,43.17,-.41,1.34),(4+side*1.71,47.71,1.14,1.14),
              (-1,52,3.31,.49))
    for i,(x,y,z,w) in enumerate([(25.41,37.83,-3.61,13.67),(13.34,47.36,-2.83,15.13),
                                  (-15.17,49.43,4.68,19.11),(-6.13,55.18,4.04,20.63),
                                  (-21.73,46.76,7.37,12.67),(2.93,53.46,6.39,12.27)]):
        line=stem[(1,3,4,5,5,4)[i]]
        taper(pine,'bark',(*line,2.84),((x+line[0])*.5,(y-7.71+line[1])*.5,z+.63,2.14),
              (x*.89,y-4.14,z,1.76),(x,y-1.73,z,1.23))
        taper(pine,'bark',(x*.89,y-4.14,z,1.73),(x*.87-2.17,y-3.64,z-.27,1.39),
              (x*.69-3.14,y-1.93,z-.44,.83))
        bough=pine.joint('bough'+str(i),x,y-3,z)
        bands(bough,('moss','leaf','tip'),R(y-2.17,w*.51,w*.39,w*.09,x,z),
              R(y-.11,w,w*.59,w*.17,x,z),R(y+1.59,w*.86,w*.54,w*.13,x,z),
              R(y+3.58,w*.29,w*.22,w*.06,x+.71,z),north='needles')
        # Needle clusters are uneven along the windward edge and curl
        # around the sides, keeping a recognizable profile from behind.
        for j in range(9):
            theta=radians(360*j/9)
            u=x+cos(theta)*w*.37
            d=z+sin(theta)*w*.23
            h=y+.21+((11*j+7*i)%7)*.13-.11*(u-x)
            a=3.37+(i+j)%3*.44
            bevel(bough,'leaf' if (j+i)%3 else 'tip',u,h,d,a,2.47+(j+i)%3*.49,a*.93,.28,rz=11-j*2)
            bevel(bough,'tip',u-.71,h+1.51,d-.31,a*.77,1.06,a*.73,.23,rz=13-j*2)
        for j in (-2,0,2):
            u=j*w*.19
            v=y+1.82-abs(j)*.78
            bevel(bough,'tip' if (j+i)%3 else 'leaf',x+u,v,z-w*.24,3.14,1.41+i%2,3.36,.19,rz=-j*7)

    shell.translate(0,3.71,0)
    neck.translate(0,-2.63,0)
    for name,t,walk in [('idle',4.18,False),('walk',1.94,True)]:
        c=r.clip(name,t,True)
        c.sway(shell,(1.7,1.5,2 if walk else 1))
        c.sway(shell,(.36,.85 if walk else .53,0),.46,cycles=2 if walk else 1,move=True)
        c.sway(head,(4,7,1.25),.32)
        c.sway(jaw,(3,0,0),.15,cycles=2)
        c.sway(pine,(-1,0,-2.86),.13)
        c.sway(lantern,(6,1,7),.4,cycles=2)
        for j in range(6): c.sway('bough'+str(j),(3,4,3),j*.092)
        for s,n in SIDES:
            c.sway('vine_'+n,(6,4,4),s*.07)
        brace(c,name,0)
    for j,(length,pitch,yaw,arm,height) in enumerate([
        (1.9,13,0,29,2.5),(1.51,7,24,32,1.43),(1.45,21,-11,14,3),(1.78,12,7,17,1),
        (1.96,6,-16,43,1.1),(1.91,15,0,21,3),(1.61,-5,0,31,1),(1.63,9,0,4,1),
        (2.33,22,0,46,4),(1.73,11,18,12,2),(1.48,-8,8,5,-3),(2,-14,-2,22,-5)]):
        key='m'+str(j+1) if j<9 else ('cast','open','die')[j-9]
        c=r.clip(key,length)
        c.attack(shell,(-pitch*.52,-yaw*.45,3),(pitch*.61,yaw*.75,-4),(2,3,3))
        c.attack(shell,(0,height,1.5),(0,-1.63,-3.4),(0,-1,0),move=True)
        c.attack(neck,(pitch*.77,-yaw,0),(-pitch*.9,yaw,-yaw*.33),at=.58)
        c.attack(head,(12,-yaw*.5,-6),(-24,yaw*.43,3),at=.59)
        c.attack(jaw,(-13,1,0),(29,1,0),at=.51)
        c.attack(pine,(pitch*.47,0,-3),(-pitch*.54,0,6),at=.62)
        c.attack(lantern,(-6,-7,-9),(19,0,14),at=.64)
        for i in range(6):
            c.attack('bough'+str(i),(3,0,4),(-pitch,9,11),at=.62+.011*i)
        for s,n in SIDES:
            c.attack('vine_'+n,(-17,4,6),(29,1,-9),at=.61)
        brace(c,key,arm)
    return r


def brace(c,key,arm):
    """Let the carapace rock above each pair of opposite supports.
    The first lash rises from the right paw. The return uses the left.
    A bound guardian crouches over the same set of four planting spots.
    """
    if key in ('idle','walk'):
        beats=[i/32 for i in range(33)]
    else:
        beats=(0,.073,.161,.257,.3416,.41,.47,.48,.49,.5,.51,.52,.53,.54,.55,.56,
               .59,.62,.652,.678,.714,.748,.78,.811,.8416,.89,.94,1)
    for side,n in SIDES:
        for j in range(2):
            tag=n+str(j)
            a,b,p=[c.rig.joints[k+tag] for k in ('leg_','brace_','pad_')]
            upper=difference(b.point,a.point)
            lower=difference(p.point,b.point)
            ul,ll=length(upper),length(lower)
            shift={}
            elbow={}
            wrist={}
            toes={}
            for t in beats:
                parent,offset=frame(c,'citadel',t,spherical=True)
                start=add(offset,apply(parent,a.point))
                h=0
                swing=0
                spread=0
                yaw=0
                if key=='walk':
                    phase=2*pi*(t+.5*(side>0)+.5*j)
                    lift=max(0,cos(phase))**2
                    h=3.97*lift
                    swing=-3.71*sin(phase)
                    spread=.83*lift
                elif key not in ('idle','die','open'):
                    load=min(1,t/.3416)
                    snap=min(1,max(0,(t-.47)/.09))
                    release=min(1,max(0,(t-.62)/.2216))
                    rise=load*(1-snap)
                    hit=snap*(1-release)
                    drive=key in ('m1','m6','m7','m9')
                    lead=(key=='m2' and side>0 or key=='m5' and side<0)
                    if not j and (lead or drive):
                        h=min(9.13,1.97+arm*.18)*rise
                        spread=rise*(5.73 if lead else 1.24)
                        swing=-3.14*rise-2.37*hit
                        yaw=-side*(21 if lead else 9)*rise
                    elif j and key=='m7':
                        leap=max(0,min(1,(t-.56)/.06))*(1-release)
                        h=4.93*leap
                        swing=5.61*leap
                target=add(p.point,(side*spread,h+.16,swing))
                span=difference(target,start)
                distance=length(span)
                drift=scale(span,1-min(ul+ll-.47,max(abs(ul-ll)+.49,distance))/distance)
                start=add(start,drift)
                guide=(side*.38,.17,1 if not j else -1)
                joint=hinge_point(start,target,guide,ul,ll)
                first=align(upper,difference(joint,start))
                second=align(lower,difference(target,joint))
                shift[t]=apply(transpose(parent),drift)
                elbow[t]=angles(product(transpose(parent),first))
                wrist[t]=angles(product(transpose(first),second))
                toes[t]=angles(product(transpose(second),matrix((-1.37*h,yaw-side*4,0))))
            c.move(a,shift).rot(a,elbow)
            c.rot(b,wrist).rot(p,toes)
