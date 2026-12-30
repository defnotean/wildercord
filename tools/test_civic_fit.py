"""Check the cut of the clothes against moving hands and carried objects."""

from math import cos, dist, radians
from unittest import TestCase

if __package__:
    from .test_civic_portraits import (ACTIONS, dot, frames, lowest, relative,
                                       rounded_edges)
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_portraits import (ACTIONS, dot, frames, lowest, relative,
                                      rounded_edges)
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


def farthest(at, joint, corners, normal):
    # Transform the separating direction once into the joint's frame.
    origin = at(joint)
    basis = ((1, 0, 0), (0, 1, 0), (0, 0, 1))
    a, b, c = (dot(relative(at(joint, unit), origin), normal) for unit in basis)
    return dot(origin, normal) + max(a*x + b*y + c*z for x, y, z in corners)


def gap(at, frame, direction, back, front, corners):
    normal = relative(at(frame, direction), at(frame))
    near = -farthest(at, front, corners[front], tuple(-v for v in normal))
    return near - farthest(at, back, corners[back], normal)


class StreetFitTest(TestCase):
    def test_scholar_lining_hangs_from_each_forearm_and_clears_the_point(self):
        for name in cuts('scholar'):
            bones = model(name)
            for side in ('left', 'right'):
                cloth, grip = 'drape_' + side, 'grip_' + side
                self.assertEqual('fore_' + side, bones[cloth]['parent'])
                edges = tuple(rounded_edges(bones[cloth]))
                front = min(p[2] for p in edges)
                for action in ACTIONS:
                    with self.subTest(name=name, side=side, action=action):
                        for at in frames(Walk(name, action)):
                            root = at(cloth)
                            # The sleeve turns with the arm, then drops under
                            # gravity. Its attachment stays close to the hand.
                            self.assertLess(dist(root, at(grip)), 2.9)
                            self.assertGreater(relative(at(cloth, (0, 1, 0)), root)[1], cos(radians(11)))
                            self.assertGreater(min(at(cloth, p)[1] for p in edges), 9.5)
                            if side == 'left':
                                # Project the nib and the whole straight shaft
                                # on the lining's local normal. Half diagonal
                                # of the shaft is .198 before corner rounding.
                                n = relative(at(cloth, (0, 0, 1)), root)
                                for tip in ((.273, -3.446, -.913), (.161, -2.977, -.913),
                                            (-.115, 2.064, -.913)):
                                    self.assertLess(dot(relative(at(grip, tip), root), n) + .23, front)

    def test_keeper_key_has_open_teeth_and_a_planted_ferrule(self):
        for name in cuts('guild_master'):
            joint = model(name)['grip_right']
            # Cast a narrow ray through the lower notch from the side
            # of the shaft. Check the upper and lower teeth around it.
            teeth = []
            for part in joint['cubes']:
                piece = dict(joint, cubes=[part])
                xx, yy, _ = zip(*rounded_edges(piece))
                if max(xx) > 2.5 and max(yy) < -11:
                    teeth.append((min(yy), max(yy)))
            self.assertTrue(any(lo < -15 < hi for lo, hi in teeth))
            self.assertTrue(any(lo < -12 < hi for lo, hi in teeth))
            self.assertTrue(all(hi < -14.1 or lo > -13.5 for lo, hi in teeth))
            corners = tuple(rounded_edges(joint))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    heights = [lowest(at, 'grip_right', corners)
                               for at in frames(Walk(name, action))]
                    self.assertGreater(min(heights), 0)
                    self.assertLess(max(heights), 1.5 if action == 'walk' else .1)

    def test_turning_cane_does_not_cut_through_the_hanging_ermine(self):
        for name in cuts('noble'):
            joints = model(name)
            self.assertEqual(joints['drape_left']['parent'], 'fore_left')
            corners = {j: tuple(rounded_edges(joints[j])) for j in ('grip_left', 'drape_left')}
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        # The border trails behind the beak of the eagle.
                        self.assertGreater(gap(at, 'drape_left', (.375, .25, 1),
                                               'grip_left', 'drape_left', corners), .25)
                        vertical = at('drape_left')[1] - at('drape_left', (0, -1, 0))[1]
                        self.assertGreater(vertical, cos(radians(11)))

    def test_pail_clears_both_knee_and_coat_on_the_downstroke(self):
        for name in cuts('sweeper'):
            joints = model(name)
            corners = {j: tuple(rounded_edges(joints[j])) for j in ('leg_right', 'hem', 'pail')}
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    knee = (1, .125, -.125 if action == 'walk' else -.25)
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'body', (1, 0, -.25),
                                               'hem', 'pail', corners), .12)
                        self.assertGreater(gap(at, 'body', knee,
                                               'leg_right', 'pail', corners), .025)

    def test_banker_plume_curves_beyond_the_eye_and_stays_out_of_view(self):
        for name in cuts('banker'):
            joints = model(name)
            corners = {j: tuple(rounded_edges(joints[j])) for j in ('goose', 'still_eyes')}
            self.assertLess(min(y for x, y, z in corners['goose']), -5)
            self.assertGreater(max(x for x, y, z in corners['goose']), 8)
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'head', (1, 1.125, -.125),
                                               'still_eyes', 'goose', corners), 2)
