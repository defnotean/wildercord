"""Check the keeper's packed shapes and moving hands, including her tools."""
from math import dist, hypot
import json
from pathlib import Path
import unittest

from PIL import Image
from folk_vigil import pella
from test_oath_steps import pose, sample

ROOT=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'


class OrchardKeeperTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.rig=pella()

    def test_outputs_are_current(self):
        rig=self.rig
        geo=json.loads((ROOT/'models/entity'/f'{rig.stem}.geo.json').read_text(encoding='utf8'))
        self.assertEqual(geo['minecraft:geometry'][0]['bones'],[j.data for j in rig.joints.values()])
        anim=json.loads((ROOT/'animations/entity'/f'{rig.stem}.animation.json').read_text(encoding='utf8'))
        self.assertEqual(anim['animations'],{n:c.export() for n,c in rig.clips.items()})
        with Image.open(ROOT/'textures/entity'/f'{rig.stem}.png') as sheet:
            self.assertEqual(sheet.convert('RGBA').tobytes(),rig.skin.textures['skin'].tobytes())

    def test_silhouette(self):
        def width(joint):
            def extent(c):
                return max([c['size'][0]]+[line[2] for line in c.get('wildercord_sections',[])])
            return max(map(extent,self.rig.joints[joint].boxes))
        self.assertLess(width('body'),9.5)
        self.assertGreater(width('hem'),14.)
        self.assertLess(width('arm_left'),4.)
        self.assertLess(width('arm_right'),4.)
        self.assertEqual(self.rig.joints['willow'].data['parent'],'fore_right')
        self.assertEqual(self.rig.joints['drip'].data['parent'],'grip_left')
        self.assertEqual(self.rig.clips['animation.sister_pella.work'].seconds,5.78)

    def test_chin_neck_pleats_and_fingers(self):
        joints=self.rig.joints
        cheeks=[b for b in joints['head'].boxes if b.get('wildercord_cheek')]
        self.assertTrue(cheeks)
        self.assertGreater(min(b['origin'][1] for b in cheeks),25.8)
        self.assertTrue(all(b['origin'][1]>2.2 for b in joints['hem'].boxes))
        self.assertGreater(len(joints['hem'].boxes),140)
        self.assertEqual([],joints['static_fingers_left'].boxes)
        self.assertGreater(len(joints['grip_left'].boxes),17)
        self.assertEqual('head',joints['reading_glasses'].data['parent'])

    def test_elbow_loop_hand_spacing_and_dipper(self):
        def mark(clip,t,name,point):
            while name:
                track=clip.tracks.get(name,{})
                joint=self.rig.joints[name]
                point=pose(point,joint.point,sample(track,'position',t),sample(track,'rotation',t))
                name=joint.data.get('parent')
            return point
        for clip in self.rig.clips.values():
            for i in range(101):
                second=clip.seconds*i/100
                def at(name,x,y,z):
                    return mark(clip,second,name,(x,y,z))
                left=at('grip_left',-4.43,13.56,-.24)
                right=at('grip_right',4.43,13.56,-.24)
                spoon=at('grip_left',-4.43,17.56,-.829)
                crown=at('head',0,29.239,-.711)
                bottom=at('willow',6.248,8.819,-4.251)
                lid=at('willow',5.472,14.015,-4.88)
                self.assertGreater(dist(left,right),2.85)
                self.assertGreater(dist(spoon,crown),6.3)
                self.assertGreater(dist(lid,right),4.7)
                self.assertGreater(lid[1]-bottom[1],4.75)
                self.assertGreater(bottom[1],8.6)
                self.assertGreater(hypot(bottom[0],bottom[2]),7.87)


if __name__=='__main__':
    unittest.main()
