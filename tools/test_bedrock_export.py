#!/usr/bin/env python3
"""Unit tests for Wildercord Bedrock pack & Geyser mappings exporter."""

import hashlib
import json
import pathlib
import tempfile
import unittest
from unittest import mock
import uuid
import zipfile

import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import bedrock_export as be  # noqa: E402


class BedrockExportTest(unittest.TestCase):
    def test_school_town_and_passenger_entities(self):
        for key, carrier in {
            "road_coach": "minecart", "hour_coach": "minecart", "street_seat": "minecart",
            "swan_seat": "birch_boat", "paper_launch": "birch_boat",
            "twelfth_boat": "oak_boat", "rainfish": "tropical_fish",
            "oathhold_citizen": "villager", "sect_member": "wandering_trader",
        }.items():
            with self.subTest(key=key):
                self.assertEqual("minecraft:" + carrier, be.guess_entity_carrier(key))

    def test_deterministic_uuids(self):
        u1 = be.det_uuid("wildercord.bedrock.rp.header")
        u2 = be.det_uuid("wildercord.bedrock.rp.header")
        self.assertEqual(u1, u2)
        self.assertEqual(str(uuid.UUID(u1)), u1)
        self.assertNotEqual(u1, be.det_uuid("wildercord.bedrock.bp.header"))

    def test_new_content_keeps_old_model_numbers_and_solid_states(self):
        old = {"items": {"z": {"customModelData": 10000}},
               "runes": {"a": {"customModelData": 10001}},
               "blocks": {"q": {"solid": True, "javaCarrierState": be.note_block_state_for_index(0)},
                          "fern": {"solid": False, "javaCarrierState": "minecraft:fern"}}}
        slots = be.BridgeSlots(old)
        self.assertEqual(slots.model("items", "a"), 10002)
        self.assertEqual(slots.model("items", "z"), 10000)
        self.assertEqual(slots.model("runes", "a"), 10001)
        self.assertEqual(slots.note("a"), be.note_block_state_for_index(1))
        self.assertEqual(slots.note("q"), be.note_block_state_for_index(0))
        self.assertEqual(slots.note("a"), be.note_block_state_for_index(1))
        old["runes"]["a"]["customModelData"] = 10000
        with self.assertRaises(ValueError):
            be.BridgeSlots(old)

    def test_archive_metadata_is_independent_of_clock_order_and_platform(self):
        with tempfile.TemporaryDirectory() as temp:
            first = pathlib.Path(temp) / "a.zip"
            second = pathlib.Path(temp) / "b.zip"
            be.write_archive(first, {"two": b"2", "one": b"1"})
            be.write_archive(second, {"one": b"1", "two": b"2"})
            self.assertEqual(first.read_bytes(), second.read_bytes())
            with zipfile.ZipFile(first) as zf:
                self.assertEqual(zf.namelist(), ["one", "two"])
                for info in zf.infolist():
                    self.assertEqual(info.date_time, (1980, 1, 1, 0, 0, 0))
                    self.assertEqual(info.create_system, 3)
                    self.assertEqual(info.compress_type, zipfile.ZIP_DEFLATED)

    def test_recorded_lines_require_one_individually_stoppable_voice_event(self):
        with tempfile.TemporaryDirectory() as tmp:
            assets = pathlib.Path(tmp)
            path = assets / "performances.json"
            bank = {"lines": {"guard/gate": {"event": "voice_guard_gate"}}}
            path.write_text(json.dumps(bank), encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "guard/gate"):
                be.recording_keys(assets, {})
            event = "wildercord.voice_guard_gate"
            clip = {"name": "sounds/wildercord/voice/en_us/guard/gate"}
            good = {event: {"sounds": [clip]}}
            self.assertEqual(be.recording_keys(assets, good), {event})
            with self.assertRaisesRegex(ValueError, "guard/gate"):
                be.recording_keys(assets, {event: {"sounds": [clip, clip]}})
            bank["lines"]["guard/door"] = bank["lines"]["guard/gate"]
            path.write_text(json.dumps(bank), encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "Duplicate voice"):
                be.recording_keys(assets, good)

    def test_voice_pack_covers_every_recorded_line_and_matches_the_addon(self):
        root = be.repo_root()
        assets = root / "src/main/resources/assets/wildercord"
        lines = be.read_json(assets / "performances.json")["lines"]
        events = be.read_json(assets / "sounds.json")
        mapping = root / "src/main/resources/wildercord-bedrock-mappings.json"
        old = mapping.read_bytes(), mapping.stat().st_mtime_ns
        with tempfile.TemporaryDirectory() as tmp:
            out = pathlib.Path(tmp)
            result = be.build_pack(root, out, include_sounds=True, update_bundle=False)
            self.assertEqual(result["recordings"], len(lines))
            self.assertGreater(len(lines), 0)
            with zipfile.ZipFile(result["rp_mcpack"]) as pack, zipfile.ZipFile(result["mcaddon"]) as addon:
                table = json.loads(pack.read("sounds/sound_definitions.json"))["sound_definitions"]
                self.assertEqual(len(table), result["sounds"])
                for line in lines.values():
                    event = line["event"]
                    source = events[event]["sounds"][0]
                    sample = source["name"] if isinstance(source, dict) else source
                    relative = sample.removeprefix("wildercord:")
                    audio = table["wildercord." + event]["sounds"]
                    self.assertEqual([a["name"] for a in audio], ["sounds/wildercord/" + relative])
                    clip = pack.read(audio[0]["name"] + ".ogg")
                    self.assertEqual(clip, (assets / "sounds" / (relative + ".ogg")).read_bytes())
                for name in pack.namelist():
                    self.assertEqual(pack.read(name), addon.read("wildercord_rp/" + name), name)
            original = {p.name: (hashlib.sha256(p.read_bytes()).digest(), p.stat().st_mtime_ns)
                        for p in out.iterdir()}
            be.build_pack(root, out, include_sounds=True, update_bundle=False)
            self.assertEqual(original, {p.name: (hashlib.sha256(p.read_bytes()).digest(), p.stat().st_mtime_ns)
                                        for p in out.iterdir()})
            self.assertEqual(old, (mapping.read_bytes(), mapping.stat().st_mtime_ns))

    def test_failed_validation_does_not_replace_working_outputs(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = pathlib.Path(tmp)
            names = ("wildercord-bedrock-rp.mcpack", "wildercord-bedrock.mcaddon", "wildercord-geyser-mappings.json")
            for name in names:
                (out / name).write_bytes(b"previous")
            with mock.patch.object(be, "validate_outputs", return_value=["missing pack dependency"]):
                with self.assertRaisesRegex(ValueError, "missing pack dependency"):
                    be.build_pack(be.repo_root(), out, include_sounds=False, update_bundle=False)
            self.assertEqual({p.name: p.read_bytes() for p in out.iterdir()},
                             {name: b"previous" for name in names})

    def test_export_builds_valid_console_ready_pack(self):
        root = be.repo_root()
        with tempfile.TemporaryDirectory() as tmp:
            summary = be.build_pack(root, pathlib.Path(tmp), include_sounds=False, update_bundle=False)
            self.assertTrue(summary["mappings"].read_bytes() == summary["bundled_mappings"].read_bytes(),
                            "Run tools/bedrock_export.py to update the bundled bridge")
            errors = be.validate_outputs(summary["rp_mcpack"], summary["mcaddon"], summary["mappings"])
            self.assertEqual(errors, [], f"Validation errors: {errors}")

            self.assertGreaterEqual(summary["items"], 300)
            self.assertGreaterEqual(summary["runes"], 700)
            self.assertGreaterEqual(summary["blocks"], 60)
            self.assertGreaterEqual(summary["entities"], 100)
            self.assertLess(summary["rp_mb"], 80.0)

            mappings = json.loads(summary["mappings"].read_text(encoding="utf-8"))
            assets = root / "src/main/resources/assets/wildercord"
            for path in (assets / "items").rglob("*.json"):
                name = path.relative_to(assets / "items").with_suffix("").as_posix()
                self.assertNotEqual(mappings["items"]["wildercord:" + name]["icon"],
                                    "wildercord._fallback", name)
            self.assertEqual(be.resolve_item_texture_relpath(assets, "rune_seal"), "item/placed/rune_seal")
            self.assertEqual(be.resolve_item_texture_relpath(assets, "rune"), "item/rune/silent")
            self.assertIn("wildercord:twine_cord", mappings["items"])
            self.assertIn("wildercord:master_blade/ember", mappings["items"])
            self.assertEqual("minecraft:netherite_sword", mappings["items"]["wildercord:master_blade/ember"]["javaCarrier"])
            self.assertEqual("wildercord:master_blade/ember", mappings["items"]["wildercord:master_blade/ember"]["itemModel"])
            self.assertEqual("minecraft:written_book", mappings["items"]["wildercord:three_bows"]["javaCarrier"])
            self.assertEqual("minecraft:leather", mappings["items"]["wildercord:backpack"]["javaCarrier"])
            self.assertIn("wildercord:self", mappings["runes"])
            self.assertIn("wildercord:wellstone", mappings["blocks"])
            self.assertIn("wildercord:archivist", mappings["entities"])
            self.assertIn("wildercord:sigil", mappings["particles"])

            # Verify no duplicate customModelData ints
            cmds = [v["customModelData"] for v in mappings["items"].values()] + [
                v["customModelData"] for v in mappings["runes"].values()
            ]
            self.assertEqual(len(cmds), len(set(cmds)))

            self.assertEqual(summary["recordings"], 0)
            with zipfile.ZipFile(summary["rp_mcpack"]) as zf:
                self.assertNotIn("sounds/sound_definitions.json", zf.namelist())
                self.assertFalse(any(n.endswith(".ogg") for n in zf.namelist()))
                man = json.loads(zf.read("manifest.json"))
                self.assertEqual(man["format_version"], 2)
                self.assertEqual(man["header"]["min_engine_version"], [1, 21, 0])
                self.assertIn("texts/en_US.lang", zf.namelist())
                # Ensure animated echo_cord texture was normalized to square 16x16
                from PIL import Image
                import io
                with Image.open(io.BytesIO(zf.read("textures/items/wildercord/echo_cord.png"))) as img:
                    self.assertEqual(img.size[0], img.size[1])


if __name__ == "__main__":
    unittest.main()
