package dev.wildercord.world.dungeons;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** An inverted bell of quartz anchors the sky vault. A broken sundial
 * frames the crossing, with no solid blocks over the moving path. */
final class Skyship {
    private Skyship() {}
    private static final Block COPPER=CUT_COPPER.waxed().oxidized();
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block WHITE=SMOOTH_QUARTZ;
    private static final Block BONE=QUARTZ_PILLAR;
    private static final Block FEATHER=STAINED_GLASS.white();
    private static final Block BLUE=STAINED_GLASS.cyan();

    static void build(Stonework p){
        keel(p);
        for(int side:new int[]{-1,1}){
            int x=12+side*4;
            for(int z:new int[]{2,8,19,26}){
                int outward=z==2 || z==19?-1:1;
                p.corbel(x-side,5,z,QUARTZ_STAIRS,side<0?WEST:EAST);
                p.corbel(x,5,z-outward,QUARTZ_STAIRS,outward<0?SOUTH:NORTH);
                p.put(x+side,12,z,CHISELED_QUARTZ_BLOCK);
                p.put(x+side,13,z,COPPER);
                p.lamp(x+side,11,z,1,true);
                p.put(x-side,11,z,QUARTZ_BRICKS);
                p.corbel(x-side,10,z,QUARTZ_STAIRS,side<0?WEST:EAST);
                for(int i=0;i<3;i++)p.leaf(x+side,12-i,z+outward,i==2?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            for(int z:new int[]{5,22}){
                p.post(x,7,z,11,BONE);
                p.put(x,12,z,GILT);
                p.put(x,13,z,COPPER);
                p.put(x,14,z,END_ROD);
                p.along(x,12,z-2,z+2,QUARTZ_BRICKS);
            }
            sails(p,side);
        }
        // The vault canopy is green metal, fractured at one corner.
        for(int k=0;k<3;k++){
            int y=14+k;
            p.frame(8+k,y,19+k,16-k,26-k,k==1?CHISELED_QUARTZ_BLOCK:COPPER);
            p.put(8+k,y,19+k,SEA_LANTERN);
            p.put(16-k,y,19+k,SEA_LANTERN);
        }
        p.along(12,17,22,24,COPPER);
        p.put(12,18,23,SEA_LANTERN);
        p.put(12,19,23,END_ROD);
        portico(p);
        dial(p);
    }

    private static void portico(Stonework p){
        for(int side:new int[]{-1,1}){
            int x=12+side*4;
            p.box(x-1,5,1,x+1,6,2,QUARTZ_BRICKS);
            p.post(x,7,1,12,BONE);
            p.post(x+side,7,1,12,COPPER);
            p.post(x+side,8,0,11,BLUE);
            p.put(x+side,11,0,GILT);
            p.put(x,7,1,GILT);
            p.put(x,12,1,GILT);
            p.put(x,13,1,CHISELED_QUARTZ_BLOCK);
            p.put(x,14,1,BONE);
            p.put(x,15,1,SEA_LANTERN);
            p.put(x,16,1,END_ROD);
            p.post(x+side,1,2,4,BONE);
            p.put(x+side,2,2,CHISELED_QUARTZ_BLOCK);
            p.put(x+side,4,2,GILT);
            for(int d=1;d<=3;d++){
                p.post(x-side*d,10+d,1,13,QUARTZ_BRICKS);
                p.corbel(x-side*d,9+d,1,QUARTZ_STAIRS,side<0?WEST:EAST);
                p.put(x-side*d,13,1,COPPER);
                p.put(x-side*d,14,1,CUT_COPPER_SLAB.waxed().oxidized());
                p.put(x-side*d,13,2,QUARTZ_BRICKS);
            }
            int outer=12+side*9;
            for(int z:new int[]{4,14,24}){
                p.put(outer,1,z,COPPER);
                p.put(outer,2,z,CHISELED_QUARTZ_BLOCK);
                p.put(outer,3,z,QUARTZ_PILLAR);
                p.put(outer,4,z,CHISELED_QUARTZ_BLOCK);
                p.put(outer,5,z,COPPER);
                p.put(outer,6,z,SEA_LANTERN);
                for(int k=-1;k<=1;k++){
                    p.leaf(outer+k,4,z+1,k==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    p.leaf(outer+side,4+k,z,AZALEA_LEAVES);
                }
            }
            for(int z:new int[]{8,17,21}){
                int u=outer+side;
                p.put(u,1,z,MOSS_BLOCK);
                p.put(u,2,z,FLOWERING_AZALEA);
                p.leaf(u+side,0,z,FLOWERING_AZALEA_LEAVES);
                p.leaf(u+side,-1,z,AZALEA_LEAVES);
                p.leaf(u,-2,z,AZALEA_LEAVES);
            }
            // A small free fragment drifts just clear of the keel.
            int xx=12+side*10,zz=14+side*9;
            p.frame(xx-1,-5,zz-1,xx+1,zz+1,QUARTZ_SLAB);
            p.put(xx,-5,zz,CHISELED_QUARTZ_BLOCK);
            p.put(xx,-6,zz,COPPER);
            p.put(xx,-7,zz,SEA_LANTERN);
        }
        p.put(12,14,1,GILT);
        p.put(12,13,1,SEA_LANTERN);
        p.put(12,12,1,CHISELED_QUARTZ_BLOCK);
        p.put(12,14,2,WHITE);
        p.put(12,15,1,END_ROD);
    }

    private static void keel(Stonework p){
        // A set of intersecting arches underneath the broad, walkable deck.
        for(int x=2;x<=22;x++)for(int z=2;z<=26;z++){
            int dx=Math.abs(x-12),dz=Math.abs(z-14);
            int r=dx+dz;
            int h=7-(int)Math.ceil(Math.hypot(dx,dz)*.93);
            if(dx==0 || dz==0)h=Math.max(h,2);
            if(r<13)h=Math.max(h,1);
            if(dx==dz && dx<=7)h=Math.max(2,h);
            if(h>0){
                p.post(x,-h,z,-1,dx==0 || dz==0?CHISELED_QUARTZ_BLOCK:CALCITE);
                p.put(x,-h,z,dx==dz?GILT:dx==0 || dz==0?COPPER:WHITE);
            }
        }
        p.put(12,-7,14,SEA_LANTERN);
        p.put(12,-8,14,END_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.EndRodBlock.FACING,DOWN));
        for(int x:new int[]{3,8,16,21})for(int z:new int[]{3,8,20,25}){
            int h=(x*7+z*11)%4+2;
            p.box(x-1,-1,z-1,x+1,-1,z+1,QUARTZ_BRICKS);
            p.post(x,-h,z,-2,BONE);
            p.put(x,-h,z,COPPER);
            p.put(x,-h-1,z,SEA_LANTERN);
        }
    }

    private static void sails(Stonework p,int side){
        // Three flights of feathers, tipped in honeycomb. Their supporting
        // spars begin over the walkable route at y10.
        int x0=12+side*5;
        p.post(x0,10,18,15,CHISELED_QUARTZ_BLOCK);
        p.rib(12+side*4,12,19,x0,13,18,COPPER);
        for(int flight=0;flight<3;flight++){
            int reach=7-flight,z=18-flight*3,y=15-flight*2;
            int tip=x0+side*reach,high=y+5-flight;
            p.rib(x0,y,z,tip,high,z,WHITE);
            p.rib(x0,Math.max(y-3,10),z,tip-side,high-1,z,FEATHER);
            for(int d=1;d<reach;d++){
                int h=y+(int)Math.floor((double)(5-flight)*d/reach);
                int x=x0+side*d;
                p.post(x,h-2,z,h-1,d==2?BLUE:FEATHER);
                p.put(x,h,z,QUARTZ_BRICKS);
                p.stair(x,h+1,z,QUARTZ_STAIRS,side<0?WEST:EAST);
            }
            p.put(tip,high,z,GILT);
            p.along(x0,y,z,18,COPPER);
            p.put(x0,y,z,GILT);
        }
    }

    private static void dial(Stonework p){
        for(int dx=-6;dx<=6;dx++)for(int dy=-4;dy<=6;dy++){
            double d=Math.hypot(dx,dy);
            if(d<4.5 || d>=5.68 || (dx>3 && dy>0 && dy<4))continue;
            int x=12+dx,y=15+dy;
            p.put(x,y,17,d>=5?GILT:CHISELED_QUARTZ_BLOCK);
            if(d>=5 && (dx==0 || dy==0 || Math.abs(dx)==Math.abs(dy)))p.put(x,y,16,OCHRE_FROGLIGHT);
        }
        for(int side:new int[]{-1,1}){
            p.rib(12+side*3,11,17,12+side*4,12,19,GILT);
            p.put(12+side*6,15,17,OCHRE_FROGLIGHT);
        }
        p.put(12,21,17,OCHRE_FROGLIGHT);
    }
}
