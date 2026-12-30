"""Measure the actual exported street rigs between animation keys.

The generator writes local Z-Y-X rotations and sometimes a displacement.
Walk the parent chain, including the trunk and root, before comparing a
wrist to a load or the end of a staff to the ground.
"""
import json
from math import dist
from unittest import TestCase

if __package__:
    from .test_oath_steps import ROOT, pose, sample
else:
    from test_oath_steps import ROOT, pose, sample


def model(name):
    path = ROOT / 'models/entity/folk' / (name + '.geo.json')
    bones = json.loads(path.read_bytes())['minecraft:geometry'][0]['bones']
    return {bone['name']: bone for bone in bones}


def actions(name):
    path = ROOT / 'animations/entity/folk' / (name + '.animation.json')
    clips = json.loads(path.read_bytes())['animations']
    return {k.rsplit('.', 1)[1]: v for k, v in clips.items()}


def world_point(parts, clip, joint, second, offset=(0, 0, 0)):
    p = [a+b for a, b in zip(parts[joint]['pivot'], offset)]
    while joint:
        part = parts[joint]
        track = clip['bones'].get(joint, {})
        p = pose(p, part['pivot'], sample(track, 'position', second), sample(track, 'rotation', second))
        joint = part.get('parent')
    return p


def cuts(role):
    return ['city_' + role + suffix for suffix in ('', '_1', '_2', '_3')]


def frames(clip):
    # Sample between keys too. Two upright key poses alone would not
    # detect a wrist spinning through the wrong half-turn between them.
    length = clip['animation_length']
    for index in range(74):
        yield length * index / 73


# New cuts have narrower hip sockets. Both the server-authored mesh
# and the client foot solver use the actual socket of that employee.
OUTFITS={
    'city_townsfolk_chime_1':.686, 'city_townsfolk_striker_2':.722,
    'city_sweeper_satchel_1':.704, 'city_sweeper_brush_2':.713
}


class StreetRigTest(TestCase):
    def test_workshop_eyes_blink_and_sleep_at_the_scale_of_the_jaw(self):
        for name,span in OUTFITS.items():
            with self.subTest(name=name):
                role,_,cut=name.rsplit('_',2)
                ordinary=model(role+'_'+cut)
                bones=model(name)
                base=ordinary['head']['pivot']
                self.assertEqual(base,bones['head']['pivot'])
                for part in ('mouth','blink','fine_face','still_eyes','fine_locks'):
                    wanted=[a+.539*(b-a) for a,b in zip(base,ordinary[part]['pivot'])]
                    self.assertLess(dist(wanted,bones[part]['pivot']),.0002,part)
                self.assertLess(abs(bones['arm_right']['pivot'][0]
                    -ordinary['arm_right']['pivot'][0]*span),.0002)
                blink=actions(name)['sleep']['bones']['blink']
                self.assertLess(dist(sample(blink,'position',0),(0,-1.3*.539,-1.13*.539)),.0002)

    def test_jaw_hinge_at_cheek_seam_and_two_separate_brows(self):
        for path in (ROOT / 'models/entity/folk').glob('city_*.geo.json'):
            name = path.name.removesuffix('.geo.json')
            with self.subTest(name=name):
                bones = model(name)
                jaw = bones['speaking_jaw']
                self.assertEqual('head', jaw['parent'])
                highest = max(c['origin'][1] + c['size'][1] for c in jaw['cubes'])
                self.assertAlmostEqual(jaw['pivot'][1], highest, delta=.00021)
                for side in ('left', 'right'):
                    brow = bones['brow_' + side]
                    self.assertEqual('fine_face', brow['parent'])
                    self.assertEqual(2, len(brow['cubes']))

    def test_one_short_end_and_a_swinging_scarf_below_the_chin(self):
        name = 'city_sweeper'
        parts = model(name)
        self.assertEqual('body', parts['neckerchief']['parent'])
        self.assertEqual(5, len(parts['neckerchief']['cubes']))
        self.assertTrue(all('neckerchief' not in model(cut) for cut in cuts('sweeper')[1:]))
        clips = actions(name)
        for title in ('walk', 'idle', 'work', 'talk', 'study', 'greet'):
            with self.subTest(action=title):
                clip = clips[title]
                swing = []
                for t in frames(clip):
                    def at(bone, point):
                        offset = tuple(x-a for x, a in zip(point, parts[bone]['pivot']))
                        return world_point(parts, clip, bone, t, offset)
                    knot = parts['neckerchief']['pivot']
                    self.assertLess(dist(at('body', knot), at('neckerchief', knot)), .0001)
                    tip = (-1.407, 19.441, -3.858)
                    swing.append(dist(at('body', tip), at('neckerchief', tip)))
                    chin = at('speaking_jaw', (0, 25.121, -3.284))
                    self.assertGreater(dist(chin, at('body', (-.441, 23.017, -3.384))), .96)
                self.assertGreater(max(swing), .19)
                self.assertLess(max(swing), .71)

    def test_eyes_travel_beneath_the_lids_with_a_stationary_white(self):
        tracks = 0
        for path in (ROOT / 'models/entity/folk').glob('city_*.geo.json'):
            name = path.name.removesuffix('.geo.json')
            with self.subTest(name=name):
                bones = model(name)
                track = bones.get('iris_track')
                white = bones['still_eyes']
                if track is None:
                    # Two creased eyes, no iris to move.
                    self.assertEqual(8, len(white['cubes']))
                    continue
                tracks += 1
                self.assertEqual('still_eyes', track['parent'])
                self.assertEqual(white['pivot'], track['pivot'])
                self.assertIn(len(track['cubes']), (3, 6))
                self.assertIn(len(white['cubes']), (2, 4, 5))
                for part in track['cubes']:
                    self.assertLess(part['origin'][2], 0)
        self.assertGreaterEqual(tracks, 94)

    def test_each_cut_has_the_same_joint_chain_as_the_contact_solver(self):
        files = sorted((ROOT / 'models/entity/folk').glob('city_*.geo.json'))
        self.assertGreaterEqual(len(files), 64)
        for path in files:
            name = path.name.removesuffix('.geo.json')
            with self.subTest(name=name):
                bones = model(name)
                self.assertEqual(bones['body']['pivot'], [0, 14.18, 0])
                self.assertEqual(bones['head']['pivot'], [0, 25.19, 0])
                for sign, side in ((1, 'right'), (-1, 'left')):
                    sx = bones['arm_' + side]['pivot'][0]
                    self.assertGreater(sign*sx, 0)
                    self.assertEqual(bones['arm_' + side]['pivot'], [sx, 23.44, .12])
                    for prefix, parent, y, depth in (
                            ('fore', 'arm', 18.41, 0), ('grip', 'fore', 13.56, -.24),
                            ('static_fingers', 'fore', 13.56, -.24)):
                        joint = bones[prefix + '_' + side]
                        self.assertEqual(joint['parent'], parent + '_' + side)
                        self.assertEqual(joint['pivot'], [sx, y, depth])
                    for limb, y in (('leg', 14.54), ('shin', 7.19), ('foot', 1.46)):
                        self.assertEqual(bones[limb + '_' + side]['pivot'], [round(2.07*sign*OUTFITS.get(name,1),4), y, 0])
                masks = {face['wildercord_dye'] for joint in bones.values() for box in joint['cubes']
                         for face in box['uv'].values() if 'wildercord_dye' in face}
                self.assertEqual(masks, {0, 2, 4, 6, 8})
                for clip in actions(name).values():
                    self.assertFalse(set(clip['bones']).difference(bones))

    def test_two_hands_stay_on_the_basket(self):
        for role, load, extent in (('baker', 'loaves', 5.761), ('townsfolk', 'apples', 5.561)):
            for name in cuts(role) + [s for s in OUTFITS if s.startswith('city_'+role+'_')]:
                bones = model(name)
                book = actions(name)
                for action in ('idle', 'walk', 'work', 'greet', 'talk'):
                    with self.subTest(name=name, action=action):
                        clip = book[action]
                        error = max(dist(world_point(bones, clip, joint, t),
                                         world_point(bones, clip, load, t, (x, 0, 0)))
                                    for joint, x in (('grip_right', extent), ('grip_left', -extent))
                                    for t in frames(clip))
                        self.assertLess(error, .025)

    def test_pole_foot_clearance(self):
        for role, joint, foot in (
                ('guild_master', 'grip_right', (0, -18.593, -.837)),
                ('watchman', 'grip_right', (0, -16.031, -1.12)),
                ('noble', 'grip_left', (0, -17.94, -.557))):
            for name in cuts(role):
                bones = model(name)
                book = actions(name)
                for action in ('idle', 'walk', 'work', 'greet', 'talk'):
                    with self.subTest(name=name, action=action):
                        clip = book[action]
                        y = [world_point(bones, clip, joint, t, foot)[1] for t in frames(clip)]
                        self.assertGreaterEqual(min(y), -.005)
                        self.assertLess(max(y), 1.94 if action == 'walk' else .25)

    def test_guard_grip_is_invariant_and_glove_is_separate(self):
        standard = None
        for name in cuts('watchman'):
            bones = model(name)
            self.assertEqual(bones['gauntlet_hold']['parent'], 'grip_right')
            grip = bones['grip_right']
            self.assertEqual(grip['pivot'], [5.31, 13.56, -.24])
            self.assertGreater(len(grip['cubes']), 16)
            for cube in grip['cubes']:
                cube.pop('uv')
            if standard is None:
                standard = grip
            self.assertEqual(standard, grip)

    def test_post_grip_changes_height_without_moving_the_glove_off_the_wrist(self):
        for name in cuts('watchman'):
            bones = model(name)
            book = actions(name)
            wrist = tuple(x-y for x,y in zip(bones['grip_right']['pivot'], bones['fore_right']['pivot']))
            for action in ('idle', 'walk', 'greet', 'talk', 'work'):
                clip = book[action]
                with self.subTest(name=name, action=action):
                    for t in frames(clip):
                        def at(joint, xyz=(0, 0, 0)):
                            return world_point(bones, clip, joint, t, xyz)
                        hand = at('gauntlet_hold', (0, 0, 1.12))
                        self.assertLess(dist(hand, at('fore_right', wrist)), .02)
                        amount = 0 if action == 'walk' else 5.721
                        self.assertLess(dist(hand, at('grip_right', (0, amount, 0))), .02)
                        if action == 'idle':
                            self.assertGreater(hand[1], 21.7)
                            self.assertGreater(dist(at('foot_left'), at('foot_right')), 11.75)

    def test_artisan_apron_clears_the_leading_knee(self):
        for name in cuts('artisan'):
            bones = model(name)
            book = actions(name)
            joint = 'work_apron'
            self.assertEqual(bones[joint]['parent'], 'fine_trim')
            panel = bones[joint]['cubes'][0]
            low, high = panel['wildercord_sections']
            # Compare in the moving plane of the apron, using its inner
            # surface at the centre of each ring, not the thicker tool pouch.
            slope = (high[1] - low[1] + (high[3] - low[3]) * .5) / panel['size'][1]
            _, y, z = bones[joint]['pivot']
            origin = (0, panel['origin'][1] - y,
                      panel['origin'][2] + panel['size'][2] * .5 + low[1] + low[3] * .5 - z)
            normal = (0, origin[1] - slope, origin[2] + 1)
            for action in ('idle', 'walk', 'work', 'repair'):
                with self.subTest(name=name, action=action):
                    clip = book[action]
                    for time in frames(clip):
                        start = world_point(bones, clip, joint, time, origin)
                        end = world_point(bones, clip, joint, time, normal)
                        for side in ('right', 'left'):
                            for limb, local in (('leg_', (0, -6.578, -1.533)),
                                                ('shin_', (0, -1.139, -1.41))):
                                knee = world_point(bones, clip, limb + side, time, local)
                                clearance = sum((k-a)*(b-a) for k, a, b in zip(knee, start, end))
                                self.assertGreater(clearance, .3, (side, time))

    def test_present_the_arena_with_the_open_hand(self):
        name = 'city_arena_promoter'
        parts = model(name)
        idle = actions(name)['idle']
        for t in frames(idle):
            palm = world_point(parts, idle, 'grip_right', t)
            tip = world_point(parts, idle, 'static_fingers_right', t, (0, -2.871, -.477))
            # Reach forwards as well as out, with fingertips lifted.
            self.assertGreater(palm[2] - tip[2], 1.9)
            self.assertGreater(tip[1] - palm[1], .94)
            self.assertGreater(tip[0] - palm[0], .89)

    def test_hammer_rest_keeps_the_off_hand_by_the_belt(self):
        name = 'city_blacksmith'
        parts = model(name)
        idle = actions(name)['idle']
        for t in frames(idle):
            hand = world_point(parts, idle, 'grip_left', t)
            waist = world_point(parts, idle, 'body', t, (-6.437, 1.437, -2.171))
            head = world_point(parts, idle, 'grip_right', t, (0, 8.437, -.997))
            self.assertLess(dist(hand, waist), 1.88)
            self.assertTrue(26.3 < head[1] < 28.4)

    def test_smith_swings_beside_the_head_and_returns_to_the_anvil(self):
        for name in cuts('blacksmith'):
            bones = model(name)
            clip = actions(name)['work']
            with self.subTest(name=name):
                def hammer(t):
                    return world_point(bones, clip, 'grip_right', t, (0, 8.437, -.997))

                for t in frames(clip):
                    x, y, _ = hammer(t)
                    face = world_point(bones, clip, 'head', t, (0, 3.23, -3.48))
                    if abs(y - face[1]) < 3.8:
                        self.assertGreater(x - face[0], 6.5)
                # Preserve the two original work beats and positions.
                for phase, target in ((.34, (9.598, 9.565, -14.174)), (.69, (9.961, 10.995, -14.831))):
                    self.assertLess(dist(hammer(clip['animation_length'] * phase), target), .15)

    def test_the_carpenter_follows_the_page_with_separate_hands(self):
        for rig in cuts('artisan'):
            parts=model(rig)
            clip=actions(rig)['rubbing']
            self.assertEqual(4.8,clip['animation_length'])
            def grip(side, t):
                return world_point(parts,clip,'grip_'+side,t)
            def span(t):
                return dist(grip('right',t),grip('left',t))
            for t in frames(clip):
                self.assertGreater(span(t),2.86,rig)
                self.assertLess(span(t),5.27,rig)
                self.assertGreater(grip('right',t)[1],grip('left',t)[1]+.29,rig)
                self.assertLess(grip('left',t)[2],-6.0,rig)
            for side in ('left','right'):
                self.assertLess(dist(grip(side,0),grip(side,4.8)),.06,rig)
            for t0,t1 in ((.05,.12),(.18,.24),(.295,.36),(.46,.537),(.606,.66)):
                self.assertGreater(grip('right',4.8*t1)[0]-grip('right',4.8*t0)[0],1.32,rig)
                self.assertLess(dist(grip('left',4.8*t0),grip('left',4.8*t1)),.3,rig)
