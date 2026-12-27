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
import dev.wildercord.world.sites.oathhold.Mummer;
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

/** The stage and the citizen renderer use the same measurements for
 * each performer's hands and puppet pole. The centre of the grip stays
 * on a straight line all the way up to the joint inside the silk. */
public record MasquePose(Mummer part,double time,float yaw,float size,float lift,
        double rock,double angle,double sway,double lead,double pitch,float bob){
    private static final RenderStateDataKey<MasquePose> KEY=RenderStateDataKey.create(()->"wildercord:masque");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    private static final int DARK_RED=0xa01622;

    public static void capture(OathholdCitizen who,LivingEntityRenderState v,float f){
        if(who.mask()!=null && !who.isSleeping() && !who.isPassenger())
            v.setData(KEY,measure(who,f));
    }
    public static MasquePose read(LivingEntityRenderState v){return v.getData(KEY);}
    static MasquePose measure(OathholdCitizen who,float f){
        float size=CityDress.height(who.archetype(),who.style());
        float y=Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot);
        double t=who.level().getGameTime()+f;
        return at(who.mask(),t,y,size);
    }
    static MasquePose at(Mummer role,double t,float yaw,float size){
        double q=Mummer.phase(t);
        int i=role.place(),s=role.side();
        double phase=10*q-i*.97+s;
        double feet=60*q-i*.916+s*.487;
        boolean choir=role.choir();
        double hop=abs(sin(feet));
        float lift=(float)(choir?-.478-.313*cos(phase*.5):-1.774+1.051*hop);
        float bob=(float)(.668*cos(phase)+.317*sin(13*q+i));
        return new MasquePose(role,t,yaw,size,lift,
            (choir?.051:.112)*sin(phase),choir?.025:.079*cos(phase),
            choir?.014:.049*cos(phase*.6+i),choir?0:.111*sin(phase),
            choir?0:.103*cos(phase+.831),bob);
    }
    private Vector3f palm(int sign){
        double y=20.4+bob+lift;
        if(part.choir())return new Vector3f(4.31F*sign,(float)(y-1.912+sign*.262*rock),-5.11F);
        double raise=sign*1.98;
        return new Vector3f((float)(raise*lead),(float)(y+raise),(float)(-5.106+raise*pitch));
    }
    private double height(){return part.lift(time);}
    private double grip(){return (20.4+bob+lift)*size/16.;}
    private double fore(){return -5.106*size/16.;}
    Vector3f top(){
        double h=height()-grip();
        return new Vector3f((float)(lead*h),(float)height(),(float)(fore()+pitch*h))
            .rotateY((float)toRadians(180-yaw));
    }
    Map<String,Quaternionf> joints(){
        double q=Mummer.phase(time);
        var body=new Quaternionf().rotationYXZ((float)rock,(float)angle,(float)sway);
        var all=new HashMap<String,Quaternionf>(18);
        all.put("body",body);
        float turn=(float)sin(q*4+.47*part.place());
        all.put("head",new Quaternionf(body).conjugate().mul(new Quaternionf().rotationYXZ(
            (float)(rock+turn*.193),part.choir()?(float)(-.26+.246*cos(q*6+part.place())):.191F+bob*.181F,
            turn*.054F)));
        all.put("cape",new Quaternionf().rotationX((float)(-.186+rock*1.37)));
        all.put("hem",new Quaternionf().rotationY((float)(rock*1.341)));
        all.put("mouth",new Quaternionf().rotationX(part.choir()?(float)(.176*(1+sin(q*24+part.place()))):0));
        for(int s:SIDE){
            FighterRig.reach(all,body,lift,s,palm(s));
            if(part.choir()){
                FighterRig.plant(all,lift,s,s*2.882F,1.62F,-.818F*s,0);
            }else{
                // Plant the supporting foot against the dance's lateral
                // movement. The trailing heel lifts on the rebound.
                double a=60*q-part.place()*.916+part.side()*.487+(s==1?0:PI);
                float rise=(float)max(0,sin(a));
                var here=part.step(time);
                double offset=cos(a)*2.73;
                var there=part.step(time+offset);
                double phi=toRadians(180-yaw);
                double x=(there.x()-here.x())*16/size,z=(there.z()-here.z())*16/size;
                FighterRig.plant(all,lift,s,(float)(2.86*s+cos(phi)*x-sin(phi)*z),1.62F+3.76F*rise,
                    (float)(.97*s+cos(phi)*z+sin(phi)*x-1.791*sin(a)),25*rise);
            }
        }
        return all;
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

    void trim(FairPaint d,boolean fine){
        int colour=part.side()<0?DARK_RED:part.side()==0?INDIGO:PEACOCK;
        int thread=part.side()<0?CORAL:part.side()==0?BLUE:JADE;
        double q=Mummer.phase(time);
        double a=part.place()*.928+q*7;
        if(!part.choir()){
            double h=height()-grip(),off=grip()-.272;
            rod(d,0x42192a,.069,-lead*off,.272,fore()-pitch*off,lead*h,height(),fore()+pitch*h);
            for(double h1:new double[]{-.622,-.204,.234,h-.651}){
                if(grip()+h1<.272)continue;
                rod(d,HONEY,.077,h1*lead,grip()+h1,fore()+h1*pitch,
                    (h1+.035)*lead,grip()+h1+.035,fore()+(h1+.035)*pitch);
            }
            ring(d,h-.847,fine);
        }else{
            d.push(0,grip()-size*.114,fore()).tip(.713).lean(rock*.41);
            for(int s:SIDE){
                d.push(0,0,0).yaw(-s*.377);
                d.box(s*.136,0,0,.268,.357,.041,INDIGO);
                d.box(s*.136,0,.024,.249,.321,.036,SILK);
                d.box(s*.136,0,-.024,.194,.263,.013,GOLD);
                d.box(s*.136,0,-.033,.177,.242,.011,INDIGO);
                if(fine){
                    d.push(s*.136,0,-.037).yaw(PI);
                    sun(d,.088,6);
                    d.pop();
                    for(int i=-2;i<=2;i++)d.box(s*.136,i*.046,.047,.187,.01,.01,RIM);
                }
                d.pop();
            }
            d.box(0,-.083,-.071,.034,.519,.036,CORAL);
            d.pop();
        }
        d.push(0,size*(11.4+lift)/16,0).scale(size).yaw(rock).tip(angle).lean(sway);
        d.box(0,.114,0,.562,.179,.398,colour);
        d.box(0,.132,0,.568,.035,.404,HONEY);
        d.push(-.125,.134,-.219).yaw(PI);
        stone(d,thread,0,0,0,.146,.163);
        d.pop();
        for(int s:SIDE){
            d.push(.224*s,.131,.107).lean(-.236*s).tip(-.29+sin(a)*.216);
            plume(d,colour,HONEY,0,0,0,s*.201,-.463,.317,.218,-s*.143,fine);
            if(!part.choir()){
                plume(d,thread,GOLD,0,0,0,.086*s,-.286,.635,.146,.174*s,fine);
                d.push(.238*s,.522,.031);
                tassel(d,thread,0,0,0,.361,cos(a*.8)*.104);
                d.pop();
            }
            d.pop();
            if(fine){
                rod(d,thread,.046,.21*s,.691,-.191,.033*s,.486,-.207);
                rod(d,GOLD,.021,.205*s,.658,-.211,.029*s,.461,-.229);
            }
        }
        if(!part.choir() && fine){
            // Small painted masks worn above the brow. Leave the face
            // uncovered for greetings.
            d.push(.082*((part.place()%3)-1),1.048,-.316).yaw(PI+rock).lean(.1*turnSign());
            oval(d,SNOWCAP,0,0,0,.183,.151,.073,8);
            for(int s:SIDE){
                plume(d,SNOWCAP,GOLD,.094*s,.064,0,.158*s,.205,0,.113,-.21*s,false);
                rod(d,LEAD,.026,s*.05,.018,.073,s*.115,.048,.058);
                rod(d,thread,.03,s*.068,-.036,.074,s*.113,-.023,.064);
            }
            d.box(0,-.036,.082,.043,.021,.024,colour);
            d.pop();
        }
        d.pop();
    }
    private double turnSign(){return part.place()%2==0?1:-1;}

    private void ring(FairPaint d,double h,boolean fine){
        d.push(h*lead,grip()+h,fore()+h*pitch).yaw(3*Mummer.phase(time)+part.place());
        turn(d,6,BRASS,-.072,.042,.012,.137,.095,.046);
        if(fine)for(int i=0;i<3;i++){
            d.yaw(PI*2/3);
            tassel(d,part.side()<0?CORAL:BLUE,.088,.036,0,.411,.114*sin(time*.173+i));
        }
        d.pop();
    }
}
