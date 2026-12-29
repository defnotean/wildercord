package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Trade;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The small back windows on the shared lane. A tool replaces a course
 * of masonry, never a paving stone. Leave the open doors, both shutters,
 * the central window light and the first floor bedrooms in place. */
record ServiceWindow(int x,int z,int face,int hand,int home,Trade trade) {
    private record Pattern(int face,int hand,int home,Trade trade){}
    private static final Map<Pattern,CivicPlan> WINDOWS=new ConcurrentHashMap<>();

    static ServiceWindow at(WardPlan lot,WardStreets.Address a,int index){
        int face=-a.house().turn();
        return new ServiceWindow(a.x(),a.z()+face*a.house().d(),face,
            (a.key()&1)==0?1:-1,(index+lot.roll())&3,a.trade());
    }
    int u(int offset){return x+face*offset;}
    int v(int offset){return z+face*offset;}

    CivicPlan plan(){
        return WINDOWS.computeIfAbsent(new Pattern(face,hand,home,trade),q->new CivicPlan(p->{
            var side=p.facade(0,0,0,q.face==1?SOUTH:NORTH);
            work(side,q.hand*4,q);
            household(side,-4*q.hand,q.home);
        }));
    }
    void place(OathholdCanvas c){
        if(c.intersects(x-6,z-2,x+6,z+2))plan().place(c,x,1,z);
    }

    static BlockState tool(Trade trade){
        Block b=switch(trade){
            case BREAD->FURNACE;
            case TAILOR->WATER_CAULDRON;
            case ROOTS->COMPOSTER;
            case SMITH->ANVIL;
            case SAWYER->CRAFTING_TABLE;
            case MAPS->CARTOGRAPHY_TABLE;
            case FISH->SMOKER;
            case COINS->GRINDSTONE;
            case CURIO->SMITHING_TABLE;
        };
        var state=b.defaultBlockState();
        if(b==WATER_CAULDRON)state=state.setValue(LayeredCauldronBlock.LEVEL,3);
        return state.hasProperty(HORIZONTAL_FACING)?state.setValue(HORIZONTAL_FACING,SOUTH):state;
    }

    /** A covered sill, two deep recesses and an open standing niche.
     * Nothing projects across the through lane below the lintel. */
    private static void work(Stonework p,int x,Pattern q){
        p.put(x,1,1,AIR);
        p.put(x,1,0,tool(q.trade));
        p.across(x-2,4,1,x+2,STRIPPED_DARK_OAK_LOG);
        switch(q.trade){
            case BREAD->{
                p.put(x-1,1,0,HAY_BLOCK);
                p.put(x+1,2,0,FLOWER_POT);
                p.put(x-1,2,0,SPRUCE_PRESSURE_PLATE);
                p.across(x-1,4,0,x+1,BRICKS);
                hood(p,x,MANGROVE_STAIRS,BRICKS);
            }
            case TAILOR->{
                p.put(x-1,2,0,WOOL.white());
                p.put(x+1,2,0,q.hand>0?WOOL.magenta():WOOL.cyan());
                cloth(p,x,WOOL.purple(),q.hand);
            }
            case ROOTS->{
                p.put(x-1,2,0,q.hand>0?POTTED_FERN:POTTED_AZURE_BLUET);
                p.put(x+1,2,0,POTTED_PINK_TULIP);
                p.ledge(x,4,2,SPRUCE_SLAB);
                for(int i=-1;i<=1;i++)
                    p.leaf(x+i,5,2,i==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            case SMITH->{
                p.put(x-1,1,0,RAW_IRON_BLOCK);
                p.put(x-1,2,0,HEAVY_WEIGHTED_PRESSURE_PLATE);
                p.put(x+1,2,0,LANTERN);
                hood(p,x,DEEPSLATE_TILE_STAIRS,COPPER);
            }
            case SAWYER->{
                p.put(x-1,1,0,STRIPPED_OAK_LOG);
                slab(p,x-1,2,0,CHERRY_SLAB);
                p.put(x+1,2,0,POTTED_SPRUCE_SAPLING);
                hood(p,x,SPRUCE_STAIRS,STRIPPED_CHERRY_LOG);
            }
            case MAPS->{
                p.put(x-1,1,0,BOOKSHELF);
                p.put(x+1,2,0,FLOWER_POT);
                p.put(x-1,2,0,BIRCH_PRESSURE_PLATE);
                cloth(p,x,WOOL.cyan(),q.hand);
            }
            case FISH->{
                p.put(x-1,1,0,PACKED_ICE);
                p.put(x-1,2,0,cargo(DEAD_BRAIN_CORAL));
                p.put(x+1,2,0,SPRUCE_PRESSURE_PLATE);
                hood(p,x,DARK_PRISMARINE_STAIRS,MINT);
            }
            case COINS->{
                p.put(x-1,1,0,AMETHYST_BLOCK);
                p.put(x-1,2,0,LIGHT_WEIGHTED_PRESSURE_PLATE);
                p.put(x+1,2,0,LANTERN);
                hood(p,x,CUT_COPPER_STAIRS.waxed().weathered(),BRASS);
            }
            case CURIO->{
                p.put(x-1,1,0,BOOKSHELF);
                p.put(x-1,2,0,cargo(SMALL_AMETHYST_BUD));
                p.put(x+1,2,0,POTTED_CRIMSON_FUNGUS);
                cloth(p,x,WOOL.blue(),q.hand);
            }
        }
    }

    private static void cloth(Stonework p,int x,Block silk,int cut){
        for(int j=-2;j<=2;j++){
            Block dye=(j+cut)%3==0?WOOL.white():silk;
            p.put(x+j,5,1,dye);
            p.put(x+j,4,2,dye);
        }
    }
    private static void hood(Stonework p,int x,Block tile,Block edge){
        p.across(x-1,5,1,x+1,edge);
        for(int i=-1;i<=1;i++)p.stair(x+i,4,2,tile,NORTH);
        for(int s:SIDES)p.put(x+2*s,4,1,edge);
    }

    /** In each lane one bench for two, a windowsill garden, laundry
     * drying in the sun and one ordinary shuttered window. */
    private static void household(Stonework p,int x,int home){
        switch(home){
            case 0->{
                p.put(x-1,1,0,BOOKSHELF);
                p.put(x-1,2,0,LANTERN);
                p.stair(x,1,1,SPRUCE_STAIRS,NORTH);
                p.stair(x+1,1,1,SPRUCE_STAIRS,NORTH);
                p.across(x-1,4,1,x+1,STRIPPED_SPRUCE_LOG);
                for(int i=-1;i<=1;i++)p.ledge(x+i,4,2,SPRUCE_SLAB);
            }
            case 1->{
                p.put(x+1,2,0,POTTED_CORNFLOWER);
                p.put(x-1,2,0,POTTED_DANDELION);
                for(int i=-1;i<=1;i++)p.put(x+i,1,0,MOSS_BLOCK);
            }
            case 2->{
                p.put(x-1,1,0,STRIPPED_SPRUCE_LOG);
                p.put(x-1,2,0,WOOL.white());
                p.put(x+1,2,0,WOOL.lightBlue());
                p.across(x-1,4,1,x+1,STRIPPED_SPRUCE_LOG);
            }
            default->{}
        }
    }
}
