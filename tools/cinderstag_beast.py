"""A barrow deer with charcoal limbs, ivory death mask and a hovering
coal sun. Flexion at shoulder, carpus, hock and hoof is kept separate."""
from math import cos, sin, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, arc, offset


def ashen_stag():
    r=Rig('overhaul/ashen_stag',{
        'pitch':'100e1c 231a2a 362939 4b3541 775058',
        'ash':'2a2028 493236 674944 7e544e a27664',
        'smoke':'311d2a 472f3e 674861 805b71 a27a8c',
        'bark':'261628 44212b 6c3031 85342e b04a30',
        'ivory':'704a3f 8d615c c39283 d6b59c f6e3cb',
        'bone':'7b524d a27569 d2b5a9 f1d2b4 fff5e5',
        'iron':'3e262f 633e41 805f60 976c5f b98766',
        'blood':'4b030e 870715 b51816 db2719 f74621',
        'coal':'950612 d51917 ff4721',
        'fire':'b22312 fb430c ffa127',
        'eye':'db2a08 ff600e fffeb6',
        'sun':'b51318 f54312 ff9857',
    },{'coal':'glow','fire':'glow','sun':'glow','eye':'eyes'})

    def fracture(x,y):
        if (x==3+y//2 or x==12-y//2 or x==4+y%7 and y>5): return 'coal',3
        if x==5 and y in (6,8): return 'fire',4
        if (x+y//3)%5<1: return 'ash',1
    r.texture('split',16,13,fracture)
    back=r.joint('back',0,29,2)
    # The narrow space under the flank and the high croup are visible
    # from both directions. Each rib has real air behind its outer arc.
    keel(back,('ash','pitch','pitch','bark','ash'),
         (20.91,0,29.51,7.03,7.71,.24),(15.71,0,29.87,12.61,12.73,.29),
         (7.74,0,30.41,8.63,9.49,.26),(-2.71,0,30.27,8.96,10.66,.23),
         (-10.81,0,29.78,12.07,15.88,.27),(-16.47,0,28.39,8.61,13.63,.31))
    for k in range(7):
        z=-10.34+4.21*k
        y=37.62-.37*k
        strip(back,'pitch',(0,y-3.31,z-1.17),(0,y+1.17,z+2.46),5.01,4.52,end=(1.41,.69))
        strip(back,'coal',(0,y-.47,z-.68),(0,y+.89,z+2.46),1.11,1.31,end=(.51,.29))
    neck=back.joint('withers',0,32,-11)
    bands(neck,('ash','bark','pitch'),R(25.81,10.38,11.51,3.21,0,-13.77),
          R(33.23,11.01,11.86,3.34,0,-14.62),R(39.78,7.03,8.42,2.08,0,-17.67),
          R(46.81,6.18,7.69,1.97,0,-19.31))
    taper(neck,('coal','fire','coal'),(0,28.79,-19.07,2.06,1.02),
          (0,33.11,-20.27,1.46,.91),(0,36.04,-20.79,.86,.76),(0,42.21,-22.31,.19,.31))
    for i in range(5):
        z=-16.71+1.37*i
        y=44.26-i*2.47
        taper(neck,'ash',(0,y,z,4.83,4.01),(0,y-2.13,z+5.01,3.84,3.53),
              (0,y-3.21,z+8.43+i*.76,.37,.63))
    mask=neck.joint('mask',0,45.76,-20)
    # Hollow orbital plate, a long sloped bridge and two open nostrils.
    keel(mask,('ash','ivory','bone','ivory'),
         (-17.46,0,46.72,6.63,7.74,.31),(-22.23,0,46.33,9.71,8.64,.31),
         (-27.64,0,45.17,6.64,6.31,.27),(-31.61,0,42.87,4.16,4.37,.23),
         (-35.46,0,39.91,2.93,3.37,.31))
    taper(mask,'bone',(0,50.27,-20.87,2.71,1.39),(0,49.31,-25.93,2.19,1.17),
          (0,45.17,-31.47,1.21,.81),(0,41.46,-35.38,.46,.37))
    jaw=mask.joint('jaw',0,42,-25)
    keel(jaw,('pitch','ivory'),(-22.94,0,42.43,5.66,3.03,.29),
         (-29.18,0,40.47,4.23,2.21,.27),(-34.61,0,38.37,2.29,.98,.21))
    for s,n in SIDES:
        strip(mask,'pitch',(s*4.39,46.59,-23.41),(s*2.96,44.94,-29.41),
              3.11,2.89,end=(1.09,1.46))
        strip(mask,'eye',(s*3.31,45.27,-29.22),(s*5.03,46.23,-26.78),1.01,1.12,end=(.61,.67))
        taper(mask,'bone',(s*1.19,46.19,-30.06,.87,1.28),(s*4.61,47.23,-26.46,1.41,1.66),
              (s*5.33,48.56,-21.96,.31,.83))
        taper(mask,'ivory',(s*4.61,46.08,-22.11,1.03),(s*4.86,44.73,-25.17,1.14),
              (s*2.71,43.39,-29.73,.64))
        bevel(mask,'pitch',s*.77,39.81,-35.11,.89,1.59,1.31,.23,rx=-17,rz=-s*11)
        strip(mask,'ash',(s*3.81,47.81,-21),(s*11.61,50.61,-15.34),3.13,3.71,end=(.16,.33))
        strip(mask,'blood',(s*5.11,48.74,-21.43),(s*10.13,50.29,-16.93),1.38,2.21,end=(.16,.29))
        for i in range(3):
            strip(mask,'bone',(s*(2.14-i*.21),41.91-i*.62,-29.38-i*1.37),
                  (s*(2.03-i*.19),40.53-i*.66,-29.17-i*1.41),.81,.99,end=(.31,.47))
        # Charred trees sprouting from either side of the split crown.
        antler=mask.joint('antler_'+n,s*3.4,49.89,-22)
        def fork(points,w):
            pts=[(s*x,y,z) for x,y,z in points]
            for k,(p,q) in enumerate(zip(pts,pts[1:])):
                size=w*(1-.54*k/len(points))
                end=.36 if k==len(pts)-2 else size*.86
                strip(antler,'bark' if k<len(pts)-2 else 'blood',p,q,size,size,end=(end,end),lap=.36)
                strip(antler,'coal',offset(p,z=-size*.46),offset(q,z=-end*.44),
                      size*.21,.47,end=(end*.21,.26))
                bevel(antler,'ash',*p,size*1.04,size*.91,size*1.06,.24,rz=-s*21)
            strip(antler,'fire',offset(pts[-1],y=-.31),offset(pts[-1],x=s*.33,y=w*.71),
                  w*.44,w*.46,end=(.11,.14))
        fork([(3,49,-22),(9,54,-20),(17,55.7,-18),(25,55,-14),(31,59,-10),(32,64,-9)],3.61)
        fork([(10,54.6,-20),(11,60,-18),(15,64,-16),(14,68,-14),(18,71,-11)],2.38)
        fork([(15,64,-16),(20,65,-14),(22,68,-11)],1.46)
        fork([(18,56,-18),(24,61,-18),(24,65,-18),(27.5,69,-17)],2.32)
        fork([(24,60,-18),(28,62,-15),(30,68,-15)],1.53)
        fork([(25,55,-15),(30,53,-14),(35,56,-12),(37,60,-10)],2.12)
        fork([(31,59,-10),(34,63,-10),(38,65,-9)],1.43)
        # A few finer aerial roots pierce the smoke above the crown.
        fork([(17,55.7,-18),(18.34,59.13,-20),(17.81,61.41,-20.11)],1.34)
        fork([(24,55.3,-14),(27.21,57.06,-16.46),(28.61,59.41,-17.01)],1.43)
        fork([(32,64,-9),(31.1,66.73,-8.49),(32.44,69.18,-8.91)],1.21)
        for j in range(5):
            z=-4.56+2.57*j
            taper(back,'ivory' if j%2 else 'bone',
                  (s*3.41,36.66-j*.29,z,1.29,1.29),(s*6.22,33.38,z-.6,1.48,1.51),
                  (s*6.79,29.76+j*.24,z-.27,1.51,1.31),(s*6.11,26.81+j*.44,z+.21,1.24,1.36),
                  (s*3.26,24.71+j*.61,z+1.23,.84,.83))
            strip(back,'coal',(s*4.79,28.27,z+.96),(s*4.51,31.17,z+.39),.48,.44,end=(.19,.27))
        # Ragged carbon plates and the hot seams underneath turn with
        # the neck. A comb trails backwards rather than a square collar.
        for i in range(6):
            x=s*(3.43+i*.46)
            y=44.33-i*2.61
            z=-20.93+i*1.06
            taper(neck,'ash' if i%2 else 'pitch',(x,y,z,2.23,3.04),
                  (x+s*.37,y-3.21,z+2.04,2.64,3.37),(x+s*.81,y-6.48,z+2.61,.36,.74))
            strip(neck,'fire' if i%2 else 'coal',(x+s*1.21,y-.86,z),
                  (x+s*1.27,y-3.86,z+2.46),.46,.71,end=(.21,.43))
        for i in range(4):
            x=s*(2.11+.56*i)
            y=40.67-i*3.17
            z=-21.78+i*.57
            taper(neck,'pitch' if i%2 else 'ash',(x,y,z,2.81,2.34),
                  (x+s*.41,y-4.31,z-.39,2.23,2.01),(x+s*.89,y-8.61,z+1.39,.47,.59))
            strip(neck,'coal',(x-s*.87,y-1.41,z-.91),(x-s*.37,y-4.47,z-1.54),.41,.62,end=(.11,.21))
        for i in range(3):
            y=43.73-i*2.53
            z=-15.81+i*2.14
            taper(neck,'smoke',(s*2.04,y,z,1.67,2.03),(s*4.31,y-.83,z+7.51,1.74,1.53),
                  (s*4.11,y-.66,z+12.11,1.29,1.33),(s*5.23,y+.73,z+14.61,.29,.41))
        for f,z in enumerate([-11.4,14.11]):
            # Each hoof follows a folded pastern. The rear hock hinges toward the tail.
            prefix=n+str(f)
            shoulder=r.joint('limb_'+prefix,s*6,31,z)
            knee=(s*6.1,16.1,z+(3.34 if f else 1.15))
            wrist=(s*6.1,6.2,z+(-.52 if f else -.27))
            bands(shoulder,('ash','pitch','ash'),
                  R(15.63,2.51,3.01,.71,knee[0],knee[2]),
                  R(21.44,3.39,4.67,1.06,s*6,z+(-2.31 if f else .21)),
                  R(28.46,5.24,8.63,1.51,s*5.51,z+(-1.31 if f else -.53)),
                  R(34.27,3.33,4.61,.93,s*5.24,z+.41),east='split',west='split')
            bevel(shoulder,'iron',*knee,3.03,3.16,3.41,.26,rx=-29 if f else 22)
            strip(shoulder,'coal',offset(knee,x=s*1.44,y=.23),offset(knee,x=s*1.54,y=1.67,z=-.73),
                  .44,.62,end=(.27,.29))
            shin=shoulder.joint('hock_'+prefix,*knee)
            strip(shin,'ash',knee,wrist,1.97,2.37,end=(1.31,1.49))
            strip(shin,'coal',offset(knee,x=s*.94),offset(wrist,x=s*.67),.29,.41,end=(.13,.23))
            hoof=shin.joint('hoof_'+prefix,*wrist)
            bevel(hoof,'iron',*wrist,2.27,2.36,2.78,.27)
            strip(hoof,'pitch',wrist,(s*6,3.04,z-.96),1.29,1.61,end=(2.07,2.34))
            for t in (-1,1):
                x=s*6+t*.69
                bands(hoof,('coal','pitch'),R(.01,1.41,4.13,.31,x,z-1.34),
                      R(.49,1.43,3.99,.31,x,z-1.27),R(3.11,1.17,2.61,.31,x,z-.4))

    eclipse=mask.joint('eclipse',0,62,-16)
    bevel(eclipse,'pitch',0,62,-16,9.53,2.41,9.53,.29,rx=-90)
    eclipse.hoop('sun',0,62,-17.2,4.91,.66,.84,16)
    eclipse.hoop('blood',0,62,-15.77,5.31,.77,1.01,17)
    for s in (-1,1):
        taper(eclipse,'smoke',(s*1.84,62.04+s*1.53,-18.11,.51),
              (s*6.17,62.31+s*1.61,-18.47,.91),(s*9.13,62.04+s*1.81,-18.24,.19))
    # A single growing tongue across the black of the eclipse. The
    # central disc remains plain enough to read when a tine passes it.
    taper(eclipse,'blood',(-12.36,60.83,-18.73,.18),(-8.14,61.76,-18.69,.83),
          (-3.66,61.51,-18.71,1.31),(1.16,61.89,-18.73,.24))
    tail=back.joint('tail',0,33,18)
    for k in range(5):
        x=-3.69+k*1.81
        taper(tail,('ash','pitch','smoke','smoke'),
              (x,33.71,17.33,3.31,3.54),(x+.61,31.22-k,23.71+k,3.64,3.41),
              (x+.71,26.37-k*.67,30.21+k,2.71,2.67),(x-.63,25.37-k*1.31,34.11+k,1.49,1.76),
              (x+.33,27.71-k*2.04,37.18+k,.29,.48))
        strip(tail,'coal',(x,35.71,19.27),(x+.59,32.63-k,25.32+k),.47,.71,end=(.19,.33))
    for k in range(3):
        x=(-1)**k*2.61
        taper(back,'smoke',(x,36,1.31+k*7.29,1.21,1.31),
              (x+.67,38.61+k*.67,8.43+k*7.29,2.09,1.61),(x-1.21,38.97+k*.67,12.91+k*7.29,1.31,1.84),
              (x-.21,41.06+k*.67,15.47+k*7.29,.19,.36))
    # Cinders hang within the skirts of smoke, never over the face.
    # Vary the streamers' length and direction so air separates them as
    # the animal turns sideways and when the tail whips across the flank.
    def wisp(j,root,turn,width,deltas):
        points=[(*root,width,width*.91)]
        for i,(dx,dy,dz) in enumerate(deltas,1):
            scale=(1-i/len(deltas))**.97+.06
            points.append((*offset(root,x=turn*dx,y=dy,z=dz),width*scale,width*scale*1.17))
        taper(j,'smoke',*points)
        x,y,z=points[2][:3]
        taper(j,'smoke',(x,y,z,width*.49),(x-turn*1.16,y+.61,z+2.44,width*.23),
              (x-turn*1.71,y+2.11,z+4.67,.19))
        x,y,z=points[-2][:3]
        taper(j,'fire',(x,y-.84,z+.67,.53),(x+.31*turn,y-.24,z+2.03,.11))
    wisp(tail,(2.14,34.61,17.07),1,3.56,
         [(3.46,.67,6.33),(3.71,2.36,10.44),(6.11,1.01,16.84),(8.36,2.73,21.16),
          (8.6,2.21,24.23),(9.27,3.14,27.01)])
    wisp(tail,(-2.87,34.23,17.33),-1,3.41,
         [(2.11,1.26,6.13),(4.61,.91,10.12),(6.73,3.67,14.23),(6.46,4.61,17.14),
          (5.71,3.96,21.61),(7.21,5.11,25.37)])
    wisp(tail,(1.07,32.86,18.11),1,4.01,
         [(2.41,-3.87,7.81),(5.64,-4.91,12.31),(5.03,-7.13,18.01),
          (6.21,-9.14,20.17),(7.65,-10.24,25.13),(8.67,-12.31,25.94)])
    wisp(tail,(-1.26,31.21,18.17),-1,3.57,
         [(2.11,-4.87,6.32),(3.31,-6.12,12.16),(4.67,-11.11,14.23),
          (7.74,-13.34,16.47),(8.71,-17.11,18.76),(9.66,-14.93,19.84)])
    wisp(back,(2.13,35.77,1.46),1,3.78,
         [(1.71,4.21,4.61),(3.66,4.71,9.13),(4.43,7.11,11.93),(5.71,7.43,14.01),
          (7.67,10.63,17.34),(9.13,11.41,19.83),(8.83,12.71,20.23),(11.67,13.71,22.61)])
    wisp(back,(-1.21,36.01,4.23),-1,2.27,
         [(3.36,1.13,3.71),(5.33,3.41,8.44),(8.31,3.81,14.21),
          (10.39,5.21,16.21),(12.61,7.23,17.76)])
    for s,n in SIDES:
        wisp(neck,(s*3.56,41.33,-16.11),s,2.54,
             [(4.76,.53,6.23),(5.47,-.37,9.64),(7.13,1.21,14.32),(9.13,1.59,15.51),
              (11.37,3.11,17.36)])
        taper(neck,'fire',(s*4.73,37.31,-16.84,.73),(s*5.67,34.17,-17.56,1.03),
              (s*6.84,33.17,-15.07,.67),(s*7.11,29.46,-14.38,.34))
        taper(tail,'fire',(s*3.48,34.43,17.76,.69),(s*4.66,33.07,22.16,.94),
              (s*5.34,31.61,26.88,.26))
    for key,duration,walk in [('idle',3.69,False),('walk',1.43,True)]:
        c=r.clip(key,duration,True)
        c.sway(back,(2.56 if walk else .94,1,1.22),.16)
        c.sway(back,(.2,1.06 if walk else .44,0),.16,cycles=2 if walk else 1,move=True)
        c.sway(neck,(-3,7,1.33))
        c.sway(mask,(3,6,-3.26),.085)
        c.sway(tail,(-9,16,3),.41)
        c.sway(eclipse,(0,.92,0),.32,move=True)
        for s,n in SIDES:
            c.sway('antler_'+n,(1.42,0,1.43),.11+s*.03)
            for j in range(2):
                if not walk: continue
                k=n+str(j)
                p=(.5 if s<0 else 0)+j*.38
                angles={}; lifts={}
                for step in range(17):
                    a=(step/16+p)*6.2831853
                    fold=max(0,sin(a))
                    angles[step/16]=(fold*(34 if j else -27),0,0)
                    lifts[step/16]=(0,fold*2.42,0)
                c.sway('limb_'+k,(23,0,1.6),p+.25)
                c.move('limb_'+k,lifts)
                c.rot('hock_'+k,angles)
                c.sway('hoof_'+k,(-17,0,1),p+.25)
    bed=r.clip('bed',1.9,True)
    bed.sway(back,(0,.54,0),base=(0,-16,0),move=True)
    bed.sway(neck,(1.83,0,0),base=(-28,23,0))
    bed.sway(mask,(1.29,2,0),.16,base=(-21,-16,6))
    for s,n in SIDES:
        for j in range(2):
            k=n+str(j)
            bed.sway('limb_'+k,(0,.27,0),base=(0,-16,0),move=True)
            bed.sway('limb_'+k,(1,0,0),base=(64 if j==0 else -63,0,3*s))
            bed.sway('hock_'+k,(1,0,0),base=(-128 if j==0 else 124,0,0))
    for j,(length,nod,turn,rear,kick,fore,halo) in enumerate([
        (2,32,-6,0,0,2,2),(1.6,7,9,0,0,6,2),(1.86,-12,14,0,0,8,-1),
        (1.42,-46,14,3,0,28,1),(1.3,-31,-26,-15,68,8,-2),(1.76,9,3,29,0,63,4),
        (1.54,-54,3,3,7,16,6),(1.32,13,31,18,0,49,4),(1.7,-16,9,0,0,6,1),
        (1.56,-51,16,4,0,23,-5),(1.41,-44,-18,4,9,29,6),(1.64,27,-33,13,0,25,4),
        (2.41,24,15,21,0,44,7),(1.86,-18,49,3,0,19,-3),(1.8,-29,11,4,0,15,-3),
        (1.67,-45,23,8,0,24,-4),(1.4,-26,-39,-4,7,21,3),(1.56,-18,38,-6,18,11,-6),
        (2.21,23,-6,25,0,39,9),(1.34,-35,-17,12,3,28,5),(1.95,21,22,13,0,29,6),
        (1.73,-23,9,1,0,2,-5),(2.14,-28,-19,-9,42,33,-8)]):
        key='m'+str(j+1) if j<20 else ('cast','open','die')[j-20]
        c=r.clip(key,length)
        c.attack(back,(rear,-turn*.25,-3),(-rear*.43,turn*.31,2),(2,1,1))
        c.attack(back,(0,abs(rear)*.19,2),(0,-1,-2),ZERO,move=True)
        c.attack(neck,(nod,-turn*.7,-4),(-nod*.71,turn*.9,5),(1,-8,1))
        c.attack(mask,(nod*.34,-turn*.5,3),(-nod*.42,turn*.31,-8),at=.58)
        c.attack(jaw,(3,0,0),(-23,0,0))
        c.attack(eclipse,(0,halo,-2),(0,-2,0),ZERO,move=True)
        c.attack(tail,(-31,3,6),(28,37,5),at=.61)
        for s,n in SIDES:
            c.attack('antler_'+n,(-4,0,-s*3),(6,s*5,3*s),at=.61)
            c.attack('limb_'+n+'0',(fore+s*5,1,6*s),(-14+s*6,0,-4*s))
            c.attack('limb_'+n+'0',(0,rear*.46,0),(0,0,0),move=True)
            c.attack('hock_'+n+'0',(-fore*.66,0,0),(11,0,0),at=.55)
            c.attack('limb_'+n+'1',(kick*.33,0,2*s),(-kick,1,8*s))
            c.attack('hock_'+n+'1',(-kick*.22,0,0),(kick*.14,0,0))
    return r


def ember_deer():
    """One translucent pass for a member of the herd. A long spine, narrow
    muzzle and flickering tail distinguish the runners from their caller."""
    r=Rig('overhaul/ember_deer',{
        'haze':'59101a 973026 c94520 fa7530 ffac45',
        'coal':'2b1021 57151d 8e1a1a c6371b ee6c22',
        'stag':'8c180b b83711 dc551b f99221 ffb83e',
        'heat':'d8370d ff8820 fff4a8',
        'halo':'f97712 ffd752 fffff0',
    },{})
    spine=r.root.joint('spine',0,21,3)
    spine.box('haze',0,21,0,10.7,9,24,rx=-4)
    spine.box('stag',0,23,-1,9.8,7.4,27,rx=-6)
    spine.box('heat',0,24.3,3.7,5.5,3.55,24,rx=-4)
    spine.box('haze',0,22.2,-10,11.89,13,9.7,rx=-15)
    neck=spine.joint('neck',0,24,-10)
    neck.beam('stag',(0,23,-11),(0,33.2,-18),7.63,8)
    neck.beam('heat',(0,21.6,-13),(0,32,-20),4.1,3.5)
    neck.box('stag',0,33.44,-19.6,8,7.81,9.91,rx=-9)
    neck.box('heat',0,31,-25,5.5,4.75,6.42,rx=-21)
    neck.box('coal',0,30.4,-28,5,2.91,2.7,rx=-18)
    tail=spine.joint('tail',0,23,12)
    tail.beam('heat',(0,23.5,12),(0,28,19),4.22)
    tail.beam('halo',(0,28,19),(0,28.4,26.5),1.86)
    for s,n in SIDES:
        neck.box('halo',s*3.4,34.21,-24,2.3,2.12,2.29,rz=25*s)
        neck.beam('coal',(s*2,34.6,-16),(s*8,38,-12.9),2.57)
        neck.path('heat',[(s*2.8,36,-18),(s*6.6,41,-12),(s*10,44,-7)],1.76)
        neck.beam('halo',(s*6.53,41,-11.9),(s*6.53,44,-14),1.26)
        neck.beam('halo',(s*10,44,-7),(s*12,48,-6),1.14)
        for j in range(3):
            spine.box('heat',s*5.25,21.5,-5+j*4,1,8-j*1.36,1.72,rx=29)
            neck.beam('haze',(s*2.6,34-j*3.44,-17+j*2),(s*3.86,34-j*2.63,-7+j*3),2.67)
        for rear in [True,False]:
            z=9 if rear else -9
            part=('rear_' if rear else 'fore_')+n
            foot=(s*4,3,z)
            knee=(s*4,11.32,z+(3 if rear else -2.5))
            hip=spine.joint(part,s*4,21,z)
            hip.beam('coal',hip.point,knee,4,5.44)
            hip.box('haze',s*4,19.7,z,5.6,8.6,7)
            hip.box('heat',*knee,3.74,3.76,3.86)
            shin=hip.joint('shin_'+part,*knee)
            shin.beam('stag',knee,foot,2.22)
            shin.box('halo',*foot,2.8,2.41,3.36)
            shin.box('coal',s*4,1.44,z-1.13,3.24,2.78,4.56,rx=8)
    c=r.clip('walk',.53,True)
    c.sway(spine,(7.3,1.42,2.5),.2)
    c.sway(spine,(0,2.72,0),.11,(0,3.4,0),move=True)
    c.sway(neck,(-8,3,0),.34,(-10,0,0))
    c.sway(tail,(17,11,2),.3)
    for s,n in SIDES:
        for rear in [False,True]:
            k=('rear_' if rear else 'fore_')+n
            phase=.09*s+(.52 if rear else 0)
            c.sway(k,(48 if rear else 51,0,s*2),phase)
            c.sway('shin_'+k,(-37,0,0),phase-.11,(24 if rear else -22,0,0))
    return r
