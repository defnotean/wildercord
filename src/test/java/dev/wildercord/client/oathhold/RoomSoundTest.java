package dev.wildercord.client.oathhold;

import com.google.gson.JsonParser;
import dev.wildercord.folk.RoadHand;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.client.oathhold.RoomSound.Path.*;
import static org.junit.jupiter.api.Assertions.*;

final class RoomSoundTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    /** Real collision geometry, with no server, chunks or game clock. */
    private static final class Room implements BlockGetter {
        final Map<BlockPos,BlockState> cells=new HashMap<>();
        void put(int x,int y,int z,BlockState state){cells.put(new BlockPos(x,y,z),state);}
        @Override public BlockState getBlockState(BlockPos at){return cells.getOrDefault(at,Blocks.AIR.defaultBlockState());}
        @Override public FluidState getFluidState(BlockPos at){return getBlockState(at).getFluidState();}
        @Override public BlockEntity getBlockEntity(BlockPos at){return null;}
        @Override public int getHeight(){return 256;}
        @Override public int getMinY(){return 0;}
    }

    @Test void aNarrowFloorAndAnOpenHatchAreDifferentPaths(){
        var room=new Room();
        var low=new Vec3(2.55,1.18,.503);
        var high=new Vec3(2.48,3.48,.507);
        var lid=Blocks.OAK_TRAPDOOR.defaultBlockState();
        for(var floor:new BlockState[]{Blocks.STONE_SLAB.defaultBlockState(),lid,Blocks.GLASS.defaultBlockState()}){
            room.put(2,2,0,floor);
            assertEquals(SEALED,RoomSound.between(room,low,high,false));
            assertEquals(SEALED,RoomSound.between(room,high,low,false));
        }
        room.put(2,2,0,lid.setValue(TrapDoorBlock.OPEN,true));
        assertEquals(OPEN,RoomSound.between(room,high,low,false));
        assertEquals(OPEN,RoomSound.between(room,low,high,false));
    }

    @Test void onePartitionCanMuffleButTwoRoomsDoNotShareAConversation(){
        var room=new Room();
        var ear=new Vec3(.5,1.76,-2.5);
        var speaker=new Vec3(.48,1.65,3.5);
        var shutter=Blocks.OAK_TRAPDOOR.defaultBlockState()
            .setValue(TrapDoorBlock.FACING,Direction.NORTH).setValue(TrapDoorBlock.OPEN,true);
        room.put(0,1,0,shutter);
        assertEquals(PANEL,RoomSound.between(room,ear,speaker,false));
        room.put(0,1,0,shutter.setValue(TrapDoorBlock.OPEN,false));
        assertEquals(OPEN,RoomSound.between(room,ear,speaker,false));
        room.put(0,1,0,Blocks.GLASS.defaultBlockState());
        assertEquals(WALL,RoomSound.between(room,ear,speaker,false));
        room.put(0,1,2,Blocks.BRICKS.defaultBlockState());
        assertEquals(SEALED,RoomSound.between(room,ear,speaker,false));
        assertEquals(SEALED,RoomSound.between(room,speaker,ear,false));
        assertTrue(PANEL.gain>WALL.gain && WALL.gain>WOOL.gain && SEALED.gain==0);
    }

    @Test void hallNeedsARealCeilingAndSideReflections(){
        var room=new Room();
        var ear=new Vec3(.5,1.62,-2.5);
        var tool=new Vec3(.48,1.01,3.5);
        assertFalse(RoomSound.hall(room,ear,tool));
        room.put(0,4,-3,Blocks.BRICKS.defaultBlockState());
        room.put(0,4,3,Blocks.BRICKS.defaultBlockState());
        assertFalse(RoomSound.hall(room,ear,tool));
        room.put(0,1,-4,Blocks.BRICKS.defaultBlockState());
        room.put(0,1,5,Blocks.BRICKS.defaultBlockState());
        assertTrue(RoomSound.hall(room,ear,tool));
        room.put(0,4,-3,Blocks.OAK_LEAVES.defaultBlockState());
        assertFalse(RoomSound.hall(room,ear,tool));
        room.put(0,4,-3,Blocks.OAK_FENCE.defaultBlockState());
        assertFalse(RoomSound.hall(room,ear,tool));
    }

    @Test void foliageDoesNotSilenceItsOwnRustleOrLetItCrossAWindow(){
        var room=new Room();
        var ear=new Vec3(.5,1.5,.5);
        var tree=new Vec3(.5,5.28,.5);
        room.put(0,4,0,Blocks.OAK_LEAVES.defaultBlockState());
        assertEquals(OPEN,RoomSound.between(room,ear,tree,true));
        room.put(0,3,0,Blocks.GLASS.defaultBlockState());
        assertEquals(SEALED,RoomSound.between(room,ear,tree,true));
    }

    @Test void aBankNeedsRealOpenWaterAndAStandingChainOrBollard(){
        for(var facing:Direction.Plane.HORIZONTAL){
            var room=new Room();
            var eye=new BlockPos(-122,104,307);
            var lip=eye.relative(facing,7);
            room.cells.put(lip,Blocks.IRON_CHAIN.defaultBlockState());
            room.cells.put(lip.below(),Blocks.STONE.defaultBlockState());
            var water=lip.relative(facing).below(2);
            for(int i=-1;i<=1;i++)room.cells.put(water.relative(facing.getClockWise(),i),Blocks.WATER.defaultBlockState());
            var source=BerthSound.rail(room,eye,-13);
            assertNotNull(source);
            assertTrue(source.distanceToSqr(Vec3.atBottomCenterOf(lip))<.4);
            assertEquals(OPEN,RoomSound.between(room,Vec3.atCenterOf(eye).add(0,1.12,0),source,false));
            room.cells.put(water.above(),Blocks.OAK_PLANKS.defaultBlockState());
            assertNull(BerthSound.rail(room,eye,51));
            room.cells.remove(water.above());
            room.cells.remove(lip);
            assertNull(BerthSound.rail(room,eye,14));
            room.cells.put(lip,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
            assertNotNull(BerthSound.rail(room,eye,5));
            room.cells.remove(water.relative(facing.getCounterClockWise()));
            assertNull(BerthSound.rail(room,eye,4));
        }
    }
    @Test void twoStrokesFollowedByThePaperTurningAndNothingOnEitherLift(){
        long start=65526;
        int paper=((int)start<<3)|4;
        int graphite=0,crease=0;
        for(int i=-3;i<121;i++){
            assertNull(BerthSound.paper(1,start+i));
            var accent=BerthSound.paper(paper,start+i);
            if("graphite".equals(accent))graphite++;
            if("crease".equals(accent))crease++;
            if(i<0 || i>90 || i>=33 && i<43 || i>=69 && i<78)assertNull(accent);
        }
        assertEquals(10,graphite);
        assertEquals(4,crease);
        assertTrue(CounterSound.cooldown("house_graphite")<40);
        assertTrue(CounterSound.cooldown("house_lapping")>6.33*20);
    }
    @Test void environmentalAttemptsAreSparseAndIndependentOfTheLevelRng(){
        var winds=new HashSet<Integer>();
        var gaps=new HashSet<Integer>();
        for(long t=0;t<24000;t+=67){
            int pick=WeatherSound.stir(t,235);
            winds.add(pick);
            assertEquals(pick,WeatherSound.stir(t,235));
            int gap=WeatherSound.gap(pick,true),retry=WeatherSound.gap(pick,false);
            assertTrue(gap>=49 && gap<=101 && retry>=19 && retry<=33);
            gaps.add(gap);
        }
        assertTrue(winds.size()>350 && gaps.size()>=50);
        assertTrue(CounterSound.cooldown("house_gull")>600);
        assertTrue(CounterSound.cooldown("house_wake")>100);
    }

    @Test void eachTradeHasOneRecordedContactAndNoWorkNoiseInTheRest() throws Exception {
        var keys=new HashSet<String>();
        try(var in=RoomSoundTest.class.getResourceAsStream("/assets/wildercord/kit_sounds.json")){
            assertNotNull(in);
            keys.addAll(JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonObject("events").keySet());
        }
        for(var role:RoadHand.values())for(int id:new int[]{17,42,790}){
            int work=Math.round(role.duration*20);
            long origin=7_154_043_000L;
            int hits=0;
            for(int t=-10;t<work+65;t++){
                var contact=CounterSound.road(role,origin,origin+t,t,id);
                if(contact==null)continue;
                assertTrue(t>5 && t<work-3,role.name());
                assertTrue(keys.contains(contact.startsWith("yard_")?contact:"house_"+contact),contact);
                if(role==RoadHand.TUTOR)assertEquals(.604,t/(20.*role.duration),.012);
                if(role==RoadHand.LOOKOUT)assertEquals(.27,t/(20.*role.duration),.012);
                hits++;
            }
            assertEquals(1,hits,role.name());
            hits=0;
            for(int t=0;t<12000;t++){
                if(CounterSound.road(role,-1,origin+t,t,id)==null)continue;
                double sec=(t+Math.floorMod(id*71,239))/20.%(role.duration+2.9F);
                assertTrue(sec>=.1 && sec<role.duration-.1,role.name());
                assertNull(CounterSound.road(role,-1,origin+t+1,t+1,id));
                hits++;
            }
            assertEquals(600/(role.duration+2.9F),hits,1,role.name());
        }
    }
}
