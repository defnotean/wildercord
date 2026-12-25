package dev.wildercord.client.wildlife;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.wildlife.ShrineCat;
import dev.wildercord.wildlife.ShrineKata;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** The trial guise falls away when a guardian yields. The familiar
 * companion model and its loaf, sit and taming actions are unaffected. */
final class GuardianCatRenderer extends EncounterRenderer<ShrineCat> {
    private final BeastRig hearth=new BeastRig("guardian_odie");
    private final BeastRig chime=new BeastRig("guardian_freya");
    private final BeastRig dusk=new BeastRig("guardian_kuro");

    GuardianCatRenderer(EntityRendererProvider.Context context) {
        super(context,"guardian_yuki",.79F,.58F);
    }

    @Override protected void animate(ShrineCat cat,View s,float partial) {
        int id=cat.kata();
        float t=cat.kataAge(partial);
        boolean second=ShrineKata.late(id);
        switch(cat.variant()){
            case ODIE -> {s.model=hearth;s.scale=.85F;}
            case FREYA -> {s.model=chime;s.scale=.76F;}
            case KURO -> {s.model=dusk;s.scale=.92F;}
            default -> {}
        }
        if(s.nameTagAttachment!=null)
            s.nameTagAttachment=s.nameTagAttachment.add(0,cat.variant()==dev.wildercord.wildlife.ShrineCatRules.Variant.ODIE?.34:.13,0);
        s.glow=.34F+.12F*Mth.sin(s.ageInTicks*.12F);
        s.gaze=.91F;
        var form=ShrineKata.of(cat.variant(),id);
        if(form==null)return;
        s.action=BeastRig.beat(form,t);
        var i=form.current(t);
        var remaining=form.contact(i)-t;
        float ready=Mth.clamp(1-remaining/form.beats().get(i).warning(),0,1);
        if(remaining<0)ready=Mth.clamp(1+remaining/5,0,1);
        s.glow=Mth.clamp(s.glow+(second?.59F:.39F)*ready,0,1);
        if(cat.variant()==dev.wildercord.wildlife.ShrineCatRules.Variant.KURO && remaining>1){
            s.opacity=1-.48F*Mth.sin(ready*Mth.PI);
        }
    }
}
