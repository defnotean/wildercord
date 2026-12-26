package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** A stopped wave over the Tide court. The back sweeps all the way
 * down to the cliff. Whitecaps fork at different points on the crest. */
final class BreakingWave {
    private BreakingWave(){}
    private static final Block BLUE=DYED_TERRACOTTA.blue();
    private static final Block DEEP=CONCRETE.blue();
    private static final Block SEA=CONCRETE.cyan();
    private static final Block AQUA=PRISMARINE_BRICKS;
    private static final Block PALE=POLISHED_DIORITE;
    private static final Block FOAM=SNOW_BLOCK;
    private static final Block SHINE=SEA_LANTERN;
    private static final Block RUST=CONCRETE.red();

    static void curl(Stonework p){
        // A curling wave, repeated in depth to form ridges running
        // down the face and a dark hollow behind the lip.
        for(int sheet=0;sheet<=42;sheet++){
            double t=sheet/42.0;
            int top=116-(int)Math.round(5*Math.cos(t*3.2))+sheet%4;
            int z=37-sheet;
            int run=12-(int)Math.round(t*25);
            int tip=48-(int)Math.round(37*t)+sheet%6;
            Block hue=sheet%8==0?DARK_PRISMARINE:sheet%8==1?PRISMARINE:sheet%4==2?BLUE:SEA;
            for(int h=12;h<=top;h++){
                double v=(double)(h-12)/(top-12);
                int u=run-(int)Math.round(38*Math.sin(Math.PI*v*.92));
                int outer=(int)Math.round(-58+42*Math.pow(v,2.8))+sheet%5;
                if(v<.52)u+=(int)Math.round(70*Math.pow(1-v/.52,1.6));
                if(v>.68)u+=(int)Math.round((tip-run+8)*Math.pow((v-.68)/.32,2));
                u=Math.min(z<=13 && h<34?-15:54,u);
                if(v>.91)outer+=(int)Math.round((u-outer)*Math.pow((v-.91)/.09,1.8));
                outer=Math.min(outer,u);
                Block side=sheet%5==1?SEA:h<23?BLUE:DARK_PRISMARINE;
                if(sheet==42 || sheet==0 || u-outer<6)p.across(outer,h,z,u,hue);
                else{
                    p.across(outer,h,z,outer+2,side);
                    p.across(u-2,h,z,u,hue);
                }
                if(sheet==0){
                    // The rear is the open sea. Ripples run up from the
                    // breakwater in the opposite direction to the curl.
                    for(int x=outer;x<=u;x++){
                        double q=Math.sin(x*.17+h*.25)+.61*Math.cos(h*.31-x*.44);
                        int j=z+2+(int)(q*1.4);
                        Block b=q>1.25?CALCITE:q>.84?AQUA:q>0?SEA:q>-.6?BLUE:DARK_PRISMARINE;
                        p.along(x,h,z,j,b);
                        if(h==12){
                            p.post(x,0,j,11,BLUE);
                            p.post(x,0,j+1,11,PRISMARINE);
                            if(x%4==0)p.put(x,7,j+1,SHINE);
                        }
                    }
                }
                if(sheet%4==0)p.put(u+1,h,z,grain(h,u,z)<10?SHINE:sheet%8==0?SEA:AQUA);
                if(h>top-5)p.across(outer,h,z,u,h==top?FOAM:CALCITE);
            }
        }
        // Sweeping ribbons over the solid side, light brushing the
        // leading edges. Each tongue curls up and then turns down.
        for(int k=0;k<7;k++){
            int u=k*5;
            int z=-5-k;
            int y=83+k*4;
            sweep(p,k%2==0?SEA:AQUA,DARK_PRISMARINE,PRISMARINE,
                new int[]{-55+u,28,z,6},new int[]{-54+u,55,z,6},new int[]{-43+u,81,z,6},
                new int[]{-28+u,y+6,z,4},new int[]{-19+u,y+9,z,3});
            whitecap(p,-22+u,y+11,z,1,30-k*2);
        }
        for(int i=0;i<3;i++){
            whitecap(p,9+i*9,117-i*3,4+i*5,1,18);
            whitecap(p,-34-i*5,95-i*9,-2-i*2,-1,12);
        }
        sweep(p,SEA,BLUE,AQUA,new int[]{-30,101,-9,7},new int[]{-14,112,-10,7},
            new int[]{4,115,-13,7},new int[]{20,112,-12,5},new int[]{32,104,-9,4});
        for(int i=0;i<4;i++)whitecap(p,-12+i*12,117-i*i,-13-i,1,19-i*2);
        whitecap(p,26,99,-8,1,11);
        for(int s:SIDES){
            for(int k=0;k<3;k++){
                sweep(p,SEA,BLUE,AQUA,new int[]{49*s,12,8+k*6,10},
                    new int[]{41*s,31,-6+k*7,9},new int[]{27*s,50+k*4,1+k*6,8},
                    new int[]{23*s,60+k*3,13+k*5,6});
                whitecap(p,s*(33+6*k),45-k*7,-9-k*4,s,13);
            }
        }
    }

    private static void whitecap(Stonework p,int x,int y,int z,int s,int length){
        int high=y+3;
        int end=x+s*length;
        sweep(p,CALCITE,PALE,FOAM,new int[]{x,y-4,z,3},new int[]{x+s*length/3,high-1,z-1,4},
            new int[]{end-s*length/4,y,z,3},new int[]{end,y-6,z+1,2},new int[]{end-s,y-10,z+1,1});
        for(int k=0;k<4;k++){
            int a=x+s*(k*length/5),v=z-2;
            int u=y-k*k/3;
            sweep(p,FOAM,PALE,FOAM,new int[]{a,u,v,2},new int[]{a+s*3,u-1,v-3,1},
                new int[]{a+s*3,u-4-k%2,v-3,1});
            if(k%2==0)p.put(a+s*3,u-7,v-3,SHINE);
        }
    }

    static void koi(Stonework p,int s){
        // A mirrored leap. Patch colour changes sides, so even the fish
        // have different profiles from the road.
        int z=-26;
        int[][] spine={{25,39,6},{32,39,7},{40,36,8},{46,31,7},{48,24,5},{45,17,3},{39,12,2}};
        for(int i=spine.length-1;i>0;i--){
            int[] a=spine[i],b=spine[i-1];
            int v=z-i/2;
            sweep(p,WHITE,PALE,FOAM,new int[]{a[0]*s,a[1],v,a[2]},new int[]{b[0]*s,b[1],v,b[2]});
            int d=b[2]-1;
            if(i>=2 && i<6){
                int r=i==3 || i==5?4:2;
                int x=(b[0]+s*2)*s;
                oval(p,x,b[1]+1,v-d,r,r,2,s<0?RED:RUST,RED,RUST);
            }
            if(i>1){
                for(int j=0;j<3;j++){
                    p.put(s*(b[0]+j*2-2),b[1]-2,v-d-1,CALCITE);
                    p.put(s*(b[0]+j*2-1),b[1]-3,v-d,PALE);
                }
            }
        }
        for(int a:SIDES){
            int v=z+5*a;
            globe(p,25*s,41,v,2,NIGHT,SLATE,BRASS);
            p.put(25*s,41,v+2*a,GLOW);
            p.rib(31*s,41,v,27*s,35,v,PALE);
            p.rib(28*s,43,v,33*s,46,v,RUST);
            for(int k=0;k<9;k++){
                int u=(33+k/2)*s,h=37+k/3;
                int b=(38+k)*s,g=23+k;
                p.rib(u,h,v+a,b,g,v+a*(13-k/3),k%2==0?CALCITE:PALE);
                p.rib(u,h-1,v+a,b,g-1,v+a*(13-k/3),WHITE);
                p.rib(u,h,v+2*a,b,g,v+a*(14-k/3),k%2==0?FOAM:PALE);
            }
        }
        for(int k=0;k<7;k++)for(int j=-2;j<=2;j++){
            int x=s*(21+k/4);
            p.put(x-s,36+k,z+j,k<2 || k>4?RED:NIGHT);
            if(k==3 || k==4)p.put(x-s*2,36+k,z+j,NIGHT);
        }
        p.rib(20*s,38,z-3,15*s,37,z-5,WHITE);
        p.rib(15*s,37,z-5,14*s,34,z-6,CALCITE);
        for(int i=0;i<9;i++){
            p.rib((37+i)*s,40-i/2,z,(47+i)*s,52-i,z-2,i%2==0?FOAM:PALE);
            p.rib(39*s,13,z-3,(29+i)*s,14-i,z-4,i%2==0?FOAM:PALE);
            p.rib(39*s,13,z-3,(36+i)*s,5+i/3,z-4,i%2==0?FOAM:PALE);
        }
        whitecap(p,36*s,10,z+2,s,14);
        whitecap(p,46*s,7,z-3,s,9);
    }
}
