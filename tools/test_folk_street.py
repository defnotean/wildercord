"""Measure the actual exported street rigs between animation keys.

The generator writes local Z-Y-X rotations and sometimes a displacement.
Walk the parent chain, including the trunk and root, before comparing a
wrist to a load or the end of a staff to the ground.
"""
import json
from math import dist
from unittest import TestCase

if __package__:
    from .test_oath_steps import ROOT, pose, sample
else:
    from test_oath_steps import ROOT, pose, sample


def model(name):
    path = ROOT / 'models/entity/folk' / (name + '.geo.json')
    bones = json.loads(path.read_bytes())['minecraft:geometry'][0]['bones']
    return {bone['name']: bone for bone in bones}


def actions(name):
    path = ROOT / 'animations/entity/folk' / (name + '.animation.json')
    clips = json.loads(path.read_bytes())['animations']
    return {k.rsplit('.', 1)[1]: v for k, v in clips.items()}


def world_point(parts, clip, joint, second, offset=(0, 0, 0)):
    p = [a+b for a, b in zip(parts[joint]['pivot'], offset)]
    while joint:
        part = parts[joint]
        track = clip['bones'].get(joint, {})
        p = pose(p, part['pivot'], sample(track, 'position', second), sample(track, 'rotation', second))
        joint = part.get('parent')
    return p


def cuts(role):
    return ['city_' + role + suffix for suffix in ('', '_1', '_2', '_3')]


def frames(clip):
    # Sample between keys too. Two upright key poses alone would not
    # detect a wrist spinning through the wrong half-turn between them.
    length = clip['animation_length']
    for index in range(74):
        yield length * index / 73


class StreetRigTest(TestCase):
    def test_each_cut_has_the_same_joint_chain_as_the_contact_solver(self):
        files = sorted((ROOT / 'models/entity/folk').glob('city_*.geo.json'))
        self.assertGreaterEqual(len(files), 64)
        for path in files:
            name = path.name.removesuffix('.geo.json')
            with self.subTest(name=name):
                bones = model(name)
                self.assertEqual(bones['body']['pivot'], [0, 14.18, 0])
                self.assertEqual(bones['head']['pivot'], [0, 25.19, 0])
                for sign, side in ((1, 'right'), (-1, 'left')):
                    sx = bones['arm_' + side]['pivot'][0]
                    self.assertGreater(sign*sx, 0)
                    self.assertEqual(bones['arm_' + side]['pivot'], [sx, 23.44, .12])
                    for prefix, parent, y, depth in (
                            ('fore', 'arm', 18.41, 0), ('grip', 'fore', 13.56, -.24),
                            ('static_fingers', 'fore', 13.56, -.24)):
                        joint = bones[prefix + '_' + side]
                        self.assertEqual(joint['parent'], parent + '_' + side)
                        self.assertEqual(joint['pivot'], [sx, y, depth])
                    for limb, y in (('leg', 14.54), ('shin', 7.19), ('foot', 1.46)):
                        self.assertEqual(bones[limb + '_' + side]['pivot'], [2.07*sign, y, 0])
                masks = {face['wildercord_dye'] for joint in bones.values() for box in joint['cubes']
                         for face in box['uv'].values() if 'wildercord_dye' in face}
                self.assertEqual(masks, {0, 2, 4, 6, 8})
                for clip in actions(name).values():
                    self.assertFalse(set(clip['bones']).difference(bones))

    def test_two_hands_stay_on_the_basket(self):
        for role, load, extent in (('baker', 'loaves', 5.761), ('townsfolk', 'apples', 5.561)):
            for name in cuts(role):
                bones = model(name)
                book = actions(name)
                for action in ('idle', 'walk', 'work', 'greet', 'talk'):
                    with self.subTest(name=name, action=action):
                        clip = book[action]
                        error = max(dist(world_point(bones, clip, joint, t),
                                         world_point(bones, clip, load, t, (x, 0, 0)))
                                    for joint, x in (('grip_right', extent), ('grip_left', -extent))
                                    for t in frames(clip))
                        self.assertLess(error, .025)

    def test_pole_foot_clearance(self):
        for role, joint, foot in (
                ('guild_master', 'grip_right', (0, -18.593, -.837)),
                ('watchman', 'grip_right', (0, -16.031, -1.12)),
                ('noble', 'grip_left', (0, -17.94, -.557))):
            for name in cuts(role):
                bones = model(name)
                book = actions(name)
                for action in ('idle', 'walk', 'work', 'greet', 'talk'):
                    with self.subTest(name=name, action=action):
                        clip = book[action]
                        y = [world_point(bones, clip, joint, t, foot)[1] for t in frames(clip)]
                        self.assertGreaterEqual(min(y), -.005)
                        self.assertLess(max(y), 1.94 if action == 'walk' else .25)

    def test_guard_grip_is_invariant_and_glove_is_separate(self):
        standard = None
        for name in cuts('watchman'):
            bones = model(name)
            self.assertEqual(bones['gauntlet_hold']['parent'], 'grip_right')
            grip = bones['grip_right']
            self.assertEqual(grip['pivot'], [5.31, 13.56, -.24])
            self.assertGreater(len(grip['cubes']), 16)
            for cube in grip['cubes']:
                cube.pop('uv')
            if standard is None:
                standard = grip
            self.assertEqual(standard, grip)
