package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.NumberNineMap.Bearing.*;
import static dev.wildercord.folk.NumberNineMap.Sign.*;
import static dev.wildercord.folk.NumberNineMap.Step.*;
import static org.junit.jupiter.api.Assertions.*;

final class NumberNineTest {
    private static final UUID FIRST=new UUID(1,21),SECOND=new UUID(2,9);
    private static final BlockPos BED=new BlockPos(1320,60,319),DESK=BED.east(160),AT=DESK.south(96);
    private static final Hut OWNER=new Hut(FIRST,DESK,44);
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static NumberNineMap field(){return NumberNineMap.start(BED,true,3,2).fit(OWNER,3,4);}
    private static NumberNineMap trace(){return field().trace(TEMPLE,AT,4,1500);}
    private static NumberNineMap ink(){return trace().write(FIRST,true,4,2000);}
    private static NumberNineMap home(){return ink().seal(FIRST,5,2800).deliver(BED,5,3000);}

    @Test void pressesAreLocalToTheRouteAndCanNeverReplaceTheFirstAddress(){
        var m=field();
        for(var site:List.of(BED.south(95),DESK.above(320),DESK.north(95)))assertSame(m,m.trace(STEP,site,5,0));
        assertSame(m,m.trace(BELL,AT,5,1));
        var rubbing=m.trace(STEP,AT,5,2);
        assertEquals(TRACE,rubbing.step());
        assertSame(rubbing,rubbing.trace(TEMPLE,AT.west(40),7,3));
        assertSame(rubbing,rubbing.mark(BED));
        assertEquals(AT,rubbing.address(DOOR).orElseThrow());
        assertEquals(HUT,rubbing.next(DOOR));
    }
    @Test void newNameOnANewSheetEvenIfOnlyTheWriterDisappears(){
        var m=ink();
        var other=new Hut(SECOND,DESK.west(23),44);
        assertSame(m,m.pass(other,6,9600));
        assertSame(m,m.pass(other,7,2599));
        assertSame(m,m.pass(new Hut(SECOND,DESK,33),7,9700));
        assertSame(m,m.seal(SECOND,5,8400));
        var move=m.pass(other,7,2600);
        assertTrue(move.own(SECOND));
        assertEquals(TRACE,move.step());
        assertEquals(m.door(),move.door());
        assertFalse(move.lettered());
        assertSame(move,move.write(FIRST,true,7,3080));
        var second=move.write(SECOND,false,7,3100);
        assertEquals(SEALED,second.seal(SECOND,8,3300).step());
    }
    @Test void realDawnAndTimeForInkAreBothRequired(){
        var m=ink();
        assertSame(m,m.seal(FIRST,4,5700));
        assertSame(m,m.seal(FIRST,5,2199));
        var sent=m.seal(FIRST,5,2200);
        assertEquals(SEALED,sent.step());
        assertSame(sent,sent.deliver(BED.north(),7,2400));
        var original=sent.deliver(BED,7,2400);
        assertEquals(READ,original.step());
        assertSame(original,original.deliver(BED,8,3800));
        assertSame(original,original.tell(SECOND));
        var told=original.tell(FIRST);
        assertEquals(0,told.told());
        assertSame(told,told.tell(FIRST));
        assertSame(told,told.pass(new Hut(SECOND,BED,44),18,20800));
    }
    @Test void anInvitationCanBeChangedBeforeTheSheetIsUsed(){
        var m=home();
        assertSame(m,m.invite(HIVE,5,9800));
        assertSame(m,m.invite(HIVE,6,3199));
        var later=m.invite(HIVE,6,3200);
        assertEquals(m,later.defer());
        assertSame(later,later.trace(BELL,AT,6,3700));
        var honey=later.trace(HIVE,AT,6,4000);
        assertSame(honey,honey.defer());
        assertSame(honey,honey.share(DESK,6,4200));
        var shown=honey.share(BED,6,4700);
        assertEquals(1,shown.visits());
        assertSame(shown,shown.share(BED,7,5100));
        assertSame(shown,shown.invite(HIVE,7,8000));
        var turn=shown.invite(FIRE,7,7800);
        assertSame(turn,turn.trace(FIRE,AT.east(63),7,8000));
        var found=turn.trace(FIRE,AT.east(64),7,8000);
        assertEquals(AT.east(64),found.address(CARD).orElseThrow());
        assertEquals(2,found.share(BED,7,8200).tell(FIRST).told());
    }
    @Test void aLostCompassCanBeReplacedWithoutMovingAPrivateMarker(){
        var m=home().mark(BED.west(342));
        assertSame(m,m.refit(0));
        assertSame(m,m.refit(44));
        var refit=m.refit(-121);
        assertEquals(-121,refit.hut().issue());
        assertEquals(PIN,refit.next(DOOR));
        assertEquals(HUT,refit.next(PIN));
        assertEquals(DESK,refit.address(HUT).orElseThrow());
        assertEquals(BED,refit.address(PILLOW).orElseThrow());
        assertEquals(AT,refit.address(DOOR).orElseThrow());
        assertEquals(BED.west(342),refit.address(PIN).orElseThrow());
        assertEquals(refit.door(),m.door());
    }
    @Test void aDateOrASealCannotBeLoadedWithoutItsOriginalEvidence(){
        var a=NumberNineMap.start(BED,false,1,0);
        var b=home().invite(BLOSSOM,8,7200).trace(BLOSSOM,AT,8,7800);
        var c=b.share(BED,8,8100).mark(BED.above(4)).tell(FIRST);
        for(var step:List.of(a,field(),trace(),ink(),ink().seal(FIRST,5,3100),home(),b,c)){
            var data=CODEC.encodeStart(JsonOps.INSTANCE,step).getOrThrow();
            assertEquals(step,CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        }
        var changed=CODEC.encodeStart(JsonOps.INSTANCE,c).getOrThrow().getAsJsonObject();
        changed.remove("door");
        assertTrue(CODEC.parse(JsonOps.INSTANCE,changed).error().isPresent());
        var phantom=CODEC.encodeStart(JsonOps.INSTANCE,field()).getOrThrow().getAsJsonObject();
        phantom.addProperty("step","SEALED");
        assertTrue(CODEC.parse(JsonOps.INSTANCE,phantom).error().isPresent());
    }
    @Test void everyImpressionHasItsOwnDialogueAndCallback()throws Exception{
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var keys=new ArrayList<String>();
        for(var side:Bearing.values())keys.add("to."+RoadTrip.id(side));
        for(var sign:Sign.values()){
            var fields=sign==TEMPLE || sign==STEP?List.of("press","inspect"):
                List.of("press","take","sign","ask","thanks","heard","recall");
            for(String part:fields)keys.add(part+"."+RoadTrip.id(sign));
        }
        for(var step:Step.values())if(step!=READ)keys.add("guide."+RoadTrip.id(step));
        var seen=new HashSet<String>();
        for(var key:keys){
            String path="company.wildercord.nine."+key;
            assertTrue(lang.has(path),key);
            String line=lang.get(path).getAsString();
            assertTrue(seen.add(line) && !line.isBlank(),key);
        }
    }
}
