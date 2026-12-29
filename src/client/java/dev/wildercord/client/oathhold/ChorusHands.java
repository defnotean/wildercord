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
import dev.wildercord.world.sites.oathhold.GroundDance;
import dev.wildercord.world.sites.oathhold.GroundEnd;
import org.jspecify.annotations.Nullable;
import dev.wildercord.world.sites.oathhold.StreetChorus;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import net.minecraft.client.Minecraft;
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

/** Watch the hands. The staff runs through two grip points. A
 * mallet tip meets the near drum skin on the downbeat. The silk
 * follows successive positions of the actual wands in the air. */
public record ChorusHands(StreetChorus f,double t,double stride,double speed,float lift,float yaw,float size,
                          double a,double cheer,boolean sealed,boolean playing,@Nullable GroundHands dance){
    public ChorusHands(StreetChorus f,double t,double stride,double speed,float lift,float yaw,float size,
                       double a,double cheer,boolean sealed,boolean playing){
        this(f,t,stride,speed,lift,yaw,size,a,cheer,sealed,playing,null);
    }
    private static final RenderStateDataKey<ChorusHands> KEY=RenderStateDataKey.create(()->"wildercord:chorus");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    public static ChorusHands read(LivingEntityRenderState v){return v.getData(KEY);}
    public static void capture(OathholdCitizen actor,LivingEntityRenderState v,float p){
        var role=actor.chorus();
        if(role==null || actor.isPassenger() || actor.isSleeping())return;
        var reader=Minecraft.getInstance().player;
        boolean sealed=reader!=null && role.story().in(LanternRegister.letters(reader));
        float scale=CityDress.height(role.costume().coat(),role.costume().wear(actor.style()))*v.scale;
        var turn=Mth.rotLerp(p,actor.yBodyRotO,actor.yBodyRot);
        double t=actor.level().getGameTime()+p;
        var view=at(role,t,turn,scale,actor.chorusTime(),actor.singing(),v.walkAnimationPos,
            v.walkAnimationSpeed,sealed);
        if(GroundDance.actor(role) && v.distanceToCameraSq<35*35){
            var voice=v.distanceToCameraSq<24*24?StreetVoices.pose(actor,turn,role.id()):null;
            view=GroundHands.dress(view,GroundEnd.frame(actor),voice,CityDress.palette(actor.skinTone(),actor.style()));
        }
        v.setData(KEY,view);
    }
    static ChorusHands at(StreetChorus role,double t,float turn,float size,long call,
                           boolean active,double pos,double vel,boolean sealed){
        double dt=t-call;
        double cheer=!active || call<0?0:span(dt,4,48,192,StreetChorus.DURATION);
        double a=(call>=0 && dt>=0 && dt<StreetChorus.DURATION && active?role.show(dt):role.move(t)).sweep();
        double stride=.951*pos+role.id()*1.517;
        double speed=active?min(1,vel*1.68):0;
        double bounce=active?.287*abs(cos(a*2))+.806*cheer*abs(sin(a)):0;
        double lift=-1.243+.651*speed*abs(sin(stride))+bounce+.078*sin(t*.118+role.id());
        return new ChorusHands(role,t,stride,speed,(float)lift,turn,size,a,cheer,sealed,active);
    }
    private double tap(int s){return playing?pow(.5+.5*s*sin(2*a),1.88):0;}
    private double sway(){return sin(a)*(.514+1.421*cheer);}
    private double press(){return (playing?.759:0)+cheer*2.621;}
    Vector3f hand(int s){return hand(s,a);}
    private Vector3f hand(int s,double p){
        if(dance!=null)return dance.hand(this,s,p);
        double x,y,z;
        switch(f.part()){
            case CROWN->{
                x=2.091+s*(1.121+.697*cos(p));
                y=18.181+lift+s*3.513+press()+.679*sin(2*p);
                z=-6.147-.53*s-.44*s*cos(p);
            }
            case SILK->{
                x=s*(9.83+2.43*cos(p-s*.45));
                y=18.97+lift+sin(p*1.38+s*1.41)*(4.16+2.784*cheer);
                z=-2.715+3.33*s*cos(p);
            }
            case DRUM->{
                x=s*(6.621-.533*tap(s));
                y=18.143+lift+(1-tap(s))*(2.23+cheer*2);
                z=-6.424+.691*s*cos(2*p);
            }
            default->{
                x=s*7.447+1.827*sin(p);
                y=20.471+lift+press()+(2+cheer)*s*cos(p);
                z=-4.564-2.067*s*sin(p);
            }
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    Map<String,Quaternionf> joints(){
        var m=new HashMap<String,Quaternionf>(17);
        float twist=(float)(.104*sin(stride)*speed+.111*sin(a)+.139*cheer*cos(a));
        float tilt=(float)((f.part()==StreetChorus.Part.SILK?.135:.067)*sway());
        var spine=new Quaternionf().rotationYXZ(twist,(float)(-.054-.081*speed+.08*cheer),tilt);
        if(dance!=null)spine=dance.spine(this);
        m.put("body",spine);
        m.put("head",new Quaternionf(spine).conjugate().mul(new Quaternionf().rotationYXZ(
            (float)(.237*sin(a-.43)),(float)(-.075+.119*cheer+.083*cos(a*2)),-tilt*.473F)));
        if(dance!=null)m.put("head",new Quaternionf(spine).conjugate().mul(dance.head()));
        m.put("hem",new Quaternionf().rotationY((float)(.171*speed*sin(stride))));
        m.put("cape",new Quaternionf().rotationX((float)(-.197-.33*speed+.094*cos(2*stride))));
        m.put("mouth",new Quaternionf().rotationX(playing?(float)(.12+.107*cos(4*a)):0));
        for(int s:SIDE){
            FighterRig.reach(m,spine,lift,s,hand(s));
            if(dance!=null && dance.part()!=GroundDance.WALK){dance.step(m,this,s);continue;}
            double b=stride+(s>0?0:PI);
            double up=max(0,sin(b))*speed;
            double step=cheer*max(0,s*sin(a));
            FighterRig.plant(m,lift,s,(float)(s*2.356+1.3*step*s+tilt*1.79),
                (float)(1.65+up*3.826+step*1.686),(float)(s*.412+speed*5.37*cos(b)+s*step*1.47),
                (float)(up*24-step*12));
        }
        return m;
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
            (pose,ink)->mesh.articulated(links,dance==null?"unarmed":"talking_worker",palette,pose,ink,light,overlay,-1));
        stack.popPose();
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(ATLAS),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            draw(d,distance<21*21?2:distance<43*43?1:0,light);
        });
        stack.popPose();
    }

    void draw(FairPaint d,int detail,int light){
        d.push(0,0,0).scale(size/16);
        int cloth=ChorusBadge.field(f),trim=ChorusBadge.fringe(f);
        if(dance!=null)dance.draw(d,this,detail,trim);
        switch(f.part()){
            case CROWN->staff(d,detail,cloth);
            case DRUM->drum(d,detail,cloth);
            case LAMP->lamps(d,detail,cloth,light);
            case SILK->{for(int s:SIDE)ribbon(d,s,detail,s==1?cloth:trim);}
        }
        // A gold seal on the costume responds to the individual viewer.
        if(sealed){
            d.push(0,21.443+lift,-3.27).scale(1.437);
            glow(d);
            sun(d,1,6);
            d.pop();
        }
        d.pop();
    }

    private void staff(FairPaint d,int detail,int cloth){
        var grip=dance==null?hand(-1):dance.grip(this,-1,a);
        var high=hand(1);
        var stem=high.sub(grip,new Vector3f()).normalize();
        var foot=grip.fma(-12,stem,new Vector3f());
        var head=high.fma(30,stem,new Vector3f());
        // June slides the same length of shaft through her hands
        // when she rests its ferrule on the cobbles.
        if(dance!=null && stem.y>.01){
            float drop=(float)((.48-foot.y)/stem.y);
            float move=drop>0?drop:drop*(float)dance.lower();
            foot.fma(move,stem);
            head.fma(move,stem);
        }
        rod(d,OXIDE,1.357,foot.x,foot.y,foot.z,head.x,head.y,head.z);
        rod(d,GOLD,.341,foot.x,foot.y,foot.z-.69,head.x,head.y,head.z-.69);
        for(int i:new int[]{-11,11,14,23,26}){
            var p=grip.fma(i,stem,new Vector3f());
            d.push(p.x,p.y,p.z).lean(-atan2(stem.x,stem.y));
            rim(d,0,1.318,1.481,.276,i==14?cloth:HONEY,7);
            d.pop();
        }
        d.push(head.x,head.y,head.z).scale(16.521).lean(-atan2(stem.x,stem.y));
        glow(d);
        ChorusBadge.standard(d,f,t,cheer,detail);
        d.pop();
    }
    private void drum(FairPaint d,int detail,int cloth){
        double y=14.752+lift,z=-7.192;
        int n=detail==0?8:12;
        d.push(0,y,z).tip(PI/2);
        turn(d,n,cloth,-3.42,4.81,-1.42,5.641,1.42,5.641,3.42,4.81);
        for(int s:SIDE){
            rim(d,s*3.413,5.291,1.033,.233,BRASS,n);
            turn(d,n,SILK,s<0?-3.71:3.71,s<0?0:5,s<0?-3.71:3.71,s<0?5:0);
            rim(d,s*3.734,1.924,.095,.052,VERMILION,n);
        }
        if(detail>0)for(int i=0;i<n;i++){
            double angle=i*2*PI/n;
            d.push(0,0,0).yaw(angle);
            for(int s:SIDE)d.line(0,0,5.71,s*1.656,s*2.964,4.876,.151,LIGHT);
            d.box(0,0,5.687,.74,.812,.33,HONEY);
            d.pop();
        }
        d.pop();
        for(int s:SIDE){
            beam(d,LEAD,1.268,.361,s*3.13,23+lift,-.98,s*4.58,y,z-1.732);
            var p=hand(s);
            double hit=tap(s);
            double x=s*(3.362-hit*1.011),h=y+10.846-8.936*hit,b=z-5.921+1.052*hit;
            rod(d,GOLD,.503,p.x,p.y,p.z,x,h,b);
            oval(d,VERMILION,x,h,b,1.181,1.237,1.139,detail==2?8:5);
            if(hit>.93 && detail>0)glint(d,x+s*1.27,h+.88,b,1.031,LIGHT);
        }
    }
    private void lamps(FairPaint d,int detail,int cloth,int light){
        var l=hand(-1);
        var r=hand(1);
        var dir=r.sub(l,new Vector3f()).normalize();
        var left=l.fma(-8,dir,new Vector3f());
        var right=r.fma(8,dir,new Vector3f());
        rod(d,RIM,1.034,left.x,left.y,left.z,right.x,right.y,right.z);
        for(int s:SIDE){
            var p=s>0?right:left;
            d.push(p.x,p.y,p.z).tip(.356*cos(a+s*1.07)).lean(.294*sin(a-.64)+s*.19);
            lamp(d,detail,cloth,light,a+s*1.72);
            d.pop();
        }
    }
    static void lamp(FairPaint d,int detail,int cloth,int light,double phase){
        int n=detail==2?10:6;
        d.box(0,-1.786,0,.314,4.52,.381,OXIDE);
        rim(d,.16,1.341,.995,.281,GOLD,7);
        turn(d,n,cloth,-12.93,0,-11.51,2.652,-9.743,3.613,-5.43,3.612,-3.42,2.179,-2.968,0);
        glow(d);
        turn(d,n,LIGHT,-10.433,3.36,-9.12,3.992,-6.333,3.992,-4.828,3.397);
        for(int s:SIDE)rim(d,-7.6+s*3.35,3.224,.701,.137,GOLD,n);
        d.lit(light);
        if(detail>0)for(int i=0;i<n;i++){
            d.push(0,-7.544,0).yaw(2*PI*i/n);
            d.box(0,0,3.87,.244,5.8,.288,cloth);
            d.pop();
        }
        if(detail>0)tassel(d,cloth,0,-12.361,0,6.172,.463*sin(phase-1));
    }

    private void ribbon(FairPaint d,int s,int detail,int ink){
        var first=hand(s);
        var grip=first.add(s*6.362F,(float)(3.938*sin(a+s)),-2.47F,new Vector3f());
        rod(d,HONEY,.527,first.x,first.y,first.z,grip.x,grip.y,grip.z);
        int n=detail==2?33:detail==1?21:11;
        var prev=grip;
        var bottom=grip;
        for(int i=1;i<=n;i++){
            double u=i/(double)n;
            double p=a-u*(3.426+cheer*2.251);
            var arm=hand(s,p);
            double flow=p*1.78+s*.87;
            double x=arm.x+s*(6.362+u*(6.887+6.416*sin(flow)));
            double y=arm.y+3.938*sin(p+s)+u*((10.13+cheer*6.371)*cos(flow)-2.091);
            double z=arm.z-2.47+u*(24.457+4.561*sin(flow));
            double width=(2.664+.813*cheer)*min(1,u*11)*min(1,(1-u)*4);
            double twist=1.48*sin(flow*.779);
            double dx=width*sin(twist),dy=width*cos(twist);
            if(dance!=null)y=max(.24+abs(dy),y+(.38-y)*dance.brush()*u*u);
            var hi=d.pos(x+dx,y+dy,z);
            var lo=d.pos(x-dx,y-dy,z);
            if(i==1)prev=bottom=d.pos(grip.x,grip.y,grip.z);
            int color=i%9==4?GOLD:brighten(ink,(int)(37+37*sin(flow)));
            if(dance!=null && u>.78)color=dance.cuff(color);
            d.panel(prev,hi,lo,bottom,color);
            d.panel(hi,prev,bottom,lo,tone(color,189));
            if(detail>0){
                d.thread(prev,hi,.014,LIGHT);
                d.thread(bottom,lo,.009,HONEY);
            }
            prev=hi;
            bottom=lo;
        }
    }
}
