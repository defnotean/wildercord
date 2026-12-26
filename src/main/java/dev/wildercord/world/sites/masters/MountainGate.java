package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The low public gate frames the mountain beyond the lower square.
 * Separate archways for the class, an open gallery and seated stone lions. */
final class MountainGate {
    private MountainGate(){}

    static void draw(Stonework p,SectSilk s){
        for(int side:SIDES){
            int x=side*12;
            lion(p,x,-27,side,s);
            arcade(p.at(side*27,0,-20,NORTH),s);
            for(int dx=-2;dx<=2;dx++){
                int at=x+dx;
                p.box(at,1,-22,at,9,-19,QUARTZ_BRICKS);
                p.put(at,8,-23,s.lacquer());
            }
            arch(p,x,1,-22,3,4,6,4,s.lacquer(),WOOD,s.thread());
            p.box(x-2,1,-23,x+2,4,-18,AIR);
            p.put(x,9,-23,s.light());
            roof(p,x,10,-20,6,5,4,s.tile(),WOOD,s.thread());
            for(int a:new int[]{7,16}){
                int u=a*side;
                p.box(u-1,1,-22,u+1,10,-18,s.lacquer());
                p.box(u-1,1,-22,u+1,2,-18,CHISELED_QUARTZ_BLOCK);
                p.post(u,2,-23,12,WOOD);
                p.put(u,3,-23,s.thread());
                p.put(u,9,-23,s.thread());
                p.lamp(u-2*side,9,-23,2,false);
            }
            tower(p,s,side*38,-19);
        }
        arch(p,0,1,-22,6,6,10,4,QUARTZ_BRICKS,s.lacquer(),s.thread());
        p.box(-8,11,-21,8,14,-19,WOOD);
        p.box(-8,11,-22,8,12,-22,s.lacquer());
        p.across(-9,11,-23,9,s.thread());
        for(int i=-8;i<=8;i+=4)p.post(i,12,-23,14,WOOD);
        roof(p,0,15,-20,11,7,5,s.tile(),WOOD,s.thread());
        gable(p,0,16,-26,7,6,4,s.lacquer(),s.tile(),s.thread());
        for(int i=-3;i<=3;i++)for(int j=0;j<7;j++)
            p.put(i,18-j,-27,s.stitch(i+3,j)?s.thread():s.paint());
        p.across(-4,19,-27,4,WOOD);
        p.across(-4,11,-27,4,WOOD);
        for(int side:SIDES){
            p.post(side*4,12,-27,18,WOOD);
            p.lamp(side*4,10,-27,1,false);
            int x=side*16;
            p.post(x,1,-24,14,WOOD);
            p.post(x,10,-24,14,s.lacquer());
            p.put(x,15,-24,s.thread());
            p.put(x,16,-24,s.light());
        }
    }

    private static void arcade(Stonework row,SectSilk s){
        row.across(-10,7,0,11,WOOD);
        row.across(-10,6,-1,11,s.lacquer());
        row.box(-10,1,0,10,5,0,CALCITE);
        for(int i=-10;i<=10;i+=5){
            row.post(i,1,-1,7,s.lacquer());
            row.put(i,1,-1,CHISELED_QUARTZ_BLOCK);
            row.put(i,6,-2,s.thread());
            row.lamp(i,5,-2,1,false);
            row.post(i,1,3,7,WOOD);
            row.along(i,7,-1,4,s.lacquer());
            if(i<10){
                row.box(i+1,2,0,i+4,4,0,DARK_OAK_FENCE);
                row.across(i+1,2,-1,i+4,SPRUCE_TRAPDOOR);
            }
        }
        // Open all the way through the sill and the outer shutter.
        for(int x:new int[]{-7,7})row.box(x-1,1,-1,x+1,4,0,AIR);
        roof(row,0,8,1,12,5,3,s.tile(),WOOD,s.thread());
    }

    private static void tower(Stonework p,SectSilk s,int cx,int cz){
        for(int side:SIDES)for(int q:SIDES){
            int x=cx+3*side,z=cz+3*q;
            p.post(x,1,z,15,s.lacquer());
            p.put(x,1,z,CHISELED_QUARTZ_BLOCK);
            p.put(x,5,z,s.thread());
            p.put(x,13,z,s.thread());
        }
        p.box(cx-3,6,cz-3,cx+3,6,cz+3,SPRUCE_PLANKS);
        p.frame(cx-4,7,cz-4,cx+4,cz+4,DARK_OAK_FENCE);
        for(int j=8;j<=14;j++)p.frame(cx-3,j,cz-3,cx+3,cz+3,j%3==0?WOOD:s.glass());
        p.post(cx,7,cz,13,s.light());
        roof(p,cx,15,cz,7,7,5,s.tile(),WOOD,s.thread());
        p.post(cx,21,cz,23,s.thread());
        p.put(cx,24,cz,s.light());
        s.hanging(p,cx,13,cz-5,10);
    }

    private static void lion(Stonework p,int cx,int cz,int side,SectSilk s){
        // Haunches, two long forepaws, curled tail, mane, fangs and ears.
        var q=p.at(cx,0,cz,NORTH);
        q.box(-3,0,-4,3,1,3,QUARTZ_BRICKS);
        q.frame(-3,1,-4,3,3,s.thread());
        q.box(-2,2,-3,2,2,3,CHISELED_QUARTZ_BLOCK);
        q.box(-2,3,0,2,6,2,QUARTZ_BRICKS);
        q.post(2*side,4,3,7,SMOOTH_QUARTZ);
        q.post(side,6,3,7,CALCITE);
        q.box(-1,4,-1,1,7,1,SMOOTH_QUARTZ);
        q.across(-2,6,-2,2,s.thread());
        q.put(0,6,-3,s.paint());
        q.box(-2,7,-2,2,10,1,SMOOTH_QUARTZ);
        q.box(-1,7,-3,1,8,-3,QUARTZ_BRICKS);
        q.put(0,8,-4,BLACKSTONE);
        q.put(0,7,-4,s.lacquer());
        q.put(0,10,-3,s.thread());
        for(int k:SIDES){
            q.box(2*k-1,3,0,2*k+1,4,2,CALCITE);
            q.post(k,3,-2,5,QUARTZ_PILLAR);
            q.across(k-1,3,-3,k+1,SMOOTH_QUARTZ);
            q.stair(k,3,-4,QUARTZ_STAIRS,NORTH);
            q.put(k,7,-4,BONE_BLOCK);
            q.put(k,9,-3,NIGHT);
            q.stair(k,10,-3,QUARTZ_STAIRS,k==1?EAST:WEST);
            q.put(2*k,11,-1,CHISELED_QUARTZ_BLOCK);
            q.put(2*k,10,-1,s.thread());
            q.post(3*k,7,0,9,CALCITE);
            q.stair(3*k,10,0,QUARTZ_STAIRS,k==1?WEST:EAST);
            q.put(3*k,8,-1,CHISELED_QUARTZ_BLOCK);
            q.put(2*k,7,-2,CALCITE);
        }
    }
}
