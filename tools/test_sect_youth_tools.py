"""Check the younger residents' tools and moving hems on the exported bones."""
from math import hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model, transform
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model, transform


def edge(bones, part):
    return tuple(corners(bones[part], bones[part]['pivot']))


class WorkToolsTest(TestCase):
    def test_spoon_passes_the_lip_while_the_hand_and_sleeve_stay_out(self):
        bones = model('herbalist')
        pose = CourtPose(bones, actions('herbalist')['at_ease'])
        part = 'kit_mortar'
        # The widest turned ring is the actual rim of the bowl.
        lip = max(bones[part]['cubes'], key=lambda row: row['size'][0])
        width, height, depth = lip['size']
        x0, y0, z0 = (a+d/2-b for a, d, b in
                      zip(lip['origin'], lip['size'], bones[part]['pivot']))
        surface = y0+height/2
        floor = min(y for _, y, _ in edge(bones, part))
        points = {k: edge(bones, k) for k in ('hand_right', 'fore_right', 'spoon')}
        for j in range(65):
            at = pose.at(j/64)
            local = transform(at, part, (0, 0, 0))
            for key, outline in points.items():
                tips = [local(at(key, v)) for v in outline]
                low = [(x, y, z) for x, y, z in tips if y <= surface]
                if key == 'hand_right':
                    self.assertFalse(low, j)
                if key == 'fore_right':
                    for x, y, z in low:
                        self.assertTrue(abs(x-x0) > width/2 or abs(z-z0) > depth/2)
                if key == 'spoon':
                    self.assertTrue(low)
                    for x, y, z in low:
                        self.assertLess(hypot(x-x0, z-z0), min(width, depth)/2)
                        self.assertGreater(y, floor)
            self.assertGreater(local(at('steam'))[1], surface)

    def test_dancer_keeps_the_open_fan_beside_the_face(self):
        bones = model('dancer')
        pose = CourtPose(bones, actions('dancer')['at_ease'])
        paper = edge(bones, 'kit_fan')
        face = edge(bones, 'mouth')
        for j in range(49):
            at = pose.at(j/48)
            self.assertLess(at('kit_fan')[0], at('head')[0]-3.9)
            self.assertGreater(at('hand_right')[0], at('hand_left')[0])
            self.assertLess(max(at('kit_fan', v)[1] for v in paper),
                            bottom(at, 'mouth', face)-.9)
            local = transform(at, 'body', bones['body']['pivot'])
            front = [local(at('kit_fan', v)) for v in paper]
            self.assertLess(max(z for x, y, z in front if abs(x) < 2.6), -3)

    def test_ties_cloak_and_braids_clear_the_floor(self):
        for role, parts in (('runner', ('belt_tail_0', 'belt_tail_1')),
                            ('sleeper', ('cape', 'hem', 'dried_herb')),
                            ('dancer', ('cascade', 'sweep_east', 'sweep_west')),
                            ('herbalist', ('braid_east', 'braid_west'))):
            bones = model(role)
            points = {k: edge(bones, k) for k in parts}
            for name, clip in actions(role).items():
                if name == 'sleep':
                    continue
                pose = CourtPose(bones, clip)
                for j in range(33):
                    at = pose.at(j/32)
                    for key, outline in points.items():
                        self.assertGreater(bottom(at, key, outline), .03, (role, key, name, j))
