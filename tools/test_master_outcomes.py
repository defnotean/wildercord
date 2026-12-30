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


class GroupedPairTests(unittest.TestCase):
    pairs = report.GROUPS["outcomes-tide-dune"]

    def events(self):
        # Plain domain events only, never a fixture manifest or launch result.
        events = []
        for ordinal, name in enumerate(self.pairs, start=1):
            first, entry = report.PAIRS[name]
            events.extend([("start", "setup", entry), ("phase", "run", entry)])
            for school in (first, first+1):
                for mode in report.LANES:
                    row = trial(school, mode)
                    if mode == "FINISH":
                        row.update(format=2, held=20)
                    events.append(("trial", None, raw([row])))
            events.extend([("closed", first, ordinal), ("phase", "cleanup", entry), ("end", "returned", entry)])
        return events

    def test_exact_pair_boundaries(self):
        observed = report.grouped_rows(self.events(), self.pairs)
        self.assertEqual(set(observed), {(i, mode) for i in (10,11,12,13) for mode in report.LANES})

    def test_omitted_or_extra_callbacks_and_stale_closures_fail(self):
        events = self.events()
        for omission in (0, 1, 4, 18, 19, 20, 21, 39, 40, 41):
            with self.subTest(omission=omission), self.assertRaises(ValueError):
                report.grouped_rows(events[:omission]+events[omission+1:], self.pairs)
        for stale in [("closed",12,1), ("closed",10,2), ("closed",12,3)]:
            with self.subTest(stale=stale), self.assertRaises(ValueError):
                report.grouped_rows(events[:39]+[stale]+events[40:], self.pairs)
        with self.assertRaises(ValueError):
            report.grouped_rows(events+[events[-1]], self.pairs)

    def test_no_class_can_supply_rows_for_the_next_world(self):
        events = self.events()
        with self.assertRaises(ValueError):
            report.grouped_rows(events[21:]+events[:21], self.pairs)
        events[3], events[24] = events[24], events[3]
        with self.assertRaises(ValueError):
            report.grouped_rows(events, self.pairs)

    def test_invalid_envelopes_and_a_mismatched_launch_fail(self):
        for token in ("COURT_CLOSED first=10 session=1", "WILDERCORD_NATIVE_SCENE {}"):
            with self.assertRaises(ValueError):
                list(report.group_events(token, "wrong"))
        wrong = '[12:00:00] [Test thread/INFO] (Minecraft) [STDOUT]: WILDERCORD_NATIVE_SCENE {"launchId":"other"}'
        with self.assertRaises(ValueError):
            list(report.group_events(wrong, "expected"))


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

    def test_clean_window_requires_observation_past_the_first_hit(self):
        for tick, result in ((39, "wounded"), (42, "trade"), (43, "trade"), (44, "hit back"),
                             (55, "hit back"), (56, "clean")):
            r = dict(trial(), hpEnd=18, losses=[dict(tick=tick, amount=2)])
            opening, = report.openings(r)
            self.assertEqual((result, 43, 12, 18 if tick <= 55 else 20),
                             tuple(opening[k] for k in ("result","landed","observedAfter","hpAfter")))
            self.assertEqual(1 if tick > 39 else 0, report.score(r)["converted"])

    def test_loss_summaries_distinguish_a_single_sample_from_a_single_tick(self):
        rows = pair()
        a, b = rows[0, "READ"], rows[1, "READ"]
        for r in (a, b):
            r.update(result="guest", ticks=67, hpEnd=0)
        a["losses"] = [dict(tick=66, amount=20)]
        b["losses"] = [dict(tick=66, amount=4), dict(tick=66, amount=16)]
        _,endings=report.counterplay(report.Run("test",{},rows))
        self.assertTrue(endings[0,"READ"]["lethalFirst"])
        self.assertFalse(endings[1,"READ"]["lethalFirst"])
        self.assertEqual(43,endings[1,"READ"]["firstReturn"])
        for tick in (-1, 65):
            bad = dict(a, losses=[dict(tick=tick, amount=20)])
            with self.assertRaises(ValueError):
                report.inspect(bad)

    def test_early_clear_counts_but_a_short_follow_up_at_timeout_is_censored(self):
        r = trial()
        r["chains"][0].update(at=1050, open=1070, available=1072, close=1080)
        r["attacks"][0]["tick"] = 1073
        opening, = report.openings(r)
        self.assertEqual(("censored",6),(opening["result"],opening["observedAfter"]))
        r.update(result="master", credited=True, masterEnd=0, masterLoss=2200)
        self.assertEqual("clear",next(report.openings(r))["result"])
        r.update(result="both", credited=False, hpEnd=0, losses=[dict(tick=1079,amount=20)])
        self.assertEqual("hit back",next(report.openings(r))["result"])

    def test_each_opening_credits_the_first_damaging_swing_at_most_once(self):
        r = trial()
        r["attacks"].append(dict(tick=57, arrow=False, charge=.99, dealt=2))
        r.update(masterLoss=8, masterEnd=2200, restored=8)
        windows,endings=report.counterplay(report.Run("kit",{}, {(0,"READ"):r}))
        self.assertEqual((2,43,6),tuple(windows[0][k] for k in ("attempts","landed","damage")))
        self.assertEqual((1,0,8),tuple(endings[0,"READ"][k] for k in ("clean","retained","regained")))
        r["attacks"][0]["dealt"] = 0
        self.assertEqual(57,next(report.openings(r))["landed"])

    def test_reports_exclude_finishing_starts_and_label_cleanup_limits(self):
        run = report.Run("sample", {}, pair())
        self.assertEqual([],list(report.openings(trial(mode="FINISH"))))
        windows,endings=report.counterplay(run)
        self.assertEqual((14,14), (len(windows),len(endings)))
        self.assertEqual("unavailable",next(w for w in windows if w["mode"]=="BOW")["result"])
        self.assertEqual("unused",next(w for w in windows if w["mode"]=="YIELD")["result"])
        with TemporaryDirectory() as temp:
            out=Path(temp)
            report.write(out, run)
            for name in ("openings","endings"):
                data=(out/f"Master-{name}.tsv").read_text(encoding="utf-8")
                self.assertNotIn("FINISH",data)
                self.assertEqual(15,len(data.splitlines()))
            self.assertIn("37 → 43", (out/"Master-outcomes.md").read_text(encoding="utf-8"))

    def test_health_comparison_separates_matched_modes_and_preserves_missing_attempts(self):
        before, now = report.Run("old",{},pair()), report.Run("new",{},pair())
        before.rows[0,"READ"].update(hpEnd=0, result="guest", ticks=66, losses=[dict(tick=65,amount=20)])
        now.rows[0,"READ"].update(masterEnd=2200, restored=6)
        with TemporaryDirectory() as temp:
            import csv
            out = Path(temp)
            report.write(out,now,before)
            with (out/"Master-matched-health.tsv").open(encoding="utf-8") as source:
                rows = list(csv.DictReader(source, delimiter="\t"))
            self.assertEqual(14,len(rows))
            self.assertFalse(any(r["mode"]=="FINISH" for r in rows))
            r = next(r for r in rows if r["school"]=="ember" and r["mode"]=="READ")
            self.assertEqual(("True","False","6","0","65",""), tuple(r[k] for k in
                ("oldLethalFirst","newLethalFirst","oldRetained","newRetained","oldFirstLoss","newFirstLoss")))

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
