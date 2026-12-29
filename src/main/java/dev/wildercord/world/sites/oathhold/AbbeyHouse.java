package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;

/** East infirmary, west scriptorium, two dormitories and the two
 * kitchens. The same frames keep the outer roof line continuous but
 * the side facing the gardens has six arched entrances. */
final class AbbeyHouse {
    private static final Block OAK=STRIPPED_DARK_OAK_LOG, LIGHT=STRIPPED_BIRCH_LOG;
    private AbbeyHouse(){}

    static void wings(Stonework p){
        for(int s:SIDES){
            house(p.facade(s*55,0,0,SOUTH),s);
            meal(p.facade(s*55,0,-36,SOUTH),s==1);
            for(int a:new int[]{27,51,63}){
                SmallGardens.tree(p,s*a,-57,Theme.SCHOLARS_NE,a==51?0:2);
                p.put(a*s,1,-53,CHISELED_QUARTZ_BLOCK);
                p.put(a*s,2,-53,LANTERN);
            }
            for(int z=-52;z<=-34;z+=6){
                p.box(30*s-5,0,z-2,30*s+5,0,z+2,GRASS_BLOCK);
                for(int x:new int[]{26,30,34}){
                    p.put(x*s,1,z,CHISELED_STONE_BRICKS);
                    p.put(x*s,2,z,DIORITE_WALL);
                    p.put(x*s,3,z,CHISELED_QUARTZ_BLOCK);
                    p.put(x*s,4,z,QUARTZ_SLAB);
                    p.put(x*s,1,z+1,POPPY);
                    p.put(x*s+1,1,z-1,WHITE_TULIP);
                }
            }
        }
    }

    private static void house(Stonework p,int hand){
        p.box(-10,0,-8,10,0,52,PALE);
        p.box(-9,0,-7,9,0,51,BIRCH_PLANKS);
        p.box(-10,9,-8,10,9,52,OAK);
        p.box(-10,10,-8,10,10,52,BIRCH_PLANKS);
        p.box(-10,21,-8,10,21,52,SPRUCE_PLANKS);
        for(int s:SIDES){
            for(int z=-8;z<=52;z++){
                p.post(10*s,1,z,21,BOND);
                for(int y:new int[]{2,9,10,19})p.put(10*s,y,z,y==10?GOLD:MID);
                if((z+8)%10==0){
                    p.post(9*s,1,z,21,PALE);
                    p.post(11*s,1,z,21,QUARTZ_PILLAR);
                }
            }
            for(int z=-3;z<52;z+=10){
                var q=p.facade(10*s,0,z,s<0?WEST:EAST);
                if(s== -hand || z==27)arch(q,0,1,0,3,4,4,1,LOW,BOND);
                else lancet(q,0,2,0,3,3,3,WATERGLASS,HONEY);
                lancet(q,0,12,0,4,4,4,z==27?HONEY:PEARL,MINT);
                q.put(0,11,1,CHISELED_QUARTZ_BLOCK);
                q.put(0,10,2,LIT);
                if(z==7 || z==37){
                    var gable=q.facade(0,20,-2,SOUTH);
                    for(int x=-4;x<=4;x++)gable.post(x,0,4,6-Math.abs(x),WHITE);
                    pitch(gable,0,2,5,-3,4,5,TEAL,MINT);
                    lancet(gable,0,1,5,2,1,2,HONEY,LIT);
                }
            }
            int z=s<0?-8:52;
            var a=p.facade(0,0,z,s<0?NORTH:SOUTH);
            for(int x=-10;x<=10;x++)a.post(x,1,0,32-Math.abs(x),BOND);
            arch(a,0,1,0,3,4,4,1,MID,WHITE);
            a.across(-9,10,1,9,TEAL);
            wheel(a,0,25,1,4,6,false);
            for(int j:SIDES){
                a.post(8*j,1,1,21,QUARTZ_PILLAR);
                a.put(8*j,11,1,GOLD);
                lancet(a,6*j,2,0,2,3,3,PEARL,MINT);
                lancet(a,4*j,12,0,3,5,4,HONEY,PEARL);
                a.post(j*8,15,2,21,TEAL);
                mast(a,j*8,22,2,6,false);
            }
        }
        pitch(p,0,21,54,-10,12,13,BLUE,SKY);
        for(int z:new int[]{-6,2,12,22,32,42,49}){
            p.across(-9,8,z,9,DARK_OAK_LOG);
            p.across(-9,20,z,9,DARK_OAK_LOG);
            for(int i:SIDES){
                p.lamp(i*3,7,z,2,false);
                p.lamp(i*3,19,z,3,false);
            }
        }
        for(int t:SIDES){
            for(int z=6;z<=42;z+=6){
                zone(p,t,z,hand==1);
                for(int i=3;i<=9;i++){
                    p.put(i*t,10,z+3,OAK);
                    p.post(t*i,11,z+3,13,DARK_OAK_PLANKS);
                    if(i==3)p.post(t*i,14,z+3,20,STRIPPED_SPRUCE_LOG);
                    if(i%2==0)p.put(t*i,14,z+3,SPRUCE_SLAB);
                }
                p.put(t*7,11,z-1,BARREL);
                p.put(t*7,12,z-1,LANTERN);
                p.stair(t*4,11,z-2,DARK_OAK_STAIRS,NORTH);
                p.put(t*8,11,z+1,BOOKSHELF);
                p.put(t*8,12,z+1,POTTED_LILY_OF_THE_VALLEY);
                p.put(t*3,15,z+3,GOLD);
            }
            for(int y:new int[]{1,11}){
                p.put(t*5,y,48,SPRUCE_PLANKS);
                p.put(t*5,y+1,48,FLOWER_POT);
                p.put(t*6,y,49,BARREL);
                p.put(t*7,y,48,CAULDRON);
                p.put(t*6,y,47,CRAFTING_TABLE);
            }
        }
        if(hand==1){
            // The two salvaged doors are hung over the dispensary.
            for(int z:new int[]{24,30}){
                p.box(8,1,z-2,9,1,z+2,SPRUCE_PLANKS);
                for(int i=-1;i<=1;i++){
                    p.post(9,3,z+i,7,i==0?DARK_OAK_PLANKS:STRIPPED_SPRUCE_LOG);
                    p.put(9,4,z+i,BRASS);
                    p.put(9,7,z+i,MID);
                }
                p.put(8,2,z,BREWING_STAND);
                p.put(8,2,z+1,POTTED_POPPY);
            }
        }
        for(int z=-7;z<=51;z++){
            p.put(0,0,z,z%3==0?BOND:PALE);
            p.put(1,0,z,hand==1?MINT:SKY);
            p.put(-1,0,z,hand==1?MINT:SKY);
            p.put(0,10,z,z%3==0?BOND:PALE);
        }
        // Leave the ground passage below each dormitory stair open.
        for(int i=0;i<10;i++){
            int z=i-6,y=1+i;
            for(int x=4;x<=6;x++){
                p.post(x,y+1,z,16,AIR);
                p.stair(x,y,z,x==5?BIRCH_STAIRS:DARK_OAK_STAIRS,SOUTH);
                if(y>1)p.put(x,y-1,z,OAK);
            }
            for(int x:new int[]{3,7}){
                p.put(x,y,z,DARK_OAK_LOG);
                p.put(x,y+1,z,DARK_OAK_FENCE);
            }
        }
        p.box(3,10,4,7,10,4,BIRCH_PLANKS);
        p.box(3,11,4,7,15,4,AIR);
    }

    private static void zone(Stonework p,int s,int z,boolean medicine){
        if(medicine){
            p.put(s*7,1,z-1,BARREL);
            p.put(s*7,2,z-1,z%12==0?LANTERN:POTTED_AZURE_BLUET);
            p.put(s*8,1,z-1,BOOKSHELF);
            p.put(s*8,2,z-1,z%12==0?FLOWER_POT:BREWING_STAND);
            p.stair(s*4,1,z+2,BIRCH_STAIRS,SOUTH);
            p.put(s*4,1,z,WHITE);
            p.put(s*4,2,z,POTTED_ALLIUM);
            p.across(6*s-2,5,z-1,6*s+2,STAINED_GLASS_PANE.cyan());
        }else{
            p.box(s*8,1,z-2,s*8,4,z+2,BOOKSHELF);
            p.box(5*s-1,1,z,5*s+1,1,z,DARK_OAK_PLANKS);
            p.stair(5*s,1,z+1,DARK_OAK_STAIRS,SOUTH);
            p.put(5*s,2,z,SPRUCE_PRESSURE_PLATE);
            p.put(6*s,2,z,z%12==0?LANTERN:FLOWER_POT);
            p.put(4*s,2,z,CANDLE);
            p.put(s*6,1,z-2,CARTOGRAPHY_TABLE);
        }
    }

    private static void meal(Stonework p,boolean cook){
        p.box(-10,0,-14,10,0,14,PALE);
        p.box(-9,0,-13,9,0,13,STRIPPED_SPRUCE_LOG);
        // The pendant chains hang from these two beams. The open
        // strip between them admits the light of both rose windows.
        for(int s:SIDES){
            p.box(7*s-2,17,-14,7*s+2,17,14,BOND);
            p.along(4*s,17,-13,13,OAK);
            for(int z:new int[]{-8,0,8})p.put(4*s,17,z,BRASS);
        }
        for(int s:SIDES){
            var a=p.facade(0,0,s*14,s>0?SOUTH:NORTH);
            a.box(-10,1,0,10,17,0,PALE);
            arch(a,0,1,0,3,6,5,1,LOW,WHITE);
            for(int x=-10;x<=10;x++)a.post(x,18,0,28-Math.abs(x),BOND);
            for(int x=-4;x<=4;x++)for(int h=-4;h<=4;h++){
                if(x*x+h*h<=16)a.put(x,18+h,0,AIR);
            }
            wheel(a,0,18,1,5,8,cook);
            for(int k:SIDES){
                lancet(a,k*7,3,0,2,6,4,HONEY,PEARL);
                shaft(a,9*k,1,1,14,false);
                a.post(k*8,14,0,18,TEAL);
            }
            var wall=p.facade(s*10,0,0,s>0?EAST:WEST);
            wall.box(-13,1,0,13,17,0,BOND);
            for(int j=-9;j<=9;j+=9)lancet(wall,j,2,0,4,8,5,HONEY,WATERGLASS);
            // The old oak platforms carry the published daily walks.
            // Keep the full width and height of both walks. Broad
            // cross aisles lead to the serving counter and the ovens.
            p.box(4*s-1,1,-9,4*s+1,1,9,DARK_OAK_PLANKS);
            for(int z:new int[]{-2,6}){
                p.stair(2*s,1,z,BIRCH_STAIRS,s>0?EAST:WEST);
                p.stair(6*s,1,z,BIRCH_STAIRS,s>0?WEST:EAST);
            }
            if(s<0){
                table(p,s,-8,-4,cook);
                table(p,s,-1,1,cook);
                table(p,s,4,5,cook);
            }else{
                table(p,s,-6,-4,cook);
                table(p,s,0,4,cook);
            }
            for(int z:new int[]{-8,0,8})panier(p,4*s,16,z,9);
        }
        pitch(p,0,17,15,-15,12,13,TEAL,MINT);
        pantry(p,cook);
        for(int z:new int[]{-9,9}){
            p.box(-8,1,z-2,-8,6,z+2,LOW);
            p.post(-8,2,z,5,cook?SMOKER:BOOKSHELF);
            p.put(-7,1,z,cook?FURNACE:COMPOSTER);
            p.put(-7,1,z-1,BARREL);
            p.put(-7,2,z-1,LANTERN);
            p.put(-7,1,z+1,CRAFTING_TABLE);
        }
    }

    private static void table(Stonework p,int s,int start,int end,boolean cook){
        for(int z=start;z<=end;z++){
            boolean leg=z==start || z==end;
            p.put(2*s,1,z,leg?OAK:SPRUCE_PLANKS);
            p.put(6*s,1,z,leg?OAK:SPRUCE_PLANKS);
            p.stair(2*s,2,z,SPRUCE_STAIRS,s>0?WEST:EAST);
            p.stair(6*s,2,z,SPRUCE_STAIRS,s>0?EAST:WEST);
            p.put(4*s,2,z,leg?OAK:DARK_OAK_PLANKS);
            if(z==start)p.put(4*s,3,z,LANTERN);
            else if(z==end)p.put(4*s,3,z,cook?CAKE:s>0?POTTED_BLUE_ORCHID:POTTED_FERN);
            else if(z%2!=0)p.put(4*s,3,z,cook?BIRCH_PRESSURE_PLATE:FLOWER_POT);
        }
    }

    // Face the open kitchens, leaving a full aisle at x=7. The east
    // cooks set out cakes here. The herbalists dry leaves over their
    // water and keep notes for the infirmary on the chart table.
    private static void pantry(Stonework p,boolean cook){
        for(int s:SIDES){
            p.post(8,1,5*s,5,OAK);
            p.put(8,4,5*s,BRASS);
            p.put(8,1,4*s,BARREL);
            p.put(8,2,4*s,cook?s<0?PUMPKIN:MELON:s<0?POTTED_ALLIUM:POTTED_BLUE_ORCHID);
            p.put(8,1,3*s,STRIPPED_SPRUCE_LOG);
            p.put(8,2,3*s,s<0?LANTERN:cook?CAKE:BREWING_STAND);
            p.put(8,1,s,SPRUCE_PLANKS);
            p.put(8,2,s,cook?BIRCH_PRESSURE_PLATE:FLOWER_POT);
        }
        if(cook)p.put(8,1,-2,SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,WEST));
        else p.put(8,1,-2,CARTOGRAPHY_TABLE);
        p.put(8,1,2,cook?CRAFTING_TABLE:BOOKSHELF);
        p.put(8,1,0,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        p.along(8,5,-4,4,cook?BRASS:TEAL);
        for(int z=-4;z<=4;z+=2){
            p.put(8,6,z,z==0?LIT:cook?BARREL:BOOKSHELF);
            if(!cook && z!=0)p.leaf(8,4,z,FLOWERING_AZALEA_LEAVES);
        }
        p.lamp(8,4,0,1,false);
    }
}
