"""The sixteen named swords. Dimensions in rig pixels, measured from the leading knuckles.

Every blade is forged by lofting cross sections along its spine and setting
separate ferrules, gems and quillons. The Master uses these faces directly.
The dropped weapon and players use a voxel casting of the same solid. Neither
mesh is produced from the small inventory sprite.
"""
import json
import math
from PIL import Image

import forged_weapon_art as smith
from regalia_art import SCHOOLS, rgb


# blade shadow, plane, bevel, polished edge, lining, metal, glint, leather,
# channel, hot, jewel.  Keep the material indices in sync with MasterBlade.
DARK, FACE, BEVEL, EDGE, BLACK, METAL, GOLD, GRIP, RUNE, HOT, STONE = range(11)
GILT = '613225 c77b36 ffdc83'
STEEL = '37344a 9394af e2e5ff'
PALE = '534b67 90accc f2feff'
COPPER = '492633 a34d32 f9a759'

# Deliberately independent of the effect colour. A hot edge needs to keep
# contrast with an aura in the same hue.
ALLOYS = {
    'ember':    ('28162b 58263b a76467 ffcdaa', GILT,  '642339 f94911 ffd642 ff871c'),
    'gale':     ('16444f 3e8489 9bdcd9 f4ffed', PALE,  '194550 36cba1 b5ffb3 03b579'),
    'stone':    ('342330 654541 9e7560 dec8a1', GILT,  '593d37 f07015 ffc245 ff7616'),
    'rime':     ('173575 3077be 86d2f7 f0ffff', PALE,  '1e3272 2d9ff7 a6ffff 5be5ff'),
    'thunder':  ('7e3f1d ca791c ffc02d fff9aa', GILT,  '302743 ffee2c fffff1 ffa409'),
    'verdant':  ('14362c 236438 62a434 c5ef61', GILT,  '223d29 95e345 f6f996 ed376d'),
    'hollow':   ('1d142c 46235a 7f4e8e d98fda', STEEL, '352044 a736fc ffa4ff c633ff'),
    'starlit':  ('0b0f38 161964 5146a5 bab2ff', GILT,  '162669 6647e9 fff8dc f9ac33'),
    'hourglass':('603a36 a76b3e f1c783 fff3d1', GILT,  '532828 ff9a31 fffacf ffb431'),
    'crimson':  ('240f27 6b1237 bb3045 ffb79c', COPPER,'30152b dd0f34 ff8b65 fb102e'),
    'tide':     ('072c5b 0768a7 2db2d8 c4fbff', PALE,  '102e54 1fbde5 b8ffff 007bfd'),
    'iron':     ('2c2338 51485e 978092 ffcfb2', STEEL, '392d38 b79ca1 f7ede2 efd2c7'),
    'dune':     ('813725 be5b26 f7983a ffe7a1', GILT,  'a41e2c ffaa34 fff59f ff5b27'),
    'echo':     ('0a3149 096577 3aa8a6 c3fff2', PALE,  '163046 22d2be abffed 21ffc2'),
    'dawn':     ('955029 ef9a38 feda8e fff8da', GILT,  '9f3820 ffb018 fffff0 ff6b0e'),
    'venom':    ('271630 4c2957 905184 d29fc1', GILT,  '501e4d 89c905 ebff56 a7ed14'),
}


def swatch(code, seed):
    """Small stepped hammer marks and a polished band running across each facet."""
    tile = Image.new('RGBA', (32,32))
    color = rgb(code)
    for y in range(32):
        for x in range(32):
            r = ((x//2*17+y//2*39+seed*47) ^ (y*x//17+seed)) % 13
            stripe = (y+x//3+seed*3)%24
            shade = (.8 if x<3 else .9 if x<8 else 1.03 if x>23 else 1)
            shade += (.18 if stripe<2 else .065 if stripe<6 else 0) + (r-6)*.009
            if (x+2*y+seed)%31==2 and r<6:
                shade += .16
            tile.putpixel((x,y),tuple(min(255,round(c*shade)) for c in color)+(255,))
    return tile


# Viewed along the handle, +Z is the face, +Y the point. A hollow-ground
# centre, two rails, two bevels and a sharp spine on either edge.
GROOVE = [(-1,0),(-.62,.74),(-.25,1),(-.13,.73),(.13,.73),(.25,1),(.62,.74),(1,0)]
CUT = [EDGE, FACE, BEVEL, RUNE, BEVEL, FACE, EDGE]
RIDGE = [(-1,0),(-.6,.7),(0,1),(.6,.7),(1,0)]
CHISEL = [EDGE, FACE, BEVEL, EDGE]
FRAME = [GOLD, BLACK, METAL, GOLD]
GEM = [RUNE, STONE, HOT, STONE]


class Forge:
    def __init__(self,name):
        self.name = name
        self.points = []
        self.faces = []
        self.lookup = {}

    def point(self, x, y, z):
        p = tuple(round(c,4) for c in (x,y,z))
        if p not in self.lookup:
            self.lookup[p] = len(self.points)
            self.points.append(p)
        return self.lookup[p]

    def loft(self, path, section=RIDGE, materials=CHISEL, z=0, curve=False):
        """Rows are (height, centre, half-width, half-depth[, depth offset]).
        Straight stations let teeth overlap the preceding cut. For quillons
        the profile is normal to the smoothed tangent of the chosen path.
        """
        assert len(section)==len(materials)+1
        ring = section+[(u,-v) for u,v in section[-2:0:-1]]
        mats = materials+materials[::-1]
        n = len(ring)
        last = None
        closed = curve and path[0]==path[-1]
        for i,(y,x,w,d,*offset) in enumerate(path):
            zz = z+(offset[0] if offset else 0)
            assert w>0 and d>0
            a,b = 1,0
            if curve:
                y0,x0 = path[-2 if closed and i==0 else max(i-1,0)][:2]
                y1,x1 = path[1 if closed and i==len(path)-1 else min(i+1,len(path)-1)][:2]
                size = math.hypot(x1-x0,y1-y0)
                a,b = (y1-y0)/size, (x0-x1)/size
            current = [self.point(x+w*u*a,y+w*u*b,zz+v*d) for u,v in ring]
            for j,mat in enumerate(mats):
                k = (j+1)%n
                if last:
                    self.faces.append((mat,last[j],last[k],current[k],current[j]))
                if not closed and (i==0 or i==len(path)-1):
                    mid = self.point(x,y,zz)
                    p,q = (current[j],current[k]) if i else (current[k],current[j])
                    self.faces.append((mat,p,q,mid,mid))
            last = current

    def sword(self, path, mats=CUT):
        self.loft(path,GROOVE,mats)

    def trim(self, coords, materials=FRAME, z=0):
        self.loft([(y,x,w,d) for x,y,w,d in coords],RIDGE,materials,z,True)

    def barb(self, x,y, u,v, w, colors=FRAME, z=0, swell=.28):
        self.trim([(x,y,w*.56,w*.52),(x+(u-x)*swell,y+(v-y)*swell,w,w*.87),
                   (u,v,.035,.035)],colors,z)

    def stone(self, x,y, w,h, depth=1.6, z=0, colors=GEM):
        self.loft([(y-h,x,.035,.035),(y,x,w,depth),(y+h,x,.035,.035)],
                  RIDGE,colors,z)

    def circle(self, x,y, r,b, z=0, mats=FRAME, start=0, end=360, count=14):
        path = []
        for i in range(count+1):
            a = math.radians(start+(end-start)*i/count)
            path.append((x+r*math.cos(a),y+r*math.sin(a),b,b))
        if end-start==360:
            path[-1] = path[0]
        self.trim(path,mats,z)

    def pair(self, path, colors=FRAME, z=0):
        for s in (-1,1):
            self.trim([(s*x,y,w,d) for x,y,w,d in path], colors,z)

    def hilt(self, large=False):
        # An octagonal leather core, bindings, a deep rear balance and two
        # flat collars. -4.6 is the second hand. Keep the palm clear at 0.
        width = 1.11 if large else .96
        handle = [(-1,0),(-.77,.75),(0,1),(.77,.75),(1,0)]
        self.loft([(-7.25,0,width,width),(2.98,0,width,width)],handle,[BLACK,GRIP,GRIP,BLACK])
        for i in range(7):
            y = 1.5-i*1.25
            w = width+.07
            self.loft([(y,0,w,w),(y+.31,0,w,w)],handle,[METAL,BLACK,METAL,BLACK])
        for y,side in [(2,1),(-6.5,-1)]:
            self.loft([(y,0,1.18,1.18),(y+side*.45,0,1.64,1.54),(y+side*.94,0,1.23,1.22)]
                      [::side], handle, [BLACK,METAL,GOLD,METAL])
        self.stone(0,-8.25,1.78,2.16,1.55,colors=FRAME)
        self.stone(0,-8.32,.93,1.13,1.88)
        if self.name=='hourglass':
            return
        self.stone(0,3.75,2.34,2.61,1.87,colors=FRAME)
        self.stone(0,3.75,1.32,1.75,2.28)


def ember(f):
    # A flamberge with one dark, scalloped back and a burning edge.
    path = [(3.7,0,2.45,1.14),(6,0,2.9,1.16)]
    for j in range(4):
        y = 6+j*7.7
        w = 3.5-j*.24
        path.extend([(y+.9,-.56,w,1.15),(y+3,1.05,w-.58,1),(y+5.3,1.46,w-.7,.93),(y+7.3,.12,w-.09,1.04)])
    f.sword(path+[(39.5,.98,1.9,.86),(42,.64,1.03,.61),(44,-.25,.026,.034)],
            [EDGE,DARK,FACE,HOT,RUNE,FACE,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,4,.68,.78),(3.9,3.5,1.07,1.18),(5.98,4.27,1.16,.94),
            (6.17,6.04,.75,.7),(5.51,7.63,.035,.035)])
    for s in (-1,1):
        f.barb(s*3.7,3.51,s*3,1.39,.72)
        f.barb(s*5.5,4,s*7.2,3.23,.78)


def gale(f):
    # Light inward recurve, falcon feathers gathered around a square cut emerald.
    f.sword([(3.8,0,2,1),(6,-.91,2.9,1),(10,-1.55,2.75,.85),(15,-1.17,2.53,.84),
             (20,.55,2.32,.81),(21,.89,2.86,.8),(24,1.81,2.29,.72),(30,3.2,1.86,.69),
             (35,3.41,1.49,.68),(39,2.71,1.01,.57),(42.5,1.5,.03,.035)],
            [EDGE,FACE,DARK,HOT,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    for s in (-1,1):
        for k in range(4 if s==1 else 6):
            v = math.radians(26*k-42)
            f.trim([(s*1.48,3.6,.66,.54),(s*(4.13+.35*math.cos(v)),3.5+2.1*math.sin(v),.78,.77),
                    (s*(4.15+3.5*math.cos(v)),4.9+4.8*math.sin(v)+k*.56,.035,.035)],
                   [METAL,GOLD,BEVEL,EDGE],.19*k)


def stone(f):
    # A split basalt slab. Short, separate plates rise and fall along each fissure.
    f.sword([(3.5,0,3.97,1.33),(10,.16,4.06,1.31),(30,-.21,3.06,1.23),
             (41,0,2.7,1),(45,.11,.03,.05)],[BEVEL,DARK,RUNE,HOT,RUNE,DARK,BEVEL])
    for s in (-1,1):
        for k in range(5):
            y = 5.13+k*7.13+(1 if s==1 else 0)
            w = 2.13-.145*k
            x = s*(w+.55)
            f.loft([(y,x,.32,.5),(y+1.55,x,w,1.5),(y+5.72,x,w+.19,1.58),
                    (y+7.65,x-.52*s,w*.72,1.37)],RIDGE,[BEVEL,DARK,FACE,BEVEL])
    f.stop = len(f.faces)
    f.pair([(0,3.7,1.28,1.6),(4.6,3.19,.99,1),(6.1,3.6,1.27,1.52),(6.75,3.76,.73,.9)])
    for s in (-1,1):
        f.barb(s*3.9,3.33,s*2.74,.91,.84)


def rime(f):
    path = [(4,0,2.27,1)]
    for i in range(4):
        y = 7+i*6.7
        w = 2.75-.19*i
        path.extend([(y,0,w-.61,.87),(y+.86,0,w,1.12),(y+1.2,0,w+.18,1.1),(y+3,0,w-.45,.92)])
    f.sword(path+[(33.79,0,1.43,.88),(34.5,0,2.15,1),(44.65,0,.03,.04)])
    f.stop = len(f.faces)
    for s in (-1,1):
        for x,y,w in [(5,10,1.08),(8,6.85,1.36),(6.87,1.2,1.03),(2.8,.33,.67)]:
            f.barb(.86*s,3.9,x*s,y,w)
    for y in (11,18,25,32):
        f.stone(0,y,.71,1.42,1.11,colors=[RUNE,HOT,HOT,RUNE])


def thunder(f):
    # Repeated projecting lightning steps, with a visibly continuous channel.
    f.sword([(3.9,0,2.59,1),(8,.52,2.35,.9),(10,1.25,3.01,1),
             (10.6,-1.14,3.64,1.24),(12.6,-.99,2.75,.91),(19,1.53,2.5,.88),
             (21,2.58,2.87,1),(20.67,-.53,3.76,1.21),(22.8,-.14,2.7,1),(31,2.62,1.86,.8),
             (32.15,3.13,2.46,1),(31.94,.48,2.99,1.1),(34,.92,1.97,.95),(44,3.33,.03,.05)],
            [EDGE,BEVEL,DARK,HOT,RUNE,FACE,EDGE])
    for x,y,w in [(0,13,4.82),(1,23,4.8),(1.44,33,3.73)]:
        f.barb(x,y,-w+.2,y-4.4,1.32,CHISEL)
    f.stop = len(f.faces)
    f.pair([(0,3.77,.7,.71),(4.3,3.57,.91,.93),(6.1,3.9,1.58,1.19),(5.66,6.72,.03,.06)])
    for s in (-1,1):
        f.barb(5.11*s,4.05,7.62*s,2.86,1)


def verdant(f):
    f.sword([(4,0,3.9,1),(8,-.37,3.04,1.07),(14,.2,4.3,1.15),
             (18,.69,3.1,1.04),(20,.4,3.78,1.02),(23,-.23,2.98,1),
             (28,-.22,3.91,1.11),(30,-.1,3.25,.93),(35,.44,2.43,.88),
             (36,.64,2.84,.87),(43.5,1.23,.04,.06)])
    f.stop = len(f.faces)
    for s in (-1,1):
        f.trim([(-s*1.46,4.74,.41,.43),(s*2,8,.55,.44),(s*2.17,10,.4,.41),
                (-s*2.83,15,.47,.39),(-s*3.97,17,.35,.32),(-s*1.18,21,.1,.11)],
               [BLACK,METAL,GOLD,GOLD],s*1.14)
        for x,y,a,b in [(2.75,2,6.51,.21),(2.2,7.86,5.5,9.1),(-3.73,17.7,-5.6,20.85)]:
            f.barb(x*s,y,a*s,b,.84,[BEVEL,FACE,BEVEL,EDGE],s*1.29)
        for y in (19,25,31):
            f.barb(0,y,s*2.75,y+3,.22,[BEVEL,BEVEL,HOT,GOLD],s*.88)
    f.pair([(0,3.68,.8,.6),(3.58,3.76,1.05,.88),(5.9,5.22,.63,.51),(7.18,4.51,.04,.05)])


def hollow(f):
    # Suspended obsidian fragments alternate either side of a violet filament.
    f.loft([(4,0,.36,.35),(38,0,.36,.35)],RIDGE,[RUNE,HOT,HOT,RUNE])
    for j in range(4):
        y = 7+j*8.64
        w = 2.94+j*.07
        f.loft([(y,-1.9,.13,.14),(y+2,-.47,1.86,1.21),(y+4,0,w,1.3),(y+5.88,1,1.93,1),
                (y+8.74,1.98 if j<3 else .65,.04,.044)],RIDGE,[EDGE,FACE,DARK,BEVEL])
        if j in (1,2):
            f.barb(-1.67,y+3.7,-3.53,y+7.66,.98)
    f.stop = len(f.faces)
    f.pair([(0,3.57,.76,.78),(3.72,3.24,.97,1),(5.43,4.45,1.43,1.19),
            (5.32,6.48,.7,.55),(4.17,8.33,.03,.05)],[BEVEL,DARK,FACE,EDGE])
    for s in (-1,1):
        f.barb(s*5,4,s*7.24,2,1.2)
        f.barb(s*3.24,3,s*3,1.19,.68)


def starlit(f):
    f.sword([(3.9,0,4,1.26),(8,0,3.05,1.1),(11,0,3.63,1.27),(12.2,0,3.25,1.13),
             (37,0,1.93,.78),(39.1,0,1.55,.73),(43.9,0,.03,.04)],
            [EDGE,FACE,DARK,FACE,DARK,FACE,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.37,.7,1),(3.98,3.48,.79,1.03),(5.97,4.4,1.12,1.13),
            (6.43,6.28,.65,.6),(5.82,8.29,.05,.035)])
    for i,(x,y) in enumerate([(0,7.22),(-1.14,12),(.61,16.26),(.88,19.1),(-.42,23.94),
                              (-.84,28),(.41,32),(-.34,36.5)]):
        r = 1.69 if i==0 else .85 if i in (2,4,7) else .41
        for s in (-1,1):
            d = s*(1.26-.012*y)
            f.stone(x,y,r*.25,r*1.55,.27,d,[GOLD,HOT,HOT,GOLD])
            f.stone(x,y,r,r*.31,.24,d,[GOLD,HOT,HOT,GOLD])


def hourglass(f):
    f.sword([(8.3,0,1.78,1),(10,0,2.96,1.33),(13,0,2.2,1.13),
             (35,0,1.23,.77),(44.6,0,.03,.035)],[EDGE,BEVEL,DARK,GOLD,DARK,BEVEL,EDGE])
    # An open cage on the crossguard with sand trapped at the waist.
    f.stop = len(f.faces)
    f.circle(0,5.13,3.67,.69)
    f.pair([(3.43,5.02,.62,.67),(6.44,5.02,1.26,1.3),(8.38,5.02,.03,.04)])
    for s in (-1,1):
        f.stone(s*5.69,5,.85,1,1.52)
        f.barb(s*3.06,3.44,s*4.77,1.03,.78)
        f.barb(s*3.27,6.68,s*4.67,8.6,.67)
        f.loft([(5.13,0,.13,.13),(5.13+1.69*s,0,1.37,.9),(5.13+1.99*s,0,1.15,.88)]
               [::s],RIDGE,[EDGE,RUNE,HOT,EDGE])
        f.loft([(5.13+1.81*s,0,1.62,.96),(5.13+2.18*s,0,1.67,.96)][::s],RIDGE,FRAME)


def crimson(f):
    path = [(3.75,0,2.55,1.12),(6,.35,3.14,1.32)]
    for i in range(4):
        y = 7.3+7.87*i
        w = 3.21-i*.29
        path += [(y,-.83,w,1.11),(y+2.2,.12,w-.61,.9),(y+3.82,1.13,w-.12,1.04),
                 (y+5.05,1.05,w-.09,1.11),(y+6.37,.12,w-.61,.97)]
    f.sword(path+[(39,-.43,1.47,.82),(41,.64,1.02,.7),(43.67,.5,.05,.03)])
    # Segmented bat-wing quillons.
    f.stop = len(f.faces)
    f.pair([(0,4.02,.74,.85),(3.28,4.13,1.73,1),(5.48,5.53,1.27,.98),(8.67,3.13,.025,.04)],
           [BEVEL,FACE,DARK,EDGE])
    for s in (-1,1):
        f.barb(s*5.7,4.27,s*8.47,.08,1.61,[RUNE,FACE,DARK,BEVEL])
        f.barb(s*3.36,3.53,s*4,.16,1.46,[RUNE,FACE,DARK,BEVEL])
        f.barb(s*4.13,4.29,s*5.47,7.1,1.12,[RUNE,FACE,DARK,BEVEL])


def tide(f):
    f.sword([(3.96,0,3.66,1.29),(8.13,-1.29,2.74,1),(12,-.34,2.85,1.1),
             (15,1.67,2.95,1.24),(20,2.28,2.31,1.08),(23,1.32,2.46,1.03),
             (27,.95,2.69,1.15),(29,1.88,2.91,1.28),(33,2.41,2.47,1.11),
             (39,1.44,1.67,.9),(41.9,.96,1.25,.74),(44.6,.34,.04,.07)])
    for x,y,b in [(-1.11,8,1),(1,18,1.05),(1.11,28,.97),(1.48,36,.7)]:
        f.trim([(x+b*2,y+3*b,.42,.6),(x+1.07*b,y+5*b,1.6*b,1.18),
                (x-1.62*b,y+5.49*b,1.62*b,1.19),(x-3.63*b,y+4.3*b,1.18*b,.94),
                (x-4.15*b,y+2.4*b,.75*b,.71),(x-3.76*b,y+.93*b,.04,.05)],
               [EDGE,METAL,BEVEL,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.54,.83,.98),(3.35,3.57,.97,1.1),(5.13,4.82,1.1,1),
            (6.56,3.58,.74,.8),(6.15,1.48,.04,.06)])
    f.circle(0,3.8,1.98,.48,1.1)


def iron(f):
    f.sword([(3.75,0,3.11,1.39),(8,0,4.18,1.53),(11,0,3.47,1.33),(29,0,3.36,1.35),
             (34,0,3.52,1.41),(39,0,3.26,1.29),(46.5,0,.04,.05)],
            [EDGE,BEVEL,FACE,DARK,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.68,.85,.89),(5,3.37,1.06,1.2),(6.03,3.53,1.11,1.29),
            (6.88,4.06,1.74,1.59),(7.43,5.17,1.17,.99)])
    for y in (8.1,12,35,39):
        f.stone(0,y,.57,1.14,1.69,colors=[BLACK,METAL,HOT,EDGE])
    for s in (-1,1):
        f.stone(5.82*s,3.55,.61,.67,1.57,colors=FRAME)
        for i in range(3):
            f.circle(s*(1.01+.71*i),-6.24-i*1.23,.77,.27,(i%2)*.34,count=7)


def dune(f):
    f.sword([(3.57,0,2.71,1.12),(7,-.32,2.02,.97),(11,.32,2.86,1.14),
             (17,2.71,2.73,1.14),(22,4.18,2.96,1.22),(28,5.04,2.91,1.19),
             (33,4.76,2.67,1.14),(38,3.22,2.15,1.05),(42,1.21,1.11,.74),
             (45.6,-1.77,.025,.03)],[EDGE,BEVEL,FACE,DARK,BEVEL,FACE,EDGE])
    f.stop = len(f.faces)
    f.trim([(-7.41,3,.05,.06),(-6,5.22,1.13,.88),(-3.91,4.3,1,1),(0,3.77,.64,.66),
            (4.18,2.61,1.03,.87),(5.9,3.41,1.13,1.03),(5.48,5.93,.03,.05)])
    # Twin pennants under the basket.
    for sign in (-1,1):
        f.trim([(1,2.14,.74,.27),(2.42,.74,1.21,.33),(5.69,-2.3,1.29,.36),
                (6.59,-3.97,1.33,.32),(5.78,-6.26,1.08,.31),(5.91+sign,-8.92+sign,.06,.09)],
               [METAL,GRIP,GRIP,GOLD],sign*.66)


def echo(f):
    # Light shows through both the tuning fork and the resonator below it.
    f.circle(0,4.22,3.74,.67,mats=[EDGE,RUNE,FACE,EDGE])
    f.steel = len(f.faces)
    for s in (-1,1):
        f.sword([(6.99,s*2.25,.84,.69),(9.22,s*1.42,.74,.61),(12.52,s*2.34,1.97,.98),
                 (14.27,s*2.32,1.22,.86),(39,s*2.18,.91,.72),(43.75,s*1.39,.04,.06)],
                [EDGE,BEVEL,DARK,HOT,RUNE,FACE,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.55,.7,.73),(3.91,2.88,.81,.91),(6.22,4.28,1.28,1.17),
            (6.62,6.53,.89,.65),(5.15,8.72,.03,.04)])
    f.circle(0,3.76,2.3,.39,1.1,[BEVEL,HOT,RUNE,BEVEL])


def dawn(f):
    f.sword([(3.77,0,2.21,1.26),(7.12,0,3.13,1.32),(10.72,0,2.36,1.11),
             (12.6,0,3.03,1.2),(14.21,0,2.49,1.04),(34.13,0,1.85,.91),
             (35.7,0,2.34,1.13),(40,0,2.13,.9),(45,0,.03,.04)],
            [EDGE,EDGE,BEVEL,HOT,GOLD,EDGE,EDGE])
    f.stop = len(f.faces)
    for s in (-1,1):
        for x,y,w in [(9.1,3.7,1.52),(6.8,6.6,.83),(5.29,9.04,1.03),(6.33,.48,.87),(3.47,-.3,.62)]:
            f.barb(s*1.31,3.74,s*x,y,w,[GOLD,METAL,GOLD,EDGE])
    f.circle(0,3.77,2.12,.53,1.24)


def venom(f):
    f.sword([(3.67,0,2.34,1.09),(7,.64,1.97,.94),(10,1.28,2.75,1.14),(13,1.17,1.87,.96),
             (16,.96,2.67,1.08),(18,.47,3.72,1.26),(20,2.04,2.67,1.19),(23.49,2.76,2.13,.96),
             (25.72,2.57,3.07,1.15),(27,2.29,3.38,1.16),(30,3.17,2.59,.98),(35,2.78,1.88,.84),
             (40,1.56,1.24,.61),(44.7,-.93,.04,.05)],
            [EDGE,BEVEL,FACE,DARK,FACE,RUNE,HOT])
    f.stop = len(f.faces)
    # The guard is the lower jaw; a plated snake coils around the tang.
    f.trim([(0,-5.43,.08,.12),(1.54,-3.31,.64,.62),(1.55,-2.15,.8,.63),(-1.44,.06,.76,.72),
            (-1.52,1.47,.81,.76),(1.2,2.63,1,.84),(-1,4.24,.97,.94),(-4.35,4.33,1.27,1.13),
            (-5.91,6.12,1.04,.89),(-5.24,8,1.02,.87),(-3.09,8.49,1.07,1),(-1.64,8.07,.32,.43)],
           [GOLD,METAL,GOLD,BLACK],1.22)
    f.stone(-3.17,8.58,.5,.42,.4,2.07)
    f.barb(-2.55,8.19,-2.23,6.94,.32,CHISEL,1.47)
    f.pair([(0,3.77,.96,.83),(4.23,3.09,1,.9),(6.03,4.02,1.05,1.04),(6.58,5.6,.05,.03)])


DESIGNS = (ember,gale,stone,rime,thunder,verdant,hollow,starlit,hourglass,crimson,tide,iron,dune,echo,dawn,venom)


def cast(f):
    """Project both sides of each triangle and coalesce equal voxels into
    conventional item elements. The grip is at station zero. The final
    transform is chosen independently for first and third person.
    """
    unit = .75
    sample = {}
    for mat,a,b,c,d in f.faces:
        for i,j,k in ((a,b,c),(a,c,d)):
            x,y,z = f.points[i]
            u,v,w = f.points[j]
            p,q,r = f.points[k]
            det = (u-x)*(q-y)-(p-x)*(v-y)
            if abs(det)<1.e-6:
                continue
            for row in range(math.ceil(min(y,v,q)/unit),math.floor(max(y,v,q)/unit)+1):
                for col in range(math.ceil(min(x,u,p)/unit),math.floor(max(x,u,p)/unit)+1):
                    dx,dy = col*unit-x,row*unit-y
                    l = (dx*(q-y)-dy*(p-x))/det
                    m = (dy*(u-x)-dx*(v-y))/det
                    if min(l,m,1-l-m)<-1.e-5:
                        continue
                    h = z+l*(w-z)+m*(r-z)
                    prev = sample.get((col,row))
                    if prev is None or h>prev[0]:
                        sample[col,row] = h,mat
    # Restore a pixel of light down a very fine central fuller.
    mats = ('shaft','shaft','metal','edge','wrap','metal','gold','wrap','crystal','spark','crystal')
    blocks = []
    cells = {}
    for pos,(depth,slot) in sample.items():
        d = max(1,min(4,round(depth*2.0)))
        cells[pos] = mats[slot],d
    lo,hi = min(j for i,j in cells),max(j for i,j in cells)
    scale = 27.6/(hi-lo+1)
    for x,y in sorted(cells,key=lambda v: (v[1],v[0])):
        if (x,y) not in cells:
            continue
        key = mat,d = cells[x,y]
        a,b = x+1,y+1
        while cells.get((a,y))==key:
            a+=1
        while all(cells.get((k,b))==key for k in range(x,a)):
            b+=1
        for i in range(x,a):
            for j in range(y,b):
                del cells[i,j]
        h = (.48+d*.43)*scale
        blocks.append(smith._b((8+(x-.5)*scale,(y-lo)*scale,8-h),
                               (8+(a-.5)*scale,(b-lo)*scale,8+h),mat))
    return blocks, 27.6, (.5-lo)*scale


def write(g):
    assert {func.__name__ for func in DESIGNS}==set(ALLOYS)==set(SCHOOLS)
    atlas = Image.new('RGBA',(512,512))
    collection, castings = {}, {}
    for row,func in enumerate(DESIGNS):
        key = func.__name__
        f = Forge(key)
        f.hilt(key in ('iron','stone','tide','dawn'))
        # Only the forged cutting faces inflict contact. Guards, grips and
        # decorations still participate in visible ground clearance.
        f.steel = len(f.faces)
        func(f)
        assert 0 < f.steel < f.stop <= len(f.faces)
        for column,color in enumerate(' '.join(ALLOYS[key]).split()):
            atlas.paste(swatch(color,row*31+column),(column*32,row*32))
        collection[key] = dict(row=row,points=f.points,faces=f.faces,steel=f.steel,stop=f.stop)
        castings[key] = cast(f)
    import disciple_blades
    disciple_blades.write(g,atlas,swatch)
    g.save(atlas,g.ASSETS / 'textures/entity/master_rig/armory.png')
    path = g.ASSETS / 'rigs/master_blades.json'
    path.write_text(json.dumps(collection,separators=(',',':'))+'\n',encoding='utf8',newline='\n')
    return castings


def write_casting(path, model):
    """One element per line, so a small profile change stays reviewable."""
    compact = lambda value: json.dumps(value,separators=(',',':'))
    path.parent.mkdir(parents=True,exist_ok=True)
    body = ',\n'.join(compact(el) for el in model['elements'])
    path.write_text('{"textures":'+compact(model['textures'])+',\n"display":'+compact(model['display'])+
                    ',\n"elements":[\n'+body+'\n]}\n',encoding='utf8',newline='\n')
