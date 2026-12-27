package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;


/** A raised walk around the flowering stem. The west and east galleries
 * are open under the flights. No ladders or jumping required. */
final class StarLily {
    private StarLily(){}
    private static final Block RIB=CUT_COPPER.waxed().oxidized();
    private static final Block GLASS=STAINED_GLASS.lightBlue();

    static void build(Stonework p){
        // Draw the skins first. Open the crossings after all nine
        // domes are finished, including the overlaps.
        for(int s:SIDES)for(int t:SIDES){
            bell(p,14*s,10*t,5,13,7);
        }
        for(int s:SIDES){
            bell(p,s*15,0,5,13,12);
            bell(p,0,14*s,5,9,6);
        }
        bell(p,0,0,13,17,13);
        for(int s:SIDES){
            var a=p.facade(0,0,0,s==1?SOUTH:NORTH);
            a.box(-2,1,9,2,6,20,AIR);
            arch(a,0,1,19,2,4,2,1,RIB,BRASS);
            a.across(-2,7,19,2,TEAL);
            a.put(0,7,20,LIT);
            a.put(0,8,20,GOLD);
            a.put(0,9,19,MINT);
            a.lamp(0,8,11,2,false);
            arch(a,0,1,13,2,4,2,1,MINT,BRASS);
            var b=p.facade(0,0,0,s<0?WEST:EAST);
            b.box(-2,1,8,2,6,20,AIR);
            arch(b,0,1,19,2,4,2,1,RIB,BRASS);
            arch(b,0,1,13,2,4,2,1,MINT,BRASS);
            b.lamp(0,8,16,3,false);
            b.along(0,6,15,17,TEAL);
            for(int i=-10;i<=10;i++){
                b.across(i,1,15,i+1,PALE);
                if(abs(i)<4)continue;
                b.put(i,2,15,MOSS_BLOCK);
                if(i%3==0)b.leaf(i,3,15,FLOWERING_AZALEA_LEAVES);
                else b.put(i,3,15,i%2==0?CORNFLOWER:ORANGE_TULIP);
            }
            b.box(-3,1,14,3,3,16,AIR);
        }
        // Straight flights bound the main room, leaving enough space
        // below them to cross from one side garden to the other.
        for(int s:SIDES)flight(p,s);
        for(int x=-8;x<=8;x++)for(int z=-7;z<=-3;z++){
            if(abs(x)>=7 && z>=-4)continue;
            p.put(x,16,z,z==-7 || z==-3?RIB:(x+z)%3==0?BIRCH_PLANKS:STRIPPED_BIRCH_LOG);
            if(z==-7 || z==-3 && abs(x)<=5)p.put(x,17,z,IRON_BARS);
            if((z==-7 || z==-3) && abs(x)==3){
                p.put(x,17,z,BRASS);
                p.put(x,18,z,LANTERN);
            }
        }
        for(int s:SIDES){
            int x=3*s;
            p.post(x,18,-7,26,IRON_CHAIN);
            p.put(x,18,-7,GOLD);
            p.put(x,21,-7,SEA_LANTERN);
            p.post(x,17,-8,23,TEAL);
            p.put(x,20,-8,BRASS);
        }
        p.put(0,17,-7,LODESTONE);
        p.put(0,18,-7,LANTERN);
        centre(p);
        for(int s:SIDES)for(int t:SIDES){
            int x=3*s,z=9*t;
            p.box(x-1,1,z-1,x+1,1,z+1,BOND);
            for(int i=-1;i<=1;i++){
                p.put(x+i,2,z,MOSS_BLOCK);
                p.leaf(x+i,3,z,i==0?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
            }
            p.put(x,2,z-t,LANTERN);
            p.put(x,4,z,flower(s,t));
        }
    }

    private static Block flower(int s,int t){return s==t?PINK_TULIP:ALLIUM;}

    private static void centre(Stonework p){
        base(p,0,1,0,3,3,2,MINT);
        base(p,0,2,0,3,3,2,BRASS);
        base(p,0,3,0,3,3,2,WHITE);
        base(p,0,3,0,2,2,1,MOSS_BLOCK);
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
            if(i*j!=0)continue;
            p.post(i,4,j,31,i+j==0?MOSS_BLOCK:i>0 || j<0?DYED_TERRACOTTA.lime():DYED_TERRACOTTA.green());
            for(int y:new int[]{7,13,19,25,30})p.put(i,y,j,MOSS_BLOCK);
        }
        p.put(0,16,0,SEA_LANTERN);
        for(int i=0;i<4;i++){
            // Give the north frond a full arch above the bell walk.
            var a=p.facade(0,FACES[i]==NORTH?20:5+i*5,0,FACES[i]);
            for(int j=0;j<5;j++){
                int w=min(j,4-j);
                a.across(-w,j,j+2,w,MOSS_BLOCK);
                a.put(0,j,j+2,MELON);
                a.put(0,j+1,j+2,AZALEA);
            }
        }
        for(int s:SIDES){
            p.put(3*s,2,0,QUARTZ_PILLAR);
            p.put(0,2,3*s,LIT);
        }
    }

    private static void flight(Stonework p,int s){
        for(int j=0;j<16;j++){
            int z=11-j,x=s*8;
            p.box(x-1,j+1,z,x+1,j+5,z,AIR);
            for(int k=-1;k<=1;k++){
                p.stair(x+k,j+1,z,QUARTZ_STAIRS,NORTH);
                if(j>0)p.put(x+k,j,z,TEAL);
            }
            for(int k:SIDES){
                int u=x+k*2;
                if(j%5==0)p.post(u,1,z,j+1,MINT);
                p.put(u,j+1,z,RIB);
                p.put(u,j+2,z,IRON_BARS);
                if(j%5==0){
                    p.put(u,j+2,z,BRASS);
                    p.put(u,j+3,z,LANTERN);
                }
            }
        }
        p.box(s*8-1,1,12,s*8+1,6,17,AIR);
        p.box(s*8-1,17,-6,s*8+1,20,-4,AIR);
        if(s<0)p.box(-9,1,13,-7,5,16,AIR);
    }

    private static void bell(Stonework p,int x,int z,int r,int foot,int h){
        for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
            double d=hypot(a,b);
            if(d>r+.42)continue;
            // Project one continuous quadrant. Fill the vertical gap
            // to the next pixel of radius in the same course.
            boolean rib=d<1 || abs(sin(atan2(a,b)*(r>8?8:4))*d)<(r>8?3.4:1.61);
            if(d>=r-.67){
                p.post(x+a,1,z+b,foot,rib?MINT:GLASS);
                for(int y:new int[]{1,2,foot-1,foot})p.put(x+a,y,z+b,y==2 || y==foot?TEAL:WHITE);
                if(foot>10)p.put(x+a,8,z+b,BRASS);
                if(rib){
                    if(d>4)p.put(x+a,max(4,foot-2),z+b,SEA_LANTERN);
                    p.put(x+a,foot-1,z+b,GOLD);
                    p.put(x+a,3,z+b,LIT);
                }
            }
            if(r>8 && d<2.65)continue;
            int top=foot+(int)round(h*sqrt(max(0,1-pow(d/r,2))));
            int low=foot+(int)round(h*sqrt(max(0,1-pow((d+1)/r,2))));
            p.post(x+a,max(foot,low),z+b,top,d<=1.1?BRASS:rib?RIB:GLASS);
            if(d<=.1)p.post(x+a,top+1,z+b,top+3,GOLD);
            if(r>8 && d<3.69)p.put(x+a,top,z+b,BRASS);
        }
    }
}
