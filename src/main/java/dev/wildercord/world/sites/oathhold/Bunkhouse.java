package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.TideLanding.*;

/** The bell crew sleep above the smoking sheds. A wide stair at
 * the back leaves both routes through the kitchens open at night. */
final class Bunkhouse {
    private Bunkhouse(){}
    static void inside(Stonework p,int s){
        Block tile=s<0?DARK_PRISMARINE:RED_NETHER_BRICKS;
        Block edge=s<0?MINT:COPPER;
        for(int i:SIDES){
            int u=i*8;
            p.along(u,1,-7,4,WOOD);
            for(int v:new int[]{-7,-2,4}){
                p.post(u,2,v,15,WOOD);
                p.put(u,2,v,PALE);
                p.put(u,8,v,BRASS);
                p.rib(u,5,v,i*5,8,v,STRUT);
                p.rib(u,12,v,i*5,15,v,STRUT);
            }
            p.along(u,7,-7,4,WOOD);
            p.box(u,9,-7,u,14,4,PALE);
            p.along(u,9,-7,4,WOOD);
            p.along(u,14,-7,4,WOOD);
            for(int v:new int[]{-4,1})
                p.box(u,10,v-1,u,12,v+1,s<0?WATERGLASS:HONEY);
            p.post(u,2,5,8,WOOD);
            p.put(u,4,5,BRASS);
            p.rib(u,6,5,u,8,7,STRUT);
            p.lamp(u,7,7,2,false);
            p.post(u,2,-7,7,WOOD);
        }
        p.box(-8,8,-7,8,8,4,DECK);
        p.box(-8,8,5,8,8,6,STRUT);
        p.across(-8,9,6,8,BALUSTER);
        p.box(-7,9,-7,7,14,-7,PALE);
        p.across(-8,14,4,8,WOOD);
        for(int u=-8;u<=8;u+=4){
            p.post(u,9,-7,14,WOOD);
            if(u!=0)p.post(u,9,4,14,WOOD);
            if(u==8)continue;
            p.box(u+1,10,-7,u+3,12,-7,WATERGLASS);
            if(abs(2+u)>2){
                p.box(u+1,9,4,u+3,9,4,WHITE);
                p.box(u+1,10,4,u+3,12,4,s>0?FIREGLASS:WATERGLASS);
                p.across(u+1,13,4,u+3,edge);
                p.across(u+1,9,5,u+3,SPRUCE_PLANKS);
                p.leaf(u+1,10,5,FLOWERING_AZALEA_LEAVES);
                p.leaf(u+3,10,5,AZALEA_LEAVES);
                p.put(u+2,10,5,LANTERN);
            }
        }
        p.across(-8,15,5,8,edge);
        p.box(-8,15,-7,8,15,4,WOOD);
        for(int u:new int[]{-5,0,5}){
            p.along(u,7,-7,4,STRUT);
            p.lamp(u,6,-1,2,false);
            p.lamp(u,14,-1,2,false);
            p.put(u,8,3,LIT);
        }
        p.box(-7,2,-7,7,6,-7,STRUT);
        for(int k=0;k<7;k++)for(int v=-6;v<=-5;v++){
            int u=k-6;
            p.box(u,k+2,v,u,13,v,AIR);
            p.post(u,2,v,k+1,WOOD);
            p.stair(u,k+2,v,SPRUCE_STAIRS,EAST);
            if(v==-5){
                p.post(u,2,-4,k+2,STRUT);
                p.put(u,k+3,-4,BALUSTER);
            }
        }
        p.across(-6,9,-4,0,BALUSTER);
        p.along(-7,9,-6,-4,BALUSTER);
        p.across(-7,2,4,-3,STRUT);
        p.put(-5,2,4,AIR);
        p.put(-7,3,4,LANTERN);
        p.put(-3,3,4,POTTED_AZURE_BLUET);
        p.box(4,2,3,7,2,4,STRUT);
        p.put(4,3,4,LANTERN);
        p.put(6,3,4,CAKE);
        p.put(7,2,3,SMOKER);
        p.put(7,2,-3,CAULDRON);
        p.box(3,2,-6,7,2,-5,BARREL);
        p.put(6,3,-5,CRAFTING_TABLE);
        p.put(4,3,-5,LANTERN);
        for(int u:new int[]{-5,-2,1,4}){
            p.put(u,8,0,edge);
            p.put(u-1,9,2,STRIPPED_BIRCH_LOG);
            p.put(u-1,10,2,u<0?POTTED_POPPY:LANTERN);
        }
        p.box(3,9,-6,7,11,-6,BOOKSHELF);
        p.put(3,9,-5,BARREL);
        p.put(7,9,-4,CRAFTING_TABLE);
        p.put(7,10,-4,LANTERN);
        pitch(p,0,16,6,-8,10,s<0?8:6,tile,edge);
        for(int i:SIDES){
            int v=i<0?-7:5;
            for(int u=-7;u<=7;u++){
                int y=16+(int)round((s<0?7:5)*(8-abs(u))/8.);
                p.post(u,16,v,y,abs(u)%4==0?WOOD:PALE);
            }
            if(i>0){
                ring(p,0,17,6,3,GOLD);
                p.box(-1,16,6,1,18,6,edge);
                p.put(0,17,6,SEA_LANTERN);
                p.across(-7,15,6,7,BRASS);
            }
        }
        if(s>0){
            for(int u:new int[]{-6,-5}){
                p.post(u,13,-5,22,BRICKS);
                p.put(u,21,-5,BRASS);
                p.put(u,23,-5,STONE_BRICK_WALL);
            }
        }
    }
}
