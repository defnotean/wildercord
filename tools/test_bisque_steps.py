"""Touch the court with the actual six enamel points through each firing."""
import json
from math import dist
import unittest

from test_wing_balance import ASSETS, ordinate, vertices


def transform(bones,tracks,t,tip,axis):
    world={None:axis}
    for bone in bones:
        name=bone['name']
        row=ordinate(world[bone.get('parent')],bone,tracks.get(name,{}),t)
        world[name]=row
    return {name:sum(a*b for a,b in zip(world[name],(*p,1))) for name,p in tip.items()}


class KilnStepsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root=ASSETS/'models/entity/overhaul/kiln_widow.geo.json'
        clip=ASSETS/'animations/entity/overhaul/kiln_widow.animation.json'
        cls.bones=json.loads(root.read_bytes())['minecraft:geometry'][0]['bones']
        cls.book={k.split('.')[-1]:v for k,v in json.loads(clip.read_bytes())['animations'].items()}
        cls.points={b['name']:min((p for cube in b['cubes'] for p in vertices(cube)),key=lambda p:p[1])
                    for b in cls.bones if b['name'].startswith('iron_')}

    def tips(self,name,t):
        axes=[transform(self.bones,self.book[name]['bones'],t,self.points,axis) for axis in (
            (1,0,0,0),(0,1,0,0),(0,0,1,0))]
        return {k:tuple(values[k] for values in axes) for k in self.points}

    def test_six_spikes_and_tripod_support(self):
        self.assertEqual(6,len(self.points))
        self.assertEqual(17,len(self.book))
        for name,clip in self.book.items():
            for i in range(49):
                t=i*clip['animation_length']/48
                h=transform(self.bones,clip['bones'],t,self.points,(0,1,0,0))
                with self.subTest(name=name,t=t):
                    self.assertGreater(min(h.values()),.015)
                    self.assertGreaterEqual(sum(v<.34 for v in h.values()),6 if name=='idle' else 3)
        # Hold the small triangle of a given tooth over the same tile
        # as the belly and shoulder above it shift.
        for i in range(17):
            pose=self.tips('idle',i*self.book['idle']['animation_length']/16)
            for key,tip in self.points.items():
                self.assertLess(dist(pose[key],tip),.018)

    def test_the_scissors_change_leading_point(self):
        for key,high,low in (('m4','left','right'),('m10','right','left')):
            wind=self.tips(key,.61)
            guard=wind['iron_foot_'+high]
            self.assertGreater(abs(guard[0]),25)
            for t in (1,1.09):
                contact=self.tips(key,t)
                lead=contact['iron_foot_'+high]
                lower=contact['iron_foot_'+low]
                self.assertLess(guard[0]*lead[0],0)
                self.assertGreater(lead[1]-lower[1],6)
                self.assertGreater(lower[2]-lead[2],2.4)


if __name__=='__main__':unittest.main()
