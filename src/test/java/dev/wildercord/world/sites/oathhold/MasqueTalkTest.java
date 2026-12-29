package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FerryGrip.*;
import static dev.wildercord.world.sites.oathhold.MasqueLines.*;
import static org.junit.jupiter.api.Assertions.*;

class MasqueTalkTest {
    private static final UUID FRIEND=new UUID(7,80), GUEST=new UUID(8,10), ELSE=new UUID(8,20);
    private static final Mummer TYNE=Mummer.of(-1,5), NASH=Mummer.of(-1,6);

    @Test void bothNeighboursFaceEachOtherThroughTheRunningTurn(){
        for(int t=0;t<Mummer.CYCLE;t++){
            var a=TYNE.step(t);var b=NASH.step(t);
            double dx=TYNE.home().lx()+a.x()-NASH.home().lx()-b.x();
            double dz=b.z()-a.z();
            float towards=(float)Math.toDegrees(Math.atan2(dx,dz));
            assertEquals(towards,MasqueTalk.partner(a.yaw(),towards),19.01);
            assertEquals(towards+180,MasqueTalk.partner(b.yaw(),towards+180),19.01);
        }
    }

    @Test void everyNeighbourPairCanReallyMeetAndHasItsOwnWords(){
        var present=new HashSet<Mummer>();
        var words=new HashSet<String>();
        for(var a:Mummer.ALL){
            if(a.place()==Mummer.SIZE-1){
                assertNull(MasqueTalk.choose(a,null,FRIEND,1,Long.MIN_VALUE));
                continue;
            }
            var b=Mummer.of(a.side(),a.place()+1);
            var script=between(a);
            int approaches=0;
            for(int i=0;i<Mummer.CYCLE;i++){
                var left=a.step(i);
                var right=b.step(i);
                double x=a.home().lx()+left.x()-b.home().lx()-right.x();
                double z=left.z()-right.z();
                if(MasqueTalk.close(a.choir(),true,x*x+z*z,0))approaches++;
                assertTrue(MasqueTalk.close(a.choir(),false,x*x+z*z,0),a.title());
            }
            assertTrue(approaches>22,a.title());
            for(int i=0;i<4;i++){
                present.add(script.startsLeft(i)?a:b);
                assertTrue(words.add(script.words(i)),script.words(i));
                assertTrue(script.words(i).length()<=120 && !script.words(i).isBlank());
            }
        }
        assertEquals(36,present.size());
        assertEquals(132,words.size());
        assertFalse(MasqueTalk.close(false,false,4,1.5));
        assertFalse(MasqueTalk.close(false,true,21,0));
        assertFalse(MasqueTalk.close(true,false,49,0));
    }

    @Test void actualPerformerKeepsTheRightVoiceEvenWhenNashStarts(){
        assertEquals(6,TYNE.id());assertEquals(7,NASH.id());
        assertEquals("Tyne Velvet",TYNE.title());assertEquals("Nash Caper",NASH.title());
        var keys=new HashSet<String>();
        for(var words:List.of(NAIL,TRIAL,SWEET))for(int i=0;i<4;i++){
            var speaker=words.startsLeft(i)?TYNE:NASH;
            String key=words.key(i);
            assertTrue(keys.add(key));
            for(var actor:Mummer.ALL)assertEquals(actor==speaker,MasqueTalk.voice(actor,key),key);
            var take=Speech.get(key);
            if(take!=null){
                assertEquals(words.words(i),take.words());
                assertEquals(speaker.title(),take.speaker());
            }
        }
        assertEquals(12,keys.size());
        assertFalse(MasqueTalk.voice((Mummer)null,"tyne/weight"));
    }

    @Test void noVisitIsNeededAndNeitherTheCalendarNorAStrangerCanTestTheWrap(){
        var opened=snag(FRIEND,3);
        assertSame(NAIL,MasqueTalk.choose(TYNE,null,FRIEND,3,Long.MIN_VALUE));
        assertSame(SWEET,MasqueTalk.choose(TYNE,opened,FRIEND,3,Long.MIN_VALUE));
        assertNull(MasqueTalk.choose(TYNE,opened,FRIEND,3,3));
        assertSame(TRIAL,MasqueTalk.choose(TYNE,opened,FRIEND,4,3));
        assertSame(opened,opened.prepare(ELSE,5));
        assertSame(opened,opened.test(FRIEND,4));
        var mended=opened.prepare(FRIEND,5);
        assertEquals(RIBBON,mended.braid());
        assertSame(mended,mended.help(GUEST,STRING));
        assertSame(mended,mended.test(ELSE,5));
        var tried=mended.test(FRIEND,5);
        assertTrue(tried.tried());
        assertSame(tried,tried.test(FRIEND,6));
        assertTrue(tried.answer(GUEST).contains("ribbon"));
        assertNull(MasqueTalk.choose(TYNE,tried,FRIEND,4,3));
        assertSame(SWEET,MasqueTalk.choose(TYNE,tried,FRIEND,5,3));
    }

    @Test void onlyTheFirstContributionCountsAndTheOwnerRemembersAcrossReloads(){
        for(int method:List.of(STRING,CUFF)){
            var snag=snag(FRIEND,6);
            assertSame(snag,snag.help(LifeHistory.NONE,method));
            assertSame(snag,snag.help(GUEST,RIBBON));
            var fixed=snag.help(GUEST,method);
            assertSame(fixed,fixed.help(ELSE,method==STRING?CUFF:STRING));
            assertSame(fixed,fixed.test(FRIEND,6));
            assertSame(fixed,fixed.test(FRIEND,3));
            assertTrue(fixed.valid());
            var data=FerryGrip.CODEC.encodeStart(JsonOps.INSTANCE,fixed).getOrThrow();
            var loaded=FerryGrip.CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
            assertEquals(fixed,loaded);
            var answer=loaded.test(FRIEND,8);
            assertTrue(answer.tried());
            assertNotEquals(answer.answer(GUEST),answer.answer(ELSE));
            assertEquals(GUEST,answer.helper());
            assertTrue(answer.answer(GUEST).contains(method==STRING?"your string":"right about the cuff"));
        }
        assertFalse(new FerryGrip(FRIEND,1,STRING,LifeHistory.NONE,true).valid());
        assertFalse(new FerryGrip(FRIEND,1,BARE,GUEST,true).valid());
    }
}
