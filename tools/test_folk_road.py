"""Verify contacts in the exported road rigs, including between keyed poses."""
from math import dist
from unittest import TestCase

if __package__:
    from .test_folk_street import model, actions, world_point, frames
else:
    from test_folk_street import model, actions, world_point, frames


ROLES = ('miller', 'netweaver', 'boatwright', 'tutor', 'delver', 'factor', 'runesmith', 'courier',
         'papermaker', 'beekeeper', 'shepherd', 'herbalist', 'lightkeeper', 'assayer', 'surveyor', 'lookout')
DURATION = (4.38, 5.49, 3.86, 6.17, 4.74, 5.13, 5.63, 4.31, 6.34, 4.47, 4.57, 4.62, 6.11, 5.73, 6.24, 4.29)
UPRIGHT = ('idle', 'walk', 'talk', 'work', 'greet')


class RoadRigTest(TestCase):
    def test_anatomy_and_work_clocks(self):
        for role, duration in zip(ROLES, DURATION):
            with self.subTest(role=role):
                bones = model('road_' + role)
                book = actions('road_' + role)
                self.assertEqual(set(book), set(UPRIGHT) | {'sleep'})
                self.assertAlmostEqual(book['work']['animation_length'], duration)
                self.assertEqual(bones['body']['pivot'], [0, 14.18, 0])
                self.assertEqual(bones['head']['pivot'], [0, 25.19, 0])
                self.assertEqual(bones['still_eyes']['parent'], 'head')
                for sign, side in ((1, 'right'), (-1, 'left')):
                    sx = bones['arm_' + side]['pivot'][0]
                    self.assertGreater(sign*sx, 0)
                    self.assertEqual(bones['arm_' + side]['pivot'], [sx, 23.44, .12])
                    for child, parent, y, z in (('fore', 'arm', 18.41, 0),
                                                ('hand', 'fore', 13.56, -.24),
                                                ('grip', 'hand', 13.56, -.24),
                                                ('static_fingers', 'hand', 13.56, -.24)):
                        node = bones[child + '_' + side]
                        self.assertEqual(node['parent'], parent + '_' + side)
                        self.assertEqual(node['pivot'], [sx, y, z])
                    for limb, y in (('leg', 14.54), ('shin', 7.19), ('foot', 1.46)):
                        self.assertEqual(bones[limb + '_' + side]['pivot'], [2.07*sign, y, 0])
                    self.assertIn('rotation', book['walk']['bones']['shin_' + side])
                    self.assertIn('rotation', book['walk']['bones']['foot_' + side])
                masks = {face['wildercord_dye'] for node in bones.values() for cube in node['cubes']
                         for face in cube['uv'].values() if 'wildercord_dye' in face}
                self.assertEqual(masks, {0, 2, 4, 6, 8})
                for clip in book.values():
                    self.assertFalse(set(clip['bones']).difference(bones))
        keeper = model('road_beekeeper')
        self.assertEqual(keeper['smoke_socket']['parent'], 'grip_left')
        self.assertEqual(keeper['smoke_socket']['pivot'], [-6.98, 17.16, -1.009])
        self.assertEqual(keeper['veil']['parent'], 'road_hat')

    def test_two_hand_attachments(self):
        for role, load, right, left in (
                ('road_netweaver', 'grip_net', (9.391, 0, 0), (-9.391, 0, 0)),
                ('road_papermaker', 'grip_screen', (3.677, -3.271, .463), (-3.677, 4.561, .692))):
            bones = model(role)
            book = actions(role)
            for name in UPRIGHT:
                with self.subTest(role=role, name=name):
                    clip = book[name]
                    error = max(dist(world_point(bones, clip, hand, t),
                                     world_point(bones, clip, load, t, offset))
                                for hand, offset in (('grip_left', left), ('grip_right', right))
                                for t in frames(clip))
                    self.assertLess(error, .035)

    def test_tutor_paddle_and_crook_clear_the_floor(self):
        for role, hand, tip in (
                ('road_tutor', 'grip_right', (0, -17.179, -.806)),
                ('road_boatwright', 'grip_left', (0, -18.696, -.769)),
                ('road_shepherd', 'grip_right', (0, -17.547, -.769))):
            bones = model(role)
            book = actions(role)
            for name in UPRIGHT:
                with self.subTest(role=role, name=name):
                    clip = book[name]
                    clearance = [world_point(bones, clip, hand, t, tip)[1] for t in frames(clip)]
                    self.assertGreater(min(clearance), .035)
                    if role != 'road_tutor':
                        self.assertLess(max(clearance), 1.93 if name == 'walk' else .227)
                    elif name == 'work':
                        self.assertGreater(max(clearance), 41)
                    elif name == 'idle':
                        self.assertLess(max(clearance), 1)

    def test_herbalist_and_surveyor(self):
        bones = model('road_herbalist')
        book = actions('road_herbalist')
        for name in UPRIGHT:
            clip = book[name]
            # The pestle stays inside a bowl with a 2.1-unit inner rim.
            gap = [dist(world_point(bones, clip, 'grip_left', t, (0, -3.917, -.81)),
                        world_point(bones, clip, 'grip_right', t, (0, 1.913, -1.156)))
                   for t in frames(clip)]
            self.assertLess(max(gap), 1.85)
            if name == 'work':
                self.assertGreater(max(gap) - min(gap), .67)
        bones = model('road_surveyor')
        clip = actions('road_surveyor')['work']
        # While the instrument is raised its near lens follows the eye.
        for t in frames(clip):
            if .28 < t / clip['animation_length'] < .63:
                lens = world_point(bones, clip, 'grip_left', t, (0, .833, 2.493))
                eye = world_point(bones, clip, 'head', t, (-1.49, 3.23, -4.316))
                self.assertLess(dist(lens, eye), .05)

    def test_lookout_beats_and_suspended_cords(self):
        bones = model('road_lookout')
        book = actions('road_lookout')
        for name in UPRIGHT:
            clip = book[name]
            error = max(dist(world_point(bones, clip, 'grip_' + side, t, (.19*sign, 1.694, -.797)),
                             world_point(bones, clip, 'thread_' + side, t, (0, -4.196, 0)))
                        for side, sign in (('left', -1), ('right', 1)) for t in frames(clip))
            self.assertLess(error, .075)
        clip = book['work']

        def gap(time):
            t = time * clip['animation_length']
            left = world_point(bones, clip, 'grip_left', t, (1.1655, -7.653, -.803))
            right = world_point(bones, clip, 'grip_right', t, (-1.1655, -7.653, -.803))
            return dist(left, right)

        for beat in (.27, .37, .68):
            self.assertGreater(gap(beat - .02), 1)
            self.assertLess(gap(beat), .146)
            self.assertGreater(gap(beat + .02), 1)
