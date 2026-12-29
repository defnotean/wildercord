package dev.wildercord.client.trials;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.SectCast;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Sample the same quaternions and clip clock used in a live submission.
 * A diagnostic at the keys alone misses the heel sinking during a turn. */
class SchoolFootingTest {
    private static final List<String> MOVES=List.of("walk","amble","at_ease","draw","laden","porter","pursue");

    @Test void heelAndToeMeetTheGroundThroughTheStep() throws Exception {
        var dir=Path.of("src/main/resources/assets/wildercord");
        float penetration=0,gap=0;
        String below="",above="";
        int measured=0,cast=0;
        for(var person:SectCast.ROLL){
            String id=person.rig();
            String asset="animations/entity/folk/"+id+".animation.json";
            var geo=JsonParser.parseString(Files.readString(dir.resolve("models/entity/folk/"+id+".geo.json"))).getAsJsonObject();
            var acts=JsonParser.parseString(Files.readString(dir.resolve(asset))).getAsJsonObject().getAsJsonObject("animations");
            var mesh=BedrockGeoRig.bake(geo,asset,acts,false);
            cast++;
            int clips=0;
            for(var entry:acts.entrySet()){
                String key=entry.getKey();
                String motion=key.substring(key.lastIndexOf('.')+1);
                if(!MOVES.contains(motion) && !motion.startsWith("form_"))continue;
                clips++;
                float duration=entry.getValue().getAsJsonObject().get("animation_length").getAsFloat();
                for(int tick=0;tick<=96;tick++){
                    float t=tick*duration/96;
                    float sole=Float.MAX_VALUE;
                    for(var joint:List.of("foot_right","foot_left")){
                        var ankle=mesh.socket(joint,key,t,null,0,0);
                        for(float z:new float[]{-2.64F,1.58F}){
                            float y=ankle.m31()-ankle.m11()*1.46F+ankle.m21()*z;
                            sole=Math.min(sole,y);
                        }
                    }
                    assertTrue(Float.isFinite(sole));
                    if(-sole>penetration){penetration=-sole;below=key+" at "+t;}
                    if(sole>gap){gap=sole;above=key+" at "+t;}
                    measured++;
                }
            }
            assertTrue(clips>=2,id);
        }
        System.out.println("Footing "+cast+" rigs "+measured+" frames. Low "+penetration+" "+below+" high "+gap+" "+above);
        assertEquals(SectCast.ROLL.size(),cast);
        assertTrue(penetration<.12F && gap<.12F,"Low "+penetration+" "+below+", high "+gap+" "+above);
    }
}
