package dev.wildercord.folk;

import dev.wildercord.folk.LumiBond.Gesture;
import dev.wildercord.folk.LumiBond.Offer;
import dev.wildercord.folk.LumiBond.Rescue;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LumiBondTest {
    private final UUID me=new UUID(451,92),other=new UUID(612,9);
    private Offer restore(Offer o){
        return Offer.CODEC.parse(NbtOps.INSTANCE,Offer.CODEC.encodeStart(NbtOps.INSTANCE,o).getOrThrow()).getOrThrow();
    }
    @Test void persistenceDoesNotDuplicateMealsOrTransferClaims()throws IOException{
        var offer=restore(Offer.NONE.feed(me,140,true));
        assertEquals(3,offer.points());
        assertSame(offer,offer.feed(me,187,true));
        assertSame(offer,offer.feed(other,188,true));
        assertSame(offer,offer.feed(other,1339,false));
        var fresh=offer.feed(other,1340,false);
        assertEquals(2,fresh.points());
        assertEquals(other,fresh.diver());
        var mine=restore(offer.feed(me,188,false));
        assertEquals(5,mine.points());
        var root=new CompoundTag();
        root.put("LumiVisit",Offer.CODEC.encodeStart(NbtOps.INSTANCE,mine).getOrThrow());
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(root,new DataOutputStream(bytes));
        System.out.println("LUMI partial feeding NBT="+bytes.size());
        assertTrue(bytes.size()<128);
    }
    @Test void expiredOrMalformedClaimsDoNotBlockAnotherDiver(){
        var pending=new Offer(me,4,5001,6100);
        assertFalse(pending.held(30));
        assertTrue(pending.ready(other,30));
        assertFalse(Offer.NONE.held(44));
        assertSame(Offer.NONE,Offer.NONE.feed(LifeHistory.NONE,180,true));
        assertFalse(Offer.cooldown(320).ready(me,367));
        assertTrue(Offer.cooldown(320).ready(me,368));
        assertTrue(Offer.CODEC.encodeStart(NbtOps.INSTANCE,new Offer(me,13,45,190)).error().isPresent());
    }
    @Test void sameDiverLearnsEachSteedsFavorite(){
        var variety=new HashSet<Integer>();
        for(int i=0;i<320;i++){
            var actor=new UUID(724,i);
            int favorite=LumiBond.favorite(actor);
            assertEquals(favorite,LumiBond.favorite(UUID.fromString(actor.toString())));
            variety.add(favorite);
        }
        assertEquals(4,variety.size());
        assertEquals(8,LumiBond.threshold(30,66,0));
        assertEquals(10,LumiBond.threshold(70,54,0));
        assertEquals(12,LumiBond.threshold(70,54,26));
        for(boolean special:new boolean[]{true,false}){
            var visit=Offer.NONE;
            int bites=0;
            while(visit.points()<10 && bites<8)visit=visit.feed(me,100L*++bites,special);
            assertEquals(special?4:5,bites);
        }
    }
    @Test void trustRequiresContactAndCanRecoverAfterHarm(){
        var stranger=new LifeHistory.Tie(me,2,1,0,0,0,0,0,0,1);
        assertFalse(LumiBond.knows(stranger,false));
        assertTrue(LumiBond.knows(stranger,true));
        var cared=stranger.change(LifeHistory.Event.FED);
        assertTrue(LumiBond.knows(cared,false));
        var hurt=cared.change(LifeHistory.Event.HARM);
        assertFalse(LumiBond.knows(hurt,true));
        assertFalse(LumiBond.knows(hurt.change(LifeHistory.Event.FED),true));
        assertTrue(LumiBond.knows(hurt.change(LifeHistory.Event.FED).change(LifeHistory.Event.FED),true));
        assertTrue(LumiBond.warningAir(80,62,30)>LumiBond.warningAir(15,20,6));
    }
    @Test void noRescueForProximitySeatHeightAirBuffOrOldRide(){
        var offered=new Rescue(me,31,67,74,false);
        assertFalse(offered.surfaced(79,300,false));
        assertFalse(offered.current(other,51));
        assertTrue(offered.current(me,291));
        assertFalse(offered.current(me,292));
        assertFalse(offered.current(me,30));
        var aboard=offered.accepted(68);
        assertFalse(aboard.surfaced(68.9,300,false));
        assertFalse(aboard.surfaced(70,85,false));
        assertFalse(aboard.surfaced(70,300,true));
        assertTrue(aboard.surfaced(70,86,false));
        assertSame(aboard,aboard.accepted(71));
    }
    @Test void crownAndTailAnswerOnOneClock(){
        long now=72_151_192_354L;
        for(var gesture:Gesture.values()){
            long sign=LumiBond.sign(gesture,now);
            assertEquals(0,LumiBond.pose(sign,now,0));
            assertEquals(0,LumiBond.pose(sign,now+40,.3F));
            for(int t=0;t<40;t++){
                float value=LumiBond.pose(sign,now+t,.25F);
                assertTrue(value>=0 && value<=1);
                assertEquals(value,LumiBond.pose(LumiBond.sign(gesture,91),91+t,.25F));
            }
        }
        assertTrue(LumiBond.pose(LumiBond.sign(Gesture.PLEASED,now),now+10,0)
                >LumiBond.pose(LumiBond.sign(Gesture.TASTE,now),now+10,0));
        assertTrue(LumiBond.pose(LumiBond.sign(Gesture.WAIT_FOR_RIDER,now),now+20,0)<.01);
    }
}
