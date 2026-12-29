package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.LanternBearerRules.*;
import static org.junit.jupiter.api.Assertions.*;

class LanternCarryTest {
    @Test void eachWispStartsOnTheOriginalWorldOrbit(){
        for(int tell:new int[]{WISP_TELL,WISP_TELL_CHAINED})for(boolean roused:new boolean[]{true,false}){
            int count=roused?WISP_COUNT_ROUSED:WISP_COUNT;
            for(int n=0;n<count;n++){
                int age=tell+n*WISP_EVERY;
                var expected=new Vec3(1.1*Math.cos(age*.9),4.1,1.1*Math.sin(age*.9));
                for(float yaw:new float[]{-172,-91,-20,0,13,48,93,157,381}){
                    var at=LanternCarry.offset(WISPS,age,tell,roused,yaw,false,7);
                    assertEquals(0,expected.distanceTo(at),.00001);
                }
            }
            int end=tell+(count-1)*WISP_EVERY+4;
            for(int age:new int[]{0,2,end}){
                var pose=LanternCarry.motion(WISPS,age,tell,roused);
                assertEquals(Vec3.ZERO,LanternCarry.orbit(pose,age,tell,roused,31));
            }
        }
    }

    @Test void glowingCageStartsOnTheCorrectSideAndLiftsDuringTheRite(){
        var geo=OathSteel.resource("models/entity/overhaul/lantern_bearer.geo.json")
            .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        boolean found=false;
        for(var value:geo.getAsJsonArray("bones")){
            var bone=value.getAsJsonObject();
            if(!bone.get("name").getAsString().equals("beacon"))continue;
            found=true;
            assertEquals("root",bone.get("parent").getAsString());
            var p=OathSteel.vec(bone.get("pivot"));
            assertEquals(23.3F,p.x,.0001F);
            assertEquals(30.37F,p.y,.0001F);
            assertEquals(-10,p.z,.0001F);
        }
        assertTrue(found);
        for(int i=0;i<=100;i++){
            var p=LanternCarry.offset(WATCH,i,0,false,0,false,i);
            assertTrue(p.x< -1.25 && p.x> -1.55,p.toString());
            assertTrue(p.z>.49 && p.z<.72,p.toString());
            assertTrue(p.y>1.71 && p.y<1.88,p.toString());
        }
        for(int tick=10;tick<36;tick++){
            var p=LanternCarry.offset(RITE,tick,RITE_TELL,false,0,false,tick);
            assertEquals(0,p.distanceTo(new Vec3(0,4.3,.3)),.0001);
        }
    }

    @Test void cueVariantsUseTheirOwnHandling(){
        var clips=OathSteel.resource("animations/entity/overhaul/lantern_bearer.animation.json")
            .getAsJsonObject("animations");
        for(boolean dark:new boolean[]{true,false})for(int i=REAP;i<=RITE;i++){
            int tell=tell(i,false);
            for(int tick=0;tick<80;tick++){
                var act=LanternCarry.motion(i,tick,tell,dark);
                assertNotNull(act);
                assertTrue(clips.has("animation.lantern_bearer."+act.clip()),act.clip());
                var form=Barrow.of(i,dark);
                if(form!=null){
                    assertEquals(form.clip(tick),act.clip());
                    assertEquals(form.clipTime(tick),act.seconds(),.0001);
                }
            }
        }
        for(int tell:new int[]{SHOVEL_TELL,SHOVEL_TELL_CHAINED}){
            for(int tick:new int[]{tell,tell+SHOVEL_AGAIN}){
                var act=LanternCarry.motion(SHOVEL,tick,tell,true);
                assertEquals("spade",act.clip());
                assertEquals(1,act.seconds(),.0001);
                assertEquals(1,act.weight(),.0001);
            }
        }
        assertEquals("grave",LanternCarry.motion(GRAVES,16,16,false).clip());
        assertEquals("snag",LanternCarry.motion(SNAGGED,4,0,false).clip());
        assertEquals("hook",LanternCarry.motion(HOOK,12,14,false).clip());
        assertEquals("snuff",LanternCarry.motion(LIGHTS_OUT,4,SNUFF_TELL,true).clip());
    }
}
