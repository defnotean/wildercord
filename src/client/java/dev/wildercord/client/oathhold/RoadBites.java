package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.folk.RoadCompany;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** The hands and the food are solved in one body frame. A wide-shouldered
 * miller and a narrow surveyor both bring the tip to their own mouth. */
final class RoadBites {
    private RoadBites(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final RenderStateDataKey<Serving> BITE=RenderStateDataKey.create(()->"wildercord:road_bite");
    private record Serving(boolean soup,double time,int side,double character){}
    private record Rig(BedrockGeoRig mesh,String base,float age,Map<String,Quaternionf> joints){
        Matrix4f at(String name){return mesh.posedSocket(name,joints,base,age,null,0,0);}
        boolean has(String name){return mesh.optionalSocket(name,base,age,null,0,0)!=null;}
    }
    static void capture(LivingEntity e,LivingEntityRenderState v){
        if(v.distanceToCameraSq>21*21 || e.isSleeping() || v.walkAnimationSpeed>.13F)return;
        long start=RoadCompany.supper(e);
        boolean soup=start>=0;
        var cloth=RoadCompany.lunch(e);
        if(!soup && cloth==null)return;
        if(!soup)start=cloth.served();
        double time=start<0?-1:e.level().getGameTime()-start+(v.ageInTicks-(int)v.ageInTicks);
        int seed=e.getUUID().hashCode();
        v.setData(BITE,new Serving(soup,time,(seed&7)==1?-1:1,(seed>>>6&15)/15.));
    }

    private static Vector3f origin(Matrix4f m){return m.getTranslation(new Vector3f());}
    private static Quaternionf angle(Matrix4f m){return m.getNormalizedRotation(new Quaternionf()).normalize();}
    private static Quaternionf local(Quaternionf parent,Quaternionf abs){
        return new Quaternionf(parent).conjugate().mul(abs).normalize();
    }
    private static Quaternionf align(Matrix4f frame,Vector3f old,Vector3f next){
        return new Quaternionf().rotationTo(old,next).mul(angle(frame)).normalize();
    }
    private static float smooth(double n){return (float)RoadLunch.ease(n);}

    private static Vector3f reach(Rig rig,int side,Vector3f target,float tilt){
        String suffix=side>0?"_right":"_left";
        var high=rig.at("arm"+suffix);
        var low=rig.at("fore"+suffix);
        var hand=rig.at("hand"+suffix);
        var upper=origin(low).sub(origin(high));
        var lower=origin(hand).sub(origin(low));
        float a=upper.length(),b=lower.length();
        var line=new Vector3f(target).sub(origin(high));
        float length=clamp(line.length(),abs(a-b)+.07F,a+b-.062F);
        if(a<.1F || b<.1F || line.lengthSquared()<.01F)return origin(hand);
        line.normalize();
        float along=(a*a+length*length-b*b)/(2*length);
        var elbow=new Vector3f(side*.84F,-1,.41F);
        elbow.fma(-elbow.dot(line),line);
        if(elbow.lengthSquared()<.001F)elbow.set(line.z,0,-line.x);
        elbow.normalize((float)sqrt(max(0,a*a-along*along))).fma(along,line);
        var shoulder=align(high,upper,elbow);
        var forearm=align(low,lower,line.mul(length).sub(elbow));
        rig.joints.put("arm"+suffix,local(angle(rig.at("body")),shoulder));
        rig.joints.put("fore"+suffix,local(shoulder,forearm));
        var palm=new Quaternionf().rotationZYX(side*.12F,-side*.46F,tilt);
        rig.joints.put("hand"+suffix,local(forearm,palm));
        return origin(rig.at("hand"+suffix));
    }

    static boolean submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig mesh,
                          Identifier skin,String base,float age,int palette,int light,int overlay){
        var serving=v.getData(BITE);
        if(serving==null)return false;
        var rig=new Rig(mesh,base,age,new HashMap<>(10));
        if(!rig.has("mouth") || !rig.has("hand_left") || !rig.has("hand_right"))return false;
        double t=serving.time;
        int side=serving.side;
        boolean soup=serving.soup;
        int index=t<(soup?44:49)?0:1;
        double drift=(serving.character-.5)*.29;
        double beat=RoadCompany.bite(soup,index);
        double delta=t-beat;
        float lift=smooth((delta+19+drift*8)/16)*smooth((17-delta)/14);
        float blink=(float)(.5+.5*cos(age*2.8+drift));
        float lean=(float)(.13+.03*blink+.035*lift+drift*.14);
        rig.joints.put("body",new Quaternionf().rotationZYX(-side*.028F,(float)(-.071*side+drift*.28),-lean));
        rig.joints.put("head",new Quaternionf().rotationZYX(side*(.04F+.032F*lift),
                (float)(-.14*side*lift+drift*.31),-.29F+.21F*lift+.035F*blink));
        var mouth=origin(rig.at("mouth"));
        var rest=new Vector3f(-side*3.35F,18.62F+.17F*blink,-5.34F);
        if(!soup)rest.add(-side*1.28F,-2.42F+.55F*lift,.95F);
        var left=reach(rig,-side,rest,soup?.64F:.15F);
        var bowl=new Vector3f(left).add(side*.94F,.92F,-.63F);
        var close=new Vector3f(mouth).add(.17F*side,-.18F,-.26F);
        Vector3f aim,tip;
        if(soup){
            tip=new Vector3f(bowl).add(.27F*side,1.39F,.02F).lerp(close,lift);
            var path=new Vector3f(side*.88F,.43F-.73F*lift,-.24F-.25F*lift).normalize(3.16F);
            aim=new Vector3f(tip).add(path);
        }else{
            aim=new Vector3f(side*3.82F,17.73F+.35F*blink,-5.01F);
            if(t<0)aim.add(side*1.17F,-1.5F,-1.06F);
            aim.lerp(new Vector3f(mouth).add(side*1.19F,-1.06F,-1.33F),lift);
            tip=new Vector3f(aim).add(-side*.53F,.81F,-.36F).lerp(close,lift*.82F);
        }
        var wrist=reach(rig,side,aim,soup?.41F:.21F+.29F*lift);
        var joint=new Vector3f(wrist).add(-side*.36F,.16F,-.67F);
        sink.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),(pose,out)->
            mesh.carryingResident(rig.joints,base,age,null,0,0,0,0,"unarmed",palette,pose,out,light,overlay));
        if(t<0)return true;
        double show=smooth((t+1)/6)*smooth(((soup?91:108)-t)/9);
        if(show<.02)return true;
        sink.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.lit(light);
            d.faceLight(true);
            if(soup){
                crock(d,bowl,show,t);
                var tail=new Vector3f(joint).sub(tip).normalize(.97F).add(joint);
                rod(d,0x7a381d,.23,tail.x,tail.y,tail.z,tip.x,tip.y,tip.z);
                oval(d,0xe3ad58,tip.x,tip.y,tip.z,.53,.16,.38,7);
                oval(d,0xb14b29,tip.x,tip.y+.13,tip.z,.35,.1,.24,6);
            }else{
                double portion=smooth((delta+22)/8)*smooth((10-delta)/10)*show;
                if(portion<.01)return;
                d.push(tip.x,tip.y,tip.z).scale(portion).lean(side*.29);
                if(index==0){
                    oval(d,0xd52529,0,0,0,.76,.65,.69,8);
                    oval(d,0xffe7a6,-side*.11,.23,.11,.68,.45,.56,8);
                    d.box(.1,.58,-.13,.15,.12,.19,0x75301f);
                }else{
                    d.box(0,0,0,1.24,.97,.71,0x9e4b22);
                    d.box(0,.032,-.087,1.06,.75,.82,0xffdb8e);
                    d.box(-.26,-.02,-.52,.21,.16,.072,0xd99747);
                }
                d.pop();
            }
        });
        return true;
    }

    private static void crock(FairPaint d,Vector3f at,double size,double t){
        d.push(at.x,at.y,at.z).scale(size);
        turn(d,10,0x633446,0,.01,.042,.79,.22,.95,.58,1.42);
        turn(d,10,0x35817b,.58,1.42,1.13,1.69,1.32,1.69,1.34,1.43);
        turn(d,10,0xffcf8a,1.31,1.71,1.38,1.71,1.38,1.45,1.32,1.43);
        turn(d,10,0x542736,1.33,1.46,.72,1.21);
        d.push(0,1.19-.33*smooth(t/79),0);
        turn(d,10,0xb74a26,0,1.42,.002,.005);
        for(int i=0;i<5;i++){
            double turn=i*4.751;
            d.box(.79*sin(turn),.045,.79*cos(turn),.33,.12,.42,
                    i%2==0?0x86c758:0xffcb53);
        }
        d.pop();
        d.pop();
    }
}
