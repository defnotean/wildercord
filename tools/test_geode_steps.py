"""Trace the exported four jaws through both the vertical grab and the forward shock."""
import json
from math import degrees, dist, atan2
import unittest

from test_wing_balance import ASSETS, ordinate, vertices

PIXEL=.91/16
UNIT=((1.,0.,0.,0.),(0.,1.,0.,0.),(0.,0.,1.,0.))


def poses(bones,clip,time):
    world={None:UNIT}
    for bone in bones:
        name=bone['name']
        track=clip['bones'].get(name,{})
        world[name]=tuple(ordinate(row,bone,track,time) for row in world[bone.get('parent')])
    return world


def moved(frame,p):
    x,y,z=p
    return tuple((a*x+b*y+c*z+d)*PIXEL for a,b,c,d in frame)


class SandmawStepsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root=ASSETS/'models/entity/overhaul/sandmaw_wyrm.geo.json'
        clip=ASSETS/'animations/entity/overhaul/sandmaw_wyrm.animation.json'
        cls.bones=json.loads(root.read_bytes())['minecraft:geometry'][0]['bones']
        cls.book={k.split('.')[-1]:v for k,v in json.loads(clip.read_bytes())['animations'].items()}
        cls.points={b['name']:[p for cube in b.get('cubes',[]) for p in vertices(cube)] for b in cls.bones}

    def test_held_aims_through_the_outer_ring(self):
        for i in range(289):
            world=poses(self.bones,self.book['grit'],i/576)
            center=moved(world['cowl'],(0,46.25,-14))
            forward=moved(world['cowl'],(0,46.25,-19))
            self.assertLess(dist(center,(0,3.63*.85,-2.24/2)),.001)
            pitch=degrees(atan2(forward[1]-center[1],center[2]-forward[2]))
            self.assertAlmostEqual(pitch,180*i/288-90,delta=.005)
            self.assertLess(min(moved(world['foot'],p)[1] for p in self.points['foot']),0)

    def test_opposed_jaws_land_within_their_own_footprint(self):
        for name,reach in [('plunge',0),('m5',35.4),('m6',36.1),('m8',37.2)]:
            for i in range(8):
                t=1+i/80
                world=poses(self.bones,self.book[name],t)
                x,y,z=moved(world['cowl'],(0,46.25,-22.4))
                self.assertAlmostEqual(x,0,delta=.0001)
                self.assertAlmostEqual(z,-reach*PIXEL,delta=.0001)
                self.assertGreater(y,.34)
                self.assertLess(y,.60)
                for j in range(4):
                    key='tusk_'+str(j)
                    tooth=[moved(world[key],p) for p in self.points[key]]
                    low=min(p[1] for p in tooth)
                    with self.subTest(action=name,t=t,hinge=j):
                        self.assertGreater(low,-.30)
                        self.assertLess(low,.40)
                        if name=='plunge':
                            self.assertLess(max(dist((x,z),(0,0)) for x,y,z in tooth),1.6)

    def test_carried_target_stays_above_the_bottom_pair(self):
        for i in range(33):
            world=poses(self.bones,self.book['m9'],.86+i/200)
            center=moved(world['cowl'],(0,46.25,-20))
            self.assertLess(dist(center,(0,3.63-1.4+.5,-2.24/2-.3)),.0001)
            for j in range(4):
                key='tusk_'+str(j)
                teeth=[moved(world[key],p) for p in self.points[key]]
                if j in (1,2):self.assertLess(min(p[1] for p in teeth),2.24)
                else:self.assertGreater(max(p[1] for p in teeth),3.34)


if __name__=='__main__':unittest.main()
