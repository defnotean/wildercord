"""The sixteen named swords. Dimensions in rig pixels, measured from the leading knuckles.

Every blade is forged by lofting cross sections along its spine and setting
separate ferrules, gems and quillons. The Master uses these faces directly.
Held and dropped weapons use the same faces with a voxel fallback. Neither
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
    'ember':    ('28162b 552638 a0575e fff0cb', GILT,  '642339 f94911 ffd642 ff871c'),
    'gale':     ('104855 386c69 c7ebdb fffff9', PALE,  '194550 36cba1 b5ffb3 03b579'),
    'stone':    ('43343e 736366 aa9494 ffe0b0', GILT,  '593d37 f07015 ffc245 ff7616'),
    'rime':     ('173575 3077be 86d2f7 f0ffff', PALE,  '1e3272 2d9ff7 a6ffff 5be5ff'),
    'thunder':  ('ad4f05 ec8e0b ffd047 fffad0', GILT,  '302743 ffee2c fffff1 ffa409'),
    'verdant':  ('14362c 236438 62a434 c5ef61', GILT,  '223d29 95e345 f6f996 ed376d'),
    'hollow':   ('1b112e 3c284c 9c69ac f2c8ff', STEEL, '352044 a736fc ffa4ff c633ff'),
    'starlit':  ('0b0f38 161964 5146a5 bab2ff', GILT,  '162669 6647e9 fff8dc f9ac33'),
    'hourglass':('603a36 a76b3e f1c783 fff3d1', GILT,  '532828 ff9a31 fffacf ffb431'),
    'crimson':  ('240f27 6b1237 bb3045 ffb79c', COPPER,'30152b dd0f34 ff8b65 fb102e'),
    'tide':     ('072c5b 0768a7 2db2d8 c4fbff', PALE,  '102e54 1fbde5 b8ffff 007bfd'),
    'iron':     ('322438 625162 b6a3ad ffded2', STEEL, '392d38 b79ca1 f7ede2 efd2c7'),
    'dune':     ('813725 be5b26 f7983a ffe7a1', GILT,  'a41e2c ffaa34 fff59f ff5b27'),
    'echo':     ('0a3149 096577 3aa8a6 c3fff2', PALE,  '163046 22d2be abffed 21ffc2'),
    'dawn':     ('955029 ef9a38 feda8e fff8da', GILT,  '9f3820 ffb018 fffff0 ff6b0e'),
    'venom':    ('29152a 552354 99569a f4b5da', GILT,  '501e4d 89c905 ebff56 a7ed14'),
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

    def loft(self, path, section=RIDGE, materials=CHISEL, z=0, curve=False, shear=0):
        """Rows are (height, centre, half-width, half-depth[, depth offset]).
        Straight stations let teeth overlap the preceding cut. For quillons
        the profile is normal to the smoothed tangent of the chosen path.
        A fixed shear instead cuts diagonal shoulders across a straight blank.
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
            a,b = 1,shear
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

    def wrap(self, width):
        """Close the wrap around the sides. A narrow cord crosses the palm
        on both faces. Only the named turns carry metal, leaving the underlying
        leather and the knot at the reverse edge visible between windings."""
        # turns, slope, turns picked out in wire, centre ferrule
        turns,lean,wire,ferrule={
            'ember':    (7,.68,(1,4),None),
            'gale':     (6,-.64,(),None),
            'stone':    (8,.53,(0,3,6),None),
            'rime':     (8,-.45,(),None),
            'thunder':  (5,.71,(0,1,2,3,4),None),
            'verdant':  (6,.67,(0,2,4,5),None),
            'hollow':   (7,.53,(2,5),None),
            'starlit':  (6,.72,(1,4),None),
            'hourglass':(7,-.46,(),-4.23),
            'crimson':  (8,-.52,(),-3.64),
            'tide':     (6,-.57,(),-3.92),
            'iron':     (7,.55,(),-4.62),
            'dune':     (8,.40,(),-1.77),
            'echo':     (8,-.54,(),-2.47),
            'dawn':     (7,-.53,(),-2.03),
            'venom':    (7,.56,(),-2.40)
        }[self.name]
        crosses=self.name in ('gale','rime','hourglass','crimson','iron','dawn')
        for i in range(turns):
            y=1.13-6.98*i/(turns-1)
            if ferrule is not None and abs(ferrule-y)<.57:continue
            metal=i in wire
            # A fine edge is visible on the turn even with dark leather or silk.
            edging={
                'ember':GOLD, 'gale':BEVEL, 'stone':METAL, 'rime':METAL,
                'thunder':GOLD, 'verdant':METAL, 'hollow':BEVEL,'starlit':METAL,
                'hourglass':METAL,'crimson':BEVEL,'tide':METAL,'iron':BEVEL,
                'dune':METAL,'echo':BEVEL,'dawn':GOLD,'venom':METAL
            }[self.name]
            colors=[METAL,GOLD,GOLD,BLACK] if metal else [BLACK,GRIP,edging,GRIP]
            for side in (-1,1):
                for reverse in range(2 if crosses else 1):
                    offset=lean*(1-2*reverse)
                    r=.217 if metal else .147 if crosses else .166
                    # Offset the second knot just enough to clear the first.
                    d=width+.067+reverse*.079
                    self.loft([(y+offset*x,x*d,r*(1-.22*abs(x)),r*.76,side*d*z)
                               for x,z in ((-.985,.04),(-.77,.76),(0,1),(.77,.76),(.985,.04))],
                              RIDGE,colors,curve=True)
        if ferrule is not None:
            ring=[(-1,0),(-.70,.76),(0,1),(.70,.76),(1,0)]
            metallic=[BLACK,METAL,GOLD,METAL]
            if self.name in ('crimson','iron'):metallic=[DARK,FACE,BEVEL,BLACK]
            for j in (-1,1):
                y=ferrule+j*.16
                self.loft([(y-.124,0,width+.09,width+.12),
                           (y,0,width+.21,width+.23),
                           (y+.134,0,width+.08,width+.12)],ring,metallic)

    def setting(self, style, y=3.78, w=1.83):
        # Face-mounted stones stand proud of the tang and quillons.
        # Use both faces, including for asymmetric and left-hand weapons.
        colors = [BLACK,METAL,GOLD,EDGE]
        for side in (-1,1):
            if style == 'orb':
                self.circle(0,y,w,.34,side*1.92,colors,count=12)
                self.stone(0,y,w*.94,w,.74,side*2.02,[RUNE,STONE,HOT,STONE])
            elif style == 'square':
                self.loft([(y-w,0,w,.38),(y+w,0,w,.38)],RIDGE,colors,side*1.98)
                self.loft([(y-w*.73,0,w*.73,.38),(y+w*.73,0,w*.73,.38)],RIDGE,GEM,side*2.28)
                self.stone(0,y,w*.47,w*.69,.32,side*2.58)
            else:
                self.stone(0,y,w,w*1.21,.61,side*1.96,colors)
                m = [BLACK,BEVEL,EDGE,FACE] if style=='rivet' else GEM
                self.stone(0,y,w*.73,w*.92,.56,side*2.22,m)

    def pommel(self):
        """The counterweight is cast separately. Keep the balance behind
        the second hand and keep the face of each jewel readable on edge."""
        key=self.name
        if key=='tide':
            self.stone(0,-8.17,1.98,2.45,1.69,colors=[EDGE,BEVEL,BLACK,EDGE])
            for sign in (-1,1):
                self.circle(0,-8.05,1.04,.32,sign*1.49,FRAME,count=10)
                self.stone(0,-8.03,.847,.94,.611,sign*1.684)
                self.stone(0,-9.718,.489,.83,.412,sign*.931,[FACE,BEVEL,EDGE,BEVEL])
                self.barb(sign*.65,-7.74,sign*2.08,-8.961,.612,[BEVEL,FACE,BEVEL,EDGE])
            return
        if key=='echo':
            self.stone(0,-8.11,1.78,2.11,1.56,colors=FRAME)
            for sign in (-1,1):
                self.circle(0,-8.29,1.23,.314,sign*1.27,FRAME,count=8)
                self.stone(0,-8.29,.91,1.04,.661,sign*1.52)
                self.barb(sign*1.16,-7.91,sign*2.18,-7.38,.42,CHISEL)
            return
        if key=='venom':
            self.stone(0,-8.31,2.04,2.62,1.69,colors=FRAME)
            for sign in (-1,1):
                self.circle(0,-8.345,.961,.296,sign*1.56,FRAME,count=8)
                self.stone(0,-8.344,.87,.97,.501,sign*1.75)
            return
        if key=='crimson':
            self.stone(0,-8.55,1.93,2.98,1.742,colors=[EDGE,BLACK,BEVEL,METAL])
            for side in (-1,1):
                self.stone(0,-8.6,1.021,1.394,.648,side*1.712)
                self.barb(side*1.09,-8.47,side*1.58,-6.54,.466,CHISEL)
            return
        if key=='hollow':
            self.stone(0,-8.44,1.97,2.62,1.732,colors=[BEVEL,BLACK,METAL,DARK])
            for side in (-1,1):
                self.barb(side*1.19,-8.714,side*2.32,-8.477,.392,FRAME)
                self.barb(side*.823,-7.723,side*1.431,-6.687,.465,FRAME)
                self.stone(0,-8.428,1.086,1.451,.58,side*1.82)
            return
        if key=='iron':
            self.loft([(-10.431,0,1.032,.84),(-9.56,0,1.694,1.592),
                       (-7.635,0,1.694,1.592),(-7.057,0,1.032,.969)],RIDGE,
                      [BLACK,FACE,BEVEL,METAL])
            for side in (-1,1):
                self.stone(0,-8.534,1.245,1.259,.894,side*1.219,[FACE,BEVEL,EDGE,BEVEL])
            return
        w,h,style={
            'ember':(1.83,2.298,'hot'),'gale':(1.73,2.321,'facet'),
            'stone':(2.077,1.958,'facet'),'rime':(1.777,2.48,'facet'),
            'thunder':(1.621,2.127,'bolt'),'verdant':(1.829,2.156,'leaf'),
            'starlit':(1.964,2.084,'star'),'hourglass':(2.03,2.565,'pin'),
            'dune':(2.087,2.151,'sand'),'dawn':(2.21,2.565,'sun')
        }[key]
        y=-8.465
        self.stone(0,y,w,h,1.73,colors=FRAME)
        for side in (-1,1):
            self.stone(0,y,w*.62,h*.57,.59,1.657*side,
                       [RUNE,STONE,HOT,STONE] if key!='verdant' else [BLACK,STONE,STONE,GOLD])
            if style in ('star','sun'):
                self.barb(side*.763,y,side*2.23,y,.434,FRAME)
                if style=='sun':
                    self.barb(side*1.29,y+.05,side*2.07,y+1.477,.483,FRAME)
                self.barb(0,y,0,y+1.73*side,.276,[GOLD,METAL,EDGE,GOLD],2.106*side)
            elif style=='bolt':
                self.barb(.43*side,y-.27,1.826*side,y-.78,.416)
            elif style=='leaf':
                self.barb(side*.905,y-.175,side*1.32,y+1.699,.445,[FACE,BEVEL,GOLD,FACE])
            elif style=='sand':
                self.barb(side*.701,y,side*2.407,y+.136,.40)
        if style in ('pin','hot','facet','sand','sun'):
            self.loft([(-7.761,0,1.59,1.255),(-7.133,0,1.839,1.45),(-6.846,0,1.236,1.094)],RIDGE,FRAME)

    def hilt(self, large=False):
        # An octagonal leather core, bindings, a deep rear balance and two
        # flat collars. -4.6 is the second hand. Keep the palm clear at 0.
        width = 1.11 if large else .96
        handle = [(-1,0),(-.77,.75),(0,1),(.77,.75),(1,0)]
        self.loft([(-7.25,0,width,width),(2.98,0,width,width)],handle,[BLACK,GRIP,GRIP,BLACK])
        for y,side in [(2,1),(-6.5,-1)]:
            self.loft([(y,0,1.18,1.18),(y+side*.45,0,1.64,1.54),(y+side*.94,0,1.23,1.22)]
                      [::side], handle, [BLACK,METAL,GOLD,METAL])
        self.wrap(width)
        self.pommel()
        if self.name=='hourglass':
            return
        if self.name=='echo':
            return
        self.stone(0,3.75,2.65,2.82,1.98,colors=FRAME)
        if self.name=='starlit':
            return
        if self.name in ('gale','rime','iron'):
            self.setting('square' if self.name!='iron' else 'rivet', w=1.62)
        elif self.name in ('dawn','tide'):
            self.setting('orb',w=1.86)
        else:
            self.setting('gem')


def ember(f):
    # A scallop opens on the dark side before the orange tongue drops
    # back to meet it. Do not translate the whole blade with each tooth.
    path = [(3.7,0,2.45,1.14),(5.5,0,3.21,1.16)]
    for j in range(4):
        y = 6+j*7.76
        w = 3.66-j*.26
        path.extend([(y,-.33,w,1.16),(y+.66,-.06,w-.35,1.03),
                     (y+1.77,.64,w-.48,1),(y+3.3,1.12,w-.47,.98),
                     (y+4.68,1.23,w-.28,1.05),(y+5.83,.96,w+.12,1.12),
                     (y+6.89,.18,w-.25,1.04)])
    f.sword(path+[(37.32,-.21,2.59,1.01),(38.16,.16,2.17,.91),
                  (39.72,.79,1.82,.86),(41.24,.78,1.28,.74),
                  (42.51,.37,.78,.53),(44,-.25,.026,.034)],
            [EDGE,DARK,FACE,HOT,RUNE,RUNE,GOLD])
    f.stop = len(f.faces)
    f.pair([(0,3.68,1.01,1.04),(2.6,3.15,.84,.81),(4.18,3.23,.78,.91),
            (5.37,3.84,1.03,1.08),(5.82,5.12,1.15,1.09),
            (5.67,6.23,.64,.73),(4.9,7.41,.035,.035)])
    for s in (-1,1):
        f.barb(s*3.8,3.13,s*2.53,1.36,.78)
        f.barb(s*5.33,4.62,s*7.39,2.18,1.08)
        f.trim([(-1.61,4.36,.37,.24),(.82,7,.39,.22),(1.46,8.44,.31,.21),
                (1.12,10,.26,.15),(-.24,11.4,.065,.04)],[GOLD,HOT,HOT,RUNE],s*1.06)


def gale(f):
    # The long white edge of the falcon's wing reverses low on the blade.
    f.sword([(3.8,0,1.91,1),(5.56,-.67,2.22,1),(8.6,-1.42,2.42,.86),
             (11.15,-1.56,2.51,.85),(13.68,-1.34,2.67,.92),(16,-.85,2.92,1),
             (17.65,-.29,2.886,1.03),(18.52,-.12,2.68,1.01),(18.93,-.062,2.542,.987),
             (20.31,.429,2.447,.931),(22,1.01,2.36,.88),
             (26,2.37,2.13,.87),(30,3.28,2.08,.85),(33,3.51,1.97,.76),
             (35.51,3.41,1.71,.72),(38.22,2.96,1.28,.63),
             (40.41,2.37,.79,.53),(42.5,1.5,.03,.035)],
            [EDGE,BEVEL,FACE,HOT,RUNE,BEVEL,EDGE])
    f.stop = len(f.faces)
    # Two cuts of silver along the curl leave a leaf of jade
    # between the fuller and the polished shoulder.
    for side in (-1,1):
        f.trim([(-2.36,9.16,.031,.04),(-1.817,13.66,.274,.201),
                (-1.113,16.68,.295,.263),(.138,18.473,.217,.164),
                (1.684,20.377,.071,.079)],[EDGE,RUNE,HOT,EDGE],side*1.053)
    plumes = [(5,10.78),(6.31,8.83),(7.17,6.7),(7.83,4.59),(7.21,2.9),(5.62,1.67)]
    for s in (-1,1):
        lift = 1 if s<0 else .56
        for k,(x,y) in enumerate(plumes):
            v = (y-3.74)*lift
            f.trim([(s*1.3,3.62,.42,.42),(s*3,3.48+.23*v,.86,.86),
                    (s*(x-.98),3.27+.57*v,.97,.73),(s*x,3.74+v,.035,.035)],
                   [METAL,BEVEL,GOLD,EDGE],.12*(k-3))
    f.pair([(0,3.43,.54,.72),(2.47,3.06,.75,.8),(3.76,2.22,.85,.91),(4,1.27,.04,.04)])


def stone(f):
    # The two banks of basalt meet along a fault. Alternate the plate
    # heights and the direction of the fractures on the two faces.
    f.sword([(3.5,0,3.17,1.33),(6.02,0,3.893,1.344),(10,.16,3.79,1.31),(30,-.11,3.13,1.23),
             (41,0,2.68,1),(45,.11,.03,.05)],[BEVEL,DARK,RUNE,HOT,RUNE,DARK,EDGE])
    for s in (-1,1):
        for k in range(5):
            y = 5.02+k*7.19+(.78 if s==1 else 0)
            w = 1.96-.122*k
            x = s*(w+.52)
            f.loft([(y,x-.76*s,.39,.72),(y+1.34,x,w,1.49),(y+5.9,x,w+.19,1.6),
                    (y+7.71,x-.43*s,w*.78,1.39)], RIDGE,
                   [BEVEL,DARK,FACE,EDGE] if s>0 else [EDGE,FACE,DARK,BEVEL],
                   shear=-s*(.57 if k%2 else -.41))
    # Both bevels meet the crown instead of leaving a square notch
    # between the last slab and the capstone.
    f.loft([(38.45,-.32,2.336,1.254),(41.873,.035,2.613,1.267),
            (45,.11,.037,.046)],GROOVE,[EDGE,BEVEL,DARK,HOT,RUNE,FACE,BEVEL],shear=.294)
    f.stop = len(f.faces)
    f.pair([(0,3.74,1.31,1.65),(2.114,4.144,1.582,1.67),(3.9,3.2,1.11,1.22),(5.82,3.58,.93,1.02),
            (6.62,4.08,1.15,1.01),(7.04,4.34,.28,.31)])
    for s in (-1,1):
        f.barb(s*4,3.33,s*2.22,.64,1.22)
        f.barb(s*6,3.55,s*7.13,2.42,.78)
        f.barb(s*5.81,3.63,s*5.51,5.81,.92)
    for sign in (-1,1):
        # Thin gold at the ends, a white-hot vein nearer the core.
        f.trim([(0,4.8,.22,.23),(.32,12,.32,.41),(-.18,18.2,.28,.39),
                (.1,25.47,.36,.37),(-.21,28.6,.21,.29),(.33,36,.24,.32),
                (.07,41.19,.09,.1),(.12,42.57,.02,.025)],
               [RUNE,HOT,HOT,RUNE],sign*1.04)
        for side,y,dy,w in [(-1,12.2,3.4,3.93),(1,18.35,2.4,3.92),
                            (-1,25.5,-2.8,3.67),(1,25.5,-3.6,3.46),
                            (-1,32.1,2.6,3.37),(1,36.1,4,3.12)]:
            f.loft([(y,.08,.26,.26,1.2*sign),
                    (y+dy*.36,1.33*side,.353,.36,1.445*sign),
                    (y+dy*.57,1.53*side,.241,.329,1.471*sign),
                    (y+dy*.83,2.29*side,.226,.322,1.432*sign),
                    (y+dy,(w-.321)*side,.03,.03,.46*sign)],
                   RIDGE,[DARK,RUNE,HOT,GOLD],curve=True)


def rime(f):
    # Concave shoulders between ice points. Keep the return bevel
    # shallow at the root and sharpen it toward the last spear tip.
    path=[(4,0,2.37,1),(7.48,0,2.712,1.05)]
    for i in range(4):
        y=8.387+i*6.943
        w=3.008-.293*i
        path.extend([(y,0,w+.051,1.13),(y+.67,0,w-.486,1.037),
                     (y+1.711,0,w-.779,.967),(y+3.127,0,w-.948,.891),
                     (y+4.726,0,w-.905,.917),(y+6.026,0,w-.643,.999)])
    f.sword(path+[(36.24,0,1.861,1),(44.65,0,.03,.04)],
            [EDGE,BEVEL,FACE,HOT,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    for s in (-1,1):
        for x,y,w in [(4.4,10.32,1.21),(7.72,6.91,1.52),(7.33,4.16,.97),(6.56,.87,1.11),(2.9,.1,.77)]:
            f.barb(.92*s,3.82,x*s,y,w,[EDGE,FACE,BEVEL,EDGE],swell=.46)
    for y in (11,18,25,32):
        f.stone(0,y,.69,1.59,1.39,colors=[RUNE,HOT,HOT,RUNE])


def thunder(f):
    # Strike three diagonal shoulders. The upper edge of each station
    # leads on the right and trails on the left. Each point falls below
    # the root of its own tooth without twisting the underlying steel.
    colors = [EDGE,BEVEL,FACE,HOT,RUNE,FACE,EDGE]
    f.loft([(3.69,0,1.93,1.04),(7.4,.11,2.59,1.08),
            (10.03,.29,2.08,1.02),(12.658,.93,2.77,1.09),
            (11.752,-.59,1.12,.86),(19.4,1.66,1.69,.93),
            (22.62,1.83,2.34,1.06),(20.31,-1.72,2.97,1.14),
            (23.15,-.99,1.99,1),(31.31,1.65,1.58,.92),
            (34.137,2.06,2.08,.98),(32.396,-.67,2.72,1.01),
            (35.56,-.08,1.88,.94),(44,2.69,.035,.04)],
           GROOVE,colors,shear=.686)
    f.stop = len(f.faces)
    f.pair([(0,3.96,1.06,1.23),(2.43,4.15,.86,.91),(3.64,4.74,1.01,1.08),
            (4.62,5.78,1.26,1.21),(4.95,7.02,.71,.86),(4.88,8.86,.03,.06)])
    for s in (-1,1):
        f.trim([(3.33*s,4.67,.67,.79),(4.82*s,4.27,1.56,1.29),
                (6.14*s,3.65,.87,.95),(7.31*s,2.04,.025,.028)])
        f.barb(3.91*s,3.82,3.08*s,1.36,.78)
        f.trim([(0,8.75,.047,.06),(.1,6.17,.93,.56),
                (0,4.78,.42,.38)],[METAL,GOLD,HOT,GOLD],s*1.23)


def verdant(f):
    f.sword([(4,0,3.64,1),(8,-.29,3.59,1.07),(12,.13,4.18,1.15),
             (16,.34,3.37,1.04),(17,.24,4.01,1.11),(20.5,-.16,3.25,1.06),
             (23,-.17,3.81,1.11),(26,-.13,3.12,1.07),(28.6,-.06,3.62,1.13),
             (32,.35,2.62,.96),(34,.56,2.91,.98),(38,.87,1.52,.78),
             (43.5,1.23,.04,.06)],[GOLD,FACE,BEVEL,RUNE,BEVEL,FACE,EDGE])
    f.stop = len(f.faces)
    leaf = [GOLD,FACE,BEVEL,EDGE]
    for s in (-1,1):
        f.trim([(-s*1.46,4.74,.53,.47),(s*1.49,7.17,.68,.57),
                (s*2.13,8.86,.71,.55),(s*1.4,10.81,.55,.48),(-s*1.92,13,.53,.49),
                (-s*3.94,15.3,.51,.48),(-s*4.04,17.56,.47,.41),
                (-s*1.61,20.84,.39,.33),(-s*1.08,23.31,.23,.24),(-s*2.48,25.62,.08,.07)],
               [METAL,FACE,BEVEL,GOLD],s*1.29)
        for x,y,a,b in [(2.78,2.37,6.07,.13),(2.13,8.27,5.51,9.27),
                        (-3.72,15.34,-5.76,18.25),(-3.51,18.28,-5.33,21.45),
                        (-1.39,22.38,-4.94,24.83)]:
            f.barb(x*s,y,a*s,b,.89,leaf,s*1.31,.43)
        for x,y,w in [(0,11,3.54),(.12,17,3.23),(-.13,22,3.35),(0,27,2.89),(.52,32,2.21)]:
            for sign in (-1,1):
                f.trim([(x,y,.21,.21),(x+sign*w*.37,y+2.23,.18,.17),
                        (x+sign*w,y+3.68,.04,.05)], [BEVEL,BEVEL,HOT,GOLD],s*1.02)
    f.pair([(0,3.38,.8,.86),(3.13,3.61,1.13,1.1),(4.22,4.71,.91,.94),
            (5.63,5.47,.79,.68),(7.18,4.51,.04,.05)])


def hollow(f):
    # The bright thread is solid, very narrow steel. It can still miss,
    # and the open air beside it doesn't take part in the contact test.
    f.loft([(4,0,.46,.46),(38,0,.39,.36)],RIDGE,[HOT,HOT,HOT,HOT])
    for j in range(4):
        y = 6.89+j*8.71
        w = 2.68+j*.11
        f.loft([(y,-2.42,.09,.12),(y+1.72,-.69,1.73,1.21),
                (y+3.72,0,w,1.3),(y+5.88,1.05,1.9,1),
                (y+(8.38 if j<3 else 8.64),2.29 if j<3 else .66,.04,.044)],
               RIDGE,[EDGE,FACE,DARK,BEVEL])
        if j in (1,2):
            f.barb(-1.53,y+3.64,-3.65,y+7.21,1.08,[EDGE,DARK,FACE,BEVEL])
    f.stop = len(f.faces)
    f.pair([(0,3.57,.76,.78),(3.72,3.24,.97,1),(5.43,4.45,1.43,1.19),
            (5.32,6.48,.7,.55),(4.17,8.33,.03,.05)],[BEVEL,DARK,FACE,EDGE])
    for s in (-1,1):
        f.barb(s*5,4,s*7.24,2,1.2)
        f.barb(s*3.24,3,s*3,1.19,.68)
        # A violet seam follows each ridge on both broad faces.
        # Narrow it at the slanted fracture. Only the solid thread
        # already in the steel list crosses the breaks.
        for j in range(4):
            y=6.89+j*8.71
            f.loft([(y+1.04,-1.304,.047,.102,s*.839),
                    (y+1.723,-.685,.286,.162,s*1.232),
                    (y+3.724,0,.371,.146,s*1.312),
                    (y+5.876,1.048,.194,.177,s*.989),
                    (y+6.8,1.497 if j<3 else .936,.025,.052,s*.682)],
                   RIDGE,[RUNE,HOT,HOT,RUNE])


def starlit(f):
    f.sword([(3.9,0,3.71,1.26),(7.26,0,2.77,1.1),(10.86,0,3.48,1.27),
             (12.2,0,3.08,1.13),(37,0,1.93,.78),(39.1,0,1.71,.73),(43.9,0,.03,.04)],
            [EDGE,FACE,DARK,FACE,DARK,FACE,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.37,1.11,1.21),(3.02,3.19,.84,1.1),(4.68,3.7,.93,1.02),
            (5.82,4.91,1.03,1.04),(6.07,6.33,.99,.95),(5.74,7.39,.81,.75),(4.49,8.81,.04,.05)])
    for s in (-1,1):
        f.barb(s*4.85,4.11,s*6.01,.8,.92)
        f.barb(s*3.37,3.19,s*2.38,.91,1.01)
        f.barb(s*5.67,4.99,s*3.68,7.03,.75)
    sky=[(0,6.03),(-1.14,12),(.71,16.26),(.98,19.1),(-.52,23.94),
         (-1.02,28),(.66,32),(-.42,36.5)]
    for s in (-1,1):
        f.loft([(y,x,.129,.145,s*(1.57-.018*y)) for x,y in sky],
               RIDGE,[BEVEL,RUNE,BEVEL,EDGE])
        for i,(x,y) in enumerate(sky):
            r = 2.672 if i==0 else 1.189 if i in (2,4,7) else .571
            d = s*(2.04 if i==0 else 1.56-.018*y)
            f.stone(x,y,r*.39,r*1.445,.35,d,[STONE,HOT,HOT,STONE])
            f.stone(x,y,r,r*.386,.36,d,[STONE,HOT,HOT,STONE])
            if not i:
                f.stone(x,y,1.02,1.16,.54,d,GEM)
                f.barb(-1.7,4.62,1.72,7.4,.39,[GOLD,HOT,HOT,GOLD],d,.5)
                f.barb(1.7,4.62,-1.72,7.4,.39,[GOLD,HOT,HOT,GOLD],d,.5)


def hourglass(f):
    f.sword([(8.3,0,1.78,1),(10.27,0,3.24,1.33),(14,0,2.14,1.16),
             (29,0,1.63,.9),(35,0,1.42,.77),(44.6,0,.03,.035)],
            [EDGE,FACE,DARK,HOT,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    # The whole sand chamber remains visible between the brass jaws.
    f.circle(0,5.13,3.77,.72,count=20)
    f.pair([(3.31,5.02,.72,.74),(5.29,5.02,.89,.88),(6.44,5.02,1.39,1.36),(8.49,5.02,.03,.04)])
    for s in (-1,1):
        f.stone(s*5.84,5,.81,1.09,1.61)
        for sign in (-1,1):
            f.barb(s*3.12,5.13+1.72*sign,s*4.52,5.13+3.82*sign,.73)
            f.barb(s*6.32,5.13+.54*sign,s*5.61,5.13+2.34*sign,.68)
        f.loft([(5.13,0,.27,.3),(5.13+1.31*s,0,1.27,.97),(5.13+2.03*s,0,1.43,1)]
               [::s],RIDGE,[EDGE,RUNE,HOT,EDGE])
        f.loft([(5.13+1.9*s,0,1.61,1.02),(5.13+2.32*s,0,1.71,1.13)][::s],RIDGE,FRAME)
        f.barb(s*1.34,9.46,s*2.21,7.79,.66)
        f.stone(.06,10.31,.76,1.91,.44,1.17*s,[BLACK,METAL,BEVEL,GOLD])


def crimson(f):
    path = [(3.75,0,2.55,1.12),(6,.35,3.14,1.32)]
    for i in range(4):
        y = 7.3+7.87*i
        w = 3.16-i*.25
        path += [(y,-.93,w,1.11),(y+.91,-.71,w-.31,1),
                 (y+2.28,.29,w-.61,.94),(y+3.42,1.11,w-.29,1.04),
                 (y+4.27,1.27,w+.09,1.11),(y+5.22,.94,w-.23,1.09),
                 (y+6.37,.03,w-.57,.97),(y+7.23,-.62,w-.47,1.04)]
    f.sword(path+[(38.89,-.65,1.49,.87),(40.22,.06,1.26,.79),
                  (41.53,.63,1.1,.72),(42.47,.76,.62,.52),(43.67,.5,.05,.03)],
            [EDGE,BEVEL,DARK,RUNE,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    # Shoulder, elbow and two tapered ribs define each bat's wing.
    f.pair([(0,4.02,.74,.85),(2.42,4.02,.96,.95),(4.36,5.71,1.04,1.16),
            (5.45,5.03,1.24,1.11),(7.54,3.36,.85,.78),(8.67,2.05,.025,.04)],
           [BEVEL,FACE,DARK,EDGE])
    for s in (-1,1):
        f.trim([(s*4.43,5.28,.83,.77),(s*5.97,3.94,1.64,1.3),
                (s*7.12,2.29,1.19,.95),(s*8.01,-.63,.05,.06)],[RUNE,FACE,DARK,BEVEL])
        f.barb(s*3.68,4.81,s*3.08,-.14,1.55,[RUNE,FACE,DARK,BEVEL],swell=.44)
        f.barb(s*4.39,5.28,s*4.43,6.96,.71,[RUNE,FACE,DARK,BEVEL])
        f.trim([(s*2.94,.58,.07,.06),(s*4.37,1.42,1.19,.71),(s*6.28,1.35,1.48,.86),
                (s*7.98,-.42,.05,.04)], [BEVEL,RUNE,FACE,DARK])


def tide(f):
    # The blue back of the blade is one continuous swell. Broad water
    # gathers at the shoulder. Only the inner side breaks into foam.
    f.sword([(3.843,0,3.274,1.214),(5.32,-.762,3.651,1.363),
             (7.34,-1.148,3.379,1.163),(9.71,-1.174,2.624,1.11),
             (12.103,-.761,2.617,1.023),(14.663,.104,2.711,1.229),
             (18.08,1.578,2.891,1.21),(21.92,2.513,2.674,1.098),
             (24.051,2.788,2.446,.981),(25.521,2.561,2.232,1.043),
             (28.845,2.233,2.302,1.161),(32.12,2.117,2.214,1.259),
             (34.774,2.197,1.867,1.042),(36.87,1.667,1.643,.983),
             (39.042,.946,1.354,.876),(41.362,.691,.331,.417)],
            [HOT,RUNE,FACE,DARK,FACE,RUNE,BEVEL])
    # One swept arrow at the crown. Both trailing points return toward
    # the hollow in the wave instead of repeating the lower whitecaps.
    f.loft([(36.94,1.097,.568,.519),(39.2,.448,1.537,1.021),
            (40.613,.83,2.348,1.091),(42.492,1.179,1.653,.868),
            (44.6,.221,.029,.044)], RIDGE,[BEVEL,EDGE,BEVEL,EDGE],shear=.43)
    f.trim([(.413,43.91,.071,.098),(.427,42.321,.701,.641),
            (-.112,40.811,1.036,.88),(-1.484,39.356,.977,.942),
            (-2.49,37.46,.067,.089)],[EDGE,EDGE,BEVEL,EDGE])
    f.trim([(1.849,41.128,.823,.791),(3.139,40.191,.917,.828),
            (4.091,38.908,.636,.673),(4.376,37.154,.042,.051)],
           [BEVEL,EDGE,EDGE,BEVEL])
    f.trim([(1.67,40.843,.821,.78),(1.437,38.924,.691,.761),
            (1.704,37.432,.492,.537),(3.095,35.64,.029,.061)],
           [FACE,BEVEL,EDGE,EDGE])
    # The low breaker rises from the base. The two higher ones open
    # to the left, then curve back into the fuller, each with two lips.
    for x,y,b in [(-1.277,6.418,.814),(.462,15.788,1.111),(1.516,25.972,1.033)]:
        def crest(rows,colors):
            f.trim([(x+b*u,y+b*v,b*w,d) for u,v,w,d in rows],colors)
        crest([(2.793,-.423,.147,.273),(1.944,3.418,1.201,1.064),
               (1.781,5.293,1.561,1.219),(.791,6.928,1.78,1.358),
               (-.784,7.636,1.698,1.335),(-2.588,7.614,1.642,1.379),
               (-4.153,6.681,1.411,1.237),(-5.138,5.408,.996,1.116),
               (-5.417,4.162,.717,.812),(-5.124,3.018,.461,.612),
               (-4.548,2.387,.043,.06)],[BEVEL,EDGE,EDGE,BEVEL])
        crest([(1.778,2.042,.107,.152),(.967,5.317,.971,1.008),
               (-.233,6.621,1.214,1.244),(-1.799,6.747,1.111,1.321),
               (-3.174,5.914,.932,1.203),(-3.872,4.511,.638,.862),
               (-3.426,3.211,.047,.05)],[FACE,BEVEL,EDGE,HOT])
        crest([(.812,4.96,.237,.289),(-.58,5.961,.855,.958),
               (-1.817,5.639,.87,.914),(-2.214,4.976,.617,.687),
               (-2.44,3.371,.047,.061)],[RUNE,BEVEL,EDGE,EDGE])
        if y<20:
            crest([(1.123,4.478,.037,.05),(3.439,6.581,.674,.717),
                   (4.769,6.821,.947,.856),(5.314,5.877,.03,.04)],
                  [EDGE,EDGE,BEVEL,HOT])
        for side in (-1,1):
            f.trim([(x+b*u,y+b*v,b*w,d) for u,v,w,d in [
                (1.911,2.17,.051,.083),(1.143,5.64,.294,.341),
                (-.262,6.992,.247,.277),(-1.876,7.012,.251,.303),
                (-3.427,6.236,.052,.114)]],
                [RUNE,BEVEL,EDGE,BEVEL],side*1.168)
    f.stop = len(f.faces)
    f.pair([(0,3.514,.896,1.016),(2.683,3.837,1.119,.946),
            (3.917,4.617,1.271,1.169),(5.227,4.691,1.262,1.168),
            (6.564,3.904,1.076,1.147),(6.998,2.609,.783,.834),
            (6.848,1.693,.529,.654),(6.103,.849,.044,.061)])
    for s in (-1,1):
        f.trim([(s*3.416,3.266,.433,.532),(s*4.456,4.536,.892,.965),
                (s*4.318,5.846,.864,.917),(s*3.614,6.327,.347,.411),
                (s*2.878,6.448,.029,.04)],[GOLD,EDGE,BEVEL,EDGE])
        f.barb(s*4.656,4.031,s*5.863,2.099,.886)


def iron(f):
    f.sword([(3.75,0,3.27,1.39),(8,0,4.03,1.57),(11,0,3.68,1.41),
             (22,0,3.43,1.37),(34,0,3.51,1.43),(39.85,0,3.37,1.39),(46.5,0,.04,.05)],
            [EDGE,BEVEL,FACE,DARK,FACE,BEVEL,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.68,1.07,1.13),(4.91,3.63,1.08,1.26),(6.44,3.96,1.58,1.56),
            (7.02,5.01,1.41,1.37),(6.47,6.51,.64,.61),(5.37,6.84,.03,.04)])
    for y in (8.1,12,20.64,34.11,39):
        f.stone(0,y,.49,.79,1.79,colors=[BLACK,METAL,HOT,EDGE])
    for s in (-1,1):
        f.stone(5.84*s,3.69,.71,.82,1.78,colors=FRAME)
        for j in range(4):
            y=9.04+7.74*j
            f.trim([(s*3.49,y+1.96,.24,.19),(s*2.68,y+.89,.17,.18),
                    (s*1.72,y,.04,.04)],[BLACK,METAL,BEVEL,EDGE],1.06)
        for i,(x,y) in enumerate([(1.64,-6.26),(2.26,-7.47),(2.94,-8.44),(3.14,-9.41),(2.44,-10.19)]):
            f.circle(s*x,y,.87 if i%2==0 else .73,.24,(i%2)*.35,count=8)


def dune(f):
    f.sword([(3.57,0,2.71,1.12),(7,-.17,2.15,.97),(11,.38,2.93,1.14),
             (14,1.61,2.88,1.16),(17,2.74,2.87,1.18),(22,4.21,2.97,1.22),
             (26,4.95,2.98,1.24),(29,5.08,2.93,1.21),(33,4.78,2.74,1.14),
             (36,3.92,2.46,1.09),(38,3.02,2.17,1.05),(40,1.88,1.81,.88),
             (42,.72,1.22,.74),(44,-.51,.67,.43),(45.6,-1.77,.025,.03)],
            [EDGE,BEVEL,FACE,DARK,BEVEL,FACE,EDGE])
    f.stop = len(f.faces)
    # A ram's horn guard. The two turned tips sit above the leather
    # collar. Two independent ends fall from the knot behind the wrist.
    horn=[(0,3.83,.97,1.25),(1.72,4.42,.94,1.209),(3.39,4.154,.849,1.103),
          (4.634,3.71,.821,1.137),(5.754,3.857,1.116,1.28),
          (6.441,4.68,.84,.989),(6.454,5.671,.516,.614),(5.732,6.706,.058,.091)]
    f.pair(horn,[GOLD,METAL,BLACK,GOLD])
    for s in (-1,1):
        f.barb(s*4.97,3.813,s*6.952,1.691,.986,[GOLD,METAL,BLACK,GOLD])
        f.barb(s*2.381,4.372,s*4.946,5.417,.769,[EDGE,METAL,GOLD,EDGE])
    # The short tail passes the longer one and twists toward the light.
    # Give each fold thickness and a dark underside separated by air.
    short=[(2.211,1.168,.858,.22,.47),(1.279,2.951,1.084,.227,.782),
           (.727,5.711,1.138,.284,.679),(.046,7.117,.983,.256,.593),
           (-1.116,8.211,.813,.237,.388),(-2.257,8.303,.921,.226,.062),
           (-3.403,7.69,.846,.202,-.239),(-4.374,7.32,.343,.107,-.283),
           (-5.027,7.547,.052,.066,-.244)]
    long=[(2.033,1.315,.671,.272,-.61),(.839,2.854,.994,.263,-.439),
          (-.517,4.137,1.261,.286,-.268),(-1.625,4.863,1.23,.273,.031),
          (-2.428,4.984,1.114,.231,.317),(-3.687,4.746,.819,.244,.43),
          (-4.977,4.529,.987,.268,.487),(-6.006,4.783,.952,.249,.386),
          (-7.352,5.703,.716,.189,-.064),(-8.827,6.202,.05,.086,-.428)]
    for i,path in enumerate((short,long)):
        f.loft(path,[(-1,0),(-.83,.653),(-.28,1),(.184,.383),(.764,.654),(1,0)],
               [FACE,GRIP,BLACK if i else GRIP,GRIP,METAL],curve=True)
    for s in (-1,1):
        f.trim([(1.038,2.284,.686,.441),(2.004,1.943,.721,.518),
                (2.621,1.154,.459,.373)],[BLACK,GRIP,GRIP,METAL],s*.904)
        for j,x in enumerate([.24,2.9,4.52,4.45]):
            y=8+j*6.31
            f.trim([(x-1.94,y,.08,.11),(x+.81,y+2.21,.29,.23),
                    (x+1.62,y+4.49,.04,.04)],[BEVEL,METAL,GOLD,EDGE],s*1.12)


def echo(f):
    # The tips of the fork are angled apart on the outside only.
    f.circle(0,4.22,3.76,.69,mats=[EDGE,RUNE,FACE,EDGE],count=20)
    f.steel = len(f.faces)
    for s in (-1,1):
        f.sword([(6.99,s*2.25,.84,.69),(9.22,s*1.42,.74,.61),(12.51,s*2.43,1.92,.99),
                 (13.42,s*2.26,1.48,.93),(14.27,s*2.19,1.31,.86),
                 (39.27,s*2.1,1.13,.81),(40.79,s*1.93,.95,.74),(43.75,s*1.11,.04,.06)],
                [EDGE,BEVEL,FACE,HOT,RUNE,FACE,EDGE])
    f.stop = len(f.faces)
    f.pair([(0,3.55,.91,.87),(3.61,3.22,.79,.9),(5.42,3.93,1.29,1.17),
            (6.27,5.37,1.22,1.14),(6.17,7.3,.97,.87),(5.22,8.72,.03,.04)])
    for s in (-1,1):
        f.circle(0,3.86,2.37,.41,1.34*s,[BEVEL,HOT,RUNE,BEVEL])
        f.circle(0,3.76,1.61,.28,1.51*s)
        f.stone(0,3.76,1.17,1.18,.88,1.69*s)
        f.barb(3.96*s,3.52,3.18*s,1.62,.73)


def dawn(f):
    f.sword([(3.77,0,2.21,1.26),(7.12,0,3.07,1.32),(10.72,0,2.36,1.11),
             (12.27,0,2.99,1.2),(13.66,0,2.49,1.04),(34.91,0,1.79,.91),
             (35.24,0,2.23,1.13),(40,0,2.18,.96),(45,0,.03,.04)],
            [EDGE,EDGE,BEVEL,HOT,GOLD,EDGE,EDGE])
    f.stop = len(f.faces)
    for s in (-1,1):
        for x,y,w in [(9.1,3.7,1.52),(6.8,6.6,.99),(5.29,9.04,1.17),
                      (6.14,.82,.98),(4.87,-1.16,1.02),(2.14,-.34,.67)]:
            f.barb(s*1.31,3.74,s*x,y,w,[GOLD,METAL,GOLD,EDGE],swell=.24)
        f.circle(0,3.77,2.42,.56,1.32*s,count=16)
        f.stone(0,3.76,1.679,1.824,.526,2.747*s,[STONE,HOT,HOT,STONE])
        f.circle(0,3.767,1.754,.269,2.687*s,[RUNE,STONE,GOLD,EDGE],count=18)
        f.stone(-.437,4.298,.486,.549,.146,3.149*s,[HOT,HOT,HOT,EDGE])
        # Deep, warm fuller between the two pale flutes. The stop at
        # the base of the spearhead is visible from the other side.
        f.loft([(7.12,0,.52,.214,1.04*s),(12.27,0,.397,.234,.934*s),
                (15.916,0,.362,.151,.852*s),(34.914,0,.329,.149,.719*s),
                (35.293,0,.416,.174,.871*s),(39.684,0,.267,.116,.773*s),
                (42.461,0,.036,.115,.429*s)],RIDGE,[RUNE,GOLD,HOT,RUNE])
        f.trim([(s*2.69,8.19,.11,.19),(s*1.22,6.36,.54,.69),
                (s*.99,4.76,.24,.28)],FRAME,1.31)


def venom(f):
    f.sword([(3.67,0,2.34,1.09),(6,.56,2.27,1.04),(8,1.19,2.39,1.07),
             (10,1.43,2.73,1.12),(12,1.34,2.18,.96),(14,.86,2.22,1.01),
             (16,.18,2.83,1.07),(17.86,-.17,3.72,1.28),(18.82,.59,3.16,1.23),
             (20.22,1.93,2.69,1.17),(22.43,2.58,2.48,1.1),(24,2.17,2.84,1.16),
             (26,1.28,3.24,1.17),(27.11,.78,3.69,1.26),(28.74,1.89,3.15,1.11),
             (31,2.61,2.49,.98),(34.24,2.88,2.09,.91),(37.41,2.37,1.69,.81),
             (40,1.49,1.29,.63),(42.68,.19,.68,.51),(44.7,-.93,.04,.05)],
            [EDGE,BEVEL,FACE,DARK,FACE,RUNE,HOT])
    f.stop = len(f.faces)
    # Wind the tail *around* the grip. The serpent's brow, jaws, slit
    # pupils and fangs are deliberately readable from both broadsides.
    tail=[]
    for i in range(35):
        a=i*math.pi*.118-1.48
        r=1.344+.011*i
        tail.append((-6.24+i*.285,r*math.cos(a),.292+.0162*i,.354+.0178*i,r*math.sin(a)))
    f.loft(tail,[(-1,0),(-.72,.64),(-.27,.932),(.15,.979),(.76,.691),(1,0)],
           [BLACK,METAL,GOLD,METAL,GOLD],curve=True)
    f.trim([(1.48,3.38,1.09,.94),(-1.48,3.78,1.13,.97),(-3.97,3.53,1.29,1.15),
            (-5.83,4.06,1.31,1.28),(-6.74,5.49,1.39,1.27),(-6.91,7.12,1.41,1.33),
            (-6.29,8.57,1.44,1.29),(-5.21,9.35,1.22,1.07),(-4.18,9.45,.92,.97)])
    f.trim([(-5.84,8.89,1.13,1.09),(-4.21,9.55,1.78,1.61),
            (-2.71,9.42,1.34,1.41),(-1.94,8.89,.56,.89)], [BLACK,METAL,GOLD,GOLD])
    f.trim([(-5.64,8.82,.57,.92),(-4.63,7.36,.62,.89),
            (-3.29,6.81,.48,.82),(-2.61,6.77,.08,.26)],FRAME)
    for s in (-1,1):
        f.stone(-3.96,9.58,.78,.81,.51,1.43*s,[BLACK,RUNE,HOT,RUNE])
        f.stone(-3.91,9.61,.18,.49,.21,1.92*s,[BLACK]*4)
        f.barb(-2.84,8.91,-2.76,7.54,.39,[EDGE,EDGE,GOLD,EDGE],.74*s)
        f.barb(-5.13,10.09,-5.98,11.41,.67,FRAME,.68*s)
        for j in range(4):
            f.barb(-6.87+j*.6,6.18-j*.71,-5.94+j*.84,5.47-j*.68,.33,
                   [METAL,GOLD,GOLD,BLACK],1.28*s)
    f.trim([(0,3.67,.91,.89),(3.43,3.04,1.06,.99),(5.43,3.67,1.17,1.14),
            (6.12,5.39,1.31,1.02),(5.83,6.94,.05,.04)])
    f.barb(5.53,4.14,6.93,2.01,1.18)


DESIGNS = (ember,gale,stone,rime,thunder,verdant,hollow,starlit,hourglass,crimson,tide,iron,dune,echo,dawn,venom)


# Forward collar and rear allowance, in rig pixels. Long quillons fold
# toward the lead hand on some hilts. Preserve finger clearance there.
TANG = {
    'ember':(2.65,2.34),   'gale':(2.26,2.31),       'stone':(2.96,2.43),
    'rime':(2.45,2.53),    'thunder':(2.73,2.28),    'verdant':(2.88,2.43),
    'hollow':(2.62,2.21),  'starlit':(2.46,2.28),    'hourglass':(1.53,2.49),
    'crimson':(2.72,2.35), 'tide':(2.65,2.34),       'iron':(2.83,1.87),
    'dune':(2.15,2.18),    'echo':(2.43,2.25),       'dawn':(2.58,2.45),
    'venom':(2.72,2.13)
}


def fit_tang(f):
    """Seat the fittings around two real hands, preserving the tip and
    the faces used for contact. Keep both ends of the handle solid. The
    lower links on Iron and the snake on Venom must follow the bindings.
    This is the last operation on the solid, before either casting."""
    nose,heel = TANG[f.name]
    end=max(y for _,y,_ in f.points)
    def station(y):
        if y < -6.5: return y-heel
        if y < 2: return y-heel+(nose+heel)*(y+6.5)/8.5
        if y <= 7.5: return y+nose
        return y+nose*(end-y)/(end-7.5)
    f.points=[(x,round(station(y),4),z) for x,y,z in f.points]
    f.lookup={p:i for i,p in enumerate(f.points)}
    assert max(y for _,y,_ in f.points)==end and min(y for _,y,_ in f.points)>-15.5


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
    # Keep each of the eleven metal, textile and light channels separate.
    blocks = []
    cells = {}
    for pos,(depth,slot) in sample.items():
        d = max(1,min(4,round(depth*2.0)))
        cells[pos] = slot,d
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
                               (8+(a-.5)*scale,(b-lo)*scale,8+h),str(mat)))
    return blocks, 27.6, (.5-lo)*scale, unit/scale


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
        fit_tang(f)
        assert 0 < f.steel < f.stop <= len(f.faces)
        for column,color in enumerate(' '.join(ALLOYS[key]).split()):
            atlas.paste(swatch(color,row*31+column),(column*32,row*32))
        collection[key] = dict(row=row,points=f.points,faces=f.faces,steel=f.steel,stop=f.stop)
        castings[key] = cast(f)
    import master_burnish
    master_burnish.write(g,list(collection))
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
