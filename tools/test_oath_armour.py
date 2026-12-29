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

    def test_carried_steel_clears_floor(self):
        for role in ('blade_champion', 'bastion', 'banner_marshal', 'halberdier'):
            parts = bones(role)
            stem = 'oathbound_' + role
            path = ROOT / f'animations/entity/overhaul/{stem}.animation.json'
            clips = json.loads(path.read_bytes())['animations']
            for action in ('idle', 'walk'):
                tracks = clips[f'animation.{stem}.{action}']['bones']
                equipment = ['edge']
                if role in ('bastion', 'banner_marshal'):
                    equipment.append('board')
                for name in equipment:
                    metal = [p for box in parts[name]['cubes'] for p in corners(box)]
                    hand = parts[name]['parent']
                    times = set(tracks[hand]['rotation']) | set(tracks[hand]['position'])
                    for stamp in times:
                        with self.subTest(role=role, action=action, piece=name, second=stamp):
                            points = metal
                            joint = name
                            while joint:
                                bone = tracks.get(joint, {})
                                offset = sample(bone, 'position', float(stamp))
                                rotation = sample(bone, 'rotation', float(stamp))
                                pivot = parts[joint]['pivot']
                                points = [pose(p, pivot, offset, rotation) for p in points]
                                joint = parts[joint].get('parent')
                            self.assertGreater(min(y for _, y, _ in points), 0)
