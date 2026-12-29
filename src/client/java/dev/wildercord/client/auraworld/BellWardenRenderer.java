package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.Belfry;
import dev.wildercord.aura.world.DrownedBellWarden;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.aura.world.BellWardenRules.*;

public final class BellWardenRenderer extends EncounterRenderer<DrownedBellWarden> {
    static final float SIZE=1.01F;

    public BellWardenRenderer(EntityRendererProvider.Context context) {
        super(context,"drowned_bell_warden",SIZE,1.58F);
    }

    @Override protected AABB cullingBounds(DrownedBellWarden e,float partial) {
        var box=super.cullingBounds(e,partial);
        return e.move()==COVER?box.inflate(COVER_FAR,6,COVER_FAR):box;
    }

    static BeastRig.Action cover(float ticks,int tell,float reach,float height) {
        float t=BedrockGeoRig.strikeTime(ticks,Math.max(1,tell));
        // Match both release beats in bell_steps. In between, further
        // changes in spectator or challenger position have no effect.
        float blend=Mth.clamp(Math.min((t-.79F)/.21F,(2.39F-t)/.20F),0,1);
        float amount=blend*blend*(3-2*blend)*16/SIZE;
        var offset=new BedrockGeoRig.Shift("bell",0,height*amount,(3.5F-reach)*amount);
        return new BeastRig.Action("cover",t,Mth.clamp(ticks/3,0,1),offset);
    }

    static BeastRig.Action lodged(float ticks) {
        return new BeastRig.Action("stuck",Mth.clamp(ticks,0,STUCK_TICKS)/20,1);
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
            if(move==HAMMER && t>=form.contact(form.beats().size()-1))
                s.action=new BeastRig.Action(s.action.clip(),s.action.seconds(),1);
        } else if(lift<1) {
            s.action=new BeastRig.Action("bed",s.ageInTicks*.05F,1-lift*lift*(3-2*lift));
        } else if(move==COVER) {
            var mark=e.landing();
            s.yaw=mark.z();
            s.action=cover(t,e.tell(),mark.x(),mark.y());
        } else if(move==TOLL) {
            var strike=BeastRig.move(move,t,e.tell());
            s.action=new BeastRig.Action("ring",strike.seconds(),strike.weight());
        } else if(move==STUCK) {
            s.action=lodged(t);
            s.glow*=.53F;
        } else if(move==DAZED || move==RECOVER) {
            s.action=new BeastRig.Action("open",1.05F+.05F*Mth.sin(t*.3F),Math.min(1,t/3));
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
