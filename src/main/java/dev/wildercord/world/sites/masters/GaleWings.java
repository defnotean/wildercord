package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The torii is a perch. Every primary has its own hooked tip, ventral
 * ridge and contrasting pair of vanes. The smaller coverts sit in front. */
final class GaleWings {
    private GaleWings(){}
    private static final Block MILK=SMOOTH_QUARTZ;
    private static final Block VANE=POLISHED_DIORITE;
    private static final Block INK=DYED_TERRACOTTA.blue();
    private static final Block GREY=DYED_TERRACOTTA.cyan();

    static void fly(Stonework p){
        for(int s:SIDES){
            int[][] feathers={
                // outer x, y, z, root x, root y, bow
                {38,117,1,24,58,-6},{46,114,0,24,57,-5},
                {52,108,-2,24,56,-6},{58,101,-4,24,55,-5},
                {62,93,-5,23,54,-6},{63,84,-5,23,52,-6},
                {63,74,-5,23,51,-5},{62,64,-4,22,50,-4},
                {59,53,-3,22,48,-2},{54,44,-2,22,47,-1},
                {47,35,0,22,45,1},{40,30,2,21,45,1}
            };
            for(int i=0;i<feathers.length;i++){
                int[] f=feathers[i];
                feather(p,s,f[3],f[4],2,f[0],f[1],f[2],f[5],4,i%3!=1);
            }
            for(int i=0;i<8;i++){
                double a=1.27-i*.26;
                int u=22+(int)Math.round(26*Math.cos(a));
                int h=52+(int)Math.round(32*Math.sin(a));
                feather(p,s,19,45,-2,u,h,-8,-3,3,i%2==0);
            }
        }
        eagle(p);
    }

    private static void feather(Stonework p,int s,int x,int y,int z,int ex,int ey,int ez,int curve,int r,boolean light){
        double dx=ex-x,dy=ey-y,n=Math.hypot(dx,dy);
        for(int i=0;i<=(int)Math.ceil(n*2);i++){
            double t=Math.min(1,i/(n*2)),arc=t*(1-t)*4;
            int w=(int)Math.round(r*Math.pow(Math.min(1,(1-t)*1.9),.72));
            double cx=x+dx*t-curve*arc*dy/n,cy=y+dy*t+curve*arc*dx/n;
            int cz=(int)Math.round(z+(ez-z)*t+2*arc);
            for(int j=-w;j<=w;j++){
                int a=s*(int)Math.round(cx-j*dy/n);
                int b=(int)Math.round(cy+j*dx/n);
                Block hue=j==0?light?MILK:VANE:j==w?WHITE:j==-w?SLATE:
                    j<0?light?VANE:INK:light?CALCITE:GREY;
                int thick=(w-Math.abs(j)+1)/2;
                p.along(a,b,cz-thick,cz+thick,hue);
                if(j==0 && w>=2)p.put(a,b,cz-thick-1,light?MILK:DARK_PRISMARINE);
            }
        }
    }

    /** The head turns into the wind. The crest trails to the left. */
    private static void eagle(Stonework p){
        for(int y=0;y<22;y++){
            int w=10-y/4;
            int x=y/3-4;
            for(int u=-w;u<=w;u++){
                int d=Math.max(0,w-Math.abs(u)/2-u*u/21);
                p.along(x+u,81+y,0-d,d,y<8?INK:Math.floorMod(u+y/3,4)==0?VANE:WHITE);
                if(y<11 && u%3==0)p.put(x+u,81+y,-d-1,CALCITE);
            }
        }
        for(int j=0;j<5;j++)spike(p,-2,92+j*2,0,-14-j*2,9-j,2,3,VANE,MILK,WHITE);
        for(int y=-7;y<=7;y++){
            for(int z=-7;z<=7;z++){
                int r=(int)Math.floor(Math.sqrt(64-y*y-z*z)*1.55);
                if(y*y+z*z>64)continue;
                p.across(4-r,102+y,z,4+r,y< -3?VANE:y<0?CALCITE:MILK);
            }
        }
        for(int s:SIDES){
            p.box(5,101,7*s,12,103,7*s,NIGHT);
            p.across(7,102,s*8,10,AMBER);
            p.put(9,102,s*8,GLOW);
            p.rib(0,106,7*s,13,103,7*s,MILK);
            p.rib(0,107,6*s,13,104,6*s,MILK);
        }
        for(int i=0;i<=9;i++){
            int h=103-i*i/11,w=4-i/2;
            p.box(13+i,h-3,-w,13+i,h,w,i==9?NIGHT:BRASS);
            p.along(13+i,h,-w,w,AMBER);
        }
        p.post(22,92,0,97,NIGHT);
    }

    /** A carved guardian at either foot of the gate, one calling and one
     * silent. Their forefeet are braced against the edge of the plinth. */
    static void lion(Stonework court,int s){
        var p=court.at(s*17,0,-32,NORTH);
        p.box(-5,-4,-6,5,0,6,STONE_BRICKS);
        for(int y:new int[]{-3,-1,1})p.box(-6,y,-7,6,y,7,y==-1?BRASS:CHISELED_STONE_BRICKS);
        p.panel(-4,0,-7,new Block[]{DARK_PRISMARINE,VERDIGRIS,AMBER},
            "001121100","112101211","010121010");
        p.box(-3,2,-1,3,10,5,VANE);
        p.box(-3,8,-3,3,13,1,WHITE);
        for(int a:SIDES){
            p.box(a<0?-4:3,3,0,a<0?-3:4,7,5,CALCITE);
            p.box(a<0?-3:2,3,-5,a<0?-2:3,9,-3,MILK);
            p.box(a<0?-4:1,2,-6,a<0?-1:4,3,-3,WHITE);
            for(int i=1;i<=4;i++)p.stair(i*a,2,-7,QUARTZ_STAIRS,NORTH);
            p.rib(4*a,5,1,4*a,10,-1,BRASS);
            p.box(a<0?-4:2,10,-5,a<0?-2:4,15,-2,WHITE);
            p.box(a<0?-4:3,15,-3,a<0?-3:4,17,-2,CALCITE);
            p.post(a*4,16,-3,18,VANE);
            p.put(a*4,17,-4,BRASS);
            p.rib(a*3,16,-2,a*5,19,-1,WHITE);
            for(int j=0;j<4;j++){
                int y=9+j*2;
                p.box(a<0?-5:4,y,-3,a<0?-4:5,y+1,1,CALCITE);
                p.put(5*a,y,-4,VANE);
            }
        }
        p.box(-2,11,-6,2,16,-3,MILK);
        p.panel(-4,17,-6,new Block[]{VANE,WHITE,DARK_PRISMARINE,GLOW,NIGHT},
            " 0111110 ","110010011","144101441","043414340"," 1011101 ","  11111  ");
        p.box(-2,12,-7,2,13,-6,CALCITE);
        p.panel(-2,13,-8,new Block[]{NIGHT,VANE,CALCITE},"10001","02020");
        p.box(-2,10,-7,2,11,-6,s<0?NIGHT:VANE);
        p.box(-2,9,-7,2,9,-5,MILK);
        p.put(0,10,-7,s<0?RED:MILK);
        for(int a:SIDES){
            p.rib(1*a,15,-7,4*a,17,-7,WHITE);
            p.put(3*a,14,-7,GLOW);
            p.put(2*a,14,-7,NIGHT);
            p.put(4*a,14,-7,NIGHT);
            p.put(2*a,11,-8,WHITE);
            if(s<0)p.put(2*a,10,-8,WHITE);
            p.rib(3*a,13,-7,4*a,11,-6,VANE);
            p.rib(5*a,14,-4,6*a,16,-2,VANE);
            p.rib(5*a,11,-4,6*a,9,-1,WHITE);
            for(int j=0;j<3;j++){
                p.stair(a*(j+1),3,-6,QUARTZ_STAIRS,NORTH);
                p.put(a*(j+1),2,-7,POLISHED_DIORITE);
            }
        }
        p.across(-3,8,-4,3,BRASS);
        p.put(0,7,-4,AMBER);
        p.rib(0,5,5,4*s,10,6,VANE);
        p.rib(4*s,10,6,3*s,14,4,MILK);
    }
}
