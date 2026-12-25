package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.LanternBearer;
import dev.wildercord.aura.world.Barrow;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;

import static dev.wildercord.aura.world.LanternBearerRules.*;

public final class LanternBearerRenderer extends EncounterRenderer<LanternBearer> {
    public LanternBearerRenderer(EntityRendererProvider.Context context) {
        super(context,"lantern_bearer",0.94F,0.81F);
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
        var form=Barrow.of(move,e.roused());
        if(form!=null){
            s.action=BeastRig.beat(form,t);
            s.gaze=move==BACKSWEEP?0:.38F;
            s.offset+=Mth.sin(t*.217F)*.17F;
        } else if(move==LIGHTS_OUT && t>SNUFF_TELL){
            float turn=(t-SNUFF_TELL)%LIGHTS_ROUND-LIGHTS_GONE;
            s.action=BeastRig.move(REAP,Math.max(0,turn),LIGHTS_GLIMMER);
        } else if(move==RECOVER || move==SNAGGED) {
            s.action=new BeastRig.Action("open",.77F+.08F*Mth.sin(t*.3F),Math.min(1,t/3));
            s.gaze*=.62F;
        } else if(move!=WATCH && move!=RISE && move!=BED) {
            s.action=BeastRig.move(move,t,Math.max(1,e.tell()));
        }
        if(e.deathTime>0) s.opacity*=Math.clamp(1-(e.deathTime+partial-6)/14,0,1);
    }
}
