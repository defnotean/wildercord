package dev.wildercord.client.auraworld;

import dev.wildercord.aura.MastersArtAnimation;
import dev.wildercord.aura.world.LessonGuard;
import dev.wildercord.aura.world.LessonHands;
import dev.wildercord.aura.world.SectCompany;
import dev.wildercord.client.MastersArtPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;

/** Classic pose fallback for a single accepted, server-timed lesson.
 * No input sampling, entity scan, item substitution or other combat. */
public final class PracticeReturn {
    private PracticeReturn(){}
    public static void capture(Avatar player,AvatarRenderState state,float partial){
        var teacher=LessonGuard.teacher(player);
        if(teacher==null || player.isPassenger() || player.isUsingItem() || !player.isAlive())return;
        var item=player.getMainHandItem();
        if(!item.isEmpty() && !item.is(ItemTags.SWORDS))return;
        long signal=teacher.lessonHands();
        var form=SectCompany.move(teacher,teacher.matchCode());
        float tick=player.level().getGameTime()-teacher.matchStart()-1+partial;
        boolean left=player.getMainArm()==HumanoidArm.LEFT;
        boolean slim=state.skin!=null && state.skin.model()==PlayerModelType.SLIM;
        var origin=player.getPosition(partial);
        var instructor=teacher.getPosition(partial);
        float facing=(float)Math.toDegrees(Math.atan2(origin.x-instructor.x,instructor.z-origin.z));
        var point=LessonGuard.place(form,instructor,teacher.getYRot(),signal);
        LessonHands.Target target=null;
        float x=0,y=0;
        if(point!=null && !item.isEmpty() && state.scale>0){
            target=LessonHands.target(point,origin,facing,left,state.scale);
            // Same projected point as the master, independent of the
            // player's free camera and the hand's narrower lens.
            var camera=LessonHands.target(point,player.getEyePosition(partial),player.getViewYRot(partial),left,1);
            double pitch=Math.toRadians(player.getViewXRot(partial));
            double c=Math.cos(pitch),s=Math.sin(pitch);
            int fov=Minecraft.getInstance().options.fov().get();
            double factor=Math.tan(Math.toRadians(35))/Math.tan(Math.toRadians(fov*.5))
                /Math.max(.15,camera.ahead()*c-camera.up()*s);
            x=(float)(camera.right()*factor);
            y=(float)((camera.up()*c+camera.ahead()*s)*factor);
        }
        var hold=LessonHands.hold(form,signal,tick,state.isCrouching,slim,target,x,y);
        if(hold==null)return;
        var turn=MastersArtAnimation.facing(state.bodyRot,state.yRot,state.xRot,facing,0,hold.pose().weight());
        state.bodyRot=turn.bodyYaw();
        state.yRot=turn.headYaw();
        state.setData(MastersArtPose.FRAME,new MastersArtPose.Frame(hold.pose(),left,0,0,
            hold.tilt(),teacher.matchStart(),-100-form.cut.ordinal()));
    }
}
