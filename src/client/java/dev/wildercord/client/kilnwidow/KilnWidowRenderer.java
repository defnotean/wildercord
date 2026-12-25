package dev.wildercord.client.kilnwidow;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.world.kilnwidow.KilnWidow;
import dev.wildercord.world.kilnwidow.Firing;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public final class KilnWidowRenderer extends EncounterRenderer<KilnWidow> {
    public KilnWidowRenderer(EntityRendererProvider.Context context) {
        super(context,"kiln_widow",1.01F,1.66F);
    }

    @Override protected void animate(KilnWidow e,View s,float partial) {
        float age=e.elapsed(partial);
        var plan=Firing.of(e.move(),e.secondPhase());
        s.glow=.51F+.19F*Mth.sin(s.ageInTicks*.53F);
        s.gaze=e.secondPhase()?1:.66F;
        if(plan==null)return;
        s.yaw=-(float)Math.toDegrees(e.aim());
        int i=plan.current(age);
        float charge=1-Mth.clamp((plan.contact(i)-age)/plan.beats().get(i).warning(),0,1);
        s.action=BeastRig.beat(plan,age);
        s.glow=Math.min(1,s.glow+charge*.48F);
        s.gaze=.51F+charge*.49F;
        float recover=age-plan.contact(i);
        if(recover>9) {
            float w=Math.min(1,Math.min((recover-9)/5,(plan.duration()-age)/6));
            s.action=new BeastRig.Action("open",.85F,Math.max(0,w));
            s.glow*=.52F;
        }
    }
}
