package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.House;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Trade;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Four narrow street-facing shops open at the back onto one lane.
 * Long plots have a little square with a garden and a bake stall. */
final class LowerHouses {
    private LowerHouses(){}
    private static final CivicPlan COURT=new CivicPlan(LowerHouses::court);
    private static final CivicPlan TABLE=new CivicPlan(LowerHouses::orchard);

    static void block(OathholdCanvas c,int gx,int gz,int h){
        if(h<20){
            TABLE.place(c,gx+16,0,gz+16);
            return;
        }
        COURT.place(c,gx+16,0,gz+16);
        Trade[] keepers={Trade.BREAD,Trade.TAILOR,Trade.ROOTS,Trade.SMITH,Trade.SAWYER};
        int off=Math.floorMod(h,9);
        for(int i=0;i<4;i++){
            int x=gx+(i%2==0?8:24),z=gz+(i<2?8:24);
            int seed=OathholdOrigin.hash(x,11,z);
            int floors=2+(seed%5==0?2:seed%2);
            var home=new House(5,5,floors,Theme.CITADEL,Roof.values()[(h+i)%4],i<2?NORTH:SOUTH);
            var trade=i==0?keepers[h%5]:Trade.values()[(off+i*2)%9];
            OathholdBuildings.place(c,x,0,z,home,trade,seed);
        }
    }

    private static void court(Stonework p){
        for(int u=-15;u<=15;u++){
            for(int t=-2;t<=2;t++){
                Block paving=Math.abs(t)==2?LOW:t==0 && u%6==0?BRASS:MUD_BRICKS;
                p.put(u,0,t,paving);
                p.put(t,0,u,paving);
            }
        }
        for(int s:SIDES){
            for(int z:new int[]{-13,-3,3,13}){
                p.post(2*s,1,z,3,DARK_OAK_LOG);
                p.put(2*s,3,z,COPPER_ROSE);
                p.put(2*s,4,z,LANTERN);
            }
        }
        for(int z:new int[]{-8,8}){
            for(int x=-3;x<=3;x++)p.put(x,9,z,OathholdStreetscape.chainAxis(Direction.Axis.X));
            p.put(0,9,z,GOLD);
            p.lamp(0,8,z,2,false);
            for(int s:SIDES)p.put(2*s,8,z,z>0?WOOL.red():WOOL.blue());
        }
    }

    private static void orchard(Stonework p){
        p.box(-14,0,-14,14,0,14,GRASS_BLOCK);
        for(int j=-15;j<=15;j++){
            for(int t=-2;t<=2;t++){
                p.put(j,0,t,Math.abs(t)==2?BOND:MUD_BRICKS);
                p.put(t,0,j,Math.abs(t)==2?BOND:MUD_BRICKS);
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            int x=8*s,z=8*t;
            var garden=p.facade(x,0,z,t<0?SOUTH:NORTH);
            garden.box(-5,0,-5,5,0,5,GRASS_BLOCK);
            garden.across(-5,1,-5,5,LOW);
            for(int u=-5;u<=5;u++){
                garden.leaf(u,2,-5,u%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(u%2==0)garden.put(u,1,-4,s==t?CORNFLOWER:OXEYE_DAISY);
            }
            for(int k:SIDES){
                garden.post(k*5,2,-5,3,LOW);
                garden.put(k*5,4,-5,LANTERN);
            }
            if(s==t){
                p.post(x,1,z,9,CHERRY_LOG);
                for(int u=-5;u<=5;u++)for(int v=-5;v<=5;v++){
                    int r=u*u+v*v;
                    if(r>27)continue;
                    int low=(u+v)%4==1?6:7;
                    for(int j=low;j<=(r<10?11:r<19?10:9);j++)p.leaf(x+u,j,z+v,CHERRY_LEAVES);
                }
                for(int k:SIDES){
                    garden.rib(0,4,0,3*k,7,k,CHERRY_LOG);
                    garden.lamp(3*k,6,0,3,false);
                }
                for(int u=-3;u<=3;u++)garden.stair(u,1,3,SPRUCE_STAIRS,NORTH);
            }else{
                garden.box(-4,0,-3,4,0,4,SPRUCE_PLANKS);
                for(int k:SIDES)for(int j:SIDES){
                    garden.post(k*4,1,j*3,5,STRIPPED_DARK_OAK_LOG);
                    garden.put(k*4,5,3,GOLD);
                }
                for(int u=-5;u<=5;u++)for(int v=-3;v<=4;v++){
                    int y=7-Math.abs(v)/2;
                    garden.put(u,y,v,(u/2)%2==0?WOOL.white():t<0?WOOL.green():WOOL.purple());
                }
                garden.across(-4,4,3,4,STRIPPED_SPRUCE_LOG);
                garden.across(-3,1,2,3,DARK_OAK_PLANKS);
                garden.across(-3,1,-2,3,STRIPPED_SPRUCE_LOG);
                garden.put(2,2,-2,BARREL);
                garden.put(0,2,-2,t<0?POTTED_AZURE_BLUET:LOOM);
                garden.put(-2,2,-2,LANTERN);
                garden.put(1,2,2,CAKE);
                garden.put(-1,2,2,POTTED_FERN);
                for(int k:SIDES)garden.lamp(k*3,3,3,1,false);
            }
        }
    }
}
