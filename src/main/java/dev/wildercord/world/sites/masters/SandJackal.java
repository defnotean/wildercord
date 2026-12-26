package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** Twin jackals of the threshold. The rigid forward foot holds the
 * hem in place. The inside hand closes around the staff of the sun. */
final class SandJackal {
    private static final Block BODY=POLISHED_BLACKSTONE;
    private static final Block DARK=BLACKSTONE;
    private static final Block SHADE=OBSIDIAN;
    private static final Block GOLD=GOLD_BLOCK;
    private static final Block SKY=LAPIS_BLOCK;
    private static final Block BASALT=POLISHED_BASALT;

    private SandJackal(){}

    static void sun(Stonework p){
        int y=80,z=19;
        bezel(p,0,y,z,31,0,4,GLOW,BRASS);
        bezel(p,0,y,z-4,30,26,2,AMBER,GOLD);
        bezel(p,0,y,z-5,23,22,2,BRASS,GOLD);
        for(int i=0;i<36;i++){
            double angle=Math.PI*i/18;
            double c=Math.cos(angle),s=Math.sin(angle);
            int length=i%3==0?44:i%2==0?39:35;
            for(int j=29;j<=length;j++){
                int u=(int)Math.round(c*j),v=(int)Math.round(s*j);
                int w=(int)Math.round((length-j)*2.0/(length-29));
                for(int k=-w;k<=w;k++){
                    int x=u+(int)Math.round(-s*k),h=y+v+(int)Math.round(c*k);
                    p.along(x,h,z-2,z+2,k==0?GLOW:Math.abs(k)==1?GOLD:BRASS);
                }
                if(j==29)globe(p,u,y+v,z-6,1,GOLD,BRASS,AMBER);
            }
            if(i%3==0)p.rib(0,y,z-5,(int)Math.round(c*23),y+(int)Math.round(s*23),z-5,AMBER);
        }
        bezel(p,0,y,z-6,12,0,2,GOLD,AMBER);
        bezel(p,0,y,z-9,9,0,1,GLOW,SHROOMLIGHT);
    }

    static void statue(Stonework p,int s){
        p=p.at(43*s,16,0,NORTH);
        p.box(-12,0,-9,12,5,9,CUT_SANDSTONE);
        p.frame(-12,4,-9,12,9,GOLD);
        for(int a:SIDES){
            int x=a*5;
            int z=a==s?-3:1;
            oval(p,x,6,z-2,4,3,7,BODY,SHADE,DARK);
            p.box(x-2,6,z-2,x+2,29,z+2,BODY);
            p.frame(x-3,10,z-3,x+3,z+3,BRASS);
            p.frame(x-3,11,z-3,x+3,z+3,GOLD);
            p.rib(x,13,z+3,x,21,z+2,DARK);
            p.post(x,12,z-3,18,DARK);
        }
        // Robe, girdle, waist and paired shoulders.
        for(int y=19;y<=38;y++){
            int r=12-(y-19)/4;
            for(int x=-r;x<=r;x++){
                int z=7-Math.abs(x)*4/r;
                Block b=x%3==0?BASALT:BODY;
                if(y<21)b=BRASS;
                p.along(x,y,-z,z,b);
                if(Math.abs(x)<3 || (y-19)/3==Math.abs(x)){
                    p.put(x,y,-z-1,Math.abs(x)==2?GOLD:SKY);
                }
            }
        }
        oval(p,0,45,0,11,14,7,BODY,SHADE,DARK);
        p.box(-8,36,-6,8,38,6,BRASS);
        p.frame(-9,37,-7,9,7,GOLD);
        bezel(p,0,37,-8,3,0,1,SKY,GOLD);
        p.put(0,37,-10,GLOW);
        for(int i=0;i<5;i++){
            for(int a=-11;a<=11;a++){
                int h=48+(int)Math.round(.039*a*a)+i;
                p.along(a,h,-8,-4,i%2==0?GOLD:i==1?SKY:BRASS);
            }
        }
        bezel(p,0,48,-9,3,0,1,BRASS,GOLD);
        p.put(0,48,-11,GLOW);
        for(int i=0;i<4;i++)p.put(0,44-i,-7,GOLD);
        arms(p,s);
        head(p,s);
    }

    private static void arms(Stonework p,int s){
        sweep(p,BODY,DARK,BASALT,new int[]{s*10,51,0,5},new int[]{s*13,42,-1,4},
            new int[]{s*13,31,-3,3},new int[]{s*12,25,-5,2});
        sweep(p,BODY,DARK,BASALT,new int[]{-s*10,51,0,5},new int[]{-s*12,40,1,4},
            new int[]{-s*15,44,-6,3},new int[]{-s*16,48,-11,3});
        for(int a:SIDES){
            int x=a*12;
            for(int j=0;j<=1;j++)course(p,x,46+j,0,4,2,j==0?BRASS:GOLD,AMBER);
        }
        for(int y=29;y<=31;y++)course(p,s*13,y,-3,4,0,BRASS,GOLD);
        for(int y=44;y<=45;y++)course(p,-s*15,y,-7,4,0,BRASS,GOLD);
        int x=-s*17;
        p.box(x-1,0,-12,x+1,69,-10,BRASS);
        p.post(x,8,-13,67,GOLD);
        p.post(x,70,-11,80,GOLD);
        bezel(p,x,74,-11,6,4,1,BRASS,GOLD);
        globe(p,x,74,-11,2,GLOW,AMBER,GLOW);
        for(int j=0;j<=2;j++){
            p.box(x-2,46+2*j,-14,x+2,47+2*j,-10,BODY);
            p.across(x-2,46+2*j,-15,x+2,DARK);
        }
        for(int a:SIDES)p.rib(x,65,-11,x+6*a,68,-11,GOLD);
    }

    private static void head(Stonework p,int s){
        p.box(-4,53,-4,4,64,4,DARK);
        for(int y=53;y<=71;y++){
            int w=Math.min(12,6+(71-y)/2);
            for(int u=-w;u<=w;u++){
                int z=Math.abs(u)>w-3?-4:3;
                Block b=y%4==0?GOLD:y%4==1?BRASS:SKY;
                p.along(u,y,z,7,b);
            }
        }
        oval(p,0,65,-3,8,9,8,BODY,NIGHT,BASALT);
        for(int a:SIDES){
            for(int y=70;y<=83;y++){
                int w=(83-y)/5;
                int x=a*(5+(y-70)/6);
                p.box(x-w,y,-5-w,x+w,y,-4+w,BODY);
                if(w>0)p.put(x,y,-6-w,y>77?BRASS:SKY);
            }
            int x=a*5;
            p.rib(x-2*a,67,-12,x+2*a,68,-11,GLOW);
            p.rib(x-2*a,68,-12,x+2*a,69,-11,GOLD);
            p.rib(x-2*a,69,-12,x+2*a,70,-11,BASALT);
            p.post(x,67,-13,68,GLOW);
            p.rib(x-a,66,-12,x+a,66,-10,BRASS);
            p.post(a*8,57,-4,60,GOLD);
        }
        for(int j=0;j<=10;j++){
            int x=-s*j/2,w=4-j/4;
            int z=-8-j;
            p.box(x-w,60,z,x+w,64,z,BODY);
            p.put(x,64,z,j==10?SHADE:BASALT);
            if(j>3)p.across(x-w,61,z,x+w,DEEPSLATE_TILES);
            if(j>6)for(int a:SIDES)p.put(x+a*w,62,z,BRASS);
        }
        p.box(-s*5-2,63,-19,-s*5+2,65,-17,SHADE);
        p.post(0,69,-11,71,GOLD);
        p.put(0,70,-12,GLOW);
    }
}
