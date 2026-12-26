package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static dev.wildercord.world.sites.wilds.CherryTimber.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A town built on a pair of quays. A drum bridge, a covered bridge,
 * two boathouses and water gates frame views along the navigation. */
final class CherryQuay {
    private CherryQuay(){}

    static void build(Stonework p){
        for(int z:new int[]{0,67})
            waterGate(p.at(z==0?31:32,0,z,z==0?NORTH:SOUTH));
        for(int z:new int[]{12,24,38,54})strand(p,24,10,z,39,2,z==24?INDIGO:RED);
        torii(p,18,2,10,4,7,SEA);
        bridge(p);
        mill(p);
        lanternHouse(p);
        skiff(p);
        netYard(p);
        hill(p);
        blossom(p,9,2,9);
        blossom(p,48,2,9);
        for(int i=0;i<11;i++){
            int x=5+i;
            for(int z=12;z<=17;z++){
                int r=(x-10)*(x-10)+3*(z-15)*(z-15);
                if(r>28)continue;
                if(r>=18){
                    p.put(x,2,z,r%2==0?MOSS_BLOCK:MOSSY_COBBLESTONE);
                    if(r==19)p.leaf(x,3,z,FLOWERING_AZALEA_LEAVES);
                    continue;
                }
                p.put(x,1,z,r%9==0?SEA_LANTERN:GRAVEL);
                p.put(x,2,z,WATER);
                p.put(x,3,z,r==4?LILY_PAD:AIR);
            }
        }
        for(int z=17;z<=23;z++){
            p.across(12,2,z,15,SMOOTH_STONE);
            if(z==18 || z==21){
                p.put(11,3,z,TUFF_BRICKS);
                p.put(11,4,z,LANTERN);
            }
        }
    }

    private static void waterGate(Stonework p){
        for(int x:new int[]{-6,7}){
            int s=x<0?-1:1;
            p.box(x-1,0,0,x+1,6,3,TUFF_BRICKS);
            p.post(x,2,0,7,VERMILION);
            p.put(x,6,0,OCHRE_FROGLIGHT);
            p.put(x-s*2,5,0,SEA);
            p.corbel(x-s*2,4,0,STONE_BRICK_STAIRS,s<0?WEST:EAST);
            for(int j=1;j<=2;j++){
                p.put(x+j*s,2,4,TUFF_BRICKS);
                p.put(x+j*s,3,4,MANGROVE_FENCE);
            }
        }
        // Leave the end wall watertight. The dark bars, glowstone and
        // narrow stone rebates read as a sluice from either side.
        for(int x=-4;x<=5;x++){
            p.post(x,-1,0,1,POLISHED_BLACKSTONE_BRICKS);
            p.put(x,2,0,SEA);
            p.post(x,3,0,5,IRON_BARS);
            p.put(x,6,0,WOOD);
            if((x&1)==0)p.put(x,1,1,SEA_LANTERN);
        }
        p.box(-6,6,1,7,6,3,WOOD);
        p.across(-7,7,0,8,SEA);
        p.across(-7,7,4,8,VERMILION);
        for(int x=-7;x<=8;x++)for(int z=0;z<=4;z++){
            p.put(x,8-Math.abs(2-z)/2,z,INK);
            p.stair(x,9-Math.abs(2-z),z,TILE,z<2?NORTH:SOUTH);
            if(z==2)p.put(x,10,z,SLATE);
        }
        brow(p,0,9,0,4,4,3,SEA);
        for(int x:new int[]{-4,5})globe(p,x,6,4,RED);
    }

    private static void bridge(Stonework p){
        for(int base:new int[]{16,42}){
            for(int z:new int[]{base,base+4})for(int x=25;x<=38;x++){
                int d=Math.min(x-25,38-x);
                int h=d<2?3:d<4?4:5;
                p.post(x,d==0?0:h-1,z,h-1,d==0?WOOD:VERMILION);
                if(d==2 || d==4)p.corbel(x,h-2,z,MANGROVE_STAIRS,x<32?WEST:EAST);
                if(d==1 || d==4)p.put(x,h+1,z,RED);
            }
        }
        for(int x:new int[]{25,29,34,38})for(int z:new int[]{42,46}){
            int h=x==25 || x==38?4:6;
            p.post(x,h,z,10,RED);
            p.put(x,10,z,WOOD);
            p.put(x,9,z,BRONZE);
            p.lamp(x,9,z==42?41:47,1,false);
            p.put(x,10,z==42?41:47,WOOD);
        }
        irimoya(p.at(31,0,44,WEST),0,11,-7,6,2,2,SEA);
        brow(p,31,12,40,44,4,3,BRONZE);
    }

    private static void mill(Stonework p){
        irimoya(p,14,12,25,38,6,3,BRONZE);
        brow(p.at(20,0,31,WEST),0,13,-3,4,5,4,SEA);
        for(int x:new int[]{8,18})globe(p,x,6,22,SEA);
        // A high axle leaves the door and river path clear. The rim is
        // two blocks thick, with opposing buckets overhanging both faces.
        p.across(18,6,31,29,WOOD);
        p.post(25,1,31,6,CHISELED_STONE_BRICKS);
        p.put(29,6,31,BRONZE);
        p.put(30,6,31,SEA);
        for(int dz=-6;dz<=6;dz++)for(int dy=-6;dy<=6;dy++){
            int q=dy*dy+dz*dz;
            int y=6+dy,z=31+dz;
            if(q>=26 && q<=39){
                p.put(27,y,z,STRIPPED_SPRUCE_LOG);
                p.put(28,y,z,WOOD);
                if(Math.floorMod(Math.round(Math.atan2(dz,dy)*12/Math.PI),2)==0){
                    p.put(26,y,z,SPRUCE_PLANKS);
                    p.put(29,y,z,SPRUCE_PLANKS);
                }
                if(dz==0 || dy==0 || Math.abs(dz)==Math.abs(dy))p.put(29,y,z,BRONZE);
            }else if(q<26 && (dz==0 || dy==0 || Math.abs(dz)==Math.abs(dy))){
                p.put(27,y,z,WOOD);
                p.put(28,y,z,q<3?BRONZE:SPRUCE_FENCE);
            }
        }
        for(int z:new int[]{27,35}){
            p.post(23,3,z,7,WOOD);
            p.put(23,6,z,BRONZE);
            p.along(23,7,27,35,WOOD);
            p.corbel(23,6,z==27?28:34,DARK_OAK_STAIRS,z==27?SOUTH:NORTH);
        }
        p.stair(22,3,32,SPRUCE_STAIRS,WEST);
        p.stair(22,3,33,SPRUCE_STAIRS,WEST);
    }

    private static void lanternHouse(Stonework p){
        p.box(6,9,48,20,9,61,WOOD);
        apron(p,6,48,20,61,10,3,RED);
        p.box(7,10,49,19,10,60,INK);
        p.frame(6,10,48,20,61,SLATE);
        shoji(p,13,11,51,4,7,4,VERMILION);
        irimoya(p,13,15,51,58,4,3,ROSE);
        for(int side:new int[]{-1,1}){
            int x=13+6*side;
            for(int z=49;z<62;z+=4){
                p.post(x,11,z,12,WOOD);
                p.put(x,13,z,OCHRE_FROGLIGHT);
                p.put(x,14,z,RED);
            }
        }
        for(int z=50;z<=58;z++)p.stair(21,3,z,SPRUCE_STAIRS,WEST);
        brow(p.at(21,0,54,WEST),0,10,-2,3,5,4,RED);
        strand(p,7,9,45,19,2,PLUM);
    }

    private static void skiff(Stonework p){
        for(int z=27;z<=35;z++){
            int r=z==27 || z==35?0:1;
            p.across(32-r,0,z,32+r,SPRUCE_PLANKS);
            if(r==0){
                p.put(32,1,z,WOOD);
                p.put(32,2,z,BRONZE);
            }else{
                p.put(31,1,z,SPRUCE_SLAB);
                p.put(33,1,z,SPRUCE_SLAB);
                p.put(32,1,z,z==28 || z==34?SPRUCE_STAIRS:AIR);
            }
        }
        for(int x:new int[]{31,33})for(int z:new int[]{29,33})p.post(x,1,z,3,BAMBOO_FENCE);
        p.box(31,4,29,33,4,33,BAMBOO_MOSAIC_SLAB);
        p.along(32,4,29,33,RED);
        p.put(32,3,28,DARK_OAK_FENCE);
        p.lamp(32,3,29,0,false);
        p.put(32,1,30,SPRUCE_SLAB);
        p.put(32,1,32,SPRUCE_SLAB);
        irimoya(p,41,7,27,34,2,2,SEA);
        for(int z:new int[]{27,34}){
            p.post(35,3,z,5,VERMILION);
            p.put(35,5,z,LANTERN);
        }
    }

    private static void netYard(Stonework p){
        // Drying nets, a stack of lobster pots and a cooper's roof.
        irimoya(p.at(52,0,30,WEST),0,8,-5,5,4,2,SEA);
        for(int z:new int[]{26,34}){
            for(int x:new int[]{47,52,57})jamb(p,x,2,z,8,WOOD);
            p.across(47,7,z,57,WOOD);
            p.lamp(50,6,z,1,false);
            p.lamp(55,6,z,1,false);
        }
        for(int x:new int[]{50,54})for(int z=27;z<=30;z++){
            p.put(x,3,z,BARREL);
            if(z%2==0)p.put(x,4,z,BARREL);
        }
        for(int x=47;x<=59;x+=6){
            p.post(x,3,38,7,STRIPPED_SPRUCE_LOG);
            p.put(x,7,38,BRONZE);
            p.put(x,8,38,LANTERN);
            if(x==59)continue;
            p.across(x+1,7,38,x+5,WOOD);
            for(int i=1;i<6;i++)p.post(x+i,4+(i%3),38,6,BAMBOO_FENCE);
        }
        for(int x:new int[]{43,51,59}){
            p.post(x,3,6,6,WOOD);
            p.put(x,7,6,OCHRE_FROGLIGHT);
            p.put(x,8,6,SLATE);
        }
        strand(p,43,8,16,59,2,INDIGO);
        for(int x:new int[]{46,53})for(int z:new int[]{12,19}){
            p.box(x-1,3,z,x+1,3,z+1,SPRUCE_PLANKS);
            p.put(x,4,z,BARREL);
            p.put(x+1,4,z,BAMBOO_TRAPDOOR);
        }
    }

    private static void hill(Stonework p){
        for(int i=0;i<5;i++){
            int y=3+i,z=44+i*3;
            for(int x=49;x<=53;x++){
                p.stair(x,y,z,STONE_BRICK_STAIRS,NORTH);
                p.put(x,y,z+1,POLISHED_ANDESITE);
            }
            torii(p,51,y,z+1,3,6+i%2,WOOD);
            for(int x:new int[]{45,57}){
                p.post(x,y+1,z,y+2,STONE_BRICK_WALL);
                p.put(x,y+3,z,LANTERN);
            }
        }
        irimoya(p.at(51,0,62,WEST),0,12,-4,4,2,2,RED);
        shoji(p,51,14,61,2,3,3,RED);
        irimoya(p,51,17,61,64,2,2,ROSE);
        p.put(51,20,62,BRONZE);
        p.post(51,21,62,23,IRON_BARS);
        p.put(51,24,62,OCHRE_FROGLIGHT);
        for(int x:new int[]{46,56})globe(p,x,10,59,RED);
    }
}
