package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.FairLanterns.*;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;

/** A raised proscenium with a dark backdrop and real waiting seats.
 * The light under the sill is the reference point for the rigging. */
final class VelvetStage {
    private VelvetStage(){}
    static void build(Stonework p,FairPitch q){
        boolean boat=q.use()==BOAT;
        Block cloth=boat?RED:DYE,fold=boat?OrderKeep.MAROON:BLUE;
        Block trim=boat?TEAL:OrderKeep.MAROON;
        p.box(-11,1,1,11,2,7,EDGE);
        p.box(-9,2,2,9,2,6,CHERRY_PLANKS);
        p.box(-10,3,1,10,11,1,NIGHT);
        p.box(-9,3,1,9,10,1,INDIGO);
        p.box(-12,11,1,12,11,7,EDGE);
        for(int x=-11;x<=11;x++){
            int u=Math.abs(x);
            p.put(x,1,7,fold);
            p.put(x,2,7,u%4==0?GOLD:WOOD);
            p.put(x,11,7,BRASS);
            p.put(x,12,7,EDGE);
            int height=13+Math.max(0,4-u/2);
            p.post(x,12,6,height,trim);
            p.put(x,height,7,WOOD);
            p.put(x,height,6,BRASS);
            p.put(x,height+1,6,EDGE);
            if(u<=8){
                int fringe=10-Math.max(0,u-5);
                p.post(x,fringe,6,10,u%3==1?fold:cloth);
                p.put(x,fringe-1,6,BRASS);
                p.along(x,12,1,5,DARK);
            }
        }
        p.put(0,2,7,GILDED_BLACKSTONE);
        p.put(0,12,7,LIT);
        for(int s:SIDES){
            for(int i=9;i<=11;i++){
                int x=i*s;
                p.post(x,1,7,12,EDGE);
                p.post(x,3,6,10,i==9?cloth:fold);
                p.post(x,3,1,10,EDGE);
                p.along(x,12,1,6,EDGE);
                p.put(x,3,7,GOLD);
                p.put(x,10,7,GOLD);
                if(i==10){
                    p.post(x,4,7,9,trim);
                    p.put(x,6,7,BRASS);
                    p.put(x,8,7,BRASS);
                    p.post(x,13,7,14,WOOD);
                    p.put(x,15,7,GOLD);
                    p.put(x,16,7,LANTERN);
                }
            }
            for(int z=2;z<=6;z++)p.post(s*11,3,z,10,DARK_OAK_PLANKS);
            for(int z:new int[]{2,6}){
                p.post(s*12,1,z,11,WOOD);
                p.put(s*12,2,z,LOW);
                p.put(s*12,10,z,GOLD);
                p.put(s*13,10,z,WOOD);
                p.lamp(s*13,9,z,2,false);
            }
            p.put(s*8,3,7,LANTERN);
            p.put(s*6,3,7,LANTERN);
            p.put(s*9,2,8,CHISELED_POLISHED_BLACKSTONE);
            p.put(s*9,1,8,LOW);
            for(int j=4;j<=7;j++)p.stair(s*j,1,12,SPRUCE_STAIRS,SOUTH);
        }
        p.put(-10,1,9,CHISELED_TUFF_BRICKS);
        p.put(-10,2,9,net.minecraft.world.level.block.Blocks.BELL);
        p.put(10,0,9,TEAL);
        // Marquee. The moving curtains, strings and cut-paper figures
        // use the front edge of this shell for their shared scale.
        p.across(-9,11,8,9,WOOD);
        for(int x=-8;x<=8;x+=4)p.put(x,12,8,GOLD);
        p.post(0,18,6,19,GOLD);
        p.put(0,20,6,END_ROD);
        strand(p,14,12,!boat);
    }
}
