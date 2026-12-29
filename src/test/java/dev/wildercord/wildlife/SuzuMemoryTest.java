package dev.wildercord.wildlife;

import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.wildlife.ShrineCatRules.Variant.*;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.folk.LifeHistory.Event.RETURN;
import static org.junit.jupiter.api.Assertions.*;

final class SuzuMemoryTest {
    @BeforeAll static void bootstrap(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private final UUID keeper=new UUID(911,83),first=new UUID(44,38),newBody=new UUID(89,72);
    private static final BlockPos HOUSE=new BlockPos(-77,138,580);
    private static final Vec3 HERE=new Vec3(0,0,1.5);
    private static final NbtOps NBT=NbtOps.INSTANCE;
    private static ShrineCatJournal.Entry waiting(UUID id,Optional<SuzuMemory> memory){
        return new ShrineCatJournal.Entry(id,"minecraft:overworld",HOUSE,true,true,true,false,memory);
    }
    private LifeHistory firstWalk(){
        return LifeHistory.EMPTY.learn(first,new LifeHistory.Memory(keeper,LifeHistory.NONE,
            SHARED,"suzu.first.freya",HOUSE,2298,0));
    }
    @Test void legacyEntriesHaveNoInventedHistory(){
        var entry=waiting(first,Optional.empty());
        var saved=ShrineCatJournal.Entry.CODEC.encodeStart(NBT,entry).getOrThrow();
        assertFalse(((CompoundTag)saved).contains("waiting"));
        assertEquals(entry,ShrineCatJournal.Entry.CODEC.parse(NBT,saved).getOrThrow());
    }
    @Test void replacementKeepsTheFirstIdentityAndDispositionAcrossRepeatedRejoins(){
        var before=firstWalk();
        for(int i=0;i<12;i++){
            var memory=new SuzuMemory(keeper,FREYA.id,first,before,Optional.empty());
            var entry=waiting(new UUID(33,i),Optional.of(memory));
            var write=ShrineCatJournal.Entry.CODEC.encodeStart(NBT,entry).getOrThrow();
            var after=ShrineCatJournal.Entry.CODEC.parse(NBT,write).getOrThrow().memory().orElseThrow();
            assertEquals(first,after.first());
            assertEquals(before,after.story());
            assertTrue(after.belongs(keeper,FREYA));
            assertFalse(after.belongs(newBody,FREYA));
            assertFalse(after.belongs(keeper,KURO));
            for(var trait:Temperament.Trait.values())
                assertEquals(before.nature().value(first,trait),after.story().nature().value(after.first(),trait));
            before=after.story().learn(first,new LifeHistory.Memory(keeper,LifeHistory.NONE,
                RETURN,"suzu.welcome.freya",HOUSE,10000L+i*2000L,0));
        }
    }
    @Test void boundedRetiredEntryContainsOneHistoryEvenAtCapacity()throws IOException{
        var book=firstWalk();
        for(int i=0;i<1500;i++){
            UUID guest=new UUID(1559,i);
            book=book.learn(first,new LifeHistory.Memory(guest,keeper,SHARED,"洲".repeat(96),HOUSE,i*2800L,4));
        }
        assertEquals(LifeHistory.TIES,book.ties().size());
        assertEquals(LifeHistory.STORIES,book.memories().size());
        var entry=waiting(newBody,Optional.of(new SuzuMemory(keeper,FREYA.id,first,book,Optional.empty())));
        var raw=(CompoundTag)ShrineCatJournal.Entry.CODEC.encodeStart(NBT,entry).getOrThrow();
        assertEquals(entry,ShrineCatJournal.Entry.CODEC.parse(NBT,raw).getOrThrow());
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(raw,new DataOutputStream(bytes));
        System.out.println("SUZU retired NBT sample "+bytes.size()+" bytes for "+LifeHistory.TIES+
            " ties and "+LifeHistory.STORIES+" full-width memory subjects");
        assertTrue(bytes.size()<32768);
    }
    @Test void absenceSurvivesLoadWithoutInvitingTheWrongKeeperOrChangingPlaces(){
        var before=new SuzuDay.Absence(keeper,231,HOUSE);
        var tag=SuzuDay.Absence.CODEC.encodeStart(NBT,before).getOrThrow();
        var after=SuzuDay.Absence.CODEC.parse(NBT,tag).getOrThrow();
        assertTrue(after.matches(keeper,430,HOUSE.east()));
        assertFalse(after.matches(newBody,430,HOUSE));
        assertFalse(after.matches(keeper,230,HOUSE));
        assertFalse(after.matches(keeper,430,HOUSE.east(3)));
        assertFalse(after.missed(410));
        assertTrue(after.missed(411));
        assertTrue(after.missed(100000));
    }
    @Test void yukiWaitsForAQuietEmptyHandAndARealLook(){
        var q=new SuzuRitual(first,YUKI,1,50,false);
        assertFalse(q.answer(3,HERE,true,true,true,false,false));
        assertFalse(q.answer(20,HERE,true,false,true,false,false));
        assertFalse(q.answer(50,HERE,true,true,false,false,false));
        assertFalse(q.answer(51,HERE,true,true,true,false,false));
        assertFalse(q.answer(70,HERE,true,true,true,false,false));
        assertTrue(q.answer(71,HERE,true,true,true,false,false));
        assertFalse(q.answer(252,HERE,true,true,true,false,false));
    }
    @Test void odieRecognizesAPreviousVisitorButNeedsThemToActuallySettle(){
        var q=new SuzuRitual(first,ODIE,8,50,true);
        assertTrue(q.hold<new SuzuRitual(first,ODIE,8,50,false).hold);
        assertFalse(q.answer(9,HERE,false,false,true,true,false));
        assertFalse(q.answer(68,HERE,true,false,true,false,false));
        assertFalse(q.answer(69,HERE,true,false,true,true,false));
        assertFalse(q.answer(88,HERE,false,false,true,true,false));
        assertFalse(q.answer(131,HERE,true,false,true,true,false));
        assertTrue(q.answer(173,HERE,true,false,true,true,false));
    }
    @Test void onlyAnInTimeBellInRangeAnswersFreya(){
        var q=new SuzuRitual(first,FREYA,71,50,true);
        assertFalse(q.answer(68,HERE,true,true,false,false,true));
        assertFalse(q.answer(79,HERE,true,true,false,false,false));
        assertFalse(q.answer(88,new Vec3(0,0,6),true,true,false,false,true));
        assertTrue(q.answer(91,HERE,true,true,false,false,true));
        q.cancel();
        assertFalse(q.answer(92,HERE,true,true,false,false,true));
    }
    @Test void kuroFollowsEitherDirectionButNotACutOrTeleportAcrossHisFeet(){
        for(int dir:new int[]{1,-1}){
            var q=new SuzuRitual(first,KURO,43,50,true);
            assertFalse(q.answer(47,HERE,false,false,true,false,false));
            assertFalse(q.answer(70,HERE.scale(-1),false,false,true,false,false));
            assertFalse(q.answer(80,Vec3.ZERO,false,false,true,false,false));
            boolean ok=false;
            for(int k=0;k<=11;k++){
                ok|=q.answer(90+k*5,HERE.yRot(dir*k*.23F),false,false,true,false,false);
            }
            assertTrue(ok);
        }
    }
    @Test void allFourPerformancesHaveAnOpeningAnswerAndRest(){
        var poses=new HashSet<SuzuPosture>();
        var words=new HashSet<String>();
        for(var v:values()){
            var turn=new SuzuRitual(first,v,111,71,false);
            assertTrue(words.add(turn.invitation()));
            assertTrue(words.add(turn.greeting(false)));
            assertTrue(words.add(turn.greeting(true)));
            for(boolean answer:new boolean[]{false,true}){
                long clock=1L<<31,stamp=SuzuPosture.stamp(v,clock,answer);
                assertSame(SuzuPosture.IDLE,SuzuPosture.sample(v,stamp,clock,0));
                assertSame(SuzuPosture.IDLE,SuzuPosture.sample(v,stamp,clock+66,0));
                assertSame(SuzuPosture.IDLE,SuzuPosture.sample(values()[(v.id+1)%4],stamp,clock+19,0));
                assertTrue(poses.add(SuzuPosture.sample(v,stamp,clock+19,.52F)));
                for(int j=0;j<66;j++){
                    var pose=SuzuPosture.sample(v,stamp,clock+j,.5F);
                    assertTrue(pose.strength()>=0 && pose.strength()<=1);
                    assertTrue(Math.abs(pose.reach())<=1.33 && Math.abs(pose.roll())<=.31);
                }
            }
        }
    }
}
