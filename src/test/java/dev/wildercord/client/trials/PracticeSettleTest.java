package dev.wildercord.client.trials;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.PracticeBreak;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SwordMesh;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeSettleTest {
    private static final class Points implements VertexConsumer {
        private float[] points=new float[4096];
        private int size;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite body");
            if(size+3>points.length)points=Arrays.copyOf(points,points.length*2);
            points[size++]=x;
            points[size++]=y;
            points[size++]=z;
            return this;
        }
        @Override public VertexConsumer setColor(int n){return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    @Test void aPausedReturnIsStableAndLeavesTheNextWatchPoseAlone() throws Exception {
        var dir=Path.of("src/main/resources/assets/wildercord");
        int compared=0;
        for(int seat=12;seat<=15;seat++)for(boolean distant:new boolean[]{false,true}){
            var person=SectCast.at(seat);
            String id=person.rig();
            String asset="animations/entity/folk/"+id+".animation.json";
            var geo=JsonParser.parseString(Files.readString(dir.resolve("models/entity/folk/"+id+".geo.json"))).getAsJsonObject();
            var acts=JsonParser.parseString(Files.readString(dir.resolve(asset))).getAsJsonObject().getAsJsonObject("animations");
            var mesh=BedrockGeoRig.bake(geo,asset,acts,distant);
            String clip="animation."+id+".watch";
            assertTrue(acts.has(clip),clip);
            var pass=new FencingPass(0,seat&~1,16|42<<7|82<<14);
            var sword=SwordMesh.practice(0,2+(seat&1));
            var last=FighterRig.pose(pass.sample(18.5F),seat==pass.leader(),person.height,sword,true);
            var checked=PracticeBreak.check(last,sword,4).joints();
            var stack=new PoseStack();
            var first=new Points();
            var next=new Points();
            float time=2.07F;
            var clean=mesh.socket("hand_right",clip,time,null,0,0);
            for(float t=4.5F;t<PracticeBreak.END;t+=.5F){
                float blend=PracticeBreak.settle(t);
                first.size=0;
                mesh.settleSchool(checked,clip,time,blend,stack.last(),first,0,0,(f,n,s)->{});
                assertTrue(first.size>0);
                for(int redraw=0;redraw<3;redraw++){
                    next.size=0;
                    mesh.settleSchool(checked,clip,time,blend,stack.last(),next,0,0,(f,n,s)->{});
                    assertEquals(first.size,next.size);
                    int difference=Arrays.mismatch(first.points,0,first.size,next.points,0,next.size);
                    assertEquals(-1,difference,id+" drifted on redraw "+redraw+" at "+t);
                    compared+=first.size/3;
                }
                assertEquals(clean,mesh.socket("hand_right",clip,time,null,0,0),id+" leaked into watch");
            }
        }
        System.out.println("CHECKED "+compared+" paused school vertices");
    }
}
