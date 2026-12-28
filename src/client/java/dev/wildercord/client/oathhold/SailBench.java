package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.WingLesson;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Three full blocks between keys. Keep the clickable upper faces
 * visible under the models, even looking down from the side. */
final class SailBench {
    private SailBench(){}
    private static final int VERMILION=0xe74b25,AQUA=0x08b8a8,IVORY=0xfff3d4,SKY=0x54ffff,INK=0x141844;
    static void submit(LevelRenderContext context,Minecraft mc,Identifier mat){
        var a=WingLesson.current(mc.player);
        if(a==null || !mc.level.hasChunkAt(a.centre()) || a.done())return;
        var eye=context.levelState().cameraRenderState;
        if(!a.centre().closerToCenterThan(eye.pos,18))return;
        var r=Vec3.atBottomCenterOf(a.centre().above()).subtract(eye.pos);
        double now=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(r.x,r.y+.012,r.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,ink)->
            draw(new FairPaint(pose,ink),a,now));
        stack.popPose();
    }
    private static int tint(int i){return i<0?VERMILION:i==0?IVORY:AQUA;}
    static void draw(FairPaint d,WingLesson.Turn a,double now){
        double t=max(0,now-a.since());
        int shown=a.shown((int)t);
        d.push(0,0,0).yaw(a.side()==1?0:PI);
        for(int i=-1;i<=1;i++){
            d.push(i*3,0,0);
            boolean lit=i==shown;
            if(lit){
                double r=.423+.02*sin(now*.21);
                rim(d,.055,r,.086,.017,GOLD,16);
                for(int j=0;j<4;j++){
                    d.push(0,0,0).yaw(j*PI/2+now*.047);
                    glint(d,r,.126+.038*sin(j+t*.2),0,.08,CANDLE);
                    d.pop();
                }
            }
            switch(a.quarter()){
                case 0 -> forge(d,i,lit,t,a.heat());
                case 1 -> lamp(d,i,lit,t);
                case 2 -> knot(d,i,lit,t,a.under());
                default -> hoop(d,i,lit);
            }
            d.pop();
        }
        if(a.quarter()==2)loom(d,a,t);
        if(a.quarter()==3)breaker(d,a,t);
        for(int j=0;j<a.size();j++){
            double x=(j-(a.size()-1)*.5)*.148;
            d.push(x,.041,.404).tip(PI/2);
            turn(d,8,j<a.step()?GOLD:INK,-.016,0,-.015,.051,.011,.061,.026,.043,.03,0);
            if(j<a.step())d.box(0,.03,0,.043,.019,.046,IVORY);
            d.pop();
        }
        d.pop();
    }
    private static void forge(FairPaint d,int i,boolean lit,double t,int heat){
        d.push(0,0,0).yaw(.52);
        turn(d,8,STEEL,0,.29,.051,.27,.14,.133,.21,.181);
        d.box(0,.222,0,.582,.121,.258,0x47516c);
        d.box(0,.297,0,.603,.04,.268,0x9699b1);
        int shade=!lit?OXIDE:t<heat*.51?VERMILION:t<heat?0xff9423:CANDLE;
        d.box(-.044,.349,0,.418,.062,.212,shade);
        d.push(.134,.372,0).tip(PI/2);
        turn(d,8,shade,-.161,.039,-.161,.072,.16,.072,.16,.039,-.161,.039);
        d.pop();
        if(lit){
            double ready=min(1,t/heat);
            d.push(.57,.49,-.03).lean(-ready*.591+.059*cos(t*.21));
            d.box(-.208,0,0,.893,.067,.076,OXIDE);
            d.box(.077,0,0,.309,.083,.092,tint(i));
            d.box(-.573,0,0,.193,.302,.216,STEEL);
            d.box(-.573,-.149,0,.224,.057,.227,COPPER);
            d.box(-.573,.143,0,.21,.077,.218,GOLD);
            d.pop();
            if(t>=heat)for(int j=0;j<7;j++){
                double h=(t*.063+j*.37)%1;
                glint(d,.29*cos(j*7)*h,h*.433+.32,.138+.07*sin(j),.061*(1-h),j%2==0?GOLD:IVORY);
            }
        }
        d.pop();
    }
    private static void lamp(FairPaint d,int i,boolean lit,double t){
        int paint=tint(i),deep=tone(paint,87);
        turn(d,12,OXIDE,0,.278,.08,.278,.12,.196);
        rim(d,.106,.255,.06,.016,COPPER,12);
        double rise=lit?.161+.031*sin(t*.37):0;
        d.push(0,rise,0).yaw(t*.031);
        turn(d,10,lit?paint:deep,.105,.162,.184,.216,.429,.203,.534,.115);
        for(int j=0;j<5;j++){
            d.push(0,0,0).yaw(PI*j*.4);
            rod(d,GOLD,.029,0,.121,.196,0,.485,.18);
            if(lit){
                glint(d,.056,.336,.22,.094,IVORY);
                glint(d,.082,.352,.347,.058,CANDLE);
            }
            d.pop();
        }
        if(lit){
            rim(d,.233,.228,.046,.009,IVORY,10);
            rim(d,.376,.226,.029,.008,CANDLE,10);
        }
        turn(d,10,lit?GOLD:OXIDE,.458,.177,.473,.292,.502,.291,.571,.107,.645,.051,.661,0);
        if(lit)glint(d,0,.702,0,.148,CANDLE);
        d.pop();
    }
    private static void knot(FairPaint d,int i,boolean lit,double t,boolean low){
        turn(d,9,COPPER,0,.191,.065,.209,.1,.141,.325,.147,.368,.203,.42,.202,.42,0);
        for(int j=0;j<6;j++)rim(d,.116+j*.041,.17,.046,.012,j==2?GOLD:tint(i),10);
        if(lit)for(int s:new int[]{-1,1}){
            double y=.685+.051*(low?-1:1)*sin(t*.262);
            rod(d,CANDLE,.073,.23*s,y,.028,0,y+(low?-.166:.166),.028);
        }
    }
    private static void loom(FairPaint d,WingLesson.Turn a,double t){
        double k=3*a.key(a.step());
        double last=a.step()==0?0:3*a.key(a.step()-1);
        double x=last+(k-last)*(.5-.5*cos(PI*min(1,t/13)));
        for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i+=2){
            double y=.251+j*.042;
            bend(d,j==0?GOLD:j<0?SKY:0xff4773,.022,.107*i,y,.137,1.46*i,y-.137,.043,3*i,y,.137);
        }
        d.push(x,a.under()?.102:.47,.231).yaw(sin(t*.125)*.24).lean(.086*sin(t*.27));
        d.push(0,0,0).lean(PI/2);
        turn(d,7,DARK,-.404,0,-.216,.103,.18,.104,.417,0);
        rim(d,0,.12,.252,.036,VERMILION,9);
        rim(d,.127,.13,.037,.015,GOLD,9);
        d.pop();
        d.pop();
    }
    private static void hoop(FairPaint d,int i,boolean lit){
        d.push(0,.077,0).tip(-.46);
        rim(d,.14,.286,.063,.016,lit?GOLD:OXIDE,12);
        for(int k=0;k<6;k++){
            d.push(0,0,0).yaw(k*PI/3);
            rod(d,lit?IVORY:RUSSET,.016,0,.137,.273,0,-.012,.021);
            d.pop();
        }
        d.pop();
    }
    private static void breaker(FairPaint d,WingLesson.Turn a,double t){
        double x=3*a.tide(t);
        for(int j=-22;j<=22;j++){
            double u=j*.143,v=u-x,f=exp(-v*v*3.567);
            double h=.092+.368*f+.025*sin(u*8-t*.245);
            d.box(u,h*.5,-.044,.145,h,.269,abs(v)<.45?0x11b6e9:0x225498);
            d.box(u,h,-.059,.146,.052,.292,abs(v)<.61?IVORY:SKY);
        }
        d.push(x,.494,0).lean(.116*sin(t*.238));
        d.box(0,0,0,.536,.112,.22,OXIDE);
        for(int s:new int[]{-1,1})beam(d,GOLD,.045,.213,s*.246,.016,0,s*.379,.133,0);
        d.box(0,.19,0,.036,.49,.036,DARK);
        d.box(.112,.273,0,.21,.212,.048,VERMILION);
        d.box(.114,.239,0,.22,.042,.055,CANDLE);
        d.pop();
    }
}
