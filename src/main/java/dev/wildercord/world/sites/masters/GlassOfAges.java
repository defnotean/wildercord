package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** Bronze works of the desert clock. Sand is cut from luminous stone
 * in two volumes inside a thin glass shell. Nothing falls on chunk load. */
final class GlassOfAges {
    static final Block GOLD=GOLD_BLOCK;
    static final Block SKIN=STAINED_GLASS.white();
    static final Block DARK=POLISHED_BLACKSTONE;
    static final Block TEAL=DARK_PRISMARINE;

    private GlassOfAges(){}

    static void raise(Stonework p){
        for(int j=-34;j<=34;j++){
            int y=68+j;
            int h=Math.abs(j);
            int r=(int)Math.round(3+15*Math.sin(Math.pow(h/34.0,1.37)*Math.PI*.64));
            // At the bottom the curve returns to the lip of the socket.
            if(h>29)r-=h-29;
            int fill=j>0?(h<=16?r-2:0):Math.max(1,h-17);
            int floor=j>16?0:Math.max(1,Math.min(r-1,fill));
            course(p,0,y,0,r,r,SKIN,GLASS);
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                double d=Math.hypot(x,z);
                int n=grain(x,y,z);
                if(Math.abs(d-r)<.72){
                    if(d>r-.52){
                        Block b=(Math.abs(x-z)%18<2 || Math.abs(x+z)%19==0)?SKIN:GLASS;
                        p.put(x,y,z,b);
                    }
                }else if(d<floor){
                    Block sand=n<15?AMBER:n<70?GLOW:GOLD;
                    if(d<1 || h<7 || h==16 && j>0)sand=GLOW;
                    p.put(x,y,z,sand);
                }else if(j< -5 && j>=-22 && r-d>2 && n==1 && Math.abs(x)<3 && Math.abs(z)<3){
                    p.put(x,y,z,GLOW);
                }
            }
        }
        for(int y:new int[]{31,105}){
            int s=y==31?1:-1;
            for(int j=0;j<7;j++){
                int r=j<2?24:23-j;
                course(p,0,y+s*j,0,r,Math.max(0,r-6),j%2==0?BRASS:DARK,j%3==0?GOLD:AMBER);
            }
            course(p,0,y,0,22,0,BRASS,GOLD);
        }
        for(int s:SIDES)for(int v:SIDES){
            int x=s*20,z=v*13;
            pier(p,x,25,z,2,109,SLATE,DARK,BRASS);
            for(int k=0;k<5;k++){
                int y=31+k*18;
                p.frame(x-3,y,z-3,x+3,z+3,GOLD);
                p.frame(x-3,y+1,z-3,x+3,z+3,BRASS);
                p.put(x,y,z-3,GLOW);
            }
            p.post(x,32,z+3*v,104,BRASS);
            spike(p,x,106,z,0,11,0,2,BRASS,GOLD,GLOW);
        }
        // One band of the orrery runs behind the hourglass, the other
        // returns on the near side at a different angle.
        for(int s:SIDES)for(int i=0;i<360;i++){
            double a=Math.toRadians(i);
            int x=(int)Math.round(40*Math.cos(a));
            int z=(int)Math.round(24*Math.sin(a));
            int y=66+s*(int)Math.round(x*.72)+z/4;
            if(z<0 && Math.abs(x)<21)continue;
            if(z<0 && Math.abs(x)<24)z=-15;
            p.box(x-1,y-1,z-1,x+1,y+2,z+1,BRASS);
            p.along(x,y,z-2,z+2,i%14==0?GLOW:GOLD);
            if(i%9==0)p.put(x,y+3,z,AMBER);
        }
        clock(p,0,105,-23,10,9);
        spike(p,0,108,0,0,16,0,3,TEAL,BRASS,GLOW);
    }

    static void clock(Stonework p,int x,int y,int z,int r,int hour){
        bezel(p,x,y,z,r,0,2,DARK,GOLD);
        bezel(p,x,y,z-2,r-1,r-2,1,AMBER,BRASS);
        bezel(p,x,y,z-3,r-4,r-4,1,BRASS,BRASS);
        for(int k=0;k<12;k++){
            double a=k*Math.PI/6;
            int u=x+(int)Math.round((r-2)*Math.sin(a)),v=y+(int)Math.round((r-2)*Math.cos(a));
            p.rib(x+(int)Math.round(Math.sin(a)*(r-6)),y+(int)Math.round(Math.cos(a)*(r-6)),z-4,u,v,z-4,AMBER);
            p.put(u,v,z-5,k%3==0?GLOW:GOLD);
        }
        for(int k:new int[]{hour,2}){
            double a=k*Math.PI/6;
            int n=k==hour?r/2:r-3;
            p.rib(x,y,z-5,x+(int)Math.round(Math.sin(a)*n),y+(int)Math.round(Math.cos(a)*n),z-5,GLOW);
        }
        globe(p,x,y,z-5,2,BRASS,AMBER,GOLD);
        p.put(x,y,z-7,GLOW);
    }

    static void dome(Stonework p,int x,int y,int z,int r){
        for(int j=0;j<r;j++){
            int w=Math.max(1,(int)Math.round(Math.sqrt(r*r-j*j)));
            course(p,x,y+j,z,w,Math.max(0,w-2),TEAL,j==0?BRASS:VERDIGRIS);
            for(int i=0;i<8;i++){
                double t=Math.PI*i/4;
                p.put(x+(int)Math.round(w*Math.cos(t)),y+j,z+(int)Math.round(w*Math.sin(t)),TEAL);
            }
        }
        p.box(x-1,y+r-1,z-1,x+1,y+r,z+1,BRASS);
        p.post(x,y+r,z,y+r+5,GOLD);
        p.put(x,y+r+3,z,GLOW);
    }
}
