package dev.wildercord.world.dungeons;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The roofs of the mountain shrines and cherry towns. Sweep the corners
 * up, turn the ridges, then set the wall back behind the heavy timber. */
public final class PavilionRoof {
    private PavilionRoof(){}
    public static final Block INK=DEEPSLATE_TILES;
    public static final Block RED=DYED_TERRACOTTA.red();
    public static final Block AMBER=HONEYCOMB_BLOCK;
    public static final Block BRONZE=CUT_COPPER.waxed().exposed();
    public static final Block WOOD=STRIPPED_DARK_OAK_LOG;

    /** Deep, upturned eaves. The first course lies just beyond the wall. */
    public static void apron(Stonework p,int x0,int z0,int x1,int z1,int high,int reach,Block trim){
        for(int d=1;d<=reach;d++){
            int a=x0-d,b=x1+d,c=z0-d,e=z1+d;
            for(int x=a;x<=b;x++){
                int corner=Math.min(x-a,b-x);
                lip(p,x,high,c,corner,NORTH,d,reach,trim);
                lip(p,x,high,e,corner,SOUTH,d,reach,trim);
            }
            for(int z=c+1;z<e;z++){
                int corner=Math.min(z-c,e-z);
                lip(p,a,high,z,corner,EAST,d,reach,trim);
                lip(p,b,high,z,corner,WEST,d,reach,trim);
            }
        }
    }

    private static void lip(Stonework p,int x,int y,int z,int corner,Direction face,int d,int reach,Block trim){
        int raise=d>=reach-1 && corner<3?1:0;
        int h=y-(d-1)/2+raise;
        if(d==1 || d==reach || raise>0)p.put(x,h-1,z,d==reach?trim:WOOD);
        if((d&1)==1)p.stair(x,h,z,DEEPSLATE_TILE_STAIRS,face);
        else p.put(x,h,z,DEEPSLATE_TILE_SLAB);
        if(d==reach && corner==0){
            p.put(x,h,z,INK);
            p.put(x,h+1,z,AMBER);
            p.stair(x,h+2,z,DEEPSLATE_TILE_STAIRS,face.getOpposite());
            p.lamp(x,h-2,z,1,false);
        }
    }

    /** A projecting gable that rises toward the centre, with a doubled
     * timber edge, a curved brow and a cap extending at each end. */
    public static void brow(Stonework p,int cx,int y,int z0,int z1,int half,int height,Block trim){
        for(int x=-half;x<=half;x++){
            double u=1-Math.abs((double)x/half);
            int h=y+(int)Math.round(height*u*u*(2.2-1.2*u));
            Direction face=x<0?EAST:WEST;
            for(int z=z0;z<=z1;z++){
                if(z>z0 && z<z1 && h>y)p.post(cx+x,y,z,h-1,WOOD);
                p.put(cx+x,h,z,INK);
                if(x!=0)p.stair(cx+x,h+1,z,DEEPSLATE_TILE_STAIRS,face);
                else p.put(cx,h+1,z,DEEPSLATE_TILE_SLAB);
                if(z==z0 || z==z1){
                    p.put(cx+x,h-1,z,trim);
                    if(h>y)p.corbel(cx+x,h-2,z,DARK_OAK_STAIRS,face.getOpposite());
                }
            }
        }
        for(int z:new int[]{z0,z1}){
            p.put(cx,y+height,z,AMBER);
            p.put(cx,y+height+1,z,INK);
            p.put(cx,y+height+2,z,BRONZE);
        }
    }

    /** Backlit shoji. A light warm strip sits between dark vertical mullions. */
    public static void screen(Stonework p,int x0,int y,int z,int x1,int h,Block timber){
        for(int x=x0;x<=x1;x++){
            boolean post=(x-x0)%4==0 || x==x1;
            p.post(x,y,z,y+h-1,post?timber:CALCITE);
            if(post)continue;
            for(int j=1;j<h-1;j++)p.put(x,y+j,z,j==1 || (x-x0)%4==2?OCHRE_FROGLIGHT:STAINED_GLASS.orange());
        }
        p.across(x0,y,z,x1,WOOD);
        p.across(x0,y+h-1,z,x1,WOOD);
    }
}
