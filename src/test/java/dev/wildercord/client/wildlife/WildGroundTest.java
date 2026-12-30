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
                assertTrue(animal.at("snout").low<nose.low-2.67,
                    "listening="+nose.low+", digging="+animal.at("snout").low+" at "+i);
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

    @Test void aBoundRollsOverTheRearToesAndReturnsToThePrints() throws IOException {
        var hare=new Field(Subject.HARE);
        for(boolean young:new boolean[]{true,false}) {
            var state=new WildlifeRenderState();
            state.isBaby=young;
            for(int i=0;i<=48;i++){
                state.ageInTicks=i*4.59F;
                state.alert=0;
                state.xRot=(float)(40*sin(i*.25));
                state.yRot=(float)(59*cos(i*.21));
                state.walkAnimationSpeed=.49F;
                state.air=i/48F;
                for(int direction=-1;direction<=1;direction++) {
                    state.rise=direction;
                    grounded(hare,state,3);
                    if(direction<=0 && state.air<=.5) {
                        for(String foot:new String[]{"heel_left","heel_right"}){
                            Extent paw=hare.at(foot);
                            assertTrue(paw.low<.19,"landing "+state.air+" "+paw.low);
                            assertTrue(paw.front<.84 && paw.back>0);
                        }
                    }
                }
                state.air=0;
                state.alert=i/48F;
                grounded(hare,state,.015);
                if(i==48) {
                    for(String foot:new String[]{"paw_left","paw_right"})
                        assertTrue(hare.at(foot).low>1.7);
                    assertTrue(hare.at("ear_left").high>hare.at("head").high+3.71);
                }
            }
        }
    }

    @Test void headEarsAndBrushAnswerBothSidesWithoutUnplantingTheFox() throws IOException {
        var fox=new Field(Subject.FOX);
        var state=new WildlifeRenderState();
        state.ageInTicks=19;
        fox.draw(state);
        var muzzle=fox.at("jaw");
        var ear=fox.at("ear_left");
        state.bow=1;
        grounded(fox,state,.04);
        assertTrue(fox.at("jaw").low<muzzle.low-1.93);
        assertTrue(fox.at("ear_left").high<ear.high-.39);
        state.bow=0;
        state.watch=1;
        fox.draw(state);
        assertTrue(fox.at("jaw").front<muzzle.front-.91);
        state.bank=state.alert=1;
        fox.draw(state);
        var raised=fox.at("ear_left");
        var lowered=fox.at("ear_right");
        var brush=fox.at("brush");
        state.bank=state.alert=-1;
        fox.draw(state);
        assertTrue(raised.high>fox.at("ear_left").high+1);
        assertTrue(lowered.high<fox.at("ear_right").high-1);
        assertTrue(brush.left>fox.at("brush").left+1.47);
        for(boolean young:new boolean[]{false,true}) {
            state.isBaby=young;
            for(int i=0;i<=64;i++){
                state.ageInTicks=i*3.4F;
                state.sit=i/64F;
                state.walkAnimationPos=i*.68F;
                state.walkAnimationSpeed=.94F;
                state.alert=i%2==0?-1:1;
                state.bank=(float)cos(i*.47);
                state.bow=(float)max(0,sin(i*.12));
                state.xRot=(float)(43*sin(i*.17));
                state.yRot=(float)(61*cos(i*.71));
                grounded(fox,state,.04);
            }
        }
    }

    @Test void aBiteTouchesTheGrassThenClearsTheStride() throws IOException {
        var hart=new Field(Subject.STAG);
        for(boolean calf:new boolean[]{false,true}) {
            var state=new WildlifeRenderState();
            state.isBaby=calf;
            state.graze=1;
            int mouthOpen=0;
            double floor=Double.POSITIVE_INFINITY;
            for(int i=0;i<=71;i++) {
                state.ageInTicks=i*.93F;
                grounded(hart,state,.04);
                var nose=hart.at("head");
                assertTrue(nose.low>.24 && nose.low<1.35,"grazing "+nose.low);
                if(hart.bones.containsKey("tongue")) {
                    mouthOpen++;
                    floor=min(floor,hart.at("tongue").low);
                }
            }
            assertTrue(mouthOpen>=27 && mouthOpen<53);
            assertTrue(floor>.011 && floor<.59,"bite "+calf+" "+floor);
            state.walkAnimationSpeed=1;
            for(int i=0;i<=48;i++) {
                state.graze=1-i/48F;
                state.ageInTicks=i*1.71F;
                state.walkAnimationPos=i*.83F;
                state.xRot=(float)(43*sin(i*.51));
                state.yRot=(float)(65*cos(i*.34));
                state.shed=i>=39;
                grounded(hart,state,1.99);
                assertEquals(!state.shed,hart.bones.containsKey("horn_left"));
                assertTrue(hart.at("horn_right").high>hart.at("head").high+2.33);
                if(i>=6)assertFalse(hart.bones.containsKey("tongue"));
            }
        }
    }

    @Test void wingPairsOpenToShowTheMarkingsAndFoldInFlight() throws IOException {
        var moth=new Field(Subject.MOTH);
        for(float strength:new float[]{1,.47F,.1F}) {
            var state=new WildlifeRenderState();
            state.flapStrength=strength;
            double wide=0,narrow=Double.POSITIVE_INFINITY;
            for(int i=0;i<=64;i++) {
                state.ageInTicks=i*1.27F;
                state.flapPhase=(float)(i*PI/32);
                state.yRot=(float)(65*sin(i*.34));
                moth.draw(state);
                for(String pair:new String[]{"fore","hind"}) {
                    var a=moth.at(pair+"_left");
                    var b=moth.at(pair+"_right");
                    assertEquals(a.low,b.low,.002);
                    assertEquals(a.high,b.high,.002);
                    assertEquals(a.right,-b.left,.002);
                    assertTrue(a.left>0 && b.right<0);
                }
                double span=moth.at("fore_left").right-moth.at("fore_right").left;
                if(abs(WildMotion.foreAngle(state.flapPhase,strength))<.36){
                    assertTrue(span>15.9,"wing breadth "+span);
                    assertTrue(moth.at("hind_left").back>moth.at("abdomen").back+2.97);
                }
                wide=max(wide,span);
                narrow=min(narrow,span);
            }
            assertTrue(wide-narrow>(strength==1?7.31:.41));
            if(strength==1)assertTrue(wide>17.21 && narrow<9.33);
        }
    }
}
