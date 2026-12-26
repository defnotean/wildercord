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
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Dense 1:1 implementation of the Lower Sovereign City inside the Inner Wall:
 * Landscaped Circular Statue Fountain Plaza with Raised Sidewalks, Central Canal Promenade & Cafes,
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
		int cx = 0, cz = 176;
		if (!c.intersects(cx - 28, cz - 28, cx + 28, cz + 40)) return;

		// Processional carriageway (y=0) flanked by raised sidewalks (y=1) skirting the central Statue Fountain
		for (int x = Math.max(-24, c.clipMinLx()); x <= Math.min(24, c.clipMaxLx()); x++) {
			for (int z = Math.max(149, c.clipMinLz()); z <= Math.min(213, c.clipMaxLz()); z++) {
				double d = Math.sqrt((x - cx) * (x - cx) + (z - cz) * (z - cz));
				if (d <= 11.2) {
					if (d >= 9.6) {
						c.set(x, 1, z, OathholdCanvas.TUFF_BRICKS);
						c.set(x, 2, z, OathholdCanvas.slab(Blocks.STONE_BRICK_SLAB, false));
					} else if (d <= 2.6) {
						c.set(x, 1, z, OathholdCanvas.STONE_BRICKS);
						c.set(x, 2, z, OathholdCanvas.TUFF_BRICKS);
					} else {
						boolean glow = Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0;
						c.set(x, 0, z, glow ? OathholdCanvas.SEA_LANTERN : OathholdCanvas.STONE_BRICKS);
						c.set(x, 1, z, OathholdCanvas.WATER);
					}
				} else if (Math.abs(x) >= 12 && z <= 208) {
					c.set(x, 1, z, ((x + z) & 1) == 0 ? OathholdCanvas.STONE_BRICKS : OathholdCanvas.POLISHED_ANDESITE);
				} else if (Math.abs(x) == 11 && z <= 208 && z >= 152) {
					c.set(x, 1, z, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, x < 0 ? Direction.WEST : Direction.EAST, false));
				} else if (d <= 22.0 || Math.abs(x) <= 10) {
					c.set(x, 0, z, Math.floorMod(Math.round(d), 4) == 0 ? OathholdCanvas.TUFF_BRICKS : OathholdCanvas.POLISHED_ANDESITE);
				}
			}
		}

		// Central Sculpted Hero Knight Fountain Monument
		c.fill(cx - 1, 1, cz - 1, cx + 1, 4, cz + 1, OathholdCanvas.STONE_BRICKS);
		OathholdStreetscape.knightMonument(c, cx, 5, cz);

		// Corner boxwood hedges, ornate lamps, benches, stalls & supply wagons
		OathholdStreetscape.hedgePlanter(c, -23, 2, 152, -17, 158);
		OathholdStreetscape.hedgePlanter(c, 17, 2, 152, 23, 158);
		OathholdStreetscape.hedgePlanter(c, -23, 2, 194, -17, 200);
		OathholdStreetscape.hedgePlanter(c, 17, 2, 194, 23, 200);
		for (int[] l : new int[][]{{-13, 162}, {13, 162}, {-13, 190}, {13, 190}, {-14, 176}, {14, 176}, {-13, 206}, {13, 206}}) {
			OathholdStreetscape.ornateStreetLamp(c, l[0], 2, l[1], false);
		}
		OathholdStreetscape.parkBench(c, -13, 2, 170, Direction.EAST);
		OathholdStreetscape.parkBench(c, 13, 2, 170, Direction.WEST);
		OathholdStreetscape.parkBench(c, -13, 2, 182, Direction.EAST);
		OathholdStreetscape.parkBench(c, 13, 2, 182, Direction.WEST);

		OathholdStreetscape.marketStall(c, -20, 2, 176, Blocks.WOOL.red().defaultBlockState(), Blocks.WOOL.white().defaultBlockState(), 1);
		OathholdStreetscape.marketStall(c, 20, 2, 176, Blocks.WOOL.blue().defaultBlockState(), Blocks.WOOL.white().defaultBlockState(), 2);
		OathholdStreetscape.merchantWagon(c, -6, 1, 200, true, 3);
		OathholdStreetscape.merchantWagon(c, 6, 1, 156, true, 4);

		c.spawnMob(-7, 1, 160, AuraWorld.OATHBOUND_HALBERDIER, 45.0F, true);
		c.spawnMob(7, 1, 194, AuraWorld.OATHBOUND_BLADE_CHAMPION, -135.0F, true);
	}

	private static void buildCentralCanalAndBridges(OathholdCanvas c) {
		if (!c.intersects(-24, -44, 24, 150)) return;

		for (int z = Math.max(-9, c.clipMinLz()); z <= Math.min(148, c.clipMaxLz()); z++) {
			c.fill(-11, -3, z, -10, 1, z, OathholdCanvas.STONE_BRICKS);
			c.fill(10, -3, z, 11, 1, z, OathholdCanvas.STONE_BRICKS);
			boolean bridgeGap = Math.abs(z - 116) <= 4 || Math.abs(z - 56) <= 4 || Math.abs(z + 4) <= 4;
			if (!bridgeGap) {
				if (Math.floorMod(z, 8) == 0) {
					OathholdStreetscape.chainRailingBollard(c, -10, 2, z, Math.floorMod(z, 16) == 0);
					OathholdStreetscape.chainRailingBollard(c, 10, 2, z, Math.floorMod(z, 16) == 0);
				} else {
					c.set(-10, 2, z, OathholdStreetscape.horizontalChain(true));
					c.set(10, 2, z, OathholdStreetscape.horizontalChain(true));
				}
			}
		}

		// Three Arched Stone Footbridges across the Central Canal
		for (int bz : new int[]{116, 56}) {
			buildCanalBridge(c, bz);
		}

		// Five Masted Wooden Canal Cargo Barges moored in water (leaving z = 80 clear open water)
		// The flat bridge is a three-way junction with the first flight of stairs.
		c.fill(-13, -1, -8, 13, 0, -1, OathholdCanvas.STONE_BRICKS);
		c.fill(-12, 0, -7, 12, 0, -2, OathholdCanvas.POLISHED_ANDESITE);
		c.fill(-10, 1, -1, 10, 1, -1, OathholdCanvas.TUFF_BRICKS);
		c.clear(-11, 1, -9, 11, 2, -2);
		for (int[] boat : new int[][]{{0, 134}, {-3, 98}, {3, 72}, {0, 34}}) {
			OathholdStreetscape.canalBarge(c, boat[0], -1, boat[1], true);
		}

		// Canal-Side Promenade Cafe Patios, Benches, Planters & Villagers
		BlockState redCarpet = Blocks.CARPET.red().defaultBlockState();
		BlockState cyanCarpet = Blocks.CARPET.cyan().defaultBlockState();
		BlockState greenCarpet = Blocks.CARPET.green().defaultBlockState();
		BlockState whiteWool = Blocks.WOOL.white().defaultBlockState();
		for (int cz : new int[]{138, 102, 74, 40, 12}) {
			OathholdStreetscape.patioTable(c, -15, 1, cz, cz % 2 == 0 ? redCarpet : greenCarpet, whiteWool);
			OathholdStreetscape.patioTable(c, 15, 1, cz, cz % 2 == 0 ? cyanCarpet : redCarpet, whiteWool);
		}
		for (int tz : new int[]{128, 92, 66, 30, -16}) {
			OathholdStreetscape.treePlanter(c, -19, 0, tz, tz > 60);
			OathholdStreetscape.treePlanter(c, 19, 0, tz, tz <= 60);
			OathholdStreetscape.parkBench(c, -13, 1, tz - 2, Direction.EAST);
			OathholdStreetscape.parkBench(c, 13, 1, tz - 2, Direction.WEST);
		}
	}

	/** Arched stone footbridge over the Central Canal centered at local Z = {@code bz}. */
	public static void buildCanalBridge(OathholdCanvas c, int bz) {
		if (!c.intersects(-16, bz - 5, 16, bz + 5)) return;
		for (int x = -13; x <= 13; x++) {
			int archLift = Math.max(0, 3 - (x * x) / 40);
			c.fill(x, archLift, bz - 3, x, archLift, bz + 3, OathholdCanvas.POLISHED_ANDESITE);
			c.fill(x, archLift - 1, bz - 3, x, archLift - 1, bz + 3, OathholdCanvas.STONE_BRICKS);
			c.set(x, archLift + 1, bz - 3, OathholdCanvas.TUFF_BRICKS);
			c.set(x, archLift + 1, bz + 3, OathholdCanvas.TUFF_BRICKS);
			if (Math.abs(x) == 9) {
				c.set(x, archLift + 2, bz - 3, OathholdCanvas.LANTERN);
				c.set(x, archLift + 2, bz + 3, OathholdCanvas.LANTERN);
			}
		}
		c.fill(-12, -4, bz - 3, -11, 1, bz + 3, OathholdCanvas.STONE_BRICKS);
		c.fill(11, -4, bz - 3, 12, 1, bz + 3, OathholdCanvas.STONE_BRICKS);
	}

	private static void buildWestAqueduct(OathholdCanvas c) {
		if (!c.intersects(-216, -34, -120, 34)) return;
		for (int x = Math.max(-212, c.clipMinLx()); x <= Math.min(-126, c.clipMaxLx()); x++) {
			int mod = Math.floorMod(x, 10);
			boolean pier = mod <= 2;
			if (pier) {
				c.fillWeatheredStone(x, 1, 16, x, 13, 24);
			} else {
				int archBase = 10 - Math.max(0, 4 - Math.abs(mod - 6));
				c.fillWeatheredStone(x, archBase, 16, x, 13, 24);
			}
			c.fill(x, 14, 16, x, 15, 17, OathholdCanvas.STONE_BRICKS);
			c.fill(x, 14, 23, x, 15, 24, OathholdCanvas.STONE_BRICKS);
			c.fill(x, 14, 18, x, 14, 22, OathholdCanvas.MOSSY_STONE_BRICKS);
			c.fill(x, 15, 18, x, 15, 22, OathholdCanvas.WATER);
		}
		for (int z = Math.max(-28, c.clipMinLz()); z <= Math.min(22, c.clipMaxLz()); z++) {
			int mod = Math.floorMod(z, 10);
			boolean pier = mod <= 2;
			if (pier) {
				c.fillWeatheredStone(-202, 1, z, -194, 13, z);
			} else {
				int archBase = 10 - Math.max(0, 4 - Math.abs(mod - 6));
				c.fillWeatheredStone(-202, archBase, z, -194, 13, z);
			}
			c.fill(-202, 14, z, -201, 15, z, OathholdCanvas.STONE_BRICKS);
			c.fill(-195, 14, z, -194, 15, z, OathholdCanvas.STONE_BRICKS);
			c.fill(-200, 14, z, -196, 14, z, OathholdCanvas.MOSSY_STONE_BRICKS);
			c.fill(-200, 15, z, -196, 15, z, OathholdCanvas.WATER);
		}
		// Shaded arcade stalls, benches & greenery under and alongside the Aqueduct arches
		OathholdStreetscape.marketStall(c, -184, 1, 20, Blocks.WOOL.cyan().defaultBlockState(), Blocks.WOOL.white().defaultBlockState(), 11);
		OathholdStreetscape.marketStall(c, -154, 1, 20, Blocks.WOOL.orange().defaultBlockState(), Blocks.WOOL.white().defaultBlockState(), 12);
		OathholdStreetscape.parkBench(c, -168, 1, 14, Direction.NORTH);
		OathholdStreetscape.cargoCluster(c, -142, 1, 13, 13);
		OathholdStreetscape.hedgePlanter(c, -190, 0, 27, -172, 31);
	}

	private static void buildGrandMarketHall(OathholdCanvas c) {
		int x0 = -114, x1 = -56, z0 = 46, z1 = 86;
		if (!c.intersects(x0 - 4, z0 - 4, x1 + 4, z1 + 4)) return;

		c.clear(x0 + 1, 1, z0 + 1, x1 - 1, 18, z1 - 1);
		c.fill(x0, 0, z0, x1, 0, z1, OathholdCanvas.POLISHED_ANDESITE);
		c.fillWeatheredStone(x0, 1, z0, x1, 8, z0 + 1);
		c.fillWeatheredStone(x0, 1, z1 - 1, x1, 8, z1);
		c.fillWeatheredStone(x0, 1, z0, x0 + 1, 8, z1);
		c.fillWeatheredStone(x1 - 1, 1, z0, x1, 8, z1);
		for (int gx = x0 + 8; gx <= x1 - 8; gx += 10) {
			c.gothicArchZ(gx, 1, z0, z0 + 1, 3, 4, 2, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
			c.gothicArchZ(gx, 1, z1 - 1, z1, 3, 4, 2, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
		}
		for (int gz = z0 + 8; gz <= z1 - 8; gz += 10) {
			c.gothicArchX(x0, x0 + 1, 1, gz, 3, 4, 2, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
			c.gothicArchX(x1 - 1, x1, 1, gz, 3, 4, 2, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
		}

		c.fill(x0, 9, z0, x1, 14, z0, OathholdCanvas.CALCITE);
		c.fill(x0, 9, z1, x1, 14, z1, OathholdCanvas.CALCITE);
		c.fill(x0, 9, z0, x0, 14, z1, OathholdCanvas.CALCITE);
		c.fill(x1, 9, z0, x1, 14, z1, OathholdCanvas.CALCITE);
		for (int x = x0; x <= x1; x += 6) {
			c.fill(x, 9, z0, x, 14, z0, OathholdCanvas.DARK_OAK_LOG);
			c.fill(x, 9, z1, x, 14, z1, OathholdCanvas.DARK_OAK_LOG);
			if (x > x0 && x < x1) {
				c.set(x + 3, 11, z0, Blocks.GLASS_PANE.defaultBlockState());
				c.set(x + 3, 11, z1, Blocks.GLASS_PANE.defaultBlockState());
				c.set(x + 3, 7, z1 + 1, OathholdCanvas.HANGING_LANTERN);
			}
		}
		c.pitchedRoofX(x0, 15, z0, x1, z1, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, OathholdCanvas.CALCITE, OathholdCanvas.DARK_OAK);

		for (int mx = x0 + 6; mx <= x1 - 6; mx += 12) {
			c.fill(mx - 2, 1, 64, mx + 2, 1, 68, OathholdCanvas.SPRUCE);
			c.set(mx, 2, 65, OathholdCanvas.LANTERN);
			c.set(mx - 1, 1, 69, Blocks.BARREL.defaultBlockState());
			c.chest(mx + 1, 2, 66, Direction.SOUTH, OathholdSites.LOOT_MARKET, mx * 7L);
			c.set(mx, 8, 66, OathholdCanvas.HANGING_LANTERN);
		}
	}

	private static void buildBazaarSquare(OathholdCanvas c) {
		if (!c.intersects(-124, 88, -36, 154)) return;
		BlockState[] awnings = {
			Blocks.WOOL.red().defaultBlockState(),
			Blocks.WOOL.blue().defaultBlockState(),
			Blocks.WOOL.lime().defaultBlockState(),
			Blocks.WOOL.orange().defaultBlockState(),
			Blocks.WOOL.yellow().defaultBlockState(),
			Blocks.WOOL.white().defaultBlockState()
		};
		int idx = 0;
		for (int sz = 96; sz <= 140; sz += 14) {
			for (int sx = -110; sx <= -52; sx += 14) {
				BlockState roofA = awnings[idx % awnings.length];
				BlockState roofB = awnings[(idx + 1) % awnings.length];
				idx++;
				c.fill(sx - 3, 1, sz - 2, sx + 3, 1, sz + 2, OathholdCanvas.AIR);
				c.fill(sx - 2, 1, sz - 1, sx + 2, 1, sz - 1, OathholdCanvas.SPRUCE);
				for (int corner : new int[]{-2, 2}) {
					c.fill(sx + corner, 1, sz - 2, sx + corner, 3, sz - 2, Blocks.OAK_FENCE.defaultBlockState());
					c.fill(sx + corner, 1, sz + 2, sx + corner, 3, sz + 2, Blocks.OAK_FENCE.defaultBlockState());
				}
				for (int ax = sx - 2; ax <= sx + 2; ax++) {
					BlockState stripe = ((ax + sz) & 1) == 0 ? roofA : roofB;
					c.fill(ax, 4, sz - 2, ax, 4, sz + 2, stripe);
				}
				c.set(sx + 2, 2, sz - 1, Blocks.BARREL.defaultBlockState());
				c.set(sx - 1, 2, sz - 1, (idx & 1) == 0 ? Blocks.LOOM.defaultBlockState() : Blocks.CRAFTING_TABLE.defaultBlockState());
				c.set(sx - 2, 3, sz + 1, OathholdCanvas.HANGING_LANTERN);
			}
		}
		// Bazaar wagons, crate clusters, outdoor cafe tables & perimeter streetlamps
		OathholdStreetscape.merchantWagon(c, -80, 1, 132, false, 21);
		OathholdStreetscape.merchantWagon(c, -96, 1, 104, false, 22);
		OathholdStreetscape.cargoCluster(c, -44, 1, 96, 23);
		OathholdStreetscape.cargoCluster(c, -118, 1, 118, 24);
		OathholdStreetscape.patioTable(c, -44, 1, 108, Blocks.CARPET.orange().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
		OathholdStreetscape.patioTable(c, -44, 1, 134, Blocks.CARPET.red().defaultBlockState(), Blocks.WOOL.white().defaultBlockState());
		for (int lx : new int[]{-116, -80, -44}) {
			OathholdStreetscape.ornateStreetLamp(c, lx, 1, 90, false);
			OathholdStreetscape.ornateStreetLamp(c, lx, 1, 148, false);
		}
	}

	private static void buildGreatForgeHall(OathholdCanvas c) {
		int x0 = -186, x1 = -138, z0 = 54, z1 = 92;
		if (!c.intersects(x0 - 6, 32, x1 + 16, z1 + 6)) return;

		c.fillWeatheredStone(x0, 1, z0, x1, 10, z1);
		c.clear(x0 + 2, 1, z0 + 2, x1 - 2, 9, z1 - 2);
		c.gothicArchX(x1 - 2, x1 + 1, 1, 73, 4, 4, 2, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
		c.pitchedRoofX(x0, 11, z0, x1, z1, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, OathholdCanvas.BRICKS, OathholdCanvas.DARK_OAK);

		for (int cx : new int[]{-174, -154}) {
			c.fill(cx - 2, 1, 60, cx + 2, 30, 64, OathholdCanvas.BRICKS);
			c.fill(cx - 1, 2, 61, cx + 1, 31, 63, OathholdCanvas.BRICKS);
			c.set(cx, 32, 62, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
			c.clear(cx - 1, 1, 63, cx + 1, 4, 65);
			c.set(cx, 1, 63, Blocks.MAGMA_BLOCK.defaultBlockState());
			c.set(cx, 2, 63, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
			c.set(cx - 3, 1, 68, Blocks.BLAST_FURNACE.defaultBlockState());
			c.set(cx + 3, 1, 68, Blocks.ANVIL.defaultBlockState());
		}
		c.fill(-168, 1, 78, -160, 1, 82, OathholdCanvas.TUFF_BRICKS);
		c.fill(-167, 1, 79, -161, 1, 81, Blocks.LAVA.defaultBlockState());
		c.set(-152, 1, 84, Blocks.GRINDSTONE.defaultBlockState());
		c.chest(-144, 1, 60, Direction.WEST, OathholdSites.LOOT_ARMORY, 311L);

		// Open-Air Blacksmiths' Yard (z = 36..52): quenching basin, anvils, ore piles, wagon & armorer
		c.fill(-176, 1, 38, -170, 1, 42, OathholdCanvas.TUFF_BRICKS);
		c.fill(-175, 1, 39, -171, 1, 41, OathholdCanvas.WATER);
		for (int ax : new int[]{-164, -156, -148}) {
			c.set(ax, 1, 44, Blocks.ANVIL.defaultBlockState());
			c.set(ax + 2, 1, 44, Blocks.SMITHING_TABLE.defaultBlockState());
		}
		c.fill(-182, 1, 38, -179, 2, 41, Blocks.RAW_IRON_BLOCK.defaultBlockState());
		c.fill(-164, 1, 36, -160, 2, 38, Blocks.COAL_BLOCK.defaultBlockState());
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
