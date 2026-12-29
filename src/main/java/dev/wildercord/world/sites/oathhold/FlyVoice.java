package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.FlyTurn.*;

/** One owner per voice. Cast by station, then verify the exact
 * recording. Never use the last public caller as a private speaker. */
final class FlyVoice {
    private final Set<UUID> heard=new HashSet<>();
    private @Nullable OathholdCitizen actor;
    private @Nullable ServerPlayer guest;
    private String line="";
    private boolean audio;
    private long until;
    boolean busy(){return actor!=null;}
    void stop(){
        if(actor!=null && audio)Utterance.stop(actor);
        actor=null;guest=null;audio=false;
    }
    void close(ServerPlayer p){if(guest==p)stop();}
    void tick(ServerLevel level,long now){
        if(actor==null)return;
        if(guest!=null && (!FolkTalk.listening(guest,actor) || !guest.hasLineOfSight(actor) ||
            guest.distanceToSqr(actor)>36)){stop();return;}
        if(audio)Utterance.tick(actor);
        if(now>=until || audio && !Utterance.speaking(actor))stop();
        else if(!audio && guest==null && now%7==0 && until-now>28)caption(level);
    }
    private void caption(ServerLevel level){
        if(actor==null || guest!=null)return;
        for(var p:level.players()){
            if(!p.isAlive() || heard.contains(p.getUUID()) || actor.isInvisibleTo(p) ||
                p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor) || Utterance.listening(p) ||
                FolkTalk.inConversation(p))continue;
            heard.add(p.getUUID());
            Aside.to(p,actor,actor.boatwatch().name(),line,false);
        }
    }
    long pair(OathholdCitizen a,OathholdCitizen b,FlyStory story,FlyStory.Line part,int style){
        if(part==FlyStory.Line.PRIVATE || a.boatwatch()!=story.actor(part))
            throw new IllegalArgumentException("Wrong caller on this bank");
        return start(a,b,story.key(part),story.words(part),null,style);
    }
    long bank(OathholdCitizen a,ServerPlayer p,FlyBank.Line part,int style){
        int bend=a.boatwatch().bend();
        if(a.boatwatch()!=FlyPass.host(bend))throw new IllegalArgumentException("Wrong witness");
        return start(a,p,part.key(bend),part.words(bend),null,style);
    }
    void aside(OathholdCitizen a,ServerPlayer p,FlyStory story,int style){
        var line=FlyStory.Line.PRIVATE;
        if(a.boatwatch()==story.actor(line) && !busy() && story.recorded(line))
            start(a,p,story.key(line),story.words(line),p,style);
    }
    private long start(OathholdCitizen a,LivingEntity b,String key,String words,@Nullable ServerPlayer p,int style){
        var level=(ServerLevel)a.level();
        long now=level.getGameTime();
        stop();
        actor=a;guest=p;line=words;heard.clear();
        var found=Speech.get(key);
        int length=found!=null && found.speaker().equals(a.boatwatch().name()) && found.words().equals(words)?
            Utterance.begin(a,b,null,key,p==null?Utterance.QUIET:Utterance.PRIVATE):0;
        audio=length>0;
        if(!audio){
            length=Math.clamp(words.length()+27,56,155);
            if(p==null)caption(level);
        }
        a.verse(cue(now,SAY,length+9,style));
        if(b instanceof OathholdCitizen other)other.verse(cue(now,LISTEN,length+9,style));
        until=now+length;
        return until+8;
    }
}
