"""Elder Bramblewalker. Root stilts, a bell tree and an oil lamp
sitting in a hollow between the ribs of the trunk."""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig,SIDES,ZERO,offset,backhand


def giant_elder():
    r=Rig('overhaul/giant_elder',{
        'peat':'150f16 2a161b 45221f 673627 945131',
        'oak':'321a1b 562e22 754232 915437 b57852',
        'bark':'422218 6b3924 965a38 b97f54 e2b074',
        'groove':'623b29 965938 b17549 d39a68 f2c08c',
        'dry':'795035 9e714e c89768 edbc87 f9d29e',
        'beard':'8d5d3a b68057 dcb384 f8d799 ffe7bb',
        'fern':'182016 283315 494f15 6f791f a2a538',
        'leaf':'273512 435213 747f17 9ba937 dbca39',
        'sage':'434620 72712a 9e9943 d0c367 f6dd96',
        'monument':'322529 493231 6f5244 96785e c29c76',
        'copper':'481d15 83311a c76221 f29433 ffc253',
        'gold':'7e390e b86914 ef992d ffc54b fff18e',
        'lamp':'ef6504 ff8f08 ffc324 ffea76 ffffd7',
        'stare':'5d981b 8bc52f b5df52 e2fc87 f7ffb6',
        'rune':'93802b c6b344 e2cb76 fee197 fff9bc'
    },{'lamp':'glow','rune':'glow','stare':'eyes'})

    def leaf_clump(j,p,scale,lichen=0):
        for i,(x,y,z,w) in enumerate([(-1.74,.47,.2,2.29),(0,-.5,0,3.71),(2.34,.2,-.4,2.56),
                                      (-.5,1.24,1.1,2.71),(.6,.47,-1,2.16)]):
            stem=offset(p,x*scale,y*scale,z*scale)
            bevel(j,'leaf' if i%2==0 else 'fern',*stem,
                  w*scale,(1.57+i%2)*scale,2.92*scale,.25,rx=i*8,ry=7+i*23,rz=21-i*8)
            strip(j,'leaf',stem,offset(stem,x=(i-2)*.91*scale,y=(1.83-i%2*3.41)*scale,z=-.47),
                  1.72*scale,1.23*scale,end=(.24,.27))
        if lichen:
            for i in range(3):
                u=offset(p,(i-1)*1.04,-.77,-.61)
                v=offset(u,.33-i*.34,-lichen*(1-i*.19),.16)
                taper(j,'sage' if i!=1 else 'dry',(*u,1.13),
                      (*offset(v,y=lichen*.41),.81),(*v,.17))

    def bell(j,name,p,h):
        b=j.joint(name,*p)
        n=max(2,round(h/1.3))
        for k in range(n):
            bevel(b,'peat',*offset(p,y=-(k+.5)*h/n),.46+(k%2)*.29,h/n+.47,.77-(k%2)*.24)
        def rim(width,high):
            x,y,z=p
            return R(y-h+high,width,width,width*.29,x,z)
        bands(b,('peat','gold','copper','copper','gold'),rim(3.42,-2.71),rim(3.58,-2.32),
              rim(3.51,-1.92),rim(2.91,-1.51),rim(2.27,.52),rim(.81,1.19))
        bevel(b,'lamp',*offset(p,y=-1.19-h,z=-1.37),.54,.78,.34)
        bevel(b,'peat',*offset(p,y=-3.04-h),.81,1.09,.84)

    hips=r.root.joint('tangle',0,22,1)
    trunk=hips.joint('shrine',0,26,1)
    lantern=trunk.joint('lamp',0,39,-4)
    face=trunk.joint('oak',0,43,0)
    beard=face.joint('beard',0,45,-8)
    antlers=face.joint('branches',0,53,0)
    # Narrow braided bole. The frame opens beside the chapel and joins
    # immediately under the lamp, leaving air beneath both arms.
    bands(hips,'peat',R(20.04,6.73,6.44,1.51,0,1.47),
          R(24.63,8.42,6.31,1.81,0,1.05),R(28.22,6.43,6.41,1.96,0,.31))
    bands(trunk,('peat','oak','peat'),R(23.31,6.71,6.51,1.93,0,1),
          R(31.16,12.07,9.23,2.71,0,1.13),R(40.44,17.61,10.04,3.19,0,.44),
          R(46.17,9.11,10.31,2.73,0,.11))
    bevel(lantern,'peat',0,32.5,-4,6.14,7.59,4.63)
    bands(lantern,('copper','gold','copper','copper'),R(28.1,4.46,3.46,1.04,0,-5.47),
          R(29.21,6.64,4.86,1.41,0,-5.61),R(29.93,6.73,4.83,1.47,0,-5.64),
          R(35.65,5.16,3.96,1.23,0,-5.83),R(38.03,1.46,1.31,.31,0,-5.91))
    bevel(lantern,'lamp',0,32.31,-7.19,3.51,4.19,2.23)
    taper(lantern,'lamp',(0,33.44,-6.87,1.81),(.47,35.54,-6.67,1.03),(.17,36.11,-6.61,.18))
    bands(face,'oak',R(41.29,6.84,5.18,1.53,0,-3.46),R(46.77,11.02,9.12,2.47,0,-3.84),
          R(52.76,9.71,8.66,2.39,0,-3.14),R(55.32,4.71,5.44,1.17,0,-1.79))
    taper(face,'groove',(0,54.61,-6.11,1.34,1.74),(0,49.31,-8.87,1.57,1.98),
          (0,45.74,-11.46,1.86,1.87))
    bevel(face,'dry',0,45.71,-11.21,1.93,1.47,1.47,.24,rx=11)
    bevel(face,'peat',0,43.37,-9.06,3.21,2.21,2.73)
    taper(beard,'beard',(0,42.78,-9.61,2.81,2.37),(0,37.11,-10.93,2.19,1.78),
          (.31,34.11,-10.09,.36,.47))
    for s,n in SIDES:
        bevel(lantern,'gold',s*2.33,32.47,-7.66,.51,5.83,.74)
        taper(lantern,'copper',(s*2.31,35.47,-7.63,.64),(0,37.46,-7.09,.41))
        bevel(lantern,'copper',s*1.43,32.31,-8.26,.28,4.31,.37)
        # A window, not a flat mark on the chest.
        taper(trunk,'bark',(0,39.82,-5.23,1.71,2.32),(s*5.64,35.98,-6,1.69,2.41),
              (s*6.31,29.4,-5,1.89,2.04),(s*3.7,26.31,-5,1.46))
        taper(trunk,'peat',(s*3,25,-2,3.16,3.31),(s*7.61,30.23,-3,3.41,3.83),
              (s*7.44,37,-1,4.19,4.31),(s*11.77,41,2,4.42,5.31))
        taper(trunk,'oak',(s*1,24,-4,2.27,3.07),(s*6.47,26,-4.88,2.37,2.91),
              (s*10.36,35,-1,2.27,3.06),(s*6,43,2,2.11,3.17))
        taper(trunk,'groove',(s*2,23,-5.46,1.14),(s*3,26,-5.89,1.29),
              (s*8.24,28.66,-4.66,.94),(s*10,32,-3.21,.27))
        taper(hips,'oak',(s*6,19,-1,3.46),(-s*1,24,-3,3.51),(-s*5,28,-4.7,2.46))
        # The darker socket sits behind an amber-green point. Separate
        # sideburns, brows and swept white roots leave the eyes open.
        taper(face,'bark',(s*3,43,-5,3.19),(s*6.36,46,-5.83,3.03),(s*8.16,50,1,1.06))
        bevel(face,'peat',s*2.71,47.83,-8.64,3.87,2.23,1.64,.21,rz=s*8)
        bevel(face,'stare',s*2.61,47.67,-9.47,1.31,.93,.96,.29,rx=-90,rz=s*7)
        taper(face,'peat',(s*1.47,47.94,-9.91,.28),(s*3.43,48.31,-9.73,.39))
        taper(face,'oak',(s*3.83,45.81,-8.73,.93),(s*2.87,46.43,-9.63,.45),
              (s*1.73,46.74,-9.64,.24))
        taper(face,'beard',(s*.67,49.71,-10.07,1.79,2.17),(s*3.91,49.41,-9.66,1.83,2.43),
              (s*6.11,48.23,-8.39,.31,.44))
        taper(face,'dry',(s*1.23,50.23,-10.61,.84),(s*4.43,50.01,-9.37,1.01),
              (s*6.64,50.86,-7.23,.21))
        taper(face,'groove',(s*.79,51,-8.33,2.06),(s*3.17,54,-6,2.34),
              (s*6.46,56.47,-1.67,.34))
        taper(face,'groove',(s*4.61,48,-8.81,1.33,1.77),(s*5.37,44.67,-8.06,1.94,2.02),
              (s*7.43,41.33,-7.07,.21))
        taper(beard,'beard',(0,44.88,-11.13,1.46,1.66),(s*2.72,44.19,-11.37,1.53,1.86),
              (s*5.68,40.14,-10.34,.23))
        for i in range(3):
            x=s*(1.07+1.34*i)
            taper(beard,'dry' if i%2==0 else 'groove',(x,43.69,-9.33+i*.56,1.97,2.28),
                  (x-s*.41,39.23,-9.74+i*.47,1.73,1.93),
                  (x-s*.67,34.69+i*1.71,-9.43+i*.34,.31,.43))
            taper(beard,'beard',(x,42.43,-10.94+i*.57,1.18),(x+s*.41,38.14+i,-11.13+i*.76,.81),
                  (x+s*.54,35.86+i*1.28,-11.31+i*.51,.16))
        # Two twisting legs. Each climbs around its own hollow centre.
        leg=hips.joint('knee_'+n,5*s,22,1)
        ankle=leg.joint('root_'+n,9*s,11,1)
        toe=ankle.joint('roots_'+n,s*10,4,0)
        taper(leg,'peat',(s*4,24,1,4.39,5.13),(s*9.29,17,-1,4.63,4.97),(s*9,11,1,4.83,5.11))
        taper(leg,'bark',(s*3,24,-2,2.56),(s*11.19,18,-3,2.78),(s*5.92,12,-1.88,1.93))
        taper(leg,'oak',(s*6,22,1,2.33),(s*6,17,-3.9,2.01),(s*11,11.72,-1,2.14))
        taper(ankle,'oak',(s*9,12,0,4.27,5.11),(s*7,8,1,4.76,5.13),(s*10,3,0,5.57,6.19))
        taper(ankle,'bark',(s*6,13,-1.86,1.98),(s*9,9,-2.67,2.42),(s*8.46,4,-1.87,2.76))
        taper(ankle,'peat',(s*11,12,1,2.86),(s*10,6,3,3.23),(s*12,2,-1,1.53))
        taper(ankle,'fern',(s*7,13,-3.42,1.27),(s*10.32,10,-3.08,1.11),(s*11,5,.34,.41))
        leaf_clump(leg,(s*7.5,18,-3.69),.76,3.54)
        taper(leg,'fern',(s*2.67,25.41,-5.42,1.26),(s*4.61,22.57,-5.43,.99),
              (s*9.21,19.77,-5.04,.57))
        taper(ankle,'leaf',(s*9.51,11.44,-3.07,1.19),(s*5.71,8.21,-3.76,1.11),
              (s*6.46,6.03,-4.33,.97),(s*11.57,3.41,-3.36,.27))
        for i in range(5):
            x=s*(i-2)
            taper(toe,'bark' if i%2 else 'oak',(s*10+x,5,-1,2.41,2.67),
                  (s*10+x*2.17,2.86,-3,2.04,2.19),
                  (s*10+x*3.16,1.16,-7.77+abs(x)*1.61,1.19,1.36),
                  (s*10+x*3.74,.11,-9.11+abs(x)*1.74,.34,.68))
        taper(toe,'peat',(s*10,4,1,2.77),(s*12,1,7,1.34),(s*14,.37,8.21,.49))
        # Forked rake-hands. Loose vines trail in the opposite phase.
        limb=trunk.joint('bough_'+n,s*11,40,0)
        elbow=limb.joint('limb_'+n,s*21,28,1)
        wrist=elbow.joint('rake_'+n,s*26,13,-3)
        taper(limb,'oak',(8*s,41,0,4.91),(17*s,38,-1,5.11),(21*s,28,1,4.26))
        taper(limb,'bark',(12*s,41,-2,3.31),(16*s,34,-2.62,3.17),(21*s,30,1,2.93))
        taper(limb,'peat',(12*s,37,-2,2.17),(19*s,35,-2.33,2.61),(20*s,28,-1,2.11))
        taper(elbow,'peat',(21*s,29,1,4.53),(25*s,22,-2,4.73),(26*s,13,-3,4.01))
        taper(elbow,'bark',(22*s,30,-2,2.16),(20*s,23,-3,2.91),
              (27*s,15,-5,2.53),(25*s,12,-4.2,1.37))
        taper(elbow,'oak',(21*s,29,2,2.37),(26*s,24,-1,2.61),
              (23*s,18,-5,2.39),(27*s,12,-2,2.13))
        taper(elbow,'leaf',(21*s,29,-1,1.51),(24*s,26,-4.62,1.24),
              (25*s,21,-4.37,1.31),(27*s,19,-2,.57))
        bevel(wrist,'oak',s*26,12,-3.5,5.17,4.47,4.17,.29,rz=-s*14)
        for i in range(4):
            x=s*(i-1.39)
            finger=wrist.joint(n+'_twig_'+str(i),26*s+x,12,-4)
            taper(finger,'bark' if i%2 else 'oak',(26*s+x,13,-4,2.23,2.43),
                  (26*s+x*3.33,7.63,-6,1.86,2.04),(26*s+x*3.66,2.36+abs(x),-8.64,1.37),
                  (25*s+x*3.37,.36+abs(x)*.31,-8.61,.44,.61))
        taper(wrist,'oak',(s*24.61,14,-4,1.87),(s*20.43,10.42,-5.67,1.47),
              (s*20.31,6.17,-7.74,.38))
        # Paired weathered stones, each with a bifurcated inlaid rune.
        bevel(limb,'monument',s*13.61,40.91,-3.54,6.51,8.36,4.29,.28,rx=14,rz=s*22)
        taper(limb,'rune',(s*14.3,43.18,-5.44,.33),(s*12.11,41.66,-5.88,.41),
              (s*12.51,40.31,-6.37,.34),(s*13.56,39.35,-6.42,.37),
              (s*15.7,41.16,-6.02,.36),(s*14.3,43.18,-5.44,.29))
        taper(limb,'rune',(s*14.5,43.11,-5.47,.31),(s*13.63,39.58,-6.39,.47),
              (s*12.74,37.63,-6.55,.18))
        taper(limb,'rune',(s*12.09,39.91,-6.34,.31),(s*15.04,39.18,-6.71,.37))
        leaf_clump(limb,(s*10.22,38,-5),.91,7.13)
        leaf_clump(limb,(s*17.78,39,-3),.89,4.71)
        leaf_clump(elbow,(s*22.22,28,-4.56),1.06,8.14)
        leaf_clump(elbow,(s*26.34,18,-3.46),.81,4.63)
        for k in range(3):
            x=s*(21.24+1.31*k)
            y=27.81-1.01*k
            taper(elbow,'beard' if k==1 else 'sage',(x,y,-5.11,1.13),
                  (x+s*.71,y-2.31,-5.64,.86),(x+s*1.66,y-6.14-k,-5.33,.64),
                  (x+s*1.84,y-7.17-k,-5.17,.24))
        taper(elbow,'sage',(s*24.76,25.91,-4.77,.91),
              (s*21.47,22.91,-4.97,.71),(s*24.71,20.71,-5.51,.46))
        taper(elbow,'oak',(s*23,27,1,1.71),(s*17.44,26,2,.81))
        bell(elbow,'wrist_bell_'+n,(s*17.6,26,2),4)
        # Silhouette of a pollarded tree against the sky.
        crown=antlers.joint('crown_'+n,s*5,53,1)
        def branch(points,w,mat='oak'):
            taper(crown,mat,*[(s*x,y+(2.18 if s==1 and x>12 else 0),z,w*(1-.49*i/len(points)))
                               for i,(x,y,z) in enumerate(points)])
        branch([(3,51,1),(11,56,3),(16,57,4),(21,54,2),(24,54,2)],3.41)
        branch([(7,53,3),(12,58,3),(12,62,4),(16,65,4)],1.62,'bark')
        branch([(21,54,2),(27,58,0),(31,58,-1)],1.89)
        branch([(14,57,4),(18,62,1),(21,62,0)],1.43)
        branch([(5,49,1),(14,46,-1),(19,49,-3),(26,47,-1),(31,51,1)],2.12,'peat')
        branch([(17,48,-1),(20,49,-3),(23,52,-6),(27,51,-7)],1.39,'bark')
        branch([(8,55,0),(6,60,-2),(1,62,-1),(3 if s==1 else 1,65,-3)],1.63)
        branch([(4,58,1),(9,62,-2),(8,64,-2)],1.05,'bark')
        branch([(13,46,0),(20,44,1),(28,44,2),(32,41,0)],1.51)
        extra=2.18 if s==1 else 0
        bell(crown,'bell_'+n,(27*s,58+extra,0),3.71 if s<0 else 5.67)
        bell(crown,'outer_bell_'+n,(32*s,41+extra,0),6.57)
        for x,y,z,w,d in [(5,60,-2,.75,0),(16,65,4,1,0),(20,62,0,.94,0),(31,58,-1,1.18,0),
                           (17,55,2,1.21,6),(27,47,-2,.92,6),(30,52,1,1.09,0),(14,45,0,.85,3),(11,57,3,.74,9),(30,44,2,.83,0)]:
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
