"""Check the pail, broom and folded kerchief against the exported poses."""

from unittest import TestCase

if __package__:
    from .test_civic_fit import gap
    from .test_civic_portraits import frames, rounded_edges
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_fit import gap
    from test_civic_portraits import frames, rounded_edges
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


class StreetWearTest(TestCase):
    def test_sweeper_leans_on_the_broom_but_carries_it_clear_of_the_advancing_toe(self):
        for name in cuts('sweeper'):
            with self.subTest(name=name):
                joints = model(name)
                corners = {key: tuple(rounded_edges(joints[key])) for key in ('foot_left', 'grip_left')}
                for at in frames(Walk(name, 'idle')):
                    foot = at('grip_left', (0, -21.59, -1.239))
                    self.assertGreater(foot[0], at('grip_left')[0] + 2)
                for at in frames(Walk(name, 'walk')):
                    self.assertGreater(gap(at, 'body', (-1, 0, 0), 'foot_left',
                                           'grip_left', corners), .04)

    def test_water_is_visible_inside_the_rim_and_below_the_stave_ends(self):
        for name in cuts('sweeper'):
            with self.subTest(name=name):
                pail = model(name)['pail']['cubes']
                staves = [box for box in pail if box['size'][1] > 6]
                self.assertEqual(12, len(staves))
                lip = min(box['origin'][1]+box['size'][1] for box in staves)
                water = max(box['origin'][1]+box['size'][1] for box in pail if box['size'][0] > 5)
                self.assertGreater(lip - water, 1)
                self.assertLess(lip - water, 2)

    def test_scarf_tails_clear_the_raised_sleeve_through_the_idle_head_turn(self):
        for name in cuts('townsfolk'):
            with self.subTest(name=name):
                joints = model(name)
                head = joints['head']
                folds = [box for box in head['cubes'] if box['uv']['west']['uv_size'] == [13, 12]]
                self.assertGreaterEqual(len(folds), 4)
                tails = [box for box in folds if box['origin'][1] < 28]
                self.assertEqual(2, len(tails))
                corners = {'arm_right': tuple(rounded_edges(joints['arm_right'])),
                           'head': tuple(rounded_edges(dict(head, cubes=tails)))}
                for at in frames(Walk(name, 'idle')):
                    self.assertGreater(gap(at, 'body', (0, 1, .5),
                                           'arm_right', 'head', corners), .08)
