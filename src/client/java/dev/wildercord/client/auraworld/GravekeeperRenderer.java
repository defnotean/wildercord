package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.WildDance;
import dev.wildercord.aura.world.Gravekeeper;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.aura.world.SwordTombRules.*;

public final class GravekeeperRenderer extends EncounterRenderer<Gravekeeper> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("gravekeeper"),"main");

    public GravekeeperRenderer(EntityRendererProvider.Context context) {
        super(context,"gravekeeper",.98F,.91F);
    }

    @Override protected void animate(Gravekeeper e,View state,float partial) {
        int move=e.move();
        float elapsed=e.elapsed(partial);
        state.glow=.74F+.14F*Mth.sin(state.ageInTicks*.14F);
        var form=WildDance.tomb(move,e.tell());
        if(form!=null) {
            state.action=BeastRig.beat(form,elapsed);
            return;
        }
        int warning=switch(move) {
            case GUARD -> GUARD_TICKS;
            case LISTEN -> LISTEN_TELL;
            case VERDICT -> VERDICT_CROUCH+VERDICT_LEAP;
            case HANDS -> HANDS_TELL;
            case RAMPART -> RAMPART_TELL;
            default -> e.tell();
        };
        if(move==IDLE || move==RECOVER) return;
        if(move==LOST || move==WALLED || move==BROKEN) {
            state.action=new BeastRig.Action("open",.72F+.09F*Mth.sin(elapsed*.23F),Math.min(1,elapsed/4));
            state.glow=.31F;
            return;
        }
        if(move==GUARD) {
            state.action=new BeastRig.Action("m3",.76F,Math.min(1,elapsed/4));
            state.gaze=.34F;
        } else {
            if(move==HANDS && elapsed>HANDS_TELL) elapsed%=HANDS_EVERY;
            state.action=BeastRig.move(move,elapsed,warning);
            state.glow+=.2F*Math.clamp(elapsed/Math.max(1,warning),0,1);
        }
    }
}
