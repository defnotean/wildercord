package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The gravity well is a solid, inclined lens with broken orbital bands.
 * Fragments below turn from plumb to radial as they approach the eye. */
final class BlackTide {
    private static final Block BLACK=CONCRETE.black();
    private static final Block MAGENTA=CONCRETE.magenta();
    private static final Block FLICKER=PEARLESCENT_FROGLIGHT;
    private static final Block IRIS=STAINED_GLASS.magenta();
    private static final Block ASH=POLISHED_BLACKSTONE;
    private BlackTide(){}

    static void eye(Stonework p){
        // Negative depth is towards the stair. The near edge tilts up,
        // keeping the dark core visible from a player's eye height.
        for(int u=-54;u<=54;u++)for(int v=-36;v<=36;v++){
            double a=Math.atan2(v*1.48,u);
            double d=Math.hypot(u,v*1.48);
            int y=97+(int)Math.round(u*.20-v*.45);
            int f=grain(u,0,v);
            double roll=d+1.4*Math.sin(a*3+d*.21)+Math.sin(a*7-d*.32);
            if(roll>=52 || d>32 && roll>43 && f<42)continue;
            int r=Math.max(0,(int)Math.round(4-d/8));
            if(d<=25){
                p.post(u,y-r-2,6+v,y+r+1,BLACK);
            }else{
                int strip=Math.floorMod((int)Math.round(roll+a*3.8),10);
                Block edge=d<26.5?FLICKER:d<29?MAGENTA:strip<2?IRIS:
                        strip==3?FLICKER:strip<6?DYED_TERRACOTTA.purple():strip<9?MAGENTA:AMETHYST_BLOCK;
                int h=y+(int)Math.round(2*Math.sin(a*5+roll*.34));
                p.post(u,h-1,6+v,h+1,edge);
                if(f<8 && d>37)p.post(u,h-2-f%4,6+v,h-2,IRIS);
            }
        }
        for(int i=0;i<4;i++){
            int lastX=0,lastY=0,lastZ=0;
            for(int j=0;j<265;j++){
                double a=(j/132.0+i*.38)*Math.PI;
                int x=(int)Math.round((53+i*3)*Math.cos(a));
                int z=(int)Math.round((35+3*i)*Math.sin(a));
                int y=96+(int)Math.round(x*.20-z*.45+3*Math.sin(i+a*3));
                if(j!=0 && j%(53+i*9)<36)
                    p.rib(lastX,lastY,lastZ,x,y,z+6,i%2==0?IRIS:DYED_TERRACOTTA.purple());
                lastX=x;lastY=y;lastZ=z+6;
            }
        }
        for(int s:SIDES)for(int j=0;j<17;j++){
            int n=grain(s,j,17);
            int x=s*(20+n%40),z=grain(19,s,j)%57-43;
            int y=65+grain(6,j,s)%29;
            int size=j%3==0?3:1;
            globe(p,x,y,z,size,ASH,NIGHT,DYED_TERRACOTTA.purple());
            spike(p,x,y,z,-s*size,5+n%6,1,size,NIGHT,ASH,MAGENTA);
            p.put(x,y-size-1,z,IRIS);
        }
        for(int s:SIDES){
            for(int i=0;i<2;i++){
                int x=s*(40+i*8),z=-22-i*14,y=57+17*i;
                var fragment=p.at(x,y,z,NORTH);
                arch(fragment,0,0,0,11,7,12,3,ASH,NIGHT,DYED_TERRACOTTA.purple());
                fragment.box(-11,0,0,-10,3,2,AIR);
                fragment.box(7,0,-1,14,10,3,AIR);
                for(int k=-9;k<=9;k+=5){
                    fragment.post(k,10-k%4,0,12,IRON_BARS);
                    fragment.put(k,9-k%4,0,MAGENTA);
                }
                spike(fragment,1,14,0,-s*5,10,1,2,NIGHT,ASH,IRIS);
            }
        }
    }

    static void thorns(Stonework p){
        int z=-18;
        for(int i=-10;i<=10;i++){
            double a=i*Math.PI/25;
            int x=(int)Math.round(23*Math.sin(a)),y=12+(int)Math.round(25*Math.cos(a));
            int h=i%2==0?16:9;
            int dx=(int)Math.round(Math.sin(a)*h),dy=(int)Math.round(Math.cos(a)*h);
            sweep(p,NIGHT,BLACK,ASH,new int[]{x,y,z,3},new int[]{x+dx,y+dy,z-4,1});
            p.rib(x,y,z-3,x+dx,y+dy,z-6,MAGENTA);
            p.put(x+dx,y+dy,z-6,FLICKER);
            if(i%2==0) {
                p.post(x,y-h/3,z-2,y+2,IRON_BARS);
                p.put(x,y-h/3-1,z-2,FLICKER);
            }
        }
        for(int s:SIDES)for(int i=0;i<4;i++){
            int x=s*(13+i*3);
            spike(p,x,1,-17-i*4,6*s,13+i*5,4,3,NIGHT,ASH,MAGENTA);
        }
    }
}
