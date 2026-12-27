package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;


/** The silk merchants fit their shop fronts to the width of a caravan.
 * A single trestle and an awning can be taken down overnight. */
final class Drapers {
    private Drapers(){}
    static final Block ROSE=CHERRY_PLANKS,WINE=CRIMSON_PLANKS,SCARLET=RED_NETHER_BRICKS;
    static final Block JADE=WARPED_PLANKS,CINNAMON=STRIPPED_MANGROVE_LOG,PEACH=DYED_TERRACOTTA.orange();

    static void flight(Stonework p,int x,int y,int z,int count,Block stair,Block side,Block rail){
        for(int i=0;i<count;i++){
            int a=y+i,b=z-i;
            for(int j=-1;j<=1;j++){
                p.post(x+j,a-1,b,a+3,AIR);
                p.stair(x+j,a,b,stair,NORTH);
                p.put(x+j,a-1,b,side);
            }
            for(int s:SIDES){
                int u=x+s*2;
                p.post(u,a-1,b,a,side);
                p.put(u,a+1,b,rail);
                if(i==0 || i==count-1){
                    p.put(u,a+1,b,GOLD);
                    p.put(u,a+2,b,LANTERN);
                }
            }
        }
    }

    static void booth(Stonework p,int x,int z,Direction dir,Block stripe,Block... stock){
        var a=p.facade(x,0,z,dir);
        a.box(-2,1,0,2,1,0,BARREL);
        for(int j=-2;j<=2;j++){
            a.put(j,2,0,stock[floorMod(2+j,stock.length)]);
            if(j%2==0)a.put(j,1,0,CHISELED_BOOKSHELF);
        }
        for(int s:SIDES){
            a.post(2*s,1,-2,5,OAK);
            a.post(2*s,3,0,4,OAK_FENCE);
            a.put(2*s,4,0,BRASS);
        }
        a.across(-2,4,0,2,BARK);
        for(int j=-2;j<=2;j++)a.ledge(j,2,-2,SPRUCE_SLAB);
        a.put(0,1,-2,CRAFTING_TABLE);
        a.put(1,3,-2,FLOWER_POT);
        for(int i=-3;i<=3;i++){
            var cloth=i%2==0?stripe:LINEN;
            a.along(i,6,-2,-1,cloth);
            a.along(i,5,0,1,cloth);
            if(i%2==0)a.put(i,4,1,cloth);
            if(abs(i)==3){
                a.put(i,5,-2,GOLD);
                a.lamp(i,4,1,1,false);
            }
        }
    }

    static void swept(Stonework p,int x,int y,int z,int r,Block tile){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            int m=max(abs(i),abs(j)),k=min(abs(i),abs(j));
            int h=y+max(0,r-1-m)+(k>=r-1?1:0);
            if(k==r)h++;
            p.put(i+x,h-1,j+z,m==r?OAK:RED);
            p.put(i+x,h,j+z,i==j || i==-j?COPPER:tile);
            if(k==r){
                p.put(i+x,h+1,j+z,GOLD);
                p.lamp(i+x,h-2,j+z,2,false);
            }
        }
        p.put(x,y+r,z,BRASS);
        p.put(x,y+r+1,z,LIT);
        p.put(x,y+r+2,z,GOLD);
    }

    static void orange(Stonework p,int x,int y,int z){
        p.put(x,y,z,COMPOSTER);
        p.post(x,y+1,z,y+4,MANGROVE_FENCE);
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
            int a=abs(i)+abs(j);
            p.leaf(x+i,y+4,z+j,FLOWERING_AZALEA_LEAVES);
            if(a==2)continue;
            p.leaf(x+i,y+5,z+j,AZALEA_LEAVES);
            if(a>0)p.put(x+i,y+3,z+j,i==j+1?SHROOMLIGHT:WOOL.orange());
        }
    }

    static void goldPost(Stonework p,int x,int y,int z,int h,Block wood){
        p.post(x,y,z,y+h-1,wood);
        p.put(x,y,z,ASHLAR);
        p.put(x,y+1,z,GOLD);
        p.put(x,y+h-3,z,BRASS);
        p.put(x,y+h-2,z,LIT);
    }
}
