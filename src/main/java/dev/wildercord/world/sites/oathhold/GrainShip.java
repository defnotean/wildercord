package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.ShipRegister.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;
import static dev.wildercord.world.sites.oathhold.Sailmaker.*;

/** The Green Bell is broad in the beam and low in the water. Twin
 * derricks, one square of green, an ivory tree and the stern bell. */
final class GrainShip {
    private GrainShip(){}
    private static final Block FIELD=WOOL.green(), WAVE=DARK_PRISMARINE;
    // The centre line is a fold in the cloth. The tree is mirrored
    // along its trunk, with curved roots meeting the lower edging.
    private static final String[] TREE={
        "x             ",
        "xx   xx       ",
        "x   xx    x   ",
        " xx xx   xx   ",
        "xx xx  xxx    ",
        " xxx  xx    x ",
        "xxx   x    xx ",
        "xx x  xx xxx  ",
        " xx    xxx    ",
        "xxx   xx    xx",
        "xx  xxx xxxx  ",
        "xxxxx  xx     ",
        "xxx xxx     x ",
        "xxxxx    xxx  ",
        "xxx  xxxxx    ",
        "xxxxxx        ",
        "xxx           ",
        "xx            ",
        "xxx           ",
        "xx            ",
        "xxx           ",
        "xxxx          ",
        "xxxxxxx       ",
        "xx   xxx   x  ",
        "x  x   xxxx   ",
        "  xx     xxx  "
    };

    static void cog(Stonework p,ShipRegister f){
        for(int x=-31;x<=31;x++)for(int s:SIDES){
            int z=(1+width(f,x))*s;
            p.put(x,2,z,WAVE);
            p.put(x,5,z,STRIPPED_OAK_LOG);
            if(x%6==0){
                p.post(x,2,z,6,TEAL);
                p.put(x,6,z+s,BRASS);
                p.put(x,7,z+s,LANTERN);
            }
        }
        staff(p,-5,9,63,true);
        nest(p,-5,54,4);
        stay(p,-5,60,31,15);
        stay(p,-5,60,-30,17);
        shrouds(p,-5,9,13,48,4);
        square(p,-5,16,51,22,-.44,(x,y,w,h)->{
            if(y>=32 || y<=5)return y==34?BRASS:WOOL.white();
            int t=31-y,j=Math.abs(x);
            if(t>=0 && t<TREE.length && j<TREE[t].length() && TREE[t].charAt(j)=='x')
                return WHITE;
            return x%5==0?WAVE:FIELD;
        });
        flag(p,-5,63,27,4,WOOL.yellow(),BRASS);
        for(int s:SIDES){
            crane(p.facade(s*27,s<0?14:12,s*5,s>0?SOUTH:NORTH));
            p.box(11,9,s*10-2,14,10,s*10+2,HAY_BLOCK);
            p.box(-10,9,s*10-1,-7,10,s*10+1,HAY_BLOCK);
            p.put(-9,11,s*10,COMPOSTER);
            p.box(-29,15,3*s,-26,17,3*s,HAY_BLOCK);
        }
        var a=p.facade(-34,0,0,WEST);
        a.box(-6,2,0,6,12,1,WAVE);
        a.across(-6,2,2,6,BRASS);
        a.across(-6,13,2,6,GOLD);
        for(int s:SIDES){
            a.post(s*5,2,2,15,OAK);
            a.post(s*6,3,2,13,GOLD);
            a.lamp(s*5,12,4,3,false);
        }
        a.box(-4,12,1,4,14,5,OAK);
        a.box(-4,14,1,4,14,5,TEAL);
        a.post(0,4,4,13,MAST);
        for(int j=0;j<6;j++){
            int r=j==0?3:j<4?2:1;
            a.across(-r,5+j,3,r,j==1?BRASS:GOLD);
            a.across(-r,5+j,4,r,j==4?BRASS:GOLD);
            a.across(1-r,5+j,5,r-1,j==2?LIT:GOLD);
        }
        a.put(0,4,5,LIT);
        a.post(0,11,4,13,IRON_CHAIN);
        p.post(30,13,-4,23,OAK);
        flag(p,30,22,9,3,WOOL.yellow(),BRASS);
    }

    private static void crane(Stonework p){
        p.box(-1,1,-1,1,13,1,MAST);
        p.post(0,12,0,18,STRIPPED_OAK_LOG);
        p.put(0,19,0,LANTERN);
        for(int i:SIDES){
            p.rib(i,6,0,i,15,14,OAK);
            p.rib(i,5,0,i,14,14,BOARD);
            p.rib(i,18,0,i,15,14,LINE);
            p.rib(i,14,13,i,14,5,MAST);
            p.rib(i,14,5,i,10,0,MAST);
        }
        p.along(0,14,0,15,OAK);
        p.box(-1,14,14,1,15,15,MAST);
        p.post(0,6,15,13,LINE);
        for(int i:SIDES){
            p.rib(0,7,15,i*2,4,15,LINE);
            p.rib(0,7,15,0,4,15+i*2,LINE);
        }
        p.box(-2,1,13,2,1,17,BOARD);
        p.box(-2,2,13,2,3,17,HAY_BLOCK);
        for(int i:SIDES)p.post(i*2,1,15,4,OAK);
        p.put(0,4,15,GOLD);
    }
}
