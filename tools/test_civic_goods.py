"""Track loose goods and tool movement against the exported clothes."""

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


def section(joint, index):
    return tuple(rounded_edges(dict(joint, cubes=joint['cubes'][index])))


class StreetGoodsTest(TestCase):
    def test_hammer_rises_past_the_sleeve_and_clears_the_lower_bib(self):
        for name in cuts('blacksmith'):
            rig = model(name)
            tool = rig['grip_right']
            head = vertices(rig, 'arm_right')
            head['grip_right'] = section(tool, slice(2, None))
            heel = {'grip_right': section(tool, slice(1, 2)),
                    'work_apron': section(rig['work_apron'], slice(0, 1))}
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        # The hammer passes above and outside the sleeve
                        # at rest, then in front of it on the downswing.
                        self.assertGreater(max(gap(at, 'body', axis, 'arm_right',
                                                   'grip_right', head)
                                               for axis in ((.75, 1, 0), (.5, 1, 0),
                                                            (0, 1, -1.5))), .01)
                        self.assertGreater(gap(at, 'body', (0, .75, -1),
                                               'work_apron', 'grip_right', heel), .85)

    def test_contents_of_mortar_clear_the_shawl_and_leaves_fall_beyond_the_sleeve(self):
        for name in cuts('alchemist'):
            rig = model(name)
            points = vertices(rig, 'cape', 'grip_right', 'sprig', 'arm_right')
            points['sprig'] = tuple(p for p in points['sprig'] if p[1] < -6)
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (0, 0, -1),
                                               'cape', 'grip_right', points), .09)
                        self.assertGreater(gap(at, 'arm_right', (1, -.5, -.25),
                                               'arm_right', 'sprig', points), .08)

    def test_each_load_clears_its_own_hem_or_cuff_on_the_quay(self):
        fish, fan, scales, lamp = cuts('fishmonger')
        for name, normal in ((fish, (-1, .125, -.375)),
                             (fish + '_rain', (-1, .125, -.375)),
                             (fan, (-1, .25, -1.25)),
                             (scales, (-1, .25, -.5))):
            rig = model(name)
            points = vertices(rig, 'cod', 'hem')
            if name in (fish, fish + '_rain'):
                # Two floats and their ties precede the ten curled
                # palm and finger pieces at the end of the net.
                points['carried_net'] = section(rig['carried_net'], slice(-16, -10))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'hem', normal, 'hem', 'cod', points), .01)
                        if 'carried_net' in points:
                            self.assertGreater(gap(at, 'hem', (1, .125, -.75),
                                                   'hem', 'carried_net', points), .05)
        rig = model(lamp)
        points = vertices(rig, 'arm_left')
        # The wide upper gold rim beside the sleeve as the wrist rises.
        points['bait'] = section(rig['bait'], slice(24, 25))
        for action in ACTIONS:
            with self.subTest(name=lamp, action=action):
                for at in frames(Walk(lamp, action)):
                    self.assertGreater(gap(at, 'bait', (0, -.75, -1),
                                           'arm_left', 'bait', points), .05)
