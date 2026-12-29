"""Names printed in the field must match the private review exactly."""
from pathlib import Path
import json
import unittest

import masters_art as masters


SCHOOLS = ("ember", "gale", "stone", "rime", "thunder", "verdant", "hollow", "starlit",
           "hourglass", "crimson", "tide", "iron", "dune", "echo", "dawn", "venom")
ROOT = Path(__file__).resolve().parents[1]


class TestMasterLessons(unittest.TestCase):
    def test_all_school_and_event_pairs_have_distinct_lines(self):
        self.assertEqual(set(SCHOOLS), set(masters.LESSONS))
        expected = {"wound", "block", "clear", "orbit", "spring", "fall_back", "close",
                    "brace", "bow", "land", "heal", "reply"}
        phrases = set()
        for school, responses in masters.LESSONS.items():
            self.assertEqual(set(responses), expected)
            for key, words in responses.items():
                self.assertEqual(words.strip(), words)
                self.assertTrue(words)
                self.assertNotIn("%", words)
                self.assertNotIn(words, phrases)
                phrases.add(words)
                self.assertLessEqual(len(words), 84)
                prefix = "message.wildercord.master."
                if key in ("wound", "block", "clear"):
                    self.assertEqual(masters.LANG[f"{prefix}lesson.{school}.{key}"], words)
                else:
                    self.assertEqual(masters.LANG[f"{prefix}remember.{school}.{key}"], "%s Master — " + words)

        self.assertEqual(set(SCHOOLS), set(masters.PARRIES))
        for school, words in masters.PARRIES.items():
            self.assertTrue(words.strip())
            self.assertNotIn("%", words)
            self.assertNotIn(words, phrases)
            phrases.add(words)
            self.assertLessEqual(len(words), 84)
            self.assertEqual(masters.LANG[f"message.wildercord.master.lesson.{school}.parry"], words)

    def test_generated_resource_has_lines_headings_and_matching_hints(self):
        resource = ROOT / "src/main/resources/assets/wildercord/lang/en_us.json"
        packed = json.loads(resource.read_text(encoding="utf-8"))
        for key, value in masters.lesson_lines().items():
            self.assertEqual(packed[key], value)
        for key, count in {"first": 2, "whole": 2, "beat": 3, "new": 0, "offer": 0}.items():
            self.assertEqual(packed["message.wildercord.master.lesson." + key].count("%s"), count)
        hints = {k: v for k, v in masters.LANG.items() if k.startswith("message.wildercord.master.read.")}
        self.assertEqual(len(hints), 4 * len(SCHOOLS))
        for key, value in hints.items():
            self.assertEqual(packed[key], value)
            title = "boss.wildercord.master.technique." + key.rsplit(".", 1)[-1]
            self.assertEqual(packed[title], masters.LANG[title])


if __name__ == "__main__":
    unittest.main()
