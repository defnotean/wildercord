#!/usr/bin/env python3
"""Unit tests for Wildercord Bedrock pack & Geyser mappings exporter."""

import json
import pathlib
import tempfile
import unittest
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

            with zipfile.ZipFile(summary["rp_mcpack"]) as zf:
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
