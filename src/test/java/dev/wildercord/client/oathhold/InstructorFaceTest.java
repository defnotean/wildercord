package dev.wildercord.client.oathhold;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.folk.Speech.Mouth;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InstructorFaceTest {
    private static final int EYE=0xffe4c3,LIP=0x852936,OPEN=0x400e20,TEETH=0xffedcb,TONGUE=0xc25a54;

    /** Observe actual emitted corners. Different light values on each
     * side allow the front face of each moving part to be identified. */
    private static final class Marks implements VertexConsumer {
        final HashMap<Integer,List<Vector3f>> colour=new HashMap<>();
        Vector3f vertex;
        List<Vector3f> points(int rgb){return colour.getOrDefault(rgb,List.of());}
        @Override public VertexConsumer addVertex(float x,float y,float z){
            vertex=new Vector3f(x,y,z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){
            colour.computeIfAbsent(n&0xffffff,ignored->new ArrayList<>()).add(vertex);
            return this;
        }
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return setColor((r<<16)|(g<<8)|b);}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    private static Marks draw(Mouth shape,double tick,int detail){
        var ink=new Marks();
        var paint=new FairPaint(new PoseStack().last(),ink,true);
        paint.faceLight(true);
        var before=paint.pos(1,2,3);
        new StreetFace(0,1,shape,0,0,0,0,0,0,0,0).pupil(paint,16,tick,detail);
        assertEquals(before,paint.pos(1,2,3));
        return ink;
    }

    private static Vector3f read(JsonObject obj,String field){
        var p=obj.getAsJsonArray(field);
        return new Vector3f(p.get(0).getAsFloat(),p.get(1).getAsFloat(),p.get(2).getAsFloat());
    }

    /** Inspect the shipped mesh, not the generator's working constants.
     * The visible whites are the widest pieces of the eye assembly. */
    private static List<Vector3f> landmarks(String bone)throws IOException {
        String resource="/assets/wildercord/models/entity/folk/instructor.geo.json";
        try(var stream=InstructorFaceTest.class.getResourceAsStream(resource)){
            assertNotNull(stream);
            var geometry=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var pivot=new Vector3f();
            var centres=new ArrayList<Vector3f>();
            for(var item:geometry.getAsJsonArray("bones")){
                var part=item.getAsJsonObject();
                String key=part.get("name").getAsString();
                if("head".equals(key))pivot.set(read(part,"pivot"));
                if(!bone.equals(key))continue;
                float width=0;
                for(var piece:part.getAsJsonArray("cubes")){
                    var cube=piece.getAsJsonObject();
                    var size=read(cube,"size");
                    if(size.x<width-.001F)continue;
                    if(size.x>width+.001F)centres.clear();
                    width=size.x;
                    centres.add(read(cube,"origin").add(size.mul(.5F)));
                }
            }
            for(var p:centres)p.sub(pivot);
            return centres;
        }
    }

    private static Vector3f mean(List<Vector3f> corners){
        assertFalse(corners.isEmpty());
        var out=new Vector3f();
        for(var p:corners)out.add(p);
        return out.div(corners.size());
    }

    @Test void eyesRegisterWithTheQuietFaceAndBothLidsClose()throws IOException {
        var whites=landmarks("still_eyes");
        assertEquals(2,whites.size());
        for(int detail:new int[]{1,2}){
            var open=draw(Mouth.CLOSED,12,detail);
            for(var eye:whites){
                var animated=mean(open.points(EYE).stream().filter(p->eye.x*p.x>0).toList());
                assertEquals(eye.x,animated.x,.008);
                assertEquals(eye.y,animated.y,.008);
                assertTrue(eye.z>animated.z && eye.z-animated.z<.15);
            }
            assertTrue(draw(Mouth.CLOSED,25,detail).points(EYE).isEmpty());
        }
    }

    @Test void jawStaysUnderTheEyesAndLipsMeetBetweenSounds()throws IOException {
        var rest=landmarks("mouth").getFirst();
        var quiet=draw(Mouth.CLOSED,12,2);
        var closed=mean(quiet.points(LIP));
        assertEquals(rest.x,closed.x,.09);
        assertEquals(rest.y,closed.y,.09);
        // The moving whiskers and the lips sit ahead of the static chin.
        assertTrue(rest.z-closed.z>.45 && rest.z-closed.z<.86);
        assertTrue(quiet.points(OPEN).isEmpty());
        var speaking=draw(new Mouth(.9F,.84F,0,.3F,.61F),12,2);
        var inside=mean(speaking.points(OPEN));
        assertEquals(closed.x,inside.x,.04);
        assertTrue(inside.y<closed.y && inside.y>closed.y-.4);
        assertFalse(speaking.points(TEETH).isEmpty());
        assertFalse(speaking.points(TONGUE).isEmpty());
        var rounded=draw(new Mouth(.62F,.43F,.9F,0,0),12,2);
        assertTrue(mean(rounded.points(OPEN)).z<inside.z-.15);
        var press=draw(new Mouth(0,.55F,.07F,0,0),12,2);
        assertTrue(press.points(OPEN).isEmpty());
        assertEquals(closed.y,mean(press.points(LIP)).y,.002);
    }
}
