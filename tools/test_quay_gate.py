"""Routing and evidence checks only. No Minecraft launch in this suite."""
import json
import sys
import unittest
from pathlib import Path
from tempfile import TemporaryDirectory

sys.path.insert(0, str(Path(__file__).resolve().parent / "native"))
import launch_two_clients as gate


class QuayTest(unittest.TestCase):
    def setUp(self):
        self.quay = gate.selection("quay", "quay")
        self.identity = {"hostUuid": gate.PROFILES["host"][1], "peerUuid": gate.PROFILES["peer"][1]}
        self.procs = {"host": 1, "peer": 2}

    def test_exact_contract(self):
        data = gate.load_contract(gate.ROOT, self.quay)
        self.assertEqual(data["cases"], ["two_readers", "one_promise", "return_to_curios"])
        self.assertEqual(data["limits"]["maxTimeoutSeconds"], 600)
        self.assertEqual(data["limits"]["maxJvms"], 2)
        self.assertNotEqual(*self.identity.values())
        all_clients = json.loads((gate.ROOT / "src/gametest/resources/fabric.mod.json").read_text(encoding="utf-8"))
        self.assertNotIn(data["entrypoint"], all_clients["entrypoints"]["fabric-client-gametest"])

    def test_local_artifact_length_does_not_alter_digest(self):
        import hashlib
        import os
        with TemporaryDirectory() as out:
            base = Path(out)
            long_path = base / ("w" * 115) / ("c" * 119) / "cache.jar"
            disk = Path("\\\\?\\" + str(long_path)) if os.name == "nt" and len(long_path.drive) == 2 else long_path
            disk.parent.mkdir(parents=True)
            try:
                disk.write_bytes(b"ledger")
                self.assertEqual(gate.digest(long_path), hashlib.sha256(b"ledger").hexdigest())
            finally:
                disk.unlink(missing_ok=True)
                disk.parent.rmdir()
                disk.parent.parent.rmdir()

    def test_original_suites_stay_separate(self):
        self.assertEqual(len(gate.selection()["cases"]), 54)
        for args in [("quay", "aura"), ("quay", "quay", gate.MOON_CASE),
                     ("moon", "quay"), ("cast-receipt", "quay"), ("quay", "quay", None, "front_oblique")]:
            with self.subTest(args=args), self.assertRaises(ValueError):
                gate.selection(*args)

    def test_ceiling_and_both_profiles(self):
        args = gate.parse_args(["quay.json", "--output", "build/native", "--suite", "quay", "--profile", "quay"])
        self.assertEqual(args.timeout, 600)
        for role in ("host", "peer"):
            name, identifier = self.quay["profiles"][role]
            flags = gate.command({"args": [], "jvm": [], "classpath": []}, role, Path("game"), Path("ipc"),
                                 self.identity, 600, self.quay)
            self.assertEqual(flags[flags.index("--uuid")+1], identifier)
            self.assertEqual(flags[flags.index("--username")+1], name)
            self.assertIn("-Xmx2G", flags)
            self.assertIn("-Dwildercord.mp.role="+role, flags)

    def test_no_other_readers_book_or_stale_identity(self):
        first = dict(self.identity, role="host", pid="1", case="two_readers", viewer=self.identity["hostUuid"],
                     other=self.identity["peerUuid"], ownLetter="true", otherLetter="false", actors="2", link="1", tick="24")
        with TemporaryDirectory() as out:
            ipc = Path(out)
            for key, value in {"otherLetter": "true", "viewer": self.identity["peerUuid"], "pid": "2",
                               "ownLetter": "false", "actors": "1", "link": "2", "case": "one_promise"}.items():
                with self.subTest(key=key):
                    wrong = {**first, key: value}
                    (ipc / "host-two_readers.properties").write_text("".join(f"{k}={v}\n" for k, v in wrong.items()))
                    with self.assertRaisesRegex(ValueError, "mismatched "+key):
                        gate.validate_quay(ipc, self.identity, self.procs)


if __name__ == "__main__":
    unittest.main()
