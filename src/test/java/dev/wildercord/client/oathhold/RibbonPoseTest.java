package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.RibbonLesson;
import dev.wildercord.world.sites.oathhold.ButtonFolk;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class RibbonPoseTest {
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
