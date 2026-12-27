package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.masters.SectSilk;
import dev.wildercord.aura.world.MastersRules;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import dev.wildercord.aura.world.SectMember;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A traveller sees their own bird perched by the friend who took
 * it. The pair in flight is visible to visitors too. */
final class TravellingWings {
    private TravellingWings(){}
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var level=mc.level;
        var stack=c.poseStack();
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=level.getGameTime()+f;
        for(var who:level.players()){
            long launch=LetterFlight.lift(who);
            if(launch==0 || who.isInvisible() || who.isSpectator() || !who.isAlive())continue;
            double time=t-((launch>>>5)-1);
            if(time<0 || time>LetterFlight.DELAY)continue;
            var p=who.getPosition(f);
            if(p.distanceToSqr(eye.pos)>82*82 || !eye.cullFrustum.isVisible(who.getBoundingBox().inflate(5)))continue;
            int color=WingYard.gift((int)(launch&15)).rgb;
            boolean back=(launch&16)!=0;
            boolean own=eye.isFirstPerson && mc.getCameraEntity()==who;
            double face=toRadians(-Mth.rotLerp(f,who.yRotO,who.getYRot()));
            stack.pushPose();
            stack.translate(p.x-eye.pos.x,p.y-eye.pos.y,p.z-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(face);
                ride(d,time,t,color,back,own);
                d.pop();
            });
            stack.popPose();
        }
        var b=TwinBook.read(mc.player);
        var court=CourtRoll.of(mc.player);
        if(b.friends().isEmpty() && court.hosts().isEmpty())return;
        var p=eye.pos;
        if(b.friends().stream().noneMatch(a->a.gate().closerToCenterThan(p,209))
            && court.hosts().stream().noneMatch(a->a.gate().closerToCenterThan(p,209)))return;
        long day=Math.floorDiv(level.getOverworldClockTime(),24000L);
        for(var person:level.getEntitiesOfClass(SectMember.class,AABB.ofSize(p,86,52,86))){
            var a=b.friend(person.school());
            boolean bird=a!=null && a.is(person);
            var grant=holder(court,person);
            if((!bird && grant==null) || person.isInvisible() || !person.isAlive()
                || !eye.cullFrustum.isVisible(person.getBoundingBox().inflate(2.3)))continue;
            var spot=person.getPosition(f);
            boolean asleep=person.isSleeping();
            double move=clamp(person.getDeltaMovement().horizontalDistance()*7,0,1);
            double face=toRadians(-Mth.rotLerp(f,person.yBodyRotO,person.yBodyRot));
            int color=WingYard.gift(a.school()).rgb;
            boolean mail=bird && a.due(day);
            double up=person.getBbHeight();
            var off=spot.subtract(p);
            stack.pushPose();stack.translate(off.x,off.y,off.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                int detail=off.lengthSqr()<21*21?2:0;
                if(grant!=null){
                    d.push(0,0,0).yaw(face);
                    CourtSilk.badge(d,court,grant,t,up,move,detail);
                    d.pop();
                }
                if(bird){
                    d.push(0,up,0).yaw(face);
                    sit(d,color,t+31*a.seat(),move,asleep,mail,detail);
                    d.pop();
                }
            });
            stack.popPose();
        }
    }

    private static CourtRoll.Host holder(CourtRoll book,SectMember actor){
        if(actor.isSleeping() || actor.matchStart()!=0 || actor.duty()==dev.wildercord.aura.world.SectDuty.DRILL)return null;
        for(var host:book.hosts())if(host.is(actor))return host;
        return null;
    }

    static void sit(FairPaint d,int c,double t,double move,boolean sleep,boolean mail,int detail){
        double left=pow(max(0,cos(t*.051)),5);
        double drift=sleep?0:max(move,left);
        double rise=sleep?.157:-.123+drift*.437+.027*sin(t*.149);
        d.push(-.374-.331*move,rise,-.136-.567*move).yaw(.336*sin(t*.111)).scale(.487);
        BrassWing.bird(d,c,t,.034+.939*drift,mail,detail);
        if(mail && !sleep)for(int j=0;j<3;j++){
            double a=t*.071+j*2.095;
            glint(d,.86*cos(a),.662+.22*sin(a*2),.621*sin(a),.094+.044*cos(a),CANDLE);
        }
        d.pop();
    }

    private static Vec3 arc(double ticks,int s,boolean own){
        double u=step(ticks,0,58);
        double g=step(ticks,57,80);
        double a=2*PI*(u+.33*g);
        double r=(3.824-2.645*u+g*.716)*s;
        double x=r*cos(a),z=r*sin(a);
        double h=.366+u*1.561+sin(2*a)*.17+g*3.731;
        if(own){
            x=s*(1.832+.717*cos(a));
            z=2.438+sin(a)*1.093;
            h=.732+u*1.14+.568*sin(2*a)+2.73*g;
        }
        return new Vec3(x,h,z);
    }
    static void ride(FairPaint d,double time,double t,int c,boolean back,boolean own){
        double f=step(time,0,12),lift=step(time,57,79),u=step(time,7,52);
        if(f<=0)return;
        glow(d);
        for(int s:SIDE){
            int color=s<0?c:GOLD;
            var q=arc(time,s,own);
            var n=arc(time+.73,s,own);
            double a=atan2(n.x-q.x,n.z-q.z);
            if(own)a=PI+s*(.631+.501*cos(time*.171));
            if(back)a+=.342*s;
            d.push(q.x,q.y,q.z).yaw(a).tip(-.22-.59*lift).lean(.193*s*(1-u)).scale(f*(.521+.212*u));
            BrassWing.bird(d,color,t+7*s,1,s<0,own?1:2);
            d.pop();
            for(int i=0;i<15;i++){
                double now=time-1.07*i;
                if(now<0)break;
                double r=1-i/15.;
                var pos=arc(now,s,own);
                var prev=arc(max(0,now-1.07),s,own);
                double extra=.109*sin(t*.125+i*1.673);
                rod(d,i%4==0?SILK:color,.049*r,pos.x,pos.y-.069,pos.z,prev.x,prev.y-.069,prev.z);
                if(i%2==0)glint(d,pos.x+extra,pos.y+.212*cos(i),pos.z+extra,.051*r,CANDLE);
            }
            d.push(s*.13,.962+lift*1.735,-.236);
            double r=f*(.518+1.117*u);
            if(!own)for(int j=0;j<9;j++){
                double h=j/8.;
                double w=h*1.627-.417+.569*lift;
                double x=.878+1.377*cos(w)+.334*lift;
                double y=.733+1.627*sin(w);
                double z=-.341-.319*cos(w);
                plume(d,j%2==0?color:brighten(color,61),CANDLE,
                    s*(.258+.444*h),.342+.811*h,-.014,x*r*s,y*r,z*r,.296+.21*u,s*.778,true);
            }
            d.pop();
        }
        if(lift>.06)for(int i=0;i<23;i++){
            double f0=(i*.618+t*.024)%1,theta=i*2.4+t*.028;
            glint(d,1.053*sin(theta),f0*3.494,1.053*cos(theta),lift*.064,i%2==0?SILK:c);
        }
    }
}
