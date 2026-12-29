"""A living terrace. The shrine and the pine are attached to the
shell, not to the neck. Separate root feet carry the stone in a slow gait."""
from math import sin, cos, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset


def root_guardian():
    r=Rig('overhaul/root_guardian',{
        'soil':'181014 261414 39211c 593022 783d27',
        'bark':'2d1717 502b20 75402a 9b5b33 cc8b4d',
        'wood':'4c2318 703821 9e633b c38545 e3ae68',
        'moss':'131b0f 26310c 3b4c10 606818 819225',
        'leaf':'384211 62671a 8b9428 aab539 d0da55',
        'tip':'4b420e 7c761a ada129 d5ce3b f2e957',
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
        if 2<=x<=11 and 2<=y<=9 and (x==2 or y==2 or (y<9 and x==11)
                or (y==9 and x<10) or (y==7 and 4<=x<=9) or (x==5 and 4<=y<=7)
                or (y==4 and 5<=x<=8)): return 'ashlar',4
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
            h=scale*(1.21+((j*7+seed*13)%9)*.56)
            xx=x+(j-2)*scale*1.22
            strip(branch,'moss' if j%2 else 'leaf',(xx,y,z),(xx-.31,y-h,z-.81),
                  1.76*scale,1.98*scale,end=(.29,.43))
    for s,n in SIDES:
        # Slabs slope away from the moss and wrap around the shell.
        for i in range(4):
            z=i*10-14
            x=s*(19-(i in (0,3))*3)
            bevel(shell,'stone',x,20.4,z,8.72,10.65,10.14,.17,
                  rz=-24*s,ry=s*(i-1.5)*14,east='relief',west='relief')
            bevel(shell,'ashlar',x+s*2.47,19.89,z+.13,4.74,8.43,9.13,.15,
                  rz=-23*s,ry=s*(i-1.5)*14,east='relief',west='relief')
            bevel(shell,'moss',x-s,25.58,z,9.5,3,10.35,.24,rz=17*s)
            bevel(shell,'leaf',x-1.8*s,27.16,z,7.71,1.71,7.97,.21,rz=17*s)
            for j in range(3):
                u=z+(j-1)*2.39
                strip(shell,'leaf',(x+s*3.25,24.61,u),(x+s*5.06,19.34+j,u-.31),
                      1.84,2.23,end=(.41,.58))
        for k in range(6):
            z=-12.31+k*5.42
            x=s*(21.57+(k%3)*.41)
            y=17.77+(k%4)*1.31
            taper(shell,'leaf',(s*18.71,27.41,z,2.61,3.27),
                  (x,24.94,z-.31,2.17,2.11),(s*24.34,y+2.73,z+.19,1.29,1.64),
                  (s*24.27,y,z+.34,.31))
        for j in range(2):
            x=s*(5.1+j*10)
            bevel(shell,'ashlar',x,24-j*2,-16,10.3,9.1,7.52,.14,rx=-11,rz=-j*16*s,north='relief')
            bevel(shell,'moss',x,28-j*2,-16,10.8,2.35,8.3,.23,rz=-j*16*s)
            fringe(shell,x,28.53-j*2,-19.83,1.34,j+s)
        # Longer carved stones tilt forward on the leading edge.
        # Frame the spiral with one raised lip and a sinking black seam.
        bevel(shell,'stone',s*17.9,20.71,-17.96,9.84,10.86,6.11,
              .11,rx=-14,ry=-s*13,rz=-s*18)
        bevel(shell,'ashlar',s*17.9,20.91,-20.63,8.66,8.91,2.78,
              .11,rx=-13,ry=-s*13,rz=-s*18,north='relief')
        bevel(shell,'moss',s*17.31,25.51,-17.34,10.07,2.37,8.54,.17,rz=-s*17)
        fringe(shell,s*16.37,26.01,-21.63,1.12,s+5)
        for j in range(3):
            x=s*(8.61+j*4.26)
            y=30.11-j*1.19
            bevel(shell,'stone',x,y,-11.12+j*2.67,5.23,5.11-j*.63,5.91,.11,rz=-s*11)
            bevel(shell,'leaf',x-.33*s,y+2.01,-11.71+j*2.67,5.37,1.39,6.11)
        vine=shell.joint('vine_'+n,s*18,25,-18)
        fringe(vine,s*16,26.03,-20.04,1.17,3+s)
        # Twisting roots spread around each toe. The outermost toe
        # flares away from the shell, keeping its pad on the ground.
        for k,z in enumerate((-11,12)):
            foot=r.joint('leg_'+n+str(k),s*12.1,16.3,z)
            bands(foot,('soil','bark','moss','bark'),
                  R(.31,12.11,11.37,3.12,s*17.31,z-1.24),
                  R(4.63,12.91,12.61,3.67,s*17.61,z-1.67),
                  R(9.77,9.38,9.31,2.84,s*16.81,z),
                  R(12.51,11.34,10.42,3.23,s*15.81,z),
                  R(18.73,10.73,11.89,3.41,s*12.73,z+.31))
            fringe(foot,s*16.36,12.21,z-4.91,1.14,k+s)
            for j in range(3):
                x=s*(13.34+3.94*j)
                y=3.77+(1 if j==1 else 0)
                taper(foot,('bark','wood','bark'),
                      (x-4*s,15.62,z-3.47,3.49,3.17),(x-2*s,10.11,z-4.43,2.73,2.76),
                      (x+s*.41,5.69,z-6.32,2.49,2.63),(x+s*.74,1.17,z-6.17,2.86,2.61))
                bands(foot,('stone','ashlar'),R(0,3.81,5.18,.79,x,z-7.59),
                      R(1.69,3.71,4.92,.83,x,z-7.51),R(y,2.31,3.12,.66,x-s*.23,z-6.97))
            for i in range(3):
                u=s*(12.61+i*3.59)
                d=z-5.59
                taper(foot,('bark','wood','wood','bark'),
                      (u-1.61*s,14.61,d+.47,2.34),(u+1.03*s,11.48,d-1.24,2.29),
                      (u-.78*s,7.34,d-2.03,1.86),(u-1.64*s,5.76,d-2.37,1.13),
                      (u-1.54*s,3.41,d-3.84,.44))
            fringe(foot,s*17.91,13.36,z-6.82,1.46,k+s+3)
            fringe(foot,s*18.21,5.31,z-8.16,.81,k+s+5)
            for i in range(3):
                u=s*(13.64+i*3.27)
                taper(foot,('bark','wood','bark'),(u,15.41,z+3.71,3.17),
                      (u-1.28*s,10.87,z+4.09,2.73),(u+.31*s,6.66,z+4.59,2.41),
                      (u+1.24*s,1.07,z+4.63,.84))
            taper(foot,'bark',(s*17.93,16.33,z+.61,3.71),(s*20.48,8.31,z+.17,3.56),
                  (s*22.71,4.91,z-1.11,3.21),(s*23.41,.39,z-2.81,1.06))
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
         (-32.84,0,14.91,4.36,4.39,.31))
    jaw=head.joint('jaw',0,11.52,-23)
    keel(jaw,'wood',(-22.01,0,11.72,10.73,4.07,.27),(-27.19,0,11.66,6.76,3.41,.31),
         (-31.63,0,12.22,3.36,2.01,.29))
    bevel(jaw,'pollen',0,12.71,-28.93,5.81,.61,4.13,.19)
    bevel(head,'leaf',0,21.26,-22.27,11.63,2.71,8.83,.24)
    for s,n in SIDES:
        strip(head,'shade',(s*1.87,16.61,-30.34),(s*5.79,18.11,-25.49),1.71,2.76,end=(2.81,3.47))
        strip(head,'spark',(s*2.81,16.97,-30.63),(s*4.76,17.71,-28.57),.71,1.11,end=(1.21,1.46))
        taper(head,'wood',(s*1.51,17.54,-31.71,1.49),(s*3.86,19.41,-28.81,2.46),
              (s*8.19,20.91,-24.31,.62))
        bevel(head,'shade',s*1.16,15.38,-32.81,.78,1.14,.59,.28,rz=s*24)
        strip(head,'bone',(s*3.63,14.17,-29.11),(s*3.01,11.93,-30.29),.79,.83,end=(.15,.26))
        taper(head,('bark','wood','wood','bone'),
              (s*3.01,18.37,-25.41,3.43),(s*7.14,21.43,-24.76,2.89),
              (s*12.33,23.58,-23.37,2.03),(s*14.63,27.04,-22.27,1.21),
              (s*15.01,29.53,-21.37,.19))
        taper(head,'wood',(s*9.11,22.43,-24.37,1.91),(s*9.86,25.91,-24.37,1.19),
              (s*11.81,27.63,-24.41,.23))
        taper(head,'wood',(s*7.18,21.43,-24.46,1.31),(s*6.48,24.16,-24.13,.94),
              (s*7.27,27.08,-23.56,.17))
        taper(head,'bark',(s*4.27,16.24,-27.31,2.37),(s*8.31,14.93,-24.74,2.31),
              (s*10.81,12.63,-21.84,1.97),(s*11.07,9.71,-19.17,.44))
        taper(head,'wood',(s*3.89,17.03,-29.17,1.26),(s*7.19,17.26,-27.19,1.14),
              (s*9.53,15.67,-25.07,.23))
        fringe(head,s*5.31,14.31,-26.69,1.24,s+3)
        fringe(head,s*1.73,11.63,-30.63,.94,s+7)
    # Lantern gate and its four terraces.
    for i in range(4):
        bevel(shell,'ashlar',-6.2,28.7+1.4*i,-15.3+2.5*i,8.4,1.55,3.64,.14)
    for s,n in SIDES:
        x=-6.2+4.39*s
        bevel(shell,'stone',x,36.91,-6,2.19,9.26,2.43)
        bevel(shell,'ashlar',x,33.51,-6,2.93,2.16,3.29)
        bevel(shell,'ashlar',x,40.45,-6,3.01,1.83,3.09)
        strip(shell,'ashlar',(-6.2,43.49,-6),(-6.2+s*5.61,40.93,-6),2.1,3.72,end=(1.83,4.31))
    bevel(shell,'bone',-6.2,40.98,-6,11.36,1.06,3.53)
    for j in range(4):
        x=1.38+j*2.33
        h=2.16+((j*7)%4)
        bevel(shell,'ashlar',x,32+h*.46,-8.33+j*.74,2.19,h,3.76,.16,rz=j*3)
    lantern=shell.joint('lantern',-6.2,40.54,-6.81)
    bevel(lantern,'wood',-6.2,38.38,-6.8,3.91,5.34,3.84)
    bevel(lantern,'torch',-6.2,37.83,-6.86,3.63,3.91,4.11)
    bevel(lantern,'spark',-6.2,37.63,-9.01,2.01,2.83,.61)
    for x,z in [(-14,-12),(14,7),(8,-15),(-12,7)]:
        bevel(shell,'stone',x,31,z,1.91,4.54,2.07)
        bevel(shell,'torch',x,33.91,z,1.97,2.34,1.99)
        bevel(shell,'ashlar',x,35.24,z,2.73,.79,2.71)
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
    taper(pine,'bark',*[(x,y,z,8.61-i*.91) for i,(x,y,z) in enumerate(stem)])
    # Two lifted fibres braid along the front of the trunk.
    for side in (-1,1):
        taper(pine,'wood' if side>0 else 'soil',
              (12+side*2.31,29,3.67,2.31),(13-side*2.06,35,2.83,2.11),
              (8-side*.76,42,1.57,1.54),(1+side*1.15,47.71,4.71,1.06),
              (-1,52,3.31,.49))
    for i,(x,y,z,w) in enumerate([(19.41,40,3,14.17),(10.34,48.36,-3,17.03),
                                  (-15.42,49.43,4.68,22.31),(-7.3,55.18,4.04,21.37),
                                  (-19.83,46.11,9.37,14.37),(2.93,53.46,7.39,16.27)]):
        line=stem[(1,3,4,5,5,4)[i]]
        taper(pine,'bark',(*line,3.34),(x*.76,y-4.11,z,2.16),(x,y-1.83,z,1.23))
        bough=pine.joint('bough'+str(i),x,y-3,z)
        bands(bough,('moss','leaf','tip'),R(y-2.17,w*.51,w*.39,w*.09,x,z),
              R(y-.11,w,w*.59,w*.17,x,z),R(y+1.59,w*.86,w*.54,w*.13,x,z),
              R(y+3.58,w*.29,w*.22,w*.06,x+.71,z),north='needles')
        # Needle clusters are uneven along the windward edge and curl
        # around the sides, keeping a recognizable profile from behind.
        for j in range(13):
            theta=radians(360*j/13)
            u=x+cos(theta)*w*.37
            d=z+sin(theta)*w*.23
            h=y+.51+((11*j+7*i)%7)*.26
            a=3.47+(i+j)%3*.54
            bevel(bough,'leaf' if (j+i)%3 else 'tip',u,h,d,a,2.79+(j+i)%3*.71,a*.93,.28,rz=11-j*2)
            bevel(bough,'tip',u-.71,h+1.51,d-.31,a*.77,1.06,a*.73,.23,rz=13-j*2)
        for j in range(7):
            u=(j-3)*w*.13
            v=y+1.81-abs(j-3)*.59
            bevel(bough,'tip' if (j+i)%3 else 'leaf',x+u,v,z-w*.24,2.81,1.41+j%2,3.36,.19,rz=12-j*4)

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
            if walk:
                for j in range(2):
                    u=.5 if (s==1)==(j==1) else 0
                    a='leg_'+n+str(j)
                    c.sway(a,(11,0,3),u)
                    c.move(a,{i/16:(0,3.39*max(0,sin((i/16+u)*6.2831853)),
                                          2.33*cos((i/16+u)*6.2831853)) for i in range(17)})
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
            c.attack('leg_'+n+'0',(-arm,-yaw*.66,s*arm*.27),(6,4,-2*s),(8,2,2*s))
            c.attack('leg_'+n+'0',(s,height,1),(s,-.16,-3),ZERO,move=True)
            c.attack('leg_'+n+'1',(7,0,3*s),(-6,3,-3*s))
    return r
