package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.Block;

import static java.lang.Math.abs;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The footings replace the lamp posts, with the same steps on the
 * curb, clear pavement and the original three-wide sunken roadway. */
final class FourWays {
    private FourWays(){}
    private static final Block BEAM=STRIPPED_DARK_OAK_LOG,POLE=STRIPPED_SPRUCE_LOG;
    private static final Map<Integer,CivicPlan> DRAWINGS=new ConcurrentHashMap<>();
    static CivicPlan of(Waypost w){
        return DRAWINGS.computeIfAbsent(4*w.ward()+w.cut(),
            k->new CivicPlan(p->erect(p,k/4,k%4),true));
    }
    static void place(OathholdCanvas c){
        int x1=c.clipMaxLx()+5,z1=c.clipMaxLz()+5;
        for(int x=Waypost.nearest(c.clipMinLx());x<=x1;x+=48)
            for(int z=Waypost.nearest(c.clipMinLz());z<=z1;z+=48){
                var w=Waypost.at(x,z);
                if(w!=null && c.intersects(x-5,z-5,x+5,z+5))of(w).place(c,x,0,z);
            }
    }
    private static void erect(Stonework p,int ward,int cut){
        Block shaft=switch(ward){case 0->BRICKS;case 1->STRIPPED_OAK_LOG;case 2->BEAM;default->POLE;};
        Block band=switch(ward){case 0->NIGHT;case 1->BOND;case 2->MUD_BRICKS;default->TEAL;};
        Block stripe=switch(ward){case 0->COPPER;case 1->MINT;case 2->GOLD;default->WARPED_PLANKS;};
        for(int s:SIDES)for(int t:SIDES){
            int x=3*s,z=3*t;
            for(int u=1;u<=2;u++){
                p.post(x+s*u,4,z,8,AIR);
                p.post(x,4,z+t*u,8,AIR);
            }
            p.post(x,2,z,9,shaft);
            p.put(x,2,z,GILDED_BLACKSTONE);
            p.put(x,3,z,CHISELED_STONE_BRICKS);
            p.put(x,4,z,band);
            p.put(x,6,z,stripe);
            p.put(x,8,z,band);
            p.put(x,9,z,stripe);
            p.put(x,10,z,LIT);
            p.put(x,11,z,band);
            int rise=ward==1?3:ward==3?4:2;
            p.post(x,12,z,11+rise,shaft);
            p.put(x,11+rise,z,stripe);
            p.put(x,12+rise,z,ward==0?LANTERN:GOLD);
            if(ward==1)p.leaf(x,12+rise,z,FLOWERING_AZALEA_LEAVES);
            for(int k=0;k<=1;k++){
                int dx=k==0?s:0,dz=k==1?t:0;
                p.put(x+dx,6,z+dz,shaft);
                p.put(x+dx*2,6,z+dz*2,band);
                p.lamp(x+dx*2,5,z+dz*2,1,ward==3);
                p.put(x+dx,7,z+dz,ward==1?CHISELED_QUARTZ_BLOCK:band);
            }
        }
        for(var face:FACES){
            var a=p.facade(0,0,0,face);
            switch(ward){
                case 0->clock(a,cut);
                case 1->bower(a,cut);
                case 2->silk(a,cut);
                default->helm(a,cut);
            }
        }
        switch(ward){
            case 0->{
                for(int k=1;k<=2;k++)
                    p.box(k-3,12+k,k-3,3-k,12+k,3-k,k==1?NIGHT:cut==1?MINT:COPPER_ROSE);
                p.post(0,12,0,15,GOLD);p.put(0,16,0,LANTERN);
            }
            case 1->{
                for(int i=-3;i<=3;i++){
                    p.put(i,12,0,POLE);p.put(0,12,i,POLE);
                }
                p.post(0,10,0,11,IRON_CHAIN);p.put(0,13,0,GOLD);
                p.put(0,14,0,CHISELED_QUARTZ_BLOCK);
                p.put(0,15,0,SOUL_LANTERN);
            }
            case 2->{
                for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
                    int edge=Math.max(Math.abs(x),Math.abs(z));
                    int y=13-edge;
                    if(edge==3 && Math.min(Math.abs(x),Math.abs(z))>2)continue;
                    p.put(x,y,z,Math.abs(x)==Math.abs(z)?BRASS:cloth(cut));
                    if(edge<3)p.put(x,y-1,z,MANGROVE_PLANKS);
                }
                p.put(0,14,0,GOLD);p.put(0,15,0,LANTERN);
            }
            default->{
                for(int s:SIDES){
                    p.rib(-3,12,-s*3,3,12,s*3,POLE);
                }
                p.post(0,13,0,17,BEAM);
                p.put(0,17,0,GOLD);
                p.put(0,18,0,LANTERN);
                p.box(1,16,0,2,17,0,cut<2?WOOL.cyan():WOOL.blue());
                p.put(3,17,0,WOOL.white());
            }
        }
        p.post(0,11,0,ward==0?12:11,IRON_CHAIN);
        p.put(0,10,0,SEA_LANTERN);
    }

    private static void clock(Stonework a,int cut){
        for(int s:SIDES){
            a.post(3*s,6,3,7,BRICKS);
            a.post(2*s,6,3,9,NIGHT);
            a.put(2*s,6,3,COPPER_ROSE);
            a.put(2*s,8,3,GOLD);
            a.put(3*s,9,4,BRASS);
            a.put(3*s,10,4,CHISELED_POLISHED_BLACKSTONE);
            a.put(3*s,11,4,COPPER);
            a.corbel(s,7,3,POLISHED_BLACKSTONE_BRICK_STAIRS,s<0?WEST:EAST);
        }
        a.box(-2,8,3,2,11,3,DARK);
        a.box(-1,7,3,1,11,3,NIGHT);
        a.put(0,9,3,LIT);
        a.across(-2,12,3,2,cut%2==0?COPPER_ROSE:MINT);
        a.across(-2,12,2,2,NIGHT);
        a.put(0,12,4,GOLD);
    }
    private static void bower(Stonework a,int cut){
        a.across(-3,11,3,3,STRIPPED_OAK_LOG);
        for(int u=-3;u<=3;u++){
            a.put(u,12,3,abs(u)<2?POLE:STRIPPED_OAK_LOG);
            if(abs(u)==2)a.post(u,8,3,10,POLE);
            else if(abs(u)==1)a.put(u,10,3,POLE);
            for(int z=3;z<=4;z++)a.leaf(u,13+(z==3 && abs(u)>1?1:0),z,
                ((u+cut+z)&1)==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(u!=0 && abs(u)!=3){
                a.leaf(u,12,4,AZALEA_LEAVES);
                if(u%2==0)a.leaf(u,11,4,FLOWERING_AZALEA_LEAVES);
            }
        }
        for(int s:SIDES){
            a.leaf(3*s,11,4,BIRCH_LEAVES);
            a.leaf(3*s,12,4,FLOWERING_AZALEA_LEAVES);
            a.leaf(3*s,13,5,cut==1?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
        }
    }
    private static Block cloth(int cut){
        return switch(cut){
            case 0->WOOL.red();case 1->WOOL.orange();case 2->WOOL.magenta();default->WOOL.yellow();
        };
    }
    private static void silk(Stonework a,int cut){
        a.across(-2,10,3,2,BEAM);
        for(int s:SIDES){
            a.put(s*2,9,3,BEAM);
            a.put(s*3,9,4,BRASS);
            a.put(s*3,8,4,cloth(cut));
            a.put(s*3,10,4,BEAM);
            a.put(s*3,11,4,GOLD);
        }
        a.put(0,9,3,LIT);
    }
    private static void helm(Stonework a,int cut){
        a.across(-2,9,3,2,BEAM);
        a.across(-2,12,3,2,WARPED_PLANKS);
        for(int s:SIDES){
            a.post(2*s,10,3,11,DARK_OAK_FENCE);
            a.corbel(2*s,8,3,SPRUCE_STAIRS,s>0?EAST:WEST);
            a.put(3*s,8,4,BEAM);
            a.put(3*s,9,4,GOLD);
            a.put(3*s,14,3,cut<2?MINT:TEAL);
        }
    }
}
