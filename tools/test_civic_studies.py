"""Check the civic evidence page without starting a game client."""

import json
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest import TestCase

from PIL import Image

if __package__:
    from . import civic_studies as report
else:
    import civic_studies as report


class CivicStudiesTest(TestCase):
    def test_original_art_is_framed_individually(self):
        self.assertEqual(20, len(report.STUDIES))
        self.assertEqual(20, len({s.key for s in report.STUDIES}))
        for index, study in enumerate(report.STUDIES):
            w, h = (1536, 1024) if index < 16 else (1774, 887)
            x, top, end, feet = study.frame
            self.assertTrue(0 <= x < end <= w and 0 <= top < feet <= h)
            height, y = report.layout(h, top, feet)
            self.assertAlmostEqual(y+top*height/h, 7, places=3)
            self.assertAlmostEqual(y+feet*height/h, 93, places=3)
        # Watch plume, tailor's curls and square scholar's cap all cross
        # the middle of the illustration.
        for i in (5, 7, 12):
            self.assertLess(report.STUDIES[i].frame[1], 512)

    def test_partial_sky_in_last_camera_and_fine_rain_do_not_move_the_crown(self):
        frame = Image.new('RGB', (320, 180), (110, 87, 82))
        frame.paste((134, 176, 255), (146, 0, 320, 90))
        frame.paste((150, 150, 150), (0, 90, 320, 180))
        frame.paste((220, 220, 215), (159, 0, 160, 75))
        frame.paste((47, 34, 35), (135, 27, 191, 164))
        self.assertEqual((27, 164), report.framing(frame)[:2])

    def test_watchwoman_is_framed_from_her_blade_tip_even_among_neighbours(self):
        im = Image.new('RGB', (320, 180), (110, 87, 82))
        im.paste((146, 185, 255), (228, 0, 320, 15))
        im.paste((149, 147, 143), (0, 99, 320, 180))
        im.paste((34, 40, 64), (122, 32, 194, 156))
        im.paste((39, 44, 69), (114, 63, 131, 68))
        im.paste((44, 50, 74), (111, 15, 118, 151))
        im.paste((51, 48, 96), (221, 8, 275, 144))
        top, bottom, _, mid = report.framing(im)
        self.assertEqual((15, 156), (top, bottom))
        self.assertTrue(46 < mid < 49)

    def test_normal_foreground_colour_is_preserved_even_under_a_sloping_wall(self):
        im = Image.new('RGB', (320, 180), (110, 87, 82))
        for x in range(185):
            im.paste((151, 181, 255), (x, 0, x+1, 39-x//5))
        im.paste((149, 147, 143), (0, 99, 320, 180))
        im.paste((52, 56, 78), (124, 36, 194, 166))
        self.assertEqual((36, 166), report.framing(im)[:2])

    def test_notes_cannot_silently_transfer_to_later_shots(self):
        with TemporaryDirectory() as folder:
            note = Path(folder) / 'review.json'
            payload = dict(head='01234567', notes={'baker': 'Compare the upper sleeve.'})
            note.write_text(json.dumps(payload), encoding='utf-8')
            self.assertEqual(payload['notes'], report.read_review(note, '01234567'))
            with self.assertRaises(ValueError):
                report.read_review(note, 'a7654321')

    def test_chosen_camera_must_be_present_on_the_reviewed_build(self):
        with TemporaryDirectory() as folder:
            note = Path(folder) / 'review.json'
            actor = report.STUDIES[0]
            selected = {}
            cameras = ('At rest', 'Reverse')
            self.assertEqual('At rest', report.select_angle(actor, cameras, selected))
            payload = dict(head='01234567', notes={}, angles={actor.key: 'Reverse'})
            note.write_text(json.dumps(payload), encoding='utf-8')
            report.read_review(note, '01234567', selected)
            self.assertEqual('Reverse', report.select_angle(actor, cameras, selected))
            with self.assertRaises(ValueError):
                report.select_angle(actor, ('At rest',), selected)
            payload['angles'] = {'no_such_wardrobe': 'At rest'}
            note.write_text(json.dumps(payload), encoding='utf-8')
            with self.assertRaises(ValueError):
                report.read_review(note, '01234567', {})

    def test_local_paths_and_notes_are_data(self):
        with TemporaryDirectory() as folder:
            root = Path(folder)
            out = root / 'review' / 'study.html'
            self.assertEqual('../art/m%20%23a.png', report.relative(root/'art'/'m #a.png', out))
            report.write(out, dict(note='</script>'))
            html = out.read_text(encoding='utf-8')
            self.assertNotIn('__EVIDENCE__', html)
            self.assertEqual(1, html.count('</script>'))
