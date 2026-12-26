package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** A heavy cobra rears above the school. Two bands of scales border
 * the pleated hood. Between them the scales carry mirrored eye spots. */
final class GreatSerpent {
    private static final Block BACK=CONCRETE.purple();
    private static final Block SHADOW=DYED_TERRACOTTA.purple();
    private static final Block GREEN=CONCRETE.green();
    private static final Block SCALE=WARPED_WART_BLOCK;
    private static final Block BELLY=DYED_TERRACOTTA.lime();
    private static final Block SHINE=VERDANT_FROGLIGHT;
    private static final Block LEAF=MOSS_BLOCK;
    private static final Block HISS=CONCRETE.magenta();
    private static final Block HIDE=DYED_TERRACOTTA.green();

    private GreatSerpent(){}
    static void build(Stonework p){
        coils(p);
        sweep(p,HIDE,SHADOW,GREEN,new int[]{-28,26,32,8},new int[]{0,17,36,10},
            new int[]{19,21,29,10},new int[]{21,33,31,9},new int[]{8,36,32,9},
            new int[]{0,29,33,9});
        sweep(p,LEAF,HIDE,BACK,new int[]{0,20,14,7},new int[]{-2,27,24,8},new int[]{0,32,35,8});
        p=p.at(0,0,21,NORTH);
        for(int y=26;y<=109;y++){
            double t=(double)(y-26)/83;
            int z=11-(int)Math.round(17*t*t);
            int x=(int)Math.round(Math.sin(6.25*t)*7);
            int radius=(int)Math.round(9+4*t);
            for(int u=-radius;u<=radius;u++){
                int w=(int)Math.round(Math.sqrt(radius*radius-u*u));
                int v=z-w;
                p.along(x+u,y,v,z+w,HIDE);
                if(Math.abs(u)<radius-2){
                    int d=(y+u*u/32)%5;
                    p.put(x+u,y,v-1,d==0?HIDE:d==1?GREEN:BELLY);
                }
            }
            if(y%7==0 && y>42)p.put(x,y,z-radius-2,SHINE);
        }
        hood(p);
        jaws(p.at(0,-2,0,NORTH));
    }

    private static void coils(Stonework p){
        // The coils thread around the turrets. Half of each loop is in
        // front of the wall and half behind it.
        for(int s:SIDES){
            sweep(p,HIDE,LEAF,BACK,new int[]{s*18,22,-28,8},new int[]{s*18,14,-23,7},
                new int[]{s*23,10,-10,7},new int[]{s*33,13,-6,8});
            for(int j=0;j<2;j++){
                int h=16+24*j;
                for(int i=0;i<=95;i++){
                    double t=i*Math.PI/76;
                    int x=s*(18+(int)Math.round(Math.sin(t)*33));
                    int y=h+6+(int)Math.round(Math.sin(2*t)*10);
                    int z=(int)Math.round(Math.cos(t)*31)+j*5+3;
                    int r=8-j*2;
                    if(i>76 && j==0)continue;
                    if(x*s<18 && y<31 && z<0)continue;
                    Block side=i%10<3?LEAF:GREEN;
                    globe(p,x,y,z,r,side,HIDE,i%9<=2?SHADOW:BACK);
                    if(i%12==0)globe(p,x,y+r-2,z,3,HIDE,LEAF,GREEN);
                    if(i%2==0)globe(p,x,y+r-1,z,2,BACK,SHADOW,PURPUR_BLOCK);
                    int u=(int)Math.round(Math.sin(t)*r*.72);
                    int v=(int)Math.round(Math.cos(t)*r*.72);
                    globe(p,x+s*u,y+r/2,z+v,2,i%4==0?LEAF:SHADOW,HIDE,BACK);
                }
            }
        }
    }

    private static void hood(Stonework p){
        for(int y=47;y<=113;y++){
            double t=(y-47)/66.0;
            int r=(int)Math.round(12+26*Math.pow(Math.sin(Math.PI*Math.pow(t,1.43)),.76));
            int fold=6+(int)Math.round(5*t);
            for(int i=-r;i<=r;i++){
                int u=Math.abs(i);
                double f=(double)u/r;
                int z=2-(int)Math.round(t*7+fold*f*f)+u%5/4;
                int q=(int)Math.round(Math.sin(.28*(y+u/3))*3);
                int spot=Math.abs(u-24-q);
                int b=grain(i/3,y/3,q);
                Block side=u<=10?HIDE:f>.9?HIDE:f>.8?SCALE:b<26?SHADOW:BACK;
                if(y>=66 && y<99 && spot<3)side=GREEN;
                p.along(i,y,z,z+4,side);
                p.put(i,y,z+5,(u+y/5)%5==0?SCALE:HIDE);
                if(f>.93 || y==113)p.put(i,y,z-1,b<22?SHINE:LEAF);
                if(u>=17 && u<r-3 && y>72 && y<96 && b<12)p.put(i,y,z-1,PURPUR_BLOCK);
            }
        }
        for(int s:SIDES){
            sweep(p,BACK,SHADOW,HIDE,new int[]{s*15,53,-4,4},new int[]{s*30,63,-9,4},
                new int[]{s*38,85,-13,4},new int[]{s*33,101,-15,4},new int[]{s*15,111,-9,5});
            bezel(p,s*24,88,-15,7,5,1,LEAF,HIDE);
            bezel(p,s*24,88,-14,5,0,1,NIGHT,GREEN);
            spark(p,s*24,88,-16,4,3,SHINE,GREEN);
            p.rib(s*24,81,-16,19*s,74,-14,GREEN);
            p.rib(s*19,74,-14,23*s,69,-14,GREEN);
        }
    }

    private static void jaws(Stonework p){
        // The open mouth has depth. The upper fangs project far enough
        // forward to read from the bottom of the stair.
        oval(p,0,101,-5,18,16,17,HIDE,NIGHT,BACK);
        oval(p,0,107,-15,16,10,14,GREEN,HIDE,LEAF);
        oval(p,0,104,-25,13,7,10,HIDE,NIGHT,GREEN);
        oval(p,0,90,-17,13,15,7,NIGHT,NIGHT,BACK);
        oval(p,0,79,-23,13,5,12,HIDE,SHADOW,LEAF);
        oval(p,0,81,-26,10,3,9,NIGHT,NIGHT,SHADOW);
        for(int s:SIDES){
            sweep(p,HIDE,NIGHT,LEAF,new int[]{s*12,97,-22,3},new int[]{s*13,86,-20,2},
                new int[]{s*10,78,-23,3},new int[]{s*6,76,-30,2});
            p.box(s*11-4,103,-26,s*11+4,109,-22,NIGHT);
            globe(p,s*11,106,-26,3,SHINE,GREEN,SHINE);
            p.post(s*11,104,-29,108,NIGHT);
            p.post(s*10,104,-29,108,SHINE);
            p.post(s*12,104,-29,108,SHINE);
            p.put(s*11,108,-29,SHINE);
            sweep(p,GREEN,HIDE,BACK,new int[]{s*7,107,-29,2},new int[]{s*12,110,-27,2},new int[]{s*18,112,-17,2});
            p.box(s*5-1,105,-34,s*5+1,106,-32,NIGHT);
            for(int j=0;j<=17;j++){
                int w=Math.max(0,3-j/5),y=101-j,x=s*(9-j/8);
                int z=-30-j/5;
                for(int a=-w;a<=w;a++)for(int b=-w;b<=w;b++){
                    if(Math.abs(a)+Math.abs(b)>w+1)continue;
                    p.put(x+a,y,z+b,j%3==0 || b<0?SHINE:END_STONE);
                }
            }
            for(int r=0;r<3;r++){
                p.post(s*(1+2*r),98-r,-33,101,END_STONE);
                p.put(s*(1+2*r),98-r,-33,SHINE);
                p.post(s*(4+r*2),81,-30,83+r,END_STONE);
            }
        }
        sweep(p,HISS,SHADOW,PURPUR_BLOCK,new int[]{0,87,-22,2},new int[]{2,84,-32,2},
            new int[]{-1,80,-39,2},new int[]{-2,74,-42,2},new int[]{-9,71,-44,1});
        for(int s:SIDES){
            p.rib(-9,71,-44,-13,71+s*2,-45,BACK);
            p.rib(-13,71+s*2,-45,-17,70+s*3,-47,HISS);
        }
    }
}
