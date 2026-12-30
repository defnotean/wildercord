"""Read the wrist, elbow and prop outlines from exported pose transforms."""

from unittest import TestCase

if __package__:
    from .test_civic_carry import vertices
    from .test_civic_fit import farthest, gap, relative, dot
    from .test_civic_portraits import ACTIONS, frames
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_carry import vertices
    from test_civic_fit import farthest, gap, relative, dot
    from test_civic_portraits import ACTIONS, frames
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


class StreetCourtTest(TestCase):
    def test_mason_hangs_the_hammer_outside_the_elbow(self):
        for at in frames(Walk('city_artisan_1', 'idle')):
            side = relative(at('body', (1, 0, 0)), at('body'))
            shoulder = at('arm_right')
            elbow = at('fore_right')
            hand = at('grip_right')
            self.assertGreater(dot(side, relative(hand, shoulder)), 3.55)
            self.assertGreater(dot(side, relative(hand, elbow)), 1.35)
            self.assertLess(hand[1], elbow[1] - 3.75)

    def test_noble_lifts_his_chin_while_mason_cocks_her_head(self):
        # Compare axes in the chest frame so breathing can move both.
        mason = frames(Walk('city_artisan_1', 'idle'))
        noble = frames(Walk('city_noble', 'idle'))
        def elevation(at, axis):
            up = relative(at('body', (0, 1, 0)), at('body'))
            return dot(up, relative(at('head', axis), at('head')))
        for a, b in zip(mason, noble):
            self.assertGreater(elevation(b, (0, 0, -1)), elevation(a, (0, 0, -1)) + .032)
            self.assertLess(elevation(a, (1, 0, 0)), elevation(b, (1, 0, 0)) - .039)

    def test_scholar_shows_the_bindings_below_the_chin(self):
        for name in cuts('scholar'):
            points = vertices(model(name), 'grip_right', 'head')
            with self.subTest(name=name):
                for at in frames(Walk(name, 'idle')):
                    self.assertGreater(gap(at, 'body', (0, 1, 0), 'grip_right',
                                           'head', points), 1.3)
                    # Leave the middle of the shawl exposed at rest.
                    inward = relative(at('body', (-1, 0, 0)), at('body'))
                    edge = farthest(at, 'grip_right', points['grip_right'], inward)
                    self.assertLess(edge, dot(inward, at('body')) - .93)

    def test_ledger_leaves_the_gathered_sleeve_visible(self):
        for name in cuts('banker'):
            points = vertices(model(name), 'grip_right', 'arm_right')
            with self.subTest(name=name):
                for at in frames(Walk(name, 'idle')):
                    side = relative(at('body', (1, 0, 0)), at('body'))
                    cloth = farthest(at, 'arm_right', points['arm_right'], side)
                    book = farthest(at, 'grip_right', points['grip_right'], side)
                    self.assertGreater(cloth - book, 1.6)
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (0, -.25, -1),
                                               'arm_right', 'grip_right', points), .004)

    def test_courtier_turns_the_elbow_out_and_keeps_the_fingers_clear_of_fur(self):
        for name in cuts('noble'):
            points = vertices(model(name), 'cape', 'static_fingers_right')
            with self.subTest(name=name):
                for at in frames(Walk(name, 'idle')):
                    side = relative(at('body', (1, 0, 0)), at('body'))
                    bend = relative(at('fore_right'), at('grip_right'))
                    self.assertGreater(dot(side, bend), 2.1)
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (0, .25, -1), 'cape',
                                               'static_fingers_right', points), .10)
