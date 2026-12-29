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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.PaxLedger.*;
import static dev.wildercord.folk.PaxLedger.Kind.*;
import static dev.wildercord.folk.RoadTrip.Activity.*;
import static org.junit.jupiter.api.Assertions.*;

final class PaxLedgerTest {
    private static final BlockPos BED=new BlockPos(-45,65,39),FOOT=BED.south(190),
        FIRE=FOOT.east(7),MINE=FOOT.west(83);
    private static final String WORLD="minecraft:overworld";
    private static final UUID OWNER=new UUID(3,98),OTHER=new UUID(4,78);

    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static PaxLedger trio(){
        return EMPTY.witness(ROOT,FOOT,WORLD,4).witness(FROST,FOOT.east(),WORLD,8)
            .witness(CINDER,FOOT.west(),WORLD,11);
    }
    private static PaxLedger help(PaxLedger p,Kind k){
        return p.ask(k,k==FROST,BED).meet(OWNER,"Lena",k.act,800,k==CINDER)
            .finish(OWNER,k.act,800,MINE).house(k,BED);
    }

    @Test void theOldUndatedPrintNeverManufacturesAWitness(){
        var old=EMPTY.legacy();
        assertSame(old,old.legacy());
        assertTrue(old.track(HEEL).orElseThrow().place().isEmpty());
        assertEquals(0,old.mask());
        var service=help(old,HEEL);
        assertEquals(25,service.percent());
        assertSame(service,service.legacy());
        assertTrue(service.track(ROOT).isEmpty());
        var named=help(service.witness(ROOT,FOOT,WORLD,1),ROOT);
        assertEquals(25,named.percent());
        assertEquals(HEEL.bit|ROOT.bit,named.mask());
        var onlyKnown=trio();
        assertSame(onlyKnown,onlyKnown.legacy());
        assertTrue(onlyKnown.track(HEEL).isEmpty());
        assertSame(onlyKnown,onlyKnown.witness(HEEL,MINE,WORLD,30));
    }
    @Test void laterKillsPreserveTheFirstSpotAndTheCurrentCommission(){
        var p=EMPTY.witness(FROST,FOOT,WORLD,17).ask(FROST,true,BED);
        assertSame(p,p.witness(FROST,FIRE,WORLD,18));
        assertSame(p,p.witness(ROOT,FIRE,"",18));
        assertSame(p,p.ask(ROOT,false,BED));
        var another=p.witness(CINDER,FIRE,WORLD,20);
        assertEquals(p.job(),another.job());
        assertEquals(FOOT,another.track(FROST).orElseThrow().place().orElseThrow());
        assertEquals(17,another.track(FROST).orElseThrow().day());
        assertTrue(another.defer().job().isEmpty());
        assertTrue(another.defer().ask(CINDER,false,BED).job().isPresent());
    }
    @Test void theOrdinaryWalkMealAndCraftMustReallyFinishWithTheSamePerson(){
        for(var k:List.of(ROOT,FROST,CINDER)){
            var order=trio().ask(k,false,BED);
            var wrong=k==ROOT?PICNIC:WALK;
            assertSame(order,order.meet(OWNER,"Lena",wrong,60,false));
            var started=order.meet(OWNER,"Lena",k.act,60,true);
            assertSame(started,started.house(k,BED));
            assertSame(started,started.finish(OTHER,k.act,60,MINE));
            assertSame(started,started.finish(OWNER,k.act,61,MINE));
            assertSame(started,started.finish(OWNER,wrong,60,MINE));
            var retry=started.meet(OTHER,"Ted",k.act,95,true);
            assertSame(retry,retry.finish(OWNER,k.act,60,MINE));
            var ready=retry.finish(OTHER,k.act,95,MINE);
            assertSame(ready,ready.finish(OTHER,k.act,95,MINE));
            assertSame(ready,ready.defer());
            assertSame(ready,ready.house(k,BED.east()));
            var home=ready.house(k,BED);
            assertEquals(k.bit,home.mask());
            assertEquals(k.bit,home.quiet());
            assertSame(home,home.house(k,BED));
            assertSame(home,home.ask(k,false,BED));
            assertSame(home,home.tell(k,OWNER));
            var known=home.tell(k,OTHER);
            assertSame(known,known.tell(k,OTHER));
            assertTrue(known.track(k).orElseThrow().hand().orElseThrow().heard());
        }
    }
    @Test void residentDetailSurvivesOtherWorkAndEveryClerkHasTheirOwnNews(){
        var one=help(trio(),FROST);
        var two=help(one,CINDER);
        var three=help(two,ROOT);
        assertEquals(25,one.percent());
        assertEquals(40,two.percent());
        assertEquals(55,three.percent());
        assertEquals(FROST.bit,three.silver());
        assertEquals(CINDER.bit,three.quiet());
        var news=three.tell(CINDER,OWNER);
        for(var k:List.of(FROST,ROOT,CINDER))
            assertEquals(k==CINDER,news.track(k).orElseThrow().hand().orElseThrow().heard());
        assertSame(news,news.witness(CINDER,MINE,WORLD,24));
        var all=new HashSet<Kind>();
        for(int i=0;i<3;i++)all.add(PaxNest.caller(three.mask(),14+i));
        assertEquals(3,all.size());
        assertFalse(all.contains(HEEL));
    }
    @Test void offeringABootIsDeliberateAndCannotRepeatOnOneHearth(){
        var one=help(trio(),FROST);
        assertEquals(25,one.repair(100,51));
        assertEquals(7,one.repair(100,7));
        assertEquals(0,one.repair(100,0));
        assertEquals(0,EMPTY.repair(500,121));
        assertSame(one,one.share(512,FIRE,ROOT,12,2,613));
        var mended=one.share(512,FIRE,FROST,12,2,613);
        assertSame(mended,mended.share(512,FIRE,FROST,12,3,2613));
        assertSame(mended,mended.share(1024,FIRE,FROST,12,3,1812));
        assertSame(mended,mended.share(1024,FIRE,FROST,12,2,4910));
        var supper=mended.share(1024,FIRE.south(),FROST,0,2,1631);
        assertEquals(613,supper.serviceTick());
        assertFalse(supper.ready(3,1812));
        assertTrue(supper.ready(3,1813));
        assertSame(supper,supper.report(BED.above()));
        var known=supper.report(BED);
        assertTrue(known.last().orElseThrow().read());
        assertSame(known,known.report(BED));
        assertFalse(known.share(6030,FIRE,FROST,3,4,6244).last().orElseThrow().read());
    }
    @Test void reloadCannotDuplicateARoomOrAttachASeedToAnEmptyHouse(){
        var job=trio().ask(CINDER,true,BED);
        var started=job.meet(OWNER,"Lena",BENCH,303,false);
        var ready=started.finish(OWNER,BENCH,303,MINE);
        var house=ready.house(CINDER,BED).tell(CINDER,OWNER);
        var supper=house.share(613,FIRE,CINDER,21,7,701).report(BED);
        for(var p:List.of(EMPTY,EMPTY.legacy(),job,started,ready,house,supper)){
            var data=CODEC.encodeStart(JsonOps.INSTANCE,p).getOrThrow();
            assertEquals(p,CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        }
        var duplicate=CODEC.encodeStart(JsonOps.INSTANCE,trio()).getOrThrow().getAsJsonObject();
        var tracks=duplicate.getAsJsonArray("tracks");
        tracks.add(tracks.get(0).deepCopy());
        assertTrue(CODEC.parse(JsonOps.INSTANCE,duplicate).error().isPresent());
        var broken=CODEC.encodeStart(JsonOps.INSTANCE,supper).getOrThrow().getAsJsonObject();
        broken.getAsJsonArray("tracks").remove(2);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,broken).error().isPresent());
    }
    @Test void everyTenantGetsIndependentResponses()throws Exception{
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var distinct=new HashSet<String>();
        for(var k:Kind.values())for(String part:List.of("door","start","go","invite","hush","beat","supply",
            "quiet","noisy","fit","settled","home","fire","supper","return","thanks")){
            String key="company.wildercord.pax."+part+"."+k.id();
            assertTrue(lang.has(key),key);
            String words=lang.get(key).getAsString();
            assertFalse(words.isBlank());
            assertTrue(distinct.add(words),key);
        }
    }
}
