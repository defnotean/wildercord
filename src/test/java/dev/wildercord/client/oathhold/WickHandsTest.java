package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.DockHand;
import dev.wildercord.world.sites.oathhold.SecondWick;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SecondWick.*;
import static org.junit.jupiter.api.Assertions.*;

class WickHandsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    static final long START=6_210_367_917L;
    private static LampHands frame(int id,int cut,int kind,double age){
        var f=DockHand.get(id);
        var size=CityDress.height(f.post().archetype(),cut<<10);
        var cue=WickHands.frame(START<<6 | kind,START+age);
        return LampHands.at(f,START+age,id==2?-90:90,size,false,0,0,false,cue)
            .wearing(StreetFace.quay(f,cut,START+age));
    }
    @Test void noOtherWorkerOrPortraitLosesTheirTools(){
        for(var f:DockHand.ALL){
            assertEquals(SecondWick.actor(f),WickHands.active(frame(f.id(),0,SPEAK,1)));
            assertFalse(WickHands.active(frame(f.id(),0,0,1)));
            assertFalse(WickHands.active(LampHands.portrait(f,12,0,1)));
        }
        assertFalse(WickHands.active(frame(2,0,GIVE,-.125)));
        assertFalse(WickHands.active(frame(2,0,GIVE,42)));
        assertEquals(RIP,frame(2,0,GIVE|RECEIVED|RIP,42).settlement());
        assertEquals(STITCHED,frame(2,0,REACH|STITCHED,81).settlement());
    }
    @Test void onlyTheReceiptMovesTheBobbin(){
        for(double n:new double[]{1,17,21,23,25,41}){
            assertTrue(WickHands.carries(frame(2,0,GIVE,n).settlement()));
            assertFalse(WickHands.carries(frame(3,0,TAKE,n).settlement()));
            assertFalse(WickHands.carries(frame(2,0,GIVE|RECEIVED,n).settlement()));
            assertTrue(WickHands.carries(frame(3,0,TAKE|RECEIVED,n).settlement()));
        }
        assertFalse(WickHands.carries(frame(3,0,TAKE|RECEIVED,42).settlement()));
    }
    private static Vector3f actual(LampHands h,int side,float shoulder){
        var pose=FencerFit.civic(h.joints(),shoulder,1.78F);
        var key=side==1?"right":"left";
        var spine=h.spine();
        var arm=new Quaternionf(spine).mul(pose.angles().get("arm_"+key));
        var fore=new Quaternionf(arm).mul(pose.angles().get("fore_"+key));
        var shift=pose.shifts().getOrDefault("arm_"+key,new Vector3f());
        return new Vector3f(shoulder*side,9.26F,.12F).add(shift).rotate(spine)
            .add(0,14.18F+h.lift(),0)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(arm))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(fore));
    }
    static Vector3f centre(LampHands h,int side,float shoulder){
        var at=actual(h,side,shoulder);
        assertTrue(at.distance(h.hand(side))<.005,()->"floating prop "+at+" vs "+h.hand(side));
        at.mul(h.size());
        return new Vector3f(side==1?-at.z+.89F:16+at.z-.89F,at.y,side*at.x);
    }
    @Test void eachCoatAndHeightReachesAcrossOneBlockWithoutChangingTheThread(){
        for(float shoulder:new float[]{6.19F,4.53F,4.81F,4.61F})for(int a=0;a<8;a++)for(int b=0;b<8;b++){
            for(double t:new double[]{20.75,21,22,23}){
                var give=centre(frame(2,a,GIVE,t),1,shoulder);
                var take=centre(frame(3,b,TAKE,t),-1,4.11F);
                assertTrue(give.distance(take)<.02,()->give+" missed "+take);
            }
        }
    }
    @Test void trimmerReachesTheLoadedLanternAtTheFlash(){
        for(int cut=0;cut<8;cut++){
            var h=frame(3,cut,RAISE,23);
            var tip=WickHands.tip(h,actual(h,-1,4.11F)).mul(h.size()/16);
            assertTrue(tip.distance(0,4.24F,-1)<.002);
            var lowered=frame(3,cut,RAISE,52);
            assertTrue(WickHands.tip(lowered,lowered.hand(-1)).y*lowered.size()/16<2.2);
        }
    }
    private static class Count implements VertexConsumer {
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite pier detail");
            assertTrue(y>-.1 && y<4.5);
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
    @Test void allTimedActionsKeepStableWristsAndRestoreTheirDrawingTransform(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        for(int mode:new int[]{GIVE,TAKE,RAISE,PULL|RIP,SEW,REACH|STITCHED,SPEAK}){
            boolean diver=action(mode)==GIVE || action(mode)==PULL || action(mode)==REACH;
            for(int cut=0;cut<8;cut++)for(int tick=0;tick<81;tick++){
                var h=frame(diver?2:3,cut,mode,tick+.125);
                if(!WickHands.active(h))break;
                for(var q:h.joints().values())assertTrue(q.isFinite());
                for(int s:new int[]{-1,1}){
                    var shoulder=h.spine().transform(new Vector3f(s*6.25F,9.85F,.12F)).add(0,11.4F+h.lift(),0);
                    float reach=h.hand(s).distance(shoulder);
                    assertTrue(reach>1.47 && reach<8.7);
                }
                if(tick%11==0){
                    ink.vertices=0;
                    h.draw(d,cut%2+1,15728880);
                    assertEquals(at,d.pos(.3,.2,.1));
                    assertTrue(ink.vertices>900 && ink.vertices<12000);
                }
            }
        }
    }
}
