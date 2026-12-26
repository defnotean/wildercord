package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.EnumMap;
import java.util.Map;
import static dev.wildercord.world.sites.oathhold.OuterWorkshop.*;

/** Four service courts joining the northern and southern precincts
 * to the next street. Keep a five-wide service way behind each. */
final class HighStreet {
    private HighStreet(){}
    static final Block OAK=STRIPPED_DARK_OAK_LOG,BAR=STRIPPED_SPRUCE_LOG;
    static final Block CLOTH=WOOL.blue();
    private static final Map<OuterWorkshop,CivicPlan> PLANS=new EnumMap<>(OuterWorkshop.class);
    static {
        for(var which:SITES)PLANS.put(which,new CivicPlan(p->build(p.facade(0,0,0,which.face()),which),true));
    }
    static CivicPlan plan(OuterWorkshop q){return PLANS.get(q);}
    static void place(OathholdCanvas c){
        for(var q:SITES){
            if(!c.intersects(q.x(0)-23,q.z(0)-24,q.x(0)+23,q.z(0)+24))continue;
            plan(q).place(c,q.x(0),0,q.z(0));
            WorkSlips.put(c,q);
        }
    }

    private static void build(Stonework p,OuterWorkshop q){
        Block seam=switch(q){
            case BELLHOUSE -> COPPER_ROSE;
            case GLASSHOUSE -> MINT;
            case BREADHOUSE -> POLISHED_GRANITE;
            case WEIGHHOUSE -> INDIGO;
        };
        for(int x=-23;x<=23;x++)for(int z=-24;z<=24;z++){
            int u=Math.abs(x);
            int k=OathholdOrigin.hash(x,12,z);
            int r=Math.max(u,Math.abs(z+1));
            Block b=r==23?LOW:r>=19?PALE:r==18?BOND:k<7?CRACKED_STONE_BRICKS:k<26?MID:ASHLAR;
            if(u<=3 || Math.abs(z-16)<3 || u>=18 && u<=21)b=k<11?SMOOTH_QUARTZ:k<67?PALE:SMOOTH_STONE;
            if(u==4 || z==13 || z==19 || r==22)b=(x+z)%9==0?BRASS:seam;
            if((u==4 && z%6==4) || u==22 && z%6==0)b=LIT;
            p.put(x,0,z,b);
        }
        for(int s:SIDES){
            post(p,16*s,20,seam);
            plot(p,11*s,20,q==GLASSHOUSE);
            for(int i=12;i<=16;i++){
                p.put(i*s,1,-18,GRASS_BLOCK);
                p.put(i*s,1,-19,STONE_BRICK_SLAB);
                if(i%2==0)p.leaf(i*s,2,-18,FLOWERING_AZALEA_LEAVES);
                else p.put(i*s,2,-18,PINK_TULIP);
            }
            post(p,21*s,-17,seam);
            for(int i=0;i<3;i++)p.stair(s*(9+i),1,-18,SPRUCE_STAIRS,NORTH);
            for(int i=0;i<=4;i++){
                int z=-13+i*6;
                if(i==2)continue;
                p.put(22*s,1,z,LOW);
                p.put(22*s,2,z,PALE);
                p.put(22*s,3,z,LANTERN);
                p.put(22*s,1,z-1,GRASS_BLOCK);
                p.leaf(22*s,2,z-1,FLOWERING_AZALEA_LEAVES);
                p.put(22*s,1,z+1,GRASS_BLOCK);
                p.put(22*s,2,z+1,i==0?CORNFLOWER:WHITE_TULIP);
            }
        }
        switch(q){
            case BELLHOUSE -> BellCasting.build(p);
            case GLASSHOUSE -> PhysicGarden.build(p);
            case BREADHOUSE -> MorningFlour.build(p);
            case WEIGHHOUSE -> BalanceHouse.build(p);
        }
        for(int s:SIDES)p.put(s*4,0,14,GOLD);
        p.put(4,1,14,GILDED_BLACKSTONE);
        p.put(4,2,14,switch(q){
            case BELLHOUSE -> BELL;
            case GLASSHOUSE -> EMERALD_BLOCK;
            case BREADHOUSE -> HAY_BLOCK;
            case WEIGHHOUSE -> RAW_GOLD_BLOCK;
        });
        if(q==WEIGHHOUSE){
            p.put(7,0,14,IRON_BLOCK);
            p.put(7,1,14,GILDED_BLACKSTONE);
            p.put(7,2,14,RAW_IRON_BLOCK);
        }
        p.put(5,0,-18,GOLD);
    }

    static void plot(Stonework p,int x,int z,boolean lush){
        base(p,x,1,z,3,2,2,STONE_BRICK_SLAB);
        base(p,x,1,z,2,1,1,GRASS_BLOCK);
        for(int i=-2;i<=2;i++)for(int j=-1;j<=1;j++){
            if(Math.abs(i)+Math.abs(j)>2 || i==0 && j==0)continue;
            int k=OathholdOrigin.hash(x+i,11,z+j);
            if(k<46)p.leaf(x+i,2,z+j,k<20?OAK_LEAVES:FLOWERING_AZALEA_LEAVES);
            else p.put(x+i,2,z+j,k<60?RED_TULIP:k<79?PINK_TULIP:k<96?CORNFLOWER:DANDELION);
        }
        if(lush){
            p.post(x,2,z,8,SPRUCE_LOG);
            for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
                int r=Math.abs(i)+Math.abs(j);
                for(int y=r==2?5:3;y<=11-r*2;y++)
                    p.leaf(x+i,y,z+j,SPRUCE_LEAVES);
            }
        }else{
            p.post(x,2,z,3,CHISELED_QUARTZ_BLOCK);
            p.put(x,4,z,LANTERN);
        }
    }

    static void post(Stonework p,int x,int z,Block trim){
        p.post(x,1,z,7,DIORITE_WALL);
        p.post(x,1,z,2,LOW);
        p.put(x,3,z,trim);
        p.put(x,6,z,GOLD);
        p.put(x,7,z,LIT);
        p.put(x,8,z,BLACKSTONE_SLAB);
        for(int d:SIDES){
            p.put(x+d,5,z,IRON_BARS);
            p.put(x+d,6,z,POLISHED_BLACKSTONE_SLAB);
            p.lamp(x+d,4,z,1,false);
        }
    }

    static void chimney(Stonework p,int x,int z,int height){
        p.box(x-1,1,z-1,x+1,height,z+1,BRICKS);
        for(int h:new int[]{4,height-9,height-4,height-1})p.frame(x-1,h,z-1,x+1,z+1,DARK);
        base(p,x,height,z,2,2,1,BRICKS);
        for(int i=-1;i<=1;i++){
            p.put(x+i,height+1,z-1,BRICK_SLAB);
            p.put(x+i,height+1,z+1,BRICK_SLAB);
        }
        for(int s:SIDES)p.put(x+s,height+1,z,BRICK_SLAB);
        p.put(x,height,z,CAMPFIRE);
    }

    static void vendor(Stonework p,int width,Block scarf){
        for(int s:SIDES){
            p.post(width*s,1,0,5,BAR);
            p.post(width*s,1,-4,6,BAR);
            p.put(width*s,4,0,GOLD);
            p.along(width*s,5,-4,0,OAK);
            p.put(s*(width-1),2,0,LANTERN);
            p.put(s*width,2,1,BARREL);
            p.put(s*width,1,1,BARREL);
        }
        p.across(1-width,1,0,width-1,OAK);
        p.across(2-width,1,0,width-2,scarf);
        for(int z=-5;z<=1;z++){
            int h=6-(z+1)/2;
            for(int x=-width-1;x<=width+1;x++){
                Block cloth=Math.floorMod(x,4)<2?scarf:WOOL.white();
                p.put(x,h,z,cloth);
                if(z%2==1 || Math.abs(x)>width)p.put(x,h-1,z,cloth);
            }
        }
    }
}
