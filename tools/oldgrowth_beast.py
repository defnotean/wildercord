"""Elder Bramblewalker. Root stilts, a bell tree and an oil lamp
sitting in a hollow between the ribs of the trunk."""
from rig_art import Rig,SIDES,ZERO,offset,backhand


def giant_elder():
    r=Rig('overhaul/giant_elder',{
        'peat':'150f16 2a161b 45221f 673627 945131',
        'oak':'1c1419 44201a 6b3623 97522d b97948',
        'bark':'2a1718 663720 91532d bc7c45 d59f5b',
        'groove':'4a271e 7a442b ad7145 cf965c e7b775',
        'dry':'6c4129 9c623d c6955e e6bf85 fde3a5',
        'beard':'79442d a16d45 d2aa76 efd099 fff0c0',
        'fern':'182016 283315 494f15 6f791f a2a538',
        'leaf':'273512 435213 747f17 9ba937 dbca39',
        'sage':'434620 72712a 9e9943 d0c367 f6dd96',
        'monument':'322529 493231 6f5244 96785e c29c76',
        'copper':'481d15 83311a c76221 f29433 ffc253',
        'gold':'7e390e b86914 ef992d ffc54b fff18e',
        'lamp':'ef6504 ff8f08 ffc324 ffea76 ffffd7',
        'stare':'77cf0b b6ec12 e6ff34 edff8c fcfed4',
        'rune':'93802b c6b344 e2cb76 fee197 fff9bc'
    },{'lamp':'glow','rune':'glow','stare':'eyes'})

    def leaf_clump(j,p,scale,lichen=0):
        for i,(x,y,z,w) in enumerate([(-2,0,.2,2.8),(0,-.5,0,3.9),(2.34,.2,-.4,2.55),
                                      (-.5,1.24,1.1,2.8),(.6,.47,-1,2.1)]):
            j.box('leaf' if i%2==0 else 'fern',*offset(p,x*scale,y*scale,z*scale),
                  w*scale,(1.57+i%2)*scale,2.92*scale,rx=i*8,ry=7+i*23,rz=21-i*8)
        if lichen:
            for i in range(3):
                u=offset(p,(i-1)*1.21,-.8,-.55)
                j.beam('sage' if i!=1 else 'leaf',u,offset(u,.56-i*.34,-lichen*(1-i*.21),0),.86,.94)

    def bell(j,name,p,h):
        b=j.joint(name,*p)
        b.beam('peat',p,offset(p,y=-h),.49)
        b.box('gold',*offset(p,y=-h+.76),1.29,1.12,1.29)
        b.box('copper',*offset(p,y=-h),2.21,1.52,2.21)
        b.box('copper',*offset(p,y=-h-1.09),2.94,1.83,2.94)
        b.box('gold',*offset(p,y=-h-2.09),3.51,.8,3.51)
        b.box('peat',*offset(p,y=-h-2.62),3.41,.47,3.41)
        b.box('lamp',*offset(p,y=-h-3.21),.95,1.21,.95)

    hips=r.root.joint('tangle',0,22,1)
    trunk=hips.joint('shrine',0,26,1)
    lantern=trunk.joint('lamp',0,39,-4)
    face=trunk.joint('oak',0,43,0)
    beard=face.joint('beard',0,45,-8)
    antlers=face.joint('branches',0,53,0)
    hips.box('peat',0,24,1,10,10,10,rx=-8)
    trunk.box('peat',0,35,2,12,18,8,rx=-8)
    trunk.box('oak',0,41,1,21,7,10,rz=3)
    trunk.box('peat',0,43,0,16,9,11)
    # Floating light within a wooden chapel.
    lantern.box('peat',0,32.5,-4,6.19,7.61,4)
    lantern.box('copper',0,33,-5.82,5.21,6.38,2)
    lantern.box('lamp',0,32.55,-6.65,4.71,5.63,2)
    lantern.box('gold',0,29.61,-5.72,6.62,1.06,5)
    lantern.box('copper',0,28.73,-5.77,5.39,.77,4.8)
    lantern.box('gold',0,36,-5.72,6.57,.84,4.8)
    lantern.box('copper',0,36.77,-5.63,3.77,1.35,3)
    lantern.box('lamp',0,37.58,-6.5,1.37,1.87,1.36)
    face.box('oak',0,48,-3,13.7,11,10)
    face.box('bark',0,51,-6,10.31,8,6.18,rx=-8)
    face.box('peat',0,46.81,-8.03,12.54,6.57,3.16)
    face.beam('groove',(0,52,-8),(0,45.48,-11.53),2.13,2.24)
    face.box('dry',0,45.81,-11.63,2.84,1.51,2.07,rx=11)
    face.box('peat',0,43,-9.6,4,2.74,3)
    beard.beam('beard',(0,42.82,-9.33),(0,35.63,-9.39),2.73,2.38)
    for s,n in SIDES:
        lantern.box('gold',2.41*s,32.72,-7.43,.68,5.99,.83)
        lantern.beam('copper',(s*2.18,35.74,-7.6),(s*1.04,33.55,-7.66),.42)
        # A window, not a flat mark on the chest.
        trunk.path('bark',[(0,39.82,-5.23),(s*6.1,35.98,-6),
                           (s*6.92,29.17,-5),(s*3.72,26.31,-5)],1.68,2.39)
        trunk.path('peat',[(s*3,25,-2),(s*8.16,30.23,-3),(s*7.63,37,-1),(s*11.77,41,2)],4.32,5.51)
        trunk.path('oak',[(s*1,24,-4),(s*6.47,26,-4.88),(s*11.11,35,-1),(s*6,43,2)],2.21,3.31)
        trunk.path('groove',[(s*2,23,-5.46),(s*3,26,-5.89),(s*8.24,28.66,-4.66),(s*10,32,-3.21)],1.26,1.49)
        hips.path('oak',[(s*8,19,-1),(-s*1,24,-3),(-s*5,28,-4.7)],3.48)
        # Deep-set eyes, swept-back brow, forked wooden moustache.
        face.beam('bark',(s*5,44,-6),(s*11,49,1),3.67,4.21)
        face.box('stare',s*3.19,47.82,-9.61,3.33,1.77,1.33,rz=s*11)
        face.box('peat',s*3.14,47.8,-10.37,.52,1.56,.46)
        face.beam('dry',(s*.79,49.74,-10.27),(s*6.66,50.58,-8.83),1.92,2.54)
        face.beam('beard',(s*3.71,49.87,-10.43),(s*8.66,51.68,-8.63),1.07,1.07)
        face.path('groove',[(s*1,51,-8.33),(s*5,54,-6),(s*9,57,1)],2.24)
        face.path('dry',[(s*5.65,48,-8.91),(s*7,44.39,-8.16),(s*9,42.36,-7.35)],1.31,1.74)
        beard.path('beard',[(0,44.8,-10.68),(s*3,44,-11.14),(s*7,39.93,-10.66)],1.39,1.84)
        for i in range(3):
            x=s*(1.21+1.47*i)
            beard.beam('dry' if i%2==0 else 'groove',(x,43.69,-9.33+i*.56),
                       (x-s*.66,36.76+i*1.26,-8.97+i*.42),1.74,2.1)
            beard.beam('beard',(x,42.06,-10.58+i*.54),(x+s*.68,38.34+i,-10.43+i*.73),.74)
        # Two twisting legs. Each climbs around its own hollow centre.
        leg=hips.joint('knee_'+n,5*s,22,1)
        ankle=leg.joint('root_'+n,9*s,11,1)
        toe=ankle.joint('roots_'+n,s*10,4,0)
        leg.path('peat',[(s*4,24,1),(s*10,17,-1),(s*9,11,1)],4.91,5.26)
        leg.path('bark',[(s*3,24,-2),(s*11.62,18,-3),(s*5.92,12,-1.88)],2.82,2.92)
        leg.path('oak',[(s*6,22,1),(s*6,17,-3.9),(s*11,11.72,-1)],2.21)
        ankle.path('oak',[(s*9,12,0),(s*7,8,1),(s*10,3,0)],4.61,5.56)
        ankle.path('bark',[(s*6,13,-1.86),(s*9,9,-2.67),(s*8.46,4,-1.87)],2.44)
        ankle.path('peat',[(s*11,12,1),(s*10,6,3),(s*12,2,-1)],3.26)
        ankle.path('fern',[(s*7,13,-3.42),(s*10.32,10,-3.08),(s*11,5,.34)],1.14)
        leaf_clump(leg,(s*7.5,18,-3.69),.82,3)
        for i in range(5):
            x=s*(i-2)
            toe.path('bark' if i%2 else 'oak',[(s*10+x,5,-1),(s*10+x*2.26,2.66,-3),
                      (s*10+x*3.18,1,-8+abs(x)*1.66)],1.97,2.14)
        toe.beam('peat',(s*10,4,1),(s*12,1,7),2.43)
        # Forked rake-hands. Loose vines trail in the opposite phase.
        limb=trunk.joint('bough_'+n,s*11,40,0)
        elbow=limb.joint('limb_'+n,s*21,28,1)
        wrist=elbow.joint('rake_'+n,s*26,13,-3)
        limb.path('oak',[(8*s,41,0),(17*s,38,-1),(21*s,28,1)],5.12)
        limb.path('bark',[(12*s,41,-2),(16*s,34,-2.62),(21*s,30,1)],3.26)
        limb.path('peat',[(12*s,37,-2),(19*s,35,-2.33),(20*s,28,-1)],2.64)
        elbow.path('peat',[(21*s,29,1),(25*s,22,-2),(26*s,13,-3)],4.72)
        elbow.path('bark',[(22*s,30,-2),(20*s,23,-3),(27*s,15,-5),(25*s,12,-4.2)],2.67)
        elbow.path('oak',[(21*s,29,2),(26*s,24,-1),(23*s,18,-5),(27*s,12,-2)],2.41)
        elbow.path('fern',[(21*s,29,-1),(24*s,26,-4.62),(25*s,21,-4.37),(27*s,19,-2)],1.31)
        wrist.box('oak',s*26,12,-3.5,6,5,4.62,rz=-s*14)
        for i in range(4):
            x=s*(i-1.39)
            finger=wrist.joint(n+'_twig_'+str(i),26*s+x,12,-4)
            finger.path('bark' if i%2 else 'oak',[(26*s+x,13,-4),(26*s+x*3.33,7,-6),
                        (25*s+x*3.66,1.4+abs(x),-8.64)],1.91,2.26)
            finger.beam('peat',(25*s+x*3.66,1.4+abs(x),-8.64),(24*s+x*3.37,.52+abs(x),-8.61),1.1)
        # A carved stone in each shoulder knot, and its hanging bell.
        limb.box('monument',s*13.6,40.91,-3.54,6.16,8.21,4.2,rx=14,rz=s*22)
        limb.path('rune',[(s*14.3,43.18,-5.44),(s*11.93,41.16,-5.87),
                  (s*13.56,39.35,-6.42),(s*15.7,41.16,-6.02),(s*14.3,43.18,-5.44)],.59)
        limb.beam('rune',(s*13.56,39.35,-6.42),(s*13.14,37.59,-6.56),.67)
        leaf_clump(limb,(s*10.22,38,-5),.94,5.27)
        leaf_clump(limb,(s*17.78,39,-3),1.14,3.7)
        leaf_clump(elbow,(s*22.22,28,-4.56),1.08,6.21)
        elbow.beam('oak',(s*23,27,1),(s*17.44,26,2),1.41)
        bell(elbow,'wrist_bell_'+n,(s*17.6,26,2),4)
        # Silhouette of a pollarded tree against the sky.
        crown=antlers.joint('crown_'+n,s*5,53,1)
        def branch(points,w,mat='oak'):
            crown.path(mat,[(s*x,y+(2.18 if s==1 and x>12 else 0),z) for x,y,z in points],w)
        branch([(3,51,1),(11,56,3),(16,57,4),(21,54,2),(24,54,2)],3.41)
        branch([(7,53,3),(12,58,3),(12,62,4),(16,65,4)],1.62,'bark')
        branch([(21,54,2),(27,58,0),(31,58,-1)],1.89)
        branch([(14,57,4),(18,62,1),(21,62,0)],1.43)
        branch([(5,49,1),(14,46,-1),(19,49,-3),(26,47,-1),(31,51,1)],2.12,'peat')
        branch([(17,48,-1),(20,49,-3),(23,52,-6),(27,51,-7)],1.39,'bark')
        branch([(8,55,0),(6,60,-2),(1,62,-1),(1,65,-3)],1.63)
        branch([(4,58,1),(9,62,-2),(8,64,-2)],1.05,'bark')
        branch([(13,46,0),(20,44,1),(28,44,2),(32,41,0)],1.51)
        extra=2.18 if s==1 else 0
        bell(crown,'bell_'+n,(27*s,58+extra,0),4.52)
        bell(crown,'outer_bell_'+n,(32*s,41+extra,0),6.57)
        for x,y,z,w,d in [(5,60,-2,.75,0),(16,65,4,1,0),(20,62,0,.94,0),(31,58,-1,1.18,0),
                           (17,55,2,1.21,6),(27,47,-2,.92,6),(30,52,1,1.09,0),(14,45,0,.85,3)]:
            leaf_clump(crown,(s*x,y+(extra if x>12 else 0),z),w,d)
    old_growth(r)
    backhand(r,'m2','m28')
    return r


def old_growth(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',2.46 if walk else 5.76,True)
        c.sway('tangle',(1,6,-3) if walk else (.81,-1,.35))
        c.sway('shrine',(-1,-11,5) if walk else (1,2,.74),.13)
        c.sway('oak',(2,6,-1),.39)
        c.sway('beard',(-4,2,-2.18),.53)
        c.sway('lamp',(-5,0,4),.68,cycles=2)
        c.sway('branches',(-2,-4,2),.54)
        for s,n in SIDES:
            d=.5 if s==1 else 0
            c.sway('bough_'+n,(21,s*3,4*s) if walk else (2.6,3,2*s),d)
            c.sway('limb_'+n,(-13,0,-3*s) if walk else (-3.11,-4.1,-3*s),d-.17)
            c.sway('rake_'+n,(8,5,-4),d-.29)
            c.sway('knee_'+n,(-24,0,-2*s) if walk else (-1,1,1),d)
            c.sway('root_'+n,(13,0,s*3) if walk else (1,-1,-1),d+.19)
            c.sway('roots_'+n,(19,0,0) if walk else (1,0,0),d+.11)
            c.sway('crown_'+n,(3.25,-4,3*s),d+.32)
            for i in range(4):
                c.sway(n+'_twig_'+str(i),(7,-4,3*s),d-.33-i*.05)
            for j in ('outer_bell_','bell_','wrist_bell_'):
                c.sway(j+n,(8,0,s*11),d+(.21 if j=='bell_' else .51),cycles=2)
            if walk:
                c.move('knee_'+n,{0:ZERO,.25:(0,6 if s==1 else 0,0),.5:ZERO,
                                   .75:(0,6 if s==-1 else 0,0),1:ZERO})
    # Unlike the colossus, these motions uncoil from the ends of the
    # branches. The lantern and bells hang through the recoil.
    movements={
        'cast':(-4,9,0,0,11,39,21,0),'open':(8,-18,0,3,6,2,3,4),
        'die':(11,-32,-1,16,53,-12,6,14),
        'm1':(7,-10,1,-11,27,9,11,-4),'m2':(-2,4,1,54,37,61,17,14),
        'm3':(14,-7,-1,24,105,45,26,7),'m4':(15,-13,0,7,61,13,16,-7),
        'm5':(6,-2,1,12,-5,72,2,44),'m6':(4,13,1,21,42,101,19,-31),
        'm7':(3,-17,1,17,21,11,14,9),'m8':(20,-7,0,3,132,11,8,6),
        'm9':(-3,-17,0,0,3,13,2,8),'m10':(-7,14,0,3,4,45,62,12),
        'm11':(4,-4,0,6,23,78,12,-24),'m12':(-6,22,0,6,4,81,41,21),
        'm13':(6,-6,1,29,19,61,29,-13),  # braided roots
        'm14':(1,-5,-1,34,21,65,37,-21),
        'm15':(16,-8,0,0,84,8,17,4),
        'm16':(-3,14,1,14,-21,44,64,23), # bells at dawn
        'm17':(9,3,-1,27,-8,53,67,26),
        'm18':(-8,21,0,2,9,123,34,31),
        'm19':(8,-1,-1,43,33,66,18,-43), # shear
        'm20':(4,2,1,41,41,55,8,-29),
        'm21':(11,-6,0,3,29,56,46,-32),
        'm22':(-3,8,1,11,26,92,44,31),  # seed pods
        'm23':(8,-4,-1,16,79,45,24,9),
        'm24':(11,-4,0,6,110,62,61,15),
        'm25':(-8,16,-1,13,33,112,13,6), # wake the grove
        'm26':(4,6,1,17,47,90,42,26),
        'm27':(17,-16,0,0,119,6,38,9)
    }
    for name,(wind,bend,side,yaw,reach,pull,rise,furl) in movements.items():
        c=r.clip(name,2.13)
        turn=side*yaw
        dead=name=='die'
        c.attack('root',(0,0,2),(0,-6 if dead else -1,-2),(0,-8 if dead else .2,0),move=True)
        c.attack('tangle',(wind*.31,-turn*.42,side*2.52),(bend*.46,turn*.41,73 if dead else -side*7),
                 (bend*.31,turn*.11,86 if dead else side*3))
        c.attack('shrine',(wind*.69,-turn*.58,-side*6.52),(bend*.54,turn*.59,side*11),
                 (bend*.28,turn*.42,-2*side))
        c.attack('oak',(-wind*.41,turn*.66,side*8),(-bend*.45,-turn*.76,-side*7),
                 (-bend*.31,-turn*.37,side*2))
        c.attack('branches',(7,-turn*.14,side*4),(-11,-turn*.35,-side*13),(-1,turn*.39,side*9))
        for k,b in enumerate(('lamp','beard')):
            c.rot(b,{0:ZERO,.26:(-wind,-turn*.43,side*9),.55:(-wind,turn*.2,side*6),
                     .64+k*.04:(-bend-13,turn*.59,-side*18),.82:(8,-turn*.42,side*9),1:ZERO})
        for s,n in SIDES:
            active=not side or side==s
            high=rise if active else 9
            c.attack('bough_'+n,(reach if active else 2,-turn*.4,high*s),
                     (pull if active else -bend*.68,s*yaw*.43,s*furl if active else -s*3),
                     (pull*.34,5*s,s*6))
            c.attack('limb_'+n,(-19 if active else -5,-s*16,10*s if active else 0),
                     ((12 if pull<70 else -22) if active else 4,13*s,-13*s if active else 3*s),
                     (5,-7*s,4*s))
            c.attack('rake_'+n,(23,-s*17,-s*22),(-17,s*23,s*11),(-24,7*s,-s*4))
            c.attack('crown_'+n,(9,-s*8,s*11),(-5,s*4,s*18 if high>32 else -s*9),(-7,s*11,s*4))
            c.attack('knee_'+n,(47 if active and name=='m1' else -wind*.34,turn*.11,-s*7),
                     (-bend*.54,-turn*.42,s*4),(-bend*.27,turn*.11,-s*2))
            c.attack('root_'+n,(wind*.27,0,6*s),(bend*.17,0,-s*6))
            for i in range(4):
                c.attack(n+'_twig_'+str(i),(41-i*4,-s*7,-s*(i-1)*5),
                         (-36+i*4,13*s,9*s*(i-1)),(-17+i*8,0,4*s))
            for j,b in enumerate(('bell_','outer_bell_','wrist_bell_')):
                f=s*(37 if high>32 else 24)
                c.rot(b+n,{0:ZERO,.35:(7,0,-f),.56:(-4,0,-f*.36),
                           .63+.026*j:(-22 if j==2 else 11,0,f*1.33),
                           .77+.023*j:(5,0,-f*.92),.91:(-2,0,f*.42),1:ZERO})
