package dev.wildercord.world.sites.emberwood;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** From the burner's great saw to the dragon of the brick works. */
final class Firebreak {
    private Firebreak(){}

    private static final Block SOOT=POLISHED_BLACKSTONE_BRICKS;
    private static final Block SCALE=POLISHED_BLACKSTONE;
    private static final Block CUT=CHISELED_POLISHED_BLACKSTONE;
    private static final Block RIDGE=DEEPSLATE_TILES;
    private static final Block HEAT=SHROOMLIGHT;
    private static final Block EYE=OCHRE_FROGLIGHT;
    private static final Block IRON=POLISHED_ANDESITE;
    private static final Block BRONZE=CUT_COPPER.waxed().unaffected();
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block VEIN=RED_NETHER_BRICKS;
    private static final Block SAW=CONCRETE.lightGray();
    private static final Block CRIMSON=DYED_TERRACOTTA.red();

    static void dragon(Stonework p){
        // A firebrick compass and the pattern of an open grate. The
        // running lanes and the original lodestone stay level throughout.
        for(int dx=-13;dx<=13;dx++)for(int dz=-13;dz<=13;dz++){
            double r=Math.hypot(dx,dz);
            if(r<3.05 || r>13.6)continue;
            int a=Math.abs(dx),b=Math.abs(dz);
            Block m=(r>11.8 && r<12.7)||(r>5.7 && r<6.5)?SOOT
                :r>=12.7?BRONZE:a==b && r<9?GILT:Math.min(a,b)==0?CUT
                :Math.min(a,b)==1?BRICKS:Math.abs(a-b)==1 && r<9?VEIN:null;
            if(m!=null)p.put(dx+17,2,dz+17,m);
        }
        for(int side:new int[]{-1,1}){
            flue(p,17+11*side,28,19,side);
            flue(p,17+12*side,6,13,-side);
            for(int i=0;i<=6;i++){
                int x=17+side*(4+i);
                for(int z=2;z<=6;z++){
                    p.pile(x,1,z,BRICKS);
                    p.put(x,2,z,SOOT);
                    if(i>1 || z<=2)p.post(x,3,z,10-i/4,i%3==0?VEIN:BRICKS);
                    p.post(x,7,z,12-i/3,SOOT);
                }
                p.put(x,7,7,i%2==0?BRONZE:SCALE);
                p.put(x,8,7,i%2==0?CUT:CRIMSON);
                int f=17+(4+i)*side;
                if(i<=5){
                    p.put(f,6,7,SCALE);
                    if(i==0 || i==5){
                        p.post(f,3,7,6,SOOT);
                        p.put(f,5,7,BRONZE);
                    }
                    if(i==2 || i==3){
                        p.post(f,4,7,5,STAINED_GLASS.orange());
                        p.post(f,4,6,5,HEAT);
                    }
                }
            }
        }
        for(int x=13;x<=21;x++){
            int i=Math.abs(x-17);
            int arch=10-i*i/4;
            p.post(x,7,6,arch+1,BRICKS);
            p.put(x,arch,7,VEIN);
            p.put(x,arch+1,7,BRONZE);
            p.put(x,arch,8,CUT);
            if(i>2)p.post(x,3,8,arch-1,SOOT);
            p.across(x,6,6,x,SOOT);
        }
        for(int x=14;x<=20;x++){
            p.post(x,3,1,7,SOOT);
            p.put(x,6,1,VEIN);
            if(x%2==1){
                p.put(x,4,1,HEAT);
                p.put(x,4,2,IRON_BARS);
            }
        }
        p.across(15,6,7,19,BRONZE);
        p.put(17,6,7,HEAT);

        // Hunched shoulders and splayed wings. The inner ribs push forward,
        // each panel folds back again as it narrows to a claw.
        for(int h=10;h<=21;h++){
            int r=h<14?6:h<=17?5:4;
            for(int x=-r;x<=r;x++){
                int half=(int)Math.round(3.5*Math.sqrt(1.-(double)(x*x)/(r*r)));
                p.along(x+17,h,5-half,5+half,h%3==0?SCALE:SOOT);
            }
        }
        for(int side:new int[]{-1,1}){
            wing(p,side);
            int x=17+side*6;
            p.rib(x-side*3,18,6,x+side,15,6,SOOT);
            p.rib(x-side*3,19,6,x+side,16,6,VEIN);
            p.box(x-2,12,5,x+2,16,7,RIDGE);
            p.box(x-2,11,7,x+2,14,9,SOOT);
            for(int toe:new int[]{-2,0,2}){
                int u=x+toe;
                p.post(u,11,10,13,SCALE);
                p.put(u,13,10,VEIN);
                p.put(u,11,10,BRONZE);
                p.put(u,10,10,OCHRE);
                p.put(u,9,10,BONE_BLOCK);
            }
            for(int i=0;i<5;i++){
                int u=17+(4+i)*side;
                p.rib(u,15+i,5,u+side,17+i,4,SCALE);
            }
        }
        for(int x=13;x<=21;x++)for(int y=10;y<=19;y++){
            int h=19-Math.abs(x-17);
            if(y>h)continue;
            p.put(x,y,1,y==h?CRIMSON:x%2==0?SOOT:VEIN);
            if(y>=h-2)p.put(x,y,0,CUT);
            if(y==h-1)p.put(x,y,0,HEAT);
        }
        skull(p);
    }

    private static void skull(Stonework p){
        p.box(14,16,5,20,21,9,SOOT);
        p.box(15,17,9,19,19,12,RIDGE);
        p.box(15,14,8,19,15,11,SCALE);
        p.box(16,15,9,18,16,11,HEAT);
        p.put(17,14,11,HEAT);
        for(int s:new int[]{-1,1}){
            p.rib(17+s,20,11,17+4*s,22,7,CUT);
            p.rib(17+s,21,10,17+5*s,23,7,VEIN);
            p.rib(17+3*s,20,5,17+6*s,25,3,SCALE);
            p.rib(17+6*s,25,3,17+5*s,28,1,CRIMSON);
            p.put(17+5*s,28,1,BRONZE);
            p.rib(17+2*s,17,9,17+6*s,19,8,VEIN);
            p.rib(17+2*s,16,9,17+6*s,17,8,CUT);
            p.put(17+3*s,19,10,HEAT);
            p.put(17+2*s,19,10,EYE);
            p.put(17+3*s,18,10,VEIN);
            p.put(17+3*s,20,10,CUT);
            p.put(17+s,19,12,BRONZE);
            p.put(17+s,18,12,BLACKSTONE);
            p.put(17+2*s,16,12,BONE_BLOCK);
            p.corbel(17+2*s,15,12,QUARTZ_STAIRS,s>0?EAST:WEST);
            p.put(17+2*s,16,10,MILK);
            p.stair(17+2*s,15,11,POLISHED_BLACKSTONE_STAIRS,SOUTH);
        }
        for(int z=3;z<=9;z+=2){
            p.post(17,21,z,23-z/4,VEIN);
            p.put(17,24-z/4,z,BRONZE);
        }
        // A fall of molten glass, without pouring real lava through the
        // stoking shelter or reaching the player during the boss fight.
        p.rib(17,15,12,17,11,9,HEAT);
        p.rib(17,11,9,17,10,8,EYE);
        for(int h=11;h<=15;h++){
            int z=9+(h-11)*3/4;
            p.put(17,h,z+1,STAINED_GLASS.orange());
            p.put(16,h,z,STAINED_GLASS.red());
            p.put(18,h,z,STAINED_GLASS.yellow());
        }
    }

    private static void wing(Stonework p,int s){
        for(int n=3;n<=16;n++){
            int x=17+s*n;
            int h=n<11?19+n:29-(n-10)*(n-10)/5;
            int z=3+Math.abs(n-11)/3;
            int edge=15+Math.floorMod(n-3,4)+(n<7?7-n:0);
            for(int y=edge;y<h;y++){
                int f=z+(h-y)/6;
                boolean vein=(n==7 || n==11 || n==15);
                p.put(x,y,f,vein?SOOT:y==edge?RIDGE:y>h-3?VEIN:(y+n)%5==1?MAROON:CRIMSON);
                if(vein || y==h-1)p.put(x,y,f+1,SOOT);
            }
            p.put(x,h,z,SCALE);
            p.put(x,h+1,z,SOOT);
            p.put(x,h,z+1,VEIN);
            if(n==11){
                p.put(x,h+2,z,SCALE);
                p.put(x+s,h+2,z,BRONZE);
            }
            if((n&3)==0)p.post(x,edge-2,z+(h-edge)/6,edge,SOOT);
        }
    }

    private static void flue(Stonework p,int x,int z,int top,int s){
        for(int h=2;h<=top;h++){
            int r=h<=7 || h==top-2 || h==top?2:1;
            Block trim=h==7 || h==3 || h==top?SOOT:h==4?BRONZE:h<=6 || h>top-3?SCALE:VEIN;
            if(h==2)for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)p.pile(x+i,1,z+j,SOOT);
            octagon(p,x,h,z,r,trim,h==top?HEAT:BRICKS);
            if(h>4 && h<=7)for(int i:new int[]{-2,2}){
                p.put(x+i,h,z,HEAT);p.put(x,h,z+i,HEAT);
            }
            if(h>7 && h<top-1)for(int i=-1;i<=1;i++){
                double angle=(h+i*.25)*s*.85;
                p.put(x+(int)Math.rint(2*Math.sin(angle)),h,z+(int)Math.rint(2*Math.cos(angle)),i==0?GILT:BRONZE);
            }
        }
        p.put(x,top+1,z,CAMPFIRE);
        for(int i:new int[]{1,-1})for(int j:new int[]{1,-1})p.put(x+i,top+1,z+j,POLISHED_BLACKSTONE_WALL);
    }

    static void sawmill(Stonework p){
        // Front saw. Rows of skylights above the old fire bed.
        for(int x:new int[]{6,13})for(int z:new int[]{6,10,14}){
            p.post(x,6,z,11,BEAM);
            p.put(x,8,z,BRONZE);
        }
        for(int x:new int[]{6,13})for(int z=7;z<=13;z++){
            p.put(x,9,z,BEAM);
            if(z%4!=2){
                p.put(x,10,z,STAINED_GLASS.orange());
                p.put(x==6?7:12,10,z,EYE);
            }
        }
        p.box(7,9,14,12,13,14,SPRUCE_PLANKS);
        for(int x:new int[]{6,13}){
            for(int z=5;z<=16;z++){
                p.put(x,11,z,BEAM);
                p.put(x,10,z,SCALE);
            }
        }
        saddle(p,10,11,4,16,5,TILE,TAR,SPRUCE_PLANKS);
        p.along(10,16,4,16,RIDGE);
        p.put(10,17,16,BRONZE);
        p.lamp(10,15,16,1,false);
        saw(p,9,10,16);
        // Encased flue resting on the original brickwork.
        p.box(10,14,4,12,22,6,SOOT);
        for(int y:new int[]{15,19,22}){
            p.frame(10,y,4,12,6,BRONZE);
            p.put(11,y,6,CUT);
        }
        p.frame(10,23,4,12,6,POLISHED_BLACKSTONE_WALL);
        p.put(11,23,5,CAMPFIRE);
        p.put(11,24,5,IRON_BARS);
        // Front assembly. Keep the path at x=9 clear through the saw.
        for(int x:new int[]{6,12}){
            p.post(x,4,15,7,BEAM);
            p.put(x,6,15,BRONZE);
            p.put(x,5,15,HEAT);
        }
        p.across(6,6,15,13,BEAM);
        p.across(7,6,16,11,STRIPPED_SPRUCE_LOG);
        p.lamp(7,5,16,0,false);
        p.lamp(11,5,16,0,false);
        for(int z=7;z<=14;z++){
            p.stair(14,7,z,DEEPSLATE_TILE_STAIRS,WEST);
            p.stair(15,6,z,DEEPSLATE_TILE_STAIRS,WEST);
            p.stair(16,5,z,DEEPSLATE_TILE_STAIRS,WEST);
        }
        p.along(15,5,7,14,BEAM);
        // Derrick and load above the timber stack. An actual log gantry,
        // with a hanging chain, is visible beyond the short eaves.
        p.post(18,3,11,16,BEAM);
        p.post(18,3,10,9,STRIPPED_SPRUCE_LOG);
        p.put(18,6,11,BRONZE);
        p.put(18,12,11,BRONZE);
        p.along(18,15,9,19,BEAM);
        p.along(18,16,10,19,SPRUCE_SLAB);
        p.rib(18,11,11,18,15,16,STRIPPED_SPRUCE_LOG);
        p.post(18,11,18,14,IRON_CHAIN);
        for(int i:new int[]{-1,1}){
            p.put(18+i,10,18,IRON_CHAIN);
            rail(p,17,9,18+i,19,STRIPPED_OAK_LOG);
            p.put(18+i,8,18,DARK_OAK_TRAPDOOR);
        }
        rail(p,17,9,18,19,OAK_LOG);
        p.put(18,10,18,BEAM);
        p.put(18,10,17,BRONZE);
        p.put(18,10,19,BRONZE);
        for(int x=17;x<=19;x++)p.along(x,8,17,19,DARK_OAK_SLAB);
        p.lamp(18,14,9,2,false);
        p.post(18,6,12,9,WOOL.red());
        p.put(18,7,12,GILT);
    }

    private static void saw(Stonework p,int x,int y,int z){
        for(int u=-3;u<=3;u++)for(int v=-3;v<=3;v++){
            int r=u*u+v*v;
            if(r>10)continue;
            Block b=r<=2?IRON:r<=6?SAW:r==10?CHISELED_STONE_BRICKS:POLISHED_DIORITE;
            p.put(x+u,y+v,z,b);
        }
        for(int s:new int[]{-1,1}){
            p.stair(x+s*3,y+s*2,z,POLISHED_DIORITE_STAIRS,s<0?EAST:WEST);
            p.stair(x+s*2,y-s*3,z,POLISHED_DIORITE_STAIRS,s<0?EAST:WEST);
        }
        p.put(x,y,z+1,BRONZE);
        p.put(x,y,z+2,BEAM);
        rail(p,x,y,z+2,13,STRIPPED_SPRUCE_LOG);
        p.put(13,y,z+2,CUT);
        p.rib(13,y-2,z,13,y,z+2,BEAM);
    }
}
