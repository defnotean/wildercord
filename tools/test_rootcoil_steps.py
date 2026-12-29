"""Inspect the exported cobra mesh under the stance and spray tracks."""
import json
import math
import unittest

from test_beast_contacts import sampled
from test_wing_balance import ASSETS, vertices


class RootcoilStepsTest(unittest.TestCase):
    def test_teeth_fold_into_the_mouth(self):
        # The lower pair fold on the lower hinge. In particular the
        # small teeth behind them must stay out of the chin on closing.
        for action,t,low in sampled('rootcoil_serpent',64):
            for side in ('right','left'):
                with self.subTest(action=action,t=t,side=side):
                    upper=low['fang_'+side]
                    lower=low['spur_'+side]
                    self.assertGreater(lower,low['lower'])
                    if action=='sleep' and t==0:
                        self.assertGreater(upper,-4.1)
                        self.assertGreater(lower,-6.8)
                    if action=='spray' and .84<t<.88:
                        self.assertLess(upper,-9)
                        self.assertLess(lower,-14)

    def test_each_leaf_bank_leaves_the_lower_bands_free(self):
        leaf=ASSETS/'models/entity/overhaul/rootcoil_leaf.geo.json'
        root=json.loads(leaf.read_bytes())['minecraft:geometry'][0]['bones'][0]
        points=[p for cube in root['cubes'] for p in vertices(cube)]
        self.assertGreater(len(points),150)
        for roll in (-.062,.062):
            # 14 local pixels per radius. Even on the twisted half
            # the bottom .5 radii of the .9-high half remain exposed.
            heights=[(math.sin(roll)*x + math.cos(roll)*y)/14 for x,y,z in points]
            self.assertGreater(min(heights),-.4)
            self.assertGreater(max(heights),1.1)


if __name__=='__main__':unittest.main()
