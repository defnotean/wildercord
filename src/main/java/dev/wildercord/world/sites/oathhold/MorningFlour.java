package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.HighStreet.*;

/** Wheat in the back, flour on the gallery, hot bread on the apron.
 * Both ovens work through the night when the market is shut. */
final class MorningFlour {
    private MorningFlour(){}
    static void build(Stonework p){
        tower(p.facade(0,0,-8,SOUTH));
        for(int s:SIDES){
            oven(p.facade(12*s,0,0,SOUTH),s);
            counter(p.facade(11*s,0,8,SOUTH),s);
            cart(p.facade(6*s,0,-12,s>0?EAST:WEST));
            for(int i=0;i<4;i++){
                int u=s*(8+i);
                p.put(u,1,-15,HAY_BLOCK);
                p.put(u,1,-16,BARREL);
                if(i<3)p.put(u,2,-15,i==1?COMPOSTER:HAY_BLOCK);
                if(i==2)p.put(u,3,-15,LANTERN);
            }
            p.put(s*5,1,-1,CRAFTING_TABLE);
            p.put(s*5,2,-1,LANTERN);
            for(int i=0;i<=2;i++){
                p.put(s*(8+i),1,13,i==2?COMPOSTER:BARREL);
                p.put(s*(8+i),2,13,i==2?HAY_BLOCK:i==1?PUMPKIN:CAKE);
            }
            p.put(11*s,1,13,HAY_BLOCK);
            p.put(11*s,2,13,LANTERN);
        }
    }

    private static void tower(Stonework p){
        base(p,0,0,0,7,7,4,BIRCH_PLANKS);
        for(int y=1;y<=28;y++){
            int r=y<=11?7:y<=18?6:5;
            int cut=r/2+1;
            for(int u=-r;u<=r;u++)for(int v=-r;v<=r;v++){
                int a=Math.max(Math.abs(u),Math.abs(v)),b=Math.min(Math.abs(u),Math.abs(v));
                if(a+b>r*2-cut || a<r && a+b<r*2-cut)continue;
                Block block=y<=2?LOW:y%6==0?PALE:BOND;
                if(b==r-cut || a==b)block=y%6==0?GOLD:y<11?OAK:BAR;
                if(y==11 || y==18 || y==27)block=DARK;
                p.put(u,y,v,block);
            }
        }
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            if(d==SOUTH || d==NORTH)arch(a,0,1,7,1,4,3,1,MID,WHITE);
            else lancet(a,0,3,7,2,3,2,HONEY,FIREGLASS);
            for(int s:SIDES){
                a.rib(s*3,7,7,s*3,10,9,BAR);
                a.put(s*3,10,8,OAK);
            }
            lancet(a,0,20,5,2,3,2,HONEY,PEARL);
        }
        for(int u=-9;u<=9;u++)for(int v=-9;v<=9;v++){
            int a=Math.max(Math.abs(u),Math.abs(v)),b=Math.min(Math.abs(u),Math.abs(v));
            if(a+b>13)continue;
            p.put(u,11,v,a==9 || a+b==13?BAR:SPRUCE_PLANKS);
            if(a==9 || a+b==13){
                p.put(u,12,v,DARK_OAK_FENCE);
                if(a==9 && b%4==0){
                    p.put(u,12,v,GOLD);
                    p.put(u,13,v,LANTERN);
                }
            }
        }
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            arch(a,0,12,6,1,3,2,1,OAK,BOND);
        }
        // Inside stairs on the east wall, returning on the north
        // wall. The last step is flush with the gallery entrance.
        for(int i=1;i<=7;i++){
            int z=4-i;
            p.post(4,1,z,i-1,BAR);
            p.stair(4,i,z,SPRUCE_STAIRS,NORTH);
            p.post(4,i+1,z,12,AIR);
            p.put(3,i,z,SPRUCE_FENCE);
        }
        p.post(4,1,-4,7,BAR);
        for(int i=1;i<=4;i++){
            int x=4-i;
            p.post(x,1,-4,i+6,BAR);
            p.stair(x,i+7,-4,SPRUCE_STAIRS,WEST);
            p.post(x,i+8,-4,14,AIR);
        }
        p.post(5,1,-2,5,BOOKSHELF);
        p.put(5,6,-2,LANTERN);
        for(int i=-3;i<=2;i++){
            p.put(-5,1,i,i%2==0?HAY_BLOCK:BARREL);
            if(i%2==0)p.put(-5,2,i,COMPOSTER);
        }
        p.post(0,1,0,10,BAR);
        p.post(0,12,0,28,BAR);
        for(int y:new int[]{2,8,13,17,22}){
            base(p,0,y,0,2,2,1,y==2?MID:y==8?OAK:BAR);
            for(var d:FACES){
                var a=p.facade(0,y,0,d);
                a.across(-1,0,2,1,GOLD);
                if(y>7)a.put(0,-1,2,LANTERN.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
            }
        }
        needle(p,0,28,0,7,10,BLUE,INDIGO);
        p.post(0,38,0,39,GOLD);
        p.put(0,40,0,END_ROD);
        // The main bearing projects beyond the balcony rail.
        p.box(-1,24,0,1,26,10,OAK);
        for(int v=1;v<=10;v+=3)p.box(-1,24,v,1,26,v,v==10?GOLD:MID);
        p.put(0,25,11,BAR);
        for(int s:SIDES){
            p.post(3*s,12,-2,13,BARREL);
            p.put(3*s,14,-2,LANTERN);
            p.put(3*s,12,3,STONECUTTER);
        }
    }

    private static void oven(Stonework p,int s){
        p.box(-5,0,-8,5,0,4,POLISHED_GRANITE);
        for(int v:new int[]{-8,4}){
            p.box(-5,1,v,5,9,v,BRICKS);
            for(int u=-5;u<=5;u++)p.post(u,9,v,15-Math.abs(u),BRICKS);
        }
        for(int a:SIDES){
            p.box(5*a,1,-8,5*a,8,4,BRICKS);
            p.post(5*a,1,4,9,QUARTZ_PILLAR);
            p.put(5*a,2,4,LOW);
            if(a==s){
                var wall=p.facade(a*5,0,-2,a>0?EAST:WEST);
                lancet(wall,0,3,0,2,2,2,HONEY,FIREGLASS);
            }
        }
        p.box(-5*s,1,0,-5*s,5,2,AIR);
        for(int u:SIDES){
            p.box(u*2-1,2,3,u*2+1,4,3,SHROOMLIGHT);
            p.box(u*2-1,2,4,u*2+1,4,4,NIGHT);
            p.across(u*2-1,2,4,u*2+1,FIREGLASS);
            p.put(u*2,3,4,HONEY);
            mould(p,2*u,1,5,2,2,2,POLISHED_BLACKSTONE_BRICKS);
            p.across(u*2-1,1,5,u*2+1,SMOKER);
            p.across(u*2-1,2,5,u*2+1,SPRUCE_SLAB);
            lancet(p,u*2,7,4,1,1,2,HONEY,FIREGLASS);
            p.box(u*2-1,6,5,u*2+1,6,5,GRASS_BLOCK);
            p.put(u*2,7,5,WHITE_TULIP);
            p.leaf(u*2-1,7,5,FLOWERING_AZALEA_LEAVES);
            p.leaf(u*2+1,7,5,AZALEA_LEAVES);
        }
        p.box(-2,3,-8,2,6,-8,HONEY);
        p.across(-4,6,-8,4,BAR);
        p.box(-3,1,-6,3,1,-6,SPRUCE_PLANKS);
        p.put(0,1,-6,CRAFTING_TABLE);
        for(int i=-3;i<=3;i++)p.put(i,2,-6,i%2==0?CAKE:FLOWER_POT);
        for(int v:new int[]{-5,1}){
            p.across(-5,7,v,5,OAK);
            p.lamp(0,6,v,2,false);
        }
        pitch(p,0,9,5,-9,6,7,BLUE,INDIGO);
        chimney(p,3*s,-4,18);
        chimney(p,s,-1,20);
        lancet(p,0,11,4,1,1,2,HONEY,FIREGLASS);
    }

    private static void counter(Stonework p,int s){
        vendor(p,4,WOOL.red());
        p.put(2*s,2,0,CAKE);
        p.put(s*4,3,1,LANTERN);
        p.put(-s*4,3,1,HAY_BLOCK);
        p.put(s*3,1,-2,SMOKER);
        p.put(-s*3,1,-2,COMPOSTER);
    }

    private static void cart(Stonework p){
        p.box(-2,2,-2,2,2,2,SPRUCE_PLANKS);
        p.frame(-2,3,-2,2,2,BAR);
        for(int s:SIDES){
            p.along(2*s,2,1,5,BAR);
            for(int z:new int[]{-1,1}){
                p.put(2*s,1,z,DARK);
                p.put(3*s,1,z,OAK);
                p.put(3*s,2,z,BAR);
            }
        }
        base(p,0,3,0,1,1,0,HAY_BLOCK);
        p.put(0,4,0,COMPOSTER);
        p.put(1,4,0,HAY_BLOCK);
    }
}
