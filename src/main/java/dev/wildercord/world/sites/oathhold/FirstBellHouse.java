package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The house where the ferry dogs learn the sound of the first bell.
 * The frontage looks east, away from the palace stairs. The rear
 * follows the edge of the stonework without cutting into the stair. */
final class FirstBellHouse {
    private FirstBellHouse(){}
    static final int X=16,Z=-27;
    static final Block POST=STRIPPED_DARK_OAK_LOG, BEAM=STRIPPED_SPRUCE_LOG, ROPE=STRIPPED_MANGROVE_LOG;
    static final Block TAG=CHISELED_COPPER.waxed().oxidized();
    static final Block BELL=CHISELED_COPPER.waxed().unaffected();
    private static final Block WHITEWASH=SMOOTH_SANDSTONE, DAWN=PEARLESCENT_FROGLIGHT;
    static final CivicPlan HOUSE=new CivicPlan(FirstBellHouse::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(13,-34,30,-18))return;
        HOUSE.place(c);
        c.lecternBook(16,1,-31,EAST,"The First Bell","Mara Fen",List.of(
            "People ask how a dog can tell the first bell from the second. First you must get the dog to tell the bell from a saucepan.",
            "The first bell means a person in the water. Take a line. Swim straight to them. Wait for the hand on the collar.",
            "The second means they are aboard. The whole street takes a breath. Then we put the saucepan back on.",
            "Last night a little dog rang the first bell with a stick. He had seen my reflection in the drinking trough. We fetched the line anyway."));
    }

    private static void build(Stonework plan){
        var p=plan.facade(X,0,Z,EAST);
        for(int x=-6;x<=6;x++){
            int a=abs(x);
            for(int z=-3;z<=12;z++){
                int b=abs(z-7);
                if(z>=4 && b>3 && a>4)continue;
                if(z>=4 && a>=6)continue;
                Block floor=z<=3?(a==6 || z==3?POST:(a+z)%4!=0?SPRUCE_PLANKS:OAK_PLANKS):
                    a+b==6?COPPER:a+b==5?TEAL:a+b==4?BOND:a+b<4?PALE:
                    (x*19-z*5)%7==0?ANDESITE:STONE_BRICKS;
                p.put(x,0,z,floor);
            }
            p.post(x,1,-3,5,a%3==0?POST:a<2?ROPE:WHITEWASH);
            p.along(x,5,-3,3,SPRUCE_PLANKS);
            p.put(x,5,3,POST);
            if(a>3)continue;
            int e=8-Math.max(0,a-1);
            p.post(x,6,3,e,WHITEWASH);
            p.put(x,6,3,a<3?DYED_TERRACOTTA.red():WHITEWASH);
            p.put(x,e,4,COPPER);
            p.put(x,e,3,BEAM);
            p.along(x,e,-3,2,a==3?TEAL:POST);
            p.put(x,e+1,4,CUT_RED_SANDSTONE_SLAB);
            if(a==3)continue;
            p.along(x,6,-3,1,MINT);
            p.along(x,7,-3,1,TEAL);
        }
        p.across(-2,1,3,2,BEAM);
        p.put(0,1,3,TAG);
        p.put(0,5,3,BELL);
        p.put(0,6,4,GOLD);
        p.put(0,0,7,BELL);
        p.put(0,0,11,TAG);
        p.put(0,4,-3,DAWN);
        for(int s:SIDES){
            wing(p,s);
            p.put(2*s,1,-2,BARREL);
            p.put(2*s,2,-2,LANTERN);
            p.put(4*s,5,-1,LIT);
            p.put(3*s,0,7,LIT);
            p.put(s*5,0,7,MINT);
            // The two paths behind the counter are open right to the road.
            p.put(4*s,0,3,BOND);
            p.put(3*s,1,4,SMOOTH_SANDSTONE);
            p.leaf(3*s,2,4,FLOWERING_AZALEA_LEAVES);
            p.put(5*s,1,4,CHISELED_SANDSTONE);
            p.leaf(5*s,2,4,AZALEA_LEAVES);
            p.put(s*5,3,4,POTTED_ORANGE_TULIP);
            p.corbel(2*s,4,3,DARK_OAK_STAIRS,s<0?WEST:EAST);
            p.put(3*s,5,4,GOLD);
            p.lamp(s*3,5,2,2,false);
        }
        p.put(5,1,1,WOOL.white());
        p.put(5,1,2,WOOL.red());
        p.put(-5,1,0,CRAFTING_TABLE);
    }
    private static void wing(Stonework p,int s){
        int x=s*6;
        for(int z=-2;z<=2;z++){
            p.put(x,1,z,BEAM);
            if(z==-1 || z==2)p.post(x,1,z,4,POST);
            else p.post(x,2,z,4,z==0?PEARL:WHITEWASH);
        }
        for(int u:new int[]{3,6}){
            p.post(u*s,1,3,5,POST);
            p.put(u*s,1,3,CHISELED_STONE_BRICKS);
            p.put(u*s,4,3,BEAM);
            p.put(u*s,5,3,GOLD);
        }
        p.post(3*s,1,-1,4,BEAM);
        p.along(x,5,-3,4,POST);
        p.put(s*5,4,3,POST);
        p.put(4*s,4,3,LIT);
        p.lamp(x,5,4,1,false);
        for(int u=3;u<=7;u++){
            int h=u==7?5:u==6?6:u==5?8:7;
            p.along(u*s,h,-3,4,u==5?MINT:TEAL);
            p.along(u*s,h-1,-2,3,DARK_PRISMARINE);
            p.put(u*s,h,4,COPPER);
            if(u==7)p.along(u*s,h+1,-3,4,PRISMARINE_BRICK_SLAB);
            if(u==4 || u==6)for(int z=-3;z<=4;z++)
                p.stair(s*u,h+1,z,DARK_PRISMARINE_STAIRS,(u==4)==(s>0)?EAST:WEST);
        }
        int cap=s*5;
        p.post(cap,6,2,9,MINT);
        p.post(cap,9,1,10,TEAL);
        p.post(cap,8,3,9,DARK_PRISMARINE);
        p.put(cap,9,4,COPPER);
        p.put(cap,10,2,COPPER);
        p.put(cap,11,2,GOLD);
        p.put(cap,12,2,LIGHTNING_ROD.waxed().unaffected());
        p.put(cap,9,3,LIT);
    }
}
