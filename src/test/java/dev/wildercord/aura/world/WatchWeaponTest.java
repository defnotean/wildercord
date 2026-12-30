package dev.wildercord.aura.world;

import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.aura.world.WatchWeapon.Action.*;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

class WatchWeaponTest {
    private static Vector3f hand(WatchWeapon.Pose p,int s){
        var j=p.body();
        String k=s==1?"right":"left";
        return new Vector3f(0,-4.85F,-.24F).rotate(j.get("fore_"+k)).add(0,-5.03F,-.12F)
            .rotate(j.get("arm_"+k)).add(5.31F*s,9.26F,.12F).rotate(j.get("body")).add(0,14.18F+p.lift(),0);
    }
    @Test void everyWristMeetsItsRealGrip(){
        for(boolean trained:new boolean[]{false,true})for(var move:values()){
            if(move==NONE)continue;
            for(int i=0;i<=8*move.duration;i++){
                float time=i*.125F;
                var p=WatchWeapon.pose(move,time,true,trained,1);
                assertEquals(0,hand(p,1).distance(p.dominant()),.0024,move.name());
                if(WatchWeapon.twoHands(move,time,trained)){
                    assertEquals(0,p.slide(),.0001,move.name());
                    assertEquals(0,hand(p,-1).distance(p.lead()),.0024,move.name());
                    assertEquals(0,new Vector3f(0,p.gap(),0).rotate(p.rotation()).add(hand(p,1))
                        .distance(hand(p,-1)),.0031,move.name());
                }else assertTrue(move==SET || move==STAND || move==SIGNAL);
                assertTrue(p.gap()>5.24 && p.gap()<16.8,move+" "+time+" "+p.gap());
                for(var q:p.body().values())assertTrue(q.isFinite());
            }
            long cue=move.send(55040121503L,-133.488F,trained);
            assertEquals(trained,veteran(cue));
            assertEquals(55040121503L,start(cue));assertEquals(move,of(cue));assertEquals(-133.488F,bearing(cue),.004);
        }
    }
    private static Vector3f boot(WatchWeapon.Pose p,int side){
        String k=side>0?"right":"left";
        return new Vector3f(0,-5.73F,0).rotate(p.body().get("shin_"+k)).add(0,-7.35F,0)
            .rotate(p.body().get("leg_"+k)).add(2.07F*side,14.54F+p.lift(),0);
    }
    @Test void drawAndStandMeetAllFourActualStreetAnimations(){
        for(int cut=0;cut<4;cut++){
            String rig=CityDress.rig(Archetype.CITY_WATCHMAN,cut);
            var bones=OathSteel.resource("animations/entity/folk/"+rig+".animation.json")
                .getAsJsonObject("animations").getAsJsonObject("animation."+rig+".idle").getAsJsonObject("bones");
            var joints=new java.util.HashMap<String,Quaternionf>();
            for(var k:List.of("body","arm_left","arm_right","fore_left","fore_right","grip_right",
                    "leg_left","leg_right","shin_left","shin_right")){
                var a=OathSteel.vec(bones.getAsJsonObject(k).getAsJsonObject("rotation").get("0.0"));
                a.mul((float)Math.PI/180);
                joints.put(k,new Quaternionf().rotationZYX(a.z,a.y,a.x));
            }
            float lift=OathSteel.vec(bones.getAsJsonObject("root").getAsJsonObject("position").get("0.0")).y;
            var angle=new Quaternionf(joints.get("body")).mul(joints.get("arm_right"))
                .mul(joints.get("fore_right")).mul(joints.get("grip_right"));
            var leather=OathSteel.vec(bones.getAsJsonObject("gauntlet_hold").getAsJsonObject("position").get("0.0"));
            var haft=OathSteel.vec(bones.getAsJsonObject("grip_right").getAsJsonObject("position").get("0.0"));
            var idle=new WatchWeapon.Pose(joints,lift,new Vector3f(),new Vector3f(),angle,0,leather.y);
            assertTrue(leather.y>5.5F);
            assertEquals(0,new Vector3f(leather).rotate(joints.get("grip_right")).add(haft).length(),.002F);
            for(boolean trained:new boolean[]{false,true})for(var move:List.of(SET,STAND)){
                var p=WatchWeapon.fromCue(move.send(300,0,trained),move==SET?0:move.duration,0);
                for(int s:new int[]{1,-1}){
                    assertEquals(0,hand(idle,s).distance(hand(p,s)),.30,rig);
                    assertEquals(0,boot(idle,s).distance(boot(p,s)),.03,rig);
                }
                assertEquals(1,Math.abs(angle.dot(p.rotation())),.00001,rig);
                assertEquals(leather.y,p.slide(),.001F,rig);
                var tip=p.world(180,16).transformPosition(new Vector3f(0,-16.031F,-1.12F));
                assertEquals(.096F,tip.y,.003F,rig);
            }
        }
    }
    @Test void handOffTheBeltBeforeCatchingTheHaft(){
        for(boolean trained:new boolean[]{false,true}){
            var start=WatchWeapon.pose(SET,0,true,trained,0);
            var end=WatchWeapon.pose(STAND,STAND.duration,true,trained,0);
            assertEquals(0,start.dominant().distance(end.dominant()),.001);
            assertEquals(0,hand(start,-1).distance(hand(end,-1)),.001);
            assertTrue(new Vector3f(0,1,0).rotate(start.rotation()).y>.99);
            assertTrue(start.dominant().x>10 && hand(start,-1).x<-3);
            assertTrue(hand(start,-1).y<18);
            assertFalse(WatchWeapon.twoHands(SET,0,trained));
            assertTrue(WatchWeapon.twoHands(SET,8,trained));
            var call=WatchWeapon.pose(SIGNAL,12,true,trained,0);
            assertTrue(hand(call,-1).distance(call.lead())>4);
        }
        assertFalse(WatchWeapon.twoHands(SET,6,false));
        assertTrue(WatchWeapon.twoHands(SET,6,true));
        for(var move:List.of(POST,THRUST,SWING,DRIVE,CHECK,STUMBLE,YIELD,SIGNAL)){
            var novice=WatchWeapon.fromCue(move.send(43,21,false),5,1);
            var trained=WatchWeapon.fromCue(move.send(43,21,true),5,1);
            assertTrue(trained.dominant().distance(novice.dominant())>.36,move.toString());
            assertTrue(trained.body().get("body").dot(novice.body().get("body"))<.9998,move.toString());
        }
    }
    @Test void rankAndInterruptedPoseReachAnotherObserver(){
        long now=(1L<<36)+715;
        for(boolean trained:new boolean[]{false,true})for(var move:List.of(POST,THRUST,SWING,DRIVE)){
            for(int tick=0;tick<=Math.max(move.last,12);tick++){
                var react=tick<move.first?STUMBLE:CHECK;
                long prior=move.send(now,11,trained);
                long cue=react.send(now+tick,11,trained,prior);
                assertEquals(trained,veteran(cue));
                assertEquals(react,of(cue));
                assertEquals(7,age(now+tick+7,cue));
                var before=WatchWeapon.fromCue(prior,tick,1);
                var after=WatchWeapon.fromCue(cue,0,1);
                assertEquals(0,before.dominant().distance(after.dominant()),.001);
                assertEquals(0,before.lead().distance(after.lead()),.001);
                assertEquals(1,before.rotation().dot(after.rotation()),.0001);
            }
        }
    }
    @Test void contactArcIsIdenticalOnTheServerAndBothClients(){
        for(var move:List.of(THRUST,SWING,DRIVE)){
            for(int i=move.first*9;i<=move.last*9;i++){
                float t=i/9F;
                var authoritative=WatchWeapon.pose(move,t,false).world(37.5F,1.03F);
                for(boolean trained:new boolean[]{false,true}){
                    long cue=move.send(55,37.5F,trained);
                    var client=WatchWeapon.fromCue(cue,t,.74F).world(37.5F,1.03F);
                    assertTrue(authoritative.equals(client,.0001F),move+" at "+t);
                }
            }
        }
    }
    private static float[] mesh(int cut,String part){
        var source=OathSteel.resource("models/entity/folk/"+CityDress.rig(Archetype.CITY_WATCHMAN,cut)+".geo.json");
        var bones=source.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        for(var bone:bones){
            var b=bone.getAsJsonObject();
            if(b.get("name").getAsString().equals(part))
                return OathSteel.mesh(b,OathSteel.vec(b.get("pivot")),List.of(part)).vertices();
        }
        throw new AssertionError(part);
    }
    private static List<AABB> breastplate(int cut){
        var boxes=new ArrayList<AABB>();
        var hull=mesh(cut,"body");
        for(int i=0;i<hull.length;i+=24){
            var box=new AABB(hull[i],hull[i+1],hull[i+2],hull[i],hull[i+1],hull[i+2]);
            for(int j=i+3;j<i+24;j+=3)box=box.minmax(new AABB(hull[j],hull[j+1],hull[j+2],hull[j],hull[j+1],hull[j+2]));
            boxes.add(box.inflate(.63));
        }
        return boxes;
    }
    private static Vec3 wood(WatchWeapon.Pose p,float along){
        // Transform the centre line back into the breastplate's local coordinates.
        var v=new Vector3f(0,along-p.slide(),-1.12F).rotate(p.rotation()).add(p.dominant())
            .sub(0,14.18F+p.lift(),0).rotate(new Quaternionf(p.body().get("body")).conjugate());
        return new Vec3(v.x,v.y,v.z);
    }
    @Test void wholeHaftClearsTheBreastplateAndTheGround(){
        var weapon=mesh(0,"grip_right");
        var v=new Vector3f();
        for(int cut=0;cut<4;cut++){
            var chest=breastplate(cut);
            for(boolean trained:new boolean[]{false,true})for(var move:values()){
                if(move==NONE)continue;
                Quaternionf previous=null;
                for(int i=0;i<=move.duration*8;i++){
                    float t=i*.125F;
                    var p=WatchWeapon.fromCue(move.send(150,0,trained),t,1);
                    var start=wood(p,-16.03F);
                    var end=wood(p,19.97F);
                    for(var box:chest)if(box.clip(start,end).isPresent())
                        fail("haft inside chest "+move+" "+t+" trained="+trained+" cut="+cut);
                    if(previous!=null)assertTrue(Math.abs(p.rotation().dot(previous))>.999,move.toString());
                    previous=p.rotation();
                    if(cut==0)for(int j=0;j<weapon.length;j+=3){
                        v.set(weapon[j],weapon[j+1]-p.slide(),weapon[j+2]).rotate(p.rotation()).add(p.dominant());
                        if(v.y<-.02F)fail("grounded "+move+" "+t);
                    }
                }
            }
        }
    }
    @Test void everyCutPresentsTheSameWoodAndSteel(){
        JsonObject standard=null;
        for(int i=0;i<4;i++){
            var root=OathSteel.resource("models/entity/folk/"+CityDress.rig(Archetype.CITY_WATCHMAN,i)+".geo.json");
            var bones=root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            for(var bone:bones){
                var b=bone.getAsJsonObject();
                String name=b.get("name").getAsString();
                if(name.startsWith("arm_") || name.startsWith("fore_") || name.startsWith("grip_"))
                    assertEquals(5.31,Math.abs(OathSteel.vec(b.get("pivot")).x),.0001);
                if(name.equals("grip_right")){
                    assertTrue(b.getAsJsonArray("cubes").size()>16);
                    for(var box:b.getAsJsonArray("cubes"))box.getAsJsonObject().remove("uv");
                    if(standard==null)standard=b;else assertEquals(standard,b);
                }
            }
        }
        assertNotNull(standard);
    }
    @Test void buyerCrossingTheMarketThrustStillBlocksTheActualContact(){
        var civilian=new AABB(-.3,0,.558,.3,1.95,1.158).inflate(.028);
        var raider=new AABB(-.3,0,1.43,.3,1.95,2.03);
        for(boolean trained:new boolean[]{false,true})for(int height=0;height<8;height++){
            double z=0;
            BladeSweep.Touch hit=null;
            for(int tick=THRUST.first+1;tick<=THRUST.last && hit==null;tick++){
                double step=tick<=THRUST.first+4?(trained?.087:.062):0;
                var steel=WatchWeapon.pass(THRUST,tick,height<<10,0,new Vec3(0,0,step));
                hit=steel.touch(new Vec3(0,0,z),raider,raider);
                z+=step;
            }
            assertNotNull(hit);
            assertTrue(civilian.clip(hit.socket(),hit.point()).isPresent());
            assertFalse(civilian.move(.96,0,0).clip(hit.socket(),hit.point()).isPresent());
        }
    }
    @Test void ordinaryReachAndRealMisses(){
        for(var move:values()){
            if(!move.strike())continue;
            assertThrows(IllegalArgumentException.class,()->WatchWeapon.pass(move,move.first,0,0,Vec3.ZERO));
            for(int style:new int[]{0,3182,8191}){
                boolean held=false;
                double z=switch(move){case DRIVE->.56;case THRUST->1.61;default->1.39;};
                for(int i=move.first+1;i<=move.last;i++){
                    var steel=WatchWeapon.pass(move,i,style,0,Vec3.ZERO);
                    held|=steel.hits(Vec3.ZERO,new AABB(-.29,0,z-.29,.29,1.812,z+.29));
                    assertFalse(steel.hits(Vec3.ZERO,new AABB(-.3,0,2.47,.3,1.91,3.01)));
                    assertFalse(steel.hits(Vec3.ZERO,new AABB(-.3,0,-2.54,.3,1.91,-1.87)));
                }
                assertTrue(held,move+" at "+z+" cut "+style);
            }
        }
    }
}
