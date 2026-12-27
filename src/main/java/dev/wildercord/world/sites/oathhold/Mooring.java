package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

import static dev.wildercord.world.sites.oathhold.Slipway.*;

/** Two gangways. The first begins in the street, the second swings
 * across the front of the station to the airship's starboard gate.
 * No ladders or jumps between the orchard and the wheel. */
final class Mooring {
    private Mooring(){}

    static void build(Stonework p){
        for(int s:SIDES){
            for(int t:SIDES){
                office(p,s,t,RED,t>0?BARREL:CARTOGRAPHY_TABLE,s*t>0?TARTAN:COVE);
                shaft(p,s*10,1,-3+t*6,13,false);
                orange(p,s*15,1,t*8);
                if(t==1 && s>0)booth(p,s*14,15,SOUTH,TARTAN,HAY_BLOCK,BARREL,BARREL);
                else if(t<0)booth(p,s*11,-17,NORTH,WOOL.orange(),CRAFTING_TABLE,CHISELED_BOOKSHELF,PISTON);
            }
            for(int x:new int[]{-10,0,10}){
                var a=p.facade(x,0,s>0?3:-9,s>0?SOUTH:NORTH);
                p.post(x,1,s>0?3:-9,14,WHITE);
                p.put(x,2,s>0?3:-9,BRASS);
                p.put(x,10,s>0?3:-9,GOLD);
                if(x<10){
                    mould(a,5*s,5,0,5,3,5,TEAL);
                    mould(a,5*s,6,1,5,3,5,BRASS);
                    a.lamp(s*5,11,0,3,false);
                }
            }
            p.along(s*10,13,-9,3,BOND);
            p.along(s*10,14,-9,3,BRASS);
            p.across(-11,13,s>0?3:-9,11,SCARLET);
            p.across(-11,14,s>0?3:-9,11,POST);
            buoy(p,17*s,1,s<0?6:-9,s<0?28:19,PINE);
            pennant(p,17*s,s<0?27:18,s<0?7:-8,-s,TARTAN);
            table(p,s*6,-13,true);
        }
        ship(p);
        stairs(p);
    }

    private static void stairs(Stonework p){
        for(int x:new int[]{-14,-10,-6})for(int z:new int[]{9,13})goldPost(p,x,1,z,7,POST);
        p.box(-15,7,8,-5,7,13,RED);
        p.box(-15,8,8,-5,8,13,POST);
        p.frame(-15,9,8,-5,13,DARK_OAK_FENCE);
        p.across(-13,9,13,-11,AIR);
        p.along(-5,9,9,11,AIR);
        flight(p,-12,1,21,8,SPRUCE_STAIRS,BARK,DARK_OAK_FENCE);
        stanchion(p,-15,9,13,BARK);
        // The dock itself is a little arch. Cross east at the top
        // of the first flight then go due north between the bollards.
        shaft(p,7,1,10,17,true);
        p.box(6,17,2,8,17,13,BARK);
        p.box(5,18,2,9,18,13,ROPE);
        p.across(5,19,13,9,DARK_OAK_FENCE);
        p.along(9,19,2,13,DARK_OAK_FENCE);
        p.along(5,19,2,7,DARK_OAK_FENCE);
        for(int z:new int[]{4,8,12})stanchion(p,9,19,z,RED);
        for(int i=0;i<10;i++){
            int x=i-4,y=i+9;
            p.box(x,y-1,8,x,y-1,12,RED);
            p.box(x,y,9,x,y+3,11,AIR);
            for(int z=9;z<12;z++)p.stair(x,y,z,SPRUCE_STAIRS,EAST);
            for(int s:SIDES){
                int z=10+2*s;
                p.put(x,y,z,ROPE);
                p.put(x,y+1,z,DARK_OAK_FENCE);
                if(i==0 || i==9)stanchion(p,x,y+1,z,POST);
            }
        }
        p.along(6,19,9,11,AIR);
        p.across(6,19,2,8,AIR);
        p.across(6,19,3,8,AIR);
    }

    private static void ship(Stonework p){
        for(int y=14;y<=18;y++){
            int width=y-12,len=y-3;
            for(int i=-len;i<=len;i++){
                int r=width-max(0,abs(i)-len+5);
                if(r<0)continue;
                p.along(i,y,-3-r,-3+r,y==14 || y==17?BARK:y==18?ROPE:RED);
                for(int s:SIDES){
                    int z=-3+s*r;
                    p.put(i,y,z,y==18 || y==15?BRASS:POST);
                    if(y==18){
                        p.put(i,19,z,DARK_OAK_FENCE);
                        if(i%5==0 || abs(i)==15)stanchion(p,i,19,z,RED);
                    }
                }
            }
        }
        for(int s:SIDES){
            for(int t:SIDES){
                goldPost(p,9*s,19,-3+4*t,5,POST);
                p.put(9*s,24,-3+4*t,IRON_BARS);
                p.put(9*s,25,-3+4*t,GOLD);
                p.rib(9*s,25,-3+4*t,7*s,32,-3+5*t,DARK_OAK_FENCE);
            }
            p.across(-6,18,-3+3*s,6,POST);
            for(int i=-1;i<=1;i++)p.put(2*i-1,19,-3+4*s,BARREL);
        }
        // A warm cabin aft, a forward wheel and an open hatch in between.
        p.frame(-10,19,-6,-5,0,BARK);
        for(int s:SIDES){
            int z=-3+3*s;
            p.across(-10,20,z,-5,WATERGLASS);
            p.across(-10,21,z,-5,WATERGLASS);
            for(int i=-10;i<=-5;i+=5)goldPost(p,i,19,z,5,POST);
            p.across(-10,22,z,-5,BRASS);
            p.stair(-9,19,-3+s,BIRCH_STAIRS,WEST);
        }
        p.along(-10,20,-5,-1,WATERGLASS);
        p.along(-10,21,-5,-1,WATERGLASS);
        p.box(-5,19,-4,-5,21,-2,AIR);
        p.put(-9,19,-3,CARTOGRAPHY_TABLE);
        // Min's chart desk. The cherries took root in the cargo
        // hatch outside. Rei's kept the first stone in a pot here.
        p.put(-9,20,-4,LANTERN);
        p.put(-9,19,-4,BOOKSHELF);
        p.put(-9,19,-2,CHISELED_BOOKSHELF);
        p.put(-9,20,-2,POTTED_CHERRY_SAPLING);
        p.put(-8,19,-5,BOOKSHELF);
        p.put(-7,19,-5,BARREL);
        p.put(-6,19,-5,BOOKSHELF);
        p.put(-8,19,-1,RED);
        p.put(-7,19,-1,WOOL.orange());
        p.put(-6,19,-1,WHITE);
        for(int i=-8;i<=-6;i++){
            p.put(i,18,-3,WOOL.red());
            p.put(i,22,-1,BARK);
            p.put(i,22,-5,BARK);
            p.put(i,21,-1,i==-7?LINEN:TARTAN);
        }
        for(int i=0;i<4;i++)p.box(-11,23+i,-7+i,-4,23+i,1-i,i==0?BRASS:PINE);
        p.lamp(-7,23,-3,1,false);
        p.put(-7,24,-3,BARK);
        p.put(0,18,0,SEA_LANTERN);
        p.put(10,19,-3,LODESTONE);
        p.put(11,19,-3,POST);
        p.put(11,20,-3,BRASS);
        for(int j=0;j<4;j++){
            p.put(0,19,-4+j,CHISELED_TUFF_BRICKS);
            p.put(1,19,-4+j,TEAL);
        }
        p.box(0,19,-3,1,19,-2,AIR);
        p.put(0,19,-7,COMPOSTER);
        p.post(0,20,-7,24,CHERRY_LOG);
        p.rib(0,22,-7,-2,24,-8,CHERRY_LOG);
        p.rib(0,22,-7,2,25,-7,CHERRY_LOG);
        for(int dx=-3;dx<=3;dx++)for(int dz=-2;dz<=2;dz++){
            int k=abs(dx)+abs(dz);
            if(k>4)continue;
            int h=25+(abs(dx)%3==2?1:0)-abs(dz)/2;
            p.leaf(dx,h,-7+dz,CHERRY_LEAVES);
            if((dx+dz)%3==0)p.leaf(dx,h-1,-7+dz,CHERRY_LEAVES);
            if(k<3)p.leaf(dx,h+1,-7+dz,CHERRY_LEAVES);
        }
        for(int j:new int[]{-2,2})p.lamp(j,23,-6,1,false);
        p.put(-2,24,-6,CHERRY_LOG);
        p.put(2,24,-6,CHERRY_LOG);
        p.across(2,19,0,4,BARREL);
        p.put(3,20,0,LANTERN);
        p.put(-4,19,-1,CARTOGRAPHY_TABLE);
        p.put(-4,20,-1,LANTERN);
        p.put(-4,19,-5,BARREL);
    }
}
