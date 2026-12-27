package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.Playbill;
import java.util.ArrayList;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** The ten letters become ten real paper lanterns. Only the brief launch
 * is public. The lights around the fountain are the reader's own copy.
 * Keep the painted silk in a separate batch from the brass fittings. */
final class LetterLights {
    private LetterLights(){}
    static final int[] COLOURS={VERMILION,CORAL,0xf93848,SKY,CLARET,HONEY,MOSS,JADE,ASH,0xff4522};
    private static final int TEA=0x075153,BLACK=0x26112a;
    record Light(int id,double x,double y,double z,double yaw,double roll,double k,double live){
        void locate(FairPaint d){d.push(x,y,z).yaw(yaw).lean(roll).scale(k);}
    }

    static Light lift(int id,double a,double t){
        double rise=step(a,1,214);
        double settle=step(a,263,LampBook.FLIGHT);
        double sx=id%2==0?-1:1;
        double x=sx*rise*(6.38*sin(.027*a)+2.463);
        double z=rise*(11.76-2.51*cos(.045*a));
        double y=2.537+rise*27.42+min(a,121)*.021+settle*4.633;
        double k=(.203+1.643*step(a,3,157))*(1-.978*settle);
        double yaw=PI*2*step(a,153,297)+.247*sin(t*.084);
        return new Light(id,x,y,z,yaw,.138*cos(t*.1),k,a);
    }

    static Light window(int id,double t){
        int n=id/2,s=id%2==0?-1:1;
        var a=t*.038+id*.752;
        double x=s*(5.07+3.103*n+.453*sin(a*.631));
        double y=7.281+2.483*n+.396*sin(a)+.566*cos(.647*a);
        double z=3.41-2.01*n+.61*cos(a);
        return new Light(id,x,y,z,-s*(.153+.09*n)+.258*sin(a*.37),.061*sin(a),1.113,-1);
    }

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos h,Identifier atlas){
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=mc.level.getGameTime()+f;
        Swallow.submit(c,mc,atlas,t);
        var cam=c.levelState().cameraRenderState;
        var base=h.offset(LampBook.DESK);
        double x=base.getX()+.5,y=base.getY()-1,z=base.getZ()+.5;
        double range=cam.pos.distanceToSqr(x,y+12,z);
        if(range>136*136 || !mc.level.hasChunkAt(base) || !mc.level.getBlockState(base).is(Blocks.GOLD_BLOCK) ||
                !mc.level.getBlockState(base.below()).is(Blocks.SEA_LANTERN) ||
                !cam.cullFrustum.isVisible(new AABB(x-24,y,z-14,x+24,y+43,z+19)))return;
        boolean fine=range<45*45,night=Playbill.night(mc.level.getOverworldClockTime());
        var group=new ArrayList<Light>();
        int seen=LanternRegister.letters(mc.player);
        for(var p:mc.level.players()){
            var flight=LanternRegister.air(p);
            if(flight==null || !h.equals(flight.root()) || !LampBook.valid(flight.story()) || p.isInvisibleTo(mc.player))continue;
            double age=t-flight.time();
            if(age<0 || age>=LampBook.FLIGHT)continue;
            if(p==mc.player)seen&=~(1<<flight.story());
            group.add(lift(flight.story(),age,t));
        }
        for(int i=0;i<LampBook.COUNT;i++)if((seen&1<<i)!=0)group.add(window(i,t));
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-cam.pos.x,y-cam.pos.y,z-cam.pos.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(atlas),(p,buffer)->{
            var d=new FairPaint(p,buffer,true);
            d.stallLight(night);
            counter(d,t,fine);
            for(var lamp:group){
                lamp.locate(d);
                lantern(d,lamp,t,fine);
                d.pop();
            }
        });
        if(!group.isEmpty())c.submitNodeCollector().order(2).submitCustomGeometry(stack,
            RenderTypes.entityCutoutCull(RegisterScreen.PRINT),(p,buffer)->{
                var d=new FairPaint(p,buffer,true);
                for(var a:group)paper(d,a,(v,u,w)->buffer.addVertex(p,v.x,v.y,v.z)
                    .setColor(0xffffffff).setUv(u/RegisterScreen.TW,w/RegisterScreen.TH)
                    .setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(p,0,1,0));
            });
        stack.popPose();
    }

    interface Silk {void corner(Vector3f p,float u,float v);}

    static void paper(FairPaint d,Light l,Silk print){
        l.locate(d);
        float u=39.5F+43*(l.id%5),v=41+85*(l.id/5);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            // The two corners of each arch grow in from the vertical
            // pilasters. Only paint the window, never the next frame.
            double h=-1.023;
            double last=19.98;
            for(int j=0;j<4;j++){
                double up=switch(j){case 0->.455;case 1->.727;case 2->.861;default->1.028;};
                double r=switch(j){case 0->19.98;case 1->16;case 2->10;default->.047;};
                float b=(float)(v+38-34*h),top=(float)(v+38-34*up);
                print.corner(d.pos(-last*.0291,h,.637),(float)(u-last),b);
                print.corner(d.pos(last*.0291,h,.637),(float)(u+last),b);
                print.corner(d.pos(r*.0291,up,.637),(float)(u+r),top);
                print.corner(d.pos(-r*.0291,up,.637),(float)(u-r),top);
                last=r;h=up;
            }
            d.pop();
        }
        d.pop();
    }

    static void lantern(FairPaint d,Light lamp,double t,boolean fine){
        int id=lamp.id,paint=COLOURS[id];
        double age=lamp.live;
        boolean launch=age>=0;
        glow(d);
        d.box(0,0,0,1.219,2.062,1.219,TEA);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            d.box(.631,0,.63,.091,2.282,.092,GOLD);
            d.box(0,-1.047,.641,1.391,.068,.078,HONEY);
            if(fine || launch){
                bend(d,HONEY,.034,-.594,.463,.649,-.456,.725,.649,0,1.026,.649,.456,.725,.649,.594,.463,.649);
                stone(d,paint,0,.998,.658,.237,.227);
                tassel(d,paint,.58,-1.135,.59,.738+.159*i,.228*sin(t*.142+id+.489*i));
            }
            d.pop();
        }
        for(int s:SIDE){
            d.box(0,s*1.122,0,1.534,.147,1.534,BRASS);
            d.box(0,s*1.217,0,1.459,.073,1.459,HONEY);
            d.box(0,s*1.292,0,1.276,.088,1.276,paint);
            d.box(0,s*1.366,0,1.143,.066,1.143,RIM);
        }
        turn(d,12,BRASS,-1.414,.537,-1.59,.234,-1.723,.208,-1.814,0);
        turn(d,8,TEA,1.36,.629,1.625,.496,1.816,.159,1.933,0);
        rim(d,1.613,.564,.084,.033,HONEY,8);
        oval(d,LIGHT,0,1.871,0,.138,.164,.138,8);
        tassel(d,paint,0,-1.703,0,.946,.21*sin(.131*t+id));
        if(!launch)return;
        pair(d,t,paint,1.02);
        for(int i=0;i<31;i++){
            double a=i*2.418+t*.037;
            double j=(t*.017+.313*i)%1;
            double v=sqrt(j)*2.321;
            d.push(v*cos(a),.837-5*j,v*sin(a)).lean(a).yaw(a*2);
            double r=.142*(1-j);
            d.box(0,0,0,r,r*1.76,r,i%3==1?paint:LIGHT);
            d.pop();
        }
        if(age>135 && age<304){
            for(int i=0;i<6;i++){
                double a=PI*i/3+.051*t;
                double r=5.27*span(age,135,189,247,304);
                d.push(r*cos(a),1.21*sin(i*3+.134*t),r*sin(a)).yaw(-a).scale(r*.103);
                Swallow.fly(d,t+i);
                d.pop();
            }
        }
    }

    private static void pair(FairPaint d,double t,int paint,double scale){
        for(int s:SIDE){
            d.push(s*.619,0,0).scale(scale).lean(s*.361*sin(.181*t));
            for(int i=0;i<6;i++){
                double a=.527-.124*i;
                plume(d,i==4?paint:i%2==0?HONEY:LIGHT,BRASS,0,.234-.092*i,.113,
                    s*(2.219-.186*i),.081-.122*i+2.117*a,.097*i,.521,.144*s,true);
            }
            d.pop();
        }
    }
    static void counter(FairPaint d,double t,boolean fine){
        d.push(0,1.574,.536);
        d.box(0,0,0,1.714,.742,.102,TEA);
        d.box(0,.399,0,1.843,.098,.148,GOLD);
        d.box(0,-.414,0,1.874,.115,.151,BRASS);
        for(int s:SIDE){
            d.box(.831*s,0,.042,.083,.831,.154,GOLD);
            for(int i=1;i<=3;i++){
                d.push(s*.211*i,0,.073).lean(.264*sin(.078*t+i));
                sun(d,i==1?.175:.104,6);
                d.pop();
            }
            d.push(.046*s,.531,-.39).tip(.417).lean(s*.177);
            d.box(.535*s,-.023,0,1.166,.118,.839,TEA);
            d.box(.559*s,.062,0,1.081,.096,.789,SILK);
            d.box(.559*s,.115,0,1.086,.024,.753,LIGHT);
            for(int i=0;i<5;i++)d.box(.501*s,.131,.118*i-.297,.671+.162*sin(i),.012,.038,i==0?VERMILION:BRASS);
            d.pop();
        }
        stone(d,JADE,0,0,.114,.382,.477);
        d.pop();
        if(!fine)return;
        d.push(-1.259,2.047,.092).lean(.137*sin(.062*t));
        turn(d,9,TEA,-.045,.173,.271,.249,.361,.142,.422,.142);
        rim(d,.376,.163,.054,.02,BRASS,9);
        rod(d,GOLD,.027,0,.353,0,-.519,1.537,-.106);
        plume(d,JADE,HONEY,-.091,.606,0,-.706,1.805,-.134,.368,.278,true);
        d.pop();
        d.push(1.247,2.031,.141);
        turn(d,12,BRASS,-.053,.197,.28,.266,.418,.081,.422,0);
        rim(d,.029,.278,.071,.02,HONEY,12);
        d.pop();
    }
}
