"""Check the exported civic silhouettes on their actual animation clocks."""

from math import cos, dist, radians
from unittest import TestCase

if __package__:
    from .test_folk_street import cuts, model, pose
    from .test_folk_walk import Walk
else:
    from test_folk_street import cuts, model, pose
    from test_folk_walk import Walk


ACTIONS = ('idle', 'greet', 'talk', 'walk', 'work')


def frames(clip):
    for index in range(85):
        yield clip.at(index/84)


def relative(a, b):
    return tuple(x-y for x, y in zip(a, b))


def dot(a, b):
    return sum(x*y for x, y in zip(a, b))


def cube_point(bone, cube, u, v, w):
    point = [x+d*q for x, d, q in zip(cube['origin'], cube['size'], (u, v, w))]
    point = pose(point, cube['pivot'], (0, 0, 0), cube['rotation'])
    return relative(point, bone['pivot'])


def center_of(bone, cube):
    point = [v+w/2 for v, w in zip(cube['origin'], cube['size'])]
    if 'rotation' in cube:
        point = pose(point, cube['pivot'], (0, 0, 0), cube['rotation'])
    return relative(point, bone['pivot'])


class GuildCounterTest(TestCase):
    def test_quill_marks_the_inside_leaf_and_lifts_clear(self):
        for name in cuts('guild_receptionist'):
            with self.subTest(name=name):
                bones = model(name)
                clip = Walk(name, 'work')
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
                    at = clip.at(phase)
                    start = at('grip_right', origin)
                    tip = relative(at('grip_left', nib), start)
                    axes = [relative(at('grip_right', end), start)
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
            bones = model(name)
            self.assertEqual(bones['cradle']['parent'], 'grip_right')
            self.assertEqual(bones['pinch']['parent'], 'grip_left')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        handle = at('grip_right')
                        rim = at('grip_right', (0, 4, 0))
                        self.assertGreater((rim[1]-handle[1])/4, cos(radians(6)))

    def test_flower_lowers_above_the_moving_mortar(self):
        for name in cuts('alchemist'):
            clip = Walk(name, 'work')
            hand = model(name)['grip_left']
            # The end of the long spray is the lowest bud beyond the
            # fork, regardless of how many leaves precede it in the file.
            spray = [center_of(hand, c) for c in hand['cubes']]
            center = min((p for p in spray if p[0] > 3), key=lambda p:p[1])
            self.assertTrue(3.5 < center[0] < 4 and 1.9 < center[1] < 2.2)
            bowl = model(name)['grip_right']
            # The dark inset immediately inside the rim marks the true
            # opening. Its depth follows the bowl's seat on the palm.
            openings = [center_of(bowl, c) for c in bowl['cubes']
                        if c['size'][0] > 4 and c['size'][2] > 4 and c['size'][1] < .15]
            self.assertEqual(len(openings), 1)
            opening = openings[0]
            self.assertTrue(4.1 < opening[1] < 4.3)
            self.assertLess(abs(opening[0]), .05)
            with self.subTest(name=name):
                for step in range(33):
                    at = clip.at(.486+.242*step/32)
                    # The terminal flower of the lower cluster. Resolve
                    # height along the bowl normal as the wrist turns.
                    bud = at('grip_left', center)
                    rim = at('grip_right', opening)
                    normal = relative(at('grip_right', (0, 1, 0)), at('grip_right'))
                    self.assertLess(dist(rim, bud), 1.36)
                    self.assertTrue(.7 < dot(normal, relative(bud, rim)) < 1.2)

    def test_smiths_tongs_hang_clear_of_the_leather_during_a_blow(self):
        for name in cuts('blacksmith'):
            bones = model(name)
            tool = bones['smith_tongs']
            self.assertEqual(tool['parent'], 'work_apron')
            self.assertEqual(bones['smith_towel']['parent'], 'work_apron')
            caps = [center_of(tool, tool['cubes'][i]) for i in (8, 15)]
            apron = bones['work_apron']
            panel = apron['cubes'][0]
            low, high = panel['wildercord_sections']
            near = apron['pivot'][2]-panel['origin'][2]-high[1]
            slope = (high[1]-low[1])/panel['size'][1]
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        anchor = at('work_apron')
                        down = relative(at('work_apron', (0, -1, 0)), anchor)
                        out = relative(at('work_apron', (0, 0, -1)), anchor)
                        for cap in caps:
                            tip = at('smith_tongs', cap)
                            self.assertGreater(tip[1], 3.4)
                            q = relative(tip, anchor)
                            self.assertGreater(dot(q, out)-near-slope*dot(q, down), .49)

    def test_key_and_hammer_follow_the_knuckles(self):
        for job, depth in (('guild_master', -.837), ('blacksmith', -1.077)):
            for name in cuts(job):
                bones = model(name)
                self.assertEqual(bones['wrapped_right']['parent'], 'grip_right')
                for action in ACTIONS:
                    with self.subTest(name=name, action=action):
                        for at in frames(Walk(name, action)):
                            centre = at('grip_right', (0, 0, depth))
                            hand = at('wrapped_right')
                            self.assertLess(dist(centre, hand), .001)


class StallTest(TestCase):
    def test_tassel_clears_the_stack_and_books_stay_upright(self):
        for name in cuts('scholar'):
            bones = model(name)
            self.assertEqual(bones['tassel']['parent'], 'head')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        top = at('grip_right', (0, 4.925, -.324))
                        normal = relative(at('grip_right', (0, 0, 1)), at('grip_right'))
                        low = at('tassel', (0, -8.511, 0))
                        # Rear cover ends 2.4 units back. Tassel fibres
                        # spread up to 1.1 units from the thread.
                        self.assertGreater(dot(relative(low, top), normal), 3.55)
                        up = relative(at('grip_right', (0, 1, 0)), at('grip_right'))
                        self.assertGreater(up[1], cos(radians(9)))

    def test_shears_close_four_times_and_travel_shut(self):
        for name in cuts('clothier'):
            with self.subTest(name=name):
                def gap(at):
                    left = at('snip0', (1.785, 7.036, .207))
                    right = at('snip2', (-1.785, 7.036, -.367))
                    seam = relative(at('grip_left', (1, 0, 0)), at('grip_left'))
                    return dot(relative(left, right), seam)

                clip = Walk(name, 'work')
                for phase in (.32, .46, .58, .69):
                    self.assertLess(abs(gap(clip.at(phase))), .004)
                for phase in (.21, .39, .51, .63, .84):
                    self.assertGreater(gap(clip.at(phase)), 2.2)
                self.assertGreater(min(map(gap, frames(clip))), -.004)
                for at in frames(Walk(name)):
                    self.assertLess(abs(gap(at)), .001)

    def test_coin_turns_between_the_thumb_and_finger(self):
        for name in cuts('banker'):
            with self.subTest(name=name):
                self.assertEqual(model(name)['shilling']['parent'], 'grip_left')
                angles = []
                for at in frames(Walk(name, 'work')):
                    coin = at('shilling')
                    # The same palm supports a coin of radius 1.6
                    # throughout the full turn, even when edge-on.
                    self.assertAlmostEqual(dist(coin, at('grip_left')), 2.437, delta=.004)
                    front = relative(at('shilling', (0, 0, 1)), coin)
                    aim = relative(at('grip_left', (0, 0, 1)), at('grip_left'))
                    angles.append(dot(front, aim))
                self.assertLess(min(angles), -.43)
                self.assertGreater(max(angles), .976)

    def test_hands_stay_on_the_woven_rim(self):
        for job in ('baker', 'townsfolk'):
            for name in cuts(job):
                for action in ACTIONS:
                    with self.subTest(name=name, action=action):
                        for at in frames(Walk(name, action)):
                            for side in ('left', 'right'):
                                self.assertLess(dist(at('basket_'+side), at('grip_'+side)), .035)


def rounded_edges(bone):
    # Vertices of a tapered or tilted section. Work in the joint frame
    # before applying the exported clip, including a box's local pivot.
    for part in bone['cubes']:
        x, y, z = part['origin']
        w, h, d = part['size']
        ends = part.get('wildercord_sections', [(0, 0, w, d, 0, 0, 0)]*2)
        for i, section in enumerate(ends):
            dx, dz, width, depth, r, tilt, fall = section
            a, b = width/2, depth/2
            for u, v in ((a-r, -b), (r-a, -b), (-a, r-b), (-a, b-r),
                         (r-a, b), (a-r, b), (a, b-r), (a, r-b)):
                p = (x+w/2+dx+u, y+i*h+u*tilt+v*fall, z+d/2+dz+v)
                if 'rotation' in part:
                    p = pose(p, part['pivot'], (0, 0, 0), part['rotation'])
                yield relative(p, bone['pivot'])


def lowest(at, key, corners):
    # Rotate the ground normal once for all corners on this joint.
    base = at(key)[1]
    a = at(key, (1, 0, 0))[1]-base
    b = at(key, (0, 1, 0))[1]-base
    c = at(key, (0, 0, 1))[1]-base
    return base + min(a*x+b*y+c*z for x, y, z in corners)


class TowerTest(TestCase):
    def test_horn_points_from_the_lips_throughout_a_call(self):
        for name in cuts('arena_promoter'):
            horn = model(name)['grip_left']
            throat = cube_point(horn, horn['cubes'][2], .5, 0, .5)
            bell = cube_point(horn, horn['cubes'][8], .5, 1, .5)
            for action in ('idle', 'talk', 'greet', 'work'):
                with self.subTest(name=name, action=action):
                    gaps = []
                    for at in frames(Walk(name, action)):
                        lip = at('head', (-.856, 1.435, -3.81))
                        point = at('grip_left', throat)
                        end = at('grip_left', bell)
                        vector = relative(point, lip)
                        axis = relative(end, point)
                        gap = dot(vector, axis)/dist(point, end)
                        self.assertTrue(1.4 < gap < 2.84)
                        self.assertLess(dot(vector, vector)-gap**2, .032**2)
                        self.assertGreater(end[1], point[1])
                        gaps.append(gap)
                    if action == 'work':
                        self.assertLess(min(gaps), 1.58)
                        self.assertGreater(max(gaps), 2.67)

    def test_mallet_just_above_the_paving_clears_it_on_the_lift(self):
        for name in cuts('artisan'):
            head = tuple(v for v in rounded_edges(model(name)['grip_right']) if v[1] > 7)
            for action in (*ACTIONS, 'repair'):
                with self.subTest(name=name, action=action):
                    y = [lowest(at, 'grip_right', head) for at in frames(Walk(name, action))]
                    self.assertGreater(min(y), .06)
                    if action == 'idle':
                        self.assertLess(max(y), .81)
                    elif action == 'walk':
                        self.assertGreater(min(y), .6)
                    elif action in ('work', 'repair'):
                        self.assertGreater(max(y), 27)

    def test_censer_hangs_below_the_hand_as_the_arms_turn(self):
        for name in cuts('cleric'):
            self.assertEqual(model(name)['offering']['parent'], 'grip_left')
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    slopes = []
                    for at in frames(Walk(name, action)):
                        ring = at('censer')
                        bowl = at('lit_embers')
                        length = dist(ring, bowl)
                        self.assertAlmostEqual(length, 10.4, delta=.004)
                        self.assertAlmostEqual(dist(ring, at('offering')), 1.691, delta=.007)
                        slopes.append((ring[1]-bowl[1])/length)
                    limit = 27 if action == 'work' else 7
                    self.assertGreater(min(slopes), cos(radians(limit)))
                    if action == 'work':
                        self.assertLess(min(slopes), cos(radians(19)))


class StreetPropsTest(TestCase):
    def test_long_fur_and_tassels_clear_the_ground_even_during_bows(self):
        for job in ('arena_promoter', 'noble'):
            for name in cuts(job):
                corners = tuple(rounded_edges(model(name)['cape']))
                for action in ACTIONS:
                    with self.subTest(name=name, action=action):
                        heights = [lowest(at, 'cape', corners) for at in frames(Walk(name, action))]
                        self.assertGreater(min(heights), .045)
                        if action == 'idle':
                            self.assertLess(min(heights), .37)

    def test_bristles_sweep_the_street_without_cutting_through_the_floor(self):
        for name in cuts('sweeper'):
            bones = model(name)
            self.assertEqual(bones['bucket_hold']['parent'], 'grip_right')
            twigs = tuple(rounded_edges(bones['grip_left']))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    clip = Walk(name, action)
                    for at in frames(clip):
                        z = lowest(at, 'grip_left', twigs)
                        self.assertGreater(z, .38 if action == 'walk' else -.004)
                        self.assertLess(z, 1.61 if action == 'walk' else .29)
                        rim = at('pail')
                        bottom = at('pail', (0, -10, 0))
                        self.assertGreater((rim[1]-bottom[1])/10, cos(radians(13)))
                    if action == 'work':
                        points = [clip.at(t)('grip_left', (0, -21.59, -1.239))[0]
                                  for t in (.14, .306, .507, .672, .852)]
                        for h, left, right in zip((1, -1, 1, -1), points, points[1:]):
                            self.assertGreater(h*(right-left), 9)


class WharfTest(TestCase):
    def test_catch_clears_the_paving_and_fan_stays_below_both_eyes(self):
        for index, name in enumerate(cuts('fishmonger')):
            bones = model(name)
            key = 'bait' if index == 3 else 'cod'
            edges = tuple(rounded_edges(bones[key]))
            # Mirrored corners turn the one-pass ground test into a
            # ceiling test. Include each individual rib of the open fan.
            fan = tuple((-x, -y, -z) for x, y, z in rounded_edges(bones['carried_net']))
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    limit = 22 if action == 'work' else 8
                    for at in frames(Walk(name, action)):
                        self.assertGreater(lowest(at, key, edges), 2.7)
                        vertical = at(key)[1]-at(key, (0, -4, 0))[1]
                        self.assertGreater(vertical/4, cos(radians(limit)))
                        if index == 1:
                            high = 2*at('carried_net')[1]-lowest(at, 'carried_net', fan)
                            for x in (-1.877, 1.877):
                                self.assertGreater(at('head', (x, 3.228, -3.43))[1]-high, .5)

    def test_balance_pans_hang_level_as_the_beam_tips_both_ways(self):
        name = 'city_fishmonger_2'
        for action in ACTIONS:
            with self.subTest(action=action):
                heights = []
                for at in frames(Walk(name, action)):
                    for key in ('balance_0', 'balance_2'):
                        vertical = at(key)[1]-at(key, (0, -2.727, 0))[1]
                        self.assertGreater(vertical/2.727, cos(radians(5)))
                    heights.append(at('balance_2')[1]-at('balance_0')[1])
                if action == 'work':
                    self.assertGreater(max(heights), 1.65)
                    self.assertLess(min(heights), -1.4)
                else:
                    self.assertLess(max(map(abs, heights)), .05)

    def test_diver_carries_lamp_on_left_and_reacts_to_a_snapping_crab(self):
        name = 'city_fishmonger_3'
        bones = model(name)
        self.assertEqual(bones['bait']['parent'], 'carried_net')
        self.assertEqual(bones['carried_net']['parent'], 'grip_left')
        self.assertEqual(bones['cod']['parent'], 'grip_right')
        tips = {key: cube_point(bones[key], bones[key]['cubes'][2], .5, 1, .5)
                for key in ('claw0', 'claw2')}
        clip = Walk(name, 'work')
        before, snap, flinch, recovery = [clip.at(t) for t in (.46, .51, .54, .71)]
        width = dist(*(snap(key, p) for key, p in tips.items()))
        self.assertLess(width, 5)
        self.assertGreater(dist(*(flinch(key, p) for key, p in tips.items())), 12)
        recoil = dist(flinch('cod'), flinch('head'))
        self.assertGreater(recoil-dist(before('cod'), before('head')), 1.65)
        self.assertGreater(recoil-dist(recovery('cod'), recovery('head')), 1.65)
