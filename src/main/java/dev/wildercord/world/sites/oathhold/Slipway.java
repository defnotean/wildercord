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


/** Mooring fixtures in the pilots' colours. The gold marks on the
 * posts follow the height of the old wharves rather than sea level. */
final class Slipway {
    private Slipway(){}
    static final Block SHELLSTONE=SMOOTH_SANDSTONE, REEF_GLASS=STAINED_GLASS.cyan(),
        PINE=DARK_PRISMARINE, CORAL=STRIPPED_CRIMSON_STEM, VERMILION=DYED_TERRACOTTA.red(),
        ROPE=STRIPPED_OAK_LOG, COVE=WOOL.cyan();

    static void stanchion(Stonework p,int x,int y,int z,Block column){
        p.put(x,y,z,column);
        p.put(x,y+1,z,GOLD);
        p.put(x,y+2,z,LANTERN);
    }

    /** The backs of the desks are two blocks away from the posts.
     * Face the workers towards the nearest path, leave both sides of
     * their stall open, and hang the stock overhead, out of the way. */
    static void office(Stonework p,int s,int t,Block desk,Block goods,Block cloth){
        var a=p.facade(s*4,0,t*8,t>0?SOUTH:NORTH);
        a.across(-1,1,-4,1,desk);
        a.put(1,2,-4,LANTERN);
        a.put(0,1,-4,goods);
        a.put(-1,2,-4,FLOWER_POT);
        for(int j:SIDES){
            a.post(j*2,1,-4,4,ROPE);
            a.put(j*2,3,-4,BRASS);
            a.rib(j*2,4,-4,j*2,5,-3,POST);
            a.put(j*2,5,-1,cloth);
        }
        for(int k=-2;k<=2;k++){
            a.along(k,5,-4,-2,k%2==0?cloth:LINEN);
            a.put(k,4,-1,k%2==0?cloth:LINEN);
        }
    }

    /** A tide gauge doubled as a light for the pilots. */
    static void buoy(Stonework p,int x,int y,int z,int h,Block trim){
        for(int i=0;i<h;i++){
            var wall=i<=1?LOW:i==3 || i==h-1?BRASS:i==h-2 || i==4?trim:WHITE;
            octagon(p,x,y+i,z,i==0 || i==h-1?3:2,1,wall);
            if(i%5==1 && i>2 && i<h-2)for(int s:SIDES){
                p.put(x+2*s,y+i,z,WATERGLASS);
                p.put(x,y+i,z+2*s,LIT);
            }
        }
        int a=y+h;
        base(p,x,a,z,3,3,1,trim);
        for(int s:SIDES)for(int t:SIDES){
            p.post(x+s*2,a+1,z+t*2,a+4,POST);
            p.put(x+s*2,a+3,z+t*2,GOLD);
        }
        base(p,x,a+1,z,1,1,1,COPPER);
        base(p,x,a+2,z,1,1,1,SEA_LANTERN);
        base(p,x,a+3,z,1,1,1,LIT);
        for(int i=0;i<=5;i++){
            int r=max(1,4-i);
            base(p,x,a+5+i,z,r,r,r/2,i==1 || i==5?BRASS:trim);
        }
        p.post(x,a+11,z,a+13,DARK_OAK_FENCE);
        p.put(x,a+14,z,GOLD);
    }

    static void belay(Stonework p,int x,int y,int z){
        p.put(x,y,z,BARREL);
        p.put(x,y+1,z,IRON);
        p.put(x,y+2,z,COPPER);
        p.across(x-1,y+2,z,x+1,DARK_OAK_FENCE);
        p.along(x,y+2,z-1,z+1,DARK_OAK_FENCE);
        p.put(x,y+2,z,LODESTONE);
        p.put(x,y+3,z,GOLD);
    }
}
