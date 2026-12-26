package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.compat.CullableEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import dev.wildercord.combat.ClipChange;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

/** Presentation-only state for independent encounter AIs. The render
 * pass uses only the snapshot collected on the main thread. */
public abstract class EncounterRenderer<T extends Mob> extends CullableEntityRenderer<T,EncounterRenderer.View> {
    public static class View extends LivingEntityRenderState {
        public float yaw,scale,glow,gaze,opacity,offset,roll,pitch;
        public BeastRig.Action action;
        public BeastRig model;
        public boolean hit,walking;
        private ClipChange.From from;
    }

    // View instances are recycled across mobs. Each real actor keeps
    // its own unprefixed clip times, including when two share a renderer.
    private final java.util.Map<T,ClipChange> transitions=new java.util.WeakHashMap<>();
    private final BeastRig model;
    private final float scale;

    protected EncounterRenderer(EntityRendererProvider.Context context,String stem,float scale,float shadow) {
        super(context);
        model=new BeastRig(stem);
        this.scale=scale;
        shadowRadius=shadow;
    }

    protected abstract void animate(T entity,View state,float partial);

    @Override protected AABB cullingBounds(T e,float partial) {
        return super.cullingBounds(e,partial).inflate(2,1.86,2);
    }

    @Override public View createRenderState() { return new View(); }

    @Override public void extractRenderState(T e,View s,float partial) {
        super.extractRenderState(e,s,partial);
        s.yaw=Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot);
        s.deathTime=e.deathTime>0?e.deathTime+partial:0;
        s.hit=e.hurtTime>0;
        s.walking=e.walkAnimation.speed(partial)>.06F;
        s.scale=scale;
        s.glow=.75F;
        s.gaze=s.opacity=1;
        s.offset=s.roll=s.pitch=0;
        s.action=null;
        s.model=model;
        animate(e,s,partial);
        if(s.deathTime>0) {
            float t=Math.min(1,s.deathTime/19);
            s.action=new BeastRig.Action("die",t,Math.min(1,t*3));
            s.glow*=1-t;
            s.gaze*=1-t;
            s.offset-=t*.48F;
        }
        var action=s.action;
        s.from=transitions.computeIfAbsent(e,ignored->new ClipChange()).advance(
            s.ageInTicks,s.walking,action==null?null:action.clip(),
            action==null?0:action.seconds(),action==null?0:action.weight());
    }

    @Override public void submit(View s,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera) {
        super.submit(s,stack,collector,camera);
        if(s.isInvisible || s.scale<=.001F) return;
        stack.pushPose();
        stack.translate(0,s.offset,0);
        if(s.roll!=0) dev.wildercord.client.compat.RenderCompat.rotateDegrees(stack,com.mojang.math.Axis.ZP,s.roll);
        if(s.pitch!=0) dev.wildercord.client.compat.RenderCompat.rotateDegrees(stack,com.mojang.math.Axis.XP,s.pitch);
        s.model.submit(stack,collector,s.lightCoords,s.yaw,s.scale,s.hit,s.walking,
            s.ageInTicks,s.action,s.glow,s.gaze,s.opacity,s.from);
        stack.popPose();
    }
}
