package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Clock tower above the two gates, with a winding chamber at 40
 * and an open bell gallery at 69. The faces share a brass axle. */
final class ExchangeSteeple {
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private ExchangeSteeple(){}

    static void build(Stonework p){
        // The crossing breaks the line of the original pitched roof.
        p.box(-16,38,-22,16,68,22,AIR);
        for(int s:SIDES){
            var a=p.facade(0,0,0,s<0?NORTH:SOUTH);
            door(a);
            dial(a);
            side(p.facade(0,0,0,s<0?WEST:EAST));
        }
        for(int y:new int[]{40,69}){
            p.box(-16,y-1,-22,16,y-1,22,LOW);
            p.box(-15,y,-22,15,y,22,STRIPPED_SPRUCE_LOG);
            p.frame(-14,y,-21,14,21,GOLD);
            p.box(-7,y,-21,7,y,21,BIRCH_PLANKS);
            p.along(0,y,-21,21,SKY);
        }
        movement(p);
        spire(p);
        for(int s:SIDES)flight(p,s);
        ClockRooms.fit(p);
    }

    private static void door(Stonework p){
        p.box(-17,1,20,17,40,24,BOND);
        p.box(-14,1,21,14,39,23,AIR);
        arch(p,0,1,24,7,11,11,5,LOW,WHITE);
        mould(p,0,1,26,10,11,15,PALE);
        mould(p,0,1,27,11,11,16,MID);
        p.across(-17,39,25,17,TEAL);
        p.across(-18,40,25,18,GOLD);
        for(int s:SIDES){
            int x=s*14;
            p.box(x-2,1,23,x+2,40,26,PALE);
            shaft(p,x,1,27,19,true);
            p.post(x,20,27,39,QUARTZ_PILLAR);
            p.post(s*11,17,26,39,TEAL);
            p.along(x,35,26,30,OAK);
            banner(p,x,34,30,3,18,BLUE);
            p.post(9*s,26,27,38,PALE);
            p.put(9*s,36,28,BRASS);
            mast(p,9*s,37,27,7,false);
            lancet(p,s*13,2,20,2,9,5,HONEY,PEARL);
            p.post(17*s,20,25,40,BOND);
            p.lamp(6*s,10,23,5,false);
            for(int j=0;j<9;j++){
                int h=25-j;
                p.along(j*s,h,24,28,GOLD);
                p.along(j*s,h+1,25,28,BLUE);
            }
        }
        wheel(p,0,33,26,5,10,true);
        for(int x=-7;x<=7;x++){
            p.post(x,39,24,40,BOND);
            p.put(x,40,26,x%2==0?LIT:MID);
        }
        p.box(-3,26,24,3,26,26,BOND);
        p.lamp(0,21,21,6,false);
    }

    private static void dial(Stonework p){
        p.box(-17,41,22,17,69,24,BOND);
        p.post(-16,42,25,68,QUARTZ_PILLAR);
        p.post(16,42,25,68,QUARTZ_PILLAR);
        for(int y:new int[]{41,67,68,69}){
            p.box(-17,y,24,17,y,26,y==67?GOLD:y==68?MID:BOND);
        }
        for(int u=-12;u<=12;u++)for(int v=-12;v<=12;v++){
            double r=Math.hypot(u,v);
            if(r>=12.33)continue;
            p.put(u,54+v,24,r<4?INDIGO:r<8?BLUE:SKY);
        }
        ring(p,0,54,24,7,INDIGO);
        ring(p,0,54,25,12,LOW);
        ring(p,0,54,25,11,GOLD);
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;
            ray(p,0,54,25,a,i%3==0?8:9,10,i%3==0?LIT:BRASS);
            int x=(int)Math.round(Math.cos(a)*11),y=(int)Math.round(Math.sin(a)*11);
            p.put(x,54+y,26,i%3==0?WHITE:LIT);
        }
        ring(p,0,54,25,2,BRASS);
        p.along(0,54,23,27,GOLD);
        p.put(0,54,28,LIT);
        for(int s:SIDES){
            p.box(s*15-1,37,25,s*15+1,69,26,PALE);
            p.post(s*15,42,27,68,QUARTZ_PILLAR);
            for(int h:new int[]{42,54,66}){
                p.put(s*15,h,28,CHISELED_QUARTZ_BLOCK);
                p.put(s*15,h+1,28,GOLD);
                p.put(s*15,h+2,28,END_ROD);
            }
        }
    }

    private static void side(Stonework q){
        q.box(-22,41,15,22,68,16,BOND);
        q.across(-23,68,17,23,GOLD);
        for(int j:new int[]{-11,0,11}){
            // Cut the reveal through the inner course as well. Keep
            // the leadwork, exterior transom and the roof beyond it.
            for(int u=-4;u<=4;u++)q.post(j+u,50,15,59+profile(u,5,6),AIR);
            mould(q,j,50,15,5,10,6,PALE);
            q.across(j-4,49,15,j+4,TEAL);
            for(int u:new int[]{-4,4})q.put(j+u,49,15,LIT);
            lancet(q,j,50,16,5,10,6,HONEY,WATERGLASS);
            q.across(j-3,55,17,j+3,MID);
        }
        for(int s:SIDES){
            q.post(s*21,40,17,68,PALE);
            q.post(s*17,44,17,68,QUARTZ_PILLAR);
            q.put(s*21,53,18,LIT);
            q.put(s*17,65,18,BRASS);
        }
    }

    private static void cog(Stonework p,int x,int y,int z,int r,boolean old){
        Block b=old?TEAL:COPPER;
        ring(p,x,y,z,r,b);
        ring(p,x,y,z,r-1,old?MINT:BRASS);
        for(int i=0;i<12;i++){
            double a=(i+(old?.5:0))*Math.PI/6;
            ray(p,x,y,z,a,i%2==0?1:r,r+1,b);
        }
        p.along(x,y,z-2,z+2,OAK);
        p.put(x,y,z+3,GOLD);
    }

    private static void movement(Stonework p){
        p.along(0,54,-22,22,OAK);
        for(int z=-20;z<=20;z+=4)p.put(0,54,z,BRASS);
        cog(p,0,54,0,7,false);
        cog(p,-6,62,1,4,true);
        cog(p,6,46,1,4,true);
        for(int s:SIDES){
            cog(p,0,54,14*s,5,s>0);
            for(int b:SIDES){
                int x=6*s,z=10*b;
                p.post(x,41,z,68,OAK);
                p.post(x,43,z+b,64,IRON_CHAIN);
                p.box(x-1,43,z+b-1,x+1,46,z+b+1,MINT);
                p.put(x,43,z+2*b,GOLD);
                p.put(x,45,z+2*b,LIT);
                p.across(-6,65,z,6,OAK);
                p.rib(x,58,z,0,64,z,OAK);
            }
            for(int z:new int[]{-17,0,17}){
                p.lamp(5*s,67,z,8,false);
                p.lamp(8*s,38,z,12,false);
            }
        }
        // Hanging moon weight passes above the counting floor.
        p.post(0,15,-2,39,IRON_CHAIN);
        for(int i=0;i<4;i++)ring(p,0,18,-2,i,i==3?COPPER:GOLD);
        p.put(0,18,-2,LIT);
        ring(p,0,18,-1,2,TEAL);
        p.put(0,18,-1,GOLD);
        p.across(-6,38,-2,6,OAK);
    }

    private static void flight(Stonework p,int s){
        int u=s*11;
        for(int i=1;i<=29;i++){
            int z=i-14,y=40+i;
            p.box(u-1,y-2,z,u+1,y-1,z,OAK);
            for(int x=u-1;x<=u+1;x++){
                p.stair(x,y,z,SPRUCE_STAIRS,SOUTH);
                p.post(x,y+1,z,72,AIR);
            }
            for(int x:new int[]{u-2,u+2}){
                p.put(x,y,z,BRASS);
                p.post(x,y+1,z,69,AIR);
                p.put(x,y+1,z,DARK_OAK_FENCE);
                if(i%6==5)p.put(x,y+2,z,LANTERN);
            }
        }
        for(int k:new int[]{-2,2})p.along(u+k,70,-13,15,DARK_OAK_FENCE);
        p.across(u-2,70,-14,u+2,DARK_OAK_FENCE);
        p.box(u-1,69,16,u+1,69,18,BIRCH_PLANKS);
        p.box(u-1,70,16,u+1,73,18,AIR);
    }

    private static void spire(Stonework p){
        for(Direction d:FACES){
            var q=p.facade(0,0,0,d);
            boolean front=d==NORTH || d==SOUTH;
            int z=front?22:15,w=front?15:22;
            q.box(-w,85,z-1,w,89,z+1,BOND);
            q.across(-w,70,z,w,DARK_OAK_FENCE);
            q.across(-w,89,z+1,w,GOLD);
            int h=front?10:14;
            for(int x:new int[]{-h,0,h}){
                int r=h/2;
                mould(q,x,70,z,r,9,8,PALE);
                mould(q,x,70,z+1,r+1,9,9,MID);
                q.lamp(x,85,z,7,false);
                q.put(x,71,z,DIORITE_WALL);
                q.put(x,72,z,LANTERN);
                banner(q,x,84,z+2,1,6,WOOL.white());
            }
            for(int j:new int[]{-1,1})shaft(q,j*h/2,70,z,10,false);
        }
        for(int s:SIDES)for(int t:SIDES){
            int u=s*14,v=t*21;
            turret(p,u,66,v,4,24,18,true);
            mast(p,u,108,v,4,false);
            p.rib(u,88,v,8*s,90,10*t,ASHLAR);
        }
        p.box(-15,89,-22,15,90,22,LOW);
        p.box(-14,91,-21,14,91,21,TEAL);
        for(int s:SIDES){
            for(int i=0;i<7;i++){
                p.across(-14+i,92+i,(21-i)*s,14-i,TEAL);
                p.across(-14+i,92+i,(20-i)*s,14-i,MINT);
            }
            p.box(7*s-1,70,-1,7*s+1,88,1,OAK);
            p.rib(7*s,81,0,0,87,0,DARK_OAK_LOG);
            p.put(7*s,70,1,BOND);
            p.put(7*s,70,2,BOND);
            p.put(7*s,71,2,LANTERN);
            p.put(4*s,70,0,BELL);
        }
        needle(p,0,91,0,16,34,TEAL,MINT);
        mast(p,0,125,0,6,true);
        for(int h=76;h<=83;h++){
            int r=h==76?5:h<=80?4:h<=82?3:2;
            octagon(p,0,h,0,r,1,h==76 || h==81?GOLD:BRASS);
        }
        p.post(0,73,0,89,OAK);
        p.put(0,73,0,LIT);
    }
}
