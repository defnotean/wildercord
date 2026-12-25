package dev.wildercord.cast.events;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.OathSteel;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventLeaderTest {
    @Test void everyLeaderHasSixIndependentTechniquesAndTheRightKindOfContact() throws Exception {
        var keys=new HashSet<String>();
        var signs=new HashSet<>();
        int casts=0,fields=0,cuts=0;
        for(var leader:EventLeader.values()){
            String base=leader.model;
            assertTrue(signs.add(leader.omen));
            assertEquals(6,leader.count());
            var names=new HashSet<String>();
            var path="/assets/wildercord/animations/entity/overhaul/"+base+".animation.json";
            try(var in=getClass().getResourceAsStream(path)){
                assertNotNull(in);
                var tracks=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("animations");
                for(int id=1;id<=leader.count();id++){
                    var attack=leader.move(id);
                    assertTrue(keys.add(attack.key()));
                    assertTrue(attack.near()>=0 && attack.near()<attack.far());
                    assertTrue(attack.warning()>=15 && attack.duration()-attack.end()>=10);
                    if(attack.field()!=null){
                        var score=attack.field();
                        assertEquals(score.duration(),attack.duration());
                        for(int k=0;k<score.beats().size();k++){
                            var b=score.beats().get(k);
                            assertTrue(b.warning()>=12);
                            assertEquals(leader.omen,b.omen());
                            assertEquals(1,score.clipTime(score.contact(k)),.0001);
                            assertTrue(names.add(b.pose()));
                            fields++;
                        }
                        continue;
                    }
                    assertTrue(names.add("m"+id));
                    if(attack.rune()){
                        assertNotEquals(EventLeader.CAPTAIN,leader);
                        assertEquals(1,attack.time(attack.warning()),.0001);
                        casts++;
                    }else{
                        assertEquals(EventLeader.CAPTAIN,leader);
                        assertEquals(0,attack.distance(attack.warning()),1e-9);
                        assertEquals(attack.stride(),attack.distance(attack.end()),.0001);
                        assertEquals(1,attack.time(attack.warning()+attack.active()*.5F),.0001);
                        cuts++;
                    }
                }
                for(String clip:names)assertTrue(tracks.has("animation."+base+"."+clip),base+" "+clip);
            }
        }
        assertEquals(24,keys.size());
        assertEquals(3,casts);
        assertEquals(32,fields);
        assertEquals(3,cuts);
    }

    private static boolean touches(OathSteel axe,int id,double x,double z) {
        var move=EventLeader.CAPTAIN.move(id);
        var target=new AABB(x-.3,0,z-.3,x+.3,1.8,z+.3);
        for(int t=move.warning()+1;t<=move.end();t++){
            double d=move.distance(t-1);
            var step=new Vec3(0,0,move.distance(t)-d);
            var edge=axe.sweep(id,"axe_edge",0,move.time(t-1),move.time(t),step);
            if(edge.hits(new Vec3(0,0,d),target))return true;
        }
        return false;
    }

    @Test void captainHasAnOpenInsideAndANarrowDescendingStrike(){
        var edge=List.of("axe_edge");
        var axe=new OathSteel(EventLeader.CAPTAIN.model,Map.of(1,edge,2,edge,3,edge));
        assertFalse(touches(axe,1,0,.72));
        assertTrue(touches(axe,1,.6,1.72));
        assertFalse(touches(axe,2,.6,1.72));
        assertTrue(touches(axe,2,0,3.66));
        assertFalse(touches(axe,2,0,4.54));
        assertTrue(touches(axe,3,0,1.72));
        assertFalse(touches(axe,3,0,2.39));
    }
}
