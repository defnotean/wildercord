package dev.wildercord.world.sites.oathhold;

import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;

/** One actor performs a line. The two listeners track that same actor.
 * Missing recordings use a local caption, including for late arrivals. */
final class ProofVoice {
    private final HashSet<UUID> heard=new HashSet<>();
    private @Nullable OathholdCitizen speaker;
    private long cue,until;
    private boolean audio;
    private String words="";
    boolean live(){return speaker!=null;}
    @Nullable OathholdCitizen actor(){return speaker;}
    void stop(){
        if(speaker!=null && audio && speaker.chorusTime()==cue)Utterance.stop(speaker);
        speaker=null;
    }
    private void caption(ServerLevel level){
        var a=speaker;
        if(a==null)return;
        for(var p:level.players()){
            if(heard.contains(p.getUUID()) || !p.isAlive() || a.distanceToSqr(p)>36 || a.isInvisibleTo(p)
                || !p.hasLineOfSight(a) || FolkTalk.inConversation(p) || Utterance.listening(p))continue;
            heard.add(p.getUUID());
            Aside.to(p,a,a.guildHand().name(),words,false);
        }
    }
    void tick(ServerLevel level,long t){
        if(speaker==null)return;
        if(speaker.chorusTime()!=cue){speaker=null;return;}
        if(audio)Utterance.tick(speaker);
        if(t>=until)stop();
        else if(!audio && t%7==0 && until-t>26)caption(level);
    }
    long say(ServerLevel level,ProofStory.Line line,OathholdCitizen who,OathholdCitizen listener,
             @Nullable OathholdCitizen other,int pattern){
        var g=who.guildHand().square();
        if(who.guildHand()!=line.role(g))throw new IllegalArgumentException("Wrong bench speaker");
        stop();heard.clear();speaker=who;
        long t=level.getGameTime();
        words=line.words(g);
        int length=line.voiced(g)?Utterance.begin(who,listener,other,line.key(g),Utterance.QUIET):0;
        audio=length>0;
        if(!audio){
            length=Math.clamp(words.length()+29,60,159);
            caption(level);
        }
        cue=cue(t,SAY,length+10,pattern);
        who.verse(cue);
        listener.verse(cue(t,LISTEN,length+10,pattern));
        if(other!=null)other.verse(cue(t,LISTEN,length+10,pattern));
        until=t+length;
        return until+9;
    }
    static void touch(ServerLevel level,Vec3 at,boolean stamp){
        var sound=WildercordSounds.kit(stamp?"house_latch":"house_turn");
        if(sound!=null)level.playSound(null,at.x,at.y,at.z,sound,SoundSource.NEUTRAL,.29F,stamp?.92F:1.06F);
    }
}
