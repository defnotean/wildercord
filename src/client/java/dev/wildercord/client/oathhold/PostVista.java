package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static java.lang.Math.*;

/** A swallow marks the next person on the visitor's address.
 * The public handover plays only when both workers reach the press. */
final class PostVista {
    private PostVista(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double dx=eye.pos.x-home.getX(),dz=eye.pos.z-home.getZ();
        if(abs(max(abs(dx),abs(dz))-PostRoad.LINE)>79)return;
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var address=CourierVoice.to(CourierVoice.ink(mc.player));
        boolean night=Playbill.night(mc.level.getOverworldClockTime());
        for(var stop:PostRoad.ALL){
            double u=dx-stop.x0()-.5,v=dz-stop.z0()-.5,ds=u*u+v*v;
            if(ds>79*79)continue;
            var marker=stop.local(2,0,0).offset(home);
            if(!mc.level.hasChunkAt(marker) || !mc.level.getBlockState(marker).is(Blocks.GOLD_BLOCK))continue;
            double x=home.getX()+stop.x0()+.5,z=home.getZ()+stop.z0()+.5,y=home.getY();
            var view=new AABB(x-12,y,z-12,x+12,y+18,z+12);
            if(!eye.cullFrustum.isVisible(view))continue;
            var runner=PostFolk.get(stop.id()*2+1);
            boolean target=address!=null && address.road()==stop;
            double q=runner.local(t);
            double beat=q*2%1;
            boolean due=beat>.416 && beat<.583 && ds<29*29;
            if(due || target){
                var both=mc.level.getEntitiesOfClass(OathholdCitizen.class,view,e->e.courierPost()!=null &&
                    e.courierPost().road()==stop && !e.isInvisible() && e.isAlive());
                if(due)due=both.size()==2 && both.stream().allMatch(a->a.lighting() && a.distanceToSqr(x,y+1,z)<5.19);
                if(target)for(var a:both)if(a.courierPost()==address){
                    var p=a.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
                    var stack=c.poseStack();
                    stack.pushPose();
                    stack.translate(p.x-eye.pos.x,p.y-eye.pos.y,p.z-eye.pos.z);
                    c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                        var d=new FairPaint(pose,ink,true);
                        d.push(0,2.557+.123*cos(t*.141),0).yaw(t*.048).scale(.549);
                        BrassWing.bird(d,stop.tint(),t,1,true,ds<24*24?1:0);
                        d.pop();
                        for(int i=0;i<4;i++){
                            double w=t*.121+i*PI*.5;
                            glint(d,.443*sin(w),2.49+.241*cos(w),.43*cos(w),.038+.019*cos(3*w),0xffed7a);
                        }
                    });
                    stack.popPose();
                }
            }
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            boolean parcel=due;
            int detail=ds<21*21?2:ds<42*42?1:0;
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,0,0).yaw(-stop.turn()*PI/2);
                lane(d,stop,t,detail,parcel,target);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void lane(FairPaint d,PostRoad stop,double t,int detail,boolean parcel,boolean guide){
        int c=stop.tint();
        int h=stop.road()*17+stop.station();
        double z=(stop.wind()%2==0?6:-6);
        double now=t+13.77*h;
        if(stop.kind()!=PostRoad.Kind.YARD){
            for(int s:SIDE){
                int height=stop.kind()==PostRoad.Kind.PRESS?5:stop.kind()==PostRoad.Kind.WINGS?8:7;
                d.push(2.617*s,height+.63,0).yaw(s>0?PI:0);
                sash(d,c,stop.colour().heart,now+s*8,h+s,height-3,detail);
                d.pop();
            }
        }
        if(detail>0)for(int s:SIDE){
            d.push(3*s,2.029,z*s);
            for(int j=0;j<4;j++){
                d.push(.083*cos(j+h),.045+j*.063,0).yaw(.146*sin(j*2));
                d.box(0,0,0,.657,.06,.459,j==0 || j==3?0xfce0a6:tone(c,173));
                d.pop();
            }
            d.box(.133,.251,0,.112,.06,.496,0x7e2a22);
            d.pop();
        }
        if(stop.kind()==PostRoad.Kind.PERCH){
            d.push(.238*cos(now*.042),8.977,0).yaw(.284*cos(now*.039)).scale(1.41);
            BrassWing.bird(d,c,now,.081+pow(max(0,cos(now*.034)),8)*.846,true,detail>0?1:0);
            d.pop();
        }else if(stop.kind()==PostRoad.Kind.WINGS && detail>0){
            for(int s:SIDE){
                d.push(3*s,4.179,0).yaw(s*PI*.5);
                d.box(0,-.524,-.532,.957,.846,.138,0x452734);
                d.box(0,-.524,-.619,.787,.728,.103,c);
                d.box(0,-.439,-.736,.59,.121,.107,0xffefbe);
                d.pop();
            }
        }
        if(parcel){
            double a=PostFolk.get(stop.id()*2+1).local(t);
            double g=step(a*2%1,.432,.563);
            int s=a<.5?1:-1;
            d.push((2*g-1)*s*1.134,2.186+.657*sin(g*PI),0).yaw(s*.61*g).lean(.418*cos(g*PI));
            BrassWing.note(d,c,1.327);
            d.pop();
        }
        if(guide){
            d.lit(LightCoordsUtil.FULL_BRIGHT);
            for(int i=0;i<3;i++){
                double f=(now*.025+.333*i);
                f=f-floor(f);
                glint(d,0,4.375-1.57*f,.286*sin(now*.123),.217*sin(f*PI),0xffdd62);
            }
        }
    }
    private static void sash(FairPaint d,int c,int trim,double t,int seed,double height,int detail){
        int n=detail==0?5:11;
        double width=.632+.079*floorMod(seed,3);
        rod(d,0x91442e,.067,.451,0,0,-width*1.65,0,0);
        oval(d,0xffcc43,-width*1.65,0,0,.104,.111,.106,5);
        double tip=0;
        for(int i=0;i<n;i++){
            double f=(i+.5)/n;
            double wave=t*.0799+seed-f*4.512;
            double w=width*(f>.746?1-2.772*(f-.746):1);
            double r=height/(double)n;
            tip=.111*cos(wave)+f*.224*sin(wave-.42);
            d.push(-width*.791,-r*(i+.5),tip).tip(.228*sin(wave)).lean(.024*cos(wave));
            d.box(0,0,0,w*1.193,r*1.034,.097,i==0 || i==n-1?0xffcc57:c);
            for(int side:SIDE)d.box(w*.615*side,0,0,.072,r*1.051,.123,trim);
            if(f>.177 && f<.768){
                double m=abs(f-.464)*3.08;
                d.box(0,0,0,w*(.888-.713*m),r*1.036,.128,0xffedbc);
                if(m<.46)d.box(0,0,0,w*.335,r*1.048,.154,trim);
            }
            d.pop();
        }
        oval(d,0xffbb32,-width*.791,-height-.046,tip,.091,.186,.094,5);
    }
}
