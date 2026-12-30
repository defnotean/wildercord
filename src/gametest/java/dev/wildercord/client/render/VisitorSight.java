package dev.wildercord.client.render;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.StreetGlance;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class VisitorSight {
    private VisitorSight(){}
    public static void check(OathholdCitizen actor,Player guest,boolean seated){
        var state=new LivingEntityRenderState();
        state.x=actor.getX();state.y=actor.getY();state.z=actor.getZ();
        state.ageInTicks=actor.tickCount;
        state.bodyRot=actor.yBodyRot;
        FolkPortrait.extract(actor,state,1);
        var watch=state.getData(VisitorGaze.KEY);
        if(seated){
            var hands=dev.wildercord.client.oathhold.LaneHands.pose(actor,state,1);
            if(hands==null || !"study".equals(hands.motion()) || hands.mix()<.99F)
                throw new AssertionError("Lost the book during a greeting "+hands+" wave "+actor.waveTick());
        }
        if(watch==null || StreetGlance.visitor(actor.streetGlance())!=guest.getId()
                || watch.seated()!=seated || watch.fade()<.99)
            throw new AssertionError("Missing listener "+watch+" cue "+actor.streetGlance());
        var relative=guest.getEyePosition().subtract(actor.position());
        if(watch.relative().distanceToSqr(relative)>.0001)throw new AssertionError("Missed eyes "+watch.relative());
        double facing=Math.toDegrees(Math.atan2(-relative.x,relative.z));
        float angle=Mth.wrapDegrees((float)facing-watch.bearing());
        if(Math.abs(angle)>(seated?32:38))throw new AssertionError("Wrong bearing "+watch+" angle "+angle);
        System.out.println("SPARE PAGE attentive "+FolkPortrait.displayedRig(state)+" "+watch+" angle "+angle);
    }
}
