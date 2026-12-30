package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.folk.Speech;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RivetNote.*;
import static dev.wildercord.world.sites.oathhold.TwoCoppers.*;
import static dev.wildercord.world.sites.oathhold.MasqueLines.*;
import static org.junit.jupiter.api.Assertions.*;

class TwoCoppersTest {
    private final UUID ada=new UUID(6,1),you=new UUID(8,3),other=new UUID(7,4);
    @Test void uniqueActorsAcrossBothCompaniesTheChoirAndBothGalleries(){
        var names=new HashSet<String>();
        for(var f:Mummer.ALL)assertTrue(names.add(f.title()),f.title());
        for(var r:Listener.ALL)assertTrue(names.add(r.name()),r.name());
        assertEquals(60,names.size());
        assertEquals("Tess Pike",Listener.ALL.get(4).name());
        assertEquals("Wil Rivet",Listener.ALL.get(16).name());
        assertEquals("Ada Rivet",ADA.title());assertEquals("Linn Rivet",LINN.title());
        assertEquals("Dio Chess",Mummer.of(-1,7).title());
    }
    @Test void crossingEitherWayUnlocksAQuestionAndReturningTheAnswerIsPrivate(){
        var untouched=VisitorBook.EMPTY;
        var ordinary=new Page(Component.literal("The dragon"),0);
        for(int first:new int[]{5,17}){
            var half=untouched.with("echo/"+first,1);
            var start=half.with("echo/"+(22-first),2);
            assertFalse(oldJoke(half));assertTrue(oldJoke(start));
            assertEquals(0,visit(ADA,JOKE,half,ordinary).remember());
            assertEquals(0,visit(ADA,ACCEPT,start,ordinary).remember());
            assertEquals(JOKE,visit(ADA,0,start,ordinary).menu().getLast().next());
            String a=address(ADA),b=address(LINN);
            var met=start.with(a,visit(ADA,JOKE,start,ordinary).remember());
            var refuse=met.with(a,visit(ADA,PASS,met,ordinary).remember());
            assertTrue(visit(LINN,0,refuse,ordinary).menu().isEmpty());
            assertTrue(visit(ADA,0,refuse,ordinary).words().getString().contains("secret"));
            var carrying=met.with(a,visit(ADA,ACCEPT,met,ordinary).remember());
            assertEquals(carrying.find(a),visit(ADA,3,carrying,new Page(Component.literal("Claim"),1)).remember());
            assertEquals(0,visit(ADA,RETURN,carrying,ordinary).remember());
            assertEquals(TELL,visit(LINN,0,carrying,ordinary).menu().getLast().next());
            assertEquals(0,visit(LINN,TELL,untouched,ordinary).remember());
            var back=carrying.with(b,visit(LINN,TELL,carrying,ordinary).remember());
            assertEquals(RETURN,visit(ADA,0,back,ordinary).menu().getLast().next());
            var done=back.with(a,visit(ADA,RETURN,back,ordinary).remember());
            assertTrue(visit(LINN,0,done,ordinary).words().getString().contains("stool"));
            assertEquals(0,visit(ADA,RETURN,done,ordinary).remember());
            assertEquals(0,visit(LINN,TELL,done,ordinary).remember());
            assertEquals(0,untouched.find(a));
        }
    }
    @Test void bothActorsUseTheirOwnSpokenTurnsEvenWhenAdaStarts(){
        Mummer dio=Mummer.of(-1,7);
        var used=new HashSet<String>();
        assertSame(COPPERS,between(dio));
        for(var scene:List.of(COPPERS,HARBOUR,STEPS)){
            for(int i=0;i<4;i++){
                var who=scene.startsLeft(i)?dio:ADA;
                String key=scene.key(i);
                assertTrue(used.add(key));
                for(var actor:Mummer.ALL)assertEquals(actor==who,MasqueTalk.voice(actor,key),key);
                var take=Speech.get(key);
                if(take!=null){
                    assertEquals(scene.words(i),take.words());
                    assertEquals(who.title(),take.speaker());
                }
            }
        }
        assertEquals(12,used.size());
        assertFalse(MasqueTalk.voice((Mummer)null,"ada/quick"));
    }
    @Test void theFirstChoiceSurvivesInterruptionReloadAndAnotherAdviser(){
        var blank=remember(ada,4);
        assertSame(blank,blank.suggest(ada,SHOES));
        assertSame(blank,blank.suggest(you,9));
        assertSame(blank,blank.play(ada,9));
        for(int style:new int[]{LATCH,SHOES}){
            var tied=blank.suggest(you,style);
            assertTrue(tied.valid());
            assertSame(tied,tied.suggest(other,3-style));
            assertSame(tied,tied.play(ada,4));
            assertSame(tied,tied.play(other,5));
            assertSame(tied,tied.ready(ada,5,2,90));
            var data=CODEC.encodeStart(JsonOps.INSTANCE,tied).getOrThrow();
            var again=CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
            assertEquals(tied,again);
            var finalKnot=again.play(ada,9);
            assertEquals(style,finalKnot.tie());assertTrue(finalKnot.played());
            assertNotEquals(finalKnot.result(you),finalKnot.result(other));
            assertSame(finalKnot,finalKnot.play(ada,11));
            assertFalse(finalKnot.tomorrow(ada,11));
        }
        assertFalse(remember(LifeHistory.NONE,1).valid());
        assertFalse(new TwoCoppers(ada,2,LOOSE,you,true).valid());
    }
    @Test void whenLeftAloneDioHasAPreferenceButStillWaitsForHisFriend(){
        var blank=remember(ada,4);
        assertSame(blank,blank.ready(other,12,15,9));
        assertSame(blank,blank.ready(ada,4,15,9));
        for(int p:new int[]{4,17}){
            var chosen=blank.ready(ada,5,p,11);
            assertTrue(chosen.valid());
            assertFalse(chosen.played());
            assertEquals(p==4?SHOES:LATCH,chosen.tie());
            assertEquals(LifeHistory.NONE,chosen.adviser());
            assertEquals(chosen.result(you),chosen.result(other));
        }
    }
    @Test void onlyTwoContactsEvenAcrossThePoseClockWrap(){
        for(int style:new int[]{LOOSE,LATCH,SHOES}){
            long at=5L*(CopperSwing.CLOCK+1)-1;
            int pole=CopperSwing.pack(style,at);
            assertEquals(style,CopperSwing.knot(pole));
            for(int i=-50;i<100;i++){
                assertEquals(i==0?1:i==CopperSwing.gap(pole)?2:0,CopperSwing.contact(pole,at+i));
                assertEquals(0,CopperSwing.contact(CopperSwing.pack(style,-1),at+i));
            }
        }
    }
}
