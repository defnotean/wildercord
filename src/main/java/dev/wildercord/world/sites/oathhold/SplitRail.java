package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The six sails repeat on the other floor. Leave two clear alleys,
 * the landing and the front and both sides of every bed free. */
final class SplitRail {
    private SplitRail(){}
    static void furnish(Stonework p){
        Block[] silks={WOOL.yellow(),WOOL.blue(),WOOL.green(),WOOL.orange(),WOOL.magenta(),WOOL.red()};
        for(int i=0;i<6;i++){
            int x=-28+8*i;
            Block colour=silks[i];
            for(int h:new int[]{0,9}){
                for(int s:SIDES){
                    int q=x+s*2;
                    p.post(q,h+1,-28,h+5,STRIPPED_DARK_OAK_LOG);
                    p.put(q,h+2,-28,COPPER);
                    p.put(q,h+5,-28,GOLD);
                    p.along(q,h+5,-34,-29,DARK_OAK_LOG);
                    p.along(q,h+4,-33,-29,colour);
                    p.put(q,h+3,-29,colour);
                    p.put(q,h+3,-33,colour);
                    p.put(q,h+1,-29,SPRUCE_PLANKS);
                    p.put(q,h+2,-29,s<0?BOOKSHELF:COPPER_ROSE);
                    p.put(q,h+1,-27,SPRUCE_PLANKS);
                    p.put(q,h+2,-27,s<0?LANTERN:FLOWER_POT);
                }
                for(int j=-1;j<=1;j++)p.along(x+j,h+5,-33,-29,j==0?colour:WOOL.white());
                p.across(x-1,h+5,-28,x+1,DARK_OAK_LOG);
                p.across(x-2,h+6,-28,x+2,colour);
                p.across(x-1,h+7,-28,x+1,colour);
                p.put(x,h+6,-28,LIT);
                p.put(x,h+7,-28,BRASS);
                for(int j=-28;j<=-22;j++){
                    p.put(x,h,j,j%2==0?colour:SPRUCE_PLANKS);
                    p.put(x-1,h,j,j==-22 || j==-28?BRASS:DARK_OAK_PLANKS);
                    p.put(x+1,h,j,j==-22 || j==-28?BRASS:DARK_OAK_PLANKS);
                }
                // One workbench beside the old anvil. Keep the line
                // at -21 clear when the watches pass each other.
                p.put(x,h+1,-20,i%2==0?SMITHING_TABLE:CARTOGRAPHY_TABLE);
                p.put(x+1,h+1,-20,SPRUCE_PLANKS);
                p.put(x+1,h+2,-20,i%2==1?LANTERN:FLOWER_POT);
            }
        }
        // A cradle for the broken half of the rail. A short child
        // can stand against the western end to take their measure.
        for(int k=0;k<=10;k++){
            int x=19+k;
            p.post(x,1,-29,6,k==0 || k==10?DARK_OAK_LOG:WARPED_PLANKS);
            p.put(x,7,-29,k%5==0?LIT:GOLD);
            p.put(x,6,-28,WOOL.orange());
            if(k%2==0)p.put(x,5,-28,WOOL.red());
            p.put(x,1,-28,k%3==0?COPPER:STRIPPED_SPRUCE_LOG);
            if(k%4==1)p.post(x,2,-28,3,SPRUCE_FENCE);
        }
        p.post(19,1,-28,5,STRIPPED_OAK_LOG);
        p.put(19,6,-28,GOLD);
        p.put(24,6,-28,LIT);
        p.put(28,2,-28,LANTERN);
    }
}
