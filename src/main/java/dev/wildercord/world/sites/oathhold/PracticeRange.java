package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.state.properties.BellAttachType;

import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Under the striped archive roof, crossing from the street to
 * the wall. The practice mats are opposite on the same frontage.
 * All changes stay on the original paving or above it. */
final class PracticeRange {
    private PracticeRange(){}

    private static Block trim(WallCourt q){
        return switch(q.side()){
            case SOUTH -> COPPER;
            case WEST -> POLISHED_BLACKSTONE_BRICKS;
            case NORTH -> MINT;
            case EAST -> TEAL;
        };
    }

    static void bench(Stonework a,WallCourt q){
        Block metal=trim(q),cloth=Garrison.color(q.turn());
        for(int x=-5;x<=5;x++)for(int z=-3;z<=3;z++){
            int r=Math.abs(x);
            Block b=r<=1?SMOOTH_STONE:r==2?PALE:SPRUCE_PLANKS;
            if(z==-1)b=PALE;
            if(r==2 && Math.abs(z)==3)b=metal;
            a.put(x,0,z,b);
        }

        // Leave five files for through traffic and a cross aisle
        // at z=-1. The back stalls face the approach from the wall.
        for(int s:SIDES){
            a.post(s*3,1,-3,5,BEAM);
            a.put(s*3,1,-3,CHISELED_STONE_BRICKS);
            a.put(s*3,4,-3,metal);
            a.put(s*3,5,-3,GOLD);
            a.put(s*4,1,-3,BARREL);
            a.put(s*4,5,-3,TIMBER);
            a.put(s*4,1,-2,BARREL);
            a.put(s*3,1,-2,s<0?CRAFTING_TABLE:GRINDSTONE);
            a.along(s*5,5,-3,3,BEAM);
            a.corbel(s*5,4,2,SPRUCE_STAIRS,SOUTH);
            a.corbel(s*5,4,-2,SPRUCE_STAIRS,NORTH);
            a.put(s*5,4,3,metal);
            a.put(s*5,5,3,GOLD);
            a.put(s*4,5,3,TIMBER);
            a.put(s*4,4,3,cloth);
            a.put(s*4,3,3,WOOL.white());
            a.corbel(s*3,5,3,SPRUCE_STAIRS,s<0?WEST:EAST);
        }
        for(int z=0;z<=2;z++){
            a.put(-5,1,z,BEAM);
            a.stair(-4,1,z,SPRUCE_STAIRS,WEST);
        }
        a.put(-5,2,1,LANTERN);
        a.put(-5,2,2,POTTED_FERN);
        a.put(4,1,0,BARREL);
        a.put(4,1,2,BEAM);
        a.put(4,2,2,LANTERN);
        a.put(5,1,0,TIMBER);
        a.put(5,1,1,metal);
        a.put(5,1,2,TIMBER);
        switch(q.side()){
            case SOUTH -> maps(a);
            case WEST -> smith(a);
            case NORTH -> pennants(a,cloth);
            case EAST -> shafts(a);
        }
    }

    private static void maps(Stonework a){
        for(int s:SIDES){
            a.post(s*4,2,-3,4,BOOKSHELF);
            a.put(s*4,2,-2,s<0?POTTED_BLUE_ORCHID:LANTERN);
        }
        a.put(4,1,1,CARTOGRAPHY_TABLE);
        a.put(5,2,1,BOOKSHELF);
        a.put(5,3,1,CHISELED_BOOKSHELF);
        a.put(5,4,1,TIMBER);
        a.put(4,2,0,BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,BellAttachType.FLOOR));
        a.put(4,2,-3,LODESTONE);

        // A smaller echo of the archive bell. Keep the open sides
        // clear so the brass can be seen through the canopy ridge.
        for(int s:SIDES)for(int t:SIDES)a.put(s,9,t,SPRUCE_FENCE);
        a.box(-1,10,-1,1,10,1,BEAM);
        a.put(0,9,0,BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,BellAttachType.CEILING));
        a.box(-1,11,-1,1,11,1,COPPER);
        a.put(0,12,0,GOLD);
        a.put(0,13,0,LANTERN);
    }

    private static void smith(Stonework a){
        for(int s:SIDES){
            a.put(s*4,2,-3,CHISELED_POLISHED_BLACKSTONE);
            a.put(s*4,3,-3,FIREGLASS);
            a.put(s*4,4,-3,LIT);
            a.put(s*4,1,-2,BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING,SOUTH));
            a.put(s*4,2,-2,IRON_BARS);
            a.post(s*4,3,-2,8,DEEPSLATE_BRICKS);
            a.put(s*4,5,-2,COPPER_ROSE);
            a.put(s*4,9,-2,CHISELED_POLISHED_BLACKSTONE);
            a.put(s*4,10,-2,IRON_BARS);
            a.box(s*4-1,11,-3,s*4+1,11,-1,DEEPSLATE_TILE_SLAB);
        }
        a.put(4,1,1,SMITHING_TABLE);
        a.put(4,2,0,ANVIL);
        a.post(5,2,1,4,IRON_BARS);
        a.put(5,2,2,CHISELED_POLISHED_BLACKSTONE);
        a.put(5,2,0,IRON_BLOCK);
    }

    private static void pennants(Stonework a,Block cloth){
        for(int s:SIDES){
            a.put(s*4,2,-3,WOOL.white());
            a.put(s*4,3,-3,s<0?cloth:WOOL.cyan());
            a.put(s*4,4,-3,WOOL.lightBlue());
            a.post(s*5,8,3,11,BEAM);
            a.put(s*5,12,3,MINT);
            a.put(s*5,13,3,LANTERN);
        }
        a.across(-4,11,3,4,STRIPPED_BIRCH_LOG);
        a.panel(-4,10,3,new Block[]{cloth,WOOL.white(),WOOL.cyan()},
            "111 2 111",
            "101 1 101",
            "010   010");
        a.put(4,1,1,LOOM.defaultBlockState().setValue(LoomBlock.FACING,WEST));
        a.put(4,1,0,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        for(int z=0;z<=2;z++){
            a.put(5,4,z,z==1?WOOL.white():cloth);
            if(z!=0)a.put(5,3,z,z==2?MINT:WOOL.lightBlue());
        }
    }

    private static void shafts(Stonework a){
        for(int s:SIDES){
            a.post(s*4,2,-3,4,BAMBOO_BLOCK);
            a.put(s*4,3,-3,STRIPPED_BAMBOO_BLOCK);
            a.put(s*4,2,-2,s<0?HAY_BLOCK:STRIPPED_BAMBOO_BLOCK);
        }
        a.put(4,1,0,FLETCHING_TABLE);
        a.put(4,1,1,STONECUTTER);
        a.along(5,2,0,2,HAY_BLOCK);
        a.put(5,3,1,BAMBOO_BLOCK);
        a.put(5,4,1,TEAL);
        // A broad iron point and two cut flights on a pivot.
        a.put(0,9,0,BEAM);
        a.put(0,10,0,GOLD);
        a.panel(-4,12,0,new Block[]{TEAL,COPPER,STRIPPED_BAMBOO_BLOCK,MINT},
            "01    0  ",
            "112222003",
            "01    0  ");
    }

    static void drill(Stonework a,WallCourt q){
        boolean stairs=q.use()==WallCourt.Use.STAIRS;
        Block edge=trim(q);
        a.box(-6,0,-4,6,0,4,stairs?SMOOTH_SANDSTONE:COARSE_DIRT);
        a.across(-6,0,-4,6,BEAM);
        a.across(-6,0,4,6,PALE);
        for(int s:SIDES){
            a.along(s*6,0,-3,3,BEAM);
            a.put(s*6,0,4,edge);
        }
        if(stairs){
            for(int x:new int[]{-5,0,5})figure(a,q,x,-1,edge);
        }else{
            for(int x:new int[]{-3,3})figure(a,q,x,0,edge);
        }
    }

    private static void figure(Stonework a,WallCourt q,int x,int z,Block edge){
        // Keep the old target and post coordinates. An arrow lights
        // only this figure, directly from the target's own redstone
        // output. Nothing runs between shots.
        int hand=x==0?(q.turn()==1?-1:1):(x<0?-1:1);
        Block cloth=Garrison.color(q.turn());
        a.put(x,1,z,CHISELED_STONE_BRICKS);
        a.put(x,2,z,SPRUCE_FENCE);
        a.put(x,3,z,cloth);
        a.across(x-1,4,z,x+1,STRIPPED_OAK_LOG);
        a.put(x+hand*2,4,z,STRIPPED_OAK_LOG);
        a.put(x,4,z,HAY_BLOCK);
        a.put(x,4,z+1,TARGET);
        for(int s:SIDES){
            a.put(x+s,4,z+1,REDSTONE_LAMP);
            a.stair(x+s,5,z,SPRUCE_STAIRS,s>0?WEST:EAST);
            a.put(x+s,0,z,edge);
            a.put(x+s,0,4,edge);
        }
        a.put(x,5,z,HAY_BLOCK);
        a.put(x,6,z,CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING,SOUTH));
        a.put(x,7,z,q.side()==GateRoad.NORTH?BIRCH_SLAB:DARK_OAK_SLAB);
        a.put(x-hand,5,z+1,edge);
        a.put(x-hand,5,z,cloth);
        a.put(x+hand*2,5,z,SPRUCE_FENCE);
        a.put(x+hand*2,6,z,STRIPPED_BAMBOO_BLOCK);
        a.put(x+hand*2,7,z,SPRUCE_SLAB);

        // Short copper marks are flush with the track. Throw from
        // the chiseled starting tile just inside the flower beds.
        a.put(x,0,z+2,BRASS);
        a.put(x,0,4,CHISELED_STONE_BRICKS);
        a.put(x,0,-4,edge);
    }
}
