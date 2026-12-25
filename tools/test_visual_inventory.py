"""Compare checked-in art with the roster and the coordinate systems used by the model builders."""
import json
import re
import unittest

from PIL import Image
import generate_assets as g
from inscription_art import drawings, marks_for
from regalia_art import RIGS, PALETTES


class VisualInventoryTests(unittest.TestCase):
    def test_all_rune_masks_are_unique_and_visible(self):
        paths = drawings()
        self.assertEqual(set(paths), {r['path'] for r in g.read_runes()})
        seen = set()
        for name, strokes in paths.items():
            combined = set()
            for i, part in enumerate(marks_for(strokes, name in g.FUSED)):
                self.assertTrue(part, name)
                suffix = 'mark2' if i else 'mark'
                with Image.open(g.ASSETS / f'textures/particle/circle/{name}_{suffix}.png') as image:
                    pixels = {(x, y) for x in range(16) for y in range(16) if image.getpixel((x,y))[3]}
                self.assertEqual(pixels, part, name)
                combined.update(part)
            self.assertNotIn(frozenset(combined), seen, name)
            seen.add(frozenset(combined))

    def test_sprites_never_cross_frame_boundaries(self):
        for path in (g.ASSETS / 'textures/item').rglob('*.png'):
            with Image.open(path) as image:
                self.assertEqual(image.width, 32, path)
                self.assertEqual(image.height % image.width, 0, path)
                self.assertEqual(path.with_suffix('.png.mcmeta').exists(), image.height>image.width, path)
                for y in range(0,image.height,image.width):
                    self.assertIsNotNone(image.crop((0,y,image.width,y+image.width)).getbbox(), path)

    def test_model_swatch_and_uv(self):
        for name in PALETTES:
            if name == 'rootcoil_serpent/skin':
                continue
            with Image.open(g.ASSETS / ('textures/entity/'+name+'.png')) as image:
                v = 20 if name=='gravekeeper' else image.height-12
                swatch = image.crop((image.width-20,v,image.width,v+12))
                self.assertEqual(swatch.getchannel('A').getextrema(),(255,255),name)
        for name in RIGS:
            model = json.loads((g.ASSETS / ('models/entity/'+name+'.geo.json')).read_text())
            geo = model['minecraft:geometry'][0]
            lit = 0
            for bone in geo['bones']:
                for cube in bone.get('cubes',[]):
                    for face in cube['uv'].values():
                        if face['uv'] == [244,240]:
                            lit+=1
                        for axis in range(2):
                            start = face['uv'][axis]
                            end = start+face['uv_size'][axis]
                            self.assertTrue(0 <= min(start,end) <= max(start,end) <= 256, name)
            self.assertGreaterEqual(lit,12,name)

    def test_world_pieces_have_a_design(self):
        root = g.ROOT / 'src/main/java/dev/wildercord/world'
        pieces = {p.stem for p in root.rglob('*Piece.java') if 'void postProcess(' in p.read_text(encoding='utf8')}
        designs = re.findall(r'"(\w+Piece)"', (root/'ArchitecturalDetail.java').read_text(encoding='utf8'))
        self.assertCountEqual(pieces, designs + ['OathholdAnchorPiece','OathholdSectorPiece'])
        self.assertIn('ArchitecturalDetail.inlay', (root/'sites/oathhold/OathholdCanvas.java').read_text(encoding='utf8'))

