package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** One temple of roots sleeps in the giant's trunk. The other is
 * guarded by a serpent and its chain of abandoned, mossy bell towers. */
final class GrovePalace extends GreatCourt {
    private static final Block MOSS=MOSSY_STONE_BRICKS;
    private static final Block CUT=CHISELED_TUFF_BRICKS;
    private static final Block DARK=DEEPSLATE_BRICKS;
    private static final Block JADE=DARK_PRISMARINE;
    private static final Block OLD=STRIPPED_SPRUCE_LOG;
    private static final Block STAIN=STAINED_GLASS.lime();
    private static final Block IRIS=CONCRETE.purple();
    private final boolean venom;
    private final Block wall,trim,light;

    private GrovePalace(SchoolPlan.Drawing plan,boolean venom){
        super(plan,venom?
            new SchoolPlan.Stone(BLACKSTONE,DARK,CHISELED_DEEPSLATE,POLISHED_TUFF,TUFF_BRICK_STAIRS,VERDANT_FROGLIGHT,IRIS):
            new SchoolPlan.Stone(TUFF,MOSS,CUT,STONE_BRICKS,STONE_BRICK_STAIRS,GLOW,JADE));
        this.venom=venom;
        wall=stone.wall();
        trim=stone.edge();
        light=stone.lamp();
    }

    static void raise(SchoolPlan.Drawing plan,boolean venom){
        var school=new GrovePalace(plan,venom);
        school.court(33,48,9);
        school.bluffs();
        if(venom)GreatSerpent.build(school.p);
        else WatcherTree.build(school.p);
        school.forecourt();
    }

    private void bluffs(){
        for(int s:SIDES){
            crag(s*42,6,22,42,19,MOSS_BLOCK);
            crag(s*32,-29,19,23,6,MOSS_BLOCK);
            crag(s*52,32,12,27,31,MOSS_BLOCK);
            crag(s*25,34,21,26,17,MOSS_BLOCK);
            for(int j=0;j<3;j++){
                int x=s*(31+j*11),z=25-j*9;
                int y=venom?87-j*10:44-j*3;
                tower(x,z,y,5);
                arch(p,x-5*s,13,z,7,y-33,y-15,6,wall,trim,stone.rock());
            }
            if(venom){
                tower(s*47,-7,76,5);
                tower(s*37,10,87,4);
                tower(s*56,-16,48,3);
            }else{
                tower(s*41,-9,41,4);
                tower(s*55,-9,30,4);
                arch(p,s*48,4,-9,7,19,26,5,MOSS,TUFF_BRICKS,STONE_BRICKS);
                TempleTiers.tier(p,s*39,33,-15,6,5,9,4,5,WOOD,STAINED_GLASS.orange(),BRASS,JADE);
                TempleTiers.tier(p,s*28,44,7,6,5,8,4,6,WOOD,STAINED_GLASS.orange(),BRASS,JADE);
            }
            for(int k=0;k<=3;k++){
                int x=(28+8*k)*s,z=-29+k;
                int n=5+grain(k,81,s)%11;
                crag(x,z,6,7,3,MOSS_BLOCK);
                p.box(x-1,0,z-1,x+1,n,z+1,OLD);
                p.rib(x,n/2,z,x+s*6,n,z+4,WOOD);
                WatcherTree.crown(p,x,n,z,7,4,!venom && k%2==0);
                WatcherTree.crown(p,x+s*5,n+1,z+3,4,3,!venom && k%2==0);
            }
            for(int j=0;j<=1;j++){
                int x=(44+j*11)*s,z=-27+j*11,h=20-j*4;
                for(int i=-2;i<=2;i++){
                    p.post(x+i,-10,z,h,STAINED_GLASS.cyan());
                    p.box(x+i,-10,z+1,x+i,h-1,z+4,JADE);
                    p.along(x+i,h,z,z+12,PRISMARINE);
                    if(i==0)p.post(x,-10,z+1,h-1,SEA_LANTERN);
                }
            }
        }
    }

    private void tower(int x,int z,int h,int r){
        plinth(x,z,r+2,r+2,2,2,wall);
        pier(p,x,0,z,r,h,wall,trim,stone.rock());
        for(int k=h;k>=12;k-=15){
            p.frame(x-r-1,k,z-r-1,x+r+1,z+r+1,trim);
            for(int d:SIDES){
                p.post(x+d*2,k-9,z-r,k-2,light);
                p.post(x+d*2,k-9,z-r-1,k-2,venom?STAIN:STAINED_GLASS.orange());
                p.post(x+d*r,k-8,z,k-3,light);
                p.post(x+d*(r+1),k-8,z,k-3,IRON_BARS);
                p.post(x+d*r,k-12,z-r-1,k+2,trim);
            }
            if(k%3!=0)WatcherTree.filament(p,x-1,k,z-r-2,10,false);
        }
        if(venom){
            spike(p,x,h,z,0,21,0,r,SLATE,DARK,light);
            for(int d:SIDES)spike(p,x+d*r,h,z-3,0,10,0,1,DARK,trim,light);
        }else{
            TempleTiers.roof(p,x,h+1,z,r+3,r+3,5,JADE,WOOD,BRASS);
            spike(p,x,h+5,z,0,8,0,1,JADE,BRASS,light);
        }
    }

    private void forecourt(){
        arch(p,0,0,-21,11,13,26,5,wall,trim,venom?MOSS_BLOCK:STONE_BRICKS);
        arch(p,0,0,-27,9,10,22,6,trim,wall,venom?DEEPSLATE_TILES:TUFF_BRICKS);
        arch(p,0,1,-20,14,18,32,5,wall,trim,stone.rock());
        for(int s:SIDES){
            for(int u=0;u<3;u++){
                int x=(14+u*5)*s;
                int h=32-u*5;
                int z=-23-u*2;
                int r=2+u%2;
                plinth(x,z,r+2,r+2,0,1,wall);
                pier(p,x,0,z,r,h,wall,trim,venom?IRIS:OLD);
                if(venom)spike(p,x,h,z,0,10,0,r,SLATE,trim,light);
                else TempleTiers.roof(p,x,h+1,z,r+2,r+2,4,JADE,WOOD,BRASS);
                for(int a:SIDES){
                    p.box(x+a-1,h-6,z-r-1,x+a+1,h-2,z-r,OLD);
                    p.post(x+a,h-5,z-r-1,h-3,light);
                }
                WatcherTree.filament(p,x+2*s,h-3,z-r-2,9+u,u==1);
                WatcherTree.filament(p,x-s,h-1,z-r-2,5+u*2,u==0);
            }
            for(int i=0;i<4;i++){
                int z=-33-i*7,x=(16+i*2)*s;
                int y=i==0?-4:-7;
                crag(x,z,6,7,y,wall);
                p.box(x-1,y,z-1,x+1,y+4,z+1,trim);
                p.box(x-2,y+4,z-2,x+2,y+4,z+2,wall);
                p.box(x-1,y+5,z-1,x+1,y+7,z+1,light);
                for(int a:SIDES)for(int b:SIDES)p.post(x+a,y+5,z+b,y+7,OLD);
                p.box(x-2,y+8,z-2,x+2,y+8,z+2,wall);
                p.box(x-1,y+9,z-1,x+1,y+9,z+1,trim);
                p.put(x,y+10,z,light);
            }
            if(venom){
                pennant(p,s*20,28,-31,20,IRIS,MOSS_BLOCK);
                p.panel(s*20-2,25,-32,new Block[]{MOSS_BLOCK,light,IRIS},
                    " 010 ","01110","01110","  00 "," 00  ","00   "," 00  ","  00 ","   0 "," 00  ","00   ","  0  ");
                p.along(s*20,28,-31,-24,NIGHT);
            }else{
                int x=s*5,z=-26;
                p.post(x,11,z,19,IRON_CHAIN);
                p.box(x-1,8,z-1,x+1,11,z+1,light);
                p.frame(x-1,7,z-1,x+1,z+1,BRASS);
                p.put(x,6,z,AMBER);
            }
        }
    }
}
