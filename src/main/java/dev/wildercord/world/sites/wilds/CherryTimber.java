package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Timber framing, festival lamps and tiled irimoya roofs. Inward is
 * always +z, including in side-facing shops on either bank. */
final class CherryTimber {
    private CherryTimber(){}
    static final Block VERMILION=STRIPPED_MANGROVE_LOG;
    static final Block ROSE=STRIPPED_CHERRY_LOG;
    static final Block SEA=CUT_COPPER.waxed().oxidized();
    static final Block PLUM=DYED_TERRACOTTA.magenta();
    static final Block INDIGO=WOOL.blue();
    static final Block TILE=DEEPSLATE_TILE_STAIRS;
    static final Block SLATE=DEEPSLATE_TILE_SLAB;

    /** Tiled hips change to a raised gable at the third course. Outside
     * the plaster, visible rafters turn up into the end of the ridge. */
    static void irimoya(Stonework p,int cx,int y,int z0,int z1,int span,int drop,Block trim){
        int hip=Math.min(3,span/2);
        int rise=span-hip;
        apron(p,cx-span,z0,cx+span,z1,y,drop,trim);
        p.box(cx-span,y-1,z0,cx+span,y-1,z1,WOOD);
        for(int d=0;d<=span;d++){
            int inset=Math.min(hip,d);
            int h=y+Math.max(0,d-1);
            int a=z0+inset,b=z1-inset;
            int r=span-d;
            for(int s:new int[]{-1,1}){
                int x=cx+s*r;
                if(d<=hip){
                    int z=s<0?a:b;
                    p.across(cx-r,h,z,cx+r,INK);
                    for(int i=1-r;i<r;i++)
                        p.stair(cx+i,h+1,z,TILE,s<0?NORTH:SOUTH);
                }
                p.along(x,h,a,b,INK);
                if(r>0)for(int z=a;z<=b;z++)
                    p.stair(x,h+1,z,TILE,s<0?EAST:WEST);
                for(int k:new int[]{-1,1}){
                    int end=k<0?a:b;
                    p.put(x,h,end,trim);
                    if(d>hip){
                        p.post(x,y+hip,end,h-1,r==0 || r==rise-2?WOOD:CALCITE);
                        if(r==1 && d>=hip+3)p.put(x,h-2,end,OCHRE_FROGLIGHT);
                        p.put(x,h,end+k,WOOD);
                        p.put(x,h-1,end+k,trim);
                        if(r>0)p.stair(x,h+1,end+k,TILE,s<0?EAST:WEST);
                    }
                    if(d==hip)p.across(cx-r,h+1,end+k,cx+r,WOOD);
                }
            }
        }
        int high=y+span;
        p.along(cx,high,z0+hip-1,z1-hip+1,INK);
        p.along(cx,high+1,z0+hip-1,z1-hip+1,SLATE);
        for(int z:new int[]{z0+hip-1,z1-hip+1}){
            p.put(cx,high,z,trim);
            p.put(cx,high+1,z,AMBER);
            p.stair(cx,high+2,z,TILE,z<z1-hip?SOUTH:NORTH);
        }
    }

    /** A red paper globe with a thin cap and a gold tassel. */
    static void globe(Stonework p,int x,int y,int z,Block color){
        p.ledge(x,y+1,z,DARK_OAK_SLAB);
        p.put(x,y,z,OCHRE_FROGLIGHT);
        p.put(x,y-1,z,color);
        p.lamp(x,y-2,z,0,false);
    }

    /** Chain suspended between two tall poles. Alternate cream paper and
     * coloured oilskin so it remains legible in the dark. */
    static void strand(Stonework p,int x0,int y,int z,int x1,int ground,Block color){
        for(int x:new int[]{x0,x1}){
            p.post(x,ground+1,z,y,WOOD);
            p.put(x,ground+1,z,CHISELED_STONE_BRICKS);
            p.put(x,y+1,z,trimPost(color));
            p.put(x,y+2,z,SLATE);
        }
        for(int d=1;d<x1-x0;d++){
            int edge=Math.min(d,x1-x0-d);
            int h=y-Math.min(2,edge/3);
            int x=x0+d;
            p.put(x,h,z,DARK_OAK_FENCE);
            if(edge==3 || edge==6)p.put(x,h+1,z,DARK_OAK_FENCE);
            if(d%4==2){
                p.put(x,h,z,d%8==2?color:CALCITE);
                p.put(x,h-1,z,OCHRE_FROGLIGHT);
                p.lamp(x,h-2,z,0,false);
            }
        }
    }

    /** A mature flowering tree, with a forked trunk, four crowns on long
     * limbs and hanging flowers just above the pedestrian paths. */
    static void blossom(Stonework p,int x,int y,int z){
        p.rib(x,y+1,z,x+1,y+5,z,CHERRY_LOG);
        p.rib(x+1,y+5,z,x-1,y+9,z+1,CHERRY_LOG);
        int[][] limbs={{-3,6,-1},{4,7,-1},{-1,9,1},{2,6,3}};
        for(int[] limb:limbs){
            int u=x+limb[0],v=y+limb[1],w=z+limb[2];
            p.rib(x,y+4,z,u,v,w,CHERRY_LOG);
            for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
                int n=Math.floorMod(13*u+19*w+i*7+j*23,31);
                int d=i*i+j*j;
                if(d>7+n%4)continue;
                int top=d<5?2:1,drop=d<5?0:1+n%3;
                for(int h=-drop;h<=top;h++){
                    if(h==0 && d==0)continue;
                    p.leaf(u+i,v+h,w+j,CHERRY_LEAVES);
                }
            }
        }
        p.put(x+1,y+3,z,WOOD);
        p.put(x+1,y+3,z-1,WOOD);
        p.lamp(x+1,y+2,z-1,0,false);
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++)
            if(i*i+j*j>1 && i*i+j*j<=10 && Math.floorMod(i*13+j*19,7)<4)
                p.put(x+i,y+1,z+j,PINK_PETALS);
    }

    private static Block trimPost(Block color){return color==INDIGO?SEA:RED;}

    static void jamb(Stonework p,int x,int y,int z,int top,Block timber){
        p.post(x,y+1,z,top,timber);
        p.put(x,y+1,z,CHISELED_STONE_BRICKS);
        p.put(x,top-1,z,WOOD);
        p.put(x,top,z,BRONZE);
        p.corbel(x-1,top-1,z,DARK_OAK_STAIRS,EAST);
        p.corbel(x+1,top-1,z,DARK_OAK_STAIRS,WEST);
    }

    static void shoji(Stonework p,int cx,int y,int z,int half,int depth,int h,Block timber){
        screen(p,cx-half,y,z,cx+half,h,timber);
        screen(p,cx-half,y,z+depth,cx+half,h,timber);
        for(int side:new int[]{-1,1})
            screen(p.at(cx+side*half,y,z,WEST),0,0,0,depth,h,timber);
    }

    /** A double lintel carries a swept extrados and hanging prayer slips. */
    static void torii(Stonework p,int cx,int y,int z,int half,int high,Block color){
        int top=y+high;
        for(int side:new int[]{-1,1}){
            int x=cx+side*half;
            p.post(x,y+1,z,top,RED);
            p.put(x,y+1,z,POLISHED_BLACKSTONE);
            p.put(x,y+2,z,WOOD);
            p.put(x,top,z,VERMILION);
            p.post(x,y+1,z+1,y+3,VERMILION);
            p.put(x,top+1,z,BRONZE);
            for(int i=0;i<3;i++)p.put(x+side*(i+1),top+1+i/2,z,i==0?INK:SLATE);
            p.lamp(x-side,top-3,z,0,false);
        }
        p.across(cx-half-1,top-2,z,cx+half+1,color);
        p.across(cx-half-2,top,z,cx+half+2,RED);
        p.across(cx-half,top+1,z,cx+half,INK);
        p.put(cx,top-1,z,WOOD);
        p.put(cx,top-1,z-1,AMBER);
        for(int s:new int[]{-1,1}){
            int x=cx+s*(half+3);
            p.put(x,top+1,z,RED);
            p.stair(x,top+2,z,TILE,s<0?WEST:EAST);
        }
    }
}
