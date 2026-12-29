"""Run after python tools/orchard_sow.py to check the five orchard stages."""
import json
from math import cos,radians,sin
from pathlib import Path
import unittest
from PIL import Image
from folk_vigil import buttercup

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'


class OrchardSowTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.pig=buttercup()
        cls.clips={n.split('.')[-1]:c.tracks for n,c in cls.pig.clips.items()}

    def test_packed_body_texture_and_clips(self):
        model=self.pig
        stem=model.stem
        self.assertEqual(stem,'folk/buttercup')
        geo=json.loads((ASSETS/'models/entity'/f'{stem}.geo.json').read_text(encoding='utf8'))
        self.assertEqual(geo['minecraft:geometry'][0]['bones'],[j.data for j in model.joints.values()])
        anim=json.loads((ASSETS/'animations/entity'/f'{stem}.animation.json').read_text(encoding='utf8'))
        self.assertEqual(anim['animations'],{n:c.export() for n,c in model.clips.items()})
        with Image.open(ASSETS/'textures/entity'/f'{stem}.png') as loaded:
            self.assertEqual(loaded.convert('RGBA').tobytes(),model.skin.textures['skin'].tobytes())

    def test_bedside_expression(self):
        self.assertEqual(set(self.clips),{'cold','awake','standing','idle','walk'})
        for pose,tracks in self.clips.items():
            eyes=list(tracks['blink']['position'].values())
            self.assertLess(min(z for _,_,z in eyes),-1)
            self.assertEqual(pose=='cold',max(z for _,_,z in eyes)<0)
            for part in ('tail','head','bell','ear_1','ear_-1','fringe_1','fringe_-1'):
                self.assertGreater(len(tracks[part]['rotation']),2,part)

    def test_hooves_touch_the_bed_or_road(self):
        # At rest the hind heel touches first. In bed the edge of a
        # folded upper leg can be the lowest point instead of either toe.
        for label,clip in self.clips.items():
            for name,leg in self.pig.joints.items():
                if not name.startswith('hoof_'):continue
                low=[]
                for i,rotation in enumerate(clip[name]['rotation'].values()):
                    a=radians(rotation[0])
                    y0=leg.point[1]
                    def floor(cube,k):
                        _,dz,_,depth,*_=cube['wildercord_sections'][k]
                        y=cube['origin'][1]+k*cube['size'][1]
                        z=cube['origin'][2]+cube['size'][2]*.5+dz
                        return y0+(y-y0)*cos(a)-(z-leg.point[2])*sin(a)-depth*.5*abs(sin(a))
                    base=min(floor(cube,k) for cube in leg.boxes for k in (0,1))
                    root=list(clip['root']['position'].values())[i*(2 if label=='walk' else 1)][1]
                    shift=list(clip[name]['position'].values())[i][1]
                    low.append(base+root+shift)
                self.assertGreater(min(low),0,(label,name))
                self.assertLess(min(low),.15,(label,name))
                if label=='walk':self.assertGreater(max(low),.67)
                else:self.assertLess(max(low),.09,(label,name))


if __name__=='__main__':
    unittest.main()
