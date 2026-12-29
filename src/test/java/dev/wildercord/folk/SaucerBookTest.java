package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.wildercord.cooking.CookingRules;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.wildlife.ShrineCatRules;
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
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerBook.Seat.*;
import static dev.wildercord.folk.SaucerBook.Step.*;
import static org.junit.jupiter.api.Assertions.*;

final class SaucerBookTest {
    private static final UUID SENDER=new UUID(231,821),GUEST=new UUID(542,111),NEXT=new UUID(593,111);
    private static final BlockPos HOME=new BlockPos(113,0,-548),FIRE=new BlockPos(56,78,55);
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static Visit ask(){return Visit.ask(SENDER,HOME,false,true);}
    private static Visit seen(Guest kind){return ask().see(new Meeting(GUEST,kind,FIRE,1,false));}
    private static Visit tray(){return seen(Guest.GUARDIAN).teach().cook(FIRE,3,4500,2);}

    @Test void catKeysAreDifferentFromTheItemModelNames(){
        var visited=new HashSet<Seat>();
        for(var cat:ShrineCatRules.Variant.values()){
            var pocket=Seat.forGift(Keepsake.from(cat.key));
            assertNotNull(pocket);
            assertEquals(cat.key,pocket.id());
            assertNotEquals(cat.key,pocket.gift.id);
            assertTrue(visited.add(pocket));
            assertEquals(pocket,pocket.neighbour().from());
            assertNotEquals(pocket,pocket.from());
        }
        assertEquals(4,visited.size());
        assertNull(Seat.forGift(null));
        assertNull(Seat.forGift(Keepsake.COLLAR));
        assertNull(Seat.forGift(Keepsake.SATCHEL));
    }

    @Test void oneCourseAndOneWaivedIngredientPerLesson(){
        var dishes=new HashSet<String>();
        var pantry=List.of("sweet_berries sugar","red_mushroom wheat","pumpkin wheat","sweet_berries sweet_berries wheat",
                "chicken egg","apple sugar","glow_berries glow_berries","salmon potato");
        for(var seat:Seat.values())for(boolean other:new boolean[]{false,true}){
            var dish=seat.course(other);
            assertTrue(dishes.add(dish));
            var rule=CookingRules.recipe(dish);
            assertFalse(rule.rare());
            var needs=SaucerPantry.pack(seat,other);
            assertEquals(rule.needs().size()-1,needs.size());
            var exact=new java.util.ArrayList<String>();
            for(var n:needs)for(int i=0;i<n.count();i++)exact.add(n.item().substring("minecraft:".length()));
            assertEquals(pantry.get(seat.ordinal()*2+(other?1:0)),String.join(" ",exact));
        }
    }

    @Test void memoriesCannotBeAwardedByMentioningSomeoneElse(){
        var before=ask();
        assertSame(before,before.teach());
        assertSame(before,before.cook(FIRE,1,50,1));
        var rehearsal=seen(Guest.REHEARSAL);
        assertEquals(Guest.REHEARSAL,rehearsal.met().orElseThrow().kind());
        assertSame(rehearsal,rehearsal.see(new Meeting(GUEST,Guest.OWN,FIRE,2,true)));
        var known=rehearsal.teach();
        assertSame(known,known.permit(true));
        assertSame(known,known.serve(SENDER,2));
        assertSame(known,known.cook(FIRE,2,850,0));
    }

    @Test void permissionCanChangeOnlyUntilSomeoneEats(){
        var first=tray();
        assertSame(first,first.serve(NEXT,3));
        var carry=first.permit(true);
        assertEquals(CARRY,carry.step());
        assertEquals(first,carry.permit(false));
        assertSame(carry,carry.serve(SENDER,4));
        var replied=carry.serve(NEXT,4);
        assertEquals(REPLY,replied.step());
        assertSame(replied,replied.permit(false));
        assertSame(replied,replied.serve(NEXT,5));
        assertEquals(1,replied.portions(2));
        var both=replied.answerBack();
        assertFalse(both.privateMeal());
        assertEquals(NEXT,both.answer().orElseThrow());
        assertSame(both,both.answerBack());
        var privateMeal=first.serve(SENDER,3);
        assertTrue(privateMeal.privateMeal());
        assertSame(privateMeal,privateMeal.permit(true));
        for(var person:List.of(both,privateMeal)){
            assertEquals(TWO,person.step());
            assertEquals(2,person.portions(2));
            assertEquals(1,person.portions(3));
            assertEquals(1,person.portions(64));
        }
    }

    @Test void acceleratedDawnReplaysAndHeldBowlsNeverMintAnotherBatch(){
        var first=tray();
        assertEquals(1,first.cooked().orElseThrow().count());
        var two=first.serve(SENDER,3);
        assertSame(two,two.cook(FIRE,4,4500,2));
        assertSame(two,two.cook(FIRE,4,5699,2));
        assertSame(two,two.cook(FIRE,3,5700,2));
        assertSame(two,two.cook(FIRE,2,8800,2));
        var day=two.cook(FIRE.east(),4,5700,2);
        assertEquals(2,day.cooked().orElseThrow().count());
        assertFalse(day.cooked().get().told());
        assertEquals(FIRE.east(),day.cooked().get().at());
        var told=day.tell();
        assertTrue(told.cooked().orElseThrow().told());
        assertSame(told,told.tell());
    }

    @Test void saveKeepsPrivateAndCarriedLettersIndependent(){
        var before=SaucerBook.EMPTY.change(YUKI,ask()).change(ODIE,seen(Guest.OWN))
            .change(FREYA,tray().serve(SENDER,23)).change(KURO,tray().permit(true).serve(NEXT,7));
        var json=SaucerBook.CODEC.encodeStart(JsonOps.INSTANCE,before).getOrThrow();
        var after=SaucerBook.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(before,after);
        assertFalse(before.supper());
        assertTrue(before.at(FREYA).privateMeal());
        assertFalse(before.at(KURO).privateMeal());
        assertEquals(Guest.OWN,before.at(ODIE).met().orElseThrow().kind());
        var full=after.change(YUKI,tray().serve(SENDER,7)).change(ODIE,tray().serve(SENDER,8))
                .change(KURO,after.at(KURO).answerBack());
        assertTrue(full.supper());
        assertEquals(ASKED,before.at(YUKI).step());
        var wrong=Visit.CODEC.encodeStart(JsonOps.INSTANCE,tray()).getOrThrow().getAsJsonObject();
        wrong.remove("met");
        assertTrue(Visit.CODEC.parse(JsonOps.INSTANCE,wrong).error().isPresent());
        assertEquals(SaucerBook.EMPTY,SaucerBook.CODEC.parse(JsonOps.INSTANCE,JsonParser.parseString("{}")).getOrThrow());
    }

    private static SaucerGame.Look gesture(boolean low,double hand,double feet){
        return new SaucerGame.Look(low,true,true,hand,feet,false);
    }
    private static final SaucerGame.Look OFFER=new SaucerGame.Look(false,true,false,0,0,true);
    private static long hold(SaucerGame game,long tick,SaucerGame.Look look){
        int n=game.cue().ticks;
        for(int i=1;i<n;i++)assertFalse(game.step(tick+i,look));
        assertTrue(game.step(tick+n,look));
        assertFalse(game.step(tick+n,look));
        return tick+n;
    }
    @Test void steamNeedsRealContinuousStillness(){
        var game=new SaucerGame(YUKI,0);
        for(int i=1;i<=55;i++)assertFalse(game.step(i,new SaucerGame.Look(true,false,true,0,0,false)));
        for(int i=56;i<=75;i++)assertFalse(game.step(i,gesture(true,0,0)));
        long t=hold(game,79,gesture(true,0,0));
        assertFalse(game.done());
        hold(game,t,OFFER);
        assertTrue(game.done());
    }

    @Test void foldAndRaiseHaveDifferentContinuousGestures(){
        var bread=new SaucerGame(ODIE,0);
        for(int i=1;i<=25;i++)assertFalse(bread.step(i,gesture(true,.3,0)));
        long t=hold(bread,25,gesture(true,-.25,0));
        t=hold(bread,t,gesture(true,.25,0));
        t=hold(bread,t,gesture(true,0,0));
        hold(bread,t,OFFER);
        assertTrue(bread.done());

        var fan=new SaucerGame(FREYA,0);
        t=hold(fan,0,gesture(false,0,0));
        for(int i=1;i<=60;i++)assertFalse(fan.step(t+i,gesture(false,0,0)));
        t=hold(fan,t+60,gesture(true,0,0));
        t=hold(fan,t,gesture(false,0,0));
        hold(fan,t,OFFER);
        assertTrue(fan.done());
    }

    @Test void lanternTracksFeetInsteadOfWhereTheMousePoints(){
        var game=new SaucerGame(KURO,3);
        for(int i=4;i<20;i++)assertFalse(game.step(i,gesture(true,-.45,0)));
        var t=hold(game,19,gesture(true,0,-.55));
        t=hold(game,t,gesture(true,0,.55));
        hold(game,t,OFFER);
        assertTrue(game.done());
    }

    @Test void fourPairsOfVoicesAndTheirActualAlternatesExist()throws Exception{
        var lines=JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var fresh=new HashSet<String>();
        for(var seat:Seat.values())for(String variant:List.of("ask","visit","front","reverse","pale","dark",
            "witness","hands","guardian","companion","substitute","permission","rehearsed","watched","consent",
            "thanks","relief","alone","neighbours","later","remember","follow","encore","single","double","feast")){
            String k="company.wildercord.saucer."+seat.id()+"."+variant;
            assertTrue(lines.has(k),k);
            var line=lines.get(k).getAsString();
            assertTrue(!line.isBlank() && fresh.add(line),k);
        }
    }
}
