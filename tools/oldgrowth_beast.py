"""Elder Bramblewalker. Root stilts, a bell tree and an oil lamp
sitting in a hollow between the ribs of the trunk."""
from giant_steps import plant
from beast_steps import matrix,apply
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset, backhand, add


def giant_elder():
    r=Rig('overhaul/giant_elder',{
        'peat':'150f16 2a161b 45221f 673627 945131',
        'oak':'321a1b 562e22 754232 915437 b57852',
        'bark':'422218 6b3924 965a38 b97f54 e2b074',
        'groove':'623b29 965938 b17549 d39a68 f2c08c',
        'dry':'795035 9e714e c89768 edbc87 f9d29e',
        'grain':'45241e 733d29 a7633e d29365 f6cb89',
        'mist':'927051 bfa47b e4c595 f2deaf fff0ca',
        'beard':'79513a b17c5a e0bc91 f5dcb2 fff2d3',
        'fern':'182016 283315 494f15 6f791f a2a538',
        'leaf':'273512 435213 747f17 9ba937 dbca39',
        'sage':'5b4c27 8e713d bda460 e7d686 f8eab4',
        'monument':'382b2e 543d37 765d4e 977962 c3a78b',
        'copper':'481d15 83311a c76221 f29433 ffc253',
        'gold':'7e390e b86914 ef992d ffc54b fff18e',
        'lamp':'ef6504 ff8f08 ffc324 ffea76 ffffd7',
        'stare':'63972a 95cd27 c7fc59 e4ff82 f0ffbe',
        'rune':'8f683c c09453 e9bd78 fdd496 ffeeae'
    },{'lamp':'glow','rune':'glow','stare':'eyes'})

    def leaf_clump(j,p,scale,lichen=0):
        for i,(x,y,z,w) in enumerate([(-1.74,.47,.2,2.29),(0,-.5,0,3.71),(2.34,.2,-.4,2.56),
                                      (-.5,1.24,1.1,2.71),(.6,.47,-1,2.16)]):
            stem=offset(p,x*scale,y*scale,z*scale)
            bevel(j,'leaf' if i%2==0 else 'fern',*stem,
                  w*scale,(1.57+i%2)*scale,2.92*scale,.25,rx=i*8,ry=7+i*23,rz=21-i*8)
            strip(j,'leaf',stem,offset(stem,x=(i-2)*1.13*scale,y=(1.83-i%2*3.41)*scale,z=-.47),
                  1.71*scale,1.11*scale,end=(.61,.48))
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
            bevel(b,'peat',*offset(p,y=-(k+.5)*h/n),.61+(k%2)*.26,h/n+.57,.93-(k%2)*.26,
                  .28,rz=(1 if k%2 else -1)*9)
        def rim(width,high):
            x,y,z=p
            return R(y-h+high,width,width,width*.29,x,z)
        bands(b,('peat','gold','copper','copper','gold','peat'),rim(3.67,-2.71),rim(3.82,-2.32),
              rim(3.71,-1.92),rim(3.11,-1.51),rim(2.41,.49),rim(1.21,1.09),rim(.91,1.31))
        bevel(b,'lamp',*offset(p,y=-1.19-h,z=-1.37),.54,.78,.34)
        bevel(b,'peat',*offset(p,y=-3.04-h),.81,1.09,.84)

    hips=r.root.joint('tangle',0,32.61,1)
    trunk=hips.joint('shrine',0,26,1)
    lantern=trunk.joint('lamp',0,39,-4)
    face=trunk.joint('oak',0,43,0)
    beard=face.joint('beard',0,45,-8)
    antlers=face.joint('branches',0,53,0)
    # Narrow braided bole. The frame opens beside the chapel and joins
    # immediately under the lamp, leaving air beneath both arms.
    bands(hips,'peat',R(30.65,5.83,5.74,1.41,0,1.47),
          R(35.24,7.93,6.01,1.74,0,1.05),R(38.83,6.13,6.04,1.94,0,.31))
    bands(trunk,('peat','oak','peat'),R(23.31,5.91,5.93,1.73,0,1),
          R(31.16,11.37,8.91,2.71,0,1.13),R(40.44,15.31,9.66,3.11,0,.44),
          R(46.17,9.11,10.31,2.73,0,.11))
    bevel(lantern,'peat',0,32.5,-4,6.14,7.59,4.63)
    bands(lantern,('copper','gold','copper','copper'),R(28.1,4.46,3.46,1.04,0,-5.47),
          R(29.21,6.64,4.86,1.41,0,-5.61),R(29.93,6.73,4.83,1.47,0,-5.64),
          R(35.65,5.16,3.96,1.23,0,-5.83),R(38.03,1.46,1.31,.31,0,-5.91))
    bevel(lantern,'peat',0,32.41,-7.03,4.51,5.11,2.33)
    bevel(lantern,'lamp',0,32.04,-7.19,3.29,3.66,2.34)
    bevel(lantern,'gold',0,30.21,-8.04,4.93,.51,1.23)
    taper(lantern,'lamp',(0,33.44,-6.87,1.81),(.47,35.54,-6.67,1.03),(.17,36.11,-6.61,.18))
    bands(face,'oak',R(41.29,6.84,5.18,1.53,0,-3.46),R(46.77,11.02,9.12,2.47,0,-3.84),
          R(52.76,9.71,8.66,2.39,0,-3.14),R(55.32,4.71,5.44,1.17,0,-1.79))
    taper(face,'groove',(0,54.61,-6.11,1.34,1.74),(0,49.31,-8.87,1.57,1.98),
          (0,45.74,-11.46,1.86,1.87))
    bevel(face,'dry',0,45.71,-11.21,1.93,1.47,1.47,.24,rx=11)
    bevel(face,'peat',0,43.37,-10.33,3.84,1.74,1.71)
    bevel(face,'dry',0,42.61,-10.69,2.76,.44,1.57)
    taper(beard,'beard',(0,42.78,-9.61,2.81,2.37),(0,37.11,-10.93,2.19,1.78),
          (.31,34.11,-10.09,.36,.47))
    for s,n in SIDES:
        bevel(lantern,'gold',s*2.33,32.47,-7.66,.51,5.83,.74)
        taper(lantern,'copper',(s*2.31,35.47,-7.63,.64),(0,37.46,-7.09,.41))
        bevel(lantern,'copper',s*1.19,32.31,-8.39,.34,4.31,.42)
        bevel(lantern,'gold',s*1.68,34.84,-8.21,.54,1.04,.51)
        # A window, not a flat mark on the chest.
        taper(trunk,'bark',(0,39.82,-5.23,1.71,2.32),(s*5.64,35.98,-6,1.69,2.41),
              (s*6.31,29.4,-5,1.89,2.04),(s*3.7,26.31,-5,1.46))
        taper(trunk,'peat',(s*3,25,-2,3.16,3.31),(s*7.61,30.23,-3,3.41,3.83),
              (s*7.44,37,-1,4.19,4.31),(s*11.77,41,2,4.42,5.31))
        taper(trunk,'oak',(s*1,24,-4,2.27,3.07),(s*6.47,26,-4.88,2.37,2.91),
              (s*10.36,35,-1,2.27,3.06),(s*6,43,2,2.11,3.17))
        taper(trunk,'groove',(s*2,23,-5.46,1.14),(s*3,26,-5.89,1.29),
              (s*8.24,28.66,-4.66,.94),(s*10,32,-3.21,.27))
        taper(hips,'oak',(s*5.17,29.61,-1,3.34),(-s*.91,34.61,-3,3.21),(-s*4.87,38.61,-4.7,2.36))
        # The darker socket sits behind an amber-green point. Separate
        # sideburns, brows and swept white roots leave the eyes open.
        taper(face,'bark',(s*3,43,-5,3.19),(s*6.36,46,-5.83,3.03),(s*8.16,50,1,1.06))
        bevel(face,'peat',s*2.71,47.83,-8.64,3.87,2.23,1.64,.21,rz=s*8)
        bevel(face,'stare',s*2.63,47.47,-9.44,1.17,.91,.84,.31,rx=-90,rz=-s*11)
        taper(face,'peat',(s*1.31,47.89,-9.84,.36),(s*3.73,48.03,-9.68,.44))
        taper(face,'oak',(s*3.83,45.81,-8.73,.93),(s*2.87,46.43,-9.63,.45),
              (s*1.73,46.74,-9.64,.24))
        taper(face,'beard',(s*.67,49.48,-10.07,1.57,2.07),(s*3.91,48.79,-9.66,1.69,2.37),
              (s*6.26,47.63,-8.39,.31,.44))
        taper(face,'mist',(s*1.23,49.74,-10.61,.84),(s*4.43,49.51,-9.37,1.04),
              (s*6.64,50.86,-7.23,.21))
        taper(face,'groove',(s*.79,51,-8.33,2.06),(s*3.17,54,-6,2.34),
              (s*6.46,56.47,-1.67,.34))
        taper(face,'grain',(s*.13,50.67,-8.69,1.23),(s*2.64,53.04,-7.94,.84),
              (s*5.69,57.11,-3.64,.14))
        taper(face,'oak',(s*1.81,50.31,-8.79,1.84),(s*4.54,52.71,-7.03,1.71),
              (s*9.33,53.91,-4.39,.36))
        taper(face,'groove',(s*4.61,48,-8.81,1.33,1.77),(s*5.37,44.67,-8.06,1.94,2.02),
              (s*7.43,41.33,-7.07,.21))
        taper(beard,'mist',(0,44.71,-11.39,1.36,1.69),(s*2.74,43.99,-11.68,1.53,1.93),
              (s*5.68,40.71,-10.51,.21))
        taper(beard,'beard',(s*1.21,44.11,-11.37,.78),(s*3.74,42.59,-11.58,.91),
              (s*4.76,39.43,-10.91,.27))
        for i in range(4):
            x=s*(.91+1.21*i)
            taper(beard,'dry' if i%2==0 else 'groove',(x,43.69,-9.33+i*.56,1.97,2.28),
                  (x-s*.41,39.23,-9.74+i*.47,1.73,1.93),
                  (x-s*.67,32.79+i*1.71,-9.47+i*.34,.37,.49))
            taper(beard,'beard',(x,42.43,-10.94+i*.57,1.18),(x+s*.41,38.14+i,-11.13+i*.76,.81),
                  (x+s*.54,34.64+i*1.35,-11.31+i*.51,.22))
            strip(beard,'mist',(x-s*.34,39.96,-11.17+i*.39),
                  (x+s*(.34-i*.41),33.43+i*1.46,-11.39+i*.47),.79,.87,end=(.23,.27))
            taper(face,'grain' if i%2 else 'oak',(s*4.27,48.67-i*.98,-6.51+i,1.01,1.63),
                  (s*6.73,47.51-i*1.29,-5.08+i,1.43,1.31),
                  (s*(8.61+i*.49),48.21-i*1.89,-3.34+i,.39,.41))
        # Two twisting legs. Each climbs around its own hollow centre.
        leg=hips.joint('knee_'+n,4.6*s,32.61,1)
        ankle=leg.joint('root_'+n,8.4*s,18.23,-1.64)
        toe=ankle.joint('roots_'+n,s*9.11,4.73,.21)
        taper(leg,'peat',(s*3.1,34.62,1,3.74,4.78),
              (s*7.31,27.51,-1,4.13,4.37),(s*8.4,18.03,-1.61,4.36,4.96))
        taper(leg,'bark',(s*3.47,34.13,-2,2.41),(s*4.91,29.17,-3.33,2.57),
              (s*9.64,26.34,-3.11,2.28),(s*5.77,18.14,-2.97,1.77))
        taper(leg,'oak',(s*5.21,32.61,1,2.17),(s*5.31,26.91,-3.7,1.83),
              (s*10.29,19.18,-2.83,2.11))
        taper(leg,'grain',(s*6.64,31.13,-2.46,.83),(s*8.41,28.31,-3.21,.97),
              (s*8.71,25.73,-4.11,.79),(s*5.41,19.23,-3.41,.27))
        taper(ankle,'oak',(s*8.47,19.17,-1.59,4.29,4.77),(s*7.1,12.41,.37,4.27,4.88),
              (s*9.21,4.11,.41,5.43,6.11))
        taper(ankle,'bark',(s*5.93,19.37,-2.91,1.94),(s*9.83,14.12,-3.11,2.39),
              (s*7.91,10.16,-2.78,2.03),(s*8.82,4.39,-1.83,2.66))
        taper(ankle,'peat',(s*10.27,18.37,-1.11,2.74),(s*8.41,12.41,2.39,3.04),
              (s*10.23,8.13,2.49,2.71),(s*11.17,3.03,-.57,1.43))
        taper(ankle,'fern',(s*6.33,19.69,-4.47,1.16),(s*10.34,15.57,-3.69,1.08),
              (s*10.74,8.33,.37,.46))
        leaf_clump(leg,(s*6.41,27.47,-3.83),.76,5.04)
        taper(leg,'fern',(s*2.67,35.41,-5.34,1.24),(s*4.61,31.57,-5.19,1.11),
              (s*9.21,28.44,-4.57,.55))
        taper(ankle,'leaf',(s*9.51,16.94,-3.14,1.26),(s*5.49,11.91,-4.09,1.23),
              (s*6.34,9.73,-4.29,1.01),(s*11.31,4.32,-3.17,.29))
        leaf_clump(ankle,(s*7.61,10.31,-3.91),.61,3.61)
        # Crooked buttress roots spread across the earth, with a heel
        # spur behind the ankle to brace the downward hammer stroke.
        for i in range(5):
            x=s*(i-2)
            taper(toe,'bark' if i%2 else 'oak',(s*9.11+x,5.73,-.67,2.67,2.91),
                  (s*9.11+x*1.87,3.66,-2.76,2.23,2.28),
                  (s*9.11+x*2.87,1.46,-6.86+abs(x)*1.31,1.21,1.43),
                  (s*9.11+x*3.86,.36,-9.21+abs(x)*1.91,.41,.53))
        taper(toe,'peat',(s*9.31,5.67,1,2.76),(s*10.83,1.54,6.35,1.36),
              (s*13.11,.46,8.46,.54))
        taper(toe,'oak',(s*7.71,4.31,.83,2.21),(s*5.87,1.74,3.54,1.13),
              (s*4.91,.43,6.21,.44))
        # Forked rake-hands. Loose vines trail in the opposite phase.
        limb=trunk.joint('bough_'+n,s*11,40,0)
        elbow=limb.joint('limb_'+n,s*21,25,1)
        wrist=elbow.joint('rake_'+n,s*26,6.37,-3)
        taper(limb,'oak',(8*s,41,0,4.87),(17*s,37,-1,4.67),(21*s,25,1,4.11))
        taper(limb,'bark',(12*s,41,-2,3.23),(16*s,33,-2.62,2.93),(21*s,26,1,2.71))
        taper(limb,'peat',(12*s,37,-2,2.11),(19*s,34,-2.33,2.51),(20*s,25,-1,1.98))
        taper(limb,'grain',(10*s,38,-2.61,.91),(15*s,34,-4.03,1.13),
              (18*s,30,-3.19,.78),(20*s,25,-1.67,.24))
        taper(elbow,'peat',(21*s,26,1,4.49),(24*s,17,-2,4.47),(26*s,6.17,-3,3.71))
        taper(elbow,'bark',(22*s,27,-2,2.01),(20*s,19,-3,2.76),
              (27*s,10,-5,2.34),(25*s,5.14,-4.2,1.37))
        taper(elbow,'oak',(21*s,26,2,2.17),(26*s,20,-1,2.69),
              (23*s,14,-5,2.17),(27*s,5.73,-2,2.04))
        taper(elbow,'leaf',(21*s,26,-1,1.43),(24*s,22,-4.62,1.16),
              (25*s,17,-4.37,1.27),(27*s,14,-2,.61))
        taper(elbow,'groove',(23*s,22,-2,.97),(25*s,18,-4.23,1.01),
              (24*s,14,-5.71,.83),(26*s,8.51,-5.43,.29))
        taper(wrist,'oak',(s*26.71,8.41,-3.33,3.44,3.63),
              (s*26,4.11,-3.67,4.83,3.68),(s*25.37,2.11,-4.39,3.91,3.41))
        for i in range(4):
            x=s*(i-1.46)
            finger=wrist.joint(n+'_twig_'+str(i),26*s+x,4.31,-4)
            drift=(.33,-1.47,.81,1.33)[i]*s
            taper(finger,'bark' if i%2 else 'oak',(26*s+x,5.44,-4,2.11,2.29),
                  (26*s+x*2.88,1.16,-5.47,1.71,1.91),
                  (26*s+x*3.61+drift,-2.81,-6.31,1.52,1.71),
                  (25*s+x*3.81,-6.14+abs(x),-8.31,1.24,1.37),
                  (24*s+x*3.21,-8.34+abs(x)*.66,-8.83,.39,.57))
        taper(wrist,'oak',(s*24.61,7.31,-4,1.81),(s*20.41,2.11,-5.66,1.43),
              (s*20.83,-2.34,-7.11,.43))
        # Paired weathered stones, each with a bifurcated inlaid rune.
        bevel(limb,'oak',s*13.61,40.13,-2.44,6.61,8.44,4.01,.26,rx=11,rz=s*21)
        # Carved pictogram pressed into a separate stone cap. The fork
        # grows from a curved root and follows the slope of the stone.
        p=(s*13.61,40.91,-3.54)
        bands(limb,'monument',
              R(36.81,6.64,4.11,.93,p[0],p[2]),R(42.98,6.43,4.01,.97,p[0],p[2]),
              R(45.11,3.71,3.54,.81,p[0],p[2]),rz=s*21,rx=11,pivot=p)
        def carved(x,y):
            return add(p,apply(matrix((11,0,s*21)),(s*x,y,-2.07)))
        for line in [[(.13,2.76),(-1.03,1.83),(-1.21,.44),(-.71,-.41),(.46,-.33),
                      (1.31,.61),(1.01,1.79),(.13,2.76)],[(.17,2.41),(.37,-.73),(-.43,-2.97)],
                     [(-1.52,-1.16),(.26,-1.44),(1.76,-1.13)]]:
            taper(limb,'rune',*[(*carved(x,y),.31,.39) for x,y in line])
        leaf_clump(limb,(s*9.61,39.41,-5.31),.84,8.13)
        leaf_clump(limb,(s*12.01,36.37,-5.11),.76,5.26)
        leaf_clump(limb,(s*17.78,39,-3),.89,4.71)
        leaf_clump(elbow,(s*22.22,24.43,-4.56),1.06,9.14)
        leaf_clump(elbow,(s*25.89,13.04,-3.46),.81,5.63)
        for k in range(3):
            x=s*(21.24+1.31*k)
            y=24.21-1.01*k
            taper(elbow,'beard' if k==1 else 'sage',(x,y,-5.11,1.13),
                  (x+s*.71,y-2.31,-5.64,.86),(x+s*1.66,y-6.14-k,-5.33,.64),
                  (x+s*1.84,y-7.17-k,-5.17,.24))
        taper(elbow,'sage',(s*24.76,21.91,-4.77,.91),
              (s*21.47,17.91,-4.97,.71),(s*24.71,15.71,-5.51,.46))
        taper(elbow,'oak',(s*22.37,23.41,1,1.71),(s*16.77,22.47,2,.81))
        bell(elbow,'wrist_bell_'+n,(s*16.77,22.47,2),6.41)
        # Silhouette of a pollarded tree against the sky.
        crown=antlers.joint('crown_'+n,s*5,53,1)
        def branch(points,w,mat='oak'):
            taper(crown,mat,*[(s*x,y+(2.18 if s==1 and x>12 else 0),z,w*(1-.49*i/len(points)))
                               for i,(x,y,z) in enumerate(points)])
        branch([(3,51,1),(11,56,3),(16,57,4),(21,54,2),(24,54,2)],2.83)
        branch([(7,53,3),(12,58,3),(12,62,4),(16,65,4)],1.62,'bark')
        branch([(21,54,2),(27,58,0),(31,58,-1)],1.89)
        branch([(14,57,4),(18,62,1),(21,62,0)],1.43)
        branch([(5,49,1),(14,46,-1),(19,49,-3),(26,47,-1),(31,51,1)],2.12,'peat')
        branch([(17,48,-1),(20,49,-3),(23,52,-6),(27,51,-7)],1.39,'bark')
        branch([(8,55,0),(6,60,-2),(1,62,-1),(3 if s==1 else 1,65,-3)],1.63)
        branch([(4,58,1),(9,62,-2),(8,64,-2)],1.05,'bark')
        branch([(13,46,0),(20,44,1),(25,45,1),(28,44,2),(32,41,0)],1.39)
        branch([(15,46,1),(21,45,-.31),(22,42,1),(26,41,1)],1.16,'bark')
        branch([(17,57,1),(23,60,1),(24,63,1),(23,65,-.47)],1.08,'bark')
        branch([(26,58,1),(27,55,-1),(31,54,-1),(33,50,-3)],1.16)
        branch([(8,54,1),(12,53,1),(16,51,-1),(17,48,-1)],1.27,'peat')
        branch([(24,47,-1),(24,50,1),(21,53,2)],.99,'bark')
        branch([(4,55,1),(3.21,58,-1),(2,60,-1),(-1 if s>0 else 4,62,-2)],1.13,'grain')
        extra=2.18 if s==1 else 0
        bell(crown,'bell_'+n,(27*s,58+extra,0),3.21 if s<0 else 6.11)
        bell(crown,'outer_bell_'+n,(32*s,41+extra,0),6.11)
        for x,y,z,w,d in [(6,59,-2,.69,0),(16,65,4,.84,0),(21,62,0,.81,0),(31,58,-1,1.04,0),
                          (17,55,2,.91,6),(26,47,-2,.86,6),(33,50,-3,.79,0),(14,45,0,.84,3),
                          (11,57,3,.67,9),(30,44,2,.96,0),(23,65,-1,.61,0),(22,60,2,.73,0),
                          (25,42,1,.63,5),(4,55,-2,.63,0)]:
            leaf_clump(crown,(s*x,y+(extra if x>12 else 0),z),w,d)
    face.translate(.83,1.61,-.47)
    lantern.translate(-.57,-.71,0)
    trunk.translate(0,10.61,0)
    old_growth(r)
    for name,c in r.clips.items():
        for s,n in SIDES:
            plant(c,name.split('.')[-1],('knee_'+n,'root_'+n,'roots_'+n),
                  ('bough_'+n,'limb_'+n,'rake_'+n),[n+'_twig_'+str(i) for i in range(4)])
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
            c.sway('crown_'+n,(3.25,-4,3*s),d+.32)
            for i in range(4):
                c.sway(n+'_twig_'+str(i),(7,-4,3*s),d-.33-i*.05)
            for j in ('outer_bell_','bell_','wrist_bell_'):
                c.sway(j+n,(8,0,s*11),d+(.21 if j=='bell_' else .51),cycles=2)
    # Unlike the colossus, these motions uncoil from the ends of the
    # branches. The lantern and bells hang through the recoil.
    movements={
        'cast':(-4,9,0,0,11,39,21,0),'open':(8,-18,0,3,6,2,3,4),
        'die':(11,-28,-1,16,53,-12,6,14),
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
        depth=-6 if dead else -4.16 if name in ('m4','m8','m9','m27') else -1
        c.attack('root',(0,0,2),(0,depth,-2),(0,-8 if dead else .2,0),move=True)
        c.attack('tangle',(wind*.31,-turn*.42,side*2.52),(bend*.46,turn*.41,13 if dead else -side*7),
                 (bend*.31,turn*.11,15 if dead else side*3))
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
            for i in range(4):
                c.attack(n+'_twig_'+str(i),(41-i*4,-s*7,-s*(i-1)*5),
                         (-36+i*4,13*s,9*s*(i-1)),(-17+i*8,0,4*s))
            for j,b in enumerate(('bell_','outer_bell_','wrist_bell_')):
                f=s*(37 if high>32 else 24)
                c.rot(b+n,{0:ZERO,.35:(7,0,-f),.56:(-4,0,-f*.36),
                           .63+.026*j:(-22 if j==2 else 11,0,f*1.33),
                           .77+.023*j:(5,0,-f*.92),.91:(-2,0,f*.42),1:ZERO})
