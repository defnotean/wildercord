package dev.wildercord.client.hollowbell;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.world.hollowbell.HollowBell;
import dev.wildercord.world.hollowbell.Peal;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public final class HollowBellRenderer extends EncounterRenderer<HollowBell> {
    public HollowBellRenderer(EntityRendererProvider.Context context) {
        super(context,"hollow_bell",.94F,1.32F);
    }

    @Override protected void animate(HollowBell e,View s,float partial) {
        float age=e.elapsed(partial);
        var plan=Peal.of(e.move(),e.secondPhase());
        s.glow=.44F+.18F*Mth.cos(s.ageInTicks*.061F);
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
