package dev.wildercord.world.sites.masters;

import dev.wildercord.content.CourtGlazes;
import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class CourtKilnGalleryTest extends BuildingGallery {
    @Override protected void record() {
        square("kiln", 10);
        server(() -> {
            var palette = new Block[]{Blocks.GOLD_BLOCK, Blocks.IRON_BLOCK, Blocks.LAPIS_BLOCK,
                    Blocks.REDSTONE_BLOCK, Blocks.EMERALD_BLOCK, Blocks.GILDED_BLACKSTONE};
            var pick = Items.IRON_PICKAXE.getDefaultInstance();
            for (int index=0; index<palette.length; index++) {
                var tile = CourtGlazes.ALL.get(index);
                var state = CourtGlazes.masonry(palette[index].defaultBlockState());
                check(state.is(tile) && !state.isSignalSource(), "Palette conversion " + tile);
                var pos = BlockPos.containing(pos(2 - 2*(index % 3), index < 3 ? 2 : 0, 0));
                level.setBlock(pos, state, 3);
                var drops = Block.getDrops(state, level, pos, null);
                check(drops.size() == 1 && drops.getFirst().is(tile.asItem())
                        && drops.getFirst().getCount() == 1 && pick.isCorrectToolForDrops(state), "Harvest " + tile);
                if (index<3) level.setBlock(pos.below(), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 3);
                for(int j=0; j<5; j++)
                    level.setBlock(new BlockPos(3-index,169+j,-6), state, 3);
            }
            var ore = Blocks.RAW_IRON_BLOCK.defaultBlockState();
            check(CourtGlazes.masonry(ore) == ore, "Quarry specimen changed");
        });
        view("shelf", -1.45, 3.12, 5.8, 0, 1.5, 0);
        view("wall", .5, 3.5, -1, .5, 2.5, -6);
    }
}
