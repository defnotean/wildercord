package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Slope-aware stone quays and steps on the old earthen town platform. */
final class CherryBanks {
    private CherryBanks(){}
    enum District {
        FESTIVAL(32,MOSSY_STONE_BRICKS,CHERRY_PLANKS),
        KEEP(32,POLISHED_DEEPSLATE,RED),
        SPRINGS(30,MOSSY_COBBLESTONE,STRIPPED_SPRUCE_LOG),
        PORT(18,TUFF_BRICKS,STRIPPED_MANGROVE_LOG);

        final int gate;
        final Block stone,rail;
        District(int gate,Block stone,Block rail){this.gate=gate;this.stone=stone;this.rail=rail;}

        int ground(int z){
            return switch(this){
                case PORT -> 2;
                case SPRINGS -> z>=46?5:z>=20?2:0;
                default -> 0;
            };
        }
    }

    static void frame(Stonework p,District district,int road){
        for(int z:new int[]{0,67})for(int x=0;x<64;x++){
            if(z==0 && Math.abs(x-district.gate)<4)continue;
            face(p,district,x,z,x);
        }
        for(int x:new int[]{0,63})for(int z=1;z<67;z++)face(p,district,x,z,z);
        steps(p,district,road);
    }

    private static void face(Stonework p,District district,int x,int z,int column){
        int top=district.ground(z);
        int cell=column%8;
        boolean pier=cell<2 || (x==0 || x==63) && (z==0 || z==67);
        if(pier)p.pile(x,-7,z,district.stone);
        for(int y=-6;y<=top;y++){
            int hash=Math.floorMod(x*101+z*53+y*37,97);
            var material=hash<10?ANDESITE:hash<24?district.stone:STONE_BRICKS;
            if(pier)material=y==top || y==-4?CHISELED_STONE_BRICKS:district.stone;
            else if(y==top-1)material=district.stone;
            else if(y==top)material=(cell==4 || cell==6)?MOSS_BLOCK:POLISHED_ANDESITE;
            else if(y==top-2 && (cell==2 || cell==7))material=CRACKED_STONE_BRICKS;
            else if(y<top-2 && (hash%13==0 || hash%13==1))material=MOSSY_COBBLESTONE;
            p.put(x,y,z,material);
        }
        if(district==District.PORT && (z==0 || z==67) && x>=25 && x<=38)return;
        if(column%8==0 || column%8==1){
            p.put(x,top+1,z,district.rail);
            if(column%16==0){
                p.put(x,top+2,z,STONE_BRICK_WALL);
                p.put(x,top+3,z,LANTERN);
            }else p.put(x,top+2,z,DEEPSLATE_TILE_SLAB);
        }else if(district==District.PORT || district==District.SPRINGS){
            if(column%8==5)p.leaf(x,top+1,z,FLOWERING_AZALEA_LEAVES);
            else p.put(x,top+1,z,district==District.PORT?MANGROVE_FENCE:SPRUCE_FENCE);
        }else if(column%8==4 || column%8==5){
            p.leaf(x,top+1,z,column%8==4?CHERRY_LEAVES:AZALEA_LEAVES);
        }
    }

    static int rise(int road,int top,int z){
        if(road<top)return Math.min(top,road+z+1);
        return Math.max(top,road-z);
    }

    private static void steps(Stonework p,District district,int road){
        int cx=district.gate,top=district.ground(0),n=Math.abs(road-top);
        for(int z=0;z<=8;z++){
            int y=rise(road,top,z);
            for(int x=cx-3;x<=cx+3;x++){
                boolean side=Math.abs(x-cx)==3;
                if(z==0)p.pile(x,-7,z,district.stone);
                p.post(x,-6,z,y-1,side?district.stone:STONE_BRICKS);
                if(side){
                    p.put(x,y,z,CHISELED_STONE_BRICKS);
                    p.post(x,y+1,z,Math.max(top,y)+1,district.stone);
                    p.put(x,Math.max(top,y)+1,z,district.rail);
                    if(z==0 || z==6)p.put(x,Math.max(top,y)+2,z,LANTERN);
                }else{
                    p.post(x,y+1,z,Math.max(y+3,top+3),AIR);
                    if(z<n)p.stair(x,y,z,STONE_BRICK_STAIRS,road<top?NORTH:SOUTH);
                    else p.put(x,y,z,x==cx?POLISHED_ANDESITE:SMOOTH_STONE);
                }
            }
        }
    }
}
