package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.LittleFleet;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

/** A ship about the length of a boot and a half. It rides the wake
 * just off the right quarter. At rest, it sails to the wearer's side.
 * There is no collision or additional entity to simulate. */
final class LittleHull {
    private LittleHull(){}
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double now=mc.level.getGameTime()+f;
        for(var who:mc.level.players()){
            int i=LittleFleet.hull(who)-1;
            if(i<0 || i>5 || who.isSpectator() || who.isInvisible() || !who.isAlive() || who.isSleeping()
                || who.isPassenger())continue;
            var pos=who.getPosition(f);
            double dist=pos.distanceToSqr(eye.pos);
            if(dist>42*42 || !eye.cullFrustum.isVisible(who.getBoundingBox().inflate(2.22)))continue;
            double t=now+who.getId()*13;
            boolean pilot=who==mc.getCameraEntity() && eye.isFirstPerson;
            double rush=span(now-LittleFleet.wake(who),0,8,45,77);
            double speed=clamp(who.walkAnimation.speed(f)*1.48,0,1);
            double yaw=toRadians(-Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot));
            double h=.294+.047*sin(.189*t)+rush*(pilot?.218:.919);
            // The path bends in front as the ship slows. The helmsman
            // turns the bow into the bend before going back to sea.
            double x=-1.002+.14*sin(t*.059)-.253*rush;
            double z=-.798*speed+(1-speed)*(.618+.614*sin(t*.039));
            var point=pos.add(new Vec3(x,h,z).yRot((float)yaw));
            if(pilot && eye.pos.distanceToSqr(point)<1.11)continue;
            var block=net.minecraft.core.BlockPos.containing(point);
            if(!mc.level.getChunkSource().hasChunk(block.getX()>>4,block.getZ()>>4)
                || !mc.level.getBlockState(block).getCollisionShape(mc.level,block).isEmpty())continue;
            var off=point.subtract(eye.pos);
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(off.x,off.y,off.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(yaw-PI*.5+.342*cos(.039*t)*(1-speed)).scale(.406+.044*rush);
                d.lean(.106*sin(t*.111)+.21*rush).tip(.109*sin(t*.087));
                ship(d,i,t,dist<18*18,true);
                d.pop();
                if(rush>0 || speed>.14){
                    d.push(0,0,0).yaw(yaw-PI*.5);
                    for(int k=0;k<8;k++){
                        double v=t*.052+.125*k;
                        v-=floor(v);
                        glint(d,-.41-v*.86,-.063+.12*sin(v*PI)+rush*v*.58,
                            .157*sin(k*71+t*.067),(.046*speed+.11*rush)*(1-v),rush>0?CANDLE:JADE);
                    }
                    d.pop();
                }
            });
            stack.popPose();
        }
    }

    // Hull station, keel, sheer, half beam. The lip curls upwards
    // at the bow. The stem of the royal barge sits higher than the tug's.
    static void ship(FairPaint d,int i,double t,boolean fine,boolean farSide){
        int ink=livery(i);
        int keel=switch(i){case 0,2->INDIGO;case 1->CLARET;case 3->PEACOCK;case 4->LEAD;default->BURNT;};
        int count=fine?13:8;
        for(int u=0;u<count;u++){
            double p=(u+.5)*2/count-1,b=1-.87*pow(abs(p),3);
            double lip=.268+(.134+.041*(i%3))*pow(abs(p),3);
            double w=2.03/count;
            d.box(p,lip-.142,0,w,.262,.708*b,keel);
            d.box(p,lip-.196,0,w,.106,.724*b,i==2?ASH:ink);
            d.box(p,lip-.009,0,w,.063,.794*b,GOLD);
            d.box(p,lip+.035,0,w,.058,.64*b,COPPER);
            if(fine && u%2==0 && abs(p)<.8){
                d.box(p,lip-.103,0,.073,.059,.739*b,CANDLE);
            }
        }
        d.box(-.685,.443,0,.459,.244,.512,keel);
        d.box(-.685,.581,0,.508,.068,.587,ink);
        d.box(-.685,.628,0,.383,.036,.418,GOLD);
        for(int k=-1;k<=1;k++)d.box(-.685+.139*k,.461,0,.081,.092,.54,LIGHT);
        switch(i){
            case 0->{
                sail(d,-.116,.31,1.569,.887,BLUE,t,fine);
                d.push(-.116,1.91,0).lean(.081*sin(t*.064));
                sun(d,.201,8);
                d.pop();
                for(int k=-1;k<=1;k++){
                    d.box(.892+k*.119,.501+k*.039,0,.092,.27+.177*(1-abs(k)),.164,GOLD);
                    d.box(.892+k*.119,.644+k*.039+.082*(1-abs(k)),0,.114,.111,.145,CORAL);
                }
            }
            case 1->{
                lateen(d,.022,1.07,.884,CLARET,t,fine);
                lateen(d,.551,.888,.623,CORAL,t+14,fine);
                stem(d,GOLD,1,5,.02,1.281,0,.024,-.391,1.478,0,.021,-.628,1.68+.09*sin(.141*t),0,.011);
                d.push(-.627,1.68+.09*sin(.141*t),0).lean(-.581+.211*sin(t*.087));
                d.box(0,0,0,.251,.269,.047,CORAL);
                d.box(0,0,0,.143,.156,.059,LIGHT);
                d.pop();
            }
            case 2->{
                sail(d,-.191,.317,1.274,.784,SNOWCAP,t,fine);
                for(int s:SIDE){
                    double z=.104*s;
                    stem(d,ASH,1,5,.77,.311,z,.096,.822,.564,z,.114,.938,.861,z,.061);
                    stem(d,GOLD,1,5,.89,.852,z,.043,.72,1.023,z*1.8,.031,.626,1.202,z*2.1,.012);
                    stem(d,LIGHT,1,4,.731,1.03,z*1.8,.031,.797,1.162,z*2.1,.01);
                }
                d.box(.961,.816,0,.226,.177,.273,SILK);
                d.box(1.061,.779,0,.197,.113,.155,ASH);
                d.box(.988,.837,0,.046,.043,.289,LEAD);
            }
            case 3->{
                d.box(.098,.66,0,.805,.739,.451,PEACOCK);
                d.box(.116,1.019,0,1.17,.127,.633,GOLD);
                d.box(.092,1.137,0,.714,.166,.446,MOSS);
                for(int s:SIDE){
                    d.box(.118+s*.153,.729,0,.202,.36,.457,LIGHT);
                    if(s<0 && !farSide)continue;
                    d.push(-.116,.292,.427*s).lean(-t*.156);
                    for(int j=0;j<(fine?8:5);j++){
                        d.lean(PI*2/(fine?8:5));
                        d.box(0,.16,0,.051,.328,.081,RUSSET);
                        d.box(0,.316,0,.15,.062,.143,CRUMB);
                    }
                    d.box(0,0,0,.136,.136,.194,LIGHT);
                    d.pop();
                }
                d.push(.106,1.616,0).lean(.42*sin(t*.134));
                bell(d,.371);
                d.pop();
            }
            case 4->{
                d.box(0,.82,0,.066,1.129,.071,GOLD);
                for(int s:SIDE){
                    d.push(.05,.44,.261*s).tip(s*(.436+.216*cos(t*.117)));
                    fan(d,s,PLUM,fine);
                    d.pop();
                }
                d.push(0,1.487,0).lean(-t*.064);
                oval(d,CANDLE,0,0,0,.131,.131,.131,6);
                d.tip(.842);
                rim(d,-.019,.361,.038,.011,GOLD,fine?12:7);
                d.box(.361,0,0,.122,.13,.124,JADE);
                d.pop();
            }
            case 5->{
                lateen(d,.15,1.283,1,FIRE,t,fine);
                stem(d,GOLD,1,6,.743,.236,0,.091,1.082,.552,0,.081,1.077,.751,0,.058,
                    .89,.891,0,.039,.853,1.068,0,.008);
                for(int s:SIDE){
                    if(s<0 && !farSide)continue;
                    for(int k=0;k<3;k++){
                        d.push(-.489+.387*k,.226,.396*s).tip(PI/2);
                        turn(d,fine?8:5,k==1?GOLD:CLARET,-.089,0,-.041,.166,.039,.166,.078,0);
                        d.box(0,0,0,.092,.187,.092,LIGHT);
                        d.pop();
                    }
                }
            }
        }
    }

    static void bell(FairPaint d,double h){
        d.push(0,-h,0).scale(h);
        turn(d,9,BRASS,.06,.642,.167,.676,.448,.487,.847,.421,.938,.24,1,0);
        rim(d,.041,.73,.163,.04,LIGHT,9);
        d.box(0,0,0,.278,.331,.278,DARK);
        d.pop();
    }
    private static void sail(FairPaint d,double x,double y,double h,double w,int ink,double t,boolean fine){
        d.push(x,y,0);
        d.box(0,h*.48,0,.055,h*1.1,.058,GOLD);
        for(int k=0;k<2;k++){
            double top=h*(k==0?.883:.592);
            double width=w*(k==0?.773:1.041);
            double len=h*(k==0?.26:.481);
            d.box(0,top,0,width+.127,.038,.056,BRASS);
            int n=fine?7:4;
            for(int j=0;j<n;j++){
                double u=(j+.5)/n;
                double sway=sin(PI*u)*(.077+.026*cos(t*.14+2*u));
                d.box(sway*.41,top-u*len,sway,width*(.817+.185*u),len/n*1.114,.053,
                    j==n-1?GOLD:brighten(ink,(int)(sin(u*PI)*50)));
            }
            d.push(0,top-len*.5,.106).lean(PI*.25);
            d.box(0,0,0,.171,.171,.052,k==0?GOLD:BRASS);
            d.pop();
        }
        d.pop();
    }
    private static void lateen(FairPaint d,double x,double h,double w,int ink,double t,boolean fine){
        d.push(x,.318,0);
        d.box(0,h*.54,0,.047,h*1.082,.053,BURNT);
        rod(d,GOLD,.031,-w,h*.641,.02,.1*w,h,.01);
        int n=fine?9:5;
        for(int j=0;j<n;j++){
            double p=(j+.5)/n;
            d.box(-w*p,h*(.545+.106*p),.123*sin(p*PI+.217*cos(t*.126)),
                w/n*1.06,h*(1-p)*.857,.047,j==n/2?GOLD:brighten(ink,(int)(p*48)));
        }
        d.pop();
    }
    private static void fan(FairPaint d,int s,int ink,boolean fine){
        int count=fine?10:6;
        for(int j=0;j<count;j++){
            double p=j/(count-1.);
            double r=.693+.186*sin(PI*p)+p*.43;
            d.push(0,0,0).lean(.723+1.87*p);
            d.box(r*.5,0,0,r,.146+.094*p,.05,j%3==0?INDIGO:ink);
            d.box(r,0,0,.135,.12,.059,j%3==0?LIGHT:ASH);
            d.pop();
        }
    }
}
