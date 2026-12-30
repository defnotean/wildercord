"""Pepper Hill. The ear has three rims and a spray of pale tufts.
A swept guard coat folds over the shoulders. Fire curls back into
itself on three separate parts of the brush.
"""
from rig_art import Rig
from carving import bands, ring as R, bevel, strip
from encounter_sculpture import keel, taper
from wild_sculpture import side

COPPER={
    'ink':'120919 20111b 341b23',
    'char':'2c111d 391318 4a1e20',
    'soot':'442022 6d211b 912a13',
    'paw':'32121b 60211e 7d2d1d',
    'burnt':'822016 a62f16 c64c16 df551a eb6b18',
    'copper':'9b3315 bf4914 e76618 ef801d ff9f2c',
    'sun':'ca4b12 fb8515 ffbc40',
    'mane':'631626 88221c b82f10 d5451a e35416',
    'cinnamon':'ab4c28 d4622d ee9836',
    'amber':'c84309 ed7611 f49c16 ffc922 ffe83a',
    'ear':'70201c 8d2f1e b45429 db7945 f69652',
    'milk':'d49a73 f9cca4 ffd5a6 ffe2b7 fff2cd',
    'honey':'bc6945 d58450 e69d61',
    'white':'e8b28e ffe0b8 fff6db',
    'glint':'ffdaa4 fffbce fffff4',
    'ruby':'a2140f ce2310 fc3210',
    'cinder':'b52a0d f2390b ff5510',
    'tongue':'e83c0a ff6507 ff8308',
    'blaze':'ff6600 ff9500 ffc409',
    'heat':'ffba0c ffd735 fff165',
    'light':'ffd039 fff147 ffffa1',
}


def ear(head,s):
    b=head.joint('ear_'+side(s),s*1.94,10.44,-6.17)
    bands(b,('soot','char','ink'),
          R(9.56,1.86,2.31,.66,s*1.94,-6.32),
          R(11.41,3.43,2.67,.77,s*3.04,-6.03),
          R(14.43,2.37,1.89,.51,s*4.17,-4.41),
          R(17.13,.21,.28,.079,s*5.09,-3.59))
    bands(b,('burnt','ear','char'),
          R(10.21,1.76,1.27,.47,s*2.61,-7.17),
          R(11.83,2.66,1.59,.59,s*3.29,-6.73),
          R(13.87,2.11,1.31,.38,s*4.05,-5.01),
          R(16.12,.26,.26,.091,s*4.91,-4.17))
    bands(b,('milk','white','honey'),
          R(10.63,1.13,.73,.28,s*2.89,-7.57),
          R(11.83,1.69,.89,.31,s*3.51,-7.14),
          R(13.53,.97,.79,.31,s*4.33,-5.49),
          R(15.16,.104,.23,.041,s*4.69,-4.59))
    bands(b,('milk','white','milk','honey'),
          R(10.51,.63,.77,.19,s*3.61,-7.24),
          R(11.84,1.17,.88,.22,s*4.19,-6.89),
          R(12.62,1.06,.87,.23,s*4.54,-6.28),
          R(14.17,.61,.57,.14,s*4.86,-5.36),
          R(15.39,.11,.14,.039,s*4.96,-4.58))
    # Thin tufts interrupt the inside of the warm membrane. They
    # stop shy of the dark guard hair at the tip.
    for i in range(4):
        x=2.47+i*.39
        y=10.99+i*.62
        z=-7.79+i*.58
        taper(b,'white',(x*s,y,z,.47,.63),
              ((x+.76)*s,y+.17,z+.19,.41,.57),
              ((x+1.94-.14*i)*s,y+.21+.097*i,z+.51,.043))
        taper(b,'honey',(x*s,y+.24,z+.16,.24,.39),
              ((x+1.21-.11*i)*s,y+.58,z+.41,.033))
    taper(b,'copper',(s*1.91,10.12,-6.8,1.41),(s*2.71,11.47,-6.99,.77),
          (s*3.96,13.97,-5.22,.17))


def glower(head,s):
    # The brow is a long tilted triangle with a sharp outside corner,
    # rather than the round orbital ring of a hare or stag.
    screen=head.joint("eye_"+side(s),2.61*s,9.23,-8.6)
    shape=((-6.91,3.17,9.84,.07),(-7.73,3.19,9.58,.58),
           (-8.34,2.86,9.39,1.07),(-8.74,2.59,9.21,1.13),
           (-9.16,2.23,8.98,.76),(-9.69,1.63,8.61,.061))
    def focus(d,h,y):
        return tuple((z,(x+d)*s,v+y,.27,q*h,.24) for z,x,v,q in shape)
    keel(screen,'ink',*focus(.01,1.16,0))
    keel(screen,('soot','cinnamon','amber','amber','sun'),*focus(.132,.82,-.067))
    taper(screen,'ink',(2.66*s,8.71,-8.89,.061,.049),
          (2.94*s,9.16,-8.72,.24,.39),(3.07*s,9.63,-8.53,.19,.28))
    bevel(screen,'glint',3.07*s,9.37,-8.84,.17,.16,.19,.21,ry=31*s)
    bevel(screen,'light',2.71*s,8.96,-8.89,.11,.09,.117)
    lower=head.joint('closed_'+side(s),s*2.61,9.23,-8.6)
    taper(lower,'ink',(1.67*s,8.64,-9.63,.09),(2.66*s,8.89,-8.71,.19),
          (3.17*s,9.29,-7.83,.16),(3.24*s,9.73,-7.21,.07))
    taper(head,'char',(1.63*s,8.59,-9.73,.11),
          (1.94*s,9.07,-9.38,.16),(2.41*s,9.61,-8.81,.17),
          (2.89*s,9.97,-8.13,.23),(3.51*s,10.04,-6.73,.04))
    taper(head,'white',(s*1.74,9.51,-9.17,.14),(s*2.24,9.97,-8.69,.34),
          (s*2.76,10.21,-7.91,.31),(s*3.29,10.29,-6.84,.053))


def face(root):
    h=root.joint('head',0,8.89,-5.19)
    keel(h,('burnt','copper','copper','sun','copper','copper'),
         (-3.69,0,9.03,3.47,3.93,.31),(-5.43,0,9.04,5.37,4.89,.31),
         (-7.19,0,9.17,5.99,4.81,.32),(-8.39,0,8.96,5.16,4.13,.31),
         (-9.24,0,8.64,3.84,2.79,.37),(-9.91,0,8.37,2.73,2.06,.31),
         (-11.12,0,8.27,1.73,1.19,.29))
    keel(h,('milk','white','milk','white'),
         (-5.64,0,7.81,4.69,2.44,.31),(-7.93,0,7.93,5.29,2.14,.28),
         (-9.16,0,7.94,4.29,1.61,.31),(-9.94,0,8.01,3.07,1.39,.31),
         (-11.21,0,8.13,1.81,1.08,.31))
    forehead=h.joint('forehead',0,10.83,-6.69)
    for s in (-1,1):
        ear(h,s)
        glower(h,s)
        taper(forehead,('copper','sun'),(.21*s,10.93,-8.41,.79),
              (.39*s,11.47,-7.23,.77),(.91*s,11.96,-5.53,.12))
        taper(forehead,'sun',(.33*s,10.39,-8.99,.31),
              (.54*s,11.07,-8.11,.43),(.74*s,11.57,-6.71,.16))
        # A swept cheek starts behind the socket, comes through the
        # cream mask at the lower corner and divides into narrow locks.
        keel(h,('honey','milk','white','milk','white'),
             (-4.11,s*3.97,7.83,.11,.17,.24),
             (-5.31,s*3.71,8.17,.63,.77,.27),
             (-6.41,s*3.41,8.29,1.11,1.37,.27),
             (-7.73,s*2.86,8.26,1.16,1.57,.29),
             (-8.61,s*2.36,8.13,.84,1.09,.26),
             (-9.54,s*1.73,7.99,.26,.44,.31))
        for i in range(4):
            x=2.36+.17*i
            y=8.77-.33*i
            tone=('copper','white','milk','honey')[i]
            taper(h,tone,(s*x,y,-8.53+.11*i,.57,.71),
                  (s*(x+.61),y+.31,-7.81+.14*i,.71,.91),
                  (s*(x+.98),y+.11,-6.11+.34*i,.67,.77),
                  (s*(x+1.49),y-.77-.27*i,-4.93+.33*i,.063))
        taper(h,'mane',(s*2.63,8.99,-6.97,1.07),(s*3.21,9.11,-5.53,1.09),
              (s*3.79,8.77,-3.29,.15))
        taper(h,'ink',(s*.76,8.03,-11.37,.084),(s*1.44,7.81,-10.29,.116),
              (s*1.91,7.84,-9.53,.11),(s*2.16,8.01,-8.96,.086))
    keel(h,'ink',(-10.93,0,8.34,1.07,.76,.24),(-11.31,0,8.51,1.33,.87,.31),
         (-11.73,0,8.41,.91,.66,.33))
    bevel(h,'glint',.19,8.89,-11.43,.37,.11,.23,.24)
    jaw=h.joint('jaw',0,7.46,-7.13)
    keel(jaw,('milk','white','milk'),(-7.17,0,7.49,3.79,1.19,.29),
         (-9.36,0,7.36,3.41,.84,.29),(-10.49,0,7.47,2.41,.64,.32),
         (-11.17,0,7.72,1.67,.53,.32))
    h.translate(0,.77,.31)


def ruff(body):
    # A single cream bib, long at the breastbone. Its outside locks
    # part in two directions where the shoulder comb breaks through.
    bands(body,('honey','milk','milk','white','milk','honey'),
          R(2.86,.77,.79,.27,0,-5.61),
          R(3.89,2.81,2.33,.87,0,-6.19),
          R(5.61,4.57,3.47,1.29,0,-6.27),
          R(6.67,4.87,3.71,1.41,0,-6.11),
          R(7.41,4.27,2.83,1.03,0,-6.09),
          R(8.09,3.69,2.48,.81,0,-6.31),
          R(8.93,3.51,2.13,.64,0,-6.23))
    keel(body,('soot','burnt','copper','honey'),(-1.14,0,7.69,2.13,1.76,.27),
         (-2.53,0,7.97,4.37,3.48,.29),(-4.19,0,8.37,4.39,3.89,.28),
         (-5.73,0,8.48,4.57,3.96,.31),(-6.71,0,8.41,2.67,2.03,.31))
    for s in (-1,1):
        taper(body,'white',(s*.66,7.61,-6.77,1.09,1.37),
              (s*.71,7.11,-7.63,1.03,1.04),(s*.71,6.87,-8.39,.14))
        taper(body,('milk','white'),(s*.76,6.83,-7.21,1.54,1.41),
              (s*1.37,6.19,-7.87,1.21,1.36),(s*1.93,5.64,-8.89,.11))
        taper(body,('milk','white','milk'),(s*.76,6.09,-7.21,1.57,1.36),
              (s*1.03,5.17,-7.31,1.49,1.41),(s*.79,4.17,-7.16,.86,.81),
              (s*.49,3.16,-6.31,.08))
        taper(body,('white','milk','honey'),(s*1.29,7.39,-6.14,1.41,1.86),
              (s*1.96,6.31,-6.23,1.54,1.79),(s*1.83,5.36,-5.94,1.06,1.43),
              (s*1.61,3.86,-5.79,.13))
        taper(body,('milk','honey'),(s*1.81,7.04,-5.7,1.29,1.41),
              (s*2.31,6.51,-5.29,1.04,1.36),(s*2.63,5.29,-5.24,.19))
        for j in range(3):
            x=s*(1.21+.56*j)
            taper(body,('burnt','mane','mane'),(x,9.01-.39*j,-5.47,1.31),
                  (x*1.11,9.09-.51*j,-3.71,1.53),
                  (x*1.14,8.49-.31*j,-1.54,1.23),(x*1.16,7.19-.49*j,.13,.08))
        for k in range(5):
            x=s*(1.44+.234*k)
            y=9.23-.61*k
            z=-5.11+.21*k
            taper(body,('copper','burnt' if k%2 else 'soot'),
                  (x,y,z,1.19,1.49),(x*1.36,y-.58,z+1.14,1.07,1.36),
                  (x*1.46,y-1.67,z+2.08+.23*(k%2),.081))


def legs(root,s,rear):
    x=s*(1.51 if rear else 1.33)
    z=3.66 if rear else -3.86
    leg=root.joint(('rear_' if rear else 'fore_')+side(s),x,5.87,z)
    p=z+(.68 if rear else -.21)
    bands(leg,('char','paw','copper','burnt'),
          R(.67,1.04,1.09,.33,x,z),R(2.89,1.16,1.24,.39,x,p),
          R(3.53,1.59,1.89,.46,x,p),
          R(5.41,2.16 if rear else 1.76,3.69 if rear else 2.41,.61,x,z),
          R(7.04,1.93,2.69,.69,x,z))
    paw=leg.joint(('heel_' if rear else 'paw_')+side(s),x,.87,z)
    keel(paw,('paw','char'),(z+.61,x,.51,1.01,.89,.29),(z-.04,x,.61,1.37,1.09,.32),
         (z-.83,x,.44,1.46,.78,.29))
    for i in (-1,0,1):
        bevel(paw,'char',x+.42*i,.34,z-.97,.51,.63,.96,.26)


def brush(root):
    tail=root.joint('tail',0,6.97,4.73)
    taper(tail,('burnt','copper'),(0,6.97,4.74,2.51),(0,6.44,6.83,3.41),
          (0,6.52,8.94,3.29))
    middle=tail.joint('brush',0,6.57,8.39)
    taper(middle,('ruby','cinder'),
          (0,6.53,8.14,3.69),(0,6.97,10.12,4.39),(0,8.86,11.91,4.11))
    fire=middle.joint('ember',0,8.36,11.48)
    bands(fire,('ruby','cinder','tongue','blaze','blaze','heat'),
          R(7.61,3.87,3.21,1.13,0,11.33),
          R(9.36,4.23,5.16,1.26,0,11.82),
          R(11.31,4.14,5.31,1.24,0,12.76),
          R(12.79,3.34,3.87,1.13,0,12.61),
          R(14.36,2.71,3.11,.93,0,11.71),
          R(15.21,1.36,2.41,.48,0,10.16),
          R(15.67,.09,.18,.031,0,7.97))
    for s in (-1,1):
        # A thin stream of hotter light winds across the flank of the
        # coiling brush, then sweeps back on the tip of the long flame.
        taper(fire,('tongue','heat','light','light','heat','light'),
              (s*1.39,7.91,9.26,.47,.43),(s*1.83,9.09,10.46,.91,1.16),
              (s*2.14,10.39,12.16,1.11,1.64),(s*2.17,11.74,12.97,.97,1.71),
              (s*1.83,13.16,12.64,.74,1.51),(s*1.41,14.59,11.67,.47,1.34),
              (s*1.07,15.19,10.09,.077,.14))
        taper(fire,('ruby','tongue','blaze','heat'),
              (s*1.19,7.84,13.39,1.34),(s*1.39,8.67,14.73,1.41),
              (s*1.19,9.63,15.53,1.36),(s*.79,10.19,16.54,.97),
              (s*.39,10.16,17.67,.16))
        taper(fire,('cinder','blaze','heat'),
              (s*1.21,12.16,11.03,1.19),(s*1.24,13.63,10.43,1.41),
              (s*1.13,14.09,9.29,.91),(s*.71,13.84,7.81,.086))
        taper(middle,('cinder','blaze'),
              (s*.94,6.56,7.84,1.69),(s*1.27,6.97,9.41,2.01),
              (s*1.71,8.82,11.39,.29))
        taper(middle,('blaze','heat'),(s*.81,6.91,7.73,1.01),
              (s*1.53,7.71,8.91,1.39),(s*1.16,9.19,9.46,.11))
        bands(fire,('ruby','cinder','ruby','ruby'),
              R(6.67,.89,.87,.25,s*.91,11.97),
              R(8.33,1.53,2.74,.47,s*.98,13.56),
              R(9.91,1.31,2.41,.51,s*1.13,14.76),
              R(10.72,.96,1.27,.29,s*1.19,15.86),
              R(11.61,.14,.21,.053,s*1.31,17.21))
        bands(fire,('tongue','blaze','blaze','heat'),
              R(8.83,1.37,1.43,.39,s*.93,13.57),
              R(10.41,1.96,2.24,.66,s*1.13,14.33),
              R(12.34,1.74,1.79,.56,s*1.14,14.71),
              R(13.77,.88,1.21,.32,s*1.13,14.09),
              R(14.71,.14,.21,.054,s*1.19,12.98))
        # Two moving sheets of cream-gold on the outer faces. The tips
        # separate from the brush and fold into its backward curl.
        bands(fire,('blaze','heat','light','heat','light'),
              R(7.94,.78,.92,.24,s*1.84,10.04),
              R(9.53,.96,2.61,.36,s*2.01,11.04),
              R(10.91,1.06,2.97,.34,s*2.11,12.39),
              R(12.28,.91,2.41,.31,s*1.93,12.86),
              R(13.68,.89,1.63,.28,s*1.49,12.04),
              R(14.86,.14,.23,.047,s*1.13,10.19))
        taper(fire,('cinder','tongue','blaze'),(s*1.73,8.56,12.29,1.51),
              (s*1.94,9.67,14.21,1.49),(s*1.77,12.41,15.24,1.03),
              (s*1.48,13.86,16.49,.11))
        taper(fire,('tongue','heat','light'),(s*1.36,8.71,9.93,1.34),
              (s*1.89,10.36,10.23,1.19),(s*1.37,12.39,9.43,.74),
              (s*.61,13.09,8.36,.092))
        bands(fire,('tongue','blaze','light','heat'),
              R(7.31,1.37,.83,.23,s*1.34,9.38),
              R(9.03,1.24,1.71,.37,s*1.28,9.44),
              R(10.37,.98,1.19,.28,s*1.09,9.18),
              R(11.37,.77,1.06,.21,s*.67,8.39),
              R(11.96,.11,.12,.041,s*.57,7.31))


def cinderfox():
    r=Rig('field/cinderfox',COPPER,dict.fromkeys(('tongue','blaze','heat','light','amber'),'glow'))
    b=r.root.joint('body',0,6.51,.31)
    keel(b,('burnt','copper','burnt','copper','burnt'),
         (5.64,0,6.39,3.44,3.57,.31),(4.21,0,6.39,4.81,5.31,.31),
         (1.38,0,6.51,4.37,4.73,.31),(-1.34,0,6.59,4.71,4.74,.32),
         (-3.86,0,6.68,5.13,5.31,.33),(-5.73,0,7.19,3.83,4.47,.31))
    ruff(b)
    face(r.root)
    for s in (-1,1):
        legs(r.root,s,True)
        legs(r.root,s,False)
    brush(r.root)
    idle=r.clip('idle',2.13,True)
    idle.sway('brush',(1.2,9,2.3),.26)
    idle.sway('ember',(1.2,8,2.3),.17)
    idle.sway('head',(2.1,4.6,.98),.14)
    return r
