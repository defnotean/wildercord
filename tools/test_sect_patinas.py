"""Check articulations on the teacher, the hat and the working broom."""
from math import dist, hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import (CourtPose, AXES, actions, bottom, corners, model, pose, transform)
    from .test_sect_footing import outline
else:
    from test_sect_court_silk import (CourtPose, AXES, actions, bottom, corners, model, pose, transform)
    from test_sect_footing import outline


ZERO = (0, 0, 0)


def subtract(p, q):
    return tuple(x-y for x, y in zip(p, q))


def end(cube, sign):
    # The carved strips overlap by .04 at each end.
    pin = cube['pivot']
    delta = (0, sign*(cube['size'][1]*.5-.04), 0)
    return pose(delta, ZERO, pin, cube['rotation'])


def straw(bones):
    broom = bones['kit_broom']
    return [v for v in corners(broom, broom['pivot']) if v[1] < -16]


class WorkClothesTest(TestCase):
    def test_the_sheath_runs_outside_the_bound_back(self):
        bones = model('instructor')
        harness = bones['pack']['cubes']
        wood = max(harness, key=lambda cube: cube['size'][1])
        foot, throat = end(wood, -1), end(wood, 1)
        mantle = [cube for cube in harness if 12 < cube['size'][1] < 14 and 'rotation' not in cube]
        self.assertEqual(len(mantle), 4)
        self.assertGreater(throat[1], 24)
        for x, y, z in corners({'cubes': mantle}, ZERO):
            u = (y-foot[1])/(throat[1]-foot[1])
            spine = foot[2] + u*(throat[2]-foot[2])
            self.assertGreater(spine - wood['size'][2]/2, z, (x, y, z))
        for side in ('left', 'right'):
            thigh = bones['leg_'+side]
            self.assertTrue(any('wildercord_sections' in box and box['size'][0] > 4
                                and 5 < box['origin'][1] < 7 for box in thigh['cubes']))

    def test_finger_tracks_an_actual_rib_during_the_entire_hat_tip(self):
        bones, book = model('sweeper'), actions('sweeper')
        right = bones['hand_right']
        locks = bones['fine_locks']
        tips = [subtract(end(box, 1), right['pivot']) for box in right['cubes'] if 'rotation' in box]
        ribs = [subtract(end(box, -1), locks['pivot']) for box in locks['cubes']
                if 'rotation' in box and box['size'][1] > 7]
        self.assertEqual(len(ribs), 24)
        a = CourtPose(bones, book['at_ease'])
        at = a.at(0)
        _, finger, rib = min((dist(at('hand_right', x), at('fine_locks', y)), x, y)
                             for x in tips for y in ribs)
        for j in range(97):
            at = a.at(j/96)
            self.assertLess(dist(at('hand_right', finger), at('fine_locks', rib)), .002, j)

    def test_crown_inside_the_weave_and_handle_outside_the_brim(self):
        bones, book = model('sweeper'), actions('sweeper')
        brim = next(b for b in bones['head']['cubes'] if b['size'][0] > 15)
        axes = [pose(v, ZERO, ZERO, brim['rotation']) for v in AXES]

        def local(v):
            d = subtract(v, brim['pivot'])
            x, y, z = [sum(u*w for u, w in zip(d, axis)) for axis in axes]
            return hypot(x, z), y + brim['pivot'][1]

        tufts = [b for b in bones['fine_locks']['cubes'] if 'rotation' not in b]
        self.assertGreater(len(tufts), 30)
        for v in corners({'cubes': tufts}, ZERO):
            radius, height = local(v)
            self.assertLess(height, 31.409 + (8.2195-radius)*.4146, v)

        broom = bones['kit_broom']
        handle = [v for v in corners(broom, broom['pivot']) if v[1] > 8]
        self.assertGreater(len(handle), 6)
        for name in ('idle', 'walk', 'at_ease', 'work', 'sweep'):
            a = CourtPose(bones, book[name])
            for mark in range(65):
                at = a.at(mark/64)
                skull = transform(at, 'head', bones['head']['pivot'])
                for tip in handle:
                    radius, height = local(skull(at('kit_broom', tip)))
                    self.assertTrue(radius > 8.48 or height < 30.878, (name, mark, radius, height))

    def test_no_hidden_floor_crossing_in_teaching_and_work(self):
        for name in ('sweeper', 'instructor'):
            bones = model(name)
            outlines = dict(outline(bones))
            for label, clip in actions(name).items():
                a = CourtPose(bones, clip)
                for j in range(33):
                    at = a.at(j/32)
                    for joint, points in outlines.items():
                        self.assertGreaterEqual(bottom(at, joint, points), -8 if label == 'sleep' else -.05,
                                                (name, label, j, joint))

    def test_a_planted_pull_raised_return_and_lifted_carry(self):
        for role in ('sweeper', 'gardener'):
            bones, book = model(role), actions(role)
            self.assertEqual(bones['kit_broom']['parent'], 'grip_left')
            points = straw(bones)
            self.assertGreater(len(points), 50)
            visible = ('work', 'sweep', 'idle', 'walk') + (('at_ease',) if role == 'sweeper' else ())
            for name in visible:
                a = CourtPose(bones, book[name])
                heights = []
                for j in range(97):
                    at = a.at(j/96)
                    self.assertLess(dist(at('hand_left'), at('kit_broom')), .002)
                    heights.append(bottom(at, 'kit_broom', points))
                self.assertGreater(min(heights), 0, (role, name))
                if name in ('work', 'sweep'):
                    for j in (0, 48):
                        self.assertLess(max(heights[j:j+25]), .16)
                        self.assertGreater(heights[j+36], 1.2)
                elif name == 'walk':
                    self.assertGreater(min(heights), .82)
                    self.assertLess(max(heights), 2.6)
                else:
                    self.assertLess(max(heights), .19)

    def test_transitions_keep_the_working_end_above_the_stone(self):
        for role in ('sweeper', 'gardener'):
            bones, book = model(role), actions(role)
            modes = ('idle', 'walk', 'sweep') + (('at_ease',) if role == 'sweeper' else ())
            poses = [CourtPose(bones, book[name]) for name in modes]
            points = straw(bones)
            for idx, a in enumerate(poses):
                for k, target in enumerate(poses):
                    if idx == k:
                        continue
                    for j in range(17):
                        for step in (1, 2, 3):
                            at = a.into(target, j/16, step/4)
                            self.assertGreater(bottom(at, 'kit_broom', points), 0,
                                               (role, modes[idx], modes[k], j, step))
