package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import static dev.wildercord.world.sites.oathhold.ClockworkHouse.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;

/** Three entrances, two open sides to every pair of theatres. The gold
 * in the apron winds the model. The lamp above it lights the proscenium. */
final class LanternStages {
    private LanternStages(){}
    private static final CivicPlan[] PLANS=new CivicPlan[6];
    static {
        for(int i=0;i<6;i++){
            int j=i;
            PLANS[i]=new CivicPlan(p->draw(p,j),true);
        }
    }
    static CivicPlan plan(int i){return PLANS[i];}
    static void place(OathholdCanvas c,boolean high){
        int start=high?1:0;
        for(int i=start;i<6;i++){
            if((y(i)==0)==high || !c.intersects(x(i)-3,z(i)-3,x(i)+3,z(i)+3))continue;
            plan(i).place(c,x(i),y(i),z(i));
        }
    }
    static void draw(Stonework p,int i){
        int s=side(i);
        var shade=switch(i){
            case 0->BLUE;
            case 1->DYED_TERRACOTTA.red();
            case 2->PURPUR_BLOCK;
            case 3->TEAL;
            case 4->DYED_TERRACOTTA.blue();
            default->RED_NETHER_BRICKS;
        };
        // Keep the middle nine tiles and the way behind the showman.
        for(int x=-1;x<=1;x++)for(int z=-2;z<=2;z++){
            p.put(x,0,z,LOW);
            p.put(x,1,z,z==0 && x==-s?GOLD:Math.abs(z)==2?BRASS:shade);
            p.put(x,5,z,STRIPPED_DARK_OAK_LOG);
        }
        for(int z=-1;z<=1;z++){
            p.post(s,2,z,4,z==0?DARK:shade);
            p.put(s,4,z,GOLD);
            p.put(0,5,z,z==0?SEA_LANTERN:GOLD);
        }
        for(int k:SIDES){
            p.post(s,2,2*k,5,STRIPPED_DARK_OAK_LOG);
            p.post(-s,2,2*k,5,CHERRY_LOG);
            p.put(-s,4,2*k,shade);
            p.put(-s,5,2*k,GOLD);
            p.put(0,3,2*k,LIT);
            p.put(0,4,2*k,BRASS);
            p.put(0,2,2*k,shade);
        }
        for(int z=-3;z<=3;z++){
            int edge=Math.abs(z);
            for(int x=-2;x<=2;x++){
                p.put(x,6,z,edge==3 || Math.abs(x)==2?BRASS:shade);
                if(Math.abs(x)<2 && edge<=2)p.put(x,7,z,edge==2?GOLD:shade);
            }
            if(edge<=2)p.put(0,8,z,edge==2?BRASS:shade);
            for(int a:SIDES){
                if(edge==3)p.put(a*2,7,z,GOLD);
                if(edge<=2)p.stair(a*2,7,z,i%2==0?DARK_PRISMARINE_STAIRS:RED_NETHER_BRICK_STAIRS,a>0?WEST:EAST);
            }
        }
        p.put(0,9,0,SEA_LANTERN);
        p.put(0,10,0,GOLD);
        p.put(0,11,0,END_ROD);
    }
}
