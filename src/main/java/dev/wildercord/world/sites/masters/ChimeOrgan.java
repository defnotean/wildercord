package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** A hollow cast bell has a lip, a dark interior, a clapper and a yoke.
 * Above it the pipes step up towards the spine of the cathedral. */
final class ChimeOrgan {
    private static final Block LIGHT=PEARLESCENT_FROGLIGHT;
    private static final Block GOLD=GOLD_BLOCK;
    private static final Block HUE=STAINED_GLASS.purple();
    private static final Block IVORY=CALCITE;
    private static final Block DARK=POLISHED_DEEPSLATE;
    private ChimeOrgan(){}

    static void bell(Stonework p,int x,int y,int z,int radius) {
        int h=radius*2;
        for(int i=0;i<=h;i++){
            int r=Math.max(1,(int)Math.round(radius*(.67+.33*Math.exp(-9.*i/h))));
            if(i>h*.68)r=Math.max(1,r-(int)Math.round(radius*.46*Math.pow((i/(double)h-.68)/.32,2)));
            boolean band=i==0 || i==2 || i==h-1 || i==h*2/3;
            int width=band?r+1:r;
            course(p,x,y+i,z,width,i>=h-2?0:Math.max(0,r-2),BRASS,band?GOLD:CUT_COPPER.waxed().unaffected());
            if(radius>=6 && (i==3 || i==h*2/3-2)){
                for(int k=0;k<16;k++){
                    double a=k*Math.PI/8;
                    int u=x+(int)Math.round(r*Math.sin(a)),v=z+(int)Math.round(r*Math.cos(a));
                    p.post(u,y+i-1,v,y+i+1,GOLD);
                    p.put(u,y+i,v,LIGHT);
                }
            }
        }
        p.post(x,y-2,z,y+h-2,NIGHT);
        globe(p,x,y-3,z,Math.max(1,radius/4),BRASS,NIGHT,GOLD);
        p.box(x-1,y+h,z-1,x+1,y+h+2,z+1,BRASS);
        p.across(x-radius-1,y+h+2,z,x+radius+1,NIGHT);
        for(int k:SIDES){
            p.rib(x+k*radius,y+h+2,z,x,y+h+4,z,BRASS);
            p.post(x+k,y+h+2,z,y+h+6,IRON_CHAIN);
        }
    }

    static void organ(Stonework p){
        for(int i=-12;i<=12;i++) {
            int x=i*3,z=-1+Math.abs(i);
            int bottom=64-2*Math.abs(i);
            int h=106-3*Math.abs(i)+(i%2==0?4:0);
            p.box(x-1,bottom+2,z,x+1,h,z+1,BRASS);
            p.post(x,bottom,z-1,h,GOLD);
            p.post(x-1,bottom,z-1,h,AMBER);
            p.post(x+1,bottom,z-1,h,BRASS);
            p.across(x-1,bottom,z-1,x+1,GOLD);
            p.across(x-1,h,z-1,x+1,IVORY);
            p.post(x,bottom+4,z-1,bottom+6,NIGHT);
            p.put(x,bottom+3,z-2,LIGHT);
            p.post(x,h+1,z,h+2,NIGHT);
            for(int j=bottom+10;j<h-5;j+=14){
                p.across(x-1,j,z-2,x+1,GOLD);
                p.put(x,j+1,z-2,LIGHT);
            }
            p.rib(x,h+2,z+2,0,114,2,DARK);
        }
        for(int s:SIDES){
            p.rib(0,65,-5,39*s,39,6,GOLD);
            arch(p,s*46,10,8,15,31,49,5,DARK,NIGHT,GOLD);
            for(int j=0;j<3;j++){
                int u=s*(39+j*7);
                int top=55-5*Math.abs(1-j);
                p.post(u,top-6,10,top,IRON_CHAIN);
                bell(p,u,top-14,10,3);
            }
        }
        p.box(-15,66,-11,15,69,-8,DARK);
        bell(p,0,43,-10,10);
        p.rib(-13,69,-10,0,78,-10,GOLD);
        p.rib(0,78,-10,13,69,-10,GOLD);
    }

    static void rose(Stonework p,int x,int y,int z,int radius){
        bezel(p,x,y,z,radius,0,1,HUE,GOLD);
        bezel(p,x,y,z-1,radius-2,radius-3,0,AMETHYST_BLOCK,DARK);
        for(int j=0;j<12;j++){
            double t=Math.PI*j/6;
            int u=x+(int)Math.round((radius-1)*Math.sin(t));
            int v=y+(int)Math.round((radius-1)*Math.cos(t));
            p.rib(x,y,z-2,u,v,z-2,j%3==0?GOLD:DARK);
            p.put(u,v,z-1,LIGHT);
        }
        bezel(p,x,y,z-3,radius/3,0,0,LIGHT,BRASS);
        p.put(x,y,z-4,LIGHT);
    }
}
