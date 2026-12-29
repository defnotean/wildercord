"""Check the moving clearance of regalia, cap ties, books and wicker rims."""

from unittest import TestCase

if __package__:
    from .test_civic_carry import vertices
    from .test_civic_fit import gap
    from .test_civic_goods import section
    from .test_civic_portraits import ACTIONS, frames
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_carry import vertices
    from test_civic_fit import gap
    from test_civic_goods import section
    from test_civic_portraits import ACTIONS, frames
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


class StreetLayersTest(TestCase):
    def test_outer_mantle_pennon_stays_behind_the_key_arm(self):
        for name in cuts('guild_master'):
            points = vertices(model(name), 'guild_pennon', 'arm_right')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'arm_right', (0, -.25, 1), 'arm_right',
                                               'guild_pennon', points), .04)

    def test_tassel_stays_outside_the_sleeve_and_books_clear_the_shawl(self):
        for name in cuts('scholar'):
            points = vertices(model(name), 'arm_right', 'tassel', 'grip_right', 'cape')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'arm_right', (1, 0, 0), 'arm_right',
                                               'tassel', points), .01)
                        self.assertGreater(max(gap(at, 'body', axis, 'cape',
                                                   'grip_right', points)
                                               for axis in ((0, 0, -1), (.25, .25, -1))), .01)

    def test_ledger_turns_clear_of_the_cape_lapel(self):
        for name in cuts('guild_receptionist'):
            rig = model(name)
            # The inside board and its pages pass the right lapel as
            # the clerk cradles the open register against the chest.
            points = {'grip_right': section(rig['grip_right'], slice(0, 10)),
                      'cape': section(rig['cape'], slice(6, 7))}
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'grip_right', (.13, .026, -1), 'cape',
                                               'grip_right', points), .01)

    def test_callers_horn_clears_his_sleeve_on_the_return_swing(self):
        for name in cuts('arena_promoter'):
            rig = model(name)
            # The rolled throat sits above the handle. It can pass in
            # front of the cuff or tuck below it as the elbow turns.
            points = {'grip_left': section(rig['grip_left'], slice(2, 5)),
                      'arm_left': section(rig['arm_left'], slice(11, 12))}
            with self.subTest(name=name):
                for at in frames(Walk(name, 'walk')):
                    self.assertGreater(max(gap(at, 'arm_left', axis, 'arm_left',
                                               'grip_left', points)
                                           for axis in ((0, 0, -1), (-1.75, -1.5, -1))), .01)

    def test_cap_ribbons_trail_behind_the_bakers_shoulder(self):
        for name in cuts('baker'):
            rig = model(name)
            points = vertices(rig, 'arm_right')
            points['cap_knot'] = section(rig['cap_knot'], slice(1, None))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(max(gap(at, 'body', (edge, .75, 1), 'arm_right',
                                                   'cap_knot', points)
                                               for edge in (1.25, 1.5)), .01)

    def test_willow_rims_do_not_cut_into_the_inner_elbow(self):
        for job, basket in (('baker', 'loaves'), ('townsfolk', 'apples')):
            for name in cuts(job):
                rig = model(name)
                points = vertices(rig, 'arm_left')
                points[basket] = section(rig[basket], slice(36, 38))
                for action in ACTIONS:
                    with self.subTest(name=name, action=action):
                        for at in frames(Walk(name, action)):
                            self.assertGreater(gap(at, 'body', (.25, -.5, -1), 'arm_left',
                                                   basket, points), .005)
