package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.Mummer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarigoldHandsTest {
    private static final Mummer TYNE=Mummer.of(-1,5),NASH=Mummer.of(-1,6);
    private static final class Face implements VertexConsumer {
        int count,tint;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            assertTrue(Float.isFinite(x+y+z));count++;return this;
        }
        @Override public VertexConsumer setColor(int n){tint=31*tint+n;return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return setColor(r*65536+g*256+b);}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    @Test void neighboursMoveTheirOwnRibsToTransferTheWeight(){
        for(int i=0;i<Mummer.CYCLE;i+=7){
            for(var role:new Mummer[]{TYNE,NASH}){
                float yaw=role.step(i).yaw();
                var low=MasquePose.at(role,i,yaw,.97F);
                var up=MasquePose.at(role,i,yaw,.97F,1,46,null,MasquePose.weight(role,"tyne/weight",1));
                var test=MasquePose.at(role,i,yaw,.97F,2,-41,null,MasquePose.weight(role,"nash/bite",1));
                assertEquals(role==NASH?.32:-.32,up.top().y-low.top().y,.001);
                assertEquals(role==NASH?-.2912:.2912,test.top().y-low.top().y,.001);
                for(var j:up.joints().values())assertEquals(1,j.lengthSquared(),.001);
                for(var j:test.joints().values())assertEquals(1,j.lengthSquared(),.001);
                assertNotEquals(up.joints().get("head"),test.joints().get("head"));
            }
        }
        assertEquals(0,MasquePose.weight(Mummer.of(1,5),"tyne/weight",1));
    }

    @Test void poleLeavesRoomForLipsAndAdjacentRibsStaySeparate(){
        for(int s:new int[]{1,-1})for(int t=0;t<Mummer.CYCLE;t++){
            org.joml.Vector3f prior=null;
            for(int i=0;i<Mummer.SIZE;i++){
                var role=Mummer.of(s,i);
                var step=role.step(t);
                var pose=MasquePose.at(role,t,step.yaw(),1);
                double atMouth=(27.02-20.4-pose.bob())*pose.lead();
                assertTrue(atMouth>1.37);
                var tip=pose.top().add((float)(role.home().lx()+step.x()),0,(float)step.z());
                if(prior!=null)assertTrue(tip.distance(prior)>2.5 && tip.distance(prior)<6.3);
                prior=tip;
            }
        }
    }

    @Test void clearEyesAndReachableWristsThroughAFullTurn(){
        // Project the inside of the pole against the eye at the actual
        // lamp-face pivot. A simple offset from the belly misses occlusion
        // when the shoulders roll under a high rib.
        for(int t=0;t<Mummer.CYCLE;t++)for(var actor:new Mummer[]{TYNE,NASH,Mummer.of(-1,7),Mummer.of(-1,8)})
        for(float load:new float[]{-1,0,1})for(float stride:new float[]{0,1}){
            var p=MasquePose.at(actor,t,180,.922F,2,0,null,load,stride,1-stride);
            var joints=p.joints();
            var spine=joints.get("body");
            var neck=new Vector3f(0,11.01F,0).rotate(spine).add(0,14.18F+p.lift(),0);
            var eye=new Vector3f(1.955F,3.28F,-3.72F)
                .rotate(new Quaternionf(spine).mul(joints.get("head"))).add(neck);
            var top=p.top().mul(16/p.size());
            double pole=top.x+(eye.y-top.y)*p.lead();
            double depth=top.z+(eye.y-top.y)*p.pitch()-eye.z;
            assertTrue(pole-eye.x-.45*Math.abs(depth)>.66,"pole across eye");
            // Follow each rendered sleeve using both extremes of the city
            // wardrobe, including the broadest back and narrowest shoulders.
            for(float width:new float[]{3.61F,6.78F}){
                var fit=FencerFit.civic(joints,width,2.07F);
                for(int side:new int[]{-1,1}){
                    String arm=side<0?"arm_left":"arm_right",fore=side<0?"fore_left":"fore_right";
                    assertFalse(fit.shifts().containsKey(arm),"detached shoulder");
                    var upper=new Quaternionf(spine).mul(fit.angles().get(arm));
                    var lower=new Quaternionf(upper).mul(fit.angles().get(fore));
                    var wrist=FencerFit.shoulder(spine,p.lift(),side,width)
                        .add(new Vector3f(0,-5.03F,-.12F).rotate(upper))
                        .add(new Vector3f(0,-4.85F,-.24F).rotate(lower));
                    assertEquals(.782*side,wrist.x-top.x-(wrist.y-top.y)*p.lead(),.005);
                    assertEquals(.281,wrist.z-top.z-(wrist.y-top.y)*p.pitch(),.005);
                }
            }
        }
    }

    @Test void theRaisedMaskFollowsTheVisitorsBearingWhenTheFeetStop(){
        assertEquals(167,MasquePose.greeting(167,-179,0,0),.001);
        assertEquals(167,MasquePose.greeting(167,-179,1,1),.001);
        assertEquals(174,MasquePose.greeting(167,-179,.5F,0),.001);
        assertEquals(181,MasquePose.greeting(167,-179,1,0),.001);
        assertEquals(-166,MasquePose.greeting(-123,-166,1,0),.001);
        assertEquals(-148,MasquePose.greeting(-123,-173,1,.5F),.001);
    }
    @Test void bothFeetSettleWhileSpeakingWithAVisitor(){
        var still=MasquePose.at(TYNE,0,180,1,0,0,null,0,0).joints();
        for(int t=0;t<Mummer.CYCLE;t+=5){
            var p=MasquePose.at(TYNE,t,180,1,0,0,null,0,0).joints();
            for(String joint:new String[]{"leg_left","leg_right","shin_left","shin_right"})
                assertEquals(still.get(joint),p.get(joint));
        }
    }

    @Test void eachBindingAndEachMouthDrawsOnTheCorrectPivot(){
        var v=new Face();
        var d=new FairPaint(new PoseStack().last(),v,true);
        var origin=d.pos(1,2,3);
        var colors=new java.util.HashSet<Integer>();
        for(int braid=0;braid<4;braid++){
            v.tint=0;v.count=0;
            var pose=MasquePose.at(TYNE,165,45,.98F,braid,22,null,0);
            pose.trim(d,true);
            assertEquals(0,v.count%4);
            assertEquals(origin,d.pos(1,2,3));
            colors.add(v.tint);
        }
        assertEquals(4,colors.size());
        for(var role:new Mummer[]{TYNE,NASH}){
            int closed=0;
            for(boolean open:new boolean[]{false,true}){
                var phone=open?new Speech.Mouth(.94F,.85F,.53F,.91F,.77F):Speech.Mouth.CLOSED;
                var voice=new SpeakingPose(phone,SpeakingPose.Action.LEAN,1,.3,.1,.2,.1,.1,.05,.3,.2,.1,.2,.3,.1,.1);
                var pose=MasquePose.at(role,83,-39,.95F,1,0,voice,.37);
                v.count=0;
                pose.features(d,pose.joints(),0x702,true,true);
                assertEquals(0,v.count%4);
                if(!open)closed=v.count;
                else assertTrue(v.count>closed);
                assertEquals(origin,d.pos(1,2,3));
            }
        }
    }
}
