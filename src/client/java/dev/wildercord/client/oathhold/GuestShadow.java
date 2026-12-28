package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FifthShadow;
import dev.wildercord.world.sites.oathhold.Understudy;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.WillowScreen.*;
import static java.lang.Math.*;

/** The face of the paper is towards +Z. The passenger performs on a
 * strip of bank in front of the poleman. Keep his ink between the
 * gunwale and the waves. All player readings happen at extraction. */
final class GuestShadow {
    private GuestShadow(){}
    private static final int SEAM=0x6c143d, LACQUER=0xc21932, BRICK=0x9c1731,
        DARK=0x39163a, TEAL=0x116368, HOT=0xff7731, SILVER=0xffed94;
    record Pose(double x,double up,double bow,double stride,double swing,boolean dance,boolean hat){
        boolean ending(){return dance || hat;}
        double tow(){return clamp((x+.41)/2.86,0,1);}
        double raised(){return clamp(up*1.44,0,1);}
    }
    static Pose pose(Minecraft mc,int scene,FifthShadow role,double x,double y,double z,float f,double t){
        var p=mc.player;
        if(p.isSpectator() || !p.isAlive() || p.isInvisible())return null;
        // When you come back to the last house the cast keeps your cutout.
        if(scene==3 && (role.returns() || role.earned())){
            double a=t*PI/13;
            if(role.dance())return new Pose(.115*sin(a),.128*abs(sin(a)),0,sin(a),cos(a),true,false);
            double bow=pow(.5+.5*cos((t+201-64)*PI/77),2);
            return new Pose(.11,.0,bow*.815,0,0,false,true);
        }
        var foot=p.getPosition(f);
        if(abs(foot.x-x)>3.912 || abs(foot.z-z-.5)>1.31 || foot.y<y+.935 || foot.y>y+2.72 ||
            p.isPassenger() || p.isSleeping() || p.getLookAngle().z>-.24)return null;
        double crouch=clamp((1.62-p.getEyeHeight())/.335,0,1);
        double walk=p.walkAnimation.position(f);
        double speed=clamp(p.walkAnimation.speed(f)*1.69,0,1);
        return new Pose(foot.x-x,clamp(foot.y-y-1,0,1.39),crouch,
            sin(walk*.781)*speed,cos(walk*.781)*speed,false,false);
    }

    // Three times round the gold inlay. The third cue unfurls towards
    // the landing, like the string being hauled out of the water.
    static void cue(FairPaint d,int i,double t,Pose actor){
        double x=i==2?-3:0;
        double u=(t%43)/43;
        for(int j=0;j<2;j++){
            d.push(x,1.019+j*.002,.5).yaw(PI*.25);
            double r=.245+.09*sin(PI*u)+j*.113;
            for(int side:new int[]{-1,1}){
                int c=j==0?0xfff190:0xff9b38;
                d.patch(side*r,0,0,.041,r*2+.029,c);
                d.patch(0,0,side*r,r*2-.021,.041,c);
            }
            d.pop();
        }
        for(int j=0;j<8;j++){
            double a=t*.057+j*PI*.25;
            d.push(x+.646*sin(a),1.022,.5+.646*cos(a)).yaw(a+.785);
            d.patch(0,0,0,.104,.104,j%2==0?SILVER:HOT);
            d.pop();
        }
        if(i==2){
            for(int j=1;j<12;j++){
                double v=j*.5-3;
                if(actor!=null && v<actor.x-.15)continue;
                int c=(j+12-(int)(12*u))%12<=2?SILVER:HOT;
                for(int s:new int[]{-1,1}){
                    d.push(v,1.016,.5+s*.065).yaw(s*.841);
                    d.patch(0,0,0,.188,.043,c);
                    d.pop();
                }
            }
        }
    }
    static double bodyX(Pose p,int i){
        if(i==2)return .083+.621*clamp(p.x,-3.31,3.31);
        return clamp((i==1?.77:i==3?.418:.924)+.528*p.x,-2.156,2.183);
    }
    static void draw(FairPaint d,int i,double t,Pose p,double ferry){
        double x=bodyX(p,i),y=-.963+(i==1?.695:.551)*p.up;
        double a=t*.149;
        double jump=p.raised();
        double step=p.stride;
        double lift=p.dance?.882:jump;
        double bend=(p.hat?.384:.963)*p.bow+.043*sin(t*.129)+.151*jump+(p.dance?.273*p.stride:0);
        if(i==2){
            // The low stone landing is a second plane. The player's
            // sleeve catches the line as it draws level with the bow.
            cut(d,TEAL,.151,-2.84,-1.424,2.82,-1.424,2.747,-.938,-2.632,-.938);
            slip(d,SILVER,.154,0,-.979,5.401,.026,0);
            double v=ferry+1.113,w=x-.531;
            double prev=v,h=-.695;
            for(int j=1;j<=14;j++){
                double f=j/14.;
                double b=v+(w-v)*f;
                double c=-.695+(.736+.044*p.swing)*f-(1-p.tow())*f*(1-f)*1.692;
                limb(d,BRICK,.155,prev,h,b,c,.038);prev=b;h=c;
            }
        }else{
            cut(d,TEAL,.151,x-.522,-1.314,x+.496,-1.314,x+.625,-.956,x-.586,-.956);
            slip(d,HOT,.154,x,-.977,1.207,.031,0);
        }
        d.push(x,y,.156);
        for(int s:new int[]{-1,1}){
            double k=s<0?.000:.002;
            double dx=s*(.129+.207*step)+.094*p.bow;
            double dy=.143*max(s*p.swing,0)+.154*jump*(s<0?1:.25);
            double knee=dx*.72-.121*p.bow-.139*jump-.136*dy;
            limb(d,DARK,k,.033*s,.476,knee,.242+.5*dy,.132);
            limb(d,DARK,k,knee,.242+.5*dy,dx,.044+dy,.094);
            slip(d,DARK,k+.001,dx-.051,.059+dy,.206,.084,-s*.25*step);
        }
        d.push(.056*p.bow,.398-.042*p.bow+.021*abs(step),.004).lean(bend);
        // Back sleeve, front edge and two different brass cuffs.
        double handY=.129+lift*.728+.133*step;
        limb(d,SEAM,.001,.04,.476,.415,handY,.145);
        disc(d,SEAM,.415,handY,.002,.079,8);
        cut(d,LACQUER,.004,-.303,-.103,.29,-.103,.131,.502,-.116,.502);
        slip(d,SILVER,.006,0,.213,.369,.061,0);
        slip(d,BRICK,.007,.122,.333,.076,.33,-.315);
        slip(d,SEAM,.007,0,.512,.12,.181,0);
        disc(d,SEAM,.006,.706,.008,.207,12);
        disc(d,DARK,.152,.881,.009,.12,9);
        slip(d,HOT,.01,.052,.793,.489,.073,-.08);
        disc(d,SILVER,-.143,.719,.011,.028,7);
        double scarf=.148*sin(a)+.163*jump;
        limb(d,BRICK,.012,.136,.53,.411,.432+scarf,.118);
        limb(d,LACQUER,.012,.411,.432+scarf,.597,.388+scarf*1.25,.081);
        // Palm lifted on takeoff. Sweeping through the bow brings the
        // same sleeve down at the waist. The rope tugs back on it.
        double reach=i==2?.524:.348+.134*p.bow;
        double palm=i==2?.603+.059*p.swing:.297+.731*lift-.109*step;
        if(!p.hat){
            limb(d,SEAM,.013,-.021,.477,-.254,.285+.387*lift,.174);
            limb(d,BRICK,.015,-.254,.285+.387*lift,-reach,palm,.136);
            disc(d,SILVER,-reach,palm,.016,.084,9);
            disc(d,SEAM,-reach,palm,.018,.057,7);
        }
        d.pop();
        d.pop();
        if(p.ending())ferryman(d,t,p,ferry,x+.056*p.bow-.468*sin(bend),
            y+.398-.042*p.bow+.468*cos(bend));
        if(p.dance || p.up>.236){
            for(int j=0;j<6;j++){
                double q=(j*.1639+t*.023)%1;
                double w=x+(j%2==0?1:-1)*(.47+.683*q+.093*cos(j+t*.1));
                double v=.209+.994*q;
                if(abs(w)<2.832){
                    slip(d,BRICK,.181,w,v,.092,.092,.756+q*3);
                    slip(d,HOT,.182,w+.052,v+.052,.064,.064,.756+q*3);
                }
            }
        }
    }
    private static double ease(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0,1);
        return u*u*(3-2*u);
    }
    // A single cutout changes hands and settles on Noll's head. Both
    // cuffs follow the same brim, including the return on the next bar.
    private static void ferryman(FairPaint d,double t,Pose p,double ferry,double sx,double sy){
        double u=t%154;
        double give=ease(u,6,32)-ease(u,125,150);
        double hold=ease(u,33,49)-ease(u,108,125);
        double wear=ease(u,50,77)-ease(u,94,107);
        double step=p.dance?p.stride:0;
        double beat=abs(step);
        double x=ferry-.109;
        double y=-.814+.048*sin(t*.07853982);
        double hip=y+.439+.101*beat,lean=p.dance?-.134+.297*step:-.124-.241*give+.271*wear;
        for(int s:new int[]{-1,1}){
            double foot=x+s*(.143+.161*step);
            double high=y+.187*max(0,s*step);
            double knee=(foot+x)*.5+.126+.112*max(0,s*step);
            limb(d,DARK,.133,x+.064*s,hip,knee,hip-.175,.124);
            limb(d,DARK,.134,knee,hip-.175,foot,high,.091);
            slip(d,DARK,.136,foot+.044,high,.181,.081,0);
        }
        d.push(x,hip,.137).lean(lean);
        cut(d,DARK,.001,-.232,-.081,.158,-.081,.122,.457,-.123,.522);
        slip(d,TEAL,.002,-.022,.092,.364,.069,0);
        slip(d,DARK,.003,0,.507,.128,.219,0);
        disc(d,DARK,0,.697,.005,.187,11);
        disc(d,SILVER,.119,.681,.006,.026,7);
        limb(d,DARK,.007,-.046,.446,-.31,.214+.244*beat,.122);
        limb(d,DARK,.008,-.31,.214+.244*beat,-.398,.043+.692*beat,.099);
        if(p.dance){
            cut(d,DARK,.009,-.427,.74,.421,.74,.051,1.014,-.051,1.014);
            slip(d,HOT,.01,0,.79,.481,.044,0);
            limb(d,DARK,.011,.051,.438,.256,.42-.187*step,.129);
            limb(d,DARK,.012,.256,.42-.187*step,.468,.527-.34*step,.107);
        }
        d.pop();
        if(p.dance)return;
        double fx=x-.446*sin(lean),fy=hip+.446*cos(lean);
        double hx=x-.786*sin(lean),hy=hip+.786*cos(lean);
        double bx=.036-.298*give;
        double cx=bx+wear*(hx-bx),cy=.009+.218*give+wear*(hy-.227)+.121*sin(PI*wear);
        double angle=lean*wear+.17*sin(PI*give);
        double edge=.268*cos(angle),lift=.268*sin(angle);
        double ax=(1-hold)*(cx+edge)+hold*(sx-.26);
        double ay=(1-hold)*(cy+lift)+hold*(sy-.256);
        sleeve(d,sx,sy,ax,ay,BRICK,-1);
        double q=ease(u,14,30)-ease(u,125,137);
        sleeve(d,fx,fy,(1-q)*(fx+.174)+q*(cx-edge),(1-q)*(fy-.242)+q*(cy-lift),DARK,1);
        d.push(cx,cy,.176).lean(angle);
        cut(d,BRICK,.001,-.382,0,.381,0,.061,.222,-.056,.222);
        slip(d,HOT,.003,0,.024,.742,.041,0);
        d.pop();
    }
    private static void sleeve(FairPaint d,double x,double y,double u,double v,int c,int dir){
        double a=(x+u)*.5+.157*dir,b=(y+v)*.5-.124;
        limb(d,c,.168,x,y,a,b,.14);
        limb(d,c,.17,a,b,u,v,.105);
        disc(d,SILVER,u,v,.172,.079,8);
        disc(d,c,u,v,.174,.052,7);
    }
    private static void limb(FairPaint d,int c,double z,double x,double y,double a,double b,double w){
        slip(d,c,z,(x+a)*.5,(y+b)*.5,hypot(a-x,b-y)+.047,w,atan2(b-y,a-x));
    }

    static void follow(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var p=mc.player;
        if(p.isInvisible() || p.isPassenger() || mc.getCameraEntity()==p && mc.options.getCameraType().isFirstPerson()
            || !Understudy.lit(p))return;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var at=p.getPosition(f);
        var eye=ctx.levelState().cameraRenderState.pos;
        if(eye.distanceToSqr(at)>900)return;
        double yaw=toRadians(Mth.rotLerp(f,p.yBodyRotO,p.yBodyRot));
        double t=mc.level.getGameTime()+(double)f;
        double r=.735+.078*cos(t*.07);
        var from=at.add(0,p.getEyeHeight()-.034,0);
        var to=from.add(r*cos(yaw)+.247*sin(yaw),.215+.112*sin(t*.127),r*sin(yaw)-.247*cos(yaw));
        if(mc.level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p))
                .getType()!=HitResult.Type.MISS)return;
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(to.x-eye.x,to.y-eye.y,to.z-eye.z);
        int silk=Understudy.role(p).dance()?1:0;
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.preserveFaces();glow(d);
            d.push(0,0,0).yaw(PI/2-yaw+.257*sin(t*.113)).lean(.109*cos(t*.13)).scale(.187);
            FishLantern.shape(d,silk,t*2.18,1);
            d.pop();
        });
        stack.popPose();
    }
}
