package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A phoenix in the act of taking flight. Feathers have separate leading
 * edges, hot cores, dark vanes and tapered points. The shoulders curve
 * towards the player and the wingtips recede into the smoke. */
final class ForgePhoenix {
    private ForgePhoenix(){}
    private static final Block COAL=BLACKSTONE;
    private static final Block HOT=SHROOMLIGHT;
    private static final Block GOLD=CUT_COPPER.waxed().unaffected();
    private static final Block REDSTONE=DYED_TERRACOTTA.red();

    // Root x/y/z, point x/y/z, arch, maximum half-width, twist.
    private static final int[][] WINGS={
        {23,86,2, 39,110, 9, 3,3,-3},
        {25,85,2, 52,112, 6, 6,4, 2},
        {29,84,2, 61,109, 7, 4,4,-2},
        {31,83,2, 64,100, 4, 4,4, 1},
        {32,82,2, 64, 91, 2, 2,4, 2},
        {30,81,1, 62, 80, 0,-1,4,-1},
        {27,78,0, 55, 70,-2,-1,4, 1},
        {24,77,0, 47, 62,-4,-2,4, 1},
        {20,76,0, 37, 58,-5,-2,3,-2},
        {16,73,1, 27, 57,-6,-1,3,-1},
        {10,70,1, 18, 55,-7,-2,3, 1}
    };

    static void build(Stonework p){
        for(int s:SIDES){
            for(int[] wing:WINGS)feather(p,s,wing);
            for(int i=0;i<=31;i++){
                double u=i/31.0;
                int x=5+i;
                int y=(int)Math.round(72+22*Math.sin(u*Math.PI*.56));
                int z=(int)Math.round(2-5*Math.sin(u*Math.PI));
                int w=(int)Math.round(5+2*Math.sin(u*Math.PI));
                for(int j=-w;j<=w;j++){
                    int front=z-3+Math.abs(j)/3;
                    p.along(x*s,y+j,front,z+3,COAL);
                    Block b=j==w?NIGHT:j==w-2?SCALE:j==-w || j==0?MAGMA_BLOCK:
                        (i-j+40)%6==0?REDSTONE:POLISHED_BLACKSTONE;
                    p.put(x*s,y+j,front,b);
                    if(Math.abs(j)<3 && i%7<2)p.put(x*s,y+j,front-1,SCALE);
                    if(j==-w+1 && i%5!=0)p.put(x*s,y+j,front,HOT);
                }
            }
        }
        breast(p);
        head(p);
    }

    private static void feather(Stonework p,int side,int[] a){
        int dx=a[3]-a[0],dy=a[4]-a[1];
        int n=Math.max(dx,Math.abs(dy));
        double len=Math.hypot(dx,dy);
        for(int i=0;i<=n*2;i++){
            double t=i/(2.0*n),bend=Math.sin(Math.PI*t);
            int x=a[0]+(int)Math.round(dx*t);
            int y=a[1]+(int)Math.round(dy*t+a[6]*bend);
            int z=a[2]+(int)Math.round((a[5]-a[2])*t+a[8]*bend);
            int width=(int)Math.round(a[7]*Math.pow(1-t,.76)+bend);
            for(int j=-width;j<=width;j++){
                int u=(int)Math.round(x-j*dy/len);
                if(u>64 || u<0)continue;
                int v=(int)Math.round(y+j*dx/len);
                int tilt=j/2;
                Block b=j==width?NIGHT:j==-width?COAL:j>1?REDSTONE:SCALE;
                if(j==0 && t<.89)b=t<.65?GLOW:HOT;
                if(width<=1)b=COAL;
                p.along(side*u,v,z+tilt-1,z+tilt+1,b);
                if(j>0 && width>2)p.put(side*u,v,z+tilt-2,COAL);
                if(j==-1 && t<.62)p.put(side*u,v,z+tilt-2,HOT);
            }
        }
    }

    private static void breast(Stonework p){
        for(int y=51;y<=91;y++){
            double u=(y-72)/21.0;
            int rx=(int)Math.round(11-7*u*u);
            int rz=(int)Math.round(7-3*u*u);
            int z=(int)Math.round(-4*u);
            for(int x=-rx;x<=rx;x++){
                int a=Math.abs(x);
                int d=(int)Math.round(rz*Math.sqrt(Math.max(0,1.0-x*x/(double)(rx*rx))));
                int front=z-d;
                p.along(x,y,front,z+d,COAL);
                int row=Math.floorMod(y-a,9);
                Block b=row==0?NETHER_BRICKS:row<3?SCALE:COAL;
                if(a==0 || a==y-72 && a<7 || a==y-65 && a<5)b=HOT;
                if(y<56 || y>85)b=COAL;
                p.put(x,y,front,b);
                if(a>2 && a<rx-1 && row==3)p.put(x,y,front-1,NIGHT);
                if(a>0 && y<80 && (a==rx-1 || row<2))p.put(x,y,z+d,row==0?HOT:SCALE);
            }
        }
        for(int s:SIDES)for(int i=0;i<6;i++){
            int h=70+i;
            p.rib(0,h,-9,s*(3+i),h+4+i,-6,i==0?HOT:i==1?GOLD:COAL);
            p.rib(s*5,58,-4,s*7,63,-8,BRASS);
        }
        p.panel(-3,78,-9,new Block[]{COAL,GOLD,HOT,MAGMA_BLOCK},
            "   1   ","  131  "," 13231 ","1322231"," 13231 ","  131  ","   1   ");
    }

    private static void head(Stonework p){
        // The neck leans forward. The far side of the beak is open too.
        for(int y=83;y<=101;y++){
            double t=(y-83)/18.0;
            int cx=(int)Math.round(-3*Math.sin(Math.PI*t)+4*t);
            int cz=-4-(int)Math.round(5*t);
            int r=(int)Math.round(4+4*t*t);
            for(int j=-r;j<=r;j++){
                int d=(int)Math.round(5*Math.sqrt(1-j*j/(double)(r*r)))+1;
                p.along(cx+j,y,cz-d,cz+d,NIGHT);
                p.put(cx+j,y,cz-d,j<=-r+1?SCALE:j==r-1?REDSTONE:COAL);
                if(j==-r+2 && y%5<4)p.put(cx+j,y,cz-d,MAGMA_BLOCK);
            }
        }
        for(int i=0;i<4;i++){
            int r=7-i;
            p.box(4-r,102+i,-13+i,4+r,102+i,-5-i,COAL);
        }
        // The long, hooked upper mandible and the lower bill are
        // separated by a dark wedge of open sky.
        for(int i=0;i<=9;i++){
            double t=i/9.0;
            int x=9+i;
            int y=102-(int)Math.round(5*t*t);
            int d=3-i/3;
            p.box(x,y-2,-9-d,x,y,-9+d,i>5?GOLD:BRASS);
            p.along(x,y-1,-10-d,-8+d,i>7?AMBER:HOT);
            if(i<7)p.along(x,95+i/5,-11,-7,i<5?SCALE:BRASS);
            if(i<4)p.post(x,95,-9,100,SCALE);
        }
        for(int s:SIDES){
            int z=-9+s*6;
            p.rib(0,104,z,10,101,z,SCALE);
            p.rib(5,101,z,9,100,z,AMBER);
            p.put(7,100,z,GLOW);
            p.put(8,100,z,HOT);
            p.put(8,101,z,OBSIDIAN);
            p.rib(2,103,z+s,9,102,z+s,COAL);
        }
        // Wind trails cut away from the head in five separate ribbons.
        for(int i=0;i<5;i++){
            int y=104-i*3;
            int length=i==2?19:15-i;
            for(int j=0;j<=length;j++){
                double u=(double)j/length;
                int h=y+(int)Math.round((7-3*i)*u+2*Math.sin(u*2*Math.PI));
                int z=-9+(int)Math.round(5*u);
                p.along(-j,h,z-2,z+2,j>length-3?COAL:SCALE);
                if(u<.84)p.along(-j,h+1,z-2,z+2,COAL);
                if(u<.65)p.along(-j,h-1,z-2,z+2,i==2?HOT:MAGMA_BLOCK);
            }
        }
    }
}
