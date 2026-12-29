package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;
import net.minecraft.world.level.block.FenceGateBlock;

/** The working side of the curtain. Hayracks and double gates, armor
 * repair, public mess, apothecary, and a bank of protected targets. */
final class Remounts {
    private Remounts(){}
    private static void arcade(Stonework p,Block flag,int bays){
        int w=bays*6;
        p.box(-w,0,6,w,0,15,STONE_BRICKS);
        p.box(-w,1,6,w,11,6,STRIPPED_SPRUCE_LOG);
        p.box(-w-1,12,5,w+1,12,16,SPRUCE_PLANKS);
        p.box(-w-1,13,5,w+1,13,16,BOND);
        p.across(-w-1,13,17,w+1,LOW);
        p.across(-w,14,17,w,SPRUCE_FENCE);
        for(int x=-w;x<=w;x+=6){
            p.post(x,1,6,11,TIMBER);
            p.post(x,1,15,12,x%12==0?PALE:TIMBER);
            p.post(x,1,15,3,LOW);
            p.put(x,4,15,GOLD);
            p.put(x,10,15,BOND);
            p.along(x,11,6,15,TIMBER);
            p.put(x,14,17,CHISELED_QUARTZ_BLOCK);
            p.put(x,15,17,LANTERN);
            p.corbel(x,11,16,POLISHED_DIORITE_STAIRS,NORTH);
            p.corbel(x,12,17,POLISHED_DIORITE_STAIRS,NORTH);
            if(x<w){
                mould(p,x+3,4,15,3,4,3,BOND);
                p.along(x+3,11,6,14,BEAM);
                p.lamp(x+3,10,12,3,false);
                p.box(x+1,3,6,x+5,6,6,HONEY);
                p.post(x+3,2,6,6,SPRUCE_FENCE);
                p.put(x+3,5,6,LIT);
            }
        }
        for(int x=-w;x<=w;x++){
            Block cloth=x%6==0?BRASS:flag;
            p.along(x,12,16,17,cloth);
            if(x%3!=0)p.put(x,11,17,cloth);
        }
        for(int t:SIDES){
            p.along(w*t,14,5,17,SPRUCE_FENCE);
            p.along(w*t,1,6,15,SPRUCE_FENCE);
            p.post(w*t,6,16,9,BOND);
            p.corbel(w*t,9,17,QUARTZ_STAIRS,NORTH);
            p.lamp(w*t,8,17,2,false);
            for(int i=0;i<2;i++)for(int j=0;j<3;j++){
                int x=t*(w-4-i*2)+j-1;
                int y=13-i*3;
                p.leaf(x,y,18,FLOWERING_AZALEA_LEAVES);
                if(i==1)p.leaf(x,y+1,18,AZALEA_LEAVES);
                if(j==1)p.leaf(x,y-1,18,AZALEA_LEAVES);
                if(i==1 && j==1)p.leaf(x,y+2,18,FLOWERING_AZALEA_LEAVES);
            }
        }
        // The projection above the stables is a gallery. Climb it
        // from the same wall walk as the next gate.
        for(int i=1;i<=7;i++){
            int v=12-i;
            p.box(-2,13,v,2,12+i,v,ASHLAR);
            p.box(-2,14+i,v,2,18+i,v,AIR);
            for(int x=-2;x<=2;x++)p.stair(x,13+i,v,STONE_BRICK_STAIRS,NORTH);
        }
        p.box(-2,21,3,2,25,4,AIR);
        p.across(-1,13,14,1,GOLD);
    }

    static void stable(Stonework p,Block flag){
        arcade(p,flag,3);
        for(int t:SIDES){
            // Dividing wall, rear feed rack and an open aisle for the groom.
            p.box(t*3,1,6,t*3,4,15,SPRUCE_PLANKS);
            p.along(t*3,5,7,14,IRON_BARS);
            p.box(t*18,1,6,t*18,4,15,SPRUCE_PLANKS);
            p.along(t*18,5,7,14,IRON_BARS);
            for(int i=4;i<18;i++){
                int x=t*i;
                p.along(x,0,7,14,i%3==0?HAY_BLOCK:DIRT);
                if(i%6!=0)p.put(x,1,15,SPRUCE_FENCE);
                if(i>=9 && i<=10)p.put(x,1,15,SPRUCE_FENCE_GATE.defaultBlockState()
                    .setValue(FenceGateBlock.FACING,SOUTH));
            }
            p.box(t*15-1,1,7,t*15+1,2,9,HAY_BLOCK);
            p.put(15*t,3,7,HAY_BLOCK);
            p.put(t*5,1,8,WATER_CAULDRON);
            p.put(t*5,1,7,BARREL);
            p.across(t*11-2,1,7,t*11+2,SPRUCE_PLANKS);
            p.post(t*4,1,15,4,TIMBER);
            p.along(t*4,4,15,17,TIMBER);
            p.lamp(t*4,3,17,1,false);
            p.put(t*2,1,8,BARREL);
            p.put(t*2,2,8,LANTERN);
            p.put(t*2,1,10,CAULDRON);
            for(int j=0;j<=3;j++){
                p.post(t*16,1,16+j,j<2?2:1,HAY_BLOCK);
                p.put(t*17,1,16+j,HAY_BLOCK);
            }
        }
        p.across(-2,1,7,2,SPRUCE_PLANKS);
        p.put(0,1,7,LOOM);
        p.put(1,2,7,LANTERN);
        p.put(-1,2,7,FLOWER_POT);
    }

    static void armorer(Stonework p,Block flag){
        arcade(p,flag,3);
        for(int s:SIDES){
            p.box(11*s-4,1,6,11*s+4,6,8,LOW);
            p.box(11*s-2,7,6,11*s+2,11,8,DEEPSLATE_BRICKS);
            p.across(11*s-3,1,9,11*s+3,NIGHT);
            var a=p.facade(11*s,0,8,SOUTH);
            a.box(-2,2,0,2,4,0,FIREGLASS);
            a.across(-2,2,0,2,LIT);
            a.box(-1,3,-1,1,4,-1,GLOWSTONE);
            mould(a,0,1,1,3,2,2,DARK);
            a.across(-2,2,1,2,IRON_BARS);
            a.put(0,5,1,GOLD);
            for(int t:SIDES)a.put(3*t,1,2,BLAST_FURNACE);
            a.across(-1,1,5,1,CHISELED_TUFF_BRICKS);
            a.put(0,2,5,ANVIL);
            a.put(s*3,1,5,WATER_CAULDRON);
            p.along(17*s,1,7,14,SPRUCE_PLANKS);
            p.put(s*17,2,11,RAW_IRON_BLOCK);
            p.put(s*17,2,10,COAL_BLOCK);
            p.put(s*17,2,13,LANTERN);
            p.put(8*s,1,16,GRINDSTONE);
            p.put(10*s,1,16,SMITHING_TABLE);
            p.across(s*14-1,1,17,s*14+1,BARREL);
        }
        p.across(-4,1,8,4,SPRUCE_PLANKS);
        p.put(0,1,8,CRAFTING_TABLE);
        p.put(3,2,8,RAW_COPPER_BLOCK);
        p.put(-3,2,8,LANTERN);
        p.across(-3,1,13,3,TIMBER);
        p.put(-3,2,13,GRINDSTONE);
        p.put(3,2,13,LANTERN);
        p.put(0,1,13,SMITHING_TABLE);
    }

    static void hall(Stonework p,Block cloth,boolean care){
        int w=care?11:16;
        Block tile=care?TEAL:DEEPSLATE_TILES;
        for(int x=-w;x<=w;x++)for(int z=7;z<=15;z++)
            p.put(x,0,z,care?BOND:SPRUCE_PLANKS);
        p.box(-w,1,6,w,8,6,care?WHITE:ASHLAR);
        for(int s:SIDES){
            int x=w*s;
            p.box(x,1,6,x,8,15,care?PALE:STRIPPED_SPRUCE_LOG);
            p.box(x,3,9,x,6,12,care?WATERGLASS:HONEY);
            p.along(x,2,9,12,BEAM);
            p.box(s*5-2,3,6,s*5+2,6,6,HONEY);
            for(int u:new int[]{3,9,w}){
                p.post(u*s,1,15,8,TIMBER);
                p.put(u*s,1,15,CHISELED_STONE_BRICKS);
                p.put(u*s,7,15,BRASS);
                p.along(u*s,8,6,15,TIMBER);
                p.corbel(u*s,7,16,SPRUCE_STAIRS,NORTH);
                p.lamp(u*s,6,16,2,false);
            }
            mould(p,6*s,2,15,3,3,2,BEAM);
            p.across(6*s-2,1,15,6*s+2,SPRUCE_PLANKS);
            p.put(4*s,2,15,LANTERN);
            p.put(8*s,2,15,POTTED_FERN);
            p.lamp(3*s,7,10,2,false);
        }
        for(int v=5;v<=17;v++){
            int y=14-Math.abs(11-v);
            p.box(-w-1,y-1,v,w+1,y,v,tile);
            for(int s:SIDES){
                p.post(w*s,8,v,y,BEAM);
                p.post((w+1)*s,y-1,v,y,SPRUCE_PLANKS);
            }
        }
        p.across(-w,14,11,w,care?MINT:COPPER);
        p.across(-w,8,17,w,BEAM);
        for(int x=-w;x<=w;x++){
            p.put(x,7,17,x%2==0?cloth:WOOL.white());
            if(x%2==0)p.put(x,6,17,cloth);
        }
        if(care){
            // Quiet infirmary. Space for four beds against a headboard
            // and a full block at each foot for a visiting player.
            for(int s:SIDES){
                p.across(6*s-3,1,7,6*s+3,STRIPPED_BIRCH_LOG);
                for(int x:new int[]{3*s,6*s,9*s}){
                    p.put(x,1,8,BIRCH_PLANKS);
                    p.put(x,2,8,x==6*s?POTTED_FERN:LANTERN);
                }
                p.along(10*s,1,7,14,SPRUCE_PLANKS);
                p.put(10*s,2,11,BREWING_STAND);
                p.put(10*s,2,12,POTTED_RED_TULIP);
                p.put(6*s,2,15,POTTED_BLUE_ORCHID);
                p.put(5*s,2,15,POTTED_OXEYE_DAISY);
            }
            p.across(-2,1,7,2,BIRCH_PLANKS);
            p.put(0,1,7,WATER_CAULDRON);
            p.put(-1,2,7,FLOWER_POT);
            p.put(1,2,7,BREWING_STAND);
            p.panel(-2,13,17,new Block[]{DYED_TERRACOTTA.green(),MINT,LIT},
                "  1  "," 101 ","11011","  2  ","  1  ");
            for(int x=-2;x<=2;x++)p.along(x,10,12,16,TIMBER);
        }else{
            for(int s:SIDES){
                int x=9*s;
                p.box(x-3,1,9,x+3,1,10,STRIPPED_BIRCH_LOG);
                for(int k=-3;k<=3;k++){
                    p.stair(x+k,1,11,SPRUCE_STAIRS,SOUTH);
                    p.stair(x+k,1,8,SPRUCE_STAIRS,NORTH);
                    if(k%2==0)p.put(x+k,2,9,k==0?LANTERN:CAKE);
                    if(k%3==0)p.put(x+k,2,10,FLOWER_POT);
                }
                p.box(s*14-1,1,7,s*14+1,2,7,BARREL);
                p.post(s*14,1,15,7,SPRUCE_LOG);
                p.put(s*14,8,15,GOLD);
            }
            p.across(-3,1,7,3,TIMBER);
            p.put(0,1,7,SMOKER);
            p.put(2,2,7,CAKE);
            p.put(-2,2,7,MELON);
            p.box(-1,2,6,1,8,6,BRICKS);
            p.put(0,2,6,LIT);
            p.put(0,3,6,IRON_BARS);
        }
    }

    static void range(Stonework p,Block flag){
        p.box(-11,0,8,11,0,20,SANDSTONE);
        for(int x=-11;x<=11;x++){
            p.put(x,0,16,DYED_TERRACOTTA.red());
            p.put(x,0,17,SMOOTH_SANDSTONE);
        }
        p.box(-11,1,7,11,9,8,HAY_BLOCK);
        p.box(-11,10,6,11,10,10,TIMBER);
        for(int x=-10;x<=10;x+=5){
            p.post(x,1,9,10,TIMBER);
            p.put(x,5,9,GOLD);
            p.post(x,10,9,12,SPRUCE_FENCE);
            p.put(x,13,9,LANTERN);
        }
        for(int x:new int[]{-8,-3,3,8}){
            p.post(x,1,10,3,SPRUCE_FENCE);
            p.box(x-1,2,10,x+1,4,10,flag);
            p.put(x,3,11,TARGET);
            p.put(x,7,9,BRASS);
            p.put(x,6,9,TARGET);
        }
        for(int s:SIDES){
            p.along(s*11,1,10,19,SPRUCE_FENCE);
            p.put(10*s,1,18,FLETCHING_TABLE);
            p.put(10*s,1,19,BARREL);
            p.put(10*s,2,19,LANTERN);
        }
        BowyerGallery.fit(p,flag);
    }
}
