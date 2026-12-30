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
    /** The grip is quieter near the point and more abrupt near the
     * guard. Use a real second take for two identical catches. Both
     * partners keep the last take so the next exchange can change lead. */
    static final class Steel {
        private int used;
        private static int slot(Cut cue){
            return switch(cue){
                case TAP->0;
                case GLANCE->1;
                case STOP->2;
                case BIND->3;
                case PRESSURE->4;
                default->throw new IllegalArgumentException("Not a blade contact "+cue);
            };
        }
        private int last(Cut cue){
            return ((used>>>(slot(cue)*3))&7)-1;
        }
        private void remember(Cut cue,int next){
            int at=slot(cue)*3;
            used=(used&~(7<<at))|((next+1)<<at);
        }
        int take(Steel partner,Cut cue,double section,long time){
            int prefix=cue!=Cut.BIND && cue!=Cut.PRESSURE && section<.49?2:0;
            int first=prefix+(SectFriends.mix(time)&1);
            int a=last(cue),b=partner.last(cue);
            if(first==a || first==b && (first^1)!=a)first^=1;
            remember(cue,first);
            partner.remember(cue,first);
            return first;
        }
    }
    private static void crossing(ServerLevel l,Vec3 p,Cut cue,SectMember m,SectMember other,
                                 double section,double gain,double rate){
        int take=m.sparring().steel.take(other.sparring().steel,cue,section,
            l.getGameTime()+m.campus()*173L+other.seat()*43L);
        String id="yard_steel_"+cue.event.substring(5)+"_"+take;
        emit(l,p,cue,id,false,gain,rate);
    }
    static void at(ServerLevel l,Vec3 p,Cut cue,boolean hostile,double gain,double rate){
        emit(l,p,cue,cue.event,hostile,gain,rate);
    }
    private static void emit(ServerLevel l,Vec3 p,Cut cue,String id,boolean hostile,double gain,double rate){
        var event=WildercordSounds.kit(id);
        if(event==null && !id.equals(cue.event))event=WildercordSounds.kit(cue.event);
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
    record Air(boolean lead,Cut cut,double gain,float rate) {}

    private static float rate(int school,float control){
        // Same grade blend as the exchange, frozen at acceptance. Someone
        // gaining a point halfway through cannot trigger a second stroke.
        float schoolPitch=SchoolCadence.of(MastersRules.schoolId(school)).pitch;
        return clamp(1.08F/(1.14F-.15F*control)*(.78F+.22F*schoolPitch),.78F,1.2F);
    }

    /** Solo and paired exercises use the same measured takes. The
     * passing edge reaches the space its opponent left before the end
     * of the evasion. Never pre-announce contact or start before a cue
     * is committed. A short counter may need the quicker air take. */
    static Air air(FencingPass.Motion motion,int leadSchool,int replySchool){
        var a=motion.from();var b=motion.to();
        if(a.meet()!=null || b.cue()!=MISS && b.cue()!=CROSS)return null;
        boolean lead=motion.initiator();
        var hand=motion.end(lead);
        var pose=hand.pose();
        double travel=length(motion.start(lead),hand)/(11.*max(1,b.tick()-a.tick()));
        Cut cut=pose==GuardPose.LUNGE || pose==SlipLine.LATE?Cut.THRUST:
            pose==GuardPose.RISE?Cut.RISE:pose==GuardPose.DROP || travel>.87?Cut.CUT:Cut.SWING;
        float control=motion.control(lead);
        float pitch=rate(lead?leadSchool:replySchool,control);
        int contact=round(motion.intentTime()),space=contact-a.tick();
        if(space<1)return null;
        int advance=PracticeSound.advance(cut,pitch);
        if(advance>space){
            pitch=min(1.26F,pitch*(advance-.15F)/(space+.15F));
            if(PracticeSound.advance(cut,pitch)>space && cut!=Cut.SWING)cut=Cut.SWING;
            advance=PracticeSound.advance(cut,pitch);
        }
        if(motion.time()!=max(a.tick(),contact-advance))return null;
        return new Air(lead,cut,.22+min(.22,travel*.24)+control*.035,pitch);
    }

    /** Emission is on this tick's rendered exercise blade. Either
     * fencer can take the lead. Its mark and bearing are its own. */
    static Vec3 edge(SectMember actor,FencingPass.Motion motion,boolean lead){
        var steel=SwordMesh.practice(actor.school(),DiscipleForm.of(actor.person()).grade(actor.strength()));
        var frame=PracticeLane.frame(motion,lead,actor.matchCode(),actor.person().height,steel,
            actor.sparring().ground(actor));
        var at=frame.transformPosition(steel.centerline(steel.reach()*.67F));
        return Vec3.atBottomCenterOf(actor.matchMark()).add(at.x,at.y,at.z);
    }

    private static Cut slide(FencingPass.Beat a,FencingPass.Beat b){
        if(b.cue()!=LOCK || b.tick()-a.tick()<(a.cue()==CROSS?4:3))return null;
        return slip(a,b);
    }

    /** One rasp per moving bind. A hold in place, a broken meeting,
     * or two frames of contact cannot grow a long scrape. */
    static Cut sliding(FencingPass pass,FencingPass.Motion motion){
        if(motion.since()!=1 || !motion.bound())return null;
        var a=motion.from();
        Cut cue=slide(a,motion.to());
        if(cue==null)return null;
        while(a.tick()>0 && a.cue()==LOCK){
            var previous=pass.sample(a.tick()-1);
            if(!previous.bound())break;
            if(slide(previous.from(),a)!=null)return null;
            a=previous.from();
        }
        return cue;
    }

    static void drill(ServerLevel l,SectMember m,SectMember other,FencingPass pass,int age){
        if(m.isSilent() || other.isSilent())return;
        var motion=pass.sample(age);
        var a=motion.from();var b=motion.to();
        double rate=rate(m.school(),motion.control(true));
        if(age==0)at(l,m.position().add(0,m.getBbHeight()*.65,0),Cut.GRIP,false,.18,rate);
        if(motion.until()==1 && b.cue()==FencingPass.Cue.RETURN)
            at(l,m.position().add(0,m.getBbHeight()*.65,0),Cut.TURN,false,.16,rate);
        var wind=air(motion,m.school(),other.school());
        if(wind!=null){
            var striker=wind.lead()?m:other;
            at(l,edge(striker,motion,wind.lead()),wind.cut(),false,wind.gain(),wind.rate());
        }
        var scrape=sliding(pass,motion);
        if(scrape!=null){
            var p=a.meet();var q=b.meet();float t=motion.amount();
            crossing(l,SectSparring.world(m.matchMark(),m.matchCode(),p.x()+(q.x()-p.x())*t,
                    p.y()+(q.y()-p.y())*t,p.z()+(q.z()-p.z())*t),
                    scrape,m,other,0,scrape==Cut.PRESSURE?.30:.24,
                    .5*(rate+rate(other.school(),motion.control(false)))-.09);
        }
        if(motion.since()!=0 || age<1)return;
        var entering=pass.sample(age-1);
        var before=entering.from();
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
            boolean lead=entering.initiator();
            float skill=entering.control(lead);
            double weight=1.14-.15*skill;
            var pitch=rate(lead?m.school():other.school(),skill);
            // A catch near either grip damps the blade. More free
            // steel beyond the point of contact leaves a weightier stop.
            double section=min(left.section(),right.section());
            double strong=clamp((.73-section)/.5,0,1);
            crossing(l,p,meet(false,pace,angle,weight),m,other,section,
                .29+min(.32,pace*.255)+.05*strong,pitch-.08*pace+.067-.118*strong);
        }else if(a.cue()==CHECK || a.cue()==HEEL){
            var v=m.position().add(0,m.getBbHeight()*.65,0);
            at(l,v.lerp(other.position().add(0,a.cue()==HEEL?.35:1,0),.64),Cut.CHECK,false,.48,rate);
        }else if(a.cue()==YIELD){
            var foot=pass.winner()==m.seat()?other:m;
            at(l,foot.position(),Cut.PIVOT,false,.31,rate(foot.school(),motion.control(foot==m)));
        }else if(wind==null && a.cue()==STEP && age>=14 && pace>.62 && b.cue()!=CROSS){
            var foot=length(before.lead(),a.lead())>length(before.reply(),a.reply())?m:other;
            if(foot.onGround() && !foot.isInWater()){
                rate=rate(foot.school(),motion.control(foot==m));
                var floor=foot.getBlockStateOn().getSoundType();
                if(floor==net.minecraft.world.level.block.SoundType.STONE)
                    at(l,foot.position(),Cut.PLANT,false,.15,rate);
                else l.playSound(null,foot.blockPosition(),floor.getStepSound(),SoundSource.NEUTRAL,.21F,(float)rate);
            }
        }
    }
}
