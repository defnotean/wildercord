package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.ShipRegister.*;
import static dev.wildercord.world.sites.oathhold.Shipwright.*;

/** Yards swing obliquely to the keel. Sew the emblem into the same
 * curved surface as the belly and the scalloped foot of the sail. */
final class Sailmaker {
    private Sailmaker(){}

    interface Dye { Block pick(int x,int y,int half,int height); }

    static int round(double v){return (int)Math.round(v);}

    static void staff(Stonework p,int x,int base,int top,boolean big){
        p.post(x,base,0,top,MAST);
        if(big){
            for(int j:SIDES){
                p.post(x+j,base,0,top-18,OAK);
                p.post(x,base,j,top-18,OAK);
                p.rib(x,top-22,j,x,top-19,j*3,OAK);
            }
        }
        for(int i=base+2;i<=top-7;i+=8){
            if(big && i<top-18){
                for(int j:SIDES){
                    p.put(x+j,i,0,BRASS);
                    p.put(x,i,j,BRASS);
                }
            }else if(i!=18)p.put(x,i,0,OAK);
        }
        p.put(x,top,0,GOLD);
        p.put(x,top+1,0,LIT);
        p.put(x,top+2,0,END_ROD);
    }

    static void nest(Stonework p,int x,int y,int r){
        for(int j=1;j<=r;j++){
            base(p,x,y-r+j,0,j,j,j/2,BOARD);
            octagon(p,x,y-r+j,0,j,1,j==r?GOLD:OAK);
        }
        octagon(p,x,y+1,0,r,1,DARK_OAK_FENCE);
        for(int s:SIDES){
            p.put(x+s*r,y+2,0,LANTERN);
            p.put(x,y+2,s*r,LANTERN);
        }
    }

    static void flag(Stonework p,int x,int y,int length,int depth,Block fabric,Block border){
        int last=0,dy=0;
        for(int j=1;j<=length;j++){
            int z=round(1.5*Math.sin(j*.37));
            int drop=round(.095*j+1.1*Math.sin(j*.5))+(j>length*2/3?1:0);
            int high=depth-Math.max(0,round((j-length*.55)*depth/(length*.5)));
            for(int h=0;h<=high;h++){
                Block b=h==0 || h==high?border:fabric;
                if(j>1)p.rib(x-j+1,y-dy-h,last,x-j,y-drop-h,z,b);
                p.put(x-j,y-drop-h,z,b);
            }
            if(depth>4 && j>1 && j<10){
                int u=Math.abs(j-5),k=depth/2;
                for(int h=1;h<depth;h++)
                    if(u==0 || k==h || u==1 && Math.abs(k-h)==1)p.put(x-j,y-drop-h,z,GOLD);
            }
            last=z;dy=drop;
        }
    }

    static void shrouds(Stonework p,int x,int y,int z,int top,int stride){
        for(int k:SIDES){
            int old=-1;
            int start=Math.min(y+1,top-1);
            for(int i=start;i<=top;i++){
                double v=1-(i-start)/(double)(top-start);
                int a=round(v*stride),b=round(v*z)*k;
                for(int j:SIDES){
                    int u=x+j*a;
                    if(i!=start)p.rib(old*j+x,i-1,k*round((v+1.0/(top-start))*z),u,i,b,LINE);
                    p.put(u,i,b,LINE);
                    if(i==start){
                        p.post(u,y,b,i+1,OAK);
                        p.put(u,i+2,b,BRASS);
                    }
                }
                if((i-start)%3==0 || i==top-1)p.across(x-a,i,b,x+a,ROPE);
                old=a;
            }
        }
    }

    static void stay(Stonework p,int x,int y,int a,int b){
        p.rib(x,y,0,(x+a)/2,(y+b)/2-2,0,LINE);
        p.rib((x+a)/2,(y+b)/2-2,0,a,b,0,LINE);
    }

    private static int belly(int x,int w,int h,int a,int b,double set){
        double s=Math.sin(Math.PI*b/h),across=a/(double)w;
        return x+round(set*a)+2+round(Math.min(6,w*.38)*s*(1-.46*across*across));
    }

    static void square(Stonework p,int x,int floor,int top,int w,double set,Dye ink){
        int h=top-floor;
        for(int z=-w;z<=w;z++){
            double u=Math.abs(z)/(double)w;
            int foot=round((1-u*u)*Math.min(h*.17,3));
            int last=0;
            for(int j=foot;j<=h;j++){
                int y=floor+j;
                int width=w-round(1.35*Math.sin(Math.PI*j/h)+1.12*(1-j/(double)h));
                if(Math.abs(z)>width){last=0;continue;}
                int dx=belly(x,w,h,z,j,set);
                Block b=ink.pick(z,j,w,h);
                if(Math.abs(z)==width || j==foot)b=j==foot?BRASS:OAK;
                if(last!=0 && dx!=last)p.across(Math.min(last,dx),y,z,Math.max(last,dx),b);
                if(z>-width){
                    int before=belly(x,w,h,z-1,j,set);
                    if(before!=dx)p.across(Math.min(before,dx),y,z,Math.max(before,dx),b);
                }
                p.put(dx,y,z,b);
                last=dx;
            }
        }
        int l=w+2;
        for(int j=0;j<=1;j++)p.rib(x+2-round(set*l),top+j,-l,x+2+round(set*l),top+j,l,j==0?MAST:OAK);
        p.across(x,top,0,x+2,MAST);
        for(int s:SIDES){
            int a=x+2+round(set*l)*s,z=s*l;
            p.put(a,top+1,z,GOLD);
            p.rib(a,top+1,z,x,top+Math.min(8,h/2),0,LINE);
            p.rib(a,top,z,x+2+round(set*s*(w-1)),floor,s*(w-1),ROPE);
        }
    }

    static Block seam(int x,int y,int h,Block cloth,Block panel){
        return y>=h-1?BRASS:Math.floorMod(x,6)==0 || y==3?panel:cloth;
    }

    static Block sun(int x,int y,int r,Block field){
        int a=Math.abs(x),b=Math.abs(y);
        if(x*x+y*y<=r*r)return a+b<r?LIT:GOLD;
        if(a==0 && b<=r*3+1 || b==0 && a<=r*3)return GOLD;
        if(a==b && a<=r*2+1)return GOLD;
        if(a+b<=r+2 || Math.min(a,b)==1 && a+b<r+4)return BRASS;
        return field;
    }
}
