package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Season.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** A three-deep side basin under each seasonal figure. Open water all
 * the way back to the old canal. Two pairs of submerged escape stairs,
 * level paths down both sides and the road over the head of the cut. */
final class RainGate {
    private RainGate(){}
    private static final Block LOG=STRIPPED_SPRUCE_LOG, WOOD=SPRUCE_PLANKS, RED=DYED_TERRACOTTA.red(),
        MOSSY=MOSSY_STONE_BRICKS, WINE=RED_NETHER_BRICKS;
    private static final List<CivicPlan> PLANS=PORTS.stream().map(a->new CivicPlan(
        p->cut(p.facade(0,0,0,a.front()),a),true)).toList();
    static CivicPlan of(Season port){return PLANS.get(port.ordinal());}
    static void place(OathholdCanvas c){
        for(var a:PORTS){
            if(!c.intersects(a.x-15,a.z-31,a.x+15,a.z+31))continue;
            of(a).place(c,a.x,0,a.z);
            c.lecternBook(a.x(BOOK),1,a.z(LINE),a.front(),a.name,"The four boat clubs",
                List.of(a.first,a.last,"Touch the gold floor square with an empty hand. Face the arch from the three stripes. Walk left and right to guide your paper boat through the lights. Stay on the mat all the way back. /adventurer boats"));
        }
    }
    private static void cut(Stonework p,Season season){
        Block trim=switch(season){case SNOW->BLUE;case BUD->RED;case SUN->WINE;case LEAF->TEAL;};
        Block stone=switch(season){case SNOW->QUARTZ_BRICKS;case BUD->CHERRY_PLANKS;case SUN->BRASS;case LEAF->MINT;};
        Block colour=switch(season){case SNOW->WOOL.lightBlue();case BUD->WOOL.pink();case SUN->WOOL.red();case LEAF->WOOL.orange();};
        for(int z=-1;z<=29;z++)for(int x=-14;x<=14;x++){
            int u=abs(x);
            if(z<LINE && u<=3){
                p.put(x,-4,z,(x==0 || u==3) && z%5==0?SEA_LANTERN:PRISMARINE_BRICKS);
                p.post(x,-3,z,-1,WATER);
                p.post(x,0,z,3,AIR);
                continue;
            }
            if(z==-1 && u>3)continue;
            if(u==4 && z<=LINE || z==LINE && u<4)p.post(x,-4,z,-1,z%3==0?MOSSY:ASHLAR);
            Block b=u==4 || z==LINE && u<5?LOG:u==5 && z<LINE?WOOD:
                u==6 || u==10?stone:u==9 || z==26 || z==28?trim:
                z==7 || z==18 || z==23?BRASS:
                floorMod(x*37+z*7,23)<4?PALE:floorMod(x+z,5)==0?MID:ASHLAR;
            p.put(x,0,z,b);
        }
        for(int s:SIDES){
            int x=s*4;
            // A swimmer can step out through an inset in each pier.
            for(int z:new int[]{5,19}){
                p.put(x,-1,z,PRISMARINE_BRICKS);
                p.put(x,0,z,AIR);
                p.stair(s*5,0,z,STONE_BRICK_STAIRS,s>0?EAST:WEST);
            }
            for(int z:new int[]{3,9,12,16,21}){
                p.put(x,1,z,STRIPPED_DARK_OAK_LOG);
                if(z==3 || z==16)p.put(x,2,z,LANTERN);
                else slab(p,x,2,z,SPRUCE_SLAB);
            }
            gatepost(p,s,trim,stone,season);
            for(int z:new int[]{10,21}){
                booth(p.facade(s*12,0,z,s<0?EAST:WEST),colour,(s<0)==(z==10));
            }
            for(int z:new int[]{5,16}){
                int k=11*s;
                p.box(k-1,1,z-1,k+1,1,z+1,trim);
                p.put(k,1,z,LOG);
                p.post(k,2,z,z==5?8:6,LOG);
                p.put(k,4,z,GOLD);
                p.put(k+1,1,z,MOSS_BLOCK);
                p.put(k-1,1,z,MOSS_BLOCK);
                p.put(k+1,2,z,FLOWERING_AZALEA);
                p.put(k-1,2,z,AZALEA);
                p.put(k,1,z-1,MOSS_BLOCK);
                p.put(k,2,z-1,season==Season.SNOW?POTTED_SPRUCE_SAPLING:POTTED_FERN);
                p.put(k,2,z+1,LANTERN);
            }
            p.post(s*8,1,26,5,LOG);
            p.put(s*8,5,26,COPPER);
            p.put(s*8,6,26,LANTERN);
            p.put(s*8,1,27,BARREL);
            p.put(s*8,2,27,LANTERN);
            p.put(s*11,1,26,HAY_BLOCK);
            p.put(s*12,1,26,BARREL);
        }
        lintel(p,season,trim,stone);
        for(int x=-3;x<=3;x++){
            for(int z=25;z<=28;z++)p.put(x,0,z,x==0?colour:abs(x)==1?BRASS:abs(x)==2?trim:LOG);
            p.put(x,0,LINE,x==0?GOLD:abs(x)==2?LIT:BRASS);
        }
        p.put(-6,1,LINE,BRASS);
        p.put(-6,2,LINE,BELL);
    }

    private static void booth(Stonework a,Block colour,boolean white){
        a.box(-3,0,-2,3,0,2,WOOD);
        a.box(-2,1,1,2,1,1,SPRUCE_PLANKS);
        for(int s:SIDES){
            a.post(s*3,1,1,5,LOG);
            a.post(s*3,1,-2,5,LOG);
            a.put(s*3,3,1,BRASS);
            a.put(s*3,5,1,GOLD);
            a.put(s*2,1,-2,BARREL);
            a.put(s*2,2,-2,white?LANTERN:BARREL);
            a.put(s*2,1,1,white?BARREL:CARTOGRAPHY_TABLE);
        }
        for(int i=-3;i<=3;i++){
            var wool=(i%2==0)==white?WOOL.white():colour;
            a.along(i,5,-2,1,wool);
            a.put(i,4,2,wool);
            a.along(i,6,-1,0,wool);
        }
        a.put(0,1,-2,SMOKER);
        a.put(0,2,-2,LANTERN);
    }

    private static void gatepost(Stonework p,int s,Block trim,Block stone,Season season){
        int x=s*6;
        p.box(x-2,1,-1,x+2,1,2,LOW);
        p.box(x-1,2,-1,x+1,7,1,trim);
        for(int j:SIDES){
            int u=x+j;
            p.post(u,2,2,7,stone);
            for(int y:new int[]{2,6})p.put(u,y,2,BRASS);
            p.put(u,7,2,GOLD);
            p.post(u,2,-1,6,stone);
        }
        p.post(x,2,2,7,NIGHT);
        p.post(x,3,2,5,LIT);
        p.box(x-2,8,-1,x+2,8,2,trim);
        p.box(x-1,9,0,x+1,10,1,stone);
        p.put(x,10,0,GOLD);
        p.put(x,11,0,LANTERN);
        int u=11*s;
        if(season==Season.SNOW){
            p.box(u-1,1,-1,u+1,1,2,LOW);
            p.box(u-1,2,0,u+1,12,1,INDIGO);
            p.post(u,4,2,10,WATERGLASS);
            for(int y:new int[]{2,3,11,13})p.box(u-1,y,-1,u+1,y,2,y==3?GOLD:PALE);
            p.post(u,14,0,17,BLUE);
            p.put(u,18,0,LANTERN);
        }else if(season==BUD || season==LEAF){
            p.post(u,1,1,10,LOG);
            for(int j:SIDES)p.rib(u,6,1,u+j*2,9,1,LOG);
            p.put(u,3,1,COPPER);
        }else{
            p.post(u,1,0,16,RED);
            p.put(u,17,0,GOLD);
            p.put(u,18,0,LANTERN);
            p.across(u-2,14,0,u+2,GOLD);
        }
    }

    private static void lintel(Stonework p,Season season,Block trim,Block stone){
        for(int x=-6;x<=6;x++){
            int u=abs(x),y=u<=2?8:u==3?7:6;
            p.box(x,y,-1,x,9,1,trim);
            p.put(x,y,-1,stone);
            p.put(x,y,1,stone);
            p.put(x,9,1,BRASS);
            p.put(x,10,0,trim);
            if(u>3 && season==BUD)p.put(x,11,1,WINE);
        }
        p.put(0,CROWN,0,SEA_LANTERN);
        if(season==BUD){
            p.box(-8,10,-1,8,10,1,WINE);
            for(int s:SIDES)p.put(s*8,11,0,NIGHT);
            p.put(0,CROWN,0,SEA_LANTERN);
        }
    }
}
