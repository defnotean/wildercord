"""Measure the visible painted hems and the hanging tools of the quay."""

from unittest import TestCase

from PIL import Image

if __package__:
    from . import test_folk_street as street
    from .test_civic_carry import vertices
    from .test_civic_fit import gap
    from .test_civic_portraits import ACTIONS, frames
    from .test_folk_walk import Walk
else:
    import test_folk_street as street
    from test_civic_carry import vertices
    from test_civic_fit import gap
    from test_civic_portraits import ACTIONS, frames
    from test_folk_walk import Walk


class StreetQuayTest(TestCase):
    def test_the_fan_the_inner_pan_and_the_lamp_clear_their_coats(self):
        _, fan, pilot, diver = street.cuts('fishmonger')
        for name, piece, axis in ((fan, 'carried_net', (0, .25, -1)),
                                  (pilot, 'balance_0', (.875, .375, -1)),
                                  (diver, 'bait', (-1, .375, -.3125))):
            parts = vertices(street.model(name), 'hem', piece)
            for action in ACTIONS:
                with self.subTest(name=name, action=action):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'hem', axis, 'hem', piece, parts), .04)

    def test_the_painted_crests_sit_below_the_sash_on_the_stall(self):
        # Read the pale thread from the actual atlas. The y coordinate of
        # the first stitch is measured on the cloth, independent of UV size.
        directory = street.ROOT / 'textures/entity/folk'
        crests = []
        for name in street.cuts('fishmonger')[1:]:
            rig = street.model(name)
            cloth = rig['hem']['cubes'][-1]
            panel = cloth['uv']['north']
            x, y = panel['uv']
            width, height = panel['uv_size']
            with Image.open(directory / (name+'.png')) as atlas:
                marks = [(i, j) for j in range(height) for i in range(width)
                         if atlas.getpixel((x+i, y+j))[0] > 220]
            with self.subTest(name=name):
                self.assertGreater(len(marks), 90)
                self.assertLess(len(marks), width*height*.31)
                first = min(j for _, j in marks)
                tips = [i for i, j in marks if j == first]
                crests.append((min(tips)/width, max(tips)/width))
                top = cloth['origin'][1] + cloth['size'][1]*(1-first/height)
                points = vertices(rig, 'fine_trim')
                points['hem'] = ((0, top-rig['hem']['pivot'][1], 0),)
                for action in ('idle', 'work', 'greet', 'talk'):
                    for at in frames(Walk(name, action)):
                        self.assertGreater(gap(at, 'hem', (0, 1, 0), 'hem',
                                               'fine_trim', points), .15)
        # Left breaker, gilt corner on the captain's right, two open claws.
        wave, corner, crab = crests
        self.assertLess(wave[1], .48)
        self.assertGreater(corner[0], .64)
        self.assertLess(crab[0], .31)
        self.assertGreater(crab[1], .66)
