package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The two schools keep the same fourteen-post climb behind the
 * lintel. The wings and conductor towers project into the front court. */
final class SkyStandards {
    private SkyStandards(){}
    private static final Block BRASS=CUT_COPPER.waxed().exposed();
    private static final Block GOLD=HONEYCOMB_BLOCK;
    private static final Block JADE=CUT_COPPER.waxed().oxidized();
    private static final Block TILE=DEEPSLATE_TILES;
    private static final Block AMBER=OCHRE_FROGLIGHT;

    static void build(Stonework p,boolean thunder){
        for(int side:new int[]{-1,1}){
            int x=7+side*6;
            int inner=x-side;
            for(int d=0;d<3;d++){
                int z=5+d;
                p.post(x,1,z,2+d,STONE_BRICKS);
                p.stair(x,3+d,z,STONE_BRICK_STAIRS,NORTH);
                p.put(inner,1,z,CHISELED_STONE_BRICKS);
            }
            for(int n:new int[]{5,9,12}){
                p.put(x,n,7,thunder?BRASS:JADE);
                p.put(inner,n,7,BRASS);
                p.put(inner,n,6,GOLD);
            }
            p.post(x,1,4,3,CHISELED_STONE_BRICKS);
            p.put(x,4,4,thunder?BRASS:JADE);
            p.put(x,5,4,AMBER);
            p.put(x,6,4,thunder?TILE:DARK_OAK_SLAB);
            p.post(inner,1,5,3,thunder?TILE:STRIPPED_SPRUCE_LOG);
            p.put(inner,3,4,thunder?GOLD:JADE);
            p.lamp(inner,2,4,0,false);
        }
        if(thunder)storm(p);
        else gale(p);
    }

    private static void gale(Stonework p){
        for(int x=0;x<=14;x++){
            int d=Math.abs(x-7);
            int h=d==7?22:d>=5?21:20;
            for(int z=5;z<=8;z++){
                p.put(x,h-1,z,STRIPPED_SPRUCE_LOG);
                p.put(x,h,z,JADE);
                p.put(x,h+1,z,QUARTZ_SLAB);
                if(d==7)p.put(x,h,z,BRASS);
                if(d==5 || d==6)p.post(x,16,z,h-2,z<=6?STRIPPED_SPRUCE_LOG:STRIPPED_OAK_LOG);
            }
            p.put(x,15,5,d==5 || d==6?BRASS:QUARTZ_BRICKS);
            if(d==4)p.lamp(x,18,6,1,false);
        }
        for(int s:new int[]{-1,1}){
            int x=7+s*6;
            p.put(x+s,23,6,GOLD);
            p.put(x+s,24,6,END_ROD);
            p.across(x-1,18,5,x+1,JADE);
            p.put(x,17,5,AMBER);
            p.put(x,16,5,BRASS);
            // The longest primary feathers arc down and out toward the
            // viewer. The underside returns to a deep jade shoulder.
            for(int i=0;i<=5;i++){
                int z=5-i;
                int top=15-i;
                int bottom=14-2*i;
                int u=x-s*(5-i)/3;
                for(int y=bottom;y<=top;y++){
                    int a=u-s*Math.max(0,(top-y)/4);
                    if(y==bottom && i>0){
                        p.put(a,y,z,CALCITE);
                        p.corbel(a,y-1,z,QUARTZ_STAIRS,NORTH);
                    }else if(y==top){
                        p.stair(a,y,z,QUARTZ_STAIRS,NORTH);
                        p.put(a,y-1,z,QUARTZ_BRICKS);
                    }else p.put(a,y,z,y%3==0?CALCITE:QUARTZ_BLOCK);
                }
                if(i>1){
                    int x2=u-s*2;
                    p.put(x2,top-2,z,SMOOTH_QUARTZ);
                    p.corbel(x2,top-3,z,QUARTZ_STAIRS,NORTH);
                    p.put(x2,top-1,z,QUARTZ_SLAB);
                }
            }
            // Streamers suspended from the higher corners.
            p.post(x,12,1,20,DARK_OAK_FENCE);
            p.put(x,21,1,GOLD);
            for(int i=0;i<=4;i++){
                int h=20-(i==0 || i==4?0:i==2?2:1);
                p.put(x,h,1+i,WOOL.white());
                p.put(x,h-1,1+i,i%2==0?WOOL.white():WOOL.lightGray());
            }
        }
        p.panel(5,21,4,new Block[]{GOLD,JADE,DYED_TERRACOTTA.white(),AMBER},
            "00000","01110","01300","01010","00110","00000");
        p.put(7,16,5,JADE);
    }

    private static void storm(Stonework p){
        for(int s:new int[]{-1,1}){
            int x=7+5*s;
            p.box(x-1,5,5,x+1,17,7,TILE);
            p.post(x+s,5,4,14,CHISELED_DEEPSLATE);
            p.post(x-s,4,4,15,POLISHED_BASALT);
            p.post(x,5,4,17,BRASS);
            int[] bolt={1,1,0,-1,0,1,1,0,-1,0,0};
            for(int i=0;i<bolt.length;i++){
                int off=bolt[i];
                p.put(x+s*off,6+i,3,AMBER);
                if(i>0 && bolt[i-1]!=off)p.put(x+s*bolt[i-1],i+6,3,GOLD);
            }
            p.across(x-1,17,4,x+1,BRASS);
            p.across(x-1,18,4,x+1,AMBER);
            for(int i=-1;i<=1;i++){
                int high=i==0?22:i==-1?19:20;
                p.post(x+s*i,18,5,high,i==0?TILE:POLISHED_BASALT);
                p.put(x+s*i,high,5,BRASS);
                p.put(x+s*i,high+1,5,AMBER);
                p.put(x+s*i,high+2,5,LIGHTNING_ROD.waxed().unaffected());
            }
            p.put(x,17,6,AMBER);
            p.along(x,18,5,8,TILE);
            p.post(x,19,7,20,IRON_BARS);
            p.put(x,21,7,LIGHTNING_ROD.waxed().unaffected());
        }
        p.box(3,19,5,11,19,7,TILE);
        p.across(3,18,5,11,BRASS);
        p.across(3,19,4,11,BRASS);
        for(int x:new int[]{4,7,10}){
            p.put(x,20,5,AMBER);
            p.put(x,21,5,LIGHTNING_ROD.waxed().unaffected());
            p.put(x,15,5,BRASS);
            p.post(x,x==7?12:13,5,14,IRON_CHAIN);
            int y=x==7?10:11;
            p.put(x,y+1,5,GOLD);
            p.put(x,y,5,BRASS);
            p.lamp(x,y-1,5,0,false);
            if(x==7){
                p.stair(x-1,y,5,CUT_COPPER_STAIRS.waxed().exposed(),EAST);
                p.stair(x+1,y,5,CUT_COPPER_STAIRS.waxed().exposed(),WEST);
            }
        }
        p.panel(5,20,3,new Block[]{TILE,BRASS,AMBER},
            " 111 ","10221","02220","12201"," 111 ");
        p.put(7,17,4,BRASS);
    }
}
