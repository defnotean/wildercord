package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Roofwork.*;

/** Yellow stone, glazed rose, cut cloth and Venetian blinds. The belfry
 * has its own low bell. The big hanging casting above is the town mark. */
final class DrapersRoof {
    private DrapersRoof(){}
    private static final Block CHALK=SMOOTH_SANDSTONE,MAUVE=WOOL.magenta(),CLOTH=WOOL.red();
    static void draw(Stonework p,Roof roof,int d){
        switch(roof){
            case GABLE -> {
                house(p,-3,5,d,7,ROSE);
                house(p,5,3,d,5,TERRACOTTA);
            }
            case BOW -> bells(p,d);
            case CROSS -> drying(p,d);
            case STEPPED -> palace(p,d);
        }
        // A bolt rack, two rolls unrolled and a spool of white thread.
        for(int i=1;i<=6;i++){
            p.put(i,1,d-1,SPRUCE_PLANKS);
            var b=i%3==0?MAUVE:i%3==1?CLOTH:WOOL.orange();
            if(i<=4)p.post(i,2,d-1,i%2+2,b);
            if(i<=3)p.put(i,1,d-2,i==1?CARPET.red():i==2?CARPET.yellow():CARPET.magenta());
        }
        p.put(5,2,d-1,LINEN);
        p.put(6,2,d-1,LANTERN);
        p.post(-6,1,1-d,2,LOOM);
        p.put(-6,3,1-d,LANTERN);
        p.post(-5,1,1-d,2,WOOL.orange());
        p.put(-4,1,1-d,CLOTH);
    }
    private static void house(Stonework p,int cx,int r,int d,int rise,Block plaster){
        for(int u=-r;u<=r;u++){
            int k=r-Math.abs(u),x=cx+u;
            int y=6+k*rise/r;
            int under=6+Math.max(k-1,0)*rise/r;
            for(int s:SIDES){
                int z=s*d;
                p.post(x,5,z,y,plaster);
                p.post(x,under-1,z+s,y,CHALK);
                if(k>0)p.put(x,y+1,z+s,WHITE);
                if(k==1)p.post(x,5,z+s,8,CHALK);
                if(Math.abs(u)<=1){
                    p.post(x,6,z,8,u==0?FIREGLASS:HONEY);
                    p.put(x,5,z+s,BOND);
                    p.leaf(x,6,z+s,u==0?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                }
            }
            p.box(x,under-1,-d,x,y,d,RED);
            for(int z=-d;z<=d;z++)p.stair(x,y+1,z,MANGROVE_STAIRS,u<0?EAST:WEST);
        }
        for(int s:SIDES){
            p.post(cx,7,s*d,8,LIT);
            mould(p,cx,7,s*(d+1),2,1,2,CHALK);
            p.put(cx,11,s*(d+1),GOLD);
        }
        p.along(cx,7+rise,-d,d,RED_NETHER_BRICKS);
        for(int z=-d;z<=d;z+=d){
            p.post(cx,8+rise,z,9+rise,BRASS);
            p.put(cx,10+rise,z,END_ROD);
        }
    }

    private static void bells(Stonework p,int d){
        int c=2;
        p.box(1,1,3,3,1,3,CHALK);
        p.put(c,2,3,BELL);
        for(int s:SIDES)for(int t:SIDES){
            int x=c+3*s,z=3*t;
            p.post(x,1,z,13,QUARTZ_PILLAR);
            p.post(x,1,z,2,CHALK);
            p.put(x,6,z,BRASS);
            p.put(x,11,z,WHITE);
            p.put(x,12,z,GOLD);
        }
        p.frame(-1,6,-3,5,3,CHALK);
        p.frame(-2,6,-4,6,4,BOND);
        for(int s:SIDES){
            mould(p,c,7,s*3,3,3,3,CHALK);
            mould(p.facade(c+s*3,0,0,s==1?EAST:WEST),0,7,0,3,3,3,CHALK);
        }
        // Flared bell, mouth and falling clapper.
        p.post(c,6,0,13,BEAM);
        p.put(c,6,0,LIT);
        base(p,c,7,0,2,2,1,GOLD);
        base(p,c,8,0,2,2,2,BRASS);
        p.box(c-1,9,-1,c+1,10,1,GOLD);
        base(p,c,11,0,1,1,1,BRASS);
        p.put(c,12,0,GOLD);
        p.box(-2,13,-4,6,13,4,CHALK);
        for(int i=0;i<=4;i++){
            int r=4-i;
            p.box(c-r,14+i,-r,c+r,14+i,r,i==0?RED_NETHER_BRICKS:RED);
            int y=14+i;
            for(int x:SIDES)for(int z:SIDES)p.put(c+x*r,y,z*r,TERRACOTTA);
        }
        p.post(c,18,0,20,GOLD);
        p.put(c,21,0,END_ROD);
        for(int s:SIDES){
            p.post(6*s,1,-3,5,BEAM);
            p.put(6*s,6,-3,GOLD);
            p.put(6*s,7,-3,LANTERN);
        }
        p.across(-6,5,-3,6,BEAM);
        for(int x=-6;x<=6;x++){
            if(x%3==0)continue;
            p.post(x,x%2==0?4:3,-3,4,x%2==0?CLOTH:LINEN);
        }
    }

    private static void drying(Stonework p,int d){
        p.box(-8,5,-d-1,8,5,d+1,TERRACOTTA);
        p.frame(-8,6,-d-1,8,d+1,CHALK);
        for(int s:SIDES){
            for(int x:new int[]{-7,-1,7}){
                p.post(x,5,3*s,13,BEAM);
                p.put(x,13,3*s,GOLD);
                p.put(x,14,3*s,END_ROD);
            }
            for(int u=-7;u<=7;u++){
                int k=Math.abs(u);
                int y=12-Math.min(k,7-k)/2;
                p.post(u,y,3*s,12,IRON_CHAIN);
                if(k==0 || k==7 || k==4)continue;
                int low=k==5?8:k%2==0?7:9;
                Block fabric=s>0?(u<0?CLOTH:MAUVE):(u<0?WOOL.orange():WOOL.pink());
                p.post(u,low,3*s,y-1,k==3?LINEN:fabric);
                p.put(u,low,3*s,BRASS);
            }
        }
        house(p,0,4,2,7,ROSE);
        for(int s:SIDES){
            p.across(-7,7,s*d,7,RED);
            for(int j=-6;j<=6;j++){
                p.put(j,6,s*d,j%2==0?LINEN:CLOTH);
                p.put(j,6,s*(d+1),j%2==0?LINEN:CLOTH);
                if(j%3==0)p.put(j,5,s*(d+1),GOLD);
            }
        }
    }

    private static void palace(Stonework p,int d){
        for(int x=-8;x<=8;x++){
            int k=Math.abs(x),y=6+2*((8-k)/2);
            for(int s:SIDES){
                int z=s*d;
                p.post(x,5,z,y,k%4==3?CHALK:ROSE);
                p.post(x,y-2,z+s,y,BOND);
                p.put(x,y+1,z+s,CHALK);
                if(k%2==0)p.put(x,y+2,z+s,k%4==0?GOLD:SANDSTONE_WALL);
            }
            p.box(x,y-2,-d,x,y,d,RED);
        }
        for(int s:SIDES){
            var q=p.facade(0,0,s*d,s>0?SOUTH:NORTH);
            q.across(-6,5,1,6,BOND);
            for(int i=-1;i<=1;i++){
                int x=i*4;
                q.post(x,5,0,i==0?10:7,HONEY);
                q.put(x,6,0,LIT);
                q.leaf(x,6,1,FLOWERING_AZALEA_LEAVES);
                q.leaf(x-1,6,1,CHERRY_LEAVES);
                q.leaf(x+1,6,1,AZALEA_LEAVES);
                mould(q,x,7,1,1,i==0?3:0,1,WHITE);
                q.put(x,i==0?12:9,1,GOLD);
            }
            for(int x:new int[]{-5,5}){
                q.post(x,1,1,4,BOND);
                q.corbel(x,4,1,QUARTZ_STAIRS,NORTH);
                q.put(x,3,1,BRASS);
            }
        }
        p.along(0,15,-d,d,RED_NETHER_BRICKS);
        mast(p,0,16,0,5,true);
    }
}
