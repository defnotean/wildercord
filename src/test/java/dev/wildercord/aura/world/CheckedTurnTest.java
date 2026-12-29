package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class CheckedTurnTest {
    private static final Figure CROWN=new Figure(Kind.CROWN,school("gale"));
    private static final Figure HUNTER=new Figure(Kind.HUNTER,school("hollow"));

    @Test void onlyTheLoadCanBeStoppedAndItsWoundSurvivesTheSharedInteger(){
        var contact=new Vec3(3,13,-4);
        for(var actor:List.of(CROWN,HUNTER))for(Cut cut:Cut.values()){
            var form=new RoadForm(actor,cut,3,false,18);
            assertEquals(0,RoadRecovery.interrupt(form,0,.5,contact));
            for(int t=form.launch;t<=form.length;t++)assertEquals(0,RoadRecovery.interrupt(form,t,.4,contact));
            if(cut==Cut.WAVE){
                assertEquals(0,RoadRecovery.interrupt(form,3,.5,contact));
                continue;
            }
            for(int t=1;t<form.launch;t++)for(double fraction:new double[]{0,.12345,.74,.9865,1}){
                int signal=RoadRecovery.interrupt(form,t,fraction,contact);
                int network=0x2afd|(signal<<16);
                assertTrue(network<0);
                assertEquals(0x2afd,network&0xffff);
                assertTrue(RoadRecovery.interrupted(network>>>16));
                assertEquals(signal,network>>>16);
                assertEquals(RoadRecovery.Stop.CHECK,RoadRecovery.kind(signal));
                assertEquals(t-1+fraction,RoadRecovery.time(signal),1./128);
                assertTrue(RoadRecovery.end(form,signal)<form.length);
            }
        }
        var practice=new RoadForm(new Figure(Kind.TEACHER,3,2,3),Cut.HEW,3,false,0);
        assertEquals(0,RoadRecovery.interrupt(practice,3,.1,contact));
        for(var stop:RoadRecovery.Stop.values())
            assertFalse(RoadRecovery.interrupted(RoadRecovery.encode(4,.5,stop)));
    }

    private static float largest(FighterRig.Pose from,FighterRig.Pose to){
        float max=0;
        for(var limb:from.joints().entrySet()){
            float dot=limb.getValue().dot(to.joints().get(limb.getKey()));
            max=Math.max(max,1-Math.abs(dot));
        }
        return max;
    }

    @Test void theHiltNeverPassesThroughTheShoulderDuringPreparation(){
        float worst=0,clearance=99;
        for(var cut:List.of(Cut.HEW,Cut.BAIT,Cut.SCYTHE)){
            var action=new RoadForm(CROWN,cut,3,false,0);
            var last=action.frame(0,true);
            for(float t=1/16F;t<=action.launch;t+=1/16F){
                var m=action.sample(t);
                var a=m.start(true).pose();
                var b=m.end(true).pose();
                var arm=new Vector3f(a.x(),a.y(),a.z()).lerp(new Vector3f(b.x(),b.y(),b.z()),m.amount());
                clearance=Math.min(clearance,arm.length());
                var next=action.frame(t,true);
                worst=Math.max(worst,largest(last,next));
                last=next;
            }
        }
        System.out.println("ROAD LOAD minimum arm extension "+clearance+
                " worst turn per sixteenth "+Math.toDegrees(2*Math.acos(1-worst)));
        assertTrue(clearance>2);
        assertTrue(worst<.0152F); // 20 degrees
    }

    @Test void theWoundRollsTheStruckShoulderAndAnEarlyLoadCannotReappear(){
        int frames=0;
        float worst=0,low=99,travel=0;
        for(var actor:List.of(CROWN,HUNTER)){
            var moves=actor==CROWN?List.of(Cut.HEW,Cut.BAIT,Cut.SCYTHE,Cut.HEAD,Cut.ANSWER,Cut.BELL,Cut.RIPOSTE):
                List.of(Cut.RUSH,Cut.SNARE,Cut.SCYTHE,Cut.HEAD,Cut.BELL);
            for(var cut:moves)for(boolean close:new boolean[]{true,false}){
                var form=new RoadForm(actor,cut,3,close,0);
                for(int age:new int[]{2,7,form.launch-1})for(int side:new int[]{-1,1})for(int y:new int[]{10,21}){
                    int signal=RoadRecovery.interrupt(form,age,.563,new Vec3(side*2,y,-4));
                    var clip=new RoadRecovery(form,signal);
                    float end=RoadRecovery.end(form,signal);
                    var expected=form.frame(form.length,true);
                    var last=clip.frame(clip.time());
                    assertTrue(largest(form.frame(clip.time(),true),last)<.00001F);
                    assertTrue(largest(expected,clip.frame(end+1))<.00001F);
                    var shoulder=clip.frame(clip.time()+6).joints().get("body")
                        .getEulerAnglesYXZ(new Vector3f());
                    assertTrue(side*shoulder.z>0 && (y>16)==(shoulder.x>0));
                    for(float t=clip.time()+.25F;t<=end;t+=.25F){
                        var pose=clip.frame(t);
                        worst=Math.max(worst,largest(last,pose));
                        float d=pose.weapon().getTranslation(new Vector3f()).distance(last.weapon().getTranslation(new Vector3f()));
                        travel=Math.max(travel,d);
                        low=Math.min(low,actor.weapon().lowest(pose.weapon()));
                        last=pose;
                        frames++;
                    }
                }
            }
        }
        System.out.println("ROAD INTERRUPTION frames "+frames+" worst quarter turn "+
            Math.toDegrees(2*Math.acos(1-worst))+" hand "+travel+" floor "+low);
        assertTrue(worst<.061F && travel<1.6F && low>0);
    }
}
