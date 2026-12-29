package dev.wildercord.wildlife;

import dev.wildercord.folk.LifeHistory;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.wildlife.HedgehogRules.*;
import static org.junit.jupiter.api.Assertions.*;

class ThistlePouchTest {
    private final UUID first=new UUID(482,3),other=new UUID(933,5);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private GlobalPos site(){return GlobalPos.of(Level.OVERWORLD,new BlockPos(416,71,-88));}
    private ThistlePouch first(boolean tame,boolean success){
        return ThistlePouch.plan(first,tame,32,true,.5,success?.599:.6,0);
    }
    @Test void wildTrustExpiresWithoutAnotherVisit(){
        var wild=first(false,true);
        assertTrue(wild.valid(false,LifeHistory.NONE,33));
        assertFalse(wild.valid(false,LifeHistory.NONE,31));
        assertTrue(wild.valid(false,LifeHistory.NONE,31+TRUST_TICKS));
        assertFalse(wild.valid(false,LifeHistory.NONE,32+TRUST_TICKS));
        assertFalse(wild.valid(true,first,33));
        var paid=wild.after(wild.due(),0,0,0);
        assertTrue(paid.valid(false,LifeHistory.NONE,paid.began()+TRUST_TICKS-1));
        assertFalse(paid.pending());
        assertEquals(-1,paid.find());
        assertSame(paid,paid.after(wild.due()+100,0,0,0));
    }
    @Test void anAppointmentCannotMigrateToANewOwner(){
        var tame=first(true,true);
        assertTrue(tame.valid(true,first,tame.due()+42_000));
        assertFalse(tame.valid(false,first,tame.due()));
        assertFalse(tame.valid(true,other,tame.due()));
        assertFalse(tame.valid(true,LifeHistory.NONE,tame.due()));
        assertFalse(tame.valid(true,first,4));
    }
    @Test void discoveringAPlantOnlyChangesAnAlreadySuccessfulFind(){
        var pending=first(true,true);
        assertEquals(BERRIES,pending.find());
        var change=pending.show(site(),RED_MUSHROOM);
        assertEquals(RED_MUSHROOM,change.find());
        assertEquals(pending.due(),change.due());
        assertTrue(change.shown());
        assertFalse(change.left());
        assertSame(change,change.show(site(),BERRIES));
        assertSame(pending,pending.show(site(),APPLE));
        assertEquals(-1,first(true,false).show(site(),DANDELION).find());
        assertSame(change,change.after(change.due()-1,0,0,0));
        var next=change.after(change.due(),0,.59,0);
        assertFalse(next.shown());
        assertEquals(change.due()+TAME_GIFT_MIN,next.due());
        assertEquals(RED_MUSHROOM,next.plant());
        assertEquals(BERRIES,next.find());
    }
    @Test void aRealSeparationAllowsAVisitButNotAnEndlessCall(){
        var out=first(true,true).show(site(),DANDELION);
        assertTrue(out.known(site(),DANDELION));
        assertFalse(out.known(GlobalPos.of(Level.NETHER,site().pos()),DANDELION));
        assertFalse(out.known(site(),BERRIES));
        assertFalse(out.after(out.due(),0,0,0).left());
        var returned=out.apart().after(out.due(),0,0,0);
        assertTrue(returned.left());
        var again=returned.show(site(),DANDELION);
        assertEquals(2,again.visits());
        assertFalse(again.left());
        assertEquals(1,returned.show(site(),BROWN_MUSHROOM).visits());
        var habit=again;
        for(int i=0;i<35;i++)habit=habit.after(habit.due(),.5,.2,.4).show(site(),DANDELION);
        assertEquals(7,habit.visits());
    }
    @Test void curiosityFamiliarityAndPatienceAffectRealTiming(){
        assertTrue(ThistlePouch.sniff(7,94,0,-4)>ThistlePouch.sniff(88,11,0,-4));
        assertTrue(ThistlePouch.sniff(47,23,0,2)>ThistlePouch.sniff(47,23,6,14));
        assertTrue(ThistlePouch.waitFor(80,22)>ThistlePouch.waitFor(21,14));
        assertEquals(CURL_TICKS,ThistlePouch.curlRemaining(100000,27));
        assertEquals(10,ThistlePouch.curlRemaining(1320,1310));
        assertEquals(0,ThistlePouch.curlRemaining(1320,1321));
    }
    @Test void noExtraGiftChanceInAForagingLesson(){
        int offered=0,quiet=0,visited=0;
        for(int i=0;i<1000;i++){
            var ordinary=ThistlePouch.plan(first,true,0,false,.78,i*.001,.08);
            if(ordinary.find()>=0)offered++;
            if(ordinary.show(site(),DANDELION).find()>=0)quiet++;
            if(ordinary.show(site(),DANDELION).apart().show(site(),BERRIES).find()>=0)visited++;
        }
        assertEquals(600,offered);
        assertEquals(offered,quiet);
        assertEquals(quiet,visited);
    }
    @Test void questionDigAndAnswerHaveDistinctBoundedPoses(){
        for(int kind=1;kind<=3;kind++){
            for(boolean right:new boolean[]{false,true}){
                long cue=ThistlePose.cue(946,kind,right,53);
                assertSame(ThistlePose.NONE,ThistlePose.sample(cue,944,.4f));
                var pose=ThistlePose.sample(cue,966,.5f);
                assertEquals(1,pose.weight(),1e-5);
                assertEquals(right,pose.right());
                assertEquals(kind==2,pose.nod()>0);
                assertEquals(kind,ThistlePose.phase(cue));
                assertSame(ThistlePose.NONE,ThistlePose.sample(cue,999,.1f));
            }
        }
    }
    @Test void heldOutcomeSurvivesRepeatedReopenWithinABoundedTag() throws Exception {
        var pouch=first(true,true).show(site(),DANDELION).apart();
        var tag=ThistlePouch.CODEC.encodeStart(NbtOps.INSTANCE,pouch).getOrThrow();
        for(int i=0;i<10;i++){
            var reopened=ThistlePouch.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow();
            assertEquals(pouch,reopened);
            tag=ThistlePouch.CODEC.encodeStart(NbtOps.INSTANCE,reopened).getOrThrow();
        }
        var entry=new CompoundTag();
        entry.put(ThistlePouch.KEY,tag);
        var raw=new ByteArrayOutputStream();
        NbtIo.write(entry,new DataOutputStream(raw));
        System.out.println("THISTLE patch and queued find raw tag bytes="+raw.size());
        assertTrue(raw.size()<350);
    }
}
