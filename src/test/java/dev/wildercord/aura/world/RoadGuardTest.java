package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadCombat.Answer.*;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class RoadGuardTest {
    @Test void aShieldMustActuallyAbsorbThisStrikeBeforeItCanAnswer(){
        var scope=new RoadCombat.Contact();
        var hit=new BladeSweep.Touch(new Vec3(1.2,3.5,4.6),Vec3.ZERO,.5);
        for(var kind:List.of(SHIELD,GUARD,PARRY)){
            assertNull(scope.admit(9,kind));
            scope.begin(9,hit);
            assertEquals(NONE,scope.answer());
            assertNull(scope.admit(8,kind));
            assertEquals(NONE,scope.answer());
            // Contact effects may be consumed before vanilla resolves damage.
            assertEquals(hit.point(),scope.take(9));
            assertNull(scope.take(9));
            assertEquals(hit.point(),scope.admit(9,kind));
            assertEquals(kind,scope.answer());
            assertNull(scope.admit(9,PARRY));
            scope.clear();
            assertEquals(NONE,scope.answer());
            assertNull(scope.admit(9,kind));
        }
    }

    @Test void plainTimestampsStillWorkAndAnOutOfReachMeetingIsNeverInvented(){
        assertEquals(-1,RoadGuard.time(0));
        assertEquals(92342,RoadGuard.time(92343));
        assertEquals(789,RoadGuard.pack(788,.1,new Vec3(29,0,0),false));
        assertEquals(789,RoadGuard.pack(788,.1,new Vec3(0,Double.NaN,0),false));
        for(long now:new long[]{0,11,12345678904L})for(boolean hard:new boolean[]{false,true}){
            var p=new Vec3(-3.83,19.61,-5.46);
            long value=RoadGuard.pack(now,.38,p,hard);
            assertEquals(.62F,RoadGuard.advance(value),.008F);
            assertTrue(value<0);
            assertEquals(hard,RoadGuard.parry(value));
            assertEquals(now,RoadGuard.time(value));
            var r=RoadGuard.point(value);
            assertEquals(p.x,r.x(),.126);
            assertEquals(p.y,r.y(),.126);
            assertEquals(p.z,r.z(),.126);
        }
    }

    @Test void theIncomingHewAndTheReceivingGuardShareOnePointAndClock(){
        var actor=new Figure(Kind.CROWN,school("gale"));
        var receiver=new Figure(Kind.CROWN,school("ember"));
        var hew=new RoadForm(actor,Cut.HEW,3,false,0);
        var foot=new Vec3(0,0,2.63);
        var box=new AABB(-.35,0,-.35,.35,2.05,.35).move(foot);
        for(int t=hew.launch+1;t<=hew.finish;t++){
            var start=hew.sample(t-1);
            var end=hew.sample(t);
            var from=new Vec3(-start.x(true)/16,0,-start.z(true)/16);
            var to=new Vec3(-end.x(true)/16,0,-end.z(true)/16);
            var hit=hew.stride(t,0,to.subtract(from)).touch(from,box,box);
            if(hit==null)continue;
            var local=hit.point().subtract(foot).scale(16);
            var tag=RoadGuard.pack(2500,hit.t(),local,true);
            var cut=RoadRecovery.encode(t,hit.t(),RoadRecovery.Stop.BLOCK);
            var parry=new RoadGuard(receiver,tag);
            assertEquals(RoadRecovery.time(cut),t-RoadGuard.advance(tag),.016);
            var p=parry.frame(0).weapon();
            var at=new Vector3f((float)local.x,(float)local.y,(float)local.z).div(receiver.scale());
            float d=at.distance(p.getTranslation(new Vector3f()));
            var contact=p.transformPosition(receiver.weapon().centerline(d));
            System.out.println("ROAD PARRY time "+t+" "+hit.t()+" point "+local+" station "+d+" gap "+contact.distance(at));
            assertTrue(d>4 && d<receiver.weapon().reach());
            assertTrue(contact.distance(at)<.30F);
            return;
        }
        fail("missed the front of the guard");
    }

    private static Vector3f ankle(FighterRig.Pose p,String side){
        var thigh=p.joints().get("leg_"+side);
        var shin=new Quaternionf(thigh).mul(p.joints().get("shin_"+side));
        return new Vector3f(0,-5.79F,0).rotate(thigh).add(new Vector3f(0,-4.29F,0).rotate(shin))
            .add(0,11.7F+p.lift(),0);
    }

    @Test void theKneeYieldsBeforeEitherBootSlides(){
        float displacement=0;
        for(int school=0;school<16;school++)for(var kind:List.of(Kind.CROWN,Kind.TEACHER)){
            var who=new Figure(kind,school);
            var rest=FighterRig.pose(RoadForm.rest(who.guard(),who.guard(),0),true,
                who.scale(),who.weapon(),true);
            for(int height:new int[]{8,16,24}){
                var guard=new RoadGuard(who,RoadGuard.pack(42,.53,new Vec3(2,height,-4),height>16));
                for(float time=-1;time<=6;time+=.25F){
                    var p=guard.frame(time);
                    for(var foot:List.of("left","right"))
                        displacement=Math.max(displacement,ankle(rest,foot).distance(ankle(p,foot)));
                }
            }
        }
        System.out.println("ROAD GUARD sole error "+displacement);
        assertTrue(displacement<.009F);
    }

    @Test void anAdmittedGuardTracksTheActualContactWithoutDrivingTheTipThroughTheFloor(){
        int count=0,misses=0;
        float max=0,step=0,shift=0,low=999;
        String bad="",floor="",jump="";
        for(int school=0;school<16;school++)for(var kind:List.of(Kind.CROWN,Kind.TEACHER)){
            var who=new Figure(kind,school);
            var blade=who.weapon();
            for(double y:new double[]{8,14,18,24,28})for(double x:new double[]{-4.5,0,4.5}){
                long stamp=RoadGuard.pack(91,.45,new Vec3(x,y,-4.7),school%2==0);
                var target=RoadGuard.point(stamp);
                var guard=new RoadGuard(who,stamp);
                var p=guard.frame(0);
                var desired=new Vector3f(target.x(),target.y(),target.z()).div(who.scale());
                float station=p.weapon().getTranslation(new Vector3f()).distance(desired);
                float gap=p.weapon().transformPosition(blade.centerline(station)).distance(desired);
                if(gap>.025F || station<4 || station>blade.reach())misses++;
                if(gap>max){max=gap;bad=kind+" "+school+" "+x+" "+y+" station "+station;}
                var last=guard.frame(-1);
                for(float age=-.75F;age<=6;age+=.25F){
                    var q=guard.frame(age);
                    assertTrue(q.weapon().isFinite());
                    float depth=blade.lowest(q.weapon());
                    if(depth<low){low=depth;floor=kind+" "+school+" "+x+" "+y+" "+age;}
                    var tip=new Vector3f(0,0,-blade.reach());
                    float j=q.weapon().transformPosition(new Vector3f(tip)).distance(last.weapon().transformPosition(tip));
                    if(j>step){step=j;jump=kind+" "+school+" "+x+" "+y+" "+age;}
                    shift=Math.max(shift,q.weapon().getTranslation(new Vector3f()).distance(last.weapon().getTranslation(new Vector3f())));
                    last=q;
                    count++;
                }
            }
        }
        System.out.println("ROAD GUARD frames "+count+" misses "+misses+" max gap "+max+" "+bad+" tip step "+step+" hand step "+shift+" low "+low+" floor "+floor+" jump "+jump);
        assertEquals(0,misses);
        assertTrue(low>=-.02F);
        assertTrue(step<25 && shift<5);
    }
}
