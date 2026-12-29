"""Check the fitted plates and the server's uncarved contact geometry."""
import json
from itertools import product
from unittest import TestCase

if __package__:
    from .test_oath_steps import ROOT, ZERO, pose, sample
else:
    from test_oath_steps import ROOT, ZERO, pose, sample


def bones(role):
    path = ROOT / f'models/entity/overhaul/oathbound_{role}.geo.json'
    model = json.loads(path.read_bytes())['minecraft:geometry'][0]
    return {b['name']: b for b in model['bones']}


def corners(box):
    origin, size = box['origin'], box['size']
    centre = box.get('pivot', [o + w/2 for o, w in zip(origin, size)])
    margin = box.get('inflate', 0)
    for p in product(*[(o-margin, o+w+margin) for o, w in zip(origin, size)]):
        yield pose(p, centre, ZERO, box.get('rotation', ZERO))


class OathArmourTest(TestCase):
    def test_contacts_match_cuboid_sampler(self):
        # OathSteel reads the actual rendered cuboids. Sectioned plates
        # would only register their envelopes, including empty corners.
        for role, extra in {
            'blade_champion': ('pommel',),
            'bastion': ('sword', 'board'),
            'banner_marshal': ('board',),
            'halberdier': ('sword', 'right_boot'),
        }.items():
            parts = bones(role)
            for name in ('edge', *extra):
                with self.subTest(role=role, contact=name):
                    cubes = parts[name]['cubes']
                    self.assertTrue(cubes)
                    self.assertFalse(any('wildercord_sections' in b for b in cubes))
            for name in ('mask', 'breast', 'left_arm', 'right_arm', 'left_greave', 'right_greave'):
                with self.subTest(role=role, plate=name):
                    self.assertTrue(any('wildercord_sections' in b for b in parts[name]['cubes']))

    def test_marshal_resting_blade_clears_floor(self):
        parts = bones('banner_marshal')
        path = ROOT / 'animations/entity/overhaul/oathbound_banner_marshal.animation.json'
        tracks = json.loads(path.read_bytes())['animations']['animation.oathbound_banner_marshal.idle']['bones']
        blade = [p for box in parts['edge']['cubes'] for p in corners(box)]
        self.assertTrue(tracks['sword']['rotation'])
        for stamp in tracks['sword']['rotation']:
            with self.subTest(second=stamp):
                points = blade
                joint = 'edge'
                while joint:
                    offset, rotation = (sample(tracks.get(joint, {}), key, float(stamp))
                                        for key in ('position', 'rotation'))
                    pivot = parts[joint]['pivot']
                    points = [pose(p, pivot, offset, rotation) for p in points]
                    joint = parts[joint].get('parent')
                self.assertGreater(min(y for _, y, _ in points), 0)
