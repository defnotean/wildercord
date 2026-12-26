package dev.wildercord.world.sites.belowkeeper;

import dev.wildercord.world.sites.RegionalPiece;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Shared geometry and furnishing helpers for Belowkeeper Hollows structure pieces. */
public abstract class BelowkeeperPiece extends RegionalPiece {
	protected static final BlockState DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
	protected static final BlockState COBBLED = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
	protected static final BlockState POLISHED = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
	protected static final BlockState BRICK = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
	protected static final BlockState CRACKED_BRICK = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
	protected static final BlockState TILE = Blocks.DEEPSLATE_TILES.defaultBlockState();
	protected static final BlockState CHISELED = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
	protected static final BlockState MOSSY_BRICK = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
	protected static final BlockState DARK_OAK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
	protected static final BlockState COPPER = Blocks.CUT_COPPER.waxed().unaffected().defaultBlockState();
	protected static final BlockState OXIDIZED_COPPER = Blocks.CUT_COPPER.waxed().oxidized().defaultBlockState();
	protected static final BlockState COPPER_GRATE = Blocks.COPPER_GRATE.waxed().oxidized().defaultBlockState();

	protected BelowkeeperPiece(StructurePieceType type, int x, int y, int z, int width, int height, int depth, Direction facing) {
		super(type, x, y, z, width, height, depth, facing);
	}

	protected BelowkeeperPiece(StructurePieceType type, CompoundTag tag) {
		super(type, tag);
	}

	protected final void footing(WorldGenLevel level, BoundingBox clip, int x0, int z0, int x1, int z1, int topY) {
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			int n = noise(x, topY, z);
			BlockState cap = n < 30 ? COBBLED : n < 70 ? BRICK : DEEPSLATE;
			set(level, clip, cap, x, topY, z);
			fillColumnDown(level, n < 50 ? COBBLED : DEEPSLATE, x, topY - 1, z, clip);
		}
	}
}
