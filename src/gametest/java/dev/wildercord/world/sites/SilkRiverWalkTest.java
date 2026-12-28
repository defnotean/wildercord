package dev.wildercord.world.sites;

import static dev.wildercord.world.sites.oathhold.SilkRiver.*;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.AABB;

/** Both approaches and the four cuts of the play. Measure the usable
 * path and block light when the player would otherwise be in darkness. */
public final class SilkRiverWalkTest extends CrewWalkTest {
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 72;}
    @Override protected int delay(boolean first){return first?66:16;}

    private void inspect(){
        var hook=Blocks.CHISELED_COPPER.waxed().weathered();
        int light=15;
        for(int i=0;i<COUNT;i++){
            int x=WEST+i*PITCH;
            check(level.getBlockState(new BlockPos(x-3,170,Z-2)).is(hook),"frame "+i);
            check(level.getBlockState(new BlockPos(x,177,Z)).is(hook),"beam "+i);
            for(int u=x-3;u<=x+3;u++)for(int y=171;y<=175;y++){
                var paper=new BlockPos(u,y,Z-1);
                check(level.getBlockState(paper).isAir(),"through the paper at "+paper);
            }
        }
        var play=level.getBlockState(new BlockPos(-70,170,-38));
        check(play.is(Blocks.LECTERN) && play.getValue(LecternBlock.HAS_BOOK),"the ferryman's story");
        for(int x=-71;x<=-27;x++)for(int z=Z;z<=Z+1;z++){
            var floor=new AABB(x+.04,170.02,z+.04,x+.96,172.65,z+.96);
            check(level.noCollision(floor) && !level.noCollision(floor.move(0,-.13,0)),
                "lane closed at "+x+" "+z);
            light=Math.min(light,level.getBrightness(LightLayer.BLOCK,new BlockPos(x,170,z)));
        }
        System.out.println("SILK Four suspended carp, a book and 90 paving stones. Lowest block light "+light);
        check(light>=4,"an unlit gap "+light);
    }

    @Override protected void record(){
        street("willow",-130,-107,18,37,true);
        time(2829);
        view("street",-71.118,2.638,-35.578,-64.5,4.213,-36.851);
        loaded(-66,8,Z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,270);
        server(this::inspect);
        view("morning",-61.47,2.62,-36.58,-51.5,3.92,-36.5);
        view("wall",-61.47,2.62,-36.58,-51.5,4.83,-36.71);
        view("boat",-66.31,3.534,-35.267,-66.037,3.32,-38.5);
        view("persimmon",-68.824,4.887,-35.098,-65.331,5.431,-36.583);
        view("silk",-69.06,5.611,-35.12,-65.126,5.31,-36.5);
        view("jade",-57.939,4.151,-35.881,-53.931,5.187,-36.737);
        view("fish",-53.891,3.47,-35.269,-53.99,3.347,-38.513);
        view("gold",-45.982,4.32,-35.654,-41.892,5.363,-36.715);
        view("return",-45.712,2.634,-35.63,-38.391,4.376,-36.946);
        view("amethyst",-27.534,4.073,-36.981,-30.026,5.341,-36.619);
        view("roof",-30.306,3.448,-33.706,-29.539,3.28,-38.5);
        time(12873);
        view("dusk",-70.971,2.668,-35.573,-64.511,4.667,-36.821);
        view("lanterns",-59.119,2.663,-36.292,-52.291,4.521,-36.772);
        time(14400);
        view("night",-61.47,2.62,-36.58,-51.5,3.92,-36.5);
        view("towpath",-71.091,2.673,-35.501,-64.3,4.524,-36.738);
        view("eastern",-25.719,2.624,-35.316,-31.502,4.256,-36.711);
        view("moon",-55.613,3.137,-35.897,-53.619,3.517,-38.726);
        server(this::inspect);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
