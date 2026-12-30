"""Check each neighbour's idle work in the exported civic clips."""

from math import dist
from unittest import TestCase

if __package__:
    from .test_civic_carry import vertices
    from .test_civic_fit import gap
    from .test_civic_goods import section
    from .test_civic_portraits import ACTIONS, dot, frames, relative
    from .test_folk_street import cuts, model
    from .test_folk_walk import TRADES, Walk
else:
    from test_civic_carry import vertices
    from test_civic_fit import gap
    from test_civic_goods import section
    from test_civic_portraits import ACTIONS, dot, frames, relative
    from test_folk_street import cuts, model
    from test_folk_walk import TRADES, Walk


def in_chest(at, joint):
    # Breathing, weight transfer and turning alone are not a gesture.
    d = relative(at(joint), at('body'))
    return tuple(dot(d, relative(at('body', axis), at('body')))
                 for axis in ((1, 0, 0), (0, 1, 0), (0, 0, 1)))


def amplitude(points):
    return max(dist(p, points[0]) for p in points)


class NeighbourHabitsTest(TestCase):
    def test_three_distinct_timings_reset_palms_and_gaze(self):
        # The first sitter in each trade keeps the illustrated pose. Watch
        # drills and the four fishmongers already have dedicated acting.
        first = (1, 0, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 1, 0, 1, 0)
        self.assertEqual(len(first), len(TRADES))
        for job, portrait in zip(TRADES, first):
            if job in ('watchman', 'fishmonger'):
                continue
            joints = {'baker': ('loaves',), 'townsfolk': ('apples',)}.get(
                job, ('grip_right', 'grip_left'))
            timings = set()
            for cut, name in enumerate(cuts(job)):
                if cut == portrait:
                    continue
                with self.subTest(name=name):
                    poses = list(frames(Walk(name, 'idle')))
                    paths = [[in_chest(at, j) for at in poses] for j in joints]
                    path = max(paths, key=amplitude)
                    gaze = [relative(at('head', (0, 0, -4)), at('head')) for at in poses]
                    self.assertGreater(amplitude(path), .65)
                    self.assertGreater(amplitude(gaze), .15)
                    self.assertLess(dist(gaze[-1], gaze[0]), .002)
                    for points in paths:
                        self.assertLess(dist(points[-1], points[0]), .002)
                        self.assertLess(max(dist(p, q) for p, q in zip(points, points[1:])), .49)
                    top = max(range(len(path)), key=lambda i: dist(path[0], path[i]))
                    phase = top / (len(path) - 1)
                    timings.add('early' if phase < .35 else 'middle' if phase < .54 else 'late')
            self.assertEqual(timings, {'early', 'middle', 'late'}, job)

    def test_guild_scroll_hangs_clear_of_coat_and_sleeve(self):
        for name in cuts('guild_master')[1:]:
            rig = model(name)
            points = vertices(rig, 'grip_left', 'arm_left')
            # Broad left panel, facing, trim and lower border.
            points['cape'] = section(rig['cape'], slice(2, 6))
            for act in ACTIONS:
                with self.subTest(name=name, action=act):
                    for at in frames(Walk(name, act)):
                        self.assertGreater(gap(at, 'cape', (0, .1, -1),
                                               'cape', 'grip_left', points), .5)
                        self.assertGreater(gap(at, 'body', (0, 0, -1),
                                               'arm_left', 'grip_left', points), 1.2)
