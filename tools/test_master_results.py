"""In-memory checks of the seven-reads log parser and its denominators."""
import unittest

try:
    from . import master_results as results
except ImportError:
    import master_results as results


def samples():
    head = "[00:00:01] [Server thread/INFO] (Minecraft) [STDOUT]: "
    for i, name in enumerate(results.SCHOOLS):
        for move in results.RESPONSES:
            swings = int(move == "HUG")
            identity = f"{i} {name} {move}"
            yield head + f"SEVEN {identity} ticks=442 chains=2 consecutive=0 threats=4 untouched=2 losses=2 " \
                         f"hp=20.0 first20=78 step=0/0 shield=false raised=9 full={swings} arrow=0 swings={swings} " \
                         "returned=0/0 punished=0 dealt=0.0 probes=1 offering=2 recognized=4 habits=3 sequence=1200@21,-3@60,"
            yield head + f"PRESSURE {identity} beats=2 contacts=1 wounds=1 blocks=0 catches=0 binds=0 shieldRest=0 " \
                         "approaches=1 adjusted=0 changed=1 retorts=0 start=21 stopped=-1 end=time"


class MasterResultsTest(unittest.TestCase):
    def setUp(self):
        self.log = "\n".join(samples())

    def test_complete_table_and_all_school_sections(self):
        rows, extra = results.parse(self.log, need_pressure=True)
        self.assertEqual(len(rows), 112)
        self.assertEqual(len(extra), 112)
        self.assertEqual(set(results.SCHOOLS), set(results.LESSONS))
        run = results.Run("unit", "unit", rows, extra)
        text = results.report(run, run)
        for name in results.SCHOOLS:
            self.assertIn("## " + name.title(), text)
        self.assertIn("1/2 (50%)", text)
        self.assertEqual(results.ratio(0, 0), "—")
        self.assertEqual(results.elapsed(-1), "—")

    def test_the_earlier_control_has_no_pressure_fields(self):
        earlier = "\n".join(s for s in samples() if "SEVEN " in s)
        earlier = earlier.replace(" probes=1 offering=2 recognized=4 habits=3", "")
        rows, extra = results.parse(earlier)
        self.assertEqual(len(rows), 112)
        self.assertNotIn("probes", rows[0, "CIRCLE"])
        self.assertFalse(extra)
        with self.assertRaises(ValueError):
            results.parse(earlier, need_pressure=True)

    def test_an_unfinished_or_duplicated_run_cannot_be_published_as_complete(self):
        with self.assertRaises(ValueError):
            results.parse(self.log.split("\n", 1)[1])
        with self.assertRaises(ValueError):
            results.parse(self.log.rsplit("\n", 1)[0])
        with self.assertRaises(ValueError):
            results.parse(self.log+"\n"+next(samples()))

    def test_contradictions_are_rejected(self):
        for source, forged in (("first20=78", "first20=701"), ("consecutive=0", "consecutive=1"),
                               ("SEVEN 0 ember", "SEVEN 0 iron"), ("hp=20.0", "hp=nan"),
                               ("wounds=1", "wounds=4"), ("blocks=0", "blocks=1"),
                               ("retorts=0", "retorts=2"), ("step=0/0", "step=4/0"),
                               ("catches=0", "catches=1"), ("stopped=-1", "stopped=331"),
                               ("probes=1 offering=2 recognized=4 habits=3 ", "")):
            with self.subTest(value=forged), self.assertRaises(ValueError):
                results.parse(self.log.replace(source, forged, 1))


if __name__ == "__main__":
    unittest.main()
