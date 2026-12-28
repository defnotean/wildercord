package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;

/** Portraits for the people pulled out of the fog. Both galleries
 * stand against the curtain wall on the low towpath. Keep a clear
 * three-block route past the tower, quay steps and sea gate. */
final class TideGlass {
    private TideGlass(){}
    static final Block TILE=CHISELED_TUFF;
    static final int COUNT=7;
    static int centre(int i){return 155+10*i;}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    static void draw(Stonework w,int s){
        Block line=s<0?MINT:COPPER;
        for(int a=150;a<=220;a++){
            if(a%5==0){
                w.across(949,0,s*a,952,LOW);
                w.put(950,0,s*a,line);
            }else{
                w.put(949,0,s*a,MID);
                w.put(952,0,s*a,MID);
                w.put(950,0,s*a,a%5==3?PALE:POLISHED_TUFF);
                w.put(951,0,s*a,a%5==2?PALE:POLISHED_TUFF);
            }
        }
        for(int i=0;i<COUNT;i++){
            int a=centre(i);
            var p=w.facade(953,0,a*s,WEST);
            // Each head has a different skyline. Flat lintels in
            // the outer bays carry the two gabled cases between them.
            window(p,s,i);
            pier(w.facade(953,0,s*(a-5),WEST),s,i);
        }
        pier(w.facade(953,0,s*220,WEST),s,COUNT);
    }
    private static void pier(Stonework p,int s,int k){
        boolean high=k==0 || k==COUNT || k==3 || k==4;
        int top=high?18:14;
        Block seam=s<0?TEAL:COPPER;
        p.post(0,1,0,top,NIGHT);
        p.post(0,1,-1,5,LOW);
        // Lantern chains and stair corbels on the old wall start at eleven.
        p.post(0,6,-1,10,DEEPSLATE_TILES);
        p.post(0,2,0,8,OAK);
        p.post(0,9,0,top-3,PALE);
        for(int y:new int[]{1,4,8,10,top-3,top})p.put(0,y,0,seam);
        p.put(0,2,0,CHISELED_POLISHED_BLACKSTONE);
        p.along(0,top,0,1,seam);
        p.put(0,top-1,1,BRASS);
        p.put(0,top+1,0,GOLD);
        p.post(0,top+2,0,top+3,DARK_OAK_FENCE);
        p.put(0,top+4,0,high?LANTERN:SOUL_LANTERN);
        p.along(0,9,1,2,OAK);
        p.put(0,9,3,BRASS);
        p.corbel(0,8,1,DARK_OAK_STAIRS,NORTH);
        p.ledge(0,8,2,DARK_OAK_SLAB);
        p.lamp(0,8,3,high?3:2,s<0);
    }
    private static void window(Stonework p,int s,int i){
        Block tile=s<0?TEAL:COPPER,edge=s<0?MINT:COPPER_ROSE;
        Block veil=s<0?AZURE:RUBY,cloth=s<0?INDIGO:RED_NETHER_BRICKS;
        Block lit=(i&1)==0?SEA_LANTERN:LIT;
        p.box(-4,1,-1,4,1,0,LOW);
        p.across(-4,2,-1,4,OAK);
        p.across(-3,1,0,3,cloth);
        p.across(-1,1,0,1,edge);
        p.put(0,1,0,TILE);
        p.put(0,0,1,BRASS);
        int peak=0;
        for(int x=-4;x<=4;x++){
            int a=abs(x);
            int h=10+switch(i){
                case 0,6->a==4?0:2;
                case 1,5->4-a;
                case 2,4->a<2?2:1;
                default->6-(a*3+1)/2;
            };
            peak=max(peak,h);
            int sill=5+min(3,4-a);
            p.post(x,3,-1,sill,lit);
            p.post(x,sill+1,-1,Math.min(10,h),cloth);
            for(int y=3;y<=sill;y++)p.put(x,y,0,(a+y+i)%4==0?veil:s<0?WATERGLASS:FIREGLASS);
            p.put(x,sill+1,0,BRASS);
            p.post(x,sill+2,0,h-1,NIGHT);
            if(a<4)p.ledge(x,2,0,DEEPSLATE_TILE_SLAB);
            p.put(x,h,0,tile);
            p.put(x,h,1,a%2==0?tile:edge);
            p.ledge(x,h-1,1,DEEPSLATE_TILE_SLAB);
            if(a==3){
                p.post(x,2,0,7,QUARTZ_PILLAR);
                p.put(x,6,0,BRASS);
                p.put(x,4,0,edge);
            }
            if(a==4){
                p.post(x,1,0,h-1,DARK_OAK_WOOD);
                p.post(x,2,1,3,OAK);
                p.put(x,1,1,MID);
                p.put(x,4,1,GOLD);
                p.put(x,5,1,LANTERN);
                p.put(x,9,0,BRASS);
            }
        }
        p.put(0,9,0,lit);
        p.put(0,peak,1,GOLD);
        p.put(0,peak+1,0,BRASS);
        p.put(0,peak+2,0,lit);
        p.put(0,peak+3,0,POLISHED_BLACKSTONE_BRICK_SLAB);
        for(int d:SIDES){
            p.ledge(d*2,7,1,DARK_OAK_SLAB);
            p.corbel(d*3,7,1,DARK_OAK_STAIRS,NORTH);
            p.put(d*2,8,0,GOLD);
            p.put(d,9,0,edge);
            p.put(d*2,2,1,CHISELED_POLISHED_BLACKSTONE);
            p.put(d*2,3,1,s<0?SOUL_LANTERN:LANTERN);
            p.put(d*2,1,1,LOW);
        }
    }
}
