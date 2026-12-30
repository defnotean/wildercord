"""Catch a pupil's animated face drifting away from the rest of their outfit."""
import unittest

from sect_practice_inks import HOUSES, TARGET, source


class PracticeInkTests(unittest.TestCase):
    def test_all_four_pupils_use_the_real_pigments_in_house_order(self):
        live = TARGET.read_text(encoding="utf-8")
        self.assertEqual(live, source())
        self.assertEqual(live.count("new PracticeInk("), len(HOUSES) * 4)
        self.assertEqual(len(HOUSES), 16)


if __name__ == "__main__":
    unittest.main()
