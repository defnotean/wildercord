package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The Exchange's accounts, in goods. The four trades below the
 * crossing reappear in the samples kept upstairs. The public cross,
 * the clerks' side passage and both stair landings remain open.
 * Coordinates are relative to the moon weight at the crossing. */
public final class ExchangeRooms {
    public static final int CROSSING=563;
    private ExchangeRooms(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    public enum Trade {
        LIGHT(-1,-1,MINT,CRAFTING_TABLE), BREAD(-1,1,RED_NETHER_BRICKS,SMOKER),
        FLAGS(1,-1,BLUE,LOOM), HOURS(1,1,COPPER,SMITHING_TABLE);
        private final int s,t;
        public final Block color,table;
        Trade(int s,int t,Block color,Block table){
            this.s=s;this.t=t;this.color=color;this.table=table;
        }
        public int x(){return 13*s;}
        // The northern footpath runs against the window at -19.
        public int z(){return CROSSING+(t<0?-17:18);}
        public int front(){return -t;}
    }

    /** Viewed from the workbench. The clockmaker tests new hands
     * against the public dials, even when the world's clock is set back. */
    public static float hand(boolean minute,long time){
        return (minute?ExchangeTime.SOUTH_MINUTE:ExchangeTime.SOUTH_HOUR).rotation(time);
    }

    static void fit(Stonework p){
        balance(p);
        for(var trade:Trade.values()){
            int s=trade.s,t=trade.t;
            var front=t<0?SOUTH:NORTH;
            reveal(p,s,t);
            counter(p.facade(trade.x(),0,trade.z()-CROSSING,front),trade);
            loggia(p,s,t,trade);
            stairPier(p,s,t,28);
            stairPier(p,s,t,40);
            samples(p.facade(s*22,12,t*18,front),trade);
            longTable(p.facade(s*34,12,t*16,front),trade);
        }
    }

    /** Under the Scale. The existing suspended moon remains the pivot.
     * Both pans hang above six clear blocks of the cross street. */
    private static void balance(Stonework p){
        p.post(0,11,-2,14,TEAL);
        p.across(-9,12,-2,9,OAK);
        p.across(-2,12,-1,2,COPPER);
        p.put(0,12,-1,LIT);
        p.put(0,12,-3,LIT);
        p.put(0,11,-2,GOLD);
        for(int s:SIDES){
            p.rib(s,14,-2,5*s,12,-2,MINT);
            int x=s*7;
            p.put(9*s,12,-2,GOLD);
            p.along(x,12,-3,-1,COPPER);
            for(int i:SIDES){
                p.post(x+i*2,9,-2,11,IRON_CHAIN);
                p.post(x,9,-2+i,11,IRON_CHAIN);
                p.put(x+i*2,8,-2,GOLD);
                p.put(x+i,8,-2,TEAL);
                p.put(x,8,-2+i,GOLD);
                p.put(x,7,-2+i,COPPER);
            }
            p.across(x-1,7,-2,x+1,COPPER);
            p.put(x,7,-2,LIT);
            p.put(x,8,-2,BRASS);
        }
    }

    /** The lancets are at 21, behind a second thickness of solid quartz
     * at 20. Open just their outlines. The last bay ends at the turret. */
    private static void reveal(Stonework p,int s,int t){
        for(int a=22;a<=58;a+=12){
            int z=t*20;
            for(int u=-4;u<=4 && a+u<=58;u++)
                p.post(s*(a+u),14,z,26+profile(Math.abs(u)+1,5,7),AIR);
            if(a<58)mould(p,s*a,14,z,5,13,7,LOW);
            p.put(s*a,34,z,LIT);
            p.put(s*a,35,z,CHISELED_QUARTZ_BLOCK);
            for(int i=-5;i<=5 && a+i<=58;i++)
                p.put(s*(a+i),13,z,Math.abs(i)==5?GOLD:OAK);
        }
    }

    private static BlockState front(Block b){
        var state=b.defaultBlockState();
        return state.hasProperty(HORIZONTAL_FACING)?state.setValue(HORIZONTAL_FACING,SOUTH):state;
    }

    private static void counter(Stonework p,Trade trade){
        p.box(-3,1,-1,3,1,0,DARK_OAK_PLANKS);
        p.put(0,1,0,front(trade.table));
        for(int i:SIDES){
            p.post(i*3,1,0,8,OAK);
            p.put(i*3,2,0,trade.color);
            p.put(i*3,7,0,GOLD);
            p.corbel(i*2,7,0,DARK_OAK_STAIRS,i<0?WEST:EAST);
            p.ledge(i*3,3,1,SPRUCE_SLAB);
            p.put(i*3,4,1,LANTERN);
        }
        p.box(-3,8,-1,3,8,1,OAK);
        p.across(-3,8,1,3,trade.color);
        p.across(-2,9,0,2,trade.color);
        p.put(0,9,1,LIT);
        p.put(0,10,0,CHISELED_QUARTZ_BLOCK);
        switch(trade){
            case HOURS->{
                p.panel(-2,6,-1,new Block[]{TEAL,GOLD,HONEY,LIT},
                    " 010 ","01210","12321","01210"," 010 ");
                p.put(-2,1,0,ANVIL);
                p.put(2,2,0,front(GRINDSTONE));
                p.put(1,2,0,HEAVY_WEIGHTED_PRESSURE_PLATE);
            }
            case FLAGS->{
                for(int i=-2;i<=2;i++){
                    p.post(i,4+Math.abs(i)%2,-1,7,WOOL.white());
                    p.put(i,3+Math.abs(i)%2,-1,i==0?GOLD:BLUE);
                }
                p.put(-2,1,0,WOOL.blue());
                p.put(-2,2,0,WOOL.white());
                p.put(2,2,0,FLOWER_POT);
                p.put(1,2,0,SPRUCE_PRESSURE_PLATE);
            }
            case BREAD->{
                p.box(-1,2,-1,1,4,-1,BRICKS);
                p.post(0,5,-1,7,BRICKS);
                p.across(-1,4,0,1,COPPER);
                p.put(-2,1,0,front(FURNACE));
                p.put(2,1,0,HAY_BLOCK);
                p.put(2,2,0,COMPOSTER);
                p.put(1,2,0,CAKE);
            }
            case LIGHT->{
                // Six hours of oil on two rails, with room to work beneath.
                for(int i=-2;i<=2;i+=2){
                    p.lamp(i,7,-1,i==0?4:3,false);
                    p.lamp(i/2,7,1,i==0?3:2,false);
                }
                p.put(-2,2,0,FLOWER_POT);
                p.put(2,1,0,COPPER);
                p.put(2,2,0,IRON_BARS);
            }
        }
    }

    /** Planked seats have a free footwell inside the gold rail.
     * The silk hood and the lit cornice face the street below. */
    private static void loggia(Stonework p,int s,int t,Trade trade){
        for(int v=9;v<=14;v++){
            int z=v*t;
            if(v==9 || v==14){
                p.post(s*13,13,z,17,OAK);
                p.put(s*13,14,z,GOLD);
                p.put(s*12,17,z,trade.color);
                p.put(s*12,16,z,LIT);
            }else{
                p.stair(s*13,13,z,SPRUCE_STAIRS,s>0?EAST:WEST);
                p.put(s*14,13,z,BOOKSHELF);
            }
            p.across(s*13-1,18,z,s*13+1,trade.color);
            p.put(s*11,18,z,v==9 || v==14?GOLD:trade.color);
            p.put(s*11,17,z,v%2==0?trade.color:WHITE);
            p.put(s*13,19,z,OAK);
            p.put(s*11,11,z,v==9 || v==14?LIT:trade.color);
        }
    }

    /** The four steep flights previously floated above a bare landing.
     * Carry each on an oak knee at the two cross walls between lancets. */
    private static void stairPier(Stonework p,int s,int t,int u){
        int h=58-u,x=s*u,z=t*17;
        p.post(x,13,z,h-1,OAK);
        p.put(x,13,z,LOW);
        p.put(x,14,z,COPPER);
        p.along(x,h-1,Math.min(15*t,18*t),Math.max(15*t,18*t),OAK);
        p.put(x,h-1,14*t,u==40?LIT:GOLD);
        if(u==28)p.lamp(x,h-2,14*t,6,false);
        p.rib(x,h-4,z,x-s*3,h-1,z,OAK);
        p.rib(x-s*3,h-1,z,x-s*3,h+2,z,OAK);
    }

    private static void samples(Stonework p,Trade trade){
        for(int i:SIDES){
            p.box(i*3,1,-1,i*3,5,0,BOOKSHELF);
            p.post(3*i,1,0,5,OAK);
            p.put(3*i,5,0,GOLD);
            p.put(i*2,1,0,BOOKSHELF);
            p.put(i*2,2,0,LANTERN);
        }
        p.across(-3,6,-1,3,DARK_OAK_PLANKS);
        p.across(-3,6,0,3,trade.color);
        p.across(-2,1,-1,2,BOOKSHELF);
        p.across(-1,1,0,1,SPRUCE_PLANKS);
        switch(trade){
            case LIGHT->{
                p.put(0,1,0,CARTOGRAPHY_TABLE);
                p.panel(-2,5,-1,new Block[]{BLUE,TEAL,BRASS,LIT},
                    "00111","01321","01210","12210");
            }
            case FLAGS->{
                p.across(-2,5,-1,2,OAK);
                for(int i=-2;i<=2;i++){
                    p.post(i,2+Math.floorMod(i,3),-1,4,WOOL.white());
                }
                p.put(0,1,0,front(LOOM));
            }
            case BREAD->{
                p.across(-2,3,-1,2,SPRUCE_PLANKS);
                p.put(-1,4,-1,FLOWER_POT);
                p.put(1,4,-1,POTTED_CORNFLOWER);
                p.put(0,1,0,CRAFTING_TABLE);
                p.put(1,2,0,CAKE);
            }
            case HOURS->{
                p.across(-2,3,-1,2,TEAL);
                p.put(-1,4,-1,CHISELED_COPPER.waxed().unaffected());
                p.put(1,4,-1,CHISELED_COPPER.waxed().weathered());
                p.put(0,1,0,ANVIL);
                p.put(1,2,0,HEAVY_WEIGHTED_PRESSURE_PLATE);
            }
        }
    }

    private static void longTable(Stonework p,Trade trade){
        p.across(-2,1,0,2,DARK_OAK_PLANKS);
        p.put(-2,2,0,LANTERN);
        p.put(2,2,0,SPRUCE_PRESSURE_PLATE);
        for(int i=-1;i<=1;i++)p.stair(i,1,2,SPRUCE_STAIRS,SOUTH);
        switch(trade){
            case LIGHT->p.put(0,1,0,CARTOGRAPHY_TABLE);
            case FLAGS->{
                p.put(0,1,0,WATER_CAULDRON.defaultBlockState().setValue(
                    net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL,3));
                p.put(1,2,0,WOOL.blue());
            }
            case BREAD->p.put(0,2,0,CAKE);
            case HOURS->p.put(0,2,0,front(GRINDSTONE));
        }
    }
}
