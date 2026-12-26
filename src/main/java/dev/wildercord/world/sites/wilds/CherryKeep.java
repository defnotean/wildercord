package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static dev.wildercord.world.sites.wilds.CherryTimber.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** White plaster on a battered stone base. Double gate, stacked watch
 * towers, an open lantern market and four roofs over the temple bell. */
final class CherryKeep {
    private CherryKeep(){}

    static void build(Stonework p){
        watch(p,4,4);
        watch(p,59,4);
        watch(p,59,63);
        gatehouse(p);
        pagoda(p);
        armoury(p);
        arcade(p);
        herbHall(p);
    }

    private static void watch(Stonework p,int x,int z){
        p.frame(x-3,4,z-3,x+3,z+3,CHISELED_STONE_BRICKS);
        shoji(p,x,5,z-2,2,4,4,WOOD);
        p.box(x-2,9,z-2,x+2,9,z+2,INK);
        apron(p,x-2,z-2,x+2,z+2,9,2,WOOD);
        shoji(p,x,10,z-1,1,2,4,RED);
        irimoya(p,x,14,z-2,z+2,2,2,BRONZE);
        for(int side:new int[]{-1,1}){
            p.post(x+side*2,5,z-2,8,WOOD);
            p.put(x+side*2,7,z-3,RED);
            p.lamp(x+side*2,6,z-3,1,false);
        }
    }

    private static void gatehouse(Stonework p){
        for(int s:new int[]{-1,1}){
            int x=32+s*5;
            p.box(x-1,1,2,x+1,6,6,POLISHED_DEEPSLATE);
            p.box(x-1,4,2,x+1,5,6,STONE_BRICKS);
            for(int z:new int[]{1,7}){
                jamb(p,x,0,z,9,VERMILION);
                p.post(x+s,3,z,8,WOOD);
                p.post(x+s*2,1,z,6,CHISELED_STONE_BRICKS);
                p.corbel(x-s,6,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
            }
            globe(p,x,6,0,RED);
            p.along(x,7,0,6,WOOD);
            p.put(x,4,0,BRONZE);
            for(int z=9;z<=14;z++){
                p.put(32+4*s,1,z,RED);
                p.put(32+4*s,2,z,z==9 || z==14?WOOD:MANGROVE_FENCE);
                if(z==9 || z==14)p.put(32+4*s,3,z,LANTERN);
            }
        }
        p.box(25,9,2,39,9,6,WOOD);
        p.across(25,8,2,39,WOOD);
        p.across(25,8,6,39,WOOD);
        shoji(p,32,10,2,7,4,4,WOOD);
        p.across(27,10,1,37,RED);
        p.across(27,11,1,37,MANGROVE_FENCE);
        for(int x:new int[]{25,28,32,36,39}){
            p.post(x,9,1,11,VERMILION);
            p.put(x,11,1,BRONZE);
        }
        irimoya(p.at(32,0,4,WEST),0,14,-7,7,2,2,RED);
        brow(p,32,14,0,4,5,3,BRONZE);
        p.panel(30,11,0,new Block[]{WOOD,AMBER,OCHRE_FROGLIGHT},
            " 010 ","01210"," 010 ");
        p.across(29,8,1,35,WOOD);
        p.lamp(32,8,4,1,false);
        for(int s:new int[]{-1,1}){
            int start=s<0?8:41;
            for(int i=start;i<start+15;i++){
                p.stair(i,5,0,TILE,NORTH);
                p.stair(i,5,2,TILE,SOUTH);
                p.put(i,5,1,INK);
                if((i-start)%4==1){
                    p.post(i,2,0,4,WOOD);
                    p.put(i,3,1,OCHRE_FROGLIGHT);
                }
            }
        }
    }

    private static void pagoda(Stonework p){
        // Stagger the balconies, raised dormers and gallery rails so each
        // story has its own shadow line. Leave the original dais and bell.
        for(int r=0;r<4;r++){
            int h=8+6*r;
            int a=6-r;
            int b=5-r;
            if(r>0)shoji(p,32,h-5,32-b,a,2*b,5,WOOD);
            p.box(32-a,h-1,32-b,32+a,h-1,32+b,VERMILION);
            p.frame(32-a,h,32-b,32+a,32+b,INK);
            if(r<3)p.box(33-a,h,33-b,31+a,h,31+b,WOOD);
            apron(p,32-a,32-b,32+a,32+b,h,3,r==2?BRONZE:WOOD);
            for(int s:new int[]{-1,1}){
                if(r<3){
                    p.across(32-a,h+1,32+s*b,32+a,MANGROVE_FENCE);
                    p.along(32+s*a,h+1,32-b,32+b,MANGROVE_FENCE);
                    for(int k:new int[]{-1,1})p.put(32+k*a,h+1,32+s*b,BRONZE);
                }
                if(r>0)for(int k:new int[]{-1,1})p.post(32+k*a,h-5,32+s*b,h-2,WOOD);
                if(r==3)break;
                int width=r==0?5:3;
                if((r&1)==0)brow(p.at(32,h,32+s*(b+4),s<0?NORTH:SOUTH),0,1,0,4,width,3,BRONZE);
                else brow(p.at(32+s*(a+4),h,32,s<0?EAST:WEST),0,1,0,4,4,3,BRONZE);
            }
        }
        irimoya(p.at(32,0,32,WEST),0,26,-4,4,3,2,BRONZE);
        for(int side:new int[]{-1,1}){
            // Gilt tail curled back over the gable.
            int x=32+4*side;
            p.post(x,28,32,31,BRONZE);
            p.put(x,30,31,AMBER);
            p.put(x+side,29,32,AMBER);
            p.put(x-side,31,32,AMBER);
            p.put(x-side,32,32,BRONZE);
            p.put(x-2*side,32,32,AMBER);
            p.put(x+side,30,31,OCHRE_FROGLIGHT);
            p.post(32+6*side,2,28,6,RED);
            p.post(32+6*side,2,36,6,RED);
            for(int z:new int[]{27,37})globe(p,32+6*side,5,z,RED);
        }
    }

    private static void armoury(Stonework p){
        irimoya(p,14,12,20,40,7,3,RED);
        Stonework front=p.at(21,0,30,WEST);
        for(int s:new int[]{-1,1}){
            brow(front,s*6,12,-2,4,4,3,WOOD);
            screen(front,s*6-2,12,0,s*6+2,3,VERMILION);
            jamb(front,5*s,1,-2,7,WOOD);
            front.post(5*s,8,-1,11,WOOD);
            front.post(4*s,8,-1,10,INDIGO);
            front.lamp(4*s,6,-2,1,false);
        }
        brow(front,0,8,-3,2,5,3,BRONZE);
        front.panel(-1,9,-3,new Block[]{SEA,BRONZE},"010","101","010");
        // Stand the tools under an open, low lean-to. Keep the forge lit.
        for(int x:new int[]{6,15})for(int z:new int[]{45,53})jamb(p,x,1,z,6,WOOD);
        for(int x=5;x<=16;x++)for(int z=44;z<=54;z++){
            if(x>=8 && x<=10 && z>=47 && z<=50)continue;
            int h=6+(16-x)/3;
            p.put(x,h,z,z==44 || z==54?WOOD:INK);
            p.stair(x,h+1,z,TILE,WEST);
        }
        p.frame(7,11,46,11,51,POLISHED_BLACKSTONE_BRICK_SLAB);
        p.frame(8,12,47,10,50,BRONZE);
        p.frame(8,14,47,10,50,IRON_BARS);
    }

    private static void arcade(Stonework p){
        // The cloth market used to be one enormous flat flag. Each
        // seller now has their own stall facing a central open street.
        for(int s:new int[]{-1,1}){
            int x=s<0?43:56;
            for(int i=0;i<4;i++){
                int z=19+i*6;
                Block cloth=s<0?(i%2==0?RED:SEA):(i%2==0?PLUM:AMBER);
                for(int dz=-3;dz<=3;dz++){
                    int v=z+dz;
                    p.put(x,6,v,WOOD);
                    p.put(x+s,6,v,INK);
                    p.put(x+s*2,5,v,WOOD);
                    p.stair(x+s*2,6,v,TILE,s<0?EAST:WEST);
                    for(int j=1;j<=3;j++){
                        p.put(x-s*j,6-j/2,v,(Math.abs(dz)&1)==0?cloth:CALCITE);
                        if(j==3 && Math.abs(dz)%2==0)p.put(x-s*j,4,v,cloth);
                    }
                }
                for(int k:new int[]{-1,1}){
                    int v=z+k*3;
                    p.post(x-s*2,1,v,5,VERMILION);
                    p.post(x+s,1,v,5,WOOD);
                    p.across(x-2,5,v,x+2,WOOD);
                }
                p.lamp(x-s,5,z,2,false);
                globe(p,x-s*3,5,z,cloth);
                p.put(x-s*3,6,z,WOOD);
            }
        }
        for(int z:new int[]{16,28,40}){
            strand(p,45,9,z,54,0,RED);
            if(z==28)continue;
            brow(p,49,8,z-1,z+1,5,3,WOOD);
        }
    }

    private static void herbHall(Stonework p){
        irimoya(p.at(30,0,55,WEST),0,6,-9,9,6,2,ROSE);
        brow(p,30,7,46,53,4,3,SEA);
        jamb(p,27,0,47,6,WOOD);
        jamb(p,33,0,47,6,WOOD);
        p.put(25,1,48,SPRUCE_PLANKS);
        p.put(35,1,48,SPRUCE_PLANKS);
        for(int x:new int[]{23,37})globe(p,x,4,48,SEA);
        for(int x:new int[]{22,23,24,36,37,38}){
            p.put(x,1,48,MOSS_BLOCK);
            p.leaf(x,2,48,FLOWERING_AZALEA_LEAVES);
        }
    }
}
