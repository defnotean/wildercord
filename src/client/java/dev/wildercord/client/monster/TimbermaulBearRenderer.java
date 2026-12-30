package dev.wildercord.client.monster;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.monster.TimbermaulBear;
import dev.wildercord.monster.TimberRake;
import dev.wildercord.monster.TimberMotion;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.monster.TimbermaulRules.*;

/** Timbermaul pitches about the hind legs and opens the left or
 * right shoulder independently. Long poses hold their planted contact. */
public final class TimbermaulBearRenderer extends EncounterRenderer<TimbermaulBear> {
    public TimbermaulBearRenderer(EntityRendererProvider.Context context) {
        super(context,"timbermaul_bear",TimberRake.SCALE,1.46F);
    }

    @Override protected void animate(TimbermaulBear e,View s,float partial) {
        int move=e.move(),tell=e.tell();
        float t=e.since(partial);
        s.gaze=(e.roused()?.92F:.69F)+Mth.cos(t*.22F)*.079F;
        s.glow=.42F+.15F*Mth.sin(s.ageInTicks*.1F);
        if(move==IDLE)return;
        var pose=TimberMotion.read(move,e.side(),tell,t,e.roused());
        if(move==DAZED)s.roll=6*Mth.sin(t*.78F);
        if(move==CHARGE && t>=tell)s.walking=true;
        if(move==ROAR)s.glow+=.37F*pose.weight();
        s.action=new BeastRig.Action(pose.clip(),pose.time(),pose.weight());
    }
}
