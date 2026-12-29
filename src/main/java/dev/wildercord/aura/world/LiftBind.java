package dev.wildercord.aura.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A single live exchange between two practice swords. The load is
 * accumulated only while both fighters have actually taken the step
 * and still share the same point on their respective pieces of steel.
 * No book-keeping survives an interruption, unload or change of partner. */
final class LiftBind {
    private int last=-1,frames;
    private double pressure;
    private Edge startA,startB,endA,endB;
    private boolean resolved;

    record Edge(Vec3 point,float station,float footing,float lift){}
    private record Sole(float x,float z,boolean planted){}

    /** Reconstruct the ankle from the same two segments that drive
     * FencerFit. A foot in flight cannot be used as a second support. */
    private static Sole foot(FighterRig.Pose pose,FencingPass.Motion m,boolean lead,
                             float height,FencingGround ground,int sign){
        String name=sign>0?"right":"left";
        var thigh=pose.joints().get("leg_"+name);
        var shin=new Quaternionf(thigh).mul(pose.joints().get("shin_"+name));
        var p=new Vector3f(0,-5.79F,0).rotate(thigh).add(new Vector3f(0,-4.29F,0).rotate(shin))
            .add(2.07F*sign,11.7F+pose.lift(),0);
        float y=ground.sole(m.x(lead)+p.x*height,m.z(lead)+p.z*height,height);
        return new Sole(p.x,p.z,Math.abs(p.y-1.62F-y)<.28F);
    }

    private static float support(FighterRig.Pose pose,FencingPass.Motion m,boolean lead,
                                 float height,FencingGround ground){
        var a=foot(pose,m,lead,height,ground,-1);
        var b=foot(pose,m,lead,height,ground,1);
        if(!a.planted && !b.planted)return -1;
        // Project the weight of the trunk onto the line of support. A
        // committed shoulder outside that line has less leverage.
        var chest=new Vector3f(0,6,0).rotate(pose.joints().get("body"));
        float x=b.x-a.x,z=b.z-a.z;
        float t=!a.planted?1:!b.planted?0:
            Math.clamp(((chest.x-a.x)*x+(chest.z-a.z)*z)/Math.max(.01F,x*x+z*z),0,1);
        float error=(float)Math.hypot(chest.x-(a.x+t*x),chest.z-(a.z+t*z));
        return Math.clamp(1-error*.11F,0,1);
    }

    static Edge edge(FencingPass.Motion m,boolean lead,float h,SwordMesh blade,FencingGround ground,
                     int code,BlockPos mark,Vec3 residual){
        if(m.from().meet()==null || !m.bound() && m.since()>0 || residual.lengthSqr()>.04*.04)return null;
        var pose=FighterRig.pose(m,lead,h,blade,true,ground);
        if(!lead && LowBrace.joined(m.start(false).pose()) && LowBrace.joined(m.end(false).pose())
                && !LowBrace.secure(pose))return null;
        var at=FighterRig.crossing(m.from().meet(),m,lead,h);
        if(m.bound())at.lerp(FighterRig.crossing(m.to().meet(),m,lead,h),m.amount());
        float station=pose.weapon().getTranslation(new Vector3f()).distance(at);
        if(!(station>4 && station<blade.reach()))return null;
        var actual=pose.weapon().transformPosition(blade.centerline(station));
        if(!actual.isFinite() || at.distance(actual)>.024F)return null;
        var p=SectSparring.world(mark,code,m.x(lead)+actual.x*h,actual.y*h,m.z(lead)+actual.z*h).add(residual);
        float stance=support(pose,m,lead,h,ground);
        if(!(stance>=0))return null;
        return new Edge(p,station/blade.reach(),stance,pose.lift()*h);
    }

    static Edge edge(SectMember actor,FencingPass.Motion m,boolean lead){
        var ground=actor.sparring().ground(actor);
        float x=m.x(lead),z=m.z(lead);
        float y=ground.stance(x,z,actor.getBbWidth()*8-.001F);
        if(!Float.isFinite(y))return null;
        var origin=actor.matchMark();
        int code=actor.matchCode();
        var step=SectSparring.world(origin,code,x,y,z);
        var steel=SwordMesh.practice(actor.school(),DiscipleForm.of(actor.person()).grade(actor.strength()));
        return edge(m,lead,actor.person().height,steel,ground,code,origin,actor.position().subtract(step));
    }

    boolean follow(FencingPass pass,int age,SectMember a,SectMember b){
        var m=pass.sample(age);
        return follow(pass,age,edge(a,m,true),edge(b,m,false));
    }

    boolean follow(FencingPass pass,int age,Edge a,Edge b){
        if(pass.catchAt()<0 || age>pass.freeAt() || age!=(frames==0?pass.catchAt():last+1)
                || a==null || b==null || !(a.point.distanceToSqr(b.point)<.035*.035))return false;
        if(frames==0){startA=a;startB=b;}
        endA=a;
        endB=b;
        // Steel nearer the guard can apply the same force without
        // surrendering as much wrist. Measure both sides of the slide.
        pressure+=(b.station-a.station)*24+(a.footing-b.footing)*12;
        frames++;
        last=age;
        return true;
    }

    private static double reserve(ExchangeRead.Student s){
        return .23*s.power()+.13*s.sense()+.095*s.rest()+.43*Math.min(12,s.practice())-.31*s.hurt();
    }

    boolean press(FencingPass pass,ExchangeRead.Student a,ExchangeRead.Student b){
        if(resolved || last!=pass.loadAt() || frames==0)throw new IllegalStateException("No live guard to read");
        resolved=true;
        // A rising hip transfers weight only while the leading foot is
        // supporting it. The opening read is a narrow advantage now.
        double rise=(endA.lift-startA.lift)*endA.footing-(endB.lift-startB.lift)*endB.footing;
        double slide=(startA.station-endA.station)-(startB.station-endB.station);
        double advantage=pass.winner()==pass.leader()?2:-2;
        return reserve(a)-reserve(b)+pressure/frames+1.65*rise+12*slide+advantage>0;
    }

    boolean complete(FencingPass pass){return resolved && last==pass.freeAt();}
}
