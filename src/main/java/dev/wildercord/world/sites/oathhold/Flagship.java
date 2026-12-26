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

/** Three tall masts, five set sails, double gunnery ports, a raised
 * royal chart room and a lion wearing the open crown. */
final class Flagship {
    private Flagship(){}
    private static final Block SAIL=WOOL.blue();

    static void crown(Stonework p,ShipRegister f){
        castle(p);
        for(int s:SIDES){
            for(int x=-33;x<=34;x++){
                int z=width(f,x)*s;
                if(x%4==0){
                    for(int y:new int[]{3,6}){
                        p.across(x-1,y,z+s,x+1,NIGHT);
                        p.put(x,y,z+s,LIT);
                        p.put(x,y+1,z+s,BRASS);
                        p.put(x,y-1,z+s,BRASS);
                    }
                }else{
                    p.put(x,2,z+s,OAK);
                    p.put(x,5,z+s,GOLD);
                    p.put(x,7,z+s,BLUE);
                }
                if(x<=-21 || x>=21){
                    int h=x<0?16:13;
                    if(x%3==0){
                        p.post(x,9,z+s,h-1,OAK);
                        p.put(x,h-1,z+s,BRASS);
                    }
                }
            }
            p.rib(43,16,0,19,54,4*s,ROPE);
            p.rib(34,14,5*s,52,21,0,ROPE);
            p.rib(33,14,4*s,40,21,0,GOLD);
        }
        p.rib(31,15,0,54,22,0,MAST);
        p.rib(31,14,0,54,21,0,OAK);
        stay(p,-2,75,-24,62);
        stay(p,-2,75,20,62);
        stay(p,20,61,54,22);
        stay(p,-24,61,-38,34);
        staff(p,-2,9,83,true);
        staff(p,20,14,64,false);
        staff(p,-24,17,64,false);
        shrouds(p,-2,9,12,49,3);
        shrouds(p,20,14,10,37,2);
        shrouds(p,-24,17,10,47,2);
        nest(p,-2,53,3);
        nest(p,20,43,2);
        nest(p,-24,53,2);
        square(p,-2,17,50,20,.46,Flagship::cloth);
        square(p,-2,54,72,14,.41,Flagship::cloth);
        square(p,20,18,40,13,.41,Flagship::cloth);
        square(p,20,43,57,10,.38,Flagship::cloth);
        square(p,-24,26,52,14,.46,Flagship::cloth);
        flag(p,-2,82,37,7,SAIL,GOLD);
        for(int x:new int[]{-24,20})flag(p,x,64,13,3,SAIL,GOLD);
        lion(p.facade(43,13,0,SOUTH));
    }

    private static Block cloth(int z,int y,int w,int h){
        var b=seam(z,y,h,SAIL,BLUE);
        if(y>=h-2 || y==4 && h>=22)return y==h-1?GOLD:BRASS;
        if(h<16)return b;
        return sun(z,y-h/2-1,w>=18?4:h>=22?2:1,b);
    }

    private static void castle(Stonework p){
        var a=p.facade(-39,0,0,WEST);
        for(int y=6;y<=22;y++){
            int w=y<12?7:9;
            a.across(-w,y,6,w,y==6 || y==12 || y==15 || y==22?GOLD:BOARD);
            if(y>7 && y!=12 && y!=15 && y!=16 && y!=21 && y<22)
                for(int i=-w+2;i<=w-2;i++)a.put(i,y,6,i%3==0?OAK:y==9||y==18?LIT:HONEY);
        }
        for(int s:SIDES){
            p.box(-42,16,s*9-1,-29,16,s*9+1,BOARD);
            p.box(-42,17,s*8,-29,23,s*8,OAK);
            for(int x=-41;x<=-30;x++){
                if(x%3!=0)p.post(x,18,s*8,21,AZURE);
                p.put(x,17,s*9,GOLD);
                p.put(x,22,s*9,BRASS);
            }
            a.post(8*s,10,7,28,OAK);
            a.post(7*s,22,7,28,BLUE);
            a.put(8*s,20,8,LIT);
            mast(a,s*8,28,7,5,false);
            p.post(-30,17,6*s,27,MAST);
            p.put(-30,21,7*s,LIT);
            p.lamp(-36,22,4*s,4,false);
            p.across(-40,17,3*s,-36,BOARD);
            p.put(-38,18,3*s,CARTOGRAPHY_TABLE);
            p.stair(-37,17,2*s,DARK_OAK_STAIRS,s<0?NORTH:SOUTH);
            p.put(-31,17,5*s,BARREL);
            p.put(-31,18,5*s,LANTERN);
        }
        a.box(-7,23,6,7,27,6,BLUE);
        for(int i=-6;i<=6;i++){
            int h=31-Math.abs(i)/2;
            a.post(i,25,6,h,BLUE);
            a.put(i,h,7,GOLD);
            a.put(i,h+1,7,i%2==0?BRASS:GOLD);
        }
        a.box(-8,23,-9,8,23,5,OAK);
        for(int x=-8;x<=8;x++){
            int y=27-Math.abs(x)/2;
            a.along(x,y,-9,5,BLUE);
            a.along(x,y-1,-9,5,BOARD);
        }
        a.box(-8,17,-10,8,23,-10,OAK);
        a.box(-2,17,-10,2,21,-10,AIR);
        a.across(-8,23,-11,8,GOLD);
        a.box(-8,16,-10,8,16,6,DECK);
        a.box(-7,17,-9,7,21,-8,AIR);
        a.post(0,17,7,30,GOLD);
        a.across(-5,25,7,5,GOLD);
        for(int s:SIDES)a.rib(-4,25-s*4,7,4,25+s*4,7,GOLD);
        a.put(0,25,7,LIT);
        mast(a,0,32,6,6,false);
    }

    private static void lion(Stonework p){
        for(int z=-4;z<=4;z++){
            int cut=Math.abs(z);
            p.box(-2,0,z,3,9-cut, z,BRASS);
            p.post(3,1+cut/2,z,8-cut,GOLD);
            p.rib(-2,0,z,-5,-6+cut,z,BRASS);
            if(cut<3)p.across(2,1,z,7,GOLD);
        }
        p.box(2,4,-3,6,7,3,GOLD);
        p.box(4,3,-2,8,4,2,GOLD);
        p.post(9,3,0,4,NIGHT);
        p.box(3,2,-1,6,2,1,RED);
        for(int s:SIDES){
            p.put(6,6,2*s,NIGHT);
            p.put(7,6,2*s,LIT);
            p.put(7,7,2*s,BRASS);
            p.put(8,2,2*s,BONE_BLOCK);
            p.box(0,6,3*s,2,8,3*s,BRASS);
            p.post(1,7,4*s,9,GOLD);
            p.rib(3,3,s*4,-3,-1,s*5,GOLD);
            p.rib(0,2,s*5,-6,-3,s*6,BRASS);
            p.rib(1,8,s*2,2,12,s*4,GOLD);
            p.put(2,13,s*4,LIT);
            p.put(4,10,s*2,RUBY);
        }
        base(p,2,9,0,3,3,1,GOLD);
        base(p,2,10,0,2,2,1,RED);
        p.post(5,10,0,14,GOLD);
        p.put(5,12,0,LIT);
    }
}
