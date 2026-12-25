package dev.wildercord.world.dungeons;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Lantern Bathhouse. A vented monitor roof crosses the long bathing
 * hall. The two copper-flashed stacks and the vault have separate roofs. */
final class BathhouseRoof {
    private BathhouseRoof(){}
    private static final Block BLUE=DYED_TERRACOTTA.blue();

    static void build(Stonework p){
        for(int z=2;z<=42;z+=5)for(int x:new int[]{3,35}){
            if(z>34)continue;
            for(int i=-1;i<=1;i++)p.pile(x,-1,z+i,POLISHED_DEEPSLATE);
        }
        for(int x:new int[]{3,9,15,23,29,35})for(int z:new int[]{0,33})
            for(int i=-1;i<=1;i++)p.pile(x+i,-1,z,STONE_BRICKS);
        for(int x:new int[]{12,19,26})p.pile(x,-1,41,STONE_BRICKS);
        apron(p,4,8,34,34,13,3,BRONZE);
        apron(p,12,35,26,42,12,2,WOOD);
        for(int i=0;i<4;i++){
            inset(p,4+i,13+i,8+i,34-i,34-i);
            inset(p,12+i,12+i,35+i,26-i,42-i);
        }
        p.across(15,16,38,23,INK);
        p.across(15,16,39,23,INK);
        p.box(8,16,12,30,16,30,INK);
        // Tall latticed steam vents, with openings between the timbers.
        for(int z:new int[]{12,30})screen(p,9,17,z,29,5,WOOD);
        for(int x:new int[]{9,29})for(int z=12;z<=30;z++){
            boolean beam=(z-12)%3==0;
            p.post(x,17,z,21,beam?WOOD:CALCITE);
            if(!beam){
                p.put(x,18,z,STAINED_GLASS.orange());
                p.put(x,19,z,OCHRE_FROGLIGHT);
                p.put(x,20,z,SPRUCE_FENCE);
            }
        }
        apron(p,9,12,29,30,21,3,BRONZE);
        for(int x=7;x<=31;x++){
            int d=Math.abs(x-19);
            int h=21+(int)Math.round(7*Math.pow((12-d)/12.,1.38));
            var face=x<19?EAST:WEST;
            for(int z=10;z<=32;z++){
                int tip=z==10 || z==32?1:0;
                if(z==12 || z==30){
                    p.post(x,21,z,h,d%4==0?WOOD:CALCITE);
                    if(d>0 && d<4)p.post(x,23,z,24,d==2?WOOD:OCHRE_FROGLIGHT);
                }
                p.put(x,h+tip,z,INK);
                if(d!=0)p.stair(x,h+tip+1,z,DEEPSLATE_TILE_STAIRS,face);
                if(tip!=0){
                    p.put(x,h,z,STRIPPED_SPRUCE_LOG);
                    p.put(x,h-1,z,WOOD);
                }
            }
        }
        p.along(19,29,10,32,INK);
        for(int z:new int[]{10,32}){
            p.put(19,30,z,BRONZE);
            p.put(19,31,z,DEEPSLATE_TILE_SLAB);
            p.lamp(19,26,z,2,false);
        }
        for(int x:new int[]{9,29}){
            // Small guest dormers interrupt the sweep on the lower roof.
            screen(p,x-3,13,8,x+3,4,WOOD);
            brow(p,x,16,6,13,5,3,BRONZE);
            for(int z:new int[]{14,21,28}){
                int end=x<19?2:36;
                p.post(end,5,z,10,STRIPPED_SPRUCE_LOG);
                p.put(end,5,z,STONE_BRICKS);
                p.put(end,11,z,RED);
                p.lamp(end,10,z+1,1,false);
            }
        }
        stack(p,9,26,30);
        stack(p,29,24,27);
        entrance(p);
        // A moon window and a row of hooded lamps on the rear vault.
        for(int x=13;x<=25;x++){
            p.put(x,6,43,STRIPPED_SPRUCE_LOG);
            p.put(x,10,43,WOOD);
            if((x-13)%3==0){
                p.post(x,5,43,10,STRIPPED_DARK_OAK_LOG);
                p.put(x,5,43,STONE_BRICKS);
                p.put(x,10,44,WOOD);
                p.lamp(x,9,44,1,false);
            }
        }
        p.panel(16,11,43,new Block[]{WOOD,BRONZE,STAINED_GLASS.orange(),OCHRE_FROGLIGHT,BLUE},
            "  111  "," 12321 ","1231321","1331331","1231321"," 12321 ","  111  ");
        brow(p,19,12,39,45,6,3,BRONZE);
        for(int side:new int[]{-1,1}){
            int x=19+16*side;
            for(int z=9;z<=33;z++){
                p.put(x,6,z,RED);
                p.put(x,7,z,MANGROVE_FENCE);
                if((z-9)%5==0){
                    p.post(x,7,z,11,WOOD);
                    p.put(x+side,11,z,STRIPPED_SPRUCE_LOG);
                    p.lamp(x+side,10,z,1,false);
                }
            }
        }
    }

    private static void inset(Stonework p,int a,int y,int c,int b,int d){
        p.frame(a,y,c,b,d,DARK_OAK_PLANKS);
        for(int x=a;x<=b;x++){
            p.stair(x,y+1,c,DEEPSLATE_TILE_STAIRS,NORTH);
            p.stair(x,y+1,d,DEEPSLATE_TILE_STAIRS,SOUTH);
        }
        for(int z=c+1;z<d;z++){
            p.stair(a,y+1,z,DEEPSLATE_TILE_STAIRS,EAST);
            p.stair(b,y+1,z,DEEPSLATE_TILE_STAIRS,WEST);
        }
    }

    private static void stack(Stonework p,int x,int z,int cap){
        for(int y=16;y<=cap;y++){
            var bricks=y==cap || y==cap-3?BRONZE:y%5==0?POLISHED_TUFF:TUFF_BRICKS;
            p.frame(x-1,y,z-1,x+1,z+1,bricks);
        }
        p.put(x,cap-2,z,BRICKS);
        p.put(x,cap-1,z,CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT,true));
        p.put(x,cap,z,AIR);
        p.frame(x-1,cap+1,z-1,x+1,z+1,DEEPSLATE_BRICK_SLAB);
    }

    private static void entrance(Stonework p){
        brow(p,19,12,4,12,8,5,STRIPPED_OAK_LOG);
        p.panel(16,15,5,new Block[]{WOOD,BRONZE,BLUE,OCHRE_FROGLIGHT,STRIPPED_OAK_LOG},
            "   1   ","  414  "," 44344 ","4411144"," 20202 ");
        for(int x:new int[]{13,25}){
            p.post(x,5,5,11,STRIPPED_DARK_OAK_LOG);
            p.put(x,5,5,STONE_BRICKS);
            p.put(x,9,5,RED);
            p.put(x,10,5,BRONZE);
            p.put(x,11,4,WOOD);
            p.lamp(x,10,4,1,false);
            for(int z=3;z<=7;z++){
                p.put(x,5,z,MANGROVE_FENCE);
                if(z%2==0)p.put(x,6,z,LANTERN);
            }
        }
        // Indigo noren above the existing open door and its wall banners.
        p.across(15,10,5,23,WOOD);
        p.across(15,9,5,23,BLUE);
        for(int x:new int[]{15,17,19,21,23})p.put(x,8,5,BLUE);
        for(int x:new int[]{16,18,20,22})p.put(x,9,5,STAINED_GLASS.lightBlue());
    }
}
