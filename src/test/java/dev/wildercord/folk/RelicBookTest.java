package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.RelicBook.*;
import static dev.wildercord.folk.RelicBook.Family.*;
import static dev.wildercord.folk.RelicBook.Relic.*;
import static dev.wildercord.folk.RelicStudy.Cue.*;
import static org.junit.jupiter.api.Assertions.*;

final class RelicBookTest {
    private static final UUID GUEST=new UUID(1412,98),PATIENT=new UUID(8871,29),MAKER=new UUID(2153,9),OTHER=new UUID(10,722);
    private static final BlockPos BED=new BlockPos(90,61,-71),HALL=BED.west(400),BENCH=BED.south(213);
    private static final Lesson WORK=new Lesson(MAKER,"Aster Day","guest",BENCH,1000,2);
    private static final Field SEEN=new Field(HALL,0,2100,false,194);
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static Story invited(Family part){return Story.begin(part,GUEST,PATIENT,BED,part!=HANA,part==NIKO);}
    private static Story field(Family part){
        return invited(part).start(WORK).made(MAKER,BENCH,1000,"guest");
    }
    private static Story ready(Family part){
        return field(part).finish(SEEN).certify(MAKER).learn(PATIENT);
    }
    private static RelicBook round(RelicBook book){
        var json=RelicBook.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        var loaded=RelicBook.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(book,loaded);
        return loaded;
    }
    @Test void aWorkerSignsOnlyTheirOwnAppointment(){
        var d=invited(HANA).start(WORK);
        assertSame(d,d.made(OTHER,BENCH,1000,"guest"));
        assertSame(d,d.made(MAKER,BENCH.east(),1000,"guest"));
        assertSame(d,d.made(MAKER,BENCH,1001,"guest"));
        assertSame(d,d.made(MAKER,BENCH,1000,"somebody"));
        assertSame(d,d.finish(SEEN));
        var c=field(HANA);
        assertFalse(c.canTrain(OTHER,4,3399));
        assertFalse(c.canTrain(OTHER,3,3400));
        assertTrue(c.canTrain(OTHER,4,3400));
        assertSame(c,c.finish(new Field(HALL,0,900,false,52)));
        var done=c.finish(SEEN);
        assertSame(done,done.certify(OTHER));
        assertSame(done,done.learn(PATIENT));
        assertSame(done,done.request(PATIENT,TOOL));
        round(new RelicBook(List.of(done)));
    }
    @Test void ordersArePerPlayerAndPerTrial(){
        var book=EMPTY;
        for(var f:Family.values())book=book.replace(null,ready(f).request(PATIENT,TOOL));
        book=round(book);
        var here=book.forFamily(HANA);
        assertSame(here,here.claim(OTHER,"crucible",HALL,92,false));
        assertSame(here,here.claim(GUEST,"leyline",HALL,92,false));
        assertSame(here,here.claim(GUEST,"unknown",HALL,92,false));
        var done=here.claim(GUEST,HANA.trial,HALL,92,false);
        assertEquals(TOOL,done.last().orElseThrow().relic());
        assertEquals(1,done.count());
        assertSame(done,done.claim(GUEST,HANA.trial,HALL,93,true));
        var next=round(book.replace(here,done));
        assertTrue(next.forFamily(HANA).order().isEmpty());
        assertEquals(TOOL,next.forFamily(MARA).order().orElseThrow());
        assertEquals(TOOL,next.forFamily(NIKO).order().orElseThrow());
        assertSame(next,next.replace(here,here.cancel(PATIENT)));
        var foreign=Story.begin(MARA,OTHER,PATIENT,BED,false,false);
        assertSame(next,next.replace(next.forFamily(MARA),foreign));
    }
    @Test void aDuplicateOpeningCannotSpendTheNextRequest(){
        var s=ready(MARA).request(PATIENT,WEAPON).claim(GUEST,"leyline",HALL,1289,true);
        assertTrue(s.news(TEACHER) && s.news(HOST));
        assertSame(s,s.request(PATIENT,TOOL));
        assertSame(s,s.tell(OTHER,HOST));
        var t=s.tell(PATIENT,HOST).request(PATIENT,TOOL);
        assertTrue(t.news(TEACHER));
        var pending=round(new RelicBook(List.of(t))).forFamily(MARA);
        assertSame(pending,pending.claim(GUEST,"leyline",HALL,1289,true));
        assertEquals(TOOL,pending.order().orElseThrow());
        var shown=pending.tell(MAKER,TEACHER);
        assertFalse(shown.news(TEACHER));
        var second=shown.claim(GUEST,"leyline",HALL,721,false);
        assertEquals(2,second.count());
        assertFalse(second.last().orElseThrow().apex());
        assertTrue(second.news(HOST) && second.news(TEACHER));
        round(new RelicBook(List.of(second)));
    }
    @Test void anErasedOrUnconfirmedPreferenceNeverAltersALootRoll(){
        var s=ready(NIKO);
        assertSame(s,s.request(OTHER,WEAPON));
        assertSame(s,s.claim(GUEST,NIKO.trial,HALL,121,true));
        var chosen=s.request(PATIENT,WEAPON);
        assertSame(chosen,chosen.request(PATIENT,TOOL));
        assertSame(chosen,chosen.cancel(OTHER));
        assertEquals(s,chosen.cancel(PATIENT));
        assertSame(EMPTY,EMPTY.replace(chosen,chosen.cancel(PATIENT)));
    }
    @Test void noDuplicateOrContradictorySavedOrders(){
        var book=EMPTY.replace(null,ready(HANA).request(PATIENT,WEAPON));
        var json=RelicBook.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow().getAsJsonArray();
        json.add(json.get(0).deepCopy());
        assertTrue(RelicBook.CODEC.parse(JsonOps.INSTANCE,json).error().isPresent());
        json.remove(1);
        json.get(0).getAsJsonObject().remove("next");
        assertTrue(RelicBook.CODEC.parse(JsonOps.INSTANCE,json).error().isPresent());
        assertNull(Family.trial("grave"));
        assertEquals(NIKO,Family.forGift(NIKO.gift));
    }

    private static Vec3 inside(int corner){
        return Vec3.atBottomCenterOf(RelicStudy.post(HALL,corner).below()).add(
            (corner&1)==0?2:-2,0,(corner&2)==0?2:-2);
    }
    private static RelicStudy attempt(Family family,boolean turned){
        return new RelicStudy(family,turned,HALL,0,inside(0),0);
    }
    @Test void anEarlyOrMissingBreathLosesTheCall(){
        var game=attempt(HANA,false);
        assertEquals(LOST,game.sample(inside(0),false,true,1));
        game=attempt(HANA,true);
        var signal=WAIT;
        for(int tick=1;tick<80 && signal!=LOST;tick++)signal=game.sample(inside(0),true,true,tick);
        assertEquals(LOST,signal);
        var late=attempt(HANA,true);
        assertEquals(LOST,late.sample(inside(0),true,true,10));
    }
    @Test void differentKettleAndPairRhythms(){
        for(boolean reverse:List.of(false,true)){
            var game=attempt(HANA,reverse);
            int rise=0;
            var signal=WAIT;
            for(int tick=1;tick<360 && signal!=DONE;tick++){
                boolean weight=tick<=game.cue() || tick>=game.cue()+8;
                signal=game.sample(inside(0),weight,true,tick);
                assertNotEquals(LOST,signal);
                if(signal==BREATHE)rise++;
            }
            assertEquals(DONE,signal);
            assertEquals(reverse?4:3,rise);
        }
    }
    @Test void anImpressionNeedsRealFootPlants(){
        for(boolean reverse:List.of(false,true)){
            var game=attempt(NIKO,reverse);
            var position=inside(0);
            var signal=WAIT;
            for(int tick=1;tick<400 && signal!=DONE;tick++){
                var delta=game.target().subtract(position);
                position=position.add(delta.normalize().scale(Math.min(.115,delta.length())));
                signal=game.sample(position,false,true,tick);
                assertNotEquals(LOST,signal);
            }
            assertEquals(DONE,signal);
            assertEquals(reverse?6:5,game.step());
        }
        var flying=attempt(NIKO,true);
        for(int n=1;n<20;n++)assertEquals(WAIT,flying.sample(flying.target(),false,false,n));
        assertEquals(0,flying.step());
        assertFalse(flying.reachable(inside(1),20));
    }
    @Test void clockwiseRollStartsAtAnyRealConduit(){
        for(int k=0;k<4;k++){
            var s=new RelicStudy(MARA,false,HALL,k,inside(k),0);
            assertEquals(WRONG,s.touch(RelicStudy.post(HALL,k)));
            int mask=0;
            for(int n=0;n<4;n++){
                int at=s.destination();
                assertTrue(at>=0 && at<4);
                mask|=1<<at;
                assertEquals(n==3?DONE:TOUCH,s.touch(RelicStudy.post(HALL,at)));
            }
            assertEquals(15,mask);
            assertEquals(k,RelicStudy.corner(HALL,RelicStudy.post(HALL,k)));
        }
        assertEquals(-1,RelicStudy.corner(HALL,HALL));
    }
    @Test void aCradleRequiresTwoBows(){
        var s=attempt(MARA,true);
        int tick=0;
        Vec3 foot=inside(0);
        for(int destination:new int[]{3,0}){
            assertEquals(-1,s.destination());
            var middle=Vec3.atBottomCenterOf(HALL);
            while(foot.distanceToSqr(middle)>.01){
                var v=middle.subtract(foot);
                foot=foot.add(v.normalize().scale(Math.min(v.length(),.2)));
                assertEquals(WAIT,s.sample(foot,false,true,++tick));
            }
            for(int i=0;i<14;i++)assertEquals(WAIT,s.sample(foot,true,true,++tick));
            assertEquals(TOUCH,s.sample(foot,true,true,++tick));
            assertEquals(destination,s.destination());
            var end=inside(destination);
            assertFalse(s.reachable(end,tick+1));
            while(foot.distanceToSqr(end)>.01){
                var v=end.subtract(foot);
                foot=foot.add(v.normalize().scale(Math.min(v.length(),.2)));
                assertEquals(WAIT,s.sample(foot,false,true,++tick));
            }
            assertEquals(destination==0?DONE:REST,s.touch(RelicStudy.post(HALL,destination)));
        }
    }
    @Test void allThreePersonalVoices()throws Exception{
        var text=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var openings=new java.util.HashSet<String>();
        for(var f:Family.values())for(String key:List.of("open","begin.a","begin.b","letter.a","letter.b","turn.a",
            "turn.b","play.a","play.b","made.a","made.b","apex","issued","answer.tool","answer.weapon","teacher.tool","teacher.weapon")){
            var line=text.get("company.wildercord.relic."+f.id()+"."+key);
            assertNotNull(line,f+" "+key);
            assertTrue(openings.add(line.getAsString()));
        }
    }
}
