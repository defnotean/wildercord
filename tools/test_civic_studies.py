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

    def test_motion_views_need_the_matching_sitter_and_all_four_frames(self):
        with TemporaryDirectory() as folder:
            folder = Path(folder)
            sitting = folder / 'city-portraits'
            walking = folder / 'city-crossings'
            sitting.mkdir()
            walking.mkdir()
            output = folder / 'study.html'
            image = Image.new('RGB', (320, 180), (110, 87, 82))
            image.paste((150, 150, 150), (0, 90, 320, 180))
            image.paste((43, 38, 34), (134, 20, 187, 155))
            image.save(sitting/'build_city_baker.png')
            image.save(walking/'stride_baker_0.png')  # older suite, different identity
            args = sitting, walking, output, 'baker', '0123abcd'
            self.assertEqual({}, report.crossing(*args))
            image.save(walking/'build_city_stride_baker_far.png')
            with self.assertRaises(ValueError):
                report.crossing(*args)
            for n in range(4):
                image.save(walking/f'build_city_stride_baker_{n}.png')
            views = report.crossing(*args)
            expected = ['From the street', *(f'Frame {n}' for n in range(1, 5))]
            self.assertEqual(expected, list(views))
            for n, label in enumerate(expected[1:]):
                self.assertFalse(views[label]['after'].get('wide', False))
                self.assertEqual(f'city-crossings/build_city_stride_baker_{n}.png',
                                 views[label]['after']['src'])
            self.assertTrue(views['From the street']['after']['wide'])
            self.assertTrue(views['Frame 4']['walk'])
            self.assertEqual('city-portraits/build_city_baker.png', views['Frame 4']['before']['src'])
            self.assertEqual('city-crossings/build_city_stride_baker_3.png',
                             views['Frame 4']['after']['src'])
            self.assertEqual({}, report.crossing(sitting, walking, output, 'baker_cut_3', '0123abcd'))

    def test_local_paths_and_notes_are_data(self):
        with TemporaryDirectory() as folder:
            root = Path(folder)
            out = root / 'review' / 'study.html'
            self.assertEqual('../art/m%20%23a.png', report.relative(root/'art'/'m #a.png', out))
            report.write(out, dict(note='</script>'))
            html = out.read_text(encoding='utf-8')
            self.assertNotIn('__EVIDENCE__', html)
            self.assertEqual(1, html.count('</script>'))


    def test_quay_weather_must_describe_one_continuous_actor_per_cut(self):
        log = []
        for round_ in range(5):
            for cut in range(4):
                actor = f'11111111-2222-3333-4444-00000000000{cut}'
                wet = round_ in (1, 3) or round_ == 2 and cut > 0
                coat = f'_{cut}' if cut else '_rain' if wet else ''
                log.append(f'QUAY Fixture {cut} {actor} wet={str(wet).lower()} '
                           f'rig=city_fishmonger{coat} style={cut}')
        people = report.harbour(log)
        self.assertEqual(people['quay_rain'], people['fishmonger'])
        self.assertEqual(people['fishmonger_cut_1']['name'], 'Fixture 1')
        for bad in (log[:-1], [row.replace('_rain', '') for row in log],
                    [*log[:-1], log[-1].replace('Fixture 3', 'Other')]):
            with self.assertRaises(ValueError):
                report.harbour(bad)

    def test_reloaded_names_point_to_the_correct_portrait_cut(self):
        people = [f'CITY SITTER {s.key} style={s.first} name=Fixture {s.key}'
                  for s in report.STUDIES if s.key != 'quay_rain']
        for study in report.STUDIES[:16]:
            for cut in range(4):
                if cut != study.first:
                    people.append(f'CITY SITTER {study.key}_cut_{cut} style={cut} name=Neighbour {cut}')
        named = report.roster(people)
        self.assertEqual(67, len(named))
        self.assertEqual('Neighbour 3', named['clothier_cut_3']['name'])
        self.assertTrue(named['catch_1']['saved'])
        for log in (people[:-1], [*people, people[0]], [people[0].replace('style=1', 'style=3'), *people[1:]]):
            with self.assertRaises(ValueError):
                report.roster(log)

    def test_the_same_sitter_walks_out_and_returns_in_rain(self):
        walker = ('Walker[look=Sitter[job=FISHMONGER_SAILOR, x=2093, z=6, tone=1, style=7936], '
                  'uuid=11111111-2222-3333-4444-000000000000, network=12, name=Test Seller]')

        def scan(z, phase):
            return f'Reading[x=0.21, z={z}, speed=0.33, phase={phase}]'

        log = []
        expected = {'fishmonger', 'quay_rain'}
        for key, sign in (('fishmonger', 1), ('quay_rain', -1)):
            for n in range(4):
                log.append(f'CITY STEP build_city_stride_{key}_{n} {walker} '
                           f'{scan(sign*(n/2-1), 10+n*2)}')
            log.append(f'CITY CROSSING {key} {walker} {scan(-sign*4, 0)} -> {scan(sign*4, 26)} moving=59')
        result = report.crossing_log(log, expected)
        for key in expected:
            self.assertEqual([3, 3.5, 4, 4.5], result[key]['stride'])
            self.assertEqual(8, result[key]['distance'])
        broken = [*log]
        broken[2] = log[2].replace('phase=14', 'phase=12')
        for bad in (log[:-1], log[1:], broken, [*log[:5], *(line.replace('Test', 'Other') for line in log[5:])]):
            with self.assertRaises(ValueError):
                report.crossing_log(bad, expected)

    def test_receipts_are_scoped_to_suite_and_revision(self):
        with TemporaryDirectory() as folder:
            run = Path(folder)
            meta = dict(head='12345678' * 5, suite='city-portraits', status='passed', launchId=run.name)
            (run/'result.json').write_text(json.dumps(meta), encoding='utf-8')
            (run/'native.log').write_text('log', encoding='utf-8')
            data = dict(head='12345678')
            report.attach(data, portrait=run)
            self.assertEqual(run.name, data['runs'][0]['id'])
            self.assertEqual({}, data['people'])
            with self.assertRaises(ValueError):
                report.record(run, '12345678', 'city-crossings')
            with self.assertRaises(ValueError):
                report.record(run, '99999999', 'city-portraits')
            meta['status'] = 'failed'
            (run/'result.json').write_text(json.dumps(meta), encoding='utf-8')
            with self.assertRaises(ValueError):
                report.attach(data, portrait=run)
