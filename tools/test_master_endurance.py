"""Event-level examples for the separately equipped endurance bouts."""

import csv
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

try:
    from . import master_endurance as report
except ImportError:
    import master_endurance as report


def example(index=0):
    row = {
        "format": 1, "limit": 2160, "index": index, "school": report.SCHOOLS[index],
        "max": 1024, "remaining": 996, "hp": 20, "playerEnd": 19, "armour": 20,
        "absorption": 16, "aura": 143, "guardTicks": 12, "secondsOfStrength": 89,
        "ticks": 2160, "result": "time", "credited": False, "steel": 0, "taps": 2,
        "firstMiddle": -1, "firstLate": -1, "catches": [33],
        "warnings": [{"tick": t, "move": m, "phase": 0} for t, m in
                     ((20, 1200), (69, 1200), (107, 1200), (163, 1201))],
        "attacks": [{"tick": 47, "phase": 0, "charge": 1, "range": 2.47, "before": 1024,
                     "after": 996, "at": "RECOVERY", "broke": False}],
        "pressure": {k: 0 for k in report.PRESSURE},
        "hits": [{"tick": 131, "health": 1, "shield": 5}],
    }
    row["pressure"].update(beats=8, contacts=5, wounds=1, blocks=2)
    return row


def line(index):
    return "[00:00:00] [Server thread/INFO] (Minecraft) [STDOUT]: ENDURANCE "+json.dumps(example(index))


class Endurance(unittest.TestCase):
    def test_rates_measure_distinct_things(self):
        s = report.score(example())
        self.assertEqual(set(report.SUMMARY), set(s))
        self.assertEqual((s["repeats"], s["longestRun"], s["distinct"], s["escapes"]), (2, 3, 2, 3))
        self.assertEqual((s["attempts"], s["landed"], s["attackDamage"]), (1, 1, 28))
        self.assertEqual((s["lostHealth"], s["lostAbsorption"]), (1, 5))

    def test_endpoints_require_health_credit_and_steel(self):
        row = example()
        row.update(ticks=832, remaining=0, result="master", firstMiddle=510, firstLate=722)
        with self.assertRaises(ValueError):
            report.inspect(row)
        row.update(credited=True)
        with self.assertRaises(ValueError):
            report.inspect(row)
        row.update(steel=2)
        report.inspect(row)
        row.update(remaining=85)
        with self.assertRaises(ValueError):
            report.inspect(row)

    def test_a_short_live_bout_is_incomplete(self):
        row = example()
        row["ticks"] -= 1
        with self.assertRaises(ValueError):
            report.inspect(row)
        row.update(playerEnd=0, result="guest")
        with self.assertRaises(ValueError):
            report.inspect(row)
        row["hits"].append(dict(tick=2158,health=19,shield=0))
        report.inspect(row)

    def test_no_duplicate_guard_or_phase(self):
        for replacement in ({"catches":[33,33]}, {"taps":0}, {"firstLate":125}, {"firstMiddle":701,"firstLate":645}):
            with self.subTest(**replacement), self.assertRaises(ValueError):
                report.inspect({**example(), **replacement})

    def test_no_spam_false_break_or_free_reach(self):
        for extra in ({"range":3.001},{"charge":.79},{"broke":True},{"at":"NONE"},{"tick":2200}):
            row=example()
            row["attacks"][0].update(extra)
            with self.subTest(**extra), self.assertRaises(ValueError):
                report.inspect(row)
        row=example()
        row["attacks"].append({**row["attacks"][0],"tick":66})
        with self.assertRaises(ValueError):
            report.inspect(row)

    def current(self, index=0, strategy="last"):
        row = example(index)
        row.update(format=2, strategy=strategy)
        row["attacks"][0].update(riposte=1)
        return row

    def test_old_records_have_no_return_evidence(self):
        legacy = example()
        self.assertEqual(report.score(legacy)["ripostes"], "")
        legacy["attacks"][0]["riposte"] = 1
        with self.assertRaises(ValueError):
            report.inspect(legacy)
        for update in ({"format": True}, {"format": 3}, {"format": 2}, {"strategy": "last"}):
            with self.subTest(**update), self.assertRaises(ValueError):
                report.inspect({**example(), **update})

    def test_catch_required_before_a_damaging_return(self):
        for bad in ({"riposte": 3}, {"riposte": True}, {"tick": 76}, {"tick": 33},
                    {"at": "BRACE"}, {"after": 1024}):
            row = self.current()
            row["attacks"][0].update(bad)
            with self.subTest(**bad), self.assertRaises(ValueError):
                report.inspect(row)
        for t in (34, 75):
            row = self.current()
            row["attacks"][0].update(tick=t)
            self.assertEqual(report.score(row)["ripostes"], 1)

    def test_each_answer_consumes_a_new_opening_and_a_chain_expires(self):
        row = self.current()
        one = row["attacks"][0]
        row["attacks"].append({**one, "tick": 67, "riposte": 2})
        with self.assertRaises(ValueError):
            report.inspect(row)
        row["catches"].append(62)
        self.assertEqual(report.score(row)["ripostes"], 2)
        row["catches"][1] = 188
        row["attacks"][1]["tick"] = 192
        report.inspect(row)
        row["attacks"][1]["tick"] = 193
        with self.assertRaises(ValueError):
            report.inspect(row)
        row["attacks"][1]["riposte"] = 1
        report.inspect(row)

    def test_require_one_guard_plan_and_candidate(self):
        from unittest.mock import patch

        def shard(start, strategy, sha="single", launch=None):
            prefix = line(0).split("{", 1)[0]
            return sha, launch or str(start), "\n".join(
                prefix + json.dumps(self.current(i, strategy)) for i in range(start, start+8))

        with TemporaryDirectory() as temp:
            def receipt(suite):
                folder = Path(temp)/suite
                folder.mkdir()
                (folder/"result.json").write_text(json.dumps({"suite":suite}), encoding="utf-8")
                return folder
            a, b, c = map(receipt, ("guard-first", "guard-final", "duels-final"))
            cases = ((b, shard(8, "last", "other")), (b, shard(8, "last", launch="0")),
                     (b, shard(8, "first")), (c, shard(8, "first")))
            for folder, second in cases:
                with patch.object(report, "checked_log", side_effect=[shard(0, "last"), second]), self.assertRaises(ValueError):
                    report.read([a, folder])
            with patch.object(report, "checked_log", side_effect=[shard(0, "last"), shard(8, "last")]):
                head, sources, records = report.read([a, b])
                self.assertEqual((head, len(sources), len(records)), ("single", 2, 16))
                target = Path(temp)/"read"
                report.report(target, head, sources, records)
                with (target/"Endurance.tsv").open(encoding="utf-8", newline="") as f:
                    data = list(csv.DictReader(f, delimiter="\t"))
                    self.assertEqual([r["ripostes"] for r in data], ["1"]*16)
                    self.assertEqual([r["strategy"] for r in data], ["last"]*16)

    def test_damage_receipts_separate_a_lethal_hit_from_its_uncapped_force(self):
        event = dict(zip(report.PASS_FIELDS, (0, 45, 7, 28, False, False, 20, 29, 22, 21,
                                              6.5, 1.5, 0, 0, True)))
        def contact(**override):
            return line(0).split("ENDURANCE")[0]+"MASTER_PASS "+json.dumps({**event, **override})
        rows = {0: example()}
        blocked = contact(tick=15, accepted=False, blocking=True, beforePlate=-1,
                          afterPlate=-1, afterMagic=-1, endHealth=6.5, endShield=1.5)
        passes = report.contacts(blocked+"\n"+contact(), rows)
        self.assertEqual([e["lost"] for e in passes[0]], [0, 8])
        with TemporaryDirectory() as temp:
            target = Path(temp)
            report.report(target, "contact sample", {}, [rows[0]], passes)
            self.assertIn("| 2 | 1 | 21.00 | 8.00 | 45 |",
                          (target/"Master-endurance.md").read_text(encoding="utf-8"))
        for changes in (dict(school=1), dict(tick=2161), dict(accepted=False), dict(guarding=1),
                        dict(force=float("nan")), dict(endHealth=7), dict(afterMagic=-1)):
            with self.subTest(**changes), self.assertRaises(ValueError):
                report.contacts(contact(**changes), rows)
        self.assertFalse(report.contacts(line(0), rows))

    def test_shard_and_tables(self):
        raw="\n".join(line(i) for i in range(8))
        rows=report.parse(raw,0)
        with self.assertRaises(ValueError):
            report.parse(raw,8)
        with self.assertRaises(ValueError):
            report.parse(raw+"\n"+line(0),0)
        with self.assertRaises(ValueError):
            report.parse(raw.replace('"ticks": 2160', '"ticks": 120, "ticks": 2160'),0)
        with TemporaryDirectory() as temp:
            folder=Path(temp)
            report.report(folder, "event example", {}, list(rows.values()))
            self.assertIn("Unresolved 8", (folder/"Master-endurance.md").read_text(encoding="utf-8"))
            with (folder/"Endurance-swings.tsv").open(encoding="utf-8", newline="") as f:
                self.assertEqual(8, len(list(csv.DictReader(f,delimiter="\t"))))


if __name__ == "__main__":
    unittest.main()
