"""Mortuary procession. A long-beaked ivory mask and a dangling beacon
cut the silhouette of the bearer, followed by nine torn mourning pennants."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, offset
from lantern_steps import procession


def lantern_bearer():
    r=Rig('overhaul/lantern_bearer',{
        'black':'090b12 11151a 161f24 212732 364047',
        'veil':'131e24 202b2d 2b383a 374e4d 526966',
        'reed':'17272a 273e3c 35524f 536e6b 809794',
        'green':'122d37 244146 275958 4b7971 78aca2',
        'hem':'392729 66493d 845c39 ad7d51 d3ad73',
        'bronze':'21191e 452d28 704837 996742 d1965c',
        'gold':'5d3e2b 966137 cc995c e3bb79 fce6b3',
        'hand':'533635 77574c a3816c d5b793 f2d8b2',
        'ivory':'8f6e59 b39a7d e4caa9 f2e2c9 fff8eb',
        'ice':'14677f 11a9c3 51f2f1',
        'soul':'29cedc 77f5fa f7fffc'
    },{'ice':'glow','soul':'eyes'})
    def embroidery(x,y):
        p=abs(x-6)
        if p==5:return 'hand',1+(y+1)%3
        if p==0 and y%11<7:return 'hem',2
        if x in (2,10) and y%8==1:return 'reed',4
        return 'veil' if y%13<6 else 'black',1+(x//2+y//4)%2
    r.texture('embroidered',13,37,embroidery)
    root=r.root.joint('mantle',0,28,1)
    # The front seam is almost vertical. Most of the weight and the
    # tattered train trail behind the bearer and to its left.
    bands(root,'black',R(.14,21.47,14.11,4.41,-1.11,1.03),
          R(4.1,15.71,12.78,3.63,0,.76),R(18.84,10.51,9.49,2.93,0,.41),
          R(31.83,7.83,7.11,1.83,0,-.22),R(42.67,10.74,8.64,2.28,0,-.31))
    bands(root,'black',R(13.16,4.11,1.26,.21,.26,-6.53),R(19.11,4.91,1.46,.29,0,-6.11),
          R(41.61,3.77,.86,.19,0,-4.93),north='embroidered')
    # Copper and ivory stitches confined to a narrow stole above the train.
    for y in (17.57,23.47):
        z=-7.42+(y-17.81)*.052
        bevel(root,'hand',0,y,z,.44,5.11,.41,.21)
        bevel(root,'ivory',0,y+.47,z-.11,2.19,.36,.31,.18)
        for s in (-1,1):
            bevel(root,'hand',s*1.21,y+.48,z-.3,.47,.53,.34,.23,rz=45)
    for s,n in SIDES:
        taper(root,'veil',(s*2.01,41.11,-4.78,1.39,1.72),(s*3.07,24.73,-4.91,2.19,2.46),
              (s*5.12,8.16,-6.07,3.51,3.86),(s*8.71,.41,-6.77,5.04,5.11))
        taper(root,'reed',(s*3.81,40.68,-3.41,2.01,1.21),(s*5.69,11.83,-3.73,1.67,2.23),
              (s*7.71,3.07,-4.79,2.03,2.17),(s*11.71,.29,-4.82,1.41,1.57))
        strip(root,'hem',(s*1.34,39.43,-5.46),(s*2.91,14.11,-7.43),.31,.38,end=(.24,.31))
        for j in range(3):
            x=s*(6.96+j*2.11)
            z=-1.41+j*3.17
            taper(root,('black','veil','black')[j],(s*3.01,28.11,z*.21,3.11,3.56),
                  (x*.71,8.73,z,3.71,4.08),(x,2.21,z-.86,3.26,3.47),
                  (x*1.37,.81,z-1.39,1.11,1.14))
            taper(root,('black','veil','reed')[j],(s*1.51,40.11+j*1.56,-2.63,2.73,5.17),
                  (s*5.77,36.67+j*1.73,-2.14,2.51,6.11),
                  (s*8.11,32.61+j*2.26,-2.01,.37,.67))
    for j in range(4):
        x=-5.71-j*.91
        taper(root,'veil' if j%2 else 'black',(x,11.74-j,2.61+j,2.31,3.41),
              (x-4.11,3.73-j*.47,2.43+j,2.39,3.67),(x-11.47,.81,1.94+j*1.37,1.54,2.51),
              (x-18.49-j*1.44,.31,3.39+j*1.47,.17,.41))
    bevel(root,'bronze',0,40.9,-5.49,2.44,2.54,1.06,.26,rz=45)
    bevel(root,'gold',0,40.89,-6.11,1.13,1.14,.56,.23,rz=45)
    taper(root,'gold',(0,40.31,-6,.47),(0,36.77,-6.21,.48),(0,33.61,-6.09,.17))
    for s in (-1,1):
        strip(root,'hand',(s*.29,40.71,-5.96),(s*1.17,37.96,-6.49),.29,.36,end=(.21,.29))
        strip(root,'veil',(s*.53,41.26,-4.43),(s*6.93,38.49,-4.11),1.57,1.3,end=(.31,.63))
    # Front panels cross in folds rather than leaving a straight tunnel.
    for j in range(3):
        x=-1.43-j*1.94
        mat=('black','veil','reed')[j]
        taper(root,mat,(x,26.34-j*2,-3.41,2.41,3.14),(x*1.63,12.71-j,-5.87,2.87,2.81),
              (x-5.66,6.27-j,-6.37,3.77,3.17),(x-10.1,1.59,-5.11,1.77,1.61),
              (x-16,.89,-4.31,.23,.27))
        taper(root,mat,(2.53-j*2.21,17,-3.81,3.18,2.13),(4.31-j*2.11,4.13,-7.33,2.31,2.77),
              (6.83-j*2.64,.74,-8.23,.33,.57))
    for j in range(4):
        x=4.73-j*2.83
        y=13.72-j%2*2.67
        cut(root,'veil' if j%2 else 'black',
            R(.29,3.43,3.63,.63,x*1.29,-7.13+j*.64),R(y,2.69,2.34,.53,x,-4.19))
        strip(root,'reed',(x,7,-6.87),(x*1.26,.61,-8.59),.74,.67,end=(1.31,.86))
    for j in range(3):
        x=1.71+j*1.43
        taper(root,'black' if j%2 else 'veil',(x,36.43,-3.87,1.21,1.71),
              (x+2.37,30.33-j%2*2.41,-5,1.61,1.51),
              (x+1.81,23.14-j*2.81,-5.41,.91,.83),(x+3.64,20.14-j*3.41,-5.84,.19,.21))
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
        bevel(mask,'veil',s*1.74,44.69,-12.58,.41,.43,.26,.19)
        taper(mask,'ivory',(s*.43,45.63,-12.11,.96),(s*1.86,46.39,-11.83,1.03),
              (s*3.21,46.67,-10.41,.43))
    taper(mask,'ivory',(0,44.33,-11.81,2.09,2.67),(0,42.76,-14.36,1.87,2.41),
          (0,39.31,-16.63,1.27,1.46),(0,36.46,-17.41,.19,.31))
    strip(mask,'hand',(0,43.83,-12.71),(0,39.61,-17.39),.37,.48,end=(.17,.21))
    for s in (-1,1):
        bevel(mask,'black',s*.57,43.89,-13.69,.37,.94,.36,.24,rz=s*13)
        bevel(mask,'hand',s*1.67,46.91,-11.11,.41,.53,.37,.23,rz=12*s)
        strip(hood,'reed',(s*2.94,49.97,-7.27),(s*5.67,43.64,-9.41),
              .74,.74,end=(.48,.77))
    taper(hood,'veil',(1.61,50.16,1.68,5.33,6.04),(6.41,50.21,4.11,3.97,4.93),
          (7.47,47.61,4.77,3.13,3.73),(8.19,43.61,5.49,.31,.51))
    for y in (47.14,49.07):
        strip(hood,'hem',(2.74,y,-8.47),(3.41,y-.89,-8.93),.27,.33,end=(.19,.23))
    hood.translate(-.43,3.99,.96)
    # One hand bears the crook. The other is open toward the three strays.
    for s,n in SIDES:
        sleeve=root.joint('sleeve_'+n,s*4.63,39.91,-1.16)
        elbow=(s*8.94,33.16,-3.71)
        fore=sleeve.joint('fore_'+n,*elbow)
        grip=(13.3,37.5,-10) if s==1 else (-17.03,41.1,-8.94)
        fore.joint('palm_'+n,*(grip if s==1 else (-21.38,37.3,-10.38)))
        cuff=(10.61,36.76,-8.61) if s==1 else (-13.04,38.41,-7.01)
        strip(sleeve,'black',sleeve.point,elbow,3.56,4.63,end=(3.41,3.23))
        strip(sleeve,'veil',offset(sleeve.point,z=-1.61),offset(elbow,z=-1.21),
              2.11,1.53,end=(1.43,1.71))
        strip(fore,'veil',elbow,cuff,4.31,4.68,end=(3.53,4.11))
        for j in (0,1):
            strip(fore,'ivory',offset(cuff,y=-j*.71),offset(grip,y=-j*.76),
                  .74,.79,end=(.52,.67))
        # Sleeve weight falls from the wrist as the arm tilts.
        cloth=fore.joint('cuff_'+n,*cuff)
        x,y,z=cuff
        cut(cloth,'black',R(y-11.63,4.21,3.83,.84,x-.36*s,z+.21),
            R(y-.26,5.12,5.04,1.19,x-.81*s,z,s*.47))
        for j in range(5):
            xx=x+s*(j*1.17-3.4)
            low=y-(14.67,18.73,16.14,12.71,15.73)[j]
            taper(cloth,('veil','black','reed','black','veil')[j],
                  (xx-s*.29,y-2.19+j*.61,z-1.41+j*.13,1.58,2.37),
                  (xx,y-7.84-j*.37,z-1.23+j*.31,1.73,2.04),
                  (xx+s*.71,low,z+.39,1.17,1.32),
                  (xx+s*.51,low-2.31,z+.71,.21,.31))
        strip(cloth,'hem',(x+s*1.49,y+.37,z-1.11),(x+s*1.74,y-8.23,z-1.67),
              .46,.47,end=(.27,.36))
        taper(cloth,'black',(x+1.81*s,y,-.19+z,1.67,2.01),(x+2.14*s,y-6.71,z,1.31,1.74),
              (x+3.77*s,y-11.41,z-.61,.92,1.13),(x+3.46*s,y-19.73,z-1.49,.21,.33))
        for j in range(3):
            xx=x+s*(1.11+j*.61)
            strip(cloth,'hand',(xx,y-6.21-j,z-.71),(xx-.14,y-9.11-j*1.34,z-1.61),
                  .33,.41,end=(.21,.23))
    hand=r.joints['palm_left']
    bevel(hand,'ivory',-21.38,37.3,-10.38,3.71,1.01,3.03,.23,rz=-18)
    for j in range(4):
        x=-24.4-(3-j)*.59
        a=(-21.77,37.82,-11.79+1.05*j)
        b=(x,38.64-j*.27,-12.6+j*1.74)
        taper(hand,'ivory',(*a,.67),(*b,.56),(*offset(b,x=-1.01,y=.79),.46),
              (*offset(b,x=-1.57,y=1.71),.23))
    taper(hand,'ivory',(-21.39,37.46,-9.16,.73),(-22.57,39.56,-9.43,.67),(-23.66,40.31,-9.71,.32))
    hand.translate(4.35,3.8,1.44)
    for j,(x,y,z) in enumerate([(-18.71,51.31,-8),(-24.71,46.37,-5),(-12.41,48.7,-4.71)]):
        ember=root.joint('wisp'+str(j),x,y,z)
        bands(ember,'ice',R(y-1.76,1.01,1.06,.27,x,z),
              R(y,2.74,2.81,.81,x,z),R(y+2.01,1.03,1.11,.29,x-.57,z))
        taper(ember,'soul',(x,y-.97,z-1.11,.67),(x+.19,y+.17,z-1.06,1.29),
              (x-.41,y+1.57,z-.81,.39))
        taper(ember,'ice',(x,y,z,1.51),(x-.91,y+2.11,z,.91),(x+.61,y+4.37,z,.64),
              (x+.27,y+6.84,z,.17))
    crook=r.joints['palm_right'].joint('staff',21,37.5,-10)
    bevel(crook,'bronze',21,28.75,-10,1.36,49.24,1.37,.28)
    bevel(crook,'black',21,21,-10,1.43,19.2,1.38,.27)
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
    for s in (-1,1):
        strip(crook,'hand',(21+2.41*s,7.44,-10.86),(21,.31,-10.21),.48,.34,end=(.18,.23))
        bevel(crook,'hem',21+1.43*s,7.74,-10.11,2.19,.61,2.11,.16)
    bevel(crook,'bronze',21,9.56,-10,2.31,1.77,2.44,.21)
    bevel(crook,'hand',21,37.31,-9.14,2.54,3.46,1.26,.21)
    taper(crook,'ivory',(21.91,36.71,-9.11,.61),(22.23,38.44,-9.71,.56),(21.34,39.11,-10.33,.43))
    crook.translate(-7.7,0,0)
    beacon=r.root.joint('beacon',31,30.37,-10)
    for j in range(3):
        if j%2==0:beacon.hoop('bronze',31,47.77-j*1.97,-10,1.14,.54,.68,8)
        else:bevel(beacon,'bronze',31,45.79,-10,.63,3.74,1.67,.21)
    bands(beacon,('black','bronze','green'),R(37.16,11.56,11.56,2.81,31,-10),
          R(38.91,8.81,8.81,2.41,31,-10),R(41.67,4.97,4.97,1.31,31,-10),
          R(42.91,5.81,5.81,1.56,31,-10))
    bands(beacon,'ice',R(23.14,3.54,3.47,1.01,31,-10),R(26.71,5.91,5.94,1.67,31,-10),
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
    for x in (25.74,36.26):
        for z in (-14.49,-5.51):
            bevel(beacon,'black',x,30.1,z,.77,16.69,.79,.19)
            for h in (23.77,36.53):
                bevel(beacon,'green',x,h,z,1.17,4.77,1.19,.25)
                bevel(beacon,'bronze',x,h,z,1.43,.97,1.46,.18)
    for x in (26.67,35.33):
        strip(beacon,'ice',(x,23.64,-14.53),(x,33.01,-14.53),.43,.61,end=(.27,.33))
        taper(beacon,'green',(x,38.79,-14.11,1.13),(x,40.67,-14.21,.91),(x,41.94,-14.27,.33))
    for j in range(3):
        x=28.91+j*2.01
        taper(beacon,'soul' if j==1 else 'ice',(x,26.11,-12.17,1.23),
              (x+.41,30+j*1.31,-12.07,1.01),(x-.21,32+j*1.74,-11.91,.36))
    bevel(beacon,'bronze',31,20.88,-10,4.17,1.67,4.18,.21)
    bevel(beacon,'gold',31,21.37,-10,4.37,.43,4.49,.27)
    for s in (-1,1):
        x=31+2.97*s
        bevel(beacon,'veil',x,30.24,-14.34,.47,13.61,.57,.16)
        bevel(beacon,'green',x,35.41,-14.31,.91,2.94,.96,.17)
        bevel(beacon,'hem',x,24.61,-14.37,.74,2.44,.81,.18)
        strip(beacon,'ice',(x,26.11,-14.73),(x,32.41,-14.77),.27,.31,end=(.21,.21))
    taper(beacon,'soul',(31,25.41,-13.33,.67),(31.41,28,-13.77,1.61),
          (30.37,30.41,-13.57,.87),(31.17,32.14,-13.31,.21))
    beacon.translate(-7.7,0,0)
    # Each plume has its own outer contour. The hanging folds trail
    # farther than the upper shreds. Four strips settle on the ground.
    trails=(
        ((-5,36),(-10,33),(-15,33.7),(-21,31),(-27,32),(-30,28)),
        ((-6,34.1),(-12,29.4),(-19,28.1),(-23,26),(-29,26.7),(-33,21)),
        ((-5,32.4),(-9.7,30),(-14.9,26),(-19,25),(-22,22),(-24,17)),
        ((-4.6,29.3),(-10,26),(-16,24),(-20,22),(-27,23.3),(-31,20)),
        ((-3.7,27.7),(-7.3,22),(-13.7,17),(-20,15.4),(-24,11),(-30.7,8)),
        ((-4,23),(-7.4,17.9),(-12,13.4),(-16.4,12),(-20,8.1),(-22,7)),
        ((-3.4,17.8),(-10,12.6),(-12.3,8.7),(-18.3,6.4),(-22,6),(-29,3.1)),
        ((-4,12.6),(-8.6,8),(-14.7,6.1),(-19.3,4.7),(-24,3.3),(-32.2,1.6)),
        ((-4,8.7),(-10.6,5.4),(-16.1,3.9),(-19.1,2.6),(-26.6,2.1),(-33.1,1.1)))
    for i,row in enumerate(trails):
        points=[(x,y,1.74+(i%3)*1.31+j*.81) for j,(x,y) in enumerate(row)]
        robe=root.joint('ribbon'+str(i),*points[0])
        tip=robe.joint('tail'+str(i),*points[3])
        mat=('veil','black','black','veil','black','black','reed','black','veil')[i]
        w=(.81,1.27,.91,1.16,1.39,.73,1.03,1.13,.97)[i]
        def fold(k,depth,thickness):
            x,y,z=points[k]
            return -x,y,z,depth*w,thickness,.19
        cross(robe,mat,-1,fold(0,4.41,3.91),fold(1,3.19,2.94),fold(2,2.38,2.44),fold(3,2.07,1.97))
        end=points[5]
        fork=offset(end,x=1.34,y=1.36 if i%2==0 else -.41,z=.51)
        cross(tip,mat,-1,fold(3,2.19,2.09),fold(4,1.47,1.71),
              (-fork[0],fork[1],fork[2],.89,.99,.19),fold(5,.14,.33))
        if i in (1,3,4,5):
            x,y,z=points[3]
            cross(tip,'black',-1,(-x,y-.47,z,1.47,1.41,.23),
                  (1.8-x,y-2.71,z-.46,1.11,.77,.29),(3.41-x,y-4.31,z,.27,.51,.26))
        if i in (1,4,6):
            trail=('reed','veil','veil')[i//3]
            x,y,z=points[2]
            a,b,d=points[3]
            cross(robe,trail,-1,fold(1,1.34,3.14),(-x-.11,y+.73,z-.47,1.71,2.11,.28),
                  (-a+.34,b+.57,d-.66,.51,.81,.23))
        if i==1 or i==4:
            x,y,z=points[4]
            taper(tip,'black',(x+3,y-1,z,1.43,.91),(x+.41,y-3.19,z+.43,1.03,1.14),
                  (x-.41,y-4.79,z+.53,.33,.19))
    procession(r)
    return r
