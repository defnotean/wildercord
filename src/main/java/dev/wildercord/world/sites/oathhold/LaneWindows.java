package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Lane.Use;

/** The side stalls occupy a single row of the shop's own pavement.
 * Each has a stool, a working display and a high shutter or balcony.
 * Leave the next flagstone free. It is the public walk, by the curb. */
final class LaneWindows {
    private LaneWindows(){}
    private static final Block WOOD=STRIPPED_SPRUCE_LOG,BEAM=STRIPPED_DARK_OAK_LOG;
    private static final Map<Case,CivicPlan> WINDOWS=new ConcurrentHashMap<>();
    private record Case(Use trade, int cut,boolean east,boolean tall){}
    static CivicPlan plan(Lane l){
        var kind=new Case(l.trade(),l.cut(),l.side()>0,l.high());
        return WINDOWS.computeIfAbsent(kind,q->new CivicPlan(p->draw(
            p.facade(0,0,0,q.east?EAST:WEST),q),true));
    }
    static void place(OathholdCanvas c,Lane l){
        if(c.intersects(l.x()-2,l.z()-4,l.x()+2,l.z()+4))plan(l).place(c,l.x(),1,l.z());
    }

    private static void draw(Stonework p,Case q){
        Use trade=q.trade;
        int ward=trade.ward(),k=q.cut;
        // Remove the old flower box. Keep the framing and floor joists.
        p.box(-4,1,1,4,9,1,AIR);
        Block foot=switch(ward){case 0->LOW;case 1->PALE;case 2->MUD_BRICKS;default->TUFF_BRICKS;};
        Block leg=ward==1?BOND:BEAM;
        p.across(-4,1,0,4,foot);
        p.box(-3,2,0,3,4,0,ward==0?BRICKS:ward==1?WHITE:ward==2?SMOOTH_SANDSTONE:CALCITE);
        for(int s:SIDES){
            p.post(4*s,1,0,9,leg);
            p.put(4*s,2,0,foot);
            p.put(4*s,5,0,k%2==0?GOLD:foot);
        }
        p.put(-3,1,1,OathholdCanvas.slab(ward==1?QUARTZ_SLAB:SPRUCE_SLAB,false));
        p.put(-3,1,0,leg);
        p.across(-1,1,1,2,ward==1?QUARTZ_BRICKS:WOOD);
        switch(ward){
            case 0 -> metal(p,trade,k);
            case 1 -> paper(p,trade,k);
            case 2 -> market(p,trade,k);
            default -> tide(p,trade,k);
        }
        // Position of the hand goods and check mark for the client.
        p.put(0,1,1,CHISELED_TUFF_BRICKS);
        p.put(0,1,0,BRASS);
        p.across(-3,5,0,3,leg);
        gallery(p,q,leg);
        if(q.tall)upper(p,q,leg);
    }

    private static void metal(Stonework p,Use trade,int cut){
        int x=(cut&1)==0?0:1;
        for(int n=-2;n<=2;n++){
            p.post(x+n,2,0,4,n%2==0?FIREGLASS:HONEY);
            p.put(x+n,3,0,n%2==0?FIREGLASS:LIT);
        }
        mould(p,x,2,0,3,1,2,DEEPSLATE_BRICKS);
        for(int s:SIDES){
            p.post(4*s,1,1,6,BRICKS);
            p.put(4*s,1,1,LOW);
            p.put(4*s,4,1,CHISELED_TUFF);
            p.put(4*s,6,1,COPPER_ROSE);
        }
        p.post(-2,1,1,2,STRIPPED_OAK_LOG);
        if(cut!=2)p.put(-2,3,1,LANTERN);
        p.put(3,1,1,BEAM);
        p.put(3,2,1,switch(trade){
            case LOCKS->GRINDSTONE;
            case ANVILS->ANVIL;
            case COOPERS->BARREL;
            default->CAULDRON;
        });
        p.put(2,1,1,switch(trade){
            case ANVILS->BLAST_FURNACE;
            case COOPERS->POLISHED_ANDESITE;
            default->SMITHING_TABLE;
        });
        if(trade==Use.COOPERS)p.put(2,2,1,STRIPPED_OAK_LOG);
        if(trade==Use.COPPERSMITHS)p.put(2,2,1,COPPER_ROSE);
        if(cut==2)p.post(-2,3,1,4,IRON_BARS);
        if(cut==0||cut==3){
            p.across(-4,5,1,4,NIGHT);
            for(int i=-4;i<=4;i++)p.stair(i,4,2,DEEPSLATE_TILE_STAIRS,NORTH);
        }else{
            p.across(-3,5,1,3,COPPER_ROSE);
            for(int s:SIDES)p.corbel(3*s,4,1,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
        }
    }

    private static void paper(Stonework p,Use trade,int cut){
        for(int s:SIDES){
            p.post(4*s,1,1,4,QUARTZ_PILLAR);
            p.put(4*s,1,1,PALE);
            p.put(4*s,4,1,GOLD);
            p.put(4*s,5,1,CHISELED_QUARTZ_BLOCK);
            p.box(2*s-1,2,0,2*s+1,4,0,BOOKSHELF);
            p.post(2*s,3,0,4,HONEY);
            p.put(2*s,3,0,LIT);
            p.put(2*s,1,1,CHISELED_QUARTZ_BLOCK);
        }
        p.post(0,2,0,4,BOOKSHELF);
        p.put(-2,2,1,trade==Use.GLOBES?POTTED_FERN:POTTED_ALLIUM);
        p.put(3,1,1,BOOKSHELF);
        p.put(3,2,1,trade==Use.BOOKBINDERS?BOOKSHELF:trade==Use.HERBS?MOSS_BLOCK:CALCITE);
        p.put(3,3,1,trade==Use.HERBS?POTTED_PINK_TULIP:LANTERN);
        if(trade==Use.DRAUGHTS)p.put(2,1,1,CARTOGRAPHY_TABLE);
        if(trade==Use.HERBS)p.put(2,2,1,POTTED_OAK_SAPLING);
        awning(p,cut,cut%2==0?WOOL.blue():WOOL.cyan(),cut==3?WOOL.white():INDIGO);
    }

    private static void awning(Stonework p,int cut,Block silk,Block seam){
        for(int i=-3;i<=3;i++){
            boolean edge=Math.abs(i)==3;
            boolean stripe=cut==0?edge:cut==1?i%2==0:cut==2?i%3==0:i<0;
            Block b=stripe?seam:silk;
            p.put(i,5,1,b);
            p.put(i,4,1,b);
            p.put(i,4,2,b);
            // The stool raises the head half a block during the step in.
            if(i==3)p.put(i,3,2,BRASS);
            if(edge)p.put(i,4,1,STRIPPED_SPRUCE_LOG);
        }
    }

    private static void market(Stonework p,Use trade,int cut){
        for(int i=-3;i<=3;i++){
            if(i%3==0)p.post(i,2,0,4,WOOD);
            else{
                p.post(i,2,0,4,HONEY);
                p.put(i,2,0,FIREGLASS);
                if(i%2==0)p.put(i,3,0,LIT);
            }
        }
        Block stripe=switch(trade){
            case RUGS->WOOL.red();case SPICES->WOOL.orange();case BAKERS->WOOL.yellow();
            default->WOOL.magenta();};
        awning(p,cut,stripe,WOOL.white());
        for(int s:SIDES){
            p.post(4*s,1,1,5,BEAM);
            p.put(4*s,4,1,BRASS);
            p.put(4*s,5,1,stripe);
        }
        p.put(3,1,1,trade==Use.BAKERS?SMOKER:trade==Use.SPICES?HAY_BLOCK:LOOM);
        p.put(-2,1,1,trade==Use.BAKERS?BRICKS:trade==Use.SPICES?MELON:WOOL.red());
        if(trade==Use.RUGS || trade==Use.SILKS){
            p.post(3,2,1,3,stripe);
            p.put(2,2,1,WOOL.orange());
            p.put(-2,2,1,WOOL.pink());
        }else{
            p.put(-2,2,1,POTTED_POPPY);
            p.put(2,2,1,trade==Use.SPICES?PUMPKIN:CAKE);
            p.put(3,2,1,LANTERN);
        }
    }

    private static void tide(Stonework p,Use trade,int cut){
        p.box(-2,2,0,2,4,0,WATERGLASS);
        p.post(0,2,0,4,WARPED_PLANKS);
        p.put(0,3,0,SEA_LANTERN);
        for(int s:SIDES){
            p.post(4*s,1,1,5,WOOD);
            p.put(4*s,1,1,LOW);
            p.put(4*s,4,1,STRIPPED_DARK_OAK_LOG);
            p.put(4*s,5,1,MINT);
            p.post(3*s,2,0,4,WARPED_PLANKS);
            p.put(3*s,3,0,TEAL);
        }
        p.put(3,1,1,BARREL);
        p.put(2,1,1,trade==Use.SALMON?PACKED_ICE:BEAM);
        p.put(-2,1,1,STRIPPED_OAK_LOG);
        p.put(-2,2,1,SOUL_LANTERN);
        p.put(3,2,1,trade==Use.STEVEDORES?BARREL.defaultBlockState():trade==Use.SALMON?cargo(DEAD_BRAIN_CORAL):LANTERN.defaultBlockState());
        if(cut==1 || cut==3){
            awning(p,cut,WOOL.blue(),WOOL.lightBlue());
        }else{
            p.across(-3,5,1,3,WOOD);
            for(int s:SIDES)p.corbel(3*s,4,1,SPRUCE_STAIRS,NORTH);
        }
    }

    private static void gallery(Stonework p,Case q,Block leg){
        int ward=q.trade.ward();
        Block beam=switch(ward){case 0->DEEPSLATE_BRICKS;case 1->TEAL;case 2->MANGROVE_PLANKS;default->BEAM;};
        for(int u=-3;u<=3;u++){
            p.put(u,5,1,beam);
            p.post(u,6,0,9,u%3==0?leg:ward==3?PEARL:HONEY);
            if(Math.abs(u)==2)p.put(u,8,0,LIT);
        }
        switch(q.cut){
            case 0 -> {
                // An enclosed projecting window.
                for(int u=-2;u<=2;u++){
                    p.put(u,6,1,leg);
                    p.post(u,7,1,9,Math.abs(u)==2?leg:ward==0?FIREGLASS:WATERGLASS);
                    p.put(u,9,1,beam);
                    p.put(u,10,1,ward==2?BRICKS:beam);
                    if(u%2==0)p.put(u,10,2,ward==0?COPPER_ROSE:MINT);
                    else slab(p,u,10,2,SPRUCE_SLAB);
                    p.put(u,6,2,u==0?leg:beam);
                    if(u==0 || Math.abs(u)==2){
                        p.post(u,7,2,9,ward==1?TEAL:leg);
                        p.put(u,9,2,GOLD);
                    }
                }
            }
            case 1 -> {
                p.box(-3,5,1,3,5,2,leg);
                p.across(-3,6,2,3,ward==1?IRON_BARS:DARK_OAK_FENCE);
                for(int s:SIDES){
                    p.along(3*s,6,1,2,leg);
                    p.put(3*s,7,2,LANTERN);
                    p.put(3*s,7,1,ward==0?FLOWER_POT:POTTED_CORNFLOWER);
                    p.post(2*s,7,1,9,leg);
                }
                p.put(0,6,2,beam);
                p.put(0,7,2,ward==0?IRON_BARS:POTTED_RED_TULIP);
            }
            case 2 -> {
                // Shutters on pairs of windows and a climbing plant.
                for(int s:SIDES){
                    for(int u:new int[]{1,4}){
                        for(int y=6;y<=8;y++)p.put(u*s,y,1,OathholdStreetscape.trapdoor(
                            ward==0?DARK_OAK_TRAPDOOR:ward==1?BIRCH_TRAPDOOR:ward==2?MANGROVE_TRAPDOOR:WARPED_TRAPDOOR,NORTH,true));
                    }
                    p.across(Math.min(2*s,3*s),6,1,Math.max(2*s,3*s),MOSS_BLOCK);
                    p.leaf(3*s,7,1,ward==2?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                    p.put(2*s,7,1,ward==1?ALLIUM:POPPY);
                    p.put(3*s,9,1,beam);
                    p.put(2*s,9,1,beam);
                }
            }
            default -> {
                for(int u=-4;u<=4;u++){
                    boolean tall=Math.abs(u)==4;
                    p.put(u,6,1,tall?beam:leg);
                    p.put(u,9,1,beam);
                    slab(p,u,10,1,SPRUCE_SLAB);
                    if(tall){
                        p.post(u,7,1,9,leg);
                        p.put(u,8,1,GOLD);
                    }
                }
                if(ward==0){
                    p.post(-3,7,1,10,COPPER);
                    p.post(0,6,1,9,IRON_BARS);
                    p.across(-3,7,1,1,COPPER_ROSE);
                    p.post(2,6,1,9,COPPER_ROSE);
                }else if(ward==1){
                    p.box(-3,7,1,-2,8,1,BOOKSHELF);
                    p.box(2,7,1,3,8,1,BOOKSHELF);
                    p.put(0,7,1,POTTED_BAMBOO);
                }else if(ward==2){
                    for(int s:SIDES){
                        p.post(2*s,6,1,8,WOOL.magenta());
                        p.put(s,6,1,WOOL.orange());
                    }
                }else{
                    p.post(-3,6,1,8,OAK_PLANKS);
                    p.put(-2,7,1,STRIPPED_OAK_LOG);
                    p.post(3,6,1,8,WARPED_PLANKS);
                }
            }
        }
    }

    private static void upper(Stonework p,Case q,Block leg){
        int ward=q.trade.ward();
        int side=q.cut%2==0?-1:1;
        int x=4*side;
        Block tile=switch(ward){case 0->COPPER_ROSE;case 1->MINT;case 2->MANGROVE_PLANKS;default->WARPED_PLANKS;};
        if(ward!=0 && ward!=3){
            p.across(-3,11,1,3,leg);
            for(int t:new int[]{-3,0,3}){
                p.leaf(t,12,1,ward==1?AZALEA_LEAVES:CHERRY_LEAVES);
                p.leaf(t,11,2,FLOWERING_AZALEA_LEAVES);
                if(q.cut<2)p.leaf(t,10,2,ward==2?CHERRY_LEAVES:AZALEA_LEAVES);
            }
        }else{
            p.post(x,9,1,14,tile);
            p.post(x-side,13,1,14,tile);
            p.post(x-2*side,13,1,15,tile);
            p.put(x,10,1,leg);
            p.put(x,11,1,GOLD);
        }
        for(int u=-2;u<=2;u++){
            int y=14-Math.abs(u);
            p.put(u,y,0,u==0?LIT:ward==3?WATERGLASS:HONEY);
            if(u==0)p.put(0,14,1,BRASS);
        }
        p.along(-x,12,1,2,leg);
        p.lamp(-x,11,2,2,ward==3);
    }
}
