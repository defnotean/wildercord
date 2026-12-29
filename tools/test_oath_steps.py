"""Check the exported plates, including any displacement above the knee."""
from math import cos, radians, sin, dist
import json
from pathlib import Path
from unittest import TestCase

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/wildercord'
ZERO = [0, 0, 0]


def pose(p, pivot, delta, rotation):
    x, y, z = (p[i] - pivot[i] for i in range(3))
    a, b, c = map(radians, rotation)
    y, z = y*cos(a)-z*sin(a), z*cos(a)+y*sin(a)
    x, z = x*cos(b)+z*sin(b), z*cos(b)-x*sin(b)
    x, y = x*cos(c)-y*sin(c), y*cos(c)+x*sin(c)
    return [t + h + v for t, h, v in zip((x, y, z), pivot, delta)]


def sample(track, name, second):
    keys = sorted((float(t), v) for t, v in track.get(name, {'0': ZERO}).items())
    if len(keys) == 1:
        return keys[0][1]
    for (t, p), (end, q) in zip(keys, keys[1:]):
        if second <= end:
            a = max(0, (second-t)/(end-t))
            return [x + (y-x)*a for x, y in zip(p, q)]
    return keys[-1][1]


def feet(parts, channel, second):
    for prefix in ('left_', 'right_'):
        boot = prefix + 'boot'
        origin = parts[boot]['pivot']
        points = [origin, [origin[0], origin[1]-2.18, origin[2]-3]]
        part = boot
        while part:
            shot = channel.get(part, {})
            pivot = parts[part]['pivot']
            offset = sample(shot, 'position', second)
            rotation = sample(shot, 'rotation', second)
            points = [pose(p, pivot, offset, rotation) for p in points]
            part = parts[part].get('parent')
        yield points


class OrderBootsTest(TestCase):
    def test_weight_on_the_floor(self):
        for role in ['bastion', 'blade_champion', 'halberdier', 'banner_marshal']:
            with self.subTest(role=role):
                name = 'oathbound_' + role
                path = ROOT / ('models/entity/overhaul/' + name + '.geo.json')
                model = json.loads(path.read_bytes())['minecraft:geometry'][0]
                parts = {bone['name']: bone for bone in model['bones']}
                path = ROOT / ('animations/entity/overhaul/' + name + '.animation.json')
                book = json.loads(path.read_bytes())['animations']
                for action in ['idle', 'walk']:
                    shot = book['animation.' + name + '.' + action]
                    frames = [list(feet(parts, shot['bones'], shot['animation_length']*t/96))
                              for t in range(97)]
                    for frame in frames:
                        self.assertLess(max(dist(f[0], g[0]) for f, g in zip(frames[0], frame))
                                        if action == 'idle' else 0, .17)
                        self.assertLess(abs(min(f[1][1] for f in frame)), .41)
                    if action == 'walk':
                        for leg in range(2):
                            self.assertGreater(max(f[leg][0][1] for f in frames), 4.7)
