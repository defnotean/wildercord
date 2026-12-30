"""Antler Wood. A fawn's spotted shoulder, a russet winter ruff and
living glass in a rising lyre, carried on four long metacarpals.
"""
from math import cos, sin
from rig_art import Rig
from carving import ring as R, bands, bevel, strip
from encounter_sculpture import keel, taper, cross
from wild_sculpture import side, eye, highlight

HART={
    'ink':'110918 170d1e 2c1622',
    'sole':'130f1c 261621 412431',
    'hoof':'23141b 422428 6c4040',
    'heel':'3d1727 6a2d25 9c522e',
    'bark':'45141d 6a2321 902c1e a33820 c45123',
    'fox':'893021 a73d1c ca5020 d86523 ed8328',
    'bronze':'893a1d e7792b ffb144',
    'honey':'bf602d f39846 ffc266',
    'mane':'32151f 641d22 832824 9c3721 b95528',
    'brindle':'702720 8b3820 a24123 ac5226 c06526',
    'blush':'8f3d30 c26644 ee957b',
    'ear':'56202a 73302b 913d31',
    'throat':'9c513b c68052 eda965 ffc875 ffe3ae',
    'cream':'b97b50 e6ac73 f5c78e ffdb9f fff0cc',
    'white':'d8a879 ffe6bc fffade',
    'lip':'73212c 99403c b85b44',
    'rose':'b04b49 d97761 e89274',
    'glass':'07998b 1db59f 1aebcd 65ffe6 bffffa',
    'jade':'19b897 45eed0 67ffe2 a2fff4 e4ffec',
    'shallows':'008072 08be9b 64fcc7',
    'dew':'93f8e1 b9ffed d6fff2 f9fff1 fffffa',
    'ice':'82ecdd d5fff4 ffffff',
    'glint':'ffffe7 fffff8 ffffff',
}


def glass(antler,s):
    # Front tines lift towards the animal's nose. Farther up the beam
    # the back fork doubles back and encloses the arc of the moon.
    # Both beams turn out from the brow. A few degrees between the
    # sides keep the tips distinct when one is seen through the other.
    angle=.191 if s>0 else .273
    c,sn=cos(angle),sin(angle)

    def crown(x,y,z,*extra):
        u,v=x-1.65,z+12.45
        return (s*(1.65+c*u+sn*v),y,-12.45-sn*u+c*v,*extra)

    def paint(material,*sites):
        taper(antler,material,*(crown(*p) for p in sites))

    def branch(*points):
        paint(['glass' if k==0 and points[0][3]>.83 else
                       'dew' if k==len(points)-2 else 'jade' for k in range(len(points)-1)],
              *((x,y,z,w*1.13,w*.93) for x,y,z,w in points))

    branch((1.66,26,-12.67,1.19),(2.16,27.78,-11.92,1.21),
           (3.63,29.17,-10.32,1.12),(4.84,29.66,-9.23,.96),
           (6.23,29.83,-8.43,1.02),(8.33,30.2,-6.74,1.09),
           (9.62,31.31,-5.63,.89),(10.14,33.55,-5.41,.76),
           (9.84,35.43,-6.11,.61),(8.91,36.88,-7.46,.48),
           (7.51,37.91,-9.71,.087))
    branch((2.63,28.29,-11.47,.64),(2.93,29.86,-11.77,.54),
           (2.82,31.33,-12.27,.071))
    branch((4.76,29.48,-9.58,.74),(5.88,31.26,-9.87,.56),
           (6.12,32.26,-10.92,.47),(5.96,33.91,-11.41,.09))
    branch((6.96,30,-7.93,.79),(7.97,31.13,-7.94,.63),
           (8.57,32.19,-8.31,.44),(8.71,33.74,-8.83,.091))
    branch((6.36,29.85,-8.41,.71),(8.72,29.19,-8.77,.68),
           (10.71,29.13,-9.49,.51),(12.51,29.91,-10.11,.088))
    branch((8.29,30.29,-6.66,.99),(10.28,30.53,-4.76,.87),
           (11.81,31.27,-3.92,.62),(12.74,32.37,-3.31,.46),
           (13.31,33.51,-2.91,.1))
    branch((10.21,30.51,-4.79,.63),(11.57,30.13,-3.19,.49),
           (13.31,30.26,-2.26,.31),(14.03,30.74,-1.89,.079))
    branch((9.59,31.21,-5.55,.81),(10.91,33.07,-4.12,.71),
           (11.39,34.63,-3.97,.57),(11.16,35.89,-3.92,.41),
           (10.53,36.99,-4.19,.091))
    branch((10.11,33.6,-5.5,.74),(9.41,34.79,-4.08,.57),
           (8.54,36.21,-3.06,.39),(7.96,37.53,-2.91,.11))
    branch((9.74,35.39,-6.14,.56),(9.97,36.73,-6.31,.39),
           (10.49,37.66,-6.24,.11))
    # Pale refractions form an irregular rail on both faces of each
    # beam, crossing the short ridges on the outside of each fork.
    paint(('dew','ice','dew','ice','dew','ice','ice','dew'),
          (1.99,26.76,-13.12,.067),(2.51,27.81,-12.28,.24),
          (3.87,29.19,-10.79,.18),(4.96,29.69,-9.71,.21),
          (6.49,29.86,-8.83,.21),(8.59,30.23,-7.13,.21),
          (9.89,31.27,-5.97,.21),(10.32,33.53,-5.69,.17),
          (10.01,35.41,-6.33,.089))
    paint('ice',(8.69,30.41,-6.89,.13),(10.59,30.58,-5.13,.21),
          (12.03,31.39,-4.16,.16),(13.23,33.26,-3.13,.061))
    paint('ice',(4.67,29.94,-9.41,.13),(5.69,31.26,-9.98,.17),
          (5.96,32.29,-11.03,.087),(5.89,33.66,-11.39,.039))
    # Unbroken hairline highlights bend with each taper.
    for x,y,z,u,v,w in [(2.11,27.39,-12.49,3.36,28.92,-10.99),
                         (3.63,29.28,-10.99,6.29,29.97,-8.98),
                         (6.51,29.92,-8.93,8.31,30.3,-7.28),
                         (9.86,31.42,-6.01,10.29,33.41,-5.74),
                         (10.29,33.41,-5.74,9.97,35.39,-6.32)]:
        antler.beam('ice',crown(x,y,z),crown(u,v,w),.139,.16,.012)
    for k,(x,y,z) in enumerate([(3.84,29.23,-10.71),(6.67,30.06,-8.11),
                                (8.69,30.17,-6.77),(10.05,32.37,-5.76)]):
        bevel(antler,'ice',*crown(x+.21,y+.14,z-.13),.39,.36,.38,rz=s*(21+9*k))
        if k<3:
            bevel(antler,'dew',*crown(x+.39,y+.16,z-.39),.19,.17,.19,rz=-s*27)


def face(neck):
    h=neck.joint('head',0,23.79,-10.13)
    keel(h,'fox',(-8.84,0,24.17,3.19,3.81,.31),
         (-10.16,0,24.12,5.37,5.62,.28),(-11.94,0,24.09,6.13,5.92,.26),
         (-13.67,0,24.06,5.79,5.23,.29),(-14.97,0,23.61,4.31,3.74,.31),
         (-16.04,0,23.37,3.53,2.96,.31),(-18.21,0,23.04,2.76,2.15,.28))
    keel(h,('throat','cream','white','cream'),(-11.14,0,22.13,4.63,1.77,.23),
         (-12.83,0,22.16,5.39,2.11,.23),(-14.92,0,22.42,4.33,1.96,.23),
         (-16.71,0,22.35,3.53,1.53,.26),(-18.29,0,22.36,2.66,.83,.23))
    keel(h,'ink',(-17.92,0,23.43,2.54,1.33,.31),(-18.64,0,23.38,2.69,1.41,.31),
         (-19.19,0,23.28,1.47,.93,.24))
    bevel(h,'white',0,24.14,-18.42,1.41,.22,.52,.26)
    keel(h,'hoof',(-18.43,0,22.91,2.62,.54,.31),(-18.87,0,22.97,2.17,.49,.29),
         (-19.14,0,23.07,1.29,.43,.26))
    # A visible tongue only when the jaw opens over the grass.
    tongue=h.joint('tongue',0,22.19,-17.61)
    keel(tongue,('lip','rose','rose'),(-17.29,0,22.17,1.56,.36,.33),
         (-18.41,0,22.11,1.06,.31,.28),(-19.08,0,21.91,.81,.21,.31),
         (-19.27,0,21.91,.53,.14,.27))
    tip=h.joint('jaw',0,22.16,-12.02)
    keel(tip,'cream',(-12.1,0,21.68,3.42,1.22,.24),(-16.29,0,21.54,3.16,1.18,.31),
         (-18.17,0,21.86,2.14,.57,.31))
    for s in (-1,1):
        taper(h,'hoof',(1.47*s,22.39,-18.25,.17),(1.82*s,22.19,-16.13,.133),
              (2.12*s,22.27,-15.19,.08))
        bevel(h,'ink',s*1.21,23.41,-18.72,.36,.42,.49,.28,ry=-s*24,rz=s*31)
        highlight(h,'glint',s*.71,23.71,-18.93,.37,.21,.14,s*18)
        eye(h,s,2.68,24.57,-13.91,1.31,2.29,29,'shallows',sweep=1.11)
        taper(h,'honey',(s*1.87,24.47,-15.48,.19),
              (s*2.44,25.28,-14.41,.49),(s*2.83,25.89,-12.69,.51),
              (s*2.99,25.64,-10.86,.12))
        taper(h,'white',(s*2.11,24.43,-15.19,.27),(s*2.51,25.35,-14.41,.49),
              (s*2.84,25.79,-12.69,.44),(s*2.91,25.74,-11.51,.09))
        taper(h,'cream',(s*2.13,23.76,-14.82,.23),(s*2.92,23.79,-13.66,.39),
              (s*3.27,23.81,-12.51,.076))
        # The warm hollow under the eye is a continuation of the
        # lower cheek. Five pale flecks break up the mask on each side.
        keel(h,('bark','fox','fox','bronze'),
             (-9.63,s*3.56,23.89,.11,.12,.31),
             (-10.74,s*3.19,23.93,1.26,1.99,.28),
             (-11.99,s*2.91,23.87,1.31,2.11,.27),
             (-13.29,s*2.71,23.37,.87,1.63,.33),
             (-14.54,s*2.33,23.42,.094,.34,.31))
        for k,(x,y,z,size) in enumerate([(3.53,23.92,-11.91,.47),(3.81,24.24,-10.87,.46),
                                         (3.66,23.41,-11.08,.53),(3.33,23.46,-12.63,.42),
                                         (3.14,23.17,-13.43,.33)]):
            bevel(h,'white' if k!=1 else 'cream',s*x,y,z,.33,size,size*1.13,.17,ry=s*17,rx=-29)
            if k%2==0:
                bevel(h,'cream',s*(x+.063),y+.13,z+.21,.23,size*.66,size*.71,.14,ry=s*19)
        taper(h,'fox',(s*2.63,23.67,-11.29,1.11),(s*3.22,23.46,-10.21,1.19),
              (s*4.19,23.13,-8.67,.07))
        taper(h,('throat','cream','white'),(s*2.19,22.89,-13.84,1.17),
              (s*2.87,22.86,-12.63,1.03),(s*3.24,22.64,-11.31,.96),
              (s*3.99,21.69,-9.37,.071))
        taper(h,'cream',(s*2.19,22.43,-13.59,1.31),(s*3.07,22.29,-11.37,1.06),
              (s*3.73,21.31,-10.09,.084))
        ear=h.joint('ear_'+side(s),2.13*s,25.38,-10.39)
        cross(ear,('bark','fox','mane','mane'),s,(2,25.17,-10.71,1.49,1.13,.25),
              (3.84,25.61,-9.69,2.56,1.39,.31),(5.44,26.39,-8.89,2.47,1.17,.29),
              (6.47,27.11,-8.19,1.71,.93,.32),(7.19,27.93,-7.31,.37,.34,.24))
        cross(ear,('ear','blush','blush','cream'),s,(2.58,25.39,-11.09,.83,.63,.28),
              (3.98,25.71,-10.36,1.63,.69,.32),(5.41,26.39,-9.41,1.64,.64,.27),
              (6.19,26.91,-8.78,.99,.47,.29),(6.73,27.66,-8.13,.16,.24,.28))
        for k in range(3):
            x=2.69+.37*k
            y=25.39-.19*k
            z=-11.29+.21*k
            taper(ear,'cream',(x*s,y,z,.31,.21),((x+.67)*s,y+.26,z+.09,.34,.31),
                  ((x+1.73)*s,y+.77-.17*k,z+.71,.076))
        horn=h.joint('horn_'+side(s),1.65*s,26.26,-12.45)
        bevel(h,'hoof',s*1.67,26.49,-12.37,1.66,.68,1.71,.31,rz=-s*21)
        bevel(h,'glass',s*1.77,26.81,-12.32,1.43,.73,1.39,.29,rz=-s*21)
        glass(horn,s)
        taper(h,'fox',(s*.47,26.44,-12.61,1.27),(s*.67,27.22,-11.94,.86),
              (s*.49,27.97,-11.29,.09))


def collar(body):
    n=body.joint('neck',0,16.23,-6.19)
    bands(n,('bark','brindle','fox','bark'),
          R(13.21,5.98,5.67,1.69,0,-6.28),
          R(16.73,7.68,7.46,2.26,0,-6.65),
          R(19.59,6.49,6.37,1.91,0,-8.19),
          R(22.64,5.31,5.09,1.41,0,-9.48),
          R(25.1,4.39,4.23,1.33,0,-10.37))
    # Two combs of long guard hair. The upper one turns with the
    # poll, the lower one follows the shoulder and lies flat to graze.
    mane=n.joint('nape',0,22.61,-7.91)
    bib=n.joint('hackle',0,18.61,-5.81)
    for s in (-1,1):
        for i in range(5):
            z=-8.83+1.29*i
            y=24.31-i*1.71
            x=s*(.69+i*.23)
            comb=mane if i<2 else bib
            taper(comb,('mane','bark','brindle'),
                  (x,y,z,1.96,2.23),(x*1.24,y-.91,z+1.91,1.99,2.36),
                  (x*1.43,y-1.86,z+3.34,1.14,1.61),
                  (x*1.58,y-1.77+.31*(i%2),z+4.81,.079))
            taper(comb,('fox','bronze'),
                  (x*1.49,y-.39,z+1.41,.76,.94),(x*1.71,y-1.23,z+3.21,.49,.81),
                  (x*1.83,y-1.51+.26*(i%2),z+4.31,.064))
        for i in range(4):
            z=-9.24+.97*i
            y=23.49-i*1.84
            x=s*(2.24+i*.26)
            taper(n,('brindle','bark','mane'),
                  (x,y,z,2.03,2.47),(x*1.17,y-1.34,z+.51,1.84,2.24),
                  (x*1.31,y-2.58,z+1.74,1.31,1.86),
                  (x*1.34,y-3.27,z+3.39+.56*(i%2),.073))
            taper(n,'fox' if i%2==0 else 'brindle',
                  (x*1.29,y-.83,z+.46,.86,.98),
                  (x*1.46,y-1.53,z+1.29,.71,.88),
                  (x*1.57,y-2.63,z+2.47,.081))
            taper(n,'bronze' if i%2 else 'bark',
                  (x*1.31,y-.83,z+.46,.53),(x*1.61,y-1.76,z+1.88,.061))
        for i in range(3):
            x=s*(1.37+.31*i)
            y=22.39-i*1.97
            z=-10.56+i*.49
            taper(n,('cream','white','cream'),
                  (x,y,z,2.29,2.39),(x*1.29,y-1.83,z-1.23,1.86,1.94),
                  (x*1.36,y-3.34,z-1.91,1.03,1.27),
                  (x*1.21,y-4.39,z-2.61,.087))
            taper(n,('white','cream'),
                  (x*1.41,y-.83,z-.16,1.32),
                  (x*1.74,y-1.99,z-.73,1.14,1.39),
                  (x*1.89,y-3.01,z-1.42,.11))
            taper(n,('fox','brindle'),
                  (x*1.63,y+.33,z+1.64,1.41),
                  (x*1.76,y-1.43,z+1.24,1.39,1.64),
                  (x*1.99,y-3.64,z+1.49,.12))
    bands(n,('throat','cream','white'),
          R(13.21,2.36,1.06,.43,0,-9.68),
          R(16.62,4.54,2.57,.87,0,-9.81),
          R(20.36,4.29,2.11,.93,0,-10.86),
          R(22.46,3.59,1.19,.51,0,-11.78))
    for i in range(3):
        x=(i-1)*1.3
        taper(n,('cream','white'),(x,19.18,-11.24,1.72),
              (x*1.23,16.61,-11.6,1.62),(x*1.14,12.18+abs(x)*.81,-11.19+abs(x)*.59,.14))
    face(n)


def legs(root,s,hind):
    # Ground contact is the whole cloven foot. The fetlock sits a
    # little behind it so the two toes can roll off the turf together.
    x=s*(2.49 if hind else 2.26)
    z=6.48 if hind else -6.51
    y=14.29 if hind else 13.34
    k=1 if hind else -1
    tag=('rear_' if hind else 'fore_')+side(s)
    leg=root.joint(tag,x,y,z)
    knee=7.48 if hind else 7.06
    bands(leg,('heel','fox','brindle'),
          R(knee,1.42,1.56,.46,x,z+k*1.13),R(knee+1.47,1.91,2.54,.64,x,z+k*.91),
          R(y-.77,3.27 if hind else 2.74,4.59 if hind else 3.09,.91,x,z),
          R(y+2.11,2.56,2.91,.83,x,z+.2))
    shin=leg.joint(tag+'_shin',x,knee,z+k*1.13)
    bands(shin,('heel','hoof','heel'),
          R(1.66,1.24,1.35,.44,x,z),R(3.21,1.07,1.21,.36,x,z),
          R(knee-.43,1.29,1.42,.39,x,z+k*1.11),R(knee+.49,1.56,1.81,.47,x,z+k*1.14))
    foot=shin.joint(tag+'_hoof',x,1.77,z)
    bands(foot,('sole','hoof','heel'),
          R(.03,1.78,2.21,.51,x,z-.38),R(.61,1.84,2.26,.49,x,z-.37),
          R(1.19,1.49,1.71,.46,x,z-.09),R(1.91,1.22,1.46,.39,x,z))
    bevel(foot,'ink',x,.41,z-1.49,.16,.73,.16,.21,rx=7)
    if hind:
        strip(leg,'cream',(x*1.26,y-.24,z-1.81),(x*1.34,y-2.13,z-.91),.63,.51,end=(.09,.18))


def lumen_stag():
    r=Rig('field/lumen_stag',HART,dict.fromkeys(('glass','jade','dew','ice','shallows'),'glow'))
    b=r.root.joint('body',0,14.34,0)
    keel(b,('brindle','fox','bark','brindle','fox','bark'),
         (9.42,0,14.19,5.23,5.49,.31),(7.17,0,14.53,8.03,8.65,.29),
         (4.27,0,14.59,7.74,8.39,.32),(1.46,0,14.88,7.07,7.54,.29),
         (-2.41,0,14.41,7.72,8.46,.31),(-6.09,0,14.36,8.11,9.81,.27),
         (-8.91,0,14.49,5.71,6.82,.31))
    keel(b,'cream',(5.96,0,11.34,3.72,2.07,.26),
         (1.04,0,11.74,4.22,2.09,.24),(-2.91,0,10.96,4.32,2.26,.31),
         (-6.36,0,10.17,4.19,1.91,.28))
    tail=b.joint('tail',0,17.21,8.28)
    taper(tail,('brindle','cream','white'),(0,17.1,8.21,1.76),
          (0,16.44,9.92,2.54,2.17),(0,14.31,11.11,1.89),
          (0,12.56,11.08,.23))
    for s in (-1,1):
        legs(r.root,s,False)
        legs(r.root,s,True)
        for i,(x,y,z,w) in enumerate([(3.93,15.63,7.09,.63),(3.83,16.45,5.61,.48),
                                        (3.89,15.31,4.64,.73),(3.91,14.41,5.69,.48),
                                        (3.72,15.63,2.71,.53),(3.58,16.09,1.69,.29),
                                        (3.94,15.9,-3.28,.57),(4.01,16.27,-4.86,.67),
                                        (4.11,14.54,-5.13,.41),(4.06,15.27,-6.07,.57)]):
            bevel(b,'white' if i%3 else 'throat',x*s,y,z,.31,w*1.41,w,.23,rx=-24)
            if i%2:
                bevel(b,'bronze',x*s,y-.83,z+.41,.26,.36,.31,.19)
    collar(b)
    # Standalone idle clip for geometry viewers. In the field the
    # articulated solver follows the animal's live watch and graze.
    idle=r.clip('idle',3.51,True)
    idle.sway('neck',(1.4,0,0))
    idle.sway('head',(.76,3.1,1.08),.32)
    idle.sway('tail',(8.4,0,0),.17,cycles=3)
    return r
