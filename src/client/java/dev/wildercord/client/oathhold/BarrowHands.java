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
import dev.wildercord.world.sites.oathhold.BarrowFolk;
import dev.wildercord.world.sites.oathhold.BarrowBook;
import net.minecraft.client.Minecraft;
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

/** Feet follow the wheel path on a turn. The two shaft tips and both
 * grip targets coincide even for a short merchant. A returning visitor
 * sees the parcel they gave in the hands of the chosen neighbour. */
public record BarrowHands(BarrowFolk role,BarrowFolk.Step here,double t,float size,float yaw,
                          float lift,double stride,double speed,double greeting,boolean keeps,boolean active,
                          double wheel,float gaze){
    // Integrate motion of the actual axle in the world. A stalled cart
    // stays still even as the timetable continues behind the conversation.
    static final class Wheel {
        private double x,z;
        private double turn;
        private boolean settled;
        double on(double u,double v,float yaw){
            double angle=toRadians(yaw),a=-sin(angle),b=cos(angle);
            u+=BarrowFolk.REACH*a;
            v+=BarrowFolk.REACH*b;
            double dx=u-x,dz=v-z;
            if(settled && dx*dx+dz*dz<1)turn+=(a*dx+b*dz)/.441;
            settled=true;
            x=u;
            z=v;
            return turn;
        }
    }
    private static final Map<OathholdCitizen,Wheel> AXLES=new java.util.WeakHashMap<>();
    private static final RenderStateDataKey<BarrowHands> KEY=RenderStateDataKey.create(()->"wildercord:handcart");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    public static BarrowHands read(LivingEntityRenderState v){return v.getData(KEY);}
    public static void capture(OathholdCitizen actor,LivingEntityRenderState v,float f){
        var r=actor.barrow();
        if(r==null || actor.isPassenger() || actor.isSleeping())return;
        var p=Minecraft.getInstance().player;
        boolean selected=!r.seller() && p!=null && BarrowBook.state(BarrowBook.book(p),r.block())==r.part();
        var length=CityDress.height(actor.archetype(),actor.style())*v.scale;
        var yaw=Mth.rotLerp(f,actor.yBodyRotO,actor.yBodyRot);
        double t=actor.level().getGameTime()+f;
        double wheel=r.seller()?AXLES.computeIfAbsent(actor,k->new Wheel()).on(v.x,v.z,yaw):0;
        float gaze=actor.onRound()?0:Mth.clamp(v.yRot,-59,59);
        v.setData(KEY,at(r,t,yaw,length,actor.lastCall(),actor.onRound(),selected,wheel,gaze));
    }
    static BarrowHands at(BarrowFolk r,double t,float yaw,float size,long call,boolean active,boolean gift){
        return at(r,t,yaw,size,call,active,gift,r.step(t).miles()/.441,0);
    }
    private static BarrowHands at(BarrowFolk r,double t,float yaw,float size,long call,boolean active,boolean gift,
                                  double wheel,float gaze){
        var here=r.step(t);
        var before=r.step(t-1);
        var after=r.step(t+1);
        double speed=active?min(1,hypot(after.dx()-before.dx(),after.dz()-before.dz())*3.831):0;
        double stride=r.seller()?here.miles()*3.343+toRadians(here.yaw())*3.7:
            .317*t+.823*r.id();
        double wave=call<0?0:span(t-call,0,9,17,29);
        double lift=-1.149+.627*speed*abs(sin(stride))+.102*sin(t*.131+r.id())+.197*wave;
        return new BarrowHands(r,here,t,size,yaw,(float)lift,stride,speed,wave,gift,active,wheel,gaze);
    }
    private double direction(){return role.hand()*(here.guest()==1?1:-1);}
    Vector3f hand(int s){
        double f=sin(stride)*speed;
        double x,y,z;
        if(role.seller()){
            double reach=s==direction()?greeting:0;
            x=s*(4.91+.734*reach);
            y=16.634+.084*lift+3.473*reach;
            z=-5.791-1.414*reach;
        }else{
            double hold=keeps?1:greeting;
            x=s*(5.65-hold*3.28);
            y=13.691+lift+hold*4.47+.991*speed+greeting*2.051;
            z=.584-6.212*hold+4.173*s*f*(1-hold)-1.204*greeting;
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }

    Map<String,Quaternionf> joints(){
        var map=new HashMap<String,Quaternionf>(17);
        var slope=role.seller()?-.189-.094*speed:-.078-.09*greeting;
        float twist=(float)(.073*sin(stride)*speed+.317*greeting*direction());
        var spine=new Quaternionf().rotationYXZ(twist,(float)slope,(float)(speed*.049*cos(stride)));
        map.put("body",spine);
        float look=(float)(.178*cos(t*.067+role.id())-direction()*greeting*.718);
        if(!role.seller())look*=.45F;
        if(!active)look=(float)(look*.23-toRadians(gaze));
        map.put("head",new Quaternionf(spine).conjugate().mul(new Quaternionf().rotationYXZ(look,
            (float)((keeps?-.279:-.076)+.166*greeting*sin(t*.357)),(float)(-.054*cos(t*.154)))));
        map.put("hem",new Quaternionf().rotationY((float)(.097*speed*sin(stride))));
        map.put("cape",new Quaternionf().rotationX((float)(-.091-.27*speed+.057*cos(2*stride))));
        map.put("mouth",new Quaternionf().rotationX((float)(greeting*(.114+.094*cos(t*.714)))));
        double bearing=toRadians(180-yaw);
        for(int s:SIDE){
            FighterRig.reach(map,spine,lift,s,hand(s));
            double phase=stride+(s>0?0:PI);
            var step=role.step(t+(active?cos(phase)*2.523:0));
            double dx=(step.dx()-here.dx())*16/size,dz=(step.dz()-here.dz())*16/size;
            double up=max(0,sin(phase))*speed;
            FighterRig.plant(map,lift,s,(float)(s*2.42+cos(bearing)*dx-sin(bearing)*dz),
                (float)(1.621+up*3.748),(float)(s*.466+sin(bearing)*dx+cos(bearing)*dz),(float)(up*26));
        }
        return map;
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
            draw(d,distance<21*21?2:distance<43*43?1:0,light);
        });
        stack.popPose();
    }

    void draw(FairPaint d,int quality,int light){
        int cloth=Handcart.cloth(role);
        if(role.seller()){
            Handcart.draw(d,role,t,wheel,greeting,quality,light);
            for(int s:SIDE){
                var grip=hand(s).mul(size/16);
                // The keeper tips one hand up to ring the bell.
                double y=grip.y-(s==direction()?greeting*.217*size:0);
                double z=-.362*size;
                rod(d,RIM,.064,.443*s,.708,-BarrowFolk.REACH+.273,grip.x,y,z+.091);
                rod(d,BRASS,.076,grip.x,y,z-.081,grip.x,y,z+.093);
            }
            return;
        }
        // A round purse when they wait, a porter’s knot and a tag
        // bearing the colours of this cart after the visit.
        var a=hand(-1).mul(size/16);
        var b=hand(1).mul(size/16);
        var p=keeps?a.lerp(b,.5F):b;
        d.push(p.x,p.y,p.z).scale(size);
        if(keeps){
            d.box(0,.062,0,.361,.213,.249,PARCHMENT);
            d.box(0,.062,0,.067,.225,.261,cloth);
            d.box(0,.062,0,.373,.063,.262,cloth);
            for(int s:SIDE){
                d.push(s*.069,.201,0).lean(.548*s);
                d.box(0,0,0,.128,.064,.066,cloth);
                d.pop();
            }
            d.box(0,.182,.017,.066,.083,.094,GOLD);
        }else{
            d.tip(.176*cos(stride)*speed).lean(.091*sin(t*.159));
            d.box(0,-.084,0,.027,.171,.026,BRASS);
            turn(d,quality==2?8:5,cloth,-.357,0,-.29,.116,-.217,.113,-.141,.038,-.124,0);
            rim(d,-.172,.091,.031,.012,HONEY,6);
        }
        d.pop();
    }
}
