package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.PostNews.*;
import static org.junit.jupiter.api.Assertions.*;

class PostNewsTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private Note at(long who,long t,int event){
        return new Note(new UUID(27,who),"Darius Underhill","fishmonger",CivicRoads.pack(-416,1,641),
            169,10000+t,22000+t,event,event>=COVER?"Gideon Bram Nightingale":"");
    }

    @Test void nearbyDirectionsMoveWithTheCityAndNeverRevealAHome(){
        var from=new BlockPos(-420,1,645);
        var to=new BlockPos(-416,1,641);
        var far=new BlockPos(11911,64,-7814);
        assertEquals("6 paces northeast",directions(from,to));
        assertEquals("6 paces southwest, upstairs",directions(to,from.above(5)));
        assertEquals("right here, downstairs",directions(to.above(4),to));
        assertEquals("right here",directions(to,to.east()));
        assertEquals("5 paces south",directions(to,to.south(5)));
        var n=at(1,1,LEFT);
        assertTrue(n.mapped());
        var report=n.describe(from,BlockPos.ZERO,22800,"Gideon");
        assertEquals("Gideon",firstName("Gideon Bram Nightingale"));
        assertEquals("Darius",firstName("Darius"));
        assertTrue(report.contains("fish counter") && report.contains("Darius usually starts"));
        assertEquals(report,n.describe(from.offset(far),far,22800,"Gideon"));
        assertTrue(report.contains("6 paces northeast") && report.contains("leave at 04:00"));
        assertTrue(report.contains("06:10") && !report.contains("-416") && !report.contains("660"));
        assertTrue(n.describe(from,BlockPos.ZERO,25200,"Gideon").contains("yesterday"));
        assertTrue(at(2,2,RETURNED).describe(from,BlockPos.ZERO,22800,"Gideon Bram Nightingale").contains("back from me"));
        assertTrue(at(2,2,COVER).describe(from,BlockPos.ZERO,22800,"Davy").contains("Gideon Bram Nightingale took over"));
    }

    @Test void recentHandoverOutlastsFootTrafficAndExpiresEvenIfEitherClockPauses(){
        var heard=new PostNews();
        heard.hear(at(1,1,COVER));
        for(int i=2;i<29;i++)heard.hear(at(i,i,LEFT));
        var notes=heard.records(10030,22030);
        assertEquals(LIMIT,notes.size());
        assertTrue(notes.contains(at(1,1,COVER)));
        heard.hear(at(1,63,RETURNED));
        assertEquals(LIMIT,heard.records(10064,22064).size());
        assertEquals(at(1,63,RETURNED),heard.records(10064,22064).getFirst());
        assertFalse(heard.records(10064,22064).contains(at(1,1,COVER)));
        assertTrue(heard.records(35000,22064).isEmpty());
        heard.hear(at(2,85,SEEN));
        assertTrue(heard.records(10085,47000).isEmpty());
        heard.hear(at(2,120,SEEN));
        assertTrue(heard.records(10119,22121).isEmpty());
    }

    @Test void aReplyCannotDriftToTheNextPersonOrAnotherPlayersOffer(){
        var heard=new PostNews();
        var visitor=new UUID(91,2);
        var stranger=new UUID(98,9);
        var first=at(1,1,LEFT);
        heard.hear(first);
        heard.offer(visitor,10005,heard.records(10005,22005));
        heard.hear(at(2,6,BACK));
        assertEquals(first,heard.choice(visitor,0,10007,22007));
        assertNull(heard.choice(stranger,0,10007,22007));
        assertNull(heard.choice(visitor,1,10007,22007));
        assertNull(heard.choice(visitor,-1,10007,22007));
        assertNull(heard.choice(visitor,0,12112,22110));
        heard.end(stranger);
        assertEquals(first,heard.choice(visitor,0,10007,22007));
        heard.end(visitor);
        assertNull(heard.choice(visitor,0,10007,22007));
    }

    @Test void onlyBoundedPublicObservationsSurviveReload(){
        var diary=List.of(at(9,55,SEEN),at(3,46,RETURNED),at(1,2,LEFT));
        var data=RECORDS.encodeStart(JsonOps.INSTANCE,diary).getOrThrow();
        assertEquals(diary,RECORDS.parse(JsonOps.INSTANCE,data).getOrThrow());
        assertFalse(data.toString().contains("pillow"));
        data.getAsJsonArray().add(data.getAsJsonArray().get(0));
        data.getAsJsonArray().add(data.getAsJsonArray().get(0));
        assertTrue(RECORDS.parse(JsonOps.INSTANCE,data).error().isPresent());
        var n=diary.getFirst();
        var missing=new Note(n.id(),n.name(),"missing",n.post(),n.opening(),n.tick(),n.sky(),n.event(),"");
        assertFalse(missing.mapped());
        assertFalse(new Note(n.id(),n.name(),"baker",n.post(),n.opening(),n.tick(),n.sky(),n.event(),"").mapped());
    }
}
