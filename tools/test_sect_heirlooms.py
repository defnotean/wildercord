"""Sample the elder's train, the archivist's long sleeves and both
headdresses from the exact tapered, articulated models loaded by the game."""
from math import dist
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, ROOT, actions, bottom, model
    from .test_sect_footing import outline
else:
    from test_sect_court_silk import CourtPose, ROOT, actions, bottom, model
    from test_sect_footing import outline


HINGES = {
    'elder': ('fall', 'salt_0', 'salt_1', 'silver_tip', 'temple_-1', 'temple_1'),
    'archivist': ('fall', 'cloud_l', 'cloud_r', 'linen_cuff_r', 'linen_cuff_l',
                  'hand_left', 'hand_right'),
}


def encloses(cube, point):
    """Require material at the hinge, excluding loose detail and air in
    the bevel corners. The two ring planes can have different slopes."""
    if 'rotation' in cube or 'wildercord_sections' not in cube:
        return False
    x, y, z = cube['origin']
    w, h, d = cube['size']
    dx, dz = point[0] - x - w/2, point[2] - z - d/2
    lo, hi = cube['wildercord_sections']
    start = y + (dx-lo[0])*lo[5] + (dz-lo[1])*lo[6]
    end = y + h + (dx-hi[0])*hi[5] + (dz-hi[1])*hi[6]
    if not start < point[1] < end:
        return False
    u = (point[1] - start) / (end - start)
    ox, oz, width, depth, corner, _, _ = (a + (b-a)*u for a, b in zip(lo, hi))
    side = width/2 - abs(dx - ox)
    face = depth/2 - abs(dz - oz)
    return min(side, face, side + face - corner) > .001


class HeirloomTest(TestCase):
    def test_threads_overlap_at_every_moving_join(self):
        for role, hinges in HINGES.items():
            bones, book = model(role), actions(role)
            for k in hinges:
                pivot = bones[k]['pivot']
                with self.subTest(role=role, hinge=k):
                    for joint in (k, bones[k]['parent']):
                        self.assertTrue(any(encloses(cube, pivot) for cube in bones[joint]['cubes']),
                                        (k, joint, pivot))
                    for name, clip in book.items():
                        self.assertNotIn('position', clip['bones'].get(k, {}), (k, name))

    def test_train_and_turning_corners_clear_the_floor(self):
        for role in HINGES:
            bones, book = model(role), actions(role)
            parts = dict(outline(bones))
            self.assertTrue({'walk', 'amble', 'idle', 'work', 'sit', 'fold', 'sleep'} <= book.keys())
            for name, clip in book.items():
                # In bed the body rests above the floor. Check the full
                # hanging mass against the existing depth of the quilt.
                low = -8.0 if name == 'sleep' else -.05
                pose = CourtPose(bones, clip)
                for mark in range(33):
                    at = pose.at(mark / 32)
                    for k, points in parts.items():
                        self.assertGreaterEqual(bottom(at, k, points), low, (role, name, mark, k))

    def test_long_hair_and_open_cuffs_follow_their_own_anchors(self):
        for role, parts in (('elder', ('salt_0', 'salt_1', 'silver_tip')),
                            ('archivist', ('cloud_l', 'cloud_r'))):
            bones, book = model(role), actions(role)
            for name in ('idle', 'work', 'walk'):
                clip = book[name]
                paths = [clip['bones'][k]['rotation'] for k in parts]
                for part, path in zip(parts, paths):
                    self.assertGreater(len(path), 4, (role, part, name))
                    first = next(iter(path.values()))
                    self.assertGreater(max(dist(first, v) for v in path.values()), 2)
                    if clip.get('loop'):
                        self.assertLess(dist(first, list(path.values())[-1]), .09, (role, part, name))
                self.assertNotEqual(paths[0], paths[1])
                pose = CourtPose(bones, clip)
                for mark in range(17):
                    at = pose.at(mark / 16)
                    for side in ('left', 'right'):
                        self.assertLess(dist(at('grip_'+side), at('hand_'+side)), .001)

    def test_ink_and_living_ember_stay_with_the_correct_hand(self):
        for role, kit, grip in (('elder', 'kit_ember', 'grip_left'),
                                ('archivist', 'kit_pen', 'grip_left'),
                                ('archivist', 'kit_brush', 'grip_right')):
            bones, book = model(role), actions(role)
            self.assertEqual(bones[kit]['parent'], grip)
            self.assertEqual(bones[kit]['pivot'], bones[grip]['pivot'])
            if role == 'elder':
                pose = CourtPose(bones, book['idle'])
                heights = []
                for mark in range(33):
                    at = pose.at(mark/32)
                    heights.append(at('pearl')[1] - at(grip)[1])
                self.assertGreater(min(heights), 3.5)
                self.assertLess(max(heights), 5.8)
                self.assertGreater(max(heights)-min(heights), 1.3)
            else:
                for name in ('at_ease', 'write', 'work'):
                    pose = CourtPose(bones, book[name])
                    for mark in range(25):
                        at = pose.at(mark / 24)
                        self.assertLess(dist(at(grip), at(kit)), .001, (kit, name, mark))

    def test_sixteen_distinct_house_palettes(self):
        houses = [k[5:] for k in actions('inner') if k.startswith('form_')]
        self.assertEqual(len(houses), 16)
        for role in HINGES:
            textures = ROOT / 'textures/entity/folk'
            files = [textures / (role + ('' if h == 'ember' else '_' + h) + '.png') for h in houses]
            self.assertEqual(len(set(path.read_bytes() for path in files)), 16, role)
