package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** A gilded necropolis and a clockmaker's palace. At both courts the
 * small gnomon stands out in the light from the door behind it. */
final class DesertPalace extends GreatCourt {
    private static final Block GOLD=GOLD_BLOCK;
    private static final Block BLUE=LAPIS_BLOCK;
    private static final Block GLASS=STAINED_GLASS.yellow();
    private static final Block LIGHT=OCHRE_FROGLIGHT;
    private static final Block CUT=CUT_SANDSTONE;
    private static final Block SAND=SMOOTH_SANDSTONE;
    private static final Block DARK=CHISELED_SANDSTONE;
    private static final Block RED_STONE=SMOOTH_RED_SANDSTONE;
    private static final Block TEAL=DARK_PRISMARINE;
    private static final Block JET=POLISHED_DEEPSLATE;
    private final boolean hourglass;

    private DesertPalace(SchoolPlan.Drawing plan,boolean alt){
        super(plan,alt?
            new SchoolPlan.Stone(TUFF,STONE_BRICKS,JET,SMOOTH_STONE,STONE_BRICK_STAIRS,LIGHT,BRASS):
            new SchoolPlan.Stone(SANDSTONE,CUT,DARK,SAND,SMOOTH_SANDSTONE_STAIRS,LIGHT,GOLD));
        hourglass=alt;
    }

    static void raise(SchoolPlan.Drawing plan,boolean alt){
        var school=new DesertPalace(plan,alt);
        school.court(36,44,10);
        if(alt)school.time();
        else school.sun();
        for(int s:SIDES)school.braziers(s);
    }

    private void sun(){
        SandJackal.sun(p);
        for(int s:SIDES){
            crag(39*s,8,25,43,14,CUT);
            crag(37*s,-29,19,29,3,SAND);
            plinth(43*s,0,14,12,16,4,CUT);
            for(int j=0;j<4;j++){
                int x=s*(31+8*j),z=-29;
                plinth(x,z,4,5,4,0,SAND);
                pylon(x,4,z,3,21);
                p.box(x-4,21,z-4,x+4,23,z+5,CUT);
                p.across(x-4,22,z-5,x+4,GOLD);
                p.across(x-4,23,z-5,x+4,BLUE);
            }
            SandJackal.statue(p,s);
            obelisk(s*51,-26,24,62,3);
            obelisk(s*26,-20,5,34,2);
            for(int i=0;i<3;i++){
                int h=30+i*9;
                int x=s*(11+i*6);
                int z=-16+i*8;
                plinth(x,z,6,6,0,1,CUT);
                pier(p,x,1,z,5,h,RED,RED_STONE,GOLD);
                p.box(x-6,h-1,z-6,x+6,h+1,z+6,DARK);
                p.frame(x-6,h,z-6,x+6,z+6,GOLD);
                p.frame(x-6,h+1,z-6,x+6,z+6,BLUE);
                gateMark(x,z-6,h-3,6+i*4);
            }
        }
        // A stepped pyramid, kept open over the shrine. Back and side
        // walls are hollow with projecting gold corners at each stage.
        for(int y=2;y<=67;y++){
            int r=1+(67-y)*3/5;
            int depth=1+r*2/3;
            Block tile=y>56?GOLD:y%9==0?DARK:y%4==0?RED_STONE:CUT;
            p.frame(-r,y,30-depth,r,30+depth,tile);
            if(y>19){
                p.frame(-r,y,29-depth,r,29+depth,tile);
                if(y%6==0)p.frame(-r-1,y,29-depth,r+1,31+depth,DARK);
            }else p.box(-13,y,0,13,y,13,AIR);
            for(int s:SIDES){
                p.along(s*r,y,30-depth,31-depth,GOLD);
                p.along(s*r,y,29+depth,30+depth,GOLD);
            }
        }
        for(int s:SIDES){
            int x=16*s;
            pier(p,x,0,6,6,47,RED_STONE,RED,GOLD);
            p.box(x-6,47,-1,x+6,49,13,BLUE);
            p.frame(x-6,48,-1,x+6,13,GOLD);
            gateMark(x,-1,44,13);
        }
        p.box(-12,28,-2,12,45,5,RED_STONE);
        p.box(-12,29,-3,12,44,-2,BLUE);
        p.box(-13,45,-4,13,47,7,BRASS);
        p.across(-13,46,-5,13,GOLD);
        arch(p,0,0,-18,8,12,19,5,RED_STONE,BLUE,LIGHT);
        p.box(-9,21,-16,9,28,-11,BLUE);
        p.box(-8,28,-17,8,30,2,DARK);
        p.across(-8,29,-18,8,GOLD);
        disc(p,0,37,-5,6);
        disc(p,0,25,-18,3);
    }

    private static void disc(Stonework p,int x,int y,int z,int r){
        bezel(p,x,y,z,r,0,2,GOLD,BRASS);
        bezel(p,x,y,z-2,r-1,0,1,GLOW,GOLD);
        for(int s:SIDES)for(int j=r;j<r*3;j++){
            int v=y+(j-r)/3;
            p.post(x+s*j,v-2,z,v,GOLD);
            p.put(x+s*j,v-1,z-1,AMBER);
            p.post(x+s*j,v-4+(j-r)/4,z,v-3,BRASS);
        }
    }

    private void gateMark(int x,int z,int y,int length){
        for(int j=0;j<5;j++){
            p.post(x+j-2,y-length,z,y,j==0 || j==4?GOLD:BLUE);
            if(j==2)p.post(x,y-length+3,z-1,y-2,BRASS);
        }
        p.across(x-2,y+1,z-1,x+2,GOLD);
        p.put(x,y-2,z-1,LIGHT);
    }

    private void pylon(int x,int y,int z,int r,int h){
        pier(p,x,y,z,r-1,h,CUT,SAND,DARK);
        for(int k:new int[]{y+1,y+3,h-3,h-1}){
            p.frame(x-r,k,z-r,x+r,z+r,k==y+3 || k==h-3?BLUE:GOLD);
        }
        p.along(x,h,z-r,z+r,GOLD);
        for(int d:SIDES)p.post(x+d,y+1,z-r+1,h,DARK);
    }

    private void obelisk(int x,int z,int y,int h,int r){
        p.box(x-r-1,y-1,z-r-1,x+r+1,y+4,z+r+1,CUT);
        p.frame(x-r-1,y+3,z-r-1,x+r+1,z+r+1,BLUE);
        pier(p,x,y+4,z,r,h,GOLD,AMBER,BRASS);
        p.post(x,y+6,z-r,h-3,DARK);
        for(int j=y+7;j<h-4;j+=4)p.put(x,j,z-r,GLOW);
        spike(p,x,h,z,0,8,0,r,GOLD,BRASS,LIGHT);
    }

    private void time(){
        for(int s:SIDES){
            crag(s*44,4,20,38,9,STONE_BRICKS);
            crag(33*s,-24,19,22,4,JET);
            for(int j=0;j<4;j++){
                int x=s*(16+12*j);
                int y=66+j*9;
                minaret(x,31,y,4);
                if(j>0)arch(p,x-s*6,0,26,6,y-31,y-20,6,JET,SLATE,BRASS);
            }
            minaret(s*51,0,74,5);
            minaret(s*41,-4,63,7);
            minaret(s*26,-4,70,4);
            minaret(s*29,-27,24,5);
            minaret(s*47,-27,19,5);
            minaret(s*15,-9,29,5);
            for(int i=0;i<3;i++){
                int x=s*(20+i*12);
                arch(p,x,0,-19,7,14,24,8,JET,SLATE,BRASS);
                p.box(x-8,23,-19,x+8,25,-11,STONE_BRICKS);
                p.frame(x-8,25,-19,x+8,-11,GOLD);
            }
            p.box(42*s-7,34,-14,42*s+7,51,4,SLATE);
            GlassOfAges.clock(p,42*s,49,-15,14,s==1?7:11);
            pennant(p,16*s,25,-20,16,TEAL,GOLD);
        }
        arch(p,0,0,-9,12,12,24,9,SLATE,JET,BRASS);
        arch(p,0,0,-12,10,10,20,4,JET,SLATE,LIGHT);
        p.box(-21,27,-18,21,30,17,JET);
        p.frame(-21,28,-18,21,17,GOLD);
        p.frame(-21,30,-18,21,17,BRASS);
        for(int x=-16;x<=16;x+=4)beacon(p,x,30,-18,BRASS,LIGHT);
        GlassOfAges.raise(p);
        GlassOfAges.clock(p,0,25,-14,5,7);
    }

    private void minaret(int x,int z,int h,int r){
        plinth(x,z,r+2,r+2,0,1,SLATE);
        pier(p,x,0,z,r,h,STONE_BRICKS,JET,BRASS);
        for(int k=h;k>8;k-=18){
            p.frame(x-r-1,k-1,z-r-1,x+r+1,z+r+1,BRASS);
            p.frame(x-r-1,k,z-r-1,x+r+1,z+r+1,SLATE);
            for(int d:SIDES){
                p.post(x+d*2,k-8,z-r,k-3,GLOW);
                p.post(x+d*2,k-8,z-r-1,k-3,GLASS);
                p.post(x+d*r,k-9,z-r-1,k-2,BRASS);
                p.post(x+d*r,k-8,z,k-3,SHROOMLIGHT);
            }
        }
        GlassOfAges.dome(p,x,h+1,z,r+1);
    }

    private void braziers(int s){
        for(int i=0;i<5;i++){
            int x=s*(13+i*2),z=-28-i*7;
            int y=i==0?-2:-6;
            plinth(x,z,3,4,y,1,stone.wall());
            pier(p,x,y,z,2,y+7,stone.wall(),hourglass?TEAL:BLUE,GOLD);
            for(int j=0;j<=3;j++){
                int r=1+j/2;
                course(p,x,y+6+j,z,r,0,BRASS,j==3?GOLD:DARK);
            }
            p.box(x-1,y+10,z-1,x+1,y+10,z+1,GLOW);
            p.post(x,y+11,z,y+13,SHROOMLIGHT);
            for(int a:SIDES)p.post(x+a,y+11,z,y+11+(a>0?1:0),AMBER);
        }
    }
}
