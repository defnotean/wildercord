"""Inspect the fine layers used by the distant Oathhold meshes."""

from unittest import TestCase

if __package__:
    from .test_folk_street import actions, cuts, model
    from .test_folk_walk import TRADES
else:
    from test_folk_street import actions, cuts, model
    from test_folk_walk import TRADES


def panels(joints):
    # BedrockGeoRig.carve draws eight faces around a ring plus three on
    # each cap. A plain box has one panel for each face. Count the
    # loaded mesh only, before deciding which held article is visible.
    all_panels, distant, saved = 0, 0, 0
    for key, part in joints.items():
        for cube in part['cubes']:
            self_shaped = 'wildercord_sections' in cube
            cost = 14 if self_shaped else 6
            all_panels += cost
            if key.startswith('fine_stitch_'):
                saved += cost
            if key.startswith('fine_') or key == 'blink':
                continue
            x, y, z = cube['size']
            if (x*y + x*z + y*z < 21 and not self_shaped and
                    key not in ('head', 'mouth') and not key.startswith('reed_')):
                continue
            distant += cost
    return all_panels, distant, saved


class StreetDetailTest(TestCase):
    def test_stitches_follow_their_wearer_even_during_a_change_of_pose(self):
        for trade in TRADES:
            for name in cuts(trade):
                with self.subTest(name=name):
                    joints = model(name)
                    layers = {key: joint for key, joint in joints.items()
                              if key.startswith('fine_stitch_')}
                    if trade == 'watchman':
                        self.assertFalse(layers)
                        continue
                    self.assertTrue(layers)
                    if trade in ('alchemist', 'fishmonger'):
                        self.assertNotIn('fine_stitch_pack', layers)
                    for key, joint in layers.items():
                        self.assertEqual(key, 'fine_stitch_' + joint['parent'])
                        self.assertEqual(joint['pivot'], joints[joint['parent']]['pivot'])
                        self.assertGreaterEqual(len(joint['cubes']), 8)
                        for cube in joint['cubes']:
                            self.assertLess(max(cube['size']), 2.05)
                    for clip in actions(name).values():
                        self.assertTrue(layers.keys().isdisjoint(clip['bones']))

    def test_near_details_save_at_least_one_in_ten_distant_panels(self):
        count = [panels(model(name)) for trade in TRADES for name in cuts(trade)]
        near, far, saved = map(sum, zip(*count))
        self.assertLess(far + saved, near)
        self.assertGreater(saved, (far + saved) * .1)
