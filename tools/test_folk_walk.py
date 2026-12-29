"""Sample exported walk poses the same way as BedrockGeoRig does.

Rotation tracks use Z-Y-X quaternions interpolated on the short arc.
Position tracks stay linear. All distances below are in model units.
"""
from bisect import bisect_right
from math import acos, cos, dist, radians, sin
from unittest import TestCase

if __package__:
    from .test_folk_street import model, actions, cuts
else:
    from test_folk_street import model, actions, cuts


TRADES = ('guild_receptionist', 'guild_master', 'blacksmith', 'alchemist',
          'baker', 'clothier', 'fishmonger', 'scholar', 'banker', 'arena_promoter',
          'artisan', 'cleric', 'watchman', 'sweeper', 'townsfolk', 'noble')


def rotation(x, y, z):
    rx, ry, rz = (radians(v) * .5 for v in (x, y, z))
    a, b, c = cos(rx), cos(ry), cos(rz)
    d, e, f = sin(rx), sin(ry), sin(rz)
    return (c*b*d - f*e*a, c*e*a + f*b*d, f*b*a - c*e*d, c*b*a + f*e*d)


def interpolate(keys, t):
    pos = bisect_right(keys, (t, (float('inf'),)))
    if pos == 0:
        return keys[0][1]
    if pos == len(keys):
        return keys[-1][1]
    start, a = keys[pos-1]
    end, b = keys[pos]
    v = (t-start) / (end-start)
    left, right = 1-v, v
    if len(a) == 4:
        dot = sum(x*y for x, y in zip(a, b))
        if abs(dot) < .999999:
            angle = acos(abs(dot))
            left, right = sin(left*angle)/sin(angle), sin(right*angle)/sin(angle)
        if dot < 0:
            right = -right
    return tuple(x*left + y*right for x, y in zip(a, b))


class Walk:
    def __init__(self, name, action='walk'):
        self.bones = model(name)
        clip = actions(name)[action]
        self.duration = clip['animation_length']
        self.channels = {
            key: (sorted((float(k), rotation(*v)) for k, v in track.get('rotation', {}).items()),
                  sorted((float(k), tuple(v)) for k, v in track.get('position', {}).items()))
            for key, track in clip['bones'].items()
        }

    def at(self, phase):
        t = phase * self.duration
        poses = {}

        def point(key, offset=(0, 0, 0)):
            px, py, pz = self.bones[key]['pivot']
            x, y, z = px + offset[0], py + offset[1], pz + offset[2]
            while key:
                bone = self.bones[key]
                if key in self.channels:
                    if key not in poses:
                        angles, move = self.channels[key]
                        poses[key] = (interpolate(angles, t) if angles else (0, 0, 0, 1),
                                      interpolate(move, t) if move else (0, 0, 0))
                    (a, b, c, d), (dx, dy, dz) = poses[key]
                    px, py, pz = bone['pivot']
                    i, j, k = x - px, y - py, z - pz
                    u, v, w = 2*(b*k-c*j), 2*(c*i-a*k), 2*(a*j-b*i)
                    x += d*u + b*w - c*v + dx
                    y += d*v + c*u - a*w + dy
                    z += d*w + a*v - b*u + dz
                key = bone.get('parent')
            return x, y, z
        return point


def sole(boot):
    base = boot['cubes'][0]
    height = base['origin'][1] - boot['pivot'][1]
    start = base['origin'][2]
    end = start + base['size'][2]
    return [(x, height, z) for z in (start, end) for x in (-.857, .857)]


def ground(walk):
    feet = {key: sole(walk.bones[key]) for key in ('foot_right', 'foot_left')}
    for i in range(91):
        point = walk.at(i/90)
        yield [min(point(key, v)[1] for v in spots) for key, spots in feet.items()]


class StreetWalkTest(TestCase):
    def test_shoes_take_weight_and_pass_clear_of_the_street(self):
        for role in TRADES:
            strides = set()
            for name in cuts(role):
                with self.subTest(name=name):
                    walk = Walk(name)
                    strides.add(walk.duration)
                    for key in ('leg_left', 'leg_right', 'shin_left', 'shin_right', 'foot_left', 'foot_right'):
                        self.assertGreater(len(walk.channels[key][0]), 16)
                        axis = (.4, -1, .6)
                        self.assertLess(dist(walk.at(0)(key, axis), walk.at(1)(key, axis)), .001)
                    pairs = list(ground(walk))
                    self.assertGreater(min(min(p) for p in pairs), -.036)
                    self.assertLess(max(min(p) for p in pairs), .04)
                    for heights in zip(*pairs):
                        self.assertGreater(max(heights), .71)
            self.assertEqual(len(strides), 4, role)

    def assert_planted(self, walk, joint, offset, start, stop):
        # Position advances .64 seconds per block of unscaled travel,
        # so 25 model units must pass the planted foot per clip second.
        points = []
        for step in range(17):
            phase = start + (stop-start)*step/16
            x, y, z = walk.at(phase)(joint, offset)
            points.append((x, y, z - phase*25*walk.duration))
        self.assertLess(max(dist(p, points[0]) for p in points), .051)

    def test_feet_and_sticks_stay_in_one_place_during_support(self):
        for role in TRADES:
            for name in cuts(role):
                with self.subTest(name=name):
                    walk = Walk(name)
                    self.assert_planted(walk, 'foot_right', (0, -1.46, 0), .098, .367)
                    self.assert_planted(walk, 'foot_left', (0, -1.46, 0), .598, .867)
                    if role == 'noble':
                        self.assert_planted(walk, 'grip_left', (0, -17.94, -.557), .062, .403)
                    if role == 'guild_master':
                        self.assert_planted(walk, 'grip_right', (0, -18.593, -.837), .581, .886)

    def test_coat_and_train_respond_to_opposite_legs(self):
        for role in ('guild_receptionist', 'guild_master', 'blacksmith', 'alchemist',
                     'baker', 'scholar', 'banker', 'cleric', 'townsfolk'):
            for name in cuts(role):
                with self.subTest(name=name):
                    walk = Walk(name)
                    for joint in ('train', 'lining'):
                        self.assertEqual(walk.bones[joint]['parent'], 'hem')
                        self.assertGreater(len(walk.channels[joint][0]), 16)
                    width = []
                    for step in range(61):
                        point = walk.at(step/60)
                        front = point('hem', (0, -7, -3))
                        back = point('train', (0, -7, 3))
                        width.append(dist(front, back))
                    self.assertGreater(max(width) - min(width), .41)
