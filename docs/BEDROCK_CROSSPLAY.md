# Wildercord Bedrock & Console Crossplay Guide (Java 26.3 + Bedrock / Xbox / PlayStation / Switch)

Wildercord provides a Bedrock bridge for the Fabric `26.3` server. Read the gameplay limitations and test both clients before deployment.

1. **Bedrock Resource Pack & Add-on (`tools/bedrock_export.py`)**
   - `artifacts/bedrock/wildercord-bedrock-rp.mcpack` is the resource pack served through Geyser.
   - `artifacts/bedrock/wildercord-bedrock.mcaddon` (Resource Pack + Behavior Pack bundle for Bedrock players who also want to install/preview locally).
2. **Fabric Server-Side Bedrock Bridge (`dev.wildercord.bedrock`)**
   - Bypasses Fabric Registry Sync disconnects for Floodgate/Geyser sessions while keeping Java Registry Sync enforced for Java clients.
   - Rewrites outbound packets (items, per-rune `wildercord:rune_*` models, blocks, chunk palettes, entities, custom codecs/particles, block entities, and menus) for identified Bedrock recipients.
   - Provides controller- and touch-friendly **Cumulus Forms** (`/wc`) plus chest menu bridges.
3. **Wildercord Geyser Translator Extension (`bedrock-translator/geyser-extension`)**
   - Registers items, runes, and solid `note_block` block overrides in Geyser using the mappings paired with `wildercord-bedrock-rp.mcpack`.

---

## 1. Generating / Updating the Bedrock Pack & Extension

Run the exporter and its tests from the project root.

```bash
python tools/bedrock_export.py
python -m unittest tools/test_bedrock_export.py -v
```

The default export updates these files.
- `artifacts/bedrock/wildercord-bedrock-rp.mcpack`
- `artifacts/bedrock/wildercord-bedrock.mcaddon`
- `artifacts/bedrock/wildercord-geyser-mappings.json`
- `src/main/resources/wildercord-bedrock-mappings.json`

To compare a candidate without changing the bundled mappings or the normal output directory, run `python tools/bedrock_export.py --no-update-bundle --output-dir <scratch-folder>`. The default includes audio. `--no-sounds` creates a smaller, silent pack and omits the voice bank. Check the reported recording count, pack sizes and mapping files. Validation compares the embedded resource pack, manifest versions and dependency UUIDs, and verifies the declared voice events and samples. A successful export establishes archive consistency only.

Build the main Fabric mod JAR and the Geyser extension JAR on the build host with Java 25 for Loom and Java 21+ for the extension.

```bash
./gradlew test build
gradle -p bedrock-translator/geyser-extension jar
```

---

## 2. Server Setup (Fabric 26.3)

Install into your Fabric `26.3` server's `mods/` folder:
- The Wildercord JAR from the same revision as the generated packs and extension
- `fabric-api` (`>= 0.161.0+26.3`)
- `Geyser-Fabric` (`2.12.1-b1308` or matching `26.3` build)
- `Floodgate-Fabric` (`2.2.7-b69` or matching `26.3` build)

Configure Geyser (`config/Geyser-Fabric/`):
1. Copy `wildercord-geyser-extension.jar` into `config/Geyser-Fabric/extensions/`.
2. Copy `wildercord-bedrock-rp.mcpack` into `config/Geyser-Fabric/packs/`.
3. In `config/Geyser-Fabric/config.yml`:
   - Set `remote.auth-type: floodgate` (keeps `online-mode=true` on the Java server so both Java premium players and console/Xbox Live players authenticate cleanly).
   - Set `gameplay.enable-custom-content: true`.
   - Set `bedrock.transport: both` (enables both classic **RakNet** UDP on `bedrock.port: 19132` for consoles/BedrockConnect DNS AND **NetherNet** WebRTC on `bedrock.webrtc-port: 19133`).
4. Forward **UDP ports `19132` and `19133`** on your firewall/router (or add a **UDP** tunnel on Playit.gg pointing to `127.0.0.1:19132` for Bedrock alongside your TCP `25565` tunnel for Java).

---

## 3. How Console Players Join (Xbox, PlayStation & Nintendo Switch)

Consoles do not have a built-in **Add Server** button. Use either method below — neither modifies the console and both auto-download the Wildercord Resource Pack upon joining.

### Option A: FriendConnect / MCXboxBroadcast (Recommended — Zero Console Network Edits)
1. Install Geyser's **MCXboxBroadcast** extension alongside `wildercord-geyser-extension.jar` in `config/Geyser-Fabric/extensions/`, and sign in with a dedicated Microsoft account added as a friend by your console players.
2. Console players open Minecraft → **Friends** tab → join the server directly with one click (works on Xbox, PS4/PS5, Nintendo Switch, iOS, Android, and Windows).

### Option B: BedrockConnect DNS Method
1. On **Xbox / PlayStation / Switch**, open Internet Settings → **Manual DNS**:
   - **Primary DNS:** Public BedrockConnect DNS IP (check https://github.com/Pugmatt/BedrockConnect for the currently active DNS IPs)
   - **Secondary DNS:** `1.1.1.1` (Cloudflare) or `8.8.8.8` (Google)
2. Launch Minecraft → open **Servers** → join any Featured Server (such as The Hive).
3. In the BedrockConnect server list menu that opens, choose **Connect to a Server**, enter your server's IP/domain and Bedrock **UDP port `19132`**, accept the Resource Pack prompt, and join.

> **Troubleshooting pack downloads**
> Place `wildercord-bedrock-rp.mcpack` in `config/Geyser-Fabric/packs/`. A new pack built under the same mod version keeps its UUID and version. A client with an older cached copy may need to remove that cached pack and accept it again. Verify a known recording before testing longer sessions.

---

## 4. Controls & Features for Bedrock / Console Players

- **Cast Active Spell:** Hold a Cord in your main hand and press **Use / Right-Click** (`LT` / `L2` / `ZL` on controller), or run `/wc cast`.
- **Open Wildercord Magic Hub:** **Sneak + Use** while holding a Cord, or run `/wc`. From the controller-friendly form menu you can:
  - Cast or switch between all 5 spell slots
  - Weave learned runes into any spell slot
  - Open the **9-slot Cord / Gear / Backpack equipment chest bridge** (`/wc equip`)
  - Open your worn **Backpack** (`/wc backpack`)
  - View and accept **Oathhold Guild Request Board** contracts (`/wc board`)
  - Inspect Heart Circle, Condensed Mana, Grimoire count, and Aura breakthrough status
- The Fabric server runs quests, relationships, patrols, attack timing and loot. A resource pack by itself cannot run that logic in a standalone Bedrock world.

### Conversations and private choices

Use an empty hand on a free resident. At a merchant or the guild desk, crouch and use an empty hand for a personal visit. Normal use still opens the shop or board. You can also speak to students. A busy or sleeping character may ask you to come back. Passing a street conversation never opens a form.

| Control | Result |
| --- | --- |
| `/wc talk` | Show the current offer again without repeating its consequences. |
| `/wc talk text` | Keep the world visible with private chat replies. |
| `/wc talk buttons` | Use Cumulus buttons for direct conversations when available. |
| `/wc reply <turn> <number>` | Use the turn code and number in your private message. Numbers begin at 1. Use 0 to leave. |
| `/wc cues plain` | Substitute vanilla material sounds for guard and training cues. Speech uses captions. Useful with a silent or outdated pack. |
| `/wc cues pack` | Use custom combat sounds and recorded lines from the installed pack. |

These choices apply to the current session. The server rechecks the visitor, nearby speaker, visibility and live story state. A turn expires after 90 seconds at normal tick speed. Stepping away, taking a combat hit or opening a container can end a visit sooner. Closing a form leaves the conversation. If a form cannot be delivered, check private chat. A compatible visitor without the custom Java conversation channel also receives the private text interface. Normal Java login and registry requirements still apply.

**Voices and combat.** A listener receives at most one foreground recording at once. A private answer takes priority over street chatter. A late listener gets the caption without replaying a recording from its start. Unrecorded lines use text. The bridge cannot animate lips or seek through recorded speech on the vanilla carrier. Bedrock forms are modal. Use text mode for walking conversations.

Watchmen show a glint at the live polearm. A blue or green glint indicates readiness, amber signals an attack preparation, and pale gold marks the active stroke. A retreat softens to grey-blue. Knights show their house colour at the leading edge during preparation. A visible summons above an idle officer is private to its addressee. Markers are capped in crowds. Physical contact and damage still come from the normal server combat system.

**Cross-client check.** Use a separate test world and two visitors. Talk to a resident and ask about their day. Reopen the turn, choose an answer, and try the previous number again with its old turn code. Have the second visitor try that same code during their own conversation. Walk behind a wall before answering once more. Neither visitor should be able to advance a stale or foreign turn. Test a private recorded line next to a bystander, walk in midway through a street exchange, then compare the two sound settings during a patrol response. Check with actual Bedrock hardware for controller focus, captions, packet translation, resource pack caching and stop-sound behaviour. The Java fixture `dev.wildercord.bedrock.VisitorConversationTest` exercises simulated listeners and guard packets in a Java world.

### Known Bedrock Translation Adaptations
- **Custom client screens** (`CordScreen`, `RuneCatalogScreen`, etc.) open via `/wc` native **Cumulus Forms** and chest menu bridges instead of modded Java widgets.
- **Fusion Altar** uses a 9-slot chest bridge with three rune slots, a catalyst, an output and a fuse control.
- **Custom 3D modded entities** (Shrine Cats, Thalassor, Sword Masters, wildlife) use mapped vanilla entity geometry models (`cat`, `fox`, `vindicator`, `dolphin`, `iron_golem`, etc.) while keeping their full server-side AI, stats, loot, and names.
- **Custom client shader particles** map to closest vanilla particles (`enchant`, `end_rod`, `flame`, `cherry_leaves`, etc.).
