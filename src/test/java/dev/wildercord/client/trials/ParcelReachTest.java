package dev.wildercord.client.trials;

import com.google.gson.JsonParser;
import dev.wildercord.client.oathhold.ParcelReach;
import java.nio.file.Files;
import java.nio.file.Path;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParcelReachTest {
    @Test void fourHandsApproachDifferentPartsOfTheLoaf() throws Exception {
        var dir=Path.of("src/main/resources/assets/wildercord");
        int count=0;
        float drift=0,head=0;
        for(String id:new String[]{"city_baker","city_baker_2","city_townsfolk","city_townsfolk_3"}){
            var path="animations/entity/folk/"+id+".animation.json";
            var geo=JsonParser.parseString(Files.readString(dir.resolve("models/entity/folk/"+id+".geo.json"))).getAsJsonObject();
            var acts=JsonParser.parseString(Files.readString(dir.resolve(path))).getAsJsonObject().getAsJsonObject("animations");
            var mesh=BedrockGeoRig.bake(geo,path,acts,false);
            var key="animation."+id+".";
            boolean giving=id.startsWith("city_baker");
            String idle=key+"idle",clip=key+(giving?"give":"take");
            for(float size:new float[]{.946F,1.012F})for(double reach:new double[]{.49,.57,.689}){
                for(int tick=0;tick<=96;tick++){
                    float t=tick/40F;
                    var before=mesh.socket("grip_right",idle,t,clip,t,1);
                    var changes=ParcelReach.fit(mesh,idle,t,clip,t,1,size,-.02,reach,1.143,giving);
                    if(tick==0 || tick==96)assertTrue(changes.isEmpty());
                    if(tick>=44 && tick<=50){
                        var brow=mesh.posedSocket("head",changes,idle,t,clip,t,1);
                        head=Math.max(head,Math.abs(brow.m32())*size/16);
                        for(int sign:new int[]{-1,1}){
                            var pose=mesh.posedSocket(sign==1?"grip_right":"grip_left",changes,idle,t,clip,t,1);
                            var wrist=pose.getTranslation(new Vector3f()).mul(size/16);
                            var expected=new Vector3f((float)(-.02+sign*(giving?.172:.091)),
                                1.143F-(giving?.062F:.112F),(float)(-reach+(giving?.153:.152)));
                            float error=wrist.distance(expected);
                            drift=Math.max(error,drift);
                            assertTrue(error<.058F,id+" "+size+" wrist "+wrist+" misses "+expected+" by "+error);
                            count++;
                        }
                    }
                    assertEquals(before,mesh.socket("grip_right",idle,t,clip,t,1));
                }
            }
        }
        assertEquals(336,count);
        System.out.println("PARCEL "+count+" wrist marks, worst miss "+drift+" head advance "+head);
        assertTrue(head<.149F,"head past waist "+head);
    }
}
