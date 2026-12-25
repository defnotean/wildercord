package dev.wildercord.monster;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The magical monsters of the wilds, registered: their entity types (none allowed on Peaceful), what they drop, and a
 * spawn egg for each. Each drops from its loot table, {@code wildercord:entities/<id>}, written by tools/monster_art.py.
 */
public final class MonsterContent {
	private MonsterContent() {}

	/** A hunched walking thicket, a head taller than a player. */
	public static final EntityType<Bramblewalker> BRAMBLEWALKER = monster("bramblewalker",
		EntityType.Builder.of(Bramblewalker::new, MobCategory.MONSTER).sized(0.95F, 2.15F).eyeHeight(1.8F));
	/** A long, low shadow panther. */
	public static final EntityType<Gloomstalker> GLOOMSTALKER = monster("gloomstalker",
		EntityType.Builder.of(Gloomstalker::new, MobCategory.MONSTER).sized(0.9F, 0.95F).eyeHeight(0.72F));
	/** A winged hunter of the peaks. */
	public static final EntityType<ThunderwingHarpy> THUNDERWING_HARPY = monster("thunderwing_harpy",
		EntityType.Builder.of(ThunderwingHarpy::new, MobCategory.MONSTER).sized(0.8F, 1.3F).eyeHeight(1.1F));
	/** A broad crystal-backed beetle. */
	public static final EntityType<GeodeCrawler> GEODE_CRAWLER = monster("geode_crawler",
		EntityType.Builder.of(GeodeCrawler::new, MobCategory.MONSTER).sized(1.2F, 0.75F).eyeHeight(0.5F));
	/** A frog the size of a cow. */
	public static final EntityType<BogWitchFrog> BOG_WITCH_FROG = monster("bog_witch_frog",
		EntityType.Builder.of(BogWitchFrog::new, MobCategory.MONSTER).sized(1.35F, 1.1F).eyeHeight(0.9F));
	/** A slime of clear jelly, sized like a slime (this is its smallest). */
	public static final EntityType<ManaOoze> MANA_OOZE = monster("mana_ooze",
		EntityType.Builder.of(ManaOoze::new, MobCategory.MONSTER).sized(0.52F, 0.52F).eyeHeight(0.325F).spawnDimensionsScale(4.0F));

	/** A hooded illager who hunts casters (0.13). */
	public static final EntityType<MageHunter> MAGE_HUNTER = monster("mage_hunter",
		EntityType.Builder.of(MageHunter::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F));

	/** An iron-bound oak coffer that is nothing of the kind. */
	public static final EntityType<CofferMimic> COFFER_MIMIC = monster("coffer_mimic",
		EntityType.Builder.of(CofferMimic::new, MobCategory.MONSTER).sized(0.875F, 0.95F).eyeHeight(0.6F));

	/** A scarecrow that moves only while nobody is looking. */
	public static final EntityType<Strawman> STRAWMAN = monster("strawman",
		EntityType.Builder.of(Strawman::new, MobCategory.MONSTER).sized(0.7F, 2.3F).eyeHeight(1.95F));
	public static final EntityType<Dunestinger> DUNESTINGER = monster("dunestinger",
		EntityType.Builder.of(Dunestinger::new, MobCategory.MONSTER).sized(1.2F, 0.6F).eyeHeight(0.4F));
	public static final EntityType<GulperPitcher> GULPER_PITCHER = monster("gulper_pitcher",
		EntityType.Builder.of(GulperPitcher::new, MobCategory.MONSTER).sized(0.9F, 1.4F).eyeHeight(1.15F));
	public static final EntityType<CacklingHyena> CACKLING_HYENA = monster("cackling_hyena",
		EntityType.Builder.of(CacklingHyena::new, MobCategory.MONSTER).sized(0.8F, 1.1F).eyeHeight(0.9F));
	public static final EntityType<PitchbackBeetle> PITCHBACK_BEETLE = monster("pitchback_beetle",
		EntityType.Builder.of(PitchbackBeetle::new, MobCategory.MONSTER).sized(1.1F, 0.8F).eyeHeight(0.5F));
	public static final EntityType<RimecoatWolverine> RIMECOAT_WOLVERINE = monster("rimecoat_wolverine",
		EntityType.Builder.of(RimecoatWolverine::new, MobCategory.MONSTER).sized(0.8F, 0.8F).eyeHeight(0.6F));
	public static final EntityType<SnapjawTurtle> SNAPJAW_TURTLE = monster("snapjaw_turtle",
		EntityType.Builder.of(SnapjawTurtle::new, MobCategory.MONSTER).sized(1.3F, 0.75F).eyeHeight(0.4F));
	public static final EntityType<ReefgraspOctopus> REEFGRASP_OCTOPUS = monster("reefgrasp_octopus",
		EntityType.Builder.of(ReefgraspOctopus::new, MobCategory.MONSTER).sized(1.0F, 0.75F).eyeHeight(0.5F));
	public static final EntityType<FoxfireKitsune> FOXFIRE_KITSUNE = monster("foxfire_kitsune",
		EntityType.Builder.of(FoxfireKitsune::new, MobCategory.MONSTER).sized(0.8F, 0.9F).eyeHeight(0.75F));
	public static final EntityType<CragcleaverRam> CRAGCLEAVER_RAM = monster("cragcleaver_ram",
		EntityType.Builder.of(CragcleaverRam::new, MobCategory.MONSTER).sized(1.3F, 1.6F).eyeHeight(1.3F));
	public static final EntityType<DripfangLurker> DRIPFANG_LURKER = monster("dripfang_lurker",
		EntityType.Builder.of(DripfangLurker::new, MobCategory.MONSTER).sized(0.8F, 0.8F).eyeHeight(0.5F));
	public static final EntityType<GlowlureAngler> GLOWLURE_ANGLER = monster("glowlure_angler",
		EntityType.Builder.of(GlowlureAngler::new, MobCategory.MONSTER).sized(1.0F, 0.6F).eyeHeight(0.45F));
	public static final EntityType<BloomclawMantis> BLOOMCLAW_MANTIS = monster("bloomclaw_mantis",
		EntityType.Builder.of(BloomclawMantis::new, MobCategory.MONSTER).sized(0.7F, 1.0F).eyeHeight(0.85F));
	public static final EntityType<SandmawWyrm> SANDMAW_WYRM = monster("sandmaw_wyrm",
		EntityType.Builder.of(SandmawWyrm::new, MobCategory.MONSTER).sized(2.24F, 3.63F).eyeHeight(2.66F).clientTrackingRange(10));
	public static final EntityType<TimbermaulBear> TIMBERMAUL_BEAR = monster("timbermaul_bear",
		EntityType.Builder.of(TimbermaulBear::new, MobCategory.MONSTER).sized(2.23F, 2.18F).eyeHeight(1.54F).clientTrackingRange(10));
	public static final EntityType<KarakuriSentinel> KARAKURI_SENTINEL = monster("karakuri_sentinel",
		EntityType.Builder.of(KarakuriSentinel::new, MobCategory.MONSTER).sized(0.8F, 1.9F).eyeHeight(1.6F));
	public static final EntityType<PaperLanternSpirit> PAPER_LANTERN_SPIRIT = monster("paper_lantern_spirit",
		EntityType.Builder.of(PaperLanternSpirit::new, MobCategory.MONSTER).sized(0.65F, 1.3F).eyeHeight(0.95F));

	/** A Bog Witch-Frog's bubble of poison, in flight. */
	public static final EntityType<BogBubble> BOG_BUBBLE = register("bog_bubble",
		EntityType.Builder.<BogBubble>of(BogBubble::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(2));
	/** A thrown Living Bramble. */
	public static final EntityType<ThrownBramble> THROWN_BRAMBLE = register("thrown_bramble",
		EntityType.Builder.<ThrownBramble>of(ThrownBramble::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4)
			.updateInterval(10));
	/** A glob of resin lobbed by a Pitchback Beetle. */
	public static final EntityType<ResinGlob> RESIN_GLOB = register("resin_glob",
		EntityType.Builder.<ResinGlob>of(ResinGlob::new, MobCategory.MISC).noLootTable().sized(0.3F, 0.3F).clientTrackingRange(4)
			.updateInterval(10));

	// ------------------------------------------------------------------ what they drop

	public static final Item LIVING_BRAMBLE = item("living_bramble", p -> new MonsterDropItem.LivingBramble(
		dev.wildercord.compat.McBlocksAndItems.compostableMediumProperties(p.stacksTo(16))));
	public static final Item SHADOW_PELT = item("shadow_pelt", p -> new MonsterDropItem("shadow_pelt", p.rarity(Rarity.UNCOMMON)));
	public static final Item STORM_FEATHER = item("storm_feather", p -> new MonsterDropItem.StormFeather(p.stacksTo(16)));
	public static final Item BOG_GLAND = item("bog_gland", p -> new MonsterDropItem("bog_gland", p));
	public static final Item MANA_GEL = item("mana_gel", p -> new MonsterDropItem.ManaGel(p.stacksTo(16)
		.component(DataComponents.CONSUMABLE, Consumable.builder().consumeSeconds(1.0F).animation(ItemUseAnimation.EAT)
			.sound(SoundEvents.HONEY_DRINK).hasConsumeParticles(false).build())));

	/** The spawn eggs, in the order the monsters are listed. */
	public static final List<Item> SPAWN_EGGS = new ArrayList<>();
	public static final Item BRAMBLEWALKER_EGG = egg("bramblewalker", BRAMBLEWALKER);
	public static final Item GLOOMSTALKER_EGG = egg("gloomstalker", GLOOMSTALKER);
	public static final Item THUNDERWING_HARPY_EGG = egg("thunderwing_harpy", THUNDERWING_HARPY);
	public static final Item GEODE_CRAWLER_EGG = egg("geode_crawler", GEODE_CRAWLER);
	public static final Item BOG_WITCH_FROG_EGG = egg("bog_witch_frog", BOG_WITCH_FROG);
	public static final Item MANA_OOZE_EGG = egg("mana_ooze", MANA_OOZE);
	public static final Item MAGE_HUNTER_EGG = egg("mage_hunter", MAGE_HUNTER);
	public static final Item COFFER_MIMIC_EGG = egg("coffer_mimic", COFFER_MIMIC);
	public static final Item STRAWMAN_EGG = egg("strawman", STRAWMAN);
	public static final Item DUNESTINGER_EGG = egg("dunestinger", DUNESTINGER);
	public static final Item GULPER_PITCHER_EGG = egg("gulper_pitcher", GULPER_PITCHER);
	public static final Item CACKLING_HYENA_EGG = egg("cackling_hyena", CACKLING_HYENA);
	public static final Item PITCHBACK_BEETLE_EGG = egg("pitchback_beetle", PITCHBACK_BEETLE);
	public static final Item RIMECOAT_WOLVERINE_EGG = egg("rimecoat_wolverine", RIMECOAT_WOLVERINE);
	public static final Item SNAPJAW_TURTLE_EGG = egg("snapjaw_turtle", SNAPJAW_TURTLE);
	public static final Item REEFGRASP_OCTOPUS_EGG = egg("reefgrasp_octopus", REEFGRASP_OCTOPUS);
	public static final Item FOXFIRE_KITSUNE_EGG = egg("foxfire_kitsune", FOXFIRE_KITSUNE);
	public static final Item CRAGCLEAVER_RAM_EGG = egg("cragcleaver_ram", CRAGCLEAVER_RAM);
	public static final Item DRIPFANG_LURKER_EGG = egg("dripfang_lurker", DRIPFANG_LURKER);
	public static final Item GLOWLURE_ANGLER_EGG = egg("glowlure_angler", GLOWLURE_ANGLER);
	public static final Item BLOOMCLAW_MANTIS_EGG = egg("bloomclaw_mantis", BLOOMCLAW_MANTIS);
	public static final Item SANDMAW_WYRM_EGG = egg("sandmaw_wyrm", SANDMAW_WYRM);
	public static final Item TIMBERMAUL_BEAR_EGG = egg("timbermaul_bear", TIMBERMAUL_BEAR);
	public static final Item KARAKURI_SENTINEL_EGG = egg("karakuri_sentinel", KARAKURI_SENTINEL);
	public static final Item PAPER_LANTERN_SPIRIT_EGG = egg("paper_lantern_spirit", PAPER_LANTERN_SPIRIT);

	/** Every monster's type, in the order of {@link MonsterRules.Kind}. */
	public static List<EntityType<? extends Mob>> types() {
		return List.of(BRAMBLEWALKER, GLOOMSTALKER, THUNDERWING_HARPY, GEODE_CRAWLER, BOG_WITCH_FROG, MANA_OOZE);
	}

	/** The type for one of the six. */
	public static EntityType<? extends Mob> type(MonsterRules.Kind kind) {
		return types().get(kind.ordinal());
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> monster(String id, EntityType.Builder<T> builder) {
		return register(id, builder.clientTrackingRange(8).notInPeaceful());
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String id, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Wildercord.id(id));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item item(String id, Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Wildercord.id(id));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
	}

	private static Item egg(String id, EntityType<? extends Mob> type) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Wildercord.id(id + "_spawn_egg"));
		Item egg = Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(new Item.Properties().spawnEgg(type).setId(key)));
		SPAWN_EGGS.add(egg);
		return egg;
	}

	public static void init() {
		dev.wildercord.compat.McBlocksAndItems.registerCompostable(LIVING_BRAMBLE, 0.5F);
		FabricDefaultAttributeRegistry.register(BRAMBLEWALKER, Bramblewalker.createAttributes());
		FabricDefaultAttributeRegistry.register(GLOOMSTALKER, Gloomstalker.createAttributes());
		FabricDefaultAttributeRegistry.register(THUNDERWING_HARPY, ThunderwingHarpy.createAttributes());
		FabricDefaultAttributeRegistry.register(GEODE_CRAWLER, GeodeCrawler.createAttributes());
		FabricDefaultAttributeRegistry.register(BOG_WITCH_FROG, BogWitchFrog.createAttributes());
		FabricDefaultAttributeRegistry.register(MANA_OOZE, ManaOoze.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGE_HUNTER, MageHunter.createAttributes());
		FabricDefaultAttributeRegistry.register(COFFER_MIMIC, CofferMimic.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:coffer_mimic", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xB8873A));
		FabricDefaultAttributeRegistry.register(STRAWMAN, Strawman.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:strawman", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xD8B850));
		FabricDefaultAttributeRegistry.register(DUNESTINGER, Dunestinger.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:dunestinger", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xD8B070));
		FabricDefaultAttributeRegistry.register(GULPER_PITCHER, GulperPitcher.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:gulper_pitcher", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xA82E34));
		FabricDefaultAttributeRegistry.register(CACKLING_HYENA, CacklingHyena.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:cackling_hyena", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xB08A4E));
		FabricDefaultAttributeRegistry.register(PITCHBACK_BEETLE, PitchbackBeetle.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:pitchback_beetle", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xD0841C));
		FabricDefaultAttributeRegistry.register(RIMECOAT_WOLVERINE, RimecoatWolverine.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:rimecoat_wolverine", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xA6865E));
		FabricDefaultAttributeRegistry.register(SNAPJAW_TURTLE, SnapjawTurtle.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:snapjaw_turtle", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0x56822C));
		FabricDefaultAttributeRegistry.register(REEFGRASP_OCTOPUS, ReefgraspOctopus.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:reefgrasp_octopus", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xBE5E36));
		FabricDefaultAttributeRegistry.register(FOXFIRE_KITSUNE, FoxfireKitsune.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:foxfire_kitsune", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0x6AC8F0));
		FabricDefaultAttributeRegistry.register(CRAGCLEAVER_RAM, CragcleaverRam.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:cragcleaver_ram", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0x8C8A84));
		FabricDefaultAttributeRegistry.register(DRIPFANG_LURKER, DripfangLurker.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:dripfang_lurker", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0x8A7A68));
		FabricDefaultAttributeRegistry.register(GLOWLURE_ANGLER, GlowlureAngler.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:glowlure_angler", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xF2AA3A));
		FabricDefaultAttributeRegistry.register(BLOOMCLAW_MANTIS, BloomclawMantis.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:bloomclaw_mantis", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xEAAEC4));
		FabricDefaultAttributeRegistry.register(SANDMAW_WYRM, SandmawWyrm.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:sandmaw_wyrm", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xB89058));
		FabricDefaultAttributeRegistry.register(TIMBERMAUL_BEAR, TimbermaulBear.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:timbermaul_bear", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0x68472C));
		FabricDefaultAttributeRegistry.register(KARAKURI_SENTINEL, KarakuriSentinel.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:karakuri_sentinel", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xC89048));
		FabricDefaultAttributeRegistry.register(PAPER_LANTERN_SPIRIT, PaperLanternSpirit.createAttributes());
		dev.wildercord.spell.FieldGuide.add(new dev.wildercord.spell.FieldGuide.Entry("wildercord:paper_lantern_spirit", dev.wildercord.spell.FieldGuide.Group.MONSTER, 0xF06848));
		ResourceKey<CreativeModeTab> tab = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Wildercord.id("wildercord"));
		CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> {
			output.accept(LIVING_BRAMBLE);
			output.accept(SHADOW_PELT);
			output.accept(STORM_FEATHER);
			output.accept(BOG_GLAND);
			output.accept(MANA_GEL);
			SPAWN_EGGS.forEach(output::accept);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> SPAWN_EGGS.forEach(output::accept));
	}
}
