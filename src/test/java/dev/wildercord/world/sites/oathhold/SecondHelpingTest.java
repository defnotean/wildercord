package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.cooking.SchoolDish;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.KitchenVoice.*;
import static org.junit.jupiter.api.Assertions.*;

class SecondHelpingTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static SecondHelping reload(SecondHelping book){
        var json=SecondHelping.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        var next=SecondHelping.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(book,next);
        return next;
    }
    private static StreetCook shop(SchoolDish dish,boolean other){
        return StreetCook.people().stream().filter(c->c.dish()==dish).skip(other?1:0).findFirst().orElseThrow();
    }

    @Test void eachKitchenHasTwoQuestionsAndAStableNamedAnswerEvenAtAnotherCounter(){
        var replies=new HashSet<String>();
        var ingredients=new HashSet<String>();
        assertEquals(MastersRules.SCHOOLS,SchoolDish.ALL.size());
        for(var d:SchoolDish.ALL){
            var f=shop(d,false);
            var other=shop(d,true);
            assertSame(d,SchoolDish.of(d.school));
            assertEquals("street_meal_"+MastersRules.schoolId(d.school),d.id());
            var tale=KitchenTales.of(d);
            var ingredient=KitchenTales.ingredient(d);
            assertTrue(ingredients.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ingredient).getPath()));
            assertNotEquals(tale.first().request(),tale.second().request());
            assertTrue(replies.add(tale.first().reply()));
            assertTrue(replies.add(tale.second().reply()));
            var start=SecondHelping.EMPTY;
            assertSame(start,start.home(d));
            assertSame(start,start.sign(d,0,219));
            assertEquals(3,words(f,start,STORY,false).menu().size());
            for(boolean alternate:new boolean[]{false,true}){
                var a=reload(start.wrap(f,alternate));
                assertSame(f,a.source(d));
                assertSame(a,a.wrap(other,!alternate));
                assertEquals(alternate,a.second(d));
                assertEquals(1,a.servings(d));
                assertSame(a,a.home(d));
                assertSame(a,a.sign(d,-1,3421));
                assertSame(a,a.sign(d,21,3421));
                for(var who:SectCast.ROLL){
                    int seed=who.ordinal()%2==0?Integer.MIN_VALUE+22:Integer.MAX_VALUE-183;
                    var note=reload(a.sign(d,who.ordinal(),seed));
                    assertEquals(who.nameIn(seed),note.pupil(d));
                    assertSame(note,note.sign(d,0,-1));
                    assertTrue(words(other,note,NEWS,false).words().getString().contains(tale.turn(alternate).reply()));
                    var home=reload(note.home(d));
                    assertSame(home,home.home(d));
                    assertEquals(3,home.servings(d));
                    assertEquals(1,home.completed());
                    assertEquals(note.pupil(d),home.pupil(d));
                    assertEquals(3,words(other,home,0,false).remember());
                }
            }
        }
    }

    @Test void noMaskAliasesAndBadRowsCannotMintAnOrderOrASecondReward(){
        var empty=new SecondHelping(List.of(-1L,0x3ffL,-3L));
        assertEquals(SecondHelping.EMPTY,empty);
        var page=empty;
        int count=0;
        for(var d:SchoolDish.ALL){
            page=reload(page.wrap(shop(d,false),true).sign(d,d.school,10).home(d));
            assertEquals(++count,page.completed());
        }
        for(var d:SchoolDish.ALL)assertTrue(page.returned(d) && page.second(d));
    }
}
