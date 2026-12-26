package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Populates the entire 1,920x1,920 Outer Metropolitan Wards with 1:1 boulevards, raised sidewalks,
 * ring-canal promenades & moored cargo barges, patrol-ring supply depots, and 4 color-distinct
 * regional urban quadrants matching the Master Map and street concept renders.
 */
public final class OathholdOuterWards {
	private OathholdOuterWards() {}

	private static final BlockState ANDESITE = OathholdCanvas.POLISHED_ANDESITE;
	private static final BlockState STONE = OathholdCanvas.STONE_BRICKS;
	private static final BlockState COBBLESTONE = OathholdCanvas.COBBLESTONE;

	public static void build(OathholdCanvas c) {
		buildCausewaysAndArches(c);
		Lockside.place(c);
		buildOuterPatrolRing(c);
		buildUrbanGrid(c);
	}

	private static void buildCausewaysAndArches(OathholdCanvas c) {
		int outer = OathholdOrigin.OUTER_WALL_R - 8;
		int inner = OathholdOrigin.INNER_MOAT_OUTER + 1;

		// North & South Imperial Causeways with Raised Sidewalks
		if (c.intersects(-15, -outer, 15, outer)) {
			for (int z = Math.max(-outer, c.clipMinLz()); z <= Math.min(outer, c.clipMaxLz()); z++) {
				if (Math.abs(z) < inner) continue;
				if (Math.abs(z) >= 534 && Math.abs(z) <= 674) continue;
				paintRoadStripZ(c, z);
				if (Math.abs(z) > 280 && Math.floorMod(Math.abs(z), 144) == 108) {
					buildTriumphalArchZ(c, z);
				}
			}
		}

		// West & East Imperial Causeways with Raised Sidewalks
		if (c.intersects(-outer, -15, outer, 15)) {
			for (int x = Math.max(-outer, c.clipMinLx()); x <= Math.min(outer, c.clipMaxLx()); x++) {
				if (Math.abs(x) < inner) continue;
				if (x >= 500 || (x <= -536 && x >= -688)) continue;
				paintRoadStripX(c, x);
				if (Math.abs(x) > 280 && Math.floorMod(Math.abs(x), 144) == 108) {
					buildTriumphalArchX(c, x);
				}
			}
		}
	}

	private static void paintRoadStripZ(OathholdCanvas c, int z) {
		int az = Math.abs(z);
		boolean crosswalk = az <= 262 || az >= 942 || Math.floorMod(az, 48) <= 2;
		boolean nearArch = az > 270 && (Math.floorMod(az, 144) >= 100 && Math.floorMod(az, 144) <= 116);

		// Sunken cobblestone & deepslate carriageway with central andesite runner
		c.fill(-5, 0, z, 5, 0, z, COBBLESTONE);
		c.set(-5, 0, z, OathholdCanvas.DEEPSLATE_BRICKS);
		c.set(5, 0, z, OathholdCanvas.DEEPSLATE_BRICKS);
		c.fill(-1, 0, z, 1, 0, z, ANDESITE);

		if (crosswalk) {
			c.fillPaving(-11, 0, z, -6, z);
			c.fillPaving(6, 0, z, 11, z);
		} else {
			// Raised 1-block sidewalks with inward stone-brick stair curbs
			c.fill(-11, 1, z, -7, 1, z, ((z & 3) == 0) ? STONE : ANDESITE);
			c.fill(7, 1, z, 11, 1, z, ((z & 3) == 0) ? STONE : ANDESITE);
			c.set(-6, 1, z, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, false));
			c.set(6, 1, z, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));

			if (Math.floorMod(z, 16) == 8 && !nearArch) {
				OathholdStreetscape.ornateStreetLamp(c, -8, 2, z, false);
				OathholdStreetscape.ornateStreetLamp(c, 8, 2, z, false);
			}
			if (Math.floorMod(z, 32) == 24 && !nearArch && az < 928) {
				boolean cherry = Math.floorMod(z, 64) == 24;
				OathholdStreetscape.treePlanter(c, -9, 1, z, cherry);
				OathholdStreetscape.treePlanter(c, 9, 1, z, !cherry);
			}
			if (Math.floorMod(z, 32) == 14 && !nearArch) {
				OathholdStreetscape.parkBench(c, -9, 2, z, Direction.EAST);
				OathholdStreetscape.parkBench(c, 9, 2, z, Direction.WEST);
				OathholdStreetscape.flowerBox(c, -11, 2, z + 3, Direction.EAST);
				OathholdStreetscape.flowerBox(c, 11, 2, z + 3, Direction.WEST);
			}
			if (Math.floorMod(az, 64) == 48 && !nearArch) {
				int wx = (Math.floorMod(az, 128) < 64) ? -3 : 3;
				OathholdStreetscape.merchantWagon(c, wx, 1, z, true, z);
			}
		}
	}

	private static void paintRoadStripX(OathholdCanvas c, int x) {
		int ax = Math.abs(x);
		boolean crosswalk = ax <= 262 || ax >= 942 || Math.floorMod(ax, 48) <= 2;
		boolean nearArch = ax > 270 && (Math.floorMod(ax, 144) >= 100 && Math.floorMod(ax, 144) <= 116);

		c.fill(x, 0, -5, x, 0, 5, COBBLESTONE);
		c.set(x, 0, -5, OathholdCanvas.DEEPSLATE_BRICKS);
		c.set(x, 0, 5, OathholdCanvas.DEEPSLATE_BRICKS);
		c.fill(x, 0, -1, x, 0, 1, ANDESITE);

		if (crosswalk) {
			c.fillPaving(x, 0, -11, x, -6);
			c.fillPaving(x, 0, 6, x, 11);
		} else {
			c.fill(x, 1, -11, x, 1, -7, ((x & 3) == 0) ? STONE : ANDESITE);
			c.fill(x, 1, 7, x, 1, 11, ((x & 3) == 0) ? STONE : ANDESITE);
			c.set(x, 1, -6, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
			c.set(x, 1, 6, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, false));

			if (Math.floorMod(x, 16) == 8 && !nearArch) {
				OathholdStreetscape.ornateStreetLamp(c, x, 2, -8, true);
				OathholdStreetscape.ornateStreetLamp(c, x, 2, 8, true);
			}
			if (Math.floorMod(x, 32) == 24 && !nearArch && ax < 928) {
				boolean cherry = Math.floorMod(x, 64) == 24;
				OathholdStreetscape.treePlanter(c, x, 1, -9, cherry);
				OathholdStreetscape.treePlanter(c, x, 1, 9, !cherry);
			}
			if (Math.floorMod(x, 32) == 14 && !nearArch) {
				OathholdStreetscape.parkBench(c, x, 2, -9, Direction.SOUTH);
				OathholdStreetscape.parkBench(c, x, 2, 9, Direction.NORTH);
				OathholdStreetscape.flowerBox(c, x + 3, 2, -11, Direction.SOUTH);
				OathholdStreetscape.flowerBox(c, x + 3, 2, 11, Direction.NORTH);
			}
			if (Math.floorMod(ax, 64) == 48 && !nearArch) {
				int wz = (Math.floorMod(ax, 128) < 64) ? -3 : 3;
				OathholdStreetscape.merchantWagon(c, x, 1, wz, false, x);
			}
		}
	}

	private static void buildTriumphalArchZ(OathholdCanvas c, int cz) {
		if (!c.intersects(-15, cz - 5, 15, cz + 5)) return;
		c.fillWeatheredStone(-13, 1, cz - 3, 13, 18, cz + 3);
		c.gothicArchZ(0, 1, cz - 3, cz + 3, 5, 10, 4, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
		c.gothicArchZ(-9, 2, cz - 3, cz + 3, 1, 5, 2, OathholdCanvas.GOLD, OathholdCanvas.AIR);
		c.gothicArchZ(9, 2, cz - 3, cz + 3, 1, 5, 2, OathholdCanvas.GOLD, OathholdCanvas.AIR);
		// Gold-and-deepslate frieze band & crenellated parapet
		c.fill(-14, 17, cz - 4, 14, 17, cz + 4, OathholdCanvas.DEEPSLATE_BRICKS);
		c.fill(-14, 18, cz - 4, 14, 18, cz + 4, OathholdCanvas.TUFF_BRICKS);
		for (int x = -12; x <= 12; x += 2) {
			c.set(x, 18, cz - 4, OathholdCanvas.GOLD);
			c.set(x, 18, cz + 4, OathholdCanvas.GOLD);
		}
		c.fill(-13, 19, cz - 3, 13, 19, cz + 3, OathholdCanvas.POLISHED_ANDESITE);
		for (int x = -6; x <= 6; x += 2) {
			c.set(x, 20, cz - 3, OathholdCanvas.STONE_BRICKS);
			c.set(x, 20, cz + 3, OathholdCanvas.STONE_BRICKS);
		}
		// Twin Crenellated Upper Watch-Turrets matching boulevard concept art
		for (int tx : new int[]{-10, 10}) {
			c.fillWeatheredStone(tx - 2, 20, cz - 3, tx + 2, 25, cz + 3);
			c.clear(tx - 1, 21, cz - 2, tx + 1, 24, cz + 2);
			c.set(tx, 22, cz - 3, OathholdCanvas.IRON_BARS);
			c.set(tx, 22, cz + 3, OathholdCanvas.IRON_BARS);
			for (int dx = -2; dx <= 2; dx += 2) {
				c.set(tx + dx, 26, cz - 3, OathholdCanvas.STONE_BRICKS);
				c.set(tx + dx, 26, cz + 3, OathholdCanvas.STONE_BRICKS);
			}
			c.set(tx, 22, cz + 4, OathholdCanvas.HANGING_LANTERN);
			c.set(tx, 22, cz - 4, OathholdCanvas.HANGING_LANTERN);
		}
		c.wallBannerStrip(-4, 18, cz + 4, 3, Direction.SOUTH);
		c.wallBannerStrip(4, 18, cz + 4, 3, Direction.SOUTH);
		c.wallBannerStrip(-4, 18, cz - 4, 3, Direction.NORTH);
		c.wallBannerStrip(4, 18, cz - 4, 3, Direction.NORTH);
		c.spawnMob(-4, 1, cz, AuraWorld.OATHBOUND_HALBERDIER, cz > 0 ? 0.0F : 180.0F, true);
	}

	private static void buildTriumphalArchX(OathholdCanvas c, int cx) {
		if (!c.intersects(cx - 5, -15, cx + 5, 15)) return;
		c.fillWeatheredStone(cx - 3, 1, -13, cx + 3, 18, 13);
		c.gothicArchX(cx - 3, cx + 3, 1, 0, 5, 10, 4, OathholdCanvas.TUFF_BRICKS, OathholdCanvas.AIR);
		c.gothicArchX(cx - 3, cx + 3, 2, -9, 1, 5, 2, OathholdCanvas.GOLD, OathholdCanvas.AIR);
		c.gothicArchX(cx - 3, cx + 3, 2, 9, 1, 5, 2, OathholdCanvas.GOLD, OathholdCanvas.AIR);
		c.fill(cx - 4, 17, -14, cx + 4, 17, 14, OathholdCanvas.DEEPSLATE_BRICKS);
		c.fill(cx - 4, 18, -14, cx + 4, 18, 14, OathholdCanvas.TUFF_BRICKS);
		for (int z = -12; z <= 12; z += 2) {
			c.set(cx - 4, 18, z, OathholdCanvas.GOLD);
			c.set(cx + 4, 18, z, OathholdCanvas.GOLD);
		}
		c.fill(cx - 3, 19, -13, cx + 3, 19, 13, OathholdCanvas.POLISHED_ANDESITE);
		for (int z = -6; z <= 6; z += 2) {
			c.set(cx - 3, 20, z, OathholdCanvas.STONE_BRICKS);
			c.set(cx + 3, 20, z, OathholdCanvas.STONE_BRICKS);
		}
		for (int tz : new int[]{-10, 10}) {
			c.fillWeatheredStone(cx - 3, 20, tz - 2, cx + 3, 25, tz + 2);
			c.clear(cx - 2, 21, tz - 1, cx + 2, 24, tz + 1);
			c.set(cx - 3, 22, tz, OathholdCanvas.IRON_BARS);
			c.set(cx + 3, 22, tz, OathholdCanvas.IRON_BARS);
			for (int dz = -2; dz <= 2; dz += 2) {
				c.set(cx - 3, 26, tz + dz, OathholdCanvas.STONE_BRICKS);
				c.set(cx + 3, 26, tz + dz, OathholdCanvas.STONE_BRICKS);
			}
			c.set(cx + 4, 22, tz, OathholdCanvas.HANGING_LANTERN);
			c.set(cx - 4, 22, tz, OathholdCanvas.HANGING_LANTERN);
		}
		c.wallBannerStrip(cx + 4, 18, -4, 3, Direction.EAST);
		c.wallBannerStrip(cx + 4, 18, 4, 3, Direction.EAST);
		c.wallBannerStrip(cx - 4, 18, -4, 3, Direction.WEST);
		c.wallBannerStrip(cx - 4, 18, 4, 3, Direction.WEST);
		c.spawnMob(cx, 1, 4, AuraWorld.OATHBOUND_BASTION, cx > 0 ? 90.0F : -90.0F, true);
	}

	private static void buildOuterPatrolRing(OathholdCanvas c) {
		if (!c.intersects(-942, -942, 942, 942)) return;
		for (int p = -912; p <= 912; p += 32) {
			if (Math.abs(p) <= 24) continue;
			for (int s : new int[]{-934, 934}) {
				OathholdStreetscape.ornateStreetLamp(c, p, 1, s, false);
				if (s < 0 || Math.abs(p) >= 210) OathholdStreetscape.ornateStreetLamp(c, s, 1, p, true);
				if (Math.floorMod(p, 96) == 0) {
					OathholdStreetscape.cargoCluster(c, p + 4, 1, s, p);
					if (!(s > 0 && Math.abs(p) <= 240)) {
						OathholdStreetscape.merchantWagon(c, s - (s > 0 ? 4 : -4), 1, p + 6, true, p + s);
					}
				}
			}
		}
	}

	private static void buildUrbanGrid(OathholdCanvas c) {
		int startGridX = Math.max(-912, Math.floorDiv(c.clipMinLx() - 52, 48) * 48);
		int endGridX = Math.min(864, Math.floorDiv(c.clipMaxLx() + 4, 48) * 48);
		int startGridZ = Math.max(-912, Math.floorDiv(c.clipMinLz() - 52, 48) * 48);
		int endGridZ = Math.min(864, Math.floorDiv(c.clipMaxLz() + 4, 48) * 48);

		for (int gx = startGridX; gx <= endGridX; gx += 48) {
			for (int gz = startGridZ; gz <= endGridZ; gz += 48) {
				int x0 = gx + 4, x1 = gx + 44, z0 = gz + 4, z1 = gz + 44;
				if (!c.intersects(x0 - 4, z0 - 4, x1 + 4, z1 + 4)) continue;
				if (overlapsMajorFeature(x0, z0, x1, z1)) continue;

				WardStreets.build(c, WardPlan.at(x0, z0));
			}
		}
	}

	public static boolean overlapsMajorFeature(int x0, int z0, int x1, int z1) {
		return OathholdOrigin.overlapsMajorFeature(x0, z0, x1, z1);
	}
}
