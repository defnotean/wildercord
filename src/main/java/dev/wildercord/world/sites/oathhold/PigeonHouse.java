package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

/** Pennyweight Post. Stone stairs climb beside the sorting room.
 * Look in through the gable below the belfry to see the letter lift. */
final class PigeonHouse {
    private PigeonHouse(){}
    static void build(Stonework p){
        for(var d:FACES)wall(p.facade(0,0,0,d));
        floors(p);
        spires(p);
        counters(p);
        perches(p);
    }

    private static void wall(Stonework a){
        a.box(-8,1,8,8,21,8,LOW);
        for(int h:new int[]{1,7,10,15,19,21})a.across(-8,h,8,8,h==7?BRASS:ASHLAR);
        arch(a,0,1,8,2,4,3,1,ASHLAR,BOND);
        for(int s:SIDES){
            for(int x:new int[]{5,8}){
                a.post(s*x,1,9,21,ASHLAR);
                for(int j:new int[]{1,6,8,10,15,19,21})a.put(s*x,j,9,j==15?BRASS:CHISELED_STONE_BRICKS);
            }
            a.box(7*s-1,22,6,7*s+1,37,8,ASHLAR);
            a.post(6*s,22,7,38,LOW);
            a.post(6*s,20,8,37,BOND);
            a.post(7*s,23,9,32,LOW);
            a.post(5*s,22,8,35,BOND);
            a.put(6*s,29,9,LIT);
            a.put(6*s,28,9,GOLD);
            a.put(6*s,30,9,BRASS);
            a.post(6*s,3,8,5,HONEY);
        }
        for(int u=-3;u<=3;u++)a.rib(u,20,9,u,24-abs(u),9,BRICKS);
        a.across(-7,10,9,7,POST);
        a.across(-7,19,9,7,POST);
        a.across(-7,20,9,7,ASHLAR);
        lancet(a,0,12,8,4,3,3,HONEY,FIREGLASS);
        a.put(0,10,10,BRASS);
        a.lamp(0,9,10,1,false);
        a.across(-5,22,8,5,DARK_OAK_FENCE);
        for(int i=-4;i<=4;i++){
            int h=32+profile(i,5,5);
            a.post(i,h,8,39,ASHLAR);
            a.put(i,h,9,PALE);
            a.put(i,h+1,9,BRASS);
        }
        mould(a,0,22,9,5,10,5,WHITE);
        for(int i=-6;i<=6;i++){
            int h=46-abs(i);
            a.post(i,38,8,h,RED);
            a.put(i,h,9,IRON);
            a.put(i,h+1,9,BRICKS);
            a.put(i,h+2,9,RED);
        }
        wheel(a,0,41,9,3,5,true);
        a.put(0,47,9,GOLD);
    }

    private static void floors(Stonework p){
        for(int y:new int[]{0,10,19,21}){
            p.box(-7,y,-7,7,y,7,SPRUCE_PLANKS);
            p.frame(-6,y,-6,6,6,POST);
            p.frame(-3,y,-3,3,3,BARK);
        }
        // Light falls from the belfry through a coloured glass floor.
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
            p.put(i,21,j,i==0 || j==0?GOLD:PEARL);
            p.put(i,19,j,PEARL);
        }
        for(int i=0;i<=9;i++){
            int z=5-i;
            for(int x=4;x<=6;x++){
                p.post(x,1,z,i,PLATE);
                p.stair(x,i+1,z,STONE_BRICK_STAIRS,NORTH);
                p.post(x,i+2,z,17,AIR);
            }
            p.post(7,1,z,i+1,ASHLAR);
            p.put(3,i+1,z,POST);
            p.put(3,i+2,z,DARK_OAK_FENCE);
        }
        // A desk of pigeonholes on the landing, looking out onto
        // three arched windows. The fourth faces the stairs.
        for(var d:new Direction[]{NORTH,WEST,SOUTH}){
            var a=p.facade(0,10,0,d);
            a.box(-3,1,3,3,1,4,OAK);
            for(int i=-3;i<=3;i++){
                a.put(i,2,4,i%3==0?LANTERN:i==2?BOOKSHELF:BARREL);
                a.put(i,1,3,i==0?CARTOGRAPHY_TABLE:POST);
            }
            a.put(0,2,3,FLOWER_POT);
            a.lamp(0,8,3,3,false);
        }
        // Leave the east ends of the two sorting desks open. From
        // the north landing the other side of the room is a stairwell.
        p.box(1,11,-4,2,13,-3,AIR);
        p.box(1,11,3,2,13,4,AIR);
        p.along(3,11,-2,2,DARK_OAK_FENCE);
        p.post(0,16,0,18,IRON_CHAIN);
        p.put(0,15,0,LIT);
        p.put(0,14,0,COPPER);
    }

    private static void spires(Stonework p){
        for(int s:SIDES)for(int t:SIDES){
            int x=7*s,z=7*t;
            needle(p,x,38,z,2,s==t?10:7,RED,IRON);
        }
        p.box(-7,38,-7,7,39,7,POST);
        p.across(-7,37,0,7,POST);
        p.along(0,37,-7,7,OAK);
        p.post(0,34,0,37,IRON_CHAIN);
        p.put(0,36,0,SEA_LANTERN);
        needle(p,0,40,0,8,18,RED,IRON);
        pennant(p,0,59,0,1,TARTAN);
    }

    private static void counters(Stonework p){
        for(int s:SIDES){
            p.box(-6,1,3*s-1,-3,1,3*s+1,OAK);
            for(int x=-6;x<=-3;x++){
                p.put(x,1,3*s,x==-4?CARTOGRAPHY_TABLE:BARREL);
                p.put(x,2,3*s,x==-4?FLOWER_POT:x==-3?LANTERN:BOOKSHELF);
            }
            p.lamp(-3,9,3*s,3,false);
            p.put(3*s,1,10,OAK);
            p.put(4*s,1,10,POST);
            p.put(3*s,2,10,BRASS);
            p.put(4*s,2,10,COPPER);
            table(p,15*s,14,false);
            basket(p,15*s,18,s>0);
            basket(p,17*s,11,s<0);
            // A mail cart backed up at each side window.
            var a=p.facade(13*s,0,0,s<0?WEST:EAST);
            a.box(-2,2,-1,2,2,1,POST);
            for(int t:SIDES)for(int u:SIDES){
                a.put(t*2,1,u,DARK_OAK_LOG);
                a.put(t*2,1,u*2,GRINDSTONE);
                a.put(t*2,3,u,BARREL);
            }
            a.put(0,3,0,HAY_BLOCK);
            a.put(1,3,0,WOOL.white());
            a.put(1,4,0,RED);
            a.put(-1,3,0,CRAFTING_TABLE);
            a.put(-1,4,0,LANTERN);
        }
    }

    static final int[][] DOVES={{-12,16,10},{13,25,9},{-12,32,-3},{9,16,-13},{-7,23,-12},
        {-14,10,-12},{14,12,-8},{3,12,13},{-8,28,12},{10,36,-7}};

    private static void perches(Stonework p){
        for(int i=0;i<DOVES.length;i++){
            int[] station=DOVES[i];
            int x=station[0],y=station[1],z=station[2];
            int a=clamp(x,-7,7),b=clamp(z,-7,7);
            p.post(x,1,z,y,OAK);
            p.put(x,1,z,CHISELED_STONE_BRICKS);
            p.put(x,2,z,COPPER);
            p.rib(a,y-6,b,x,y-1,z,POST);
            p.rib(a,y-2,b,x,y-2,z,OAK);
            p.put(x,y-3,z,GOLD);
            var q=p.facade(x,y,z,z>0?SOUTH:NORTH);
            q.box(-2,0,-2,2,0,2,OAK);
            q.box(-2,1,-1,2,3,1,i%3==0?SPRUCE_PLANKS:BIRCH_PLANKS);
            q.across(-2,2,1,2,IRON);
            for(int j:new int[]{-2,0,2}){
                q.post(j,1,1,3,POST);
                q.put(j,0,2,BRASS);
            }
            q.ledge(-1,1,2,SPRUCE_SLAB);
            q.ledge(1,1,2,SPRUCE_SLAB);
            for(int j=-3;j<=3;j++){
                int top=6-abs(j);
                q.post(j,4,1,top,OAK);
                q.box(j,top,-2,j,top+1,2,RED);
                q.put(j,top,2,BRICKS);
            }
            q.put(0,8,0,GOLD);
            q.lamp(0,-1,2,2,false);
        }
    }
}
