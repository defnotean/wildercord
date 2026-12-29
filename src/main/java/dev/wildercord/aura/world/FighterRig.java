package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.FencingPass.Motion.mix;

/**
 * Analytic two-link arms and legs for the articulated folk rig. The
 * right hand and sword use one position. At a bind the orientation is
 * constrained by the actual curved section of steel at that distance.
 * Bones are returned in parent space for BedrockGeoRig. This class has
 * no dependency on the game client or on a previous render frame.
 */
public final class FighterRig {
    private FighterRig(){}
    static final float RAD=(float)Math.PI/180;
    public record Pose(float lift,Map<String,Quaternionf> joints,Matrix4f weapon){}
    private record Foot(float x,float y,float z,float roll,float floor){
        Foot(float x,float y,float z,float roll){this(x,y,z,roll,0);}
    }
    record Limb(Quaternionf upper,Quaternionf lower){}

    public static Pose pose(FencingPass.Motion move,boolean lead,float scale,SwordMesh steel,boolean body){
        return pose(move,lead,scale,steel,body,0);
    }
    public static Pose pose(FencingPass.Motion move,boolean lead,float scale,SwordMesh steel,boolean body,float clasp){
        return pose(move,lead,scale,steel,body,clasp,FencingGround.FLAT);
    }
    public static Pose pose(FencingPass.Motion move,boolean lead,float scale,SwordMesh steel,boolean body,FencingGround floor){
        return pose(move,lead,scale,steel,body,0,floor);
    }
    private static Pose pose(FencingPass.Motion move,boolean lead,float scale,SwordMesh steel,boolean body,float clasp,FencingGround floor){
        GuardPose a=move.start(lead).pose(),b=move.end(lead).pose();
        float t=move.travel(lead);
        float weight=move.twist(lead);
        float turn=mix(a.turn(),b.turn(),weight),lean=mix(a.lean(),b.lean(),weight);
        float roll=mix(a.bank(),b.bank(),weight);
        if(move.paired() && !move.bound()){
            // A pupil who chases the point has more weight to arrest.
            float drive=Math.clamp((move.start(lead).z()-move.end(lead).z())*.14F,-1,1);
            lean-=drive*weight*(1-weight)*(22-13*move.control(lead));
        }
        var spine=new Quaternionf().rotationYXZ(turn*RAD,lean*RAD,roll*RAD);
        float lift=mix(a.lift(),b.lift(),weight)+SlipLine.load(move,lead,a,b,scale);
        Foot right=foot(move,lead,scale,1,floor),left=foot(move,lead,scale,-1,floor);
        float rise=(right.floor+left.floor)*.5F;
        lift+=rise;
        if(lift<=rise)lift=Math.min(lift,Math.min(hip(right,1),hip(left,-1)));
        var shoulder=spine.transform(new Vector3f(6.25F,9.85F,.12F)).add(0,11.4F+lift,0);
        var arm=new Vector3f(mix(a.x(),b.x(),t),mix(a.y(),b.y(),t),mix(a.z(),b.z(),t));
        arm.z+=SlipLine.tuck(move,a,b,t);
        keep(arm,1.36F,8.76F);
        var hand=new Vector3f(arm).add(shoulder);
        var from=grip(a,move.from().meet(),move,lead,scale,hand,steel);
        var to=grip(b,move.to().meet(),move,lead,scale,hand,steel);
        Quaternionf rotation;
        if(move.bound()){
            var p=move.from().meet();
            var q=move.to().meet();
            var joint=new FencingPass.Anchor(mix(p.x(),q.x(),t),mix(p.y(),q.y(),t),mix(p.z(),q.z(),t));
            rotation=aim(joint,move,lead,scale,hand,steel,mix(a.edge(),b.edge(),t));
        }else if(move.slipping() && move.initiator()==lead){
            rotation=SlipLine.cut(move,lead,scale,hand,steel,from,to);
        }else rotation=from.slerp(to,SlipLine.withdraw(move,a,b,t));
        var blade=new Matrix4f().translationRotate(hand,rotation);
        if(steel!=null)blade=floor.clear(steel,blade,move,lead,scale);
        if(!body)return new Pose(lift,Map.of(),blade);

        Map<String,Quaternionf> joints=new HashMap<>(18);
        joints.put("body",spine);
        // Keep attention on the other pupil. The hood leads the shoulder
        // on entry. Ribbons and coat tails follow it out of the turn.
        float glance=(float)Math.atan2(move.x(true)+move.x(false),move.z(true)+move.z(false));
        var target=new Quaternionf().rotationYXZ(glance*.72F+turn*.15F*RAD,
            (.16F*lean-4+Math.min(12,-lift*1.4F))*RAD,roll*.29F*RAD);
        if(move.paired()){
            float z=move.z(true)+move.z(false),x=move.x(true)+move.x(false);
            float theirs=mix(move.start(!lead).pose().lift(),move.end(!lead).pose().lift(),move.travel(!lead));
            float inclination=(float)Math.atan2((theirs-lift)*scale,Math.max(14,Math.hypot(x,z)));
            float anticipation=move.to().meet()!=null?-6*t*(1-t):0;
            target.rotationYXZ(glance*.89F+turn*.075F*RAD,
                inclination*.78F+(.08F*lean-3+anticipation)*RAD,roll*.17F*RAD);
        }
        joints.put("head",new Quaternionf(spine).conjugate().mul(target));
        float speed=(b.turn()-a.turn())*(float)Math.sin(Math.PI*t);
        float air=Math.max(0,lift-rise);
        joints.put("cape",r(lean*.3F-4-Math.abs(speed)*.32F-air*5,-speed*.23F,roll*.34F));
        joints.put("hem",r(-lean*.68F-6-air*3,-turn*.61F,roll*-.42F));
        joints.put("tie",r(-lean*.39F-3,-speed*.3F,-roll*.55F));
        joints.put("fall",r(-7-Math.abs(speed)*.18F,-speed*.21F,roll*.31F));
        var hair=r(-lean*.22F-Math.abs(speed)*.26F-air*2,speed*-.28F,-roll*.38F);
        joints.put("braid_east",hair);
        joints.put("braid_west",hair);
        joints.put("knot_tail",hair);
        joints.put("knot_tip",hair);
        var pendant=r(-lean*.13F,-turn*.13F,-roll*.27F-speed*.23F);
        joints.put("rain_left",pendant);
        joints.put("rain_right",pendant);
        joints.put("lantern",pendant);
        var inverse=new Quaternionf(spine).conjugate();
        var sword=arm(arm,1);
        joints.put("arm_right",new Quaternionf(inverse).mul(sword.upper));
        joints.put("fore_right",new Quaternionf(sword.upper).conjugate().mul(sword.lower));
        var free=new Vector3f(mix(a.offX(),b.offX(),t),mix(a.offY(),b.offY(),t),mix(a.offZ(),b.offZ(),t));
        float support=LowBrace.hold(move,lead,a,b);
        if(move.paired()){
            // The model holds a vertical haft at rest. The steel is made
            // along -Z. Correct the palm for the solved forearm and keep
            // the same socket through the bind, including floor recovery.
            var palm=blade.getUnnormalizedRotation(new Quaternionf()).rotateX(-90*RAD);
            joints.put("hand_right",new Quaternionf(sword.lower).conjugate().mul(palm));
            clasp=support>0?support:mix(brace(a),brace(b),t);
            float catchFall=mix(a==FencingPass.PROP?1:0,b==FencingPass.PROP?1:0,t);
            for(int index=0;index<4;index++){
                float curl=mix(22+index*6+clasp*19,2+index,catchFall);
                joints.put("digit_"+index,r(curl,0,0));
            }
        }
        var haft=blade;
        if(clasp>0){
            var anchor=spine.transform(new Vector3f(-6.25F,9.85F,.12F)).add(0,11.4F+lift,0);
            if(support>0 && (a==FencingPass.PROP || !LowBrace.joined(b))){
                // Use the actual catch or release as the endpoint of the
                // free-hand arc. Following the turning tip would force a
                // last-frame grab across the chest or spin the wrist.
                boolean take=a==FencingPass.PROP;
                var key=take?b:a;
                var motion=new FencingPass.Motion(move.from(),move.to(),take?1:0,
                    take?move.to().tick():move.from().tick(),move.driver(),move.receiver());
                var stop=pose(motion,lead,scale,steel,false,floor);
                haft=stop.weapon();
                anchor=new Vector3f(-6.25F,9.85F,.12F).rotate(r(key.lean(),key.turn(),key.bank()))
                    .add(0,11.4F+stop.lift(),0);
            }
            var leftPalm=haft.transformPosition(new Vector3f(0,0,LowBrace.WRAP));
            if(support>0)LowBrace.carry(free,leftPalm.sub(anchor),support,a,b);
            else{
                float near=Math.clamp(1.72F-(leftPalm.distance(anchor)-8)*.71F,0,1);
                free.lerp(leftPalm.sub(anchor),clasp*near);
            }
        }
        keep(free,1.45F,8.76F);
        var balance=arm(free,-1);
        joints.put("arm_left",inverse.mul(balance.upper));
        joints.put("fore_left",new Quaternionf(balance.upper).conjugate().mul(balance.lower));
        if(move.paired()){
            float catchFall=mix(a==FencingPass.PROP?1:0,b==FencingPass.PROP?1:0,t);
            var palm=new Quaternionf(balance.lower);
            // Spread fingers against the stone, away from the rising edge.
            if(support>0){
                if(a==FencingPass.PROP)palm=r(-88,24,0);
                else if(!LowBrace.joined(b))palm=arm(new Vector3f(b.offX(),b.offY(),b.offZ()),-1).lower;
                var wrap=haft.getUnnormalizedRotation(new Quaternionf()).rotateX(-90*RAD);
                if(support>=1)palm=wrap;
                else palm.slerp(wrap,support);
            }else if(catchFall>0)palm.slerp(r(-88,24,0),catchFall);
            joints.put("hand_left",new Quaternionf(balance.lower).conjugate().mul(palm));
        }
        leg(joints,right,lift,1,"right");
        leg(joints,left,lift,-1,"left");
        return new Pose(lift,joints,blade);
    }

    private static float brace(GuardPose g){
        if(g==GuardPose.ROOF || g==GuardPose.BRACE || LowBrace.joined(g))return 1;
        if(g==GuardPose.PARRY || g==GuardPose.HIGH || g==GuardPose.KNEEL)return .78F;
        return 0;
    }

    private static Quaternionf grip(GuardPose g,FencingPass.Anchor mark,FencingPass.Motion m,
                                    boolean lead,float height,Vector3f palm,SwordMesh model){
        return mark==null?r(g.incline(),-g.bearing(),g.edge()):aim(mark,m,lead,height,palm,model,g.edge());
    }

    private static Quaternionf r(float x,float y,float z){
        return new Quaternionf().rotationYXZ(y*RAD,x*RAD,z*RAD);
    }

    public static Vector3f crossing(FencingPass.Anchor mark,FencingPass.Motion m,boolean lead,float height){
        float sign=lead?1:-1;
        return new Vector3f(mark.x()*sign-m.x(lead),mark.y(),mark.z()*sign-m.z(lead)).div(height);
    }

    static Quaternionf aim(FencingPass.Anchor mark,FencingPass.Motion m,boolean lead,
                                    float height,Vector3f palm,SwordMesh model,float edge){
        Vector3f ray=crossing(mark,m,lead,height).sub(palm);
        float d=ray.length();
        float yaw=(float)Math.atan2(-ray.x,-ray.z);
        float pitch=(float)Math.atan2(ray.y,Math.hypot(ray.x,ray.z));
        var turn=new Quaternionf().rotationYXZ(yaw,pitch,edge*RAD);
        if(model==null || d<.1F)return turn;
        var steel=model.centerline(d);
        return turn.mul(new Quaternionf().rotationTo(steel,new Vector3f(0,0,-1)));
    }

    private static void keep(Vector3f v,float min,float max){
        float d=v.length();
        if(d<.001F)v.set(0,-min,0);
        else if(d<min || d>max)v.mul(Math.clamp(d,min,max)/d);
    }

    /** Direct a hand in model coordinates. Position the root at lift
     * and rotate the body at its pelvis before placing both palms. */
    public static void reach(Map<String,Quaternionf> joints,Quaternionf spine,float lift,
            int side,Vector3f point){
        reach(joints,spine,lift,side,point,6.25F);
    }

    /** Broader plate has a wider shoulder. Return the forearm bearing
     * so a held object can be solved back into wrist space. */
    static Quaternionf reach(Map<String,Quaternionf> joints,Quaternionf spine,float lift,
                             int side,Vector3f point,float shoulder){
        var socket=spine.transform(new Vector3f(shoulder*side,9.85F,.12F)).add(0,11.4F+lift,0);
        var relative=new Vector3f(point).sub(socket);
        keep(relative,1.45F,8.76F);
        var elbow=arm(relative,side);
        String name=side>0?"right":"left";
        joints.put("arm_"+name,new Quaternionf(spine).conjugate().mul(elbow.upper));
        joints.put("fore_"+name,new Quaternionf(elbow.upper).conjugate().mul(elbow.lower));
        return elbow.lower;
    }

    /** A stage mark in model coordinates, including the ankle offset. */
    public static void plant(Map<String,Quaternionf> joints,float lift,int side,
            float x,float y,float z,float pitch){
        leg(joints,new Foot(x,y,z,pitch),lift,side,side>0?"right":"left");
    }

    private static Limb arm(Vector3f target,int side){
        return solve(target,new Vector3f(.72F*side,-1,.67F),
            new Vector3f(0,-4.73F,-.12F),new Vector3f(0,-4.05F,-.24F));
    }

    static Limb solve(Vector3f target,Vector3f outward,Vector3f start,Vector3f end){
        float distance=target.length();
        var axis=new Vector3f(target).div(distance);
        float along=(distance*distance+start.lengthSquared()-end.lengthSquared())/(2*distance);
        float bend=(float)Math.sqrt(Math.max(0,start.lengthSquared()-along*along));
        outward.fma(-outward.dot(axis),axis);
        if(outward.lengthSquared()<1E-6F){
            outward.set(0,0,1).cross(axis);
            if(outward.lengthSquared()<1E-6F)outward.set(1,0,0);
        }
        var joint=outward.normalize(bend).fma(along,axis);
        return new Limb(new Quaternionf().rotationTo(start,joint),
            new Quaternionf().rotationTo(end,new Vector3f(target).sub(joint)));
    }

    private static float hip(Foot foot,int side){
        float x=foot.x-2.07F*side;
        float sq=x*x+foot.z*foot.z;
        return hip(foot.y,sq);
    }

    static float hip(float ankle,float sq){
        return ankle+(float)Math.sqrt(Math.max(19,10.065F*10.065F-sq))-11.7F;
    }

    static float span(float lift){return 3.47F+Math.max(0,-lift)*.20F;}

    static float first(FencingPass.Motion m,GuardPose a,GuardPose b,float dx,float dz){
        float priority=Math.abs(dx)>Math.abs(dz)?dx:-dz*(b.step()>=0?1:-1);
        if(Math.abs(priority)<1)priority=b.step()>=0?1:-1;
        return SlipLine.firstFoot(m,a,b,dx,dz,priority);
    }

    private static Foot foot(FencingPass.Motion m,boolean lead,float height,int side,FencingGround floor){
        var from=m.start(lead);
        var to=m.end(lead);
        var a=from.pose();
        var b=to.pose();
        float raw=m.stride(lead);
        // First move the foot on the advancing side. Keep the other
        // planted in world coordinates until the new support takes over.
        float dx=(to.x()-from.x())/height,dz=(to.z()-from.z())/height;
        float priority=first(m,a,b,dx,dz);
        float delay=side*priority>0?0:.5F;
        float stride=Math.clamp((raw-delay)*2,0,1);
        float f=stride*stride*(3-2*stride);
        float t=m.travel(lead);
        float x=dx*(f-t)+side*span(mix(LowBrace.stance(a),LowBrace.stance(b),f));
        float z=dz*(f-t)-side*mix(a.step(),b.step(),f);
        float raise=mix(a.step()*side>=0?a.raised():0,b.step()*side>=0?b.raised():0,m.paired()?f:t);
        float air=Math.max(0,mix(a.lift(),b.lift(),t));
        float travel=(float)Math.hypot(dx,dz)+Math.abs(a.step()-b.step())*.47F;
        float step=(float)Math.sin(Math.PI*stride)*Math.min(2.65F,travel*.29F);
        float soil=0;
        if(floor!=FencingGround.FLAT){
            float p=sole(from,side,height,floor),q=sole(to,side,height,floor);
            float contact=floor.sole(m.x(lead)+x*height,m.z(lead)+z*height,height);
            if(Float.isFinite(p) && Float.isFinite(q) && Float.isFinite(contact)){
                soil=mix(p,q,f);
                // Free the toe before climbing. Put weight on the new
                // level first, then let the trailing heel come through.
                step+=Math.abs(p-q)*4*f*(1-f)*.69F;
                step=Math.max(step,contact-soil-raise-air);
            }
        }
        return new Foot(x,1.62F+air+raise+step+soil,z,Math.min(37,raise*3+step*6),soil);
    }

    private static float sole(FencingPass.Side frame,int side,float height,FencingGround floor){
        var k=frame.pose();
        return floor.sole(frame.x()+side*span(LowBrace.stance(k))*height,
            frame.z()-side*k.step()*height,height);
    }

    static boolean planted(FencingPass.Motion m,boolean lead,float height,FencingGround floor){
        if(floor==FencingGround.FLAT)return true;
        for(int sign=-1;sign<=1;sign+=2){
            float p=sole(m.start(lead),sign,height,floor),q=sole(m.end(lead),sign,height,floor);
            if(!Float.isFinite(p) || !Float.isFinite(q) || Math.abs(p-q)*height>8.01F)return false;
            Foot sole=foot(m,lead,height,sign,floor);
            if(!Float.isFinite(floor.sole(m.x(lead)+sole.x*height,m.z(lead)+sole.z*height,height)))return false;
        }
        return true;
    }

    private static void leg(Map<String,Quaternionf> pose,Foot foot,float lift,int side,String suffix){
        var ankle=new Vector3f(foot.x-2.07F*side,foot.y-11.7F-lift,foot.z);
        float horizontal=(float)Math.hypot(ankle.x,ankle.z);
        float max=(float)Math.sqrt(Math.max(.01F,10.07F*10.07F-ankle.y*ankle.y));
        if(horizontal>max){ankle.x*=max/horizontal;ankle.z*=max/horizontal;}
        keep(ankle,1.57F,10.07F);
        var limb=solve(ankle,new Vector3f(.35F*side,.14F,-1),
            new Vector3f(0,-5.79F,0),new Vector3f(0,-4.29F,0));
        pose.put("leg_"+suffix,limb.upper);
        pose.put("shin_"+suffix,new Quaternionf(limb.upper).conjugate().mul(limb.lower));
        pose.put("foot_"+suffix,new Quaternionf(limb.lower).conjugate().mul(r(-foot.roll,-11*side,0)));
    }
}
