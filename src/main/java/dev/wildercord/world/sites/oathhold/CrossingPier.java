package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** A two-bell shuttle on the east reach of the inner basin. Opposite
 * moorings share the same channel under the last arch of the mole. */
final class CrossingPier {
    private CrossingPier(){}
    static final int X=893,END=183,BELL_AT=186;
    static final CivicPlan PLAN=new CivicPlan(CrossingPier::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(882,-209,899,209))return;
        PLAN.place(c);
        for(int s:SIDES){
            c.lecternBook(X-2,2,s*187,s>0?SOUTH:NORTH,"Two Bells, One Boat","Senn and Hol",List.of(
                "Ring the brass bell beside this book with an empty hand to board for the opposite shore. Stay seated under the low bridge. The crossing takes about half a minute.",
                s>0?"I'll set you down by the net tower. West from there, go under the gold fish for the Shell baths. No fare. Father settled that when we built the seventh boat."
                    :"Look for the great white sheet on the other side. Walk west for the yard and the two wheels. We cross even in the dark."));
        }
    }

    private static void build(Stonework p){
        for(int s:SIDES){
            var a=p.facade(X,0,0,SOUTH);
            for(int u=END;u<210;u++){
                int v=u*s;
                int r=u==END?3:4;
                a.across(-r,0,v,r,DARK_OAK_WOOD);
                a.across(-r,1,v,r,u%5==0?STRIPPED_DARK_OAK_LOG:OAK_PLANKS);
                for(int t:SIDES){
                    a.put(t*r,1,v,u%5==0?GOLD:TEAL);
                    a.put(t*r,2,v,DARK_OAK_FENCE);
                    if(u%5==0){
                        a.post(t*r,-7,v,3,STRIPPED_SPRUCE_LOG);
                        a.put(t*r,4,v,LANTERN);
                    }
                }
            }
            for(int j:new int[]{189,201}){
                int v=j*s;
                for(int t:SIDES){
                    a.post(4*t,-7,v,9,DARK_OAK_WOOD);
                    a.rib(4*t,6,v,t,9,v,STRIPPED_OAK_WOOD);
                    a.put(4*t,5,v,GOLD);
                }
                a.across(-4,9,v,4,DARK_OAK_WOOD);
                a.lamp(0,8,v,3,false);
            }
            for(int x=-4;x<=4;x++){
                int y=10+(4-Math.abs(x))/2;
                var tile=Math.floorMod(x,4)<2?WOOL.white():s>0?WOOL.red():WOOL.yellow();
                for(int u=188;u<=202;u++){
                    a.put(x,y,u*s,tile);
                    a.put(x,y-1,u*s,tile);
                }
                for(int u:new int[]{188,202})a.put(x,y-2,u*s,DARK_OAK_PLANKS);
            }
            for(int t:SIDES){
                for(int i=193;i<=197;i++)a.stair(3*t,2,i*s,SPRUCE_STAIRS,t>0?EAST:WEST);
                a.put(3*t,2,s*191,BARREL);
                a.put(3*t,3,s*191,LANTERN);
                a.put(3*t,2,s*199,BARREL);
                a.put(3*t,3,s*199,POTTED_BLUE_ORCHID);
                a.post(3*t,-7,END*s,6,DARK_OAK_WOOD);
                a.put(3*t,7,END*s,GOLD);
                a.put(3*t,8,END*s,LANTERN);
            }
            // Guide marks on the deck lead to a single ringing position.
            for(int u=END;u<210;u++)a.put(0,1,u*s,u%3==0?LIT:BRASS);
            a.put(0,1,s*BELL_AT,CHISELED_QUARTZ_BLOCK);
            a.put(0,2,s*BELL_AT,GOLD);
            a.put(0,3,s*BELL_AT,BELL);
            mast(a,-4,10,s*201,6,true);
        }
    }
}
