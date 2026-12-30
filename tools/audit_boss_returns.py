"""Check the personal reward registry against the source and optionally print a review sheet."""
import argparse
import json
import re
from pathlib import Path

DEFAULT = Path(__file__).resolve().parents[1]
BASE = Path("src/main/java/dev/wildercord")
CITY = "world/sites/oathhold/"
EVENTS = {"RiftSiege", "Tribulation", "InnRaid"}
HELPERS = {"Guardians", "BedrockPacketTranslatorMixin", "DungeonBoss", "EliteMonster"}
GROUPS = {"giant": "Giants", "thalassor": "ThalassorBoss", "nyxara": "NyxaraBoss",
          "kharvok": "KharvokBoss", "vaelkhor": "VaelkhorBoss",
          **{cat: "ShrineCat" for cat in ("odie", "yuki", "freya", "kuro")}}
REGIONAL = {
    "SKIFF": ("ferryman", "last_crossing", "wildbloom petals"),
    "DIVIDER": ("cartographer", "glass_cartographer", "bottled gales"),
    "FORKS": ("hollowbell", "hollow_bell", "geode grit"),
    "BELLOWS": ("kilnwidow", "kiln_widow", "cinder ash"),
}
TRIAL = {
    "GAUNTLET": ("crucible", "Crucible Greathammer or Forgeheart Censer"),
    "MASK": ("eclipse", "Eclipse Twinblade or Astrolabe Dial"),
    "SHIELD": ("leyline", "Sovereign Halberd or Leyline Bell Charm"),
}
CATS = {"PORCELAIN": "Resistance", "MITT": "Regeneration and fire resistance",
        "FAN": "Absorption and haste", "CRESCENT": "Speed, strength, night vision and sanctuary taming"}
SIDE = {"FIREFLIES": "Help three people", "MILEPOST": "Return all eight letters"}
EXTRA = {"DIVIDER": "First Rain", "QUILL": "First Rain", "RODS": "Pocket Monsoon", "CANTEEN": "Pocket Monsoon"}


# WardVoice, field conversation, player ledger, native scene and unit test.
# New routes must be added here before they appear in the coverage table.
VISITS = {
    "GAUNTLET": ("A whistle in the flue", "RelicPress", "RelicTable", "RelicBook", "RelicJourneyTest",
                 "RelicBookTest", "relic.hana.open",
                 "Work with an Assayer. Reproduce the fireplace signal in a quiet vent to request the hammer or censer on a future earned claim."),
    "MASK": ("A tailor's reply", "RelicPress", "RelicTable", "RelicBook", "RelicPrismTest",
             "RelicBookTest", "relic.niko.open",
             "Weave a sample with a Netweaver and recover a step at the prism. Choose the blade or dial for one share and tell each person what happened."),
    "SHIELD": ("A gap in the roll", "RelicPress", "RelicTable", "RelicBook", "RelicRollTest",
               "RelicBookTest", "relic.mara.open",
               "Make a practice sword with a Tutor. Learn the procession or the cradle bow to request the halberd or bell on one future claim."),
    "ANTLERS": ("Two winter cuttings", "JoryGraft", "JoryTeacher", "JoryDiary", "JoryJourneyTest",
                "JoryDiaryTest", "jory.begin",
                "Work a cider press, plant two opposite trees beyond the Glade and choose a renewable refuge or two meals. A cottage herbalist can keep a spare."),
    "LEDGER": ("Seven Drops", "IdaRain", "IdaWorkshop", "IdaIndex", "IdaJourneyTest",
               "IdaIndexTest", "ida.book",
               "Ask before printing a name. Press the paper and bake a loaf with two workers, share a birthday and write weekly clues or cut blank runes."),
    "KEY": ("The second key", "TamiLatch", "TamiInn", "TamiRecord", "TamiJourneyTest",
            "TamiRecordTest", "latch.pattern",
            "Carry a memorial lesson to an inn. Test both faces of its door, choose one permanent supplier and leave a share for the Courier."),
    "HORN": ("The third wave", "EsraSignal", "EsraLookout", "EsraLog", "EsraJourneyTest",
             "EsraLogTest", "esra.ask",
             "Learn a private or party signal with a Lightkeeper. Complete a night watch and a dive. Set one Abyssal Pearl aside for emergency air."),
    "PAW": ("Cal’s sleeve", "MossSleeve", "MossWork", "MossPatch", "MossJourneyTest",
            "MossPatchTest", "moss.offer",
            "Make signed wool and a candle with two workers. Fit a warm lining, learn its falling catch and share the quilt by firelight."),
    "WHORL": ("Number Nine", "NumberNine", "NumberNineDesk", "NumberNineMap", "NumberNineJourneyTest",
              "NumberNineTest", "nine.our_door",
              "Bring the Surveyor an impression from the Dune Temple. Choose words or a picture, then show Ketti the next doorstep."),
    "PORCELAIN": ("The moon bowl", "SaucerTable", "SaucerTeacher", "SaucerBook", "SaucerJourneyTest",
                  "SaucerBookTest", "saucer.yuki.ask",
                  "Steady the cup for Yuki. Learn to steep tea or stir risotto and choose whether to invite Ada."),
    "MITT": ("The quiet loaf", "SaucerTable", "SaucerTeacher", "SaucerBook", "SaucerJourneyTest",
             "SaucerBookTest", "saucer.odie.ask",
             "Shape the ears of a loaf beside Odie. Try a private breakfast or ask Gil about quiet food backstage."),
    "FAN": ("Up twice and hold", "SaucerTable", "SaucerTeacher", "SaucerBook", "SaucerLanternTest",
            "SaucerBookTest", "saucer.freya.ask",
            "Rehearse a two-lift signal with Freya. Serve the interval or ask Ola which lamp should stay on."),
    "CRESCENT": ("The low lamp", "SaucerTable", "SaucerTeacher", "SaucerBook", "SaucerLanternTest",
                 "SaucerBookTest", "saucer.kuro.ask",
                 "Shade the lamp with Kuro. Learn a night dish and decide whether to take a question to Meli."),
    "BOOT": ("The tenants of Old Shoe", "PaxSteps", "PaxTable", "PaxLedger", "PaxJourneyTest",
             "PaxLedgerTest", "pax.house",
             "Read giant tracks with the Delver, give the mice a room and mend worn boots at a shared supper."),
}


def check(ok, message):
    if not ok:
        raise ValueError(message)


def actor(source):
    if source.startswith("master_"):
        return "SwordMaster"
    return GROUPS.get(source, "".join(p.capitalize() for p in source.split("_")))


def links(text):
    result = {}
    for line in text.splitlines():
        match = re.match(r' +([A-Z]+)\((.*),([A-Z]+),$', line)
        if match:
            result[match[3]] = (match[1], re.findall(r'"([^"]+)"', match[2]))
    return result


def drops(root, source):
    src = root / "src/main/resources/data/wildercord/loot_table/entities" / f"{source}.json"
    names = []
    for pool in json.loads(src.read_text(encoding="utf-8"))["pools"]:
        for entry in pool["entries"]:
            name = entry.get("name", "").split(":")[-1].replace("_", " ")
            if name and name not in names:
                names.append(name)
    check(names, f"No entity table entries for {source}")
    return ", ".join(names)


def player_guide(root, room, name, reward):
    """Check the actual ward, recipient, receipt and every structure shortcut in their guide."""
    filename = room.lower().replace(" ", "-") + ".md"
    path = root / "docs/features" / filename
    check(path.is_file(), f"Missing player guide {filename} for {name}")
    guide = path.read_text(encoding="utf-8").replace("’", "'")
    for word in (room, name, reward):
        check(word.replace("’", "'") in guide, f"Missing {word} in {filename}")
    locations = re.findall(r"/locate structure wildercord:([a-z0-9_/]+)", guide)
    check(locations, f"No test destinations in {filename}")
    for site in locations:
        resource = root / "src/main/resources/data/wildercord/worldgen/structure" / f"{site}.json"
        check(resource.is_file(), f"Unknown test destination {site} in {filename}")
    return f"../features/{filename}"


def return_visits(root, read, lang, quilts, homes):
    ward = read(CITY + "WardVoice")
    road = read("folk/RoadVoice")
    hand = read("folk/RoadHand")
    hooks = set(re.findall(r"\b(\w+)\.bedside\(", ward))
    known = {row[1] for row in VISITS.values()}
    check(hooks == known, f"Review bedside routes. New {sorted(hooks-known)}, missing {sorted(known-hooks)}")
    catalog = json.loads((root / "tools/client_suite_catalog.json").read_text(encoding="utf-8"))
    rows = ["\n## Visits beyond the first patch\n",
            "Each row has a bedside conversation, a field contact and a persistent personal record. "
            "The suite name identifies a test to run. Only a separate receipt establishes a pass.\n",
            "| Person and visit | What can change | Saved record | Unit test | Native suite |",
            "|---|---|---|---|---|"]
    for gift, (title, hook, field, state, scene, unit, prompt, outcome) in VISITS.items():
        source = read("folk/" + hook)
        check(re.search(r"gift\(\)\s*==\s*Keepsake\." + gift + r"\b[^;]*?" + hook + r"\.bedside\(", ward),
              f"Missing {gift} conversation with {hook}")
        check(f"{hook}.init()" in hand and f"{field}.OPEN" in road, f"Missing {gift} field route")
        check(f"Quilt.read(p).done(Keepsake.{gift})" in source and
              f"Keepsake.{gift}.earned(" in source and f".persistent({state}.CODEC)" in source and
              ".copyOnDeath()" in source, f"Review {gift} proof and save path")
        check(f"Codec<{state}>" in read("folk/" + state), f"Missing ledger for {gift}")
        check(lang.get("company.wildercord." + prompt, "").strip(), f"Missing {gift} invitation")
        for folder, name in (("gametest", scene), ("test", unit)):
            check((root / f"src/{folder}/java/dev/wildercord/folk/{name}.java").is_file(),
                  f"Missing {folder} class {name}")
        suites = [name for name, spec in catalog.items() if f"dev.wildercord.folk.{scene}" in spec.get("entries", [])]
        suite = ", ".join(sorted(suites)) if suites else f"Registration pending for {scene}"
        person = quilts[gift][0]
        url = player_guide(root, homes[gift], person, lang[f"post.wildercord.{gift.lower()}.name"])
        rows.append(f"| [{person} · {title}]({url}) | {outcome} | {state} | {unit} | {suite} |")
    return rows


def build(root):
    def read(path):
        return (root / BASE / (path + ".java")).read_text(encoding="utf-8")

    lang = json.loads((root / "src/main/resources/assets/wildercord/lang/en_us.json").read_text(encoding="utf-8"))
    row = re.compile(r'^\s*([A-Z]+)\((\d+),\s*"([a-z_]+)",\s*(-?\d+),\s*(\d+),', re.M)
    slots = {int(i): (key, source, int(letter), int(cd))
             for key, i, source, letter, cd in row.findall(read("lore/Keepsake"))}
    check(sorted(slots) == list(range(48)) and slots[29][0] == "SATCHEL", "Review satchel layout")
    powers = set(re.findall(r"case ([A-Z]+) ->", read("lore/KeepsakePowers")))
    quilts = {}
    for key, strings in re.findall(r'new FourPillows\(Keepsake\.([A-Z]+),(.*?)\)(?:,|\s*\n)',
                                   read(CITY + "FourPillows"), re.S):
        parts = re.findall(r'"([^"]*)"', strings)
        check(len(parts) == 7 and all(parts), f"Missing quilt writing for {key}")
        quilts[key] = parts[0], parts[3], parts[4]
    rooms = re.findall(r'^\s*[A-Z]+\("([^"]+)",[A-Z]+,-?\d+,\d+\)', read(CITY + "Ward"), re.M)
    check(len(rooms) == 11, "Review room indexing")
    lamps = {}
    for title, members in re.findall(r'^\s*[A-Z]+\(\d+,"([^"]+)".*?\n *([A-Z,]+)\)', read(CITY + "GlassRoad"), re.M | re.S):
        for member in members.split(","):
            check(member not in lamps, f"Repeated lamp {member}")
            lamps[member] = title
    check(len(quilts) == 45 and len(lamps) == 47, f"Quilts {len(quilts)}, lamps {len(lamps)}")
    voyages, bells = links(read(CITY+"Manifest")), links(read(CITY+"BellMould"))
    check(len(voyages) == 7 and len(bells) == 4, "Review harbour links")
    techniques = {}
    for typ in ("MasterVictoryRules", "ElementalMasters", "MethodsAMasters", "MethodsBMasters"):
        pairs = re.findall(r'case (?:\w+\.)?([A-Z]+) -> (?:dev\.wildercord\.aura\.)?TechniqueRules\.([A-Z]+);',
                           read("aura/world/" + typ))
        techniques.update(pairs)
    # Some bars are for waves. Keep those owners in the review queue too.
    present = {p.stem for p in (root / BASE).rglob("*.java")
               if re.search(r"ServerBossEvent|BossEvent\.BossBarColor|extends (?:DungeonBoss|EliteMonster|TrialBoss)\b",
                            p.read_text(encoding="utf-8"))}
    known = {actor(s) for k, s, _, _ in slots.values() if k not in SIDE and k != "SATCHEL"}
    observed = present - EVENTS - HELPERS
    check(observed == known, f"Review boss paths. New {sorted(observed-known)}, missing {sorted(known-observed)}")
    homes = {}
    for number, (key, _, _, _) in slots.items():
        if key in quilts:
            seat = number - (0 if number < 5 else 1 if number < 29 else 4)
            homes[key] = "Great Still" if key == "COLLAR" else rooms[seat // 4]
    visits = return_visits(root, read, lang, quilts, homes)
    archive = re.sub(r"\s+", "", read("cast/Archivist"))
    chances = re.sub(r"\s+", "", read("gear/GearLoot"))
    check(all(step in archive for step in ("rune.tier()==4", "WildercordItems.TORN_PAGE,2)",
        "WildercordItems.MANA_CRYSTAL,3)", "AuraWorld.AURA_SHARD,2)", "ManualPageItem.of(",
        "GearLoot.ARCHIVIST_CHANCE", "ExperienceOrb.award(level,position(),250)"))
        and "ARCHIVIST_CHANCE=50;" in chances, "Review Archivist loot and staff chance")
    check("abyssal pearl" in drops(root, "thalassor").split(", ") and
          "OceanItems.ABYSSAL_PEARL" in read("folk/EsraSignal") and
          "RoadHand.LIGHTKEEPER.place" in read("world/sites/water/LighthousePiece"),
          "Review the pearl and Lightkeeper for the third wave")
    tomb = re.sub(r"\s+", "", read("aura/world/TombReliquaryEntity"))
    check(all(step in tomb for step in ('Grimoire.unlock(p,"aura:sword_tomb")', 'claimed.add(p.getUUID())',
        "AuraApi.techniqueScroll(first)", "AuraApi.techniqueScroll(second)", "newItemStack(AuraWorld.AURA_SHARD,3)",
        "SwordTombs.history()")), "Review Gravekeeper reliquary claim")
    title = [OVERVIEW, "## Encounters and service rewards\n",
             "| Slot | Receipt source | Gift and recovery | Direct result or loot pool | School reader | Lamp | Other links |",
             "|---:|---|---|---|---|---|---|"]
    stories = ["\n## Individual hooks\n", "| Gift | Satchel memory | Ward and resident | Warmth or Wind | Active power |",
               "|---|---|---|---|---|"]
    for number in sorted(slots):
        key, source, letter, seconds = slots[number]
        if key == "SATCHEL":
            continue
        check(key in powers and key in lamps, f"Missing power or lamp {key}")

        def line(part):
            value = lang[f"post.wildercord.{key.lower()}.{part}"]
            check(value.strip(), f"Missing {key}.{part}")
            return value.replace("|", " / ")

        home = patches = reader = "—"
        if key not in SIDE:
            friend, a, b = quilts[key]
            home, patches = f"{friend} at {homes[key]}", f"{a} / {b}"
            reader = lang[f"post.wildercord.letter.{letter}.role"].capitalize()
        extra = []
        if key in voyages:
            extra.append(voyages[key][1][0])
        if key in bells:
            extra.append(bells[key][0].capitalize()+" bell")
        if key in EXTRA:
            extra.append(EXTRA[key])
        if key in VISITS:
            extra.append(VISITS[key][0])
        if number < 8:
            result = "Guardian, " + drops(root, source)
            if key == "KEY":
                result += ". Separate reliquary claim"
        elif key in REGIONAL:
            folder, learned, ingredient = REGIONAL[key]
            check("learned:"+learned in read("world/"+folder+"/"+actor(source)), f"Missing regional receipt {source}")
            result = "Region, " + ingredient
        elif number == 12:
            result = "Tier IV rune, 2 pages, 3 crystals, 2 shards, manual when available, 50% staff, 250 XP"
        elif number < 18:
            result = "Dungeon, " + drops(root, source)
        elif key in TRIAL:
            trial, result = TRIAL[key]
            check(f'case "{trial}" -> dev.wildercord.lore.Keepsake.{key}' in read("trials/TrialTreasuryBlockEntity"), key)
        elif number < 24:
            result = drops(root, source)
        elif key in CATS:
            result = CATS[key]
        elif key == "BOOT":
            result = "1 or 2 giant hearts, 2 shards, crystal, 150 XP"
        elif key in SIDE:
            result = SIDE[key]
        else:
            result = f"Master, {techniques[key].title()}"
        title.append(f"| {number} | {source.replace('_',' ').title()} | {line('name')} · {seconds}s | "
                     f"{result} | {reader} | {lamps[key]} | {', '.join(extra) or '—'} |")
        stories.append(f"| {line('name')} | {line('memory')} | {home} | {patches} | {line('power')} |")
        line("source")
    return "\n".join(title + visits + stories + [SCOPE])


OVERVIEW = """# Personal boss rewards and return visits

This is a source audit of the satchel registry, shipped English, Java payout hooks and loot tables. Use the native test receipts to confirm play.

## Shared rewards

- The 47 personal gifts include 45 encounter slots and two service rewards. Slot 29 is the satchel itself. Frost Gloomstalker Matriarch, Ash Bramblewalker Colossus and Elder Bramblewalker all count toward one giant slot.
- A receipt is private. Carrying someone else’s satchel never supplies their proof. Field credit in Returns requires a living, non-creative, non-spectator participant within 96 blocks. A qualifying final hit or recorded damage within 2,400 ticks counts. Disabled AI and invulnerability-bypassing damage are excluded. Other drops use separate admission rules.
- A school reader pays 60 XP and one of two supplies once for that letter. A reply cuts recovery by 20% for its entire group. The two service gifts have no school reader.
- Every encounter can be retold to a specific resident. Their first square pays 46 XP, or 160 when it completes a room. The first picture gives Warmth, the second Wind. The lead patch sets the camp effect. Each square adds two seconds and each complete room six. The current patch can be changed later.
- A lamp records evidence for a shared glass route. Other links include direct checks in Manifest, BellMould, FirstRain and PocketMonsoon. A shared lamp does not imply an individual quest for each gift.

## Direct rewards

- An entity table names possible results. Bonus rolls, conditions and quantities still apply. Other players can collect loose drops. The satchel is independent of loot-table luck.
- Guardians pay shards and crystals by tier, one torn page and one manual page, doubled for Heroic and Dread, plus a rune with a Tier III or Tier IV threshold. Gravekeeper uses Apprentice supplies and its own 100 XP value. Nearby bystanders can qualify for guardian materials without a satchel receipt.
- The Buried Keeper has a separate reliquary claim for a registered participant. It gives two different technique scrolls, three additional Aura shards and the Keeper’s Testament. A participant can claim once per clear. The latch visit checks the Testament discovery and personal receipt independently.
- The four regional encounters award contributors a compass, 180 XP, two shards, two crystals, a torn page, three regional reagents and a manual page when available. Ferryman can add a shared-victory shard. Their journal entries feed Postbag.restore during the regular poll.
- The five dungeon bosses pay eligible fighters a Tier IV rune, two shards and a manual page when available. Table loot goes to the killer or altar. Additional rolls include a 45% staff chance and a 25% chance of a Sacred Pig Map. The 250 XP is dropped at the altar. Archivist uses separate shared drops.
- A trial treasury pays one claim per eligible contributor per clear. A relic roll accompanies the trial seal, two crystals, four blanks, two shards, two diamonds and a rune when available. Apex awards four crystals, four shards, four diamonds, six blanks and a Sovereign Crown. The keepsake arrives at the claim. After the corresponding High Water visit, each player may request one of the two relics for a single future earned share. Reporting the result at the bedside lets that person make another request.
- The four cats yield without dying. Their local perks and the radius for personal credit differ. Kuro’s yield lets a visitor tame the sanctuary cats.
- A credited first school win teaches a technique part, records the master’s parting line and gives two shards, a crystal, two master steel and a personal keepsake. A credited repeat gives one steel. Technique parts repeat across schools. The sixteen keepsake powers are separate.
"""

SCOPE = """
## Scope and maintenance

The Java bar and superclass check also finds event encounters in RiftSiege, Tribulation and InnRaid. These have separate event payouts. Oathbound elites, local knight ranks, unbarred hostiles, vanilla mobs and third-party entities are outside this receipt registry. The scan cannot establish that every new mob has a boss bar.

The visit links open the player guides. Each guide must include its ward, named resident, receipt and valid structure shortcuts. A new bedside route requires a registry row and a guide in `docs/features`.

Run `python tools/audit_boss_returns.py` to check the source paths. Use `--report docs/audit/boss-returns.md` to regenerate these tables. Review numeric notes against Guardians, TombReliquaryEntity, MasterVictories, BladeSmithingRules, DungeonBoss, Archivist, TrialTreasuryBlockEntity, ShrineCat, Giants and the regional handlers after balance changes.
"""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=DEFAULT)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    report = build(args.root)
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(report, encoding="utf-8", newline="\n")
    print("47 gifts, 45 encounter slots, 45 named quilt stories, 8 school readers and 8 lamps")


if __name__ == "__main__":
    main()
