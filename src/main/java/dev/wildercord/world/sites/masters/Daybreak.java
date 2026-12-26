package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The nine blades of first light. Each tang follows the angle of its
 * blade. The sunrise sits behind them instead of replacing the steel. */
final class Daybreak {
    static final Block GOLD=GOLD_BLOCK;
    static final Block BLADE=SMOOTH_QUARTZ;
    static final Block LIT=OCHRE_FROGLIGHT;
    static final Block HILT=RED_NETHER_BRICKS;
    private Daybreak(){}

    static void sun(Stonework p){
        int h=53,z=27;
        bezel(p,0,h,z,56,54,1,GOLD,LIT);
        bezel(p,0,h,z,51,50,1,AMBER,BRASS);
        solarDisc(p,h,z,37,3,GOLD);
        for(int i=-15;i<=15;i++){
            double a=i*Math.PI/30;
            int n=i%2==0?70:61;
            for(int j=32;j<=n;j++){
                int x=(int)Math.round(j*Math.sin(a)),y=h+(int)Math.round(j*Math.cos(a));
                if(Math.abs(x)>=63)continue;
                p.along(x,y,z-1,z+1,j%4==0?GOLD:LIT);
                if(j<n-6){
                    p.put(x-1,y,z,AMBER);
                    p.put(x+1,y,z,AMBER);
                }
            }
        }
        for(int s:SIDES){
            for(int i=1;i<=4;i++)blade(p,s*i,24,46,12-i*2,63-i*7);
            pinions(p,s);
        }
        blade(p,0,18,44,2,63);
    }

    private static void blade(Stonework p,int index,int spread,int foot,int z,int length){
        int d=Math.abs(index);
        int r=index==0?4:d>2?2:3;
        double a=index*.148,c=Math.cos(a),s=Math.sin(a);
        int u=(int)Math.round(spread*s),v=foot-3*d;
        for(int j=0;j<=length+15;j++){
            int w=j<length?(j<5?j*r/4:r):1;
            int x=u+(int)Math.round(j*s),y=v+(int)Math.round(j*c);
            for(int i=-w;i<=w;i++){
                int tx=x+(int)Math.round(i*c),ty=y-(int)Math.round(i*s);
                Block b=j>=length?j%3==0?GOLD:HILT:i==0?WHITE:Math.abs(i)==w?POLISHED_DIORITE:BLADE;
                if(Math.abs(i)==w && j%6==0 && j<length)b=GLOW;
                p.box(tx,ty-1,z-1,tx,ty,z+1,b);
                if(i==0 && j<length)p.put(tx,ty,z-2,SMOOTH_QUARTZ);
            }
            if(j==length+14)globe(p,x,y,z,2,GOLD,BRASS,LIT);
        }
        int x=u+(int)Math.round(length*s),y=v+(int)Math.round(length*c);
        int half=r+6;
        for(int i=-half;i<=half;i++){
            int tx=x+(int)Math.round(i*c),ty=y-(int)Math.round(i*s)-Math.max(0,Math.abs(i)-half+3);
            p.box(tx,ty-2,z-2,tx,ty+1,z+2,BRASS);
            p.along(tx,ty+1,z-2,z+2,GOLD);
            p.put(tx,ty,z-3,Math.abs(i)>=half-1?LIT:AMBER);
        }
        bezel(p,x,y,z-3,3,0,1,HILT,GOLD);
        p.put(x,y,z-5,LIT);
    }

    private static void pinions(Stonework p,int s){
        // Two banks of individual feathers edge the fan. Each feather
        // pulls outwards from a stepped spine and curves back at its tip.
        for(int j=0;j<7;j++){
            int end=89-j*8;
            int start=44-j*3;
            int width=51+Math.min(10,j*3);
            for(int i=0;i<=end-start;i++){
                double t=(double)i/(end-start);
                int u=(int)Math.round((30+Math.min(j,4))*(1-t)+width*t+4*Math.sin(t*Math.PI));
                int x=s*u,y=start+i,z=11-j*3;
                int r=(int)Math.round(4*(1-t));
                for(int k=-r;k<=r;k++){
                    int a=Math.clamp(x+k,-64,64);
                    p.along(a,y,z-2,z+2,k==0?LIT:k*s==r?GOLD:AMBER);
                }
                if(i>0 && r<2)p.put(x,y-1,z,GOLD);
            }
        }
        sweep(p,GOLD,BRASS,AMBER,new int[]{s*28,34,-1,4},new int[]{s*44,42,-4,3},
            new int[]{s*51,52,-5,2});
    }
}
