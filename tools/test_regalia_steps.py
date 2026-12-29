"""Observe the exported Raider and Tribulation leader animations."""
import json
import unittest
from math import dist
from test_beast_contacts import sampled
from test_wing_balance import ASSETS
from test_shrine_steps import floor as projected


class RegaliaStepsTest(unittest.TestCase):
    def test_shadow_sword_and_soles(self):
        seen=set()
        for mode,t,low in sampled('tribulation_shadow',64):
            seen.add(mode)
            with self.subTest(clip=mode,second=t):
                self.assertGreater(min(low.values()),.057,min(low,key=low.get))
                soles=low['left_shoe'],low['right_shoe']
                if mode=='idle':
                    self.assertLess(max(soles),.15)
                    self.assertGreater(low['saber'],.17)
                    self.assertLess(low['saber'],.69)
                if mode=='walk':self.assertLess(min(soles),.18)
                if mode.startswith('m') and t==1:
                    self.assertGreater(low['saber'],10)
                    self.assertLess(max(soles),.16)
                if mode=='die' and t>1.14:
                    self.assertLess(max(soles),.13)
                    self.assertLess(low['left_leg'],2.4)
        self.assertEqual(len(seen),15)

    def test_reflection_has_a_backing_inside_the_mirror(self):
        geo=ASSETS/'models/entity/overhaul/tribulation_shadow.geo.json'
        anim=ASSETS/'animations/entity/overhaul/tribulation_shadow.animation.json'
        parts={b['name']:b for b in json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']}
        # EventMantle uses a scaled item at the centre of the local
        # socket and turns it 32 degrees with this mirror's long axis.
        glass=parts['left_glass0']
        x,y,z=glass['pivot']
        self.assertEqual(glass['parent'],'mantle')
        face=glass['cubes'][2]
        self.assertEqual(face['rotation'],[0,0,32])
        self.assertEqual(face['pivot'],glass['pivot'])
        self.assertGreater(face['origin'][2],z-1.13)
        self.assertLess(face['origin'][2],z-.75)
        self.assertGreater(min(row[2] for row in face['wildercord_sections']),3.5)
        self.assertGreater(face['size'][1],4.7)
        for clip in json.loads(anim.read_bytes())['animations'].values():
            for side in ('left','right'):
                for i in range(4):
                    track=clip['bones'][side+'_glass'+str(i)]
                    self.assertEqual(set(track),{'position','rotation'})
                    self.assertGreaterEqual(len(track['position']),3)
                    self.assertGreaterEqual(len(track['rotation']),3)

    def test_captain_knows_when_the_edge_meets_the_ground(self):
        # The m2 axe briefly digs into the ground after its overhead arc.
        # m3 begins with a resting edge. Neither boot nor haft may sink.
        high={}
        airborne=False
        buried=[]
        for mode,t,low in sampled('bandit_captain',108):
            with self.subTest(clip=mode,second=t):
                edge=low.pop('axe_edge')
                self.assertGreater(min(low.values()),.012,min(low,key=low.get))
                self.assertGreater(edge,-.48)
                if edge<0:
                    self.assertEqual('m2',mode)
                    self.assertTrue(1.06<t<1.13)
                    buried.append(edge)
                soles={k:v for k,v in low.items() if k.endswith('_boot')}
                self.assertEqual(len(soles),2)
                if mode=='idle':self.assertLess(max(soles.values()),.17)
                if mode=='walk':
                    self.assertLess(min(soles.values()),.19)
                    for k,v in soles.items():high[k]=max(high.get(k,0),v)
                if mode=='m2' and .8<t<1.2 and min(soles.values())>.78:airborne=True
                if mode=='m2' and t==.61:self.assertGreater(edge,39)
                if mode=='m2' and t==1:self.assertAlmostEqual(edge,4.95,delta=.02)
                if mode=='m3' and t==.61:self.assertAlmostEqual(edge,0,delta=.01)
        self.assertGreaterEqual(len(buried),2)
        self.assertLess(min(buried),-.41)
        self.assertEqual(len(high),2)
        self.assertGreater(min(high.values()),3)
        self.assertTrue(airborne)

    def test_captain_idle_has_no_sideways_slip(self):
        geo=ASSETS/'models/entity/overhaul/bandit_captain.geo.json'
        anim=ASSETS/'animations/entity/overhaul/bandit_captain.animation.json'
        parts={b['name']:b for b in json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']}
        idle=json.loads(anim.read_bytes())['animations']['animation.bandit_captain.idle']
        boots={n:[b['pivot']] for n,b in parts.items() if n.endswith('_boot')}
        rest=projected(parts,idle['bones'],boots,0)
        for k in range(65):
            foot=projected(parts,idle['bones'],boots,idle['animation_length']*k/64)
            for key in boots:self.assertLess(dist(rest[key][1],foot[key][1]),.013)


if __name__=='__main__':
    unittest.main()
