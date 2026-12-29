"""Check the exported civic silhouettes on their actual animation clocks."""

from math import cos, dist, radians
from unittest import TestCase

if __package__:
    from .test_folk_street import actions, cuts, frames, model, pose, world_point
else:
    from test_folk_street import actions, cuts, frames, model, pose, world_point


def relative(a, b):
    return tuple(x-y for x, y in zip(a, b))


def dot(a, b):
    return sum(x*y for x, y in zip(a, b))


def cube_point(bone, cube, u, v, w):
    point = [x+d*q for x, d, q in zip(cube['origin'], cube['size'], (u, v, w))]
    point = pose(point, cube['pivot'], (0, 0, 0), cube['rotation'])
    return relative(point, bone['pivot'])


class GuildCounterTest(TestCase):
    def test_quill_marks_the_inside_leaf_and_lifts_clear(self):
        for name in cuts('guild_receptionist'):
            with self.subTest(name=name):
                bones = model(name)
                clip = actions(name)['work']
                self.assertEqual(bones['cradle']['parent'], 'grip_right')
                self.assertEqual(bones['pinch']['parent'], 'grip_left')
                book = bones['grip_right']
                pen = bones['grip_left']
                # The sharp end of the tapered nib and three edges of
                # the paper. Work in the rotating plane of the page.
                nib = cube_point(pen, pen['cubes'][3], .5, 1, .5)
                page = book['cubes'][2]
                origin = cube_point(book, page, 0, 0, 1)
                ends = [cube_point(book, page, *corner)
                        for corner in ((1, 0, 1), (0, 1, 1), (0, 0, 0))]

                def contact(phase):
                    t = phase*clip['animation_length']
                    start = world_point(bones, clip, 'grip_right', t, origin)
                    tip = relative(world_point(bones, clip, 'grip_left', t, nib), start)
                    axes = [relative(world_point(bones, clip, 'grip_right', t, end), start)
                            for end in ends]
                    x, y, z = [dot(tip, axis)/dist((0, 0, 0), axis) for axis in axes]
                    return x, y, -z

                marks = [contact(.252+i*.408/96) for i in range(97)]
                for x, y, depth in marks:
                    self.assertTrue(.1 < x < page['size'][0]-.1)
                    self.assertTrue(.1 < y < page['size'][1]-.1)
                    self.assertLess(abs(depth), .05)
                self.assertGreater(marks[-1][0]-marks[0][0], 2.3)
                self.assertGreater(max(p[1] for p in marks)-min(p[1] for p in marks), .8)
                for phase in (.176, .738):
                    self.assertGreater(contact(phase)[2], 1.2)

    def test_bowl_stays_level_during_a_bow_and_a_stride(self):
        for name in cuts('alchemist'):
            bones, clips = model(name), actions(name)
            self.assertEqual(bones['cradle']['parent'], 'grip_right')
            self.assertEqual(bones['pinch']['parent'], 'grip_left')
            for action in ('idle', 'greet', 'talk', 'walk', 'work'):
                with self.subTest(name=name, action=action):
                    clip = clips[action]
                    for t in frames(clip):
                        handle = world_point(bones, clip, 'grip_right', t)
                        rim = world_point(bones, clip, 'grip_right', t, (0, 4, 0))
                        self.assertGreater((rim[1]-handle[1])/4, cos(radians(6)))

    def test_key_and_hammer_follow_the_knuckles(self):
        for job, depth in (('guild_master', -.837), ('blacksmith', -1.077)):
            for name in cuts(job):
                bones, clips = model(name), actions(name)
                self.assertEqual(bones['wrapped_right']['parent'], 'grip_right')
                for action in ('idle', 'greet', 'talk', 'walk', 'work'):
                    with self.subTest(name=name, action=action):
                        clip = clips[action]
                        for t in frames(clip):
                            centre = world_point(bones, clip, 'grip_right', t, (0, 0, depth))
                            hand = world_point(bones, clip, 'wrapped_right', t)
                            self.assertLess(dist(centre, hand), .001)
