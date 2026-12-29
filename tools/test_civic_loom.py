"""Check the exported eye shapes and textile surfaces of the civic portraits."""

from unittest import TestCase

from PIL import Image

if __package__:
    from . import test_folk_street as street
else:
    import test_folk_street as street


def colours(sheet, face):
    u, v = face['uv']
    width, height = face['uv_size']
    return {sheet.getpixel((u+x, v+y))[:3] for x in range(width) for y in range(height)}


class StreetLoomTest(TestCase):
    def test_smith_winks_on_the_hammer_side_only(self):
        # The eye on the raised side is a bent stroke. Keep the glint
        # in the open eye and both shapes on the replaceable joint.
        rig = street.model('city_blacksmith')
        sign = rig['grip_right']['pivot'][0]
        eyes = rig['still_eyes']['cubes']
        heights = [(box['origin'][0]*sign, box['size'][1]) for box in eyes]
        self.assertGreater(max(h for x, h in heights if x < 0), .8)
        self.assertLess(max(h for x, h in heights if x > 0), .45)
        self.assertEqual(rig['head']['name'], rig['still_eyes']['parent'])

    def test_the_summer_stripe_wraps_the_crown_above_the_fringe(self):
        root = street.ROOT / 'textures/entity/folk'
        for name in street.cuts('alchemist'):
            crown = street.model(name)['head']['cubes']
            with self.subTest(name=name), Image.open(root / (name+'.png')) as sheet:
                panels = [c for c in crown if c['uv']['north']['uv_size'] == [6, 5]
                          and c['uv']['north']['uv'] == c['uv']['up']['uv']]
                self.assertGreaterEqual(len(panels), 15)
                self.assertGreater(max(box['origin'][1]+box['size'][1] for box in panels), 34)
                ink = colours(sheet, panels[0]['uv']['north'])
                self.assertGreater(max(g for r, g, b in ink)-min(g for r, g, b in ink), 75)

    def test_staggered_wood_and_reed_survive_on_both_basket_surfaces(self):
        root = street.ROOT / 'textures/entity/folk'
        for trade, load in (('baker', 'loaves'), ('townsfolk', 'apples')):
            for name in street.cuts(trade):
                panels = street.model(name)[load]['cubes']
                with self.subTest(name=name), Image.open(root / (name+'.png')) as sheet:
                    rows = [box for box in panels if box['uv']['north']['uv_size'] == [5, 3]]
                    self.assertGreaterEqual(len(rows), 32)
                    self.assertGreater(len(colours(sheet, rows[0]['uv']['north'])), 3)
                    self.assertGreater(abs(rows[4]['origin'][0]-rows[12]['origin'][0]), .1)
                    rolled = [box for box in panels if box['uv']['north']['uv_size'] == [35, 4]]
                    self.assertEqual(len(rolled), 2)
                    self.assertGreater(len(colours(sheet, rolled[0]['uv']['north'])), 2)
