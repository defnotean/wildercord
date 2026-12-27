package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.CrewSeat;
import dev.wildercord.world.sites.oathhold.ServingShift;
import static dev.wildercord.client.oathhold.SupperWare.*;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.HashMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The cook shakes the pan before tossing it, the diner takes a sip
 * and replies, and two separate grips support each carrier's basket.
 * Palms, props and analytic legs are all measured in the same space. */
public record SixHands(CrewSeat seat,double t,float yaw,float size,float lift,double cycle,double walk,
                       double amplitude,double beat,double tip,double toast,boolean onDuty) {
    private static final RenderStateDataKey<SixHands> KEY=RenderStateDataKey.create(()->"wildercord:long_table");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");

    public static void capture(OathholdCitizen who,LivingEntityRenderState v,float f){
        var s=who.crewSeat();
        if(s==null || who.isSleeping() || who.isPassenger())return;
        double t=who.level().getGameTime()+f;
        long when=who.toastTime();
        if(!who.onDuty() && (when<0 || t-when>57))return;
        float size=CityDress.height(who.archetype(),who.style())*v.scale;
        v.setData(KEY,at(s,t,Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot),size,when,who.onDuty()));
    }
    public static SixHands read(LivingEntityRenderState v){return v.getData(KEY);}

    static SixHands at(CrewSeat seat,double t,float yaw,float size,long served,boolean duty){
        double p=ServingShift.phase(seat,t);
        boolean running=seat.job()==CrewSeat.Job.PORTER || seat.job()==CrewSeat.Job.QUAY;
        double feet=switch(seat.job()){
            case PORTER->(t+33*seat.id())*2*PI/19.5;
            case QUAY->(t+11*seat.id())*2*PI/17.6;
            default->p*5;
        };
        double amount=duty?(running?.087+.913*abs(sin(p)):.258):0;
        double wave=served<0?0:span(t-served,0,12,36,57);
        double beat=switch(seat.job()){
            case PUPPETEER->.5+.5*sin((3+seat.boat()%3)*p);
            case COOK->pow(.5+.5*cos(3*p),6);
            case BAKER->.5+.5*sin(p*6);
            case GUEST,MATE->pow(.5+.5*cos(2*p),4);
            default->.5-.5*cos(feet*2);
        };
        float lift=(float)(-.756+.584*amount*abs(sin(feet))+.229*wave
            -(seat.job()==CrewSeat.Job.BAKER?.923*beat:0));
        double tip=switch(seat.job()){
            case PUPPETEER->.49*sin(p*5)+.127*cos(3*p);
            case COOK->.146*sin(p*6)-.523*beat;
            case GUEST,MATE->.35*beat*(1-wave);
            default->.023*sin(p*2);
        };
        return new SixHands(seat,t,yaw,size,lift,p,feet,amount,beat,tip,wave,duty);
    }

    private double centre(){
        return switch(seat.job()){
            case PUPPETEER->18.93+1.762*beat;
            case COOK->18.56+beat*1.394;
            case BAKER->17.83-1.79*beat;
            case GUEST,MATE->18.7+3.4*beat;
            default->17.98+.255*beat;
        }+lift;
    }

    Vector3f palm(int s){
        double y=centre(),x,z;
        switch(seat.job()){
            case PUPPETEER->{
                if(s<0){
                    x=-4.688-.731*cos(cycle*3);
                    y=19.62+lift+2.126*beat;
                    z=-5.613+.831*sin(cycle*3);
                }else{
                    x=4.363+1.08*cos(cycle*7);
                    y=18.74+lift+1.611*sin(cycle*7);
                    z=-4.689-.83*beat;
                }
            }
            case COOK->{
                if(s<0){
                    x=-3.53+.324*cos(3*cycle);
                    z=-5.672+.699*sin(3*cycle);
                }else{
                    x=3.312+1.024*cos(6*cycle)+1.3*beat;
                    z=-5.18+.743*sin(6*cycle);
                    y=21.26+.337*sin(6*cycle)+2.612*beat+lift;
                }
            }
            case BAKER->{
                x=s*(2.978-.688*beat);
                y+=s*.281*sin(6*cycle);
                z=-4.184-1.922*beat+s*.284;
            }
            case GUEST,MATE->{
                if(s>0){
                    x=2.779-.61*beat;
                    z=-5.97+.828*beat;
                }else{
                    x=-3.424-.422*sin(2*cycle);
                    y=17.31+1.28*sin(2*cycle)+lift;
                    z=-4.61;
                }
            }
            default->{x=s*3.866;z=-5.936-.243*beat;}
        }
        var p=new Vector3f((float)x,(float)y,(float)z);
        if(toast>0){
            p.lerp(new Vector3f(s==1?4.731F:-4.381F,s==1?26.381F+lift:17.991F+lift,
                    s==1?-4.543F:-4.251F),(float)toast);
        }
        return p;
    }

    private boolean carrier(){return seat.job()==CrewSeat.Job.PORTER || seat.job()==CrewSeat.Job.QUAY;}
    private Quaternionf spine(){
        double twist=carrier()?.085*cos(walk)*amplitude:.115*cos(2*cycle);
        double slope=carrier()?.034:seat.job()==CrewSeat.Job.BAKER?-.156-.162*beat:-.066-.044*cos(cycle);
        return new Quaternionf().rotationYXZ((float)twist,(float)(slope+.122*toast),
            (float)(.043*sin(walk)+.06*toast));
    }

    Map<String,Quaternionf> joints(){
        var pose=new HashMap<String,Quaternionf>(18);
        var body=spine();
        pose.put("body",body);
        double glance=.138+.036*sin(2*cycle);
        double nod=switch(seat.job()){
            case BAKER->-.356-.058*beat;
            case PUPPETEER->-.049+.301*beat;
            case COOK->-.228+.317*beat;
            case GUEST,MATE->-.094+.278*beat-.106*sin(2*cycle);
            default->.037*cos(walk)-.062;
        };
        pose.put("head",new Quaternionf(body).conjugate().mul(new Quaternionf().rotationYXZ(
            (float)(glance*sin(cycle*1.7)-.249*toast),(float)(nod+.09*toast),(float)(-.064*cos(cycle)))));
        pose.put("hem",new Quaternionf().rotationY((float)(sin(walk)*amplitude*.138)));
        pose.put("cape",new Quaternionf().rotationX((float)(-.128-.191*amplitude+.078*cos(2*walk))));
        pose.put("mouth",new Quaternionf().rotationX((float)(.221*toast+.083*beat)));
        var here=ServingShift.step(seat,t);
        double phi=toRadians(180-yaw);
        for(int s:SIDE){
            FighterRig.reach(pose,body,lift,s,palm(s));
            double angle=walk+(s==1?0:PI);
            var there=ServingShift.step(seat,t+(onDuty?cos(angle)*(carrier()?2.64:4.78):0));
            double x=(there.dx()-here.dx())*16/size,z=(there.dz()-here.dz())*16/size;
            double up=max(0,sin(angle))*amplitude;
            FighterRig.plant(pose,lift,s,(float)(2.611*s+cos(phi)*x-sin(phi)*z),
                (float)(1.62+3.196*up),(float)(.473*s+cos(phi)*z+sin(phi)*x), (float)(26*up));
        }
        return pose;
    }
    public void submit(PoseStack stack,SubmitNodeCollector collector,BedrockGeoRig mesh,Identifier skin,
            int palette,int light,int overlay,double distance){
        var links=joints();
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        stack.pushPose();
        stack.scale(size/16,size/16,size/16);
        stack.translate(0,lift,0);
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->mesh.articulated(links,"unarmed",palette,pose,ink,light,overlay,-1));
        stack.popPose();
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(ATLAS),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            trim(d,distance<28*28);
        });
        stack.popPose();
    }

    private void anchor(FairPaint d,Vector3f hand){
        d.push(hand.x*size/16.,hand.y*size/16.,hand.z*size/16.).scale(size);
    }
    void trim(FairPaint d,boolean fine){
        var l=palm(-1);
        var r=palm(1);
        int color=livery(seat.boat());
        switch(seat.job()){
            case PUPPETEER->{
                anchor(d,l);
                d.tip(.047*sin(cycle*5)).lean(tip*.368);
                d.box(0,.118,0,.043,.493,.043,BRASS);
                d.box(0,.337,0,.262,.043,.064,DARK);
                d.push(0,.351,0).yaw(PI+.527*sin(cycle*4)).scale(.39);
                ToyTheatre.doll(d,t,seat.boat(),color,.49+tip*.5,fine);
                d.pop();
                d.pop();
                anchor(d,r);
                d.tip(PI*.5).yaw(-.191).lean(cycle*7);
                d.box(0,0,0,.042,.41,.042,GOLD);
                for(int j:SIDE){
                    d.push(.077*j,.171,0);
                    d.tip(PI*.5);
                    rim(d,-.021,.081,.042,.008,BRASS,8);
                    d.pop();
                }
                d.pop();
            }
            case COOK->{
                anchor(d,l);
                d.tip(tip);
                rod(d,BURNT,.064,-.063,0,.117,.155,0,-.192);
                d.push(.208,-.032,-.301);
                turn(d,11,CAST,0,0,0,.19,.083,.252,.108,.249,.096,.221,.072,0);
                rim(d,.081,.252,.026,.008,COPPER,11);
                if(fine)for(int i=0;i<6;i++){
                    // The last pieces leave the pan a fraction later.
                    double a=3*cycle-.217-i*.044;
                    double arc=max(0,1-3.4*pow(atan2(sin(a),cos(a)),2));
                    d.push(.123*cos(i*2.1),.081+arc*(.321+.044*i),.136*sin(i*2.1)).lean(arc*i);
                    d.box(0,0,0,.061,.043,.07,crop(i%3));
                    d.pop();
                }
                d.pop();
                d.pop();
                anchor(d,r);
                double dx=(l.x-r.x)/16.+.208;
                double dy=(l.y-r.y)/16.+.05+beat*.331;
                double dz=(l.z-r.z)/16.-.183;
                rod(d,RYE,.029,-dx*.608,-dy*.608,-dz*.608,dx,dy,dz);
                oval(d,CRUMB,dx,dy,dz,.067,.047,.067,6);
                d.pop();
            }
            case GUEST,MATE->{
                anchor(d,r);
                d.push(-.074,-.028,-.068).tip(tip);
                bowl(d,color,fine);
                if(fine && toast>0){
                    d.push(0,.183,0);
                    still(d,t,.142,.312);
                    d.pop();
                }
                d.pop();
                d.pop();
                anchor(d,l);
                loaf(d,0,.032,-.059,.491,.228,fine);
                d.pop();
            }
            case PORTER,QUAY->{
                anchor(d,new Vector3f(l).lerp(r,.5F));
                d.push(0,-.16,-.028).tip(tip);
                wicker(d,t,fine,seat.job()==CrewSeat.Job.PORTER,seat.boat());
                for(int s:SIDE)d.box(.216*s,.164,0,.08,.052,.151,GOLD);
                d.pop();
                d.pop();
            }
            case BAKER->{
                anchor(d,new Vector3f(l).lerp(r,.5F));
                d.yaw(-.143).lean(.064*sin(cycle*6));
                rod(d,BURNT,.041,-.282,0,0,.282,0,0);
                d.tip(.11).lean(PI/2);
                turn(d,9,CRUMB,-.165,0,-.165,.073,.162,.073,.162,0);
                d.pop();
            }
        }
    }
}
