package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Carvings over the four great roads. The stone beasts crouch on
 * the outer watch. Inside, the gilded wardens flank the bridges. */
final class GateGuardians {
    private GateGuardians(){}

    static void crest(Stonework p,GateRoad side,int x,int y,int z){
        var a=p.facade(x,y,z,SOUTH);
        for(int i=-10;i<=10;i++)for(int j=-10;j<=10;j++){
            double d=Math.hypot(i,j);
            if(d>10)continue;
            a.along(i,j,-2,0,d>8.8?WHITE:d>8?DARK:BLUE);
        }
        ring(a,0,0,1,9,BRASS);
        for(int i=0;i<8;i++){
            double angle=i*Math.PI/4;
            a.along((int)Math.round(9*Math.cos(angle)),(int)Math.round(9*Math.sin(angle)),1,2,LIT);
        }
        var colors=new Block[]{GOLD,BRASS,LIT,WHITE,INDIGO,SEA_LANTERN};
        switch(side){
            case SOUTH -> {
                for(int i=0;i<16;i++){
                    double t=i*Math.PI/8;
                    ray(a,0,0,1,t,3.4,i%2==0?7.68:5.76,i%2==0?GOLD:BRASS);
                    if(i%4==0)ray(a,0,0,2,t,3.4,7,GOLD);
                }
                ring(a,0,0,2,3,GOLD);
                ring(a,0,0,3,2,BRASS);
                a.box(-1,-1,1,1,1,3,LIT);
                a.put(0,0,4,GOLD);
            }
            case NORTH -> {
                a.panel(-6,7,1,colors,"      0      ","     020     ","      1      ","    00000    ",
                    "   0020000   ","   0232100   ","   0232100   ","   0200100   ",
                    "  002000100  ","  000000000  "," 01111111110 "," 00000000000 ",
                    "     020     ","      0      ");
                a.across(-4,-3,2,4,GOLD);
                a.put(0,-5,2,LIT);
                for(int i:SIDES){
                    a.rib(i*5,3,1,i*6,2,1,WHITE);
                    a.post(i*7,-1,1,1,WHITE);
                }
            }
            case WEST -> {
                a.panel(-7,6,1,colors,"  0   000   0  ","  01000000010  ","  10010001001  ",
                    " 0000000000000 ","  01222022210  "," 0100440440010 ","  00050005000  ",
                    "  10001110001  ","  01010401010  ","   100222001   ","    0100010    ",
                    "     00100     ","      101      ","       0       ");
                for(int s:SIDES){
                    a.rib(s*4,2,2,s*2,1,2,BRASS);
                    a.put(2*s,0,2,LIT);
                }
                a.box(-1,-2,2,1,-1,2,GOLD);
                a.put(0,-2,3,DARK);
            }
            case EAST -> {
                a.panel(-7,6,1,colors,"      2        ","     02        ","    000        ",
                    "   1000     00 ","    002200  00 ","    200020011  ","  0000000000   ",
                    " 005000010011  ","000000011   00 "," 111111    00  ","    00         ",
                    "   00          ");
                a.put(-4,-1,2,SEA_LANTERN);
                for(int j=-4;j<=4;j++){
                    int h=j%3==0?-6:-5;
                    a.post(j,h,1,-5,WATERGLASS);
                }
            }
        }
    }

    static void beast(Stonework p,int side,GateRoad road){
        // Tail winds around the plinth, haunches sit behind the front
        // claws and one great wing rises along the outside of each tower.
        Block stone=road==GateRoad.NORTH?TUFF_BRICKS:DEEPSLATE_BRICKS;
        Block edge=POLISHED_ANDESITE;
        base(p,0,0,0,7,7,3,LOW);
        base(p,0,1,0,6,6,2,MID);
        base(p,0,2,-2,5,4,2,stone);
        base(p,0,3,-1,5,5,2,stone);
        p.box(-3,4,-4,3,7,3,stone);
        p.box(-2,8,0,2,11,4,stone);
        for(int s:SIDES){
            var a=p.facade(0,0,0,SOUTH);
            int u=3*s;
            a.box(u-1,4,-4,u+1,6,-1,LOW);
            a.post(4*s,4,-2,6,edge);
            a.box(u-1,2,3,u+1,3,6,stone);
            a.box(u-1,4,2,u+1,8,4,stone);
            a.post(u,4,4,9,LOW);
            a.put(u,8,5,edge);
            for(int i=-1;i<=1;i++){
                int v=i==0?7:6;
                a.stair(u+i,2,v,TUFF_BRICK_STAIRS,NORTH);
                a.put(u+i,1,v,LOW);
            }
            a.rib(s,8,5,2*s,11,4,edge);
        }
        p.rib(0,4,-4,-5*side,2,-6,stone);
        p.rib(-5*side,2,-6,-7*side,3,-1,stone);
        p.rib(-7*side,3,-1,-5*side,6,1,LOW);
        // Snout, jaw and eyes in the shadow of the raised brows.
        p.box(-3,11,2,3,15,6,stone);
        p.box(-2,14,2,2,16,6,LOW);
        p.box(-2,12,6,2,13,9,edge);
        p.box(-2,10,5,2,10,8,LOW);
        p.box(-1,11,6,1,11,7,POLISHED_BLACKSTONE);
        p.across(-1,13,9,1,stone);
        for(int s:SIDES){
            p.put(2*s,14,7,LIT);
            p.rib(s,15,7,3*s,16,6,edge);
            p.put(2*s,11,8,QUARTZ_BLOCK);
            p.rib(2*s,15,3,4*s,18,1,stone);
            p.put(4*s,19,1,edge);
            p.put(3*s,13,6,LOW);
            p.put(3*s,12,7,stone);
            p.put(s,13,10,DARK);
        }
        for(int i=0;i<4;i++)p.post(0,5+i*2,-5+i*2,8+i*2,edge);
        for(int wing:SIDES){
            var a=p.facade(0,0,0,SOUTH);
            int h=wing==side?20:16;
            for(int v=-9;v<=2;v++){
                int span=2-v;
                int u=wing*(3+Math.min(4,(span+1)/2));
                int upper=h-Math.abs(v+4)-(v< -4?(-4-v):0);
                int bottom=8+span%3-(v< -4?2:0);
                a.post(u,bottom,v,upper,stone);
                if(span>0 && span<9 && span%2==1)
                    a.post(u-wing,bottom,v,upper-1,stone);
                a.put(u,upper,v,edge);
                if(v%3==1 || v%3==-2)a.post(u+wing,bottom-1,v,upper,LOW);
            }
            a.rib(wing*3,8,2,wing*6,h,-4,edge);
            a.rib(wing*6,h,-4,wing*7,h-10,-9,edge);
            a.rib(wing*3,8,2,wing*7,10,-8,LOW);
        }
    }

    static void warden(Stonework p,int side){
        // A hand lifts the beacon clear of the figure's face. The outside
        // arm steadies the long hilt of the point-down sword.
        base(p,0,0,0,4,4,2,LOW);
        base(p,0,1,0,4,4,2,PALE);
        for(int y=2;y<=5;y++)base(p,0,y,0,3,3,1,BOND);
        base(p,0,6,0,4,4,2,WHITE);
        base(p,0,7,0,3,3,1,GOLD);
        for(int y=8;y<=13;y++){
            int r=y<10?3:2;
            base(p,0,y,0,r,r,1,TEAL);
            p.put(0,y,r,GOLD);
            for(int s:SIDES)p.put(s,y,r,MINT);
        }
        p.box(-2,14,-1,2,17,1,MINT);
        p.across(-2,14,2,2,GOLD);
        p.box(-1,18,0,1,21,2,BRASS);
        p.box(-1,21,0,1,22,2,TEAL);
        p.put(0,20,3,GOLD);
        p.across(-2,21,3,2,GOLD);
        p.put(0,22,3,LIT);
        p.post(0,23,1,24,GOLD);
        for(int s:SIDES){
            p.put(s,20,2,DARK);
            p.post(2*s,18,1,21,TEAL);
            p.put(s,22,2,GOLD);
            p.rib(2*s,16,-1,5*s,22,-3,MINT);
            for(int k=0;k<4;k++){
                int x=(k+2)*s;
                p.post(x,14+k,-2,19+k,TEAL);
                p.put(x,20+k,-2,GOLD);
                p.put(x,14+k,-2,BRASS);
            }
        }
        p.rib(-2*side,16,1,-4*side,15,2,TEAL);
        p.rib(-4*side,15,2,-4*side,18,4,MINT);
        p.put(-4*side,19,4,GOLD);
        p.put(-4*side,20,4,LIT);
        p.put(-4*side,21,4,END_ROD);
        p.rib(2*side,16,1,3*side,14,3,TEAL);
        p.rib(3*side,14,3,2*side,14,5,MINT);
        p.post(2*side,8,5,12,PALE);
        p.post(2*side,13,5,15,GOLD);
        p.across(2*side-2,13,5,2*side+2,GOLD);
    }
}
