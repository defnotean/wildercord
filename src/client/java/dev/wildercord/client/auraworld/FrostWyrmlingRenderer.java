package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.FrostWyrmling;
import dev.wildercord.aura.world.Glacier;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.aura.world.FrostWyrmlingRules.*;

public final class FrostWyrmlingRenderer extends EncounterRenderer<FrostWyrmling> {
    public FrostWyrmlingRenderer(EntityRendererProvider.Context context) {
        super(context,"frost_wyrmling",0.99F,1.65F);
    }

    @Override protected void animate(FrostWyrmling e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        float lift=rise(move,t);
        s.glow=.45F+.16F*Mth.sin(s.ageInTicks*.18F);
        s.gaze=lift;
        var form=Glacier.of(move,e.fierce());
        if(form!=null){
            s.action=BeastRig.beat(form,t);
            s.gaze=move==TAIL?0:.33F;
            if(e.fierce())s.glow+=.26F;
        } else if(lift<1) {
            s.action=new BeastRig.Action("bed",s.ageInTicks*.05F,1-lift*lift*(3-2*lift));
        } else if(move==SPRAWL || move==DAZED || move==RECOVER) {
            s.action=new BeastRig.Action("open",.84F+.08F*Mth.sin(t*.3F),Math.min(1,t/3));
            s.glow*=.33F;
        } else if(move!=WATCH && move!=RISE && move!=BED) {
            int tell=Math.max(1,e.tell());
            s.action=BeastRig.move(move,t,tell);
            if(move==POUNCE && t>tell) s.offset=(float)hop(t-tell);
            if(move==SHELL || move==ICEFALL || move==BREATH) s.glow=.71F+.22F*Mth.sin(t*.65F);
            if(move==BREATH && t>=tell){
                s.gaze=0;
                s.glow=.86F+.1F*Mth.sin(t*.92F);
            }
        }
    }
}
