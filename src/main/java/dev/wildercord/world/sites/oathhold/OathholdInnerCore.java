package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.town.BountyBoardBlock;
import dev.wildercord.town.Town;
import dev.wildercord.town.WayfarerKeeper;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * The Lower Sovereign City inside the inner wall.
 * Lantern Square, six canal boats, bridges and cafes,
 * Vibrant Grand Market Hall & Bazaar, Blacksmiths' Great Forge Yard, Arched Stone Aqueduct,
 * Two-Story Atrium Guildhall, Gilded Lantern Grand Inn + Beer-Garden, and Multi-Story Furnished Shops.
 */
public final class OathholdInnerCore {
	private OathholdInnerCore() {}

	public static void build(OathholdCanvas c) {
		if (!c.intersects(-OathholdOrigin.INNER_WALL_R, -OathholdOrigin.INNER_WALL_R,
			OathholdOrigin.INNER_WALL_R, OathholdOrigin.INNER_WALL_R)) return;

		buildFountainPlaza(c);
		buildCentralCanalAndBridges(c);
		buildWestAqueduct(c);
		buildGrandMarketHall(c);
		buildBazaarSquare(c);
		buildGreatForgeHall(c);
		buildCopperGuildhall(c);
		buildGrandInn(c);
		buildLowerCityTownhouses(c);
	}

	private static void buildFountainPlaza(OathholdCanvas c) {
		if (!c.intersects(-26, 150, 26, 212)) return;
		LanternSquare.PLAN.place(c, 0, 0, 176);
		c.spawnMob(-7, 1, 160, AuraWorld.OATHBOUND_HALBERDIER, 45.0F, true);
		c.spawnMob(7, 1, 194, AuraWorld.OATHBOUND_BLADE_CHAMPION, -135.0F, true);
	}

	private static void buildCentralCanalAndBridges(OathholdCanvas c) {
		if (c.intersects(-26, -9, 26, 149)) SixLightCanal.place(c);
	}

	/** The north bridge is covered. The market span carries the sun wheels. */
	public static void buildCanalBridge(OathholdCanvas c, int bz) {
		SixLightCanal.crossing(c, bz);
	}

	private static void buildWestAqueduct(OathholdCanvas c) {
		if (!c.intersects(-207, -32, -125, 46)) return;
		WestWater.PLAN.place(c);
		OathholdStreetscape.parkBench(c, -168, 1, 14, Direction.NORTH);
		OathholdStreetscape.cargoCluster(c, -142, 1, 13, 13);
		OathholdStreetscape.hedgePlanter(c, -196, 0, 28, -189, 32);
	}

	private static void buildGrandMarketHall(OathholdCanvas c) {
		if (!c.intersects(-118, 43, -50, 89)) return;
		HallOfWeights.PLAN.place(c, -84, 0, 66);
		for (int x = -108; x <= -60; x += 12)
			c.chest(x + 1, 2, 66, Direction.SOUTH, OathholdSites.LOOT_MARKET, x * 7L);
		c.lecternBook(-96, 1, 70, Direction.SOUTH, "Missing at the Weigh", "The Fruit Clerk", List.of(
			"First crate, eleven stone. Second crate, a wet baby in a red nightdress. Third crate, eleven stone.",
			"If anyone asks about the second crate, tell them she is at the inn. The cook has her. I am going back for my brother.",
			"Under the line, years later. I sent my first harvest to this very counter. They would only take payment for the fruit."
		));
	}

	private static void buildBazaarSquare(OathholdCanvas c) {
		if (!c.intersects(-124, 88, -36, 154)) return;
		GrandBazaar.PLAN.place(c);
		OathholdStreetscape.merchantWagon(c, -108, 1, 108, false, 21);
		OathholdStreetscape.merchantWagon(c, -60, 1, 120, false, 22);
		OathholdStreetscape.cargoCluster(c, -119, 1, 140, 23);
		OathholdStreetscape.cargoCluster(c, -47, 1, 145, 24);
		OathholdStreetscape.patioTable(c, -41, 1, 135, Blocks.CARPET.orange().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
		OathholdStreetscape.patioTable(c, -41, 1, 146, Blocks.CARPET.red().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
		c.lecternBook(-84, 1, 111, Direction.SOUTH, "On the Other Side", "A Seller of Rope", List.of(
			"The new swords are fine enough. I liked the old arch. The day the water came I ran my last coil through it, level with the roof.",
			"You could swim from one booth to the next if you held on tight. The dyer who refused to leave his loom went first."
		));
	}

	private static void buildGreatForgeHall(OathholdCanvas c) {
		if (!c.intersects(-191, 32, -128, 125)) return;
		HammerFoundry.PLAN.place(c, -164, 0, 73);
		c.chest(-144, 1, 60, Direction.WEST, OathholdSites.LOOT_ARMORY, 311L);
		c.lecternBook(-164, 11, 57, Direction.NORTH, "A Job for Six Panes", "Lampwright of the Forge", List.of(
			"One circular pane of yellow glass for the bow of a boat. Five more to be carried by hand. The girl wanted them all by morning.",
			"The water rose through the grate while I was working. We put out the coals and carried all six panes up here to cool.",
			"By the time they reached the boats, the market was a lake. I saw a line of little suns moving up the street, and one lamp in an upstairs window answering them."
		));
		OathholdStreetscape.merchantWagon(c, -132, 1, 46, true, 31);
		OathholdStreetscape.ornateStreetLamp(c, -132, 1, 56, false);
		OathholdStreetscape.ornateStreetLamp(c, -132, 1, 88, false);
	}

	private static void buildCopperGuildhall(OathholdCanvas c) {
		if (!c.intersects(111, 38, 161, 89)) return;
		CopperGuild.PLAN.place(c, 136, 0, 63);
		c.lecternBook(150, 1, 63, Direction.WEST,
			"Guild Ledger of Oathhold", "Grand Bursar", List.of(
				"Every merchant ship docking at East Harbor registers bullion and cloth with the Exchange.",
				"One entry is written in a child's hand. Six boats, thirty blankets, a lantern and one bell rope. Paid in full.",
				"The invoice is dated the night before the winter flood. The bearer wrote it by the light of the Gilded Lantern, across the canal from the market.",
				"If you can read the name on the back, carry word to the harbor. There are six crews still arguing over who gets to pay for supper."
			));
		c.chest(148, 1, 76, Direction.NORTH, OathholdSites.LOOT_TREASURY, 321L);
	}

	private static void buildGrandInn(OathholdCanvas c) {
		if (!c.intersects(24, 90, 79, 151)) return;
		LanternHouse.PLAN.place(c, 55, 0, 113);
		c.chest(43, 3, 97, Direction.SOUTH, OathholdSites.LOOT_MARKET, 401L * 17);
		c.bed(68, 6, 110, DyeColor.GREEN, Direction.EAST);
		for (int x : new int[]{42, 54, 66}) c.bed(x, 6, 120, DyeColor.RED, Direction.EAST);
		c.bed(71, 11, 98, DyeColor.ORANGE, Direction.EAST);
		for (int y : new int[]{11, 17}) {
			for (int row : new int[]{-1, 1}) {
				for (int x = 40; x <= 64; x += 8) {
					if (row < 0 && x >= 64) continue;
					c.bed(x, y, 113 + row * 10, y == 11 ? DyeColor.BLUE : DyeColor.CYAN, Direction.EAST);
				}
			}
		}
		c.lecternBook(48, 1, 117, Direction.EAST, "A Table for Six Crews", "Keeper of the Lamp", List.of(
			"One night in winter six boats came in through my front door. The last had a baby asleep in the flour sack.",
			"I took the burner out of the big lantern. A girl wrapped it in yellow glass and hung it in the bow of the lead boat.",
			"All six crews ate upstairs beside the wet sheets. They left a purse of coins for the person who rang the bell. It still hangs behind the counter."
		));
		c.set(54, 1, 132, Town.BOUNTY_BOARD.defaultBlockState().setValue(BountyBoardBlock.FACING, Direction.SOUTH));
		WayfarerKeeper cook = c.spawnMob(50, 1, 118, Town.KEEPER, 0.0F, true);
		if (cook != null) cook.setRole(WayfarerKeeper.Role.COOK);
	}

	private static void buildLowerCityTownhouses(OathholdCanvas c) {
		for (int gx = -192; gx <= 160; gx += 32) {
			for (int gz = -32; gz <= 160; gz += 32) {
				int x0 = gx + 3, x1 = gx + 29, z0 = gz + 3, z1 = gz + 29;
				if (!c.intersects(x0 - 3, z0 - 3, x1 + 3, z1 + 3)) continue;

				if (gx == 32 && gz == 64) {
					// Showcase Canal-Side Curio & Armor Shop-House with double-height mezzanine loft
					OathholdBuildings.build(c, 0, 35, 67, 55, 89, 2, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB,
						false, OathholdBuildings.Theme.CITADEL, false, 777);
					OathholdStreetscape.hedgePlanter(c, 57, 0, 68, 61, 88);
					OathholdStreetscape.patioTable(c, 58, 1, 78, Blocks.CARPET.red().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
					if (c.inClip(52, 1, 82)) {
						ArmorStand stand = EntityTypes.ARMOR_STAND.create(c.level().getLevel(), EntitySpawnReason.STRUCTURE);
						if (stand != null) {
							stand.snapTo(c.wx(52) + 0.5, c.wy(1), c.wz(82) + 0.5, 125.0F, 0.0F);
							stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
							stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
							stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
							stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
							c.level().addFreshEntityWithPassengers(stand);
						}
					}
					continue;
				}
				if (overlapsInnerLandmark(x0, z0, x1, z1)) continue;

				int h = OathholdCanvas.hash(gx, 11, gz);
				OathholdStreetscape.ornateStreetLamp(c, gx + 16, 1, gz + 1, false);
				OathholdStreetscape.parkBench(c, gx + 12, 1, gz + 1, Direction.SOUTH);
				OathholdStreetscape.cargoCluster(c, gx + 20, 1, gz + 1, h);

				if (h < 20) {
					OathholdStreetscape.treePlanter(c, gx + 16, 0, gz + 16, h < 10);
					c.fill(gx + 14, 1, gz + 8, gx + 18, 1, gz + 10, OathholdCanvas.STONE_BRICKS);
					c.set(gx + 16, 1, gz + 9, OathholdCanvas.WATER);
					OathholdStreetscape.patioTable(c, gx + 9, 1, gz + 16,
						Blocks.CARPET.yellow().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
					OathholdStreetscape.parkBench(c, gx + 22, 1, gz + 16, Direction.WEST);
				} else {
					buildMedievalBuilding(c, x0, z0, gx + 14, gz + 14, 2 + (h % 2),
						h < 50 ? Blocks.SPRUCE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS,
						h < 50 ? Blocks.SPRUCE_SLAB : Blocks.DEEPSLATE_TILE_SLAB,
						h % 7 == 0, gx * 31 + gz);
					buildMedievalBuilding(c, gx + 17, z0, x1, gz + 14, 2 + ((h + 1) % 2),
						h < 65 ? Blocks.DEEPSLATE_TILE_STAIRS : Blocks.CUT_COPPER_STAIRS.waxed().weathered(),
						h < 65 ? Blocks.DEEPSLATE_TILE_SLAB : Blocks.CUT_COPPER_SLAB.waxed().weathered(),
						false, gx * 37 + gz);
					buildMedievalBuilding(c, x0, gz + 17, x1, z1, 2 + ((h + 2) % 2),
						Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, h % 5 == 0, gx * 41 + gz);
				}
			}
		}
	}

	public static boolean overlapsInnerLandmark(int x0, int z0, int x1, int z1) {
		return OathholdOrigin.overlapsInnerLandmark(x0, z0, x1, z1);
	}

	/** Reusable detailed half-timbered stone-and-calcite medieval shop-house with furnished interior. */
	public static void buildMedievalBuilding(OathholdCanvas c, int x0, int z0, int x1, int z1, int stories,
			Block roofStair, Block roofSlab, boolean copperAccent, int seed) {
		OathholdBuildings.build(c, 0, x0, z0, x1, z1, stories, roofStair, roofSlab, copperAccent,
			OathholdBuildings.Theme.CITADEL, (seed & 1) == 0, seed);
	}
}
