"""Contact and clearance through the public-facing poses and their transitions."""

from unittest import TestCase

if __package__:
    from .test_civic_carry import vertices
    from .test_civic_fit import gap
    from .test_civic_portraits import ACTIONS, frames, rounded_edges
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_carry import vertices
    from test_civic_fit import gap
    from test_civic_portraits import ACTIONS, frames, rounded_edges
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


class StreetReachTest(TestCase):
    def test_ribbon_misses_the_raised_shoulder_as_the_register_opens(self):
        for name in cuts('guild_receptionist'):
            points = vertices(model(name), 'arm_right', 'ribbon', 'body', 'grip_right')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        # The trailing ends fan out as the clerk looks
                        # up. Either edge of the bevel can be nearest.
                        self.assertGreater(max(
                            gap(at, 'arm_right', (1, lift, 0), 'arm_right', 'ribbon', points)
                            for lift in (.25, .625)), .01)
                        self.assertGreater(gap(at, 'body', (.25, .125, -1),
                                               'body', 'grip_right', points), .18)

    def test_censer_passes_in_front_of_the_embracing_cuff(self):
        for name in cuts('cleric'):
            points = vertices(model(name), 'drape_left', 'censer')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'drape_left', (0, -.125, -1),
                                               'drape_left', 'censer', points), .05)

    def test_flared_bell_misses_the_laurels_as_the_caller_turns(self):
        for name in cuts('arena_promoter'):
            joints = model(name)
            points = vertices(joints, 'head')
            horn = joints['grip_left']
            # Separate the flare and inner bore from the mouthpiece,
            # which must actually come up to the caller's mouth.
            points['grip_left'] = tuple(rounded_edges(dict(horn, cubes=horn['cubes'][5:])))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'head', (-.625, -.5, -1),
                                               'head', 'grip_left', points), .5)

    def test_drawing_rolls_clear_the_scarf_and_stone_clears_the_boot(self):
        for name in cuts('artisan'):
            joints = model(name)
            points = vertices(joints, 'head', 'grip_right', 'foot_right')
            # The three plan rolls sit between the pack and its strap.
            pack = joints['pack']
            points['pack'] = tuple(rounded_edges(dict(pack, cubes=pack['cubes'][1:19])))
            points['grip_right'] = tuple(p for p in points['grip_right'] if p[1] > 7)
            for action in (*ACTIONS, 'repair'):
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (.75, -.5, 1),
                                               'head', 'pack', points), .15)
                        # The stone passes beside, diagonally across or
                        # ahead of the toe as the arm starts to swing.
                        self.assertGreater(max(gap(at, 'foot_right', axis, 'foot_right',
                                                   'grip_right', points)
                                               for axis in ((1, 0, -.25), (.75, .5, -1),
                                                            (0, .25, -1))), .01)
