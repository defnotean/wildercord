package dev.wildercord.world.dungeons;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Which trees would grow into a dungeon, and so never grow. */
class ArenaTreesTest {
	private static final BoundingBox ARENA = new BoundingBox(0, 64, 0, 40, 80, 40);

	@Test
	void aTreeRootedInTheArenaReachesIt() {
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(20, 65, 20)));
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(0, 64, 40)), "On its very edge");
	}

	@Test
	void aTreeJustOutsideStillHangsItsCanopyIn() {
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(-ArenaTrees.OVERHANG, 70, 20)));
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(20, 70, 40 + ArenaTrees.OVERHANG)));
	}

	@Test
	void aTreeFarEnoughAwayGrows() {
		assertFalse(ArenaTrees.reaches(ARENA, new BlockPos(-ArenaTrees.OVERHANG - 1, 70, 20)));
		assertFalse(ArenaTrees.reaches(ARENA, new BlockPos(20, 70, 41 + ArenaTrees.OVERHANG)));
	}

	@Test
	void aTreeOnTopOfABuriedDungeonGrows() {
		assertFalse(ArenaTrees.reaches(ARENA, new BlockPos(20, 81, 20)), "Rooted above its roof");
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(20, 80, 20)), "Rooted on its top layer");
	}

	@Test
	void aTreeRootedJustUnderTheFloorStillGrowsIntoIt() {
		assertTrue(ArenaTrees.reaches(ARENA, new BlockPos(20, 64 - ArenaTrees.BELOW, 20)));
		assertFalse(ArenaTrees.reaches(ARENA, new BlockPos(20, 63 - ArenaTrees.BELOW, 20)), "Deep in a cave under it");
	}

	@Test
	void treeOverhangOnlyReadsReferencesInsideTheInnerFeatureRing() {
		var center = new ChunkPos(-283, 607);
		for (int side : new int[]{-1, 1}) {
			assertTrue(ArenaTrees.referenceAvailable(center, -283, 607));
			assertTrue(ArenaTrees.referenceAvailable(center, -283 + side, 607 - side));
			assertFalse(ArenaTrees.referenceAvailable(center, -283 + 2 * side, 607));
			assertFalse(ArenaTrees.referenceAvailable(center, -283, 607 + 2 * side));
		}
	}

	@Test
	void cityBiomesLeaveTheHarbourAndBothMoatsClear() {
		int x = -2840, y = 68, z = 9000;
		var centre = new BlockPos(x, y, z);
		for (int side : new int[]{-1, 1}) {
			for (int r : new int[]{1, 240, 625, 760, 980, 992}) {
				assertTrue(ArenaTrees.aboveCity(centre.offset(side*r, 35, 45), x, y, z));
				assertTrue(ArenaTrees.aboveCity(centre.offset(125, -10, side*r), x, y, z));
			}
			assertFalse(ArenaTrees.aboveCity(centre.offset(1008*side, 22, 4), x, y, z));
			assertFalse(ArenaTrees.aboveCity(centre.offset(1, 22, 1008*side), x, y, z));
		}
		assertFalse(ArenaTrees.aboveCity(centre.below(32), x, y, z));
		assertFalse(ArenaTrees.aboveCity(centre.above(133), x, y, z));
	}
}
