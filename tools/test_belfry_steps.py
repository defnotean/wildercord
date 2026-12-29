"""Check the hanging belfry and every side of both broken arches."""
import unittest

from test_beast_contacts import sampled


class BelfryStepsTest(unittest.TestCase):
    def test_tower_and_bronze_clear_the_floor(self):
        clips=set()
        for name,t,lows in sampled('hollow_bell',24):
            clips.add(name)
            with self.subTest(name=name,time=t):
                self.assertGreater(min(lows.values()),.025,min(lows,key=lows.get))
                bells=[h for k,h in lows.items() if k.startswith('chime_')]
                self.assertEqual(4,len(bells))
                if name=='idle':
                    self.assertGreater(min(bells),27)
                    self.assertGreater(max(bells)-min(bells),6)
                    self.assertLess(lows['apse'],.13)
                    self.assertGreater(lows['bell'],7)
                if name!='die':
                    self.assertGreater(min(bells),17)
                    self.assertGreater(lows['bell'],1.1)
                if t==1 and name.startswith('m'):
                    self.assertGreater(lows['ruin_left'],.42)
                    self.assertGreater(lows['ruin_right'],.42)
        self.assertEqual(len(clips),17)


if __name__=='__main__':unittest.main()
