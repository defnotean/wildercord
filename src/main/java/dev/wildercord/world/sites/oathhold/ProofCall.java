package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;

/** The courier who took the walk can recognise that guest in the square.
 * The path and greeting are transient. Only the offer that actually reaches
 * the visitor is recorded. A second visit to the counter can still bind it. */
final class ProofCall {
    private final UUID who;
    private final long began;
    private long end,pose,progress;
    private double nearest;
    private boolean audible;
    private long redirect;
    private ProofCall(ServerPlayer guest,long now,double distance){
        who=guest.getUUID();began=progress=now;nearest=distance;
    }
    static String line(boolean returned){
        return returned?"You came back. I saved a copy of the finished drawing for you.":
            "I remember our walk. Would you like a copy for your travels?";
    }
    static String key(GuildHand f,boolean returned){
        return "proof/"+f.square().number()+(returned?"_backagain":"_walk");
    }
    static boolean later(ProofSheet paper,long sky){
        int bell=Math.floorMod(sky,24000);
        return paper.stage()==ProofSheet.TAUGHT && ProofStreet.day(sky)>paper.due() && bell>=980 && bell<11500;
    }
    static Vec3 beside(Vec3 guest,Vec3 origin,int side){
        var delta=origin.subtract(guest).multiply(1,0,1).normalize();
        return guest.add(delta.scale(1.83)).add(-side*delta.z*.66,0,side*delta.x*.66);
    }
    private static boolean present(OathholdCitizen a,ServerPlayer visitor){
        return visitor.level()==a.level() && SeventhPane.valid(visitor) && Knock.peaceful(visitor)
            && !visitor.isInvisible() && !a.isInvisibleTo(visitor) && !visitor.isUsingItem()
            && visitor.containerMenu==visitor.inventoryMenu && !FolkTalk.inConversation(visitor)
            && Math.abs(visitor.getY()-a.getY())<.68 && visitor.distanceToSqr(a)<100
            && visitor.distanceToSqr(Vec3.atBottomCenterOf(a.workplace()))<81
            && visitor.hasLineOfSight(a) && a.hasLineOfSight(visitor);
    }
    static boolean tryStart(ServerLevel level,OathholdCitizen a,GuildHand f,long now){
        var paper=sheet(a);
        if(paper==null || !later(paper,level.getOverworldClockTime()) || !paper.owns(f,a.getUUID())
            || !free(a) || rests(a,now) || Utterance.speaking(a) || point(a)!=0)return false;
        var invite=guest(a);
        if(invite==null || !invite.earned() || invite.book() || invite.shown())return false;
        for(var p:level.getEntitiesOfClass(ServerPlayer.class,a.getBoundingBox().inflate(10,1,10),
                guest->invite.waitingToShow(guest.getUUID()))){
            double distance=a.distanceTo(p);
            if(distance<3.4 || !present(a,p) || !Knock.begin(p,a))continue;
            var trip=new ProofCall(p,now,distance);
            visit(a,trip);
            trip.pose=cue(now,CARRY,173,paper.pattern());
            a.verse(trip.pose);
            NavePath.hold(a);
            return trip.tick(level,a,f,now);
        }
        return false;
    }
    private void offer(OathholdCitizen a,ServerPlayer p,GuildHand f,ProofPromise invite,long now){
        boolean returned=invite.state()==ProofPromise.MENDED;
        String key=key(f,returned);
        String words=line(returned);
        var take=dev.wildercord.folk.Speech.get(key);
        int duration=take!=null && take.words().equals(words) && take.speaker().equals(f.name())?
            Utterance.begin(a,p,null,key,Utterance.PRIVATE):0;
        audible=duration>0;
        if(!audible){
            Aside.to(p,a,f.name(),words,true);
            duration=Math.clamp(words.length()+34,76,128);
        }
        end=now+duration+33;
        pose=cue(now,OFFER,duration+33,mark(a));
        a.verse(pose);
        note(a,invite.offered(p.getUUID()));
    }
    boolean tick(ServerLevel level,OathholdCitizen a,GuildHand f,long now){
        var invite=guest(a);
        if(!(level.getEntity(who) instanceof ServerPlayer p) || invite==null || !invite.owns(who)
            || !free(a) || !present(a,p) || Knock.space(p).frequency()==Knock.NEVER || !Knock.free(p,a)
            || a.chorusTime()!=pose)return stop(a);
        a.atLamp(true);
        NavePath.look(a,p.getEyePosition());
        a.getLookControl().setLookAt(p,30,21);
        double distance=a.distanceTo(p);
        if(end>0){
            if(now>=end || distance>4.5)return stop(a);
            NavePath.hold(a);
            if(audible)Utterance.tick(a);
            return true;
        }
        if(!invite.waitingToShow(who) || now-began>=161 || Utterance.listening(p)
            || Utterance.speaking(a) || now-progress>41)return stop(a);
        if(distance<nearest-.22){nearest=distance;progress=now;}
        if(distance<2.69){
            NavePath.hold(a);
            offer(a,p,f,invite,now);
            return true;
        }
        // Navigation aims at a block and may finish outside speaking
        // distance. Walk the last part of the paved lane on foot, with
        // the same ground and clearance checks as the delivery itself.
        var at=beside(p.position(),a.position(),(f.id()&1)*2-1);
        if(distance<=4.6 && a.getNavigation().isDone()){
            var feet=a.position();
            ProofStreet.walk(a,at,.109);
            if(a.position().distanceToSqr(feet)>.0001)return true;
        }
        if(now>=redirect){
            redirect=now+14;
            if(distance<=4.6)a.getNavigation().moveTo(p,.69);
            else a.getNavigation().moveTo(at.x,at.y,at.z,.69);
        }
        return true;
    }
    boolean stop(OathholdCitizen a){
        if(a.chorusTime()==pose){
            if(audible)Utterance.stop(a);
            a.verse(-1);
        }
        if(a.level() instanceof ServerLevel l){
            var player=l.getServer().getPlayerList().getPlayer(who);
            if(player!=null)Knock.finish(player,a);
        }
        visit(a,null);NavePath.hold(a);a.atLamp(false);
        return false;
    }
}
