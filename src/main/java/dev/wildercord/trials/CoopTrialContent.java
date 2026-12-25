package dev.wildercord.trials;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.spell.FieldGuide;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Registers Multiplayer Co-Op Trial blocks, items, Sovereign relics/seals, and Vaelkhor entity. */
public final class CoopTrialContent {
	private CoopTrialContent() {}

	private static ResourceKey<Block> blockKey(String id) {
		return ResourceKey.create(Registries.BLOCK, Wildercord.id(id));
	}

	private static ResourceKey<Item> itemKey(String id) {
		return ResourceKey.create(Registries.ITEM, Wildercord.id(id));
	}

	private static Item registerItem(String id, Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = itemKey(id);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
	}

	public static final ArmorMaterial SOVEREIGN_ARMOR_MATERIAL = new ArmorMaterial(
		42,
		Map.of(
			ArmorType.HELMET, 4,
			ArmorType.CHESTPLATE, 9,
			ArmorType.LEGGINGS, 7,
			ArmorType.BOOTS, 4
		),
		18,
		SoundEvents.ARMOR_EQUIP_NETHERITE,
		3.5F,
		0.15F,
		ItemTags.REPAIRS_NETHERITE_ARMOR,
		ResourceKey.create(EquipmentAssets.ROOT_ID, Wildercord.id("sovereign"))
	);

	public static final TrialGateBlock TRIAL_GATE = Registry.register(
		BuiltInRegistries.BLOCK, blockKey("trial_gate"),
		new TrialGateBlock(BlockBehaviour.Properties.of()
			.setId(blockKey("trial_gate"))
			.mapColor(MapColor.COLOR_BLACK)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.DEEPSLATE_TILES)
			.lightLevel(s -> 10)
			.noLootTable()));

	public static final TrialTreasuryBlock TRIAL_TREASURY = Registry.register(
		BuiltInRegistries.BLOCK, blockKey("trial_treasury"),
		new TrialTreasuryBlock(BlockBehaviour.Properties.of()
			.setId(blockKey("trial_treasury"))
			.mapColor(MapColor.GOLD)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.AMETHYST)
			.lightLevel(s -> 12)
			.noLootTable()));

	public static final LeylineConduitBlock LEYLINE_CONDUIT = Registry.register(
		BuiltInRegistries.BLOCK, blockKey("leyline_conduit"),
		new LeylineConduitBlock(BlockBehaviour.Properties.of()
			.setId(blockKey("leyline_conduit"))
			.mapColor(MapColor.COLOR_CYAN)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.AMETHYST_CLUSTER)
			.lightLevel(s -> s.getValue(LeylineConduitBlock.LIT) ? 14 : 6)
			.noLootTable()));

	public static final CrucibleVentBlock CRUCIBLE_VENT = Registry.register(
		BuiltInRegistries.BLOCK, blockKey("crucible_vent"),
		new CrucibleVentBlock(BlockBehaviour.Properties.of()
			.setId(blockKey("crucible_vent"))
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.NETHERITE_BLOCK)
			.lightLevel(s -> s.getValue(CrucibleVentBlock.LIT) ? 15 : 5)
			.noLootTable()));

	public static final AstralPrismBlock ASTRAL_PRISM = Registry.register(
		BuiltInRegistries.BLOCK, blockKey("astral_prism"),
		new AstralPrismBlock(BlockBehaviour.Properties.of()
			.setId(blockKey("astral_prism"))
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.AMETHYST)
			.lightLevel(s -> s.getValue(AstralPrismBlock.LIT) ? 15 : 7)
			.noLootTable()));

	public static final BlockEntityType<TrialGateBlockEntity> TRIAL_GATE_ENTITY = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE, Wildercord.id("trial_gate"),
		FabricBlockEntityTypeBuilder.create(TrialGateBlockEntity::new, TRIAL_GATE).build());

	public static final BlockEntityType<TrialTreasuryBlockEntity> TRIAL_TREASURY_ENTITY = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE, Wildercord.id("trial_treasury"),
		FabricBlockEntityTypeBuilder.create(TrialTreasuryBlockEntity::new, TRIAL_TREASURY).build());

	public static final Item TRIAL_GATE_ITEM = registerItem("trial_gate",
		p -> new BlockItem(TRIAL_GATE, p.useBlockDescriptionPrefix().rarity(Rarity.RARE)));
	public static final Item TRIAL_TREASURY_ITEM = registerItem("trial_treasury",
		p -> new BlockItem(TRIAL_TREASURY, p.useBlockDescriptionPrefix().rarity(Rarity.EPIC)));
	public static final Item LEYLINE_CONDUIT_ITEM = registerItem("leyline_conduit",
		p -> new BlockItem(LEYLINE_CONDUIT, p.useBlockDescriptionPrefix().rarity(Rarity.RARE)));
	public static final Item CRUCIBLE_VENT_ITEM = registerItem("crucible_vent",
		p -> new BlockItem(CRUCIBLE_VENT, p.useBlockDescriptionPrefix().rarity(Rarity.RARE)));
	public static final Item ASTRAL_PRISM_ITEM = registerItem("astral_prism",
		p -> new BlockItem(ASTRAL_PRISM, p.useBlockDescriptionPrefix().rarity(Rarity.RARE)));

	public static final Item SOVEREIGN_HALBERD = registerItem("sovereign_halberd",
		p -> new SovereignHalberdItem(p.sword(ToolMaterial.NETHERITE, 7.0F, -2.9F).durability(2048).rarity(Rarity.EPIC)));
	public static final Item LEYLINE_BELL_CHARM = registerItem("leyline_bell_charm",
		p -> new LeylineBellCharmItem(p.stacksTo(1).rarity(Rarity.EPIC)));
	public static final Item LEYLINE_SIGIL = registerItem("leyline_sigil",
		p -> new AuraWorld.Lore("leyline_sigil", p.stacksTo(16).rarity(Rarity.RARE)));

	public static final Item CRUCIBLE_MAUL = registerItem("crucible_maul",
		p -> new CrucibleMaulItem(p.sword(ToolMaterial.NETHERITE, 8.0F, -3.1F).durability(2300).rarity(Rarity.EPIC)));
	public static final Item FORGEHEART_CENSER = registerItem("forgeheart_censer",
		p -> new ForgeheartCenserItem(p.stacksTo(1).rarity(Rarity.EPIC)));

	public static final Item ECLIPSE_TWINBLADE = registerItem("eclipse_twinblade",
		p -> new EclipseTwinbladeItem(p.sword(ToolMaterial.NETHERITE, 7.5F, -2.5F).durability(2300).rarity(Rarity.EPIC)));
	public static final Item ASTROLABE_DIAL = registerItem("astrolabe_dial",
		p -> new AstrolabeDialItem(p.stacksTo(1).rarity(Rarity.EPIC)));

	public static final Item LEYLINE_SEAL = registerItem("leyline_seal",
		p -> new AuraWorld.Lore("leyline_seal", p.stacksTo(16).rarity(Rarity.EPIC)));
	public static final Item CRUCIBLE_SEAL = registerItem("crucible_seal",
		p -> new AuraWorld.Lore("crucible_seal", p.stacksTo(16).rarity(Rarity.EPIC)));
	public static final Item ECLIPSE_SEAL = registerItem("eclipse_seal",
		p -> new AuraWorld.Lore("eclipse_seal", p.stacksTo(16).rarity(Rarity.EPIC)));
	public static final Item SOVEREIGNS_MANTLE = registerItem("sovereigns_mantle",
		p -> new SovereignsMantleItem(p.humanoidArmor(SOVEREIGN_ARMOR_MATERIAL, ArmorType.CHESTPLATE).rarity(Rarity.EPIC)));
	public static final Item SOVEREIGN_CROWN = registerItem("sovereign_crown",
		p -> new AuraWorld.Lore("sovereign_crown", p.humanoidArmor(SOVEREIGN_ARMOR_MATERIAL, ArmorType.HELMET).rarity(Rarity.EPIC)));

	private static final ResourceKey<EntityType<?>> VAELKHOR_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Wildercord.id("vaelkhor"));
	public static final EntityType<VaelkhorBoss> VAELKHOR = Registry.register(
		BuiltInRegistries.ENTITY_TYPE, VAELKHOR_KEY,
		EntityType.Builder.of(VaelkhorBoss::new, MobCategory.MONSTER)
			.sized(2.36F, 4.72F)
			.eyeHeight(3.64F)
			.clientTrackingRange(16)
			.fireImmune()
			.build(VAELKHOR_KEY));

	private static final ResourceKey<EntityType<?>> KHARVOK_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Wildercord.id("kharvok"));
	public static final EntityType<KharvokBoss> KHARVOK = Registry.register(
		BuiltInRegistries.ENTITY_TYPE, KHARVOK_KEY,
		EntityType.Builder.of(KharvokBoss::new, MobCategory.MONSTER)
			.sized(3.25F, 3.15F)
			.eyeHeight(1.78F)
			.clientTrackingRange(16)
			.fireImmune()
			.build(KHARVOK_KEY));

	private static final ResourceKey<EntityType<?>> NYXARA_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Wildercord.id("nyxara"));
	public static final EntityType<NyxaraBoss> NYXARA = Registry.register(
		BuiltInRegistries.ENTITY_TYPE, NYXARA_KEY,
		EntityType.Builder.of(NyxaraBoss::new, MobCategory.MONSTER)
			.sized(1.46F, 3.52F)
			.eyeHeight(2.68F)
			.clientTrackingRange(16)
			.fireImmune()
			.build(NYXARA_KEY));

	public static void init() {
		FabricDefaultAttributeRegistry.register(VAELKHOR, VaelkhorBoss.createAttributes());
		FabricDefaultAttributeRegistry.register(KHARVOK, KharvokBoss.createAttributes());
		FabricDefaultAttributeRegistry.register(NYXARA, NyxaraBoss.createAttributes());
		FieldGuide.add(new FieldGuide.Entry("wildercord:vaelkhor", FieldGuide.Group.MONSTER, 0x60F5E0));
		FieldGuide.add(new FieldGuide.Entry("wildercord:kharvok", FieldGuide.Group.MONSTER, 0xFF8424));
		FieldGuide.add(new FieldGuide.Entry("wildercord:nyxara", FieldGuide.Group.MONSTER, 0xB46CFF));
		ServerTickEvents.END_SERVER_TICK.register(SovereignsMantleItem::tickServer);
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (level.getBlockState(pos).is(LEYLINE_CONDUIT)) {
				LeylineConduitBlock.interactConduit(level, pos, player);
				return InteractionResult.SUCCESS;
			}
			if (level.getBlockState(pos).is(CRUCIBLE_VENT)) {
				CrucibleVentBlock.interactVent(level, pos, player);
				return InteractionResult.SUCCESS;
			}
			if (level.getBlockState(pos).is(ASTRAL_PRISM)) {
				AstralPrismBlock.interactPrism(level, pos, player);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Wildercord.id("wildercord")))
			.register(out -> List.of(
				TRIAL_GATE_ITEM, TRIAL_TREASURY_ITEM, LEYLINE_CONDUIT_ITEM, CRUCIBLE_VENT_ITEM, ASTRAL_PRISM_ITEM,
				SOVEREIGN_HALBERD, LEYLINE_BELL_CHARM, LEYLINE_SIGIL,
				CRUCIBLE_MAUL, FORGEHEART_CENSER,
				ECLIPSE_TWINBLADE, ASTROLABE_DIAL,
				LEYLINE_SEAL, CRUCIBLE_SEAL, ECLIPSE_SEAL,
				SOVEREIGNS_MANTLE, SOVEREIGN_CROWN
			).forEach(out::accept));
	}
}
