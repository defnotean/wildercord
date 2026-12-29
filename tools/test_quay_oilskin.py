"""Check the dockhand's weather gear against the saved daytime look."""

from unittest import TestCase
from PIL import Image

if __package__:
    from . import test_folk_street as street
    from .test_folk_walk import Walk
    from .test_civic_portraits import ACTIONS, frames, lowest, rounded_edges
else:
    import test_folk_street as street
    from test_folk_walk import Walk
    from test_civic_portraits import ACTIONS, frames, lowest, rounded_edges


DRY = 'city_fishmonger'
WET = DRY + '_rain'


def shape(cube):
    return {key: value for key, value in cube.items() if key != 'uv'}


def colors(sheet, cubes):
    # Compare each face and all four dye choices. The extra panels
    # may move a tile to a different address within the atlas.
    for cube in cubes:
        for tile in cube['uv'].values():
            x, y = tile['uv']
            w, h = tile['uv_size']
            dye = tile.get('wildercord_dye')
            yield dye, w, h
            for i in range(4 if dye is not None else 1):
                for u in range(w):
                    for v in range(h):
                        yield sheet.getpixel((x+u, y+v+i*(sheet.height//4)))


class QuayOilskinTest(TestCase):
    def test_identity_catch_and_every_action_survive_changing_clothes(self):
        dry, wet = street.model(DRY), street.model(WET)
        self.assertEqual(dry.keys(), wet.keys())
        self.assertEqual(street.actions(DRY), street.actions(WET))
        for name in dry:
            self.assertEqual(dry[name].get('parent'), wet[name].get('parent'))
            if name != 'creel':
                self.assertEqual(dry[name]['pivot'], wet[name]['pivot'])
        textures = street.ROOT / 'textures/entity/folk'
        with Image.open(textures/(DRY+'.png')) as a, Image.open(textures/(WET+'.png')) as b:
            for part in ('head', 'fine_face', 'fine_locks', 'still_eyes', 'mouth',
                         'blink', 'cod', 'carried_net', 'grip_left', 'grip_right'):
                with self.subTest(part=part):
                    left, right = dry[part]['cubes'], wet[part]['cubes']
                    if part == 'head':
                        # The widest panel marks the beginning of the rain hat.
                        hat = next(i for i, box in enumerate(right) if box['size'][0] > 13)
                        self.assertGreater(hat, 20)
                        left, right = left[:hat], right[:hat]
                    self.assertEqual(list(map(shape, left)), list(map(shape, right)))
                    self.assertEqual(list(colors(a, left)), list(colors(b, right)))

    def test_opening_creel_clears_brim_even_during_a_bow(self):
        wet = street.model(WET)
        head = wet['head']
        brim = {**head, 'cubes': [cube for cube in head['cubes'] if cube['size'][0] > 11]}
        rim = list(rounded_edges(brim))
        upside_down = [(-x, -y, -z) for x, y, z in rounded_edges(wet['creel'])]
        for action in ACTIONS:
            with self.subTest(action=action):
                for at in frames(Walk(WET, action)):
                    lid = 2*at('creel')[1]-lowest(at, 'creel', upside_down)
                    self.assertGreater(lowest(at, 'head', rim)-lid, .5)
