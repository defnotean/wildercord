package dev.wildercord.aura.world;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.Speech;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.FallenChalk.*;
import static dev.wildercord.aura.world.SectCast.*;
import static org.junit.jupiter.api.Assertions.*;

class SpareLessonTest {
    private static final UUID FIRST=new UUID(9,11),SECOND=new UUID(8,45);
    private static FallenChalk saved(FallenChalk r){
        var blob=CODEC.encodeStart(JsonOps.INSTANCE,r).getOrThrow();
        var next=CODEC.parse(JsonOps.INSTANCE,blob).getOrThrow();
        assertEquals(r,next);
        return next;
    }
    @Test void oneMessengerOneDressingAndNoTransferOfPrivateAnswers(){
        var r=saved(start(-2932,2).promise(FIRST).wrap(SECOND));
        assertTrue(r.mayAsk(FIRST));assertFalse(r.mayAsk(SECOND));
        assertSame(r,r.promise(SECOND));assertSame(r,r.wrap(FIRST));
        assertSame(r,r.answer(SECOND,false));assertSame(r,r.answer(SECOND,true));
        var good=saved(r.answer(FIRST,true));
        assertSame(good,good.answer(FIRST,false));
        assertEquals(Reply.KEPT,good.advance(200000).reply());
        var hurt=saved(r.answer(FIRST,false).advance(200000));
        assertTrue(hurt.hurtBy(FIRST));assertFalse(hurt.hurtBy(SECOND));
        assertSame(hurt,hurt.apologize(FIRST));
        var heard=hurt.mark(ACKNOWLEDGED);
        assertSame(heard,heard.apologize(SECOND));
        assertEquals(Reply.FORGIVEN,saved(heard.apologize(FIRST)).reply());
        assertEquals(Reply.TOLD,heard.advance(-20000).reply());
    }
    @Test void aNoShowIsDifferentFromNoPromiseAndNoClassIsInvented(){
        var r=start(0,1).signal(4,1543,ARGUED);
        assertSame(r,r.advance(24000+15899));
        assertEquals(Reply.HERSELF,r.advance(24000+15900).reply());
        var late=saved(r.promise(FIRST).advance(24000+15900));
        assertEquals(Reply.WAITED,late.reply());
        assertSame(late,late.answer(FIRST,true));
        assertSame(late,late.wrap(SECOND));
        var quiet=late.advance(4*24000);
        assertEquals(WELL,quiet.phase());assertEquals(4,quiet.turn());
        assertTrue(quiet.seen(ARGUED));assertFalse(quiet.seen(FINISHED));
        assertSame(quiet,quiet.advance(49000));
        assertNull(SpareLesson.appointment(quiet,WANDERER,50000));
    }
    @Test void noCrowdingNoRepeatAndNoOverlapWithRotation(){
        var r=saved(start(27,101).promise(FIRST).answer(FIRST,true).advance(102*24000L));
        var c=102*24000L;
        assertNull(SpareLesson.appointment(r,INNER,c+1559));
        var teacher=SpareLesson.appointment(r,INSTRUCTOR,c+1800);
        var inner=SpareLesson.appointment(r,INNER,c+1800);
        var outer=SpareLesson.appointment(r,WANDERER,c+1800);
        assertEquals(SectDuty.WATCH,inner.duty());
        assertEquals(SectDuty.DRILL,outer.duty());
        assertNotEquals(inner.x(),outer.x());assertNotEquals(teacher.z(),outer.z());
        for(var p:SectCast.ROLL){
            assertNull(SpareLesson.appointment(r,p,c+4770));
            assertNull(SpareLesson.appointment(r,p,c+24000+1800));
        }
        assertNull(SpareLesson.appointment(r,ELDER,c+1800));
        assertEquals(RESTED,r.advance(c+4770).phase());
        assertEquals(Reply.KEPT,r.advance(c+4770).reply());
    }
    @Test void voiceBanksAndMenuSlotsDoNotCollide(){
        assertEquals(17,Speech.all().keySet().stream().filter(s->s.startsWith("cuff/")).count());
        assertEquals(14,Speech.all().keySet().stream().filter(s->s.startsWith("pebble/")).count());
        assertEquals(8,Speech.all().keySet().stream().filter(s->s.startsWith("slate/")).count());
        for(int i=0;i<=11;i++)assertFalse(TheBandage.accepts(i));
        for(int i=20;i<320;i++)assertFalse(TheBandage.accepts(i));
        assertFalse(TheBandage.accepts(-1));
        assertTrue(TheBandage.accepts(TheBandage.GENTLE));
        assertTrue(TheBandage.accepts(TheBandage.SORRY));
        assertTrue(Friendship.Part.values().length<=32);
    }
}
