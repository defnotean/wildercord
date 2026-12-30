package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeCue;
import dev.wildercord.monster.TimberMotion;
import dev.wildercord.monster.Windthrow;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.monster.TimbermaulRules.*;
import static org.junit.jupiter.api.Assertions.*;

class TimberSoundTest {
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void thirteenOpeningsUseTheForefeetJawAndHindquartersOfTheActualBody(){
        assertTrue(TimberSound.prepare());
        var calls=new HashSet<TimberSound.Call>();
        for(int id:PICKS)assertTrue(calls.add(TimberSound.warn(id)));
        assertEquals(13,calls.size());
        var base=new Vec3(-12.3,134,48);
        int poses=0;
        for(int move=IDLE;move<MOVES;move++)for(boolean hot:new boolean[]{true,false}){
            for(int side:new int[]{-1,1})for(int tick=0;tick<=42;tick+=3){
                var pose=TimberMotion.read(move,side,18,tick,hot);
                assertTrue(pose.weight()>=0 && pose.weight()<=1);
                for(String joint:List.of("jaw","paw_left","paw_right","heel_left","heel_right","hump")){
                    var p=TimberSound.socket(base,0,20,pose,joint).subtract(base);
                    var q=TimberSound.socket(base,180,20,pose,joint).subtract(base);
                    assertTrue(p.y>.1 && p.y<7 && p.horizontalDistance()<6,move+" "+pose+" "+joint+" "+p);
                    assertEquals(p.x,-q.x,.001);
                    assertEquals(p.z,-q.z,.001);
                    assertEquals(p.y,q.y,.001);
                    poses++;
                }
            }
        }
        var idle=TimberMotion.read(IDLE,0,0,0,false);
        var jaw=TimberSound.socket(base,0,20,idle,"jaw");
        assertTrue(jaw.z>base.z+1,jaw.toString());
        assertTrue(TimberSound.socket(base,0,20,idle,"heel_left").z<base.z);
        assertTrue(TimberSound.socket(base,0,20,idle,"paw_left").distanceTo(
                TimberSound.socket(base,0,20,idle,"paw_right"))>1.12);
        assertEquals(7200,poses);
    }

    @Test void aReturnUsesTheSameVoiceAndGroundRespondsToActualMaterial(){
        var a=new UUID(36,1);
        assertEquals(TimberSound.pitch(a),TimberSound.pitch(UUID.fromString(a.toString())));
        assertNotEquals(TimberSound.pitch(a),TimberSound.pitch(new UUID(36,42)));
        assertEquals("matter_wood",TimberSound.footing(Blocks.SPRUCE_PLANKS.defaultBlockState()));
        assertEquals("matter_strike",TimberSound.footing(Blocks.IRON_BLOCK.defaultBlockState()));
        assertEquals("matter_sand",TimberSound.footing(Blocks.SAND.defaultBlockState()));
        assertEquals("matter_shard",TimberSound.footing(Blocks.GLASS.defaultBlockState()));
    }

    @Test void allTwentyFiveWindthrowCuesStayOnTheirRelease(){
        int beats=0;
        for(int move:PICKS)for(boolean hot:new boolean[]{true,false}){
            var plan=Windthrow.of(move,hot);
            if(plan==null)continue;
            for(int i=0;i<plan.beats().size();i++){
                beats++;
                var beat=plan.beats().get(i);
                assertNotNull(TimberSound.beat(move,i));
                var pose=TimberMotion.read(move,1,plan.contact(0),plan.contact(i),hot);
                assertEquals(plan.clip(plan.contact(i)),pose.clip());
                assertEquals(plan.clipTime(plan.contact(i)),pose.time());
                assertEquals(1,pose.weight(),.0001);
                var a=new Vec3(0,0,1);
                var mark=new Vec3(9,76,5);
                var start=TimberSound.mark(new StrikeCue(Vec3.ZERO,a,beat.field()));
                var release=TimberSound.mark(new StrikeCue(mark,a,beat.field()));
                assertTrue(start.add(mark).distanceTo(release)<.001);
                assertTrue(start.y>=.12 && start.y<2);
            }
        }
        assertEquals(25,beats);
    }
}
