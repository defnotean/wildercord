"""Keep voice production independent of non-audio assets."""
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import performance as voice


class PerformanceCaptions(unittest.TestCase):
    def test_one_word_per_contraction_and_all_missing_terms_reported_together(self):
        class Lexicon:
            @staticmethod
            def lookup_word(word):
                return "known" if word in {"i've", "seen", "his"} else None

        words = "I’ve seen his nail’s thumbprint."
        self.assertEqual(voice.spoken_words(words),
                         ["i've", "seen", "his", "nail's", "thumbprint"])
        voice.require_dictionary(Lexicon(), [words])
        with self.assertRaisesRegex(ValueError, "braid, plait, spool$"):
            voice.require_dictionary(Lexicon(), [words, "Spool, plait?", "Braid! Spool."])

    def test_new_cut_updates_the_caption_block_only(self):
        spoken = "subtitles.wildercord.voice_"
        sample = {"first": "Café", spoken+"lost": "old", "last": "Violet"}
        lines = {spoken+"here": "Nash — Yes", spoken+"two": "No"}
        with tempfile.TemporaryDirectory() as folder, patch.object(voice, "ASSETS", Path(folder)), \
                patch.object(voice, "captions", return_value=lines):
            path = Path(folder) / "lang/en_us.json"
            path.parent.mkdir()
            path.write_text(json.dumps(sample), encoding="utf8")
            voice.refresh_captions()
            raw = path.read_bytes()
            expected = {"first": "Café", **lines, "last": "Violet"}
            self.assertEqual(list(json.loads(raw).items()), list(expected.items()))
            self.assertIn(b"Caf\xc3\xa9", raw)
            self.assertNotIn(b"\r", raw)
            voice.refresh_captions()
            self.assertEqual(raw, path.read_bytes())
            self.assertEqual([p for p in Path(folder).rglob("*") if p.is_file()], [path])

    def test_reply_pauses_leave_soft_attacks_edges_and_breaths_intact(self):
        import numpy as np
        hop = 220

        def hold(value, count):
            return np.full(count * hop, value, dtype=np.float32)

        air, word = hold(.0003, 60), hold(.12, 8)
        breath = hold(-.002, 5)
        shorter = hold(.0003, 25)
        raw = np.concatenate((air, word, air, breath, shorter, word, air, word, air))
        saved = raw.copy()
        self.assertIs(voice.reply_spacing(raw, hop, None), raw)
        out = voice.reply_spacing(raw, hop, 230)
        np.testing.assert_array_equal(raw, saved)
        self.assertEqual(out.dtype, raw.dtype)
        self.assertEqual(len(out), len(raw) - 2 * (60 - 23) * hop)
        np.testing.assert_array_equal(out[:68 * hop], saved[:68 * hop])
        np.testing.assert_array_equal(out[-68 * hop:], saved[-68 * hop:])
        np.testing.assert_array_equal(out[91 * hop:129 * hop], saved[128 * hop:166 * hop])
        self.assertEqual(out[79 * hop - 1], 0)
        self.assertEqual(out[79 * hop], 0)
        self.assertIs(voice.reply_spacing(out, hop, 230), out)

    def test_bad_edit_decisions_do_not_change_a_take_silently(self):
        for ms in (True, "300", 213, 225, 200, 920, 300.0):
            with self.subTest(value=ms), self.assertRaisesRegex(ValueError, "pause"):
                voice.reply_spacing(None, 240, ms)

    def test_committed_score_with_subtitles(self):
        voice.check()


if __name__ == "__main__":
    unittest.main()
