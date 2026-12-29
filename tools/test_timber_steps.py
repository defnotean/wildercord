"""Ground contact and the exact ten-point rake on the shipped bear."""
import json
from math import cos,dist,radians,sin
import unittest

from test_beast_contacts import sampled
from test_oath_steps import pose,sample
from test_wing_balance import ASSETS


class TimberStepsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        geo=ASSETS/'models/entity/overhaul/timbermaul_bear.geo.json'
        anim=ASSETS/'animations/entity/overhaul/timbermaul_bear.animation.json'
        cls.joints={j['name']:j for j in json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']}
        cls.animations=json.loads(anim.read_bytes())['animations']

    def test_weight_on_pads_and_flank(self):
        raised={}
        for clip,t,low in sampled('timbermaul_bear',80):
            with self.subTest(clip=clip,t=t):
                self.assertGreater(min(low.values()),.02,min(low,key=low.get))
                legs={k:v for k,v in low.items() if k.startswith(('heel_','paw_'))}
                self.assertEqual(len(legs),4)
                if clip=='idle':self.assertLess(max(legs.values()),.21)
                if clip=='walk':
                    self.assertGreaterEqual(sum(v<.39 for v in legs.values()),2)
                    for k,v in legs.items():raised[k]=max(v,raised.get(k,0))
                if clip in ('m5','die'):self.assertLess(min(low.values()),.87)
                if clip in ('m2','m15') and .625<=t<=1.375:
                    active,other=('left','right') if clip=='m2' else ('right','left')
                    self.assertGreater(legs['paw_'+active],1.9)
                    self.assertLess(legs['paw_'+other],.33)
                if clip in ('m4','m12','m14','m1') and t==.61:
                    self.assertGreater(min(legs['paw_left'],legs['paw_right']),16)
                    self.assertLess(max(legs['heel_left'],legs['heel_right']),.33)
        self.assertEqual(len(raised),4)
        self.assertGreater(min(raised.values()),4.4)

    def test_knuckle_and_hook_through_the_half_turn(self):
        # Match TimberRake.point at subdivisions smaller than one server chord.
        # During contact each ancestor has at most one moving rotation axis.
        # Linear interpolation on that axis follows the same quaternion arc.
        pitch=radians(25)
        for clip,side,hand in [('m15',1,'paw_right'),('m2',-1,'paw_left')]:
            tracks=self.animations['animation.timbermaul_bear.'+clip]['bones']
            for width,step,y,z in [(3.26,3.33,3.31,-27.97),(1.14,3.72,1.49,-34.68)]:
                cubes=[p for p in self.joints[hand]['cubes'] if abs(p['size'][0]-width)<.01]
                self.assertEqual(len(cubes),5)
                for digit,cube in enumerate(cubes,-2):
                    center=[x+.5*w for x,w in zip(cube['origin'],cube['size'])]
                    dy,dz=y-24.74,z+.58*digit**2+10.2
                    x=17.25+step*digit
                    height=24.04+dy*cos(pitch)-dz*sin(pitch)
                    depth=-13.2+dz*cos(pitch)+dy*sin(pitch)
                    for tick in range(73):
                        t=.625+.75*tick/72
                        part=hand
                        here=center
                        while part:
                            joint=self.joints[part]
                            channels=tracks.get(part,{})
                            here=pose(here,joint['pivot'],sample(channels,'position',t),sample(channels,'rotation',t))
                            part=joint.get('parent')
                        a=radians(20.883525-90+180*tick/72)
                        aim=side*(x*cos(a)+depth*sin(a)),height,depth*cos(a)-x*sin(a)
                        self.assertLess(dist(here,aim),.0002,(clip,digit,t))


if __name__=='__main__':
    unittest.main()
