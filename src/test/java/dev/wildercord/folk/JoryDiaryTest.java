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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.JoryDiary.*;
import static dev.wildercord.folk.JoryDiary.Step.*;
import static dev.wildercord.folk.JoryHarvest.*;
import static dev.wildercord.folk.JoryRing.Species.*;
import static org.junit.jupiter.api.Assertions.*;

final class JoryDiaryTest {
    @Test void recognisesBothPressFloorsOnly(){
        assertTrue(JorySite.pressFloor(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS));
        assertTrue(JorySite.pressFloor(net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS));
        assertFalse(JorySite.pressFloor(net.minecraft.world.level.block.Blocks.OAK_PLANKS));
        assertFalse(JorySite.pressFloor(net.minecraft.world.level.block.Blocks.AIR));
    }

    private static final UUID FRIEND=new UUID(975,201),HERBALIST=new UUID(137,812),OTHER=new UUID(592,669);
    private static final BlockPos BED=new BlockPos(-262,120,95),HORN=new BlockPos(6200,71,-2008);
    private static final BlockPos A=HORN.north(39),B=HORN.south(49).east(20);
    private static final Setter COTTAGE=new Setter(HERBALIST,BED.east(260)),
        SECOND=new Setter(OTHER,BED.east(822));
    private static final Press MILL=new Press(BED.west(500),BED.west(494).north(10));
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static JoryDiary asked(){return JoryDiary.ask(FRIEND,BED,true,false,0,80);}
    private static JoryDiary lesson(){return asked().lesson(COTTAGE,1,409);}
    private static JoryDiary trace(){return lesson().trace(MILL);}
    private static JoryDiary start(){return trace().press(MILL).atHorn(HORN);}
    private static JoryDiary planted(){return start().plant(A,OAK,2,920).plant(B,CHERRY,2,1129);}
    private static JoryDiary picked(){return planted().visit(B,3,2450).visit(A,3,2460);}
    private static JoryDiary home(){return picked().tell(HERBALIST);}
    private static JoryDiary learned(){return home().choose(FRIEND,Gift.SHELTER,4,2600);}
    private static void round(JoryDiary d){
        var json=JoryDiary.CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow();
        assertEquals(d,JoryDiary.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow(),json.toString());
    }
    @Test void allFourOrientationsShareOnePress(){
        for(int x:new int[]{-1,1})for(int z:new int[]{-1,1}){
            assertTrue(new Press(BED,BED.offset(6*x,0,10*z)).valid());
            assertTrue(new Press(BED,BED.offset(10*x,0,6*z)).valid());
        }
        var d=lesson();
        assertSame(d,d.trace(new Press(BED,BED.offset(6,1,10))));
        assertSame(d,d.trace(new Press(BED,BED.north(10))));
        assertSame(d,d.press(MILL));
        assertEquals(PRESS,d.trace(MILL).step());
        var traced=trace();
        assertSame(traced,traced.press(new Press(BED,BED.offset(10,0,6))));
        assertSame(traced,traced.atHorn(HORN));
    }
    @Test void beyondTheWardAndOppositeTheFirstRoot(){
        var e=JoryRing.empty(HORN);
        assertFalse(e.edge(HORN.east(34).north(34)));
        assertTrue(e.edge(HORN.east(35)));
        assertTrue(e.edge(HORN.north(54).above(18)));
        assertFalse(e.edge(HORN.south(55)));
        assertFalse(e.edge(HORN.west(38).above(19)));
        assertFalse(e.edge(new BlockPos(Integer.MAX_VALUE,74,25)));
        assertTrue(e.across(A,B));
        assertTrue(e.across(A,HORN.south(41).west(41)));
        assertFalse(e.across(A,HORN.south(41).west(42)));
        assertFalse(e.across(A,A));
        var r=start().plant(A,OAK,1,800);
        assertSame(r,r.plant(A,BIRCH,2,1000));
        assertSame(r,r.plant(A.east(10),CHERRY,2,1000));
        var p=planted();
        assertSame(p,p.plant(A,CHERRY,2,1250));
    }
    @Test void aCalendarJumpAndAClockJumpAreBothInsufficient(){
        var d=planted();
        assertSame(d,d.visit(A,52,2119));
        assertSame(d,d.visit(A,2,8000));
        assertSame(d,d.visit(A.east(),3,3000));
        d=d.visit(A,3,2120);
        assertTrue(d.ring().trees().getFirst().seen());
        assertSame(d,d.visit(A,3,2290));
        assertSame(d,d.visit(B,3,2328));
        assertSame(d,d.tell(HERBALIST));
        assertEquals(REPORT,d.visit(B,3,2329).step());
    }
    @Test void separateHandsAndAChoiceThatStaysMade(){
        var p=picked();
        assertSame(p,p.tell(OTHER));
        assertSame(p,p.choose(FRIEND,Gift.SHELTER,4,2580));
        var home=home();
        assertSame(home,home.choose(OTHER,Gift.SHELTER,4,2580));
        assertFalse(home.near(OTHER,BED));
        assertFalse(home.near(FRIEND,BED.east()));
        var d=learned();
        assertSame(d,d.choose(FRIEND,Gift.ORCHARD,4,2620));
        assertSame(d,d.visit(A,5,5000));
        assertTrue(d.pear());
        assertFalse(d.named());
        assertEquals(2,d.fruit().supply());
        assertFalse(d.ring().trees().getLast().seen());
    }
    @Test void independentNewsAndWaxHaveToBeCarried(){
        var d=learned();
        var fruit=d.fruit();
        assertSame(fruit,fruit.order(4,2625));
        assertSame(fruit,fruit.spend(A,2640,9));
        var one=fruit.spend(A,2640,3);
        assertSame(one,one.spend(B,2719,1));
        assertSame(one,one.order(4,2800));
        assertTrue(one.news(JORY));
        assertTrue(one.news(HERB));
        var told=one.tell(HERB);
        assertTrue(told.news(JORY));
        assertSame(told,told.tell(HERB));
        var work=told.order(5,3850);
        assertSame(work,work.order(5,4000));
        assertSame(work,work.collect(7,6249));
        assertSame(work,work.collect(6,32500));
        var done=work.collect(7,6250);
        assertTrue(done.full());
        assertTrue(done.work().isEmpty());
        assertSame(done,done.collect(7,6251));
        var next=done.spend(B,6350,0);
        assertTrue(next.news(JORY) && next.news(HERB));
        round(d.update(next));
    }
    @Test void aReplacementTeacherNeedsTheirOwnHearing(){
        var d=learned();
        var w=d.fruit().spend(A,2620,2).tell(JORY).tell(HERB).order(4,2670);
        var order=d.update(w);
        assertSame(order,order.lesson(SECOND,5,20000));
        assertSame(order,order.lesson(SECOND,6,5069));
        var moved=order.lesson(SECOND,6,5070);
        assertTrue(moved.owns(OTHER));
        assertFalse(moved.owns(HERBALIST));
        assertTrue(moved.fruit().news(HERB));
        assertFalse(moved.fruit().news(JORY));
        assertFalse(moved.waiting());
        assertFalse(moved.named());
        round(moved);
    }
    @Test void twoTreesMakeOneRenewalAndNoFreeSeconds(){
        var d=learned();
        var spent=d.fruit().spend(B,2700,1).spend(A,2850,3);
        assertEquals(0,spent.supply());
        assertSame(spent,spent.spend(B,3000,1));
        d=d.update(spent);
        assertSame(d,d.visit(A,4,5100));
        assertSame(d,d.visit(A,5,3799));
        var first=d.visit(A,5,3800);
        assertSame(first,first.visit(A,5,4050));
        assertEquals(0,first.fruit().supply());
        var both=first.visit(B,5,4070);
        assertEquals(2,both.fruit().supply());
        assertEquals(2,both.fruit().used());
        assertTrue(both.fruit().news(JORY));
        assertFalse(both.ring().pair());
        round(both);
    }
    @Test void lossesDoNotRelockSkillsOrRefreshCharges(){
        var d=learned();
        d=d.update(d.fruit().spend(A,2700,1));
        assertSame(d,d.replace(OTHER));
        var lost=d.replace(HERBALIST);
        assertTrue(lost.learned());
        assertTrue(lost.grove().isEmpty());
        assertSame(lost,lost.visit(B,9,5000));
        assertEquals(d.fruit(),lost.atHorn(BED).fruit());
        assertEquals(ANTLER,planted().replace(HERBALIST).step());
        round(lost);
        round(lost.atHorn(BED));
    }
    @Test void fieldsAndEncodingRejectContradictoryReceipts(){
        for(var d:List.of(asked(),lesson(),trace(),start(),planted(),picked(),home(),learned()))
            round(d);
        var s=JoryDiary.CODEC.encodeStart(JsonOps.INSTANCE,learned()).getOrThrow().getAsJsonObject();
        s.remove("teacher");
        assertTrue(JoryDiary.CODEC.parse(JsonOps.INSTANCE,s).error().isPresent());
        var r=JoryRing.CODEC.encodeStart(JsonOps.INSTANCE,planted().ring()).getOrThrow().getAsJsonObject();
        var a=r.getAsJsonArray("trees");
        a.set(1,a.get(0).deepCopy());
        assertTrue(JoryRing.CODEC.parse(JsonOps.INSTANCE,r).error().isPresent());
        var meal=home().choose(FRIEND,Gift.ORCHARD,4,2510).fruit();
        assertSame(meal,meal.spend(A,2700,1));
        round(home().choose(FRIEND,Gift.ORCHARD,4,2510).update(meal.spend(A,2700,0)));
    }
    @Test void translationAndFoodRegistry()throws Exception{
        var text=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        for(var gift:Gift.values())for(String start:List.of("where.","ready.","preview.","spent.","kept.","surprise."))
            assertTrue(text.has("company.wildercord.jory."+start+gift.id()));
        var food=dev.wildercord.cooking.CookingRules.recipe("spiced_compote");
        assertNotNull(food);
        assertFalse(food.rare());
    }
}
