package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Between the retaining wall and the bakers' houses the sun reaches
 * the road for minutes at a time. The lamps stay lit all day. */
public final class SilkRiver {
    private SilkRiver(){}
    public static final int WEST=-66, PITCH=12, COUNT=4, Z=-37;
    static final Block OAK=STRIPPED_DARK_OAK_LOG, RED=STRIPPED_MANGROVE_LOG;
    static final Block LOCK=CHISELED_COPPER.waxed().weathered();
    static final CivicPlan STREET=new CivicPlan(SilkRiver::street,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(-71,-39,-27,-34))return;
        STREET.place(c);
        c.lecternBook(-70,1,-38,SOUTH,"The Fish That Took the Ferry","Ida Bell",List.of(
            "The ferryman cut a window in his roof so he could see the moon. One night he looked up and saw a carp.",
            "The whole river was over his head. Under the boat, nothing but sky. How do I get home now, he said.",
            "He held up his pole. The fish took hold. They steered each other home, one by the moon above and the other by the moon below.",
            "My father insists it happened. He has the hole in the roof to prove it. Every time I ask, he hands me a bucket."));
    }

    public static int shop(int i){return -64+(i/2)*20+i%2*8;}

    private static void street(Stonework p){
        for(int x=-71;x<=-27;x++){
            int a=floorMod(x-WEST,PITCH);
            for(int z=-38;z<=-35;z++){
                boolean border=z==-38 || z==-35;
                p.put(x,0,z,border?(a%3==0?BRASS:INDIGO):
                    a==0 || a==6?POLISHED_BLACKSTONE:DARK);
            }
        }
        // The last screen is recessed through the two projecting stones
        // on the western side of the portal. Carry the column at its head.
        p.post(-28,4,-38,6,AIR);
        p.post(-27,1,-38,6,AIR);
        p.put(-27,4,-37,AIR);
        p.across(-29,7,-38,-27,OAK);
        p.put(-27,7,-38,BRASS);
        for(int i=0;i<COUNT;i++){
            int stall=shop(i);
            for(int j=-1;j<=1;j++){
                p.put(stall+j,1,-34,j==0?LOCK:RED);
                p.put(stall+j,4,-34,j==0?LIT:OAK);
            }
            int x=WEST+i*PITCH;
            // Deep red casework and a backlit parchment. The fine
            // moving cutouts stand on the front of each arch.
            for(int u=-3;u<=3;u++){
                int a=abs(u);
                p.put(x+u,1,-39,a==3?LOCK:OAK);
                p.post(x+u,2,-39,4,a==3?RED:LIT);
                p.put(x+u,5,-39,a==3?BRASS:a<2?LIT:RED);
                if(a<=2)p.put(x+u,6,-39,a<2?RED:OAK);
            }
            // At the eastern end the final gantry turns the corner
            // to meet the end of the timbered house.
            p.along(x,8,-39,-34,OAK);
            p.put(x,8,-39,COPPER);
            p.put(x,8,-35,BRASS);
            p.put(x,7,-39,LIT);
            p.put(x,7,-35,LIT);
            p.corbel(x,7,-38,DARK_OAK_STAIRS,NORTH);
            p.corbel(x,7,-36,DARK_OAK_STAIRS,SOUTH);
            p.across(x-1,8,Z,x+1,OAK);
            p.put(x,8,Z,LOCK);
            if(i==COUNT-1)p.across(x-3,8,-34,x,OAK);
            // Brass hand wheel, with a pool of light round its base.
            int end=x+4;
            if(i<COUNT-1){
                p.put(end,1,-39,RED);
                p.put(end,2,-39,LIT);
                p.put(end,3,-39,COPPER);
                p.put(end,1,-38,BARREL);
                p.put(end,2,-38,LANTERN);
            }
        }
    }
}
