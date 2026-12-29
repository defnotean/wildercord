"""The school bell, gate roll and working garden, across all houses."""
from math import dist
from unittest import TestCase
from PIL import Image

if __package__:
    from .test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform
else:
    from test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform


ROLES = ('ringer', 'sentinel', 'gardener')
ZERO = (0, 0, 0)


def outline(bones, part):
    return tuple(corners(bones[part], bones[part]['pivot']))


def colour(path, side):
    x, y = side['uv']
    w, h = side['uv_size']
    with Image.open(path) as sheet:
        return sheet.convert('RGB').crop((x, y, x+w, y+h)).tobytes()


class UpperCourtTest(TestCase):
    def test_fitted_shoulders_ribs_waist_and_profile(self):
        for role in ROLES:
            bones = model(role)
            with self.subTest(role=role):
                # Use the actual horizontal sections. A narrow front
                # view must never disguise a slab in profile.
                sections = [(box['origin'][1], *box['wildercord_sections'][0][2:4])
                            for box in bones['body']['cubes'] if 'wildercord_sections' in box]
                self.assertTrue(any(17 < y < 18 and 4.8 < w < 5.5 and 3.2 < d < 3.7
                                    for y, w, d in sections))
                self.assertTrue(any(21 < y < 22 and 6 < w < 6.6 and 4 < d < 4.6
                                    for y, w, d in sections))
                self.assertTrue(any(13 < y < 15 and 6.6 < w < 7.1 and d > 4 for y, w, d in sections))
                for side in ('left', 'right'):
                    arm = outline(bones, 'arm_'+side)
                    self.assertLess(max(x for x, y, z in arm) - min(x for x, y, z in arm), 4.03)
                    self.assertLess(max(y for x, y, z in arm), 1.07)
                jaw = bones['head']['cubes'][0]['wildercord_sections']
                self.assertLess(jaw[0][2], 4.32)
                self.assertGreater(jaw[1][2], jaw[0][2] + .9)
                self.assertGreater(len(bones['fine_locks']['cubes']), 40)

    def test_colourways_and_personal_movement(self):
        forms = [n[5:] for n in actions('ringer') if n.startswith('form_')]
        self.assertEqual(len(forms), 16)
        hair = set()
        for role, parts in zip(ROLES, (('chime', 'braid_east', 'braid_west'),
                                      ('ward_keys',), ('braid_east', 'braid_west'))):
            bones, book = model(role), actions(role)
            skins = set()
            for house in forms:
                stem = role if house == 'ember' else role + '_' + house
                path = ROOT / 'textures/entity/folk' / (stem + '.png')
                skins.add(path.read_bytes())
                if role == 'ringer':
                    hair.add(colour(path, bones['fine_locks']['cubes'][0]['uv']['south']))
            self.assertEqual(len(skins), len(forms))
            for key in parts:
                movement = book['walk']['bones'][key]['rotation']
                self.assertGreater(dist(min(movement.values()), max(movement.values())), 4)
                self.assertEqual(next(iter(movement.values())), next(reversed(movement.values())))
        self.assertGreaterEqual(len(hair), 5)

    def test_facing_keeps_its_fastenings_and_the_physical_fold_envelope(self):
        for role in ROLES:
            bones, book = model(role), actions(role)
            hem = outline(bones, 'hem')
            if role != 'gardener':
                for part, radius, drop, front, back in (('hem', 2.83, 12.46, 4.52, 0),
                                                       ('cape', 7.11, 18.21, 1.02, 2.58)):
                    for x, y, z in outline(bones, part):
                        self.assertTrue(abs(x) <= radius and y >= -drop and -front <= z <= back,
                                        (role, part, x, y, z))
                self.assertEqual(bones['kit_steel']['parent'], 'grip_right')
            for name, clip in book.items():
                if name in ('sleep', 'vigil', 'doze', 'sit', 'fold'):
                    continue
                pose = CourtPose(bones, clip)
                for j in range(33):
                    at = pose.at(j/32)
                    belt = at('body', (0, 3.34, -2.446))
                    error = dist(at('hem', (0, 0, -2.446)), belt)
                    self.assertLess(error, .16, (role, name, j, error))
                    self.assertGreater(bottom(at, 'hem', hem), .09, (role, name, j))
                    for side in ('right', 'left'):
                        self.assertLess(dist(at('hand_'+side), at('grip_'+side)), .0001)

    def test_knees_do_not_emerge_through_the_embroidered_panel(self):
        for role in ROLES:
            bones, book = model(role), actions(role)
            hem = bones['hem']
            # The outer layer is behind the raised stitching. Use its
            # actual front edges, including the sloping lower corners.
            piece = hem['cubes'][0 if role == 'gardener' else 1]
            points = list(corners({'cubes': [piece]}, hem['pivot']))
            low, high = points[:2], points[8:10]

            def edge_y(pair, x):
                a, b = pair
                return a[1]+(b[1]-a[1])*(x-a[0])/(b[0]-a[0])

            thighs = {k: outline(bones, k) for k in ('leg_right', 'leg_left')}
            names = ('doze', 'sit', 'walk', 'greet', 'sorry', 'idle')
            if role == 'gardener':
                names += ('garden', 'at_ease', 'sweep')
            else:
                names += ('stalk', 'form_crimson', 'form_tide', 'form_rime')
            for name in names:
                clip = CourtPose(bones, book[name])
                for j in range(25):
                    at = clip.at(j/24)
                    panel = transform(at, 'hem', ZERO)
                    for key, vertices in thighs.items():
                        for v in vertices:
                            x, y, z = panel(at(key, v))
                            if abs(x) > 1.52:
                                continue
                            start = edge_y(low, x)
                            t = (y-start)/(edge_y(high, x)-start)
                            if 0 < t < 1:
                                surface = low[0][2]+(high[0][2]-low[0][2])*t
                                self.assertGreater(z-surface, -.01, (role, name, j, key, x, y, z))

    def test_bell_follows_the_original_release_beat_and_knuckle(self):
        bones, book = model('ringer'), actions('ringer')
        mallet = bones['kit_mallet']
        self.assertEqual(mallet['parent'], 'grip_right')
        self.assertEqual(mallet['pivot'], bones['hand_right']['pivot'])
        bell = CourtPose(bones, book['bell'])
        strike = (0, 10, -3.63)
        # Strike face on the .37 impact, measured before the refit.
        target = (-4.1326, 18.4637, -19.3885)
        self.assertLess(dist(bell.at(.37)('kit_mallet', strike), target), .005)
        for t in (.23, .47):
            self.assertGreater(dist(bell.at(t)('kit_mallet', strike), target), 6)

    def test_the_two_hands_slide_with_the_same_spade_and_the_pot_rests_on_the_palm(self):
        bones, book = model('gardener'), actions('gardener')
        self.assertEqual(bones['kit_trowel']['parent'], 'grip_right')
        self.assertEqual(bones['kit_seedling']['parent'], 'grip_right')
        dig = CourtPose(bones, book['garden'])
        offer = CourtPose(bones, book['at_ease'])
        for j in range(97):
            at = dig.at(j/96)
            for side, height in (('right', 0), ('left', 5.728)):
                self.assertLess(dist(at('grip_'+side), at('kit_trowel', (0, height, 0))), .018)
            at = offer.at(j/96)
            self.assertLess(dist(at('hand_right'), at('kit_seedling')), .0001)
            self.assertGreater(at('kit_seedling', (0, 7.215, 0))[1]-at('hand_right')[1], 7)
