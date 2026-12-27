package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;


/** The street itself is the keyboard. Its white naturals and the
 * shorter black keys are full-height, walkable blocks. Upper voices
 * sit on a second sounding board high above the player's head. */
final class TideOrgan {
    private TideOrgan(){}
    static void build(Stonework p){
        for(int s:SIDES){
            for(int i=0;i<=3;i++){
                int x=s*(14+i),z=-12+5*i;
                for(int j=-3;j<=3;j++){
                    p.across(min(s*13,x),6,z+j,max(s*13,x),BOND);
                    p.across(min(s*13,x),7,z+j,max(s*13,x),BRASS);
                }
                if(i!=0)shaft(p,x,1,z,6,false);
                if(i==1 || i==3)minaret(p,x,z,i==1?19:12);
            }
            minaret(p,14*s,-12,29);
            for(int k=0;k<7;k++){
                int x=3*s;
                int z=-17+k;
                p.box(x-1,1,z,x+1,k,z,BOND);
                for(int j:SIDES){
                    p.put(x+j*2,k+1,z,BRASS);
                    p.put(x+j*2,k+2,z,DIORITE_WALL);
                }
            }
            for(int x:new int[]{-9,9}){
                p.post(x,1,16*s,3,QUARTZ_PILLAR);
                p.put(x,2,16*s,GOLD);
                p.put(x,4,16*s,SEA_LANTERN);
            }
        }
        p.box(-13,6,-10,13,6,-6,BOND);
        p.box(-13,7,-10,13,7,-6,TEAL);
        p.across(-13,7,-6,13,GOLD);
        p.across(-13,8,-6,13,DIORITE_WALL);
        for(int x:new int[]{-12,-6,0,6,12}){
            p.post(x,1,-9,7,QUARTZ_PILLAR);
            p.put(x,2,-9,BRASS);
            p.put(x,5,-9,LIT);
            if(x!=0)p.put(x,8,-6,BRASS);
            p.put(x,9,-6,LANTERN);
        }
        for(int x:new int[]{-9,-3,3,9}){
            mould(p,x,1,-9,3,2,3,WHITE);
            mould(p,x,1,-8,3,2,3,BRASS);
        }
        for(int x=-12;x<=12;x++){
            int h=17+(int)round(14*pow(abs(x)/12.,1.37))+max(0,6-2*abs(x));
            p.post(x,8,-12,h,abs(x)%3==0?MINT:BLUE);
            p.post(x,8,-11,h-1,WHITE);
            p.put(x,h,-11,BRASS);
            p.put(x,h+1,-12,TEAL);
            p.put(x,8,-10,x%3==0?GOLD:PALE);
            if(abs(x)>=2 && abs(x)<=4)p.post(x,8,-10,11,AIR);
        }
        for(int s:SIDES)for(int j=0;j<7;j++){
            int z=-17+j;
            p.box(s*3-1,j+1,z,s*3+1,max(j+4,j>=5?11:0),z,AIR);
            for(int x=-1;x<=1;x++)p.stair(s*3+x,j+1,z,QUARTZ_STAIRS,SOUTH);
        }
        p.post(0,21,-12,25,BRASS);
        p.put(0,25,-12,LIT);
        p.box(-1,1,-1,1,1,1,TEAL);
        p.put(0,2,0,SEA_LANTERN);
        p.put(0,3,0,LODESTONE);
        for(int s:SIDES){
            p.put(s,2,0,JUKEBOX);
            p.put(s,3,0,LANTERN);
        }
        for(int x=-13;x<=13;x++)for(int z=7;z<=12;z++){
            boolean black=z<=10 && black(x);
            Block key=black?POLISHED_BLACKSTONE:WHITE;
            if(z==7 || abs(x)==13)key=BRASS;
            p.put(x,0,z,key);
        }
        p.across(-13,0,13,13,BARK);
        for(int x=-12;x<=12;x+=2){
            p.put(x,0,13,COPPER);
            p.put(x,0,12,x==0?LIT:QUARTZ_PILLAR);
        }
    }

    static boolean black(int x){
        if((x&1)==0)return false;
        int p=floorMod((x-1)/2,7);
        return p!=2 && p!=6;
    }

    private static void minaret(Stonework p,int x,int z,int top){
        base(p,x,1,z,3,3,2,BOND);
        base(p,x,2,z,2,2,1,MINT);
        octagon(p,x,3,z,2,top-1,BOND);
        for(int y:new int[]{2,6,8,top-2,top,top+2}){
            base(p,x,y,z,2,2,1,y==8 || y==top?WHITE:BRASS);
        }
        for(var dir:FACES){
            var a=p.facade(x,0,z,dir);
            a.post(0,9,2,top-3,TEAL);
            a.put(0,top-4,2,LIT);
            a.post(0,3,2,5,WATERGLASS);
            a.put(0,7,2,GOLD);
        }
        needle(p,x,top+2,z,3,7+top/6,TEAL,MINT);
    }
}
