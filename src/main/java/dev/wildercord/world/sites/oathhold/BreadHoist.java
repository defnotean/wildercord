package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FirstBellHouse.POST;
import static dev.wildercord.world.sites.oathhold.FirstBellHouse.BEAM;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Two bakery windows and their lifting gear. Three rows of high
 * pennants, the great knot and the moving loads hang from the crossarms.
 * The north and south ways between the two walls stay six blocks wide. */
final class BreadHoist {
    private BreadHoist(){}
    static final Block COLOR=WOOL.orange(), TILE=DYED_TERRACOTTA.red();
    static final Block FLAG=CHISELED_COPPER.waxed().exposed();
    static final CivicPlan LANE=new CivicPlan(BreadHoist::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(571,-284,582,-264))return;
        LANE.place(c);
        c.lecternBook(581,1,-267,WEST,"The Cost of a Knot","Jo Butter",List.of(
            "Twelve rolls up to the guild. Four to the watch. Two with a little salt for the woman standing on her head at the end of the street.",
            "One for a dog on the morning run. One for a dog on the way back. When the little one puts both ears up, count your rolls.",
            "I counted again. Two rolls had arrived at the watch with little teeth marks in them. She'd carried them up the steps one at a time."));
    }
    private static void build(Stonework p){
        for(int z=-284;z<=-264;z++){
            int j=z+284;
            if(j>1 && j<19){
                p.put(581,0,z,SPRUCE_PLANKS);
                p.put(580,0,z,BEAM);
                p.put(579,0,z,COPPER_ROSE);
                if(j%4==1)p.put(579,0,z,BOND);
            }
            if(j<2 || j>18)continue;
            p.put(582,5,z,POST);
            p.put(582,6,z,BEAM);
            p.put(582,7,z,j%7==0?GOLD:SPRUCE_SLAB);
            if(j%3!=0)p.leaf(582,7,z,j%3==2?FLOWERING_AZALEA_LEAVES:OAK_LEAVES);
            if(j%5==0)p.leaf(581,7,z,AZALEA_LEAVES);
            // Two separate awnings leave the hoist in the open.
            if(j>8 && j<12)continue;
            var cloth=(j&1)==0?COLOR:WOOL.white();
            p.put(581,5,z,cloth);
            p.put(580,5,z,cloth);
            p.put(579,4,z,cloth);
            p.ledge(578,4,z,(j&1)==0?CUT_RED_SANDSTONE_SLAB:SMOOTH_SANDSTONE_SLAB);
        }
        for(int z:new int[]{-282,-276,-272,-266}){
            p.post(582,1,z,6,POST);
            p.put(582,1,z,CHISELED_STONE_BRICKS);
            p.put(582,4,z,COPPER);
            p.post(580,1,z,4,BEAM);
            p.put(580,1,z,BARREL);
            p.put(580,2,z,SPRUCE_FENCE);
            p.put(580,3,z,SPRUCE_FENCE);
            p.put(580,4,z,GOLD);
            p.lamp(581,5,z,1,false);
        }
        for(int z:new int[]{-279,-269}){
            p.along(580,1,z-1,z+1,BEAM);
            p.put(580,1,z,FLAG);
            p.along(582,1,z-1,z+1,BARREL);
            p.along(582,3,z-1,z+1,SPRUCE_SLAB);
            p.put(582,4,z,PEARLESCENT_FROGLIGHT);
            p.put(572,1,z,COMPOSTER);
        }
        for(int z:new int[]{-281,-274,-266}){
            p.post(571,1,z,9,POST);
            p.put(571,1,z,CHISELED_STONE_BRICKS);
            p.put(571,2,z,BRASS);
            p.put(571,7,z,BEAM);
            p.put(571,9,z,COPPER);
            p.put(572,4,z,BEAM);
            p.put(572,5,z,BEAM);
            p.put(573,5,z,COPPER);
            p.lamp(573,5,z,2,false);
            p.post(582,6,z,9,POST);
            p.put(582,8,z,GOLD);
            p.put(582,9,z,COPPER);
            p.across(572,8,z,z==-281?577:573,BEAM);
            p.corbel(572,7,z,SPRUCE_STAIRS,WEST);
            p.across(580,8,z,581,BEAM);
            p.corbel(581,7,z,DARK_OAK_STAIRS,EAST);
            for(int x:new int[]{573,580})p.put(x,8,z,GOLD);
        }
        p.put(577,8,-281,FLAG);
        p.put(576,8,-281,POST);
        p.put(581,8,-274,FLAG);
        for(int z:new int[]{-282,-275,-268}){
            p.put(571,1,z,BARREL);
            p.leaf(571,2,z,FLOWERING_AZALEA_LEAVES);
            p.put(572,1,z,OAK_SLAB);
        }
        p.put(582,1,-274,BARREL);
        p.put(582,2,-274,SMOKER);
        p.put(582,3,-274,BRICKS);
        p.post(582,4,-274,6,BRICK_WALL);
    }
}
