package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Copper casings, gilt meridians and the intersecting brass armillae
 * of the Grand Library. In both figures the equator is a real opening. */
final class CelestialArts {
    private CelestialArts(){}

    static void dome(Stonework p,int x,int y,int z,int r,int height,int ribs,Block tile,Block metal){
        for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            double d=Math.hypot(dx,dz);
            if(d>r+.35)continue;
            double a=Math.atan2(dz,dx);
            double turns=a*ribs/(Math.PI*2);
            double delta=Math.abs(turns-Math.rint(turns))*Math.PI*2*d/ribs;
            int top=skin(d,r,height);
            int foot=skin(d+.95,r,height);
            boolean rib=delta<.51;
            boolean eye=top>height*.26 && top<height*.81 && delta<1.65 && r>9;
            Block casing=rib?metal:eye?WATERGLASS:top==0?DARK:tile;
            p.post(x+dx,y+foot,z+dz,y+top,casing);
            if(rib){
                p.put(x+dx,y+top+1,z+dz,metal);
                if(foot>0)p.put(x+dx,y+foot-1,z+dz,(top%5==0)?LIT:BRASS);
            }
            if(d<r-1 && d>r-2)p.put(x+dx,y,z+dz,BRASS);
        }
        if(r>=9){
            base(p,x,y+height+1,z,3,3,2,BOND);
            for(int s:SIDES)for(int t:SIDES){
                p.post(x+2*s,y+height+2,z+t,y+height+5,QUARTZ_PILLAR);
                p.post(x+s,y+height+2,z+t*2,y+height+5,QUARTZ_PILLAR);
            }
            p.post(x,y+height+2,z,y+height+5,LIT);
            needle(p,x,y+height+6,z,3,8,TEAL,GOLD);
        }else mast(p,x,y+height+1,z,4,false);
    }

    private static int skin(double d,int r,int h){
        return (int)Math.round(h*Math.sqrt(Math.max(0,1-d*d/(double)(r*r))));
    }

    /** Rotate in the vertical plane, then tip the plane in depth. */
    static void hoop(Stonework p,int x,int y,int z,double r,double lean,double turn,Block b,boolean marks){
        int n=12*Math.max(4,(int)r);
        int lx=0,ly=0,lz=0;
        for(int k=0;k<=n;k++){
            double a=2*Math.PI*k/n;
            double u=r*Math.cos(a),v=r*Math.sin(a);
            double hh=v*Math.cos(lean),depth=v*Math.sin(lean);
            int dx=(int)Math.round(u*Math.cos(turn)-hh*Math.sin(turn));
            int dy=(int)Math.round(u*Math.sin(turn)+hh*Math.cos(turn));
            int dz=(int)Math.round(depth);
            if(k>0)p.rib(x+lx,y+ly,z+lz,x+dx,y+dy,z+dz,b);
            if(marks && k%(n/12)==0){
                p.put(x+dx,y+dy,z+dz,LIT);
                p.put(x+dx,y+dy+1,z+dz,BRASS);
            }
            lx=dx;ly=dy;lz=dz;
        }
    }

    static void armillary(Stonework a,int x,int y,int z){
        Stonework p=a.facade(x,y,z,SOUTH);
        for(int i=0;i<4;i++)base(p,0,i,0,6-i,6-i,3-i/2,i==1?GOLD:i==2?PALE:LOW);
        shaft(p,0,4,0,6,true);
        base(p,0,10,0,4,4,2,GOLD);
        int axis=22;
        for(int j:SIDES){
            p.rib(4*j,10,0,10*j,16,0,BRASS);
            p.post(10*j,16,0,axis,BRASS);
            p.post(11*j,18,0,axis,GOLD);
            p.put(11*j,axis+1,0,LIT);
            p.rib(0,axis,0,j*5,axis+j*13,-3*j,GOLD);
            p.put(j*5,axis+j*13,-3*j,LIT);
        }
        for(int j=0;j<2;j++){
            hoop(p,0,axis,0,10+j,.16,.0,j==0?GOLD:BRASS,j==1);
            hoop(p,0,axis,0,11+j,1.32,-.36,j==0?BRASS:GOLD,j==1);
            hoop(p,0,axis,0,8+j,1.04,1.15,GOLD,false);
        }
        hoop(p,0,axis,0,6,1.5,.49,WHITE,false);
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++)for(int k=-3;k<=3;k++){
            double dist=i*i+j*j+k*k;
            if(dist<=10)p.put(i,axis+j,k,j==0?GOLD:dist<9?LIT:HONEY);
        }
        for(int i:new int[]{-2,0,2}){
            p.put(i,1,6,CHISELED_QUARTZ_BLOCK);
            p.put(i,2,6,LANTERN);
        }
    }
}
