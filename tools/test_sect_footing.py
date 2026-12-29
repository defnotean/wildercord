"""Sample seated poses, folded cloth and the descent to them.
All points are taken from the exported models, in model pixels."""
from math import dist
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model

ROLES = ('novice', 'copyist', 'orchard', 'sprinter', 'votary', 'runner', 'sleeper',
         'dancer', 'herbalist', 'wanderer', 'angler', 'reader', 'intermediate',
         'inner', 'ringer', 'sentinel', 'instructor', 'elder', 'archivist',
         'sweeper', 'gardener')
SIDES = ('left', 'right')
BOOTS = ('foot_left', 'foot_right')
LEGS = ('leg_left', 'leg_right', 'shin_left', 'shin_right') + BOOTS


def empty_hands(bones):
    # The steel knot, the elder's pearl and the catch are children of
    # stowed equipment. No rest transition should activate their tracks.
    hidden = set()
    for k, b in bones.items():
        if k.startswith('kit_') or b.get('parent') in hidden:
            hidden.add(k)
    return set(bones) - hidden


def outline(bones):
    for k in empty_hands(bones):
        b = bones[k]
        if b['cubes']:
            yield k, list(corners(b, b['pivot']))


class SchoolFootingTest(TestCase):
    def test_foot_plants_hold_through_breath_bow_and_low_hunt(self):
        lead = set()
        for i, role in enumerate(ROLES):
            bones, book = model(role), actions(role)
            shoes = {p: list(corners(bones[p], bones[p]['pivot'])) for p in BOOTS}
            for name in (('idle', 'greet', 'stalk') if i < 16 else ('idle', 'greet')):
                with self.subTest(role=role, clip=name):
                    c = CourtPose(bones, book[name])
                    first = c.at(0)
                    for mark in range(33):
                        at = c.at(mark / 32)
                        for part in BOOTS:
                            self.assertLess(dist(first(part), at(part)), .005)
                            self.assertLess(abs(bottom(at, part, shoes[part])), .005)
                            self.assertAlmostEqual(at(part)[1], at(part, (1, 0, 1))[1], delta=.003)
                    if name == 'stalk':
                        self.assertAlmostEqual(first('root')[1], -2, delta=.003)
                        self.assertGreater(first('foot_left')[2] - first('foot_right')[2], 7)
                        self.assertEqual(bones['kit_steel']['parent'], 'grip_right')
                    if name == 'idle' and i < 14:
                        lead.add(tuple(round(v, 2) for v in first('foot_right')))
        self.assertEqual(len(lead), 14)

    def test_there_is_a_leg_and_a_supported_knee_under_every_fold(self):
        for role in ROLES:
            bones, book = model(role), actions(role)
            edges = dict(outline(bones))
            for name in ('vigil', 'doze'):
                with self.subTest(role=role, clip=name):
                    pose = CourtPose(bones, book[name])
                    for frame in range(25):
                        at = pose.at(frame / 24)
                        for side in SIDES:
                            top, knee, heel = 'leg_'+side, 'shin_'+side, 'foot_'+side
                            self.assertAlmostEqual(dist(at(top), at(knee)), 7.35, delta=.004)
                            self.assertAlmostEqual(dist(at(knee), at(heel)), 5.73, delta=.004)
                            sole = bottom(at, heel, edges[heel])
                            self.assertLess(abs(sole), .055)
                            if name == 'vigil':
                                floor = min(bottom(at, p, edges[p]) for p in (top, knee))
                                self.assertAlmostEqual(floor, .058, delta=.012)
                                self.assertGreater(at(heel)[2] - at(knee)[2], 4.5)
                            else:
                                self.assertLess(at(heel)[2], -7)
                                self.assertGreater(at(knee)[1], at(heel)[1])
                            for p in (top, knee):
                                self.assertGreaterEqual(bottom(at, p, edges[p]), -.012)

    def test_entry_opens_and_closes_on_the_exact_authored_pose(self):
        for role in ROLES:
            bones, book = model(role), actions(role)
            for name, target in (('fold', 'vigil'), ('sit', 'doze')):
                with self.subTest(role=role, clip=name):
                    self.assertFalse(book[name]['loop'])
                    clip = CourtPose(bones, book[name])
                    self.assertAlmostEqual(clip.duration * 20, 12)
                    visible = empty_hands(bones)
                    self.assertLessEqual(set(clip.channels), visible)
                    for u, stop in ((0, 'idle'), (1, target)):
                        a, b = clip.at(u), CourtPose(bones, book[stop]).at(0)
                        for bone in visible:
                            for test in ((0, 0, 0), (.53, -2.811, 1.17)):
                                self.assertLess(dist(a(bone, test), b(bone, test)), .015,
                                                (name, u, bone))

    def test_no_floor_crossing_between_keys_or_when_played_backwards(self):
        for role in ROLES:
            bones, book = model(role), actions(role)
            outline_points = dict(outline(bones))
            for name in ('fold', 'sit'):
                with self.subTest(role=role, clip=name):
                    pose = CourtPose(bones, book[name])
                    for frame in range(97):
                        at = pose.at(frame / 96)
                        floor = min(bottom(at, p, outline_points[p]) for p in LEGS)
                        self.assertGreater(floor, -.023, frame)
                        self.assertLess(floor, .09, frame)
                        if frame % 4 == 0:
                            for p, points in outline_points.items():
                                self.assertGreater(bottom(at, p, points), -.04, (p, frame))

    def test_embroidery_can_move_independently_and_does_not_strand_the_cord(self):
        for role in ('dancer', 'herbalist', 'reader', 'archivist', 'inner', 'elder'):
            bones, book = model(role), actions(role)
            rims = dict(outline(bones))
            if role not in ('inner', 'elder'):
                for leaf in ('lap_panel', 'lap_gusset'):
                    self.assertEqual(bones[leaf]['parent'], 'hem')
                    self.assertEqual(bones[leaf]['pivot'], bones['hem']['pivot'])
            for name in ('idle', 'greet', 'vigil', 'doze'):
                with self.subTest(role=role, clip=name):
                    pose = CourtPose(bones, book[name])
                    for frame in range(33):
                        at = pose.at(frame / 32)
                        for p, points in rims.items():
                            self.assertGreater(bottom(at, p, points), -.035, (p, frame))
                        if role == 'inner':
                            strand = at('pendant', (-.397, -5.424, -.988))
                            self.assertLess(dist(strand, at('silk_knot')), .1)
                        if 'lap_panel' in bones and name in ('vigil', 'doze'):
                            trailing = at('hem', (0, -11, 0))
                            lead = at('lap_panel', (0, -11, 0))
                            self.assertGreater(trailing[2] - lead[2], 12)

    def test_angler_cord_falls_inward_and_keeps_clear_as_the_pole_tips(self):
        bones, book = model('angler'), actions('angler')
        tie = bones['dry_tie']
        self.assertEqual(tie['parent'], 'parasol')
        offset = tuple(x-y for x, y in zip(tie['pivot'], bones['parasol']['pivot']))
        rim = list(corners(tie, tie['pivot']))
        for name in ('sit', 'doze'):
            pose = CourtPose(bones, book[name])
            for frame in range(97):
                at = pose.at(frame / 96)
                self.assertLess(dist(at('parasol', offset), at('dry_tie')), .002)
                clearance = bottom(at, 'dry_tie', rim)
                self.assertGreater(clearance, .075, (name, frame))
                if name == 'doze':
                    self.assertLess(clearance, .77, frame)
                    self.assertLess(at('dry_tie', (0, -4, 0))[2], at('dry_tie')[2] - 1.5)
