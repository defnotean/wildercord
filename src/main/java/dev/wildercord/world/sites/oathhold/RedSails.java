package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.ShipRegister.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;
import static dev.wildercord.world.sites.oathhold.Sailmaker.*;

/** Inshore junk. Four short yards lean to port. Split bamboo ribs
 * fan out from the luff. The afterdeck holds two upturned roofs. */
final class RedSails {
    private RedSails(){}
    private static final Block LACQUER=CONCRETE.red(),CANVAS=WOOL.red();

    static void kite(Stonework p,ShipRegister f){
        cabin(p);
        staff(p,-18,17,57,false);
        staff(p,-2,9,72,true);
        staff(p,15,9,64,false);
        staff(p,30,14,46,false);
        stay(p,40,21,30,44);
        stay(p,30,44,15,63);
        stay(p,15,61,-2,70);
        stay(p,-2,70,-18,55);
        shrouds(p,-2,9,11,42,3);
        shrouds(p,30,14,7,33,1);
        nest(p,-2,58,2);
        fan(p,-18,32,53,13,12);
        fan(p,-2,18,68,17,18);
        fan(p,15,19,60,16,16);
        fan(p,30,21,43,10,13);
        p.rib(30,13,0,50,23,0,NIGHT);
        p.rib(30,14,0,50,24,0,LACQUER);
        lantern(p,50,22,0,3);
        for(int s:SIDES){
            p.along(39,14,Math.min(0,s*5),Math.max(0,s*5),NIGHT);
            p.rib(39,14,5*s,47,20,s*3,NIGHT);
            p.rib(39,15,5*s,47,21,s*3,LACQUER);
            lantern(p,47,19,s*3,3);
            p.rib(-37,16,s*8,-44,23,s*7,RED);
            lantern(p,-44,22,s*7,3);
            for(int x:new int[]{-34,-24,-14,-6,14,24,34}){
                int d=(width(f,x)+2)*s;
                int y=x<-18?18:x>18?15:10;
                p.rib(x,y,d-3*s,x,y,d+2*s,MAST);
                lantern(p,x,y-1,d+s,2);
            }
            for(int x=-37;x<=37;x++){
                int z=(1+width(f,x))*s;
                if((x/3)%2==0)p.put(x,1,z,LACQUER);
                p.put(x,2,z,RED);
                if(Math.abs(x)<18)continue;
                int y=x<0?11:9;
                p.put(x,y,z,LACQUER);
                if(x%4==0)p.post(x,y,z,y+2,LACQUER);
                if(x%4==1)p.put(x,y+2,z,LACQUER);
            }
        }
    }

    private static void fan(Stonework p,int x,int low,int top,int w,int reach){
        int h=top-low;
        // The tips hang toward the stern and the observer sees both
        // a broad side silhouette and a tall bright fan from the quay.
        int n=Math.max(5,h/6);
        int[][] ox=new int[reach+1][h+1];
        for(int i=0;i<=reach;i++){
            double u=i/(double)reach;
            int z=round(w*u);
            int foot=low-round(2*u+2*Math.sin(u*Math.PI));
            int peak=top-round(h*.27*u+3*u*u);
            for(int j=0;j<=h;j++){
                double v=j/(double)h;
                int y=foot+round((peak-foot)*v);
                int dx=x-round(i*.86+v*v*2)+round(3*Math.sin(Math.PI*u))+1;
                int dz=z+round(2*Math.sin(Math.PI*v));
                ox[i][j]=dx;
                boolean batten=j==0 || j==h || Math.floor(v*n)!=Math.floor((j-1.0)*n/h);
                Block b=batten?MAST:i==reach || i==0?RED:i%6==0?LACQUER:CANVAS;
                if(j>0)p.rib(ox[i][j-1],foot+round((peak-foot)*(j-1.0)/h),z+round(2*Math.sin(Math.PI*(j-1)/h)),dx,y,dz,b);
                if(i>0){
                    double last=(i-1.0)/reach;
                    int f=low-round(2*last+2*Math.sin(last*Math.PI));
                    int t=top-round(h*.27*last+3*last*last);
                    p.rib(ox[i-1][j],f+round((t-f)*v),round(last*w)+round(2*Math.sin(Math.PI*v)),dx,y,dz,b);
                }
                p.put(dx,y,dz,b);
            }
        }
        int bx=x-round(reach*.86+2)+1;
        int by=top-round(h*.27+3);
        p.rib(x,top,0,bx,by,w,MAST);
        p.rib(x,top+3,0,bx,by,w,LINE);
        p.put(bx,by,w,GOLD);
        p.rib(x,low,0,x-round(reach*.86)+1,low-2,w,MAST);
        p.rib(x,low,0,x+9,low,-9,OAK);
        p.rib(x,top+2,0,x+9,low+4,-9,LINE);
        for(int j=0;j<=9;j++){
            int end=top-round((h-4)*j/9.0);
            for(int y=low;y<=end;y++){
                var cloth=y==end || y==low?MAST:(y-low)%6==0 || j==9?RED:CANVAS;
                p.put(x+j,y,-j,cloth);
                if(j>0)p.put(x+j,y,1-j,cloth);
            }
        }
        p.put(x+9,low,-9,GOLD);
    }

    private static void cabin(Stonework p){
        var a=p.facade(-32,0,0,SOUTH);
        for(int storey=0;storey<2;storey++){
            int r=storey==0?7:5,y=16+9*storey;
            for(Direction side:FACES){
                var q=a.facade(0,y,0,side);
                q.box(-r,1,r,r,7,r,RED);
                q.across(-r,6,r+1,r,GOLD);
                for(int i=1-r;i<r;i++){
                    q.post(i,2,r,5,i%3==0?OAK:HONEY);
                    if(i%3!=0)q.put(i,3,r-1,LIT);
                }
                if(storey==0 && side==EAST)q.box(-2,1,r-1,2,5,r+1,AIR);
                for(int s:SIDES){
                    q.post(s*r,1,r,7,MAST);
                    q.put(s*r,5,r+1,GOLD);
                }
            }
            int edge=r+3;
            for(int x=-edge;x<=edge;x++)for(int z=-edge;z<=edge;z++){
                int u=Math.max(Math.abs(x),Math.abs(z)),v=Math.min(Math.abs(x),Math.abs(z));
                int h=y+6+round((edge-u)*.55)+Math.max(0,v-edge+3);
                Block b=u==edge?GOLD:u==v?BRASS:NIGHT;
                a.put(x,h-1,z,BOARD);
                a.put(x,h,z,b);
            }
            if(storey==0)a.box(-5,25,-5,5,25,5,BOARD);
            for(int s:SIDES)for(int t:SIDES){
                a.post(s*edge,y+9,t*edge,y+10,GOLD);
                a.put(s*edge,y+11,t*edge,LIT);
                lantern(a,s*(edge-1),y+6,t*(edge-1),3);
            }
        }
        mast(a,0,35,0,5,false);
    }

    private static void lantern(Stonework p,int x,int y,int z,int length){
        p.post(x,y-length,z,y,LINE);
        p.put(x,y-length,z,NIGHT);
        p.put(x,y-length-1,z,SHROOMLIGHT);
        p.put(x,y-length-2,z,LIT);
        p.put(x,y-length-3,z,RED);
        p.put(x,y-length-4,z,IRON_CHAIN);
    }
}
