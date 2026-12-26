package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Unloading floor, copper lantern roof and five merchant bays.
 * Plan origin is the middle till. The carts drive through on the long axis. */
final class HallOfWeights {
    private HallOfWeights(){}
    private static final Block BEAM=DARK_OAK_LOG,STAVE=STRIPPED_SPRUCE_LOG;
    static final CivicPlan PLAN=new CivicPlan(HallOfWeights::build);

    private static void build(Stonework p){
        for(int x=-32;x<=32;x++)for(int z=-20;z<=20;z++){
            boolean stripe=(Math.abs(z)==6 || Math.abs(z)==10);
            boolean wheel=(Math.abs(z)>6 && Math.abs(z)<10);
            int u=Math.floorMod(x+6,12)-6;
            Block material=wheel?MUD_BRICKS:stripe?LOW:Math.abs(z)>12?PALE:ASHLAR;
            if(Math.abs(u)==5 && wheel)material=BRASS;
            if(Math.abs(z)<=4)material=u==5?DARK_OAK_PLANKS:SPRUCE_PLANKS;
            if(Math.abs(x)>30)material=MID;
            p.put(x,0,z,material);
        }
        for(int s:SIDES){
            var side=p.facade(0,0,19*s,s>0?SOUTH:NORTH);
            side.box(-30,11,0,30,17,0,CALCITE);
            side.across(-31,10,0,31,BEAM);
            side.across(-31,17,1,31,BEAM);
            for(int x=-30;x<=30;x+=12){
                side.post(x,11,0,17,BEAM);
                shaft(side,x,0,0,10,false);
                p.post(x,1,s*11,20,BEAM);
                p.put(x,3,s*11,GOLD);
                p.post(x,13,s*11,14,GOLD);
                p.rib(x,7,s*11,x,11,18*s,STAVE);
                p.rib(x,8,s*11,x,20,3*s,STAVE);
                p.rib(x,8,s*11,x,12,6*s,STAVE);
                if(x==30)continue;
                mould(side,x+6,1,0,5,5,4,BOND);
                mould(side,x+6,1,1,6,5,5,BEAM);
                lancet(side,x+6,12,0,4,2,2,HONEY,PEARL);
                side.lamp(x+6,9,0,3,false);
                side.post(x+6,10,2,13,BEAM);
                side.put(x+6,11,3,GOLD);
                for(int t:SIDES)side.rib(x+6+t,11,0,x+6+5*t,16,0,STAVE);
            }
            for(int k=-30;k<=30;k+=12){
                p.across(Math.max(-30,k-6),18,11*s,Math.min(k+6,30),BEAM);
                if(k<30)banner(side,k,14,3,1,9,Math.floorMod(k,24)==6?BLUE:TEAL);
            }
            // Gable over a straight passage between the courtyard and canal.
            var end=p.facade(30*s,0,0,s>0?EAST:WEST);
            for(int u=-19;u<=19;u++)end.post(u,1,0,height(u),Math.abs(u)%5==0?BEAM:CALCITE);
            for(int u:new int[]{-8,8}){
                arch(end,u,1,0,3,4,4,1,MID,BOND);
                lancet(end,u,11,0,4,3,3,HONEY,FIREGLASS);
            }
            for(int u:new int[]{-16,16})lancet(end,u,4,0,3,4,3,HONEY,PEARL);
            arch(end,0,1,0,3,6,4,1,LOW,WHITE);
            wheel(end,0,19,0,6,8,true);
            for(int k:SIDES){
                int u=k*18;
                end.box(u-1,0,-1,u+1,20,1,ASHLAR);
                end.post(u,7,2,20,QUARTZ_PILLAR);
                needle(end,u,19,0,4,13,TEAL,GOLD);
                end.put(u,16,3,LIT);
                end.lamp(u,15,3,6,false);
            }
        }
        roof(p);
        for(int i=0;i<5;i++){
            int x=(i-2)*12;
            // Four tables on the north side and the five tills under the ridge.
            if(i>0){
                int u=x-6;
                p.across(u-3,1,-4,u+3,STAVE);
                p.put(u-2,2,-4,LANTERN);
                p.put(u+1,2,-4,switch(i){
                    case 1 -> CAKE;
                    case 2 -> LOOM;
                    case 3 -> BREWING_STAND;
                    default -> STONECUTTER;
                });
                p.put(u+2,2,-4,i==3?POTTED_CRIMSON_FUNGUS:FLOWER_POT);
            }
            p.box(x-2,1,-1,x+2,1,1,DARK_OAK_PLANKS);
            p.put(x+1,1,1,AIR); // Standing recess directly in front of the chest.
            p.put(x-1,1,2,BARREL);
            p.put(x-2,2,-1,LANTERN);
            p.put(x+2,2,1,POTTED_FERN);
            for(int s:SIDES){
                p.post(x+s*2,2,0,6,STAVE);
                p.put(x+2*s,5,1,GOLD);
            }
            p.across(x-2,6,0,x+2,BEAM);
            p.lamp(x,5,0,2,false);
            p.across(x-3,7,0,x+3,MINT);
            p.across(x-3,6,1,x+3,TEAL);
            p.across(x-3,6,-1,x+3,TEAL);
        }
    }

    private static int height(int d){
        return 18+(21-Math.abs(d))*11/21;
    }

    private static void roof(Stonework p){
        for(int z=-21;z<=21;z++){
            int y=height(z);
            p.box(-32,y-1,z,32,y,z,Math.abs(z)%7==0?TEAL:MINT);
            for(int j=-30;j<=30;j+=12){
                p.post(j,y-2,z,y+1,BEAM);
                p.put(j,y+2,z,COPPER);
            }
            for(int s:SIDES){
                p.post(s*33,y-1,z,y+1,BEAM);
                p.put(s*33,y+1,z,GOLD);
            }
        }
        for(int j=-30;j<=30;j+=12){
            for(int s:SIDES)p.across(j-1,16,s*11,j+1,BEAM);
            p.along(j,16,-11,11,BEAM);
            p.post(j,16,0,27,BEAM);
            p.put(j,17,0,GOLD);
            for(int s:SIDES){
                p.put(j,17,8*s,LIT);
                p.lamp(j,15,s*8,6,false);
            }
            if(j==30)continue;
            // The two halves of each skylight lie between the rafters.
            for(int t:SIDES)for(int u=5;u<=11;u++){
                int z=u*t,y=height(z);
                for(int x=j+3;x<=j+9;x++){
                    boolean lead=x==j+6 || u==8;
                    p.post(x,y-1,z,y,lead?BRASS:WATERGLASS);
                }
            }
        }
        for(int x:new int[]{-22,0,22}){
            base(p,x,29,0,4,4,2,BEAM);
            for(int s:SIDES)for(int t:SIDES)p.post(x+3*s,30,3*t,33,QUARTZ_PILLAR);
            p.post(x,30,0,33,LIT);
            needle(p,x,34,0,5,x==0?12:7,MINT,GOLD);
        }
    }
}
