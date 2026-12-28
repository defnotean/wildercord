package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Two instrument makers' yards against the north curtain. A strip of
 * brass turns from each public passage to the bench. No work on the
 * curtain, the two stair mouths or the bank of the inner canal. */
final class BellCourt {
    private BellCourt(){}
    static void yards(Stonework world,int side){
        var p=world.facade(side*22,0,-215+128,SOUTH);
        boolean fire=side<0;
        Block tile=fire?COPPER_ROSE:TEAL,glass=fire?FIREGLASS:WATERGLASS;
        Block rim=fire?RED_NETHER_BRICKS:INDIGO;
        for(int x=188;x<=213;x++)for(int z=-219;z<=-210;z++){
            int v=z+215;
            int u=x-206;
            int border=abs(u)+abs(v-1);
            Block b=abs(u)<=6 && v<2?u%2==0?POLISHED_GRANITE:MUD_BRICKS:
                v==3 && u>=-9 && u<=0 || u==-9 && v>3?BRASS:
                v==2 || v==4?abs(u)%4==0?rim:BOND:
                border%7==2?PALE:ASHLAR;
            p.put(u*side,0,v,b);
        }
        for(int x=-5;x<=5;x++){
            int i=abs(x);
            p.post(x,1,-3,6,i==0 || i==5?STRIPPED_DARK_OAK_LOG:rim);
            p.put(x,1,-3,LOW);
            if(i==2 || i==3){
                p.post(x,2,-3,4,glass);
                p.post(x,2,-4,4,LIT);
            }
            p.box(x,6,-2,x,6,1,DARK_OAK_PLANKS);
            p.post(x,7,1,7+(5-i)/2,i==0?GOLD:i%2==0?rim:BRASS);
            p.along(x,7+(6-i)/2,-3,1,rim);
        }
        // Front gable and crossbeam. Keep the chain already hanging
        // from the city wall clear of the back edge of the roof.
        pitch(p,0,8,2,-3,6,4,tile,rim);
        for(int s:SIDES){
            for(int z:new int[]{-2,1}){
                p.post(s*5,1,z,6,STRIPPED_DARK_OAK_LOG);
                p.put(s*5,1,z,CHISELED_TUFF_BRICKS);
                p.put(s*5,5,z,GOLD);
                p.corbel(s*4,5,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
            }
            // Two doorways between the corner piers. The full row
            // of joinery in front is a counter, not a way in.
            p.box(s*5,1,-1,s*5,3,0,AIR);
            p.along(s*5,4,-1,0,BRASS);
            p.along(s*5,5,-1,0,DARK_OAK_WOOD);
            p.lamp(s*5,4,0,1,false);
            p.put(s*4,1,-2,BARREL);
            p.put(s*4,2,-2,LANTERN);
            p.put(s*3,1,-2,s<0?CARTOGRAPHY_TABLE:SMITHING_TABLE);
            p.put(s*4,1,1,CHISELED_QUARTZ_BLOCK);
            p.lamp(s*4,5,2,1,false);
            p.post(6*s,1,1,2,tile);
            p.put(6*s,3,1,GRINDSTONE);
            p.put(6*s,1,2,BARREL);
            p.put(6*s,2,2,FLOWER_POT);
            p.put(3*s,1,1,STRIPPED_DARK_OAK_LOG);
        }
        p.across(-5,6,2,5,STRIPPED_SPRUCE_WOOD);
        p.across(-3,5,1,3,DARK_OAK_LOG);
        p.across(-5,6,-3,5,DARK_OAK_LOG);
        p.across(-2,1,1,2,STRIPPED_SPRUCE_LOG);
        p.put(0,1,1,CHISELED_QUARTZ_BLOCK);
        p.put(0,5,1,GOLD);
        p.post(0,1,-2,2,STRIPPED_OAK_LOG);
        p.put(0,3,-2,LIT);
        p.put(0,4,-2,rim);
        p.put(0,5,-2,QUARTZ_PILLAR);
        p.put(0,6,-2,GOLD);
        for(int s:SIDES){
            p.put(s,1,-2,BARREL);
            p.put(s*2,1,-2,DARK_OAK_PLANKS);
        }
    }

    // The walk runs alongside the west parapet. Leave two complete
    // lanes for pedestrians between each alcove and the open arcade.
    static void walk(Stonework plan){
        int which=0;
        for(int z:BellHouse.WALK){
            var p=plan.facade(-183,0,z,EAST);
            Block cloth=switch(which++){
                case 0 -> BLUE;
                case 1 -> RED_NETHER_BRICKS;
                case 2 -> TEAL;
                case 3 -> DYED_TERRACOTTA.purple();
                default -> BRASS;
            };
            p.across(-4,0,0,4,PALE);
            p.across(-4,0,1,4,BOND);
            p.across(-3,1,0,3,STRIPPED_SPRUCE_WOOD);
            p.across(-2,2,0,2,cloth);
            p.put(0,2,0,CHISELED_QUARTZ_BLOCK);
            for(int s:SIDES){
                p.post(3*s,1,0,5,DARK_OAK_LOG);
                p.put(3*s,4,0,GOLD);
                p.corbel(3*s,4,1,DARK_OAK_STAIRS,NORTH);
                p.stair(3*s,1,1,DARK_OAK_STAIRS,NORTH);
                p.put(4*s,1,0,COMPOSTER);
                p.leaf(4*s,2,0,AZALEA_LEAVES);
                p.leaf(4*s,3,0,FLOWERING_AZALEA_LEAVES);
                p.lamp(3*s,4,2,1,false);
            }
            p.box(-3,5,-1,3,5,0,cloth);
            p.across(-3,5,1,3,BRASS);
            p.across(-3,5,2,3,cloth);
            p.across(-2,6,-1,2,cloth);
            p.across(-2,6,0,2,STRIPPED_SPRUCE_WOOD);
            p.put(0,6,0,GOLD);
            p.put(0,7,0,LANTERN);
            for(int x=-2;x<=2;x++)p.ledge(x,1,1,SPRUCE_SLAB);
        }
    }
}
