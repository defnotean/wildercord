"""Read the shipped trade rigs, including all nine coastal households."""
import json
from math import dist, isfinite
from unittest import TestCase

if __package__:
    from .test_oath_steps import ROOT, ZERO, pose, sample
else:
    from test_oath_steps import ROOT, ZERO, pose, sample


# work duration, and the attachment which must travel with its wearer
WAYHOUSES = {
    'cook': (3.06, 'egg', 'grip_left'),
    'stablemaster': (4.02, 'reins', 'grip_left'),
    'emissary': (5.4, 'hatband', 'scholar_cap'),
    'caravaneer': (5.15, 'lit_lamp', 'lamp'),
    'reedkeeper': (5.35, 'bob', 'grip_right'),
    'cairnkeeper': (5.7, 'lid', 'dial'),
    'kilnkeeper': (3.8, 'lit_coal', 'grip_left'),
    'belowkeeper': (6.42, 'lit_wisp', 'head')
}
COAST = {
    'tea_master': (5.14, 'bowl', 'body'),
    'maiden': (4.75, 'shide0', 'grip_right'),
    'swordsmith': (3.87, 'grip_left', 'fore_left'),
    'lantern_maker': (4.19, 'lit_paper', 'lamp'),
    'hostess': (4.14, 'drape_left', 'fore_left'),
    'koi_fisher': (5.91, 'koi', 'grip_right'),
    'pearl_jeweler': (5.68, 'lit_orb', 'grip_left'),
    'abyssal_cartographer': (6.11, 'bell', 'head'),
    'kelp_alchemist': (5.27, 'lit_bottle', 'grip_left')
}


def outfits():
    for role, data in {**WAYHOUSES, **COAST}.items():
        for suffix in ('', '_1', '_2') if role in COAST else ('',):
            yield role+suffix, data


def read(name):
    model = ROOT / f'models/entity/folk/{name}.geo.json'
    animation = ROOT / f'animations/entity/folk/{name}.animation.json'
    geo, = json.loads(model.read_bytes())['minecraft:geometry']
    book = json.loads(animation.read_bytes())['animations']
    return ({part['name']: part for part in geo['bones']},
            {key.removeprefix(f'animation.{name}.'): clip for key, clip in book.items()})


def placed(parts, clip, fraction, joint, offset=ZERO):
    time = fraction * clip['animation_length']
    point = [u+v for u, v in zip(parts[joint]['pivot'], offset)]
    while joint:
        track = clip['bones'].get(joint, {})
        point = pose(point, parts[joint]['pivot'], sample(track, 'position', time),
                     sample(track, 'rotation', time))
        joint = parts[joint].get('parent')
    return point


class FolkOutfitsTest(TestCase):
    def test_work_ownership_and_variants(self):
        silhouettes, textures = set(), set()
        for name, (duration, prop, parent) in outfits():
            with self.subTest(outfit=name):
                parts, book = read(name)
                self.assertEqual(set(book), {'idle', 'walk', 'greet', 'talk', 'work'})
                self.assertEqual(book['work']['animation_length'], duration)
                self.assertEqual(parts[prop]['parent'], parent)
                self.assertTrue(parts[prop]['cubes'])
                for key in ('head', 'body', 'arm_left', 'fore_right', 'shin_left', 'foot_right'):
                    self.assertTrue(any('wildercord_sections' in c for c in parts[key]['cubes']), key)
                for clip in book.values():
                    self.assertLessEqual(set(clip['bones']), set(parts))
                    for channels in clip['bones'].values():
                        for frames in channels.values():
                            self.assertTrue(all(isfinite(x) for v in frames.values() for x in v))
                shape = [[(c['origin'], c['size']) for c in b['cubes']] for b in parts.values()]
                silhouettes.add(json.dumps(shape))
                textures.add((ROOT / f'textures/entity/folk/{name}.png').read_bytes())
        self.assertEqual(len(silhouettes), len(list(outfits())))
        self.assertEqual(len(textures), len(silhouettes))

    def test_each_stride_has_a_planted_sole(self):
        for name, _ in outfits():
            parts, book = read(name)
            walk = book['walk']
            with self.subTest(outfit=name):
                steps = {}
                for side in ('left', 'right'):
                    ankle = 'foot_' + side
                    self.assertEqual(parts[ankle]['parent'], 'shin_' + side)
                    sole = (0, -parts[ankle]['pivot'][1], 0)
                    steps[side] = [placed(parts, walk, j/24, ankle, sole)[1] for j in range(25)]
                    # Long skirts use smaller, quieter steps.
                    self.assertGreater(max(steps[side]), .85)
                for left, right in zip(steps['left'], steps['right']):
                    self.assertLess(abs(min(left, right)), .09)

    def test_frying_pan_and_egg(self):
        parts, book = read('cook')
        work = book['work']
        for t in (0, .28, .44, .62, 1):
            pan = placed(parts, work, t, 'grip_left', (-3.384, 5.241, -5.638))
            height = dist(pan, placed(parts, work, t, 'egg'))
            if t == .44:
                self.assertGreater(height, 10)
            else:
                self.assertLess(height, .01)

    def test_stablemaster_checks_the_bridle(self):
        parts, book = read('stablemaster')
        for t in (.31, .385, .46):
            fitting = placed(parts, book['work'], t, 'reins', (1.153, -4.966, -.757))
            hand = placed(parts, book['work'], t, 'grip_right')
            self.assertLess(dist(fitting, hand), .8)

    def test_cartographer_sights_through_the_small_lens(self):
        for suffix in ('', '_1', '_2'):
            parts, book = read('abyssal_cartographer' + suffix)
            for t in (.319, .558):
                eye = placed(parts, book['work'], t, 'head', (1.58, 3.53, -3.74))
                glass = placed(parts, book['work'], t, 'grip_right', (0, 0, 3.83))
                self.assertLess(dist(eye, glass), .56)
