package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.HighStreet.*;

/** A merchant can lead a laden cart through the scales before
 * entering the Exchange. Tables and benches face the bronze beam. */
final class BalanceHouse {
    private BalanceHouse(){}
    static void build(Stonework p){
        p.box(-15,0,-15,15,0,4,BOND);
        for(int z=-14;z<5;z++){
            for(int x=-14;x<=14;x++){
                int r=x*x+(z+5)*(z+5);
                int k=Math.abs(x);
                Block block=r>=26 && r<35?GOLD:r<26?SKY:k==5?INDIGO:k==6?TEAL:
                    Math.floorMod(x+z,7)==0?PALE:WHITE;
                p.put(x,0,z,block);
            }
        }
        for(int s:SIDES){
            int x=s*15;
            p.box(x,1,-15,x,17,4,PALE);
            var aisle=p.facade(x,0,-5,s>0?EAST:WEST);
            arch(aisle,0,1,0,2,5,3,1,BOND,WHITE);
            for(int sign:SIDES)lancet(aisle,sign*6,4,0,2,6,3,HONEY,AZURE);
            p.along(s*14,16,-15,4,GOLD);
        }
        for(int v:new int[]{-15,4}){
            var a=p.facade(0,0,v,v<0?NORTH:SOUTH);
            a.box(-15,1,0,15,16,0,BOND);
            for(int x=-15;x<=15;x++){
                int top=29-Math.round(.845F*Math.abs(x));
                a.post(x,16,0,top,BLUE);
            }
            if(v>0){
                arch(a,0,1,0,10,10,10,1,PALE,WHITE);
                mould(a,0,1,2,12,10,11,BOND);
                for(int i=0;i<=10;i++){
                    double theta=i*Math.PI/10;
                    ray(a,0,21,1,theta,1,i%2==0?5:7,GOLD);
                }
                ring(a,0,21,1,2,BRASS);
                a.put(0,21,1,LIT);
                a.put(0,21,2,GOLD);
            }else{
                arch(a,0,1,0,3,6,4,1,LOW,BOND);
                for(int s:SIDES)lancet(a,s*9,3,0,3,8,5,HONEY,AZURE);
                wheel(a,0,20,0,5,8,false);
            }
        }
        pitch(p,0,17,5,-15,16,13,DARK,BOND);
        for(int s:SIDES){
            for(int v:new int[]{4,-14}){
                var t=p.facade(14*s,0,v,v<0?NORTH:SOUTH);
                for(int y:new int[]{1,4,12,16})base(t,0,y,0,2,2,1,y==12?GOLD:PALE);
                t.box(-1,1,-1,1,20,1,QUARTZ_PILLAR);
                for(int y:new int[]{4,16,20})base(t,0,y,0,1,1,0,y==4?BRASS:GOLD);
                needle(t,0,21,0,2,7,BLUE,MINT);
                if(v>0){
                    t.post(0,11,2,16,OAK);
                    banner(t,0,15,3,1,8,CLOTH);
                }
            }
            counter(p.facade(s*13,0,9,SOUTH),s);
            tables(p,s);
        }
        base(p,0,1,7,3,3,2,PALE);
        base(p,0,2,7,2,2,1,WHITE);
        base(p,0,3,7,1,1,0,BRASS);
        base(p,0,4,7,1,1,1,GOLD);
        for(var d:FACES){
            var a=p.facade(0,0,7,d);
            a.stair(0,2,3,QUARTZ_STAIRS,NORTH);
            a.stair(0,3,2,QUARTZ_STAIRS,NORTH);
            a.put(1,3,2,LANTERN);
        }
        for(int z=-11;z<=2;z+=6){
            p.across(-15,16,z,15,OAK);
            p.across(-14,15,z,14,BAR);
            for(int s:SIDES){
                p.rib(s*14,11,z,s*9,16,z,OAK);
                panier(p,s*6,14,z,6);
            }
            p.post(0,16,z,27,OAK);
            p.rib(0,24,z,-11,16,z,BAR);
            p.rib(0,24,z,11,16,z,BAR);
        }
    }

    private static void counter(Stonework p,int s){
        vendor(p,3,CLOTH);
        p.put(0,2,0,HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.put(-s,2,0,RAW_GOLD_BLOCK);
        p.put(s,2,0,LIGHT_WEIGHTED_PRESSURE_PLATE);
        for(int i=-2;i<=2;i++){
            p.put(i,1,4,i==0?BARREL:SPRUCE_PLANKS);
            p.put(i,2,4,i==-s?LANTERN:i==s?RAW_IRON_BLOCK:CARPET.blue());
        }
    }

    private static void tables(Stonework p,int s){
        for(int z:new int[]{-10,-2}){
            for(int x=4;x<=11;x++){
                Block b=x%4==0?CHISELED_BOOKSHELF:x==11?CARTOGRAPHY_TABLE:SPRUCE_PLANKS;
                p.put(s*x,1,z,b);
                if(x==4 || x==10)p.put(s*x,2,z,LANTERN);
                else if(x==8)p.put(s*x,2,z,z<-8?DECORATED_POT:RAW_GOLD_BLOCK);
                else p.put(s*x,2,z,CARPET.blue());
                if(x%2==1)p.stair(s*x,1,z+1,DARK_OAK_STAIRS,SOUTH);
            }
            p.put(s*12,1,z,CHISELED_QUARTZ_BLOCK);
            p.put(s*12,2,z,POTTED_BLUE_ORCHID);
        }
        for(int z:new int[]{-12,1}){
            p.post(s*12,1,z,4,BOOKSHELF);
            p.put(s*12,5,z,LANTERN);
        }
    }
}
