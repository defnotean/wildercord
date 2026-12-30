package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.monster.FaultSands;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.monster.SandmawRules.*;
import static org.junit.jupiter.api.Assertions.*;

class SandmawSoundTest {
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyCarapaceFollowsTheReleasedMarkAndNotTheNextTarget(){
        var forms=new HashSet<String>();
        int beats=0;
        assertTrue(SandmawSound.prepare());
        var origins=List.of(Vec3.ZERO,new Vec3(-31.5,93,7.5));
        for(int move:PICKS)for(boolean hot:List.of(false,true)){
            var form=FaultSands.of(move,hot);
            if(form==null)continue;
            assertTrue(forms.add(form.clip()));
            var opening=SandmawSound.note(form,-1);
            assertNotNull(opening);
            assertNotNull(opening.joint());
            for(int i=0;i<form.beats().size();i++){
                beats++;
                var beat=form.beats().get(i);
                var note=SandmawSound.note(form,i);
                assertNotNull(note);
                assertEquals(1,form.weight(form.contact(i)),.0001);
                for(int degrees=-180;degrees<180;degrees+=15)for(var base:origins){
                    double yaw=Math.toRadians(degrees);
                    var facing=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
                    var origin=switch(beat.anchor()){
                        case START->base;
                        case MARK->base.add(facing.scale(5.5));
                        case RETARGET->base.add(1.7,0,-4.3);
                        default->throw new AssertionError(beat.anchor());
                    };
                    var aim=beat.anchor()==EncounterPattern.Anchor.RETARGET?
                        origin.subtract(base).normalize():facing;
                    var mark=new StrikeCue(origin,aim,beat.field());
                    var pos=SandmawSound.source(note,base,degrees,87,form,i,mark);
                    assertTrue(pos.y>base.y+.08 && pos.y<base.y+5,form.clip()+" "+pos);
                    var d=pos.subtract(origin);
                    double across=d.z*aim.x-d.x*aim.z,along=d.dot(aim);
                    assertTrue(mark.field().hits(across,along,0,false),form.clip()+" "+i+" "+pos);
                    if(note.joint()==null){
                        var q=new Vec3((int)(pos.x*8)/8.,base.y,(int)(pos.z*8)/8.).subtract(origin);
                        assertTrue(mark.field().hits(q.z*aim.x-q.x*aim.z,q.dot(aim),0,false),
                            "packet outside released field "+form.clip());
                    }
                }
            }
            assertNull(SandmawSound.note(form,form.beats().size()));
        }
        assertEquals(SandmawSound.STEPS.keySet(),forms);
        assertEquals(10,forms.size());
        assertEquals(25,beats);
    }

    @Test void hookDirectionsReverseOnTheSecondCarapace(){
        for(boolean hot:List.of(false,true)){
            var form=FaultSands.of(SHEAR,hot);
            var left=SandmawSound.source(SandmawSound.note(form,0),Vec3.ZERO,0,1,form,0,null);
            var right=SandmawSound.source(SandmawSound.note(form,1),Vec3.ZERO,0,1,form,1,null);
            assertEquals(hot,left.x<0);
            assertEquals(hot,right.x>0);
            assertTrue(left.distanceTo(right)>2.55 && Math.min(left.z,right.z)>2);
        }
    }

    @Test void theJetHearsTheBlockItActuallyMeets(){
        assertEquals("matter_strike",SandmawSound.material(Blocks.IRON_BLOCK.defaultBlockState()));
        assertEquals("matter_wood",SandmawSound.material(Blocks.OAK_PLANKS.defaultBlockState()));
        assertEquals("matter_crunch",SandmawSound.material(Blocks.STONE.defaultBlockState()));
        assertEquals("matter_shard",SandmawSound.material(Blocks.GLASS.defaultBlockState()));
        assertEquals("matter_sand",SandmawSound.material(Blocks.RED_SAND.defaultBlockState()));
        assertEquals("matter_grains",SandmawSound.material(Blocks.GRAVEL.defaultBlockState()));
    }
}
