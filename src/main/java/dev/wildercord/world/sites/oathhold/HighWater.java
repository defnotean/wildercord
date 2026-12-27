package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

import static dev.wildercord.world.sites.oathhold.Slipway.*;

/** Two tanks and a dry gallery between them. The lower tank is a
 * load-bearing arch. Its interior steps with the underside, so test
 * the lateral seals as well as the front and back panes. */
final class HighWater {
    private HighWater(){}
    private static int floor(int x){return 16-(int)round(8*pow(abs(x)/12.,2.48));}
    private static int dome(int z){return 35-(int)round(7*pow(abs(z)/6.,2.63));}

    static void build(Stonework p){
        for(int s:SIDES){
            for(int t:SIDES){
                office(p,s,t,WHITE,t==1?BARREL:CRAFTING_TABLE,s==t?COVE:WOOL.pink());
                buoy(p,17*s,1,t*11,t==1?27:32,PINE);
                int u=17*s,v=11*t;
                var facade=p.facade(u,0,v,t==1?SOUTH:NORTH);
                lancet(facade,0,6,2,2,6,3,WATERGLASS,MINT);
                lancet(facade,0,17,2,2,4,3,AZURE,TEAL);
                stanchion(facade,0,2,3,BRASS);
            }
            for(int x:new int[]{12,19}){
                p.post(x*s,1,0,21,QUARTZ_PILLAR);
                for(int j=0;j<=3;j++)base(p,x*s,3+5*j,0,1,1,1,j==1?SEA_LANTERN:BRASS);
            }
            for(int i=-5;i<=5;i++){
                int x=20*s,h=abs(i);
                p.post(x,1,i,16,abs(i)==5?TEAL:i==0?GOLD:WATERGLASS);
                p.put(x,3,i,abs(i)<5?SEA_LANTERN:GOLD);
                p.put(x,17-h/2,i,BRASS);
                if(h==5 || h==0)p.post(x,18,i,26,WHITE);
            }
            var a=p.facade(16*s,0,0,s>0?EAST:WEST);
            a.across(-11,18,3,11,BOND);
            a.across(-11,19,3,11,BRASS);
            a.across(-11,25,3,11,BRASS);
            a.across(-11,26,3,11,MINT);
            for(int j=-9;j<=9;j+=6)lancet(a,j,20,3,2,2,2,REEF_GLASS,TEAL);
            booth(p,s*13,-17,NORTH,COVE,PRISMARINE,SEA_LANTERN,MOSS_BLOCK);
            booth(p,s*18,17,SOUTH,WOOL.pink(),BARREL,PRISMARINE,CRAFTING_TABLE);
            basket(p,s*5,14,true);
            basket(p,s*4,-14,false);
        }
        tank(p);
        gallery(p);
        for(int s:SIDES)steps(p,s);
    }

    private static void tank(Stonework p){
        for(int x=-13;x<=13;x++){
            int a=abs(x),h=floor(min(a,12));
            int curb=max(h,floor(max(a-1,0))-1);
            for(int z=-6;z<=6;z++){
                int b=abs(z);
                p.post(x,h,z,22,a>=12?WATERGLASS:STAINED_GLASS.white());
                if(a<=12 && b<6){
                    int high=max(h,curb);
                    p.post(x,high+1,z,21,WATER);
                    if((a==11 && b%2==1) || (b==4 && a%3==0))p.put(x,high,z,SEA_LANTERN);
                }else{
                    p.put(x,h,z,GOLD);
                    if(a%4==1)p.put(x,h+1,z,SEA_LANTERN);
                    p.put(x,21,z,BRASS);
                    p.put(x,22,z,WHITE);
                }
                // Additional support where the load returns to earth.
                if(a==13){
                    p.post(x,1,z,7,b>=5?QUARTZ_PILLAR:MINT);
                    p.put(x,1,z,BRASS);
                    p.put(x,5,z,BRASS);
                }

                int cap=dome(b);
                p.post(x,28,z,cap,a>=12?WATERGLASS:STAINED_GLASS.white());
                if(a<13 && b<6){
                    int end=min(cap-1,dome(b+1));
                    if(end>=29)p.post(x,29,z,end,WATER);
                }
                if(a==13 || b==6 || a%6==0){
                    p.put(x,cap,z,a%6==0 && b==0?SEA_LANTERN:GOLD);
                    if(a==13 || b==6)p.put(x,28,z,BRASS);
                }
                if(a%6==0 && b<6){
                    p.post(x,dome(b+1)+1,z,cap,TEAL);
                    p.put(x,cap,z,b==0?SEA_LANTERN:BRASS);
                }
                if(a%3==0 && b==4)p.put(x,28,z,SEA_LANTERN);
            }
            for(int s:SIDES){
                p.put(x,h,7*s,BRASS);
                if(h>floor(min(12,a+1)))p.post(x,floor(min(12,a+1))+1,7*s,h,BRASS);
                p.put(x,h+1,7*s,GOLD);
                p.put(x,21,7*s,PINE);
                p.put(x,22,7*s,BRASS);
                p.put(x,27,7*s,TEAL);
                p.put(x,28,7*s,GOLD);
            }
        }
    }
    private static void gallery(Stonework p){
        for(int s:SIDES)for(int x=-12;x<=12;x++){
            p.put(x,23,6*s,DARK_OAK_FENCE);
            if(x%6==0){
                p.post(x,23,6*s,27,QUARTZ_PILLAR);
                p.put(x,26,6*s,SEA_LANTERN);
                p.put(x,23,6*s,GOLD);
                p.lamp(x,27,7*s,2,false);
            }
            if(abs(x)%6==1)p.corbel(x,27,6*s,QUARTZ_STAIRS,x%6==1?WEST:EAST);
        }
        for(int s:SIDES){
            p.post(13*s,23,4,27,BRASS);
            for(int j=0;j<3;j++){
                int z=2*j-2;
                p.put(12*s,23,z,PRISMARINE);
                p.put(12*s,24,z,j==1?SEA_LANTERN:PRISMARINE_BRICKS);
            }
        }
        for(int x=-6;x<=6;x+=3){
            p.put(x,22,0,SEA_LANTERN);
            if(x!=0)p.put(x,23,0,x<0?DARK_PRISMARINE:PRISMARINE_BRICKS);
            p.put(x,22,1,CUT_SANDSTONE);
            p.put(x,22,4,SEA_LANTERN);
            p.put(x,28,-4,SEA_LANTERN);
            p.put(x,22,-1,MINT);
        }
        p.put(0,23,0,LODESTONE);
    }
    private static void steps(Stonework p,int s){
        int a=10*s,b=16*s;
        for(int x=8;x<=18;x++){
            p.along(x*s,10,5,8,TEAL);
            p.along(x*s,11,5,8,WHITE);
        }
        for(int z=5;z<=8;z++)for(int i:new int[]{8,18})p.put(i*s,12,z,BIRCH_FENCE);
        for(int x=13;x<=18;x++)p.along(x*s,12,8,8,BIRCH_FENCE);
        for(int x=8;x<=14;x++)p.put(x*s,12,5,BIRCH_FENCE);
        p.box(b-2,21,-9,b+2,21,-6,PINE);
        p.box(min(10*s,18*s),22,-9,max(10*s,18*s),22,-6,WHITE);
        p.box(min(10*s,18*s),23,-8,max(10*s,18*s),26,-5,AIR);
        p.frame(min(10*s,18*s),23,-9,max(10*s,18*s),-6,BIRCH_FENCE);
        p.across(b-1,23,-6,b+1,AIR);
        p.across(11*s-1,23,-6,11*s+1,AIR);
        flight(p,a,1,19,11,QUARTZ_STAIRS,BOND,BIRCH_FENCE);
        flight(p,b,12,5,11,QUARTZ_STAIRS,TEAL,BIRCH_FENCE);
        p.across(b-1,22,-6,b+1,WHITE);
    }
}
