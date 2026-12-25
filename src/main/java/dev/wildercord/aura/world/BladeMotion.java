package dev.wildercord.aura.world;

import java.util.ArrayList;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * A single accepted beat. The final tick goes from the loaded edge to the
 * hard stop. The warning renders future points on that very same path.
 * The follow-through, drawing back and relaxed return do not deal damage.
 */
public record BladeMotion(String method,int code,int id,int tell,int rest,float pitch,int impact) {
    public static BladeMotion of(SwordMaster master,int impact) {
        return new BladeMotion(master.method().id(),master.attackAnimation(),master.technique(),
            master.attackTellTicks(),master.attackActiveTicks()+master.attackRecoveryTicks(),master.attackAimPitch(),impact);
    }

    public SchoolStroke.Action action(float progress) {
        var stance=SwordGrip.school(method);
        var ready=new SwordGrip.Ready(stance.guard(),stance.free());
        var stroke=SchoolStroke.sample(method,ready,code,id,impact-1+Mth.clamp(progress,0,1),tell,rest,pitch);
        if(stroke==null || stroke.body().weight()<.999F)
            throw new IllegalStateException("Missing swing for "+method+" / "+code+" / "+id+" at "+impact);
        return stroke;
    }

    public Matrix4f grip(float progress) {
        var cut=action(progress);
        var chest=CutStep.of(cut).chest(cut.body());
        var blade=SwordMesh.SCHOOL.get(method);
        return blade.contact(SwordGrip.solve(chest,blade,cut.hands(),cut.body().rootYaw()).joint());
    }

    /** Match setupRotations, the 1/16 pixel scale and the handedness flip
     * in MasterRenderer. Apply world translation after the float math. */
    public static Matrix4f axes(float yaw,float scale,boolean left) {
        float k=scale/16;
        return new Matrix4f().rotationY((180-yaw)*Mth.DEG_TO_RAD).scale(left?k:-k,k,k);
    }

    public BladeSweep sweep(float yaw,float scale,boolean left) {
        var frames=new ArrayList<Matrix4f>(25);
        var facing=axes(yaw,scale,left);
        for(int i=0;i<=24;i++) frames.add(new Matrix4f(facing).mul(grip(i/24F)));
        return new BladeSweep(SwordMesh.SCHOOL.get(method),frames,scale);
    }
}
