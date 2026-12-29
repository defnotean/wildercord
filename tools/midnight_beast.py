"""The Star-Eater's body is a mouth. Five hinged cusps, a second
ring of teeth and a suspended pupil fold independently of its shield."""
from math import radians, sin, cos
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, arc, offset, vector
from beast_steps import scale


def star_eater():
    r=Rig('overhaul/star_eater',{
        'void':'02020d 04020e 080413 11061b 1f0c24',
        'carbon':'090315 150821 281034 422052 634488',
        'jasper':'170920 36123d 561955 792a7c b84a9e',
        'wine':'17050e 300719 501731 8c2346 c44161',
        'violet':'241139 371750 552679 773799 9f57bd',
        'garnet':'330b22 600e36 902062 c43685 f575ab',
        'tooth':'966354 b5816f d89e8f efbea3 fbdab8',
        'pearl':'af7d68 d99a89 f7c4af ffdfbd fff5d6',
        'flare':'c60953 f31c82 ff65a6',
        'rose':'d70749 ff3282 ff9dce',
        'white':'fe7ac5 ffbaa9 fff1ce',
    },{'flare':'glow','rose':'eyes','white':'eyes'})
    cy=29.71
    body=r.joint('singularity',0,cy,0)
    keel(body,'carbon',(11.13,0,cy,10.98,10.98,.28),(3,0,cy,23.14,23.14,.29),
         (-4.11,0,cy,20.17,20.17,.29))
    keel(body,'void',(-1.21,0,cy,21.04,21.04,.29),(-6.16,0,cy,18.71,18.71,.29))
    body.hoop('wine',0,cy,-4.42,10.31,3.74,5.13,20)
    palate=body.joint('inner_ring',0,cy,-6)
    # Alternate the roots and lengths of the lower-ranked teeth.
    # A third row of dark barbs retreats into the well behind them.
    for i in range(35):
        a=90+(i+.24)*360/35
        fold=cos(radians((a-90)*5))
        drift=1.77*sin(radians(a*5))
        p=arc(0,cy,9.49+fold*1.16,a,-7.31)
        q=arc(0,cy,7.77+fold*1.16+((i+1)%3)*.23,a+drift,-8.36)
        strip(palate,'tooth',p,q,1.47,1.31,end=(.37,.41))
        strip(palate,'wine',arc(0,cy,8.71+fold*1.16,a+5,-7.04),
              arc(0,cy,5.31+fold*.51+(i%4)*.24,a+8.1,-7.4),1.21,1.31,end=(.17,.23))
    pupil=body.joint('pupil',0,cy,-6.3)
    for size,thick,z,mat in [(3.91,1.21,-5.93,'wine'),(3.13,1.14,-6.76,'garnet'),
                             (2.33,.85,-7.63,'rose')]:
        bevel(pupil,mat,0,cy,z,size*.94,thick,size,.29,rx=-90)
    bands(pupil,'void',R(cy-1.76,.13,.39,.04,0,-8.23),R(cy,.74,.88,.13,0,-8.24),
          R(cy+1.71,.11,.32,.03,0,-8.17))
    bevel(pupil,'white',.63,cy+.47,-8.67,.26,.41,.38)
    for i in range(5):
        a=90+72*i
        def pos(rad,side,z):
            return arc(*arc(0,cy,rad,a)[:2],side,a+90,z)
        lip=body.joint(f'jaw{i}',*pos(10,0,2))
        tip=lip.joint(f'cusp{i}',*pos(17,0,0))
        # Each arm starts in its own pair of raised sockets. The jewel
        # and the forked seam are distinct solids on the outer hinge.
        def crystal(bone,ink,*levels):
            rings=[R(cy+rad,w,d,min(w,d)*.22,-x,z) for rad,x,z,w,d in levels]
            bands(bone,ink,*rings,rz=a-90,pivot=(0,cy,0))
        crystal(lip,('wine','carbon'),(8.77,0,-.21,12.83,11.74),
                (12.57,0,.23,17.73,16.87),(18.44,0,.73,13.21,13.63))
        crystal(tip,('carbon','jasper','violet'),(16.12,0,.41,15.71,13.88),
                (21.24,0,.91,11.01,11.71),(27.04,0,.66,5.74,8.26),(33.34,0,.19,.12,.21))
        for s in (-1,1):
            def spike(bone,ink,*stations):
                taper(bone,ink,*[(*pos(x,s*y,z),w,d) for x,y,z,w,d in stations])
            spike(lip,'wine',(8.86,7.11,-6.83,2.67,4.14),(13.37,4.57,-7.73,3.19,4.69),
                  (16.97,.06,-7.6,3.11,4.67))
            spike(lip,'garnet',(9.97,7.18,-8.59,1.43,2.81),(18.07,.03,-8.32,2.29,2.73))
            spike(lip,'flare',(9.97,7.18,-10.08,.33,.49),(18.27,.06,-9.74,.67,.52))
            spike(tip,'violet',(16.39,7.58,-4.31,2.16,3.63),(22.71,4.41,-5.27,2.33,2.67),
                  (29.41,1.56,-3.43,.41,.67))
            spike(tip,'jasper',(18.11,5.45,-5.61,2.71,3.11),(25.86,2.47,-5.08,1.98,2.07),
                  (32.71,.11,-1.07,.18,.27))
            for k in range(4):
                x=12.87+k*3.67
                y=6.57-k*1.29
                z=-3.77+k*.51
                crystal(tip if k else lip,('carbon','violet'),(x,s*y,z,4.17,6.23),
                        (x+2.89,s*(y+.32),z-.44,3.49,5.96),(x+6.19,s*(y-.81),z-.39,.28,.43))
                # The outer edge breaks into overlapping mineral plates.
                if k<3:
                    crystal(tip if k else lip,('carbon','violet'),
                            (x-1.14,s*(y+.71),2.34,3.44,5.97),
                            (x+1.19,s*(y+1.93),1.31,3.73,5.41),
                            (x+4.81,s*(y+1.79),.81,.31,.44))
        taper(tip,'garnet',(*pos(16.36,0,-7.72),2.64),(*pos(24.38,0,-5.81),2.31),
              (*pos(32.62,0,-2.21),.21))
        taper(tip,'flare',(*pos(17.24,0,-9.43),.71),(*pos(24.09,0,-7.87),.61),
              (*pos(32.13,0,-3.43),.17))
        for j in range(-3,4):
            side=1.97*j
            reach=16.11-abs(side)*1.07
            length=(4.74,3.01,2.54,1.57)[abs(j)]
            bite=radians(j*11.3)
            root=pos(reach,side,-9.64)
            mid=pos(reach-length*.37,side-length*sin(bite)*.14,-10.21)
            end=pos(reach-length,side-length*sin(bite)*.53,-11.03)
            taper(lip,('tooth','pearl') if j%2==0 else ('tooth','tooth'),
                  (*root,1.89,2.26),(*mid,1.73,1.97),(*end,.23,.43))
        # Each of the five main shield satellites carries a second chip.
        g=a+36
        g+=(4,-7,-11,7,-4)[i]
        p=arc(0,cy,(26.71,27.41,23.21,27.41,26.71)[i],g,1.76)
        shield=body.joint(f'guard{i}',*p)
        # Split amethyst shards orbit point-first rather than as cubes.
        h=radians(g+(-26,47,36,-41,16)[i])
        p0,p1,p2=[offset(p,k*cos(h),k*sin(h),0) for k in (-4.07,.13,4.14)]
        taper(shield,('carbon','violet'),(*p0,.23,.41),(*p1,3.86,3.69),(*p2,.17,.29))
        taper(shield,'garnet',(*offset(p0,z=-.19),.24),(*offset(p1,z=-1.94),.91),
              (*offset(p2,z=-.23),.17))
        bevel(shield,'flare',*offset(p,z=-2.11),1.07,1.39,.51,.22,rz=g+23)
        q=arc(0,cy,22.53 if i==2 else 26.13,g+(11 if i!=2 else 20),-.34)
        taper(shield,('jasper','violet'),(*offset(q,-1.27,-1.17),.11),(*q,1.73),
              (*offset(q,1.69,1.97),.13))
    # Centre the well on the StarEater heart. The radius including
    # the hinged crystal points is just under the full body height.
    factor=(3.04*8/.93)/cy
    for part in r.joints.values():
        part.point=scale(part.point,factor)
        part.data['pivot']=vector(part.point)
        for cube in part.boxes:
            for axis in ('size','origin','pivot'):
                if axis in cube:cube[axis]=vector(scale(cube[axis],factor))
            for section in cube.get('wildercord_sections',[]):
                section[:5]=vector(scale(section[:5],factor))
    for name,t,dist in [('idle',3.2,.73),('walk',1.86,1.07)]:
        c=r.clip(name,t,True)
        c.sway(body,(0,dist,0),move=True)
        c.sway(body,(2.43,2.37,4.14),.19)
        c.sway(pupil,(.87,.39,-.34),.4,cycles=2,move=True)
        c.sway(palate,(0,0,5.7))
        for i in range(5):
            a=radians(90+i*72)
            c.sway(f'jaw{i}',(-3.17*sin(a),3.17*cos(a),1.04),i*.2)
            c.sway(f'cusp{i}',(8*sin(a),-8*cos(a),3.5),.15+i*.2)
            c.sway(f'guard{i}',(7*sin(a),-7*cos(a),12),.26+i*.2)
            a+=radians(36)
            c.sway(f'guard{i}',(cos(a)*1.43,sin(a)*1.07,4.11),.072+i*.2,move=True)
    for i,(spin,peel,pitch,rise,shock,seconds) in enumerate([
        (19,18,8,0,6,1.47),(-23,26,12,3,8,1.58),(7,38,31,5,4,1.81),
        (31,12,6,2,8,1.75),(-8,23,2,0,3,1.64),(-28,19,-7,2,11,1.73),
        (17,41,31,4,7,2.21),(-35,27,-15,2,2,2.03),(26,16,-6,2,-8,1.76),
        (56,31,-4,-2,-4,1.32),(13,16,8,2,3,1.61),(6,31,-23,-4,-11,2.12),
        (-25,49,-12,-8,17,1.94)]):
        action='m'+str(i+1) if i<10 else ('cast','open','die')[i-10]
        c=r.clip(action,seconds)
        c.attack(body,(pitch,0,-spin),(-pitch*.61,0,spin*.91),(pitch*.09,0,spin*.35))
        # Bloom upward first so the lower points have room for the turn.
        # Carry that lift into the recovery until the star is upright.
        lift=3.47+min(3,abs(spin)*.047)
        c.move(body,{0:ZERO,.18:(0,lift,1.17),.3416:(0,max(lift,rise),2.29),
                     .47:(0,max(lift,rise),2.29),.56:(0,lift-rise*.11,-4.65),
                     .62:(0,lift-rise*.11,-4.65),.8416:(0,lift*.69,0),1:ZERO})
        c.attack(palate,(0,0,spin*.46),(0,0,-spin*2))
        c.attack(pupil,(0,0,1.33),(0,0,-4),ZERO,move=True)
        for k in range(5):
            a=radians(90+k*72)
            x,y=cos(a),sin(a)
            c.attack(f'jaw{k}',(-y*peel,x*peel,3),(y*peel*.58,-x*peel*.58,-5))
            c.attack(f'cusp{k}',(y*14,-x*14,-9),(-y*25,x*25,7),at=.61)
            g=a+radians(36)
            x,y=cos(g),sin(g)
            # The low satellite banks forward on release. Its two
            # companions still fire apart either side of the star.
            down=min(0,shock*y+1.42) if k==2 else 0
            c.attack(f'guard{k}',(1.6*x,2.5*y,-2.6),
                     (shock*x,shock*y-down,-5.8+down),ZERO,move=True)
            c.attack(f'guard{k}',(6,17,22),(-17,-11,-51),at=.6)
    return r
