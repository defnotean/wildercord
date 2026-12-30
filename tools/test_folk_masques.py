"""Read the actual geometry and texture sheets used by the city stage."""
import hashlib
from unittest import TestCase

if __package__:
    from .test_folk_street import ROOT, model, actions
else:
    from test_folk_street import ROOT, model, actions


class TroupeTest(TestCase):
    def test_the_thirty_six_marks_have_individual_wardrobes(self):
        for folder,ext in (('models','.geo.json'),('textures','.png')):
            root=ROOT/folder/'entity'/'folk'
            paths=[root/('city_masque_'+str(k)+ext) for k in range(1,37)]
            self.assertEqual(set(paths),set(root.glob('city_masque_*'+ext)))
            self.assertEqual(36,len({hashlib.sha256(path.read_bytes()).digest() for path in paths}))

    def test_their_poses_use_the_civic_pivots_and_have_room_for_the_props(self):
        for mark in range(1,37):
            with self.subTest(mark=mark):
                name='city_masque_'+str(mark)
                b=model(name)
                self.assertEqual([0,25.19,0],b['head']['pivot'])
                self.assertEqual([0,14.18,0],b['body']['pivot'])
                self.assertFalse(b['pack']['cubes'])
                self.assertTrue({'idle','talk','greet'}<=actions(name).keys())
                self.assertLess(max(box['size'][0] for box in b['body']['cubes']),7.85)
                rings=[c['wildercord_sections'] for c in b['body']['cubes'] if 'wildercord_sections' in c]
                # Below the chest cloth narrows to the sash on both companies.
                self.assertTrue(any(low[2]>4 and high[2]-low[2]>1.1 for low,high in rings))
                self.assertTrue(b['fine_face']['cubes'] and b['still_eyes']['cubes'])
                for side,s in (('right',1),('left',-1)):
                    sx=b['arm_'+side]['pivot'][0]
                    self.assertLessEqual(s*sx,4.36)
                    self.assertGreaterEqual(s*sx,3.58)
                    self.assertEqual([sx,18.41,0],b['fore_'+side]['pivot'])
                    self.assertEqual([sx,13.56,-.24],b['grip_'+side]['pivot'])
                    self.assertFalse(b['grip_'+side]['cubes'])
                    fingers='static_fingers_'+side
                    detail=b['fine_stitch_'+fingers]
                    self.assertEqual(fingers,detail['parent'])
                    self.assertEqual(9,len(detail['cubes']))
                    self.assertEqual([s*2.07,1.46,0],b['foot_'+side]['pivot'])
                self.assertEqual(2 if 13<=mark<=24 else 12,len(b['hem']['cubes']))
