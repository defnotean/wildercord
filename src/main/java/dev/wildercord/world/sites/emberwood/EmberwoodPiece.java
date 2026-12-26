package dev.wildercord.world.sites.emberwood;

import dev.wildercord.world.sites.RegionalPiece;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Shared geometry and furnishing helpers for Emberwood Reach structure pieces. */
public abstract class EmberwoodPiece extends RegionalPiece {
	protected static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
	protected static final BlockState BROWN_TERRACOTTA = Blocks.PACKED_MUD.defaultBlockState();
	protected static final BlockState MUD_BRICKS = Blocks.MUD_BRICKS.defaultBlockState();
	protected static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState();
	protected static final BlockState STONE_BRICK = Blocks.STONE_BRICKS.defaultBlockState();
	protected static final BlockState CRACKED_BRICK = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
	protected static final BlockState CHISELED_BRICK = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
	protected static final BlockState COARSE_DIRT = Blocks.COARSE_DIRT.defaultBlockState();
	protected static final BlockState PODZOL = Blocks.PODZOL.defaultBlockState();
	protected static final BlockState DARK_OAK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
	protected static final BlockState COPPER = Blocks.CUT_COPPER.waxed().exposed().defaultBlockState();

	protected EmberwoodPiece(StructurePieceType type, int x, int y, int z, int width, int height, int depth, Direction facing) {
		super(type, x, y, z, width, height, depth, facing);
	}

	protected EmberwoodPiece(StructurePieceType type, CompoundTag tag) {
		super(type, tag);
	}

	protected final void footing(WorldGenLevel level, BoundingBox clip, int x0, int z0, int x1, int z1, int topY) {
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			int n = noise(x, topY, z);
			BlockState cap = n < 30 ? MUD_BRICKS : n < 65 ? TERRACOTTA : STONE_BRICK;
			set(level, clip, cap, x, topY, z);
			fillColumnDown(level, n < 45 ? TERRACOTTA : Blocks.STONE.defaultBlockState(), x, topY - 1, z, clip);
		}
	}
}
