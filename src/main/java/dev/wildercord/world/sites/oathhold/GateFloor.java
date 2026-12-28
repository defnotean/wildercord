package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Gilt sockets in the ribs, marble dwarf walls and a compass set into
 * the floor. All structural details still stand at low render distance. */
final class GateFloor {
    private GateFloor(){}
    static Block colour(GateRoad way){
        return switch(way){
            case SOUTH -> RED_NETHER_BRICKS;
            case WEST -> DYED_TERRACOTTA.orange();
            case EAST -> TEAL;
            case NORTH -> DYED_TERRACOTTA.purple();
        };
    }
    static void place(Stonework p,GateRoad way,boolean outer){
        var g=new GateLivery(way.face,outer);
        var dye=colour(way);
        for(int s:SIDES){
            // Four hangers are set into the first row of voussoirs.
            for(int v:new int[]{-5,5}){
                p.put(s*6,18,v,LIT);
                p.put(s*6,18,v+(v<0?1:-1),GOLD);
            }
            for(int v:new int[]{-7,7}){
                p.put(4*s,20,v,GOLD);
                p.put(5*s,19,v,LIT);
                p.put(2*s,21,v,CHISELED_QUARTZ_BLOCK);
            }
            for(int v=-6;v<=6;v++){
                if(v!=0 && v!=1 && v!=2){
                    p.put(10*s,2,v,LOW);
                    p.put(10*s,3,v,dye);
                    p.put(10*s,4,v,CHISELED_QUARTZ_BLOCK);
                    p.put(10*s,8,v,v%3==0?GOLD:BRASS);
                }
                if(v%3==0 && v!=0){
                    p.put(0,22,v,GOLD);
                    p.put(4*s,20,v,CHISELED_QUARTZ_BLOCK);
                }
            }
            for(int v:new int[]{-5,5}){
                if(v<0 && g.stair())continue;
                int x=9*s;
                p.post(x,0,v,1,BOND);
                p.put(x,2,v,CHISELED_QUARTZ_BLOCK);
                p.put(x,3,v,COMPOSTER);
                p.leaf(x,4,v,AZALEA_LEAVES);
                p.leaf(x,5,v,FLOWERING_AZALEA_LEAVES);
                p.put(x,6,v,LANTERN);
            }
            if(!g.stair()){
                // Tall forked colours face the city. Their beams reach
                // all the way back to the masonry of the flanking tower.
                for(int u:new int[]{11,15}){
                    p.along(u*s,22,-11,-6,DARK_OAK_WOOD);
                    p.put(u*s,22,-11,GOLD);
                }
                p.across(13*s-2,22,-11,13*s+2,STRIPPED_DARK_OAK_WOOD);
                p.put(s*13,22,-11,LIT);
            }
        }
        for(int v=g.stair()?0:-6;v<=6;v++)for(int u=-6;u<=6;u++){
            int x=abs(u),z=abs(v);
            if(x==6)p.put(u,1,v,Math.floorMod(v,4)==0?LIT:BRASS);
            else if(x==5 || x==0)p.put(u,1,v,z%4==0?GOLD:dye);
            else if(x==4)p.put(u,1,v,z%2==0?WHITE:BOND);
            if(g.stair())continue;
            int n=x*x+z*z;
            if(n<=17){
                Block b=n==0?LIT:x==0 || z==0?GOLD:x==z?BRASS:n>=13?GOLD:n>8?BLUE:SKY;
                p.put(u,1,v,b);
            }
        }
    }
}
