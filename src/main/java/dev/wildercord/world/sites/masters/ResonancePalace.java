package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The long descent remains the heart of these schools. The tower sits
 * beneath an instrument at Echo, and under a collapsing nave at Hollow. */
final class ResonancePalace extends GreatCourt {
    private static final Block GOLD=GOLD_BLOCK;
    private static final Block ROCK=POLISHED_DEEPSLATE;
    private static final Block DARK=POLISHED_BLACKSTONE;
    private static final Block INK=CONCRETE.black();
    private static final Block LAMP=PEARLESCENT_FROGLIGHT;
    private static final Block PINK=STAINED_GLASS.magenta();
    private static final Block BLUE=STAINED_GLASS.purple();
    private final Block frame,trim,glass;
    private final boolean echo;

    private ResonancePalace(SchoolPlan.Drawing plan,boolean chime){
        super(plan,chime?
            new SchoolPlan.Stone(TUFF,CHISELED_TUFF_BRICKS,ROCK,POLISHED_TUFF,TUFF_BRICK_STAIRS,LAMP,GOLD):
            new SchoolPlan.Stone(DEEPSLATE,SLATE,DARK,POLISHED_BLACKSTONE,POLISHED_BLACKSTONE_STAIRS,LAMP,PINK));
        echo=chime;
        frame=echo?ROCK:NIGHT;
        trim=echo?GOLD:CONCRETE.magenta();
        glass=echo?BLUE:PINK;
    }

    static void raise(SchoolPlan.Drawing plan,boolean echo){
        var hall=new ResonancePalace(plan,echo);
        hall.court(40,48,10);
        for(int side:SIDES)hall.choir(side);
        hall.cloister();
        if(echo)hall.music();
        else hall.silence();
    }

    private void choir(int s){
        crag(44*s,4,20,48,11,frame);
        crag(33*s,-27,24,29,0,SLATE);
        // The outer buttresses descend in a wide fan, supporting
        // freestanding tracery at Echo and broken towers at Hollow.
        for(int i=0;i<4;i++){
            int x=(20+i*10)*s,z=-13+6*i;
            int top=(echo?65:48)-i*6;
            plinth(x,z,7,7,4,2,frame);
            pier(p,x,4,z,5,top,frame,ROCK,trim);
            if(i!=0){
                arch(p,x-5*s,2,z-6,6,15,24,4,frame,DARK,trim);
                p.rib(x-10*s,top,z-6,x,top-5,z,trim);
            }
            window(x,13,z-6,3,top-18);
            spire(x,top-2,z,4,echo?32-i*2:16+i%2*8);
            for(int k:SIDES)
                spire(x+4*k,top-5,z-5,1,14);
            if(i==1 || i==3)pennant(p,x,17,z-7,12,echo?WOOL.purple():WOOL.black(),trim);
        }
        for(int i=0;i<3;i++){
            int x=(14+9*i)*s,z=-25-i*8;
            int y=echo?20+i*5:17+i*6;
            plinth(x,z,4,4,1,1,frame);
            pier(p,x,1,z,2,y,frame,ROCK,trim);
            spire(x,y,z,3,13+i*3);
            if(i==0)continue;
            p.rib(x-9*s,y-3,z+8,x,y,z,ROCK);
            chain(p,x-9*s,y-4,z+8,x,y+2,z,7,IRON_CHAIN,trim);
        }
        for(int i=0;i<3;i++){
            int x=s*(20+i*15),z=22+i*8;
            plinth(x,z,9,9,6,3,frame);
            int top=echo?80-i*11:67-i*7;
            pier(p,x,6,z,7,top,SLATE,frame,trim);
            window(x,16,z-8,4,top-22);
            for(int side:SIDES){
                spire(x+6*side,top-5,z-5,2,23);
                spire(x+6*side,top-5,z+5,2,23);
            }
            spire(x,top,z,7,echo?36:25-i*4);
        }
        for(int j=0;j<4;j++){
            int x=s*(16+j*12);
            arch(p,x,1,30,6,20,28,6,frame,ROCK,trim);
            arch(p,x,1,44,6,25,34,4,ROCK,frame,trim);
            p.box(x-6,31,30,x+6,33,36,frame);
            p.across(x-6,32,29,x+6,trim);
        }
    }

    private void spire(int x,int y,int z,int r,int h){
        course(p,x,y,z,r+1,0,DARK,trim);
        course(p,x,y+1,z,r+1,0,frame,ROCK);
        spike(p,x,y+2,z,echo?0:-Integer.signum(x)*3,h-2,0,r,SLATE,frame,LAMP);
        p.post(x,y,z-r,y+Math.max(2,h/3),trim);
        p.put(x,y+Math.max(2,h/3)+1,z-r,LAMP);
    }

    private void window(int x,int y,int z,int r,int h){
        arch(p,x,y,z,r,Math.max(5,h-7),h,2,frame,ROCK,trim);
        for(int i=1-r;i<r;i++){
            int top=y+h-1-5*Math.abs(i)/r;
            p.post(x+i,y,z+2,top,LAMP);
            p.post(x+i,y,z+1,top,glass);
            if(i%3==0)p.post(x+i,y,z,top-2,frame);
            for(int j=y+4;j<=top;j+=8)p.put(x+i,j-Math.abs(i),z,trim);
        }
    }

    private void cloister(){
        // A nested pair of arches frames the descent, with light through
        // tall windows behind the small working bell and the ladder.
        for(int s:SIDES){
            pier(p,14*s,0,0,4,54,SLATE,ROCK,trim);
            window(14*s,6,-5,3,35);
            for(int i=0;i<2;i++){
                int z=18+i*20;
                pier(p,13*s,0,z,4,53,ROCK,frame,trim);
                arch(p.at(10*s,0,z-10,s>0?EAST:WEST),0,0,0,9,19,31,6,frame,DARK,trim);
                p.lamp(12*s,29,z-10,6,true);
            }
            for(int i=0;i<3;i++){
                int x=s*(5+i*9);
                window(x,1,23,4,38);
                pier(p,x,0,29,4,47,frame,ROCK,trim);
            }
        }
        arch(p,0,0,4,13,39,51,11,frame,DARK,trim);
        arch(p,0,0,19,12,36,47,8,frame,ROCK,trim);
        for(int j=0;j<3;j++){
            int x=j*3+8;
            p.post(x,0,11,21,ROCK);
            p.post(-x,0,11,21,ROCK);
        }
        for(int k=0;k<3;k++){
            int r=5+2*k;
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                if(Math.abs(Math.hypot(x,z)-r)<.5)land.floor(x,0,z,k==1?trim:ROCK);
            }
        }
    }

    private void music(){
        for(int s:SIDES){
            pier(p,s*13,0,-13,3,64,ROCK,CHISELED_TUFF_BRICKS,GOLD);
            spire(s*13,63,-13,4,24);
            pennant(p,s*13,30,-18,23,WOOL.purple(),GOLD);
            ChimeOrgan.rose(p,s*13,22,-19,3);
        }
        arch(p,0,0,-16,12,14,24,6,DARK,ROCK,GOLD);
        arch(p,0,0,-14,15,54,66,9,ROCK,frame,GOLD);
        ChimeOrgan.rose(p,0,29,-17,9);
        ChimeOrgan.organ(p);
        // The open barrel behind the pipes is crossed by golden straps.
        for(int i=0;i<5;i++){
            int z=i*6;
            arch(p,0,40,z,17,23,36,3,ROCK,SLATE,GOLD);
        }
        for(int s:SIDES){
            for(int j=0;j<3;j++){
                int x=s*(9+j*9);
                spire(x,71+j*4,18,4,39-j*3);
            }
        }
    }

    private void silence(){
        for(int s:SIDES){
            for(int i=0;i<4;i++){
                int x=(14+i*10)*s;
                int z=4+i*2,h=63-3*i;
                pier(p,x,2,z,4,h,INK,frame,trim);
                spire(x,h,z,4,10+i%2*9);
                window(x,31,z-5,3,h-36);
            }
        }
        for(int j=0;j<4;j++){
            int y=8+j*7;
            arch(p,0,0,-15+j*4,16+j,12+y/2,26+y,5,INK,frame,j==0?PINK:SLATE);
            for(int s:SIDES)spire(s*(19+j),26+y,-15+j*4,2,21);
        }
        BlackTide.thorns(p);
        BlackTide.eye(p);
    }
}
