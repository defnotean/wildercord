package dev.wildercord.aura.world;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.SectPantry.Dish;
import dev.wildercord.aura.world.SectPantry.Stock;
import dev.wildercord.aura.world.SectPantry.Supply;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SectPantryTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void cookingUsesRealIngredientsAndAReservedPotCannotBeServed(){
        var kitchen=new SectPantry();
        var neighbor=kitchen.at(-22);
        kitchen.bring(1,Supply.GAME,1);
        kitchen.bring(1,Supply.FISH,1);
        var before=kitchen.at(1);
        var bowl=kitchen.reserve(1);
        var less=kitchen.at(1);
        assertEquals(before.fish()-1,less.fish());
        assertEquals(before.game()-1,less.game());
        assertEquals(before.wheat()-2,less.wheat());
        assertEquals(before.greens()-1,less.greens());
        assertEquals(before.water()-1,less.water());
        assertEquals(Dish.DUMPLINGS,bowl);
        assertEquals(Dish.BROTH,less.recipe());
        assertEquals(less.portions(),before.portions());
        kitchen.finish(1,bowl);
        assertEquals(38,kitchen.at(1).portions());
        assertEquals(Dish.NONE,kitchen.reserve(1));
        assertEquals(neighbor,kitchen.at(-22));
        var ops=JsonOps.INSTANCE;
        var data=Stock.CODEC.encodeStart(ops,kitchen.at(1)).getOrThrow();
        assertEquals(kitchen.at(1),Stock.CODEC.parse(ops,data).getOrThrow());
    }

    @Test void aGuestCannotEmptyTheBowlTwice(){
        var kitchen=new SectPantry();
        for(int i=0;i<17;i++){
            var m=new DiscipleLife(SectCast.NOVICE,0);
            var got=kitchen.serve(200,m,60);
            assertEquals(i==16?Dish.NONE:Dish.FLATBREAD,got);
            assertEquals(i==16?13:20,m.food());
            assertEquals(Dish.NONE,kitchen.serve(200,m,61));
        }
        assertEquals(0,kitchen.at(200).portions());
        assertEquals(16,kitchen.at(200).eaten());
        assertFalse(kitchen.bring(200,Supply.FISH,97));
        assertFalse(kitchen.bring(200,Supply.WATER,-1));
        assertTrue(kitchen.bring(200,Supply.FISH,1));
        assertEquals(Dish.FISH_CAKES,kitchen.reserve(200));
        assertTrue(kitchen.bring(200,Supply.GAME,1));
        assertEquals(Dish.HOTPOT,kitchen.reserve(200));
        assertEquals(Dish.BROTH,kitchen.reserve(200));
        assertEquals(Dish.NONE,kitchen.reserve(200));
        assertTrue(kitchen.bring(200,Supply.WHEAT,2));
        assertEquals(Dish.FLATBREAD,kitchen.reserve(200));
    }

    @Test void noSupperIfNoFoodAndNoTrainingWhileExhausted(){
        var m=new DiscipleLife(SectCast.DANCER,0);
        var k=new SectPantry();
        for(int t=0;t<2450;t++)m.live(SectDuty.DRILL,t*20L,t/1200);
        assertEquals(0,m.food());
        assertEquals(0,m.rest());
        int tired=m.strength();
        for(int i=0;i<1000;i++)m.live(SectDuty.DRILL,51000+i*20L,3);
        assertEquals(tired,m.strength());
        k.finish(1,k.reserve(1));
        assertEquals(Dish.BROTH,k.serve(1,m,75000L));
        assertEquals(10,m.food());
        assertTrue(m.tired());
        m.live(SectDuty.SLEEP,76000L,3);
        m.sleptThroughDawn();
        assertEquals(100,m.rest());
        assertEquals(1,m.nights());
    }
}
