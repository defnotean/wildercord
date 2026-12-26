package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The canopy spreads above the gardens, with the longest hanging
 * branches over the water and short boughs above the walking side. */
final class WeepingWillow {
    private WeepingWillow(){}
    private static final Block WOOD=OAK_WOOD;

    static void plant(Stonework p,int key){
        for(int x=-4;x<=4;x++)for(int z=-3;z<=3;z++){
            if(x*x+z*z>=16)continue;
            p.put(x,0,z,GRASS_BLOCK);
            int n=OathholdOrigin.hash(x,key,z);
            if(n<20)p.put(x,1,z,n<5?LILY_OF_THE_VALLEY:ALLIUM);
            else if(n<48)p.put(x,1,z,SHORT_GRASS);
            else if(n>83)p.leaf(x,1,z,FLOWERING_AZALEA_LEAVES);
        }
        int height=10+key%3;
        p.box(-1,1,0,0,height-2,1,WOOD);
        p.post(0,1,-1,height-5,STRIPPED_OAK_WOOD);
        p.rib(0,3,0,1,height,0,WOOD);
        for(var d:FACES){
            var q=p.facade(0,0,0,d);
            q.rib(0,5,0,0,1,3,WOOD);
            q.rib(0,6,0,0,height-1,4,WOOD);
            q.rib(0,7,1,-3,height,3,WOOD);
            q.rib(0,height-1,4,1,height,6,WOOD);
        }
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++){
            int k=i*i+j*j,n=OathholdOrigin.hash(i,key+19,j);
            if(k>=47 || (k>=37 && n<33))continue;
            int y=height+3-k/16;
            leaves(p,i,y,j,n);
            leaves(p,i,y-1,j,n/2);
            if(k<28 || n<57)leaves(p,i,y+1,j,n+11);
            if(k<8)leaves(p,i,y+2,j,n);
            if(k>20 && n>=43){
                int h=Math.max(j< -3?5:j>3?1:3,y-4-n%8);
                for(int t=y-2;t>=h;t--)leaves(p,i,t,j,n+t);
                if(n%3==0 && h>2)p.put(i,h-1,j,HANGING_ROOTS);
            }
        }
        // Leave a way under the crown to a small riverside bench.
        for(int i=-2;i<=2;i++){
            p.put(i,0,3,STRIPPED_SPRUCE_LOG);
            p.stair(i,1,3,SPRUCE_STAIRS,NORTH);
            p.post(i,2,3,4,AIR);
        }
    }

    private static void leaves(Stonework p,int i,int h,int j,int key){
        p.leaf(i,h,j,key%13==3?AZALEA_LEAVES:key%5==0?MANGROVE_LEAVES:OAK_LEAVES);
    }
}
