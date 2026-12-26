package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.DungeonWards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;

/**
 * A deep resonance chamber of the Hollow or Echo school, found by the bell tower over its shaft: a long ladder down to a hall
 * of amethyst and sculk, and a vault sealed with the school's element. Local y=0 is the chamber floor; the ground is
 * {@link #surface()} above it.
 */
public final class ResonanceChamberPiece extends MasterSitePiece {
	/** Blocks of the piece above the ground: the campanile and its spire. */
	static final int ABOVE = 22;

	public ResonanceChamberPiece(int x, int y, int z, Direction facing, boolean alt, int height) {
		super(MasterSites.RESONANCE_CHAMBER, x, y, z, 17, height, 17, facing, alt);
	}
	public ResonanceChamberPiece(CompoundTag tag) { super(MasterSites.RESONANCE_CHAMBER, tag); }
	@Override public String site() { return "master_resonance_chamber"; }
	@Override public List<String> schools() { return List.of("hollow", "echo"); }

	/** The ground's height above the chamber floor (where the shaft comes out). */
	public int surface() { return getBoundingBox().getYSpan() - ABOVE; }

	@Override public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
			BoundingBox bb, ChunkPos chunk, BlockPos reference) {
		DungeonWards.remember(level, this);
		BlockState wall = alt ? s(Blocks.TUFF_BRICKS) : s(Blocks.DEEPSLATE_TILES), trim = alt ? s(Blocks.POLISHED_TUFF) : s(Blocks.POLISHED_DEEPSLATE);
		BlockState patch = alt ? s(Blocks.AMETHYST_BLOCK) : s(Blocks.SCULK), light = alt ? s(Blocks.PEARLESCENT_FROGLIGHT) : s(Blocks.SEA_LANTERN);
		BlockState chiseled = alt ? s(Blocks.CHISELED_TUFF_BRICKS) : s(Blocks.CHISELED_DEEPSLATE);
		BlockState slab = alt ? s(Blocks.POLISHED_TUFF_SLAB) : s(Blocks.DEEPSLATE_TILE_SLAB);
		Block trimStairs = alt ? Blocks.POLISHED_TUFF_STAIRS : Blocks.POLISHED_DEEPSLATE_STAIRS;
		Block roofStairs = alt ? Blocks.TUFF_BRICK_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
		int s = surface();
		// The chamber.
		room(level, bb, 1, 0, 3, 15, 8, 16, wall);
		for (int x = 2; x <= 14; x++) for (int z = 4; z <= 15; z++) if (noise(x, z) < 30) set(level, bb, patch, x, 0, z);
		// A border round the floor and a resonance ring inlaid at its heart.
		for (int x = 2; x <= 14; x++) for (int z = 4; z <= 15; z++) {
			double d = dist(x, z, 8, 8);
			if (x == 2 || x == 14 || z == 4 || z == 15 || (d >= 2.5 && d < 3.3)) set(level, bb, trim, x, 0, z);
		}
		set(level, bb, chiseled, 8, 0, 8);
		// A corbel course under the ceiling, and ribs across it.
		for (int z = 5; z <= 14; z++) {
			set(level, bb, stair(trimStairs, Direction.WEST, true), 2, 7, z);
			set(level, bb, stair(trimStairs, Direction.EAST, true), 14, 7, z);
		}
		for (int x = 3; x <= 13; x++) {
			set(level, bb, stair(trimStairs, Direction.SOUTH, true), x, 7, 4);
			set(level, bb, stair(trimStairs, Direction.NORTH, true), x, 7, 15);
		}
		for (int[] c : new int[][]{{2, 4}, {14, 4}, {2, 15}, {14, 15}}) set(level, bb, trim, c[0], 7, c[1]);
		for (int x : new int[]{4, 8, 12}) fill(level, bb, x, 8, 4, x, 8, 15, trim);
		// Pilasters down both long walls, banded in the school's stone.
		for (int z : new int[]{6, 10, 14}) {
			pillar(level, bb, 2, z, 1, 7, trim, chiseled, trim);
			pillar(level, bb, 14, z, 1, 7, trim, chiseled, trim);
		}
		// The four resonant columns, lit at their crowns.
		for (int[] p : new int[][]{{4, 7}, {12, 7}, {4, 13}, {12, 13}}) {
			fill(level, bb, p[0], 1, p[1], p[0], 7, p[1], s(Blocks.AMETHYST_BLOCK));
			set(level, bb, trim, p[0], 1, p[1]);
			set(level, bb, light, p[0], 8, p[1]);
		}
		set(level, bb, light, 8, 8, 7);
		hangingLantern(level, bb, 8, 7, 10, 1, true);
		hangingLantern(level, bb, 4, 7, 10, 2, true); hangingLantern(level, bb, 12, 7, 10, 2, true);
		// Shelves of recorded tones along the back wall.
		fill(level, bb, 2, 1, 15, 3, 3, 15, s(Blocks.BOOKSHELF)); fill(level, bb, 13, 1, 15, 14, 3, 15, s(Blocks.BOOKSHELF));
		set(level, bb, s(alt ? Blocks.AMETHYST_CLUSTER : Blocks.CANDLE), 3, 4, 15); set(level, bb, s(alt ? Blocks.AMETHYST_CLUSTER : Blocks.CANDLE), 13, 4, 15);
		// The shaft: a ladder up to the ground, coming in through the front wall.
		fill(level, bb, 7, 1, 1, 9, s, 3, trim);
		fill(level, bb, 8, 1, 2, 8, s, 2, s(Blocks.LADDER).setValue(LadderBlock.FACING, Direction.NORTH));
		fill(level, bb, 8, 1, 3, 8, 2, 3, AIR);
		// The shaft door, framed and lintelled on the chamber side.
		set(level, bb, chiseled, 7, 1, 3); set(level, bb, chiseled, 9, 1, 3); set(level, bb, chiseled, 8, 3, 3);
		set(level, bb, stair(trimStairs, Direction.SOUTH, true), 8, 3, 4);
		sconce(level, bb, 7, 2, 4, Direction.NORTH, true); sconce(level, bb, 9, 2, 4, Direction.NORTH, true);
		// A paved court round the tower, ringed by standing tuning stones.
		for (int x = 2; x <= 14; x++) for (int z = 0; z <= 8; z++) {
			if (dist(x, z, 8, 2) > 6.2) continue;
			int n = noise(x, z);
			set(level, bb, n < 20 ? patch : n < 60 ? trim : wall, x, s, z);
			fillColumnDown(level, wall, x, s - 1, z, bb);
			fill(level, bb, x, s + 1, z, x, s + 3, z, AIR);
		}
		BlockState stone = alt ? s(Blocks.POLISHED_TUFF) : s(Blocks.POLISHED_DEEPSLATE), tip = alt ? s(Blocks.AMETHYST_CLUSTER) : s(Blocks.SCULK_SENSOR);
		for (int[] p : new int[][]{{1, 0}, {15, 0}, {1, 6}, {15, 6}, {4, 10}, {12, 10}}) {
			int h = 3 + noise(p[0], p[1]) % 3;
			fillColumnDown(level, wall, p[0], s - 1, p[1], bb);
			pillar(level, bb, p[0], p[1], s, s + h, chiseled, stone, chiseled);
			set(level, bb, tip, p[0], s + h + 1, p[1]);
		}
		// The stepped platform over the shaft.
		fill(level, bb, 5, s, 0, 11, s, 4, trim);
		for (int x = 5; x <= 11; x++) for (int z = 0; z <= 4; z++) fillColumnDown(level, wall, x, s - 1, z, bb);
		for (int z = 0; z <= 4; z++) {
			set(level, bb, stair(trimStairs, Direction.EAST, false), 4, s, z);
			set(level, bb, stair(trimStairs, Direction.WEST, false), 12, s, z);
			fillColumnDown(level, wall, 4, s - 1, z, bb); fillColumnDown(level, wall, 12, s - 1, z, bb);
		}
		for (int x = 5; x <= 11; x++) { set(level, bb, stair(trimStairs, Direction.SOUTH, false), x, s, 5); fillColumnDown(level, wall, x, s - 1, 5, bb); }
		for (int x = 6; x <= 10; x++) set(level, bb, chiseled, x, s, 2);
		set(level, bb, s(Blocks.LADDER).setValue(LadderBlock.FACING, Direction.NORTH), 8, s, 2);
		// The campanile: an open arcade round the old bell, a banded stone shaft, an open belfry and a needle spire.
		fill(level, bb, 5, s + 1, 0, 11, s + ABOVE - 1, 4, AIR);
		fill(level, bb, 6, s + 5, 0, 10, s + 10, 4, wall);
		fill(level, bb, 7, s + 5, 1, 9, s + 10, 3, AIR);
		fill(level, bb, 6, s + 4, 0, 10, s + 4, 4, trim);
		fill(level, bb, 6, s + 11, 0, 10, s + 11, 4, trim);
		fill(level, bb, 6, s + 8, 0, 10, s + 8, 4, chiseled);
		fill(level, bb, 7, s + 8, 1, 9, s + 8, 3, AIR);
		fill(level, bb, 6, s + 15, 0, 10, s + 15, 4, trim);
		for (int[] c : new int[][]{{6, 0}, {10, 0}, {6, 4}, {10, 4}}) pillar(level, bb, c[0], c[1], s + 1, s + 15, chiseled, trim, chiseled);
		for (int y : new int[]{s + 6, s + 7, s + 9, s + 10}) {
			set(level, bb, AIR, 8, y, 0); set(level, bb, AIR, 8, y, 4); set(level, bb, AIR, 6, y, 2); set(level, bb, AIR, 10, y, 2);
		}
		set(level, bb, light, 8, s + 5, 2);
		// Round arch heads over the arcade and the belfry openings, a low parapet in the belfry.
		for (int y : new int[]{s + 3, s + 14}) {
			for (int z : new int[]{0, 4}) {
				set(level, bb, stair(trimStairs, Direction.EAST, true), 7, y, z); set(level, bb, stair(trimStairs, Direction.WEST, true), 9, y, z);
			}
			for (int x : new int[]{6, 10}) {
				set(level, bb, stair(trimStairs, Direction.SOUTH, true), x, y, 1); set(level, bb, stair(trimStairs, Direction.NORTH, true), x, y, 3);
			}
		}
		for (int x = 7; x <= 9; x++) { set(level, bb, slab, x, s + 12, 0); set(level, bb, slab, x, s + 12, 4); }
		for (int z = 1; z <= 3; z++) { set(level, bb, slab, 6, s + 12, z); set(level, bb, slab, 10, s + 12, z); }
		BlockState bell = s(Blocks.BELL).setValue(BellBlock.FACING, Direction.EAST).setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING);
		set(level, bb, bell, 8, s + 3, 2);
		set(level, bb, bell, 8, s + 14, 2);
		spire(level, bb, 8, 2, 2, s + 16, roofStairs, wall, chiseled, alt ? s(Blocks.AMETHYST_CLUSTER) : Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState());
		for (int[] c : new int[][]{{5, 0}, {11, 0}, {5, 4}, {11, 4}}) { set(level, bb, chiseled, c[0], s + 1, c[1]); set(level, bb, s(alt ? Blocks.LANTERN : Blocks.SOUL_LANTERN), c[0], s + 2, c[1]); }
		// The vault, sealed with the school's element, behind a columned front.
		room(level, bb, 5, 0, 11, 11, 5, 16, trim);
		for (int x : new int[]{6, 10}) pillar(level, bb, x, 10, 1, 4, trim, chiseled, trim);
		for (int x = 7; x <= 9; x++) set(level, bb, stair(trimStairs, Direction.NORTH, true), x, 4, 10);
		set(level, bb, chiseled, 8, 5, 10);
		var e = element(school());
		sealDoorAcross(level, bb, 11, 7, 9, 1, 3, e, e);
		set(level, bb, light, 8, 5, 13);
		chest(level, bb, 8, 1, 14, rewardLoot(), Direction.SOUTH, 2);
		toneChamber(level,bb,s);
		// Practice and the lectern.
		var post = alt ? s(Blocks.BIRCH_FENCE) : s(Blocks.DARK_OAK_FENCE);
		dummy(level, bb, 6, 1, 7, post); dummy(level, bb, 10, 1, 7, post);
		target(level, bb, 3, 1, 10, post); target(level, bb, 13, 1, 10, post);
		lectern(level, bb, 6, 1, 4);
		chest(level, bb, 13, 1, 4, MasterSites.supplies(site()), Direction.WEST, 1);
	}

	/** Count the bands of light on the descent. They draw closer near
	 * the bottom, where the voices of the court fall silent. */
	private void toneChamber(WorldGenLevel level, BoundingBox bb, int s) {
		var p=craft(level,bb);
		var light=alt?Blocks.PEARLESCENT_FROGLIGHT:Blocks.SEA_LANTERN;
		var rim=alt?Blocks.GOLD_BLOCK:Blocks.POLISHED_BLACKSTONE;
		var face=alt?Blocks.AMETHYST_BLOCK:Blocks.SCULK;
		var jewel=alt?Blocks.STAINED_GLASS.purple():Blocks.STAINED_GLASS.magenta();
		for(int y=5;y<s-2;y+=Math.min(12,4+y/7)){
			p.frame(7,y,1,9,3,rim);
			p.put(9,y,2,light);
			p.put(7,y,2,face);
			p.put(7,y+1,2,light);
		}
		for(int x:new int[]{1,15}){
			for(int i=0;i<3;i++){
				int z=6+3*i;
				int h=4+(i==1?2:0);
				p.post(x,1,z,h,light);
				p.post(x,2,z,h-1,jewel);
				p.put(x,h+1,z,rim);
				p.put(x,0,z,face);
			}
		}
		// Rosette seen at the foot of the shaft. The centre is over
		// the vault lintel so all nine seal blocks remain in place.
		p.panel(5,7,11,new Block[]{rim,face,jewel,light},
			"  010  "," 01210 ","0123210"," 01 10 ");
		for(int x=5;x<=11;x++)for(int z=4;z<=9;z++){
			int d=(x-8)*(x-8)+(z-7)*(z-7);
			if(d==9 || d==10)p.put(x,0,z,rim);
			if(d==5)p.put(x,0,z,face);
			if(d==1 || d==0)p.put(x,0,z,d==0?light:jewel);
		}
		for(int z:new int[]{5,9})for(int x:new int[]{6,10}){
			p.put(x,7,z,rim);
			p.put(x,6,z,light);
		}
	}

	@Override public List<BoundingBox> wardedBoxes() { return List.of(worldBox(5, 0, 11, 11, 5, 16)); }
}
