package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Trade;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Shop;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Match the trade sign, goods in the window, work surface and stock.
 * Facing out from a shop the main stair is always on the left in plan. */
final class StreetTrade {
    private StreetTrade(){}
    private static final Block BEAM=DARK_OAK_LOG, DESK=STRIPPED_SPRUCE_LOG;
    private record Mark(Block silk,Block board,String... rows){}

    private static Mark sign(Trade office){
        return switch(office){
            case BREAD -> new Mark(WOOL.orange(),DYED_TERRACOTTA.red(),
                "..+..",".+x+.","+x+x+","x+x+x",".+++.");
            case TAILOR -> new Mark(WOOL.purple(),CONCRETE.magenta(),
                "x...x",".x.x.","..x..","x+.+x","xx.xx");
            case ROOTS -> new Mark(WOOL.green(),CONCRETE.green(),
                "++...","xxx.+",".x.xx","..x+.","..x..");
            case SMITH -> new Mark(WOOL.red(),NIGHT,
                ".xxx.","xxxx.","x.+..","..+..","..+..");
            case SAWYER -> new Mark(WOOL.brown(),DYED_TERRACOTTA.brown(),
                ".x...","x+++.","x+++.","..+..","..+..");
            case MAPS -> new Mark(WOOL.cyan(),CONCRETE.cyan(),
                "..+..",".xxx.","+x.x+",".xxx.","..+..");
            case FISH -> new Mark(WOOL.lightBlue(),CONCRETE.blue(),
                "....x",".xx.x","x.+++",".xx.x","....x");
            case COINS -> new Mark(WOOL.yellow(),DYED_TERRACOTTA.purple(),
                ".+++.","+x..+","+.+.+","+..x+",".+++.");
            case CURIO -> new Mark(WOOL.blue(),INDIGO,
                "....x","...x.","x.x..",".x...","+.+..");
        };
    }

    static void build(Stonework p,Shop s){
        int w=s.r(),d=s.d();
        var mark=sign(s.trade());
        // Scalloped awning tucked below the first storey.
        for(int x=-4;x<=4;x++){
            Block shade=Math.abs(x)%3==0?WOOL.white():mark.silk;
            p.put(x,5,d+1,shade);
            p.put(x,4,d+2,shade);
            if(Math.abs(x)>1)p.put(x,3,d+2,shade);
        }
        for(int t:SIDES){
            p.put(t*4,4,d+1,BEAM);
            p.put(t*4,5,d+1,GOLD);
            p.lamp(t*4,3,d+1,1,false);
        }
        int u=Math.max(4,w-2);
        p.along(u,13,d-1,d+3,BEAM);
        p.post(u,10,d+1,13,BEAM);
        p.put(u,12,d+2,GOLD);
        for(int t:SIDES)p.put(u+2*t,13,d+3,GOLD);
        p.across(u-1,13,d+3,u+1,BEAM);
        for(int x=-3;x<=3;x++)for(int y=0;y<=6;y++){
            int r=Math.abs(x),k=Math.abs(y-3);
            if(r+k==6)continue;
            Block b=BEAM;
            if(r<3 && k<3){
                char point=mark.rows[y-1].charAt(x+2);
                b=point=='x'?LIT:point=='+'?GOLD:mark.board;
            }else if(k+r==5)b=BRASS;
            p.put(u+x,12-y,d+3,b);
        }
        p.put(u,6,d+3,GOLD);
        fit(p,s);
        // The street-side stall matches the stock behind the counter.
        // Keep the middle three tiles of every entry unoccupied.
        if(w>=7)for(int t:SIDES){
            int a=t*(w-2);
            p.put(a,1,d+1,DESK);
            p.put(a+t,1,d+1,BEAM);
            p.put(a+t,2,d+1,t<0?POTTED_FERN:POTTED_RED_TULIP);
            Block sale=switch(s.trade()){
                case BREAD -> t<0?CAKE:HAY_BLOCK;
                case TAILOR -> t<0?WOOL.magenta():WOOL.pink();
                case ROOTS -> t<0?POTTED_BLUE_ORCHID:POTTED_CRIMSON_FUNGUS;
                case SMITH -> t<0?ANVIL:RAW_COPPER_BLOCK;
                case SAWYER -> t<0?STRIPPED_CHERRY_LOG:OAK_SLAB;
                case MAPS -> t<0?BOOKSHELF:LECTERN;
                case FISH -> t<0?DEAD_BRAIN_CORAL:PACKED_ICE;
                case COINS -> t<0?SMALL_AMETHYST_BUD:AMETHYST_BLOCK;
                case CURIO -> t<0?BELL:END_ROD;
            };
            p.put(a,2,d+1,cargo(sale));
        }
    }

    private static void fit(Stonework p,Shop s){
        int w=s.r(),d=s.d(),x=Math.min(3,w-3);
        p.along(x,1,-1,d-2,DESK);
        p.across(x,1,-1,w-1,DESK);
        p.put(x,2,d-2,LANTERN);
        p.put(w-1,1,d-2,BARREL);
        p.put(1-w,1,d-2,CRAFTING_TABLE);
        p.put(1-w,2,d-2,LANTERN);
        Block tool=switch(s.trade()){
            case BREAD -> SMOKER;
            case TAILOR -> LOOM;
            case ROOTS -> CAULDRON;
            case SMITH -> BLAST_FURNACE;
            case SAWYER -> STONECUTTER;
            case MAPS -> CARTOGRAPHY_TABLE;
            case FISH -> BARREL;
            case COINS -> SMITHING_TABLE;
            case CURIO -> GRINDSTONE;
        };
        p.put(x,1,1,tool);
        for(int z=0;z<=2;z++){
            p.put(w-1,1,z,DESK);
            p.put(w-1,3,z,SPRUCE_PLANKS);
        }
        p.put(w-1,4,1,LIT);
        switch(s.trade()){
            case BREAD -> {
                p.put(x,2,-1,CAKE);
                p.put(w-1,2,0,HAY_BLOCK);
                p.put(w-1,2,1,PUMPKIN);
                p.put(w-1,2,2,MELON);
            }
            case TAILOR -> {
                p.put(x,2,-1,WOOL.magenta());
                p.put(w-1,2,0,WOOL.lightBlue());
                p.put(w-1,2,1,WOOL.pink());
                p.put(w-1,2,2,WOOL.yellow());
            }
            case ROOTS -> {
                p.put(x,2,-1,BREWING_STAND);
                p.put(w-1,2,0,POTTED_FERN);
                p.put(w-1,2,1,POTTED_CRIMSON_FUNGUS);
                p.put(w-1,2,2,POTTED_BLUE_ORCHID);
            }
            case SMITH -> {
                p.put(x,2,-1,ANVIL);
                p.put(w-1,2,0,RAW_COPPER_BLOCK);
                p.put(w-1,2,1,RAW_IRON_BLOCK);
                p.put(w-1,2,2,COAL_BLOCK);
            }
            case SAWYER -> {
                p.put(x,2,-1,GRINDSTONE);
                p.put(w-1,2,0,STRIPPED_BIRCH_LOG);
                p.put(w-1,2,1,STRIPPED_CHERRY_LOG);
                p.put(w-1,2,2,STRIPPED_PALE_OAK_LOG);
            }
            case MAPS -> {
                p.put(x,2,-1,LECTERN);
                p.put(w-1,2,0,BOOKSHELF);
                p.put(w-1,2,1,CHISELED_BOOKSHELF);
                p.put(w-1,2,2,BOOKSHELF);
            }
            case FISH -> {
                p.put(x,2,-1,cargo(SEA_PICKLE));
                p.put(w-1,2,0,PACKED_ICE);
                p.put(w-1,2,1,WET_SPONGE);
                p.put(w-1,2,2,cargo(DEAD_HORN_CORAL));
            }
            case COINS -> {
                p.put(x,2,-1,AMETHYST_CLUSTER);
                p.put(w-1,2,0,GOLD);
                p.put(w-1,2,1,AMETHYST_BLOCK);
                p.put(w-1,2,2,IRON_BLOCK);
            }
            case CURIO -> {
                p.put(x,2,-1,END_ROD);
                p.put(w-1,2,0,SCULK);
                p.put(w-1,2,1,END_STONE_BRICKS);
                p.put(w-1,2,2,LAPIS_BLOCK);
            }
        }
    }
}
