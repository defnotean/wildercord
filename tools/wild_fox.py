"""Pepper Hill. The ear has three rims and a spray of pale tufts.
A swept guard coat folds over the shoulders. Fire curls back into
itself on three separate parts of the brush.
"""
from rig_art import Rig
from carving import bands, ring as R, bevel, strip
from encounter_sculpture import keel, taper
from wild_sculpture import eye, side

COPPER={
    'ink':'120919 20111b 341b23',
    'char':'2c111d 391318 4a1e20',
    'soot':'442022 6d211b 912a13',
    'paw':'32121b 60211e 7d2d1d',
    'burnt':'822016 a62f16 c64c16 df551a eb6b18',
    'copper':'9b3315 bf4914 e76618 ef801d ff9f2c',
    'sun':'ca4b12 fb8515 ffbc40',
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
          R(11.41,3.64,2.31,.77,s*3.04,-6.03),
          R(14.19,2.38,1.53,.51,s*4.22,-4.28),
          R(16.81,.21,.28,.079,s*5.19,-3.39))
    bands(b,('burnt','ear','char'),
          R(10.21,1.76,1.27,.47,s*2.61,-7.17),
          R(11.83,2.66,1.59,.59,s*3.29,-6.72),
          R(13.74,1.91,1.04,.38,s*4.11,-5.04),
          R(15.83,.26,.26,.091,s*4.99,-3.98))
    bands(b,('milk','white','honey'),
          R(10.63,1.16,.73,.28,s*2.89,-7.57),
          R(11.81,2.03,.93,.31,s*3.59,-7.14),
          R(13.63,1.23,.87,.31,s*4.41,-5.39),
          R(15.03,.104,.23,.041,s*4.87,-4.52))
    # Thin tufts interrupt the inside of the warm membrane. They
    # stop shy of the dark guard hair at the tip.
    for i in range(4):
        x=2.57+i*.39
        y=10.87+i*.68
        z=-7.56+i*.54
        taper(b,'white',(x*s,y,z,.59,.47),
              ((x+.71)*s,y+.33,z+.19,.53,.43),
              ((x+1.67-.17*i)*s,y+.97,z+.41,.043))
    taper(b,'copper',(s*1.91,10.12,-6.8,1.41),(s*2.71,11.47,-6.99,.77),
          (s*3.96,13.97,-5.22,.17))


def face(root):
    h=root.joint('head',0,8.89,-5.19)
    keel(h,('burnt','copper','copper','sun','copper'),
         (-3.69,0,9.03,3.47,3.93,.31),(-5.43,0,9.04,5.37,4.89,.31),
         (-7.19,0,9.13,6.09,4.63,.32),(-8.39,0,8.86,5.17,3.97,.31),
         (-9.89,0,8.42,3.19,2.37,.37),(-11.78,0,8.06,1.83,1.46,.31))
    keel(h,('milk','white','milk'),
         (-5.64,0,7.79,4.71,2.44,.31),(-7.93,0,7.91,5.47,2.14,.28),
         (-9.33,0,7.91,4.19,1.67,.31),(-11.63,0,7.94,2.09,1.39,.31))
    forehead=h.joint('forehead',0,10.83,-6.69)
    for s in (-1,1):
        ear(h,s)
        taper(forehead,('copper','sun'),(.13*s,10.86,-8.27,.87),
              (.39*s,11.43,-7.19,.79),(.91*s,11.89,-5.69,.16))
        eye(h,s,2.53,9.16,-8.61,1.07,2.16,37,'blaze',sweep=1.09,slit=True)
        taper(h,'ink',(s*1.49,8.63,-9.79,.17),(s*2.14,8.86,-9.1,.081))
        taper(h,'white',(s*1.96,9.71,-9,.27),
              (s*2.45,10.03,-8.29,.36),(s*2.94,10.27,-7.28,.083))
        for i in range(3):
            y=8.61-.34*i
            x=2.19+.23*i
            taper(h,('copper' if i==0 else 'milk','sun' if i==0 else 'white'),
                  (s*x,y,-8.29,1.16,1.31),(s*(x+.97),y+.16,-7.14,1.39,1.36),
                  (s*(x+1.94),y-.3-.37*i,-4.41-.51*i,.071))
        taper(h,'burnt',(s*2.46,8.86,-6.69,1.28),(s*3.34,8.84,-5.53,1.34),
              (s*4.29,8.66,-3.51,.091))
        taper(h,'ink',(s*.84,7.87,-11.89,.093),(s*1.59,7.73,-10.61,.134),
              (s*1.94,7.83,-9.43,.067))
    bevel(h,'ink',0,8.27,-11.87,1.31,.93,.84,.31,rx=7)
    bevel(h,'glint',.19,8.71,-12.02,.37,.11,.23,.24)
    jaw=h.joint('jaw',0,7.46,-7.13)
    keel(jaw,'milk',(-7.17,0,7.44,3.73,1.09,.29),(-9.54,0,7.24,3.33,.91,.29),
         (-11.49,0,7.43,1.64,.48,.32))


def ruff(body):
    bands(body,('honey','milk','white'),
          R(2.94,.43,.47,.16,0,-6.13),
          R(5.69,4.11,2.97,.84,0,-6.51),
          R(7.24,4.21,2.64,.81,0,-6.54),
          R(8.44,2.66,1.42,.52,0,-6.63))
    for s in (-1,1):
        for i in range(3):
            x=s*(.71+.72*i)
            taper(body,('white','milk'),
                  (x,7.83-i*.31,-6.29+i*.27,1.74,1.91),
                  (x*1.32,6.21-i*.33,-7.53+i*.71,1.61,1.85),
                  (x*1.47,5.31-.53*i,-8.79+1.16*i,.14))
            taper(body,('milk','white'),
                  (x,6.19-i*.34,-6.19+i*.47,1.71,1.66),
                  (x*1.24,5.36-i*.39,-7.14+i*.38,1.43,1.46),
                  (x*1.39,3.84-.31*i,-7.77+.39*i,.086))
        for k in range(5):
            x=s*(1.44+.211*k)
            y=9.47-.61*k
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
    r=Rig('field/cinderfox',COPPER,dict.fromkeys(('tongue','blaze','heat','light'),'glow'))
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
