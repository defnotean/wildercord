package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Tailwind;
import dev.wildercord.world.sites.oathhold.WingLesson;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** The compass rose at Kingfisher Gate doubles as a model maker's
 * slip. Each of its twelve tin boats carries one witness's light. */
final class SailLoft {
    private SailLoft(){}
    private static final int INK=0x131d42,TEAL=0x118793,FOAM=0x69fff5,SAIL=0xfff8e0;
    static void submit(LevelRenderContext context,Minecraft mc,BlockPos origin,Identifier mat){
        PilotDisplay.submit(context,mc,origin,mat);
        var spot=origin.offset(Tailwind.TABLE);
        var eye=context.levelState().cameraRenderState.pos;
        if(!spot.closerToCenterThan(eye,30) || !mc.level.hasChunkAt(spot) ||
                !mc.level.getBlockState(spot).is(Blocks.LODESTONE))return;
        var model=WingLesson.exhibit(mc.player);
        if(model==null)return;
        var stack=context.poseStack();
        var pos=Vec3.atBottomCenterOf(spot.above()).subtract(eye);
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        stack.pushPose();
        stack.translate(pos.x,pos.y+.009,pos.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),
            (pose,ink)->draw(new FairPaint(pose,ink),model,t));
        stack.popPose();
    }
    static void draw(FairPaint d,WingLesson.Model model,double t){
        // Brass rim, enamel pool and the sixteen points of its dial.
        turn(d,48,INK,0,1.68,.032,1.74,.091,1.69,.092,0);
        rim(d,.063,1.742,.047,.024,GOLD,48);
        rim(d,.102,1.254,.026,.023,COPPER,48);
        for(int j=0;j<16;j++){
            d.push(0,.096,0).yaw(j*PI/8);
            double size=j%4==0?1.18:j%2==0?.93:.725;
            var stem=d.pos(0,.002,size);
            var centre=d.pos(0,.066,.34);
            for(int s:new int[]{-1,1}){
                d.panel(stem,d.pos(.127*s,.002,.61),d.pos(0,.002,.16),centre,
                    j%4==0?s<0?GOLD:COPPER:s<0?TEAL:0x0b5367);
            }
            d.box(0,.061,1.582,.032,.025,j%2==0?.193:.113,j%4==0?GOLD:SAIL);
            d.pop();
        }
        double age=model.age(t);
        double rise=age>=0 && age<74?pow(sin(PI*age/74),2):0;
        for(int j=0;j<12;j++){
            double a=j*PI/6;
            boolean heard=(model.voices()&1<<j)!=0;
            d.push(1.435*sin(a),.115,1.435*cos(a)).yaw(a+PI/2);
            if(heard){
                double lift=.018+.011*cos(t*.134+j)+.115*rise;
                d.push(0,lift,0).lean(.12*sin(t*.127+j));
                d.box(0,.026,0,.108,.049,.243,COPPER);
                for(int s:new int[]{-1,1})rod(d,GOLD,.05,0,.027,s*.114,0,.081,s*.187);
                d.box(0,.147,0,.026,.237,.022,OXIDE);
                d.panel(d.pos(.008,.232,0),d.pos(.027,.107,.01),d.pos(0,.087,-.127),d.pos(0,.124,-.127),SAIL);
                d.box(0,.127,.062,.073,.078,.069,CANDLE);
                glint(d,0,.212,.062,.05+.013*sin(t*.241+j),GOLD);
                d.pop();
            }else{
                d.box(0,.013,0,.102,.027,.223,0x4f6895);
                for(int s:new int[]{-1,1})rod(d,TEAL,.03,0,.014,s*.101,0,.024,s*.166);
            }
            d.pop();
        }
        double sway=sin(t*.029);
        double liftOff=age>=0?clamp(age/23,0,1):0;
        double unfurl=liftOff*liftOff*(3-2*liftOff);
        double hover=.188+(model.fitted()?(.119+.037*sway)*unfurl:0);
        if(!model.fitted())for(int s:new int[]{-1,1})d.box(0,.139,s*.289,.552,.089,.085,OXIDE);
        double lift=rise*.378;
        double resting=model.ready()?.46+.237*sway:.814;
        double open=model.fitted()?resting+(.93+.059*sway-resting)*unfurl:resting;
        // Unfold facing the visitor. Ease into a slow turn only
        // after both wingtips have come down below eye level.
        double turn=.561+.164*sin(t*.022);
        if(model.fitted()){
            double elapsed=model.flight()<0?t:age;
            turn-=rise*.267;
            turn+=max(0,elapsed-56)*.021;
        }
        d.push(0,hover+lift,0).yaw(turn).lean(.051*sway+.057*rise).scale(.333+rise*.051);
        FeatherBoat.frame(d,t,open,model.ink(),model.fittings());
        d.pop();
        if(rise>.01)for(int i=0;i<18;i++){
            double a=t*.074+i*2.4;
            double r=.668+i*.05;
            glint(d,r*sin(a),.125+rise*(.486+i*.049),r*cos(a),.092*rise,i%3==0?GOLD:FOAM);
        }
    }
}
