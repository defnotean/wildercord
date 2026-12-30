"""Check teaching cues against the actual combat table and packaged takes."""
import hashlib
from importlib.util import find_spec
import json
from pathlib import Path
import re
import shutil
import unittest

TOOLS = Path(__file__).resolve().parent
TABLE = TOOLS.parent / "src/main/java/dev/wildercord/aura/world/SchoolReading.java"


@unittest.skipUnless(find_spec("numpy") and find_spec("scipy"), "Steel synthesis uses SciPy")
class SchoolSteelTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        from feel import aura, school_steel
        cls.steel = school_steel
        cls.jobs = dict(school_steel.assignments())
        cls.events = [e for e in aura.EVENTS if e.name in cls.jobs]

    def test_schools_use_their_own_prepare_release_and_contact(self):
        table = TABLE.read_text(encoding="utf-8")
        body = re.search(r"String\s+cue\(\)\s*\{(.*?)\};", table, re.S).group(1)
        pairs = re.findall(r'case\s+([A-Z]+)\s*->\s*"([a-z_]+)"', body)
        self.assertEqual(16, len(pairs))
        self.assertEqual({school.lower(): cue for school, cue in pairs},
                         {key: plan.cue for key, plan in self.steel.LESSONS.items()})
        self.assertEqual(64, len(self.jobs))
        self.assertCountEqual(self.jobs.keys(), (e.name for e in self.events))
        roles = {"draw": "cast", "brace": "cast", "swing": "effect", "impact": "impact"}
        for e in self.events:
            school, action = self.jobs[e.name]
            self.assertEqual(roles[action], e.role, e.name)
            self.assertIs(e.build.func, self.steel.build)
            self.assertEqual((school, action, e.role), e.build.args)
            self.assertEqual(3 if action in ("swing", "impact") else 1, e.variants)

    def test_missing_or_duplicate_sound_cannot_erase_a_school(self):
        for bad in [self.events[1:], self.events + [self.events[0]]]:
            with self.assertRaises(ValueError):
                list(self.steel.orchestrate(bad))

    @unittest.skipUnless(shutil.which("ffmpeg"), "Decoding uses FFmpeg")
    def test_packaged_take_levels_and_impact_timing(self):
        import numpy as np
        from feel.core import sa
        manifest = json.loads((TOOLS / "feel/manifest/aura.json").read_text(encoding="utf-8"))
        heard = set()
        for e in self.events:
            with self.subTest(cue=e.name):
                levels = []
                paths = manifest["events"][e.name]["files"]
                self.assertEqual(e.variants, len(paths))
                for stem in paths:
                    y = sa.decode(sa.SOUNDS / (stem + ".ogg"))
                    take = hashlib.sha256(y.tobytes()).digest()
                    self.assertNotIn(take, heard, stem)
                    heard.add(take)
                    self.assertLess(np.max(abs(y)), .82, stem)
                    levels.append(sa.db(sa.loudness(y)))
                    if e.role == "impact":
                        # 220 samples per 5 ms at 44.1 kHz. A landing should
                        # start in the contact tick, even on the softest take.
                        windows = y[:len(y)//220*220].reshape(-1, 220)
                        energy = np.sqrt(np.mean(windows**2, axis=1))
                        self.assertGreater(energy[:3].max(), .12 * energy.max(), stem)
                        self.assertLessEqual(np.argmax(energy), 16, stem)
                self.assertLess(max(levels) - min(levels), 3)
        self.assertEqual(128, len(heard))
