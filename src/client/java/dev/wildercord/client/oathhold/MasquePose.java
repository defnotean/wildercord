package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.Wildercord;
import dev.wildercord.folk.Speech;
import org.jspecify.annotations.Nullable;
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
        double rock,double angle,double sway,double lead,double pitch,float bob,
        int braid,float glance,@Nullable SpeakingPose speaking,double load,float stride){
    private static final RenderStateDataKey<MasquePose> KEY=RenderStateDataKey.create(()->"wildercord:masque");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    private static final int DARK_RED=0xa01622;
    // Carry on the high hand's side. The lower hand comes across the
    // chest and the free shoulder pitches forward to meet it.
    private static final double POLE_X=1.807;
    private static final double BRACE=.437;

    public static void capture(OathholdCitizen who,LivingEntityRenderState v,float f){
        if(who.mask()!=null && !who.isSleeping() && !who.isPassenger())
            v.setData(KEY,measure(who,f));
    }
    public static MasquePose read(LivingEntityRenderState v){return v.getData(KEY);}
    static MasquePose measure(OathholdCitizen who,float f){
        float size=CityDress.height(who.archetype(),who.style());
        float y=Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot);
        double t=who.level().getGameTime()+f;
        var role=who.mask();
        float glance=Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(f,who.yHeadRotO,who.yHeadRot)-y),-50,50);
        boolean pair=role==Mummer.of(-1,5) || role==Mummer.of(-1,6);
        var acting=pair?StreetVoices.pose(who,y,role.id()):null;
        var voice=acting==null?null:StreetVoices.current(who.getId());
        double load=voice==null?0:weight(role,voice.line.key(),acting.cue());
        // A dancer stopping to answer the player is no longer keeping
        // pace with the other feet. Let the last heel settle gradually.
        float pace=Mth.clamp(9*who.walkAnimation.speed(f)-.054F,0,1);
        return at(role,t,y,size,who.masqueWrap(),glance,acting,load,pace*pace*(3-2*pace));
    }
    static MasquePose at(Mummer role,double t,float yaw,float size){
        return at(role,t,yaw,size,0,0,null,0);
    }
    // Nash lifts the adjacent rib so the silk takes the weight off
    // Tyne's hand. On the following day she tries the reverse.
    static double weight(Mummer role,String line,double cue){
        double share=switch(line){
            case "tyne/weight","nash/pincers"->1.;
            case "tyne/ferry","nash/wrap"->.57;
            case "tyne/hand","nash/bite","tyne/thumb"->-.91;
            default->0.;
        };
        return cue*share*(role==Mummer.of(-1,5)?-1:role==Mummer.of(-1,6)?1:0);
    }
    static MasquePose at(Mummer role,double t,float yaw,float size,int braid,float glance,
                                 @Nullable SpeakingPose speaking,double load){
        return at(role,t,yaw,size,braid,glance,speaking,load,1);
    }
    static MasquePose at(Mummer role,double t,float yaw,float size,int braid,float glance,
                                 @Nullable SpeakingPose speaking,double load,float stride){
        double q=Mummer.phase(t);
        int i=role.place(),s=role.side();
        double phase=10*q-i*.97+s;
        double feet=60*q-i*.916+s*.487;
        boolean choir=role.choir();
        double hop=abs(sin(feet));
        float lift=(float)(choir?-.478-.313*cos(phase*.5):-.52+stride*(-1.254+1.051*hop));
        double movement=choir?1:.34+.66*stride;
        float bob=(float)(movement*(.668*cos(phase)+.317*sin(13*q+i))+1.34*load);
        return new MasquePose(role,t,yaw,size,lift,
            (choir?.051:.112)*sin(phase),choir?.025:-.098+.079*cos(phase),
            choir?.014:.17+.035*cos(phase*.6+i),choir?0:.29+.036*sin(phase),
            choir?0:.103*cos(phase+.831),bob,braid,glance,speaking,load,stride);
    }
    private Vector3f palm(int sign){
        double y=20.4+bob+lift;
        if(part.choir())return new Vector3f(4.31F*sign,(float)(y-1.912+sign*.262*rock),-5.11F);
        double raise=sign*1.98;
        return new Vector3f((float)(POLE_X+raise*lead),(float)(y+raise),(float)(-5.106+raise*pitch));
    }
    private Vector3f wrist(int side){
        var hand=palm(side);
        return part.choir()?hand:hand.add(.782F*side,0,.281F);
    }
    private double shoulders(){return part.choir()?rock:rock-BRACE;}
    private double offset(){return part.choir()?0:POLE_X*size/16.;}
    private double height(){return part.lift(time)+.32*load;}
    private double grip(){return (20.4+bob+lift)*size/16.;}
    private double fore(){return -5.106*size/16.;}
    Vector3f top(){
        double h=height()-grip();
        return new Vector3f((float)(offset()+lead*h),(float)height(),(float)(fore()+pitch*h))
            .rotateY((float)toRadians(180-yaw));
    }
    Map<String,Quaternionf> joints(){
        double q=Mummer.phase(time);
        var body=new Quaternionf().rotationYXZ((float)shoulders(),(float)angle,(float)sway);
        var all=new HashMap<String,Quaternionf>(18);
        all.put("body",body);
        float turn=(float)sin(q*4+.47*part.place());
        var head=new Quaternionf().rotationYXZ(
            (float)(rock+turn*.193-toRadians(glance)*.716),part.choir()?(float)(-.26+.246*cos(q*6+part.place())):.191F+bob*.181F,
            (float)(turn*.054F-.078*load));
        all.put("head",new Quaternionf(body).conjugate().mul(speaking==null?head:speaking.head(head)));
        all.put("cape",new Quaternionf().rotationX((float)(-.186+rock*1.37)));
        all.put("hem",new Quaternionf().rotationY((float)(rock*1.341)));
        all.put("mouth",new Quaternionf().rotationX(part.choir()?(float)(.176*(1+sin(q*24+part.place()))):0));
        for(int s:SIDE){
            FighterRig.reach(all,body,lift,s,wrist(s));
            if(part.choir()){
                FighterRig.plant(all,lift,s,s*2.882F,1.62F,-.818F*s,0);
            }else{
                // Plant the supporting foot against the dance's lateral
                // movement. The trailing heel lifts on the rebound.
                double a=60*q-part.place()*.916+part.side()*.487+(s==1?0:PI);
                float rise=stride*(float)max(0,sin(a));
                var here=part.step(time);
                double offset=cos(a)*2.73*stride;
                var there=part.step(time+offset);
                double phi=toRadians(180-yaw);
                double x=(there.x()-here.x())*16/size,z=(there.z()-here.z())*16/size;
                FighterRig.plant(all,lift,s,(float)(2.86*s+cos(phi)*x-sin(phi)*z),1.62F+3.76F*rise,
                    (float)(.97*s+cos(phi)*z+sin(phi)*x-1.791*stride*sin(a)),25*rise);
            }
        }
        return all;
    }

    public void submit(PoseStack stack,SubmitNodeCollector collector,BedrockGeoRig mesh,Identifier skin,
            int palette,int light,int overlay,double distance){
        var links=joints();
        boolean close=(part==Mummer.of(-1,5) || part==Mummer.of(-1,6)) && distance<24*24;
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        stack.pushPose();
        stack.scale(size/16,size/16,size/16);
        stack.translate(0,lift,0);
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->mesh.articulated(links,close?"festival_voice":"festival",palette,pose,ink,light,overlay,-1));
        stack.popPose();
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(ATLAS),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            trim(d,distance<28*28);
            if(!part.choir() && distance<28*28)features(d,links,palette,close,distance<14*14);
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
            d.push(offset(),0,0);
            rod(d,0x42192a,.069,-lead*off,.272,fore()-pitch*off,lead*h,height(),fore()+pitch*h);
            for(double h1:new double[]{-.622,-.204,.234,h-.651}){
                if(grip()+h1<.272)continue;
                rod(d,HONEY,.077,h1*lead,grip()+h1,fore()+h1*pitch,
                    (h1+.035)*lead,grip()+h1+.035,fore()+(h1+.035)*pitch);
            }
            if(braid!=0)binding(d,fine);
            ring(d,h-.847,fine);
            d.pop();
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
        d.push(0,size*(11.4+lift)/16,0).scale(size).yaw(shoulders()).tip(angle).lean(sway);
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
        d.pop();
    }
    void features(FairPaint d,Map<String,Quaternionf> pose,int palette,boolean close,boolean fine){
        boolean tyne=part==Mummer.of(-1,5);
        var body=pose.get("body");
        var neck=body.transform(new Vector3f(0,11.01F,0));
        var facing=new Quaternionf(body).mul(pose.get("head"));
        int fingerTone=0x75462f;
        d.push(0,lift*size/16.,0).scale(size/16.);
        d.push(neck.x,14.18+neck.y,neck.z).rotate(facing);
        if(close){
            var face=speaking!=null?speaking.face(palette):
                new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,tyne?.062:.29,tyne?.18:.04,0,.022,
                    clamp(-glance/83.+.111*cos(time*.054+part.id()),-.85,.85),-.19,0,.37);
            d.faceLight(true);
            face.atLamp(d,tyne,time,fine?2:1);
            d.faceLight(false);
            if(!tyne)fingerTone=face.palm();
        }
        // Keep the mask on the same pivot as the forehead. Following
        // the old belt pivot put its chin over the eyes on the city rig.
        int colour=part.side()<0?DARK_RED:PEACOCK,thread=part.side()<0?CORAL:JADE;
        d.push(1.26*((part.place()%3)-1),7.32,-3.94).scale(15.6).yaw(PI).lean(.1*turnSign());
        oval(d,SNOWCAP,0,0,0,.183,.151,.073,8);
        for(int s:SIDE){
            plume(d,SNOWCAP,GOLD,.094*s,.064,0,.158*s,.205,0,.113,-.21*s,false);
            rod(d,LEAD,.026,s*.05,.018,.073,s*.115,.048,.058);
            rod(d,thread,.03,s*.068,-.036,.074,s*.113,-.023,.064);
        }
        d.box(0,-.036,.082,.043,.021,.024,colour);
        d.pop();d.pop();d.pop();
        if(close)for(int s:SIDE)fingers(d,s,fingerTone,fine);
    }
    private void fingers(FairPaint d,int side,int tone,boolean fine){
        var p=palm(side);
        d.push(p.x*size/16.,p.y*size/16.,p.z*size/16.).scale(size/16.).lean(-atan(lead)).tip(atan(pitch));
        int n=fine?4:2;
        for(int i=0;i<n;i++){
            double y=(i-(n-1)*.5)*1.53/n;
            d.box(.593*side,y,-.083,.519,1.41/n,1.206,tone);
            d.box(.21*side,y,-.694,.992,1.41/n,.431,tone);
        }
        d.push(-.622*side,.369*side,.013).tip(.47*side);
        d.box(0,0,0,.393,.529,1.064,tone);
        d.pop();d.pop();
    }
    private void binding(FairPaint d,boolean fine){
        int cloth=braid==1?0xffe8b5:braid==2?0x4b3986:0xe52d41;
        int edge=braid==1?0xb27f3e:braid==2?0xbab9e3:0xffb551;
        rod(d,cloth,.092,-.198*lead,grip()-.198,fore()-.198*pitch,.224*lead,grip()+.224,fore()+.224*pitch);
        if(!fine)return;
        for(int i=-3;i<=3;i++){
            double h=i*.051;
            d.push(h*lead,grip()+h,fore()+h*pitch).lean(-atan(lead)+.14).tip(atan(pitch));
            d.box(0,0,0,.095,.012,.095,edge);
            d.pop();
        }
        d.push(.207*lead,grip()+.207,fore()+.207*pitch).lean(.22*sin(time*.148));
        d.box(.052,0,-.042,.076,.055,.053,cloth);
        d.push(.073,-.012,-.035).lean(.61);
        d.box(0,-.068,0,.033,.136,.024,edge);d.pop();d.pop();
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
