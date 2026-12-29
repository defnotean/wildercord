package dev.wildercord.folk;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Fireside.*;
import static dev.wildercord.folk.Fireside.Want.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class FiresideTest {
    @BeforeAll static void start(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
    private final UUID pet=new UUID(431,271),friend=new UUID(1,72),other=new UUID(1,73);
    private final GlobalPos home=GlobalPos.of(Level.OVERWORLD,new BlockPos(16,64,80));
    private final GlobalPos site=GlobalPos.of(Level.OVERWORLD,new BlockPos(16,64,75));
    private LifeHistory add(LifeHistory h,LifeHistory.Event event,String name,long now){
        return h.learn(pet,new LifeHistory.Memory(friend,LifeHistory.NONE,event,name,home.pos(),now,0));
    }
    @Test void ownershipAloneAndRepeatedPassersByAreNotTrusted(){
        assertFalse(known(LifeHistory.EMPTY,pet,friend,100));
        var met=LifeHistory.EMPTY;
        for(int i=0;i<10;i++)met=add(met,MET,"pass_"+i,100+i);
        assertFalse(known(met,pet,friend,200));
        var fed=add(met,FED,"a_meal",260);
        assertFalse(known(fed,pet,friend,255));
        assertFalse(known(fed,pet,other,270));
        assertTrue(known(fed,pet,friend,270));
    }
    @Test void aRecentHarmCanBreakAWellEstablishedRitual(){
        var h=LifeHistory.EMPTY;
        for(int i=0;i<8;i++)h=add(h,SHARED,"walk_"+i,200+i);
        assertTrue(known(h,pet,friend,300));
        h=add(h,HARM,"injury",315);
        assertFalse(known(h,pet,friend,500));
        h=add(h,SHARED,"offered_rest",530);
        assertFalse(known(h,pet,friend,535));
        h=add(h,FED,"a_meal",636);
        assertTrue(known(h,pet,friend,670));
    }
    @Test void onlyTheSameSeatAndKeeperCanCompleteAWait(){
        var away=new Place(friend,home,715,false);
        assertFalse(away.waiting(friend,home,714));
        assertFalse(away.waiting(friend,home,715+AWAY-1));
        assertTrue(away.waiting(friend,home,715+AWAY));
        assertFalse(away.waiting(other,home,8000));
        assertFalse(away.waiting(friend,site,8000));
        assertFalse(away.waiting(friend,GlobalPos.of(Level.NETHER,home.pos()),8000));
        assertFalse(new Place(LifeHistory.NONE,home,815,false).waiting(LifeHistory.NONE,home,1800));
    }
    @Test void visitsSurviveTheClockButOffersAreShortLived(){
        var path=new Invitation(friend,TURN,home,site,500);
        assertTrue(path.fresh(friend,home,500+INVITATION));
        assertFalse(path.fresh(other,home,502));
        assertFalse(path.fresh(friend,site,532));
        assertFalse(path.fresh(friend,home,499));
        assertFalse(path.fresh(friend,home,501+INVITATION));
        var h=add(LifeHistory.EMPTY,RETURN,TURN.memory,700);
        assertTrue(quiet(h,friend,701));
        assertFalse(quiet(h,other,701));
        assertFalse(quiet(h,friend,700+QUIET));
    }
    @Test void differentAnimalsChooseDifferentTimesTogether(){
        assertEquals(PERCH,choose(true,44,85,10,60,62,78,false,false,TURN,PERCH));
        assertEquals(TURN,choose(true,86,42,10,60,62,78,false,false,TURN,PERCH));
        assertEquals(HEARTH,choose(true,86,42,10,60,62,43,false,false,TURN,HEARTH));
        assertEquals(HELLO,choose(false,11,65,9,60,62,73,false,false,TURN,HELLO));
        assertEquals(TURN,choose(false,11,65,29,60,62,73,false,false,TURN,HELLO));
    }
    @Test void immediateNeedsOverrideANormalOuting(){
        assertEquals(REST,choose(true,90,70,60,4,4,18,false,true,TURN,PERCH));
        assertEquals(CARE,choose(false,90,70,60,4,4,18,true,true,TURN,HELLO));
        assertEquals(BOWL,choose(false,90,70,60,4,55,79,false,true,TURN,HELLO));
        assertEquals(TURN,choose(false,90,70,60,4,55,79,false,false,TURN,HELLO));
        assertEquals(BANK,choose(false,22,65,20,51,8,79,false,true,BANK,HELLO));
    }
    @Test void anOrderToWaitDoesNotEraseAChosenPerchOrFeedAnAnimal(){
        var day=new FamiliarGround(700,10,38,33,Optional.of(site),Optional.of(home),Optional.empty(),
                friend,LifeHistory.NONE,"minecraft:cod",0,-1,560,friend);
        var rested=day.rested();
        assertEquals(57,rested.energy());
        assertEquals(day.bed(),rested.bed());assertEquals(day.grazing(),rested.grazing());
        assertEquals(day.food(),rested.food());assertEquals(day.water(),rested.water());
        assertEquals(day.dish(),rested.dish());assertEquals(day.lastVisit(),rested.lastVisit());
    }
    @Test void bothMustWalkAndStopTogether(){
        assertTrue(FiresideWalk.together(3.6,2.3,1.6,27));
        assertFalse(FiresideWalk.together(3.6,0,1.6,69));
        assertFalse(FiresideWalk.together(0,2.3,1.6,69));
        assertFalse(FiresideWalk.together(3.6,2.3,4.1,69));
        assertFalse(FiresideWalk.together(3.6,2.3,1.6,26));
    }
    @Test void twoShortPrivateRecordsAreEnoughEvenForAnOldWorld()throws Exception{
        long clock=(1L<<42)+867;
        var nbt=new CompoundTag();
        for(Place value:new Place[]{new Place(friend,site,clock-600,true),new Place(friend,home,clock,false)}){
            var data=Place.CODEC.encodeStart(NbtOps.INSTANCE,value).getOrThrow();
            assertEquals(value,Place.CODEC.parse(NbtOps.INSTANCE,data).getOrThrow());
            nbt.put(value.bank()?"shared_pet_outing":"pet_at_the_door",data);
        }
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(nbt,new DataOutputStream(bytes));
        System.out.println("FIRESIDE one bank and a pending wait raw NBT="+bytes.size());
        assertTrue(bytes.size()<420);
    }
}
