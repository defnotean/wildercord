package dev.wildercord.client.ferryman;

import dev.wildercord.world.ferryman.ReedCrownedFerryman;
import dev.wildercord.world.ferryman.Passage;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.world.ferryman.FerrymanRules.*;

public final class FerrymanRenderer extends EncounterRenderer<ReedCrownedFerryman> {
    public FerrymanRenderer(EntityRendererProvider.Context context) {
        super(context,"reed_crowned_ferryman",0.905F,1.67F);
    }

    @Override protected void animate(ReedCrownedFerryman e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        s.glow=(e.secondPhase()?.87F:.62F)+.11F*Mth.sin(s.ageInTicks*.15F);
        if(move!=IDLE) {
            s.action=BeastRig.beat(Passage.animation(move,e.secondPhase()),t);
            s.gaze=.62F+.38F*Math.clamp(t/tell(move),0,1);
        }
    }
}
