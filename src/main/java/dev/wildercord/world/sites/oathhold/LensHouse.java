package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.TideLanding.*;

/** The shallow vaults of the grinding shed make the light soft.
 * A separate open lantern has room to turn the entire optic. */
final class LensHouse {
    private LensHouse(){}
    private static final Block BEAD=PRISMARINE_BRICKS,GLAZE=STAINED_GLASS.cyan();
    static void shop(Stonework p){
        for(int x:new int[]{-12,-4,4,12}){
            for(int v:new int[]{-7,4}){
                p.post(x,2,v,10,QUARTZ_PILLAR);
                p.put(x,2,v,BEAD);
                p.put(x,8,v,GOLD);
                p.rib(x,7,v,x,10,v+3,TEAL);
                p.put(x,10,v+3,BRASS);
            }
            p.along(x,10,-8,6,TEAL);
            p.post(x,2,-3,9,WOOD);
            p.lamp(x,9,6,3,false);
            p.put(x,1,3,SEA_LANTERN);
        }
        p.across(-12,9,-7,12,WOOD);
        p.across(-12,9,4,12,WOOD);
        for(int u:new int[]{-8,0,8}){
            int crest=u==0?10:5;
            for(int i=-4;i<=4;i++){
                int from=10+profile(abs(i)+1,4,crest);
                int to=10+profile(i,4,crest);
                for(int j=-8;j<=6;j++){
                    boolean seam=j==-8 || j==6 || j==-3 || j==2;
                    p.post(u+i,from,j,to,seam?TEAL:i==0?GOLD:abs(i)==3?GLAZE:WATERGLASS);
                    if(seam)p.put(u+i,to+1,j,i==0?GOLD:MINT);
                }
                if(abs(i)<4){
                    p.post(u+i,3,-7,to,i==0?TEAL:abs(i)==3?GLAZE:WATERGLASS);
                    p.post(u+i,10,4,to,i==0?BOND:PEARL);
                    p.put(u+i,2,-7,BEAD);
                }
            }
            mould(p,u,3,5,4,4,4,WHITE);
            mould(p,u,3,6,4,4,4,TEAL);
            for(int i:SIDES){
                p.put(u+4*i,2,5,GOLD);
                p.put(u+4*i,2,6,QUARTZ_BRICKS);
                p.put(u+2*i,3,-4,u==-8?CRAFTING_TABLE:STRIPPED_OAK_WOOD);
                p.put(u+2*i,4,-4,u==0?HONEY:u>0?GLAZE:RUBY);
                p.put(u+3*i,2,-4,BARREL);
            }
            p.box(u-2,2,-5,u+2,2,-4,DECK);
            p.put(u,2,-4,SEA_LANTERN);
            p.put(u,3,-4,u==0?WATER_CAULDRON:GRINDSTONE);
            p.put(u,3,-5,GLAZE);
            p.put(u,4,-5,WATERGLASS);
            p.put(u,5,-5,PEARL);
            p.put(u,2,4,BEAD);
            p.put(u,3,4,LIT);
            p.put(u,4,4,u==0?HONEY:WATERGLASS);
            p.lamp(u,8,4,2,false);
            p.put(u,9,4,BRASS);
            p.across(u-3,1,3,u+3,MINT);
        }
        ring(p,0,14,5,3,GOLD);
        p.put(0,14,5,LIT);
        mast(p,0,21,2,5,false);
    }

    static void turntable(Stonework p){
        for(int i:SIDES)for(int j:SIDES){
            int x=i*7,v=j*5-1;
            p.post(x,2,v,26,QUARTZ_PILLAR);
            p.post(x,2,v+j,10,BEAD);
            p.post(x+i,2,v,10,BEAD);
            p.rib(x,6,v,x-i*4,10,v,WHITE);
            p.rib(x,7,v,x,10,v-j*3,TEAL);
            p.rib(x,22,v,x-i*3,25,v,GOLD);
            p.rib(x,22,v,x,25,v-j*3,BOND);
            for(int h:new int[]{2,7,11,13,22,25})p.put(x,h,v,GOLD);
            p.lamp(x,9,v+2*j,3,false);
            p.along(x,10,-8,6,BRASS);
            p.put(x,14,v+j,LIT);
            p.post(x,13,v+j,13,GOLD);
        }
        base(p,0,10,-1,10,8,4,BOND);
        base(p,0,11,-1,10,8,4,TEAL);
        octagon(p,0,12,-1,8,1,BRASS);
        for(int i:SIDES){
            p.post(i*10,2,-1,11,WOOD);
            p.put(i*10,8,-1,LIT);
            p.box(i*10-1,2,-5,i*10+1,2,-4,BARREL);
            p.put(i*10,3,-5,LANTERN);
            p.across(-8,9,i>0?5:-7,8,MINT);
            p.rib(i*9,9,4,i*9,11,6,BRASS);
            p.put(i*8,11,5,GOLD);
            p.post(i*6,2,-2,3,PRISMARINE);
            p.put(i*6,4,-2,GLAZE);
        }
        for(int x=-3;x<=3;x++){
            p.put(x,1,-2,TEAL);
            p.put(x,1,2,TEAL);
            if(x!=0)p.put(x,2,-5,STRIPPED_BIRCH_WOOD);
        }
        p.put(-2,3,-5,LANTERN);
        p.put(2,3,-5,GRINDSTONE);
        p.put(0,2,-5,SMITHING_TABLE);
        for(int u=-3;u<=3;u+=3)p.lamp(u,9,2,2,false);

        p.put(0,11,-1,SEA_LANTERN);
        base(p,0,26,-1,10,9,5,GOLD);
        base(p,0,27,-1,11,9,5,DARK_PRISMARINE);
        // A bulb of three changing radii. Open half-round lights between
        // the seams read against the high ashlar of the eastern wall.
        int[] courses={8,8,8,8,7,7,6,5,4,3,2,1};
        for(int k=0;k<courses.length;k++){
            int n=courses[k],y=28+k;
            octagon(p,0,y,-1,n,1,k==0?MINT:k%3==1?TEAL:DARK_PRISMARINE);
            for(int a:SIDES){
                p.put(a*n,y,-1,GOLD);
                p.put(0,y,-1+a*n,GOLD);
                if(k>=1 && k<=4){
                    p.put(3*a,y,n-1,k==4?BRASS:k==1?GOLD:WATERGLASS);
                    p.put(3*a,y,n-2,k<4?LIT:MINT);
                }
            }
        }
        mast(p,0,40,-1,5,true);
    }
}
