"""Projected landmarks from the two Ember court studies.

Compare in a common figure-height frame. No character images or image
processing are needed to exercise all of the keys between breaths.
"""
from math import dist, hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model, pose, transform
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model, pose, transform


ZERO = (0, 0, 0)
SOLES = ('foot_left', 'foot_right')


def outline(parts, key):
    return tuple(corners(parts[key], parts[key]['pivot']))


def register(at, shapes, field):
    """Camera angles used to frame the two studies. The centre is
    taken between the feet, not at the centre of the screen."""
    turn = (-2, -9, 0) if field else (2, -10, 0)

    def view(point):
        return pose(point, ZERO, ZERO, turn)
    feet = [[view(at(k, z)) for z in shapes[k]] for k in SOLES]
    middle = sum(sum(x for x, y, z in a) / len(a) for a in feet)/2
    base = min(y for foot in feet for x, y, z in foot)
    top = max(view(at(k, v))[1] for k in ('head', 'fine_locks', 'fall') for v in shapes[k])
    x0, y0, height = (180, 7, 448) if field else (211, 0, 451)
    scale = height/(top-base)

    def project(point):
        x, y, z = view(point)
        return x0 + (middle-x)*scale, y0 + (top-y)*scale
    return project


class CourtDuelTest(TestCase):
    def test_a_raised_blade_a_low_blade_and_two_different_free_hands(self):
        for role, tip, sword, bare in (('intermediate', (242, 318), (46, 183), (302, 253)),
                                      ('inner', (385, 422), (124, 246), (315, 128))):
            field = role == 'intermediate'
            parts = model(role)
            keys = SOLES + ('head', 'fine_locks', 'fall', 'digit_1', 'digit_2', 'digit_3', 'kit_court')
            shapes = {k: outline(parts, k) for k in keys}
            blade = max(y for x, y, z in shapes['kit_court'])
            frames = CourtPose(parts, actions(role)['at_ease'])
            for j in range(13):
                with self.subTest(role=role, beat=j):
                    at = frames.at(j/12)
                    project = register(at, shapes, field)
                    end = project(at('kit_court', (0, blade, 0)))
                    self.assertLess(dist(tip, end), 10)
                    self.assertLess(dist(sword, project(at('hand_right'))), 9)
                    self.assertLess(dist(bare, project(at('hand_left'))), 9)
                    if field:
                        edge = max(project(at('digit_1', v)) for v in shapes['digit_1'])
                        self.assertLess(dist((338, 246), edge), 8)
                    else:
                        for k in ('digit_2', 'digit_3'):
                            edge = min((project(at(k, v)) for v in shapes[k]), key=lambda p: p[1])
                            self.assertLess(dist((299, 103), edge), 8)

    def test_both_heels_are_flat_under_a_bent_knee_and_a_straight_leg(self):
        role = 'intermediate'
        parts = model(role)
        clip = actions(role)['at_ease']
        frames = CourtPose(parts, clip)
        shapes = {k: outline(parts, k) for k in SOLES + ('hem', 'white_knot')}
        bends = [abs(next(iter(clip['bones']['shin_'+s]['rotation'].values()))[2])
                 for s in ('left', 'right')]
        self.assertGreater(min(bends), 10)
        self.assertGreater(bends[0]-bends[1], 9)
        for j in range(17):
            at = frames.at(j/16)
            self.assertGreater(dist(*(at(k) for k in SOLES)), 21)
            for key in SOLES:
                floor = [at(key, v)[1] for v in shapes[key] if v[1] < -1.45]
                self.assertLess(max(abs(y) for y in floor), .003)
            for key in ('hem', 'white_knot'):
                self.assertGreater(bottom(at, key, shapes[key]), .28)

    def test_keep_the_temple_lock_and_tassel_above_the_crossing_edge(self):
        for role, nearby in (('intermediate', ('temple_1', 'white_knot')),
                             ('inner', ('silk_knot', 'pendant'))):
            parts = model(role)
            frames = CourtPose(parts, actions(role)['at_ease'])
            sword = outline(parts, 'kit_court')
            edge = [(x, y, z) for x, y, z in sword if y > 4.5]
            w = max(abs(x) for x, y, z in edge)
            d = max(abs(z) for x, y, z in edge)
            length = max(y for x, y, z in edge)
            shapes = {k: outline(parts, k) for k in nearby}
            for j in range(25):
                at = frames.at(j/24)
                axis = transform(at, 'kit_court', ZERO)
                for key in nearby:
                    points = (axis(at(key, v)) for v in shapes[key])
                    gap = min((hypot(max(0, abs(x)-w), max(0, abs(z)-d))
                               for x, y, z in points if 4.5 < y < length), default=length)
                    self.assertGreater(gap, .38, (role, key, j))
