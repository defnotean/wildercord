package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The caravan unfolds into the space between the two old trees.
 * A low grass apron, a cut from the local landscape and a printing
 * bench on each side. Keep both the footway and wall ramp clear. */
final class WildBooth {
    private WildBooth(){}
    static final Block SEAL=CHISELED_TUFF;
    private static final Block OAK=STRIPPED_DARK_OAK_LOG,PAINT=STRIPPED_MANGROVE_LOG;
    private record Region(Block earth,Block cliff,Block tile,Block light,Block leaves,Block cloth){}
    private static Region region(WildCamp g){
        return switch(g){
            case STAG -> new Region(MOSS_BLOCK,DARK_PRISMARINE,TEAL,SEA_LANTERN,SPRUCE_LEAVES,WOOL.cyan());
            case HARE -> new Region(SNOW_BLOCK,PACKED_ICE,BLUE_ICE,SEA_LANTERN,CHERRY_LEAVES,WOOL.lightBlue());
            case HEDGE -> new Region(PODZOL,DYED_TERRACOTTA.red(),BRASS,LIT,AZALEA_LEAVES,WOOL.orange());
            case MOTH -> new Region(MOSS_BLOCK,INDIGO,AMETHYST_BLOCK,PEARLESCENT_FROGLIGHT,
                FLOWERING_AZALEA_LEAVES,WOOL.magenta());
            case FOX -> new Region(CUT_SANDSTONE,RED_SANDSTONE,COPPER,LIT,ACACIA_LEAVES,WOOL.red());
            case MOSS -> new Region(MOSS_BLOCK,MUD_BRICKS,PRISMARINE,VERDANT_FROGLIGHT,MANGROVE_LEAVES,WOOL.lime());
        };
    }
    static void draw(Stonework avenue,GateRoad road){
        for(var g:WildCamp.ALL)if(g.road==road){
            var p=avenue.facade(g.hand*39,0,930,g.hand<0?
                net.minecraft.core.Direction.EAST:net.minecraft.core.Direction.WEST);
            stage(p,g,region(g));
        }
    }
    private static void stage(Stonework p,WildCamp g,Region c){
        for(int x=-6;x<=6;x++){
            int a=abs(x);
            for(int z=-6;z<=2;z++){
                Block soft=(x*13+z*19+x*z)%5!=0?c.earth:switch(g){
                    case HARE->WHITE;
                    case FOX->SANDSTONE;
                    case HEDGE->ROOTED_DIRT;
                    default->GRASS_BLOCK;
                };
                p.put(x,1,z,z==2?x%2==0?c.tile:OAK:a==6 || z== -6?c.cliff:soft);
                if(g.raised() && a<=4 && z>=-3 && z<=1)
                    p.put(x,2,z,a==4 && z==1?c.tile:z== -3 && a%2==0?c.light:soft);
            }
            p.put(x,1,3,a==5 || a==1?c.light:PALE);
            p.put(x,1,4,a==5 || a==1?BRASS:OAK);
            if(a==0)p.put(x,1,4,SEAL);
            if(a>0 && a!=4)p.ledge(x,2,2,a==6?DARK_OAK_SLAB:SPRUCE_SLAB);
            if(a==6 || a==1)p.put(x,2,2,a==6?c.tile:GOLD);
            relief(p,g,c,x);
        }
        p.put(0,2,2,CARTOGRAPHY_TABLE);
        for(int s:SIDES){
            p.post(6*s,2,-4,7,OAK);
            p.post(6*s,2,0,6,PAINT);
            p.put(6*s,3,0,BRASS);
            p.put(6*s,5,0,c.light);
            p.put(6*s,6,0,GOLD);
            p.along(6*s,6,-4,-1,c.tile);
            p.lamp(6*s,5,-2,1,g==WildCamp.HARE || g==WildCamp.MOTH);
            p.put(5*s,2,-2,c.cliff);
            p.put(5*s,3,-2,FLOWER_POT);
            p.put(5*s,2,1,c.tile);
            p.put(5*s,3,1,LANTERN);
            p.ledge(6*s,2,3,SPRUCE_SLAB);
            bench(p,s,c,g);
        }
    }
    private static void relief(Stonework p,WildCamp g,Region c,int x){
        int a=abs(x);
        int peak=switch(g){
            case STAG->a==3?12:a==5?9:8-a/3;
            case HARE->x<0?11-a/2:a==4?10:8;
            case HEDGE->a==6?7:12-a/2;
            case MOTH->a<2?8:12-abs(a-4);
            case FOX->a<=2?8:a==6?7:a==4?12:11;
            case MOSS->a==0?11:a==6?7:10-a/3;
        };
        p.post(x,2,-6,peak,c.cliff);
        p.post(x,4,-6,peak-1,g==WildCamp.HARE?BLUE:a%3==0?NIGHT:DARK);
        p.put(x,peak,-6,PAINT);
        p.put(x,peak+1,-6,a==0?GOLD:c.tile);
        p.put(x,peak,-5,a%2==0?c.cloth:WOOL.white());
        p.ledge(x,peak,-4,SPRUCE_SLAB);
        if(a==0 || a==4)p.put(x,peak+2,-6,LANTERN);
        if(a>=4){
            p.post(x,2,-5,5+(a%2),a==6?OAK:c.tile);
            p.post(x,2,-4,3+(a%2),c.cliff);
            p.put(x,2,-3,c.earth);
            if(a==4)p.put(x,3,-3,c.light);
        }
        if(a==6){
            p.post(x,2,-5,peak,OAK);
            p.put(x,5,-5,BRASS);
        }
        // Silhouettes of each habitat flank the moving picture.
        switch(g){
            case STAG->{
                if(a==3 || a==5){
                    p.post(x,2,-5,peak-2,OAK);
                    p.put(x,peak-1,-5,c.light);
                    int top=a==3?9:7;
                    for(int y=top-3;y<=top;y++)
                        for(int j=-1;j<=1;j++)if(y<top || j==0)p.leaf(x+j,y,-4,c.leaves);
                }
            }
            case HARE->{
                int h=x<0?12-abs(x+3)*2:9-abs(x-4)*2;
                p.post(x,2,-5,max(2,h-3),c.cliff);
                if(h>=6){
                    p.put(x,h-2,-5,SNOW_BLOCK);
                    p.put(x,h-1,-5,WHITE);
                }
                if(a==5)p.post(x,4,-3,6,BLUE_ICE);
            }
            case HEDGE->{
                if(a==4 || a==5)p.post(x,3,-5,8,OAK);
                p.put(x,peak-1,-5,a%2==0?WOOL.red():WOOL.orange());
                if(a>2)p.put(x,peak-2,-4,a%2==1?c.cloth:BRASS);
                if(a==3)p.put(x,peak-3,-4,c.light);
            }
            case MOTH->{
                if(a==3 || a==5){
                    p.post(x,peak-4,-4,peak-1,c.tile);
                    p.put(x,peak-4,-4,c.light);
                    p.put(x,peak-5,-4,WATERGLASS);
                }
                if(a==4){
                    p.post(x,4,-4,8,TEAL);
                    p.put(x,9,-4,SEA_LANTERN);
                }
            }
            case FOX->{
                int h=a==6?6:a==5?7:a==4?10:a==3?8:a==2?4:3;
                p.post(x,2,-5,h,DYED_TERRACOTTA.red());
                p.put(x,h,-5,RED_SANDSTONE);
                if(h>6){
                    p.put(x,h-1,-5,BRASS);
                    p.put(x,h-2,-5,CUT_RED_SANDSTONE);
                    p.put(x,h-3,-5,DYED_TERRACOTTA.orange());
                }
            }
            case MOSS->{
                if(a>=2)p.leaf(x,peak-1,-5,c.leaves);
                if(a==3 || a==5){
                    p.post(x,3,-4,a==5?7:5,MUSHROOM_STEM);
                    for(int j=-1;j<=1;j++)p.put(x+j,a==5?8:6,-4,RED_MUSHROOM_BLOCK);
                }
                if(a==2 || a==6)p.leaf(x,peak-2,-5,c.leaves);
            }
        }
        if(a<3){
            p.put(x,2,-5,c.tile);
            p.put(x,peak-1,-6,a==0?c.light:BRASS);
        }
    }
    private static void bench(Stonework p,int s,Region c,WildCamp g){
        for(int i=8;i<=13;i++){
            int x=i*s;
            p.along(x,1,-6,-1,i%2==1?OAK:SPRUCE_PLANKS);
            p.post(x,2,-6,5,i==8 || i==13?OAK:c.cliff);
            p.put(x,3,-6,i==10?c.light:BOOKSHELF);
            p.put(x,2,-4,i==10?CARTOGRAPHY_TABLE:BARREL);
            p.put(x,2,-3,i==10?c.tile:OAK);
            int roof=i>=10 && i<=11?7:6;
            p.along(x,roof,-6,-3,i%2==0?c.cloth:WOOL.white());
            p.put(x,roof-1,-3,c.tile);
            if(i==8 || i==13){
                p.post(x,2,-3,5,PAINT);
                p.put(x,4,-3,GOLD);
            }
        }
        p.put(9*s,3,-3,s<0?FLOWER_POT:LANTERN);
        p.put(12*s,3,-3,s<0?LANTERN:BOOKSHELF);
        p.lamp(10*s,5,-3,1,g==WildCamp.STAG);
    }
}
