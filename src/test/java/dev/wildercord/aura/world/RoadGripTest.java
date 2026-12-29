package dev.wildercord.aura.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class RoadGripTest {
    @Test void theGauntletAndThumbTurnOnTheGripAndTheCuffStaysBehind()throws IOException{
        for(int i=0;i<18;i++){
            String name=i<16?new Figure(Kind.TEACHER,i).rig():i==16?"fallen_crown":"null_warden";
            var parts=new HashMap<String,JsonObject>();
            String path="/assets/wildercord/models/entity/folk/"+name+".geo.json";
            try(var stream=RoadGrip.class.getResourceAsStream(path)){
                assertNotNull(stream,path);
                var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
                var bones=root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
                for(var bone:bones){
                    var b=bone.getAsJsonObject();
                    parts.put(b.get("name").getAsString(),b);
                }
            }
            for(String side:List.of("left","right")){
                var hand=parts.get("hand_"+side);
                assertNotNull(hand,name);
                assertEquals("fore_"+side,hand.get("parent").getAsString());
                assertEquals(parts.get("grip_"+side).get("pivot"),hand.get("pivot"));
                assertTrue(hand.getAsJsonArray("cubes").size()>=2,name);
                assertTrue(parts.get("fore_"+side).getAsJsonArray("cubes").size()>=3,name);
            }
        }
    }

    private static Quaternionf arm(Map<String,Quaternionf> j,String side){
        return new Quaternionf(j.get("body")).mul(j.get("arm_"+side)).mul(j.get("fore_"+side));
    }

    private static void aligned(FighterRig.Pose p,Map<String,Quaternionf> j,String side){
        var fist=arm(j,side).mul(j.get("hand_"+side));
        var axis=p.weapon().transformDirection(new Vector3f(0,0,1));
        assertTrue(axis.dot(fist.transform(new Vector3f(0,-1,0)))>.99999F);
    }

    private static float check(FighterRig.Pose p,RoadForm form,float t,RoadRecovery stop,boolean both){
        var joints=RoadGrip.fit(p,form,t,stop);
        var shoulder=new Vector3f(6.25F,9.85F,.12F).rotate(joints.get("body")).add(0,11.4F+p.lift(),0);
        var upper=new Quaternionf(joints.get("body")).mul(joints.get("arm_right"));
        var palm=shoulder.add(new Vector3f(0,-4.73F,-.12F).rotate(upper))
            .add(new Vector3f(0,-4.05F,-.24F).rotate(arm(joints,"right")));
        aligned(p,joints,"right");
        if(both)assertTrue(LowBrace.secure(new FighterRig.Pose(p.lift(),joints,p.weapon())));
        if(form.actor.practice()){
            var fitted=FencerFit.school(joints).angles();
            aligned(p,fitted,"right");
            if(both)aligned(p,fitted,"left");
        }
        return palm.distance(p.weapon().getTranslation(new Vector3f()));
    }

    @Test void theSupportHandTakesTheWrapAndReleasesBeforeTheSwing(){
        int frames=0,joined=0;
        float worst=0;
        for(int i=0;i<16;i++)for(var actor:List.of(new Figure(Kind.CROWN,i),new Figure(Kind.TEACHER,i),
            new Figure(Kind.TEACHER,i,2,3),new Figure(Kind.HUNTER,i))){
            for(var cut:List.of(Cut.HEAD,Cut.HEW,Cut.SCYTHE,Cut.BELL)){
                if(actor.kind()==Kind.HUNTER && (i!=0 || cut==Cut.HEW))continue;
                var form=new RoadForm(actor,cut,4,false,0);
                boolean held=actor.kind()==Kind.CROWN && cut==Cut.HEW ||
                    actor.kind()!=Kind.HUNTER && cut==Cut.HEAD;
                for(float t=0;t<=form.length;t+=.25F){
                    boolean both=held && t>=form.launch-3 && t<=form.launch;
                    var frame=form.frame(t,true);
                    worst=Math.max(worst,check(frame,form,t,null,both));
                    if(both)joined++;
                    if(t==form.launch+2 && !actor.practice())
                        assertFalse(RoadGrip.fit(frame,form,t,null).containsKey("hand_left"));
                    frames++;
                }
            }
        }
        System.out.println("ROAD GRIP "+frames+" frames, "+joined+" double holds, hand error "+worst);
        assertTrue(worst<.0001F && joined>800);
    }

    @Test void aSecondObserverGetsTheSameInterruptedHandsWithoutTwistingTheOriginalPose(){
        var form=new RoadForm(new Figure(Kind.CROWN,1),Cut.HEW,3,false,0);
        float worst=0;
        for(int at=form.launch-4;at<form.launch;at++){
            int mark=RoadRecovery.interrupt(form,at,.675,new net.minecraft.world.phys.Vec3(1,23,-5));
            var stop=new RoadRecovery(form,mark);
            for(float t=stop.time();t<form.length;t+=.125F){
                var pose=stop.frame(t);
                var before=new Quaternionf(pose.joints().get("fore_right"));
                var a=RoadGrip.fit(pose,form,t,stop);
                var b=RoadGrip.fit(pose,form,t,stop);
                assertEquals(before,pose.joints().get("fore_right"));
                assertEquals(a,b);
                worst=Math.max(worst,check(pose,form,t,stop,false));
            }
        }
        assertTrue(worst<.0001F,"hand missed by "+worst);
    }
}
