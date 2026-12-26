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

/** The chart school keeps its dome behind the two violet courses.
 * From the bow, look through the brass circle to find the pole star. */
final class StarCaravel {
    private static final Block FIELD=WOOL.purple(), INK=DYED_TERRACOTTA.purple();
    private StarCaravel(){}

    static void twilight(Stonework p,ShipRegister f){
        dome(p.facade(-30,16,0,SOUTH));
        sky(p.facade(31,13,0,SOUTH));
        staff(p,-2,9,65,true);
        staff(p,20,14,54,false);
        stay(p,-32,33,-2,64);
        stay(p,-2,64,20,52);
        stay(p,20,52,37,17);
        shrouds(p,-2,9,12,40,4);
        shrouds(p,20,14,10,37,2);
        nest(p,-2,54,3);
        nest(p,20,44,2);
        square(p,-2,18,52,21,-.42,StarCaravel::moon);
        square(p,20,20,42,14,-.27,StarCaravel::stars);
        flag(p,-2,64,24,4,FIELD,INK);
        flag(p,20,53,13,3,FIELD,GOLD);
        for(int s:SIDES){
            for(int x=-34;x<=34;x++){
                int z=width(f,x)*s;
                p.put(x,2,z+s,GOLD);
                p.put(x,5,z+s,PURPLE);
                if(x%6==0){
                    p.put(x,4,z+s,LIT);
                    p.put(x,3,z+s,BRASS);
                    p.put(x,5,z+s,BRASS);
                    p.put(x-1,4,z+s,BRASS);
                    p.put(x+1,4,z+s,BRASS);
                }
            }
            for(int x:new int[]{-26,-9,13,25}){
                int z=(width(f,x)+3)*s;
                int y=x< -18?15:x>18?12:8;
                var a=p.facade(x,y,z,s<0?NORTH:SOUTH);
                a.along(0,1,-4,0,MAST);
                banner(a,0,0,0,2,7,FIELD);
                a.put(0,-6,0,LIT);
            }
        }
    }
    private static Block stars(int x,int y,int w,int h){
        if(y<5 || y>=h-2)return (x+y)%3==0?BRASS:GOLD;
        if(x< -4)return sun(x+7,y-15,1,FIELD);
        if(x>3)return sun(x-6,y-9,1,FIELD);
        return sun(x+1,y-11,2,FIELD);
    }
    private static Block moon(int x,int y,int w,int h){
        int u=x+4,v=y-18;
        if(y<6 || y>=h-2)return y==5 || y==h-1?GOLD:(x+y)%3==0?BRASS:INK;
        double a=Math.hypot(u,v),b=Math.hypot(u-5,v-1);
        if(a<=11.1 && b>10)return a>=10.6?BRASS:GOLD;
        if(x> -1)return sun(x-6,v-1,2,FIELD);
        return x%7==0?PURPLE:FIELD;
    }

    private static void dome(Stonework p){
        base(p,0,0,0,8,8,4,BOARD);
        for(int y=1;y<=7;y++){
            octagon(p,0,y,0,7,1,y==1?GOLD:y==7?TEAL:BOND);
        }
        for(Direction side:FACES){
            var q=p.facade(0,0,0,side);
            if(side==EAST)q.box(-2,1,6,2,5,7,AIR);
            else{
                q.box(-2,2,7,2,5,7,HONEY);
                q.post(0,2,7,5,OAK);
                q.put(0,4,6,LIT);
                q.across(-2,1,8,2,GOLD);
            }
            q.post(-3,1,7,6,OAK);
            q.post(3,1,7,6,OAK);
            q.put(3,5,8,LIT);
        }
        octagon(p,0,7,0,8,1,BOARD);
        octagon(p,0,8,0,8,1,OAK);
        int last=9;
        for(int i=0;i<10;i++){
            int r=round(9*Math.sqrt(1-i*i/100.0));
            octagon(p,0,8+i,0,r,1,i==0?GOLD:TEAL);
            for(int j=r;j<last;j++)octagon(p,0,7+i,0,j,1,TEAL);
            last=r;
            for(int s:SIDES){
                p.put(r*s,8+i,0,MINT);
                p.put(0,8+i,r*s,MINT);
            }
        }
        base(p,0,18,0,4,4,2,MINT);
        mast(p,0,19,0,5,false);
        p.lamp(0,17,0,10,true);
        for(int s:SIDES){
            p.box(-2,1,s*4,2,1,s*4,DARK_OAK_PLANKS);
            p.put(0,2,s*4,CARTOGRAPHY_TABLE);
            p.put(-1,2,s*4,SPRUCE_PRESSURE_PLATE);
        }
    }

    private static void sky(Stonework p){
        p.box(-2,1,-2,2,4,2,TEAL);
        p.box(-1,4,-1,1,10,1,OAK);
        p.post(0,6,0,12,GOLD);
        ring(p,0,18,0,9,GOLD);
        ring(p,0,18,1,8,BRASS);
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4;
            ray(p,0,18,0,a,1,i%2==0?11:8,GOLD);
            p.put(round(Math.cos(a)*8),18+round(Math.sin(a)*8),1,LIT);
        }
        ring(p,0,18,-1,3,BRASS);
        p.put(0,18,0,SEA_LANTERN);
        p.put(0,18,1,GOLD);
        for(int s:SIDES){
            p.rib(0,7,0,0,1,5*s,BRASS);
            p.rib(0,7,0,4*s,1,0,BRASS);
        }
    }
}
