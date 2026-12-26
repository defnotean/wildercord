package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** Masons' profiles. Work entirely in local block coordinates so a
 * clipped chunk sees the same surface and chisel marks as its neighbours. */
final class Carving {
    private Carving(){}

    static void globe(Stonework p,int x,int y,int z,int r,Block body,Block dark,Block light){
        oval(p,x,y,z,r,r,r,body,dark,light);
    }

    /** Layered ellipsoid. Carve the core out of large statues. Keep the
     * underside lit by contrast even under diffuse sky light. */
    static void oval(Stonework p,int x,int y,int z,int rx,int ry,int rz,Block body,Block dark,Block light){
        for(int a=-rx;a<=rx;a++)for(int b=-ry;b<=ry;b++){
            double t=1-a*a/(double)(rx*rx)-b*b/(double)(ry*ry);
            if(t<0)continue;
            int depth=(int)Math.floor(rz*Math.sqrt(t));
            int n=grain(x+a,y+b,z);
            Block block=b*4< -ry*2 || n<6?dark:b*5>ry*3 || n>=94?light:body;
            if(rx<=5 || ry<=5 || rz<=5 || t<.4 || depth<4){
                p.along(x+a,y+b,z-depth,z+depth,block);
            }else{
                p.along(x+a,y+b,z-depth,z-depth+2,block);
                p.along(x+a,y+b,z+depth-2,z+depth,block);
            }
        }
    }

    /** Columns of stone swept along a polyline of x,y,z,radius knots.
     * Step at most half the local radius between sections. */
    static void sweep(Stonework p,Block body,Block dark,Block light,int[]... knots){
        for(int i=1;i<knots.length;i++){
            int[] a=knots[i-1],b=knots[i];
            int count=Math.max(1,(int)Math.ceil(Math.hypot(Math.hypot(b[0]-a[0],b[1]-a[1]),b[2]-a[2])
                /Math.max(.85,Math.min(a[3],b[3])*.48)));
            for(int j=i==1?0:1;j<=count;j++){
                double t=(double)j/count;
                int x=mix(a[0],b[0],t),y=mix(a[1],b[1],t),z=mix(a[2],b[2],t);
                int r=mix(a[3],b[3],t);
                if(r==0)p.put(x,y,z,light);
                else globe(p,x,y,z,r,body,dark,light);
            }
        }
    }
    static int mix(int a,int b,double f){return a+(int)Math.round((b-a)*f);}

    /** Thin glazed faces on a ribbed rim. The interior of a great sun
     * need not be packed with tens of thousands of light blocks. */
    static void solarDisc(Stonework p,int y,int z,int r,int thickness,Block edge){
        for(int x=-r;x<=r;x++)for(int v=-r;v<=r;v++){
            double d=Math.hypot(x,v);
            if(d>r+.3)continue;
            if(d>=r-1.2){
                p.along(x,y+v,z-thickness,z+thickness,edge);
                continue;
            }
            double angle=Math.atan2(x,v);
            boolean spoke=Math.abs(Math.sin(angle*12))<.18;
            boolean band=Math.abs(d-r*.58)<1 || Math.abs(d-r*.80)<1;
            Block face=band?BRASS:spoke?GOLD_BLOCK:(x+v)%3==0?GLOW:AMBER;
            p.put(x,y+v,z-thickness,face);
            p.put(x,y+v,z+thickness,face);
            if(spoke && band)p.along(x,y+v,z-thickness,z+thickness,GLOW);
        }
    }

    /** A chamfered ring or disc viewed from the approach. */
    static void bezel(Stonework p,int x,int y,int z,int r,int hole,int depth,Block body,Block trim){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            double d=Math.hypot(i,j);
            if(d>r+.3 || d<hole-.4)continue;
            boolean rim=d>=r-.7 || hole>0 && d<hole+.7;
            int q=Math.max(0,depth-(rim?1:0));
            p.along(x+i,y+j,z-q,z+q,rim?trim:body);
        }
    }

    /** Cut a circular course from above, one block high. */
    static void course(Stonework p,int x,int y,int z,int r,int hole,Block floor,Block trim){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            double d=Math.hypot(i,j);
            if(d>r+.3 || d<hole-.4)continue;
            p.put(x+i,y,z+j,d>r-.8 || hole>0 && d<hole+.6?trim:floor);
        }
    }

    static void spark(Stonework p,int x,int y,int z,int n,int len,Block lamp,Block edge){
        for(int i=0;i<n;i++){
            double t=i*Math.PI*2/n;
            int r=i%2==0?len:(len+1)/2;
            int u=(int)Math.round(r*Math.sin(t)),v=(int)Math.round(r*Math.cos(t));
            p.rib(x,y,z,x+u,y+v,z,edge);
            p.rib(x,y,z-1,x+u*3/4,y+v*3/4,z-1,lamp);
        }
        if(len>4)globe(p,x,y,z-1,2,lamp,edge,lamp);
    }
}
