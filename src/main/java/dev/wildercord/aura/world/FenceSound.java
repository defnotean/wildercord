package dev.wildercord.aura.world;

import dev.wildercord.content.WildercordSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.FencingPass.Cue.*;
import static java.lang.Math.*;

/** One server source per action. Touch, acceleration and sliding under
 * pressure do not share a sample. No impact sound on an empty stroke. */
final class FenceSound {
    private FenceSound(){}
    enum Cut { TAP, GLANCE, STOP, BIND, SHIELD, SWING, CUT, THRUST, RISE, TURN,
        GRIP, PLATES, PLANT, PIVOT, CHECK, DRAW, LOOSE, SEAT, PRESSURE;
        final String event="yard_"+name().toLowerCase(java.util.Locale.ROOT);
    }
    static void at(ServerLevel l,Vec3 p,Cut cue,boolean hostile,double gain,double rate){
        var event=WildercordSounds.kit(cue.event);
        if(event!=null)l.playSound(null,p.x,p.y,p.z,event,hostile?SoundSource.HOSTILE:SoundSource.NEUTRAL,
                (float)clamp(gain,.04,.96),(float)clamp(rate,.74,1.26));
    }
    static Cut lesson(RoadForm.Cut kind){
        return switch(kind){
            case PIERCE,RUSH,RIPOSTE->Cut.THRUST;
            case ANSWER,SWITCH,ASCEND->Cut.RISE;
            case HEW,HEAD,SCYTHE->Cut.CUT;
            default->Cut.SWING;
        };
    }
    static Cut meet(boolean board,double closing,double cross,double weight){
        if(board)return Cut.SHIELD;
        if(closing*weight<.27)return Cut.TAP;
        return cross>.67 && closing*weight>.74?Cut.STOP:Cut.GLANCE;
    }
    static void hit(ServerLevel l,LivingEntity who,Vec3 p,double force){
        var cue=who.getArmorValue()>=8?Cut.PLATES:Cut.CHECK;
        at(l,p,cue,true,.37+force*.29,1.17-force*.24);
    }
    private static float length(FencingPass.Side a,FencingPass.Side b){
        var p=a.pose();
        var q=b.pose();
        float tip=abs(q.turn()-p.turn())*.20F+abs(q.lean()-p.lean())*.13F;
        return tip+(float)(hypot(q.x()-p.x(),q.z()-p.z())+hypot(a.x()-b.x(),a.z()-b.z()));
    }
    // Compare changes on both sides in model units, per game tick.
    static double speed(FencingPass.Beat a,FencingPass.Beat b){
        return (length(a.lead(),b.lead())+length(a.reply(),b.reply()))/(11*max(1,b.tick()-a.tick()));
    }
    static Cut slip(FencingPass.Beat a,FencingPass.Beat b){
        var p=a.meet();var q=b.meet();
        if(p==null || q==null)return null;
        double sliding=hypot(p.y()-q.y(),hypot(p.x()-q.x(),p.z()-q.z()));
        if(sliding<4)return null;
        return sliding>=13?Cut.PRESSURE:Cut.BIND;
    }
    static void drill(ServerLevel l,SectMember m,SectMember other,FencingPass pass,int age){
        var motion=pass.sample(age);
        var a=motion.from();var b=motion.to();
        var v=m.position().add(0,m.getBbHeight()*.65,0);
        double weight=1.14-m.power()*.0015;
        double rate=1.08/weight;
        if(age==0)at(l,v,Cut.GRIP,false,.18,rate);
        if(motion.until()==1 && b.cue()==FencingPass.Cue.RETURN)
            at(l,v,Cut.TURN,false,.16,rate);
        if(motion.until()==2 && a.meet()==null && (b.cue()==MISS || b.cue()==CROSS)){
            boolean first=motion.initiator();
            var side=first?b.lead():b.reply();
            var pose=side.pose();
            var cut=pose==GuardPose.LUNGE?Cut.THRUST:pose==GuardPose.RISE?Cut.RISE:
                    pose==GuardPose.DROP || speed(a,b)>.98?Cut.CUT:Cut.SWING;
            at(l,first?v:other.position().add(0,1,0),cut,false,.23+min(.22,speed(a,b)*.18),rate);
        }
        if(motion.since()==1 && a.cue()==LOCK && b.cue()==LOCK){
            var scrape=slip(a,b);
            if(scrape!=null){
                var p=a.meet();var q=b.meet();float t=motion.amount();
                at(l,SectSparring.world(m.matchMark(),m.matchCode(),p.x()+(q.x()-p.x())*t,
                        p.y()+(q.y()-p.y())*t,p.z()+(q.z()-p.z())*t),
                        scrape,false,.22,rate-.09);
            }
        }
        if(motion.since()!=0 || age<1)return;
        var before=pass.sample(age-1).from();
        double pace=speed(before,a);
        if(a.cue()==CROSS){
            var mark=a.meet();
            var p=SectSparring.world(m.matchMark(),m.matchCode(),mark.x(),mark.y(),mark.z());
            var left=ExchangeRead.grip(m,pass,age,true);
            var right=ExchangeRead.grip(other,pass,age,false);
            if(left==null || right==null)return;
            // Closing speed at the meeting point, in blocks per tick.
            // A long reaching touch should not sound like a guard break.
            pace=min(1.3,(left.speed()+right.speed())*.73);
            double angle=abs(sin(asin(clamp(left.angle(),-1,1))-asin(clamp(right.angle(),-1,1))));
            at(l,p,meet(false,pace,angle,weight),false,.31+min(.32,pace*.27),rate-.11*pace);
        }else if(a.cue()==CHECK || a.cue()==HEEL){
            at(l,v.lerp(other.position().add(0,a.cue()==HEEL?.35:1,0),.64),Cut.CHECK,false,.48,rate);
        }else if(a.cue()==YIELD){
            var foot=pass.winner()==m.seat()?other:m;
            at(l,foot.position(),Cut.PIVOT,false,.31,rate);
        }else if(a.cue()==STEP && age>=14 && pace>.62 && b.cue()!=CROSS){
            var foot=length(before.lead(),a.lead())>length(before.reply(),a.reply())?m:other;
            if(foot.onGround() && !foot.isInWater()){
                var floor=foot.getBlockStateOn().getSoundType();
                if(floor==net.minecraft.world.level.block.SoundType.STONE)
                    at(l,foot.position(),Cut.PLANT,false,.15,rate);
                else l.playSound(null,foot.blockPosition(),floor.getStepSound(),SoundSource.NEUTRAL,.21F,(float)rate);
            }
        }
    }
}
