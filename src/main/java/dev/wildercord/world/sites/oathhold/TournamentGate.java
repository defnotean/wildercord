package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.TournamentGround.CRIMSON;
import static dev.wildercord.world.sites.oathhold.TournamentGround.SHADOW;

/** Draw from the point of view of a fighter facing out of the arena. */
final class TournamentGate {
    private TournamentGate(){}

    static void draw(Stonework p,Direction d){
        boolean royal=d==EAST || d==WEST;
        Block cloth=d==WEST?CRIMSON:d==EAST?BLUE:d==NORTH?TEAL:INDIGO;
        p.box(-6,1,33,6,40,60,AIR);
        p.box(-11,1,54,11,26,60,PALE);
        for(int y:new int[]{2,9,15,16,25,26}){
            p.box(-11,y,54,11,y,60,y==9 || y==15?MID:y==25?GOLD:BOND);
        }
        for(int s:SIDES){
            int x=s*10;
            shaft(p,x,1,60,15,true);
            shaft(p,x,16,60,11,false);
            p.post(x,27,60,32,BOND);
            p.box(x-1,27,59,x+1,27,61,MID);
            for(int j:new int[]{29,31,33})p.put(x,j,60,GOLD);
            mast(p,x,34,60,5,false);
            for(int w=0;w<3;w++){
                p.along(s*(7+w),27-w,54,60,BOND);
                p.along(s*(7+w),28-w,54,60,GOLD);
            }
            banner(p,x,25,63,2,15,cloth);
            if(royal)StoneVigil.guardian(p,s*12,1,66,SOUTH);
            else StoneVigil.statuette(p,s*10,3,66,SOUTH);
            base(p,s*10,1,66,3,3,1,LOW);
            if(!royal)base(p,s*10,2,66,2,2,1,PALE);
            flambeau(p,s*6,1,72);
            flambeau(p,s*7,3,64);
            p.box(s*7-1,1,63,s*7+1,2,65,LOW);
            p.put(s*7,2,65,CHISELED_QUARTZ_BLOCK);
        }
        arch(p,0,1,60,5,9,7,7,LOW,BOND);
        mould(p,0,1,62,7,9,8,GOLD);
        for(int s:SIDES){
            p.post(s*6,2,61,8,BOND);
            p.put(s*6,9,61,LIT);
            p.put(s*6,19,61,GOLD);
            p.post(s*6,20,61,26,BOND);
        }
        panier(p,0,16,58,6);
        if(royal)crown(p,cloth);
        else{
            wheel(p,0,24,61,6,10,d==NORTH);
            for(int s:SIDES)for(int j=0;j<=7;j++){
                p.along(s*j,32-j/2,53,60,cloth);
                p.across(-j,32-j/2,61,j,BOND);
                p.rib(s*j,32-j/2,62,s*(j+1),32-(j+1)/2,62,GOLD);
            }
            mast(p,0,33,60,6,true);
        }
        // Decorate the inner face on the upper terrace, leaving a through
        // path at the middle landing. Give the rear of the crest a spine.
        for(int k=-6;k<=6;k++){
            int h=27+profile(k,7,royal?6:5);
            p.box(k,26,53,k,h,60,PALE);
            p.along(k,h,53,60,Math.abs(k)==6?GOLD:cloth);
            if(k%3==0)p.post(k,27,53,h-1,BOND);
        }

        // Fighters' tunnel. Two cross passages serve the undercroft.
        for(int x=-6;x<=6;x++){
            int y=8+profile(x,7,4);
            p.box(x,y,34,x,13,41,BOND);
            if(Math.abs(x)<5)p.box(x,1,33,x,y-1,46,AIR);
        }
        p.box(-6,14,34,6,14,41,PALE);
        p.box(-4,14,35,4,14,40,cloth);
        var inside=p.facade(0,0,34,NORTH);
        arch(inside,0,1,0,4,7,5,5,MID,BOND);
        mould(inside,0,1,2,5,7,5,GOLD);
        for(int i=0;i<=3;i++)p.box(-6,15,36+i,6,22,36+i,AIR);
        for(int x=-6;x<=6;x++){
            p.put(x,14,33,GOLD);
            p.put(x,15,33,x%3==0?CHISELED_QUARTZ_BLOCK:DARK_OAK_FENCE);
            if(x%3==0)p.put(x,16,33,LANTERN);
        }
        for(int s:SIDES){
            p.box(s*6-1,1,34,s*6+1,13,37,PALE);
            shaft(p,6*s,1,33,14,true);
            shaft(p,6*s,15,35,12,true);
            shaft(p,6*s,15,42,12,true);
            for(int w:new int[]{35,42})mast(p,6*s,27,w,7,false);
            p.box(s*6-1,1,38,s*6+1,8,39,BOND);
            flambeau(p,4*s,1,30);
            p.along(s*5,15,37,40,DARK_OAK_FENCE);
            for(int z:new int[]{37,39}){
                p.stair(s*4,15,z,DARK_OAK_STAIRS,s==1?EAST:WEST);
                p.corbel(s*4,21,z,DARK_OAK_STAIRS,s==1?EAST:WEST);
            }
        }
        p.box(-7,26,33,7,26,44,DARK_OAK_PLANKS);
        for(int z=32;z<=45;z++){
            int y=27+Math.abs(z-39)/3;
            p.box(-7,y-1,z,7,y,z,z%5==0?SHADOW:cloth);
            p.put(0,y,z,BRASS);
            for(int s:SIDES)p.put(7*s,y,z,GOLD);
        }
        p.across(-6,26,32,6,GOLD);
        p.across(-5,25,32,5,cloth);
        for(int s:SIDES){
            banner(inside,s*5,24,3,2,9,cloth);
            p.lamp(s*3,25,39,4,false);
        }
        // Over the box, expose a second sun to the fighters. The
        // champion sees the new day while turning her back on the old.
        if(royal){
            var seal=p.facade(0,30,39,NORTH);
            for(int x=-6;x<=6;x++){
                int h=4+profile(x,7,5);
                p.post(x,29,39,29+h,cloth);
                p.put(x,29+h,39,GOLD);
            }
            wheel(seal,0,3,0,5,8,d==WEST);
            mast(p,0,38,39,5,true);
        }
        p.across(-6,30,44,6,DARK_OAK_LOG);
        for(int s:SIDES)p.rib(s*6,27,42,s*7,33,46,DARK_OAK_LOG);

        p.box(-6,13,42,6,15,47,PALE);
        p.box(-6,16,44,6,16,53,BOND);
        p.box(-4,17,44,4,24,53,AIR);
        for(int x=-4;x<=4;x++){
            p.stair(x,15,42,QUARTZ_STAIRS,SOUTH);
            p.stair(x,16,43,QUARTZ_STAIRS,SOUTH);
            p.box(x,17,42,x,20,43,AIR);
        }
        for(int x=-5;x<=5;x++){
            p.along(x,0,34,76,Math.abs(x)<=2?cloth:Math.abs(x)==3?BRASS:PALE);
            for(int z=36;z<=76;z+=5)p.put(x,0,z,Math.abs(x)==3?LIT:Math.abs(x)==2?GOLD:Math.abs(x)>2?MID:cloth);
            p.put(x,16,48,BOND);
        }
        p.box(-7,25,45,7,25,53,DARK_OAK_PLANKS);
        p.box(-7,26,45,7,26,53,BIRCH_PLANKS);
        p.box(-6,27,45,6,30,53,AIR);
        for(int s:SIDES)stairs(p,s);
    }

    private static void stairs(Stonework p,int s){
        for(int k=0;k<=16;k++){
            int z=31+k;
            for(int i=8;i<=10;i++){
                int x=s*i;
                if(k>0){
                    p.post(x,Math.max(1,k-6),z,k-1,LOW);
                    p.stair(x,k,z,i==9?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS,SOUTH);
                }
                p.post(x,k+1,z,21,AIR);
            }
            p.put(11*s,k,z,BRASS);
            p.put(7*s,k,z,BRASS);
            if(k%4==0)p.put(11*s,k+1,z,LANTERN);
        }
        for(int t=0;t<=11;t++){
            int x=(t+1)*s;
            for(int z=50;z<=52;z++){
                if(t>0 && t<11){
                    p.put(x,15+t,z,DARK_OAK_LOG);
                    p.stair(x,16+t,z,z==51?BIRCH_STAIRS:DARK_OAK_STAIRS,s>0?EAST:WEST);
                }
                int h=16+Math.min(t,10);
                if(t==11 || t==0)p.put(x,h,z,BOND);
                p.post(x,h+1,z,h+4,AIR);
            }
            if(t>0){
                p.put(x,16+Math.min(10,t),53,BOND);
                p.put(x,16+Math.min(10,t),49,GOLD);
                p.put(x,17+Math.min(10,t),49,DARK_OAK_FENCE);
            }
        }
        p.box(s*9-2,16,48,s*9+2,16,48,BOND);
        p.box(s*9-2,17,48,s*9+2,20,48,AIR);
        p.box(s*4-2,17,48,s*4+2,20,48,AIR);
    }

    private static void crown(Stonework p,Block field){
        for(int x=-8;x<=8;x++){
            int top=25+profile(x,9,12);
            p.box(x,18,59,x,top,61,field);
            p.post(x,21,62,top,field);
            p.put(x,top,63,GOLD);
        }
        // A high half-sun clears the line of the red tents. The
        // opaque blue face keeps the hilt legible against the sky.
        for(int j=0;j<=12;j++){
            double a=j*Math.PI/12;
            double h=j==6?23:j%2==0?19:14;
            ray(p,0,29,62,a,8,h-2,BRASS);
            ray(p,0,29,63,a,7,h,GOLD);
            p.put((int)Math.round(Math.cos(a)*h),29+(int)Math.round(Math.sin(a)*h),63,LIT);
        }
        for(int x=-9;x<=9;x++)for(int y=-9;y<=9;y++){
            double d=Math.hypot(x,y);
            if(d>9.5)continue;
            p.put(x,29+y,63,d>8?BRASS:BLUE);
            p.put(x,29+y,64,d>=8.25?GOLD:d>7.25?MID:SKY);
        }
        for(int s:SIDES){
            p.post(s,25,65,37,s<0?BOND:PALE);
            p.rib(0,23,65,s*5,21,65,BRASS);
            p.rib(0,24,66,s*5,22,66,GOLD);
            p.post(s*5,22,66,24,GOLD);
            p.put(s*5,24,66,LIT);
        }
        p.post(0,23,65,40,WHITE);
        p.post(0,24,66,37,WHITE);
        p.post(0,19,66,23,LOW);
        p.put(0,24,67,LIT);
        p.put(0,19,67,GOLD);
        p.put(0,20,67,BRASS);
    }
}
