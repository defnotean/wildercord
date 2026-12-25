"""The Star-Eater's body is a mouth. Five hinged cusps, a second
ring of teeth and a suspended pupil fold independently of its shield."""
from math import radians, sin, cos
from rig_art import Rig, ZERO, arc, offset


def star_eater():
    r=Rig('overhaul/star_eater',{
        'void':'02020d 04020e 080413 11061b 1f0c24',
        'carbon':'090315 150821 281034 422052 634488',
        'jasper':'170920 36123d 561955 792a7c b84a9e',
        'wine':'1c0614 400922 651838 98294b d45560',
        'violet':'241139 482069 693099 9553cb c592f1',
        'garnet':'330b22 600e36 902062 c43685 f575ab',
        'tooth':'773d43 995c4d d19c79 f0caa3 fff0c7',
        'pearl':'935752 c48067 e6aa86 fce0c0 fff7d4',
        'flare':'c50749 f51580 ff81c9',
        'rose':'d70749 ff3282 ff9dce',
        'white':'fe7ac5 ffbaa9 fff1ce',
    },{'flare':'glow','rose':'eyes','white':'eyes'})
    cy=28.6
    body=r.joint('singularity',0,cy,0)
    body.box('carbon',0,cy,3,19,19,14,rz=45)
    body.box('void',0,cy,0,18.17,18.17,11.51)
    body.hoop('void',0,cy,-3,8.76,5,6,10)
    body.hoop('wine',0,cy,-4.83,10.6,2.79,5.94,15)
    palate=body.joint('inner_ring',0,cy,-6)
    for i in range(20):
        a=90+18*i
        p=arc(0,cy,9.39,a,-7.4)
        q=arc(0,cy,6.95+(i%2)*.67,a+6,-8)
        palate.beam('tooth' if i%2 else 'wine',p,q,1.63,1.76)
        palate.box('tooth',*q,1.18,1.23,1.4,rz=a+15)
    pupil=body.joint('pupil',0,cy,-6.3)
    for k,(size,thick,z,mat) in enumerate([(6,1.21,-5.93,'wine'),(4.46,1.14,-6.76,'garnet'),
                                          (3.02,.85,-7.63,'rose')]):
        pupil.box(mat,0,cy,z,size*.91,size,thick,rz=45)
    pupil.box('void',0,cy,-8.23,1.06,3.65,.84)
    pupil.box('white',.65,cy+.7,-8.93,.71,1.35,.63)
    for i in range(5):
        a=90+72*i
        def pos(rad,side,z):
            return arc(*arc(0,cy,rad,a)[:2],side,a+90,z)
        def sector(bone,mat,rad,side,z,h,w,d,angle=0):
            bone.box(mat,*pos(rad,side,z),h,w,d,rz=a+angle)
        lip=body.joint(f'jaw{i}',*pos(10,0,2))
        tip=lip.joint(f'cusp{i}',*pos(17,0,0))
        # Chevron folds, wide sockets and short off-axis ridges break up
        # the outline at both the tooth line and the tips.
        for index,(radius,width,height,z,depth) in enumerate([
                (12.92,16,5.8,-.5,14),(16.34,13.4,5.4,.3,13.62),
                (20.46,10.51,6.3,.61,11.7),(24.67,7.72,5.6,.73,8.74),
                (28.3,5.17,5.36,.37,6.11),(31.56,2.95,4.51,.22,3.51)]):
            bone=lip if index<2 else tip
            sector(bone,('carbon','jasper','carbon','violet','jasper','violet')[index],radius,0,z,
                   height,width,depth)
        for s in [-1,1]:
            sector(lip,'jasper',14.32,s*4.6,-4,4.08,10.33,8.45,s*28)
            sector(lip,'wine',12.45,s*4.11,-7.64,3.2,10.51,3.3,s*31)
            sector(lip,'garnet',15.76,s*4.67,-8.16,1.99,10,1.96,s*29)
            sector(lip,'flare',16.28,s*4.74,-9.38,.92,9.73,.7,s*29)
            sector(tip,'violet',23.14,s*3.86,-4.12,14.2,1.76,4.67,-s*18)
            sector(tip,'jasper',26.38,s*1.88,-5.2,11.24,1.23,2.53,-s*11)
        tip.beam('garnet',pos(16.36,0,-7.72),pos(31.4,0,-2.2),2.55)
        tip.beam('flare',pos(17.2,0,-8.9),pos(28.6,0,-3.76),1.14)
        sector(tip,'flare',28,0,-5.61,1.85,1.8,1.2,45)
        for j in range(-3,4):
            side=2.14*j
            reach=15.7-abs(side)*.56
            length=[4.9,3.54,3.72,2.65][abs(j)]
            bite=radians(j*9)
            root=pos(reach,side,-9.37)
            end=pos(reach-length,side-length*sin(bite),-10.6)
            lip.beam('pearl' if j%2==0 else 'tooth',root,end,1.59,2.39)
            sector(lip,'tooth',reach-length-.36,side-length*sin(bite),-10.61,1.52,.86,1.54,12*j)
        # Each of the five main shield satellites carries a second chip.
        g=a+36
        p=arc(0,cy,28.78 if i!=2 else 24.91,g,1.76)
        shield=body.joint(f'guard{i}',*p)
        shield.box('carbon',*p,5.4,5.4,5,rz=g+37)
        shield.box('violet',*offset(p,z=-2.2),3.83,4.42,2.43,rz=g+37)
        shield.box('flare',*offset(p,z=-3.6),2.75,1.34,1.18,rz=g)
        shield.box('jasper',*arc(0,cy,25,g+13,-.34),2.41,2,.89,rz=g+58)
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
