package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class DiscipleFormTest {
    @Test void sixteenIndependentFormsPerHouse() throws Exception {
        var distinct=new HashSet<String>();
        var dir=Path.of("src/main/resources/assets/wildercord");
        for(var p:SectCast.ROLL){
            if(!p.rank.sword())continue;
            var file=dir.resolve("animations/entity/folk/"+p.rig()+".animation.json");
            var clips=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("animations");
            for(int id=0;id<MastersRules.SCHOOLS;id++){
                var name="animation."+p.rig()+".form_"+MastersRules.schoolId(id);
                var a=clips.getAsJsonObject(name);
                assertEquals(4.8,a.get("animation_length").getAsDouble());
                var joints=a.getAsJsonObject("bones");
                assertTrue(distinct.add(joints.get("arm_right").toString()+joints.get("grip_right")
                    +joints.get("body")+joints.get("root")),name);
            }
        }
        assertEquals(16*MastersRules.SCHOOLS,distinct.size());
    }

    @Test void everyStrokeSpeedsUpWithoutSkippingContact(){
        for(var p:SectCast.ROLL){
            if(!p.rank.sword())continue;
            var f=DiscipleForm.of(p);
            int initial=DiscipleLife.initial(p);
            assertEquals(p.rank.ordinal(),f.grade(initial));
            assertEquals(3,f.grade(100));
            if(p.rank.student())assertTrue(f.period(initial)>f.period(100));
            for(float force:new float[]{0,.3F,.6F,1}){
                float prior=-1;
                for(int i=0;i<=4096;i++){
                    float warped=f.warp(i/4096F,force);
                    assertTrue(warped>prior,p.rig());
                    prior=warped;
                }
                for(int j=0;j<f.beats();j++){
                    float t=f.hit(j);
                    assertEquals(t,f.warp(t,force));
                    assertTrue(f.warp(t-.03F,1)<f.warp(t-.03F,.0F));
                }
            }
        }
    }

    @Test void forgedGeometryFitsAnActualHand(){
        for(int school=0;school<MastersRules.SCHOOLS;school++){
            float old=0;
            for(int rank=0;rank<=3;rank++){
                var sword=SwordMesh.practice(school,rank);
                assertTrue(sword.reach()>old && sword.reach()>28 && sword.reach()<40);
                old=sword.reach();
                for(int i=0;i<=48;i++){
                    var grip=new Matrix4f().translate(5,11,-1).rotateX(-3.14F*i/48).rotateZ(i*.7F);
                    var blade=sword.contact(grip);
                    assertTrue(sword.lowest(blade)>-.02F);
                    assertEquals(11,blade.m31(),.001);
                    assertEquals(5,blade.m30(),.001);
                }
            }
        }
    }

    @Test void growthNeedsPracticeAndRecovery(){
        for(var p:SectCast.ROLL){
            var body=new DiscipleLife(p,724);
            int before=body.strength();
            for(int i=0;i<800;i++)body.live(SectDuty.DRILL,i*20,0);
            assertTrue(body.tired());
            assertTrue(body.effective()<before);
            assertTrue(body.feed(13,16000));
            for(int i=0;i<300;i++)body.live(SectDuty.SLEEP,16000+i*20,0);
            assertEquals(1,body.nights());
            assertTrue(body.rested());
            body.lesson(22000);
            assertTrue(body.strength()>before);
            assertTrue(body.effective()>=before);
        }
    }
}
