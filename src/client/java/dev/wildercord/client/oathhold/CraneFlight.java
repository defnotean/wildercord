package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.CranePassage;
import dev.wildercord.world.sites.oathhold.LampLetters;
import dev.wildercord.world.sites.oathhold.WingYard;
import dev.wildercord.world.sites.masters.SectSilk;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.TwinWindows;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** From the high lamps to the low pass over Abbey Road. Light from
 * the windows reaches both sides, even before the first visitor. */
final class CraneFlight {
    private CraneFlight(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos city,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.z-city.getZ()+268)>88 || abs(eye.x-city.getX())>112)return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var l=mc.level;
        double t=l.getGameTime()+(double)partial;
        double age=t-TwinWindows.lifted(mc.player);
        int book=TwinWindows.score(mc.player),blue=LampLetters.of(mc.player).memories();
        boolean night=Playbill.night(l.getOverworldClockTime());
        for(int side:SIDE){
            var check=city.offset(side<0?TwinWindows.FOLD:TwinWindows.LIGHT);
            if(!l.hasChunkAt(check) || !l.getBlockState(check).is(Blocks.GILDED_BLACKSTONE))continue;
            double x=check.getX()+.5,y=city.getY(),z=check.getZ()+.5;
            double dist=eye.distanceToSqr(x,y+6,z);
            boolean shop=dist<51*51 && camera.cullFrustum.isVisible(new AABB(x-5,y+1,z-9,x+5,y+16,z+9));
            boolean lamps=dist<72*72 && camera.cullFrustum.isVisible(new AABB(x-10,y+2,z-7,x+10,y+41,z+7));
            var bird=roam(side,t);
            double bx=x+bird.x,bz=z+bird.z,by=y+bird.y;
            double high=eye.distanceToSqr(bx,by,bz);
            boolean crane=high<79*79 && camera.cullFrustum.isVisible(new AABB(bx-7,by-6,bz-7,bx+7,by+6,bz+7));
            if(!shop && !lamps && !crane)continue;
            int lod=dist<18*18?2:dist<32*32?1:0;
            int detail=high<19*19?2:high<36*36?1:0;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.preserveFaces();
                if(shop){
                    shop(d,side,t,lod,night);
                    if(lod>0)shelf(d,side,t,lod,night,book,blue);
                }
                if(lamps)window(d,side,t,age,lod);
                if(crane)pass(d,side,t,detail,bird);
            });
            stack.popPose();
        }
    }

    static void shop(FairPaint d,int side,double t,int lod,boolean night){
        boolean blue=side>0;
        int wash=blue?0x147c87:0xbd1422;
        for(int v:SIDE){
            d.stallLight(night);
            FestivalLamp.fringe(d,side,v,blue,t,lod);
            // The two garlands are visible from both ends of the street.
            double z=4.87*v;
            Vector3f prev=d.pos(-3,7.999,z);
            for(int j=-2;j<=3;j++){
                double x=j*1.031,h=7.323+.076*j*j;
                var next=d.pos(x,h,z);
                d.thread(prev,next,.035,HONEY);prev=next;
                if(j>2)continue;
                double w=.128*sin(t*.077+v+j*.627);
                int k=j==0 && lod>0?1:0;
                d.push(x,h,z).lean(w).tip(.079*cos(t*.063+j*1.22));
                d.box(0,-.131,0,.039,.262,.039,wash);
                double r=j==0?.896:.718;
                d.push(0,-.227-.524*r,0).yaw(.224*cos(t*.117+j)).scale(r);
                FestivalLamp.light(d,blue!=(abs(j)==1),1,t+j,k);
                d.pop();
                if(lod>0)tassel(d,wash,0,-.218-r*1.08,0,.411,w*.51);
                d.pop();d.stallLight(night);
            }
        }
    }
    /** The eight lights under each roof carry the seven-row emblems
     * from the gates. A letter opens one and sets its colour. */
    static void shelf(FairPaint d,int side,double t,int lod,boolean night,int book,int blue){
        for(int s:SIDE)for(int j=0;j<4;j++){
            int id=(side>0?8:0)+(s>0?4:0)+j;
            boolean lit=TwinWindows.heard(book,id);
            double h=lit?1.364:.705;
            double a=.062*sin(.113*t+.71*j+s);
            d.stallLight(night);
            d.push(3*s,9,(j-1.5)*1.166).yaw(s*PI/2).lean(a);
            d.box(0,-h/2,0,.047,h,.046,HONEY);
            if(lit){
                d.push(0,-h-.439,0).yaw(.129*cos(.071*t+id)).scale(.836);
                FestivalLamp.light(d,(blue&1<<id)!=0,1,t,0);
                d.pop();
                h+=.903;
            }
            int hue=WingYard.gift(id).rgb;
            d.push(0,-h-.446,0).lean(-a*1.75);
            d.push(0,0,0).lean(PI/4);
            d.box(0,0,0,.617,.617,.141,lit?HONEY:BRASS);
            d.box(0,0,0,.539,.539,.162,lit?LEAD:0x482035);
            d.pop();
            if(lod>1){
                var crest=SectSilk.of(MastersRules.schoolId(id));
                for(int x=0;x<7;x++)for(int y=0;y<7;y++)if(crest.stitch(x,y))
                    d.box((x-3)*.056,(3-y)*.056,0,.057,.057,.177,brighten(hue,lit?128:48));
            }else d.box(0,0,0,.196,.196,.18,hue);
            if(lit && lod>1)tassel(d,hue,0,-.417,0,.459,a);
            d.pop();d.pop();
        }
    }
    record Arc(double x,double y,double z,double yaw,double pitch,double bank){}
    static final double PERIOD=302;
    private static double lift(double x){
        return 13.78+.173*x+2.283*exp(-pow((x-10)/4.83,2))-6.663*exp(-pow((x-2.066)/4.1,2));
    }
    static Arc roam(int s,double t){
        // Two birds, staggered so the long primaries have space at the
        // low pass. The turn leads the breast and the lamp trails it.
        double a=t*(2*PI/PERIOD)+(s>0?1.134:0);
        double c=cos(a),b=sin(a),u=22+19*c,x=(u-41)*s,z=14.33*b;
        double y=lift(u),dx=-19*s*b,dz=14.33*c;
        double dy=(lift(u+.03)-lift(u-.03))*(-19*b)/.06;
        return new Arc(x,y,z,atan2(-dx,-dz),atan2(dy,hypot(dx,dz))*.57,
            s*(.123+.229*pow(c,2)+.027*sin(.111*t)));
    }
    static void pass(FairPaint d,int s,double t,int lod,Arc q){
        glow(d);
        // The cord is suspended in the world vertical, with a small
        // pendulum lag on the turn. It doesn't inherit the bird's pitch.
        double k=t+13.387*s;
        d.push(q.x,q.y,q.z).yaw(q.yaw).scale(1.386);
        d.push(0,0,0).tip(q.pitch);
        RedCrown.fly(d,k,q.bank,lod,s>0);
        d.pop();
        double a=-.193-.083*sin(2*PI*k/33);
        d.push(0,a,-.19).lean(q.bank*.787+.087*sin(k*.139)).tip(-.224-.072*cos(k*.091));
        rod(d,GOLD,.038,0,0,0,0,-.781,0);
        d.push(0,-1.239,0).yaw(.48*sin(k*.123)).scale(.907);
        FestivalLamp.light(d,s>0,1,t,lod);
        d.pop();
        d.pop();d.pop();
    }
    static void window(FairPaint d,int s,double t,double age,int lod){
        // Turn up through the open chimney, then drift towards the road.
        int n=age>=0 && age<196?17:4;
        for(int j=0;j<n;j++){
            boolean burst=j>=4;
            double u=burst?(age-(j-4)*4)/148:((t+636+57*j+59*s)%228)/228;
            if(u<=0 || u>=1)continue;
            double a=j*2.42+u*2.81+.319*s;
            double v=span(u,0,.076,.821,1),h=step(u,.443,.738);
            double r=.619+(burst?.948:.27)*step(u,0,.284)+4.823*h;
            double x=cos(a)*r-s*h*3.11;
            double z=sin(a)*r;
            double y=2.447+u*(burst?32:28);
            d.push(x,y,z).yaw(a+u*1.03).lean(.127*sin(a+t*.098)).scale((burst?.675:.846)*v);
            FestivalLamp.light(d,s>0!=(burst && j%4==0),step(u,0,.117),t+j,
                j<4 && u<.33?lod:0);
            d.pop();
        }
    }

    static void takeoff(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var p=mc.player;
        long start=CranePassage.start(p);
        if(start<0 || mc.getCameraEntity()!=p || p.isInvisible())return;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double dt=p.level().getGameTime()-start+(double)f;
        if(dt<0)return;
        var eye=ctx.levelState().cameraRenderState.pos;
        var foot=p.getPosition(f);
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(foot.x-eye.x,foot.y-eye.y,foot.z-eye.z);
        boolean blue=TwinWindows.blue(TwinWindows.score(p));
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            spiral(d,blue,dt);
        });
        stack.popPose();
    }
    static void spiral(FairPaint d,boolean blue,double t){
        d.preserveFaces();
        glow(d);
        double u=step(t,0,CranePassage.WAIT),k=step(t,0,21);
        for(int i=0;i<3;i++){
            double a=t*.087+i*2*PI/3;
            double r=1.622+.315*sin(t*.083)+.073*cos(a);
            d.push(r*cos(a),.229+1.859*u+.27*sin(t*.15+i),r*sin(a))
                .yaw(PI-a).lean(.36).scale(.208*k);
            RedCrown.fly(d,t*1.49+i*7.44,.113,0,blue);
            d.pop();
        }
        for(int j=0;j<23;j++){
            double v=(t/55+j/23.)%1;
            double a=.113*t+j*2.41+v;
            double r=1.322+.351*sin(v*PI);
            d.push(cos(a)*r,.074+v*3.32,sin(a)*r).yaw(-a).tip(-.978+sin(a-t*.043)).lean(a);
            double q=.187*sin(PI*v)*k;
            d.box(0,0,0,.43*q,q,.042,j%3==0?(blue?JADE:CORAL):GOLD);
            d.pop();
        }
    }
}
