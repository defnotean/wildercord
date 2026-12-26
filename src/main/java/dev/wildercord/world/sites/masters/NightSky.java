package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** A plated crescent and a three-axis armillary. Stars suspended inside
 * the curve have their own small silhouettes, against the pale sky. */
final class NightSky {
    private static final Block DEEP=CONCRETE.blue();
    private static final Block INK=DYED_TERRACOTTA.blue();
    private static final Block BLUE=LAPIS_BLOCK;
    private static final Block PLATE=POLISHED_DIORITE;
    private static final Block WHITE=SMOOTH_QUARTZ;
    private static final Block LAMP=SEA_LANTERN;
    private static final Block GOLD=GOLD_BLOCK;
    private NightSky(){}

    static void raise(Stonework p){
        int cx=9,y=76,z=2;
        for(int u=-46;u<=46;u++)for(int v=-46;v<=46;v++){
            double outer=46-Math.hypot(u,v);
            double inner=Math.hypot(u+15,v+6)-45;
            double edge=Math.min(outer,inner);
            if(edge<-.3)continue;
            int x=u+cx,h=y+v;
            int thick=(int)Math.min(6,Math.max(1,edge+1));
            int n=grain(u,v,17);
            Block skin=edge<1.1?WHITE:edge<2.5?PLATE:n<8?DEEP:n<16?INK:BLUE;
            if(edge>3 && n<5)skin=LAMP;
            p.along(x,h,z-thick,z+thick,skin);
            if(edge>2.5 && edge<3.5)p.put(x,h,z-thick-1,BRASS);
            if(edge>4 && n<2)spark(p,x,h,z-thick-1,4,3,LAMP,WHITE);
        }
        // Ribs wrap around the crescent, visible in profile too.
        for(int i=0;i<9;i++){
            double a=(i-2)*Math.PI*.082;
            int x=cx+(int)Math.round(46*Math.cos(a)),h=y+(int)Math.round(46*Math.sin(a));
            for(int n=0;n<18;n++){
                int u=x-(int)Math.round(Math.cos(a)*n),v=h-(int)Math.round(Math.sin(a)*n);
                if(Math.hypot(u-cx+15,v-y+6)<45)break;
                if(n<=2)p.along(u,v,z-5,z+5,PLATE);
                p.put(u,v,z-6,n==0?LAMP:WHITE);
                p.put(u,v,z+6,n==0?LAMP:WHITE);
            }
        }
        for(int j=0;j<4;j++){
            int u=7+j*7;
            int top=121-j*j/2;
            int bottom=top-13-j%2*7;
            p.post(u,bottom,z,top,IRON_CHAIN);
            spark(p,u,bottom,z,8,j%2==0?4:6,GLOW,GOLD);
        }
        int x=-20,h=89;
        for(int j=0;j<4;j++){
            int u=x,v=h,w=z;
            for(int i=0;i<=230;i++){
                double a=i*Math.PI/115,c=Math.cos(a),s=Math.sin(a);
                int dx=(int)Math.round(j==0?28*c:j==1?10*c+12*s:j==2?32*c:25*c);
                int dy=(int)Math.round(j==0?24*s:j==1?26*s:j==2?9*c:-11*c+6*s);
                int dz=(int)Math.round(j==0?1:j==1?23*c:23*s);
                Block edge=j==2?GOLD:WHITE;
                if(i!=0){
                    p.rib(u,v,w,x+dx,h+dy,z+dz,edge);
                    p.rib(u,v-1,w,x+dx,h+dy-1,z+dz,BRASS);
                }
                if(i%23==0)globe(p,x+dx,h+dy,z+dz,1,LAMP,BRASS,edge);
                u=x+dx;v=h+dy;w=z+dz;
            }
        }
        // A faceted eight-pointed star, broad enough to see across the court.
        for(int u=-14;u<=14;u++)for(int v=-14;v<=14;v++){
            int a=Math.abs(u),b=Math.abs(v);
            if(Math.max(a,b)+3*Math.min(a,b)>14 &&
                    Math.max(a,b)+3*Math.abs(a-b)>9)continue;
            int d=1+Math.max(0,5-Math.max(a,b));
            Block skin=Math.min(a,b)==0?GLOW:u<v?GOLD:AMBER;
            p.along(x+u,h+v,z-d,z+d,skin);
        }
        globe(p,x,h,z,5,GLOW,GOLD,WHITE);
        // A constellation left of the instrument.
        int[][] points={{-54,110},{-48,102},{-55,92},{-47,83},{-50,77}};
        for(int i=0;i<points.length;i++){
            int u=points[i][0],v=points[i][1];
            if(i>0)p.rib(u,v,-4,points[i-1][0],points[i-1][1],-4,IRON_BARS);
            spark(p,u,v,-4,4,i%2==0?4:3,LAMP,GOLD);
        }
    }

    static void dome(Stonework p,int x,int y,int z,int r){
        for(int j=0;j<=r;j++){
            int w=Math.max(1,(int)Math.round(Math.sqrt(r*r-j*j)));
            course(p,x,y+j,z,w,Math.max(0,w-2),INK,j==0?PLATE:BLUE);
            for(int i=0;i<12;i++){
                double a=Math.PI*i/6;
                int u=x+(int)Math.round(w*Math.cos(a)),v=z+(int)Math.round(w*Math.sin(a));
                p.put(u,y+j,v,j%6==0?LAMP:WHITE);
                if(j>0)p.put(u,y+j-1,v,PLATE);
            }
        }
        course(p,x,y+r,z,3,0,BRASS,PLATE);
        p.post(x,y+r+1,z,y+r+4,GOLD);
        p.put(x,y+r+5,z,GLOW);
    }
}
