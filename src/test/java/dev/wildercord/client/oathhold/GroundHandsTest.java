package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.StreetChorus;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.GroundDance.*;
import static org.junit.jupiter.api.Assertions.*;

class GroundHandsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    static final long START=6_210_367_917L;
    private static ChorusHands frame(int id,int mode,int ink,double age){
        var role=StreetChorus.get(id);
        var base=ChorusHands.at(role,START+age,id==JUNE?90:-90,.967F,-1,true,.413*age,.29,false);
        long stamp=START<<6|ink<<3|mode;
        return GroundHands.dress(base,stamp,null,ink&3);
    }
    @Test void onlyJuneAndWillowOnTheirOwnTime(){
        for(var f:StreetChorus.ALL){
            var base=ChorusHands.at(f,113,75,1,23,true,0,0,false);
            assertSame(base,GroundHands.dress(base,0,null,2));
            var posed=GroundHands.dress(base,107<<6|TALK,null,2);
            assertEquals(actor(f),posed.dance()!=null);
            if(!actor(f))assertSame(base,posed);
        }
    }
    private static Vector3f actual(ChorusHands h,int side,float shoulder){
        var pose=FencerFit.civic(h.joints(),shoulder,1.78F);
        var key=side==1?"right":"left";
        var spine=h.joints().get("body");
        var arm=new Quaternionf(spine).mul(pose.angles().get("arm_"+key));
        var fore=new Quaternionf(arm).mul(pose.angles().get("fore_"+key));
        var shift=pose.shifts().getOrDefault("arm_"+key,new Vector3f());
        return new Vector3f(shoulder*side,9.26F,.12F).add(shift).rotate(spine)
            .add(0,14.18F+h.lift(),0)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(arm))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(fore));
    }
    private static class Count implements VertexConsumer {
        int vertices;
        float floor=6;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite standard");
            assertTrue(y>-.018 && y<5.8,()->"height "+y);
            floor=Math.min(floor,y);
            vertices++;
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

    @Test void theShaftNeverFollowsTheFreeHand(){
        var held=frame(JUNE,PRACTISE,MARK,86);
        var release=frame(JUNE,BREAK,UNSURE,86);
        for(var h:new ChorusHands[]{held,release}){
            assertEquals(h.dance().grip(h,1,h.a()),h.hand(1));
            var left=h.dance().grip(h,-1,h.a());
            if(h==held)assertEquals(left,h.hand(-1));
            else assertTrue(left.distance(h.hand(-1))>2);
        }
    }
    @Test void theSilkStopsDraggingWhenWillowSetsThePace(){
        var count=new Count();
        var pen=new FairPaint(new PoseStack().last(),count,true);
        var shy=frame(WILLOW,BREAK,UNSURE,74);
        assertEquals(Speech.Mouth.CLOSED,shy.dance().face().mouth());
        shy.draw(pen,2,15728880);
        assertTrue(count.floor<.03,()->"ground end "+count.floor);
        count.floor=6;
        var steady=frame(WILLOW,LEAD,MARK,74);
        steady.draw(pen,2,15728880);
        assertTrue(count.floor>.1,()->"free end "+count.floor);
        assertTrue(shy.dance().worry()>steady.dance().worry());
        assertTrue(shy.dance().proud()<steady.dance().proud());
    }
    @Test void wristBoneKeepsEveryPropAcrossTheExchange(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        for(int id:new int[]{JUNE,WILLOW})for(int mode=WALK;mode<=REST;mode++)
            for(int colour=PLAIN;colour<=UNSURE;colour++)for(int tick=0;tick<LENGTH;tick+=3){
                var h=frame(id,mode,colour,tick+.125);
                for(var q:h.joints().values())assertTrue(q.isFinite());
                for(int s:new int[]{-1,1}){
                    var wrist=actual(h,s,id==JUNE?4.69F:4.11F);
                    assertTrue(wrist.distance(h.hand(s))<.005,()->"floating prop "+wrist+" vs "+h.hand(s));
                }
                if(tick%51==0){
                    ink.vertices=0;
                    h.draw(d,colour%2+1,15728880);
                    assertEquals(at,d.pos(.3,.2,.1));
                    assertEquals(0,ink.vertices%4);
                    assertTrue(ink.vertices>500 && ink.vertices<24000,"cost "+ink.vertices);
                }
            }
    }
}
