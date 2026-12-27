package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.Boulevards.Livery;
import dev.wildercord.world.sites.oathhold.Frontage.Lot;
import dev.wildercord.world.sites.oathhold.Frontage.Shop;

/** Hang a two-sided sign across the pedestrian's line of sight. The
 * tool, wares, display and insignia all refer to the same local craft. */
final class ShopGoods {
    private ShopGoods(){}
    private record Goods(Block tool,Block first,Block second,Block third,Block cloth,String... sign){}
    private static Goods forSale(Shop shop){
        return switch(shop){
            case SILK -> new Goods(LOOM,WOOL.blue(),WOOL.yellow(),WOOL.pink(),WOOL.blue(),
                "x...x","xxx+x",".x+x.",".xxx.","xx+xx");
            case PASTRY -> new Goods(SMOKER,CAKE,PUMPKIN,MELON,WOOL.yellow(),
                "..+..",".xxx.","xxxxx","+.+.+","xxxxx");
            case SILVER -> new Goods(SMITHING_TABLE,AMETHYST_CLUSTER,AMETHYST_BLOCK,RAW_GOLD_BLOCK,WOOL.purple(),
                ".xxx.","x.+.x","x...x",".x+x.","..x..");
            case DYE -> new Goods(CAULDRON,POTTED_CORNFLOWER,POTTED_POPPY,POTTED_ALLIUM,WOOL.magenta(),
                "..x..",".xxx.",".x+x.","x+.xx",".xxx.");
            case STEEL -> new Goods(BLAST_FURNACE,ANVIL,RAW_IRON_BLOCK,COAL_BLOCK,WOOL.red(),
                "....x","...x.",".+x..",".x.+.","x.+..");
            case SHIELDS -> new Goods(SMITHING_TABLE,GRINDSTONE,IRON_BLOCK,COPPER,WOOL.orange(),
                "xxxxx","x.+.x","x++.x",".x+x.","..x..");
            case BOWS -> new Goods(FLETCHING_TABLE,TARGET,HAY_BLOCK,STRIPPED_OAK_LOG,WOOL.brown(),
                "xx...","..x..","+++xx","..x..","xx...");
            case LEATHER -> new Goods(LOOM,STRIPPED_MANGROVE_LOG,CAULDRON,BROWN_MUSHROOM_BLOCK,WOOL.red(),
                "xx...","x+...","xx...","xx++x","x.xxx");
            case QUILL -> new Goods(LECTERN,BOOKSHELF,CHISELED_BOOKSHELF,FLOWER_POT,WOOL.green(),
                "..xxx","..x+x",".xx..",".x...","x....");
            case BALM -> new Goods(BREWING_STAND,POTTED_LILY_OF_THE_VALLEY,POTTED_RED_TULIP,POTTED_FERN,WOOL.lime(),
                "....x","..xxx","xx.x.",".xxx.","..x..");
            case INCENSE -> new Goods(LECTERN,DECORATED_POT,CANDLE,END_ROD,WOOL.purple(),
                "..x..","..+..","..x..",".x+x.","xxxxx");
            case GLASS -> new Goods(FURNACE,GLASS,STAINED_GLASS.cyan(),STAINED_GLASS.lime(),WOOL.lightBlue(),
                ".xxx.","..+..",".x.x.","x.+.x",".xxx.");
            case CATCH -> new Goods(BARREL,PACKED_ICE,DEAD_BRAIN_CORAL,SEA_PICKLE,WOOL.blue(),
                ".xx..","xxxx+","x+xx.","xxxx+",".xx..");
            case CHARTS -> new Goods(CARTOGRAPHY_TABLE,BOOKSHELF,LECTERN,LAPIS_BLOCK,WOOL.orange(),
                "..x..",".xxx.","xx+xx",".xxx.","..x..");
            case SAILS -> new Goods(LOOM,WOOL.white(),STRIPPED_SPRUCE_LOG,WOOL.blue(),WOOL.cyan(),
                "..x..",".xx..","xxx..","..x..","+++++");
            case BREAD -> new Goods(SMOKER,HAY_BLOCK,CAKE,PUMPKIN,WOOL.yellow(),
                ".....","..xxx",".x+xx","x+xx.","xxx..");
        };
    }

    static void stock(Stonework p,Lot h,Livery f){
        Goods g=forSale(h.shop());
        cover(p,h,g,f);
        sign(p,h,g);
        int d=h.sill();
        p.across(2,2,4,7,STRIPPED_SPRUCE_LOG);
        p.along(2,2,1,3,SPRUCE_PLANKS);
        p.put(7,3,4,LANTERN);
        p.put(2,3,1,cargo(g.tool));
        p.put(3,3,4,cargo(g.first));
        p.put(5,3,4,cargo(g.third));
        p.put(6,3,4,cargo(g.second));
        p.put(6,2,0,cargo(g.tool));
        p.put(2,2,-2,CRAFTING_TABLE);
        p.box(7,2,-3,7,2,2,SPRUCE_PLANKS);
        for(int i=-2;i<=2;i+=2){
            p.put(7,3,i,cargo(i==0?g.second:i<0?g.first:g.third));
            p.put(7,4,i,g.cloth);
        }
        if(!h.court())back(p,h,g);
        // Counter in the right window. Leave the left to the dress
        // form, ship, jewel case, bow racks and other large wares.
        for(int s:SIDES){
            int x=s*5;
            p.box(x-2,2,d+1,x+2,2,d+2,DARK_OAK_PLANKS);
            p.across(x-2,2,d+3,x+2,STRIPPED_SPRUCE_LOG);
            p.put(x-2,3,d+3,LANTERN);
            p.put(x+2,3,d+3,cargo(g.first));
            if(s>0){
                p.put(x-1,3,d+2,cargo(g.second));
                p.put(x,3,d+2,cargo(g.third));
                p.put(x+1,3,d+2,cargo(g.first));
                p.across(x-1,3,d+1,x+1,SPRUCE_PLANKS);
                p.put(x-1,4,d+1,cargo(g.first));
                p.put(x,4,d+1,cargo(g.second));
                p.put(x+1,4,d+1,cargo(g.third));
            }else display(p.facade(x,3,d+2,SOUTH),h.shop(),g);
        }
    }

    private static void cover(Stonework p,Lot h,Goods g,Livery f){
        int d=h.sill();
        int n=ShopWindow.pattern(h);
        Block band=switch(h.shop()){
            case SILK,BALM,GLASS->MINT;
            case BREAD,SAILS,INCENSE->PALE;
            case QUILL,CATCH,SHIELDS->TEAL;
            case DYE,PASTRY->DYED_TERRACOTTA.red();
            case STEEL,BOWS->NIGHT;
            case SILVER,CHARTS->GOLD;
            case LEATHER->COPPER_ROSE;
        };
        for(int t:SIDES){
            int x=t*5;
            // The cut of the roof varies independently of the goods.
            for(int i=-2;i<=2;i++){
                int u=x+i,m=Math.abs(i);
                Block stripe=m%2==0?g.cloth:WOOL.white();
                switch(n){
                    case 0->{ // scalloped canvas, with a contrasting welt
                        p.along(u,8,d+2,d+4,stripe);
                        p.along(u,7,d+4,d+5,stripe);
                        p.post(u,m==1?6:5,d+6,7,stripe);
                        p.put(u,m==1?6:5,d+6,m==1?band:g.cloth);
                    }
                    case 1->{ // gabled entrance, glazed ridge
                        p.along(u,8-m,d+2,d+6,m==0?band:g.cloth);
                        p.along(u,7-m,d+3,d+5,m==2?f.post():f.glass());
                        p.put(u,7-m,d+6,m==2?BRASS:PALE);
                        if(m==0)p.put(u,6,d+6,LIT);
                    }
                    case 2->{ // copper hood with a hanging braid
                        p.along(u,8,d+2,d+3,TEAL);
                        p.put(u,7,d+4,MINT);
                        p.put(u,7,d+5,band);
                        p.put(u,6,d+6,g.cloth);
                        p.stair(u,7,d+6,STONE_BRICK_STAIRS,NORTH);
                        if(m==1)p.put(u,5,d+6,GOLD);
                        if(m==0)p.lamp(u,6,d+4,1,false);
                    }
                    case 3->{ // dark timber, flowers spilling over the front
                        p.along(u,7,d+2,d+5,m==2?DARK_OAK_LOG:SPRUCE_PLANKS);
                        p.put(u,7,d+6,band);
                        p.put(u,8,d+5,MOSS_BLOCK);
                        p.put(u,9,d+5,m==1?ALLIUM:WHITE_TULIP);
                        p.leaf(u,8,d+6,m==2?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                        if(m!=0)p.leaf(u,7,d+7,m==1?AZALEA_LEAVES:CHERRY_LEAVES);
                        if(m==1)p.leaf(u,6,d+7,FLOWERING_AZALEA_LEAVES);
                        p.put(u,6,d+6,m==2?BRASS:g.cloth);
                    }
                    case 4->{ // fan of light beneath a raised lintel
                        p.along(u,8,d+2,d+5,m==2?f.post():f.glass());
                        p.along(u,7,d+5,d+6,m==0?LIT:band);
                        p.put(u,8,d+6,m==1?GOLD:f.belt());
                        if(m==2)p.post(u,5,d+6,6,g.cloth);
                        if(m==1)p.corbel(u,6,d+6,f.stair(),i<0?EAST:WEST);
                    }
                    default->{ // steep double valance with pale end caps
                        p.along(u,8,d+2,d+3,m==2?WOOL.white():g.cloth);
                        p.along(u,7,d+3,d+4,m==2?WOOL.white():g.cloth);
                        p.along(u,6,d+4,d+5,m==2?band:g.cloth);
                        p.put(u,6,d+6,m==2?band:WOOL.white());
                        p.put(u,5,d+6,m==0?BRASS:g.cloth);
                    }
                }
            }
            p.along(x+t*2,5,d+4,d+5,f.post());
            p.lamp(x+t*2,4,d+5,1,false);
            p.post(x+t*2,2,d+4,5,f.post());
            p.put(x+t*2,3,d+4,n==3?MINT:BRASS);
        }
        // A skylight or projecting guild seal over the entrance.
        if(n==1 || n==2 || n==4){
            p.across(-2,7,d+4,2,f.belt());
            p.across(-1,7,d+5,1,g.cloth);
            p.put(0,6,d+5,GOLD);
            for(int s:SIDES){
                p.put(2*s,7,d+5,band);
                p.lamp(2*s,6,d+5,1,false);
            }
        }
    }

    /** A trade badge on the threshold and a real cantilever above it.
     * Hang the clock or the quiver from the frog light in the beam. */
    private static void sign(Stonework p,Lot h,Goods g){
        int d=h.sill()+3;
        for(int k=0;k<5;k++)for(int i=-2;i<=2;i++){
            char mark=g.sign[k].charAt(i+2);
            p.put(i,1,10+k,mark=='x'?BOND:mark=='+'?GOLD:DYED_TERRACOTTA.gray());
        }
        p.post(-8,8,d,13,DARK_OAK_LOG);
        p.put(-8,9,d,BRASS);
        p.along(-8,13,d,20,DARK_OAK_LOG);
        int n=ShopWindow.pattern(h);
        for(int i=0;i<3;i++){
            p.corbel(-8,10+i,d+i+1,SPRUCE_STAIRS,NORTH);
            p.put(-8,11+i,d+i+1,STRIPPED_SPRUCE_LOG);
        }
        p.put(-8,12,18,LIT);
        p.put(-8,13,18,GOLD);
        p.put(-8,13,20,g.cloth);
        p.put(-8,14,20,n%2==0?LANTERN:END_ROD);
        if(n==3 || n==4){
            p.along(-8,14,15,18,g.cloth);
            p.put(-8,15,16,BRASS);
        }
    }

    private static void display(Stonework a,Shop shop,Goods g){
        switch(shop){
            case SILK,LEATHER,DYE -> {
                var dress=shop==Shop.SILK?BLUE:shop==Shop.LEATHER?DARK_OAK_PLANKS:WOOL.magenta();
                a.panel(-2,4,0,new Block[]{dress,BRASS,BIRCH_PLANKS,WOOL.white()},
                    "  2  "," 101 ","  1  "," 030 ","00100");
                a.put(0,2,1,GOLD);
            }
            case BREAD,PASTRY -> {
                a.across(-1,0,0,1,SPRUCE_PLANKS);
                a.put(0,1,0,SMOOTH_SANDSTONE);
                a.put(0,2,0,CAKE);
                for(int t:SIDES){
                    a.put(t,1,0,CAKE);
                    a.put(t,0,1,CAKE);
                }
            }
            case STEEL -> {
                a.box(-1,0,-1,1,0,0,NIGHT);
                a.post(0,1,0,4,IRON_BLOCK);
                a.across(-1,1,0,1,GOLD);
                a.put(0,0,1,ANVIL);
            }
            case BOWS -> {
                a.panel(-1,3,0,new Block[]{SPRUCE_PLANKS,BIRCH_FENCE},
                    "00 ","  0","  0","00 ");
                a.post(-1,0,0,3,BIRCH_FENCE);
                a.put(0,0,1,TARGET);
            }
            case SHIELDS -> {
                a.panel(-1,3,0,new Block[]{DARK,IRON_BLOCK,GOLD},
                    "111","120","101"," 1 ");
                a.put(0,2,1,GOLD);
            }
            case CATCH -> {
                a.across(-1,0,0,1,PACKED_ICE);
                a.panel(-1,2,0,new Block[]{COPPER_ROSE,CONCRETE.black(),PALE},
                    "102","002");
                a.put(1,0,1,cargo(SEA_PICKLE));
            }
            case SAILS,CHARTS -> {
                a.across(-1,0,0,1,DARK_OAK_PLANKS);
                a.post(0,1,0,4,SPRUCE_FENCE);
                a.across(-1,3,0,1,WOOL.white());
                a.across(-1,2,0,1,WOOL.blue());
            }
            case INCENSE,BALM -> {
                a.across(-1,0,0,1,MOSS_BLOCK);
                a.leaf(0,1,0,FLOWERING_AZALEA_LEAVES);
                a.put(0,2,0,MOSS_BLOCK);
                a.put(0,3,0,POTTED_BLUE_ORCHID);
                a.put(-1,1,0,cargo(g.first));
                a.put(1,1,0,cargo(g.second));
            }
            case SILVER,GLASS -> {
                a.across(-1,0,0,1,MID);
                a.put(0,1,0,g.second);
                a.put(0,2,0,shop==Shop.SILVER?AMETHYST_CLUSTER:LIT);
                a.put(-1,1,0,g.first);
                a.put(1,1,0,g.third);
            }
            case QUILL -> {
                a.across(-1,0,0,1,BOOKSHELF);
                a.put(-1,1,0,LANTERN);
                a.put(0,1,0,LECTERN);
                a.put(1,1,0,CHISELED_BOOKSHELF);
            }
        }
    }

    private static void back(Stonework p,Lot h,Goods g){
        Block oak=STRIPPED_DARK_OAK_LOG;
        p.box(-7,2,-8,-3,5,-8,h.shop()==Shop.QUILL?BOOKSHELF:SPRUCE_PLANKS);
        for(int y:new int[]{2,4}){
            p.across(-7,y,-7,-3,oak);
            p.put(-6,y+1,-7,cargo(g.second));
            p.put(-5,y+1,-7,cargo(g.third));
            p.put(-4,y+1,-7,cargo(g.first));
        }
        p.put(-7,2,-6,BARREL);
        p.put(-7,3,-6,LANTERN);
        p.along(-2,2,-4,-2,SPRUCE_PLANKS);
        p.put(-2,3,-4,POTTED_FERN);
        p.stair(-3,2,-3,SPRUCE_STAIRS,WEST);
        p.stair(-3,2,-2,SPRUCE_STAIRS,WEST);
        if(h.shop()==Shop.STEEL || h.shop()==Shop.BREAD || h.shop()==Shop.PASTRY ||
            h.shop()==Shop.SILVER || h.shop()==Shop.GLASS){
            p.box(3,2,-8,7,6,-7,h.road()==GateRoad.WEST?LOW:BRICKS);
            p.post(5,6,-7,8,BRICKS);
            p.across(4,3,-7,6,LIT);
            p.put(5,2,-6,g.tool);
            for(int s:SIDES){
                p.post(5+s*2,2,-6,5,NIGHT);
                p.put(5+s,3,-6,IRON_BARS);
                p.corbel(5+s,5,-6,STONE_BRICK_STAIRS,s<0?WEST:EAST);
            }
            p.across(3,6,-6,7,LOW);
            p.put(5,6,-6,CHISELED_TUFF_BRICKS);
            p.put(5,3,-6,FIREGLASS);
            p.put(5,4,-6,NIGHT);
            p.across(3,2,-4,6,oak);
            p.put(4,3,-4,cargo(g.first));
            p.put(6,3,-4,LANTERN);
        }else{
            p.box(3,2,-8,7,5,-8,BOOKSHELF);
            p.box(3,2,-7,6,2,-6,SPRUCE_PLANKS);
            p.put(3,3,-6,cargo(g.tool));
            p.put(5,3,-7,cargo(g.first));
            p.put(6,3,-6,LANTERN);
            p.stair(4,2,-5,SPRUCE_STAIRS,SOUTH);
            p.stair(5,2,-5,SPRUCE_STAIRS,SOUTH);
        }
    }
}
