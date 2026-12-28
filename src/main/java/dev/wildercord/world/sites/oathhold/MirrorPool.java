package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.abs;

/** The two possible endings of the fountain song. A north lantern and
 * a south orchard. The open side faces the old stair on each bank.
 * The roots of the four plane trees start immediately behind the stalls. */
final class MirrorPool {
    private MirrorPool(){}
    static final Block CUP=CHISELED_COPPER.waxed().exposed();
    private static final Block WOOD=STRIPPED_MANGROVE_LOG;
    static void draw(Stonework town){
        for(int s:SIDES){
            Stonework p=town.facade(MoonScale.X,0,s*MoonScale.Z,s>0?SOUTH:NORTH);
            boolean lamp=s<0;
            Block seam=lamp?TEAL:COPPER,trim=lamp?BRASS:CHERRY_PLANKS;
            for(int z=-3;z<=3;z++)for(int x=-5;x<=5;x++){
                int a=abs(x),b=abs(z);
                if(a==5 || b==3 || a+b==6){
                    p.put(x,1,z,a+b==8?GOLD:a+b==6?trim:a%2==0?seam:WHITE);
                }else{
                    p.put(x,0,z,(a+2*b)%4==0?SEA_LANTERN:b==2?TEAL:a%2==1?PRISMARINE_BRICKS:DARK_PRISMARINE);
                    p.put(x,1,z,WATER);
                }
            }
            p.put(0,1,3,CUP);
            p.put(0,1,4,GOLD);
            for(int d:SIDES){
                p.put(d,1,3,BRASS);
                p.put(d*4,2,2,lamp?SEA_LANTERN:PEARLESCENT_FROGLIGHT);
                p.put(d*4,3,2,lamp?POTTED_CORNFLOWER:POTTED_PINK_TULIP);
                for(int z=-2;z<=2;z++){
                    p.put(8*d,1,z,z==0?GOLD:seam);
                    p.put(6*d,1,z,z==0?trim:PALE);
                }
                shop(p,d,lamp);
            }
            gate(p,lamp,seam,trim);
        }
    }
    private static void gate(Stonework p,boolean lamp,Block seam,Block trim){
        // Two different silhouettes behind the singing rings.
        Block felt=lamp?INDIGO:DYED_TERRACOTTA.purple();
        Block edge=lamp?COPPER:CHERRY_PLANKS;
        for(int x=-5;x<=5;x++){
            int a=abs(x);
            int y=lamp?(a==5?7:a<=2?9:8):(a==5?9:10-a/2);
            p.post(x,2,-3,y-1,a==5?WOOD:a==4?seam:felt);
            p.put(x,2,-3,a%2==0?BRASS:edge);
            p.put(x,y,-3,edge);
            p.put(x,y,-2,a==5 || a==0?GOLD:seam);
            p.ledge(x,y-1,-2,lamp?DARK_OAK_SLAB:CHERRY_SLAB);
            if(a==4 || a==5){
                p.put(x,3,-3,trim);
                if(a==4)p.post(x,4,-3,6,lamp?SEA_LANTERN:PEARLESCENT_FROGLIGHT);
                if(a==5){
                    p.put(x,5,-3,BRASS);
                    p.along(x,6,-3,-1,WOOD);
                    p.lamp(x,5,-1,1,lamp);
                }
            }
            if(a==3 || x==0)p.put(x,y+1,-3,lamp?LANTERN:CHERRY_FENCE);
        }
        for(int d:SIDES){
            p.post(4*d,2,-2,3,WOOD);
            p.put(4*d,4,-2,BRASS);
            p.put(4*d,5,-2,lamp?POTTED_BLUE_ORCHID:POTTED_CHERRY_SAPLING);
            p.put(3*d,7,-3,GOLD);
        }
    }
    private static void shop(Stonework p,int d,boolean lamp){
        boolean cook=(d>0)==lamp;
        Block cloth=cook?lamp?WOOL.orange():WOOL.pink():lamp?WOOL.blue():WOOL.green();
        Block seam=lamp?TEAL:CHERRY_PLANKS;
        for(int u=9;u<=13;u++){
            int x=u*d;
            p.along(x,1,-2,2,(u%2==0)?seam:WHITE);
            p.put(x,2,-2,WOOD);
            p.put(x,2,1,u==11?BRASS:SPRUCE_PLANKS);
            for(int z=-2;z<=2;z++){
                int y=6-((z==-2 || z==2)?1:0);
                p.put(x,y,z,u%2==0 || u==11 && z%2==0?cloth:WOOL.white());
            }
            if(u==9 || u==13){
                for(int z:new int[]{-2,1}){
                    p.post(x,2,z,4,WOOD);
                    p.put(x,3,z,seam);
                }
                p.put(x,4,2,BRASS);
                p.lamp(x,3,2,1,false);
            }
        }
        p.put(10*d,3,-2,cook?SMOKER:BOOKSHELF);
        p.put(11*d,3,-2,cook?BRICKS:CHISELED_BOOKSHELF);
        p.put(12*d,3,-2,cook?PUMPKIN:FLOWER_POT);
        p.put(10*d,3,1,cook?POTTED_FERN:lamp?POTTED_CORNFLOWER:POTTED_CHERRY_SAPLING);
        p.put(12*d,3,1,cook?POTTED_RED_MUSHROOM:AMETHYST_CLUSTER);
        p.across(11*d-1,5,-2,11*d+1,cloth);
        p.put(11*d,5,2,cook?COPPER:TEAL);
        p.put(11*d,7,0,cook?LANTERN:SOUL_LANTERN);
    }
}
