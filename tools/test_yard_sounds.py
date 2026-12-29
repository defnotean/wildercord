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

    @unittest.skipUnless(shutil.which("ffmpeg"), "FFmpeg is needed for the Ogg check")
    def test_encoded_contact_alternates(self):
        levels = yard.check_levels()
        self.assertEqual(7, len(levels))
        self.assertEqual(14, sum(map(len, levels.values())))


if __name__ == "__main__":
    unittest.main()
