"""Regress the timing and reconstructed levels of the plinth and roaming guardians."""
import shutil
import unittest
from importlib.util import find_spec

import guardian_sounds as sound


@unittest.skipUnless(find_spec("numpy"), "Guardian level tests use NumPy")
class GuardianLevelsTest(unittest.TestCase):
    def test_attack_cannot_hide_in_the_middle_of_an_otherwise_loud_clip(self):
        import numpy as np
        valid = np.full(128 * 310, 10**(-19 / 20))
        valid[:128 * 18] = 0
        level, peak, first = sound.measure("hollow_bell_knock_1", valid)
        self.assertAlmostEqual(level, -19)
        self.assertAlmostEqual(peak, -19)
        self.assertLessEqual(first, 18)
        valid[:128 * 91] = 0
        for name in ("hollow_bell_toll_1", "kiln_widow_sherd_2", "kiln_widow_claw_1",
                     "sandmaw_bite_3", "timbermaul_paw_2"):
            with self.assertRaisesRegex(ValueError, "late attack"):
                sound.measure(name, valid)
        # The furnace's gradual intake is part of the warning.
        sound.measure("kiln_widow_draw_1", valid)

    def test_blocks_short_silent_overheated_and_corrupt_takes(self):
        import numpy as np
        valid = np.full(128 * 310, .085)
        for bad in (valid[:4000], valid * 0, valid * 3, valid * .1):
            with self.assertRaises(ValueError):
                sound.measure("hollow_bell_chain_1", bad)
        for peak in (.97, -.97, float("nan")):
            corrupt = valid.copy()
            corrupt[181] = peak
            with self.assertRaises(ValueError):
                sound.measure("kiln_widow_slag_2", corrupt)

    @unittest.skipUnless(shutil.which("ffmpeg"), "Encoded takes require FFmpeg")
    def test_encoded_alternates(self):
        groups = sound.check_levels()
        self.assertEqual(len(groups), 32)
        self.assertEqual(sum(map(len, groups.values())), 78)


if __name__ == "__main__":
    unittest.main()
