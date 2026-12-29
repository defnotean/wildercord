package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static dev.wildercord.world.sites.oathhold.OathholdCanvas.*;
import static java.lang.Math.*;

/** An old silk rinsing pool in the space between the low shops and the
 * Exchange. The cross street goes over the middle, along its original
 * centre line. Nothing is placed in an already generated city. */
final class Dyewater {
    private Dyewater(){}
    static final int EDGE=154, FOOT=-126;
    static BlockPos bank(BlockPos origin){return origin.offset(FOOT,1,EDGE);}
    static BlockPos hook(BlockPos origin){return bank(origin).offset(0,-1,-6);}
    static BlockPos stove(BlockPos origin){return origin.offset(-128,1,154);}
    static boolean open(ServerLevel level,BlockPos city){
        var shore=bank(city);
        for(int i=0;i<3;i++)if(!StreetStep.paved(level,shore.getX()+.5+i,shore.getY(),shore.getZ()+.5))return false;
        var water=hook(city);
        if(!level.hasChunkAt(water) || !level.getBlockState(water.above()).isAir())return false;
        for(int k=0;k<2;k++)if(!level.getBlockState(water.below(k)).is(Blocks.WATER))return false;
        return true;
    }
    static void place(OathholdCanvas c){
        if(!c.intersects(-129,131,-121,157))return;
        var green=COPPER_OXIDIZED;
        var wood=Blocks.DARK_OAK_PLANKS.defaultBlockState();
        var frame=Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
        var leaf=Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT,true);
        var lantern=Blocks.LANTERN.defaultBlockState();
        var hanging=lantern.setValue(BlockStateProperties.HANGING,true);
        // Only source water. A real shell separates the pool from the
        // street fill and vaults below. The shaded end is covered with lilies.
        for(int z=133;z<=153;z++){
            for(int x=-128;x<=-122;x++){
                boolean bank=x==-128 || x==-122 || z==133 || z==153 ||
                    (abs(x+125)==2 && (z<136 || z>151));
                c.set(x,-3,z,(floorMod(13*x+29*z,11)<2?Blocks.CLAY:
                    ((x+z)&1)==0?Blocks.TUFF:Blocks.MUD_BRICKS).defaultBlockState());
                if(bank){
                    c.fill(x,-2,z,x,0,z,Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                    c.set(x,0,z,z>151?wood:(z+x)%4==0?green:Blocks.POLISHED_ANDESITE.defaultBlockState());
                }else{
                    if(z==138 && x==-125 || z==150 && x==-124)c.set(x,-3,z,Blocks.SEA_LANTERN.defaultBlockState());
                    c.fill(x,-2,z,x,0,z,Blocks.WATER.defaultBlockState());
                }
            }
        }
        for(int x=-128;x<=-122;x++){
            for(int z=142;z<=144;z++)c.set(x,0,z,z==143?wood:green);
            for(int z=153;z<=156;z++)c.set(x,0,z,(z==156 || x==-128 || x==-122)?wood:
                (z==153 && (x&1)==0)?green:Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        for(int x=-127;x<=-123;x++){
            if((x&1)==0 || x==-123)c.set(x,1,x==-126?137:139,Blocks.LILY_PAD.defaultBlockState());
            if(x!=-125)c.set(x,1,141,Blocks.LILY_PAD.defaultBlockState());
        }
        // Paired vermilion arches across the footbridge. Open sky over
        // five by five blocks on the south side for a second rod.
        for(int x:new int[]{-128,-122}){
            for(int z:new int[]{141,145}){
                c.fill(x,0,z,x,4,z,frame);
                c.set(x,1,z,green);
                c.set(x,4,z,Blocks.CUT_COPPER.waxed().unaffected().defaultBlockState());
            }
            c.fill(x,4,142,x,4,144,wood);
            for(int z=140;z<=146;z++)
                c.set(x,5,z,slab(Blocks.DARK_PRISMARINE_SLAB,z==141 || z==145));
            c.set(x,3,143,hanging);
            for(int z:new int[]{134,151}){
                c.fill(x,1,z,x,2,z,Blocks.MANGROVE_FENCE.defaultBlockState());
                c.set(x,3,z,lantern);
            }
        }
        for(int z:new int[]{141,145}){
            c.fill(-127,4,z,-123,4,z,wood);
            c.fill(-126,5,z,-124,5,z,green);
            c.set(-125,3,z,hanging);
            for(int x=-126;x<=-124;x++)c.set(x,1,z,slab(Blocks.MANGROVE_SLAB,false));
        }
        // Old flowering tree and a ledge of flowers on the north sill.
        c.fill(-127,0,134,-127,4,134,frame);
        for(int z=132;z<=137;z++)for(int x=-129;x<=-124;x++){
            int d=abs(z-134)+abs(x+127);
            if(d<=3)c.set(x,5,z,leaf);
            if(d<=2 && d>0)c.set(x,4,z,leaf);
            if(d<=1)c.set(x,6,z,leaf);
        }
        c.set(-126,3,134,hanging);
        c.set(-128,3,135,hanging);
        for(int x=-125;x<=-123;x++){
            c.set(x,1,133,Blocks.MOSS_BLOCK.defaultBlockState());
            c.set(x,2,133,(x==-124?Blocks.CORNFLOWER:Blocks.ALLIUM).defaultBlockState());
        }
        for(int z=147;z<=149;z++)c.set(-122,1,z,stair(Blocks.SPRUCE_STAIRS,Direction.EAST,false));
        c.set(-128,1,154,Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,false));
        c.set(-128,1,155,Blocks.BARREL.defaultBlockState());
        c.set(-128,2,155,lantern);
        c.set(-122,1,154,stair(Blocks.SPRUCE_STAIRS,Direction.EAST,false));
        c.set(-122,1,155,stair(Blocks.SPRUCE_STAIRS,Direction.EAST,false));
    }
}
