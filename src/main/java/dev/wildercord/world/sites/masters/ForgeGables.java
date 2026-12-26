package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A firebird balances on the gable of the Ember forge. At Crimson
 * forges it is the eclipse which sits above the smoke and the anvils. */
final class ForgeGables {
    private ForgeGables(){}
    private static final Block SOOT=POLISHED_BLACKSTONE_BRICKS;
    private static final Block CAP=POLISHED_BLACKSTONE_BRICK_STAIRS;
    private static final Block SCALE=RED_NETHER_BRICKS;
    private static final Block STUD=CUT_COPPER.waxed().exposed();
    private static final Block COAL=POLISHED_BLACKSTONE;
    private static final Block EMBER=SHROOMLIGHT;

    static void build(Stonework p,boolean crimson){
        Block trim=crimson?NETHER_BRICKS:CUT_COPPER.waxed().unaffected();
        Block stone=crimson?POLISHED_BLACKSTONE:POLISHED_BASALT;
        Block glass=crimson?STAINED_GLASS.red():STAINED_GLASS.orange();
        for(int s:new int[]{-1,1}){
            int x=8+5*s;
            // Glazed lantern boxes at each side of the ceremonial gate.
            for(int z:new int[]{2,12}){
                p.post(x,2,z,6,EMBER);
                p.post(x-s,2,z,6,glass);
                p.post(x+s,2,z,6,glass);
                int zz=z==2?z-1:z+1;
                p.post(x+s*2,1,zz,7,SOOT);
                p.put(x+s*2,6,zz,trim);
                for(int d=-1;d<=1;d++){
                    p.stair(x+d,5,zz,CAP,z==2?NORTH:SOUTH);
                    p.put(x+d,2,zz,WOOD);
                }
                p.put(x,4,zz,glass);
                p.put(x,3,zz,glass);
            }
            for(int z:new int[]{4,7,10}){
                int side=8+s*7;
                p.post(side,2,z,6,trim);
                p.post(side+s,1,z,5,stone);
                p.put(side+s,4,z,STUD);
                p.corbel(side+s,6,z,CAP,s>0?WEST:EAST);
            }
            for(int j=0;j<3;j++){
                p.post(8+s*(8-j),1,0,3+j*2,SOOT);
                p.put(8+s*(8-j),3+j*2,0,trim);
                p.stair(8+s*(8-j),4+j*2,0,CAP,s<0?EAST:WEST);
            }
            p.post(x,1,0,2,COAL);
            p.put(x,3,0,STUD);
            p.put(x,4,0,crimson?REDSTONE_BLOCK:EMBER);
            p.put(x,5,0,POLISHED_BLACKSTONE_BRICK_SLAB);
        }
        // A jewelled peak, curved edge and upturned tips. The flue has
        // to be open through the full depth of the pitched roof.
        for(int x=0;x<17;x++){
            int d=Math.abs(8-x);
            int y=8+new int[]{4,3,2,1,1,0,0,0,1}[d];
            for(int z=0;z<15;z++){
                if(x>=12 && x<=14 && z>=9 && z<=11)continue;
                int h=y+(z==0 || z==14?1:0);
                if(z==0 || z==14){
                    p.put(x,h-2,z,trim);
                    p.put(x,h-1,z,SOOT);
                }else if(z==1 || z==13){
                    p.post(x,7,z,h-1,d%3==0?stone:SCALE);
                    if(d==1)p.put(x,8,z,EMBER);
                }else if(d==0 || z==4 || z==8){
                    p.post(x,8,z,h,SOOT);
                }
                p.put(x,h,z,SOOT);
                if(x==8)p.put(x,h+1,z,POLISHED_BLACKSTONE_BRICK_SLAB);
                else p.stair(x,h+1,z,CAP,x<8?EAST:WEST);
            }
        }
        for(int z:new int[]{0,14}){
            p.put(8,13,z,STUD);
            for(int x:new int[]{0,16}){
                p.put(x,11,z,STUD);
                p.put(x,12,z,POLISHED_BLACKSTONE_WALL);
            }
        }
        for(int y:new int[]{8,13,15}){
            p.frame(12,y,9,14,11,trim);
            p.put(13,y,9,crimson?REDSTONE_BLOCK:EMBER);
        }
        p.put(13,15,10,AIR);
        // A raked front beam shields the entry. Set the school badge
        // between the banner poles, leaving the three-block passage open.
        p.across(5,7,0,11,SOOT);
        p.panel(6,11,0,new Block[]{SOOT,STUD,EMBER,crimson?REDSTONE_BLOCK:SCALE},
            crimson?new String[]{"00100","01310","13231","01310","00100"}:
                    new String[]{"  2  "," 323 "," 121 ","31213"," 212 "});
        p.put(8,5,0,STUD);
        if(crimson)eclipse(p);
        else firebird(p);
        p.frame(5,5,12,11,17,SOOT);
        for(int x:new int[]{5,11}){
            p.post(x,1,18,5,COAL);
            p.put(x,4,18,STUD);
            p.put(x,5,18,EMBER);
            p.put(x,6,18,POLISHED_BLACKSTONE_BRICK_SLAB);
        }
        // Interior valances above the dummies and smithing benches.
        for(int x:new int[]{2,14})for(int z:new int[]{5,8}){
            p.put(x,5,z,trim);
            p.put(x,6,z,STUD);
            p.corbel(x,4,z,CAP,x<8?WEST:EAST);
        }
    }

    private static final Block WOOD=STRIPPED_DARK_OAK_LOG;

    private static void firebird(Stonework p){
        for(int s:new int[]{-1,1}){
            for(int d=1;d<=8;d++){
                int x=8+s*d,z=5+(d-1)/3;
                int upper=12+new int[]{0,1,1,2,3,5,7,8,6}[d];
                int lower=11+(int)Math.floor(.29*d);
                for(int y=lower;y<=upper;y++){
                    Block b=y==upper?SOOT:y==lower?SCALE:y<lower+3?EMBER:SCALE;
                    if(d>=5 && y>=upper-2)b=COAL;
                    if(d>=4 && (y-lower==2 || y-lower==5))b=EMBER;
                    p.put(x,y,z,b);
                    p.put(x,y,z+1,b);
                }
                p.stair(x,upper+1,z,CAP,s<0?WEST:EAST);
                if(d>=4){
                    p.put(x,lower,z-1,COAL);
                    p.put(x,lower+1,z-1,SCALE);
                    p.put(x,upper-1,z-1,SCALE);
                    p.put(x,upper-2,z-1,EMBER);
                }
                if(d>=6)p.stair(x,lower-1,z,CAP,s<0?WEST:EAST);
                if(d==7)p.put(x,upper+2,z,STUD);
            }
        }
        p.post(8,12,5,16,SCALE);
        p.put(8,15,4,EMBER);
        p.put(8,14,4,STUD);
        p.put(8,17,5,STUD);
        p.put(8,18,5,SCALE);
        p.put(7,17,5,EMBER);
        p.put(7,17,4,COAL);
        p.stair(6,16,5,CUT_COPPER_STAIRS.waxed().exposed(),EAST);
        p.put(7,16,5,STUD);
        p.put(9,18,5,SCALE);
    }

    private static void eclipse(Stonework p){
        for(int x=1;x<=14;x++)for(int y=10;y<=22;y++){
            double a=Math.hypot(x-7,y-16);
            double b=Math.hypot(x-9,y-16);
            if(b<=4.45){
                p.put(x,y,7,b>3.4?EMBER:OBSIDIAN);
                p.put(x,y,8,b>3.4?SCALE:CRYING_OBSIDIAN);
            }
            if(a>6.35 || b<5.1)continue;
            p.put(x,y,6,b<5.8?REDSTONE_BLOCK:SCALE);
            p.put(x,y,7,SCALE);
            if(y==16 || y==12)p.put(x,y,6,STUD);
        }
        p.post(9,11,7,12,NETHER_BRICKS);
        p.post(7,11,6,13,SCALE);
        p.put(3,16,5,STUD);
        p.lamp(3,15,5,2,false);
    }
}
