package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The same folded hands and point-down sword are readable in three scales.
 * Street monuments face the carriageway. The two great figures stand free
 * against the outer sky and can be walked right around. */
final class StoneVigil {
    private StoneVigil(){}

    static void colossus(Stonework a,int x,int z,Direction front){
        Stonework p=a.facade(x,0,z,front);
        for(int y=0;y<=6;y++){
            int radius=(y==0 || y==5)?9:y==1 || y==6?8:7;
            base(p,0,y,0,radius,radius,3,y==0?LOW:y==4?MID:y==5?BOND:PALE);
        }
        for(Direction d:FACES){
            var b=p.facade(0,1,0,d);
            b.across(-5,3,7,5,GOLD);
            for(int s:SIDES){
                b.post(s*4,0,7,3,QUARTZ_PILLAR);
                b.put(s*4,2,8,LIT);
            }
            b.across(-2,1,7,2,DARK);
            b.put(0,2,7,BRASS);
            b.put(0,3,7,LIT);
        }
        // Open-legged base under the pleats of a split surcoat.
        for(int s:SIDES){
            int k=3*s;
            p.box(k-2,7,-2,k+2,8,4,LOW);
            p.box(k-1,9,-1,k+1,15,2,PALE);
            p.box(k-2,9,2,k+2,10,4,PALE);
            for(int dx=-2;dx<=2;dx++){
                p.stair(k+dx,10,5,POLISHED_DIORITE_STAIRS,NORTH);
                p.stair(k+dx,11,3,QUARTZ_STAIRS,NORTH);
            }
            p.box(k-1,11,2,k+1,15,3,MID);
            p.post(k,11,4,15,CALCITE);
            p.box(k-2,15,-2,k+2,17,3,BOND);
            p.put(k,16,4,CHISELED_QUARTZ_BLOCK);
            p.box(k-1,18,-2,k+1,20,2,PALE);
            for(int j=0;j<3;j++){
                int w=6-j;
                p.box(-w,17+j*2,-3,w,18+j*2,3,j==0?MID:PALE);
                p.box(-w,17+j*2,-3,w,17+j*2,3,j==2?BOND:LOW);
                p.post(s*(w-1),17+j*2,4,18+j*2,BOND);
            }
            p.box(k-1,12,-4,k+1,26,-2,INDIGO);
            p.rib(k,12,-5,k,24,-5,BLUE);
            p.box(k-1,12,-4,k+1,12,-4,GOLD);
        }
        base(p,0,22,0,5,4,1,DARK);
        for(int j=0;j<9;j++){
            base(p,0,23+j,0,j<4?5:6,j<4?4:5,2,j==0?MID:PALE);
            p.put(0,23+j,j<4?4:5,BOND);
        }
        p.box(-2,22,4,2,23,4,GOLD);
        p.put(0,23,5,LIT);
        p.box(-4,31,-3,4,32,3,LOW);
        // Bell-shaped pauldrons, elbow plates and two overlapping fists.
        for(int s:SIDES){
            for(int j=0;j<5;j++){
                int u=s*7,r=j<3?3:2;
                base(p,u,28+j,0,r,r+2,2,j==0?MID:j==1?BOND:j==4?WHITE:PALE);
                p.put(u,29,r+2,GOLD);
            }
            for(int j=0;j<6;j++){
                int u=s*(8-j);
                int y=25+j/2;
                int w=4+j/2;
                p.box(u-1,y-1,w-2,u+1,y+1,w+1,j%2==0?MID:PALE);
                p.put(u,y+2,w,WHITE);
                p.put(u,y,w+2,j%2==0?BOND:PALE);
            }
            p.box(6*s-1,24,1,6*s+1,27,4,PALE);
            p.box(7*s-1,23,1,7*s+1,24,3,LOW);
            int y=s==1?28:26;
            p.box(-1,y,6,1,y+1,8,CALCITE);
            for(int j=-1;j<=1;j++)p.put(j,y,9,j==0?MID:BOND);
        }
        // Barbute with a narrow slit and articulated cheek plates.
        base(p,0,32,0,4,4,2,PALE);
        for(int y=33;y<=38;y++)base(p,0,y,0,4,4,2,y==35?DARK:BOND);
        base(p,0,39,0,3,3,2,PALE);
        base(p,0,40,0,2,2,1,WHITE);
        p.along(0,41,-4,3,GOLD);
        p.post(0,34,5,39,WHITE);
        for(int s:SIDES){
            p.box(3*s-1,32,3,3*s+1,35,4,MID);
            p.post(3*s,33,5,36,PALE);
            p.put(2*s,35,4,LIT);
            p.put(s,34,5,DARK);
            p.put(3*s,36,4,GOLD);
            p.put(s,32,4,MID);
        }
        p.across(-3,36,5,3,MID);
        p.put(0,36,6,CHISELED_QUARTZ_BLOCK);
        p.post(0,33,6,35,BOND);
        // Inlaid blade between the boots.
        p.post(0,7,7,24,WHITE);
        for(int s:SIDES){
            p.post(s,10,7,23,CALCITE);
            p.post(s,12,6,23,MID);
            for(int j=1;j<=5;j++){
                int y=24-j/4;
                p.put(s*j,y,7,GOLD);
                p.put(s*j,y-1,7,BRASS);
            }
            p.post(5*s,21,7,23,GOLD);
        }
        p.post(0,10,8,24,PALE);
        p.box(-1,23,7,1,25,8,GOLD);
        p.put(0,24,9,LIT);
        p.post(0,25,7,31,DARK_OAK_LOG);
        p.put(0,30,7,GOLD);
        p.put(0,31,7,LIT);
    }

    static void guardian(Stonework s,int x,int floor,int z,Direction front){
        Stonework p=s.facade(x,floor,z,front);
        base(p,0,0,0,4,3,2,LOW);
        base(p,0,1,0,3,2,1,PALE);
        base(p,0,2,0,3,3,1,BOND);
        for(int i:SIDES){
            p.post(i,3,0,8,PALE);
            p.post(i,3,1,4,MID);
            p.stair(i,3,2,POLISHED_DIORITE_STAIRS,NORTH);
        }
        p.box(-2,6,-1,2,8,1,MID);
        p.box(-2,9,-1,2,9,1,DARK);
        p.box(-2,10,-1,2,12,1,BOND);
        p.box(-1,13,-1,1,16,1,PALE);
        p.box(-1,15,1,1,15,1,NIGHT);
        p.post(0,14,2,16,WHITE);
        p.along(0,17,-1,1,GOLD);
        p.post(0,3,2,9,CALCITE);
        p.post(0,9,2,12,GOLD);
        for(int i:SIDES){
            p.put(i,9,2,GOLD);
            p.put(i*2,9,2,BRASS);
            p.post(i*3,10,0,12,MID);
            p.post(i*2,10,1,12,WHITE);
            p.post(i,10,2,11,PALE);
            p.put(i*2,13,0,PALE);
        }
        p.put(0,9,3,LIT);
    }

    static void statuette(Stonework a,int x,int floor,int z,Direction front){
        Stonework p=a.facade(x,floor,z,front);
        p.box(-1,0,-1,1,0,1,MID);
        p.box(-1,1,0,1,2,0,PALE);
        p.box(-1,3,0,1,4,0,BOND);
        p.post(0,5,0,6,PALE);
        p.put(0,5,1,NIGHT);
        p.put(0,6,1,CALCITE);
        p.put(0,7,0,GOLD);
        p.post(0,1,1,3,END_ROD);
        p.across(-1,3,1,1,GOLD);
        for(int s:SIDES)p.put(s,4,1,PALE);
    }
}
