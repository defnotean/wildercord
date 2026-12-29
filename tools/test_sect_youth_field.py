"""Check the seven field pupils against the installed school templates."""
from math import dist, hypot, sqrt
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform
else:
    from test_sect_court_silk import CourtPose, ROOT, actions, bottom, corners, model, transform


ZERO = (0, 0, 0)
ROLES = ('copyist', 'orchard', 'sprinter', 'votary', 'wanderer', 'angler', 'reader')
TOOLS = ('kit_roll', 'kit_basket', 'kit_waster', None, 'kit_waster', 'kit_catch', 'kit_ledger')


def edge(bones, key):
    return tuple(corners(bones[key], bones[key]['pivot']))


class FieldTest(TestCase):
    def test_all_houses_keep_fitted_arms_and_distinct_hair(self):
        textures = ROOT / 'textures/entity/folk'
        heads = set()
        for role, width in zip(ROLES, (3.38, 4.07, 2.75, 3.962, 3.99, 2.74, 3.49)):
            with self.subTest(role=role):
                bones = model(role)
                forms = [key[5:] for key in actions(role) if key.startswith('form_')]
                self.assertEqual(16, len(forms))
                skins = set()
                for house in forms:
                    suffix = '' if house == 'ember' else '_' + house
                    skins.add((textures / f'{role}{suffix}.png').read_bytes())
                self.assertEqual(16, len(skins))
                heads.add(edge(bones, 'head'))
                for side in ('left', 'right'):
                    x, y, z = zip(*edge(bones, 'arm_'+side))
                    limit = 4.91 if role == 'votary' and side == 'left' else width
                    self.assertLess(max(x)-min(x), limit)
                    self.assertLess(max(z)-min(z), limit)
                    self.assertGreater(max(y)-min(y), 5.6)
        self.assertEqual(len(ROLES), len(heads))

    def test_hand_sockets_keep_gear_and_real_steel(self):
        for role, tool in zip(ROLES, TOOLS):
            bones = model(role)
            self.assertEqual('grip_right', bones['kit_steel']['parent'])
            hand = 'left' if role == 'angler' else 'right'
            if tool:
                self.assertEqual('grip_'+hand, bones[tool]['parent'])
            for name, clip in actions(role).items():
                pose = CourtPose(bones, clip)
                for n in range(11):
                    at = pose.at(n/10)
                    for side in ('left', 'right'):
                        self.assertLess(dist(at('grip_'+side), at('hand_'+side)), .001, (role, name, n))
                    if name.startswith('form_'):
                        self.assertLess(dist(at('kit_steel'), at('hand_right')), .001)
                    if name == 'at_ease' and tool:
                        self.assertLess(dist(at(tool), at('hand_'+hand)), .001)

    def test_free_hand_follows_the_roll_basket_and_ledger(self):
        for role, tool, station in (
                ('copyist', 'kit_roll', (-.803, 1.664, .093)),
                ('orchard', 'kit_basket', (-7.541, -.32, 1.289)),
                ('reader', 'kit_ledger', (-1.49, .413, 3.797))):
            bones = model(role)
            pose = CourtPose(bones, actions(role)['at_ease'])
            for n in range(49):
                at = pose.at(n/48)
                self.assertLess(dist(at(tool, station), at('hand_left')), .204, (role, n))
                if role == 'copyist':
                    # Cross section of the paper through the second hand.
                    local = transform(at, tool, ZERO)
                    radii = []
                    for v in edge(bones, 'hand_left'):
                        x, y, z = local(at('hand_left', v))
                        if .66 < y < 2.74:
                            radii.append(hypot(x, z-.733))
                    self.assertLess(min(radii), .97)
                    self.assertGreater(max(radii), 1.319)

    def test_basket_scroll_and_register_stay_clear_of_aprons(self):
        for role, kit, limit in (('copyist', 'kit_roll', -3.24),
                                 ('orchard', 'kit_basket', -3.87),
                                 ('reader', 'kit_ledger', -3.69)):
            bones = model(role)
            tool = edge(bones, kit)
            pose = CourtPose(bones, actions(role)['at_ease'])
            for j in range(33):
                at = pose.at(j/32)
                local = transform(at, 'body', bones['body']['pivot'])
                band = [z for x, y, z in (local(at(kit, v)) for v in tool)
                        if abs(x) < 2.6 and y > 13]
                self.assertTrue(band, (role, j))
                self.assertLess(max(band), limit, (role, j))

    def test_hands_sandwich_the_closed_register_without_piercing_a_cover(self):
        bones = model('reader')
        book = edge(bones, 'kit_ledger')
        bounds = [(min(axis), max(axis)) for axis in zip(*book)]
        pose = CourtPose(bones, actions('reader')['at_ease'])
        parts = {k: edge(bones, k) for k in ('hand_right', 'hand_left',
                                             'fore_right', 'fore_left', 'silk_left', 'silk_right')}
        for j in range(49):
            at = pose.at(j/48)
            local = transform(at, 'kit_ledger', ZERO)
            for part, points in parts.items():
                # Each hand reaches its own board, on a different side.
                # The moving cuffs must stay clear of the hard edges too.
                v = [local(at(part, q)) for q in points]
                depth = max(min(min(x-lo, hi-x) for x, (lo, hi) in zip(p, bounds)) for p in v)
                self.assertLessEqual(depth, 0, (j, part))
                if part.startswith('hand_'):
                    self.assertGreater(depth, -.14, (j, part))
                if part == 'hand_right':
                    self.assertLessEqual(max(p[2] for p in v), bounds[2][0])
                if part == 'hand_left':
                    self.assertGreaterEqual(min(p[2] for p in v), bounds[2][1])

    def test_garments_clear_the_floor_in_the_forms_and_under_their_own_weight(self):
        for role, parts in (
                ('sprinter', ('hem', 'leg_right', 'leg_left')),
                ('reader', ('hem', 'lap_panel', 'lap_gusset', 'cape', 'silk_left', 'silk_right')),
                ('wanderer', ('west_wind',))):
            bones = model(role)
            points = {part: edge(bones, part) for part in parts}
            for name, clip in actions(role).items():
                if name == 'sleep':
                    continue
                pose = CourtPose(bones, clip)
                for n in range(49):
                    at = pose.at(n/48)
                    for part, edge_points in points.items():
                        self.assertGreater(bottom(at, part, edge_points), .026, (role, name, part, n))
                    if role == 'reader' and name.startswith('form_'):
                        self.assertLess(dist(at('cape', (0, -5.88, -2.27)), at('hem')), .08, (name, n))

    def test_angler_keeps_their_knot_below_the_moving_canopy(self):
        bones = model('angler')
        # Recover the actual cone axis from the round of rim pegs.
        # Its angles and mounting point can change independently.
        canopy = bones['parasol']
        peg = [tuple(a-b for a, b in zip(cube['pivot'], canopy['pivot']))
               for cube in canopy['cubes'] if cube['size'] == [.247, .678, .257]]
        self.assertEqual(len(peg), 24)
        center = tuple(sum(row)/len(row) for row in zip(*peg))
        depth = dist(ZERO, center)
        radius = dist(peg[0], center)
        slope = depth/radius
        self.assertGreater(radius, 8)
        hair = {part: edge(bones, part) for part in ('head', 'fine_locks')}
        for name, clip in actions('angler').items():
            if name == 'sleep':
                continue
            pose = CourtPose(bones, clip)
            for n in range(17):
                at = pose.at(n/16)
                for part, points in hair.items():
                    local = transform(at, part, ZERO)
                    a, b, c = local(at('parasol'))
                    x, y, z = local(at('parasol', center))
                    u, v, w = (x-a)/depth, (y-b)/depth, (z-c)/depth
                    for x, y, z in points:
                        x, y, z = x-a, y-b, z-c
                        h = u*x + v*y + w*z
                        r = sqrt(max(0, x*x+y*y+z*z-h*h))
                        if r < radius+.31:
                            self.assertGreater(h-slope*r, .49, (name, part, n))
