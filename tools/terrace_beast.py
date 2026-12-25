"""A living terrace. The shrine and the pine are attached to the
shell, not to the neck. Separate root feet carry the stone in a slow gait."""
from math import sin, cos, radians
from rig_art import Rig, SIDES, ZERO, offset


def root_guardian():
    r=Rig('overhaul/root_guardian',{
        'soil':'181014 261414 39211c 593022 783d27',
        'bark':'2d1717 502b20 75402a 9b5b33 cc8b4d',
        'wood':'4c2318 703821 9e633b c38545 e3ae68',
        'moss':'131b0f 26310c 3b4c10 606818 819225',
        'leaf':'26300c 505c13 70831a 99ae2b c7d53b',
        'tip':'3a410c 707918 96a526 c6cd39 e7e65b',
        'stone':'302325 493737 665047 8e7965 aa9474',
        'ashlar':'493535 655049 907865 b39c7a d4bd9b',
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
    shell.box('soil',0,14,1,34,14,35)
    shell.box('stone',0,22,1,38,10,33)
    shell.box('ashlar',0,27,1,30,7,30)
    shell.box('moss',0,30,1,27,4,25)
    shell.box('leaf',0,31.5,1,21,3,23)
    for s,n in SIDES:
        # Slabs slope away from the moss and wrap around the shell.
        for i in range(4):
            z=i*10-14
            x=s*(19-(i in (0,3))*3)
            shell.box('stone',x,20.4,z,8.72,10.65,10.14,rz=17*s,ry=s*(i-1.5)*14,
                      **{('east' if s>0 else 'west'):'relief'})
            shell.box('moss',x-s,25.58,z,9.5,3,10.35,rz=17*s)
            shell.box('leaf',x-1.8*s,27.16,z,7.7,1.72,7.97,rz=17*s)
            shell.box('ashlar',x+3*s,18.7,z+.24,3.52,5.26,7.32,rz=17*s)
        for j in range(2):
            x=s*(5.1+j*10)
            shell.box('ashlar',x,24-j*2,-16,10.3,9.1,7.52,rx=-11,rz=-j*16*s,north='relief')
            shell.box('moss',x,28-j*2,-16,10.8,2.35,8.3,rz=-j*16*s)
        vine=shell.joint('vine_'+n,s*18,25,-18)
        for i in range(4):
            vine.box('moss' if i%2==0 else 'leaf',s*(17-i*1.67),23+i%2,-20,1.6,4.55+i*1.24,1.6)
        # Root feet, lifted pads, worn stone claws and binding loops.
        for k,z in enumerate([-11,12]):
            foot=r.joint('leg_'+n+str(k),s*12.1,16.3,z)
            foot.box('soil',s*14.15,10,z,11.63,15.33,10.73,rz=15*s)
            foot.box('bark',s*17.3,5,z-1,10.4,9.14,11.55)
            foot.box('moss',s*17.3,9.25,z-1,10.73,3.4,11.81,rz=8*s)
            foot.box('leaf',s*16.77,10.93,z-1,7.19,1.86,9.33)
            for j in range(3):
                x=s*(13.6+3.6*j)
                foot.beam('bark' if j!=1 else 'wood',(x-3*s,13.54,z-4),(x,2.32,z-5.52),3.5,4.8)
                foot.box('stone',x,2.09,z-7.21,3.51,4.14,3.82,rx=11)
                foot.box('ashlar',x,1.33,z-8.3,3.18,2.46,2.12)
    neck=shell.joint('neck',0,14,-10)
    neck.box('soil',0,15.2,-17,14.42,12,13.62)
    head=neck.joint('mask',0,16,-20)
    head.box('bark',0,15.73,-23.7,14.72,11.85,11.31)
    head.box('soil',0,13.62,-27,12.87,7.57,7.96)
    jaw=head.joint('jaw',0,11.52,-23)
    jaw.box('wood',0,10.76,-26.21,11.76,3.47,8.48)
    jaw.box('pollen',0,12.72,-28.83,8.72,1.32,4.16)
    head.box('bark',0,15.15,-29,7.21,4.59,7.41)
    head.box('wood',0,16.27,-30.3,7.49,2.36,5.74)
    head.box('leaf',0,21.26,-22.27,12,3.57,9.39)
    for s,n in SIDES:
        head.box('shade',4.52*s,17.41,-28.62,5.48,4.33,3.84,rz=16*s)
        head.box('spark',4.51*s,17.25,-30.69,3.35,1.51,1.41,rz=17*s)
        head.box('wood',4.4*s,19.53,-29.76,8.53,2.38,2.43,rz=25*s)
        head.box('shade',s*2.31,15.52,-32.79,1.22,1.75,1.05,rz=s*24)
        head.box('bone',s*4.78,12.67,-30.72,1.33,2.78,1.54,rz=11*s)
        head.beam('bark',(s*4,18,-24),(s*11,22,-20.26),3.34,4.3)
        head.beam('wood',(s*10,21,-21),(s*15,27,-19),2.59,2.53)
        head.beam('bone',(s*14,26,-19),(s*17,28.72,-18),1.48)
        head.beam('wood',(s*9.71,21,-21),(s*12.3,26,-25),1.8)
        for j in range(3):
            head.box('moss',s*(4.2+j*1.88),12.5-j*.9,-25.7-j,1.71,6+j*.8,2.23,rz=-s*8)
    # Lantern gate and its four terraces.
    for i in range(4):
        shell.box('ashlar',6.2,28.7+1.4*i,-15.3+2.5*i,8.4,1.55,3.64)
    for s,n in SIDES:
        x=6.2+5.11*s
        shell.box('stone',x,37.32,-6,2.55,10.37,2.97)
        shell.box('ashlar',x,33.79,-6,3.2,2.16,3.51)
        shell.box('ashlar',x,42.3,-6,3.4,2.3,3.56)
        shell.box('ashlar',6.2+3.68*s,44.24,-6,8.44,2.24,5.11,rz=-s*24)
    shell.box('bone',6.2,41.38,-6,13.15,1.8,4.4)
    lantern=shell.joint('lantern',6.2,40.54,-6.81)
    lantern.box('wood',6.2,37.66,-6.8,5,6.86,4.77)
    lantern.box('torch',6.2,37.82,-6.86,4.68,4.83,5.44)
    lantern.box('spark',6.2,37.48,-9.64,2.82,3.63,.83)
    lantern.box('leaf',6.2,46.6,-6.4,5.54,2.14,4)
    for x,z in [(14,-12),(-14,7),(-8,-15),(12,7)]:
        shell.box('stone',x,31,z,2.94,5.84,2.7)
        shell.box('torch',x,34.82,z,2.68,3.11,2.87)
        shell.box('ashlar',x,36.38,z,4.24,1.42,4.31)
    pine=shell.joint('pine',-5,30,6)
    stem=[(-6,27,7),(-11,36,6),(-8,43,4),(-3,48,6),(-4,52,4)]
    for i,(a,b) in enumerate(zip(stem,stem[1:])):
        pine.beam('bark',a,b,8-i*1.27)
        pine.beam('wood',offset(a,x=2,z=-2.6),offset(b,z=-2.8),2.62)
    for i,(x,y,z,w) in enumerate([(-19,40,3,17),(-14,47,-2,18),(13,47,10,20),
                                  (-1,53,6,26),(7,50,8,14),(-8,55,5,13)]):
        line=stem[min(i+1,3)]
        pine.beam('bark',line,(x,y-2,z),3)
        bough=pine.joint('bough'+str(i),x,y-3,z)
        bough.box('moss',x,y-1,z,w,4,w*.63)
        bough.box('leaf',x,y+1,z+.5,w*.91,3,w*.58,north='needles')
        bough.box('tip',x+1,y+2.8,z,w*.65,1.89,w*.39)
        for s,_ in SIDES: bough.box('leaf',x+s*w*.43,y,z-2.45,w*.27,2.6,6.3,rz=-s*13)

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
