package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Apples by the aqueduct. The press stands against the south
 * piers. Between the troughs and the barrels leave a cart road
 * six blocks wide, with gaps into the main avenue on the north. */
final class OrchardWalk {
    private OrchardWalk(){}
    static final Block OAK=STRIPPED_DARK_OAK_LOG, PINE=STRIPPED_SPRUCE_LOG;
    static final Block SCARLET=WOOL.red(),PLUM=DYED_TERRACOTTA.red(), PEACH=WOOL.orange();
    static final CivicPlan PLAN=new CivicPlan(OrchardWalk::build,true);

    private static void build(Stonework p){
        for(int x=-196;x<=-124;x++){
            int along=floorMod(x+166+7,14)-7;
            for(int z=1;z<=14;z++){
                int rim=min(z-1,14-z);
                int band=min(z-5,10-z);
                int d=abs(along)+2-band;
                Block b=rim<=1?MID:band<0?ASHLAR:band==0?BOND:PALE;
                if(rim==2)b=along==0?GOLD:MINT;
                if(band>=0 && d<=3)b=d==3?MID:d==2?COPPER_ROSE:d==1?BRASS:LIT;
                if(band==0 && abs(along)==6)b=COPPER;
                if((x==-194 || x==-138) && band==0)b=TEAL;
                p.put(x,0,z,b);
            }
        }
        p.put(-180,0,8,CHISELED_COPPER.waxed().weathered());
        for(int s:SIDES){
            p.put(-180+s*3,0,8,CHISELED_COPPER.waxed().exposed());
            p.put(-180+s*3,0,7,COPPER_ROSE);
        }
        for(int x:new int[]{-191,-165,-139})trough(p.facade(x,0,2,SOUTH));
        fruitBarrow(p.facade(-179,0,2,SOUTH),true);
        fruitBarrow(p.facade(-152,0,2,SOUTH),false);
        press(p.facade(-180,0,14,NORTH));
        tasting(p.facade(-153,0,14,NORTH));
        baskets(p.facade(-192,0,14,NORTH));
        baskets(p.facade(-131,0,14,NORTH));
        for(int x:new int[]{-188,-161,-135})arch(p,x);
    }

    private static void trough(Stonework p){
        for(int x=-4;x<=4;x++){
            p.put(x,1,0,abs(x)==4?BOND:TEAL);
            for(int s:SIDES){
                p.stair(x,1,s,POLISHED_DIORITE_STAIRS,s<0?SOUTH:NORTH);
                if(abs(x)==4)p.put(x,1,s,MINT);
            }
            if(x!=0 && abs(x)<4)p.put(x,1,0,WATERGLASS);
        }
        for(int s:SIDES){
            int x=3*s;
            p.post(x,1,0,2,COPPER_ROSE);
            p.leaf(x,3,0,FLOWERING_AZALEA_LEAVES);
            p.put(2*s,2,0,STAINED_GLASS.lightBlue());
        }
        p.post(0,1,0,4,BOND);
        p.put(0,4,0,MINT);
        p.put(0,5,0,LIT);
        p.put(0,6,0,TEAL);
        for(int s:SIDES){
            p.put(s,3,0,GOLD);
            p.put(s,2,0,WATERGLASS);
            p.put(0,3,s,COPPER);
        }
    }

    static void fruitBarrow(Stonework p,boolean red){
        Block fruit=red?SCARLET:WOOL.lime();
        Block awning=red?PLUM:MINT;
        p.box(-3,1,-1,3,1,1,PINE);
        for(int s:SIDES){
            p.post(s*3,1,0,5,OAK);
            p.put(3*s,2,0,COPPER);
            p.put(3*s,3,0,GOLD);
            p.put(s*2,1,1,NIGHT);
            p.put(s*2,1,-1,NIGHT);
            p.put(s*2,2,1,STRIPPED_OAK_LOG);
            p.put(s*2,2,-1,BARREL);
            p.put(s*2,3,-1,FLOWER_POT);
        }
        p.across(-3,5,0,3,OAK);
        for(int x=-4;x<=4;x++)for(int z=-1;z<=2;z++){
            int h=z==2?4:z==0?6:5;
            p.put(x,h,z,abs(x)%4==0?awning:abs(x)%2==0?fruit:WOOL.white());
            if(z==1)p.put(x,4,z,abs(x)%4==0?awning:abs(x)%2==0?fruit:WOOL.white());
        }
        p.box(-1,2,0,1,2,1,fruit);
        p.put(0,3,0,fruit);
        p.put(0,2,1,BRASS);
        p.put(2,3,1,POTTED_DANDELION);
        p.put(-2,3,1,LANTERN);
    }

    private static void press(Stonework p){
        // Twin uprights and a large wooden screw. The moving
        // crossbar turns over a basket in the middle of the bench.
        for(int s:SIDES){
            int x=5*s;
            p.post(x,1,-1,7,OAK);
            p.post(x,1,1,6,OAK);
            for(int z:SIDES){
                p.put(x,1,z,CHISELED_STONE_BRICKS);
                p.put(x,4,z,COPPER);
                p.put(x,5,z,GOLD);
            }
            p.along(x,6,-1,1,OAK);
            p.corbel(4*s,5,1,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.put(4*s,1,0,BARREL);
            p.put(4*s,1,-1,BARREL);
            p.put(4*s,2,-1,BARREL);
            p.put(4*s,3,-1,s<0?POTTED_POPPY:POTTED_RED_TULIP);
            p.post(2*s,1,0,5,PINE);
            p.put(s*2,2,0,COPPER_ROSE);
            p.put(s*2,4,0,TEAL);
            p.put(s*3,1,1,COMPOSTER);
        }
        p.across(-5,6,1,5,OAK);
        p.across(-5,6,-1,5,OAK);
        p.across(-2,5,0,2,PINE);
        p.post(0,3,0,5,CHISELED_COPPER.waxed().unaffected());
        p.across(-1,1,0,1,OAK);
        p.across(-1,2,0,1,STRIPPED_OAK_LOG);
        p.put(0,1,1,CAULDRON);
        for(int x=-6;x<=6;x++)for(int z=-2;z<=2;z++){
            int y=9-abs(z);
            p.put(x,y,z,abs(x)==6?DARK:abs(x)%3==0?WOOL.white():abs(x)%3==1?SCARLET:PLUM);
            if(abs(z)==2 && abs(x)<6)p.put(x,y-1,z,abs(x)%3==0?BOND:PLUM);
            if(abs(z)==1 || z==0)p.put(x,y-1,z,abs(x)==6?DARK:PINE);
        }
        p.across(-6,9,0,6,TEAL);
        p.lamp(-4,5,2,1,false);
        p.lamp(4,5,2,1,false);
        p.panel(-2,10,2,new Block[]{OAK,TEAL,SCARLET,LIT,PLUM},
            "  01 "," 010 ","22322","23222","22224"," 424 ");
        p.put(0,8,1,PINE);
    }

    private static void tasting(Stonework p){
        for(int s:SIDES){
            p.box(s<0?-4:2,1,-1,s<0?-2:4,1,1,PINE);
            p.put(s*4,2,0,BARREL);
            p.put(s*3,2,1,s<0?POTTED_AZURE_BLUET:FLOWER_POT);
            p.put(s*2,2,-1,LANTERN);
            p.post(s*5,1,0,4,OAK);
            p.put(s*5,3,0,BRASS);
            p.put(s*5,5,0,TEAL);
            p.lamp(s*4,4,0,1,false);
        }
        p.across(-5,5,0,5,PINE);
        for(int x=-6;x<=6;x++){
            int y=5+(abs(x)<=3?1:0);
            for(int z=-1;z<=2;z++)p.put(x,y,z,abs(x)==6?TEAL:x%2==0?PEACH:WOOL.yellow());
            p.ledge(x,y-1,2,x%2==0?ACACIA_SLAB:OAK_SLAB);
        }
        p.put(0,1,0,BARREL);
        p.put(0,2,0,LANTERN);
    }

    static void baskets(Stonework p){
        p.box(-2,1,0,1,1,0,BARREL);
        p.across(-1,2,0,0,BARREL);
        p.put(0,3,0,POTTED_FERN);
        p.put(-2,1,1,COMPOSTER);
        p.put(1,1,1,STRIPPED_BIRCH_LOG);
        p.put(1,2,1,LANTERN);
        p.put(-1,1,1,MELON);
        p.put(0,1,1,PUMPKIN);
    }

    private static void arch(Stonework p,int x){
        for(int z:new int[]{4,12}){
            p.post(x,1,z,9,OAK);
            p.put(x,1,z,CHISELED_TUFF);
            p.put(x,2,z,TEAL);
            p.put(x,5,z,GOLD);
            p.put(x,9,z,MINT);
            p.put(x,10,z,LANTERN);
            int s=z==4?1:-1;
            p.corbel(x,6,z+s,DARK_OAK_STAIRS,z==4?NORTH:SOUTH);
            p.put(x,7,z+s,OAK);
        }
        p.along(x,8,3,13,PINE);
        for(int s:SIDES){
            p.put(x+s,8,8,OAK);
            for(int z:new int[]{4,12}){
                p.put(x+s,8,z,MINT);
                p.lamp(x+s,7,z,2,false);
            }
        }
        for(int k=-3;k<=3;k++){
            if(k==0 || abs(k)==3)p.put(x,7,8+k,IRON_CHAIN);
            if(k==0)p.put(x,6,8,LIT);
            if(abs(k)==2 || abs(k)==1)p.put(x,7,8+k,abs(k)==1?(x==-161?PEACH:SCARLET):BOND);
            if(abs(k)==2)p.put(x,6,8+k,x==-161?PEACH:SCARLET);
        }
        p.along(x,9,6,10,TEAL);
        p.put(x,10,8,LIT);
        p.put(x,11,8,MINT);
    }
}
