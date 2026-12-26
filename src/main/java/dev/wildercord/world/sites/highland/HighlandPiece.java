package dev.wildercord.world.sites.highland;

import dev.wildercord.world.sites.RegionalPiece;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Shared geometry and furnishing helpers for Windscar Highland structure pieces. */
public abstract class HighlandPiece extends RegionalPiece {
	protected static final BlockState STONE = Blocks.STONE.defaultBlockState();
	protected static final BlockState ANDESITE = Blocks.ANDESITE.defaultBlockState();
	protected static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
	protected static final BlockState MOSSY_COBBLE = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
	protected static final BlockState BRICK = Blocks.STONE_BRICKS.defaultBlockState();
	protected static final BlockState MOSSY_BRICK = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
	protected static final BlockState CRACKED_BRICK = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
	protected static final BlockState SPRUCE = Blocks.SPRUCE_PLANKS.defaultBlockState();

	protected HighlandPiece(StructurePieceType type, int x, int y, int z, int width, int height, int depth, Direction facing) {
		super(type, x, y, z, width, height, depth, facing);
	}

	protected HighlandPiece(StructurePieceType type, CompoundTag tag) {
		super(type, tag);
	}

	protected final void footing(WorldGenLevel level, BoundingBox clip, int x0, int z0, int x1, int z1, int topY) {
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			int n = noise(x, topY, z);
			BlockState cap = n < 25 ? MOSSY_COBBLE : n < 60 ? ANDESITE : COBBLE;
			set(level, clip, cap, x, topY, z);
			fillColumnDown(level, n < 45 ? ANDESITE : STONE, x, topY - 1, z, clip);
		}
	}
}
