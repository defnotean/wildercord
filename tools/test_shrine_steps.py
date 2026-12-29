"""Measure the trial cats' planted and passing feet in the exported clips."""
import json
from math import dist
from pathlib import Path
import unittest
from test_oath_steps import pose,sample

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'


def corners(bone):
    for cube in bone['cubes']:
        x,y,z=cube['origin']
        w,_,d=cube['size']
        u,v,width,depth,r,a,b=cube['wildercord_sections'][0]
        assert a==0 and b==0 and 'rotation' not in cube
        x+=w*.5+u
        z+=d*.5+v
        for s in (-1,1):
            for t in (-1,1):
                yield (x+s*(width*.5-r),y,z+t*depth*.5)
                yield (x+s*width*.5,y,z+t*(depth*.5-r))


def floor(parts,tracks,feet,t):
    ys={}
    for foot,base in feet.items():
        cloud=base
        name=foot
        while name:
            bone=parts[name]
            channels=tracks.get(name,{})
            shift=sample(channels,'position',t)
            rotate=sample(channels,'rotation',t)
            cloud=[pose(p,bone['pivot'],shift,rotate) for p in cloud]
            name=bone.get('parent')
        ys[foot]=min(p[1] for p in cloud),cloud[0]
    return ys


class ShrineStepsTest(unittest.TestCase):
    def test_breathing_and_crossing(self):
        for kind in ('yuki','odie','freya','kuro'):
            name='guardian_'+kind
            geo=ASSETS/'models/entity/overhaul'/f'{name}.geo.json'
            file=ASSETS/'animations/entity/overhaul'/f'{name}.animation.json'
            parts={b['name']:b for b in json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']}
            animations=json.loads(file.read_bytes())['animations']
            feet={n:[p for p in corners(bone) if p[1]<bone['pivot'][1]-3.5]
                  for n,bone in parts.items() if n.startswith(('toe_','heel_'))}
            self.assertEqual(len(feet),4)
            for action in ('idle','walk'):
                with self.subTest(cat=name,action=action):
                    clip=animations['animation.'+name+'.'+action]
                    frames=[floor(parts,clip['bones'],feet,k*clip['animation_length']/64) for k in range(65)]
                    for frame in frames:
                        self.assertGreater(min(y for y,_ in frame.values()),-.04)
                        self.assertGreaterEqual(sum(y<.16 for y,_ in frame.values()),2)
                    for foot in feet:
                        self.assertLess(dist(frames[0][foot][1],frames[-1][foot][1]),.01)
                        if action=='walk':
                            self.assertGreater(max(f[foot][0] for f in frames),.83)
                            self.assertLess(min(f[foot][0] for f in frames),.13)
                        elif kind=='yuki' and foot=='toe_left':
                            self.assertGreater(min(f[foot][0] for f in frames),5)
                        else:
                            self.assertLess(max(dist(f[foot][1],frames[0][foot][1]) for f in frames),.03)


if __name__=='__main__':
    unittest.main()
