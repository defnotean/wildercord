"""Clearance of carried tools and clothing as neighbours start to move."""

from copy import copy
from unittest import TestCase

if __package__:
    from .test_civic_carry import vertices
    from .test_civic_fit import gap
    from .test_civic_goods import section
    from .test_civic_portraits import frames
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk, interpolate
else:
    from test_civic_carry import vertices
    from test_civic_fit import gap
    from test_civic_goods import section
    from test_civic_portraits import frames
    from test_folk_street import cuts, model
    from test_folk_walk import Walk, interpolate


def entering(idle, age, walk, step, weight):
    # Reproduce BedrockGeoRig's mixed local channels, before taking the
    # chain of transforms to the street. Blending endpoints in world
    # space would miss the wide arc at the far end of the broom.
    pose = copy(idle)
    pose.channels = {}
    for joint in idle.channels.keys() | walk.channels.keys():
        result = []
        for channel, base in enumerate(((0, 0, 0, 1), (0, 0, 0))):
            a = idle.channels.get(joint, ((), ()))[channel]
            b = walk.channels.get(joint, ((), ()))[channel]
            start = interpolate(a, age * idle.duration) if a else base
            if b:
                end = interpolate(b, step * walk.duration)
            else:
                end = start if channel == 0 else base
            result.append([(0, interpolate([(0, start), (1, end)], weight))])
        pose.channels[joint] = result
    return pose.at(0)


class StreetTransitionTest(TestCase):
    def test_broom_threads_around_the_first_left_step(self):
        # It clears the paving and the shoe at either end of this blend.
        # The old backswing passed through the ankle during acceleration.
        normals = ((0, 0, -1), (-.333, 0, -1), (-.65, 0, -1),
                   (-1, 0, -1), (-1, 0, -.5), (-1, 0, 0))
        for name in cuts('sweeper'):
            idle, walk = Walk(name, 'idle'), Walk(name, 'walk')
            points = vertices(model(name), 'grip_left', 'foot_left', 'shin_left')
            for step in (3/9, 4/9, 5/9):
                for weight in (1/3, .5, 2/3):
                    with self.subTest(name=name, step=step, weight=weight):
                        at = entering(idle, .5, walk, step, weight)
                        for part in ('foot_left', 'shin_left'):
                            self.assertGreater(max(gap(at, 'body', n, part,
                                                       'grip_left', points) for n in normals), .1)

    def test_herald_trails_an_open_hand_outside_the_last_fold(self):
        for name in cuts('arena_promoter'):
            with self.subTest(name=name):
                rig = model(name)
                points = vertices(rig, 'static_fingers_right')
                points['cape'] = section(rig['cape'], slice(24, 25))
                for at in frames(Walk(name, 'walk')):
                    self.assertGreater(gap(at, 'cape', (.71, .256, -.656), 'cape',
                                           'static_fingers_right', points), .12)

    def test_smiths_gloves_rest_beside_the_apron_strap(self):
        for name in cuts('blacksmith'):
            rig = model(name)
            points = {'body': section(rig['body'], slice(35, 36)),
                      'static_fingers_left': section(rig['static_fingers_left'], slice(0, 1))}
            for action in ('idle', 'greet', 'talk', 'work'):
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(max(gap(at, 'body', n, 'body', 'static_fingers_left', points)
                                               for n in ((-1, -.13, 0), (-1, .21, -.73))), .1)
