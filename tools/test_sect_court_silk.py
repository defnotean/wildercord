"""Exercise the generated court clothing at the player's release beats.

These checks use the exported hierarchy, tapered faces and the game
client's shortest-arc quaternion sampling, including in-between poses.
"""
from math import dist
from unittest import TestCase

if __package__:
    from .test_folk_walk import Walk, rotation, interpolate
    from .test_folk_street import model, actions
    from .test_oath_steps import ROOT, pose
else:
    from test_folk_walk import Walk, rotation, interpolate
    from test_folk_street import model, actions
    from test_oath_steps import ROOT, pose


AXES = ((1, 0, 0), (0, 1, 0), (0, 0, 1))
FLOOR = ('hem', 'silk_back', 'silk_front', 'cape', 'silk_knot', 'linen_cuff_l',
         'belt_ribbon', 'hanging_1', 'hanging_-1')
SEATED = ('sleep', 'vigil', 'doze', 'fold', 'sit')


class CourtPose(Walk):
    def __init__(self, bones, clip):
        self.bones = bones
        self.duration = clip['animation_length']
        self.channels = {
            k: (sorted((float(t), rotation(*v)) for t, v in b.get('rotation', {}).items()),
                sorted((float(t), tuple(v)) for t, v in b.get('position', {}).items()))
            for k, b in clip['bones'].items()
        }

    def sample(self, phase):
        return {
            key: (interpolate(ang, phase*self.duration) if ang else (0, 0, 0, 1),
                  interpolate(pos, phase*self.duration) if pos else (0, 0, 0))
            for key, (ang, pos) in self.channels.items()
        }

    def into(self, target, phase, weight):
        # Sample the two clips separately before blending *local*
        # rotations. Mixing the two completed poses would hide arcs.
        pose = Walk.__new__(Walk)
        pose.bones, pose.duration, pose.channels = self.bones, 1, {}
        base = self.sample((phase*2.31) % 1)
        action = target.sample(phase)
        zero = (0, 0, 0, 1), (0, 0, 0)
        for key in base.keys() | action.keys():
            q, x = base.get(key, zero)
            r, y = action.get(key, zero)
            angle = interpolate([(0, q), (1, r)], weight)
            offset = tuple(a+(b-a)*weight for a, b in zip(x, y))
            pose.channels[key] = ([(0, angle)], [(0, offset)])
        return pose.at(0)


def vertices(cube):
    x, y, z = cube['origin']
    w, h, d = cube['size']
    if 'wildercord_sections' not in cube:
        for i in range(8):
            yield x + w*(i & 1), y + h*((i >> 1) & 1), z + d*((i >> 2) & 1)
        return
    for j, ring in enumerate(cube['wildercord_sections']):
        u, v, a, b, r, along, across = ring
        a, b = a/2, b/2
        for i, k in ((a-r, -b), (r-a, -b), (-a, r-b), (-a, b-r),
                     (r-a, b), (a-r, b), (a, b-r), (a, r-b)):
            yield x+w/2+u+i, y+j*h+i*along+k*across, z+d/2+v+k


def corners(bone, pivot):
    for cube in bone['cubes']:
        for v in vertices(cube):
            if 'rotation' in cube:
                v = pose(v, cube['pivot'], (0, 0, 0), cube['rotation'])
            yield tuple(a-b for a, b in zip(v, pivot))


def bottom(at, part, points):
    base = at(part)[1]
    a, b, c = (at(part, v)[1]-base for v in AXES)
    return base + min(a*x+b*y+c*z for x, y, z in points)


def transform(at, name, pivot):
    """Return the axes of a pleat, for measuring a knee inside its lining."""
    center = at(name)
    basis = [tuple(a-b for a, b in zip(at(name, v), center)) for v in AXES]

    def local(point):
        d = tuple(x-y for x, y in zip(point, center))
        return tuple(x + sum(a*b for a, b in zip(d, n)) for x, n in zip(pivot, basis))
    return local


class CourtSilkTest(TestCase):
    def test_keeps_both_grips_and_all_sixteen_houses(self):
        for role in ('inner', 'intermediate'):
            bones = model(role)
            right = bones['grip_right']['pivot']
            self.assertEqual(right, [4.03, 13.56, -.24])
            for kit in ('kit_court', 'kit_steel'):
                self.assertEqual(bones[kit]['parent'], 'grip_right')
                self.assertEqual(bones[kit]['pivot'], right)
            self.assertEqual(bones['fall']['parent'], 'head')
            self.assertEqual(bones['silk_stream']['parent'], 'fall')
            forms = [s[5:] for s in actions(role) if s.startswith('form_')]
            self.assertEqual(16, len(forms))
            textures = ROOT / 'textures/entity/folk'
            skins = set()
            for house in forms:
                suffix = '' if house == 'ember' else '_' + house
                skins.add((textures / f'{role}{suffix}.png').read_bytes())
            self.assertEqual(len(skins), len(forms))

    def test_rear_and_front_remain_inside_paired_cloth_envelope(self):
        # Paired combat folds both leaves from their common parent. A
        # change to the floor envelope must be visible to FencingCloth.
        parts = model('inner')
        for leaf in ('silk_back', 'silk_front'):
            self.assertEqual(parts[leaf]['parent'], 'hem')
        for part, base, span, drop, front, back in (
                ('hem', 'hem', 13.73, 17.16, 5.86, 7.28),
                ('silk_front', 'hem', 13.73, 17.16, 5.86, 7.28),
                ('silk_back', 'hem', 13.73, 17.16, 5.86, 7.28),
                ('cape', 'cape', 9.84, 22.01, 1.09, 4.43),
                ('linen_cuff_l', 'linen_cuff_l', 4.03, 11.51, 1.58, 4.77)):
            with self.subTest(part=part):
                for x, y, z in corners(parts[part], parts[base]['pivot']):
                    self.assertLessEqual(abs(x), span)
                    self.assertGreaterEqual(y, -drop)
                    self.assertGreaterEqual(z, -front)
                    self.assertLessEqual(z, back)

    def test_loose_hair_stays_below_the_comb_and_outside_the_face(self):
        for role in ('inner', 'intermediate'):
            parts = model(role)
            for name, clip in actions(role).items():
                if name in SEATED:
                    continue
                with self.subTest(role=role, action=name):
                    pose = CourtPose(parts, clip)
                    for frame in range(73):
                        at = pose.at(frame/72)
                        head = at('head')
                        if role == 'inner':
                            tip = at('silk_tip', (-.29, -8.85, 1.21))
                            self.assertGreater(tip[0]-head[0], 4.8)
                            self.assertLess(tip[1]-head[1], -3.6)
                            self.assertGreater(tip[2]-head[2], 1.25)
                            self.assertGreater(dist(head, at('silk_tip')), 7.5)
                            self.assertGreater(at('silk_stream')[0]-head[0], 2.6)
                        else:
                            pin = at('silk_stream', (8.238, -3.126, 1.078))
                            self.assertGreater(pin[0]-head[0], 6.1)
                            self.assertGreater(dist(head, pin), 8.2)

    def test_both_hems_clear_floor_and_knot_stays_on_its_chain(self):
        parts = model('inner')
        points = {part: list(corners(parts[part], parts[part]['pivot'])) for part in FLOOR}
        for name, clip in actions('inner').items():
            if name in SEATED:
                continue
            with self.subTest(action=name):
                pose = CourtPose(parts, clip)
                for frame in range(73):
                    at = pose.at(frame/72)
                    for part in FLOOR:
                        self.assertGreater(bottom(at, part, points[part]), .01, (name, frame, part))
                    upper = at('pendant', (-.397, -5.424, -.988))
                    self.assertLess(dist(at('silk_knot'), upper), .1)

    def test_inside_both_layers_on_advance_and_recovery(self):
        parts = model('inner')
        for name, clip in actions('inner').items():
            if name in SEATED:
                continue
            with self.subTest(action=name):
                pose = CourtPose(parts, clip)
                for frame in range(89):
                    at = pose.at(frame/88)
                    front = transform(at, 'silk_front', parts['silk_front']['pivot'])
                    back = transform(at, 'silk_back', parts['silk_back']['pivot'])
                    for side in ('left', 'right'):
                        for joint, radius in (('shin_', 2.23), ('foot_', 1.54)):
                            # The central lining opens in front of either
                            # raised knee. The very toe may show beneath it.
                            point = at(joint+side)
                            _, y, z = front(point)
                            self.assertGreater(z + 2.394 + (17.269-y)*.137, radius)
                            _, y, z = back(point)
                            self.assertGreater(2.289 + (17.756-y)*.283 - z, radius)

    def test_form_blends_keep_the_train_above_the_floor(self):
        parts = model('inner')
        poses = {name: CourtPose(parts, c) for name, c in actions('inner').items()}
        points = {p: list(corners(parts[p], parts[p]['pivot'])) for p in FLOOR}
        for name, target in poses.items():
            if not name.startswith('form_'):
                continue
            with self.subTest(action=name):
                for base in ('idle', 'walk', 'at_ease'):
                    for phase, weight in ((.38, .79), (.625, .55), (.71, .93), (.75, .79), (.96, .25)):
                        at = poses[base].into(target, phase, weight)
                        for part in FLOOR:
                            self.assertGreater(bottom(at, part, points[part]), 0, (base, phase, part))
                        head = at('head')
                        end = at('silk_tip', (-.29, -8.85, 1.21))
                        self.assertGreater(end[0]-head[0], 4)
                        self.assertLess(end[1]-head[1], -3.5)
