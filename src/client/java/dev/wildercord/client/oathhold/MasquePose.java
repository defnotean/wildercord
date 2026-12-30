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
import dev.wildercord.world.sites.oathhold.DancersBow;
import dev.wildercord.world.sites.oathhold.CuffStep;
import dev.wildercord.world.sites.oathhold.CopperSwing;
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
        int braid,float glance,@Nullable SpeakingPose speaking,double load,float stride,float unveiled){
    private static final RenderStateDataKey<MasquePose> KEY=RenderStateDataKey.create(()->"wildercord:masque");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    private static final int DARK_RED=0xa01622;
    // Carry on the high hand's side. The lower hand comes across the
    // chest and the free shoulder pitches forward to meet it.
    private static final double POLE_X=1.807;
    public static String costume(Mummer part){return "city_masque_"+part.id();}
    private static final double BRACE=.437;

    public static void capture(OathholdCitizen who,LivingEntityRenderState v,float f){
        if(who.mask()!=null && !who.isSleeping() && !who.isPassenger())
            v.setData(KEY,measure(who,f));
    }
    public static MasquePose read(LivingEntityRenderState v){return v.getData(KEY);}
    static boolean articulated(Mummer role){
        return role.side()==-1 && role.place()>=2 && role.place()<=8 || role==Mummer.of(0,4);
    }
    static MasquePose measure(OathholdCitizen who,float f){
        float size=CityDress.height(who.archetype(),who.style());
        float y=Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot);
        double t=who.level().getGameTime()+f;
        var role=who.mask();
        float unveiled=who.uncovered(f);
        float pace=Mth.clamp(9*who.walkAnimation.speed(f)-.054F,0,1);
        float stride=pace*pace*(3-2*pace);
        // While the feet are planted, vanilla body yaw can be several
        // steps behind the server turn. Turn the ribs and the pole
        // together with the greeting as the mask clears the face.
        if(!role.choir())y=greeting(y,who.getYRot(f),unveiled,stride);
        float glance=Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(f,who.yHeadRotO,who.yHeadRot)-y),-50,50);
        boolean pair=articulated(role);
        var acting=pair?StreetVoices.pose(who,y,role.id()):null;
        var voice=acting==null?null:StreetVoices.current(who.getId());
        double load=voice==null?0:weight(role,voice.line.key(),acting.cue());
        if(voice!=null && voice.actor!=who && (role==DancersBow.REMI || CuffStep.dancers(role)))
            load=acting.response()*(role==DancersBow.REMI?-.094:role.place()==3?.166:-.121);
        // A dancer stopping to answer the player is no longer keeping
        // pace with the other feet. Let the last heel settle gradually.
        return at(role,t,y,size,who.poleState(),glance,acting,load,stride,unveiled);
    }
    static float greeting(float body,float turn,float revealed,float moving){
        return Mth.rotLerp(revealed*(1-moving),body,turn);
    }
    static MasquePose at(Mummer role,double t,float yaw,float size){
        return at(role,t,yaw,size,0,0,null,0);
    }
    // Nash lifts the adjacent rib so the silk takes the weight off
    // Tyne's hand. On the following day she tries the reverse.
    static double weight(Mummer role,String line,double cue){
        if(CuffStep.dancers(role) || role==DancersBow.REMI)return cue*switch(line){
            case "kavi/cuff","kavi/edge","elva/wrist","elva/sleeve"->.86;
            case "elva/last","elva/away","remi/steady"->-.58;
            case "kavi/test","remi/more","elva/wind","elva/turn","remi/seat"->.57;
            default->0.;
        };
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
        return at(role,t,yaw,size,braid,glance,speaking,load,stride,speaking==null?0:1);
    }
    static MasquePose at(Mummer role,double t,float yaw,float size,int braid,float glance,
                                 @Nullable SpeakingPose speaking,double load,float stride,float unveiled){
        double q=Mummer.phase(t);
        int i=role.place(),s=role.side();
        double phase=10*q-i*.97+s;
        // The hand tightens before the knock. The entire pole follows it,
        // including the two palms and the dragon's attachment point.
        if(CopperSwing.player(role)){
            double first=CopperSwing.arc(braid,-1,t),second=CopperSwing.arc(braid,1,t);
            load+=.112*(first-second);
        }
        double feet=60*q-i*.916+s*.487;
        boolean choir=role.choir();
        double hop=abs(sin(feet));
        float lift=(float)(choir?-.478-.313*cos(phase*.5):-.52+stride*(-1.254+1.051*hop));
        double movement=choir?1:.34+.66*stride;
        float bob=(float)(movement*(.668*cos(phase)+.317*sin(13*q+i))+1.34*load);
        // As the feet settle under a load, roll the shaft outward
        // through both palms. The silk and the sound follow the same axis.
        double brace=unveiled*(1-stride);
        if(role==DancersBow.REMI && braid!=0){
            double bend=DancersBow.bow(braid,t);
            double still=1-bend;
            double height=DancersBow.y(braid)-10.84;
            double lower=2.53-clamp(height*.796,-2.81,2.39);
            // Lower the hips first. The palm comes off the wood only
            // as the back tips forward. Feet stay on their own marks.
            return new MasquePose(role,t,yaw,size,lift-(float)(lower*bend),
                .112*sin(phase)*still+.272*bend,(-.098+.079*cos(phase))*still-.621*bend,
                (.17+.035*cos(phase*.6+i))*still-.046*bend,
                .29+.036*sin(phase)+.078*brace+.158*bend,
                .103*cos(phase+.831)*(1-.73*brace)*still,
                (float)(bob*still-lower*bend),braid,glance,speaking,load,stride,unveiled);
        }
        return new MasquePose(role,t,yaw,size,lift,
            (choir?.051:.112)*sin(phase),choir?.025:-.098+.079*cos(phase),
            choir?.014:.17+.035*cos(phase*.6+i),choir?0:.29+.036*sin(phase)+.078*brace,
            choir?0:.103*cos(phase+.831)*(1-.73*brace),bob,braid,glance,speaking,load,stride,unveiled);
    }
    private double bend(){return part==DancersBow.REMI?DancersBow.bow(braid,time):0;}
    private double reach(int side){
        if(side>=0)return 0;
        return CuffStep.dancers(part)?CuffStep.reach(braid,time):part==DancersBow.REMI?DancersBow.reach(braid,time):0;
    }
    Vector3f palm(int sign){
        double y=20.4+bob+lift;
        if(part.choir())return new Vector3f(4.31F*sign,(float)(y-1.912+sign*.262*rock),-5.11F);
        double raise=sign*1.98;
        var point=new Vector3f((float)(POLE_X+raise*lead),(float)(y+raise),(float)(-5.106+raise*pitch));
        double r=reach(sign);
        if(r>0 && CuffStep.dancers(part)){
            var hand=CuffStep.hand(part).scale(16./size);
            point.lerp(new Vector3f((float)hand.x,(float)hand.y,(float)hand.z),(float)r);
            point.x-=(float)(2.224*sin(PI*r));
        }else if(r>0){
            point.lerp(new Vector3f((float)DancersBow.x(),(float)DancersBow.y(braid),(float)DancersBow.z(braid)),(float)r);
            point.z-=(float)(1.127*sin(PI*r));
        }
        return point;
    }
    private Vector3f wrist(int side){
        var hand=palm(side);
        double a=reach(side);
        return part.choir()?hand:hand.add(.782F*side,(float)(a*.526),(float)(.281+a*.525));
    }
    private double shoulders(){return part.choir()?rock:rock-BRACE;}
    private double offset(){return part.choir()?0:POLE_X*size/16.;}
    private double height(){return part.lift(time)+.32*load;}
    private double grip(){return (20.4+bob+lift)*size/16.;}
    private double fore(){return -5.106*size/16.;}
    Vector3f striker(){
        double h=HarbourCoins.HEIGHT;
        return new Vector3f((float)(offset()+lead*h+HarbourCoins.ARM),(float)(grip()+h-.238),
            (float)(fore()+pitch*h+HarbourCoins.BACK)).rotateY((float)toRadians(180-yaw));
    }
    Vector3f top(){
        double h=height()-grip();
        return new Vector3f((float)(offset()+lead*h),(float)height(),(float)(fore()+pitch*h))
            .rotateY((float)toRadians(180-yaw));
    }
    Map<String,Quaternionf> joints(){
        double q=Mummer.phase(time);
        // Follow the fingers with the near shoulder. A shorter dancer
        // has to lean farther over the rail to meet the other palm.
        double lean=CuffStep.dancers(part)?reach(-1)*(.157+max(0,1-size)*.862):0;
        var body=new Quaternionf().rotationYXZ((float)shoulders(),(float)(angle-lean),(float)sway);
        var all=new HashMap<String,Quaternionf>(18);
        all.put("body",body);
        float turn=(float)sin(q*4+.47*part.place());
        var head=new Quaternionf().rotationYXZ(
            (float)(rock+turn*.193-toRadians(glance)*.716),part.choir()?(float)(-.26+.246*cos(q*6+part.place())):.191F+bob*.181F,
            (float)(turn*.054F-.078*load));
        if(bend()>0)head.slerp(new Quaternionf().rotationYXZ(-.1F,-.796F,.13F),(float)bend());
        all.put("head",new Quaternionf(body).conjugate().mul(speaking==null?head:speaking.head(head)));
        double flutter=sin(q*23+part.id()*.764);
        all.put("cape",new Quaternionf().rotationYXZ((float)(rock*.94),
            part.choir()?-.06F:(float)(-.071-.19*stride+flutter*(.032+.084*stride)),
            (float)(flutter*(part.choir()?.022:.074))));
        all.put("hem",new Quaternionf().rotationYXZ((float)(rock*1.341),
            (float)(part.choir()?0:-.173*stride), (float)(-.054*stride*flutter)));
        // Silent mouths rest. The recorded voice owns all lip motion.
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
        boolean close=articulated(part) && distance<24*24;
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
            if((!part.choir() || close) && distance<28*28)features(d,links,palette,close,distance<14*14);
        });
        stack.popPose();
    }

    void trim(FairPaint d,boolean fine){
        if(!part.choir()){
            double h=height()-grip(),off=grip()-.272;
            d.push(offset(),0,0);
            int lacquer=part.side()<0?0x891d20:0x153b54;
            rod(d,lacquer,.069,-lead*off,.272,fore()-pitch*off,lead*h,height(),fore()+pitch*h);
            if(fine)rod(d,part.side()<0?0xdb4b2c:0x2e868f,.012,-lead*off+.013,.272,
                fore()-pitch*off-.031,lead*h+.013,height(),fore()+pitch*h-.031);
            for(double h1:new double[]{-.622,-.204,.234,h-.651}){
                if(grip()+h1<.272)continue;
                rod(d,HONEY,.077,h1*lead,grip()+h1,fore()+h1*pitch,
                    (h1+.035)*lead,grip()+h1+.035,fore()+(h1+.035)*pitch);
            }
            if(CopperSwing.player(part)){
                double y=HarbourCoins.HEIGHT;
                d.push(y*lead,grip()+y,fore()+y*pitch);
                HarbourCoins.draw(d,braid,time,fine);
                d.pop();
            }else if(part==Mummer.of(-1,5) && braid!=0)binding(d,fine);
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
            if(part.choir() || part.place()>=7 || CuffStep.dancers(part))face.byLantern(d,part.id(),palette,time,fine?2:1);
            else face.atLamp(d,tyne,time,fine?2:1);
            d.faceLight(false);
            if(!tyne)fingerTone=face.palm();
        }
        // Keep the mask on the same pivot as the forehead. Following
        // the old belt pivot put its chin over the eyes on the city rig.
        if(part.choir()){
            d.pop();d.pop();
            // The open score dictates the grip and leaves only the
            // fingertips and thumb visible on either side of the spine.
            for(int s:SIDE){
                var page=palm(s);
                d.push(page.x*size/16.,page.y*size/16.,page.z*size/16.).scale(size/16.).tip(.713).yaw(-s*.377);
                for(int j=0;j<(fine?4:2);j++){
                    double y=fine?.323*j-.484:.633*j-.318;
                    d.box(-s*.241,y,-.363,.557,fine?.302:.612,.311,fingerTone);
                }
                d.push(-s*.64,.256,.027).lean(-s*.56);
                d.box(0,0,0,.847,.408,.451,fingerTone);
                d.pop();d.pop();
            }
            return;
        }
        if(CuffStep.finder(part)){
            d.push(-4.069,4.352,-3.199).yaw(.276).lean(.127);
            rod(d,0xc78a46,.126,.731,-.131,.192,1.272,-.397,1.462);
            MoonPin.dove(d,fine);
            d.pop();
        }
        if(CuffStep.dancers(part) && (braid==2 || braid==3))MoonPin.braid(d,braid==3,time,stride,fine);
        int colour=part.side()<0?DARK_RED:PEACOCK,thread=part.side()<0?CORAL:JADE;
        // The headband pivots beside the temple. Sweep the mask out past
        // spectacles and high cheekbones on the way to the raised position.
        int pattern=part.place()%4;
        double arc=sin(PI*unveiled);
        double x=.64*((part.place()%3)-1)*unveiled;
        double y=3.349+4.427*unveiled;
        double z=-4.417+.758*unveiled-.946*arc;
        for(int s:SIDE){
            rod(d,colour,.193,s*3.17,4.928,-1.351,s*2.369+x,y+.491,z+.346);
            if(fine)rod(d,HONEY,.098,s*3.19,4.963,-1.461,s*2.372+x,y+.542,z+.278);
        }
        d.push(x,y,z).scale(16.41+.92*(1-unveiled)).yaw(PI).tip(-.368*unveiled).lean(.069*turnSign()*unveiled);
        int lacquer=pattern==3?HONEY:SNOWCAP;
        oval(d,LEAD,0,.008,-.006,.192,.158,.074,10);
        oval(d,lacquer,0,0,0,.183,.151,.073,10);
        for(int s:SIDE){
            plume(d,lacquer,GOLD,.094*s,.064,0,.158*s,.205,0,.113,-.21*s,false);
            if(fine){
                plume(d,colour,thread,.107*s,.097,.037,.151*s,.178,.019,.064,-.21*s,false);
                oval(d,pattern==1?PEACOCK:colour,.074*s,.018,.059,.059,.038,.017,7);
                rod(d,pattern==2?LEAD:thread,.018,s*.061,-.053,.065,s*.121,-.034,.06);
                rod(d,GOLD,.013,s*.011,.098,.055,s*.071,.054,.071);
            }
            rod(d,LEAD,.027,s*.045,.018,.079,s*.118,.048,.071);
            if(fine && unveiled<.8){
                oval(d,LEAD,.074*s,.012,.081,.043,.021,.011,7);
                oval(d,0xffedcc,.079*s,.015,.092,.013,.006,.004,6);
            }
            rod(d,thread,.03,s*.068,-.036,.074,s*.113,-.023,.064);
        }
        d.box(0,-.033,.079,.044,.028,.026,LEAD);
        d.box(0,.069,.075,.028,.061,.015,colour);
        if(fine)for(int s:SIDE){
            rod(d,colour,.014,0,-.064,.069,s*.027,-.089,.064);
            rod(d,LEAD,.013,s*.027,-.089,.064,s*.054,-.071,.06);
        }
        d.pop();d.pop();d.pop();
        if(close)for(int s:SIDE)fingers(d,s,fingerTone,fine);
        if(CuffStep.dancers(part) && (CuffStep.holding(braid) || braid==1))scale(d,fine);
        if(CuffStep.finder(part) && fine){
            var hand=wrist(1);
            d.push(hand.x*size/16.,hand.y*size/16.,hand.z*size/16.).scale(size/16.)
                .yaw(-.184).lean(.14);
            d.push(1.172,-.743,-1.226).scale(.598);
            MoonPin.dove(d,true);
            d.pop();d.pop();
        }
    }
    Vector3f gold(){
        boolean carry=CuffStep.holding(braid);
        var pos=palm(carry?-1:1).add(carry?-1.23F:1.574F,carry?.031F:-.542F,-.977F).mul(size/16);
        if(carry){
            var target=CuffStep.scale(part);
            pos.lerp(new Vector3f((float)target.x,(float)target.y,(float)target.z),(float)reach(-1));
        }
        return pos;
    }
    private void scale(FairPaint d,boolean fine){
        var p=gold();
        double t=reach(-1);
        d.push(p.x,p.y,p.z).scale(size/16.).yaw(braid==1?-.451:.344).lean(-.31+.162*cos(.204*time))
            .tip(1.046*t).scale(1.014-.103*t);
        MoonPin.stamp(d,fine,cos(.231*time));
        d.pop();
    }
    private void fingers(FairPaint d,int side,int tone,boolean fine){
        var p=palm(side);
        double extend=reach(side);
        if(extend>.001){
            d.push(p.x*size/16.,p.y*size/16.,p.z*size/16.).scale(size/16.)
                .lean(-atan(lead)*(1-extend)).yaw(DancersBow.WRIST_TURN*extend).tip(DancersBow.WRIST_TIP*extend);
            int count=fine?4:2;
            for(int j=0;j<count;j++){
                double x=(j-(count-1)*.5)*1.378/count;
                double curl=1-extend;
                d.push(-.614+x*extend,x*curl,-.23).tip(.34*curl);
                d.box(0,0,-.206,.389*curl+1.261/count*extend,1.334/count*curl+.321*extend,
                    1.183+extend*(.411-.53*abs(x)),tone);
                d.pop();
            }
            d.box(-.58,.062,.167,1.28, .449,.82,tone);
            d.push(.153,.077,.184).yaw(-.577);
            d.box(0,0,0,.396,.371,.911,tone);
            d.pop();d.pop();return;
        }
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
