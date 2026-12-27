package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;


/** Open-sided winter sunroom below a public observing floor.
 * Two flights rise directly out of the paving, keeping the main east
 * and west ground aisles open even when the telescope is in use. */
final class NoonHouse {
    private NoonHouse(){}
    static void build(Stonework p){
        plaza(p);
        for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
            int r=(int)round(hypot(x,z));
            if(r>15)continue;
            int a=abs(x),b=abs(z);
            double theta=atan2(z,x);
            boolean star=r<6 || r<11 && r*(abs(sin(theta*4))+.11)<2;
            p.put(x,8,z,r>13?BLUE:r%3==0?BOND:PALE);
            p.put(x,9,z,r==15?BRASS:r==14?BOND:r==12?GOLD:r==6?WHITE:r==5?BRASS:
                r<11 && (a==0 || b==0)?LIT:star?GOLD:BLUE);
            if(r==15 && a>3 && b>3)p.put(x,10,z,QUARTZ_PILLAR);
            if(r==15 && a>3 && b>3 && ((a+b)&1)==0)p.put(x,11,z,DIORITE_WALL);
            if(r==14 && min(a,b)<=3 && a>6)p.put(x,10,z,DIORITE_WALL);
            p.put(x,23,z,r==15?BLUE:r==14?GOLD:r==10?LIT:r<6?WATERGLASS:INDIGO);
            int h=24+(int)round(2.8*pow(sin((1-r/15.)*PI*.5),.76));
            if(r<=5)h=25;
            p.post(x,24,z,h,r==14?WHITE:r==13?INDIGO:BLUE);
            if(r==6 || r==15 || (x==0 || z==0) && r>5)p.put(x,h,z,BRASS);
            if(r==15 && (a+b)%3==1)p.put(x,h+1,z,BOND);
        }
        for(var dir:FACES)suns(p.facade(0,0,0,dir));
        for(int s:SIDES){
            stairs(p.facade(0,0,0,s>0?SOUTH:NORTH));
            for(int t:SIDES)turret(p,11*s,11*t);
        }
        for(int s:SIDES)for(int t:SIDES){
            p.post(4*s,17,4*t,22,IRON_CHAIN);
            p.put(4*s,17,4*t,GOLD);
            p.put(4*s,16,4*t,LIT);
            p.put(4*s,15,4*t,BRASS);
        }
        // The rotating instrument sits on a three-foot mounting.
        for(int j=-2;j<=2;j++)p.put(j,9,0,GOLD);
        p.put(0,10,0,CHISELED_QUARTZ_BLOCK);
        p.put(0,11,0,LODESTONE);
        p.put(0,12,0,COPPER);
        p.put(0,24,0,SEA_LANTERN);
        for(int y=26;y<=28;y++)base(p,0,y,0,29-y,29-y,1,y==27?BRASS:SKY);
        p.put(0,29,0,GOLD);
    }

    private static void stairs(Stonework a){
        for(int j=0;j<9;j++){
            int z=20-j;
            a.box(-3,1,z,3,j,z,BOND);
            a.box(-3,j+1,z,3,j+5,z,AIR);
            for(int x=-3;x<=3;x++)a.stair(x,j+1,z,QUARTZ_STAIRS,NORTH);
            for(int s:SIDES){
                a.post(4*s,1,z,j+1,PALE);
                a.put(4*s,j+2,z,j%2==0?BOND:DIORITE_WALL);
                if(j==0 || j==8){
                    a.put(4*s,j+2,z,GOLD);
                    a.put(4*s,j+3,z,LIT);
                }
            }
        }
        a.box(-3,10,10,3,13,11,AIR);
    }

    private static void turret(Stonework p,int x,int z){
        base(p,x,1,z,3,3,2,BOND);
        octagon(p,x,2,z,2,25,WHITE);
        for(int y:new int[]{1,5,9,11,21,23,27}){
            base(p,x,y,z,2,2,1,y==5?BLUE:y==23?PALE:BRASS);
            if(y==11 || y==23)base(p,x,y-1,z,3,3,2,BOND);
        }
        for(var face:FACES){
            var a=p.facade(x,0,z,face);
            a.post(0,13,2,20,SKY);
            a.put(0,17,3,GOLD);
            a.post(0,24,2,26,HONEY);
            a.post(0,2,2,4,WATERGLASS);
        }
        needle(p,x,28,z,3,(x*z>0?16:11),BLUE,INDIGO);
    }

    private static void suns(Stonework p){
        mould(p,0,1,12,6,3,4,PALE);
        mould(p,0,10,13,6,6,6,BOND);
        mould(p,0,10,14,6,6,6,BRASS);
        for(int x=-6;x<=6;x++){
            int y=16+profile(x,6,6);
            p.post(x,y+1,13,23,BLUE);
            if(x%2==0)p.put(x,y+1,14,WHITE);
            p.put(x,9,14,GOLD);
            if(abs(x)>4)p.put(x,8,14,BOND);
        }
        for(int s:SIDES){
            int x=s*6;
            shaft(p,x,1,13,8,false);
            shaft(p,x,10,13,13,true);
            p.post(x,9,15,23,INDIGO);
            p.post(x,13,16,20,BLUE);
            p.post(x,16,16,18,GOLD);
            p.across(x-1,17,16,x+1,BRASS);
            p.put(x,17,16,LIT);
            p.put(x,12,16,GOLD);
            p.put(x,23,15,WHITE);
            needle(p,x,24,13,2,7,SKY,BLUE);
            p.rib(s*8,21,12,s*10,21,11,BOND);
            p.rib(s*8,22,12,s*10,22,11,GOLD);
        }
        p.put(0,22,14,GOLD);
        p.put(0,23,15,LIT);
        p.put(0,24,15,BRASS);
    }

    private static void plaza(Stonework p){
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            for(int s:SIDES){
                for(int i=11;i<=16;i++){
                    int x=s*i,z=17-(i-11)/2;
                    a.put(x,1,z,WHITE);
                    a.put(x,2,z,MOSS_BLOCK);
                    if(i%2==0)a.leaf(x,3,z,AZALEA_LEAVES);
                    else a.put(x,3,z,i%3==0?PINK_TULIP:CORNFLOWER);
                }
                int x=s*13;
                a.post(x,1,19,6,QUARTZ_PILLAR);
                a.put(x,6,19,GOLD);
                a.put(x,7,19,LIT);
                a.put(x,8,19,BLUE);
                a.post(x,9,19,11,IRON_BARS);
                a.put(x,12,19,GOLD);
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            int u=6*s,v=7*t;
            p.box(u-1,1,v-1,u+1,2,v+1,STRIPPED_OAK_LOG);
            p.put(u,3,v,CARTOGRAPHY_TABLE);
            p.put(u+1,3,v,LANTERN);
            p.put(u-1,3,v,BOOKSHELF);
            p.box(6*s-1,10,7*t,6*s+1,10,7*t,OAK);
            p.put(6*s,11,7*t,BOOKSHELF);
            p.put(6*s-1,11,7*t,LANTERN);
        }
    }
}
