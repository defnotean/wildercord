package dev.wildercord.aura.world;

import java.util.EnumSet;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class RoadLandingTest {
    private static Vec3 root(RoadForm form,int tick){
        var motion=form.sample(tick);
        return new Vec3(-motion.x(true)/16,0,-motion.z(true)/16);
    }

    @Test void aBladeCaughtBetweenFramesDoesNotFinishItsStepThroughTheGuard(){
        for(double rise:new double[]{-1,-.5,0,.5,1}){
            int count=0;
            double before=0,after=0,peak=0;
            for(int school=0;school<16;school++)for(var kind:Kind.values()){
                if(kind==Kind.HUNTER && school>0)continue;
                var actor=new Figure(kind,school);
                var cuts=EnumSet.noneOf(Cut.class);
                for(int index=0;index<6;index++)for(int choice=0;choice<8;choice++)
                    cuts.add(actor.decide(index,(choice&1)>0,(choice&2)>0,(choice&4)>0));
                for(var cut:cuts)for(double gap:new double[]{.81,1.35,1.84,2.21,2.63,3.11,3.54}){
                    var form=new RoadForm(actor,cut,3,gap<1.5,0);
                    var body=new AABB(-.3,rise,gap-.3,.3,rise+1.8,gap+.3);
                    for(int t=form.launch+1;t<=form.finish;t++){
                        var from=root(form,t-1);
                        var end=root(form,t);
                        var travel=end.subtract(from);
                        var hit=form.stride(t,0,travel).touch(from,body,body);
                        if(hit==null)continue;
                        var landed=from.add(WeaponPath.Landing.stop(travel,hit));
                        assertEquals(0,landed.distanceTo(from.lerp(end,hit.t())),1.e-9);
                        var clock=RoadRecovery.time(RoadRecovery.encode(t,hit.t(),RoadRecovery.Stop.BLOCK));
                        var blade=LessonGuard.frame(form,clock,0);
                        var socket=new Vec3(blade.m30(),blade.m31(),blade.m32());
                        double drift=landed.add(socket).distanceTo(hit.socket());
                        before+=end.add(socket).distanceTo(hit.socket());
                        after+=drift;
                        peak=Math.max(peak,drift);
                        count++;
                        break;
                    }
                }
            }
            System.out.println("ROAD LANDING rise "+rise+" n "+count+
                " grip error "+before/count+" to "+after/count+" max "+peak);
            assertTrue(count>950 && after<before*.05 && peak<.04);
        }
    }

    @Test void bothFeetAndTheCrossingTargetUseTheSameInstant(){
        var figure=new Figure(Kind.TEACHER,school("venom"));
        var form=new RoadForm(figure,Cut.PIERCE,3,false,0);
        var world=new Vec3(28_999_999.81,63,-29_000_000.17);
        var box=new AABB(-.3,0,1.91,.3,1.8,2.51).move(world);
        var before=box.move(-1.55,0,0);
        var after=box.move(1.55,0,0);
        boolean crossed=false;
        for(int t=form.launch+1;t<=form.finish;t++){
            var from=root(form,t-1);
            var travel=root(form,t).subtract(from);
            var edge=form.stride(t,0,travel);
            var hit=edge.touch(world.add(from),before,after);
            if(hit==null || hit.t()<=.02 || hit.t()>=.98)continue;
            var pass=before.move(3.1*hit.t(),0,0);
            assertTrue(pass.inflate(.0001).contains(hit.point()));
            assertFalse(before.contains(hit.point()) || after.contains(hit.point()));
            var landed=world.add(from).add(WeaponPath.Landing.stop(travel,hit));
            assertEquals(0,landed.distanceTo(world.add(from.lerp(root(form,t),hit.t()))),1.e-7);
            crossed=true;
        }
        assertTrue(crossed);
    }

    @Test void aChangedVictimOrAStoppedStrideCannotReuseThePredictedPoint(){
        var foot=new Vec3(29_000_015.96,83,-29_000_015.95);
        var stride=new Vec3(.29,0,-.25);
        var end=foot.add(stride);
        var victim=new AABB(-.3,0,1,.3,1.8,1.6).move(foot);
        assertSame(stride,WeaponPath.Landing.stop(stride,null));
        assertTrue(WeaponPath.Landing.unchanged(end,foot.add(stride),victim,victim));
        assertFalse(WeaponPath.Landing.unchanged(end,foot,victim,victim));
        assertFalse(WeaponPath.Landing.unchanged(end,end.add(.001,0,0),victim,victim));
        assertFalse(WeaponPath.Landing.unchanged(end,end,victim,victim.move(0,.1,0)));
        assertFalse(WeaponPath.Landing.unchanged(end,end,victim,victim.deflate(.02)));
        var first=new BladeSweep.Touch(foot,foot,0);
        assertEquals(0,WeaponPath.Landing.stop(stride,first).length(),1.e-9);
    }
}
