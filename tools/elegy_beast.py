"""Mortuary procession. A long-beaked ivory mask and a dangling beacon
cut the silhouette of the bearer, followed by nine torn mourning pennants."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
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
    # The front seam is almost vertical. Most of the weight and the
    # tattered train trail behind the bearer and to its left.
    bands(root,'black',R(.14,21.47,14.11,4.41,-1.11,1.03),
          R(4.1,15.71,12.78,3.63,0,.76),R(18.84,10.51,9.49,2.93,0,.41),
          R(30.31,7.01,7.11,1.83,0,-.22),R(38.79,11.87,8.64,2.28,0,-.31))
    cut(root,'black',R(2.01,6.73,1.31,.21,0,-6.77),R(36.76,3.48,.81,.21,0,-4.67),north='embroidered')
    for s,n in SIDES:
        taper(root,'veil',(s*2.01,37.11,-4.78,1.39,1.72),(s*3.07,24.73,-4.91,2.19,2.46),
              (s*5.12,8.16,-6.07,3.51,3.86),(s*8.71,.41,-6.77,5.04,5.11))
        taper(root,'reed',(s*3.81,36.68,-3.41,2.01,1.21),(s*5.69,11.83,-3.73,1.67,2.23),
              (s*7.71,3.07,-4.79,2.03,2.17),(s*11.71,.29,-4.82,1.41,1.57))
        strip(root,'hem',(s*1.34,33.43,-5.46),(s*2.91,8.71,-7.43),.31,.38,end=(.24,.31))
        for j in range(3):
            x=s*(6.96+j*2.11)
            z=-1.41+j*3.17
            taper(root,('black','veil','black')[j],(s*3.01,28.11,z*.21,3.11,3.56),
                  (x*.71,8.73,z,3.71,4.08),(x,2.21,z-.86,3.26,3.47),
                  (x*1.37,.81,z-1.39,1.11,1.14))
            taper(root,('black','veil','reed')[j],(s*1.51,37.31+j*1.56,-2.63,2.73,5.17),
                  (s*6.77,33.97+j*1.73,-2.14,2.73,6.11),
                  (s*9.21,30.11+j*2.26,-2.01,.37,.67))
    for j in range(4):
        x=-5.71-j*.91
        taper(root,'veil' if j%2 else 'black',(x,11.74-j,2.61+j,2.31,3.41),
              (x-4.11,3.73-j*.47,2.43+j,2.39,3.67),(x-11.47,.81,1.94+j*1.37,1.54,2.51),
              (x-18.49-j*1.44,.31,3.39+j*1.47,.17,.41))
    bevel(root,'bronze',0,36.5,-5.49,2.44,2.54,1.06,.26,rz=45)
    bevel(root,'gold',0,36.49,-6.11,1.13,1.14,.56,.23,rz=45)
    taper(root,'hem',(0,36.31,-6,.43),(0,33.07,-6.21,.39),(0,31.61,-6.09,.13))
    hood=root.joint('cowl',0,39,-2)
    bands(hood,('black','veil','reed'),R(37.81,8.29,7.61,2.01,0,-1.63),
          R(43.61,11.26,11.67,2.84,0,-1.96),R(48.33,9.37,9.91,2.41,0,-1.19),
          R(51.71,5.29,6.36,1.81,0,1.78))
    taper(hood,('reed','veil','reed','veil'),(0,48.11,-1.41,8.16,7.23),(1.71,51.76,3.61,6.43,5.37),
          (4.81,50.14,7.69,4.37,4.31),(6.43,47.91,9.17,2.61,3.36),(7.49,43.14,10.36,.46,.69))
    keel(hood,'black',(-4.07,0,43.23,10.23,9.81,.27),(-8.97,0,43.19,8.07,8.26,.28))
    mask=hood.joint('skull',0,44,-6)
    keel(mask,'ivory',(-7.13,0,44.37,6.61,6.19,.31),(-10.17,0,44.56,5.97,5.66,.29),
         (-12.26,0,44.19,4.37,3.71,.28))
    for s,n in SIDES:
        taper(hood,'reed',(0,51.43,-3.91,3.61,4.41),(s*3.47,49.24,-6.41,2.63,4.31),
              (s*6.64,44.89,-8.11,1.67,3.18))
        taper(hood,'veil',(s*4.81,48.01,-4.07,2.76,6.13),(s*6.01,43.06,-6.67,3.16,5.71),
              (s*7.67,39.13,-6.16,3.37,4.23),(s*8.71,37.67,-5.33,.43,1.14))
        strip(hood,'black',(s*4.29,47.73,-8.61),(s*4.77,39.49,-7.17),1.41,2.34,end=(2.23,1.49))
        bevel(mask,'black',s*1.76,44.77,-11.67,2.16,1.57,2.19,.29,rx=-90,rz=17*s)
        bevel(mask,'soul',s*1.74,44.69,-12.53,.48,.61,.39,.21)
        taper(mask,'ivory',(s*.43,45.63,-12.11,.96),(s*1.86,46.39,-11.83,1.03),
              (s*3.21,46.67,-10.41,.43))
    taper(mask,'ivory',(0,44.33,-11.81,2.09,2.67),(0,42.76,-14.36,1.87,2.41),
          (0,39.31,-16.63,1.27,1.46),(0,36.46,-17.41,.19,.31))
    strip(mask,'hand',(0,43.83,-12.71),(0,39.61,-17.39),.37,.48,end=(.17,.21))
    # One hand bears the crook. The other is open toward the three strays.
    for s,n in SIDES:
        sleeve=root.joint('sleeve_'+n,s*7,36,-2)
        elbow=(s*12.6,28,-3)
        cuff=(s*17,34.86,-8)
        strip(sleeve,'black',(s*7.23,36,-2),elbow,4.43,4.91,end=(3.61,4.21))
        strip(sleeve,'veil',elbow,cuff,4.79,5.41,end=(3.71,4.13))
        cut(sleeve,'black',R(21.31,5.13,4.83,1.16,s*15.73,-7.69),
            R(33.91,6.31,5.61,1.19,s*14.43,-5.73,s*.73))
        strip(sleeve,'hem',(s*17.13,35.41,-9.13),(s*17.23,24.19,-9.71),.61,1.13,end=(.31,.47))
        for j in range(4):
            x=s*(12.63+j*1.53)
            y=(17.61,13.67,21.11,16.79)[j]
            taper(sleeve,('veil','black','reed','veil')[j],
                  (x,31.31+j,-9.14+j*.27,1.43,1.87),
                  (x,24.43-j*.61,-9.89+j*.41,1.81,2.01),
                  (x+s*.71,y,-8.37,1.16,1.31),(x+s*.97,y-1.73,-7.41,.22,.33))
        for j in (0,1):
            strip(sleeve,'ivory',offset(cuff,y=-j*.73),(s*20.63,37.6-j*.76,-9.5),
                  .79,.91,end=(.54,.69))
    hand=r.joints['sleeve_left']
    bevel(hand,'ivory',-21.38,37.3,-10.38,3.71,1.01,3.03,.23,rz=-18)
    for j in range(4):
        x=-24.4-(3-j)*.59
        a=(-21.77,37.82,-11.79+1.05*j)
        b=(x,38.64-j*.27,-12.6+j*1.74)
        taper(hand,'ivory',(*a,.67),(*b,.56),(*offset(b,x=-1.01,y=.79),.46),
              (*offset(b,x=-1.57,y=1.71),.23))
    taper(hand,'ivory',(-21.39,37.46,-9.16,.73),(-22.57,39.56,-9.43,.67),(-23.66,40.31,-9.71,.32))
    for j,(x,y,z) in enumerate([(-24,47,-8),(-32,43,-3),(-16,52,-4)]):
        ember=root.joint('wisp'+str(j),x,y,z)
        bands(ember,'ice',R(y-1.76,1.01,1.06,.27,x,z),
              R(y,2.74,2.81,.81,x,z),R(y+2.01,1.03,1.11,.29,x-.57,z))
        taper(ember,'soul',(x,y-.97,z-1.11,.67),(x+.19,y+.17,z-1.06,1.29),
              (x-.41,y+1.57,z-.81,.39))
        taper(ember,'ice',(x,y,z,1.51),(x-.91,y+2.11,z,.91),(x+.61,y+4.37,z,.64),
              (x+.27,y+6.84,z,.17))
    crook=r.joints['sleeve_right'].joint('staff',21,37.5,-10)
    bevel(crook,'bronze',21,28.75,-10,1.36,49.24,1.37,.28)
    bevel(crook,'black',21,21,-10,1.63,19.2,1.61,.27)
    cut(crook,'veil',R(.01,.29,.43,.11,21,-10),R(7.73,5.01,1.64,.41,21,-10))
    strip(crook,'bronze',(21,.23,-10.29),(21,12.11,-10.23),.29,.36,end=(1.39,1.51))
    for y in [8.03,11.12,21,43.79,47.61]:
        bevel(crook,'gold',21,y,-10,2.11,.81,2.17,.23)
    for j in range(4):
        y=36.12+j*.84
        taper(crook,'ivory',(19.87,y,-9.39,.67),(20.33,y,-10.98,.71),
              (21.67,y+.09,-11.21,.67),(21.86,y+.21,-10.01,.47))
    taper(crook,'bronze',(21,48,-10,1.59),(20.31,53.01,-10,1.96),(23.81,57.49,-10,1.93),
          (29.36,58.76,-10,1.89),(33.93,56.73,-10,1.97),(35.11,52.71,-10,1.72),
          (33.61,49.31,-10,1.61),(29.13,48.73,-10,1.56),(26.61,50.77,-10,1.16),
          (27.49,53.13,-10,.71),(28.91,52.43,-10,.31))
    beacon=crook.joint('beacon',31,48,-10)
    for j in range(3):
        if j%2==0:beacon.hoop('bronze',31,47.77-j*1.97,-10,1.14,.54,.68,8)
        else:bevel(beacon,'bronze',31,45.79,-10,.63,3.74,1.67,.21)
    bands(beacon,('black','bronze','green'),R(37.16,11.56,11.56,2.81,31,-10),
          R(38.91,8.81,8.81,2.41,31,-10),R(41.67,4.97,4.97,1.31,31,-10),
          R(42.91,5.81,5.81,1.56,31,-10))
    bands(beacon,'ice',R(23.14,3.54,3.47,1.01,31,-10),R(26.71,6.91,6.94,1.87,31,-10),
          R(31.11,4.61,4.57,1.31,30.39,-10),R(35.14,1.47,1.51,.33,31.47,-10))
    taper(beacon,'soul',(31.37,24.63,-12.21,2.01),(31.46,26.81,-12.91,2.91),
          (30.71,30.43,-12.34,1.24),(31.63,32.41,-11.73,.31))
    for x in [26.96,35.04]:
        for z in [-14.04,-5.96]:
            bevel(beacon,'bronze',x,30.6,z,.93,17.6,.96,.21)
            bevel(beacon,'green',x,39.27,z,1.31,2.16,1.39,.27)
    for y in (23.16,37.47):
        bevel(beacon,'black',31,y,-10,12.14,1.63,12.14,.17)
        bevel(beacon,'gold',31,y+.61,-10,12.37,.47,12.37,.17)
        bevel(beacon,'green',31,y,-16.32,1.43,1.47,1.24,.23,rz=45)
    bands(beacon,('bronze','black'),R(17.37,.63,.69,.19,31,-10),
          R(21.31,5.31,5.31,1.51,31,-10),R(22.76,10.63,10.63,2.91,31,-10))
    for i in range(9):
        y=31-i*2.83
        x=-7.1 if i<5 else -6.4+(i-5)*3.5
        a=(x,y,4.5)
        # Longer folds pool at the base. The shorter ones lift in the
        # breeze, with independent bends before and after their hinge.
        drop=(1.67,4.39,2.73,6.47,3.71,5.19,7.37,6.61,7.41)[i]
        b=(x-10.1,max(1.14,y-drop),7+i*.21)
        c=(x-17.41-(i%3)*1.42,max(1.38,y-drop+(-2.6,1.63,.41)[i%3]),10+i*.29)
        d=(x-23.7-i%3*2.73,max(1.73,y-7.11-(i%3)*3.21),12)
        robe=root.joint('ribbon'+str(i),*a)
        mat=('veil','reed','black','veil')[i%4]
        taper(robe,mat,(*a,3.36,3.41),(*b,2.64,2.79),(*c,1.69,1.84))
        tip=robe.joint('tail'+str(i),*c)
        h=(c[0]-3.21,c[1]-.94+(i%2)*2.13,c[2]+1.21)
        end=(d[0]-4.1,max(1.11,d[1]-3.16+(i%3)*1.31),d[2]+1.94)
        taper(tip,mat,(*c,1.81,1.97),(*h,1.31,1.49),(*d,.89,1.16),(*end,.19,.32))
        if i in (0,2,4):
            strip(tip,'black',c,offset(c,x=-3.41,y=-3.21,z=1.31),1.53,1.36,end=(.29,.41))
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
