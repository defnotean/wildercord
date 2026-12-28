package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.FencingPass.Motion;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.MethodsAMasters;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.RailLesson;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** The practice suits turn on the axis of the slip. The caller has
 * already moved to the centre of the visitor's mark and turned the
 * whole shed. The loaded, cutting and echo poses share the same rig. */
public final class RiverKnight {
    private RiverKnight(){}
    private static final int CLEAR=OverlayTexture.NO_OVERLAY;
    private record Frame(BedrockGeoRig body,Identifier skin){
        Frame(String rig,boolean far){
            this(BedrockGeoRig.load(Wildercord.id("models/entity/folk/"+rig+".geo.json"),
                Wildercord.id("animations/entity/folk/"+rig+".animation.json"),far),
                Wildercord.id("textures/entity/folk/"+rig+".png"));
        }
    }
    private static final Frame[] rack=new Frame[4];

    public static void submit(PoseStack stack,SubmitNodeCollector out,RailLesson form,float t,int detail){
        boolean north=form.side<0;
        int slot=(north?0:2)+(detail==0?1:0);
        var rig=rack[slot];
        if(rig==null)rack[slot]=rig=new Frame(north?"fallen_crown":"traveller_iron",detail==0);
        var blade=MasterBlade.ARSENAL.get(north?"rime":"iron");
        var m=form.sample(t);
        var pose=form.pose(m,true);
        int light=LightCoordsUtil.pack(13,12);
        stack.pushPose();
        try{
            stack.translate(m.x(true)/16F,0,m.z(true)/16F);
            float unit=form.height/16;
            stack.scale(unit,unit,unit);
            blade.submit(stack,out,pose.weapon(),0,-1,light,CLEAR);
            if(detail>0){
                float shine=clamp(1-abs(form.hit-t)/17,.43F,.97F);
                blade.submit(stack,out,pose.weapon(),1,round(255*shine)<<24|0xffffff,light,CLEAR);
                if(MagicQuality.bladeTrails!=MagicQuality.Trails.OFF)
                    trail(stack,out,form,m,rig,blade,pose.weapon());
            }
            stack.translate(0,pose.lift(),0);
            var mesh=rig.body;
            out.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(rig.skin),
                (root,ink)->mesh.articulated(pose.joints(),"",0,root,ink,light,CLEAR,north?0xffffe0b2:0xffccfaff));
        }finally{stack.popPose();}
    }

    private static Matrix4f at(RailLesson f,float t,Motion relative){
        var m=f.sample(t);
        return f.pose(m,false).weapon().translateLocal((m.x(true)-relative.x(true))/f.height,0,
            (m.z(true)-relative.z(true))/f.height);
    }
    private static void trail(PoseStack stack,SubmitNodeCollector out,RailLesson f,Motion m,
            Frame rig,MasterBlade blade,Matrix4f edge){
        float age=m.time(),delta=age-f.hit;
        if(delta< -17 || delta>8)return;
        boolean simple=MagicQuality.others==MagicQuality.Level.MINIMAL ||
            MagicQuality.bladeTrails==MagicQuality.Trails.SUBTLE;
        boolean north=f.side<0;
        float weight=clamp((17+delta)/6,0,1)*clamp((-delta-3)/3,0,1);
        if(weight>0 && !simple && !MagicQuality.reducedFlash){
            int color=north?0xffa32a:0x43deff;
            var where=new Matrix4f(stack.last().pose()).invert().transformPosition(new Vector3f());
            // The advance impression travels through the same keys.
            // At the flower, two full suits would hide the real hands.
            // Keep the crossing edge and leave the figure to the gallery.
            float preview=f.hit-2.4F+3.9F*clamp((delta+15)/10,0,1);
            blade.intent(stack,out,at(f,preview-.84F,m),color,0xfffcdb,.126F*weight,where);
            blade.intent(stack,out,at(f,preview,m),color,0xfffcdb,.674F*weight,where);
            float x=where.x*f.height+m.x(true),z=where.z*f.height+m.z(true);
            if(abs(x)>37 || z< -24 || z>56){
                var future=f.sample(preview);
                var pose=f.pose(future,true);
                stack.pushPose();
                try{
                    stack.translate((future.x(true)-m.x(true))/f.height,pose.lift(),
                        (future.z(true)-m.z(true))/f.height);
                    out.order(2).submitCustomGeometry(stack,RenderTypes.entityTranslucentEmissive(rig.skin),
                        (root,ink)->rig.body.articulated(pose.joints(),"",0,root,ink,
                            LightCoordsUtil.FULL_BRIGHT,CLEAR,round(19*weight)<<24|color));
                }finally{stack.popPose();}
            }
        }
        int count=simple?4:11;
        var past=new ArrayList<Matrix4f>(count);
        if(delta>=-5 && delta<=6)for(int i=count;i>0;i--)past.add(at(f,age-i*(north?2.23F:2.86F)/count,m));
        var trace=new MasterFlourish.Trace(weight*.57F,delta,0,List.copyOf(past));
        MasterFlourish.practice(stack,out,edge,north?MastersRules.RIME:MethodsAMasters.IRON,blade.reach(),
            trace,age,north?.79F:.96F);
    }
}