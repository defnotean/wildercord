package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;

/** Furnish the empty street face of the four old kiosks. All
 * kitchen furniture ends before paving 21, stairs 22 and road 23.
 * Pitch coordinates face the street. Recess both work surfaces
 * by half a block. Even the shortest cook can see over the pan. */
final class SideKitchen {
    private SideKitchen(){}
    static Block silk(SchoolDish dish){
        return switch(dish){
            case EMBER -> WOOL.red();          case IRON -> WOOL.gray();
            case THUNDER -> WOOL.yellow();     case CRIMSON -> WOOL.magenta();
            case STARLIT -> WOOL.blue();       case HOURGLASS -> WOOL.orange();
            case ECHO -> WOOL.purple();        case VENOM -> WOOL.lime();
            case DAWN -> WOOL.orange();        case VERDANT -> WOOL.green();
            case DUNE -> WOOL.yellow();        case GALE -> WOOL.lightBlue();
            case TIDE -> WOOL.cyan();          case RIME -> WOOL.lightBlue();
            case HOLLOW -> WOOL.black();       case STONE -> WOOL.lightGray();
        };
    }
    static void build(Stonework plot,GuildSquare square,int corner){
        var f=StreetCook.at(square,corner);
        var p=plot.facade(f.counterX()-square.x(),0,f.counterZ()-square.z(),f.side()>0?SOUTH:NORTH);
        var silk=silk(f.dish());
        int mode=f.kind();
        for(int x=-3;x<=3;x++){
            p.put(x,0,-1,x==0?LIT:SPRUCE_PLANKS);
            p.put(x,0,0,STRIPPED_DARK_OAK_LOG);
            p.put(x,1,0,switch(x){
                case -3,3 -> GOLD;
                case -2 -> CUT_COPPER_SLAB.waxed().unaffected();
                case 0 -> STRIPPED_MANGROVE_WOOD;
                case 2 -> POLISHED_BLACKSTONE_SLAB;
                default -> SPRUCE_SLAB;
            });
        }
        for(int s:SIDES){
            int x=s*4;
            // Bring the two jambs forward to the counter. Delivery
            // baskets pass either way behind it without vaulting a slab.
            p.put(x,0,-1,s<0?COPPER:BRASS);
            p.put(x,3,-1,mode==2?GOLD:BRASS);
            p.put(x,4,-1,silk);
            p.post(x,1,0,5,mode==1?STRIPPED_BIRCH_LOG:DARK_OAK_LOG);
            p.put(x,1,0,mode==3?CHISELED_TUFF_BRICKS:COPPER);
            p.put(x,3,0,s<0?SHROOMLIGHT:mode==1?HONEYCOMB_BLOCK:SEA_LANTERN);
            p.put(x,4,0,silk);
        }
        p.across(-4,5,-1,4,STRIPPED_DARK_OAK_WOOD);
        p.put(0,5,-1,SEA_LANTERN);
        switch(mode){
            case 0 -> { // Red grill, a deep squared jamb and flue
                for(int x=-4;x<=4;x++){
                    p.along(x,6,-1,0,Math.abs(x)==4?BRICKS:silk);
                    if(x%2==0)p.put(x,5,0,WOOL.white());
                }
                p.post(-3,7,-1,8,BRICKS);
                p.put(-3,9,-1,BRASS);
                p.put(-3,10,-1,CAMPFIRE);
            }
            case 1 -> { // A tea garden with an open pergola
                for(int x=-4;x<=4;x++){
                    p.put(x,6,-1,x%2==0?CHERRY_LEAVES:AZALEA_LEAVES);
                    if(x%3==0)p.leaf(x,7,-1,FLOWERING_AZALEA_LEAVES);
                }
                for(int s:SIDES){
                    p.put(4*s,5,0,CHERRY_LOG);
                    p.put(4*s,4,0,silk);
                }
            }
            case 2 -> { // Steamer on a copper stove
                for(int x=-4;x<=4;x++){
                    p.put(x,6,-1,Math.abs(x)<2?COPPER:silk);
                    p.put(x,5,0,Math.abs(x)%3==1?WOOL.white():silk);
                }
                p.across(-1,7,-1,1,TEAL);
                p.put(0,8,-1,LIT);
            }
            default -> { // Fan-shaped confectioner's canopy
                for(int x=-4;x<=4;x++){
                    int y=6+(4-Math.abs(x))/2;
                    p.along(x,y,-1,0,x%2==0?silk:WOOL.white());
                    p.put(x,y-1,-1,STRIPPED_SPRUCE_WOOD);
                    if(x%2==0)p.put(x,y-1,0,GOLD);
                }
            }
        }
    }
}
