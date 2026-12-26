package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * All three defensive curtain wall rings, 48 bastion watchtowers, 8 twin-tower gatehouses with portcullises,
 * 8 arched stone moat bridges, the Acropolis retaining fortress wall & grand stairway, and harbor sea-gates.
 */
public final class OathholdFortifications {
	private OathholdFortifications() {}

	public static void build(OathholdCanvas c) {
		buildCurtainRing(c, OathholdOrigin.INNER_WALL_R, 6, 17, false);
		CityGates.place(c, false);
		buildInnerBastions(c);
		SovereignSteps.place(c);

		buildCurtainRing(c, OathholdOrigin.OUTER_WALL_R, 8, 20, true);
		CityGates.place(c, true);
		buildOuterBastions(c);
	}

	private static void buildCurtainRing(OathholdCanvas c, int r, int halfThick, int parapetY, boolean isOuter) {
		int outer = r + halfThick / 2;
		int inner = r - halfThick / 2;
		int minX = c.clipMinLx(), maxX = c.clipMaxLx();
		int minZ = c.clipMinLz(), maxZ = c.clipMaxLz();

		// South & North stretches
		for (int zSign : new int[]{1, -1}) {
			int z0 = zSign * (zSign > 0 ? inner : outer);
			int z1 = zSign * (zSign > 0 ? outer : inner);
			int loZ = Math.min(z0, z1), hiZ = Math.max(z0, z1);
			if (!c.intersects(-outer, loZ - 1, outer, hiZ + 1)) continue;
			int xStart = Math.max(-outer, minX), xEnd = Math.min(outer, maxX);
			for (int x = xStart; x <= xEnd; x++) {
				if (Math.abs(x) <= 9) continue; // Gate arch carved separately
				paintWallSliceZ(c, x, loZ, hiZ, zSign > 0 ? Direction.SOUTH : Direction.NORTH, parapetY, isOuter);
			}
		}

		// East & West stretches
		for (int xSign : new int[]{1, -1}) {
			int x0 = xSign * (xSign > 0 ? inner : outer);
			int x1 = xSign * (xSign > 0 ? outer : inner);
			int loX = Math.min(x0, x1), hiX = Math.max(x0, x1);
			if (!c.intersects(loX - 1, -outer, hiX + 1, outer)) continue;
			int zStart = Math.max(-outer, minZ), zEnd = Math.min(outer, maxZ);
			for (int z = zStart; z <= zEnd; z++) {
				if (Math.abs(z) <= 9) continue;
				if (isOuter && xSign > 0 && (Math.abs(z - 120) <= 13 || Math.abs(z + 120) <= 13)) {
					// Both faces and the submerged sill belong to SeaGates.
					continue;
				}
				paintWallSliceX(c, loX, hiX, z, xSign > 0 ? Direction.EAST : Direction.WEST, parapetY, isOuter);
			}
		}
	}

	private static void paintWallSliceZ(OathholdCanvas c, int x, int z0, int z1, Direction outDir, int parapetY, boolean isOuter) {
		int outZ = outDir == Direction.SOUTH ? z1 : z0;
		int inZ = outDir == Direction.SOUTH ? z0 : z1;
		c.fillDeepslateBase(x, -5, z0, x, 4, z1);
		c.fillWeatheredStone(x, 5, z0, x, parapetY - 1, z1);
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			c.set(x, parapetY, z, OathholdCanvas.POLISHED_ANDESITE);
		}
		// Outer machicolated corbels + arrow slits + crenellations + alternating lanterns
		c.set(x, parapetY, outZ, OathholdCanvas.TUFF_BRICKS);
		c.set(x, parapetY - 1, outZ + outDir.getStepZ(), ((x & 1) == 0) ? OathholdCanvas.TUFF_BRICKS : OathholdCanvas.AIR);
		c.set(x, parapetY, outZ + outDir.getStepZ(), OathholdCanvas.STONE_BRICKS);
		boolean merlon = Math.floorMod(x, 4) < 2;
		c.set(x, parapetY + 1, outZ + outDir.getStepZ(), OathholdCanvas.STONE_BRICKS);
		if (merlon) {
			c.set(x, parapetY + 2, outZ + outDir.getStepZ(), OathholdCanvas.STONE_BRICKS);
			c.set(x, parapetY + 3, outZ + outDir.getStepZ(), OathholdCanvas.slab(Blocks.STONE_BRICK_SLAB, false));
		}
		// Inner parapet low wall
		c.set(x, parapetY, inZ, OathholdCanvas.STONE_BRICKS);
		c.set(x, parapetY + 1, inZ, OathholdCanvas.STONE_BRICKS);

		// Wall lanterns & lower cyan soul-lantern sconces matching concept_city_walls_gatehouse_v2
		if (Math.floorMod(x, 8) == 0) {
			c.set(x, parapetY - 4, outZ + outDir.getStepZ(), OathholdCanvas.HANGING_LANTERN);
		}
		if (Math.floorMod(x, 16) == 8) {
			c.set(x, 6, outZ + outDir.getStepZ(), OathholdCanvas.HANGING_SOUL_LANTERN);
		}
		// Exterior timber access stairways inside curtain wall every 128 blocks
		int mod = Math.floorMod(x, 128);
		if (mod >= 48 && mod < 48 + parapetY && Math.abs(x) > 36) {
			int stepY = mod - 48 + 1;
			int stepZ = outDir == Direction.SOUTH ? inZ - 1 : inZ + 1;
			c.fill(x, 1, stepZ, x, stepY - 1, stepZ, OathholdCanvas.STONE_BRICKS);
			c.set(x, stepY, stepZ, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));
		}
	}

	private static void paintWallSliceX(OathholdCanvas c, int x0, int x1, int z, Direction outDir, int parapetY, boolean isOuter) {
		int outX = outDir == Direction.EAST ? x1 : x0;
		int inX = outDir == Direction.EAST ? x0 : x1;
		c.fillDeepslateBase(x0, -5, z, x1, 4, z);
		c.fillWeatheredStone(x0, 5, z, x1, parapetY - 1, z);
		for (int x = x0 + 1; x <= x1 - 1; x++) {
			c.set(x, parapetY, z, OathholdCanvas.POLISHED_ANDESITE);
		}
		c.set(outX, parapetY, z, OathholdCanvas.TUFF_BRICKS);
		c.set(outX + outDir.getStepX(), parapetY - 1, z, ((z & 1) == 0) ? OathholdCanvas.TUFF_BRICKS : OathholdCanvas.AIR);
		c.set(outX + outDir.getStepX(), parapetY, z, OathholdCanvas.STONE_BRICKS);
		boolean merlon = Math.floorMod(z, 4) < 2;
		c.set(outX + outDir.getStepX(), parapetY + 1, z, OathholdCanvas.STONE_BRICKS);
		if (merlon) {
			c.set(outX + outDir.getStepX(), parapetY + 2, z, OathholdCanvas.STONE_BRICKS);
			c.set(outX + outDir.getStepX(), parapetY + 3, z, OathholdCanvas.slab(Blocks.STONE_BRICK_SLAB, false));
		}
		c.set(inX, parapetY, z, OathholdCanvas.STONE_BRICKS);
		c.set(inX, parapetY + 1, z, OathholdCanvas.STONE_BRICKS);

		if (Math.floorMod(z, 8) == 0) {
			c.set(outX + outDir.getStepX(), parapetY - 4, z, OathholdCanvas.HANGING_LANTERN);
		}
		if (Math.floorMod(z, 16) == 8) {
			c.set(outX + outDir.getStepX(), 6, z, OathholdCanvas.HANGING_SOUL_LANTERN);
		}
		int mod = Math.floorMod(z, 128);
		if (mod >= 48 && mod < 48 + parapetY && Math.abs(z) > 36 && Math.abs(Math.abs(z) - 120) > 22) {
			int stepY = mod - 48 + 1;
			int stepX = outDir == Direction.EAST ? inX - 1 : inX + 1;
			c.fill(stepX, 1, z, stepX, stepY - 1, z, OathholdCanvas.STONE_BRICKS);
			c.set(stepX, stepY, z, OathholdCanvas.stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, false));
		}
	}

	private static void buildInnerBastions(OathholdCanvas c) {
		int r = OathholdOrigin.INNER_WALL_R;
		int[][] spots = {
			{-r, r}, {r, r}, {-r, -r}, {r, -r},
			{-112, r}, {112, r}, {-112, -r}, {112, -r},
			{-r, -112}, {-r, 112}, {r, -112}, {r, 112}
		};
		for (int[] s : spots) {
			c.bastionTower(s[0], 0, s[1], 6, 24, 0, OathholdCanvas.DEEPSLATE_TILES, true);
		}
	}

	private static void buildOuterBastions(OathholdCanvas c) {
		int r = OathholdOrigin.OUTER_WALL_R;
		int[] pts = {-960, -720, -480, -240, 240, 480, 720, 960};
		for (int p : pts) {
			c.bastionTower(p, 0, r, 7, 29, 0, OathholdCanvas.DEEPSLATE_TILES, true);
			c.bastionTower(p, 0, -r, 7, 29, 0, OathholdCanvas.DEEPSLATE_TILES, true);
			c.bastionTower(-r, 0, p, 7, 29, 0, OathholdCanvas.DEEPSLATE_TILES, true);
			if (Math.abs(p) >= 240) {
				c.bastionTower(r, 0, p, 7, 29, 0, OathholdCanvas.DEEPSLATE_TILES, true);
			}
		}
		SeaGates.place(c);
	}

}
