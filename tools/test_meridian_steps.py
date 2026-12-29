"""Check the astrolabe against the Survey field clock."""
import json
import unittest
from math import dist, hypot

from test_beast_contacts import sampled
from test_wing_balance import ASSETS, ordinate


class MeridianStepsTest(unittest.TestCase):
    def test_support_and_plumb(self):
        for clip,t,low in sampled('glass_cartographer',72):
            with self.subTest(clip=clip,sec=t):
                self.assertGreater(min(low.values()),.05)
                for i in range(4):self.assertAlmostEqual(low['foot'+str(i)],.06,delta=.002)
                if clip in ('m2','m5'):
                    if t==.61:self.assertGreater(low['line7'],15)
                    if t==1:self.assertAlmostEqual(low['line7'],.19,delta=.002)
                else:self.assertGreater(low['line7'],6)

    def test_sight_and_leaf_plane(self):
        geo=ASSETS/'models/entity/overhaul/glass_cartographer.geo.json'
        anim=ASSETS/'animations/entity/overhaul/glass_cartographer.animation.json'
        joints=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        clips=json.loads(anim.read_bytes())['animations']
        for key,clip in clips.items():
            name=key.split('.')[-1]
            if name not in ('idle','walk','m1','m4'):continue
            times=[clip['animation_length']*i/144 for i in range(145)] if clip['loop'] else [1.]
            for t in times:
                axes={None:((1,0,0,0),(0,1,0,0),(0,0,1,0))}
                for bone in joints:
                    n=bone['name']
                    axes[n]=tuple(ordinate(row,bone,clip['bones'].get(n,{}),t) for row in axes[bone.get('parent')])
                def at(n,x,y,z):
                    return tuple(a*x+b*y+c*z+d for a,b,c,d in axes[n])
                if clip['loop']:
                    self.assertAlmostEqual(at('north',0,44.89,-16.48)[1]*.934/16,2.6,delta=.12)
                    for bone in joints:
                        part=bone['name']
                        if part.startswith('petal'):
                            point=bone['pivot']
                            seat=at('compass',*point)
                            self.assertLess(dist(at(part,*point),seat),.002)
                else:
                    a=at('scope',-12,51.73,-6)
                    b=at('scope',-12-18.6*.52,51.73+18.6*.36,-6-18.6*.78)
                    x,y,z=[j-i for i,j in zip(a,b)]
                    span=hypot(x,z)
                    self.assertAlmostEqual(y/span,-.17,delta=.001)
                    self.assertAlmostEqual(x/span,0 if name=='m1' else .8660254,delta=.001)
                    self.assertAlmostEqual(z/span,-1 if name=='m1' else -.5,delta=.001)


if __name__=='__main__':
    unittest.main()
