package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.ShipRegister.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;
import static dev.wildercord.world.sites.oathhold.Sailmaker.*;

/** Pearl Hart runs packets past the two sea gates. A white hart leaps
 * out over the bowsprit, under a jib and three long fore-and-aft sails. */
final class SwiftHart {
    private SwiftHart(){}

    static void hart(Stonework p,ShipRegister f){
        p.rib(26,13,0,54,19,0,WHITE);
        p.rib(25,12,0,54,18,0,TEAL);
        p.put(55,19,0,GOLD);
        p.lamp(54,17,0,3,true);
        for(int s:SIDES){
            for(int x=-35;x<=35;x++){
                int z=width(f,x);
                int curve=round(2.9*Math.pow(Math.sin((x+3)*Math.PI/16.0),2));
                int h=2+curve;
                p.put(x,h,(z+1)*s,x%4==0?SEA_LANTERN:MINT);
                if(x%4==0)p.put(x,h,(z+2)*s,WHITE);
                p.put(x,h+1,(z+1)*s,TEAL);
            }
            p.rib(35,14,3*s,43,18,3*s,TEAL);
            p.rib(42,16,3*s,29,13,6*s,WHITE);
            p.rib(54,18,0,36,6,0,ROPE);
            for(int i=-36;i<=-27;i+=3){
                p.post(i,15,s*7,22,BIRCH_LOG);
                p.put(i,15,s*8,TEAL);
                p.put(i,20,s*8,GOLD);
                p.lamp(i,19,s*8,3,true);
            }
        }
        for(int x=-39;x<=-27;x++){
            int r=Math.min(9,width(f,x)+2);
            p.along(x,14,-r,x==-27?5:r,BIRCH_PLANKS);
            p.along(x,22,-r,r,TEAL);
            p.along(x,23,-r+1,r-1,MINT);
            p.along(x,24,1-r,r-1,WHITE);
        }
        p.along(-39,15,-6,6,TEAL);
        for(int i=-6;i<=6;i++)
            p.post(-39,16,i,21,i%3==0?WHITE:WATERGLASS);
        p.post(-40,14,0,28,WHITE);
        flag(p,-40,28,13,3,TEAL,WHITE);
        p.along(-41,27,0,1,WHITE);
        p.box(-38,15,-4,-37,15,4,BIRCH_PLANKS);
        for(int s:SIDES){
            p.put(-37,16,4*s,SEA_LANTERN);
            p.put(-37,16,2*s,POTTED_BLUE_ORCHID);
        }
        for(int i=0;i<3;i++){
            int x=19-i*21;
            int y=65-i*9;
            staff(p,x,i==2?15:i==0?13:8,y,false);
            shrouds(p,x,i==2?15:i==0?13:8,i==1?9:7,y-16,2);
            flag(p,x,y-1,18-i*3,2,WOOL.white(),WOOL.white());
            lateen(p,x,y-4,20+i,19-i*2,i%2==0?1:-1);
            if(i<2)stay(p,x,y-3,x-21,y-11);
        }
        stay(p,54,19,19,63);
        for(int i=0;i<=24;i++){
            double u=i/24.0;
            int x=48-i;
            int y=22+round(u*30),bottom=20+round(u*5);
            int z=-round(6*u);
            for(int h=bottom;h<=y;h++){
                var b=h==bottom || h==y?WHITE:i%5==0?MINT:WOOL.cyan();
                p.put(x,h,z,b);
                if(i>0)p.put(x,h,-round(6*(i-1)/24.0),b);
            }
        }
        p.rib(48,22,0,24,52,-6,OAK);
        p.rib(24,52,-6,19,59,0,ROPE);
        head(p.facade(39,14,0,SOUTH));
    }

    private static void lateen(Stonework p,int x,int top,int y,int r,int hand){
        int h=top-y;
        for(int j=0;j<=r;j++){
            double u=j/(double)r;
            int a=top-round((h-3)*u),b=y+round(u*3)-round(Math.sin(u*Math.PI)*2);
            for(int v=b;v<=a;v++){
                int x0=x-j;
                int full=round(Math.sin((v-y)*Math.PI/h)*2);
                int z=(round(j*.65)+full)*hand;
                Block cloth=(v==b || v>=a-1)?WHITE:v==b+1?TEAL:j%5==0?MINT:WOOL.lightBlue();
                p.put(x0,v,z,cloth);
                p.put(x0,v,z-hand,cloth);
            }
        }
        int z=hand*round(.65*r);
        p.rib(x,top,0,x-r,y+3,z,MAST);
        p.rib(x-2,y-3,0,x-r,y+2,z,ROPE);
        p.rib(x,top+2,0,x-r,y+3,z,LINE);
        p.lamp(x-r,y+1,z,2,true);
    }

    private static void head(Stonework p){
        for(int i=0;i<11;i++){
            int x=i/2;
            p.box(x-1,i-3,-1,x+1,i,1,WHITE);
            if(i%3==0)p.put(x,i,0,PALE);
        }
        p.box(4,8,-2,9,11,2,WHITE);
        p.box(8,7,-1,13,9,1,WHITE);
        p.along(13,8,-1,1,TEAL);
        for(int s:SIDES){
            p.put(9,10,2*s,NIGHT);
            p.put(8,10,s*2,SEA_LANTERN);
            p.rib(4,11,2*s,0,13,5*s,WHITE);
            p.rib(6,11,s,2,19,5*s,BONE_BLOCK);
            p.rib(2,19,5*s,-4,22,7*s,BONE_BLOCK);
            for(int j=0;j<3;j++){
                int x=5-2*j,y=13+3*j;
                p.rib(x,y,(2+j*2)*s,x+2,y+5,(5+j*2)*s,BONE_BLOCK);
            }
            p.rib(0,0,s*3,6,5,2*s,TEAL);
            p.post(3,2,s*3,5,MINT);
            p.put(4,4,3*s,SEA_LANTERN);
            p.put(3,4,4*s,EMERALD_BLOCK);
            p.post(0,-6,3*s,-1,IRON_CHAIN);
            p.put(0,-7,3*s,PEARLESCENT_FROGLIGHT);
        }
    }
}
