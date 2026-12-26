package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The twelve-armed rose lights the long winter nave. Walk under it
 * along a pair of lancet galleries to the frozen pool and its ledges. */
final class WinterChoir {
    private WinterChoir(){}
    private static final Block FROST=PACKED_ICE;
    private static final Block RIB=POLISHED_DIORITE;
    private static final Block CUT=BLUE_ICE;
    private static final Block VIOLET=STAINED_GLASS.blue();
    private static final Block LIGHT=SEA_LANTERN;
    private static final Block SHELL=QUARTZ_BRICKS;
    private static final Block AZURE=STAINED_GLASS.lightBlue();

    static void build(Stonework p){
        for(int s:SIDES){
            // The rose stands on two saddle arches. The second opening
            // reaches into the nave as the first shelters the approach.
            for(int k=0;k<3;k++){
                int x=s*(13+k*3);
                pier(p,x,0,-9,2,43+5*k,SHELL,RIB,FROST);
                spike(p,x,43+k*5,-9,0,21,0,3,SHELL,FROST,LIGHT);
                window(p,x,4,-12,1,22,5);
            }
        }
        arch(p,0,0,-11,12,24,37,6,FROST,RIB,WHITE);
        arch(p,0,0,-15,10,20,33,5,WHITE,RIB,SNOW_BLOCK);
        arch(p,0,0,-17,8,16,29,3,QUARTZ_BLOCK,SHELL,LIGHT);
        for(int x=-13;x<=13;x++){
            int d=Math.abs(x);
            int h=39-d;
            p.box(x,h,-10,x,46,-6,FROST);
            p.put(x,h,-11,RIB);
            if(d%3==0)spindle(p,x,h-2,-13,d==0?18:9);
        }
        // Buttresses run at right angles down both long walls.
        for(int s:SIDES){
            tower(p,s*24,-2,6,69,32);
            tower(p,s*38,2,5,47,30);
            tower(p,s*54,9,5,38,24);
            tower(p,s*31,-21,4,29,31);
            tower(p,s*46,-19,3,20,26);
            tower(p,s*16,31,6,81,26);
            for(int i=0;i<3;i++){
                int a=s*(i==0?32:i==1?46:55);
                int h=41-i*7;
                int v=i*6;
                arch(p,a,0,v,7,h-11,h,5,WHITE,FROST,RIB);
                for(int x=-6;x<=6;x++){
                    int u=a+x;
                    int roof=h+14-s*x;
                    p.box(u,h+7-Math.abs(x),v,u,roof,v+4,RIB);
                    p.put(u,roof+1,v,WHITE);
                    if(x%3==0)spindle(p,u,roof,v,12);
                }
            }
            for(int k=0;k<4;k++){
                int a=s*(17+7*k),z=-21-3*k;
                crystal(p,a,1,z,12+k*3,2);
                crystal(p,a+3*s,0,z-2,7+k*2,1);
            }
            for(int i=0;i<=2;i++){
                int x=s*(11+4*i),z=5;
                p.box(x-1,0,z,x+1,34,z+6,WHITE);
                window(p,x,5,z-1,1,20,7);
            }
            arch(p,s*16,0,16,6,22,33,8,SHELL,RIB,FROST);
            arch(p,s*16,0,33,6,31,46,6,SHELL,RIB,FROST);
        }
        arch(p,0,0,23,12,42,61,9,SHELL,FROST,RIB);
        tower(p,0,30,7,95,27);
        arch(p,0,18,-5,23,46,75,5,SHELL,RIB,FROST);
        for(int j=-1;j<=1;j++)spindle(p,j*6,92-Math.abs(j)*3,-4,14-Math.abs(j)*2);
        rose(p);
    }

    private static void rose(Stonework p){
        int y=61,z=-11,r=22;
        bezel(p,0,y,z+4,r+1,r-3,5,FROST,RIB);
        bezel(p,0,y,z+1,r,r-4,3,WHITE,RIB);
        bezel(p,0,y,z,r-3,0,1,VIOLET,AZURE);
        bezel(p,0,y,z+3,r-4,0,1,CUT,VIOLET);
        for(int i=0;i<36;i++){
            double a=Math.PI*i/18;
            int x=(int)Math.round(Math.sin(a)*20),v=(int)Math.round(Math.cos(a)*20);
            globe(p,x,y+v,z-2,1,i%3==0?LIGHT:WHITE,RIB,WHITE);
        }
        for(int i=0;i<12;i++){
            double a=Math.PI*i/6;
            int n=i%2==0?17:14;
            double c=Math.cos(a),s=Math.sin(a);
            int x=(int)Math.round(c*n),v=(int)Math.round(s*n);
            p.rib(0,y,z-3,x,y+v,z-3,LIGHT);
            p.rib(0,y,z-2,x,y+v,z-2,WHITE);
            for(int j:new int[]{n-9,n-4})for(int d:SIDES){
                double w=a+d*.85;
                int u=(int)Math.round(c*j),h=(int)Math.round(s*j);
                int f=u+(int)Math.round(4*Math.cos(w)),g=h+(int)Math.round(4*Math.sin(w));
                p.rib(u,y+h,z-3,f,y+g,z-3,LIGHT);
                p.rib(u,y+h,z-2,f,y+g,z-2,SHELL);
            }
            p.put(x,y+v,z-4,SNOW_BLOCK);
            p.put(x,y+v,z-3,LIGHT);
        }
        globe(p,0,y,z-4,3,SNOW_BLOCK,FROST,LIGHT);
        p.put(0,y,z-7,LIGHT);
    }

    static void tower(Stonework p,int x,int z,int r,int h,int spire){
        pier(p,x,0,z,r,h,SHELL,FROST,RIB);
        int stages=Math.max(1,h/22);
        int gap=h/stages;
        for(int j=0;j<stages;j++){
            int y=h-j*gap;
            p.frame(x-r-1,y-1,z-r-1,x+r+1,z+r+1,RIB);
            p.frame(x-r-1,y,z-r-1,x+r+1,z+r+1,WHITE);
            p.frame(x-r-1,y+1,z-r-1,x+r+1,z+r+1,FROST);
            window(p,x,y-gap+2,z-r-1,Math.min(3,r-1),gap-10,5);
            for(int a:SIDES){
                p.post(x+a*r,y-gap+4,z,y-4,LIGHT);
                p.post(x+a*(r+1),y-gap+4,z,y-4,AZURE);
                p.post(x+a*r,y-gap+2,z-r-1,y-1,WHITE);
                p.post(x+a*(r+1),y-gap+1,z-r,y-2,RIB);
            }
        }
        for(int a:SIDES)for(int b:SIDES){
            int u=x+r*a,v=z+r*b;
            p.post(u,1,v,h,WHITE);
            spindle(p,u,h,v,spire*2/3);
        }
        crystal(p,x,h,z,spire,r);
    }

    private static void window(Stonework p,int x,int y,int z,int r,int h,int tip){
        for(int a=-r;a<=r;a++){
            int end=y+h+tip-tip*Math.abs(a)/(r+1);
            p.post(x+a,y,z+1,end,LIGHT);
            p.post(x+a,y,z,end,a==0?CUT:VIOLET);
            p.put(x+a,end,z-1,SHELL);
            p.post(x+a,end,z,end+2,SHELL);
            if(a==0)for(int j=y+1;j<end-2;j+=4)p.put(x,j,z,LIGHT);
        }
        for(int a:SIDES)p.post(x+a*(r+1),y,z,y+h+1,WHITE);
        p.across(x-r,y-1,z-1,x+r,RIB);
    }

    static void crystal(Stonework p,int x,int y,int z,int height,int r){
        for(int j=0;j<=height;j++){
            int w=(int)Math.round(r*Math.pow(1-(double)j/height,.65));
            for(int u=-w;u<=w;u++)for(int v=-w;v<=w;v++){
                int d=Math.abs(u)+Math.abs(v);
                if(d>w+w/3)continue;
                Block b=d==0?LIGHT:d<w?CUT:u==0||v==0?AZURE:j>height*.7?FROST:CUT;
                p.put(x+u,y+j,z+v,b);
            }
            if(w>1){
                p.put(x,y+j,z-w+1,LIGHT);
                p.put(x+w,y+j,z,WHITE);
                p.put(x-w,y+j,z,WHITE);
            }
        }
    }

    private static void spindle(Stonework p,int x,int y,int z,int h){
        spike(p,x,y,z,0,h,0,h>13?2:1,WHITE,FROST,LIGHT);
        p.put(x,y+2,z-1,LIGHT);
    }
}
