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
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraLog.Call.*;
import static dev.wildercord.folk.EsraLog.Step.*;
import static org.junit.jupiter.api.Assertions.*;

final class EsraLogTest {
    @Test void eitherGenerationOfTheGalleryHasARecognisableLampSeat(){
        var plain=net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState();
        var carving=dev.wildercord.world.ArchitecturalDetail.inlay(
            dev.wildercord.world.ArchitecturalDetail.Motif.RAY,plain,6,
            dev.wildercord.world.sites.water.LighthousePiece.GALLERY,6);
        assertTrue(carving.is(net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE));
        assertTrue(dev.wildercord.world.sites.water.LighthousePiece.lampSeat(plain));
        assertTrue(dev.wildercord.world.sites.water.LighthousePiece.lampSeat(carving));
        assertFalse(dev.wildercord.world.sites.water.LighthousePiece.lampSeat(
            net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState()));
    }
    @Test void leverIsOnePaceAcrossTheLampFromEveryPorch(){
        for(var face:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var porch=LAMP.relative(face,4).below(22);
            var lever=EsraTower.switchAt(LAMP,face);
            assertEquals(porch.above(22).relative(face.getOpposite(),5),lever);
            assertNotEquals(LAMP.relative(face),lever);
        }
    }

    private static final BlockPos BED=new BlockPos(-68,41,30),LAMP=new BlockPos(101,116,-65),
        SURFACE=LAMP.below(23).south(23);
    private static final Watch EAST=new Watch(new UUID(1,29),LAMP),WEST=new Watch(new UUID(3,81),LAMP.west(900));

    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static EsraLog shore(Call call){
        return begin(BED,false,call,8,120).start(EAST,8,420).lit(LAMP,8,702);
    }
    private static EsraLog lesson(Call call){
        return shore(call).answer(SURFACE,true,8,788).dive(SURFACE.below(3),8,870)
            .surface(SURFACE,8,902).tell(EAST,9,991).returnVisit(BED,9,1200).mount(BED,9,1250);
    }

    @Test void distanceHeightAndDuskRespectTheActualStation(){
        assertTrue(EAST.water(SURFACE));
        assertFalse(EAST.water(LAMP.below(23).east(11)));
        assertTrue(EAST.water(LAMP.below(23).east(12)));
        assertTrue(EAST.water(LAMP.below(14).east(64)));
        assertFalse(EAST.water(LAMP.below(23).east(64).north()));
        assertFalse(EAST.water(LAMP.below(13).north(30)));
        assertFalse(EAST.water(LAMP.below(35).south(30)));
        assertFalse(EsraScope.dark(11399));
        assertTrue(EsraScope.dark(11400));
        assertTrue(EsraScope.dark(22499+24000));
        assertFalse(EsraScope.dark(22500));
    }

    @Test void flashingNeedsThreeSeparateUsesWithinTimeAtTheSameMark(){
        var g=new EsraScope.Meter();
        int n=0;
        for(long t=0;t<23;t++){
            int count=g.flash(SURFACE,t);
            if(count>0){n++;assertEquals(1,count);}
        }
        assertEquals(1,n);
        g.lower(23);
        for(long t=24;t<31;t++)assertEquals(0,g.flash(SURFACE,t));
        assertEquals(2,g.flash(SURFACE,31));
        g.lower(32);g.lower(33);
        for(long t=34;t<41;t++)assertEquals(0,g.flash(SURFACE,t));
        assertEquals(3,g.flash(SURFACE,41));
        g.lower(51);
        for(long t=52;t<59;t++)assertEquals(0,g.flash(SURFACE.east(4),t));
        assertEquals(1,g.flash(SURFACE.east(4),59));
        g.lower(164);
        for(long t=165;t<172;t++)assertEquals(0,g.flash(SURFACE.east(4),t));
        assertEquals(1,g.flash(SURFACE.east(4),172));
    }

    @Test void keepingTheGlassStillAndDeliberatelyOpeningAReserveAreSeparateGestures(){
        var g=new EsraScope.Meter();
        for(long t=0;t<22;t++)assertFalse(g.hold(EsraScope.Action.QUIET,t,33));
        for(long t=24;t<56;t++)assertFalse(g.hold(EsraScope.Action.QUIET,t,33));
        assertTrue(g.hold(EsraScope.Action.QUIET,56,33));
        assertFalse(g.hold(EsraScope.Action.QUIET,57,33));
        for(long t=58;t<90;t++)assertFalse(g.arm(true,t));
        assertFalse(g.arm(false,90));
        for(long t=91;t<100;t++)assertFalse(g.arm(true,t));
        g.lower(100);
        for(long t=101;t<115;t++)assertFalse(g.arm(true,t));
        assertFalse(g.arm(false,115));
        for(long t=116;t<125;t++)assertFalse(g.arm(true,t));
        assertTrue(g.arm(true,125));
        assertFalse(g.arm(true,126));
    }

    @Test void aLostKeeperCanOnlyBeReplacedBeforeHearingTheAccount(){
        var watch=shore(THREE);
        assertSame(watch,watch.start(EAST,10,1902));
        assertSame(watch,watch.start(WEST,9,3100));
        assertSame(watch,watch.start(WEST,10,1901));
        var fresh=watch.start(WEST,10,1902);
        assertTrue(fresh.ours(WEST));
        assertSame(fresh,fresh.lit(LAMP,10,2000));
        assertSame(fresh,fresh.lit(WEST.lamp(),8,2000));
        assertEquals(WATCH,fresh.lit(WEST.lamp(),10,2000).step());
        var dive=watch.answer(SURFACE,true,8,802);
        var again=dive.start(WEST,12,9800);
        assertEquals(LIGHT,again.step());
        assertTrue(again.sea().isEmpty());
        var home=dive.dive(SURFACE.below(),8,1040).surface(SURFACE,8,1070).tell(EAST,9,1200);
        assertEquals(HOME,home.step());
        assertSame(home,home.start(WEST,13,4400));
    }

    @Test void theSwimmerMustSurfaceAndReportToBothPeopleInPerson(){
        var first=shore(GREEN);
        assertSame(first,first.answer(SURFACE.below(20),true,8,910));
        var sea=first.answer(SURFACE,true,8,920);
        assertSame(sea,sea.dive(SURFACE,8,1050));
        assertSame(sea,sea.dive(SURFACE.below(13),8,1050));
        assertSame(sea,sea.dive(SURFACE.west(4).below(2),8,1050));
        var depth=sea.dive(SURFACE.north(2).below(2),8,1070);
        assertEquals(RISE,depth.step());
        assertSame(depth,depth.tell(EAST,8,1080));
        assertSame(depth,depth.surface(SURFACE,8,1072));
        assertSame(depth,depth.surface(SURFACE.east(6),8,1090));
        var back=depth.surface(SURFACE,8,1100);
        assertSame(back,back.tell(WEST,9,5500));
        var letter=back.tell(EAST,9,5500);
        assertSame(letter,letter.mount(BED,9,5600));
        assertSame(letter,letter.returnVisit(BED.west(),9,5600));
        var told=letter.returnVisit(BED,9,5600);
        assertTrue(told.mount(BED,9,5700).learned());
        assertSame(told,told.mount(BED.north(),9,5800));
    }

    @Test void onlyTheThreeFlashSignalCanShareALocationAndRefillsCannotStack(){
        var quiet=lesson(GREEN);
        assertSame(quiet,quiet.breathe(SURFACE,90,1,10,1500));
        assertSame(quiet,quiet.breathe(SURFACE,121,0,10,1500));
        assertSame(quiet,quiet.fill(KEEPER,15,7000));
        var publicCall=lesson(THREE).breathe(SURFACE,62,2,9,1410);
        assertFalse(publicCall.full());
        assertEquals(2,publicCall.last().orElseThrow().listeners());
        assertSame(publicCall,publicCall.breathe(SURFACE,31,0,10,2800));
        assertSame(publicCall,publicCall.fill(KEEPER,9,4200));
        assertSame(publicCall,publicCall.fill(KEEPER,10,2609));
        assertSame(publicCall,publicCall.fill(ESRA,10,3140));
        assertTrue(publicCall.fill(ESRA,11,3140).full());
        var again=publicCall.share(ESRA).fill(KEEPER,10,2610);
        assertTrue(again.full() && again.hears(ESRA));
        assertFalse(again.hears(KEEPER));
        assertSame(again,again.share(ESRA));
        assertSame(again,again.share(3));
        var next=again.breathe(SURFACE.south(),25,0,13,4032);
        assertEquals(2,next.uses());
        assertEquals(0,next.told());
    }

    @Test void deathAndReloadKeepOnlyTheActualStageAndReserve(){
        var learned=lesson(GREEN);
        var spent=learned.breathe(SURFACE,60,0,9,1860);
        for(var record:List.of(begin(BED,true,GREEN,0,3),shore(THREE),
                shore(THREE).answer(SURFACE,true,8,941),learned,spent,spent.share(ESRA))){
            var out=CODEC.encodeStart(JsonOps.INSTANCE,record).getOrThrow();
            assertEquals(record,CODEC.parse(JsonOps.INSTANCE,out).getOrThrow());
        }
        var wrong=CODEC.encodeStart(JsonOps.INSTANCE,spent).getOrThrow().getAsJsonObject();
        wrong.getAsJsonObject("last").addProperty("listeners",1);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,wrong).error().isPresent());
        var forged=CODEC.encodeStart(JsonOps.INSTANCE,shore(THREE)).getOrThrow().getAsJsonObject();
        forged.addProperty("reserve",true);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,forged).error().isPresent());
    }

    @Test void bothKeepersRespondToWhatWasActuallyShared()throws Exception{
        var lines=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var different=new HashSet<String>();
        for(String person:List.of("esra.","keeper."))for(String story:List.of("help","quiet","alone")){
            String key="company.wildercord.esra."+person+story;
            assertTrue(lines.has(key),key);
            String words=lines.get(key).getAsString();
            assertTrue(!words.isBlank() && different.add(words),key);
        }
    }
}
