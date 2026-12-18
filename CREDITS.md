# Credits

Wildercord is released under the [MIT License](LICENSE).

## Contributors & Special Thanks

- **MissToasted** — Building, testing, world design, and expansion support for **Wildercord** and **Oathhold**, including schematic residences (`house1.schem` and `house2.schem`) bundled in the Oathhold outer ward.

## Asset & Tooling Provenance

- **Procedural sound synthesis:** `tools/sound_art.py` synthesises Wildercord's harmonised cast, impact, circle, beam, shield, and Domain sound kit in-repo.
- **Generated textures, models, recipes, and language:** `tools/generate_assets.py` (with supporting generators under `tools/`) produces rune icons, ring emblems, recipes, advancements, and localization entries deterministically from source definitions.
- **Articulated boss & creature rigs:** Blockbench `.geo.json` and `.animation.json` rigs authored via repository build scripts under `art/blockbench/` (including `kharvok`, `vaelkhor`, `nyxara`, `archivist`, `cinder_warden`, and `thalassor`).
- **3D reference workflow:** Tripo-assisted visual reference captures were used during design review; runtime in-game geometry and textures are shipped exclusively as clean Blockbench/voxel assets under `src/main/resources/assets/wildercord/`.
