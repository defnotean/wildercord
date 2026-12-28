package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

import net.minecraft.world.item.DyeColor;

/** The west door is the new entrance to an existing house. The high
 * stair still serves both rooms and the old front door remains open.
 * The boat and the book use the foundations already in their courts. */
final class Turnkey {
    private Turnkey(){}
    private static final Block TIMBER=STRIPPED_DARK_OAK_LOG;
    static final Block KEY=CHISELED_COPPER.waxed().weathered();
    static final CivicPlan LODGE=new CivicPlan(Turnkey::lobby,true);
    static final CivicPlan BOAT=new CivicPlan(Turnkey::dock,true);
    static final CivicPlan PAPER=new CivicPlan(Turnkey::books,true);

    static void place(OathholdCanvas c){
        if(c.intersects(-280,263,-273,277)){
            LODGE.place(c);
            c.bed(-274,7,272,DyeColor.RED,WEST);
            c.bed(-274,7,269,DyeColor.CYAN,WEST);
            c.lecternBook(-275,1,267,SOUTH,"A Room With A View","Novey Reed",List.of(
                "Room one faces the chimney. Room two faces the same chimney from a slightly different angle. I always give people the choice.",
                "That morning we took the carpet off the floor to carry a man up from the steps. The dog walked beside us the whole way.",
                "We washed the carpet, rolled it up and took it to the wrong room. There was a little girl inside. Fast asleep. She has a key now too."));
        }
        if(c.intersects(342,-35,351,-22))BOAT.place(c);
        if(c.intersects(-38,-454,-30,-447))PAPER.place(c);
    }
    private static void lobby(Stonework plan){
        var p=plan.facade(-276,0,270,WEST);
        for(int u=-6;u<=6;u++){
            int a=abs(u);
            if(a<=1){
                p.post(u,1,0,3,AIR);
                p.put(u,0,0,a==0?COPPER:TIMBER);
                p.put(u,4,0,a==0?AIR:STRIPPED_SPRUCE_LOG);
                p.put(u,5,0,a==0?LIT:TIMBER);
                p.put(u,0,-1,a==0?DYED_TERRACOTTA.red():BRASS);
            }
            if(a==6){
                p.put(u,1,3,CHISELED_SANDSTONE);
                p.leaf(u,2,3,FLOWERING_AZALEA_LEAVES);
                p.put(u,3,3,POTTED_PINK_TULIP);
                continue;
            }
            for(int w=1;w<=4;w++){
                p.put(u,0,w,a==5 || w==4?BOND:a==0?DYED_TERRACOTTA.red():a==1?BRASS:PALE);
                boolean rim=a==5 || w==4;
                p.put(u,5,w,rim?TIMBER:(a+w)%4==0?LIT:STRIPPED_SPRUCE_LOG);
                p.put(u,6,w,rim?TEAL:MINT);
                if(!rim && w<3)p.put(u,7,w,TEAL);
            }
            if(a<4){
                p.put(u,5,4,WOOL.red());
                p.put(u,6,4,a==0?KEY:TEAL);
                p.put(u,7,3,MINT);
            }
        }
        for(int s:SIDES){
            p.post(s*2,1,0,5,TIMBER);
            p.put(s*2,1,0,CHISELED_STONE_BRICKS);
            p.put(s*2,2,0,KEY);
            p.put(s*2,4,0,COPPER);
            p.post(s*4,1,3,7,TEAL);
            p.put(s*4,1,3,TUFF_BRICKS);
            p.put(s*4,2,3,COPPER);
            p.put(s*4,4,3,MINT);
            p.put(s*4,5,3,BRASS);
            p.put(s*4,6,3,COPPER);
            p.put(s*4,8,3,GOLD);
            p.put(s*4,5,4,COPPER);
            p.put(s*5,5,4,BRASS);
            p.lamp(3*s,5,2,1,false);
            p.put(3*s,0,3,LIT);
            p.put(5*s,1,3,SMOOTH_SANDSTONE);
            p.leaf(5*s,2,3,AZALEA_LEAVES);
            p.corbel(3*s,4,3,DARK_OAK_STAIRS,s<0?WEST:EAST);
        }
        p.put(0,7,3,COPPER);
        p.lamp(0,5,1,1,false);
        // Room for two guests and their luggage on the existing floor.
        p.put(0,7,-1,BARREL);
        p.put(1,7,-1,BARREL);
        p.put(1,8,-1,LANTERN);
        p.put(4,7,-1,BARREL);
        p.put(4,8,-1,POTTED_OXEYE_DAISY);
        p.put(1,10,-1,SPRUCE_SLAB);
        p.put(0,10,-1,LIT);
        for(int r:new int[]{-1,2}){
            p.put(r,10,-1,r<0?WOOL.cyan():WOOL.red());
            p.put(r,10,-2,SMOOTH_SANDSTONE_SLAB);
        }
        p.put(2,1,2,STRIPPED_MANGROVE_LOG);
        p.put(2,1,3,STRIPPED_MANGROVE_LOG);
        p.put(2,2,3,LANTERN);
    }
    private static void dock(Stonework p){
        for(int s:SIDES){
            int x=346+s*2;
            for(int z=-32;z<=-25;z++){
                p.put(x,2,z,z==-32 || z==-25?TIMBER:STRIPPED_SPRUCE_LOG);
                p.put(x,3,z,(z+33)%3==0?TIMBER:SPRUCE_PLANKS);
            }
            p.put(x,3,-29,KEY);
            p.put(x,4,-32,DARK_OAK_SLAB);
            p.put(x,4,-25,DARK_OAK_SLAB);
            p.put(346+s,4,-24,SPRUCE_FENCE);
            p.put(346+s,4,-33,COPPER);
            for(int z:new int[]{-31,-26})p.put(x,4,z,SPRUCE_FENCE);
            p.put(x,10,-29,COPPER);
        }
        p.put(346,3,-33,SPRUCE_PLANKS);
        p.put(346,4,-33,KEY);
        p.put(346,3,-24,SPRUCE_PLANKS);
        p.put(346,4,-24,LIT);
        p.post(346,5,-24,8,TIMBER);
        p.put(346,12,-29,GOLD);
        p.put(346,9,-24,COPPER);
    }
    private static void books(Stonework p){
        for(int z=-453;z<=-448;z++){
            p.put(-34,5,z,z==-453 || z==-448?KEY:STRIPPED_SPRUCE_LOG);
            p.put(-35,5,z,SPRUCE_SLAB);
        }
        for(int z:new int[]{-453,-448}){
            p.post(-35,2,z,4,TIMBER);
            p.put(-35,5,z,BRASS);
            p.put(-35,6,z,LANTERN);
        }
        p.put(-34,5,-450,LIT);
    }
}
