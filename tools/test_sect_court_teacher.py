"""Registration of the instructor's face, folded arms and sheathed blade."""
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model


def outline(bones, key):
    part = bones[key]
    return tuple(corners(part, part['pivot']))


def middle(piece):
    return tuple(a+b/2 for a, b in zip(piece['origin'], piece['size']))


class InstructorTest(TestCase):
    def test_reduced_crown_stays_above_the_sheathed_pommel(self):
        bones = model('instructor')
        clips = actions('instructor')
        frame = CourtPose(bones, clips['idle'])
        edges = {k: outline(bones, k) for k in
                 ('head', 'fine_locks', 'hand_left', 'hand_right', 'hem', 'pack', 'pennon')}
        for n in range(33):
            at = frame.at(n/32)
            high = max(at('head', v)[1] for v in edges['head'])
            pommel = max(at('pack', v)[1] for v in edges['pack'])
            self.assertGreater(high-pommel, 1.4)
            self.assertLess(high-pommel, 4)
            self.assertLess((high-at('head')[1])/high, .268)
            self.assertGreater(bottom(at, 'hem', edges['hem']), 3.5)
            self.assertGreater(bottom(at, 'pennon', edges['pennon']), 19)
            # The right wrist passes visibly in front of the left.
            # No interleaving fingers when the chest rises.
            right = [at('hand_right', v) for v in edges['hand_right']]
            left = [at('hand_left', v) for v in edges['hand_left']]
            self.assertLess(max(z for x, y, z in right), min(z for x, y, z in left)+.02)
            self.assertLess(min(x for x, y, z in right), max(x for x, y, z in left)-2)

    def test_blinks_cover_the_eye_plane_and_preserve_the_talking_pivot(self):
        bones = model('instructor')
        clips = actions('instructor')
        white = max(bones['still_eyes']['cubes'], key=lambda q: q['size'][0])
        lid = max(bones['blink']['cubes'], key=lambda q: q['size'][0])
        eye, closed = middle(white), middle(lid)
        mouth = middle(bones['mouth']['cubes'][0])
        gap = eye[1]-mouth[1]
        self.assertAlmostEqual(gap, 1.0265, delta=.008)
        self.assertAlmostEqual(mouth[1]-bones['head']['pivot'][1], 1.3468, delta=.008)
        for name in ('idle', 'talk', 'sleep', 'doze', 'fold', 'sit'):
            offsets = clips[name]['bones']['blink']['position']
            x, y, z = min(offsets.values(), key=lambda v: v[1])
            self.assertAlmostEqual(closed[1]+y, eye[1], delta=.035, msg=name)
            self.assertLess(closed[2]+z, eye[2]-.16, name)
            self.assertGreater(closed[2]+z, eye[2]-.39, name)
        offsets = clips['talk']['bones']['mouth']['position']
        lowest = min(v[1] for v in offsets.values())
        self.assertLess(lowest, -.32*gap)
        self.assertGreater(lowest, -.36*gap)
        self.assertEqual([0, 0, 0], list(offsets.values())[-1])
