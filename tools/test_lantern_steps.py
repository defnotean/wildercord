"""Follow both ends of the lantern chain in every generated move."""
import json
from math import dist
import unittest

from test_beast_contacts import sampled
from test_wing_balance import ASSETS, ordinate


class LanternStepsTest(unittest.TestCase):
    def test_crook_and_train(self):
        for move,t,low in sampled('lantern_bearer',72):
            with self.subTest(move=move,sec=t):
                if move in ('grave','spade'):
                    at=low.pop('staff')
                    if move=='grave' and 1<=t<=2.5:
                        self.assertLess(at,-.55)
                        self.assertGreater(at,-.74)
                    if move=='spade' and t==.61:
                        self.assertLess(at,-.82)
                        self.assertGreater(at,-.88)
                self.assertGreater(min(low.values()),.1,min(low,key=low.get))
                if move=='idle':self.assertLess(low['staff'],.25)

    def test_retaining_hook_and_earth(self):
        geo=ASSETS/'models/entity/overhaul/lantern_bearer.geo.json'
        anim=ASSETS/'animations/entity/overhaul/lantern_bearer.animation.json'
        joints=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        clips=json.loads(anim.read_bytes())['animations']
        poses=set()
        for key,clip in clips.items():
            name=key.split('.')[-1]
            bones=clip['bones']
            if name.startswith('m'):
                contact=tuple(tuple(bones[n]['rotation']['1.0']) for n in
                              ('cowl','sleeve_left','sleeve_right','beacon'))
                self.assertNotIn(contact,poses,name)
                poses.add(contact)
            times={clip['animation_length']*i/80 for i in range(81)}
            if not clip['loop']:times.update((.61,1.))
            for t in sorted(times):
                axes={None:((1,0,0,0),(0,1,0,0),(0,0,1,0))}
                for bone in joints:
                    n=bone['name']
                    if n.startswith(('ribbon','tail','wisp')):continue
                    axes[n]=tuple(ordinate(row,bone,bones.get(n,{}),t) for row in axes[bone.get('parent')])
                def at(n,x,y,z):
                    return tuple(a*x+b*y+c*z+d for a,b,c,d in axes[n])
                hook=at('staff',23.3,48.2,-10)
                eye=at('beacon',23.3,48.2,-10)
                if name!='rite':
                    self.assertLess(dist(hook,eye),.116,(name,t))
                if name=='grave' and 1<=t<=2.5:
                    point=at('staff',13.3,.01,-10)
                    self.assertLess(dist(point,(0,-.56,-1.1*16/.94)),.005)
                if name=='spade' and .34<=t<=.85:
                    point=at('staff',13.3,.01,-10)
                    self.assertLess(dist(point,(1.1*16/.94,-.83,-.6*16/.94)),.005)
                if name=='rite' and .23<=t<=.89:
                    point=at('beacon',23.3,30.37,-10)
                    self.assertLess(dist(point,(0,4.3*16/.94,-.3*16/.94)),.005)
        self.assertEqual(len(poses),16)


if __name__=='__main__':
    unittest.main()
