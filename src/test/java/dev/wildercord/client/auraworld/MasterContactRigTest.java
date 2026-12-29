package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterCrossing;
import dev.wildercord.aura.world.SchoolCadence;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class MasterContactRigTest {
    private static Vector3f at(Matrix4f m){return m.getTranslation(new Vector3f());}

    @Test void aCatchAtEitherEndOfTheGuardNeverReversesTheArcMidStep(){
        var rig=MasterRig.get();
        assertNotNull(rig);
        for(var school:SchoolCadence.values()){
            var name=school.name().toLowerCase(Locale.ROOT);
            var blade=MasterBlade.ARSENAL.get(name);
            var style=SchoolGuard.school(name);
            var idle=rig.sample(rig.clip("idle"),0,rig.newPose());
            var tip=blade.mesh().centerline(blade.reach());
            for(var answer:MasterCrossing.Result.values())for(int side:new int[]{-1,1}){
                int begin=switch(answer){case TURN->0;case GIVE->11;case FLANK->2;case BREAK->6;};
                long event=MasterCrossing.pack(60,answer,side);
                Vector3f prior=null;
                for(int t=0;t<64;t++){
                    float age=t*.25F;
                    // AuraFighter's guard blends at .40 per tick and
                    // stagger at .25. A broken guard changes both.
                    boolean broken=answer==MasterCrossing.Result.BREAK;
                    float stagger=broken?Math.min(1,.25F*age):0;
                    float block=broken?Math.max(0,1-.4F*age):
                        Math.clamp(Math.min(.4F*(begin+age),1-.4F*(begin+age-13)),0,1);
                    var reaction=MasterCrossing.motion(event,60+t/4,t%4*.25F,school);
                    var pose=idle.copy();
                    var hands=SchoolGuard.stance(rig,pose,name,style,64+age,0,0,block,0,stagger,reaction);
                    SchoolGuard.wield(rig,pose,blade,hands,0);
                    var matrix=rig.matrices(pose)[rig.sword];
                    var point=matrix.transformPosition(new Vector3f(tip));
                    assertTrue(matrix.isFinite() && blade.mesh().lowest(matrix)>.02F,name);
                    if(prior!=null)assertTrue(prior.distance(point)<18,name+" "+answer);
                    prior=point;
                }
            }
        }
    }

    @Test void bothFeetStayPlantedAndTheSwordRemainsInHandDuringTheRecoil(){
        var rig=MasterRig.get();
        assertNotNull(rig);
        int count=0;
        for(var school:SchoolCadence.values()){
            var name=school.name().toLowerCase(Locale.ROOT);
            var blade=MasterBlade.ARSENAL.get(name);
            var style=SchoolGuard.school(name);
            var idle=rig.sample(rig.clip("idle"),0,rig.newPose());
            for(int side:new int[]{-1,1})for(var answer:MasterCrossing.Result.values()){
                var home=idle.copy();
                float broken=answer==MasterCrossing.Result.BREAK?1:0;
                var base=SchoolGuard.stance(rig,home,name,style,64,0,0,1-broken,0,broken);
                SchoolGuard.wield(rig,home,blade,base,0);
                var ref=rig.matrices(home);
                var event=MasterCrossing.pack(123,answer,side);
                Vector3f previous=null;
                var tip=blade.mesh().centerline(blade.reach());
                float swing=0;
                for(int t=0;t<64;t++){
                    var pose=idle.copy();
                    var beat=MasterCrossing.motion(event,123+t/4,t%4*.25F,school);
                    var hands=SchoolGuard.stance(rig,pose,name,style,64,0,0,1-broken,0,broken,beat);
                    SchoolGuard.wield(rig,pose,blade,hands,0);
                    var m=rig.matrices(pose);
                    var sword=m[rig.sword];
                    assertTrue(sword.isFinite() && blade.mesh().lowest(sword)>.02F,name);
                    for(String foot:new String[]{"foot_l","foot_r"}){
                        int i=rig.index(foot);
                        assertEquals(0,at(m[i]).distance(at(ref[i])),.002,name);
                    }
                    var grip=m[rig.index("hand_r")].transformPosition(new Vector3f(0,-1,0));
                    assertEquals(0,grip.distance(at(sword)),.002,name);
                    if(style.joined()){
                        var rear=m[rig.index("hand_l")].transformPosition(new Vector3f(0,-1,0));
                        assertEquals(0,rear.distance(sword.transformPosition(new Vector3f(0,0,4.47F))),.07,name);
                    }
                    var point=sword.transformPosition(new Vector3f(tip));
                    var start=ref[rig.sword].transformPosition(new Vector3f(tip));
                    swing=Math.max(swing,point.distance(start));
                    if(previous!=null)assertTrue(previous.distance(point)<3.1F,name);
                    if(t==63)assertEquals(0,point.distance(start),.002,name);
                    previous=point;
                    count++;
                }
                assertTrue(swing>1,name+" "+answer+" lacked a reaction");
            }
        }
        assertEquals(8192,count);
    }
}
