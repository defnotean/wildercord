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
import dev.wildercord.world.sites.oathhold.BowlRoad;
import dev.wildercord.world.sites.oathhold.LandingTurn;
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

/** A bearer carries a low wooden tray. If two players are looking
 * from opposite sides of the street they see the same single pot
 * cross the gap. Interpolate between the two actual hand positions
 * in the world, including on a turn and for two unequal heights. */
public record RelayHands(BowlRoad leg,BowlRoad.Beat beat,double t,float size,float yaw,
                         float lift,double stride,double speed,double stretch,Vector3f destination,LandingHands guest){
    public RelayHands(BowlRoad leg,BowlRoad.Beat beat,double t,float size,float yaw,
                      float lift,double stride,double speed,double stretch,Vector3f destination){
        this(leg,beat,t,size,yaw,lift,stride,speed,stretch,destination,null);
    }
    private static final RenderStateDataKey<RelayHands> KEY=RenderStateDataKey.create(()->"wildercord:hot_bowls");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    public static RelayHands read(LivingEntityRenderState v){return v.getData(KEY);}

    private boolean crossing(){return stretch>0 && beat.local()>=16 && beat.local()<40;}
    public static void capture(OathholdCitizen who,LivingEntityRenderState v,float f){
        if(who.runner()==null || !who.onBowlRoad() || who.isPassenger() || who.isSleeping())return;
        double t=who.level().getGameTime()+f;
        var frame=forActor(who,t,f,v.scale);
        if(frame.crossing() && !frame.beat.up()){
            var next=BowlRoad.link(frame.leg.number()+1);
            var that=who.level().getEntitiesOfClass(OathholdCitizen.class,who.getBoundingBox().inflate(2,1,2),
                a->a.runner()==next && a.onBowlRoad() && a.lastExchange()==who.lastExchange());
            if(!that.isEmpty()){
                var mate=that.getFirst();
                var receiver=forActor(mate,t,f,v.scale);
                var delta=mate.getPosition(f).subtract(who.getPosition(f));
                var target=frame.transform(receiver,new Vector3f((float)delta.x,(float)delta.y,(float)delta.z));
                frame=new RelayHands(frame.leg,frame.beat,t,frame.size,frame.yaw,frame.lift,frame.stride,
                    frame.speed,frame.stretch,target,frame.guest);
            }
        }
        v.setData(KEY,frame);
    }

    private static RelayHands forActor(OathholdCitizen who,double t,float f,float scale){
        float y=Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot);
        var guest=LandingHands.look(who,y);
        return at(who.runner(),t,y,CityDress.height(who.archetype(),who.style())*scale,who.lastExchange(),guest);
    }

    static RelayHands at(BowlRoad leg,double t,float yaw,float size,long start){
        return at(leg,t,yaw,size,start,null);
    }
    static RelayHands at(BowlRoad leg,double t,float yaw,float size,long start,LandingHands guest){
        boolean held=guest!=null && LandingTurn.role(guest.cue())==LandingTurn.PAUSE;
        var b=leg.beat(held?LandingTurn.at(guest.cue()):t);
        double speed=held?0:min(1,abs(leg.beat(t+1).distance()-leg.beat(t-1).distance())*4.62);
        double phase=b.distance()*3.083+leg.number()*.73;
        double turn=held || start<0?0:span(t-start,0,7,18,30);
        double wait=.048*cos(t*.166+leg.number())*turn;
        double lift=-1.226+.852*speed*abs(sin(phase))+.041*cos(t*.13*1.13)+wait+.35*turn;
        return new RelayHands(leg,b,t,size,yaw,(float)lift,phase,speed,turn,null,guest);
    }

    Vector3f transform(RelayHands other,Vector3f delta){
        var tray=other.centre();
        tray.rotateY((float)toRadians(180-other.yaw));
        return delta.add(tray).rotateY((float)toRadians(yaw-180));
    }
    private double rise(){return (beat.hot() && !crossing()?.23:0)-.137*speed*cos(2*stride)+.341*stretch;}
    private double fore(){return -5.91-1.453*stretch+.441*speed*sin(stride);}
    Vector3f centre(){
        return new Vector3f(0,(float)(18.981+lift+rise()),(float)fore()).mul(size/16);
    }
    Vector3f grip(int s){
        return new Vector3f(4.091F*s,(float)(18.92+lift+rise()),(float)fore());
    }

    Map<String,Quaternionf> joints(){
        float angle=(float)(.086*cos(stride)*speed+.027*sin(t*.042+leg.number()));
        var spine=new Quaternionf().rotationYXZ(angle,(float)(-.128-.124*stretch-.086*speed),
            (float)(speed*sin(stride)*.064));
        var all=new HashMap<String,Quaternionf>(18);
        var direction=new Quaternionf().rotationYXZ(
            (float)(sin(t*.082+leg.number())*.136*(1-stretch)),
            (float)(-.081-.23*stretch+.074*speed*cos(stride*2)),angle*.817F);
        if(guest!=null){
            guest.spine(this,spine);
            guest.head(this,direction);
        }
        all.put("body",spine);
        all.put("head",new Quaternionf(spine).conjugate().mul(direction));
        all.put("cape",new Quaternionf().rotationX((float)(-.104-.264*speed+.097*cos(stride*2))));
        all.put("hem",new Quaternionf().rotationY(angle*1.81F));
        all.put("mouth",new Quaternionf());
        double bearing=toRadians(180-yaw);
        for(int side:SIDE){
            FighterRig.reach(all,spine,lift,side,grip(side));
            double phase=stride+(side>0?0:PI);
            double up=max(0,sin(phase))*speed;
            double contact=cos(phase)*2.6;
            // A guest can keep a runner at the same spot through several laps.
            var future=speed==0?beat:leg.beat(t+contact);
            double dx=(future.x()-beat.x())*16/size,dz=(future.z()-beat.z())*16/size;
            float liftHeel=leg.to().deck()!=leg.from().deck()?4.54F:3.401F;
            FighterRig.plant(all,lift,side,(float)(side*2.46+cos(bearing)*dx-sin(bearing)*dz),
                (float)(1.62+up*liftHeel),(float)(side*.44+sin(bearing)*dx+cos(bearing)*dz),
                (float)(up*27));
        }
        return all;
    }
    public void submit(PoseStack stack,SubmitNodeCollector collector,BedrockGeoRig mesh,Identifier skin,
            int palette,int light,int overlay,double distance){
        var links=joints();
        boolean close=guest!=null && distance<24*24;
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        stack.pushPose();
        stack.scale(size/16,size/16,size/16);
        stack.translate(0,lift,0);
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->mesh.articulated(links,close?"talking_worker":"unarmed",palette,pose,ink,light,overlay,-1));
        stack.popPose();
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(ATLAS),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            if(close)guest.wear(d,this,links,palette,distance<17*17?2:1);
            trim(d,distance<28*28);
        });
        stack.popPose();
    }

    // Return the point on the tray directly under the pot. The top of
    // the rim is just high enough to conceal the underside of the base.
    Vector3f pot(){
        if(crossing()){
            if(beat.up())return null;
            double f=step(beat.local(),18,38);
            if(destination==null)return f>=.5?null:centre();
            var p=centre().lerp(destination,(float)f);
            return p.add(0,(float)(.251*sin(PI*f)),0);
        }
        return beat.hot()?centre():null;
    }

    void trim(FairPaint d,boolean fine){
        if(guest!=null)guest.thread(d,this,fine);
        var plate=centre();
        int ink=livery(beat.pot());
        d.push(plate.x,plate.y,plate.z).scale(size);
        int n=fine?12:7;
        turn(d,n,RIM,-.046,0,-.046,.201,-.014,.295,.013,.299,.022,.25,0,.219,0,0);
        rim(d,.012,.306,.026,.009,GOLD,n);
        for(int s:SIDE){
            d.box(.277*s,0,0,.116,.038,.137,RYE);
            d.box(.328*s,-.011,0,.093,.051,.141,HONEY);
        }
        // A tea towel hangs from the near grip on the outward run.
        int cloth=leg.number()%2==0?PEACOCK:CLARET;
        d.push(.222,-.016,.046).tip(-.069-speed*.148+.262*cos(stride));
        d.box(0,-.148,0,.118,.319,.038,cloth);
        d.box(0,-.211,0,.124,.026,.046,SILK);
        d.box(0,-.269,0,.121,.019,.046,CANDLE);
        d.pop();
        d.pop();

        var p=pot();
        if(p==null)return;
        d.push(p.x,p.y+.011,p.z).yaw(t*.012+leg.number());
        turn(d,n,PEACOCK,.003,.066,.036,.087,.061,.132,.164,.185,.212,.166);
        rim(d,.178,.194,.034,.009,BRASS,n);
        turn(d,n,ink,.214,.191,.243,.196,.293,.143,.329,.072,.329,0);
        rim(d,.233,.199,.021,.009,HONEY,n);
        oval(d,GOLD,0,.35,0,.049,.049,.049,7);
        if(fine){
            for(int i=0;i<6;i++){
                d.yaw(PI/3);
                d.push(0,.123,.173).lean(PI*.25);
                d.box(0,0,0,.051,.051,.015,LIGHT);
                d.pop();
            }
            d.push(.081,.32,.046);
            still(d,t+leg.number()*6,.106,.316);
            d.pop();
        }
        d.pop();
    }
}
