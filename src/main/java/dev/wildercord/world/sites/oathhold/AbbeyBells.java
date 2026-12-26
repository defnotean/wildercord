package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The high bells face one another across the sanctuary. The foundry
 * cast each in six rings and hung them in an open frame. A 36-step
 * stair starts at the back of each cloister and arrives on the bridge. */
final class AbbeyBells {
    private AbbeyBells(){}

    static void raise(Stonework p){
        for(int s:SIDES){
            int x=s*28;
            tower(p.facade(x,0,-21,SOUTH),s);
            stair(p,s);
        }
    }

    private static void tower(Stonework p,int hand){
        for(int y=1;y<=56;y++){
            int lip=switch(y){case 1,4,14,18,34,35,36,51,54,55 -> 1;default -> 0;};
            Block b=switch(y){
                case 2,16,33,37,53 -> TEAL;
                case 4,15,35,51,55 -> GOLD;
                case 1,3,14,34,54 -> MID;
                default -> BOND;
            };
            p.frame(-7-lip,y,-7-lip,7+lip,7+lip,b);
        }
        for(int h:new int[]{16,35,36,54})
            p.box(-7,h,-7,7,h,7,h==36?BIRCH_PLANKS:h==54?DARK_OAK_LOG:LOW);
        for(int i:SIDES)for(int j:SIDES){
            int x=i*6,z=j*6;
            shaft(p,x,1,z,15,true);
            shaft(p,x,16,z,18,false);
            shaft(p,x,36,z,18,true);
            p.post(x,14,z,37,QUARTZ_PILLAR);
            turret(p,x,50,z,2,6,13,true);
        }
        for(Direction d:FACES){
            var q=p.facade(0,0,0,d);
            q.box(-3,1,6,3,11,8,AIR);
            arch(q,0,1,8,3,6,5,3,MID,PALE);
            q.box(-4,19,6,4,32,8,AIR);
            lancet(q,0,19,7,4,8,5,HONEY,MINT);
            q.box(-4,37,6,4,50,8,AIR);
            arch(q,0,37,8,4,8,5,3,BOND,TEAL);
            if(d!=(hand==1?EAST:WEST))q.across(-3,37,7,3,SPRUCE_FENCE);
            q.across(-5,53,8,5,MID);
            q.across(-5,54,8,5,PALE);
            for(int i:SIDES){
                q.post(i*5,16,8,32,QUARTZ_PILLAR);
                q.put(i*5,27,9,GOLD);
                q.put(i*5,28,9,SEA_LANTERN);
                q.post(i*4,37,9,44,PALE);
                q.put(i*4,42,9,GOLD);
                mast(q,4*i,54,8,6,false);
            }
            q.put(0,52,9,LIT);
        }
        banner(p,0,32,10,3,14,hand>0?BLUE:TEAL);
        p.along(0,33,7,10,STRIPPED_DARK_OAK_LOG);
        p.box(-1,42,-1,1,53,1,STRIPPED_DARK_OAK_LOG);
        for(int t:SIDES){
            p.box(3*t,47,-2,3*t,53,2,STRIPPED_SPRUCE_LOG);
            p.rib(0,48,0,4*t,53,0,DARK_OAK_LOG);
            p.rib(0,48,0,0,53,4*t,DARK_OAK_LOG);
        }
        for(int i=0;i<8;i++){
            int r=switch(i){case 0,1->4;case 2,3,4->3;case 5,6->2;default->1;};
            Block bronze=switch(i){case 0,4,7->GOLD;case 1->BRASS;default->COPPER;};
            octagon(p,0,41+i,0,r,1,bronze);
        }
        p.post(0,39,0,47,BRASS);
        p.put(0,39,0,LIT);
        base(p,0,40,0,1,1,1,GOLD);
        p.put(0,37,-4,BELL);
        p.put(0,1,0,BELL);
        p.put(0,1,1,PALE);
        p.put(0,2,1,LANTERN);
        for(int s:SIDES){
            p.put(s*5,37,0,IRON_BARS);
            p.lamp(s*3,15,3,5,false);
            p.lamp(s*3,15,-3,5,false);
        }
        p.box(-2,37,3,2,37,3,DARK_OAK_FENCE);
        needle(p,0,56,0,9,37,TEAL,MINT);
        for(Direction d:FACES){
            var q=p.facade(0,56,0,d);
            q.rib(0,1,9,0,15,5,GOLD);
            q.rib(0,15,5,0,28,2,GOLD);
            q.rib(0,28,2,0,35,0,BRASS);
            q.put(0,7,7,LIT);
        }
        mast(p,0,95,0,7,false);
        p.across(-2,99,0,2,GOLD);
        p.along(0,99,-2,2,GOLD);
    }

    private static void stair(Stonework p,int s){
        int x=41*s;
        for(int i=0;i<36;i++){
            int z=i-58,k=i+1;
            if(i%6==4 && i>=10){
                shaft(p,x,1,z,k-1,false);
                for(int d:SIDES){
                    var a=p.facade(x,0,z,d>0?SOUTH:NORTH);
                    a.rib(0,k-6,0,0,k-2,3,BOND);
                }
            }
        }
        // The ribs reach under several earlier stairs. Seat all the
        // treads after raising the supports, including the northern end.
        for(int i=0;i<36;i++){
            int z=i-58,k=i+1;
            for(int j=-2;j<=2;j++){
                int u=x+j;
                p.post(u,Math.max(1,k-2),z,k-1,j==0?LOW:MID);
                p.stair(u,k,z,j==0?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS,SOUTH);
                p.post(u,k+1,z,k+4,AIR);
            }
            for(int d:SIDES){
                int u=x+3*d;
                p.post(u,Math.max(1,k-2),z,k,LOW);
                p.put(u,k,z,TEAL);
                p.put(u,k+1,z,BOND);
                if(i%6==4){
                    p.put(u,k+2,z,DIORITE_WALL);
                    p.put(u,k+3,z,LANTERN);
                }
            }
        }
        for(int i=34;i<=44;i++){
            int u=i*s;
            p.box(u,35,-22,u,36,-18,PALE);
            p.box(u,37,-22,u,40,-18,AIR);
            p.along(u,36,-22,-18,i==35?GOLD:BIRCH_PLANKS);
            if(i<=37)p.put(u,37,-22,SPRUCE_FENCE);
            p.put(u,37,-18,SPRUCE_FENCE);
            p.put(u,35,-18,TEAL);
        }
        p.box(x-3,36,-22,x+3,36,-18,PALE);
        p.along(s*44,37,-22,-18,SPRUCE_FENCE);
        p.box(s*33,37,-22,s*33,40,-20,AIR);
        p.put(33*s,36,-21,PALE);
        for(int z:new int[]{-22,-18}){
            p.rib(x,34,z,34*s,28,z,LOW);
            p.rib(x,35,z,34*s,29,z,PALE);
        }
        shaft(p,x,1,-20,35,true);
        for(int t:SIDES)p.put(x+t*3,38,-18,LANTERN);
    }
}
