package dev.wildercord.client.oathhold;

import com.google.gson.JsonParser;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.Procession;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class WorkshopSoundTest {
    private static Set<String> keys;
    private static final long LATE=4_065_687_123L;
    @BeforeAll static void before() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        try(var in=WorkshopSoundTest.class.getResourceAsStream("/assets/wildercord/kit_sounds.json")){
            assertNotNull(in);
            keys=Set.copyOf(JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("events").keySet());
        }
    }
    private static void present(String key){
        assertTrue(keys.contains(key.startsWith("yard_")?key:"house_"+key),key);
    }

    @Test void countActualPrepAndWrappingStrokesButNeverSoundTheOffer(){
        var kinds=new HashSet<Integer>();
        for(var f:StreetCook.people()){
            kinds.add(f.kind());
            for(long sample:new long[]{1_000,LATE}){
                // The step repeats before the wrist returns to the same
                // angle. Start on a true cycle boundary for this cook.
                long base=sample-round(f.local(sample)*f.period());
                int board=0,parcel=0;
                for(long t=base;t<base+f.period();t++){
                    var key=WorkshopSound.at(f,t);
                    if(key==null)continue;
                    present(key);
                    assertEquals(0,f.offer(t));
                    double wrist=CookHands.stroke(f,t);
                    if(f.prepare(t)>.99){
                        board++;
                        double y=switch(f.kind()){
                            case 0->cos(wrist);
                            case 1,2->sin(wrist);
                            default->sin(2*wrist);
                        };
                        assertTrue(y<-.72);
                    }else{
                        parcel++;
                        assertEquals("cloth",key);
                        assertEquals(1,f.finish(t),1e-6);
                        assertTrue(cos(wrist)<-.92);
                    }
                }
                assertEquals(1,board,"preparing "+f.id());
                assertEquals(1,parcel,"finishing "+f.id());
            }
        }
        assertEquals(Set.of(0,1,2,3),kinds);
    }

    @Test void eachBellSwingsOnTheSoundAndTheSmithTurnsAwayInSilence(){
        var houses=new HashSet<BellHouse>();
        for(var f:BellFoundry.ALL){
            int taps=0;
            for(long t=LATE;t<LATE+f.period();t++){
                String cue=WorkshopSound.at(f,t);
                if(cue==null)continue;
                present(cue);
                if(!cue.equals("toll"))continue;
                assertEquals(BellFoundry.Role.FOUNDER,f.job());
                assertTrue(f.beat(t)==216 || f.beat(t)==395);
                assertEquals(1,f.tap(t));
                assertEquals(0,f.call(t));
                taps++;
                houses.add(f.house());
            }
            assertEquals(f.job()==BellFoundry.Role.FOUNDER?2:0,taps);
        }
        assertEquals(Set.copyOf(BellHouse.ALL),houses);
        var strikes=new HashSet<String>();
        for(var f:BenchHand.ALL){
            int blows=0;
            for(long t=LATE;t<LATE+384;t++){
                String cue=WorkshopSound.at(f,t);
                if(cue==null)continue;
                present(cue);
                assertFalse(f.runner());
                assertTrue(f.phase(t)<216);
                if(f.job()!=BenchHand.Craft.SMITH)continue;
                assertEquals(11,GuildLane.blow(f.phase(t)));
                strikes.add(cue);
                blows++;
            }
            if(!f.runner() && f.job()==BenchHand.Craft.SMITH)assertEquals(3,blows);
        }
        assertEquals(Set.of("billet","heavy","ring"),strikes);
    }

    @Test void oneCupOnlyTheRunnerSoundsBothChangesOfHands(){
        int calls=0;
        for(var f:Teahouse.ALL)for(long t=LATE;t<LATE+368;t++){
            String key=WorkshopSound.at(f,t);
            if(key!=null)present(key);
            if(f.part()==Teahouse.Part.TASTE){
                boolean changed=f.bowl(t-1,true)!=f.bowl(t,true);
                assertEquals(changed,key!=null);
                if(changed){
                    calls++;
                    assertEquals("cups",key);
                    assertTrue(f.pass(t)>.9);
                    assertEquals(f.bowl(t-1,false),f.bowl(t,false));
                }
            }
            if(f.part()==Teahouse.Part.LIGHT || f.part()==Teahouse.Part.LUTE || f.part()==Teahouse.Part.BEAT)
                assertNull(key);
        }
        assertEquals(2,calls);
    }

    @Test void allGuildSquaresHaveWorkingToolsAndQuietConversations(){
        var squares=new HashSet<GuildSquare>();
        var sounds=new HashSet<String>();
        for(var f:GuildHand.ALL){
            long previous=-1;
            for(long t=LATE;t<LATE+f.period();t++){
                String key=WorkshopSound.at(f,t);
                if(key==null)continue;
                present(key);
                assertFalse(f.speaking(t));
                assertTrue(f.step(t).work()>.58);
                assertTrue(t-previous>=20);
                previous=t;
                squares.add(f.square());
                sounds.add(key);
            }
        }
        assertEquals(GuildHand.ALL.size()/GuildHand.CREW,squares.size());
        assertTrue(sounds.containsAll(List.of("heavy","knock","windlass","cups","broom","click","bolt","write")),sounds.toString());
    }

    @Test void everyQuayAndStreetGroupHasRealSparseAccents(){
        var heard=new HashSet<String>();
        for(List<? extends Procession> group:List.of(MarketHand.ALL,DockHand.ALL,RiverHand.ALL,
                FogHand.ALL,WashDay.ALL,LoftFolk.ALL,FeatherFolk.ALL)){
            int hits=0;
            for(Procession f:group)for(long t=LATE;t<LATE+960;t++){
                String cue=WorkshopSound.at(f,t);
                if(cue==null)continue;
                present(cue);
                assertTrue(f.step(t).work()>.58);
                if(f instanceof RiverHand || f instanceof DockHand || f instanceof WashDay)
                    assertTrue(sin(t*.266+f.id())<-.96, cue);
                assertNull(WorkshopSound.at(f,t+1));
                heard.add(cue);
                hits++;
            }
            assertTrue(hits>0,group.getFirst().getClass().getSimpleName());
        }
        assertTrue(heard.containsAll(Set.of("rig","block","windlass","cloth","turn","leaf","cups")),heard.toString());
    }
}
