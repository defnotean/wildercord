package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.RibbonLesson;
import dev.wildercord.world.sites.oathhold.ButtonFolk;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class RibbonPoseTest {
    @Test void wardKeepsItsGradualTurnWithoutTheIdleDelay(){
        for(var role:dev.wildercord.world.sites.oathhold.WardFolk.ALL){
            assertEquals(179,LampHands.heading(role,0,179,-161,84,83),.001);
            assertEquals(189,LampHands.heading(role,.5F,179,-161,84,83),.001);
            assertEquals(-189,LampHands.heading(role,.5F,-179,161,84,83),.001);
            assertEquals(180,LampHands.heading(role,1,175,180,268,268),.001);
        }
        assertEquals(83.5F,LampHands.heading(ButtonFolk.ALL.getFirst(),.5F,179,-161,84,83),.001F);
    }

    @Test void allElevenWardGesturesStayWithinReach(){
        var tasks=new HashSet<>();
        for(var f:dev.wildercord.world.sites.oathhold.WardFolk.ALL){
            tasks.add(f.job());
            double reach=0,when=0;
            for(double t=0;t<502;t+=.375){
                var p=LampHands.at(f,t,f.step(t).yaw(),1,true,0,0);
                var spine=p.joints().get("body");
                for(int s:new int[]{-1,1}){
                    var socket=spine.transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    double d=socket.distance(p.hand(s));
                    if(d>reach){reach=d;when=t;}
                }
            }
            assertTrue(reach<8.75,f.job()+" reach "+reach+" for "+f.name()+" at "+when);
        }
        assertEquals(11,tasks.size());
    }

    @Test void theBowStaysOnTheStringsAndBothSticksReturnToTheHead(){
        for(int id=35;id<=36;id++){
            var f=ButtonFolk.get(id);
            int hits=0;
            for(double t=0;t<289;t+=.25){
                var p=LampHands.at(f,t,f.step(t).yaw(),1,true,0,0);
                var spine=p.joints().get("body");
                for(int s:new int[]{-1,1}){
                    var hand=p.hand(s);
                    var socket=spine.transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    assertTrue(socket.distance(hand)<8.75,"reach "+socket.distance(hand)+" for "+id+" at "+t);
                    if(id==35 && s>0){
                        double atBridge=hand.y-p.lift()+(hand.x-.77)*9.288/8.83;
                        assertEquals(21.77,atBridge,.01);
                        assertTrue(hand.x>.77 && hand.x-8.83<.77);
                    }else if(id==36){
                        double pitch=AppleHands.stickPitch(AppleHands.rebound(s,t,p.work()));
                        double y=hand.y-p.lift()+AppleHands.STICK*sin(pitch)-.438;
                        assertTrue(y>15.81);
                        if(y<15.89)hits++;
                    }
                }
            }
            if(id==36)assertTrue(hits>8);
        }
    }

    @Test void stepsGiveBothWristsReachableTargetsAndPlantTheBoots(){
        var patterns=new HashSet<String>();
        for(int i=0;i<8;i++){
            var f=ButtonFolk.get(i+49);
            var first=new RibbonLesson.Start(0,i);
            var sequence=new StringBuilder();
            for(double t=-25;t<=432;t+=.699){
                var at=new RibbonPose(f,t,true,null,-1);
                for(int s=-1;s<=1;s+=2){
                    var socket=at.spine.transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+at.lift,0);
                    double reach=socket.distance(at.hand(s));
                    assertTrue(reach>1.45 && reach<8.75,"reach "+reach);
                    if(s>0)sequence.append(round(at.hand(s).y*5)).append(',');
                }
                for(var q:at.joints().values())assertTrue(q.isFinite());
                assertTrue(at.joints().size()>=12);
            }
            assertTrue(patterns.add(sequence.toString()));
            for(int j=0;j<4;j++){
                for(int k=0;k<21;k++){
                    var cue=new RibbonPose(f,first.beat(j)+25,true,first,k);
                    var l=cue.hand(1);
                    var r=cue.hand(-1);
                    switch(first.cue(j)){
                        case LEFT->assertTrue(l.y>r.y+4);
                        case RIGHT->assertTrue(r.y>l.y+4);
                        case SPRING->assertTrue(cue.lift>1.4 && l.y>22 && r.y>22);
                        case BOW->assertTrue(cue.lift< -2.46 && max(l.y,r.y)<18);
                    }
                    for(var q:cue.joints().values())assertTrue(q.isFinite());
                }
            }
        }
    }
}
