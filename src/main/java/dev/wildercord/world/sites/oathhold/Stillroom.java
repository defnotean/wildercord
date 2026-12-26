package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Open ward to the south of the kitchen. A public gallery overlooks
 * the sheets, and a second run across the city houses Cal's bindery. */
final class Stillroom {
    private Stillroom(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG,FIR=STRIPPED_SPRUCE_LOG;
    static void build(Stonework p,boolean wash){
        Block roof=wash?DARK:TEAL;
        Block blue=wash?SKY:DARK_PRISMARINE;
        Block wall=wash?BOND:CALCITE;
        p.box(-18,1,-9,18,11,-9,wall);
        p.box(-18,6,-9,18,6,-2,FIR);
        p.box(-17,6,-8,17,6,-3,SPRUCE_PLANKS);
        p.box(-18,11,-9,18,11,-2,OAK);
        for(int i=-18;i<=18;i+=6){
            for(int z:new int[]{-9,-3}){
                p.post(i,1,z,11,OAK);
                p.put(i,1,z,PALE);
                p.put(i,2,z,WHITE);
                p.put(i,5,z,FIR);
                p.put(i,6,z,BRASS);
                p.put(i,10,z,BRASS);
            }
            p.along(i,5,-9,-2,OAK);
            p.along(i,11,-9,-1,FIR);
            p.rib(i,8,-3,i,10,-1,FIR);
            p.put(i,6,-1,WHITE);
            p.put(i,7,-1,FIR);
            p.put(i,8,-1,LANTERN);
            for(int k:SIDES){
                p.corbel(i+k,4,-3,QUARTZ_STAIRS,k==1?WEST:EAST);
                p.corbel(i+k,9,-3,DARK_OAK_STAIRS,k==1?WEST:EAST);
            }
        }
        // Six individual bays. A set of double windows looks out
        // over the roof gardens behind the hillside.
        for(int u=-15;u<=15;u+=6){
            for(int j=-2;j<=2;j++){
                int x=u+j;
                p.put(x,5,-3,wash?WHITE:FIR);
                p.put(x,10,-3,FIR);
                p.put(x,6,-1,FIR);
                p.put(x,7,-1,blue);
                if(abs(j)==2)continue;
                p.post(x,2,-9,4,j==0?WATERGLASS:PEARL);
                p.post(x,8,-9,10,j==0?AZURE:WATERGLASS);
            }
            p.across(u-2,8,-3,u+2,DARK_OAK_FENCE);
            p.across(u-2,7,-3,u+2,SPRUCE_PLANKS);
            p.put(u,7,-3,BRASS);
            if(abs(u)!=9){
                p.box(u-1,7,-3,u+1,9,-3,AIR);
            }
            p.lamp(u,10,-1,1,false);
            p.lamp(u,5,-6,2,false);
            p.lamp(u,10,-6,1,false);
            p.stair(u+1,7,-7,SPRUCE_STAIRS,WEST);
            p.put(u,7,-7,wash?LOOM:CARTOGRAPHY_TABLE);
            p.put(u,8,-7,(u/3)%3==0?LANTERN:FLOWER_POT);
            p.put(u-1,7,-7,BOOKSHELF);
            p.put(u-1,8,-7,u>0?POTTED_ALLIUM:POTTED_OXEYE_DAISY);
        }
        for(int s:SIDES){
            // Leave both entrances clear at street level.
            p.along(18*s,7,-8,-4,FIR);
            p.along(18*s,8,-8,-4,DARK_OAK_FENCE);
            p.lamp(18*s,5,-6,2,false);
            p.along(18*s,10,-8,-4,blue);
            p.post(12*s,1,-7,3,BOOKSHELF);
            p.put(12*s,1,-8,BARREL);
            p.put(12*s,2,-8,LANTERN);
            p.post(12*s,7,-7,9,BOOKSHELF);
            p.post(12*s,7,-8,9,BOOKSHELF);
            for(int i:new int[]{6,18}){
                int x=s*i;
                p.leaf(x,11,-1,FLOWERING_AZALEA_LEAVES);
                p.leaf(x,10,-1,OAK_LEAVES);
                p.leaf(x+s,11,-1,OAK_LEAVES);
                p.leaf(x+s,10,-1,FLOWERING_AZALEA_LEAVES);
                p.leaf(x+s,9,-1,FLOWERING_AZALEA_LEAVES);
            }
        }
        roof(p,roof,wash);
        for(int side:SIDES){
            int u=19*side;
            p.along(u,10,-7,-3,FIR);
            for(int i=-2;i<=2;i++){
                int v=i-5;
                p.post(u,11,v,13-abs(i),wash?SKY:TEAL);
                p.put(u,11,v,i==0 || abs(i)==2?BRASS:PALE);
                p.put(u,12,v,abs(i)==2?OAK:i==0?LIT:AZURE);
                p.put(u,13-abs(i),v,BRASS);
                if(abs(i)==1){
                    p.lamp(u,9,v,1,false);
                    p.put(18*side,9,v,wash?POTTED_CORNFLOWER:POTTED_ALLIUM);
                }
            }
            p.put(u,14,-5,CHISELED_QUARTZ_BLOCK);
            p.put(u,15,-5,LANTERN);
        }
        p.put(0,6,-4,SEA_LANTERN);
        p.box(10,1,-8,10,8,-8,AIR);
        p.post(10,1,-9,9,OAK);
        for(int y=1;y<=7;y++)p.put(10,y,-8,LADDER.defaultBlockState().setValue(LadderBlock.FACING,SOUTH));
        counter(p,wash);
    }
    private static void roof(Stonework p,Block roof,boolean wash){
        for(int v=-10;v<=0;v++){
            int r=abs(v+5),h=17-r;
            for(int u=-19;u<=19;u++){
                boolean brass=abs(u)==19 || u%6==0;
                p.put(u,h-1,v,brass?BRASS:FIR);
                p.put(u,h,v,r==0?MINT:brass?COPPER_ROSE:roof);
                if(r==5)p.corbel(u,h-2,v,SPRUCE_STAIRS,v==0?NORTH:SOUTH);
                if(abs(u)==18)p.post(u,11,v,h-1,v==-5?AZURE:WHITE);
            }
        }
        for(int x:new int[]{-12,0,12}){
            for(int i=-3;i<=3;i++){
                int h=16-abs(i);
                p.post(x+i,12,-2,h,wash?BOND:FIR);
                p.post(x+i,12,-1,h,wash?BOND:FIR);
                p.along(x+i,h+1,-4,-1,roof);
                p.put(x+i,h+1,0,BRASS);
                if(abs(i)<=1)p.post(x+i,13,-1,h-1,i==0?LIT:AZURE);
            }
            p.put(x,18,-1,GOLD);
            p.put(x,19,-1,LANTERN);
        }
        if(wash){
            for(int x:new int[]{-10,-8}){
                p.post(x,2,-8,17,BRICKS);
                p.put(x,15,-8,WHITE);
                p.put(x,18,-8,BRASS);
                p.put(x,19,-8,FLOWER_POT);
            }
        }else{
            // Wind head and high vents above the paper gallery.
            for(int x:new int[]{-18,18}){
                p.post(x,17,-5,21,QUARTZ_PILLAR);
                p.put(x,22,-5,GOLD);
                p.put(x,23,-5,END_ROD);
                p.across(x-1,21,-5,x+1,TEAL);
                p.put(x,21,-4,LIT);
            }
        }
    }

    private static void counter(Stonework p,boolean wash){
        // Through aisles behind the counters. The west stamps and
        // the spare fleece all sit on a gold plinth at waist height.
        for(int u=2;u<=5;u++){
            p.put(u,1,-2,FIR);
            p.put(u,0,-2,BRASS);
            if(!wash && u>=3 || u==4)p.put(u,1,-2,GILDED_BLACKSTONE);
        }
        p.put(2,2,-2,LANTERN);
        p.put(9,0,-2,WHITE);
        for(int i:new int[]{-3,9}){
            p.put(i-1,1,-3,BARREL);
            p.put(i-1,2,-3,FLOWER_POT);
            p.put(i+1,1,-3,wash?LOOM:BOOKSHELF);
            p.put(i+1,2,-3,LANTERN);
        }
        for(int i:new int[]{-5,-1,2,4,6}){
            p.put(i,1,-8,wash?LOOM:BOOKSHELF);
            p.put(i,2,-8,wash?WOOL.white():BOOKSHELF);
            if(i%2==0)p.put(i,3,-8,i==2?POTTED_BLUE_ORCHID:LANTERN);
        }
        for(int s:SIDES){
            for(int i:new int[]{14,16}){
                int x=i*s;
                if(wash){
                    p.post(x,2,-8,4,WHITE);
                    p.put(x,3,-8,WOOL.red());
                    p.put(x,2,-8,LIT);
                    p.post(x,1,-6,2,AIR);
                    p.post(x,1,-7,2,AIR);
                }else{
                    p.post(x,1,-8,4,BOOKSHELF);
                    p.put(x,1,-7,CARTOGRAPHY_TABLE);
                    p.put(x,2,-7,LANTERN);
                    p.stair(x,1,-6,SPRUCE_STAIRS,NORTH);
                }
            }
        }
        // Warming hearth or glue pot by the serving hatch.
        for(int i=-11;i<=-7;i++){
            p.put(i,1,-3,i==-9?SMOKER:STRIPPED_SPRUCE_LOG);
            p.put(i,1,-8,BRICKS);
            p.put(i,4,-8,BRICKS);
            if(i==-11 || i==-7)p.post(i,1,-8,4,BRICKS);
            p.put(i,5,-7,COPPER_ROSE);
        }
        p.put(-9,2,-8,SHROOMLIGHT);
        p.put(-9,3,-8,BRICKS);
        p.put(-11,2,-3,LANTERN);
        p.put(-7,2,-3,POTTED_FERN);
    }
}
