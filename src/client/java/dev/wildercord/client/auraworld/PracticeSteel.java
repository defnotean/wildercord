package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.DiscipleForm;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SwordMesh;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** The school swords are separate forged meshes, driven by the exact
 * settled hand rather than an item slot. Every sample, including the
 * historic ones, respects the floor. */
public final class PracticeSteel {
    private PracticeSteel(){}
    private static final MasterBlade[][] ARMORY=new MasterBlade[MastersRules.SCHOOLS][4];

    public record Hand(int school,DiscipleForm.Stroke stroke,boolean moving) {}

    private static Matrix4f grip(BedrockGeoRig model,MasterBlade blade,Hand hand,String idle,
                                 float clock,String clip,float seconds,float blend){
        int seat=hand.stroke.form().pupil().ordinal();
        Matrix4f wrist=model.socket("kit_steel",idle,clock,clip,seconds,blend);
        // The authored grip points up +Y. The forged steel points down -Z.
        float length=1+(seat%5-2)*.012F;
        float breadth=1+((seat*3)%7-3)*.039F;
        wrist.rotateX(Mth.HALF_PI).rotateZ(Mth.HALF_PI+(seat%7-3)*.113F);
        wrist.scale(1,breadth,length);
        return blade.contact(wrist);
    }

    private static MasterBlade trainer(Hand hand){
        int id=Math.floorMod(hand.school,MastersRules.SCHOOLS);
        int grade=hand.stroke.grade();
        var blade=ARMORY[id][grade];
        if(blade==null)ARMORY[id][grade]=blade=MasterBlade.bake(SwordMesh.practice(id,grade));
        return blade;
    }

    /** While speaking the right hand has the hilt. Tip out to the open
     * side, away from the partner. Keep the grade and hand offset of the
     * same weapon and avoid the moving-cut accents during a demonstration. */
    public static Matrix4f lowered(Matrix4f grip,int seat,float show){
        float raise=Mth.clamp(show,0,1);
        return new Matrix4f().translation(grip.m30(),grip.m31(),grip.m32())
            .rotateY(-.694F-.094F*(seat-12)-.15F*raise)
            .rotateX(-.517F+.46F*raise)
            .rotateZ((seat%7-3)*.113F-.37F*raise)
            .scale(1,1+((seat*3)%7-3)*.039F,1+(seat%5-2)*.012F);
    }
    public static void present(Hand hand,Matrix4f wrist,float show,PoseStack stack,
                               SubmitNodeCollector collector,int light,int overlay){
        var blade=trainer(hand);
        var grip=blade.contact(lowered(wrist,hand.stroke.form().pupil().ordinal(),show));
        blade.submit(stack,collector,grip,0,-1,light,overlay);
        int alpha=(int)(255*(.11F+.69F*hand.stroke.force()));
        blade.submit(stack,collector,grip,1,(alpha<<24)|0xffffff,light,overlay);
    }

    public static void draw(Hand hand,BedrockGeoRig model,PoseStack poses,SubmitNodeCollector collector,
                            String idle,float clock,String clip,float seconds,float weight,
                            float age,double distance,int light,int overlay){
        var s=hand.stroke;
        int id=Math.floorMod(hand.school,MastersRules.SCHOOLS);
        var blade=trainer(hand);
        var tip=grip(model,blade,hand,idle,clock,clip,seconds,weight);
        blade.submit(poses,collector,tip,0,-1,light,overlay);
        if(distance>30*30)return;
        float force=s.force();
        float diff=s.offset();
        float span=s.duration()*(.105F-.066F*force)*Math.clamp(s.wake(),.86F,1.12F);
        boolean cutting=hand.moving && weight>.44F && diff> -span-3 && diff<4;
        float flare=cutting?Math.max(0,1-Math.abs(diff)/4):0;
        int alpha=(int)(255*Math.min(1,.11F+.69F*force+.4F*flare));
        blade.submit(poses,collector,tip,1,(alpha<<24)|0xffffff,light,overlay);
        if(!cutting || distance>22*22 || MagicQuality.bladeTrails==MagicQuality.Trails.OFF)return;
        var frames=new ArrayList<Matrix4f>();
        int n=MagicQuality.others==MagicQuality.Level.MINIMAL?3:5+Math.round(6*force);
        float from=Math.max(0,diff);
        float tail=Math.min(diff+span,(3.5F+4.5F*force)*s.wake()+from);
        if(tail>from)for(int i=n;i>0;i--){
            float earlier=Mth.lerp(i/(float)n,from,tail);
            float blend=Mth.clamp(weight*s.weight(earlier)/s.weight(),0,1);
            frames.add(grip(model,blade,hand,idle,clock-earlier/20,clip,s.seconds(earlier),blend));
        }
        float load=diff<0?Math.max(0,1-Math.abs(diff+.6F)/(span+2))*(.31F+.66F*force):0;
        var trace=new MasterFlourish.Trace(load,diff,flare*(.14F+.86F*force),List.copyOf(frames));
        MasterFlourish.practice(poses,collector,tip,id,blade.reach(),trace,age,force);
    }
}
