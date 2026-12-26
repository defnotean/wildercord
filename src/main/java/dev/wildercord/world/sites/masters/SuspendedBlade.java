package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Sacred steel suspended over the courts. The edge, hilt and hollow
 * fuller are modelled on both faces. Dawnlight can pass between the
 * chains, the sword and the fortress behind them. */
final class SuspendedBlade {
    private SuspendedBlade(){}

    static void sword(Stonework p,int x,int guard,int z,int length,boolean storm){
        Block shadow=storm?GILDED_BLACKSTONE:NETHER_BRICKS;
        Block edge=storm?AMBER:POLISHED_DIORITE;
        Block metal=storm?BRASS:POLISHED_BLACKSTONE;
        Block fire=storm?GLOW:SHROOMLIGHT;
        Block inlay=storm?GLOW:REDSTONE_BLOCK;
        for(int d=0;d<=length;d++){
            double t=(double)d/length;
            int w=t<.12?4:t<.74?3:(int)Math.round(3*(1-t)/.26);
            if(storm && d%12<3 && d>8 && d<length-10)w+=1;
            for(int u=-w;u<=w;u++){
                int a=Math.abs(u);
                Block b=a==w?edge:a==0?fire:a==1?inlay:metal;
                if(w==0)b=fire;
                if(a==0 && d>6 && d%7==0)b=shadow;
                if(a==w && !storm && d%4==0)b=fire;
                int h=guard-d;
                int depth=1+(a==0?1:0);
                p.along(x+u,h,z-depth,z+depth,b);
                if(a<w && a>1 && d%6<3)p.put(x+u,h,z-2,shadow);
            }
        }
        for(int s:SIDES){
            for(int d=0;d<=16;d++){
                int u=x+s*d;
                int h=guard+(int)Math.round(4*Math.pow(d/16.0,2.8));
                int w=d%7==0?3:d<14?2:1;
                p.box(u,h-w,z-2,u,h+w,z+2,metal);
                p.along(u,h+w,z-2,z+2,edge);
                p.along(u,h-w,z-2,z+2,shadow);
                p.along(u,h,z-3,z+3,d%5==0?fire:inlay);
            }
            p.rib(x+s*10,guard+2,z,x+s*15,guard+7,z,edge);
            p.rib(x+s*6,guard+1,z,x+s*4,guard-4,z,metal);
        }
        p.box(x-1,guard+1,z-1,x+1,guard+18,z+1,shadow);
        for(int j=4;j<=18;j+=3)p.frame(x-1,guard+j,z-1,x+1,z+1,edge);
        p.box(x-2,guard+17,z-2,x+2,guard+19,z+2,metal);
        p.post(x,guard+19,z,guard+21,edge);
        for(int s:SIDES){
            p.put(x,guard+18,z+2*s,fire);
            p.panel(x-5,guard+5,z+3*s,new Block[]{metal,edge,shadow,inlay,fire},
                "     1     ","    101    ","   10201   ","  1023201  ",
                " 102343201 ","10234443201"," 102343201 ","  1023201  ",
                "   10201   ","    101    ","     1     ");
            p.put(x,guard,z+4*s,fire);
        }
    }

    static void eclipse(Stonework p){
        // Dark sun, wrapped in a hooked crescent. A full back and side
        // silhouette keeps the eclipse readable beyond the main approach.
        for(int x=-39;x<=35;x++)for(int y=55;y<=122;y++){
            int v=y-97;
            double sun=Math.hypot(x-2,v);
            if(sun<=20){
                int depth=1+(int)Math.round(6*Math.sqrt(1-sun*sun/(20*20)));
                Block b=sun>19?REDSTONE_BLOCK:sun>17.8?OCHRE_FROGLIGHT:sun>16.9?SHROOMLIGHT:sun>16?REDSTONE_BLOCK:sun>15?NETHER_BRICKS:CONCRETE.black();
                p.along(x,y,15-depth,15+depth,b);
                if(sun<15 && grain(x,y,0)<5)p.put(x,y,15-depth,WOOL.black());
            }
            double d=Math.hypot(x+4,y-92);
            double cut=Math.hypot(x-1,y-99);
            if(d>32.0 || cut<26.8 || x>25 && y>107)continue;
            int thick=Math.min(6,Math.max(1,(int)(32.5-d)));
            int h=grain(x,y,0);
            Block b=cut<27.6?SHROOMLIGHT:cut<29.3?REDSTONE_BLOCK:
                cut<30.5 && h<74?SCALE:d>30.5?POLISHED_BLACKSTONE:
                h<10?CRYING_OBSIDIAN:h<56?NETHER_BRICKS:RED_NETHER_BRICKS;
            p.along(x,y,2-thick,2+thick,b);
            if(d<30 && cut>=30 && cut<31 && h<56)p.put(x,y,1-thick,h<23?SHROOMLIGHT:MAGMA_BLOCK);
            if(cut<27.6)p.put(x,y,1-thick,STAINED_GLASS.red());
        }
        for(int i=0;i<10;i++){
            double theta=Math.PI*(.81+i*.079);
            int x=-4+(int)Math.round(29*Math.cos(theta));
            int y=92+(int)Math.round(29*Math.sin(theta));
            int dx=(int)Math.round(8*Math.cos(theta));
            int dy=(int)Math.round(8*Math.sin(theta));
            p.rib(x,y,1,x+dx,y+dy,1,NETHER_BRICKS);
            p.rib(x,y,0,x+dx,y+dy,0,SCALE);
            p.rib(x-1,y,1,x+dx,y+dy-2,1,BLACKSTONE);
            p.put(x,y,-3,SHROOMLIGHT);
        }
    }
}
