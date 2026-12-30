"""White Hollow. Violet frost gathers on the far ends of a pair of
long sweeping leaves. Even the fingers of the forepaws tuck as it lifts.
"""
from rig_art import Rig
from carving import ring as R, bands, strip
from encounter_sculpture import keel, taper
from wild_sculpture import eye, side

SNOW={
    'ink':'180e28 20132c 352037',
    'ruby':'8b1328 c83a31 ef7142',
    'tip':'320c32 631450 891c63',
    'velvet':'691d62 9e326f c75189',
    'rose':'ce3466 ff6c8d ffabc0',
    'inside':'d95a88 f98da7 ffc4cd',
    'silk':'aa87a3 e8c2d0 ffdbdb',
    'mist':'9284c6 aca6d5 d2ceec ebe8ff f8f2ff',
    'shadow':'5f5589 8273ae acaadb c1bddd e2d9fa',
    'flake':'a1a9de b4afec cfcff7 e9e6ff ffffff',
    'lap':'aca1df c6bded dfdaff f0edff fff8ff',
    'milk':'ccbfed e0dafa f5f0ff fff5ff ffffff',
    'frost':'97cdfb bbe3ff f2ffff',
    'ice':'c0d4ff e9fbff ffffff',
    'glint':'fffcde fffff0 ffffff',
}


def pinna(head,s):
    # The tips sweep behind the shoulders at rest. Each edge is a
    # separate bevel, so the shell remains open from above and behind.
    ear=head.joint('ear_'+side(s),s*1.07,8.31,-3.91)
    stations=[(-4.34,1,8.16,.84,1.09),(-3.19,1.52,8.67,.99,1.34),
              (-1.48,2.29,9.29,1.13,2.52),(.44,2.82,9.99,1.21,3.01),
              (1.98,3.02,10.74,1.09,2.69),(3.33,3.14,11.33,.86,1.67),
              (4.94,3.11,11.74,.16,.23)]
    for layer,materials in enumerate((('milk','milk','milk','mist','velvet','tip'),
                                      ('shadow','rose','rose','velvet','tip','tip'),
                                      ('silk','inside','inside','inside','rose','tip'))):
        # Layer 1 draws the dark inner rim. Layer 2 catches the warm
        # light through the membrane and stops just before the rim.
        shape=[]
        for k,(z,x,y,w,h) in enumerate(stations):
            bend=x+(0 if layer==0 else w*(.413 if layer==1 else .493))
            width=w*(1 if layer==0 else .27)
            height=h*(1 if layer==0 else .79 if layer==1 else .66)
            shape.append((z,bend*s,y,width,height,.28))
        keel(ear,tuple(reversed(materials)),*reversed(shape))
    taper(ear,'milk',(1.31*s,8.33,-3.97,.41), (1.87*s,8.39,-2.61,.56),
          (2.63*s,8.47,-.61,.09))
    for i in range(4):
        x,y,z=2.73+i*.079,10.41+i*.11,1.29+i*.32
        strip(ear,'frost',(x*s,y,z),((x-.39)*s,y+.37+.093*(i%2),z-.41),.31,.14,end=(.052,.067))


def face(b):
    h=b.joint('head',0,6.83,-3.41)
    keel(h,('mist','lap','milk','milk','milk'),
         (-1.89,0,6.93,2.63,2.67,.28),(-3.11,0,7.11,4.64,4.09,.34),
         (-4.17,0,7.19,4.92,4.37,.33),(-5.23,0,7.07,4.44,3.89,.31),
         (-6.38,0,7.11,3.41,2.99,.29),(-7.33,0,6.64,1.61,1.37,.31))
    keel(h,('flake','lap'),(-3.66,0,5.99,3.67,1.71,.31),
         (-5.89,0,6.04,3.16,1.33,.29),(-6.97,0,6.16,1.57,.84,.29))
    muzzle=h.joint('muzzle',0,6.51,-6.22)
    for s in (-1,1):
        pinna(h,s)
        # Deep wine iris, almost invisible except along the lower rim.
        eye(h,s,1.93,7.54,-5.61,1.34,1.61,36,'ruby')
        taper(h,'milk',(1.98*s,7.64,-4.27,.84),(2.41*s,7.68,-3.31,.71),
              (2.68*s,7.62,-2.29,.12))
        for i in range(3):
            y=7.11-.4*i
            taper(h,('lap','mist'),(s*(1.52+i*.13),y,-5.06,1.21,.96),
                  (s*(2.31+.08*i),y-.18,-3.91,.83,.89),
                  (s*(2.92-.07*i),y-.39-i*.16,-2.33+i*.32,.067))
        keel(muzzle,'milk',(-5.59,s*.69,6.47,1.94,1.4,.31),(-6.83,s*.61,6.46,1.67,1.16,.29),
             (-7.41,s*.41,6.44,.79,.73,.23))
        taper(muzzle,'shadow',(0,6.46,-7.61,.079),(.27*s,6.16,-7.43,.11),
              (.62*s,6.13,-7.38,.058))
        for i in range(3):
            x=s*(1.62+i*.24)
            y=6.74-i*.28
            taper(muzzle,'ice',(.87*s,6.51-i*.063,-7.19,.08),(x,y,-7.74,.066),
                  (x*1.53,y+.16-.39*i,-8.04-.14*i,.027))
        taper(h,'milk',(s*.39,9.19,-4.13,.69),(s*.79,9.47,-3.13,.42),
              (s*.92,9.46,-2.71,.06))
    bands(muzzle,('rose','inside'),
          R(6.46,.24,.28,.09,0,-7.53),R(6.92,.96,.68,.21,0,-7.39),
          R(7.07,.64,.53,.16,0,-7.34))
    muzzle.box('glint',-.14,6.96,-7.72,.26,.079,.047)


def paw(j,s,x,y,z,width,length):
    keel(j,('mist','milk'),(z+.38,s*x,y+.49,width*.83,.87,.33),
         (z-length*.53,s*x,y+.56,width,1.11,.29),(z-length*.87,s*x,y+.42,width*.91,.79,.29))
    for i in (-1,0,1):
        u=x*s+width*i*.29
        bands(j,('flake','milk'),
              R(y+.01,width*.31,.89,.091,u,z-length+.16),
              R(y+.36,width*.39,.97,.12,u,z-length+.14),
              R(y+.74-.09*abs(i),width*.26,.72,.08,u,z-length+.24))


def rimehare():
    r=Rig('field/rimehare',SNOW,{'ice':'glow','frost':'glow'})
    b=r.root.joint('body',0,3.21,2.11)
    keel(b,('mist','flake','lap','milk','lap'),
         (5.17,0,3.47,3.57,3.89,.36),(3.62,0,3.79,5.46,5.87,.34),
         (1.77,0,4.06,5.41,6.03,.31),(-.81,0,4.39,4.73,5.49,.34),
         (-2.49,0,4.68,4.38,5.11,.32),(-3.91,0,4.74,2.94,3.61,.29))
    for s in (-1,1):
        back=r.root.joint('haunch_'+side(s),s*1.84,3.99,2.39)
        bands(back,('mist','flake','lap','milk'),
              R(.56,1.86,2.67,.76,s*2.01,2.77),R(1.44,2.81,4.41,1,s*2.17,2.59),
              R(3.09,3.29,5.01,1.08,s*2.14,2.09),R(4.41,2.81,4.34,.94,s*2.06,1.97),
              R(5.73,1.47,2.49,.56,s*1.89,1.71))
        taper(back,('mist','lap'),(2.13*s,5.13,3.23,.93),
              (2.77*s,4.79,2.84,.84),(3.24*s,4.04,2.57,.091))
        taper(back,'lap',(2.19*s,5.28,2.49,.97),
              (2.83*s,4.83,1.71,.73),(3.39*s,3.81,1.47,.083))
        backpaw=back.joint('heel_'+side(s),s*2.19,1.07,2.89)
        paw(backpaw,s,2.36,0,3.09,1.63,4.13)
        arm=b.joint('fore_'+side(s),s*1.39,4.51,-2.13)
        bands(arm,('lap','flake','milk'),
              R(.77,1.11,1.21,.38,s*1.31,-2.86),R(2.29,1.34,1.51,.47,s*1.44,-2.51),
              R(3.66,1.59,1.94,.54,s*1.66,-2.06),R(4.89,1.27,1.53,.33,s*1.47,-2.23))
        forepaw=arm.joint('paw_'+side(s),s*1.31,.94,-2.87)
        paw(forepaw,s,1.34,0,-2.51,1.29,1.62)
        for i in range(3):
            z=-3.37+.51*i
            x=s*(.41+.59*i)
            taper(b,('milk','lap','mist'),(x,6.54,z,1.76,1.41),
                  (x*1.46,5.17,z-1.26,1.49,1.39),
                  (x*1.31,4.09+.21*i,z-1.31,.97,1.11),
                  (x*1.24,3.11+.27*i,z-1.13,.093))
            taper(b,'milk',(x,5.47,z-.87,1.07),(x*1.28,4.86,z-1.56,1.06),
                  (x*1.11,4.11+.27*i,z-1.97,.081))
        for i in range(3):
            taper(b,'milk',(s*(.56+i*.49),6.63-i*.16,-1.11,.73),
                  (s*(1.36+i*.39),6.53-i*.19,.63+i*.24,.06))
    taper(b,('milk','lap'),(0,5.94,-3.79,2.27),(0,4.31,-4.29,1.91),
          (0,2.91,-4.31,.13))
    brush=b.joint('tail',0,3.21,4.91)
    bands(brush,('flake','lap','milk'),
          R(2.31,1.13,1.14,.33,0,5.34),R(3.31,2.09,2.27,.64,0,5.93),
          R(4.16,2.11,2.06,.54,0,6.17),R(4.63,1.16,.83,.16,0,6.41))
    for s in (-1,1):
        taper(brush,'milk',(.54*s,3.46,5.86,1.14),(.83*s,4.14,6.53,.79),
              (.87*s,4.51,7.31,.086))
        taper(b,'lap',(.78*s,5.11,-3.94,1.53),(1.17*s,4.59,-4.53,1.01),
              (1.81*s,3.41,-5.34,.19))
    face(b)
    idle=r.clip('idle',2.71,True)
    idle.sway('head',(1.86,4.1,1.07),.21)
    idle.sway('ear_left',(-3.7,3.6,-1.1),.28)
    idle.sway('ear_right',(-2.7,-4.1,1.79),.11)
    idle.sway('muzzle',(0,.077,0),.33,cycles=5,move=True)
    return r
