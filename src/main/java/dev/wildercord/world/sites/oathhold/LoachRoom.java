package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The salvaged iron and the loft figurehead belong to the particular
 * house whose ledger names the Stone Loach. Work in house coordinates.
 * Keep both doors, the two-post stair, larder and trading path clear. */
public final class LoachRoom {
    private LoachRoom(){}
    public static final int X=45,Z=78;
    static final CivicPlan PLAN=new CivicPlan(LoachRoom::draw,true);

    private static void draw(Stonework p){
        // A tiled tide line from the front threshold to the lane behind
        // the kitchen. Flush with the oak so porters can carry a load.
        for(int z=-9;z<=10;z++){
            int phase=Math.floorMod(z,6);
            p.put(0,0,z,phase==3?LIT:phase==0?BRASS:INDIGO);
            for(int s:new int[]{-1,1}){
                p.put(s,0,z,phase==3?BRASS:phase==2 || phase==4?TEAL:INDIGO);
                p.put(2*s,0,z,phase==0?COPPER_ROSE:STRIPPED_DARK_OAK_LOG);
            }
        }
        // A load-bearing rack under the crown beam. The working model
        // fastens to these blocks. Leave open air behind the hauling line.
        p.post(0,3,3,9,AIR);
        p.across(-3,9,3,3,STRIPPED_DARK_OAK_LOG);
        for(int s:new int[]{-1,1}){
            int x=5*s;
            p.lamp(x,9,5,5,false);
            p.put(x,6,5,MINT);
            p.put(x,5,5,BRASS);
            p.put(2*s,9,3,COPPER_ROSE);
            p.put(3*s,9,3,WOOL.orange());
            p.put(3*s,8,3,IRON_CHAIN);
            p.put(3*s,7,3,LANTERN.defaultBlockState().setValue(
                net.minecraft.world.level.block.LanternBlock.HANGING,true));
            p.corbel(x,4,2,SPRUCE_STAIRS,NORTH);
            p.put(x,4,1,LIT);
            p.corbel(s*4,4,1,DARK_OAK_STAIRS,s<0?WEST:EAST);
            p.post(x,1,1,3,STRIPPED_DARK_OAK_LOG);
            p.put(x,3,1,TEAL);
            p.put(x,1,1,COPPER_ROSE);
            p.put(5*s,4,-4,STRIPPED_DARK_OAK_LOG);
        }

        // The iron stand is installed separately at (+7,1,+4). A dark
        // backing, curved copper arch and brass studs frame its outline.
        p.box(5,1,3,8,4,3,INDIGO);
        for(int x:new int[]{5,8}){
            p.post(x,1,3,4,MINT);
            p.put(x,1,3,COPPER_ROSE);
            p.put(x,4,3,BRASS);
        }
        p.put(6,4,3,LIT);
        p.put(7,4,3,LIT);
        p.put(7,0,4,COPPER_ROSE);
        p.put(6,1,4,SMITHING_TABLE);
        p.put(6,2,4,LANTERN);
        p.put(8,1,5,BARREL);
        p.put(8,2,5,ANVIL);
        p.put(3,2,4,LANTERN);
        p.put(3,2,6,FLOWER_POT);
        p.put(3,2,7,AMETHYST_CLUSTER);

        // The salvage counter: vice, copper offcuts and the green glass
        // fishing float. The customer can walk round it from either end.
        for(int x=-6;x<=-4;x++){
            p.put(x,0,6,MINT);
            p.put(x,1,6,x==-5?CARTOGRAPHY_TABLE:STRIPPED_SPRUCE_LOG);
            p.put(x,0,7,TEAL);
        }
        p.put(-6,2,6,GRINDSTONE);
        p.put(-5,2,6,POTTED_FERN);
        p.put(-4,2,6,STAINED_GLASS.cyan());
        p.put(-4,1,5,BARREL);
        p.put(-4,2,5,LANTERN);
        p.stair(-6,1,8,SPRUCE_STAIRS,SOUTH);
        p.stair(-5,1,8,SPRUCE_STAIRS,SOUTH);

        // A repair table with light down the centre of its shelves. The
        // room behind it still leads to the kitchen and rear stock chest.
        for(int side:new int[]{-1,1}){
            int x=side*5;
            for(int i=-1;i<=1;i++){
                p.put(x+i,1,-5,i==0?side==1?SMITHING_TABLE:LOOM:BARREL);
                p.ledge(x+i,3,-5,SPRUCE_SLAB);
            }
            p.put(x+side,2,-5,side==1?STONECUTTER:POTTED_BLUE_ORCHID);
            p.put(x-side,2,-5,LANTERN);
            p.put(x,4,-5,LIT);
            p.stair(x,1,-3,DARK_OAK_STAIRS,SOUTH);
        }
    }
}
