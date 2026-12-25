package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.EmberHerd;
import dev.wildercord.aura.world.WildDance;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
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

    private final BeastRig runner=new BeastRig("ember_deer");

    private static final class Glade extends View {
        EmberHerd tracks=EmberHerd.EMPTY;
        double clock;
    }

    @Override public View createRenderState() { return new Glade(); }

    @Override protected AABB cullingBounds(AshenStag e,float partial) {
        var box=super.cullingBounds(e,partial);
        var herd=e.tracks();
        if(herd.deer().isEmpty())return box;
        var start=herd.deer().getFirst().origin();
        return box.minmax(new AABB(start,start).inflate(28,4,28));
    }

    @Override public void submit(View s,PoseStack stack,SubmitNodeCollector out,CameraRenderState camera) {
        super.submit(s,stack,out,camera);
        if(s.deathTime>0 || s.isInvisible)return;
        var glade=(Glade)s;
        for(var deer:glade.tracks.deer()){
            float t=(float)(glade.clock-deer.start());
            int lead=deer.lead()?HERD_TELL:7;
            if(t < -lead || through(t-1))continue;
            var at=deer.position(Math.max(0,t));
            float phase=t<0?(t+lead)/lead:1;
            float stride=(t<0?t*.22F:t)+(float)deer.offset()*2;
            float fade=Math.clamp((float)(2*HERD_WIDTH/DEER_SPEED+1-t)/3,0,1);
            int opacity=(int)((t<0?30+96*phase:212)*fade);
            int color=deer.lead()?0xFFFFFF:0xFFBF86;
            stack.pushPose();
            stack.translate(at.x-s.x,at.y-s.y-(1-phase)*.54,at.z-s.z);
            runner.ghost(stack,out,deer.yaw(),deer.lead()?.89F:.78F,stride,(opacity<<24)|color);
            stack.popPose();
        }
    }

    @Override protected void animate(AshenStag e,View s,float partial) {
        Glade state=(Glade)s;
        state.tracks=e.tracks();
        state.clock=e.level().getGameTime()+(double)partial;
        int move=e.move();
        float t=e.elapsed(partial);
        float lift=rise(move,t);
        s.glow=e.kindled()?.86F+.14F*Mth.sin(s.ageInTicks*.3F):.28F+.56F*lift+.12F*Mth.sin(s.ageInTicks*.08F);
        var form=WildDance.glade(move,e.kindled());
        if(form!=null) {
            s.action=BeastRig.beat(form,t);
            return;
        }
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
