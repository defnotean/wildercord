package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.PersonalReading;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

import static java.lang.Math.*;

/** Private reading performance. The original skin, eyes, curls and costume
 * stay on the resident. Move the jaw about the seam below the cheeks. */
public record PageReading(Speech.Mouth mouth,float page,float lift,float left,float right,
                          float smile,float aside) {
    public static final RenderStateDataKey<PageReading> KEY=RenderStateDataKey.create(()->"wildercord:page_reading");
    private static final Identifier PIXEL=Wildercord.id("textures/entity/aura/haze.png");

    public static void capture(OathholdCitizen actor,LivingEntityRenderState state){
        if(state.distanceToCameraSq>14*14 || actor.streetGlance()==0)return;
        var turn=StreetVoices.current(actor.getId());
        if(turn!=null && turn.actor==actor && PersonalReading.recorded(turn.line.key())){
            var pose=sample(turn.line,turn.ms());
            if(pose!=null)state.setData(KEY,pose);
        }
    }

    private static float smooth(float n){
        float t=Mth.clamp(n,0,1);
        return t*t*(3-2*t);
    }
    private static float hold(int ms,int from,int peak,int until,int end){
        return smooth((float)(ms-from)/(peak-from))*smooth((float)(end-ms)/(end-until));
    }
    static @Nullable PageReading sample(Speech.Line line,int ms){
        if(!line.active(ms))return null;
        int end=line.duration();
        float t=hold(ms,0,220,end-295,end);
        float look=0,nod=0,left=.23F,right=.14F,smile=.33F,aside=0;
        // Timings refer to the cut recordings, in milliseconds.
        switch(line.key()){
            case "shoelace/third" -> {
                look=.64F*hold(ms,0,380,1550,2210);
                nod=-.64F*hold(ms,781,1000,1220,1570);
                right=.74F*hold(ms,2080,2690,3280,4070);
                aside=-.62F*hold(ms,3440,3680,3960,4400);
            }
            case "shoelace/margin" -> {
                look=.94F*hold(ms,0,343,2540,3000);
                aside=.39F*hold(ms,815,1360,2290,2800);
                smile=-.24F+.59F*hold(ms,3250,3720,4200,4500);
                left=.83F*hold(ms,2600,3110,3570,4110);
                right=.69F*hold(ms,3320,3690,4050,4380);
            }
            case "shoelace/shoes" -> {
                look=.9F*hold(ms,0,360,2180,2910);
                smile=.71F*hold(ms,1630,2350,4020,4560);
                left=.68F*hold(ms,1540,1980,2450,3170);
                nod=.94F*hold(ms,3030,3410,3480,3800);
            }
            case "shoelace/sketch", "shoelace/sign" -> {
                look=.89F*hold(ms,229,610,2110,3020);
                left=.97F*hold(ms,0,320,1060,1930);
                aside=.66F*hold(ms,890,1170,2160,2480);
                smile=line.key().endsWith("sketch")?-.22F:.52F;
            }
            case "shoelace/heartbeat" -> {
                aside=-.64F*hold(ms,961,1710,2400,3040);
                smile=.23F+.68F*hold(ms,2330,3170,5240,5540);
                nod=.83F*hold(ms,4280,4710,4740,5150);
                left=.54F;
            }
            case "shoelace/work" -> {
                nod=.85F*hold(ms,1190,1430,1640,2070);
                aside=.62F*hold(ms,3770,4170,4640,5180);
                smile=.18F+.68F*hold(ms,5110,5860,6600,6990);
                right=.63F;
            }
            case "shoelace/closer","shoelace/choose","shoelace/right","shoelace/again" -> {
                look=.84F*hold(ms,710,1140,end-1040,end-489);
                left=.62F;smile=.54F;
            }
            case "shoelace/hurt","shoelace/drawing","shoelace/pressure","shoelace/slow" -> {
                left=.22F;right=-.54F;smile=-.55F;
                nod=.73F*hold(ms,170,520,end-968,end);
                aside=-.87F*hold(ms,0,453,end-838,end-208);
            }
            case "shoelace/light","shoelace/found","shoelace/home" -> {
                left=.73F;right=.56F;smile=.95F;
                nod=-.75F*hold(ms,1030,1460,1730,2250);
            }
            default -> nod=.38F*hold(ms,160,610,760,1200);
        }
        return new PageReading(line.mouth(ms),look*t,nod*t,left*t,right*t,smile*t,aside*t);
    }

    public BiPredicate<String,PoseStack> features(BedrockGeoRig.Shift eyes,float scale){
        return (name,stack)->{
            switch(name){
                case "mouth" -> {return false;}
                case "speaking_jaw" -> stack.scale(1,1+.166F*mouth.open(),1);
                case "iris_track" -> {
                    eyes.test(name,stack);
                    stack.translate(.109F*scale*aside,-.046F*scale*page,0);
                }
                case "brow_left","brow_right" -> {
                    boolean west=name.equals("brow_left");
                    float rise=west?left:right;
                    stack.translate(0,.219F*scale*rise,0);
                    dev.wildercord.client.compat.RenderCompat.rotate(stack,new Quaternionf().rotationZ((west?1:-1)*.107F*rise));
                }
                case "cheek_right","cheek_left" -> stack.translate(0,scale*.116F*smile,0);
            }
            return true;
        };
    }

    public void draw(PoseStack stack,SubmitNodeCollector collector,Matrix4f neck,float yaw,float pitch,
                     float scale,int light){
        var face=new Matrix4f(neck).rotateY(-yaw*Mth.DEG_TO_RAD).rotateX(-pitch*Mth.DEG_TO_RAD);
        var turn=face.getNormalizedRotation(new Quaternionf());
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(PIXEL),(pose,out)->{
            var d=new FairPaint(pose,out,true);
            d.lit(light);
            d.push(face.m30(),face.m31(),face.m32()).rotate(turn).scale(scale);
            lips(d);
            d.pop();
        });
    }
    private void lips(FairPaint d){
        double height=.693*mouth.open(),width=2.357*mouth.width()+.17*smile;
        double center=1.843-.23*height,depth=-3.437-.181*mouth.round();
        if(height>.026){
            d.box(0,center-.241*height,depth,width,height,.221,0x3c1422);
            if(mouth.teeth()>.04)d.box(0,center+.083*height,depth-.136,.831*width,
                min(.44*height,.239*mouth.teeth()),.078,0xffebcf);
            if(mouth.tongue()>.05)d.box(0,center-.527*height,depth-.135,.613*width,
                min(.32*height,.24*mouth.tongue()),.081,0xc76459);
        }
        d.box(0,center+.271*height,depth-.106,width,.106,.144,0x59212e);
        d.box(0,center-.76*height,depth-.086,width*.871,.121,.16,0x843433);
        for(int side=-1;side<=1;side+=2){
            d.push(.516*width*side,center-.147*height+.086*smile,depth-.053)
                .lean(side*.452*smile);
            d.box(0,0,0,.256*width,.133,.218,0x642431);
            d.pop();
        }
    }
}
