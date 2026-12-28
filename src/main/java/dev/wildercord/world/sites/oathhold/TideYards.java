package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.CraftMarket.Dye;
import static dev.wildercord.world.sites.oathhold.GuildForms.*;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The seven quayside trades inland from the wharves. */
final class TideYards {
    private TideYards(){}
    static void build(Stonework p,GuildSquare square,Dye d){
        int n=square.trim();
        switch(square.trade()){
            case MILL -> mill(p,n,d);
            case WAVE -> wave(p,n,d);
            case WHALE -> whale(p,n,d);
            case LOBSTER -> lobster(p,n,d);
            case HELM_WHEEL -> helmWheel(p,n,d);
            case LIGHT -> light(p,n,d);
            case NET -> net(p,n,d);
            default -> throw new IllegalArgumentException(square.name());
        }
    }

    private static void mill(Stonework p,int n,Dye d){
        for(int h=1;h<=22;h++){
            int w=6-h/7;
            base(p,0,h,0,w,min(4,w),2,h<4?LOW:h%5==0?BEAM:WHITE);
        }
        for(int s:SIDES){
            p.box(-1,1,s*3,1,4,s*3,NIGHT);
            p.box(-1,1,s*4,1,4,s*4,SPRUCE_PLANKS);
            for(int i:new int[]{-3,3}){
                p.post(i,7,s*3,9,TEAL);
                p.put(i,8,s*3,LIT);
            }
            p.across(-6,11,s*4,6,BEAM);
            p.across(-6,12,s*4,6,SPRUCE_FENCE);
            p.box(8*s-1,1,-2,8*s+1,2,2,HAY_BLOCK);
            p.put(8*s,3,0,GRINDSTONE);
            p.put(8*s,1,3,BARREL);
        }
        needle(p,0,22,0,5,7,d.roof(),BRASS);
        for(int t:SIDES){
            var a=p.facade(0,17,5*t,t>0?SOUTH:NORTH);
            for(int j=0;j<4;j++){
                double theta=PI*(j*.5+.11+n*.084);
                for(int k=0;k<5;k++){
                    int x=(int)round(k*cos(theta+PI*.5)),y=(int)round(k*sin(theta+PI*.5));
                    ray(a,x,y,0,theta,k==0?0:4,13,k==0?BEAM:k==4?d.deep():k==3?d.light():IVORY);
                }
            }
            ring(a,0,0,1,2,BRASS);
            a.put(0,0,1,LIT);
            a.put(0,0,-1,BEAM);
        }
    }

    private static void wave(Stonework p,int n,Dye d){
        // Surf folds over a pearl without sealing the room below.
        for(int s:SIDES){
            p.across(-9,1,s*4,9,PRISMARINE_BRICKS);
            p.across(-6,2,s*4,6,TEAL);
            for(int x=-9;x<=9;x+=3)p.put(x,2,s*4,x%2==1?LANTERN:SEA_LANTERN);
        }
        for(int z=-4;z<=4;z++){
            int phase=abs(z)/2;
            for(int i=0;i<=64;i++){
                double a=PI*(1.44-i*.021);
                int x=(int)round(cos(a)*(10-i*.07))+phase;
                int y=(int)round(sin(a)*(11-i*.045))+12-phase;
                int h=max(1,y);
                p.post(x,h,z,h+2,z%2==0?PRISMARINE_BRICKS:TEAL);
                if(i<18)p.post(x,1,z,h,DARK_PRISMARINE);
                if(i>20)p.put(x,h+3,z,i%4==0?PEARL:WHITE);
                if(abs(z)==4 && i%3!=0)p.put(x,h-1,z*5/4,i%5==0?SEA_LANTERN:WATERGLASS);
            }
        }
        base(p,0,1,0,5,3,2,TEAL);
        for(int i=0;i<5;i++){
            int h=1+i;
            base(p,0,h,0,5-i/2,3,1,i%2==0?PRISMARINE:WATERGLASS);
            for(int t:SIDES)p.put(i-2,h,t*4,SEA_LANTERN);
        }
        oval(p,0,10,0,4,5,4,WHITE);
        for(int t:SIDES){
            p.put(1,12,t*4,LIT);
            p.put(2,11,t*4,PEARL);
            p.rib(1,6,t*2,6,3,t*4,BOND);
            p.rib(-1,6,t*2,-6,3,t*4,BOND);
        }
        for(int k=0;k<4;k++)oval(p,4+k,22-k*2,k%2==0?2:-2,1,1,1,k%2==0?PEARL:WHITE);
    }

    private static void whale(Stonework p,int n,Dye d){
        for(int t:SIDES){
            p.post(6*t,1,0,13,TEAL);
            p.rib(6*t,5,0,9*t,12,0,PRISMARINE);
            p.rib(6*t,6,0,t,10,0,PRISMARINE_BRICKS);
            p.box(6*t-2,1,-3,6*t+2,2,3,PRISMARINE_BRICKS);
            p.across(6*t-1,3,3*t,6*t+1,d.light());
            p.put(6*t,2,3*t,SEA_LANTERN);
            p.put(t*4,1,-4,BARREL);
            p.put(t*4,1,4,BARREL);
        }
        // Belly ribs, downturned pectoral fins, flukes and breathing hole.
        oval(p,2,16,0,11,6,6,INDIGO);
        oval(p,3,13,0,10,4,6,SMOOTH_SANDSTONE);
        for(int i=0;i<7;i++){
            int h=16+(int)round(pow(i*.423,2));
            int r=i<2?4:i<4?3:2;
            oval(p,-7-i,h,0,r,r,r,INDIGO);
        }
        for(int t:SIDES){
            oval(p,-13,24,t*4,3,1,5,INDIGO);
            p.rib(-13,23,0,-16,26,t*8,BLUE);
            p.rib(3,14,t*6,-4,10,t*10,BLUE);
            p.rib(4,15,t*5,-3,10,t*10,INDIGO);
            p.rib(5,15,t*5,-2,10,t*10,INDIGO);
            p.rib(6,13,t*6,12,13,t*2,NIGHT);
            p.rib(5,14,t*6,12,14,t*2,BLUE);
            for(int j=0;j<3;j++)p.rib(3+j*2,11,t*5,5+j*2,12,t*5,BOND);
            p.box(5,16,t*6,6,17,t*6,COAL);
            p.put(6,17,t*6,LIT);
            p.rib(2,26,0,2,30,t*4,WATERGLASS);
            p.rib(2,30,t*4,2,28,t*7,WHITE);
            p.put(2,26,t*8,PEARL);
            p.rib(2,26,0,2+t*5,31,-t*2,SEA_LANTERN);
            p.put(2+t*5,29,-t*2,PEARL);
        }
        p.post(2,22,0,27,WATERGLASS);
        p.post(1,22,0,27,SEA_LANTERN);
    }

    private static void lobster(Stonework p,int n,Dye d){
        for(int s:SIDES){
            p.box(s*6-2,1,-3,s*6+2,7,3,PINE);
            p.box(s*6-2,2,-2,s*6+2,4,2,BARREL);
            p.post(s*10,1,0,11,BEAM);
            p.rib(s*10,6,0,s*5,10,0,BRASS);
            p.post(s*6,1,s*4,2,SMOKER);
            p.put(s*6,3,s*4,LANTERN);
        }
        p.box(-10,7,-3,10,8,3,BEAM);
        for(int t:SIDES){
            for(int k=-10;k<=10;k++){
                p.put(k,8,t*4,k%3==0?d.deep():d.light());
                if(k%2==0)p.put(k,7,t*4,BRASS);
            }
        }
        for(int j=-4;j<=4;j++){
            int r=5-abs(j)/2;
            base(p,0,14+j,0,r,r,2,j%2==0?RED:DYED_TERRACOTTA.red());
        }
        for(int s:SIDES){
            oval(p,3*s,18,3,2,2,2,WHITE);
            p.post(3*s,18,5,19,NIGHT);
            p.put(3*s,19,6,PEARL);
            p.rib(2*s,18,0,5*s,25,-1,RED);
            p.rib(5*s,25,-1,9*s,27,-2,COPPER);
            for(int i=0;i<3;i++){
                p.rib(3*s,12+i,3-i,8*s,9+2*i,4-i,RED);
                p.rib(3*s,12+i,-3+i,8*s,9+2*i,-4+i,RED);
            }
            p.rib(4*s,14,0,10*s,16,0,RED);
            p.rib(4*s,13,0,10*s,15,0,DYED_TERRACOTTA.red());
            oval(p,10*s,18,0,4,4,3,RED);
            for(int i=0;i<5;i++){
                p.post((13-i/2)*s,19+i,0,22+i,RED);
                p.post((7-i/2)*s,19+i,0,21+i,DYED_TERRACOTTA.red());
                if(i>1)p.along(10*s,19+i,-2,2,AIR);
            }
            p.put(s*10,16,3,LIT);
        }
    }

    private static void helmWheel(Stonework p,int n,Dye d){
        p.box(-10,1,-4,10,1,4,SPRUCE_PLANKS);
        for(int s:SIDES){
            p.box(6*s-1,1,-3,6*s+1,10,3,BEAM);
            for(int z:new int[]{-3,3}){
                p.rib(s*6,10,z,0,15,z,PINE);
                p.rib(s*6,9,z,0,14,z,BRASS);
                p.put(s*6,8,z,LIT);
                p.put(s*6,2,z,BARREL);
            }
            p.along(s*9,2,-3,3,DARK_OAK_FENCE);
            p.post(s*9,2,0,4,BEAM);
            p.put(s*9,5,0,LANTERN);
        }
        for(int z=-1;z<=1;z++){
            ring(p,0,16,z,10,BEAM);
            ring(p,0,16,z,9,z==0?PINE:BRASS);
            for(int j=0;j<12;j++){
                double t=j*PI/6;
                ray(p,0,16,z,t,0,13,z==0?BEAM:PINE);
                ray(p,0,16,z,t,10,10.6,GOLD);
                ray(p,0,16,z,t,13,13,LIT);
            }
        }
        for(int s:SIDES){
            oval(p,0,16,3*s,3,3,1,TEAL);
            ring(p,0,16,4*s,3,COPPER);
            p.put(0,16,4*s,GOLD);
            p.rib(0,17,4*s,0,19,4*s,LIT);
            p.post(8*s,2,3*s,9,BEAM);
            p.rib(8*s,9,3*s,5*s,11,3*s,d.light());
        }
    }

    private static void light(Stonework p,int n,Dye d){
        int h=22+n;
        for(int i=1;i<=h;i++){
            int r=i<6?6:i<14?5:i<h-1?4:5;
            base(p,0,i,0,r,min(r,5),2,i<3||i>h-2?LOW:(i+2)%8<4?WHITE:d.deep());
        }
        for(int t:SIDES){
            p.box(-1,1,t*5,1,4,t*5,BEAM);
            p.put(0,4,t*5,LIT);
            p.box(8*t-1,1,-3,8*t+1,4,3,STRIPPED_SPRUCE_LOG);
            p.box(t*8-1,2,-2,t*8+1,3,2,HONEY);
            pitch(p,8*t,5,4,-4,3,3,TEAL,BRASS);
            p.post(0,8,5*t,10,WATERGLASS);
            p.post(0,16,4*t,18,HONEY);
            p.post(6*t,9,0,13,BEAM);
            p.put(6*t,14,0,LANTERN);
        }
        octagon(p,0,h+1,0,5,1,DARK_OAK_FENCE);
        for(int j=1;j<=5;j++)base(p,0,h+j,0,3,3,1,j==5?BRASS:HONEY);
        for(int s:SIDES)for(int j:SIDES)p.post(s*3,h+1,j*3,h+5,BEAM);
        for(int t:SIDES){
            p.post(0,h+1,t*3,h+4,LIT);
            p.post(t*3,h+1,0,h+4,LIT);
        }
        needle(p,0,h+6,0,5,6,TEAL,COPPER);
        flag(p,0,h+12,0,1,d.deep());
    }

    private static void net(Stonework p,int n,Dye d){
        // Dip nets full of silver fish. The main net hangs on a curve.
        for(int t:SIDES){
            p.box(t*11-1,1,-3,t*11+1,2,3,LOW);
            p.post(t*11,3,0,22,BEAM);
            for(int j:new int[]{6,15,21})base(p,t*11,j,0,1,1,0,BRASS);
            p.rib(t*11,15,0,t*8,5,0,PINE);
            p.rib(t*11,17,0,t*9,6,3,PINE);
            p.post(t*8,1,0,5,BEAM);
            p.post(t*9,1,3,6,BEAM);
            p.put(t*11,23,0,LIT);
            for(int j=0;j<=7;j++){
                int x=(j+1)*t;
                p.post(x,1,3*t,1+j%3,BARREL);
                if(j%3==0)p.put(x,2+j%3,3*t,CARTOGRAPHY_TABLE);
            }
        }
        for(int x=-10;x<=10;x++){
            int h=15+x*x/20;
            p.post(x,h,0,15+(abs(x)+1)*(abs(x)+1)/20,SPRUCE_FENCE);
            for(int k=1;k<10;k++){
                int z=(int)round((k-3)*(k-3)*.067);
                if((x+k)%2==0)p.put(x,h-k,z,IRON_BARS);
                if(k==9)p.put(x,h-k,z,(x+10)%4==0?SEA_LANTERN:TEAL);
            }
        }
        for(int t:SIDES){
            var a=p.facade(0,0,t*3,t>0?SOUTH:NORTH);
            for(int i=-1;i<=1;i++){
                int x=i*6,y=12+(i+1)%2*4;
                oval(a,x,y,0,3,2,1,i==0?d.light():MINT);
                a.across(x-2,y-1,1,x+2,IVORY);
                a.put(x+2,y,1,NIGHT);
                a.rib(x-3,y,0,x-4,y+1,0,TEAL);
                a.rib(x-3,y,0,x-4,y-1,0,TEAL);
                a.along(x,y,2,3,BRASS);
                a.along(x,y,-2,0,IRON_CHAIN);
            }
        }
    }
}
