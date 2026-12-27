package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

/** Three sizes of arch. The outer colonnade carries the roof and
 * surrounds the weighing floor. Guests walk up either side of the
 * yard to a narrow garden among the feet of the great elephant. */
final class RedElephant {
    private RedElephant(){}
    private static final Block CREAM=SMOOTH_SANDSTONE;
    static void build(Stonework p){
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
            int x=i*10,z=j*7;
            for(int a=-4;a<=4;a++)for(int b=-3;b<=3;b++){
                int m=abs(a)+abs(b);
                var mat=m==3?BRASS:m%4==0?WHITE:m==1?LIT:m<3?COPPER:CREAM;
                p.put(x+a,0,z+b,mat);
            }
        }
        for(int y=11;y<=13;y++)base(p,0,y,0,y==12?17:16,y==12?13:12,1,y==12?SCARLET:y==11?BOND:CREAM);
        p.frame(-15,13,-11,15,11,GOLD);
        p.put(0,13,0,SEA_LANTERN);
        for(int i=0;i<4;i++){
            var a=p.facade(0,0,0,FACES[i]);
            int n=(i%2==0?5:3),z=i%2==0?12:15;
            int b=i%2==0?3:4;
            int r=b*n;
            for(int j=-n;j<=n;j+=2){
                int x=j*b;
                pillar(a,x,z);
                if(j<n)arc(a,x+b,z,b);
            }
            for(int x=-r+1;x<r;x++){
                a.put(x,12,z+1,x%2==0?GOLD:SCARLET);
                a.put(x,13,z+1,WHITE);
                if(i%2==1 && abs(x)<=3)continue;
                a.put(x,14,z,x%4==0?BOND:DIORITE_WALL);
                if(x%4==0){
                    a.put(x,15,z,MOSS_BLOCK);
                    a.put(x,16,z,x%8==0?POPPY:WHITE_TULIP);
                }
            }
        }
        for(int x:new int[]{-6,6})for(int z:new int[]{-5,5}){
            int u=x/6,v=z/5;
            goldPost(p,x,1,z,11,QUARTZ_PILLAR);
            p.put(x+u,1,z,CHISELED_SANDSTONE);
            p.put(x,1,z+v,CHISELED_SANDSTONE);
            p.put(x,2,z+v,FLOWER_POT);
            p.put(x+u,2,z,LANTERN);
            p.lamp(x-u,10,z-v,3,false);
        }
        for(int s:SIDES){
            for(int t:SIDES){
                base(p,7*s,14,4*t,3,3,3,PEACH);
                base(p,7*s,15,4*t,3,3,2,BOND);
                for(int i=-2;i<=2;i++){
                    int x=7*s+i;
                    p.put(x,14,9*t,MOSS_BLOCK);
                    p.leaf(x,15,9*t,i==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                }
            }
            // The staircase crosses an open roof. Cut through all three
            // layers before adding a balustrade on either side of the void.
            var a=p.facade(12*s,0,0,SOUTH);
            a.box(-1,11,-4,1,13,1,AIR);
            flight(a,0,1,8,13,SANDSTONE_STAIRS,CREAM,SANDSTONE_WALL);
            a.box(-1,14,-6,1,17,-5,AIR);
            a.box(-1,13,-6,1,13,-5,CREAM);
            for(int v:SIDES)a.along(2*v,14,-3,1,SANDSTONE_WALL);
            a.across(-2,14,2,2,SANDSTONE_WALL);
            p.box(14*s-1,5,-13,14*s+1,5,-6,SCARLET);
            for(int x:new int[]{-1,1})p.post(14*s+x,1,-13,4,OAK);
            booth(p,s*14,16,SOUTH,s==1?WOOL.yellow():WOOL.orange(),PUMPKIN,MELON,SHROOMLIGHT,DRIED_KELP_BLOCK,HAY_BLOCK);
            booth(p,s*10,-16,NORTH,TARTAN,BARREL,COMPOSTER,HAY_BLOCK,HONEYCOMB_BLOCK,CAULDRON);
            booth(p,s*9,-2,s==1?WEST:EAST,s>0?TARTAN:PASTRY,BARREL,MELON,COMPOSTER,DRIED_KELP_BLOCK,PUMPKIN);
            orange(p,s*6,1,-16);
            orange(p,s*16,1,-8);
            for(int j:new int[]{-1,1})basket(p,s*7,j*11,j==s);
        }
        // Room for a player to stand at any one of the three lots.
        p.frame(-4,0,-4,4,4,RED);
        p.box(-1,1,-1,1,1,0,SCARLET);
        p.post(0,2,-1,4,BRASS);
        p.put(0,5,-1,LODESTONE);
        p.across(-2,1,3,2,CINNAMON);
        p.put(-2,2,3,PUMPKIN);
        p.put(0,2,3,STRIPPED_JUNGLE_LOG);
        p.put(2,2,3,HONEYCOMB_BLOCK);
        p.put(-1,2,3,LANTERN);
        p.put(1,2,3,LANTERN);
    }

    private static void pillar(Stonework a,int x,int z){
        a.post(x,1,z,11,QUARTZ_PILLAR);
        for(int i:new int[]{1,2,7,10,11})base(a,x,i,z,1,1,1,i==1?CREAM:i==7?BRASS:WHITE);
        for(int j:new int[]{-1,1}){
            a.post(x,3,z+j,6,CREAM);
            a.put(x,6,z+j,GOLD);
        }
        if(x!=0){
            banner(a,x,11,z+2,1,7,TARTAN);
            a.put(x,5,z+2,LIT);
        }
    }
    private static void arc(Stonework a,int x,int z,int r){
        for(int j=-r;j<=r;j++){
            int h=11-(int)ceil(3*pow(abs(j)/(double)r,1.47));
            a.post(x+j,h,z,11,CREAM);
            a.put(x+j,h,z+1,PEACH);
            a.put(x+j,h-1,z+1,BOND);
        }
        a.put(x,10,z+2,GOLD);
        a.lamp(x,9,z,2,false);
    }
}
