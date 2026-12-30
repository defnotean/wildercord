"""Measure the encoded taps, catches and slides used by the practice pair."""
import json
import shutil
import unittest
from importlib.util import find_spec

import fencing_sounds as steel
import yard_sounds


class PracticeFoley(unittest.TestCase):
    def test_every_clip_has_one_material_a_real_caption_and_one_source(self):
        steel.check()
        assets = steel.OUT.parents[1]
        sounds = json.loads((assets / "sounds.json").read_text(encoding="utf-8"))
        bank = json.loads((assets / "kit_sounds.json").read_text(encoding="utf-8"))["events"]
        words = json.loads((assets / "lang/en_us.json").read_text(encoding="utf-8"))
        selected, definitions = {}, {}
        steel.add_sounds(selected, definitions)
        self.assertEqual(len(selected), 16)
        self.assertEqual(selected.keys(), {k for k in bank if k.startswith("yard_steel_")})
        for key, cue in selected.items():
            self.assertEqual(definitions[key], bank[key])
            self.assertEqual("yard", bank[key]["part"])
            self.assertEqual(cue, sounds[key])
            self.assertEqual(1, len(cue["sounds"]))
            self.assertTrue(words[cue["subtitle"]])
            action = key.split("_")[2]
            self.assertEqual(yard_sounds.CUES[action][1], cue["sounds"][0]["attenuation_distance"])
        with self.assertRaises(ValueError):
            steel.add_sounds(selected, definitions)

    @unittest.skipUnless(shutil.which("ffmpeg") and find_spec("numpy"), "Needs audio decoder")
    def test_weight_and_contact_order_survive_compression(self):
        rows = steel.measurements()
        steel.validate(rows)
        for before, after in (("tap", "glance"), ("glance", "stop"), ("bind", "pressure")):
            low = max(level for k, _, level, *_ in rows if k == before)
            high = min(level for k, _, level, *_ in rows if k == after)
            self.assertGreater(high - low, 1.4)


if __name__ == "__main__":
    unittest.main()
