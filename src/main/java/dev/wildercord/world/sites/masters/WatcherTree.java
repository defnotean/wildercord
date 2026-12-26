package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The canopy is the roof. Each branch forks into a real leaf mass,
 * a little shrine, a lantern or one of the long, hanging shoots. */
final class WatcherTree {
    private WatcherTree(){}
    private static final Block BARK=DARK_OAK_LOG;
    private static final Block HEART=STRIPPED_SPRUCE_LOG;
    private static final Block OLD=STRIPPED_DARK_OAK_LOG;
    private static final Block MOSS=MOSS_BLOCK;
    private static final Block BUD=VERDANT_FROGLIGHT;
    private static final Block JADE=CONCRETE.lime();
    private static final Block RED_LEAF=NETHER_WART_BLOCK;

    static void build(Stonework p){
        for(int y=4;y<=108;y++){
            double t=y/108.0;
            int x=(int)Math.round(Math.sin(t*6)*2);
            int r=19+(int)Math.round(Math.pow(2*t-1,2)*9)-Math.max(0,y-74)*2/3;
            for(int u=-r-3;u<=r+3;u++){
                int a=grain(Math.floorDiv(u,3),y/12,77);
                double w=Math.sqrt(Math.max(0,(r+3)*(r+3)-u*u));
                int z=10-(int)Math.round(1.12*w)-(a%4);
                int back=14+(int)Math.round(w);
                Block material=a<25?OLD:a<60?BARK:SPRUCE_LOG;
                if(y>=32 || Math.abs(x+u)>15){
                    p.along(x+u,y,z,z+3,material);
                    if(u%4==0)p.put(x+u,y,z-1,HEART);
                    if(u%7==0 && y%19<11)p.put(x+u,y,z-2,MOSS);
                }else{
                    p.along(x+u,y,20,22,material);
                }
                if(y>29 && y<35 || Math.abs(u)>r-1)p.along(x+u,y,z+3,back-2,OLD);
                p.along(x+u,y,back-3,back,material);
            }
        }
        for(int s:SIDES){
            // The roots divide round the entry, then dive behind the outer stair.
            for(int k=0;k<5;k++){
                int x=s*(21+8*k),z=-38+k*11;
                sweep(p,BARK,OLD,HEART,new int[]{13*s,43,-6,8},
                    new int[]{(18+k*2)*s,28,-18+k*6,6},new int[]{x,12,z,4},new int[]{x+3*s,1,z-4,2});
                filament(p,x,14,z-4,9,k==0);
            }
            for(int j=0;j<4;j++){
                int y=54+j*10,v=8+j*5;
                int x=(47-j*4)*s;
                sweep(p,OLD,BARK,HEART,new int[]{9*s,y,8,8},new int[]{28*s,y+12,v-9,6},
                    new int[]{x,y+14,v,4},new int[]{52*s,y+23,v-5,3});
                sweep(p,BARK,OLD,HEART,new int[]{29*s,y+12,v-8,4},
                    new int[]{(38-3*j)*s,y+20,v-14,3},new int[]{(44-3*j)*s,y+24,v-22,2});
                int a=52*s;
                crown(p,a,y+23,v-6,11,5,s==1&&j%3!=1);
                crown(p,(44-3*j)*s,y+24,v-22,9,4,s==1&&j%2==0);
                filament(p,a,y+22,v-10,11+j*3,j==2);
                filament(p,x,y+13,v-3,13+(j%2)*5,j%2==0);
                lantern(p,a-3*s,y+21,v-9,9+3*j);
                lantern(p,(34+j*3)*s,y+16,v-14,10+j);
            }
            for(int j=0;j<4;j++){
                int x=s*(7+11*j),z=9+(j%2)*9;
                int h=116-2*j;
                sweep(p,BARK,OLD,HEART,new int[]{0,82,18,9},new int[]{x,h-14,z+4,6},new int[]{x,h,z,4});
                crown(p,x,h,z,14,7,j==3?s>0:j%2==0);
                crown(p,x,h-7,z+17,14,5,s==1);
                crown(p,x,h-4,z-18,13,6,s>0);
            }
            // The lowest forward fork carries a pair of luminous
            // offerings. Spread it toward the visitor below the skyline.
            sweep(p,BARK,OLD,HEART,new int[]{13*s,62,-9,6},
                new int[]{30*s,70,-19,5},new int[]{45*s,73,-24,4},new int[]{52*s,78,-30,2});
            sweep(p,BARK,OLD,HEART,new int[]{7*s,72,-8,6},new int[]{19*s,86,-19,4},
                new int[]{25*s,89,-23,3},new int[]{38*s,93,-22,3});
            sweep(p,OLD,BARK,HEART,new int[]{4*s,80,-1,5},
                new int[]{6*s,94,-8,4},new int[]{15*s,105,-17,2});
            crown(p,52*s,80,-31,11,5,s<0);
            crown(p,45*s,78,-20,8,5,s<0);
            crown(p,42*s,96,-20,12,6,s>0);
            crown(p,25*s,91,-23,8,4,s>0);
            crown(p,15*s,106,-17,12,6,s<0);
            crown(p,4*s,109,-6,13,6,s<0);
            lantern(p,s*32,70,-21,11);
            lantern(p,s*48,75,-26,17);
            lantern(p,s*20,87,-20,15);
            filament(p,s*26,89,-25,17,true);
            filament(p,s*41,73,-24,18,false);
            lantern(p,7*s,96,-12,21);
            int h=s==1?70:80;
            chapel(p,34*s,h,-1);
            for(int j=0;j<4;j++)filament(p,(40+j*2)*s,h+5,-5-j,9+j*3,j%2==1);
        }
        visage(p);
    }

    private static void visage(Stonework p){
        for(int a:SIDES){
            sweep(p,OLD,BARK,HEART,new int[]{a*2,53,-16,4},new int[]{a*9,60,-18,4},
                new int[]{a*19,63,-16,4},new int[]{a*28,68,-7,3});
            sweep(p,BARK,OLD,HEART,new int[]{a*2,43,-18,4},new int[]{a*13,48,-16,4},
                new int[]{a*19,53,-13,3});
            sweep(p,HEART,OLD,BARK,new int[]{a*4,49,-20,3},new int[]{a*15,37,-19,4},
                new int[]{a*26,28,-25,3},new int[]{a*40,18,-27,2});
            for(int d=3;d<=18;d++){
                int x=a*d,y=51+(d-3)/3,z=-21+d*d/62;
                int w=d<6 || d>14?1:2;
                p.box(x,y-3,z,x,y+4,z+5,NIGHT);
                p.post(x,y-w+1,z-1,y+w-1,JADE);
                p.put(x,y,z-2,BUD);
                if(d==10)p.post(x,y-1,z-2,y+1,EMERALD_BLOCK);
                p.post(x,y+w+1,z-3,y+w+3,BARK);
                p.post(x,y-w-3,z-2,y-w-1,OLD);
            }
            p.rib(a,57,-22,a*19,64,-18,HEART);
            p.rib(a,58,-22,a*15,69,-19,BARK);
            filament(p,a*16,46,-21,13,false);
        }
        p.rib(0,43,-21,0,61,-19,OLD);
        for(int d=-3;d<=3;d++){
            p.post(d,44+Math.abs(d),-21,57-Math.abs(d),d%2==0?BARK:HEART);
        }
        p.put(0,50,-22,AMBER);
    }

    private static void lantern(Stonework p,int x,int y,int z,int h){
        p.post(x,y-h,z,y,IRON_CHAIN);
        int v=y-h;
        p.box(x-1,v-2,z-1,x+1,v,z+1,GLOW);
        p.box(x-2,v+1,z-2,x+2,v+1,z+2,BRASS);
        p.frame(x-1,v-3,z-1,x+1,z+1,OLD);
        p.post(x,v-5,z,v-3,BRASS);
    }

    private static void chapel(Stonework p,int x,int y,int z){
        p.box(x-7,y-2,z-5,x+7,y,z+5,HEART);
        TempleTiers.tier(p,x,y,z,6,4,8,4,6,OLD,STAINED_GLASS.orange(),BRASS,DARK_PRISMARINE);
        spike(p,x,y+12,z,0,7,0,2,DARK_PRISMARINE,BRASS,GLOW);
        for(int a:SIDES)lantern(p,x+6*a,y,z-4,8);
    }

    static void filament(Stonework p,int x,int y,int z,int len,boolean bud){
        for(int j=0;j<=len;j++){
            p.leaf(x,y-j,z,AZALEA_LEAVES);
            if(j%3==0 && j<len-2)p.leaf(x+1,y-j,z,FLOWERING_AZALEA_LEAVES);
        }
        if(bud)p.put(x,y-len,z,BUD);
    }

    static void crown(Stonework p,int x,int y,int z,int r,int h,boolean red){
        for(int a=-r;a<=r;a++)for(int v=-r;v<=r;v++){
            double d2=(a*a+v*v)/(double)(r*r);
            int n=grain(x+a,y,z+v);
            if(d2>1-n*.002)continue;
            int top=(int)Math.round(h*Math.sqrt(1-d2));
            for(int j=-top/2;j<=top;j++){
                if(n>92 && j>top-2)continue;
                int q=grain(x+a,y+j,z+v);
                if(red)p.put(x+a,y+j,z+v,j<0?CRIMSON_HYPHAE:q<30?WOOL.red():RED_LEAF);
                else if(q<22)p.put(x+a,y+j,z+v,j>0?MOSS_BLOCK:WARPED_WART_BLOCK);
                else p.leaf(x+a,y+j,z+v,j<0?DARK_OAK_LEAVES:q>75?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            if(n<2 && top>2 && v<0)filament(p,x+a,y-top/2,z+v,5+n*6,n==1);
        }
    }
}
