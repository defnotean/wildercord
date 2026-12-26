package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static dev.wildercord.world.sites.wilds.CherryTimber.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** An avenue of paper lanterns runs to the forge. Cross the water
 * between two beacon towers and pass below the cats' lantern house. */
final class CherryFestival {
    private CherryFestival(){}

    static void build(Stonework p){
        gate(p);
        nekoJinja(p.at(49,0,32,EAST));
        tea(p);
        for(int z:new int[]{22,32,41})strand(p,26,z==32?9:8,z,38,0,z==32?PLUM:RED);
        for(int side:new int[]{-1,1}){
            int x=32+side*5;
            Block silk=side<0?RED:PLUM;
            for(int d=-2;d<=2;d++){
                p.across(x-1,5,27+d,x+1,d%2==0?silk:CALCITE);
                p.put(x+2*side,4,27+d,d%2==0?silk:ROSE);
                p.put(x-2*side,4,27+d,d%2==0?silk:CALCITE);
            }
            for(int z:new int[]{25,29}){
                p.put(x,6,z,WOOD);
                p.lamp(x-2*side,3,z,0,false);
            }
            for(int z:new int[]{35,38}){
                p.put(x,1,z,VERMILION);
                p.put(x,2,z,AMBER);
                p.put(x,3,z,ROSE);
                p.put(x,4,z,SLATE);
                for(int r:new int[]{-1,1}){
                    p.put(x+r,2,z,RED);
                    p.lamp(x+r,1,z,0,false);
                }
            }
        }
        irimoya(p,16,7,49,59,6,2,ROSE);
        brow(p,16,8,46,50,4,3,VERMILION);
        irimoya(p,30,6,50,57,5,1,BRONZE);
        p.box(26,5,54,28,12,56,POLISHED_BLACKSTONE_BRICKS);
        p.frame(26,12,54,28,56,BRONZE);
        p.put(27,13,55,CAMPFIRE);
        p.frame(26,13,54,28,56,IRON_BARS);
        gardenWall(p);
    }

    private static void gate(Stonework p){
        for(int x:new int[]{3,60}){
            screen(p,x-2,4,1,x+2,3,WOOD);
            p.box(x-2,7,1,x+2,7,5,WOOD);
            apron(p,x-2,1,x+2,5,8,1,RED);
            p.frame(x-2,8,1,x+2,5,INK);
            shoji(p,x,8,2,1,2,4,RED);
            p.box(x-1,12,2,x+1,12,4,INK);
            apron(p,x-1,2,x+1,4,12,2,WOOD);
            p.put(x,13,3,BRONZE);
            p.put(x,14,3,END_ROD);
        }
        torii(p,32,0,9,5,10,VERMILION);
        for(int x:new int[]{27,37}){
            p.post(x,1,6,5,RED);
            p.along(x,6,6,9,VERMILION);
            p.corbel(x,5,7,DARK_OAK_STAIRS,SOUTH);
            p.put(x,1,6,WOOD);
            p.put(x,7,6,AMBER);
            p.put(x,8,6,SLATE);
            globe(p,x,5,5,RED);
            p.put(x,6,5,WOOD);
        }
        // A second footbridge to the shrine, low and flush with the water.
        for(int x:new int[]{47,51})for(int z=12;z<=18;z++){
            p.put(x,0,z,WOOD);
            if(z%3==0){
                p.put(x,1,z,VERMILION);
                p.put(x,2,z,LANTERN);
            }else p.put(x,1,z,MANGROVE_FENCE);
        }
    }

    private static void nekoJinja(Stonework p){
        p.box(-9,7,-9,9,7,9,WOOD);
        p.frame(-10,7,-9,10,9,RED);
        apron(p,-10,-9,10,9,8,3,ROSE);
        for(int i=0;i<4;i++){
            p.frame(-10+i,8+i,-9+i,10-i,9-i,INK);
            for(int s:new int[]{-1,1}){
                int z=(9-i)*s;
                for(int x=-9+i;x<=9-i;x++)p.stair(x,9+i,z,TILE,s<0?NORTH:SOUTH);
                for(int k=-8+i;k<=8-i;k++)p.stair((10-i)*s,9+i,k,TILE,s<0?EAST:WEST);
            }
        }
        p.box(-6,11,-5,6,11,5,RED);
        shoji(p,0,12,-5,6,10,5,VERMILION);
        // Two carp-like ears clasp a high gold ridge. This building is a
        // town landmark, so both sides have a face above the upper gallery.
        irimoya(p,0,17,-5,5,6,3,RED);
        for(int side:new int[]{-1,1}){
            Stonework end=p.at(0,0,-6*side,side>0?NORTH:SOUTH);
            end.panel(-5,18,0,new Block[]{WOOD,CALCITE,ROSE,RED,OCHRE_FROGLIGHT,AMBER,INK},
                " 0       0 ",
                "02011111020",
                "02111111120",
                "01144144110",
                "22106160122",
                "01112521110",
                " 331151133 ");
            for(int s:new int[]{-1,1}){
                int x=s*5;
                for(int i=0;i<4;i++){
                    end.post(x,18+i,0,18+i,i==3?INK:ROSE);
                    end.put(x+s,18+i,0,INK);
                    end.put(x+s,18+i,1,INK);
                    end.put(x+s,18+i,2,RED);
                    end.put(x-s*(3-i),18+i,-1,INK);
                }
                end.put(x+s,22,0,BRONZE);
            }
            p.put(side*7,12,-6,VERMILION);
            p.put(side*7,13,-6,OCHRE_FROGLIGHT);
            p.put(side*7,14,-6,SLATE);
            for(int z:new int[]{-8,-5,-2,2,5,8})
                globe(p,side*11,6,z,z%2==0?RED:PLUM);
        }
        brow(p,0,9,-12,-7,6,4,VERMILION);
        p.across(-4,8,-11,4,VERMILION);
        p.put(0,8,-11,BRONZE);
        p.lamp(0,7,-11,1,false);
        for(int s:new int[]{-1,1}){
            jamb(p,5*s,1,-10,8,RED);
            p.post(s*4,8,-11,9,ROSE);
            p.put(s*4,7,-11,WOOL.white());
            p.put(s*4,6,-11,RED);
        }
    }

    private static void tea(Stonework p){
        irimoya(p,14,12,24,40,7,3,ROSE);
        Stonework front=p.at(22,0,32,WEST);
        brow(front,0,13,-2,5,5,4,ROSE);
        screen(front,-3,12,0,3,4,VERMILION);
        brow(front,0,7,-3,2,5,3,WOOD);
        for(int s:new int[]{-1,1}){
            jamb(front,5*s,1,-2,7,WOOD);
            globe(front,4*s,5,-2,SEA);
            front.post(6*s,8,0,11,VERMILION);
            front.put(6*s,10,-1,OCHRE_FROGLIGHT);
            front.put(6*s,9,-1,ROSE);
            front.lamp(6*s,8,-1,0,false);
            for(int z:new int[]{21,43}){
                p.post(14+5*s,2,z,6,WOOD);
                p.lamp(14+4*s,6,z,2,false);
            }
        }
        for(int x:new int[]{9,19}){
            p.post(x,8,23,11,WOOD);
            p.put(x,11,22,WOOD);
            p.lamp(x,10,22,1,false);
        }
    }

    private static void gardenWall(Stonework p){
        // The dry garden is viewed through three open stone moons.
        for(int mid:new int[]{41,47,53}){
            for(int x=-3;x<=3;x++){
                int d=Math.abs(x);
                int h=d==3?5:d==2?2:1;
                p.post(mid+x,1,61,h, d==3?WOOD:CALCITE);
                p.post(mid+x,6-h,61,5,CALCITE);
                p.put(mid+x,6,61,WOOD);
                p.stair(mid+x,7,60,TILE,NORTH);
                p.stair(mid+x,7,62,TILE,SOUTH);
                p.put(mid+x,7,61,INK);
            }
            p.put(mid,2,61,LANTERN);
            for(int side:new int[]{-1,1})p.leaf(mid+side*3,1,60,FLOWERING_AZALEA_LEAVES);
        }
    }
}
