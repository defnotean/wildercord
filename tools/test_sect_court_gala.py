"""Check the three senior presenters at the marks where their props
come closest to their hair, sleeves and hats."""
from itertools import permutations
from math import dist, hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import AXES, CourtPose, actions, bottom, corners, model, pose, transform
    from .test_sect_patinas import straw, subtract
else:
    from test_sect_court_silk import AXES, CourtPose, actions, bottom, corners, model, pose, transform
    from test_sect_patinas import straw, subtract

ZERO = (0, 0, 0)


def points(bones, part):
    return tuple(corners(bones[part], bones[part]['pivot']))


class CourtMarksTest(TestCase):
    def test_clear_the_hat_and_floor_between_sweeping_the_path_and_lifting_the_stave(self):
        bones = model('sweeper')
        modes = ('idle', 'walk', 'sweep', 'at_ease')
        book = actions('sweeper')
        poses = {name: CourtPose(bones, book[name]) for name in modes}
        cap = next(box for box in bones['head']['cubes'] if box['size'][0] > 15)
        axes = [pose(v, ZERO, ZERO, cap['rotation']) for v in AXES]
        tips = straw(bones)
        shaft = [p for p in points(bones, 'kit_broom') if p[1] > 8]
        self.assertGreater(max(y for x, y, z in shaft), 10.6)
        for source, target in permutations(modes, 2):
            with self.subTest(source=source, target=target):
                for j in range(65):
                    for k in range(1, 8):
                        at = poses[source].into(poses[target], j/64, k/8)
                        self.assertGreater(bottom(at, 'kit_broom', tips), 0, (j, k))
                        # Express the top of the moving stave in the tilted
                        # brim's own axes, including the bindings and cap.
                        skull = transform(at, 'head', bones['head']['pivot'])
                        for v in shaft:
                            d = subtract(skull(at('kit_broom', v)), cap['pivot'])
                            x, y, z = (sum(a*b for a, b in zip(d, axis)) for axis in axes)
                            self.assertTrue(hypot(x, z) > 8.48 or y+cap['pivot'][1] < 30.878, (j, k))

    def test_the_ember_turns_over_the_palm_without_rolling_onto_its_side(self):
        bones = model('elder')
        book = actions('elder')
        seal = points(bones, 'pearl')
        hand = points(bones, 'hand_left')
        robe = points(bones, 'hem')
        idle = CourtPose(bones, book['idle'])
        for j in range(49):
            at = idle.at(j/48)
            x, y, z = subtract(at('pearl', (0, 1, 0)), at('pearl'))
            self.assertGreater(y, .99)
            self.assertLess(hypot(x, z), .11)
            fingers = max(at('hand_left', v)[1] for v in hand)
            self.assertGreater(bottom(at, 'pearl', seal)-fingers, .55)
        for name in ('idle', 'sorry', 'scold'):
            clip = CourtPose(bones, book[name])
            for j in range(65):
                self.assertGreater(bottom(clip.at(j/64), 'hem', robe), 0, (name, j))

    def test_archivist_raises_the_nib_clear_of_the_face_and_clasps_the_case(self):
        bones = model('archivist')
        frame = CourtPose(bones, actions('archivist')['at_ease'])
        handle = points(bones, 'kit_pen')
        case = points(bones, 'kit_brush')
        upper = max(y for x, y, z in handle)
        tip = min(handle, key=lambda v: v[1])
        self.assertGreater(max(y for x, y, z in case), 7.3)
        for j in range(33):
            at = frame.at(j/32)
            self.assertLess(dist(at('hand_left'), at('kit_pen')), .002)
            self.assertLess(dist(at('hand_right'), at('kit_brush')), .002)
            x, y, z = subtract(at('kit_pen', (0, upper, 0)), at('kit_pen', tip))
            self.assertGreater(x, 6.7)
            self.assertGreater(y, 5.4)
            self.assertGreater(z, 3.2)
            self.assertGreater(dist(at('head'), at('kit_pen', (0, upper, 0))), 5)
