package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectSparring;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.client.auraworld.PracticeSteel;
import dev.wildercord.folk.Speech;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** Keep the original garment rig and its animated floor contact. The
 * face, linen and fingertips are drawn at the final head and cuff
 * transforms, including during the bow into a private conversation. */
public final class AtTheStone {
    private AtTheStone(){}
    private static final RenderStateDataKey<Turn> KEY=RenderStateDataKey.create(()->"wildercord:west_court");
    private static final Identifier PIXEL=Wildercord.id("textures/entity/aura/haze.png");
    private record Turn(int school,int seat,int wrist,float ticks,boolean bare,@Nullable SpeakingPose actor,
                        PracticeSteel.@Nullable Hand steel){}
    public static void capture(SectMember m,LivingEntityRenderState v){
        if(v.distanceToCameraSq>22*22 || m.matchStart()!=0 || m.isSleeping() || m.person().rank!=m.rank())return;
        if(!SectSparring.onPlatform(m.seat()) && (m.school()!=MastersRules.EMBER ||
                m.person()!=SectCast.WANDERER && m.person()!=SectCast.INSTRUCTOR))return;
        var pose=StreetVoices.pose(m,v.bodyRot,m.seat());
        boolean paused=m.betweenPasses() && SectSparring.onPlatform(m.seat());
        if(paused && pose==null)pose=PracticeGesture.waitForPartner(m.seat(),v.ageInTicks);
        if(pose==null && m.wrist()==0)return;
        boolean bare=switch(m.duty()){
            case SPEAK,APOLOGIZE,SCOLD,WATCH,VIGIL,WAIT,LISTEN,SOCIAL,BOW->true;
            default->false;
        };
        v.setData(KEY,new Turn(m.school(),m.seat(),m.wrist(),v.ageInTicks,bare,pose,
            paused?new PracticeSteel.Hand(m.school(),m.practice(0),false):null));
    }
    private record Body(BedrockGeoRig rig,String base,float age,String action,float seconds,float weight){
        Matrix4f joint(String name,Map<String,Quaternionf> links){
            return rig.posedSocket(name,links,base,age,action,seconds,weight);
        }
        Quaternionf angle(String name){return joint(name,Map.of()).getNormalizedRotation(new Quaternionf());}
        Quaternionf local(String name,Quaternionf parent){
            return new Quaternionf(parent).conjugate().mul(angle(name));
        }
    }
    private static SpeakingPose nursing(float t){
        double breath=sin(t*.078);
        return new SpeakingPose(Speech.Mouth.CLOSED,SpeakingPose.Action.COVER,.94,.54+.086*breath,.17,
            .03,.44,0,.27,.16,-.45,.083,.25,.19,-.217,.12);
    }
    // Ruan Xia cradles her right hand continuously between words, even
    // when someone else is speaking. Both marks travel with her ribs.
    static void support(Map<String,Quaternionf> links,Quaternionf spine,double tug,boolean wrapped){
        float slide=(float)tug;
        var right=new Vector3f(.119F+.37F*slide,3.27F+.91F*slide,-4.68F-.337F*slide);
        var left=new Vector3f(right).add(-1.128F+.55F*slide,-.858F+.844F*slide,wrapped?-1.814F:-1.526F);
        for(int side:CrownWorkshop.PAIR){
            var mark=(side>0?right:left).rotate(spine).add(0,14.18F,0);
            dev.wildercord.aura.world.FencerFit.reach(links,spine,side,mark);
            String k=side>0?"right":"left";
            var upper=new Quaternionf(spine).mul(links.get("arm_"+k));
            var fore=new Quaternionf(upper).mul(links.get("fore_"+k));
            links.put("hanging_"+side,new Quaternionf(upper).conjugate().rotateX(-.143F).rotateZ(.038F*side));
            if(side<0){
                var palm=new Quaternionf(fore).conjugate().mul(spine)
                    .rotateZ(2.037F-.19F*slide).rotateX(-.146F).rotateY(.221F);
                links.put("hand_left",palm);
                links.put("linen_cuff_l",new Quaternionf(fore).conjugate().rotateX(-.087F).rotateZ(-.157F));
            }
        }
    }
    private static Map<String,Quaternionf> solve(Body body,SpeakingPose pose,boolean free,Turn shot){
        var original=body.angle("body");
        var links=new HashMap<String,Quaternionf>();
        var spine=free?pose.spine(new Quaternionf(original)):original;
        var target=pose.head(body.angle("head"));
        links.put("head",new Quaternionf(spine).conjugate().mul(target));
        if(!free)return links;
        links.put("body",new Quaternionf(body.angle("root")).conjugate().mul(spine));
        if(shot.steel!=null){
            for(int side:CrownWorkshop.PAIR)
                dev.wildercord.aura.world.FencerFit.reach(links,spine,side,PracticeGesture.aim(pose,shot.seat,side));
            return links;
        }
        if(shot.seat==13 && (shot.wrist!=0 || pose.action()==SpeakingPose.Action.COVER)){
            double quiet=.54+.086*sin(shot.ticks*.078);
            double pull=pose.action()==SpeakingPose.Action.COVER?pose.cue():quiet-.13*pose.response();
            support(links,spine,quiet+(pull-quiet)*pose.mix(),shot.wrist==2);
            return links;
        }
        for(int side:CrownWorkshop.PAIR){
            String name=side==1?"right":"left";
            var reach=pose.aim(new Vector3f(side*6.55F,12.42F,-.4F),0,side);
            if(pose.action()==SpeakingPose.Action.COVER){
                // The good hand slides from the cuff to the grip. The
                // injured wrist stays turned in against the ribs.
                float tug=(float)pose.cue();
                reach.set(side==1?1.074F:-1.429F,side==1?16.95F+tug:17.09F+2.34F*tug,
                    side==1?-5.814F:-7.163F-.33F*tug);
            }
            var upper="arm_"+name;var lower="fore_"+name;
            dev.wildercord.aura.world.FencerFit.reach(links,spine,side,reach);
            float mix=(float)pose.mix();
            links.put(upper,body.local(upper,original).slerp(links.get(upper),mix));
            links.put(lower,body.local(lower,body.angle(upper)).slerp(links.get(lower),mix));
        }
        return links;
    }
    private static FairPaint at(FairPaint d,Matrix4f bone){
        return d.push(bone.m30(),bone.m31(),bone.m32()).rotate(bone.getNormalizedRotation(new Quaternionf()));
    }
    static void cloth(FairPaint d,boolean wrapped,boolean inner,double tug,double bend,boolean fingers){
        if(wrapped){
            d.push(0,1.21,-.038).lean(.096);
            d.box(0,0,0,4.69,1.75,4.907,0xbda992);
            for(int s:CrownWorkshop.PAIR){
                d.box(0,.54*s,0,4.753,.571,4.986,0xf4e6c8);
                d.box(0,.302*s,-2.495,4.763,.177,.19,0xdbccae);
            }
            d.box(2.256,.283,-.31,.906,.867,1.281,0xf6efdb);
            d.pop();
        }else if(inner && tug>.02){
            d.push(0,2.222-1.24*tug,0).lean(.12*tug);
            d.box(0,0,0,4.638,.32+.86*tug,4.788,0x812335);
            d.box(0,-.379*tug,0,4.72,.24,4.836,0xf4bf56);
            d.pop();
        }
        if(!fingers)return;
        for(int i=0;i<4;i++){
            d.push((i-1.5)*.709,-.639,-1.281).tip(-bend*(.789+i*.099));
            d.box(0,-.694,-.271,.694,1.118,.816,(i&1)==0?0xf2af92:0xfad1a5);
            d.box(0,-1.24,-.31,.644,.354,.866,0xd1866b);
            d.pop();
        }
    }
    public static boolean submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector,
            BedrockGeoRig mesh,Identifier skin,String base,float age,String action,float seconds,float weight,
            String kit,int shades,int light,int overlay){
        var shot=v.getData(KEY);
        if(shot==null)return false;
        var body=new Body(mesh,base,age,action,seconds,weight);
        var acting=shot.actor;
        boolean bare=shot.bare && (kit==null || kit.isEmpty());
        if(acting==null && bare)acting=nursing(shot.ticks);
        if(acting==null){
            if(shot.wrist==2){
                var grip=body.joint("grip_right",Map.of());
                collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(PIXEL),(pose,ink)->{
                    var d=new FairPaint(pose,ink,true);d.lit(light);
                    cloth(at(d,grip).scale(.62,.86,.63),true,true,0,0,false);d.pop();
                });
            }
            return false;
        }
        var role=acting;
        var bones=solve(body,role,bare,shot);
        var head=body.joint("head",bones);
        var wrist=body.joint("grip_right",bones);
        if(shot.steel!=null && bare)
            PracticeSteel.present(shot.steel,wrist,PracticeGesture.show(role),stack,collector,light,overlay);
        var face=role.face(shot.seat==13?0:shot.seat==16?1:2);
        boolean cover=role.action()==SpeakingPose.Action.COVER;
        boolean hand=shot.steel==null && shot.school==MastersRules.EMBER && shot.seat==13 && bare;
        double quiet=.54+.086*sin(shot.ticks*.078);
        double pull=hand && (cover || shot.wrist!=0)?
            quiet+((cover?role.cue():quiet-.13*role.response())-quiet)*role.mix():0;
        int detail=v.distanceToCameraSq<13*13?2:1;
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->mesh.performance(bones,base,age,action,seconds,weight,kit,shades,pose,ink,light,overlay));
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(PIXEL),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            if(SectSparring.onPlatform(shot.seat) && !(shot.seat==13 && shot.school==MastersRules.EMBER))
                face.court(at(d,head),shot.school,shot.seat,shot.ticks,detail);
            else face.pupil(at(d,head),shot.seat,shot.ticks,detail);
            d.pop();
            if(shot.wrist==2 || hand){
                double bend=cover?.22+role.cue()*.34:role.cue()*1.52;
                cloth(at(d,wrist).scale(.62,.86,.63),shot.wrist==2,hand,pull,bend,hand && detail==2);
                d.pop();
            }
        });
        return true;
    }
}
