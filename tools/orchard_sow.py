"""Buttercup at the orchard infirmary. The rough brown ear flops over
her right cheek, two buttercups are tucked beside the upright left ear,
and the red saddlecloth repeats the flowers on Pella's apron.

All measurements are model pixels, with the nose at -Z. The three
bedside poses lead into the companion's rest and walking loops.
"""
from math import cos, pi, radians, sin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig

PIG={
    'rose':'c9575c ef797d ff9287 ffa59e ffb9ac',
    'blush':'bc4655 e76266 f88178 ff9688 ffac97',
    'pink':'b43b4e dd575d fa7071 ff8579 ff9789',
    'ear':'73222b a02433 bf4045 dc5959 f87474',
    'nostril':'45111e 641925 862837 9b3341 c4494d',
    'chestnut':'642a22 833822 a64930 b65032 c46239',
    'hoof':'25111b 362021 4c2b27 613a2e 804b32',
    'eye':'130914 1b0e15 271115 3c1c20 472324',
    'white':'dfada3 fff4e6 fffbf2',
    'sun':'df6413 ff9910 ffc234 ffd344 ffe576',
    'leaf':'202714 41431b 5c6723 829433 9ca448',
    'straw':'894623 b67536 d49b50 eeb862 fcd890',
    'collar':'232514 363a1e 515021 6e712b 969043',
    'orchard':'431021 710f20 9e1728 c32b32 d95044',
    'gold':'77320c b45512 eb841a ffb934 ffe367'
}


def cloth(x,y):
    # The double border crosses a large central flower. Leaf pairs
    # point along the two stems and leave the red weave showing through.
    u=abs(x-13)
    v=round((y-9.53)*.71)
    if u==11 or y==19:return 'straw',3-(x+y)%3//2
    if u>=12 or y>19:return 'orchard',3 if y==20 else 1
    if v==0 and u<=1 or u==0 and abs(v)<=1:return 'orchard',3
    if u+abs(v)<=3 or 2<=u<=4 and abs(v)<=1 or u<=1 and 2<=abs(v)<=4:
        return 'straw',4 if v<0 else 3
    if u==6+v//4 and -4<=v<=7:return 'leaf',2
    if (u,v) in ((2,6),(3,6),(4,6),(6,7),(8,7),(9,6)):return 'straw',3
    if u in (5,6,7,8) and ((v+u in (1,2,9,10)) or (v-u in (-13,-6,-5))):
        return 'leaf',3
    if u==0 and v in (-6,6):return 'straw',3
    return 'orchard',1 if (x//3+y//5)%7==2 else 3 if (x//3+y//2)%5==0 else 2


def saddle(r,b):
    r.texture('weave',27,22,cloth)
    r.texture('band',27,5,lambda x,y:('straw',3) if x in (2,24) else
              ('orchard',2+(x//2+y//2)%2))
    # A single curved textile. Match each pale stripe through the
    # shoulder seam and continue it over the spine.
    for s in (-1,1):
        bands(b,'orchard',R(7.48,1.09,9.17,.24,s*6.14,2.81),
              R(11.39,1.39,9.07,.24,s*5.97,2.81),east='weave',west='weave')
        bands(b,'orchard',R(11.36,1.42,9.11,.24,s*5.96,2.81),
              R(13.76,1.61,9.11,.27,s*3.91,2.81,-s*.24),
              R(14.39,1.73,9.11,.26,s*2.11,2.81,-s*.11),east='band',west='band')
        for z in (-1.01,6.62):
            taper(b,'straw',(s*6.58,7.61,z,.21,.29),(s*6.65,11.41,z,.26,.33),
                  (s*4.67,13.61,z,.31,.36),(s*2.54,14.39,z,.29,.31),(.05*s,14.49,z,.24,.34))
        fringe=b.joint('fringe_'+str(s),s*6.27,7.62,2.81)
        for i in range(6):
            z=-.86+i*1.45
            bands(fringe,('orchard','gold','orchard'),R(5.13,.77,1.11,.2,s*6.36,z),
                  R(6.16,.69,1.04,.17,s*6.31,z),R(7.07,.71,.86,.17,s*6.29,z),
                  R(7.66,.43,.53,.11,s*6.23,z))
    bevel(b,'orchard',0,13.11,2.81,7.61,1.17,8.93,.09)
    bevel(b,'orchard',0,13.82,2.81,4.34,1.21,9.14,.08,up='weave')


def neck(b):
    # The collar dips in a shallow V. Only the bell swings, so the
    # embroidery stays fixed to the garment when she gets up.
    bands(b,'rose',R(6.11,6.44,4.01,1.11,0,-4.72),R(8.91,8.31,5.09,1.24,0,-4.72),
          R(10.47,9.01,5.41,1.66,0,-4.67),R(12.96,7.31,4.39,1.31,0,-4.36))
    for s in (-1,1):
        cross(b,'collar',s,(-.03,6.83,-7.05,2.37,.83,.21),
              (3.91,7.69,-6.76,2.31,.91,.23),(5.03,8.29,-5.57,2.24,1.26,.28))
        keel(b,'collar',(-2.13,s*5.04,11.29,.96,2.19,.21),
             (-4.23,s*5.56,9.03,.97,2.49,.23),(-5.71,s*4.91,8.27,1.27,2.27,.21))
        taper(b,'straw',(s*.07,7.94,-7.46,.19),(s*3.91,8.74,-7.21,.19),
              (s*5.29,9.31,-6.01,.23),(s*5.96,10.21,-4.41,.19),(s*5.37,12.26,-2.31,.19))
        for x,y,z,material in [(1.71,7.12,-7.36,'straw'),(3.16,7.39,-7.29,'rose')]:
            bevel(b,material,s*x,y,z,.39,1.16,.19,rz=-s*13)
            bevel(b,material,s*x,y,z-.04,1.12,.39,.18,rz=-s*13)
            bevel(b,'sun',s*x,y,z-.18,.29,.31,.16)
        for x,y,z,r in [(5.83,9.77,-3.34,.41),(6.07,9.41,-4.08,.71),
                        (5.86,8.99,-4.72,.41),(5.69,8.41,-5.19,.51)]:
            bevel(b,'rose' if r==.71 else 'straw',s*x,y,z,.24,r,r,.16,rx=-41)
    for s in (-1,1):
        bevel(b,'gold',s*.79,6.77,-7.62,.31,1.39,.41)
        bevel(b,'gold',0,6.77+s*.62,-7.62,1.61,.29,.41)
    bell=b.joint('bell',0,6.09,-7.43)
    bevel(bell,'gold',0,6.13,-7.79,.53,1.06,.51)
    bands(bell,('hoof','gold','gold','gold'),R(4.01,1.01,1.04,.27,0,-7.81),
          R(4.28,.64,.67,.19,0,-7.77),R(4.47,2.64,2.59,.74,0,-7.67),
          R(5.49,2.03,2.01,.61,0,-7.67),R(5.81,1.31,1.39,.37,0,-7.63))
    bevel(bell,'gold',0,4.42,-7.67,2.78,.33,2.79,.31)
    bevel(bell,'sun',-.27,5.22,-8.77,.19,.53,.18,rx=-8)


def flowers(h):
    for i,(x,y,z,roll) in enumerate([(-2.96,15.43,-10.08,-17),(-4.91,14.65,-10.11,12)]):
        f=1.25 if not i else .879
        for j in range(3):
            side=-1 if j==0 else 1
            taper(h,'leaf',(x,y,z+.49,.31),(x+f*side*.77,y+f*(.76-j*.39),z+.48,.91),
                  (x+f*side*(1.41+j*.24),y+f*(1.62-j*.77),z+.31,.21))
        for j in range(5):
            a=radians(72*j+roll)
            u,v=sin(a),cos(a)
            strip(h,'sun',(x+f*u*.23,y+f*v*.23,z),(x+f*u*1.26,y+f*v*1.26,z-.23),
                  .72*f,.83*f,end=(.81*f,.61*f))
        bevel(h,'gold',x,y,z-.46,.81*f,.77*f,.67*f,.27,rz=roll)


def face(b):
    h=b.joint('head',0,10,-5.19)
    # A soft lower jaw and cheek pads beneath the brow. The lashes
    # are part of each lid. At rest that lid retracts behind the eye.
    bands(h,'rose',R(6.56,5.29,5.03,.97,0,-7.61),
          R(7.51,10.07,7.61,1.71,0,-7.57),R(10.14,10.44,8.31,1.77,0,-7.38),
          R(13.71,9.49,7.74,1.66,0,-7.03),R(15.14,6.23,5.69,1.41,0,-6.94))
    lids=h.joint('blink',0,12.06,-10.56)
    for s in (-1,1):
        bands(h,'rose',R(7.08,2.85,2.87,.57,3.061*s,-9.858),
              R(7.82,3.797,3.692,.87,3.62*s,-10.148),
              R(9.487,4.391,3.791,.941,3.836*s,-10.273),
              R(10.346,4.048,3.416,.878,3.729*s,-10.014),
              R(11.117,2.712,2.737,.776,3.413*s,-9.919))
        bevel(h,'blush',s*3.958,9.74,-12.061,1.855,1.161,.146,.124,ry=-s*4)
        bevel(h,'eye',s*2.79,12.18,-11.21,1.19,1.47,.34)
        bevel(h,'eye',s*3.427,12.564,-11.19,.574,.32,.34,rz=s*6)
        h.box('white',s*2.59,12.49,-11.398,.43,.41,.09)
        bevel(lids,'rose',s*2.91,12.17,-9.43,2.11,1.82,.33,.08)
        bevel(lids,'eye',s*2.89,12.01,-9.74,1.92,.38,.22)
        bevel(lids,'eye',s*3.77,12.26,-9.71,.51,.39,.26,rz=s*43)
    keel(h,'pink',(-10.71,0,10.09,4.29,3.03,.25),(-11.76,0,10.06,5.61,3.48,.23),
         (-13.19,0,10.12,5.72,3.68,.23),(-13.53,0,10.11,5.21,3.26,.21))
    for s in (-1,1):
        bevel(h,'ear',1.09*s,10.11,-13.57,.86,1.38,.22)
        bevel(h,'nostril',1.09*s,10.24,-13.71,.64,1.06,.17)
    # Her folded ear is brown all the way round. A second rim of
    # darker hide makes the front edge read against her pink cheeks.
    drop=h.joint('ear_1',4.04,14.02,-7.16)
    cross(drop,'chestnut',1,(2.39,14.44,-7.06,1.27,3.86,.23),
          (4.57,15.31,-7.63,1.74,4.86,.22),(5.81,14.47,-7.97,1.91,4.33,.25))
    bands(drop,'chestnut',R(9.91,1.57,3.49,.31,7.61,-9.66),
          R(10.69,2.43,5.09,.51,7.49,-9.07),R(12.87,2.27,5.04,.44,6.73,-8.54),
          R(14.71,1.97,4.31,.33,5.54,-7.94))
    taper(drop,'hoof',(4.57,14.44,-9.77,.51),(5.43,13.69,-9.91,.47),
          (6.23,11.12,-11.39,.42),(6.93,10.12,-11.36,.24))
    pink=h.joint('ear_-1',-4.13,13.16,-7.41)
    bands(pink,'rose',R(12.71,2.38,1.73,.41,-4.48,-7.18),
          R(14.39,4.21,2.47,.53,-5.47,-7.44),R(17.29,5.13,2.29,.47,-6.31,-7.27),
          R(19.59,1.27,1.73,.39,-8.31,-7.21))
    cut(pink,'ear',R(13.79,1.86,.47,.11,-5.87,-8.77),
        R(18.24,2.71,.58,.11,-7.16,-8.43))
    strip(pink,'blush',(-8.49,19.23,-8.23),(-4.17,16.96,-8.97),.89,.63)
    strip(pink,'blush',(-8.51,19.21,-8.21),(-8.41,16.96,-8.41),.81,.76)
    flowers(h)


def feet(r):
    for s in (-1,1):
        # A sleeping sow tucks the shoulders against her chest. The hocks
        # fold towards the belly while the two trotters cradle the jaw.
        fold=r.root.joint('haunch_'+str(s),s*3.581,6.81,-.62)
        for z,x,w,d in ((-6.02,3.414,3.756,6.459),(3.81,3.626,4.031,6.728)):
            bands(fold,'rose',R(3.933,w*.716,d*.794,.648,s*x,z),
                  R(4.647,w*.969,d,.816,s*x,z),
                  R(6.341,w,d,.725,s*x,z),
                  R(7.656,w*.825,d*.71,.714,s*x,z+.264))
        for i,z in enumerate((-3.67,5.21)):
            x=s*3.68
            leg=r.root.joint('hoof_'+str(s)+'_'+str(i),x,5.87,z)
            bands(leg,'rose',R(.56,2.63,2.79,.62,x,z-.13),
                  R(2.67,2.41,2.71,.61,x,z+.23),R(3.91,3.17,3.31,.61,x,z+.21),
                  R(5.23,3.63,3.84,.74,x,z),R(6.53,3.01,3.07,.69,x,z))
            # The pastern folds independently. A sleeping pig lays the
            # claws flat alongside her snout instead of showing the sole.
            toe=leg.joint('toe_'+str(s)+'_'+str(i),x,1.38,z-.24)
            for j in (-1,1):
                cut(toe,'hoof',R(.087,1.29,3.07,.34,x+j*.75,z-.49),
                    R(1.49,1.19,2.59,.23,x+j*.61,z-.24))


def ground(c,s,j,walk,low_pose):
    # A shoe has two front edges and a shorter heel. A resting foot lies
    # on its side. At each key, find the lowest of those actual profiles
    # and let only the advancing half of a walking stride lift clear.
    name='hoof_'+str(s)+'_'+str(j)
    profile=((.087,-.49,3.07),(1.49,-.24,2.59),(.56,-.13,2.79),
             (2.67,.23,2.71),(3.91,.21,3.31),(5.23,0,3.84),(6.53,0,3.07))
    moves,angles,curls={},{},{}
    for step,(angle,_,_) in enumerate(c.tracks[name]['rotation'].values()):
        t=step/8
        a=radians(angle)
        low=min(5.87+(y-5.87)*cos(a)-z*sin(a)-width*abs(sin(a))*.5
                for y,z,width in (profile[2:] if low_pose else profile))
        lift=.89*max(0,s*(1-2*j)*cos(t*2*pi))**2 if walk else 0
        offset=list(c.tracks['root']['position'].values())[step*(2 if walk else 1)][1]
        reach=(-3.949 if not j else -1.74) if low_pose else 0
        spread=(.73 if not j else .287)*s if low_pose else 0
        moves[t]=(spread,(.13 if walk else .066)+lift-low-offset,reach)
        if low_pose:
            lean=3 if not j else -6
            angles[t]=(lean-angle,0,0)
            # Find the hoof's ground plane in the parent's bent frame.
            # The two claws keep their natural split and short heels.
            q=radians(lean)
            pivot=5.87+(1.38-5.87)*cos(a)+.24*sin(a)
            bottom=(.087-1.38)*cos(q)+.25*sin(q)-1.535*abs(sin(q))
            dy=low-pivot-bottom
            dz=-.26 if not j else .44
            curls[t]=(0,dy*cos(a)+dz*sin(a),dz*cos(a)-dy*sin(a))
    c.move(name,moves)
    if low_pose:
        toe='toe_'+str(s)+'_'+str(j)
        c.rot(toe,angles)
        c.move(toe,curls)


def poses(r):
    # Allow the ears to wake before the patient can get up. The first
    # two clips turn the feet forward and apart beneath the snout.
    for name,sec,height,drop,ear in (
          ('cold',2.76,-3.806,-14,79),('awake',3.2,-3.706,-7,55),
          ('standing',3.84,-.09,6,4),('idle',4.85,0,8,0),('walk',1.04,.27,7,0)):
        a=r.clip(name,sec,True)
        walk=name=='walk'
        sick=name=='cold'
        low=height<-2
        a.sway('root',(0,.22 if walk else .04,0),.31,(0,height,0),2 if walk else 1,True)
        a.sway('body',(.86 if sick else 1.63,0,2.93 if walk else .71),.73)
        if sick:
            a.move('body',{t:(0,y,0) for t,y in ((0,0),(.11,.082),(.22,.046),(.32,.122),
                                                  (.42,.092),(.55,.146),(.89,0),(1,0))})
        a.sway('tail',(2.7 if low else 11,4 if low else 14,6 if low else 21),.28,(0,2,1),2)
        a.sway('head',(.72 if sick else 2 if not walk else 4,2 if sick else 5 if not walk else 9,.74 if sick else 3 if not walk else 5),
               .43,(drop,-6 if sick else 0 if low or walk else -18 if name=='standing' else -11,
                    5 if low else -4 if walk else -17 if name=='standing' else -12))
        a.sway('head',(0,.058,0),.43,(0,-1.462 if sick else -.614 if low else 1.347,.27 if not low else -.593),move=True)
        a.sway('bell',(1 if low else 14,1.96,3 if low else 19),.11,(46 if low else 0,0,0),2)
        a.sway('ear_-1',(3,7,5 if low else 12),.64,(0,0,ear))
        a.rot('ear_1',{0:(0,0,19 if sick else 13),.52:(0,0,21 if sick else 14),.58:(0,1,27 if sick else 36),
                       .61:(2,-2,17),.69:(0,1,22),.75:(1,0,19 if sick else 13),1:(0,0,19 if sick else 13)})
        shut=(0,0,-1.94)
        if sick:a.move('blink',{0:shut})
        else:a.move('blink',{0:(0,0,0),.33:(0,0,0),.35:shut,.39:shut,.42:(0,0,0),1:(0,0,0)})
        for s in (-1,1):
            a.sway('fringe_'+str(s),(1 if low else 14,0,.71 if low else 6*s),s*.21)
            # In walking clips these masses retract into the barrel.
            a.move('haunch_'+str(s),{0:(0,0,0) if low else (-s*2.9,2.923,1.063)})
            for j in range(2):
                k=1 if j==0 else -1
                rest=k*((86 if not j else 73) if low else 8 if name=='standing' else 3)
                foot=a.sway('hoof_'+str(s)+'_'+str(j),(33*s*k if walk else .8,0,0),0,
                            (rest,-s*k*6 if low else -s*k*4,0))
                ground(foot,s,j,walk,low)


def buttercup():
    r=Rig('folk/buttercup',PIG,{})
    b=r.root.joint('body',0,7,0)
    keel(b,'rose',(9.61,0,8.71,5.19,4.62,.23),(8.21,0,8.91,9.99,8.04,.24),
         (6.11,0,8.79,11.91,9.43,.26),(2.76,0,8.88,12.43,9.74,.26),
         (-1.39,0,8.69,11.97,9.46,.26),(-4.41,0,8.82,10.41,8.47,.26),
         (-6.39,0,8.84,7.11,6.41,.23))
    tail=b.joint('tail',0,10,8.63)
    taper(tail,'rose',(0,9.91,8.61,1.03),(-.19,10.43,10.14,.92),
          (.87,11.69,11.84,.899),(2.19,12.62,13.09,.844),
          (2.66,14.06,13.69,.83),(1.81,15.13,12.83,.828),
          (.45,14.814,11.63,.781),(.46,13.77,11.32,.763),(1.38,13.577,12.52,.701))
    saddle(r,b)
    neck(b)
    face(b)
    feet(r)
    poses(r)
    return r


if __name__=='__main__':
    import generate_assets
    pig=buttercup()
    pig.write(generate_assets)
    print(pig.summary())
