package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.HearingLines.Line;

/** Every public answer has two listeners. A private explanation is
 * delivered only to the person who asked for it. Never replace
 * a different listener's take when a screen closes or a visitor leaves. */
final class HearingSpeech {
    private record Behind(UUID speaker,int id,long cue){}
    private static final class Data {
        static final AttachmentType<Behind> VISIT=AttachmentRegistry.create(Wildercord.id("arch_reply"));
        static final AttachmentType<UUID> OWNER=AttachmentRegistry.create(Wildercord.id("arch_listener"));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var seat=p.getAttached(Data.VISIT);
                if(seat!=null)listen(p,seat);
            }
        });
    }
    static boolean recording(HearingLines cast,Line line){
        var clip=Speech.get(cast.key(line));
        return clip!=null && cast.text(line).equals(clip.words()) && cast.role(line.who).name().equals(clip.speaker());
    }
    static void read(OathholdCitizen actor,ServerPlayer p,HearingLines cast,Line line){
        if(!line.personal() || actor.atCourt()!=cast.role(line.who) || !recording(cast,line)
            || HearingBook.active(actor)!=null || Utterance.speaking(actor))return;
        int span=Utterance.begin(actor,p,null,cast.key(line),Utterance.PRIVATE);
        if(span<=0)return;
        long cue=HearingTurn.cue(actor.level().getGameTime(),HearingTurn.SPEAK,span,0);
        actor.verse(cue);
        actor.setAttached(Data.OWNER,p.getUUID());
        p.setAttached(Data.VISIT,new Behind(actor.getUUID(),actor.getId(),cue));
    }
    private static void listen(ServerPlayer p,Behind seat){
        if(!(p.level().getEntity(seat.id()) instanceof OathholdCitizen actor)
            || !seat.speaker().equals(actor.getUUID()) || !p.getUUID().equals(actor.getAttached(Data.OWNER))){
            p.removeAttached(Data.VISIT);
            return;
        }
        if(seat.cue()!=actor.chorusTime() || !HearingInvite.able(actor,p) || !FolkTalk.listening(p,actor)){
            close(actor,p);return;
        }
        Utterance.tick(actor);
        if(!Utterance.speaking(actor))close(actor,p);
    }
    static void close(OathholdCitizen actor,ServerPlayer p){
        var seat=p.getAttached(Data.VISIT);
        if(seat==null || !seat.speaker().equals(actor.getUUID()) || actor.getId()!=seat.id())return;
        p.removeAttached(Data.VISIT);
        if(!p.getUUID().equals(actor.getAttached(Data.OWNER)))return;
        actor.removeAttached(Data.OWNER);
        if(actor.chorusTime()==seat.cue()){
            actor.verse(-1);
            Utterance.stop(actor);
        }
    }
    static void knot(ServerLevel level,OathholdCitizen who,boolean far){
        var event=WildercordSounds.kit(far?"house_turn":"house_latch");
        if(event==null)return;
        var hands=who.position().add(who.getLookAngle().multiply(.44,0,.44)).add(0,far?1.32:1.07,0);
        level.playSound(null,hands.x,hands.y,hands.z,event,SoundSource.NEUTRAL,.29F,far?1.045F:.971F);
    }

    private final Set<UUID> audience=new HashSet<>();
    private @Nullable OathholdCitizen actor;
    private long until,cue;
    private boolean audio;
    private String words="";
    void stop(){
        if(actor!=null && actor.chorusTime()==cue && audio)Utterance.stop(actor);
        actor=null;
    }
    private void caption(ServerLevel level){
        if(actor==null)return;
        for(var p:level.players()){
            if(audience.contains(p.getUUID()) || !p.isAlive() || p.distanceToSqr(actor)>36
                || actor.isInvisibleTo(p) || !p.hasLineOfSight(actor) || FolkTalk.inConversation(p)
                || Utterance.listening(p))continue;
            audience.add(p.getUUID());
            Aside.to(p,actor,actor.atCourt().name(),words,false);
        }
    }
    void tick(ServerLevel level,long now){
        if(actor==null)return;
        if(actor.chorusTime()!=cue){actor=null;return;}
        if(audio)Utterance.tick(actor);
        if(now>=until)actor=null;
        else if(!audio && now%7==0 && until-now>29)caption(level);
    }
    long start(ServerLevel level,HearingLines cast,Line line,OathholdCitizen[] group,int plan,long now){
        int k=line.who;
        if(line.personal() || group[k].atCourt()!=cast.role(k))
            throw new IllegalArgumentException("Private or mismatched hearing turn");
        actor=group[k];words=cast.text(line);
        audience.clear();
        int length=recording(cast,line)?Utterance.begin(actor,group[(k+1)%3],group[(k+2)%3],
            cast.key(line),Utterance.QUIET):0;
        audio=length>0;
        if(!audio){
            length=Math.clamp(words.length()+20,58,156);
            caption(level);
        }
        cue=HearingTurn.cue(now,HearingTurn.SPEAK,length,plan);
        for(int i=0;i<group.length;i++)
            group[i].verse(i==k?cue:HearingTurn.cue(now,HearingTurn.LISTEN,length,plan));
        until=now+length;
        return until+9;
    }
}
