"""Read the shipped joints and tracks, including the cut corners of the paws."""
import json
import unittest
from shrine_beasts import KATA
from test_beast_contacts import sampled
from test_oath_steps import sample
from test_wing_balance import ASSETS


def clips(kind):
    p=ASSETS/'animations/entity/overhaul'/f'guardian_{kind}.animation.json'
    return {name.split('.')[-1]:v for name,v in json.loads(p.read_bytes())['animations'].items()}


class ShrineBalanceTest(unittest.TestCase):
    def test_floor_in_motion(self):
        for kind in KATA:
            seen=set()
            for mode,t,low in sampled('guardian_'+kind,72):
                seen.add(mode)
                with self.subTest(cat=kind,clip=mode,second=t):
                    self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                    if mode=='die':
                        self.assertLess(min(low.values()),.96)
                    if mode in ('idle','walk'):
                        self.assertLess(min(low.values()),.12)
                        if kind=='kuro':
                            self.assertGreater(low['night_knot'],.71)
                            chain=low['crescent']-low['night_knot']
                            self.assertTrue(4.2<chain<5.2,chain)
                    if mode.startswith('m') and t==.61:
                        self.assertLess(min(low.values()),.43)
            self.assertEqual(seen,{'idle','walk','cast','open','die',*('m'+str(i+1) for i in range(12))})

    def test_original_strike_travel_and_timing(self):
        for kind,actions in KATA.items():
            moves=clips(kind)
            poses=set()
            for i,(_,_,turn,side,push,*_) in enumerate(actions):
                clip=moves['m'+str(i+1)]
                with self.subTest(cat=kind,move=i+1):
                    self.assertEqual(clip['animation_length'],1.7436)
                    tracks=clip['bones']
                    root=tracks['root']['position']
                    self.assertAlmostEqual(root['0.61'][2],1.21)
                    self.assertAlmostEqual(root['1.0'][2],-.039*push,places=4)
                    self.assertAlmostEqual(root['1.1014'][2],-.039*push,places=4)
                    self.assertAlmostEqual(root['1.4759'][2],-1.)
                    self.assertAlmostEqual(root['1.7436'][2],0.)
                    self.assertAlmostEqual(tracks['chest']['rotation']['1.0'][1],turn*side*.49)
                    poses.add(tuple(tuple(tracks[key]['rotation']['1.0'])
                                    for key in ('arm_left','arm_right','head')))
            self.assertEqual(len(poses),12)

    def test_guardian_expressions(self):
        for kind,center in (('freya',.62),('yuki',.38),('kuro',.73)):
            moves=clips(kind)
            blink=moves['idle']['animation_length']*center
            for n in ('lid_right','lid_left'):
                with self.subTest(cat=kind,lid=n):
                    track=moves['idle']['bones'][n]
                    self.assertEqual(sample(track,'rotation',blink)[0],0)
                    self.assertEqual(sample(track,'position',blink)[1],0)
                    self.assertGreater(sample(track,'rotation',blink-.36)[0],60)
                    self.assertGreater(sample(track,'rotation',blink+.36)[0],60)
                    self.assertEqual(sample(moves['die']['bones'][n],'rotation',1.6)[0],0)
                    for i in range(12):
                        action=moves['m'+str(i+1)]['bones'][n]
                        self.assertLess(sample(action,'rotation',.61)[0],31)
                        self.assertEqual(sample(action,'rotation',1)[0],72)
        moves=clips('odie')
        for side in ('left','right'):
            key='smile_'+side
            self.assertGreater(sample(moves['m1']['bones'][key],'position',.61)[1],.3)
            self.assertLess(sample(moves['m1']['bones'][key],'position',1)[1],-.28)


if __name__=='__main__':
    unittest.main()
