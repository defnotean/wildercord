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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.CHOIR;

/** A public turn has a real nearby listener. A private turn is only
 * delivered to the visitor who was invited. Both share the ordinary
 * live voice path. Text-only confidences stay in the private menu. */
final class NaveSpeech {
    private NaveSpeech(){}
    private record Whisper(UUID singer,long cue){}
    private static final class Data {
        static final AttachmentType<Whisper> HEARING=AttachmentRegistry.create(Wildercord.id("margin_reply"));
        static final AttachmentType<UUID> LISTENER=AttachmentRegistry.create(Wildercord.id("margin_listener"));
        static void init(){}
    }
    static void init(){Data.init();}
    static boolean busy(OathholdCitizen singer){
        if(!singer.hasAttached(Data.LISTENER))return false;
        if(Utterance.speaking(singer))return true;
        singer.removeAttached(Data.LISTENER);
        return false;
    }
    static void close(OathholdCitizen singer,ServerPlayer p){
        if(!p.getUUID().equals(singer.getAttached(Data.LISTENER)))return;
        var whisper=p.getAttached(Data.HEARING);
        if(whisper!=null && whisper.singer.equals(singer.getUUID())){
            if(singer.chorusTime()==whisper.cue)singer.verse(-1);
            p.removeAttached(Data.HEARING);
        }
        singer.removeAttached(Data.LISTENER);
        Utterance.stop(singer);
    }
    static void tick(ServerPlayer p){
        var w=p.getAttached(Data.HEARING);
        if(w==null)return;
        if(!(p.level().getEntity(w.singer) instanceof OathholdCitizen singer)
                || !p.getUUID().equals(singer.getAttached(Data.LISTENER)) || singer.lamplighter()==null){
            p.removeAttached(Data.HEARING);
            return;
        }
        if(!FolkTalk.listening(p,singer) || !singer.willing(p) || !SeventhPane.valid(p)
            || !singer.hasLineOfSight(p) || !p.hasLineOfSight(singer) || p.distanceToSqr(singer)>36){
            close(singer,p);return;
        }
        Utterance.tick(singer);
        if(!Utterance.speaking(singer))close(singer,p);
    }
    static void privateReply(OathholdCitizen singer,ServerPlayer p,NaveStory story,NaveStory.Line line){
        if(!line.privateWord() || singer.lamplighter()!=story.role(CHOIR) || Utterance.speaking(singer)
                || !matches(story,line))return;
        int length=Utterance.begin(singer,p,null,story.key(line),Utterance.PRIVATE);
        if(length<=0)return;
        long cue=NaveTurn.cue(singer.level().getGameTime(),NaveTurn.TELL,length);
        singer.verse(cue);
        singer.setAttached(Data.LISTENER,p.getUUID());
        p.setAttached(Data.HEARING,new Whisper(singer.getUUID(),cue));
    }
    static boolean matches(NaveStory story,NaveStory.Line line){
        var clip=Speech.get(story.key(line));
        return clip!=null && story.text(line).equals(clip.words()) && story.name(line.who).equals(clip.speaker());
    }
    static void sound(ServerLevel level,Vec3 at,boolean clasp,int row){
        var event=WildercordSounds.kit(clasp?"house_latch":"house_turn");
        if(event!=null)level.playSound(null,at.x,at.y,at.z,event,SoundSource.NEUTRAL,
            clasp?.30F:.26F,.955F+.015F*(row%5));
    }

    static final class Public {
        private final Set<UUID> audience=new HashSet<>();
        private @Nullable OathholdCitizen actor;
        private String words="";
        private boolean recorded;
        private long until;

        void stop(){
            if(recorded && actor!=null && !busy(actor))Utterance.stop(actor);
            actor=null;recorded=false;
        }
        void tick(ServerLevel level,long t){
            if(actor==null)return;
            if(recorded)Utterance.tick(actor);
            if(t>=until){actor=null;recorded=false;}
            else if(!recorded && t%7==0 && until-t>30)tell(level);
        }
        private void tell(ServerLevel level){
            if(actor==null)return;
            for(var p:level.players()){
                if(!p.isAlive() || audience.contains(p.getUUID()) || actor.isInvisibleTo(p)
                    || actor.distanceToSqr(p)>36 || !p.hasLineOfSight(actor)
                    || Utterance.listening(p) || FolkTalk.inConversation(p))continue;
                audience.add(p.getUUID());
                Aside.to(p,actor,actor.lamplighter().name(),words,false);
            }
        }
        long say(ServerLevel level,long now,NaveStory story,NaveStory.Line cue,
                 OathholdCitizen speaker,OathholdCitizen listener){
            if(cue.privateWord() || speaker.lamplighter()!=story.role(cue.who))
                throw new IllegalArgumentException("Not a public line for this performer");
            audience.clear();actor=speaker;words=story.text(cue);
            int duration=matches(story,cue)?Utterance.begin(speaker,listener,null,story.key(cue),Utterance.QUIET):0;
            recorded=duration>0;
            if(!recorded){
                duration=Math.clamp(20+words.length(),55,156);
                tell(level);
            }
            speaker.verse(NaveTurn.cue(now,NaveTurn.TELL,duration));
            listener.verse(NaveTurn.cue(now,NaveTurn.LISTEN,duration));
            until=now+duration;
            return until+9;
        }
    }
}
