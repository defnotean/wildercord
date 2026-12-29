package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.HouseMap;
import dev.wildercord.world.sites.oathhold.OathholdOrigin;
import java.io.*;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;

/** Compare a representative street with a measurement of the complete
 * plan. The map is a build input. It isn't evidence of a walked route. */
public final class RoomSurveyTest extends FourTradesTest {
    @Override protected int distance(){return 5;}
    @Override protected void record(){
        street("shore",-144,128,-113,159,true);
        view("rinsing",-124.734,2.73,155.918,-125.218,1.615,146.932);
        try(var map=new HouseMap(Path.of("..","..","oathhold-survey").toAbsolutePath().normalize())){
            for(int z=-OathholdOrigin.HALF_SIZE;z<OathholdOrigin.HALF_SIZE;z+=16){
                int row=z;
                server(()->map.band(level,row));
            }
            map.verify();
            server(()->map.compare(level,new BlockPos(0,169,0)));
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
}
