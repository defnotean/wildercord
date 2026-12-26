package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** At each bend a short millrace opens onto the water. The moving
 * paddles have room to clear the arch, walk and both bearing caps. */
final class CornerMill {
    private CornerMill(){}
    static final int FEED_X=4,FEED_Z=5;
    private static final Block BEAM=DARK_OAK_LOG, BATTEN=STRIPPED_SPRUCE_WOOD;

    static void build(Stonework p,WillowBank q){
        for(int x=-23;x<=24;x++)for(int z=20;z<=25;z++){
            if(x<16)p.box(x,-4,z,x,0,z,ASHLAR);
            else p.box(x,-5,z,x,-1,z,WATER);
        }
        p.box(7,-5,-9,15,-1,24,WATER);
        p.box(7,0,-9,15,2,24,AIR);
        p.box(12,-5,20,22,-1,25,WATER);
        p.box(12,0,20,22,3,25,AIR);
        p.box(7,-6,-9,15,-6,24,DARK);
        for(int x:new int[]{6,16}){
            int end=x==6?24:19;
            p.box(x,-6,-9,x,0,end,LOW);
            p.along(x,0,-9,end,PALE);
            p.along(x,1,-10,1,IRON_BARS);
            p.along(x,1,14,end,IRON_BARS);
            for(int z:new int[]{-9,-4,0,16,19}){
                p.post(x,0,z,1,BOND);
                p.put(x,2,z,LANTERN);
            }
        }
        p.box(6,-6,-10,16,0,-10,LOW);
        p.across(6,1,-10,16,IRON_BARS);
        p.box(7,-5,25,11,0,25,ASHLAR);
        p.put(10,0,24,LILY_PAD);
        p.put(13,0,21,LILY_PAD);
        p.put(8,0,-8,LILY_PAD);
        // A small stone bridge carries the towpath over the race.
        for(int x=4;x<=18;x++){
            int y=Math.min(3,Math.min(x-3,19-x));
            if(x<7 || x>15)p.box(x,0,8,x,y-1,13,ASHLAR);
            else p.box(x,x==7 || x==15?1:2,8,x,y-1,13,ASHLAR);
            for(int z=8;z<=13;z++){
                if(x<=6 || x>=16)p.stair(x,y,z,STONE_BRICK_STAIRS,x<=6?EAST:WEST);
                else p.put(x,y,z,z==8 || z==13?PALE:STONE_BRICKS);
                if(z==8 || z==13){
                    p.put(x,y+1,z,IRON_BARS);
                    if((x-5)%4==0){
                        p.post(x,y,z,y+1,PALE);
                        p.put(x,y+2,z,LANTERN);
                    }
                }
            }
        }
        FisherHouse.build(p.facade(-6,0,-2,SOUTH),true,q.pattern());
        // The axle goes through the two bearings into the workshop.
        for(int x:new int[]{4,18}){
            p.box(x-1,1,-3,x+1,4,1,ASHLAR);
            p.box(x-1,5,-3,x+1,6,1,BEAM);
            p.along(x-1,7,-3,1,BATTEN);
            p.along(x+1,7,-3,1,BATTEN);
            p.rib(x,4,3,x,1,4,BATTEN);
            p.rib(x,4,2,x,1,4,BATTEN);
            p.post(x,1,2,5,BEAM);
            p.put(x,6,2,LANTERN);
            p.rib(x,5,-3,x,1,-6,BATTEN);
            p.put(x,7,-1,LANTERN);
        }
        p.across(1,5,-1,20,STRIPPED_OAK_WOOD);
        p.put(20,5,-1,COPPER);
        p.put(FEED_X,1,FEED_Z,CHISELED_TUFF_BRICKS);
        p.put(FEED_X,2,FEED_Z,HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.box(1,1,1,2,2,1,BARREL);
        p.put(2,3,1,LANTERN);
        p.put(1,1,2,switch(q.side()){
            case SOUTH -> SMOKER;
            case WEST -> STONECUTTER;
            case NORTH -> CARTOGRAPHY_TABLE;
            case EAST -> LOOM;
        });
        // Lantern loft and sacks beside the other gable.
        store(p.facade(-17,0,-3,SOUTH),q);
        WeepingWillow.plant(p.facade(-15,0,17,SOUTH),q.pattern());
        for(int x=-22;x<=4;x++){
            for(int z=16;z<=24;z++){
                if(Math.abs(x+15)<=5 && z<=20 || Math.abs(x+3)<=2 || z==21 || z==22)continue;
                p.put(x,0,z,GRASS_BLOCK);
                if(Math.floorMod(x+2*z,5)==0)p.put(x,1,z,q.pattern()%2==0?POPPY:BLUE_ORCHID);
                else if(z==24 || z==16)p.leaf(x,1,z,FLOWERING_AZALEA_LEAVES);
            }
        }
        p.across(-23,1,25,5,SPRUCE_FENCE);
        for(int u:new int[]{-20,-12,-4,4}){
            p.put(u,1,25,CHISELED_STONE_BRICKS);
            p.put(u,2,25,LANTERN);
        }
        for(int s:SIDES){
            p.post(-3+s*3,1,16,4,BEAM);
            p.across(-6,5,16,0,BATTEN);
            p.corbel(-3+s*2,4,16,DARK_OAK_STAIRS,s>0?EAST:WEST);
        }
        p.lamp(-3,4,16,1,false);
    }

    private static void store(Stonework p,WillowBank q){
        for(int i=0;i<=17;i++){
            p.frame(-3,i,-4,3,4,i%6==0?BEAM:i<6?ASHLAR:SMOOTH_SANDSTONE);
        }
        for(int s:SIDES)for(int d:SIDES){
            p.post(s*3,1,d*4,18,BEAM);
            p.post(s*3,1,d*2,18,BEAM);
            p.post(s*2,1,d*4,18,BEAM);
        }
        p.box(-1,1,4,1,4,4,AIR);
        p.box(-2,1,-3,2,5,-1,q.side()==GateRoad.SOUTH?HAY_BLOCK:BARREL);
        p.box(-2,6,-3,2,15,3,STRIPPED_OAK_WOOD);
        for(int y:new int[]{8,14}){
            for(int s:SIDES){
                p.box(-1,y,4*s,1,y+2,4*s,HONEY);
                p.box(3*s,y,-1,3*s,y+2,1,HONEY);
                p.put(0,y+1,3*s,LIT);
                p.put(2*s,y+1,0,LIT);
            }
        }
        p.box(-3,18,-4,3,18,4,BEAM);
        for(int j=0;j<=7;j++){
            int r=4-j/2;
            p.box(-r,19+j,-r-1,r,19+j,r+1,j%2==0?MINT:TEAL);
        }
        mast(p,0,27,0,6,true);
        p.across(-4,6,5,4,BATTEN);
        p.across(-4,6,4,4,BATTEN);
        for(int s:SIDES){
            p.rib(s*3,3,4,s*3,6,5,BEAM);
            p.lamp(s*2,5,5,2,false);
        }
        p.put(0,1,0,COMPOSTER);
        p.put(-2,1,2,BARREL);
    }
}
