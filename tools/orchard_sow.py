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
    'rose':'a43a4c ca5e64 e98480 fba59b ffc0ad',
    'blush':'bb465b e4636a ff8b82 ff9a89 ffac97',
    'pink':'9b3e50 c95159 ed7270 f68b80 ffa699',
    'ear':'75262e a93944 ce535b ea6765 ff9180',
    'nostril':'45111e 641925 862837 9b3341 c4494d',
    'chestnut':'552120 6b2d22 933e29 a54b32 b45b33',
    'hoof':'25111b 362021 4c2b27 613a2e 804b32',
    'eye':'130914 1b0e15 271115 3c1c20 472324',
    'white':'dfada3 fff4e6 fffbf2',
    'sun':'a73e1c f78a19 ffbb25 ffdb56 fff488',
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
    v=y-10
    if u==11 or y==19:return 'straw',3-(x+y)%3//2
    if u>=12 or y>19:return 'orchard',3 if y==20 else 1
    if v==0 and u<=1 or u==0 and abs(v)<=1:return 'orchard',3
    if u+abs(v)<=3 or 2<=u<=4 and abs(v)<=1 or u<=1 and 2<=abs(v)<=4:
        return 'straw',4 if v<0 else 3
    if u==6+v//4 and -4<=v<=7:return 'leaf',2
    if (u,v) in ((2,6),(3,6),(4,6),(6,7),(8,7),(9,6)):return 'straw',3
    if u in (5,6,7,8) and ((v+u in (1,2,9,10)) or (v-u in (-13,-6,-5))):
        return 'leaf',3
    if u==0 and v in (-7,-6,6,7):return 'straw',2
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
    bevel(b,'collar',0,7.38,-5.81,6.11,2.74,1.66,.32)
    bevel(b,'rose',0,10.21,-4.71,9.11,5.74,5.46,.31)
    for s in (-1,1):
        front=(s*.07,6.52,-6.88)
        lower=(s*3.83,7.38,-6.51)
        back=(s*5.49,8.62,-4.31)
        top=(s*5.18,11.61,-2.16)
        taper(b,'collar',(*front,1.97,.69),(*lower,2.01,.78),(*back,1.98,.77),(*top,1.94,.71))
        taper(b,'straw',(s*.16,7.48,-7.07,.24),(s*3.91,8.31,-6.76,.24),
              (s*5.78,9.34,-4.57,.21),(s*5.32,11.99,-2.12,.18))
        for x,y,z,material in [(1.71,6.94,-7.16,'straw'),(3.16,7.26,-7.01,'rose')]:
            bevel(b,material,s*x,y,z,.31,1.02,.26,rz=-s*13)
            bevel(b,material,s*x,y,z-.04,1.01,.31,.24,rz=-s*13)
            bevel(b,'sun',s*x,y,z-.18,.26,.26,.16)
    for s in (-1,1):
        bevel(b,'gold',s*.79,6.51,-7.41,.27,1.21,.41)
        bevel(b,'gold',0,6.51+s*.57,-7.41,1.61,.24,.33)
    bell=b.joint('bell',0,6.09,-7.43)
    bevel(bell,'gold',0,6.01,-7.56,.54,.83,.49)
    bands(bell,('hoof','gold','gold','gold'),R(4.01,1.01,1.04,.27,0,-7.81),
          R(4.28,.64,.67,.19,0,-7.77),R(4.47,2.64,2.59,.74,0,-7.67),
          R(5.49,2.03,2.01,.61,0,-7.67),R(5.81,1.31,1.39,.37,0,-7.63))
    bevel(bell,'gold',0,4.42,-7.67,2.78,.33,2.79,.31)
    bevel(bell,'sun',-.27,5.22,-8.77,.19,.53,.18,rx=-8)


def flowers(h):
    for i,(x,y,z,roll) in enumerate([(-3.34,15.22,-9.44,-17),(-4.99,14.66,-9.68,12)]):
        f=1.21 if not i else .83
        for j in range(3):
            side=-1 if j==0 else 1
            taper(h,'leaf',(x,y,z+.49,.31),(x+f*side*.77,y+f*(.76-j*.39),z+.48,.91),
                  (x+f*side*(1.41+j*.24),y+f*(1.62-j*.77),z+.31,.21))
        for j in range(5):
            a=radians(72*j+roll)
            u,v=sin(a),cos(a)
            strip(h,'sun',(x+f*u*.23,y+f*v*.23,z),(x+f*u*1.26,y+f*v*1.26,z-.23),
                  .72*f,.69*f,end=(.63*f,.58*f))
        bevel(h,'gold',x,y,z-.46,.81*f,.77*f,.67*f,.27,rz=roll)


def face(b):
    h=b.joint('head',0,10,-5.19)
    # A soft lower jaw and cheek pads beneath the brow. The lashes
    # are part of each lid. At rest that lid retracts behind the eye.
    bands(h,'rose',R(6.13,5.19,4.89,.97,0,-7.61),
          R(7.63,9.81,7.31,1.71,0,-7.49),R(10.14,10.29,8.23,1.77,0,-7.33),
          R(13.71,9.49,7.74,1.66,0,-7.03),R(15.14,6.23,5.69,1.41,0,-6.94))
    lids=h.joint('blink',0,12.06,-10.56)
    for s in (-1,1):
        bands(h,'rose',R(7.24,2.03,2.04,.51,3.26*s,-9.71),
              R(8.53,3.47,3.27,.77,3.71*s,-9.91),R(10.02,3.71,3.28,.71,3.71*s,-9.86),
              R(10.91,2.74,2.91,.69,3.61*s,-9.66))
        bevel(h,'blush',s*4.07,9.48,-11.47,1.83,1.39,.27,.19,ry=-s*11)
        bevel(h,'eye',s*2.79,12.18,-11.23,1.17,1.44,.43)
        bevel(h,'eye',s*3.41,12.61,-11.13,.63,.34,.37,rz=s*7)
        h.box('white',s*2.59,12.5,-11.459,.45,.43,.09)
        bevel(lids,'rose',s*2.91,12.21,-9.57,2.17,1.83,.48,.23)
        bevel(lids,'eye',s*2.89,12.01,-9.91,1.61,.29,.31)
        bevel(lids,'eye',s*3.77,12.24,-9.88,.54,.29,.26,rz=s*43)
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
    bands(drop,'chestnut',R(9.33,1.03,2.47,.21,7.21,-9.77),
          R(10.39,2.11,4.09,.51,7.23,-9.11),R(12.67,1.94,4.37,.44,6.64,-8.54),
          R(14.71,1.77,4.11,.33,5.54,-7.94))
    taper(drop,'hoof',(4.57,14.44,-9.77,.51),(5.43,13.69,-9.91,.47),
          (6.13,11.12,-10.83,.42),(6.76,9.93,-10.89,.24))
    pink=h.joint('ear_-1',-4.13,13.16,-7.41)
    bands(pink,'rose',R(12.71,2.38,1.73,.41,-4.48,-7.18),
          R(14.39,4.01,2.47,.53,-5.47,-7.44),R(17.29,4.39,2.29,.47,-6.31,-7.27),
          R(19.08,1.18,1.73,.39,-7.56,-7.19))
    cut(pink,'ear',R(13.97,1.47,.47,.11,-5.27,-8.77),
        R(17.91,2.41,.41,.11,-6.71,-8.49))
    strip(pink,'blush',(-7.74,18.74,-8.23),(-4.31,16.72,-8.97),.89,.51)
    flowers(h)


def feet(r):
    for s in (-1,1):
        for i,z in enumerate((-3.67,5.21)):
            x=s*3.68
            leg=r.root.joint('hoof_'+str(s)+'_'+str(i),x,5.87,z)
            bands(leg,'rose',R(.56,2.63,2.79,.62,x,z-.13),
                  R(2.67,2.41,2.71,.61,x,z+.23),R(3.91,3.17,3.31,.61,x,z+.21),
                  R(5.23,3.63,3.84,.74,x,z),R(6.53,3.01,3.07,.69,x,z))
            for j in (-1,1):
                cut(leg,'hoof',R(.087,1.29,3.07,.34,x+j*.75,z-.49),
                    R(1.49,1.19,2.59,.23,x+j*.61,z-.24))


def ground(c,s,j,walk):
    # A shoe has two front edges and a shorter heel. A resting foot lies
    # on its side. At each key, find the lowest of those actual profiles
    # and let only the advancing half of a walking stride lift clear.
    name='hoof_'+str(s)+'_'+str(j)
    profile=((.087,-.49,3.07),(1.49,-.24,2.59),(.56,-.13,2.79),
             (2.67,.23,2.71),(3.91,.21,3.31),(5.23,0,3.84),(6.53,0,3.07))
    moves={}
    for step,(angle,_,_) in enumerate(c.tracks[name]['rotation'].values()):
        t=step/8
        a=radians(angle)
        low=min(5.87+(y-5.87)*cos(a)-z*sin(a)-width*abs(sin(a))*.5
                for y,z,width in profile)
        lift=.89*max(0,s*(1-2*j)*cos(t*2*pi))**2 if walk else 0
        offset=list(c.tracks['root']['position'].values())[step*(2 if walk else 1)][1]
        moves[t]=(0,(.13 if walk else .066)+lift-low-offset,0)
    c.move(name,moves)


def poses(r):
    # Allow the ears to wake before the patient can get up. The first
    # two clips turn the feet forward and apart beneath the snout.
    for name,sec,height,drop,ear in (
          ('cold',2.76,-3.62,-23,87),('awake',3.2,-3.59,-9,61),
          ('standing',3.84,-.09,7,23),('idle',4.85,0,11,0),('walk',1.04,.27,7,0)):
        a=r.clip(name,sec,True)
        walk=name=='walk'
        sick=name=='cold'
        low=height<-2
        a.sway('root',(0,.22 if walk else .04,0),.31,(0,height,0),2 if walk else 1,True)
        a.sway('body',(1.21 if sick else 1.63,0,2.93 if walk else .71),.73)
        if sick:
            a.move('body',{t:(0,y,0) for t,y in ((0,0),(.11,.19),(.22,.11),(.32,.33),
                                                  (.42,.22),(.55,.38),(.89,0),(1,0))})
        a.sway('tail',(2.7 if low else 11,4 if low else 14,6 if low else 21),.28,(0,2,1),2)
        a.sway('head',(1.4 if sick else 4,2 if sick else 9,1.4 if sick else 5),
               .43,(drop,0,-8 if not low else 5))
        a.sway('head',(0,.067,0),.43,(0,-.36 if sick else 0 if low else 1.18,.47 if not low else 0),move=True)
        a.sway('bell',(1 if low else 14,1.96,3 if low else 19),.11,(36 if low else 0,0,0),2)
        a.sway('ear_-1',(3,7,5 if low else 12),.64,(0,0,ear))
        a.rot('ear_1',{0:(0,0,0),.52:(0,0,1),.58:(0,1,11 if sick else 32),
                       .61:(2,-2,3),.69:(0,1,11),.75:(1,0,0),1:(0,0,0)})
        shut=(0,0,-1.94)
        if sick:a.move('blink',{0:shut})
        else:a.move('blink',{0:(0,0,0),.33:(0,0,0),.35:shut,.39:shut,.42:(0,0,0),1:(0,0,0)})
        for s in (-1,1):
            a.sway('fringe_'+str(s),(1 if low else 14,0,.71 if low else 6*s),s*.21)
            for j in range(2):
                k=1 if j==0 else -1
                rest=k*(88 if low else 16 if name=='standing' else 3)
                foot=a.sway('hoof_'+str(s)+'_'+str(j),(33*s*k if walk else .8,0,0),0,
                            (rest,-s*k*22 if low else -s*k*4,0))
                ground(foot,s,j,walk)


def buttercup():
    r=Rig('folk/buttercup',PIG,{})
    b=r.root.joint('body',0,7,0)
    keel(b,'rose',(9.61,0,8.71,5.19,4.62,.23),(8.21,0,8.91,9.99,8.04,.24),
         (6.11,0,8.79,11.91,9.43,.26),(2.76,0,8.88,12.43,9.74,.26),
         (-1.39,0,8.69,11.97,9.46,.26),(-4.41,0,8.82,10.41,8.47,.26),
         (-6.39,0,8.84,7.11,6.41,.23))
    tail=b.joint('tail',0,10,8.63)
    taper(tail,'rose',(0,9.91,8.61,1.03),(-.19,10.43,10.14,.92),
          (.31,11.89,11.33,.86),(1.14,13.59,12.54,.82),
          (1.16,14.93,12.49,.77),(.07,15.57,11.57,.81),
          (-.77,14.69,10.71,.72),(-.71,13.59,10.89,.71),(.17,13.71,11.47,.52))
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
