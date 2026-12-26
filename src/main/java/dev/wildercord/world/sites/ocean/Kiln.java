package dev.wildercord.world.sites.ocean;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The forge is a crucible in the claws of a stone crab. */
final class Kiln {
    private Kiln(){}

    private static final Block HOT=SHROOMLIGHT;
    private static final Block CINDER=MAGMA_BLOCK;
    private static final Block JAW=POLISHED_BLACKSTONE_BRICKS;
    private static final Block SPINE=CHISELED_POLISHED_BLACKSTONE;

    static void chimneys(Stonework p,Stonework dry){
        var centre=p.at(13,0,13,NORTH);
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            rockStack(centre,11*i,6*j,j==i?10:8);
            rockStack(centre,7*i,11*j,i==1?7:10);
            rockStack(centre,10*i,11*j,j==i?13:9);
            for(int d=0;d<4;d++){
                centre.put((11-d)*i,3,(11-d)*j,d%2==0?HOT:CINDER);
                centre.put((9-d)*i,4,(11-d)*j,d%2==0?FIRE_CORAL_BLOCK:BLACKSTONE);
            }
            centre.put(12*i,4,9*j,FIRE_CORAL_BLOCK);
            centre.put(12*i,5,9*j,FIRE_CORAL_BLOCK);
            centre.put(11*i,5,9*j,HORN_CORAL_BLOCK);
        }
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var q=p.at(13,0,13,side);
            for(int s:new int[]{-1,1}){
                // Eight jointed legs set into the sea bed. Volcanic rock
                // encases running orange glass all the way up to the bowl.
                for(int k=-1;k<=1;k++){
                    int a=(4+k)*s;
                    q.rib(a,9,6,a,11,9,BASALT);
                    q.rib(a,11,9,a,9,11,POLISHED_BASALT);
                    q.rib(a,9,11,a,4,12,BLACKSTONE);
                    q.post(a,3,12,4,SPINE);
                    q.pile(a,2,12,BASALT);
                    q.rib(a,10,6,a,12,9,JAW);
                    q.rib(a,12,9,a,10,11,JAW);
                }
                q.rib(4*s,11,7,4*s,12,9,CINDER);
                q.rib(4*s,12,9,4*s,10,12,HOT);
                q.post(4*s,6,13,9,CINDER);
                q.put(4*s,5,13,SPINE);
                q.put(4*s,4,13,Fleet.ADZE);
                q.post(2*s,4,6,9,JAW);
                q.post(2*s,5,6,7,HOT);
                q.put(2*s,8,6,SPINE);
                q.put(2*s,9,6,Fleet.ADZE);
                q.post(5*s,11,5,14,VERDIGRIS);
                q.put(5*s,14,5,SEA_LANTERN);
                for(int z=8;z<=13;z++){
                    q.put(s,3,z,z%3==0?CINDER:JAW);
                    q.pile(s,2,z,BASALT);
                }
            }
            q.across(-2,10,6,2,Fleet.ADZE);
            q.put(0,9,6,VERDIGRIS);
            q.put(0,8,6,HOT);
            for(int i=8;i<=13;i++){
                q.put(0,3,i,i%3==1?HOT:CINDER);
                q.pile(0,2,i,BASALT);
            }
        }
        for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
            int r=x*x+z*z;
            if(r>=27 && r<40){
                centre.post(x,11,z,13,RUSSET);
                centre.put(x,11,z,POLISHED_BLACKSTONE);
                centre.put(x,12,z,Math.floorMod(x+z,4)==0?VERDIGRIS:Fleet.ADZE);
                if(Math.floorMod(x+z,7)==2)centre.put(x,13,z,HOT);
            }
            if(r>=33 && r<48){
                centre.put(x,14,z,Fleet.ADZE);
                centre.put(x,15,z,r<42?HONEYCOMB_BLOCK:RUSSET);
            }
            if(r>=18 && r<33)centre.put(x,14,z,r%3==0?HOT:CINDER);
        }
        // Banked radiance behind the glass of the dry upper shop.
        // Under water this reads as an open crucible without lava ticks.
        for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){
            int d=dx*dx+dz*dz;
            if(d>26 || d<4)continue;
            p.put(13+dx,15,13+dz,(d+dz)%3==0?OCHRE_FROGLIGHT:HOT);
            if(d<16)p.put(13+dx,16,13+dz,STAINED_GLASS.orange());
        }
        for(int s:new int[]{-1,1}){
            p.post(13+s,4,18,6,VERDIGRIS);
            p.put(13+s,5,18,OCHRE_FROGLIGHT);
            p.put(13+s,6,18,DARK_PRISMARINE);
            p.post(13+2*s,4,20,5,SPINE);
            p.put(13+2*s,6,20,HOT);
            p.put(13+2*s,7,20,POLISHED_BLACKSTONE_SLAB);
        }
        Fleet.hatch(p,13,4,18,NORTH);
        p.put(13,6,18,Fleet.ADZE);
        // Recess the magma line beside the entrance so the dredger
        // and arriving swimmers have a safe landing.
        p.box(12,3,18,14,3,23,POLISHED_BLACKSTONE_BRICKS);
        p.post(10,4,13,10,CHISELED_POLISHED_BLACKSTONE);
        dry.box(11,4,13,11,10,13,LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,EAST));
        p.post(11,11,13,12,AIR);
        p.across(12,9,11,14,OCHRE_FROGLIGHT);
        p.put(13,15,13,RUSSET);
        for(int x:new int[]{9,17}){
            p.post(x,4,16,8,POLISHED_BASALT);
            p.put(x,6,16,HOT);
        }
    }

    private static void rockStack(Stonework p,int x,int z,int h){
        p.pile(x,2,z,TUFF);
        p.post(x,3,z,h-2,h>9?SMOOTH_BASALT:DIORITE);
        p.put(x,h-1,z,CALCITE);
        p.put(x,h,z,DIORITE_WALL);
        p.put(x,h-3,z,SEA_LANTERN);
    }
}
