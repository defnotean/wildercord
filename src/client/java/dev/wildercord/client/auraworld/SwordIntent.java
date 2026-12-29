package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.AuraFighter;
import dev.wildercord.aura.world.BladeMotion;
import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.SwordMaster;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.presentation.SafeColourRules;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * The adversary's intention, visible before damage. A translucent future
 * grip leads the body by several ticks, moving through the same frames
 * which will cut. Its footprint stays in the world if you sidestep.
 * This is gameplay information even with decorative trails turned off.
 */
record SwordIntent(Vec3 target,Vec3 body, float yaw,float remaining,float anchor,float fraction,boolean left,
                   int hue,int silver,@Nullable Preview preview,boolean projectile,float pitch,float eye,List<Double> volleys) {
    static final RenderStateDataKey<SwordIntent> KEY=RenderStateDataKey.create(()->"wildercord:sword_intent");
    record Preview(List<Matrix4f> samples,Matrix4f[] body,boolean wide,List<Vector3f> earth,int hands) {}
    private record Stamp(long start,BladeMotion motion,Vec3 target,float yaw,boolean left,float scale,int steps) {}
    private record Cached(Stamp key,Preview frames,@Nullable Stamp previous) {}
    private static final WeakHashMap<SwordMaster,Cached> CACHE=new WeakHashMap<>();

    private static float ease(float t) {
        t=Mth.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    static void extract(SwordMaster master,AuraFighterRenderState state,float partial) {
        state.setData(KEY,null);
        int impact=master.edgeTick();
        if(impact<=0 || master.attackAnimation()==0 || master.state(AuraFighter.STAGGER)
                || state.isInvisible || state.deathTime>0 || !master.isAlive() || state.isUpsideDown) return;
        var rig=MasterRig.get();
        var blade=MasterBlade.ARSENAL.get(state.method);
        if(rig==null || blade==null) return;
        float remaining=impact-master.attackElapsed(partial);
        int life=master.edgeTell();
        float time=Mth.clamp(1-remaining/Math.max(1,life),0,1);
        float yaw=master.edgeYaw();
        boolean left=master.getMainArm()==HumanoidArm.LEFT;
        Vec3 target=master.edgeFoot();
        Vec3 plantFoot=target;
        long start=master.level().getGameTime()-(long)master.attackElapsed(0);
        var entry=CACHE.get(master);
        Stamp previous=null;
        if(entry!=null && entry.key.start==start && entry.key.motion.id()==master.technique()) {
            previous=entry.key.motion.impact()==impact?entry.previous:entry.key;
        }
        // Replace the last fraction of network interpolation at the plant.
        // Waiting three extra ticks for the body would put the edge behind
        // the announced cut during the sole active tick.
        float root=plant(remaining);
        state.bodyRot=Mth.rotLerp(Math.max(root,ease(time*3.6F)*(remaining>=0?1:root)),state.bodyRot,yaw);
        if(previous!=null && previous.motion.impact()==impact-life) {
            // The server can announce a second beat on the very tick it
            // applies the first. Finish the previous strike before the new
            // turn. Preserve the actual position through contact and hold.
            float age=life-remaining;
            float keep=1-ease((age-.72F)/1.47F);
            if(keep>0) {
                state.bodyRot=Mth.rotLerp(keep,state.bodyRot,previous.yaw);
                plantFoot=previous.target;
                root=Math.max(root,keep);
            }
        }
        if(remaining< -3) return;
        boolean projectile=master.attackAnimation()==MasterAnimationRules.CRESCENT;
        int hue=MagicQuality.safeTelegraphs?SafeColourRules.safe(state.color):state.color;
        int silver=0xffffff-((0xfefefe-(hue&0xfefefe))>>1 & 0x7f7f7f);
        Preview preview=null;
        if(remaining>.17F && remaining<=life && master.state(AuraFighter.WINDUP)) {
            var motion=BladeMotion.of(master,impact);
            int n=MagicQuality.others==MagicQuality.Level.MINIMAL?6:12;
            var key=new Stamp(start,
                motion,target,yaw,left,state.scale,n);
            if(entry==null || !entry.key.equals(key)) {
                entry=new Cached(key,build(master,key,rig,blade),previous);
                CACHE.put(master,entry);
            }
            if(previous==null || life-remaining>.87F) preview=entry.frames;
        }
        state.setData(KEY,new SwordIntent(target,plantFoot,yaw,remaining,root,time,left,hue,silver,preview,projectile,master.attackAimPitch(),
            (master.getEyeHeight()-.45F)*16/state.scale,projectile?master.volley():List.of()));
    }

    /** Place displaced grit, petals and other reactions on real surfaces
     * under the stroke. One set of short vertical clips per commitment,
     * never a terrain query in the render pass or a permanent block edit. */
    private static Preview build(SwordMaster master,Stamp key,MasterRig rig,MasterBlade blade) {
        int n=key.steps;
        var motion=key.motion;
        int impact=motion.impact();
        var frames=new ArrayList<Matrix4f>(n+1);
        for(int i=0;i<=n;i++) frames.add(motion.grip(i/(float)n));
        var cut=motion.action(1);
        var base=rig.sample(rig.clip("idle"),0,rig.newPose());
        var pose=SchoolFootwork.sample(rig,base,motion.code(),motion.id(),impact,cut);
        SchoolGuard.wield(rig,pose,blade,cut.hands(),cut.body().rootYaw());
        pose.scale(rig.sheathHilt,0);
        var body=rig.matrices(pose);
        var suit=MasterDress.of(rig,master.method().id());
        int hands=suit==null || suit.cut==null ? 0 : suit.cut.fit(body);
        Vector3f a=frames.getFirst().transformPosition(new Vector3f(0,0,-blade.reach()));
        Vector3f b=frames.getLast().transformPosition(new Vector3f(0,0,-blade.reach()));
        boolean wide=a.distanceSquared(b)>55;
        var axes=BladeMotion.axes(key.yaw,key.scale,key.left);
        var earth=new ArrayList<Vector3f>();
        for(int i=0;i<=n;i++) {
            float distance=blade.reach()*(wide?.74F+.2F*Mth.sin(i*4.21F):.27F+.7F*i/n);
            var local=frames.get(i).transformPosition(new Vector3f(0,0,-distance));
            local.x+=1.86F*Mth.cos(i*2.4F);
            local.z+=1.65F*Mth.sin(i*2.4F);
            var point=new Vector3f(local.x,0,local.z);
            axes.transformPosition(point);
            var from=key.target.add(point.x,1.18,point.z);
            var hit=master.level().clip(new ClipContext(from,from.add(0,-2.62,0),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,master));
            if(hit.getType()==HitResult.Type.MISS) continue;
            local.y=(float)((hit.getLocation().y-key.target.y)*16/key.scale)+.26F;
            earth.add(local);
        }
        return new Preview(List.copyOf(frames),body,wide,List.copyOf(earth),hands);
    }

    private static float plant(float remaining) {
        return ease((3.5F-remaining)/2.5F)*ease((remaining+3)/2);
    }

    void plantBody(PoseStack stack,AuraFighterRenderState state) {
        float weight=anchor;
        if(weight<=0) return;
        var difference=body.subtract(state.x,state.y,state.z);
        if(difference.lengthSqr()<9)
            stack.translate(difference.x*weight,difference.y*weight,difference.z*weight);
    }

    void draw(AuraFighterRenderState state,PoseStack stack,SubmitNodeCollector collector,
              MasterBlade blade,MasterRig rig,MasterRig.Filter armour,Identifier skin,boolean dressed,boolean helmet,Vec3 viewer,MasterAttire attire,MasterDress suit) {
        if(preview==null) return;
        boolean quiet=MagicQuality.others==MagicQuality.Level.MINIMAL || MagicQuality.reducedFlash;
        var frames=preview.samples;
        int end=frames.size()-1;
        float fade=ease((remaining-.17F)/1.19F)*(.71F+.29F*ease(fraction*1.6F));
        if(fade<.02F) return;
        stack.pushPose();
        stack.translate(target.x-state.x,target.y-state.y,target.z-state.z);
        stack.mulPose(new Matrix4f().rotationY((180-yaw)*Mth.DEG_TO_RAD));
        float scale=state.scale/16F;
        stack.scale(left?scale:-scale,scale,scale);
        float lead=ease((fraction-.1F)/.64F);
        var live=new Vec3(state.x,state.y,state.z);
        var view=viewer.subtract(target);
        var observer=BladeMotion.axes(yaw,state.scale,left).invert().transformPosition(view.toVector3f());
        boolean near=view.lengthSqr()<17;
        float weight=fade*(quiet?.58F:.76F)*(near?.74F:1);

        // A suggestion of hands and shoulders supplies scale and direction
        // to the floating sword. Leave breathing room around the real face.
        // Measure separation at chest height. A camera looking straight down
        // the incoming blade has a clear point but cannot see two torsos.
        // Measuring at the floor overestimates their apparent separation.
        Vec3 displacement=target.subtract(live);
        Vec3 sight=view.subtract(0,1.31*state.scale,0).normalize();
        double lateral=displacement.x*sight.z-displacement.z*sight.x;
        double projected=sight.cross(displacement).lengthSqr();
        double visible=Math.sqrt(.76*lateral*lateral+.24*projected);
        float strength=ease((float)(visible-(near?.41:.21))/.79F);
        if(!quiet && strength>.015F && view.lengthSqr()>3) {
            int tint=AuraFighterRenderer.tint(fade*.49F*strength,silver);
            collector.order(1).submitCustomGeometry(stack,RenderTypes.eyes(suit==null ? skin : suit.skin),
                (pose,buffer)->rig.emit(preview.body,armour,!left,pose,buffer,tint,
                    OverlayTexture.NO_OVERLAY,LightCoordsUtil.FULL_BRIGHT,dressed,helmet,suit==null ? null : suit.worn(preview.hands,suit.figure)));
            // The silhouette must include the school's helmet, shoulder
            // pieces and breastplate, even in a projected pose.
            if(suit==null)attire.combat(state.method,rig,preview.body,stack,collector,LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,AuraFighterRenderer.tint(fade*.35F*strength,silver),1);
        }
        if(preview.wide && !quiet) {
            int first=Math.round((.07F+.41F*lead)*end);
            int chase=Math.round((.48F+.35F*lead)*end);
            if(!near) blade.intent(stack,collector,frames.get(first),hue,silver,.21F*weight,observer);
            blade.intent(stack,collector,frames.get(chase),hue,silver,.38F*weight,observer);
        }
        blade.intent(stack,collector,frames.getLast(),hue,silver,weight,observer);
        MasterFlourish.foreshadow(state,stack,collector,this,blade.reach(),fade,quiet,observer);
        stack.popPose();
    }
}
