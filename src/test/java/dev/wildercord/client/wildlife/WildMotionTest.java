package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class WildMotionTest {
    @BeforeAll static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void loadedHoovesDoNotFloatAndEachPairFoldsTheOtherWay() {
        for(int i=0;i<=24;i++) for(boolean rear:new boolean[]{true,false}) {
            double span=4.8*cos(i*PI/12);
            double raised=max(0,3.5*sin(i*PI/12));
            var leg=WildMotion.Leg.solve(rear,span,raised,.4,0);
            double k=rear?7.48:7.06,hip=rear?14.29:13.34,offset=rear?1.13:-1.13;
            double a=leg.thigh(),b=a+leg.knee();
            double y=hip+leg.lift()-(hip-k)*cos(a)-offset*sin(a)-(k-1.77)*cos(b)+offset*sin(b);
            double z=-(hip-k)*sin(a)+offset*cos(a)-(k-1.77)*sin(b)-offset*cos(b);
            assertEquals(raised+1.77,y,1e-6);
            assertEquals(span,z,1e-6);
            assertEquals(0,b+leg.foot(),1e-6);
        }
    }

    @Test void shedAntlerAndBabyScaleAreLocalToOneStag() {
        var state=new WildlifeRenderState();
        state.shed=true;
        state.isBaby=true;
        var calf=new WildMotion(WildFigure.Subject.STAG,state);
        state.shed=false;
        state.isBaby=false;
        var adult=new WildMotion(WildFigure.Subject.STAG,state);
        var leg=new PoseStack();
        assertFalse(calf.test("horn_left",leg));
        assertTrue(adult.test("horn_left",leg));
        assertEquals(1,leg.last().pose().m00(),.01);
        assertTrue(calf.test("horn_right",leg));
        assertEquals(.48,leg.last().pose().m00(),.01);
    }

    @Test void dippingTheNeckReachesGrassWithoutBuryingTheNose() {
        var state=new WildlifeRenderState();
        for(boolean baby:new boolean[]{false,true}) {
            state.isBaby=baby;
            state.graze=1;
            var nibble=new WildMotion(WildFigure.Subject.STAG,state);
            var frame=new PoseStack();
            frame.translate(0,14.34,0);
            nibble.test("body",frame);
            frame.translate(0,16.23-14.34,-6.19);
            nibble.test("neck",frame);
            frame.translate(0,23.79-16.23,-10.13+6.19);
            nibble.test("head",frame);
            var nose=frame.last().pose().transformPosition(0,23.28F-23.79F,-19.19F+10.13F,new org.joml.Vector3f());
            assertTrue(nose.y()>=0 && nose.y()<2,"grazing height "+nose.y());
        }
    }

    @Test void quillsCarryOnlyTheirOwnPlantEvenAfterTucking() {
        var state=new WildlifeRenderState();
        for(int i=0;i<4;i++) for(boolean young:new boolean[]{false,true}){
            state.variant=i;
            state.isBaby=young;
            state.hide=1;
            var animal=new WildMotion(WildFigure.Subject.HEDGE,state);
            for(int j=0;j<3;j++)
                assertEquals(i==j&&!young,animal.test("trinket_"+j,new PoseStack()));
            assertFalse(animal.test("fore_right",new PoseStack()));
        }
        state.hide=.55F;
        assertTrue(new WildMotion(WildFigure.Subject.HEDGE,state).test("fore_right",new PoseStack()));
    }

    @Test void earsRiseBeforeTheBoundAndFoldBackInMidair() {
        var state=new WildlifeRenderState();
        state.alert=1;
        var attentive=new WildMotion(WildFigure.Subject.HARE,state);
        state.air=1;
        var running=new WildMotion(WildFigure.Subject.HARE,state);
        PoseStack one=new PoseStack(),two=new PoseStack();
        attentive.test("ear_left",one);
        running.test("ear_left",two);
        var point=new org.joml.Vector3f();
        float upright=one.last().pose().transformPosition(2,3,8,point).y;
        float swept=two.last().pose().transformPosition(2,3,8,point).y;
        assertTrue(upright>swept+2);
    }

    @Test void trailingWingsLagAndRiseWithTheBeatInsteadOfMirroringTheSameFrame() {
        var state=new WildlifeRenderState();
        state.flapPhase=0;
        state.flapStrength=1;
        var moth=new WildMotion(WildFigure.Subject.MOTH,state);
        PoseStack fore=new PoseStack(),hind=new PoseStack(),other=new PoseStack();
        moth.test("fore_left",fore);
        moth.test("hind_left",hind);
        moth.test("fore_right",other);
        assertTrue(fore.last().pose().m01()>0 && hind.last().pose().m01()<0);
        assertEquals(-fore.last().pose().m01(),other.last().pose().m01(),1e-6);
    }

    @Test void stretchingAndSittingKeepTheFoxsRearToesLevel() {
        for(int i=0;i<=8;i++) {
            var state=new WildlifeRenderState();
            state.sit=i*.125F;
            var fox=new WildMotion(WildFigure.Subject.FOX,state);
            var frame=new PoseStack();
            frame.translate(1.51,5.87,3.66);
            fox.test("rear_left",frame);
            frame.translate(0,-5,0);
            fox.test("heel_left",frame);
            assertEquals(.87,frame.last().pose().m31(),1e-4);
            assertEquals(1,frame.last().pose().m11(),1e-4);
        }
    }

    @Test void livingBlockGardensFollowWalkingAndRetractingShell() {
        var state=new WildlifeRenderState();
        for(int k=0;k<=16;k++) {
            state.hide=k/16F;
            state.walkAnimationPos=k*.78F;
            state.walkAnimationSpeed=.74F;
            state.ageInTicks=k*11.7F;
            var pose=new WildMotion(WildFigure.Subject.MOSS,state);
            var plant=new PoseStack();
            WildMotion.crown(plant,state);
            var shell=new PoseStack();
            WildFigure.frame(shell);
            shell.translate(0,11,0);
            assertTrue(pose.test("shell",shell));
            shell.translate(0,6.03,0);
            for(int i=0;i<3;i++){
                assertEquals(shell.last().pose().get(3,i),plant.last().pose().get(3,i),1e-6);
            }
            if(k==12) {
                var fore=new PoseStack();
                pose.test("fore_left",fore);
                assertTrue(fore.last().pose().m30()<0);
                assertTrue(fore.last().pose().m32()>0);
            }
            if(k==16) {
                assertFalse(pose.test("neck",new PoseStack()));
                assertFalse(pose.test("fore_right",new PoseStack()));
            }
        }
        state.isBaby=true;
        var young=new WildMotion(WildFigure.Subject.MOSS,state);
        assertFalse(young.test("moss",new PoseStack()));
    }

    @Test void onlyAdultSwampGardensCarrySculptedOrchids() {
        for(var garden:dev.wildercord.wildlife.WildlifeRules.Garden.values()){
            for(boolean baby:new boolean[]{false,true}){
                var state=new WildlifeRenderState();
                state.isBaby=baby;
                state.variant=garden.ordinal();
                state.walkAnimationSpeed=.87f;
                state.walkAnimationPos=2.18f;
                var pose=new WildMotion(WildFigure.Subject.MOSS,state);
                boolean open=!baby && garden==dev.wildercord.wildlife.WildlifeRules.Garden.SWAMP;
                var front=new PoseStack();
                var back=new PoseStack();
                assertEquals(open,pose.test("orchid_0",front));
                assertEquals(open,pose.test("orchid_1",back));
                if(open){
                    assertNotEquals(front.last().pose(),back.last().pose());
                    assertEquals(0,front.last().pose().m31(),1e-7);
                    assertEquals(0,back.last().pose().m31(),1e-7);
                }
            }
        }
    }

    @Test void leadingWingKeepsClearOfTheHindWingAsTheBeatReverses() {
        var point=new org.joml.Vector3f();
        var state=new WildlifeRenderState();
        for(int i=0;i<80;i++) {
            state.flapPhase=(float)(i*.025*PI);
            state.flapStrength=1;
            var moth=new WildMotion(WildFigure.Subject.MOTH,state);
            var fore=new PoseStack();
            var hind=new PoseStack();
            fore.translate(.64,4.41,-.74);
            hind.translate(.64,4.23,.69);
            moth.test("fore_left",fore);
            moth.test("hind_left",hind);
            float leading=fore.last().pose().transformPosition(3.36F,.33F,3.04F,point).y;
            float trailing=hind.last().pose().transformPosition(3.36F,-.44F,1.61F,point).y;
            assertTrue(leading>trailing+.22F,"phase "+state.flapPhase);
        }
    }
}
