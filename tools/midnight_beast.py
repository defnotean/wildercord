"""The Star-Eater's body is a mouth. Five hinged cusps, a second
ring of teeth and a suspended pupil fold independently of its shield."""
from math import radians, sin, cos
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, arc, offset


def star_eater():
    r=Rig('overhaul/star_eater',{
        'void':'02020d 04020e 080413 11061b 1f0c24',
        'carbon':'090315 150821 281034 422052 634488',
        'jasper':'170920 36123d 561955 792a7c b84a9e',
        'wine':'1c0614 400922 651838 98294b d45560',
        'violet':'241139 371750 552679 773799 9f57bd',
        'garnet':'330b22 600e36 902062 c43685 f575ab',
        'tooth':'895854 ad7366 d6a183 e9b990 ffd9aa',
        'pearl':'a16d65 d69f85 edbc97 fccfac fff1ce',
        'flare':'c50749 f51580 ff81c9',
        'rose':'d70749 ff3282 ff9dce',
        'white':'fe7ac5 ffbaa9 fff1ce',
    },{'flare':'glow','rose':'eyes','white':'eyes'})
    cy=28.6
    body=r.joint('singularity',0,cy,0)
    keel(body,'carbon',(11.13,0,cy,10.98,10.98,.28),(3,0,cy,23.14,23.14,.29),
         (-4.11,0,cy,20.17,20.17,.29))
    keel(body,'void',(-1.21,0,cy,21.04,21.04,.29),(-6.16,0,cy,18.71,18.71,.29))
    body.hoop('wine',0,cy,-4.42,10.77,3.29,6.09,20)
    palate=body.joint('inner_ring',0,cy,-6)
    # Alternate the roots and lengths of the lower-ranked teeth.
    # A third row of dark barbs retreats into the well behind them.
    for i in range(30):
        a=90+12*i
        fold=cos(radians((a-90)*5))
        p=arc(0,cy,9.73+fold*.84,a,-7.41)
        q=arc(0,cy,6.56+fold*.76+((i+1)%3)*.31,a+2.4,-8.64)
        strip(palate,'tooth' if i%2 else 'pearl',p,q,1.61,1.77,end=(.24,.47))
        strip(palate,'wine',arc(0,cy,8.49,a+6,-7.04),
              arc(0,cy,5.67+(i%4)*.24,a+8.1,-7.4),1.26,1.31,end=(.13,.19))
    pupil=body.joint('pupil',0,cy,-6.3)
    for size,thick,z,mat in [(4.11,1.21,-5.93,'wine'),(3.13,1.14,-6.76,'garnet'),
                             (2.54,.85,-7.63,'rose')]:
        bevel(pupil,mat,0,cy,z,size*.94,thick,size,.29,rx=-90)
    bands(pupil,'void',R(cy-1.76,.13,.39,.04,0,-8.23),R(cy,.74,.88,.13,0,-8.24),
          R(cy+1.71,.11,.32,.03,0,-8.17))
    bevel(pupil,'white',.49,cy+.46,-8.67,.34,.51,.38)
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
                (12.57,0,.23,19.16,16.87),(18.44,0,.73,13.21,13.63))
        crystal(tip,('carbon','jasper','violet'),(16.12,0,.41,15.71,13.88),
                (21.24,0,.91,12.31,11.71),(27.04,0,.66,6.74,8.26),(33.94,0,.19,.12,.21))
        for s in (-1,1):
            def spike(bone,ink,*stations):
                taper(bone,ink,*[(*pos(x,s*y,z),w,d) for x,y,z,w,d in stations])
            spike(lip,'wine',(8.86,7.11,-6.83,2.67,4.14),(13.37,4.57,-7.73,3.19,4.69),
                  (16.97,.06,-7.6,3.11,4.67))
            spike(lip,'garnet',(10.18,7.24,-8.59,1.79,2.94),(18.07,.03,-8.32,2.33,2.81))
            spike(lip,'flare',(10.34,7.14,-10.08,.43,.54),(18.23,.06,-9.74,.79,.58))
            spike(tip,'violet',(16.39,7.58,-4.31,2.16,3.63),(22.71,4.41,-5.27,2.33,2.67),
                  (29.41,1.56,-3.43,.41,.67))
            spike(tip,'jasper',(18.11,5.45,-5.61,2.71,3.11),(25.86,2.47,-5.08,1.98,2.07),
                  (32.71,.11,-1.07,.18,.27))
            for k in range(4):
                x=12.61+k*3.69
                y=7.56-k*1.38
                z=-3.07+k*.59
                crystal(tip if k else lip,('carbon','violet'),(x,s*y,z,3.83,6.96),
                        (x+3.01,s*(y+.43),z-.47,3.17,5.71),(x+6.52,s*(y+.61),z-.31,.22,.37))
        taper(tip,'garnet',(*pos(16.36,0,-7.72),2.96),(*pos(24.38,0,-5.81),2.91),
              (*pos(32.62,0,-1.35),.28))
        taper(tip,'flare',(*pos(17.24,0,-9.43),.94),(*pos(24.09,0,-7.18),.79),
              (*pos(31.68,0,-2.34),.14))
        for j in range(-3,4):
            side=2.11*j
            reach=16.51-abs(side)*.81
            length=(5.14,3.46,3.32,2.61)[abs(j)]
            bite=radians(j*8)
            root=pos(reach,side,-9.37)
            mid=pos(reach-length*.42,side-length*sin(bite)*.18,-10.19)
            end=pos(reach-length,side-length*sin(bite)*.69,-11.27)
            taper(lip,('tooth','pearl') if j%2==0 else ('wine','tooth'),
                  (*root,1.86,2.39),(*mid,1.68,2.13),(*end,.21,.47))
        # Each of the five main shield satellites carries a second chip.
        g=a+36
        p=arc(0,cy,28.78 if i!=2 else 24.91,g,1.76)
        shield=body.joint(f'guard{i}',*p)
        # Split amethyst shards orbit point-first rather than as cubes.
        p0,p1,p2=[offset(p,k*cos(radians(g)),k*sin(radians(g)),0) for k in (-4.13,.13,4.61)]
        taper(shield,('carbon','violet'),(*p0,.23,.41),(*p1,3.86,3.69),(*p2,.17,.29))
        taper(shield,'garnet',(*offset(p0,z=-.19),.24),(*offset(p1,z=-1.94),.91),
              (*offset(p2,z=-.23),.17))
        bevel(shield,'flare',*offset(p,z=-2.11),1.07,1.39,.51,.22,rz=g+23)
        q=arc(0,cy,25,g+13,-.34)
        taper(shield,('jasper','violet'),(*offset(q,-1.27,-1.17),.11),(*q,1.73),
              (*offset(q,1.69,1.97),.13))
    for name,t,dist in [('idle',3.2,.96),('walk',1.86,1.7)]:
        c=r.clip(name,t,True)
        c.sway(body,(0,dist,0),move=True)
        c.sway(body,(4.2,4,6.22),.19)
        c.sway(pupil,(1.37,.86,-.34),.4,cycles=2,move=True)
        c.sway(palate,(0,0,25))
        for i in range(5):
            a=radians(90+i*72)
            c.sway(f'jaw{i}',(-4.5*sin(a),4.5*cos(a),1.73),i*.2)
            c.sway(f'cusp{i}',(8*sin(a),-8*cos(a),3.5),.15+i*.2)
            c.sway(f'guard{i}',(6*sin(a),-6*cos(a),17),.26+i*.2)
            c.sway(f'guard{i}',(cos(a)*2,sin(a)*2,5.44),.072+i*.2,move=True)
    for i,(spin,peel,pitch,rise,shock,seconds) in enumerate([
        (19,18,8,0,6,1.47),(-23,26,12,3,8,1.58),(7,38,31,5,4,1.81),
        (31,12,6,2,8,1.75),(-8,23,2,0,3,1.64),(-28,19,-7,2,11,1.73),
        (17,41,31,4,7,2.21),(-35,27,-15,2,2,2.03),(26,16,-6,2,-8,1.76),
        (56,31,-4,-2,-4,1.32),(13,16,8,2,3,1.61),(6,31,-23,-4,-11,2.12),
        (-25,49,-12,-8,17,1.94)]):
        action='m'+str(i+1) if i<10 else ('cast','open','die')[i-10]
        c=r.clip(action,seconds)
        c.attack(body,(pitch,0,-spin),(-pitch*.61,0,spin*.91),(pitch*.09,0,spin*.35))
        c.attack(body,(0,rise,2.29),(0,-rise*.57,-4.65),ZERO,move=True)
        c.attack(palate,(0,0,spin*.46),(0,0,-spin*2))
        c.attack(pupil,(0,0,1.33),(0,0,-4),ZERO,move=True)
        for k in range(5):
            a=radians(90+k*72)
            x,y=cos(a),sin(a)
            c.attack(f'jaw{k}',(-y*peel,x*peel,3),(y*peel*.58,-x*peel*.58,-5))
            c.attack(f'cusp{k}',(y*14,-x*14,-9),(-y*25,x*25,7),at=.61)
            c.attack(f'guard{k}',(1.6*x,2.5*y,-2.6),(shock*x,shock*y,-5.8),ZERO,move=True)
            c.attack(f'guard{k}',(6,17,22),(-17,-11,-51),at=.6)
    return r
