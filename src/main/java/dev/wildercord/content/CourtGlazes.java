package dev.wildercord.content;

import java.util.List;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Fired ceramic, used in place of solid metal in the great schools' decorative palettes. */
public final class CourtGlazes {
    public static final Block SUNLEAF = tile("sunleaf_tile", MapColor.COLOR_YELLOW);
    public static final Block MOONPEARL = tile("moonpearl_tile", MapColor.QUARTZ);
    public static final Block COBALT = tile("cobalt_tile", MapColor.COLOR_BLUE);
    public static final Block CINNABAR = tile("cinnabar_tile", MapColor.COLOR_RED);
    public static final Block JADE = tile("jade_tile", MapColor.COLOR_LIGHT_GREEN);
    public static final Block STORMGILT = tile("stormgilt_tile", MapColor.COLOR_BLACK);
    public static final List<Block> ALL = List.of(SUNLEAF, MOONPEARL, COBALT, CINNABAR, JADE, STORMGILT);

    private CourtGlazes() {}

    private static Block tile(String name, MapColor color) {
        return WildercordBlocks.register(name, Block::new, BlockBehaviour.Properties.of().mapColor(color)
                .sound(SoundType.DEEPSLATE_TILES).strength(2F, 6F).requiresCorrectToolForDrops(), Rarity.COMMON);
    }

    public static BlockState masonry(BlockState state) {
        if (state.is(Blocks.GOLD_BLOCK)) return SUNLEAF.defaultBlockState();
        if (state.is(Blocks.IRON_BLOCK)) return MOONPEARL.defaultBlockState();
        if (state.is(Blocks.LAPIS_BLOCK)) return COBALT.defaultBlockState();
        if (state.is(Blocks.REDSTONE_BLOCK)) return CINNABAR.defaultBlockState();
        if (state.is(Blocks.EMERALD_BLOCK)) return JADE.defaultBlockState();
        if (state.is(Blocks.GILDED_BLACKSTONE)) return STORMGILT.defaultBlockState();
        return state;
    }

    static void init() {}
}
