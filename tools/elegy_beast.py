"""Mortuary procession. A long-beaked ivory mask and a dangling beacon
cut the silhouette of the bearer, followed by nine torn mourning pennants."""
from rig_art import Rig, SIDES, ZERO, offset


def lantern_bearer():
    r=Rig('overhaul/lantern_bearer',{
        'black':'06070f 0c0e1a 111826 19222c 273037',
        'veil':'101420 161e28 23323c 344952 527071',
        'reed':'12222c 21363a 345254 497475 89a09a',
        'green':'163a40 20515b 266a69 3c8a82 7ebcab',
        'hem':'3e2928 6b4336 935731 cb8b51 ffd48b',
        'bronze':'331b19 5e3522 996237 cc8e55 f8c986',
        'gold':'744024 a76a37 d89b51 ffcf72 fff3ae',
        'hand':'553633 764c44 a87858 cd996b f2d398',
        'ivory':'8c624b b48c67 deba85 ffe1b0 fff4d4',
        'ice':'0d5e7b 14b5cd 49fffb',
        'soul':'2fe7d2 77ffec eaffff'
    },{'ice':'glow','soul':'eyes'})
    def embroidery(x,y):
        p=abs(x-6)
        if p==5:return 'bronze',y%4
        if p==0 and y%9!=0 or p+abs((y+5)%12-6)==3:
            return 'gold',1+y%3
        if x in (2,10) and y%8==1:return 'reed',4
        return 'black',min(3,(x//2+y//14)%4)
    r.texture('embroidered',13,37,embroidery)
    root=r.root.joint('mantle',0,28,1)
    root.box('black',0,23,2,10.3,35.2,8.27,rx=5)
    root.box('veil',0,14.24,0,14.5,23.5,12.45)
    root.box('black',0,4,3,19,7.7,15)
    root.box('black',0,22,-6.8,8.55,37.35,1.79,north='embroidered')
    for j in range(4):
        root.box('gold',0,31-j*7.63,-8.32,2.12,2.12,.89,rz=45)
        root.box('green',0,31-j*7.63,-8.93,1.04,1.06,.48,rz=45)
    for s,n in SIDES:
        root.beam('reed',(s*4.23,37,-5),(s*8.74,4,-5),2.26,3.56)
        root.beam('gold',(s*4.23,37,-7),(s*6.68,4,-7),.64,.74)
        root.beam('veil',(s*3.8,29,0),(s*10,3,0),4.82,10.31)
        root.box('reed',s*7,3.05,-1.37,5.32,5.87,15.41,rz=s*11)
        root.box('black',s*10.74,1.28,2.67,7.82,2.54,15.1,rz=s*3)
        root.box('veil',s*10.46,1.65,-6.51,7.92,3.16,8.39,ry=s*21)
        for j in range(3):
            root.box(('black','veil','reed')[j],s*6.7,34.32+j*2.55,-.33,
                     9.41-j*1.2,5.03,12.34,rz=-s*26,rx=3)
    root.box('bronze',0,36.5,-7.34,4.2,4.2,1.56,rz=45)
    root.box('gold',0,36.5,-8.37,2.93,2.93,.7,rz=45)
    root.box('ice',0,36.5,-9,1.86,1.93,.91,rz=45)
    hood=root.joint('cowl',0,39,-2)
    hood.box('black',0,43.36,-1,13.01,13.58,12,rx=14)
    hood.box('veil',0,50,1,12.81,7.26,12.32,rz=6)
    hood.box('reed',0,53.2,4.5,10.67,5.4,9.74,rx=-31)
    hood.box('veil',1.14,51.42,11.75,8.1,6.56,9.26,rx=29)
    hood.box('reed',2,47.1,16.33,5.54,8.3,5.42,rx=24)
    hood.box('veil',1.7,41.43,17.35,3.72,6.55,3.36)
    hood.box('black',0,44.37,-6.4,9.77,10.67,5)
    mask=hood.joint('skull',0,44,-6)
    mask.box('ivory',0,45.53,-9,8.43,7.68,5.51,rx=8)
    mask.box('hand',0,42.6,-11,6.9,4.1,5.13,rx=12)
    for s,n in SIDES:
        hood.beam('reed',(0,52.8,-6.87),(s*7.21,47.55,-8.56),3.11,5)
        hood.beam('veil',(s*6.35,48.87,-7.37),(s*8.87,37,-4),4.2,6.47)
        hood.beam('black',(s*4.79,48,-9),(s*5.22,40.6,-6),1.74,2.35)
        mask.box('black',s*2.55,45.45,-11.87,3.69,4.22,1.72,rz=19*s)
        mask.box('soul',s*2.48,45.26,-12.81,1.04,1.51,.74,rz=s*13)
        mask.box('ivory',s*2.81,47.68,-11.48,4.16,1.31,2.39,rz=21*s)
    mask.beam('ivory',(0,44.3,-12),(0,41.7,-15.53),4.11)
    mask.beam('ivory',(0,41.7,-15.53),(0,37,-18),2.82)
    mask.beam('ivory',(0,37,-18),(0,33.7,-18.42),1.45)
    mask.box('hand',0,41.24,-16.96,.86,2.16,.89,rx=12)
    # One hand bears the crook. The other is open toward the three strays.
    for s,n in SIDES:
        sleeve=root.joint('sleeve_'+n,s*7,36,-2)
        elbow=(s*12.6,28,-3)
        cuff=(s*17,34.86,-8)
        sleeve.beam('black',(s*7.23,36,-2),elbow,7.1,9)
        sleeve.beam('veil',elbow,cuff,6.23,8.23)
        sleeve.box('black',s*15,27,-6.8,7,14.21,9.22,rz=-s*12)
        sleeve.box('reed',s*14.55,29,-10,2,15.3,3.21,rz=-s*22)
        sleeve.box('hem',s*17,32,-9,1.43,7.31,4.58,rz=-s*19)
        for j in range(4):
            sleeve.box(('veil','black','reed','veil')[j],s*(12.3+j*1.62),
                       22.4-(j%2)*4,-9.7+j*.42,2.1,15.3+j%3*4,1.9,rz=8-4*j)
        sleeve.beam('ivory',cuff,(s*20.63,37.6,-9.5),2.12)
        sleeve.beam('hand',offset(cuff,y=-1.51),(s*20.63,36.1,-9.5),1.4)
    hand=r.joints['sleeve_left']
    hand.box('hand',-21.38,37.3,-10.38,4.9,1.7,4.5,rz=-18)
    for j in range(4):
        x=-24.4-(3-j)*.59
        a=(-21.77,37.82,-12.1+1.25*j)
        b=(x,39.47-j*.27,-12.6+j*1.74)
        hand.beam('ivory',a,b,.91)
        hand.beam('ivory',b,offset(b,x=-.78,y=1.76),.71)
    for j,(x,y,z) in enumerate([(-24,47,-8),(-32,43,-3),(-16,52,-4)]):
        ember=root.joint('wisp'+str(j),x,y,z)
        ember.box('ice',x,y,z,3.46,3.77,3.32,rz=45)
        ember.box('soul',x,y-.15,z-1.12,2.04,2.3,2.44,rz=45)
        ember.path('ice',[(x,y,z),(x-1,y+3,z),(x+.72,y+5,z),(x+.22,y+7.33,z)],1.23)
    crook=r.joints['sleeve_right'].joint('staff',21,37.5,-10)
    crook.box('bronze',21,28.75,-10,1.96,49.24,2)
    crook.box('black',21,21,-10,2.46,19.2,2.43)
    crook.box('veil',21,7.33,-10,3.35,9.31,2.15)
    crook.box('bronze',21,6.51,-10,2.12,12,2.64)
    for y in [11.12,21,30,43,48,52]:
        crook.box('gold',21,y,-10,2.98,1.22,2.92)
    for y in [36.11,37.37,38.66]:
        crook.box('ivory',21,y,-11.54,3.64,.94,1.52,rz=6)
    crook.path('bronze',[(21,51,-10),(23,56,-10),(27,59,-10),(33,59,-10),(36,55,-10),
                         (36,51,-10),(33,48,-10),(29,48,-10),(27,51,-10),(29,53,-10)],2.14)
    crook.box('gold',29,53,-10,2.6,2.6,2.6,rz=45)
    beacon=crook.joint('beacon',31,48,-10)
    for j in range(3):
        beacon.box('bronze',31,47-j*2,-10,2.81 if j!=1 else .9,3.7,1.3 if j!=1 else 2.3)
    beacon.box('green',31,42,-10,5.93,2.7,5.93)
    beacon.box('bronze',31,39,-10,8.61,4.36,8.61)
    beacon.box('ice',31,30.6,-10,8.21,13.36,8.21)
    beacon.box('soul',31,30.2,-14.16,4.14,8.77,1.43,rz=-8)
    beacon.box('soul',31,27.11,-14.29,1.63,6.8,1.4,rz=13)
    for x in [26.6,35.4]:
        for z in [-14.4,-5.6]:beacon.box('bronze',x,30.6,z,1.48,17.6,1.48)
    for y in [23.16,37.47]:
        beacon.box('black',31,y,-10,12.14,2.1,12.14)
        beacon.box('gold',31,y+.63,-10,12.37,.85,12.37)
        beacon.box('green',31,y,-16.32,3.56,3.55,1.33,rz=45)
    beacon.box('bronze',31,21.55,-10,8.82,2.98,8.82)
    beacon.box('gold',31,19,-10,4.45,4.4,4.45,rz=45)
    for i in range(9):
        y=31-i*2.83
        x=-7.1 if i<5 else -6.4+(i-5)*3.5
        a=(x,y,4.5)
        b=(x-11.88,y-7,7+i*.21)
        c=(x-20.79,y-3.44+i*.34,11+i*.28)
        d=(x-27-i*.26,max(1.55,y-11.4),13)
        strip=root.joint('ribbon'+str(i),*a)
        mat=['veil','reed','black','veil'][i%4]
        strip.beam(mat,a,b,4.47,4.36)
        strip.beam(mat,b,c,3.46,3.91)
        tip=strip.joint('tail'+str(i),*c)
        tip.beam(mat,c,d,2.43,3.14)
        tip.beam(mat,d,offset(d,x=-4.6,y=1.74,z=4.58),1.21,2)
    for key,length,walk in [('idle',4.6,False),('walk',2.13,True)]:
        clip=r.clip(key,length,True)
        clip.sway(root,(.69,1.1,0),.05,(0,1.43,0),move=True)
        clip.sway(hood,(4,10,4),.43)
        clip.sway(mask,(2,6,4),.06)
        clip.sway(crook,(5,1,3),.32)
        clip.sway(beacon,(14 if walk else 7,7,8),.51)
        for s,n in SIDES:clip.sway('sleeve_'+n,(6 if s<0 else 2,5,4),.5+s*.19)
        for j in range(3):clip.sway('wisp'+str(j),(1.9,3.35,1.7),j*.29,move=True)
        for j in range(9):
            clip.sway('ribbon'+str(j),(12,-23 if walk else -9,6),j*.061)
            clip.sway('tail'+str(j),(8,13,11),j*.061-.26)
    # The staff leads. The chain catches just after contact and the tatters
    # progressively take up the motion. The free hand beckons or expels souls.
    for name,t,swing,sweep,reach,beckon,bow,hail in [
        ('m1',2.2,18,8,-3,41,19,5),('m2',1.41,-7,6,8,16,-8,9),
        ('m3',1.86,4,9,7,-14,-32,2),('m4',1.64,72,41,14,-37,11,6),
        ('m5',1.53,39,-19,51,21,23,2),('m6',1.89,24,14,-9,65,-21,34),
        ('m7',1.92,17,-4,8,-51,-18,21),('m8',1.41,63,11,16,13,31,0),
        ('m9',1.24,-9,5,-4,4,-28,3),('m10',2.34,0,-16,-9,57,-36,-23),
        ('m11',1.94,16,17,22,41,38,34),('m12',1.58,-57,29,36,-20,19,7),
        ('m13',1.68,-66,-62,-38,11,6,15),('m14',1.81,19,-18,3,-21,-21,8),
        ('m15',1.66,56,7,37,-18,-12,-14),('m16',2.26,25,-31,6,71,21,24),
        ('open',1.8,-33,16,34,-26,-26,6),('cast',1.64,32,19,12,45,-8,22),
        ('die',2.33,-76,16,8,-12,-48,-33)]:
        c=r.clip(name,t)
        c.attack(root,(0,-sweep,3),(-7,sweep,-4),(-3,4,0))
        c.attack(root,(0,3,1),(0,1.5,-3),(0,2,0),move=True)
        c.attack(hood,(13,7,2),(bow,-sweep,-11),(-5,1,0))
        c.attack('sleeve_right',(9,-31,21),(1,reach,-9),(0,-7,2))
        c.attack('sleeve_left',(-16,17,14),(beckon,-36,-13),(9,6,4))
        c.attack(crook,(11,21,-swing*.75),(-19,-17,swing),(7,9,12))
        c.attack(beacon,(-9,6,swing*.32),(36,-8,-swing*.75),(-6,5,swing*.24),at=.64)
        for j in range(3):
            c.attack('wisp'+str(j),(0,-4,3),((j-1)*10,hail*(1-j*.27),-13+j*8),
                     (3,-7,2),at=.58+j*.04,move=True)
        for i in range(9):
            c.attack('ribbon'+str(i),(-4,sweep*.35,9),(-12,-sweep,-14),at=.57+i*.009)
            c.attack('tail'+str(i),(6,7,-4),(-18,28,-11),at=.63+i*.009)
    return r
