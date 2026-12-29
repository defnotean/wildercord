"""Ensure small tools read from the street and move with their owner."""

from math import dist
from unittest import TestCase

if __package__:
    from .test_civic_portraits import center_of, frames
    from .test_folk_street import cuts, model
    from .test_folk_walk import Walk
else:
    from test_civic_portraits import center_of, frames
    from test_folk_street import cuts, model
    from test_folk_walk import Walk


class CivicToolsTest(TestCase):
    def test_the_four_pin_heads_face_out_as_the_shears_lift(self):
        for name in cuts('clothier'):
            with self.subTest(name=name):
                key = 'fine_stitch_fore_right'
                cuff = model(name)[key]
                heads = [center_of(cuff, c) for c in cuff['cubes'] if min(c['size']) > .39]
                self.assertEqual(4, len(heads))
                for at in frames(Walk(name, 'idle')):
                    self.assertGreater(at('grip_left')[1], 22)
                    for head in heads:
                        self.assertLess(at(key, head)[2], at('grip_right')[2] - 1)

    def test_masons_small_mallet_rises_above_the_rolled_lip(self):
        for name in cuts('artisan'):
            with self.subTest(name=name):
                joints = model(name)
                trim, apron = joints['fine_trim'], joints['work_apron']
                steel = [center_of(trim, c) for c in trim['cubes']
                         if c['size'][0] > 2 and c['origin'][1] > 19]
                rim = [center_of(apron, c) for c in apron['cubes']
                       if c['size'][0] > 6 and c['size'][1] < 1]
                self.assertGreaterEqual(len(steel), 2)
                self.assertTrue(rim)
                for action in ('idle', 'walk', 'repair'):
                    for at in frames(Walk(name, action)):
                        top = max(at('work_apron', p)[1] for p in rim)
                        for part in steel:
                            self.assertGreater(at('fine_trim', part)[1], top + 2)

    def test_blessing_starts_folded_then_sweeps_clear_of_the_censer(self):
        for name in cuts('cleric'):
            with self.subTest(name=name):
                for at in frames(Walk(name, 'idle')):
                    wrist = at('grip_right')
                    self.assertGreater(at('fore_right')[0], wrist[0] + 1)
                    self.assertGreater(at('grip_left')[1], wrist[1] + 5)
                reach = []
                for at in frames(Walk(name, 'work')):
                    wrist = at('grip_right')
                    self.assertGreater(dist(wrist, at('censer')), 10)
                    reach.append(wrist[2])
                self.assertLess(min(reach), reach[0] - 4)
