package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FencingTest {
    @Test void fourIndividualsSixteenHousesTwelveExchanges(){
        var forms=new HashSet<Integer>();
        var rests=new HashSet<GuardPose>();
        for(int i=0;i<16;i++){
            var school=FencingSchool.of(i);
            var seen=new HashSet<Integer>();
            for(int j=12;j<=15;j++)assertTrue(rests.add(school.rest(j)));
            for(int r=0;r<12;r++){
                int code=FencingPass.deal(i,r,134,12,40,80);
                var match=new FencingPass(i,12,code);
                forms.add(match.style());
                seen.add(match.style());
                assertTrue(match.duration()>90 && match.duration()<250);
                assertEquals((code&16)!=0?12:13,match.leader());
                assertTrue(match.beats().stream().filter(k->k.cue()==FencingPass.Cue.CROSS).count()>=2);
                assertEquals(FencingPass.Cue.RETURN,match.beats().getLast().cue());
                assertEquals(24,match.sample(999).z(false));
            }
            assertEquals(3,seen.size());
        }
        assertEquals(12,forms.size());
        assertEquals(64,rests.size());
    }

    @Test void conditioningAffectsAnExchangeAndAnUpsetIsPossible(){
        int wins=0,other=0;
        for(int i=0;i<600;i++){
            int well=FencingPass.deal(0,i,251,12,85,35);
            int poor=FencingPass.deal(0,i,251,12,10,35);
            wins+=(well&32)!=0?1:0;
            other+=(poor&32)!=0?1:0;
            assertTrue(new FencingPass(0,12,well).duration()<new FencingPass(0,12,poor).duration());
        }
        assertTrue(wins<600 && other>0 && wins-other>260);
    }

    @Test void wristsHeelsAndForgedCenterlinesAgreeThroughEveryBind(){
        int count=0;
        for(int id=0;id<16;id++)for(int first=12;first<=14;first+=2){
            for(int form:FencingSchool.of(id).lessons)for(int flags=0;flags<8;flags++){
                var match=new FencingPass(id,first,form|flags<<4|34<<7|65<<14);
                for(float t=0;t<=match.duration();t+=.5F){
                    var move=match.sample(t);
                    assertTrue(Math.hypot(move.x(true)+move.x(false),move.z(true)+move.z(false))>15);
                    for(boolean lead:new boolean[]{true,false}){
                        int seat=lead?match.leader():match.leader()^1;
                        float h=SectCast.at(seat).height;
                        assertTrue(Math.abs(move.x(lead))<=17);
                        var steel=SwordMesh.practice(id,(seat&1)+2);
                        var p=FighterRig.pose(move,lead,h,steel,true);
                        assertTrue(p.weapon().isFinite());
                        assertTrue(steel.lowest(p.weapon())>=-.02F);
                        var j=p.joints();
                        for(var rotation:j.values())assertTrue(rotation.isFinite());
                        var shoulder=j.get("body").transform(new Vector3f(6.25F,9.85F,.12F))
                            .add(0,11.4F+p.lift(),0);
                        var upper=j.get("body").mul(j.get("arm_right"),new org.joml.Quaternionf());
                        shoulder.add(upper.transform(new Vector3f(0,-4.73F,-.12F)));
                        shoulder.add(upper.mul(j.get("fore_right")).transform(new Vector3f(0,-4.05F,-.24F)));
                        assertTrue(shoulder.distance(p.weapon().getTranslation(new Vector3f()))<.015F);
                        if(move.from().meet()==null || !move.bound() && move.since()!=0)continue;
                        var target=FighterRig.crossing(move.from().meet(),move,lead,h);
                        if(move.bound())target.lerp(FighterRig.crossing(move.to().meet(),move,lead,h),move.amount());
                        float d=shoulder.distance(target);
                        assertTrue(d>4 && d<steel.reach());
                        var point=p.weapon().transformPosition(steel.centerline(d));
                        assertEquals(0,point.distance(target),.015F);
                        count++;
                    }
                }
            }
        }
        assertTrue(count>50000);
    }

    @Test void allKneeAndAnkleHingesExist() throws Exception {
        for(var who:SectCast.ROLL){
            if(!who.rank.sword())continue;
            var file=Path.of("src/main/resources/assets/wildercord/models/entity/folk",who.rig()+".geo.json");
            var bones=JsonParser.parseString(Files.readString(file)).getAsJsonObject()
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            var limbs=new HashSet<String>();
            for(var item:bones){
                var bone=item.getAsJsonObject();
                if(bone.has("cubes") && bone.getAsJsonArray("cubes").size()>0)limbs.add(bone.get("name").getAsString());
            }
            for(String side:new String[]{"right","left"}){
                assertTrue(limbs.contains("shin_"+side),who.rig());
                assertTrue(limbs.contains("foot_"+side),who.rig());
            }
        }
    }
}
