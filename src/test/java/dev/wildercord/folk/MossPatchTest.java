package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.MossPatch.*;
import static dev.wildercord.folk.MossPatch.Kind.*;
import static dev.wildercord.folk.RoadHand.*;
import static org.junit.jupiter.api.Assertions.*;

final class MossPatchTest {
    private static final UUID FIRST=new UUID(1,21),SECOND=new UUID(2,9),HOUND=new UUID(0,42);
    private static final BlockPos BED=new BlockPos(9,86,235),FIRE=BED.east(62);
    private static final Maker A=new Maker(FIRST,"Mery","Guest",false),B=new Maker(SECOND,"Fari","Guest",false);
    private static final Order LOOM=new Order(FIRST,SHEPHERD,240),HIVE=new Order(SECOND,BEEKEEPER,640);
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static MossPatch both(){
        return ask(BED,true).plan(LOOM).sign(A,SHEPHERD,240).plan(HIVE).sign(B,BEEKEEPER,640);
    }
    private static MossPatch fitted(){return both().stitch(BED);}
    private static Rest camp(long at,Kind kind){
        return new Rest(at,FIRE,"minecraft:overworld",at/24000,kind,
            kind==ALONE?LifeHistory.NONE:HOUND,kind==ALONE?"":"Barley");
    }
    @Test void theCommissionBindsTheWorkerTradeAndActualOuting(){
        var p=ask(BED,false);
        assertSame(p,p.plan(new Order(FIRST,SURVEYOR,240)));
        var order=p.plan(LOOM);
        assertSame(order,order.sign(A,BEEKEEPER,240));
        assertSame(order,order.sign(A,SHEPHERD,239));
        assertSame(order,order.sign(B,SHEPHERD,240));
        assertSame(order,order.sign(A.thanked(),SHEPHERD,240));
        var wool=order.sign(A,SHEPHERD,240);
        assertSame(wool,wool.sign(A,SHEPHERD,240));
        assertSame(wool,wool.stitch(BED));
        var ready=both();
        assertSame(ready,ready.stitch(BED.east()));
        var sewn=fitted();
        assertSame(sewn,sewn.stitch(BED));
        assertSame(sewn,sewn.plan(LOOM));
        assertSame(sewn,sewn.speak(BED));
    }
    @Test void replacementKeepsTheOtherSignatureAndHonoursBothOrders(){
        assertEquals(both(),ask(BED,true).plan(HIVE).sign(B,BEEKEEPER,640).plan(LOOM).sign(A,SHEPHERD,240));
        var repair=both().plan(new Order(HOUND,SHEPHERD,800));
        assertSame(repair,repair.sign(A,SHEPHERD,240));
        var third=new Maker(HOUND,"Luka","Guest",false);
        var fixed=repair.sign(third,SHEPHERD,800);
        assertEquals(B,fixed.wax().orElseThrow());
        assertEquals(third,fixed.wool().orElseThrow());
    }
    @Test void oneDogCanJoinAnExistingRestWithoutRechargingTheFirstFold(){
        var start=fitted().warm(camp(990,ALONE));
        assertEquals(COLD,start.warmth());
        assertEquals(1,start.falls());
        var used=start.use(true).use(false);
        assertEquals(0,used.falls());
        assertSame(used,used.use(true));
        assertSame(used,used.warm(camp(990,ALONE)));
        assertSame(used,used.warm(new Rest(990,FIRE.north(),"minecraft:overworld",1,WOLF,HOUND,"Tea")));
        assertSame(used,used.warm(new Rest(990,FIRE,"minecraft:the_nether",1,WOLF,HOUND,"Barley")));
        var joined=used.warm(camp(990,CINNAMON));
        assertEquals(1,joined.falls());
        assertEquals(1,joined.evenings());
        assertEquals(COLD-1,joined.warmth());
        assertSame(joined,joined.warm(camp(990,RUSK)));
        var fresh=joined.warm(camp(6290,RUSK));
        assertEquals(2,fresh.evenings());
        assertEquals(2,fresh.falls());
        var solo=fresh.warm(camp(11510,ALONE));
        assertEquals(2,solo.falls());
        assertSame(solo,solo.warm(camp(6290,CINNAMON)));
        assertSame(solo,solo.warm(new Rest(18251,FIRE,"minecraft:overworld",1,RUSK,LifeHistory.NONE,"Rusk")));
    }
    @Test void noWorkerCanGuessWhatCalKnows(){
        var rest=fitted().warm(camp(4100,WOLF));
        assertSame(rest,rest.news(SHEPHERD,FIRST));
        assertSame(rest,rest.speak(BED.west()));
        var told=rest.speak(BED);
        assertSame(told,told.speak(BED));
        assertSame(told,told.news(SHEPHERD,SECOND));
        var back=told.news(BEEKEEPER,SECOND);
        assertSame(back,back.news(BEEKEEPER,SECOND));
        assertFalse(back.wool().orElseThrow().heard());
        assertTrue(back.wax().orElseThrow().heard());
        var latest=back.warm(camp(9300,ALONE));
        assertFalse(latest.told());
        assertTrue(latest.wax().orElseThrow().heard());
        assertSame(latest,latest.news(SHEPHERD,FIRST));
        assertTrue(latest.speak(BED).news(SHEPHERD,FIRST).wool().orElseThrow().heard());
    }
    @Test void attendanceNeedsUninterruptedDryBeatsAtOneSeatWithOneDog(){
        var a=new MossRest.Attendance();
        var p=new Vec3(0,1,0);
        var dog=new Vec3(1,1,0);
        for(int tick:new int[]{32,52,72})a.sample(0,tick,p,HOUND,dog);
        assertFalse(a.settled());
        a.sample(0,92,p,SECOND,dog);
        assertTrue(a.rested());
        assertFalse(a.settled());
        a.sample(0,112,p,SECOND,dog);
        a.sample(0,132,p,SECOND,dog);
        assertTrue(a.settled());
        a.sample(0,152,p,SECOND,dog.add(.75,0,0));
        assertFalse(a.settled());
        a.sample(0,192,p,HOUND,dog);
        assertFalse(a.rested());
        for(int tick:new int[]{212,232,252})a.sample(0,tick,p,LifeHistory.NONE,Vec3.ZERO);
        assertTrue(a.rested());
        assertFalse(a.settled());
        a.sample(0,272,p.add(0,0,.61),HOUND,dog);
        assertFalse(a.rested());
        for(int tick:new int[]{292,312,332})a.sample(0,tick,p.add(0,0,.61),HOUND,dog);
        assertTrue(a.settled());
        a.sample(320,352,p,HOUND,dog);
        assertFalse(a.rested());
    }
    @Test void catchRequiresAFreshPressAndWarmthNeverClearsExistingFrost(){
        assertFalse(MossWatch.pull(true,true,3.999));
        assertTrue(MossWatch.pull(true,true,4));
        assertFalse(MossWatch.pull(true,true,Double.POSITIVE_INFINITY));
        assertFalse(MossWatch.pull(false,true,16));
        assertFalse(MossWatch.pull(true,false,16));
        assertTrue(MossWatch.fresh(0,1,140));
        assertTrue(MossWatch.fresh(139,140,140));
        assertFalse(MossWatch.fresh(140,141,140));
        assertFalse(MossWatch.fresh(16,16,140));
        assertFalse(MossWatch.fresh(16,14,140));
        assertFalse(MossWatch.fresh(16,28,140));
        var m=fitted().warm(camp(4200,WOLF));
        for(int j=0;j<COLD;j++)m=m.use(false);
        assertEquals(0,m.warmth());
        assertEquals(2,m.falls());
        assertSame(m,m.use(false));
    }
    @Test void preserveSignaturesCountsAndWhoWasActuallyPresentAcrossSaves(){
        var dog=fitted().warm(camp(6400,WOLF)).use(true).use(false).speak(BED).news(BEEKEEPER,SECOND);
        for(var state:List.of(ask(BED,true),ask(BED,false).plan(LOOM),both(),fitted(),dog,dog.warm(camp(38900,ALONE)))){
            var json=CODEC.encodeStart(JsonOps.INSTANCE,state).getOrThrow();
            assertEquals(state,CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        }
        var json=CODEC.encodeStart(JsonOps.INSTANCE,dog).getOrThrow().getAsJsonObject();
        json.remove("wool");
        assertTrue(CODEC.parse(JsonOps.INSTANCE,json).error().isPresent());
        var empty=CODEC.encodeStart(JsonOps.INSTANCE,fitted()).getOrThrow().getAsJsonObject();
        empty.addProperty("warmth",12);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,empty).error().isPresent());
    }
    @Test void guestsAndBothCraftsHaveDistinctReactions()throws Exception{
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var found=new HashSet<String>();
        for(String role:List.of("wax","wool")){
            for(String line:List.of("intro","lost","made","how","advice","come","news","curious","marked",
                    "familiar","thanks.dog","thanks.solo","need"))found.add(line+"."+role);
        }
        for(var kind:Kind.values())for(String when:List.of("heard","later","same"))
            found.add(when+"."+RoadTrip.id(kind));
        var seen=new HashSet<String>();
        for(String key:found){
            String path="company.wildercord.moss."+key;
            assertTrue(lang.has(path),key);
            String line=lang.get(path).getAsString();
            assertTrue(!line.isBlank() && seen.add(line),key);
        }
    }
}
