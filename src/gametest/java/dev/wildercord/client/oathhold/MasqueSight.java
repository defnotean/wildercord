package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.minecraft.client.Minecraft;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Project a visitor's sight lines into the dancer's frame. A ray
 * can cross a leaning staff even when the shaft sits outside the eye
 * in a head-on portrait. Use the same crowned mask and grip as submit. */
public final class MasqueSight {
    private MasqueSight(){}
    /** Read the actual joint pose between two clock samples on the
     * same render thread. A listener should never inherit the jaw. */
    public static int checkFace(Minecraft mc,int id){
        if(!(mc.level.getEntity(id) instanceof OathholdCitizen who))return 0;
        var line=StreetVoices.current(id);
        if(line==null || line.actor.getId()!=id && !line.cue.reacts(id))return 0;
        int from=line.ms();
        var pose=MasquePose.measure(who,.5F).speaking();
        int to=line.ms();
        if(pose==null || from<0 || from>to || to-from>9 || line!=StreetVoices.current(id))return 0;
        var mouth=pose.mouth();
        if(line.actor!=who){
            if(!dev.wildercord.folk.Speech.Mouth.CLOSED.equals(mouth))
                throw new AssertionError("listener mouthing "+line.line.key()+" "+mouth);
            return 2;
        }
        for(int ms=from;ms<=to;ms++){
            if(!line.line.mouth(ms).equals(mouth))continue;
            return 1 | (mouth.open()>.18?4:0) | (mouth.teeth()>.72?8:0) | (mouth.round()>.57?16:0)
                | (mouth.open()==0?32:0);
        }
        throw new AssertionError("voice clock "+line.line.key()+" "+from+".."+to+" mouth "+mouth);
    }
    public static double read(Minecraft mc,int id){
        if(!(mc.level.getEntity(id) instanceof OathholdCitizen actor)
            || actor.mask()==null || mc.player==null)throw new AssertionError("no dancer");
        var p=MasquePose.measure(actor,1);
        float rad=(float)Math.toRadians(p.yaw()-180);
        var tip=p.top().rotateY(rad);
        var camera=mc.player.getEyePosition().subtract(actor.position()).toVector3f().rotateY(rad);
        var joints=p.joints();
        var body=joints.get("body");
        var neck=new Vector3f(0,11.01F,0).rotate(body).add(0,14.18F+p.lift(),0);
        var head=new Quaternionf(body).mul(joints.get("head"));
        double gap=10;
        // Both edges of each pupil and the two ends of the mouth.
        for(int side:new int[]{-1,1}){
            float centre=(1.838F+.113F*(p.part().id()%4))*.76F;
            for(float x:new float[]{centre-.427F,centre,centre+.427F,.816F}){
                var point=new Vector3f(x*side,x==.816F?1.813F:3.29F,-3.72F)
                    .rotate(head).add(neck).mul(p.size()/16);
                double a=point.x-tip.x-(point.y-tip.y)*p.lead();
                double b=point.z-tip.z-(point.y-tip.y)*p.pitch();
                double dx=camera.x-point.x-(camera.y-point.y)*p.lead();
                double dz=camera.z-point.z-(camera.y-point.y)*p.pitch();
                double t=Math.clamp(-(a*dx+b*dz)/Math.max(1e-7,dx*dx+dz*dz),0,1);
                gap=Math.min(gap,Math.hypot(a+dx*t,b+dz*t));
            }
        }
        System.out.printf(java.util.Locale.ROOT,"COPPER reading yaw %.2f body %.2f toward %.2f glance %.2f stride %.2f clearance %.4f%n",
            p.yaw(),actor.yBodyRot,actor.getYRot(),p.glance(),p.stride(),gap);
        return gap;
    }
}
