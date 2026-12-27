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
import dev.wildercord.world.sites.oathhold.Gardener;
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

/** The two grips follow the bail. Bucket and watering can are
 * distinct vessels. Only a confirmed exchange produces a stream
 * between them, or water on the plant when the keeper gets home. */
public record WateringHands(Gardener f,double t,double stride,double speed,float lift,float yaw,float size,
                           double meet,double pour,double work,double smell,boolean full){
    private static final RenderStateDataKey<WateringHands> KEY=RenderStateDataKey.create(()->"wildercord:watering");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    public static WateringHands read(LivingEntityRenderState v){return v.getData(KEY);}
    public static void capture(OathholdCitizen actor,LivingEntityRenderState v,float p){
        var role=actor.gardener();
        if(role==null || actor.isPassenger() || actor.isSleeping())return;
        float scale=CityDress.height(actor.archetype(),actor.style())*v.scale;
        float turn=Mth.rotLerp(p,actor.yBodyRotO,actor.yBodyRot);
        double t=actor.level().getGameTime()+p;
        v.setData(KEY,at(role,t,turn,scale,actor.lastPour(),actor.tending(),v.walkAnimationPos,v.walkAnimationSpeed));
    }

    static WateringHands at(Gardener f,double t,float yaw,float size,long shared,boolean near,double stride,double speed){
        long now=(long)t;
        double age=t-shared;
        double local=f.local(now)+(t-now);
        boolean poured=shared>=0 && age>=0 && age<f.period()-Gardener.MEET+43;
        double meet=near?span(local,322,339,374,385):0;
        double pour=near && poured?span(age,0,9,25,36):0;
        double work=near?span(local,3,17,37,51):0;
        double smell=near?span(local,141,152,163,172):0;
        double phase=.923*stride+f.id();
        double pace=min(1,speed*1.92);
        float lift=(float)(-1.172+.812*pace*abs(sin(phase))-.992*smell+
            (f.keeper()?.244:-2.014)*work+.069*sin(t*.093+f.id()));
        boolean full=f.keeper()?poured && age>13:local>23 && (!poured || age<12 || age>60);
        return new WateringHands(f,t,phase,pace,lift,yaw,size,meet,pour,work,smell,full);
    }
    private double hoist(){
        return f.keeper()?work*9.681:meet*3.483+pour*4.713-work*2.217;
    }
    private Vector3f grip(int s){
        double isCan=f.keeper()?1:0;
        double y=15.287+lift+hoist()+s*(.374*speed*cos(stride)-.093*work);
        double x=s*3.909+speed*.316*cos(stride);
        double z=-6.549-2.784*meet-(2.817-.647*isCan)*work+1.116*smell;
        return new Vector3f((float)x,(float)y,(float)z);
    }
    Map<String,Quaternionf> joints(){
        var m=new HashMap<String,Quaternionf>(17);
        var spine=new Quaternionf().rotationYXZ((float)(.081*speed*sin(stride)-.078*pour),
            (float)(-.087-.113*meet-(f.keeper()?-.071:.269)*work-.219*smell),
            (float)(.048*speed*sin(stride)));
        m.put("body",spine);
        m.put("head",new Quaternionf(spine).conjugate().mul(new Quaternionf().rotationYXZ(
            (float)(.161*sin(t*.064+f.id())*(1-meet)),(float)(-.052-.274*meet+.117*work+.162*smell),
            (float)(.047*sin(t*.143)+.193*smell))));
        m.put("hem",new Quaternionf().rotationY((float)(.171*speed*sin(stride))));
        m.put("cape",new Quaternionf().rotationX((float)(-.197-.331*speed+.071*cos(2*stride))));
        m.put("mouth",new Quaternionf().rotationX((float)((.116+.122*cos(t*.521+f.id()))*meet)));
        for(int s:SIDE){
            FighterRig.reach(m,spine,lift,s,grip(s));
            double b=stride+(s>0?0:PI);
            double up=max(0,sin(b))*speed;
            FighterRig.plant(m,lift,s,(float)(s*(2.281+.471*work)),
                (float)(1.69+up*3.33),(float)(s*(.38+1.672*work)+speed*4.942*cos(b)),(float)(up*24));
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
            (pose,ink)->mesh.articulated(links,"unarmed",palette,pose,ink,light,overlay,-1));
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
        var side=grip(-1);
        var end=grip(1);
        var center=side.lerp(end,.5F,new Vector3f());
        double slope=atan2(end.y-side.y,end.x-side.x);
        d.push(center.x,center.y,center.z).lean(slope);
        rod(d,OXIDE,1.12,-5,0,0,5,0,0);
        for(int s:SIDE){
            rod(d,GOLD,.493,s*4.83,0,0,s*4.17,-3.866,0);
            rimAt(d,s*4.028,-3.822,GOLD);
        }
        d.push(0,-3.86,0).tip(f.keeper()?work*.669:-pour*1.365);
        int n=detail==0?6:10;
        int tin=f.keeper()?0x208985:0x862d22;
        turn(d,n,DARK,-5.712,0,-5.695,3.373);
        turn(d,n,tin,-5.695,3.373,-5.291,3.814,-.012,4.068,1.484,4.113);
        turn(d,n,GOLD,1.184,4.249,1.793,4.381,1.901,3.738);
        turn(d,n,DARK,1.901,3.738,-4.825,3.471,-4.847,0);
        if(full || pour>0)turn(d,n,0x4de1ff,.74,3.919,.91,0);
        rim(d,-4.937,3.926,.612,.216,COPPER,n);
        if(detail>0){
            rim(d,-.074,4.212,.368,.144,COPPER,n);
            for(int s:SIDE){
                d.push(s*4.061,-2.417,0).yaw(s*PI/2).tip(PI*.5);
                CanalFlower.head(d,f.bed().street(),!f.keeper(),t,0);
                d.pop();
            }
        }
        if(f.keeper()){
            rod(d,tin,1.66,0,-3.63,-3.142,0,3.294,-8.041);
            rod(d,GOLD,2.46,0,3.062,-7.771,0,3.814,-8.512);
            if(work>.61 && full)stream(d,3.76,-8.677,.371,-9.191);
        }
        d.pop();
        if(!f.keeper() && pour>.677)stream(d,-3.664,-3.014,-10.93,-(2.03*16/size-17.72));
        d.pop();d.pop();
    }
    private void stream(FairPaint d,double y,double z,double target,double reach){
        glow(d);
        for(int k=0;k<14;k++){
            double a=(t*.082+k/14.)%1;
            double h=y+(target-y)*a*a;
            d.box(sin(13*k+t)*.35,h,z+(reach-z)*a,.483,.71,.74,k%3==0?0xedfeff:0x6ae5f8);
        }
    }
    private static void rimAt(FairPaint d,double x,double y,int tint){
        d.push(x,y,0).lean(PI*.5);
        turn(d,6,tint,-.7,0,-.621,.901,.621,.901,.7,0);
        d.pop();
    }
}
