package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static dev.wildercord.world.sites.wilds.CherryTimber.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Steam vents, an indigo curtain over a bath, a waterfall over basalt
 * columns and an inn that looks out over all three levels of the springs. */
final class CherrySprings {
    private CherrySprings(){}

    static void build(Stonework p){
        entrance(p);
        inn(p);
        falls(p);
        pools(p);
        tea(p);
        readingRoom(p);
        blossom(p,7,0,8);
        blossom(p,55,0,6);
    }

    private static void entrance(Stonework p){
        torii(p,30,0,10,4,8,SEA);
        strand(p,27,8,17,33,0,INDIGO);
        for(int z:new int[]{13,17,28,40}){
            int y=z<20?0:2;
            for(int x:new int[]{26,33}){
                if(z==28 && x==26)continue;
                p.put(x,y+1,z,MOSSY_COBBLESTONE);
                p.put(x,y+2,z,STONE_BRICK_WALL);
                p.put(x,y+3,z,LANTERN);
            }
        }
        // The low meadow is a shallow iris pond, crossed on a wooden jetty.
        for(int x=6;x<=23;x++)for(int z=3;z<=17;z++){
            int d=(x-15)*(x-15)+2*(z-11)*(z-11);
            if(d>70 || x<=10 && z>=7 && z<=11)continue;
            if(d>=48){
                p.put(x,0,z,d%4==1?MOSS_BLOCK:MOSSY_COBBLESTONE);
                if(d%5==0)p.leaf(x,1,z,AZALEA_LEAVES);
            }else{
                p.put(x,-1,z,d%12==1?SEA_LANTERN:GRAVEL);
                p.put(x,0,z,WATER);
                p.put(x,1,z,d%10==0?LILY_PAD:AIR);
            }
        }
        for(int z=10;z<=12;z++)for(int x=13;x<=24;x++){
            p.put(x,1,z,SPRUCE_SLAB);
            if(z==11 || x%4!=1)continue;
            p.post(x,-1,z,1,WOOD);
            p.put(x,2,z,LANTERN);
        }
        p.post(35,2,7,2,IRON_BARS);
        for(int x:new int[]{34,36}){
            p.put(x,1,7,MOSSY_COBBLESTONE_WALL);
            p.leaf(x,1,8,AZALEA_LEAVES);
        }
    }

    private static void inn(Stonework p){
        irimoya(p,15,13,25,42,8,3,SEA);
        // A clerestory crosses the long roof over a common room.
        Stonework side=p.at(24,0,33,WEST);
        brow(side,0,13,-3,9,6,5,BRONZE);
        screen(side,-4,13,-1,4,5,WOOD);
        side.across(-5,12,-1,5,VERMILION);
        for(int s:new int[]{-1,1}){
            jamb(side,s*5,3,-2,8,WOOD);
            jamb(side,s*5,8,-2,13,VERMILION);
            for(int j=0;j<3;j++){
                side.post(s*(2+j),6,-2,7,INDIGO);
                side.put(s*(2+j),5,-2,j%2==0?WOOL.lightBlue():INDIGO);
            }
            globe(side,s*5,6,-3,SEA);
            for(int u:new int[]{4,7}){
                side.post(u*s,10,-1,12,WOOD);
                side.lamp(u*s,11,-2,1,false);
            }
            for(int x:new int[]{7,12,18,23})jamb(p,x,3,s<0?22:45,8,WOOD);
        }
        brow(side,0,8,-4,1,5,3,SEA);
        brow(p,15,14,21,28,5,4,ROSE);
        screen(p,12,13,23,18,4,WOOD);
        // Two smoking flues mark the bath end of the lodging.
        for(int z:new int[]{28,38}){
            int high=z==28?20:17;
            p.box(5,8,z-1,7,high,z+1,TUFF_BRICKS);
            p.frame(5,high-1,z-1,7,z+1,BRONZE);
            p.put(6,high+1,z,CAMPFIRE);
            p.frame(5,high+1,z-1,7,z+1,IRON_BARS);
            p.frame(5,high+2,z-1,7,z+1,SLATE);
        }
    }

    private static void falls(Stonework p){
        // A spring issues from a narrow notch, with a stone lip behind
        // the drop so all the water drains directly into the lower pond.
        for(int x=45;x<=62;x++)for(int z=43;z<=60;z++){
            int dx=Math.abs(x-53),dz=Math.abs(z-48);
            int d=dx*dx+dz*dz;
            if(d>65 || z<45 && dx<2 || z<45 && dx>5 || x<=47 && z>=48)continue;
            int start=z<=45?3:6;
            int n=Math.floorMod(71*x+43*z+x*z,17);
            int top=6+(65-d)/6+n/5;
            if(dx<2 && z==45)top=13;
            if((dx==2 && z==45) || dx<2 && z==46)top=16;
            for(int y=start;y<=top;y++){
                Block b=y<=start+1?MOSSY_COBBLESTONE:y>=top-1?TUFF:n<7?BASALT:POLISHED_BASALT;
                p.put(x,y,z,y==top && n<10?MOSS_BLOCK:b);
            }
            if(n%4==0 && d>10){
                p.leaf(x,top+1,z,n==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(n==4)p.leaf(x,top+2,z,AZALEA_LEAVES);
            }
        }
        for(int x=52;x<=54;x++){
            p.box(x,3,44,x,14,44,WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,8));
            p.put(x,14,45,WATER);
            p.put(x,15,45,AIR);
            p.put(x,16,45,AIR);
            p.put(x,2,44,WATER);
            p.put(x,1,44,SEA_LANTERN);
        }
        for(int s:new int[]{-1,1}){
            int x=53+2*s;
            p.post(x,3,44,15,POLISHED_BASALT);
            p.put(x,15,44,MOSS_BLOCK);
            p.leaf(x,16,44,FLOWERING_AZALEA_LEAVES);
            for(int y=10;y<=14;y++)p.leaf(x+s,y,42,y%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
            p.put(x+s,15,42,MOSS_BLOCK);
            p.put(x+s,15,43,MOSS_BLOCK);
            p.put(x,9,43,SEA_LANTERN);
        }
        torii(p,53,18,49,3,6,WOOD);
        for(int x:new int[]{50,56})p.post(x,12,49,18,STONE_BRICKS);
        for(int x:new int[]{49,57})for(int z=34;z<42;z+=3)p.put(x,3,z,LILY_PAD);
    }

    private static void pools(Stonework p){
        for(int x:new int[]{33,41})for(int z:new int[]{35,43})jamb(p,x,2,z,9,WOOD);
        irimoya(p,37,9,35,43,4,2,SEA);
        // Indigo noren, divided above the keeper and the steps.
        for(int x=34;x<=40;x++)if(Math.abs(x-37)>1){
            p.post(x,6,35,8,INDIGO);
            p.put(x,6,35,x%2==1?WOOL.white():WOOL.lightBlue());
        }
        for(int x:new int[]{33,41})globe(p,x,7,34,SEA);
        for(int x=35;x<40;x++)p.stair(x,3,36,SPRUCE_STAIRS,NORTH);
        for(int x:new int[]{33,45})for(int z:new int[]{55,61})jamb(p,x,5,z,12,VERMILION);
        irimoya(p.at(39,0,58,WEST),0,12,-6,6,3,2,BRONZE);
        for(int x:new int[]{35,39,43}){
            p.put(x,11,55,WOOD);
            p.lamp(x,10,55,1,false);
            p.post(x,6,61,11,BAMBOO_BLOCK);
        }
        for(int x:new int[]{33,45}){
            p.put(x,6,48,WOOD);
            p.put(x,7,48,LANTERN);
        }
        for(int x=37;x<=41;x++){
            p.put(x,6,48,AIR);
            p.put(x,7,48,AIR);
            p.stair(x,5,48,STONE_BRICK_STAIRS,SOUTH);
        }
    }

    private static void tea(Stonework p){
        irimoya(p.at(47,0,25,WEST),0,8,-7,7,4,2,RED);
        brow(p,47,9,18,23,4,3,VERMILION);
        for(int x:new int[]{41,53}){
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
                int d=Math.max(Math.abs(dx),Math.abs(dz));
                if(dx*dx+dz*dz>5)continue;
                Block b=dx==0 || dz==0?WOOL.white():x==41?WOOL.red():PLUM;
                p.put(x+dx,8-d,15+dz,b);
                if(d==1)p.put(x+dx,6,15+dz,b);
            }
            p.put(x,9,15,BRONZE);
            p.put(x,8,15,WOOD);
        }
        p.box(46,7,25,48,14,27,MUD_BRICKS);
        p.frame(46,14,25,48,27,WOOD);
        p.put(47,15,26,CAMPFIRE);
        p.frame(46,15,25,48,27,IRON_BARS);
    }

    private static void readingRoom(Stonework p){
        irimoya(p,12,11,52,60,4,3,ROSE);
        for(int s:new int[]{-1,1}){
            p.post(12+s*4,7,52,10,RED);
            globe(p,12+s*4,9,51,ROSE);
            p.post(12+s*2,7,60,10,WOOD);
            p.put(12+s*2,9,59,OCHRE_FROGLIGHT);
        }
        brow(p,12,12,48,52,4,3,WOOD);
        for(int x:new int[]{9,15})for(int z=49;z>=47;z--){
            p.put(x,6,z,SPRUCE_PLANKS);
            p.put(x,7,z,SPRUCE_FENCE);
            if(z==47)p.put(x,8,z,LANTERN);
        }
        p.box(10,6,47,14,6,49,SPRUCE_PLANKS);
    }
}
