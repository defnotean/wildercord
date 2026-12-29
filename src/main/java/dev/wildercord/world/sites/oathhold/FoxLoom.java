package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.NeedleGates.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Work yards facing the cross street. Cloth hung at different
 * stages of completion, from the bare warp to the fox coverlet.
 * The sample fire has a full square of dry pavement for the rug. */
final class FoxLoom {
    static final int FIRE_X=199,FIRE_Z=-14;
    private static final Block INK=WOOL.blue(),DUSK=WOOL.lightBlue(),MARINE=WOOL.cyan(),ORANGE=WOOL.orange();
    private FoxLoom(){}
    static void yards(Stonework p){
        loom(p.facade(FIRE_X,0,-22,SOUTH));
        hearth(p.facade(FIRE_X,0,FIRE_Z,SOUTH));
        for(int z:new int[]{-22,-13})steel(p.facade(212,0,z,WEST),z==-22);
        for(int z:new int[]{-29,-17,-12}){
            pots(p.facade(-195,0,z,EAST),z==-29);
            if(z!=-29)pots(p.facade(-212,0,z,EAST),z==-17);
        }
        // Kept off the long green line, which runs beside the canal.
        herbary(p.facade(-190,0,-24,SOUTH));
        for(int x=206;x<=210;x++)for(int z=-32;z<=-5;z++){
            var b=x==206||x==210?(z%5==0?LIT:COPPER_ROSE):x==208 && z%5==0?GOLD:BOND;
            p.put(x,0,z,b);
            if(x>206 || z>=-22)p.put(-x,0,z,b==COPPER_ROSE?MINT:b);
        }
        bunting(p.facade(208,0,-27,SOUTH),true);
        bunting(p.facade(-208,0,-19,SOUTH),false);
        bunting(p.facade(-208,0,-6,SOUTH),false);
        bunting(p.facade(208,0,-7,SOUTH),true);
    }
    private static void bunting(Stonework p,boolean cloth){
        for(int s:SIDES){
            int u=3*s;
            p.post(u,1,0,9,WOOD);
            p.put(u,1,0,POLISHED_TUFF_WALL);
            p.put(u,2,0,cloth?COPPER:MINT);
            p.put(u,7,0,GOLD);
            p.put(u,10,0,LANTERN);
            p.along(u,7,-1,1,PINE);
            for(int v:SIDES){
                p.corbel(u,6,v,SPRUCE_STAIRS,v>0?NORTH:SOUTH);
                p.lamp(u,5,v,2,!cloth);
            }
        }
        for(int i=-2;i<=2;i++){
            int y=abs(i)==2?9:8;
            p.put(i,y,0,i==0?GOLD:PINE);
            if(i%2==0){
                p.put(i,y-1,0,i==0?LIT:cloth?IRIS:LEAF);
                p.put(i,y-2,0,cloth?PINK:FLAX);
            }
        }
        for(int s:SIDES)p.put(s*3,9,0,GOLD);
    }

    private static void loom(Stonework p){
        p.box(-6,0,-1,6,0,2,PINE);
        for(int s:SIDES){
            int u=s*6;
            p.post(u,1,0,17,WOOD);
            p.post(u,1,1,3,LOW);
            p.rib(u,2,2,u,5,0,PINE);
            p.along(u,3,-1,1,COPPER_ROSE);
            p.along(u,9,-1,1,TEAL);
            p.put(u,14,0,BRASS);
            p.put(u,18,0,LIT);
            p.put(u,19,0,GOLD);
            p.lamp(u,8,1,2,false);
            p.put(u,15,1,COPPER);
        }
        p.across(-6,15,0,6,WOOD);
        p.across(-6,16,0,6,COPPER_ROSE);
        p.across(-6,2,0,6,WOOD);
        for(int i=-5;i<=5;i++){
            p.put(i,14,0,i%2==0?MILK:GOLD);
            p.put(i,1,0,abs(i)==5?LOOM:i%2==0?SPRUCE_FENCE:DARK_OAK_PLANKS);
            if(i%2!=0)p.put(i,3,0,FLAX);
        }
        Block[] wool={INDIGO,INK,DUSK,MARINE,GOLD,LIT,MILK,CORAL,ORANGE,NIGHT};
        // Vixen curled around a fallen star. The needle is still in the cloth.
        p.panel(-5,13,0,wool,
            "44444444444",
            "43001110534",
            "47700164014",
            "47870888074",
            "40788888774",
            "40898898704",
            "40668666704",
            "47769667874",
            "47876788664",
            "43778886634",
            "44444444444");
        p.post(5,5,1,10,IRON_BLOCK);
        p.rib(5,10,1,4,11,1,WHITE);
        p.put(4,12,1,WHITE);
        p.put(5,12,1,WHITE);
        p.put(5,11,1,CORAL);
        p.rib(5,10,2,4,7,2,CORAL);
        p.rib(4,7,2,4,2,3,CORAL);
        for(int s:SIDES){
            p.put(5*s,2,1,LOOM);
            p.put(5*s,1,1,STRIPPED_SPRUCE_LOG);
            p.put(4*s,1,1,PINE);
            p.put(5*s,1,2,SPRUCE_STAIRS);
        }
    }

    private static void hearth(Stonework p){
        for(int u=-6;u<=6;u++)for(int v=-6;v<=6;v++){
            int r=max(abs(u),abs(v)),d=abs(u)+abs(v);
            if(d>9)continue;
            var b=r==6?BOND:r==5?INDIGO:r==4?COPPER_ROSE:SMOOTH_SANDSTONE;
            if(d==8)b=r==4?GOLD:LIT;
            if(d==9)b=MINT;
            if(r==0)b=CHISELED_COPPER.waxed().unaffected();
            p.put(u,0,v,b);
        }
        p.put(0,1,0,CAMPFIRE);
        // Two padded seats face the sample from opposite sides.
        for(int s:SIDES){
            int a=s*5;
            for(int i=-2;i<=2;i++){
                p.put(a,1,i,SPRUCE_PLANKS);
                if(abs(i)<2)p.put(a,2,i,i==0?CARPET.yellow():CARPET.red());
                p.stair(s*6,2,i,DARK_OAK_STAIRS,s<0?WEST:EAST);
                p.put(s*6,1,i,WOOD);
                if(abs(i)==2){
                    p.post(s*6,2,i,3,WOOD);
                    p.put(s*6,4,i,LANTERN);
                }
            }
            p.stair(a,1,3,SPRUCE_STAIRS,NORTH);
        }
        for(int a:new int[]{-6,6}){
            // Stack the samples on the old back rail. The next row
            // belongs to the full east-west processional walk (z=-9).
            int v=4;
            p.put(a,1,v,LOOM);
            p.put(a,2,v,IRIS);
            p.put(a,3,v,FLAX);
            p.put(a,4,v,PINE);
            p.put(a,5,v,LANTERN);
        }
    }

    private static void steel(Stonework p,boolean done){
        // The second rack is still on the warp.
        for(int a:SIDES){
            p.post(3*a,1,0,8,PINE);
            p.put(3*a,1,0,MINT);
            p.put(3*a,7,0,GOLD);
            p.put(3*a,9,0,LANTERN);
            p.put(a,1,0,LOOM);
            p.along(3*a,1,-1,1,TEAL);
        }
        p.across(-3,6,0,3,WOOD);
        p.across(-2,2,0,2,COPPER);
        for(int i=-2;i<=2;i++){
            p.put(i,1,0,i%2==0?BARREL:LOOM);
            for(int v=3;v<=5;v++)
                p.put(i,v,0,done?abs(i)+abs(v-4)==1?LIT:abs(i)==2?MARINE:INK:i%2==0?BIRCH_FENCE:AIR);
        }
        p.put(0,4,0,done?CORAL:MILK);
        p.ledge(0,1,1,DARK_OAK_SLAB);
        p.put(0,2,1,done?POTTED_RED_TULIP:FLOWER_POT);
    }
    private static void pots(Stonework p,boolean green){
        for(int i=-1;i<=1;i++){
            p.put(i,1,0,green?MUD_BRICKS:TUFF_BRICKS);
            if(i==0)p.put(i,2,0,green?POTTED_FERN:LANTERN);
            else p.leaf(i,2,0,i<0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
        }
        p.put(-1,3,0,POTTED_ALLIUM);
    }
    private static void herbary(Stonework p){
        for(int x=-4;x<=4;x++)for(int z=-4;z<=7;z++){
            int w=min(4-abs(x),min(z+4,7-z));
            p.put(x,0,z,w==0?MID:w==1?(x+z)%2==0?MINT:TEAL:PALE);
        }
        for(int s:SIDES){
            for(int j:new int[]{-1,5}){
                p.along(s*3,1,j-1,j+1,OAK_PLANKS);
                p.put(s*3,2,j,s<0?POTTED_FERN:POTTED_BLUE_ORCHID);
                p.put(s*3,2,j-1,COMPOSTER);
                p.put(s*3,2,j+1,LANTERN);
                p.put(s*3,1,j+2,TUFF_BRICKS);
            }
            p.post(s*3,1,3,7,WOOD);
            p.put(s*3,1,3,COPPER_ROSE);
            p.put(s*3,6,3,GOLD);
            p.put(s*3,8,3,LANTERN);
            p.corbel(s*2,6,3,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.lamp(s*2,5,3,1,false);
        }
        p.across(-3,7,3,3,PINE);
        p.across(-1,7,3,1,MINT);
        p.put(0,8,3,LIT);
        p.put(0,9,3,LEAF);
        p.across(-1,1,3,1,SPRUCE_PLANKS);
        p.put(0,1,3,WATER_CAULDRON);
        p.put(1,2,3,BREWING_STAND);
        p.put(-1,2,3,POTTED_OXEYE_DAISY);
        for(int i=-1;i<=1;i++){
            p.put(i,6,3,i==0?LIT:LEAF);
            if(i==0)p.put(i,5,3,FLAX);
            else p.leaf(i,5,3,FLOWERING_AZALEA_LEAVES);
        }
    }
}
