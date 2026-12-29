"""Fit, clearance and real working grips on the four younger pupils."""
from math import dist, hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform
else:
    from test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform


ROLES = ('runner', 'sleeper', 'dancer', 'herbalist')
ZERO = (0, 0, 0)


def edge(bones, part):
    return tuple(corners(bones[part], bones[part]['pivot']))


class YoungCourtTest(TestCase):
    def test_fitted_sleeves_and_all_sixteen_houses(self):
        textures = ROOT / 'textures/entity/folk'
        for role, width in zip(ROLES, (4.01, 3.43, 3.52, 3.74)):
            with self.subTest(role=role):
                forms = [s[5:] for s in actions(role) if s.startswith('form_')]
                self.assertEqual(16, len(forms))
                skins = set()
                for school in forms:
                    suffix = '' if school == 'ember' else '_' + school
                    skins.add((textures / f'{role}{suffix}.png').read_bytes())
                self.assertEqual(16, len(skins))
                bones = model(role)
                for side in ('left', 'right'):
                    x, y, z = zip(*edge(bones, 'arm_'+side))
                    self.assertLess(max(x)-min(x), width)
                    self.assertLess(max(z)-min(z), width)
                    self.assertGreater(max(y)-min(y), 5.6)

    def test_hands_keep_their_working_grips(self):
        for role, tool, side in zip(ROLES, ('kit_waster', 'kit_quilt', 'kit_fan', 'kit_mortar'),
                                   ('left', None, 'left', 'right')):
            bones = model(role)
            self.assertEqual('grip_right', bones['kit_steel']['parent'])
            self.assertEqual('grip_'+side if side else 'root', bones[tool]['parent'])
            for name, clip in actions(role).items():
                pose = CourtPose(bones, clip)
                for n in range(13):
                    at = pose.at(n/12)
                    for wrist in ('left', 'right'):
                        self.assertLess(dist(at('hand_'+wrist), at('grip_'+wrist)), .001, (role, name, n))
                    if name.startswith('form_'):
                        self.assertLess(dist(at('kit_steel'), at('hand_right')), .001)
                    if side and name == 'at_ease':
                        self.assertLess(dist(at(tool), at('hand_'+side)), .001)

    def test_shoulder_carry_clears_the_neck_and_ponytail(self):
        bones = model('runner')
        pose = CourtPose(bones, actions('runner')['at_ease'])
        edges = {k: edge(bones, k) for k in (
            'head', 'fine_locks', 'knot_tail', 'knot_tip', 'horsetail', 'loose_tip', 'fall')}
        for n in range(65):
            at = pose.at(n/64)
            # Measure the actual moving sections relative to the
            # wooden blade. The guard and hilt are behind the ear.
            for part, outline in edges.items():
                local = transform(at, part, ZERO)
                a, b, c = local(at('kit_waster'))
                u, v, w = local(at('kit_waster', (0, 1, 0)))
                u, v, w = u-a, v-b, w-c
                for x, y, z in outline:
                    x, y, z = x-a, y-b, z-c
                    t = u*x + v*y + w*z
                    if 2 < t < 20.21:
                        self.assertGreater(x*x+y*y+z*z-t*t, 1.45**2, (part, n))

    def test_the_other_hand_steadies_the_fan_pin(self):
        bones = model('dancer')
        pose = CourtPose(bones, actions('dancer')['at_ease'])
        outline = edge(bones, 'hand_right')
        for n in range(33):
            at = pose.at(n/32)
            pin = at('kit_fan', (0, 0, -.399))
            close = min(dist(at('hand_right', v), pin) for v in outline)
            self.assertLess(close, .75)
            self.assertGreater(close, .49)

    def test_three_fingers_support_the_bowl_while_the_spoon_turns(self):
        bones = model('herbalist')
        pose = CourtPose(bones, actions('herbalist')['at_ease'])
        self.assertEqual('kit_mortar', bones['spoon']['parent'])
        self.assertEqual('kit_mortar', bones['steam']['parent'])
        base = min(y for x, y, z in edge(bones, 'kit_mortar'))
        hand = bones['cup_fingers']
        tips = [tuple(a-b for a, b in zip(cube['pivot'], hand['pivot']))
                for cube in hand['cubes'] if cube['size'][0] < .357]
        self.assertEqual(3, len(tips))
        stir = []
        for n in range(33):
            at = pose.at(n/32)
            obj = transform(at, 'kit_mortar', ZERO)
            for tip in tips:
                x, y, z = obj(at('cup_fingers', tip))
                self.assertTrue(base-.20 < y < base, (n, x, y, z))
                self.assertLess(hypot(x+2.841, z-.526), .93)
            stir.append(obj(at('spoon', (0, -2.3, 0))))
        self.assertGreater(dist(stir[0], stir[8]), .39)
        self.assertLess(dist(stir[0], stir[-1]), .01)

    def test_the_train_parts_over_the_foot_and_stays_hooked_to_the_waist(self):
        bones = model('dancer')
        edges = {k: edge(bones, k) for k in (
            'hem', 'lap_panel', 'lap_gusset', 'cape', 'silk_left', 'silk_right')}
        for name, clip in actions('dancer').items():
            if name == 'sleep':
                continue
            pose = CourtPose(bones, clip)
            for n in range(97):
                at = pose.at(n/96)
                for part, points in edges.items():
                    self.assertGreater(bottom(at, part, points), .03, (name, part, n))
                if name.startswith('form_'):
                    self.assertLess(dist(at('cape', (0, -5.88, -2.27)), at('hem')), .08, (name, n))
