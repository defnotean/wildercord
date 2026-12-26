package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The massive stone boring machine over the Iron school. The edges of
 * the flights spiral round the tapered body. Each wheel meshes with
 * another wheel or shares an axle with the mill wall. */
final class BoringMill {
    private static final Block TOOTH=CUT_COPPER.waxed().unaffected();
    private static final Block SHADOW=POLISHED_BLACKSTONE;
    private static final Block BURN=SHROOMLIGHT;
    private static final Block CORE=POLISHED_BASALT;
    private BoringMill(){}

    static void machinery(Stonework p){
        wheel(p,-39,85,12,20,8,.08);
        wheel(p,-46,51,6,12,6,.4);
        wheel(p,-55,68,4,7,5,.5);
        wheel(p,41,76,15,15,7,0);
        wheel(p,49,52,12,9,6,.2);
        wheel(p,41,39,9,6,5,.22);
        for(int s:SIDES){
            int x=24*s;
            p.box(x-4,82,-1,x+4,103,7,DEEPSLATE_BRICKS);
            p.frame(x-5,101,-2,x+5,8,BRASS);
            p.frame(x-5,103,-2,x+5,8,TOOTH);
            p.box(x-2,101,1,x+2,107,5,CORE);
            p.put(x,108,3,BURN);
            chain(p,21*s,96,0,s*20,34,-2,1,SHADOW,TOOTH);
            chain(p,22*s,87,6,s*6,69,7,7,CORE,BRASS);
        }
        arch(p,0,31,-1,24,47,63,8,CORE,DEEPSLATE_TILES,BRASS);
        p.box(-24,97,0,24,102,7,SLATE);
        for(int x=-23;x<=23;x++){
            p.put(x,101,-1,BRASS);
            if(x%5==0){
                p.post(x,97,-1,103,CORE);
                p.put(x,99,-2,AMBER);
            }
        }
        // High piston housing and the shank of the auger.
        for(int y=86;y<=116;y++){
            int r=y==116?6:y>=104?8:y>=98?10:y<95?10:7;
            if(y==103 || y==107 || y==94 || y==86)r+=2;
            Block b=y%4==2?BRASS:SLATE;
            course(p,0,y,1,r,r-3,b,b);
        }
        for(int j=0;j<10;j++){
            double a=j*Math.PI/5;
            int x=(int)Math.round(Math.sin(a)*8),z=1+(int)Math.round(Math.cos(a)*8);
            p.post(x,89,z,114,j%2==0?CORE:BRASS);
            p.put(x,111,z,BURN);
        }
        p.box(-2,116,-1,2,119,3,BRASS);
        for(int y=38;y<89;y++){
            int r=1+(y-38)/4;
            int z=1;
            course(p,0,y,z,r,Math.max(0,r-4),CORE,y%11==0?BRASS:POLISHED_DEEPSLATE);
            for(int a=0;a<360;a++){
                double turn=(a+360-(y-38)*25%360)%360;
                if(turn>90)continue;
                double t=Math.toRadians(a);
                int thickness=y<52?2:4;
                for(int d=0;d<=thickness;d++){
                    int x=(int)Math.round((r+d)*Math.cos(t));
                    int u=z+(int)Math.round((r+d)*Math.sin(t));
                    Block b=turn<14?BURN:turn<34?AMBER:turn>74?SHADOW:d==thickness?TOOTH:BRASS;
                    p.put(x,y,u,b);
                }
            }
        }
        for(int y=85;y<=89;y++)course(p,0,y,1,15,9,BRASS,y==88?AMBER:y<87?SHADOW:TOOTH);
        spike(p,0,36,1,0,3,0,1,BRASS,TOOTH,AMBER);
        p.put(0,35,1,BURN);
    }

    static void wheel(Stonework p,int x,int y,int z,int r,int spokes,double phase){
        int hub=r/4;
        p.along(x,y,z,z+18,CORE);
        for(int i=-1;i<=1;i++)p.box(x-1,y+i,z+3,x+1,y+i,z+18,DEEPSLATE_BRICKS);
        bezel(p,x,y,z,r,r-r/6-1,2,BRASS,TOOTH);
        for(int i=0;i<spokes;i++){
            double a=phase+i*2*Math.PI/spokes;
            double c=Math.cos(a),s=Math.sin(a);
            for(int d=0;d<r;d++)for(int j=-1;j<=1;j++){
                int u=x+(int)Math.round(c*d-s*j),v=y+(int)Math.round(s*d+c*j);
                p.along(u,v,z-1,z+1,j==0?TOOTH:BRASS);
            }
        }
        int teeth=r+r%2;
        for(int i=0;i<teeth;i++){
            double a=phase+i*2*Math.PI/teeth;
            double c=Math.cos(a),s=Math.sin(a);
            for(int d=r;d<=r+Math.max(2,r/6);d++)for(int j=-1;j<=1;j++){
                int u=x+(int)Math.round(c*d-s*j),v=y+(int)Math.round(s*d+c*j);
                p.along(u,v,z-2,z+2,d==r?TOOTH:BRASS);
            }
        }
        bezel(p,x,y,z,hub+1,0,3,BRASS,TOOTH);
        bezel(p,x,y,z-3,hub,0,2,SHADOW,AMBER);
        p.put(x,y,z-6,BURN);
    }

    static void steam(Stonework p,int x,int y,int z,int n){
        for(int i=0;i<=n;i+=2){
            int d=1+i/5;
            int a=x+i/2,v=z+i/3;
            for(int u=-d;u<=d;u++)for(int b=-d;b<=d;b++)for(int h=-d;h<=d;h++){
                int q=u*u+h*h+b*b;
                if(q>d*d || grain(u+a,h+y,b+v)<i*4)continue;
                Block cloud=q<d*d/3 && i<9?WOOL.lightGray():STAINED_GLASS.white();
                p.put(u+a,h+y+i,b+v,cloud);
            }
        }
    }
}
