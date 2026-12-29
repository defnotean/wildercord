"""Pure event examples. No Minecraft save or native receipt is fabricated."""

import copy
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

try:
    from . import master_outcomes as report
except ImportError:
    import master_outcomes as report


def trial(index=0, mode="READ"):
    closing = mode == "FINISH"
    attack = mode in ("FINISH", "READ", "HUG", "BOW")
    result = {
        "format": 1, "limit": 1080, "index": index, "school": report.SCHOOLS[index], "mode": mode,
        "mark": index+900 if closing else 7*index+report.RESPONSES.index(mode),
        "result": "master" if closing else "time", "credited": closing, "hpStart": 20, "hpEnd": 20,
        "masterStart": 6 if closing else 2200, "masterMax": 2200,
        "masterEnd": 0 if closing else 2194 if attack else 2200,
        "masterLoss": 6 if attack else 0, "restored": 0,
        "ticks": 44 if closing else 1080, "attempts": int(mode == "STEP"), "steps": int(mode == "STEP"),
        "held": 130 if mode == "SHIELD" else 0, "raised": 0, "feint": 3, "observed": 0,
        "pressure": {k: 0 for k in report.PRESSURE}, "attacks": [], "losses": [],
        "chains": [dict(at=21, move=1200+4*index, phase=2 if closing else 0, warnings=14,
                        open=37, close=44 if closing else 62, available=39 if mode not in ("BOW", "SHIELD") else -1)]
    }
    if attack:
        result["attacks"].append(dict(tick=43, arrow=mode == "BOW", charge=1, dealt=0 if mode == "BOW" else 6))
    result["pressure"].update(beats=2, contacts=1, wounds=0)
    return result


def pair():
    return {(i, style): trial(i, style) for i in (0, 1) for style in report.LANES}


def raw(rows):
    prefix = "[12:00:00] [Server thread/INFO] (Minecraft) [STDOUT]: COURT "
    return "\n".join(prefix+json.dumps(r) for r in rows)


class OutcomeTests(unittest.TestCase):
    def test_every_role_is_mandatory_exactly_once_and_from_the_server(self):
        group = pair()
        lines = raw(group.values())
        self.assertEqual(group, report.parse(lines, 0))
        for bad in (lines+"\n"+lines, raw(list(group.values())[:-1]),
                    lines.replace("Server thread", "Render thread"), lines.replace('"mark"', '"mark":42,"mark"')):
            with self.assertRaises(ValueError):
                report.parse(bad, 0)
        with self.assertRaises(ValueError):
            report.parse(lines, 2)

    def test_contested_or_early_exit_is_not_a_clear(self):
        for changes in (dict(hpStart=512), dict(masterStart=6), dict(credited=True),
                        dict(result="master"), dict(ticks=1079), dict(mark=9),
                        dict(restored=float("nan")), dict(masterLoss=7), dict(hpEnd=18)):
            with self.subTest(changes=changes), self.assertRaises(ValueError):
                report.score(dict(trial(), **changes))
        end = trial(mode="FINISH")
        self.assertTrue(report.score(end)["credited"])
        with self.assertRaises(ValueError):
            report.score(dict(end, credited=False))

    def test_actual_loss_time_has_a_terminal_hit(self):
        row = trial()
        row.update(ticks=74, hpEnd=0, losses=[dict(tick=73, amount=20)], result="guest")
        score = report.score(row)
        self.assertAlmostEqual(3.7, score["seconds"])
        self.assertEqual("Loss 3.70s", report.endpoint(score))
        self.assertEqual(73, score["firstLoss"])
        with self.assertRaises(ValueError):
            report.score(dict(row, losses=[dict(tick=74, amount=20)]))

    def test_one_earned_window_survives_multiple_attacks(self):
        row = trial()
        row["attacks"].append(dict(tick=57, arrow=False, charge=.99, dealt=1))
        row.update(masterEnd=2193, masterLoss=7)
        scored = report.score(row)
        self.assertEqual((1, 1, 1, 1, 1, 2),
                         tuple(scored[k] for k in ("recoveries", "clean", "ready", "attempted", "converted", "attacks")))
        self.assertEqual(1, scored["bladeMisses"])
        self.assertEqual(1, scored["contacts"])
        self.assertEqual(0, scored["techniqueWounds"])

    def test_no_credit_for_reaching_safety_after_taking_the_cut(self):
        for tick, clean in ((26, 0), (37, 0), (39, 1)):
            scored = report.score(dict(trial(), hpEnd=18, losses=[dict(tick=tick, amount=2)]))
            self.assertEqual((clean, 0, 0), (scored["clean"], scored["ready"], scored["converted"]))
        self.assertEqual(0, report.score(trial(mode="BOW"))["converted"])
        self.assertEqual(0, report.score(trial(mode="SHIELD"))["ready"])

    def test_a_missed_or_cancelled_recovery_is_preserved(self):
        row = trial()
        row["attacks"][0]["dealt"] = 0
        row.update(masterEnd=2200, masterLoss=0)
        row["chains"].append(dict(at=100, move=1200, phase=0, warnings=10, open=-1, close=-1, available=-1))
        scored = report.score(row)
        self.assertEqual((1, 1, 0, 1, 1),
                         tuple(scored[k] for k in ("recoveries", "attempted", "converted", "repeated", "unique")))
        row["chains"][1]["available"] = 109
        with self.assertRaises(ValueError):
            report.score(row)

    def test_after_a_guest_attack_only_the_next_twelve_ticks_count(self):
        for tick, expected in ((43, 0), (44, 1), (55, 1), (56, 0)):
            scored = report.score(dict(trial(), hpEnd=19, losses=[dict(tick=tick, amount=1)]))
            self.assertEqual(expected, scored["retaliations"])
        row = trial(mode="HUG")
        row["attacks"][0]["tick"] = 1077
        self.assertEqual(0, report.score(row)["exposed"])
        row.update(hpEnd=17, losses=[dict(tick=1078, amount=3)])
        self.assertEqual(1, report.score(row)["retaliations"])

    def test_impossible_blade_results_and_illegal_kit_changes_fail(self):
        for update in (dict(beats=0), dict(wounds=2), dict(catches=1), dict(blocks=2)):
            row = trial()
            row["pressure"].update(update)
            with self.assertRaises(ValueError):
                report.score(row)
        for update in (dict(arrow=True), dict(charge=.6), dict(tick=-1)):
            row = trial()
            row["attacks"][0].update(update)
            with self.assertRaises(ValueError):
                report.score(row)

    def test_checkpoints_do_not_extend_a_dead_guests_fight(self):
        rows = pair()
        rows[0, "READ"].update(result="guest", ticks=105, hpEnd=0, losses=[dict(tick=104, amount=20)])
        points = list(report.timeline(report.Run("sample", {}, rows)))
        self.assertEqual(14*len(report.CHECKPOINTS), len(points))
        self.assertNotIn("FINISH", {p["mode"] for p in points})
        ember = [p for p in points if p["mode"] == "READ" and p["school"] == "ember"]
        self.assertEqual(("active", 20), (ember[0]["status"], ember[0]["hp"]))
        self.assertEqual(("guest", None, 105), (ember[-1]["status"], ember[-1]["hp"], ember[-1]["observedTicks"]))

    def test_the_fresh_start_cannot_be_pooled_with_a_late_counter(self):
        first = report.Run("earlier", {}, pair())
        later = report.Run("current", {}, copy.deepcopy(first.rows))
        self.assertEqual(14, len(report.paired(first, later)))
        with TemporaryDirectory() as temp:
            out = Path(temp)
            report.write(out, later, first)
            self.assertEqual(15, len((out/"Master-outcomes.tsv").read_text().splitlines()))
            self.assertEqual(3, len((out/"Master-finishes.tsv").read_text().splitlines()))
            self.assertEqual(15, len((out/"Master-matched.tsv").read_text().splitlines()))
            text = (out/"Master-outcomes.md").read_text(encoding="utf-8")
            self.assertIn("2/16 schools", text)
            self.assertIn("Alive ≥ 54.00s", text)
            self.assertIn("Clear 2.20s", text)
        later.rows[1, "READ"]["masterMax"] = 512
        with self.assertRaises(ValueError):
            report.paired(first, later)

    def test_a_changed_finish_cannot_enter_matched_results(self):
        early = report.Run("old", {}, pair())
        later = report.Run("current", {}, pair())
        for i in (0, 1):
            later.rows[i, "FINISH"].update(format=2, held=22)
        self.assertEqual(14, len(report.paired(early, later)))
        self.assertTrue(all(a["mode"] == b["mode"] != "FINISH" for a, b in report.paired(early, later)))
        self.assertEqual(later.rows, report.parse(raw(later.rows.values()), 0))
        with TemporaryDirectory() as temp:
            report.write(Path(temp), later, early)
            text = (Path(temp)/"Master-outcomes.md").read_text(encoding="utf-8")
            self.assertIn("stayed close behind a shield", text)
        later.rows[0, "READ"]["format"] = 2
        with self.assertRaises(ValueError):
            report.paired(early, later)

    def test_shield_riposte_has_to_be_earned(self):
        base = dict(trial(mode="FINISH"), format=2, held=22)
        self.assertEqual(1, report.score(base)["converted"])
        for change in (dict(held=0), dict(attempts=1), dict(format=3), dict(format=True),
                       dict(attacks=[dict(tick=38, arrow=False, charge=1, dealt=6)]),
                       dict(chains=[dict(base["chains"][0], available=-1)])):
            with self.subTest(change=change), self.assertRaises(ValueError):
                report.inspect(dict(base, **change))
        mixed = pair()
        mixed[0, "FINISH"] = base
        with self.assertRaises(ValueError):
            report.parse(raw(mixed.values()), 0)

    def test_uneven_start_is_diagnostic_only(self):
        uneven = pair()
        uneven[0, "CIRCLE"].update(masterStart=8250, masterMax=8250, masterEnd=8250)
        receipt = raw(uneven.values())
        self.assertEqual(uneven, report.trial_events(receipt, 0))
        with self.assertRaisesRegex(ValueError, "Master health varied"):
            report.parse(receipt, 0)
        with self.assertRaises(ValueError):
            report.trial_events(raw(list(uneven.values())[:-1]), 0)

    def test_legacy_zero_damage_is_numeric(self):
        key = (0, "READ")
        row = dict(school="ember", response="READ", hp="0.0", ticks=442, losses=0, chains=4,
                   consecutive=0, first20=-1, returned=2, returnedOf=2, swings=2, arrow=0, sequence="")
        from types import SimpleNamespace
        old = SimpleNamespace(head="early", launch="unknown", rows={key: row}, pressure={})
        scored = report.older_score(old, key)
        self.assertEqual(0, scored["lost"])
        self.assertIsNone(scored["stopped"])


if __name__ == "__main__":
    unittest.main()
