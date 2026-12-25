"""The Last Edition. Twin covers hinge around a floating eye and the loose
folios fan into separate pinions. Each key hangs from its own two-link chain.
"""
from rig_art import Rig, SIDES, ZERO, offset, sin, cos, radians


def archivist():
    r=Rig('overhaul/archivist',{
        'ink':'090e1c 14172c 242845 39436a 59699a',
        'binding':'1c1420 302139 48324c 664361 956480',
        'blue':'0f1025 1c2545 303f70 485b9c 7185bd',
        'gold':'64311a 955125 ca8132 f4c259 fff3b4',
        'edge':'834420 cd8437 f3b950 ffdb83 fff8c7',
        'vellum':'80604b b88461 dfb787 f6dbaf fff4d6',
        'paper':'896752 c49a74 f5dab7 fce9d2 fff9ee',
        'print':'533034 965f53 ac7963 c28f70 d89f79',
        'bookmark':'510f2a 821331 b21e37 e43c40 ff7561',
        'glint':'185475 1dd5d8 a1fff5',
        'iris':'104062 0fc7bb 54ffeb',
        'pearl':'7ffff1 b4fff9 ffffff',
        'pupil':'040422 06142d 0d395b',
    },{'glint':'runes','iris':'eyes','pearl':'eyes'})
    for s,side in SIDES:
        def cover(x,y,sign=s):
            if sign>0:
                x=17-x
            if x in (1,16) or y in (1,26):
                return 'gold',3 if x in (1,2) else 2
            if x in (3,14) and (4<=y<=8 or 18<=y<=23) or y in (4,23) and 3<=x<=9:
                return 'gold',2
            if 5<=x<=12 and (y in (6,21) or x in (5,12) and y in (7,8,19,20)):
                return 'edge',1
            if (abs(x-5)+abs(y-13)) in (3,5) and 2<x<12:
                return 'gold',1+(x+y)%2
            if (x,y) in ((8,8),(7,9),(8,19),(7,18)):
                return 'glint',2
        r.texture(side+'_cover',18,28,cover)

    def script(x,y):
        # Broken spiral, not text. Split the centre of each sheet into
        # interrupted ink strokes with a bright unprinted margin.
        if y in (0,7):
            return 'paper',3
        if x in (2,18) and 1<y<6 or y in (2,5) and (2<=x<=5 or 13<=x<=18):
            return 'print',3
        if x in (7,11) and y in (2,3,4,5) or y in (1,6) and 8<=x<=10 or (x,y)==(9,3):
            return 'print',1
        if y==4 and x in (4,5,14,15,16):
            return 'print',2
    r.texture('script',21,8,script)
    spine=r.root.joint('spine',0,20,0)
    spine.box('binding',0,20,-.35,3.9,19.5,5.1)
    for y in (10.9,13.6,26.4,29.1):
        spine.box('gold',0,y,-.3,4.28,1.13,5.64)
    spine.box('edge',0,29.5,-2.5,3.7,3.7,2,rz=45)
    spine.box('glint',0,29.5,-3.64,1.91,1.91,.64,rz=45)
    # The spine sits behind the jewel. Offset the four bars in Z to
    # avoid a shared plane where the corners cross.
    lens=spine.joint('lens',0,20,-5.31)
    lens.box('ink',0,20,-4.44,9.2,8.6,3.6,rz=45)
    for i,(w,h,z) in enumerate([(11.9,2,-6),(9.1,4.2,-6.2),(6.42,6.2,-6.36),(3.44,7.65,-6.45)]):
        lens.box('iris',0,20,z,w,h,.54)
    lens.box('pupil',0,20,-6.85,2.65,6.73,.58)
    lens.box('pupil',0,20,-6.86,1.44,8.28,.51)
    lens.box('pearl',1.45,21.58,-7.4,1.6,1.51,.51)
    lens.box('pearl',-2.94,19.03,-7.14,.83,.78,.45)
    for sy in (-1,1):
        lid=spine.joint('lid_'+str(sy+1),0,20+5.19*sy,-6)
        for s,n in SIDES:
            lid.beam('gold',(s*.17,20+5.78*sy,-6.33),(s*7.59,20,-6.33),1.65,1.98)
            lid.beam('edge',(s*.07,20+5.36*sy,-7.39),(s*7.12,20,-7.39),.66,.53)
        lid.box('edge',0,20+5.85*sy,-7.18,1.84,1.84,1.21,rz=45)
    for s,n in SIDES:
        spine.box('gold',s*7.39,20,-6.47,1.73,1.84,1.78,rz=45)
        cover=spine.joint('cover_'+n,s*.63,20,0)
        def page(mat,x,y,z,w,h,d,**k):
            cover.box(mat,x*s,y,z,w,h,d,0,s*13,s*9,pivot=(0,20,0),**k)
        page('binding',7.4,20,1.61,13.26,19,1.04)
        page('vellum',7.3,20,-.07,12.43,18.38,2.65)
        for j in range(5):
            page('paper',7.34,20,1.04-.47*j,12.55+(.14 if j%2 else .3),18.55,.18)
        page('ink',7.46,20,-2.19,13.9,19.6,1.72)
        page('blue',7.67,20,-3.11,12.87,18.7,.56,north=n+'_cover')
        page('gold',14.43,20,-2.34,.49,18.74,2.57)
        for sy in (-1,1):
            page('gold',13.12,20+sy*8.5,-1.4,3.31,3.15,5.78)
            page('edge',12.7,20+sy*9.66,-4.52,4.67,1.01,.78)
            page('edge',14.3,20+sy*7.96,-4.44,1.06,4.36,.82)
            page('ink',13.06,20+sy*8.41,-4.67,1.48,1.48,.62)
            page('gold',13.06,20+sy*8.41,-5.17,.82,.82,.65)
        page('gold',14.32,20,-1.53,2.11,2.82,6.31)
        page('glint',14.29,20,-4.82,1.23,1.23,.62)

        # Seven parchment pinions, stepped and splayed around the book hinge.
        wing=cover.joint('fan_'+n,5*s,19,1)
        for i,(x,y,w,pitch) in enumerate(((10,30,15,51),(15,30,19,44),(16,26,18,26),
                                         (17,22,17,11),(17,19,19,3),(16,16,16,-9),(14,14,13,-22))):
            p=wing.joint('page_'+n+'_'+str(i),6.3*s,19.1,1.5+i*.48)
            pivot=(s*x,y,1.5+i*.48)
            for j in range(3):
                p.box('paper' if j==0 else 'vellum',*offset(pivot,s*(j*.52-.56),.37*j,.26*j),
                      w-j*1.18,4.08-j*.61,.33,rx=-6,ry=-s*8,rz=s*pitch,pivot=pivot,north='script')
            p.box('paper',*offset(pivot,s*(w*.5-.27),.71,0),2.2,2.58,.48,
                  rx=-6,ry=-s*8,rz=s*pitch,pivot=pivot)
            p.box('paper',*offset(pivot,s*(w*.5+1.1),1.41,.14),1.17,1.08,.38,
                  rx=-6,ry=-s*8,rz=s*pitch,pivot=pivot)
        wing.translate(s*1.96,1.37,-2.19)
        # Two brass keys, different lengths. The gaps in the bows are real.
        for i in range(2):
            x=s*(6.8+5*i)
            y=10+i*1.4
            hook=cover.joint('chain_'+n+str(i),x,y,0)
            hook.beam('gold',(x,y+1,0),(x+s*.57,y-1.28,0),.46)
            hook.hoop('edge',x+s*.57,y-1.68,0,.61,.41,.64,6)
            key=hook.joint('key_'+n+str(i),x+s*.57,y-2.27,0)
            key.hoop('gold',x+s*.57,y-3.15,0,1.04,.57,.72,4,45,405)
            key.box('edge',x+s*.57,y-5.27,0,.69,3.04,.92)
            key.box('gold',x+s*1.22,y-6.34,0,1.72,.85,1.08)
            key.box('gold',x+s*1.11,y-5.16,0,1.26,.47,1.02)
            hook.translate(s*.6,-.45,-2.3)
    ribbon=spine.joint('bookmark',0,14.9,-5.23)
    ribbon.box('bookmark',0,11.36,-4.87,3.42,7.18,1.24)
    ribbon.box('gold',0,13.73,-5.91,3.91,1.36,1.04)
    tip=ribbon.joint('bookmark_tip',0,8,-4.77)
    tip.box('bookmark',0,5.55,-4.82,3.73,5.56,1.08)
    for s,n in SIDES:
        tip.beam('edge',(0,4.84,-5.02),(s*1.88,2.26,-5.02),1,1.26)
        tip.box('gold',s*1.79,4.15,-5.31,.58,3,.38)
    tip.box('edge',0,6.31,-5.48,1.14,1.14,.44,rz=45)

    for name,tempo,sweep in [('idle',3.4,1),('walk',1.32,1.62)]:
        clip=r.clip(name,tempo,True)
        clip.sway(spine,(0,1.02*sweep,0),move=True).sway(spine,(2.3*sweep,3.7,1.4),.21)
        gaze=clip.rot(lens,{0:(0,0,0),.11:(0,-12,0),.21:(0,-12,0),.24:(0,4,0),
                            .46:(-4,4,0),.5:(-4,15,0),.69:(-4,15,0),.73:(0,0,0),1:ZERO})
        for sy in (-1,1):
            clip.move('lid_'+str(sy+1),{0:ZERO,.76:ZERO,.79:(0,-sy*3.88,-.7),.82:ZERO,1:ZERO})
        clip.sway(ribbon,(8,5,7),.63).sway(tip,(14,-9,9),.49)
        for s,n in SIDES:
            clip.sway('cover_'+n,(1,s*4.6,s*1.85),.45)
            clip.sway('fan_'+n,(-2,s*8*sweep,s*5.3*sweep),.31,base=(0,s*17,0))
            for i in range(7):
                clip.sway('page_'+n+'_'+str(i),(3,s*6,s*4.7),.36-.036*i)
            for i in range(2):
                clip.sway('chain_'+n+str(i),(8*s,0,12),.56+i*.2)
                clip.sway('key_'+n+str(i),(0,18,11),.42+i*.2)
    # Launching, closing, reading and turning pages use separate time lines.
    for action,length,at,pitch,lift,shut,twist in [
        ('cast',1.4,.55,-27,4,-31,12),
        ('rewrite',2.36,.72,26,5,58,-19),
        ('trick_slam',1.2,.46,-43,7,44,0),
        ('tomes',1.55,.51,37,2,-44,13),
        ('quill',1.34,.5,-21,3,-26,42),
        ('recite',2.2,.57,22,2,-33,9),
        ('snap',1.09,.51,-31,4,63,13),
        ('erase',2.05,.6,-22,3,25,-61),
        ('bind',1.49,.66,14,1,29,15),
        ('bookmark_throw',1.41,.58,-46,5,36,21),
        ('hush',1.87,.64,14,2,58,0)]:
        c=r.clip(action,length)
        c.attack(spine,(pitch,-twist,twist*.42),(-pitch*.77,twist,-twist*.32),(6,5,-2),at)
        c.attack(spine,(0,lift,1.6),(0,-1.52,-2.6),(0,-.36,0),at,True)
        c.attack(lens,(0,0,0),(pitch*.63,-twist,0),(0,-5,0),at)
        c.attack(lens,(0,0,.3),(0,0,-1.71),ZERO,at,True)
        c.attack(ribbon,(-14,0,twist),(66 if action=='bookmark_throw' else 31,0,-twist*.54),(-12,0,3),at+.03)
        c.attack(tip,(-9,-17,7),(32,6,-11),(-24,8,0),at+.07)
        for s,n in SIDES:
            c.attack('cover_'+n,(0,-s*shut*.48,s*9),(0,s*shut,-s*4),(0,s*12,0),at)
            c.attack('fan_'+n,(-7,-s*32,19*s),(9,36*s,-15*s),(0,-9*s,5*s),at)
            for i in range(7):
                d=i-3
                c.attack('page_'+n+'_'+str(i),(-10,s*(20+i*2),-s*d*3),
                         (13,-s*(d*5+29),s*d*2.4),(0,-s*4,0),at+.011*d)
            for i in range(2):
                c.attack('chain_'+n+str(i),(-24,5,s*11),(37,3,s*24),(-15,0,-11*s),at+.02)
                c.attack('key_'+n+str(i),(-15,-13,-7*s),(31,23,22*s),(-5,11,-11*s),at+.071)
    return r
