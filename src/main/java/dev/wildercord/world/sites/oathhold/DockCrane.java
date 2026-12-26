package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;

/** A pair of treadwheels on opposing timber jibs. The cable, load and
 * spokes are the moving parts. Their pivot is directly over the lever. */
final class DockCrane {
    private DockCrane(){}
    private static final Block BEAM=DARK_OAK_WOOD, PINE=STRIPPED_SPRUCE_WOOD, RIM=STRIPPED_OAK_WOOD;

    static void build(Stonework p,int x,int dir){
        var q=p.facade(x,0,232,SOUTH);
        for(int a:SIDES)for(int b:SIDES){
            int u=a*6,z=8+b*4;
            base(q,u,1,z,3,3,1,LOW);
            q.box(u-2,2,z-2,u+2,4,z+2,ASHLAR);
            q.box(u-2,5,z-2,u+2,5,z+2,MID);
            q.box(u-1,6,z-1,u+1,37,z+1,BEAM);
            for(int y:new int[]{6,13,16,24,34,37}){
                base(q,u,y,z,2,2,1,y==13||y==34?PINE:DARK);
                q.put(u,y,z+2*b,GOLD);
                q.put(u+2*a,y,z,GOLD);
            }
            q.rib(u,6,z,u,11,8,RIM);
            q.rib(u,6,z,0,12,z,PINE);
            q.rib(u,18,z,-u,33,z,PINE);
            q.rib(u,18,z,u,33,8-4*b,STRIPPED_DARK_OAK_WOOD);
        }
        base(q,0,14,8,9,7,2,LOW);
        base(q,0,15,8,9,7,2,SPRUCE_PLANKS);
        q.frame(-8,16,2,8,14,DARK_OAK_FENCE);
        for(int s:SIDES){
            int u=8*s;
            q.post(u,16,2,18,BEAM);
            q.put(u,19,2,LANTERN);
            q.post(u,16,14,18,BEAM);
            q.put(u,19,14,LANTERN);
            q.across(-7,25,8+4*s,7,BEAM);
            q.post(0,16,8+4*s,34,BEAM);
            q.post(s*6,1,-3,7,BEAM);
            q.rib(s*6,7,-3,s*3,10,-3,PINE);
            q.along(s*6,7,-3,4,BEAM);
            q.lamp(s*4,9,-3,3,false);
        }
        q.across(-6,10,-3,6,BEAM);
        for(int a=-6;a<=6;a++){
            q.along(a,11,-4,2,a%3==0?GOLD:dir>0?BLUE:TEAL);
            q.put(a,10,-4,a%3==0?LIT:INDIGO);
        }

        for(int z=-1;z<=1;z++){
            ring(q,0,25,z,10,z==0?PINE:BEAM);
            ring(q,0,25,z,9,z==0?DARK:RIM);
        }
        for(int i=0;i<24;i++){
            double theta=Math.PI*i/12;
            for(int z=-1;z<=1;z++)ray(q,0,25,z,theta,9.8,10.75,i%3==0?COPPER:PINE);
            ray(q,0,25,-2,theta,9,10,i%3==0?GOLD:DARK);
        }
        q.box(-1,24,-2,1,26,12,BEAM);
        q.box(-1,24,-3,1,26,-3,COPPER);
        q.put(0,25,-4,LIT);
        q.put(0,24,-3,GOLD);
        q.box(-9,35,2,9,36,14,SPRUCE_PLANKS);
        q.frame(-9,36,2,9,14,BEAM);
        q.frame(-9,37,2,9,14,DARK_OAK_FENCE);
        for(int t:SIDES){
            int z=8+2*t;
            q.box(-2,36,z-1,2,50,z+1,BEAM);
            q.box(-2,46,z-1,2,47,z+1,GOLD);
            q.rib(0,49,z,38*dir,42,z,BEAM);
            q.rib(0,49,z,-15*dir,42,z,BEAM);
            q.rib(0,48,z,20*dir,41,z,RIM);
            q.rib(6*dir,27,z,27*dir,40,z,BEAM);
            q.rib(6*dir,26,z,28*dir,40,z,PINE);
            q.rib(6*dir,32,z,18*dir,40,z,PINE);
            for(int a=-15;a<=43;a++){
                int u=a*dir;
                q.post(u,40,z,41,a%6==0?BEAM:PINE);
                q.put(u,42,z,a%6==0?GOLD:DARK_OAK_FENCE);
                if(a%6==0){
                    q.along(u,40,6,10,BEAM);
                    q.put(u,41,z+t,BRASS);
                }
                q.put(u,41,8+t,OAK_PLANKS);
            }
            int weight=-13*dir;
            q.post(weight,34,z,40,BEAM);
            q.box(weight-2,33,z-1,weight+2,36,z+1,LOW);
            q.frame(weight-2,34,z-1,weight+2,z+1,COPPER);
            q.put(weight,32,z,SHROOMLIGHT);
            q.put(weight,31,z,BRASS);
            q.along(43*dir,41,6,10,DARK);
            q.lamp(43*dir,40,z,2,false);
        }
        for(int a=-15;a<=43;a++)q.put(a*dir,41,8,SPRUCE_PLANKS);
        q.box(38*dir-5,41,7,38*dir+5,42,9,BEAM);
        for(int d:SIDES)q.along(38*dir+4*d,42,6,10,GOLD);
        base(q,0,51,8,4,4,2,LOW);
        needle(q,0,52,8,4,6,dir>0?TEAL:BLUE,GOLD);
        mast(q,0,59,8,5,true);
        banner(q.facade(-dir*13,0,4,NORTH),0,32,0,2,11,dir>0?BLUE:TEAL);
        q.along(-dir*13,33,4,7,BEAM);
        q.box(-2,1,0,2,1,1,DARK);
        for(int i:SIDES){
            q.put(i*2,2,0,COPPER);
            q.put(i*2,3,0,LANTERN);
        }
        q.put(0,1,0,GOLD);
        q.put(0,2,0,LEVER.defaultBlockState().setValue(LeverBlock.FACE,AttachFace.FLOOR)
            .setValue(LeverBlock.FACING,NORTH));
    }
}
