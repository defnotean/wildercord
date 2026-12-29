package dev.wildercord.wildlife;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.wildlife.OtterRules.HOLD_GAP;

/** Common heading and separation. The two participants paddle towards
 * the nearest side of one another and turn before either reaches out. */
record OtterGrip(float yaw,Vec3 span,boolean right){
    static OtterGrip between(Vec3 leader,Vec3 other,float yaw){
        var line=other.subtract(leader).multiply(1,0,1);
        var axis=new Vec3(-Math.cos(Math.toRadians(yaw)),0,-Math.sin(Math.toRadians(yaw)));
        boolean right=OtterRules.partnerOnRight(line.dot(axis));
        if(line.lengthSqr()<.0001)line=axis;
        var span=line.normalize().scale(HOLD_GAP);
        double sign=right?1:-1;
        return new OtterGrip((float)Math.toDegrees(Math.atan2(-sign*span.z,-sign*span.x)),span,right);
    }
    float turn(float current,int patience){
        return current+Mth.clamp(Mth.wrapDegrees(yaw-current),-10+patience*.032F,10-patience*.032F);
    }
    Vec3 error(Vec3 own,Vec3 peer,boolean first){
        return peer.subtract(own).subtract(first?span:span.scale(-1)).multiply(1,0,1);
    }
    Vec3 paddle(Vec3 own,Vec3 peer,boolean first,int courage){
        var d=error(own,peer,first);
        double pace=.052+Math.clamp(courage,0,100)*.00039;
        return d.scale(Math.min(.16,pace/Math.max(.001,d.length())));
    }
    boolean together(Vec3 lead,Vec3 following,float heading,float other,boolean holding){
        double slack=holding?.075:.023;
        double angle=holding?5:1.6;
        return error(lead,following,true).lengthSqr()<=slack*slack
                && Math.abs(lead.y-following.y)<(holding?.11:.066)
                && Math.abs(Mth.wrapDegrees(yaw-heading))<angle && Math.abs(Mth.wrapDegrees(yaw-other))<angle;
    }
}
