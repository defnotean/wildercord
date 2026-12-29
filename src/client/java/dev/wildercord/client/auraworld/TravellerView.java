package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.*;
import dev.wildercord.aura.world.RoadForm.Kind;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.GuardPose.*;

/** Keep the actor, the blade and its prospective arc on a single time
 * sample. Geometry callbacks only see a captured frame, never the mob. */
public final class TravellerView {
    private static final RenderStateDataKey<Frame> FRAME=RenderStateDataKey.create(()->"wildercord:travelling_arms");
    private static final GuardPose WALK=READY.body(-2,6,-1,-.2F,.6F,0).lead(1,-8,0,27,-17,14).free(-1,-8,-1);
    private static final GuardPose SIT=SEATED.body(-11,8,4,-8,6,0).lead(2,-6,-3,88,-3,66).free(2,-6,-4);
    private static final GuardPose KNEE=KNEEL.body(-19,24,-13,-6.3F,5,0).lead(4,-5,-4,53,-28,9).free(2,-5,-5);

    private record Frame(RoadForm.Figure who,RoadForm form,float yaw,float time,float deflect,boolean drawn,long guard,RoadRecovery stop,RoadGuard meeting){}
    private final Map<String,BedrockGeoRig> mesh=new HashMap<>();
    private final Map<String,Identifier> skins=new HashMap<>();
    private final Map<SwordMesh,MasterBlade> arms=new HashMap<>();

    public static void capture(RoadCombat ai,LivingEntityRenderState v,float partial,long gameTime,boolean drawn){
        if(v.isUpsideDown || v.isInvisible){
            v.setData(FRAME,null);
            return;
        }
        var move=ai.current();
        float t=gameTime-ai.start()-1+partial;
        if(v.deathTime>0 || move!=null && t>move.length+1)move=null;
        float rebound=ai.recoil()<0?100:gameTime-ai.recoil()-1+partial+RoadGuard.advance(ai.guardContact());
        v.setData(FRAME,new Frame(ai.figure(),move,ai.yaw(),t,rebound,drawn,0,move==null?null:ai.recovery(),
            rebound>=-1 && rebound<6?ai.reception():null));
    }

    // Client extraction only. Several views of one check share its solved
    // contact and footprints. No value holds the actor or their world.
    private record Lesson(int code,long start,long hands,RoadForm form,RoadRecovery stop){}
    private static final WeakHashMap<SectMember,Lesson> LESSONS=new WeakHashMap<>();
    public static void captureLesson(SectMember m,LivingEntityRenderState v,float partial){
        long start=m.matchStart();
        int code=m.matchCode();
        if(start==0 || !SectCompany.lesson(code)){
            if(!LESSONS.isEmpty())LESSONS.remove(m);
            return;
        }
        long hands=m.lessonHands();
        var pass=LESSONS.get(m);
        if(pass==null || pass.code!=code || pass.start!=start || pass.hands!=hands ||
                pass.form.actor.school()!=m.school() || pass.form.actor.seat()!=m.seat()){
            var form=SectCompany.move(m,code);
            var stop=hands==0?LessonTouch.recovery(form,code):LessonGuard.recovery(form,LessonGuard.check(hands));
            pass=new Lesson(code,start,hands,form,stop);
            LESSONS.put(m,pass);
        }
        var form=pass.form;
        float t=m.level().getGameTime()-start-1+partial;
        if(t>form.length+3)return;
        v.setData(FRAME,new Frame(form.actor,form,m.getYRot(),t,99,true,hands,pass.stop,null));
    }

    public static boolean present(LivingEntityRenderState v){return v.getData(FRAME)!=null;}

    private static float ease(float value){float u=Math.clamp(value,0,1);return u*u*(3-2*u);}
    private static FighterRig.Pose body(Frame f,LivingEntityRenderState v){
        var who=f.who;
        if(f.stop!=null)return f.stop.frame(f.time);
        if(f.form!=null)return f.form.frame(f.time,true);
        float age=v.ageInTicks;
        var waiting=f.drawn?who.waiting():WALK;
        float run=Math.clamp(v.walkAnimationSpeed*1.85F,0,1);
        float breathing=Mth.sin(age*(who.kind()==Kind.CROWN?.083F:.121F));
        var a=waiting;
        float stride=Mth.sin(v.walkAnimationPos*.682F);
        float step=Mth.cos(v.walkAnimationPos*.682F);
        float feet=step*4.4F*run+(1-run)*a.step();
        float swing=stride*run;
        var rest=a.body(a.lean()+breathing*1.6F-run*5,a.turn()+swing*7,a.bank()+swing*4,
            a.lift()+breathing*.39F+run*.27F,feet,Math.abs(swing)*2.35F)
            .lead(a.x(),a.y()+breathing*.48F,a.z()+swing*(f.drawn?1.7F:4.93F),
                a.bearing()-swing*5,a.incline()+breathing*3,a.edge())
            .free(a.offX(),a.offY(),a.offZ()-swing*4.71F);
        GuardPose to=rest;
        float blend=0;
        if(v instanceof AuraFighterRenderState s){
            if(s.guard>0){to=who.guard();blend=s.guard;}
            if(s.windup>0){to=HIGH;blend=s.windup;}
            if(s.stagger>0){to=STAGGER;blend=s.stagger;}
            if(s.dash>0){
                to=run>.36F?DRAW.body(-41,-34,-18,-3,5,1).lead(5,-4,3,144,12,69):CROUCH;
                blend=s.dash;
            }
            if(s.bow>0){to=SALUTE.body(-33,-8,0,-.7F,1,0);blend=s.bow;}
            if(s.sit>0){to=SIT;blend=s.sit;}
            if(s.yield>0){to=KNEE;blend=s.yield;}
        }
        if(f.meeting!=null && v.deathTime<=0
                && v instanceof AuraFighterRenderState s && s.guard>0 && s.stagger<=0 && s.yield<=0)
            return f.meeting.frame(f.deflect);
        if(f.meeting==null && f.deflect>=0 && f.deflect<6){
            to=PARRY;
            blend=1-ease(f.deflect/7);
        }
        if(v.hasRedOverlay && blend<.1F){
            to=SLIP;
            blend=v instanceof AuraFighterRenderState s?s.hurt*.52F:.34F;
        }
        if(v.deathTime>0){to=SEATED;blend=ease(v.deathTime/9);}
        var pose=FighterRig.pose(RoadForm.rest(rest,to,ease(blend)),true,who.scale(),who.weapon(),true);
        float rad=(float)Math.PI/180;
        var turns=pose.joints();
        turns.get("head").rotateY(-Mth.clamp(v.yRot,-54,54)*rad)
            .rotateX(-Mth.clamp(v.xRot,-43,43)*rad);
        if(!f.drawn && run<.1F)turns.put("cape",new Quaternionf().rotationX((-6+breathing*3)*rad));
        return pose;
    }

    public void draw(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        var f=v.getData(FRAME);
        if(f==null)return;
        var name=f.who.rig();
        boolean far=v.distanceToCameraSq>31*31;
        var rig=mesh.computeIfAbsent(far?name+"_d":name,k->BedrockGeoRig.load(
            Wildercord.id("models/entity/folk/"+name+".geo.json"),
            Wildercord.id("animations/entity/folk/"+name+".animation.json"),far));
        var texture=skins.computeIfAbsent(name,k->Wildercord.id("textures/entity/folk/"+name+".png"));
        drawRig(v,stack,collector,rig,texture);
    }

    public void drawRig(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector,
                        BedrockGeoRig rig,Identifier texture){
        var f=v.getData(FRAME);
        boolean far=v.distanceToCameraSq>31*31;
        var steel=arms.computeIfAbsent(f.who.weapon(),MasterBlade::bake);
        var pose=body(f,v);
        int light=v.lightCoords;
        int overlay=OverlayTexture.pack(OverlayTexture.u(0),OverlayTexture.v(v.hasRedOverlay));
        float unit=v.scale*f.who.scale()/16;
        stack.pushPose();
        try{
            RenderCompat.rotateDegrees(stack,Axis.YP,180-(f.form==null?v.bodyRot:f.yaw));
            if(v.deathTime>0)RenderCompat.rotateDegrees(stack,Axis.ZP,82*ease((v.deathTime-4)/14));
            stack.scale(unit,unit,unit);
            if(f.drawn){
                steel.submit(stack,collector,pose.weapon(),0,-1,light,overlay);
                if(!far){
                    float alpha=f.form==null?.48F:.96F;
                    steel.submit(stack,collector,pose.weapon(),1,(int)(255*alpha)<<24|0xffffff,light,overlay);
                    float check=LessonGuard.check(f.guard);
                    if(f.form!=null && (check<0 || f.time<check) && (f.stop==null || f.time<f.stop.time()))
                        arc(f,steel,pose.weapon(),stack,collector);
                    if(check>=0 && f.time>=check && f.time<check+LessonGuard.HOLD){
                        var edge=LessonGuard.point(steel.mesh(),LessonGuard.vertex(f.guard));
                        if(edge!=null)MasterFlourish.cross(stack,collector,pose.weapon().transformPosition(edge),
                            f.time-check,f.who.school(),.64F,2);
                    }
                    if(f.stop==null && f.meeting==null && f.deflect>=0 && f.deflect<6)
                        MasterFlourish.cross(stack,collector,pose.weapon().transformPosition(
                            new Vector3f(0,0,-steel.reach()*.57F)),f.deflect,f.who.school(),.9F,3);
                }
            }
            stack.translate(0,pose.lift(),0);
            var kit=f.drawn?"":"kit_case";
            var joints=f.drawn?RoadGrip.fit(pose,f.form,f.time,f.stop):pose.joints();
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(texture),
                (root,buffer)->rig.articulated(joints,kit,0,root,buffer,light,overlay,-1));
        }finally{stack.popPose();}
    }

    private static void arc(Frame f,MasterBlade blade,Matrix4f edge,PoseStack stack,SubmitNodeCollector collector){
        if(MagicQuality.bladeTrails==MagicQuality.Trails.OFF)return;
        var form=f.form;
        float t=f.time;
        var step=form.sample(t);
        float before=form.launch-t;
        float after=t-form.finish;
        if(after>4)return;
        boolean spare=MagicQuality.others==MagicQuality.Level.MINIMAL
            || MagicQuality.bladeTrails==MagicQuality.Trails.SUBTLE;
        if(before>0 && before<10 && !MagicQuality.reducedFlash && !spare){
            float light=ease((10-before)/4)*ease(before/2);
            var camera=new Matrix4f(stack.last().pose()).invert().transformPosition(new Vector3f());
            int color=switch(f.who.kind()){
                case TEACHER -> 0xb3ece3;
                case CROWN -> 0x79dfbd;
                case HUNTER -> 0xca90fe;
            };
            for(int i=0;i<2;i++){
                var aim=form.relative(form.contact+i-1,step);
                blade.intent(stack,collector,aim,color,0xfffbe7,light*(i==1?.49F:.18F),camera);
            }
        }
        float load=ease(1-before/Math.max(1,form.launch))*ease(1+before/5);
        var history=new ArrayList<Matrix4f>();
        if(before<2){
            int n=spare?4:11;
            for(int i=n;i>0;i--)history.add(form.relative(t-i*2.88F/n,step));
        }
        float force=Math.max(0,1-Math.abs(t-form.contact)*.27F)*.53F;
        var trace=new MasterFlourish.Trace(load,t-form.contact,force,List.copyOf(history));
        MasterFlourish.practice(stack,collector,edge,f.who.school(),blade.reach(),trace,t,
            f.who.practice()?.24F+.17F*f.who.grade():
            f.who.kind()==Kind.HUNTER?.44F:f.who.kind()==Kind.CROWN?.72F:.78F);
    }
}
