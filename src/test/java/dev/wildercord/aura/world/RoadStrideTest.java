package dev.wildercord.aura.world;

import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class RoadStrideTest {
    private static FighterRig.Pose pose(Figure who,float time,float speed,RoadStride.Heading dir){
        var feet=RoadStride.step(who,who.waiting(),true,dir,time+who.school()*5,
            time*speed,speed,who.scale());
        var frame=FighterRig.pose(RoadForm.rest(feet.ready(),feet.ready(),0),true,
            who.scale(),who.weapon(),true);
        feet.plant(frame,0);
        return frame;
    }

    private static double travel(RoadRecovery.Print a,RoadRecovery.Print b,
                                 RoadStride.Heading dir,float distance){
        return Math.hypot(b.x()-a.x()+distance*dir.x(),b.z()-a.z()+distance*dir.z());
    }

    @Test void feetFollowTheDirectionOfTravelEvenWhileTheBodyFacesTheOpponent(){
        for(int yaw=-180;yaw<=180;yaw+=15){
            double a=yaw*FighterRig.RAD;
            var forward=RoadStride.Heading.from(-Math.sin(a),Math.cos(a),yaw);
            var left=RoadStride.Heading.from(Math.cos(a),Math.sin(a),yaw);
            assertEquals(0,forward.x(),1.e-5);
            assertEquals(-1,forward.z(),1.e-5);
            assertEquals(-1,left.x(),1.e-5);
            assertEquals(0,left.z(),1.e-5);
        }
    }

    @Test void onePlantedAnkleAndContinuousToeTravelInEverySchool(){
        int frames=0;
        double slide=0,rise=0;
        var rhythms=new HashSet<String>();
        for(var kind:Kind.values())for(int i=0;i<(kind==Kind.TEACHER?MastersRules.SCHOOLS:1);i++){
            var actor=new Figure(kind,i);
            var beats=new StringBuilder();
            for(int heading:new int[]{0,1,2,3,4,6})for(float speed:new float[]{.43F,.85F}){
                var dir=RoadStride.Heading.from(Math.sin(heading*Math.PI/4),Math.cos(heading*Math.PI/4),0);
                var prev=pose(actor,0,speed,dir);
                var a=RoadRecovery.footprint(prev,1);
                var b=RoadRecovery.footprint(prev,-1);
                var distance=4*speed/16/actor.scale();
                for(int frame=1;frame<=128;frame++){
                    var next=pose(actor,frame/16F,speed,dir);
                    var c=RoadRecovery.footprint(next,1);
                    var d=RoadRecovery.footprint(next,-1);
                    double drift=Math.min(travel(a,c,dir,distance),travel(b,d,dir,distance));
                    double jump=Math.max(Math.abs(c.y()-a.y()),Math.abs(d.y()-b.y()));
                    slide=Math.max(slide,drift);
                    rise=Math.max(rise,jump);
                    if(Math.abs(Math.min(c.y(),d.y())-1.62F)>.005F || jump>.24F || drift>.02F)
                        fail(actor+" direction "+heading+" frame "+frame+" slip "+drift+" jump "+jump);
                    if(heading==0 && frame%8==0)beats.append(Math.round(c.y()*10)).append(',');
                    assertTrue(actor.weapon().lowest(next.weapon())>0);
                    a=c;
                    b=d;
                    frames++;
                }
            }
            assertTrue(rhythms.add(beats.toString()),"duplicate stride "+actor);
        }
        System.out.println("ROAD BOOTS "+frames+" sixteenths, worst support drift "+slide+" lift step "+rise);
    }

    @Test void armAndShoulderCarryTheSteelAroundTheFaceAndCoat(){
        for(var kind:Kind.values())for(int i=0;i<(kind==Kind.TEACHER?MastersRules.SCHOOLS:1);i++){
            var who=new Figure(kind,i);
            for(float speed:new float[]{0,.55F,1})for(int f=0;f<88;f++){
                var p=pose(who,speed==0?f:f*.17F,speed,RoadStride.Heading.FORWARD);
                var chest=new Matrix4f().translation(0,11.4F+p.lift(),0).rotate(p.joints().get("body"));
                var head=new Matrix4f(chest).translate(0,11.85F,0).rotate(p.joints().get("head"));
                var coat=new BladeSweep(who.weapon(),List.of(chest.invert().mul(p.weapon())),16);
                var face=new BladeSweep(who.weapon(),List.of(head.invert().mul(p.weapon())),16);
                if(coat.hits(Vec3.ZERO,new AABB(-4,.5,-2.9,4,11.5,2.9))
                        || face.hits(Vec3.ZERO,new AABB(-3.6,0,-3.6,3.6,7,3.6)))
                    fail(who+" carried its weapon through its own guard at "+f);
            }
        }
    }
}
