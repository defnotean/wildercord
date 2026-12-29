"""Support and thread positions on the Hollow Matron's exported keys."""
import json
import unittest
from math import dist

from test_beast_contacts import sampled
from test_wing_balance import ASSETS, ordinate


class WeaverStepsTest(unittest.TestCase):
    def test_ground_and_fangs(self):
        for clip,t,low in sampled('hollow_matron',64):
            with self.subTest(clip=clip,second=t):
                if clip=='m20':
                    for n in ('fang_left','fang_right'):
                        self.assertAlmostEqual(low.pop(n),-.55,delta=.033)
                self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                pads=[y for n,y in low.items() if n.startswith('tip_')]
                self.assertEqual(8,len(pads))
                if clip=='bed':
                    self.assertGreater(min(pads),3)
                elif clip!='m14':
                    self.assertGreaterEqual(sum(y<.48 for y in pads),4)
                if clip in ('idle','m20'):
                    self.assertLess(max(pads),.38)
                for n in ('left','right'):
                    lead=low['tip_'+n+'0']
                    if clip=='m5' and t==1:self.assertGreater(lead,23)
                    if clip=='m8' and t==1:self.assertLess(lead,3)
                    if clip in ('m13','m15') and t==.61:self.assertGreater(lead,15)
                    if clip in ('m13','m15') and t==1:self.assertLess(lead,.47)

    def test_spinneret_and_anchor(self):
        geo=ASSETS/'models/entity/overhaul/hollow_matron.geo.json'
        clips=ASSETS/'animations/entity/overhaul/hollow_matron.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        axes=((1.,0.,0.,0.),(0.,1.,0.,0.),(0.,0.,1.,0.))
        for key,track in book.items():
            clip=key.split('.')[-1]
            if clip not in ('m6','m16','m20','bed','idle'):continue
            for i in range(121 if clip not in ('m6','m16') else 1):
                t=1 if clip in ('m6','m16') else i*track['animation_length']/120
                world={None:axes}
                for bone in bones:
                    n=bone['name']
                    rows=tuple(ordinate(row,bone,track['bones'].get(n,{}),t) for row in world[bone.get('parent')])
                    world[n]=rows
                    def at(x,y,z):return tuple(a*x+b*y+c*z+d for a,b,c,d in rows)
                    if n=='head':
                        if clip in ('m6','m16'):
                            point=tuple(u*.805/16 for u in at(0,23.11,-25.79))
                            self.assertLess(dist((0,1.3 if clip=='m6' else .9,-1.4),point),.001)
                        if clip in ('bed','idle'):
                            y=at(0,27.73,-25.46)[1]
                            self.assertAlmostEqual(y*.805/16,.8 if clip=='bed' else 1.4,delta=.142)
                    if clip=='m20' and n.startswith('fang_'):
                        s=1 if n=='fang_right' else -1
                        tip=at(s*1.43,12.31,-27.71)
                        self.assertLess(dist(tip,(s*2.41,-.49,-1.4*16/.805)),.023)


if __name__=='__main__':
    unittest.main()
