"""Exercise both wrists and the staff, including the reversing stroke."""

from math import dist
import json
import unittest
from test_wing_balance import ASSETS, ordinate, vertices


class FerryGripTest(unittest.TestCase):
    def test_ferryman_closes_both_grips(self):
        stem='overhaul/reed_crowned_ferryman'
        geo=ASSETS/'models/entity'/f'{stem}.geo.json'
        clips=ASSETS/'animations/entity'/f'{stem}.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        parts={b['name']:b for b in bones}
        grips=[(parts['wrist_'+s],parts['elbow_'+s]) for s in ('left','right')]
        points={b['name']:[p for c in b.get('cubes',[]) for p in vertices(c)] for b in bones}
        axes=((1.,0.,0.,0.),(0.,1.,0.,0.),(0.,0.,1.,0.))
        for key,clip in book.items():
            with self.subTest(clip=key):
                for k in range(73):
                    t=clip['animation_length']*k/72
                    world={None:axes}
                    for b in bones:
                        n=b['name']
                        track=clip['bones'].get(n,{})
                        world[n]=tuple(ordinate(row,b,track,t) for row in world[b.get('parent')])
                        if key.endswith('.die'):continue
                        a,y,c,d=world[n][1]
                        floor=min((a*i+y*j+c*l+d for i,j,l in points[n]),default=1.)
                        self.assertGreater(floor,.15,(n,t))
                    for grip,forearm in grips:
                        self.assertEqual('oar',grip['parent'])
                        x,y,z=grip['pivot']
                        def position(joint):
                            return tuple(a*x+b*y+c*z+d for a,b,c,d in world[joint])
                        gap=dist(position(forearm['name']),position(grip['name']))
                        self.assertLess(gap,.11,(t,forearm['name']))


if __name__=='__main__':
    unittest.main()
