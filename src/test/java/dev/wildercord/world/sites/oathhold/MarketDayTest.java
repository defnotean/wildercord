package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class MarketDayTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}


    @Test void checkEveryWorkingPlaceAndExchange(){
        int attendants=0;
        var stories=new java.util.HashSet<String>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            var q=MarketDay.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(q==null)continue;
            attendants++;
            assertEquals(q,MarketDay.read(q.key(),p.archetype()));
            var fair=q.square();
            var home=new net.minecraft.core.BlockPos(p.lx()-fair.x,0,p.lz()-fair.z);
            for(var stop:MarketDay.Stop.values()){
                var dest=q.where(home,stop);
                var lot=fair.plan();
                String at=q+" "+stop+" "+dest;
                assertTrue(lot.at(dest.getX(),0,dest.getZ()).isSolidRender(),at);
                for(int h=1;h<=2;h++){
                    var above=lot.at(dest.getX(),h,dest.getZ());
                    assertTrue(above==null || above.isAir(),at+" "+above);
                }
            }
            long cue=q.announcement(73459);
            assertEquals(73459,LaneTrip.begin(cue));
            assertEquals(MarketDay.Stop.BREAK,q.station(q.opening()));
            assertEquals(MarketDay.Stop.BREAK,q.station(24000+q.opening()+552));
            if(q.front()>0)assertEquals(MarketDay.Stop.DESK,q.station(2350));
            for(int i=0;i<4;i++){
                String words=WindowTalk.words(cue,i*LaneTrip.CHANGE+8);
                boolean speaks=(i%2==0)==(q.side()<0);
                assertEquals(speaks,!words.isBlank());
                if(speaks && i==0)assertTrue(stories.add(words),words);
            }
        }
        assertEquals(64,attendants);
        assertEquals(32,stories.size());
    }
}
