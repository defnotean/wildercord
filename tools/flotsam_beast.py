"""Shipwreck on its knuckles, a lighthouse bell split down to its sea fire.
The slumped arch on its back and each of its cargo chains ride separate bones."""
from math import pi, cos, sin, tan
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset


def drowned_bell_warden():
    r=Rig('overhaul/drowned_bell_warden',{
        'tar':'0e090f 1b1217 251920 392420 51332b',
        'wreck':'24151a 3d2421 5b382d 82563d ba8450',
        'oak':'402223 673c2c 965a3a c58559 f3ba7c',
        'rot':'443028 584135 80705b ae9870 eace9a',
        'iron':'130f1a 251d26 402f2b 73513a bd8761',
        'tin':'382628 593b27 89613d b48852 e2be7f',
        'bell':'553421 8b562a b17a35 d99e54 ffca7b',
        'edge':'76411e b67933 e6ab51 ffda7c fff6c9',
        'verdigris':'15222a 264040 336459 568879 83b398',
        'coral':'471b21 81302b be4636 f57957 ffb782',
        'kelp':'131b1b 273124 414932 78783a bab36c',
        'sail':'441722 6e182a 94253b c54b48 f7a062',
        'bone':'79534d 9f7965 d3b199 f7debf fff6ec',
        'linen':'39232d 714542 e2c8aa f6dece fff3dc',
        'fire':'098e92 11ecbe f7ffde',
        'drip':'0a5f62 07ada5 62fcd4'
    },{'drip':'glow','fire':'eyes'})
    def metal(x,y):
        p=abs(x-6)
        if y in (1,13):return 'edge',3
        if 3<=y<=12 and (p==0 or p==1 and y in (4,9) or p==2 and y==5):return 'edge',4 if y<7 else 2
        if (x*12+y*3+x*y)%31<6 or min(x,12-x)<2 and y>9:return 'verdigris',1+(x*y%3)
        return 'bell',min(4,1+(x//3)%3+int(y==2))
    def wood(x,y):
        if (x+y//6)%8 in (0,1):return 'tar',2
        if x in (3,11) and y in (2,24):return 'tin',3
        if (x*13+y//3)%9<2:return 'oak',1+(x+y//4)%3
        return 'wreck',(1 if y>17 else 2)+(x*y%7==0)
    r.texture('weathered',13,15,metal)
    r.texture('grain',15,27,wood)
    b=r.root.joint('wreck',0,25,6)
    bands(b,('tar','wreck','tar'),R(14.57,21.37,18.54,5.39,0,4.31),
          R(21.74,25.63,21.81,5.77,0,5.43),R(38.72,31.11,24.32,6.13,0,4.29),
          R(46.73,24.49,21.54,4.71,0,4.31))
    for i in range(7):
        x=(i-3)*4.6
        b.box('wreck',x,30+i%3,-7,4.7,21+3*(i%2),8,rz=(i-3)*-3,north='grain')
        b.box('iron',x,39,12,5.2,27,10,rz=(i-3)*-4)
    bevel(b,'iron',0,43,2,46.24,11.74,20.81,.21,rx=-8)
    bevel(b,'oak',0,45,-9,45.21,4.57,5.21,.21,rz=-6)
    # Salt-stiffened linen caught beneath the cracked yoke.
    for j in range(3):
        taper(b,'bone' if j==1 else 'linen',(-21.31+j*.44,49.41,-11.84,2.27,1.36),
              (-14.23,44.41-j*.77,-13.71,2.48,1.71),(-9.51,33.41-j*.77,-14.71,2.53,1.47),
              (-3.13,30.74-j*.83,-15.33,2.31,1.43),(6.11,33.81-j*.89,-13.64,1.61,1.16))
    # The bell is hollow, with an entire polygon removed from the front.
    # A broken piece survives just above the lip.
    head=b.joint('bell',0,56,-10)
    head.hoop('iron',0,56,-13,5.4,2.6,6,9,-10,188)
    bevel(head,'tin',0,61.4,-12,3.66,3.5,9,.25)
    bands(head,('tin','bell'),R(49.61,17.29,17.29,5.1,0,-15.32),
          R(52.94,15.91,15.91,4.66,0,-15.32),R(55.11,7.21,7.21,2.09,0,-15.32))
    def oxidation(x,y):
        if ((x-4)**2+(y-13)**2<11 or (x-9)**2+(y-5)**2<7
                or (x*y+x+7*y)%79<4):
            return 'verdigris',1+(x*y)%3
        if (x+y)%17==3:return 'tin',3
        return 'bell',1+(x+2*y)%11//8
    r.texture('salt',13,19,oxidation)
    for i in range(16):
        def hoop(ink,y1,r1,y2,r2,depth,face=None):
            def section(y,radius):
                return R(y,radius*tan(pi/16)*2.11,depth,.14,0,-15.32-radius)
            cut(head,ink,section(y1,r1),section(y2,r2),ry=i*22.5,pivot=(0,0,-15.32),north=face)
        hoop('tin',50.27,8.81,52.07,8.37,1.96)
        hoop('edge',51.61,8.69,52.47,8.39,2.36)
        if i==0:continue
        hoop('bell',38.23,11.37,50.41,8.59,2.11,'weathered' if i==8 else 'salt')
        hoop('tin',35.49,13.29,38.41,11.33,2.51)
        hoop('edge',34.86,13.43,35.91,13.11,2.76)
    # Serrated sides of the fracture leave real negative space between
    # the two flared halves. A cross survives on the upper shard.
    cut(head,'bell',R(44.73,2.87,1.69,.21,-.94,-25.64,-.54),
        R(50.41,3.83,2.16,.37,0,-23.71))
    taper(head,'tin',(1.69,48.79,-24.47,1.46),(1.13,45.21,-25.38,1.34),
          (1.91,42.67,-26.17,1.09),(.41,40.19,-26.34,.37))
    strip(head,'edge',(-.49,49.81,-25.61),(-.73,45.67,-26.46),.71,.69)
    strip(head,'edge',(-2.17,48.47,-26.13),(1.11,48.51,-25.86),.69,.53)
    bevel(head,'tar',0,42,-16.2,14.31,12.79,12.41,.28)
    taper(head,'fire',(-.31,45.11,-24.91,.41),(.74,42.43,-25.86,.91),
          (-.79,39.81,-26.58,1.93),(-.17,35.19,-27.67,1.36))
    tongue=head.joint('tongue',0,44,-16.3)
    bevel(tongue,'tin',0,36,-16,2.34,12,2.41,.27)
    bevel(tongue,'verdigris',0,31,-16,3.31,4.41,3.36,.29)
    for j in range(5):
        x=.83*(j-2)
        h=(3.61,6.79,11.76,5.41,4.31)[j]
        taper(head,'drip' if j%2==0 else 'fire',(x*.73,38.21,-26.97,.48),
              (x,34.46,-28.73,1.16),(x+.72+h*.14,34.49-h*.64,-28.29,.49),
              (x+1.13+h*.27,34.49-h,-27.83,.14))
    # Torn pennants below the bell leave daylight through the ribs.
    for i,x in enumerate([-12,-7,-3,2,7,12]):
        rag=b.joint('rag'+str(i),x,36,-11)
        h=[14,20,18,24,16,13][i]
        ink='sail' if i!=2 else 'tar'
        z=-12-i%3
        bands(rag,ink,R(36-h,2.42,.91,.14,x*.83,z+.78),
              R(27.79,4.31,1.14,.19,x,z-.33),R(36.11,4.54,1.21,.17,x,z))
        for j in (-1,1):
            strip(rag,ink,(x*.83+j*.71,36-h+.87,z+.63),(x*.81+j,36-h-2.14-(j+i)%4,z+.97),
                  1.69,1.17,end=(.31,.38))
        if i==3:
            bevel(rag,'edge',x,21.36,z-.96,.61,10.73,.41)
            for y in (18.01,24.51):bevel(rag,'edge',x,y,z-1.11,3.27,.71,.54)
    abbey=b.joint('railing',0,46,10)
    for i in range(11):
        x=(i-5)*4.8
        h=8+(5*i)%13
        abbey.box('wreck',x,45+h/2+x*.12,10,4.6,h,4.7,rz=-6,north='grain')
        if i%3==0:abbey.box('iron',x,45+h+x*.12,10,5.6,2.3,6)
    for y in [48,54]:abbey.box('oak',0,y,5.78,55,2.8,3.3,rz=7)
    abbey.path('iron',[(-24,44,6),(-25,62,6),(-21,68,6),(-15,73,6),(-9,67,6),(-8,62,6),(-8,47,6)],3,5)
    abbey.box('oak',-16,63.5,6,1.4,16,1.4)
    abbey.box('tin',-16,62,6,7,2,2,rz=45)
    abbey.box('tin',-16,62,6,7,2,2,rz=-45)
    def coral(j,x,y,z,m):
        j.path('coral',[(x,y,z),(x+2*m,y+4,z),(x+m,y+9,z)],1.26)
        j.path('coral',[(x+2*m,y+4,z),(x+5*m,y+6,z),(x+5*m,y+8.7,z)],1)
        j.path('coral',[(x+m,y+2,z),(x-3*m,y+5,z),(x-3*m,y+8,z)],1.1)
        j.beam('coral',(x-3*m,y+5,z),(x-5*m,y+6,z),.92)
    def shells(j,x,y,z,s):
        for i,h in enumerate([1.8,2.4,1.37]):
            a=x+s*(i-1)*3.11
            bevel(j,'bone',a,y+i%2,z,1.97*h,1.23*h,1.81*h,.27,rx=-90,rz=s*(i-1)*12)
            for dx in (-1,1):
                bevel(j,'tar',a+.41*h*dx,y+.23+i%2,z-.61*h,.57*h,.65*h,.64,.29)
    for s,n in SIDES:
        thigh=b.joint('thigh_'+n,10*s,27,7)
        strip(thigh,'tar',(9*s,27,7),(14*s,14,10),10.36,13.73,end=(8.63,10.14))
        bevel(thigh,'wreck',12*s,18,4,9.71,11.44,8.7,.21,rz=-s*10,north='grain')
        shin=thigh.joint('shin_'+n,14*s,15,8)
        bevel(shin,'tar',14*s,9.8,9,8.31,15.36,9.24,.26)
        bevel(shin,'iron',14*s,9.2,9,9.38,2.23,10.72,.23)
        bevel(shin,'wreck',14*s,3.2,5,10.41,6.3,16.34,.23)
        for j in (-1,0,1):
            bevel(shin,'oak',14*s+j*3.64,3.32,-3.3,3.42,5.61,6.88,.21,rx=8,north='grain')
        upper=b.joint('shoulder_'+n,18*s,44,0)
        strip(upper,'tar',(18*s,46,2),(26*s,26,-5),16.37,17.68,end=(11.46,12.14))
        for i in range(6):
            a=i*pi/3
            x,z=24*s+6.72*cos(a),-2+6.72*sin(a)
            strip(upper,'wreck' if i%2 else 'oak',(x-3.26*s,47-i%3,z+3.21),
                  (x+1.86*s,25-i%3,z-3.71),6.53,6.39,end=(5.74,5.71),north='grain')
        bevel(upper,'iron',23*s,43,-1,20.64,6.61,19.13,.23,rz=11*s,rx=10)
        bevel(upper,'tin',23*s,45.3,-1,21.09,2.41,19.53,.21,rz=11*s,rx=10)
        bevel(upper,'rot',22*s,47,-1.8,18.21,3.94,18.04,.27,rz=13*s,rx=6)
        shells(upper,23*s,47,-10,s)
        if s<0:
            coral(upper,26*s,49,-2,s)
            coral(upper,20*s,49,-6,-s)
            upper.box('bone',19*s,45,-11,5.3,3.7,3.6,rz=-28)
            for j in range(6):
                x=s*(13+j*3.22)
                strip(upper,'linen',(x,47.9,-10.61),(x+s*.7,42.61-j%4*3,-12.19),
                      3.46,1.87,end=(.42,.56))
        else:
            upper.box('kelp',25,47,2,12,4,18)
            for j in range(4):
                upper.box('kelp',20+j*3.6,42,-11.43,2.8,6+j*3.11,1.22,rz=8-j*4)
        cuff=upper.joint('cuff_'+n,26*s,27,-5)
        strip(cuff,'tar',(26*s,28,-4),(26*s,9,-14),13.46,14.51,end=(16.31,16.54))
        for j in range(-2,3):
            strip(cuff,'wreck' if j%2 else 'oak',(26*s+j*2.91,28.46,-11.34),
                  (26*s+j*3.41,9.23,-19.63),3.41,5.69,end=(3.66,6.21),north='grain')
        bevel(cuff,'iron',26*s,24,-7.75,18.63,4.46,20.34,.24,rx=22)
        if s<0:
            for k,y in enumerate((15,24)):
                for i in range(14):
                    a=i*pi/7
                    x,z=-26+11.71*sin(a),-14.53-cos(a)*12.39+4.81*k
                    cy=y-3.41*cos(a)+1.47*sin(a)+1.31
                    turn=-360*i/14
                    # The links slide through one another, leaving the
                    # wet oak visible through the broad oval openings.
                    if i%2:
                        bevel(cuff,'bell',x,cy,z,7.09,1.89,2.36,.21,ry=turn,rz=11)
                    else:
                        for d in (-1,1):
                            bevel(cuff,'edge',x,cy+d*1.54,z,5.86,1.16,1.53,.23,ry=turn,rz=11)
                            bevel(cuff,'bell',x+d*2.83*cos(a),cy+d*.53,z+d*2.83*sin(a),
                                  1.47,3.13,1.51,.26,ry=turn,rz=11)
        else:
            cuff.box('verdigris',26,19.2,-10,20.2,4.3,21.42,rx=23,rz=13)
            shells(cuff,27,20,-21.5,1)
            coral(cuff,34,23,-14,1)
            for j in range(5):
                cuff.box('kelp',31+j*1.36,16,-18+j*3.3,2.7,14+(j*7)%9,2,rz=7)
        fist=cuff.joint('knuckles_'+n,26*s,11.6,-15)
        bevel(fist,'wreck',26*s,7.7,-16.23,18.31,10.71,16.41,.27,rx=5)
        for j in range(4):
            x=26*s+(j-1.5)*5.04
            z=-23.28+abs(j-1.5)*1.81
            bands(fist,('iron','wreck','oak'),
                  R(0,4.34,7.73,.89,x,z-.86),R(2.19,4.74,8.47,.98,x,z-.69),
                  R(8.34,4.83,8.11,.96,x,z-.97),R(13.57-j%2,4.71,7.21,1.09,x-s*.37,z+1.31),
                  north='grain')
            bevel(fist,'rot',x,7.77,z-4.31,4.71,2.44,2.47,.18,rx=15,rz=(j-1.5)*-4)
            bevel(fist,'iron',x,7.79,z-5.57,.68,.71,.64,.23)
        strip(fist,'wreck',(19*s,11.8,-17),(15*s,4.3,-22.3),5.27,5.63,end=(4.08,4.39))
        shells(cuff,22*s,26,-17.2,s)
    for label,duration,walk in [('idle',4.35,False),('walk',1.91,True)]:
        c=r.clip(label,duration,True)
        c.sway(b,(1.5 if walk else .32,.97,.49),.4,(0,1.1,0),move=True)
        c.sway(b,(2.5,6 if walk else 1.94,2),.82)
        c.sway(head,(5,6,4),.23,(15,0,-18))
        c.sway(tongue,(10,1,11),.41)
        c.sway(abbey,(4,2,3),.31)
        for i in range(6):c.sway('rag'+str(i),(6,-4,9),i*.09)
        for s,n in SIDES:
            phase=s*.25
            c.sway('thigh_'+n,(23 if walk else 2,0,0),phase)
            c.sway('shin_'+n,(12 if walk else 1,0,2*s),phase+.21)
            c.sway('shoulder_'+n,(-18 if walk else -2,5,2*s),phase)
            c.sway('cuff_'+n,(10 if walk else 2,2,0),phase+.06)
            c.sway('knuckles_'+n,(7 if walk else 3,-2,s*4),phase+.26)
    bed=r.clip('bed',5.2,True)
    bed.sway(b,(1,0,.6),.1,(-12,3,-6))
    bed.sway(b,(0,.6,0),.31,(0,-11,1),move=True)
    bed.sway(head,(1,0,2),.6,(-11,0,25))
    bed.sway(tongue,(1,0,4),.2)
    for s,n in SIDES:
        bed.sway('shoulder_'+n,(2,0,0),.1,(16,s*24,s*15))
        bed.sway('cuff_'+n,(1,1,0),.5,(27,0,0))
    # Time, body twist, bell swing, chained forearm, free forearm, vertical blow.
    for name,t,twist,clang,p,q,weight in [
        ('m1',2.1,-4,42,16,22,-4),('m2',1.57,15,21,13,7,-1),
        ('m3',1.9,7,36,-6,-7,4),('m4',1.54,43,19,71,8,2),
        ('m5',1.76,-22,41,17,91,5),('m6',1.92,7,32,68,77,7),
        ('m7',1.28,3,53,39,29,1),('m8',1.32,-13,-12,-24,45,-4),
        ('m9',1.34,12,4,11,27,-2),('m10',1.72,2,-8,44,44,2),
        ('m11',2.16,-4,69,27,19,-5),('m12',1.81,-29,32,86,-12,-1),
        ('m13',1.36,24,-19,43,37,3),('m14',1.92,9,81,31,9,-3),
        ('m15',1.85,-24,48,24,32,4),('m16',1.4,-15,28,36,8,6),
        ('m17',1.64,22,-12,-12,1,-5),('m18',2.44,15,91,72,52,-3),
        ('open',1.5,-14,1,-7,-9,4),('cast',1.7,7,54,26,13,-3),
        ('die',2.38,27,-21,16,18,14)]:
        c=r.clip(name,t)
        shell=name in ('m10','m13')
        c.attack(b,(weight*1.4,-twist,4),(-weight*1.3,twist,-4),(-4,-6,-2))
        c.attack(b,(0,2.7,2),(0,-weight,-3),(0,0,-1),move=True)
        c.attack(head,(-7,13,-9),(clang,-19,23),(18,3,9),rest=(18,0,13))
        c.attack(tongue,(-28,10,13),(42,0,-27),(-17,0,14),at=.62)
        c.attack(abbey,(13,4,6),(-9,1,-8),(4,2,3),at=.61)
        for s,n in SIDES:
            lift=p if s<0 else q
            c.attack('shoulder_'+n,(lift,-12*s,13*s),
                     (44 if shell else max(0,weight*2),s*(32 if shell else 5),3*s),(9,0,7*s))
            c.attack('cuff_'+n,(27,3*s,9*s),(17 if shell else -9,s*36,-14*s),(2,7*s,6*s),at=.57)
            c.attack('knuckles_'+n,(-19,0,6*s),(36,5,-11*s),at=.58)
            c.attack('thigh_'+n,(-4,6*s,6*s),(weight*1.2,0,-3*s))
        for i in range(6):c.attack('rag'+str(i),(13,6,-14),(-18,2,17),at=.58+.01*i)
    return r
