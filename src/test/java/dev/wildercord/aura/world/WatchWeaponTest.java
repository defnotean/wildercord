package dev.wildercord.aura.world;

import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.aura.world.WatchWeapon.Action.*;
import com.google.gson.JsonObject;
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
        for(var move:values()){
            if(move==NONE)continue;
            for(int i=0;i<=8*move.duration;i++){
                float time=i*.125F;
                var p=WatchWeapon.pose(move,time,true);
                assertEquals(0,hand(p,1).distance(p.dominant()),.0024,move.name());
                if(move!=SIGNAL){
                    assertEquals(0,hand(p,-1).distance(p.lead()),.0024,move.name());
                    assertEquals(0,new Vector3f(0,p.gap(),0).rotate(p.rotation()).add(hand(p,1))
                        .distance(hand(p,-1)),.0031,move.name());
                }
                assertTrue(p.gap()>5.24 && p.gap()<16.8,move+" "+time+" "+p.gap());
                for(var q:p.body().values())assertTrue(q.isFinite());
            }
            long cue=move.send(55040121503L,-133.488F);
            assertEquals(55040121503L,start(cue));assertEquals(move,of(cue));assertEquals(-133.488F,bearing(cue),.004);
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
