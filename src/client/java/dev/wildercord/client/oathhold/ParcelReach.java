package dev.wildercord.client.oathhold;

import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** Bend both elbows to the parcel. At a short doorstep the elbow stays
 * against the ribs. At arm's length the body inclines from the waist.
 * No changes to the feet, the length of the sleeve, or its pivot. */
public final class ParcelReach {
    private ParcelReach(){}

    private static Quaternionf rotation(Matrix4f frame){
        return frame.getNormalizedRotation(new Quaternionf()).normalize();
    }
    private static Vector3f at(Matrix4f frame){
        return frame.getTranslation(new Vector3f());
    }
    private static Quaternionf local(Quaternionf parent,Quaternionf world){
        return new Quaternionf(parent).conjugate().mul(world).normalize();
    }
    private static Quaternionf turn(Quaternionf current,Vector3f old,Vector3f target){
        return new Quaternionf().rotationTo(old,target).mul(current).normalize();
    }

    public static Map<String,Quaternionf> fit(BedrockGeoRig mesh,String base,float age,String clip,
            float sec,float blend,float scale,double right,double forward,double height,boolean giving){
        float contact=(float)(ParcelPass.ease((sec-.37)/.51)*ParcelPass.ease((2.01-sec)/.47));
        if(contact<=0 || scale<=0)return Map.of();
        Matrix4f root=mesh.optionalSocket("root",base,age,clip,sec,blend);
        Matrix4f chest=mesh.optionalSocket("body",base,age,clip,sec,blend);
        if(chest==null || root==null)return Map.of();
        var joints=new HashMap<String,Quaternionf>(8);
        var torso=local(rotation(root),rotation(chest));
        float tilt=(float)(.024+.247*ParcelPass.ease((forward-.439)/.391));
        joints.put("body",torso.slerp(new Quaternionf().rotationX(-tilt),contact));
        var body=rotation(mesh.posedSocket("body",joints,base,age,clip,sec,blend));
        float pixels=16/scale;
        for(int side:new int[]{1,-1}){
            String tail=side==1?"_right":"_left";
            String sleeve="arm"+tail,forearm="fore"+tail,hand="grip"+tail;
            if(mesh.optionalSocket(forearm,base,age,clip,sec,blend)==null)return Map.of();
            var a=mesh.posedSocket(sleeve,joints,base,age,clip,sec,blend);
            var b=mesh.posedSocket(forearm,joints,base,age,clip,sec,blend);
            var c=mesh.posedSocket(hand,joints,base,age,clip,sec,blend);
            Vector3f shoulder=at(a),upper=at(b).sub(shoulder),lower=at(c).sub(at(b));
            float u=upper.length(),v=lower.length();
            if(min(u,v)<.01F)return Map.of();
            // The giver's fingers hold the flanks of the napkin. The
            // receiver turns both wrists up under its unoccupied middle.
            var aim=new Vector3f((float)(right+side*(giving?.172:.091)),
                (float)(height-(giving?.062:.112)),(float)(-forward+(giving?.153:.152))).mul(pixels);
            var line=aim.sub(shoulder);
            float reach=clamp(line.length(),abs(u-v)+.012F,u+v-.014F);
            if(line.lengthSquared()<.001F)return Map.of();
            line.normalize();
            float along=(u*u+reach*reach-v*v)/(2*reach);
            var pole=new Vector3f(side*.482F,-1,.27F);
            pole.fma(-line.dot(pole),line);
            if(pole.lengthSquared()<.001F)pole.set(line.z,0,-line.x);
            Vector3f elbow=pole.normalize(sqrtPositive(u*u-along*along)).fma(along,line);
            var arm=rotation(a);
            var fore=rotation(b);
            var nextUpper=turn(arm,upper,elbow);
            var nextLower=turn(fore,lower,line.mul(reach).sub(elbow));
            // Interpolate local rotations, keeping the hand on its own forearm.
            joints.put(sleeve,local(body,arm).slerp(local(body,nextUpper),contact));
            joints.put(forearm,local(arm,fore).slerp(local(nextUpper,nextLower),contact));
            var palm=new Quaternionf().rotationZYX(side*(giving?.14F:-.24F),-side*.178F,.86F);
            joints.put(hand,local(fore,rotation(c)).slerp(local(nextLower,palm),contact));
        }
        return joints;
    }
    private static float sqrtPositive(float v){return (float)sqrt(max(0,v));}
}
