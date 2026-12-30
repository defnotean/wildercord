"""Guard the timing, transient peaks and alternating levels of the yard recordings."""
import shutil
import unittest
from importlib.util import find_spec

import yard_sounds as yard


@unittest.skipUnless(find_spec("numpy"), "Audio metering uses NumPy")
class YardLevelsTest(unittest.TestCase):
    def test_envelope_does_not_move_the_contact_or_add_new_audio(self):
        import numpy as np
        source = np.zeros(12000)
        source[201] = -.05
        source[3201] = 1
        source[3630] = .02
        for knee, ceiling in yard.BODY.values():
            result = yard.settle(source, knee)
            self.assertLessEqual(ceiling, .76)
            self.assertEqual(len(result), len(source))
            self.assertEqual(np.argmax(np.abs(result)), 3201)
            self.assertAlmostEqual(result[3201], knee)
            self.assertAlmostEqual(result[201], source[201])
            self.assertAlmostEqual(result[3630], source[3630])
            self.assertTrue(np.all(np.abs(result) <= np.abs(source) + 1.e-9))

    def test_reject_silence_clipping_and_incomplete_takes(self):
        import numpy as np
        good = np.full(128 * 290, 10**(-23 / 20))
        self.assertAlmostEqual(yard.measure("control", good)[0], -23)
        for bad in (good * 0, good * 5, good[:100], good * .1):
            with self.assertRaises(ValueError):
                yard.measure("invalid", bad)
        for sample in (.96, -.96, float("nan")):
            corrupt = good.copy()
            corrupt[21] = sample
            with self.assertRaises(ValueError):
                yard.measure("invalid", corrupt)

    def test_shift_within_the_recorded_take_preserves_its_length(self):
        import numpy as np
        for stem, ms in yard.LEAD_MS.items():
            source = np.zeros(14000)
            source[32*(ms+8)] = 1
            source[32*(ms+211)] = .9
            result = yard.align_contact(stem, source)
            self.assertEqual(len(source), len(result))
            self.assertEqual(np.argmax(abs(result)), 32*8)
            self.assertFalse(result[-32*ms:].any())
            if stem == "glance_1":
                self.assertLess(result[32*211], .13)

    def test_late_and_doubled_attacks_are_rejected(self):
        import numpy as np
        good = np.zeros(400*128)
        good[5*128:18*128] = .3
        self.assertLessEqual(yard.contact_level("stop_1", good)[2], 5)
        with self.assertRaisesRegex(ValueError, "Late strike"):
            yard.contact_level("tap_1", np.roll(good, 29*128))
        with self.assertRaisesRegex(ValueError, "Second strike"):
            yard.contact_level("glance_1", good + .9*np.roll(good, 209*128))

    @unittest.skipUnless(shutil.which("ffmpeg"), "FFmpeg is needed for the Ogg check")
    def test_first_strike_and_sustained_binds(self):
        levels = yard.check_steel()
        self.assertEqual(9, sum(map(len, levels.values())))

    @unittest.skipUnless(shutil.which("ffmpeg"), "FFmpeg is needed for the Ogg check")
    def test_encoded_contact_alternates(self):
        levels = yard.check_levels()
        self.assertEqual(7, len(levels))
        self.assertEqual(14, sum(map(len, levels.values())))


if __name__ == "__main__":
    unittest.main()
