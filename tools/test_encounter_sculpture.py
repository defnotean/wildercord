"""Inspect articulated encounter sculptures and their checked-in resources.

From the checkout root use python tools/boss_overhaul_art.py [name ...]
and then python tools/test_encounter_sculpture.py [name ...].
"""
import hashlib
import json
from math import isfinite
from pathlib import Path
import sys
import unittest
from PIL import Image
from boss_overhaul_art import PORTRAITS, forest_scales, selected
from rig_art import FACES

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'
SUBJECTS=PORTRAITS


def ring(params,y):
    x,z,w,d,r,rise,fall=params
    w,d=w*.5,d*.5
    assert 0<r<min(w,d)
    corners=((r-w,-d),(w-r,-d),(w,r-d),(w,d-r),
             (w-r,d),(r-w,d),(-w,d-r),(-w,r-d))
    return [(x+i,y+i*rise+j*fall,z+j) for i,j in corners]


def normal(a,b,c):
    x,y,z=(b[i]-a[i] for i in range(3))
    u,v,w=(c[i]-a[i] for i in range(3))
    return y*w-z*v,z*u-x*w,x*v-y*u


def folded(row):
    # Match BedrockGeoRig's side-face winding. A slanted end can
    # cross its neighbour even if each individual ring is well formed.
    low,high=row['wildercord_sections']
    lo,hi=ring(low,0),ring(high,row['size'][1])
    for i,j in zip(range(8),(1,2,3,4,5,6,7,0)):
        a,b,c,d=lo[i],hi[i],hi[j],lo[j]
        p=normal(a,b,c)
        q=normal(a,c,d)
        if sum(u*v for u,v in zip(p,q))<=0:return True
    return False


class EncounterSculptureTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.models=[make() for make in SUBJECTS]

    def test_solid_faces(self):
        for model in self.models:
            sections=0
            for joint in model.joints.values():
                for i,cube in enumerate(joint.boxes):
                    with self.subTest(actor=model.name,bone=joint.name,index=i):
                        self.assertEqual(set(FACES),set(cube['uv']))
                        self.assertGreater(min(cube['size']),0)
                        for key in ('origin','size','pivot','rotation'):
                            self.assertTrue(all(map(isfinite,cube.get(key,()))))
                        for uv in cube['uv'].values():
                            x,y=uv['uv']
                            u,v=uv['uv_size']
                            w,h=model.skin.textures['skin'].size
                            self.assertTrue(0<x<x+u<w and 0<y<y+v<h)
                        if 'wildercord_sections' in cube:
                            sections+=1
                            self.assertFalse(folded(cube),str(cube['wildercord_sections']))
            self.assertGreater(sections,0,model.name)

    def test_rigs_and_clips_on_disk(self):
        for model in self.models:
            with self.subTest(actor=model.name):
                p=ASSETS/'models/entity'/f'{model.stem}.geo.json'
                bones=json.loads(p.read_text(encoding='utf8'))['minecraft:geometry'][0]['bones']
                self.assertEqual([j.data for j in model.joints.values()],bones)
                seen=set()
                for b in bones:
                    if 'parent' in b:self.assertIn(b['parent'],seen)
                    self.assertNotIn(b['name'],seen)
                    seen.add(b['name'])
                q=ASSETS/'animations/entity'/f'{model.stem}.animation.json'
                clips=json.loads(q.read_text(encoding='utf8'))['animations']
                self.assertEqual({n:v.export() for n,v in model.clips.items()},clips)
                for v in clips.values():
                    self.assertTrue(set(v['bones'])<=seen)

    def test_trial_stroke_geometry(self):
        # TrialStroke, OathSteel and EventDuel use the original hammer,
        # halberd and axe. Pin their physical transforms independently of the
        # atlas packing. Artwork alone must not change a strike's reach.
        references={'kharvok':('edge','dc3f5ba9fa3570144bc6629d'),
                    'vaelkhor':('edge','b7b18663525d6e4012bc3ed7'),
                    'bandit_captain':('axe_edge','d047970616b43df6f3ab8afd')}
        for model in self.models:
            if model.name not in references:continue
            name,expected=references[model.name]
            edge=[{k:v for k,v in c.items() if k!='uv'} for c in model.joints[name].boxes]
            geometry=json.dumps(edge,separators=(',',':'),sort_keys=True).encode()
            self.assertEqual(hashlib.sha256(geometry).hexdigest()[:24],expected,model.name)

    def test_trial_strike_transforms(self):
        # A changed ancestor moves a strike even when every contact
        # face is identical. Follow the chain through the entire action.
        strokes={'vaelkhor':('halberd_cleave','370b73099ce3ac78f63a9dc7'),
                 'kharvok':('anvil_shatter','50d15fb5a8cf128cefeb53d1')}
        for model in self.models:
            if model.name not in strokes:continue
            action,expected=strokes[model.name]
            clip=model.clips[f'animation.{model.name}.{action}'].export()
            lineage=[]
            name='edge'
            while name:
                bone=model.joints[name].data
                lineage.append((name,bone['pivot'],clip['bones'].get(name)))
                name=bone.get('parent')
            encoded=json.dumps((clip['animation_length'],lineage),separators=(',',':'),sort_keys=True).encode()
            self.assertEqual(hashlib.sha256(encoded).hexdigest()[:24],expected,model.name)

    def test_rake_knuckles_and_claw_tips(self):
        # TimberRake.point uses the centres of two pieces per digit.
        # WindthrowTest additionally checks animated positions.
        for model in self.models:
            if model.name!='timbermaul_bear':continue
            for side,name in [(-1,'left'),(1,'right')]:
                hand=model.joints['paw_'+name]
                for width,step,y,z in [(3.26,3.33,3.31,-27.97),(1.14,3.72,1.49,-34.68)]:
                    pieces=[cube for cube in hand.boxes if abs(cube['size'][0]-width)<.01]
                    self.assertEqual(len(pieces),5)
                    for digit,cube in enumerate(pieces,-2):
                        center=[a+b*.5 for a,b in zip(cube['origin'],cube['size'])]
                        expected=[side*(17.25+step*digit),y,z+.58*digit*digit]
                        for actual,target in zip(center,expected):
                            self.assertAlmostEqual(actual,target,places=4)
                        self.assertIn('wildercord_sections',cube)

    def test_rootcoil_tube(self):
        for model in self.models:
            if model.name!='rootcoil_serpent':continue
            class Capture:
                def __init__(self):
                    self.ASSETS=ASSETS

                def save(self,image,path):
                    self.image=image
                    self.path=path
            capture=Capture()
            forest_scales(capture)
            self.assertEqual(capture.image.size,(128,64))
            with Image.open(capture.path) as runtime:
                self.assertEqual(runtime.convert('RGBA').tobytes(),capture.image.convert('RGBA').tobytes())

    def test_skin_and_masks(self):
        for model in self.models:
            for channel,sheet in model.skin.textures.items():
                with self.subTest(actor=model.name,layer=channel):
                    suffix='' if channel=='skin' else '_'+channel
                    p=ASSETS/'textures/entity'/f'{model.stem}{suffix}.png'
                    with Image.open(p) as runtime:
                        self.assertEqual(runtime.size,sheet.size)
                        self.assertEqual(runtime.convert('RGBA').tobytes(),sheet.tobytes())
                        self.assertTrue(runtime.getbbox())


if __name__=='__main__':
    SUBJECTS=selected(sys.argv[1:])
    unittest.main(argv=sys.argv[:1])
