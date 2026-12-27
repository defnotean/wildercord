package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.TideLanding.*;

/** A foundry with a double chimney and a counterweighted sheer
 * above the last landing. The chain, spool and bell run in the slot
 * between the two trusses of the jib. */
final class ChainHouse {
    private ChainHouse(){}
    static final Block RED=RED_NETHER_BRICKS,SMOKE=POLISHED_BLACKSTONE_BRICKS;
    static void forge(Stonework p){
        for(int i:SIDES){
            int x=i*11;
            p.box(x,2,-6,x,9,4,BRICKS);
            p.box(x,2,-2,x,6,2,AIR);
            p.box(x,7,-1,x,7,1,AIR);
            p.post(x,2,-7,12,WOOD);
            p.post(x,2,5,12,WOOD);
            p.rib(x,9,-7,i*8,12,-7,STRUT);
            p.rib(x,9,5,i*8,12,5,STRUT);
            p.post(i*5,2,4,13,WOOD);
            p.post(i*5,2,-6,14,WOOD);
            p.rib(i*5,8,4,i*2,11,4,STRUT);
            p.rib(i*5,8,4,i*8,11,4,STRUT);
            p.rib(i*5,9,4,i*5,12,7,STRUT);
            p.put(i*5,6,4,GOLD);
            p.lamp(i*5,11,7,4,false);
            p.along(i*5,13,-8,7,COPPER);
            p.along(x,12,-8,7,WOOD);
            for(int v:new int[]{3,-6}){
                p.post(x,2,v,9,SMOKE);
                p.put(x,3,v,COPPER);
            }
            p.box(i*8-1,2,-6,i*8+1,3,-4,LOW);
            p.box(i*8-1,4,-6,i*8+1,4,-5,BRICKS);
            p.put(i*8,4,-4,LIT);
            p.put(i*8,5,-4,IRON_BARS);
            p.put(i*8,5,-5,SHROOMLIGHT);
            p.put(i*8,6,-4,SMOKE);
            p.put(i*8,2,-4,BLAST_FURNACE);
            p.box(i*8-1,6,-7,i*8+1,i<0?25:22,-5,BRICKS);
            int h=i<0?26:23;
            for(int y:new int[]{9,14,h-4,h-1,h}){
                p.frame(i*8-1,y,-7,i*8+1,-5,y==h?BRASS:SMOKE);
            }
            p.put(i*8,h,-6,BLACKSTONE);
            p.put(i*8,2,4,SMITHING_TABLE);
            p.put(i*8-1,2,4,WOOD);
            p.put(i*8-1,3,4,LANTERN);
            p.put(i*8+1,2,4,ANVIL);
        }
        p.box(-10,2,-7,10,11,-7,BRICKS);
        p.across(-11,10,4,11,WOOD);
        p.across(-12,11,5,12,RED);
        p.across(-11,12,6,11,COPPER);
        for(int x:new int[]{-5,0,5}){
            p.along(x,11,-6,4,WOOD);
            p.lamp(x,10,0,3,false);
        }
        p.box(-3,2,-6,3,2,-4,STRUT);
        p.put(-2,3,-5,GRINDSTONE);
        p.put(-1,3,-5,ANVIL);
        p.put(2,3,-4,LANTERN);
        p.put(3,3,-5,IRON_BLOCK);
        for(int i:SIDES){
            p.post(i*3,2,3,8,IRON_CHAIN);
            p.put(i*3,2,3,SMOKE);
            p.put(i*3,3,3,GOLD);
            p.rib(i*3,9,3,i*3,10,4,WOOD);
            p.put(i*3,1,0,LIT);
            p.put(i*2,2,4,WATER_CAULDRON);
        }
        // Sleeved roofs at right angles. Keep the top of each stack open.
        pitch(p.facade(0,0,-1,EAST),0,11,12,-12,8,5,RED,SMOKE);
        pitch(p,0,13,7,-3,7,8,COPPER,RED);
        for(int x=-6;x<=6;x++)p.post(x,12,5,20-abs(x),BRICKS);
        ring(p,0,15,6,4,SMOKE);
        ring(p,0,15,7,3,GOLD);
        p.put(0,15,6,LIT);
        for(int i:SIDES){
            p.put(i,15,6,FIREGLASS);
            p.put(0,15+i,6,HONEY);
            int x=i*8;
            p.box(x-1,11,-7,x+1,17,-5,BRICKS);
            p.frame(x-1,16,-7,x+1,-5,SMOKE);
        }
    }
    static void derrick(Stonework p){
        for(int i:SIDES){
            int foot=i*7;
            for(int v:new int[]{-6,5}){
                p.box(foot-1,2,v-1,foot+1,3,v+1,LOW);
                p.post(foot,4,v,24,WOOD);
                p.post(foot+i,4,v,14,STRUT);
                p.put(foot,7,v,COPPER);
                p.put(foot,15,v,GOLD);
                p.put(foot,21,v,COPPER);
                p.rib(foot,7,v,i*3,11,v,STRUT);
                p.rib(foot,16,v,i*3,20,v,STRUT);
                p.rib(foot,21,v,i*2,30,0,WOOD);
            }
            p.along(foot,11,-7,6,WOOD);
            p.along(foot,17,-7,6,WOOD);
            p.along(foot,23,-7,7,GOLD);
            p.rib(foot,5,-6,foot,10,-1,STRUT);
            p.rib(foot,6,5,foot,11,0,STRUT);
            p.lamp(foot,22,7,5,false);
            p.post(i*10,2,2,3,SMOKE);
            p.put(i*10,4,2,LANTERN);
            p.box(i*3-1,2,-6,i*3+1,2,-4,BARREL);
            p.put(i*3,3,-5,i==1?GRINDSTONE:LANTERN);
            p.put(i*4,2,3,CAULDRON);
            p.put(i*4,2,4,SMITHING_TABLE);
            p.put(i*4,3,4,LANTERN);
        }
        for(int v:new int[]{-6,5}){
            p.across(-7,11,v,7,WOOD);
            p.across(-7,19,v,7,WOOD);
            p.across(-7,24,v,7,RED);
        }
        p.box(-7,12,-6,7,12,5,DECK);
        p.frame(-7,13,-6,7,5,BALUSTER);
        for(int u:new int[]{-4,0,4})p.lamp(u,11,5,4,false);
        p.box(-7,20,-7,7,20,6,WOOD);
        p.box(-5,21,-6,5,23,-3,RED);
        p.box(-3,22,-6,3,22,-3,FIREGLASS);
        p.box(-2,21,-5,2,21,-4,LIT);
        p.box(-5,24,-8,5,24,6,WOOD);
        p.put(0,24,0,SEA_LANTERN);
        for(int i:SIDES){
            p.post(i*2,24,0,34,WOOD);
            p.post(i*2,30,0,32,BRASS);
            p.along(i*2,21,-9,29,WOOD);
            p.along(i*2,25,-9,28,COPPER);
            p.rib(i*2,16,5,i*2,21,13,STRUT);
            for(int z=-9;z<27;z+=4){
                p.rib(i*2,(z+9)%8==0?21:25,z,i*2,(z+9)%8==0?25:21,z+4,STRUT);
                p.put(i*2,21,z,BRASS);
            }
            for(int v:new int[]{-8,14,26}){
                p.rib(i*2,34,0,i*2,25,v,SMOKE);
                p.put(i*2,25,v,GOLD);
                p.put(i*2,34,0,GOLD);
            }
            p.box(i*2-1,14,-9,i*2+1,18,-7,LOW);
            p.box(i*2-1,14,-9,i*2+1,14,-7,SMOKE);
            p.post(i*2,18,-8,21,IRON_CHAIN);
            p.put(i*2,19,-8,GOLD);
        }
        p.across(-2,34,0,2,WOOD);
        p.across(-2,21,27,2,BRASS);
        p.across(-2,25,27,2,GOLD);
        p.lamp(-2,20,29,2,false);
        p.lamp(2,20,29,2,false);
        mast(p,0,35,0,4,false);
    }
}
