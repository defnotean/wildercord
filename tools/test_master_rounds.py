"""Validate the separation of late starts, camera clocks and real shield input."""
import unittest

try:
    from . import master_rounds as rounds
except ImportError:
    import master_rounds as rounds


def records(sound):
    def state(method, tick, blocked, offered, accepted, turned):
        word = str(blocked).lower()
        disable = str(turned > 0).lower()
        return (f"RIM {method} State[now={tick}, technique=1203, edge=13, remaining=11, blocking={word}, "
                f"disabled={disable}, accepted={accepted}, offered={offered}, turned={turned}, hp=160.0]")
    for method in ("held", "release"):
        yield state(method, 20, True, 0, 0, 0)
        yield state(method, 60, True, 1, 2, 0)
        if method == "release":
            yield state(method, 62, False, 1, 2, 0)
        yield state(method, 71, method == "release", 1, 3, int(method == "held"))
    for i, name in enumerate(rounds.SCHOOLS):
        for p in (1, 2):
            yield (f"RETURN {i} {name} phase={p} observed=232 started=2 locked=5 flips=2 moving=232 hp=379.2 "
                   "pressure=Result[blocks=0, binds=0, catches=0, adjusted=0, approaches=0, beats=4, "
                   "contacts=3, wounds=2, changed=1] sequence=1200@20,1201@60,")
        if sound:
            for n in range(45):
                yield f"SLEEVE frame return_{i:02d}_{n:03d} {n*50_000_000} {200*(n+1)} {name} phase=1 78 Frame[test]"
            yield (f"RETURN_LENS {i} {name} phase=1 frames=45 beats=2 contacts=1 wounds=1 hpLost=42.1 ages=5-49")


def fixture(sound):
    return "\n".join("[00:00:03] [Render thread/INFO] (Minecraft) [STDOUT]: "+s for s in records(sound))


class MasterRoundsTest(unittest.TestCase):
    def test_cameras_are_optional_but_complete(self):
        for sound in (False, True):
            bouts, views, rim = rounds.trials(fixture(sound))
            self.assertEqual(len(bouts), 32)
            self.assertEqual(len(views), 16 if sound else 0)
            self.assertEqual(rim["held"][-1]["turned"], "1")
            if sound:
                self.assertTrue(views[4, 1]["audioAdvanced"])
                self.assertEqual(views[15, 1]["ms"], 2200)

    def test_reject_missing_phase_incomplete_camera_or_invalid_shield_results(self):
        source = fixture(True)
        for old, replacement in [("RETURN 14 dawn", "SAMPLE 14 dawn"), ("RETURN 14 dawn", "RETURN 13 echo"),
                                 ("RETURN_LENS 1 gale", "OTHER_LENS 1 gale"), ("return_04_008", "return_04_006"),
                                 ("return_04_008", "return_04_103"), ("frames=45", "frames=46"),
                                 ("wounds=2", "wounds=4"), ("remaining=11", "remaining=4"),
                                 ("accepted=3, offered=1, turned=1", "accepted=3, offered=1, turned=0"),
                                 ("RIM release State[now=62", "OTHER release State[now=62")]:
            with self.subTest(field=old), self.assertRaises(ValueError):
                rounds.trials(source.replace(old, replacement))


if __name__ == "__main__":
    unittest.main()
