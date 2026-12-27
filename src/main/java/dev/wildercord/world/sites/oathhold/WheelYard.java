package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

/** The revolving drum has its axle at (0,23,0) above the city datum.
 * The trestles are five blocks from the rotation plane, outside all
 * twelve coaches, even at the top of their travel. */
final class WheelYard {
    private WheelYard(){}

    static void build(Stonework p){
        for(int s:SIDES){
            trestle(p.facade(0,0,0,s<0?NORTH:SOUTH));
            for(int t:SIDES){
                var a=p.facade(13*s,0,13*t,t<0?SOUTH:NORTH);
                booth(a,s==t);
                basket(p,18*s,13*t,s>0);
                basket(p,13*s,18*t,t<0);
            }
        }
        // The shaft and its two bosses are stationary.
        p.along(0,22,-7,7,IRON_BLOCK);
        p.put(0,22,0,SEA_LANTERN);
        // North to leave and south to board. Crossing here stays level.
        for(int x=-6;x<=6;x++)for(int z=-8;z<=8;z++)
            p.put(x,0,z,abs(x)==6?OAK:abs(z)==8?COPPER:abs(x)==3?DARK_OAK_PLANKS:SPRUCE_PLANKS);
        for(int s:SIDES){
            var a=p.facade(0,0,0,s<0?NORTH:SOUTH);
            for(int t:SIDES){
                a.post(t*3,1,7,4,OAK);
                a.put(t*3,3,7,GOLD);
                a.put(t*3,4,7,LIT);
                a.put(t*3,5,7,TARTAN);
                a.along(t*3,1,4,6,DARK_OAK_FENCE);
                a.put(t*3,1,4,IRON);
                a.put(t*3,2,4,LANTERN);
            }
            for(int x=-4;x<=4;x++)for(int z=5;z<=9;z++){
                int h=5+(4-abs(x))/2;
                a.put(x,h,z,(abs(x)+1)%3==0 || x==0?LINEN:TARTAN);
                if(abs(x)%2==0)a.put(x,h-1,z,abs(x)==2 || x==0?LINEN:TARTAN);
                if(z==9 && abs(x)%2==1)a.put(x,h-1,z,PASTRY);
            }
            a.put(0,8,7,GOLD);
            a.put(0,9,7,LANTERN);
            for(int x:new int[]{-1,1})a.put(x,0,7,LIT);
        }
        p.put(2,0,7,GOLD);
        p.put(2,1,7,LODESTONE);
        table(p,7,15,false);
        table(p,-6,-15,true);
        table(p,6,-15,true);
    }

    private static void trestle(Stonework p){
        for(int s:SIDES){
            int x=s*13;
            p.box(x-2,1,4,x+2,2,8,LOW);
            p.box(x-2,3,4,x+2,3,8,IRON);
            p.box(x-1,4,5,x+1,6,7,PLATE);
            p.put(x,4,8,COPPER);
            p.put(x,5,8,LIT);
            p.put(x,6,8,GOLD);
            for(int y=5;y<=22;y++){
                int u=(int)round(13*(22-y)/17.)*s;
                boolean strap=y==7 || y==13 || y==19;
                p.box(u-1,y,5,u+1,y,6,strap?IRON:OAK);
                p.across(u-1,y,7,u+1,strap?COPPER:IRON);
                p.put(u,y,7,strap?GOLD:POST);
                if(strap){
                    p.put(u,y,8,GOLD);
                    p.put(u,y+1,8,LANTERN);
                }
            }
            // The shorter steel brace leaves the ticket awning in the clear.
            p.rib(s*11,4,5,0,17,5,IRON);
            p.rib(s*16,1,6,s*14,9,6,OAK);
            p.post(16*s,1,6,15,IRON);
            p.put(16*s,8,6,GOLD);
            p.put(16*s,13,6,BRASS);
            p.put(16*s,14,6,LIT);
            p.put(16*s,15,6,COPPER);
            pennant(p,16*s,16,6,-s,TARTAN);
            for(int j=2;j<=10;j++){
                p.put(16*s,j,7,j==3?PASTRY:j==10?RED:TARTAN);
                if(j>7)p.put(15*s,j,7,j==8?PASTRY:TARTAN);
            }
        }
        p.across(-6,14,5,6,IRON);
        p.across(-6,14,6,6,COPPER);
        for(int i=-3;i<=3;i+=3)p.lamp(i,13,6,2,false);
        for(int x=-2;x<=2;x++)for(int y=-2;y<=2;y++){
            int d=x*x+y*y;
            if(d>5)continue;
            p.put(x,y+22,6,PLATE);
            p.put(x,y+22,7,d>=4?COPPER:d==0?LIT:IRON);
        }
        for(int s:SIDES){
            p.put(2*s,22,8,GOLD);
            p.put(0,22+2*s,8,GOLD);
        }
    }

    private static void booth(Stonework a,boolean cash){
        a.box(-3,0,-2,3,0,2,SPRUCE_PLANKS);
        for(int s:SIDES){
            a.along(s*3,1,-2,2,POST);
            a.along(s*3,2,-2,1,DARK_OAK_FENCE);
            for(int t:SIDES){
                a.post(3*s,1,2*t,5,OAK);
                a.put(3*s,4,2*t,BRASS);
            }
            a.stair(s,1,-1,DARK_OAK_STAIRS,NORTH);
        }
        a.across(-2,1,-2,2,BOOKSHELF);
        a.across(-2,1,2,2,OAK);
        a.put(0,1,2,cash?CARTOGRAPHY_TABLE:BARREL);
        a.put(2,2,2,LANTERN);
        a.put(-2,2,2,cash?FLOWER_POT:CAKE);
        a.frame(-3,5,-2,3,2,OAK);
        for(int x=-4;x<=4;x++)for(int z=-3;z<=3;z++){
            int h=6+min(4-abs(x),3-abs(z));
            var roof=abs(x)%2==0?LINEN:cash?TARTAN:PASTRY;
            a.put(x,h,z,roof);
            a.put(x,h-1,z,h==6 && x%2==0?roof:OAK);
        }
        a.lamp(0,7,0,2,false);
        a.put(0,10,0,GOLD);
    }
}
