package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.Belfry;
import dev.wildercord.aura.world.DrownedBellWarden;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.aura.world.BellWardenRules.*;

public final class BellWardenRenderer extends EncounterRenderer<DrownedBellWarden> {
    public BellWardenRenderer(EntityRendererProvider.Context context) {
        super(context,"drowned_bell_warden",1.01F,1.58F);
    }

    @Override protected void animate(DrownedBellWarden e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        float lift=rise(move,t);
        s.glow=(e.cracked()?.96F:.61F)+.14F*Mth.sin(s.ageInTicks*.13F);
        s.gaze=.37F+.63F*lift;
        var form=Belfry.of(move,e.cracked());
        if(form!=null) {
            s.action=BeastRig.beat(form,t);
        } else if(lift<1) {
            s.action=new BeastRig.Action("bed",s.ageInTicks*.05F,1-lift*lift*(3-2*lift));
        } else if(move==STUCK || move==DAZED || move==RECOVER) {
            s.action=new BeastRig.Action("open",.84F+.08F*Mth.sin(t*.3F),Math.min(1,t/3));
            s.glow*=.53F;
        } else if(move!=WATCH && move!=RISE && move!=KNEEL) {
            int tell=Math.max(1,e.tell());
            s.action=BeastRig.move(move,t,tell);
            if(move==CHARGE && t>tell) {
                s.walking=true;
                s.action=new BeastRig.Action("m7",.93F,.56F);
            }
        }
    }
}
