package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The oath of the mountain. A seated swordsman fills the cirque.
 * His wrists cross above a jade fuller in the approach's sightline. */
final class StoneAncestor {
    private StoneAncestor(){}
    static final Block BASALT=POLISHED_BASALT;
    static final Block IRON=CHISELED_STONE_BRICKS;
    static final Block GREY=POLISHED_ANDESITE;
    static final Block PALE=POLISHED_DIORITE;
    static final Block HAIR=POLISHED_DEEPSLATE;
    static final Block GLAZE=VERDIGRIS;
    static final Block LAMP=SEA_LANTERN;

    static void statue(Stonework p){
        oval(p,0,51,34,40,32,22,STONE_BRICKS,HAIR,TUFF_BRICKS);
        oval(p,0,83,20,12,16,13,GREY,BASALT,PALE);
        for(int s:SIDES){
            oval(p,27*s,69,27,17,17,18,STONE_BRICKS,TUFF_BRICKS,GREY);
            for(int j=0;j<=2;j++){
                sweep(p,IRON,BASALT,GREY,new int[]{s*(15+j*2),78-j*4,16,3},
                    new int[]{s*(29+j*2),72-j*4,10-j,4},new int[]{s*40,48-j*3,10,3});
            }
            // An arm is the buttress. The far sleeve disappears behind the prayer beads.
            sweep(p,STONE_BRICKS,TUFF_BRICKS,GREY,new int[]{s*31,70,22,12},new int[]{s*42,53,5,10});
            int y=s==1?68:59;
            sweep(p,GREY,BASALT,STONE,new int[]{s*42,53,5,10},new int[]{s*32,57,-2,8},
                new int[]{s*17,y-4,-8,6},new int[]{s*6,y,-13,5});
            for(int j=0;j<3;j++){
                int h=y-5-j;
                int x=s*(15+j*4);
                oval(p,x,h,-9+j,4,8,8,j==1?BASALT:IRON,HAIR,j==1?GREY:PALE);
                p.rib(x-s,h+5,-16+j,x+s,h-3,-16+j,j==1?GLAZE:GREY);
            }
            for(int j=0;j<4;j++){
                int x=s*(28+4*j);
                p.rib(x,60-j*2,-8+j,x+s,54-j*2,-8+j,IRON);
            }
        }
        for(int i=0;i<=14;i++){
            double t=Math.PI*i/14;
            int x=(int)Math.round(-22*Math.cos(t)),y=86-(int)Math.round(21*Math.sin(t));
            int z=21-(int)Math.round(17*Math.sin(t));
            globe(p,x,y,z,3,i%2==0?BASALT:HAIR,NIGHT,GREY);
            p.put(x,y,z-3,i%4==0?GLAZE:IRON);
        }
        face(p.at(0,1,-9,NORTH));
        blade(p);
    }

    private static void face(Stonework p){
        oval(p,0,100,27,15,16,15,HAIR,SLATE,BASALT);
        oval(p,-3,115,30,9,8,7,HAIR,NIGHT,BASALT);
        course(p,-3,112,30,9,6,IRON,GLAZE);
        course(p,-3,113,30,9,6,GLAZE,DARK_PRISMARINE);
        for(int i=0;i<=1;i++){
            sweep(p,HAIR,SLATE,BASALT,new int[]{1,114,30,3},new int[]{16,110-i*3,28,2},
                new int[]{29+i*3,114-i*8,25,2},new int[]{38+i*7,109-i*8,21,2},
                new int[]{43+i*7,110-i*5,12,1},new int[]{49+i*5,106-i*6,10,1});
        }
        for(int j=0;j<=22;j++){
            int y=85+j;
            int r=Math.min(12,6+j);
            int f=10+Math.max(0,4-j)+Math.max(0,j-19);
            for(int u=-r;u<=r;u++){
                int d=Math.abs(u),z=f+d*d/28;
                Block b=d>9?STONE:j<5?BASALT:j>=19?GREY:ANDESITE;
                p.along(u,y,z,26,d%5==0 && j<4?HAIR:b);
                if(d==r && j>=10)p.put(u,y,z-1,IRON);
            }
        }
        for(int s:SIDES){
            oval(p,13*s,95,21,2,5,3,GREY,BASALT,GREY);
            p.post(14*s,87,20,93,GLAZE);
            p.put(s*14,87,20,LAMP);
            p.rib(2*s,92,9,s*9,94,11,TUFF_BRICKS);
            p.rib(4*s,89,9,s*9,93,11,GREY);
            p.rib(3*s,91,7,8*s,87,11,HAIR);
            p.rib(3*s,90,7,7*s,86,11,BASALT);
            p.rib(4*s,86,11,2*s,83,10,BASALT);
            for(int i=2;i<=10;i++){
                int x=s*i,y=97+(i-2)/4,z=9+i*i/27;
                p.box(x,y-1,z-1,x,y+1,z+2,NIGHT);
                if(i<=7 && i>=3)p.put(x,y,z-2,i==6?EMERALD_BLOCK:LAMP);
                p.box(x,y+1,z-3,x,y+2,z,i>7?SLATE:HAIR);
                p.put(x,y+3,z-2,GREY);
            }
            for(int i=0;i<=6;i++){
                int x=i*2;
                sweep(p,HAIR,SLATE,BASALT,new int[]{x*s,105+i%2,11+x*x/24,2},
                    new int[]{(x-1)*s,110,15+x*x/24,2},new int[]{-2,114,29,1});
            }
        }
        p.box(-1,92,6,1,100,10,GREY);
        p.box(-2,92,6,2,93,9,STONE);
        p.across(-3,89,8,3,NIGHT);
        p.across(-2,88,8,2,GREY);
        for(int x=-2;x<=2;x++)p.post(x,81+Math.abs(x),10,86,x==0?SLATE:HAIR);
        p.put(0,102,8,LAMP);
    }

    private static void blade(Stonework p){
        for(int y=24;y<=49;y++){
            int half=Math.min(5,(y-24)/2);
            for(int x=-half;x<=half;x++){
                int u=Math.abs(x),d=half-u;
                Block b=u==0?GLAZE:d==0?PALE:d==1?GREY:BASALT;
                p.along(x,y,-14-d/2,-12+d/2,b);
                if(u==0 && y>28)p.put(x,y,-17,y%5==1?LAMP:GLAZE);
                if(u==2 && y>32 && y%7<=2)p.put(x,y,-16,BRONZE);
            }
        }
        p=p.at(0,-6,0,NORTH);
        p.box(-2,54,-15,2,81,-11,BASALT);
        p.box(-13,52,-16,13,56,-10,GREY);
        for(int s:SIDES){
            p.box(s*12-2,51,-17,s*12+2,57,-9,IRON);
            p.box(s*12-1,52,-18,s*12+1,56,-17,BASALT);
            p.put(s*12,54,-18,LAMP);
            int y=s==1?73:64;
            oval(p,4*s,y,-13,6,6,5,GREY,BASALT,PALE);
            for(int i=0;i<4;i++){
                int j=y-3+i*2;
                p.box(-4,j,-18,4,j+1,-16,GREY);
                p.across(-3,j,-19,3,i==0?BASALT:STONE);
                p.put(s*4,j,-18,BASALT);
            }
            p.rib(s*6,y+5,-18,s,y+3,-19,PALE);
            p.rib(s*7,y+4,-18,s,y+2,-19,GREY);
        }
        p.across(-11,57,-16,11,PALE);
        p.across(-10,54,-17,10,HAIR);
        bezel(p,0,54,-18,5,0,1,DARK_PRISMARINE,PALE);
        bezel(p,0,54,-20,3,0,1,GLAZE,IRON);
        spark(p,0,54,-22,4,2,LAMP,LAMP);
        globe(p,0,81,-13,4,IRON,BASALT,PALE);
        p.put(0,81,-17,LAMP);
    }
}
