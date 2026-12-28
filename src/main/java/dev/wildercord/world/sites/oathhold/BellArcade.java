package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Open the full depth of the stair foundation. The original public
 * stair and both balustrades keep their exact profile. All the weight
 * over the opening sits on the double ribs below the landing. */
final class BellArcade {
    private BellArcade(){}
    private static final int[] HEAD={6,5,4,3};
    static void under(Stonework stair,WaterStair way){
        for(var b:BellHouse.ALL)if(b.steps()==way){
            var p=stair.facade(b.mid(),0,13,WEST);
            Block trim=switch(b){
                case WREN -> RED_NETHER_BRICKS;
                case MOTH -> DYED_TERRACOTTA.purple();
                case HERON -> BLUE;
                case LILY -> TEAL;
            };
            Block cast=b.side<0?COPPER:MINT;
            tunnel(p,trim,cast);
            foundry(p,b,trim,cast);
            for(int s:SIDES){
                mouth(p,b,trim,cast,s);
                // Prune the stall canopies at head height over the
                // three outer steps exactly where they meet the rail.
                for(int v=16;v<=18;v++)p.post(v-13,25-v,5*s,26-v,AIR);
            }
        }
    }

    private static void tunnel(Stonework p,Block trim,Block cast){
        for(int z=-8;z<=8;z++){
            int k=abs(z);
            boolean rib=k==6 || k==3 || k==0;
            for(int x=-3;x<=3;x++){
                int u=abs(x),top=HEAD[u];
                p.put(x,0,z,u==3?NIGHT:u==2?(k%3==0?GOLD:trim):
                    u==0 && k%4==0?LIT:u==k%4?BRASS:BOND);
                if(k>6)continue;
                p.post(x,1,z,top,AIR);
                p.post(x,top+1,z,7,u<2?DARK:LOW);
                p.put(x,top+1,z,rib?u==0?GOLD:PALE:u==3?cast:trim);
                // Keep the corbel over the counter one course higher.
                // The pattern maker stands directly under this rib.
                if(rib && u>0)p.corbel(x,x==-3 && z==0?4:top,z,QUARTZ_STAIRS,x>0?EAST:WEST);
                if(!rib && u==1)p.put(x,top+1,z,k==4?LIT:WHITE);
            }
            if(k>6)continue;
            for(int d:SIDES){
                int x=4*d;
                p.post(x,1,z,4,LOW);
                p.put(x,1,z,NIGHT);
                if(rib){
                    p.post(x,2,z,4,QUARTZ_PILLAR);
                    p.put(x,4,z,GOLD);
                }else p.put(x,3,z,trim);
            }
        }
        for(int z:new int[]{-4,4})p.lamp(0,6,z,1,false);
    }

    private static void foundry(Stonework p,BellHouse b,Block trim,Block cast){
        // A working bay cut under the high end of the flight. Keep
        // both lanes through the arch clear beside the two workmen.
        p.box(-8,0,-5,-4,0,5,NIGHT);
        p.box(-8,1,-5,-4,5,5,AIR);
        p.box(-9,1,-5,-9,6,5,trim);
        p.box(-8,6,-5,-4,6,5,DARK_OAK_PLANKS);
        for(int i:SIDES){
            p.along(-8,0,i<0?-5:1,i<0?-1:5,LOW);
            p.across(-8,0,4*i,-4,MID);
            p.across(-8,5,5*i,-4,DARK_OAK_LOG);
            p.post(-4,1,5*i,4,STRIPPED_DARK_OAK_LOG);
            p.post(-8,1,4*i,4,STRIPPED_DARK_OAK_LOG);
            p.put(-8,3,4*i,GOLD);
            p.put(-7,1,5*i,BARREL);
            p.put(-6,1,5*i,i>0?GRINDSTONE:SMITHING_TABLE);
            p.put(-8,1,i*2,BLAST_FURNACE);
            p.put(-8,2,i*2,LIT);
            p.put(-8,3,i*2,IRON_BARS);
            p.post(-8,4,i*2,5,POLISHED_BLACKSTONE_BRICKS);
            p.across(-6,5,i*4,-4,DARK_OAK_LOG);
            p.lamp(-5,4,i*4,1,false);
            p.post(-4,1,i*3,4,QUARTZ_PILLAR);
            p.put(-4,4,i*3,GOLD);
            p.put(-3,1,i*4,STRIPPED_DARK_OAK_WOOD);
            p.put(-3,2,i*4,i<0?ANVIL:LANTERN);
        }
        p.along(-8,1,-1,1,cast);
        p.put(-8,1,0,STONECUTTER);
        p.put(-8,2,0,GOLD);
        p.post(-8,3,0,5,BOND);
        p.put(-8,4,0,LIT);
        p.across(-8,5,0,-4,STRIPPED_DARK_OAK_WOOD);
        p.put(-6,5,0,GOLD_BLOCK);
        // The casting block, visible from either approach.
        p.along(-4,1,-1,1,STRIPPED_SPRUCE_WOOD);
        p.put(-4,1,0,LODESTONE);
        p.along(4,1,-2,2,cast);
        p.put(4,2,0,LIT);
        p.put(4,1,0,CHISELED_QUARTZ_BLOCK);
        p.put(4,3,0,b.side<0?FIREGLASS:WATERGLASS);
    }

    private static void mouth(Stonework p,BellHouse house,Block trim,Block cast,int s){
        int edge=6*s,front=7*s;
        for(int x=-3;x<=3;x++){
            int u=abs(x),height=HEAD[u]+1;
            p.put(x,height,edge,u==0?LIT:u%2==0?cast:GOLD);
            p.post(x,height,front,height+1,u==0?GOLD:BOND);
            p.put(x,height+2,front,trim);
            if(u==0)p.put(x,height+1,front,CHISELED_QUARTZ_BLOCK);
            if(u==3)p.corbel(x,height-1,front,QUARTZ_STAIRS,x>0?EAST:WEST);
        }
        for(int i:SIDES){
            int x=4*i;
            p.post(x,1,front,5,QUARTZ_PILLAR);
            p.put(x,1,front,LOW);
            p.put(x,4,front,cast);
            p.put(x,5,front,GOLD);
            p.put(x,6,front,LANTERN);
            p.post(5*i,1,edge,5,trim);
            p.put(5*i,3,edge,LIT);
            p.put(5*i,1,edge,CHISELED_QUARTZ_BLOCK);
        }
        // A second, much taller window steps up with the stair. The
        // gilded line between the windows follows the actual tread.
        for(int x=-10;x<=-6;x++){
            int reach=abs(x+8),high=11-reach;
            p.post(x,1,edge,high+1,LOW);
            p.put(x,1,edge,NIGHT);
            p.put(x,2,edge,cast);
            p.post(x,3,edge,high,reach==2?PALE:trim);
            p.put(x,high+1,edge,GOLD);
            if(reach<2){
                p.post(x,4,edge,high-1,house.side<0?FIREGLASS:WATERGLASS);
                p.post(x,4,edge-s,high-1,LIT);
                p.put(x,7,edge,cast);
                p.put(x,5,edge,GOLD);
            }
            if(reach==2){
                p.post(x,3,front,high-1,QUARTZ_PILLAR);
                p.put(x,high,front,GOLD);
                p.put(x,high+1,front,LANTERN);
            }
        }
        for(int v=7;v<=21;v++){
            int h=v<=12?21-v:v<=15?8:24-v;
            if(v<9 || v>17)p.put(v-13,h-1,edge,cast);
            if(v>18)p.put(v-13,1,edge,trim);
        }
    }
}
