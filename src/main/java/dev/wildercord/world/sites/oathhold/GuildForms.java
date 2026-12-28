package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The turned wood, copper rims and strung signs used in the commons. */
final class GuildForms {
    private GuildForms(){}
    static final Block BEAM=STRIPPED_DARK_OAK_LOG, PINE=STRIPPED_SPRUCE_LOG;
    static final Block IVORY=BONE_BLOCK, RED=RED_NETHER_BRICKS, COAL=POLISHED_BLACKSTONE;
    static final Block SILVER=IRON_BLOCK, LEAF_TILE=DYED_TERRACOTTA.green();

    static void oval(Stonework p,int cx,int cy,int cz,int w,int h,int dep,Block tile){
        for(int y=-h;y<=h;y++)for(int z=-dep;z<=dep;z++){
            double part=1-pow((y+.0)/(h+.3),2)-pow((z+.0)/(dep+.3),2);
            if(part<0)continue;
            int width=(int)floor((w+.4)*sqrt(part));
            p.across(cx-width,cy+y,cz+z,cx+width,tile);
        }
    }

    static void axle(Stonework p,int x,int y,int z,int r,int ends,Block band,Block spoke){
        ring(p,x,y,z,r,band);
        for(int i=0;i<ends;i++)ray(p,x,y,z,PI*2*i/ends,0,r-1,spoke);
        p.put(x,y,z,GOLD);
    }

    static void flag(Stonework p,int x,int y,int z,int side,Block cloth){
        p.post(x,y,z,y+6,BEAM);
        p.put(x,y+7,z,GOLD);
        for(int i=1;i<=5;i++){
            int h=y+(i>2?5:6);
            p.post(x+i*side,h-(i>4?0:2),z,h,i==1?LIT:cloth);
        }
    }
}
