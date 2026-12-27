package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.hash;

/** The old tree grows west to east. Splintered arches spring right
 * over the trail. Separate crowns let the sky show through the boughs. */
final class MotherTree {
    private MotherTree(){}
    private static final Block TRUNK=SPRUCE_WOOD, BARK=OAK_WOOD, RED=MANGROVE_WOOD,
        YOUNG=JUNGLE_WOOD, TWIG=DARK_OAK_WOOD;

    static void build(Stonework p){
        // Main stem and the two walk-through roots. The crown lies well
        // to one side of the root plate, curled around the prevailing wind.
        limb(p,TRUNK, 9,-1,-5,22, 8,3,-4,23, 5,8,-4,27, 2,10,-2,32, -1,11,1,28,
            -5,14,3,26, -9,14,3,25, -12,16,3,19, -11,19,4,16, -8,22,6,12, -7,24,6,9);
        limb(p,BARK, 5,0,3,19, 5,3,2,23, 2,7,1,24, -3,11,3,23, -5,13,4,21,
            -9,13,5,19, -12,15,5,14, -13,17,5,12);
        limb(p,TWIG, -13,-1,-2,24, -12,4,-2,23, -9,8,-2,24, -3,9,0,26, 1,11,1,26);
        limb(p,TRUNK, -8,-1,6,13, -10,2,4,21, -10,5,3,21, -8,8,1,18, -5,9,1,19, -1,10,1,20);
        limb(p,RED, -16,-1,-6,12, -13,5,-4,15, -10,8,-5,13, -4,8,-1,16, 0,10,0,19);
        limb(p,YOUNG, 10,0,1,12, 7,2,0,13, 4,5,0,13, 3,8,3,11, -3,13,5,14, -7,14,6,9);
        limb(p,TRUNK, -7,12,3,21, -13,14,2,21, -16,12,3,17, -19,12,4,16,
            -21,16,4,14, -20,17,5,10);
        limb(p,BARK, -12,15,3,13, -15,16,-2,15, -17,20,-4,13, -16,23,-4,9);
        limb(p,RED, -9,8,-1,13, -12,6,0,14, -16,5,-1,14, -19,6,2,11, -21,8,2,8);
        limb(p,TWIG, -12,5,-1,12, -17,5,-5,11, -18,8,-7,9);
        limb(p,TRUNK, -9,15,3,18, -6,17,-2,16, -5,18,-6,15,
            -2,20,-8,16, -3,24,-8,10, -5,26,-8,7);
        limb(p,BARK, -2,11,-1,17, 3,13,-6,16, 3,17,-8,13, 8,20,-9,13, 9,21,-9,9);
        limb(p,YOUNG, 1,11,0,12, 5,13,3,13, 8,12,5,13,
            11,13,6,12, 14,15,6,9);
        limb(p,BARK, 9,12,5,11, 11,16,1,10, 10,18,-1,9);
        limb(p,TWIG, -4,16,1,11, -2,18,2,9, 3,19,1,12, 4,23,0,8);
        limb(p,RED, -10,20,6,11, -9,22,10,11, -6,22,11,10);
        crown(p,-7,25,8,9,6,true);
        crown(p,-16,24,-4,8,7,false);
        crown(p,-5,27,-8,9,6,true);
        crown(p,9,23,-9,6,5,false);
        crown(p,4,24,0,6,5,true);
        crown(p,-20,18,5,6,5,true);
        crown(p,-21,9,2,4,4,false);
        crown(p,-18,9,-7,5,4,false);
        crown(p,14,16,6,5,5,true);
        crown(p,10,19,-1,6,5,false);
        crown(p,-6,23,11,6,5,false);
        hanging(p);
    }
    // The fourth member of each knot is its local radius in tenths.
    private static void limb(Stonework p,Block b,int... knot){
        for(int i=0;i+7<knot.length;i+=4){
            int dx=knot[i+4]-knot[i],dy=knot[i+5]-knot[i+1],dz=knot[i+6]-knot[i+2];
            int length=max(1,max(abs(dy),max(abs(dx),abs(dz)))*3);
            for(int j=0;j<=length;j++){
                double t=(double)j/length;
                double x=knot[i]+t*dx,y=knot[i+1]+t*dy,z=knot[i+2]+t*dz;
                double radius=(knot[i+3]+t*(knot[i+7]-knot[i+3]))*.1;
                p.put((int)round(x),(int)round(y),(int)round(z),b);
                for(int u=(int)floor(x-radius);u<=x+radius;u++)
                    for(int v=(int)floor(y-radius);v<=y+radius;v++)
                        for(int w=(int)floor(z-radius);w<=z+radius;w++){
                            double d=(u-x)*(u-x)+(v-y)*(v-y)+(w-z)*(w-z);
                            if(d>radius*radius)continue;
                            int h=hash(u+v/2,v/5,w);
                            p.put(u,v,w,h<7?YOUNG:h<17?BARK:h<24?TRUNK:b);
                        }
            }
        }
    }
    private static void crown(Stonework p,int x,int y,int z,int rx,int rz,boolean gold){
        for(int i=0;i<7;i++){
            double t=i*PI*2/7;
            int u=(int)round(x+rx*.672*cos(t)),w=(int)round(z+rz*.672*sin(t));
            limb(p,i%2==0?TWIG:BARK,x,y-2,z,10, u,y-1,w,7, u,y,w,6);
        }
        for(int u=-rx;u<=rx;u++)for(int w=-rz;w<=rz;w++){
            double t=atan2(w,u);
            double d=hypot((double)u/rx,(double)w/rz);
            double r=d+.107*sin(6*t+z)+.07*cos(9*t+x);
            int a=x+u,b=z+w,h=hash(a,y,b);
            if(r>.923+h*.0014)continue;
            int top=y+(int)round(2.812-3.451*r*r+.433*sin(a*.764+w*.451));
            for(int j=0;j<=1+h%3;j++){
                boolean sun=j==0 && gold && (r<.75 && h<73 || h<26);
                if(sun)p.put(a,top-j,b,h%4==0?HONEYCOMB_BLOCK:WOOL.yellow());
                else p.leaf(a,top-j,b,j>=2?OAK_LEAVES:h<7?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            if(h<3 && r>.621){
                int drop=3+hash(a,y+1,b)%5;
                p.post(a,top-3-drop,b,top-2,DARK_OAK_FENCE);
                p.leaf(a,top-3-drop,b,FLOWERING_AZALEA_LEAVES);
            }
        }
    }

    private static void hanging(Stonework p){
        for(int[] line:new int[][]{{-18,17,6,4},{-10,20,10,4},{-3,21,12,6},{6,21,4,3},
                {12,15,8,4},{-24,17,4,5},{-14,20,-8,7},{-21,9,3,3},{1,11,0,4}}){
            int x=line[0],y=line[1],z=line[2],d=line[3];
            p.post(x,y-d+1,z,y+1,DARK_OAK_FENCE);
            p.put(x,y-d+1,z,COPPER);
            p.put(x,y-d,z,LIT);
            p.lamp(x,y-d-1,z,1,false);
        }
        // A little porch over Talla's stone, with a dry seat beside it.
        p.post(2,0,6,4,AIR);
        p.put(2,0,6,MOSSY_COBBLESTONE);
        p.put(2,1,6,LODESTONE);
        for(int x=0;x<=1;x++){
            p.put(x,0,6,STRIPPED_OAK_WOOD);
            p.stair(x,1,6,OAK_STAIRS,NORTH);
        }
        p.put(3,1,6,CHISELED_SANDSTONE);
        p.put(3,2,6,POTTED_CORNFLOWER);
        p.post(1,1,8,5,AIR);
        p.post(2,1,8,5,AIR);
        p.post(3,1,8,5,AIR);
        p.put(-1,1,5,BEEHIVE);
        p.put(-2,1,6,COMPOSTER);
    }
}
