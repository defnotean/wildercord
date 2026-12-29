"""Check the tailor's sling, the scholar's volumes and both loaded baskets."""

from math import dist
from unittest import TestCase

if __package__:
    from .test_civic_fit import gap
    from .test_civic_portraits import ACTIONS, frames, lowest, rounded_edges
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_fit import gap
    from test_civic_portraits import ACTIONS, frames, lowest, rounded_edges
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


def vertices(joints, *names):
    result = {}
    for name in names:
        points = tuple(rounded_edges(joints[name]))
        detail = joints.get('fine_stitch_' + name)
        if detail:
            assert detail['pivot'] == joints[name]['pivot']
            points += tuple(rounded_edges(detail))
        result[name] = points
    return result


class StreetCarryTest(TestCase):
    def test_roll_case_moves_with_the_belt_but_clears_the_coat_and_sleeve(self):
        for name in cuts('clothier'):
            joints = model(name)
            self.assertEqual(joints['sling']['parent'], 'pack')
            points = vertices(joints, 'pack', 'hem', 'cape', 'fore_left')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        loop = at('body', (-3.171, 2.593, .436))
                        self.assertLess(dist(loop, at('sling')), .6)
                        self.assertGreater(lowest(at, 'pack', points['pack']), .15)
                        # The case is outside the tail, behind the lapel
                        # and below the elbow as the shears open.
                        for part, axis in (('hem', (-1, .125, .25)),
                                           ('cape', (-1, 0, -.75)),
                                           ('fore_left', (-1, -1.625, .75))):
                            self.assertGreater(gap(at, 'body', axis, part, 'pack', points), .15)

    def test_baskets_rest_in_front_of_clothing_during_the_full_arm_swing(self):
        for trade, load in (('baker', 'loaves'), ('townsfolk', 'apples')):
            for name in cuts(trade):
                points = vertices(model(name), 'body', load)
                for action in ACTIONS:
                    with self.subTest(name=name, action=action):
                        for at in frames(Walk(name, action)):
                            self.assertGreater(gap(at, 'body', (0, 0, -1),
                                                   'body', load, points), .012)

    def test_scholar_can_read_without_a_cover_crossing_the_chin_or_glasses(self):
        for name in cuts('scholar'):
            points = vertices(model(name), 'head', 'eyewear', 'grip_right')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (-.25, 1, .375),
                                               'grip_right', 'head', points), 1.5)
                        self.assertGreater(gap(at, 'body', (-.125, 1, .25),
                                               'grip_right', 'eyewear', points), 2.5)
