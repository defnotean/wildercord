package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The oath ring is real pierced masonry, visible against the sky from
 * either end of the central avenue. No billboards or forced camera. */
final class RoyalFront {
    private RoyalFront(){}

    static void raise(Stonework p){
        for(int s:SIDES){
            turret(p,s*27,0,-96,7,48,28,false);
            turret(p,s*27,0,-200,6,53,31,true);
            turret(p,s*33,0,-132,6,61,35,true);
            turret(p,s*33,0,-168,5,47,22,false);
            turret(p,s*15,0,-91,4,42,24,true);
            for(int j=0;j<3;j++)
                needle(p,s*(17+4*j),41-j*3,-94,2,9,BLUE,BOND);
            StoneVigil.colossus(p,s*21,-70,SOUTH);
            var gate=p.facade(s*27,0,-96,SOUTH);
            banner(gate,0,41,9,3,22,BLUE);
            gate.across(-4,17,9,4,PALE);
            gate.box(-3,16,7,3,16,9,MID);
            gate.across(-3,17,10,3,GOLD);
            gate.lamp(0,16,9,3,false);
            for(int i:SIDES){
                gate.post(i*5,0,6,42,BOND);
                gate.post(i*5,6,7,39,QUARTZ_PILLAR);
                gate.post(i*5,1,7,4,LOW);
                needle(gate,i*5,42,7,2,11,TEAL,PALE);
            }
            arch(gate,0,1,7,2,8,4,3,LOW,PALE);
        }
        // The lower porch has a straight centre route and cross passages.
        p.box(-12,20,-91,12,22,-86,PALE);
        p.box(-12,1,-87,12,20,-86,PALE);
        for(int s:SIDES){
            int x=11*s;
            shaft(p,x,1,-85,23,true);
            shaft(p,x,1,-90,23,true);
            p.box(x-2,23,-92,x+2,24,-83,LOW);
            needle(p,x,25,-86,3,19,SKY,WHITE);
            banner(p,7*s,20,-82,2,13,BLUE);
            p.post(s*8,1,-84,20,BOND);
            p.post(s*9,1,-85,20,QUARTZ_PILLAR);
        }
        for(int z=-92;z<=-86;z++){
            for(int x=-12;x<=12;x++){
                int h=22+(12-Math.abs(x))*13/12;
                p.post(x,22,z,h,z==-86?BLUE:PALE);
                p.put(x,h+1,z,BOND);
                if(Math.abs(x)%3==0)p.put(x,h+2,z,GOLD);
            }
        }
        arch(p,0,1,-86,6,10,8,8,MID,BOND);
        // Repeat the inner reveal only at the rear of the entrance.
        mould(p,0,1,-94,7,10,8,WHITE);
        for(int s:SIDES){
            p.rib(s*13,22,-85,0,36,-85,WHITE);
            p.rib(s*12,22,-84,0,35,-84,MID);
        }
        for(int j=0;j<12;j++)
            ray(p,0,24,-85,j*Math.PI/6,1,j%3==0?5:3,GOLD);
        p.put(0,24,-86,LIT);
        p.put(0,24,-85,LIT);
        p.post(0,24,-85,32,GOLD);
        p.put(0,24,-85,LIT);
        for(int s:SIDES){
            p.post(s*10,33,-91,49,PALE);
            p.post(s*9,34,-91,50,WHITE);
            p.post(s*10,40,-90,46,GOLD);
            for(int x=0;x<=14;x++){
                int top=61-x;
                p.post(s*x,37,-92,top,BLUE);
                p.put(s*x,top+1,-91,PALE);
            }
            p.rib(s*14,48,-90,0,62,-90,QUARTZ_BRICKS);
            p.rib(s*14,46,-91,0,60,-91,GOLD);
        }
        for(int x=-6;x<=6;x++)for(int y=35;y<=47;y++){
            if(Math.hypot(x,y-41)<6.36)p.post(x,y,-93,y,AIR);
        }
        wheel(p,0,41,-92,6,8,false);
        mast(p,0,62,-90,6,false);
        aureole(p);
    }

    private static void aureole(Stonework p){
        int y=68,z=-132;
        for(int i=32;i<=36;i++){
            ring(p,0,y,z,i,i==32 || i==36?BRASS:GOLD);
            if(i==33 || i==35){
                ring(p,0,y,z+1,i,i==33?LIT:GOLD);
                ring(p,0,y,z-1,i,GOLD);
            }
        }
        for(int k=0;k<48;k++){
            double a=Math.PI*k/24;
            if(Math.sin(a)<-.32)continue;
            int r=k%4==0?43:k%2==0?40:38;
            ray(p,0,y,z,a,36,r,GOLD);
            ray(p,0,y,z+1,a,33,36,WHITE);
            if(k%4==0){
                ray(p,0,y,z-1,a,35,r-1,BRASS);
                ray(p,0,y,z+1,a,36,r-2,BRASS);
                ray(p,0,y,z,a,r,r,LIT);
            }
        }
        // Raised sword, the fuller catches the light through the open ring.
        p.box(-1,60,z-1,1,77,z+1,DARK);
        for(int i=63;i<=77;i+=3)
            p.box(-1,i,z-1,1,i,z+1,GOLD);
        p.box(-2,77,z-1,2,80,z+1,GOLD);
        for(int s:SIDES){
            for(int u=1;u<=13;u++){
                int v=79-(int)Math.round(4*Math.pow(u/13.0,2));
                p.box(s*u,v-1,z-1,s*u,v,z+1,GOLD);
                p.put(s*u,v,z+2,LIT);
            }
            p.post(13*s,73,z,75,GOLD);
        }
        for(int i=81;i<=114;i++){
            int w=i>112?0:i>108?1:i>103?2:3;
            for(int a=-w;a<=w;a++){
                int k=Math.abs(a);
                p.box(a,i,z-1,a,i,z+1,k==w?GOLD:k==0?LIT:WHITE);
                if(k==w)p.put(a,i,z+2,BRASS);
            }
        }
        ring(p,0,79,z+2,4,GOLD);
        base(p,0,79,z+2,2,2,1,SKY);
        p.put(0,79,z+3,SEA_LANTERN);
    }
}
