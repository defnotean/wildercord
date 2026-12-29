"""Warden contact points sampled from the actual exported skeletal mesh."""
import json
from math import dist
import unittest
from test_beast_contacts import sampled
from test_wing_balance import ASSETS, ordinate


class BellStepsTest(unittest.TestCase):
    def test_strike_silhouettes(self):
        path=ASSETS/'animations/entity/overhaul/drowned_bell_warden.animation.json'
        book=json.loads(path.read_bytes())['animations']
        distinct=set()
        for i in range(1,19):
            move=book['animation.drowned_bell_warden.m'+str(i)]
            self.assertGreater(move['animation_length'],1)
            joints=move['bones']
            at=tuple(tuple(joints[key]['rotation']['1.0']) for key in
                     ('bell','wreck','shoulder_left','shoulder_right'))
            self.assertNotIn(at,distinct,i)
            distinct.add(at)

    def test_stance_impact_and_clearance(self):
        for name,t,low in sampled('drowned_bell_warden',96):
            with self.subTest(clip=name,t=t):
                if name in ('m5','m16','stuck'):
                    tongue=low.pop('tongue')
                    if name=='stuck' or t==1:
                        self.assertAlmostEqual(tongue,-.26 if name=='m5' else -.58,delta=.006)
                self.assertGreater(min(low.values()),.05,min(low,key=low.get))
                ankles=[low['boot_'+n] for n in ('left','right')]
                fists=[low['knuckles_'+n] for n in ('left','right')]
                self.assertLess(min(ankles),.25)
                if name in ('idle','bed','stuck'):self.assertLess(max(fists),.36)
                if name in ('m5','m6','m16') and t==1:self.assertLess(max(fists),.36)
                if name in ('m5','m6','m16') and t==.61:self.assertGreater(min(fists),28)
                if name=='walk':self.assertLess(min(fists),.39)

    def test_clapper_and_driving_fists(self):
        geo=ASSETS/'models/entity/overhaul/drowned_bell_warden.geo.json'
        clips=ASSETS/'animations/entity/overhaul/drowned_bell_warden.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        unit=1.01/16
        for label,c in book.items():
            clip=label.split('.')[-1]
            if clip not in ('stuck','m5','m16','m6','cover'):continue
            times=[1.]
            if clip=='stuck':times=[i/80 for i in range(145)]
            if clip=='cover':times=[1+i/80 for i in range(95)]
            for t in times:
                axes={None:((1,0,0,0),(0,1,0,0),(0,0,1,0))}
                for bone in bones:
                    n=bone['name']
                    rows=tuple(ordinate(row,bone,c['bones'].get(n,{}),t) for row in axes[bone.get('parent')])
                    axes[n]=rows
                    def point(x,y,z):return tuple((a*x+b*y+c*z+d)*unit for a,b,c,d in rows)
                    if n=='tongue' and clip in ('m5','m16','stuck'):
                        expected=(0,-(.26 if clip=='m5' else .58)*unit,-(2 if clip=='m5' else 3.4))
                        self.assertLess(dist(expected,point(0,26.71,-15.32)),.001)
                    if n=='bell' and clip=='cover':
                        self.assertLess(dist((0,.19*unit,-3.5),point(0,34.86,-15.32)),.001)
                    if n.startswith('knuckles_') and clip=='m6':
                        self.assertAlmostEqual(point(-26 if n.endswith('left') else 26,0,-23.4)[2],-2.2,delta=.009)


if __name__=='__main__':
    unittest.main()
