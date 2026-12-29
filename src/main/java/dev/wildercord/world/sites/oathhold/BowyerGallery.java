package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The gallery stands on the existing fence ends. Nothing new
 * occupies a walkable floor tile. Keep the flight to the high marks
 * clear even from the back of the shelter and from the cart way. */
final class BowyerGallery {
    private BowyerGallery(){}

    static void fit(Stonework p,Block flag){
        boolean single=flag==WOOL.red();
        Block metal=single?COPPER:MINT;
        for(int x:new int[]{-8,-3,3,8}){
            // Retain both targets, their cloth and the unbroken red
            // line. The inlaid starting tile is one pace behind it.
            p.put(x,0,17,CHISELED_STONE_BRICKS);
            p.put(x,0,18,metal);
            p.put(x,0,19,SMOOTH_SANDSTONE);
            for(int s:SIDES){
                p.put(x+s,0,17,metal);
                p.put(x+s,0,15,SMOOTH_SANDSTONE);
                p.put(x+s,0,13,SMOOTH_SANDSTONE);
                p.put(x+s,3,11,REDSTONE_LAMP);
                p.put(x+s,6,9,REDSTONE_LAMP);
                p.stair(x+s,7,9,SPRUCE_STAIRS,s<0?EAST:WEST);
            }
        }
        for(int s:SIDES){
            p.put(10*s,2,18,GRINDSTONE);
            p.along(11*s,7,15,20,TIMBER);
            p.along(s*11,6,16,19,BEAM);
            for(int z:new int[]{16,19}){
                p.post(s*11,2,z,8,TIMBER);
                p.rib(s*11,4,z,s*8,7,z,BEAM);
                p.put(s*11,3,z,metal);
                p.put(s*11,6,z,GOLD);
            }
            p.put(s*11,5,17,flag);
            p.put(s*11,5,18,WOOL.white());
            p.across(s*5-1,7,20,s*5+1,BEAM);
            p.put(s*5,7,20,GOLD);
            p.lamp(s*5,6,20,1,false);
        }
        for(int z:new int[]{16,19}){
            p.across(-11,7,z,11,TIMBER);
            for(int x:new int[]{-5,0,5})p.post(x,8,z,10,BEAM);
        }
        roof(p,flag,metal,single);
    }

    /** One bent bow in red, two shorter spans in sea green.
     * The ridge and the road fascia follow the same curve. */
    private static void roof(Stonework p,Block flag,Block metal,boolean single){
        for(int x=-11;x<=11;x++){
            int r=Math.abs(x);
            int crown=single?12-(r+1)/3:12-(Math.abs(r-6)+1)/2;
            for(int z=15;z<=20;z++){
                int y=crown+(z==17 || z==18?1:0);
                boolean edge=z==15 || z==20;
                Block top=r==11 || r==5 || r==0?metal:edge?WOOL.white():flag;
                p.put(x,y-1,z,edge?TIMBER:BEAM);
                p.put(x,y,z,top);
            }
            if(r%5==0){
                p.post(x,8,20,crown-1,TIMBER);
                p.put(x,crown-1,20,GOLD);
                p.along(x,crown,15,20,metal);
            }
        }
        if(single){
            p.across(-1,13,17,1,metal);
            p.across(-1,13,18,1,metal);
            p.put(0,14,17,GOLD);
            p.put(0,15,17,LANTERN);
        }else for(int s:SIDES){
            p.put(s*6,13,17,metal);
            p.put(s*6,13,18,metal);
            p.put(s*6,14,17,GOLD);
            p.put(s*6,15,17,LANTERN);
        }
    }
}
