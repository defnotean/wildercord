package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

/** Five bottle kilns, brick on the outside and fireclay on the inside.
 * Take the back stairs to see the loads coming out at the upper mouths. */
final class FiveKilns {
    private FiveKilns(){}
    static final int[][] POTS={{0,0,6,46},{-13,-12,5,32},{13,-12,5,38},{-13,12,5,27},{13,12,5,35}};

    static void build(Stonework p){
        floor(p);
        for(int[] a:POTS){
            var pit=p.facade(a[0],0,a[1],SOUTH);
            stack(pit,a[2],a[3]);
            if(a[0]==0){
                fire(pit,5,true);
                fire(pit.facade(0,0,0,NORTH),5,false);
                for(int s:SIDES)pipe(pit.facade(0,0,0,s<0?WEST:EAST),6,19);
            }else{
                fire(pit.facade(0,0,0,a[1]<0?NORTH:SOUTH),4,false);
                upper(pit.facade(0,0,0,a[0]<0?EAST:WEST));
                pipe(pit.facade(0,0,0,a[0]<0?WEST:EAST),5,15);
            }
        }
        for(int s:SIDES){
            p.put(7*s,1,5,SMOKER);
            p.put(7*s,2,5,LANTERN);
            p.put(8*s,1,5,BLAST_FURNACE);
        }
        {
            var a=p.facade(0,0,13,SOUTH);
            a.post(-5,1,0,7,IRON);
            a.put(-5,1,0,TUFF_BRICKS);
            a.put(-5,6,0,BRASS);
            a.put(-5,4,0,LIT);
            a.across(-5,7,0,-1,OAK);
            a.rib(-4,7,0,-5,5,0,OAK);
            a.post(-1,5,0,6,IRON_CHAIN);
            a.box(-2,3,-1,0,3,1,BARK);
            a.frame(-2,4,-1,0,1,POST);
            a.put(-1,4,0,RAW_GOLD_BLOCK);
            for(int t:SIDES){
                a.post(-1+t,4,0,6,IRON_BARS);
                a.put(-1+t,6,0,IRON);
            }
            a.across(-2,6,0,0,COPPER);
            a.put(-1,7,0,GOLD);
            for(int k=0;k<=4;k++){
                a.put(5,1,k-2,k==2?CRAFTING_TABLE:k%2==0?BARREL:BRICKS);
                a.put(5,2,k-2,k==2?FLOWER_POT:k%2==0?TERRACOTTA:CLAY);
            }
        }
    }

    private static void stack(Stonework p,int r,int height){
        int neck=r-3,top=height-5;
        for(int y=1;y<=height;y++){
            int w=y<6?r-1:y<=12?r:y<=18?r-(y-11)/2:y>=height-2?neck+1:neck;
            for(int x=-w;x<=w;x++)for(int z=-w;z<=w;z++){
                double d=hypot(x,z);
                if(d>w+.41 || d<w-1.18)continue;
                boolean edge=y==6 || y==12 || y==19 || y==height-1 || y==3;
                int xy=abs(x)+abs(z)+y;
                int mark=(int)round(abs(atan2(min(abs(x),abs(z)),max(abs(x),abs(z))))*4);
                Block clay=edge?IRON:y==1 || y==2?PLATE:(xy%11==3?POLISHED_GRANITE:BRICKS);
                if(y==7 || y==18 || y==height-2)clay=COPPER;
                if(y==top || y<top && y>top-3 && min(abs(x),abs(z))==0)clay=LOW;
                if(y>20 && y<top-2 && (y+mark)%7==0)clay=BRASS;
                if(y>20 && y<top-2 && (y+mark)%7==1)clay=RED;
                if(y==height && min(abs(x),abs(z))==0)clay=CHISELED_TUFF_BRICKS;
                p.put(x,y,z,clay);
            }
            if(y==18 || y==height-3)base(p,0,y,0,neck,neck,1,y==18?BRICKS:NIGHT);
        }
        for(int s:SIDES){
            p.put(0,height-2,s*neck,LIT);
            p.put(s*neck,height-2,0,LIT);
        }
    }

    private static void fire(Stonework p,int z,boolean large){
        int r=large?2:1;
        for(int x=-r;x<=r;x++){
            int top=3+(abs(x)<=r-1?1:0);
            for(int y=1;y<=top;y++){
                p.put(x,y,z+1,AIR);
                p.put(x,y,z,y==3 && x==0?LIT:FIREGLASS);
                p.put(x,y,z-1,y==3 || x%2==0?SHROOMLIGHT:MAGMA_BLOCK);
                if(y==1 || (y<3 && abs(x)==r))p.put(x,y,z+1,IRON_BARS);
            }
            p.put(x,1,z+1,x==0?IRON_BARS:COPPER);
        }
        mould(p,0,1,z+1,r+1,3,1,IRON);
        p.put(0,5,z+2,COPPER);
        for(int s:SIDES){
            p.put(s*(r+1),2,z+1,CHISELED_POLISHED_BLACKSTONE);
            p.put(s*(r+1),3,z+1,GOLD);
        }
    }

    private static void upper(Stonework p){
        for(int x=-2;x<=2;x++){
            p.post(x,9,5,11,abs(x)==2?IRON:abs(x)==1?GOLD:HONEY);
            if(abs(x)<2)p.put(x,10,5,x==0?LIT:FIREGLASS);
            p.put(x,12,5,COPPER);
        }
        p.put(0,9,5,PLATE);
    }

    private static void pipe(Stonework p,int r,int y){
        int z=r==6?8:7;
        p.along(0,y,r-3,z,COPPER);
        p.post(0,2,z,y,COPPER);
        for(int a=3;a<=y;a+=5){
            p.put(0,a,z,BRASS);
            p.along(0,a,r-1,z-1,IRON);
        }
        p.put(0,y,z,GOLD);
        p.put(0,1,z,IRON);
    }

    private static void floor(Stonework p){
        // Four through arches, with a brick band at the walking height.
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            a.box(-8,8,7,8,8,10,LOW);
            a.across(-9,8,10,9,IRON);
            a.across(-6,9,10,6,IRON_BARS);
            a.across(-5,9,7,5,IRON_BARS);
            for(int s:SIDES){
                a.box(8*s-1,1,7,8*s+1,8,9,IRON);
                a.box(8*s-1,2,7,8*s+1,2,9,COPPER);
                for(int j=0;j<=3;j++){
                    a.post(s*(6-j),5+(j+1)/2,8,7,PLATE);
                    a.put(s*(6-j),5+(j+1)/2,9,COPPER);
                }
                a.put(s*4,9,10,BRASS);
                a.put(s*4,10,10,LANTERN);
            }
            a.across(-6,7,8,6,PLATE);
            a.lamp(0,6,8,1,false);
        }
        // Two straight flights next to the north kilns.
        for(int s:SIDES){
            for(int i=0;i<8;i++){
                int z=-18+i,x=s*4;
                p.box(x-1,1,z,x+1,i,z,LOW);
                for(int j=-1;j<=1;j++)p.stair(x+j,i+1,z,STONE_BRICK_STAIRS,SOUTH);
                p.post(x+2*s,1,z,i+1,i%2==0?IRON:LOW);
                p.put(x+2*s,i+2,z,IRON_BARS);
            }
            p.put(4*s,9,-10,AIR);
            p.put(4*s,10,-10,AIR);
            p.put(3*s,9,-10,AIR);
            p.put(5*s,9,-10,AIR);
        }
    }
}
