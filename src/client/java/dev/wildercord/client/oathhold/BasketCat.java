package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Jointed kittens at the counter and on a traveller's pack.
 * World units. The paws rest on the origin and the nose points +z. */
final class BasketCat {
    private BasketCat(){}
    private static final int NOSE=0xf48795,EAR=0xe69b94,INK=0x211832;
    static void draw(FairPaint d,CatInTheBasket a,double t,double nap,double sit,int detail){
        draw(d,a,t,nap,sit,detail,CatGesture.STILL);
    }
    private static void draw(FairPaint d,CatInTheBasket a,double t,double nap,double sit,int detail,
                             CatGesture cue){
        int id=a.ordinal(),coat=a.coat,stripe=a.patch,bib=a.bib;
        boolean fine=detail==2;
        double tick=t*(.112+.0031*id)+4.71*id;
        double p=t*(.054+.0021*(id%4))+.841*id;
        double pulse=.016*cos(tick*1.1);
        double free=1-cue.weight();
        double look=sin(p)*cos(p*.37)*free;
        double stretch=pow(max(0,cos(tick*.354)),13)*(1-nap)*free;
        double wave=pow(max(0,sin(tick*.341+5)),17)*(1-nap)*free;
        double high=.296+.049*sit+.061*stretch-.137*nap+pulse+cue.lift();
        double length=1+(.083*(id%4)-.089);
        d.push(0,0,0).scale(length,1,1);
        // Rump, breast and scarf. The ears, cheeks and chin have
        // independent hinges so a blink can finish during a turn.
        d.box(0,.194,0,.511,.321,.552,coat);
        d.box(0,high,.048,.461,.281,.444,coat);
        d.box(0,high-.038,.255,.337,.306,.081,bib);
        d.box(0,high+.094,.063,.477,.081,.469,id%2==0?PEACOCK:CLARET);
        if(detail>0){
            d.box(0,high+.044,.305,.082,.083,.073,GOLD);
            d.box(0,high+.017,.347,.038,.018,.012,OXIDE);
            for(int i=0;i<3;i++)d.box(0,.156+.07*i,-.279,.381-i*.05,.042,.036,stripe);
        }
        for(int s:SIDE){
            d.box(.211*s,.158,-.114,.166,.237,.306,s<0 && id%3==0?stripe:coat);
            d.box(.217*s,.086,.003,.164,.144,.237,bib);
            double paw=wave*(id%2==0?s>0?1:0:s<0?1:0)+(s<0?cue.left():cue.right());
            d.push(.129*s,high,.181).tip(-.911*paw-.164*nap).lean(s*paw*.337);
            d.box(0,-.11,0,.148,.249,.157,coat);
            d.box(0,.098-high,paw*.174+.067,.153,.145,.217,bib);
            if(fine)for(int i:SIDE)d.box(i*.036,.093-high,paw*.174+.176,.013,.048,.009,tone(bib,181));
            d.pop();
        }
        // Eight sections pass a wave to the very tip.
        int side=id==1 || id==2 || id==6?-1:1;
        double x=0,y=.127,z=-.179;
        for(int i=1;i<=9;i++){
            double f=i/9.,l=f*3.4+(id%3)*.23;
            double sway=f*f*(.159*sin(p*2-2*f)+.118*look+cue.tail());
            double xx=side*(.47*sin(f*1.84)+.115*sin(f*3*PI)*nap+sway);
            double yy=.13+(.358+.123*(id%4))*(1-.84*nap)*f*f-.081*sin(l)+sway*.42;
            double zz=-.209-.185*sin(l)+f*.202+.527*f*nap;
            int c=i==9?bib:i%3==0 || id%4==0?stripe:coat;
            rod(d,c,.118-.032*f,x,y,z,xx,yy,zz);
            x=xx;y=yy;z=zz;
        }
        double tilt=.124*look+nap*.31+cue.roll();
        d.push(.039*look,high+.307-nap*.104,.131+.11*nap)
            .yaw((.649*look+.238*sin(.44*p)*free)*(1-.741*nap)+cue.yaw())
            .tip(.218*sin(.72*p)*free+.104*sit+.304*nap-.124*stretch+cue.nod())
            .lean(tilt);
        d.box(0,.027,0,.634,.414,.509,coat);
        d.box(0,-.098,.088,.558,.203,.382,bib);
        d.box(0,.223,-.027,.531,.08,.378,coat);
        if(a==CatInTheBasket.PLUM || a==CatInTheBasket.SORREL || a==CatInTheBasket.PITH)
            d.box(-.146,.101,.261,.237,.241,.025,stripe);
        if(a==CatInTheBasket.SPARK || a==CatInTheBasket.SKIP)
            d.box(.137,.143,.258,.238,.176,.021,stripe);
        if(id%3==0)d.box(.016,.119,.269,.082,.228,.019,bib);
        if(detail>0)for(int i=-1;i<=1;i++){
            double size=.07+(i==0?.041:0);
            d.box(i*.097,.231-size/2,.249,.049,size,.028,stripe);
        }
        for(int s:SIDE){
            boolean fold=(a==CatInTheBasket.BOBBIN && s<0 || a==CatInTheBasket.KNOT && s>0);
            int edge=(id%4==3 && s<0 || a==CatInTheBasket.MARGIN)?stripe:coat;
            double flick=pow(max(0,cos(tick*.842+s*1.8)),31);
            d.push(.204*s,.212,-.049).lean(-s*(.22+.139*sin(p)+.555*flick*free+.289*nap+max(0,s*cue.ears())))
                .tip(fold?.845:.063);
            d.box(0,.036,0,.199,.099,.144,edge);
            d.box(0,.122,0,.137,.091,.124,edge);
            d.box(.019*s,.184,0,.066,.073,.095,edge);
            if(detail>0){
                d.box(0,.056,.078,.115,.09,.022,EAR);
                d.box(.008*s,.116,.071,.055,.062,.02,NOSE);
            }
            d.pop();
            double blink=max(max(nap,cue.blink()),pow(max(0,cos(tick*.445)),66));
            double h=.136-.12*blink;
            d.box(.154*s,.021,.286,.122,h,.033,INK);
            if(blink<.63){
                d.box(.154*s,.018,.306,.095,h*.842,.014,a.eye);
                d.box(.154*s+.018*look+.018*cue.yaw(),.025,.317,.052,h*.87,.017,INK);
                d.box(.154*s-.024,.044,.329,.035,.044,.013,0xffffff);
            }else d.box(.183*s,.038,.282,.061,.019,.031,INK);
            d.box(.063*s,-.094,.314,.144,.104,.091,bib);
            if(detail>0){
                d.box(.07*s,-.146,.353,.061,.018,.018,tone(bib,111));
                for(int k:SIDE)
                    rod(d,SNOWCAP,.011,.154*s,-.081,.313,.404*s,-.083+k*.046,.359);
            }
        }
        d.box(0,-.051,.364,.078,.056,.049,NOSE);
        d.box(0,-.107,.362,.016,.047,.013,DARK);
        d.pop();d.pop();
    }

    static Vec3 foot(net.minecraft.core.BlockPos head,net.minecraft.core.Direction toward){
        double x=toward.getStepX(),z=toward.getStepZ();
        return Vec3.atBottomCenterOf(head).add(-1.121*x+.218*z,.565,-1.121*z-.218*x);
    }
    static void pack(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=mc.level.getGameTime()+f;
        for(var p:mc.level.players()){
            var a=NineLives.pet(p);
            if(a==null || p.isSpectator() || p.isInvisible() || !p.isAlive() ||
                p.isFallFlying() || p.isVisuallySwimming())continue;
            if(eye.isFirstPerson && mc.getCameraEntity()==p && !p.isSleeping())continue;
            var origin=p.getPosition(f);
            double dist=origin.distanceToSqr(eye.pos);
            if(dist>43*43 || !eye.cullFrustum.isVisible(p.getBoundingBox().inflate(1.3)))continue;
            boolean nap=p.isSleeping();
            double speed=clamp(p.getDeltaMovement().horizontalDistance()*4,0,1);
            double yaw=toRadians(-Mth.rotLerp(f,p.yBodyRotO,p.yBodyRot));
            double h=p.getEyeHeight()-.244+.047*speed*sin(.841*t);
            Vec3 at;
            double direction;
            if(nap){
                var head=p.getSleepingPos().orElse(null);
                var facing=p.getBedOrientation();
                if(head==null || facing==null)continue;
                at=foot(head,facing);
                if(eye.pos.distanceToSqr(at)<.48)continue;
                direction=atan2(facing.getStepX(),facing.getStepZ())+.145;
            }else{
                at=origin.add(new Vec3(.206,h,p.isCrouching()?-.365:-.277).yRot((float)yaw));
                direction=yaw+PI;
            }
            var cue=nap?CatGesture.STILL:CatGesture.at(a,CatErrands.cue(p),t);
            var s=c.poseStack();
            s.pushPose();
            s.translate(at.x-eye.pos.x,at.y-eye.pos.y,at.z-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(s,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(direction).scale(nap?.692:.611);
                if(!nap){
                    int color=a.lane().district().petal;
                    for(int i:SIDE){
                        rod(d,OXIDE,.066,i*.324,-.399,-.23,i*.294,.147,-.256);
                        d.box(i*.236,-.132,.019,.075,.464,.414,OXIDE);
                    }
                    d.box(0,-.175,.026,.625,.502,.469,DARK);
                    d.box(0,-.126,.111,.668,.386,.433,tone(color,146));
                    d.box(0,.076,.111,.687,.071,.457,GOLD);
                    d.box(0,-.102,.329,.141,.161,.034,HONEY);
                }
                draw(d,a,t,nap?1:0,0,dist<14*14?2:0,cue);
                d.pop();
            });
            s.popPose();
        }
    }
}
