package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.BowlRoad;
import dev.wildercord.world.sites.oathhold.CityDress;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;
import static org.junit.jupiter.api.Assertions.*;

class LandingHandsTest {
    private final Map<String,Map<String,Vector3f>> bodies=new HashMap<>();
    static Vector3f wrist(RelayHands h,int side,Map<String,Vector3f> mesh){
        var pose=FencerFit.civic(h.joints(),mesh.get("arm_right").x,mesh.get("leg_right").x);
        var joints=pose.angles();
        var tag=side==1?"right":"left";
        var spine=joints.get("body");
        var arm=new Quaternionf(spine).mul(joints.get("arm_"+tag));
        var fore=new Quaternionf(arm).mul(joints.get("fore_"+tag));
        var socket=mesh.get("arm_"+tag);
        var elbow=mesh.get("fore_"+tag);
        var palm=mesh.get("grip_"+tag);
        var chest=mesh.get("body");
        var shift=pose.shifts().getOrDefault("arm_"+tag,new Vector3f());
        return new Vector3f(socket).sub(chest).add(shift).rotate(spine)
            .add(chest).add(0,h.lift(),0)
            .add(new Vector3f(elbow).sub(socket).rotate(arm))
            .add(new Vector3f(palm).sub(elbow).rotate(fore));
    }

    private static SpeakingPose voice(boolean mine){
        return new SpeakingPose(mine?new Speech.Mouth(.41F,.62F,.39F,.41F,.73F):Speech.Mouth.CLOSED,
            mine?SpeakingPose.Action.HAND:SpeakingPose.Action.LISTEN,.99,.91,.84,.44,.34,.14,.082,
            .28,-.49,.12,.51,mine?.61:-.63,.097,.13);
    }
    private static long turn(int kind,int t){return (long)t<<4 | (kind==SPEAK?8:0) | kind;}
    @Test void aKnockAndAPrivateWordLeaveBothHandsOnTheActualHandles(){
        int frames=0;
        for(int seat=21;seat<=25;seat++){
            var leg=BowlRoad.link(seat);
            var who=leg.post().archetype();
            int start=seat*BowlRoad.HALF;
            for(int style=0;style<4;style++){
                var id=CityDress.rig(who,style);
                var mesh=bodies.computeIfAbsent(id,NaveFaceTest::pivots);
                float height=CityDress.height(who,style|(style*2<<10));
                for(int kind=1;kind<=5;kind++)for(int n=0;n<=63;n++){
                    var acting=n%3==0?null:voice(n%3==1);
                    int tick=start+AT+n;
                    var look=new LandingHands(turn(kind,start+AT),n%5,acting);
                    var h=RelayHands.at(leg,tick,(float)leg.beat(tick).angle(),height,start+16,look);
                    for(int side:new int[]{-1,1}){
                        float diff=wrist(h,side,mesh).distance(h.grip(side));
                        assertTrue(diff<.014F,()->leg.name()+" "+id+" "+tick+" grip drift "+diff);
                    }
                    assertEquals(acting==null?Speech.Mouth.CLOSED:acting.mouth(),look.face(h,7).mouth());
                    assertEquals(new Quaternionf(),h.joints().get("mouth"));
                    if(kind==PAUSE){
                        assertEquals(0,h.speed());assertEquals(0,h.stretch());
                        assertEquals(leg.beat(start+AT),h.beat());
                    }
                    if(kind==SPEAK)assertEquals(hit(n),look.thumb(tick)==1);
                    frames++;
                }
            }
        }
        assertEquals(6400,frames);
    }
    @Test void aLongConversationDoesNotPlantAFootAtTheNextStation(){
        for(int seat=21;seat<=25;seat++){
            int t=seat*BowlRoad.HALF+107;
            var leg=BowlRoad.link(seat);
            var guest=new LandingHands(turn(PAUSE,t),0,null);
            for(int dt:new int[]{0,68,117,227,391,760,1241}){
                var h=RelayHands.at(leg,t+dt,168,.99F,-1,guest);
                var expected=new HashMap<String,Quaternionf>();
                for(int s:new int[]{-1,1})dev.wildercord.aura.world.FighterRig.plant(
                    expected,h.lift(),s,2.46F*s,1.62F,.44F*s,0);
                var actual=h.joints();
                expected.forEach((key,q)->assertTrue(q.equals(actual.get(key),.0002F),key+" at "+dt));
            }
        }
    }
    @Test void onePacketOnOneLidAcrossEachPhysicalExchange(){
        for(int seat=21;seat<=24;seat++){
            var r=BowlRoad.link(seat);
            var s=BowlRoad.link(seat+1);
            int start=BowlRoad.HALF*seat;
            Vector3f previous=null;
            for(int n=0;n<=36*8;n++){
                double t=start+12+n/8.;
                boolean left=t<start+AT;
                float a=(float)r.beat(t).angle(),b=(float)s.beat(t).angle();
                var before=new LandingHands(left?-1:turn(GIVE,start+AT),left?BUNDLE:0,null);
                var after=new LandingHands(left?-1:turn(RECEIVE,start+AT),left?0:seat==24?CLOTH:BUNDLE,null);
                var down=RelayHands.at(r,t,a,.93F,start+16,before);
                var up=RelayHands.at(s,t,b,1.07F,start+16,after);
                var shift=new Vector3f((float)(up.beat().x()-down.beat().x()),.012F,
                    (float)(up.beat().z()-down.beat().z()));
                var dst=down.transform(up,new Vector3f(shift));
                var frame=new RelayHands(r,down.beat(),t,down.size(),a,down.lift(),down.stride(),
                    down.speed(),down.stretch(),dst,before);
                var send=before.packet(frame);
                var receive=after.packet(up);
                if(seat==24 && t>=start+BowlRoad.END){
                    assertNull(send);assertNull(receive);continue;
                }
                assertNotEquals(send==null,receive==null,seat+" at "+t);
                var centre=send==null?up.pot():frame.pot();
                var packet=send==null?receive:send;
                assertEquals(.413F,packet.y-centre.y,.00001);
                assertEquals(centre.x,packet.x);assertEquals(centre.z,packet.z);
                var world=send!=null?send.rotateY((float)Math.toRadians(180-a)):
                    receive.rotateY((float)Math.toRadians(180-b)).add(shift);
                if(previous!=null)assertTrue(previous.distance(world)<.034,seat+" at "+t);
                previous=world;
            }
        }
    }
    @Test void foldedClothAndBothMementosReadDifferently(){
        var ink=new NaveFaceTest.Count();
        var paint=new FairPaint(new PoseStack().last(),ink,true);
        var origin=paint.pos(1,2,3);
        for(int seat=21;seat<=25;seat++){
            int t=seat*BowlRoad.HALF;
            var road=BowlRoad.link(seat);
            var appearances=new HashSet<Long>();
            for(int stitch=0;stitch<=WOOD;stitch++){
                var guest=new LandingHands(turn(SPEAK,t-9),stitch,null);
                var h=RelayHands.at(road,t,90,.98F,-1,guest);
                ink.point=0;
                ink.vertices=0;
                h.trim(paint,true);
                assertEquals(origin,paint.pos(1,2,3));
                appearances.add(ink.point);
                guest.wear(paint,h,h.joints(),166,2);
                assertEquals(origin,paint.pos(1,2,3));
                assertTrue(ink.vertices>=420 && ink.vertices<8400,"cost "+ink.vertices);
            }
            assertEquals(5,appearances.size(),road.name());
        }
    }
}
