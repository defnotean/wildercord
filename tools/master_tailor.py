"""Sixteen individually cut suits for the original sword armature.
Units are model pixels in each bone's local reference frame. The poses,
contact bones and attack lengths come from the combat rig unchanged.
"""
import json
from rig_art import Rig, FACES
from folk_art import SWATCH, SKINS
from master_marks import HOUSE, TONES, embroider

BONES=('hips','torso','chest','head','ponytail','band_tails','arm_r','forearm_r','hand_r',
       'arm_l','forearm_l','hand_l','leg_r','leg_l','shin_r','shin_l','foot_r','foot_l',
       'coat_l','coat_r','ribbons','scabbard','sheath_hilt')

# The shape of the skull, shoulder, waist, hand and foot is independent
# of overall entity scale. Do not move the wrist pivot for broad hands.
SHAPES={
    'ember':(6.8,7.16,8.98,7.32,3.21,3.67),
    'gale':(6.61,6.35,6.63,5.59,2.44,2.68),
    'stone':(7.61,7.24,10.43,9.38,3.93,4.33),
    'rime':(6.16,6.86,6.72,5.76,2.49,2.91),
    'thunder':(6.92,7.08,8.97,6.97,3.28,3.26),
    'verdant':(6.99,6.57,7.41,6.78,2.61,2.99),
    'hollow':(6.43,7.01,6.53,5.11,2.51,2.69),
    'starlit':(6.67,6.38,6.64,5.78,2.46,2.89),
    'hourglass':(6.94,6.88,8.49,7.67,3.04,3.42),
    'crimson':(6.56,6.79,6.92,5.64,2.49,2.78),
    'tide':(6.77,7.05,8.71,7.41,3.26,3.44),
    'iron':(7.13,7.31,9.54,8.53,3.54,4.13),
    'dune':(6.64,6.85,7.58,6.17,2.74,3.04),
    'echo':(6.75,6.13,6.74,5.59,2.43,2.77),
    'dawn':(6.81,6.92,7.84,7.04,3.06,3.24),
    'venom':(6.51,6.83,7.23,5.68,2.44,2.72),
}


class Figure:
    def __init__(self,school):
        self.school=school
        (self.cloth,self.light,self.dark,self.contrast,self.metal,
         self.hair,self.eye,self.lamp,skin)=HOUSE[school]
        self.hx,self.hy,self.shoulders,self.waist,self.hand,self.shoe=SHAPES[school]
        colors={**SWATCH,**TONES,'skin':SKINS[skin]}
        self.r=Rig(school,colors,{self.lamp:'inlay'})
        for n in BONES:
            setattr(self,n,self.r.joint(n,0,0,0))
        embroider(self.r,school)
        self.blink=set()
        self.gaze=set()
        self.detail=set()
        self.relaxed=set()
        self.holding=set()
        self.measure=None

    def sides(self,*parts):
        for s,end in ((-1,'_r'),(1,'_l')):
            yield (s,*(getattr(self,key+end) for key in parts))

    def eyes(self,*nodes):
        self.gaze.update(id(q) for q in nodes)

    def lids(self,*nodes):
        self.blink.update(id(q) for q in nodes)

    def fine(self,*nodes):
        self.detail.update(id(q) for q in nodes)

    def pack(self):
        # The six rectangles point to shaded or embroidered face tiles.
        # Per-box flags select closed eyes, open eyes, inlay and detail.
        tiles={tuple(t['uv']):m for (m,_,_,_),t in self.r.skin.tiles.items()}
        grouped={} if self.measure is None else {'anatomy':list(self.measure[:11])}
        for n in BONES:
            cubes=[]
            for b in self.r.joints[n].boxes:
                faces=[b['uv'][f] for f in FACES]
                luminous=any(tiles[tuple(t['uv'])]==self.lamp for t in faces)
                flags=(1 if id(b) in self.gaze else 2 if id(b) in self.blink else 0)
                if luminous:flags|=4
                if id(b) in self.detail:flags|=8
                if id(b) in self.relaxed:flags|=16
                if id(b) in self.holding:flags|=32
                if 'pivot' in b:
                    assert all(abs(c-a-d*.5)<.002 for a,d,c in zip(b['origin'],b['size'],b['pivot']))
                # Scale the entire head assembly, including the hanging
                # bones, about the neck. The base armature has a 32-pixel
                # adult and the headwear needs clearance above both eyes.
                origin,dimensions=b['origin'],b['size']
                if self.measure is None and n in ('head','ponytail','band_tails'):
                    small=self.school in ('rime','starlit','echo','gale','crimson','venom','hollow')
                    ratio=.817 if small else .857 if self.school!='stone' else .895
                    y,z=(6,4) if n=='ponytail' else (5,4.5) if n=='band_tails' else (0,0)
                    origin=[round((a+d)*ratio-d,4) for a,d in zip(origin,(0,y,z))]
                    dimensions=[round(a*ratio,4) for a in dimensions]
                cubes.append([flags,*origin,*dimensions,*b.get('rotation',(0,0,0)),
                              *(v for t in faces for v in (*t['uv'],*t['uv_size'])),
                              *(v for level in b.get('wildercord_sections',()) for v in level)])
            if cubes:grouped[n]=cubes
        return grouped


def gem(b,metal,light,x,y,z,r):
    b.box(metal,x,y,z,r*1.63,r*1.63,.62*r,rz=45)
    b.box(light,x,y,z-.39*r,r*1.08,r*1.08,.37*r,rz=45)
    b.box('white',x-.18*r,y+.24*r,z-.6*r,r*.3,r*.33,.12*r,rz=45)


def knot(b,base,cap,x,y,z,r=1):
    b.box(base,x,y,z,1.84*r,1.55*r,1.48*r,rz=32)
    for s in (-1,1):
        b.box(base,x+s*1.24*r,y+.35*r,z-.1,1.71*r,1.13*r,1.13*r,rz=25*s)
        b.box(cap,x+s*1.8*r,y+.19*r,z,1.04*r,1.33*r,.99*r,rz=-32*s)
        b.box(base,x+s*1.14*r,y-.46*r,z,1.45*r,.76*r,.94*r,rz=-16*s)


def pendant(b,base,cap,x,y,z,n=3.7,r=1):
    b.box(cap,x,y,z,r*.53,n,r*.47)
    b.box(cap,x,y-n*.46,z,r*1.26,r*1.26,r*1.12)
    for t in range(-1,2):
        b.box(base,x+t*r*.38,y-n*.5-r*1.74,z,r*.51,r*(2.7+.27*(1-abs(t))),r*.81,rz=5*t)


def bell(b,x,y,z,k=1):
    b.box('gold',x,y+.29*k,z,.31*k,1.93*k,.32*k)
    b.box('gold',x,y-.56*k,z,1.04*k,1.39*k,.97*k)
    b.box('gold',x,y-1.19*k,z,1.54*k,.47*k,1.32*k)
    b.box('walnut',x,y-1.43*k,z,.57*k,.42*k,.64*k)


def make(school):
    from master_measures import carve
    p=Figure(school)
    carve(p)
    return p


def legacy(school):
    """Retain the pre-sculpture designs for visual comparisons."""
    from master_faces import portrait
    from master_dress import habit
    p=Figure(school)
    portrait(p)
    habit(p)
    return p


def write(g):
    from regalia_art import SCHOOLS
    from master_measures import COATS,MEASURES
    assert set(SCHOOLS)==set(HOUSE)==set(SHAPES)==set(COATS)==set(MEASURES)
    folder=g.ASSETS/'rigs'/'dress'
    cloth=g.ASSETS/'textures'/'entity'/'master_rig'/'dress'
    folder.mkdir(exist_ok=True,parents=True)
    cloth.mkdir(exist_ok=True,parents=True)
    rig=json.loads((g.ASSETS/'rigs'/'sword_master.json').read_text(encoding='utf8'))
    bones={b['name'] for b in rig['bones']}
    assert set(BONES)<=bones
    for school in HOUSE:
        p=make(school)
        shapes=p.pack()
        assert 'sword' not in shapes and len(shapes)>=19
        data=json.dumps(shapes,separators=(',',':')).replace('],"','],\n"').replace('],[','],\n[')
        (folder/(school+'.json')).write_text(data+'\n',encoding='utf8',newline='\n')
        p.r.skin.textures['skin'].save(cloth/(school+'.png'))
        p.r.skin.textures['inlay'].save(cloth/(school+'_light.png'))
