package dev.wildercord.client.cartographer;

import dev.wildercord.world.cartographer.GlassCartographer;
import dev.wildercord.world.cartographer.Survey;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.world.cartographer.CartographerRules.*;

public final class GlassCartographerRenderer extends EncounterRenderer<GlassCartographer> {
    public GlassCartographerRenderer(EntityRendererProvider.Context context) {
        super(context,"glass_cartographer",0.934F,1.23F);
    }

    @Override protected void animate(GlassCartographer e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        s.glow=(e.secondPhase()?.87F:.62F)+.11F*Mth.sin(s.ageInTicks*.15F);
        if(move!=IDLE) {
            s.action=BeastRig.beat(Survey.animation(move,e.secondPhase()),t);
            s.gaze=.62F+.38F*Math.clamp(t/tell(move),0,1);
        }
    }
}
