package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.LanternBearer;
import dev.wildercord.aura.world.LanternCarry;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;

import static dev.wildercord.aura.world.LanternBearerRules.*;

public final class LanternBearerRenderer extends EncounterRenderer<LanternBearer> {
    public LanternBearerRenderer(EntityRendererProvider.Context context) {
        super(context,"lantern_bearer",LanternCarry.SIZE,0.81F);
    }

    @Override protected boolean shouldRenderEntity(LanternBearer e,Frustum frustum,double x,double y,double z,float partial) {
        return e.move()!=DORMANT && !e.unseen() && superShouldRenderEntity(e,frustum,x,y,z,partial);
    }

    @Override protected int getBlockLightLevel(LanternBearer e,BlockPos pos) { return 15; }

    @Override protected void animate(LanternBearer e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        float lift=rise(move,t);
        s.offset=-3.23F*(1-lift);
        s.glow=e.roused()?.98F:.78F+.2F*Mth.sin(s.ageInTicks*.16F);
        if(move==FADE) {
            float k=t/FADE_TICKS;
            s.opacity=Math.clamp(Math.max(1-k/.3F,(k-.6F)/.4F),.18F,1);
        } else if(move==LIGHTS_OUT) {
            s.opacity=lightsSolid(t);
        }
        var pose=LanternCarry.motion(move,t,e.tell(),e.roused());
        if(pose!=null){
            BedrockGeoRig.Shift correction=null;
            if(move==WISPS){
                var delta=LanternCarry.orbit(pose,t,e.tell(),e.roused(),s.yaw);
                correction=new BedrockGeoRig.Shift("beacon",(float)delta.x,(float)delta.y,(float)delta.z);
            }
            s.action=new BeastRig.Action(pose.clip(),pose.seconds(),pose.weight(),correction);
        }
        s.gaze=switch(move){
            case BACKSWEEP -> 0;
            case REAP,FLARE,BREATH -> .38F;
            case RECOVER,SNAGGED -> .62F;
            default -> s.gaze;
        };
        if(e.deathTime>0) s.opacity*=Math.clamp(1-(e.deathTime+partial-6)/14,0,1);
    }
}
