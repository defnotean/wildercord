package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.BellAttachType;

import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The open bay opposite each pair of remounts. Facing out of the
 * yard, +z points across the cart track to the horses. The walking
 * surface is shared by both entrances, including the old flower bed.
 * All differences are keyed by side and turn, like Garrison's cache. */
public final class WateringYard {
    private WateringYard(){}

    public enum Trade { OATS, SHOE, LINEN, SAIL }
    public record Sign(int x,int z,Direction face,Trade trade) {}
    public static final int RING=GateRoad.OUTER-37,HEIGHT=8;
    public static final List<Sign> SIGNS=signs();

    private static Trade trade(WallCourt q){
        return switch(q.side()){
            case SOUTH -> Trade.OATS;
            case WEST -> Trade.SHOE;
            case NORTH -> Trade.LINEN;
            case EAST -> Trade.SAIL;
        };
    }

    private static List<Sign> signs(){
        var signs=new ArrayList<Sign>();
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.STABLE){
            for(int d:new int[]{-1,1}){
                int v=37-6*d;
                var face=q.side().face;
                signs.add(new Sign(q.x(10,v),q.z(10,v),d>0?face:face.getOpposite(),trade(q)));
            }
        }
        return List.copyOf(signs);
    }

    // All three blocks are in the same column. Older courts have
    // open sky above the troughs, so they receive no suspended sign.
    public static boolean intact(Level level,BlockPos p){
        return level.hasChunkAt(p) && level.getBlockState(p).is(PEARL)
            && level.getBlockState(p.above(2)).is(GOLD) && level.getBlockState(p.below(2)).is(LIT);
    }

    static void draw(Stonework a,WallCourt q){
        Block cloth=Garrison.color(q.turn());
        Block metal=switch(q.side()){
            case SOUTH -> COPPER;
            case WEST -> BRASS;
            case NORTH -> MINT;
            case EAST -> TEAL;
        };
        paving(a,metal);
        troughs(a,metal,cloth,q.turn());
        frame(a,metal,cloth);
        switch(trade(q)){
            case OATS -> grain(a,cloth);
            case SHOE -> farrier(a,cloth);
            case LINEN -> linen(a,cloth);
            case SAIL -> ropes(a,cloth);
        }
        crest(a,metal);
    }

    private static void paving(Stonework a,Block metal){
        for(int x=-6;x<=6;x++)for(int z=-5;z<=5;z++){
            int r=Math.abs(x);
            Block tile=r>=5?LOW:r>=3?SPRUCE_PLANKS:r==2?PALE:r==0?ANDESITE:SMOOTH_STONE;
            if(Math.abs(z)==5 && r>=3)tile=CHISELED_STONE_BRICKS;
            if(r==2 && z%4==0)tile=metal;
            if(r==2 && Math.abs(z)==5)tile=LIT;
            if(r==0 && z%3==0)tile=TUFF_BRICKS;
            a.put(x,0,z,tile);
        }
        // The planters on either side still mark a slow crossing. Open
        // only the five central tiles, leaving the lit end stones intact.
        a.box(-2,1,7,2,1,7,AIR);
        for(int s:SIDES)for(int x=-2;x<=2;x++){
            a.along(x,0,Math.min(6*s,7*s),Math.max(6*s,7*s),
                Math.abs(x)==2?metal:x==0?ANDESITE:SMOOTH_STONE);
        }
    }

    private static void troughs(Stonework a,Block metal,Block cloth,int turn){
        for(int s:SIDES){
            // Four real bucketfuls on the ground, with a pump and a
            // splash board behind them. Every lip is reachable on foot.
            for(int z=0;z<=1;z++){
                a.put(s*3,1,z,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
                a.put(s*4,1,z,STRIPPED_OAK_LOG);
                a.put(s*4,2,z,metal);
            }
            a.post(s*5,1,0,5,TIMBER);
            a.put(s*5,2,0,CHISELED_STONE_BRICKS);
            a.put(s*5,4,0,GOLD);
            a.put(s*4,3,0,metal);
            a.corbel(s*3,3,0,POLISHED_BLACKSTONE_STAIRS,s<0?WEST:EAST);
            a.put(s*5,1,1,BARREL);
            a.put(s*5,2,1,LANTERN);
        }

        // Horses wait at the near rail. The seats face the horses and
        // have unoccupied landing tiles in front of all three places.
        a.along(-3,1,3,4,SPRUCE_FENCE);
        a.box(-5,1,2,-4,1,3,HAY_BLOCK);
        a.put(-5,2,3,HAY_BLOCK);
        a.put(-4,2,3,cloth);
        a.put(-4,1,4,BARREL);
        for(int z=2;z<=4;z++){
            a.stair(3,1,z,SPRUCE_STAIRS,EAST);
            a.put(4,1,z,SPRUCE_PLANKS);
            a.put(4,2,z,z==2+turn?cloth:WOOL.white());
        }
        a.put(5,1,2,BARREL);
        a.put(5,2,2,POTTED_FERN);
        a.put(5,1,3,STRIPPED_OAK_LOG);

        // Both stands are alongside the exit. The side passage between
        // them and the drinking bays lets a groom pass a tied mount.
        for(int s:SIDES){
            a.across(s<0?-5:3,1,-3,s<0?-3:5,BARREL);
            a.put(s*5,2,-3,LANTERN);
            a.put(s*4,2,-3,cloth);
        }
        a.put(3,1,-3,CRAFTING_TABLE);
    }

    private static void frame(Stonework a,Block metal,Block cloth){
        for(int s:SIDES){
            int x=5*s;
            a.along(x,6,-5,5,TIMBER);
            for(int d:SIDES){
                int z=4*d;
                a.post(x,1,z,6,TIMBER);
                a.put(x,1,z,CHISELED_STONE_BRICKS);
                a.put(x,2,z,LOW);
                a.put(x,5,z,metal);
                a.corbel(x-s,5,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
                a.corbel(x,5,z-d,DARK_OAK_STAIRS,d<0?NORTH:SOUTH);
                a.put(x,5,z+d,cloth);
                a.put(x,4,z+d,WOOL.white());
                a.put(x,3,z+d,cloth);
                a.put(x,2,z+d,GOLD);
                a.lamp(x-s,5,z+d,2,false);
            }
        }
        for(int d:SIDES){
            a.across(-6,6,d*4,6,TIMBER);
            a.across(-6,6,d*5,6,BEAM);
            for(int x:new int[]{-5,-3,3,5})a.put(x,6,d*5,metal);
            for(int x:new int[]{-6,6})a.put(x,6,d*5,CHISELED_POLISHED_BLACKSTONE);
        }
        a.across(-5,6,0,5,TIMBER);
        for(int s:SIDES){
            a.corbel(s*4,5,0,DARK_OAK_STAIRS,s<0?WEST:EAST);
            a.put(s*4,4,0,IRON_CHAIN);
        }
    }

    /** A blue enamel drop on both pediments. It can be read from
     * ground level beneath the larger shoe hanging across the road. */
    private static void crest(Stonework a,Block metal){
        Block[] ink={TIMBER,metal,GOLD,PEARL,LIT,AZURE,BLUE};
        for(int d:SIDES){
            a.panel(-2,10,5*d,ink,
                "  0  ",
                " 010 ",
                "01310",
                "01510",
                "01210");
            a.panel(-2,10,6*d,ink,
                "  2  ",
                " 151 ",
                "15351",
                "16561",
                " 141 ");
            for(int s:SIDES)a.put(s*2,6,6*d,metal);
        }
    }

    /** The Clock Road stops have the two pitches and ventilated
     * lantern of a grain loft. Sacks and the hot mash face the rider. */
    private static void grain(Stonework a,Block cloth){
        a.put(-3,1,-3,SMOKER.defaultBlockState().setValue(AbstractFurnaceBlock.FACING,SOUTH));
        a.box(-5,1,-4,-3,1,-4,HAY_BLOCK);
        a.across(-4,2,-4,-3,HAY_BLOCK);
        a.put(-4,3,-4,HAY_BLOCK);
        a.put(-3,2,-4,GRINDSTONE);
        a.put(-5,1,-2,COMPOSTER);
        a.put(5,1,-2,MELON);
        a.put(4,1,-4,HAY_BLOCK);
        a.put(4,2,-4,PUMPKIN);
        for(int x=-6;x<=6;x++){
            int r=Math.abs(x);
            int crown=11-(r<4?r/2:r-2);
            for(int z=-5;z<=5;z++){
                Block skin=Math.abs(z)==5?COPPER_ROSE:r==4?COPPER:r==1?BRICKS:DYED_TERRACOTTA.red();
                a.put(x,crown-1,z,Math.abs(z)==5?TIMBER:BRICKS);
                a.put(x,crown,z,skin);
                if(r==6)a.stair(x,crown,z,BRICK_STAIRS,x<0?EAST:WEST);
            }
        }
        for(int s:SIDES){
            a.along(s*2,11,-3,3,BEAM);
            for(int z=-3;z<=3;z++){
                a.put(s*2,12,z,z==0?LIT:z%3==0?TIMBER:HONEY);
                a.stair(s*2,13,z,BRICK_STAIRS,s<0?EAST:WEST);
                a.put(s,13,z,COPPER);
            }
            a.put(0,12,s*3,cloth);
            a.put(0,13,s*3,GOLD);
            a.put(0,14,s*3,LANTERN);
        }
        a.along(0,13,-2,2,COPPER_ROSE);
    }

    /** A stepped forge roof with the stack sitting directly on the
     * smith's bench. A raised stone cowl keeps the working side dry. */
    private static void farrier(Stonework a,Block cloth){
        a.put(-3,1,-3,ANVIL);
        a.put(-4,1,-3,BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING,SOUTH));
        a.put(-4,2,-3,CHISELED_POLISHED_BLACKSTONE);
        a.put(4,1,-3,SMITHING_TABLE);
        a.put(4,2,-3,GRINDSTONE);
        a.put(3,1,-4,CAULDRON);
        a.put(4,1,-4,CHISELED_STONE_BRICKS);
        for(int x=-6;x<=6;x++){
            int r=Math.abs(x);
            for(int z=-5;z<=5;z++){
                int h=7+Math.min(3,Math.min(6-r,(5-Math.abs(z))+1));
                a.put(x,h-1,z,NIGHT);
                a.put(x,h,z,r==4 || Math.abs(z)==3?COPPER_ROSE:DARK);
                if(r==6)a.stair(x,h,z,DEEPSLATE_TILE_STAIRS,x<0?EAST:WEST);
            }
        }
        for(int z=-4;z<=3;z+=7){
            a.post(4,7,z,10,TIMBER);
            a.across(3,10,z,5,BEAM);
            a.put(4,11,z,cloth);
            a.put(4,12,z,LANTERN);
        }
        a.box(-5,1,-4,-3,5,-4,NIGHT);
        a.put(-4,2,-4,LIT);
        a.put(-4,3,-3,IRON_BARS);
        a.put(-4,4,-3,FIREGLASS);
        a.box(-5,5,-4,-3,12,-3,DEEPSLATE_BRICKS);
        for(int h:new int[]{6,10,12})a.box(-5,h,-4,-3,h,-3,h==10?BRICKS:CHISELED_STONE_BRICKS);
        a.post(-4,13,-4,14,COBBLED_DEEPSLATE_WALL);
        a.post(-4,13,-3,14,COBBLED_DEEPSLATE_WALL);
        a.box(-5,15,-4,-3,15,-3,DEEPSLATE_TILE_SLAB);
    }

    /** The Abbey Road roof lets daylight through on both sides
     * of the bell. A spare loom dries linen in sight of the wash. */
    private static void linen(Stonework a,Block cloth){
        a.put(-3,1,-3,LOOM);
        a.put(-4,1,-3,WHITE);
        a.put(4,1,-3,CAULDRON);
        a.put(4,2,-3,AIR);
        for(int s:SIDES){
            a.post(s*4,1,-4,5,BIRCH_LOG);
            a.put(s*4,4,-4,BRASS);
            a.put(s*3,1,-4,BARREL);
            a.put(s*3,2,-4,POTTED_AZURE_BLUET);
        }
        for(int z=-3;z<=-1;z++){
            a.put(-5,5,z,BEAM);
            a.put(-5,4,z,z==-2?cloth:WOOL.white());
            if(z!=-2)a.put(-5,3,z,WOOL.white());
        }
        for(int x=-6;x<=6;x++){
            int r=Math.abs(x),h=7+Math.min(5,6-r);
            for(int z=-5;z<=5;z++){
                boolean glass=Math.abs(z)<4 && z!=0 && r<=4 && r>=2;
                a.put(x,h-1,z,glass?PEARL:PALE);
                a.put(x,h,z,glass?WATERGLASS:MINT);
                if(r>0 && !glass)a.stair(x,h,z,QUARTZ_STAIRS,x<0?EAST:WEST);
            }
        }
        a.box(-1,12,-1,1,12,1,TEAL);
        for(int s:SIDES)for(int t:SIDES)a.post(s,13,t,15,SPRUCE_FENCE);
        a.box(-2,16,-2,2,16,2,MINT);
        a.box(-1,17,-1,1,17,1,TEAL);
        a.put(0,18,0,GOLD);
        a.put(0,19,0,LANTERN);
        a.put(0,15,0,IRON_CHAIN);
        a.put(0,14,0,BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,BellAttachType.CEILING));
    }

    /** Two harbour canvas slopes pulled to a single cross spar. The
     * mast passes through the roof to the winch beside the map table. */
    private static void ropes(Stonework a,Block cloth){
        a.put(-3,1,-3,CARTOGRAPHY_TABLE);
        a.put(-4,1,-3,LOOM);
        a.put(-4,2,-3,GRINDSTONE);
        a.post(-4,1,-4,14,TIMBER);
        a.put(-4,11,-4,BRASS);
        a.put(-4,14,-4,GOLD);
        a.put(-4,15,-4,LANTERN);
        a.across(-4,13,-4,0,BEAM);
        a.across(-3,12,-4,0,cloth);
        a.across(-3,11,-4,-1,WOOL.white());
        a.put(5,1,-2,BARREL);
        a.put(5,2,-2,cargo(DEAD_BRAIN_CORAL_FAN));
        for(int x=-6;x<=6;x++){
            int r=Math.abs(x);
            for(int z=-5;z<=5;z++){
                int h=7+Math.max(0,4-Math.abs(x+2)/2-Math.abs(z)/3);
                Block canvas=Math.abs(z)==5?TEAL:z==0?BEAM:(x+6)/2%2==0?WOOL.white():WOOL.cyan();
                a.put(x,h-1,z,r==6?TIMBER:canvas);
                a.put(x,h,z,canvas);
            }
        }
        a.along(-2,12,-5,5,STRIPPED_SPRUCE_LOG);
        for(int d:SIDES){
            a.put(-2,11,d*5,BEAM);
            a.put(-2,13,d*5,GOLD);
            a.put(-2,14,d*5,LANTERN);
        }
        a.rib(5,6,-4,1,9,-4,SPRUCE_FENCE);
        a.rib(5,6,4,1,9,4,SPRUCE_FENCE);
    }
}
