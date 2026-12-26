package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.HighStreet.*;

/** Bell metal is cast in the two side shops. The central truss is
 * open from the apron all the way through to the north cart road. */
final class BellCasting {
    private BellCasting(){}
    static void build(Stonework p){
        for(int s:SIDES){
            var forge=p.facade(12*s,0,0,SOUTH);
            forge(forge,s);
            rig(p,s);
            moulding(p,7*s,11);
            moulding(p,14*s,14);
        }
        for(int v:new int[]{-8,4}){
            p.box(-7,21,v-1,7,22,v+1,BAR);
            for(int i=-7;i<=7;i++){
                int y=29-Math.round(Math.abs(i)*.91F);
                p.post(i,y-1,v,y+1,OAK);
                p.post(i,y-1,v+1,y,COPPER_ROSE);
                if(Math.abs(i)%3==0){
                    p.post(i,23,v,y-1,BAR);
                    p.put(i,y+1,v+1,GOLD);
                }
                p.put(i,21,v+2,i%4==0?GOLD:OAK);
            }
            for(int s:SIDES)p.rib(6*s,16,v,2*s,21,v,BAR);
            p.post(0,26,v,31,OAK);
            p.put(0,31,v,GOLD);
            p.put(0,32,v,LANTERN);
        }
        p.box(-1,19,-10,1,20,5,OAK);
        for(int v=-10;v<=5;v+=5){
            p.frame(-1,20,v,1,v+1,BRASS);
            p.put(0,19,v,GOLD);
        }
        for(int i:new int[]{-4,-1,1,4}){
            p.box(i,20,3,i,23,5,BRASS);
            p.put(i,21,6,COPPER);
            p.put(i,22,6,GOLD);
        }
        p.across(-5,21,5,5,OAK);
        for(int s:SIDES)p.post(2*s,19,4,21,IRON_CHAIN);
        // Lay an inlaid circle below the swinging lip.
        for(int u=-6;u<=6;u++)for(int v=-2;v<=10;v++){
            int r=u*u+(v-4)*(v-4);
            if(r<42)p.put(u,0,v,r<6?DARK:r<19?COPPER_ROSE:r<24?GOLD:r<35?MID:NIGHT);
            if(r==25 && Math.min(Math.abs(u),Math.abs(v-4))==0)p.put(u,0,v,LIT);
        }
        for(int s:SIDES){
            p.put(3*s,1,10,SMITHING_TABLE);
            p.put(3*s,2,10,ANVIL);
            p.put(4*s,1,10,BARREL);
            p.put(4*s,2,10,LANTERN);
        }
        // A second, smaller bell on a travelling tackle.
        var a=p.facade(-14,0,11,SOUTH);
        for(int s:SIDES){
            a.post(s*3,1,0,6,BAR);
            a.put(s*3,1,0,DARK);
            a.put(s*3,6,0,GOLD);
            a.rib(s*3,4,0,s,6,0,OAK);
        }
        a.across(-4,6,0,4,OAK);
        for(int i=-2;i<=2;i+=2){
            a.post(i,4,0,5,IRON_CHAIN);
            a.put(i,3,0,net.minecraft.world.level.block.Blocks.BELL.defaultBlockState()
                .setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT,
                    net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        }
        var b=p.facade(15,0,12,SOUTH);
        b.post(1,1,0,9,OAK);
        b.post(1,1,0,2,LOW);
        b.across(-5,8,0,2,OAK);
        b.rib(0,5,0,-3,8,0,BAR);
        b.put(-4,8,0,GOLD);
        b.post(-4,5,0,7,IRON_CHAIN);
        b.put(-4,4,0,LAVA_CAULDRON);
        b.put(-4,3,0,BLAST_FURNACE);
        b.post(-4,1,0,2,DARK);
        b.put(-4,5,0,IRON_BARS);
    }

    private static void rig(Stonework p,int side){
        int x=6*side;
        for(int v:new int[]{-8,4}){
            p.box(x-1,1,v-1,x+1,22,v+1,OAK);
            p.frame(x-1,1,v-1,x+1,v+1,LOW);
            for(int y:new int[]{3,14,20,22}){
                p.frame(x-1,y,v-1,x+1,v+1,NIGHT);
                p.put(x,y,v+1,COPPER);
            }
            p.post(x,23,v,24,BRASS);
            p.put(x,25,v,GOLD);
            p.put(x,26,v,LANTERN);
        }
        p.box(x,15,-7,x,16,3,BAR);
        p.rib(x,11,-7,x,15,-4,BAR);
        p.rib(x,11,3,x,15,0,BAR);
        p.along(x,21,-9,5,OAK);
        p.lamp(x,14,-2,4,false);
        p.rib(x,24,-8,0,29,-8,OAK);
        p.rib(x,24,4,0,29,4,OAK);
    }

    private static void moulding(Stonework p,int x,int z){
        p.put(x,1,z,POLISHED_BLACKSTONE);
        p.put(x,2,z,COPPER_ROSE);
        for(var d:FACES){
            var a=p.facade(x,0,z,d);
            a.put(0,1,1,POLISHED_BLACKSTONE_BRICKS);
            a.stair(0,2,1,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
            a.put(1,1,1,POLISHED_BLACKSTONE_SLAB);
        }
    }

    private static void forge(Stonework p,int s){
        for(int x=-5;x<=5;x++)for(int z=-15;z<=4;z++)p.put(x,0,z,LOW);
        for(int z=-15;z<=4;z++)for(int u:SIDES){
            int x=u*5;
            p.post(x,1,z,13,MID);
            p.post(x,3,z,12,z%5==0?OAK:BOND);
            p.put(x,12,z,GOLD);
        }
        p.box(-5,1,-15,5,14,-15,BOND);
        p.box(-5,1,4,5,13,4,PALE);
        for(int v:new int[]{-15,4}){
            for(int x=-5;x<=5;x++)p.post(x,13,v,23-Math.abs(x)*2,BOND);
        }
        arch(p,0,1,4,3,5,3,1,LOW,WHITE);
        arch(p,0,1,-15,1,3,2,1,LOW,WHITE);
        var side=p.facade(-5*s,0,-5,s>0?WEST:EAST);
        arch(side,0,1,0,2,5,3,1,LOW,MID);
        var lane=p.facade(5*s,0,-5,s>0?EAST:WEST);
        for(int i=-1;i<=1;i++)lancet(lane,5*i,3,0,2,4,3,i==0?FIREGLASS:AZURE,HONEY);
        for(int x:SIDES){
            lancet(p,x*2,11,4,2,2,2,HONEY,FIREGLASS);
            banner(p,x*4,12,6,1,7,CLOTH);
            p.put(x*4,13,5,OAK);
        }
        ring(p,0,17,5,2,BRASS);
        ring(p,0,17,4,1,NIGHT);
        p.put(0,17,4,LIT);
        pitch(p,0,12,5,-16,6,11,TEAL,MINT);
        chimney(p,s*3,-9,23);
        // Depth of brick, bars and two layers of glass protect the
        // apprentices while leaving the coals and the flue visible.
        p.box(-4,1,-1,4,8,0,BRICKS);
        p.box(-3,1,1,3,7,1,BRICKS);
        p.box(-2,1,1,2,5,1,NIGHT);
        p.box(-2,2,0,2,4,0,SHROOMLIGHT);
        for(int x=-2;x<=2;x++){
            p.post(x,2,1,4-Math.abs(x)/2,x%2==0?FIREGLASS:HONEY);
            p.put(x,1,2,BLAST_FURNACE);
            p.put(x,2,2,IRON_BARS);
            p.put(x,5,2,BRICK_SLAB);
        }
        p.across(-4,7,2,4,BAR);
        for(int i:SIDES){
            p.post(4*i,1,2,7,BAR);
            p.lamp(i*3,6,2,2,false);
        }
        p.box(-2,8,-1,2,11,0,BRICKS);
        p.rib(0,10,0,s*3,14,-9,BRICKS);
        for(int x:SIDES){
            p.post(4*x,1,-13,3,BARREL);
            p.put(x*3,1,-3,CRAFTING_TABLE);
            p.put(x*3,2,-3,LANTERN);
            p.along(4*x,1,-10,-4,SPRUCE_PLANKS);
            p.put(4*x,2,-5,ANVIL);
        }
        for(int z=-13;z<4;z+=5){
            p.across(-5,10,z,5,OAK);
            p.lamp(0,9,z,3,false);
        }
        p.put(s*2,1,7,SMITHING_TABLE);
        p.put(s*3,1,7,ANVIL);
        p.put(s*4,1,7,WATER_CAULDRON);
    }
}
