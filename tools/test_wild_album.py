"""Run after python tools/wild_album.py. Check the six field rigs,
garden, trinket attachments and wing palettes against packaged assets.
"""
import json
from math import isfinite
from pathlib import Path
import unittest
from PIL import Image
import wild_album
from rig_art import FACES
from test_encounter_sculpture import folded

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'

# Each pair names a moving bone and the local frame it rides in.
CARRIERS={
    'lumen_stag':{'neck':'body','jaw':'head','horn_#':'head','ear_#':'head',
                  'rear_#_shin':'rear_#','fore_#_shin':'fore_#',
                  'rear_#_hoof':'rear_#_shin','fore_#_hoof':'fore_#_shin'},
    'rimehare':{'muzzle':'head','ear_#':'head','heel_#':'haunch_#','paw_#':'fore_#'},
    'thistle_hedgehog':{'mantle':'body','snout':'head','ear_#':'head',
                         'trinket_0':'mantle','trinket_1':'mantle','trinket_2':'mantle'},
    'glimmerwing':{'feeler_#':'head','fore_#':'body','hind_#':'body','abdomen':'body'},
    'cinderfox':{'ear_#':'head','paw_#':'fore_#','heel_#':'rear_#','brush':'tail','ember':'brush'},
    'mossback_tortoise':{'neck':'root','head':'neck','moss':'shell','fine_hangers':'moss',
                         'orchid_0':'moss','orchid_1':'moss',
                         'fore_#':'root','rear_#':'root'},
}


class WildAlbumTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.models={fn.__name__:fn() for fn in wild_album.SUBJECTS}

    def test_bone_hierarchy_and_packaged_clips(self):
        self.assertEqual(set(CARRIERS),set(self.models))
        for species,rig in self.models.items():
            with self.subTest(species=species):
                self.assertEqual(rig.stem,'field/'+species)
                file=ASSETS/'models/entity'/f'{rig.stem}.geo.json'
                bones=json.loads(file.read_text(encoding='utf8'))['minecraft:geometry'][0]['bones']
                self.assertEqual([j.data for j in rig.joints.values()],bones)
                names={}
                for bone in bones:
                    self.assertNotIn(bone['name'],names)
                    if 'parent' in bone:
                        self.assertIn(bone['parent'],names)
                    names[bone['name']]=bone.get('parent')
                file=ASSETS/'animations/entity'/f'{rig.stem}.animation.json'
                clips=json.loads(file.read_text(encoding='utf8'))['animations']
                self.assertEqual({n:c.export() for n,c in rig.clips.items()},clips)
                for clip in clips.values():
                    self.assertTrue(set(clip['bones'])<=names.keys())
                for child,parent in CARRIERS[species].items():
                    for side in ('left','right') if '#' in child else ('',):
                        name=child.replace('#',side)
                        self.assertEqual(names[name],parent.replace('#',side),name)
                if species!='glimmerwing':
                    for side in ('left','right'):
                        self.assertEqual(names['eye_'+side],'head')
                        self.assertEqual(names['closed_'+side],'head')

    def test_tapered_solids_and_safe_uvs(self):
        for species,rig in self.models.items():
            w,h=rig.skin.textures['skin'].size
            for bone in rig.joints.values():
                for i,cube in enumerate(bone.boxes):
                    with self.subTest(species=species,joint=bone.name,box=i):
                        self.assertGreater(min(cube['size']),0)
                        self.assertEqual(set(cube['uv']),set(FACES))
                        for channel in ('origin','rotation','size','pivot'):
                            self.assertTrue(all(map(isfinite,cube.get(channel,()))))
                        if 'wildercord_sections' in cube:
                            self.assertFalse(folded(cube))
                        for uv in cube['uv'].values():
                            x,y=uv['uv']
                            u,v=uv['uv_size']
                            self.assertTrue(0<x<x+u<w and 0<y<y+v<h)

    def test_lights_and_separate_wing_palettes(self):
        for name,rig in self.models.items():
            expected={'skin'}
            if name!='thistle_hedgehog':
                expected.add('glow')
            if name=='glimmerwing':
                expected.update(('rose','rose_glow','amber','amber_glow'))
            self.assertEqual(set(rig.skin.textures),expected)
            seen=set()
            for key,image in rig.skin.textures.items():
                suffix='' if key=='skin' else '_'+key
                file=ASSETS/'textures/entity'/f'{rig.stem}{suffix}.png'
                with self.subTest(file=file), Image.open(file) as disk:
                    raw=disk.convert('RGBA').tobytes()
                    self.assertEqual(raw,image.tobytes())
                    self.assertTrue(image.getbbox())
                    self.assertNotIn(raw,seen)
                    seen.add(raw)

    def test_ground_and_crown_offsets(self):
        for species,rig in self.models.items():
            if species=='glimmerwing':
                continue
            foot=('fore_','rear_','hind_','paw_','heel_','haunch_')
            for bone in rig.joints.values():
                if not bone.name.startswith(foot):
                    continue
                # The Java pose solver relies on these pad and joint locations.
                if species=='lumen_stag' and bone.name.endswith('_hoof'):
                    self.assertEqual(bone.point[1],1.77)
                if species=='cinderfox' and bone.name.startswith(('paw_','heel_')):
                    self.assertEqual(bone.point[1],.87)
        shell=self.models['mossback_tortoise'].joints['shell']
        self.assertEqual(shell.point[1],11)
        self.assertAlmostEqual(17.04,max(b['origin'][1]+b['size'][1] for b in shell.boxes),places=3)


if __name__=='__main__':
    unittest.main()
