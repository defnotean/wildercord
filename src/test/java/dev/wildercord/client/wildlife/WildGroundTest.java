package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.client.trials.FieldFixture;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.client.wildlife.WildFigure.Subject;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

/** Measure the posed cut surfaces, including young and concealed variants. */
final class WildGroundTest {
    @BeforeAll static void startup(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    static final class Extent {
        float low=Float.POSITIVE_INFINITY,high=Float.NEGATIVE_INFINITY;
        float front=Float.POSITIVE_INFINITY,back=Float.NEGATIVE_INFINITY;
        float left=Float.POSITIVE_INFINITY,right=Float.NEGATIVE_INFINITY;
        void observe(float x,float y,float z) {
            low=min(low,y);
            high=max(high,y);
            front=min(front,z);
            back=max(back,z);
            left=min(left,x);
            right=max(right,x);
        }
    }

    static final class Field implements VertexConsumer {
        final Subject species;
        final BedrockGeoRig mesh;
        final Map<String,Extent> bones=new LinkedHashMap<>();
        Extent part;
        Field(Subject species) throws IOException {
            this.species=species;
            mesh=FieldFixture.bake(species.name);
        }
        void draw(WildlifeRenderState state) {
            var motion=new WildMotion(species,state);
            bones.clear();
            mesh.shape((name,stack)->{
                if(!motion.test(name,stack))return false;
                part=new Extent();
                bones.put(name,part);
                return true;
            },new PoseStack().last(),this,0,0,-1);
        }
        Extent at(String name) {
            var region=bones.get(name);
            assertNotNull(region,name);
            assertTrue(Float.isFinite(region.low),name);
            return region;
        }
        @Override public VertexConsumer addVertex(float x,float y,float z){part.observe(x,y,z);return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setColor(int color){return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    private static void grounded(Field model,WildlifeRenderState state,double limit) {
        model.draw(state);
        double lowest=Double.POSITIVE_INFINITY;
        String name="";
        for(var b:model.bones.entrySet()){
            double y=b.getValue().low;
            if(y<lowest) {
                name=b.getKey();
                lowest=y;
            }
        }
        assertTrue(lowest>.001 && lowest<limit,
            model.species+" "+name+" floor at "+lowest+", hide="+state.hide+", t="+state.ageInTicks);
    }

    @Test void searchingHedgehogReachesWithTheChosenPawAndReturnsToTheCurl() throws IOException {
        var animal=new Field(Subject.HEDGE);
        for(boolean right:new boolean[]{true,false}) {
            var state=new WildlifeRenderState();
            state.reachRight=right;
            String paw=right?"fore_right":"fore_left";
            String planted=right?"fore_left":"fore_right";
            for(int i=0;i<=30;i++) {
                state.ageInTicks=i+14;
                state.xRot=43*(float)sin(i*.61);
                state.yRot=57*(float)cos(i*.81);
                state.watch=1;
                state.bow=-.24F;
                state.alert=.35F;
                state.dig=0;
                grounded(animal,state,.04);
                var held=animal.at(paw);
                var nose=animal.at("snout");
                state.bow=.49F;
                state.alert=-.15F;
                state.dig=1;
                grounded(animal,state,.04);
                assertTrue(animal.at(paw).low>held.low+.54);
                assertTrue(animal.at(paw).front<held.front-.91);
                assertTrue(animal.at("snout").low<nose.low-2.67);
                for(var key:new String[]{planted,"hind_left","hind_right"})
                    assertEquals(.035F,animal.at(key).low,.003);
                assertTrue((right?1:-1)*(animal.at("body").left+animal.at("body").right)<0);
            }
            state.yRot=state.xRot=0;
            state.hide=.55F;
            state.ageInTicks=24;
            grounded(animal,state,.1);
            assertTrue(animal.at("snout").front<animal.at("mantle").front-2.1);
            assertTrue(animal.at("eye_left").front<animal.at("mantle").front-.41);
            assertEquals(animal.at(planted).low,animal.at(paw).low,.001);
            state.hide=1;
            grounded(animal,state,.1);
            assertFalse(animal.bones.containsKey(paw));
            assertFalse(animal.bones.containsKey(planted));
            assertTrue(animal.at("ruff").front<animal.at("snout").front-2.1);
            assertTrue(animal.at("rump").back>animal.at("body").back);
        }
    }

    @Test void foldAndRiseWithoutLiftingAllFourFeet() throws IOException {
        for(Subject species:new Subject[]{Subject.HEDGE,Subject.MOSS}) {
            var animal=new Field(species);
            var state=new WildlifeRenderState();
            for(boolean young:new boolean[]{true,false}) {
                state.isBaby=young;
                for(int i=0;i<=96;i++) {
                    state.hide=i/96F;
                    state.sneeze=(i%13)/13F;
                    state.ageInTicks=i*5.73F;
                    state.walkAnimationPos=i*.69F;
                    state.walkAnimationSpeed=.81F;
                    state.xRot=43*(float)cos(i*.32);
                    state.yRot=65*(float)sin(i*.23);
                    grounded(animal,state,.18);
                    if(species==Subject.MOSS && i==96) {
                        assertFalse(animal.bones.containsKey("jaw"));
                        assertFalse(animal.bones.containsKey("fore_left"));
                        assertTrue(animal.at("shell").low<.1F);
                    }
                }
            }
        }
    }
}
