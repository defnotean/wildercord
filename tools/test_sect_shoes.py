"""Measure the footwear itself, including the underside of a raised foot."""
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model
    from .test_sect_footing import BOOTS, ROLES
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model
    from test_sect_footing import BOOTS, ROLES


def pieces(foot):
    for cube in foot['cubes']:
        yield tuple(corners({'cubes': [cube]}, foot['pivot']))


class SchoolShoesTest(TestCase):
    def test_a_split_sole_bears_weight_under_the_heel_and_ball(self):
        lasts = set()
        for role in ROLES[1:]:
            bones = model(role)
            for key in BOOTS:
                foot = bones[key]
                with self.subTest(role=role, foot=key):
                    pads, upper = [], []
                    for part in pieces(foot):
                        contact = [z for x, y, z in part if y < -1.45]
                        if contact:
                            pads.append((min(contact), max(contact)))
                        if min(y for x, y, z in part) > -.6:
                            upper.append(tuple(round(max(axis)-min(axis), 2) for axis in zip(*part)))
                    ball, heel = sorted(pads)
                    self.assertLess(ball[0], -2.62)
                    self.assertGreater(heel[1], 1.55)
                    self.assertGreater(heel[0]-ball[1], .74)
                    low = min(y for part in pieces(foot) for x, y, z in part)
                    self.assertAlmostEqual(low, -foot['pivot'][1], places=4)
                    self.assertTrue(upper)
                    if key == 'foot_right':
                        # The shapes above the sole distinguish these shoes
                        # even after stripping colour, position and house.
                        lasts.add(tuple(sorted(upper)))
        self.assertEqual(len(lasts), len(ROLES)-1)

    def test_sandal_toes_are_individual_and_have_no_hidden_boot_under_them(self):
        bones = model('angler')
        for key in BOOTS:
            foot = bones[key]
            tips = []
            for part in pieces(foot):
                x, y, z = zip(*part)
                if max(y) + foot['pivot'][1] > .7 and min(z) < -2.48:
                    tips.append((sum(x)/len(x), min(z), max(y)-min(y)))
                    self.assertAlmostEqual(min(y)+foot['pivot'][1], .63, delta=.018)
                    self.assertLess(max(x)-min(x), .74)
            tips.sort(reverse=key == 'foot_left')
            self.assertEqual(len(tips), 4)
            for a, b in zip(tips, tips[1:]):
                self.assertLess(a[1], b[1])
                self.assertGreater(a[2], b[2])

    def test_work_footwork_and_all_school_forms_keep_contact_between_keys(self):
        for role in ROLES[1:]:
            bones = model(role)
            shoes = {p: tuple(corners(bones[p], bones[p]['pivot'])) for p in BOOTS}
            for name, clip in actions(role).items():
                if name in ('sleep', 'sit', 'fold', 'doze', 'vigil'):
                    # The contact point shifts onto the cloth or knees.
                    # The complete figure is measured by SchoolFootingTest.
                    continue
                with self.subTest(role=role, clip=name):
                    pose = CourtPose(bones, clip)
                    for j in range(17):
                        at = pose.at(j/16)
                        floor = min(bottom(at, p, points) for p, points in shoes.items())
                        # The elder rises into the air with her pearl.
                        rise = at('root')[1] if (role, name) == ('elder', 'work') else 0
                        self.assertAlmostEqual(floor, rise, delta=.071, msg=j)
