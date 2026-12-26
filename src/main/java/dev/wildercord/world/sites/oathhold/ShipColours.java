package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.ShipRegister.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;

/** Look for the mark from the deck or the quay. The gate stands over
 * two of the existing driven piles. The five middle planks stay free.
 * At the signal house the last four spans belong to the hall. */
final class ShipColours {
    private ShipColours(){}
    static int pile(ShipRegister ship){return ship.outer()?49:ship.x(6)==SignalHouse.X?31:40;}
    static void place(Stonework local,ShipRegister ship){
        int d=ship.berth(),stop=pile(ship);
        var p=local.facade(6,0,d*stop,d>0?SOUTH:NORTH);
        var color=broadside(ship);
        var beam=wood(ship);
        for(int i=-7;i<=7;i++){
            p.put(0,1,i,abs(i)==5?BRASS:i==0?LIT:BIRCH_PLANKS);
            for(int s:SIDES){
                p.put(s*2,1,i,(abs(i)==6 || i==0)?LIT:abs(i)<=3?color:BOARD);
                if(i==0 || abs(i)==6)continue;
                p.put(s*3,2,i,ship==TWILIGHT_SCHOOL?DARK_OAK_FENCE:SPRUCE_FENCE);
            }
        }
        for(int s:SIDES){
            int x=3*s;
            p.post(x,1,0,8,beam);
            p.put(x,2,0,color);
            p.put(x,3,0,edge(ship));
            p.put(x,7,0,GOLD);
            for(int t:SIDES){
                p.post(x,1,t*6,4,beam);
                p.put(x,4,t*6,BRASS);
                p.put(x,5,t*6,LANTERN);
                p.rib(x,6,0,x,4,t*2,beam);
                p.put(x,3,2*t,color);
            }
        }
        switch(ship){
            case SUN_CROWN -> sun(p);
            case SCARLET_KITE -> kite(p);
            case PEARL_HART -> antlers(p);
            case GREEN_BELL -> tree(p);
            case TWILIGHT_SCHOOL -> sky(p);
            case FIRE_SALT -> keel(p);
        }
    }

    private static void sun(Stonework p){
        p.across(-4,8,0,4,BOARD);
        p.across(-4,9,0,4,SKY);
        for(int s:SIDES){
            p.rib(3*s,7,0,s,9,0,BOARD);
            p.put(3*s,6,0,BLUE);
            p.post(4*s,9,0,11,BRASS);
            p.put(4*s,12,0,GOLD);
            p.put(3*s,10,0,SKY);
            for(int v:SIDES){
                p.post(3*s,6,v,9,BLUE);
                p.put(3*s,6,v,GOLD);
                p.put(3*s,9,v,LIT);
                p.put(2*s,9,v,GOLD);
            }
        }
        p.across(-2,10,0,2,GOLD);
        p.across(-1,11,0,1,HONEY);
        p.across(-1,12,0,1,GOLD);
        p.put(0,11,0,LIT);
        p.put(0,13,0,GOLD);
        for(int s:SIDES){
            p.rib(2*s,11,0,3*s,13,0,BRASS);
            p.put(0,11,s,LIT);
        }
        p.lamp(0,7,0,1,false);
    }

    private static void kite(Stonework p){
        // The kite's folk hang seven lanterns at the entrance.
        for(int v:new int[]{-3,3}){
            for(int s:SIDES)p.post(s*3,1,v,8,STRIPPED_MANGROVE_LOG);
            p.across(-3,8,v,3,RED);
        }
        for(int x=-5;x<=5;x++){
            int r=abs(x);
            int h=r==5?10:r>=3?9:r==0?12:12-r;
            p.along(x,h,-3,3,r==0?GOLD:RED);
            p.along(x,h-1,-3,3,r==5?GOLD:STRIPPED_MANGROVE_LOG);
            for(int t:SIDES){
                p.put(x,h,4*t,r==5?GOLD:CONCRETE.red());
                p.put(x,h-1,4*t,BRASS);
            }
        }
        p.across(-4,8,0,4,STRIPPED_MANGROVE_LOG);
        for(int x=-4;x<=4;x++){
            if(abs(x)==1)continue;
            int z=abs(x)==4?0:4;
            int y=abs(x)==4?6:abs(x)==3?7:8;
            p.post(x,y+1,z,x==0?10:8,IRON_CHAIN);
            p.put(x,y,z,LIT);
            p.put(x,y-1,z,RED);
            p.put(x,y-2,z,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
            p.put(x,y,z+1,RUBY);
        }
    }

    private static void antlers(Stonework p){
        for(int s:SIDES){
            p.rib(3*s,7,0,0,10,0,WHITE);
            p.rib(3*s,8,0,5*s,10,0,BOND);
            p.post(5*s,11,0,13,WHITE);
            p.rib(5*s,11,0,7*s,13,0,WHITE);
            p.post(3*s,8,0,11,TEAL);
            p.put(3*s,12,0,LIT);
            p.put(2*s,11,0,WHITE);
            p.put(3*s,9,s,PEARL);
            p.put(3*s,6,0,TEAL);
            p.put(3*s,4,0,SEA_LANTERN);
            for(int t:SIDES){
                p.put(3*s,6,t,TEAL);
                p.put(3*s,5,t,PEARL);
            }
        }
        p.put(0,11,0,TEAL);
        p.lamp(0,9,0,2,true);
    }

    private static void tree(Stonework p){
        p.across(-4,8,0,4,STRIPPED_OAK_LOG);
        for(int s:SIDES){
            p.rib(3*s,6,0,s,8,0,STRIPPED_OAK_WOOD);
            p.rib(3*s,8,0,s,10,0,STRIPPED_OAK_WOOD);
            for(int i=0;i<4;i++){
                int x=(3-i)*s,y=10+i;
                p.box(x,y-1,-1,x,y,1,i==3?MINT:DARK_PRISMARINE);
                p.along(x,y-2,-1,1,STRIPPED_OAK_LOG);
                p.put(x,y-1,2,i%2==1?WOOL.green():WOOL.lime());
                p.put(x,y-1,-2,i%2==1?WOOL.green():WOOL.lime());
            }
            p.put(4*s,9,0,DARK_PRISMARINE);
            p.put(4*s,10,0,GOLD);
            p.put(3*s,4,0,LIT);
        }
        p.put(0,9,0,LIT);
        p.put(0,7,0,BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT,
            net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        p.put(0,13,0,GOLD);
    }

    private static void sky(Stonework p){
        // One bright star hangs in an open armillary. White stone
        // traces the crescent on the quay face only.
        p.across(-4,8,0,4,PURPLE);
        p.across(-3,9,0,3,OBSIDIAN);
        p.across(-2,10,0,2,BRASS);
        p.across(-2,16,0,2,BRASS);
        for(int s:SIDES){
            p.post(3*s,11,0,15,GOLD);
            p.put(2*s,11,0,GOLD);
            p.put(2*s,15,0,GOLD);
            p.put(4*s,13,0,LIT);
            p.post(4*s,8,0,11,PURPLE);
            p.put(4*s,12,0,BRASS);
            p.put(4*s,9,s,GOLD);
            p.put(3*s,6,0,LIT);
            for(int t:SIDES){
                p.put(3*s,8,t,PURPLE);
                p.post(4*s,6,t,8,WOOL.purple());
                p.put(4*s,6,t,GOLD);
                p.put(4*s,8,0,BRASS);
            }
            p.put(2*s,13,0,GOLD);
        }
        p.post(-3,12,1,14,WHITE);
        p.put(-2,15,1,WHITE);
        p.put(-2,14,1,WHITE);
        p.put(-2,12,1,WHITE);
        p.put(-2,11,1,WHITE);
        p.post(0,11,0,16,GOLD);
        p.across(-1,13,0,1,LIT);
        p.put(0,12,0,LIT);
        p.put(0,14,0,LIT);
        p.put(0,13,1,SEA_LANTERN);
        p.put(0,13,-1,SEA_LANTERN);
        p.put(0,17,0,END_ROD);
        p.lamp(0,7,0,1,true);
    }

    private static void keel(Stonework p){
        // Meeting oars, a shield and a pair of long curling prows.
        for(int s:SIDES){
            p.rib(3*s,7,0,0,10,0,RED);
            p.rib(3*s,8,0,0,11,0,STRIPPED_ACACIA_LOG);
            p.rib(0,11,0,3*s,14,0,STRIPPED_OAK_WOOD);
            p.post(3*s,14,0,15,GOLD);
            p.post(2*s,13,0,14,GOLD);
            p.rib(3*s,8,0,5*s,10,0,STRIPPED_MANGROVE_LOG);
            p.post(5*s,11,0,12,RED);
            p.across(min(4*s,6*s),12,0,max(4*s,6*s),BRASS);
            p.put(5*s,13,0,GOLD);
            p.put(4*s,11,0,GOLD);
            p.put(5*s,12,1,FIREGLASS);
            p.put(5*s,12,-1,FIREGLASS);
            p.put(3*s,5,0,LIT);
            for(int i=0;i<6;i++){
                int z=i*2-5;
                p.put(3*s,3,z,i%2==0?WOOL.orange():WOOL.white());
                p.put(4*s,3,z,BRASS);
                p.put(3*s,4,z,GOLD);
            }
            for(int t:SIDES){
                p.across(-1,11,t,1,STRIPPED_MANGROVE_WOOD);
                p.post(0,10,t,12,RED);
                p.put(0,11,t,LIT);
            }
        }
    }

    static void fishLine(Stonework p,int end,Block color){
        if(end<29)return;
        int z=end-8;
        for(int x:new int[]{4,7}){
            p.post(x,2,z,6,STRIPPED_SPRUCE_LOG);
            p.put(x,4,z,BRASS);
            p.put(x,7,z,color);
            p.put(x,8,z,LANTERN);
        }
        p.across(4,6,z,7,DARK_OAK_WOOD);
        for(int i=0;i<=3;i++){
            p.put(4+i,6,z+1,i%2==0?color:WOOL.white());
            p.put(4+i,6,z-1,i%2==0?color:WOOL.white());
        }
        p.put(5,7,z,color);
        p.put(5,8,z,color);
        p.put(6,8,z,color);
    }
}
