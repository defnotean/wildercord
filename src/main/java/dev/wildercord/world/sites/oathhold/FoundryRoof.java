package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Roofwork.*;

/** Sawtooth north lights, the flues of a reverberatory furnace, a
 * cantilevered unloading hook and an exposed gear train. */
final class FoundryRoof {
    private FoundryRoof(){}
    static void draw(Stonework p,Roof roof,int d){
        switch(roof){
            case GABLE -> northLights(p,d);
            case BOW -> flues(p,d);
            case CROSS -> jib(p,d);
            case STEPPED -> gearHouse(p,d);
        }
        p.across(1,1,d-1,6,DEEPSLATE_BRICKS);
        for(int x=1;x<=5;x+=2){
            p.put(x,2,d-1,x==3?BLAST_FURNACE:SMOOTH_STONE);
            p.put(x,3,d-1,x==3?BRICKS:IRON_BARS);
            if(x!=3)p.put(x,4,d-1,IRON_CHAIN);
            else p.put(x,4,d-1,LIT);
        }
        p.across(1,5,d-1,5,IRON);
        p.put(6,2,d-1,ANVIL);
    }

    private static void northLights(Stonework p,int d){
        // Each slope ends in a vertical pane, breaking the ridge in three.
        for(int x=-8;x<=8;x++){
            int k=(x+8)%6,h=6+k;
            if(k==0){
                p.box(x,6,-d,x,10,d,FIREGLASS);
                for(int z=-d;z<=d;z++){
                    if(z%3==0)p.post(x,6,z,10,IRON);
                    if(z%3==1)p.put(x,8,z,HONEY);
                }
                p.along(x,11,-d-1,d+1,NIGHT);
                p.along(x,6,-d-1,d+1,COPPER);
            }
            p.box(x,h-1,-d-1,x,h,d+1,DARK);
            for(int z=-d;z<=d;z++){
                if(k!=0)p.stair(x,h+1,z,DEEPSLATE_TILE_STAIRS,EAST);
                if(z==0 || z%4==0)p.put(x,h,z,IRON);
            }
            for(int s:SIDES){
                p.post(x,5,d*s,h-1,BRICKS);
                if(k>1)p.post(x,6,d*s,h-1,k==4?LIT:HONEY);
                p.post(x,h-1,(d+1)*s,h+1,IRON);
                if(k==0)p.post(x,5,(d+1)*s,11,IRON);
                if(k==5)p.put(x,h+1,(d+1)*s,COPPER);
            }
        }
        p.box(8,5,-d,8,9,d,BRICKS);
        for(int z=-d+1;z<=d-1;z++)p.post(8,6,z,9,z%3==0?IRON:FIREGLASS);
        p.along(8,10,-d,d,DARK);
    }

    private static void flues(Stonework p,int d){
        for(int u=-8;u<=8;u++){
            int y=6+profile(u,8,4);
            int prev=6+profile(Math.abs(u)+1,8,4);
            for(int s:SIDES){
                p.post(u,5,s*d,y,BRICKS);
                p.post(u,prev-1,s*(d+1),y,COPPER_ROSE);
            }
            p.box(u,prev-1,-d,u,y,d,DARK);
            for(int z=-4;z<=4;z+=4)p.post(u,prev,z,y+1,IRON);
        }
        for(int s:SIDES){
            var f=p.facade(0,0,s*d,s>0?SOUTH:NORTH);
            f.box(-3,5,0,3,7,0,FIREGLASS);
            mould(f,0,5,1,4,0,4,IRON);
            for(int x=-2;x<=2;x+=2){
                f.post(x,5,0,7,HONEY);
                f.put(x,6,1,IRON_BARS);
            }
            int x=4*s,z=-s,top=s<0?23:19;
            for(int y=7;y<=top;y++){
                boolean belt=y==12||y==15||y==top-2;
                int r=y<14?2:1;
                p.frame(x-r,y,z-r,x+r,z+r,belt?NIGHT:BRICKS);
                if(y==13||y==top-1)base(p,x,y,z,r+1,r+1,1,y==13?IRON:COPPER_ROSE);
                if(y<12)for(int t:SIDES)p.put(x+t*2,y,z,IRON);
            }
            p.put(x,top-1,z,MAGMA_BLOCK);
            // A visible glow in the mouth, with no live fire on a wooden house.
            p.put(x,top,z,SHROOMLIGHT);
            for(var face:FACES){
                var a=p.facade(x,top,z,face);
                a.corbel(0,0,2,BRICK_STAIRS,NORTH);
                a.ledge(0,1,1,BRICK_SLAB);
            }
        }
    }

    private static void jib(Stonework p,int d){
        for(int z:new int[]{2,4}){
            p.post(-1,1,z,15,WOOD);
            p.post(-1,1,z,3,IRON);
            p.rib(-1,5,z,6,13,z,BEAM);
            p.rib(-1,6,z,-5,12,z,BEAM);
            p.across(-6,12,z,7,WOOD);
            p.across(-6,13,z,7,BEAM);
            for(int x=-6;x<=7;x+=3)p.put(x,13,z,COPPER);
            p.rib(-1,16,z,6,13,z,IRON_CHAIN);
            p.rib(-1,16,z,-5,13,z,IRON_CHAIN);
            p.rib(-1,7,z,2,1,z,BEAM);
            p.post(7,12,z,13,BRASS);
        }
        for(int y=4;y<=16;y+=4)p.along(-1,y,2,4,IRON);
        p.post(-1,1,3,16,WOOD);
        p.put(-1,17,3,LIT);
        p.box(-6,9,2,-5,11,4,LOW);
        p.along(7,12,2,4,IRON);
        p.post(7,6,3,11,IRON_CHAIN);
        p.across(6,5,3,7,IRON);
        p.put(6,6,3,GOLD);
        gear(p,-1,6,5,2);
        p.along(-1,6,4,5,IRON);
        p.box(3,1,3,6,2,4,STRIPPED_OAK_LOG);
        for(int x=4;x<=6;x+=2)p.along(x,3,3,4,IRON_BARS);
        p.post(-6,1,-3,3,BARREL);
    }

    private static void gearHouse(Stonework p,int d){
        for(int x=-8;x<=8;x++){
            int y=6+(8-Math.abs(x))/2*2;
            for(int s:SIDES){
                p.post(x,5,d*s,y,BRICKS);
                p.post(x,y-2,(d+1)*s,y,NIGHT);
                p.put(x,y+1,(d+1)*s,COPPER_ROSE);
                if(Math.abs(x)==6)p.post(x,5,(d+1)*s,y-1,IRON);
            }
            p.box(x,y-2,-d,x,y,d,DEEPSLATE_BRICKS);
            for(int z=-d+2;z<d;z+=4)p.put(x,y,z,COPPER);
        }
        for(int s:SIDES){
            var f=p.facade(0,0,s*d,s>0?SOUTH:NORTH);
            f.box(-3,5,0,3,9,0,FIREGLASS);
            f.post(0,6,0,10,LIT);
            gear(f,0,8,1,4);
            f.put(0,8,1,GOLD);
        }
        p.along(0,15,-d,d,IRON);
        p.post(0,16,0,18,COPPER_ROSE);
        p.put(0,19,0,LANTERN);
    }
}
