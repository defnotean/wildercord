package dev.wildercord.client.trials;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class AbbeySmokeTest {
    @Test void theRimAndTheFaceBlockTheRightPartsOfTheTrail(){
        var camera=new Vector3f(0,26,-70);
        var face=new Vector3f(0,26,0);
        assertEquals(0F,AbbeySmoke.clearance(camera,face,0,26,-10,.8F));
        assertEquals(0F,AbbeySmoke.clearance(camera,face,3.62F,26,-10,.8F));
        assertEquals(1F,AbbeySmoke.clearance(camera,face,9,26,-10,.8F));
        assertEquals(0F,AbbeySmoke.clearance(face,face,10,26,-15,.7F));
        assertEquals(1F,AbbeySmoke.strength(8*8));
        assertTrue(AbbeySmoke.strength(12*12)<1);
        assertEquals(0F,AbbeySmoke.strength(16*16));
        assertEquals(0F,AbbeySmoke.strength(32*32));
    }

    @Test void theFourClericsKeepTheirEyesAndMouthClearAsTheyPass() throws Exception {
        var folder=Path.of("src/main/resources/assets/wildercord");
        for(int cut=0;cut<4;cut++){
            String role="city_cleric"+(cut==0?"":"_"+cut);
            String path="animations/entity/folk/"+role+".animation.json";
            var geometry=JsonParser.parseString(Files.readString(folder.resolve(
                "models/entity/folk/"+role+".geo.json"))).getAsJsonObject();
            var clips=JsonParser.parseString(Files.readString(folder.resolve(path)))
                .getAsJsonObject().getAsJsonObject("animations");
            var body=BedrockGeoRig.bake(geometry,path,clips,false);
            String prefix="animation."+role+".";
            for(String motion:new String[]{"idle","work","walk","greet","talk"}){
                String clip=prefix+motion;
                float length=clips.getAsJsonObject(clip).get("animation_length").getAsFloat();
                float speed=motion.equals("walk")?.299F:0;
                for(int n=0;n<48;n++){
                    float t=length*n/48;
                    var bowl=body.socket("censer",clip,t,null,0,0);
                    var embers=body.socket("lit_embers",clip,t,null,0,0).getTranslation(new Vector3f());
                    var vent=AbbeySmoke.vent(bowl);
                    // The vent sits on the sloping lid above the glowing band.
                    assertEquals(2.597F,vent.distance(embers),.03F);
                    var head=body.socket("head",clip,t,null,0,0);
                    for(int j=0;j<8;j++){
                        double turn=Math.PI*j/4;
                        var eye=new Vector3f(54*(float)Math.sin(turn),n%2==0?26:39,-54*(float)Math.cos(turn));
                        var expression=AbbeySmoke.face(new Matrix4f(head),(n%3-1)*41,(n%5-2)*14);
                        int[] visible={0};
                        AbbeySmoke.trail(vent,expression,eye,83+t*20,speed,1,(x,y,z,r,alpha)->{
                            visible[0]++;
                            assertTrue(y>=vent.y && y<=vent.y+10.55F);
                            assertTrue(alpha>=5 && alpha<=151);
                            var ray=new Vector3f(x,y,z).sub(eye);
                            var gaze=new Vector3f(expression).sub(eye);
                            // Test the full diagonal of each billboard in
                            // angular space, independently of the draw code.
                            double needed=Math.asin(3.4/gaze.length())+Math.asin(r*Math.sqrt(2)/ray.length());
                            assertTrue(gaze.angle(ray)>needed);
                        });
                        if(j==0)assertTrue(visible[0]>=9,role+" lost incense during "+motion+" at "+t);
                        assertTrue(visible[0]<=17);
                    }
                }
            }
        }
    }
}
