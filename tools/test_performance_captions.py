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

    def test_committed_score_with_subtitles(self):
        voice.check()


if __name__ == "__main__":
    unittest.main()
