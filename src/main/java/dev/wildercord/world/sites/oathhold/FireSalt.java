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

/** Fire Salt has an open waist with shield rails, paired sweeps and
 * fire baskets. The prow and tail curl over the two landing places. */
final class FireSalt {
    private static final Block OCHRE=WOOL.orange(), FLAME=CONCRETE.red();
    private FireSalt(){}

    static void longship(Stonework p,ShipRegister f){
        staff(p,-2,6,54,true);
        nest(p,-2,45,2);
        stay(p,-34,13,-2,51);
        stay(p,-2,51,34,14);
        square(p,-2,13,44,23,.52,FireSalt::stripe);
        shrouds(p,-2,6,9,43,3);
        flag(p,-2,54,23,4,OCHRE,FLAME);
        tail(p.facade(-34,6,0,NORTH));
        head(p.facade(33,6,0,SOUTH));
        for(int s:SIDES){
            for(int x=-29;x<=30;x++){
                int u=width(f,x),z=u*s;
                p.put(x,2,z+s,RED);
                if(Math.floorMod(x,4)==0){
                    p.put(x,3,z+s,GOLD);
                    p.put(x,4,z+s,FLAME);
                }else p.put(x,3,z+s,BRASS);
                if(Math.floorMod(x,5)!=0)continue;
                if(s==f.berth() && x>=0 && x<=10)continue;
                int y=x>=19 || x<=-18?8:5;
                p.rib(x,y,z,x-5,0,z+s*13,STRIPPED_OAK_LOG);
                p.rib(x-5,0,z+s*13,x-6,-1,z+s*16,BRASS);
                p.rib(x-6,0,z+s*13,x-7,-1,z+s*16,GOLD);
                var a=p.facade(x,y+1,z+3*s,s<0?NORTH:SOUTH);
                for(int v=-2;v<=2;v++)for(int k=-2;k<=2;k++){
                    int r=v*v+k*k;
                    if(r>5)continue;
                    Block b=r>=4 && v!=0 && k!=0?BOARD:(k==0 || v==0)?FLAME:WHITE;
                    a.put(v,k,0,b);
                }
                a.put(0,0,1,GOLD);
                a.along(0,0,-3,-1,OAK);
            }
            p.across(-13,6,4*s,-8,BOARD);
            p.put(-10,7,4*s,SMOKER);
            p.put(-8,7,4*s,LANTERN);
            p.put(-13,7,4*s,HEAVY_WEIGHTED_PRESSURE_PLATE);
            p.post(27,9,3*s,13,MAST);
            p.lamp(27,12,3*s,2,false);
        }
        for(int x:new int[]{-27,28}){
            p.box(x-2,9,-2,x+2,9,2,NIGHT);
            for(int s:SIDES)for(int t:SIDES)p.post(x+2*s,10,t*2,11,IRON_BARS);
            for(int i=-1;i<=1;i++)for(int k=-1;k<=1;k++){
                p.put(x+i,9,k,BRASS);
                p.put(x+i,10,k,i==k?CAMPFIRE:SHROOMLIGHT);
            }
        }
    }

    private static Block stripe(int x,int y,int w,int h){
        int u=Math.floorMod(x+3,10);
        return u==0?BRASS:u<=4?OCHRE:u==5?TERRACOTTA:WOOL.white();
    }

    private static void scroll(Stonework p,int z,Block b,int... a){
        for(int i=2;i<a.length;i+=2)p.rib(a[i-2],a[i-1],z,a[i],a[i+1],z,b);
    }

    private static void tail(Stonework p){
        for(int j=-1;j<=1;j++){
            scroll(p,j,BRASS,-2,-5,6,0,8,8,4,16,6,23,10,25,15,24,18,19,16,15,12,15,10,18,12,20);
            scroll(p,j,GOLD,0,-6,8,1,10,7,6,17,7,22,11,24,15,22,16,19);
            scroll(p,j,RED,-2,-3,4,1,6,6,3,15,4,21,6,24);
        }
    }

    private static void head(Stonework p){
        for(int j=-2;j<=2;j++){
            scroll(p,j,GOLD,-4,3,2,10,0,16,4,22,10,23);
            scroll(p,j,BRASS,1,-5,8,3,11,11,9,18,12,20);
            scroll(p,j,RED,1,0,6,6,6,14,8,19);
            p.post(6,4,j,20,BRASS);
            for(int i=2;i<=8;i++)p.post(i,7,j,18,i%2==0?GOLD:BRASS);
        }
        for(int s:SIDES){
            scroll(p,3*s,GOLD,0,0,6,3,9,7,7,11,3,11,3,8,6,8);
            scroll(p,3*s,GOLD,1,19,6,15,11,18);
            p.rib(3,17,s*3,-3,14,s*4,FLAME);
            p.rib(2,14,s*3,-3,10,s*4,FLAME);
            p.rib(4,20,s*3,-5,18,s*4,RED);
            p.rib(5,23,s*2,-1,28,s*4,GOLD);
            p.rib(-1,28,s*4,-6,29,s*5,BRASS);
            p.post(5,23,s*2,26,GOLD);
            p.rib(12,16,s*2,17,14,s*2,BRASS);
            p.rib(8,17,s*2,12,16,s*2,GOLD);
            p.rib(12,19,s*2,16,18,s*2,GOLD);
        }
        p.box(4,19,-3,11,23,3,GOLD);
        p.box(8,19,-3,11,21,3,BRASS);
        p.box(11,19,-2,18,21,2,GOLD);
        p.box(10,18,-1,15,18,1,NIGHT);
        p.box(10,15,-1,17,16,1,GOLD);
        p.box(12,16,-1,16,16,1,RED);
        for(int s:SIDES){
            p.put(10,21,3*s,BLACKSTONE);
            p.put(11,21,3*s,LIT);
            p.rib(12,22,3*s,6,24,3*s,BRASS);
            p.put(17,22,2*s,NIGHT);
            p.put(16,22,2*s,GOLD);
            p.post(16,17,s*2,18,BONE_BLOCK);
            p.put(13,18,s*2,BONE_BLOCK);
            p.put(14,17,s,BONE_BLOCK);
        }
    }
}
