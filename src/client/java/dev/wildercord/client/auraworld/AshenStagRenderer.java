package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.AshenStag;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.aura.world.AshenStagRules.*;

public final class AshenStagRenderer extends EncounterRenderer<AshenStag> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("ashen_stag"),"main");

    public AshenStagRenderer(EntityRendererProvider.Context context) {
        super(context,"ashen_stag",1.065F,1.4F);
    }

    @Override protected void animate(AshenStag e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        float lift=rise(move,t);
        s.glow=e.kindled()?.86F+.14F*Mth.sin(s.ageInTicks*.3F):.28F+.56F*lift+.12F*Mth.sin(s.ageInTicks*.08F);
        if(move==STALK) s.glow*=.31F;
        if(lift<1) {
            s.action=new BeastRig.Action("bed",s.ageInTicks/20,1-lift*lift*(3-2*lift));
            s.gaze=.23F+.77F*lift;
        } else if(move==STAGGER || move==STUCK || move==RECOVER) {
            s.action=new BeastRig.Action("open",.79F+.09F*Mth.sin(t*.27F),Math.min(1,t/4));
        } else if(move==STALK) {
            s.walking=true;
            s.action=new BeastRig.Action("m15",.74F,.59F);
        } else if(move!=WATCH && move!=RISE && move!=BED) {
            if((move==CHARGE || move==RUSH) && t>e.tell()+1) {
                s.walking=true;
                s.action=new BeastRig.Action("m7",.78F,.36F);
            } else {
                s.action=BeastRig.move(move,t,e.tell()>0?e.tell():9);
            }
        }
    }
}
