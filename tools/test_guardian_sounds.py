"""Lock the trial's nearby vocal cues and the distinct layered prints."""
import hashlib
import json
import unittest

import foley
import guardian_sounds as bank


class GuardianSoundsTest(unittest.TestCase):
    def test_layers_and_master_files(self):
        bank.check()

    def test_spatial_and_local(self):
        events, kit = {}, {}
        bank.add_sounds(events, kit)
        self.assertEqual(set(events), {name + "_" + action
            for name in ("kharvok", "nyxara", "vaelkhor")
            for action in ("breath", "hurt", "rise", "death")})
        all_events = json.loads((foley.SOUNDS.parent / "sounds.json").read_text(encoding="utf8"))
        words = json.loads((foley.SOUNDS.parent / "lang/en_us.json").read_text(encoding="utf8"))
        unique = set()
        for key, event in events.items():
            self.assertEqual(all_events[key], event)
            self.assertEqual(kit[key], {"part": "monster"})
            self.assertEqual(words[event["subtitle"]], bank.captions()[event["subtitle"]])
            if key.endswith("_breath"):
                self.assertGreaterEqual(len(event["sounds"]), 2)
            for entry in event["sounds"]:
                self.assertLess(entry["volume"], .5 if key.endswith("_breath") else 1.)
                self.assertLessEqual(entry["attenuation_distance"], 24)
                self.assertGreaterEqual(entry["attenuation_distance"], 12)
                raw = (foley.SOUNDS / (entry["name"].removeprefix("wildercord:") + ".ogg")).read_bytes()
                self.assertEqual(raw[:4], b"OggS")
                unique.add(hashlib.sha256(raw).digest())
        self.assertEqual(len(unique), 16)
        with self.assertRaises(ValueError):
            bank.add_sounds(events, kit)
