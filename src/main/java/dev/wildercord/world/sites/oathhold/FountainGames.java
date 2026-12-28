package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** At the far side of each fountain, between the cherry trees.
 * The long inlay is a return board. The person at the other end
 * can play a whole game without stepping into the coach road. */
final class FountainGames {
    private FountainGames(){}
    private static final int[] PAIR={-1,1};
    static void draw(Stonework p,GateRoad road){
        if(road!=GateRoad.SOUTH)return;
        for(int s:PAIR){
            boolean lion=s<0;
            Block band=lion?RED_NETHER_BRICKS:PRISMARINE_BRICKS;
            Block star=lion?SHROOMLIGHT:OCHRE_FROGLIGHT;
            Block accent=lion?RED_SANDSTONE:CUT_COPPER.waxed().oxidized();
            for(int i=-5;i<=5;i++)for(int j=-6;j<=6;j++){
                int a=abs(i),b=abs(j);
                if(a+b>8)continue;
                int r=a*a+b*b;
                var tile=r<=6?CHISELED_TUFF_BRICKS:r<=13?SMOOTH_SANDSTONE:
                    r<19?TUFF_BRICKS:r<=24?band:POLISHED_ANDESITE;
                if(a*b==0 && a+b<5)tile=accent;
                if(a==b && a<4)tile=CUT_COPPER.waxed().unaffected();
                if(a==2 && b==2 || a==0 && b==5)tile=star;
                if(i==4 && b<=2)tile=b==1?band:CHISELED_COPPER.waxed().unaffected();
                p.put((40+i)*s,1,j,tile);
            }
            for(int v:PAIR){
                int z=v*7;
                // Two poles at each end. Sightlines to the fountain
                // and the steps run between the low tables.
                for(int x:new int[]{40,45}){
                    int u=x*s;
                    p.put(u,1,z,band);
                    p.put(u,2,z,POLISHED_TUFF);
                    p.post(u,3,z,8,STRIPPED_DARK_OAK_LOG);
                    p.put(u,7,z,accent);
                    p.put(u,8,z,CUT_COPPER.waxed().unaffected());
                    p.put(u,9,z,star);
                    p.put(u,10,z,DARK_OAK_FENCE);
                    p.put(u,11,z,LANTERN);
                }
                p.across(min(40*s,45*s),8,z,max(40*s,45*s),STRIPPED_SPRUCE_LOG);
                for(int k=40;k<=45;k++){
                    int x=k*s;
                    for(int i=0;i<=2;i++){
                        int y=i==0?9:8;
                        if(k==40 || k==45)y++;
                        Block fabric=(k&1)==0?WOOL.white():(lion?WOOL.orange():WOOL.cyan());
                        if(i==1)p.put(x,y,z+v,fabric);
                        else if(k!=40 && k!=45)p.put(x,y,z+(i==0?0:-v),i==0?fabric:band);
                    }
                }
                p.across(min(41*s,44*s),2,z,max(41*s,44*s),SPRUCE_PLANKS);
                p.put(41*s,3,z,LANTERN);
                p.put(44*s,3,z,lion?POTTED_POPPY:POTTED_CORNFLOWER);
                p.put(42*s,2,z,CHISELED_COPPER.waxed().unaffected());
            }
        }
    }
}
